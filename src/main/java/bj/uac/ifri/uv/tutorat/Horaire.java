package bj.uac.ifri.uv.tutorat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Les dates et les heures d'une plage, déjà contrôlées (EF-16). Deux dates égales : plage ponctuelle. */
public record Horaire(LocalDate dateDebut, LocalDate dateFin, LocalTime heureDebut, LocalTime heureFin, int dureeMinutes) {

	private static final int HEURE = 60;
	private static final int DEMI_HEURE = 30;

	public Horaire {
		if (dureeMinutes != DEMI_HEURE && dureeMinutes != HEURE) {
			throw new RegleNonRespectee("Cette durée n’est pas proposée.", "Choisissez 30 minutes ou 1 heure.");
		}
		if (!heureFin.isAfter(heureDebut)) {
			throw new RegleNonRespectee("L’heure de fin doit être après l’heure de début.", "Changez l’une des deux heures.");
		}
		if (heures(heureDebut, heureFin, dureeMinutes).isEmpty()) {
			throw new RegleNonRespectee("La plage est trop courte pour un créneau.", "Allongez-la, ou choisissez 30 minutes.");
		}
		if (dateFin.isBefore(dateDebut)) {
			throw new RegleNonRespectee("La date de fin arrive avant le premier créneau.", "Choisissez une date plus lointaine.");
		}
		if (dateFin.isAfter(dateDebut.plusYears(1))) {
			throw new RegleNonRespectee("La date de fin est trop lointaine.", "Une plage dure un an au maximum.");
		}
	}

	/** Chaque semaine, à partir du prochain jour choisi (aujourd'hui compris). */
	public static Horaire hebdomadaire(DayOfWeek jour, LocalDate aujourdhui, LocalDate jusque, LocalTime de, LocalTime a, int duree) {
		return new Horaire(aujourdhui.with(TemporalAdjusters.nextOrSame(jour)), jusque, de, a, duree);
	}

	public static Horaire ponctuel(LocalDate date, LocalDate aujourdhui, LocalTime de, LocalTime a, int duree) {
		if (date.isBefore(aujourdhui)) {
			throw new RegleNonRespectee("Cette date est passée.", "Choisissez aujourd’hui ou un jour à venir.");
		}
		if (date.isAfter(aujourdhui.plusYears(1))) {
			throw new RegleNonRespectee("Cette date est trop lointaine.", "Choisissez un jour dans l’année qui vient.");
		}
		return new Horaire(date, date, de, a, duree);
	}

	/** Compte en minutes depuis minuit : une plage du soir ne déborde jamais sur le lendemain. */
	static List<LocalTime> heures(LocalTime de, LocalTime a, int duree) {
		List<LocalTime> heures = new ArrayList<>();
		int fin = minutes(a);
		for (int debut = minutes(de); debut + duree <= fin; debut += duree) {
			heures.add(LocalTime.of(debut / HEURE, debut % HEURE));
		}
		return heures;
	}

	private static int minutes(LocalTime heure) {
		return heure.getHour() * HEURE + heure.getMinute();
	}
}
