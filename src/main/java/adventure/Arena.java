package adventure;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Stack;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.text.StringTokenizer;
import org.apache.commons.text.matcher.StringMatcher;
import org.apache.commons.text.matcher.StringMatcherFactory;
import org.yaml.snakeyaml.Yaml;

import adventure.Category.Kind;
import adventure.Entity.FlagDescriptor;
import adventure.Exit.ExitType;
import adventure.Item.ItemKind;
import adventure.Location.LocationType;
import adventure.Person.Skill;
import adventure.Trigger.Event;
import adventure.Triggered.Verb;

public class Arena {
	
    private final Map<String, Location> allLocations;
    private final Map<String, Actor> allActors;
    private final Map<String, Species> allSpecies;
    private final Associations associations;
	private final String startLabel;
	
	private Player player;
	private Stack<String> context;
	
	private static Arena theArena;
	private static final Random random = new Random();
	
	public static Arena getArena() {
	    return theArena;
	}
	
	public Species lookupSpecies(String name) {
	    return allSpecies.get(name);
	}
	
	public Arena (String startLabel) {
		this.allLocations = new HashMap<>();
        this.allActors = new HashMap<>();
        this.allSpecies = new HashMap<>();
		this.associations = new Associations();
		this.startLabel = startLabel;
		theArena = this;
	}
	
    public void makeExit(ExitType type, String from, String to, 
	        Item portal, String directions, int distance, String desc) {
		Location fromLoc = parseLocationReference(from);
		Location toLoc = parseLocationReference(to);
        Direction[] dirs = parseDirections(directions);
        Vista exit = new Exit(type, dirs, portal, toLoc, distance, desc);
        fromLoc.addVista(exit);
	}

    private Direction[] parseDirections(String directions) {
        Direction[] dirs = Arrays.stream(directions.split("\\s+"))
                .map((s) -> parseDirection(s))
                .toArray(Direction[]::new);
        return dirs;
    }
    
    private Direction parseDirection(String s) {
        try {
            return Direction.valueOf(s);
        } catch (IllegalArgumentException ex) {
            throw new ArenaException(
                    "Invalid direction '" + s + "'", context);
        }
    }
    
    public void makeExits(ExitType type, String from, String to, Item portal,
	        String forward, String back, int distance, String description) {
		makeExit(type, from, to, portal, forward, distance, description);
		makeExit(type, to, from, portal, back, distance, description);
	}
	
	public Item makeItem(ItemKind kind, String location, String label, 
	        String name, String abbrev, String description, long flags, 
	        Category base, List<Trigger> triggers, PropertySet props) {
	    if (abbrev == null) {
	        abbrev = label;
	    }
	    Item item = (!ItemKind.SIMPLE.equals(kind)) ?
                new CompositeItem(label, name, abbrev, description, 
                        flags, base, triggers, props, kind) :
	            new Item(label, name, abbrev, description,
	                    flags, base, triggers, props);
	    placeAtLocation(item, location);
        return item;
	}
	
	private void placeAtLocation(Item item, String location) {
	    if (location != null) {
            String[] parts = location.split("#", 2);
            Location loc = parseLocationReference(parts[0]);
            if (parts.length == 1) {
                loc.addItem(item);
            } else {
                Direction dir = Direction.valueOf(parts[1]);
                Optional<Vista> opt = loc.getAllVistas().stream()
                        .filter((v) -> v.matchesDirection(dir))
                        .findFirst();
                Vista vista;
                if (opt.isPresent() && (vista = opt.get()) instanceof Wall) {
                    ((Wall) vista).getItemsOnWall().add(item);
                } else {
                    throw new ArenaException(
                            "no wall '" + location + "' found", context);
                }
            }
        }
	}
	
