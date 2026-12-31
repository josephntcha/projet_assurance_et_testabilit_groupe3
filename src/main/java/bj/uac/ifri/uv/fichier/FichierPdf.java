package bj.uac.ifri.uv.fichier;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Un PDF déjà contrôlé : c'est le contenu qui compte, pas l'extension (RG-05). */
public record FichierPdf(String nom, byte[] contenu) {

	private static final byte[] DEBUT_PDF = "%PDF-".getBytes(StandardCharsets.US_ASCII);

	public FichierPdf {
		if (contenu.length < DEBUT_PDF.length || !Arrays.equals(contenu, 0, DEBUT_PDF.length, DEBUT_PDF, 0, DEBUT_PDF.length)) {
			throw new RegleNonRespectee("« " + nom + " » n’est pas un fichier PDF.", "Choisissez un document au format PDF.");
		}
	}

	public static FichierPdf de(MultipartFile envoi) {
		try {
			String nom = envoi.getOriginalFilename() == null ? "document.pdf" : envoi.getOriginalFilename();
			return new FichierPdf(nom.replaceAll(".*[/\\\\]", ""), envoi.getBytes());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	/** Un champ de fichier laissé vide arrive comme un envoi vide : on l'ignore. */
	public static List<FichierPdf> tous(List<MultipartFile> envois) {
		return envois == null ? List.of() : envois.stream().filter(envoi -> !envoi.isEmpty()).map(FichierPdf::de).toList();
	}

	/** Le nom sans son extension, pour l'afficher comme titre. Un nom très long est coupé. */
	public String titre() {
		String titre = nom.replaceAll("(?i)\\.pdf$", "");
		return titre.substring(0, Math.min(titre.length(), RegleNonRespectee.TITRE));
	}
}
