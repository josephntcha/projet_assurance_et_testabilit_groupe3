package bj.uac.ifri.uv.compte;

/**
 * Un email à envoyer sur un compte. Publié par les services, écrit et envoyé une fois la transaction validée.
 *
 * @param detail le jeton du lien, ou le motif du refus ; vide pour une demande acceptée
 */
public record CourrierCompte(Objet objet, String email, String prenom, String detail) {

	public enum Objet {
		CONFIRMATION, MOT_DE_PASSE, DEMANDE_ACCEPTEE, DEMANDE_REFUSEE
	}
}
