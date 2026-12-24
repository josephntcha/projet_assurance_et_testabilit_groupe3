package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static bj.uac.ifri.uv.Jeu.MERCREDI_8H;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.Timestamp;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import bj.uac.ifri.uv.TestIntegration;

/** Plan qualité, 4.5 : score de discipline, et journal (CT-84). */
class DisciplineIT extends TestIntegration {

	@Autowired
	private DisciplineService discipline;

	private int score(long etudiant) {
		return discipline.score(etudiant).points();
	}

	@Test
	@DisplayName("CT-58 : une absence notée après la séance fait passer le score de 50 à 32")
	void absence() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T08:30");
		lire(jeu.koffi, "/seances").andExpect(content().string(containsString("Son score passera de 50 à 32.")));
		envoyer(jeu.koffi, "/reservations/" + seance + "/absence").andExpect(status().is3xxRedirection());
		assertThat(score(jeu.awa)).isEqualTo(32);
		envoyer(jeu.koffi, "/reservations/" + seance + "/absence").andExpect(status().isConflict());
		assertThat(score(jeu.awa)).isEqualTo(32);
	}

	@Test
	@DisplayName("CT-59 : une absence ne se note pas avant la fin de la séance")
	void absenceTropTot() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T08:29:59");
		envoyer(jeu.koffi, "/reservations/" + seance + "/absence").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Notez l’absence après l’heure de fin.")));
		assertThat(score(jeu.awa)).isEqualTo(50);
	}

	@Test
	@DisplayName("CT-60 : l’absence annulée rend les points, et le journal garde les deux actions")
	void absenceAnnulee() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T08:40");
		envoyer(jeu.koffi, "/reservations/" + seance + "/absence");
		horloge.regler("2027-01-13T08:45");
		envoyer(jeu.koffi, "/reservations/" + seance + "/absence/annulation").andExpect(status().is3xxRedirection());
		assertThat(score(jeu.awa)).isEqualTo(50);
		assertThat(base.queryForList("SELECT action FROM journal WHERE objet_id = ? AND auteur_id = ? ORDER BY le", String.class, seance, jeu.koffi))
				.containsExactly("ABSENCE", "ABSENCE_ANNULEE");
		envoyer(jeu.koffi, "/reservations/" + seance + "/absence/annulation").andExpect(status().isConflict());
	}

	@Test
	@DisplayName("CT-63 : après quatre annulations tardives, le refus donne le score et la date du retour à 50")
	void scoreTropBas() throws Exception {
		for (String debut : new String[] { "2027-01-06T09:00", "2027-01-06T09:30", "2027-01-08T09:00", "2027-01-08T09:30" }) {
			long reservation = jeu.reservation(jeu.awa, instant(debut));
			base.update("UPDATE reservation SET annulee_le = debut - interval '1 hour' WHERE id = ?", reservation);
		}
		assertThat(score(jeu.awa)).isEqualTo(2);
		assertThat(envoyer(jeu.awa, "/reservations", "cours", "" + jeu.statistiques, "plage", "" + jeu.mercredi, "debut", MERCREDI_8H.toString())
				.andReturn().getFlashMap().values())
				.contains("Votre score est de 2 points. Il faut au moins 12 points pour réserver.", "Il revient à 50 le 20 février.");
		assertThat(compter("reservation", "debut = ?", Timestamp.from(MERCREDI_8H))).isZero();
	}

	@Test
	@DisplayName("CT-66 : la liste des séances de l’enseignant affiche le score de chaque étudiant")
	void scoresVisibles() throws Exception {
		jeu.reservation(jeu.didier, MERCREDI_8H);
		lire(jeu.koffi, "/seances").andExpect(content().string(containsString("Didier Hounkpè, Statistiques 2")))
				.andExpect(content().string(containsString("Score 14 sur 50")));
		lire(jeu.didier, "/seances").andExpect(content().string(containsString("Le score revient à 50 le <strong>20 février</strong>")));
	}

	@Test
	@DisplayName("CT-84 : le journal donne chaque action avec son auteur et sa date")
	void journal() throws Exception {
		envoyer(jeu.awa, "/reservations", "cours", "" + jeu.statistiques, "plage", "" + jeu.mercredi, "debut", MERCREDI_8H.toString());
		long annulee = jeu.numero("SELECT max(id) FROM reservation");
		envoyer(jeu.awa, "/reservations/" + annulee + "/annulation");
		long tenue = jeu.reservation(jeu.awa, instant("2027-01-13T08:30"));
		envoyer(jeu.koffi, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", "2027-01-13T08:30:00Z");
		horloge.regler("2027-01-13T09:00");
		envoyer(jeu.koffi, "/reservations/" + tenue + "/absence").andExpect(status().is3xxRedirection());
		long demande = jeu.numero("SELECT max(id) FROM demande_enseignant");
		envoyer(jeu.admin, "/admin/demandes/" + demande + "/decision", "accepter", "true");

		assertThat(base.queryForList("SELECT action || ' ' || prenom FROM journal j JOIN utilisateur u ON u.id = j.auteur_id WHERE le >= '2027-01-11'", String.class))
				.containsExactlyInAnyOrder("RESERVATION Awa", "ANNULATION Awa", "CRENEAU_ANNULE Koffi", "ABSENCE Koffi", "DEMANDE_ACCEPTEE Admin");
		assertThat(compter("journal", "le IS NULL OR auteur_id IS NULL")).isZero();
	}
}
