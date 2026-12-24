package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.Instant;

import bj.uac.ifri.uv.catalogue.CoursRepository;
import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.compte.UtilisateurRepository;

/** Réunit le créneau, l'étudiant et le cours d'une réservation, après avoir vérifié qu'ils vont ensemble (EF-17). */
@ServiceMetier
public class PreparationReservation {

	private final PlageRepository plages;
	private final CoursRepository cours;
	private final UtilisateurRepository comptes;
	private final Clock horloge;

	public PreparationReservation(PlageRepository plages, CoursRepository cours, UtilisateurRepository comptes, Clock horloge) {
		this.plages = plages;
		this.cours = cours;
		this.comptes = comptes;
		this.horloge = horloge;
	}

	/** La plage est lue avec un verrou partagé : l'enseignant ne peut pas annuler le créneau en même temps (EF-19). */
	public Reservation preparer(long etudiantId, long plageId, Instant debut, long coursId) {
		return Reservation.demander(plages.pourReserver(plageId, debut, horloge.instant()), debut,
				comptes.getReferenceById(etudiantId), cours.exiger(coursId), horloge.instant());
	}
}
