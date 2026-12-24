package adventure;

import java.util.Stack;

public class ArenaException extends RuntimeException {

	private static final long serialVersionUID = 6788060338219535806L;
	
	private final Stack<String> context;

	public ArenaException(String msg, Stack<String> context) {
		super(msg);
		this.context = context;
	}

    public ArenaException(String message, Throwable cause) {
        this(message, cause, ((Stack<String>) null));
    }

    public ArenaException(String message) {
        this(message, ((Stack<String>) null));
    }

    public ArenaException(String msg, Throwable ex, Stack<String> context) {
        super(msg, ex);
        this.context = context;
    }

    public Stack<String> getContext() {
        return context;
    }
}
