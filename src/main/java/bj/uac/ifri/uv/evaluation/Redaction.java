package bj.uac.ifri.uv.evaluation;

import java.util.ArrayList;
import java.util.List;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Une question telle que l'enseignant l'écrit, déjà contrôlée. Sans points, c'est une question d'orientation. */
public record Redaction(String enonce, Integer points, List<Proposition> propositions) {

	private static final int POINTS_MAXIMUM = 1000;

	public Redaction {
		if (enonce.isBlank()) {
			throw new RegleNonRespectee("Il manque l’énoncé de la question.", "Écrivez la question, puis enregistrez.");
		}
		if (points != null && (points < 1 || points > POINTS_MAXIMUM)) {
			throw new RegleNonRespectee("Le nombre de points n’est pas valable.", "Donnez entre 1 et 1000 points.");
		}
		if (propositions.size() < 2) {
			throw new RegleNonRespectee("Il faut au moins deux réponses possibles.", "Ajoutez une réponse.");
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
			if (!reponses.get(rang).isBlank()) {
				propositions.add(new Proposition(propositions.size() + 1, reponses.get(rang).strip(), bonnes.contains(rang)));
			}
		}
		return new Redaction(enonce.strip(), points, propositions);
	}
}
