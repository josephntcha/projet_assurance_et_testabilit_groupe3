package bj.uac.ifri.uv.compte;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Crée un compte, puis lui envoie le lien de confirmation (EF-01, RG-41). Un enseignant dépose ses diplômes ensuite (EF-02). */
@ServiceMetier
public class InscriptionCompte {

	private final CompteService comptes;
	private final ConfirmationService confirmation;

	public InscriptionCompte(CompteService comptes, ConfirmationService confirmation) {
		this.comptes = comptes;
		this.confirmation = confirmation;
	}

	public void etudiant(Identite identite, String motDePasse) {
		confirmation.envoyerLien(comptes.etudiant(identite, motDePasse));
	}

	public void enseignant(Identite identite, String motDePasse) {
		confirmation.envoyerLien(comptes.enseignant(identite, motDePasse));
	}
}
