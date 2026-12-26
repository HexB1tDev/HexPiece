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
package com.hexhaki.piece.server;

import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.horo.HoroSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Horo Horo no Mi's moves (server/HoroKit). What everyone sees is one small {@link S2CUoFx} (kinds {@link #GHOST} to {@link #NETWORK},
 * 220 to 239) and every client draws the ghosts from it (client/horo/HoroFx, horo/HoroArt): a Negative Hollow's flight and whom it is after
 * (it bends its way toward them, on the server and on every client by the same rule: HoroArt.turn), a Mini Hollow's target (each client
 * flies it there and keeps it on), the Toku Hollow's drift, the astral spirit's body, the network. The animations are its own
 * (tools/horo_anims.py), each beat on the tick it lands here.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HoroMoves {
    // ---- what the clients draw (S2CUoFx kinds 220 to 239 are the Horo fruit's)
    /** A Negative Hollow flying: id its seed, x, y, z from, a its step a tick, bx whom it is after (-1 no one), size its head, ticks its flight. */
    public static final int GHOST = 220;
    /** Despair: id the body, x, y, z the top of its head, a the way the ghost went through, bx its height, size its width, ticks how long. */
    public static final int DESPAIR = 222;
    /** A Mini Hollow: id its seed, user, x, y, z from, a where it waits with no one to cling to, bx the body it clings to (-1 none),
     *  ticks its life. Sent again when it goes on to somebody else. */
    public static final int MINI = 223;
    /** A Mini Hollow bursting: id its seed, x, y, z where, bx 1: it only goes away. */
    public static final int MINI_POP = 224;
    /** The Toku Hollow: id its seed, x, y, z from, a its drift a tick, bx whom it is after (-1 no one, -2 it is only being blown up between its
     *  user's hands), size its head, ticks its longest life. */
    public static final int TOKU = 225;
    /** The Toku Hollow exploding: id its seed, x, y, z where, size how big; bx 1: it only goes away, 2: it stops there and swells for ticks. */
    public static final int TOKU_BOOM = 226;
    /** Astral Projection: user, x, y, z the body's feet, a.x its facing (degrees), ticks how long (0: back in the body). */
    public static final int ASTRAL = 227;
    /** Ghost Network: user, ticks how long. */
    public static final int NETWORK = 228;

    // ---- numbers
    static final int TAP = 5;
    /** Negative Hollows: at most this many in a stream, one every so many ticks, how fast, how long they fly, how close they pass. */
    public static final int STREAM_MOST = 5;
    static final int STREAM_EVERY = 6;
    public static final double GHOST_SPEED = 0.6;
    public static final int GHOST_FLIGHT = 45;
    public static final double GHOST_SIZE = 0.75;
    static final double GHOST_REACH = 1.1;
    /** How far ahead a Negative Hollow looks for whom to go after, how far off its way (cosine), how sharply it turns to them (radians a tick). */
    static final double GHOST_SEEK = 18.0;
    static final double GHOST_CONE = 0.9;
    public static final double GHOST_TURN = 0.055;
    /** When a Negative Hollow leaves the palm, when the Mini Hollows leave the arms, when the fingers snap (ticks into their clips). */
    static final int GHOST_AT = 2;
    static final int MINI_AT = 3;
    static final int SNAP_AT = 2;
    /** Despair: how long the body is down (a short fall, then Gloom: server/Gloom), and the Gloom's length. */
    public static final int DOWN_TICKS = 40;
    public static final int DESPAIR_TICKS = Gloom.TICKS;
    /** Mini Hollows: how many, how far they look for foes, their life, their burst. */
    static final int MINIS = 4;
    static final double MINI_RANGE = 16.0;
    public static final int MINI_LIFE = 120;
    static final double MINI_RADIUS = 2.5;
    public static final double MINI_SIZE = 0.36;
    /** How far a Mini Hollow left with no one goes on to somebody else, and how long after one the next one bursts. */
    static final double MINI_ON = 12.0;
    static final int MINI_EVERY = 2;
    /** The Toku Hollow: its size, drift, life, how close it must come, its blast. */
    public static final double TOKU_SIZE = 2.6;
    static final double TOKU_SPEED = 0.3;
    static final double TOKU_SEEK = 24.0;
    static final double TOKU_CONE = 0.76;
    public static final double TOKU_TURN = 0.03;
    /** How long it is blown up between the hands before they nudge it off, how long it swells before it goes off (touched; told to). */
    public static final int TOKU_BLOWN = 11;
    static final int TOKU_FUSE = 6;
    static final int TOKU_TOLD = 3;
    public static final int TOKU_LIFE = 200;
    static final double TOKU_TOUCH = 2.0;
    public static final double TOKU_RADIUS = 6.0;
    /** Astral Projection: how long, and its rest once the spirit is back. */
    public static final int ASTRAL_TICKS = 400;
    static final int ASTRAL_REST = 200;
    /** Ghost Network: how long, how far it sees. */
    public static final int NETWORK_TICKS = 600;
    static final double NETWORK_RANGE = 48.0;

    static final class Mini {
        final int seed;
        LivingEntity target;
        Vec3 point;

        Mini(int seed, LivingEntity target, Vec3 point) {
            this.seed = seed;
            this.target = target;
            this.point = point;
        }
    }

    static final class Toku {
        final int seed;
        final ServerLevel level;
        final LivingEntity after;
        final long until;
        Vec3 at;
        Vec3 step;
        /** When it goes off, once it swells (-1 before). */
        long off = -1;

        Toku(int seed, ServerLevel level, Vec3 at, Vec3 step, LivingEntity after, long until) {
            this.seed = seed;
            this.level = level;
            this.at = at;
            this.step = step;
            this.after = after;
            this.until = until;
        }
    }

    static final class State {
        long busyUntil;
        long useSince = -1;
        int sent;
        long nextGhost;
        final List<Mini> minis = new ArrayList<>();
        long minisUntil;
        ServerLevel minisIn;
        Toku toku;
        /** The Toku Hollow being blown up between the hands (its seed; -1 none). */
        int blown = -1;
        long astralUntil = -1;
        ServerPlayer spirit;
        Vec3 astralFrom;
        /** The body left behind, a real body (horo/AstralBody): struck, its owner is. */
        com.hexhaki.piece.horo.AstralBody body;
        float astralYaw;
        float astralPitch;
        boolean hadMayfly;
        boolean hadFlying;
        long networkUntil = -1;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static final Map<String, long[]> HEARD = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> BOLTS = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private HoroMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, (float) bx, 0, 0, (float) size, ticks));
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        SoundEvent event = com.hexhaki.piece.PieceSounds.event(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    /** At most {@code most} of one event of one user's in any {@code gap} ticks (a crowd in despair at once is one or two sounds). */
    static void sounds(ServerPlayer player, Vec3 at, String name, float volume, float pitch, int most, int gap) {
        long now = now(player);
        long[] heard = HEARD.computeIfAbsent(player.m_20148_() + name, k -> new long[] {Long.MIN_VALUE / 2, 0});
        if (now - heard[0] >= gap || now < heard[0]) {
            heard[0] = now;
            heard[1] = 0;
        }
        if (heard[1]++ < most) {
            sound(player, at, name, volume, pitch);
        }
    }

    /** The Conqueror's lightning where a ghost strikes (POINT ONE; visual only), at most once every 4 ticks a user. */
    static void lightning(ServerPlayer player, Vec3 at) {
        long now = now(player);
        Long next = BOLTS.get(player.m_20148_());
        if (next != null && now < next && now >= next - 4) {
            return;
        }
        if (ConquerorAura.mixed(player, at, 2.0, 5, -1.0)) {
            BOLTS.put(player.m_20148_(), now + 4);
        }
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return MoveRests.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        MoveRests.start(player, move, ticks);
        FruitServer.sync(player);
    }

    static void animate(ServerPlayer player, String name) {
        HakiServerController.animate(player, name, 1);
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        LIVE.add(new UoMoves.Later(level, now(player) + Math.max(0, ticks), () -> {
            if (player.m_6084_()) {
                action.run();
            }
        }));
    }

    static boolean busy(State s, long now) {
        return s.useSince >= 0 || now < s.busyUntil;
    }

    static Vec3 chest(Entity player) {
        return player.m_146892_().m_82520_(0.0, -0.35, 0.0);
    }

    public static boolean astral(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && s.astralUntil >= 0;
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (slot == HoroKit.ASTRAL.slot() && s.astralUntil >= 0) {
            astralEnd(player, s); // back in the body, whatever else is going on
            return;
        }
        if (slot == HoroKit.MINI.slot() && !s.minis.isEmpty()) {
            animate(player, "horo_snap");
            burstMinis(player, s); // the second press: they burst
            return;
        }
        if (slot == HoroKit.TOKU.slot() && s.toku != null) {
            animate(player, "horo_snap");
            swell(player, s.toku, now, TOKU_TOLD); // the second press: it goes off
            return;
        }
        // the spirit uses the fruit as the body does
        if (busy(s, now) || player.m_20159_()) {
            return;
        }
        if (slot == HoroKit.MINI.slot()) {
            minis(player, s);
        } else if (slot == HoroKit.TOKU.slot()) {
            toku(player, s);
        } else if (slot == HoroKit.ASTRAL.slot()) {
            astral(player, s);
        } else if (slot == HoroKit.NETWORK.slot()) {
            network(player, s);
        }
    }

    // ------------------------------------------------------------------------------------------------------ RMB: Negative Hollow

    static void use(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (busy(s, now) || player.m_20159_() || !ready(player, HoroKit.NEGATIVE)) {
            return;
        }
        s.useSince = now;
        s.sent = 0;
        s.nextGhost = now + STREAM_EVERY;
        s.sent = 1;
        animate(player, "horo_negative");
        later(player, GHOST_AT, () -> send(player));
    }

    static void useUp(ServerPlayer player) {
        State s = state(player);
        if (s.useSince < 0) {
            return;
        }
        boolean stream = s.sent > 1;
        cool(player, HoroKit.NEGATIVE, stream ? 40 + 10 * s.sent : 24);
        s.useSince = -1;
        s.busyUntil = now(player) + 6;
        if (stream) {
            animate(player, "horo_lower");
        }
    }

    /** Whom something sent from {@code from} along {@code way} goes after: the foe nearest its line ahead, no further off it than {@code cone}. */
    static LivingEntity after(ServerPlayer player, Vec3 from, Vec3 way, double range, double cone) {
        LivingEntity best = null;
        double least = cone;
        for (LivingEntity body : PikaMoves.foes(player, from, range)) {
            Vec3 to = StyleCombat.middle(body).m_82546_(from);
            double far = to.m_82553_();
            double on = far < 1.0E-6 ? 1.0 : to.m_82526_(way) / far;
            if (on > least) {
                least = on;
                best = body;
            }
        }
        return best;
    }

    /** {@code step} bent toward the middle of {@code after} from {@code at} (HoroArt.turn: the clients bend theirs by the same rule). */
    static Vec3 bent(Vec3 at, Vec3 step, LivingEntity after, double most) {
        if (after == null || !after.m_6084_()) {
            return step;
        }
        Vec3 to = StyleCombat.middle(after).m_82546_(at);
        double[] way = {step.f_82479_, step.f_82480_, step.f_82481_};
        com.hexhaki.piece.horo.HoroArt.turn(way, to.f_82479_, to.f_82480_, to.f_82481_, most);
        return new Vec3(way[0], way[1], way[2]);
    }

    /** One Negative Hollow off the palm, along the look. */
    static void send(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        Vec3 from = chest(player).m_82549_(look.m_82490_(0.8));
        Vec3 step = look.m_82490_(GHOST_SPEED);
        int seed = ++seeds;
        LivingEntity after = after(player, from, look, GHOST_SEEK, GHOST_CONE);
        fx(player, GHOST, seed, from, step, after != null ? after.m_19879_() : -1, GHOST_SIZE, GHOST_FLIGHT);
        sounds(player, from, HoroSounds.GHOST, 0.8F, 0.94F + (seed % 4) * 0.04F, 1, 5);
        LIVE.add(new Ghost(player, (ServerLevel) player.m_9236_(), from, step, after, GHOST_FLIGHT));
    }

    /** A Negative Hollow flying: through walls and bodies, everyone it passes sinking into despair. */
    static final class Ghost implements UoMoves.Live {
        final ServerPlayer user;
        final ServerLevel level;
        final LivingEntity after;
        Vec3 at;
        Vec3 step;
        int left;
        final Set<Integer> passed = new HashSet<>();

        Ghost(ServerPlayer user, ServerLevel level, Vec3 at, Vec3 step, LivingEntity after, int left) {
            this.user = user;
            this.level = level;
            this.at = at;
            this.step = step;
            this.after = after;
            this.left = left;
        }

        @Override
        public ServerLevel level() {
            return level;
        }

        @Override
        public boolean tick(long now) {
            if (left-- <= 0 || !user.m_6084_()) {
                return true;
            }
            step = bent(at, step, after, GHOST_TURN);
            Vec3 to = at.m_82549_(step);
            for (LivingEntity body : PikaMoves.crossed(user, at, to, GHOST_REACH)) {
                if (passed.add(body.m_19879_())) {
                    despair(user, body, step);
                }
            }
            at = to;
            return false;
        }
    }

    /**
     * {@code body} passed through by a Negative Hollow: down in despair for a moment ({@link #DOWN_TICKS}), then in Gloom (server/Gloom:
     * blind, slow, its attacks missing 8 times in 10) for {@link #DESPAIR_TICKS}.
     */
    static void despair(ServerPlayer user, LivingEntity body, Vec3 way) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // a boss never falls into despair (boss/BossGuard)
        }
        ServerLevel level = (ServerLevel) user.m_9236_();
        HakiFalls.knockDown(level, body, DOWN_TICKS, false);
        Gloom.put(body, DESPAIR_TICKS);
        if (body instanceof Mob mob) {
            mob.m_6710_(null);
        }
        Vec3 top = body.m_20182_().m_82520_(0.0, body.m_20206_(), 0.0);
        PieceNetwork.around(body, new S2CUoFx(DESPAIR, body.m_19879_(), user.m_19879_(), top.f_82479_, top.f_82480_, top.f_82481_, (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_,
            body.m_20206_(), 0, 0, body.m_20205_(), DESPAIR_TICKS));
        sounds(user, top, HoroSounds.DESPAIR, 0.9F, 1.0F, 1, 6);
        lightning(user, StyleCombat.middle(body));
    }

    // ------------------------------------------------------------------------------------------------------ Z: Mini Hollow

    /** Four little ghosts off to the nearest foes (or out ahead, with no one near), clinging to them until they burst. */
    static void minis(ServerPlayer player, State s) {
        if (!ready(player, HoroKit.MINI)) {
            return;
        }
        cool(player, HoroKit.MINI, 200);
        s.busyUntil = now(player) + 8;
        animate(player, "horo_mini");
        later(player, MINI_AT, () -> {
            s.minisUntil = now(player) + MINI_LIFE;
            s.minisIn = (ServerLevel) player.m_9236_();
            Vec3 eye = player.m_146892_();
            List<LivingEntity> near = PikaMoves.foes(player, eye, MINI_RANGE);
            near.sort((a, b) -> Double.compare(a.m_20280_(player), b.m_20280_(player)));
            Vec3 look = player.m_20154_();
            Vec3 right = new Vec3(-look.f_82481_, 0, look.f_82479_);
            right = right.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : right.m_82541_();
            for (int k = 0; k < MINIS; k++) {
                LivingEntity target = near.isEmpty() ? null : near.get(k % near.size());
                Vec3 point = eye.m_82549_(look.m_82490_(3.5)).m_82549_(right.m_82490_((k - 1.5) * 1.1)).m_82520_(0, 0.4 * (k % 2), 0);
                Mini mini = new Mini(++seeds, target, point);
                s.minis.add(mini);
                clings(player, mini, chest(player).m_82549_(right.m_82490_(k % 2 == 0 ? -0.4 : 0.4)), MINI_LIFE);
            }
            sound(player, chest(player), HoroSounds.MINI, 1.0F, 1.0F);
        });
    }

    /** The clients told whom {@code mini} flies to from {@code from}, for {@code ticks} at the most. */
    static void clings(ServerPlayer player, Mini mini, Vec3 from, int ticks) {
        fx(player, MINI, mini.seed, from, mini.point, mini.target != null ? mini.target.m_19879_() : -1, MINI_SIZE, ticks);
    }

    /** Whether {@code mini} still has somebody to cling to in {@code level}. */
    static boolean holds(Mini mini, ServerLevel level) {
        return mini.target != null && mini.target.m_6084_() && !mini.target.m_213877_() && mini.target.m_9236_() == level;
    }

    /** The Mini Hollows' time: whoever they held gone, they go on to the next one near, or wait where they were left. */
    static void minisTick(ServerPlayer player, State s, long now) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        if (level != s.minisIn) {
            s.minis.clear(); // (left behind in another world)
            return;
        }
        if (now >= s.minisUntil) {
            burstMinis(player, s);
            return;
        }
        for (Mini m : s.minis) {
            if (holds(m, level)) {
                m.point = StyleCombat.middle(m.target);
            } else if (m.target != null) {
                Vec3 left = m.point;
                m.target = null;
                double least = Double.MAX_VALUE;
                for (LivingEntity body : PikaMoves.foes(player, left, MINI_ON)) {
                    double far = StyleCombat.middle(body).m_82557_(left);
                    if (far < least) {
                        least = far;
                        m.target = body;
                    }
                }
                clings(player, m, left, (int) Math.max(1, s.minisUntil - now));
            }
        }
    }

    /**
     * Every Mini Hollow bursts, the nearest first and the others right after it: a small blast each where it clings (or waits), the
     * Conqueror's lightning out of each (POINT ONE).
     */
    static void burstMinis(ServerPlayer player, State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 me = player.m_20182_();
        List<Mini> all = new ArrayList<>(s.minis);
        s.minis.clear();
        all.sort((a, b) -> Double.compare(a.point.m_82557_(me), b.point.m_82557_(me)));
        long now = now(player);
        for (int k = 0; k < all.size(); k++) {
            Mini m = all.get(k);
            LIVE.add(new UoMoves.Later(level, now + SNAP_AT + (long) MINI_EVERY * k, () -> {
                Vec3 at = holds(m, level) ? StyleCombat.middle(m.target) : m.point;
                boolean here = player.m_6084_() && player.m_9236_() == level;
                fx(player, MINI_POP, m.seed, at, Vec3.f_82478_, here ? 0 : 1, 1.0, 0);
                if (here) {
                    UoMoves.explode(player, level, at, player.m_20154_(), MINI_RADIUS, 6.0F, 0, 0.6);
                    sound(player, at, HoroSounds.POP, 1.0F, 0.96F + (m.seed % 4) * 0.05F);
                }
            }));
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Toku Hollow

    /**
     * The giant ghost, blown up between the hands and nudged off: it drifts out ahead, bending a little toward a foe, until it touches
     * someone or a wall, the key again, or its time is up; then it swells, and goes off.
     */
    static void toku(ServerPlayer player, State s) {
        if (!ready(player, HoroKit.TOKU)) {
            return;
        }
        cool(player, HoroKit.TOKU, 300);
        s.busyUntil = now(player) + TOKU_BLOWN + 4;
        animate(player, "horo_toku");
        int seed = ++seeds;
        s.blown = seed;
        fx(player, TOKU, seed, chest(player), player.m_20154_(), -2, TOKU_SIZE, TOKU_BLOWN);
        sound(player, chest(player), HoroSounds.TOKU, 1.0F, 1.0F);
        later(player, TOKU_BLOWN, () -> {
            if (s.blown != seed) {
                return;
            }
            s.blown = -1;
            Vec3 look = player.m_20154_();
            Vec3 eye = player.m_146892_();
            // (never set down inside a wall)
            BlockHitResult block = Hulls.clip((ServerLevel) player.m_9236_(), eye, eye.m_82549_(look.m_82490_(2.6 + TOKU_SIZE * 0.5)), player);
            double out = block.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.6, block.m_82450_().m_82554_(eye) - TOKU_SIZE * 0.5) : 2.6;
            Vec3 at = eye.m_82549_(look.m_82490_(out));
            LivingEntity after = after(player, at, look, TOKU_SEEK, TOKU_CONE);
            s.toku = new Toku(seed, (ServerLevel) player.m_9236_(), at, look.m_82490_(TOKU_SPEED), after, now(player) + TOKU_LIFE);
            fx(player, TOKU, seed, at, s.toku.step, after != null ? after.m_19879_() : -1, TOKU_SIZE, TOKU_LIFE);
        });
    }

    static void tokuTick(ServerPlayer player, State s, long now) {
        Toku t = s.toku;
        ServerLevel level = (ServerLevel) player.m_9236_();
        if (level != t.level) {
            s.toku = null; // (left behind in another world)
            return;
        }
        if (t.off >= 0) {
            if (now >= t.off) {
                boom(player, s);
            }
            return;
        }
        t.step = bent(t.at, t.step, t.after, TOKU_TURN);
        Vec3 to = t.at.m_82549_(t.step);
        BlockHitResult block = Hulls.clip(level, t.at, to.m_82549_(t.step.m_82541_().m_82490_(TOKU_SIZE * 0.5)), player);
        boolean wall = block.m_6662_() == HitResult.Type.BLOCK;
        // (it bursts on a hull as on a body)
        boolean touch = !PikaMoves.foes(player, t.at, TOKU_TOUCH).isEmpty() || ShipStrikes.hull(player, t.at, to, TOKU_TOUCH) != null;
        if (wall || touch || now >= t.until) {
            swell(player, t, now, TOKU_FUSE);
            return;
        }
        t.at = to;
    }

    /** The Toku Hollow stops where it is and fills up: it goes off in {@code ticks}. */
    static void swell(ServerPlayer player, Toku t, long now, int ticks) {
        if (t.off >= 0 && t.off <= now + ticks) {
            return;
        }
        if (t.off < 0) {
            sound(player, t.at, HoroSounds.SWELL, 1.4F, 1.0F);
        }
        t.off = now + ticks;
        fx(player, TOKU_BOOM, t.seed, t.at, Vec3.f_82478_, 2, 0, ticks);
    }

    /** The Toku Hollow explodes: a huge blast (the Conqueror's lightning out of it, POINT ONE), a shake. */
    static void boom(ServerPlayer player, State s) {
        Toku t = s.toku;
        s.toku = null;
        if (t == null) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        UoMoves.explode(player, level, t.at, t.step.m_82541_(), TOKU_RADIUS, 14.0F, 0, 1.4);
        fx(player, TOKU_BOOM, t.seed, t.at, Vec3.f_82478_, 0, TOKU_RADIUS, 0);
        sound(player, t.at, HoroSounds.BOOM, 2.0F, 1.0F);
        Impact.quake(level, t.at, 24.0, 0.5F, 10);
    }

    // ------------------------------------------------------------------------------------------------------ C: Astral Projection

    /** The spirit leaves the body: it flies, untouchable and unseen by mobs, the body left standing where it was. */
    static void astral(ServerPlayer player, State s) {
        if (!ready(player, HoroKit.ASTRAL)) {
            return;
        }
        cool(player, HoroKit.ASTRAL, ASTRAL_TICKS + 200);
        long now = now(player);
        s.astralUntil = now + ASTRAL_TICKS;
        s.spirit = player;
        s.astralFrom = player.m_20182_();
        s.astralYaw = player.m_146908_();
        s.astralPitch = player.m_146909_();
        Abilities abilities = player.m_150110_();
        s.hadMayfly = abilities.f_35936_;
        s.hadFlying = abilities.f_35935_;
        abilities.f_35936_ = true;
        abilities.f_35935_ = true;
        player.m_6885_();
        player.m_7292_(new MobEffectInstance(MobEffects.f_19609_, ASTRAL_TICKS + 20, 0, false, false, false));
        animate(player, "horo_leave");
        fx(player, ASTRAL, 0, s.astralFrom, new Vec3(s.astralYaw, 0, 0), 0, 0, ASTRAL_TICKS);
        // the body left behind is a real body: it can be struck, and every blow on it is the user's (bodyHurt)
        com.hexhaki.piece.horo.AstralBody body = com.hexhaki.piece.PieceEntities.ASTRAL_BODY.get().m_20615_(player.m_9236_());
        if (body != null) {
            body.m_7678_(s.astralFrom.f_82479_, s.astralFrom.f_82480_, s.astralFrom.f_82481_, s.astralYaw, 0.0F);
            body.leftBy(player);
            ((ServerLevel) player.m_9236_()).m_7967_(body);
            s.body = body;
        }
        sound(player, chest(player), HoroSounds.SPIRIT, 1.0F, 1.0F);
        player.m_20256_(new Vec3(0, 0.35, 0));
        player.f_19864_ = true;
    }

    /** Back in the body: the spirit returns to where the body stands, flying and unseen no more. */
    static void astralEnd(ServerPlayer player, State s) {
        if (s.astralUntil < 0) {
            return;
        }
        s.astralUntil = -1;
        if (s.body != null) {
            s.body.m_146870_();
            s.body = null;
        }
        Abilities abilities = player.m_150110_();
        boolean creative = player.m_7500_() || player.m_5833_();
        abilities.f_35936_ = creative || s.hadMayfly;
        abilities.f_35935_ = creative && s.hadFlying;
        player.m_6885_();
        player.m_21195_(MobEffects.f_19609_);
        if (s.astralFrom != null) {
            player.m_6021_(s.astralFrom.f_82479_, s.astralFrom.f_82480_, s.astralFrom.f_82481_);
        }
        player.m_20256_(Vec3.f_82478_);
        player.f_19789_ = 0.0F;
        fx(player, ASTRAL, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
        sound(player, chest(player), HoroSounds.HOME, 1.0F, 1.0F);
        if (player.m_6084_()) {
            animate(player, "horo_home");
        }
        // its rest is counted from the return, so that coming back early costs nothing
        MoveRests.brief(player, HoroKit.ASTRAL, (int) Math.round(ASTRAL_REST * com.hexhaki.piece.progress.ProgressConfig.get().cooldowns));
        FruitServer.sync(player);
        s.busyUntil = now(player) + 6;
    }

    /**
     * The spirit is untouchable (only the void reaches it). It strikes, mines and uses
     * things as anyone does; its
     * fighting style, sword moves and Haki are refused (network/C2SStyleAction, C2SSword, RyouServer.hakiOff).
     */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void spirit(LivingAttackEvent event) {
        if (STATES.isEmpty() || forwarding) {
            return;
        }
        // nothing harms the spirit (the void sends it back to its body: tick)
        if (event.getEntity() instanceof ServerPlayer target && astral(target)) {
            event.setCanceled(true);
        }
    }

    /** While a blow on the body left behind is passed on to its owner (the spirit's immortality does not stop that one). */
    private static boolean forwarding;

    /** Whether {@code body} is the one {@code owner} left behind and they are still out of it. */
    public static boolean leftBody(ServerPlayer owner, com.hexhaki.piece.horo.AstralBody body) {
        State s = STATES.get(owner.m_20148_());
        return s != null && s.astralUntil >= 0 && s.body == body;
    }

    /**
     * A blow on the body left behind (it can be hurt, and its death is the projection's too): it lands on its owner, whose own spirit cannot strike it.
     */
    public static void bodyHurt(com.hexhaki.piece.horo.AstralBody body, net.minecraft.world.damagesource.DamageSource source, float amount) {
        ServerPlayer owner = body.owner();
        if (owner == null || !astral(owner) || source.m_7639_() == owner || source.m_7640_() == owner) {
            return;
        }
        forwarding = true;
        try {
            owner.m_6469_(source, amount);
        } finally {
            forwarding = false;
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Ghost Network

    /** Six ghosts spread out round the user: every living thing within {@link #NETWORK_RANGE} glows, seen through walls. */
    static void network(ServerPlayer player, State s) {
        if (!ready(player, HoroKit.NETWORK)) {
            return;
        }
        cool(player, HoroKit.NETWORK, 900);
        long now = now(player);
        s.networkUntil = now + NETWORK_TICKS;
        s.busyUntil = now + 12;
        animate(player, "horo_network");
        fx(player, NETWORK, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, NETWORK_TICKS);
        sound(player, chest(player), HoroSounds.NETWORK, 1.0F, 1.0F);
    }

    static void networkTick(ServerPlayer player, State s, long now) {
        if ((now - s.networkUntil) % 20 != 0) {
            return;
        }
        Vec3 at = player.m_20182_();
        for (LivingEntity body : player.m_9236_().m_6443_(LivingEntity.class, UoMoves.box(at, at).m_82400_(NETWORK_RANGE),
            e -> e != player && e.m_6084_() && !e.m_5833_())) {
            if (body.m_20182_().m_82554_(at) <= NETWORK_RANGE) {
                body.m_7292_(new MobEffectInstance(MobEffects.f_19619_, 40, 0, false, false, false));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    /** Each tick of a player with the kit: the stream, the Mini Hollows' time, the Toku Hollow's drift, the spirit, the network. */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (s.useSince >= 0 && now - s.useSince >= TAP && s.sent < STREAM_MOST && now >= s.nextGhost) {
            if (s.sent == 1) {
                animate(player, "horo_stream");
            }
            s.nextGhost = now + STREAM_EVERY;
            s.sent++;
            send(player);
        }
        if (!s.minis.isEmpty()) {
            minisTick(player, s, now);
        }
        if (s.toku != null) {
            tokuTick(player, s, now);
        }
        if (s.astralUntil >= 0) {
            if (now >= s.astralUntil || !player.m_6084_()) {
                astralEnd(player, s);
            } else if (player.m_20186_() < ((ServerLevel) player.m_9236_()).m_141937_() - 8) {
                astralEnd(player, s); // fallen out of the world: back in the body (the spirit cannot die)
            } else if (now % 10 == 0) {
                // mobs lose sight of the spirit and go for the body left behind
                Vec3 at = player.m_20182_();
                for (Mob mob : player.m_9236_().m_6443_(Mob.class, UoMoves.box(at, at).m_82400_(32.0), e -> e.m_5448_() == player)) {
                    mob.m_6710_(s.body != null && s.body.m_6084_() ? s.body : null);
                }
            }
        }
        if (s.networkUntil >= 0) {
            if (now >= s.networkUntil) {
                s.networkUntil = -1;
            } else {
                networkTick(player, s, now);
            }
        }
    }

    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        astralEnd(player, s);
        if (s.networkUntil >= 0) {
            fx(player, NETWORK, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
        }
        for (Mini m : s.minis) {
            fx(player, MINI_POP, m.seed, m.point, Vec3.f_82478_, 1, 0, 0);
        }
        int seed = s.toku != null ? s.toku.seed : s.blown;
        if (seed >= 0) {
            fx(player, TOKU_BOOM, seed, player.m_20182_(), Vec3.f_82478_, 1, 0, 0);
        }
        STATES.remove(player.m_20148_());
    }

    /** The server stopping (before the save): every spirit put back in its body, everything else dropped. */
    static void clear() {
        for (State s : new ArrayList<>(STATES.values())) {
            if (s.astralUntil >= 0 && s.spirit != null) {
                astralEnd(s.spirit, s);
            }
        }
        STATES.clear();
        LIVE.clear();
        HEARD.clear();
        BOLTS.clear();
    }

    /** The world's tick: the ghosts in flight and everything timed. */
    @SubscribeEvent
    public static void horoTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || LIVE.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        List<UoMoves.Live> due = new ArrayList<>();
        for (UoMoves.Live live : LIVE) {
            if (live.level() == level) {
                due.add(live);
            }
        }
        for (UoMoves.Live live : due) {
            boolean done;
            try {
                done = live.tick(now);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "HoroMoves.horoTick");
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
    }
}
