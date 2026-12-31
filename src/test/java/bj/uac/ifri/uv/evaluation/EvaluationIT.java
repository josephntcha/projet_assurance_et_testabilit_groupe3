package bj.uac.ifri.uv.evaluation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Duration;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.commun.AccesRefuse;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Plan qualité, 4.3 : QCM d'orientation et examen final. */
class EvaluationIT extends TestIntegration {

	@Autowired
	private ExamenService examens;
	@Autowired
	private EpreuveService epreuves;
	private long deux;
	private long huit;

	/** Un examen sur 10 points : une question à 2 points, une autre à 8. */
	private void ecrireExamen() {
		deux = jeu.question(jeu.statistiques, "Question à deux points", 2);
		huit = jeu.question(jeu.statistiques, "Question à huit points", 8);
	}

	private long commencer() throws Exception {
		String adresse = envoyer(jeu.awa, "/cours/" + jeu.statistiques + "/examen").andExpect(status().is3xxRedirection())
				.andReturn().getResponse().getRedirectedUrl();
		return Long.parseLong(adresse.substring(adresse.lastIndexOf('/') + 1));
	}

	private ResultActions rendre(long tentative, int choixDeux, int choixHuit) throws Exception {
		return envoyer(jeu.awa, "/tentatives/" + tentative, "q" + deux, "" + choixDeux, "q" + huit, "" + choixHuit);
	}

	private EtatExamen etat() {
		return examens.etat(jeu.awa, jeu.statistiques);
	}

