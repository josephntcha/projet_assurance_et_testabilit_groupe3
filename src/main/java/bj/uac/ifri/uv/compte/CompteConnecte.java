package bj.uac.ifri.uv.compte;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

/** La personne connectée, gardée en session. */
public record CompteConnecte(long id, String email, String motDePasse, String prenom, String nomComplet, Role role,
		boolean actif) implements UserDetails {

	public static CompteConnecte de(Utilisateur compte) {
		return new CompteConnecte(compte.id(), compte.email(), compte.motDePasse(), compte.prenom(),
				compte.nomComplet(), compte.role(), compte.peutSeConnecter());
	}

	public boolean estEtudiant() {
		return role == Role.ETUDIANT;
	}

	public boolean estAdministrateur() {
		return role == Role.ADMINISTRATEUR;
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return List.of(new SimpleGrantedAuthority("ROLE_" + role));
	}

	@Override
	public String getPassword() {
		return motDePasse;
	}

	@Override
	public String getUsername() {
		return email;
	}

	@Override
	public boolean isEnabled() {
		return actif;
	}
}
