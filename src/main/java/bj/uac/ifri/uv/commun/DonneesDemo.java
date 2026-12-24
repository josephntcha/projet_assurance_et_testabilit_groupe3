package bj.uac.ifri.uv.commun;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import bj.uac.ifri.uv.fichier.FichierPdf;
import bj.uac.ifri.uv.fichier.PdfSimple;
import bj.uac.ifri.uv.fichier.StockageFichiers;

/**
 * Commande « demo » (fiche technique, 4.7). Refuse d'écrire sur des données existantes, sauf avec l'option --effacer.
 */
@Component
@Profile("demo")
public class DonneesDemo implements ApplicationRunner {

	public static final String MOT_DE_PASSE = "demo-ifri-2027";
	private static final Logger JOURNAL = LoggerFactory.getLogger(DonneesDemo.class);
	private final JdbcTemplate base;
	private final PasswordEncoder hachage;
	private final StockageFichiers stockage;

	public DonneesDemo(JdbcTemplate base, PasswordEncoder hachage, StockageFichiers stockage) {
		this.base = base;
		this.hachage = hachage;
		this.stockage = stockage;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments arguments) throws IOException {
		if (arguments.containsOption("effacer")) {
			base.execute("TRUNCATE utilisateur, domaine RESTART IDENTITY CASCADE");
		} else if (Boolean.TRUE.equals(base.queryForObject("SELECT EXISTS (SELECT 1 FROM utilisateur)", Boolean.class))) {
			JOURNAL.warn("La base contient déjà des comptes : rien n'a été changé. Pour tout effacer et recharger : demo --effacer");
			return;
		}
		String sql = new ClassPathResource("demo/demo.sql").getContentAsString(StandardCharsets.UTF_8);
		base.execute(sql.replace(":MDP", hachage.encode(MOT_DE_PASSE)));
		ecrirePdf("SELECT 'diplomes/' || id || '.pdf' AS chemin, nom_fichier AS titre FROM document");
		ecrirePdf("SELECT 'ressources/' || id || '.pdf' AS chemin, titre FROM ressource WHERE url IS NULL");
		JOURNAL.info("Données de démonstration chargées. Mot de passe de tous les comptes : {}", MOT_DE_PASSE);
	}

	private void ecrirePdf(String requete) {
		base.query(requete, (ligne, rang) -> List.of(ligne.getString("chemin"), ligne.getString("titre")))
				.forEach(document -> stockage.ranger(document.getFirst(), new FichierPdf(document.getLast(),
						PdfSimple.page(document.getLast(), "Document d'exemple de l'Université virtuelle."))));
	}
}