	public Actor makeActor(String label, String kind, String location, 
	        String name, String abbrev, String description, long flags, 
	        List<Trigger> triggers, PropertySet props, 
	        Species species, List<Skill> skills) { 
	    Location loc = location == null ? 
	            null : parseLocationReference(location);
	    Actor.Kind actorKind = Actor.Kind.valueOf(kind);
	    Actor actor = switch (actorKind) {
	    case NPC -> new Person(
	            actorKind, label, name, abbrev, description, flags, loc, 
	            triggers, props, species, null, skills);
	    case PET -> new Pet(
	            actorKind, label, name, abbrev, description, flags, loc, 
	            triggers, props, species, null);
	    case MONSTER -> new Monster(
                actorKind, label, name, abbrev, description, flags, loc, 
                triggers, props, species, null);
	    default -> throw new UnsupportedOperationException(
	            "creating a " + actorKind);
	    };
	    allActors.put(label, actor);
	    return actor;
	}
	
	public void addActor(Actor actor) {
	    String label = actor.getLabel();
	    if (allActors.get(label) != null) {
	        throw new ArenaException(
	                "Actor with label '" + label + "' already exists", 
	                context);
	    }
	    allActors.put(label, actor);
	}
	
	private Location parseLocationReference(Object data) {
	    Location loc = allLocations.get(data);
        if (loc == null) {
            throw new ArenaException("location '" + data + "' not found", context);
        }
        return loc;
    }

    public Location getStart() {
		Location start = allLocations.get(startLabel);
		if (start == null) {
			throw new ArenaException(
			        "start location '" + startLabel + "' not found", context);
		}
		return start;
	}
    
    public List<Actor> getAllActors() {
        return new ArrayList<>(allActors.values());
    }
	
	public Associations getAssociations() {
	    return associations;
	}
	
	public static Arena load(InputStream is) {
		Yaml yaml = new Yaml();
		Map<String, Object> loaded = yaml.load(is);
		
		Arena arena = new Arena((String) loaded.get("start"));
		arena.parseAll(loaded);
		return arena;
	}

    @SuppressWarnings("unchecked")
    private void parseAll(Map<String, Object> loaded) {
        context = new Stack<>();
		parseCategories(loaded, "location_categories", Category.Kind.LOCATION);
		parseCategories(loaded, "actor_categories", Category.Kind.ACTOR);
		parseCategories(loaded, "item_categories", Category.Kind.ITEM);

        List<Object> genera = (List<Object>) loaded.get("genera");
        context.push("genera");
        for (Object data: genera) {
            Map<String, Object> speciesData = (Map<String, Object>) data;
            String label = getString(speciesData, "species");
            context.push(label);
            StatsBlock statsBlock = new StatsBlock(
                    getInteger(speciesData, "str"),
                    getInteger(speciesData, "dex"),
                    getInteger(speciesData, "cha"),
                    getInteger(speciesData, "wis"),
                    getInteger(speciesData, "int"),
                    getInteger(speciesData, "con"),
                    getFloat(speciesData, "cr"),
                    Dice.valueOf(getString(speciesData, "damage")),
                    getInteger(speciesData, "attack"),
                    getInteger(speciesData, "ac"),
                    getInteger(speciesData, "hp"),
                    getInteger(speciesData, "xp"));
            String description = getString(speciesData, "description");
            List<Trigger> triggers = parseTriggers(speciesData);
            PropertySet properties = parseProperties(speciesData);
            Category base = parseBaseReference(speciesData);
            long flags = parseFlags(
                    getOptString(speciesData, "flags"), "category", 
                    Item.ITEM_FLAGS, Actor.ACTOR_FLAGS, Location.LOCATION_FLAGS);
            Species species = new Species(label, base, description, flags, triggers, properties, statsBlock);
            allSpecies.put(label, species);
            context.pop();
        }
        context.pop();

		List<Object> locations = (List<Object>) loaded.get("locations");
        context.push("locations");
		for (Object data: locations) {
		    Location location = parseLocation(data);
	        allLocations.put(location.getLabel(), location);
		}
		context.pop();
		
        List<Object> exits = (List<Object>) loaded.get("exits");
        context.push("exits");
		for (Object data: exits) {
			Map<String, Object> exitData = (Map<String, Object>) data;
			String from = getString(exitData, "from");
            String to = getString(exitData, "to");
			context.push(from + "->" + to);
            Item portal = parsePortal(exitData);
            String forwards = getString(exitData, "forwards");
            String backwards = getOptString(exitData, "backwards");
            int distance = getInteger(exitData, "distance");
            String description = getOptString(exitData, "description");
            ExitType type = ExitType.valueOf(getString(exitData, "type"));
            if (backwards != null) {
				makeExits(type, from, to, portal, forwards, backwards,
						distance, description);
			} else {
				makeExit(type, from, to, portal, forwards, 
				        distance, description);
			}
            context.pop();
		}
		context.pop();
				
	    parseItems(loaded, "items");
	    	    
	    List<Object> creatures = (List<Object>) loaded.get("creatures");
	    context.push("creatures");
	    for (Object data: creatures) {
	        parseActor(data);
	    }
	    context.pop();
	    
	    List<Object> associationData = (List<Object>) loaded.get("associations");
        context.push("associations");
	    for (Object relationData: associationData) {
	        Map<String, Object> data = (Map<String, Object>) relationData;
	        associations.addRelationship(
	                getString(data, "relation"), 
	                getString(data, "entity1"), 
	                getString(data, "entity2"));
	    }
        context.pop();

        if (!context.isEmpty()) {
            throw new AssertionError("stack not empty");
        }
	}
	
