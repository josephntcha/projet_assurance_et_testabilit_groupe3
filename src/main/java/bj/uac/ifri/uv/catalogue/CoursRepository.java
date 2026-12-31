package bj.uac.ifri.uv.catalogue;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

public interface CoursRepository extends JpaRepository<Cours, Long> {

	default Cours exiger(long id) {
		return findById(id).orElseThrow(Introuvable.objet("Cours"));
	}

	default Ressource exigerRessource(long id) {
		return ressource(id).orElseThrow(Introuvable.objet("Ressource"));
	}

	@Query("SELECT c FROM Cours c WHERE c.enseignant.id = :enseignantId ORDER BY c.titre, c.id")
	List<Cours> enseignesPar(long enseignantId);

	@Query("SELECT c FROM Cours c WHERE c.publieLe IS NOT NULL ORDER BY c.titre, c.id")
	List<Cours> publies();

	/** RG-39 : les cours publiés qui ne sont encore dans aucun cursus. */
	@Query("""
			SELECT c FROM Cours c JOIN FETCH c.enseignant WHERE c.publieLe IS NOT NULL
			AND NOT EXISTS (SELECT 1 FROM Cursus k JOIN k.etapes e WHERE e.cours = c) ORDER BY c.titre, c.id""")
	List<Cours> sansCursus();

	/** Le texte cherché est toujours un paramètre : jamais collé dans la requête (ENF-03). */
	@Query("""
			SELECT c FROM Cours c JOIN FETCH c.enseignant WHERE c.publieLe IS NOT NULL
			AND locate(lower(:texte), lower(c.titre)) > 0 ORDER BY c.titre, c.id""")
	List<Cours> rechercher(String texte);

	/**
	 * Attend que le formulaire de cours en train de s'enregistrer soit validé, puis garde la place jusqu'à la fin de la
	 * transaction. À appeler avant de lire un cours : les titres (RG-42) et les prérequis (RG-06) lus ensuite sont à jour.
	 */
	@Query(value = "SELECT count(*) FROM pg_advisory_xact_lock(42)", nativeQuery = true)
	long attendreSonTour();

	/** RG-42 : à vérifier avant de publier, ou de renommer un cours publié. La base le garantit aussi. */
	default void exigerTitreLibre(String titre, long coursId) {
		RegleNonRespectee.exiger(publieParTitre(titre).filter(autre -> autre.id() != coursId).isEmpty(), "Un cours publié porte déjà ce titre.",
				"Choisissez un titre différent, par exemple avec le niveau.");
	}

	@Query("SELECT c FROM Cours c WHERE c.publieLe IS NOT NULL AND lower(c.titre) = lower(:titre)")
	Optional<Cours> publieParTitre(String titre);

	/** Les cours publiés d'un domaine, chacun une seule fois même s'il est dans plusieurs cursus. */
	@Query("""
			SELECT c FROM Cours c WHERE c.publieLe IS NOT NULL AND EXISTS (SELECT 1 FROM Cursus k JOIN k.etapes e
			WHERE e.cours = c AND k.sousFiliere.domaine.id = :domaineId) ORDER BY c.titre, c.id""")
	List<Cours> duDomaine(long domaineId);

	@Query("SELECT r FROM Ressource r JOIN FETCH r.cours WHERE r.id = :id")
	Optional<Ressource> ressource(long id);
}
