package bj.uac.ifri.uv.catalogue;

import bj.uac.ifri.uv.commun.AccesRefuse;

/** Ce que le catalogue a besoin de savoir sur les inscriptions. Le module apprentissage y répond. */
public interface Inscriptions {

	/** RG-07 : par un cursus suivi, ou par le parcours. */
	boolean estInscrit(long etudiantId, long coursId);

	/** @param pourquoi ce que l'inscription permet, pour le message du refus */
	default void exiger(long etudiantId, long coursId, String pourquoi) {
		if (!estInscrit(etudiantId, coursId)) {
			throw new AccesRefuse("Inscrivez-vous à ce cours pour " + pourquoi + ".",
					"Suivez un cursus qui le contient, ou ajoutez-le à votre parcours.");
		}
	}
}
