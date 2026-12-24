package bj.uac.ifri.uv.catalogue;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;
import static bj.uac.ifri.uv.commun.RegleNonRespectee.obligatoire;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;

@Entity
public class Domaine {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String nom;
	@OneToMany(mappedBy = "domaine")
	@OrderBy("nom")
	private List<SousFiliere> sousFilieres = new ArrayList<>();

	protected Domaine() {
	}

	public Domaine(String nom) {
		this.nom = obligatoire(nom, "un nom");
	}

	public void renommer(String nouveauNom) {
		nom = obligatoire(nouveauNom, "un nom");
	}

	public SousFiliere ajouter(String nomSousFiliere) {
		return new SousFiliere(this, nomSousFiliere);
	}

	/** Rend ce domaine s'il peut être supprimé. */
	public Domaine exigerVide() {
		exiger(sousFilieres.isEmpty(), "Ce domaine contient des sous-filières.", "Videz-le avant de le supprimer.");
		return this;
	}

	public Long id() {
		return id;
	}

	public String nom() {
		return nom;
	}

	public List<SousFiliere> sousFilieres() {
		return sousFilieres;
	}
}
