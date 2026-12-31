package bj.uac.ifri.uv.commun;

import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Retire le caractère nul de tous les champs reçus, avant même la connexion. PostgreSQL le refuse, et la page donnait alors
 * un message sans rapport (ENF-08). Aucun clavier ne le produit.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class SansCaractereNul extends OncePerRequestFilter {

	@Override
	protected void doFilterInternal(HttpServletRequest requete, HttpServletResponse reponse, FilterChain suite) throws ServletException, IOException {
		suite.doFilter(new Nettoyee(requete), reponse);
	}

	private static final class Nettoyee extends HttpServletRequestWrapper {

		Nettoyee(HttpServletRequest requete) {
			super(requete);
		}

		@Override
		public String getParameter(String nom) {
			return nettoyer(super.getParameter(nom));
		}

		@Override
		public String[] getParameterValues(String nom) {
			String[] valeurs = super.getParameterValues(nom);
			return valeurs == null ? null : nettoyer(valeurs);
		}

		@Override
		public Map<String, String[]> getParameterMap() {
			Map<String, String[]> champs = new LinkedHashMap<>();
			super.getParameterMap().forEach((nom, valeurs) -> champs.put(nom, nettoyer(valeurs)));
			return champs;
		}

		private static String[] nettoyer(String[] valeurs) {
			return Arrays.stream(valeurs).map(Nettoyee::nettoyer).toArray(String[]::new);
		}

		private static String nettoyer(String valeur) {
			return valeur == null ? null : valeur.replace("\0", "");
		}
	}
}
