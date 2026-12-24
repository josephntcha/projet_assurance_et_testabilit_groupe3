package bj.uac.ifri.uv.evaluation;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;

public interface TentativeRepository extends JpaRepository<Tentative, Long> {

	/** Les tentatives de l'étudiant pour ce cours, de la plus ancienne à la plus récente. */
	@Query(value = """
			SELECT tentative_id AS "tentativeId", commencee_le AS "commenceeLe", rendue_le AS "rendueLe",
			CAST(points_obtenus AS int) AS "points", CAST(points_total AS int) AS "total"
			FROM note_tentative WHERE etudiant_id = :etudiantId AND cours_id = :coursId
			ORDER BY commencee_le, tentative_id""", nativeQuery = true)
	List<LigneNote> lignes(long etudiantId, long coursId);

	default List<Note> notes(long etudiantId, long coursId) {
		return lignes(etudiantId, coursId).stream().map(ligne -> new Note(ligne.getTentativeId(), ligne.getCommenceeLe(),
				ligne.getRendueLe(), ligne.getPoints(), ligne.getTotal())).toList();
	}

	/** L'étudiant a toujours une note par tentative commencée, à zéro si elle n'est pas rendue. */
	default Note derniere(long etudiantId, long coursId) {
		return notes(etudiantId, coursId).getLast();
	}

	default EtatExamen etat(long etudiantId, long coursId, Instant maintenant) {
		return EtatExamen.de(notes(etudiantId, coursId), maintenant);
	}

	default Tentative exiger(long id) {
		return findById(id).orElseThrow(Introuvable.objet("Tentative"));
	}

	/** Deux envois du même étudiant en même temps passent l'un après l'autre. */
	@Query(value = "SELECT id FROM utilisateur WHERE id = :etudiantId FOR NO KEY UPDATE", nativeQuery = true)
	Long verrouillerEtudiant(long etudiantId);

	interface LigneNote {
		long getTentativeId();

		Instant getCommenceeLe();

		Instant getRendueLe();

		int getPoints();

		int getTotal();
	}
}
