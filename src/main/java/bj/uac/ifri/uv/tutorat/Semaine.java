package bj.uac.ifri.uv.tutorat;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

import bj.uac.ifri.uv.commun.Dates;

/** Une semaine de créneaux, du lundi au vendredi. Le samedi et le dimanche n'apparaissent que s'ils ont un créneau. */
public record Semaine(LocalDate lundi, List<Jour> jours, boolean aPrecedente) {

	private static final int JOURS = 7;
	private static final int JOURS_OUVRES = 5;

	public record Jour(LocalDate date, List<Place> places) {
	}

	static Semaine de(LocalDate lundi, List<Place> places, boolean aPrecedente) {
		return new Semaine(lundi, lundi.datesUntil(lundi.plusDays(JOURS)).map(date -> new Jour(date, places.stream()
				.filter(place -> Dates.jour(place.debut()).equals(date)).toList()))
				.filter(jour -> !jour.places().isEmpty() || jour.date().getDayOfWeek().getValue() <= JOURS_OUVRES).toList(), aPrecedente);
	}

	static LocalDate lundi(LocalDate date) {
		return date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
	}

	static LocalDate dimanche(LocalDate lundi) {
		return lundi.plusDays(JOURS - 1L);
	}

	public LocalDate precedente() {
		return lundi.minusDays(JOURS);
	}

	public LocalDate suivante() {
		return lundi.plusDays(JOURS);
	}

	/** Le dernier jour affiché : le vendredi, ou le samedi ou le dimanche s'ils ont un créneau. */
	public LocalDate dernierJour() {
		return jours.getLast().date();
	}
}
