package bj.uac.ifri.uv.evaluation;

import java.util.ArrayList;
import java.util.List;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Une question telle que l'enseignant l'écrit, déjà contrôlée. Sans points, c'est une question d'orientation. */
public record Redaction(String enonce, Integer points, List<Proposition> propositions) {

	private static final int POINTS_MAXIMUM = 1000;
	private static final int REPONSES_MAXIMUM = 10;
	/** Longueurs maximales, les mêmes que dans le formulaire. */
	private static final int ENONCE = 2000;
	private static final int REPONSE = 1000;

	public Redaction {
		enonce = RegleNonRespectee.obligatoire(enonce, "l’énoncé de la question", ENONCE);
		if (points != null && (points < 1 || points > POINTS_MAXIMUM)) {
			throw new RegleNonRespectee("Le nombre de points n’est pas valable.", "Donnez entre 1 et 1000 points.");
		}
		if (propositions.size() < 2) {
			throw new RegleNonRespectee("Il faut au moins deux réponses possibles.", "Ajoutez une réponse.");
		}
		if (propositions.size() > REPONSES_MAXIMUM) {
			throw new RegleNonRespectee("Il y a trop de réponses possibles.", "Gardez 10 réponses au maximum.");
		}
		if (propositions.stream().filter(Proposition::correcte).count() != 1) {
			throw new RegleNonRespectee("Il faut une seule bonne réponse.", "Cochez la bonne réponse, et une seule.");
		}
	}

	/** EF-11 : un cours n'a pas plus de trois questions d'orientation. L'examen, lui, n'a pas de limite. */
	public void exigerPlace(int questionsOrientation) {
		RegleNonRespectee.exiger(points != null || questionsOrientation < Qcm.QUESTIONS_PAR_COURS,
				"Ce cours a déjà ses 3 questions d’orientation.", "Modifiez ou retirez l’une d’elles.");
	}

	/** Les champs laissés vides sont ignorés. « bonnes » contient les rangs cochés, à partir de 0. */
	public static Redaction de(String enonce, Integer points, List<String> reponses, List<Integer> bonnes) {
		List<Proposition> propositions = new ArrayList<>();
		for (int rang = 0; rang < reponses.size(); rang++) {
			String texte = RegleNonRespectee.limite(reponses.get(rang), REPONSE);
			if (!texte.isEmpty()) {
				propositions.add(new Proposition(propositions.size() + 1, texte, bonnes.contains(rang)));
			}
		}
		return new Redaction(enonce, points, propositions);
	}
}
