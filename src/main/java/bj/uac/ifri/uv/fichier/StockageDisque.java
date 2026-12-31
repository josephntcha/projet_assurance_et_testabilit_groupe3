package bj.uac.ifri.uv.fichier;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import bj.uac.ifri.uv.commun.Introuvable;

/** Range les PDF dans un volume, hors du dossier web. */
@Component
public class StockageDisque implements StockageFichiers {

	private final Path dossier;

	public StockageDisque(@Value("${uv.dossier-fichiers}") Path dossier) {
		this.dossier = dossier.toAbsolutePath().normalize();
	}

	@Override
	public void ranger(String chemin, FichierPdf fichier) {
		try {
			Path cible = cible(chemin);
			Files.createDirectories(cible.getParent());
			Files.write(cible, fichier.contenu());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	@Override
	public Resource lire(String chemin) {
		Path cible = cible(chemin);
		if (!Files.isRegularFile(cible)) {
			throw new Introuvable("Fichier");
		}
		return new FileSystemResource(cible);
	}

	@Override
	public void supprimer(String chemin) {
		try {
			Files.deleteIfExists(cible(chemin));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private Path cible(String chemin) {
		Path cible = dossier.resolve(chemin).normalize();
		if (!cible.startsWith(dossier)) {
			throw new Introuvable("Fichier");
		}
		return cible;
	}
}
