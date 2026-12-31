package bj.uac.ifri.uv.tutorat;

import java.time.LocalDate;

/** Les deux semaines de créneaux libres montrées à l'enseignant (EF-20). Jamais dans le passé. */
public record Quinzaine(LocalDate depuis, LocalDate aujourdhui) {

	private static final int JOURS = 14;

	/**
	 * Une plage hebdomadaire commence dans la semaine et dure un an au maximum, une plage ponctuelle a lieu dans l'année : les
	 * deux semaines qui commencent dans un an montrent donc les derniers créneaux.
	 */
	public static Quinzaine de(LocalDate demandee, LocalDate aujourdhui) {
		LocalDate limite = limite(aujourdhui);
		if (demandee == null || demandee.isBefore(aujourdhui)) {
			return new Quinzaine(aujourdhui, aujourdhui);
		}
		return new Quinzaine(demandee.isAfter(limite) ? limite : demandee, aujourdhui);
	}

	private static LocalDate limite(LocalDate aujourdhui) {
		return aujourdhui.plusYears(1);
	}

	public LocalDate jusque() {
		return depuis.plusDays(JOURS - 1L);
	}

	public boolean aPrecedente() {
		return depuis.isAfter(aujourdhui);
	}

	public LocalDate precedente() {
		return de(depuis.minusDays(JOURS), aujourdhui).depuis();
	}

	public boolean aSuivante() {
		return depuis.isBefore(limite(aujourdhui));
	}

	public LocalDate suivante() {
		return de(depuis.plusDays(JOURS), aujourdhui).depuis();
	}
}
