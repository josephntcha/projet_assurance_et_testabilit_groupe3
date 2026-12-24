package bj.uac.ifri.uv.catalogue;

import java.util.Map;

import org.springframework.core.io.Resource;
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
import org.springframework.web.util.UriComponentsBuilder;

import bj.uac.ifri.uv.commun.Erreurs;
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
	private final ContenuCoursService contenu;
	private final CoursRepository cours;
	private final RessourcesCoursService ressources;
	private final PdfCoursService pdf;
	private final RessourceService lecture;
	private final StockageFichiers stockage;

	public CoursController(CoursService service, ContenuCoursService contenu, CoursRepository cours, RessourcesCoursService ressources,
			PdfCoursService pdf, RessourceService lecture, StockageFichiers stockage) {
		this.service = service;
		this.contenu = contenu;
		this.cours = cours;
		this.ressources = ressources;
		this.pdf = pdf;
		this.lecture = lecture;
		this.stockage = stockage;
	}

	/** Les actions du formulaire. Titre et description sont enregistrés à chaque envoi, pour ne rien perdre. */
	enum Action {
		ENREGISTRER, PUBLIER, AJOUTER_PREREQUIS, RETIRER_PREREQUIS, AJOUTER_PDF, AJOUTER_LIEN, RETIRER_RESSOURCE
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
		if (!page.containsAttribute("titre")) {
			page.addAttribute("titre", choisi.titre()).addAttribute("description", choisi.description());
		}
		return "enseignant/cours";
	}

	@PostMapping("/enseignant/cours/{id}")
	String enregistrer(@PathVariable long id, @RequestParam(defaultValue = "ENREGISTRER") String action, @RequestParam String titre,
			@RequestParam(defaultValue = "") String description, @RequestParam Map<String, String> champs,
			@RequestParam(required = false) MultipartFile fichier, @AuthenticationPrincipal CompteConnecte personne, Model page,
			HttpServletResponse reponse, RedirectAttributes suite) {
		try {
			String[] choix = action.split(":", 2); // « RETIRER_RESSOURCE:12 » porte aussi l'objet visé
			contenu.enregistrer(id, personne.id(), titre, description);
			executer(Action.valueOf(choix[0]), choix.length > 1 ? choix[1] : "", id, personne.id(), champs, fichier);
			suite.addFlashAttribute("reussite", "PUBLIER".equals(action) ? "Cours publié" : "Modifications enregistrées");
			return "redirect:/enseignant/cours/" + id;
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			page.addAttribute("titre", titre).addAttribute("description", description);
			return modifier(id, personne, page);
		}
	}

	private void executer(Action action, String cible, long id, long enseignantId, Map<String, String> champs, MultipartFile fichier) {
		switch (action) {
			case ENREGISTRER -> { }
			case PUBLIER -> service.publier(id, enseignantId);
			case AJOUTER_PREREQUIS -> contenu.ajouterPrerequis(id, enseignantId, champs.getOrDefault("prerequis", ""));
			case RETIRER_PREREQUIS -> contenu.retirerPrerequis(id, enseignantId, cible);
			case AJOUTER_LIEN -> ressources.ajouterLien(id, enseignantId, champs.get("titreLien"), champs.getOrDefault("url", ""));
			case RETIRER_RESSOURCE -> ressources.retirer(id, enseignantId, Long.parseLong(cible));
			case AJOUTER_PDF -> {
				if (fichier == null || fichier.isEmpty()) {
					throw new RegleNonRespectee("Il manque le fichier.", "Choisissez un PDF, puis ajoutez-le.");
				}
				pdf.ajouter(id, enseignantId, champs.getOrDefault("titrePdf", ""), FichierPdf.de(fichier));
			}
		}
	}

	@GetMapping("/ressources/{id}")
	ResponseEntity<Resource> ressource(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne) {
		Ressource ressource = lecture.ouvrir(id, personne);
		if (ressource.estPdf()) {
			return ReponsePdf.de(stockage.lire(ressource.chemin()), ressource.titre());
		}
		return ResponseEntity.status(HttpStatus.SEE_OTHER).location(UriComponentsBuilder.fromUriString(ressource.url()).encode().build().toUri()).build();
	}
}
