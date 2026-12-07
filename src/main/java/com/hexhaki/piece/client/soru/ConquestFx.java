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
 * 5.3.4, Conquest of the Sea as every client sees it (server/ConquestServer's messages, S2CUoFx {@link SoruMoves#CONQUEST}, handed here
 * by SoruFx): the tornado (soru/ConquestMesh) rolling out of Napoleon's swing along the flat look at the server's pace, growing out of the
 * blade, grinding where a wall stopped it, the Conqueror's lightning crackling all along it every {@link ConquestRules#CRACKLE_EVERY}
 * ticks (ConquerorStorm.between, the release's one look, in its thrower's will's colour, silent: the let-go's recording is the moment's
 * one sound); at the end it fades into its burst (the fire, the gif's colour rings racing out). Drawn once a frame after the particles
 * through the game's debugQuads type (sorted far to near by the game), eye-centred, as every fruit's 3D art is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ConquestFx {
    /** One tornado: whose, its id, where its head left and its way, its radius, life, since when; stopped (blocks along, -1 not); over. */
    static final class Tornado {
        final int user;
        final int id;
        final Vec3 from;
        final Vec3 dir;
        final double radius;
        final int life;
        final long born;
        final int seed;
        double stopped = -1.0;
        long endAt = -1;
        boolean burst;
        Vec3 blastAt;
        double blast;

        Tornado(int user, int id, Vec3 from, Vec3 dir, double radius, int life, long born, int seed) {
            this.user = user;
            this.id = id;
            this.from = from;
            this.dir = dir;
            this.radius = radius;
            this.life = life;
            this.born = born;
            this.seed = seed;
        }

        /** How far along the head is {@code age} ticks in. */
        double along(double age) {
            return ConquestRules.travelled(age, this.stopped);
        }
    }

    static final List<Tornado> LIVE = new ArrayList<>();
    static final int MOST = 12;
    static final double FAR = 160.0;
    static final SoruFx.Writer SINK = new SoruFx.Writer();
    private static long clock;

    private ConquestFx() {
    }

    public static void accept(S2CUoFx m) {
        int phase = Math.round(m.bx());
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Tornado t = find(m.user(), m.id());
        switch (phase) {
            case SoruMoves.CONQUEST_GO -> {
                if (t == null && LIVE.size() < MOST) {
                    Vec3 dir = new Vec3(m.ax(), m.ay(), m.az());
                    dir = dir.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : dir.m_82541_();
                    LIVE.add(new Tornado(m.user(), m.id(), at, dir, Math.max(0.5, m.size()), Math.max(1, m.ticks()), clock,
                        (int) (clock * 29L + m.id() * 7L + m.user())));
                }
            }
            case SoruMoves.CONQUEST_STOP -> {
                if (t != null) {
                    t.stopped = Math.max(0.0, at.m_82546_(t.from).m_82526_(t.dir));
                }
            }
            case SoruMoves.CONQUEST_BLAST -> {
                if (t == null) {
                    if (LIVE.size() >= MOST) {
                        return;
                    }
                    // its start was missed (out of reach then): the burst alone
                    t = new Tornado(m.user(), m.id(), at, new Vec3(0.0, 0.0, 1.0), 0.0, 1, clock - 1000, (int) (clock * 31L + m.id()));
                    LIVE.add(t);
                }
                t.stopped = Math.max(0.0, at.m_82546_(t.from).m_82526_(t.dir));
                t.endAt = clock;
                t.burst = true;
                t.blastAt = at;
                t.blast = Math.max(1.0, m.size());
            }
            default -> {
                if (t != null && t.endAt < 0) {
                    t.endAt = clock;
                }
            }
        }
    }

    static Tornado find(int user, int id) {
        for (Tornado t : LIVE) {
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
        Iterator<Tornado> it = LIVE.iterator();
        while (it.hasNext()) {
            Tornado t = it.next();
            long age = clock - t.born;
            if (t.endAt >= 0 ? clock - t.endAt > ConquestMesh.BLAST_LIFE + 2 : age > t.life + 80) {
                it.remove(); // over (or its end never came: dropped)
                continue;
            }
            if (t.endAt < 0 && t.radius > 0.0 && age >= 2 && age % ConquestRules.CRACKLE_EVERY == 0) {
                crackle(level, t, age, cam);
            }
        }
    }

    /**
     * The Conqueror's lightning crackling along it: one or two of the release's bolts from a point on its body to another further down
     * it, round the other side (in its thrower's will's colour; silent).
     */
    static void crackle(ClientLevel level, Tornado t, long age, Vec3 cam) {
        Vec3 head = t.from.m_82549_(t.dir.m_82490_(t.along(age)));
        if (head.m_82554_(cam) > FAR) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(t.dir.f_82479_, t.dir.f_82480_, t.dir.f_82481_, b);
        double length = ConquestRules.LENGTH * t.radius;
        int colour = RyouColors.orNeutral(t.user) & 0xFFFFFF;
        int bolts = PieceFx.density() < 0.5 ? 1 : 2;
        for (int k = 0; k < bolts; k++) {
            int n = (int) (age * 3 + k);
            double s0 = 0.04 + 0.35 * FireMesh.rand(t.seed, 700 + n);
            double s1 = Math.min(0.95, s0 + 0.2 + 0.3 * FireMesh.rand(t.seed, 800 + n));
            double a0 = Math.PI * 2.0 * FireMesh.rand(t.seed, 900 + n);
            double a1 = a0 + Math.PI * (0.5 + FireMesh.rand(t.seed, 1000 + n));
            double[] p = point(head, t.dir, b, length, t.radius, s0, a0);
            double[] q = point(head, t.dir, b, length, t.radius, s1, a1);
            HakiBolts.sparks(level, colour, p[0], p[1], p[2], ConquerorStorm.between(new double[3],
                new double[] {q[0] - p[0], q[1] - p[1], q[2] - p[2]}, 0.75, 0.0F, ((long) t.seed << 20) ^ n), 0.0, 0.0F);
        }
    }

    /** A point on its body {@code s} of the way down from the head, at angle {@code a} round it, just outside its stripes. */
    static double[] point(Vec3 head, Vec3 dir, double[] b, double length, double radius, double s, double a) {
        double r = radius * 1.0 * ConquestMesh.envelope(s);
        double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
        double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
        double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
        return new double[] {head.f_82479_ - dir.f_82479_ * length * s + ox * r, head.f_82480_ - dir.f_82480_ * length * s + oy * r,
            head.f_82481_ - dir.f_82481_ * length * s + oz * r};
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
            for (Tornado t : LIVE) {
                draw(t, cam, partial);
            }
            buffers.m_109912_(type);
        } catch (RuntimeException failure) {
            buffers.m_109912_(type);
            LIVE.clear(); // never stops the game
        }
    }

    static void draw(Tornado t, Vec3 cam, float partial) {
        double age = clock - t.born + partial;
        if (t.radius > 0.0) {
            double end = t.endAt < 0 ? 1.0 : 1.0 - (clock - t.endAt + partial) / ConquestRules.FADE;
            // grown out of the blade over its first ticks, faded into its burst at the end
            double birth = Math.min(1.0, age / 5.0);
            birth = birth * birth * (3.0 - 2.0 * birth);
            double fade = Math.max(0.0, Math.min(birth * 1.4, end));
            Vec3 head = t.from.m_82549_(t.dir.m_82490_(t.along(age)));
            if (fade > 0.01 && head.m_82554_(cam) < FAR) {
                ConquestMesh.vortex(SINK, head.f_82479_ - cam.f_82479_, head.f_82480_ - cam.f_82480_, head.f_82481_ - cam.f_82481_,
                    t.dir.f_82479_, t.dir.f_82480_, t.dir.f_82481_, t.radius * (0.3 + 0.7 * birth), age, fade, t.seed);
            }
        }
        if (t.burst && t.blastAt != null && t.blastAt.m_82554_(cam) < FAR * 1.5) {
            ConquestMesh.blast(SINK, t.blastAt.f_82479_ - cam.f_82479_, t.blastAt.f_82480_ - cam.f_82480_, t.blastAt.f_82481_ - cam.f_82481_,
                t.blast, clock - t.endAt + partial, t.seed);
        }
    }
}
