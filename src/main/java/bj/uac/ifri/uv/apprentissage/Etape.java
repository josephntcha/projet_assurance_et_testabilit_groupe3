package bj.uac.ifri.uv.apprentissage;

/** Un cours vu par un étudiant : sa meilleure note s'il est validé, rien sinon. */
public record Etape(long coursId, String titre, Integer note) {

	public boolean estValide() {
		return note != null;
	}
}