	@SuppressWarnings("unchecked")
	private Entity parseActor(Object data) {
	    Map<String, Object> creatureData = (Map<String, Object>) data;
	    String label = getString(creatureData, "label");
	    context.push(label);
        long flags = parseFlags(
                getOptString(creatureData, "flags"), "actor", 
                Actor.ACTOR_FLAGS);
        List<Trigger> triggers = parseTriggers(creatureData);
        PropertySet props = parseProperties(creatureData);
        Species species = parseSpeciesReference(creatureData);
        List<Skill> skills = parseSkills(creatureData);
        Actor actor = makeActor(
                label, 
                getString(creatureData, "kind"), 
                getOptString(creatureData, "location"), 
                getString(creatureData, "name"), 
                getOptString(creatureData, "abbrev"), 
                getOptString(creatureData, "description"),
                flags,
                triggers,
                props,
                species,
                skills);
        if (actor instanceof Person) {
            Person person = (Person) actor;
            List<Item> items = parseItems(creatureData, "wears");
            person.getItemsWorn().addAll(items);
            items = parseItems(creatureData, "holds");
            person.getItemsInHand().addAll(items);
        }
        context.pop();
        return actor;
	}
	
	@SuppressWarnings("unchecked")
    private Location parseLocation(Object data) {
	    Map<String, Object> locData = (Map<String, Object>) data;
	    String label = getString(locData, "label");
	    context.push(label);
	    String name = getString(locData, "name");
	    String abbrev = getOptString(locData, "abbrev");
	    String description = getString(locData, "description");
	    long flags = parseFlags(
	            getOptString(locData, "flags"), "location", 
	            Location.LOCATION_FLAGS);
	    LocationType kind = 
	            LocationType.valueOf(getString(locData, "type"));
	    Category base = parseBaseReference(locData);
	    List<Trigger> triggers = parseTriggers(locData);
	    PropertySet properties = parseProperties(locData);
	    
	    Location location = switch (kind) {
	    case SHOP -> new Shop(kind, label, name, abbrev, description, 
	            flags, base, triggers, properties);
	    default -> new Location(kind, label, name, abbrev, description, 
	            flags, base, triggers, properties);
	    };
	    
	    if (kind == LocationType.SHOP) {
	        Object keeperData = locData.get("shopkeeper");
	        if (keeperData != null) {
	            context.push("shopkeeper");
	            Person shopkeeper = (Person) this.parseActor(keeperData);
	            ((Shop) location).setShopkeeper(shopkeeper);
	            shopkeeper.setLocation(location);
	            context.pop();
	        }
	    }

	    parseWalls(locData).forEach(w -> location.addVista(w));
	    parseVistas(locData).forEach(w -> location.addVista(w));

	    context.pop();
	    return location;
	}
	
