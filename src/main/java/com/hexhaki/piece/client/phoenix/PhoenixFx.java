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
package com.hexhaki.piece.client.phoenix;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.phoenix.KickScene;
import com.hexhaki.piece.phoenix.PhoenixArt;
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.phoenix.PhoenixRules;
import com.hexhaki.piece.phoenix.ToriSounds;
import com.hexhaki.piece.server.PhoenixMoves;
import com.hexhaki.piece.server.PhoenixServer;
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
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Tori Tori no Mi on every client. The full phoenix (HexB1tDev's GeckoLib model, client/phoenix/PhoenixRenderer, posed by
 * phoenix/PhoenixRig: its idle and walk on the ground, its hover, flight, fast flight and glide in the air, the move's own clip over
 * them, leaning into its climbs and dives) is drawn in place of each player who is it, opening out of a body of blue fire as it comes and
 * closing back into it as it goes; one's own camera pulled back to see the whole bird ({@link #camera}) and the hands hidden. The half
 * form's arms are the model's own wings and its tails ride on the lower back (client/phoenix/PhoenixClient.renderBody, {@link #wings}), and
 * its player never stands: its flight is kept on. Majestic Kick is a cutscene (phoenix/KickScene) filmed for its
 * own kicker in the third person ({@link #shot}), the keys, the look and the panels held through it, and then the camera is handed back.
 * Every move's effects (server/PhoenixMoves, S2CUoFx 400 to 419) are drawn as 3D fire (phoenix/PhoenixArt).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class PhoenixFx {
    /** One's own camera behind the full phoenix's eyes (blocks), on the look's own line so the crosshair stays true. */
    static final double BACK = 14.0;
    /** Effects farther than this from the camera are not drawn (blocks). */
    static final double FAR = 96.0;
    /** A move's clip of the full phoenix blended in and out over these (seconds). */
    static final double BLEND_IN = 0.1;
    static final double BLEND_OUT = 0.2;

    /** A player in a form, as this client sees it. */
    static final class Entry {
        int phase;
        long since;
        int clip = -1;
        double from;
        double to;
        int mode;
        long clipStart;
        double inFrom;
        double lastWeight;
        double air;
        double airO;
        final PhoenixRenderer.Body body = new PhoenixRenderer.Body();
        final PhoenixRenderer.Body wings = new PhoenixRenderer.Body();
        /** Its walking cycle, carried on tick by tick (a change of pace never jumps it). */
        final com.hexhaki.piece.anim.Gait gait = new com.hexhaki.piece.anim.Gait();
        /** What the last frame drew: the bird's bone matrices, its feet, yaw, size and lean (its effects are placed by them). */
        double[][] matrices;
        Vec3 feet = Vec3.f_82478_;
        float yaw;
        double scale;
        double tilt;
        /** How far its lean along its flight is levelled out for a move aimed from its beak or its talon (0 to 1; now and a tick ago). */
        double level;
        double levelO;
        long rushStart = -1;
        Vec3 rushWay = new Vec3(0, 0, 1);
        long gatherStart = -1;
        long twisterUp = -1;
        long twisterOver = -1;
        Vec3 twisterFoot = Vec3.f_82478_;
        Vec3 twisterFootO = Vec3.f_82478_;
        long sunStart = -1;

        Entry() {
            this.wings.semi = true;
        }
    }

    /** Majestic Kick as this client sees it (phoenix/KickScene): the scene's frame laid between where it was cast and its target. */
    static final class Kick {
        final int user;
        final boolean full;
        final int target;
        final long start;
        /** Where the kicker was as it was cast ({@link #own}: as its own client had it), and the lean it was flying with then. */
        Vec3 from;
        boolean own;
        final double leaned;
        /** The target's middle (now and a tick ago) until the blow, half its width and its height; the flat way to it. */
        Vec3 foe;
        Vec3 foeO;
        double half = 0.3;
        double tall = 1.8;
        Vec3 way;
        /** How long the fall is (blocks; less where something is in the way), and whether the blow has landed. */
        double line = -1.0;
        boolean struck;

        Kick(int user, int target, boolean full, long start, Vec3 from, Vec3 way) {
            this.user = user;
            this.target = target;
            this.full = full;
            this.start = start;
            this.from = from;
            this.way = way;
            this.leaned = PhoenixFlight.flown(user);
        }

        double time(float partial) {
            return clock - this.start + partial;
        }

        /** The target as it is now, and the way to it, until it is struck. */
        void see(ClientLevel level) {
            Entity body = level.m_6815_(this.target);
            if (body != null && !this.struck && this.time(0.0F) <= KickScene.HIT) {
                this.foeO = this.foe;
                this.half = body.m_20205_() * 0.5;
                this.tall = body.m_20206_();
                this.foe = body.m_20182_().m_82520_(0.0, this.tall * 0.5, 0.0);
                Vec3 to = this.foe.m_82546_(this.from);
                double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
                if (flat > 1.0) {
                    this.way = new Vec3(to.f_82479_ / flat, 0.0, to.f_82481_ / flat);
                }
            } else {
                this.foeO = this.foe;
            }
        }

        Vec3 aim(float partial) {
            return this.foe == null ? this.from.m_82549_(this.way.m_82490_(8.0)) : this.foeO == null ? this.foe : lerp(this.foeO, this.foe, partial);
        }

        float yaw() {
            return (float) Math.toDegrees(Math.atan2(-this.way.f_82479_, this.way.f_82481_));
        }

        /** {@code at} ({right, up, along} of the target's middle {@code aim}) in the world. */
        Vec3 world(Vec3 aim, double right, double up, double along) {
            return aim.m_82520_(-this.way.f_82481_ * right + this.way.f_82479_ * along, up, this.way.f_82479_ * right + this.way.f_82481_ * along);
        }

        /** The kicker's feet by the scene {@code t} ticks in, or null while the target has not been seen. */
        Vec3 feet(double t) {
            if (this.foe == null) {
                return null;
            }
            double[] stop = KickScene.stop(this.half, this.tall, toe(this.full));
            if (this.line < 0.0 && t >= KickScene.RISE) {
                this.line = this.room(stop);
            }
            Vec3 off = this.from.m_82546_(this.foe);
            double along = off.f_82479_ * this.way.f_82479_ + off.f_82481_ * this.way.f_82481_;
            double aside = off.f_82481_ * this.way.f_82479_ - off.f_82479_ * this.way.f_82481_;
            double[] at = new double[2];
            KickScene.path(this.full, t, new double[] {along, off.f_82480_}, stop, this.line < 0.0 ? KickScene.line(this.full) : this.line, at);
            return this.world(this.foe, aside * (1.0 - KickScene.rise(t)), at[1], at[0]);
        }

        /** How long a fall there is room for: the whole of it, or as far as the first thing over the target. */
        private double room(double[] stop) {
            double whole = KickScene.line(this.full);
            Minecraft minecraft = Minecraft.m_91087_();
            if (minecraft.f_91074_ == null) {
                return whole;
            }
            double[] apex = KickScene.apex(whole, stop);
            Vec3 low = this.world(this.foe, 0.0, stop[1] + 1.0, stop[0]);
            Vec3 high = this.world(this.foe, 0.0, apex[1] + 1.0, apex[0]);
            Vec3 clear = com.hexhaki.piece.client.dragon.DragonCamera.clip(minecraft.f_91074_, low, high);
            return Math.max(2.0, Math.min(whole, clear.m_82554_(low) - 0.6));
        }
    }

    private static final double[] REARED = {2.0, 1.2};

    /** The foot that meets the target, off the kicker's own feet {ahead, up} (blocks). */
    static double[] toe(boolean full) {
        if (!full) {
            return KickScene.FOOT;
        }
        PhoenixRig rig = PhoenixRig.get();
        return rig == null ? REARED : rig.talonAt(PhoenixRules.FULL_SCALE, KickScene.REARED);
    }

    record Shot(Vec3 from, Vec3 v, long born, int life, double charge, int seed) {
    }

    /** One fire bullet, flown here as the server flies it: straight on, then bent to its mark (PhoenixRules.bend). */
    static final class Bullet {
        final long born;
        final int life;
        final int mark;
        final int seed;
        Vec3 at;
        Vec3 atO;
        Vec3 v;

        Bullet(Vec3 at, Vec3 v, long born, int life, int mark, int seed) {
            this.at = at;
            this.atO = at;
            this.v = v;
            this.born = born;
            this.life = life;
            this.mark = mark;
            this.seed = seed;
        }

        void tick(ClientLevel level) {
            Entity body = this.mark < 0 || clock - this.born < PhoenixRules.BULLET_FREE ? null : level.m_6815_(this.mark);
            if (body != null && body.m_6084_()) {
                double[] to = {this.v.f_82479_, this.v.f_82480_, this.v.f_82481_};
                Vec3 off = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0).m_82546_(this.at);
                PhoenixRules.bend(to, off.f_82479_, off.f_82480_, off.f_82481_, PhoenixRules.BULLET_TURN);
                this.v = new Vec3(to[0], to[1], to[2]);
            }
            this.atO = this.at;
            this.at = this.at.m_82549_(this.v);
        }
    }

    record Burst(Vec3 at, Vec3 way, double size, long born, int seed) {
    }

    record Vortex(Vec3 at, Vec3 way, Vec3 u, Vec3 v, double room, long born, int seed) {
    }

    /** A vortex set off: its blasts one after another along it. */
    record Chain(Vec3 at, Vec3 way, double length, long born, int seed) {
    }

    record Boom(Vec3 at, double radius, long born, int seed) {
    }

    /** The flames left on the floor, and the floor's height at each of their places. */
    record Pool(Vec3 at, double radius, long born, int seed, double[] heights) {
    }

    record Mend(Vec3 at, double height, long born, int seed) {
    }

    record Regen(int user, long born, int life) {
    }

    record Change(int user, long born, int phase) {
    }

    static final Map<Integer, Entry> ENTRIES = new HashMap<>();
    static final Map<Integer, Kick> KICKS = new HashMap<>();
    static final Map<Integer, Bullet> BULLETS = new HashMap<>();
    static final Map<Integer, Shot> SUNS = new HashMap<>();
    static final List<Burst> BURSTS = new ArrayList<>();
    static final List<Burst> KICK_HITS = new ArrayList<>();
    static final List<Vortex> VORTICES = new ArrayList<>();
    static final List<Boom> BOOMS = new ArrayList<>();
    static final List<Pool> POOLS = new ArrayList<>();
    static final List<Chain> CHAINS = new ArrayList<>();
    static final List<Boom> SCATTERS = new ArrayList<>();
    static final List<Mend> MENDS = new ArrayList<>();
    static final List<Regen> REGENS = new ArrayList<>();
    static final List<Change> CHANGES = new ArrayList<>();
    static final int MOST = 64;
    static long clock;
    private static boolean kitAdded;
    private static int seeds;

    private PhoenixFx() {
    }

    static <T> void add(List<T> list, T item) {
        if (list.size() >= MOST) {
            list.remove(0);
        }
        list.add(item);
    }

    /** One's own form now (PhoenixRules.HUMAN when none): the panel and the style's lock ask. */
    public static int selfPhase() {
        Player self = Minecraft.m_91087_().f_91074_;
        Entry e = self == null || ENTRIES.isEmpty() ? null : ENTRIES.get(self.m_19879_());
        return e == null ? PhoenixRules.HUMAN : e.phase;
    }

    /** Whether one's own player is in a form, half or full (from the change to the way back): client/CombatMode.zoan and FormView ask. */
    public static boolean selfOut() {
        return selfPhase() != PhoenixRules.HUMAN;
    }

    /** Whether {@code id} is drawn as the full phoenix now (the human hidden: client/FormPainSounds asks). */
    public static boolean inForm(int id) {
        Entry e = ENTRIES.isEmpty() ? null : ENTRIES.get(id);
        return e != null && PhoenixRules.humanHidden(e.phase, clock - e.since);
    }

    /** Whether {@code body} is the full phoenix: its wings reach far past the player's own box, so it is drawn when that is off screen. */
    public static boolean wide(Entity body) {
        return !ENTRIES.isEmpty() && inForm(body.m_19879_());
    }

    static Vec3 unit(Vec3 v) {
        return v.m_82556_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : v.m_82541_();
    }

    /** client/dragon/UoFx hands on the Phoenix fruit's messages (400 to 419). */
    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        Entry e = ENTRIES.get(m.user());
        switch (m.kind()) {
            case PhoenixServer.FORM -> form(m);
            case PhoenixServer.REGEN -> add(REGENS, new Regen(m.user(), clock, m.ticks()));
            case PhoenixMoves.CLIP -> {
                if (e != null) {
                    if (m.id() < 0) {
                        if (e.clip >= 0) {
                            // let go: held where it is and blended out from there
                            double t = clipTime(e, 0.0F);
                            e.from = t;
                            e.to = t;
                            e.mode = 0;
                            e.inFrom = e.lastWeight;
                            e.clipStart = clock;
                        }
                    } else {
                        e.inFrom = e.clip >= 0 ? e.lastWeight : 0.0;
                        e.clip = m.id();
                        e.from = m.bx();
                        e.to = m.by();
                        e.mode = Math.round(m.size());
                        e.clipStart = clock;
                    }
                }
            }
            case PhoenixMoves.BULLET -> {
                if (BULLETS.size() < MOST * 2) {
                    BULLETS.put(m.id(), new Bullet(at, a, clock, m.ticks(), Math.round(m.bx()), m.id()));
                }
            }
            case PhoenixMoves.BULLET_END -> {
                BULLETS.remove(m.id());
                add(BURSTS, new Burst(at, unit(a), 0.45, clock, ++seeds));
            }
            case PhoenixMoves.BURN -> add(BURSTS, new Burst(at, unit(a), m.size(), clock, ++seeds));
            case PhoenixMoves.FLAMES -> {
                Vec3 way = unit(a);
                Vec3 u = Math.abs(way.f_82480_) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).m_82537_(way).m_82541_();
                add(VORTICES, new Vortex(at, way, u, way.m_82537_(u).m_82541_(), m.bx(), clock, m.id()));
            }
            case PhoenixMoves.FLAMES_BURST -> {
                VORTICES.removeIf(v -> v.seed() == m.id());
                add(CHAINS, new Chain(at, unit(a), m.bx(), clock, m.id()));
            }
            case PhoenixMoves.KICK -> {
                if (m.id() < 0) {
                    KICKS.remove(m.user());
                } else {
                    kick(m.user(), m.id(), m.bx() > 0.5F, at);
                }
            }
            case PhoenixMoves.KICK_HIT -> {
                add(KICK_HITS, new Burst(at, unit(a), m.bx() > 0.5F ? 1.0 : 0.0, clock, m.id()));
                Kick k = KICKS.get(m.user());
                if (k != null) {
                    k.struck = true;
                }
            }
            case PhoenixMoves.RUSH -> {
                if (e != null) {
                    e.rushStart = clock;
                    e.rushWay = unit(a);
                }
            }
            case PhoenixMoves.TWISTER -> {
                if (e != null) {
                    if (m.id() == 0) {
                        e.gatherStart = clock;
                        e.twisterUp = -1;
                        e.twisterOver = -1;
                    } else if (m.id() == 1) {
                        e.gatherStart = -1;
                        e.twisterUp = clock;
                        e.twisterOver = -1;
                        e.twisterFoot = at;
                        e.twisterFootO = at;
                        long up = clock;
                        com.hexhaki.piece.client.LoopSound.play(ToriSounds.TORNADO, body(m.user()), 2.2F, 0.9F, true, true, 3.0,
                            () -> e.twisterUp == up && e.twisterOver < 0);
                    } else {
                        e.gatherStart = -1;
                        if (e.twisterUp >= 0 && e.twisterOver < 0) {
                            e.twisterOver = clock;
                            if (m.size() > 0.05F) {
                                add(SCATTERS, new Boom(e.twisterFoot, m.size(), clock, ++seeds));
                            }
                        }
                    }
                }
            }
            case PhoenixMoves.SUN -> {
                if (e != null) {
                    e.sunStart = m.id() == 1 ? clock : -1;
                    if (m.id() == 1) {
                        long from = clock;
                        com.hexhaki.piece.client.LoopSound.rising(ToriSounds.BALL, body(m.user()), 1.6F,
                            () -> 0.75 + 0.45 * PhoenixRules.sunCharge(clock - from), 2.0, () -> e.sunStart == from);
                    }
                }
            }
            case PhoenixMoves.SUN_SHOT -> {
                if (SUNS.size() < MOST) {
                    SUNS.put(m.id(), new Shot(at, a, clock, m.ticks(), m.size(), m.id()));
                }
            }
            case PhoenixMoves.SUN_BOOM -> {
                SUNS.remove(m.id());
                add(BOOMS, new Boom(at, m.size(), clock, m.id()));
                if (m.bx() > 0.0F) {
                    Vec3 floor = at.m_82520_(0.0, -m.by(), 0.0);
                    double[] heights = new double[PhoenixArt.places(m.bx())];
                    for (int k = 0; k < heights.length; k++) {
                        double[] p = PhoenixArt.place(m.id() + 1, k, m.bx());
                        heights[k] = com.hexhaki.piece.client.mera.MeraFx.floor(floor.m_82520_(p[0], 0.0, p[1]));
                    }
                    add(POOLS, new Pool(floor, m.bx(), clock, m.id() + 1, heights));
                }
            }
            case PhoenixMoves.MEND -> add(MENDS, new Mend(at, m.size(), clock, ++seeds));
            default -> {
            }
        }
    }

    private static Entity body(int id) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        return level == null ? null : level.m_6815_(id);
    }

    /** A form's phase begun (or told again): the form seen, its change's fire, one's own flight kept. */
    static void form(S2CUoFx m) {
        int phase = m.id();
        Entry e = ENTRIES.get(m.user());
        if (phase == PhoenixRules.HUMAN) {
            ENTRIES.remove(m.user());
            KICKS.remove(m.user());
            return;
        }
        if (e == null) {
            e = new Entry();
            ENTRIES.put(m.user(), e);
        }
        boolean changed = e.phase != phase;
        e.phase = phase;
        e.since = clock - m.ticks();
        if (changed && (phase == PhoenixRules.SEMI_IN || phase == PhoenixRules.FULL_IN || phase == PhoenixRules.SEMI_OUT
            || phase == PhoenixRules.FULL_OUT)) {
            // every change burns: the fire takes the shape of the form to come before it stands there (never a body scaled)
            CHANGES.removeIf(c -> c.user() == m.user());
            add(CHANGES, new Change(m.user(), clock - m.ticks(), phase));
        }
        if (!PhoenixRules.full(phase)) {
            e.clip = -1;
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
            ClientKits.KITS.put(Fruit.TORI, new PhoenixClient());
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        for (Iterator<Map.Entry<Integer, Entry>> it = ENTRIES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, Entry> en = it.next();
            if (!(level.m_6815_(en.getKey()) instanceof Player player)) {
                it.remove();
                continue;
            }
            Entry e = en.getValue();
            e.airO = e.air;
            boolean aloft = player.m_150110_().f_35935_ || !player.m_20096_();
            e.air += ((aloft ? 1.0 : 0.0) - e.air) * 0.25;
            e.levelO = e.level;
            Kick k = KICKS.get(en.getKey());
            boolean aimed = e.sunStart >= 0 || k != null && k.full && k.time(0.0F) < KickScene.OVER;
            e.level += ((aimed ? 1.0 : 0.0) - e.level) * 0.35;
            e.twisterFootO = e.twisterFoot;
            if (e.twisterUp >= 0 && e.twisterOver < 0) {
                e.twisterFoot = player.m_20182_(); // the tornado goes where the phoenix in its heart goes, and falls where it ended
            }
        }
        keepAloft(minecraft);
        for (Kick k : KICKS.values()) {
            k.see(level);
            beat(level, k);
        }
        KICKS.values().removeIf(k -> k.time(0.0F) > KickScene.OVER + 10);
        cinema(minecraft);
        for (Bullet b : BULLETS.values()) {
            b.tick(level);
        }
        BULLETS.values().removeIf(b -> clock - b.born > b.life);
        CHAINS.removeIf(c -> clock - c.born() > PhoenixArt.chainLife(c.length()));
        SCATTERS.removeIf(b -> clock - b.born() > PhoenixArt.SCATTER_LIFE);
        SUNS.values().removeIf(b -> clock - b.born() > b.life() + 2);
        BURSTS.removeIf(b -> clock - b.born() > PhoenixArt.BURST_LIFE);
        KICK_HITS.removeIf(b -> clock - b.born() > PhoenixArt.KICK_LIFE);
        VORTICES.removeIf(v -> clock - v.born() > PhoenixRules.FLAMES_LIFE);
        BOOMS.removeIf(b -> clock - b.born() > PhoenixArt.BOOM_LIFE);
        POOLS.removeIf(b -> clock - b.born() > PhoenixRules.POOL_LIFE);
        MENDS.removeIf(b -> clock - b.born() > PhoenixArt.MEND_LIFE);
        REGENS.removeIf(r -> clock - r.born() > r.life());
        CHANGES.removeIf(c -> clock - c.born() > PhoenixRules.length(c.phase()) + 14);
    }

    /**
     * The half form never stands: one's own flight is kept on while it is out (the game lets a flier land and stop flying), lifted off
     * the ground if it touched it, the server told as the game tells it.
     */
    static void keepAloft(Minecraft minecraft) {
        LocalPlayer self = minecraft.f_91074_;
        if (self == null || ENTRIES.isEmpty()) {
            return;
        }
        Entry e = ENTRIES.get(self.m_19879_());
        if (e == null || e.phase != PhoenixRules.SEMI_IN && e.phase != PhoenixRules.SEMI) {
            return;
        }
        Abilities abilities = self.m_150110_();
        if (!abilities.f_35936_) {
            return; // the server has not given the flight yet
        }
        if (!abilities.f_35935_) {
            abilities.f_35935_ = true;
            ((Player) self).m_6885_();
        }
        if (self.m_20096_()) {
            Vec3 v = self.m_20184_();
            self.m_20256_(new Vec3(v.f_82479_, Math.max(v.f_82480_, 0.16), v.f_82481_));
        }
    }

    /** {@code user}'s Majestic Kick begins, on {@code target}, from {@code at}. */
    private static void kick(int user, int target, boolean full, Vec3 at) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        double yaw = level.m_6815_(user) instanceof Player p ? Math.toRadians(p.m_146908_()) : 0.0;
        Kick k = new Kick(user, target, full, clock, at, new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw)));
        k.see(level);
        KICKS.put(user, k);
        cinema(Minecraft.m_91087_());
    }

    /** The scene's own bursts of flame: one that throws it down at the target, one as the foot meets the body. */
    private static void beat(ClientLevel level, Kick k) {
        int t = (int) (clock - k.start);
        if (t != KickScene.DIVE && t != KickScene.CONTACT || k.foe == null || !(level.m_6815_(k.user) instanceof Player p)) {
            return;
        }
        double a = Math.toRadians(KickScene.FALL);
        double size = k.full ? 1.1 : 0.9;
        if (t == KickScene.DIVE) {
            Vec3 back = new Vec3(-k.way.f_82479_ * Math.cos(a), Math.sin(a), -k.way.f_82481_ * Math.cos(a));
            add(BURSTS, new Burst(p.m_20182_().m_82520_(0.0, k.full ? 1.75 : 1.1, 0.0).m_82549_(back.m_82490_(0.6 * size)), back, 0.8 * size, clock, ++seeds));
        } else {
            add(BURSTS, new Burst(k.world(k.foe, 0.0, 0.0, -k.half - 0.05), k.way, size, clock, ++seeds));
        }
    }

    /** Whether Majestic Kick has one's own body now: nothing else is done and nothing moves it until it is over (client/BodyLock asks). */
    public static boolean holds() {
        Player self = KICKS.isEmpty() ? null : Minecraft.m_91087_().f_91074_;
        Kick k = self == null ? null : KICKS.get(self.m_19879_());
        return k != null && k.time(0.0F) < KickScene.OVER;
    }

    // ------------------------------------------------------------------------------------------------------ the full phoenix drawn

    static double smooth(double x) {
        double u = Math.max(0.0, Math.min(1.0, x));
        return u * u * (3.0 - 2.0 * u);
    }

    static double ticks(Entry e, float partial) {
        return clock - e.since + partial;
    }

    /** The time into its clip {@code e}'s move is now (seconds). */
    static double clipTime(Entry e, float partial) {
        double elapsed = (clock - e.clipStart + partial) / 20.0;
        if (e.mode == 1 && e.to > e.from) {
            return e.from + elapsed % (e.to - e.from);
        }
        return Math.min(e.to, e.from + elapsed);
    }

    /** {@code e}'s move now: {clip time, weight}, or null. */
    static double[] action(Entry e, float partial, String[] clip) {
        if (e.clip < 0 || e.clip >= PhoenixRig.CLIPS.size()) {
            return null;
        }
        double elapsed = (clock - e.clipStart + partial) / 20.0;
        double t = clipTime(e, partial);
        double over = e.mode == 0 ? e.from + elapsed - e.to : -1.0;
        double in = e.inFrom + (1.0 - e.inFrom) * smooth(elapsed / BLEND_IN);
        double out = over <= 0.0 ? 1.0 : 1.0 - smooth(over / BLEND_OUT);
        double w = Math.min(in, out);
        if (w <= 0.0) {
            e.clip = -1;
            e.lastWeight = 0.0;
            return null;
        }
        e.lastWeight = w;
        clip[0] = PhoenixRig.CLIPS.get(e.clip);
        return new double[] {t, w};
    }

    static float yaw(Player player, float partial) {
        return player.f_20886_ + (float) wrap(player.f_20885_ - player.f_20886_) * partial;
    }

    static double wrap(double degrees) {
        double d = degrees % 360.0;
        return d >= 180.0 ? d - 360.0 : d < -180.0 ? d + 360.0 : d;
    }

    /** The way the bird faces: the look's, turned to the kick's target while it kicks. */
    static float facing(Player player, float partial) {
        float yaw = yaw(player, partial);
        Kick k = KICKS.isEmpty() ? null : KICKS.get(player.m_19879_());
        return k == null ? yaw : yaw + (float) (wrap(k.yaw() - yaw) * turned(k.time(partial)));
    }

    /** How far the kicker is turned to its target by the scene and not by its own look (0 to 1). */
    static double turned(double t) {
        return Math.min(smooth(t / 5.0), 1.0 - KickScene.home(t));
    }

    /** {@code e}'s full phoenix pose this frame. */
    static Map<String, double[]> pose(Entry e, PhoenixRig rig, Player player, float partial, boolean semi) {
        PhoenixRig.State s = new PhoenixRig.State();
        s.seconds = (player.f_19797_ + partial) / 20.0 + (player.m_19879_() % 13) * 0.17;
        double dx = player.m_20185_() - player.f_19790_;
        double dy = player.m_20186_() - player.f_19791_;
        double dz = player.m_20189_() - player.f_19792_;
        e.gait.advance(player.f_19797_, Math.sqrt(dx * dx + dz * dz), PhoenixRig.WALK_SPEED, 0.6, 1.6, PhoenixRig.FAST_SPEED, 0.8, 1.2);
        s.speed = e.gait.speed(partial);
        s.walkTime = e.gait.walk(partial);
        s.climb = dy;
        s.air = semi ? 1.0 : e.airO + (e.air - e.airO) * partial;
        if (!semi) {
            Kick k = KICKS.isEmpty() ? null : KICKS.get(player.m_19879_());
            String[] clip = new String[1];
            double[] act = k != null && k.time(partial) < KickScene.OVER ? null : action(e, partial, clip);
            if (act != null) {
                s.action = clip[0];
                s.actionTime = act[0];
                s.actionWeight = act[1];
            } else if (k != null) {
                // the kick: its talon's clip on the whole bird, its wings' own beats over that
                double t = k.time(partial);
                s.action = PhoenixRig.TALON;
                s.actionTime = KickScene.talon(t);
                s.actionWeight = KickScene.talonShare(t);
                s.wings = PhoenixRig.BEAT;
                s.wingsTime = KickScene.beat(t);
                s.wingsWeight = KickScene.beatShare(t);
            }
            if (e.phase == PhoenixRules.FULL_IN && s.action == null) {
                // opening out of the fire: one great beat of the wings
                s.action = PhoenixRig.BEAT;
                s.actionTime = Math.min(1.4, ticks(e, partial) / 20.0);
                s.actionWeight = smooth(ticks(e, partial) / 6.0);
            }
            return rig.pose(s);
        }
        Map<String, double[]> pose = rig.semi(s);
        PhoenixRules.semiTails(pose);
        return pose;
    }

    /** The arms (and their sleeves) not drawn for this frame's body while they are the half form's wings (restored after it). */
    private static net.minecraft.client.model.geom.ModelPart[] armsHidden;

    /** In the half form the arms are the wings: the player's own arms are not drawn once the wings have grown out of them. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hideArms(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty() || event.isCanceled() || !(event.getRenderer().m_7200_() instanceof net.minecraft.client.model.PlayerModel<?> model)) {
            return;
        }
        Entry e = ENTRIES.get(event.getEntity().m_19879_());
        if (e == null || !PhoenixRules.semi(e.phase) || PhoenixRules.semiGrow(e.phase, ticks(e, event.getPartialTick())) < 0.5) {
            return;
        }
        armsHidden = new net.minecraft.client.model.geom.ModelPart[] {model.f_102811_, model.f_103375_, model.f_102812_, model.f_103374_};
        for (int k = 0; k < armsHidden.length; k++) {
            if (armsHidden[k].f_104207_) {
                armsHidden[k].f_104207_ = false;
            } else {
                armsHidden[k] = null;
            }
        }
    }

    @SubscribeEvent
    public static void showArms(RenderPlayerEvent.Post event) {
        if (armsHidden != null) {
            for (net.minecraft.client.model.geom.ModelPart part : armsHidden) {
                if (part != null) {
                    part.f_104207_ = true;
                }
            }
            armsHidden = null;
        }
    }

    /** The half form's own turns while the kick turns it (now and a tick ago: body, head), put back after it is drawn. */
    private static Player turnedOne;
    private static final float[] TURNS = new float[4];

    /** Majestic Kick in the half form: the body drawn square to its target, however its look came to it. */
    @SubscribeEvent(priority = EventPriority.LOW)
    public static void turnBody(RenderPlayerEvent.Pre event) {
        unturn();
        Player player = event.getEntity();
        Kick k = KICKS.isEmpty() || event.isCanceled() ? null : KICKS.get(player.m_19879_());
        if (k == null || k.full) {
            return;
        }
        double share = turned(k.time(event.getPartialTick()));
        if (share <= 0.0) {
            return;
        }
        turnedOne = player;
        TURNS[0] = player.f_20883_;
        TURNS[1] = player.f_20884_;
        TURNS[2] = player.f_20885_;
        TURNS[3] = player.f_20886_;
        float to = k.yaw();
        player.f_20883_ += (float) (wrap(to - player.f_20883_) * share);
        player.f_20884_ = player.f_20883_;
        player.f_20885_ += (float) (wrap(to - player.f_20885_) * share);
        player.f_20886_ = player.f_20885_;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void turnBack(RenderPlayerEvent.Post event) {
        unturn();
    }

    private static void unturn() {
        if (turnedOne != null) {
            turnedOne.f_20883_ = TURNS[0];
            turnedOne.f_20884_ = TURNS[1];
            turnedOne.f_20885_ = TURNS[2];
            turnedOne.f_20886_ = TURNS[3];
            turnedOne = null;
        }
    }

    /** A player in the full phoenix: drawn as the bird (in the world, and small in the inventory's portrait), never as the human. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hideHuman(RenderPlayerEvent.Pre event) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Player player = event.getEntity();
        Entry e = ENTRIES.get(player.m_19879_());
        PhoenixRig rig = PhoenixRig.get();
        if (e == null || rig == null || !PhoenixRules.full(e.phase)) {
            return;
        }
        float partial = event.getPartialTick();
        double t = ticks(e, partial);
        if (!PhoenixRules.humanHidden(e.phase, t)) {
            return;
        }
        event.setCanceled(true);
        PoseStack pose = event.getPoseStack();
        boolean world = com.hexhaki.fx.client.FxDraw.world(pose, 0.0F, 0.0F, 0.0F).m_82554_(player.m_20318_(partial)
            .m_82546_(com.hexhaki.fx.client.FxDraw.camera().m_90583_())) < 8.0;
        try {
            e.body.pose = pose(e, rig, player, partial, false);
            e.body.overlay = com.hexhaki.piece.client.FormHurt.of(player);
            e.body.tick = player.f_19797_ + partial;
            double grow = PhoenixRules.fullGrow(e.phase, t);
            float scale = (float) (PhoenixRules.FULL_SCALE * (world ? grow : 0.3));
            float yaw = world ? facing(player, partial) : player.f_20883_;
            double air = e.airO + (e.air - e.airO) * partial;
            Vec3 motion = player.m_20318_(partial).m_82546_(player.m_20318_(partial - 1.0F));
            double flat = Math.sqrt(motion.f_82479_ * motion.f_82479_ + motion.f_82481_ * motion.f_82481_);
            double tilt = world ? Math.max(-40.0, Math.min(30.0, Math.toDegrees(Math.atan2(motion.f_82480_, Math.max(0.15, flat))))) * air
                * smooth((flat + Math.abs(motion.f_82480_)) / 0.3) * (1.0 - (e.levelO + (e.level - e.levelO) * partial)) : 0.0;
            Kick kick = world && !KICKS.isEmpty() ? KICKS.get(player.m_19879_()) : null;
            double sunk = 0.0;
            if (kick != null && kick.time(partial) < KickScene.OVER) {
                tilt += KickScene.tilt(kick.time(partial));
                sunk = KickScene.sunk(kick.time(partial), kick.tall, toe(true));
            }
            e.matrices = rig.matrices(e.body.pose);
            e.feet = player.m_20318_(partial).m_82520_(0.0, -sunk, 0.0);
            e.yaw = yaw;
            e.scale = scale;
            e.tilt = tilt;
            pose.m_85836_();
            pose.m_85837_(0.0, -sunk, 0.0);
            pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - yaw));
            if (Math.abs(tilt) > 0.01) {
                double pivot = PhoenixRig.CHEST[1] / 16.0 * scale - PhoenixRig.FLIGHT_LIFT / 16.0 * scale * air;
                pose.m_85837_(0.0, pivot, 0.0);
                pose.m_252781_(Axis.f_252529_.m_252977_((float) tilt));
                pose.m_85837_(0.0, -pivot, 0.0);
            }
            pose.m_85841_(scale, scale, scale);
            PhoenixRenderer.draw(pose, e.body, event.getMultiBufferSource(), event.getPackedLight());
            pose.m_85849_();
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "PhoenixFx.hideHuman");
        }
    }

    /** The bones the full phoenix's fire burns on as it takes the bird's shape: its body, neck, head and crest, wings, legs and tails. */
    static final String[] BIRD_SHAPE = {"torso", "neck_2", "neck_4", "head", "crest_wave", "crest_tip", "R_arm", "R_arm_fire", "R_forearm",
        "R_forearm_fire", "R_hand", "R_hand_fire", "L_arm", "L_arm_fire", "L_forearm", "L_forearm_fire", "L_hand", "L_hand_fire", "R_shin",
        "R_foot", "L_shin", "L_foot", "tail_middle_2", "tail_middle_4", "tail_middle_6", "tail_middle_7", "tail_right_3", "tail_right_5",
        "tail_right_6", "tail_left_3", "tail_left_5", "tail_left_6"};

    /**
     * A change's fire {@code now}: Diable Jambe's fire in the phoenix's blue and yellow, burning in the shape of the body it is on and of
     * the form to come (the human, the bird as it will stand, or the arms and the wings they become), strongest as the form is swapped in
     * it, dying away after.
     */
    static void change(Change c, Player p, float partial, double now, double cx, double cy, double cz) {
        double t = now - c.born();
        double power = PhoenixRules.firePower(c.phase(), t);
        if (power < 0.02) {
            return;
        }
        Vec3 feet = p.m_20318_(partial);
        float yaw = p.f_20884_ + (p.f_20883_ - p.f_20884_) * partial;
        double[] pts;
        double size;
        switch (PhoenixRules.fireShape(c.phase(), t)) {
            case PhoenixRules.FIRE_BIRD -> {
                pts = birdShape(p, partial);
                size = 0.55 * PhoenixRules.FULL_SCALE;
            }
            case PhoenixRules.FIRE_WINGS -> {
                pts = PhoenixArt.wingShape(feet.f_82479_, feet.f_82480_, feet.f_82481_, yaw);
                size = 0.2;
            }
            default -> {
                pts = PhoenixArt.humanShape(feet.f_82479_, feet.f_82480_, feet.f_82481_, yaw, p.m_20206_());
                size = 0.22;
            }
        }
        if (pts == null) {
            return;
        }
        int n = pts.length / 3;
        for (int i = 0; i < n; i++) {
            pts[i * 3] -= cx;
            pts[i * 3 + 1] -= cy;
            pts[i * 3 + 2] -= cz;
        }
        com.hexhaki.piece.blackleg.LegFire.flames(SINK, pts, n, size, power, now, PhoenixArt.BANDS, 0.8, PhoenixArt.GOLD, c.user() * 11);
    }

    /** The bird's shape where it will stand (world points): its bones posed as the full phoenix would be drawn now. */
    static double[] birdShape(Player p, float partial) {
        PhoenixRig rig = PhoenixRig.get();
        Entry e = ENTRIES.get(p.m_19879_());
        if (rig == null || e == null) {
            return null;
        }
        double[][] m = rig.matrices(pose(e, rig, p, partial, false));
        float yaw = facing(p, partial);
        Vec3 feet = p.m_20318_(partial);
        double[] out = new double[BIRD_SHAPE.length * 3];
        int n = 0;
        for (String bone : BIRD_SHAPE) {
            double[] pivot = rig.pivot(bone);
            if (pivot == null) {
                continue;
            }
            double[] at = rig.point(m, bone, pivot);
            double[] w = PhoenixRig.place(at, yaw, PhoenixRules.FULL_SCALE);
            out[n * 3] = feet.f_82479_ + w[0];
            out[n * 3 + 1] = feet.f_82480_ + w[1];
            out[n * 3 + 2] = feet.f_82481_ + w[2];
            n++;
        }
        return java.util.Arrays.copyOf(out, n * 3);
    }

    /** A point of the full phoenix's model where the last frame drew it (world), or null. */
    static Vec3 bird(Entry e, String bone, double[] px) {
        PhoenixRig rig = PhoenixRig.get();
        if (rig == null || e.matrices == null) {
            return null;
        }
        double[] p = rig.point(e.matrices, bone, px);
        double air = e.air;
        double pivot = PhoenixRig.CHEST[1] / 16.0 - PhoenixRig.FLIGHT_LIFT / 16.0 * air;
        // the lean, about the chest's height, as the renderer turns the model
        double a = Math.toRadians(e.tilt);
        double y = p[1] - pivot;
        double z = p[2];
        double ty = y * Math.cos(a) - z * Math.sin(a) + pivot;
        double tz = y * Math.sin(a) + z * Math.cos(a);
        double[] w = PhoenixRig.place(new double[] {p[0], ty, tz}, e.yaw, e.scale);
        return e.feet.m_82520_(w[0], w[1], w[2]);
    }

    /** In first person the full phoenix's own wings are not the player's hands: none drawn. */
    @SubscribeEvent
    public static void hideHands(RenderHandEvent event) {
        Player self = Minecraft.m_91087_().f_91074_;
        if (self != null && inForm(self.m_19879_())) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the half form drawn

    /**
     * The half form on {@code player} (PhoenixClient.renderBody: the player's own model frame, y down, the front at -z): its arms turned
     * into the model's own wings, each laid down its arm from the shoulder and moved by it (the half form's flight clips beat the arms),
     * and the tails on the lower back, swaying with the flight's loops; grown out as the form comes and folded away as it goes. Majestic
     * Kick's leg of flame is drawn here too, on the leg the game poses.
     */
    static void wings(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model,
                      float partial, double size) {
        if (ENTRIES.isEmpty()) {
            return;
        }
        Entry e = ENTRIES.get(player.m_19879_());
        PhoenixRig rig = PhoenixRig.get();
        if (e == null || rig == null || !PhoenixRules.semi(e.phase)) {
            return;
        }
        double grow = PhoenixRules.semiGrow(e.phase, ticks(e, partial));
        if (grow < 0.02) {
            return;
        }
        try {
            Map<String, double[]> p = pose(e, rig, player, partial, true);
            rig.still(p, PhoenixRig.RIGHT_WING); // the arms are the wings: the arm's own motion beats each one
            rig.still(p, PhoenixRig.LEFT_WING);
            e.wings.pose = p;
            e.wings.overlay = com.hexhaki.piece.client.FormHurt.of(player);
            e.wings.tick = player.f_19797_ + partial;
            float s = (float) (PhoenixRules.SEMI_SCALE * grow * size);
            // the tails rooted on the lower back and turned there, about their own root, back against the body's lean so they stream
            // behind the flight (the back faces the sky when the body lies flat: unturned, they would stand straight up)
            e.wings.part = PhoenixRenderer.TAILS;
            double[] root = PhoenixRules.semiTailRoot();
            pose.m_85836_();
            model.f_102810_.m_104299_(pose);
            pose.m_85837_(0.0, PhoenixRules.TAIL_DOWN / 16.0, PhoenixRules.TAIL_BACK / 16.0);
            pose.m_252781_(com.mojang.math.Axis.f_252529_.m_252977_((float) -PhoenixFlight.leanOf(player.m_19879_(), partial)));
            pose.m_85841_(-1.0F, -1.0F, 1.0F);
            pose.m_85841_(s, s, s);
            pose.m_85837_(-root[0] / 16.0, -root[1] / 16.0, -root[2] / 16.0);
            PhoenixRenderer.draw(pose, e.wings, buffers, light);
            pose.m_85849_();
            // each arm turned into its wing: the wing's root at the shoulder, its line laid down the arm, its feathers trailing behind
            float turn = (float) PhoenixRig.armWingTurn();
            for (int side = 0; side < 2; side++) {
                boolean right = side == 0;
                e.wings.part = right ? PhoenixRenderer.RIGHT : PhoenixRenderer.LEFT;
                pose.m_85836_();
                (right ? model.f_102811_ : model.f_102812_).m_104299_(pose);
                pose.m_85837_((right ? -PhoenixRules.ARM_WING_OUT : PhoenixRules.ARM_WING_OUT) / 16.0, PhoenixRules.ARM_WING_DOWN / 16.0, 0.0);
                pose.m_85841_(-1.0F, -1.0F, 1.0F);
                pose.m_252781_(com.mojang.math.Axis.f_252403_.m_252977_(right ? -turn : turn));
                pose.m_85841_(s, s, s);
                pose.m_85837_((right ? -PhoenixRig.ARM_WING_ROOT[0] : PhoenixRig.ARM_WING_ROOT[0]) / 16.0, -PhoenixRig.ARM_WING_ROOT[1] / 16.0,
                    -PhoenixRig.ARM_WING_ROOT[2] / 16.0);
                PhoenixRenderer.draw(pose, e.wings, buffers, light);
                pose.m_85849_();
            }
            Kick k = KICKS.get(player.m_19879_());
            if (k != null && !k.full && size >= 1.0) {
                talonLeg(pose, buffers, model, player, k, partial);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "PhoenixFx.wings");
        }
    }

    /** A sink that writes quads as they are given (view space, the identity matrix). */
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
    static final Writer LEG = new Writer();

    /**
     * Majestic Kick's leg turned into a talon of blue flame on the leg the game draws (the player's clip poses it): its knee, foot and
     * toes carried into the view by the leg's own transform, the fire drawn there (view space: FireMesh's eye is the view's origin).
     */
    static void talonLeg(PoseStack pose, MultiBufferSource buffers, PlayerModel<AbstractClientPlayer> model, AbstractClientPlayer player, Kick k, float partial) {
        double power = KickScene.fire(k.time(partial));
        if (power < 0.02) {
            return;
        }
        pose.m_85836_();
        model.f_102813_.m_104299_(pose);
        Matrix4f m = pose.m_85850_().m_252922_();
        Vector3f knee = m.transformPosition(new Vector3f(0.0F, 6.0F / 16.0F, 0.0F));
        // the shin where the clip's bent knee has it (bendy-lib bends the leg's box about its middle)
        float[] bend = com.hexhaki.piece.client.sword.SwordLayer.bend(player, "rightLeg");
        float[] sole = com.hexhaki.piece.haki.ArmBend.bent(bend[0], bend[1], -2.0F, 2.0F, 0.0F, 0.0F, 12.0F / 16.0F, -0.5F / 16.0F);
        float[] tip = com.hexhaki.piece.haki.ArmBend.bent(bend[0], bend[1], -2.0F, 2.0F, 0.0F, 0.0F, 12.0F / 16.0F, -6.0F / 16.0F);
        Vector3f foot = m.transformPosition(new Vector3f(sole[0], sole[1], sole[2]));
        Vector3f toe = m.transformPosition(new Vector3f(tip[0], tip[1], tip[2]));
        pose.m_85849_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        LEG.buffer = buffers.m_6299_(RenderType.m_269166_());
        LEG.matrix = new Matrix4f();
        PhoenixArt.talonLeg(LEG, knee.x, knee.y, knee.z, foot.x, foot.y, foot.z, toe.x - foot.x, toe.y - foot.y, toe.z - foot.z, 0.0, 0.0, 0.0,
            power, clock + partial, k.user * 31 + 7);
        LEG.buffer = null;
    }

    // ------------------------------------------------------------------------------------------------------ one's own camera

    /**
     * One's own third-person camera (client/dragon/DragonCamera.position asks): Majestic Kick's shot while it is filmed; in the half form
     * and as the full phoenix, over its right shoulder (DragonCamera.shoulder: {@link #SEMI_BACK} and {@link #BACK} blocks behind its
     * eyes, the bird's gliding out as it grows), stopping short of any block between; null otherwise.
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
        Vec3[] shot = shot(entity, partial);
        if (shot != null) {
            return com.hexhaki.piece.client.dragon.DragonCamera.shot(entity, shot[1], shot[0]);
        }
        boolean front = type == CameraType.THIRD_PERSON_FRONT;
        Vec3 eye = entity.m_20299_(partial);
        Vec3 look = entity.m_20252_(partial);
        if (front) {
            look = look.m_82490_(-1.0);
        }
        if (PhoenixRules.semi(e.phase)) {
            // the half form: a player's size, over its right shoulder
            return com.hexhaki.piece.client.dragon.DragonCamera.shoulder(entity, eye, look, SEMI_BACK, front);
        }
        if (!PhoenixRules.full(e.phase)) {
            return null;
        }
        double grown = PhoenixRules.fullCamera(e.phase, ticks(e, partial));
        double back = 4.0 + (BACK - 4.0) * Math.max(0.0, Math.min(1.0, grown));
        Vec3 from = eye.m_82520_(0.0, 0.6 * grown, 0.0);
        return com.hexhaki.piece.client.dragon.DragonCamera.shoulder(entity, from, look, back, front);
    }

    /** The half form's camera, behind its eyes (blocks). */
    static final double SEMI_BACK = 4.5;

    /** Whether Majestic Kick is filming one's own body now (its cutscene frames its own shot). */
    public static boolean filming(Entity self, float partial) {
        return !ENTRIES.isEmpty() && shot(self, partial) != null;
    }

    static Vec3 lerp(Vec3 a, Vec3 b, double t) {
        return a.m_82549_(b.m_82546_(a).m_82490_(t));
    }

    private static CameraType saved;

    /** Filmed from outside from its first tick to its last; the camera chosen before comes back with its end. */
    static void cinema(Minecraft minecraft) {
        if (!holds()) {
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

    /**
     * Majestic Kick filmed for its own kicker (KickScene.camera): {camera, what it looks at}, or null when it is not filmed; eased home to
     * the player's own camera at its end.
     */
    static Vec3[] shot(Entity self, float partial) {
        Kick k = KICKS.isEmpty() || self == null ? null : KICKS.get(self.m_19879_());
        double t = k == null ? -1.0 : k.time(partial);
        if (t < 0.0 || t >= KickScene.OVER) {
            return null;
        }
        Vec3 foe = k.aim(partial);
        Vec3 off = self.m_20318_(partial).m_82546_(foe);
        double[] at = {off.f_82479_ * k.way.f_82479_ + off.f_82481_ * k.way.f_82481_,
            off.f_82480_ - (k.full ? KickScene.sunk(t, k.tall, toe(true)) : 0.0)};
        KickScene.camera(k.full, t, k.half, k.tall, at, CAM, AIM);
        Vec3[] scene = {k.world(foe, CAM[0], CAM[1], CAM[2]), k.world(foe, AIM[0], AIM[1], AIM[2])};
        double home = KickScene.home(t);
        if (home <= 0.0) {
            return scene;
        }
        Vec3[] plain = plain(self, partial);
        return new Vec3[] {lerp(scene[0], plain[0], home), lerp(scene[1], plain[1], home)};
    }

    /** The player's own camera as it would be (its own third-person place, the point it looks at). */
    static Vec3[] plain(Entity self, float partial) {
        Vec3 eye = self.m_20299_(partial);
        Vec3 look = self.m_20252_(partial);
        Entry e = ENTRIES.get(self.m_19879_());
        double back = e != null && PhoenixRules.full(e.phase) ? BACK : 4.0;
        return new Vec3[] {eye.m_82520_(-look.f_82479_ * back, -look.f_82480_ * back, -look.f_82481_ * back), eye.m_82549_(look.m_82490_(8.0))};
    }

    /** The kick's shot looks where it is aimed. */
    @SubscribeEvent
    public static void angles(ViewportEvent.ComputeCameraAngles event) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (KICKS.isEmpty() || minecraft.f_91074_ == null || minecraft.f_91066_.m_92176_() == CameraType.FIRST_PERSON) {
            return;
        }
        float partial = (float) event.getPartialTick();
        Vec3[] s = shot(minecraft.f_91074_, partial);
        if (s == null) {
            return;
        }
        Vec3 cam = com.hexhaki.piece.client.dragon.DragonCamera.shot(minecraft.f_91074_, s[1], s[0]);
        Vec3 to = s[1].m_82546_(cam);
        double flat = Math.sqrt(to.f_82479_ * to.f_82479_ + to.f_82481_ * to.f_82481_);
        if (flat < 1.0E-4 && Math.abs(to.f_82480_) < 1.0E-4) {
            return;
        }
        double t = KICKS.get(minecraft.f_91074_.m_19879_()).time(partial);
        double shaken = KickScene.shaken(t) * 2.2;
        event.setYaw((float) (Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_)) + shaken * Math.sin(t * 2.7)));
        event.setPitch((float) Math.max(-89.0, Math.min(89.0, -Math.toDegrees(Math.atan2(to.f_82480_, flat)) + shaken * Math.sin(t * 3.4 + 1.0))));
        event.setRoll((float) (shaken * 0.7 * Math.sin(t * 2.2 + 2.0)));
    }

    /** The bars, the hotbar and the panels are out of the way; the picture's own frame and the chat stay. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void bars(RenderGuiOverlayEvent.Pre event) {
        if (holds() && event.getOverlay() != VanillaGuiOverlay.CHAT_PANEL.type() && !event.getOverlay().id().m_135815_().equals("hexpiece_kick")) {
            event.setCanceled(true);
        }
    }

    /** The scene's frame: its black bars, and the white of the blow. */
    static void frame(net.minecraft.client.gui.GuiGraphics graphics, int width, int height, float partial) {
        Player self = KICKS.isEmpty() ? null : Minecraft.m_91087_().f_91074_;
        Kick k = self == null ? null : KICKS.get(self.m_19879_());
        double t = k == null ? -1.0 : k.time(partial);
        if (t < 0.0 || t >= KickScene.OVER) {
            return;
        }
        int bar = (int) Math.round(height * 0.11 * KickScene.bars(t));
        if (bar > 0) {
            graphics.m_280509_(0, 0, width, bar, 0xFF000000);
            graphics.m_280509_(0, height - bar, width, height, 0xFF000000);
        }
        int white = (int) (255 * KickScene.white(t));
        if (white > 3) {
            graphics.m_280509_(0, 0, width, height, white << 24 | 0xFFFFFF);
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerKickOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_kick", (gui, graphics, partialTick, width, height) -> frame(graphics, width, height, partialTick));
        }
    }

    /** The view drawn in on the leg as it burns, wide through the fall and at the blow. */
    @SubscribeEvent
    public static void fov(ViewportEvent.ComputeFov event) {
        Minecraft minecraft = Minecraft.m_91087_();
        Kick k = minecraft.f_91074_ == null || KICKS.isEmpty() ? null : KICKS.get(minecraft.f_91074_.m_19879_());
        if (k == null || !event.usedConfiguredFov()) {
            return;
        }
        double kick = KickScene.fov(k.time((float) event.getPartialTick()));
        if (Math.abs(kick) > 0.01) {
            event.setFOV(event.getFOV() + kick);
        }
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ENTRIES.clear();
        KICKS.clear();
        restore();
        BULLETS.clear();
        SUNS.clear();
        BURSTS.clear();
        KICK_HITS.clear();
        VORTICES.clear();
        BOOMS.clear();
        POOLS.clear();
        CHAINS.clear();
        SCATTERS.clear();
        MENDS.clear();
        REGENS.clear();
        CHANGES.clear();
    }

    // ------------------------------------------------------------------------------------------------------ the effects drawn

    static boolean empty() {
        if (!(KICKS.isEmpty() && BULLETS.isEmpty() && SUNS.isEmpty() && BURSTS.isEmpty() && KICK_HITS.isEmpty() && VORTICES.isEmpty()
            && BOOMS.isEmpty() && POOLS.isEmpty() && CHAINS.isEmpty() && SCATTERS.isEmpty() && MENDS.isEmpty() && REGENS.isEmpty() && CHANGES.isEmpty())) {
            return false;
        }
        for (Entry e : ENTRIES.values()) {
            if (e.rushStart >= 0 || e.gatherStart >= 0 || e.twisterUp >= 0 || e.sunStart >= 0) {
                return false;
            }
        }
        return true;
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
            com.hexhaki.piece.Guard.failed(failure, "PhoenixFx.stage");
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
        double now = clock + partial;
        for (Bullet b : BULLETS.values()) {
            Vec3 at = lerp(b.atO, b.at, partial);
            if (!far(at, cam)) {
                PhoenixArt.bullet(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, b.v.f_82479_, b.v.f_82480_, b.v.f_82481_, now - b.born, b.seed);
            }
        }
        for (Burst b : BURSTS) {
            if (!far(b.at(), cam)) {
                PhoenixArt.burst(SINK, b.at().f_82479_ - cx, b.at().f_82480_ - cy, b.at().f_82481_ - cz, b.way().f_82479_, b.way().f_82480_,
                    b.way().f_82481_, b.size(), now - b.born(), b.seed());
            }
        }
        for (Vortex v : VORTICES) {
            if (!far(v.at(), cam)) {
                PhoenixArt.vortex(SINK, v.at().f_82479_ - cx, v.at().f_82480_ - cy, v.at().f_82481_ - cz, v.way().f_82479_, v.way().f_82480_,
                    v.way().f_82481_, v.u().f_82479_, v.u().f_82480_, v.u().f_82481_, v.v().f_82479_, v.v().f_82480_, v.v().f_82481_,
                    PhoenixRules.flamesLength(now - v.born(), v.room()), now - v.born(), v.seed());
            }
        }
        for (Chain c : CHAINS) {
            if (!far(c.at(), cam)) {
                PhoenixArt.chain(SINK, c.at().f_82479_ - cx, c.at().f_82480_ - cy, c.at().f_82481_ - cz, c.way().f_82479_, c.way().f_82480_, c.way().f_82481_,
                    c.length(), now - c.born(), c.seed());
            }
        }
        for (Boom b : SCATTERS) {
            if (!far(b.at(), cam)) {
                PhoenixArt.scatter(SINK, b.at().f_82479_ - cx, b.at().f_82480_ - cy, b.at().f_82481_ - cz, b.radius(), now - b.born(), b.seed());
            }
        }
        for (Kick k : KICKS.values()) {
            dive(k, cam, cx, cy, cz, partial);
        }
        for (Burst b : KICK_HITS) {
            if (!far(b.at(), cam)) {
                PhoenixArt.kickBurst(SINK, b.at().f_82479_ - cx, b.at().f_82480_ - cy, b.at().f_82481_ - cz, b.way().f_82479_, b.way().f_82480_,
                    b.way().f_82481_, b.size() > 0.5, now - b.born(), b.seed());
            }
        }
        for (Shot s : SUNS.values()) {
            double age = now - s.born();
            Vec3 at = s.from().m_82549_(s.v().m_82490_(age));
            if (!far(at, cam)) {
                PhoenixArt.sunFlight(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, s.v().f_82479_, s.v().f_82480_, s.v().f_82481_,
                    PhoenixRules.sunBall(s.charge()), age, s.seed());
            }
        }
        for (Boom b : BOOMS) {
            if (!far(b.at(), cam)) {
                PhoenixArt.boom(SINK, b.at().f_82479_ - cx, b.at().f_82480_ - cy, b.at().f_82481_ - cz, b.radius(), now - b.born(), b.seed());
            }
        }
        for (Pool p : POOLS) {
            if (!far(p.at(), cam)) {
                PhoenixArt.pool(SINK, p.at().f_82479_ - cx, p.at().f_82480_ - cy, p.at().f_82481_ - cz, p.radius(), now - p.born(), p.seed(), p.heights());
            }
        }
        for (Mend m : MENDS) {
            if (!far(m.at(), cam)) {
                PhoenixArt.mend(SINK, m.at().f_82479_ - cx, m.at().f_82480_ - cy, m.at().f_82481_ - cz, m.height(), now - m.born(), m.seed());
            }
        }
        for (Regen r : REGENS) {
            if (level.m_6815_(r.user()) instanceof Player p && !far(p.m_20318_(partial), cam)) {
                Vec3 feet = p.m_20318_(partial);
                Entry e = ENTRIES.get(r.user());
                double height = e != null && PhoenixRules.full(e.phase) ? 2.9 * PhoenixRules.FULL_SCALE : p.m_20206_();
                PhoenixArt.regen(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, height, now - r.born(), r.life(), r.user() * 7);
            }
        }
        for (Change c : CHANGES) {
            if (level.m_6815_(c.user()) instanceof Player p && !far(p.m_20318_(partial), cam)) {
                change(c, p, partial, now, cx, cy, cz);
            }
        }
        for (Map.Entry<Integer, Entry> en : ENTRIES.entrySet()) {
            if (level.m_6815_(en.getKey()) instanceof Player p && !far(p.m_20318_(partial), cam)) {
                moves(en.getKey(), en.getValue(), p, cx, cy, cz, now, partial);
            }
        }
    }

    /** What one player's own moves put round its body: the rush's blaze, the tornado, Morning Sun in the beak, the full form's lit talon. */
    /** The fall's fire round the kicker, from the kick-off in the air until the blow. */
    static void dive(Kick k, Vec3 cam, double cx, double cy, double cz, float partial) {
        double age = k.time(partial) - KickScene.DIVE;
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (age < 0.0 || age > KickScene.HIT - KickScene.DIVE || level == null || !(level.m_6815_(k.user) instanceof Player p)) {
            return;
        }
        Vec3 feet = p.m_20318_(partial);
        double ahead = k.full ? 0.4 : KickScene.FOOT[0];
        double up = k.full ? 1.4 - KickScene.sunk(k.time(partial), k.tall, toe(true)) : KickScene.FOOT[1];
        Vec3 at = feet.m_82520_(k.way.f_82479_ * ahead, up, k.way.f_82481_ * ahead);
        if (!far(at, cam)) {
            double a = Math.toRadians(KickScene.FALL);
            PhoenixArt.rush(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, k.way.f_82479_ * Math.cos(a), -Math.sin(a), k.way.f_82481_ * Math.cos(a),
                k.full ? PhoenixRules.FULL_SCALE * 1.6 : 0.42, age, k.user * 13 + 5);
        }
    }

    static void moves(int id, Entry e, Player p, double cx, double cy, double cz, double now, float partial) {
        Vec3 feet = p.m_20318_(partial);
        if (e.rushStart >= 0) {
            double age = now - e.rushStart;
            if (age > PhoenixArt.RUSH_LIFE) {
                e.rushStart = -1;
            } else {
                Vec3 chest = bird(e, "torso", PhoenixRig.CHEST);
                Vec3 at = chest != null ? chest : feet.m_82520_(0.0, PhoenixRig.CHEST[1] / 16.0 * PhoenixRules.FULL_SCALE, 0.0);
                PhoenixArt.rush(SINK, at.f_82479_ - cx, at.f_82480_ - cy, at.f_82481_ - cz, e.rushWay.f_82479_, e.rushWay.f_82480_, e.rushWay.f_82481_,
                    PhoenixRules.FULL_SCALE * 1.8, age, id * 3);
            }
        }
        if (e.gatherStart >= 0) {
            PhoenixArt.gathering(SINK, feet.f_82479_ - cx, feet.f_82480_ - cy, feet.f_82481_ - cz, now - e.gatherStart, id * 5);
        }
        if (e.twisterUp >= 0) {
            double up = now - e.twisterUp;
            double over = e.twisterOver >= 0 ? now - e.twisterOver : -1.0;
            if (over > PhoenixRules.TWISTER_FALL_TICKS || up > PhoenixRules.TWISTER_MOST + PhoenixRules.TWISTER_FALL_TICKS + 20) {
                e.twisterUp = -1;
            } else {
                Vec3 foot = lerp(e.twisterFootO, e.twisterFoot, partial).m_82520_(0.0, -0.4, 0.0);
                PhoenixArt.twister(SINK, foot.f_82479_ - cx, foot.f_82480_ - cy, foot.f_82481_ - cz, up, over, id * 7);
            }
        }
        if (e.sunStart >= 0 && PhoenixRules.full(e.phase)) {
            double held = now - e.sunStart;
            Vec3 beak = bird(e, "head", PhoenixRig.BEAK_TIP);
            if (beak != null) {
                // out before the open beak along the look, farther as it grows: the whole ball ahead of the head
                double ball = PhoenixRules.sunBall(PhoenixRules.sunCharge(held)) * smooth(held / 4.0);
                Vec3 mouth = beak.m_82549_(p.m_20252_(partial).m_82490_(PhoenixRules.sunAhead(ball)));
                PhoenixArt.sunBall(SINK, mouth.f_82479_ - cx, mouth.f_82480_ - cy, mouth.f_82481_ - cz, ball, held, id * 9);
            }
        }
        Kick k = KICKS.get(id);
        if (k != null && k.full && PhoenixRules.full(e.phase)) {
            double power = KickScene.fire(k.time(partial));
            Vec3 shin = bird(e, "R_shank", PhoenixRig.SHIN_R);
            Vec3 foot = bird(e, "R_foot", PhoenixRig.FOOT_R);
            Vec3 toe = bird(e, "R_toe_1", PhoenixRig.TALON_R);
            if (power > 0.02 && shin != null && foot != null && toe != null) {
                // the full phoenix's talon simply lit: Diable Jambe's fire up its shank, its claws ablaze
                PhoenixArt.leg(SINK, shin.f_82479_ - cx, shin.f_82480_ - cy, shin.f_82481_ - cz, foot.f_82479_ - cx, foot.f_82480_ - cy,
                    foot.f_82481_ - cz, 0.0, 0.0, 0.0, power, now, id * 13);
                Vec3 up = shin.m_82546_(foot);
                PhoenixArt.claws(SINK, foot.f_82479_ - cx, foot.f_82480_ - cy, foot.f_82481_ - cz, toe.f_82479_ - foot.f_82479_,
                    toe.f_82480_ - foot.f_82480_, toe.f_82481_ - foot.f_82481_, up.f_82479_, up.f_82480_, up.f_82481_, 1.3, power, now, id * 17);
            }
        }
    }
}
