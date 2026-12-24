package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.ServiceMetier;
import bj.uac.ifri.uv.compte.CompteConnecte;

/** RG-30 : ressources réservées aux étudiants inscrits, à l'enseignant du cours et à l'administrateur. */
@ServiceMetier
public class RessourceService {

	private final CoursRepository cours;
	private final Inscriptions inscriptions;

	public RessourceService(CoursRepository cours, Inscriptions inscriptions) {
		this.cours = cours;
		this.inscriptions = inscriptions;
	}

	public Ressource ouvrir(long ressourceId, CompteConnecte personne) {
		Ressource ressource = cours.exigerRessource(ressourceId);
		if (!personne.estAdministrateur() && !ressource.enseigneePar(personne.id())) {
			inscriptions.exiger(personne.id(), ressource.coursId(), "ouvrir ses ressources");
		}
		return ressource;
	}
}
