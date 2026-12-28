package bj.uac.ifri.uv.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;

import bj.uac.ifri.uv.Jeu;
import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.fichier.PdfSimple;

/** Plan qualité, 4.1 : comptes et accès. */
class CompteIT extends TestIntegration {

	private static final MockMultipartFile DIPLOME = new MockMultipartFile("diplomes", "master.pdf", "application/pdf",
			PdfSimple.page("Master", "Diplôme"));

	private ResultActions inscrire(String email, String motDePasse) throws Exception {
		return web.perform(formulaire(post("/inscription"), "role", "ETUDIANT", "prenom", "Zoé", "nom", "Ahouansou", "email", email,
				"motDePasse", motDePasse).with(csrf()));
	}

	private ResultActions connecter(String personne, String motDePasse) throws Exception {
		return web.perform(formLogin("/connexion").user("email", personne + "@exemple.bj").password("motDePasse", motDePasse));
	}

	private String demanderLien(String personne) throws Exception {
		web.perform(post("/mot-de-passe/oubli").param("email", personne + "@exemple.bj").with(csrf())).andExpect(status().isOk());
		return courrier.dernierJeton(personne);
	}

	private ResultActions changer(String jeton, String motDePasse) throws Exception {
		return web.perform(post("/mot-de-passe/nouveau").param("jeton", jeton).param("motDePasse", motDePasse).with(csrf()));
	}