	@SuppressWarnings("unchecked")
    private List<Wall> parseWalls(Map<String, Object> data) {
	    List<Map<String, Object>> wallData = 
                (List<Map<String, Object>>) data.get("walls");
	    context.push("walls");
	    List<Wall> res = new ArrayList<>();
	    if (wallData != null) {
	        for (Map<String, Object> wall: wallData) {
	            Direction[] directions = 
	                    parseDirections(getString(wall, "direction"));
	            for (Direction direction: directions) {
	                res.add(new Wall(
	                        direction,
	                        getString(wall, "name"), 
	                        getString(wall, "description"),
	                        getOptBoolean(wall, "far", false)));
	            }
	        }
	    }
	    context.pop();
	    return res;
	}
	
	@SuppressWarnings("unchecked")
    private List<Vista> parseVistas(Map<String, Object> data) {
	    List<Map<String, Object>> vistaData = 
	            (List<Map<String, Object>>) data.get("vistas");
        context.push("vistas");
	    List<Vista> res = new ArrayList<>();
	    if (vistaData != null) {
	        for (Map<String, Object> vista: vistaData) {
	            Direction[] directions = 
	                    parseDirections(getString(vista, "direction"));
	            for (Direction direction: directions) {
	                res.add(new Vista(direction, 
	                        getString(vista, "description"),
	                        getOptBoolean(vista, "far", false)));
	            }
	        }
	    }
        context.pop();
	    return res;
	}

    private List<Skill> parseSkills(Map<String, Object> creatureData) {
        String skillsStr = (String) getOptString(creatureData, "skills");
        if (skillsStr == null) {
            return Collections.emptyList();
        } else {
            return Arrays.stream(skillsStr.split(" "))
                    .map(s -> Skill.valueOf(s))
                    .toList();
        }
    }

    @SuppressWarnings("unchecked")
    private void parseCategories(Map<String, Object> data, 
            String tag, Kind kind) {
        List<Object> templates = (List<Object>) data.get(tag);
        if (templates == null) {
            return;
        }
        context.push(tag);
        for (Object obj: templates) {
            Map<String, Object> templateData = (Map<String, Object>) obj;
            String label = getString(templateData, "label");
            context.push(label);
            List<Trigger> triggers = parseTriggers(templateData);
            PropertySet properties = parseProperties(templateData);
            Category base = parseBaseReference(templateData);
            long flags = parseFlags(
                    getOptString(templateData, "flags"), "category", 
                    Item.ITEM_FLAGS, Actor.ACTOR_FLAGS, Location.LOCATION_FLAGS);
            if (kind == Kind.LOCATION) {
                LocationCategory lc = new LocationCategory(
                        label, (LocationCategory) base, flags, triggers, properties);
                parseWalls(templateData).forEach(w -> lc.addVista(w));
                parseVistas(templateData).forEach(w -> lc.addVista(w));
            } else {
                new Category(kind, label, base, flags, triggers, properties);
            }
            context.pop();
        }
        context.pop();
    }

    private Category parseBaseReference(Map<String, Object> data) {
        String name = getOptString(data, "base");
        Category base = (name == null) ? null : Category.lookup(name);
        return base;
    }
    
    private Species parseSpeciesReference(Map<String, Object> data) {
        String name = getOptString(data, "species");
        Category base = (name == null) ? null : Category.lookup(name);
        return (Species) base;
    }

    @SuppressWarnings("unchecked")
    private PropertySet parseProperties(Map<String, Object> data) {
        PropertySet props = new PropertySet();
        List<Object> propsData = (List<Object>) data.get("properties");
        if (propsData != null) {
            for (Object obj: propsData) {
                Map<String, Object> propData = (Map<String, Object>) obj;
                Property prop;
                String propString = getOptString(propData, "prop");
                if (propString == null) {
                    String name = getString(propData, "name");
                    String type = getString(propData, "type");
                    prop = switch (type) {
                    case "boolean" -> new BooleanProperty(name, 
                            getBoolean(propData, "initial"));
                    case "string" -> new StringProperty(name, 
                            getString(propData, "initial"));
                    case "int" -> new IntegerProperty(name, 
                            getInteger(propData, "initial"), 
                            getOptInteger(propData, "min", Integer.MIN_VALUE), 
                            getOptInteger(propData, "max", Integer.MAX_VALUE));
                    case "float" -> new FloatProperty(name, 
                            getFloat(propData, "initial"), 
                            getOptFloat(propData, "min", Float.MIN_VALUE), 
                            getOptFloat(propData, "max", Float.MAX_VALUE));
                    default ->
                    throw new ArenaException(
                            "property type '" + type + "' not recognized", context);
                    };
                } else {
                    prop = parseProperty(propString);
                }
                props.add(prop);
            }
        }
        return props;
    }

