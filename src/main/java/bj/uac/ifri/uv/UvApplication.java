package bj.uac.ifri.uv;

import java.util.Arrays;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;

@SpringBootApplication
public class UvApplication {

	/** Sans argument : le serveur web. Avec « demo » : charge les données de démonstration, puis s'arrête. */
	public static void main(String[] args) {
		if (Arrays.asList(args).contains("demo")) {
			System.exit(SpringApplication.exit(new SpringApplicationBuilder(UvApplication.class)
					.web(WebApplicationType.NONE).profiles("demo").run(args)));
		}
		SpringApplication.run(UvApplication.class, args);
	}
}
