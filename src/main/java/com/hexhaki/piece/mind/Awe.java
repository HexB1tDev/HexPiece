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
package com.hexhaki.piece.mind;

import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaTalk;

/**
 * How one body takes a player's Conqueror's Haki, from the moment it is let out to the moment they are themselves again (pure; carried out
 * by server/HakiAwe). What a stranger does by the end of it is decided by their temper and by the colour of the will they have just felt: a
 * king's brings them to their knees, a protector's frightens few, a free one has them laughing, a furious one sends them running. The same
 * person takes the same will the same way every time. A player's own are proud of it, each in their way.
 */
public final class Awe {
    /** Who they are to the player whose Haki it is, and what their lines are called (npc/ConquerorLines). */
    public enum Who {
        LOVE, CHILD, CREW, FOLK, MARINE, PIRATE;

        public String word() {
            return this.name().toLowerCase(java.util.Locale.ROOT);
        }

        /** Whether they are the player's own. */
        public boolean own() {
            return this.ordinal() <= CREW.ordinal();
        }
    }

    public enum Stage {
        /** It has not reached them yet, or they lie felled by it. */
        WAIT(null),
        /** One of the player's own shows it: {@link Awe#proud}. */
        PROUD(null),
        /** Past its reach it still goes through them: thrown off balance, or leaned into. */
        STAGGER(Gesture.STAGGER), BRACE(Gesture.BRACE),
        /** On their feet, unable to look away. */
        MARVEL(Gesture.AWED),
        /** Felled, and up again: a hand to the head, and a look at whoever did it. */
        DAZED(Gesture.DAZED),
        KNEEL(Gesture.HOMAGE), BACK(Gesture.WARD), LAUGH(Gesture.LAUGH), COPY(Gesture.MIMIC),
        /** Away from there: their own fright takes over (server/Fear, npc/SeaFighter.flee). */
        RUN(null), OVER(null);

        /** What their body does meanwhile (null: nothing of this). */
        public final Gesture gesture;

        Stage(Gesture gesture) {
            this.gesture = gesture;
        }
    }

    /** How fast it spreads (ticks a block); how long past its turn it is still felt; the least one stands and stares. */
    static final double SPREADS = 0.35;
    static final int LATE = 60;
    static final int STARES = 40;
    static final int STARES_AFTER = 80;
    static final int BACKS = 46;
    static final int KNEELS = 100;

    private final Who who;
    private final SeaTalk.Temper temper;
    private final int seed;
    private final ConquerorWill will;
    private final double power;
    private final boolean unbowed;
    private final long at;
    private final long settles;
    private Stage stage = Stage.WAIT;
    private long until;
    private boolean felled;

    /**
     * Let out at {@code now} with {@code power} (0 to 1), {@code far} blocks off; the release goes on for {@code lasts} ticks. {@code unbowed}:
     * one who is a match for whoever let it out goes on with what they were at.
     */
    public Awe(Who who, SeaTalk.Temper temper, int seed, ConquerorWill will, double power, double far, boolean unbowed, long now, int lasts) {
        this.who = who;
        this.temper = temper;
        this.seed = seed;
        this.will = will;
        this.power = power;
        this.unbowed = unbowed;
        // their own have seen it before: they wait for the end of it, one after another
        this.at = who.own() ? now + lasts + 4 + who.ordinal() * 16L + Math.floorMod(seed, 14) : now + 1 + (long) (far * SPREADS) + Math.floorMod(seed, 4);
        this.settles = now + lasts + Math.floorMod(seed >> 4, 24);
    }

    public Who who() {
        return this.who;
    }

    public Stage stage() {
        return this.stage;
    }

    /** Whether it knocked them down. */
    public boolean felled() {
        return this.felled;
    }

    private Stage go(Stage next, long now, long lasts) {
        this.stage = next;
        this.until = now + lasts;
        return next;
    }

