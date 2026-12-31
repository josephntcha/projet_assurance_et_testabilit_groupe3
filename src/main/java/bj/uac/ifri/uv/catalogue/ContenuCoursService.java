package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'enseignant écrit son cours : titre, description et prérequis (EF-05, RG-06). */
@ServiceMetier
public class ContenuCoursService {

	private final CoursService cours;
	private final CoursRepository catalogue;

	public ContenuCoursService(CoursService cours, CoursRepository catalogue) {
		this.cours = cours;
		this.catalogue = catalogue;
	}

	/** Première étape du formulaire : deux enseignants qui enregistrent au même instant passent l'un après l'autre. */
	public void enregistrer(long coursId, long enseignantId, String titre, String description) {
		catalogue.attendreSonTour();
		Cours choisi = cours.sien(coursId, enseignantId);
		if (choisi.estPublie()) {
			catalogue.exigerTitreLibre(titre.strip(), coursId);
		}
		choisi.decrire(titre, description);
	}

	/** RG-06 : lien vers un cours de la plateforme s'il existe, simple titre sinon. */
	public void ajouterPrerequis(long coursId, long enseignantId, String titre) {
		Cours choisi = cours.sien(coursId, enseignantId);
		catalogue.publieParTitre(titre.strip()).ifPresentOrElse(choisi::exiger, () -> choisi.exigerExterne(titre));
	}

	public void retirerPrerequis(long coursId, long enseignantId, String titre) {
		cours.sien(coursId, enseignantId).retirerPrerequis(titre);
	}
}
