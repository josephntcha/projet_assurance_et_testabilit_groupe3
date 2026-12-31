package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.compte.CompteConnecte;

import jakarta.servlet.http.HttpServletResponse;

/** L'enseignant publie ses disponibilités et annule un créneau (CU-14, CU-15). */
@Controller
public class DisponibiliteController {

	private final PlageService plages;
	private final CreneauService creneaux;
	private final Clock horloge;

	public DisponibiliteController(PlageService plages, CreneauService creneaux, Clock horloge) {
		this.plages = plages;
		this.creneaux = creneaux;
		this.horloge = horloge;
	}

	/** Le formulaire. « date » est la date de fin d'une plage hebdomadaire, ou le jour d'une plage ponctuelle. */
	public record Saisie(boolean ponctuelle, DayOfWeek jour, LocalTime de, LocalTime a, LocalDate date, Integer duree) {

		static Saisie parDefaut(LocalDate aujourdhui) {
			return new Saisie(false, DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(10, 0), aujourdhui.plusMonths(3), 30);
		}

		Horaire horaire(LocalDate aujourdhui) {
			if (de == null || a == null || date == null || duree == null || !ponctuelle && jour == null) {
				throw new RegleNonRespectee("Il manque une date ou une heure.", "Remplissez tous les champs.");
			}
			return ponctuelle ? Horaire.ponctuel(date, aujourdhui, de, a, duree) : Horaire.hebdomadaire(jour, aujourdhui, date, de, a, duree);
		}
	}

	@GetMapping("/disponibilites")
	String afficher(@AuthenticationPrincipal CompteConnecte personne, Model page) {
		page.addAttribute("plages", plages.publiees(personne.id())).addAttribute("jours", DayOfWeek.values());
		if (!page.containsAttribute("saisie")) {
			page.addAttribute("saisie", Saisie.parDefaut(aujourdhui()));
		}
		return "enseignant/disponibilites";
	}

	@PostMapping("/disponibilites")
	String publier(@ModelAttribute("saisie") Saisie saisie, @AuthenticationPrincipal CompteConnecte personne, Model page,
			HttpServletResponse reponse, RedirectAttributes suite) {
		try {
			plages.publier(personne.id(), saisie.horaire(aujourdhui()));
			suite.addFlashAttribute("publiee", true);
			return "redirect:/disponibilites";
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return afficher(personne, page);
		}
	}

	private LocalDate aujourdhui() {
		return Dates.jour(horloge.instant());
	}

	/** « depuis » ramène à la page où se trouvait le créneau, si ce n'était pas la première. */
	@PostMapping("/creneaux/annulation")
	String annuler(@RequestParam long plage, @RequestParam Instant debut, @RequestParam(required = false) LocalDate depuis,
			@AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		creneaux.annuler(plage, debut, personne.id());
		suite.addFlashAttribute("reussite", "Créneau annulé")
				.addFlashAttribute("detail", "S’il était réservé, l’étudiant est prévenu par email et ne perd aucun point.");
		return depuis == null ? "redirect:/seances" : "redirect:/seances?depuis=" + depuis;
	}
}
