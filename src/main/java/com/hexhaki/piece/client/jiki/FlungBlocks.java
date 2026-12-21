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
package com.hexhaki.piece.client.jiki;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * The blocks Damned Punk throws: where its beam bores into a wall and where its final blast lands, the server tears the ground out
 * (server/Craters, grown back later) and every client throws the blocks it is tearing. They are found in the client's own world as the
 * blast arrives (solid, out of any fluid, no block entity), at most a few dozen a blast, and each is drawn with the world's own block model
 * (the way a falling block is drawn), thrown out of the surface it was torn from, tumbling under its own spin, slowed by the air and
 * pulled down, and breaking up as it comes back down past where it started. The real blocks vanish under them as the crater opens.
 */
final class FlungBlocks {
    /** One thrown block: what it is, where it started (its middle), its first velocity (blocks a tick), its spin, light and size. */
    record Piece(BlockState state, double x, double y, double z, double vx, double vy, double vz, float ax, float ay, float az,
                 float spin, int light, float size) {
    }

    /** One throw: its blocks and the tick it began. */
    record Throw(List<Piece> pieces, long born) {
    }

    /** How long a thrown block lasts at most (ticks), and the most drawn a frame over every throw. */
    static final int LIFE = 64, MOST_DRAWN = 150;
    /** The pull down (blocks a tick, each tick) and what the air leaves of the speed each tick. */
    static final double GRAVITY = .05, DRAG = .975;
    /** How far below where it started a block has broken up entirely. */
    static final double BREAK_DEPTH = 1.4;
    private static final List<Throw> THROWS = new ArrayList<>();
    /** The one rotation every block is turned by (set afresh for each; no allocation a frame). */
    private static final org.joml.Quaternionf TURN = new org.joml.Quaternionf();

    private FlungBlocks() {
    }

    static boolean empty() {
        return THROWS.isEmpty();
    }

    static void clear() {
        THROWS.clear();
    }

    /**
     * Throws up to {@code most} of the solid blocks within {@code radius} of {@code at}: each out from the middle, turned toward
     * {@code lean} (out of the struck surface) and lifted, at about {@code speed} blocks a tick; {@code lit} is a point in the open whose
     * light they are drawn in.
     */
    static void toss(ClientLevel level, Vec3 at, Vec3 lit, double radius, double speed, Vec3 lean, int most, int seed, long now) {
        int r = (int) Math.ceil(radius);
        int cx = (int) Math.floor(at.f_82479_);
        int cy = (int) Math.floor(at.f_82480_);
        int cz = (int) Math.floor(at.f_82481_);
        List<BlockPos> found = new ArrayList<>();
        for (int x = -r; x <= r; x++) {
            for (int y = -r; y <= r; y++) {
                for (int z = -r; z <= r; z++) {
                    if (x * x + y * y + z * z > radius * radius) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(cx + x, cy + y, cz + z);
                    if (!level.m_6425_(pos).m_76178_()) {
                        continue;
                    }
                    BlockState state = level.m_8055_(pos);
                    if (state.m_60795_() || state.m_60812_(level, pos).m_83281_() || level.m_7702_(pos) != null) {
                        continue;
                    }
                    found.add(pos);
                }
            }
        }
        if (found.isEmpty()) {
            return;
        }
        Random random = new Random(seed * 1_000_003L + now);
        Collections.shuffle(found, random);
        int light = LevelRenderer.m_109541_(level, new BlockPos((int) Math.floor(lit.f_82479_), (int) Math.floor(lit.f_82480_),
            (int) Math.floor(lit.f_82481_)));
        List<Piece> pieces = new ArrayList<>();
        for (int i = 0; i < Math.min(most, found.size()); i++) {
            BlockPos pos = found.get(i);
            double px = pos.m_123341_() + .5, py = pos.m_123342_() + .5, pz = pos.m_123343_() + .5;
            double ox = px - at.f_82479_, oy = py - at.f_82480_, oz = pz - at.f_82481_;
            double ol = Math.sqrt(ox * ox + oy * oy + oz * oz);
            if (ol < 1e-3) {
                ox = 0;
                oy = 1;
                oz = 0;
                ol = 1;
            }
            // out of the middle, turned out of the struck surface and up
            double dx = ox / ol + lean.f_82479_ * 1.1, dy = oy / ol + lean.f_82480_ * 1.1 + .7 + .6 * random.nextDouble(),
                dz = oz / ol + lean.f_82481_ * 1.1;
            double dl = Math.max(1e-3, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double v = speed * (.55 + .75 * random.nextDouble()) / dl;
            double ax = random.nextGaussian(), ay = random.nextGaussian(), az = random.nextGaussian();
            double al = Math.max(1e-3, Math.sqrt(ax * ax + ay * ay + az * az));
            float spin = (float) ((.12 + .3 * random.nextDouble()) * (random.nextBoolean() ? 1 : -1));
            pieces.add(new Piece(level.m_8055_(pos), px, py, pz, dx * v, dy * v, dz * v, (float) (ax / al), (float) (ay / al),
                (float) (az / al), spin, light, (float) (.62 + .34 * random.nextDouble())));
        }
        THROWS.add(new Throw(pieces, now));
        if (THROWS.size() > 16) {
            THROWS.remove(0);
        }
    }

    static void tick(long now) {
        THROWS.removeIf(t -> now - t.born > LIFE);
    }

    /** Draws every thrown block at the tick {@code now} plus {@code partial} (camera-relative, through {@code pose}). */
    static void draw(PoseStack pose, MultiBufferSource buffers, BlockRenderDispatcher blocks, Vec3 cam, long now, float partial) {
        int budget = MOST_DRAWN;
        for (Throw t : THROWS) {
            double age = Math.max(0, now - t.born + partial);
            // the way the air slows it: the distance a speed of one would carry it by now
            double carried = (1 - Math.pow(DRAG, age)) / (1 - DRAG);
            double fall = .5 * GRAVITY * age * age;
            double fading = Math.min(1, (LIFE - age) / 8.0);
            for (Piece p : t.pieces) {
                double x = p.x + p.vx * carried, y = p.y + p.vy * carried - fall, z = p.z + p.vz * carried;
                double rising = p.vy * Math.pow(DRAG, age) - GRAVITY * age;
                double size = p.size * fading;
                if (rising < 0 && y < p.y) {
                    // coming back down past where it started: it breaks up
                    size *= Math.max(0, 1 - (p.y - y) / BREAK_DEPTH);
                }
                if (size < .02) {
                    continue;
                }
                double ex = x - cam.f_82479_, ey = y - cam.f_82480_, ez = z - cam.f_82481_;
                if (ex * ex + ey * ey + ez * ez > 112 * 112) {
                    continue;
                }
                if (budget-- <= 0) {
                    return;
                }
                pose.m_85836_();
                pose.m_85837_(ex, ey, ez);
                pose.m_252781_(TURN.rotationAxis((float) (p.spin * age), p.ax, p.ay, p.az));
                pose.m_85841_((float) size, (float) size, (float) size);
                pose.m_85837_(-.5, -.5, -.5);
                blocks.m_110912_(p.state, pose, buffers, p.light, OverlayTexture.f_118083_);
                pose.m_85849_();
            }
        }
    }
}
