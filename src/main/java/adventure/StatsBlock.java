package adventure;

public class StatsBlock {
    public enum Ability {
        STR("strength"), DEX("dexterity"), CHA("charisma"),
        WIS("wisdom"), INT("intelligence"), CON("constitution");
        
        private final String name;
        
        Ability(String name) {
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
    private int experiencePoints;
    
    public StatsBlock(int strength, int dexterity, int charisma, int wisdom,
            int intelligence, int constitution, double level, Dice damage,
            int attackBonus, int armorClass, int hitPoints, 
            int experiencePoints) {
        super();
        this.coreStats = new int[] {
                strength, dexterity, charisma, 
                wisdom, intelligence, constitution};
        this.level = level;
        this.damage = damage;
        this.attackBonus = attackBonus;
        this.armorClass = armorClass;
        this.hitPoints = hitPoints;
        this.experiencePoints = experiencePoints;
    }

    public int getStrength() {
        return getCoreStat(Ability.STR);
    }

    public int getDexterity() {
        return getCoreStat(Ability.DEX);
    }

    public int getCharisma() {
        return getCoreStat(Ability.CHA);
    }

    public int getWisdom() {
        return getCoreStat(Ability.WIS);
    }

    public int getIntelligence() {
        return getCoreStat(Ability.INT);
    }

    public int getConstitution() {
        return getCoreStat(Ability.CON);
    }
    
    public int getCoreStat(Ability stat) {
        return coreStats[stat.ordinal()];
    }
    
    public int getModifier(Ability stat) {
        return modifier(getCoreStat(stat));
    }

    public void setCoreStat(Ability stat, int newValue) {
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
    
    public int getExperiencePoints() {
        return experiencePoints;
    }

    protected void setLevel(double level) {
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

    public void setExperiencePoints(int experiencePoints) {
        this.experiencePoints = experiencePoints;
    }
    
    public Stats toStats() {
        return new Stats(this.getStrength(), this.getDexterity(), 
                this.getCharisma(), this.getWisdom(), 
                this.getIntelligence(), this.getConstitution(), 
                this.level, this.damage, this.attackBonus, 
                this.armorClass, this.hitPoints, this.experiencePoints, this);
    }

    public static int modifier(int score) {
        return (score - 10) / 2;

    }
}
