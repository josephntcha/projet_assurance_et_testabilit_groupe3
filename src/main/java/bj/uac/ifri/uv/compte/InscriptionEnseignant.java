package bj.uac.ifri.uv.compte;

import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.fichier.FichierPdf;

/** Crée le compte et la demande ensemble : si un diplôme est refusé, rien n'est enregistré. */
@ServiceMetier
public class InscriptionEnseignant {

	private final OuvertureEnseignant comptes;
	private final DepotDiplomes depot;

	public InscriptionEnseignant(OuvertureEnseignant comptes, DepotDiplomes depot) {
		this.comptes = comptes;
		this.depot = depot;
	}

	public void inscrire(Identite identite, String motDePasse, List<FichierPdf> diplomes) {
		depot.deposer(comptes.ouvrir(identite, motDePasse), diplomes);
	}
}
