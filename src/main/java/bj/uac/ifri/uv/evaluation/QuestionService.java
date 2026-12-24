package bj.uac.ifri.uv.evaluation;

import java.time.Clock;
import java.util.List;

import bj.uac.ifri.uv.catalogue.CoursService;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'enseignant écrit l'examen final et les trois questions d'orientation de son cours (EF-11, EF-14). */
@ServiceMetier
public class QuestionService {

	private final QuestionRepository questions;
	private final CoursService cours;
	private final Clock horloge;

	public QuestionService(QuestionRepository questions, CoursService cours, Clock horloge) {
		this.questions = questions;
		this.cours = cours;
		this.horloge = horloge;
	}

	public List<Question> examen(long coursId) {
		return questions.examen(coursId);
	}

	public List<Question> orientation(long coursId) {
		return questions.orientation(coursId);
	}

	public void ajouter(long coursId, long enseignantId, Redaction redaction) {
		redaction.exigerPlace(questions.orientation(coursId).size());
		questions.save(new Question(cours.sien(coursId, enseignantId), redaction));
	}

	/** Une question déjà posée ne change pas : elle est retirée, et une nouvelle la remplace. Les notes restent exactes. */
	public void modifier(long coursId, long enseignantId, long questionId, Redaction redaction) {
		cours.sien(coursId, enseignantId);
		Question question = questions.exiger(questionId, coursId);
		if (questions.dejaPosee(questionId)) {
			questions.save(question.remplacer(redaction, horloge.instant()));
		} else {
			question.reecrire(redaction);
		}
	}

	public void retirer(long coursId, long enseignantId, long questionId) {
		cours.sien(coursId, enseignantId);
		questions.exiger(questionId, coursId).retirer(horloge.instant());
	}
}