    /**
     * Parse a property specification string of the form:
     * <code>
     *    <type> <name>
     * or 
     *    <type> <name> = <init>
     * </code>
     * where <code><type></code> is the property type with optional bounds,
     * <code><name></code> is the property name, and 
     * <code><init></code> is the property's initial value depending on the 
     * type.  The syntax for bounds is of the form:
     * <code>
     *    <type-name>[<number>]
     *    <type-name>[<number>,<number>]
     * or 
     *    <type-name>[,<number>]
     * </code>
     * and <code><number></code> is an integer or float value depending on 
     * the type that denotes the lower or upper bound.
     * 
     * @param propString 
     * 
     * @return a Property instance.
     */
    public Property parseProperty(String propString) {
        
        /**
         * Matcher that matches a sequence of characters, each of which is
         * present in the <code>chars</code> character set.
         */
        class MultiCharMatcher implements StringMatcher {
            
            private final char[] chars;

            public MultiCharMatcher(char ... chars) {
                this.chars = chars;
            }

            @Override
            public int isMatch(char[] buffer, int start, int bufferStart, int bufferEnd) {
                int i;
                for (i = start; i < bufferEnd; i++) {
                    boolean found = false;
                    for (char ch: chars) {
                        if (ch == buffer[i]) {
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        break;
                    }
                }
                return i - start;
            }
        }
        
        StringTokenizer st = new StringTokenizer(propString, 
                new MultiCharMatcher('\n', '\r', '\t', ' '),
                StringMatcherFactory.INSTANCE.quoteMatcher());
        st.setEmptyTokenAsNull(false);
        st.setIgnoreEmptyTokens(false);
        
        String type = st.nextToken();
        String name = st.nextToken();
        if (type == null || name == null) {
            throw new ArenaException(
                    "expected <type> <name> in property spec '" 
                            + propString + "'", context);
        }
        String init = null;
        String eq = st.nextToken();
        if (eq != null) {
            if (eq.equals("=")) {
                if (!st.hasNext()) {
                    throw new ArenaException(
                            "expected <init> value after '=' in property spec '" 
                                    + propString + "'", context);
                }
                init = st.nextToken();
                if (st.hasNext()) {
                    throw new ArenaException(
                            "unexpected token(s) after '"
                                    + init + "' in property spec '" 
                                    + propString + "'", context);
                }
                
            } else {
                throw new ArenaException(
                        "expected '=' after <name> in property spec '" 
                                + propString + "'", context);
            }
        }
        
        Pattern typePattern = 
                Pattern.compile("^([a-z]+)\\[([0-9.-]+)?(,[0-9.-]+)?\\]$");
        Matcher matcher = typePattern.matcher(type);
        String minString = null;
        String maxString = null;
        if (matcher.matches()) {
            type = matcher.group(1);
            minString = matcher.group(2);
            maxString = matcher.group(3);
            if (maxString != null) {
                maxString = maxString.substring(1);
            }
        }
        
        Property prop;
        switch (type) {
        case "boolean":
            if (minString != null || maxString != null) {
                throw new ArenaException(
                        "bounds not allowed in 'boolean' property spec '" 
                                + propString + "'", context);
            }
            boolean initBoolean = (init == null) ? false : 
                parseBoolean(name, init);
            prop = new BooleanProperty(name, initBoolean);
            break;
        case "string": 
            if (minString != null || maxString != null) {
                throw new ArenaException(
                        "bounds not allowed in 'string' property spec '" 
                                + propString + "'", context);
            }
            prop = new StringProperty(name, init);
            break;
        case "int":
            int minInt = (minString == null) ? Integer.MIN_VALUE :
                parseInteger("min", minString);
            int maxInt = (maxString == null) ? Integer.MAX_VALUE :
                parseInteger("max", maxString);
            int initInt = (init == null) ? 0 : parseInteger(name, init);
            prop = new IntegerProperty(name, initInt, 
                    minInt, maxInt);
            break;
        case "float":
            double minDouble = (minString == null) ? Double.MIN_VALUE :
                parseFloat("min", minString);
            double maxDouble = (maxString == null) ? Double.MAX_VALUE :
                parseFloat("max", maxString);
            double initDouble = (init == null) ? 0.0 : parseFloat(name, init);
            prop = new FloatProperty(name, initDouble,
                    minDouble, maxDouble);
            break;
        default:
            throw new ArenaException(
                    "property type '" + type + "' not recognized", context);
        };
        return prop;
    }

    private Item parsePortal(Map<String, Object> exitData) {
        Object portalData = exitData.get("portal");
        if (portalData == null) {
            return null;
        } else {
            return parseItem(portalData);
        }
    }

    @SuppressWarnings("unchecked")
    private List<Item> parseItems(Map<String, Object> data, String tag) {
        List<Item> items = new ArrayList<>();
        List<Object> itemsData = (List<Object>) data.get(tag);
        if (itemsData != null) {
            context.push(tag);
            for (Object itemData: itemsData) {
                items.add(parseItem(itemData));
            }
            context.pop();
        }
        return items;
    }

    @SuppressWarnings("unchecked")
    private Item parseItem(Object data) {
        Map<String, Object> itemData = (Map<String, Object>) data;
        // Coins have a special syntax
        String coinString = getOptString(itemData, "coins");
        if (coinString != null) {
            String[] parts = coinString.trim().split("\\s+");
            if (parts.length != 3) {
                throw new ArenaException(
                        "coinage '" + coinString + "' not recognized", context);
            }
            int gold = parseInteger("gold", parts[0]);
            int silver = parseInteger("silver", parts[1]);
            int copper = parseInteger("copper", parts[2]);
            Coins coins = new Coins(gold, silver, copper);
            String location = getOptString(itemData, "location");
            placeAtLocation(coins, location);
            return coins;
        }
        // Regular stuff
        String label = getString(itemData, "label");
        context.push(label);
        long flags = parseFlags(
                getOptString(itemData, "flags"), "item", 
                Item.ITEM_FLAGS);
        List<Trigger> triggers = parseTriggers(itemData);
        PropertySet props = parseProperties(itemData);
        Category base = parseBaseReference(itemData);
        ItemKind kind = parseItemKind(itemData);
        Item item = makeItem(
                kind, 
                getOptString(itemData, "location"), 
                label, 
                getString(itemData, "name"), 
                getOptString(itemData, "abbrev"), 
                getOptString(itemData, "description"), 
                flags, base, triggers, props);
        if (!ItemKind.SIMPLE.equals(kind)) {
            List<Item> items = parseItems(itemData, "contents");
            ((CompositeItem) item).addAllItems(items);
        }
        context.pop();
        return item;
    }

    private ItemKind parseItemKind(Map<String, Object> itemData) {
        String kind = getOptString(itemData, "kind");
        if (kind == null) {
            return ItemKind.SIMPLE;
        } else {
            return ItemKind.valueOf(kind);
        }
    }

    private String getString(Map<String, Object> data, String tag) {
        return getString(data, tag, false);
    }
    
    private String getOptString(Map<String, Object> data, String tag) {
        return getString(data, tag, true);
    }
    
    private String getString(
            Map<String, Object> data, String tag, boolean optional) {
        Object obj = data.get(tag);
        if (obj == null) {
            if (optional) {
                return null;
            } else {
                throw new ArenaException("missing '" + tag + "' attribute", context);
            }
        } else if (obj instanceof String) {
            return ((String) obj).trim();
        } else if (obj instanceof Number) {
            return obj.toString();
        } else {
            throw new ArenaException("expected '" + tag 
                    + "' to be a simple attribute (not a " 
                    + obj.getClass() + ")", context);
        }
    }

    private boolean getBoolean(Map<String, Object> data, String tag) {
        return parseBoolean(tag, getString(data, tag));
    }
    
    private boolean getOptBoolean(Map<String, Object> data, 
            String tag, boolean defaultValue) {
        String value = getOptString(data, tag);
        if (value == null) {
            return defaultValue;
        } else {
            return parseBoolean(tag, value);
        }
    }

    private boolean parseBoolean(String tag, String value) {
        switch (value.trim().toUpperCase()) {
        case "Y", "YES", "TRUE", "1": return true;
        case "N", "NO", "FALSE", "0": return false;
        default:
            throw new ArenaException(
                    "expected a boolean for '" + tag + "'", context);
        }
    }
    
    private int getInteger(Map<String, Object> data, String tag) {
        return parseInteger(tag, getString(data, tag));
    }
    
    private int parseInteger(String tag, String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new ArenaException(
                    "expected an integer for '" + tag + "'", 
                    ex, context);
        }
    }
    
