package bj.uac.ifri.uv.compte;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import bj.uac.ifri.uv.fichier.StockageFichiers;
import jakarta.persistence.PostRemove;

/**
 * Quand un diplôme quitte la base, son fichier quitte aussi le disque (ENF-04). Le fichier n'est effacé qu'une fois la
 * transaction validée : si l'inscription échoue, la demande et ses fichiers restent.
 */
@Component
public class MenageDiplomes {

	private static final Logger JOURNAL = LoggerFactory.getLogger(MenageDiplomes.class);

	private final StockageFichiers stockage;
	private final ApplicationEventPublisher annonces;

	public MenageDiplomes(StockageFichiers stockage, ApplicationEventPublisher annonces) {
		this.stockage = stockage;
		this.annonces = annonces;
	}

	/** Le fichier d'un diplôme retiré de la base. */
	record Retrait(String chemin) {
	}

	@PostRemove
	void retire(Document document) {
		annonces.publishEvent(new Retrait(document.chemin()));
	}

	/** Un fichier impossible à effacer ne fait pas échouer l'inscription, déjà enregistrée : il est noté dans le journal. */
	@TransactionalEventListener
	void effacer(Retrait retrait) {
		try {
			stockage.supprimer(retrait.chemin());
		} catch (RuntimeException echec) {
			JOURNAL.warn("Fichier {} à effacer à la main : {}", retrait.chemin(), echec.getMessage());
		}
	}
}
