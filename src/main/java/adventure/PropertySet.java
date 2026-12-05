package adventure;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class PropertySet {
    
    private final Map<String, Property> props;

    public PropertySet() {
        this.props = new TreeMap<>();
    }

    public void add(Property property) {
        Property current = lookup(property.getName());
        if (current != null) {
            if (property.getClass() != current.getClass()) {
                throw new EntityException(
                        "Inconsistent type for added property '" 
                                + property.getName() + "'");
            }
        }
        props.put(property.getName(), property);
    }
    
    public Property lookup(String name) {
        return props.get(name);
    }

    public Set<String> keys() {
        return props.keySet();
    }

    /**
     * Test if property is defined AND true (according to Property.isTrue()).
     * 
     * @param name the property name
     * @return true if property is defined AND true.
     */
    public boolean isTrue(String name) {
        Property prop = lookup(name);
        return prop != null && prop.isTrue();
    }
    
    /**
     * Test if property is defined AND false (according to Property.isTrue()).
     * 
     * @param name the property name
     * @return true if property is defined AND false.
     */
    public boolean isFalse(String name) {
        Property prop = lookup(name);
        return prop != null && !prop.isTrue();
    }
}
