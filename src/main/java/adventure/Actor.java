package adventure;

import java.util.List;

import adventure.Trigger.Event;
import adventure.actions.ActionResult;
import adventure.actions.ActionResult.Outcome;
import static adventure.actions.Grammar.*;

public abstract class Actor extends Entity {
    
    public enum Kind {
        PLAYER, NPC, PET, MONSTER
    }
    
    private final Kind kind;    
    private Location location;
    private int hitpoints;
    private int maxHitpoints;
    private boolean aggressive;
    private boolean fearful;
    
    private final int armorClass;
    private final int attackBonus;
    private final Dice damage;
    
    
	public Actor(Kind kind, String label, String name, String abbrev,
	        String description, long flags, Location location, Template base,
	        List<Trigger> triggers, PropertySet properties,
	        int maxHitpoints, int armorClass, int attackBonus, Dice damage) {
		super(label, name, abbrev, description, flags, base, triggers, properties);
		this.location = location;
		this.kind = kind;
		this.hitpoints = maxHitpoints;
        this.maxHitpoints = maxHitpoints;
        this.armorClass = armorClass;
        this.attackBonus = attackBonus;
        this.damage = damage;
	}

	public Kind getKind() {
        return kind;
    }

    public Location getLocation() {
		return location;
	}

	public void setLocation(Location location) {
		this.location = location;
	}
	
	public int getHitpoints() {
        return hitpoints;
    }

    public void setHitpoints(int hitpoints) {
        this.hitpoints = hitpoints;
    }

    public int getMaxHitpoints() {
        return maxHitpoints;
    }

    public void setMaxHitpoints(int maxHitpoints) {
        this.maxHitpoints = maxHitpoints;
    }
    
    public int getArmorClass() {
        return armorClass;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public Dice getDamage() {
        return damage;
    }

    public boolean isAggressive() {
        return aggressive;
    }

    public void setAggressive(boolean aggressive) {
        this.aggressive = aggressive;
    }

    public boolean isFearful() {
        return fearful;
    }

    public void setFearful(boolean fearful) {
        this.fearful = fearful;
    }

    public static List<Actor> allActors() {
        return allEntities.values().stream()
                .filter((e) -> (e instanceof Actor))
                .map((a) -> (Actor) a)
                .toList();
    }

    public boolean hasWorkingLight() {
	    StringProperty prop = (StringProperty) properties.lookup("light");
	    if (prop == null)
	        return false;
	    String name = prop.getValue().trim();
	    if (name.isEmpty()) {
	        return false;
	    }
	    Item item = Item.lookupItem(name);
	    if (item.isaLight()) {
	        return false;
	    }
	    if (item.isSwitchable() && !item.isOn()) {
	        return false;
	    }
	    return true;
	}
	
	public boolean canSee() {
	    return !location.isDark() || hasWorkingLight();
	}
    
	protected boolean eat(Item food) {
        NumberProperty calories = food.getNumberProperty("calories");
        NumberProperty hunger = this.getNumberProperty("hunger");
        if (calories == null || hunger == null) {
            return true;
        }
        if (hunger.floatValue() == 0) {
            if (this == Arena.getArena().getPlayer()) {
                System.out.println("You are not hungry");
            } else {
                System.out.println("It is not hungry");
            }
            return false;
        }
        if (calories.intValue() == 0) {
            if (this == Arena.getArena().getPlayer()) {
                System.out.println("That was not satisfying");
            }
        } else {
            hunger.decrement(calories.floatValue()); 
            if (this == Arena.getArena().getPlayer()) {
                System.out.println("You are satiated");
            } else {
                String name = definiteName(this);
                System.out.println(
                        capitalize(name) + " is satiated");
            }
        }
        return true;
	}
	
	public void onTick() {
	    if (isDead()) {
	        // TODO corpse decay?
	        return;
	    }
	    Player player = Arena.getArena().getPlayer();
	    if (aggressive && location == player.getLocation()) {
	        attack(player);
	    }
	    // TODO regenerate? get hungry? get tired? 
	}
    
    @Override
    protected boolean doTrigger(Triggered action, Entity other) {
        switch (action.getVerb()) {
        case THINK:
            if (this.isYou() && action.trigger()) {
                // Can't read the thoughts of another actor ...
                System.out.println("You think: " + action.getMessage());
            }
            break;
        case SAY:
            if (this.isYou() && action.trigger()) {
                // Talking to yourself ...
                System.out.println("You say: " + action.getMessage());
            } else if (Arena.getArena().getPlayer().getLocation() == location 
                    && action.trigger()) {
                // Can only hear things said in the location you are in.
                // TODO ... what about hearing voices in *nearby* locations?
                String name = definiteName(this);
                System.out.println(
                        capitalize(name) + " says: " + action.getMessage());
            }
            break;
        default:
            return super.doTrigger(action, other);
        }
        return true;
    }

    public boolean isDead() {
        return hitpoints <= 0;
    }
    
    public boolean isYou() {
        return this == Arena.getArena().getPlayer();
    }

    public ActionResult attack(Actor creature) {
        if (creature.isDead()) {
            return new ActionResult(Outcome.NOT_POSSIBLE, 
                    "it is already dead");
        } else {
            if (this.isYou()) {
                creature.setAggressive(true);
            }
            if (Arena.getRandom().nextBoolean()) {
                if (this.isYou()) {
                    System.out.println("You hit " + definiteName(creature));
                } else {
                    System.out.println(
                            capitalize(definiteName(this)) 
                            + " hits " + definiteName(creature));
                }
                creature.setHitpoints(creature.getHitpoints() - 1);
                if (creature.isDead()) {
                    if (creature.isYou()) {
                        throw new QuitException(
                                "You were killed by " + definiteName(this));
                    } else {
                        System.out.println(
                                capitalize(definiteName(this))
                                + " killed " + definiteName(creature));
                        creature.trigger(Event.DIED);
                    }
                }
            } else {
                if (this.isYou()) {
                    System.out.println("You miss " + definiteName(creature));
                } else {
                    System.out.println(
                            capitalize(definiteName(this))
                            + " misses " + definiteName(creature));
                }
            }
            return new ActionResult(Outcome.SUCCESS, 1);
        }
    }
}
