package bj.uac.ifri.uv.catalogue;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;

public interface CursusRepository extends JpaRepository<Cursus, Long> {

	default Cursus exiger(long id) {
		return findById(id).orElseThrow(Introuvable.objet("Cursus"));
	}

	/** Les autres cursus qui contiennent ce cours : il y compte aussi (RG-10). */
	@Query("SELECT DISTINCT c FROM Cursus c JOIN c.etapes e WHERE e.cours.id = :coursId ORDER BY c.titre")
	List<Cursus> contenant(long coursId);

	@Query(value = "SELECT count(*) FROM inscription_cursus WHERE cursus_id = :cursusId", nativeQuery = true)
	long inscrits(long cursusId);
}
