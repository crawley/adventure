package adventure;

public class StatsBlock {
    private int strength;
    private int dexterity;
    private int charisma;
    private int wisdom;
    private int intelligence;
    private int constitution;
    private Dice damage;
    private int attackBonus;
    private int armorClass;
    private int hitPoints;
    
    public StatsBlock(int strength, int dexterity, int charisma, int wisdom,
            int intelligence, int constitution, Dice damage,
            int attackBonus, int armorClass, int hitPoints) {
        super();
        this.strength = strength;
        this.dexterity = dexterity;
        this.charisma = charisma;
        this.wisdom = wisdom;
        this.intelligence = intelligence;
        this.constitution = constitution;
        this.damage = damage;
        this.attackBonus = attackBonus;
        this.armorClass = armorClass;
        this.hitPoints = hitPoints;
    }

    public int getStrength() {
        return strength;
    }

    public int getDexterity() {
        return dexterity;
    }

    public int getCharisma() {
        return charisma;
    }

    public int getWisdom() {
        return wisdom;
    }

    public int getIntelligence() {
        return intelligence;
    }

    public int getConstitution() {
        return constitution;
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
    
    protected void setStrength(int strength) {
        this.strength = strength;
    }

    protected void setDexterity(int dexterity) {
        this.dexterity = dexterity;
    }

    protected void setCharisma(int charisma) {
        this.charisma = charisma;
    }

    protected void setWisdom(int wisdom) {
        this.wisdom = wisdom;
    }

    protected void setIntelligence(int intelligence) {
        this.intelligence = intelligence;
    }

    protected void setConstitution(int constitution) {
        this.constitution = constitution;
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
        return new Stats(this.strength, this.dexterity, this.charisma, 
                this.wisdom, this.intelligence, this.constitution, 
                this.damage, this.attackBonus, this.armorClass, 
                this.hitPoints, this);
    }
}
