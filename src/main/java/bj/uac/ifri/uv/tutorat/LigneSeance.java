package bj.uac.ifri.uv.tutorat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import bj.uac.ifri.uv.commun.Dates;

/** Une ligne de la page de l'enseignant : une séance réservée, ou un créneau libre si reservation est vide. */
public record LigneSeance(Long plageId, Instant debut, Instant fin, Reservation reservation, Score score, int scoreSiAbsent) {

	static LigneSeance libre(Place place) {
		return new LigneSeance(place.plageId(), place.debut(), place.fin(), null, null, 0);
	}

	static LigneSeance reservee(Reservation seance, Score score, int scoreSiAbsent) {
		return new LigneSeance(seance.plage().id(), seance.debut(), seance.fin(), seance, score, scoreSiAbsent);
	}

	/** Les jours et les heures dans l'ordre. Un jour sans ligne n'apparaît pas. */
	static Map<LocalDate, List<LigneSeance>> parJour(Stream<LigneSeance> lignes) {
		return lignes.sorted(Comparator.comparing(LigneSeance::debut))
				.collect(Collectors.groupingBy(ligne -> Dates.jour(ligne.debut()), TreeMap::new, Collectors.toList()));
	}
}
