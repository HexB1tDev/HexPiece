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
package com.hexhaki.piece.client.ito;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.ito.ItoArt;
import com.hexhaki.piece.ito.Silk;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.ItoMoves;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The Ito Ito no Mi as every client sees it (server/ItoMoves sends S2CUoFx kinds 240 to 254; client/dragon/UoFx hands them here), drawn
 * once a frame after the particles through the game's own debugQuads type (alpha blended, depth tested, no culling; never additive,
 * which some devices draw opaque), camera-relative: ito/Silk draws the moves, ito/ItoArt the Birdcage, the tentacles, Sky Road and the
 * stitches. What leaves a hand leaves it as it is posed this frame; what lies on the ground has the ground's heights read once; the
 * Birdcage's radius is worked out by each client from its age. One's own Overheat is drawn in the hand's own pass (client/HandPass). The
 * Black Knight is a real body (client/ito/KnightRenderer draws it in its weaver's skin); the threads it is woven of go over it here.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ItoFx {
    private static long clock;
    private static boolean kitAdded;

    record Lash(int user, Vec3 at, Vec3 way, int which, long born, boolean coat, int seed) {
    }

    record Bullet(Vec3 from, Vec3 step, int ticks, long born, boolean coat, int seed) {
    }

    /** Strings striking somebody or something: {@code five} Goshikito's five cuts. */
    record Hit(Vec3 at, Vec3 way, double size, boolean five, long born, boolean coat, int seed) {
    }

    /** Goshikito: from where, along which way, how far each of its five strings goes before something stands in its way. */
    record Five(int user, Vec3 at, Vec3 way, double[] reach, long born, boolean coat, int seed) {
    }

    /** Overheat held (by user): since when, coated, its seed. */
    record Knot(long born, boolean coat, int seed, long until) {
    }

    /** Overheat fired: from where, its way (unit), how far, its charge, its flight; the whip's start follows the hand while it flies. */
    record Beam(int user, Vec3 from, Vec3 way, double length, double charge, long born, int flight, boolean coat, int seed) {
    }

    record Scatter(Vec3 at, double size, boolean heat, long born, boolean coat, int seed) {
    }

    /** Somebody wrapped in the thrown web. */
    record Wrapped(int body, long born, int life, boolean coat) {
    }

    /** Parasite's threads on a body; {@code gone} since when they part (-1: they hold). */
    record Held(int user, long born, long until, long gone, boolean coat) {
    }

    /** Spider's Web: standing, struck last at {@code struck}; thrown: flying on by {@code step} a tick since {@code thrown}. */
    record Web(Vec3 at, Vec3 facing, double radius, long born, int life, boolean coat, long struck, Vec3 step, long thrown) {
    }

    /** The Birdcage standing ({@code closing} < 0) or closing (since then, over {@code life}), faded once ended. */
    record Cage(Vec3 at, double radius, long born, int life, boolean coat, long closing, long ended) {
    }

    /** The Birdcage held (by user): since when, coated. */
    record Stream(long born, boolean coat, long until) {
    }

    /** The Awakening's string ground (its heights worked out once), or the Haki Awakening's round its user's feet (follow). */
    record Field(Vec3 at, double radius, long born, int life, boolean coat, boolean follow, double[] heights) {
    }

    /** A spike of string out of the string ground. */
    record Spike(Vec3 at, double height, long born, int seed, boolean coat) {
    }

    /** A tentacle of string at the body it takes (its tip where it last was, for the sinking back). */
    static final class Tentacle {
        final int body;
        final Vec3 root;
        final boolean tree;
        final long born;
        final int life;
        Vec3 tip;

        Tentacle(int body, Vec3 root, boolean tree, long born, int life) {
            this.body = body;
            this.root = root;
            this.tree = tree;
            this.born = born;
            this.life = life;
        }
    }

    /** A Black Knight drawn this frame (KnightRenderer tells): its feet, its height, coated; the strings it is woven of go over it. */
    record Seen(int id, Vec3 feet, double height, boolean coat) {
    }

    static final int MOST = 64;
    private static final List<Lash> LASHES = new ArrayList<>();
    static final Map<Integer, Bullet> BULLETS = new HashMap<>();
    private static final List<Hit> HITS = new ArrayList<>();
    private static final List<Five> FIVES = new ArrayList<>();
    static final Map<Integer, Knot> KNOTS = new HashMap<>();
    private static final List<Beam> BEAMS = new ArrayList<>();
    private static final List<Scatter> SCATTERS = new ArrayList<>();
    static final Map<Integer, Wrapped> WRAPPED = new HashMap<>();
    /** The Black Knights being woven: the body's id, since when, where its feet are, how tall it is, coated. */
    static final Map<Integer, Scatter> WEAVING = new HashMap<>();
    static final Map<Integer, Stream> STREAMS = new HashMap<>();
    private static final List<Seen> SEEN = new ArrayList<>();
    static final Map<Integer, Held> HELD = new HashMap<>();
    static final Map<Integer, Web> WEBS = new HashMap<>();
    static final Map<Integer, Cage> CAGES = new HashMap<>();
    static final Map<Integer, Field> FIELDS = new HashMap<>();
    private static final List<Spike> SPIKES = new ArrayList<>();
    private static final List<Tentacle> TENTACLES = new ArrayList<>();
    static final Map<Integer, long[]> STITCHES = new HashMap<>();
    static final double FAR = 160.0;
    static final int CAGE_FADE = 12;
    /** How long parted threads take to be gone, how long a web shows it was struck. */
    static final int PART = 7;
    static final int NEVER = -1000;
    /** How long a thrown web may fly (ticks) before it is dropped here, told of its end or not. */
    static final int THROWN = 20;

    private ItoFx() {
    }

    static <T> void add(List<T> list, T value) {
        if (list.size() >= MOST) {
            list.remove(0);
        }
        list.add(value);
    }

    static <T> void put(Map<Integer, T> map, int key, T value) {
        if (map.size() < MOST || map.containsKey(key)) {
            map.put(key, value);
        }
    }

    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        boolean coat = m.bz() > 0.5F;
        switch (m.kind()) {
            case ItoMoves.SLASH -> add(LASHES, new Lash(m.user(), at, a, (int) m.bx(), clock, coat, (int) clock));
            case ItoMoves.BULLET -> put(BULLETS, m.id(), new Bullet(at, a, m.ticks(), clock, coat, m.id()));
            case ItoMoves.HIT -> {
                int what = Math.round(m.bx());
                if (what == ItoMoves.HIT_BOUND) {
                    put(WRAPPED, m.id(), new Wrapped(m.id(), clock, m.ticks(), coat));
                    break;
                }
                if (m.by() > 0.5F) {
                    BULLETS.remove(m.id()); // a bullet stopped by a wall
                }
                Web web = what == ItoMoves.HIT_WEB ? WEBS.get(m.user()) : null;
                if (web != null) {
                    WEBS.put(m.user(), new Web(web.at, web.facing, web.radius, web.born, web.life, web.coat, clock, web.step, web.thrown));
                }
                add(HITS, new Hit(at, a, m.size(), what == ItoMoves.HIT_FIVE, clock, coat, m.id()));
            }
            case ItoMoves.GOSHIKI -> add(FIVES, new Five(m.user(), at, a, reach(at, a, m.size()), clock, coat, m.id()));
            case ItoMoves.OVERHEAT -> heat(m, at, a, coat);
            case ItoMoves.SCATTER -> {
                int what = Math.round(m.bx());
                if (what == ItoMoves.SCATTER_WOVEN) {
                    put(WEAVING, m.id(), new Scatter(at, m.size(), false, clock, coat, m.id()));
                } else {
                    add(SCATTERS, new Scatter(at, m.size(), what == ItoMoves.SCATTER_HEAT, clock, coat, m.id()));
                }
            }
            case ItoMoves.PARASITE -> {
                Held held = HELD.get(m.id());
                if (m.ticks() > 0) {
                    put(HELD, m.id(), new Held(m.user(), clock, clock + m.ticks(), -1, coat));
                } else if (held != null && held.gone < 0) {
                    HELD.put(m.id(), new Held(held.user, held.born, clock + PART, clock, held.coat));
                }
            }
            case ItoMoves.WEB -> {
                Web web = WEBS.get(m.user());
                if (m.ticks() <= 0) {
                    WEBS.remove(m.user());
                } else if (m.bx() > 0.5F) {
                    double l = Math.max(1.0E-6, a.m_82553_());
                    put(WEBS, m.user(), new Web(at, a.m_82490_(1.0 / l), m.size(), web != null ? web.born : clock - 20, 6000, coat, NEVER, a, clock));
                } else {
                    put(WEBS, m.user(), new Web(at, a, m.size(), clock, m.ticks(), coat, NEVER, Vec3.f_82478_, -1));
                }
            }
            case ItoMoves.CAGE -> cage(m, at, coat);
            case ItoMoves.FIELD -> {
                boolean follow = m.bx() > 0.5F;
                Field had = FIELDS.get(m.user());
                if (had != null && (m.ticks() <= 0 || follow && had.follow)) {
                    // word of one that is there: it goes on, or sinks away
                    long age = clock - had.born;
                    FIELDS.put(m.user(), new Field(had.at, had.radius, had.born, com.hexhaki.piece.ito.ItoAwaken.lasts(had.life, age, m.ticks()), had.coat, had.follow, had.heights));
                } else if (m.ticks() > 0) {
                    put(FIELDS, m.user(), new Field(at, m.size(), clock, m.ticks(), coat, follow, follow ? null : heights(at, m.size())));
                }
            }
            case ItoMoves.SPIKE -> add(SPIKES, new Spike(at, m.size(), clock, m.id(), coat));
            case ItoMoves.TENTACLE -> add(TENTACLES, new Tentacle(m.id(), at, m.bx() > 0.5F, clock, m.ticks()));
            case ItoMoves.SKY -> SkyRoad.accept(m);
            case ItoMoves.SKY_STRING -> SkyRoad.string(m);
            case ItoMoves.STITCH -> put(STITCHES, m.user(), new long[] {clock, m.ticks()});
            default -> {
            }
        }
    }

    /** How far each of Goshikito's five strings goes from {@code at} along {@code way} before a block stands in its way ({@code far} at most). */
    static double[] reach(Vec3 at, Vec3 way, double far) {
        double[] out = new double[5];
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        double flat = Math.hypot(way.f_82479_, way.f_82481_);
        Vec3 right = flat < 1.0E-5 ? new Vec3(1, 0, 0) : new Vec3(-way.f_82481_ / flat, 0, way.f_82479_ / flat);
        for (int k = 0; k < 5; k++) {
            out[k] = far;
            if (level != null) {
                Vec3 to = at.m_82549_(way.m_82490_(far)).m_82549_(right.m_82490_((k - 2) * Silk.FIVE_SPREAD));
                net.minecraft.world.phys.BlockHitResult wall = level.m_45547_(new net.minecraft.world.level.ClipContext(at, to,
                    net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, null));
                if (wall.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    out[k] = Math.max(1.5, wall.m_82450_().m_82554_(at));
                }
            }
        }
        return out;
    }

    /**
     * The ground's height over {@code at} under each corner of the woven ground (Silk.ground), read once when it begins and each column once:
     * its top solid block within 5 blocks up or 7 down of the middle (none: the middle's height).
     */
    static double[] heights(Vec3 at, double radius) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        double[] out = new double[Silk.GROUND_ROUND * (Silk.GROUND_OUT + 1)];
        if (level == null) {
            return out;
        }
        int foot = (int) Math.floor(at.f_82480_ - 0.01);
        Map<Long, Double> read = new HashMap<>();
        for (int i = 0; i < Silk.GROUND_ROUND; i++) {
            for (int j = 0; j <= Silk.GROUND_OUT; j++) {
                double a = Silk.groundWay(i, j);
                double r = radius * Silk.groundRing(j);
                int x = (int) Math.floor(at.f_82479_ + Math.cos(a) * r);
                int z = (int) Math.floor(at.f_82481_ + Math.sin(a) * r);
                out[i * (Silk.GROUND_OUT + 1) + j] = read.computeIfAbsent((long) x << 32 ^ z & 0xFFFFFFFFL, k -> height(level, x, foot, z)) - at.f_82480_;
            }
        }
        return out;
    }

    /** The top of the highest solid block of a column within reach of {@code foot} (none: the ground {@code foot} is on). */
    private static double height(ClientLevel level, int x, int foot, int z) {
        for (int y = foot + 5; y >= foot - 7; y--) {
            net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(x, y, z);
            net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
            if (!state.m_60795_() && !state.m_60812_(level, pos).m_83281_()) {
                return y + 1;
            }
        }
        return foot + 1;
    }

    static void heat(S2CUoFx m, Vec3 at, Vec3 a, boolean coat) {
        int phase = Math.round(m.bx());
        if (phase == ItoMoves.HEAT_CHARGE) {
            boolean fresh = !KNOTS.containsKey(m.user());
            put(KNOTS, m.user(), new Knot(clock, coat, m.id(), clock + m.ticks() + 2));
            if (fresh) {
                // the Overheat charge sound (once, as the string winds), faded out the moment it is let go
                int user = m.user();
                com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.OwnerSounds.ITO_CHARGE, user(user), 1.0F, 1.0F, false, false, 1.2,
                    () -> KNOTS.containsKey(user));
            }
        } else if (phase == ItoMoves.HEAT_FIRE) {
            KNOTS.remove(m.user());
            double l = a.m_82553_();
            add(BEAMS, new Beam(m.user(), at, l < 1.0E-6 ? new Vec3(0, 0, 1) : a.m_82490_(1.0 / l), m.size(), m.by(), clock, m.ticks(), coat, m.id()));
        } else {
            KNOTS.remove(m.user());
        }
    }

    /** The body of a user id on this client, or null. */
    static Entity user(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    static void cage(S2CUoFx m, Vec3 at, boolean coat) {
        int phase = Math.round(m.bx());
        if (m.ticks() <= 0) {
            STREAMS.remove(m.user());
            Cage c = CAGES.get(m.user());
            if (c != null && c.ended < 0) {
                CAGES.put(m.user(), new Cage(c.at, c.radius, c.born, c.life, c.coat, c.closing, clock));
            }
        } else if (phase == ItoMoves.CAGE_CHARGING) {
            boolean fresh = !STREAMS.containsKey(m.user());
            put(STREAMS, m.user(), new Stream(clock, coat, clock + m.ticks() + 2));
            if (fresh) {
                // the Birdcage charge sound, round and round while the strings pour up, faded out when they stop
                int user = m.user();
                com.hexhaki.piece.client.LoopSound.play(com.hexhaki.piece.OwnerSounds.ITO_CAGE_CHARGE, user(user), 1.0F, 1.0F, true, true, 1.6,
                    () -> STREAMS.containsKey(user));
            }
        } else if (phase == ItoMoves.CAGE_STANDING) {
            STREAMS.remove(m.user());
            put(CAGES, m.user(), new Cage(at, m.size(), clock, m.ticks(), coat, -1, -1));
        } else {
            Cage c = CAGES.get(m.user());
            put(CAGES, m.user(), new Cage(at, m.size(), c != null ? c.born : clock - (long) ItoArt.CAGE_SPREAD, m.ticks(), coat, clock, -1));
        }
    }

    /** client/ito/KnightRenderer: how long ago (ticks) a Black Knight began to be woven; past Silk.WEAVING when it was not seen woven. */
    static double woven(int id, float partial) {
        Scatter w = WEAVING.get(id);
        return w == null ? 1000.0 : clock - w.born + partial;
    }

    /** client/ito/KnightRenderer: a Black Knight was drawn this frame (its woven strings are drawn over it after the particles). */
    static void knightDrawn(com.hexhaki.piece.ito.StringKnight knight, float partial) {
        if (SEEN.size() < MOST) {
            SEEN.add(new Seen(knight.m_19879_(), knight.m_20318_(partial), knight.m_20206_(), knight.coated()));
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
            ClientKits.KITS.put(Fruit.ITO, new ItoClient()); // the original has no client kit for it
        }
        if (empty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.m_91104_()) {
            return;
        }
        LASHES.removeIf(l -> clock - l.born > Silk.CLAW_LIFE + 1);
        BULLETS.entrySet().removeIf(e -> clock - e.getValue().born > e.getValue().ticks + 1);
        HITS.removeIf(h -> clock - h.born > Silk.STRIKE_LIFE + 1);
        FIVES.removeIf(f -> clock - f.born > Silk.FIVE_LIFE + 1);
        WRAPPED.values().removeIf(w -> clock - w.born > w.life + 9 || level.m_6815_(w.body) == null);
        WEAVING.values().removeIf(w -> clock - w.born > Silk.WEAVING + 1);
        KNOTS.entrySet().removeIf(e -> clock > e.getValue().until || level.m_6815_(e.getKey()) == null);
        BEAMS.removeIf(b -> clock - b.born > b.flight + Silk.WHIP_LEFT + 1);
        SCATTERS.removeIf(c -> clock - c.born > (c.heat ? Silk.BLAZE_LIFE : Silk.BURST_LIFE) + 1);
        STREAMS.entrySet().removeIf(e -> clock > e.getValue().until || level.m_6815_(e.getKey()) == null);
        HELD.entrySet().removeIf(e -> clock > e.getValue().until + 2 || level.m_6815_(e.getKey()) == null);
        WEBS.values().removeIf(w -> w.thrown >= 0 ? clock - w.thrown > THROWN : clock - w.born > w.life + 1);
        CAGES.entrySet().removeIf(e -> clock - (e.getValue().closing >= 0 ? e.getValue().closing : e.getValue().born) > e.getValue().life + 2
            || e.getValue().ended >= 0 && clock - e.getValue().ended > CAGE_FADE);
        FIELDS.values().removeIf(f -> clock - f.born > f.life + 1);
        SPIKES.removeIf(k -> clock - k.born > com.hexhaki.piece.ito.ItoAwaken.SPIKE_LIFE + 1);
        TENTACLES.removeIf(t -> clock - t.born > t.life + 1);
        STITCHES.entrySet().removeIf(e -> clock - e.getValue()[0] > e.getValue()[1] + 1);
    }

    static boolean empty() {
        return LASHES.isEmpty() && BULLETS.isEmpty() && HITS.isEmpty() && FIVES.isEmpty() && WRAPPED.isEmpty() && WEAVING.isEmpty() && KNOTS.isEmpty() && BEAMS.isEmpty()
            && SCATTERS.isEmpty() && STREAMS.isEmpty() && SEEN.isEmpty() && HELD.isEmpty() && WEBS.isEmpty() && CAGES.isEmpty()
            && FIELDS.isEmpty() && SPIKES.isEmpty() && TENTACLES.isEmpty() && SkyRoad.empty() && STITCHES.isEmpty();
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
            draw(minecraft, level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "ItoFx.stage");
            clear();
        }
        SEEN.clear();
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    static boolean far(Vec3 at, Vec3 cam) {
        return at.m_82557_(cam) > FAR * FAR;
    }

    private static final double[] POINTS = new double[15];

    /** Where strings leave a user's hand this frame: in front of the view in one's own first person, else the right hand. */
    static Vec3 hand(Minecraft minecraft, Entity user, float partial) {
        Vec3 look = user.m_20252_(partial);
        Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
        Vec3 right = new Vec3(-flat.f_82481_, 0, flat.f_82479_);
        if (user == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON) {
            return user.m_20299_(partial).m_82549_(look.m_82490_(0.7)).m_82549_(right.m_82490_(0.32)).m_82520_(0.0, -0.3, 0.0);
        }
        return user.m_20318_(partial).m_82520_(0.0, user.m_20206_() * 0.62, 0.0).m_82549_(right.m_82490_(0.36)).m_82549_(flat.m_82490_(0.35));
    }

    /**
     * Where a user's strings leave the fist this frame: a player playing one of the String fruit's clips, the clip's own posed
     * fist (client/FirstPersonLight.fist: the raised hand of Goshikito and the Birdcage, the pointed fist of Overheat); else the hand.
     */
    static Vec3 fist(Minecraft minecraft, Entity user, float partial) {
        if (user instanceof net.minecraft.world.entity.player.Player player) {
            Vec3 at = com.hexhaki.piece.client.FirstPersonLight.fist(player, partial);
            if (at != null) {
                return at;
            }
        }
        return hand(minecraft, user, partial);
    }

    /** How far above one's own hand the Birdcage's stream starts in first person. */
    static final double OWN_STREAM_GAP = 3.0;

    /** How far ahead of one's own view Overheat's beam starts in first person. */
    static final double OWN_BEAM_GAP = 1.2;

    /** How big one's own Overheat knot is in first person (in the hand's pass, right by the eye). */
    static final double HAND_KNOT = 0.45;

    /** client/HandPass: one's own Overheat knot, drawn on the fist in the hand's own pass. */
    public static boolean handWanted(int id) {
        return KNOTS.containsKey(id);
    }

    public static void handPass(FireMesh.Sink sink, int id, float partial) {
        Knot k = KNOTS.get(id);
        if (k == null) {
            return;
        }
        double[] v = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.05);
        double age = clock - k.born + partial;
        Silk.wind(sink, v[0], v[1], v[2], 0, 0, -1, ItoMoves.heatCharge(age), age, k.coat, k.seed, HAND_KNOT);
    }

    static void draw(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial) {
        double cx = cam.f_82479_;
        double cy = cam.f_82480_;
        double cz = cam.f_82481_;
        double now = clock + partial;
        for (Map.Entry<Integer, Cage> e : CAGES.entrySet()) {
            Cage c = e.getValue();
            double age = now - c.born;
            boolean closing = c.closing >= 0;
            double r = closing ? ItoMoves.cageRadius(c.radius, now - c.closing, c.life) : c.radius;
            double tension = closing ? Math.min(1.0, (now - c.closing) / Math.max(1.0, c.life)) : 0.0;
            double alpha = c.ended >= 0 ? Math.max(0.0, 1.0 - (now - c.ended) / CAGE_FADE) : 1.0;
            if (c.at.m_82554_(cam) < FAR + r) {
                ItoArt.cage(SINK, c.at.f_82479_ - cx, c.at.f_82480_ - cy, c.at.f_82481_ - cz, r, Math.min(1.0, age / ItoArt.CAGE_SPREAD), tension,
                    alpha, c.coat);
            }
        }
        for (Map.Entry<Integer, Stream> e : STREAMS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null) {
                continue;
            }
            Stream st = e.getValue();
            double age = now - st.born;
            double radius = Math.min(ItoMoves.CAGE_RADIUS, ItoMoves.cageSize(age));
            Vec3 feet = user.m_20318_(partial);
            Vec3 from = fist(minecraft, user, partial);
            if (ownView(minecraft, user)) {
                from = from.m_82520_(0.0, OWN_STREAM_GAP, 0.0); // right by one's own eye the strings would be blades across the view
            }
            if (feet.m_82554_(cam) < FAR + radius) {
                Silk.pour(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, feet.f_82479_ - cx, feet.f_82480_ + radius - cy,
                    feet.f_82481_ - cz, radius, age, st.coat, e.getKey());
            }
        }
        for (Map.Entry<Integer, Field> e : FIELDS.entrySet()) {
            Field f = e.getValue();
            Vec3 at = f.at;
            if (f.follow) {
                Entity user = level.m_6815_(e.getKey());
                if (user == null || !user.m_20096_()) {
                    continue; // round the feet only while they stand on the ground
                }
                at = user.m_20318_(partial);
            }
            if (!far(at, cam)) {
                Silk.ground(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, f.radius, f.heights, now - f.born, f.life, f.coat, e.getKey());
            }
        }
        for (Spike k : SPIKES) {
            if (!far(k.at, cam)) {
                Silk.spike(SINK, k.at.f_82479_ - cx, k.at.f_82480_ - cy, k.at.f_82481_ - cz, k.height, now - k.born, k.coat, k.seed);
            }
        }
        for (Tentacle t : TENTACLES) {
            if (far(t.root, cam)) {
                continue;
            }
            double age = now - t.born;
            Entity body = level.m_6815_(t.body);
            Vec3 mid = body == null ? t.tip : body.m_20318_(partial).m_82520_(0.0, body.m_20206_() * 0.55, 0.0);
            Vec3 tip;
            if (age < com.hexhaki.piece.ito.ItoAwaken.RISE + com.hexhaki.piece.ito.ItoAwaken.LIFT) {
                if (mid == null) {
                    continue;
                }
                double g = com.hexhaki.piece.ito.ItoAwaken.grow(age);
                tip = t.root.m_82549_(mid.m_82546_(t.root).m_82490_(g));
                t.tip = tip;
            } else {
                if (t.tip == null) {
                    continue;
                }
                double w = com.hexhaki.piece.ito.ItoAwaken.withdraw(age);
                tip = t.root.m_82549_(t.tip.m_82546_(t.root).m_82490_(w));
            }
            ItoArt.tentacle(SINK, t.root.f_82479_ - cx, t.root.f_82480_ - cy, t.root.f_82481_ - cz, tip.f_82479_ - cx, tip.f_82480_ - cy,
                tip.f_82481_ - cz, age, t.tree, t.body);
        }
        for (Five f : FIVES) {
            if (!far(f.at, cam)) {
                Entity user = level.m_6815_(f.user);
                Vec3 from = user != null ? fist(minecraft, user, partial) : f.at;
                Silk.five(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, f.way.f_82479_, f.way.f_82480_, f.way.f_82481_, f.reach, now - f.born,
                    f.coat, f.seed);
            }
        }
        for (Map.Entry<Integer, Web> e : WEBS.entrySet()) {
            Web w = e.getValue();
            if (far(w.at, cam)) {
                continue;
            }
            // one's own web in first person, right in front of the view: fainter, so the fight can still be seen through it
            Entity user = level.m_6815_(e.getKey());
            double alpha = user != null && ownView(minecraft, user) ? 0.45 : 1.0;
            Vec3 at = w.at;
            double cup = 0.0;
            if (w.thrown >= 0) {
                double flown = now - w.thrown;
                at = at.m_82549_(w.step.m_82490_(flown));
                cup = Math.min(0.9, flown * 0.3);
                alpha = Math.min(1.0, alpha + flown * 0.15);
            }
            Silk.web(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, w.facing.f_82479_, w.facing.f_82480_, w.facing.f_82481_, w.radius, now - w.born,
                w.life, now - w.struck, cup, w.coat, alpha, e.getKey());
        }
        for (Wrapped w : WRAPPED.values()) {
            Entity body = level.m_6815_(w.body);
            if (body != null) {
                Vec3 feet = body.m_20318_(partial);
                if (!far(feet, cam) && !ownView(minecraft, body)) {
                    Silk.bound(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, body.m_20206_(), body.m_20205_() * 0.72, now - w.born, w.life, w.coat,
                        w.body);
                }
            }
        }
        for (Map.Entry<Integer, Knot> e : KNOTS.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null || ownView(minecraft, user)) {
                continue; // one's own in first person is drawn on the fist in the hand's own pass (handPass)
            }
            Knot k = e.getValue();
            Vec3 from = fist(minecraft, user, partial);
            Vec3 look = user.m_20252_(partial);
            if (!far(from, cam)) {
                Silk.wind(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, look.f_82479_, look.f_82480_, look.f_82481_,
                    ItoMoves.heatCharge(now - k.born), now - k.born, k.coat, k.seed, 1.0);
            }
        }
        for (Beam b : BEAMS) {
            double age = now - b.born;
            Entity user = level.m_6815_(b.user);
            // flying, the whip leaves the hand as it is now; once it has blown up it lies where it was fired from
            Vec3 from = user != null && age <= b.flight ? fist(minecraft, user, partial) : b.from;
            Vec3 end = b.from.m_82549_(b.way.m_82490_(b.length));
            Vec3 way = end.m_82546_(from);
            double length = way.m_82553_();
            if (length < 1.0E-3 || far(from, cam) && far(end, cam)) {
                continue;
            }
            way = way.m_82490_(1.0 / length);
            boolean own = user != null && ownView(minecraft, user);
            if (own && length > OWN_BEAM_GAP + 1.0) {
                // one's own whip in first person starts a little ahead of the view (a thick rope seen from right behind the fist is a
                // flat red wedge across the screen)
                from = from.m_82549_(way.m_82490_(OWN_BEAM_GAP));
                length -= OWN_BEAM_GAP;
            }
            Silk.whip(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, way.f_82479_, way.f_82480_, way.f_82481_, length, b.charge,
                age, b.flight, b.coat, b.seed, own);
        }
        for (Scatter c : SCATTERS) {
            if (!far(c.at, cam)) {
                if (c.heat) {
                    Silk.blaze(SINK, c.at.f_82479_ - cx, c.at.f_82480_ - cy, c.at.f_82481_ - cz, c.size, now - c.born, c.coat, c.seed);
                } else {
                    Silk.burst(SINK, c.at.f_82479_ - cx, c.at.f_82480_ - cy, c.at.f_82481_ - cz, c.size, now - c.born, c.coat, c.seed);
                }
            }
        }
        for (Seen k : SEEN) {
            if (!far(k.feet, cam)) {
                Silk.threads(SINK, k.feet.f_82479_ - cx, k.feet.f_82480_ - cy, k.feet.f_82481_ - cz, k.height, now, k.coat, k.id);
            }
        }
        for (Scatter w : WEAVING.values()) {
            if (!far(w.at, cam)) {
                Silk.weaving(SINK, w.at.f_82479_ - cx, w.at.f_82480_ - cy, w.at.f_82481_ - cz, w.size, now - w.born, w.coat, w.seed);
            }
        }
        for (Lash l : LASHES) {
            Entity user = level.m_6815_(l.user);
            Vec3 way = user instanceof net.minecraft.world.entity.player.Player ? user.m_20252_(partial) : l.way;
            // round the shoulders, so that the crescents sweep past the body and not out of it; one's own a little under the view
            Vec3 from = user == null ? l.at : ownView(minecraft, user) ? user.m_20299_(partial).m_82520_(0.0, -0.35, 0.0)
                : user.m_20318_(partial).m_82520_(0.0, user.m_20206_() * 0.68, 0.0);
            if (!far(from, cam)) {
                Silk.claw(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, way.f_82479_, way.f_82480_, way.f_82481_, ItoMoves.SLASH_REACH, l.which,
                    now - l.born, l.coat, l.seed);
            }
        }
        for (Map.Entry<Integer, Bullet> e : BULLETS.entrySet()) {
            Bullet b = e.getValue();
            double age = now - b.born;
            Vec3 p = b.from.m_82549_(b.step.m_82490_(age));
            double l = Math.max(1.0E-6, b.step.m_82553_());
            double ux = b.step.f_82479_ / l;
            double uy = b.step.f_82480_ / l;
            double uz = b.step.f_82481_ / l;
            if (!far(b.from, cam)) {
                Silk.leave(SINK, b.from.f_82479_ - cx, b.from.f_82480_ - cy, b.from.f_82481_ - cz, ux, uy, uz, 0.8, age, b.coat, b.seed);
            }
            if (!far(p, cam)) {
                Silk.bullet(SINK, p.f_82479_ - cx, p.f_82480_ - cy, p.f_82481_ - cz, ux, uy, uz, age, b.coat, b.seed);
            }
        }
        for (Map.Entry<Integer, Held> e : HELD.entrySet()) {
            Held h = e.getValue();
            Entity user = level.m_6815_(h.user);
            if (user == null || !(level.m_6815_(e.getKey()) instanceof LivingEntity body)) {
                continue;
            }
            Vec3 feet = body.m_20318_(partial);
            if (far(feet, cam)) {
                continue;
            }
            Vec3 from = fist(minecraft, user, partial);
            double yaw = Math.toRadians(body.f_20884_ + (body.f_20883_ - body.f_20884_) * partial);
            double sx = Math.cos(yaw);
            double sz = Math.sin(yaw);
            double height = body.m_20206_();
            double w = body.m_20205_() * 0.5;
            double[] p = POINTS;
            put(p, 0, feet.f_82479_, feet.f_82480_ + height * 0.95, feet.f_82481_, cam);
            put(p, 1, feet.f_82479_ + sx * w * 1.1, feet.f_82480_ + height * 0.7, feet.f_82481_ + sz * w * 1.1, cam);
            put(p, 2, feet.f_82479_ - sx * w * 1.1, feet.f_82480_ + height * 0.7, feet.f_82481_ - sz * w * 1.1, cam);
            put(p, 3, feet.f_82479_ + sx * w * 0.5, feet.f_82480_ + height * 0.12, feet.f_82481_ + sz * w * 0.5, cam);
            put(p, 4, feet.f_82479_ - sx * w * 0.5, feet.f_82480_ + height * 0.12, feet.f_82481_ - sz * w * 0.5, cam);
            double gone = h.gone >= 0 ? Math.min(1.0, (now - h.gone) / PART) : 0.0;
            Silk.puppet(SINK, from.f_82479_ - cx, from.f_82480_ - cy, from.f_82481_ - cz, p, now - h.born, gone, h.coat, h.user);
        }
        SkyRoad.draw(SINK, minecraft, level, cam, partial);
        for (Map.Entry<Integer, long[]> e : STITCHES.entrySet()) {
            Entity user = level.m_6815_(e.getKey());
            if (user == null || ownView(minecraft, user)) {
                continue;
            }
            Vec3 feet = user.m_20318_(partial);
            if (!far(feet, cam)) {
                ItoArt.stitch(SINK, feet.f_82479_ - cx, feet.f_82480_ + user.m_20206_() * 0.55 - cy, feet.f_82481_ - cz, user.m_20206_(),
                    now - e.getValue()[0], e.getValue()[1], e.getKey());
            }
        }
        for (Hit h : HITS) {
            if (!far(h.at, cam)) {
                double x = h.at.f_82479_ - cx;
                double y = h.at.f_82480_ - cy;
                double z = h.at.f_82481_ - cz;
                if (h.five) {
                    Silk.fiveCuts(SINK, x, y, z, h.way.f_82479_, h.way.f_82480_, h.way.f_82481_, h.size * 0.65, now - h.born, h.coat, h.seed);
                } else {
                    Silk.strike(SINK, x, y, z, h.way.f_82479_, h.way.f_82480_, h.way.f_82481_, h.size * 0.8, h.size > 0.95 ? 3 : h.size > 0.7 ? 2 : 1, now - h.born,
                        h.coat, h.seed);
                }
            }
        }
    }

    static void put(double[] p, int k, double x, double y, double z, Vec3 cam) {
        p[k * 3] = x - cam.f_82479_;
        p[k * 3 + 1] = y - cam.f_82480_;
        p[k * 3 + 2] = z - cam.f_82481_;
    }

    static boolean ownView(Minecraft minecraft, Entity user) {
        return user == minecraft.f_91074_ && minecraft.f_91066_.m_92176_() == net.minecraft.client.CameraType.FIRST_PERSON;
    }

    static void clear() {
        LASHES.clear();
        BULLETS.clear();
        HITS.clear();
        FIVES.clear();
        WRAPPED.clear();
        WEAVING.clear();
        KNOTS.clear();
        BEAMS.clear();
        SCATTERS.clear();
        STREAMS.clear();
        SEEN.clear();
        HELD.clear();
        WEBS.clear();
        CAGES.clear();
        FIELDS.clear();
        SPIKES.clear();
        TENTACLES.clear();
        STITCHES.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
