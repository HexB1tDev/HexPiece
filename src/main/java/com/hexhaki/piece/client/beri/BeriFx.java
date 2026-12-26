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
package com.hexhaki.piece.client.beri;

import com.hexhaki.piece.beri.BerryArt;
import com.hexhaki.piece.beri.BodyBalls;
import com.hexhaki.piece.client.FormHurt;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BeriKit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The Beri Beri no Mi on every client (server/BeriKit's kinds, handed here by client/lesser/LesserFx): a body come apart is not
 * drawn, its fifteen balls (beri/BodyBalls) are, in the skin it wears, lit and turned as a body is; those of the arms alone while a Sphere
 * Strike is out; and the air they push about (beri/BerryArt). The balls are drawn with the entities, the air after the particles.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BeriFx {
    private BeriFx() {
    }

    /** One of the arms' balls on a part of its way: from, how far, since when, how long, which part (BeriKit.OUT to HOME). */
    record Leg(Vec3 from, Vec3 way, long born, int ticks, int stage) {
    }

    /** One user's balls. */
    static final class Body {
        final BodyBalls.Loose loose = new BodyBalls.Loose();
        /** Apart from when, until when, how long they take to come together, whether that is the clap. */
        long from = -1;
        long until = -1;
        int gather = GATHER;
        boolean clap;
        /** The dodge under way: from, to, since when, how long. */
        Vec3 out;
        Vec3 to;
        long dodged;
        int dodge;
        /** The arms' balls out: since when, until when at the most, each one's way (null: still held out). */
        long volley = -1;
        long volleyUntil;
        final Leg[] legs = new Leg[BeriKit.BALLS];

        boolean loose() {
            return this.from >= 0 && clock >= this.from;
        }

        boolean dodging() {
            return this.to != null;
        }

        boolean armless() {
            return this.volley >= 0 && clock >= this.volley + RAISED;
        }
    }

    /** What the air does: a pop, a knock, the clap. */
    record Air(int kind, Vec3 at, Vec3 way, double size, long born, int seed) {
    }

    /** A ball popping out of the body away from a blow. */
    record Popped(int user, Vec3 way, long born) {
    }

    static final int POP = 0;
    static final int KNOCK = 1;
    static final int CLAP = 2;
    /** The body draws itself in this long before it comes apart (its clip beri_split); how long the balls take to gather at the end by themselves. */
    static final int DRAWN = 3;
    static final int GATHER = 9;
    /** The arms are up and turn to balls this long into the Sphere Strike (its clip beri_strike). */
    static final int RAISED = 2;
    static final double POP_OUT = 9.0;
    static final int MOST = 64;
    static final double FAR = 72.0;
    private static long clock;
    private static final Map<Integer, Body> BODIES = new HashMap<>();
    private static final List<Air> AIRS = new ArrayList<>();
    private static final List<Popped> POPS = new ArrayList<>();
    /** How far the first person's hand is out of the view, now and a tick ago (0 to 1). */
    private static double away;
    private static double wasAway;

    private static void air(int kind, Vec3 at, Vec3 way, double size) {
        if (AIRS.size() >= MOST) {
            AIRS.remove(0);
        }
        AIRS.add(new Air(kind, at, way, size, clock, (int) (clock * 7 + AIRS.size()) & 0xFFFF));
    }

    /** One of the fruit's messages. */
    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        if (m.kind() == BeriKit.KNOCK) {
            air(KNOCK, at, a, m.size());
            return;
        }
        if (m.kind() == BeriKit.BOUNCED) {
            if (POPS.size() < MOST) {
                POPS.add(new Popped(m.user(), a, clock));
            }
            return;
        }
        Body b = BODIES.computeIfAbsent(m.user(), k -> new Body());
        switch (m.kind()) {
            case BeriKit.SPLIT_FX -> {
                b.from = clock + DRAWN;
                b.until = clock + m.ticks();
                b.gather = GATHER;
                b.clap = false;
            }
            case BeriKit.JOIN -> {
                b.gather = Math.max(1, m.ticks());
                b.until = clock + m.ticks();
                b.clap = m.bx() > 0.0F;
            }
            case BeriKit.SCATTER_FX -> {
                b.out = at;
                b.to = a;
                b.dodged = clock;
                b.dodge = Math.max(1, m.ticks());
                if (!b.loose()) {
                    air(POP, at.m_82520_(0.0, 0.95, 0.0), Vec3.f_82478_, 0.9);
                }
            }
            case BeriKit.VOLLEY -> {
                b.volley = clock;
                b.volleyUntil = clock + m.ticks();
                java.util.Arrays.fill(b.legs, null);
            }
            case BeriKit.LEG -> {
                if (m.id() >= 0 && m.id() < b.legs.length && b.volley >= 0) {
                    b.legs[m.id()] = new Leg(at, a, clock, Math.max(1, m.ticks()), Math.round(m.bx()));
                }
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ every tick

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            clear();
            return;
        }
        if (minecraft.m_91104_()) {
            return;
        }
        clock++;
        wasAway = away;
        away = Math.max(0.0, away - 0.2);
        AIRS.removeIf(e -> clock > e.born + BerryArt.CLAP_LIFE);
        POPS.removeIf(e -> clock > e.born + POP_OUT);
        if (BODIES.isEmpty()) {
            return;
        }
        BODIES.entrySet().removeIf(e -> {
            Body b = e.getValue();
            boolean here = level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player && step(b, player);
            if (here && e.getKey() == minecraft.f_91074_.m_19879_() && (b.loose() || b.dodging() || b.legs[2] != null)) {
                away = wasAway = 1.0;
            }
            return !here;
        });
    }

    /** A tick of one user's balls; returns whether any of them are still out. */
    private static boolean step(Body b, AbstractClientPlayer player) {
        Vec3 feet = player.m_20182_();
        double yaw = Math.toRadians(player.f_20883_);
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        if (b.dodging()) {
            boolean there = feet.m_82557_(b.to) < 0.6;
            if (clock >= b.dodged + b.dodge && there || clock >= b.dodged + b.dodge + 6) {
                if (!b.loose()) {
                    air(POP, b.to.m_82520_(0.0, 0.95, 0.0), Vec3.f_82478_, 0.7);
                }
                b.to = null;
            }
        }
        if (b.from >= 0) {
            Vec3 on = b.dodging() ? along(b, Math.min(1.0, (clock - b.dodged) / (double) b.dodge)) : feet;
            if (clock == b.from) {
                b.loose.burst(on.f_82479_, on.f_82480_, on.f_82481_, fx, fz, 0.42, player.m_19879_());
                air(POP, on.m_82520_(0.0, 1.0, 0.0), Vec3.f_82478_, 1.25);
            } else if (clock > b.from) {
                double together = Math.max(0.0, Math.min(1.0, (clock - (b.until - b.gather)) / (double) b.gather));
                b.loose.step(on.f_82479_, on.f_82480_, on.f_82481_, fx, fz, together * together, player.m_20096_() ? on.f_82480_ : on.f_82480_ - 100.0);
            }
            if (clock >= b.until) {
                if (b.clap) {
                    air(CLAP, feet, Vec3.f_82478_, 1.0);
                } else if (b.loose()) {
                    air(POP, feet.m_82520_(0.0, 1.0, 0.0), Vec3.f_82478_, 0.8);
                }
                b.from = -1;
            }
        }
        if (b.volley >= 0) {
            boolean home = true;
            for (Leg leg : b.legs) {
                home &= leg != null && leg.stage == BeriKit.HOME && clock >= leg.born + leg.ticks;
            }
            if (home || clock >= b.volleyUntil) {
                b.volley = -1;
                java.util.Arrays.fill(b.legs, null);
            }
        }
        return b.from >= 0 || b.dodging() || b.volley >= 0;
    }

    /** Where the feet are {@code t} (0 to 1) of the way through the dodge. */
    private static Vec3 along(Body b, double t) {
        return b.out.m_82549_(b.to.m_82546_(b.out).m_82490_(t));
    }

    /** How far the first person's hand is out of the view (0: where it is, 1: gone, its ball with the others). */
    public static double handAway(float partial) {
        return wasAway + (away - wasAway) * partial;
    }

    // ------------------------------------------------------------------------------------------------------ the body

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void body(RenderPlayerEvent.Pre event) {
        if (BODIES.isEmpty()) {
            return;
        }
        Body b = BODIES.get(event.getEntity().m_19879_());
        if (b == null) {
            return;
        }
        if (b.loose() || b.dodging()) {
            event.setCanceled(true);
        } else if (b.armless() && event.getRenderer().m_7200_() instanceof PlayerModel<?> model) {
            model.f_102811_.f_104207_ = false;
            model.f_103375_.f_104207_ = false;
            model.f_102812_.f_104207_ = false;
            model.f_103374_.f_104207_ = false;
        }
    }

    // ------------------------------------------------------------------------------------------------------ drawing

    /** The faces of a ball as the game draws a body's: textured, lit, reddened when hurt. */
    private static final class Skin implements BodyBalls.Skin {
        VertexConsumer to;
        Matrix4f place;
        Matrix3f turn;
        int light;
        int overlay;

        @Override
        public void face(double[] xyz, double[] uv, double[] n) {
            for (int k = 0; k < 4; k++) {
                this.to.m_252986_(this.place, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2]).m_85950_(1.0F, 1.0F, 1.0F, 1.0F)
                    .m_7421_((float) uv[k * 2], (float) uv[k * 2 + 1]).m_86008_(this.overlay).m_85969_(this.light)
                    .m_252939_(this.turn, (float) n[k * 3], (float) n[k * 3 + 1], (float) n[k * 3 + 2]).m_5752_();
            }
        }
    }

    private static final Skin SKIN = new Skin();
    private static final double[] AT = new double[3];
    private static final double[] AXES = new double[9];
    /** The user being drawn: slim arms, whether through their own eyes. */
    private static boolean slim;
    private static boolean own;

    /** Ball {@code i}, {@code size} times as big as on the body, at {@link #AT} (relative to the eye) on {@link #AXES}. */
    private static void ball(int i, double size) {
        double far = Math.sqrt(AT[0] * AT[0] + AT[1] * AT[1] + AT[2] * AT[2]);
        double r = BodyBalls.radius(i) * size;
        if (own && (i == BodyBalls.HEAD || far < r + 0.3) || far < r) {
            return; // the eye is in it
        }
        int cells = BodyBalls.cells(far);
        BodyBalls.ball(SKIN, i, AT[0], AT[1], AT[2], r, AXES, cells, slim, false);
        if (far < 40.0) {
            BodyBalls.ball(SKIN, i, AT[0], AT[1], AT[2], r, AXES, cells, slim, true);
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        boolean solid = event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES;
        if (!solid && event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BODIES.isEmpty() && AIRS.isEmpty() && POPS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            if (solid) {
                balls(minecraft, level, event.getPoseStack(), cam, partial);
            } else {
                airs(minecraft, level, event.getPoseStack(), cam, partial);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "BeriFx.stage");
            clear();
        }
    }

    private static void balls(Minecraft minecraft, ClientLevel level, PoseStack pose, Vec3 cam, float partial) {
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        SKIN.place = pose.m_85850_().m_252922_();
        SKIN.turn = pose.m_85850_().m_252943_();
        double now = clock + partial;
        for (Map.Entry<Integer, Body> e : BODIES.entrySet()) {
            Body b = e.getValue();
            boolean apart = b.loose() || b.dodging();
            if (!apart && !b.armless() || !(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player) || player.m_20145_()) {
                continue;
            }
            Vec3 feet = player.m_20318_(partial);
            if (feet.m_82557_(cam) > FAR * FAR) {
                continue;
            }
            RenderType type = wear(minecraft, level, player, feet, buffers);
            double yaw = Math.toRadians(player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial);
            double fx = -Math.sin(yaw);
            double fz = Math.cos(yaw);
            if (apart) {
                for (int i = 0; i < BodyBalls.COUNT; i++) {
                    if (b.armless() && i >= BodyBalls.RIGHT_ARM && i < BodyBalls.RIGHT_ARM + BeriKit.BALLS && b.legs[i - BodyBalls.RIGHT_ARM] != null) {
                        continue; // it is out on its own
                    }
                    double roll;
                    double size;
                    if (b.loose()) {
                        loose(b, i, partial, cam);
                        roll = b.loose.rolled[i] + (b.loose.roll[i] - b.loose.rolled[i]) * partial;
                        if (own) {
                            double low = feet.f_82480_ - cam.f_82480_;
                            AT[1] = low + BodyBalls.lowered(AT[1] - low);
                        }
                        size = b.loose.sized + (b.loose.size - b.loose.sized) * partial;
                    } else {
                        double t = Math.min(1.0, (now - b.dodged) / b.dodge);
                        Vec3 way = b.to.m_82546_(b.out);
                        BodyBalls.dodge(i, t, way.f_82479_, way.f_82480_, way.f_82481_, fx, fz, player.m_19879_(), AT);
                        AT[0] += b.out.f_82479_ - cam.f_82479_;
                        AT[1] += b.out.f_82480_ - cam.f_82480_;
                        AT[2] += b.out.f_82481_ - cam.f_82481_;
                        roll = Math.PI * 2.0 * (way.f_82479_ * fx + way.f_82481_ * fz >= 0.0 ? t : -t);
                        size = BodyBalls.dodging(t);
                    }
                    if (i == BodyBalls.HEAD && b.loose()) {
                        // the face looks where they look
                        double head = Math.toRadians(player.f_20886_ + wrap(player.f_20885_ - player.f_20886_) * partial);
                        BodyBalls.axes(-Math.sin(head), Math.cos(head), Math.toRadians(player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial) + roll, 0.0, AXES);
                    } else {
                        BodyBalls.axes(fx, fz, roll, 0.0, AXES);
                    }
                    ball(i, size);
                }
            }
            if (b.armless()) {
                for (int k = 0; k < BeriKit.BALLS; k++) {
                    if (apart && b.legs[k] == null) {
                        continue;
                    }
                    double flown = arm(b, k, player, feet, fx, fz, partial, now);
                    Leg leg = b.legs[k];
                    double wx = leg == null ? fx : leg.way.f_82479_;
                    double wz = leg == null ? fz : leg.way.f_82481_;
                    double l = Math.hypot(wx, wz);
                    int i = BodyBalls.RIGHT_ARM + k;
                    BodyBalls.axes(l < 1.0E-4 ? fx : wx / l, l < 1.0E-4 ? fz : wz / l, flown / BodyBalls.radius(i) * 0.5, 0.0, AXES);
                    AT[0] -= cam.f_82479_;
                    AT[1] -= cam.f_82480_;
                    AT[2] -= cam.f_82481_;
                    ball(i, leg == null ? 1.0 : BodyBalls.shot(leg.stage, flown, Math.min(1.0, (now - leg.born) / leg.ticks)));
                }
            }
            buffers.m_109912_(type);
        }
        for (Popped p : POPS) {
            Body b = BODIES.get(p.user);
            if (b != null && (b.loose() || b.dodging()) || !(level.m_6815_(p.user) instanceof AbstractClientPlayer player) || player.m_20145_()) {
                continue;
            }
            Vec3 feet = player.m_20318_(partial);
            if (feet.m_82557_(cam) > FAR * FAR) {
                continue;
            }
            RenderType type = wear(minecraft, level, player, feet, buffers);
            if (!own) {
                double yaw = Math.toRadians(player.f_20883_);
                double out = 0.5 * Math.sin(Math.PI * Math.min(1.0, (now - p.born) / POP_OUT));
                BodyBalls.axes(-Math.sin(yaw), Math.cos(yaw), 0.0, 0.0, AXES);
                AT[0] = feet.f_82479_ + p.way.f_82479_ * out - cam.f_82479_;
                AT[1] = feet.f_82480_ + 1.16 - cam.f_82480_;
                AT[2] = feet.f_82481_ + p.way.f_82481_ * out - cam.f_82481_;
                ball(1, 1.1);
            }
            buffers.m_109912_(type);
        }
    }

    /** The skin, light and flash of {@code player} for what is drawn next. */
    private static RenderType wear(Minecraft minecraft, ClientLevel level, AbstractClientPlayer player, Vec3 feet, MultiBufferSource.BufferSource buffers) {
        RenderType type = RenderType.m_110458_(player.m_108560_());
        SKIN.to = buffers.m_6299_(type);
        SKIN.light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(feet.f_82479_, feet.f_82480_ + 1.0, feet.f_82481_));
        SKIN.overlay = FormHurt.of(player);
        slim = "slim".equals(player.m_108564_());
        own = player == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON;
        return type;
    }

    /** A loose ball's place now, relative to the eye, into {@link #AT}. */
    private static void loose(Body b, int i, float partial, Vec3 cam) {
        int p = i * 3;
        AT[0] = b.loose.was[p] + (b.loose.at[p] - b.loose.was[p]) * partial - cam.f_82479_;
        AT[1] = b.loose.was[p + 1] + (b.loose.at[p + 1] - b.loose.was[p + 1]) * partial - cam.f_82480_;
        AT[2] = b.loose.was[p + 2] + (b.loose.at[p + 2] - b.loose.was[p + 2]) * partial - cam.f_82481_;
    }

    /** Where the arms' ball {@code k} is now, in the world, into {@link #AT}; returns how far it has flown on this part of its way. */
    private static double arm(Body b, int k, AbstractClientPlayer player, Vec3 feet, double fx, double fz, float partial, double now) {
        int i = BodyBalls.RIGHT_ARM + k;
        Leg leg = b.legs[k];
        if (leg == null) {
            Vec3 look = player.m_20252_(partial);
            BodyBalls.aimed(i, fx, fz, look.f_82479_, look.f_82480_, look.f_82481_, AT, 0);
            AT[0] += feet.f_82479_;
            AT[1] += feet.f_82480_;
            AT[2] += feet.f_82481_;
            return 0.0;
        }
        double t = Math.min(1.0, (now - leg.born) / leg.ticks);
        if (leg.stage == BeriKit.HOME) {
            // home to where it hangs, wherever the user has gone meanwhile
            if (b.loose()) {
                loose(b, i, partial, Vec3.f_82478_);
            } else {
                BodyBalls.rest(i, fx, fz, AT, 0);
                AT[0] += feet.f_82479_;
                AT[1] += feet.f_82480_;
                AT[2] += feet.f_82481_;
            }
            AT[0] = leg.from.f_82479_ + (AT[0] - leg.from.f_82479_) * t;
            AT[1] = leg.from.f_82480_ + (AT[1] - leg.from.f_82480_) * t;
            AT[2] = leg.from.f_82481_ + (AT[2] - leg.from.f_82481_) * t;
        } else {
            AT[0] = leg.from.f_82479_ + leg.way.f_82479_ * t;
            AT[1] = leg.from.f_82480_ + leg.way.f_82480_ * t;
            AT[2] = leg.from.f_82481_ + leg.way.f_82481_ * t;
        }
        return leg.way.m_82553_() * t;
    }

    /** The air's faces, kept for the one sorted pass of effects. */
    private static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return;
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    private static final Writer SINK = new Writer();

    private static void airs(Minecraft minecraft, ClientLevel level, PoseStack pose, Vec3 cam, float partial) {
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        SINK.buffer = buffers.m_6299_(type);
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        double now = clock + partial;
        try {
            for (Air a : AIRS) {
                double x = a.at.f_82479_ - cam.f_82479_;
                double y = a.at.f_82480_ - cam.f_82480_;
                double z = a.at.f_82481_ - cam.f_82481_;
                if (x * x + y * y + z * z > FAR * FAR) {
                    continue;
                }
                double age = now - a.born;
                switch (a.kind) {
                    case KNOCK -> BerryArt.knock(SINK, x, y, z, a.way.f_82479_, a.way.f_82480_, a.way.f_82481_, a.size, age, a.seed);
                    case CLAP -> BerryArt.clap(SINK, x, y, z, age, a.seed);
                    default -> BerryArt.pop(SINK, x, y, z, a.size, age, a.seed);
                }
            }
            for (Map.Entry<Integer, Body> e : BODIES.entrySet()) {
                Body b = e.getValue();
                if (!b.armless() || !(level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player)) {
                    continue;
                }
                Vec3 feet = player.m_20318_(partial);
                double yaw = Math.toRadians(player.f_20883_);
                for (int k = 0; k < BeriKit.BALLS; k++) {
                    Leg leg = b.legs[k];
                    double l = leg == null ? 0.0 : leg.way.m_82553_();
                    if (l < 0.3 || now > leg.born + leg.ticks) {
                        continue;
                    }
                    double flown = arm(b, k, player, feet, -Math.sin(yaw), Math.cos(yaw), partial, now);
                    double x = AT[0] - cam.f_82479_;
                    double y = AT[1] - cam.f_82480_;
                    double z = AT[2] - cam.f_82481_;
                    if (x * x + y * y + z * z < FAR * FAR) {
                        BerryArt.rush(SINK, x, y, z, leg.way.f_82479_ / l, leg.way.f_82480_ / l, leg.way.f_82481_ / l,
                            BodyBalls.radius(BodyBalls.RIGHT_ARM + k) * BodyBalls.shot(leg.stage, flown, flown / l), flown,
                            leg.stage == BeriKit.HOME ? 0.5 : 1.0, now, k);
                    }
                }
            }
        } finally {
            buffers.m_109912_(type);
            SINK.buffer = null;
        }
    }

    private static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }

    static void clear() {
        BODIES.clear();
        AIRS.clear();
        POPS.clear();
        away = wasAway = 0.0;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
