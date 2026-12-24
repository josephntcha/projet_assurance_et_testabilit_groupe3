package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Ajoute à chaque séance le score de son étudiant, avant et après une absence (EF-20). */
@ServiceMetier
public class LignesSeances {

	private final DisciplineService discipline;
	private final Clock horloge;

	public LignesSeances(DisciplineService discipline, Clock horloge) {
		this.discipline = discipline;
		this.horloge = horloge;
	}

	/** Sans les créneaux que l'enseignant a annulés lui-même. */
	public List<LigneSeance> de(List<Reservation> seances) {
		Instant maintenant = horloge.instant();
		Map<Long, Score> scores = new HashMap<>(); // un étudiant peut avoir plusieurs séances
		return seances.stream().filter(seance -> seance.etat(maintenant) != Reservation.Etat.ANNULEE_PAR_ENSEIGNANT)
				.map(seance -> LigneSeance.reservee(seance, scores.computeIfAbsent(seance.etudiantId(), discipline::score),
						discipline.scoreApres(seance.etudiantId(), Reservation.COUT_ABSENCE))).toList();
	}
}
