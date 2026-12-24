package bj.uac.ifri.uv.video;

/** Port vers la visioconférence. Changer de fournisseur ne modifie que ce module (EQ-18). */
public interface FournisseurVideo {

	/** @throws VideoIndisponible si le fournisseur ne peut pas donner d'accès */
	LienVideo lien(Salle salle, Participant participant);
}
