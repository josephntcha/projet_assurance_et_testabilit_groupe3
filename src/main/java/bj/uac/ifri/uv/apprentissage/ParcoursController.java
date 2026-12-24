package bj.uac.ifri.uv.apprentissage;

import java.time.Clock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.catalogue.CatalogueService;
import bj.uac.ifri.uv.catalogue.CoursPublieService;
import bj.uac.ifri.uv.catalogue.Cours;
import bj.uac.ifri.uv.catalogue.Cursus;
import bj.uac.ifri.uv.compte.CompteConnecte;
import bj.uac.ifri.uv.evaluation.EtatExamen;
import bj.uac.ifri.uv.evaluation.ExamenService;
import bj.uac.ifri.uv.tutorat.DisciplineService;
import bj.uac.ifri.uv.tutorat.Reservation;
import bj.uac.ifri.uv.tutorat.SeancesEtudiant;

/** Accueil de l'étudiant et parcours spécialisé (CU-05, CU-06). */
@Controller
public class ParcoursController {

	private final ParcoursService parcours;
	private final ProgressionService progression;
	private final CatalogueService catalogue;
	private final CoursPublieService publies;
	private final ExamenService examens;
	private final SeancesEtudiant seances;
	private final DisciplineService discipline;
	private final Clock horloge;

	public ParcoursController(ParcoursService parcours, ProgressionService progression, CatalogueService catalogue, CoursPublieService publies,
			ExamenService examens, SeancesEtudiant seances, DisciplineService discipline, Clock horloge) {
		this.parcours = parcours;
		this.progression = progression;
		this.catalogue = catalogue;
		this.publies = publies;
		this.examens = examens;
		this.seances = seances;
		this.discipline = discipline;
		this.horloge = horloge;
	}

	/** Un cours du parcours, avec la prochaine séance et l'état de l'examen. */
	public record CoursSuivi(Etape etape, Reservation seance, EtatExamen examen) {

		public long attenteHeures(java.time.Instant maintenant) {
			return java.time.Duration.between(maintenant, examen.ouvreLe()).plusMinutes(59).toHours();
		}
	}

	@GetMapping("/accueil")
	String accueil(@AuthenticationPrincipal CompteConnecte personne, Model page) {
		Map<Cursus, Progression> suivis = new LinkedHashMap<>();
		progression.cursusSuivis(personne.id()).forEach(cursus -> suivis.put(cursus, progression.progression(personne.id(), cursus.id())));
		List<Reservation> aVenir = seances.aVenir(personne.id());
		page.addAttribute("prochaine", aVenir.isEmpty() ? null : aVenir.getFirst());
		page.addAttribute("suivis", suivis).addAttribute("parcours", coursSuivis(personne.id()));
		page.addAttribute("score", discipline.score(personne.id()));
		return "etudiant/accueil";
	}

	private List<CoursSuivi> coursSuivis(long etudiantId) {
		List<Reservation> aVenir = seances.aVenir(etudiantId);
		return parcours.contenu(etudiantId).stream().map(etape -> new CoursSuivi(etape, aVenir.stream()
				.filter(seance -> seance.cours().id() == etape.coursId()).findFirst().orElse(null),
				examens.etat(etudiantId, etape.coursId()))).toList();
	}

	@GetMapping("/parcours")
	String parcours(@AuthenticationPrincipal CompteConnecte personne, @RequestParam(defaultValue = "") String q, Model page) {
		List<CoursSuivi> suivis = coursSuivis(personne.id());
		Map<Cours, List<String>> trouves = new LinkedHashMap<>();
		publies.rechercher(q).forEach(cours -> trouves.put(cours, parcours.prerequisManquants(personne.id(), cours.id())));
		page.addAttribute("suivis", suivis).addAttribute("q", q).addAttribute("trouves", trouves);
		page.addAttribute("dejaAjoutes", suivis.stream().map(suivi -> suivi.etape().coursId()).toList());
		page.addAttribute("publies", publies.tous()).addAttribute("domaines", catalogue.domaines());
		return "etudiant/parcours";
	}

	@PostMapping("/parcours/{coursId}/ajout")
	String ajouter(@PathVariable long coursId, @AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		parcours.ajouter(personne.id(), coursId);
		suite.addFlashAttribute("ajoute", publies.publie(coursId).titre());
		return "redirect:/parcours";
	}

	/** Se fait tout de suite, avec un retour possible. Une séance déjà réservée reste prévue (RG-38). */
	@PostMapping("/parcours/{coursId}/retrait")
	String retirer(@PathVariable long coursId, @AuthenticationPrincipal CompteConnecte personne, RedirectAttributes suite) {
		Cours cours = publies.publie(coursId);
		parcours.retirer(personne.id(), coursId);
		suite.addFlashAttribute("retire", cours.titre()).addFlashAttribute("retireId", coursId);
		seances.aVenir(personne.id()).stream().filter(seance -> seance.cours().id() == coursId).findFirst()
				.ifPresent(seance -> suite.addFlashAttribute("seanceGardee", seance.rendezVous(horloge.instant())));
		return "redirect:/parcours";
	}
}
