package adventure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrowsExactly;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ArenaTest {
    
    @Test
    void testParseProperty() {
        Arena arena = new Arena("dummyLabel");
        for (String initial: new String[]{"Y", "y", "true", "TRUE", "1"}) {
            Property prop = arena.parseProperty("boolean foo = " + initial);
            assertTrue(prop instanceof BooleanProperty);
            assertTrue(prop.isTrue());
            assertEquals(prop.getName(), "foo");
        }
        
        for (String initial: new String[]{"N", "n", "false", "FALSE", "0"}) {
            Property prop = arena.parseProperty("boolean foo = " + initial);
            assertTrue(prop instanceof BooleanProperty);
            assertTrue(!prop.isTrue());
            assertEquals(prop.getName(), "foo");
        }
        
        for (String initial: new String[]{"abc", "\"abc\"", "'abc'"}) {
            Property prop = arena.parseProperty("string foo = " + initial);
            assertTrue(prop instanceof StringProperty);
            assertEquals(prop.stringValue(), "abc");
            assertEquals(prop.getName(), "foo");
        }
        Property prop = arena.parseProperty("string foo = \"\"");
        assertTrue(prop instanceof StringProperty);
        assertEquals(prop.stringValue(), "");
        assertEquals(prop.getName(), "foo");
        
        prop = arena.parseProperty("string foo =  \"\"");
        assertTrue(prop instanceof StringProperty);
        assertEquals(prop.stringValue(), "");
        assertEquals(prop.getName(), "foo");


        // Integer properties.
        
        prop = arena.parseProperty("int foo = 1");
        assertTrue(prop instanceof IntegerProperty);
        assertEquals(prop.intValue(), 1);
        assertEquals(prop.stringValue(), "1");
        assertEquals(((IntegerProperty) prop).getMin(), Integer.MIN_VALUE);
        assertEquals(((IntegerProperty) prop).getMax(), Integer.MAX_VALUE);
        assertEquals(prop.getName(), "foo");
        
        prop = arena.parseProperty("int[1,6] foo = 1");
        assertTrue(prop instanceof IntegerProperty);
        assertEquals(prop.intValue(), 1);
        assertEquals(((IntegerProperty) prop).getMin(), 1);
        assertEquals(((IntegerProperty) prop).getMax(), 6);
        assertEquals(prop.stringValue(), "1");
        assertEquals(prop.getName(), "foo");

        prop = arena.parseProperty("int[,6] foo = 1");
        assertTrue(prop instanceof IntegerProperty);
        assertEquals(prop.intValue(), 1);
        assertEquals(((IntegerProperty) prop).getMin(), Integer.MIN_VALUE);
        assertEquals(((IntegerProperty) prop).getMax(), 6);
        assertEquals(prop.stringValue(), "1");
        assertEquals(prop.getName(), "foo");

        prop = arena.parseProperty("int[1] foo = 1");
        assertTrue(prop instanceof IntegerProperty);
        assertEquals(prop.intValue(), 1);
        assertEquals(prop.stringValue(), "1");
        assertEquals(((IntegerProperty) prop).getMin(), 1);
        assertEquals(((IntegerProperty) prop).getMax(), Integer.MAX_VALUE);
        assertEquals(prop.getName(), "foo");
        
        // Float properties.
        
        prop = arena.parseProperty("float foo = 1.5");
        assertTrue(prop instanceof FloatProperty);
        assertEquals(prop.floatValue(), 1.5);
        assertEquals(prop.stringValue(), "1.5");
        assertEquals(((FloatProperty) prop).getMin(), Double.MIN_VALUE);
        assertEquals(((FloatProperty) prop).getMax(), Double.MAX_VALUE);
        assertEquals(prop.getName(), "foo");
        
        prop = arena.parseProperty("float[1.5,6] foo = 1.5");
        assertTrue(prop instanceof FloatProperty);
        assertEquals(prop.floatValue(), 1.5);
        assertEquals(((FloatProperty) prop).getMin(), 1.5);
        assertEquals(((FloatProperty) prop).getMax(), 6);
        assertEquals(prop.stringValue(), "1.5");
        assertEquals(prop.getName(), "foo");

        prop = arena.parseProperty("float[,5.5] foo = 1");
        assertTrue(prop instanceof FloatProperty);
        assertEquals(prop.floatValue(), 1.0);
        assertEquals(((FloatProperty) prop).getMin(), Double.MIN_VALUE);
        assertEquals(((FloatProperty) prop).getMax(), 5.5);
        assertEquals(prop.stringValue(), "1.0");
        assertEquals(prop.getName(), "foo");

        prop = arena.parseProperty("float[1] foo = 1");
        assertTrue(prop instanceof FloatProperty);
        assertEquals(prop.floatValue(), 1);
        assertEquals(prop.stringValue(), "1.0");
        assertEquals(((FloatProperty) prop).getMin(), 1);
        assertEquals(((FloatProperty) prop).getMax(), Double.MAX_VALUE);
        assertEquals(prop.getName(), "foo");
  
        record TEST(String input, String message) {};
        
        for (TEST test: new TEST[]{
                new TEST("x", 
                        "expected <type> <name> in property spec 'x'"), 
                new TEST("foo x", 
                        "property type 'foo' not recognized"),
                new TEST("foo x bar", 
                        "expected '=' after <name> in property spec 'foo x bar'"),
                new TEST("boolean x =",
                        "expected <init> value after '=' in property spec 'boolean x ='"),
                new TEST("boolean x = 6", 
                        "expected a boolean for 'x'"),
                new TEST("string s = 1 2 3", 
                        "unexpected token(s) after '1' in property spec 'string s = 1 2 3'"),
                new TEST("string[0] s = 1.0", 
                        "bounds not allowed in 'string' property spec 'string[0] s = 1.0'")}) {
            Exception ex = assertThrowsExactly(ArenaException.class, () -> {
                arena.parseProperty(test.input);
            });
            assertEquals(ex.getMessage(), test.message);
        }
    }
}
