package bj.uac.ifri.uv.apprentissage;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;

/** Un étudiant suit un cursus. Il peut en suivre plusieurs (RG-09). */
@Entity
@IdClass(InscriptionCursus.Cle.class)
public class InscriptionCursus {

	public record Cle(Long etudiantId, Long cursusId) implements Serializable {
	}

	@Id
	private Long etudiantId;
	@Id
	private Long cursusId;
	private Instant inscritLe;

	protected InscriptionCursus() {
	}

	public Instant inscritLe() {
		return inscritLe;
	}
}
