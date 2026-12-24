package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Les disponibilités et leurs créneaux : EF-16, RG-22, RG-27 et RG-28. */
class PlageTest {

	private static final LocalDate MERCREDI_13 = LocalDate.of(2027, 1, 13);
	private static final LocalDate MERCREDI_27 = LocalDate.of(2027, 1, 27);

	private static Plage plage(LocalDate du, LocalDate au, String de, String a, int duree) {
		return new Plage(null, new Horaire(du, au, LocalTime.parse(de), LocalTime.parse(a), duree));
	}

	private static Plage mercredi(String de, String a, int duree) {
		return plage(MERCREDI_13, MERCREDI_27, de, a, duree);
	}

	@Test
	@DisplayName("CT-42 : de 8 h à 10 h, 4 créneaux de 30 minutes ou 2 d’une heure")
	void decoupage() {
		assertThat(mercredi("08:00", "10:00", 30).heures()).hasSize(4);
		assertThat(mercredi("08:00", "10:00", 60).heures()).hasSize(2);
	}

	@Test
	@DisplayName("CT-43 : de 8 h à 9 h 45, 3 créneaux de 30 minutes")
	void reste() {
		assertThat(mercredi("08:00", "09:45", 30).heures()).containsExactly(LocalTime.of(8, 0), LocalTime.of(8, 30), LocalTime.of(9, 0));
	}

	@Test
	@DisplayName("CT-44 : du 13 au 27 janvier, 3 dates ; pour le seul 13 janvier, une date")
	void dates() {
		assertThat(mercredi("08:00", "10:00", 30).dates()).containsExactly(MERCREDI_13, MERCREDI_13.plusWeeks(1), MERCREDI_27);
		assertThat(plage(MERCREDI_13, MERCREDI_13, "08:00", "10:00", 30).dates()).containsExactly(MERCREDI_13);
	}

	@Test
	@DisplayName("CT-45 : 9 h à 11 h chevauche 8 h à 10 h, mais 10 h à 11 h est accepté")
	void chevauchement() {
		Plage existante = mercredi("08:00", "10:00", 30);
		assertThat(mercredi("09:00", "11:00", 30).chevauche(existante)).isTrue();
		assertThat(mercredi("10:00", "11:00", 30).chevauche(existante)).isFalse();
	}

	@Test
	@DisplayName("CT-46 : une plage ponctuelle est refusée le mercredi et acceptée le jeudi")
	void chevauchementPonctuel() {
		Plage existante = mercredi("08:00", "10:00", 30);
		LocalDate mercredi20 = MERCREDI_13.plusWeeks(1);
		assertThat(plage(mercredi20, mercredi20, "09:00", "10:00", 30).chevauche(existante)).isTrue();
		LocalDate jeudi21 = mercredi20.plusDays(1);
		assertThat(plage(jeudi21, jeudi21, "09:00", "10:00", 30).chevauche(existante)).isFalse();
		LocalDate apres = MERCREDI_27.plusWeeks(1);
		assertThat(plage(apres, apres, "09:00", "10:00", 30).chevauche(existante)).as("après la dernière date").isFalse();
	}

	@Test
	@DisplayName("CT-57 : annuler 2 h avant ne coûte rien, 1 h 59 avant coûte 12 points")
	void coutAnnulation() {
		Reservation seance = seance();
		assertThat(seance.coutAnnulation(instant("2027-01-13T06:00"))).isZero();
		assertThat(seance.coutAnnulation(instant("2027-01-13T06:01"))).isEqualTo(12);
	}

	@Test
	@DisplayName("CT-67 : la salle ouvre 15 minutes avant et ferme 15 minutes après, bornes comprises")
	void salle() {
		Reservation seance = seance(); // 8 h 00 à 8 h 30
		assertThat(seance.salleOuverte(instant("2027-01-13T07:44:59"))).isFalse();
		assertThat(seance.salleOuverte(instant("2027-01-13T07:45:00"))).isTrue();
		assertThat(seance.salleOuverte(instant("2027-01-13T08:45:00"))).isTrue();
		assertThat(seance.salleOuverte(instant("2027-01-13T08:45:01"))).isFalse();
	}

	private static Reservation seance() {
		return new Reservation(mercredi("08:00", "10:00", 30), instant("2027-01-13T08:00"), null, null, instant("2027-01-11T09:00"));
	}

	@Test
	@DisplayName("EF-16 : une plage impossible est refusée avec la raison")
	void refus() {
		assertThatThrownBy(() -> mercredi("10:00", "08:00", 30)).hasMessageContaining("fin doit être après");
		assertThatThrownBy(() -> mercredi("08:00", "08:20", 30)).hasMessageContaining("trop courte");
		assertThatThrownBy(() -> mercredi("08:00", "10:00", 45)).isInstanceOf(RegleNonRespectee.class);
		assertThatThrownBy(() -> plage(MERCREDI_27, MERCREDI_13, "08:00", "10:00", 30)).hasMessageContaining("date de fin");
		assertThatThrownBy(() -> plage(MERCREDI_13, MERCREDI_13.plusYears(2), "08:00", "10:00", 30)).hasMessageContaining("trop lointaine");
		assertThatThrownBy(() -> Horaire.ponctuel(MERCREDI_13, MERCREDI_27, LocalTime.of(8, 0), LocalTime.of(9, 0), 30)).hasMessageContaining("passée");
	}

	@Test
	@DisplayName("EF-16 : une plage hebdomadaire commence au prochain jour choisi, et une plage du soir reste le même jour")
	void debut() {
		Horaire horaire = Horaire.hebdomadaire(DayOfWeek.WEDNESDAY, LocalDate.of(2027, 1, 11), MERCREDI_27, LocalTime.of(22, 30), LocalTime.of(23, 59), 30);
		assertThat(horaire.dateDebut()).isEqualTo(MERCREDI_13);
		assertThat(new Plage(null, horaire).heures()).containsExactly(LocalTime.of(22, 30), LocalTime.of(23, 0));
		assertThat(new Plage(null, horaire).description()).isEqualTo("mercredi de 22 h 30 à 23 h 59");
	}
}
