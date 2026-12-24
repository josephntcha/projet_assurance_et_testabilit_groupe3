package bj.uac.ifri.uv.tutorat;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import bj.uac.ifri.uv.commun.RegleNonRespectee;

public interface AbsenceRepository extends JpaRepository<Absence, Absence.Cle> {

	@Query("SELECT a FROM Absence a WHERE a.reservationId = :reservationId AND a.annuleeLe IS NULL")
	Optional<Absence> active(long reservationId);

	default Absence exigerActive(long reservationId) {
		return active(reservationId).orElseThrow(() -> new RegleNonRespectee("Cette absence est déjà annulée.",
				"Le score de l’étudiant ne change pas."));
	}
}
