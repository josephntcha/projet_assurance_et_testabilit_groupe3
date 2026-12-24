package bj.uac.ifri.uv;

import static bj.uac.ifri.uv.HorlogeReglable.instant;

import java.sql.Timestamp;
import java.time.Instant;

import org.springframework.boot.test.context.TestComponent;
import org.springframework.jdbc.core.JdbcTemplate;

/** Les personnes du plan qualité (3.4), leurs cours et leurs créneaux. */
@TestComponent
public class Jeu {

	/** « un mot de passe sûr », haché avec un coût faible pour des tests rapides. */
	public static final String MOT_DE_PASSE = "un mot de passe sur";
	private static final String HACHE = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(4).encode(MOT_DE_PASSE);

	/** Mercredi 13 janvier 2027. */
	public static final Instant MERCREDI_8H = instant("2027-01-13T08:00");
	public static final Instant MERCREDI_9H = instant("2027-01-13T09:00");

	private final JdbcTemplate base;
	public long admin;
	public long koffi;
	public long rachelle;
	public long clarisse;
	public long awa;
	public long didier;
	public long mariam;
	public long statistiques;
	public long statistiques1;
	public long python;
	public long domaine;
	/** Koffi, chaque mercredi de 8 h à 10 h, en créneaux de 30 minutes. */
	public long mercredi;

	public Jeu(JdbcTemplate base) {
		this.base = base;
	}

	void remplir() {
		admin = compte("admin", "Admin", "Ifri", "ADMINISTRATEUR");
		koffi = compte("koffi", "Koffi", "Dossou", "ENSEIGNANT");
		rachelle = compte("rachelle", "Rachelle", "Agbo", "ENSEIGNANT");
		clarisse = compte("clarisse", "Clarisse", "Tossou", "ENSEIGNANT");
		awa = compte("awa", "Awa", "Kora", "ETUDIANT");
		didier = compte("didier", "Didier", "Hounkpè", "ETUDIANT");
		mariam = compte("mariam", "Mariam", "Sanni", "ETUDIANT");
		demande(koffi, "ACCEPTEE");
		demande(rachelle, "ACCEPTEE");
		demande(clarisse, null);
		domaine = numero("INSERT INTO domaine (nom) VALUES ('Mathématiques') RETURNING id");
		statistiques1 = cours(koffi, "Statistiques 1");
		statistiques = cours(koffi, "Statistiques 2");
		python = cours(rachelle, "Python");
		suivre(awa, statistiques);
		suivre(didier, statistiques);
		mercredi = plage(koffi, "2027-01-06", "2027-03-31", "08:00", "10:00", 30);
		// Didier a perdu 36 points : deux absences les 6 et 7 janvier, donc 14 points
		absenceAncienne(didier, "2027-01-06T08:00");
		absenceAncienne(didier, "2027-01-06T08:30");
	}

	public long numero(String sql, Object... valeurs) {
		return base.queryForObject(sql, Long.class, valeurs);
	}

	public long compte(String email, String prenom, String nom, String role) {
		return numero("""
				INSERT INTO utilisateur (email, mot_de_passe, prenom, nom, role, email_confirme_le, cree_le)
				VALUES (?, ?, ?, ?, ?, '2027-01-01', '2027-01-01') RETURNING id""", email + "@exemple.bj", HACHE, prenom, nom, role);
	}

	public long demande(long enseignant, String decision) {
		return numero("""
				INSERT INTO demande_enseignant (enseignant_id, deposee_le, decision, decidee_le, administrateur_id)
				VALUES (?, '2027-01-02', ?, CASE WHEN ?::text IS NULL THEN NULL ELSE '2027-01-03'::timestamptz END,
				CASE WHEN ?::text IS NULL THEN NULL ELSE ? END) RETURNING id""", enseignant, decision, decision, decision, admin);
	}

	/** Un cours publié. */
	public long cours(long enseignant, String titre) {
		return numero("INSERT INTO cours (enseignant_id, titre, description, publie_le) VALUES (?, ?, 'Une description.', '2027-01-04') RETURNING id",
				enseignant, titre);
	}

	public long cursus(String titre, long... cours) {
		long sousFiliere = numero("INSERT INTO sous_filiere (domaine_id, nom) VALUES (?, ?) RETURNING id", domaine, "Filière de " + titre);
		long cursus = numero("INSERT INTO cursus (sous_filiere_id, titre, description) VALUES (?, ?, 'Un cursus.') RETURNING id", sousFiliere, titre);
		for (int i = 0; i < cours.length; i++) {
			base.update("INSERT INTO cursus_cours (cursus_id, cours_id, position) VALUES (?, ?, ?)", cursus, cours[i], i + 1);
		}
		return cursus;
	}

	public void suivre(long etudiant, long cours) {
		base.update("INSERT INTO parcours_cours (etudiant_id, cours_id) VALUES (?, ?)", etudiant, cours);
	}

	public void prerequis(long cours, long requis) {
		base.update("INSERT INTO prerequis_cours (cours_id, requis_id) VALUES (?, ?)", cours, requis);
	}

	/** Une question à quatre réponses. La première est la bonne. Sans points : question d'orientation. */
	public long question(long cours, String enonce, Integer points) {
		long question = numero("INSERT INTO question (cours_id, enonce, points) VALUES (?, ?, ?) RETURNING id", cours, enonce, points);
		for (int numero = 1; numero <= 4; numero++) {
			base.update("INSERT INTO proposition (question_id, numero, texte, correcte) VALUES (?, ?, ?, ?)", question, numero,
					"Réponse " + numero, numero == 1);
		}
		return question;
	}

	/** Un examen d'une question juste et d'une question fausse, réparties pour obtenir cette note sur 100. */
	public void noter(long etudiant, long cours, int pourcentage, String heure) {
		long juste = question(cours, "Juste", pourcentage);
		long fausse = question(cours, "Fausse", 100 - pourcentage);
		long tentative = numero("INSERT INTO tentative (etudiant_id, commencee_le, rendue_le) VALUES (?, ?, ?) RETURNING id", etudiant,
				Timestamp.from(instant(heure)), Timestamp.from(instant(heure)));
		base.update("INSERT INTO reponse (tentative_id, question_id, numero_choisi) VALUES (?, ?, 1), (?, ?, 2)", tentative, juste, tentative, fausse);
		base.update("UPDATE question SET retiree_le = now() WHERE id IN (?, ?)", juste, fausse);
	}

	public long plage(long enseignant, String du, String au, String de, String a, int duree) {
		return numero("""
				INSERT INTO plage (enseignant_id, date_debut, date_fin, heure_debut, heure_fin, duree_minutes)
				VALUES (?, ?::date, ?::date, ?::time, ?::time, ?) RETURNING id""", enseignant, du, au, de, a, duree);
	}

	/** Une réservation du cours Statistiques 2, sur la plage du mercredi. */
	public long reservation(long etudiant, Instant debut) {
		return numero("INSERT INTO reservation (plage_id, debut, etudiant_id, cours_id, reservee_le) VALUES (?, ?, ?, ?, '2027-01-05') RETURNING id",
				mercredi, Timestamp.from(debut), etudiant, statistiques);
	}

	private void absenceAncienne(long etudiant, String debut) {
		base.update("INSERT INTO absence (reservation_id, marquee_le) VALUES (?, ?)", reservation(etudiant, instant(debut)),
				Timestamp.from(instant("2027-01-06T12:00")));
	}
}
