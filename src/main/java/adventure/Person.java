package adventure;

import static adventure.StatsBlock.Ability.CHA;
import static adventure.StatsBlock.Ability.DEX;
import static adventure.StatsBlock.Ability.INT;
import static adventure.StatsBlock.Ability.STR;
import static adventure.StatsBlock.Ability.WIS;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import adventure.StatsBlock.Ability;
import adventure.Trigger.Event;
import adventure.actions.ActionResult;
import adventure.actions.ActionResult.Outcome;
import adventure.actions.Grammar;

public class Person extends Actor {
    
    public enum Skill {
        Athletics(STR), 
        Acrobatics(DEX), SleightOfHand(DEX), Stealth(DEX),
        Arcana(INT), History(INT), Investigation(INT), Nature(INT), Religion(INT),
        AnimalHandling(WIS), Insight(WIS), Medicine(WIS), Perception(WIS), Survival(WIS),
        Deception(CHA), Intimidation(CHA), Performance(CHA), Persuasion(CHA);
        
        private final Ability ability;
        
        Skill(Ability ability) {
            this.ability = ability;
        }
        
        public Ability getAbility() {
            return ability;
        }
    }
    
    private final List<Item> itemsInHand = new EntityList<Item>("in hand");
    private final List<Item> itemsWorn = new EntityList<Item>("worn");
    private final EnumSet<Skill> skills;
    private final int NOS_HANDS = 2;
        
	public Person(Kind kind, String label, String name, String abbrev,
	        String description, long flags, Location location, Category base,
	        List<Trigger> triggers, PropertySet properties, 
	        Species species, Stats stats, List<Skill> skills) {
		super(kind, label, name, abbrev, description, flags, location, 
		        base, triggers, properties, species, stats);
		this.skills = (skills.isEmpty()) ? 
		        EnumSet.noneOf(Skill.class) : EnumSet.copyOf(skills);
	}
	
	public Set<Skill> getSkills() {
	    return skills;
	}

	public ActionResult wearItem(Item item) {
	    if (!item.isWearable()) {
	        return new ActionResult(Outcome.NOT_APPLICABLE);
	    }
	    if (itemsWorn.contains(item)) {
	        return new ActionResult(Outcome.ALREADY_DONE);
	    }
	    if (item.inCategory("armor")) {
	        String type = item.properties.lookup("type").stringValue();
	        int minStrength = item.properties.lookup("min_strength").intValue();
	        Item[] armor = getArmorAndShield();
	        if (type.equals("shield")) {
	            if (armor[1] != null) {
	                return new ActionResult(Outcome.NOT_POSSIBLE,
	                        "already wearing a shield");
	            }
	        } else {
	            if (armor[0] != null) {
	                return new ActionResult(Outcome.NOT_POSSIBLE,
	                        "already wearing some armor");
	            }
	        }
	        if (minStrength > getStats().getStrength()) {
	            return new ActionResult(Outcome.NOT_POSSIBLE,
	                    "not strong enough to wear this armor");
	        }
	    }
	    itemsWorn.add(item);
	    // Adjust time taken for armor.
	    return new ActionResult(Outcome.SUCCESS, 3);
	}
	
    @Override
    public int getArmorClass() {
        Item[] armor = getArmorAndShield();
        Item mainArmor = armor[0];
        Item shield = armor[1];
        int bonus = 0;
        int baseAC;
        int shieldAC = 0;
        if (mainArmor != null) {
            Property prop = mainArmor.getProperty("type");
            switch(prop.stringValue()) {
            case "light":
                bonus = getStats().getModifier(StatsBlock.Ability.DEX);
                break;
            case "medium":
                bonus = Math.min(2, getStats().getModifier(StatsBlock.Ability.DEX));
            }
            baseAC = mainArmor.properties.lookup("ac").intValue();
        } else {
            baseAC = super.getArmorClass();
        }
        if (shield != null) {
            shieldAC = shield.properties.lookup("ac").intValue();
        } 
        return baseAC + bonus + shieldAC;
    }

    private Item[] getArmorAndShield() {
        Item mainArmor = null;
        Item shield = null;
        for (Item armor: getItemsWorn()) {
            if (armor.inCategory("armor")) {
                Property prop = armor.getProperty("type");
                switch(prop.stringValue()) {
                case "shield":
                    shield = armor;
                    break;
                case "light": case "medium": case "heavy":
                    mainArmor = armor;
                    break;
                }
            }
        }
        return new Item[] {mainArmor, shield};
    }
    
