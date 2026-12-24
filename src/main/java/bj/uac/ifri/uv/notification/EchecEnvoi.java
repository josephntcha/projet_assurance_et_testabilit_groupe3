package bj.uac.ifri.uv.notification;

public class EchecEnvoi extends RuntimeException {

	public EchecEnvoi(String message) {
		super(message);
	}

	public EchecEnvoi(Throwable cause) {
		super("L'email n'a pas pu partir", cause);
	}
}
