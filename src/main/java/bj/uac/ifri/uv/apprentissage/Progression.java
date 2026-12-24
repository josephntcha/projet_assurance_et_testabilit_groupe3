package bj.uac.ifri.uv.apprentissage;

import java.util.List;

/** L'avancement dans un cursus (EF-10). Seul l'examen final réussi compte (RG-11, RG-14). */
public record Progression(List<Etape> etapes) {

	public long valides() {
		return etapes.stream().filter(Etape::estValide).count();
	}

	/** Exemple : « 4 cours validés sur 5 ». */
	public String texte() {
		return valides() + (valides() > 1 ? " cours validés sur " : " cours validé sur ") + etapes.size();
	}

	public boolean estTermine() {
		return !etapes.isEmpty() && valides() == etapes.size();
	}

	public long pourcentage() {
		return etapes.isEmpty() ? 0 : 100 * valides() / etapes.size();
	}

	/** Le premier cours pas encore validé, ou null si le cursus est terminé. */
	public Etape prochaine() {
		return etapes.stream().filter(etape -> !etape.estValide()).findFirst().orElse(null);
	}
}
