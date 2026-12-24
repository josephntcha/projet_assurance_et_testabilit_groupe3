package bj.uac.ifri.uv.evaluation;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;

import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

/**
 * Où en est l'étudiant avec un examen (fiche technique, 5.12). Le nombre et les dates des tentatives suffisent : rien
 * d'autre n'est stocké. Coût en O(n), pour n tentatives.
 */
public record EtatExamen(Statut statut, int restantes, Instant ouvreLe, Note meilleure, int dejaCommencees) {

	public enum Statut {
		OUVERT, EN_ATTENTE, FERME
	}

	public static final int SERIE = 3;
	private static final Duration ATTENTE = Duration.ofHours(48);

	/** @param notes les tentatives de l'étudiant pour ce cours, de la plus ancienne à la plus récente */
	public static EtatExamen de(List<Note> notes, Instant maintenant) {
		int nombre = notes.size();
		Note meilleure = notes.stream().max(Comparator.comparingInt(Note::pourcentage)).orElse(null);
		if (nombre == 0 || nombre % SERIE != 0) {
			return new EtatExamen(Statut.OUVERT, SERIE - nombre % SERIE, null, meilleure, nombre);
		}
		if (notes.stream().anyMatch(Note::estReussie)) {
			return new EtatExamen(Statut.FERME, 0, null, meilleure, nombre); // RG-33
		}
		Instant ouvreLe = notes.getLast().fin().plus(ATTENTE); // RG-16
		return maintenant.isBefore(ouvreLe) ? new EtatExamen(Statut.EN_ATTENTE, 0, ouvreLe, meilleure, nombre)
				: new EtatExamen(Statut.OUVERT, SERIE, null, meilleure, nombre);
	}

	public boolean estOuvert() {
		return statut == Statut.OUVERT;
	}

	/** Refuse une nouvelle tentative, et dit pourquoi (RG-16, RG-33). */
	public void exigerOuvert() {
		if (estEnAttente()) {
			throw new RegleNonRespectee("Vous avez utilisé vos 3 tentatives.", "L’examen rouvre le " + Dates.quand(ouvreLe) + ".");
		}
		RegleNonRespectee.exiger(estOuvert(), "L’examen est fermé : le cours est validé et vos 3 tentatives sont utilisées.",
				"Votre meilleure note est gardée.");
	}

	public boolean estEnAttente() {
		return statut == Statut.EN_ATTENTE;
	}

	/** RG-17 : la meilleure note est gardée, une note plus basse ensuite ne l'annule pas. */
	public boolean estValide() {
		return meilleure != null && meilleure.estReussie();
	}

	/** Le rang de la prochaine tentative dans sa série : 1, 2 ou 3. */
	public int prochaine() {
		return dejaCommencees % SERIE + 1;
	}

	/** Le rang de la dernière tentative commencée dans sa série. */
	public int derniere() {
		return (dejaCommencees + SERIE - 1) % SERIE + 1;
	}
}
