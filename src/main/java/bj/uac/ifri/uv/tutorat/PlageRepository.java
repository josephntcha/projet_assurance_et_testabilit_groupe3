package bj.uac.ifri.uv.tutorat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

import jakarta.persistence.LockModeType;

public interface PlageRepository extends JpaRepository<Plage, Long> {

	/** Les plages encore utiles, dans l'ordre de la semaine. */
	@Query("SELECT p FROM Plage p WHERE p.enseignant.id = :enseignantId AND p.dateFin >= :depuis ORDER BY p.dateDebut, p.heureDebut")
	List<Plage> de(long enseignantId, LocalDate depuis);

	default List<Plage> actuelles(long enseignantId, Instant maintenant) {
		return de(enseignantId, Dates.jour(maintenant));
	}

	default Agenda agenda(long enseignantId, Instant maintenant) {
		return new Agenda(actuelles(enseignantId, maintenant), clesAnnulees(enseignantId, maintenant),
				clesReservees(enseignantId, maintenant), maintenant);
	}

	/** Verrou partagé : plusieurs réservations à la fois, mais jamais pendant l'annulation d'un créneau. */
	@Lock(LockModeType.PESSIMISTIC_READ)
	@Query("SELECT p FROM Plage p WHERE p.id = :id")
	Optional<Plage> lirePourReserver(long id);

	/** Le créneau doit exister dans la plage, être à venir et ne pas avoir été annulé par l'enseignant. */
	default Plage pourReserver(long id, Instant debut, Instant maintenant) {
		Plage plage = lirePourReserver(id).orElseThrow(Introuvable.objet("Créneau"));
		RegleNonRespectee.exiger(plage.aVenir(debut, maintenant) && !estAnnule(id, debut), "Ce créneau n’est plus disponible.",
				"Choisissez-en un autre.");
		return plage;
	}

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT p FROM Plage p WHERE p.id = :id")
	Optional<Plage> pourAnnuler(long id);

	default Plage exigerPourAnnuler(long id) {
		return pourAnnuler(id).orElseThrow(Introuvable.objet("Créneau"));
	}

	@Query(value = "SELECT EXISTS (SELECT 1 FROM creneau_annule WHERE plage_id = :plageId AND debut = :debut)", nativeQuery = true)
	boolean estAnnule(long plageId, Instant debut);

	@Modifying
	@Query(value = "INSERT INTO creneau_annule (plage_id, debut, annule_le) VALUES (:plageId, :debut, :instant) ON CONFLICT DO NOTHING", nativeQuery = true)
	int annulerCreneau(long plageId, Instant debut, Instant instant);

	@Query(value = """
			SELECT c.plage_id AS "plageId", c.debut AS "debut" FROM creneau_annule c JOIN plage p ON p.id = c.plage_id
			WHERE p.enseignant_id = :enseignantId AND c.debut >= :depuis""", nativeQuery = true)
	List<LigneCreneau> annules(long enseignantId, Instant depuis);

	@Query(value = """
			SELECT r.plage_id AS "plageId", r.debut AS "debut" FROM reservation r JOIN plage p ON p.id = r.plage_id
			WHERE p.enseignant_id = :enseignantId AND r.debut >= :depuis AND r.annulee_le IS NULL""", nativeQuery = true)
	List<LigneCreneau> reserves(long enseignantId, Instant depuis);

	default Set<Creneau.Cle> clesAnnulees(long enseignantId, Instant depuis) {
		return annules(enseignantId, depuis).stream().map(LigneCreneau::cle).collect(Collectors.toSet());
	}

	default Set<Creneau.Cle> clesReservees(long enseignantId, Instant depuis) {
		return reserves(enseignantId, depuis).stream().map(LigneCreneau::cle).collect(Collectors.toSet());
	}

	interface LigneCreneau {
		Long getPlageId();

		Instant getDebut();

		default Creneau.Cle cle() {
			return new Creneau.Cle(getPlageId(), getDebut());
		}
	}
}
