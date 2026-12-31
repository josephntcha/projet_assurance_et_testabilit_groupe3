package bj.uac.ifri.uv.commun;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.security.autoconfigure.web.servlet.PathRequest;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandlerImpl;
import org.springframework.security.web.access.WebInvocationPrivilegeEvaluator;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.core.AuthenticationException;

/** Droits par adresse (ENF-02). Chaque service vérifie ensuite que l'objet appartient à la personne. */
@Configuration
public class Securite {

	private static final String ETUDIANT = "ETUDIANT";
	private static final String ENSEIGNANT = "ENSEIGNANT";
	/** Seuls nos scripts et ceux de JaaS s'exécutent : une balise script saisie dans un texte reste sans effet. */
	private static final String POLITIQUE_CONTENU = "default-src 'self'; script-src 'self' https://8x8.vc; "
			+ "frame-src https://8x8.vc; connect-src 'self' https://8x8.vc; img-src 'self' data:; "
			+ "style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'";

	@Bean
	@ConditionalOnWebApplication
	SecurityFilterChain filtre(HttpSecurity http, ObjectProvider<WebInvocationPrivilegeEvaluator> droits) throws Exception {
		http.authorizeHttpRequests(acces -> acces
				.requestMatchers(PathRequest.toStaticResources().atCommonLocations()).permitAll()
				.requestMatchers("/polices/**", "/favicon.svg", "/icones.svg", "/actuator/health", "/error").permitAll()
				.requestMatchers(HttpMethod.GET, "/", "/cursus/{id}", "/cours/{id}").permitAll()
				.requestMatchers("/inscription", "/connexion", "/confirmation", "/mot-de-passe/*").permitAll()
				.requestMatchers("/admin/**").hasRole("ADMINISTRATEUR")
				.requestMatchers("/enseignant/**", "/disponibilites", "/creneaux/annulation",
						"/reservations/{id}/absence", "/reservations/{id}/absence/annulation").hasRole(ENSEIGNANT)
				.requestMatchers("/diplomes/{id}").hasAnyRole(ENSEIGNANT, "ADMINISTRATEUR")
				.requestMatchers("/seances", "/seances/{id}/salle").hasAnyRole(ETUDIANT, ENSEIGNANT)
				.requestMatchers("/ressources/{id}").authenticated()
				.requestMatchers("/accueil", "/cursus/{id}/inscription", "/parcours/**", "/parcours", "/orientation/{id}",
						"/cours/{id}/examen", "/cours/{id}/creneaux", "/reservations", "/reservations/{id}/annulation",
						"/tentatives/{id}").hasRole(ETUDIANT)
				.requestMatchers("/deconnexion").authenticated()
				.anyRequest().denyAll());
		http.formLogin(connexion -> connexion.loginPage("/connexion")
				.usernameParameter("email").passwordParameter("motDePasse")
				.successHandler(new AccueilSelonRole(droits::getObject))
				.failureHandler((requete, reponse, erreur) -> reponse.sendRedirect(requete.getContextPath()
						+ pageApresEchec(erreur))));
		http.logout(sortie -> sortie.logoutUrl("/deconnexion").logoutSuccessUrl("/"));
		http.exceptionHandling(erreurs -> erreurs.accessDeniedHandler(new AccessDeniedHandlerImpl()));
		http.headers(entetes -> entetes.contentSecurityPolicy(regle -> regle.policyDirectives(POLITIQUE_CONTENU)));
		return http.build();
	}

	/** Une panne de la base n'est pas un mauvais mot de passe : la page le dit (ENF-08). */
	private static String pageApresEchec(AuthenticationException erreur) {
		if (erreur instanceof AuthenticationServiceException) {
			return "/connexion?indisponible";
		}
		return erreur instanceof DisabledException ? "/connexion?nonConfirme" : "/connexion?erreur";
	}

	@Bean
	PasswordEncoder hachage() {
		return new BCryptPasswordEncoder();
	}

	/** L'email non confirmé est signalé après le contrôle du mot de passe : un inconnu n'apprend donc rien. */
	@Bean
	DaoAuthenticationProvider authentification(UserDetailsService comptes, PasswordEncoder hachage) {
		DaoAuthenticationProvider fournisseur = new DaoAuthenticationProvider(comptes);
		fournisseur.setPasswordEncoder(hachage);
		fournisseur.setPreAuthenticationChecks(compte -> { });
		fournisseur.setPostAuthenticationChecks(compte -> {
			if (!compte.isEnabled()) {
				throw new DisabledException("Email non confirmé");
			}
		});
		return fournisseur;
	}
}
