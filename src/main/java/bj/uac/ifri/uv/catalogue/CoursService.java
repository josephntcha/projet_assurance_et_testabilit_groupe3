package bj.uac.ifri.uv.catalogue;

import java.time.Clock;
import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.compte.DroitPublier;

/** L'enseignant crée et publie ses cours (EF-05, RG-01, RG-04). */
@ServiceMetier
public class CoursService {

	private final CoursRepository cours;
	private final DroitPublier droit;
	private final Clock horloge;

	public CoursService(CoursRepository cours, DroitPublier droit, Clock horloge) {
		this.cours = cours;
		this.droit = droit;
		this.horloge = horloge;
	}

	public List<Cours> enseignesPar(long enseignantId) {
		droit.exiger(enseignantId);
		return cours.enseignesPar(enseignantId);
	}

	/** Le cours, si la personne en est l'enseignant et qu'elle a le droit de publier (ENF-02). */
	public Cours sien(long coursId, long enseignantId) {
		Cours choisi = cours.exiger(coursId).pour(enseignantId);
		droit.exiger(enseignantId);
		return choisi;
	}

	public Cours creer(long enseignantId, String titre) {
		return cours.save(new Cours(droit.exiger(enseignantId), titre, ""));
	}

	public void publier(long coursId, long enseignantId) {
		Cours choisi = sien(coursId, enseignantId);
		cours.exigerTitreLibre(choisi.titre(), coursId);
		choisi.publier(horloge.instant());
	}
}
