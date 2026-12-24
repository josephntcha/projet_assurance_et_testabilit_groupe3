package bj.uac.ifri.uv.tutorat;

import java.time.Clock;

import bj.uac.ifri.uv.commun.ServiceMetier;

/**
 * Envoie un rappel dans sa propre transaction. Si aucun des deux emails ne part, la ligne qui le note est annulée
 * et le rappel repartira. Si un seul part, elle reste : sinon ce participant recevrait le même rappel chaque minute.
 */
@ServiceMetier
public class EnvoiRappel {

	private final ReservationRepository reservations;
	private final EnvoiCourrierSeance courrier;
	private final Clock horloge;

	public EnvoiRappel(ReservationRepository reservations, EnvoiCourrierSeance courrier, Clock horloge) {
		this.reservations = reservations;
		this.courrier = courrier;
		this.horloge = horloge;
	}

	public void envoyer(long reservationId, int delai) {
		if (reservations.noterRappel(reservationId, delai, horloge.instant()) > 0) {
			courrier.rappeler(reservations.exiger(reservationId).seance(), delai);
		}
	}
}
