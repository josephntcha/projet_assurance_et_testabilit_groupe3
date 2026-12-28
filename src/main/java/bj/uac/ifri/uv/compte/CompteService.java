package bj.uac.ifri.uv.compte;

import java.time.Clock;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Crée les comptes (EF-01, EF-02). */
@ServiceMetier
public class CompteService {

	private final UtilisateurRepository comptes;
	private final MotsDePasse motsDePasse;
	private final Clock horloge;

	public CompteService(UtilisateurRepository comptes, MotsDePasse motsDePasse, Clock horloge) {
		this.comptes = comptes;
		this.motsDePasse = motsDePasse;
		this.horloge = horloge;
	}

	/**
	 * S'inscrire de nouveau avec un email non confirmé rend le même compte. Le dernier nom et le dernier mot de passe saisis
	 * remplacent les anciens, et les liens précédents cessent de valoir : personne ne garde l'accès à un compte ouvert avec
	 * l'email d'un autre.
	 */
	public Utilisateur etudiant(Identite identite, String motDePasse) {
		String hache = motsDePasse.hacher(motDePasse);
		Utilisateur compte = comptes.parEmail(identite.email()).filter(Utilisateur::attendConfirmation)
				.orElseGet(() -> comptes.creer(Utilisateur.etudiant(identite, hache, horloge.instant())));
		compte.reprendreInscription(identite, hache);
		return compte;
	}

	public long enseignant(Identite identite, String motDePasse) {
		return comptes.creer(Utilisateur.enseignant(identite, motsDePasse.hacher(motDePasse), horloge.instant())).id();
	}
}
