package bj.uac.ifri.uv.tutorat;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

import jakarta.persistence.LockModeType;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

	/** RG-18 : si deux étudiants confirment en même temps, l'index unique de la base n'en garde qu'un. */
	default long enregistrer(Reservation reservation) {
		if (active(reservation.plage().id(), reservation.debut()).isPresent()) {
			throw new CreneauDejaPris();
		}
		exigerEtudiantLibre(reservation);
		try {
			return saveAndFlush(reservation).id();
		} catch (DataIntegrityViolationException doublon) {
			throw new CreneauDejaPris();
		}
	}

	/** RG-40 : une personne ne peut pas être dans deux salles en même temps. */
	default void exigerEtudiantLibre(Reservation reservation) {
		RegleNonRespectee.exiger(!estOccupe(reservation.etudiantId(), reservation.debut(), reservation.fin()),
				"Vous avez déjà une séance à cette heure.", "Choisissez un autre créneau, ou annulez l’autre séance.");
	}

	/** RG-40 : l'étudiant a-t-il déjà, avec un autre enseignant ou dans un autre cours, une séance qui touche ces heures ? */
	@Query(value = """
			SELECT EXISTS (SELECT 1 FROM reservation r JOIN plage p ON p.id = r.plage_id
			WHERE r.etudiant_id = :etudiantId AND r.annulee_le IS NULL
			AND r.debut < :fin AND r.debut + p.duree_minutes * interval '1 minute' > :debut
			AND NOT EXISTS (SELECT 1 FROM creneau_annule c WHERE c.plage_id = r.plage_id AND c.debut = r.debut))""", nativeQuery = true)
	boolean estOccupe(long etudiantId, Instant debut, Instant fin);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT r FROM Reservation r WHERE r.id = :id")
	Optional<Reservation> verrouiller(long id);

	default Reservation exigerPourModifier(long id) {
		return verrouiller(id).orElseThrow(Introuvable.objet("Séance"));
	}

	default Reservation exiger(long id) {
		return findById(id).orElseThrow(Introuvable.objet("Séance"));
	}

	/** Seuls l'étudiant et l'enseignant de la séance peuvent la lire ainsi (RG-26). */
	default Reservation pourParticipant(long id, long personneId) {
		return exiger(id).pourParticipant(personneId);
	}

	/** Deux envois du même étudiant en même temps passent l'un après l'autre. */
	@Query(value = "SELECT id FROM utilisateur WHERE id = :etudiantId FOR NO KEY UPDATE", nativeQuery = true)
	Long verrouillerEtudiant(long etudiantId);

	default void exigerSansSeanceAVenir(long etudiantId, long coursId, Instant maintenant) {
		RegleNonRespectee.exiger(!aSeanceAVenir(etudiantId, coursId, maintenant), "Vous avez déjà une séance à venir pour ce cours.",
				"Vous pourrez en réserver une autre après.");
	}

	/** RG-19 : une séance de ce cours est-elle encore à venir ou en cours ? */
	@Query(value = """
			SELECT EXISTS (SELECT 1 FROM reservation r JOIN plage p ON p.id = r.plage_id
			WHERE r.etudiant_id = :etudiantId AND r.cours_id = :coursId AND r.annulee_le IS NULL
			AND r.debut + p.duree_minutes * interval '1 minute' > :maintenant
			AND NOT EXISTS (SELECT 1 FROM creneau_annule c WHERE c.plage_id = r.plage_id AND c.debut = r.debut))""", nativeQuery = true)
	boolean aSeanceAVenir(long etudiantId, long coursId, Instant maintenant);

	@Query("SELECT r FROM Reservation r WHERE r.plage.id = :plageId AND r.debut = :debut AND r.annuleeLe IS NULL")
	Optional<Reservation> active(long plageId, Instant debut);

	@Query("""
			SELECT r FROM Reservation r JOIN FETCH r.plage p JOIN FETCH p.enseignant JOIN FETCH r.cours
			WHERE r.etudiant.id = :etudiantId ORDER BY r.debut DESC, r.id DESC""")
	List<Reservation> deEtudiant(long etudiantId);

	@Query("""
			SELECT r FROM Reservation r JOIN FETCH r.plage p JOIN FETCH r.etudiant JOIN FETCH r.cours
			WHERE p.enseignant.id = :enseignantId AND r.debut >= :depuis AND r.annuleeLe IS NULL ORDER BY r.debut""")
	List<Reservation> deEnseignant(long enseignantId, Instant depuis);

	/** Toutes les séances réservées à partir de ce jour, même lointaines : l'enseignant doit pouvoir les annuler (EF-19). */
	default List<Reservation> prochaines(long enseignantId, LocalDate depuis) {
		return deEnseignant(enseignantId, Dates.minuit(depuis));
	}

	/** Les cent dernières séances des jours passés. */
	default List<Reservation> dernieres(long enseignantId, Instant maintenant) {
		return passeesDeEnseignant(enseignantId, Dates.minuit(Dates.jour(maintenant)));
	}

	@Query("""
			SELECT r FROM Reservation r JOIN FETCH r.plage p JOIN FETCH r.etudiant JOIN FETCH r.cours
			WHERE p.enseignant.id = :enseignantId AND r.debut < :avant AND r.annuleeLe IS NULL ORDER BY r.debut DESC LIMIT 100""")
	List<Reservation> passeesDeEnseignant(long enseignantId, Instant avant);

	@Query(value = "SELECT survenue_le AS \"le\", points AS \"points\" FROM penalite WHERE etudiant_id = :etudiantId ORDER BY survenue_le", nativeQuery = true)
	List<LignePenalite> lignesPenalite(long etudiantId);

	default List<Penalite> penalites(long etudiantId) {
		return lignesPenalite(etudiantId).stream().map(ligne -> new Penalite(ligne.getLe(), ligne.getPoints())).toList();
	}

	/**
	 * Les séances dont le rappel est dû et pas encore parti. Une séance réservée après l'heure du rappel ne le reçoit pas,
	 * et le rappel d'une heure n'est plus envoyé quand celui de 30 minutes est dû.
	 */
	@Query(value = """
			SELECT r.id FROM reservation r WHERE r.annulee_le IS NULL
			AND r.debut <= CAST(:maintenant AS timestamptz) + :delai * interval '1 minute'
			AND r.debut > CAST(:maintenant AS timestamptz) + (:delai - 30) * interval '1 minute'
			AND r.reservee_le <= r.debut - :delai * interval '1 minute'
			AND NOT EXISTS (SELECT 1 FROM creneau_annule c WHERE c.plage_id = r.plage_id AND c.debut = r.debut)
			AND NOT EXISTS (SELECT 1 FROM rappel_envoye e WHERE e.reservation_id = r.id AND e.delai_minutes = :delai)
			ORDER BY r.debut""", nativeQuery = true)
	List<Long> rappelsDus(int delai, Instant maintenant);

	/** Rend 0 si ce rappel est déjà parti : la clé de la table empêche tout doublon. */
	@Modifying
	@Query(value = "INSERT INTO rappel_envoye (reservation_id, delai_minutes, envoye_le) VALUES (:id, :delai, :instant) ON CONFLICT DO NOTHING", nativeQuery = true)
	int noterRappel(long id, int delai, Instant instant);

	interface LignePenalite {
		Instant getLe();

		int getPoints();
	}
}
