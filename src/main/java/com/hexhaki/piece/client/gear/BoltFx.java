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
package com.hexhaki.piece.client.gear;

import com.hexhaki.piece.client.BodyLock;
import com.hexhaki.piece.client.dragon.DragonCamera;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.radiance.PrismPass;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gear.BoltArt;
import com.hexhaki.piece.gear.BoltClock;
import com.hexhaki.piece.gear.BoltShape;
import com.hexhaki.piece.network.C2SGomu;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.GomuMoves;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * The storm's lightning in Gear 5's hands as every client sees it (server/StormBolt sends its beats, client/dragon/UoFx hands them here;
 * gear/BoltClock holds the paths, gear/BoltShape and gear/BoltArt the drawing).
 * <ul>
 *   <li>Fallen, the bolt stands frozen for everyone near, a little brighter while its own user's look rests on it within reach. A right
 *       click on it is told to the server, whoever clicks: only its caller takes hold of it, anyone else is struck.</li>
 *   <li>Taken hold of, its user's body is drawn where the path has it, both hands on the bolt; the user's own place stays by the bolt's
 *       axis. The user's screen is filmed in the third person: the leap, the grab and the whip across, then from behind the ring along the
 *       look, a circle of light where the blow would land. The left click lets go.</li>
 *   <li>Let go of, the body flies in its blue aura to the blast; the player's own camera comes back exactly as it was.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BoltFx {
    /** A bolt standing where it fell. */
    static final class Waiting {
        final int seed;
        final Vec3 foot;
        final ClientLevel level;
        final long born;
        final BoltShape shape;
        double lit;
        double litBefore;

        Waiting(int seed, Vec3 foot, ClientLevel level, long born) {
            this.seed = seed;
            this.foot = foot;
            this.level = level;
            this.born = born;
            this.shape = new BoltShape(seed);
        }
    }

    /** A bolt in its user's hands. */
    static final class Held {
        final int user;
        final int seed;
        final long born;
        final BoltClock.Run path;
        final BoltShape shape;

        Held(int user, int seed, long born, BoltClock.Run path) {
            this.user = user;
            this.seed = seed;
            this.born = born;
            this.path = path;
            this.shape = new BoltShape(seed);
        }

        double over() {
            return this.path.released() ? this.path.over() : BoltClock.MOST + 60.0;
        }
    }

    /** By their users' ids. */
    static final Map<Integer, Waiting> WAITING = new HashMap<>();
    static final Map<Integer, Held> RUNS = new HashMap<>();
    static long clock;
    /** The player's own camera type before the cutscene took it over. */
    static CameraType saved;
    /** When the last click of each kind was told to the server. */
    static long told = -100;
    static final int TELL = 8;
    static final double SEEN = 400.0;
    /** How near the bolt's trunk the look must pass to be on it (blocks). */
    static final double ON_IT = 1.3;
    /** Past this the body is not drawn on the path (it is somewhere else altogether). */
    static final double FAR_FROM_PATH = 60.0;
    /** Who the blow may be aimed at, found once a tick. */
    static List<LivingEntity> near = List.of();

    private BoltFx() {
    }

    static Held own() {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        return self == null || RUNS.isEmpty() ? null : RUNS.get(self.m_19879_());
    }

    // ------------------------------------------------------------------------------------------------------ the server's word

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        switch (m.kind()) {
            case BoltClock.FELL -> WAITING.put(m.user(), new Waiting(m.id(), new Vec3(m.x(), m.y(), m.z()), level, clock));
            case BoltClock.TAKEN -> {
                WAITING.remove(m.user());
                RUNS.put(m.user(), new Held(m.user(), m.id(), clock,
                    new BoltClock.Run(m.id(), m.x(), m.y(), m.z(), m.x() + m.ax(), m.y() + m.ay(), m.z() + m.az())));
            }
            case BoltClock.LET -> {
                Held run = RUNS.get(m.user());
                if (run != null) {
                    run.path.let(m.size(), m.x(), m.y(), m.z());
                }
            }
            default -> {
                WAITING.remove(m.user());
                RUNS.remove(m.user());
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level != null && minecraft.m_91104_()) {
            return;
        }
        clock++;
        CHANGED.clear(); // a body whose drawing was cut short is not left out of the next
        if (WAITING.isEmpty() && RUNS.isEmpty() || level == null || minecraft.f_91074_ == null) {
            restore();
            return;
        }
        LocalPlayer self = minecraft.f_91074_;
        WAITING.values().removeIf(w -> w.level != level || clock - w.born > BoltClock.HANG + 20);
        for (Map.Entry<Integer, Waiting> e : WAITING.entrySet()) {
            Waiting w = e.getValue();
            w.litBefore = w.lit;
            w.lit += ((e.getKey() == self.m_19879_() && on(self, w, 1.0F) ? 1.0 : 0.0) - w.lit) * 0.35;
        }
        RUNS.values().removeIf(r -> clock - r.born > r.over() || level.m_6815_(r.user) == null);
        Held own = own();
        near = List.of();
        if (own != null) {
            ride(self, own, clock - own.born);
            if (!own.path.released() && clock - own.born >= BoltClock.READY - 1) {
                near = level.m_45976_(LivingEntity.class, new AABB(own.path.x, own.path.y + BoltClock.HIGH, own.path.z, own.path.x,
                    own.path.y + BoltClock.HIGH, own.path.z).m_82400_(BoltClock.FAR + 8.0));
            }
        }
        cinema(minecraft);
    }

    /** One's own place this tick: up to the bolt's axis, there while it swings, along the flight and in the blast. */
    static void ride(LocalPlayer self, Held own, double t) {
        if (!self.m_6084_() || self.m_20159_() || !own.path.holds(t)) {
            return;
        }
        double[] at = new double[3];
        own.path.seat(t + 1.0, at);
        Vec3 step = new Vec3(at[0], at[1], at[2]).m_82546_(self.m_20182_());
        self.m_20334_(step.f_82479_, step.f_82480_, step.f_82481_);
        self.f_19789_ = 0.0F;
    }

    /** Whether one's own body is carried by the bolt now. */
    public static boolean riding() {
        Held own = own();
        return own != null && own.path.holds(clock - own.born);
    }

    @SubscribeEvent
    public static void steady(MovementInputUpdateEvent event) {
        if (event.getEntity() != Minecraft.m_91087_().f_91074_ || !riding()) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }

    // ------------------------------------------------------------------------------------------------------ the clicks

    /** Whether {@code self}'s look rests on {@code w}'s trunk, near enough to take hold of it, nothing standing before it. */
    static boolean on(LocalPlayer self, Waiting w, float partial) {
        Vec3 eye = self.m_20299_(partial);
        double dx = eye.f_82479_ - w.foot.f_82479_;
        double dz = eye.f_82481_ - w.foot.f_82481_;
        if (dx * dx + dz * dz > BoltClock.REACH * BoltClock.REACH) {
            return false;
        }
        Vec3 look = self.m_20252_(partial);
        double reach = BoltClock.REACH + 6.0;
        HitResult hit = Minecraft.m_91087_().f_91077_;
        if (hit != null && hit.m_6662_() != HitResult.Type.MISS) {
            reach = Math.min(reach, hit.m_82450_().m_82554_(eye) + 0.5);
        }
        double[] at = new double[2];
        for (double d = 0.0; d <= reach; d += 0.4) {
            double high = eye.f_82480_ + look.f_82480_ * d - w.foot.f_82480_;
            if (high < -0.5 || high > BoltClock.HIGH) {
                continue;
            }
            w.shape.place(0, Math.max(0.0, high), at);
            double x = dx + look.f_82479_ * d - at[0];
            double z = dz + look.f_82481_ * d - at[1];
            if (x * x + z * z < ON_IT * ON_IT) {
                return true;
            }
        }
        return false;
    }

    /** The right click on a standing bolt, and the left click that lets go of the one held; no other click while it is held. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void click(InputEvent.InteractionKeyMappingTriggered event) {
        LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || BodyLock.locked() || WAITING.isEmpty() && RUNS.isEmpty()) {
            return;
        }
        Held own = own();
        if (own != null && own.path.holds(clock - own.born)) {
            event.setCanceled(true);
            event.setSwingHand(false);
            if (event.isAttack() && !own.path.released() && clock - own.born >= BoltClock.READY) {
                tell(GomuMoves.STORM_LET);
            }
            return;
        }
        if (!event.isUseItem() || self.m_5833_()) {
            return;
        }
        for (Waiting w : WAITING.values()) {
            if (on(self, w, 1.0F)) {
                event.setCanceled(true);
                event.setSwingHand(false);
                tell(GomuMoves.STORM_TAKE);
                return;
            }
        }
    }

    private static void tell(int move) {
        if (clock - told >= TELL) {
            told = clock;
            PieceNetwork.toServer(new C2SGomu(move, true));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the cutscene's camera

    /** Whether one's own cutscene is on (third person, the camera filmed). */
    public static boolean filming() {
        return own() != null;
    }

    static void cinema(Minecraft minecraft) {
        if (!filming()) {
            restore();
            return;
        }
        if (saved == null) {
            saved = minecraft.f_91066_.m_92176_();
        }
        if (minecraft.f_91066_.m_92176_() != CameraType.THIRD_PERSON_BACK) {
            minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
        }
    }

    static void restore() {
        if (saved != null) {
            Minecraft.m_91087_().f_91066_.m_92157_(saved);
            saved = null;
        }
    }

    private static final double[] CAM = new double[3];
    private static final double[] AIM = new double[3];
    private static final double[] MID = new double[3];

    /**
     * One's own camera now: its place, kept out of the ground and every wall on the way out from what it films, and the way it looks
     * (which no wall changes, so the aim stays true); null for the player's own camera.
     */
    static Vec3[] current(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        Held own = own();
        if (own == null || entity == null || entity != minecraft.f_91074_ || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return null;
        }
        BoltClock.Run r = own.path;
        double t = clock - own.born + partial;
        Vec3 look = entity.m_20252_(partial);
        double back = r.camera(t, look.f_82479_, look.f_82480_, look.f_82481_, CAM, AIM);
        if (back >= 1.0) {
            return null;
        }
        Vec3 cam = new Vec3(CAM[0], CAM[1], CAM[2]);
        Vec3 aim = new Vec3(AIM[0], AIM[1], AIM[2]);
        Vec3 way = aim.m_82546_(cam).m_82541_();
        Vec3 from = aim;
        if (r.released() && t > r.release) {
            r.seat(t, MID);
            from = new Vec3(MID[0], MID[1] + 0.9, MID[2]);
        } else if (t >= BoltClock.GRAB + 7) {
            r.axis(t, MID);
            from = new Vec3(MID[0], MID[1], MID[2]);
        }
        if (back > 0.0) {
            Vec3 eye = entity.m_20299_(partial);
            cam = between(cam, eye.m_82546_(look.m_82490_(4.0)), back);
            from = between(from, eye, back);
            Vec3 turned = between(way, look, back);
            way = turned.m_82556_() < 1.0E-4 ? look : turned.m_82541_();
        }
        return new Vec3[] {DragonCamera.shot(entity, from, cam), way};
    }

    private static Vec3 between(Vec3 a, Vec3 b, double u) {
        return a.m_82549_(b.m_82546_(a).m_82490_(u));
    }

    /** client/dragon/DragonCamera: one's own camera through the cutscene, or null. */
    public static Vec3 camera(Entity entity, float partial) {
        Vec3[] s = current(entity, partial);
        return s == null ? null : s[0];
    }

    /** Before the original's shaking, so the blast shakes the cutscene too. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Vec3[] s = current(Minecraft.m_91087_().f_91074_, (float) event.getPartialTick());
        if (s == null) {
            return;
        }
        Vec3 to = s[1];
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat > 1.0E-4) {
            event.setYaw((float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)));
        }
        event.setPitch((float) Math.max(-90.0, Math.min(90.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)))));
    }

    /** The view widens as the ring speeds up, more as the body shoots out of it, and is back by the blast's end. */
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        Held own = own();
        if (own == null || !event.usedConfiguredFov()) {
            return;
        }
        double t = clock - own.born + event.getPartialTick();
        BoltClock.Run r = own.path;
        double kick = 8.0 * BoltClock.power(r.released() ? Math.min(t, r.release) : t);
        if (r.released() && t > r.release) {
            kick += 12.0 * Math.min(1.0, (t - r.release) / 3.0);
            kick *= Math.max(0.0, 1.0 - Math.max(0.0, t - r.hit()) / 12.0);
        }
        if (kick > 0.01) {
            event.setFOV(event.getFOV() + kick);
        }
    }

    /** Whether {@code entity} holds a bolt: drawn however far off its own place it is (mixin/client/FarBodyMixin). */
    public static boolean inOne(Entity entity) {
        return !RUNS.isEmpty() && RUNS.containsKey(entity.m_19879_());
    }

    // ------------------------------------------------------------------------------------------------------ the drawing

    static final class Writer implements FireMesh.Sink {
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

    static final Writer SINK = new Writer();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || WAITING.isEmpty() && RUNS.isEmpty()) {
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
        double now = clock + partial;
        SINK.buffer = buffers.m_6299_(type);
        PrismPass.begin(FireMesh.quality);
        try {
            for (Waiting w : WAITING.values()) {
                Vec3 at = w.foot.m_82546_(cam);
                double age = now - w.born;
                if (w.level == level && age < BoltClock.HANG && at.m_82556_() < SEEN * SEEN) {
                    BoltArt.waiting(SINK, w.shape, at.f_82479_, at.f_82480_, at.f_82481_, age, BoltClock.HANG - age,
                        w.litBefore + (w.lit - w.litBefore) * partial);
                }
            }
            for (Held r : RUNS.values()) {
                double t = now - r.born;
                if (t < r.over() && cam.m_82557_(new Vec3(r.path.x, r.path.y, r.path.z)) < SEEN * SEEN) {
                    draw(r, t, cam);
                }
            }
            Held own = own();
            if (own != null && !own.path.released() && now - own.born >= BoltClock.READY) {
                mark(minecraft.f_91074_, own, now - own.born, partial, cam);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the lightning in Gear 5's hands could not be drawn", failure);
            WAITING.clear();
            RUNS.clear();
        }
        buffers.m_109912_(type);
        PrismPass.finish(buffers, pose);
        SINK.buffer = null;
    }

    private static final double[] V = new double[3];

    static void draw(Held held, double t, Vec3 cam) {
        BoltClock.Run r = held.path;
        double ex = cam.f_82479_;
        double ey = cam.f_82480_;
        double ez = cam.f_82481_;
        BoltArt.clouds(r, t, ex, ey, ez, held.seed);
        BoltArt.swept(SINK, r, t, ex, ey, ez, 1.0, held.seed);
        BoltArt.held(SINK, r, held.shape, t, ex, ey, ez, 1.0);
        if (t >= BoltClock.GRAB && t < BoltClock.GRAB + 12) {
            r.vertex(BoltClock.GRAB, V);
            BoltArt.grabbed(SINK, V[0] - ex, V[1] - ey, V[2] - ez, t - BoltClock.GRAB, held.seed);
        }
        BoltArt.flight(SINK, r, t, ex, ey, ez, held.seed);
        if (r.released()) {
            BoltArt.blast(SINK, r.toX - ex, r.toY - ey, r.toZ - ez, t - r.hit(), BoltClock.reach(BoltClock.power(r.release)), held.seed);
        }
    }

    /** The circle of light where the blow would land: found as server/StormBolt finds it, for its user's eyes alone. */
    static void mark(LocalPlayer self, Held own, double t, float partial, Vec3 cam) {
        Vec3 look = self.m_20252_(partial);
        own.path.sight(t, look.f_82479_, look.f_82480_, look.f_82481_, V);
        Vec3 from = new Vec3(V[0], V[1], V[2]).m_82549_(look.m_82490_(BoltClock.BEHIND));
        Vec3 best = from.m_82549_(look.m_82490_(BoltClock.FAR));
        HitResult wall = self.m_9236_().m_45547_(new ClipContext(from, best, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, self));
        double reach = BoltClock.FAR;
        if (wall.m_6662_() == HitResult.Type.BLOCK) {
            best = wall.m_82450_();
            reach = best.m_82554_(from);
        }
        double score = Double.MAX_VALUE;
        for (LivingEntity body : near) {
            if (body == self || !body.m_6084_() || body.m_5833_() || body.m_20145_()) {
                continue;
            }
            Vec3 rel = body.m_20318_(partial).m_82520_(0.0, body.m_20206_() * 0.5, 0.0).m_82546_(from);
            double along = rel.m_82526_(look);
            double of = BoltClock.aimed(along, rel.m_82546_(look.m_82490_(along)).m_82553_(), body.m_20205_(), reach);
            if (of < score) {
                score = of;
                best = from.m_82549_(rel);
            }
        }
        Vec3 at = best.m_82546_(cam);
        BoltArt.mark(SINK, at.f_82479_, at.f_82480_, at.f_82481_, t, BoltClock.power(t));
    }

    // ------------------------------------------------------------------------------------------------------ the body

    /** What the body's drawing changed, put back after it. */
    static final class Changed {
        Vec3 by;
        double[] turn;
        float[] turns;
    }

    private static final Map<Player, Changed> CHANGED = new IdentityHashMap<>();

    /** The user's body where the path has it, its own up turned along the way its head points, its chest the way the path faces it. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void body(RenderPlayerEvent.Pre event) {
        if (RUNS.isEmpty() || event.isCanceled()) {
            return;
        }
        Player player = event.getEntity();
        Held r = RUNS.get(player.m_19879_());
        if (r == null || CHANGED.containsKey(player)) {
            return;
        }
        float partial = event.getPartialTick();
        double t = clock + partial - r.born;
        if (t < 0.0 || !r.path.holds(t)) {
            return;
        }
        double[] b = new double[8];
        r.path.body(t, b);
        Vec3 by = new Vec3(b[0], b[1], b[2]).m_82546_(player.m_20318_(partial));
        if (by.m_82556_() > FAR_FROM_PATH * FAR_FROM_PATH) {
            return;
        }
        Changed c = new Changed();
        c.by = by;
        c.turn = BoltClock.turn(BoltClock.axes(b));
        c.turns = new float[] {player.f_20883_, player.f_20884_, player.f_20885_, player.f_20886_, player.m_146909_(), player.f_19860_};
        event.getPoseStack().m_85837_(by.f_82479_, by.f_82480_, by.f_82481_);
        event.getPoseStack().m_252781_(turned(c.turn, 1.0));
        player.f_20883_ = 0.0F;
        player.f_20884_ = 0.0F;
        player.f_20885_ = 0.0F;
        player.f_20886_ = 0.0F;
        player.m_146926_(0.0F);
        player.f_19860_ = 0.0F;
        CHANGED.put(player, c);
    }

    private static Quaternionf turned(double[] turn, double way) {
        return new Quaternionf().rotationAxis((float) (turn[0] * way), (float) turn[1], (float) turn[2], (float) turn[3]);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void bodyAfter(RenderPlayerEvent.Post event) {
        Changed c = CHANGED.isEmpty() ? null : CHANGED.remove(event.getEntity());
        if (c == null) {
            return;
        }
        Player player = event.getEntity();
        event.getPoseStack().m_252781_(turned(c.turn, -1.0));
        event.getPoseStack().m_85837_(-c.by.f_82479_, -c.by.f_82480_, -c.by.f_82481_);
        player.f_20883_ = c.turns[0];
        player.f_20884_ = c.turns[1];
        player.f_20885_ = c.turns[2];
        player.f_20886_ = c.turns[3];
        player.m_146926_(c.turns[4]);
        player.f_19860_ = c.turns[5];
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        WAITING.clear();
        RUNS.clear();
        CHANGED.clear();
        near = List.of();
        restore();
    }
}
