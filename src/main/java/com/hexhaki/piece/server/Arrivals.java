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
package com.hexhaki.piece.server;

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.wanted.WantedRules;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 6.0.7: where newcomers come into the world. No one appears in front of a player: a squad called in, a raid or a patrol is placed
 * {@link #NEAR} to {@link #FAR} blocks out, on a spot no player can see (out of their view, or behind a hill, a wall or a forest), and
 * walks in from there (npc/SeaFighter.hunt, march). Every player is weighed, not only the one they come for, and a spot in a chunk that
 * is not loaded is never taken. The spot stays within the distance at which the game keeps a passing mob (128 blocks), so those who
 * come are still there when they arrive.
 */
public final class Arrivals {
    /** How near and how far from the player they come for (blocks). */
    public static final double NEAR = 64.0;
    public static final double FAR = 104.0;
    /** Beyond this, a player sees nothing of a spot (blocks): its people are only dots, if the game draws them at all. */
    public static final double WATCHED = 160.0;
    /** How far off the way a player looks a spot is out of their view (degrees, wider than any field of view the game allows). */
    public static final double VIEW = 80.0;
    /** How many spots are tried before none is taken. */
    static final int TRIES = 12;

    private Arrivals() {
    }

    /**
     * A spot {@code near} to {@code far} blocks from {@code anchor} that no player sees, as {x, z}: behind the anchor first, anywhere
     * round them then; null if none was found (then no one comes).
     */
    public static double[] hidden(ServerLevel level, ServerPlayer anchor, double near, double far, RandomSource random) {
        return hidden(level, anchor.m_20185_(), anchor.m_20189_(), anchor.m_146908_(), near, far, random);
    }

    /** As {@link #hidden(ServerLevel, ServerPlayer, double, double, RandomSource)}, round (x, z), "behind" being away from yaw. */
    public static double[] hidden(ServerLevel level, double x, double z, double yaw, double near, double far, RandomSource random) {
        for (int i = 0; i < TRIES; i++) {
            double bearing = i < TRIES / 2 ? WantedRules.bearing(yaw, random.m_188500_()) : random.m_188500_() * 360.0;
            double b = Math.toRadians(bearing);
            double d = near + random.m_188500_() * (far - near);
            double px = x - Math.sin(b) * d;
            double pz = z + Math.cos(b) * d;
            if (unseen(level, px, pz, near)) {
                return new double[] {px, pz};
            }
        }
        return null;
    }

    /** True if no player is within {@code near} blocks of (x, z) or sees it, and its chunk is loaded. */
    public static boolean unseen(ServerLevel level, double x, double z, double near) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        if (!Loaded.at(level, BlockPos.m_274561_(x, 64.0, z))) {
            return false;
        }
        double y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        for (ServerPlayer player : level.m_6907_()) {
            if (player.m_5833_()) {
                continue;
            }
            double dx = x - player.m_20185_();
            double dz = z - player.m_20189_();
            double flat = dx * dx + dz * dz;
            if (flat < near * near) {
                return false;
            }
            if (flat > WATCHED * WATCHED) {
                continue;
            }
            if (sees(level, player, x, y + 1.7, z) || sees(level, player, x, y + 0.2, z)) {
                return false;
            }
        }
        return true;
    }

    /** True if {@code player} sees (x, y, z): within their view and nothing solid between. */
    static boolean sees(ServerLevel level, ServerPlayer player, double x, double y, double z) {
        Vec3 eye = player.m_146892_();
        double dx = x - eye.f_82479_;
        double dy = y - eye.f_82480_;
        double dz = z - eye.f_82481_;
        if (!inView(player.m_20154_(), dx, dy, dz)) {
            return false;
        }
        Vec3 to = new Vec3(x, y, z);
        return player.m_9236_().m_45547_(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).m_6662_()
            == HitResult.Type.MISS;
    }

    /** True if (dx, dy, dz) lies within VIEW degrees of the way {@code look} points. */
    static boolean inView(Vec3 look, double dx, double dy, double dz) {
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-6) {
            return true;
        }
        double dot = (look.f_82479_ * dx + look.f_82480_ * dy + look.f_82481_ * dz) / l;
        return dot >= Math.cos(Math.toRadians(VIEW));
    }
}
