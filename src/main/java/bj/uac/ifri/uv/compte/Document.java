package bj.uac.ifri.uv.compte;

import bj.uac.ifri.uv.commun.AccesRefuse;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.EntityListeners;

/** Un diplôme ou une certification joint à une demande. */
@Entity
@EntityListeners(MenageDiplomes.class)
public class Document {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private DemandeEnseignant demande;
	private String nomFichier;

	protected Document() {
	}

	Document(DemandeEnseignant demande, String nomFichier) {
		this.demande = demande;
		this.nomFichier = nomFichier;
	}

	/** ENF-04 : seul l'enseignant concerné le voit, avec l'administrateur. */
	public Document pour(CompteConnecte personne) {
		if (!personne.estAdministrateur() && demande.enseignant().id() != personne.id()) {
			throw new AccesRefuse("Ce diplôme est confidentiel.", "Seuls son propriétaire et l’administrateur peuvent l’ouvrir.");
		}
		return this;
	}

	/** Le chemin se déduit du numéro : il n'est pas stocké. */
	public String chemin() {
		return "diplomes/" + id + ".pdf";
	}

	public Long id() {
		return id;
	}

	public String nomFichier() {
		return nomFichier;
	}
}
