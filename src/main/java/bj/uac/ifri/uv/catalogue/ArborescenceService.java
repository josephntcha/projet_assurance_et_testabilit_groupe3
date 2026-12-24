package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;

import jakarta.persistence.EntityManager;

/** L'administrateur gère les domaines et les sous-filières (EF-04). */
@ServiceMetier
public class ArborescenceService {

	private final DomaineRepository domaines;
	private final EntityManager base;

	public ArborescenceService(DomaineRepository domaines, EntityManager base) {
		this.domaines = domaines;
		this.base = base;
	}

	public void creerDomaine(String nom) {
		base.persist(new Domaine(nom));
	}

	public void renommerDomaine(long id, String nom) {
		domaines.exiger(id).renommer(nom);
	}

	public void supprimerDomaine(long id) {
		base.remove(domaines.exiger(id).exigerVide());
	}

	public void creerSousFiliere(long domaineId, String nom) {
		base.persist(domaines.exiger(domaineId).ajouter(nom));
	}

	public void renommerSousFiliere(long id, String nom) {
		domaines.exigerSousFiliere(id).renommer(nom);
	}

	public void supprimerSousFiliere(long id) {
		base.remove(domaines.exigerSousFiliere(id).exigerVide());
	}
}
