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
package com.hexhaki.piece.pvp;

/**
 * The shared PvP hard-control resistance (pure; server/CrowdControl keeps one {@link Track} per player). Hard control is what takes a
 * player's input away: a stun, a freeze, a forced knock-down or rag doll, a grab or a carry, a pin, a puppet's strings, a near-standstill
 * slow. Every such effect from another player, whatever move or implementation it comes from, takes the next step of one ladder:
 * <pre>
 *   first 100%, second 65%, third 35%, fourth 10%, fifth: none, and a short immunity
 * </pre>
 * The ladder starts over once the player has been free of hard control for {@link Config#recover} ticks (6 seconds), and after an
 * immunity has run out. A single application never lasts longer than {@link Config#longest} in PvP (0: no limit). Knockback, slows,
 * damage and brief hit reactions are not hard control and never touch the ladder. Bosses keep their own immunity (boss/BossGuard); mobs,
 * NPCs and wildlife never come here.
 */
public final class CrowdRules {
    /**
     * The ladder, the recovery and the immunity (ticks), the longest single application (ticks; 0: none), the least step a fixed-length
     * control lands at, and the ticks within which further applications belong to the same step (one move reaching a body twice in a
     * tick or two: a release's ring and its lightning, a hold renewed as it goes).
     */
    public record Config(double[] ladder, int recover, int immunity, int longest, double fixedLeast, int merge) {
        public static final Config DEFAULT = new Config(new double[] {1.0, 0.65, 0.35, 0.10}, 120, 120, 100, 0.5, 5);

        public Config(double[] ladder, int recover, int immunity, int longest, double fixedLeast) {
            this(ladder, recover, immunity, longest, fixedLeast, DEFAULT_MERGE);
        }
    }

    static final int DEFAULT_MERGE = 5;

    /** One player's resistance: hard controls taken in the chain, when the last one ends, until when it is immune. */
    public static final class Track {
        int count;
        long stepStart = Long.MIN_VALUE / 2;
        long lastEnd = Long.MIN_VALUE / 2;
        long immuneUntil = Long.MIN_VALUE / 2;

        public int count() {
            return this.count;
        }
    }

    private CrowdRules() {
    }

    /** Whether {@code t} is immune at {@code now}. */
    public static boolean immune(Track t, long now) {
        return now < t.immuneUntil;
    }

    /** The share of a hard control's length the next one would get at {@code now} (0: none, immune). */
    public static double next(Config c, Track t, long now) {
        if (immune(t, now)) {
            return 0.0;
        }
        if (t.count > 0 && now - t.stepStart <= c.merge() && !recovered(c, t, now)) {
            return c.ladder()[Math.min(t.count, c.ladder().length) - 1];
        }
        int count = recovered(c, t, now) ? 0 : t.count;
        return count < c.ladder().length ? c.ladder()[count] : 0.0;
    }

    static boolean recovered(Config c, Track t, long now) {
        return t.count > 0 && now - t.lastEnd >= c.recover();
    }

    /**
     * A hard control of {@code ticks} lands at {@code now}: how long it lasts (0: none, the player is immune). The ladder steps on; the
     * step after the last starts the immunity instead.
     */
    public static int apply(Config c, Track t, long now, int ticks) {
        if (ticks <= 0) {
            return 0;
        }
        if (immune(t, now)) {
            return 0;
        }
        int capped = c.longest() > 0 ? Math.min(ticks, c.longest()) : ticks;
        if (t.count > 0 && now - t.stepStart <= c.merge() && !recovered(c, t, now)) {
            // the same step: one move reaching the body again within a tick or two climbs nothing
            int lasts = Math.max(1, (int) Math.round(capped * c.ladder()[Math.min(t.count, c.ladder().length) - 1]));
            t.lastEnd = Math.max(t.lastEnd, now + lasts);
            return lasts;
        }
        if (recovered(c, t, now)) {
            t.count = 0;
        }
        t.stepStart = now;
        if (t.count >= c.ladder().length) {
            t.count = 0;
            t.immuneUntil = now + c.immunity();
            t.lastEnd = now;
            return 0;
        }
        int lasts = Math.max(1, (int) Math.round(capped * c.ladder()[t.count]));
        t.count++;
        t.lastEnd = Math.max(t.lastEnd, now + lasts);
        return lasts;
    }

    /**
     * A hard control of a fixed length (a rag doll whose fall is drawn whole, a grab, a pin, a puppet's strings): it takes the ladder's
     * step like any other, and lands whole only while that step is at least {@link Config#fixedLeast} of it; past that it does not land.
     */
    public static boolean allow(Config c, Track t, long now, int ticks) {
        double share = next(c, t, now);
        int lasts = apply(c, t, now, ticks);
        if (lasts <= 0 || share < c.fixedLeast()) {
            return false;
        }
        t.lastEnd = Math.max(t.lastEnd, now + Math.max(1, ticks));
        return true;
    }
}
