package bj.uac.ifri.uv.catalogue;

import java.util.Map;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.compte.CompteConnecte;
import bj.uac.ifri.uv.fichier.FichierPdf;
import bj.uac.ifri.uv.fichier.ReponsePdf;
import bj.uac.ifri.uv.fichier.StockageFichiers;

import jakarta.servlet.http.HttpServletResponse;

/** L'enseignant écrit ses cours (CU-12). Sert aussi les ressources, après contrôle du droit (RG-30). */
@Controller
public class CoursController {

	private final CoursService service;
	private final RedactionCours redaction;
	private final CoursRepository cours;
	private final RessourceService lecture;
	private final StockageFichiers stockage;

	public CoursController(CoursService service, RedactionCours redaction, CoursRepository cours, RessourceService lecture, StockageFichiers stockage) {
		this.service = service;
		this.redaction = redaction;
		this.cours = cours;
		this.lecture = lecture;
		this.stockage = stockage;
	}

	@GetMapping("/enseignant/cours")
	String liste(@AuthenticationPrincipal CompteConnecte personne, Model page) {
		page.addAttribute("cours", service.enseignesPar(personne.id()));
		return "enseignant/cours-liste";
	}

	@PostMapping("/enseignant/cours")
	String creer(@RequestParam(defaultValue = "") String titre, @AuthenticationPrincipal CompteConnecte personne, Model page, HttpServletResponse reponse) {
		try {
			return "redirect:/enseignant/cours/" + service.creer(personne.id(), titre).id();
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return liste(personne, page);
		}
	}

	@GetMapping("/enseignant/cours/{id}")
	String modifier(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		Cours choisi = service.sien(id, personne.id());
		page.addAttribute("cours", choisi).addAttribute("publies", cours.publies());
		if (!page.containsAttribute("titreSaisi")) {
			page.addAttribute("titreSaisi", choisi.titre()).addAttribute("description", choisi.description());
		}
		return "enseignant/cours";
	}

	/** Titre et description sont enregistrés avec chaque bouton. En cas de refus, rien ne l'est, et la page garde la saisie. */
	@PostMapping("/enseignant/cours/{id}")
	String enregistrer(@PathVariable long id, @RequestParam String titre, @RequestParam(defaultValue = "") String description,
			@RequestParam Map<String, String> champs, @RequestParam(required = false) MultipartFile fichier,
			@AuthenticationPrincipal CompteConnecte personne, Model page, HttpServletResponse reponse, RedirectAttributes suite) {
		try {
			SaisieCours saisie = SaisieCours.de(champs, fichier);
			redaction.enregistrer(id, personne.id(), saisie);
			suite.addFlashAttribute("reussite", saisie.publie() ? "Cours publié" : "Modifications enregistrées");
			return "redirect:/enseignant/cours/" + id;
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			page.addAttribute("titreSaisi", titre).addAttribute("description", description).addAttribute("saisie", champs);
			page.addAttribute("fichierPerdu", fichier != null && !fichier.isEmpty());
			return modifier(id, personne, page);
		}
	}

	@GetMapping("/ressources/{id}")
	ResponseEntity<Resource> ressource(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne) {
		Ressource ressource = lecture.ouvrir(id, personne);
		if (ressource.estPdf()) {
			return ReponsePdf.de(stockage.lire(ressource.chemin()), ressource.titre());
		}
		return ResponseEntity.status(HttpStatus.SEE_OTHER).header(HttpHeaders.LOCATION, ressource.adresse()).build();
	}
}
