package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.Jeu.MERCREDI_8H;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.TimeZone;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.notification.Message;

/** Plan qualité, 4.6 : salle vidéo et emails. */
class SalleEtRappelIT extends TestIntegration {

	@Autowired
	private RappelService rappels;

	private void rappelerA(String heure) {
		horloge.regler("2027-01-13T" + heure);
		rappels.envoyerRappels();
	}

	@Test
	@DisplayName("CT-67 : la page de la salle suit les heures d’ouverture")
	void heures() throws Exception {
		String salle = "/seances/" + jeu.reservation(jeu.awa, MERCREDI_8H) + "/salle?entree=oui";
		horloge.regler("2027-01-13T07:44:59");
		lire(jeu.awa, salle).andExpect(content().string(containsString("La salle ouvre à 7 h 45."))).andExpect(content().string(not(containsString("data-jeton"))));
		horloge.regler("2027-01-13T07:45");
		lire(jeu.awa, salle).andExpect(content().string(containsString("data-jeton=\"jeton-" + jeu.awa + "\"")));
		lire(jeu.koffi, salle).andExpect(content().string(containsString("data-jeton=\"jeton-" + jeu.koffi + "\"")));
		horloge.regler("2027-01-13T08:45:01");
		lire(jeu.awa, salle).andExpect(content().string(containsString("La salle est fermée depuis 8 h 45."))).andExpect(content().string(not(containsString("data-jeton"))));
	}

	@Test
	@DisplayName("CT-68 : Didier n’entre pas dans la salle d’Awa")
	void salleDUneAutrePersonne() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T08:05");
		lire(jeu.didier, "/seances/" + seance + "/salle?entree=oui").andExpect(status().isForbidden());
		lire(jeu.rachelle, "/seances/" + seance + "/salle?entree=oui").andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("CT-70 : visio en panne : le message s’affiche, la réservation reste, le reste fonctionne")
	void visioEnPanne() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T07:50");
		video.couper(true);
		lire(jeu.awa, "/seances/" + seance + "/salle?entree=oui").andExpect(status().isServiceUnavailable())
				.andExpect(content().string(containsString("La visio ne répond pas."))).andExpect(content().string(containsString("Votre réservation est conservée.")));
		assertThat(compter("reservation", "id = ? AND annulee_le IS NULL", seance)).isEqualTo(1);
		lire(jeu.awa, "/accueil").andExpect(status().isOk());
		video.couper(false);
		lire(jeu.awa, "/seances/" + seance + "/salle?entree=oui").andExpect(content().string(containsString("data-jeton")));
	}

	@Test
	@DisplayName("RG-21 : la salle d’une séance annulée reste fermée")
	void salleAnnulee() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		envoyer(jeu.koffi, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", MERCREDI_8H.toString());
		horloge.regler("2027-01-13T07:50");
		lire(jeu.awa, "/seances/" + seance + "/salle?entree=oui").andExpect(status().isConflict());
	}

	@Test
	@DisplayName("CT-71, CT-72 : un rappel part à 60 puis à 30 minutes, à chacun, et une seule fois")
	void deuxRappels() {
		jeu.reservation(jeu.awa, MERCREDI_8H);
		rappelerA("06:59");
		assertThat(courrier.recus()).isEmpty();
		rappelerA("07:00");
		rappelerA("07:00");
		assertThat(courrier.recus()).extracting(Message::destinataire).containsExactly("awa@exemple.bj", "koffi@exemple.bj");
		assertThat(courrier.recus()).extracting(Message::sujet).containsOnly("Rappel : séance dans 1 heure");
		rappelerA("07:29");
		assertThat(courrier.recus()).hasSize(2);
		rappelerA("07:30");
		rappelerA("07:31");
		assertThat(courrier.recus()).hasSize(4).last().satisfies(message -> assertThat(message.sujet()).isEqualTo("Rappel : séance dans 30 minutes"));
	}

	@Test
	@DisplayName("CT-73 : une séance réservée 45 minutes avant ne reçoit que le rappel de 30 minutes")
	void reservationTardive() {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		base.update("UPDATE reservation SET reservee_le = debut - interval '45 minutes' WHERE id = ?", seance);
		rappelerA("07:16");
		assertThat(courrier.recus()).isEmpty();
		rappelerA("07:30");
		assertThat(courrier.recus()).hasSize(2);
	}

	@Test
	@DisplayName("CT-74 : une séance annulée ne reçoit aucun rappel")
	void rappelAnnule() throws Exception {
		long parAwa = jeu.reservation(jeu.awa, MERCREDI_8H);
		envoyer(jeu.awa, "/reservations/" + parAwa + "/annulation");
		jeu.reservation(jeu.awa, MERCREDI_8H);
		envoyer(jeu.koffi, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", MERCREDI_8H.toString());
		courrier.vider(false);
		rappelerA("07:00");
		rappelerA("07:30");
		assertThat(courrier.recus()).isEmpty();
	}

	@Test
	@DisplayName("CT-75 : un rappel manqué pendant une panne d’email repart ensuite")
	void rappelApresPanne() {
		jeu.reservation(jeu.awa, MERCREDI_8H);
		courrier.vider(true);
		rappelerA("07:00");
		assertThat(compter("rappel_envoye", "true")).isZero();
		courrier.vider(false);
		rappelerA("07:01");
		assertThat(courrier.recus()).hasSize(2);
	}

	@Test
	@DisplayName("CT-72 : une adresse refusée ne fait pas répéter le rappel de l’autre participant")
	void adresseRefusee() {
		jeu.reservation(jeu.awa, MERCREDI_8H);
		courrier.refuser("awa");
		rappelerA("07:00");
		rappelerA("07:01");
		assertThat(courrier.recus()).extracting(Message::destinataire).containsExactly("koffi@exemple.bj");
	}

	@Test
	@DisplayName("CT-76 : email en panne : la réservation est enregistrée et un avis le signale")
	void emailEnPanne() throws Exception {
		courrier.vider(true);
		var suite = envoyer(jeu.awa, "/reservations", "cours", "" + jeu.statistiques, "plage", "" + jeu.mercredi, "debut", MERCREDI_8H.toString())
				.andExpect(status().is3xxRedirection()).andReturn();
		assertThat(compter("reservation", "etudiant_id = ? AND annulee_le IS NULL", jeu.awa)).isEqualTo(1);
		assertThat(suite.getFlashMap().get("emailNonParti")).isEqualTo(true);
		suivre(jeu.awa, envoyer(jeu.awa, "/reservations/" + jeu.numero("SELECT max(id) FROM reservation") + "/annulation")).andExpect(status().isOk())
				.andExpect(content().string(containsString("L’email n’a pas pu partir"))).andExpect(content().string(containsString("Le créneau est libéré.")));
	}

	@Test
	@DisplayName("CT-88 : l’heure affichée reste celle du Bénin, quel que soit le fuseau du poste")
	void fuseau() throws Exception {
		TimeZone avant = TimeZone.getDefault();
		try {
			TimeZone.setDefault(TimeZone.getTimeZone("Asia/Tokyo"));
			jeu.reservation(jeu.awa, MERCREDI_8H);
			lire(jeu.awa, "/seances").andExpect(content().string(containsString("Mercredi 13 janvier, 8 h 00 à 8 h 30")))
					.andExpect(content().string(containsString("Heures affichées au fuseau du Bénin (UTC+1)")));
			lire(jeu.awa, "/cours/" + jeu.statistiques + "/creneaux").andExpect(content().string(containsString("Mercredi 13 janvier à 9 h 30")));
		} finally {
			TimeZone.setDefault(avant);
		}
	}
}
