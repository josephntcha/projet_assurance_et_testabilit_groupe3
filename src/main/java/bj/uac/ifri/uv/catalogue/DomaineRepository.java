package bj.uac.ifri.uv.catalogue;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;

public interface DomaineRepository extends JpaRepository<Domaine, Long> {

	default Domaine exiger(long id) {
		return findById(id).orElseThrow(Introuvable.objet("Domaine"));
	}

	default SousFiliere exigerSousFiliere(long id) {
		return sousFiliere(id).orElseThrow(Introuvable.objet("Sous-filière"));
	}

	List<Domaine> findAllByOrderByNom();

	@Query("SELECT s FROM SousFiliere s WHERE s.id = :id")
	Optional<SousFiliere> sousFiliere(long id);
}
