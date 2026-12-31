package bj.uac.ifri.uv.compte;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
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
	@OneToMany(mappedBy = "enseignant", cascade = CascadeType.REMOVE, orphanRemoval = true)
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

	/**
	 * Le lien reçu par email prouve aussi que l'adresse est à cette personne (RG-35). Une demande se dépose après la
	 * confirmation, mais l'inscription l'a permis avant : celle-là disparaît, rien ne prouve qui l'a envoyée (RG-41).
	 */
	public void reinitialiser(String motDePasseHache, Instant instant) {
		motDePasse = motDePasseHache;
		if (emailConfirmeLe == null) {
			confirmerEmail(instant);
			demandes.clear();
		}
	}

	/**
	 * S'inscrire de nouveau avant d'avoir confirmé : la dernière saisie remplace la première, rôle compris. Une demande
	 * déposée avant la confirmation disparaît, comme dans {@link #reinitialiser} (RG-41).
	 */
	public void reprendreInscription(Utilisateur nouveau) {
		role = nouveau.role;
		prenom = nouveau.prenom;
		nom = nouveau.nom;
		motDePasse = nouveau.motDePasse;
		demandes.clear();
	}

	/** RG-01 : ce droit se lit dans les demandes, il n'est pas recopié sur le compte. */
	public boolean peutPublier() {
		return demandes.stream().anyMatch(DemandeEnseignant::estAcceptee);
	}

	/** Il faut ouvrir le lien reçu par email avant de se connecter (EF-01), pour un enseignant aussi (RG-41). */
	public boolean peutSeConnecter() {
		return emailConfirme();
	}

	/** Une inscription que l'on peut encore reprendre. Jamais celle d'un administrateur : il perdrait son rôle. */
	public boolean attendConfirmation() {
		return !emailConfirme() && role != Role.ADMINISTRATEUR;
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
