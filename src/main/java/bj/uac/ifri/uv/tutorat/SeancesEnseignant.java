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

	private static final int JOURS_AFFICHES = 14;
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

	/** Aujourd'hui et les deux semaines suivantes, créneaux libres compris. */
	public Map<LocalDate, List<LigneSeance>> aVenir(long enseignantId) {
		List<LigneSeance> reservees = lignes.de(reservations.prochaines(enseignantId, horloge.instant(), JOURS_AFFICHES));
		return LigneSeance.parJour(Stream.concat(reservees.stream(),
				agenda.libres(enseignantId, JOURS_AFFICHES).stream().map(LigneSeance::libre)));
	}

	/** Les cent dernières séances des jours passés : l'absence peut encore y être notée ou annulée. */
	public List<LigneSeance> passees(long enseignantId) {
		return lignes.de(reservations.dernieres(enseignantId, horloge.instant()));
	}
}
