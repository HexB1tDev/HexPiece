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
package com.hexhaki.piece.client.lesser;

import com.hexhaki.piece.lesser.LimbArt;
import com.hexhaki.piece.lesser.Limbs;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BaneKit;
import com.hexhaki.piece.server.ShariKit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.8.6 (the owner: "the wheel wheel fruit looks horrible and needs all moves redone and improved, the spring spring fruit is not even
 * turning the legs into springs"): the limbs the Bane Bane and Shari Shari fruits become, on every client, in place of the body's own
 * (their parts hidden on the player's model before it is drawn, lesser/LimbArt's steel and rubber drawn where they were, in the same
 * frame as the body):
 * <ul>
 *   <li>the Bane Bane's spring legs (Spring Jump, Spring Hopper, Spring Cannon: server/BaneKit {@link BaneKit#SPRINGS}): a real
 *       spring (lesser/Limbs.spring), squeezed as the body coils, stretched in the air, squashed by a landing and bouncing back; the
 *       body let down onto them as they squeeze; in the Spring Cannon's flight the whole body turned head first along its way;</li>
 *   <li>its spring arm (Spring Punch, {@link BaneKit#SPRING_ARM}): the right arm a coil shot out to the foe with a leather fist and
 *       drawn back;</li>
 *   <li>the Shari Shari's wheels ({@link ShariKit#WHEELS}): each leg a treaded wheel on a strut (Wheel Drive), rolling as far round as
 *       the body rolls; the right arm a whirling wheel (Wheel Strike); the whole body one great rolling wheel (Wheel Charge).</li>
 * </ul>
 * Not while asleep, riding, swimming or gliding (the body's own limbs then). The game's crouch pose is cleared while they are out (as
 * client/fx/StandUp clears it for the fruits' moves).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LesserLimbs {
    private static long clock;

    /** One body's limbs: what is out until when, and the spring's and wheels' state. */
    static final class Limb {
        long springsUntil = -1;
        /** Whether the springs go back to legs once the body has landed (the Spring Jump's and the Spring Cannon's). */
        boolean untilLanded;
        long landedAt = -1;
        boolean flown;
        long coilUntil = -1;
        long flightFrom = -1;
        long flightUntil = -1;
        final float[] flightWay = new float[3];
        final double[] spring = {Limbs.REST, 0.0};
        double lastLength = Limbs.REST;
        boolean grounded = true;
        double lastY = Double.NaN;
        double fall;
        long armFrom = -1;
        int armTicks;
        final float[] armWay = new float[3];
        double armLength;
        long wheelsUntil = -1;
        long wheelsFrom = -1;
        int wheelMode;
        double angle;
        double lastAngle;
        double lastX = Double.NaN;
        double lastZ = Double.NaN;
        double rate;
    }

    /** What was done to the pose stack before the body was drawn, undone after it. */
    record Applied(double raise, double drop, float yaw, float way, float pitch) {
    }

    private static final Map<Integer, Limb> LIMBS = new HashMap<>();
    private static final Map<Integer, Applied> APPLIED = new HashMap<>();
    private static final LesserFx.Writer SINK = new LesserFx.Writer();
    /** The Spring Cannon's lean in flight (degrees, head first), and how many ticks it takes to tip into it. */
    static final float FLIGHT_LEAN = 80.0F;
    static final double FLIGHT_TIP = 3.0;
    /** The Wheel Strike's arm: out over this many ticks, back over the same at its end. */
    static final double STRIKE_OUT = 2.0;
    /** How long the springs stay after a Spring Jump's or a Spring Cannon's landing (the squash and the bounce back). */
    static final int SETTLE = 12;

    private LesserLimbs() {
    }

    static Limb limb(int id) {
        return LIMBS.computeIfAbsent(id, k -> new Limb());
    }

    /** One of server/BaneKit's or server/ShariKit's limb messages. */
    public static void accept(S2CUoFx m) {
        Limb l = limb(m.user());
        switch (m.kind()) {
            case BaneKit.SPRINGS -> {
                if (m.ticks() <= 0) {
                    // the flight stopped short (a foe or a wall): the body tips back up, the springs stay for the landing
                    l.flightUntil = Math.min(l.flightUntil, clock);
                    return;
                }
                if (clock >= l.springsUntil) {
                    l.spring[0] = Limbs.REST;
                    l.spring[1] = 0.0;
                    l.lastLength = Limbs.REST;
                }
                l.springsUntil = Math.max(l.springsUntil, clock + m.ticks());
                l.coilUntil = m.bx() > 0.0F ? clock + Math.round(m.bx()) : -1;
                l.untilLanded = m.bz() > 0.0F;
                l.flown = false;
                l.landedAt = -1;
                if (m.by() > 0.0F) {
                    l.flightFrom = clock + Math.round(m.bx());
                    l.flightUntil = l.flightFrom + Math.round(m.by());
                    l.flightWay[0] = m.ax();
                    l.flightWay[1] = m.ay();
                    l.flightWay[2] = m.az();
                } else {
                    l.flightFrom = -1;
                }
            }
            case BaneKit.SPRING_ARM -> {
                l.armFrom = clock;
                l.armTicks = Math.max(4, m.ticks());
                l.armWay[0] = m.ax();
                l.armWay[1] = m.ay();
                l.armWay[2] = m.az();
                l.armLength = m.size();
            }
            case ShariKit.WHEELS -> {
                l.wheelsFrom = clock;
                l.wheelsUntil = clock + m.ticks();
                l.wheelMode = Math.round(m.bx());
            }
            default -> {
            }
        }
    }

    static boolean springs(Limb l, double now) {
        return now < l.springsUntil;
    }

    static boolean springArm(Limb l, double now) {
        return l.armFrom >= 0 && now < l.armFrom + l.armTicks;
    }

    static boolean wheels(Limb l, double now, int mode) {
        return l.wheelMode == mode && now < l.wheelsUntil;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            LIMBS.clear();
            APPLIED.clear();
            return;
        }
        if (minecraft.m_91104_()) {
            return;
        }
        clock++;
        if (LIMBS.isEmpty()) {
            return;
        }
        LIMBS.entrySet().removeIf(e -> {
            Limb l = e.getValue();
            Entity body = level.m_6815_(e.getKey());
            boolean done = clock > l.springsUntil + 1 && (l.armFrom < 0 || clock > l.armFrom + l.armTicks + 1) && clock > l.wheelsUntil + 1;
            if (done || !(body instanceof AbstractClientPlayer player)) {
                return true;
            }
            step(l, player);
            return false;
        });
    }

    /** A tick of a body's limbs: the spring pulled toward its length, a landing's squash, the wheels rolled. */
    static void step(Limb l, AbstractClientPlayer player) {
        double y = player.m_20186_();
        boolean grounded = player.m_20096_();
        if (!Double.isNaN(l.lastY)) {
            l.fall = l.lastY - y;
        }
        l.lastY = y;
        l.lastLength = l.spring[0];
        if (springs(l, clock)) {
            double target = clock < l.coilUntil ? Limbs.COILED : grounded ? Limbs.REST : Limbs.STRETCHED;
            if (grounded && !l.grounded) {
                Limbs.land(l.spring, l.fall);
                if (l.flown) {
                    l.landedAt = clock;
                }
            }
            if (!grounded) {
                l.flown = true;
            }
            Limbs.spring(l.spring, target);
            if (l.untilLanded && l.landedAt >= 0 && clock >= l.landedAt + SETTLE) {
                l.springsUntil = clock; // landed and bounced back: legs again
            }
        } else {
            l.spring[0] = Limbs.REST;
            l.spring[1] = 0.0;
        }
        l.grounded = grounded;
        // the wheels: as far round as the body rolled the way it faces (the arm's whirls on its own)
        double x = player.m_20185_();
        double z = player.m_20189_();
        l.lastAngle = l.angle;
        if (!Double.isNaN(l.lastX)) {
            double a = Math.toRadians(player.f_20883_);
            double ahead = (x - l.lastX) * -Math.sin(a) + (z - l.lastZ) * Math.cos(a);
            double radius = l.wheelMode == 2 ? Limbs.BALL_WHEEL : Limbs.LEG_WHEEL;
            l.angle = l.wheelMode == 1 ? l.angle + 1.4 : Limbs.roll(l.angle, ahead, radius);
        }
        l.rate = l.angle - l.lastAngle;
        l.lastX = x;
        l.lastZ = z;
    }

    /** Whether the body's own limbs stay as they are now: asleep, riding, swimming, gliding or a spectator. */
    static boolean own(AbstractClientPlayer player) {
        return player.m_5803_() || player.m_20159_() || player.m_6067_() || player.m_21255_() || player.m_5833_();
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void before(RenderPlayerEvent.Pre event) {
        if (LIMBS.isEmpty() || !(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        Limb l = LIMBS.get(player.m_19879_());
        if (l == null || own(player) || !(event.getRenderer().m_7200_() instanceof PlayerModel<?> model)) {
            return;
        }
        float partial = event.getPartialTick();
        double now = clock + partial;
        boolean springLegs = springs(l, now);
        boolean wheelLegs = wheels(l, now, 0);
        boolean arm = springArm(l, now) || wheels(l, now, 1);
        boolean ball = wheels(l, now, 2);
        if (!springLegs && !wheelLegs && !arm && !ball) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource buffers = event.getMultiBufferSource();
        LimbArt.light = light(event.getPackedLight(), player);
        float yaw = player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial;
        if (ball) {
            // the whole body one great wheel: the body not drawn, the wheel rolling where it is
            begin(pose, buffers);
            try {
                double a = Math.toRadians(yaw);
                double[] f = {-Math.sin(a), 0.0, Math.cos(a)};
                double[] r = {-Math.cos(a), 0.0, -Math.sin(a)};
                double angle = l.lastAngle + (l.angle - l.lastAngle) * partial;
                double grow = Math.min(1.0, (now - l.wheelsFrom) / 3.0);
                double radius = Limbs.BALL_WHEEL * (0.4 + 0.6 * grow);
                LimbArt.wheel(SINK, 0.0, radius, 0.0, r, f, radius, 0.55 * (0.4 + 0.6 * grow), angle, Limbs.blur(l.rate));
            } finally {
                SINK.buffer = null;
            }
            event.setCanceled(true);
            return;
        }
        if (springLegs || wheelLegs) {
            model.f_102813_.f_104207_ = false;
            model.f_102814_.f_104207_ = false;
            model.f_103377_.f_104207_ = false;
            model.f_103376_.f_104207_ = false;
        }
        if (arm) {
            model.f_102811_.f_104207_ = false;
            model.f_103375_.f_104207_ = false;
        }
        double raise = 0.0;
        if (model.f_102817_) {
            model.f_102817_ = false;
            raise = 0.125;
        }
        double length = l.lastLength + (l.spring[0] - l.lastLength) * partial;
        double drop = springLegs ? Limbs.drop(length, player.m_20096_()) : 0.0;
        float pitch = springLegs ? flightLean(l, now) : 0.0F;
        float way = pitch != 0.0F ? flightYaw(l, yaw) : yaw;
        pose.m_85837_(0.0, raise - drop, 0.0);
        if (pitch != 0.0F) {
            lean(pose, way, pitch);
        }
        APPLIED.put(player.m_19879_(), new Applied(raise, drop, yaw, way, pitch));
    }

    /**
     * How far the body leans head first in the Spring Cannon's flight now (degrees): tipped in, held, tipped back up; as far as its way
     * is from straight up (a shot straight up stays upright), at most {@link #FLIGHT_LEAN}.
     */
    static float flightLean(Limb l, double now) {
        if (l.flightFrom < 0 || now < l.flightFrom || now > l.flightUntil + FLIGHT_TIP) {
            return 0.0F;
        }
        double in = Math.min(1.0, (now - l.flightFrom) / FLIGHT_TIP);
        double out = Math.min(1.0, Math.max(0.0, (l.flightUntil + FLIGHT_TIP - now) / FLIGHT_TIP));
        double flat = Math.hypot(l.flightWay[0], l.flightWay[2]);
        double fromUp = Math.toDegrees(Math.atan2(flat, l.flightWay[1]));
        return (float) (Math.min(FLIGHT_LEAN, fromUp) * Math.min(in, out));
    }

    /** The way (yaw, degrees) the Spring Cannon flies, or {@code yaw} when it flies straight up or down. */
    static float flightYaw(Limb l, float yaw) {
        double x = l.flightWay[0];
        double z = l.flightWay[2];
        return x * x + z * z < 1.0E-6 ? yaw : (float) Math.toDegrees(Math.atan2(-x, z));
    }

    /** Turns the body about its middle by {@code pitch} degrees forward (its head toward the way it faces). */
    static void lean(PoseStack pose, float yaw, float pitch) {
        pose.m_85837_(0.0, 0.9, 0.0);
        pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));
        pose.m_252781_(Axis.f_252529_.m_252977_(pitch));
        pose.m_252781_(Axis.f_252436_.m_252977_(yaw));
        pose.m_85837_(0.0, -0.9, 0.0);
    }

    static void unlean(PoseStack pose, float yaw, float pitch) {
        pose.m_85837_(0.0, 0.9, 0.0);
        pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));
        pose.m_252781_(Axis.f_252529_.m_252977_(-pitch));
        pose.m_252781_(Axis.f_252436_.m_252977_(yaw));
        pose.m_85837_(0.0, -0.9, 0.0);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void after(RenderPlayerEvent.Post event) {
        if (APPLIED.isEmpty()) {
            return;
        }
        Applied applied = APPLIED.remove(event.getEntity().m_19879_());
        if (applied == null || !(event.getEntity() instanceof AbstractClientPlayer player)) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        Limb l = LIMBS.get(player.m_19879_());
        if (l != null) {
            begin(pose, event.getMultiBufferSource());
            try {
                draw(l, player, event.getPartialTick(), applied);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a spring or a wheel could not be drawn", failure);
            } finally {
                SINK.buffer = null;
            }
        }
        if (applied.pitch() != 0.0F) {
            unlean(pose, applied.way(), applied.pitch());
        }
        pose.m_85837_(0.0, applied.drop() - applied.raise(), 0.0);
    }

    static void begin(PoseStack pose, MultiBufferSource buffers) {
        SINK.matrix = pose.m_85850_().m_252922_();
        SINK.buffer = buffers.m_6299_(RenderType.m_269166_());
    }

    /** The limbs, in the body's frame as it is drawn (its feet the origin, lowered and leaned as the body is). */
    static void draw(Limb l, AbstractClientPlayer player, float partial, Applied applied) {
        double now = clock + partial;
        double a = Math.toRadians(applied.yaw());
        double[] f = {-Math.sin(a), 0.0, Math.cos(a)};
        double[] r = {-Math.cos(a), 0.0, -Math.sin(a)};
        double[] u = {0.0, 1.0, 0.0};
        // the pose is already lowered (and leaned) as the body is: the hips and shoulders where the body has them
        double hip = Limbs.HIP;
        if (springs(l, now)) {
            double length = l.lastLength + (l.spring[0] - l.lastLength) * partial;
            for (int side = -1; side <= 1; side += 2) {
                LimbArt.springLeg(SINK, r[0] * Limbs.HIP_X * side, hip, r[2] * Limbs.HIP_X * side, r, u, f, length);
            }
        }
        double angle = l.lastAngle + (l.angle - l.lastAngle) * partial;
        if (wheels(l, now, 0)) {
            double radius = Limbs.LEG_WHEEL;
            double blur = Limbs.blur(l.rate);
            for (int side = -1; side <= 1; side += 2) {
                double[] out = {r[0] * side, 0.0, r[2] * side};
                double wx = r[0] * Limbs.WHEEL_X * side;
                double wz = r[2] * Limbs.WHEEL_X * side;
                LimbArt.wheel(SINK, wx, radius, wz, r, f, radius, Limbs.WHEEL_WIDTH, angle + side * 0.4, blur);
                LimbArt.strut(SINK, r[0] * Limbs.HIP_X * side, hip, r[2] * Limbs.HIP_X * side, wx + out[0] * 0.1, radius, wz + out[2] * 0.1,
                    out);
            }
        }
        double shoulder = Limbs.SHOULDER;
        double sx = r[0] * Limbs.SHOULDER_X; // the right shoulder
        double sz = r[2] * Limbs.SHOULDER_X;
        if (springArm(l, now)) {
            // out over the first 3 ticks, held, drawn back over the last 3
            double age = now - l.armFrom;
            double out = Math.min(1.0, age / 3.0) * Math.min(1.0, Math.max(0.0, (l.armTicks - age) / 3.0));
            double[] w = unit(l.armWay);
            double[] up = across(w);
            LimbArt.springArm(SINK, sx, shoulder - 0.05, sz, w, up, Math.max(0.15, l.armLength * easeOut(out)), age * 0.4);
        }
        if (wheels(l, now, 1)) {
            double age = now - l.wheelsFrom;
            double left = l.wheelsUntil - now;
            double out = Math.min(1.0, age / STRIKE_OUT) * Math.min(1.0, Math.max(0.0, left / STRIKE_OUT));
            double reach = 0.15 + 0.4 * easeOut(out);
            double radius = Limbs.ARM_WHEEL * (0.5 + 0.5 * out);
            double cx = sx + f[0] * reach;
            double cz = sz + f[2] * reach;
            double cy = shoulder - 0.12;
            LimbArt.strut(SINK, sx, shoulder, sz, cx, cy, cz, r);
            LimbArt.wheel(SINK, cx - r[0] * 0.08, cy, cz - r[2] * 0.08, r, f, radius, 0.13, angle, 1.0);
        }
    }

    static double easeOut(double t) {
        double k = 1.0 - Math.max(0.0, Math.min(1.0, t));
        return 1.0 - k * k * k;
    }

    static double[] unit(float[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return l < 1.0E-6 ? new double[] {0.0, 0.0, 1.0} : new double[] {v[0] / l, v[1] / l, v[2] / l};
    }

    /** A way square to {@code w}, as near up as it can be. */
    static double[] across(double[] w) {
        double d = w[1];
        double x = -d * w[0];
        double y = 1.0 - d * w[1];
        double z = -d * w[2];
        double l = Math.sqrt(x * x + y * y + z * z);
        return l < 1.0E-6 ? new double[] {1.0, 0.0, 0.0} : new double[] {x / l, y / l, z / l};
    }

    /** The world's light on the body (0.3 to 1) from the light the game draws it in. */
    static double light(int packed, AbstractClientPlayer player) {
        double block = (packed >> 4 & 15) / 15.0;
        double sky = (packed >> 20 & 15) / 15.0;
        if (player.m_9236_() instanceof ClientLevel level) {
            sky *= Math.max(0.2, Math.min(1.0, level.m_104805_(1.0F)));
        }
        return 0.3 + 0.7 * Math.max(block, sky);
    }

    private static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        LIMBS.clear();
        APPLIED.clear();
    }
}
