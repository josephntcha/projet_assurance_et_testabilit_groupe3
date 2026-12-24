package bj.uac.ifri.uv.tutorat;

import java.time.Instant;

/** Un créneau à venir, libre ou déjà pris. */
public record Place(Long plageId, Instant debut, Instant fin, boolean prise) {
}
