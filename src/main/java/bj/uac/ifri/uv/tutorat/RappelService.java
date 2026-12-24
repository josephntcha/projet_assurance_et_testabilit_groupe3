package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.util.List;

import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import bj.uac.ifri.uv.notification.EchecEnvoi;

/** Cherche les rappels dus, 1 heure puis 30 minutes avant chaque séance (CU-19). */
@Service
public class RappelService {

	private static final List<Integer> DELAIS = List.of(60, 30);
	private final ReservationRepository reservations;
	private final EnvoiRappel envoi;
	private final Clock horloge;

	public RappelService(ReservationRepository reservations, EnvoiRappel envoi, Clock horloge) {
		this.reservations = reservations;
		this.envoi = envoi;
		this.horloge = horloge;
	}

	public void envoyerRappels() {
		for (int delai : DELAIS) {
			reservations.rappelsDus(delai, horloge.instant()).forEach(id -> envoyer(id, delai));
		}
	}

	/** Un échec n'arrête pas les autres rappels : celui-ci repartira à la minute suivante. */
	private void envoyer(long reservationId, int delai) {
		try {
			envoi.envoyer(reservationId, delai);
		} catch (EchecEnvoi panne) {
			LoggerFactory.getLogger(RappelService.class).warn("Rappel de la séance {} non parti, nouvel essai dans une minute", reservationId);
		}
	}
}
