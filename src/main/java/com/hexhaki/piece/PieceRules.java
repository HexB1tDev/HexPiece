package com.hexhaki.piece;

/** 2.1.1: the numbers of HexPiece's own progression (pure, tested in {@code PieceTests}). */
public final class PieceRules {
    /** A fighting style's mastery runs 0..MAX (as the Haki paths do). */
    public static final int MAX_MASTERY = 1000;
    /** How much harder a style hits at full mastery than at none. */
    public static final float MASTERY_DAMAGE = 0.6F;

    /**
     * A pirate's titles by bounty (berries) and a marine's ranks by honor: {threshold, name}. 4.5.1, the owner's tables ("New Pirate
     * Ranks and Marines (Bounty/Honor Increases their REP)"): pirates "Grunt (Starter) Novice (1 Million Bounty - 10) Rookie (10-20
     * Million) Dangerous (20-100 Million) Super-Nova (100-750 Million) Warlord (750 - 2.5 Billion) Emperor Of The Sea (2.5 - 5 Billion)
     * King Of The Pirates (5+ Billion)"; marines "Recruit (Starter) Seaman (1 Million - 10 Million Honor) Petty Officer (10 - 20 Million
     * Honor) Lieutenant (20 - 100 Million Honor) Captain (100 - 750 Million Honor) Vice Admiral (750 Million - 2.5 Billion Honor) Admiral
     * (2.5 - 5 Billion Honor) Fleet Admiral (5+ Billion Honor)". A marine's honor counts in the same millions as a pirate's bounty.
     */
    static final Object[][] PIRATE_TITLES = {
        {0L, "Grunt"}, {1_000_000L, "Novice"}, {10_000_000L, "Rookie"}, {20_000_000L, "Dangerous"}, {100_000_000L, "Super-Nova"},
        {750_000_000L, "Warlord"}, {2_500_000_000L, "Emperor Of The Sea"}, {5_000_000_000L, "King Of The Pirates"}};
    static final Object[][] MARINE_RANKS = {
        {0L, "Recruit"}, {1_000_000L, "Seaman"}, {10_000_000L, "Petty Officer"}, {20_000_000L, "Lieutenant"}, {100_000_000L, "Captain"},
        {750_000_000L, "Vice Admiral"}, {2_500_000_000L, "Admiral"}, {5_000_000_000L, "Fleet Admiral"}};
    /** How many ranks a side has (the same for both: eight). */
    public static final int RANKS = 8;
    /**
     * 4.5.1 (the owner: "Emperor of the Sea, King Of The pirates, Admiral and fleet admiral ARE LOCKED for player and special NPCS only"):
     * the ranks from this one up are never given to an ordinary pirate or marine NPC.
     */
    public static final int LOCKED = 6;

    private PieceRules() {
    }

    public static int clampMastery(int mastery) {
        return Math.max(0, Math.min(MAX_MASTERY, mastery));
    }

    /** The damage multiplier a style's mastery gives (1 at none, 1.6 at full). */
    public static float masteryDamage(int mastery) {
        return 1.0F + MASTERY_DAMAGE * clampMastery(mastery) / (float) MAX_MASTERY;
    }

    /** Style mastery gained by landing a blow: more for heavier moves, less as the style nears its peak. */
    public static int masteryGain(int mastery, int weight) {
        int base = Math.max(1, weight);
        return mastery >= 800 ? Math.max(1, base / 2) : base;
    }

    /** The title or rank for a side's renown. */
    public static String title(Faction faction, long renown) {
        Object[][] table = faction == Faction.MARINE ? MARINE_RANKS : faction == Faction.PIRATE ? PIRATE_TITLES : null;
        if (table == null) {
            return "Drifter";
        }
        String best = (String) table[0][1];
        for (Object[] row : table) {
            if (renown >= (Long) row[0]) {
                best = (String) row[1];
            }
        }
        return best;
    }

    /** The next title's threshold above {@code renown}, or -1 at the top. */
    public static long nextTitle(Faction faction, long renown) {
        Object[][] table = faction == Faction.MARINE ? MARINE_RANKS : PIRATE_TITLES;
        for (Object[] row : table) {
            if ((Long) row[0] > renown) {
                return (Long) row[0];
            }
        }
        return -1;
    }

    /** 4.2.6: the renown a side's top title takes (King Of The Pirates' bounty, the Fleet Admiral's honor); 0 for a drifter. */
    public static long top(Faction faction) {
        Object[][] table = faction == Faction.MARINE ? MARINE_RANKS : faction == Faction.PIRATE ? PIRATE_TITLES : null;
        return table == null ? 0L : (Long) table[table.length - 1][0];
    }

