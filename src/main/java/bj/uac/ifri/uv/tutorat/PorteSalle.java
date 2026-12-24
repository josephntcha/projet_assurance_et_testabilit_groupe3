package bj.uac.ifri.uv.tutorat;

import org.springframework.stereotype.Component;

import bj.uac.ifri.uv.compte.CompteConnecte;
import bj.uac.ifri.uv.video.FournisseurVideo;
import bj.uac.ifri.uv.video.Participant;
import bj.uac.ifri.uv.video.Salle;
import bj.uac.ifri.uv.video.VideoIndisponible;

/** Demande au service vidéo le lien d'une salle ouverte. Seul point de contact du tutorat avec la vidéo. */
@Component
class PorteSalle {

	private final FournisseurVideo video;

	PorteSalle(FournisseurVideo video) {
		this.video = video;
	}

	AccesSalle ouvrir(Reservation reservation, CompteConnecte personne) {
		Salle salle = new Salle("seance-" + reservation.id(), reservation.ouvertureSalle(), reservation.fermetureSalle());
		try {
			return new AccesSalle(reservation, AccesSalle.Statut.OUVERTE,
					video.lien(salle, new Participant(personne.id(), personne.nomComplet(), !personne.estEtudiant())));
		} catch (VideoIndisponible panne) {
			return new AccesSalle(reservation, AccesSalle.Statut.EN_PANNE, null);
		}
	}
}
