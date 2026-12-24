package bj.uac.ifri.uv.video;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
		} catch (GeneralSecurityException | IllegalArgumentException e) {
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

	/** Accepte la clé PKCS#8 avec ou sans ses lignes BEGIN et END, et avec des \n écrits en toutes lettres. */
	private PrivateKey clePrivee() throws GeneralSecurityException {
		String base64 = cle.replace("\\n", "").replaceAll("-----[A-Z ]+-----", "").replaceAll("\\s", "");
		return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(Base64.getDecoder().decode(base64)));
	}

	private static String encoder(byte[] octets) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
	}
}
