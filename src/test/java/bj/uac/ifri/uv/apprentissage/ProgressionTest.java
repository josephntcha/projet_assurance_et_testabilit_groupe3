package bj.uac.ifri.uv.apprentissage;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ProgressionTest {

	private static Progression cursusDeCinq(int valides) {
		return new Progression(IntStream.range(0, 5).mapToObj(i -> new Etape(i, "Cours " + i, i < valides ? 70 : null)).toList());
	}

	@Test
	@DisplayName("CT-24 : 4 cours validés sur 5, puis cursus terminé")
	void avancement() {
		Progression quatre = cursusDeCinq(4);
		assertThat(quatre.texte()).isEqualTo("4 cours validés sur 5");
		assertThat(quatre.estTermine()).isFalse();
		assertThat(quatre.pourcentage()).isEqualTo(80);
		assertThat(quatre.prochaine().titre()).isEqualTo("Cours 4");

		Progression cinq = cursusDeCinq(5);
		assertThat(cinq.estTermine()).isTrue();
		assertThat(cinq.prochaine()).isNull();
	}

	@Test
	@DisplayName("RG-11 : un cursus encore vide n’est jamais terminé")
	void vide() {
		Progression vide = new Progression(List.of());
		assertThat(vide.estTermine()).isFalse();
		assertThat(vide.pourcentage()).isZero();
		assertThat(cursusDeCinq(1).texte()).isEqualTo("1 cours validé sur 5");
	}
}
