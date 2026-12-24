package bj.uac.ifri.uv.tutorat;

import java.time.Clock;

import bj.uac.ifri.uv.catalogue.Inscriptions;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** Ce qu'un étudiant doit respecter pour réserver (EF-17, RG-19, RG-24). La base garantit en plus RG-18. */
@ServiceMetier
public class DroitReserver {

	private static final String ACTION = "réserver une séance";
	private final Inscriptions inscriptions;
	private final ReservationRepository reservations;
	private final DisciplineService discipline;
	private final Clock horloge;

	public DroitReserver(Inscriptions inscriptions, ReservationRepository reservations, DisciplineService discipline, Clock horloge) {
		this.inscriptions = inscriptions;
		this.reservations = reservations;
		this.discipline = discipline;
		this.horloge = horloge;
	}

	/** Verrouille d'abord l'étudiant : ses réservations passent l'une après l'autre (RG-19). */
	public void verifier(long etudiantId, long coursId) {
		reservations.verrouillerEtudiant(etudiantId);
		inscriptions.exiger(etudiantId, coursId, ACTION);
		reservations.exigerSansSeanceAVenir(etudiantId, coursId, horloge.instant());
		discipline.score(etudiantId).exigerSuffisant();
	}

	public void exigerInscription(long etudiantId, long coursId) {
		inscriptions.exiger(etudiantId, coursId, ACTION);
	}
}
