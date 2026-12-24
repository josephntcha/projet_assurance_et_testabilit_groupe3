package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Réserver une séance (CU-09). Ne connaît ni l'email ni la vidéo. */
@ServiceMetier
public class ReservationService {

	private final DroitReserver droit;
	private final PreparationReservation preparation;
	private final ReservationRepository reservations;
	private final AvisSeance avis;

	public ReservationService(DroitReserver droit, PreparationReservation preparation, ReservationRepository reservations, AvisSeance avis) {
		this.droit = droit;
		this.preparation = preparation;
		this.reservations = reservations;
		this.avis = avis;
	}

	/** Deux étudiants différents sont départagés par l'index unique de la base (RG-18). */
	public long reserver(long etudiantId, long plageId, Instant debut, long coursId) {
		droit.verifier(etudiantId, coursId);
		long id = reservations.enregistrer(preparation.preparer(etudiantId, plageId, debut, coursId));
		avis.reservee(id);
		return id;
	}
}
