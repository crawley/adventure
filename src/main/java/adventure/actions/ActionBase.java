package adventure.actions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.BiPredicate;

import adventure.Actor;
import adventure.CompositeItem;
import adventure.Direction;
import adventure.Entity;
import adventure.Item;
import adventure.Person;
import adventure.Shop;
import adventure.actions.ActionResult.Outcome;

public abstract class ActionBase implements Action {

    protected enum Context {
        ITEMS_WORN, ITEMS_HELD, ITEMS_ON_FLOOR, ITEMS_ON_WALLS, 
        WALLS, PORTALS, 
        ACTORS_HERE, ACTORS_ANYWHERE, ITEMS_FOR_SALE;
        
        public List<Item> items(Person actor) {
            switch (this) {
            case ITEMS_WORN: 
                return actor.getItemsWorn();
            case ITEMS_HELD: 
                return actor.getItemsInHand();
            case ITEMS_ON_FLOOR: 
                return actor.canSee() ? 
                    actor.getLocation().getItems() : Collections.emptyList();
            case ITEMS_ON_WALLS: 
                return actor.canSee() ? 
                    actor.getLocation().wallItems() : Collections.emptyList();
            case PORTALS: 
                return actor.canSee() ? 
                    actor.getLocation().portalItems() : Collections.emptyList();
            case ITEMS_FOR_SALE:
                return (actor.getLocation() instanceof Shop) ?
                    ((Shop) actor.getLocation()).itemsForSale() :
                        Collections.emptyList();
            default: 
                return Collections.emptyList();
            }
        }
        
        public List<Actor> actors(Actor actor) {
            switch (this) {
            case ACTORS_HERE:
                return actor.getLocation().actors();
            case ACTORS_ANYWHERE:
                return Actor.allActors();
            default:
                return Collections.emptyList();
            }
        }
    }
    
    private final String verb;
    private final String adjective;
    private final String participle;

    public ActionBase(String verb, String adjective, String participle) {
        this.verb = verb;
        this.adjective = adjective;
        this.participle = participle;
    }

    public String getVerb() {
        return verb;
    }

    public String getAdjective() {
        return adjective;
    }

    public String getParticiple() {
        return participle;
    }
    
    /**
     * Parse a one argument command.
     * @param args the arguments to parse
     * @return the parsed arguments
     * @throws ActionException
     */
    protected String[] parseOne(String[] args) 
            throws ActionException {
        if (args.length == 0) {
            throw new ActionException("What do you want to " + verb + "?");
        } else if (args.length == 1) {
            return args;
        } else {
            throw new ActionException("Too many arguments for " + verb + ".");
        }
    }
    
    /**
     * Parse a zero argument command.
     * @param args the arguments to parse
     * @return the parsed arguments
     * @throws ActionException
     */
    protected String[] parseZero(String[] args) 
            throws ActionException {
        if (args.length != 0) {
            throw new ActionException("No arguments allowed for " + verb + " command.");
        } else {
            return args;
        } 
    }
    
    /**
     * Parse a multi-argument command.
     * @param args the arguments to parse
     * @return the parsed arguments
     * @throws ActionException
     */
    protected String[] parseMulti(String[] args) 
            throws ActionException {
        if (args.length == 0) {
            throw new ActionException("What do you want to " + verb + "?");
        } else {
            return args;
        } 
    }

    /** 
     * Parse a two argument command with optional keywords.  
     * 
     * @param args the arguments to parse
     * @param keywords the optional keywords for this command (possibly empty)
     * @return a 3 element array consisting of the command's 
     * arguments followed by the keyword (or null)
     * 
     * @throws ActionException
     */
    protected String[] parseTwo(String[] args, String ...keywords ) 
            throws ActionException {
        String keyword;
        if (args.length == 0) {
            throw new ActionException("What do you want to " + verb + "?");
        } else if (args.length == 1) {
            keyword = matchedKeyword(args[0], keywords);
            if (keyword != null) {
                throw new ActionException("What do you want to " + verb + "?");
            } else {
                throw new ActionException("What do you want to " 
                        + verb + " the " + args[0] + " " + keyword + "?");
            }
        } else if (args.length == 2) {
            keyword = matchedKeyword(args[1], keywords);
            if (keyword != null) {
                throw new ActionException("What do you want to " 
                        + verb + " the " + args[0] + " " + keyword + "?");
            } else {
                return new String[] {args[0], args[2], null};
            }
        } else {
            keyword = matchedKeyword(args[1], keywords);
            if (keyword != null && args.length == 3) {
                return new String[] {args[0], args[2], keyword};
            }
        }
        throw new ActionException("Too many arguments for " + verb + ".");
    }
    
    private String matchedKeyword(String word, String[] keywords) {
        for (String keyword: keywords) {
            if (word.equals(keyword)) {
                return keyword;
            }
        }
        return null;
    }
    
    /**
     * Parse a one or two argument command separated by an optional keyword.
     * 
     * @param args the arguments to parse
     * @param keywords the optional keywords for this command (possibly empty)
     * @return If there was one argument: a 1 element array.  In the two argument case,
     * a 3 element array consisting of the command's 
     * arguments followed by the keyword (or null)
     * @throws ActionException
     */
    protected String[] parseOneOrTwo(String[] args, String ... keywords) 
            throws ActionException {
        if (args.length == 1) {
            return parseOne(args);
        } else {
            return parseTwo(args, keywords);
        }
    }
    