    /** One more tick of it, {@code down} while they lie on the ground. */
    public Stage step(long now, boolean down) {
        if (this.stage == Stage.OVER || this.stage == Stage.RUN) {
            return this.stage;
        }
        if (down) {
            if (this.who.own() || this.unbowed) {
                return this.go(Stage.OVER, now, 0);
            }
            this.felled = true;
            return this.stage == Stage.WAIT ? this.stage : this.go(Stage.WAIT, now, 0);
        }
        if (this.stage == Stage.WAIT) {
            if (this.felled) {
                return this.go(Stage.DAZED, now, Gesture.DAZED.ticks);
            }
            if (now < this.at) {
                return this.stage;
            }
            if (now > this.at + LATE) {
                return this.go(Stage.OVER, now, 0); // (their mind was elsewhere)
            }
            if (this.who.own()) {
                return this.go(Stage.PROUD, now, proud(this.who, this.temper, this.seed).ticks);
            }
            return this.unbowed || stands(this.temper, this.seed) ? this.go(Stage.BRACE, now, Gesture.BRACE.ticks)
                : this.go(Stage.STAGGER, now, Gesture.STAGGER.ticks);
        }
        if (now < this.until) {
            return this.stage;
        }
        return switch (this.stage) {
            case STAGGER, BRACE -> this.unbowed ? this.go(Stage.OVER, now, 0) : this.go(Stage.MARVEL, now, Math.max(STARES, this.settles - now));
            case DAZED -> this.after(now);
            case MARVEL -> this.felled ? this.go(Stage.OVER, now, 0) : this.after(now);
            default -> this.go(Stage.OVER, now, 0);
        };
    }

    private Stage after(long now) {
        Stage next = after(this.who, this.temper, this.seed, this.will, this.power, this.felled);
        return switch (next) {
            case KNEEL -> this.go(next, now, kneels(this.will, this.seed));
            case BACK -> this.go(next, now, BACKS);
            case LAUGH -> this.go(next, now, Gesture.LAUGH.ticks);
            case COPY -> this.go(next, now, Gesture.MIMIC.ticks);
            // on their feet: whoever has only just got up from it stands and stares; the others have
            case MARVEL -> this.felled ? this.go(next, now, STARES_AFTER) : this.go(Stage.OVER, now, 0);
            default -> this.go(next, now, 0);
        };
    }

    /** From 0 up to 1, always the same for the same person. */
    private static double roll(int seed, int salt) {
        long h = (seed * 0x9E3779B97F4A7C15L) ^ (salt * 0xC2B2AE3D27D4EB4FL);
        h = (h ^ h >>> 29) * 0xBF58476D1CE4E5B9L;
        return ((h ^ h >>> 32) & 0xFFFFFF) / (double) 0x1000000;
    }

    /** Whether one past its reach leans into it, where another is thrown off balance. */
    public static boolean stands(SeaTalk.Temper temper, int seed) {
        double heart = switch (temper) {
            case STERN -> 0.9;
            case GRUFF, DUTIFUL, ROWDY -> 0.6;
            case LOYAL -> 0.5;
            case KIND, SHREWD, CUNNING, EASY -> 0.25;
            default -> 0.05;
        };
        return roll(seed, 11) < heart;
    }

    /** Of {@code temper}: how likely they kneel, step back, run, stand and stare (hundredths). */
    private static double[] ways(SeaTalk.Temper temper) {
        return switch (temper) {
            case KIND -> new double[] {40, 20, 15, 25};
            case TIMID -> new double[] {35, 10, 45, 10};
            case GRUFF -> new double[] {15, 30, 5, 50};
            case CHATTY -> new double[] {35, 15, 25, 25};
            case SHREWD -> new double[] {45, 30, 15, 10};
            case ROWDY -> new double[] {15, 20, 10, 55};
            case CUNNING -> new double[] {35, 25, 35, 5};
            case LOYAL -> new double[] {20, 30, 5, 45};
            // a Marine does not run from it, whatever their knees say
            case DUTIFUL -> new double[] {15, 35, 0, 50};
            case STERN -> new double[] {5, 30, 0, 65};
            case EASY -> new double[] {45, 25, 0, 30};
            // the children of others: they do not know what one kneels for
            case CHEERFUL -> new double[] {0, 10, 25, 65};
            case SHY -> new double[] {0, 10, 70, 20};
            case CHEEKY -> new double[] {0, 5, 10, 85};
        };
    }

