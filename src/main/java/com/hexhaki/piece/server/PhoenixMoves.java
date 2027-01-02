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

import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.phoenix.KickScene;
import com.hexhaki.piece.phoenix.PhoenixRules;
import com.hexhaki.piece.phoenix.ToriSounds;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Tori Tori no Mi's moves on the server (phoenix/PhoenixRules holds the numbers). The human's and the half form's are thrown on player
 * clips (tools/phoenix_anims.py); the full phoenix plays its model's own clips on every client (S2CUoFx {@link #CLIP}). Blows are the
 * fruit's own damage (the PvP layer counts them by the Fruit attribute), felt through the original's impact, the Conqueror's lightning
 * where they land (out of the explosion for Morning Sun). Every hold (Blue Flames' drag, the tornado's spiral, Majestic Kick's lock and
 * throw) asks the bosses' guard at its door and goes through the shared crowd control. A crewmate struck by any move but the grab (the
 * kick's lock never takes one) is mended a little instead ({@link #mend}). Effects go out as S2CUoFx 402 to 419 (client/phoenix/PhoenixFx
 * draws them). A change of form drops every move under way ({@link #forget}); what is already flying flies on.
 */
public final class PhoenixMoves {
    /**
     * The full phoenix's model clip: id its place in PhoenixRig.CLIPS (-1: let go), bx from and by to (seconds), size how: 0 once, then let
     * go; 1 looping between them; 2 held at its end until the next.
     */
    public static final int CLIP = 402;
    /** A fire bullet: id its number, x, y, z where it leaves, a its velocity (blocks a tick), bx its mark's entity id (-1 none), ticks its life. */
    public static final int BULLET = 403;
    /** A bullet spent on a body or a wall: id its number, x, y, z where it burst. */
    public static final int BULLET_END = 404;
    /** Blue Flames' vortex: id its seed, x, y, z its mouth, a its way (unit), bx how far it can reach (a wall stops it), ticks its life. */
    public static final int FLAMES = 405;
    /** Majestic Kick locked: user the kicker, id the target's entity id, bx 1 the full phoenix's. */
    public static final int KICK = 406;
    /** Majestic Kick landing: x, y, z where, a its way, bx 1 the full phoenix's. */
    public static final int KICK_HIT = 407;
    /** Flame Rush: user, x, y, z where it began, a its way. */
    public static final int RUSH = 408;
    /** The tornado: user, id 0 charging, 1 risen, 2 ended; x, y, z its foot; ended, size the share of its height it bursts with (0: it only falls). */
    public static final int TWISTER = 409;
    /** Morning Sun at the beak: user, id 1 gathering, 0 let go or dropped. */
    public static final int SUN = 410;
    /** Morning Sun thrown: id its seed, x, y, z where it leaves, a its velocity, size its charge, ticks its longest flight. */
    public static final int SUN_SHOT = 411;
    /** Morning Sun bursting: id its seed, x, y, z where, size the blast's radius, bx the flames' radius on the floor (0 none), by the floor's
     *  height under the burst (blocks, below it). */
    public static final int SUN_BOOM = 412;
    /** A crewmate mended by the fruit's flames: x, y, z its middle, size its height. */
    public static final int MEND = 413;
    /** A small burst of flame where a blow lands: x, y, z where, a its way, size how big. */
    public static final int BURN = 414;
    /** Blue Flames bursting along itself: id the vortex's seed, bx how long it was. */
    public static final int FLAMES_BURST = 415;

    /** One fire bullet in flight. */
    static final class Bullet {
        final int id;
        Vec3 at;
        Vec3 velocity;
        final long born;
        final Map<Integer, Float> dealt;
        /** Whom it bends to (null: straight on). */
        final LivingEntity mark;

        Bullet(int id, Vec3 at, Vec3 velocity, long born, Map<Integer, Float> dealt, LivingEntity mark) {
            this.id = id;
            this.at = at;
            this.velocity = velocity;
            this.born = born;
            this.dealt = dealt;
            this.mark = mark;
        }
    }

    /** One body carried along a vortex: how far along it, its turn round it. */
    static final class Carry {
        double along;
        double angle;

        Carry(double along, double angle) {
            this.along = along;
            this.angle = angle;
        }
    }

    /** Blue Flames' vortex. */
    static final class Vortex {
        final int seed;
        final Vec3 mouth;
        final Vec3 way;
        final Vec3 u;
        final Vec3 v;
        final long born;
        /** The way it has before a wall (blocks). */
        final double room;
        /** When it was set off (-1: it was not), how long it was then and how many of its blasts have gone off. */
        long lit = -1;
        double length;
        int blasts;
        final Map<Integer, Carry> carried = new HashMap<>();
        final Map<Integer, LivingEntity> bodies = new HashMap<>();
        final Set<Integer> done = new HashSet<>();
        final Map<Integer, Float> dealt = new HashMap<>();

        Vortex(int seed, Vec3 mouth, Vec3 way, long born, double room) {
            this.room = room;
            this.seed = seed;
            this.mouth = mouth;
            this.way = way;
            this.born = born;
            Vec3 side = Math.abs(way.f_82480_) > 0.95 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).m_82537_(way).m_82541_();
            this.u = side;
            this.v = way.m_82537_(side).m_82541_();
        }
    }

    /** One body in the tornado: its turn round it, its height up it, how far out. */
    static final class Spin {
        final LivingEntity body;
        double angle;
        double height;
        double out;

        Spin(LivingEntity body, double angle, double height, double out) {
            this.body = body;
            this.angle = angle;
            this.height = height;
            this.out = out;
        }
    }

    /** Morning Sun in flight. */
    static final class Sun {
        final int seed;
        Vec3 at;
        final Vec3 velocity;
        final double charge;
        final long born;

        Sun(int seed, Vec3 at, Vec3 velocity, double charge, long born) {
            this.seed = seed;
            this.at = at;
            this.velocity = velocity;
            this.charge = charge;
            this.born = born;
        }
    }

    /** The flames Morning Sun leaves on the floor. */
    static final class Pool {
        final Vec3 at;
        final double radius;
        final long born;
        final Map<Integer, Float> dealt = new HashMap<>();

        Pool(Vec3 at, double radius, long born) {
            this.at = at;
            this.radius = radius;
            this.born = born;
        }
    }

    /** Majestic Kick under way. */
    static final class Kick {
        final LivingEntity target;
        final boolean full;
        final long start;
        final Vec3 from;
        final Vec3 held;
        final boolean holding;
        boolean landed;

        Kick(LivingEntity target, boolean full, long start, Vec3 from, boolean holding) {
            this.target = target;
            this.full = full;
            this.start = start;
            this.from = from;
            this.held = target.m_20182_();
            this.holding = holding;
        }
    }

    /** One user's moves under way and what they threw. */
    static final class State {
        /** Changes whenever the form does or a move is dropped: a blow scheduled before it never lands. */
        int generation;
        long busyUntil;
        int volleySeed;
        long volleyFrom = -1;
        int volleySent;
        Map<Integer, Float> volleyDealt = new HashMap<>();
        List<LivingEntity> volleyMarks = List.of();
        final List<Bullet> bullets = new ArrayList<>();
        final List<Vortex> vortices = new ArrayList<>();
        Kick kick;
        long rushFrom = -1;
        Vec3 rushWay = Vec3.f_82478_;
        /** Where the body was last tick of the dash. */
        Vec3 rushAt = Vec3.f_82478_;
        final Set<Integer> rushStruck = new HashSet<>();
        long twisterFrom = -1;
        long twisterUp = -1;
        final Map<Integer, Spin> spun = new HashMap<>();
        final Map<Integer, Float> twisterDealt = new HashMap<>();
        long sunFrom = -1;
        boolean sunLet;
        final List<Sun> suns = new ArrayList<>();
        final List<Pool> pools = new ArrayList<>();
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    /** When each crewmate was last mended by each user: no more often than CREW_GAP. */
    private static final Map<String, Long> MENDED = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private PhoenixMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** A change of form, death or leaving: every move under way dropped, every body held let go; what flies flies on. */
    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        s.generation++;
        s.busyUntil = 0;
        s.volleyFrom = -1;
        if (s.kick != null) {
            ItoMoves.fx(player, KICK, -1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
            if (s.kick.holding && !s.kick.landed) {
                Pins.unpin(s.kick.target);
            }
        }
        s.kick = null;
        s.rushFrom = -1;
        if (s.twisterFrom >= 0) {
            endTwister(player, s, false);
        }
        if (s.sunFrom >= 0) {
            s.sunFrom = -1;
            ItoMoves.fx(player, SUN, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
        }
    }

    static void gone(ServerPlayer player) {
        STATES.remove(player.m_20148_());
    }

    static void clear() {
        STATES.clear();
        MENDED.clear();
    }

    /** {@code action} {@code ticks} from now, unless the move is dropped first. */
    static void later(ServerPlayer player, int ticks, Runnable action) {
        State s = state(player);
        int generation = s.generation;
        ItoMoves.later(player, ticks, () -> {
            if (state(player).generation == generation) {
                action.run();
            }
        });
    }

    static boolean open(ServerPlayer player, FruitMove move) {
        return FruitData.unlocked(player, move) && ItoMoves.ready(player, move) && !Powers.off(player);
    }

    static int phase(ServerPlayer player) {
        return PhoenixServer.phase(player);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** One of the keys ({@code key} 0 X, 1 C, 2 V) down: the move of the form the user is in. */
    static void press(ServerPlayer player, int key) {
        if (key < 0) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (key == 1 && again(player, s, now)) {
            return;
        }
        if (now < s.busyUntil) {
            return;
        }
        switch (phase(player)) {
            case PhoenixRules.HUMAN -> {
                if (key == 0) {
                    bullets(player, s, now);
                } else if (key == 1) {
                    flames(player, s, now);
                }
            }
            case PhoenixRules.SEMI -> {
                if (key == 0) {
                    kick(player, s, now, false);
                }
            }
            case PhoenixRules.FULL -> {
                if (key == 0) {
                    twister(player, s, now);
                } else if (key == 1) {
                    sun(player, s, now);
                } else {
                    kick(player, s, now, true);
                }
            }
            default -> {
            }
        }
    }

    /** C again: Morning Sun set off where it flies, or the vortex under way, whichever form threw it. Whether there was one to set off. */
    static boolean again(ServerPlayer player, State s, long now) {
        if (!(player.m_9236_() instanceof ServerLevel level) || Powers.off(player)) {
            return false;
        }
        if (s.sunFrom < 0) {
            List<Sun> ripe = new ArrayList<>(s.suns);
            ripe.removeIf(sun -> now - sun.born < PhoenixRules.SUN_READY);
            if (!ripe.isEmpty()) {
                s.suns.removeAll(ripe);
                for (Sun sun : ripe) {
                    boom(player, s, level, sun, sun.at, now);
                }
                return true;
            }
        }
        for (Vortex v : s.vortices) {
            long age = now - v.born;
            if (v.lit < 0 && age >= PhoenixRules.FLAMES_READY && age < PhoenixRules.FLAMES_LIFE - PhoenixRules.FLAMES_FADE) {
                v.lit = now;
                v.length = PhoenixRules.flamesLength(age, v.room);
                ItoMoves.fx(player, FLAMES_BURST, v.seed, v.mouth, v.way, v.length, 0, 0, 0);
                if (phase(player) == PhoenixRules.HUMAN) {
                    ItoMoves.animate(player, "phoenix_burst");
                }
                return true;
            }
        }
        return false;
    }

    /** A key let go: the tornado ends, Morning Sun is thrown. */
    static void release(ServerPlayer player, int key) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        if (key == 0 && s.twisterFrom >= 0) {
            endTwister(player, s, true);
        } else if (key == 1 && s.sunFrom >= 0) {
            s.sunLet = true;
            if (now(player) - s.sunFrom >= PhoenixRules.SUN_LEAST) {
                throwSun(player, s, now(player));
            }
        }
    }

    /** The attack button as the full phoenix: Flame Rush. */
    static void click(ServerPlayer player) {
        if (phase(player) != PhoenixRules.FULL) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || !open(player, PhoenixKit.RUSH)) {
            return;
        }
        rush(player, s, now);
    }

    /** Each tick of the user (server/PhoenixServer): what is under way carried on, what flies flown. */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        long now = now(player);
        volley(player, s, now);
        bulletsFly(player, s, level, now);
        vortices(player, s, level, now);
        kickTick(player, s, level, now);
        rushTick(player, s, now);
        twisterTick(player, s, now);
        sunTick(player, s, level, now);
        pools(player, s, now);
    }

    // ------------------------------------------------------------------------------------------------------ the helpers

    /**
     * A crewmate struck by the fruit's flames: mended a share of its health (at most every CREW_GAP ticks a user), never hurt or held.
     * Returns whether {@code body} is a crewmate of the user's (then the blow stops here).
     */
    static boolean mend(ServerPlayer player, LivingEntity body) {
        if (!CrewServer.mates(player, body)) {
            return false;
        }
        long now = now(player);
        String key = player.m_20148_() + "/" + body.m_19879_();
        Long last = MENDED.get(key);
        if (last == null || now - last >= PhoenixRules.CREW_GAP || now < last) {
            if (MENDED.size() > 256) {
                MENDED.values().removeIf(t -> now - t > 200);
            }
            MENDED.put(key, now);
            body.m_21153_(Math.min(body.m_21233_(), body.m_21223_() + body.m_21233_() * PhoenixRules.CREW_SHARE));
            ItoMoves.fx(player, MEND, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, body.m_20206_(), 0);
            ItoMoves.sounds(player, StyleCombat.middle(body), ToriSounds.MEND, 0.8F, 1.0F, 2, 3);
        }
        return true;
    }

    /**
     * The fruit's blow: its damage (the Fruit attribute's in PvP), the body set alight {@code fire} seconds, then the original's impact
     * of {@code weight} (null: a nudge along {@code push}). A crewmate is mended instead.
     */
    static boolean hit(ServerPlayer player, LivingEntity body, float damage, Vec3 push, Hit.Weight weight, int fire) {
        if (mend(player, body)) {
            return false;
        }
        body.f_19802_ = 0;
        if (!body.m_6469_(StyleCombat.of(player), damage)) {
            return false;
        }
        if (fire > 0) {
            body.m_20254_(fire);
        }
        if (weight == null) {
            StyleCombat.push(body, body.m_20184_().m_82490_(0.2).m_82549_(push));
        } else {
            com.hexhaki.fx.Impact.hit(player, body, StyleCombat.spec(weight, push));
            Blows.felt(player, body, weight, IronFist.flat(player), push);
        }
        return true;
    }

    /** A blow of a move of many, never more than {@code cap} on one body in all ({@code dealt}: what each has had). */
    static boolean capped(ServerPlayer player, LivingEntity body, float damage, float cap, Map<Integer, Float> dealt, Vec3 push,
                          Hit.Weight weight, int fire) {
        float had = dealt.getOrDefault(body.m_19879_(), 0.0F);
        float give = Math.min(damage, cap - had);
        if (give <= 0.01F) {
            if (CrewServer.mates(player, body)) {
                mend(player, body);
            }
            return false;
        }
        boolean landed = hit(player, body, give, push, weight, fire);
        if (landed) {
            dealt.put(body.m_19879_(), had + give);
        }
        return landed;
    }

    /** A small burst of flame where a blow lands, its sound and the Conqueror's lightning there. */
    static void burn(ServerPlayer player, Vec3 at, Vec3 way, double size) {
        ItoMoves.fx(player, BURN, ++seeds, at, way, 0, 0, size, 0);
        ItoMoves.sounds(player, at, ToriSounds.HIT, 0.8F, 0.94F + (seeds % 5) * 0.04F, 2, 3);
        ItoMoves.lightning(player, at);
    }

    /** The user's own move's cooldown begun (its energy spent). */
    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        ItoMoves.cool(player, move, ticks);
    }

    static final int ONCE = 0;
    static final int LOOP = 1;
    static final int HOLD = 2;

    /** A clip of the full phoenix's model played on every client near ({@code clip} null: let go), {@code mode} ONCE, LOOP or HOLD. */
    static void clip(ServerPlayer player, String clip, double from, double to, int mode) {
        int id = clip == null ? -1 : PhoenixRig.CLIPS.indexOf(clip);
        ItoMoves.fx(player, CLIP, id, player.m_20182_(), Vec3.f_82478_, from, to, mode, 0);
    }

    /** The point the user's look meets within {@code range}: the first block, or the look's end. */
    static Vec3 looked(ServerPlayer player, double range) {
        return ItoMoves.looked(player, range);
    }

    /** The first block between {@code a} and {@code b} (null: none). */
    static Vec3 wall(ServerLevel level, ServerPlayer player, Vec3 a, Vec3 b) {
        BlockHitResult hit = Hulls.clip(level, a, b, player);
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_() : null;
    }

    /** Whom the flames meet within {@code radius} of {@code at}: every foe, and the crewmates they mend ({@link #mend}), who are nobody's foe. */
    static List<LivingEntity> met(ServerPlayer player, Vec3 at, double radius) {
        List<LivingEntity> out = ItoMoves.foes(player, at, radius);
        for (ServerPlayer mate : player.m_9236_().m_6443_(ServerPlayer.class, UoMoves.box(at, at).m_82400_(radius + 1.0),
            other -> other != player && other.m_6084_() && !other.m_5833_() && CrewServer.mates(player, other))) {
            if (StyleCombat.middle(mate).m_82554_(at) <= radius + mate.m_20205_() * 0.5) {
                out.add(mate);
            }
        }
        return out;
    }

    /** Everyone they meet whose body lies within {@code reach} of the segment from {@code a} to {@code b}, the user never. */
    static List<LivingEntity> along(ServerPlayer player, Vec3 a, Vec3 b, double reach) {
        Vec3 mid = a.m_82549_(b).m_82490_(0.5);
        double half = a.m_82554_(b) * 0.5;
        Vec3 d = b.m_82546_(a);
        double len = d.m_82553_();
        Vec3 u = len < 1.0E-6 ? new Vec3(0, 0, 1) : d.m_82490_(1.0 / len);
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity body : met(player, mid, half + reach + 1.5)) {
            Vec3 c = StyleCombat.middle(body);
            double r = Math.max(body.m_20205_() * 0.5, body.m_20206_() * 0.35);
            if (PhoenixRules.along(new double[] {a.f_82479_, a.f_82480_, a.f_82481_}, new double[] {u.f_82479_, u.f_82480_, u.f_82481_}, len,
                reach, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, r) >= 0.0) {
                out.add(body);
            }
        }
        return out;
    }

    /**
     * The point of the full phoenix's model {@code px} of {@code bone} at {@code time} into {@code clip}, in the world (the bird drawn at
     * the user's feet facing its look, PhoenixRules.FULL_SCALE); {@code fallback} if the model is not there.
     */
    static Vec3 model(ServerPlayer player, String clip, double time, String bone, double[] px, Vec3 fallback) {
        PhoenixRig rig = PhoenixRig.get();
        if (rig == null) {
            return fallback;
        }
        double[] p = PhoenixRig.place(rig.point(clip, time, bone, px), player.m_146908_(), PhoenixRules.FULL_SCALE);
        return player.m_20182_().m_82520_(p[0], p[1], p[2]);
    }

    /**
     * A brief stun (the game's slowness at its strongest that still lets a body turn), as the Soru fruit's bolts and blitz give it; a boss
     * refuses the effect itself (boss/BossGuard.stuns).
     */
    static void stun(LivingEntity body, int ticks) {
        if (ticks > 0) {
            body.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_, ticks, 3, false, false,
                false));
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Phoenix Bullets

    static void bullets(ServerPlayer player, State s, long now) {
        if (!open(player, PhoenixKit.BULLETS)) {
            return;
        }
        cool(player, PhoenixKit.BULLETS, PhoenixRules.BULLETS_COOL);
        s.busyUntil = now + PhoenixRules.BULLETS_LENGTH;
        s.volleySeed = player.m_217043_().m_188503_(Integer.MAX_VALUE);
        s.volleyFrom = now + PhoenixRules.BULLETS_AT;
        s.volleySent = 0;
        s.volleyDealt = new HashMap<>();
        ItoMoves.animate(player, "phoenix_bullets");
        ItoMoves.sound(player, player.m_20182_(), ToriSounds.CATCH, 0.8F, 1.1F);
    }

    /** Where the pointing hand is (the right arm straight out along the look). */
    static Vec3 hand(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        Vec3 side = StyleCombat.facing(player);
        Vec3 right = new Vec3(-side.f_82481_, 0.0, side.f_82479_);
        return player.m_146892_().m_82520_(0.0, -0.32, 0.0).m_82549_(look.m_82490_(0.85)).m_82549_(right.m_82490_(0.3));
    }

    /** The volley under way: one bullet a tick from its moment, each turned off the look at random within the cone. */
    static void volley(ServerPlayer player, State s, long now) {
        if (s.volleyFrom < 0) {
            return;
        }
        while (s.volleySent < PhoenixRules.BULLETS && now >= s.volleyFrom + s.volleySent) {
            int k = s.volleySent++;
            double[] off = new double[3];
            PhoenixRules.bullet(s.volleySeed, k, off);
            double yaw = Math.toRadians(player.m_146908_() + off[0]);
            double pitch = Math.toRadians(player.m_146909_() + off[1]);
            Vec3 dir = new Vec3(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
            Vec3 v = dir.m_82490_(PhoenixRules.BULLET_SPEED * off[2]);
            Vec3 at = hand(player);
            if (k == 0) {
                s.volleyMarks = marks(player);
            }
            LivingEntity mark = s.volleyMarks.isEmpty() ? null : s.volleyMarks.get(k % s.volleyMarks.size());
            Bullet b = new Bullet(++seeds, at, v, now, s.volleyDealt, mark);
            s.bullets.add(b);
            ItoMoves.fx(player, BULLET, b.id, at, v, mark == null ? -1 : mark.m_19879_(), 0, 0, PhoenixRules.BULLET_LIFE);
            if (k % 2 == 0) {
                ItoMoves.sound(player, at, ToriSounds.SHOT, 0.8F, 0.94F + 0.04F * (k % 5));
            }
            if (k == 0) {
                ItoMoves.lightning(player, at); // the Conqueror's lightning off the hand (Haki, Ryou)
            }
        }
        if (s.volleySent >= PhoenixRules.BULLETS) {
            s.volleyFrom = -1;
            s.volleyMarks = List.of();
        }
    }

    /** Whom a volley bends to: the foes, and the crewmates who are hurt, before the user and in sight, the nearest to the look first. */
    static List<LivingEntity> marks(ServerPlayer player) {
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_().m_82541_();
        double least = Math.cos(Math.toRadians(PhoenixRules.BULLET_SIGHT));
        Map<LivingEntity, Double> seen = new HashMap<>();
        for (LivingEntity body : met(player, eye, PhoenixRules.BULLET_SEEK)) {
            Vec3 to = StyleCombat.middle(body).m_82546_(eye);
            double far = to.m_82553_();
            double on = far < 1.0E-6 ? 1.0 : to.m_82526_(look) / far;
            if (far > PhoenixRules.BULLET_SEEK || on < least || !player.m_142582_(body)
                || CrewServer.mates(player, body) && body.m_21223_() >= body.m_21233_() - 0.01F) {
                continue;
            }
            seen.put(body, on);
        }
        List<LivingEntity> out = new ArrayList<>(seen.keySet());
        out.sort((a, b) -> Double.compare(seen.get(b), seen.get(a)));
        return out.size() > 4 ? new ArrayList<>(out.subList(0, 4)) : out;
    }

    static void bulletsFly(ServerPlayer player, State s, ServerLevel level, long now) {
        for (Iterator<Bullet> it = s.bullets.iterator(); it.hasNext(); ) {
            Bullet b = it.next();
            if (now - b.born > PhoenixRules.BULLET_LIFE) {
                it.remove();
                continue;
            }
            Vec3 from = b.at;
            if (b.mark != null && now - b.born >= PhoenixRules.BULLET_FREE && b.mark.m_6084_() && b.mark.m_9236_() == level) {
                double[] v = {b.velocity.f_82479_, b.velocity.f_82480_, b.velocity.f_82481_};
                Vec3 off = StyleCombat.middle(b.mark).m_82546_(from);
                PhoenixRules.bend(v, off.f_82479_, off.f_82480_, off.f_82481_, PhoenixRules.BULLET_TURN);
                b.velocity = new Vec3(v[0], v[1], v[2]);
            }
            Vec3 to = from.m_82549_(b.velocity);
            Vec3 end = null;
            for (LivingEntity body : along(player, from, to, PhoenixRules.BULLET_HIT)) {
                Vec3 way = b.velocity.m_82541_();
                if (capped(player, body, PhoenixRules.BULLET_DAMAGE, PhoenixRules.BULLETS_CAP, b.dealt, way.m_82490_(0.15), null,
                    PhoenixRules.BULLET_FIRE)) {
                    burn(player, StyleCombat.middle(body), way, 0.5);
                }
                end = StyleCombat.middle(body);
                break;
            }
            if (end == null) {
                Vec3 hull = ShipStrikes.hull(player, from, to, 0.3);
                if (hull != null) {
                    ShipStrikes.sphere(player, hull, 0.6, PhoenixRules.BULLET_DAMAGE);
                    end = hull;
                }
            }
            if (end == null) {
                end = wall(level, player, from, to);
            }
            if (end != null) {
                ItoMoves.fx(player, BULLET_END, b.id, end, b.velocity, 0, 0, 0, 0);
                it.remove();
            } else {
                b.at = to;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Blue Flames

    static void flames(ServerPlayer player, State s, long now) {
        if (!open(player, PhoenixKit.FLAMES)) {
            return;
        }
        cool(player, PhoenixKit.FLAMES, PhoenixRules.FLAMES_COOL);
        s.busyUntil = now + PhoenixRules.FLAMES_LENGTH;
        ItoMoves.animate(player, "phoenix_blue_flames");
        ItoMoves.sound(player, player.m_20182_(), ToriSounds.CATCH, 1.0F, 0.9F);
        later(player, PhoenixRules.FLAMES_AT, () -> {
            double[] d = PhoenixRules.level(player.m_146908_(), player.m_146909_(), PhoenixRules.FLAMES_PITCH);
            Vec3 way = new Vec3(d[0], d[1], d[2]);
            Vec3 mouth = player.m_146892_().m_82520_(0.0, -0.35, 0.0).m_82549_(way.m_82490_(1.1));
            Vec3 stop = wall((ServerLevel) player.m_9236_(), player, mouth, mouth.m_82549_(way.m_82490_(PhoenixRules.FLAMES_REACH)));
            double room = stop == null ? PhoenixRules.FLAMES_REACH : Math.max(1.0, stop.m_82554_(mouth) - 0.3);
            Vortex v = new Vortex(++seeds, mouth, way, now(player), room);
            state(player).vortices.add(v);
            ItoMoves.fx(player, FLAMES, v.seed, mouth, way, room, 0, 0, PhoenixRules.FLAMES_LIFE);
            ItoMoves.sound(player, mouth, ToriSounds.VORTEX, 1.3F, 1.0F);
            ItoMoves.lightning(player, mouth.m_82549_(way.m_82490_(room * 0.5)));
        });
    }

    /**
     * {@code body} taken into Blue Flames' vortex to be carried along it: never a boss (it is burnt where it stands), a player only
     * through the shared crowd control.
     */
    static boolean carry(ServerPlayer player, Vortex v, LivingEntity body, double along, int ticks) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body) || !CrowdControl.allow(body, player, ticks)) {
            return false;
        }
        Vec3 rel = StyleCombat.middle(body).m_82546_(v.mouth);
        v.carried.put(body.m_19879_(), new Carry(along, Math.atan2(rel.m_82526_(v.v), rel.m_82526_(v.u))));
        v.bodies.put(body.m_19879_(), body);
        return true;
    }

    static void vortices(ServerPlayer player, State s, ServerLevel level, long now) {
        for (Iterator<Vortex> it = s.vortices.iterator(); it.hasNext(); ) {
            Vortex v = it.next();
            long age = now - v.born;
            if (v.lit >= 0) {
                if (blasts(player, level, v, now)) {
                    it.remove();
                }
                continue;
            }
            if (!PhoenixRules.flamesLive(age)) {
                for (Integer id : v.carried.keySet()) {
                    letGo(v, v.bodies.get(id));
                }
                it.remove();
                continue;
            }
            double length = PhoenixRules.flamesLength(age, v.room);
            if (age == PhoenixRules.FLAMES_GROW) {
                ShipStrikes.line(player, v.mouth, v.mouth.m_82549_(v.way.m_82490_(v.room)), 1.5, PhoenixRules.FLAMES_CAP * 0.5F);
            }
            boolean fading = age >= PhoenixRules.FLAMES_LIFE - PhoenixRules.FLAMES_FADE;
            // those it meets: taken in (a crewmate mended, a boss burnt where it stands)
            if (!fading) {
                for (LivingEntity body : along(player, v.mouth, v.mouth.m_82549_(v.way.m_82490_(Math.max(0.5, length))), PhoenixRules.FLAMES_END)) {
                    int id = body.m_19879_();
                    if (v.carried.containsKey(id) || v.done.contains(id)) {
                        continue;
                    }
                    Vec3 rel = StyleCombat.middle(body).m_82546_(v.mouth);
                    double a = Math.max(0.0, rel.m_82526_(v.way));
                    double off = rel.m_82546_(v.way.m_82490_(a)).m_82553_();
                    if (off > PhoenixRules.flamesRadius(a) + body.m_20205_() * 0.5) {
                        continue;
                    }
                    if (mend(player, body)) {
                        v.done.add(id);
                        continue;
                    }
                    if (!carry(player, v, body, a, (int) (PhoenixRules.FLAMES_LIFE - age))) {
                        v.done.add(id);
                        capped(player, body, PhoenixRules.FLAMES_HURT * 3.0F, PhoenixRules.FLAMES_CAP, v.dealt, v.way.m_82490_(0.2), null,
                            PhoenixRules.FLAMES_FIRE);
                    } else {
                        burn(player, StyleCombat.middle(body), v.way, 0.7);
                    }
                }
            }
            // those it carries: wound round it and borne along to its end, burnt as they go
            for (Iterator<Map.Entry<Integer, Carry>> ci = v.carried.entrySet().iterator(); ci.hasNext(); ) {
                Map.Entry<Integer, Carry> e = ci.next();
                LivingEntity body = v.bodies.get(e.getKey());
                Carry c = e.getValue();
                if (body == null || !body.m_6084_() || body.m_9236_() != level) {
                    ci.remove();
                    continue;
                }
                c.along = Math.min(v.room, c.along + PhoenixRules.FLAMES_DRAG);
                c.angle += PhoenixRules.FLAMES_SPIN;
                double r = PhoenixRules.flamesRadius(c.along) * 0.5;
                Vec3 at = v.mouth.m_82549_(v.way.m_82490_(c.along)).m_82549_(v.u.m_82490_(Math.cos(c.angle) * r))
                    .m_82549_(v.v.m_82490_(Math.sin(c.angle) * r)).m_82520_(0.0, -body.m_20206_() * 0.5, 0.0);
                place(body, at, v.way.m_82490_(PhoenixRules.FLAMES_DRAG));
                if ((now - v.born) % PhoenixRules.FLAMES_EVERY == 0) {
                    capped(player, body, PhoenixRules.FLAMES_HURT, PhoenixRules.FLAMES_CAP, v.dealt, Vec3.f_82478_, null, PhoenixRules.FLAMES_FIRE);
                }
                if (c.along >= v.room || fading) {
                    letGo(v, body);
                    v.done.add(e.getKey());
                    ci.remove();
                }
            }
        }
    }

    /**
     * A vortex set off: its blasts one after another from its mouth to its end, each throwing whoever it reaches out of it, the last and
     * hardest at its end. Whether it is over.
     */
    static boolean blasts(ServerPlayer player, ServerLevel level, Vortex v, long now) {
        int many = PhoenixRules.flamesBlasts(v.length);
        while (v.blasts < many && now - v.lit >= (long) v.blasts * PhoenixRules.FLAMES_NEXT) {
            int k = v.blasts++;
            boolean last = k == many - 1;
            Vec3 at = v.mouth.m_82549_(v.way.m_82490_(PhoenixRules.flamesBlast(v.length, k)));
            double reach = PhoenixRules.FLAMES_BLAST * (last ? 1.25 : 1.0);
            ItoMoves.sound(player, at, ToriSounds.BURST, last ? 1.6F : 1.0F, last ? 0.85F : 1.0F + 0.06F * k);
            if (last) {
                ConquerorAura.exploded(player, level, at, reach); // the lightning out of its last blast
                com.hexhaki.fx.Impact.quake(level, at, 10.0, 0.4F, 6);
            }
            ShipStrikes.sphere(player, at, reach, PhoenixRules.FLAMES_BURST);
            for (LivingEntity body : met(player, at, reach + 1.0)) {
                Vec3 off = StyleCombat.middle(body).m_82546_(at);
                if (off.m_82553_() > reach + body.m_20205_() * 0.5) {
                    continue;
                }
                v.carried.remove(body.m_19879_());
                Vec3 side = off.m_82546_(v.way.m_82490_(off.m_82526_(v.way)));
                Vec3 out = (side.m_82556_() < 1.0E-4 ? Vec3.f_82478_ : side.m_82541_().m_82490_(0.5)).m_82549_(v.way.m_82490_(last ? 1.0 : 0.5));
                capped(player, body, PhoenixRules.FLAMES_BURST, PhoenixRules.FLAMES_CAP, v.dealt, out.m_82520_(0.0, 0.35, 0.0),
                    last ? Hit.Weight.HEAVY : Hit.Weight.MEDIUM, PhoenixRules.FLAMES_FIRE);
            }
        }
        if (v.blasts < many) {
            return false;
        }
        for (Integer id : v.carried.keySet()) {
            letGo(v, v.bodies.get(id));
        }
        return true;
    }

    /** A body carried by a hold set down at {@code at} (its feet) moving at {@code motion}, if there is room for it there. */
    static void place(LivingEntity body, Vec3 at, Vec3 motion) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return;
        }
        if (body.m_9236_().m_45756_(body, body.m_20191_().m_82386_(at.f_82479_ - body.m_20185_(), at.f_82480_ - body.m_20186_(),
            at.f_82481_ - body.m_20189_()))) {
            body.m_6021_(at.f_82479_, at.f_82480_, at.f_82481_);
        }
        body.m_20256_(motion);
        body.f_19864_ = true;
        body.f_19789_ = 0.0F;
    }

    /** A body let out of the vortex's end, flung on along it. */
    static void letGo(Vortex v, LivingEntity body) {
        if (body != null && body.m_6084_() && !com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            body.m_20256_(v.way.m_82490_(0.9).m_82520_(0.0, 0.35, 0.0));
            body.f_19864_ = true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ Majestic Kick (X half, V full)

    /** The foe the user points at for the kick (never a crewmate: a grab never mends), or null. */
    static LivingEntity target(ServerPlayer player) {
        Vec3[] end = new Vec3[1];
        Vec3 eye = player.m_146892_();
        double wall = ItoMoves.looked(player, PhoenixRules.KICK_RANGE).m_82554_(eye);
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : StyleCombat.line(player, PhoenixRules.KICK_RANGE, PhoenixRules.KICK_AIM,
            other -> FruitUtil.foe(player, other) && !CrewServer.mates(player, other), end)) {
            double d = StyleCombat.middle(body).m_82554_(eye);
            if (d < bestD && d <= wall + 1.0) {
                bestD = d;
                best = body;
            }
        }
        return best;
    }

    static void kick(ServerPlayer player, State s, long now, boolean full) {
        FruitMove move = full ? PhoenixKit.KICK_FULL : PhoenixKit.KICK;
        if (!open(player, move)) {
            return;
        }
        LivingEntity target = target(player);
        if (target == null) {
            Say.hint(player, Say.Look.FRUIT, "No target in range");
            return;
        }
        cool(player, move, full ? PhoenixRules.KICK_COOL_FULL : PhoenixRules.KICK_COOL);
        s.busyUntil = now + KickScene.OVER;
        boolean holding = lock(player, target, KickScene.HIT + 2);
        if (holding) {
            Pins.pin(target, now + KickScene.HIT + 2); // held in the kick's cutscene: no power of its own meanwhile
        }
        Kick k = new Kick(target, full, now, player.m_20182_(), holding);
        s.kick = k;
        ItoMoves.fx(player, KICK, target.m_19879_(), player.m_20182_(), Vec3.f_82478_, full ? 1 : 0, 0, 0, 0);
        if (!full) {
            ItoMoves.animate(player, "phoenix_majestic");
        }
        float deep = full ? 0.8F : 1.0F;
        // the wings beat to a stop, the leg catches and roars, the climb, the turn at its top, the fall, the foot on the body
        ItoMoves.sound(player, player.m_20182_(), ToriSounds.WING, 1.0F, deep);
        beat(player, k, KickScene.LIGHT, ToriSounds.CATCH, 1.1F, 0.95F * deep);
        beat(player, k, KickScene.LIGHT + 13, ToriSounds.CATCH, 0.8F, 0.75F * deep);
        beat(player, k, KickScene.RISE, ToriSounds.WING, 1.3F, 0.85F * deep);
        beat(player, k, KickScene.APEX + 4, ToriSounds.WING, 0.7F, 1.1F * deep);
        beat(player, k, KickScene.DIVE, ToriSounds.RUSH, 1.4F, 0.85F * deep);
        beat(player, k, KickScene.CONTACT, ToriSounds.HIT, 1.2F, 0.75F * deep);
    }

    /** One of the kick's sounds on its beat, heard from where the kicker is then; none once the kick is over. */
    private static void beat(ServerPlayer player, Kick k, int at, String sound, float loud, float pitch) {
        later(player, at, () -> {
            if (state(player).kick == k) {
                ItoMoves.sound(player, player.m_20182_(), sound, loud, pitch);
            }
        });
    }

    /**
     * Whether Majestic Kick's cutscene keeps {@code body} from everyone else's blows: its kicker, whose hands are not their own until its
     * end, and the one it holds, until the kick itself lands.
     */
    static boolean filmed(LivingEntity body) {
        for (Map.Entry<UUID, State> e : STATES.entrySet()) {
            Kick k = e.getValue().kick;
            if (k != null && (e.getKey().equals(body.m_20148_()) || k.holding && !k.landed && k.target == body)) {
                return true;
            }
        }
        return false;
    }

    /** {@code target} locked in place for the kick's cutscene: never a boss, a player only through the shared crowd control. */
    static boolean lock(ServerPlayer player, LivingEntity target, int ticks) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(target)) {
            return false;
        }
        return CrowdControl.allow(target, player, ticks);
    }

    static void kickTick(ServerPlayer player, State s, ServerLevel level, long now) {
        Kick k = s.kick;
        if (k == null) {
            return;
        }
        long t = now - k.start;
        LivingEntity target = k.target;
        boolean gone = !target.m_6084_() || target.m_9236_() != level;
        if (gone || t > KickScene.OVER) {
            if (k.holding && !k.landed) {
                Pins.unpin(target);
            }
            s.kick = null;
            if (gone && !k.landed) {
                // nobody left to kick: the move and its cutscene end here
                s.busyUntil = now;
                ItoMoves.fx(player, KICK, -1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
            }
            return;
        }
        int hitAt = KickScene.HIT;
        if (k.holding && t <= hitAt) {
            place(target, k.held, Vec3.f_82478_); // locked where it stood through the cutscene
        }
        Vec3 aim = StyleCombat.middle(target);
        Vec3 to = aim.m_82546_(k.from);
        Vec3 flat = new Vec3(to.f_82479_, 0.0, to.f_82481_);
        Vec3 way = flat.m_82556_() < 1.0E-6 ? StyleCombat.facing(player) : flat.m_82541_();
        // the kicker's own client carries it through the scene (client/phoenix/PhoenixFlight.drive): a push from here would only fight that;
        // the blow falls on its own tick
        player.f_19789_ = 0.0F;
        if (!k.landed && t >= hitAt) {
            k.landed = true;
            Pins.unpin(target);
            land(player, level, k, way);
        }
    }

    /** The gigantic talon kick: the blow, the throw through blocks (Thunder Bagua's), the burst of flame, the Conqueror's lightning. */
    static void land(ServerPlayer player, ServerLevel level, Kick k, Vec3 way) {
        LivingEntity body = k.target;
        Vec3 at = StyleCombat.middle(body).m_82549_(way.m_82490_(-body.m_20205_() * 0.5));
        float damage = k.full ? PhoenixRules.KICK_DAMAGE_FULL : PhoenixRules.KICK_DAMAGE;
        if (IronFist.armament(player)) {
            damage *= 1.15F;
        }
        ShipStrikes.sphere(player, at, 1.6, damage);
        ItoMoves.fx(player, KICK_HIT, ++seeds, at, way, k.full ? 1 : 0, 0, k.full ? 1.4 : 1.0, 0);
        ItoMoves.sound(player, at, ToriSounds.TALON, k.full ? 2.2F : 1.6F, k.full ? 0.85F : 1.0F);
        ConquerorAura.exploded(player, level, at, k.full ? 4.5 : 3.5); // the lightning out of the blow's burst
        com.hexhaki.fx.Impact.quake(level, at, k.full ? 14.0 : 10.0, k.full ? 0.6F : 0.45F, 6);
        body.f_19802_ = 0;
        if (!body.m_6469_(StyleCombat.of(player), damage)) {
            return;
        }
        body.m_20254_(k.full ? 6 : 4);
        double speed = com.hexhaki.piece.haki.ConquerorClashRules.THROW_SPEED * (k.full ? PhoenixRules.KICK_THROW_FULL : PhoenixRules.KICK_THROW);
        if (k.holding) {
            ConquerorClash.hurl(level, body, player, way.f_82479_ * speed, way.f_82481_ * speed, PhoenixRules.KICK_DOWN,
                where -> ItoMoves.fx(player, BURN, ++seeds, where, way, 0, 0, k.full ? 2.2 : 1.6, 0));
        } else {
            com.hexhaki.fx.Impact.hit(player, body, StyleCombat.spec(Hit.Weight.FINISHER, way.m_82490_(0.6)));
        }
    }

    // ------------------------------------------------------------------------------------------------------ M1: Flame Rush

    static void rush(ServerPlayer player, State s, long now) {
        cool(player, PhoenixKit.RUSH, PhoenixRules.RUSH_GAP);
        s.busyUntil = now + PhoenixRules.RUSH_TICKS + 2;
        s.rushFrom = now;
        s.rushWay = player.m_20154_().m_82541_();
        s.rushAt = player.m_20182_();
        s.rushStruck.clear();
        ItoMoves.fx(player, RUSH, 0, player.m_20182_(), s.rushWay, 0, 0, 0, PhoenixRules.RUSH_TICKS);
        clip(player, PhoenixRig.BEAT, 0.5, 0.95, ONCE);
        ItoMoves.sound(player, player.m_20182_(), ToriSounds.RUSH, 0.9F, 1.0F);
        ItoMoves.lightning(player, player.m_20182_().m_82520_(0.0, 1.0, 0.0));
    }

    /** The dash as the server sees it runs this much longer (ticks: the way to the client and back), and reaches this far ahead (blocks). */
    static final int RUSH_LATE = 4;
    static final double RUSH_AHEAD = 2.0;

    static void rushTick(ServerPlayer player, State s, long now) {
        if (s.rushFrom < 0) {
            return;
        }
        long t = now - s.rushFrom;
        if (t >= PhoenixRules.RUSH_TICKS + RUSH_LATE) {
            s.rushFrom = -1;
            return;
        }
        // the player's own client flies the dash (client/phoenix/PhoenixFlight.drive); what lies between where it was and where it is now,
        // and what its beak is about to reach, is struck
        Vec3 at = player.m_20182_();
        double chest = PhoenixRig.CHEST[1] / 16.0 * PhoenixRules.FULL_SCALE;
        Vec3 from = s.rushAt.m_82520_(0.0, chest, 0.0);
        Vec3 to = at.m_82520_(0.0, chest, 0.0).m_82549_(s.rushWay.m_82490_(RUSH_AHEAD));
        s.rushAt = at;
        ShipStrikes.line(player, from, to, PhoenixRules.RUSH_WIDTH * 0.6, PhoenixRules.RUSH_DAMAGE);
        for (LivingEntity body : along(player, from, to, PhoenixRules.RUSH_WIDTH)) {
            if (s.rushStruck.add(body.m_19879_()) && hit(player, body, PhoenixRules.RUSH_DAMAGE, s.rushWay.m_82490_(0.6).m_82520_(0.0, 0.2, 0.0),
                Hit.Weight.MEDIUM, PhoenixRules.RUSH_FIRE)) {
                burn(player, StyleCombat.middle(body), s.rushWay, 0.8);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ X held: the tornado

    static void twister(ServerPlayer player, State s, long now) {
        if (!open(player, PhoenixKit.TWISTER)) {
            return;
        }
        s.twisterFrom = now;
        s.twisterUp = -1;
        s.spun.clear();
        s.twisterDealt.clear();
        s.busyUntil = Long.MAX_VALUE;
        ItoMoves.fx(player, TWISTER, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
        clip(player, PhoenixRig.BEAT, 0.0, 1.4, LOOP);
        ItoMoves.sound(player, player.m_20182_(), ToriSounds.WING, 1.1F, 0.95F);
    }

    /** {@code body} taken up into the tornado to spiral round it: never a boss, a player only through the shared crowd control. */
    static boolean spin(ServerPlayer player, State s, LivingEntity body, Vec3 foot, int ticks) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body) || !CrowdControl.allow(body, player, ticks)) {
            return false;
        }
        Vec3 rel = body.m_20182_().m_82546_(foot);
        double out = Math.max(PhoenixRules.TWISTER_HOLD_OUT, Math.sqrt(rel.f_82479_ * rel.f_82479_ + rel.f_82481_ * rel.f_82481_));
        s.spun.put(body.m_19879_(), new Spin(body, Math.atan2(rel.f_82481_, rel.f_82479_), Math.max(0.0, rel.f_82480_), out));
        int stun = CrowdControl.hard(body, player, ticks);
        if (stun > 0) {
            Clashes.stagger(body, now(player), stun);
        }
        return true;
    }

    static void twisterTick(ServerPlayer player, State s, long now) {
        if (s.twisterFrom < 0) {
            return;
        }
        Vec3 foot = player.m_20182_();
        gust(player, s, foot);
        if (s.twisterUp < 0) {
            if (now - s.twisterFrom >= PhoenixRules.TWISTER_CHARGE) {
                s.twisterUp = now;
                ItoMoves.fx(player, TWISTER, 1, foot, Vec3.f_82478_, 0, 0, 0, PhoenixRules.TWISTER_MOST);
                ItoMoves.sound(player, foot, ToriSounds.VORTEX, 1.6F, 0.8F); // (its roar goes on on every client: client/phoenix/PhoenixFx)
                ItoMoves.lightning(player, foot.m_82520_(0.0, PhoenixRules.TWISTER_HEIGHT * 0.5, 0.0));
                ShipStrikes.ring(player, PhoenixRules.TWISTER_RADIUS, PhoenixRules.TWISTER_CAP * 0.5F);
            }
            return;
        }
        long up = now - s.twisterUp;
        if (up >= PhoenixRules.TWISTER_MOST) {
            endTwister(player, s, true);
            return;
        }
        // the phoenix hangs in the heart of its tornado, beating its wings, and carries it the way it looks: its own client moves it
        // (client/phoenix/PhoenixFlight.drive), a push from here would only fight that
        player.f_19789_ = 0.0F;
        int left = (int) (PhoenixRules.TWISTER_MOST - up);
        double grown = PhoenixRules.twisterShare(up, -1.0);
        for (LivingEntity body : met(player, foot.m_82520_(0.0, PhoenixRules.TWISTER_HEIGHT * 0.5, 0.0),
            PhoenixRules.TWISTER_RADIUS + PhoenixRules.TWISTER_HEIGHT * 0.5)) {
            if (s.twisterUp < 0) {
                return; // ended by the last blow
            }
            Vec3 rel = body.m_20182_().m_82546_(foot);
            double flat = Math.sqrt(rel.f_82479_ * rel.f_82479_ + rel.f_82481_ * rel.f_82481_);
            if (s.spun.containsKey(body.m_19879_()) || rel.f_82480_ < -1.5 || rel.f_82480_ > PhoenixRules.TWISTER_HEIGHT * grown
                || flat > PhoenixRules.twisterRadius(Math.max(0.0, rel.f_82480_)) * grown + body.m_20205_() * 0.5) {
                continue;
            }
            if (mend(player, body)) {
                continue;
            }
            if (!spin(player, s, body, foot, left) && up % PhoenixRules.TWISTER_EVERY == 0) {
                capped(player, body, PhoenixRules.TWISTER_HURT, PhoenixRules.TWISTER_CAP, s.twisterDealt, Vec3.f_82478_, null,
                    PhoenixRules.TWISTER_FIRE); // a boss is burnt where it stands
            }
        }
        // over a copy: a blow answered (thorns, a counter) can kill the phoenix, whose tornado then lets go of everyone in it
        for (Map.Entry<Integer, Spin> held : List.copyOf(s.spun.entrySet())) {
            if (s.twisterUp < 0) {
                return;
            }
            Spin sp = held.getValue();
            LivingEntity body = sp.body;
            if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
                s.spun.remove(held.getKey());
                continue;
            }
            sp.angle += PhoenixRules.TWISTER_SPIN;
            sp.height = Math.min(PhoenixRules.TWISTER_HEIGHT - 1.5, sp.height + PhoenixRules.TWISTER_RISE);
            sp.out += (PhoenixRules.twisterRadius(sp.height) * 0.8 - sp.out) * 0.15;
            Vec3 at = foot.m_82520_(Math.cos(sp.angle) * sp.out, sp.height, Math.sin(sp.angle) * sp.out);
            Vec3 tangent = new Vec3(-Math.sin(sp.angle), 0.0, Math.cos(sp.angle)).m_82490_(sp.out * PhoenixRules.TWISTER_SPIN);
            place(body, at, tangent.m_82520_(0.0, PhoenixRules.TWISTER_RISE, 0.0));
            if (up % PhoenixRules.TWISTER_EVERY == 0) {
                capped(player, body, PhoenixRules.TWISTER_HURT, PhoenixRules.TWISTER_CAP, s.twisterDealt, Vec3.f_82478_, null,
                    PhoenixRules.TWISTER_FIRE);
            }
        }
        if (up % 20 == 0) {
            ItoMoves.sound(player, foot, ToriSounds.WING, 0.9F, 0.9F + 0.05F * (up / 20 % 3));
            ItoMoves.lightning(player, foot.m_82520_(0.0, PhoenixRules.TWISTER_HEIGHT * 0.6, 0.0));
        }
    }

    /** The wind the wings draw in, from the first beat: whoever stands near drawn to the tornado's heart (never a crewmate or a boss). */
    static void gust(ServerPlayer player, State s, Vec3 foot) {
        Vec3 core = foot.m_82520_(0.0, 1.0, 0.0);
        for (LivingEntity body : met(player, core, PhoenixRules.TWISTER_WIND)) {
            double pull = PhoenixRules.twisterWind(Math.hypot(body.m_20185_() - foot.f_82479_, body.m_20189_() - foot.f_82481_));
            if (pull > 0.0 && !s.spun.containsKey(body.m_19879_()) && !CrewServer.mates(player, body)) {
                JikiMoves.drag(body, core, PhoenixRules.TWISTER_PULL * pull, 0.28);
            }
        }
    }

    /**
     * The tornado ended: let go or run out it bursts (its cooldown begun), those it held flung out of it and everybody near struck; only
     * dropped (the form lost), it falls apart.
     */
    static void endTwister(ServerPlayer player, State s, boolean cool) {
        boolean risen = s.twisterUp >= 0;
        double grown = risen ? PhoenixRules.twisterShare(now(player) - s.twisterUp, -1.0) : 0.0;
        Vec3 foot = player.m_20182_();
        List<Spin> held = List.copyOf(s.spun.values());
        Map<Integer, Float> dealt = new HashMap<>(s.twisterDealt);
        // over before its last blow: a blow answered can kill the phoenix, which ends it again
        s.spun.clear();
        s.twisterFrom = -1;
        s.twisterUp = -1;
        s.busyUntil = now(player) + 6;
        ItoMoves.fx(player, TWISTER, 2, foot, Vec3.f_82478_, 0, 0, cool ? grown : 0.0, 0);
        clip(player, null, 0, 0, ONCE);
        for (Spin sp : held) {
            if (sp.body.m_6084_() && !com.hexhaki.piece.boss.BossGuard.immovable(sp.body)) {
                Vec3 out = new Vec3(Math.cos(sp.angle), 0.0, Math.sin(sp.angle));
                sp.body.m_20256_(out.m_82490_(1.1).m_82520_(0.0, 0.45, 0.0));
                sp.body.f_19864_ = true;
            }
        }
        if (cool && grown > 0.2 && player.m_9236_() instanceof ServerLevel level) {
            burst(player, level, foot, grown, dealt);
        }
        if (cool) {
            if (risen) {
                cool(player, PhoenixKit.TWISTER, PhoenixRules.TWISTER_COOL);
            } else {
                MoveRests.brief(player, PhoenixKit.TWISTER, PhoenixRules.TWISTER_COOL_EARLY);
                com.hexhaki.fruit.FruitServer.sync(player);
            }
        }
    }

    /** The tornado bursting, {@code grown} of its size: a ring of fire thrown out round its foot, whoever it reaches struck and flung out. */
    static void burst(ServerPlayer player, ServerLevel level, Vec3 foot, double grown, Map<Integer, Float> dealt) {
        Vec3 heart = foot.m_82520_(0.0, 1.5, 0.0);
        double reach = PhoenixRules.TWISTER_BLAST * grown;
        ItoMoves.sound(player, heart, ToriSounds.BOOM, 2.0F, 1.1F);
        ConquerorAura.exploded(player, level, heart, reach * 0.7); // the lightning out of the burst
        com.hexhaki.fx.Impact.quake(level, heart, reach * 2.0, 0.5F, 7);
        ShipStrikes.sphere(player, heart, reach, PhoenixRules.TWISTER_BURST);
        for (LivingEntity body : met(player, heart, reach + PhoenixRules.TWISTER_HEIGHT)) {
            Vec3 off = body.m_20182_().m_82546_(foot);
            double flat = Math.hypot(off.f_82479_, off.f_82481_);
            if (flat > reach + body.m_20205_() * 0.5 || off.f_82480_ < -2.5 || off.f_82480_ > PhoenixRules.TWISTER_HEIGHT * grown) {
                continue;
            }
            Vec3 out = flat < 0.05 ? StyleCombat.facing(player) : new Vec3(off.f_82479_ / flat, 0.0, off.f_82481_ / flat);
            capped(player, body, PhoenixRules.TWISTER_BURST, PhoenixRules.TWISTER_CAP, dealt, out.m_82490_(1.1).m_82520_(0.0, 0.4, 0.0),
                Hit.Weight.HEAVY, PhoenixRules.TWISTER_FIRE);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C held: Morning Sun

    static void sun(ServerPlayer player, State s, long now) {
        if (!open(player, PhoenixKit.SUN)) {
            return;
        }
        s.sunFrom = now;
        s.sunLet = false;
        s.busyUntil = Long.MAX_VALUE;
        ItoMoves.fx(player, SUN, 1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
        clip(player, PhoenixRig.BEAK, 0.0, 0.7, HOLD);
        ItoMoves.sound(player, player.m_20182_(), ToriSounds.CATCH, 1.1F, 0.8F); // (the ball's own burning: client/phoenix/PhoenixFx)
    }

    /** Morning Sun let go: thrown from the beak along the look, as big as it was charged. */
    static void throwSun(ServerPlayer player, State s, long now) {
        double charge = PhoenixRules.sunCharge(now - s.sunFrom);
        s.sunFrom = -1;
        s.sunLet = false;
        s.busyUntil = now + 10;
        cool(player, PhoenixKit.SUN, PhoenixRules.SUN_COOL);
        Vec3 look = player.m_20154_().m_82541_();
        Vec3 beak = model(player, PhoenixRig.BEAK, 0.7, "head", PhoenixRig.BEAK_TIP, player.m_146892_().m_82549_(look.m_82490_(2.0)));
        Vec3 mouth = beak.m_82549_(look.m_82490_(PhoenixRules.sunAhead(PhoenixRules.sunBall(charge)))); // before the beak, as it is charged
        Vec3 near = wall((ServerLevel) player.m_9236_(), player, player.m_146892_(), mouth);
        if (near != null) {
            mouth = near.m_82546_(look.m_82490_(0.2)); // a wall right before the beak: it starts at the wall and bursts there
        }
        List<LivingEntity> close = along(player, player.m_146892_(), mouth, PhoenixRules.sunBall(charge) * 0.6);
        if (!close.isEmpty()) {
            mouth = StyleCombat.middle(close.get(0)); // a foe between the eyes and the ball is met first, never passed over
        }
        Vec3 v = look.m_82490_(PhoenixRules.SUN_SPEED);
        Sun sun = new Sun(++seeds, mouth, v, charge, now);
        s.suns.add(sun);
        int flight = (int) Math.ceil(PhoenixRules.SUN_RANGE / PhoenixRules.SUN_SPEED);
        ItoMoves.fx(player, SUN, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
        ItoMoves.fx(player, SUN_SHOT, sun.seed, mouth, v, 0, 0, charge, flight);
        clip(player, PhoenixRig.BEAK, 0.7, 1.4, ONCE);
        ItoMoves.sound(player, mouth, ToriSounds.SUN, 1.4F, 1.1F - 0.25F * (float) charge);
    }

    static void sunTick(ServerPlayer player, State s, ServerLevel level, long now) {
        if (s.sunFrom >= 0) {
            long held = now - s.sunFrom;
            if (held >= PhoenixRules.SUN_MOST || s.sunLet && held >= PhoenixRules.SUN_LEAST) {
                throwSun(player, s, now);
            }
        }
        for (Iterator<Sun> it = s.suns.iterator(); it.hasNext(); ) {
            Sun sun = it.next();
            Vec3 from = sun.at;
            Vec3 to = from.m_82549_(sun.velocity);
            double ball = PhoenixRules.sunBall(sun.charge);
            Vec3 end = null;
            List<LivingEntity> met = along(player, from, to, ball * 0.8);
            if (!met.isEmpty()) {
                end = StyleCombat.middle(met.get(0));
            }
            if (end == null) {
                end = ShipStrikes.hull(player, from, to, ball * 0.5);
            }
            if (end == null) {
                end = wall(level, player, from, to);
            }
            if (end == null && (now - sun.born + 1) * PhoenixRules.SUN_SPEED >= PhoenixRules.SUN_RANGE) {
                end = to;
            }
            if (end != null) {
                it.remove();
                boom(player, s, level, sun, end, now);
            } else {
                sun.at = to;
            }
        }
    }

    /** Morning Sun bursting at {@code at}: the explosion, the Conqueror's lightning out of it, the flames left on the floor under it. */
    static void boom(ServerPlayer player, State s, ServerLevel level, Sun sun, Vec3 at, long now) {
        double radius = PhoenixRules.sunBlast(sun.charge);
        float damage = PhoenixRules.sunDamage(sun.charge);
        ConquerorAura.exploded(player, level, at, radius);
        ShipStrikes.sphere(player, at, radius, damage);
        com.hexhaki.fx.Impact.quake(level, at, radius * 2.5, 0.4F + 0.3F * (float) sun.charge, 8);
        for (LivingEntity body : met(player, at, radius + 1.0)) {
            Vec3 middle = StyleCombat.middle(body);
            double d = middle.m_82554_(at);
            if (d > radius + body.m_20205_() * 0.5) {
                continue;
            }
            float share = (float) Math.max(0.35, 1.0 - d / (radius + 0.5));
            Vec3 away = middle.m_82546_(at);
            away = away.m_82556_() < 1.0E-6 ? sun.velocity.m_82541_() : away.m_82541_();
            hit(player, body, damage * share, away.m_82490_(1.2 * share).m_82520_(0.0, 0.45 * share, 0.0), Hit.Weight.HEAVY,
                4 + (int) Math.round(4 * sun.charge));
        }
        Vec3 floor = MaguMoves.ground(level, at, 0.5, PhoenixRules.POOL_DROP);
        double pool = floor == null ? 0.0 : PhoenixRules.poolRadius(radius);
        if (floor != null) {
            s.pools.add(new Pool(floor, pool, now));
        }
        ItoMoves.fx(player, SUN_BOOM, sun.seed, at, sun.velocity.m_82541_(), pool, floor == null ? 0.0 : at.f_82480_ - floor.f_82480_, radius,
            0);
        ItoMoves.sound(player, at, ToriSounds.BOOM, 2.5F + 1.5F * (float) sun.charge, 1.12F - 0.2F * (float) sun.charge);
        if (sun.charge > 0.5) {
            ItoMoves.later(player, 6, () -> ItoMoves.sound(player, at, ToriSounds.CRY, 2.0F, 1.0F)); // the phoenix that rises out of it
        }
    }

    static void pools(ServerPlayer player, State s, long now) {
        for (Iterator<Pool> it = s.pools.iterator(); it.hasNext(); ) {
            Pool p = it.next();
            long age = now - p.born;
            if (age > PhoenixRules.POOL_LIFE) {
                it.remove();
                continue;
            }
            if (age % PhoenixRules.POOL_EVERY != 0) {
                continue;
            }
            for (LivingEntity body : met(player, p.at, p.radius + 1.0)) {
                double dx = body.m_20185_() - p.at.f_82479_;
                double dz = body.m_20189_() - p.at.f_82481_;
                double floor = com.hexhaki.piece.suna.SandFloor.at(player.m_9236_(), body.m_20185_(), p.at.f_82480_ + 0.1, body.m_20189_(), 2, 4);
                if (Double.isNaN(floor) || Math.abs(body.m_20186_() - floor) > 1.2 || dx * dx + dz * dz > (p.radius + body.m_20205_() * 0.5) * (p.radius + body.m_20205_() * 0.5)) {
                    continue;
                }
                capped(player, body, PhoenixRules.POOL_HURT, PhoenixRules.POOL_CAP, p.dealt, Vec3.f_82478_, null, 2);
            }
        }
    }
}
