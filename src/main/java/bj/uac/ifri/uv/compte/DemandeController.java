package bj.uac.ifri.uv.compte;

import java.util.List;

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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.fichier.ReponsePdf;
import bj.uac.ifri.uv.fichier.StockageFichiers;

import jakarta.servlet.http.HttpServletResponse;

/** L'administrateur traite les demandes d'enseignants (CU-17). */
@Controller
public class DemandeController {

	private final DecisionService decisions;
	private final DiplomeService diplomes;
	private final DemandeRepository demandes;
	private final StockageFichiers stockage;

	public DemandeController(DecisionService decisions, DiplomeService diplomes, DemandeRepository demandes, StockageFichiers stockage) {
		this.decisions = decisions;
		this.diplomes = diplomes;
		this.demandes = demandes;
		this.stockage = stockage;
	}

	@GetMapping("/admin/demandes")
	String liste(@RequestParam(required = false) Long demande, Model page) {
		List<DemandeEnseignant> ouvertes = demandes.ouvertes();
		page.addAttribute("demandes", ouvertes);
		page.addAttribute("choisie", ouvertes.stream().filter(d -> d.id().equals(demande)).findFirst()
				.orElse(ouvertes.isEmpty() ? null : ouvertes.getFirst()));
		return "admin/demandes";
	}

	@PostMapping("/admin/demandes/{id}/decision")
	String decider(@PathVariable long id, @RequestParam boolean accepter, @RequestParam(defaultValue = "") String motif,
			@AuthenticationPrincipal CompteConnecte personne, Model page, HttpServletResponse reponse, RedirectAttributes suite) {
		try {
			if (accepter) {
				decisions.accepter(id, personne.id());
			} else {
				decisions.refuser(id, personne.id(), motif);
			}
			suite.addFlashAttribute("decision", accepter ? "Compte accepté" : "Demande refusée");
			return "redirect:/admin/demandes";
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			page.addAttribute("motifOuvert", !accepter);
			return liste(id, page);
		}
	}

	@GetMapping("/diplomes/{id}")
	ResponseEntity<Resource> diplome(@PathVariable long id, @AuthenticationPrincipal CompteConnecte personne) {
		Document document = diplomes.ouvrir(id, personne);
		return ReponsePdf.de(stockage.lire(document.chemin()), document.nomFichier());
	}
}
