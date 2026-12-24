package bj.uac.ifri.uv.evaluation;

import java.util.HashMap;
import java.util.Map;

/** Lit les réponses d'un QCM envoyées par la page : le champ « q12 » porte le numéro choisi à la question 12. */
public final class ReponsesFormulaire {

	private ReponsesFormulaire() {
	}

	public static Map<Long, Integer> lire(Map<String, String> champs) {
		Map<Long, Integer> choix = new HashMap<>();
		champs.forEach((nom, valeur) -> {
			if (nom.matches("q\\d{1,18}") && valeur.matches("\\d{1,4}")) {
				choix.put(Long.valueOf(nom.substring(1)), Integer.valueOf(valeur));
			}
		});
		return choix;
	}
}
