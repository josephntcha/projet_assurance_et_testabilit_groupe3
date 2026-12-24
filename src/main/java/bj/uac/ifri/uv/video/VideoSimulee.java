package bj.uac.ifri.uv.video;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Vidéo simulée : même interface que Jitsi, sans connexion ni quota. Choix par défaut. */
@Component
@ConditionalOnProperty(name = "uv.video", havingValue = "simulee", matchIfMissing = true)
public class VideoSimulee implements FournisseurVideo {

	@Override
	public LienVideo lien(Salle salle, Participant participant) {
		return new LienVideo("/js/video-simulee.js", "simulation", salle.nom(), "");
	}
}
