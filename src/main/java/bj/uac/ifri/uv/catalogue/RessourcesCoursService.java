package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'enseignant gère les ressources de son cours (EF-05, RG-05). */
@ServiceMetier
public class RessourcesCoursService {

	private final CoursService cours;
	private final CoursRepository catalogue;

	public RessourcesCoursService(CoursService cours, CoursRepository catalogue) {
		this.cours = cours;
		this.catalogue = catalogue;
	}

	/** Rend la ressource avec son numéro, qui sert à ranger le fichier. */
	public Ressource ajouterPdf(long coursId, long enseignantId, String titre) {
		Ressource ressource = cours.sien(coursId, enseignantId).ajouterPdf(titre);
		catalogue.flush();
		return ressource;
	}

	public void ajouterLien(long coursId, long enseignantId, String titre, String url) {
		cours.sien(coursId, enseignantId).ajouterLien(titre, url);
	}

	public void retirer(long coursId, long enseignantId, long ressourceId) {
		cours.sien(coursId, enseignantId).retirerRessource(ressourceId);
	}
}
