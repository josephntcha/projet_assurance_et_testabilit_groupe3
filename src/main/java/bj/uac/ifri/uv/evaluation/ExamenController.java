package bj.uac.ifri.uv.evaluation;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import bj.uac.ifri.uv.catalogue.CoursPublieService;
import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.compte.CompteConnecte;

import jakarta.servlet.http.HttpServletResponse;

/** Passer l'examen final (CU-08). */
@Controller
public class ExamenController {

	private final ExamenService examens;
	private final EpreuveService epreuves;
	private final TentativeService tentatives;
	private final CoursPublieService publies;

	public ExamenController(ExamenService examens, EpreuveService epreuves, TentativeService tentatives, CoursPublieService publies) {
		this.examens = examens;
		this.epreuves = epreuves;
		this.tentatives = tentatives;
		this.publies = publies;
	}

	@GetMapping("/cours/{id}/examen")
	String presenter(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		page.addAttribute("cours", publies.publie(id));
		page.addAttribute("questions", epreuves.questions(personne.id(), id));
		page.addAttribute("etat", examens.etat(personne.id(), id));
		return "etudiant/examen";
	}

	@PostMapping("/cours/{id}/examen")
	String commencer(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page, HttpServletResponse reponse) {
		try {
			return "redirect:/tentatives/" + examens.commencer(personne.id(), id);
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return presenter(id, personne, page);
		}
	}

	/** Recharger cette page garde la même tentative (RG-36). */
	@GetMapping("/tentatives/{id}")
	String tentative(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		Tentative tentative = tentatives.sienne(id, personne.id());
		page.addAttribute("tentative", tentative);
		page.addAttribute("cours", tentative.questions().getFirst().cours());
		page.addAttribute("note", tentatives.note(tentative, personne.id()));
		page.addAttribute("etat", examens.etat(personne.id(), tentative.coursId()));
		page.addAttribute("enCours", tentatives.estEnCours(tentative, personne.id()));
		return "etudiant/tentative";
	}

	@PostMapping("/tentatives/{id}")
	String rendre(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, @RequestParam Map<String, String> champs) {
		tentatives.corriger(id, personne.id(), ReponsesFormulaire.lire(champs));
		return "redirect:/tentatives/" + id;
	}
}
