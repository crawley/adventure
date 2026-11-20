package adventure;

public class QuitException extends RuntimeException {

	private static final long serialVersionUID = -751830975725247985L;

	public QuitException(String message) {
		super(message);
	}

}
