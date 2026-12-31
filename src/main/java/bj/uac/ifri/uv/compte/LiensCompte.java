package bj.uac.ifri.uv.compte;

import java.time.Duration;
import java.util.Optional;

import org.springframework.stereotype.Component;

import bj.uac.ifri.uv.commun.Jetons;

/**
 * Les liens envoyés par email. La signature dépend du mot de passe actuel : dès qu'il change, les liens déjà envoyés
 * ne valent plus rien. Rien n'est stocké.
 */
@Component
public class LiensCompte {

	private static final String CONFIRMATION = "confirmation";
	private static final String MOT_DE_PASSE = "mot-de-passe";
	private final UtilisateurRepository comptes;
	private final Jetons jetons;

	public LiensCompte(UtilisateurRepository comptes, Jetons jetons) {
		this.comptes = comptes;
		this.jetons = jetons;
	}

	/** L'email qui confirme l'adresse, avec un lien de 24 heures (EF-01). */
	public CourrierCompte confirmation(Utilisateur compte) {
		return new CourrierCompte(CourrierCompte.Objet.CONFIRMATION, compte.email(), compte.prenom(),
				jetons.signer(CONFIRMATION, compte.id(), compte.motDePasse(), Duration.ofHours(24)));
	}

	/** L'email du mot de passe oublié, avec un lien de 30 minutes (RG-35). */
	public CourrierCompte motDePasse(Utilisateur compte) {
		return new CourrierCompte(CourrierCompte.Objet.MOT_DE_PASSE, compte.email(), compte.prenom(),
				jetons.signer(MOT_DE_PASSE, compte.id(), compte.motDePasse(), Duration.ofMinutes(30)));
	}

	/** Vide si le lien est périmé, faux, prévu pour un autre usage, ou si l'email est déjà confirmé. */
	public Optional<Utilisateur> aConfirmer(String jeton) {
		return compte(CONFIRMATION, jeton).filter(trouve -> !trouve.emailConfirme());
	}

	/** Vide si le lien est périmé, faux, ou prévu pour un autre usage. */
	public Optional<Utilisateur> pourMotDePasse(String jeton) {
		return compte(MOT_DE_PASSE, jeton);
	}

	/**
	 * Le compte est verrouillé avant tout contrôle. Une inscription, une confirmation ou un changement de mot de passe en
	 * cours se termine donc d'abord, et le lien est comparé au mot de passe qui en résulte (RG-35).
	 */
	private Optional<Utilisateur> compte(String usage, String jeton) {
		return jetons.compte(jeton).stream().boxed().findFirst().map(comptes::verrouiller)
				.filter(trouve -> jetons.estValide(jeton, usage, trouve.motDePasse()));
	}
}
