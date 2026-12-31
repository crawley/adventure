package adventure.actions;

import adventure.Direction;
import adventure.Person;

public class GoAction extends ActionBase {
	
	private final Direction direction;
	
	public GoAction(Direction direction) {
        super("go " + direction.getName(), 
                "went " + direction.getName(), 
                "went " + direction.getName());
		this.direction = direction;
	}

	@Override
	public int perform(Person actor, String[] args) {
	    ActionResult res;
	    try {
	        parseZero(args);
	        res = actor.go(direction);
	    } catch (ActionException ex) {
	        res = ex.getActionResult();
	    }
	    return res.process(actor, null, this);
	}
	
	@Override
    public String describe() {
        return "Go " + direction.getName() + ".";
    }
}