	@Test
	@DisplayName("CT-28 : 8 points sur 10 donnent 80 % et valident le cours")
	void passage() throws Exception {
		ecrireExamen();
		long tentative = commencer();
		rendre(tentative, 2, 1).andExpect(status().is3xxRedirection());
		lire(jeu.awa, "/tentatives/" + tentative).andExpect(content().string(containsString("80 %")))
				.andExpect(content().string(containsString("Cours validé"))).andExpect(content().string(containsString("8 points sur 10")));
		assertThat(compter("cours_valide", "etudiant_id = ? AND cours_id = ? AND meilleure_note = 80", jeu.awa, jeu.statistiques)).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-29 : une question sans bonne réponse, puis avec deux, est refusée")
	void bonneReponseUnique() throws Exception {
		String adresse = "/enseignant/cours/" + jeu.statistiques + "/questions";
		envoyer(jeu.koffi, adresse, "enonce", "2 + 2 ?", "points", "2", "reponses", "4", "reponses", "5").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Il faut une seule bonne réponse."))).andExpect(content().string(containsString("2 + 2 ?")));
		envoyer(jeu.koffi, adresse, "enonce", "2 + 2 ?", "points", "2", "reponses", "4", "reponses", "5", "bonnes", "0", "bonnes", "1")
				.andExpect(status().isConflict());
		assertThat(compter("question", "true")).isZero();
		envoyer(jeu.koffi, adresse, "enonce", "2 + 2 ?", "points", "2", "reponses", "4", "reponses", "5", "bonnes", "0").andExpect(status().is3xxRedirection());
		assertThat(compter("question", "points = 2")).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-30 : la page de l’examen ne contient pas les bonnes réponses")
	void bonnesReponsesCachees() throws Exception {
		ecrireExamen();
		String page = lire(jeu.awa, "/tentatives/" + commencer()).andReturn().getResponse().getContentAsString();
		assertThat(page).contains("Question à huit points", "Réponse 1").doesNotContainIgnoringCase("correcte").doesNotContainIgnoringCase("bonne réponse");
		String choix = page.replaceAll("(?s).*?(<label class=\"choix\">.*?</label>)", "$1");
		assertThat(choix.replaceAll("value=\"\\d\"", "").replaceAll("Réponse \\d", "").replace("name=\"q" + deux + "\"", "").replace("name=\"q" + huit + "\"", ""))
				.as("les réponses ne diffèrent que par leur numéro et leur texte").startsWith("<label class=\"choix\"><input type=\"radio\"");
		assertThat(page.split("checked").length).as("rien n’est coché d’avance").isEqualTo(1);
	}

	@Test
	@DisplayName("CT-34 : quitter puis recommencer : la première tentative vaut 0, et l’on est à la tentative 2")
	void abandon() throws Exception {
		ecrireExamen();
		commencer();
		horloge.avancer(Duration.ofMinutes(5));
		lire(jeu.awa, "/cours/" + jeu.statistiques + "/examen").andExpect(content().string(containsString("Tentative 2 sur 3.")));
		long seconde = commencer();
		lire(jeu.awa, "/tentatives/" + seconde).andExpect(content().string(containsString("Tentative 2 sur 3.")));
		assertThat(jeu.numero("SELECT min(points_obtenus) FROM note_tentative WHERE etudiant_id = ?", jeu.awa)).isZero();
	}

	@Test
	@DisplayName("CT-35 : recharger la page garde la tentative 1")
	void rechargement() throws Exception {
		ecrireExamen();
		long tentative = commencer();
		lire(jeu.awa, "/tentatives/" + tentative);
		lire(jeu.awa, "/tentatives/" + tentative).andExpect(content().string(containsString("Tentative 1 sur 3.")));
		assertThat(compter("tentative", "etudiant_id = ?", jeu.awa)).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-31 : après trois échecs, le refus donne la date de réouverture, puis l’examen rouvre")
	void troisEchecs() throws Exception {
		ecrireExamen();
		for (int i = 0; i < 3; i++) {
			rendre(commencer(), 1, 2);
		}
		assertThat(etat().meilleure().pourcentage()).isEqualTo(20);
		horloge.avancer(Duration.ofHours(48).minusMinutes(1));
		envoyer(jeu.awa, "/cours/" + jeu.statistiques + "/examen").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Vous avez utilisé vos 3 tentatives.")))
				.andExpect(content().string(containsString("L’examen rouvre le 13 janvier à 9 h 00.")));
		horloge.avancer(Duration.ofMinutes(1));
		commencer();
	}

	@Test
	@DisplayName("CT-32 : cours validé et 3 tentatives utilisées : l’examen reste fermé après 48 heures")
	void examenFerme() throws Exception {
		ecrireExamen();
		rendre(commencer(), 1, 2);
		rendre(commencer(), 2, 1);
		rendre(commencer(), 2, 2);
		horloge.avancer(Duration.ofDays(3));
		envoyer(jeu.awa, "/cours/" + jeu.statistiques + "/examen").andExpect(status().isConflict())
				.andExpect(content().string(containsString("L’examen est fermé")));
		assertThat(etat().meilleure().pourcentage()).isEqualTo(80);
		lire(jeu.awa, "/cours/" + jeu.statistiques + "/examen").andExpect(content().string(containsString("Cours validé à 80 %")));
	}

	@Test
	@DisplayName("CT-37 : une ancienne tentative ne peut plus être rendue, et sa note reste à 0")
	void ancienneTentative() throws Exception {
		ecrireExamen();
		long ancienne = commencer();
		commencer();
		rendre(ancienne, 1, 1).andExpect(status().isConflict()).andExpect(content().string(containsString("terminée ou abandonnée")));
		assertThat(jeu.numero("SELECT points_obtenus FROM note_tentative WHERE tentative_id = ?", ancienne)).isZero();
		lire(jeu.awa, "/tentatives/" + ancienne).andExpect(content().string(containsString("Tentative abandonnée")));
	}

	@Test
	@DisplayName("RG-36 : une tentative rendue ne peut pas être rendue une seconde fois")
	void secondEnvoi() throws Exception {
		ecrireExamen();
		long tentative = commencer();
		rendre(tentative, 2, 2);
		rendre(tentative, 1, 1).andExpect(status().isConflict());
		assertThat(etat().meilleure().pourcentage()).isZero();
	}

	@Test
	@DisplayName("CT-38 : retirer ou modifier une question après le passage ne change pas la note")
	void questionRetiree() throws Exception {
		ecrireExamen();
		rendre(commencer(), 2, 1);
		String adresse = "/enseignant/cours/" + jeu.statistiques + "/questions";
		envoyer(jeu.koffi, adresse, "question", "" + deux, "retirer", "true").andExpect(status().is3xxRedirection());
		envoyer(jeu.koffi, adresse, "question", "" + huit, "enonce", "Nouvel énoncé", "points", "3", "reponses", "a", "reponses", "b", "bonnes", "1")
				.andExpect(status().is3xxRedirection());
		assertThat(etat().meilleure().pourcentage()).isEqualTo(80);
		assertThat(base.queryForList("SELECT enonce FROM question WHERE retiree_le IS NULL", String.class)).containsExactly("Nouvel énoncé");
	}

	@Test
	@DisplayName("EF-14 : une question jamais posée est simplement réécrite")
	void questionReecrite() throws Exception {
		ecrireExamen();
		envoyer(jeu.koffi, "/enseignant/cours/" + jeu.statistiques + "/questions", "question", "" + huit, "enonce", "Nouvel énoncé", "points", "3",
				"reponses", "a", "reponses", "b", "bonnes", "1").andExpect(status().is3xxRedirection());
		assertThat(compter("question", "true")).isEqualTo(2);
		assertThat(compter("proposition", "question_id = ? AND texte = 'b' AND correcte", huit)).isEqualTo(1);
	}

	@Test
	@DisplayName("EF-15 : sans question ou sans inscription, l’examen ne commence pas")
	void examenImpossible() throws Exception {
		envoyer(jeu.awa, "/cours/" + jeu.statistiques + "/examen").andExpect(status().isConflict());
		ecrireExamen();
		envoyer(jeu.mariam, "/cours/" + jeu.statistiques + "/examen").andExpect(status().isForbidden());
		assertThatThrownBy(() -> epreuves.questions(jeu.mariam, jeu.statistiques)).isInstanceOf(AccesRefuse.class);
		assertThat(compter("tentative", "true")).isZero();
	}

	private void orientationPython() {
		jeu.cursus("Données", jeu.python, jeu.statistiques);
		for (int i = 1; i <= 3; i++) {
			jeu.question(jeu.python, "Orientation " + i, null);
		}
	}

	@Test
	@DisplayName("CT-40 : le QCM pose 3 questions ; le cours sans question est proposé, le brouillon n’apparaît pas")
	void orientation() throws Exception {
		orientationPython();
		long brouillon = jeu.cours(jeu.koffi, "Brouillon secret");
		base.update("UPDATE cours SET publie_le = NULL WHERE id = ?", brouillon);
		long cursus = jeu.numero("SELECT id FROM cursus");
		base.update("INSERT INTO cursus_cours VALUES (?, ?, 3)", cursus, brouillon);

		String page = lire(jeu.awa, "/orientation/" + jeu.domaine).andReturn().getResponse().getContentAsString();
		assertThat(page.split("<fieldset").length - 1).isEqualTo(3);
		String resultat = envoyer(jeu.awa, "/orientation/" + jeu.domaine).andReturn().getResponse().getContentAsString();
		assertThat(resultat).contains("2 cours pour vous", "Python", "Statistiques 2", "Ce cours n’a pas de question d’orientation")
				.doesNotContain("Brouillon secret");
	}

	@Test
	@DisplayName("CT-41 : un cours jugé acquis par le QCM n’est pas validé")
	void acquisNonValide() throws Exception {
		orientationPython();
		Long[] questions = base.queryForList("SELECT id FROM question ORDER BY id", Long.class).toArray(Long[]::new);
		envoyer(jeu.awa, "/orientation/" + jeu.domaine, "q" + questions[0], "1", "q" + questions[1], "1", "q" + questions[2], "2")
				.andExpect(content().string(containsString("Déjà acquis, donc non proposé : Python"))).andExpect(content().string(containsString("1 cours pour vous")));
		long cursus = jeu.numero("SELECT id FROM cursus");
		envoyer(jeu.awa, "/cursus/" + cursus + "/inscription");
		lire(jeu.awa, "/cursus/" + cursus).andExpect(content().string(containsString("0 cours validé sur 2")));

		envoyer(jeu.awa, "/orientation/" + jeu.domaine, "choisir", "oui", "cours", "" + jeu.python).andExpect(status().is3xxRedirection());
		assertThat(compter("parcours_cours", "etudiant_id = ? AND cours_id = ?", jeu.awa, jeu.python)).isEqualTo(1);
	}

	@Test
	@DisplayName("EF-11 : un cours n’a pas plus de 3 questions d’orientation")
	void troisQuestions() throws Exception {
		orientationPython();
		envoyer(jeu.rachelle, "/enseignant/cours/" + jeu.python + "/questions", "orientation", "true", "enonce", "Une de trop", "reponses", "a",
				"reponses", "b", "bonnes", "0").andExpect(status().isConflict()).andExpect(content().string(containsString("déjà ses 3 questions")));
	}

	@Test
	@DisplayName("ENF-08 : un énoncé tient en 2 000 caractères et une réponse en 1 000, comme dans le formulaire")
	void questionTropLongue() throws Exception {
		String adresse = "/enseignant/cours/" + jeu.statistiques + "/questions";
		envoyer(jeu.koffi, adresse, "enonce", "a".repeat(2001), "points", "1", "reponses", "x", "reponses", "y", "bonnes", "0")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("Écrivez 2000 caractères au maximum.")));
		envoyer(jeu.koffi, adresse, "enonce", "?", "points", "1", "reponses", "x", "reponses", "b".repeat(1001), "bonnes", "0")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("Écrivez 1000 caractères au maximum.")));
		assertThat(compter("question", "true")).isZero();
		envoyer(jeu.koffi, adresse, "enonce", "a".repeat(2000), "points", "1", "reponses", "x", "reponses", "b".repeat(1000), "bonnes", "0")
				.andExpect(status().is3xxRedirection());
	}

	@Test
	@DisplayName("ENF-08 : un caractère invisible dans une question est retiré, et une réponse qui ne contient que lui est ignorée")
	void questionCaractereNul() throws Exception {
		envoyer(jeu.koffi, "/enseignant/cours/" + jeu.statistiques + "/questions", "enonce", "2\0 + 2 ?", "points", "1", "reponses", "\0", "reponses", "4",
				"reponses", "5", "bonnes", "1").andExpect(status().is3xxRedirection());
		assertThat(compter("question", "enonce = '2 + 2 ?'")).isEqualTo(1);
		assertThat(compter("proposition", "true")).isEqualTo(2);
	}
}
