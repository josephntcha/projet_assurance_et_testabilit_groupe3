package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Les séances d'un enseignant, jour par jour, avec le score de chaque étudiant (EF-20). */
@ServiceMetier
public class SeancesEnseignant {

	private final ReservationRepository reservations;
	private final AgendaService agenda;
	private final LignesSeances lignes;
	private final Clock horloge;

	public SeancesEnseignant(ReservationRepository reservations, AgendaService agenda, LignesSeances lignes, Clock horloge) {
		this.reservations = reservations;
		this.agenda = agenda;
		this.lignes = lignes;
		this.horloge = horloge;
	}

	/** Toutes les séances réservées à partir de « depuis », et les créneaux libres jusqu'à « jusque ». */
	public Map<LocalDate, List<LigneSeance>> aVenir(long enseignantId, LocalDate depuis, LocalDate jusque) {
		List<LigneSeance> reservees = lignes.de(reservations.prochaines(enseignantId, depuis));
		return LigneSeance.parJour(Stream.concat(reservees.stream(),
				agenda.libres(enseignantId, depuis, jusque).stream().map(LigneSeance::libre)));
	}

	/** Les cent dernières séances des jours passés : l'absence peut encore y être notée ou annulée. */
	public List<LigneSeance> passees(long enseignantId) {
		return lignes.de(reservations.dernieres(enseignantId, horloge.instant()));
	}
}
