package bj.uac.ifri.uv.evaluation;

import java.time.Clock;
import java.util.Map;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Corrige une tentative et donne sa note (EF-15, RG-17, RG-36). */
@ServiceMetier
public class TentativeService {

	private final TentativeRepository tentatives;
	private final Clock horloge;

	public TentativeService(TentativeRepository tentatives, Clock horloge) {
		this.tentatives = tentatives;
		this.horloge = horloge;
	}

	/** La correction se fait ici, jamais dans la page. */
	public void corriger(long tentativeId, long etudiantId, Map<Long, Integer> choix) {
		tentatives.verrouillerEtudiant(etudiantId);
		Tentative tentative = sienne(tentativeId, etudiantId);
		tentative.rendre(choix, tentatives.derniere(etudiantId, tentative.coursId()), horloge.instant());
	}

	public boolean estEnCours(Tentative tentative, long etudiantId) {
		return tentative.estEnCours(tentatives.derniere(etudiantId, tentative.coursId()));
	}

	public Tentative sienne(long tentativeId, long etudiantId) {
		return tentatives.exiger(tentativeId).pour(etudiantId);
	}

	public Note note(Tentative tentative, long etudiantId) {
		return tentatives.notes(etudiantId, tentative.coursId()).stream()
				.filter(note -> note.tentativeId() == tentative.id()).findFirst().orElseThrow();
	}
}
