package bj.uac.ifri.uv.commun;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.Locale;
import java.util.stream.Collectors;


/** Écrit les dates et les heures en français, au fuseau du Bénin (ENF-09). Dans les pages : ${fr.heure(…)}. */
public class Dates {

	public static final ZoneId BENIN = ZoneId.of("Africa/Porto-Novo");
	private static final DateTimeFormatter HEURE = DateTimeFormatter.ofPattern("H' h 'mm", Locale.FRENCH);
	private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("d MMMM", Locale.FRENCH);
	private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.FRENCH);

	private static ZonedDateTime ici(Instant instant) {
		return instant.atZone(BENIN);
	}

	/** Le premier instant de ce jour, au Bénin. */
	public static Instant minuit(LocalDate jour) {
		return jour.atStartOfDay(BENIN).toInstant();
	}

	public static LocalDate jour(Instant instant) {
		return ici(instant).toLocalDate();
	}

	public static String heure(Instant instant) {
		return HEURE.format(ici(instant));
	}

	public static String heure(LocalTime heure) {
		return HEURE.format(heure);
	}

	/** Exemple : 13 janvier. */
	public static String date(Instant instant) {
		return date(jour(instant));
	}

	public static String date(LocalDate date) {
		return date.getDayOfMonth() == 1 ? "1er " + date.format(DATE).substring(2) : DATE.format(date);
	}

	/** Exemple : mercredi 13 janvier. */
	public static String jourComplet(LocalDate date) {
		return date.getDayOfMonth() == 1 ? nomDuJour(date.getDayOfWeek()) + " " + date(date) : JOUR.format(date);
	}

	public static String nomDuJour(DayOfWeek jour) {
		return jour.getDisplayName(TextStyle.FULL, Locale.FRENCH);
	}

	/** Exemple : 13 janvier à 8 h 00. */
	public static String quand(Instant instant) {
		return date(instant) + " à " + heure(instant);
	}

	/** Exemple : Aujourd’hui, Demain ou Mercredi 13 janvier. */
	public static String jourRelatif(Instant instant, Instant maintenant) {
		LocalDate jour = jour(instant);
		LocalDate aujourdhui = jour(maintenant);
		if (jour.equals(aujourdhui)) {
			return "Aujourd’hui";
		}
		return jour.equals(aujourdhui.plusDays(1)) ? "Demain" : majuscule(jourComplet(jour));
	}

	/** Exemple : mercredi 13 janvier à 8 h 00. */
	public static String quandComplet(Instant instant) {
		return jourComplet(jour(instant)) + " à " + heure(instant);
	}

	public static String duree(Instant debut, Instant fin) {
		long minutes = Duration.between(debut, fin).toMinutes();
		return minutes == 60 ? "1 heure" : minutes + " minutes";
	}

	/** Exemple : AK pour Awa Kora. */
	public static String initiales(String nomComplet) {
		return Arrays.stream(nomComplet.split("\\s+")).limit(2).map(mot -> mot.substring(0, 1).toUpperCase(Locale.FRENCH))
				.collect(Collectors.joining());
	}

	public static String majuscule(String texte) {
		return texte.substring(0, 1).toUpperCase(Locale.FRENCH) + texte.substring(1);
	}
}
