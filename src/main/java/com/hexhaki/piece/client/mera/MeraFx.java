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
package com.hexhaki.piece.client.mera;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.FirstPersonLight;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.mera.MeraArt;
import com.hexhaki.piece.mera.MeraSounds;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.MeraMoves;
import com.hexhaki.piece.style.StyleRig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Mera Mera no Mi's moves as every client sees them (server/MeraMoves sends S2CUoFx kinds 800 to 829; client/dragon/UoFx hands them
 * here): the fruit's fire in 3D (mera/MeraArt), drawn once a frame after the particles through the game's own debugQuads type, eye-centred,
 * as every fruit's. The arm of fire follows the clip's pose (client/FirstPersonLight.arm) and, in one's own first person, the game's own
 * hand (client/HandPass); the fireflies fly the server's own formula (MeraMoves.flyAt) and chase the body they were sent after; a lance in
 * a body turns with it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class MeraFx {
    private static long clock;
    private static boolean kitAdded;

    /** One effect in the world ({@code ground}: the heights of the ground at burning ground's places, off its middle). */
    record Spot(int kind, int id, int user, Vec3 at, Vec3 dir, double size, int ticks, long born, double[] ground) {
        Spot(int kind, int id, int user, Vec3 at, Vec3 dir, double size, int ticks, long born) {
            this(kind, id, user, at, dir, size, ticks, born, null);
        }
    }

    /** How far over and under its middle burning ground is looked for. */
    private static final double FIELD_UP = 2.5;
    private static final double FIELD_DOWN = 4.0;

    /** Where the ground is at each of the places a fire left burning stands at: nothing burns in water, in a wall or over an edge. */
    static double[] ground(Vec3 at, double radius, int seed) {
        double[] heights = new double[MeraArt.fieldPlaces(radius)];
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        for (int k = 0; k < heights.length; k++) {
            heights[k] = Double.NaN;
            double[] p = MeraArt.fieldPlace(seed, k, radius);
            Vec3 on = at.m_82520_(Math.cos(p[0]) * p[1], 0.0, Math.sin(p[0]) * p[1]);
            BlockHitResult hit = level == null ? null : level.m_45547_(new ClipContext(on.m_82520_(0, FIELD_UP, 0), on.m_82520_(0, -FIELD_DOWN, 0),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            if (hit != null && hit.m_6662_() == HitResult.Type.BLOCK) {
                Vec3 g = hit.m_82450_();
                double h = g.f_82480_ - at.f_82480_;
                if (h < FIELD_UP - 0.05 && level.m_6425_(BlockPos.m_274561_(g.f_82479_, g.f_82480_ + 0.3, g.f_82481_)).m_76178_()) {
                    heights[k] = h;
                }
            }
        }
        return heights;
    }

    /** A firefly's first step, shortened so that it hangs short of the block it would be scattered into. */
    static Vec3 scattered(Vec3 from, Vec3 v) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        double[] p = MeraMoves.flyAt(from.f_82479_, from.f_82480_, from.f_82481_, v.f_82479_, v.f_82480_, v.f_82481_, MeraMoves.FLY_SCATTER);
        Vec3 rest = new Vec3(p[0], p[1], p[2]);
        BlockHitResult hit = level == null ? null : level.m_45547_(new ClipContext(from, rest, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
        if (hit == null || hit.m_6662_() != HitResult.Type.BLOCK) {
            return v;
        }
        double whole = Math.max(1.0E-6, rest.m_82554_(from));
        return v.m_82490_(Math.max(0.0, hit.m_82450_().m_82554_(from) - 0.3) / whole);
    }

    /** One firefly: its scatter (from, first step), when it lights, and once sent after a body, which and from where. */
    static final class Fly {
        final int user;
        final Vec3 from;
        final Vec3 v;
        final long born;
        long lit;
        int target = -1;
        Vec3 homeFrom;
        long homeAt;
        Vec3 at;
        Vec3 last;

        Fly(int user, Vec3 from, Vec3 v, long born, long lit) {
            this.user = user;
            this.from = from;
            this.v = v;
            this.born = born;
            this.lit = lit;
            this.at = from;
            this.last = from;
        }
    }

    /** A lance in a body: the tip from the body's feet and its way as the body faced {@code yaw} when it went in; when it bursts. */
    record Stuck(int body, Vec3 tip, Vec3 way, float yaw, long born, long until, int seed) {
    }

    static final int MOST_SPOTS = 64;
    static final int MOST_FLIES = 40;
    private static final List<Spot> SPOTS = new ArrayList<>();
    private static final Map<Integer, Fly> FLIES = new HashMap<>();
    private static final List<Stuck> STUCK = new ArrayList<>();
    /** Whose arm is alight for Flaming Fist, from when. */
    static final Map<Integer, Long> ARMS = new HashMap<>();
    /** Who gathers the Sun over their hand, from when. */
    static final Map<Integer, Long> SUNS = new HashMap<>();
    /** Pyrrhax near this player gathering its charged fireball (npc/RedDragon's charge): their entity ids, found every few ticks. */
    static final java.util.List<Integer> DRAGONS = new java.util.ArrayList<>();
    static final double FAR = 200.0;

    private MeraFx() {
    }

    static Entity entity(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    static boolean self(int id) {
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self != null && self.m_19879_() == id;
    }

    static boolean firstPerson(int id) {
        return self(id) && Minecraft.m_91087_().f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    /** client/HandPass: whether {@code id}'s own arm is alight, to draw on the game's first-person arm. */
    public static boolean handWanted(int id) {
        return ARMS.containsKey(id) || SUNS.containsKey(id);
    }

    /** client/HandPass: one's own arm of fire on the first-person arm (from up the forearm to the fist), in the hand's pass. */
    public static void handPass(FireMesh.Sink sink, int id, float partial) {
        Long since = ARMS.get(id);
        Long sun = SUNS.get(id);
        if (since == null && sun == null) {
            return;
        }
        double age = clock - (since != null ? since : sun) + partial;
        double[] fist = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.05);
        double[] back = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.95);
        double power = Math.min(1.0, 0.25 + age / 10.0) * (since != null ? 1.0 : 0.6);
        double ready = since != null ? ready(age) : 0.0;
        MeraArt.arm(sink, back[0], back[1], back[2], fist[0], fist[1], fist[2], power, ready, OWN_SLIM, clock + partial, id);
    }

    /** How big one's own flames are in the first person, right before the eye. */
    static final double OWN_SLIM = 0.42;

    /** How ready the fist is {@code age} ticks into its charge (0 to 1 over the charge's last third). */
    static double ready(double age) {
        double from = MeraMoves.FIST_CHARGE * 0.66;
        return Math.max(0.0, Math.min(1.0, (age - from) / (MeraMoves.FIST_CHARGE - from)));
    }

    static void add(Spot spot) {
        if (SPOTS.size() >= MOST_SPOTS) {
            SPOTS.remove(0);
        }
        SPOTS.add(spot);
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case MeraMoves.ARM_ON -> {
                Long since = clock;
                ARMS.put(m.user(), since);
                com.hexhaki.piece.client.LoopSound.play(MeraSounds.ROAR, entity(m.user()), 0.9F, 1.0F, true, true, 0.6,
                    () -> since.equals(ARMS.get(m.user())));
            }
            case MeraMoves.ARM_OFF -> ARMS.remove(m.user());
            case MeraMoves.SUN_ON -> {
                Long since = clock;
                SUNS.put(m.user(), since);
                com.hexhaki.piece.client.LoopSound.play(MeraSounds.SUN, entity(m.user()), 1.8F, 1.0F, true, true, 1.5,
                    () -> since.equals(SUNS.get(m.user())));
            }
            case MeraMoves.SUN_OFF -> SUNS.remove(m.user());
            case MeraMoves.BURST, MeraMoves.NOVA -> {
                int ended = (int) m.by();
                if (ended != 0) {
                    SPOTS.removeIf(s -> (s.kind == MeraMoves.FIST || s.kind == MeraMoves.LANCE || s.kind == MeraMoves.SUN) && s.id == ended);
                }
                add(new Spot(m.kind(), m.id(), m.user(), at, a, m.size(), 0, clock));
            }
            case MeraMoves.FIELD ->
                add(new Spot(m.kind(), m.id(), m.user(), at, a, m.size(), m.ticks(), clock, ground(at, m.size(), m.id())));
            case MeraMoves.FIST, MeraMoves.LANCE, MeraMoves.SUN, MeraMoves.VANISH ->
                add(new Spot(m.kind(), m.id(), m.user(), at, a, m.size(), m.ticks(), clock));
            case MeraMoves.FLY -> {
                if (FLIES.size() < MOST_FLIES) {
                    FLIES.put(m.id(), new Fly(m.user(), at, scattered(at, a), clock, clock + m.ticks()));
                }
            }
            case MeraMoves.LIT -> {
                for (Fly f : FLIES.values()) {
                    if (f.user == m.user()) {
                        f.lit = Math.min(f.lit, clock);
                    }
                }
            }
            case MeraMoves.HOME -> {
                Fly f = FLIES.get(m.id());
                if (f != null) {
                    f.target = m.ticks();
                    f.lit = Math.min(f.lit, clock);
                    f.homeFrom = at;
                    f.homeAt = clock;
                    f.at = at;
                    f.last = at;
                }
            }
            case MeraMoves.POP -> {
                FLIES.remove(m.id());
                if (m.bx() > 0.5F) {
                    add(new Spot(MeraMoves.BURST, m.id(), m.user(), at, Vec3.f_82478_, 0.7, 0, clock));
                }
            }
            case MeraMoves.STUCK -> {
                STUCK.removeIf(s -> s.seed == m.id() && s.body == m.ticks());
                STUCK.add(new Stuck(m.ticks(), at, a, m.bz(), clock, clock + (long) m.bx(), m.id()));
            }
            case MeraMoves.UNSTUCK -> STUCK.removeIf(s -> s.body == m.ticks());
            case MeraMoves.HOLE -> {
                Entity body = entity(m.id());
                Vec3 off = body != null ? at.m_82546_(body.m_20182_()) : at;
                add(new Spot(m.kind(), m.id(), m.user(), off, a, m.size(), body != null ? 1 : 0, clock));
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.MERA, new MeraClient()); // the original has no client kit for it
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        SPOTS.removeIf(s -> clock - s.born > life(s) + 1);
        ARMS.entrySet().removeIf(e -> clock - e.getValue() > MeraMoves.FIST_CHARGE + 40 || entity(e.getKey()) == null);
        SUNS.entrySet().removeIf(e -> clock - e.getValue() > 260 || entity(e.getKey()) == null);
        if (clock % 5 == 0 && minecraft.f_91074_ != null) {
            DRAGONS.clear();
            for (com.hexhaki.piece.npc.RedDragon d : level.m_6443_(com.hexhaki.piece.npc.RedDragon.class,
                minecraft.f_91074_.m_20191_().m_82400_(128.0), d -> "charged_fireball".equals(d.clip()))) {
                DRAGONS.add(d.m_19879_());
            }
        }
        STUCK.removeIf(s -> clock > s.until + 60 || entity(s.body) == null);
        FLIES.values().removeIf(f -> clock - f.born > MeraMoves.FLY_LIT + MeraMoves.FLY_LIFE + 20);
        for (Fly f : FLIES.values()) {
            f.last = f.at;
            if (f.target >= 0) {
                Entity body = level.m_6815_(f.target);
                if (body == null) {
                    continue;
                }
                Vec3 mid = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0);
                Vec3 d = mid.m_82546_(f.at);
                double len = d.m_82553_();
                double speed = MeraMoves.homeSpeed(clock - f.homeAt);
                f.at = len <= speed ? mid : f.at.m_82549_(d.m_82490_(speed / Math.max(1.0E-6, len)));
            } else {
                double[] p = MeraMoves.flyAt(f.from.f_82479_, f.from.f_82480_, f.from.f_82481_, f.v.f_82479_, f.v.f_82480_, f.v.f_82481_,
                    clock - f.born);
                f.at = new Vec3(p[0], p[1], p[2]);
            }
        }
    }

    static double life(Spot s) {
        return switch (s.kind) {
            case MeraMoves.FIST, MeraMoves.LANCE, MeraMoves.SUN -> s.ticks + 2;
            case MeraMoves.BURST -> MeraArt.burstLife(s.size);
            case MeraMoves.NOVA -> MeraArt.novaLife(s.size);
            case MeraMoves.FIELD -> s.ticks;
            case MeraMoves.VANISH -> MeraArt.ACE_LIFE;
            case MeraMoves.HOLE -> MeraArt.HOLE_LIFE;
            default -> 20;
        };
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SPOTS.isEmpty() && FLIES.isEmpty() && STUCK.isEmpty()
            && ARMS.isEmpty() && SUNS.isEmpty() && DRAGONS.isEmpty()) {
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
            draw(level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "MeraFx.stage");
            clear();
        }
        FireMesh.palette(FireMesh.BAND);
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        double time = clock + partial;
        // the burning ground first, then what stands and flies over it
        for (Spot s : SPOTS) {
            if (s.kind == MeraMoves.FIELD && !far(s.at, cam)) {
                MeraArt.field(SINK, s.at.f_82479_ - cx, s.at.f_82480_ - cy, s.at.f_82481_ - cz, s.size, clock - s.born + partial, s.ticks, time,
                    s.id, s.ground);
            }
        }
        for (Spot s : SPOTS) {
            double age = clock - s.born + partial;
            double x = s.at.f_82479_ - cx;
            double y = s.at.f_82480_ - cy;
            double z = s.at.f_82481_ - cz;
            switch (s.kind) {
                case MeraMoves.FIST, MeraMoves.LANCE, MeraMoves.SUN -> {
                    Vec3 now = s.at.m_82549_(s.dir.m_82490_(Math.min(age, s.ticks)));
                    if (far(now, cam)) {
                        continue;
                    }
                    double vl = Math.max(1.0E-6, s.dir.m_82553_());
                    double ux = s.dir.f_82479_ / vl;
                    double uy = s.dir.f_82480_ / vl;
                    double uz = s.dir.f_82481_ / vl;
                    double nx = now.f_82479_ - cx;
                    double ny = now.f_82480_ - cy;
                    double nz = now.f_82481_ - cz;
                    double gone = vl * Math.min(age, s.ticks);
                    if (s.kind == MeraMoves.FIST) {
                        MeraArt.fist(SINK, nx, ny, nz, ux, uy, uz, s.size, gone, time, s.id);
                    } else if (s.kind == MeraMoves.LANCE) {
                        MeraArt.lance(SINK, nx, ny, nz, ux, uy, uz, Math.min(MeraMoves.LANCE_LENGTH, 0.7 + gone), true, 0.0, time, s.id);
                    } else {
                        MeraArt.sun(SINK, nx, ny, nz, s.size, time, s.id);
                    }
                }
                case MeraMoves.BURST -> {
                    if (!far(s.at, cam)) {
                        MeraArt.burst(SINK, x, y, z, s.size, age, s.id);
                    }
                }
                case MeraMoves.NOVA -> {
                    if (!far(s.at, cam)) {
                        MeraArt.nova(SINK, x, y, z, s.size, age, s.id);
                    }
                }
                case MeraMoves.VANISH -> {
                    // the pillar of fire where the feet left, the streak through the air at chest height, the swirl where they came back
                    MeraArt.vanish(SINK, x, y, z, age, s.id);
                    double bx = s.dir.f_82479_ - cx;
                    double by = s.dir.f_82480_ - cy;
                    double bz = s.dir.f_82481_ - cz;
                    MeraArt.streak(SINK, x, y + 1.1, z, bx, by + 1.1, bz, age, s.id + 1);
                    MeraArt.appear(SINK, bx, by, bz, age, time, s.id + 2);
                }
                case MeraMoves.HOLE -> {
                    Entity body = s.ticks == 1 ? level.m_6815_(s.id) : null;
                    if (s.ticks == 1 && body == null || body == Minecraft.m_91087_().f_91074_ && firstPerson(s.id)) {
                        continue; // one's own, in first person: not in the eye
                    }
                    Vec3 p = body != null ? body.m_20318_(partial).m_82549_(s.at) : s.at;
                    MeraArt.hole(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, s.dir.f_82479_, s.dir.f_82480_, s.dir.f_82481_, s.size,
                        age, time, s.id);
                }
                default -> {
                }
            }
        }
        for (Map.Entry<Integer, Fly> e : FLIES.entrySet()) {
            Fly f = e.getValue();
            Vec3 p = f.last.m_82549_(f.at.m_82546_(f.last).m_82490_(partial));
            if (far(p, cam)) {
                continue;
            }
            Vec3 v = f.at.m_82546_(f.last);
            double lit = Math.max(0.0, Math.min(1.0, (clock - f.lit + partial) / 4.0 + 0.5));
            MeraArt.firefly(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, v.f_82479_, v.f_82480_, v.f_82481_, lit, time, e.getKey());
        }
        for (Stuck s : STUCK) {
            if (!(level.m_6815_(s.body) instanceof LivingEntity body) || body == Minecraft.m_91087_().f_91074_ && firstPerson(s.body)) {
                continue;
            }
            // the lance turned with the body since it went in
            float yaw = body.f_20884_ + wrap(body.f_20883_ - body.f_20884_) * partial;
            double turn = Math.toRadians(yaw - s.yaw);
            double c = Math.cos(turn);
            double n = Math.sin(turn);
            Vec3 feet = body.m_20318_(partial);
            double tx = s.tip.f_82479_ * c - s.tip.f_82481_ * n;
            double tz = s.tip.f_82479_ * n + s.tip.f_82481_ * c;
            double wx = s.way.f_82479_ * c - s.way.f_82481_ * n;
            double wz = s.way.f_82479_ * n + s.way.f_82481_ * c;
            double heat = Math.max(0.0, Math.min(1.0, (clock + partial - s.born) / Math.max(1.0, s.until - s.born)));
            MeraArt.lance(SINK, feet.f_82479_ + tx - cx, feet.f_82480_ + s.tip.f_82480_ - cy, feet.f_82481_ + tz - cz, wx, s.way.f_82480_, wz,
                1.5, false, heat * heat, time, s.seed);
        }
        for (Map.Entry<Integer, Long> e : ARMS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player) || firstPerson(e.getKey())) {
                continue; // one's own, in first person, is drawn on the game's own arm in the hand's pass (client/HandPass)
            }
            double age = clock - e.getValue() + partial;
            arm(player, cam, partial, Math.min(1.0, 0.25 + age / 10.0), ready(age), time);
        }
        for (Map.Entry<Integer, Long> e : SUNS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof Player player)) {
                continue;
            }
            double age = clock - e.getValue() + partial;
            double radius = MeraMoves.sunRadius(age);
            Vec3 feet = player.m_20318_(partial);
            float yaw = player.f_19859_ + wrap(player.m_146908_() - player.f_19859_) * partial;
            Vec3 c = MeraMoves.sunAt(feet, yaw, radius);
            if (!far(c, cam)) {
                MeraArt.sun(SINK, c.f_82479_ - cx, c.f_82480_ - cy, c.f_82481_ - cz, radius, time, e.getKey());
                // (the hand is right under it: MeraMoves.SUN_HIGH)
                MeraArt.gather(SINK, c.f_82479_ - cx, c.f_82480_ - cy, c.f_82481_ - cz, radius, c.f_82479_ - cx, c.f_82480_ - MeraMoves.SUN_HIGH - cy, c.f_82481_ - cz, time,
                    e.getKey());
            }
            if (!firstPerson(e.getKey())) {
                arm(player, cam, partial, 0.6 * Math.min(1.0, 0.25 + age / 10.0), 0.0, time);
            }
        }
        for (int id : DRAGONS) {
            if (level.m_6815_(id) instanceof com.hexhaki.piece.npc.RedDragon dragon) {
                dragonSun(dragon, cam, partial, time);
            }
        }
    }

    /**
     * Pyrrhax's charged fireball while it gathers: the Sun, as big as it has grown, in front of its open jaws where its clip holds them
     * (boss/BossRules.chargeCentre: never touching its face), from its jaws' opening until it throws it (then the thrown one flies).
     */
    static void dragonSun(com.hexhaki.piece.npc.RedDragon dragon, Vec3 cam, float partial, double time) {
        if (!"charged_fireball".equals(dragon.clip()) || !dragon.m_6084_()) {
            return;
        }
        double t = dragon.clipSeconds(partial);
        double release = com.hexhaki.piece.boss.BossMotion.real("red_dragon", "charged_fireball", com.hexhaki.piece.boss.BossMotion.CHARGE_RELEASE);
        if (t < com.hexhaki.piece.boss.BossMotion.CHARGE_OPEN || t >= release) {
            return;
        }
        Vec3[] at = dragon.bonesWorldNow(partial, "fire_socket", "head");
        double radius = com.hexhaki.piece.boss.BossRules.chargeRadius(t - com.hexhaki.piece.boss.BossMotion.CHARGE_OPEN);
        double[] c = new double[3];
        com.hexhaki.piece.boss.BossRules.chargeCentre(new double[] {at[0].f_82479_, at[0].f_82480_, at[0].f_82481_},
            new double[] {at[1].f_82479_, at[1].f_82480_, at[1].f_82481_}, radius, c);
        if (!far(new Vec3(c[0], c[1], c[2]), cam)) {
            MeraArt.sun(SINK, c[0] - cam.f_82479_, c[1] - cam.f_82480_, c[2] - cam.f_82481_, radius, time, dragon.m_19879_());
        }
    }

    /** {@code player}'s right arm alight, from the shoulder to the fist, as its clip poses it (or held ahead when it plays none). */
    static void arm(Player player, Vec3 cam, float partial, double power, double ready, double time) {
        Vec3 shoulder = FirstPersonLight.arm(player, StyleRig.RIGHT_ARM, 0.08, "mera_", partial);
        Vec3 hand = FirstPersonLight.arm(player, StyleRig.RIGHT_ARM, 1.0, "mera_", partial);
        if (shoulder == null || hand == null) {
            Vec3 look = player.m_20252_(partial);
            Vec3 right = look.m_82537_(new Vec3(0, 1, 0));
            right = right.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : right.m_82541_();
            shoulder = player.m_20318_(partial).m_82520_(0.0, 1.38, 0.0).m_82549_(right.m_82490_(0.36));
            hand = shoulder.m_82549_(look.m_82490_(0.7));
        }
        MeraArt.arm(SINK, shoulder.f_82479_ - cam.f_82479_, shoulder.f_82480_ - cam.f_82480_, shoulder.f_82481_ - cam.f_82481_,
            hand.f_82479_ - cam.f_82479_, hand.f_82480_ - cam.f_82480_, hand.f_82481_ - cam.f_82481_, power, ready, time, player.m_19879_());
    }

    /** Degrees brought into -180 to 180. */
    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }

    static void clear() {
        SPOTS.clear();
        FLIES.clear();
        STUCK.clear();
        ARMS.clear();
        SUNS.clear();
        DRAGONS.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
