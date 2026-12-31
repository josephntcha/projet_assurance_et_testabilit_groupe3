package bj.uac.ifri.uv.tutorat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import bj.uac.ifri.uv.commun.Dates;

/**
 * Les créneaux à venir d'un enseignant. Ne lit pas la base : il reçoit les plages et les créneaux déjà annulés ou réservés.
 * Coût en O(p × s + c log c + r + a) : p plages de s semaines, c créneaux rendus et triés par heure, r réservations et
 * a créneaux annulés, car chaque créneau se compare à un ensemble en temps constant.
 */
public record Agenda(List<Plage> plages, Set<Creneau.Cle> annules, Set<Creneau.Cle> reserves, Instant maintenant) {

	/** La semaine demandée, ou celle du prochain créneau libre. Jamais une semaine passée. */
	public Semaine semaine(LocalDate demandee) {
		LocalDate courante = Semaine.lundi(aujourdhui());
		LocalDate choisie = Semaine.lundi(demandee == null ? prochainLibre() : demandee);
		LocalDate lundi = choisie.isBefore(courante) ? courante : choisie;
		return Semaine.de(lundi, places(lundi, Semaine.dimanche(lundi)), lundi.isAfter(courante));
	}

	private LocalDate prochainLibre() {
		return places(aujourdhui(), LocalDate.MAX.minusYears(1)).stream().filter(place -> !place.prise())
				.map(place -> Dates.jour(place.debut())).findFirst().orElse(aujourdhui());
	}

	/** Les créneaux entre deux dates, sans ceux que l'enseignant a annulés. */
	public List<Place> places(LocalDate depuis, LocalDate jusque) {
		return plages.stream().flatMap(plage -> plage.creneaux(depuis, jusque).stream())
				.filter(creneau -> creneau.debut().isAfter(maintenant) && !annules.contains(creneau.cle()))
				.map(creneau -> new Place(creneau.plageId(), creneau.debut(), creneau.fin(), reserves.contains(creneau.cle())))
				.sorted(Comparator.comparing(Place::debut)).toList();
	}

	/** Les créneaux libres entre deux dates incluses. */
	public List<Place> libres(LocalDate depuis, LocalDate jusque) {
		return places(depuis, jusque).stream().filter(place -> !place.prise()).toList();
	}

	private LocalDate aujourdhui() {
		return Dates.jour(maintenant);
	}
}
