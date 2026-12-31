package bj.uac.ifri.uv.video;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.Signature;
import java.util.Base64;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.ssl.pem.PemContent;
import org.springframework.stereotype.Component;

import tools.jackson.databind.json.JsonMapper;

/**
 * Jitsi as a Service (8x8). Signe un jeton par participant : il porte la salle, l'heure d'ouverture et l'heure de
 * fermeture. JaaS applique donc lui aussi RG-26 et RG-27. La clé privée vient de l'environnement, jamais du dépôt.
 */
@Component
@ConditionalOnProperty(name = "uv.video", havingValue = "jaas")
public class VideoJaas implements FournisseurVideo {

	private static final String DOMAINE = "8x8.vc";
	private final JsonMapper json;
	private final String application;
	private final String numeroCle;
	private final String cle;

	public VideoJaas(JsonMapper json, @Value("${uv.jaas.app-id}") String application,
			@Value("${uv.jaas.key-id}") String numeroCle, @Value("${uv.jaas.cle}") String cle) {
		this.json = json;
		this.application = application;
		this.numeroCle = numeroCle;
		this.cle = cle;
	}

	@Override
	public LienVideo lien(Salle salle, Participant participant) {
		try {
			String contenu = partie(Map.of("alg", "RS256", "typ", "JWT", "kid", numeroCle)) + "." + partie(droits(salle, participant));
			Signature signature = Signature.getInstance("SHA256withRSA");
			signature.initSign(clePrivee());
			signature.update(contenu.getBytes(StandardCharsets.US_ASCII));
			return new LienVideo("https://" + DOMAINE + "/" + application + "/external_api.js", DOMAINE,
					application + "/" + salle.nom(), contenu + "." + encoder(signature.sign()));
		} catch (GeneralSecurityException | IllegalArgumentException | IllegalStateException e) {
			throw new VideoIndisponible("La clé JaaS est absente ou illisible", e);
		}
	}

	private Map<String, Object> droits(Salle salle, Participant participant) {
		Map<String, Object> personne = Map.of("id", String.valueOf(participant.id()), "name", participant.nom(),
				"moderator", String.valueOf(participant.anime()));
		Map<String, Object> options = Map.of("livestreaming", "false", "recording", "false", "transcription", "false", "outbound-call", "false");
		return Map.of("aud", "jitsi", "iss", "chat", "sub", application, "room", salle.nom(),
				"nbf", salle.ouverture().getEpochSecond(), "exp", salle.fermeture().getEpochSecond(),
				"context", Map.of("user", personne, "features", options));
	}

	private String partie(Map<String, Object> champs) {
		return encoder(json.writeValueAsBytes(champs));
	}

	/**
	 * Accepte les deux formats courants : « PRIVATE KEY » (openssl) et « RSA PRIVATE KEY » (ssh-keygen, dans l'aide de JaaS).
	 * La clé peut tenir sur une ligne, avec des \\n écrits en toutes lettres. Sans ses lignes BEGIN et END, elle est lue comme
	 * « PRIVATE KEY » : le format de ssh-keygen a donc besoin de sa première ligne.
	 */
	private PrivateKey clePrivee() {
		String type = cle.contains("BEGIN RSA PRIVATE KEY") ? "RSA PRIVATE KEY" : "PRIVATE KEY";
		String base64 = cle.replace("\\n", "").replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", "");
		return PemContent.of("-----BEGIN " + type + "-----\n" + base64 + "\n-----END " + type + "-----").getPrivateKey();
	}

	private static String encoder(byte[] octets) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
	}
}
