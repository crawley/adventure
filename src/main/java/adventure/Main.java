package adventure;

import java.util.Stack;
import java.util.stream.Collectors;

public class Main {

	public static void main(String[] args) {
	    try {
		    new Standalone("spookyhouse.yaml").run();
	    } catch (ArenaException ex) {
	        ex.printStackTrace(System.err);
	        Stack<String> context = ex.getContext();
	        if (context != null && !context.isEmpty()) {
	            String joined = context.stream()
	                    .collect(Collectors.joining(" > "));
	            System.err.println("Parse context: " + joined);
	        }
	    }
	}
}
