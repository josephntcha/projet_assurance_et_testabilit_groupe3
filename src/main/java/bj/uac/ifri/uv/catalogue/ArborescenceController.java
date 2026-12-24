package bj.uac.ifri.uv.catalogue;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

import jakarta.servlet.http.HttpServletResponse;

/** L'administrateur gère l'arborescence du catalogue (CU-18). */
@Controller
public class ArborescenceController {

	private final ArborescenceService arborescence;
	private final CursusService cursusGeres;
	private final CompositionCursus composition;
	private final CatalogueService catalogue;
	private final CoursPublieService publies;

	public ArborescenceController(ArborescenceService arborescence, CursusService cursusGeres, CompositionCursus composition,
			CatalogueService catalogue, CoursPublieService publies) {
		this.arborescence = arborescence;
		this.cursusGeres = cursusGeres;
		this.composition = composition;
		this.catalogue = catalogue;
		this.publies = publies;
	}

	enum Action {
		CREER_DOMAINE, RENOMMER_DOMAINE, SUPPRIMER_DOMAINE, CREER_SOUS_FILIERE, RENOMMER_SOUS_FILIERE, SUPPRIMER_SOUS_FILIERE,
		CREER_CURSUS, DECRIRE_CURSUS, SUPPRIMER_CURSUS, RANGER, RETIRER
	}

	@GetMapping("/admin/catalogue")
	String afficher(@RequestParam(required = false) Long cursus, Model page) {
		List<Domaine> domaines = catalogue.domaines();
		page.addAttribute("domaines", domaines).addAttribute("autres", publies.sansCursus()).addAttribute("publies", publies.tous());
		page.addAttribute("choisi", cursus != null ? catalogue.cursus(cursus) : domaines.stream().flatMap(d -> d.sousFilieres().stream())
				.flatMap(s -> s.cursus().stream()).findFirst().orElse(null));
		return "admin/catalogue";
	}

	/** « id » vise l'objet de l'action, « cursus » garde le cursus affiché. */
	@PostMapping("/admin/catalogue")
	String agir(@RequestParam Action action, @RequestParam(defaultValue = "0") long id, @RequestParam(defaultValue = "") String nom,
			@RequestParam(defaultValue = "") String description, @RequestParam(defaultValue = "0") long cours,
			@RequestParam(required = false) Long cursus, Model page, HttpServletResponse reponse, RedirectAttributes suite) {
		try {
			Long suivant = executer(action, id, nom, description, cours, cursus);
			suite.addFlashAttribute("reussite", "Catalogue enregistré");
			return "redirect:/admin/catalogue" + (suivant == null ? "" : "?cursus=" + suivant);
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return afficher(cursus, page);
		}
	}

	/** Rend le cursus à afficher ensuite. */
	private Long executer(Action action, long id, String nom, String description, long cours, Long cursus) {
		switch (action) {
			case CREER_DOMAINE -> arborescence.creerDomaine(nom);
			case RENOMMER_DOMAINE -> arborescence.renommerDomaine(id, nom);
			case SUPPRIMER_DOMAINE -> arborescence.supprimerDomaine(id);
			case CREER_SOUS_FILIERE -> arborescence.creerSousFiliere(id, nom);
			case RENOMMER_SOUS_FILIERE -> arborescence.renommerSousFiliere(id, nom);
			case SUPPRIMER_SOUS_FILIERE -> arborescence.supprimerSousFiliere(id);
			default -> {
				return executerCursus(action, id, nom, description, cours);
			}
		}
		return cursus;
	}

	private Long executerCursus(Action action, long id, String nom, String description, long cours) {
		switch (action) {
			case CREER_CURSUS -> {
				return cursusGeres.creer(id, nom, description);
			}
			case SUPPRIMER_CURSUS -> {
				cursusGeres.supprimer(id);
				return null;
			}
			case DECRIRE_CURSUS -> cursusGeres.decrire(id, nom, description);
			case RANGER -> composition.ranger(id, cours);
			case RETIRER -> composition.retirer(id, cours);
			default -> throw new IllegalArgumentException(action.name());
		}
		return id;
	}

	@PostMapping("/admin/cursus/{id}/ordre")
	String ordonner(@PathVariable long id, @RequestParam List<Long> cours, RedirectAttributes suite) {
		composition.ordonner(id, cours);
		suite.addFlashAttribute("reussite", "Ordre enregistré");
		return "redirect:/admin/catalogue?cursus=" + id;
	}
}
