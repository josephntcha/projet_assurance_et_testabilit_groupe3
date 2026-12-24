package bj.uac.ifri.uv.tutorat;

/** Ce qui vient d'arriver à une séance. Le service de réservation l'annonce sans savoir qui écoute (EQ-14). */
public record CourrierSeance(Motif motif, Seance seance) {

	public enum Motif {
		RESERVEE, ANNULEE_PAR_ETUDIANT, ANNULEE_PAR_ENSEIGNANT
	}
}
