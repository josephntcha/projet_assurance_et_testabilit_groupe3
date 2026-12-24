package bj.uac.ifri.uv.compte;

import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.fichier.FichierPdf;
import bj.uac.ifri.uv.fichier.StockageFichiers;

/** Dépose une demande et range ses diplômes : si un fichier n'est pas rangé, rien n'est enregistré (EF-02). */
@ServiceMetier
public class DepotDiplomes {

	private final DemandeService demandes;
	private final StockageFichiers stockage;

	public DepotDiplomes(DemandeService demandes, StockageFichiers stockage) {
		this.demandes = demandes;
		this.stockage = stockage;
	}

	public void deposer(long enseignantId, List<FichierPdf> diplomes) {
		List<String> chemins = demandes.ouvrir(enseignantId, diplomes.stream().map(FichierPdf::titre).toList()).chemins();
		for (int i = 0; i < chemins.size(); i++) {
			stockage.ranger(chemins.get(i), diplomes.get(i));
		}
	}
}
