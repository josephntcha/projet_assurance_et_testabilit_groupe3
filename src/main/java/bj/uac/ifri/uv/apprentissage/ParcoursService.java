package bj.uac.ifri.uv.apprentissage;

import java.time.Clock;
import java.util.Collection;
import java.util.List;

import bj.uac.ifri.uv.catalogue.CoursPublieService;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** Le parcours spécialisé, composé par l'étudiant (EF-09, RG-08, RG-31, RG-32). */
@ServiceMetier
public class ParcoursService {

	private final ParcoursRepository parcours;
	private final CoursPublieService publies;
	private final Clock horloge;

	public ParcoursService(ParcoursRepository parcours, CoursPublieService publies, Clock horloge) {
		this.parcours = parcours;
		this.publies = publies;
		this.horloge = horloge;
	}

	/** Un prérequis manquant n'empêche jamais l'ajout. Un cours déjà présent n'est pas ajouté deux fois. */
	public void ajouter(long etudiantId, long coursId) {
		publies.publie(coursId); // refuse un cours qui n'est pas publié
		parcours.ajouter(etudiantId, coursId, horloge.instant());
	}

	public void ajouterTous(long etudiantId, Collection<Long> coursIds) {
		coursIds.forEach(coursId -> ajouter(etudiantId, coursId));
	}

	/** Les notes et les séances restent : elles ne dépendent pas du parcours (RG-32, RG-38). */
	public void retirer(long etudiantId, long coursId) {
		parcours.retirer(etudiantId, coursId);
	}

	public List<Etape> contenu(long etudiantId) {
		return parcours.contenu(etudiantId).stream().map(InscriptionRepository.LigneEtape::etape).toList();
	}

	public List<String> prerequisManquants(long etudiantId, long coursId) {
		return parcours.prerequisManquants(etudiantId, coursId);
	}
}
