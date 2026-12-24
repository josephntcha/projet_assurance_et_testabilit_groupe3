package bj.uac.ifri.uv.apprentissage;

import java.time.Clock;
import java.util.List;

import bj.uac.ifri.uv.catalogue.Cursus;
import bj.uac.ifri.uv.catalogue.Inscriptions;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** Suivre un cursus et lire sa progression (EF-08, EF-10, RG-07, RG-09 à RG-11). */
@ServiceMetier
public class ProgressionService implements Inscriptions {

	private final InscriptionRepository inscriptions;
	private final Clock horloge;

	public ProgressionService(InscriptionRepository inscriptions, Clock horloge) {
		this.inscriptions = inscriptions;
		this.horloge = horloge;
	}

	/** Sans effet si l'étudiant suit déjà ce cursus. */
	public void suivre(long etudiantId, long cursusId) {
		inscriptions.inscrire(etudiantId, cursusId, horloge.instant());
	}

	public List<Cursus> cursusSuivis(long etudiantId) {
		return inscriptions.cursusSuivis(etudiantId);
	}

	/** Un cours commun à deux cursus compte dans les deux : la note dépend du cours, pas du cursus (RG-10). */
	public Progression progression(long etudiantId, long cursusId) {
		return new Progression(inscriptions.etapesCursus(etudiantId, cursusId).stream().map(InscriptionRepository.LigneEtape::etape).toList());
	}

	@Override
	public boolean estInscrit(long etudiantId, long coursId) {
		return inscriptions.estInscrit(etudiantId, coursId);
	}
}
