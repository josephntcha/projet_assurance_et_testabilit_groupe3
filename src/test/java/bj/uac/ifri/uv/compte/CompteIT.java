package bj.uac.ifri.uv.compte;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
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
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.support.TransactionTemplate;

import bj.uac.ifri.uv.Jeu;
import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.fichier.PdfSimple;
import bj.uac.ifri.uv.notification.Expedition;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import java.nio.file.Files;
import java.nio.file.Path;

/** Plan qualité, 4.1 : comptes et accès. */
class CompteIT extends TestIntegration {

	private static final MockMultipartFile DIPLOME = new MockMultipartFile("diplomes", "master.pdf", "application/pdf",
			PdfSimple.page("Master", "Diplôme"));

	@Value("${uv.dossier-fichiers}")
	private Path dossier;

	private ResultActions inscrire(String email, String motDePasse) throws Exception {
		return web.perform(formulaire(post("/inscription"), "role", "ETUDIANT", "prenom", "Zoé", "nom", "Ahouansou", "email", email,
				"motDePasse", motDePasse).with(csrf()));
	}

	private ResultActions connecter(String personne, String motDePasse) throws Exception {
		return web.perform(formLogin("/connexion").user("email", personne + "@exemple.bj").password("motDePasse", motDePasse));
	}

	/** Ouvre le lien reçu, puis saisit le mot de passe sur la page de confirmation. */
	private ResultActions confirmer(String jeton, String motDePasse) throws Exception {
		web.perform(get("/confirmation").param("jeton", jeton));
		return web.perform(post("/confirmation").param("jeton", jeton).param("motDePasse", motDePasse).with(csrf()));
	}

	private boolean estConfirme(String personne) {
		return compter("utilisateur", "email = ? AND email_confirme_le IS NOT NULL", personne + "@exemple.bj") == 1;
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
		confirmer(jeton, "une phrase assez longue").andExpect(authenticated()).andExpect(redirectedUrl("/accueil?bienvenue"));
		connecter("zoe", "une phrase assez longue").andExpect(authenticated()).andExpect(redirectedUrl("/accueil"));
		web.perform(get("/confirmation").param("jeton", jeton)).andExpect(redirectedUrl("/connexion?lienPerime"));
		confirmer(jeton, "une phrase assez longue").andExpect(redirectedUrl("/connexion?lienPerime"));
	}

	@Test
	@DisplayName("Fiche 6.2 : le lien de confirmation expire après 24 heures, et une nouvelle inscription en envoie un autre")
	void confirmationPerimee() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		horloge.regler("2027-01-12T09:00:01");
		web.perform(get("/confirmation").param("jeton", courrier.dernierJeton("zoe"))).andExpect(redirectedUrl("/connexion?lienPerime"));
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		confirmer(courrier.dernierJeton("zoe"), "une phrase assez longue").andExpect(authenticated());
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
		confirmer(courrier.dernierJeton("zoe"), "une phrase plus récente").andExpect(authenticated());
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
	@DisplayName("EF-02, RG-41 : un enseignant s’inscrit, confirme son email, dépose ses diplômes, et l’administrateur voit sa demande")
	void inscriptionEnseignant() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue").andExpect(status().isOk())
				.andExpect(content().string(containsString("Ouvrez votre boîte email")))
				.andExpect(content().string(containsString("Il vous restera à déposer vos diplômes.")));
		confirmer(courrier.dernierJeton("paul"), "une phrase assez longue").andExpect(authenticated())
				.andExpect(redirectedUrl("/enseignant/demande"));
		lire(numeroDe("paul"), "/enseignant/demande").andExpect(content().string(containsString("Il reste une étape : déposez vos diplômes")))
				.andExpect(content().string(containsString("L’administrateur ne voit rien avant cet envoi.")))
				.andExpect(content().string(not(containsString("nouvelle demande"))));
		lire(jeu.admin, "/admin/demandes").andExpect(content().string(not(containsString("Paul Aho"))));

