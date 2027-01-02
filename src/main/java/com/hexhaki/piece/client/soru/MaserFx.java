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
 * Maser Cannon as every client sees it (server/MaserServer's messages, S2CUoFx {@link SoruMoves#MASER}, handed here by SoruFx). Napoleon is drawn in the
 * hands as for Ikoku Sovereignty (client/soru/IkokuFx's ghost, on soru/MaserRules' timeline); Prometheus and Zeus float on either side of his blade,
 * their faces to it (SoruFx), and blast it out of their open mouths (soru/MaserMesh.blaze, thunder) until it is full (charge); then the beam
 * (soru/MaserMesh.beam), the needle and its swelling, pours off the front of his blade as the server says, Zeus's lightning branching off it (the
 * Conqueror's lightning in deep purple, client/haki/HakiBolts); where it strikes, the Dragon's explosion. Whoever fires it stands still, and from the
 * let-go to its end neither moves nor looks about (client/dragon/AimLock). Drawn once a frame after the particles through the game's debugQuads type,
 * eye-centred, as every fruit's 3D art is.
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
            if (age < MaserRules.CHARGE + MaserRules.FIRE && c.offAt < 0 && level.m_6815_(c.user) instanceof LivingEntity owner) {
                // the body along the look: his blade lies on the line it is aimed along
                owner.f_20883_ = owner.f_20885_;
                owner.f_20884_ = owner.f_20886_;
            }
            if (age == MaserRules.CHARGE && minecraft.f_91074_ != null && c.user == minecraft.f_91074_.m_19879_()) {
                // one's own body and view held from the let-go until it is over
                AimLock.beam(c.user, minecraft.f_91074_.m_146908_(), minecraft.f_91074_.m_146909_(), MaserRules.FIRE + 1);
            }
            lightning(level, c, age);
        }
        BOOMS.removeIf(b -> clock - b.born > UoFire.BURST_LIFE);
    }

    /** No step is taken while one's own cannon charges: the feet are planted from the first. */
    @SubscribeEvent
    public static void movement(net.minecraftforge.client.event.MovementInputUpdateEvent event) {
        if (CANNONS.isEmpty() || event.getEntity() != Minecraft.m_91087_().f_91074_ || !aiming(event.getEntity().m_19879_())) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }

    /** Zeus's deep-purple lightning: out of his mouth into the blade, and branching off the beam as it pours. */
    static void lightning(ClientLevel level, Cannon c, long age) {
        boolean thin = PieceFx.density() < 0.5;
        if (c.offAt < 0 && c.fired < 0 && MaserRules.fed(age) > 0.5 && age % 3 == 0) {
            double[] mouth = SoruFx.mouth(c.user, false);
            if (mouth == null || !(level.m_6815_(c.user) instanceof LivingEntity owner)) {
                return;
            }
            double[] hilt = new double[3];
            double[] front = new double[3];
            double[] at = new double[3];
            blade(owner, 1.0F, hilt, front);
            List<Bolt> bolts = new ArrayList<>();
            for (int k = 0; k < (thin ? 1 : 2); k++) {
                MaserRules.along(hilt, front, 0.1 + 0.9 * RANDOM.nextDouble(), at);
                bolts.addAll(brief(ConquerorStorm.between(new double[3], new double[] {at[0] - mouth[0], at[1] - mouth[1], at[2] - mouth[2]}, 0.5, 0.0F,
                    RANDOM.nextLong()), 5));
            }
            HakiBolts.sparks(level, SoruFx.PURPLE, mouth[0], mouth[1], mouth[2], bolts, 0.0, 0.0F);
            return;
        }
        if (c.offAt >= 0 || c.dir == null || age % 2 != 0) {
            return;
        }
        double fired = c.fired + (clock - c.toldAt);
        double front = Math.min(60.0, MaserRules.front(fired - MaserRules.NEEDLE, c.reach));
        if (front < 6.0 || MaserRules.fed(age) < 0.3) {
            return;
        }
        Vec3 from = c.from;
        if (level.m_6815_(c.user) instanceof LivingEntity owner) {
            double[] at = new double[3];
            blade(owner, 1.0F, new double[3], at);
            from = new Vec3(at[0], at[1], at[2]);
        }
        List<Bolt> bolts = new ArrayList<>();
        for (int k = 0; k < (thin ? 1 : 3); k++) {
            // torn off its skin, out and ahead
            double d = 2.0 + RANDOM.nextDouble() * (front - 4.0);
            double width = MaserRules.radius(fired, d);
            double turn = RANDOM.nextDouble() * Math.PI * 2.0;
            double[] a = new double[3];
            double[] b = new double[3];
            MaserMesh.coil(c.dir.f_82479_, c.dir.f_82480_, c.dir.f_82481_, d, turn, 0.0, 0.0, width * 0.9, 0, a);
            MaserMesh.coil(c.dir.f_82479_, c.dir.f_82480_, c.dir.f_82481_, d + 2.0 + RANDOM.nextDouble() * 4.0, turn + RANDOM.nextDouble() - 0.5, 0.0, 0.0,
                width + 1.5 + 2.5 * RANDOM.nextDouble(), 0, b);
            bolts.addAll(brief(ConquerorStorm.between(a, b, 1.0, 0.0F, RANDOM.nextLong()), 6));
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

    /**
     * Napoleon's blade held out in both hands (soru_maser), its foot and the front of its curve in the world: as he was last drawn there
     * (client/sword/NapoleonDraw.cannon), wherever the body, the camera or the ground under it takes him; where he is not drawn (out of sight, an
     * invisible owner), as soru/MaserRules places him.
     */
    static void blade(LivingEntity owner, float partial, double[] hilt, double[] front) {
        double[][] drawn = com.hexhaki.piece.client.sword.NapoleonDraw.cannon(owner.m_19879_());
        if (drawn != null) {
            System.arraycopy(drawn[0], 0, hilt, 0, 3);
            System.arraycopy(drawn[1], 0, front, 0, 3);
            return;
        }
        Vec3 eye = owner.m_20299_(partial);
        double yaw = owner.f_20886_ + SoruFx.wrap(owner.f_20885_ - owner.f_20886_) * partial;
        MaserRules.blade(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, 0.0, hilt);
        MaserRules.blade(eye.f_82479_, eye.f_82480_, eye.f_82481_, yaw, 1.0, front);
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
        LivingEntity owner = level.m_6815_(c.user) instanceof LivingEntity body ? body : null;
        double[] hilt = new double[3];
        double[] front = new double[3];
        if (owner != null) {
            blade(owner, partial, hilt, front);
            if (c.offAt < 0 && Math.abs(front[0] - cam.f_82479_) < FAR && Math.abs(front[2] - cam.f_82481_) < FAR) {
                fed(c, hilt, front, cam, age);
            }
        }
        if (c.from == null) {
            return;
        }
        double fired = fired(c, partial);
        double fade = c.offAt < 0 ? 1.0 : 1.0 - (clock - c.offAt + partial) / 6.0;
        if (fired > MaserRules.FIRE || fade <= 0.01) {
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
        if (owner != null) {
            // off the front of his blade as it is drawn, to the place the server has it strike
            Vec3 ends = from.m_82549_(dir.m_82490_(reach));
            from = new Vec3(front[0], front[1], front[2]);
            Vec3 way = ends.m_82546_(from);
            if (way.m_82553_() > 1.0E-3) {
                reach = way.m_82553_();
                dir = way.m_82541_();
            }
        }
        MaserMesh.beam(SINK, from.f_82479_ - cam.f_82479_, from.f_82480_ - cam.f_82480_, from.f_82481_ - cam.f_82481_, dir.f_82479_,
            dir.f_82480_, dir.f_82481_, MaserRules.front(fired, reach), reach, fired, fade, c.seed);
    }

    /** What the two blast into the blade, and the blade filling with it. */
    private static void fed(Cannon c, double[] hilt, double[] front, Vec3 cam, double age) {
        double[] near = {hilt[0] - cam.f_82479_, hilt[1] - cam.f_82480_, hilt[2] - cam.f_82481_};
        double[] far = {front[0] - cam.f_82479_, front[1] - cam.f_82480_, front[2] - cam.f_82481_};
        double fed = MaserRules.fed(age);
        for (int k = 0; k < 2 && fed > 0.02; k++) {
            double[] mouth = SoruFx.mouth(c.user, k == 0);
            if (mouth == null) {
                continue;
            }
            double[] at = new double[3];
            MaserRules.along(near, far, MaserMesh.struck(k == 0, age), at);
            double mx = mouth[0] - cam.f_82479_;
            double my = mouth[1] - cam.f_82480_;
            double mz = mouth[2] - cam.f_82481_;
            if (k == 0) {
                MaserMesh.blaze(SINK, mx, my, mz, at[0], at[1], at[2], fed, age, c.seed);
            } else {
                MaserMesh.thunder(SINK, mx, my, mz, at[0], at[1], at[2], fed, age, c.seed);
            }
        }
        double full = MaserRules.charge(age) * (1.0 - MaserMesh.clamp((age - MaserRules.CHARGE) / 3.0));
        MaserMesh.charge(SINK, near, far, full, MaserRules.breath(age), age, c.seed);
    }
}
