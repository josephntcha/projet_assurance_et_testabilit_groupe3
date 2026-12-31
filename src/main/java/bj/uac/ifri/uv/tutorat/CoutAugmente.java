package bj.uac.ifri.uv.tutorat;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** La limite des 2 heures est passée entre l'affichage du coût et le clic (EF-18, RG-22). */
public class CoutAugmente extends RegleNonRespectee {

	public CoutAugmente() {
		super("L’annulation n’est plus gratuite.", "La séance commence maintenant dans moins de 2 heures. Lisez le coût, puis confirmez si vous voulez.");
	}
}
