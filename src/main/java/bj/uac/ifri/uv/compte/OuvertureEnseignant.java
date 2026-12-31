package bj.uac.ifri.uv.compte;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Ouvre le compte d'un enseignant et lui envoie le lien de confirmation (EF-02, RG-41). */
@ServiceMetier
public class OuvertureEnseignant {

	private final CompteService comptes;
	private final ConfirmationService confirmation;

	public OuvertureEnseignant(CompteService comptes, ConfirmationService confirmation) {
		this.comptes = comptes;
		this.confirmation = confirmation;
	}

	/** L'email part une fois tout enregistré : si un diplôme est ensuite refusé, rien n'est envoyé. */
	public long ouvrir(Identite identite, String motDePasse) {
		Utilisateur compte = comptes.enseignant(identite, motDePasse);
		confirmation.envoyerLien(compte);
		return compte.id();
	}
}
