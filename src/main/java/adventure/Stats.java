package adventure;

public class Stats extends StatsBlock {
    
    private final StatsBlock statsBlock;

    public Stats(int strength, int dexterity, int charisma, int wisdom,
            int intelligence, int constitution, double level, Dice damage,
            int attackBonus, int armorClass, int hitPoints, 
            int experiencePoints, StatsBlock statsBlock) {
        super(strength, dexterity, charisma, wisdom, intelligence, 
                constitution, level, damage, attackBonus, armorClass, 
                hitPoints, experiencePoints);
        this.statsBlock = statsBlock;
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
