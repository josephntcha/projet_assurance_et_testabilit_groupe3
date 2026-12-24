package bj.uac.ifri.uv.commun;

import java.util.function.Supplier;

/** L'objet demandé n'existe pas, ou n'est pas visible. Réponse 404. */
public class Introuvable extends RuntimeException {

	public Introuvable(String quoi) {
		super(quoi + " introuvable");
	}

	public static Supplier<Introuvable> objet(String quoi) {
		return () -> new Introuvable(quoi);
	}
}
