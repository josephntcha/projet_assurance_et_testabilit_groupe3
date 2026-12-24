package bj.uac.ifri.uv.catalogue;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Un fichier PDF, ou un lien externe en https (RG-05). */
@Entity
public class Ressource {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	@ManyToOne(fetch = FetchType.LAZY)
	private Cours cours;
	private String titre;
	private String url;

	protected Ressource() {
	}

	Ressource(Cours cours, String titre, String url) {
		this.cours = cours;
		this.titre = titre;
		this.url = url;
	}

	public boolean estPdf() {
		return url == null;
	}

	public String type() {
		if (estPdf()) {
			return "PDF";
		}
		return url.matches("https://(www\\.|m\\.)?(youtube\\.com|youtu\\.be)/.*") ? "Vidéo YouTube, nouvel onglet" : "Lien, nouvel onglet";
	}

	public boolean enseigneePar(long personneId) {
		return cours.appartientA(personneId);
	}

	public long coursId() {
		return cours.id();
	}

	public String chemin() {
		return "ressources/" + id + ".pdf";
	}

	public Long id() {
		return id;
	}

	public Cours cours() {
		return cours;
	}

	public String titre() {
		return titre;
	}

	public String url() {
		return url;
	}
}
