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
package com.hexhaki.piece.client.ushi;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.UshiMoves;
import com.hexhaki.piece.server.UshiServer;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.sixpowers.SixArt;
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiArt;
import com.hexhaki.piece.ushi.UshiBodies;
import com.hexhaki.piece.ushi.UshiRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Ushi Ushi no Mi on every client: the Kaku hybrid drawn in place of each player who is it (its GeckoLib model, client/ushi/
 * KakuRenderer, posed by ushi/KakuRig: its idle, walk and run by how fast the body goes, the move's own clip over them, turned the way
 * the player looks), grown out of the body as it comes and shrunk back into it as it goes; one's own camera pulled back to see the
 * whole hybrid ({@link #camera}, from client/dragon/DragonCamera) and the hands hidden in first person. The moves' effects
 * (server/UshiMoves, S2CUoFx 760 to 769) are drawn as 3D geometry (ushi/UshiArt, sixpowers/SixArt's Yoru blades), the neck sweep's amber
 * trail following the model's own muzzle.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class UshiFx {
    /** One's own camera behind the hybrid's eyes (blocks), on the look's own line so the crosshair stays true. */
    static final double BACK = 10.0;
    /** Effects farther than this from the camera are not drawn (blocks). */
    static final double FAR = 96.0;

    /** A hybrid seen: when it came (client ticks), when it began to go (-1 not), the move it plays, its stand-in for GeckoLib. */
    static final class Entry {
        long since;
        long leaving = -1;
        int clip = -1;
        double from;
        double to;
        long start;
        double inFrom;
        double lastWeight;
        final KakuRenderer.Body body = new KakuRenderer.Body();
        /** Its walking and running cycles, carried on tick by tick (a change of pace never jumps them). */
        final com.hexhaki.piece.anim.Gait gait = new com.hexhaki.piece.anim.Gait();
    }

    record Puff(Vec3 at, double radius, long born, int seed) {
    }

    record Ring(Vec3 at, Vec3 d, double size, long born, int seed) {
    }

    record Dash(Vec3 at, Vec3 d, long born, int seed) {
    }

    record Slam(Vec3 at, double radius, int rgb, long born, int seed) {
    }

    record Cut(Vec3 at, Vec3 d, long born, int seed) {
    }

    static final class Blade {
        final int seed;
        final Vec3 from;
        final Vec3 d;
        final double width;
        final double reach;
        final boolean hybrid;
        /** Armament Haki on as it was thrown: the blade's air steel-blue (Six Powers' own). */
        final boolean haki;
        final long born;
        final double[] frame;
        long ended = -1;

        Blade(int seed, Vec3 from, Vec3 d, double width, double reach, boolean hybrid, boolean haki, long born) {
            this.seed = seed;
            this.haki = haki;
            this.from = from;
            this.d = d;
            this.width = width;
            this.reach = reach;
            this.hybrid = hybrid;
            this.born = born;
            this.frame = Rankyaku.frame(d.f_82479_, d.f_82480_, d.f_82481_);
        }
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    static final List<Puff> PUFFS = new ArrayList<>();
    static final List<Ring> RINGS = new ArrayList<>();
    static final List<Ring> PRESSURES = new ArrayList<>();
    static final List<Dash> DASHES = new ArrayList<>();
    static final List<Slam> SLAMS = new ArrayList<>();
    static final List<Cut> CUTS = new ArrayList<>();
    static final Map<Integer, Blade> BLADES = new HashMap<>();
    static final int MOST = 48;
    static long clock;
    private static boolean kitAdded;
    private static boolean fromFirstPerson;
    private static int seeds;

    private UshiFx() {
    }

    /** Whether one's own player is the hybrid now (the panel lists the hybrid's moves). */
    public static boolean selfHybrid() {
        Player self = Minecraft.m_91087_().f_91074_;
        Entry e = self == null ? null : ENTRIES.get(self.m_19879_());
        return e != null && e.leaving < 0;
    }

    static <T> void add(List<T> list, T item) {
        if (list.size() >= MOST) {
            list.remove(0);
        }
        list.add(item);
    }

    /** client/dragon/UoFx hands on the Ushi Ushi no Mi's messages (760 to 779). */
    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case UshiServer.FORM -> form(m, at);
            case UshiMoves.CLIP -> {
                Entry e = ENTRIES.get(m.user());
                if (e != null) {
                    e.inFrom = e.clip >= 0 ? e.lastWeight : 0.0;
                    e.clip = m.id();
                    e.from = m.bx();
                    e.to = m.by();
                    e.start = clock;
                }
            }
            case UshiMoves.RING -> add(RINGS, new Ring(at, unit(a), m.size(), clock, m.id()));
            case UshiMoves.PRESSURE -> add(PRESSURES, new Ring(at, unit(a), m.size(), clock, m.id()));
            case UshiMoves.DASH -> add(DASHES, new Dash(at, unit(a), clock, m.id()));
            case UshiMoves.SLAM -> add(SLAMS, new Slam(at, m.size(), ground(at), clock, m.id()));
            case UshiMoves.CUT -> add(CUTS, new Cut(at, unit(a), clock, m.id()));
            case UshiMoves.BLADE -> {
                if (BLADES.size() < MOST) {
                    BLADES.put(m.id(), new Blade(m.id(), at, unit(a), m.bx(), m.size(), m.by() > 0.5F, m.bz() > 0.5F, clock));
                }
            }
            case UshiMoves.BLADE_END -> {
                Blade b = BLADES.get(m.id());
                if (b != null && b.ended < 0) {
                    b.ended = clock;
                }
            }
            default -> {
            }
        }
    }

    static Vec3 unit(Vec3 v) {
        return v.m_82556_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : v.m_82541_();
    }

    /** The colour of the ground under {@code at} (its map colour), for the axe kick's dust. */
    static int ground(Vec3 at) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return 0x8A7054;
        }
        try {
            BlockPos pos = new BlockPos((int) Math.floor(at.f_82479_), (int) Math.floor(at.f_82480_ - 0.2), (int) Math.floor(at.f_82481_));
            int rgb = level.m_8055_(pos).m_284242_(level, pos).f_283871_;
            return rgb == 0 ? 0x8A7054 : rgb;
        } catch (RuntimeException failure) {
            return 0x8A7054;
        }
    }

    /** The form changed: the hybrid seen (or let go), the body resized, the dust puffed, one's own camera put where it belongs. */
    static void form(S2CUoFx m, Vec3 at) {
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        boolean hybrid = m.bx() > 0.5F;
        boolean self = minecraft.f_91074_ != null && minecraft.f_91074_.m_19879_() == m.user();
        Entry e = ENTRIES.get(m.user());
        if (hybrid) {
            if (e == null || e.leaving >= 0) {
                e = new Entry();
                ENTRIES.put(m.user(), e);
            }
            e.since = clock - m.ticks();
        } else if (e != null) {
            e.leaving = m.by() > 0.5F ? clock : clock - UshiRules.GROW;
        }
        UshiBodies.client(m.user(), hybrid);
        Entity entity = level == null ? null : level.m_6815_(m.user());
        if (entity != null) {
            entity.m_6210_();
        }
        if (m.by() > 0.5F) {
            add(PUFFS, new Puff(at, hybrid ? 1.7 : 1.1, clock, ++seeds));
        }
        if (self) {
            if (hybrid && m.ticks() == 0 && minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
                minecraft.f_91066_.m_92157_(CameraType.THIRD_PERSON_BACK);
                fromFirstPerson = true;
            } else if (!hybrid) {
                if (fromFirstPerson && minecraft.f_91066_.m_92176_() == CameraType.THIRD_PERSON_BACK) {
                    minecraft.f_91066_.m_92157_(CameraType.FIRST_PERSON);
                }
                fromFirstPerson = false;
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!kitAdded) {
            kitAdded = true;
            ClientKits.KITS.put(Fruit.USHI, new UshiClient());
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        Iterator<Map.Entry<Integer, Entry>> it = ENTRIES.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Integer, Entry> e = it.next();
            boolean gone = e.getValue().leaving >= 0 && clock - e.getValue().leaving > UshiRules.GROW;
            if (gone || !(level.m_6815_(e.getKey()) instanceof Player)) {
                if (!gone) {
                    UshiBodies.client(e.getKey(), false);
                }
                it.remove();
            }
        }
        PUFFS.removeIf(p -> clock - p.born() > UshiArt.PUFF_LIFE);
        RINGS.removeIf(p -> clock - p.born() > UshiArt.RING_LIFE);
        PRESSURES.removeIf(p -> clock - p.born() > UshiArt.PRESSURE_LIFE);
        DASHES.removeIf(p -> clock - p.born() > UshiArt.DASH_LIFE);
        SLAMS.removeIf(p -> clock - p.born() > UshiArt.SLAM_LIFE);
        CUTS.removeIf(p -> clock - p.born() > 8);
        BLADES.values().removeIf(b -> b.ended >= 0 && clock - b.ended > 4 || clock - b.born > 60);
    }

    // ------------------------------------------------------------------------------------------------------ the hybrid drawn

    /** The model's scale for {@code e} now (growing out of the body, or shrinking back into it). */
    static double scale(Entry e, float partial) {
        if (e.leaving >= 0) {
            return UshiRules.scale(clock - e.leaving + partial, false);
        }
        return UshiRules.scale(clock - e.since + partial, true);
    }

    /** The weight and time of {@code e}'s move now (the jab's end held and blended back to idle). */
    static double[] action(Entry e, KakuRig rig, float partial) {
        if (e.clip < 0 || e.clip >= UshiRules.CLIPS.length) {
            return null;
        }
        double elapsed = (clock - e.start + partial) / 20.0;
        double t = e.from + elapsed;
        double over = t - e.to;
        double in = e.from <= 1.0E-6 && e.inFrom <= 0.0 ? smooth(elapsed / 0.1) : e.inFrom + (1.0 - e.inFrom) * smooth(elapsed / 0.08);
        double out = over <= 0.0 ? 1.0 : 1.0 - smooth(over / UshiRules.BLEND_OUT);
        double w = Math.min(in, out);
        if (w <= 0.0) {
            e.clip = -1;
            e.lastWeight = 0.0;
            return null;
        }
        e.lastWeight = w;
        return new double[] {Math.min(t, e.to), w};
    }

    static double smooth(double x) {
        double u = Math.max(0.0, Math.min(1.0, x));
        return u * u * (3.0 - 2.0 * u);
    }

    /** The yaw the hybrid is drawn at: the way its player looks (as its moves are struck). */
    static float yaw(Player player, float partial) {
        return player.f_20886_ + (float) wrap(player.f_20885_ - player.f_20886_) * partial;
    }

    static double wrap(double degrees) {
        double d = degrees % 360.0;
        return d >= 180.0 ? d - 360.0 : d < -180.0 ? d + 360.0 : d;
    }

    /** {@code e}'s pose this frame. */
    static java.util.Map<String, double[]> pose(Entry e, KakuRig rig, Player player, float partial) {
        KakuRig.State s = new KakuRig.State();
        s.seconds = (player.f_19797_ + partial) / 20.0;
        double dx = player.m_20185_() - player.f_19790_;
        double dz = player.m_20189_() - player.f_19792_;
        e.gait.advance(player.f_19797_, Math.sqrt(dx * dx + dz * dz), KakuRig.WALK_SPEED, 0.6, 1.5, KakuRig.RUN_SPEED, 0.8, 1.4);
        s.speed = e.gait.speed(partial);
        s.walkTime = e.gait.walk(partial);
        s.runTime = e.gait.run(partial);
        double[] act = action(e, rig, partial);
        if (act != null) {
            s.action = UshiRules.CLIPS[e.clip];
            s.actionTime = act[0];
            s.actionWeight = act[1];
        }
        return rig.pose(s);
    }

    /** A hybrid player: drawn as the hybrid, never as the human (in the world, and small in the inventory's portrait). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hideHuman(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Entry e = ENTRIES.get(player.m_19879_());
        KakuRig rig = KakuRig.get();
        if (e == null || rig == null) {
            return;
        }
        float partial = event.getPartialTick();
        double scale = scale(e, partial);
        if (e.leaving >= 0 && clock - e.leaving + partial >= UshiRules.GROW) {
            return; // all the way back: the human is drawn
        }
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        boolean world = com.hexhaki.fx.client.FxDraw.world(pose, 0.0F, 0.0F, 0.0F).m_82554_(player.m_20318_(partial)
            .m_82546_(com.hexhaki.fx.client.FxDraw.camera().m_90583_())) < 8.0;
        try {
            e.body.pose = pose(e, rig, player, partial);
            e.body.overlay = com.hexhaki.piece.client.FormHurt.of(player);
            e.body.tick = player.f_19797_ + partial;
            pose.m_85836_();
            float s = (float) (world ? scale : UshiRules.HUMAN_SHARE);
            pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - (world ? yaw(player, partial) : player.f_20883_)));
            pose.m_85841_(s, s, s);
            KakuRenderer.draw(pose, e.body, event.getMultiBufferSource(), event.getPackedLight());
            pose.m_85849_();
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the giraffe hybrid could not be drawn", failure);
        }
    }

    /** In first person the hybrid's own hands are not the player's: none drawn. */
    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        if (selfHybrid()) {
            event.setCanceled(true);
        }
    }

    /**
     * One's own third-person camera as the hybrid (client/dragon/DragonCamera.position asks): {@link #BACK} blocks behind its eyes along
     * the look's own line, gliding out as the body grows and stopping short of any block between; null otherwise.
     */
    public static Vec3 camera(Entity entity, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (ENTRIES.isEmpty() || entity == null || entity != minecraft.f_91074_) {
            return null;
        }
        Entry e = ENTRIES.get(entity.m_19879_());
        CameraType type = minecraft.f_91066_.m_92176_();
        if (e == null || type == CameraType.FIRST_PERSON) {
            return null;
        }
        double grown = (scale(e, partial) - UshiRules.HUMAN_SHARE) / (1.0 - UshiRules.HUMAN_SHARE);
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        if (type == CameraType.THIRD_PERSON_FRONT) {
            look = look.m_82490_(-1.0);
        }
        double back = 4.0 + (BACK - 4.0) * Math.max(0.0, Math.min(1.0, grown));
        return com.hexhaki.piece.client.dragon.DragonCamera.shoulder(entity, eye, look, back, type == CameraType.THIRD_PERSON_FRONT);
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
        UshiBodies.clear();
        PUFFS.clear();
        RINGS.clear();
        PRESSURES.clear();
        DASHES.clear();
        SLAMS.clear();
        CUTS.clear();
        BLADES.clear();
        fromFirstPerson = false;
    }

    // ------------------------------------------------------------------------------------------------------ the effects drawn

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

    static boolean empty() {
        return PUFFS.isEmpty() && RINGS.isEmpty() && PRESSURES.isEmpty() && DASHES.isEmpty() && SLAMS.isEmpty() && CUTS.isEmpty()
            && BLADES.isEmpty() && !sweeping();
    }

    static boolean sweeping() {
        for (Entry e : ENTRIES.values()) {
            if (e.clip == UshiRules.CLIP_SWEEP) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || empty()) {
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
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: an Ushi Ushi no Mi move could not be drawn", failure);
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
        for (Puff p : PUFFS) {
            if (!far(p.at(), cam)) {
                UshiArt.puff(SINK, p.at().f_82479_ - cx, p.at().f_82480_ - cy, p.at().f_82481_ - cz, p.radius(), clock - p.born() + partial, p.seed());
            }
        }
        for (Ring r : RINGS) {
            if (!far(r.at(), cam)) {
                UshiArt.ring(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_, r.d().f_82481_,
                    r.size(), clock - r.born() + partial, r.seed());
            }
        }
        for (Ring r : PRESSURES) {
            if (!far(r.at(), cam)) {
                UshiArt.pressure(SINK, r.at().f_82479_ - cx, r.at().f_82480_ - cy, r.at().f_82481_ - cz, r.d().f_82479_, r.d().f_82480_,
                    r.d().f_82481_, clock - r.born() + partial, r.seed());
            }
        }
        for (Dash d : DASHES) {
            if (!far(d.at(), cam)) {
                UshiArt.dash(SINK, d.at().f_82479_ - cx, d.at().f_82480_ - cy, d.at().f_82481_ - cz, d.d().f_82479_, d.d().f_82481_,
                    clock - d.born() + partial, d.seed());
            }
        }
        for (Slam s : SLAMS) {
            if (!far(s.at(), cam)) {
                UshiArt.slam(SINK, s.at().f_82479_ - cx, s.at().f_82480_ - cy, s.at().f_82481_ - cz, s.radius(), s.rgb(), clock - s.born() + partial,
                    s.seed());
            }
        }
        for (Cut c : CUTS) {
            if (!far(c.at(), cam)) {
                double[] f = Rankyaku.frame(c.d().f_82479_, c.d().f_82480_, c.d().f_82481_);
                SixArt.cut(SINK, c.at().f_82479_ - cx, c.at().f_82480_ - cy, c.at().f_82481_ - cz, c.d().f_82479_, c.d().f_82480_, c.d().f_82481_,
                    f[0], f[1], f[2], clock - c.born() + partial, false, c.seed());
            }
        }
        for (Blade b : BLADES.values()) {
            double age = clock - b.born + partial;
            double run = Math.min(b.reach, UshiRules.BLADE_SPEED * age);
            Vec3 at = b.from.m_82549_(b.d.m_82490_(run));
            if (far(at, cam)) {
                continue;
            }
            double fade = b.ended >= 0 ? (clock - b.ended + partial) / 4.0 : run >= b.reach ? (age - b.reach / UshiRules.BLADE_SPEED) / 4.0 : 0.0;
            // the Six Powers' own blade since 6.2.2: Yoru's outline laid flat and made of pale-blue air (steel-blue with Armament)
            SixArt.yoru(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, b.d.f_82479_, b.d.f_82480_, b.d.f_82481_, b.frame[0], b.frame[1],
                b.frame[2], b.width, age, Math.max(0.0, Math.min(1.0, fade)), b.haki, b.seed);
        }
        trails(level, cx, cy, cz, partial);
    }

    /** The neck sweep's amber trail behind each sweeping hybrid's muzzle, through the muzzle's places over the last moments of its clip. */
    static void trails(ClientLevel level, double cx, double cy, double cz, float partial) {
        KakuRig rig = KakuRig.get();
        if (rig == null) {
            return;
        }
        int n = 8;
        double[] pts = new double[n * 3];
        for (Map.Entry<Integer, Entry> en : ENTRIES.entrySet()) {
            Entry e = en.getValue();
            if (e.clip != UshiRules.CLIP_SWEEP || !(level.m_6815_(en.getKey()) instanceof Player player)) {
                continue;
            }
            double t = e.from + (clock - e.start + partial) / 20.0;
            if (t < UshiRules.SWEEP_FROM || t > UshiRules.SWEEP_TO + 0.15) {
                continue;
            }
            double alpha = t > UshiRules.SWEEP_TO ? 1.0 - (t - UshiRules.SWEEP_TO) / 0.15 : Math.min(1.0, (t - UshiRules.SWEEP_FROM) / 0.05);
            Vec3 feet = player.m_20318_(partial);
            float yaw = yaw(player, partial);
            int k = 0;
            for (int i = 0; i < n; i++) {
                double ti = Math.max(UshiRules.SWEEP_FROM - 0.02, Math.min(UshiRules.SWEEP_TO, t) - i * 0.025);
                double[] p = KakuRig.place(rig.point(UshiRules.SWEEP, ti, "head", KakuRig.NOSE), yaw, 1.0);
                pts[k++] = feet.f_82479_ + p[0] - cx;
                pts[k++] = feet.f_82480_ + p[1] - cy;
                pts[k++] = feet.f_82481_ + p[2] - cz;
            }
            UshiArt.trail(SINK, pts, n, 0.9, 0.85 * alpha);
        }
    }
}
