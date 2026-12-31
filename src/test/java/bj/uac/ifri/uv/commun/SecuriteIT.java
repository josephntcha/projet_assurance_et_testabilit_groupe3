package bj.uac.ifri.uv.commun;

import static bj.uac.ifri.uv.Jeu.MERCREDI_8H;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import bj.uac.ifri.uv.Jeu;
import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.fichier.PdfSimple;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import jakarta.servlet.RequestDispatcher;

/** Plan qualité, 4.7 : chaque accès interdit est tenté par une requête directe, sans passer par les boutons. */
class SecuriteIT extends TestIntegration {

	/** Les routes réservées de la fiche technique (6.1). E : étudiant, P : enseignant, A : administrateur. */
	private static final Map<String, String> ROUTES = Map.ofEntries(Map.entry("GET /accueil", "E"), Map.entry("POST /cursus/1/inscription", "E"),
			Map.entry("GET /parcours", "E"), Map.entry("POST /parcours/1/ajout", "E"), Map.entry("POST /parcours/1/retrait", "E"),
			Map.entry("GET /orientation/1", "E"), Map.entry("POST /orientation/1", "E"), Map.entry("GET /cours/1/examen", "E"),
			Map.entry("POST /cours/1/examen", "E"), Map.entry("GET /tentatives/1", "E"), Map.entry("POST /tentatives/1", "E"),
			Map.entry("GET /cours/1/creneaux", "E"), Map.entry("POST /reservations", "E"), Map.entry("GET /reservations/1/annulation", "E"),
			Map.entry("POST /reservations/1/annulation", "E"), Map.entry("GET /seances", "EP"), Map.entry("GET /seances/1/salle", "EP"),
			Map.entry("GET /enseignant/cours", "P"), Map.entry("POST /enseignant/cours", "P"), Map.entry("GET /enseignant/cours/1", "P"),
			Map.entry("POST /enseignant/cours/1", "P"), Map.entry("GET /enseignant/cours/1/questions", "P"),
			Map.entry("POST /enseignant/cours/1/questions", "P"), Map.entry("GET /enseignant/demande", "P"), Map.entry("POST /enseignant/demande", "P"),
			Map.entry("GET /disponibilites", "P"), Map.entry("POST /disponibilites", "P"), Map.entry("POST /creneaux/annulation", "P"),
			Map.entry("POST /reservations/1/absence", "P"), Map.entry("POST /reservations/1/absence/annulation", "P"),
			Map.entry("GET /enseignant", "P"), Map.entry("GET /diplomes/1", "PA"), Map.entry("GET /admin/demandes", "A"), Map.entry("POST /admin/demandes/1/decision", "A"),
			Map.entry("GET /admin/catalogue", "A"), Map.entry("POST /admin/catalogue", "A"), Map.entry("POST /admin/cursus/1/ordre", "A"));
	/** Ouvertes à toute personne, ou à toute personne connectée. */
	private static final List<String> OUVERTES = List.of("GET /", "GET /cursus/{id}", "GET /cours/{id}", "GET /inscription", "POST /inscription",
			"GET /confirmation", "POST /confirmation", "GET /connexion", "GET /mot-de-passe/oubli", "POST /mot-de-passe/oubli", "GET /mot-de-passe/nouveau",
			"POST /mot-de-passe/nouveau", "GET /ressources/{id}");

	@Autowired
	@Qualifier("requestMappingHandlerMapping")
	private RequestMappingHandlerMapping routes;

	@Test
	@DisplayName("CT-77 : les adresses d’un autre rôle répondent toutes par un refus, et un visiteur va à la connexion")
	void roles() throws Exception {
		Map<String, Long> personnes = Map.of("E", jeu.awa, "P", jeu.koffi, "A", jeu.admin);
		List<String> ouverts = new ArrayList<>();
		for (var route : ROUTES.entrySet()) {
			String[] cible = route.getKey().split(" ");
			HttpMethod methode = HttpMethod.valueOf(cible[0]);
			web.perform(request(methode, cible[1]).with(csrf())).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/connexion"));
			for (var personne : personnes.entrySet()) {
				if (!route.getValue().contains(personne.getKey())) {
					int statut = web.perform(request(methode, cible[1]).with(user(personne(personne.getValue()))).with(csrf())).andReturn().getResponse().getStatus();
					if (statut != 403) {
						ouverts.add(personne.getKey() + " " + route.getKey() + " : " + statut);
					}
				}
			}
		}
		assertThat(ouverts).isEmpty();
	}

