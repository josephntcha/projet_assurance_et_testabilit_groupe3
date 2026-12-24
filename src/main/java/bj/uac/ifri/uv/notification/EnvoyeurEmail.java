package bj.uac.ifri.uv.notification;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Component;

@Component
public class EnvoyeurEmail implements Notificateur {

	private final JavaMailSender serveur;
	private final String expediteur;

	public EnvoyeurEmail(JavaMailSender serveur, @Value("${uv.expediteur}") String expediteur) {
		this.serveur = serveur;
		this.expediteur = expediteur;
	}

	@Override
	public void envoyer(Message message) {
		SimpleMailMessage email = new SimpleMailMessage();
		email.setFrom(expediteur);
		email.setTo(message.destinataire());
		email.setSubject(message.sujet());
		email.setText(message.texte());
		try {
			serveur.send(email);
		} catch (MailException panne) {
			throw new EchecEnvoi(panne);
		}
	}
}
