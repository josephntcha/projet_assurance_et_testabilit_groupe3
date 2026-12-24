package bj.uac.ifri.uv.compte;

import org.springframework.context.ApplicationEventPublisher;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** Envoie le lien du mot de passe oublié (EF-23). */
@ServiceMetier
public class OubliMotDePasse {

	private final UtilisateurRepository comptes;
	private final LiensCompte liens;
	private final ApplicationEventPublisher courrier;

	public OubliMotDePasse(UtilisateurRepository comptes, LiensCompte liens, ApplicationEventPublisher courrier) {
		this.comptes = comptes;
		this.liens = liens;
		this.courrier = courrier;
	}

	/** Ne dit jamais si l'email est connu : la page affiche le même message dans tous les cas. */
	public void demanderLien(String email) {
		comptes.parEmail(email.strip()).ifPresent(compte -> courrier.publishEvent(liens.motDePasse(compte)));
	}
}
