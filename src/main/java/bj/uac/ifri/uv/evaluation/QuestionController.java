package bj.uac.ifri.uv.evaluation;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.catalogue.CoursService;
import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.compte.CompteConnecte;
import jakarta.servlet.http.HttpServletResponse;

/** Écrire l'examen final et les questions d'orientation (CU-13). */
@Controller
@RequestMapping("/enseignant/cours/{id}/questions")
public class QuestionController {

	private static final int REPONSES_AFFICHEES = 3;
	private final QuestionService questions;
	private final CoursService cours;

	public QuestionController(QuestionService questions, CoursService cours) {
		this.questions = questions;
		this.cours = cours;
	}

	/** Ce que la page affiche : une question existante, une nouvelle, ou la saisie qui vient d'être refusée. */
	public record Saisie(Long question, String enonce, Integer points, List<String> reponses, List<Integer> bonnes) {

		static Saisie de(Question question) {
			List<Proposition> choix = question.propositions();
			return new Saisie(question.id(), question.enonce(), question.points(), choix.stream().map(Proposition::texte).toList(),
					choix.stream().filter(Proposition::correcte).map(p -> choix.indexOf(p)).toList());
		}

		static Saisie vide() {
			return new Saisie(null, "", 1, java.util.Collections.nCopies(REPONSES_AFFICHEES, ""), List.of());
		}

		Redaction redaction(boolean orientation) {
			return Redaction.de(enonce == null ? "" : enonce, orientation ? null : points == null ? Integer.valueOf(0) : points,
					reponses == null ? List.of() : reponses, bonnes == null ? List.of() : bonnes);
		}
	}

	@GetMapping
	String afficher(@PathVariable long id, @RequestParam(defaultValue = "false") boolean orientation,
			@RequestParam(required = false) Long question, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		page.addAttribute("cours", cours.sien(id, personne.id()));
		List<Question> liste = orientation ? questions.orientation(id) : questions.examen(id);
		page.addAttribute("orientation", orientation).addAttribute("questions", liste);
		page.addAttribute("total", liste.stream().mapToInt(q -> q.estOrientation() ? 0 : q.points()).sum());
		if (!page.containsAttribute("saisie")) {
			page.addAttribute("saisie", liste.stream().filter(q -> q.id().equals(question)).findFirst().map(Saisie::de).orElse(Saisie.vide()));
		}
		return "enseignant/questions";
	}

	@PostMapping
	String enregistrer(@PathVariable long id, @RequestParam(defaultValue = "false") boolean orientation,
			@RequestParam(defaultValue = "false") boolean retirer, @ModelAttribute("saisie") Saisie saisie,
			@AuthenticationPrincipal CompteConnecte personne, Model page, HttpServletResponse reponse, RedirectAttributes suite) {
		try {
			if (retirer && saisie.question() == null) {
				throw new Introuvable("Question");
			} else if (retirer) {
				questions.retirer(id, personne.id(), saisie.question());
			} else if (saisie.question() == null) {
				questions.ajouter(id, personne.id(), saisie.redaction(orientation));
			} else {
				questions.modifier(id, personne.id(), saisie.question(), saisie.redaction(orientation));
			}
			suite.addFlashAttribute("reussite", retirer ? "Question retirée" : "Question enregistrée");
			return "redirect:/enseignant/cours/" + id + "/questions?orientation=" + orientation;
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return afficher(id, orientation, saisie.question(), personne, page);
		}
	}
}
