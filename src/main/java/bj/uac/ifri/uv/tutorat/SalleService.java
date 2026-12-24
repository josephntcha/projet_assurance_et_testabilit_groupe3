package bj.uac.ifri.uv.tutorat;

import java.time.Clock;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.compte.CompteConnecte;

/** Droit d'entrer dans la salle, vérifié à chaque accès (EF-22, RG-26, RG-27, EQ-06). */
@ServiceMetier
public class SalleService {

	private final ReservationRepository reservations;
	private final PorteSalle porte;
	private final Clock horloge;

	public SalleService(ReservationRepository reservations, PorteSalle porte, Clock horloge) {
		this.reservations = reservations;
		this.porte = porte;
		this.horloge = horloge;
	}

	public AccesSalle acces(CompteConnecte personne, long reservationId) {
		AccesSalle acces = AccesSalle.de(reservations.pourParticipant(reservationId, personne.id()), horloge.instant());
		return acces.estOuverte() ? porte.ouvrir(acces.reservation(), personne) : acces;
	}
}
