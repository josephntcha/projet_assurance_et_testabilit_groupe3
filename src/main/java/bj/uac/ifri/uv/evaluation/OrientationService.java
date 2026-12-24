package bj.uac.ifri.uv.evaluation;

import java.util.List;

import bj.uac.ifri.uv.catalogue.Cours;
import bj.uac.ifri.uv.catalogue.CoursPublieService;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** QCM d'orientation d'un domaine (EF-12, EF-13, RG-12 à RG-14). Rien n'est enregistré. */
@ServiceMetier
public class OrientationService {

	private final CoursPublieService publies;
	private final QuestionRepository questions;

	public OrientationService(CoursPublieService publies, QuestionRepository questions) {
		this.publies = publies;
		this.questions = questions;
	}

	public Qcm assembler(long domaineId) {
		List<Cours> cours = publies.duDomaine(domaineId);
		return Qcm.de(cours, questions.orientation(cours.stream().map(Cours::id).toList()));
	}
}
