package bj.uac.ifri.uv.commun;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.time.LocalTime;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.transaction.support.TransactionTemplate;

import bj.uac.ifri.uv.TestIntegration;

/** Les migrations appliquées à une base déjà remplie, et les données de démonstration selon l'heure du chargement. */
class DonneesIT extends TestIntegration {

	@Value("${spring.datasource.username}")
	private String utilisateur;
	@Value("${spring.datasource.password}")
	private String motDePasse;

	/** Une base vide à côté de celle des autres tests, amenée à cette version. */
	private JdbcTemplate ancienneBase(String version) throws Exception {
		base.execute("DROP DATABASE IF EXISTS ancienne WITH (FORCE)");
		base.execute("CREATE DATABASE ancienne");
		try (Connection connexion = base.getDataSource().getConnection()) {
			String adresse = connexion.getMetaData().getURL().replaceFirst("/[^/?]+(\\?|$)", "/ancienne$1");
			JdbcTemplate ancienne = new JdbcTemplate(new DriverManagerDataSource(adresse, utilisateur, motDePasse));
			migrer(ancienne, version);
			return ancienne;
		}
	}

	private static void migrer(JdbcTemplate cible, String version) {
		Flyway.configure().dataSource(cible.getDataSource()).target(version).load().migrate();
	}

	private static long inserer(JdbcTemplate cible, String sql, Object... valeurs) {
		return cible.queryForObject(sql + " RETURNING id", Long.class, valeurs);
	}

	private static long compte(JdbcTemplate cible, String nom, String role) {
		return inserer(cible, "INSERT INTO utilisateur (email, mot_de_passe, prenom, nom, role, cree_le) VALUES (?, 'x', 'A', 'B', ?, '2026-12-01')",
				nom + "@exemple.bj", role);
	}

	@Test
	@DisplayName("RG-41 : la mise à jour garde l’accès des enseignants et des administrateurs, pas celui d’un étudiant non confirmé")
	void comptesDejaOuverts() throws Exception {
		JdbcTemplate ancienne = ancienneBase("3");
		compte(ancienne, "etudiant", "ETUDIANT");
		compte(ancienne, "enseignant", "ENSEIGNANT");
		compte(ancienne, "admin", "ADMINISTRATEUR");
		ancienne.update("UPDATE utilisateur SET email_confirme_le = '2026-12-05' WHERE email = 'admin@exemple.bj'");
		migrer(ancienne, "4");
		assertThat(ancienne.queryForList("SELECT email FROM utilisateur WHERE email_confirme_le = cree_le", String.class))
				.containsExactly("enseignant@exemple.bj");
		assertThat(ancienne.queryForList("SELECT email FROM utilisateur WHERE email_confirme_le IS NULL", String.class))
				.containsExactly("etudiant@exemple.bj");
	}

	@Test
	@DisplayName("RG-42 : une base qui contient déjà des titres en double démarre, et le plus ancien cours garde son titre")
	void titresEnDouble() throws Exception {
		JdbcTemplate ancienne = ancienneBase("4");
		long enseignant = compte(ancienne, "koffi", "ENSEIGNANT");
		String publie = "INSERT INTO cours (enseignant_id, titre, description, publie_le) VALUES (?, ?, 'x', '2026-12-01')";
		for (String titre : new String[] { "Algèbre", "ALGÈBRE", "algèbre (2)", "Python", "a".repeat(200), "A".repeat(200) }) {
			inserer(ancienne, publie, enseignant, titre);
		}
		inserer(ancienne, "INSERT INTO cours (enseignant_id, titre, description) VALUES (?, 'algèbre', '')", enseignant);
		migrer(ancienne, "latest");
		assertThat(ancienne.queryForList("SELECT titre FROM cours ORDER BY id", String.class)).containsExactly("Algèbre", "ALGÈBRE (2)",
				"algèbre (2) (3)", "Python", "a".repeat(200), "A".repeat(180) + " (6)", "algèbre");
		assertThatThrownBy(() -> inserer(ancienne, publie, enseignant, "PYTHON")).isInstanceOf(DuplicateKeyException.class);
	}

	@ParameterizedTest
	@ValueSource(strings = { "08:10", "20:45", "22:59", "23:30" })
	@DisplayName("Démonstration : à toute heure, la salle de Rachelle et ses deux séances tiennent dans la plage")
	void demonstrationDuSoir(String heure) throws java.io.IOException {
		String sql = new ClassPathResource("demo/demo.sql").getContentAsString(StandardCharsets.UTF_8).replace(":MDP", "x")
				.replace("localtimestamp", "(current_date + time '" + heure + "')").replace("localtime ", "time '" + heure + "' ");
		assertThat(sql).as("l’heure du chargement est bien remplacée").contains("time '" + heure + "' <").doesNotContain("localtime ");
		new TransactionTemplate(transactions).executeWithoutResult(etat -> {
			etat.setRollbackOnly(); // les fonctions temporaires du script disparaissent avec la transaction
			base.execute("TRUNCATE utilisateur, domaine RESTART IDENTITY CASCADE");
			base.execute(sql);
			var plage = base.queryForMap("SELECT id, heure_debut::text AS debut, heure_fin::text AS fin, date_debut - current_date AS jours FROM plage ORDER BY id DESC LIMIT 1");
			LocalTime debut = LocalTime.parse((String) plage.get("debut"));
			assertThat(LocalTime.parse((String) plage.get("fin"))).isAfterOrEqualTo(debut.plusHours(1)).isAfter(debut);
			assertThat(plage.get("jours")).isEqualTo(heure.equals("23:30") ? 1 : 0);
			assertThat(compter("reservation r JOIN plage p ON p.id = r.plage_id", "p.id = ? AND r.debut >= (p.date_debut + p.heure_debut)::timestamptz "
					+ "AND r.debut + interval '30 minutes' <= (p.date_debut + p.heure_fin)::timestamptz", plage.get("id"))).isEqualTo(2);
		});
	}
}
