package bj.uac.ifri.uv.commun;

import java.time.Clock;

import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.support.RequestContextUtils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Configuration
@EnableScheduling
public class ConfigurationCommune implements WebMvcConfigurer {

	/** Nom de l'attribut posé quand un email n'a pas pu partir pendant la requête (EQ-06). */
	public static final String EMAIL_NON_PARTI = "emailNonParti";

	/** L'horloge du serveur fait foi (ENF-09). Les tests la remplacent. PostgreSQL garde les microsecondes. */
	@Bean
	@ConditionalOnMissingBean
	Clock horloge() {
		return Clock.tickMillis(Dates.BENIN);
	}

	@Override
	public void addInterceptors(InterceptorRegistry registre) {
		registre.addInterceptor(new ReportAvisEmail());
	}

	/** Garde l'avis « email non parti » à travers la redirection qui suit chaque écriture. */
	static class ReportAvisEmail implements HandlerInterceptor {
		@Override
		public void postHandle(HttpServletRequest requete, HttpServletResponse reponse, Object cible, ModelAndView vue) {
			if (requete.getAttribute(EMAIL_NON_PARTI) != null) {
				RequestContextUtils.getOutputFlashMap(requete).put(EMAIL_NON_PARTI, true);
			}
		}
	}
}
