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
package com.hexhaki.piece.dragon;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Where a player in the dragon's form looks and aims from: high over its crown and behind it, the same line for the camera
 * (client/dragon/DragonCamera), the crosshair (client/FormAim), the fire as drawn (client/dragon/UoFx) and what the fire strikes
 * (server/UoMoves). The crosshair is the middle of the view at every distance: the view never turns to follow what it falls on.
 * <ul>
 *   <li>Looking level or up it stands {@link #OVER} over the head and {@link #BACK} behind it, clear of the horns and of the coiled body
 *       behind the head; looking up it stays there, never sinking behind the body.</li>
 *   <li>Looking down it swings over the head as the look does and comes nearer to it ({@link #OVER_DOWN}, {@link #BACK_DOWN} from
 *       {@link #DOWN} degrees on), so that a foe close by can still be put under the crosshair.</li>
 *   <li>Short of any block between the eye and it.</li>
 * </ul>
 * DragonTests holds how clear of the dragon's own body the crosshair is in every pose; what still crosses it (a cave, a body banked across
 * the view) is drawn see-through to its own player ({@link #shown}).
 */
public final class DragonSight {
    /** Over the head and behind it, looking level (blocks). */
    public static final double OVER = 12.0;
    public static final double BACK = 16.0;
    /** The same looking down {@link #DOWN} degrees or more. */
    public static final double OVER_DOWN = 8.5;
    public static final double BACK_DOWN = 12.0;
    public static final double DOWN = 40.0;
    /** Kept off a wall it would go into (blocks). */
    static final double MARGIN = 0.4;
    /** A part of one's own body this near the crosshair (degrees) is all but gone, and this far from it whole; the same by how near the eye. */
    static final double HIDDEN = 1.5;
    static final double WHOLE = 4.5;
    static final double HIDDEN_NEAR = 2.0;
    static final double WHOLE_NEAR = 5.0;
    /** What is left of a part right on the crosshair. */
    static final float LEFT = 0.14F;

    /** Where the look starts, and how far along it the head is: nothing nearer than that is aimed at. */
    public record Line(Vec3 from, double head) {
    }

    private DragonSight() {
    }

    /**
     * The sight for a look ({@code lx, ly, lz}, a unit; {@code yaw} in degrees for one straight up or down), from the player's feet:
     * the point over the head (0 to 2) and the way back from it to the camera (3 to 5, its length and all) into {@code out}.
     */
    public static void place(double lx, double ly, double lz, double yaw, double[] out) {
        double flat = Math.sqrt(lx * lx + lz * lz);
        double r = Math.toRadians(yaw);
        double fx = flat < 1.0E-4 ? -Math.sin(r) : lx / flat;
        double fz = flat < 1.0E-4 ? Math.cos(r) : lz / flat;
        double sin = Math.max(0.0, Math.min(1.0, -ly));
        double cos = Math.sqrt(1.0 - sin * sin);
        double k = DragonForm.smooth((float) (Math.toDegrees(Math.asin(sin)) / DOWN));
        double over = OVER + (OVER_DOWN - OVER) * k;
        double back = BACK + (BACK_DOWN - BACK) * k;
        out[0] = fx * sin * over;
        out[1] = DragonForm.HEAD_HEIGHT + cos * over;
        out[2] = fz * sin * over;
        out[3] = -fx * cos * back;
        out[4] = sin * back;
        out[5] = -fz * cos * back;
    }

    /** The line {@code entity} looks and aims along as the dragon, its eye at {@code eye}, its look {@code look}, short of every wall. */
    public static Line line(Entity entity, Vec3 eye, Vec3 look) {
        double[] at = new double[6];
        place(look.f_82479_, look.f_82480_, look.f_82481_, entity.m_146908_(), at);
        Vec3 over = clip(entity, eye, eye.m_82520_(at[0], at[1] - entity.m_20192_(), at[2]));
        Vec3 from = clip(entity, over, over.m_82520_(at[3], at[4], at[5]));
        return new Line(from, Math.max(0.0, over.m_82546_(from).m_82526_(look)));
    }

    /** {@code to}, or short of the first block between {@code from} and it. */
    static Vec3 clip(Entity entity, Vec3 from, Vec3 to) {
        HitResult hit = entity.m_9236_().m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        if (hit.m_6662_() == HitResult.Type.MISS) {
            return to;
        }
        Vec3 way = to.m_82546_(from);
        double length = way.m_82553_();
        return length < 1.0E-6 ? from : from.m_82549_(way.m_82490_(Math.max(0.0, from.m_82554_(hit.m_82450_()) - MARGIN) / length));
    }

    /**
     * How much of a part of one's own dragon is drawn: whole, or see-through where it crosses the middle of the view or stands right before
     * the eye. {@code pos} its points, {@code quads} its faces, {@code m} (3 x 4) into the view's space (the eye at the origin looking
     * along -z).
     */
    public static float shown(float[] pos, int[] quads, float[] m) {
        double least = 1.0;
        float[] c = new float[12];
        for (int i = 0; i + 3 < quads.length; i += 4) {
            double x = 0.0;
            double y = 0.0;
            double z = 0.0;
            for (int k = 0; k < 4; k++) {
                int v = quads[i + k] * 3;
                c[k * 3] = m[0] * pos[v] + m[1] * pos[v + 1] + m[2] * pos[v + 2] + m[3];
                c[k * 3 + 1] = m[4] * pos[v] + m[5] * pos[v + 1] + m[6] * pos[v + 2] + m[7];
                c[k * 3 + 2] = m[8] * pos[v] + m[9] * pos[v + 1] + m[10] * pos[v + 2] + m[11];
                x += c[k * 3] * 0.25;
                y += c[k * 3 + 1] * 0.25;
                z += c[k * 3 + 2] * 0.25;
            }
            double wide = 0.0;
            for (int k = 0; k < 4; k++) {
                double dx = c[k * 3] - x;
                double dy = c[k * 3 + 1] - y;
                double dz = c[k * 3 + 2] - z;
                wide = Math.max(wide, dx * dx + dy * dy + dz * dz);
            }
            wide = Math.sqrt(wide);
            if (z > wide) {
                continue; // behind the eye
            }
            double far = Math.sqrt(x * x + y * y + z * z);
            double near = (far - wide - HIDDEN_NEAR) / (WHOLE_NEAR - HIDDEN_NEAR);
            double off = far <= wide ? 0.0
                : (Math.toDegrees(Math.atan2(Math.sqrt(x * x + y * y), -z) - Math.asin(wide / far)) - HIDDEN) / (WHOLE - HIDDEN);
            least = Math.min(least, Math.min(near, off));
            if (least <= 0.0) {
                return LEFT;
            }
        }
        return LEFT + (1.0F - LEFT) * DragonForm.smooth((float) least);
    }
}
