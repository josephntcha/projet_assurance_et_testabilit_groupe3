package bj.uac.ifri.uv.evaluation;

import jakarta.persistence.Embeddable;

/** Une réponse possible à une question. */
@Embeddable
public class Proposition {

	private int numero;
	private String texte;
	private boolean correcte;

	protected Proposition() {
	}

	public Proposition(int numero, String texte, boolean correcte) {
		this.numero = numero;
		this.texte = texte;
		this.correcte = correcte;
	}

	public int numero() {
		return numero;
	}

	public String texte() {
		return texte;
	}

	public boolean correcte() {
		return correcte;
	}
}
