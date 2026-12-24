package bj.uac.ifri.uv.apprentissage;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import bj.uac.ifri.uv.catalogue.CatalogueService;
import bj.uac.ifri.uv.catalogue.CoursPublieService;
import bj.uac.ifri.uv.catalogue.Cours;
import bj.uac.ifri.uv.catalogue.Cursus;
import bj.uac.ifri.uv.catalogue.Domaine;
import bj.uac.ifri.uv.compte.CompteConnecte;
import bj.uac.ifri.uv.evaluation.ExamenService;
import bj.uac.ifri.uv.evaluation.QuestionService;

/** Catalogue, cursus et fiche de cours : pages publiques, complétées pour l'étudiant connecté (CU-01, CU-05). */
@Controller
public class CatalogueController {

	private final CatalogueService catalogue;
	private final CoursPublieService publies;
	private final ProgressionService progression;
	private final ParcoursService parcours;
	private final ExamenService examens;
	private final QuestionService questions;

	public CatalogueController(CatalogueService catalogue, CoursPublieService publies, ProgressionService progression, ParcoursService parcours,
			ExamenService examens, QuestionService questions) {
		this.catalogue = catalogue;
		this.publies = publies;
		this.progression = progression;
		this.parcours = parcours;
		this.examens = examens;
		this.questions = questions;
	}

	@GetMapping("/")
	String catalogue(@RequestParam(required = false) Long domaine, @RequestParam(required = false) String q, Model page) {
		List<Domaine> domaines = catalogue.domaines();
		page.addAttribute("domaines", domaines).addAttribute("q", q);
		page.addAttribute("domaine", domaine != null ? catalogue.domaine(domaine) : domaines.isEmpty() ? null : domaines.getFirst());
		page.addAttribute("vedette", domaines.stream().flatMap(d -> d.sousFilieres().stream()).flatMap(s -> s.cursus().stream())
				.max(Comparator.comparingInt(cursus -> cursus.cours().size())).filter(cursus -> !cursus.cours().isEmpty()).orElse(null));
		page.addAttribute("autres", publies.sansCursus());
		if (q != null) {
			page.addAttribute("resultats", publies.rechercher(q));
		}
		return "catalogue";
	}

	@GetMapping("/cursus/{id}")
	String cursus(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		Cursus cursus = catalogue.cursus(id);
		page.addAttribute("cursus", cursus);
		boolean inscrit = estEtudiant(personne) && progression.cursusSuivis(personne.id()).stream().anyMatch(c -> c.id() == id);
		page.addAttribute("inscrit", inscrit);
		if (inscrit) {
			page.addAttribute("progression", progression.progression(personne.id(), id));
			page.addAttribute("communs", communs(cursus));
		}
		return "cursus";
	}

	/** Les cours de ce cursus qui comptent aussi ailleurs (RG-10). */
	private Map<Cours, List<Cursus>> communs(Cursus cursus) {
		return cursus.cours().stream().collect(Collectors.toMap(Function.identity(),
				cours -> catalogue.cursusContenant(cours.id()).stream().filter(autre -> !autre.id().equals(cursus.id())).toList(),
				(a, b) -> a, java.util.LinkedHashMap::new)).entrySet().stream().filter(e -> !e.getValue().isEmpty())
				.collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, java.util.LinkedHashMap::new));
	}

	@PostMapping("/cursus/{id}/inscription")
	String suivre(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne) {
		progression.suivre(personne.id(), catalogue.cursus(id).id());
		return "redirect:/cursus/" + id;
	}

	@GetMapping("/cours/{id}")
	String cours(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne, Model page) {
		Cours cours = publies.visiblePar(id, personne == null ? null : personne.id());
		boolean etudiant = estEtudiant(personne);
		boolean inscrit = etudiant && progression.estInscrit(personne.id(), id);
		page.addAttribute("cours", cours).addAttribute("cursus", catalogue.cursusContenant(id)).addAttribute("inscrit", inscrit);
		page.addAttribute("ressourcesOuvertes", inscrit || personne != null && (personne.estAdministrateur() || cours.appartientA(personne.id())));
		page.addAttribute("aExamen", !questions.examen(id).isEmpty());
		if (etudiant) {
			page.addAttribute("manquants", parcours.prerequisManquants(personne.id(), id));
			page.addAttribute("etat", examens.etat(personne.id(), id));
		}
		return "cours";
	}

	private static boolean estEtudiant(CompteConnecte personne) {
		return personne != null && personne.estEtudiant();
	}
}
