package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

/** Un créneau calculé à partir d'une plage. */
public record Creneau(Long plageId, Instant debut, Instant fin) {

	/** Ce qui identifie un créneau en base. */
	public Cle cle() {
		return new Cle(plageId, debut);
	}

	public record Cle(Long plageId, Instant debut) {
	}
}
