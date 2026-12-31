package bj.uac.ifri.uv.catalogue;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.fichier.PdfSimple;

/** Plan qualité, 4.2 : catalogue, cursus et parcours. */
class CatalogueIT extends TestIntegration {

	private ResultActions joindre(byte[] contenu, String nom) throws Exception {
		return web.perform(multipart("/enseignant/cours/" + jeu.statistiques).file(new MockMultipartFile("fichier", nom, "application/pdf", contenu))
				.param("action", "AJOUTER_PDF").param("titrePdf", "").param("titre", "Statistiques 2").param("description", "Une description.")
				.with(user(personne(jeu.koffi))).with(csrf()));
	}

	private ResultActions modifier(String action, String... champs) throws Exception {
		String[] tous = java.util.stream.Stream.concat(java.util.stream.Stream.of("action", action, "titre", "Statistiques 2", "description",
				"Une description."), java.util.Arrays.stream(champs)).toArray(String[]::new);
		return envoyer(jeu.koffi, "/enseignant/cours/" + jeu.statistiques, tous);
	}

	private ResultActions administrer(String... champs) throws Exception {
		return envoyer(jeu.admin, "/admin/catalogue", champs);
	}

	@Test
	@DisplayName("CT-13 : un brouillon est invisible, puis le cours publié apparaît tout de suite au catalogue")
	void publication() throws Exception {
		envoyer(jeu.koffi, "/enseignant/cours", "titre", "Algèbre").andExpect(status().is3xxRedirection());
		long cours = jeu.numero("SELECT id FROM cours WHERE titre = 'Algèbre'");
		web.perform(get("/cours/" + cours)).andExpect(status().isNotFound());
		lire(jeu.koffi, "/cours/" + cours).andExpect(status().isOk());

		envoyer(jeu.koffi, "/enseignant/cours/" + cours, "action", "PUBLIER", "titre", "Algèbre", "description", " ")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("Il manque une description.")));
		envoyer(jeu.koffi, "/enseignant/cours/" + cours, "action", "PUBLIER", "titre", "Algèbre", "description", "Groupes et anneaux.")
				.andExpect(status().is3xxRedirection());
		web.perform(get("/cours/" + cours)).andExpect(status().isOk()).andExpect(content().string(containsString("Groupes et anneaux.")));
		web.perform(get("/")).andExpect(content().string(containsString("Algèbre")));
	}

	@Test
	@DisplayName("CT-14 : un PDF et un lien https sont acceptés, un .exe renommé en .pdf est refusé")
	void ressources() throws Exception {
		joindre(PdfSimple.page("Cours", "Texte"), "chapitre 1.pdf").andExpect(status().is3xxRedirection());
		modifier("AJOUTER_LIEN", "titreLien", "Site", "url", "https://exemple.bj/page").andExpect(status().is3xxRedirection());
		joindre("MZ\0\0programme".getBytes(), "chapitre 2.pdf").andExpect(status().isConflict())
				.andExpect(content().string(containsString("n’est pas un fichier PDF")));
		modifier("AJOUTER_LIEN", "titreLien", "Piège", "url", "javascript:alert(1)").andExpect(status().isConflict());
		modifier("AJOUTER_LIEN", "titreLien", "Non chiffré", "url", "http://exemple.bj").andExpect(status().isConflict());
		assertThat(base.queryForList("SELECT titre FROM ressource ORDER BY id", String.class)).containsExactly("chapitre 1", "Site");

		long pdf = jeu.numero("SELECT min(id) FROM ressource");
		lire(jeu.awa, "/ressources/" + pdf).andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));
		lire(jeu.awa, "/ressources/" + (pdf + 1)).andExpect(header().string("Location", "https://exemple.bj/page"));
		modifier("RETIRER_RESSOURCE:" + pdf).andExpect(status().is3xxRedirection());
		assertThat(compter("ressource", "true")).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-13 : un cours publié garde toujours une description")
	void descriptionGardee() throws Exception {
		String page = "/enseignant/cours/" + jeu.statistiques;
		envoyer(jeu.koffi, page, "action", "ENREGISTRER", "titre", "Statistiques 2", "description", "Tests d’hypothèse.").andExpect(status().is3xxRedirection());
		envoyer(jeu.koffi, page, "action", "ENREGISTRER", "titre", "Statistiques 2", "description", " ").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Il manque une description.")));
		web.perform(get("/cours/" + jeu.statistiques)).andExpect(content().string(containsString("Tests d’hypothèse.")));
	}

	@Test
	@DisplayName("CT-14 : un lien s’ouvre à l’adresse exacte qui a été collée, et une adresse impossible à ouvrir est refusée")
	void liensExternes() throws Exception {
		String[] adresses = { "https://fr.wikipedia.org/wiki/M%C3%A9diane_(statistiques)", "https://exemple.bj/mon%20cours.html",
				"https://www.youtube.com/watch?v=abc&t=10s", "https://exemple.bj/page?q=caf%C3%A9#partie-2", "https://mon_site.exemple.bj:8443/#/cours#fin" };
		for (String adresse : adresses) {
			ouvrirLien(adresse, adresse);
		}
		ouvrirLien("https://exemple.bj/Médiane|{1}[2]_100%", "https://exemple.bj/M%C3%A9diane%7C%7B1%7D%5B2%5D_100%25");
		for (String adresse : new String[] { "http://exemple.bj", "https://exemple.bj:abc/x.y", "https://exemple.bj\"onclick=x" }) {
			modifier("AJOUTER_LIEN", "titreLien", "Piège", "url", adresse).andExpect(status().isConflict())
					.andExpect(content().string(containsString("Cette adresse n’est pas acceptée.")));
		}
		assertThat(compter("ressource", "true")).isEqualTo(adresses.length + 1);
	}

	private void ouvrirLien(String collee, String ouverte) throws Exception {
		modifier("AJOUTER_LIEN", "titreLien", "Site", "url", collee).andExpect(status().is3xxRedirection());
		lire(jeu.koffi, "/ressources/" + jeu.numero("SELECT max(id) FROM ressource")).andExpect(header().string("Location", ouverte));
	}

	@Test
	@DisplayName("CT-15 : un prérequis de la plateforme est un lien, un autre est un simple titre")
	void prerequis() throws Exception {
		modifier("AJOUTER_PREREQUIS", "prerequis", "statistiques 1").andExpect(status().is3xxRedirection());
		modifier("AJOUTER_PREREQUIS", "prerequis", "Probabilités de base").andExpect(status().is3xxRedirection());
		web.perform(get("/cours/" + jeu.statistiques)).andExpect(content().string(containsString("href=\"/cours/" + jeu.statistiques1 + "\">Statistiques 1</a>")))
				.andExpect(content().string(containsString("Probabilités de base"))).andExpect(content().string(not(containsString(">Probabilités de base</a>"))));
		modifier("RETIRER_PREREQUIS:Probabilités de base");
		modifier("RETIRER_PREREQUIS:Statistiques 1");
		assertThat(compter("prerequis_cours", "true") + compter("prerequis_externe", "true")).isZero();
	}

	@Test
	@DisplayName("CT-16 : un même cours rangé dans deux cursus garde un seul enseignant")
	void deuxCursus() throws Exception {
		administrer("action", "CREER_DOMAINE", "nom", "Informatique").andExpect(status().is3xxRedirection());
		long domaine = jeu.numero("SELECT id FROM domaine WHERE nom = 'Informatique'");
		administrer("action", "CREER_SOUS_FILIERE", "id", "" + domaine, "nom", "Programmation").andExpect(status().is3xxRedirection());
		long filiere = jeu.numero("SELECT id FROM sous_filiere WHERE nom = 'Programmation'");
		for (String titre : new String[] { "Web", "Données" }) {
			administrer("action", "CREER_CURSUS", "id", "" + filiere, "nom", titre, "description", "Un cursus.").andExpect(status().is3xxRedirection());
			long cursus = jeu.numero("SELECT id FROM cursus WHERE titre = ?", titre);
			administrer("action", "RANGER", "id", "" + cursus, "cursus", "" + cursus, "cours", "" + jeu.python).andExpect(status().is3xxRedirection());
			web.perform(get("/cursus/" + cursus)).andExpect(content().string(containsString("Python")))
					.andExpect(content().string(containsString("Rachelle Agbo")));
		}
		assertThat(compter("cours", "titre = 'Python'")).isEqualTo(1);
	}

	@Test
	@DisplayName("EF-04 : on renomme librement, on ne supprime que ce qui est vide, et un nom en double est refusé")
	void arborescence() throws Exception {
		long cursus = jeu.cursus("Données", jeu.python);
		long filiere = jeu.numero("SELECT sous_filiere_id FROM cursus WHERE id = ?", cursus);
		administrer("action", "RENOMMER_DOMAINE", "id", "" + jeu.domaine, "nom", "Maths").andExpect(status().is3xxRedirection());
		administrer("action", "RENOMMER_SOUS_FILIERE", "id", "" + filiere, "nom", "Stats").andExpect(status().is3xxRedirection());
		administrer("action", "DECRIRE_CURSUS", "id", "" + cursus, "nom", "Data", "description", "Autre texte.").andExpect(status().is3xxRedirection());
		web.perform(get("/")).andExpect(content().string(containsString("Autre texte.")));
		administrer("action", "CREER_DOMAINE", "nom", "Maths").andExpect(status().isConflict());
		administrer("action", "CREER_DOMAINE", "nom", " ").andExpect(status().isConflict());

		administrer("action", "SUPPRIMER_DOMAINE", "id", "" + jeu.domaine).andExpect(status().isConflict());
		administrer("action", "SUPPRIMER_SOUS_FILIERE", "id", "" + filiere).andExpect(status().isConflict());
		envoyer(jeu.mariam, "/cursus/" + cursus + "/inscription");
		administrer("action", "SUPPRIMER_CURSUS", "id", "" + cursus).andExpect(status().isConflict())
				.andExpect(content().string(containsString("Des étudiants suivent ce cursus.")));
		base.update("DELETE FROM inscription_cursus");
		administrer("action", "RETIRER", "id", "" + cursus, "cursus", "" + cursus, "cours", "" + jeu.python).andExpect(status().is3xxRedirection());
		administrer("action", "SUPPRIMER_CURSUS", "id", "" + cursus).andExpect(status().is3xxRedirection());
		administrer("action", "SUPPRIMER_SOUS_FILIERE", "id", "" + filiere).andExpect(status().is3xxRedirection());
		administrer("action", "SUPPRIMER_DOMAINE", "id", "" + jeu.domaine).andExpect(status().is3xxRedirection());
		assertThat(compter("domaine", "true")).isZero();
	}

	@Test
	@DisplayName("CT-17 : le cours 2 descendu d’une place donne l’ordre 1, 3, 2 sans position en double")
	void ordre() throws Exception {
		long cursus = jeu.cursus("Données", jeu.statistiques1, jeu.python, jeu.statistiques);
		envoyer(jeu.admin, "/admin/cursus/" + cursus + "/ordre", "cours", "" + jeu.statistiques1, "cours", "" + jeu.statistiques, "cours", "" + jeu.python)
				.andExpect(status().is3xxRedirection());
		assertThat(base.queryForList("SELECT cours_id FROM cursus_cours WHERE cursus_id = ? ORDER BY position", Long.class, cursus))
				.containsExactly(jeu.statistiques1, jeu.statistiques, jeu.python);
		assertThat(jeu.numero("SELECT count(DISTINCT position) FROM cursus_cours WHERE cursus_id = ?", cursus)).isEqualTo(3);
		envoyer(jeu.admin, "/admin/cursus/" + cursus + "/ordre", "cours", "" + jeu.python).andExpect(status().isConflict());
	}

	@Test
	@DisplayName("CT-19 : un cours pas encore rangé est sous « Autres cours », puis il n’y est plus")
	void autresCours() throws Exception {
		lire(jeu.admin, "/admin/catalogue").andExpect(content().string(containsString("Autres cours")));
		String avant = web.perform(get("/")).andReturn().getResponse().getContentAsString();
		assertThat(avant.substring(avant.indexOf("Autres cours"))).contains("Python");
		jeu.cursus("Données", jeu.python);
		String apres = web.perform(get("/")).andReturn().getResponse().getContentAsString();
		assertThat(apres.substring(apres.indexOf("Autres cours"))).doesNotContain("Python").contains("Statistiques 1");
	}

	@Test
	@DisplayName("CT-20 : non inscrite, Mariam n’ouvre pas une ressource et lit comment s’inscrire")
	void ressourceFermee() throws Exception {
		joindre(PdfSimple.page("Cours", "Texte"), "chapitre 1.pdf");
		long ressource = jeu.numero("SELECT id FROM ressource");
		lire(jeu.mariam, "/ressources/" + ressource).andExpect(status().isForbidden())
				.andExpect(content().string(containsString("Inscrivez-vous à ce cours pour ouvrir ses ressources.")));
		lire(jeu.rachelle, "/ressources/" + ressource).andExpect(status().isForbidden());
		lire(jeu.koffi, "/ressources/" + ressource).andExpect(status().isOk());
		lire(jeu.admin, "/ressources/" + ressource).andExpect(status().isOk());
	}

	@Test
	@DisplayName("CT-21 : commencer un cursus inscrit à tous ses cours et ouvre leurs ressources")
	void cursusSuivi() throws Exception {
		joindre(PdfSimple.page("Cours", "Texte"), "chapitre 1.pdf");
		long cursus = jeu.cursus("Données", jeu.statistiques1, jeu.python, jeu.statistiques);
		envoyer(jeu.mariam, "/cursus/" + cursus + "/inscription").andExpect(status().is3xxRedirection());
		envoyer(jeu.mariam, "/cursus/" + cursus + "/inscription").andExpect(status().is3xxRedirection());
		assertThat(compter("inscription_cours", "etudiant_id = ?", jeu.mariam)).isEqualTo(3);
		lire(jeu.mariam, "/ressources/" + jeu.numero("SELECT id FROM ressource")).andExpect(status().isOk());
		lire(jeu.mariam, "/accueil").andExpect(content().string(containsString("0 cours validé sur 3")));
	}

	@Test
	@DisplayName("CT-22 : un prérequis manquant est nommé, et l’ajout reste possible")
	void prerequisManquant() throws Exception {
		jeu.prerequis(jeu.python, jeu.statistiques);
		lire(jeu.awa, "/parcours?q=pyth").andExpect(content().string(containsString("Prérequis manquant : Statistiques 2")))
				.andExpect(content().string(containsString("Ajouter quand même")));
		envoyer(jeu.awa, "/parcours/" + jeu.python + "/ajout").andExpect(status().is3xxRedirection());
		assertThat(compter("parcours_cours", "etudiant_id = ? AND cours_id = ?", jeu.awa, jeu.python)).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-23 : Python réussi fait avancer les deux cursus qui le contiennent")
	void coursCommun() throws Exception {
		long donnees = jeu.cursus("Données", jeu.python, jeu.statistiques);
		long web2 = jeu.cursus("Web", jeu.python, jeu.statistiques1);
		envoyer(jeu.awa, "/cursus/" + donnees + "/inscription");
		envoyer(jeu.awa, "/cursus/" + web2 + "/inscription");
		lire(jeu.awa, "/cursus/" + donnees).andExpect(content().string(containsString("0 cours validé sur 2")));
		jeu.noter(jeu.awa, jeu.python, 70, "2027-01-10T10:00");
		lire(jeu.awa, "/cursus/" + donnees).andExpect(content().string(containsString("1 cours validé sur 2")))
				.andExpect(content().string(containsString("Il fait partie du cursus Web.")));
		lire(jeu.awa, "/cursus/" + web2).andExpect(content().string(containsString("1 cours validé sur 2")));
	}

	@Test
	@DisplayName("CT-25 : un cours ajouté deux fois ne figure qu’une fois")
	void doubleAjout() throws Exception {
		envoyer(jeu.awa, "/parcours/" + jeu.python + "/ajout");
		envoyer(jeu.awa, "/parcours/" + jeu.python + "/ajout").andExpect(status().is3xxRedirection());
		assertThat(compter("parcours_cours", "etudiant_id = ? AND cours_id = ?", jeu.awa, jeu.python)).isEqualTo(1);
	}

	@Test
	@DisplayName("CT-26 : retirer puis remettre Python garde la note de 85 %")
	void noteAcquise() throws Exception {
		envoyer(jeu.awa, "/parcours/" + jeu.python + "/ajout");
		jeu.noter(jeu.awa, jeu.python, 85, "2027-01-10T10:00");
		envoyer(jeu.awa, "/parcours/" + jeu.python + "/retrait").andExpect(status().is3xxRedirection());
		assertThat(compter("parcours_cours", "etudiant_id = ? AND cours_id = ?", jeu.awa, jeu.python)).isZero();
		envoyer(jeu.awa, "/parcours/" + jeu.python + "/ajout");
		lire(jeu.awa, "/parcours").andExpect(content().string(containsString("Validé, 85 %")));
	}

	@Test
	@DisplayName("CT-83 : une tentative d’injection dans la recherche ne donne ni résultat ni erreur")
	void injection() throws Exception {
		web.perform(get("/").param("q", "' OR 1=1 --")).andExpect(status().isOk()).andExpect(content().string(containsString("Aucun cours trouvé")));
		web.perform(get("/").param("q", "%")).andExpect(content().string(containsString("Aucun cours trouvé")));
		web.perform(get("/").param("q", "STATIS")).andExpect(content().string(containsString("2 cours trouvés")));
	}

	@Test
	@DisplayName("EF-05 : « Enregistrer » et « Publier » gardent aussi le prérequis, le lien et le PDF déjà remplis")
	void toutEnregistrer() throws Exception {
		modifier("ENREGISTRER", "prerequis", "Algèbre", "titreLien", "Site", "url", "https://exemple.bj/page").andExpect(status().is3xxRedirection());
		assertThat(base.queryForList("SELECT titre FROM ressource", String.class)).containsExactly("Site");
		assertThat(compter("prerequis_externe", "titre = 'Algèbre'")).isEqualTo(1);
		web.perform(multipart("/enseignant/cours/" + jeu.statistiques).file(new MockMultipartFile("fichier", "td.pdf", "application/pdf", PdfSimple.page("a", "b")))
				.param("action", "PUBLIER").param("titre", "Statistiques 2").param("description", "x").with(user(personne(jeu.koffi))).with(csrf()))
				.andExpect(status().is3xxRedirection());
		assertThat(compter("ressource", "titre = 'td' AND url IS NULL")).isEqualTo(1);
		modifier("RETIRER_PREREQUIS:Algèbre", "titreLien", "Autre site", "url", "https://exemple.bj/autre").andExpect(status().is3xxRedirection());
		assertThat(compter("prerequis_externe", "titre = 'Algèbre'")).isZero();
		assertThat(compter("ressource", "titre = 'Autre site'")).as("« Retirer » garde aussi le lien rempli").isEqualTo(1);
	}

	@Test
	@DisplayName("ENF-08 : un lien refusé reste dans le formulaire, avec son titre")
	void saisieGardee() throws Exception {
		modifier("AJOUTER_LIEN", "titreLien", "Mon site", "url", "http://exemple.bj/a").andExpect(status().isConflict())
				.andExpect(content().string(containsString("value=\"Mon site\""))).andExpect(content().string(containsString("value=\"http://exemple.bj/a\"")));
	}

	@Test
	@DisplayName("RG-06 : un cours ne se demande pas lui-même, ni par un détour")
	void prerequisEnRond() throws Exception {
		modifier("AJOUTER_PREREQUIS", "prerequis", "Statistiques 2").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Un cours ne peut pas être son propre prérequis.")));
		jeu.prerequis(jeu.python, jeu.statistiques);
		jeu.prerequis(jeu.statistiques1, jeu.python);
		modifier("AJOUTER_PREREQUIS", "prerequis", "Statistiques 1").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Statistiques 1 demande déjà ce cours, en passant par Python.")))
				.andExpect(content().string(containsString("Retirez d’abord ce cours des prérequis de Python.")));
		modifier("AJOUTER_PREREQUIS", "prerequis", "Python").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Python demande déjà ce cours.")))
				.andExpect(content().string(containsString("Retirez d’abord ce cours des prérequis de Python.")));
		assertThat(compter("prerequis_cours", "cours_id = ?", jeu.statistiques)).isZero();
	}

	@Test
	@DisplayName("ENF-08 : un texte démesuré ou une action inconnue donne une page claire, pas une erreur du serveur")
	void requetesFabriquees() throws Exception {
		administrer("action", "CREER_DOMAINE", "nom", demesure()).andExpect(status().isConflict()).andExpect(content().string(containsString("Ce texte est trop long.")));
		administrer("action", "CREER_DOMAINE", "nom", "a\0b").andExpect(status().is3xxRedirection());
		modifier("AJOUTER_PREREQUIS", "prerequis", demesure()).andExpect(status().isConflict());
		modifier("ENREGISTRER", "titre", "x").andExpect(status().is3xxRedirection());
		for (String action : new String[] { "NIMPORTE", "RETIRER_RESSOURCE:abc", "RETIRER_RESSOURCE" }) {
			modifier(action).andExpect(status().isNotFound());
		}
		envoyer(jeu.koffi, "/enseignant/cours/" + jeu.statistiques + "/questions", "retirer", "true").andExpect(status().isNotFound());
	}

	/** Un brouillon de Koffi. */
	private long brouillon(String titre) throws Exception {
		envoyer(jeu.koffi, "/enseignant/cours", "titre", titre).andExpect(status().is3xxRedirection());
		return jeu.numero("SELECT max(id) FROM cours");
	}

	@Test
	@DisplayName("EF-05 : si un ajout est refusé, « Publier » ne publie pas et rien n’est enregistré à moitié")
	void publierToutOuRien() throws Exception {
		long cours = brouillon("Algèbre");
		envoyer(jeu.koffi, "/enseignant/cours/" + cours, "action", "PUBLIER", "titre", "Algèbre 2", "description", "Groupes.", "prerequis",
				"Ensembles", "titreLien", "Site", "url", "http://exemple.bj").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Cette adresse n’est pas acceptée.")))
				.andExpect(content().string(containsString("Brouillon"))).andExpect(content().string(containsString("value=\"Algèbre 2\"")))
				.andExpect(content().string(containsString("value=\"Ensembles\"")));
		assertThat(compter("cours", "id = ? AND publie_le IS NOT NULL", cours)).as("cours publié").isZero();
		assertThat(compter("cours", "id = ? AND titre = 'Algèbre'", cours)).as("ancien titre gardé").isEqualTo(1);
		assertThat(compter("prerequis_externe", "cours_id = ?", cours)).as("prérequis ajouté").isZero();
	}

	@Test
	@DisplayName("EF-05 : si un ajout est refusé, « Retirer » ne retire rien")
	void retirerToutOuRien() throws Exception {
		modifier("AJOUTER_PREREQUIS", "prerequis", "Algèbre").andExpect(status().is3xxRedirection());
		modifier("RETIRER_PREREQUIS:Algèbre", "titreLien", "Site", "url", "http://exemple.bj").andExpect(status().isConflict());
		assertThat(compter("prerequis_externe", "titre = 'Algèbre'")).isEqualTo(1);
	}

	@Test
	@DisplayName("EF-05 : « Retirer » un prérequis encore écrit dans le champ ne le remet pas")
	void retirerPrerequisSaisi() throws Exception {
		modifier("AJOUTER_PREREQUIS", "prerequis", "Algèbre").andExpect(status().is3xxRedirection());
		modifier("RETIRER_PREREQUIS:Algèbre", "prerequis", " algèbre ").andExpect(status().is3xxRedirection());
		assertThat(compter("prerequis_externe", "true")).isZero();
		modifier("AJOUTER_PREREQUIS", "prerequis", "Algèbre").andExpect(status().is3xxRedirection());
		modifier("RETIRER_PREREQUIS:Algèbre", "prerequis", "Ensembles").andExpect(status().is3xxRedirection());
		assertThat(base.queryForList("SELECT titre FROM prerequis_externe", String.class)).as("un autre prérequis est gardé").containsExactly("Ensembles");
	}

	@Test
	@DisplayName("EF-05 : un titre de PDF sans fichier est signalé, et la saisie reste")
	void titreDePdfSansFichier() throws Exception {
		modifier("ENREGISTRER", "titrePdf", "Chapitre 1").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Il manque le fichier."))).andExpect(content().string(containsString("value=\"Chapitre 1\"")));
	}

	private static final String SECTION_PDF = "<details open=\"open\"><summary>Ajouter un PDF";
	private static final String SECTION_LIEN = "<details open=\"open\"><summary>Ajouter un lien";

	@Test
	@DisplayName("ENF-08 : après un refus, la section du PDF reste ouverte et demande de choisir le fichier de nouveau")
	void sectionPdfOuverte() throws Exception {
		web.perform(multipart("/enseignant/cours/" + jeu.statistiques).file(new MockMultipartFile("fichier", "td.pdf", "application/pdf", PdfSimple.page("a", "b")))
				.param("action", "ENREGISTRER").param("titre", "Statistiques 2").param("description", "x").param("titrePdf", "")
				.param("prerequis", "Statistiques 2").with(user(personne(jeu.koffi))).with(csrf())).andExpect(status().isConflict())
				.andExpect(content().string(containsString(SECTION_PDF)))
				.andExpect(content().string(containsString("Choisissez de nouveau le fichier : il n’est pas enregistré.")));
		modifier("AJOUTER_PDF").andExpect(status().isConflict()).andExpect(content().string(containsString(SECTION_PDF)));
	}

	@Test
	@DisplayName("ENF-08 : après un refus, le prérequis, le titre du PDF et leurs sections restent remplis")
	void champsGardes() throws Exception {
		modifier("ENREGISTRER", "prerequis", "Ensembles", "titrePdf", "Chapitre 1", "titreLien", "", "url", "http://exemple.bj")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("value=\"Ensembles\"")))
				.andExpect(content().string(containsString("value=\"Chapitre 1\""))).andExpect(content().string(containsString(SECTION_PDF)))
				.andExpect(content().string(containsString(SECTION_LIEN)));
		lire(jeu.koffi, "/enseignant/cours/" + jeu.statistiques).andExpect(content().string(not(containsString("<details open"))));
	}

	@Test
	@DisplayName("EF-05 : un titre de lien sans adresse est refusé, et le titre reste")
	void titreDeLienSeul() throws Exception {
		modifier("ENREGISTRER", "titreLien", "Mon site", "url", "").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Cette adresse n’est pas acceptée."))).andExpect(content().string(containsString("value=\"Mon site\"")));
		assertThat(compter("ressource", "true")).isZero();
	}

	@Test
	@DisplayName("RG-06 : un brouillon ne se demande pas lui-même non plus")
	void brouillonSurLuiMeme() throws Exception {
		long cours = brouillon("Algèbre");
		envoyer(jeu.koffi, "/enseignant/cours/" + cours, "action", "AJOUTER_PREREQUIS", "titre", "Algèbre", "prerequis", " ALGÈBRE ")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("Un cours ne peut pas être son propre prérequis.")));
		assertThat(compter("prerequis_externe", "true")).isZero();
	}

	@Test
	@DisplayName("ENF-08 : une description tient en 5 000 caractères, un retour à la ligne comptant pour un seul")
	void limiteDescription() throws Exception {
		String lignes = "a".repeat(2499) + "\r\n" + "b".repeat(2500);
		String page = "/enseignant/cours/" + jeu.statistiques;
		envoyer(jeu.koffi, page, "action", "ENREGISTRER", "titre", "Statistiques 2", "description", lignes).andExpect(status().is3xxRedirection());
		assertThat(jeu.numero("SELECT length(description) FROM cours WHERE id = ?", jeu.statistiques)).isEqualTo(5001);
		envoyer(jeu.koffi, page, "action", "ENREGISTRER", "titre", "Statistiques 2", "description", lignes + "c").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Écrivez 5000 caractères au maximum.")));
	}

	@Test
	@DisplayName("ENF-08 : la description d’un cursus tient en 2 000 caractères, comme dans le formulaire")
	void limiteCursus() throws Exception {
		long cursus = jeu.cursus("Données", jeu.python);
		administrer("action", "DECRIRE_CURSUS", "id", "" + cursus, "nom", "Data", "description", "a".repeat(2000)).andExpect(status().is3xxRedirection());
		administrer("action", "DECRIRE_CURSUS", "id", "" + cursus, "nom", "Data", "description", "a".repeat(2001)).andExpect(status().isConflict())
				.andExpect(content().string(containsString("Ce texte est trop long.")));
	}

	@Test
	@DisplayName("ENF-08 : un caractère invisible est retiré partout, il ne donne ni titre vide ni « existe déjà »")
	void caracteresNuls() throws Exception {
		envoyer(jeu.koffi, "/enseignant/cours", "titre", " \0 ").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Il manque un titre.")));
		assertThat(compter("cours", "titre = ''")).isZero();
		modifier("AJOUTER_PREREQUIS", "prerequis", "Statistiques\0 1").andExpect(status().is3xxRedirection());
		assertThat(compter("prerequis_cours", "requis_id = ?", jeu.statistiques1)).isEqualTo(1);
		modifier("AJOUTER_LIEN", "titreLien", "Site", "url", "https://exemple.bj/\0page").andExpect(status().is3xxRedirection());
		assertThat(base.queryForList("SELECT url FROM ressource", String.class)).containsExactly("https://exemple.bj/page");
		web.perform(get("/").param("q", "pyt\0hon")).andExpect(status().isOk()).andExpect(content().string(containsString("Python")));
		lire(jeu.awa, "/parcours?q=pyt%00hon").andExpect(status().isOk());
	}

	private ResultActions publier(long enseignant, long cours, String titre) throws Exception {
		return envoyer(enseignant, "/enseignant/cours/" + cours, "action", "PUBLIER", "titre", titre, "description", "Une description.");
	}

	@Test
	@DisplayName("RG-42 : deux cours publiés n’ont pas le même titre, même en majuscules ou chez un autre enseignant")
	void titreDejaPris() throws Exception {
		envoyer(jeu.koffi, "/enseignant/cours", "titre", "PYTHON").andExpect(status().is3xxRedirection());
		long brouillon = jeu.numero("SELECT max(id) FROM cours");
		publier(jeu.koffi, brouillon, " PYTHON ").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Un cours publié porte déjà ce titre.")))
				.andExpect(content().string(containsString("Brouillon")));
		assertThat(compter("cours", "lower(titre) = 'python' AND publie_le IS NOT NULL")).isEqualTo(1);
		publier(jeu.koffi, brouillon, "Python avancé").andExpect(status().is3xxRedirection());
		envoyer(jeu.koffi, "/enseignant/cours/" + brouillon, "action", "ENREGISTRER", "titre", "pYTHON", "description", "x").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Un cours publié porte déjà ce titre.")));
		envoyer(jeu.koffi, "/enseignant/cours/" + brouillon, "action", "ENREGISTRER", "titre", "PYTHON AVANCÉ", "description", "x")
				.andExpect(status().is3xxRedirection());
	}

	@Test
	@DisplayName("RG-42 : deux enseignants qui publient le même titre au même instant : un seul cours est publié, l’autre garde sa saisie")
	void titreDejaPrisEnsemble() throws Exception {
		long un = brouillon("Algèbre");
		envoyer(jeu.rachelle, "/enseignant/cours", "titre", "ALGÈBRE").andExpect(status().is3xxRedirection());
		long autre = jeu.numero("SELECT max(id) FROM cours");
		var page = new java.util.concurrent.atomic.AtomicReference<String>();
		var statuts = pendant(() -> publier(jeu.koffi, un, "Algèbre"), () -> envoyer(jeu.rachelle, "/enseignant/cours/" + autre, "action", "PUBLIER",
				"titre", "ALGÈBRE", "description", "Un long texte de Rachelle.").andDo(reponse -> page.set(reponse.getResponse().getContentAsString())));
		assertThat(statuts).containsExactly("302", "409");
		assertThat(page.get()).as("la vraie raison, et la saisie gardée").contains("Un cours publié porte déjà ce titre.", "Un long texte de Rachelle.");
		assertThat(base.queryForList("SELECT id FROM cours WHERE lower(titre) = 'algèbre' AND publie_le IS NOT NULL", Long.class)).containsExactly(un);
	}

	@Test
	@DisplayName("RG-06 : deux enseignants qui se demandent leurs cours au même instant ne créent pas de rond")
	void rondEnsemble() throws Exception {
		long un = brouillon("Algèbre");
		publier(jeu.koffi, un, "Algèbre").andExpect(status().is3xxRedirection());
		envoyer(jeu.rachelle, "/enseignant/cours", "titre", "Analyse").andExpect(status().is3xxRedirection());
		long autre = jeu.numero("SELECT max(id) FROM cours");
		publier(jeu.rachelle, autre, "Analyse").andExpect(status().is3xxRedirection());
		var statuts = pendant(() -> demander(jeu.koffi, un, "Algèbre", "Analyse"), () -> demander(jeu.rachelle, autre, "Analyse", "Algèbre"));
		assertThat(statuts).containsExactly("302", "409");
		assertThat(base.queryForList("SELECT cours_id FROM prerequis_cours WHERE cours_id IN (?, ?)", Long.class, un, autre)).containsExactly(un);
	}

	private ResultActions demander(long enseignant, long cours, String titre, String requis) throws Exception {
		return envoyer(enseignant, "/enseignant/cours/" + cours, "action", "AJOUTER_PREREQUIS", "titre", titre, "description", "Une description.",
				"prerequis", requis);
	}

	@Test
	@DisplayName("EF-02 : le catalogue dit que l’enseignant crée son compte, puis dépose ses diplômes avant de publier")
	void invitationEnseignant() throws Exception {
		web.perform(get("/")).andExpect(content().string(containsString("avant de vous laisser publier")))
				.andExpect(content().string(not(containsString("avant de vous ouvrir un compte"))));
	}
}
