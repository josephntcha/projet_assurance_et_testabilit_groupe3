package bj.uac.ifri.uv;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.testcontainers.postgresql.PostgreSQLContainer;

import bj.uac.ifri.uv.compte.CompteConnecte;
import bj.uac.ifri.uv.compte.UtilisateurRepository;

/**
 * Base des tests I et C : contrôleur, service et PostgreSQL ensemble. Chaque test part d'une base vide, remplie par
 * {@link Jeu}. L'horloge est réglée au lundi 11 janvier 2027 à 9 h ; la séance type est le mercredi 13 à 8 h.
 */
@SpringBootTest(properties = { "uv.rappels=false", "uv.secret-jeton=un-secret-pour-les-tests-0123456789",
		"logging.level.org.hibernate.orm.jdbc.error=off" })
@AutoConfigureMockMvc
@Import({ TestIntegration.Doublures.class, Jeu.class })
public abstract class TestIntegration {

	/** Un seul serveur pour toutes les classes : il s'arrête avec la machine virtuelle. */
	private static final PostgreSQLContainer BASE = new PostgreSQLContainer("postgres:17-alpine")
			.withCommand("postgres", "-c", "fsync=off");

	static {
		BASE.start();
	}

	@Autowired
	protected MockMvc web;
	@Autowired
	protected JdbcTemplate base;
	@Autowired
	protected HorlogeReglable horloge;
	@Autowired
	protected CourrierEnMemoire courrier;
	@Autowired
	protected VideoDeTest video;
	@Autowired
	protected Jeu jeu;
	@Autowired
	private UtilisateurRepository comptes;

	@DynamicPropertySource
	static void reglages(DynamicPropertyRegistry registre) throws java.io.IOException {
		Path dossier = Files.createTempDirectory("uv-tests");
		registre.add("spring.datasource.url", BASE::getJdbcUrl);
		registre.add("spring.datasource.username", BASE::getUsername);
		registre.add("spring.datasource.password", BASE::getPassword);
		registre.add("uv.dossier-fichiers", dossier::toString);
	}

	@BeforeEach
	void baseNeuve() {
		base.execute("TRUNCATE utilisateur, domaine RESTART IDENTITY CASCADE");
		horloge.regler("2027-01-11T09:00");
		courrier.vider(false);
		video.couper(false);
		jeu.remplir();
	}

	protected CompteConnecte personne(long id) {
		return CompteConnecte.de(comptes.findById(id).orElseThrow());
	}

	protected ResultActions lire(long qui, String adresse) throws Exception {
		return web.perform(get(adresse).with(user(personne(qui))));
	}

	/** Envoie un formulaire : adresse, puis noms et valeurs des champs. */
	protected ResultActions envoyer(long qui, String adresse, String... champs) throws Exception {
		return web.perform(formulaire(post(adresse), champs).with(user(personne(qui))).with(csrf()));
	}

	/** Suit la redirection d'un envoi, avec ses messages : c'est la page que la personne voit ensuite. */
	protected ResultActions suivre(long qui, ResultActions envoi) throws Exception {
		var reponse = envoi.andExpect(status().is3xxRedirection()).andReturn();
		return web.perform(get(java.net.URI.create(reponse.getResponse().getRedirectedUrl())).flashAttrs(reponse.getFlashMap())
				.with(user(personne(qui))));
	}

	protected static MockHttpServletRequestBuilder formulaire(MockHttpServletRequestBuilder requete, String... champs) {
		for (int i = 0; i < champs.length; i += 2) {
			requete.param(champs[i], champs[i + 1]);
		}
		return requete;
	}

	protected long compter(String table, String condition, Object... valeurs) {
		return base.queryForObject("SELECT count(*) FROM " + table + " WHERE " + condition, Long.class, valeurs);
	}

	@TestConfiguration
	static class Doublures {
		@Bean
		@Primary
		HorlogeReglable horlogeReglable() {
			return new HorlogeReglable();
		}

		@Bean
		@Primary
		CourrierEnMemoire courrierEnMemoire() {
			return new CourrierEnMemoire();
		}

		@Bean
		@Primary
		VideoDeTest videoDeTest() {
			return new VideoDeTest();
		}
	}
}
