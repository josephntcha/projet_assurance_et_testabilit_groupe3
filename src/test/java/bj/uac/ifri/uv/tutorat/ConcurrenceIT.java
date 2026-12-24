package bj.uac.ifri.uv.tutorat;

import static bj.uac.ifri.uv.Jeu.MERCREDI_8H;
import static bj.uac.ifri.uv.Jeu.MERCREDI_9H;
import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import bj.uac.ifri.uv.TestIntegration;
import bj.uac.ifri.uv.commun.RegleNonRespectee;

/** Plan qualité, cas de niveau C : deux demandes au même instant, sur un vrai PostgreSQL. */
class ConcurrenceIT extends TestIntegration {

	private static final int ESSAIS = 100;
	@Autowired
	private ReservationService reservations;
	@Autowired
	private CreneauService creneaux;

	/** Lance les deux actions au même instant. Rend « ok » ou la cause du refus, pour chacune. */
	private static List<String> ensemble(ExecutorService fils, Runnable a, Runnable b) throws Exception {
		CyclicBarrier depart = new CyclicBarrier(2);
		List<Future<String>> resultats = new ArrayList<>();
		for (Runnable action : List.of(a, b)) {
			resultats.add(fils.submit((Callable<String>) () -> {
				depart.await();
				try {
					action.run();
					return "ok";
				} catch (RegleNonRespectee refus) {
					return refus.cause();
				}
			}));
		}
		return List.of(resultats.get(0).get(), resultats.get(1).get());
	}

	private void effacer() {
		base.update("DELETE FROM reservation WHERE debut > '2027-01-10'");
		base.update("DELETE FROM creneau_annule");
		courrier.vider(false);
	}

	@Test
	@DisplayName("CT-49 : 100 fois de suite, deux demandes du même créneau donnent une réservation et un refus clair")
	void memeCreneau() throws Exception {
		List<List<String>> resultats = new ArrayList<>();
		int doublons = 0;
		try (ExecutorService fils = Executors.newFixedThreadPool(2)) {
			for (int i = 0; i < ESSAIS; i++) {
				effacer();
				resultats.add(ensemble(fils, () -> reservations.reserver(jeu.awa, jeu.mercredi, MERCREDI_8H, jeu.statistiques),
						() -> reservations.reserver(jeu.didier, jeu.mercredi, MERCREDI_8H, jeu.statistiques)));
				doublons += compter("reservation", "debut > '2027-01-10' AND annulee_le IS NULL") == 1 ? 0 : 1;
			}
		}
		assertThat(doublons).isZero();
		assertThat(resultats).hasSize(ESSAIS)
				.allSatisfy(paire -> assertThat(paire).containsExactlyInAnyOrder("ok", "Ce créneau vient d’être réservé. Choisissez-en un autre."));
	}

	@Test
	@DisplayName("CT-50 : deux créneaux du même cours demandés ensemble par Awa : une seule réservation")
	void memeCours() throws Exception {
		try (ExecutorService fils = Executors.newFixedThreadPool(2)) {
			for (int i = 0; i < 30; i++) {
				effacer();
				List<String> paire = ensemble(fils, () -> reservations.reserver(jeu.awa, jeu.mercredi, MERCREDI_8H, jeu.statistiques),
						() -> reservations.reserver(jeu.awa, jeu.mercredi, MERCREDI_9H, jeu.statistiques));
				assertThat(paire).containsOnlyOnce("ok");
				assertThat(compter("reservation", "etudiant_id = ? AND annulee_le IS NULL", jeu.awa)).isEqualTo(1);
			}
		}
	}

	@Test
	@DisplayName("CT-55 : Koffi annule pendant qu’Awa réserve : refus, ou email d’annulation, jamais de séance fantôme")
	void annulationPendantReservation() throws Exception {
		int refus = 0;
		try (ExecutorService fils = Executors.newFixedThreadPool(2)) {
			for (int i = 0; i < 50; i++) {
				effacer();
				List<String> paire = ensemble(fils, () -> reservations.reserver(jeu.awa, jeu.mercredi, MERCREDI_8H, jeu.statistiques),
						() -> creneaux.annuler(jeu.mercredi, MERCREDI_8H, jeu.koffi));
				boolean prevenue = courrier.de("awa").stream().anyMatch(message -> message.sujet().startsWith("Séance annulée"));
				assertThat(paire.get(1)).isEqualTo("ok");
				assertThat(prevenue).as("réservation : %s", paire.get(0)).isEqualTo(paire.get(0).equals("ok"));
				refus += prevenue ? 0 : 1;
			}
		}
		assertThat(refus).as("les deux ordres sont observés ou possibles").isBetween(0, 50);
	}
}
