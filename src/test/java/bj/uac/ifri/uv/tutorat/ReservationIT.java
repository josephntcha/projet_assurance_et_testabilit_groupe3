package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static bj.uac.ifri.uv.Jeu.MERCREDI_8H;
import static bj.uac.ifri.uv.Jeu.MERCREDI_9H;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.notification.Message;

/** Plan qualité, 4.4 : disponibilités, réservation et annulation. */
class ReservationIT extends TestIntegration {

	@Autowired
	private DisciplineService discipline;
	@Autowired
	private AgendaService agenda;

	private ResultActions reserver(long etudiant, Instant debut) throws Exception {
		return envoyer(etudiant, "/reservations", "cours", "" + jeu.statistiques, "plage", "" + jeu.mercredi, "debut", debut.toString());
	}

	private ResultActions annuler(long etudiant, long reservation) throws Exception {
		return envoyer(etudiant, "/reservations/" + reservation + "/annulation");
	}

	private ResultActions annulerCreneau(long enseignant, Instant debut) throws Exception {
		return envoyer(enseignant, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", debut.toString());
	}

	private long actives() {
		return compter("reservation", "annulee_le IS NULL AND debut > '2027-01-10'");
	}

	private ResultActions publier(String ponctuelle, String jour, String de, String a, String date) throws Exception {
		return envoyer(jeu.koffi, "/disponibilites", "ponctuelle", ponctuelle, "jour", jour, "de", de, "a", a, "date", date, "duree", "30");
	}

	@Test
	@DisplayName("CT-45, CT-46 : la plage qui en chevauche une autre est refusée avec la raison")
	void chevauchement() throws Exception {
		publier("false", "WEDNESDAY", "09:00", "11:00", "2027-02-01").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Cette plage en chevauche une autre.")))
				.andExpect(content().string(containsString("Vous êtes déjà disponible le mercredi de 8 h 00 à 10 h 00.")));
		publier("true", "WEDNESDAY", "09:00", "10:00", "2027-01-20").andExpect(status().isConflict());
		assertThat(compter("plage", "true")).isEqualTo(1);
		publier("false", "WEDNESDAY", "10:00", "11:00", "2027-02-01").andExpect(status().is3xxRedirection());
		publier("true", "WEDNESDAY", "09:00", "10:00", "2027-01-21").andExpect(status().is3xxRedirection());
		assertThat(compter("plage", "true")).isEqualTo(3);
		assertThat(base.queryForObject("SELECT heure_debut::text FROM plage ORDER BY id DESC LIMIT 1", String.class)).as("aucun décalage d’heure").isEqualTo("09:00:00");
	}

	@Test
	@DisplayName("CT-47 : la séance est confirmée, et chaque participant reçoit un email")
	void reservation() throws Exception {
		String suite = reserver(jeu.awa, MERCREDI_9H).andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
		lire(jeu.awa, suite).andExpect(content().string(containsString("Séance réservée")))
				.andExpect(content().string(containsString("Mercredi 13 janvier à 9 h 00, 30 minutes")));
		assertThat(courrier.recus()).extracting(Message::destinataire).containsExactly("awa@exemple.bj", "koffi@exemple.bj");
		assertThat(courrier.recus()).allSatisfy(message -> assertThat(message.texte()).contains("mercredi 13 janvier, de 9 h 00 à 9 h 30"));
	}

	@Test
	@DisplayName("CT-48 : non inscrite, Mariam ne réserve pas par une requête directe")
	void nonInscrite() throws Exception {
		reserver(jeu.mariam, MERCREDI_8H).andExpect(status().isForbidden());
		assertThat(actives()).isZero();
		assertThat(courrier.recus()).isEmpty();
	}

	@Test
	@DisplayName("RG-18 : un créneau déjà pris, passé, hors plage ou d’un autre enseignant est refusé")
	void creneauImpossible() throws Exception {
		reserver(jeu.awa, MERCREDI_8H);
		reserver(jeu.didier, MERCREDI_8H).andExpect(status().is3xxRedirection());
		assertThat(actives()).isEqualTo(1);
		assertThat(reserver(jeu.didier, MERCREDI_8H).andReturn().getFlashMap().values())
				.contains("Ce créneau vient d’être réservé. Choisissez-en un autre.");
		reserver(jeu.didier, instant("2027-01-06T09:00"));
		reserver(jeu.didier, instant("2027-01-13T08:10"));
		reserver(jeu.didier, instant("2027-01-14T08:00"));
		assertThat(actives()).isEqualTo(1);
		long plageRachelle = jeu.plage(jeu.rachelle, "2027-01-14", "2027-01-14", "08:00", "10:00", 30);
		envoyer(jeu.didier, "/reservations", "cours", "" + jeu.statistiques, "plage", "" + plageRachelle, "debut", "2027-01-14T07:00:00Z")
				.andExpect(status().isNotFound());
	}

	@Test
	@DisplayName("CT-51 : une seconde séance du même cours est refusée avant la première, acceptée après")
	void uneSeanceAVenir() throws Exception {
		reserver(jeu.awa, MERCREDI_8H);
		assertThat(reserver(jeu.awa, MERCREDI_9H).andReturn().getFlashMap().values()).contains("Vous avez déjà une séance à venir pour ce cours.");
		horloge.regler("2027-01-13T08:31");
		reserver(jeu.awa, MERCREDI_9H);
		assertThat(actives()).isEqualTo(2);
	}

	@Test
	@DisplayName("CT-52 : un créneau annulé par Awa est repris par Didier")
	void creneauLibere() throws Exception {
		reserver(jeu.awa, MERCREDI_8H);
		annuler(jeu.awa, jeu.numero("SELECT max(id) FROM reservation")).andExpect(status().is3xxRedirection());
		assertThat(courrier.de("koffi").getLast().sujet()).isEqualTo("Séance annulée : Statistiques 2");
		reserver(jeu.didier, MERCREDI_8H);
		assertThat(compter("reservation", "etudiant_id = ? AND debut > '2027-01-10' AND annulee_le IS NULL", jeu.didier)).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-53 : une séance commencée depuis une minute ne s’annule plus")
	void seanceCommencee() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T08:01");
		annuler(jeu.awa, seance).andExpect(status().isConflict()).andExpect(content().string(containsString("Cette séance a commencé")));
		assertThat(actives()).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-57 : la page d’annulation annonce le coût, et l’annulation tardive retire 12 points")
	void annulationTardive() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		lire(jeu.awa, "/reservations/" + seance + "/annulation").andExpect(content().string(containsString("L’annulation est gratuite jusqu’au 13 janvier à 6 h 00.")));
		horloge.regler("2027-01-13T06:01");
		lire(jeu.awa, "/reservations/" + seance + "/annulation")
				.andExpect(content().string(containsString("La séance commence dans moins de 2 heures. Votre score passera de 50 à 38.")));
		suivre(jeu.awa, annuler(jeu.awa, seance)).andExpect(status().isOk())
				.andExpect(content().string(containsString("Koffi Dossou est prévenu par email. Votre score est maintenant de 38 points.")));
		assertThat(discipline.score(jeu.awa).points()).isEqualTo(38);
		annuler(jeu.awa, seance).andExpect(status().isConflict());
	}

	@Test
	@DisplayName("CT-54 : Koffi annule 30 minutes avant : Awa est prévenue, sans perdre de point, et le créneau disparaît")
	void annulationParEnseignant() throws Exception {
		jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T07:30");
		annulerCreneau(jeu.koffi, MERCREDI_8H).andExpect(status().is3xxRedirection());
		assertThat(courrier.recus()).singleElement().satisfies(message -> {
			assertThat(message.destinataire()).isEqualTo("awa@exemple.bj");
			assertThat(message.texte()).contains("Koffi Dossou a annulé la séance du 13 janvier à 8 h 00. Vous ne perdez aucun point. Choisissez un autre créneau");
		});
		assertThat(discipline.score(jeu.awa).points()).isEqualTo(50);
		LocalDate jour = LocalDate.of(2027, 1, 13);
		assertThat(agenda.places(jeu.koffi, jour, jour)).extracting(Place::debut).doesNotContain(MERCREDI_8H).hasSize(3);
		lire(jeu.awa, "/seances").andExpect(content().string(containsString("Annulée par l’enseignant")));
		reserver(jeu.didier, MERCREDI_8H);
		assertThat(compter("reservation", "etudiant_id = ? AND debut > '2027-01-10'", jeu.didier)).isZero();
		annulerCreneau(jeu.koffi, MERCREDI_8H).andExpect(status().is3xxRedirection());
		assertThat(courrier.recus()).as("un second clic ne renvoie pas d’email").hasSize(1);
		annulerCreneau(jeu.koffi, instant("2027-01-13T07:00")).andExpect(status().isConflict());
	}

	@Test
	@DisplayName("CT-56 : retirer le cours garde la séance, qu’Awa peut rejoindre ou annuler")
	void coursRetire() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		String suite = envoyer(jeu.awa, "/parcours/" + jeu.statistiques + "/retrait").andReturn().getFlashMap().toString();
		assertThat(suite).contains("13 janvier");
		horloge.regler("2027-01-13T07:50");
		lire(jeu.awa, "/seances/" + seance + "/salle?entree=oui").andExpect(status().isOk()).andExpect(content().string(containsString("data-jeton")));
		annuler(jeu.awa, seance).andExpect(status().is3xxRedirection());
	}

