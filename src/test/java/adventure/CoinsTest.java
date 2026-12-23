package adventure;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import adventure.Item.ItemKind;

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
    
    @Test
    void testTransfer() {
        CompositeItem purse1 = 
                new CompositeItem("purse1", "purse one", "purse", 
                        null, 0, null, null, null, ItemKind.CONTAINER);
        CompositeItem purse2 = 
                new CompositeItem("purse2", "purse one", "purse", 
                        null, 0, null, null, null, ItemKind.CONTAINER);
        purse1.addItem(new Coins(1, 2, 3));
        purse2.addItem(new Coins(100, 200, 300));
        assertTrue(purse1.isPurse());
        assertTrue(purse2.isPurse());
        assertEquals(purse1.getCoins().toPennies(), 267);
        assertEquals(purse2.getCoins().toPennies(), 26700);
        
        assertTrue(Coins.transfer(purse1, purse2, 123));
        
        Coins coins1 = purse1.getCoins();
        Coins coins2 = purse2.getCoins();
        
        assertEquals(coins1.toPennies(), 267 - 123);
        assertEquals(coins2.toPennies(), 26700 + 123);
        assertEquals(coins1.getGold() + coins2.getGold(), 101);
        assertEquals(coins1.getSilver() + coins2.getSilver(), 202);
        assertEquals(coins1.getCopper() + coins2.getCopper(), 303);
        
        Exception ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            Coins.transfer(purse1, purse2, -1);
        });
        assertEquals(ex.getMessage(), "amount zero or negative");
        
        ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            Coins.transfer(purse1, purse2, 999);
        });
        assertEquals(ex.getMessage(), "not enough money in 'from' purse");
    }
    
    @Test
    void testTransfer2() {
        record TestData (
                int g1, int s1, int c1, 
                int g2, int s2, int c2,
                int amount, boolean succeed, boolean emptied) {
        }
        
        TestData[] tests = new TestData[] {
                new TestData(1, 2, 3, 100, 100, 100, 2, true, false),
                new TestData(1, 2, 3, 100, 100, 100, 12, true, false),
                new TestData(1, 2, 3, 100, 100, 100, 253, true, false),
                new TestData(1, 0, 1, 100, 100, 100, 241, true, true),
                new TestData(1, 0, 0, 1, 0, 0, 1, false, false),
        };
        
        int count = 1;
        for (TestData data: tests) {
            CompositeItem purse1 = 
                    new CompositeItem("purse-" + count++, "purse one", "purse", 
                            null, 0, null, null, null, ItemKind.CONTAINER);
            CompositeItem purse2 = 
                    new CompositeItem("purse-" + count++, "purse two", "purse", 
                            null, 0, null, null, null, ItemKind.CONTAINER);
            purse1.addItem(new Coins(data.g1, data.s1, data.c1));
            purse2.addItem(new Coins(data.g2, data.s2, data.c2));

            int pennies1 = purse1.getCoins().toPennies();
            int pennies2 = purse2.getCoins().toPennies();

            boolean success = Coins.transfer(purse1, purse2, data.amount);
            assertEquals(data.succeed, success);

            Coins coins1 = purse1.getCoins();
            Coins coins2 = purse2.getCoins();
            if (success) {
                assertEquals(data.emptied, coins1 == null);
                int[] money1 = (coins1 == null) ? new int[3] : coins1.toMoney();
                int[] money2 = coins2.toMoney();
                assertEquals(pennies1 - data.amount, Coins.toPennies(money1));
                assertEquals(pennies2 + data.amount, Coins.toPennies(money2));
                assertEquals(data.g1 + data.g2, money1[0] + money2[0]);
                assertEquals(data.s1 + data.s2, money1[1] + money2[1]);
                assertEquals(data.c1 + data.c2, money1[2] + money2[2]);
            } else {
                assertEquals(data.g1, coins1.getGold());
                assertEquals(data.g2, coins2.getGold());
                assertEquals(data.s1, coins1.getSilver());
                assertEquals(data.s2, coins2.getSilver());
                assertEquals(data.c1, coins1.getCopper());
                assertEquals(data.c2, coins2.getCopper());
            }
        }    
    }
    
    @Test
    void testToMoney() {
        assertArrayEquals(new int[] {1, 0, 0}, Coins.toMoney("1gp"));
        assertArrayEquals(new int[] {2, 3, 4}, Coins.toMoney("2gp 3sp 4cp"));

        Exception ex = assertThrowsExactly(IllegalArgumentException.class, () -> {
            Coins.toMoney("foo");
        });
        assertEquals(ex.getMessage(), "Unrecognized money value 'foo'");
    }
}
