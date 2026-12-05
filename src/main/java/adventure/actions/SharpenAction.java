package adventure.actions;

import adventure.Direction;
import adventure.Entity;
import adventure.Exit;
import adventure.Item;
import adventure.Location;
import adventure.Person;
import adventure.Trigger.Event;
import adventure.actions.ActionResult.Outcome;

public class SharpenAction extends ActionBase {
    
    public SharpenAction() {
        super("sharpen", "sharpened", "sharpened");
    }

    @Override
    public int perform(Person actor, String[] args) {
        ActionResult res;
        Item target = null;
        try {
            String[] words = parseTwo(args, "with");
            target = resolveItem(actor, words[0], Context.ITEMS_HELD);
            Item tool = resolveItem(actor, words[1], Context.ITEMS_HELD);
            res = target.sharpenWith(tool);
            if (res.isSuccess()) {
                target.trigger(Event.SHARPENED);
                System.out.println("You " + getParticiple() + " " 
                        + Grammar.definiteName(target));
            }
        } catch (ActionException ex) {
            res = ex.getActionResult();
        }
        return res.process(actor, target, this);
    }
            
    @Override
    public String describe() {
        return "Sharpen an edged weapon or tool";
    }
}