	@Test
	@DisplayName("EF-17 : l’agenda montre la semaine du prochain créneau libre et marque les créneaux pris")
	void agenda() throws Exception {
		jeu.reservation(jeu.didier, MERCREDI_8H);
		lire(jeu.awa, "/cours/" + jeu.statistiques + "/creneaux").andExpect(content().string(containsString("Semaine du 11 janvier au 15 janvier")))
				.andExpect(content().string(containsString("Mercredi 13 janvier à 8 h 00 pris")));
		horloge.regler("2027-01-13T10:00");
		assertThat(agenda.semaine(jeu.koffi, null).lundi()).isEqualTo(LocalDate.of(2027, 1, 18));
		assertThat(agenda.semaine(jeu.koffi, LocalDate.of(2026, 1, 1)).lundi()).as("jamais une semaine passée").isEqualTo(LocalDate.of(2027, 1, 11));
	}

	@Test
	@DisplayName("EF-20 : une séance réservée dans plus de deux semaines est visible, avec le score, et peut être annulée")
	void seanceLointaine() throws Exception {
		jeu.reservation(jeu.awa, instant("2027-03-24T08:00"));
		lire(jeu.koffi, "/seances").andExpect(status().isOk()).andExpect(content().string(containsString("Mercredi 24 mars")))
				.andExpect(content().string(containsString("Awa Kora, Statistiques 2"))).andExpect(content().string(containsString("Score 50 sur 50")));
		annulerCreneau(jeu.koffi, instant("2027-03-24T08:00")).andExpect(status().is3xxRedirection());
		assertThat(courrier.de("awa")).hasSize(1);
	}

