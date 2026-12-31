package bj.uac.ifri.uv.tutorat;

import java.time.Instant;
import java.time.LocalDate;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.catalogue.Cours;
import bj.uac.ifri.uv.catalogue.CoursPublieService;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.compte.CompteConnecte;

/** Réserver une séance, puis l'annuler (CU-09, CU-10). */
@Controller
public class ReservationController {

	private final ReservationService reservations;
	private final AnnulationService annulations;
	private final DroitReserver droit;
	private final AgendaService agenda;
	private final CoursPublieService publies;
	private final DisciplineService discipline;
	private final SeancesEtudiant seances;

	public ReservationController(ReservationService reservations, AnnulationService annulations, DroitReserver droit, AgendaService agenda,
			CoursPublieService publies, DisciplineService discipline, SeancesEtudiant seances) {
		this.reservations = reservations;
		this.annulations = annulations;
		this.droit = droit;
		this.agenda = agenda;
		this.publies = publies;
		this.discipline = discipline;
		this.seances = seances;
	}

	@GetMapping("/cours/{id}/creneaux")
	String creneaux(@PathVariable long id, @RequestParam(required = false) LocalDate semaine,
			@RequestParam(required = false) Long reservee, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		Cours cours = publies.publie(id);
		page.addAttribute("cours", cours);
		if (reservee != null) {
			page.addAttribute("seance", seances.sienne(reservee, personne.id()));
			return "etudiant/creneaux";
		}
		droit.exigerInscription(personne.id(), id);
		page.addAttribute("semaine", agenda.semaine(cours.enseignant().id(), semaine));
		return "etudiant/creneaux";
	}

	/** Un refus ramène aux créneaux, à jour, avec la cause au-dessus. */
	@PostMapping("/reservations")
	String reserver(@RequestParam long cours, @RequestParam long plage, @RequestParam Instant debut,
			@AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		try {
			return "redirect:/cours/" + cours + "/creneaux?reservee=" + reservations.reserver(personne.id(), plage, debut, cours);
		} catch (RegleNonRespectee refus) {
			suite.addFlashAttribute("refusCause", refus.cause()).addFlashAttribute("refusAide", refus.aide());
			return "redirect:/cours/" + cours + "/creneaux?semaine=" + bj.uac.ifri.uv.commun.Dates.jour(debut);
		}
	}

	/** Annonce le coût avant le clic, avec le nouveau score. Il est recalculé au moment de la confirmation. */
	@GetMapping("/reservations/{id}/annulation")
	String demanderAnnulation(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		Reservation reservation = seances.sienne(id, personne.id());
		int cout = reservation.coutAnnulation((Instant) page.getAttribute("maintenant"));
		page.addAttribute("aConfirmer", id).addAttribute("cout", cout);
		page.addAttribute("scoreApres", discipline.scoreApres(personne.id(), cout));
		page.addAttribute("aVenir", seances.aVenir(personne.id())).addAttribute("passees", seances.passees(personne.id()));
		page.addAttribute("score", discipline.score(personne.id()));
		return "etudiant/seances";
	}

	@PostMapping("/reservations/{id}/annulation")
	String annuler(@PathVariable long id, @RequestParam(defaultValue = "" + Reservation.COUT_ANNULATION) int cout,
			@AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		try {
			Reservation annulee = annulations.annuler(id, personne.id(), cout);
			suite.addFlashAttribute("annulee", annulee.enseignant().nomComplet());
			return "redirect:/seances";
		} catch (CoutAugmente refus) {
			suite.addFlashAttribute("refus", refus);
			return "redirect:/reservations/" + id + "/annulation";
		}
	}
}
