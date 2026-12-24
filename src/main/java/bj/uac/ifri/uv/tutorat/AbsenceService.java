package bj.uac.ifri.uv.tutorat;

import java.time.Clock;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'enseignant note une absence, ou annule une absence notée par erreur (EF-21, RG-23, RG-37). */
@ServiceMetier
public class AbsenceService {

	private final ReservationRepository reservations;
	private final AbsenceRepository absences;
	private final Clock horloge;

	public AbsenceService(ReservationRepository reservations, AbsenceRepository absences, Clock horloge) {
		this.reservations = reservations;
		this.absences = absences;
		this.horloge = horloge;
	}

	public void marquer(long reservationId, long enseignantId) {
		Reservation reservation = reservations.exigerPourModifier(reservationId).pourEnseignant(enseignantId);
		absences.save(reservation.absence(horloge.instant()));
	}

	public void annuler(long reservationId, long enseignantId) {
		reservations.exigerPourModifier(reservationId).pourEnseignant(enseignantId);
		absences.exigerActive(reservationId).annuler(horloge.instant());
	}
}
