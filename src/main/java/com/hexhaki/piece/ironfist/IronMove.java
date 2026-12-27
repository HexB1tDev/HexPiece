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
package com.hexhaki.piece.ironfist;

/**
 * Iron Fist, Garp's fighting style: its moves as the panel, the logbook and both sides know them, with their beats (ticks, 20 a
 * second). Pure: server/IronFist throws them, client/ironfist/IronFx draws them on these very beats.
 */
public enum IronMove {
    PUNCH("Punches", "LMB", Need.NONE, 0,
        "A boxer's four-blow chain: a left jab, a right cross, a left hook, then the Iron Hammer, an overhand right brought down with"
            + " the whole body behind it that throws the target back. Pressed again in time, the chain carries on; after a pause it starts"
            + " again from the jab."),
    LOVE("Fist of Love", "RMB", Need.NONE, 30,
        "The right fist breathed on, raised straight up and brought down on the target's head: stunned and driven down. Cuts into an"
            + " attack and carries on a combo."),
    METEOR("Meteor Fist", "Z hold", Need.NONE, 100,
        "Held: a black iron cannonball in the right hand, drawn back behind the head in a pitcher's wind-up, the other arm pointed at"
            + " the target. Released, it is hurled faster than any cannon shot and explodes on what it meets, at full power however long"
            + " the wind-up is held."),
    CRUSHER("Mountain Crusher", "X", Need.ARMAMENT, 160,
        "Low and wide, the coated fist clenched at the waist, then one tremendous step into an uppercut: launched up and away through"
            + " the blocks in their path. Breaks any guard."),
    BLUE_HOLE("Blue Hole", "C", Need.RYOU, 300,
        "An uppercut. If it lands, the target flies up, the user leaps after it, seizes it in the air and throws it down into the"
            + " ground, hard: a hole fifteen blocks deep, the target stunned at its bottom. A miss ends it there."),
    DIVIDE("Galaxy Divide", "V", Need.RYOU, 400,
        "A leap up at them, the fist pulled back and loaded with Haki, then a straight punch that fires a beam of galaxy light, forty"
            + " blocks at most. Where it lands, everything is divided down the middle, twenty blocks tall, and thrown apart."),
    INFINITUM("Infinitum Explosion", "B", Need.RYOU, 500,
        "A barrage of punches faster and faster until the arms blur, advancing and tearing the ground ahead, ended by one devastating"
            + " punch that blows everything away.");

    /** What a move needs on to be thrown. */
    public enum Need {
        NONE(""),
        ARMAMENT("Armament"),
        RYOU("Ryou");

        public final String text;

        Need(String text) {
            this.text = text;
        }
    }

    private final String display;
    private final String key;
    private final Need need;
    private final int cooldown;
    private final String description;

    IronMove(String display, String key, Need need, int cooldown, String description) {
        this.display = display;
        this.key = key;
        this.need = need;
        this.cooldown = cooldown;
        this.description = description;
    }

    public String display() {
        return this.display;
    }

    public String key() {
        return this.key;
    }

    public Need need() {
        return this.need;
    }

    public int cooldown() {
        return this.cooldown;
    }

    public String description() {
        return this.description;
    }

    /** The panel's rows, in the keys' order (LMB, RMB, Z, X, C, V, B). */
    public static final IronMove[] PANEL = {PUNCH, LOVE, METEOR, CRUSHER, BLUE_HOLE, DIVIDE, INFINITUM};

    // --- the beats ------------------------------------------------------------------------------------------------------

