package bj.uac.ifri.uv.compte;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Ce qu'une personne saisit pour créer son compte. */
public record Identite(String prenom, String nom, String email) {

	public Identite {
		prenom = prenom.strip();
		nom = nom.strip();
		email = email.strip();
		if (prenom.isEmpty() || nom.isEmpty()) {
			throw new RegleNonRespectee("Il manque votre prénom ou votre nom.", "Remplissez les deux champs.");
		}
		if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s.]+")) {
			throw new RegleNonRespectee("Il manque le @ ou le nom de domaine.", "Exemple : awa@exemple.bj");
		}
	}
}
