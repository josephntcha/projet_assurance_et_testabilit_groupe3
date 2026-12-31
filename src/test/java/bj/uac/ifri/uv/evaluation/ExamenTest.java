package bj.uac.ifri.uv.evaluation;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Les règles de l'examen, sans base : RG-12, RG-13, RG-15 à RG-17, RG-33 et RG-36. */
class ExamenTest {

	private static final Instant PREMIER = instant("2027-01-11T09:00");

	/** Des tentatives rendues, une par heure, avec ces notes sur 100. */
	private static List<Note> notes(int... points) {
		List<Note> notes = new ArrayList<>();
		for (int note : points) {
			Instant debut = PREMIER.plus(Duration.ofHours(notes.size()));
			notes.add(new Note(notes.size() + 1L, debut, debut.plus(Duration.ofMinutes(20)), note, 100));
		}
		return notes;
	}

	private static Instant finDe(List<Note> notes) {
		return notes.getLast().rendueLe();
	}

	@ParameterizedTest(name = "{0} points sur {1} : réussi = {2}, affiché {3} %")
	@CsvSource({ "49, 100, false, 49", "50, 100, true, 50", "1, 2, true, 50", "5, 11, false, 45", "0, 10, false, 0", "999, 2000, false, 49" })
	@DisplayName("CT-27 : 49 % échoue, 50 % réussit")
	void seuil(int points, int total, boolean reussi, int affiche) {
		Note note = new Note(1, PREMIER, PREMIER, points, total);
		assertThat(note.estReussie()).isEqualTo(reussi);
		assertThat(note.pourcentage()).isEqualTo(affiche);
	}

	@Test
	@DisplayName("CT-31 : après trois échecs, l’examen est fermé à 47 h 59 et ouvert à 48 h")
	void attente() {
		List<Note> notes = notes(10, 20, 49);
		Instant ouverture = finDe(notes).plus(Duration.ofHours(48));

		EtatExamen avant = EtatExamen.de(notes, ouverture.minus(Duration.ofMinutes(1)));
		assertThat(avant.estEnAttente()).isTrue();
		assertThat(avant.ouvreLe()).isEqualTo(ouverture);

		EtatExamen apres = EtatExamen.de(notes, ouverture);
		assertThat(apres.estOuvert()).isTrue();
		assertThat(apres.restantes()).isEqualTo(3);
		assertThat(apres.prochaine()).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-32 : 40 %, 60 % puis 55 % gardent 60 %, et l’examen reste fermé après 48 heures")
	void meilleureNote() {
		EtatExamen etat = EtatExamen.de(notes(40, 60, 55), PREMIER.plus(Duration.ofDays(10)));
		assertThat(etat.meilleure().pourcentage()).isEqualTo(60);
		assertThat(etat.estValide()).isTrue();
		assertThat(etat.statut()).isEqualTo(EtatExamen.Statut.FERME);
	}

	@Test
	@DisplayName("CT-33 : après une réussite au premier essai, il reste 2 tentatives")
	void reussiteImmediate() {
		EtatExamen etat = EtatExamen.de(notes(80), PREMIER.plus(Duration.ofHours(1)));
		assertThat(etat.estOuvert()).isTrue();
		assertThat(etat.estValide()).isTrue();
		assertThat(etat.restantes()).isEqualTo(2);
	}

	@Test
	@DisplayName("CT-36 : une troisième tentative abandonnée rouvre l’examen 48 heures après son début")
	void abandon() {
		List<Note> notes = notes(10, 20);
		Instant debut = PREMIER.plus(Duration.ofHours(5));
		notes.add(new Note(3, debut, null, 0, 100));
		assertThat(EtatExamen.de(notes, debut).ouvreLe()).isEqualTo(debut.plus(Duration.ofHours(48)));
	}

	@Test
	@DisplayName("RG-16 : une seconde série de trois tentatives compte comme la première")
	void secondeSerie() {
		List<Note> notes = notes(10, 20, 30, 40, 45);
		EtatExamen etat = EtatExamen.de(notes, finDe(notes));
		assertThat(etat.restantes()).isEqualTo(1);
		assertThat(etat.prochaine()).isEqualTo(3);
		assertThat(etat.derniere()).isEqualTo(2);
	}

	@Test
	@DisplayName("CT-39 : 2 bonnes réponses sur 3, le cours est acquis ; 1 sur 3, il est proposé")
	void orientation() {
		assertThat(new ResultatOrientation(1, "Python", 2).estAcquis()).isTrue();
		assertThat(new ResultatOrientation(1, "Python", 1).estAcquis()).isFalse();
		assertThat(new ResultatOrientation(1, "Python", 1).explication()).isEqualTo("1 bonne réponse sur 3");
		assertThat(new ResultatOrientation(1, "Python", 0).estAcquis()).isFalse();
		assertThat(new ResultatOrientation(1, "Python", null).estAcquis()).as("RG-13 : cours sans question").isFalse();
	}

	@Test
	@DisplayName("EF-14 : une question mal écrite est refusée avec la raison")
	void redaction() {
		List<String> reponses = List.of("8", "", "12");
		assertThat(Redaction.de(" 4 + 4 ? ", 2, reponses, List.of(2)).propositions()).extracting(Proposition::numero, Proposition::correcte)
				.containsExactly(org.assertj.core.groups.Tuple.tuple(1, false), org.assertj.core.groups.Tuple.tuple(2, true));
		assertThatThrownBy(() -> Redaction.de(" ", 2, reponses, List.of(0))).hasMessageContaining("énoncé");
		assertThatThrownBy(() -> Redaction.de("?", 0, reponses, List.of(0))).isInstanceOf(RegleNonRespectee.class);
		assertThatThrownBy(() -> Redaction.de("?", 1001, reponses, List.of(0))).isInstanceOf(RegleNonRespectee.class);
		assertThatThrownBy(() -> Redaction.de("?", 2, List.of("seule"), List.of(0))).hasMessageContaining("deux réponses");
	}

	@Test
	@DisplayName("EF-15 : un champ inconnu ou mal formé du formulaire est ignoré")
	void formulaire() {
		assertThat(ReponsesFormulaire.lire(Map.of("q12", "3", "q7", "x", "_csrf", "abc", "q", "1", "q99999999999999999999", "1")))
				.isEqualTo(Map.of(12L, 3));
	}

	@Test
	@DisplayName("EF-14 : une question a dix réponses au maximum")
	void dixReponses() {
		assertThat(Redaction.de("?", 1, java.util.Collections.nCopies(10, "x"), List.of(0)).propositions()).hasSize(10);
		assertThatThrownBy(() -> Redaction.de("?", 1, java.util.Collections.nCopies(11, "x"), List.of(0))).hasMessageContaining("trop de réponses");
	}
}
