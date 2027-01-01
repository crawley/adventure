package adventure;

public class Exit extends Vista {
    
    public enum ExitType {
        ROOM, DOORWAY, ENTRANCE, PASSAGEWAY, STAIRWAY, LADDER,
        STEP, PATHWAY, GATEWAY, TRACKWAY, ROADWAY;
    }

    private final Item portal;
    private final Location to;
    private final ExitType type;
    private final int distance;

    /**
     * An Exit represents a "link" from a Location in the Arena to another 
     * Location.  Exits are attached to locations, and may have an associated
     * "portal". 
     * 
     * @param type the type of Exit; e.g. DOORWAY, PATH, etcetera.
     * @param directions one or more directions that an Actor can take to
     * travers the exit.
     * @param portal a portal (or null)
     * @param to the destination of the exit
     * @param distance the distance in feet to traverse the exit
     * @param description an optional description for the exit
     */
    public Exit(ExitType type, Direction[] directions, Item portal, Location to,
            int distance, String description) {
        super(directions, description, false);
        this.portal = portal;
        this.to = to;
        this.type = type;
        this.distance = distance;
    }

    /**
     * The exit's portal; e.g. a door that can be open or closed, or some kind of barrier.
     * 
     * @return
     */
    public Item getPortal() {
        return portal;
    }

    /**
     * The location that the exit goes to.
     * 
     * @return
     */
    public Location getTo() {
        return to;
    }

    /**
     * The type of Exit; e.g. DOORWAY, PATH, etcetera.
     * @return
     */
    public ExitType getType() {
        return type;
    }

    /**
     * The distance (in feet) to traverse the exit.
     */
    public int getDistance() {
        return distance;
    }

    public boolean isHidden() {
        return portal != null && portal.isHidden();
    }
}
