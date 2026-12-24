package bj.uac.ifri.uv.notification;

/** Port vers la messagerie. Les services métier ne savent pas comment le message part. */
public interface Notificateur {

	/** @throws EchecEnvoi si le message n'a pas pu partir */
	void envoyer(Message message);
}
