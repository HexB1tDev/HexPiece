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
package com.hexhaki.piece.haki;

/**
 * The Conqueror's gust, G tapped, in numbers (pure, tested): its timing, its cone, its reach and push by mastery, its stun, its cooldown; the
 * server (server/ConquerorGust) and the drawing (haki/GustArt) both read them.
 */
public final class GustRules {
    /** Ticks from G let go to the wind (the will let out: tools/will_anims.py TAP_AT). */
    public static final int AT = 8;
    /** The cone: this many degrees either side of the look. */
    public static final double HALF = 30.0;
    /** Its reach (blocks): {@link #RANGE_LEAST} at no mastery to {@link #RANGE_MOST} at mastery 1000. */
    public static final double RANGE_LEAST = 10.0;
    public static final double RANGE_MOST = 22.0;
    /** The push (blocks a tick, level) at no mastery and at 1000, and the lift with it. */
    public static final double PUSH_LEAST = 1.2;
    public static final double PUSH_MOST = 2.0;
    public static final double LIFT = 0.38;
    /** The stun (ticks): 2 seconds, from {@link #STUN_AFTER} ticks after the push (once the push has carried the body). */
    public static final int STUN = 40;
    public static final int STUN_AFTER = 8;
    /** The cooldown (ticks): 8 seconds (the stare's was 30). */
    public static final long COOLDOWN = 160L;
    /** How long the gust is drawn (ticks): the wind has reached its end in {@link #BLOWN}, the will's sparks hang on after it. */
    public static final int LIFE = 34;
    public static final int BLOWN = 17;
    /** How long whoever it takes has the air bursting past them (ticks), and for how many of them (the nearest) it is drawn. */
    public static final int STRUCK = 10;
    public static final int STRUCK_MOST = 8;
    /** Where the wind starts: under the eyes and ahead of the face (blocks). */
    public static final double DROP = 0.25;
    public static final double AHEAD = 0.8;
    /** How far down a held release looks for the ground its dust and stones come off (blocks). */
    public static final double GROUND_DEPTH = 6.0;
    /** Its sound (sounds/piece/gust, three of them), its clips' names, its volume and its pitch. */
    public static final String SOUND = "piece.conqueror.gust";
    public static final String[] SOUNDS = {"gust1", "gust2", "gust3"};
    public static final float LOUD = 1.6F;
    public static final float PITCH = 1.0F;

    private GustRules() {
    }

    /** Mastery (0 to 1000) as a share (0 to 1). */
    public static double share(int mastery) {
        return Math.max(0.0, Math.min(1.0, mastery / 1000.0));
    }

    /** The gust's reach (blocks) at {@code mastery}. */
    public static double range(int mastery) {
        return RANGE_LEAST + (RANGE_MOST - RANGE_LEAST) * share(mastery);
    }

    /** The push's speed (blocks a tick) at {@code mastery}. */
    public static double push(int mastery) {
        return PUSH_LEAST + (PUSH_MOST - PUSH_LEAST) * share(mastery);
    }

    /** Ticks after the wind is let out until its front has come {@code far} blocks of its {@code range}. */
    public static double arrives(double far, double range) {
        double share = Math.max(0.0, Math.min(0.98, far / Math.max(1.0, range)));
        return BLOWN * (1.0 - Math.pow(1.0 - share, 1.0 / GustArt.SLOWS));
    }

    /**
     * Whether a point ({@code dx}, {@code dy}, {@code dz} from the wind's start) of a body {@code width} wide (half its width) is in
     * the cone along the look ({@code lx}, {@code ly}, {@code lz}, unit) reaching {@code range}: no further than the reach (the body's
     * width allowed), ahead, and within {@link #HALF} degrees of the look (its width's own angle allowed, so a near body is caught at
     * the cone's edge).
     */
    public static boolean inside(double dx, double dy, double dz, double lx, double ly, double lz, double range, double width) {
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dist > range + width) {
            return false;
        }
        if (dist < 1.0E-6) {
            return true;
        }
        double along = (dx * lx + dy * ly + dz * lz) / dist;
        if (along <= 0.0) {
            return false;
        }
        double angle = Math.toDegrees(Math.acos(Math.min(1.0, along)));
        return angle <= HALF + Math.toDegrees(Math.atan2(width, dist));
    }
}
