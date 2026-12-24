package bj.uac.ifri.uv.evaluation;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import bj.uac.ifri.uv.catalogue.Cours;

/** Le QCM d'orientation d'un domaine : ses cours publiés, et leurs questions (EF-12). Rien n'est enregistré. */
public record Qcm(List<Cours> cours, List<Question> questions) {

	public static final int QUESTIONS_PAR_COURS = 3;

	/** Ne garde que les questions des cours qui ont bien leurs trois questions. */
	static Qcm de(List<Cours> cours, List<Question> toutes) {
		Map<Long, Long> nombres = toutes.stream().collect(Collectors.groupingBy(question -> question.cours().id(), Collectors.counting()));
		return new Qcm(cours, toutes.stream().filter(question -> nombres.get(question.cours().id()) == QUESTIONS_PAR_COURS).toList());
	}

	/** Un résultat par cours du domaine, avec le nombre de bonnes réponses. Vide pour un cours sans question. */
	public List<ResultatOrientation> corriger(Map<Long, Integer> choix) {
		return cours.stream().map(evalue -> ResultatOrientation.de(evalue, questions, choix)).toList();
	}
}
