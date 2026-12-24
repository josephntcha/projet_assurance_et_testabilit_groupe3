package bj.uac.ifri.uv.tutorat;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/** L'horloge, acteur du système : elle déclenche les rappels chaque minute. */
@Component
@ConditionalOnProperty(name = "uv.rappels", havingValue = "true")
public class Planificateur {

	private final RappelService rappels;

	public Planificateur(RappelService rappels) {
		this.rappels = rappels;
	}

	@Scheduled(cron = "0 * * * * *")
	void chaqueMinute() {
		rappels.envoyerRappels();
	}
}