    /** 4.5.1: a side's rank for its renown (0 Grunt or Recruit to 7 King Of The Pirates or Fleet Admiral; 0 for a drifter). */
    public static int rank(Faction faction, long renown) {
        Object[][] table = faction == Faction.MARINE ? MARINE_RANKS : faction == Faction.PIRATE ? PIRATE_TITLES : null;
        if (table == null) {
            return 0;
        }
        int rank = 0;
        for (int i = 0; i < table.length; i++) {
            if (renown >= (Long) table[i][0]) {
                rank = i;
            }
        }
        return rank;
    }

    /** 4.5.1: the name of a side's rank {@code rank} (0 to 7). */
    public static String rankName(Faction faction, int rank) {
        Object[][] table = faction == Faction.MARINE ? MARINE_RANKS : PIRATE_TITLES;
        return (String) table[Math.max(0, Math.min(table.length - 1, rank))][1];
    }

    /**
     * 4.5.1 (the owner: "Defeat Marines of all the different ranks (the greater the Rank the more the honor gained ...)", and the same of
     * pirates for marines): what beating one of the other side of rank {@code rank} (0 to 7) is worth, in berries of bounty or of honor.
     */
    static final long[] RANK_WORTH = {2_500_000L, 5_000_000L, 9_000_000L, 20_000_000L, 35_000_000L, 120_000_000L, 400_000_000L,
        1_000_000_000L};

    public static long renownForRank(int rank) {
        return RANK_WORTH[Math.max(0, Math.min(RANK_WORTH.length - 1, rank))];
    }

    /** The rank an NPC of the other side counts as: a grunt a Grunt or Recruit, an officer a Rookie or Petty Officer, a captain a Super-Nova or Captain. */
    public static int npcRank(int npc) {
        return new int[] {0, 2, 4}[Math.max(0, Math.min(2, npc))];
    }

    /** Renown for beating an NPC of the other side: its rank 0 (grunt), 1 (officer), 2 (captain); nothing for a drifter. */
    public static long renownFor(Faction faction, int rank) {
        return faction.choice() ? renownForRank(npcRank(rank)) : 0L;
    }

    /** 4.5.1 (the owner: "help civilians"): felling what was attacking a townsperson, for a pirate's bounty or a marine's honor. */
    public static final long HELP_CIVILIAN = 1_000_000L;

    /**
     * 4.5.1: a marine's old merit (4.4.9 and before: 0 to 7,000 over twelve ranks) as honor in the new table, rank for rank: each old
     * rank's threshold to the new rank of its name (Seaman 10 to 1 million, Petty Officer 40 to 10 million, Lieutenant 220 to 20
     * million, Captain 700 to 100 million, Vice Admiral 2,500 to 750 million, Admiral 4,000 to 2.5 billion, Fleet Admiral 7,000 to 5
     * billion), straight between them; the old ranks without a new one (Ensign, Commander, Commodore, Rear Admiral) fall between.
     */
    public static long honorFromMerit(long merit) {
        long[][] anchors = {{0L, 0L}, {10L, 1_000_000L}, {40L, 10_000_000L}, {220L, 20_000_000L}, {700L, 100_000_000L},
            {2500L, 750_000_000L}, {4000L, 2_500_000_000L}, {7000L, 5_000_000_000L}};
        if (merit <= 0) {
            return 0L;
        }
        for (int i = 1; i < anchors.length; i++) {
            if (merit <= anchors[i][0]) {
                long[] a = anchors[i - 1];
                long[] b = anchors[i];
                return a[1] + (long) ((double) (merit - a[0]) / (b[0] - a[0]) * (b[1] - a[1]));
            }
        }
        return 5_000_000_000L + (merit - 7000L) * 714_000L;
    }

    /**
     * 4.5.1 (the owner: "Titles before the name ... Pirates: (Color Red) (Custom pirate tag before the name)"): what goes before a
     * player's name: a pirate's skull tag and title, a marine's rank; nothing for a drifter.
     */
    public static String namePrefix(Faction faction, long renown) {
        if (faction == Faction.PIRATE) {
            return PIRATE_TAG + " " + title(faction, renown) + " ";
        }
        return faction == Faction.MARINE ? title(faction, renown) + " " : "";
    }

    /** The pirate tag: a skull and crossbones (Minecraft's font draws it). */
    public static final String PIRATE_TAG = "\u2620";

    /** Berries as the wanted posters print them: 1,234,000. */
    public static String berries(long amount) {
        return String.format(java.util.Locale.ROOT, "%,d", amount);
    }
}
