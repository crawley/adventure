package adventure;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Represents a dice spec; e.g. 6d6 + 3 means "roll 6 x sided dice and add 3".
 */
public class Dice {    
    private final int sides;
    private final int count;
    private final int modifier;
    
    /**
     * The syntax for a dice spec string.
     */
    public static final Pattern P1 = 
            Pattern.compile("^\\s*(\\d*[dD]\\d+)?\\s*([+-])?\\s*(\\d+)?\\s*$");
    private static final Pattern P2 = 
            Pattern.compile("^(\\d*)[dD](\\d+)$");
    
    private static final List<Integer> SIDES = List.of(4, 6, 8, 12, 20);
    
    private static Random random = new Random();
    
    /**
     * Construct a dice from its components.
     * 
     * @param count number of dice
     * @param sides number of sides per die.  Should be 4, 6, 8, 12 or 20
     * @param modifier a number added to the dice roll
     * @throws IllegalAgumentException when count is negative, or the dies have an
     * unconventional number of sides.
     */
    public Dice (int count, int sides, int modifier) {
        if (count < 0) {
            throw new IllegalArgumentException("negative count: " + count);
        }

        if (!SIDES.contains(sides)) {
            throw new IllegalArgumentException("unknown sided dice: " + sides);
        }
        this.sides = sides;
        this.count = count;
        this.modifier = modifier;
    }
    
    public int getSides() {
        return sides;
    }
    
    public int getCount() {
        return count;
    }

    public int getModifier() {
        return modifier;
    }

    public String toString() {
        String dies;
        if (count != 0) {
            dies = count + "d" + sides;
        } else {
            dies = "";
        }
        if (modifier == 0) {
            return (dies.isEmpty()) ? "0" : dies;
        } else if (dies.isEmpty()) {
            return "" + modifier;
        } else if (modifier > 0) {
            return dies + " + " + modifier;
        } else {
            return dies + " - " + Math.abs(modifier);
        }
    }
    
    /**
     * Create a Dice from a dice spec string; e.g. "2d6 + 3".  (The syntax is defined by the
     * P1 regex.)
     * 
     * @param spec the dice spec string.
     * @return the corresponding Dice
     * @throws IllegalArgumentException if the spec string is malformed or it specifies an die 
     * with a non-conventional number of sides.
     */
    public static Dice valueOf(String spec) {
        Matcher matcher = P1.matcher(spec);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("bad dice spec: '" + spec + "'");
        }
        String diesPart = matcher.group(1);
        String signPart = matcher.group(2);
        String modPart = matcher.group(3);
        int count;
        int sides;
        int modifier;
        if ((diesPart == null && modPart == null) ||
                (diesPart != null && signPart == null && modPart != null)) {
            throw new IllegalArgumentException("bad dice spec: '" + spec + "'");
        }
        if (modPart != null) {
            if ("-".equals(signPart)) {
                modifier = -Integer.parseInt(modPart);
            } else {
                modifier = Integer.parseInt(modPart);
            }
        } else {
            modifier = 0;
        }
        if (diesPart != null) {
            matcher = P2.matcher(diesPart);
            if (!matcher.matches()) {
                throw new IllegalArgumentException("bad dice spec: '" + spec + "'");
            }
            String countPart = matcher.group(1);
            String sidesPart = matcher.group(2);
            count = countPart.isEmpty() ? 1 : Integer.parseInt(countPart);
            sides = Integer.parseInt(sidesPart);
        } else {
            sides = 6;
            count = 0;
        }
        return new Dice(count, sides, modifier);
    }
    
    /**
     * Roll the dice with a given RNG
     * @param random a random number generator
     * @return the value rolled.
     */
    public int roll(Random random) {
        int sum = modifier;
        for (int i = 0; i < count; i++) {
            sum += 1 + random.nextInt(0, sides);
        }
        return sum;
    }
    
    /**
     * Roll the dice with the default RNG
     * @return the value rolled.
     */
    public int roll() {
        return roll(random);
    }
    
    /**
     * Set the default RNG for (all) Dice
     * @param random the RNG
     */
    public static void setDefaultRandom(Random random) {
        Dice.random = random;
    }
    
    /**
     * Compute the smallest number possible for a roll of these dice
     * @return the number.
     */
    public int minRoll() {
        return count + modifier;
    }
    
    /**
     * Compute the largest number possible for a roll of these dice
     * @return the number.
     */
    public int maxRoll() {
        return count * sides + modifier;
    }

    @Override
    public int hashCode() {
        return Objects.hash(count, modifier, sides);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Dice other = (Dice) obj;
        return count == other.count && modifier == other.modifier && sides == other.sides;
    }
}
