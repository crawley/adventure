package adventure.actions;

import adventure.Item;
import adventure.Person;
import adventure.Trigger.Event;

public class ReadAction extends ActionBase {
    
    public ReadAction() {
        super("read", "read", "read");
    }

	@Override
	public int perform(Person actor, String[] args) {
        ActionResult res;
        Item item = null;
        try {
            String[] words = parseOne(args);
            item = resolveItem(actor, words[0], Context.ITEMS_HELD);
            res = actor.readItem(item);
            if (res.isSuccess()) {
//                System.out.println("You " + getParticiple() + " " 
//                        + Grammar.definiteName(item));
                item.trigger(Event.READ);
            }
        } catch (ActionException ex) {
            res = ex.getActionResult();
        }
        return res.process(actor, item, this);
	}
	
	@Override
    public String describe() {
        return "Read an item";
    }
}