    protected Direction parseDirection(String word) throws ActionException {
        try {
            return Direction.valueOf(word);
        } catch (IllegalArgumentException ex) {
            throw new ActionException(word + " is not a direction");
        }
    }

    protected Item resolveItem(Person actor, String word, Context ...contexts)
            throws ActionException {
        return resolveItem(actor, word, false, contexts);
    }
    
    protected Item resolveItem(Person actor, String word, 
            boolean includeHidden, Context ...contexts)
            throws ActionException {
        List<Item> items = resolveItems(word, actor, includeHidden, contexts);
        return checkUnique(actor, items, word, wordsForContexts(contexts));
    }
    
    private String wordsForContexts(Context[] contexts) {
        boolean worn = false;
        boolean held = false;
        boolean other = false;
        for (Context context: contexts) {
            held |= (context == Context.ITEMS_HELD);
            worn |= (context == Context.ITEMS_WORN);
            other |= (context != Context.ITEMS_WORN && context != Context.ITEMS_HELD);
        }
        if (other) {
            return null;
        } else if (held) {
            return worn ? "are not holding or wearing" : "are not holding";
        } else if (worn) {
            return "are not wearing";
        } else {
            return null;
        }
    }

    protected <T extends Entity> T checkUnique(Actor actor, 
            List<T> things, String word, String words)
            throws ActionException {
        if (things.isEmpty()) {
            if (actor.canSee()) {
                throw new ActionException(
                        new ActionResult(Outcome.NOT_FOUND, 0, words, word, null));
            } else {
                throw new ActionException(new ActionResult(Outcome.CANNOT_SEE));
            }
        } else if (things.size() > 1) {
            throw new ActionException(
                    new ActionResult(Outcome.NOT_UNIQUE, word, things));
        } else {
            return things.get(0);
        }
    }
    
    protected <T extends Entity> void checkNonempty(Actor actor, 
            List<T> things, String word, String words)
                    throws ActionException {
        if (things.isEmpty()) {
            if (actor.canSee()) {
                throw new ActionException(
                        new ActionResult(Outcome.NOT_FOUND, 0, words, word, null));
            } else {
                throw new ActionException(new ActionResult(Outcome.CANNOT_SEE));
            }
        }
    }

    /**
     * Resolve an item designator in one or more contexts.  This is either an item 
     * abbreviation or an abbreviation and a numeric ordinal separated by a '#' character.
     * 
     * In the former case, the result is all items in the contexts that have the
     * given abbreviation.
     * 
     * In the latter case, the result is the nth element of the filtered list, 
     * where 1 denoting the first element, etc.  If the ordinal part is 
     * empty, non-numeric or out of range, an empty list is returned. 
     * 
     * @param the actor for resolving items held, worn, etc.
     * @param word A word denoting one or more items to be resolved.
     * @param includeHidden If true, include hidden items as candidates
     * @param contexts The contexts to search for the items
     * 
     * @return A list of the items that 'word' resolved to.
     */
    public static List<Item> resolveItems(
            String word, Person actor, boolean includeHidden, Context ...contexts ) {
        List<List<Item>> lists = Arrays.stream(contexts)
                .map((c) -> c.items(actor))
                .toList();
        return includeHidden ? 
                doResolve(word, lists,
                        (i, w) -> i.getAbbrev().equals(w)) :
                doResolve(word, lists,
                        (i, w) -> i.getAbbrev().equals(w) && !i.isHidden());
    }
    
    public static List<Item> resolveItems(
            String word, Person actor, Context ...contexts ) {
        return resolveItems(word, actor, false, contexts);
    }


    public static List<Item> resolveItemsInContainers(
            String word, Person actor, List<? extends Entity> list) {
        List<List<Item>> lists = list.stream()
                .filter((e) -> e instanceof CompositeItem)
                .map((e) -> ((CompositeItem) e).getContents())
                .toList();
        return doResolve(word, lists, 
                (i, w) -> i.getAbbrev().equals(w) && !i.isHidden());
    }

    public static List<Actor> resolveActor(
            Person actor, String word, Context ...contexts ) {
        List<List<Actor>> lists = Arrays.stream(contexts)
                .map((c) -> c.actors(actor))
                .toList();
        return doResolve(word, lists, 
                (a, w) -> (a.getAbbrev().equals(w)
                        || a.getName().equals(w)));
    }

    private static <T extends Entity> List<T> doResolve(
            String word, List<List<T>> lists, BiPredicate<T, String> predicate) {
        String[] parts = word.split("#", 2);
        List<T> filtered = lists.stream()
                .flatMap((l) -> l.stream())
                .filter((e) -> predicate.test(e, parts[0]))
                .toList();
        if (parts.length == 2) {
            List<T> res = new ArrayList<>();
            try {
                int ordinal = Integer.parseInt(parts[1]);
                if (ordinal >= 1 && ordinal <= filtered.size()) {
                    res.add(filtered.get(ordinal - 1));
                }
            } catch (NumberFormatException ex) {
                // continue
            }
            return res;
        } else {
            return filtered;
        }
    }
}
