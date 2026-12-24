package bj.uac.ifri.uv.video;

/** La personne qui entre. L'enseignant anime la séance. */
public record Participant(long id, String nom, boolean anime) {
}
