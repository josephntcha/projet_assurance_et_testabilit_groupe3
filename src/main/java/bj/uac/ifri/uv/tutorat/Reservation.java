package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.Formula;

import bj.uac.ifri.uv.catalogue.Cours;
import bj.uac.ifri.uv.commun.AccesRefuse;
import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.compte.Utilisateur;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

/** Une séance réservée. Son état et son heure de fin se calculent : aucune colonne ne les répète. */
@Entity
public class Reservation {

	public enum Etat {
		A_VENIR, TERMINEE, ABSENT, ANNULEE, ANNULEE_TARD, ANNULEE_PAR_ENSEIGNANT
	}

	public static final int COUT_ANNULATION = 12;
	public static final int COUT_ABSENCE = 18;
	private static final Duration DELAI_GRATUIT = Duration.ofHours(2);
	private static final Duration MARGE_SALLE = Duration.ofMinutes(15);

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Plage plage;
	private Instant debut;
	@ManyToOne(fetch = FetchType.LAZY)
	private Utilisateur etudiant;
	@ManyToOne(fetch = FetchType.LAZY)
	private Cours cours;
	private Instant reserveeLe;
	private Instant annuleeLe;
	@Formula("(SELECT c.annule_le FROM creneau_annule c WHERE c.plage_id = plage_id AND c.debut = debut)")
	private Instant creneauAnnuleLe;
	@OneToMany
	@JoinColumn(name = "reservation_id", insertable = false, updatable = false)
	private List<Absence> absences = new ArrayList<>();

	protected Reservation() {
	}

	public Reservation(Plage plage, Instant debut, Utilisateur etudiant, Cours cours, Instant reserveeLe) {
		this.plage = plage;
		this.debut = debut;
		this.etudiant = etudiant;
		this.cours = cours;
		this.reserveeLe = reserveeLe;
	}

	/** Refuse un cours qui n'est pas donné par l'enseignant de la plage. */
	public static Reservation demander(Plage plage, Instant debut, Utilisateur etudiant, Cours cours, Instant instant) {
		if (!cours.appartientA(plage.enseignant().id())) {
			throw new Introuvable("Cours");
		}
		return new Reservation(plage, debut, etudiant, cours, instant);
	}

	public Etat etat(Instant maintenant) {
		if (annuleeLe != null) {
			return coutAnnulation(annuleeLe) == 0 ? Etat.ANNULEE : Etat.ANNULEE_TARD;
		}
		if (creneauAnnuleLe != null) {
			return Etat.ANNULEE_PAR_ENSEIGNANT;
		}
		if (absences.stream().anyMatch(Absence::estActive)) {
			return Etat.ABSENT;
		}
		return maintenant.isBefore(fin()) ? Etat.A_VENIR : Etat.TERMINEE;
	}

	/** RG-22 : gratuit jusqu'à 2 h 00 avant le début, compris. À 1 h 59, 12 points. */
	public int coutAnnulation(Instant instant) {
		return instant.isAfter(finAnnulationGratuite()) ? COUT_ANNULATION : 0;
	}

	/** Le dernier moment où l'annulation ne coûte rien. */
	public Instant finAnnulationGratuite() {
		return debut.minus(DELAI_GRATUIT);
	}

	/** Les points que cette séance a coûtés. */
	public int penalite(Instant maintenant) {
		return switch (etat(maintenant)) {
			case ANNULEE_TARD -> COUT_ANNULATION;
			case ABSENT -> COUT_ABSENCE;
			default -> 0;
		};
	}

	public boolean estAnnulee(Instant maintenant) {
		return switch (etat(maintenant)) {
			case ANNULEE, ANNULEE_TARD, ANNULEE_PAR_ENSEIGNANT -> true;
			default -> false;
		};
	}

	/** Rend cette séance à son étudiant, et la refuse à toute autre personne (ENF-02). */
	public Reservation pour(long etudiantId) {
		if (etudiant.id() != etudiantId) {
			throw new AccesRefuse("Cette séance est celle d’une autre personne.", "Ouvrez vos séances dans Tutorat.");
		}
		return this;
	}

	public Reservation pourEnseignant(long enseignantId) {
		if (!estAvecEnseignant(enseignantId)) {
			throw new AccesRefuse("Cette séance est celle d’un autre enseignant.", "Choisissez une de vos séances.");
		}
		return this;
	}

	public Reservation pourParticipant(long personneId) {
		if (etudiant.id() != personneId && !estAvecEnseignant(personneId)) {
			throw new AccesRefuse("Cette salle est réservée à l’étudiant et à l’enseignant de la séance.", "Ouvrez vos séances dans Tutorat.");
		}
		return this;
	}

	/** EF-18 : possible tant que la séance n'a pas commencé. */
	public boolean estAnnulable(Instant maintenant) {
		return etat(maintenant) == Etat.A_VENIR && maintenant.isBefore(debut);
	}

	/** Le coût annoncé sur la page ne peut pas augmenter sans que l'étudiant le voie avant de confirmer. */
	public void annuler(Instant instant, int coutAnnonce) {
		exiger(estAnnulable(instant), "Cette séance a commencé ou n’est plus prévue.", "Une séance s’annule avant son heure de début.");
		if (coutAnnulation(instant) > coutAnnonce) {
			throw new CoutAugmente();
		}
		annuleeLe = instant;
	}

	/** L'absence de l'étudiant, à noter seulement après une séance terminée (RG-23). */
	public Absence absence(Instant instant) {
		exiger(etat(instant) == Etat.TERMINEE, "Cette séance n’est pas terminée, ou elle est annulée.", "Notez l’absence après l’heure de fin.");
		return new Absence(id, instant);
	}

	public Instant ouvertureSalle() {
		return debut.minus(MARGE_SALLE);
	}

	public Instant fermetureSalle() {
		return fin().plus(MARGE_SALLE);
	}

	/** RG-27 : de 15 minutes avant le début à 15 minutes après la fin, bornes comprises. */
	public boolean salleOuverte(Instant instant) {
		return !instant.isBefore(ouvertureSalle()) && !instant.isAfter(fermetureSalle());
	}

	private boolean estAvecEnseignant(long personneId) {
		return plage.enseignant().id() == personneId;
	}

	public Seance seance() {
		return new Seance(id, etudiant.email(), etudiant.nomComplet(), enseignant().email(), enseignant().nomComplet(),
				cours.id(), cours.titre(), debut, fin());
	}

	/** Exemples : « d’aujourd’hui à 10 h 00 », « du 13 janvier à 8 h 00 ». */
	public String rendezVous(Instant maintenant) {
		return Dates.jour(debut).equals(Dates.jour(maintenant)) ? "d’aujourd’hui à " + Dates.heure(debut) : "du " + Dates.quand(debut);
	}

	public Instant fin() {
		return plage.fin(debut);
	}

	public Long id() {
		return id;
	}

	public Plage plage() {
		return plage;
	}

	public Instant debut() {
		return debut;
	}

	public Long etudiantId() {
		return etudiant.id();
	}

	public Utilisateur etudiant() {
		return etudiant;
	}

	public Utilisateur enseignant() {
		return plage.enseignant();
	}

	public Cours cours() {
		return cours;
	}
}
