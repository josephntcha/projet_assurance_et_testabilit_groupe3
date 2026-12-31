package bj.uac.ifri.uv.compte;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.limite;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Ce qu'une personne saisit pour créer son compte. */
public record Identite(String prenom, String nom, String email) {

	private static final int NOM = 100;

	public Identite {
		prenom = limite(prenom, NOM);
		nom = limite(nom, NOM);
		email = limite(email, RegleNonRespectee.TITRE);
		if (prenom.isEmpty() || nom.isEmpty()) {
			throw new RegleNonRespectee("Il manque votre prénom ou votre nom.", "Remplissez les deux champs.");
		}
		if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s.]+")) {
			throw new RegleNonRespectee("Il manque le @ ou le nom de domaine.", "Exemple : awa@exemple.bj");
		}
	}
}
