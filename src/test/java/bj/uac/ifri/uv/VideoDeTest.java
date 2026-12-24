package bj.uac.ifri.uv;

import bj.uac.ifri.uv.video.FournisseurVideo;
import bj.uac.ifri.uv.video.LienVideo;
import bj.uac.ifri.uv.video.Participant;
import bj.uac.ifri.uv.video.Salle;
import bj.uac.ifri.uv.video.VideoIndisponible;

/** Un fournisseur vidéo que l'on peut couper. */
public class VideoDeTest implements FournisseurVideo {

	private volatile boolean enPanne;

	public void couper(boolean panne) {
		enPanne = panne;
	}

	@Override
	public LienVideo lien(Salle salle, Participant participant) {
		if (enPanne) {
			throw new VideoIndisponible("coupée par le test", null);
		}
		return new LienVideo("/js/video-simulee.js", "test", salle.nom(), "jeton-" + participant.id());
	}
}
