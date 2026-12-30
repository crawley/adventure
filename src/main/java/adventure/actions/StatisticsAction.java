package adventure.actions;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import adventure.Actor;
import adventure.BooleanProperty;
import adventure.FloatProperty;
import adventure.IntegerProperty;
import adventure.Person;
import adventure.Person.Skill;
import adventure.Property;
import adventure.PropertySet;
import adventure.StringProperty;

public class StatisticsAction implements Action {

	@Override
	public int perform(Person actor, String[] args) {
	    // TODO - Use ActionBase parse and resolve
	    List<Actor> targets;
	    if (args.length == 0) {
	        targets = Collections.singletonList(actor);
	    } else if (args.length == 1) {
	        if (args[0].equals("all")) {
	            // TODO - regular players can't do this
	            targets = Actor.allActors();
	        } else {
	            targets = actor.getLocation().actors()
	                    .stream()
	                    .filter(a -> !a.isHidden())
	                    .filter(a -> a.getAbbrev().equals(args[0])
	                            || a.getName().equals(args[0]))
	                    .toList();
	            if (targets.isEmpty()) {
	                System.out.println("No '" + args[0] + "' here");
	                return  0;
	            } 
	        }
	    } else {
	        System.out.println("Only one name (or all) please");
	        return 0;
	    }
	    for (Actor target: targets) {
	        showStats(target);
	    }
        return 0;
	}    
	
	private void showStats(Actor target) {
	    if (target.isYou()) {
	        System.out.println("Your stats");
	    } else {
	        System.out.println("Stats for '" + target.getLabel() + "'");
	    }
	    
	    // TODO - Hide these details from regular players
        if (target.isDestroyed()) {
            System.out.println("  DESTROYED");
        }
        if (target.isDead()) {
            System.out.println("  DEAD");
        }
	    if (target.isHidden()) {
	         System.out.println("  HIDDEN");
	    }
	    if (target.getLocation() != null) {
	        System.out.println("  Location: " + target.getLocation().getLabel());
	    }
	    
	    System.out.printf("  %-8s %12d, %-8s %12d\n", 
	            "HP:", target.getHitpoints(),
                "MaxHP:", target.getMaxHitpoints());
	    System.out.printf("  %-8s %12d, %-8s %12d\n", 
	            "STR:", target.getStats().getStrength(), 
	            "DEX:", target.getStats().getDexterity());
	    System.out.printf("  %-8s %12d, %-8s %12d\n", 
	            "CON:", target.getStats().getConstitution(),
	            "INT:", target.getStats().getIntelligence());
	    System.out.printf("  %-8s %12d, %-8s %12d\n", 
	            "WIS:", target.getStats().getWisdom(),
	            "CHA:", target.getStats().getCharisma());
	    System.out.printf("  %-8s %12d, %-8s %12d\n", 
	            "AC:", target.getArmorClass(),
	            "Attack:", target.getAttackBonus());
	    System.out.printf("  %-8s %12d, %-8s %12s\n", 
	            "XP:", target.getExperiencePoints(),
                "Damage:", target.getDamage());
        if (target instanceof Person) {
            Collection<Skill> skills = ((Person) target).getSkills();
            if (!skills.isEmpty()) {
                String skillNames = skills.stream()
                        .map(s -> s.toString()).collect(Collectors.joining(", "));
                System.out.println("  Skills: " + skillNames);
            }
        }
	    
	    PropertySet props = target.getProperties();
	    Set<String> keys = props.keys();
	    if (!keys.isEmpty()) {
	        System.out.println("  Properties");

	        for (String name: keys) {
	            Property prop = props.lookup(name);
	            System.out.print("    " + name + " = ");
	            if (prop instanceof BooleanProperty) {
	                System.out.println((prop.isTrue() ? "Y" : "N"));
	            } else if (prop instanceof IntegerProperty) {
	                System.out.println(prop.intValue());
                } else if (prop instanceof FloatProperty) {
                    System.out.println(prop.floatValue());
                } else if (prop instanceof StringProperty) {
                    System.out.println(prop.stringValue());
	            } else {
	                System.out.println("???");
	            }
	        }
	    }
	}

    @Override
    public String describe() {
        return "Show your or another actor's statistics.";
    }
}
