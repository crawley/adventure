package adventure;

public class Species {
    private final String name;
    private final StatsBlock statsBlock;
    private final String description;
    
    public Species(String name, String description, StatsBlock statsBlock) {
        super();
        this.name = name;
        this.description = description;
        this.statsBlock = statsBlock;
    }
    
    public String getName() {
        return name;
    }
    
    public StatsBlock getStatsBlock() {
        return statsBlock;
    }

    public String getDescription() {
        return description;
    }
}
