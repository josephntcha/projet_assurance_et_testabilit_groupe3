package bj.uac.ifri.uv.fichier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

class FichierTest {

	@TempDir
	Path dossier;

	@Test
	@DisplayName("RG-05 : c’est le contenu qui décide, pas l’extension")
	void contenu() {
		assertThatThrownBy(() -> new FichierPdf("virus.pdf", "MZ...".getBytes())).isInstanceOf(RegleNonRespectee.class);
		assertThatThrownBy(() -> new FichierPdf("vide.pdf", new byte[0])).isInstanceOf(RegleNonRespectee.class);
		assertThat(new FichierPdf("Cours 1.PDF", PdfSimple.page("Titre (1)", "Texte")).titre()).isEqualTo("Cours 1");
	}

	@Test
	@DisplayName("ENF-03 : le chemin envoyé par le navigateur est ignoré")
	void nom() {
		assertThat(FichierPdf.de(new MockMultipartFile("f", "..\\..\\etc/passwd.pdf", "application/pdf", PdfSimple.page("a", "b"))).nom())
				.isEqualTo("passwd.pdf");
	}

	@Test
	@DisplayName("ENF-05 : un fichier rangé se relit à l’identique, et un chemin hors du dossier est refusé")
	void rangement() throws Exception {
		StockageDisque stockage = new StockageDisque(dossier);
		FichierPdf fichier = new FichierPdf("a.pdf", PdfSimple.page("a", "b"));
		stockage.ranger("ressources/1.pdf", fichier);
		assertThat(stockage.lire("ressources/1.pdf").getContentAsByteArray()).isEqualTo(fichier.contenu());
		assertThatThrownBy(() -> stockage.ranger("../dehors.pdf", fichier)).isInstanceOf(RuntimeException.class);
		assertThatThrownBy(() -> stockage.lire("ressources/2.pdf")).isInstanceOf(RuntimeException.class);
	}
}