	@Test
	@DisplayName("CT-02 : sans email confirmé, la connexion est refusée avec la marche à suivre")
	void emailNonConfirme() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue").andExpect(status().isOk());
		connecter("zoe", "une phrase assez longue").andExpect(unauthenticated()).andExpect(redirectedUrl("/connexion?nonConfirme"));
		web.perform(get("/connexion?nonConfirme")).andExpect(content().string(containsString("Ouvrez le lien reçu par email.")));
		connecter("zoe", "un autre mot de passe").andExpect(redirectedUrl("/connexion?erreur"));
	}

	@Test
	@DisplayName("CT-01 : le lien reçu active le compte, ouvre la session et ne sert qu’une fois")
	void confirmation() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		String jeton = courrier.dernierJeton("zoe");
		web.perform(get("/confirmation").param("jeton", jeton)).andExpect(authenticated()).andExpect(redirectedUrl("/accueil?bienvenue"));
		connecter("zoe", "une phrase assez longue").andExpect(authenticated()).andExpect(redirectedUrl("/accueil"));
		web.perform(get("/confirmation").param("jeton", jeton)).andExpect(redirectedUrl("/connexion?lienPerime"));
	}

	@Test
	@DisplayName("Fiche 6.2 : le lien de confirmation expire après 24 heures, et une nouvelle inscription en envoie un autre")
	void confirmationPerimee() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		horloge.regler("2027-01-12T09:00:01");
		web.perform(get("/confirmation").param("jeton", courrier.dernierJeton("zoe"))).andExpect(redirectedUrl("/connexion?lienPerime"));
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		web.perform(get("/confirmation").param("jeton", courrier.dernierJeton("zoe"))).andExpect(authenticated());
	}

	@Test
	@DisplayName("CT-03 : un email déjà utilisé, même en majuscules, ne crée pas de second compte")
	void emailEnDouble() throws Exception {
		inscrire("AWA@Exemple.BJ", "une phrase assez longue").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Un compte existe déjà avec cet email.")));
		assertThat(courrier.recus()).isEmpty();

		inscrire("zoe@exemple.bj", "une phrase assez longue");
		String premier = courrier.dernierJeton("zoe");
		horloge.avancer(java.time.Duration.ofMinutes(1));
		inscrire("ZOE@exemple.bj", "une phrase plus récente").andExpect(status().isOk());
		assertThat(compter("utilisateur", "lower(email) = 'zoe@exemple.bj'")).isEqualTo(1);
		assertThat(courrier.de("zoe")).hasSize(2);
		web.perform(get("/confirmation").param("jeton", premier)).andExpect(redirectedUrl("/connexion?lienPerime"));
		web.perform(get("/confirmation").param("jeton", courrier.dernierJeton("zoe"))).andExpect(authenticated());
		connecter("zoe", "une phrase plus récente").andExpect(authenticated());
	}

	@Test
	@DisplayName("CT-03 : s’inscrire de nouveau avant d’avoir confirmé corrige aussi le prénom et le nom")
	void nomCorrige() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		web.perform(formulaire(post("/inscription"), "role", "ETUDIANT", "prenom", "Zoélie", "nom", "Ahouandjinou", "email", "zoe@exemple.bj",
				"motDePasse", "une phrase assez longue").with(csrf())).andExpect(status().isOk());
		assertThat(base.queryForObject("SELECT prenom || ' ' || nom FROM utilisateur WHERE email = 'zoe@exemple.bj'", String.class))
				.isEqualTo("Zoélie Ahouandjinou");
		assertThat(courrier.de("zoe").getLast().texte()).startsWith("Bonjour Zoélie,");
	}

	@Test
	@DisplayName("CT-04 : le mot de passe est haché avec BCrypt")
	void hachage() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		String hache = base.queryForObject("SELECT mot_de_passe FROM utilisateur WHERE email = 'zoe@exemple.bj'", String.class);
		assertThat(hache).matches("\\$2[ab]\\$10\\$.{53}").doesNotContain("phrase");
	}

	@Test
	@DisplayName("EF-01 : 11 caractères sont refusés, et la saisie reste dans le formulaire")
	void motDePasseCourt() throws Exception {
		inscrire("zoe@exemple.bj", "onze caract").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Il manque 1 caractère au mot de passe.")))
				.andExpect(content().string(containsString("Ahouansou")));
		inscrire("zoe.exemple", "une phrase assez longue").andExpect(content().string(containsString("Il manque le @")));
		inscrire("zoe@exemple.bj", "a".repeat(73)).andExpect(content().string(containsString("trop long")));
		assertThat(compter("utilisateur", "nom = 'Ahouansou'")).isZero();
	}

	@Test
	@DisplayName("CT-05 : Clarisse, en attente, ne crée ni cours ni plage par une requête directe")
	void enAttente() throws Exception {
		envoyer(jeu.clarisse, "/enseignant/cours", "titre", "Algèbre").andExpect(status().isForbidden())
				.andExpect(content().string(containsString("Votre demande est à l’étude.")));
		envoyer(jeu.clarisse, "/disponibilites", "ponctuelle", "false", "jour", "MONDAY", "de", "08:00", "a", "10:00", "date", "2027-02-01",
				"duree", "30").andExpect(status().isForbidden());
		assertThat(compter("cours", "enseignant_id = ?", jeu.clarisse)).isZero();
		assertThat(compter("plage", "enseignant_id = ?", jeu.clarisse)).isZero();
	}

	@Test
	@DisplayName("RG-01 : une enseignante refusée lit qu’elle doit déposer une nouvelle demande")
	void refusee() throws Exception {
		envoyer(jeu.admin, "/admin/demandes/" + demandeDe(jeu.clarisse) + "/decision", "accepter", "false", "motif", "Illisible");
		lire(jeu.clarisse, "/enseignant/cours").andExpect(status().isForbidden())
				.andExpect(content().string(containsString("Déposez une nouvelle demande avec d’autres documents.")));
	}

	private long demandeDe(long enseignant) {
		return jeu.numero("SELECT max(id) FROM demande_enseignant WHERE enseignant_id = ?", enseignant);
	}

	@Test
	@DisplayName("CT-06 : acceptée, Clarisse reçoit un email et publie un cours")
	void acceptation() throws Exception {
		suivre(jeu.admin, envoyer(jeu.admin, "/admin/demandes/" + demandeDe(jeu.clarisse) + "/decision", "accepter", "true"))
				.andExpect(status().isOk()).andExpect(content().string(containsString("Un email vient de partir.")));
		assertThat(courrier.de("clarisse")).extracting(m -> m.sujet()).containsExactly("Votre compte enseignant est validé");
		envoyer(jeu.clarisse, "/enseignant/cours", "titre", "Algèbre").andExpect(status().is3xxRedirection());
		assertThat(compter("cours", "enseignant_id = ?", jeu.clarisse)).isEqualTo(1);
		envoyer(jeu.admin, "/admin/demandes/" + demandeDe(jeu.clarisse) + "/decision", "accepter", "false", "motif", "Trop tard")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("a déjà reçu une réponse")));
	}

	@Test
	@DisplayName("CT-07 : un refus sans motif n’est pas enregistré")
	void refusSansMotif() throws Exception {
		envoyer(jeu.admin, "/admin/demandes/" + demandeDe(jeu.clarisse) + "/decision", "accepter", "false", "motif", "  ")
				.andExpect(status().isConflict()).andExpect(content().string(containsString("Écrivez un motif pour envoyer le refus.")));
		assertThat(compter("demande_enseignant", "enseignant_id = ? AND decision IS NULL", jeu.clarisse)).isEqualTo(1);
		assertThat(courrier.recus()).isEmpty();
	}

	@Test
	@DisplayName("CT-08 : l’email de refus contient le motif, et la nouvelle demande laisse l’ancienne en base")
	void refusPuisNouvelleDemande() throws Exception {
		envoyer(jeu.admin, "/admin/demandes/" + demandeDe(jeu.clarisse) + "/decision", "accepter", "false", "motif", "Diplôme illisible");
		assertThat(courrier.de("clarisse").getFirst().texte()).contains("Diplôme illisible");
		web.perform(multipart("/enseignant/demande").file(DIPLOME).with(user(personne(jeu.clarisse))).with(csrf())).andExpect(status().is3xxRedirection());
		assertThat(compter("demande_enseignant", "enseignant_id = ?", jeu.clarisse)).isEqualTo(2);
		lire(jeu.admin, "/admin/demandes").andExpect(content().string(containsString("Diplôme illisible")))
				.andExpect(content().string(containsString("master")));
		web.perform(multipart("/enseignant/demande").file(DIPLOME).with(user(personne(jeu.clarisse))).with(csrf())).andExpect(status().isConflict());
	}

	@Test
	@DisplayName("EF-02 : un enseignant s’inscrit avec ses diplômes et se connecte aussitôt pour suivre sa demande")
	void inscriptionEnseignant() throws Exception {
		var requete = multipart("/inscription").file(DIPLOME).param("role", "ENSEIGNANT").param("prenom", "Paul").param("nom", "Aho")
				.param("email", "paul@exemple.bj").param("motDePasse", "une phrase assez longue").with(csrf());
		web.perform(requete).andExpect(status().isOk()).andExpect(content().string(containsString("Demande envoyée")));
		connecter("paul", "une phrase assez longue").andExpect(authenticated());
		assertThat(compter("document", "nom_fichier LIKE 'master%'")).isEqualTo(1);

		web.perform(multipart("/inscription").param("role", "ENSEIGNANT").param("prenom", "Luc").param("nom", "Aho")
				.param("email", "luc@exemple.bj").param("motDePasse", "une phrase assez longue").with(csrf())).andExpect(status().isConflict());
		assertThat(compter("utilisateur", "email = 'luc@exemple.bj'")).as("sans diplôme, aucun compte à moitié créé").isZero();
	}

	@Test
	@DisplayName("CT-09, CT-10 : le nouveau mot de passe remplace l’ancien, et le lien ne sert qu’une fois")
	void motDePasseOublie() throws Exception {
		String jeton = demanderLien("awa");
		changer(jeton, "court").andExpect(status().isConflict());
		changer(jeton, "un nouveau mot de passe").andExpect(status().isOk()).andExpect(content().string(containsString("Mot de passe changé")));
		connecter("awa", "un nouveau mot de passe").andExpect(authenticated());
		connecter("awa", Jeu.MOT_DE_PASSE).andExpect(unauthenticated());

		web.perform(get("/mot-de-passe/nouveau").param("jeton", jeton))
				.andExpect(content().string(containsString("Ce lien ne fonctionne plus. Demandez-en un nouveau.")));
		changer(jeton, "encore un autre mot").andExpect(status().isConflict());
		connecter("awa", "un nouveau mot de passe").andExpect(authenticated());
	}

	@Test
	@DisplayName("CT-12 : même message pour un email inconnu, et aucun email ne part")
	void emailInconnu() throws Exception {
		String connu = web.perform(post("/mot-de-passe/oubli").param("email", "awa@exemple.bj").with(csrf())).andReturn().getResponse().getContentAsString();
		assertThat(courrier.recus()).hasSize(1);
		String inconnu = web.perform(post("/mot-de-passe/oubli").param("email", "xyz@exemple.bj").with(csrf())).andReturn().getResponse().getContentAsString();
		assertThat(courrier.recus()).hasSize(1);
		assertThat(inconnu.replace("xyz@", "awa@")).isEqualTo(connu);
	}

	@Test
	@DisplayName("EF-01 : chaque rôle arrive sur sa première page")
	void accueilSelonRole() throws Exception {
		connecter("koffi", Jeu.MOT_DE_PASSE).andExpect(redirectedUrl("/seances"));
		connecter("admin", Jeu.MOT_DE_PASSE).andExpect(redirectedUrl("/admin/demandes"));
	}
}
