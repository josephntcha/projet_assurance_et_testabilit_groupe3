package bj.uac.ifri.uv.compte;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

/** Une demande de compte enseignant. Une demande refusée reste en base, avec son motif (RG-02). */
@Entity
public class DemandeEnseignant {

	public enum Decision {
		ACCEPTEE, REFUSEE
	}

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Utilisateur enseignant;
	private Instant deposeeLe;
	@Enumerated(EnumType.STRING)
	private Decision decision;
	private String motif;
	private Instant decideeLe;
	@ManyToOne(fetch = FetchType.LAZY)
	private Utilisateur administrateur;
	@OneToMany(mappedBy = "demande", cascade = CascadeType.ALL)
	@OrderBy("id")
	private List<Document> documents = new ArrayList<>();

	protected DemandeEnseignant() {
	}

	public DemandeEnseignant(Utilisateur enseignant, Instant deposeeLe) {
		this.enseignant = enseignant;
		this.deposeeLe = deposeeLe;
	}

	public Document joindre(String nomFichier) {
		Document document = new Document(this, nomFichier);
		documents.add(document);
		return document;
	}

	public void accepter(Utilisateur parAdministrateur, Instant instant) {
		decider(Decision.ACCEPTEE, null, parAdministrateur, instant);
	}

	public void refuser(String motifDuRefus, Utilisateur parAdministrateur, Instant instant) {
		exiger(!motifDuRefus.isBlank(), "Écrivez un motif pour envoyer le refus.", "La personne le lira dans son email.");
		decider(Decision.REFUSEE, motifDuRefus.strip(), parAdministrateur, instant);
	}

	private void decider(Decision choix, String raison, Utilisateur parAdministrateur, Instant instant) {
		decision = choix;
		motif = raison;
		administrateur = parAdministrateur;
		decideeLe = instant;
	}

	/** L'email qui annonce la décision. */
	public CourrierCompte reponse() {
		return new CourrierCompte(estAcceptee() ? CourrierCompte.Objet.DEMANDE_ACCEPTEE : CourrierCompte.Objet.DEMANDE_REFUSEE,
				enseignant.email(), enseignant.prenom(), motif);
	}

	/** Où ranger chaque diplôme, dans l'ordre du dépôt. */
	public List<String> chemins() {
		return documents.stream().map(Document::chemin).toList();
	}

	public boolean estOuverte() {
		return decision == null;
	}

	public boolean estAcceptee() {
		return decision == Decision.ACCEPTEE;
	}

	public Long id() {
		return id;
	}

	public Utilisateur enseignant() {
		return enseignant;
	}

	public Instant deposeeLe() {
		return deposeeLe;
	}

	public String motif() {
		return motif;
	}

	public Instant decideeLe() {
		return decideeLe;
	}

	public List<Document> documents() {
		return documents;
	}
}