		deposer("paul").andExpect(redirectedUrl("/enseignant/demande"));
		lire(numeroDe("paul"), "/enseignant/demande").andExpect(content().string(containsString("Votre demande est à l’étude.")))
				.andExpect(content().string(not(containsString("Il reste une étape"))));
		lire(jeu.admin, "/admin/demandes").andExpect(content().string(containsString("Paul Aho")));
		assertThat(compter("document", "nom_fichier LIKE 'master%'")).isEqualTo(1);
	}

	@Test
	@DisplayName("EF-02 : l’inscription ne demande aucun diplôme, et ignore ceux d’une requête directe")
	void inscriptionSansDiplome() throws Exception {
		for (String role : new String[] { "ETUDIANT", "ENSEIGNANT" }) {
			web.perform(get("/inscription").param("role", role)).andExpect(status().isOk())
					.andExpect(content().string(not(containsString("type=\"file\""))));
		}
		web.perform(multipart("/inscription").file(DIPLOME).param("role", "ENSEIGNANT").param("prenom", "Paul").param("nom", "Aho")
				.param("email", "paul@exemple.bj").param("motDePasse", "une phrase assez longue").with(csrf())).andExpect(status().isOk());
		assertThat(demandesDe("paul")).isZero();
		assertThat(compter("document", "true")).isZero();
	}

	@Test
	@DisplayName("EF-02 : une demande sans fichier est refusée, et rien n’est enregistré")
	void demandeSansDiplome() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		confirmer(courrier.dernierJeton("paul"), "une phrase assez longue");
		web.perform(multipart("/enseignant/demande").with(user(personne(numeroDe("paul")))).with(csrf())).andExpect(status().isConflict())
				.andExpect(content().string(containsString("Il manque vos diplômes.")))
				.andExpect(content().string(containsString("Joignez au moins un fichier PDF.")));
		assertThat(demandesDe("paul")).isZero();
	}

	@Test
	@DisplayName("EF-02 : un enseignant qui n’a pas déposé ses diplômes retrouve cette étape à chaque connexion")
	void retourSansDemande() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		confirmer(courrier.dernierJeton("paul"), "une phrase assez longue");
		connecter("paul", "une phrase assez longue").andExpect(authenticated()).andExpect(redirectedUrl("/enseignant"));
		lire(numeroDe("paul"), "/enseignant").andExpect(redirectedUrl("/enseignant/demande"));
		lire(numeroDe("paul"), "/enseignant/cours").andExpect(status().isForbidden())
				.andExpect(content().string(containsString("Vous n’avez pas encore de demande.")))
				.andExpect(content().string(containsString("href=\"/enseignant/demande\"")));
		deposer("paul");
		lire(numeroDe("paul"), "/enseignant").andExpect(redirectedUrl("/seances"));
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
		connecter("koffi", Jeu.MOT_DE_PASSE).andExpect(redirectedUrl("/enseignant"));
		lire(jeu.koffi, "/enseignant").andExpect(redirectedUrl("/seances"));
		connecter("admin", Jeu.MOT_DE_PASSE).andExpect(redirectedUrl("/admin/demandes"));
	}

	private ResultActions inscrireEnseignant(String personne, String motDePasse) throws Exception {
		return web.perform(formulaire(post("/inscription"), "role", "ENSEIGNANT", "prenom", "Paul", "nom", "Aho", "email", personne + "@exemple.bj",
				"motDePasse", motDePasse).with(csrf()));
	}

	private long numeroDe(String personne) {
		return jeu.numero("SELECT id FROM utilisateur WHERE email = ?", personne + "@exemple.bj");
	}

	private ResultActions deposer(String personne) throws Exception {
		return web.perform(multipart("/enseignant/demande").file(DIPLOME).with(user(personne(numeroDe(personne)))).with(csrf()));
	}

	/**
	 * Une demande déposée avant la confirmation de l'email. L'inscription le permettait : une base peut encore en contenir.
	 *
	 * @return le fichier du diplôme
	 */
	private Path ancienneDemande(String personne) throws Exception {
		long demande = jeu.demande(numeroDe(personne), null);
		Path diplome = fichier(jeu.numero("INSERT INTO document (demande_id, nom_fichier) VALUES (?, 'master') RETURNING id", demande));
		Files.createDirectories(diplome.getParent());
		return Files.write(diplome, DIPLOME.getBytes());
	}

	@Test
	@DisplayName("RG-41 : un compte enseignant ouvert avec l’email d’un autre ne sert à rien, et la vraie personne s’inscrit")
	void emailDUnAutre() throws Exception {
		inscrireEnseignant("zoe", "la phrase du pirate");
		connecter("zoe", "la phrase du pirate").andExpect(unauthenticated()).andExpect(redirectedUrl("/connexion?nonConfirme"));
		lire(jeu.admin, "/admin/demandes").andExpect(content().string(not(containsString("Paul Aho"))));
		inscrire("zoe@exemple.bj", "une phrase assez longue").andExpect(status().isOk());
		confirmer(courrier.dernierJeton("zoe"), "une phrase assez longue").andExpect(redirectedUrl("/accueil?bienvenue"));
		connecter("zoe", "une phrase assez longue").andExpect(authenticated()).andExpect(redirectedUrl("/accueil"));
		connecter("zoe", "la phrase du pirate").andExpect(unauthenticated());
		assertThat(base.queryForObject("SELECT role FROM utilisateur WHERE email = 'zoe@exemple.bj'", String.class)).isEqualTo("ETUDIANT");
	}

	@Test
	@DisplayName("RG-41 : un enseignant qui s’inscrit deux fois avant de confirmer garde un seul compte, et y dépose sa demande")
	void enseignantInscritDeuxFois() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue").andExpect(status().isOk());
		inscrireEnseignant("paul", "une phrase plus récente").andExpect(status().isOk());
		assertThat(compter("utilisateur", "email = 'paul@exemple.bj'")).isEqualTo(1);
		confirmer(courrier.dernierJeton("paul"), "une phrase plus récente").andExpect(authenticated());
		deposer("paul").andExpect(status().is3xxRedirection());
		assertThat(demandesDe("paul")).isEqualTo(1);
	}

	@Test
	@DisplayName("RG-35 : changer son mot de passe par le lien reçu confirme aussi l’email")
	void motDePasseAvantConfirmation() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		changer(demanderLien("zoe"), "une phrase plus récente").andExpect(status().isOk());
		connecter("zoe", "une phrase plus récente").andExpect(authenticated()).andExpect(redirectedUrl("/accueil"));
	}

	@Test
	@DisplayName("ENF-01 : douze espaces ou douze fois la même lettre ne font pas un mot de passe")
	void motDePasseVide() throws Exception {
		for (String faible : new String[] { " ".repeat(12), "a".repeat(12) }) {
			inscrire("zoe@exemple.bj", faible).andExpect(status().isConflict())
					.andExpect(content().string(containsString("Ce mot de passe est trop facile à deviner.")));
		}
		assertThat(compter("utilisateur", "nom = 'Ahouansou'")).isZero();
	}

	@Test
	@DisplayName("EQ-06 : quand l’email de confirmation n’est pas parti, la page ne demande pas de l’ouvrir")
	void confirmationNonPartie() throws Exception {
		courrier.vider(true);
		inscrire("zoe@exemple.bj", "une phrase assez longue").andExpect(status().isOk())
				.andExpect(content().string(containsString("Inscrivez-vous de nouveau avec le même email")))
				.andExpect(content().string(not(containsString("Cliquez sur le lien envoyé"))));
	}

	@Test
	@DisplayName("ENF-08 : un prénom ou un email démesuré est refusé avec la raison")
	void identiteTropLongue() throws Exception {
		inscrire(demesure() + "@exemple.bj", "une phrase assez longue").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Ce texte est trop long.")));
	}

	@Test
	@DisplayName("CT-12 : l’email du mot de passe oublié part en arrière-plan, pour que la durée ne trahisse pas un compte")
	void envoiEnArrierePlan() {
		List<Runnable> plusTard = new ArrayList<>();
		var envoi = new EnvoiCourrierCompte(new Expedition(courrier), "http://localhost", plusTard::add);
		envoi.envoyer(new CourrierCompte(CourrierCompte.Objet.MOT_DE_PASSE, "awa@exemple.bj", "Awa", "x"));
		assertThat(courrier.recus()).isEmpty();
		plusTard.forEach(Runnable::run);
		assertThat(courrier.de("awa")).hasSize(1);
		envoi.envoyer(new CourrierCompte(CourrierCompte.Objet.CONFIRMATION, "zoe@exemple.bj", "Zoé", "x"));
		assertThat(courrier.de("zoe")).as("les autres emails partent pendant la page, qui signale une panne").hasSize(1);
	}

	@Test
	@DisplayName("EF-01 : le lien seul n’active rien, il ouvre une page qui demande le mot de passe")
	void lienSeul() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		web.perform(get("/confirmation").param("jeton", courrier.dernierJeton("zoe"))).andExpect(status().isOk()).andExpect(unauthenticated())
				.andExpect(content().string(containsString("name=\"motDePasse\"")));
		assertThat(estConfirme("zoe")).isFalse();
		assertThat(courrier.de("zoe").getLast().texte()).contains("saisissez le mot de passe choisi à l’inscription")
				.contains("Vous n’avez rien demandé ?");
	}

	@Test
	@DisplayName("EF-01 : un mauvais mot de passe n’active pas le compte et ne consomme pas le lien")
	void confirmationMauvaisMotDePasse() throws Exception {
		inscrire("zoe@exemple.bj", "une phrase assez longue");
		String jeton = courrier.dernierJeton("zoe");
		confirmer(jeton, "un autre mot de passe").andExpect(status().isConflict()).andExpect(unauthenticated())
				.andExpect(content().string(containsString("Ce mot de passe n’est pas le bon.")))
				.andExpect(content().string(containsString("href=\"/mot-de-passe/oubli\"")));
		assertThat(estConfirme("zoe")).isFalse();
		confirmer(jeton, "une phrase assez longue").andExpect(authenticated()).andExpect(redirectedUrl("/accueil?bienvenue"));
	}

	private Path fichier(long document) {
		return dossier.resolve("diplomes/" + document + ".pdf");
	}

	private long demandesDe(String personne) {
		return compter("demande_enseignant d JOIN utilisateur u ON u.id = d.enseignant_id", "u.email = ?", personne + "@exemple.bj");
	}

	@Test
	@DisplayName("RG-35, RG-41 : « Mot de passe oublié » avant la confirmation active le compte, qui dépose ensuite ses diplômes")
	void oubliAvantConfirmation() throws Exception {
		inscrireEnseignant("zoe", "la phrase du pirate");
		changer(demanderLien("zoe"), "une phrase assez longue").andExpect(status().isOk());
		connecter("zoe", "la phrase du pirate").andExpect(unauthenticated());
		connecter("zoe", "une phrase assez longue").andExpect(authenticated());
		deposer("zoe").andExpect(status().is3xxRedirection());
		assertThat(demandesDe("zoe")).isEqualTo(1);
	}

	@Test
	@DisplayName("RG-41 : « Mot de passe oublié » rend le compte à la vraie personne, sans la demande déposée avant la confirmation")
	void oubliRetireLaDemande() throws Exception {
		inscrireEnseignant("zoe", "la phrase du pirate");
		Path diplome = ancienneDemande("zoe");
		changer(demanderLien("zoe"), "une phrase assez longue").andExpect(status().isOk());
		assertThat(demandesDe("zoe")).isZero();
		assertThat(diplome).doesNotExist();
		connecter("zoe", "une phrase assez longue").andExpect(authenticated());
	}

	@Test
	@DisplayName("RG-41 : une fois l’email confirmé, « Mot de passe oublié » garde la demande et ses diplômes")
	void oubliApresConfirmation() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		confirmer(courrier.dernierJeton("paul"), "une phrase assez longue").andExpect(authenticated());
		deposer("paul").andExpect(status().is3xxRedirection());
		changer(demanderLien("paul"), "une phrase plus récente").andExpect(status().isOk());
		inscrireEnseignant("paul", "la phrase du pirate").andExpect(status().isConflict());
		assertThat(demandesDe("paul")).isEqualTo(1);
		assertThat(fichier(jeu.numero("SELECT max(id) FROM document"))).exists();
	}

	@Test
	@DisplayName("ENF-04 : une nouvelle inscription efface les diplômes déposés avant la confirmation, sauf si elle est refusée")
	void diplomesRemplaces() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		Path ancien = ancienneDemande("paul");
		inscrireEnseignant("paul", "court").andExpect(status().isConflict());
		assertThat(ancien).as("inscription refusée : la demande et son fichier restent").exists();
		assertThat(demandesDe("paul")).isEqualTo(1);
		inscrireEnseignant("paul", "une phrase plus récente").andExpect(status().isOk());
		assertThat(ancien).doesNotExist();
		assertThat(demandesDe("paul")).isZero();
	}

	@Test
	@DisplayName("ENF-04 : si la base annule l’inscription au dernier moment, l’ancienne demande garde ses fichiers")
	void diplomesGardesSiAnnulation() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		Path ancien = ancienneDemande("paul");
		new TransactionTemplate(transactions).execute(etat -> {
			etat.setRollbackOnly();
			String statut = statut(() -> inscrireEnseignant("paul", "une phrase plus récente"));
			entites.flush();
			return statut;
		});
		assertThat(demandesDe("paul")).isEqualTo(1);
		assertThat(ancien).exists();
	}

	@Test
	@ExtendWith(OutputCaptureExtension.class)
	@DisplayName("ENF-04 : un fichier impossible à effacer ne fait pas échouer l’inscription, et le journal le nomme")
	void effacementImpossible(CapturedOutput journal) throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		Path ancien = ancienneDemande("paul");
		Files.delete(ancien);
		Path piege = Files.createDirectories(ancien.resolve("un dossier plein"));
		try {
			inscrireEnseignant("paul", "une phrase plus récente").andExpect(status().isOk());
			confirmer(courrier.dernierJeton("paul"), "une phrase plus récente").andExpect(authenticated());
			assertThat(demandesDe("paul")).isZero();
			assertThat(journal).contains("Fichier diplomes/" + ancien.getFileName() + " à effacer à la main");
		} finally {
			Files.delete(piege);
			Files.delete(ancien);
		}
	}

	@Test
	@DisplayName("RG-35 : l’ancien lien, ouvert pendant une nouvelle inscription, ne rétablit pas l’ancien mot de passe")
	void ancienLienPendantInscription() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		String ancien = courrier.dernierJeton("paul");
		pendant(() -> inscrireEnseignant("paul", "une phrase plus récente"), () -> confirmer(ancien, "une phrase assez longue"));
		connecter("paul", "une phrase assez longue").andExpect(redirectedUrl("/connexion?erreur"));
		assertThat(estConfirme("paul")).isFalse();
		confirmer(courrier.dernierJeton("paul"), "une phrase plus récente").andExpect(authenticated());
	}

	@Test
	@DisplayName("RG-41 : une inscription envoyée pendant la confirmation ne l’efface pas")
	void inscriptionPendantConfirmation() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		ancienneDemande("paul");
		String jeton = courrier.dernierJeton("paul");
		var statuts = pendant(() -> confirmer(jeton, "une phrase assez longue"), () -> inscrireEnseignant("paul", "la phrase du pirate"));
		assertThat(estConfirme("paul")).isTrue();
		assertThat(statuts).containsExactly("302", "409");
		connecter("paul", "une phrase assez longue").andExpect(authenticated());
		assertThat(demandesDe("paul")).isEqualTo(1);
	}

	@Test
	@DisplayName("RG-35 : le même lien de mot de passe envoyé deux fois au même instant ne sert qu’une fois")
	void lienDeuxFoisEnsemble() throws Exception {
		String jeton = demanderLien("awa");
		var statuts = pendant(() -> changer(jeton, "une phrase assez longue"), () -> changer(jeton, "une phrase plus récente"));
		assertThat(statuts).containsExactly("200", "409");
		connecter("awa", "une phrase assez longue").andExpect(authenticated());
	}

	@Test
	@DisplayName("RG-41 : deux inscriptions du même enseignant au même instant gardent la seconde, sans erreur du serveur")
	void deuxInscriptionsEnsemble() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		ancienneDemande("paul");
		var statuts = pendant(() -> inscrireEnseignant("paul", "une première reprise"), () -> inscrireEnseignant("paul", "une phrase plus récente"));
		assertThat(statuts).containsExactly("200", "200");
		assertThat(demandesDe("paul")).isZero();
		confirmer(courrier.dernierJeton("paul"), "une phrase plus récente").andExpect(authenticated());
	}

	@Test
	@DisplayName("ENF-02 : s’inscrire avec l’email d’un administrateur non confirmé ne lui retire pas son rôle")
	void administrateurGarde() throws Exception {
		base.update("UPDATE utilisateur SET email_confirme_le = NULL WHERE id = ?", jeu.admin);
		inscrire("admin@exemple.bj", "la phrase du pirate").andExpect(status().isConflict())
				.andExpect(content().string(containsString("Un compte existe déjà avec cet email.")));
		assertThat(base.queryForObject("SELECT role FROM utilisateur WHERE id = ?", String.class, jeu.admin)).isEqualTo("ADMINISTRATEUR");
		changer(demanderLien("admin"), "une phrase assez longue").andExpect(status().isOk());
		connecter("admin", "une phrase assez longue").andExpect(redirectedUrl("/admin/demandes"));
	}

	@Test
	@DisplayName("RG-41 : une demande dont l’email n’est pas confirmé ne se décide pas, même par une requête directe")
	void decisionAvantConfirmation() throws Exception {
		inscrireEnseignant("paul", "une phrase assez longue");
		ancienneDemande("paul");
		long demande = jeu.numero("SELECT max(id) FROM demande_enseignant");
		for (String accepter : new String[] { "true", "false" }) {
			envoyer(jeu.admin, "/admin/demandes/" + demande + "/decision", "accepter", accepter, "motif", "Illisible").andExpect(status().isConflict())
					.andExpect(content().string(containsString("Cette personne n’a pas encore confirmé son email.")));
		}
		assertThat(compter("demande_enseignant", "id = ? AND decision IS NULL", demande)).isEqualTo(1);
		assertThat(courrier.de("paul")).as("le lien de confirmation, et aucune réponse").hasSize(1);
		lire(jeu.admin, "/admin/demandes").andExpect(content().string(not(containsString("Paul Aho"))));
		confirmer(courrier.dernierJeton("paul"), "une phrase assez longue").andExpect(authenticated());
		lire(jeu.admin, "/admin/demandes").andExpect(content().string(containsString("Paul Aho")));
	}

	@Test
	@DisplayName("ENF-08 : quand la base ne répond pas, la connexion ne dit pas que le mot de passe est faux")
	void connexionSansBase() throws Exception {
		base.execute("ALTER TABLE utilisateur RENAME TO utilisateur_absent");
		try {
			connecter("awa", Jeu.MOT_DE_PASSE).andExpect(unauthenticated()).andExpect(redirectedUrl("/connexion?indisponible"));
		} finally {
			base.execute("ALTER TABLE utilisateur_absent RENAME TO utilisateur");
		}
		web.perform(get("/connexion?indisponible")).andExpect(content().string(containsString("Le service ne répond pas pour le moment.")))
				.andExpect(content().string(not(containsString("incorrect"))));
	}

	@Test
	@DisplayName("ENF-08 : un caractère invisible dans l’email est ignoré, il ne donne pas un message sans rapport")
	void emailCaractereNul() throws Exception {
		web.perform(post("/mot-de-passe/oubli").param("email", "awa\0@exemple.bj").with(csrf())).andExpect(status().isOk());
		assertThat(courrier.de("awa")).hasSize(1);
		connecter("awa\0", Jeu.MOT_DE_PASSE).andExpect(authenticated());
	}

	@Test
	@DisplayName("ENF-08 : le motif d’un refus tient en 2 000 caractères, comme dans le formulaire")
	void motifTropLong() throws Exception {
		String decision = "/admin/demandes/" + demandeDe(jeu.clarisse) + "/decision";
		envoyer(jeu.admin, decision, "accepter", "false", "motif", "a".repeat(2001)).andExpect(status().isConflict())
				.andExpect(content().string(containsString("Ce texte est trop long.")));
		envoyer(jeu.admin, decision, "accepter", "false", "motif", "a".repeat(1999) + "\0b").andExpect(status().is3xxRedirection());
		assertThat(compter("demande_enseignant", "length(motif) = 2000")).isEqualTo(1);
	}

	@Test
	@DisplayName("ENF-05 : un diplôme au nom très long est accepté, et son nom est coupé à 200 caractères")
	void nomDeDiplomeTresLong() throws Exception {
		base.update("DELETE FROM demande_enseignant WHERE enseignant_id = ?", jeu.clarisse);
		var fichier = new MockMultipartFile("diplomes", "x".repeat(240) + ".pdf", "application/pdf", PdfSimple.page("a", "b"));
		web.perform(multipart("/enseignant/demande").file(fichier).with(user(personne(jeu.clarisse))).with(csrf())).andExpect(status().is3xxRedirection());
		assertThat(base.queryForObject("SELECT max(length(nom_fichier)) FROM document", Integer.class)).isEqualTo(200);
	}
}
