package bj.uac.ifri.uv.commun;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Après la connexion : la page demandée avant, sinon la première page du rôle. */
public class AccueilSelonRole extends SavedRequestAwareAuthenticationSuccessHandler {

	@Override
	protected String determineTargetUrl(HttpServletRequest requete, HttpServletResponse reponse, Authentication personne) {
		return adresse(personne);
	}

	public static String adresse(Authentication personne) {
		return switch (personne.getAuthorities().iterator().next().getAuthority()) {
			case "ROLE_ADMINISTRATEUR" -> "/admin/demandes";
			case "ROLE_ENSEIGNANT" -> "/seances";
			default -> "/accueil";
		};
	}
}
