package bj.uac.ifri.uv.evaluation;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;

public interface QuestionRepository extends JpaRepository<Question, Long> {

	@Query("SELECT q FROM Question q WHERE q.cours.id = :coursId AND q.retireeLe IS NULL AND q.points IS NOT NULL ORDER BY q.id")
	List<Question> examen(long coursId);

	@Query("SELECT q FROM Question q WHERE q.cours.id = :coursId AND q.retireeLe IS NULL AND q.points IS NULL ORDER BY q.id")
	List<Question> orientation(long coursId);

	@Query("SELECT q FROM Question q WHERE q.cours.id IN :coursIds AND q.retireeLe IS NULL AND q.points IS NULL ORDER BY q.cours.id, q.id")
	List<Question> orientation(Collection<Long> coursIds);

	@Query("SELECT count(t) > 0 FROM Tentative t JOIN t.reponses r WHERE r.question.id = :questionId")
	boolean dejaPosee(long questionId);

	/** La question, si elle est bien dans ce cours. */
	default Question exiger(long questionId, long coursId) {
		return findById(questionId).filter(question -> question.cours().id() == coursId).orElseThrow(Introuvable.objet("Question"));
	}
}
