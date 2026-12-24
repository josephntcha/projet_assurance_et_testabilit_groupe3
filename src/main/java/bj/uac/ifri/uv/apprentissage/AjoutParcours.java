package bj.uac.ifri.uv.apprentissage;

import java.io.Serializable;
import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

/** Un cours choisi par l'étudiant dans son parcours spécialisé. */
@Entity
@Table(name = "parcours_cours")
@IdClass(AjoutParcours.Cle.class)
public class AjoutParcours {

	public record Cle(Long etudiantId, Long coursId) implements Serializable {
	}

	@Id
	private Long etudiantId;
	@Id
	private Long coursId;
	private Instant ajouteLe;

	protected AjoutParcours() {
	}

	public Instant ajouteLe() {
		return ajouteLe;
	}
}
