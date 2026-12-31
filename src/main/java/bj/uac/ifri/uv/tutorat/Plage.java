package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import bj.uac.ifri.uv.commun.AccesRefuse;
import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.compte.Utilisateur;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Une disponibilité, chaque semaine ou pour une seule date. Ses créneaux se calculent, ils ne sont pas stockés. */
@Entity
public class Plage {

	private static final int SEMAINE = 7;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Utilisateur enseignant;
	private LocalDate dateDebut;
	private LocalDate dateFin;
	private LocalTime heureDebut;
	private LocalTime heureFin;
	private int dureeMinutes;

	protected Plage() {
	}

	public Plage(Utilisateur enseignant, Horaire horaire) {
		this.enseignant = enseignant;
		this.dateDebut = horaire.dateDebut();
		this.dateFin = horaire.dateFin();
		this.heureDebut = horaire.heureDebut();
		this.heureFin = horaire.heureFin();
		this.dureeMinutes = horaire.dureeMinutes();
	}

	/** Les créneaux entre deux dates incluses. Coût en O(j × c) : j dates de la plage, c créneaux par jour. */
	public List<Creneau> creneaux(LocalDate depuis, LocalDate jusque) {
		List<Creneau> creneaux = new ArrayList<>();
		for (LocalDate jour : dates()) {
			if (!jour.isBefore(depuis) && !jour.isAfter(jusque)) {
				heures().forEach(heure -> creneaux.add(creneau(jour, heure)));
			}
		}
		return creneaux;
	}

	public List<LocalDate> dates() {
		return dateDebut.datesUntil(dateFin.plusDays(1), java.time.Period.ofDays(SEMAINE)).toList();
	}

	/** Un reste trop court pour un créneau entier est ignoré : de 8 h à 9 h 45, il y a trois créneaux de 30 minutes. */
	public List<LocalTime> heures() {
		return Horaire.heures(heureDebut, heureFin, dureeMinutes);
	}

	private Creneau creneau(LocalDate jour, LocalTime heure) {
		Instant debut = jour.atTime(heure).atZone(Dates.BENIN).toInstant();
		return new Creneau(id, debut, fin(debut));
	}

	public Instant fin(Instant debut) {
		return debut.plusSeconds(dureeMinutes * 60L);
	}

	public boolean contient(Instant debut) {
		LocalDate jour = Dates.jour(debut);
		return creneaux(jour, jour).stream().anyMatch(creneau -> creneau.debut().equals(debut));
	}

	/** RG-28 : même jour de la semaine, dates communes et heures communes. Deux plages qui se touchent sont acceptées. */
	public boolean chevauche(Plage autre) {
		return jourSemaine() == autre.jourSemaine()
				&& !dateDebut.isAfter(autre.dateFin) && !autre.dateDebut.isAfter(dateFin)
				&& heureDebut.isBefore(autre.heureFin) && autre.heureDebut.isBefore(heureFin);
	}

	public void exigerSansChevauchement(Plage existante) {
		exiger(!chevauche(existante), "Cette plage en chevauche une autre.",
				"Vous êtes déjà disponible le " + existante.description() + ". Changez les heures ou le jour.");
	}

	/** Une plage d'aujourd'hui dont l'heure est passée n'offrirait aucun créneau. */
	public void exigerCreneauAVenir(Instant maintenant) {
		exiger(creneaux(dateDebut, dateFin).stream().anyMatch(creneau -> creneau.debut().isAfter(maintenant)),
				"Cette plage est déjà passée.", "Choisissez une heure ou une date à venir.");
	}

	/** Le créneau qui commence à cet instant doit exister et ne pas avoir commencé. */
	public void exigerAVenir(Instant debut, Instant maintenant) {
		exiger(aVenir(debut, maintenant), "Ce créneau a commencé ou n’existe pas.", "Choisissez un créneau à venir.");
	}

	public boolean aVenir(Instant debut, Instant maintenant) {
		return debut.isAfter(maintenant) && contient(debut);
	}

	/** Rend cette plage à son enseignant, et la refuse à toute autre personne (ENF-02). */
	public Plage pour(long enseignantId) {
		if (enseignant.id() != enseignantId) {
			throw new AccesRefuse("Ce créneau est celui d’un autre enseignant.", "Choisissez un de vos créneaux.");
		}
		return this;
	}

	public boolean estHebdomadaire() {
		return !dateDebut.equals(dateFin);
	}

	public DayOfWeek jourSemaine() {
		return dateDebut.getDayOfWeek();
	}

	/** Exemples : « jeudi de 14 h 00 à 15 h 30 », « 13 janvier de 8 h 00 à 10 h 00 ». */
	public String description() {
		return (estHebdomadaire() ? Dates.nomDuJour(jourSemaine()) : Dates.date(dateDebut))
				+ " de " + Dates.heure(heureDebut) + " à " + Dates.heure(heureFin);
	}

	public Long id() {
		return id;
	}

	public Utilisateur enseignant() {
		return enseignant;
	}

	public LocalDate dateFin() {
		return dateFin;
	}

	public LocalDate dateDebut() {
		return dateDebut;
	}

	public int dureeMinutes() {
		return dureeMinutes;
	}
}
