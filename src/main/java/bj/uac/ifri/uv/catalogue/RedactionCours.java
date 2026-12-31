package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;

/**
 * Enregistre tout ce que contient le formulaire d'un cours, en une seule transaction : si un ajout est refusé, le cours
 * n'est ni publié, ni modifié (EF-05). La page garde la saisie.
 */
@ServiceMetier
public class RedactionCours {

	private final CoursService cours;
	private final ContenuCoursService contenu;
	private final RedactionRessources ressources;

	public RedactionCours(CoursService cours, ContenuCoursService contenu, RedactionRessources ressources) {
		this.cours = cours;
		this.contenu = contenu;
		this.ressources = ressources;
	}

	/** Les ressources passent en dernier : le fichier d'un PDF n'est écrit que si tout le reste est accepté. */
	public void enregistrer(long id, long enseignantId, SaisieCours saisie) {
		contenu.enregistrer(id, enseignantId, saisie.titre(), saisie.description());
		if (saisie.prerequisRetire() != null) {
			contenu.retirerPrerequis(id, enseignantId, saisie.prerequisRetire());
		}
		if (saisie.prerequis() != null) {
			contenu.ajouterPrerequis(id, enseignantId, saisie.prerequis());
		}
		if (saisie.publie()) {
			cours.publier(id, enseignantId);
		}
		ressources.enregistrer(id, enseignantId, saisie);
	}
}
