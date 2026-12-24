package bj.uac.ifri.uv.catalogue;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;
import static bj.uac.ifri.uv.commun.RegleNonRespectee.obligatoire;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public class SousFiliere {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Domaine domaine;
	private String nom;
	@OneToMany(mappedBy = "sousFiliere")
	@OrderBy("titre")
	private List<Cursus> cursus = new ArrayList<>();

	protected SousFiliere() {
	}

	public SousFiliere(Domaine domaine, String nom) {
		this.domaine = domaine;
		this.nom = obligatoire(nom, "un nom");
	}

	public void renommer(String nouveauNom) {
		nom = obligatoire(nouveauNom, "un nom");
	}

	public Cursus ajouter(String titreCursus, String description) {
		return new Cursus(this, titreCursus, description);
	}

	/** Rend cette sous-filière si elle peut être supprimée. */
	public SousFiliere exigerVide() {
		exiger(cursus.isEmpty(), "Cette sous-filière contient des cursus.", "Videz-la avant de la supprimer.");
		return this;
	}

	public Long id() {
		return id;
	}

	public Domaine domaine() {
		return domaine;
	}

	public String nom() {
		return nom;
	}

	public List<Cursus> cursus() {
		return cursus;
	}
}
