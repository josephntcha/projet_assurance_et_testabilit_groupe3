package bj.uac.ifri.uv.fichier;

import java.nio.charset.StandardCharsets;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

/** Envoie un PDF au navigateur, avec un nom lisible. */
public final class ReponsePdf {

	private ReponsePdf() {
	}

	public static ResponseEntity<Resource> de(Resource fichier, String titre) {
		ContentDisposition nom = ContentDisposition.inline().filename(titre + ".pdf", StandardCharsets.UTF_8).build();
		return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
				.header(HttpHeaders.CONTENT_DISPOSITION, nom.toString()).body(fichier);
	}
}
