package bj.uac.ifri.uv.tutorat;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Cherche les créneaux d'un enseignant (EF-17, EF-20). */
@ServiceMetier
public class AgendaService {

	private final PlageRepository plages;
	private final Clock horloge;

	public AgendaService(PlageRepository plages, Clock horloge) {
		this.plages = plages;
		this.horloge = horloge;
	}

	public Semaine semaine(long enseignantId, LocalDate demandee) {
		return plages.agenda(enseignantId, horloge.instant()).semaine(demandee);
	}

	public List<Place> places(long enseignantId, LocalDate depuis, LocalDate jusque) {
		return plages.agenda(enseignantId, horloge.instant()).places(depuis, jusque);
	}

	public List<Place> libres(long enseignantId, LocalDate depuis, LocalDate jusque) {
		return plages.agenda(enseignantId, horloge.instant()).libres(depuis, jusque);
	}
}
