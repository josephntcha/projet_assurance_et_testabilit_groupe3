package bj.uac.ifri.uv.compte;

import java.time.Clock;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Vérifie que l'email appartient bien à la personne (EF-01). */
@ServiceMetier
public class ConfirmationService {

	private final LiensCompte liens;
	private final MotsDePasse motsDePasse;
	private final ApplicationEventPublisher courrier;
	private final Clock horloge;

	public ConfirmationService(LiensCompte liens, MotsDePasse motsDePasse, ApplicationEventPublisher courrier, Clock horloge) {
		this.liens = liens;
		this.motsDePasse = motsDePasse;
		this.courrier = courrier;
		this.horloge = horloge;
	}

	public void envoyerLien(Utilisateur compte) {
		courrier.publishEvent(liens.confirmation(compte));
	}

	/** Faux si le lien est périmé, déjà utilisé ou faux. */
	public boolean lienValide(String jeton) {
		return liens.aConfirmer(jeton).isPresent();
	}

	/**
	 * Le lien prouve que l'email est à cette personne, le mot de passe prouve que c'est elle qui s'est inscrite : il faut les
	 * deux. Un mauvais mot de passe est refusé sans consommer le lien. Vide si le lien ne vaut plus rien.
	 */
	public Optional<Utilisateur> confirmer(String jeton, String motDePasse) {
		Optional<Utilisateur> compte = liens.aConfirmer(jeton);
		compte.ifPresent(trouve -> {
			motsDePasse.verifier(motDePasse, trouve.motDePasse());
			trouve.confirmerEmail(horloge.instant());
		});
		return compte;
	}
}