    public CompositeItem getPurse() {
        for (Item item: itemsWorn) {
            if (item.isPurse()) {
                return (CompositeItem) item;
            } else {
                CompositeItem res = item.getPurse();
                if (res != null) {
                    return res;
                }
            }
        }
        for (Item item: itemsInHand) {
            if (item.isPurse()) {
                return (CompositeItem) item;
            } else {
                CompositeItem res = item.getPurse();
                if (res != null) {
                    return res;
                }
            }
        }
        return null;
    }

    public ActionResult unwearItem(Item item) {
        if (itemsInHand.size() >= NOS_HANDS) {
            getLocation().addItem(item);
            item.trigger(Event.DROPPED);
        } else {
            itemsInHand.add(item);
            item.trigger(Event.TAKEN);
        }
        // Adjust time taken for armor.
        return new ActionResult(Outcome.SUCCESS, 2); 
    }

    public List<Item> getItemsWorn() {
        return itemsWorn;
    }
    
    public List<Item> getItemsInHand() {
        return itemsInHand;
    }

    public ActionResult holdItem(Item item) {
        if (!item.isTakeable()) {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        } else if (itemsInHand.size() >= NOS_HANDS) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "your hands are full");
        } else {
            itemsInHand.add(item);
            return new ActionResult(Outcome.SUCCESS, 1);
        } 
    }
        
    public ActionResult dropItem(Item item) {
        getLocation().addItem(item);
        return new ActionResult(Outcome.SUCCESS, 1);
    }

    public boolean handsFull() {
        return itemsInHand.size() >= NOS_HANDS;
    }
    
    public ActionResult searchItem(Item item) {
        if (item instanceof CompositeItem) {
            List<Item> hiddenItems = 
                    ((CompositeItem) item).getContents().stream()
                    .filter(i -> i.isHidden())
                    .toList();
            if (!hiddenItems.isEmpty()) {
                hiddenItems.forEach(i -> i.setHidden(false));
                return new ActionResult(Outcome.SUCCESS, 2);
            }
        }
        return new ActionResult(Outcome.NOT_POSSIBLE, 5);
    }

    public ActionResult eatItem(Item item) {
        if (item.isEdible()) {
            if (item.isOpenable() && !item.isOpen()) {
                return new ActionResult(Outcome.NOT_POSSIBLE,
                        "the " + item.getAbbrev() 
                        + " needs to be opened first");
            }
            eat(item);
            return new ActionResult(Outcome.SUCCESS, 2);
        } else {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        }
    }
    
    public ActionResult readItem(Item item) {
        if (item.isReadable()) {
            Property prop = item.properties.lookup("text");
            String text = "";
            if (prop != null) {
                text = prop.stringValue();
            }
            if (text.isEmpty()) {
                System.out.println(
                        Grammar.capitalize(Grammar.definiteName(item)) 
                        + " appears to be blank.");
            } else {
                System.out.println(
                        Grammar.capitalize(Grammar.definiteName(item)) 
                        + " has the following written on it.");
                System.out.println(text);
            }
            return new ActionResult(Outcome.SUCCESS, 2);
        } else {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        }
    }

    public ActionResult countItem(Item item) {
        if (item instanceof Coins) {
            Coins coins = (Coins) item;
            coins.counted();
            System.out.println("After counting, there "
                    + (coins.getCount() == 1 ? "is " : "are ")
                    + coins.getName());
            return new ActionResult(Outcome.SUCCESS, 1 + coins.getCount() / 10);
        } else {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        }
    }

    public ActionResult buyItem(Item item, Item purseOrCoins) {
        // TODO - support buying in places other than shops.
        Location here = this.getLocation();
        if (!(here instanceof Shop)) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "you are not is a shop");
        }
        Shop shop = (Shop) here;
        if (!shop.itemsForSale().contains(item)) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "the " + item.getAbbrev() + " is not for sale");
        }
        Person shopkeeper = shop.getShopkeeper();
        if (shopkeeper == null) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "there is no shopkeeper");
        }
        if (shopkeeper.getLocation() != here) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "the shopkeeper is not in the room");
        }
        if (shopkeeper.isDead()) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "the shopkeeper is dead");
        }
        CompositeItem shopkeeperPurse = shopkeeper.getPurse();
        if (shopkeeperPurse == null) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "the shopkeeper has lost their purse");
        }
        int cost = Coins.toPennies(item.getProperty("cost").stringValue());
        Coins coins;
        CompositeItem purse = null;
        if (purseOrCoins instanceof Coins) {
            coins = (Coins) purseOrCoins;
        } else {
            purse = (CompositeItem) purseOrCoins;
            coins = purse.getCoins();
        }
        if (coins == null) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "you didn't tender any money");
        }
        int available = coins.toPennies();
        if (cost > available) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "you don't have enough money to buy the "
                    + item.getAbbrev());
        }
        // Make payment
        boolean paid = (purse == null) ?
            Coins.transfer(coins, shopkeeperPurse, cost) :
            Coins.transfer(purse, shopkeeperPurse, cost);
        if (paid) {
            // TODO - What if buyer's hands are full?
            // TODO - What if the item is too heavy for the buyer to lift?
            getItemsInHand().add(item);
            return new ActionResult(Outcome.SUCCESS, 2);
        } else {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "the shopkeeper can't make change");
        }
    }
        
    public ActionResult pet(Actor creature) {
        if (creature.getKind() != Kind.PET) {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        } else {
            return new ActionResult(Outcome.SUCCESS, 1);
        }
    }

    public ActionResult feed(Actor creature, Item food) {
        if (food.isEdible()) {
            if (food.isOpenable() && !food.isOpen()) {
                return new ActionResult(Outcome.NOT_POSSIBLE,
                        "the " + food.getAbbrev() 
                        + " needs to be opened first");
            } else {
                getLocation().addItem(food);
                if (creature.eat(food)) {
                    creature.trigger(Event.ATE, food);
                    food.trigger(Event.CONSUMED);
                    return new ActionResult(Outcome.SUCCESS, 1);
                } else {
                    creature.trigger(Event.REFUSED);
                    return new ActionResult(Outcome.NOT_POSSIBLE,
                            Grammar.definiteName(creature) 
                            + " refused to eat "
                            + Grammar.definiteName(food));
                }
            }
        } else {
            return new ActionResult(Outcome.NOT_APPLICABLE,
                    "is not edible");
        }
    }
    
    public ActionResult takeItemFromContainer(Item item, CompositeItem container) {
        if (this.handsFull()) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "your hands are full");
        } if (!item.isTakeable()) {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        } else {
            this.getItemsInHand().add(item);
            return new ActionResult(Outcome.SUCCESS, 1);
        }
    }
    
    public ActionResult putItemIntoContainer(Item item, CompositeItem container) {
        if (!item.isTakeable()) {
            return new ActionResult(Outcome.NOT_APPLICABLE);
        } else {
            container.addItem(item);
            return new ActionResult(Outcome.SUCCESS, 1);
        }
    }

    public void showLocationAndActors() {
        Location here = getLocation();
        if (!canSee()) {
            System.out.println("It is too dark to see where you are.");
            if (here.actors().stream().anyMatch((a) -> a != this)) {
                System.out.println("You sense something else is here.");
            }
        } else {
            System.out.println("You are " + here.getType().getPreposition() 
                    + " " + here.getName());
            for (Entity actor: here.actors()) {
                if (actor != this && !actor.isHidden()) {
                    System.out.println(
                            "You see " + actor.getDescription() 
                            + " (" + actor.getAbbrev() + ")");
                }
            }
        }
    }

    public ActionResult go(Direction direction) {
        Exit exit = getLocation().exit(direction);
        if (exit != null) {
            Item portal = exit.getPortal();
            if (portal != null && 
                    (portal.isClosed() || portal.isBlocked())) {
                if (!canSee()) {
                    return new ActionResult(Outcome.NOT_POSSIBLE,
                            "you bump into something");
                } else if (portal.isClosed()) {
                    return new ActionResult(Outcome.NOT_POSSIBLE, 
                            "the " + portal.getAbbrev() + " is closed");
                } else {
                    return new ActionResult(Outcome.NOT_POSSIBLE,
                            "your way is blocked");
                }
            }
            Location loc = exit.getTo();
            if (loc.isBlocked()) {
                System.out.println(
                        "You cannot enter " + Grammar.definiteName(loc));
                return new ActionResult(Outcome.NOT_POSSIBLE, 
                        "access to that area is blocked");
            } else {
                getLocation().trigger(Event.EXITED);
                setLocation(loc);
                if (!canSee()) {
                    System.out.println(
                            "It is too dark to see where you are.");
                } else {
                    System.out.println(
                            "You are " + loc.getType().getPreposition()
                            + " " + loc.getName() + ".");
                }
                loc.trigger(Event.ENTERED);
                for (Entity actor: loc.actors()) {
                    if (actor != this ) {
                        actor.trigger(Event.ALERTED);
                    }
                }
                return new ActionResult(Outcome.SUCCESS, 1);
            }
        } else if (!canSee()) {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "you bump into something");
        } else {
            return new ActionResult(Outcome.NOT_POSSIBLE,
                    "there is no such exit");
        }
    }
}
