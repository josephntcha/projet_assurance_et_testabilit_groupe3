package bj.uac.ifri.uv.compte;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/** Donne le compte à Spring Security au moment de la connexion. */
@Component
public class ChargeurCompte implements UserDetailsService {

	private final UtilisateurRepository comptes;

	public ChargeurCompte(UtilisateurRepository comptes) {
		this.comptes = comptes;
	}

	@Override
	public UserDetails loadUserByUsername(String email) {
		return comptes.parEmail(email.strip()).map(CompteConnecte::de)
				.orElseThrow(() -> new UsernameNotFoundException("Compte inconnu"));
	}
}
