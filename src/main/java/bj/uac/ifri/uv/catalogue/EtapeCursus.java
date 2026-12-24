package bj.uac.ifri.uv.catalogue;

import jakarta.persistence.Embeddable;
import jakarta.persistence.FetchType;
import jakarta.persistence.ManyToOne;

/** La place d'un cours dans un cursus. */
@Embeddable
public class EtapeCursus {

	@ManyToOne(fetch = FetchType.LAZY)
	private Cours cours;
	private int position;

	protected EtapeCursus() {
	}

	EtapeCursus(Cours cours, int position) {
		this.cours = cours;
		this.position = position;
	}

	public Cours cours() {
		return cours;
	}

	public int position() {
		return position;
	}
}
