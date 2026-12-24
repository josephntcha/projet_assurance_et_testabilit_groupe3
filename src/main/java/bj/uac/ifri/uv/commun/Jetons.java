package bj.uac.ifri.uv.commun;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.OptionalLong;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Signe les liens envoyés par email. Aucun jeton n'est stocké : la signature porte sur un « sel » lu en base
 * (l'ancien mot de passe haché, par exemple). Le jeton cesse donc de valoir dès que ce sel change (RG-35).
 */
@Component
public class Jetons {

	private final Clock horloge;
	private final byte[] secret;

	public Jetons(Clock horloge, @Value("${uv.secret-jeton:}") String secret) {
		this.horloge = horloge;
		this.secret = secret.isBlank() ? secretAleatoire() : secret.getBytes(StandardCharsets.UTF_8);
	}

	public String signer(String usage, long id, String sel, Duration duree) {
		String contenu = usage + "|" + id + "|" + horloge.instant().plus(duree).toEpochMilli();
		return encoder(contenu.getBytes(StandardCharsets.UTF_8)) + "." + encoder(signature(contenu, sel));
	}

	/** Lit le numéro du compte, sans rien garantir : il faut ensuite appeler {@link #estValide}. */
	public OptionalLong compte(String jeton) {
		String[] champs = champs(jeton);
		return champs.length == 3 ? OptionalLong.of(Long.parseLong(champs[1])) : OptionalLong.empty();
	}

	public boolean estValide(String jeton, String usage, String sel) {
		String[] champs = champs(jeton);
		if (champs.length != 3 || !champs[0].equals(usage)) {
			return false;
		}
		byte[] recue = Base64.getUrlDecoder().decode(jeton.substring(jeton.indexOf('.') + 1));
		boolean authentique = MessageDigest.isEqual(recue, signature(String.join("|", champs), sel));
		return authentique && !horloge.instant().isAfter(Instant.ofEpochMilli(Long.parseLong(champs[2])));
	}

	/** Un jeton mal formé donne un tableau vide, jamais une erreur. */
	private static String[] champs(String jeton) {
		if (jeton == null || !jeton.matches("[A-Za-z0-9_-]+\\.[A-Za-z0-9_-]{43}")) {
			return new String[0];
		}
		try {
			String contenu = new String(Base64.getUrlDecoder().decode(jeton.substring(0, jeton.indexOf('.'))), StandardCharsets.UTF_8);
			return contenu.matches("[a-z-]+\\|\\d{1,18}\\|\\d{1,18}") ? contenu.split("\\|") : new String[0];
		} catch (IllegalArgumentException malForme) {
			return new String[0];
		}
	}

	private byte[] signature(String contenu, String sel) {
		try {
			Mac mac = Mac.getInstance("HmacSHA256");
			mac.init(new SecretKeySpec(secret, "HmacSHA256"));
			return mac.doFinal((contenu + "|" + sel).getBytes(StandardCharsets.UTF_8));
		} catch (GeneralSecurityException e) {
			throw new IllegalStateException(e);
		}
	}

	private static String encoder(byte[] octets) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(octets);
	}

	private static byte[] secretAleatoire() {
		LoggerFactory.getLogger(Jetons.class).warn("UV_SECRET_JETON est vide : un secret aléatoire est utilisé. "
				+ "Les liens déjà envoyés par email cesseront de fonctionner au prochain redémarrage.");
		byte[] octets = new byte[32];
		new SecureRandom().nextBytes(octets);
		return octets;
	}
}
