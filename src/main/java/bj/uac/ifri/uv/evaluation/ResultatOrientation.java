package bj.uac.ifri.uv.evaluation;

import java.util.List;
import java.util.Map;

import bj.uac.ifri.uv.catalogue.Cours;

/** Le résultat d'un cours. Un cours jugé acquis n'est pas validé pour autant (RG-14). */
public record ResultatOrientation(long coursId, String titre, Integer bonnesReponses) {

	private static final int BONNES_POUR_ACQUIS = 2;

	static ResultatOrientation de(Cours cours, List<Question> posees, Map<Long, Integer> choix) {
		List<Question> siennes = posees.stream().filter(question -> question.cours().id().equals(cours.id())).toList();
		long bonnes = siennes.stream().filter(question -> question.estJuste(choix.get(question.id()))).count();
		return new ResultatOrientation(cours.id(), cours.titre(), siennes.isEmpty() ? null : Integer.valueOf((int) bonnes));
	}

	/** RG-12 : acquis à partir de 2 bonnes réponses sur 3. RG-13 : jamais acquis sans question. */
	public boolean estAcquis() {
		return bonnesReponses != null && bonnesReponses >= BONNES_POUR_ACQUIS;
	}

	public String explication() {
		if (bonnesReponses == null) {
			return "Ce cours n’a pas de question d’orientation";
		}
		return bonnesReponses + (bonnesReponses > 1 ? " bonnes réponses" : " bonne réponse") + " sur 3";
	}
}
