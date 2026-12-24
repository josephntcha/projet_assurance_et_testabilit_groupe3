package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.util.Comparator;
import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Les séances d'un étudiant, à venir puis passées. */
@ServiceMetier
public class SeancesEtudiant {

	private final ReservationRepository reservations;
	private final Clock horloge;

	public SeancesEtudiant(ReservationRepository reservations, Clock horloge) {
		this.reservations = reservations;
		this.horloge = horloge;
	}

	public Reservation sienne(long reservationId, long etudiantId) {
		return reservations.exiger(reservationId).pour(etudiantId);
	}

	/** De la plus proche à la plus lointaine. Une séance en cours en fait partie. */
	public List<Reservation> aVenir(long etudiantId) {
		return reservations.deEtudiant(etudiantId).stream().filter(this::estAVenir)
				.sorted(Comparator.comparing(Reservation::debut)).toList();
	}

	/** Terminées ou annulées, de la plus récente à la plus ancienne. */
	public List<Reservation> passees(long etudiantId) {
		return reservations.deEtudiant(etudiantId).stream().filter(seance -> !estAVenir(seance)).toList();
	}

	private boolean estAVenir(Reservation seance) {
		return seance.etat(horloge.instant()) == Reservation.Etat.A_VENIR;
	}
}
