package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'administrateur crée, décrit et supprime les cursus (EF-06). */
@ServiceMetier
public class CursusService {

	private final CursusRepository cursus;
	private final DomaineRepository domaines;

	public CursusService(CursusRepository cursus, DomaineRepository domaines) {
		this.cursus = cursus;
		this.domaines = domaines;
	}

	public long creer(long sousFiliereId, String titre, String description) {
		return cursus.save(domaines.exigerSousFiliere(sousFiliereId).ajouter(titre, description)).id();
	}

	public void decrire(long id, String titre, String description) {
		cursus.exiger(id).decrire(titre, description);
	}

	public void supprimer(long id) {
		cursus.delete(cursus.exiger(id).exigerSansInscrit(cursus.inscrits(id)));
	}
}
