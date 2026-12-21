package adventure;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CoinsTest {

    @Test
    void testConstructor() {
        Coins coins = new Coins(1, 2, 3);
        assertEquals(coins.getGold(), 1);
        assertEquals(coins.getSilver(), 2);
        assertEquals(coins.getCopper(), 3);
        assertEquals(coins.getMemberOf(), null);
        assertTrue(coins.getLabel().startsWith("coins-"));
        
        Exception ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            new Coins(-1, 6, 3);
        });
        assertEquals(ex.getMessage(), "Nonsensical coinage: -1 6 3");
        
        ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            new Coins(1, -6, 3);
        });
        assertEquals(ex.getMessage(), "Nonsensical coinage: 1 -6 3");
        
        ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            new Coins(1, 6, -3);
        });
        assertEquals(ex.getMessage(), "Nonsensical coinage: 1 6 -3");
        
        ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            new Coins(0, 0, 0);
        });
        assertEquals(ex.getMessage(), "Nonsensical coinage: 0 0 0");
    }
    
    @Test
    void testCounted() {
        
        // 1 GP, 2 SP, 3 CP
        Coins coins = new Coins(1, 2, 3);
        assertTrue(!coins.isCounted());
        assertEquals(coins.getName(), "a collection of coins");
        assertEquals(coins.getDescription(), 
                "a collection of 1 gold, 2 silver and 3 copper coins");
        
        coins.counted();
        assertTrue(coins.isCounted());
        assertEquals(coins.getName(), "1 gold, 2 silver and 3 copper coins");
        assertEquals(coins.getDescription(), 
                "a collection of 1 gold, 2 silver and 3 copper coins");
        
        // 1 GP
        coins = new Coins(1, 0, 0);
        assertTrue(!coins.isCounted());
        assertEquals(coins.getName(), "a collection of coins");
        assertEquals(coins.getDescription(), 
                "just 1 gold coin");
        
        coins.counted();
        assertTrue(coins.isCounted());
        assertEquals(coins.getName(), "1 gold coin");
        assertEquals(coins.getDescription(), 
                "just 1 gold coin");
        
        // 3 CP
        coins = new Coins(0, 0, 3);
        assertTrue(!coins.isCounted());
        assertEquals(coins.getName(), "a collection of coins");
        assertEquals(coins.getDescription(), 
                "a collection of 3 copper coins");
        
        coins.counted();
        assertTrue(coins.isCounted());
        assertEquals(coins.getName(), "3 copper coins");
        assertEquals(coins.getDescription(), 
                "a collection of 3 copper coins");
        
        // 21 CP 33 SP
        coins = new Coins(21, 33, 0);
        assertTrue(!coins.isCounted());
        assertEquals(coins.getName(), "a collection of coins");
        assertEquals(coins.getDescription(), 
                "a substantial number of coins");
        
        coins.counted();
        assertTrue(coins.isCounted());
        assertEquals(coins.getName(), "21 gold and 33 silver coins");
        assertEquals(coins.getDescription(), 
                "a collection of 21 gold and 33 silver coins");
    }
}
