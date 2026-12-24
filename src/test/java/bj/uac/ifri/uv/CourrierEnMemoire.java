package bj.uac.ifri.uv;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.mail.MailSendException;

import bj.uac.ifri.uv.notification.EchecEnvoi;
import bj.uac.ifri.uv.notification.Message;
import bj.uac.ifri.uv.notification.Notificateur;

/** Garde les emails au lieu de les envoyer. Peut simuler une panne du serveur. */
public class CourrierEnMemoire implements Notificateur {

	private final List<Message> messages = new CopyOnWriteArrayList<>();
	private volatile boolean enPanne;
	private volatile String refuse;

	@Override
	public void envoyer(Message message) {
		if (enPanne || message.destinataire().equals(refuse)) {
			throw new EchecEnvoi(new MailSendException("envoi refusé"));
		}
		messages.add(message);
	}

	public void vider(boolean panne) {
		messages.clear();
		enPanne = panne;
		refuse = null;
	}

	/** Le serveur marche, mais il refuse l'adresse de cette personne. */
	public void refuser(String personne) {
		refuse = personne + "@exemple.bj";
	}

	public List<Message> recus() {
		return List.copyOf(messages);
	}

	public List<Message> de(String personne) {
		return messages.stream().filter(message -> message.destinataire().equals(personne + "@exemple.bj")).toList();
	}

	/** Le jeton du dernier lien envoyé à cette personne. */
	public String dernierJeton(String personne) {
		return de(personne).getLast().texte().replaceAll("(?s).*jeton=(\\S+).*", "$1");
	}
}
