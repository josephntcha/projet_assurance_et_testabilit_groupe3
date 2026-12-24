package bj.uac.ifri.uv.apprentissage;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

import bj.uac.ifri.uv.catalogue.Cursus;

/** Inscriptions aux cursus et aux cours. */
public interface InscriptionRepository extends Repository<InscriptionCursus, InscriptionCursus.Cle> {

	@Modifying
	@Query(value = "INSERT INTO inscription_cursus (etudiant_id, cursus_id, inscrit_le) VALUES (:etudiantId, :cursusId, :instant) ON CONFLICT DO NOTHING", nativeQuery = true)
	void inscrire(long etudiantId, long cursusId, Instant instant);

	@Query("SELECT c FROM Cursus c JOIN InscriptionCursus i ON i.cursusId = c.id WHERE i.etudiantId = :etudiantId ORDER BY i.inscritLe, c.id")
	List<Cursus> cursusSuivis(long etudiantId);

	@Query(value = "SELECT EXISTS (SELECT 1 FROM inscription_cours WHERE etudiant_id = :etudiantId AND cours_id = :coursId)", nativeQuery = true)
	boolean estInscrit(long etudiantId, long coursId);

	@Query(value = """
			SELECT c.id AS "coursId", c.titre AS "titre", CAST(floor(v.meilleure_note) AS int) AS "note"
			FROM cursus_cours cc JOIN cours c ON c.id = cc.cours_id
			LEFT JOIN cours_valide v ON v.cours_id = c.id AND v.etudiant_id = :etudiantId
			WHERE cc.cursus_id = :cursusId ORDER BY cc.position""", nativeQuery = true)
	List<LigneEtape> etapesCursus(long etudiantId, long cursusId);

	interface LigneEtape {
		long getCoursId();

		String getTitre();

		Integer getNote();

		default Etape etape() {
			return new Etape(getCoursId(), getTitre(), getNote());
		}
	}
}
