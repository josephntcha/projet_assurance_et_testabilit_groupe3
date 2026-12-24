package bj.uac.ifri.uv.compte;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.Introuvable;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

import jakarta.persistence.LockModeType;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

	default Utilisateur exiger(long id) {
		return findById(id).orElseThrow(Introuvable.objet("Compte"));
	}

	default Utilisateur creer(Utilisateur nouveau) {
		RegleNonRespectee.exiger(parEmail(nouveau.email()).isEmpty(), "Un compte existe déjà avec cet email.",
				"Connectez-vous, ou choisissez « Mot de passe oublié ».");
		return save(nouveau);
	}

	@Query("SELECT u FROM Utilisateur u WHERE lower(u.email) = lower(:email)")
	Optional<Utilisateur> parEmail(String email);

	/** Verrouille la ligne : deux demandes de la même personne passent l'une après l'autre. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT u FROM Utilisateur u WHERE u.id = :id")
	Utilisateur verrouiller(long id);
}
