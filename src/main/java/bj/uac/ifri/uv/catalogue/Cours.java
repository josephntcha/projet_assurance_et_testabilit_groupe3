package bj.uac.ifri.uv.catalogue;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.TEXTE;
import static bj.uac.ifri.uv.commun.RegleNonRespectee.TITRE;
import static bj.uac.ifri.uv.commun.RegleNonRespectee.limite;
import static bj.uac.ifri.uv.commun.RegleNonRespectee.obligatoire;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;

import org.hibernate.annotations.SortNatural;

import bj.uac.ifri.uv.commun.AccesRefuse;
import bj.uac.ifri.uv.commun.RegleNonRespectee;
import bj.uac.ifri.uv.compte.Utilisateur;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

/** Un cours appartient à un seul enseignant (RG-03). Il est visible dès sa publication (RG-04). */
@Entity
public class Cours {

	private static final int ADRESSE = 2000;
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Utilisateur enseignant;
	private String titre;
	private String description;
	private Instant publieLe;
	@ManyToMany
	@JoinTable(name = "prerequis_cours", joinColumns = @JoinColumn(name = "cours_id"),
			inverseJoinColumns = @JoinColumn(name = "requis_id"))
	@OrderBy("titre")
	private List<Cours> prerequis = new ArrayList<>();
	@ElementCollection
	@CollectionTable(name = "prerequis_externe", joinColumns = @JoinColumn(name = "cours_id"))
	@Column(name = "titre")
	@SortNatural
	private Set<String> prerequisExternes = new TreeSet<>();
	@OneToMany(mappedBy = "cours", cascade = CascadeType.ALL, orphanRemoval = true)
	@OrderBy("id")
	private List<Ressource> ressources = new ArrayList<>();

	protected Cours() {
	}

	public Cours(Utilisateur enseignant, String titre, String description) {
		this.enseignant = enseignant;
		decrire(titre, description);
	}

	/** Un brouillon peut rester sans description, un cours publié jamais (EF-05). */
	public final void decrire(String nouveauTitre, String nouvelleDescription) {
		titre = obligatoire(nouveauTitre, "un titre");
		description = estPublie() ? obligatoire(nouvelleDescription, "une description", TEXTE) : limite(nouvelleDescription, TEXTE);
	}

	public void publier(Instant instant) {
		obligatoire(description, "une description", TEXTE);
		if (publieLe == null) {
			publieLe = instant;
		}
	}

	public boolean estPublie() {
		return publieLe != null;
	}

	public boolean appartientA(long enseignantId) {
		return enseignant.id() == enseignantId;
	}

	/** Rend ce cours à son enseignant, et le refuse à toute autre personne (ENF-02). */
	public Cours pour(long enseignantId) {
		if (!appartientA(enseignantId)) {
			throw new AccesRefuse("Ce cours est celui d’un autre enseignant.", "Choisissez un de vos cours.");
		}
		return this;
	}

	/** RG-06. Deux cours qui se demandent l'un l'autre, même par un détour, n'auraient pas de premier cours. */
	public void exiger(Cours requis) {
		refuserSoiMeme(requis == this);
		requis.quiDemande(this).ifPresent(dernier -> {
			String detour = dernier == requis ? "." : ", en passant par " + dernier.titre + ".";
			throw new RegleNonRespectee(requis.titre + " demande déjà ce cours" + detour, "Retirez d’abord ce cours des prérequis de " + dernier.titre + ".");
		});
		if (!prerequis.contains(requis)) {
			prerequis.add(requis);
		}
	}

	private static void refuserSoiMeme(boolean soiMeme) {
		RegleNonRespectee.exiger(!soiMeme, "Un cours ne peut pas être son propre prérequis.", "Choisissez un autre cours.");
	}

	/** Ce cours, ou l'un de ses prérequis de proche en proche, qui demande directement le cours cherché. Chacun n'est visité qu'une fois. */
	private Optional<Cours> quiDemande(Cours cherche) {
		Set<Cours> vus = new HashSet<>();
		Deque<Cours> aVisiter = new ArrayDeque<>(List.of(this));
		while (!aVisiter.isEmpty()) {
			Cours suivant = aVisiter.pop();
			if (suivant.prerequis.contains(cherche)) {
				return Optional.of(suivant);
			}
			if (vus.add(suivant)) {
				aVisiter.addAll(suivant.prerequis());
			}
		}
		return Optional.empty();
	}

	/** RG-06 : un cours absent de la plateforme n'est qu'un titre. */
	public void exigerExterne(String titreExterne) {
		String propre = obligatoire(titreExterne, "le titre du prérequis");
		refuserSoiMeme(propre.equalsIgnoreCase(titre));
		prerequisExternes.add(propre);
	}

	public void retirerPrerequis(String titreRequis) {
		prerequis.removeIf(requis -> requis.titre.equals(titreRequis));
		prerequisExternes.remove(titreRequis);
	}

	/** Un PDF n'a pas d'adresse : il est rangé sous son numéro (RG-05). */
	public Ressource ajouterPdf(String titrePdf) {
		return ajouter(limite(titrePdf, TITRE), null);
	}

	public Ressource ajouterLien(String titreLien, String url) {
		RegleNonRespectee.exiger(url.length() <= ADRESSE && Ressource.sOuvre(url.strip()), "Cette adresse n’est pas acceptée.", "Collez un lien complet qui commence par https://");
		return ajouter(obligatoire(titreLien, "un titre pour ce lien"), url.strip());
	}

	private Ressource ajouter(String titreRessource, String url) {
		Ressource ressource = new Ressource(this, titreRessource, url);
		ressources.add(ressource);
		return ressource;
	}

	public void retirerRessource(long ressourceId) {
		ressources.removeIf(ressource -> ressource.id() == ressourceId);
	}

	public Long id() {
		return id;
	}

	public Utilisateur enseignant() {
		return enseignant;
	}

	public String titre() {
		return titre;
	}

	public String description() {
		return description;
	}

	public List<Cours> prerequis() {
		return prerequis;
	}

	public Set<String> prerequisExternes() {
		return prerequisExternes;
	}

	public List<Ressource> ressources() {
		return ressources;
	}
}
