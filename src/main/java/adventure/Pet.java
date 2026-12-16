package adventure;

import java.util.List;

public class Pet extends Monster {
    
	public Pet(Kind kind, String label, String name, String abbrev,
	        String description, long flags, Location location, Category base,
	        List<Trigger> triggers, PropertySet properties, Stats stats) {
		super(kind, label, name, abbrev, description, flags, location, 
		        base, triggers, properties, stats);
	}
    
    protected boolean eat(Item food) {
        if (!(Arena.getArena().getAssociations().isRelated("LIKES", this, food))) {
            return false;
        }
        return super.eat(food);
    }
}
