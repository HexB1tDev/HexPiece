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

import com.hexhaki.piece.npc.SeaTalk;

/**
 * A man of the town between a danger and a woman or a child (pure, one step at a time; server/Shields gives it what he sees and carries out what
 * it says): whether he dares, whom he covers, where he stands, how long he holds. He stays with them as they run, a pace nearer to it than they
 * are; once they are behind a door he keeps the doorstep; with nowhere to run they keep behind his back. He holds until it is over or he is
 * badly hurt.
 */
public final class Shield {
    /** What he is at. */
    public enum Stage {
        /** Between them and it. */
        HOLD,
        /** On the doorstep of the house they hide in. */
        DOOR,
        /** It is over: he says so. */
        OVER,
        /** Too badly hurt to go on. */
        BROKEN;

        public boolean stands() {
            return this == HOLD || this == DOOR;
        }
    }

    /**
     * What he knows at one step.
     *
     * @param now the time (ticks)
     * @param far how far off the danger is (blocks; {@link Fright#GONE} once it is dead or gone)
     * @param seen whether he sees it
     * @param health what is left of his (0 to 1)
     * @param somebody whether there is somebody afraid whom he covers
     * @param housed whether they are in a house
     */
    public record In(long now, double far, boolean seen, double health, boolean somebody, boolean housed) {
    }

    /** How far off he sees somebody to cover, and how far off a danger he stands up to (blocks). */
    public static final double REACH = 14.0;
    public static final double DANGER = 26.0;
    /** The most who stand before the same one. */
    public static final int MOST = 3;
    /** How far before them he stands, how far behind his back they keep. */
    static final double BEFORE = 1.9;
    static final double BACK = 1.15;
    /** How far to a side of the straight line the second and the third of them stand (radians). */
    static final double ASIDE = 0.55;
    /** With so little of his health left he gives way; with less than this he does not begin. */
    public static final double BROKE = 0.35;
    public static final double WHOLE = 0.5;
    /** It is over once it is so far off, or unseen for so long, or there has been nobody to cover for so long; he holds for {@link #LONGEST} at most. */
    static final double LEFT = 36.0;
    static final int UNSEEN = 200;
    static final int NOBODY = 40;
    static final int LONGEST = 2400;

    private final long begun;
    private long saw;
    private long had;
    private Stage stage = Stage.HOLD;

    public Shield(long now) {
        this.begun = now;
        this.saw = now;
        this.had = now;
    }

    public Stage stage() {
        return this.stage;
    }

    /**
     * Whether one of {@code temper} stands up to {@code danger} (mind/Danger's scale); {@code child}: for a child, for whom any man dares more.
     * {@code seed}: his own, so that he is as brave every time.
     */
    public static boolean dares(SeaTalk.Temper temper, int seed, double danger, boolean child) {
        double nerve = switch (temper) {
            case GRUFF, STERN -> 74.0;
            case KIND, LOYAL, DUTIFUL -> 56.0;
            case CHATTY, ROWDY -> 40.0;
            case TIMID, SHY -> 18.0;
            default -> 30.0;
        };
        double own = (Math.floorMod(seed * 0x9E3779B1 >>> 7, 1001) / 500.0 - 1.0) * 12.0;
        return nerve + own + (child ? 28.0 : 0.0) > danger;
    }

    /** How little he is drawn to somebody {@code off} blocks from him and {@code near} from the danger, with {@code others} before them already. */
    public static double calls(boolean child, double off, double near, int others) {
        return off + 0.6 * near + others * 12.0 - (child ? 6.0 : 0.0);
    }

    /** Where he stands before one at (x, z) against a danger at (dx, dz), the {@code place}-th to do so; never past halfway to it. */
    public static double[] spot(double x, double z, double dx, double dz, int place) {
        double far = Math.hypot(dx - x, dz - z);
        double a = Math.atan2(dz - z, dx - x) + (place == 0 ? 0.0 : place % 2 == 1 ? ASIDE : -ASIDE) * ((place + 1) / 2);
        double off = Math.min(BEFORE, far * 0.5);
        return new double[] {x + Math.cos(a) * off, z + Math.sin(a) * off};
    }

    /** Whether one at (mx, mz) covers one at (x, z) well enough already: near before them, about in the way. He does not fuss over a step. */
    public static boolean covers(double mx, double mz, double x, double z, double dx, double dz, int place) {
        double[] spot = spot(x, z, dx, dz, place);
        double off = Math.hypot(mx - x, mz - z);
        if (off < 0.8 || off > 3.2) {
            return Math.hypot(mx - spot[0], mz - spot[1]) < 0.35;
        }
        double turn = Math.IEEEremainder(Math.atan2(mz - z, mx - x) - Math.atan2(spot[1] - z, spot[0] - x), Math.PI * 2.0);
        return Math.abs(turn) < 0.5;
    }

    /** Where the {@code place}-th of those behind a man at (mx, mz) keeps, away from the danger at (dx, dz). */
    public static double[] behind(double mx, double mz, double dx, double dz, int place) {
        double a = Math.atan2(mz - dz, mx - dx) + (place == 0 ? 0.0 : place % 2 == 1 ? 0.8 : -0.8);
        double off = BACK + (place > 2 ? 0.8 : 0.0);
        return new double[] {mx + Math.cos(a) * off, mz + Math.sin(a) * off};
    }

    /** Whether one at (x, z) keeps behind him well enough: they stay where they are. */
    public static boolean kept(double x, double z, double mx, double mz, double dx, double dz) {
        double off = Math.hypot(x - mx, z - mz);
        double turn = Math.IEEEremainder(Math.atan2(z - mz, x - mx) - Math.atan2(mz - dz, mx - dx), Math.PI * 2.0);
        return off > 0.7 && off < 2.6 && Math.abs(turn) < 1.1;
    }

    /** One step. */
    public Stage step(In in) {
        long now = in.now();
        if (!this.stage.stands()) {
            return this.stage;
        }
        if (in.seen()) {
            this.saw = now;
        }
        if (in.somebody()) {
            this.had = now;
        }
        if (in.health() < BROKE) {
            return this.stage = Stage.BROKEN;
        }
        if (in.far() > LEFT || now - this.saw > UNSEEN || now - this.had > NOBODY || now - this.begun > LONGEST) {
            return this.stage = Stage.OVER;
        }
        return this.stage = in.housed() ? Stage.DOOR : Stage.HOLD;
    }
}
