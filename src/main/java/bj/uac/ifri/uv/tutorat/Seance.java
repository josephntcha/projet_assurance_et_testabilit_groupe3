package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

/** Ce qu'il faut savoir d'une séance pour écrire un email, sans relire la base. */
public record Seance(long reservationId, String emailEtudiant, String etudiant, String emailEnseignant, String enseignant,
		long coursId, String cours, Instant debut, Instant fin) {
}
