package bj.uac.ifri.uv.video;

import java.time.Instant;

/** Une salle et la période pendant laquelle on peut y entrer (RG-27). */
public record Salle(String nom, Instant ouverture, Instant fermeture) {
}
