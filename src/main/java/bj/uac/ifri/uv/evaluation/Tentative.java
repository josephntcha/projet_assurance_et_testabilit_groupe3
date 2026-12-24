package bj.uac.ifri.uv.evaluation;

import static bj.uac.ifri.uv.commun.RegleNonRespectee.exiger;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import bj.uac.ifri.uv.commun.AccesRefuse;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;

/** Un passage de l'examen. Il compte dès son début (RG-36). Le cours et la note s'en déduisent. */
@Entity
public class Tentative {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private Long etudiantId;
	private Instant commenceeLe;
	private Instant rendueLe;
	@ElementCollection
	@CollectionTable(name = "reponse", joinColumns = @JoinColumn(name = "tentative_id"))
	private List<Reponse> reponses = new ArrayList<>();

	protected Tentative() {
	}

	/** Crée les réponses vides : les questions posées sont fixées dès maintenant. */
	public Tentative(long etudiantId, Instant commenceeLe, List<Question> questions) {
		exiger(!questions.isEmpty(), "Cet examen n’a pas encore de question.", "Revenez quand l’enseignant l’aura écrit.");
		this.etudiantId = etudiantId;
		this.commenceeLe = commenceeLe;
		questions.forEach(question -> reponses.add(new Reponse(question, null)));
	}

	/** Ne garde que les réponses aux questions posées, et ignore un numéro qui n'existe pas. */
	public void rendre(Map<Long, Integer> choix, Note derniere, Instant instant) {
		exiger(estEnCours(derniere), "Cette tentative est terminée ou abandonnée.", "Revenez à la page de l’examen.");
		List<Reponse> donnees = reponses.stream().map(reponse -> {
			Integer numero = choix.get(reponse.question().id());
			return new Reponse(reponse.question(), numero != null && reponse.question().propose(numero) ? numero : null);
		}).toList();
		reponses.clear();
		reponses.addAll(donnees);
		rendueLe = instant;
	}

	/** Rend cette tentative à son étudiant, et la refuse à toute autre personne (ENF-02). */
	public Tentative pour(long personneId) {
		if (etudiantId != personneId) {
			throw new AccesRefuse("Cette tentative est celle d’une autre personne.", "Ouvrez l’examen depuis la fiche du cours.");
		}
		return this;
	}

	public boolean estRendue() {
		return rendueLe != null;
	}

	/** Seule la dernière tentative commencée peut encore être rendue (RG-36). */
	public boolean estEnCours(Note derniere) {
		return !estRendue() && derniere.tentativeId() == id;
	}

	/** Toutes les questions viennent du même cours. */
	public long coursId() {
		return questions().getFirst().cours().id();
	}

	public List<Question> questions() {
		return reponses.stream().map(Reponse::question).sorted((a, b) -> Long.compare(a.id(), b.id())).toList();
	}

	public Long id() {
		return id;
	}

	public Instant commenceeLe() {
		return commenceeLe;
	}
}
