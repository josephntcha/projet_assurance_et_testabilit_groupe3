package bj.uac.ifri.uv.compte;

import java.nio.charset.StandardCharsets;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Contrôle la longueur d'un mot de passe, puis le hache avec BCrypt (ENF-01). */
@Component
public class MotsDePasse {

	private static final int MINIMUM = 12;
	/** Limite de BCrypt : au-delà, la fin du mot de passe ne compterait pas. */
	private static final int MAXIMUM_OCTETS = 72;
	private final PasswordEncoder hachage;

	public MotsDePasse(PasswordEncoder hachage) {
		this.hachage = hachage;
	}

	public String hacher(String motDePasse) {
		int manque = MINIMUM - motDePasse.length();
		if (manque > 0) {
			throw new RegleNonRespectee("Il manque " + manque + (manque > 1 ? " caractères" : " caractère") + " au mot de passe.",
					"12 caractères au minimum. Une phrase courte convient très bien.");
		}
		if (motDePasse.getBytes(StandardCharsets.UTF_8).length > MAXIMUM_OCTETS) {
			throw new RegleNonRespectee("Ce mot de passe est trop long.", "Choisissez une phrase de 70 caractères au maximum.");
		}
		return hachage.encode(motDePasse);
	}
}