    /** The punches: a boxer's chain of four blows, a left jab, a right cross, a left hook and the Iron Hammer (an overhand right)
     *  that ends it. Each press within {@link #COMBO_KEEP} ticks of the last blow's end throws the next; a slower press, or one
     *  after the hammer, starts again from the jab. Per blow: its clip, its length (the next press waits for it), the tick it
     *  lands on, its reach, its damage bare and its push (forward, then up). The hammer is slower, hits harder and throws the body back. */
    public static final String[] PUNCH_CLIPS = {"style_brawler_m1_jab", "style_brawler_m1_straight", "style_brawler_m1_hook",
        "style_brawler_m1_hammer"};
    public static final int[] PUNCH_EVERY = {6, 7, 8, 14};
    public static final int[] PUNCH_HITS = {2, 2, 3, 5};
    public static final double[] PUNCH_REACHES = {3.2, 3.2, 3.4, 3.8};
    public static final float[] PUNCH_DAMAGE = {4.0F, 4.0F, 5.0F, 7.0F};
    public static final double[] PUNCH_PUSH = {0.2, 0.25, 0.4, 1.2};
    /** 6.0.6: how heavy each blow lands (style/BlowFeel): the jab light, the cross and the hook medium, the Iron Hammer a finisher. */
    public static final com.hexhaki.piece.style.Hit.Weight[] PUNCH_WEIGHTS = {com.hexhaki.piece.style.Hit.Weight.LIGHT,
        com.hexhaki.piece.style.Hit.Weight.MEDIUM, com.hexhaki.piece.style.Hit.Weight.MEDIUM, com.hexhaki.piece.style.Hit.Weight.FINISHER};
    public static final double[] PUNCH_LIFT = {0.05, 0.05, 0.1, 0.35};
    /** The fist each blow is thrown with (1 the right, -1 the left): the jab and the hook the left's, the cross and the hammer the right's. */
    public static final double[] PUNCH_SIDE = {-1.0, 1.0, -1.0, 1.0};
    /** How far over the user's chest the blows land: the chain is thrown at chin height. */
    public static final double PUNCH_UP = 0.25;
    /** How far down the overhand hammer's shock is driven through what it hits (added to the look, then made a unit). */
    public static final double HAMMER_DOWN = 0.45;
    /** Armament on the fist: so much more damage a blow. */
    public static final float PUNCH_COATED = 1.0F;
    /** Ticks after a blow's end that the next press still chains. */
    public static final int COMBO_KEEP = 12;
    public static final int COMBO = 4;

    /** The blow a press throws: the one after {@code last} when it comes within {@link #COMBO_KEEP} ticks of that blow's end, else
     *  the jab ({@code last} -1 for none, {@code since} the ticks since {@code last} began). */
    public static int nextPunch(int last, long since) {
        if (last < 0 || last >= COMBO - 1 || since > PUNCH_EVERY[last] + COMBO_KEEP) {
            return 0;
        }
        return last + 1;
    }
    /** Fist of Love: its clip, its whole length and its blow (the fist breathed on, raised, brought down). */
    public static final String LOVE_CLIP = "style_brawler_love";
    public static final int LOVE_TICKS = 12;
    public static final int LOVE_HIT = 6;
    public static final double LOVE_REACH = 3.4;
    /** Meteor Fist: a full hold (before 3.6.1, when the hold still mattered), the longest; the throw lets go on this tick of its clip. */
    public static final int METEOR_FULL = 40;
    public static final int METEOR_MOST = 80;
    public static final int METEOR_THROW = 3;
    public static final int METEOR_FLIGHT = 40;

    /** The cannonball's radius: one size however long the hold. */
    public static final double METEOR_RADIUS = 0.55;

    public static double meteorSpeed(double charge) {
        return 2.4 + 1.8 * charge;
    }

    public static double meteorBlast(double charge) {
        return 3.0 + 3.0 * charge;
    }

    /**
     * How full Meteor Fist is after {@code held} ticks: always full. Every throw is at full power (the fastest ball, the 6-block blast,
     * its damage); holding Z only aims.
     */
    public static double meteorCharge(double held) {
        return 1.0;
    }

    /** Mountain Crusher: the coil, the step and uppercut, its whole length, how far it reaches, how long the launched body tears blocks. */
    public static final int CRUSHER_COIL = 10;
    public static final int CRUSHER_HIT = 13;
    public static final int CRUSHER_TICKS = 24;
    public static final double CRUSHER_REACH = 3.8;
    public static final int CRUSHER_TEAR = 14;
    /**
     * Blue Hole: an uppercut; a miss ends it there, a hit sends the body flying, the user leaps after it, grabs it and throws it down
     * into the ground, hard. The uppercut lands at HOLE_HIT; from there
     * the body flies up HOLE_HEIGHT blocks over HOLE_RISE ticks, the user leaps after it at HOLE_JUMP for HOLE_LEAP ticks and grabs it at
     * the top (HOLE_RISE), holds it HOLE_HANG ticks, throws it down (HOLE_FALL ticks to the ground: the hole, HOLE_DEPTH deep, stunned at
     * its bottom HOLE_STUN ticks) and comes down after it to the hole's edge (HOLE_DROP ticks).
     */
    public static final int HOLE_HIT = 6;
    public static final double HOLE_REACH = 3.6;
    public static final int HOLE_RISE = 8;
    public static final double HOLE_HEIGHT = 9.0;
    public static final int HOLE_JUMP = 2;
    public static final int HOLE_LEAP = HOLE_RISE - HOLE_JUMP;
    public static final int HOLE_HANG = 4;
    public static final int HOLE_FALL = 4;
    public static final int HOLE_DROP = 10;
    public static final int HOLE_TICKS = HOLE_HIT + HOLE_RISE + HOLE_HANG + 1 + HOLE_DROP + 6;
    /** The uppercut missing: a short cooldown (ticks). */
    public static final int HOLE_MISS_COOLDOWN = 40;
    public static final int HOLE_DEPTH = 15;
    public static final int HOLE_STUN = 80;

