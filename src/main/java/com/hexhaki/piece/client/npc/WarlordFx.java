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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.client.sword.KatanaRenderer;
import com.hexhaki.piece.client.sword.SwordFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordArt;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordShow;
import com.hexhaki.piece.server.WarlordMoves;
import com.hexhaki.piece.sword.Katana;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/** The warlords' effects (npc/WarlordArt), told by the server (server/WarlordMoves), and the light their weapons leave as they cut. */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class WarlordFx {
    /** Farther than this (blocks) nothing is drawn, and no more than this many are kept at once. */
    static final double FAR = 160.0;
    static final int MOST = 64;
    /** How long a stretch of a blade's light lasts (seconds). */
    static final double TRAIL = 0.2;
    private static final List<Run> RUNS = new ArrayList<>();
    private static final Map<Integer, ArrayDeque<double[]>> TRAILS = new HashMap<>();
    private static final Writer SINK = new Writer();

    private record Run(int kind, int glow, int user, Vec3 at, Vec3 a, double size, int ticks, long born, int seed) {
        /** How long it is drawn (ticks). */
        double life() {
            return switch (this.kind) {
                case WarlordMoves.SLAM -> WarlordArt.SLAM_LIFE;
                case WarlordMoves.WHIRL -> this.ticks + WarlordArt.WHIRL_AFTER;
                case WarlordMoves.GUST -> WarlordArt.GUST_LIFE;
                case WarlordMoves.PRESS -> this.ticks + WarlordArt.PRESS_AFTER;
                default -> this.ticks + WarlordRules.FALL + WarlordArt.SLAM_LIFE;
            };
        }
    }

    private WarlordFx() {
    }

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        if (RUNS.size() >= MOST) {
            RUNS.remove(0);
        }
        RUNS.add(new Run(m.kind(), m.id(), m.user(), new Vec3(m.x(), m.y(), m.z()), new Vec3(m.ax(), m.ay(), m.az()), m.size(), m.ticks(), level.m_46467_(),
            (int) (m.x() * 31.0) ^ (int) (m.z() * 17.0) ^ m.kind() * 7919));
    }

    /** From the renderer, a weapon drawn as it cuts: its middle and its point in the world, for the light it leaves. */
    static void record(Warlord w, PoseStack pose, Katana blade) {
        if (Shaders.shadowPass()) {
            return;
        }
        Matrix4f matrix = pose.m_85850_().m_252922_();
        float px = KatanaRenderer.px(blade);
        double[] a = SwordFx.world(matrix, 0.0F, blade.tip() * 0.4F * px, 0.0F);
        double[] b = SwordFx.world(matrix, 0.0F, blade.tip() * px, 0.0F);
        ArrayDeque<double[]> trail = TRAILS.computeIfAbsent(w.m_19879_(), id -> new ArrayDeque<>());
        trail.add(new double[] {System.nanoTime() / 1.0E9, a[0], a[1], a[2], b[0], b[1], b[2], w.who().glow});
        while (trail.size() > 48) {
            trail.poll();
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || RUNS.isEmpty() && TRAILS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            RUNS.clear();
            TRAILS.clear();
            return;
        }
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        long now = level.m_46467_();
        try {
            trails(cam);
            for (Iterator<Run> it = RUNS.iterator(); it.hasNext();) {
                Run r = it.next();
                double age = now - r.born + event.getPartialTick();
                if (age < -2.0 || age > r.life()) {
                    it.remove();
                } else if (r.at.m_82557_(cam) < FAR * FAR) {
                    draw(level, r, Math.max(0.0, age), cam, event.getPartialTick());
                }
            }
        } catch (RuntimeException failure) {
            RUNS.clear();
            TRAILS.clear();
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a warlord's effects could not be drawn", failure);
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    private static void draw(ClientLevel level, Run r, double age, Vec3 cam, float partial) {
        double x = r.at.f_82479_ - cam.f_82479_;
        double y = r.at.f_82480_ - cam.f_82480_;
        double z = r.at.f_82481_ - cam.f_82481_;
        switch (r.kind) {
            case WarlordMoves.SLAM -> WarlordArt.slam(SINK, x, y, z, r.size, r.glow, age, r.seed);
            case WarlordMoves.WHIRL -> {
                Entity by = level.m_6815_(r.user);
                if (by != null) {
                    // about him as he moves
                    x = by.f_19790_ + (by.m_20185_() - by.f_19790_) * partial - cam.f_82479_;
                    y = by.f_19791_ + (by.m_20186_() - by.f_19791_) * partial + 0.55 * by.m_20206_() - cam.f_82480_;
                    z = by.f_19792_ + (by.m_20189_() - by.f_19792_) * partial - cam.f_82481_;
                }
                WarlordArt.whirl(SINK, x, y, z, r.size, r.glow, age / Math.max(1, r.ticks), age - r.ticks, Math.atan2(-r.a.f_82481_, r.a.f_82479_), r.seed);
            }
            case WarlordMoves.GUST -> WarlordArt.gust(SINK, x, y, z, r.a.f_82479_, r.a.f_82480_, r.a.f_82481_, r.size, r.glow, age, r.seed);
            case WarlordMoves.PRESS -> WarlordArt.press(SINK, x, y, z, r.size, r.glow, age, r.ticks, r.seed);
            default -> {
                double left = r.ticks + WarlordRules.FALL - age;
                if (left > 0.0) {
                    WarlordArt.meteor(SINK, x, y, z, r.a.f_82479_, r.a.f_82480_, r.a.f_82481_, r.size, r.glow, left, r.seed);
                } else {
                    WarlordArt.slam(SINK, x, y, z, r.size, r.glow, -left, r.seed);
                }
            }
        }
    }

    private static void trails(Vec3 cam) {
        double now = System.nanoTime() / 1.0E9;
        for (Iterator<ArrayDeque<double[]>> it = TRAILS.values().iterator(); it.hasNext();) {
            ArrayDeque<double[]> trail = it.next();
            while (!trail.isEmpty() && now - trail.peek()[0] > TRAIL) {
                trail.poll();
            }
            if (trail.isEmpty()) {
                it.remove();
                continue;
            }
            double[] before = null;
            for (double[] s : trail) {
                if (before != null) {
                    WarlordArt.ribbon(SINK, before, s, cam.f_82479_, cam.f_82480_, cam.f_82481_, (int) s[7], 1.0 - (now - before[0]) / TRAIL,
                        1.0 - (now - s[0]) / TRAIL);
                }
                before = s;
            }
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        RUNS.clear();
        TRAILS.clear();
    }

    /** Writes FireMesh's quads into the game's buffer, through the view. */
    private static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }
}
