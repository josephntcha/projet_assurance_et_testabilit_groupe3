package bj.uac.ifri.uv.evaluation;

import java.time.Clock;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Ouvre l'examen final à l'étudiant et commence une tentative (EF-15, RG-15, RG-16, RG-33, RG-36). */
@ServiceMetier
public class ExamenService {

	private final EpreuveService epreuves;
	private final TentativeRepository tentatives;
	private final Clock horloge;

	public ExamenService(EpreuveService epreuves, TentativeRepository tentatives, Clock horloge) {
		this.epreuves = epreuves;
		this.tentatives = tentatives;
		this.horloge = horloge;
	}

	public EtatExamen etat(long etudiantId, long coursId) {
		return tentatives.etat(etudiantId, coursId, horloge.instant());
	}

	/** La tentative compte dès maintenant. Elle abandonne la précédente si elle n'a pas été rendue. */
	public long commencer(long etudiantId, long coursId) {
		tentatives.verrouillerEtudiant(etudiantId);
		Tentative nouvelle = new Tentative(etudiantId, horloge.instant(), epreuves.questions(etudiantId, coursId));
		tentatives.etat(etudiantId, coursId, horloge.instant()).exigerOuvert();
		return tentatives.save(nouvelle).id();
	}
}
