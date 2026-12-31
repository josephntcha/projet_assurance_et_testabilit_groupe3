package bj.uac.ifri.uv.compte;

import java.util.concurrent.Executor;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import bj.uac.ifri.uv.notification.Expedition;
import bj.uac.ifri.uv.notification.Message;

/** Écrit les emails du compte, et les envoie une fois la transaction validée en base. */
@Component
public class EnvoiCourrierCompte {

	private final Expedition expedition;
	private final String adresse;
	private final Executor arrierePlan;

	public EnvoiCourrierCompte(Expedition expedition, @Value("${uv.adresse}") String adresse,
			@Qualifier("applicationTaskExecutor") Executor arrierePlan) {
		this.expedition = expedition;
		this.adresse = adresse;
		this.arrierePlan = arrierePlan;
	}

	@TransactionalEventListener
	void envoyer(CourrierCompte courrier) {
		Message message = switch (courrier.objet()) {
			case CONFIRMATION -> message(courrier, "Confirmez votre compte",
					"Ouvrez ce lien, puis saisissez le mot de passe choisi à l’inscription. Il est valable 24 heures :\n"
							+ adresse + "/confirmation?jeton=" + courrier.detail()
							+ "\n\nVous n’avez rien demandé ? Ignorez cet email : le lien seul n’active pas le compte.");
			case MOT_DE_PASSE -> message(courrier, "Choisissez un nouveau mot de passe",
					"Ouvrez ce lien pour changer votre mot de passe. Il est valable 30 minutes et ne sert qu’une fois :\n"
							+ adresse + "/mot-de-passe/nouveau?jeton=" + courrier.detail()
							+ "\n\nVous n’avez rien demandé ? Ignorez cet email : votre mot de passe ne change pas.");
			case DEMANDE_ACCEPTEE -> message(courrier, "Votre compte enseignant est validé",
					"Vous pouvez maintenant publier vos cours et vos disponibilités :\n" + adresse + "/connexion");
			case DEMANDE_REFUSEE -> message(courrier, "Votre demande de compte enseignant est refusée", "Motif du refus : " + courrier.detail()
					+ "\n\nVous pouvez déposer une nouvelle demande avec de nouveaux documents :\n" + adresse + "/enseignant/demande");
		};
		if (courrier.objet() == CourrierCompte.Objet.MOT_DE_PASSE) {
			arrierePlan.execute(() -> expedition.tenter(message)); // la durée de la page ne dit pas si l'email est connu (EF-23)
		} else {
			expedition.tenter(message);
		}
	}

	private static Message message(CourrierCompte courrier, String sujet, String texte) {
		return new Message(courrier.email(), sujet, "Bonjour " + courrier.prenom() + ",\n\n" + texte + "\n\nUniversité virtuelle");
	}
}
