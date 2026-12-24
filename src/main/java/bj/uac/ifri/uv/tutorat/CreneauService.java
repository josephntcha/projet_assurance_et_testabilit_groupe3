package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.Instant;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'enseignant annule un créneau, même réservé (EF-19, RG-21). */
@ServiceMetier
public class CreneauService {

	private final PlageRepository plages;
	private final AvisSeance avis;
	private final Clock horloge;

	public CreneauService(PlageRepository plages, AvisSeance avis, Clock horloge) {
		this.plages = plages;
		this.avis = avis;
		this.horloge = horloge;
	}

	/** Le verrou sur la plage attend la fin des réservations en cours : l'étudiant est toujours prévenu. */
	public void annuler(long plageId, Instant debut, long enseignantId) {
		plages.exigerPourAnnuler(plageId).pour(enseignantId).exigerAVenir(debut, horloge.instant());
		if (plages.annulerCreneau(plageId, debut, horloge.instant()) > 0) {
			avis.creneauAnnule(plageId, debut);
		}
	}
}
