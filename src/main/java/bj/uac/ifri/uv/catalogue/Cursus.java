package bj.uac.ifri.uv.catalogue;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;
import static bj.uac.ifri.uv.commun.RegleNonRespectee.obligatoire;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OrderBy;

/** Un ensemble ordonné de cours, défini par l'administrateur (EF-06). */
@Entity
public class Cursus {

	/** Longueur maximale de la description, la même que dans le formulaire. */
	private static final int DESCRIPTION = 2000;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private SousFiliere sousFiliere;
	private String titre;
	private String description;
	@ElementCollection
	@CollectionTable(name = "cursus_cours", joinColumns = @JoinColumn(name = "cursus_id"))
	@OrderBy("position")
	private List<EtapeCursus> etapes = new ArrayList<>();

	protected Cursus() {
	}

	public Cursus(SousFiliere sousFiliere, String titre, String description) {
		this.sousFiliere = sousFiliere;
		decrire(titre, description);
	}

	public final void decrire(String nouveauTitre, String nouvelleDescription) {
		titre = obligatoire(nouveauTitre, "un titre");
		description = obligatoire(nouvelleDescription, "une description", DESCRIPTION);
	}

	/** Rend ce cursus s'il peut être supprimé. */
	public Cursus exigerSansInscrit(long inscrits) {
		exiger(inscrits == 0, "Des étudiants suivent ce cursus.", "Modifiez-le plutôt que de le supprimer.");
		return this;
	}

	/** Range le cours en dernier. Sans effet s'il y est déjà. */
	public void ranger(Cours cours) {
		exiger(cours.estPublie(), "Ce cours n’est pas publié.", "Attendez que son enseignant le publie.");
		placer(cours);
	}

	private void placer(Cours cours) {
		if (!cours().contains(cours)) {
			etapes.add(new EtapeCursus(cours, etapes.size() + 1));
		}
	}

	public void retirer(long coursId) {
		remplacer(cours().stream().filter(cours -> cours.id() != coursId).toList());
	}

	/** Le nouvel ordre doit contenir exactement les cours du cursus : ni oubli, ni ajout, ni doublon. */
	public void ordonner(List<Long> ordre) {
		Map<Long, Cours> actuels = cours().stream().collect(Collectors.toMap(Cours::id, Function.identity()));
		exiger(ordre.size() == actuels.size() && actuels.keySet().equals(new HashSet<>(ordre)),
				"La liste des cours a changé entre-temps.", "Rechargez la page, puis refaites l’ordre.");
		remplacer(ordre.stream().map(actuels::get).toList());
	}

	/** Les positions repartent de 1, sans trou ni doublon. */
	private void remplacer(List<Cours> ordre) {
		etapes.clear();
		ordre.forEach(this::placer);
	}

	public List<Cours> cours() {
		return etapes.stream().map(EtapeCursus::cours).toList();
	}

	public Long id() {
		return id;
	}

	public SousFiliere sousFiliere() {
		return sousFiliere;
	}

	public String titre() {
		return titre;
	}

	public String description() {
		return description;
	}
}
