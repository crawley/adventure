package adventure;

/**
 * Coins are a special kind of item that represent a collection of
 * coins.  They differ from other items in that they can be split and
 * merged.
 */
public class Coins extends Item {
    private int gold;
    private int silver;
    private int copper;
    
    private static int counter = 1;
    
    public Coins(int gold, int silver, int copper) {
        super(generateLabel(), "a collection of coins", "coins", 
                null, Item.TAKEABLE, null, null, null);
        this.gold = gold;
        this.silver = silver;
        this.copper = copper;
    }

    public int getGold() {
        return gold;
    }

    public int getSilver() {
        return silver;
    }

    public int getCopper() {
        return copper;
    }
    
    // TODO override getName and getDescription to return a suitably
    // vague description ... depending the number of each coin.  The
    // player needs to count them to get an accurate answer.  
    
    public void merge(Coins other) {
        if (this == other) {
            throw new AssertionError("merging with self");
        }
        gold += other.gold;
        silver += other.silver;
        copper += other.copper;
        other.gold = other.silver = other.copper = 0;
        other.destroy();
    }

    private static synchronized String generateLabel() {
        return "coins-" + (counter++);
    }
}
