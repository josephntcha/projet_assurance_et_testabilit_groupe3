package bj.uac.ifri.uv.evaluation;

import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

/** Relie une tentative, une question et la proposition choisie. Vide : question laissée sans réponse. */
@Embeddable
public class Reponse {

	@ManyToOne(fetch = FetchType.LAZY)
	private Question question;
	private Integer numeroChoisi;

	protected Reponse() {
	}

	Reponse(Question question, Integer numeroChoisi) {
		this.question = question;
		this.numeroChoisi = numeroChoisi;
	}

	public Question question() {
		return question;
	}

	public Integer numeroChoisi() {
		return numeroChoisi;
	}
}
