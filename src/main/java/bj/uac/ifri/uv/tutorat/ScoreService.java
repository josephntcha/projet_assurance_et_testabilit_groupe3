package bj.uac.ifri.uv.tutorat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;

/**
 * Calcule le score de discipline (RG-22 à RG-25, RG-34). Ne lit pas la base : il reçoit des pénalités triées par date
 * et un instant, puis rend un nombre. On le teste donc sans base ni attente. Coût en O(n), pour n pénalités.
 */
@Service
public class ScoreService {

	public static final int DEPART = 50;
	public static final int MINIMUM_POUR_RESERVER = 12;
	private static final Duration PERIODE = Duration.ofDays(45);

	/** Le score à cet instant, avec la date du retour à 50 s'il est plus bas. */
	public Score bilan(List<Penalite> penalites, Instant maintenant) {
		int points = score(penalites, maintenant);
		return new Score(points, points == DEPART ? null : finPeriode(penalites), peutReserver(points));
	}

	/** Une période commence à la première pénalité et dure 45 jours. Ensuite, le score repart de 50. */
	public int score(List<Penalite> penalites, Instant maintenant) {
		int score = DEPART;
		Instant fin = null;
		for (Penalite penalite : penalites) {
			if (fin == null || !penalite.le().isBefore(fin)) {
				score = DEPART;
				fin = penalite.le().plus(PERIODE);
			}
			score = Math.max(0, score - penalite.points());
		}
		return fin == null || !maintenant.isBefore(fin) ? DEPART : score;
	}

	/** La date du retour à 50, ou null sans pénalité. */
	public Instant finPeriode(List<Penalite> penalites) {
		Instant fin = null;
		for (Penalite penalite : penalites) {
			if (fin == null || !penalite.le().isBefore(fin)) {
				fin = penalite.le().plus(PERIODE);
			}
		}
		return fin;
	}

	public boolean peutReserver(int score) {
		return score >= MINIMUM_POUR_RESERVER;
	}
}
