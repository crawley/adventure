package adventure;

public class Player extends Person {

    public Player(Location location) {
        super(Actor.Kind.PLAYER, "player", "you", 
                "player", "the player (you)", 0L, location, 
                Template.lookup("player"), null, null, 
                Arena.getArena().lookupSpecies("commoner").getStatsBlock().toStats());
    }
    
    @Override
    public void onTick() {
        // nothing
    }
    
    @Override
    public int getWeaponProficiencyBonus(Item weapon) {
        Property prop = properties.lookup("trained");
        if (prop == null) {
            return 0;
        }
        String value = prop.stringValue();
        if (weapon.getAbbrev().equals(value)) {
            return this.getStats().getProficiencyBonus();
        } else {
            return 0;
        }
    }
}
