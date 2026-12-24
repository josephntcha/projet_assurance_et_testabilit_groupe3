package bj.uac.ifri.uv.compte;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import bj.uac.ifri.uv.commun.Erreurs;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

import jakarta.servlet.http.HttpServletResponse;

/** Mot de passe oublié (CU-20). */
@Controller
public class MotDePasseController {

	private final MotDePasseService motsDePasse;
	private final OubliMotDePasse oublis;

	public MotDePasseController(MotDePasseService motsDePasse, OubliMotDePasse oublis) {
		this.motsDePasse = motsDePasse;
		this.oublis = oublis;
	}

	@GetMapping("/mot-de-passe/oubli")
	String oubli() {
		return "mot-de-passe-oubli";
	}

	@PostMapping("/mot-de-passe/oubli")
	String envoyer(@RequestParam String email, Model page) {
		oublis.demanderLien(email);
		page.addAttribute("email", email).addAttribute("envoye", true);
		return "mot-de-passe-oubli";
	}

	@GetMapping("/mot-de-passe/nouveau")
	String nouveau(@RequestParam(defaultValue = "") String jeton, Model page) {
		page.addAttribute("jeton", jeton).addAttribute("lienValide", motsDePasse.lienValide(jeton));
		return "mot-de-passe-nouveau";
	}

	@PostMapping("/mot-de-passe/nouveau")
	String changer(@RequestParam String jeton, @RequestParam String motDePasse, Model page, HttpServletResponse reponse) {
		try {
			motsDePasse.changer(jeton, motDePasse);
			page.addAttribute("change", true);
			return "mot-de-passe-nouveau";
		} catch (RegleNonRespectee refus) {
			reponse.setStatus(HttpStatus.CONFLICT.value());
			Erreurs.afficher(page, refus);
			return nouveau(jeton, page);
		}
	}
}
