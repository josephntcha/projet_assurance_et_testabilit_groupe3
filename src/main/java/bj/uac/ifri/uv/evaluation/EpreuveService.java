package bj.uac.ifri.uv.evaluation;

import java.util.List;

import bj.uac.ifri.uv.catalogue.Inscriptions;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** Les questions posées aujourd'hui, pour un étudiant inscrit au cours (EF-15). */
@ServiceMetier
public class EpreuveService {

	private final QuestionRepository questions;
	private final Inscriptions inscriptions;

	public EpreuveService(QuestionRepository questions, Inscriptions inscriptions) {
		this.questions = questions;
		this.inscriptions = inscriptions;
	}

	public List<Question> questions(long etudiantId, long coursId) {
		inscriptions.exiger(etudiantId, coursId, "passer son examen");
		return questions.examen(coursId);
	}
}
