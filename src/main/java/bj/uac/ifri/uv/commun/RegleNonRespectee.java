package bj.uac.ifri.uv.commun;

/** Une règle de gestion refuse l'action. Le message dit la cause, l'aide dit quoi faire (ENF-08). */
public class RegleNonRespectee extends RuntimeException {

	/** Longueurs maximales, les mêmes que dans les formulaires. */
	public static final int TITRE = 200;
	public static final int TEXTE = 5000;
	private final String aide;

	public RegleNonRespectee(String cause, String aide) {
		super(cause);
		this.aide = aide;
	}

	/** Rend le texte sans espaces autour, ou refuse s'il est vide. Un titre ou un nom tient en 200 caractères. */
	public static String obligatoire(String texte, String quoi) {
		return obligatoire(texte, quoi, TITRE);
	}

	public static String obligatoire(String texte, String quoi, int maximum) {
		String propre = limite(texte == null ? "" : texte, maximum);
		exiger(!propre.isEmpty(), "Il manque " + quoi + ".", "Complétez le champ, puis enregistrez.");
		return propre;
	}

	/** Les pages limitent déjà la saisie, un retour à la ligne comptant pour un caractère : ceci arrête les requêtes écrites à la main. */
	public static String limite(String texte, int maximum) {
		String propre = texte.replace("\0", "").strip(); // PostgreSQL refuse ce caractère invisible
		exiger(propre.replace("\r\n", "\n").length() <= maximum, "Ce texte est trop long.", "Écrivez " + maximum + " caractères au maximum.");
		return propre;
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