	@Test
	@DisplayName("EF-19 : un créneau libre dans plus de deux semaines s’atteint avec « Créneaux suivants »")
	void creneauLibreLointain() throws Exception {
		String lointain = "value=\"" + instant("2027-02-03T08:00") + "\"";
		lire(jeu.koffi, "/seances").andExpect(content().string(not(containsString(lointain))))
				.andExpect(content().string(containsString("href=\"/seances?depuis=2027-01-25\"")));
		lire(jeu.koffi, "/seances?depuis=2027-01-25").andExpect(status().isOk()).andExpect(content().string(containsString(lointain)))
				.andExpect(content().string(containsString("href=\"/seances?depuis=2027-01-11\"")));
		lire(jeu.koffi, "/seances?depuis=2020-01-01").andExpect(status().isOk()).andExpect(content().string(containsString("Mercredi 13 janvier")));
		lire(jeu.koffi, "/seances?depuis=9999-12-31").andExpect(status().isOk());
	}

	@Test
	@DisplayName("RG-40 : Awa ne réserve pas deux séances qui se passent en même temps")
	void seancesEnMemeTemps() throws Exception {
		jeu.suivre(jeu.awa, jeu.python);
		long plageRachelle = jeu.plage(jeu.rachelle, "2027-01-13", "2027-01-13", "07:30", "10:30", 60);
		reserver(jeu.awa, MERCREDI_8H).andExpect(status().is3xxRedirection());
		String[] pendant = { "cours", "" + jeu.python, "plage", "" + plageRachelle, "debut", "2027-01-13T06:30:00Z" };
		assertThat(envoyer(jeu.awa, "/reservations", pendant).andReturn().getFlashMap().values()).contains("Vous avez déjà une séance à cette heure.");
		assertThat(actives()).isEqualTo(1);
		envoyer(jeu.awa, "/reservations", "cours", "" + jeu.python, "plage", "" + plageRachelle, "debut", "2027-01-13T07:30:00Z");
		assertThat(actives()).as("8 h 30 commence quand 8 h 00 finit").isEqualTo(2);
	}

