package adventure;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
    
    private static EnumMap<Klass, Ability[]> classAbilities =
            new EnumMap<>(Klass.class);
    
    // These are the abilities to prioritize for each class based
    // on the Quick Build advice (choosing one of the alternatives).
    static {
        classAbilities.put(Klass.Barbarian, 
                new Ability[] {Ability.STR, Ability.CON});
        classAbilities.put(Klass.Bard, 
                new Ability[] {Ability.CHA, Ability.DEX});
        classAbilities.put(Klass.Cleric, 
                new Ability[] {Ability.WIS, Ability.STR, Ability.CON});
        classAbilities.put(Klass.Fighter, 
                new Ability[] {Ability.STR, Ability.CON, Ability.DEX});
        classAbilities.put(Klass.Monk, 
                new Ability[] {Ability.DEX, Ability.WIS});
        classAbilities.put(Klass.Paladin, 
                new Ability[] {Ability.STR, Ability.CHA});
        classAbilities.put(Klass.Ranger, 
                new Ability[] {Ability.DEX, Ability.WIS});
        classAbilities.put(Klass.Rogue, 
                new Ability[] {Ability.DEX, Ability.WIS});
        classAbilities.put(Klass.Sorcerer, 
                new Ability[] {Ability.CHA, Ability.CON});
        classAbilities.put(Klass.Warlock, 
                new Ability[] {Ability.CHA, Ability.CON});
        classAbilities.put(Klass.Wizard, 
                new Ability[] {Ability.INT, Ability.CON});
    }
    
    private record ClassSkillData(
            EnumSet<Skill> skills,
            int nosSkills) {
        private ClassSkillData(int nosSkills, Skill skill, Skill ...skills) {
            this(EnumSet.of(skill, skills), nosSkills);
        }
    }
    
    private static EnumMap<Klass, ClassSkillData> classSkills =
            new EnumMap<>(Klass.class);
    
    // The following are the allowed skills for each class and 
    // the number that can be chosen in each case.
    static {
        classSkills.put(Klass.Barbarian, 
                new ClassSkillData(2, Skill.AnimalHandling, Skill.Athletics,
                        Skill.Intimidation, Skill.Nature, 
                        Skill.Perception, Skill.Survival));
        classSkills.put(Klass.Bard, 
                new ClassSkillData(3, Skill.values()[0], Skill.values()));
        classSkills.put(Klass.Cleric, 
                new ClassSkillData(2, Skill.History, Skill.Insight,
                        Skill.Medicine, Skill.Persuasion, Skill.Religion));
        classSkills.put(Klass.Fighter, 
                new ClassSkillData(2, Skill.Acrobatics, Skill.AnimalHandling, 
                        Skill.Athletics, Skill.History, Skill.Insight, 
                        Skill.Intimidation, Skill.Perception, Skill.Survival));
        classSkills.put(Klass.Monk, 
                new ClassSkillData(2, Skill.Acrobatics, Skill.Athletics,
                        Skill.History, Skill.Insight, Skill.Religion,
                        Skill.Stealth));
        classSkills.put(Klass.Paladin, 
                new ClassSkillData(2, Skill.Athletics, Skill.Insight, 
                        Skill.Intimidation, Skill.Medicine, Skill.Persuasion,
                        Skill.Religion));
        classSkills.put(Klass.Ranger, 
                new ClassSkillData(3, Skill.AnimalHandling, Skill.Athletics, 
                        Skill.Insight, Skill.Investigation, Skill.Nature, 
                        Skill.Perception, Skill.Stealth, Skill.Survival));
        classSkills.put(Klass.Rogue, 
                new ClassSkillData(4, Skill.Acrobatics, Skill.Athletics, 
                        Skill.Deception, Skill.Insight, Skill.Intimidation, 
                        Skill.Investigation, Skill.Perception, Skill.Performance, 
                        Skill.Persuasion, Skill.SleightOfHand, Skill.Stealth));
        classSkills.put(Klass.Sorcerer, 
                new ClassSkillData(2, Skill.Arcana, Skill.Deception, 
                        Skill.Insight, Skill.Intimidation, Skill.Persuasion,
                        Skill.Religion));
        classSkills.put(Klass.Warlock, 
                new ClassSkillData(2, Skill.Arcana, Skill.Deception, 
                        Skill.History, Skill.Intimidation, Skill.Investigation, 
                        Skill.Nature, Skill.Religion));
        classSkills.put(Klass.Wizard, 
                new ClassSkillData(2, Skill.Arcana, Skill.History, 
                        Skill.Insight, Skill.Investigation, Skill.Medicine, 
                        Skill.Religion));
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
        
        EnumMap<Ability, Integer> stats = generateAbilities(race, klass);
        
        // AC for character without any armor
        int armorClass = 10 + StatsBlock.modifier(stats.get(Ability.DEX));
        
        // Damage for character without a weapon
        Dice damage = new Dice(
                0, 6, 1 + StatsBlock.modifier(stats.get(Ability.STR)));
        
        // Max hit points (at level 1)
        int hitPoints = StatsBlock.modifier(stats.get(Ability.CON)) +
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
                stats.get(Ability.STR), stats.get(Ability.DEX), 
                stats.get(Ability.CHA), stats.get(Ability.WIS),
                stats.get(Ability.INT), stats.get(Ability.CON), 
                level, damage, 0, armorClass, hitPoints, 0);
        List<Skill> skills = generateSkills(klass, stats);
        return new Player(location, name, race, klass, statsBlock, skills);
    }

    // TODO explore other strategies for generating the abilities
    private static EnumMap<Ability, Integer> generateAbilities(
            Race race, Klass klass) {
        EnumMap<Ability, Integer> abilityScores = new EnumMap<>(Ability.class);
        Dice dice = Dice.valueOf("3d6");
        int[] scores = new int[6];
        
        // Generate and sort 6 x 3d6 scores
        for (int i = 0; i <= 5; i++) {
            scores[i] = dice.roll();
        }
        Arrays.sort(scores);
        
        // Assign the best scores according to class choice preferences
        // and the remainder sequentially
        int taken = 5;
        for (Ability choice: classAbilities.get(klass)) {
            abilityScores.put(choice,  scores[taken--]);
        }
        for (Ability ability: Ability.values()) {
            if (abilityScores.get(ability) == null) {
                abilityScores.put(ability, scores[taken--]);
            }
        }
        
        // Add in the race-based statistic bonuses
        int[] raceStats = Player.raceStats.get(race);
        for (Ability ability: Ability.values()) {
            abilityScores.put(ability, 
                    abilityScores.get(ability) + raceStats[ability.ordinal()]);
        }
        return abilityScores;
    }

    // TODO explore other strategies for generating the skills
    private static List<Skill> generateSkills(
            Klass klass, EnumMap<Ability, Integer> abilityScores) {
        List<Map.Entry<Ability, Integer>> entries = 
                new ArrayList<>(abilityScores.entrySet());
        entries.sort(Comparator.comparing(Map.Entry::getValue));
        
        List<Skill> skills = new ArrayList<>();
        
        ClassSkillData data = classSkills.get(klass);
        Ability best = entries.remove(entries.size() - 1).getKey();
        List<Skill> allowedSkills = new ArrayList<>(data.skills);
        Collections.shuffle(allowedSkills);
        
        // Select skills from 'allowed', giving priority to those that
        // associated with the character's highest scoring abilities.
        for (int i = 0; i < data.nosSkills; /**/) {
            Ability a = best;
            Optional<Skill> skill = allowedSkills.stream()
                    .filter(s -> s.getAbility().equals(a))
                    .findAny();
            if (skill.isPresent()) {
                skills.add(skill.get());
                allowedSkills.remove(skill.get());
                i++;
            } else {
                best = entries.remove(entries.size() - 1).getKey();
            }
        }
        return skills;
    }
}
