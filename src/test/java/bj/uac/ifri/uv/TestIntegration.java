package bj.uac.ifri.uv;

import static org.assertj.core.api.Assertions.assertThat;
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
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import jakarta.persistence.EntityManager;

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
	@Autowired
	protected PlatformTransactionManager transactions;
	@Autowired
	protected EntityManager entites;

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

	/** 6 000 lettres au hasard : trop pour un index de PostgreSQL, même après compression. */
	protected static String demesure() {
		return new java.util.Random(1).ints(6000, 'a', 'z' + 1).mapToObj(Character::toString).collect(java.util.stream.Collectors.joining());
	}

	protected long compter(String table, String condition, Object... valeurs) {
		return base.queryForObject("SELECT count(*) FROM " + table + " WHERE " + condition, Long.class, valeurs);
	}

	/**
	 * Joue la seconde requête pendant que la première a déjà écrit, sans avoir encore validé sa transaction. La première ne
	 * valide que lorsque PostgreSQL signale que la seconde attend un verrou : l'ordre est donc toujours le même.
	 *
	 * @return le statut de chaque réponse, ou le nom de l'erreur qui a traversé l'application
	 */
	protected List<String> pendant(Callable<ResultActions> premiere, Callable<ResultActions> seconde) throws Exception {
		CountDownLatch ecrite = new CountDownLatch(1);
		CountDownLatch valider = new CountDownLatch(1);
		try (ExecutorService fils = Executors.newFixedThreadPool(2)) {
			Future<String> une = fils.submit(() -> new TransactionTemplate(transactions).execute(etat -> {
				String statut = statut(premiere);
				entites.flush();
				ecrite.countDown();
				attendre(valider);
				return statut;
			}));
			try {
				assertThat(ecrite.await(20, TimeUnit.SECONDS)).as("la première requête a écrit").isTrue();
				Future<String> autre = fils.submit(() -> statut(seconde));
				attendreVerrou();
				valider.countDown();
				return List.of(une.get(), autre.get());
			} finally {
				valider.countDown();
			}
		}
	}

	private void attendreVerrou() throws InterruptedException {
		long limite = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
		while (compter("pg_stat_activity", "datname = current_database() AND wait_event_type = 'Lock'") == 0) {
			assertThat(System.nanoTime()).as("la seconde requête attend un verrou").isLessThan(limite);
			Thread.sleep(20);
		}
	}

	private static void attendre(CountDownLatch signal) {
		try {
			signal.await(30, TimeUnit.SECONDS);
		} catch (InterruptedException arret) {
			Thread.currentThread().interrupt();
		}
	}

	protected static String statut(Callable<ResultActions> requete) {
		try {
			return String.valueOf(requete.call().andReturn().getResponse().getStatus());
		} catch (Exception erreur) {
			return "500 " + org.springframework.core.NestedExceptionUtils.getMostSpecificCause(erreur).getClass().getSimpleName();
		}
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

		/** Les emails envoyés en arrière-plan partent ici tout de suite. */
		@Bean
		org.springframework.core.task.SyncTaskExecutor applicationTaskExecutor() {
			return new org.springframework.core.task.SyncTaskExecutor();
		}

		@Bean
		@Primary
		VideoDeTest videoDeTest() {
			return new VideoDeTest();
		}
	}
}
