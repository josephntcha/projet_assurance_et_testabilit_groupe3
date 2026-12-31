package bj.uac.ifri.uv.tutorat;

import java.time.Clock;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'étudiant annule sa séance (CU-10, EF-18). */
@ServiceMetier
public class AnnulationService {

	private final ReservationRepository reservations;
	private final AvisSeance avis;
	private final Clock horloge;

	public AnnulationService(ReservationRepository reservations, AvisSeance avis, Clock horloge) {
		this.reservations = reservations;
		this.avis = avis;
		this.horloge = horloge;
	}

	/** La pénalité ne s'enregistre pas : elle se déduit de la date d'annulation et du début (RG-22). */
	public Reservation annuler(long reservationId, long etudiantId, int coutAnnonce) {
		Reservation reservation = reservations.exigerPourModifier(reservationId).pour(etudiantId);
		reservation.annuler(horloge.instant(), coutAnnonce);
		avis.annuleeParEtudiant(reservation);
		return reservation;
	}
}
