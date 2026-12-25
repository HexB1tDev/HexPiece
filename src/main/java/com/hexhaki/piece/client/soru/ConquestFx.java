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
package com.hexhaki.piece.client.soru;

import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.client.haki.RyouColors;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SoruMoves;
import com.hexhaki.piece.soru.ConquestMesh;
import com.hexhaki.piece.soru.ConquestRules;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Conquest of the Sea as every client sees it (server/ConquestServer's messages, S2CUoFx {@link SoruMoves#CONQUEST}, handed here by
 * SoruFx). 5.3.7's drill: one long vortex (soru/ConquestMesh) from where it left the blade to its point, the point boring on along its
 * aimed way at the server's pace (soru/ConquestRules.length), grown out of the blade over its first ticks, unwinding into its point at
 * the end; the Conqueror's lightning crackling all along it every {@link ConquestRules#CRACKLE_EVERY} ticks (ConquerorStorm.between, the
 * release's one look, in its thrower's will's colour, silent: the let-go's recording is the moment's one sound). Drawn once a frame
 * after the particles through the game's debugQuads type (sorted far to near by the game), eye-centred, as every fruit's 3D art is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ConquestFx {
    /** One vortex: whose, its id, where it left the blade and its way, its girth, life, since when; cut short (when, -1 not). */
    static final class Drill {
        final int user;
        final int id;
        final Vec3 from;
        final Vec3 dir;
        final double radius;
        final int life;
        final long born;
        final int seed;
        long endAt = -1;

        Drill(int user, int id, Vec3 from, Vec3 dir, double radius, int life, long born, int seed) {
            this.user = user;
            this.id = id;
            this.from = from;
            this.dir = dir;
            this.radius = radius;
            this.life = life;
            this.born = born;
            this.seed = seed;
        }

        /** Its point {@code age} ticks in. */
        Vec3 point(double age) {
            return this.from.m_82549_(this.dir.m_82490_(ConquestRules.length(age)));
        }
    }

    static final List<Drill> LIVE = new ArrayList<>();
    static final int MOST = 12;
    static final double FAR = 160.0;
    static final SoruFx.Writer SINK = new SoruFx.Writer();
    private static long clock;

    private ConquestFx() {
    }

    public static void accept(S2CUoFx m) {
        Drill t = find(m.user(), m.id());
        if (Math.round(m.bx()) == SoruMoves.CONQUEST_GO) {
            if (t == null && LIVE.size() < MOST) {
                Vec3 dir = new Vec3(m.ax(), m.ay(), m.az());
                dir = dir.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : dir.m_82541_();
                LIVE.add(new Drill(m.user(), m.id(), new Vec3(m.x(), m.y(), m.z()), dir, Math.max(0.5, m.size()), Math.max(1, m.ticks()),
                    clock, (int) (clock * 29L + m.id() * 7L + m.user())));
            }
        } else if (t != null && t.endAt < 0) {
            t.endAt = clock; // cut short (its thrower gone)
        }
    }

    static Drill find(int user, int id) {
        for (Drill t : LIVE) {
            if (t.user == user && t.id == id) {
                return t;
            }
        }
        return null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            LIVE.clear();
            return;
        }
        if (minecraft.m_91104_() || LIVE.isEmpty()) {
            return;
        }
        clock++;
        Vec3 cam = minecraft.f_91063_.m_109153_().m_90583_();
        Iterator<Drill> it = LIVE.iterator();
        while (it.hasNext()) {
            Drill t = it.next();
            long age = clock - t.born;
            if (t.endAt >= 0 ? clock - t.endAt > ConquestRules.FADE : age > t.life + 2) {
                it.remove();
                continue;
            }
            if (t.endAt < 0 && age >= 2 && age % ConquestRules.CRACKLE_EVERY == 0 && ConquestRules.unwound(age) < 0.6) {
                crackle(level, t, age, cam);
            }
        }
    }

    /**
     * The Conqueror's lightning crackling along it: a few of the release's bolts (more the longer it is) from a point on its body to
     * another further back down it, round the other side (in its thrower's will's colour; silent).
     */
    static void crackle(ClientLevel level, Drill t, long age, Vec3 cam) {
        Vec3 head = t.point(age);
        double length = ConquestMesh.drawnLength(age);
        double radius = t.radius * ConquestMesh.drawnGirth(age);
        if (length < 0.5 || head.m_82554_(cam) > FAR + length) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(t.dir.f_82479_, t.dir.f_82480_, t.dir.f_82481_, b);
        int colour = RyouColors.orNeutral(t.user) & 0xFFFFFF;
        int bolts = Math.max(1, (int) Math.round(Math.min(4.0, 1.0 + length / 12.0) * Math.min(1.0, PieceFx.density() + 0.25)));
        for (int k = 0; k < bolts; k++) {
            int n = (int) (age * 5 + k);
            double d0 = length * 0.9 * FireMesh.rand(t.seed, 700 + n);
            double d1 = Math.min(length, d0 + 3.0 + 5.0 * FireMesh.rand(t.seed, 800 + n));
            double a0 = Math.PI * 2.0 * FireMesh.rand(t.seed, 900 + n);
            double a1 = a0 + Math.PI * (0.5 + FireMesh.rand(t.seed, 1000 + n));
            double[] p = point(head, t.dir, b, length, radius, d0, a0, age);
            double[] q = point(head, t.dir, b, length, radius, d1, a1, age);
            HakiBolts.sparks(level, colour, p[0], p[1], p[2], ConquerorStorm.between(new double[3],
                new double[] {q[0] - p[0], q[1] - p[1], q[2] - p[2]}, 0.75, 0.0F, ((long) t.seed << 20) ^ n), 0.0, 0.0F);
        }
    }

    /** A point on its body {@code d} blocks back from its point, at angle {@code a} round it, at its stripes' outside. */
    static double[] point(Vec3 head, Vec3 dir, double[] b, double length, double radius, double d, double a, double age) {
        double r = Math.max(radius * 0.4, ConquestMesh.girth(d, length, radius, age));
        double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
        double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
        double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
        return new double[] {head.f_82479_ - dir.f_82479_ * d + ox * r, head.f_82480_ - dir.f_82480_ * d + oy * r,
            head.f_82481_ - dir.f_82481_ * d + oz * r};
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || LIVE.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Drill t : LIVE) {
                draw(t, cam, partial);
            }
            buffers.m_109912_(type);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ConquestFx.stage");
            buffers.m_109912_(type);
            LIVE.clear(); // never stops the game
        }
    }

    static void draw(Drill t, Vec3 cam, float partial) {
        double age = clock - t.born + partial;
        double cut = t.endAt < 0 ? 1.0 : Math.max(0.0, 1.0 - (clock - t.endAt + partial) / ConquestRules.FADE);
        double fade = ConquestMesh.drawnFade(age) * cut;
        double length = ConquestMesh.drawnLength(age);
        Vec3 head = t.point(age);
        if (fade <= 0.01 || length < 0.05 || head.m_82554_(cam) > FAR + length) {
            return;
        }
        ConquestMesh.vortex(SINK, head.f_82479_ - cam.f_82479_, head.f_82480_ - cam.f_82480_, head.f_82481_ - cam.f_82481_,
            t.dir.f_82479_, t.dir.f_82480_, t.dir.f_82481_, length, t.radius * ConquestMesh.drawnGirth(age), age, fade, t.seed);
    }
}