	@Test
	@DisplayName("RG-40 : une séance annulée, par l’étudiant ou par l’enseignant, libère son heure")
	void heureLiberee() throws Exception {
		jeu.suivre(jeu.awa, jeu.python);
		long plageRachelle = jeu.plage(jeu.rachelle, "2027-01-13", "2027-01-20", "08:00", "10:00", 60);
		annuler(jeu.awa, jeu.reservation(jeu.awa, MERCREDI_8H)).andExpect(status().is3xxRedirection());
		envoyer(jeu.awa, "/reservations", "cours", "" + jeu.python, "plage", "" + plageRachelle, "debut", MERCREDI_8H.toString());
		assertThat(actives()).isEqualTo(1);
		envoyer(jeu.rachelle, "/creneaux/annulation", "plage", "" + plageRachelle, "debut", MERCREDI_8H.toString()).andExpect(status().is3xxRedirection());
		reserver(jeu.awa, MERCREDI_8H);
		assertThat(actives()).isEqualTo(2);
	}

	@Test
	@DisplayName("EF-18 : si l’annulation devient payante entre la page et le clic, le nouveau coût est annoncé avant")
	void coutQuiChange() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T05:59");
		lire(jeu.awa, "/reservations/" + seance + "/annulation").andExpect(content().string(containsString("gratuite jusqu’au 13 janvier à 6 h 00")))
				.andExpect(content().string(containsString("name=\"cout\" value=\"0\"")));
		horloge.regler("2027-01-13T06:01");
		String page = "/reservations/" + seance + "/annulation";
		suivre(jeu.awa, envoyer(jeu.awa, page, "cout", "0")).andExpect(content().string(containsString("L’annulation n’est plus gratuite.")))
				.andExpect(content().string(containsString("Annuler et perdre 12 points")));
		assertThat(actives()).isEqualTo(1);
		envoyer(jeu.awa, page, "cout", "12").andExpect(redirectedUrl("/seances"));
		assertThat(actives()).isZero();
	}

	@Test
	@DisplayName("EF-16 : une plage dont tous les créneaux sont passés est refusée")
	void plageDejaPassee() throws Exception {
		publier("true", "MONDAY", "07:00", "08:30", "2027-01-11").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Cette plage est déjà passée.")));
		publier("false", "MONDAY", "07:00", "09:00", "2027-01-11").andExpect(status().isConflict());
		assertThat(compter("plage", "true")).isEqualTo(1);
		publier("true", "MONDAY", "08:00", "10:00", "2027-01-11").andExpect(status().is3xxRedirection());
	}

	@Test
	@DisplayName("CT-86 : le nom d’un créneau pris contient le texte affiché, et la semaine va jusqu’au dernier jour montré")
	void nomDuCreneau() throws Exception {
		jeu.reservation(jeu.didier, MERCREDI_8H);
		jeu.plage(jeu.koffi, "2027-05-01", "2027-05-01", "08:00", "09:00", 30); // un samedi
		lire(jeu.awa, "/cours/" + jeu.statistiques + "/creneaux").andExpect(content().string(containsString("aria-label=\"Mercredi 13 janvier à 8 h 00 pris\"")))
				.andExpect(content().string(containsString("Semaine du 11 janvier au 15 janvier 2027")));
		lire(jeu.awa, "/cours/" + jeu.statistiques + "/creneaux?semaine=2027-04-26")
				.andExpect(content().string(containsString("Semaine du 26 avril au 1er mai 2027"))).andExpect(content().string(containsString(">Samedi 1er<")));
	}

	@Test
	@DisplayName("ENF-08 : une date impossible donne une page claire, pas une erreur du serveur")
	void dateImpossible() throws Exception {
		String jamais = Instant.MAX.toString();
		envoyer(jeu.awa, "/reservations", "cours", "" + jeu.statistiques, "plage", "" + jeu.mercredi, "debut", jamais).andExpect(status().is4xxClientError());
		envoyer(jeu.koffi, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", jamais).andExpect(status().is4xxClientError());
	}

	@Test
	@DisplayName("RG-40 : une séance réservée plus tard ne bloque pas celle qui finit quand elle commence")
	void seanceJusteAvant() throws Exception {
		jeu.suivre(jeu.awa, jeu.python);
		long plageRachelle = jeu.plage(jeu.rachelle, "2027-01-13", "2027-01-13", "07:00", "10:00", 60);
		reserver(jeu.awa, MERCREDI_8H).andExpect(status().is3xxRedirection());
		String[] champs = { "cours", "" + jeu.python, "plage", "" + plageRachelle, "debut", "2027-01-13T06:00:00Z" };
		assertThat(envoyer(jeu.awa, "/reservations", champs).andReturn().getFlashMap().values()).doesNotContain("Vous avez déjà une séance à cette heure.");
		assertThat(actives()).as("7 h à 8 h, puis 8 h à 8 h 30").isEqualTo(2);
	}

	@Test
	@DisplayName("EF-16 : une plage ponctuelle à plus d’un an est refusée, celle du dernier jour est visible par l’enseignant")
	void plagePonctuelleLointaine() throws Exception {
		publier("true", "MONDAY", "08:00", "09:00", "2028-01-12").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Cette date est trop lointaine.")));
		assertThat(compter("plage", "date_debut > '2028-01-01'")).isZero();
		publier("true", "MONDAY", "08:00", "09:00", "2028-01-11").andExpect(status().is3xxRedirection());
		lire(jeu.koffi, "/seances?depuis=2028-01-11").andExpect(content().string(containsString("value=\"" + instant("2028-01-11T08:00") + "\"")));
	}

	@Test
	@DisplayName("EF-19 : au bout d’un an, « Créneaux suivants » disparaît au lieu de revenir à la même page")
	void derniereQuinzaine() throws Exception {
		lire(jeu.koffi, "/seances?depuis=2028-01-04").andExpect(content().string(containsString("href=\"/seances?depuis=2028-01-11\"")));
		lire(jeu.koffi, "/seances?depuis=2028-01-11").andExpect(status().isOk()).andExpect(content().string(not(containsString("Créneaux suivants"))))
				.andExpect(content().string(containsString("Créneaux précédents")));
	}

	@Test
	@DisplayName("EF-19 : annuler un créneau lointain ramène à la page où il se trouvait")
	void retourApresAnnulation() throws Exception {
		lire(jeu.koffi, "/seances?depuis=2027-01-25").andExpect(content().string(containsString("name=\"depuis\" value=\"2027-01-25\"")));
		envoyer(jeu.koffi, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", instant("2027-02-03T08:00").toString(), "depuis", "2027-01-25")
				.andExpect(redirectedUrl("/seances?depuis=2027-01-25"));
		annulerCreneau(jeu.koffi, MERCREDI_8H).andExpect(redirectedUrl("/seances"));
		lire(jeu.koffi, "/seances").andExpect(content().string(not(containsString("name=\"depuis\""))));
	}
}
