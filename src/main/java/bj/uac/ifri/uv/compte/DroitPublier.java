package bj.uac.ifri.uv.compte;

import org.springframework.stereotype.Component;

import bj.uac.ifri.uv.commun.AccesRefuse;

/** RG-01 : un enseignant non validé ne publie ni cours ni disponibilité. */
@Component
public class DroitPublier {

	private final UtilisateurRepository comptes;

	public DroitPublier(UtilisateurRepository comptes) {
		this.comptes = comptes;
	}

	/** Rend l'enseignant, dont la ligne est verrouillée jusqu'à la fin de la transaction. */
	public Utilisateur exiger(long enseignantId) {
		Utilisateur enseignant = comptes.verrouiller(enseignantId);
		if (enseignant.demandes().isEmpty()) {
			throw new AccesRefuse("Vous n’avez pas encore de demande.", "Déposez vos diplômes pour demander le droit de publier.");
		}
		if (!enseignant.peutPublier()) {
			boolean aLEtude = enseignant.demandes().stream().anyMatch(DemandeEnseignant::estOuverte);
			throw aLEtude ? new AccesRefuse("Votre demande est à l’étude.", "Vous pourrez publier dès qu’elle sera acceptée.")
					: new AccesRefuse("Votre demande est refusée.", "Déposez une nouvelle demande avec d’autres documents.");
		}
		return enseignant;
	}
}
