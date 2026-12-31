package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** La partie « Ressources » du formulaire d'un cours : retirer, ajouter un lien, ajouter un PDF (EF-05, RG-05). */
@ServiceMetier
public class RedactionRessources {

	private final RessourcesCoursService ressources;
	private final PdfCoursService pdf;

	public RedactionRessources(RessourcesCoursService ressources, PdfCoursService pdf) {
		this.ressources = ressources;
		this.pdf = pdf;
	}

	public void enregistrer(long coursId, long enseignantId, SaisieCours saisie) {
		if (saisie.ressourceRetiree() != null) {
			ressources.retirer(coursId, enseignantId, saisie.ressourceRetiree());
		}
		if (saisie.url() != null) {
			ressources.ajouterLien(coursId, enseignantId, saisie.titreLien(), saisie.url());
		}
		if (saisie.pdf() != null) {
			pdf.ajouter(coursId, enseignantId, saisie.titrePdf(), saisie.pdf());
		}
	}
}
