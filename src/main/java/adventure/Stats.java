package adventure;

public class Stats extends StatsBlock {
    
    private final StatsBlock statsBlock;

    public Stats(int strength, int dexterity, int charisma, int wisdom,
            int intelligence, int constitution, Dice damage,
            int attackBonus, int armorClass, int hitPoints,
            StatsBlock statsBlock) {
        super(strength, dexterity, charisma, wisdom, intelligence, 
                constitution, damage, attackBonus, armorClass, hitPoints);
        this.statsBlock = statsBlock;
    }

    public void setStrength(int strength) {
        super.setStrength(strength);
    }

    public void setDexterity(int dexterity) {
        super.setDexterity(dexterity);
    }

    public void setCharisma(int charisma) {
        super.setCharisma(charisma);
    }

    public void setWisdom(int wisdom) {
        super.setWisdom(wisdom);
    }

    public void setIntelligence(int intelligence) {
        super.setIntelligence(intelligence);
    }

    public void setConstitution(int constitution) {
        super.setConstitution(constitution);
    }

    public void setDamage(Dice damage) {
        super.setDamage(damage);
    }

    public void setAttackBonus(int attackBonus) {
        super.setAttackBonus(attackBonus);
    }

    public void setArmorClass(int armorClass) {
        super.setArmorClass(armorClass);
    }

    public void setHitPoints(int hitPoints) {
        super.setHitPoints(hitPoints);
    }

    public StatsBlock getStatsBlock() {
        return statsBlock;
    }
}
