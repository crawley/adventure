package adventure;

import java.util.List;

public class Monster extends Actor {
    
	public Monster(Kind kind, String label, String name, String abbrev,
	        String description, long flags, Location location, Template base,
	        List<Trigger> triggers, PropertySet properties,
            int maxHitpoints, int armorClass, int attackBonus, Dice damage) {
		super(kind, label, name, abbrev, description, flags, location, 
		        base, triggers, properties, maxHitpoints, armorClass, attackBonus, damage);
	}
}
