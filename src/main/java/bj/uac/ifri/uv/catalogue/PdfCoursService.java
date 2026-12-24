package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.fichier.FichierPdf;
import bj.uac.ifri.uv.fichier.StockageFichiers;

/** Ajoute un PDF à un cours : si le fichier n'est pas rangé, la ressource n'est pas enregistrée (RG-05). */
@ServiceMetier
public class PdfCoursService {

	private final RessourcesCoursService ressources;
	private final StockageFichiers stockage;

	public PdfCoursService(RessourcesCoursService ressources, StockageFichiers stockage) {
		this.ressources = ressources;
		this.stockage = stockage;
	}

	/** Sans titre saisi, le nom du fichier sert de titre. */
	public void ajouter(long coursId, long enseignantId, String titre, FichierPdf fichier) {
		Ressource ressource = ressources.ajouterPdf(coursId, enseignantId, titre.isBlank() ? fichier.titre() : titre);
		stockage.ranger(ressource.chemin(), fichier);
	}
}
