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
		return comptes.inscrire(Utilisateur.etudiant(identite, hache, horloge.instant()));
	}

	/** Même règle pour un enseignant : sa demande n'est montrée qu'après la confirmation de l'email (RG-41). */
	public Utilisateur enseignant(Identite identite, String motDePasse) {
		String hache = motsDePasse.hacher(motDePasse);
		return comptes.inscrire(Utilisateur.enseignant(identite, hache, horloge.instant()));
	}
}
