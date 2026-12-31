package bj.uac.ifri.uv.video;

import static bj.uac.ifri.uv.HorlogeReglable.instant;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Signature;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

class VideoTest {

	private static final Salle SALLE = new Salle("seance-12", instant("2027-01-13T07:45"), instant("2027-01-13T08:45"));
	private static final Participant AWA = new Participant(5, "Awa Kora", false);
	private final JsonMapper json = JsonMapper.shared();

	@Test
	@DisplayName("RG-26, RG-27 : le jeton JaaS porte la salle, la personne et les heures, avec une signature vérifiable")
	void jetonJaas() throws Exception {
		KeyPairGenerator generateur = KeyPairGenerator.getInstance("RSA");
		generateur.initialize(2048);
		KeyPair cles = generateur.generateKeyPair();
		String pem = "-----BEGIN PRIVATE KEY-----\\n" + Base64.getEncoder().encodeToString(cles.getPrivate().getEncoded()) + "\\n-----END PRIVATE KEY-----";

		LienVideo lien = new VideoJaas(json, "mon-app", "mon-app/cle1", pem).lien(SALLE, AWA);

		assertThat(lien.script()).isEqualTo("https://8x8.vc/mon-app/external_api.js");
		assertThat(lien.salle()).isEqualTo("mon-app/seance-12");
		String[] parties = lien.jeton().split("\\.");
		Signature signature = Signature.getInstance("SHA256withRSA");
		signature.initVerify(cles.getPublic());
		signature.update((parties[0] + "." + parties[1]).getBytes(StandardCharsets.US_ASCII));
		assertThat(signature.verify(Base64.getUrlDecoder().decode(parties[2]))).isTrue();

		JsonNode droits = json.readTree(Base64.getUrlDecoder().decode(parties[1]));
		assertThat(droits.get("room").asString()).isEqualTo("seance-12");
		assertThat(droits.get("nbf").asLong()).isEqualTo(SALLE.ouverture().getEpochSecond());
		assertThat(droits.get("exp").asLong()).isEqualTo(SALLE.fermeture().getEpochSecond());
		assertThat(droits.at("/context/user/moderator").asString()).isEqualTo("false");
	}

	@Test
	@DisplayName("EQ-06 : une clé JaaS absente ou fausse donne « vidéo indisponible », pas une erreur du serveur")
	void cleAbsente() {
		assertThatThrownBy(() -> new VideoJaas(json, "a", "k", "").lien(SALLE, AWA)).isInstanceOf(VideoIndisponible.class);
		assertThatThrownBy(() -> new VideoJaas(json, "a", "k", "pas une clé").lien(SALLE, AWA)).isInstanceOf(VideoIndisponible.class);
	}

	@Test
	@DisplayName("EQ-18 : seul le module video connaît les fournisseurs ; en changer ne touche qu’un module")
	void interchangeable() throws Exception {
		try (var fichiers = Files.walk(Path.of("src/main/java"))) {
			List<Path> dehors = fichiers.filter(Files::isRegularFile).filter(f -> !f.toString().contains("/video/".replace('/', java.io.File.separatorChar)))
					.filter(f -> lire(f).matches("(?s).*(VideoJaas|VideoSimulee|jaas).*")).toList();
			assertThat(dehors).isEmpty();
		}
		assertThat(new VideoSimulee().lien(SALLE, AWA).script()).startsWith("/js/");
	}

	private static String lire(Path fichier) {
		try {
			return Files.readString(fichier);
		} catch (java.io.IOException e) {
			throw new java.io.UncheckedIOException(e);
		}
	}

	@Test
	@DisplayName("EF-22 : la clé au format « RSA PRIVATE KEY », celui de ssh-keygen dans l’aide de JaaS, est acceptée")
	void cleDeSshKeygen() throws Exception {
		KeyPairGenerator generateur = KeyPairGenerator.getInstance("RSA");
		generateur.initialize(2048);
		KeyPair cles = generateur.generateKeyPair();
		// Une clé RSA de 2048 bits en PKCS#8 est la clé PKCS#1 précédée de 26 octets
		byte[] pkcs1 = java.util.Arrays.copyOfRange(cles.getPrivate().getEncoded(), 26, cles.getPrivate().getEncoded().length);
		String base64 = Base64.getMimeEncoder(64, "\n".getBytes(StandardCharsets.US_ASCII)).encodeToString(pkcs1);
		String pem = "-----BEGIN RSA PRIVATE KEY-----\n" + base64 + "\n-----END RSA PRIVATE KEY-----\n";
		for (String ecrite : new String[] { pem, pem.replace("\n", "\\n"), pem.replace('\n', ' ') }) {
			String[] parties = new VideoJaas(json, "a", "k", ecrite).lien(SALLE, AWA).jeton().split("\\.");
			Signature signature = Signature.getInstance("SHA256withRSA");
			signature.initVerify(cles.getPublic());
			signature.update((parties[0] + "." + parties[1]).getBytes(StandardCharsets.US_ASCII));
			assertThat(signature.verify(Base64.getUrlDecoder().decode(parties[2]))).isTrue();
		}
	}
}
