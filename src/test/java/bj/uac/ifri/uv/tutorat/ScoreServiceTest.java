package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Le calcul du score, sans base ni attente : RG-22 à RG-25, RG-34 et RG-37. */
class ScoreServiceTest {

	private final ScoreService scores = new ScoreService();

	private static Penalite tardive(String quand) {
		return new Penalite(instant(quand), 12);
	}

	private static Penalite absence(String quand) {
		return new Penalite(instant(quand), 18);
	}

	@Test
	@DisplayName("CT-61 : une absence annulée ne compte plus, et la période part de l’annulation tardive du 10")
	void absenceAnnulee() {
		// L'absence du 1er janvier est annulée : la vue « penalite » ne la rend plus
		List<Penalite> penalites = List.of(tardive("2027-01-10T10:00"));
		assertThat(scores.score(penalites, instant("2027-01-11T09:00"))).isEqualTo(38);
		assertThat(scores.finPeriode(penalites)).isEqualTo(instant("2027-02-24T10:00"));
	}

	@Test
	@DisplayName("CT-62 : à 12 points on réserve, à 11 points on ne réserve plus")
	void seuil() {
		assertThat(scores.peutReserver(12)).isTrue();
		assertThat(scores.peutReserver(11)).isFalse();
	}

	@Test
	@DisplayName("CT-64 : le score revient à 50 exactement 45 jours après la première pénalité")
	void retour() {
		List<Penalite> penalites = List.of(absence("2027-01-05T08:10"), tardive("2027-02-10T12:00"));
		assertThat(scores.score(penalites, instant("2027-02-19T08:09"))).isEqualTo(20);
		assertThat(scores.score(penalites, instant("2027-02-19T08:10"))).isEqualTo(50);
	}

	@Test
	@DisplayName("CT-65 : à 14 points, une absence donne 0 et jamais une valeur négative")
	void plancher() {
		List<Penalite> penalites = List.of(absence("2027-01-05T08:00"), absence("2027-01-06T08:00"), absence("2027-01-07T08:00"));
		assertThat(scores.score(penalites.subList(0, 2), instant("2027-01-07T09:00"))).isEqualTo(14);
		assertThat(scores.score(penalites, instant("2027-01-07T09:00"))).isZero();
	}

	@Test
	@DisplayName("RG-25 : une pénalité après 45 jours ouvre une nouvelle période, qui repart de 50")
	void nouvellePeriode() {
		List<Penalite> penalites = List.of(absence("2027-01-05T08:10"), absence("2027-01-06T08:10"), tardive("2027-02-19T08:10"));
		assertThat(scores.score(penalites, instant("2027-02-20T08:00"))).isEqualTo(38);
		assertThat(scores.finPeriode(penalites)).isEqualTo(instant("2027-04-05T08:10"));
	}

	@Test
	@DisplayName("RG-24 : sans pénalité, le score est de 50 et aucune date de retour n’existe")
	void depart() {
		assertThat(scores.score(List.of(), instant("2027-01-05T08:00"))).isEqualTo(50);
		assertThat(scores.finPeriode(List.of())).isNull();
	}
}
