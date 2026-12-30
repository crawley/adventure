package adventure;

import java.util.List;

public class Trigger {
    
    public enum Event {
        TICK, 
        MOVED, SEARCHED, OPENED, CLOSED, DROPPED, ENTERED, EXITED,
        WORN, UNWORN, TAKEN, LOCKED, UNLOCKED, REVEALED, 
        ADDED, REMOVED, CONSUMED, SHARPENED, READ, BOUGHT, SOLD,
        PETTED, ATE, REFUSED, SWITCHED, CLEARED, ATTACKED, DIED, 
        ESCAPED, ALERTED
    }
    
    private final List<Event> events;
    private final List<Triggered> actions;
    private final boolean override;
    
    public Trigger(List<Event> events, List<Triggered> actions, boolean override) {
        this.actions = actions;
        this.events = events;
        this.override = override;
    }

    public List<Event> getEvents() {
        return events;
    }

    public List<Triggered> getActions() {
        return actions;
    }

    public boolean isOverride() {
        return override;
    }
}
