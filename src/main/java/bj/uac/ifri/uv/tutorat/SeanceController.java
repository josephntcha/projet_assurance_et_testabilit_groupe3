package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.LocalDate;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.compte.CompteConnecte;
import jakarta.servlet.http.HttpServletResponse;

/** Séances de l'étudiant et de l'enseignant, absences et salle (CU-10, CU-11, CU-16). */
@Controller
public class SeanceController {

	private final SeancesEtudiant seancesEtudiant;
	private final SeancesEnseignant seancesEnseignant;
	private final DisciplineService discipline;
	private final AbsenceService absences;
	private final SalleService salles;
	private final Clock horloge;

	public SeanceController(SeancesEtudiant seancesEtudiant, SeancesEnseignant seancesEnseignant, DisciplineService discipline,
			AbsenceService absences, SalleService salles, Clock horloge) {
		this.seancesEtudiant = seancesEtudiant;
		this.seancesEnseignant = seancesEnseignant;
		this.discipline = discipline;
		this.absences = absences;
		this.salles = salles;
		this.horloge = horloge;
	}

	@GetMapping("/seances")
	String seances(@RequestParam(required = false) LocalDate depuis, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		if (!personne.estEtudiant()) {
			Quinzaine quinzaine = Quinzaine.de(depuis, bj.uac.ifri.uv.commun.Dates.jour(horloge.instant()));
			page.addAttribute("jours", seancesEnseignant.aVenir(personne.id(), quinzaine.depuis(), quinzaine.jusque()));
			page.addAttribute("passees", seancesEnseignant.passees(personne.id()));
			page.addAttribute("quinzaine", quinzaine).addAttribute("aujourdhui", quinzaine.aujourdhui());
			return "enseignant/seances";
		}
		page.addAttribute("aVenir", seancesEtudiant.aVenir(personne.id()));
		page.addAttribute("passees", seancesEtudiant.passees(personne.id()));
		page.addAttribute("score", discipline.score(personne.id()));
		return "etudiant/seances";
	}

	@PostMapping("/reservations/{id}/absence")
	String marquerAbsent(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		absences.marquer(id, personne.id());
		suite.addFlashAttribute("reussite", "Absence notée").addFlashAttribute("detail", "En cas d’erreur, vous pouvez l’annuler.");
		return "redirect:/seances";
	}

	@PostMapping("/reservations/{id}/absence/annulation")
	String annulerAbsence(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		absences.annuler(id, personne.id());
		suite.addFlashAttribute("reussite", "Absence annulée").addFlashAttribute("detail", "Les points ne sont plus retirés à l’étudiant.");
		return "redirect:/seances";
	}

	/** « entree » vient du bouton d'entrée : sans lui, la page montre les réglages du micro et de la caméra. */
	@GetMapping("/seances/{id}/salle")
	String salle(@PathVariable long id, @RequestParam(required = false) String entree, @RequestParam(defaultValue = "false") boolean micro,
			@RequestParam(defaultValue = "false") boolean camera, @AuthenticationPrincipal CompteConnecte personne, Model page,
			HttpServletResponse reponse) {
		AccesSalle acces = salles.acces(personne, id);
		page.addAttribute("acces", acces).addAttribute("seance", acces.reservation());
		page.addAttribute("dedans", entree != null && acces.lien() != null).addAttribute("micro", micro).addAttribute("camera", camera);
		if (acces.statut() == AccesSalle.Statut.EN_PANNE) {
			reponse.setStatus(HttpStatus.SERVICE_UNAVAILABLE.value());
		}
		return "salle";
	}
}
