package bj.uac.ifri.uv.compte;

import java.time.Clock;

import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.commun.ServiceMetier;

/** Change un mot de passe oublié (EF-23, RG-35). Le lien devient alors inutilisable : il ne sert qu'une fois. */
@ServiceMetier
public class MotDePasseService {

	private final LiensCompte liens;
	private final MotsDePasse motsDePasse;
	private final Clock horloge;

	public MotDePasseService(LiensCompte liens, MotsDePasse motsDePasse, Clock horloge) {
		this.liens = liens;
		this.motsDePasse = motsDePasse;
		this.horloge = horloge;
	}

	public boolean lienValide(String jeton) {
		return liens.pourMotDePasse(jeton).isPresent();
	}

	public void changer(String jeton, String nouveauMotDePasse) {
		Utilisateur compte = liens.pourMotDePasse(jeton).orElseThrow(() -> new RegleNonRespectee("Ce lien ne fonctionne plus.",
				"Demandez-en un nouveau."));
		compte.reinitialiser(motsDePasse.hacher(nouveauMotDePasse), horloge.instant());
	}
}