	@Test
	@DisplayName("CT-77 : toute route du code est dans la table des droits, et une adresse inconnue est refusée")
	void aucuneRouteOubliee() throws Exception {
		List<String> connues = new ArrayList<>(OUVERTES);
		ROUTES.keySet().forEach(route -> connues.add(route.replaceAll("/1(?=/|$)", "/{}")));
		List<String> oubliees = new ArrayList<>();
		routes.getHandlerMethods().keySet().stream().filter(info -> !info.getMethodsCondition().getMethods().isEmpty())
				.forEach(info -> info.getMethodsCondition().getMethods().forEach(methode -> info.getPatternValues().forEach(motif -> {
					String route = methode + " " + motif;
					if (!connues.contains(route) && !connues.contains(route.replaceAll("\\{\\w+}", "{}"))) {
						oubliees.add(route);
					}
				})));
		assertThat(oubliees).isEmpty();
		lire(jeu.admin, "/actuator/env").andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("CT-77 : après la connexion, une page demandée avant ne s’ouvre que si le rôle y a droit")
	void pageDemandeeAvantConnexion() throws Exception {
		assertThat(pageApresConnexion("/accueil", "admin")).isEqualTo("/admin/demandes");
		assertThat(pageApresConnexion("/admin/catalogue", "koffi")).isEqualTo("/enseignant");
		assertThat(pageApresConnexion("/adresse-inconnue", "awa")).isEqualTo("/accueil");
		assertThat(pageApresConnexion("/admin/catalogue", "admin")).isEqualTo("http://localhost/admin/catalogue?continue");
		assertThat(pageApresConnexion("/cours/" + jeu.statistiques + "/creneaux", "awa"))
				.isEqualTo("http://localhost/cours/" + jeu.statistiques + "/creneaux?continue");
	}

	/** Un visiteur ouvre une page réservée, puis se connecte : rend l'adresse où il arrive. */
	private String pageApresConnexion(String demandee, String personne) throws Exception {
		MockHttpSession session = new MockHttpSession();
		web.perform(get(demandee).session(session)).andExpect(redirectedUrl("/connexion"));
		return web.perform(post("/connexion").session(session).param("email", personne + "@exemple.bj").param("motDePasse", Jeu.MOT_DE_PASSE).with(csrf()))
				.andExpect(status().is3xxRedirection()).andReturn().getResponse().getRedirectedUrl();
	}

	@Test
	@DisplayName("CT-77 : le catalogue ne propose le QCM d’orientation qu’aux visiteurs et aux étudiants")
	void lienOrientation() throws Exception {
		String lien = "/orientation/" + jeu.domaine;
		web.perform(get("/")).andExpect(content().string(containsString(lien)));
		lire(jeu.awa, "/").andExpect(content().string(containsString(lien)));
		lire(jeu.koffi, "/").andExpect(status().isOk()).andExpect(content().string(not(containsString(lien))));
		lire(jeu.admin, "/").andExpect(status().isOk()).andExpect(content().string(not(containsString(lien))));
	}

	@Test
	@DisplayName("CT-78 : Rachelle ne modifie ni le cours, ni les questions, ni les créneaux, ni les absences de Koffi")
	void autreEnseignant() throws Exception {
		envoyer(jeu.rachelle, "/enseignant/cours/" + jeu.statistiques, "action", "ENREGISTRER", "titre", "Piraté", "description", "x").andExpect(status().isForbidden());
		envoyer(jeu.rachelle, "/creneaux/annulation", "plage", "" + jeu.mercredi, "debut", MERCREDI_8H.toString()).andExpect(status().isForbidden());
		long question = jeu.question(jeu.statistiques, "?", 1);
		envoyer(jeu.rachelle, "/enseignant/cours/" + jeu.statistiques + "/questions", "question", "" + question, "retirer", "true").andExpect(status().isForbidden());
		envoyer(jeu.rachelle, "/enseignant/cours/" + jeu.python + "/questions", "question", "" + question, "retirer", "true").andExpect(status().isNotFound());
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		horloge.regler("2027-01-13T09:00");
		envoyer(jeu.rachelle, "/reservations/" + seance + "/absence").andExpect(status().isForbidden());
		assertThat(compter("cours", "titre = 'Piraté'") + compter("creneau_annule", "true") + compter("question", "retiree_le IS NOT NULL")
				+ compter("absence", "reservation_id = ?", seance)).isZero();
	}

	@Test
	@DisplayName("CT-79 : Didier n’annule pas la séance d’Awa et n’ouvre pas sa tentative")
	void autreEtudiant() throws Exception {
		long seance = jeu.reservation(jeu.awa, MERCREDI_8H);
		lire(jeu.didier, "/reservations/" + seance + "/annulation").andExpect(status().isForbidden());
		envoyer(jeu.didier, "/reservations/" + seance + "/annulation").andExpect(status().isForbidden());
		lire(jeu.didier, "/cours/" + jeu.statistiques + "/creneaux?reservee=" + seance).andExpect(status().isForbidden());
		assertThat(compter("reservation", "id = ? AND annulee_le IS NULL", seance)).isEqualTo(1);
		jeu.noter(jeu.awa, jeu.statistiques, 70, "2027-01-10T10:00");
		long tentative = jeu.numero("SELECT id FROM tentative");
		lire(jeu.didier, "/tentatives/" + tentative).andExpect(status().isForbidden());
		envoyer(jeu.didier, "/tentatives/" + tentative).andExpect(status().isForbidden());
	}

	@Test
	@DisplayName("CT-80 : le diplôme de Koffi ne s’ouvre que pour Koffi et l’administrateur")
	void diplome() throws Exception {
		base.update("UPDATE demande_enseignant SET decision = 'REFUSEE', motif = 'x' WHERE enseignant_id = ?", jeu.koffi);
		web.perform(multipart("/enseignant/demande").file(new MockMultipartFile("diplomes", "master.pdf", "application/pdf", PdfSimple.page("a", "b")))
				.with(user(personne(jeu.koffi))).with(csrf())).andExpect(status().is3xxRedirection());
		String adresse = "/diplomes/" + jeu.numero("SELECT max(id) FROM document");
		lire(jeu.awa, adresse).andExpect(status().isForbidden());
		lire(jeu.rachelle, adresse).andExpect(status().isForbidden()).andExpect(content().string(containsString("Ce diplôme est confidentiel.")));
		lire(jeu.koffi, adresse).andExpect(status().isOk()).andExpect(content().contentType("application/pdf"));
		lire(jeu.admin, adresse).andExpect(status().isOk()).andExpect(header().string("X-Content-Type-Options", "nosniff"));
	}

	@Test
	@DisplayName("CT-81 : un formulaire sans jeton CSRF est refusé")
	void csrfAbsent() throws Exception {
		web.perform(post("/parcours/" + jeu.python + "/ajout").with(user(personne(jeu.awa)))).andExpect(status().isForbidden());
		web.perform(post("/deconnexion").with(user(personne(jeu.awa)))).andExpect(status().isForbidden());
		assertThat(compter("parcours_cours", "cours_id = ?", jeu.python)).isZero();
	}

	@Test
	@DisplayName("CT-82 : une balise script dans un titre s’affiche comme du texte, et la page interdit les scripts en ligne")
	void script() throws Exception {
		envoyer(jeu.koffi, "/enseignant/cours/" + jeu.statistiques, "action", "ENREGISTRER", "titre", "<script>alert(1)</script>", "description", "<b>x</b>")
				.andExpect(status().is3xxRedirection());
		web.perform(get("/cours/" + jeu.statistiques)).andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")))
				.andExpect(content().string(not(containsString("<script>alert"))))
				.andExpect(header().string("Content-Security-Policy", containsString("script-src 'self' https://8x8.vc;")));
	}

	@Test
	@DisplayName("ENF-08 : une adresse mal formée donne une page claire, pas une erreur du serveur")
	void adresseMalFormee() throws Exception {
		web.perform(get("/cours/abc")).andExpect(status().is4xxClientError());
		web.perform(get("/cours/999999")).andExpect(status().isNotFound()).andExpect(content().string(containsString("Cette page n’existe pas")));
		lire(jeu.awa, "/reservations/999/annulation").andExpect(status().isNotFound());
		envoyer(jeu.awa, "/reservations", "cours", "x").andExpect(status().is4xxClientError());
	}

	/** La page que Spring affiche pour ce statut, quand aucun contrôleur n'a répondu. */
	private ResultActions pageErreur(int statut) throws Exception {
		return web.perform(get("/error").requestAttr(RequestDispatcher.ERROR_STATUS_CODE, statut).accept(MediaType.TEXT_HTML)).andExpect(status().is(statut));
	}

	@Test
	@DisplayName("ENF-08 : une page inconnue ou réservée n’affirme pas que l’accès est refusé")
	void pageInaccessible() throws Exception {
		pageErreur(403).andExpect(content().string(containsString("<h1>Page inaccessible</h1>")));
	}

	@Test
	@DisplayName("ENF-08 : chaque erreur du serveur donne sa cause et l’action possible")
	void textesErreur() throws Exception {
		pageErreur(403).andExpect(content().string(containsString("Cette page n’existe pas, ou elle n’est pas accessible avec votre compte.")))
				.andExpect(content().string(containsString("Si vous venez d’envoyer un formulaire, rechargez la page précédente")));
		pageErreur(404).andExpect(content().string(containsString("<h1>Page introuvable</h1>"))).andExpect(content().string(containsString("Vérifiez l’adresse, ou revenez au catalogue.")));
		for (int panne : new int[] { 500, 503 }) {
			pageErreur(panne).andExpect(content().string(containsString("Le service ne répond pas pour le moment.")))
					.andExpect(content().string(containsString("Réessayez dans une minute.")))
					.andExpect(content().string(not(containsString("Votre demande n’a pas pu être traitée."))));
		}
		for (int refus : new int[] { 400, 405 }) {
			pageErreur(refus).andExpect(content().string(containsString("Votre demande n’a pas pu être traitée.")))
					.andExpect(content().string(not(containsString("Le service ne répond pas"))));
		}
	}

	@Test
	@DisplayName("ENF-08 : un envoi trop lourd donne les deux limites, par fichier et pour l’ensemble")
	void envoiTropLourd() throws Exception {
		pageErreur(413).andExpect(content().string(containsString("Cet envoi est trop lourd.")))
				.andExpect(content().string(containsString("10 Mo au maximum chacun, et 40 Mo au maximum ensemble")));
	}
}
