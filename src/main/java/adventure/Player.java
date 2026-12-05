package adventure;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;

import adventure.StatsBlock.Stat;

public class Player extends Person {
    
    public enum Race {
        Dragonborn, Dwarf, Elf, Gnome, HalfElf, HalfOrc, Halfling, 
        Human, Tiefling  
    }

    public enum Klass {
        Barbarian, Bard, Cleric, Druid, Fighter, Monk, Paladin, 
        Ranger, Rogue, Sorcerer, Warlock, Wizard
    }

    // Bonuses to the core stats for each race
    private static EnumMap<Race, int[]> raceStats = new EnumMap<>(Race.class);

    static {
        //  STR, DEX, CHA, WIS, INT, CON
        raceStats.put(Race.Dragonborn, new int[] {2, 0, 1, 0, 0, 0});
        raceStats.put(Race.Dwarf, new int[] {0, 0, 0, 0, 0, 2});
        raceStats.put(Race.Elf, new int[] {0, 2, 0, 0, 0, 0});
        raceStats.put(Race.Gnome, new int[] {0, 0, 0, 0, 2, 0});
        raceStats.put(Race.HalfElf, new int[] {1, 1, 2, 0, 0, 0});
        raceStats.put(Race.HalfOrc, new int[] {2, 0, 0, 0, 0, 1});
        raceStats.put(Race.Halfling, new int[] {0, 2, 0, 0, 0, 0});
        raceStats.put(Race.Human, new int[] {1, 1, 1, 1, 1, 1});
        raceStats.put(Race.Tiefling, new int[] {0, 0, 2, 0, 1, 0});
    }
    
    private static EnumMap<Klass, Stat[]> classChoices =
            new EnumMap<>(Klass.class);
    
    // Based on the Quick Build advice (choosing one of the alternatives).
    static {
        classChoices.put(Klass.Barbarian, 
                new Stat[] {Stat.STR, Stat.CON});
        classChoices.put(Klass.Bard, 
                new Stat[] {Stat.CHA, Stat.DEX});
        classChoices.put(Klass.Cleric, 
                new Stat[] {Stat.WIS, Stat.STR, Stat.CON});
        classChoices.put(Klass.Fighter, 
                new Stat[] {Stat.STR, Stat.CON, Stat.DEX});
        classChoices.put(Klass.Monk, 
                new Stat[] {Stat.DEX, Stat.WIS});
        classChoices.put(Klass.Paladin, 
                new Stat[] {Stat.STR, Stat.CHA});
        classChoices.put(Klass.Ranger, 
                new Stat[] {Stat.DEX, Stat.WIS});
        classChoices.put(Klass.Rogue, 
                new Stat[] {Stat.DEX, Stat.WIS});
        classChoices.put(Klass.Sorcerer, 
                new Stat[] {Stat.CHA, Stat.CON});
        classChoices.put(Klass.Warlock, 
                new Stat[] {Stat.CHA, Stat.CON});
        classChoices.put(Klass.Wizard, 
                new Stat[] {Stat.INT, Stat.CON});
    }
    
    private final Race race;
    private final Klass klass;

    public Player(Location location) {
        super(Actor.Kind.PLAYER, "player", "you", 
                "player", "the player (you)", 0L, location, 
                Category.lookup("player"), null, null, 
                Arena.getArena().lookupSpecies("commoner").getStatsBlock().toStats());
        race = null;
        klass = null;
    }
    
    public Player(Location location, String name, 
            Race race, Klass klass, StatsBlock statsBlock) {
        super(Actor.Kind.PLAYER, "player", "you", 
                "player", name + " (you)", 0L, location, 
                Category.lookup("player"), null, null, 
                statsBlock.toStats());
        this.race = race;
        this.klass = klass;
    }

    public Race getRace() {
        return race;
    }

    public Klass getKlass() {
        return klass;
    }

    @Override
    public void onTick() {
        // nothing
    }

