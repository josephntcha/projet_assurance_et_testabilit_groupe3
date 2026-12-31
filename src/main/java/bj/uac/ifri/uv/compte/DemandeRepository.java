package bj.uac.ifri.uv.compte;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

import jakarta.persistence.LockModeType;

public interface DemandeRepository extends JpaRepository<DemandeEnseignant, Long> {

	/** Une demande n'arrive chez l'administrateur que si l'email est confirmé (RG-41) : d'anciennes demandes ne le sont pas. */
	@Query("""
			SELECT d FROM DemandeEnseignant d JOIN FETCH d.enseignant e WHERE d.decision IS NULL AND e.emailConfirmeLe IS NOT NULL
			ORDER BY d.deposeeLe, d.id""")
	List<DemandeEnseignant> ouvertes();

	/** Deux administrateurs ne peuvent pas décider en même temps de la même demande. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT d FROM DemandeEnseignant d WHERE d.id = :id AND d.decision IS NULL")
	Optional<DemandeEnseignant> ouvertePourDecision(long id);

	@Query("SELECT d FROM Document d JOIN FETCH d.demande WHERE d.id = :id")
	Optional<Document> document(long id);

	default Document exigerDocument(long id) {
		return document(id).orElseThrow(Introuvable.objet("Document"));
	}

	default DemandeEnseignant exigerOuverte(long id) {
		return ouvertePourDecision(id).orElseThrow(() -> new RegleNonRespectee(
				"Cette demande a déjà reçu une réponse.", "Choisissez une autre demande dans la liste."));
	}
}
