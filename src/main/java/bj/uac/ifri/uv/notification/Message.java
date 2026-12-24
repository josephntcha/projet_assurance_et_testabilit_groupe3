package bj.uac.ifri.uv.notification;

/** Un email à envoyer. */
public record Message(String destinataire, String sujet, String texte) {
}
