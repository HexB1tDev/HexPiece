package com.hexhaki.piece.progress;

/**
 * The owner's Progression list, phase 1: the client's copy of its own player's level, XP and spent points, as the server last sent them
 * (network/S2CProgress; plain data, no client class: the log's Masteries page, the health bar's level, the fruit moves' locks read it).
 */
public final class Mine {
    public static volatile int level = 1;
    public static volatile long xp;
    public static volatile int[] spent = new int[Attribute.values().length];

    private Mine() {
    }

    public static void set(int level, long xp, int[] spent) {
        Mine.level = Math.max(1, level);
        Mine.xp = Math.max(0, xp);
        int[] s = new int[Attribute.values().length];
        for (int i = 0; i < s.length && i < spent.length; i++) {
            s[i] = Math.max(0, spent[i]);
        }
        Mine.spent = s;
    }

    public static int points(Attribute a) {
        int[] s = spent;
        return a.ordinal() < s.length ? s[a.ordinal()] : 0;
    }

    /** The points still free. */
    public static int free() {
        int used = 0;
        for (int v : spent) {
            used += v;
        }
        return Math.max(0, ProgressRules.points(level) - used);
    }
}