    private int getOptInteger(Map<String, Object> data, 
            String tag, int defaultValue) {
        String value = getOptString(data, tag);
        if (value == null) {
            return defaultValue;
        } else {
            return parseInteger(tag, value);
        } 
    }
    
    private double getFloat(Map<String, Object> data, String tag) {
        return parseFloat(tag, getString(data, tag));
    }

    private double parseFloat(String tag, String value) {
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException ex) {
            throw new ArenaException(
                    "expected a double for '" + tag + "'", 
                    ex, context);
        }
    }
    
    private double getOptFloat(Map<String, Object> data, 
            String tag, double defaultValue) {
        String value = getOptString(data, tag);
        if (value == null) {
            return defaultValue;
        } 
        return parseFloat(tag, value);
    }
    
    @SuppressWarnings("unchecked")
    private List<Trigger> parseTriggers(Map<String, Object> itemData) {
        List<Trigger> triggers = new ArrayList<>();
        List<Object> data = (List<Object>) itemData.get("triggers");
        if (data != null) {
            for (Object obj: data) {
                Map<String, Object> triggerData = (Map<String, Object>) obj;
                List<Event> events = parseEvents(getString(triggerData, "events"));
                if (events.isEmpty()) {
                    throw new ArenaException(
                            "a trigger must include some events", context);
                }
                List<Triggered> actions = parseActions(
                        (List<Object>) triggerData.get("actions"));
                boolean override = getOptBoolean(triggerData, "override", false);
                Trigger trigger = new Trigger(events, actions, override);
                triggers.add(trigger);
            }
        }
        return triggers;
    }

    @SuppressWarnings("unchecked")
    private List<Triggered> parseActions(List<Object> actionsData) {
        List<Triggered> actions = new ArrayList<>();
        for (Object data: actionsData) {
            Map<String, Object> actionData = (Map<String, Object>) data;
            Triggered action = new Triggered(
                    getOptString(actionData, "target"),
                    getOptString(actionData, "arg"),
                    getOptString(actionData, "arg2"),  
                    parseVerb(getString(actionData, "verb")), 
                    getOptString(actionData, "message"), 
                    !getOptBoolean(actionData, "onetime", false));
            actions.add(action);
        }
        return actions;
    }

    private Verb parseVerb(String string) {
        return Verb.valueOf(string.toUpperCase());
    }

    private List<Event> parseEvents(String string) {
        String[] words = (string == null ? "" : string).split("\\s+");
        return Stream.of(words)
                .map(String::toUpperCase)
                .map(Event::valueOf).collect(Collectors.toList());
    }

    private long parseFlags(String flagString, String kind,
            @SuppressWarnings("unchecked") Map<String, FlagDescriptor> ... maps) {
        long flags = 0L;
        if (flagString != null) {
            String[] words = flagString.split("\\s+");
            for (String word: words) {
                FlagDescriptor flag = null;
                for (Map<String, FlagDescriptor> map: maps) {
                    if (flag == null) {
                        flag = map.get(word.toUpperCase());
                    }
                }
                if (flag == null) {
                    throw new ArenaException(
                            "unknown " + kind + " flag '" + word + "'", context);
                }
                flags |= flag.flag();
            }
        }
        return flags;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }
    
    public Player getPlayer() {
        return this.player;
    }

    public static Random getRandom() {
        return random;
    }

    public static void setSeed(long seed) {
        random.setSeed(seed);
    }

}
