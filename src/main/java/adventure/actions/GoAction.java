package adventure.actions;

import adventure.Direction;
import adventure.Person;

public class GoAction implements Action {
	
	private final Direction direction;
	
	public GoAction(Direction direction) {
		this.direction = direction;
	}

	@Override
	public int perform(Person actor, String[] args) {
	    return actor.go(direction);
	    
	}
	
	@Override
    public String describe() {
        return "Go " + direction.getName() + ".";
    }
}
