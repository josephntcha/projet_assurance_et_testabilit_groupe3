package bj.uac.ifri.uv.compte;

import java.time.Clock;
import java.util.Optional;

import org.springframework.context.ApplicationEventPublisher;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Vérifie que l'email appartient bien à la personne (EF-01). */
@ServiceMetier
public class ConfirmationService {

	private final LiensCompte liens;
	private final ApplicationEventPublisher courrier;
	private final Clock horloge;

	public ConfirmationService(LiensCompte liens, ApplicationEventPublisher courrier, Clock horloge) {
		this.liens = liens;
		this.courrier = courrier;
		this.horloge = horloge;
	}

	public void envoyerLien(Utilisateur compte) {
		courrier.publishEvent(liens.confirmation(compte));
	}

	/** Le lien ne sert qu'une fois. Vide s'il est périmé, déjà utilisé ou faux. */
	public Optional<CompteConnecte> confirmer(String jeton) {
		Optional<Utilisateur> compte = liens.aConfirmer(jeton);
		compte.ifPresent(trouve -> trouve.confirmerEmail(horloge.instant()));
		return compte.map(CompteConnecte::de);
	}
}
