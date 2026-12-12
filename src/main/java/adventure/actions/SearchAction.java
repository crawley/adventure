package adventure.actions;

import adventure.Item;
import adventure.Person;
import adventure.Trigger.Event;

public class SearchAction extends ActionBase {
    
    public SearchAction() {
        super("search", "searched", "search");
    }

	@Override
	public int perform(Person actor, String[] args) {
        ActionResult res;
        Item item = null;
        try {
            String[] words = parseOne(args);
            item = resolveItem(actor, words[0], 
                    Context.ITEMS_HELD, Context.ITEMS_ON_FLOOR, 
                    Context.ITEMS_ON_WALLS);
            res = actor.searchItem(item);
            if (res.isSuccess()) {
                System.out.println("Your search of " 
                        + Grammar.definiteName(item) 
                        + " revealed something");
                item.trigger(Event.REVEALED);
            }
        } catch (ActionException ex) {
            res = ex.getActionResult();
        }
        return res.process(actor, item, this);
	}
	
	@Override
    public String describe() {
        return "Search an item or location";
    }
}
