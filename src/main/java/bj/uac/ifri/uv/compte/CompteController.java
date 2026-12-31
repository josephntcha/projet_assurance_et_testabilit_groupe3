package bj.uac.ifri.uv.compte;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.fichier.FichierPdf;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Création de compte, confirmation et connexion (CU-02, CU-03, CU-04). */
@Controller
public class CompteController {

	private static final String LIEN_PERIME = "redirect:/connexion?lienPerime";

	private final InscriptionCompte inscriptions;
	private final ConfirmationService confirmation;
	private final DepotDiplomes depot;
	private final DemandeService demandes;

	public CompteController(InscriptionCompte inscriptions, ConfirmationService confirmation, DepotDiplomes depot, DemandeService demandes) {
		this.inscriptions = inscriptions;
		this.confirmation = confirmation;
		this.depot = depot;
		this.demandes = demandes;
	}

	@GetMapping("/connexion")
	String connexion() {
		return "connexion";
	}

	@GetMapping("/inscription")
	String formulaire(@RequestParam(defaultValue = "ETUDIANT") Role role, Model page) {
		page.addAttribute("role", role == Role.ENSEIGNANT ? role : Role.ETUDIANT);
		return "inscription";
	}

	@PostMapping("/inscription")
	String inscrire(@RequestParam Role role, @RequestParam String prenom, @RequestParam String nom, @RequestParam String email,
			@RequestParam String motDePasse, Model page, HttpServletResponse reponse) {
		page.addAttribute("role", role).addAttribute("prenom", prenom).addAttribute("nom", nom).addAttribute("email", email);
		try {
			if (role == Role.ENSEIGNANT) {
				inscriptions.enseignant(new Identite(prenom, nom, email), motDePasse);
			} else {
				inscriptions.etudiant(new Identite(prenom, nom, email), motDePasse);
			}
			page.addAttribute("envoye", true);
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
		}
		return "inscription";
	}

	/** Le lien de l'email n'active rien : il ouvre la page qui demande le mot de passe. */
	@GetMapping("/confirmation")
	String confirmation(@RequestParam(defaultValue = "") String jeton, Model page) {
		page.addAttribute("jeton", jeton);
		return confirmation.lienValide(jeton) ? "confirmation" : LIEN_PERIME;
	}

	/** Le compte activé mène directement à l'accueil, ou à la page où l'enseignant dépose ses diplômes. */
	@PostMapping("/confirmation")
	String confirmer(@RequestParam String jeton, @RequestParam String motDePasse, Model page, HttpServletRequest requete,
			HttpServletResponse reponse) {
		try {
			return confirmation.confirmer(jeton, motDePasse).map(CompteConnecte::de).map(compte -> {
				ouvrirSession(compte, requete, reponse);
				return compte.estEtudiant() ? "redirect:/accueil?bienvenue" : "redirect:/enseignant/demande";
			}).orElse(LIEN_PERIME);
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return confirmation(jeton, page);
		}
	}

	private static void ouvrirSession(CompteConnecte compte, HttpServletRequest requete, HttpServletResponse reponse) {
		if (requete.getSession(false) != null) {
			requete.changeSessionId();
		}
		SecurityContext contexte = SecurityContextHolder.createEmptyContext();
		contexte.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(compte, null, compte.getAuthorities()));
		SecurityContextHolder.setContext(contexte);
		new HttpSessionSecurityContextRepository().saveContext(contexte, requete, reponse);
	}

	/** Première page d'un enseignant connecté : ses séances, ou ses diplômes tant qu'il n'a rien déposé (EF-02). */
	@GetMapping("/enseignant")
	String accueilEnseignant(@AuthenticationPrincipal CompteConnecte personne) {
		return demandes.demandes(personne.id()).isEmpty() ? "redirect:/enseignant/demande" : "redirect:/seances";
	}

	@GetMapping("/enseignant/demande")
	String demande(@AuthenticationPrincipal CompteConnecte personne, Model page) {
		page.addAttribute("demandes", demandes.demandes(personne.id()));
		return "enseignant/demande";
	}

	@PostMapping("/enseignant/demande")
	String deposer(@AuthenticationPrincipal CompteConnecte personne, @RequestParam(required = false) List<MultipartFile> diplomes,
			Model page, HttpServletResponse reponse) {
		try {
			depot.deposer(personne.id(), FichierPdf.tous(diplomes));
			return "redirect:/enseignant/demande";
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return demande(personne, page);
		}
	}
}
