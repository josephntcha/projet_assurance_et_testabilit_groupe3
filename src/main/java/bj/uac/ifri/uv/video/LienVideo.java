package bj.uac.ifri.uv.video;

/** Ce que la page doit charger pour ouvrir la salle : un script à l'interface Jitsi, la salle et le jeton signé. */
public record LienVideo(String script, String domaine, String salle, String jeton) {
}
