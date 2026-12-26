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
package com.hexhaki.piece.client.horo;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.fx.Tumbles;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.horo.HoroArt;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.HoroMoves;
import com.hexhaki.piece.style.StyleShow;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Horo Horo no Mi as every client sees it (server/HoroMoves sends S2CUoFx kinds 220 to 239; client/dragon/UoFx hands them here), drawn
 * once a frame after the particles through the game's own debugQuads type (alpha blended, depth tested, no culling; never additive, which
 * some devices draw opaque), eye-centred (horo/HoroArt, horo/AstralArt): Negative Hollows flying, bending toward whom they are after by the
 * server's own rule, mist where they have been; whoever they pass through and the despair over them (following the body, over it when it lies
 * down); Mini Hollows flying to their foes and clinging; the Toku Hollow blown up between the hands, drifting, swelling; bursts; Ghost
 * Network's watchers circling their user; Astral Projection's spirit (the user's own body, ghost-white and see-through: the player is not
 * drawn the game's way meanwhile), the body it left standing and the thread between them. The attack button is given back to the game's punch.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HoroFx {
    private static long clock;
    private static boolean kitAdded;

    /** How many of its last places a flying ghost's mist hangs on. */
    private static final int WAKE = 9;

    /** A ghost flying: whom it is after (-1 no one), how sharply it turns, its head, how long, since when; where it is and was, its step a tick. */
    static final class Flight {
        final int after;
        final double turn;
        final double size;
        final int ticks;
        final long born;
        final double[] step;
        /** Its last places, the newest first (x, y, z each), and how many of them there are. */
        final double[] wake = new double[WAKE * 3];
        int been = 1;
        /** When it stopped to swell, and for how long (the Toku Hollow; -1: not). */
        long swells = -1;
        int fuse = 1;

        Flight(Vec3 from, Vec3 step, int after, double turn, double size, int ticks, long born) {
            this.after = after;
            this.turn = turn;
            this.size = size;
            this.ticks = ticks;
            this.born = born;
            this.step = new double[] {step.f_82479_, step.f_82480_, step.f_82481_};
            this.wake[0] = from.f_82479_;
            this.wake[1] = from.f_82480_;
            this.wake[2] = from.f_82481_;
        }

        /** One tick on: bent toward whom it is after as the server bends it, then along its step. */
        void tick(ClientLevel level) {
            if (this.swells >= 0) {
                return;
            }
            if (this.after >= 0 && level.m_6815_(this.after) instanceof LivingEntity body && body.m_6084_()) {
                HoroArt.turn(this.step, body.m_20185_() - this.wake[0], body.m_20186_() + body.m_20206_() * 0.5 - this.wake[1], body.m_20189_() - this.wake[2], this.turn);
            }
            System.arraycopy(this.wake, 0, this.wake, 3, this.wake.length - 3);
            this.wake[0] += this.step[0];
            this.wake[1] += this.step[1];
            this.wake[2] += this.step[2];
            this.been = Math.min(WAKE, this.been + 1);
        }

        /** Where it is {@code partial} into this tick (one of x, y, z). */
        double now(int axis, float partial) {
            double was = this.been > 1 ? this.wake[3 + axis] : this.wake[axis];
            return was + (this.wake[axis] - was) * (this.swells >= 0 ? 1.0 : partial);
        }
    }

    /** The Toku Hollow being blown up between its user's hands: its head, since when, how long. */
    record Blown(int user, double size, long born, int ticks) {
    }

    /** Despair over a body: since when, how long. */
    record Gloom(long born, int ticks) {
    }

    /** A Mini Hollow: whose, from, where it waits with no one to cling to, whom it clings to (-1 no one), its head, life, since when. */
    record Mini(int user, Vec3 from, Vec3 rest, int target, double size, int life, long born) {
    }

    /** What a burst is: a small ghost's, the Toku Hollow's, somebody passed through, a spirit off, a spirit home, the network's first look. */
    static final int POP = 0;
    static final int BOOM = 1;
    static final int PASS = 2;
    static final int LEAVE = 3;
    static final int HOME = 4;
    static final int SENSE = 5;
    private static final double[] LIFE = {HoroArt.POP_LIFE, HoroArt.BOOM_LIFE, HoroArt.PASS_LIFE, HoroArt.LEAVE_LIFE, HoroArt.POP_LIFE, HoroArt.SENSE_LIFE};

    /** A burst: what, where, its way, how big, since when. */
    record Burst(int what, Vec3 at, Vec3 way, double size, int seed, long born) {
    }

    /** Ghost Network round a user: since when, how long. */
    record Watch(long born, int ticks) {
    }

    /** Astral Projection: where the body stands (its feet), its facing (degrees), since when, how long. */
    record Astral(Vec3 feet, float yaw, long born, int ticks) {
    }

    static final int MOST = 64;
    static final Map<Integer, Flight> FLIGHTS = new HashMap<>();
    static final Map<Integer, Gloom> GLOOMS = new HashMap<>();
    static final Map<Integer, Mini> MINIS = new HashMap<>();
    static final Map<Integer, Flight> TOKUS = new HashMap<>();
    static final Map<Integer, Blown> BLOWN = new HashMap<>();
    private static final List<Burst> BURSTS = new ArrayList<>();
    static final Map<Integer, Watch> WATCHES = new HashMap<>();
    static final Map<Integer, Astral> ASTRALS = new HashMap<>();
    static final double FAR = 160.0;

    private HoroFx() {
    }

    static <T> void put(Map<Integer, T> map, int key, T value) {
        if (map.size() < MOST || map.containsKey(key)) {
            map.put(key, value);
        }
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case HoroMoves.GHOST -> put(FLIGHTS, m.id(), new Flight(at, a, (int) m.bx(), HoroMoves.GHOST_TURN, m.size(), m.ticks(), clock));
            case HoroMoves.DESPAIR -> {
                put(GLOOMS, m.id(), new Gloom(clock, m.ticks()));
                double tall = m.bx();
                if (a.m_82556_() > 1.0E-6) {
                    burst(PASS, at.m_82520_(0.0, -0.45 * tall, 0.0), a.m_82541_(), Math.max(0.7, 0.55 * tall), m.id());
                }
            }
            case HoroMoves.MINI -> put(MINIS, m.id(), new Mini(m.user(), at, a, (int) m.bx(), m.size(), m.ticks(), clock));
            case HoroMoves.MINI_POP -> {
                MINIS.remove(m.id());
                if (m.bx() < 0.5) {
                    burst(POP, at, Vec3.f_82478_, 1.0, m.id());
                }
            }
            case HoroMoves.TOKU -> {
                BLOWN.remove(m.id());
                if (m.bx() < -1.5) {
                    put(BLOWN, m.id(), new Blown(m.user(), m.size(), clock, m.ticks()));
                } else {
                    put(TOKUS, m.id(), new Flight(at, a, (int) m.bx(), HoroMoves.TOKU_TURN, m.size(), m.ticks(), clock));
                }
            }
            case HoroMoves.TOKU_BOOM -> {
                BLOWN.remove(m.id());
                if (m.bx() > 1.5) {
                    Flight toku = TOKUS.get(m.id());
                    if (toku != null) {
                        toku.swells = toku.swells < 0 ? clock : toku.swells;
                        toku.fuse = Math.max(1, (int) (clock - toku.swells) + m.ticks());
                    }
                } else {
                    TOKUS.remove(m.id());
                    if (m.bx() < 0.5) {
                        burst(BOOM, at, Vec3.f_82478_, m.size() * 0.72, m.id());
                    }
                }
            }
            case HoroMoves.NETWORK -> {
                if (m.ticks() > 0) {
                    put(WATCHES, m.user(), new Watch(clock, m.ticks()));
                    burst(SENSE, at.m_82520_(0.0, 1.0, 0.0), Vec3.f_82478_, 1.0, m.user());
                } else {
                    WATCHES.remove(m.user());
                }
            }
            case HoroMoves.ASTRAL -> {
                if (m.ticks() > 0) {
                    put(ASTRALS, m.user(), new Astral(at, m.ax(), clock, m.ticks()));
                    burst(LEAVE, at.m_82520_(0.0, 1.0, 0.0), Vec3.f_82478_, 1.0, m.user());
                } else if (ASTRALS.remove(m.user()) != null) {
                    burst(HOME, at.m_82520_(0.0, 1.0, 0.0), Vec3.f_82478_, 1.0, m.user());
                }
            }
            default -> {
            }
        }
    }

    static void burst(int what, Vec3 at, Vec3 way, double size, int seed) {
        if (BURSTS.size() >= MOST) {
            BURSTS.remove(0);
        }
        BURSTS.add(new Burst(what, at, way, size, seed, clock));
    }

    /** Whether {@code id} is out of their body as a spirit now (the game does not draw them: the spirit is drawn here). */
    static boolean spirit(int id) {
        return ASTRALS.containsKey(id);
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
            ClientKits.KITS.put(Fruit.HORO, new HoroClient()); // the original has no client kit for it
        }
        if (FLIGHTS.isEmpty() && GLOOMS.isEmpty() && MINIS.isEmpty() && TOKUS.isEmpty() && BLOWN.isEmpty() && BURSTS.isEmpty() && WATCHES.isEmpty()
            && ASTRALS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        FLIGHTS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 1);
        GLOOMS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 1 || entity(level, e.getKey()) == null);
        MINIS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().life + 20);
        TOKUS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 20);
        BLOWN.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 10);
        for (Flight f : FLIGHTS.values()) {
            f.tick(level);
        }
        for (Flight t : TOKUS.values()) {
            t.tick(level);
        }
        BURSTS.removeIf(b -> clock - b.born > LIFE[b.what] + 1);
        WATCHES.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 1 || entity(level, e.getKey()) == null);
        ASTRALS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 40);
    }

    static Entity entity(ClientLevel level, int id) {
        return level.m_6815_(id);
    }

    /** The attack button the game's own punch with the Horo fruit (the original's fruit keys take it). */
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST, receiveCanceled = true)
    public static void punch(net.minecraftforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        if (!event.isAttack() || !event.isCanceled()) {
            return;
        }
        net.minecraft.client.player.LocalPlayer self = Minecraft.m_91087_().f_91074_;
        if (self == null || spirit(self.m_19879_()) || !com.hexhaki.fruit.client.FruitClient.active()
            || com.hexhaki.fruit.client.FruitClient.fruit(self.m_19879_()) != Fruit.HORO || !self.m_21205_().m_41619_()) {
            return;
        }
        event.setCanceled(false);
        event.setSwingHand(true);
    }

    /** A spirit is not drawn the game's way (no armour floating about): {@link #spirits} draws it. */
    @SubscribeEvent
    public static void asSpirit(RenderPlayerEvent.Pre event) {
        if (!ASTRALS.isEmpty() && spirit(event.getEntity().m_19879_())) {
            event.setCanceled(true);
        }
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

    /**
     * A body's skin (the spirit's and the one left behind) through the game's translucent entity type: the spirit full bright, the body
     * lit by the world where it stands and shaded by its faces' normals, as the game lights a player.
     */
    static final class SkinWriter implements AstralArt.Skin {
        MultiBufferSource.BufferSource buffers;
        final float[] m = new float[12];
        final float[] n = new float[9];
        RenderType type;
        VertexConsumer out;
        int light = 0xF000F0;
        /** The spirit's red flash when it is hurt (client/FormHurt); none on the body left behind. */
        int overlay = net.minecraft.client.renderer.texture.OverlayTexture.f_118083_;
        boolean shaded;

        void use(net.minecraft.resources.ResourceLocation skin) {
            this.type = RenderType.m_110473_(skin);
            this.out = this.buffers.m_6299_(this.type);
        }

        @Override
        public void quad(double[] xyz, float[] uv, int argb, double nx, double ny, double nz) {
            if (this.out == null) {
                return;
            }
            float r = ((argb >>> 16) & 255) / 255.0F;
            float g = ((argb >>> 8) & 255) / 255.0F;
            float b = (argb & 255) / 255.0F;
            float a = ((argb >>> 24) & 255) / 255.0F;
            float x = this.shaded ? (float) nx : 0.0F;
            float y = this.shaded ? (float) ny : 1.0F;
            float z = this.shaded ? (float) nz : 0.0F;
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.client.render.Bulk.vertex(this.out, this.m, this.n, (float) xyz[k * 3], (float) xyz[k * 3 + 1],
                    (float) xyz[k * 3 + 2], r, g, b, a, uv[k * 2], uv[k * 2 + 1], this.overlay, this.light, x, y, z);
            }
        }

        void end() {
            if (this.out != null) {
                this.buffers.m_109912_(this.type);
            }
            this.out = null;
        }
    }

    static final SkinWriter SKIN = new SkinWriter();

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || FLIGHTS.isEmpty() && GLOOMS.isEmpty() && MINIS.isEmpty()
            && TOKUS.isEmpty() && BLOWN.isEmpty() && BURSTS.isEmpty() && WATCHES.isEmpty() && ASTRALS.isEmpty()) {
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
            // the bodies' skins first, each type ended before the next is asked for (the game's shared builder must not change its
            // vertex format under the light's writer), then the light in one batch
            if (!ASTRALS.isEmpty()) {
                SKIN.buffers = buffers;
                com.hexhaki.piece.client.render.Bulk.read(pose.m_85850_(), SKIN.m, SKIN.n);
                for (Map.Entry<Integer, Astral> e : ASTRALS.entrySet()) {
                    skins(minecraft, level, e.getKey(), e.getValue(), cam, partial);
                    SKIN.end();
                }
            }
            SINK.buffer = buffers.m_6299_(type);
            draw(minecraft, level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "HoroFx.stage");
            clear();
        }
        SKIN.end();
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    private static final double[] OUT = new double[6];
    private static final double[] WAY = new double[4];
    private static final float[][] POSE = new float[8][8];

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    static void draw(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        double now = clock + partial;
        // Negative Hollows: on their way, weaving a little, their mist hanging behind them, fading in and out
        for (Map.Entry<Integer, Flight> e : FLIGHTS.entrySet()) {
            Flight f = e.getValue();
            double age = now - f.born;
            if (away(f, cam, partial)) {
                continue;
            }
            double alpha = Math.min(1.0, age / 3.0) * Math.min(1.0, (f.ticks - age) / 6.0);
            wake(f, cam, partial, age, alpha, e.getKey());
            double l = Math.max(1.0E-6, Math.sqrt(f.step[0] * f.step[0] + f.step[1] * f.step[1] + f.step[2] * f.step[2]));
            double weave = 0.16 * Math.sin(age * 0.3 + e.getKey());
            HoroArt.ghost(SINK, f.now(0, partial) - f.step[2] / l * weave - cx, f.now(1, partial) + 0.1 * Math.sin(age * 0.23 + e.getKey()) - cy,
                f.now(2, partial) + f.step[0] / l * weave - cz, f.step[0], f.step[1], f.step[2], f.size * (0.5 + 0.5 * smooth(age / 4.0)), HoroArt.NEGATIVE, 0.0, 0.0, age, alpha, e.getKey());
        }
        // despair over each body passed through, following it (over it as it lies down)
        for (Map.Entry<Integer, Gloom> e : GLOOMS.entrySet()) {
            if (!(level.m_6815_(e.getKey()) instanceof LivingEntity body)) {
                continue;
            }
            Vec3 feet = body.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            Gloom g = e.getValue();
            double age = now - g.born;
            double h = body.m_20206_();
            double w = body.m_20205_();
            double over = Tumbles.lying(e.getKey(), partial, WAY);
            double along = over > 0.0 ? h * (1.0 - 0.4 * Math.sin(over)) : h;
            double slide = over > 0.0 ? WAY[2] : 0.0;
            double lift = over > 0.0 ? w * 0.5 * WAY[3] : 0.0;
            double ox = over > 0.0 ? WAY[0] * (slide + along * Math.sin(over)) : 0.0;
            double oz = over > 0.0 ? WAY[1] * (slide + along * Math.sin(over)) : 0.0;
            double top = Math.max(along * Math.cos(over) + lift, 0.45);
            HoroArt.gloom(SINK, feet.f_82479_ + ox - cx, feet.f_82480_ + top - cy, feet.f_82481_ + oz - cz, w, h, age, (g.ticks - age) / g.ticks);
        }
        // Mini Hollows: flying from the user's chest to whom they cling (or to their waiting place), then holding on, bobbing
        for (Map.Entry<Integer, Mini> e : MINIS.entrySet()) {
            Mini mini = e.getValue();
            int seed = e.getKey();
            double age = now - mini.born;
            Entity target = mini.target >= 0 ? level.m_6815_(mini.target) : null;
            double ex;
            double ey;
            double ez;
            double fx;
            double fy;
            double fz;
            if (target != null) {
                Vec3 feet = target.m_20318_(partial);
                HoroArt.cling(seed, age, target.m_20205_(), target.m_20206_(), OUT);
                ex = feet.f_82479_ + OUT[0];
                ey = feet.f_82480_ + OUT[1];
                ez = feet.f_82481_ + OUT[2];
                fx = OUT[3];
                fy = OUT[4];
                fz = OUT[5];
            } else {
                ex = mini.rest.f_82479_;
                ey = mini.rest.f_82480_ + 0.08 * Math.sin(age * 0.2 + seed);
                ez = mini.rest.f_82481_;
                fx = mini.rest.f_82479_ - mini.from.f_82479_;
                fy = 0.0;
                fz = mini.rest.f_82481_ - mini.from.f_82481_;
            }
            double t = Math.min(1.0, age / HoroArt.MINI_FLY);
            double s = smooth(t);
            double x = mini.from.f_82479_ + (ex - mini.from.f_82479_) * s;
            double y = mini.from.f_82480_ + (ey - mini.from.f_82480_) * s + 0.8 * Math.sin(Math.PI * t);
            double z = mini.from.f_82481_ + (ez - mini.from.f_82481_) * s;
            if (t < 1.0) {
                // in flight: facing the way it flies
                fx = ex - mini.from.f_82479_;
                fy = 0.0;
                fz = ez - mini.from.f_82481_;
            }
            if (x - cx > FAR || cx - x > FAR || z - cz > FAR || cz - z > FAR) {
                continue;
            }
            HoroArt.ghost(SINK, x - cx, y - cy, z - cz, fx, fy, fz, mini.size, HoroArt.MINI, smooth((t - 0.6) / 0.4), 0.0, age, Math.min(1.0, age / 3.0), seed);
        }
        // the Toku Hollow blown up between its user's hands, then drifting along, bobbing, then filling up
        for (Map.Entry<Integer, Blown> e : BLOWN.entrySet()) {
            Blown b = e.getValue();
            Entity user = level.m_6815_(b.user);
            double age = now - b.born;
            double grown = smooth((age - 2.0) / (b.ticks - 3.0));
            if (user == null || grown <= 0.0) {
                continue;
            }
            Vec3 look = user.m_20252_(partial);
            Vec3 eye = user.m_20299_(partial);
            if (far(eye, cam)) {
                continue;
            }
            double size = b.size * (0.12 + 0.88 * grown);
            double out = 0.55 + size * 0.5 + 0.75 * grown;
            HoroArt.ghost(SINK, eye.f_82479_ + look.f_82479_ * out - cx, eye.f_82480_ + look.f_82480_ * out - 0.35 * (1.0 - grown) - cy, eye.f_82481_ + look.f_82481_ * out - cz,
                look.f_82479_, look.f_82480_, look.f_82481_, size, HoroArt.TOKU, 0.7, 0.0, age, Math.min(1.0, grown * 4.0), e.getKey());
        }
        for (Map.Entry<Integer, Flight> e : TOKUS.entrySet()) {
            Flight t = e.getValue();
            double age = now - t.born;
            if (away(t, cam, partial)) {
                continue;
            }
            double swell = t.swells < 0 ? 0.0 : smooth((now - t.swells) / t.fuse);
            wake(t, cam, partial, age, 0.6 * (1.0 - swell), e.getKey());
            HoroArt.ghost(SINK, t.now(0, partial) - cx, t.now(1, partial) + 0.15 * Math.sin(age * 0.12) * Math.min(1.0, age / 10.0) - cy, t.now(2, partial) - cz, t.step[0], t.step[1], t.step[2],
                t.size, HoroArt.TOKU, 0.35, swell, age + HoroMoves.TOKU_BLOWN, 1.0, e.getKey());
        }
        // Ghost Network: the watchers circling their user
        for (Map.Entry<Integer, Watch> e : WATCHES.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            Watch w = e.getValue();
            double age = now - w.born;
            double alpha = Math.min(1.0, age / 8.0) * Math.min(1.0, (w.ticks - age) / 10.0) * 0.9;
            for (int k = 0; k < HoroArt.WATCHERS; k++) {
                HoroArt.watch(k, age, OUT);
                HoroArt.ghost(SINK, feet.f_82479_ + OUT[0] - cx, feet.f_82480_ + OUT[1] - cy, feet.f_82481_ + OUT[2] - cz, OUT[3], OUT[4], OUT[5],
                    HoroArt.WATCHER_SIZE, HoroArt.MINI, 1.0, 0.0, age, alpha, k);
            }
        }
        // the spirits' light (their skins went first)
        for (Map.Entry<Integer, Astral> e : ASTRALS.entrySet()) {
            if (level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player && !ownView(minecraft, player)) {
                double age = now - e.getValue().born;
                Vec3 feet = player.m_20318_(partial);
                if (!far(feet, cam)) {
                    spiritPose(player, age, partial);
                    AstralArt.slim = "slim".equals(player.m_108564_());
                    AstralArt.spirit(null, SINK, POSE, place(feet, cam, bodyYaw(player, partial)), Math.min(1.0, age / 6.0));
                    AstralArt.slim = false;
                }
            }
        }
        // the thread from the body left behind to its spirit
        for (Map.Entry<Integer, Astral> e : ASTRALS.entrySet()) {
            Astral astral = e.getValue();
            if (level.m_6815_(e.getKey()) instanceof AbstractClientPlayer player && !far(astral.feet, cam)) {
                Vec3 feet = player.m_20318_(partial);
                double yaw = bodyYaw(player, partial);
                double was = Math.toRadians(astral.yaw);
                HoroArt.cord(SINK, astral.feet.f_82479_ - Math.sin(was) * 0.16 - cx, astral.feet.f_82480_ + 1.25 - cy, astral.feet.f_82481_ + Math.cos(was) * 0.16 - cz,
                    feet.f_82479_ + Math.sin(yaw) * 0.16 - cx, feet.f_82480_ + 1.0 - cy, feet.f_82481_ - Math.cos(yaw) * 0.16 - cz, now - astral.born, Math.min(1.0, (now - astral.born) / 8.0), e.getKey());
            }
        }
        for (Burst b : BURSTS) {
            if (!far(b.at, cam)) {
                burst(b, b.at.f_82479_ - cx, b.at.f_82480_ - cy, b.at.f_82481_ - cz, now - b.born);
            }
        }
    }

    private static void burst(Burst b, double x, double y, double z, double age) {
        switch (b.what) {
            case BOOM -> HoroArt.boom(SINK, x, y, z, b.size, age, b.seed);
            case PASS -> HoroArt.pass(SINK, x, y, z, b.way.f_82479_, b.way.f_82480_, b.way.f_82481_, b.size, age, b.seed);
            case LEAVE -> HoroArt.leave(SINK, x, y, z, age, b.seed);
            case HOME -> HoroArt.home(SINK, x, y, z, age, b.seed);
            case SENSE -> HoroArt.sense(SINK, x, y, z, 22.0, age, b.seed);
            default -> HoroArt.pop(SINK, x, y, z, b.size, age, b.seed);
        }
    }

    private static boolean away(Flight f, Vec3 cam, float partial) {
        double dx = f.now(0, partial) - cam.f_82479_;
        double dy = f.now(1, partial) - cam.f_82480_;
        double dz = f.now(2, partial) - cam.f_82481_;
        return dx * dx + dy * dy + dz * dz > FAR * FAR;
    }

    private static final double[] PATH = new double[WAKE * 3];

    /** The mist a flying ghost leaves on its last places. */
    private static void wake(Flight f, Vec3 cam, float partial, double age, double alpha, int seed) {
        if (f.been < 3 || alpha < 0.02) {
            return;
        }
        for (int k = 0; k < f.been; k++) {
            int next = Math.min(f.been - 1, k + 1) * 3;
            // (each place slides on with the ghost, so that the mist does not jump from tick to tick)
            PATH[k * 3] = f.wake[next] + (f.wake[k * 3] - f.wake[next]) * partial - cam.f_82479_;
            PATH[k * 3 + 1] = f.wake[next + 1] + (f.wake[k * 3 + 1] - f.wake[next + 1]) * partial - cam.f_82480_;
            PATH[k * 3 + 2] = f.wake[next + 2] + (f.wake[k * 3 + 2] - f.wake[next + 2]) * partial - cam.f_82481_;
        }
        HoroArt.mist(SINK, PATH, f.been, f.size, age, alpha, seed);
    }

    /** One spirit's skin and the body it left behind, in the player's own skin. */
    static void skins(Minecraft minecraft, ClientLevel level, int id, Astral astral, Vec3 cam, float partial) {
        if (!(level.m_6815_(id) instanceof AbstractClientPlayer player)) {
            return;
        }
        SKIN.use(player.m_108560_());
        // the player's own model (slim arms or wide)
        AstralArt.slim = "slim".equals(player.m_108564_());
        if (!far(astral.feet, cam)) {
            SKIN.shaded = true;
            SKIN.light = LevelRenderer.m_109541_(level, BlockPos.m_274561_(astral.feet.f_82479_, astral.feet.f_82480_ + 1.0, astral.feet.f_82481_));
            SKIN.overlay = net.minecraft.client.renderer.texture.OverlayTexture.f_118083_;
            AstralArt.asleep(POSE);
            AstralArt.left(SKIN, POSE, place(astral.feet, cam, Math.toRadians(astral.yaw)));
        }
        Vec3 feet = player.m_20318_(partial);
        if (!ownView(minecraft, player) && !far(feet, cam)) {
            SKIN.shaded = false;
            SKIN.light = 0xF000F0;
            SKIN.overlay = com.hexhaki.piece.client.FormHurt.of(player); // the spirit is the player: red when hurt
            spiritPose(player, clock + partial - astral.born, partial);
            AstralArt.spirit(SKIN, null, POSE, place(feet, cam, bodyYaw(player, partial)), Math.min(1.0, (clock + partial - astral.born) / 6.0));
        }
        AstralArt.slim = false;
        SKIN.overlay = net.minecraft.client.renderer.texture.OverlayTexture.f_118083_;
    }

    /** Whether this is one's own spirit seen from inside its head (first person: not drawn, as the game draws no body of one's own). */
    static boolean ownView(Minecraft minecraft, AbstractClientPlayer player) {
        return player == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    static double bodyYaw(AbstractClientPlayer player, float partial) {
        return Math.toRadians(player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial);
    }

    /** The spirit's pose: floating, its head turned as the player looks. */
    static void spiritPose(AbstractClientPlayer player, double age, float partial) {
        float body = player.f_20884_ + wrap(player.f_20883_ - player.f_20884_) * partial;
        float head = player.f_20886_ + wrap(player.f_20885_ - player.f_20886_) * partial;
        float pitch = player.f_19860_ + (player.m_146909_() - player.f_19860_) * partial;
        // its arms are the game's own: hanging, swinging as it moves, the right one swung by its punch
        double dx = player.m_20185_() - player.f_19854_;
        double dz = player.m_20189_() - player.f_19856_;
        double speed = Math.min(1.0, Math.sqrt(dx * dx + dz * dz) / 0.25);
        AstralArt.floating(age, pitch, wrap(head - body), speed, player.m_21324_(partial), POSE);
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    /** Feet at {@code feet}, facing {@code yaw} (radians, the game's way), eye-relative. */
    static StyleShow.Place place(Vec3 feet, Vec3 cam, double yaw) {
        return new StyleShow.Place(feet.f_82479_ - cam.f_82479_, feet.f_82480_ - cam.f_82480_, feet.f_82481_ - cam.f_82481_, yaw);
    }

    static void clear() {
        FLIGHTS.clear();
        GLOOMS.clear();
        MINIS.clear();
        TOKUS.clear();
        BLOWN.clear();
        BURSTS.clear();
        WATCHES.clear();
        ASTRALS.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
