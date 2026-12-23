package adventure.actions;

import adventure.Item;
import adventure.Person;
import adventure.Trigger.Event;

public class BuyAction extends ActionBase {
    
    public BuyAction() {
        super("buy", "bought", "bought");
    }

	@Override
	public int perform(Person actor, String[] args) {
        ActionResult res;
        Item item = null;
        try {
            String[] words = parseOne(args);
            item = resolveItem(actor, words[0], true, Context.ITEMS_FOR_SALE);
            Item purseOrCoins = actor.getPurse();
            if (purseOrCoins == null) {
                try {
                    purseOrCoins = resolveItem(actor, "coins", Context.ITEMS_HELD);
                } catch (ActionException ex) {
                    // ignore (here)
                }
            }
            res = actor.buyItem(item, purseOrCoins);
            if (res.isSuccess()) {
                System.out.println("You " + getParticiple() + " " 
                        + Grammar.indefiniteName(item));
                item.trigger(Event.BOUGHT);
            }
        } catch (ActionException ex) {
            res = ex.getActionResult();
        }
        return res.process(actor, item, this);
	}
	
	@Override
    public String describe() {
        return "Buy an item";
    }
}
