package bj.uac.ifri.uv.compte;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Un diplôme ne s'ouvre que par son propriétaire et par l'administrateur (ENF-02). */
@ServiceMetier
public class DiplomeService {

	private final DemandeRepository demandes;

	public DiplomeService(DemandeRepository demandes) {
		this.demandes = demandes;
	}

	public Document ouvrir(long documentId, CompteConnecte personne) {
		return demandes.exigerDocument(documentId).pour(personne);
	}
}
