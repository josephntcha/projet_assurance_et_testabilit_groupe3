package bj.uac.ifri.uv.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.mail.autoconfigure.MailSenderAutoConfiguration;
import org.springframework.boot.test.context.ConfigDataApplicationContextInitializer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.mail.javamail.JavaMailSender;

/** Les réglages d'email du fichier application.properties, face à un serveur qui ne propose aucun chiffrement. */
class EnvoyeurEmailTest {

	private static final Message MESSAGE = new Message("awa@exemple.bj", "Essai", "Bonjour");
	private final List<String> recues = new CopyOnWriteArrayList<>();
	private ServerSocket serveur;

	@BeforeEach
	void demarrer() throws IOException {
		serveur = new ServerSocket(0);
		Thread.ofVirtual().start(() -> {
			while (!serveur.isClosed()) {
				try (Socket client = serveur.accept()) {
					repondre(client);
				} catch (IOException fin) {
					return;
				}
			}
		});
	}

	@AfterEach
	void arreter() throws IOException {
		serveur.close();
	}

	/** Un serveur SMTP réduit au strict nécessaire. Il ne propose pas STARTTLS. */
	private void repondre(Socket client) throws IOException {
		var lecture = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
		dire(client, "220 essai");
		boolean contenu = false;
		for (String ligne = lecture.readLine(); ligne != null; ligne = lecture.readLine()) {
			recues.add(ligne);
			if (contenu && !ligne.equals(".")) {
				continue;
			}
			contenu = ligne.equals("DATA");
			dire(client, contenu ? "354 continuez" : ligne.equals("QUIT") ? "221 fin" : "250 ok");
			if (ligne.equals("QUIT")) {
				return;
			}
		}
	}

	private static void dire(Socket client, String reponse) throws IOException {
		client.getOutputStream().write((reponse + "\r\n").getBytes(StandardCharsets.UTF_8));
	}

	private ApplicationContextRunner reglages(String chiffrement) {
		return new ApplicationContextRunner().withInitializer(new ConfigDataApplicationContextInitializer())
				.withConfiguration(AutoConfigurations.of(MailSenderAutoConfiguration.class))
				.withSystemProperties("UV_EMAIL_HOTE=localhost", "UV_EMAIL_PORT=" + serveur.getLocalPort(), "UV_EMAIL_STARTTLS=" + chiffrement);
	}

	@Test
	@DisplayName("ENF-03 : avec un vrai serveur d’emails, rien ne part si la connexion ne peut pas être chiffrée")
	void chiffrementExige() {
		reglages("true").run(contexte -> assertThatThrownBy(
				() -> new EnvoyeurEmail(contexte.getBean(JavaMailSender.class), "uv@exemple.bj").envoyer(MESSAGE)).isInstanceOf(EchecEnvoi.class));
		assertThat(recues).noneMatch(ligne -> ligne.startsWith("MAIL FROM"));
	}

	@Test
	@DisplayName("ENF-03 : la boîte de démonstration, sans chiffrement, reçoit les emails")
	void demonstration() {
		reglages("").run(contexte -> new EnvoyeurEmail(contexte.getBean(JavaMailSender.class), "uv@exemple.bj").envoyer(MESSAGE));
		assertThat(recues).contains("MAIL FROM:<uv@exemple.bj>", "Bonjour");
	}
}
