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
package com.hexhaki.piece.style;

/**
 * 6.0.6: how a fighting style's blow is felt (pure, tested in {@code StyleTests}), by its weight:
 * <ul>
 *   <li>the blow is stepped into: a moment before it lands, a foe in its reach but beyond the limb is closed on ({@link #closing}),
 *       so the fist or foot meets the body instead of the air in front of it;</li>
 *   <li>the striker's clip is held on contact ({@link #pause}) and then plays a little faster until it has made the time up
 *       ({@link Pace}), so the blow reads as meeting something solid while the clip stays on the server's beats;</li>
 *   <li>the struck body snaps back from the blow, trembles while the blow holds it ({@code Impact}'s hit-stop) and springs back
 *       upright ({@link #flinch});</li>
 *   <li>a finisher knocks it off its feet ({@link #knocksDown}: the rag doll of {@link Tumble}).</li>
 * </ul>
 */
public final class BlowFeel {
    /** How far a clip may fall behind the move's own beats (ticks), and how fast it makes that up (0.5: half again as fast). */
    public static final double LAG_MOST = 5.0;
    public static final double CATCH_UP = 0.5;
    /** How far ahead of the user's middle each limb meets a body (blocks: the clips' foot and fist reach at their hit ticks). */
    public static final double REACH_LEG = 0.8;
    public static final double REACH_ARM = 0.72;
    /** A gap shorter than this is left alone; a longer one is closed by at most {@link #CLOSE_MOST}. */
    public static final double CLOSE_LEAST = 0.2;
    public static final double CLOSE_MOST = 2.4;
    /** Ticks before a blow lands that it is stepped into. */
    public static final int CLOSE_LEAD = 3;

    private BlowFeel() {
    }

    /** The striker's clip held on contact (ticks): a jab barely catches, a finisher sinks in. */
    public static int pause(Hit.Weight weight) {
        return switch (weight) {
            case LIGHT, MEDIUM -> 2;
            case HEAVY -> 3;
            case FINISHER -> 4;
        };
    }

    /** How long the original's impact holds the struck body in place (ticks: {@code Impact.Spec}'s hit-stop for the weight). */
    public static int hold(Hit.Weight weight) {
        return switch (weight) {
            case LIGHT -> 2;
            case MEDIUM -> 3;
            case HEAVY -> 5;
            case FINISHER -> 8;
        };
    }

    /** True if a blow of this weight knocks the body off its feet. */
    public static boolean knocksDown(Hit.Weight weight) {
        return weight == Hit.Weight.FINISHER;
    }

    // ------------------------------------------------------------------------------------------------------------- stepping in

    /** How far ahead of the user's middle a limb meets a body {@code halfWidth} wide (blocks, middle to middle). */
    public static double contact(FightSounds.Limb limb, double halfWidth) {
        return (limb == FightSounds.Limb.LEG ? REACH_LEG : REACH_ARM) + halfWidth;
    }

    /**
     * The speed to give a user {@code distance} blocks from a foe (level, middle to middle) whose limb meets it at {@code contact}, to
     * close the gap over {@code ticks} ticks under the ground's or the air's drag (0 if the gap is too small to close; never more than
     * {@link #CLOSE_MOST} of it).
     */
    public static double closing(double distance, double contact, int ticks, boolean ground) {
        double gap = Math.min(CLOSE_MOST, distance - contact);
        if (gap < CLOSE_LEAST || ticks <= 0) {
            return 0.0;
        }
        double drag = ground ? 0.546 : 0.91;
        double travelled = 0.0;
        double step = 1.0;
        for (int i = 0; i < ticks; i++) {
            travelled += step;
            step *= drag;
        }
        return gap / travelled;
    }

    // ------------------------------------------------------------------------------------------------------------- the striker's hold

    /**
     * A clip's pace against real time: held on contact, then played at {@code 1 + CATCH_UP} until it is back on time. Times are ticks
     * of real time (any origin); {@link #lag} is how far behind the clip is at a time; {@link #shown} the clip time to draw.
     */
    public static final class Pace {
        private double since;
        private double lagThen;
        private double heldUntil;

        /** Held from {@code now} for {@code ticks} more (a hold already running is extended, never past {@link #LAG_MOST} behind). */
        public void hold(double now, int ticks) {
            double lag = lag(now);
            this.lagThen = lag;
            this.since = now;
            double room = Math.max(0.0, LAG_MOST - lag);
            this.heldUntil = Math.max(Math.min(this.heldUntil, now + room), now + Math.min(ticks, room));
        }

        /** How far behind real time the clip is at {@code now}. */
        public double lag(double now) {
            if (now <= this.since) {
                return this.lagThen;
            }
            double held = Math.max(0.0, Math.min(now, this.heldUntil) - this.since);
            double atRelease = this.lagThen + held;
            double after = now - Math.max(this.since, this.heldUntil);
            return after <= 0.0 ? atRelease : Math.max(0.0, atRelease - CATCH_UP * after);
        }

        /** The clip's own time at real time {@code now}, the clip begun at real time {@code start}. */
        public double shown(double start, double now) {
            return now - start - lag(now);
        }

        /** True once the clip is back on time and nothing holds it. */
        public boolean settled(double now) {
            return now >= this.heldUntil && lag(now) <= 0.0;
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the struck body

    /** How a struck body is thrown back from the blow: its lean away (degrees), pushed back (blocks), and its tremble (blocks, side). */
    public record Flinch(double lean, double back, double shake) {
        public static final Flinch NONE = new Flinch(0.0, 0.0, 0.0);
    }

    /** The lean a blow of this weight throws a body back by (degrees). */
    public static double lean(Hit.Weight weight) {
        return switch (weight) {
            case LIGHT -> 11.0;
            case MEDIUM -> 17.0;
            case HEAVY -> 25.0;
            case FINISHER -> 30.0;
        };
    }

    /** How long a flinch lasts in all (ticks after the blow). */
    public static double flinchLife(Hit.Weight weight) {
        return hold(weight) + 10.0;
    }

    /**
     * The struck body {@code t} ticks after the blow: snapped back within a tick, held there trembling while the hit-stop holds it, then
     * sprung back upright with one small rebound past it.
     */
    public static Flinch flinch(double t, Hit.Weight weight) {
        if (t < 0.0 || t >= flinchLife(weight)) {
            return Flinch.NONE;
        }
        double most = lean(weight);
        double hold = hold(weight);
        double push = 0.05 + 0.03 * weight.ordinal();
        if (t < 1.0) {
            double u = 1.0 - (1.0 - t) * (1.0 - t) * (1.0 - t);
            return new Flinch(most * u, push * u, 0.0);
        }
        if (t < hold) {
            // trembling in the blow's grip: a quick side to side, fading as the hold ends
            double fade = 1.0 - (t - 1.0) / Math.max(1.0, hold - 1.0) * 0.6;
            double shake = (0.03 + 0.012 * weight.ordinal()) * fade * Math.sin(t * Math.PI * 2.0 * 2.5);
            return new Flinch(most * (1.0 - 0.1 * (t - 1.0) / Math.max(1.0, hold - 1.0)), push, shake);
        }
        double u = t - hold;
        double spring = Math.exp(-0.42 * u) * Math.cos(0.75 * u);
        return new Flinch(most * 0.9 * spring, push * Math.max(0.0, 1.0 - u / 4.0), 0.0);
    }
}
