package bj.uac.ifri.uv.apprentissage;

import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import bj.uac.ifri.uv.catalogue.CatalogueService;
import bj.uac.ifri.uv.compte.CompteConnecte;
import bj.uac.ifri.uv.evaluation.OrientationService;
import bj.uac.ifri.uv.evaluation.ReponsesFormulaire;
import bj.uac.ifri.uv.evaluation.ResultatOrientation;

/** Passer un QCM d'orientation, puis choisir ses cours (CU-07). */
@Controller
@RequestMapping("/orientation/{domaineId}")
public class OrientationController {

	private final OrientationService orientation;
	private final CatalogueService catalogue;
	private final ParcoursService parcours;

	public OrientationController(OrientationService orientation, CatalogueService catalogue, ParcoursService parcours) {
		this.orientation = orientation;
		this.catalogue = catalogue;
		this.parcours = parcours;
	}

	@GetMapping
	String questions(@PathVariable long domaineId, Model page) {
		page.addAttribute("domaine", catalogue.domaine(domaineId)).addAttribute("questions", orientation.assembler(domaineId).questions());
		return "etudiant/orientation";
	}

	/** Le résultat s'affiche seulement : rien n'est enregistré. */
	@PostMapping
	String resultat(@PathVariable long domaineId, @RequestParam Map<String, String> champs, Model page) {
		List<ResultatOrientation> resultats = orientation.assembler(domaineId).corriger(ReponsesFormulaire.lire(champs));
		page.addAttribute("domaine", catalogue.domaine(domaineId));
		page.addAttribute("proposes", resultats.stream().filter(resultat -> !resultat.estAcquis()).toList());
		page.addAttribute("acquis", resultats.stream().filter(ResultatOrientation::estAcquis).map(ResultatOrientation::titre).toList());
		return "etudiant/orientation";
	}

	@PostMapping(params = "choisir")
	String choisir(@RequestParam(defaultValue = "") List<Long> cours, @AuthenticationPrincipal CompteConnecte personne) {
		parcours.ajouterTous(personne.id(), cours);
		return "redirect:/parcours";
	}
}
