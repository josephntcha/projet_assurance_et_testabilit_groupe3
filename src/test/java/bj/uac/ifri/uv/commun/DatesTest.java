package bj.uac.ifri.uv.commun;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.TimeZone;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DatesTest {

	@Test
	@DisplayName("ENF-09 : les heures sont écrites en français, au fuseau du Bénin, quel que soit celui du serveur")
	void fuseau() {
		TimeZone avant = TimeZone.getDefault();
		try {
			TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"));
			Instant seance = Instant.parse("2027-01-13T07:00:00Z");
			assertThat(Dates.quand(seance)).isEqualTo("13 janvier à 8 h 00");
			assertThat(Dates.quandComplet(seance)).isEqualTo("mercredi 13 janvier à 8 h 00");
		} finally {
			TimeZone.setDefault(avant);
		}
	}

	@Test
	@DisplayName("ENF-08 : aujourd’hui et demain remplacent la date")
	void jourRelatif() {
		Instant maintenant = instant("2027-01-12T23:30");
		assertThat(Dates.jourRelatif(instant("2027-01-12T23:45"), maintenant)).isEqualTo("Aujourd’hui");
		assertThat(Dates.jourRelatif(instant("2027-01-13T00:15"), maintenant)).isEqualTo("Demain");
		assertThat(Dates.jourRelatif(instant("2027-01-14T08:00"), maintenant)).isEqualTo("Jeudi 14 janvier");
	}

	@Test
	@DisplayName("ENF-07 : durée et initiales")
	void textes() {
		assertThat(Dates.duree(instant("2027-01-13T08:00"), instant("2027-01-13T08:30"))).isEqualTo("30 minutes");
		assertThat(Dates.duree(instant("2027-01-13T08:00"), instant("2027-01-13T09:00"))).isEqualTo("1 heure");
		assertThat(Dates.initiales("Awa Kora")).isEqualTo("AK");
	}
}
