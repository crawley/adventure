package adventure;

public class Player extends Person {

    public Player(Location location) {
        super(Actor.Kind.PLAYER, "player", "you", 
                "player", "the player (you)", 0L, location, 
                Template.lookup("player"), null, null, 
                20, 10, 0, new Dice(1, 6, 0));
    }
    
    public void onTick() {
        // nothing
    }
}
