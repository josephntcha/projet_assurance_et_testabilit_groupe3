package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Lit les pénalités d'un étudiant et demande son score au calcul pur. */
@ServiceMetier
public class DisciplineService {

	private final ReservationRepository reservations;
	private final ScoreService calcul;
	private final Clock horloge;

	public DisciplineService(ReservationRepository reservations, ScoreService calcul, Clock horloge) {
		this.reservations = reservations;
		this.calcul = calcul;
		this.horloge = horloge;
	}

	public Score score(long etudiantId) {
		return calcul.bilan(reservations.penalites(etudiantId), horloge.instant());
	}

	/** Le score qu'aurait l'étudiant s'il perdait ces points maintenant. Sert à annoncer le coût avant le clic. */
	public int scoreApres(long etudiantId, int pointsPerdus) {
		List<Penalite> penalites = new ArrayList<>(reservations.penalites(etudiantId));
		if (pointsPerdus > 0) {
			penalites.add(new Penalite(horloge.instant(), pointsPerdus));
		}
		return calcul.bilan(penalites, horloge.instant()).points();
	}
}
