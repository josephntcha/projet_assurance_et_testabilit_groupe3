package bj.uac.ifri.uv.compte;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public class Utilisateur {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String email;
	private String motDePasse;
	private String prenom;
	private String nom;
	@Enumerated(EnumType.STRING)
	private Role role;
	private Instant emailConfirmeLe;
	private Instant creeLe;
	@OneToMany(mappedBy = "enseignant")
	@OrderBy("deposeeLe, id")
	private List<DemandeEnseignant> demandes = new ArrayList<>();

	protected Utilisateur() {
	}

	private Utilisateur(Role role, Identite identite, String motDePasseHache, Instant creeLe) {
		this.role = role;
		this.email = identite.email();
		this.prenom = identite.prenom();
		this.nom = identite.nom();
		this.motDePasse = motDePasseHache;
		this.creeLe = creeLe;
	}

	public static Utilisateur etudiant(Identite identite, String motDePasseHache, Instant creeLe) {
		return new Utilisateur(Role.ETUDIANT, identite, motDePasseHache, creeLe);
	}

	public static Utilisateur enseignant(Identite identite, String motDePasseHache, Instant creeLe) {
		return new Utilisateur(Role.ENSEIGNANT, identite, motDePasseHache, creeLe);
	}

	/** Une nouvelle demande est possible après un refus, jamais pendant l'étude ni après une acceptation (RG-02). */
	public DemandeEnseignant demander(List<String> diplomes, Instant instant) {
		exiger(!diplomes.isEmpty(), "Il manque vos diplômes.", "Joignez au moins un fichier PDF.");
		exiger(demandes.stream().noneMatch(demande -> demande.estOuverte() || demande.estAcceptee()),
				"Vous avez déjà une demande à l’étude ou acceptée.", "Attendez la réponse de l’administrateur.");
		DemandeEnseignant demande = new DemandeEnseignant(this, instant);
		diplomes.forEach(demande::joindre);
		demandes.add(demande);
		return demande;
	}

	public void confirmerEmail(Instant instant) {
		emailConfirmeLe = instant;
	}

	public void changerMotDePasse(String motDePasseHache) {
		motDePasse = motDePasseHache;
	}

	/** S'inscrire de nouveau avant d'avoir confirmé : la dernière saisie remplace la première. */
	public void reprendreInscription(Identite identite, String motDePasseHache) {
		prenom = identite.prenom();
		nom = identite.nom();
		motDePasse = motDePasseHache;
	}

	/** RG-01 : ce droit se lit dans les demandes, il n'est pas recopié sur le compte. */
	public boolean peutPublier() {
		return demandes.stream().anyMatch(DemandeEnseignant::estAcceptee);
	}

	/** Seul l'étudiant doit confirmer son email avant de se connecter (EF-01). */
	public boolean peutSeConnecter() {
		return role != Role.ETUDIANT || emailConfirmeLe != null;
	}

	/** Un étudiant inscrit qui n'a pas encore ouvert le lien reçu par email. */
	public boolean attendConfirmation() {
		return role == Role.ETUDIANT && !emailConfirme();
	}

	public boolean emailConfirme() {
		return emailConfirmeLe != null;
	}

	public Long id() {
		return id;
	}

	public String email() {
		return email;
	}

	public String motDePasse() {
		return motDePasse;
	}

	public String prenom() {
		return prenom;
	}

	public String nomComplet() {
		return prenom + " " + nom;
	}

	public Role role() {
		return role;
	}

	public List<DemandeEnseignant> demandes() {
		return demandes;
	}
}
