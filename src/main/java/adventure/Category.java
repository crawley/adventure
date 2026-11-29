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
    private final List<Trigger> triggers;
    private final PropertySet properties;

    private static Map<String, Category> allTemplates = new HashMap<>();
    
    public Category(Kind kind, String label, Category base, List<Trigger> triggers, PropertySet properties) {
        super();
        this.kind = kind;
        this.label = label;
        this.base = base;
        if (base != null && base.kind != kind) {
            throw new ArenaException("Template kind inconsistent with its base template");
        }
        this.triggers = triggers;
        this.properties = properties;
        if (allTemplates.get(label) != null) {
            throw new ArenaException("Duplicate template name");
        }
        allTemplates.put(label, this);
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

    public List<Trigger> getTriggers() {
        return triggers;
    }

    public PropertySet getProperties() {
        return properties;
    }
    
    public static Category lookup(String label) {
        Category template = allTemplates.get(label);
        if (template == null) {
            throw new ArenaException("No template with label '" + label + "'");
        } else {
            return template;
        }
    }
}
