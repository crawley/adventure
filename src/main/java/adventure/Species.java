package adventure;

public class Species {
    private final String name;
    private final StatsBlock statsBlock;
    
    public Species(String name, StatsBlock statsBlock) {
        super();
        this.name = name;
        this.statsBlock = statsBlock;
    }
    
    public String getName() {
        return name;
    }
    
    public StatsBlock getStatsBlock() {
        return statsBlock;
    }
}
