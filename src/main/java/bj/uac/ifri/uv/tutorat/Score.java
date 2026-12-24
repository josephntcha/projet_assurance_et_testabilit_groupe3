package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Le score d'un étudiant à un instant. retourLe est vide quand le score est déjà à 50. */
public record Score(int points, Instant retourLe, boolean peutReserver) {

	/** RG-24 : refuse de réserver sous 12 points, et dit quand le score revient à 50. */
	public void exigerSuffisant() {
		if (!peutReserver) {
			throw new RegleNonRespectee("Votre score est de " + points + (points > 1 ? " points" : " point")
					+ ". Il faut au moins 12 points pour réserver.", "Il revient à 50 le " + Dates.date(retourLe) + ".");
		}
	}

	public int pourcentage() {
		return points * 100 / ScoreService.DEPART;
	}
}
