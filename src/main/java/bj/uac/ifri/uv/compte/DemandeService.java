package bj.uac.ifri.uv.compte;

import java.time.Clock;
import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Ouvre et lit les demandes de compte enseignant (EF-02, RG-02). */
@ServiceMetier
public class DemandeService {

	private final DemandeRepository demandes;
	private final UtilisateurRepository comptes;
	private final Clock horloge;

	public DemandeService(DemandeRepository demandes, UtilisateurRepository comptes, Clock horloge) {
		this.demandes = demandes;
		this.comptes = comptes;
		this.horloge = horloge;
	}

	/** La ligne de l'enseignant est verrouillée : deux envois en même temps ne font pas deux demandes. */
	public DemandeEnseignant ouvrir(long enseignantId, List<String> diplomes) {
		Utilisateur enseignant = comptes.verrouiller(enseignantId);
		return demandes.saveAndFlush(enseignant.demander(diplomes, horloge.instant()));
	}

	/** Les demandes de la personne, la plus récente en dernier. */
	public List<DemandeEnseignant> demandes(long enseignantId) {
		return comptes.exiger(enseignantId).demandes();
	}
}
