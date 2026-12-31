package bj.uac.ifri.uv.catalogue;

import java.util.Arrays;
import java.util.Map;

import org.springframework.web.multipart.MultipartFile;

import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.fichier.FichierPdf;

/**
 * Le formulaire d'un cours. Tout ce que le bouton choisi ne demande pas vaut null, sauf un prérequis, un lien ou un PDF déjà
 * rempli : tous les boutons gardent aussi ce qui n'a pas encore été ajouté (EF-05).
 */
record SaisieCours(String titre, String description, boolean publie, String prerequis, String prerequisRetire, String titreLien, String url,
		String titrePdf, FichierPdf pdf, Long ressourceRetiree) {

	enum Action {
		ENREGISTRER, PUBLIER, AJOUTER_PREREQUIS, RETIRER_PREREQUIS, AJOUTER_PDF, AJOUTER_LIEN, RETIRER_RESSOURCE;

		private static Action lire(String nom) {
			return Arrays.stream(values()).filter(action -> action.name().equals(nom)).findFirst().orElseThrow(Introuvable.objet("Action"));
		}
	}

	static SaisieCours de(Map<String, String> champs, MultipartFile fichier) {
		String[] choix = champs.getOrDefault("action", Action.ENREGISTRER.name()).split(":", 2); // « RETIRER_RESSOURCE:12 » porte aussi l'objet visé
		Action action = Action.lire(choix[0]);
		String cible = choix.length > 1 ? choix[1] : "";
		String prerequisRetire = action == Action.RETIRER_PREREQUIS ? cible : null;
		String lien = champs.getOrDefault("url", "") + champs.getOrDefault("titreLien", "");
		String titrePdf = champs.getOrDefault("titrePdf", "");
		return new SaisieCours(champs.get("titre"), champs.getOrDefault("description", ""), action == Action.PUBLIER,
				sauf(prerequisRetire, rempli(champs, "prerequis", action == Action.AJOUTER_PREREQUIS)), prerequisRetire,
				champs.get("titreLien"), rempli(champs, "url", action == Action.AJOUTER_LIEN || !lien.isBlank()),
				titrePdf, pdf(fichier, action == Action.AJOUTER_PDF || !titrePdf.isBlank()),
				action == Action.RETIRER_RESSOURCE ? numero(cible) : null);
	}

	/** Retirer un prérequis dont le titre est encore dans le champ ne doit pas le remettre aussitôt. */
	private static String sauf(String retire, String titre) {
		return titre != null && titre.strip().equalsIgnoreCase(retire) ? null : titre;
	}

	private static String rempli(Map<String, String> champs, String nom, boolean demande) {
		String texte = champs.getOrDefault(nom, "");
		return texte.isBlank() && !demande ? null : texte;
	}

	private static FichierPdf pdf(MultipartFile fichier, boolean demande) {
		if (fichier != null && !fichier.isEmpty()) {
			return FichierPdf.de(fichier);
		}
		RegleNonRespectee.exiger(!demande, "Il manque le fichier.", "Choisissez un PDF, ou effacez son titre.");
		return null;
	}

	private static Long numero(String cible) {
		if (!cible.matches("\\d{1,18}")) {
			throw new Introuvable("Ressource");
		}
		return Long.valueOf(cible);
	}
}
