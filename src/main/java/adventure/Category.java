package adventure;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Category {
    
    public enum Kind {
        ACTOR, ITEM, LOCATION
    }
    
    private final Kind kind;
    private final String label;
    private final Category base;
    private final long flags;
    private final List<Trigger> triggers;
    private final PropertySet properties;

    private static Map<String, Category> allCategory = new HashMap<>();
    
    public Category(Kind kind, String label, Category base, 
            long flags, List<Trigger> triggers, PropertySet properties) {
        super();
        this.kind = kind;
        this.label = label;
        this.base = base;
        if (base != null && base.kind != kind) {
            throw new ArenaException("Category kind inconsistent with its base category");
        }
        this.flags = (flags != 0) ? flags : (base != null) ? base.flags : 0L;
        this.triggers = triggers;
        this.properties = properties;
        if (allCategory.get(label) != null) {
            throw new ArenaException("Duplicate category name");
        }
        allCategory.put(label, this);
    }

    public Kind getKind() {
        return kind;
    }

    public String getLabel() {
        return label;
    }

    public Category getBase() {
        return base;
    }
    
    public long getFlags() {
        return flags;
    }

    public List<Trigger> getTriggers() {
        return triggers;
    }

    public PropertySet getProperties() {
        return properties;
    }
    
    public static Category lookup(String label) {
        Category template = allCategory.get(label);
        if (template == null) {
            throw new ArenaException("No category with label '" + label + "'");
        } else {
            return template;
        }
    }
}