    /** By how much a will tips each of {@link #ways}; the last: how likely it has them laughing, on top. */
    private static double[] tips(ConquerorWill will) {
        return switch (will) {
            case STRENGTH -> new double[] {1.1, 1.5, 1.0, 0.8, 0};
            case KING -> new double[] {2.6, 0.7, 0.6, 0.6, 0};
            case CONTROL -> new double[] {1.0, 2.2, 0.8, 0.9, 0};
            case FREEDOM -> new double[] {0.4, 0.5, 0.4, 1.0, 75};
            case FURY -> new double[] {0.7, 1.3, 2.8, 0.6, 0};
            case AMBITION -> new double[] {1.5, 1.6, 1.0, 0.8, 0};
            default -> new double[] {1.0, 0.9, 0.35, 1.5, 0}; // a protector's: it stands before somebody, not against them
        };
    }

    /** What one of {@code who} does once it has passed: KNEEL, BACK, RUN, MARVEL (they stay on their feet and stare), LAUGH or COPY. */
    public static Stage after(Who who, SeaTalk.Temper temper, int seed, ConquerorWill will, double power, boolean felled) {
        double[] ways = ways(temper).clone();
        double[] tips = tips(will);
        for (int i = 0; i < ways.length; i++) {
            ways[i] *= tips[i];
        }
        double weight = Math.max(0.0, Math.min(1.0, power));
        ways[0] *= (0.45 + 0.75 * weight) * (felled ? 1.3 : 1.0);
        ways[2] *= felled ? 1.2 : 1.0;
        double laughs = tips[4];
        double all = ways[0] + ways[1] + ways[2] + ways[3] + laughs;
        double at = roll(seed, 100 + will.ordinal()) * all;
        Stage[] is = {Stage.KNEEL, Stage.BACK, Stage.RUN, Stage.MARVEL};
        for (int i = 0; i < is.length; i++) {
            at -= ways[i];
            if (at < 0.0) {
                // a cheeky child tries it at once
                return is[i] == Stage.MARVEL && temper == SeaTalk.Temper.CHEEKY ? Stage.COPY : is[i];
            }
        }
        return laughs > 0.0 ? Stage.LAUGH : Stage.MARVEL;
    }

    /** How long one stays on their knees (ticks): longest before a king. */
    public static int kneels(ConquerorWill will, int seed) {
        double times = will == ConquerorWill.KING ? 1.6 : will == ConquerorWill.AMBITION ? 1.25 : 1.0;
        return (int) Math.round((KNEELS + Math.floorMod(seed >> 2, 60)) * times);
    }

    /** What one of the player's own does about it. */
    public static Gesture proud(Who who, SeaTalk.Temper temper, int seed) {
        return switch (who) {
            case CHILD -> temper == SeaTalk.Temper.SHY ? Gesture.GASP : Gesture.MIMIC; // (from behind both hands; the others try it themselves)
            case CREW -> switch (temper) {
                case STERN, DUTIFUL -> Gesture.SALUTE;
                case CUNNING, SHREWD -> Gesture.CROSS;
                case EASY -> Gesture.LAUGH;
                default -> Gesture.CHEER;
            };
            default -> switch (temper) {
                case ROWDY, CHATTY -> Gesture.CHEER;
                default -> Math.floorMod(seed, 5) == 0 ? Gesture.CHEER : Gesture.SWOON;
            };
        };
    }
}
