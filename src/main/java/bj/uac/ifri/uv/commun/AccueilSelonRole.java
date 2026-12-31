package bj.uac.ifri.uv.commun;

import java.io.IOException;
import java.util.function.Supplier;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.access.WebInvocationPrivilegeEvaluator;
import org.springframework.security.web.authentication.SavedRequestAwareAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.DefaultSavedRequest;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Après la connexion : la page demandée avant si le rôle y a droit, sinon la première page du rôle. */
public class AccueilSelonRole extends SavedRequestAwareAuthenticationSuccessHandler {

	private final RequestCache demandes = new HttpSessionRequestCache();
	private final Supplier<WebInvocationPrivilegeEvaluator> droits;

	/** Les droits se lisent à la connexion : ils dépendent du filtre, pas encore construit quand cet objet est créé. */
	public AccueilSelonRole(Supplier<WebInvocationPrivilegeEvaluator> droits) {
		this.droits = droits;
		setRequestCache(demandes);
	}

	@Override
	public void onAuthenticationSuccess(HttpServletRequest requete, HttpServletResponse reponse, Authentication personne)
			throws ServletException, IOException {
		if (demandes.getRequest(requete, reponse) instanceof DefaultSavedRequest demandee && !estPermise(demandee, personne)) {
			demandes.removeRequest(requete, reponse);
		}
		super.onAuthenticationSuccess(requete, reponse, personne);
	}

	private boolean estPermise(DefaultSavedRequest demandee, Authentication personne) {
		String racine = demandee.getContextPath();
		return droits.get().isAllowed(racine, demandee.getRequestURI().substring(racine.length()), demandee.getMethod(), personne);
	}

	@Override
	protected String determineTargetUrl(HttpServletRequest requete, HttpServletResponse reponse, Authentication personne) {
		return adresse(personne);
	}

	public static String adresse(Authentication personne) {
		return switch (personne.getAuthorities().iterator().next().getAuthority()) {
			case "ROLE_ADMINISTRATEUR" -> "/admin/demandes";
			case "ROLE_ENSEIGNANT" -> "/enseignant";
			default -> "/accueil";
		};
	}
}
