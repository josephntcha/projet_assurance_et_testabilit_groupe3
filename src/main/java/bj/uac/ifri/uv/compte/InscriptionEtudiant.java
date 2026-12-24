package bj.uac.ifri.uv.compte;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Crée le compte d'un étudiant, puis lui envoie le lien de confirmation (EF-01). */
@ServiceMetier
public class InscriptionEtudiant {

	private final CompteService comptes;
	private final ConfirmationService confirmation;

	public InscriptionEtudiant(CompteService comptes, ConfirmationService confirmation) {
		this.comptes = comptes;
		this.confirmation = confirmation;
	}

	public void inscrire(Identite identite, String motDePasse) {
		confirmation.envoyerLien(comptes.etudiant(identite, motDePasse));
	}
}
