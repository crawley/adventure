package adventure;

import java.util.List;

public class Species extends Category {
    private final String description;
    private final StatsBlock statsBlock;
    
    public Species(String label, Category base, String description, Long flags,
            List<Trigger> triggers, PropertySet properties, StatsBlock statsBlock) {
        super(Category.Kind.ACTOR, label, base, flags, triggers, properties);
        this.statsBlock = statsBlock;
        this.description =  description;
    }
    
    public String getDescription() {
        return description;
    }
    
    public StatsBlock getStatsBlock() {
        return statsBlock;
    }
}
