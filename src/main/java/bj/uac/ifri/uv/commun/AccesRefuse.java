package bj.uac.ifri.uv.commun;

/** La personne n'a pas le droit sur cet objet (ENF-02). Réponse 403. */
public class AccesRefuse extends RuntimeException {

	private final String aide;

	public AccesRefuse(String cause, String aide) {
		super(cause);
		this.aide = aide;
	}

	public String aide() {
		return aide;
	}
}