    @Override
    public int getWeaponProficiencyBonus(Item weapon) {
        Property prop = properties.lookup("trained");
        if (prop == null) {
            return 0;
        }
        String value = prop.stringValue();
        if (weapon.getAbbrev().equals(value)) {
            return this.getStats().getProficiencyBonus();
        } else {
            return 0;
        }
    }
    
    @Override
    public int getArmorClass() {
        List<Item> armorWorn = getItemsWorn().stream()
                .filter(i -> i.inCategory("armor"))
                .toList();
        Item mainArmor = null;
        Item shield = null;
        int bonus = 0;
        for (Item armor: armorWorn) {
            Property prop = armor.getProperty("type");
            switch(prop.stringValue()) {
            case "shield":
                shield = armor;
                break;
            case "light":
                mainArmor = armor;
                bonus = getStats().getModifier(StatsBlock.Stat.DEX);
                break;
            case "medium":
                mainArmor = armor;
                bonus = Math.min(2, getStats().getModifier(StatsBlock.Stat.DEX));
                break;
            case "heavy":
                mainArmor = armor;
                break;
            default:
            }
        }
        int baseAC;
        int shieldAC = 0;
        if (mainArmor != null) {
            baseAC = mainArmor.properties.lookup("ac").intValue();
        } else {
            baseAC = super.getArmorClass();
        }
        if (shield != null) {
            shieldAC = shield.properties.lookup("ac").intValue();
        } 
        return baseAC + bonus + shieldAC;
    }

    public static Player generate(
            Location location, String name, Race race, 
            Klass klass, int level) {
        if (level != 1) {
            throw new AssertionError("level != 1");
        }
        
        Dice dice = Dice.valueOf("3d6");
        int[] scores = new int[6];
        
        // Generate and sort 6 x 3d6 scores
        for (int i = 0; i <= 5; i++) {
            scores[i] = dice.roll();
        }
        Arrays.sort(scores);
        
        // Assign the best scores according to class choice preferences
        // and the remainder sequentially
        int[] stats = new int[6];
        int taken = 5;
        for (Stat choice: classChoices.get(klass)) {
            stats[choice.ordinal()] = scores[taken--];
        }
        for (int j = 0; j < 6; j++) {
            if (stats[j] == 0) {
                stats[j] = scores[taken--];
            }
        }
        
        // Add in the race-based statistic bonuses
        int[] raceStats = Player.raceStats.get(race);
        for (int i = 0; i < 6; i++) {
            stats[i] += raceStats[i];
        }
        
        int strength = stats[Stat.STR.ordinal()];
        int dexterity = stats[Stat.DEX.ordinal()];
        int charisma = stats[Stat.CHA.ordinal()];
        int wisdom = stats[Stat.WIS.ordinal()];
        int intelligence = stats[Stat.INT.ordinal()];
        int constitution = stats[Stat.CON.ordinal()];
        
        // AC for character without any armor
        int armorClass = 10 + StatsBlock.modifier(dexterity);
        
        // Damage for character without a weapon
        Dice damage = new Dice(0, 6, 1 + StatsBlock.modifier(strength));
        
        // Max hit points (at level 1)
        int hitPoints = StatsBlock.modifier(constitution) +
                switch (klass) {
                case Barbarian -> 12;
                case Bard -> 8;
                case Cleric -> 8;
                case Druid -> 8;
                case Fighter -> 10;
                case Monk -> 8;
                case Paladin -> 10;
                case Ranger -> 10;
                case Rogue -> 10;
                case Sorcerer -> 6;
                case Warlock -> 8;
                case Wizard -> 10;
                default -> throw new AssertionError("not implemented");
                };
        
        StatsBlock statsBlock = new StatsBlock(
                strength, dexterity, charisma, wisdom,
                intelligence, constitution, level, damage, 
                0, armorClass, hitPoints);
        return new Player(location, name, race, klass, statsBlock);
    }
}
