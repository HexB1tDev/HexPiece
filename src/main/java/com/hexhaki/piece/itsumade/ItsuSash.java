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
package com.hexhaki.piece.itsumade;

import com.hexhaki.devilfruit.data.GearCloudShape;
import com.hexhaki.piece.dragon.FireMesh;
import java.util.List;

/**
 * 5.8.5 (the owner: "While in fruit mode the player a black flame ribbon appears around the player exactly like gear 5 (nika fruit) but
 * made of flames and black. it slowly manifests when fruit mode is triggered and vanishes when switching to another mode."): the
 * Itsumade eater's ribbon, on Gear 5's own path: the great strand of the original's cloud ribbon (devilfruit/data/GearCloudShape, as
 * its GearCloudLayer draws it round a Gear 5 body: hanging down the chest on both sides like a boa, up over the shoulders and round in
 * a loop behind the head; its second, smaller loop behind the head is not drawn: the owner, "it has 1 extra ribbon for some reason, and
 * it's too tall") with its loop pressed down to stand lower over the head ({@link #PRESS}), drawn as the Itsumade's black flames
 * ({@link ItsuFlames#arch}: black smoke rolling along a band, a dark purple-red glow at its rims, tongues of black flame licking off it),
 * at a person's size, catching along the path from the top of its loop down to its ends and thickening as it comes. It comes in over {@link #GROW} ticks when the fruit mode is chosen and goes over {@link #FADE} when another is (or
 * the Itsumade's form is taken: the creature has its own arch); it lags behind the body's turns and streams back as the body moves,
 * as Gear 5's does.
 *
 * <p>Pure (eye-relative points in, quads out): client/itsumade/ItsuSashFx draws it round every Itsumade eater in fruit mode, and
 * tools/preview/FxPreview ({@code |isash}) the same.
 */
public final class ItsuSash {
    private ItsuSash() {
    }

    /** Ticks it takes to come in whole ("it slowly manifests") and to go. */
    public static final float GROW = 40.0F;
    public static final float FADE = 14.0F;
    /** {@link ItsuFlames#arch}'s scale at a person's size (its band 0.26 of it across, as Gear 5's cloud at its thickest). */
    public static final double SCALE = 0.36;
    /** Every how many of Gear 5's samples a point of the band is taken (its curve is drawn smooth through them). */
    static final int STEP = 4;
    /** At most this many points a strand. */
    static final int MOST = 64;
    /** The model's origin over the feet (blocks: LivingEntityRenderer's translate) and the player model's own scale (PlayerRenderer). */
    static final double ORIGIN = 1.501;
    static final double MODEL = 0.9375;
    /** How far it trails a turn (of the way the body turned since the trail caught up), as GearCloudLayer turns it. */
    public static final float TRAIL = 0.6F;
    /** Its drift (blocks of the shape) per block a tick the body moves, at most {@link #DRIFT_MOST}; how fast it eases there. */
    public static final double DRIFT = 2.6;
    public static final double DRIFT_MOST = 0.3;
    public static final double DRIFT_EASE = 0.18;

    /**
     * The loop pressed down (the owner: "it's too tall"): Gear 5's samples above {@link #KNEE} (the model's frame, y down: a little
     * over the shoulders) are brought toward it to this share of their height over it, and drawn in by up to {@link #NARROW} at the top
     * so the lower loop stays round instead of a flat bar: its top about 0.25 over the head instead of 0.75.
     */
    static final double KNEE = -0.25;
    static final double PRESS = 0.45;
    static final double NARROW = 0.18;

    private static final double[] POINTS = new double[MOST * 3];

    /** Its presence a tick on: toward 1 while {@code on}, toward 0 otherwise. */
    public static float step(float presence, boolean on) {
        return on ? Math.min(1.0F, presence + 1.0F / GROW) : Math.max(0.0F, presence - 1.0F / FADE);
    }

