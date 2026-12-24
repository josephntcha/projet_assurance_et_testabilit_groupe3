package bj.uac.ifri.uv.compte;

import java.time.Clock;

import org.springframework.context.ApplicationEventPublisher;

import bj.uac.ifri.uv.commun.ServiceMetier;

/** L'administrateur accepte ou refuse une demande. La personne l'apprend par email (EF-03, RG-02). */
@ServiceMetier
public class DecisionService {

	private final DemandeRepository demandes;
	private final UtilisateurRepository comptes;
	private final ApplicationEventPublisher courrier;
	private final Clock horloge;

	public DecisionService(DemandeRepository demandes, UtilisateurRepository comptes, ApplicationEventPublisher courrier, Clock horloge) {
		this.demandes = demandes;
		this.comptes = comptes;
		this.courrier = courrier;
		this.horloge = horloge;
	}

	public void accepter(long demandeId, long administrateurId) {
		DemandeEnseignant demande = demandes.exigerOuverte(demandeId);
		demande.accepter(comptes.getReferenceById(administrateurId), horloge.instant());
		courrier.publishEvent(demande.reponse());
	}

	public void refuser(long demandeId, long administrateurId, String motif) {
		DemandeEnseignant demande = demandes.exigerOuverte(demandeId);
		demande.refuser(motif, comptes.getReferenceById(administrateurId), horloge.instant());
		courrier.publishEvent(demande.reponse());
	}
}
