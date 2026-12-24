package bj.uac.ifri.uv.catalogue;

import java.util.List;

import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** Lecture des cours publiés, dans un cursus ou non (EF-07, RG-04, RG-29, RG-39). */
@ServiceMetier
public class CoursPublieService {

	private final CoursRepository cours;

	public CoursPublieService(CoursRepository cours) {
		this.cours = cours;
	}

	/** Un brouillon n'existe pas pour le public. Son enseignant le voit déjà. */
	public Cours visiblePar(long id, Long personneId) {
		return cours.findById(id).filter(trouve -> trouve.estPublie() || personneId != null && trouve.appartientA(personneId))
				.orElseThrow(Introuvable.objet("Cours"));
	}

	public Cours publie(long id) {
		return visiblePar(id, null);
	}

	public List<Cours> sansCursus() {
		return cours.sansCursus();
	}

	public List<Cours> tous() {
		return cours.publies();
	}

	public List<Cours> duDomaine(long domaineId) {
		return cours.duDomaine(domaineId);
	}

	public List<Cours> rechercher(String texte) {
		return texte.isBlank() ? List.of() : cours.rechercher(texte.strip());
	}
}
