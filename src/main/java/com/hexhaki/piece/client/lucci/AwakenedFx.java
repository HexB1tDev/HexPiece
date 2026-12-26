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
package com.hexhaki.piece.client.lucci;

import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lucci.AwakenedArt;
import com.hexhaki.piece.lucci.AwakenedRules;
import com.hexhaki.piece.lucci.DemiseArt;
import com.hexhaki.piece.lucci.DemiseScene;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.AwakenedMoves;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The awakened leopard's own kit on every client (server/AwakenedMoves sends it, S2CUoFx 793 to 796; lucci/FangArt draws it, lucci/DemiseArt Heaven's Demise): the
 * moves' effects, Sonic Kick's bolt in flight, and the two cutscenes. In a cutscene the limbs' places are kept every tick off the form
 * as client/lucci/LucciFx draws it, so the Sky Walk's trails of light, its rings on the air, the gold crown at the top of the sky, the
 * flame gathered on the raised hands and the dive's pillar all follow HexB1tDev's own clip. One's own cutscene is filmed in the third
 * person by a camera of its own (keyed shots, smoothly joined, eased in from and back out to one's own camera), the body held still.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AwakenedFx {
    /** The client's own effects (besides the server's {@link AwakenedMoves} ones): a Sky Walk's step on the air. */
    static final int STEP = 100;
    /** A thrown body meeting a wall, outside Heaven's Demise. */
    static final int CRASH = 101;
    /** The limbs kept for the trails: the hands, the feet, the hips. */
    static final String[] LIMBS = {"hand_r", "hand_l", "foot_r", "foot_l", "hips"};
    static final int TRAIL = 8;
    static final int MOST = 96;

    /** One effect; {@code floor}: how far under it the ground is and {@code lie} its lie (not a number and null: none near). */
    record Fx(int type, Vec3 at, Vec3 a, double extra, double size, long born, int seed, double floor, com.hexhaki.piece.client.gura.GuraFx.Lie lie) {
        Fx(int type, Vec3 at, Vec3 a, double extra, double size, long born, int seed) {
            this(type, at, a, extra, size, born, seed, Double.NaN, null);
        }

        /** One that breaks the ground under it, where there is any within three blocks. */
        static Fx slam(int type, Vec3 at, Vec3 a, long born, int seed) {
            Vec3 under = at.m_82520_(0.0, -1.6, 0.0);
            double h = com.hexhaki.piece.client.mera.MeraFx.floor(under);
            return Double.isNaN(h) ? new Fx(type, at, a, 0.0, 0.0, born, seed) : new Fx(type, at, a, 0.0, 0.0, born, seed, h - 1.6,
                LucciFx.lie(under.m_82520_(0.0, h, 0.0), FangArt.DOOM_RADIUS, seed));
        }
    }

    static final class Bolt {
        final Vec3 from;
        final Vec3 d;
        final double reach;
        final long born;
        long ended = -1;
        Vec3 end;

        Bolt(Vec3 from, Vec3 d, double reach, long born) {
            this.from = from;
            this.d = d;
            this.reach = reach;
            this.born = born;
        }
    }

    static final class Scene {
        int kind;
        int target;
        Vec3 feet;
        float yaw;
        long start;
        /** The last tick of it whose own effects were made. */
        long done = -1;
    }

    /** One form's limbs: where each is now (world) and its last {@link #TRAIL} ticks, newest first. */
    static final class Limbs {
        final double[] now = new double[LIMBS.length * 3];
        final double[][] trail = new double[LIMBS.length][TRAIL * 3];
        int count;
        long sampled = -1;
        boolean seen;
    }

    static final List<Fx> FX = new ArrayList<>();
    static final Map<Integer, Bolt> BOLTS = new HashMap<>();
    static final Map<Integer, Scene> SCENES = new HashMap<>();
    static final Map<Integer, Limbs> BODIES = new HashMap<>();
    private static final float[] O = new float[3];
    private static boolean forced;
    private static int seeds;

    private AwakenedFx() {
    }

    static long clock() {
        return LucciFx.clock;
    }

    static void clear() {
        FX.clear();
        BOLTS.clear();
        SCENES.clear();
        BODIES.clear();
        forced = false;
    }

    static boolean empty() {
        return FX.isEmpty() && BOLTS.isEmpty() && SCENES.isEmpty();
    }

    static boolean self(int user) {
        Minecraft minecraft = Minecraft.m_91087_();
        return minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == user;
    }

    /** client/lucci/LucciFx hands on the awakened kit's messages. */
    static void accept(S2CUoFx m, LucciFx.Entry e) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case AwakenedMoves.AWAKE -> {
                int type = (int) m.bx();
                // the ground struck in Heaven's Demise keeps that scene's own look
                add(type == AwakenedMoves.STAR ? Fx.slam(type, at, a, clock(), m.id()) : new Fx(type == AwakenedMoves.WALL && !demise(m.user()) ? CRASH : type, at, a, m.by(), m.size(), clock(), m.id()));
            }
            case AwakenedMoves.BOLT -> {
                if (BOLTS.size() < MOST) {
                    BOLTS.put(m.id(), new Bolt(at, LucciFx.unit(a), m.size(), clock()));
                }
            }
            case AwakenedMoves.BOLT_END -> {
                Bolt b = BOLTS.get(m.id());
                if (b != null && b.ended < 0) {
                    b.ended = clock();
                    b.end = at;
                }
            }
            case AwakenedMoves.SCENE -> scene(m, at);
            default -> {
            }
        }
    }

    /** Whether {@code user} is in Heaven's Demise. */
    static boolean demise(int user) {
        Scene s = SCENES.get(user);
        return s != null && s.kind == AwakenedMoves.SCENE_DEMISE;
    }

    static void add(Fx fx) {
        if (FX.size() >= MOST) {
            FX.remove(0);
        }
        FX.add(fx);
    }

    static void scene(S2CUoFx m, Vec3 at) {
        int kind = (int) m.bx();
        Minecraft minecraft = Minecraft.m_91087_();
        if (kind == 0) {
            SCENES.remove(m.user());
            if (self(m.user()) && forced) {
                forced = false;
                if (minecraft.f_91066_.m_92176_() == CameraType.THIRD_PERSON_BACK) {
                    minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
                }
            }
            return;
        }
        Scene s = SCENES.get(m.user());
        if (s == null || s.kind != kind || clock() - s.start > m.ticks() + 4) {
            s = new Scene();
            s.kind = kind;
            s.start = clock() - m.ticks();
            SCENES.put(m.user(), s);
        }
        s.target = m.id();
        s.feet = at;
        s.yaw = m.by();
        if (self(m.user()) && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK); // the cutscene is filmed in the third person
            forced = true;
        }
    }

    /** The places of {@code user}'s limbs as its form is drawn now ({@code place}: the form's place, world). */
    static void sample(int user, DragonModel m, DragonPose pose, float[] place) {
        if (place == null || SCENES.get(user) == null) {
            return;
        }
        Limbs l = BODIES.computeIfAbsent(user, k -> new Limbs());
        for (int i = 0; i < LIMBS.length; i++) {
            int b = m.bone(LIMBS[i]);
            if (b < 0) {
                continue;
            }
            pose.origin(b, O);
            double[] w = LucciFx.apply(place, O[0], O[1], O[2]);
            l.now[i * 3] = w[0];
            l.now[i * 3 + 1] = w[1];
            l.now[i * 3 + 2] = w[2];
        }
        l.seen = true;
        if (l.sampled != clock()) {
            l.sampled = clock();
            for (int i = 0; i < LIMBS.length; i++) {
                System.arraycopy(l.trail[i], 0, l.trail[i], 3, (TRAIL - 1) * 3);
                l.trail[i][0] = l.now[i * 3];
                l.trail[i][1] = l.now[i * 3 + 1];
                l.trail[i][2] = l.now[i * 3 + 2];
            }
            l.count = Math.min(TRAIL, l.count + 1);
        }
    }

    static Vec3 ahead(float yaw) {
        double a = Math.toRadians(yaw);
        return new Vec3(-Math.sin(a), 0.0, Math.cos(a));
    }

    static double life(int type) {
        return switch (type) {
            case AwakenedMoves.SIX -> FangArt.SIX_LIFE;
            case AwakenedMoves.JAB -> FangArt.PIERCE_LIFE;
            case AwakenedMoves.THRUST -> FangArt.LANCE_LIFE;
            case AwakenedMoves.WALL -> AwakenedArt.WALL_LIFE;
            case AwakenedMoves.KICK -> FangArt.KICK_LIFE;
            case AwakenedMoves.BLAST -> FangArt.BLAST_LIFE;
            case AwakenedMoves.DASH -> FangArt.DASH_LIFE;
            case AwakenedMoves.FLASH -> AwakenedArt.FLASH_LIFE;
            case AwakenedMoves.STAR -> FangArt.DOOM_LIFE;
            case AwakenedMoves.ORB -> DemiseArt.LAUNCH_LIFE;
            case AwakenedMoves.STRIKE -> DemiseArt.HIT_LIFE;
            case AwakenedMoves.DEMISE -> DemiseArt.IMPACT_LIFE;
            case AwakenedMoves.FINALE -> DemiseArt.FINALE_LIFE;
            case AwakenedMoves.CLAW -> FangArt.REND_LIFE;
            case AwakenedMoves.FLURRY -> FangArt.FLURRY_LIFE;
            case AwakenedMoves.SWEEP -> FangArt.SWEEP_LIFE;
            case CRASH -> FangArt.CRASH_LIFE;
            case STEP -> DemiseArt.STEP_LIFE;
            default -> 1.0;
        };
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    static void tick() {
        long now = clock();
        FX.removeIf(f -> now - f.born() > life(f.type()));
        BOLTS.values().removeIf(b -> b.ended >= 0 && now - b.ended > 5
            || now - b.born > AwakenedRules.sonicFlight(b.reach) + 20);
        Iterator<Map.Entry<Integer, Scene>> it = SCENES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Scene> en = it.next();
            Scene s = en.getValue();
            long t = now - s.start;
            int length = s.kind == AwakenedMoves.SCENE_DEMISE ? AwakenedRules.DEMISE_LENGTH : AwakenedRules.DRIVE_LENGTH;
            if (t > length + 10) {
                it.remove();
                BODIES.remove(en.getKey());
                continue;
            }
            Limbs l = BODIES.get(en.getKey());
            for (long k = Math.max(s.done + 1, t - 3); k <= t; k++) {
                beat(en.getKey(), s, l, (int) k);
            }
            s.done = t;
        }
        BODIES.keySet().removeIf(user -> !SCENES.containsKey(user));
    }

    /** What the cutscene makes on the client at tick {@code t} of it: the Sky Walk's rings, the crown, the dive's top, the ghosts. */
    static void beat(int user, Scene s, Limbs l, int t) {
        if (l == null || !l.seen) {
            return;
        }
        Vec3 d = ahead(s.yaw);
        if (s.kind == AwakenedMoves.SCENE_DEMISE) {
            for (int at : AwakenedRules.DEMISE_STRIKES) {
                if (at == t) {
                    int foot = l.now[2 * 3 + 1] < l.now[3 * 3 + 1] ? 2 : 3;
                    add(new Fx(STEP, new Vec3(l.now[foot * 3], l.now[foot * 3 + 1] - 0.1, l.now[foot * 3 + 2]), d, 0, 0, clock(), ++seeds));
                }
            }
        } else {
            for (int at : AwakenedRules.DRIVE_SIDES) {
                if (at == t) {
                    // the blows from every side leave a ghost of the form where each was thrown from
                    LucciFx.ghost(user, d.m_82490_(-1.0), 3.4, new Vec3(l.now[12], l.now[13], l.now[14]), ++seeds);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ drawn

    static void draw(FireMesh.Sink sink, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        long now = clock();
        for (Fx f : FX) {
            if (LucciFx.far(f.at(), cam)) {
                continue;
            }
            double age = now - f.born() + partial;
            double x = f.at().f_82479_ - cx;
            double y = f.at().f_82480_ - cy;
            double z = f.at().f_82481_ - cz;
            Vec3 u = LucciFx.unit(f.a());
            switch (f.type()) {
                case AwakenedMoves.SIX -> FangArt.six(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, (int) f.extra(), age, f.seed());
                case AwakenedMoves.JAB -> FangArt.jab(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, age, f.seed());
                case AwakenedMoves.THRUST -> FangArt.lance(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, age, f.seed());
                case AwakenedMoves.WALL -> AwakenedArt.wall(sink, x, y, z, age, f.seed());
                case AwakenedMoves.KICK -> FangArt.kick(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, age, f.seed());
                case AwakenedMoves.BLAST -> FangArt.blast(sink, x, y, z, f.size(), age, f.seed());
                case AwakenedMoves.DASH -> FangArt.dash(sink, x, y, z, x + f.a().f_82479_, y + f.a().f_82480_, z + f.a().f_82481_, age, f.seed());
                case AwakenedMoves.FLASH -> AwakenedArt.flash(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, f.size(), age, f.seed());
                case AwakenedMoves.STAR -> FangArt.doom(sink, x, y, z, u.f_82479_, u.f_82481_, age, f.seed(), y + f.floor(),
                    f.lie() == null ? null : f.lie().heights(), f.lie() == null ? null : f.lie().colours());
                case AwakenedMoves.ORB -> DemiseArt.launch(sink, x, y, z, age, f.seed());
                case AwakenedMoves.STRIKE -> DemiseArt.hit(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, age, f.seed());
                case AwakenedMoves.DEMISE -> DemiseArt.impact(sink, x, y, z, age, f.seed());
                case AwakenedMoves.FINALE -> DemiseArt.finale(sink, x, y, z, age, f.seed());
                case AwakenedMoves.CLAW -> FangArt.cross(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, f.size(), age, f.seed());
                case AwakenedMoves.FLURRY -> FangArt.flurry(sink, x, y, z, u.f_82479_, u.f_82480_, u.f_82481_, f.size(), f.extra() > 0.5, age,
                    FangArt.STEEL, f.seed());
                case AwakenedMoves.SWEEP -> {
                    int k = (int) f.extra();
                    FangArt.sweep(sink, x, y, z, u.f_82479_, u.f_82481_, f.size(), FangArt.fan(k), k % 2 == 0 ? 1 : -1,
                        k == com.hexhaki.piece.lucci.LucciForm.HYBRID_KICKS.length - 1, age, k % 2 == 0 ? FangArt.STEEL : FangArt.AMBER, f.seed());
                }
                case CRASH -> FangArt.crash(sink, x, y, z, age, f.seed());
                case STEP -> DemiseArt.step(sink, x, y, z, age, f.seed());
                default -> {
                }
            }
        }
        for (Map.Entry<Integer, Bolt> en : BOLTS.entrySet()) {
            Bolt b = en.getValue();
            double age = now - b.born + partial;
            double run = Math.min(b.reach, AwakenedRules.SONIC_SPEED * age);
            Vec3 at = b.end != null ? b.end : b.from.m_82549_(b.d.m_82490_(run));
            if (LucciFx.far(at, cam)) {
                continue;
            }
            double fade = b.ended >= 0 ? (now - b.ended + partial) / 3.0 : 0.0;
            // the awakened blade of air: it bursts where it ends (the server's BLAST there)
            double[] f = com.hexhaki.piece.sixpowers.Rankyaku.frame(b.d.f_82479_, b.d.f_82480_, b.d.f_82481_);
            FangArt.sonic(sink, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, b.d.f_82479_, b.d.f_82480_, b.d.f_82481_, f[0], f[1], f[2],
                AwakenedRules.SONIC_WIDTH, run, age, Math.max(0.0, Math.min(1.0, fade)), en.getKey());
        }
        for (Map.Entry<Integer, Scene> en : SCENES.entrySet()) {
            Scene s = en.getValue();
            Limbs l = BODIES.get(en.getKey());
            double t = now - s.start + partial;
            if (s.feet == null || LucciFx.far(s.feet, cam)) {
                continue;
            }
            boolean demise = s.kind == AwakenedMoves.SCENE_DEMISE;
            boolean flying = demise ? t >= AwakenedRules.DEMISE_LEAP && t <= AwakenedRules.DEMISE_TOP + 6
                || t >= AwakenedRules.DEMISE_THROW && t <= AwakenedRules.DEMISE_LAND
                : t >= AwakenedRules.DRIVE_DASH + 2 && t <= AwakenedRules.DRIVE_SLAM + 2;
            if (flying && l != null && l.seen && l.count >= 2) {
                double[] pts = new double[(TRAIL + 1) * 3];
                for (int i = 0; i < 4; i++) {
                    pts[0] = l.now[i * 3] - cx;
                    pts[1] = l.now[i * 3 + 1] - cy;
                    pts[2] = l.now[i * 3 + 2] - cz;
                    for (int k = 0; k < l.count; k++) {
                        pts[(k + 1) * 3] = l.trail[i][k * 3] - cx;
                        pts[(k + 1) * 3 + 1] = l.trail[i][k * 3 + 1] - cy;
                        pts[(k + 1) * 3 + 2] = l.trail[i][k * 3 + 2] - cz;
                    }
                    AwakenedArt.trail(sink, pts, l.count + 1, demise ? 0.24 : 0.2, i % 2 == 0 ? demise ? AwakenedArt.GOLD : 0x8A4BFF : 0xEAF4FF, 0.9);
                }
            }
            if (!demise) {
                continue;
            }
            staged(sink, s, t, cx, cy, cz, en.getKey());
        }
    }

    /** The scene's pose, kept for drawing (client thread). */
    private static DragonPose stage;

    /** HexB1tDev's scene {@code t} ticks in, drawn round the user's feet along its facing (lucci/DemiseArt.scene). */
    static void staged(FireMesh.Sink sink, Scene s, double t, double cx, double cy, double cz, int seed) {
        DragonModel m = DemiseScene.model();
        if (m == null) {
            return;
        }
        if (stage == null) {
            stage = new DragonPose(m);
        }
        DemiseScene.pose(stage, t);
        float[] place = LucciFx.placement(s.feet.f_82479_ - cx, s.feet.f_82480_ - cy, s.feet.f_82481_ - cz, s.yaw, LucciForm.SCALE);
        Limbs l = BODIES.get(seed);
        double[] fists = l == null || !l.seen ? null : new double[] {(l.now[0] + l.now[3]) * 0.5 - cx, (l.now[1] + l.now[4]) * 0.5 - cy,
            (l.now[2] + l.now[5]) * 0.5 - cz};
        DemiseArt.scene(sink, m, stage, place, t, seed, fists);
    }

    // ------------------------------------------------------------------------------------------------------ one's own cutscene

    /**
     * The shots (ticks; the camera's and the look's place, each as {ahead, to the side, up} from the user's feet along its facing). Infinity
     * Drive: from behind the shoulder, round to the side for the barrage, low for the leap, close on the slam. Heaven's Demise: behind the
     * shoulder, the side for the uppercut, low under the one thrown up, up in the air circling the Sky Walk, under the top of the sky for
     * the beam gathering, wide enough for the whole beam from the sky to the ground, low and close on the last blast, behind for the
     * landing.
     */
    static final double[][] DRIVE_SHOTS = {
        {0, -5, 2.5, 2.8, 1, 0, 2.0},
        {12, -4, 3.0, 2.4, 1.5, 0, 1.8},
        {17, 0.5, 7.0, 2.2, 1.0, 0, 1.8},
        {44, 1.5, 6.5, 2.0, 1.0, 0, 2.0},
        {50, -2, 5.0, 0.6, 1.0, 0, 3.4},
        {58, -1, 4.5, 1.0, 1.6, 0, 1.6},
        {66, -2.5, 5.5, 2.0, 2.5, 0, 1.4},
        {78, -3, 5.5, 2.4, 2.5, 0, 1.4}};
    static final double[][] DEMISE_SHOTS = {
        {0, -5, 2.5, 2.6, 1, 0, 2.0},
        {4, -4, 3.0, 2.2, 1.5, 0, 1.6},
        {7, 0.5, 6.0, 1.2, 1.8, 0, 2.2},
        {13, -3, 8.0, 0.8, 2.0, 0, 6.5},
        {20, -7, 8.0, 15.0, 2.0, 0, 20.5},
        {36, 6, 9.0, 17.0, 2.0, 0, 20.8},
        {52, 10, -4.0, 18.0, 2.0, 0, 21.0},
        {66, 0, -9.5, 18.5, 2.0, 0, 21.0},
        {74, -6, -8.0, 22.0, 1.0, 0, 24.5},
        {86, -10, 8.0, 23.0, 1.5, 0, 26.0},
        {92, -18, 26.0, 10.0, 2.0, 0, 16.0},
        {100, -16, 28.0, 10.0, 2.0, 0, 16.0},
        {120, 6, 32.0, 10.0, 2.0, 0, 16.0},
        {140, 24, 22.0, 10.0, 2.0, 0, 16.0},
        {155, 29, 9.0, 10.0, 2.0, 0, 15.5},
        {161, 14, -8.0, 4.0, 2.0, 0, 3.5},
        {168, 13, -11.0, 4.5, 3.0, 0, 3.5},
        {173, 10, -14.0, 5.5, 2.0, 0, 6.0},
        {178, 0, -15.0, 4.5, 1.0, 0, 2.5},
        {182, -8, -10.0, 3.5, 1.0, 0, 1.6},
        {188, -8, -7.0, 3.0, 1.0, 0, 1.8}};

    static double cr(double p0, double p1, double p2, double p3, double u) {
        return 0.5 * (2.0 * p1 + (-p0 + p2) * u + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * u * u + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * u * u * u);
    }

    /** The shot at {@code t}: {cam ahead, side, up, look ahead, side, up}, the keys joined smoothly (Catmull-Rom). */
    static double[] shot(double[][] keys, double t) {
        int n = keys.length;
        int i = 0;
        while (i < n - 2 && t > keys[i + 1][0]) {
            i++;
        }
        double span = Math.max(1.0, keys[i + 1][0] - keys[i][0]);
        double u = Math.max(0.0, Math.min(1.0, (t - keys[i][0]) / span));
        double[] out = new double[6];
        for (int c = 0; c < 6; c++) {
            double p0 = keys[Math.max(0, i - 1)][c + 1];
            double p1 = keys[i][c + 1];
            double p2 = keys[i + 1][c + 1];
            double p3 = keys[Math.min(n - 1, i + 2)][c + 1];
            out[c] = cr(p0, p1, p2, p3, u);
        }
        return out;
    }

    static double smooth(double u) {
        double t = Math.max(0.0, Math.min(1.0, u));
        return t * t * (3.0 - 2.0 * t);
    }

    /** {cam, look} of one's own cutscene this frame (null: none), eased in from and out to one's own camera ({@code own}, {@code eye}). */
    static Vec3[] film(Entity entity, float partial, Vec3 own, Vec3 eye, Vec3 lookDir) {
        Scene s = SCENES.get(entity.m_19879_());
        if (s == null || s.feet == null) {
            return null;
        }
        boolean demise = s.kind == AwakenedMoves.SCENE_DEMISE;
        double t = clock() - s.start + partial;
        int length = demise ? AwakenedRules.DEMISE_LENGTH : AwakenedRules.DRIVE_LENGTH;
        if (t > length) {
            return null;
        }
        double[] k = shot(demise ? DEMISE_SHOTS : DRIVE_SHOTS, t);
        Vec3 f = ahead(s.yaw);
        Vec3 side = new Vec3(f.f_82481_, 0.0, -f.f_82479_);
        Vec3 cam = s.feet.m_82549_(f.m_82490_(k[0])).m_82549_(side.m_82490_(k[1])).m_82520_(0.0, k[2], 0.0);
        Vec3 look = s.feet.m_82549_(f.m_82490_(k[3])).m_82549_(side.m_82490_(k[4])).m_82520_(0.0, k[5], 0.0);
        double since = demise ? Math.min(t - AwakenedRules.DEMISE_IMPACT < 0 ? 99 : t - AwakenedRules.DEMISE_IMPACT,
            t - AwakenedRules.DEMISE_FLARE < 0 ? 99 : t - AwakenedRules.DEMISE_FLARE) : 99;
        if (since < 12.0) {
            double shake = 0.35 * (1.0 - since / 12.0);
            cam = cam.m_82520_(Math.sin(t * 2.7) * shake, Math.cos(t * 3.1) * shake, Math.sin(t * 1.9 + 1.0) * shake);
        }
        Vec3 ownLook = eye.m_82549_(lookDir.m_82490_(8.0));
        double in = smooth(t / 8.0);
        double out = smooth((t - (length - 16)) / 16.0);
        double w = in * (1.0 - out);
        return new Vec3[] {own.m_82549_(cam.m_82546_(own).m_82490_(w)), ownLook.m_82549_(look.m_82546_(ownLook).m_82490_(w))};
    }

    /** Whether a cutscene is filming one's own body now (it frames its own shot). */
    public static boolean filming(Entity self) {
        Scene s = SCENES.isEmpty() ? null : SCENES.get(self.m_19879_());
        return s != null && s.feet != null;
    }

    /** client/lucci/LucciFx.camera: one's own cutscene camera, or null. */
    static Vec3 camera(Entity entity, float partial, Vec3 own) {
        Vec3 eye = entity.m_20299_(partial);
        Vec3[] f = film(entity, partial, own, eye, entity.m_20252_(partial));
        return f == null ? null : com.hexhaki.piece.client.dragon.DragonCamera.shot(entity, f[1], f[0]);
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (SCENES.isEmpty() || minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        Entity self = minecraft.f_91074_;
        float partial = (float) event.getPartialTick();
        Vec3 own = LucciFx.ownCamera(self, partial);
        if (own == null) {
            return;
        }
        Vec3 eye = self.m_20299_(partial);
        Vec3[] f = film(self, partial, own, eye, self.m_20252_(partial));
        if (f == null) {
            return;
        }
        Vec3 cam = com.hexhaki.piece.client.dragon.DragonCamera.shot(self, f[1], f[0]);
        Vec3 to = f[1].m_82546_(cam);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4 && Math.abs(to.f_82480_) < 1.0E-4) {
            return;
        }
        event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    /** How far from Heaven's Demise's beam (blocks) the ground shakes under anyone near, and its strongest shake (degrees). */
    static final double SHAKE_REACH = 35.0;
    static final double SHAKE_MOST = 1.6;

    /**
     * Heaven's Demise's beam shaking the view of everyone within {@link #SHAKE_REACH} of it while it fires (the user, the one caught and
     * anyone watching), strongest beside it and gone at the edge, a restless shake that never settles.
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void shake(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (SCENES.isEmpty() || minecraft.f_91074_ == null) {
            return;
        }
        double partial = event.getPartialTick();
        Vec3 eye = minecraft.f_91074_.m_20299_((float) partial);
        double most = 0.0;
        for (Scene s : SCENES.values()) {
            double t = clock() - s.start + partial;
            if (s.kind != AwakenedMoves.SCENE_DEMISE || s.feet == null || t < AwakenedRules.DEMISE_DIVE || t > AwakenedRules.DEMISE_BEAM_END) {
                continue;
            }
            double[] at = AwakenedRules.demiseHold(AwakenedRules.DEMISE_IMPACT);
            Vec3 d = ahead(s.yaw);
            Vec3 ground = new Vec3(s.feet.f_82479_ + d.f_82479_ * at[0] - d.f_82481_ * at[2], s.feet.f_82480_, s.feet.f_82481_ + d.f_82481_
                * at[0] + d.f_82479_ * at[2]);
            double far = Math.sqrt(Math.pow(eye.f_82479_ - ground.f_82479_, 2) + Math.pow(eye.f_82481_ - ground.f_82481_, 2));
            double ramp = Math.min(1.0, (t - AwakenedRules.DEMISE_DIVE) / 4.0) * Math.min(1.0, (AwakenedRules.DEMISE_BEAM_END - t) / 4.0);
            most = Math.max(most, SHAKE_MOST * Math.max(0.0, 1.0 - far / SHAKE_REACH) * ramp);
        }
        if (most < 0.01) {
            return;
        }
        double time = clock() + partial;
        // two uneven waves and a flicker on each axis: never a steady wobble
        double yaw = Math.sin(time * 2.3) * 0.6 + Math.sin(time * 5.7 + 1.3) * 0.4 + (FireMeshNoise.of(time * 3.1) - 0.5) * 0.6;
        double pitch = Math.cos(time * 2.9 + 0.7) * 0.6 + Math.sin(time * 6.3) * 0.4 + (FireMeshNoise.of(time * 3.7 + 9.0) - 0.5) * 0.6;
        event.setYaw((float) (event.getYaw() + yaw * most));
        event.setPitch((float) (event.getPitch() + pitch * most));
    }

    /** A smooth noise in [0, 1] from a running value (a hash of its whole part eased into the next). */
    static final class FireMeshNoise {
        static double of(double v) {
            long i = (long) Math.floor(v);
            double f = v - i;
            double a = hash(i);
            double b = hash(i + 1);
            double u = f * f * (3.0 - 2.0 * f);
            return a + (b - a) * u;
        }

        static double hash(long i) {
            long h = i * 0x9E3779B97F4A7C15L;
            h ^= h >>> 31;
            h *= 0xBF58476D1CE4E5B9L;
            h ^= h >>> 29;
            return (h >>> 11) / (double) (1L << 53);
        }
    }

    /** One's own body held still through one's own cutscene (the look is the camera's). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void still(MovementInputUpdateEvent event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (SCENES.isEmpty() || event.getEntity() != minecraft.f_91074_ || !SCENES.containsKey(minecraft.f_91074_.m_19879_())) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }
}
