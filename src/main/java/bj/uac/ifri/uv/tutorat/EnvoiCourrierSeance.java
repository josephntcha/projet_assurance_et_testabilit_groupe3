package bj.uac.ifri.uv.tutorat;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

import bj.uac.ifri.uv.commun.Dates;
import bj.uac.ifri.uv.notification.EchecEnvoi;
import bj.uac.ifri.uv.notification.Expedition;
import bj.uac.ifri.uv.notification.Message;

/** Écrit les emails des séances. Une réservation part après validation en base, un rappel tout de suite. */
@Component
public class EnvoiCourrierSeance {

	private final Expedition expedition;
	private final String adresse;

	public EnvoiCourrierSeance(Expedition expedition, @Value("${uv.adresse}") String adresse) {
		this.expedition = expedition;
		this.adresse = adresse;
	}

	@TransactionalEventListener
	void envoyer(CourrierSeance courrier) {
		messages(courrier).forEach(expedition::tenter);
	}

	private List<Message> messages(CourrierSeance courrier) {
		Seance s = courrier.seance();
		return switch (courrier.motif()) {
			case RESERVEE -> List.of(
					message(s.emailEtudiant(), "Séance réservée : " + s.cours(), "Votre séance est réservée avec " + s.enseignant() + ".\n" + rendezVous(s)
							+ "\n\nAnnulation gratuite jusqu’à 2 heures avant. Après, vous perdez 12 points.\n" + adresse + "/seances"),
					message(s.emailEnseignant(), "Nouvelle séance : " + s.cours(), s.etudiant() + " a réservé une séance avec vous.\n" + rendezVous(s) + "\n\n" + adresse + "/seances"));
			case ANNULEE_PAR_ETUDIANT -> List.of(message(s.emailEnseignant(), "Séance annulée : " + s.cours(),
					s.etudiant() + " a annulé la séance du " + Dates.quand(s.debut()) + ". Le créneau est de nouveau libre."));
			case ANNULEE_PAR_ENSEIGNANT -> List.of(message(s.emailEtudiant(), "Séance annulée : " + s.cours(),
					s.enseignant() + " a annulé la séance du " + Dates.quand(s.debut())
							+ ". Vous ne perdez aucun point. Choisissez un autre créneau :\n" + adresse + "/cours/" + s.coursId() + "/creneaux"));
		};
	}

	/** Envoie le rappel aux deux participants. Échoue seulement si aucun des deux emails n'est parti. */
	public void rappeler(Seance seance, int delaiMinutes) {
		if (rappels(seance, delaiMinutes).stream().filter(expedition::tenter).count() == 0) {
			throw new EchecEnvoi("Aucun email de rappel n'est parti");
		}
	}

	private List<Message> rappels(Seance s, int delaiMinutes) {
		String sujet = "Rappel : séance dans " + (delaiMinutes == 60 ? "1 heure" : delaiMinutes + " minutes");
		String salle = "\n\nLa salle ouvre 15 minutes avant :\n" + adresse + "/seances/" + s.reservationId() + "/salle";
		return List.of(message(s.emailEtudiant(), sujet, "Séance avec " + s.enseignant() + ".\n" + rendezVous(s) + salle),
				message(s.emailEnseignant(), sujet, "Séance avec " + s.etudiant() + ".\n" + rendezVous(s) + salle));
	}

	private static String rendezVous(Seance s) {
		return s.cours() + ", " + Dates.jourComplet(Dates.jour(s.debut())) + ", de " + Dates.heure(s.debut()) + " à " + Dates.heure(s.fin())
				+ " (heure du Bénin)";
	}

	private static Message message(String email, String sujet, String texte) {
		return new Message(email, sujet, "Bonjour,\n\n" + texte + "\n\nUniversité virtuelle");
	}
}
