package adventure;

import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;

import adventure.StatsBlock.Ability;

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
    
    private static EnumMap<Klass, Ability[]> classChoices =
            new EnumMap<>(Klass.class);
    
    // Based on the Quick Build advice (choosing one of the alternatives).
    static {
        classChoices.put(Klass.Barbarian, 
                new Ability[] {Ability.STR, Ability.CON});
        classChoices.put(Klass.Bard, 
                new Ability[] {Ability.CHA, Ability.DEX});
        classChoices.put(Klass.Cleric, 
                new Ability[] {Ability.WIS, Ability.STR, Ability.CON});
        classChoices.put(Klass.Fighter, 
                new Ability[] {Ability.STR, Ability.CON, Ability.DEX});
        classChoices.put(Klass.Monk, 
                new Ability[] {Ability.DEX, Ability.WIS});
        classChoices.put(Klass.Paladin, 
                new Ability[] {Ability.STR, Ability.CHA});
        classChoices.put(Klass.Ranger, 
                new Ability[] {Ability.DEX, Ability.WIS});
        classChoices.put(Klass.Rogue, 
                new Ability[] {Ability.DEX, Ability.WIS});
        classChoices.put(Klass.Sorcerer, 
                new Ability[] {Ability.CHA, Ability.CON});
        classChoices.put(Klass.Warlock, 
                new Ability[] {Ability.CHA, Ability.CON});
        classChoices.put(Klass.Wizard, 
                new Ability[] {Ability.INT, Ability.CON});
    }
    
    private final Race race;
    private final Klass klass;

    public Player(Location location) {
        super(Actor.Kind.PLAYER, "player", "you", 
                "player", "the player (you)", 0L, location, 
                Category.lookup("player"), null, null, 
                Arena.getArena().lookupSpecies("commoner").getStatsBlock().toStats(),
                Collections.emptyList());
        race = null;
        klass = null;
    }
    
    public Player(Location location, String name, 
            Race race, Klass klass, StatsBlock statsBlock,
            List<Skill> skills) {
        super(Actor.Kind.PLAYER, "player", "you", 
                "player", name + " (you)", 0L, location, 
                Category.lookup("player"), null, null, 
                statsBlock.toStats(), skills);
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
        for (Ability choice: classChoices.get(klass)) {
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
        
        int strength = stats[Ability.STR.ordinal()];
        int dexterity = stats[Ability.DEX.ordinal()];
        int charisma = stats[Ability.CHA.ordinal()];
        int wisdom = stats[Ability.WIS.ordinal()];
        int intelligence = stats[Ability.INT.ordinal()];
        int constitution = stats[Ability.CON.ordinal()];
        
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
        List<Skill> skills = Collections.emptyList();
        return new Player(location, name, race, klass, statsBlock, skills);
    }
}
