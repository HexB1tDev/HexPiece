package com.hexhaki.piece.npc;

/**
 * 4.6.5: Shanks's Conqueror's Haki, pure (server/ShanksHaki follows it; tested in NpcTests.shanks). The owner: "Whenever a player starts
 * charging near him, he can like retaliate and just like start charging his own. When the player lets go, he also lets go at the same
 * time, just like a normal player would. It's also like an AI custom, like, he has pretty advanced [Haki], so the player needs to have a
 * reasonable amount of Conqueror's [Haki] progress done."
 *
 * <p>His side of a clash (server/ConquerorClash, haki/ConquerorClashRules) is a player's with {@link #MASTERY} of the 1000, tapping
 * {@link #rate} times a tick: steady, harder when the bar comes against him, easier when he is ahead. Against him a player near 300
 * mastery loses even clicking 16 times a second for the whole clash; near 500 they must click about 12 a second, near 700 about 8; a
 * master wins at about 6 (NpcTests.shanks runs the clash's own rules).
 */
public final class ShanksRules {
    /** His Conqueror's mastery (of 1000): an Emperor's. */
    public static final int MASTERY = 850;
    /** A player charging their Conqueror's release this near (blocks) is answered with his own charge. */
    public static final double REACH = 24.0;
    /** He lets his charge go when the one he answers is this far (blocks). */
    public static final double LETS_GO = 40.0;
    /** His taps a tick in a clash, about 6.4 a second, and how much the bar's place moves it (both ways), within LEAST..MOST. */
    public static final double TAPS = 0.32;
    public static final double PRESS = 0.10;
    public static final double LEAST = 0.26;
    public static final double MOST = 0.42;
    /** His alignment (Alignment: -100..100): good (the loser's stun and the cut-in's friendly look by it). */
    public static final int ALIGNMENT = 80;

    /** 4.6.8: his Observation: the share of blows he side-steps, and the least ticks between two side-steps. */
    public static final double SIDESTEP = 0.25;
    public static final long SIDESTEP_GAP = 60;

    /** Whether a blow {@code since} ticks after his last side-step is side-stepped ({@code roll} 0..1). */
    public static boolean sidesteps(long since, double roll) {
        return since >= SIDESTEP_GAP && roll < SIDESTEP;
    }

    /**
     * His clips by code (0: none): his OWN (tools/shanks_anims.py; client/npc/ConquerorPoses), made for his body as it is drawn: the right
     * arm only, straight (an NPC has no elbows), never the head. The players' clips laid a straight arm across his face and pushed a
     * block of an arm over his chest on the card (the owner: "Have you seen the fucking body").
     */
    public static final String[] CLIPS = {"", "shanks_charge", "shanks_clash", "shanks_win", "shanks_lose"};
    public static final int CHARGE = 1;
    public static final int CLASH = 2;
    public static final int WIN = 3;
    public static final int LOSE = 4;

    private ShanksRules() {
    }

    /** The code of the clip {@code name}: his own, or the clash's player clip it stands for (server/ConquerorClash), 0 for none. */
    public static int clip(String name) {
        for (int i = 1; i < CLIPS.length; i++) {
            if (CLIPS[i].equals(name)) {
                return i;
            }
        }
        return switch (name) {
            case "conqueror_good_charge", "conqueror_evil_charge", "conqueror_gear5_charge" -> CHARGE;
            case "conqueror_clash" -> CLASH;
            case "conqueror_will_friendly", "conqueror_will_dark" -> WIN;
            case "conqueror_clash_overwhelmed" -> LOSE;
            default -> 0;
        };
    }

    /** His tap rate a tick with the bar at {@code barHis} (1: at his foe's side, he is winning; -1: at his own, he is losing). */
    public static double rate(double barHis) {
        return Math.max(LEAST, Math.min(MOST, TAPS - PRESS * barHis));
    }

    /** {@code carry} (his taps not yet whole, 0..1) plus a tick at {@code rate}: the whole taps this tick and the new carry. */
    public static int taps(double[] carry, double rate) {
        carry[0] += Math.max(0.0, Math.min(1.0, rate));
        int whole = (int) Math.floor(carry[0]);
        carry[0] -= whole;
        return whole;
    }

    /** His charge a tick (of 100): a player's, the original's 0.625 times his mastery's speed (server/ConquerorAura.speed). */
    public static double chargeRate() {
        double t = Math.max(0.0, Math.min(1.0, MASTERY / 1000.0));
        return 0.625 * (1.0 + 2.2 * Math.pow(t, 0.85));
    }

    /** His charge (0..100) {@code ticks} after he began. */
    public static int charge(long ticks) {
        return (int) Math.max(0, Math.min(100, Math.floor(ticks * chargeRate())));
    }

    /** How often his charge's lightning goes out (ticks), as the original sends a player's: every 24 ticks, every 36 near full. */
    public static int visualGap(int charge) {
        return charge >= 95 ? 36 : 24;
    }
}
