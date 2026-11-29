package adventure;

public class StatsBlock {
    public enum Stat {
        STR("strength"), DEX("dexterity"), CHA("charisma"),
        WIS("wisdom"), INT("intelligence"), CON("constitution");
        
        private final String name;
        
        Stat(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }
    
    private final int[] coreStats;
    private double level;
    private Dice damage;
    private int attackBonus;
    private int armorClass;
    private int hitPoints;
    
    public StatsBlock(int strength, int dexterity, int charisma, int wisdom,
            int intelligence, int constitution, double level, Dice damage,
            int attackBonus, int armorClass, int hitPoints) {
        super();
        this.coreStats = new int[] {
                strength, dexterity, charisma, 
                wisdom, intelligence, constitution};
        this.level = level;
        this.damage = damage;
        this.attackBonus = attackBonus;
        this.armorClass = armorClass;
        this.hitPoints = hitPoints;
    }

    public int getStrength() {
        return getCoreStat(Stat.STR);
    }

    public int getDexterity() {
        return getCoreStat(Stat.DEX);
    }

    public int getCharisma() {
        return getCoreStat(Stat.CHA);
    }

    public int getWisdom() {
        return getCoreStat(Stat.WIS);
    }

    public int getIntelligence() {
        return getCoreStat(Stat.INT);
    }

    public int getConstitution() {
        return getCoreStat(Stat.CON);
    }
    
    public int getCoreStat(Stat stat) {
        return coreStats[stat.ordinal()];
    }
    
    public int getModifier(Stat stat) {
        return modifier(getCoreStat(stat));
    }

    public void setCoreStat(Stat stat, int newValue) {
        coreStats[stat.ordinal()] = newValue;
    }
    
    /**
     * A character's Level or a monster's CR.  The value is a floating point
     * to support fractional CRs.
     */
    public double getLevel() {
        return level;
    }
    
    public int getProficiencyBonus() {
        return 2 + ((int) level - 1) / 4;
    }
    
    public Dice getDamage() {
        return damage;
    }

    public int getAttackBonus() {
        return attackBonus;
    }

    public int getArmorClass() {
        return armorClass;
    }

    public int getHitPoints() {
        return hitPoints;
    }
    
    protected void setLevel(int level) {
        this.level = level;
    }

    protected void setDamage(Dice damage) {
        this.damage = damage;
    }

    protected void setAttackBonus(int attackBonus) {
        this.attackBonus = attackBonus;
    }

    protected void setArmorClass(int armorClass) {
        this.armorClass = armorClass;
    }

    protected void setHitPoints(int hitPoints) {
        this.hitPoints = hitPoints;
    }
    
    public Stats toStats() {
        return new Stats(this.getStrength(), this.getDexterity(), 
                this.getCharisma(), this.getWisdom(), 
                this.getIntelligence(), this.getConstitution(), 
                this.level, this.damage, this.attackBonus, 
                this.armorClass, this.hitPoints, this);
    }

    public static int modifier(int score) {
        return (score - 10) / 2;

    }
}
