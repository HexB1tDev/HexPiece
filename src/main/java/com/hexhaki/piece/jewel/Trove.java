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
package com.hexhaki.piece.jewel;

import java.util.function.DoubleSupplier;

/**
 * The ten named treasures (pure): one for each hall of the vaults, each warlord, the Kraken and Pyrrhax, won from nobody else. Each is worn over
 * everything, one at a time, seen by all, and does one small thing for its wearer that no fight is decided by. No merchant can pay for one; it is
 * worn, kept or given away, and says for good who found it first.
 */
public enum Trove {
    HALO("halo", "Halo of the First Sun", "vault:sun", "the Vault of the Sun", Spot.BACK, 0xFFD24A, "It lights the dark for whoever wears it"),
    EYE("eye", "Eye of the Elder Dragon", "vault:dragon", "the Vault of the Dragon", Spot.NECK, 0xFF9A3C, "It opens when something hunts its wearer"),
    TIDE("tide", "Crown of the Drowned King", "vault:deep", "the Vault of the Deep", Spot.HEAD, 0x58E0D2, "Breath never runs out under water"),
    KASA("kasa", "Kasa of the Ashen Ronin", "warlord:sojin", "Sojin, the Ashen Ronin", Spot.HEAD, 0xE8C878, "Its wearer walks up a block without a jump"),
    STAR("star", "Epaulettes of the Falling Star", "warlord:seraphine", "Admiral Seraphine Voss, the Falling Star", Spot.SHOULDERS, 0x9CC8FF, "A fall does half its harm"),
    PELT("pelt", "Pelt of the Storm Jarl", "warlord:halvard", "Halvard, the Storm Jarl", Spot.SHOULDERS, 0xB8CFE6, "At the helm, the trade wind rises half again as fast"),
    MASK("mask", "Mask of the Burning Gate", "warlord:rashomaru", "Rashomaru, the Ogre of the Burning Gate", Spot.HEAD, 0xFF5A46, "Common monsters notice its wearer from half as far"),
    WINGS("wings", "Wings of the Night Queen", "warlord:valeria", "Valeria Noctis, the Night Queen", Spot.BACK, 0xB98CFF, "Its wearer sneaks almost as fast as they walk"),
    KRAKENLING("krakenling", "The Krakenling", "boss:kraken", "the Kraken", Spot.HEAD, 0xC583E8, "It reaches for the chests that float near its wearer"),
    HORNS("horns", "Horns of the Crimson Tyrant", "boss:dragon", "Pyrrhax, the Crimson Tyrant", Spot.HEAD, 0xFF4A38, "Fire goes out on its wearer in a second");

    /** Where one is worn, and so what of the jewelry gives way to it: a crown to what is on the head, a necklace to what hangs on the chest. */
    public enum Spot {
        HEAD(Wear.HEAD), NECK(Wear.NECK), BACK(null), SHOULDERS(null);

        /** The jewel's place it takes while it is worn; null: none. */
        public final Wear over;

        Spot(Wear over) {
            this.over = over;
        }
    }

    /**
     * How often in a thousand it is found by one who has not found it: at first, more for every time it was not there, and for each step of the Dread. A
     * warlord and a vault pay a player once in three hours; the Kraken and Pyrrhax are seen once in many ({@link #beast}), so theirs are found in fewer
     * falls.
     */
    public static final int FIRST = 30;
    public static final int MISS = 3;
    public static final int BEAST_FIRST = 150;
    public static final int BEAST_MISS = 50;
    public static final int DEPTH = 10;
    /** ... and by one who has: for a friend. */
    public static final int AGAIN = 10;
    public static final int BEAST_AGAIN = 50;

    /** What a town's jeweler gives for one, should its owner part with it (Hexes): above any jewel, and little beside what it took to find. */
    public static final int WORTH = 150_000;

    /** How long a second lasts for the fire on the wearer of the horns (ticks), and how much of a fall the epaulettes leave. */
    public static final int BURNS = 20;
    public static final double FALL = 0.5;
    /** How much of the distance a common monster sees the mask's wearer from. */
    public static final double SEEN = 0.5;
    /** How much higher the kasa's wearer steps (blocks: a whole one with the 0.6 of anybody). */
    public static final double STEP = 0.45;
    /** How many times as fast the trade wind rises for the pelt's wearer. */
    public static final double WIND = 1.5;
    /** How fast the wings' wearer sneaks, against walking (anybody: 0.3). */
    public static final double SNEAK = 0.8;
    /** ... and what the game leaves anybody of a step while sneaking. */
    private static final double SLOW = 0.3;
    /** How far the Krakenling reaches (blocks). */
    public static final double REACH = 14.0;

    public final String key;
    public final String label;
    /** What gives it up: "vault:", "warlord:" or "boss:" and its key. */
    public final String source;
    /** ... in words. */
    public final String from;
    public final Spot spot;
    public final int colour;
    /** What it does, in a line. */
    public final String perk;
    /** Its item: hexhaki:trove_&lt;key&gt;. */
    public final String item;

    Trove(String key, String label, String source, String from, Spot spot, int colour, String perk) {
        this.key = key;
        this.label = label;
        this.source = source;
        this.from = from;
        this.spot = spot;
        this.colour = colour;
        this.perk = perk;
        this.item = "trove_" + key;
    }

    /** What {@code source} gives up; null: nothing of the ten. */
    public static Trove from(String source) {
        for (Trove t : values()) {
            if (t.source.equals(source)) {
                return t;
            }
        }
        return null;
    }

    /** The one with {@code key}; null for none. */
    public static Trove of(String key) {
        for (Trove t : values()) {
            if (t.key.equals(key)) {
                return t;
            }
        }
        return null;
    }

    /** The one whose item is {@code id} ("hexhaki:trove_halo"); null for none. */
    public static Trove item(String id) {
        return id != null && id.startsWith("hexhaki:trove_") ? of(id.substring(14)) : null;
    }

    /** In the number of what somebody wears as everyone is told it: the dragon's eye is open. */
    public static final int OPEN = 0x40;

    /** One as a number for the wire: 0 none, else its place and one. */
    public static int code(Trove t) {
        return t == null ? 0 : t.ordinal() + 1;
    }

    public static Trove coded(int code) {
        return code > 0 && code <= values().length ? values()[code - 1] : null;
    }

    /** Whether it is one of the two great beasts' (the Kraken, Pyrrhax), who come seldom. */
    public boolean beast() {
        return this.source.startsWith("boss:");
    }

    /**
     * How often in a thousand it lies in the share of one who has missed it {@code missed} times since they first tried ({@code missed} below 0:
     * who has found it before), from a foe woken at {@code depth} of the Dread.
     */
    public int chance(int missed, int depth) {
        int deeper = DEPTH * com.hexhaki.piece.legend.Dread.clamp(depth);
        return missed < 0 ? (this.beast() ? BEAST_AGAIN : AGAIN) + deeper / 2
            : Math.min(1000, (this.beast() ? BEAST_FIRST : FIRST) + deeper + (this.beast() ? BEAST_MISS : MISS) * missed);
    }

    /** What the wings make of a step asked for while sneaking (forward or aside, -1 to 1 of a walk): never more than {@link #SNEAK}, nor less than it was. */
    public static float quick(float step) {
        double now = Math.abs(step);
        return now >= SNEAK ? step : (float) (Math.signum(step) * Math.min(SNEAK, now * SNEAK / SLOW));
    }

    /** Whether it is there this time. */
    public boolean found(int missed, int depth, DoubleSupplier roll) {
        return roll.getAsDouble() * 1000.0 < this.chance(missed, depth);
    }
}
