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
package com.hexhaki.piece.client.fx;

import com.hexhaki.piece.air.AirMesh;
import com.hexhaki.piece.network.S2CWater;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.StyleMove;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.water.WaterMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 2.4.1: Six Powers' air in 3D, faster than particles (and the finger pistol's hardened-air bullet with Armament Haki). Cut air is a body
 * ({@link AirMesh}: a crescent, clear, its rim bright), a blow's shock a ring of air ({@link WaterMesh#ring} in {@link WaterMesh#AIR}),
 * alpha blended and laid back to front like the water, never additive:
 * <ul>
 *   <li>the Storm Leg: a crescent of air cut off the kick, tilted the way the leg swept, flying out fast and gone at its reach;</li>
 *   <li>the Air Blade: a big crescent racing out at {@link #BLADE_SPEED} blocks a tick (it was 2.2), two fainter after it;</li>
 *   <li>every other blow (the finger pistols, the palms, Shave's): a ring of air bursting off where it struck, opening fast;</li>
 *   <li>the finger pistol with Armament Haki: a black, glossy bullet of hardened air shot from the finger
 *   ({@link S2CWater#AIR_SHOT}, {@link S2CWater#AIR_HIT}), a ring of air off the finger.</li>
 * </ul>
 * The air's streaks fly faster than before ({@link #STREAK_SPEED}), drawn as 3D ribbons in the same pass ({@link Streak}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AirFx {
    static final Random RANDOM = new Random();
    /** How fast the Air Blade's crescent races out (blocks a tick), and the air's streaks (times as fast as they were). */
    public static final double BLADE_SPEED = 4.5;
    public static final double STREAK_SPEED = 1.8;
    private static final List<Cut> CUTS = new ArrayList<>();
    private static final List<Burst> RINGS = new ArrayList<>();
    private static final Map<Integer, Shot> SHOTS = new HashMap<>();
    private static final List<Streak> STREAKS = new ArrayList<>();
    /** How much of its speed a streak of air keeps each tick. */
    static final double DRAG = 0.8;

    /** A streak of air torn off a blow, drawn in 3D: where it started, its speed (blocks a tick), when, how long, its length and width. */
    record Streak(Vec3 from, Vec3 velocity, long start, double life, double length, double width) {
    }

    /** A crescent flying: from, the way, its tips' line, radius, speed, how long it lasts, when (game ticks), how strong. */
    record Cut(Vec3 from, Vec3 dir, double[] across, double radius, double speed, double life, long start, double strength) {
    }

    /** A ring of air opening where a blow struck. */
    record Burst(Vec3 at, Vec3 dir, double from, double to, double life, long start) {
    }

    static final class Shot {
        Vec3 at;
        Vec3 last;
        final Vec3 velocity;
        /** 6.0.2: a bullet of air alone (Flying Finger Pistol: Plectrum's without Haki), drawn clear. */
        final boolean plain;
        int age;

        Shot(Vec3 at, Vec3 velocity, boolean plain) {
            this.at = at;
            this.last = at;
            this.velocity = velocity;
            this.plain = plain;
        }
    }

    private AirFx() {
    }

    static double r(double spread) {
        return (RANDOM.nextDouble() - 0.5) * 2.0 * spread;
    }

    static long now() {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? 0L : level.m_46467_();
    }

    /** 6.0.2: which blow of its move each user threw last: {move ordinal, blow, clock} (the server sends one swing a blow, in order). */
    private static final Map<Integer, long[]> BLOWS = new HashMap<>();

    /**
     * Where blow {@code blow} of {@code move} strikes, in the world: the striking hand's or foot's end on the clip at the blow's tick (the
     * rig, x to the user's left and z ahead), turned to {@code facing} and set on {@code feet}; null if the move has no such blow.
     */
    static Vec3 tip(StyleMove move, int blow, Vec3 feet, Vec3 facing) {
        Hit[] hits = move.hits();
        if (blow < 0 || blow >= hits.length) {
            return null;
        }
        StyleShow.Strike[] strikes = StyleShow.strikes(move, com.hexhaki.piece.client.npc.StylePoser::sample);
        if (blow >= strikes.length) {
            return null;
        }
        float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample(move.animation(), hits[blow].tick());
        if (pose == null) {
            return null;
        }
        double[] end = StyleRig.limb(pose, strikes[blow].limb(), 0.0, 1.0, 0.0);
        double fx = facing.f_82479_;
        double fz = facing.f_82481_;
        return feet.m_82520_(end[0] * fz + end[2] * fx, end[1], end[2] * fz - end[0] * fx);
    }

    /**
     * A Six Powers blow thrown by {@code user} (its weight, {@code round}: all round), at the very hand or foot that throws it: a finger
     * pistol or a fist is a cone of air punched out ahead of it (two rings, the near one wider) and fast streaks; Storm Leg's kick cuts a
     * small blade of air off the foot that flies on (client/sixpowers/SixFx, as the charged one's); a blow all round, a ring round the
     * body.
     */
    public static void swing(int user, StyleMove move, Vec3 feet, Vec3 facing, double height, int weight, boolean round) {
        long clock = now();
        long[] last = BLOWS.get(user);
        int blow = last != null && last[0] == move.ordinal() && clock - last[2] <= move.duration() ? (int) last[1] + 1 : 0;
        BLOWS.put(user, new long[] {move.ordinal(), blow, clock});
        if (BLOWS.size() > 64) {
            BLOWS.clear();
        }
        Vec3 at = null;
        try {
            at = tip(move, blow, feet, facing);
        } catch (RuntimeException failure) {
            at = null; // a clip missing on this side: the blow's air is drawn where a blow lands
        }
        Vec3 point = at != null ? at : feet.m_82549_(facing.m_82490_(1.2)).m_82520_(0.0, height, 0.0);
        double[] side = {-facing.f_82481_, 0.0, facing.f_82479_};
        if (move == StyleMove.SP_STORM) {
            com.hexhaki.piece.client.sixpowers.SixFx.small(point, facing, STORM_WIDTH, STORM_FLIGHT);
        } else if (!round) {
            RINGS.add(new Burst(point.m_82549_(facing.m_82490_(0.1)), facing, 0.08, 0.5 + 0.2 * weight, 4.0, clock));
            RINGS.add(new Burst(point.m_82549_(facing.m_82490_(0.45)), facing, 0.04, 0.3 + 0.12 * weight, 3.0, clock));
        } else {
            RINGS.add(new Burst(feet.m_82520_(0.0, height, 0.0), new Vec3(0, 1, 0), 0.6, 3.2 + 0.4 * weight, 6.0, clock));
        }
        Vec3 sideways = new Vec3(side[0], 0.0, side[2]);
        int n = PieceFx.count(6 + weight * 3);
        for (int i = 0; i < n; i++) {
            Vec3 velocity = facing.m_82490_((0.5 + RANDOM.nextDouble() * 0.45) * STREAK_SPEED).m_82549_(sideways.m_82490_(r(0.15)))
                .m_82520_(0, r(0.1) + 0.02, 0);
            streak(point.m_82520_(r(0.15), r(0.15), r(0.15)), velocity, 3 + RANDOM.nextInt(2), 0.42, 0.04);
        }
    }

    /** 6.0.2: the close Storm Leg's blade: how wide (blocks) and how many ticks it flies (its blow's reach, 5 blocks, at Rankyaku.SPEED). */
    static final double STORM_WIDTH = 1.7;
    static final int STORM_FLIGHT = 3;

    /** A streak of air from {@code at} at {@code velocity}, {@code life} ticks (at most 96 at once, the oldest given way). */
    static void streak(Vec3 at, Vec3 velocity, int life, double length, double width) {
        if (STREAKS.size() >= 96) {
            STREAKS.remove(0);
        }
        STREAKS.add(new Streak(at, velocity, now(), life, length, width));
    }

    /** The Air Blade fired from {@code from} to {@code to}: a big crescent racing out, two fainter after it; at its end, a ring and dust. */
    public static void blade(Vec3 from, Vec3 to) {
        Vec3 path = to.m_82546_(from);
        double distance = Math.max(0.5, path.m_82553_());
        Vec3 dir = path.m_82490_(1.0 / distance);
        double[] side = {-dir.f_82481_, 0.0, dir.f_82479_};
        double[] across = AirMesh.tilted(new double[] {dir.f_82479_, dir.f_82480_, dir.f_82481_}, side, 35);
        double life = distance / BLADE_SPEED;
        long now = now();
        Vec3 start = from.m_82549_(dir.m_82490_(1.2));
        CUTS.add(new Cut(start, dir, across, 1.6, BLADE_SPEED, life, now, 1.0));
        CUTS.add(new Cut(start, dir, across, 1.45, BLADE_SPEED, life, now + 1, 0.45));
        CUTS.add(new Cut(start, dir, across, 1.3, BLADE_SPEED, life, now + 2, 0.22));
        PieceFx.later((int) Math.ceil(life), () -> {
            RINGS.add(new Burst(to, dir, 0.3, 2.6, 6.0, now()));
            int n = PieceFx.count(10);
            for (int i = 0; i < n; i++) {
                PieceFx.at(PieceFx.PUFF, false, 14 + RANDOM.nextInt(8), to.m_82520_(r(0.6), -0.4 + r(0.3), r(0.6)))
                    .velocity(new Vec3(r(0.15), 0.04, r(0.15))).colors(0xA0E4DED4, 0x00C8C0B4).size(0.4, 1.2).drag(0.88).spawn();
            }
        });
    }

    public static void accept(S2CWater message) {
        Vec3 at = new Vec3(message.x(), message.y(), message.z());
        Vec3 dir = new Vec3(message.dx(), message.dy(), message.dz());
        if (message.kind() == S2CWater.AIR_SHOT) {
            SHOTS.put(message.id(), new Shot(at, dir, message.index() == 1));
            Vec3 unit = dir.m_82556_() < 1.0E-9 ? new Vec3(0, 0, 1) : dir.m_82541_();
            RINGS.add(new Burst(at, unit, 0.06, 0.45, 4.0, now()));
        } else if (message.kind() == S2CWater.AIR_HIT) {
            SHOTS.remove(message.id());
            Vec3 unit = dir.m_82556_() < 1.0E-9 ? new Vec3(0, 0, 1) : dir.m_82541_();
            RINGS.add(new Burst(at, unit, 0.1, 0.9, 5.0, now()));
            int n = PieceFx.count(6);
            for (int i = 0; i < n; i++) {
                streak(at, new Vec3(r(1), r(1), r(1)).m_82541_().m_82490_(0.4), 4, 0.3, 0.04);
            }
        }
    }

    @SubscribeEvent
    public static void airTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        long now = now();
        CUTS.removeIf(cut -> now - cut.start() > cut.life() + 1);
        RINGS.removeIf(ring -> now - ring.start() > ring.life());
        STREAKS.removeIf(streak -> now - streak.start() > streak.life());
        for (Iterator<Shot> it = SHOTS.values().iterator(); it.hasNext(); ) {
            Shot shot = it.next();
            shot.age++;
            if (shot.age > 12) {
                it.remove();
                continue;
            }
            shot.last = shot.at;
            shot.at = shot.at.m_82549_(shot.velocity);
        }
    }

    @SubscribeEvent
    public static void airStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CUTS.isEmpty() && RINGS.isEmpty() && SHOTS.isEmpty()
            && STREAKS.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        try {
            draw(event.getPoseStack(), event.getCamera().m_90583_(), level, event.getPartialTick());
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "AirFx.airStage");
            clear(); // air never stops the game
        }
    }

    static void draw(PoseStack pose, Vec3 cam, ClientLevel level, float partial) {
        double now = level.m_46467_() + (double) partial;
        double day = Math.max(0.0, Math.min(1.0, level.m_104805_(partial)));
        float light = (float) (0.4 + 0.6 * day);
        Matrix4f matrix = pose.m_85850_().m_252922_();
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        VertexConsumer buffer = buffers.m_6299_(type);
        WaterMesh.Sink sink = (xyz, argb) -> {
            for (int k = 0; k < 4; k++) {
                int v = Math.min(k, 2);
                int c = argb[v];
                float x = (float) xyz[v * 3];
                float y = (float) xyz[v * 3 + 1];
                float z = (float) xyz[v * 3 + 2];
                float r = ((c >>> 16) & 255) / 255.0F * light;
                float g = ((c >>> 8) & 255) / 255.0F * light;
                float bl = (c & 255) / 255.0F * light;
                float al = ((c >>> 24) & 255) / 255.0F;
                if (!Glow.vertex(matrix, x, y, z, r, g, bl, al)) { // kept for the one sorted effect pass
                    buffer.m_252986_(matrix, x, y, z).m_85950_(r, g, bl, al).m_5752_();
                }
            }
        };
        for (Burst ring : RINGS) {
            double t = (now - ring.start()) / ring.life();
            if (t < 0 || t > 1) {
                continue;
            }
            double open = ring.from() + (ring.to() - ring.from()) * (1.0 - (1.0 - t) * (1.0 - t));
            Vec3 at = ring.at().m_82546_(cam);
            WaterMesh.ring(new WaterMesh.Ring(at.f_82479_, at.f_82480_, at.f_82481_, new double[] {ring.dir().f_82479_, ring.dir().f_82480_,
                ring.dir().f_82481_}, open, Math.max(0.02, open * 0.13 * (1.0 - t)), 0.0, now, 0, 1.0 - t), 28, 6, WaterMesh.AIR, sink);
        }
        for (Cut cut : CUTS) {
            double age = now - cut.start();
            if (age < 0 || age > cut.life()) {
                continue;
            }
            double fade = age < cut.life() - 1 ? 1.0 : Math.max(0.0, cut.life() - age);
            Vec3 at = cut.from().m_82549_(cut.dir().m_82490_(age * cut.speed())).m_82546_(cam);
            double grow = Math.min(1.0, 0.6 + age * 0.4);
            AirMesh.crescent(new AirMesh.Crescent(at.f_82479_, at.f_82480_, at.f_82481_, new double[] {cut.dir().f_82479_, cut.dir().f_82480_,
                cut.dir().f_82481_}, cut.across(), cut.radius() * grow, Math.toRadians(70), 0.11 * cut.radius() / 1.6, 0.3 * cut.radius() / 1.6,
                cut.strength() * fade), 24, 8, sink);
        }
        // the streaks of air, 3D ribbons that slow as they fly and fade
        com.hexhaki.piece.dragon.FireMesh.Sink lines = (xyz, argb) -> {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                float x = (float) xyz[k * 3];
                float y = (float) xyz[k * 3 + 1];
                float z = (float) xyz[k * 3 + 2];
                float r = ((c >>> 16) & 255) / 255.0F * light;
                float g = ((c >>> 8) & 255) / 255.0F * light;
                float bl = (c & 255) / 255.0F * light;
                float al = ((c >>> 24) & 255) / 255.0F;
                if (!Glow.vertex(matrix, x, y, z, r, g, bl, al)) { // kept for the one sorted effect pass
                    buffer.m_252986_(matrix, x, y, z).m_85950_(r, g, bl, al).m_5752_();
                }
            }
        };
        for (Streak streak : STREAKS) {
            double age = now - streak.start();
            if (age < 0 || age > streak.life()) {
                continue;
            }
            double gone = (1.0 - Math.pow(DRAG, age)) / (1.0 - DRAG);
            double keep = Math.pow(DRAG, age);
            Vec3 v = streak.velocity();
            Vec3 at = streak.from().m_82549_(v.m_82490_(gone)).m_82546_(cam);
            com.hexhaki.piece.dragon.FireMesh.streak(lines, at.f_82479_, at.f_82480_, at.f_82481_, v.f_82479_ * keep, v.f_82480_ * keep,
                v.f_82481_ * keep, streak.length(), streak.width(), 0xFFFFFF, 0.75 * (1.0 - age / streak.life()));
        }
        for (Shot shot : SHOTS.values()) {
            Vec3 at = shot.last.m_82549_(shot.at.m_82546_(shot.last).m_82490_(partial)).m_82546_(cam);
            WaterMesh.body(new WaterMesh.Body(at.f_82479_, at.f_82480_, at.f_82481_, shot.plain ? 0.11 : 0.09,
                new double[] {shot.velocity.f_82479_, shot.velocity.f_82480_, shot.velocity.f_82481_}, 3.0, 0.0, now, 7, 1.0), 6, 12,
                shot.plain ? WaterMesh.AIR : WaterMesh.HAKI, sink);
        }
        buffers.m_109912_(type);
    }

    static void clear() {
        CUTS.clear();
        RINGS.clear();
        SHOTS.clear();
        STREAKS.clear();
        BLOWS.clear();
    }

    @SubscribeEvent
    public static void airLoggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