    /**
     * Its drift a tick on, in the shape's own frame (x the body's left, y down, z its back), from the body's move this tick
     * ({@code vx, vy, vz}: world, blocks) and the way it faces ({@code yaw}, degrees): against the move, eased.
     */
    public static void drift(double[] drift, double vx, double vy, double vz, float yaw) {
        double a = Math.toRadians(yaw);
        double fx = -Math.sin(a);
        double fz = Math.cos(a);
        // its left (+x of the shape) is the facing turned a quarter to the left: (fz, -fx) in x, z
        double left = vx * fz - vz * fx;
        double ahead = vx * fx + vz * fz;
        double[] target = {clamp(-left * DRIFT), clamp(vy * DRIFT), clamp(ahead * DRIFT)};
        for (int i = 0; i < 3; i++) {
            drift[i] += (target[i] - drift[i]) * DRIFT_EASE;
        }
    }

    private static double clamp(double v) {
        return Math.max(-DRIFT_MOST, Math.min(DRIFT_MOST, v));
    }

    /**
     * The ribbon round a body whose feet are at ({@code x, y, z}) (eye-relative), its body facing {@code yaw} degrees (the trail's turn
     * folded in: {@link #TRAIL}), {@code presence} of it there (0 to 1), {@code flow} its clock (ticks), {@code drift} the shape's
     * drift, {@code size} the body's size (1 a player); {@code pitch} the turn the game gives a swimming or gliding body's model
     * (PlayerRenderer.setupRotations: degrees about its left-right axis, at its feet), {@code swim} its model let down and back as a
     * swimming body's is, {@code crouch} lowered as a crouching body's model is.
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, float yaw, float presence, float flow, double[] drift,
                            double size, float pitch, boolean swim, boolean crouch, int seed) {
        if (presence <= 0.01F) {
            return;
        }
        // the whole of Gear 5's path always (its own unrolling left clumps of black hanging in the air over the head): the flames catch
        // along it from the top of its loop down to its ends, and thicken, as it comes
        float p = Math.min(1.0F, presence);
        List<GearCloudShape.Strand> strands = GearCloudShape.build(1.0F, flow, (float) drift[0], (float) drift[1], (float) drift[2]);
        double a = Math.toRadians(180.0 - yaw);
        double cos = Math.cos(a);
        double sin = Math.sin(a);
        double l = Math.toRadians(pitch);
        double lc = Math.cos(l);
        double ls = Math.sin(l);
        double shift = swim ? 1.0 : 0.0;
        double down = crouch ? 0.125 : 0.0;
        // only the great strand (the boa and its loop)
        List<GearCloudShape.Sample> samples = strands.get(0).samples();
        int n = 0;
        for (int i = 0; i < samples.size() && n < MOST; i += STEP) {
            n = put(samples.get(i), n, x, y - down, z, cos, sin, lc, ls, shift, size);
        }
        if (n < MOST && (samples.size() - 1) % STEP != 0) {
            n = put(samples.get(samples.size() - 1), n, x, y - down, z, cos, sin, lc, ls, shift, size);
        }
        ItsuFlames.arch(sink, POINTS, n, SCALE * size * (0.45 + 0.55 * p), p, flow, seed * 7, 0.0);
    }

    /**
     * One of Gear 5's samples, its loop pressed down ({@link #PRESS}), placed as the player's renderer places a point of its model: the model's frame (x its left, y down, z its
     * back) about its origin {@link #ORIGIN} over the feet at the model's own scale; let down a block and back 0.3 if swimming
     * ({@code shift}); turned by the swimming or gliding pitch about the feet; turned to face the way the body faces (YP 180 - yaw).
     */
    private static int put(GearCloudShape.Sample s, int n, double x, double y, double z, double cos, double sin, double lc, double ls,
                           double shift, double size) {
        double sx = s.x();
        double sy = s.y();
        if (sy < KNEE) {
            double over = KNEE - sy;
            sy = KNEE - over * PRESS;
            sx *= 1.0 - NARROW * Math.min(1.0, over);
        }
        double bx = -sx * MODEL * size;
        double by = (ORIGIN - sy) * MODEL * size - shift * size;
        double bz = s.z() * MODEL * size + 0.3 * shift * size;
        double py = by * lc - bz * ls;
        double pz = by * ls + bz * lc;
        POINTS[n * 3] = x + bx * cos + pz * sin;
        POINTS[n * 3 + 1] = y + py;
        POINTS[n * 3 + 2] = z - bx * sin + pz * cos;
        return n + 1;
    }
}
