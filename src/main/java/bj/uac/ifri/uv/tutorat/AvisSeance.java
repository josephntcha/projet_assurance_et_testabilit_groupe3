package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

import org.springframework.context.ApplicationEventPublisher;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Annonce ce qui arrive à une séance. L'email part ensuite, une fois la transaction validée. */
@ServiceMetier
public class AvisSeance {

	private final ReservationRepository reservations;
	private final ApplicationEventPublisher courrier;

	public AvisSeance(ReservationRepository reservations, ApplicationEventPublisher courrier) {
		this.reservations = reservations;
		this.courrier = courrier;
	}

	public void reservee(long reservationId) {
		courrier.publishEvent(new CourrierSeance(CourrierSeance.Motif.RESERVEE, reservations.exiger(reservationId).seance()));
	}

	public void annuleeParEtudiant(Reservation reservation) {
		courrier.publishEvent(new CourrierSeance(CourrierSeance.Motif.ANNULEE_PAR_ETUDIANT, reservation.seance()));
	}

	/** Sans effet si personne n'avait réservé ce créneau. */
	public void creneauAnnule(long plageId, Instant debut) {
		reservations.active(plageId, debut).ifPresent(reservation -> courrier.publishEvent(
				new CourrierSeance(CourrierSeance.Motif.ANNULEE_PAR_ENSEIGNANT, reservation.seance())));
	}
}
