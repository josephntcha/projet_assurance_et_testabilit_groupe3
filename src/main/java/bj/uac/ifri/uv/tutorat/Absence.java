package bj.uac.ifri.uv.tutorat;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;

/** Une absence notée par l'enseignant. Annulée, elle reste en base pour le journal (RG-37, ENF-06). */
@Entity
@IdClass(Absence.Cle.class)
public class Absence {

	public record Cle(Long reservationId, Instant marqueeLe) implements Serializable {
	}

	@Id
	@Column(name = "reservation_id")
	private Long reservationId;
	@Id
	private Instant marqueeLe;
	private Instant annuleeLe;

	protected Absence() {
	}

	public Absence(Long reservationId, Instant marqueeLe) {
		this.reservationId = reservationId;
		this.marqueeLe = marqueeLe;
	}

	public void annuler(Instant instant) {
		annuleeLe = instant;
	}

	public boolean estActive() {
		return annuleeLe == null;
	}
}
