package bj.uac.ifri.uv.catalogue;

import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'administrateur choisit les cours d'un cursus et leur ordre (EF-06). */
@ServiceMetier
public class CompositionCursus {

	private final CursusRepository cursus;
	private final CoursRepository cours;

	public CompositionCursus(CursusRepository cursus, CoursRepository cours) {
		this.cursus = cursus;
		this.cours = cours;
	}

	/** RG-03 : le même cours peut être rangé dans plusieurs cursus. */
	public void ranger(long id, long coursId) {
		cursus.exiger(id).ranger(cours.exiger(coursId));
	}

	public void retirer(long id, long coursId) {
		cursus.exiger(id).retirer(coursId);
	}

	public void ordonner(long id, List<Long> ordre) {
		cursus.exiger(id).ordonner(ordre);
	}
}
