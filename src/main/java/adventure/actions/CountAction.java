package adventure.actions;

import adventure.Item;
import adventure.Person;

public class CountAction extends ActionBase {
    
    public CountAction() {
        super("count", "counted", "counted");
    }

	@Override
	public int perform(Person actor, String[] args) {
        ActionResult res;
        Item item = null;
        try {
            String[] words = parseOne(args);
            item = resolveItem(actor, words[0], Context.ITEMS_HELD);
            res = actor.countItem(item);
        } catch (ActionException ex) {
            res = ex.getActionResult();
        }
        return res.process(actor, item, this);
	}
	
	@Override
    public String describe() {
        return "Count a collection of coins";
    }
}
