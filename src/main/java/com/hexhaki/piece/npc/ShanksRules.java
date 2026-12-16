/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.npc;

/**
 * 4.6.5: Shanks's Conqueror's Haki, pure (server/ShanksHaki follows it; tested in NpcTests.shanks). When a player charges a
 * Conqueror's release near him he answers with his own charge and lets it go when they do, as a player would; his Haki is an Emperor's,
 * so beating him in a clash asks for real Conqueror's progress.
 *
 * <p>6.2.6 (THE WILL OF BATTLE): his side of a clash's Battle of Wills (haki/BattleOfWills) is a player's with {@link #MASTERY} of the
 * 1000 whose timing is an Emperor's: in each opportunity he lands {@link #grade} (half Perfect, half Good, in an order drawn from the
 * clash's seed), never missing. A maxed Conqueror beats him landing half Perfects; near 500, two thirds; a fresh one only with a flawless
 * contest (NpcTests.shanks runs the contest's own rules).
 */
public final class ShanksRules {
    /**
     * His Conqueror's mastery (of 1000). 4.6.9 (the owner, maxed: "Shanks is still kicking my ass ... it should be just a little
     * easier"; then "Shanks is fucking unbeatable. No matter what I do"): 700 (was 850). The unbeatable part was a bug (the original's
     * fruit M1 cancelled the clash's taps: client/BodyLock now takes every click as a tap first).
     */
    public static final int MASTERY = 700;
    /** A player charging their Conqueror's release this near (blocks) is answered with his own charge. */
    public static final double REACH = 24.0;
    /** He lets his charge go when the one he answers is this far (blocks). */
    public static final double LETS_GO = 40.0;
    /** How many of the Battle of Wills' opportunities he lands Perfect (the rest Good), and how far off his Good ones are (ticks). */
    public static final int PERFECTS = 3;
    public static final double GOOD_OFF = 2.0;
    /** His alignment (Alignment: -100..100): good (the loser's stun and the cut-in's friendly look by it). */
    public static final int ALIGNMENT = 80;

    /**
     * 4.6.9 (the owner: "while NPC is being currently threatened, just like a player's charging Conqueror's [Haki] right in front of them,
     * like Shanks gets a speech bubble, just like in Hex Kagune or Hex Ghoul ... saying like, "Are you sure you want to do this?" ... A
     * bunch of voice lines like that"): his lines in a speech bubble over his head (client/npc/SeaFighterRenderer, ui/SpeechBubble),
     * short, his own (the owner's own line first), by code: set x 100 + index (0: none).
     */
    public static final String[] THREATENED = {"Are you sure you want to do this?", "Are you sure you're ready for this?",
        "Think hard. There's no going back.", "Stop. Right now.", "You don't know who you're facing.", "Do you really want to test my will?",
        "This is your last warning.", "Don't. You'll regret this.", "I won't ask again.", "So you've made your choice."};
    /**
     * When someone strikes him first. 4.6.9 (the owner, of the first lines: "when he's being actively threatened by a guy charging massive
     * amounts of Conqueror Haki ... it shouldn't be a playful thing ... you should actually get, like, serious"): grave, never playful.
     */
    public static final String[] STRUCK = {"That was a mistake.", "You'll regret that.", "You picked the wrong man.", "Now you've done it."};
    /** Winning a clash, sparing the one he beat. */
    public static final String[] SPARED = {"Go home and get stronger.", "That's enough for today.", "Get up when you're ready."};
    /** Losing one. */
    public static final String[] BEATEN = {"Ha! Not bad at all.", "You've got a real will, kid.", "Heh. You win this one."};
    public static final String[][] LINES = {THREATENED, STRUCK, SPARED, BEATEN};
    public static final int SAY_THREATENED = 1;
    public static final int SAY_STRUCK = 2;
    public static final int SAY_SPARED = 3;
    public static final int SAY_BEATEN = 4;
    /** How long a bubble shows (ticks), and how often a new threatened line comes while the charge goes on. */
    public static final int BUBBLE_TICKS = 70;
    public static final int THREAT_EVERY = 90;
    /** The least ticks between two struck lines. */
    public static final int STRUCK_EVERY = 200;

    /** The code of line {@code index} of set {@code set} (SAY_*). */
    public static int say(int set, int index) {
        String[] lines = LINES[Math.max(0, Math.min(LINES.length - 1, set - 1))];
        return set * 100 + Math.floorMod(index, lines.length);
    }

    /** The line of {@code code}, or null (0, or a code out of range). */
    public static String line(int code) {
        int set = code / 100;
        int index = code % 100;
        if (set < 1 || set > LINES.length || index < 0 || index >= LINES[set - 1].length) {
            return null;
        }
        return LINES[set - 1][index];
    }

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

    /**
     * His grade in opportunity {@code k} of a clash with {@code seed}: {@link #PERFECTS} Perfects and the rest Good, their order drawn from
     * the seed (the same clash, the same contest).
     */
    public static com.hexhaki.piece.haki.BattleOfWills.Grade grade(long seed, int k) {
        int n = com.hexhaki.piece.haki.BattleOfWills.OPPORTUNITIES;
        int[] order = new int[n];
        for (int i = 0; i < n; i++) {
            order[i] = i;
        }
        java.util.SplittableRandom r = new java.util.SplittableRandom(seed ^ 0x5348414E4B53L);
        for (int i = n - 1; i > 0; i--) {
            int j = r.nextInt(i + 1);
            int t = order[i];
            order[i] = order[j];
            order[j] = t;
        }
        for (int i = 0; i < Math.min(PERFECTS, n); i++) {
            if (order[i] == k) {
                return com.hexhaki.piece.haki.BattleOfWills.Grade.PERFECT;
            }
        }
        return com.hexhaki.piece.haki.BattleOfWills.Grade.GOOD;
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
