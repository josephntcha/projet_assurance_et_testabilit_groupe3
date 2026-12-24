package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

/** Des points perdus à une date : 12 pour une annulation tardive, 18 pour une absence. */
public record Penalite(Instant le, int points) {
}
