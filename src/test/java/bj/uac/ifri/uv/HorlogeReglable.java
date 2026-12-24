package bj.uac.ifri.uv;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;

import bj.uac.ifri.uv.commun.Dates;

/** Une horloge que les tests règlent : on avance de 48 heures ou de 45 jours sans attendre. */
public class HorlogeReglable extends Clock {

	private volatile Instant maintenant = Instant.EPOCH;

	/** Exemple : regler("2027-01-13T08:00"), à l'heure du Bénin. */
	public void regler(String heureDuBenin) {
		maintenant = instant(heureDuBenin);
	}

	public void avancer(Duration duree) {
		maintenant = maintenant.plus(duree);
	}

	public static Instant instant(String heureDuBenin) {
		return LocalDateTime.parse(heureDuBenin).atZone(Dates.BENIN).toInstant();
	}

	@Override
	public Instant instant() {
		return maintenant;
	}

	@Override
	public ZoneId getZone() {
		return Dates.BENIN;
	}

	@Override
	public Clock withZone(ZoneId zone) {
		return this;
	}
}
