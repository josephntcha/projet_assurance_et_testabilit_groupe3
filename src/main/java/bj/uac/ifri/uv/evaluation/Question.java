package bj.uac.ifri.uv.evaluation;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import bj.uac.ifri.uv.catalogue.Cours;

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

/** Une question d'examen, avec ses points, ou une question d'orientation, sans points. */
@Entity
public class Question {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Cours cours;
	private String enonce;
	private Integer points;
	private Instant retireeLe;
	@ElementCollection
	@CollectionTable(name = "proposition", joinColumns = @JoinColumn(name = "question_id"))
	@OrderBy("numero")
	private List<Proposition> propositions = new ArrayList<>();

	protected Question() {
	}

	public Question(Cours cours, Redaction redaction) {
		this.cours = cours;
		reecrire(redaction);
	}

	public final void reecrire(Redaction redaction) {
		enonce = redaction.enonce();
		points = redaction.points();
		propositions.clear();
		propositions.addAll(redaction.propositions());
	}

	/** Retire cette question et rend celle qui la remplace. Les notes déjà données restent exactes. */
	public Question remplacer(Redaction redaction, Instant instant) {
		retirer(instant);
		return new Question(cours, redaction);
	}

	public void retirer(Instant instant) {
		retireeLe = instant;
	}

	public boolean estOrientation() {
		return points == null;
	}

	/** Une question laissée sans réponse n'est jamais juste. */
	public boolean estJuste(Integer numeroChoisi) {
		return numeroChoisi != null && propositions.stream().anyMatch(p -> p.correcte() && p.numero() == numeroChoisi);
	}

	public boolean propose(int numero) {
		return propositions.stream().anyMatch(p -> p.numero() == numero);
	}

	public Long id() {
		return id;
	}

	public Cours cours() {
		return cours;
	}

	public String enonce() {
		return enonce;
	}

	public Integer points() {
		return points;
	}

	public List<Proposition> propositions() {
		return propositions;
	}
}
