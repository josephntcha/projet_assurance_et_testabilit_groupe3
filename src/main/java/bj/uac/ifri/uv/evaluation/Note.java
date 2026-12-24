package bj.uac.ifri.uv.evaluation;

import java.time.Instant;

/** La note d'une tentative, lue dans la vue note_tentative. */
public record Note(long tentativeId, Instant commenceeLe, Instant rendueLe, int points, int total) {

	/** RG-15 : 49 % échoue, 50 % réussit. Le calcul reste en nombres entiers, donc sans arrondi. */
	public boolean estReussie() {
		return total > 0 && 2 * points >= total;
	}

	/** Arrondi vers le bas : 49,9 % ne s'affiche jamais « 50 % ». */
	public int pourcentage() {
		return total == 0 ? 0 : 100 * points / total;
	}

	/** Sa remise, ou son début si elle a été abandonnée. */
	Instant fin() {
		return rendueLe == null ? commenceeLe : rendueLe;
	}
}
