package bj.uac.ifri.uv.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import bj.uac.ifri.uv.commun.ConfigurationCommune;

/** Envoie un email sans jamais faire échouer l'action déjà enregistrée : une panne donne seulement un avis (EQ-06). */
@Component
public class Expedition {

	private static final Logger JOURNAL = LoggerFactory.getLogger(Expedition.class);
	private final Notificateur notificateur;

	public Expedition(Notificateur notificateur) {
		this.notificateur = notificateur;
	}

	/** @return vrai si le message est parti */
	public boolean tenter(Message message) {
		try {
			notificateur.envoyer(message);
			return true;
		} catch (EchecEnvoi panne) {
			JOURNAL.warn("Email « {} » non parti : {}", message.sujet(), panne.getCause().getMessage());
			RequestAttributes requete = RequestContextHolder.getRequestAttributes();
			if (requete != null) {
				requete.setAttribute(ConfigurationCommune.EMAIL_NON_PARTI, true, RequestAttributes.SCOPE_REQUEST);
			}
			return false;
		}
	}
}
