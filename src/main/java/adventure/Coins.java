package adventure;

/**
 * Coins are a special kind of item that represent a collection of
 * coins.  They differ from other items in that they can be split and
 * merged.
 * 
 * TODO - Add a general 'AggregatedItem' superclass?
 */
public class Coins extends Item {
    private int gold;
    private int silver;
    private int copper;
    private boolean counted = false;
    
    private static int sequenceNo = 1;
    
    public Coins(int gold, int silver, int copper) {
        super(generateLabel(), "a collection of coins", "coins", 
                null, Item.TAKEABLE, null, null, null);
        if (gold < 0 || silver < 0 || copper < 0 ||
                gold + silver + copper == 0) {
            throw new EntityException("Nonsensical coinage: " 
                + gold + " " + silver + " " + copper);
        }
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
    
    public int getCount() {
        return gold + silver + copper;
    }
    
    public void counted() {
        this.counted = true;
    }
    
    @Override
    public String getName() {
        if (counted) {
            return formatCoins(getCount());
        } else {
            return "a collection of coins";
        }
    }

    @Override
    /**
     * Describe the collection of coins.  To get an accurate
     * count, the player needs to 'count' them.
     */
    public String getDescription() {
        int nosCoins = getCount();
        if (counted || nosCoins < 10) {
            return (nosCoins == 1 ? "just " : "a collection of ")
                    + formatCoins(nosCoins);
        } else if (nosCoins < 20) {
            return "roughly a handfull of coins";
        } else {
            return "a substantial number of coins";
        }
    }

    private String formatCoins(int nosCoins) {
        StringBuilder sb = new StringBuilder();
        if (gold > 0) {
            sb.append(gold + " gold");
        }
        if (silver > 0) {
            if (gold != 0) {
                sb.append(copper == 0 ? ", " : " and ");
            }
            sb.append(silver + " silver");
        }
        if (copper > 0) {
            if (gold + silver > 0) {
                sb.append(" and ");
            }
            sb.append(copper + " copper");
        }
        sb.append(nosCoins > 1 ? " coins" : "coin"); 
        return sb.toString();
    }
    
    public void merge(Coins other) {
        if (this == other) {
            throw new AssertionError("merging with self");
        }
        gold += other.gold;
        silver += other.silver;
        copper += other.copper;
        counted = counted & other.counted;
        other.gold = other.silver = other.copper = 0;
        other.destroy();
    }

    private static synchronized String generateLabel() {
        return "coins-" + (sequenceNo++);
    }
}
