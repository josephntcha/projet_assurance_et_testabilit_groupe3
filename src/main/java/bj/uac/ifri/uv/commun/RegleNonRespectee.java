package bj.uac.ifri.uv.commun;

/** Une règle de gestion refuse l'action. Le message dit la cause, l'aide dit quoi faire (ENF-08). */
public class RegleNonRespectee extends RuntimeException {

	private final String aide;

	public RegleNonRespectee(String cause, String aide) {
		super(cause);
		this.aide = aide;
	}

	/** Rend le texte sans espaces autour, ou refuse s'il est vide. */
	public static String obligatoire(String texte, String quoi) {
		exiger(texte != null && !texte.isBlank(), "Il manque " + quoi + ".", "Complétez le champ, puis enregistrez.");
		return texte.strip();
	}

	public static void exiger(boolean condition, String cause, String aide) {
		if (!condition) {
			throw new RegleNonRespectee(cause, aide);
		}
	}

	public String cause() {
		return getMessage();
	}

	public String aide() {
		return aide;
	}
}
