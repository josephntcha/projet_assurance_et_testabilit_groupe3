package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.compte.DroitPublier;

/** L'enseignant publie ses disponibilités (EF-16, RG-28). */
@ServiceMetier
public class PlageService {

	private final PlageRepository plages;
	private final DroitPublier droit;
	private final Clock horloge;

	public PlageService(PlageRepository plages, DroitPublier droit, Clock horloge) {
		this.plages = plages;
		this.droit = droit;
		this.horloge = horloge;
	}

	/** La ligne de l'enseignant est verrouillée : deux plages envoyées ensemble ne peuvent pas se chevaucher. */
	public void publier(long enseignantId, Horaire horaire) {
		Plage nouvelle = new Plage(droit.exiger(enseignantId), horaire);
		nouvelle.exigerCreneauAVenir(horloge.instant());
		plages.actuelles(enseignantId, horloge.instant()).forEach(nouvelle::exigerSansChevauchement);
		plages.save(nouvelle);
	}

	public List<Plage> publiees(long enseignantId) {
		droit.exiger(enseignantId);
		return plages.actuelles(enseignantId, horloge.instant());
	}
}
