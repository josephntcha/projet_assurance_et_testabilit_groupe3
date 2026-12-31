package bj.uac.ifri.uv.fichier;

import org.springframework.core.io.Resource;

/** Port vers le stockage des PDF. Le chemin se déduit du numéro : ressources/12.pdf, diplomes/7.pdf. */
public interface StockageFichiers {

	void ranger(String chemin, FichierPdf fichier);

	Resource lire(String chemin);

	/** Sans effet si le fichier n'existe pas. */
	void supprimer(String chemin);
}
