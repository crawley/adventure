package adventure;

import java.util.List;

public class Monster extends Actor {
    
	public Monster(Kind kind, String label, String name, String abbrev,
	        String description, long flags, Location location, Category base,
	        List<Trigger> triggers, PropertySet properties, 
	        Species species, Stats stats) {
		super(kind, label, name, abbrev, description, flags, location, 
		        base, triggers, properties, species, stats);
	}
}
