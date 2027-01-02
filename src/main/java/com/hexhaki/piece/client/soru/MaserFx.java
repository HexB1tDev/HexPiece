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

import com.hexhaki.piece.client.dragon.AimLock;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.SoruMoves;
import com.hexhaki.piece.soru.MaserMesh;
import com.hexhaki.piece.soru.MaserRules;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.3.6, Maser Cannon as every client sees it (server/MaserServer's messages, S2CUoFx {@link SoruMoves#MASER}, handed here by SoruFx).
 * Napoleon is drawn in the hand as for Ikoku Sovereignty (client/soru/IkokuFx's ghost, on soru/MaserRules' timeline); Prometheus and
 * Zeus gather by his blade (SoruFx.follow) and snap home the moment it is over. While it charges, Prometheus's flames stream up the
 * blade to the heart gathering at his point and Zeus's deep-purple lightning crackles round the blade (soru/MaserMesh.charge; the bolts
 * the Soul-Soul fruit's own: the Conqueror's lightning in deep purple, client/haki/HakiBolts); the beam (soru/MaserMesh.beam) pours
 * from his point as the server says, Zeus's lightning coiling round it and branching off it; where it strikes, the Dragon's explosion.
 * Drawn once a frame after the particles through the game's debugQuads type, eye-centred, as every fruit's 3D art is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class MaserFx {
    /** One player's Maser Cannon: since when (this class's clock); the beam as last told (its point, way, reach, ticks since it left,
     * when that was told) and the one before (the beam eased between them), and when it stopped (-1 not). */
    static final class Cannon {
        final int user;
        final long born;
        final int seed;
        Vec3 from;
        Vec3 dir;
        Vec3 fromPrev;
        Vec3 dirPrev;
        double reach;
        int fired = -1;
        long toldAt = -1;
        long offAt = -1;

        Cannon(int user, long born, int seed) {
            this.user = user;
            this.born = born;
            this.seed = seed;
        }
    }

    /** Where it struck (the Dragon's explosion): where, how big, since when. */
    record Boom(Vec3 at, double size, long born, int seed) {
    }

    static final Map<Integer, Cannon> CANNONS = new HashMap<>();
    static final List<Boom> BOOMS = new ArrayList<>();
    static final int MOST_BOOMS = 12;
    static final double FAR = 192.0;
    static final SoruFx.Writer SINK = new SoruFx.Writer();
    private static final java.util.Random RANDOM = new java.util.Random();
    private static long clock;

    private MaserFx() {
    }

    public static void accept(S2CUoFx m) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        int phase = Math.round(m.bx());
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        switch (phase) {
            case SoruMoves.MASER_START -> {
                IkokuFx.start(m.user(), level.m_46467_(), Math.round(m.size()), Math.round(m.ax()), Math.max(1, m.ticks()), true);
                CANNONS.put(m.user(), new Cannon(m.user(), clock, (int) (clock * 31L + m.id() * 7L + m.user())));
                SoruFx.maser(m.user(), true);
            }
            case SoruMoves.MASER_BEAM -> {
                Cannon c = CANNONS.get(m.user());
                if (c == null) {
                    return;
                }
                Vec3 dir = new Vec3(m.ax(), m.ay(), m.az());
                dir = dir.m_82553_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : dir.m_82541_();
                c.fromPrev = c.from == null ? at : c.from;
                c.dirPrev = c.dir == null ? dir : c.dir;
                c.from = at;
                c.dir = dir;
                c.reach = Math.max(0.5, m.size());
                c.fired = Math.max(0, m.ticks());
                c.toldAt = clock;
            }
            case SoruMoves.MASER_IMPACT -> {
                if (BOOMS.size() < MOST_BOOMS) {
                    BOOMS.add(new Boom(at, Math.max(1.0, m.size()), clock, (int) (clock * 13L + m.id())));
                }
                // Zeus's lightning bursting out of it, in deep purple
                List<Bolt> bolts = new ArrayList<>();
                int n = m.size() > 5.0 ? 6 : 3;
                for (int k = 0; k < n; k++) {
                    double[] out = {(RANDOM.nextDouble() - 0.5) * 2.0, RANDOM.nextDouble() * 0.9 + 0.1, (RANDOM.nextDouble() - 0.5) * 2.0};
                    double l = Math.sqrt(out[0] * out[0] + out[1] * out[1] + out[2] * out[2]);
                    double far = m.size() * (0.8 + 0.6 * RANDOM.nextDouble()) / l;
                    bolts.addAll(ConquerorStorm.between(new double[3], new double[] {out[0] * far, out[1] * far, out[2] * far}, 1.1, 0.0F,
                        RANDOM.nextLong()));
                }
                HakiBolts.sparks(level, SoruFx.PURPLE, m.x(), m.y(), m.z(), bolts, 0.0, 0.0F);
            }
            case SoruMoves.MASER_DONE -> {
                Cannon c = CANNONS.get(m.user());
                if (c != null && c.offAt < 0) {
                    c.offAt = clock;
                }
                // the owner: "After execution, Prometheus and Zeus immediately return to their normal models and positions"
                SoruFx.maser(m.user(), false);
                AimLock.off(m.user());
            }
            default -> {
                // MASER_END: broken off; Napoleon back where he is, the homies home, the beam gone at once
                IkokuFx.stop(m.user());
                CANNONS.remove(m.user());
                SoruFx.maser(m.user(), false);
                AimLock.off(m.user());
            }
        }
    }

    /**
     * 5.3.7: whether {@code user}'s own cannon charges or pours now; client/sword/SwordCamera then takes the view
     * behind and over the head, the line the beam runs straight ahead of it (the M2's aim view), out of the fire and lightning round
     * the blade.
     */
    public static boolean aiming(int user) {
        Cannon c = CANNONS.get(user);
        return c != null && c.offAt < 0;
    }

    /** How many ticks into the move user {@code c} is this frame. */
    static double age(Cannon c, float partial) {
        return clock - c.born + partial;
    }

    /** The beam's age (ticks since it left) this frame, from the last time it was told. */
    static double fired(Cannon c, float partial) {
        return c.fired + (clock - c.toldAt) + partial;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            CANNONS.clear();
            BOOMS.clear();
            return;
        }
        if (minecraft.m_91104_() || CANNONS.isEmpty() && BOOMS.isEmpty()) {
            return;
        }
        clock++;
        Iterator<Cannon> it = CANNONS.values().iterator();
        while (it.hasNext()) {
            Cannon c = it.next();
            long age = clock - c.born;
            boolean off = c.offAt >= 0 && clock - c.offAt > 6;
            boolean silent = c.toldAt >= 0 && clock - c.toldAt > 8 && c.offAt < 0;
            if (off || silent || age > MaserRules.END + 20) {
                if (silent) {
                    SoruFx.maser(c.user, false);
                }
                it.remove();
                continue;
            }
            if (age == MaserRules.CHARGE && minecraft.f_91074_ != null && c.user == minecraft.f_91074_.m_19879_()) {
                // 5.3.7: one's own view held where the beam leaves, as long as it pours
                AimLock.beam(c.user, minecraft.f_91074_.m_146908_(), minecraft.f_91074_.m_146909_(), MaserRules.FIRE + 1);
            }
            lightning(level, c, age);
        }
        BOOMS.removeIf(b -> clock - b.born > UoFire.BURST_LIFE);
    }

    /** Zeus's deep-purple lightning: crackling round the blade while it charges, coiled round the beam and branching off it as it pours. */
    static void lightning(ClientLevel level, Cannon c, long age) {
        boolean thin = PieceFx.density() < 0.5;
        if (c.offAt < 0 && c.fired < 0 && age >= MaserRules.GATHER && age % 3 == 0) {
            LivingEntity owner = level.m_6815_(c.user) instanceof LivingEntity body ? body : null;
            if (owner == null) {
                return;
            }
            double[] hilt = new double[3];
            double[] tip = new double[3];
            blade(owner, 1.0F, hilt, tip);
            List<Bolt> bolts = new ArrayList<>();
            int n = thin ? 1 : 2;
            for (int k = 0; k < n; k++) {
                double u0 = 0.1 + 0.5 * RANDOM.nextDouble();
                double u1 = Math.min(1.0, u0 + 0.25 + 0.4 * RANDOM.nextDouble());
                double[] a = jitter(hilt, tip, u0, 0.3);
                double[] b = jitter(hilt, tip, u1, 0.3);
                bolts.addAll(brief(ConquerorStorm.between(new double[] {a[0] - tip[0], a[1] - tip[1], a[2] - tip[2]},
                    new double[] {b[0] - tip[0], b[1] - tip[1], b[2] - tip[2]}, 0.5, 0.0F, RANDOM.nextLong()), 6));
            }
            HakiBolts.sparks(level, SoruFx.PURPLE, tip[0], tip[1], tip[2], bolts, 0.0, 0.0F);
            return;
        }
        if (c.offAt >= 0 || c.dir == null || age % 2 != 0) {
            return;
        }
        double front = MaserRules.front(c.fired, c.reach);
        if (front < 3.0) {
            return;
        }
        List<Bolt> bolts = new ArrayList<>();
        // a coil wound round it: short bolts one after another along a turning path
        double width = MaserRules.WIDTH * MaserRules.strength(MaserRules.CHARGE + c.fired);
        double radius = width * (1.0 + 0.3 * RANDOM.nextDouble());
        double turn = (RANDOM.nextBoolean() ? 1.0 : -1.0) * (1.0 + 0.4 * RANDOM.nextDouble());
        double run = 1.2 + 0.6 * RANDOM.nextDouble();
        int pieces = thin ? 3 : 5;
        double d0 = 1.0 + RANDOM.nextDouble() * Math.max(0.0, front - run * pieces - 1.0);
        double a0 = RANDOM.nextDouble() * Math.PI * 2.0;
        double ux = c.dir.f_82479_;
        double uy = c.dir.f_82480_;
        double uz = c.dir.f_82481_;
        double[] p = new double[3];
        double[] q = new double[3];
        MaserMesh.coil(ux, uy, uz, d0, a0, turn, run, radius, 0, p);
        for (int i = 1; i <= pieces && d0 + run * i < front; i++) {
            MaserMesh.coil(ux, uy, uz, d0, a0, turn, run, radius, i, q);
            bolts.addAll(brief(ConquerorStorm.between(p.clone(), q.clone(), 0.7, (float) (i * 0.5), RANDOM.nextLong()), 5));
            System.arraycopy(q, 0, p, 0, 3);
        }
        // a branch torn off it, out and ahead
        if (!thin || age % 4 == 0) {
            double d = 2.0 + RANDOM.nextDouble() * (front - 2.0);
            double[] a = new double[3];
            MaserMesh.coil(ux, uy, uz, d, RANDOM.nextDouble() * Math.PI * 2.0, 0.0, 0.0, width * 0.6, 0, a);
            double[] out = new double[3];
            MaserMesh.coil(ux, uy, uz, d + 1.5 + RANDOM.nextDouble() * 2.0, RANDOM.nextDouble() * Math.PI * 2.0, 0.0, 0.0,
                width * (2.2 + 1.8 * RANDOM.nextDouble()), 0, out);
            bolts.addAll(brief(ConquerorStorm.between(a, out, 0.8, 0.0F, RANDOM.nextLong()), 7));
        }
        Vec3 from = c.from;
        if (level.m_6815_(c.user) instanceof LivingEntity owner) {
            double[] tip = new double[3];
            blade(owner, 1.0F, new double[3], tip);
            from = new Vec3(tip[0], tip[1], tip[2]);
        }
        HakiBolts.sparks(level, SoruFx.PURPLE, from.f_82479_, from.f_82480_, from.f_82481_, bolts, 0.0, 0.0F);
    }

    /** The bolts made to burn only {@code ticks} (a beam's lightning flickers along with it, never left hanging where it was). */
    static List<Bolt> brief(List<Bolt> bolts, int ticks) {
        List<Bolt> out = new ArrayList<>(bolts.size());
        for (Bolt b : bolts) {
            out.add(new Bolt(b.points, b.widths, b.color, b.kind, b.delay, Math.min(b.duration, ticks), b.crawl, b.seed, b.dance));
        }
        return out;
    }

    /** A point {@code u} of the way along the blade, thrown off it at most {@code off} blocks. */
    static double[] jitter(double[] hilt, double[] tip, double u, double off) {
        return new double[] {hilt[0] + (tip[0] - hilt[0]) * u + (RANDOM.nextDouble() - 0.5) * 2.0 * off,
            hilt[1] + (tip[1] - hilt[1]) * u + (RANDOM.nextDouble() - 0.5) * 2.0 * off,
            hilt[2] + (tip[2] - hilt[2]) * u + (RANDOM.nextDouble() - 0.5) * 2.0 * off};
    }

    /**
     * Napoleon's blade held forward in both hands (soru_maser), hilt and point in the world: as he was last drawn there
     * (client/sword/NapoleonDraw.cannon), wherever the body, the camera or the ground under it takes him; where he is not drawn (out of sight, an
     * invisible owner), as soru/MaserRules places him.
     */
    static void blade(LivingEntity owner, float partial, double[] hilt, double[] tip) {
        double[][] drawn = com.hexhaki.piece.client.sword.NapoleonDraw.cannon(owner.m_19879_());
        if (drawn != null) {
            System.arraycopy(drawn[0], 0, hilt, 0, 3);
            System.arraycopy(drawn[1], 0, tip, 0, 3);
            return;
        }
        Vec3 eye = owner.m_20299_(partial);
        double yaw = owner.f_20884_ + SoruFx.wrap(owner.f_20883_ - owner.f_20884_) * partial;
        MaserRules.blade(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, 0.0, hilt);
        MaserRules.blade(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, 1.0, tip);
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CANNONS.isEmpty() && BOOMS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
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
            for (Cannon c : CANNONS.values()) {
                draw(level, c, cam, partial);
            }
            for (Boom b : BOOMS) {
                if (b.at.m_82554_(cam) < FAR) {
                    UoFire.explosion(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_, b.at.f_82481_ - cam.f_82481_, b.size,
                        clock - b.born + partial, b.seed);
                    com.hexhaki.piece.soru.SoulMotes.burst(SINK, b.at.f_82479_ - cam.f_82479_, b.at.f_82480_ - cam.f_82480_, b.at.f_82481_ - cam.f_82481_, b.size * 1.2, clock - b.born + partial,
                        UoFire.BURST_LIFE, com.hexhaki.piece.soru.SoulMotes.VOLT, com.hexhaki.piece.soru.SoulMotes.GOLD, b.size > 5.0 ? 70 : 26, b.seed);
                }
            }
            buffers.m_109912_(type);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "MaserFx.stage");
            buffers.m_109912_(type);
            CANNONS.clear(); // never stops the game
            BOOMS.clear();
        }
    }

    static void draw(ClientLevel level, Cannon c, Vec3 cam, float partial) {
        double age = age(c, partial);
        // the charge round the blade, until the beam has taken over
        if (c.offAt < 0 && age < MaserRules.CHARGE + 4 && level.m_6815_(c.user) instanceof LivingEntity owner) {
            double[] hilt = new double[3];
            double[] tip = new double[3];
            blade(owner, partial, hilt, tip);
            if (Math.abs(tip[0] - cam.f_82479_) < FAR && Math.abs(tip[2] - cam.f_82481_) < FAR) {
                double fade = 1.0 - MaserMesh.clamp((age - MaserRules.CHARGE) / 4.0);
                MaserMesh.charge(SINK, hilt[0] - cam.f_82479_, hilt[1] - cam.f_82480_, hilt[2] - cam.f_82481_, tip[0] - cam.f_82479_,
                    tip[1] - cam.f_82480_, tip[2] - cam.f_82481_, MaserRules.charge(age), age, fade, c.seed);
            }
        }
        if (c.from == null) {
            return;
        }
        double fired = fired(c, partial);
        double strength = MaserRules.strength(MaserRules.CHARGE + fired);
        if (c.offAt >= 0) {
            strength = Math.min(strength, 1.0 - (clock - c.offAt + partial) / 6.0);
        }
        if (strength <= 0.01) {
            return;
        }
        // eased from where it was told before to where it was told last (the server tells every other tick)
        double k = Math.min(1.0, (clock - c.toldAt + partial) / 2.0);
        Vec3 from = c.fromPrev.m_82549_(c.from.m_82546_(c.fromPrev).m_82490_(k));
        Vec3 dir = c.dirPrev.m_82549_(c.dir.m_82546_(c.dirPrev).m_82490_(k));
        dir = dir.m_82553_() < 1.0E-6 ? c.dir : dir.m_82541_();
        if (from.m_82554_(cam) > FAR + c.reach) {
            return;
        }
        double reach = c.reach;
        if (level.m_6815_(c.user) instanceof LivingEntity owner) {
            // out of his very point, to the place the server has it strike
            double[] tip = new double[3];
            blade(owner, partial, new double[3], tip);
            Vec3 ends = from.m_82549_(dir.m_82490_(reach));
            from = new Vec3(tip[0], tip[1], tip[2]);
            Vec3 way = ends.m_82546_(from);
            if (way.m_82553_() > 1.0E-3) {
                reach = way.m_82553_();
                dir = way.m_82541_();
            }
        }
        MaserMesh.beam(SINK, from.f_82479_ - cam.f_82479_, from.f_82480_ - cam.f_82480_, from.f_82481_ - cam.f_82481_, dir.f_82479_,
            dir.f_82480_, dir.f_82481_, MaserRules.front(fired, reach), reach, strength, fired, c.seed);
    }
}