    /** How high over its start the uppercut's body is {@code t} ticks after the hit (it flies up and slows to the top). */
    public static double holeRise(double t) {
        double u = Math.max(0.0, Math.min(1.0, t / HOLE_RISE));
        return HOLE_HEIGHT * (1.0 - (1.0 - u) * (1.0 - u));
    }

    /** How far down from the top to the ground the thrown body is {@code t} ticks after the throw (0 to 1, faster and faster). */
    public static double holeThrow(double t) {
        double u = Math.max(0.0, Math.min(1.0, t / HOLE_FALL));
        return u * u;
    }
    /**
     * Galaxy Divide: the crouch, the leap, and the punch that fires the beam. The beam flies {@link #DIVIDE_SPEED} blocks a tick to the
     * first block or body in its way, {@link #DIVIDE_LENGTH} at most; where it lands, what it hit is divided down the middle: a cut
     * {@link #DIVIDE_GAP} wide, {@link #DIVIDE_HEIGHT} tall (centred on the impact) and {@link #DIVIDE_DEPTH} on along the beam, the
     * bodies within {@link #DIVIDE_WIDTH} of it either side thrown apart. The cut's light lasts {@link #DIVIDE_SPLIT} ticks, the beam
     * {@link #DIVIDE_BEAM_FADE} after it lands.
     */
    public static final int DIVIDE_CROUCH = 6;
    public static final int DIVIDE_LEAP = 10;
    public static final int DIVIDE_PUNCH = 20;
    public static final double DIVIDE_SPEED = 8.0;
    public static final double DIVIDE_LENGTH = 40.0;
    public static final double DIVIDE_HEIGHT = 20.0;
    public static final double DIVIDE_DEPTH = 10.0;
    public static final double DIVIDE_GAP = 2.0;
    public static final double DIVIDE_WIDTH = 5.0;
    public static final float DIVIDE_DAMAGE = 26.0F;
    public static final int DIVIDE_SPLIT = 30;
    public static final int DIVIDE_BEAM_FADE = 10;

    /** Ticks the beam takes to fly {@code distance} blocks (at least one). */
    public static int divideTravel(double distance) {
        return Math.max(1, (int) Math.ceil(Math.max(0.0, distance) / DIVIDE_SPEED));
    }

    /** How open the cut is {@code age} ticks after the beam lands (0 shut, 1 fully apart): it tears open fast and stays. */
    public static double divideOpen(double age) {
        double u = Math.max(0.0, Math.min(1.0, age / 5.0));
        return 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
    }
    /** Infinitum Explosion: the stance, the barrage, the finishing punch's wind-up and blow, its whole length. */
    public static final int INF_STANCE = 10;
    public static final int INF_END = 70;
    public static final int INF_FINISH = 80;
    public static final int INF_TICKS = 94;

    /** The barrage's punch {@code k}'s tick: every 4 ticks at first, faster and faster to every tick. */
    public static int barrageTick(int k) {
        double t = INF_STANCE;
        for (int i = 0; i < k; i++) {
            t += Math.max(1.0, 4.0 - i * 0.12);
        }
        return (int) Math.round(t);
    }

    /** How many punches the barrage throws before its end. */
    public static int barrageCount() {
        int k = 0;
        while (barrageTick(k) < INF_END) {
            k++;
        }
        return k;
    }

    /**
     * A run of arrow keys (ironfist/GalaxyKeys), the Bajrang Gun's: so many of them, each to be pressed within so many ticks.
     */
    public static final int IMPACT_KEYS = 10;
    public static final int IMPACT_KEY_WINDOW = 30;
}
