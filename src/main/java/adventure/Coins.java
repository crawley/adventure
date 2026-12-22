package adventure;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
            throw new IllegalArgumentException("Nonsensical coinage: " 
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
        
    public boolean isCounted() {
        return this.counted;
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
                sb.append(copper != 0 ? ", " : " and ");
            }
            sb.append(silver + " silver");
        }
        if (copper > 0) {
            if (gold + silver > 0) {
                sb.append(" and ");
            }
            sb.append(copper + " copper");
        }
        sb.append(nosCoins > 1 ? " coins" : " coin"); 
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
    
    /**
     * Convert a string representing GP, SP and CP to an array of ints.
     * @param str the input string
     * @return the array, with GPs in slot 0, SPs in slot 1 and CPs in slot 2. 
     */
    public static int[] toMoney(String str) {
        Matcher matcher = Pattern.compile("^\\s*(\\d+(?:GP|SP|CP)\\s*)+$").matcher(str);
        
        if (!matcher.matches()) {
            new IllegalArgumentException("Unrecognized money value '" + str + "'");
        }
        
        int[] money = new int[3];
        for (int i = 1; i <= matcher.groupCount(); i++) {
            String value = matcher.group(i).trim();
            int coin = switch(value.substring(value.length() - 2)) {
            case "GP" -> 0;
            case "SP" -> 1; 
            case "CP" -> 2;
            default -> throw new AssertionError();
            };
            int count = Integer.parseInt(value.substring(0, value.length() - 2));
            money[coin] += count;
        }
        return money;
    }

    /**
     * Convert a string representing GP, SP and CP to pennies.
     * <ul>
     * <li>1 GP == 1 sovereign</li>
     * <li>1 SP == 1 shilling</li>
     * <li>1 CP == 1 penny</li>
     * </ul>
     * 
     * @param str the input string
     * @return the value in pennies
     */
    public static int toPennies(String str) {
        return toPennies(toMoney(str));
    }
    
    static int toPennies(int[] money) {
        return money[0] * 240 + money[1] * 12 + money[2];
    }

    public int toPennies() {
        return gold * 240 + silver * 12 + copper;
    }
    
    public int[] toMoney() {
        return new int[] {gold, silver, copper};
    }
    
    /**
     * Transfers money from one purse to another, making change as required.
     * 
     * @param from purse to transfer from
     * @param to purse to transfer to
     * @param amount number of pennies to transfer
     * @return true if the transfer was made; false if the recipient cannot
     * make change
     */
    public static boolean transfer(CompositeItem from, CompositeItem to, int amount) {
        Coins fromCoins = from.getCoins();
        Coins toCoins = to.getCoins();
        
        if (amount <= 0) {
            throw new IllegalArgumentException("amount zero or negative");
        } else if (fromCoins.toPennies() < amount) {
            throw new IllegalArgumentException("not enough money in 'from' purse");
        } else if (fromCoins.toPennies() == amount) {
            // Due to the special behavior of EntityList with Coins items, this will
            // 1) add all coins in 'fromCoins' to 'toCoins', 2) remove `fromCoins'
            // from 'from' and 3) zero and destroy `fromCoins`.
            to.addItem(fromCoins);
        } else {
            int[] money = computePayment(fromCoins, amount);
            // TODO ... try to off-load surplus 'pennies' on the payee?
            int[] change = null;
            int changeAmount = toPennies(money) - amount;
            if (changeAmount > 0) {
                change = computePayment(toCoins, changeAmount);
                if (toPennies(change) != changeAmount) {
                    // Cannot make change ...
                    return false;
                }
            }
            Coins paymentCoins = fromCoins.deduct(money);
            to.addItem(paymentCoins);
            if (change != null) {
                Coins changeCoins = toCoins.deduct(change);
                from.addItem(changeCoins);
            }
        }
        return true;
    }
    
    /**
     * Subtract coins from this object, returning them as a new Coins
     * object.
     * 
     * @param money array giving the counts of each denomination to be subtracted
     * 
     * @return a new Coins object to represent the coins subtracted.
     */
    private Coins deduct(int[] money) {
        if (money[0] < 0 || money[1] < 0 || money[2] < 0) {
            throw new IllegalArgumentException("Negative # of coins");
        }
        if (money[0] > gold || money[1] > silver || money[2] > copper) {
            throw new IllegalArgumentException("Would go negative");
        }
        gold -= money[0];
        silver -= money[1];
        copper -= money[2];
        return new Coins(money[0], money[1], money[2]);
    }

    private static int[] computePayment(Coins coins, int amount) {
        int[] money = new int[3];
        money[0] = Math.min(coins.getGold(), amount / 240);
        int remaining = amount - toPennies(money);
        money[1] = Math.min(coins.getSilver(), remaining / 12);
        remaining = amount - toPennies(money);
        money[2] = Math.min(coins.getCopper(), remaining);
        remaining = amount - toPennies(money);
        if (remaining > 0) {
            // We will needs some change
            if (remaining < 12 && coins.getSilver() - money[1] > 0) {
                money[1]++;
            } else if (remaining < 240 && coins.getGold() - money[0] > 0) {
                money[0]++;
            } else {
                throw new AssertionError("Ooops");
            }
        }
        return money;
    }
}
