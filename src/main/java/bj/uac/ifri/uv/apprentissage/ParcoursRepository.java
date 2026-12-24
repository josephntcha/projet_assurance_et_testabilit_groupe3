package bj.uac.ifri.uv.apprentissage;

import java.time.Instant;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;

/** Le parcours spécialisé : un seul par étudiant, donc aucune table « parcours » (RG-31). */
public interface ParcoursRepository extends Repository<AjoutParcours, AjoutParcours.Cle> {

	@Modifying
	@Query(value = "INSERT INTO parcours_cours (etudiant_id, cours_id, ajoute_le) VALUES (:etudiantId, :coursId, :instant) ON CONFLICT DO NOTHING", nativeQuery = true)
	void ajouter(long etudiantId, long coursId, Instant instant);

	@Modifying
	@Query(value = "DELETE FROM parcours_cours WHERE etudiant_id = :etudiantId AND cours_id = :coursId", nativeQuery = true)
	void retirer(long etudiantId, long coursId);

	@Query(value = """
			SELECT c.id AS "coursId", c.titre AS "titre", CAST(floor(v.meilleure_note) AS int) AS "note"
			FROM parcours_cours pc JOIN cours c ON c.id = pc.cours_id
			LEFT JOIN cours_valide v ON v.cours_id = c.id AND v.etudiant_id = pc.etudiant_id
			WHERE pc.etudiant_id = :etudiantId ORDER BY pc.ajoute_le, c.id""", nativeQuery = true)
	List<InscriptionRepository.LigneEtape> contenu(long etudiantId);

	/** Les prérequis de la plateforme que l'étudiant n'a pas encore validés (RG-08). */
	@Query(value = """
			SELECT c.titre FROM prerequis_cours p JOIN cours c ON c.id = p.requis_id WHERE p.cours_id = :coursId
			AND NOT EXISTS (SELECT 1 FROM cours_valide v WHERE v.etudiant_id = :etudiantId AND v.cours_id = c.id)
			ORDER BY c.titre""", nativeQuery = true)
	List<String> prerequisManquants(long etudiantId, long coursId);
}
