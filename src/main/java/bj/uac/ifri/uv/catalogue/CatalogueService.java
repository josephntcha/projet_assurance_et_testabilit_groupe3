package bj.uac.ifri.uv.catalogue;

import java.util.List;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Lecture de l'arborescence publique : domaines, sous-filières et cursus (EF-07, RG-29). */
@ServiceMetier
public class CatalogueService {

	private final DomaineRepository domaines;
	private final CursusRepository cursus;

	public CatalogueService(DomaineRepository domaines, CursusRepository cursus) {
		this.domaines = domaines;
		this.cursus = cursus;
	}

	public List<Domaine> domaines() {
		return domaines.findAllByOrderByNom();
	}

	public Domaine domaine(long id) {
		return domaines.exiger(id);
	}

	public Cursus cursus(long id) {
		return cursus.exiger(id);
	}

	public List<Cursus> cursusContenant(long coursId) {
		return cursus.contenant(coursId);
	}
}
