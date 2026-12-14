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
package com.hexhaki.piece.client.sandworm;

import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.sandworm.WormArt;
import com.hexhaki.piece.sandworm.WormForm;
import com.hexhaki.piece.server.WormMoves;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The SandWorm's moves on every client (server/WormMoves' messages, 642 to 649): each one kept for its life and drawn after the particles
 * as sandworm/WormArt builds it (the suction vortices from a hand or the maw, the repulsive blast, the ring of fangs, the ambush's
 * whirlpool, the eruption, the shockwaves, the crimson gathering on a raised hand), and its lightning thrown as the house's 3D bolts,
 * black with a crimson edge: from the sky onto its marks, and thin about the arm that holds the vortex. While a SandWorm swims under
 * the ground (its HORROR_TRAVEL clip), the bulge of sand over it is drawn where it is that frame, nothing left behind it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class WormMoveFx {
    /** One effect: its kind, where (x, y, z), its other point (a), its numbers (b, size), when it began, its life, its seed. */
    record Effect(int kind, double x, double y, double z, double ax, double ay, double az, double bx, double by, double size, long start,
                  int life, int seed) {
    }

    /** A suction vortex on its user: when it began, how long it charges and lasts, its reach, the form's (the maw's), when it was stopped. */
    static final class Vortex {
        long start;
        int charge;
        int life;
        double reach;
        boolean form;
        long stop = -1;
    }

    /** The crimson gathering on a raised hand: when it began and how long it lasts. */
    record Glow(long start, int life) {
    }

    static final List<Effect> EFFECTS = new ArrayList<>();
    static final Map<Integer, Vortex> VORTICES = new HashMap<>();
    static final Map<Integer, Glow> GLOWS = new HashMap<>();
    private static final int MOST = 200;
    static long clock;

    private WormMoveFx() {
    }

    static void accept(S2CUoFx m, long now) {
        clock = now;
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        switch (m.kind()) {
            case WormMoves.BOLT -> {
                // its lightning: the release's own 3D bolts, falling onto its mark, black with the crimson (or the deep blood) at its edge
                double[] to = {m.ax() - m.x(), m.ay() - m.y(), m.az() - m.z()};
                HakiBolts.sparks(level, m.id() == 1 ? 0x6A0A16 : WormMoves.BOLT_COLOUR, m.x(), m.y(), m.z(),
                    com.hexhaki.piece.haki.ConquerorStorm.strike(new double[3], to, 1.0, 0.0F, level.m_46467_() * 31L + m.user() + m.id()), 0.0,
                    0.0F);
                HakiBolts.zap(level, m.ax(), m.ay(), m.az(), 0.5F);
            }
            case WormMoves.VORTEX -> {
                if (m.id() == 2) {
                    Vortex v = VORTICES.get(m.user());
                    if (v != null && v.stop < 0) {
                        v.stop = now;
                    }
                } else {
                    Vortex v = new Vortex();
                    v.start = now;
                    v.charge = Math.max(0, Math.round(m.bx()));
                    v.life = Math.max(1, m.ticks());
                    v.reach = m.size();
                    v.form = m.id() == 1;
                    VORTICES.put(m.user(), v);
                }
            }
            case WormMoves.GLOW -> GLOWS.put(m.user(), new Glow(now, Math.max(1, m.ticks())));
            case WormMoves.SNAP -> {
                // at the maw this client draws, where it has drawn one this frame; else where the server put the jaws
                double x = m.x();
                double y = m.y();
                double z = m.z();
                if (level.m_6815_(m.user()) instanceof Player player && WormFx.mouth(player, 1.0F, MOUTH)) {
                    x = MOUTH[0];
                    y = MOUTH[1];
                    z = MOUTH[2];
                }
                if (EFFECTS.size() >= MOST) {
                    EFFECTS.remove(0);
                }
                EFFECTS.add(new Effect(m.kind(), x, y, z, m.ax(), m.ay(), m.az(), m.bx(), m.by(), m.size(), now, Math.max(1, m.ticks()),
                    m.id() * 31 + m.user()));
            }
            default -> {
                if (EFFECTS.size() >= MOST) {
                    EFFECTS.remove(0);
                }
                EFFECTS.add(new Effect(m.kind(), m.x(), m.y(), m.z(), m.ax(), m.ay(), m.az(), m.bx(), m.by(), m.size(), now,
                    Math.max(1, m.ticks()), m.id() * 31 + m.user()));
            }
        }
    }

    static void tick(ClientLevel level, long now) {
        clock = now;
        if (!EFFECTS.isEmpty()) {
            EFFECTS.removeIf(e -> now - e.start() > e.life() + 2);
        }
        if (!GLOWS.isEmpty()) {
            GLOWS.entrySet().removeIf(e -> now - e.getValue().start() > e.getValue().life() + 2);
        }
        if (VORTICES.isEmpty()) {
            return;
        }
        VORTICES.entrySet().removeIf(e -> {
            Vortex v = e.getValue();
            return now - v.start > v.life + 10 || v.stop >= 0 && now - v.stop > 10 || !(level.m_6815_(e.getKey()) instanceof Player);
        });
        // the thin black lightning crawling over the arm that holds the human's vortex
        for (Map.Entry<Integer, Vortex> e : VORTICES.entrySet()) {
            Vortex v = e.getValue();
            if (v.form || v.stop >= 0 || (now + e.getKey()) % 3 != 0 || !(level.m_6815_(e.getKey()) instanceof Player player)) {
                continue;
            }
            Vec3 hand = hand(player, 1.0F);
            Vec3 look = player.m_20252_(1.0F);
            long seed = now * 977L + e.getKey();
            double r1 = (Math.floorMod(seed, 13) - 6) / 10.0;
            double r2 = (Math.floorMod(seed * 7, 11) - 5) / 10.0;
            // from along the forearm out past the hand
            double fx = hand.f_82479_ - look.f_82479_ * 0.9 + r1 * 0.3;
            double fy = hand.f_82480_ - look.f_82480_ * 0.9 + r2 * 0.3;
            double fz = hand.f_82481_ - look.f_82481_ * 0.9 - r1 * 0.3;
            double[] to = {hand.f_82479_ + look.f_82479_ * 0.6 + r2 * 0.4 - fx, hand.f_82480_ + look.f_82480_ * 0.6 + r1 * 0.4 - fy,
                hand.f_82481_ + look.f_82481_ * 0.6 - r2 * 0.4 - fz};
            HakiBolts.sparks(level, WormMoves.BOLT_COLOUR, fx, fy, fz,
                com.hexhaki.piece.haki.ConquerorStorm.strike(new double[3], to, 0.35, 0.0F, seed), 0.0, 0.0F);
        }
    }

    /** Where a player's right hand is when the arm is held out ahead (the vortex's and the gathering's place). */
    static Vec3 hand(Player player, float partial) {
        Vec3 eye = player.m_20299_(partial);
        Vec3 look = player.m_20252_(partial);
        double yaw = Math.toRadians(player.m_146908_());
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        return new Vec3(eye.f_82479_ + look.f_82479_ * 0.85 + rx * 0.35, eye.f_82480_ + look.f_82480_ * 0.85 - 0.4,
            eye.f_82481_ + look.f_82481_ * 0.85 + rz * 0.35);
    }

    /** How strong a vortex is now (0 to 1): in over 4 ticks, out over 8 once it ends or is stopped. */
    static double strength(Vortex v, float now) {
        double in = Math.min(1.0, (now - v.start) / 4.0);
        double end = v.stop >= 0 ? v.stop : v.start + v.life;
        double out = Math.max(0.0, Math.min(1.0, 1.0 - (now - end) / 8.0));
        return Math.max(0.0, in * out);
    }

    static void clear() {
        EFFECTS.clear();
        VORTICES.clear();
        GLOWS.clear();
    }

    /** The house's quads (alpha blended, depth tested), camera-relative, through the game's own debugQuads type. */
    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();
    static final double[] MOUTH = new double[6];

    @SubscribeEvent
    public static void effects(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || EFFECTS.isEmpty() && VORTICES.isEmpty() && GLOWS.isEmpty()
            && !swimming()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        float now = clock + partial;
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, com.hexhaki.piece.client.fx.PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Effect e : EFFECTS) {
                draw(e, now, cam);
            }
            for (Map.Entry<Integer, Vortex> e : VORTICES.entrySet()) {
                Entity user = level.m_6815_(e.getKey());
                if (!(user instanceof Player player)) {
                    continue;
                }
                Vortex v = e.getValue();
                double on = strength(v, now);
                if (on <= 0.0) {
                    continue;
                }
                Vec3 look = player.m_20252_(partial);
                double ox;
                double oy;
                double oz;
                if (v.form && WormFx.mouth(player, partial, MOUTH)) {
                    ox = MOUTH[0];
                    oy = MOUTH[1];
                    oz = MOUTH[2];
                } else {
                    Vec3 hand = hand(player, partial);
                    ox = hand.f_82479_;
                    oy = hand.f_82480_;
                    oz = hand.f_82481_;
                }
                // along the look, kept near the level: the cone drags along the ground, not into the sky; the maw's runs level from
                // the jaws (its pull is a flat cone), so its lower edge sweeps the ground ahead and it shows past the skull from behind
                double ly = v.form ? Math.max(-0.12, Math.min(0.05, look.f_82480_)) : Math.max(-0.35, Math.min(0.2, look.f_82480_));
                double ll = Math.sqrt(look.f_82479_ * look.f_82479_ + ly * ly + look.f_82481_ * look.f_82481_);
                double feet = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
                WormArt.vortex(SINK, ox - cam.f_82479_, oy - cam.f_82480_, oz - cam.f_82481_, look.f_82479_ / ll, ly / ll, look.f_82481_ / ll,
                    v.reach, v.form ? 0.866 : 0.82, feet - cam.f_82480_, now - v.start, v.charge, on, e.getKey() * 7919);
            }
            for (Map.Entry<Integer, Glow> e : GLOWS.entrySet()) {
                if (!(level.m_6815_(e.getKey()) instanceof Player player)) {
                    continue;
                }
                // over the head: the raised arm's hand
                Vec3 eye = player.m_20299_(partial);
                double yaw = Math.toRadians(player.m_146908_());
                double hx = eye.f_82479_ - Math.cos(yaw) * 0.38;
                double hz = eye.f_82481_ - Math.sin(yaw) * 0.38;
                double feet = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
                WormArt.glow(SINK, hx - cam.f_82479_, eye.f_82480_ + 0.75 - cam.f_82480_, hz - cam.f_82481_, feet - cam.f_82480_,
                    now - e.getValue().start(), e.getValue().life(), e.getKey() * 104729);
            }
            for (Map.Entry<Integer, WormFx.Entry> e : WormFx.ENTRIES.entrySet()) {
                if (e.getValue().action != WormForm.HORROR_TRAVEL || e.getValue().phase != WormForm.WORM
                    || !(level.m_6815_(e.getKey()) instanceof Player player)) {
                    continue;
                }
                double px = player.f_19790_ + (player.m_20185_() - player.f_19790_) * partial;
                double py = player.f_19791_ + (player.m_20186_() - player.f_19791_) * partial;
                double pz = player.f_19792_ + (player.m_20189_() - player.f_19792_) * partial;
                double yaw = Math.toRadians(player.m_146908_());
                WormArt.mound(SINK, px - cam.f_82479_, py - cam.f_82480_, pz - cam.f_82481_, -Math.sin(yaw), Math.cos(yaw), now,
                    e.getKey() * 7907);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a SandWorm move could not be drawn", failure);
            clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /** Whether a SandWorm is swimming under the ground now (its bulge drawn). */
    static boolean swimming() {
        for (WormFx.Entry entry : WormFx.ENTRIES.values()) {
            if (entry.action == WormForm.HORROR_TRAVEL && entry.phase == WormForm.WORM) {
                return true;
            }
        }
        return false;
    }

    static void draw(Effect e, float now, Vec3 cam) {
        double age = now - e.start();
        if (age < 0.0) {
            return;
        }
        double x = e.x() - cam.f_82479_;
        double y = e.y() - cam.f_82480_;
        double z = e.z() - cam.f_82481_;
        if (x * x + y * y + z * z > 160.0 * 160.0) {
            return;
        }
        switch (e.kind()) {
            case WormMoves.BLAST -> WormArt.blast(SINK, x, y, z, e.ax(), e.az(), e.size(), age, e.life(), e.seed());
            case WormMoves.FANGS -> WormArt.fangs(SINK, x, y, z, e.size(), WormMoves.FANGS_SNAP, age, e.life(), e.seed());
            case WormMoves.PIT -> WormArt.pit(SINK, x, y, z, e.size(), e.bx(), age, e.life(), e.seed());
            case WormMoves.ERUPTION -> WormArt.eruption(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            case WormMoves.WAVE -> WormArt.wave(SINK, x, y, z, e.size(), Math.max(1.0, e.bx()), age, e.life(), e.by() > 0.5, e.seed());
            // the jaws face the way the body faces, a little down onto what they bite
            case WormMoves.SNAP -> WormArt.snap(SINK, x, y, z, e.ax(), -0.25, e.az(), e.size(), age, e.life(), e.seed());
            case WormMoves.LASH -> WormArt.lash(SINK, x, y, z, e.ax(), e.az(), e.bx(), age, e.life(), e.seed());
            case WormMoves.GUST -> WormArt.gust(SINK, x, y, z, e.size(), age, e.life(), e.seed());
            default -> {
            }
        }
    }
}
