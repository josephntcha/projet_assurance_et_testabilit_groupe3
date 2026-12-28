package bj.uac.ifri.uv.catalogue;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.regex.Pattern;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

/** Un fichier PDF, ou un lien externe en https (RG-05). */
@Entity
public class Ressource {

	/** Une adresse https complète : un hôte avec au moins un point, un port en chiffres, puis le chemin. */
	private static final Pattern COMPLETE = Pattern.compile("https://[\\p{L}\\p{N}_-]+(\\.[\\p{L}\\p{N}_-]+)+(:\\d{1,5})?([/?#]\\S*)?");
	/** Ce qui ne peut pas rester tel quel dans une adresse, et le « % » qui n'annonce aucun code. */
	private static final Pattern A_ENCODER = Pattern.compile("[^A-Za-z0-9._~:/?#@!$&'()*+,;=%-]+|%(?![0-9A-Fa-f]{2})");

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

	/** L'adresse à ouvrir : celle qui a été collée, sans encoder une seconde fois ce qui l'est déjà. */
	public String adresse() {
		return A_ENCODER.matcher(url).replaceAll(signes -> URLEncoder.encode(signes.group(), StandardCharsets.UTF_8));
	}

	/** Un lien https complet, que le navigateur saura ouvrir. */
	static boolean sOuvre(String url) {
		return COMPLETE.matcher(url).matches();
	}
}
