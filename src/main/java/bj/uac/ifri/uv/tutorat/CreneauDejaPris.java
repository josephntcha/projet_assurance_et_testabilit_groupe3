package bj.uac.ifri.uv.tutorat;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** RG-18 : un autre étudiant a confirmé juste avant. */
public class CreneauDejaPris extends RegleNonRespectee {

	public CreneauDejaPris() {
		super("Ce créneau vient d’être réservé. Choisissez-en un autre.",
				"Un autre étudiant a confirmé juste avant vous. Votre score ne change pas.");
	}
}
