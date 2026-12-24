package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.video.LienVideo;

/** L'état de la salle pour une personne. Le lien n'existe que si la salle est ouverte. */
public record AccesSalle(Reservation reservation, Statut statut, LienVideo lien) {

	public enum Statut {
		PAS_ENCORE, OUVERTE, FERMEE, EN_PANNE
	}

	/** RG-27 : refuse une séance annulée, et dit si la salle est ouverte. Le lien se demande ensuite au service vidéo. */
	static AccesSalle de(Reservation reservation, Instant maintenant) {
		RegleNonRespectee.exiger(!reservation.estAnnulee(maintenant), "Cette séance est annulée.",
				"Réservez un autre créneau depuis la fiche du cours.");
		if (reservation.salleOuverte(maintenant)) {
			return new AccesSalle(reservation, Statut.OUVERTE, null);
		}
		return new AccesSalle(reservation, maintenant.isBefore(reservation.debut()) ? Statut.PAS_ENCORE : Statut.FERMEE, null);
	}

	public boolean estOuverte() {
		return statut == Statut.OUVERTE;
	}
}
