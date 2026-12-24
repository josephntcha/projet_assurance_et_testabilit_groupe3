package bj.uac.ifri.uv.commun;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import bj.uac.ifri.uv.HorlogeReglable;

class JetonsTest {

	private static final Duration DEMI_HEURE = Duration.ofMinutes(30);
	private final HorlogeReglable horloge = new HorlogeReglable();
	private final Jetons jetons = new Jetons(horloge, "un-secret-pour-les-tests");

	@BeforeEach
	void heure() {
		horloge.regler("2027-01-11T09:00");
	}

	@Test
	@DisplayName("CT-11 : un lien de 30 minutes marche à 29 min 59 s, plus à 30 min 01 s")
	void duree() {
		String jeton = jetons.signer("mot-de-passe", 7, "sel", DEMI_HEURE);
		horloge.regler("2027-01-11T09:29:59");
		assertThat(jetons.estValide(jeton, "mot-de-passe", "sel")).isTrue();
		horloge.regler("2027-01-11T09:30:01");
		assertThat(jetons.estValide(jeton, "mot-de-passe", "sel")).isFalse();
	}

	@Test
	@DisplayName("RG-35 : le lien cesse de valoir quand le mot de passe change")
	void sel() {
		String jeton = jetons.signer("mot-de-passe", 7, "ancien", DEMI_HEURE);
		assertThat(jetons.compte(jeton)).hasValue(7);
		assertThat(jetons.estValide(jeton, "mot-de-passe", "nouveau")).isFalse();
		assertThat(jetons.estValide(jeton, "confirmation", "ancien")).as("un lien ne sert qu’à son usage").isFalse();
	}

	@Test
	@DisplayName("ENF-03 : un lien falsifié est refusé sans erreur")
	void falsifie() {
		String jeton = jetons.signer("mot-de-passe", 7, "sel", DEMI_HEURE);
		String signature = jeton.substring(jeton.indexOf('.'));
		String autreCompte = java.util.Base64.getUrlEncoder().withoutPadding().encodeToString("mot-de-passe|8|99999999999999".getBytes());
		for (String faux : new String[] { null, "", "x", "a.b", "...." + signature, "abc" + signature, autreCompte + signature }) {
			assertThat(jetons.estValide(faux, "mot-de-passe", "sel")).as("jeton %s", faux).isFalse();
		}
		assertThat(jetons.compte("abc" + signature)).isEmpty();
		assertThat(new Jetons(horloge, "").estValide(jeton, "mot-de-passe", "sel")).as("un autre secret").isFalse();
	}
}
