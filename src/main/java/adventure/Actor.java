package adventure;

import static adventure.actions.Grammar.capitalize;
import static adventure.actions.Grammar.definiteName;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import adventure.StatsBlock.Ability;
import adventure.Trigger.Event;
import adventure.actions.ActionResult;
import adventure.actions.ActionResult.Outcome;

public abstract class Actor extends Entity {
    
    public enum Kind {
        PLAYER, NPC, PET, MONSTER
    }
    
    private final Kind kind;    
    private Location location;
    private boolean aggressive;
    private boolean flees;
    private final Stats stats;
    
    public static final long PACIFIST = 0x1L;
    public static final long TIMID = 0x2L;
    public static final long CANTANKEROUS = 0x4L;
        
    @SuppressWarnings("serial")
    public static final Map<String, FlagDescriptor> ACTOR_FLAGS = new HashMap<>(){
        {
            put("PACIFIST", new FlagDescriptor (PACIFIST));
            put("TIMID", new FlagDescriptor (TIMID));
            put("CANTANKEROUS", new FlagDescriptor (CANTANKEROUS));
        }
    };
    
	public Actor(Kind kind, String label, String name, String abbrev,
	        String description, long flags, Location location,
	        List<Trigger> triggers, PropertySet properties,
	        Species species, Stats stats) {
		super(label, name, abbrev, description, flags, species, triggers, properties);
		this.location = location;
		this.kind = kind;
		this.stats = (stats == null) ? species.getStatsBlock().toStats() : stats;
		flees = (getFlags() & (PACIFIST | TIMID)) != 0;
        aggressive = (getFlags() & (CANTANKEROUS)) != 0;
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

	@Override
    public String getDescription() {
        String desc = super.getDescription();
        return (desc == null) ? getSpecies().getDescription() : desc;
    }

    public Species getSpecies() {
        return (Species) getBase();
    }

    public Stats getStats() {
	    return stats;
	}
	
	public int getHitpoints() {
        return stats.getHitPoints();
    }

    public void setHitpoints(int hitpoints) {
        stats.setHitPoints(hitpoints);;
    }

    public int getMaxHitpoints() {
        return stats.getStatsBlock().getHitPoints();
    }
    
    public int getArmorClass() {
        return stats.getArmorClass();
    }

    public int getAttackBonus() {
        return stats.getAttackBonus();
    }

    public Dice getDamage() {
        return stats.getDamage();
    }

    public int getExperiencePoints() {
        return stats.getExperiencePoints();
    }

    public boolean isAggressive() {
        return aggressive;
    }

    public void setAggressive(boolean aggressive) {
        this.aggressive = aggressive;
    }

    public boolean isFlees() {
        return flees;
    }

    public void setFlees(boolean flees) {
        this.flees = flees;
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
        if (hunger.floatValue() <= 0) {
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
	        attack(player, null);
	    }
	    // TODO regenerate? get hungry? get tired? 
	}
    
    @Override
    protected boolean doTrigger(Triggered action, Entity other) {
        // TODO - is there a use-case for `target` handling logic here?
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
                System.out.println(
                        capitalize(definiteName(this)) 
                        + " says: " + action.getMessage());
            }
            break;
        default:
            return super.doTrigger(action, other);
        }
        return true;
    }

    public boolean isDead() {
        return getHitpoints() <= 0;
    }
    
    public boolean isYou() {
        return this == Arena.getArena().getPlayer();
    }
    
    public int getProficiency(Item weapon) {
        if (weapon == null) {
            return stats.getProficiencyBonus();
        } else {
            return getWeaponProficiencyBonus(weapon);
        }
    }
    
    public int getWeaponProficiencyBonus(Item weapon) {
        return 0;
    }

    public ActionResult attack(Actor creature, Item weapon) {
        if (creature.isDead()) {
            return new ActionResult(Outcome.NOT_POSSIBLE, 
                    "it is already dead");
        } else if (creature.isFlees() && !creature.isYou()) {
            // TODO - how? to where?
            creature.trigger(Event.ESCAPED);
            return new ActionResult(Outcome.NOT_POSSIBLE, "it escaped");
        } else {
            if (this.isYou()) {
                creature.setAggressive(true);
            }
            int attack = new Dice(1, 20, 0).roll();
            boolean critHit = attack == 20;
            boolean miss = attack == 1;
            attack += attack + getAttackBonus();
            attack += getProficiency(weapon);
            attack += stats.getModifier(Ability.STR);
            boolean hit = critHit || 
                    (!miss && attack >= creature.getArmorClass());
            if (hit) {
                if (this.isYou()) {
                    System.out.print("You hit " + definiteName(creature));
                } else {
                    System.out.print(
                            capitalize(definiteName(this)) 
                            + " hits " + definiteName(creature));
                }
                int damage;
                if (weapon == null) {
                    damage = this.getDamage().roll();
                } else {
                    Property prop = weapon.properties.lookup("damage");
                    damage = Dice.valueOf(prop.stringValue()).roll();
                }
                System.out.println(" for " + damage + " HP of damage");
                creature.setHitpoints(creature.getHitpoints() - damage);
                if (creature.isDead()) {
                    if (creature.isYou()) {
                        throw new QuitException(
                                "You were killed by " + definiteName(this));
                    } else {
                        System.out.println(
                                capitalize(definiteName(this))
                                + " killed " + definiteName(creature));
                        if (this.isYou()) {
                            int gain = creature.getExperiencePoints();
                            if (gain > 0) {
                                System.out.println(
                                        "You gained " + gain + " XP");
                                this.setExperiencePoints(
                                        this.getExperiencePoints() + gain);
                            }
                        }
                        creature.trigger(Event.DIED);
                    }
                }
            } else {
                if (this.isYou()) {
                    System.out.println("You missed " + definiteName(creature));
                } else {
                    System.out.println(
                            capitalize(definiteName(this))
                            + " misses " + definiteName(creature));
                }
            }
            return new ActionResult(Outcome.SUCCESS, 1);
        }
    }

    public void setExperiencePoints(int experiencePoints) {
        stats.setExperiencePoints(experiencePoints);
    }

    @Override
    public void destroy() {
        super.destroy();
        location = null;
    }
}
