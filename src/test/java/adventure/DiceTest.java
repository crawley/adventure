package adventure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DiceTest {
    
    @Test
    void testConstructor() {
        Dice d = new Dice(2, 6, 3);
        assertEquals(d.getCount(), 2);
        assertEquals(d.getSides(), 6);
        assertEquals(d.getModifier(), 3);
        
        Exception ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            new Dice(-1, 6, 3);
        });
        assertEquals(ex.getMessage(), "negative count: -1");
        ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            new Dice(1, 5, 3);
        });
        assertEquals(ex.getMessage(), "unknown sided dice: 5");
    }

    @Test
    void testToString() {
        Dice d = new Dice(2, 6, 3);
        assertEquals(d.toString(), "2d6 + 3");
        
        d = new Dice(2, 6, -3);
        assertEquals(d.toString(), "2d6 - 3");

        d = new Dice(2, 6, 0);
        assertEquals(d.toString(), "2d6");
        
        d = new Dice(0, 6, 1);
        assertEquals(d.toString(), "1");
        
        d = new Dice(0, 6, 0);
        assertEquals(d.toString(), "0");
    }
    
    @Test 
    void testEqualsAndHash() {
        Dice d = new Dice(2, 6, 3);
        Dice d2 = new Dice(2, 6, 3);
        
        assertEquals(d, d);
        assertEquals(d, d2);
        assertEquals(d.hashCode(), d2.hashCode());

        Dice d3 = new Dice(2, 4, 3);
        assertNotEquals(d, d3);
    }

    @Test
    void testValueOf() {
        Dice d = Dice.valueOf("2d6 + 3");
        assertEquals(d.getCount(), 2);
        assertEquals(d.getSides(), 6);
        assertEquals(d.getModifier(), 3);

        d = Dice.valueOf("3");
        assertEquals(d.getCount(), 0);
        assertEquals(d.getSides(), 6);
        assertEquals(d.getModifier(), 3);
        
        d = Dice.valueOf("d20");
        assertEquals(d.getCount(), 1);
        assertEquals(d.getSides(), 20);
        assertEquals(d.getModifier(), 0);
        
        d = Dice.valueOf("0d20 - 3");
        assertEquals(d.getCount(), 0);
        assertEquals(d.getSides(), 20);
        assertEquals(d.getModifier(), -3);
        
        d = Dice.valueOf("0d20 - 3");
        assertEquals(d.getCount(), 0);
        assertEquals(d.getSides(), 20);
        assertEquals(d.getModifier(), -3);
        assertEquals(d.toString(), "-3");
    }
    
    @Test
    void testRollMinMax() {
        record Test(String spec, int min, int max){};
        Test[] tests = {
                new Test("d6", 1, 6)
        };
        for (Test test: tests) {
            Dice d = Dice.valueOf(test.spec);
            assertEquals(d.minRoll(), test.min);
            assertEquals(d.maxRoll(), test.max);
            for (int i = 0; i < 100; i++) {
                int roll = d.roll();
                assertTrue(roll >= test.min);
                assertTrue(roll <= test.max);
            }
        }
    }

}
