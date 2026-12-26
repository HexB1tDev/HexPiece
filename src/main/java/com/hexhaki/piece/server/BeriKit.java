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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.beri.BerryArt;
import com.hexhaki.piece.beri.BerrySounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.Iterator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * The Beri Beri no Mi (Berry-Berry Fruit, Common): the body comes apart into fifteen balls (beri/BodyBalls), each in the skin of the part it
 * is. Spherical Body (a blunt blow sinks in and a ball pops out of the other side; blades, points and Haki are not fooled), Body Separation
 * (Z: the balls float round the user and batter whoever comes close; Z again slams them back together), Scatter Dodge (X: apart, over the
 * ground in two bounces and together again, nothing but Haki landing on them meanwhile), Sphere Strike (C: both arms' balls shot out one
 * after another, from foe to foe and back). Every client draws and steps the balls itself (client/beri/BeriFx, kinds {@link #SPLIT_FX} to
 * {@link #BOUNCED}).
 */
public final class BeriKit extends FruitKit {
    public static final FruitMove BODY = new FruitMove("Spherical Body", "passive", 0, null,
        "Blunt blows sink into the body like into a cluster of berries and hurt less. Blades, arrows and Haki are not fooled.");
    public static final FruitMove SPLIT = new FruitMove("Body Separation", "[Z]", 0, "beri_split",
        "The body comes apart into balls for 8 seconds: blunt blows hurt far less, falls not at all, and whoever comes close is battered. [Z] again slams them"
            + " together and throws back everyone round.");
    public static final FruitMove SCATTER = new FruitMove("Scatter Dodge", "[X]", 0, "beri_scatter",
        "The body bursts into balls that bounce a few blocks the way it was moving (or back) and come together there. Only Haki can strike them on the"
            + " way, and they pelt whoever they pass.");
    public static final FruitMove STRIKE = new FruitMove("Sphere Strike", "[C]", 0, "beri_strike",
        "Both arms shoot out as six balls, one after another: each bounces from one foe to the next, then flies home.");
    public static final List<FruitMove> MOVES = List.of(BODY, SPLIT, SCATTER, STRIKE);

    /** What every client draws (S2CUoFx kinds 480 to 483 and 490 to 492): the body apart (user, ticks); called back early: JOIN (user, ticks until the clap). */
    public static final int SPLIT_FX = 480;
    public static final int JOIN = 481;
    /** Apart and together again elsewhere: user, x, y, z from, a to, ticks. */
    public static final int SCATTER_FX = 482;
    /** The arms held out, their balls about to go: user, ticks at most until the last is home. */
    public static final int VOLLEY = 483;
    /** One ball's way: id which of the six, user, x, y, z from, a how far it goes, bx its stage ({@link #OUT} to {@link #HOME}), ticks. */
    public static final int LEG = 490;
    /** A ball landing on somebody: x, y, z where, a its way, size. */
    public static final int KNOCK = 491;
    /** A blunt blow sunk in: user, a the blow's way (a ball pops out on the other side). */
    public static final int BOUNCED = 492;

    public static final int OUT = 0;
    public static final int ON = 1;
    public static final int HOME = 2;

    /** How much of a blunt blow is left: on the spherical body, apart. */
    public static final double BLUNT_KEPT = 0.75;
    public static final double SPLIT_KEPT = 0.4;
    public static final int SPLIT_TICKS = 160;
    /** The body draws itself in this long before it bursts; at the end the balls are heard coming together from this long before. */
    static final int DRAWN = 3;
    static final int GATHERING = 7;
    /** Apart: how often whoever is this close is battered, and how hard. */
    static final int BATTER_EVERY = 10;
    static final double BATTER_REACH = 1.7;
    public static final float BATTER_DAMAGE = 1.5F;
    /** Z again: from when, how long the balls rush in, how hard they clap. */
    public static final int CLAP_READY = 10;
    public static final int CLAP_TICKS = 4;
    public static final float CLAP_DAMAGE = 5.0F;
    public static final int SCATTER_TICKS = 6;
    static final double SCATTER_DISTANCE = 5.5;
    static final float PELT_DAMAGE = 2.5F;
    /** The arms' six balls: how far, how fast (blocks a tick), how far apart they go, how far each looks for the next foe, how many it strikes. */
    public static final int BALLS = 6;
    public static final double STRIKE_REACH = 14.0;
    public static final double STRIKE_SPEED = 1.6;
    static final int STRIKE_WAIT = 3;
    static final int STRIKE_EVERY = 2;
    static final double STRIKE_NEXT = 7.0;
    static final int STRIKE_MOST = 3;
    public static final float STRIKE_DAMAGE = 2.0F;
    public static final float NEXT_DAMAGE = 1.2F;
    /** The longest a volley can last. */
    public static final int VOLLEY_TICKS = 80;

    /** One of the arms' balls on its way: when it goes, where it is and is going, its stage, whom it struck last, how many so far. */
    static final class Shot {
        final int ball;
        int wait;
        Vec3 at;
        Vec3 to;
        int stage;
        int age;
        boolean stopped;
        int last = -1;
        int hits;

        Shot(int ball, int wait) {
            this.ball = ball;
            this.wait = wait;
        }
    }

    @Override
    public Fruit fruit() {
        return Fruit.BERI;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind != 0 || ability == SPLIT.slot() && again(player) || Lesser.busy(player)) {
            return;
        }
        if (ability == SPLIT.slot()) {
            split(player);
        } else if (ability == SCATTER.slot()) {
            scatter(player);
        } else if (ability == STRIKE.slot()) {
            strike(player);
        }
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, (float) bx, 0, 0, (float) size, ticks));
    }

    // ------------------------------------------------------------------------------------------------------ Z: Body Separation

    static void split(ServerPlayer player) {
        if (!Lesser.ready(player, SPLIT)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        s.splitSince = now;
        s.splitUntil = now + SPLIT_TICKS;
        s.safeUntil = Math.max(s.safeUntil, s.splitUntil + 10);
        player.m_7292_(new MobEffectInstance(MobEffects.f_19606_, SPLIT_TICKS, 0, false, false, true));
        player.m_7292_(new MobEffectInstance(MobEffects.f_19596_, SPLIT_TICKS, 0, false, false, false));
        player.m_7292_(new MobEffectInstance(MobEffects.f_19603_, SPLIT_TICKS, 1, false, false, false));
        Lesser.animate(player, "beri_split");
        fx(player, SPLIT_FX, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, SPLIT_TICKS);
        Lesser.cool(player, SPLIT, 400);
    }

    /** Z while the body is apart: every ball rushes back to its place, and they clap together ({@link #clap}). Asked before the move's rest. */
    static boolean again(ServerPlayer player) {
        Lesser.State s = Lesser.peek(player);
        long now = Lesser.now(player);
        if (s == null || now >= s.splitUntil || now - s.splitSince < CLAP_READY || s.clapAt >= 0) {
            return false;
        }
        s.clapAt = now + CLAP_TICKS;
        s.splitUntil = s.clapAt;
        s.busyUntil = Math.max(s.busyUntil, now + CLAP_TICKS + 5);
        player.m_21195_(MobEffects.f_19606_);
        player.m_21195_(MobEffects.f_19596_);
        player.m_21195_(MobEffects.f_19603_);
        Lesser.sound(player, player.m_20182_(), BerrySounds.JOIN, 1.0F, 1.0F);
        fx(player, JOIN, 0, player.m_20182_(), Vec3.f_82478_, 1, 0, CLAP_TICKS);
        return true;
    }

    /** All together at once: a clap of air throws back everybody round. */
    static void clap(ServerPlayer player) {
        Vec3 middle = StyleCombat.middle(player);
        Lesser.animate(player, "beri_clap");
        Lesser.sound(player, middle, BerrySounds.CLAP, 1.0F, 1.0F);
        for (LivingEntity body : PikaMoves.foes(player, middle, BerryArt.CLAP_REACH)) {
            Vec3 way = StyleCombat.middle(body).m_82546_(middle);
            double flat = Math.max(0.2, Math.hypot(way.f_82479_, way.f_82481_));
            Lesser.hit(player, body, CLAP_DAMAGE, new Vec3(way.f_82479_ / flat * 1.0, 0.45, way.f_82481_ / flat * 1.0), true);
        }
        ShipStrikes.sphere(player, middle, BerryArt.CLAP_REACH, CLAP_DAMAGE);
        ConquerorAura.exploded(player, (net.minecraft.server.level.ServerLevel) player.m_9236_(), middle, BerryArt.CLAP_REACH);
    }

    /** Whoever comes into the floating balls is knocked about by them. */
    static void batter(ServerPlayer player) {
        Vec3 middle = StyleCombat.middle(player);
        boolean heard = false;
        for (LivingEntity body : PikaMoves.foes(player, middle, BATTER_REACH)) {
            Vec3 at = StyleCombat.middle(body);
            Vec3 way = at.m_82546_(middle);
            double flat = Math.max(0.2, Math.hypot(way.f_82479_, way.f_82481_));
            Vec3 out = new Vec3(way.f_82479_ / flat, 0, way.f_82481_ / flat);
            if (Lesser.hit(player, body, BATTER_DAMAGE, out.m_82490_(0.45).m_82520_(0, 0.18, 0), false)) {
                fx(player, KNOCK, 0, at.m_82546_(out.m_82490_(0.3)), out, 0, 0.7, 0);
                if (!heard) {
                    Lesser.sound(player, at, BerrySounds.HIT, 0.7F, 1.15F);
                }
                heard = true;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Scatter Dodge

    static void scatter(ServerPlayer player) {
        if (!Lesser.ready(player, SCATTER)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        // the way the player is moving, or straight back
        Vec3 v = s.going;
        double going = Math.hypot(v.f_82479_, v.f_82481_);
        Vec3 way = going > 0.05 ? new Vec3(v.f_82479_ / going, 0, v.f_82481_ / going) : Lesser.flat(player).m_82490_(-1.0);
        Vec3 from = player.m_20182_();
        Vec3 to = path(player, way, SCATTER_DISTANCE);
        s.scatterAt = now + SCATTER_TICKS;
        s.scatterTo = to;
        s.scatterWay = way;
        s.busyUntil = now + SCATTER_TICKS + 2;
        s.safeUntil = Math.max(s.safeUntil, now + SCATTER_TICKS + 30);
        Lesser.animate(player, "beri_scatter");
        Lesser.sound(player, from, BerrySounds.SCATTER, 1.0F, 1.0F);
        fx(player, SCATTER_FX, 0, from, to, 0, 0, SCATTER_TICKS);
        Lesser.cool(player, SCATTER, 120);
    }

    /** How far the body can go along {@code way}: where it has room to stand, up a step where there is one. */
    static Vec3 path(ServerPlayer player, Vec3 way, double most) {
        AABB body = player.m_20191_().m_82400_(-0.02);
        Vec3 from = player.m_20182_();
        Vec3 to = from;
        int up = 0;
        for (double far = 0.5; far <= most; far += 0.5) {
            Vec3 by = way.m_82490_(far).m_82520_(0, up, 0);
            if (!player.m_9236_().m_45756_(player, body.m_82383_(by))) {
                by = by.m_82520_(0, 1, 0);
                if (++up > 2 || !player.m_9236_().m_45756_(player, body.m_82383_(by))) {
                    break;
                }
            }
            to = from.m_82549_(by);
        }
        return to;
    }

    /** Together again where the balls bounced to; whoever they went past is pelted. */
    static void gathered(ServerPlayer player, Lesser.State s) {
        s.scatterAt = -1;
        Vec3 from = player.m_20182_();
        Vec3 to = s.scatterTo;
        for (LivingEntity body : PikaMoves.crossed(player, from.m_82520_(0, 1.0, 0), to.m_82520_(0, 1.0, 0), 1.0)) {
            if (Lesser.hit(player, body, PELT_DAMAGE, s.scatterWay.m_82490_(0.5).m_82520_(0, 0.25, 0), false)) {
                fx(player, KNOCK, 0, StyleCombat.middle(body), s.scatterWay, 0, 0.9, 0);
                Lesser.sound(player, StyleCombat.middle(body), BerrySounds.HIT, 0.9F, 1.0F);
            }
        }
        player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
        Lesser.sound(player, to, BerrySounds.JOIN, 0.7F, 1.25F);
    }

    // ------------------------------------------------------------------------------------------------------ C: Sphere Strike

    static void strike(ServerPlayer player) {
        Lesser.State s = Lesser.state(player);
        if (!s.shots.isEmpty() || !Lesser.ready(player, STRIKE)) {
            return;
        }
        s.busyUntil = Lesser.now(player) + STRIKE_WAIT + BALLS * STRIKE_EVERY;
        // hands first, right and left in turn
        for (int k = 0; k < BALLS; k++) {
            s.shots.add(new Shot(k % 2 * 3 + 2 - k / 2, STRIKE_WAIT + k * STRIKE_EVERY));
        }
        Lesser.animate(player, "beri_strike");
        fx(player, VOLLEY, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, VOLLEY_TICKS);
        Lesser.cool(player, STRIKE, 160);
    }

    /** The shoulder ball {@code ball} (0 to 5) leaves from. */
    static Vec3 arm(ServerPlayer player, int ball) {
        Vec3 look = Lesser.flat(player);
        double side = ball < 3 ? 0.33 : -0.33;
        return player.m_20182_().m_82520_(-look.f_82481_ * side, 1.29, look.f_82479_ * side).m_82549_(player.m_20154_().m_82490_(0.5));
    }

    /** A tick of one ball: waiting its turn, out along the aim, from foe to foe, home. Returns whether it is back. */
    static boolean fly(ServerPlayer player, Shot b) {
        if (b.wait > 0) {
            if (--b.wait == 0) {
                b.at = arm(player, b.ball);
                Vec3 look = player.m_146892_().m_82549_(player.m_20154_().m_82490_(STRIKE_REACH));
                Vec3 wall = Lesser.wall(player, player.m_146892_(), look);
                b.stopped = wall != null;
                leg(player, b, wall != null ? wall : look, OUT);
                Lesser.sound(player, b.at, BerrySounds.SHOOT, 0.9F, 0.94F + 0.03F * b.ball);
            }
            return false;
        }
        b.age++;
        if (b.stage == HOME) {
            Vec3 way = arm(player, b.ball).m_82546_(b.at);
            double left = way.m_82553_();
            if (left <= STRIKE_SPEED || b.age > 40) {
                return true;
            }
            b.at = b.at.m_82549_(way.m_82490_(STRIKE_SPEED / left));
            return false;
        }
        Vec3 way = b.to.m_82546_(b.at);
        double left = way.m_82553_();
        Vec3 unit = left < 1.0E-4 ? player.m_20154_() : way.m_82490_(1.0 / left);
        Vec3 next = b.at.m_82549_(unit.m_82490_(Math.min(STRIKE_SPEED, left)));
        LivingEntity struck = null;
        double best = Double.MAX_VALUE;
        for (LivingEntity body : PikaMoves.crossed(player, b.at, next, 0.55)) {
            double far = StyleCombat.middle(body).m_82557_(b.at);
            if (body.m_19879_() != b.last && far < best) {
                best = far;
                struck = body;
            }
        }
        if (struck != null) {
            Vec3 at = StyleCombat.middle(struck);
            if (Lesser.hit(player, struck, b.hits == 0 ? STRIKE_DAMAGE : NEXT_DAMAGE, unit.m_82490_(0.35).m_82520_(0, 0.14, 0), false)) {
                Lesser.sound(player, at, BerrySounds.HIT, 1.0F, 1.0F + 0.12F * b.hits);
            }
            Vec3 face = at.m_82546_(unit.m_82490_(struck.m_20205_() * 0.5));
            fx(player, KNOCK, 0, face, unit, 0, 1.0, 0);
            b.at = face;
            b.last = struck.m_19879_();
            b.hits++;
            onward(player, b);
            return false;
        }
        b.at = next;
        if (left <= STRIKE_SPEED) {
            ShipStrikes.sphere(player, b.at, 0.9, STRIKE_DAMAGE);
            if (b.stopped) {
                Lesser.sound(player, b.at, BerrySounds.BOUNCE, 0.8F, 1.0F);
            }
            onward(player, b);
        }
        return false;
    }

    /** Off what it struck: to the nearest foe it has not just struck, or home. */
    static void onward(ServerPlayer player, Shot b) {
        LivingEntity near = null;
        double best = Double.MAX_VALUE;
        if (b.hits < STRIKE_MOST) {
            for (LivingEntity body : PikaMoves.foes(player, b.at, STRIKE_NEXT)) {
                Vec3 middle = StyleCombat.middle(body);
                double far = middle.m_82557_(b.at);
                if (body.m_19879_() != b.last && far < best && Lesser.wall(player, b.at, middle) == null) {
                    best = far;
                    near = body;
                }
            }
        }
        b.stopped = false;
        if (near == null) {
            leg(player, b, arm(player, b.ball), HOME);
        } else {
            Vec3 middle = StyleCombat.middle(near);
            Vec3 way = middle.m_82546_(b.at);
            leg(player, b, middle.m_82549_(way.m_82490_(0.6 / Math.max(0.6, way.m_82553_()))), ON);
        }
    }

    static void leg(ServerPlayer player, Shot b, Vec3 to, int stage) {
        b.to = to;
        b.stage = stage;
        b.age = 0;
        Vec3 way = to.m_82546_(b.at);
        fx(player, LEG, b.ball, b.at, way, stage, 0, Math.max(1, (int) Math.ceil(way.m_82553_() / STRIKE_SPEED)));
    }

    // ------------------------------------------------------------------------------------------------------ every tick

    /** A blunt blow sank into the balls: the one on the other side pops out (the passive's sign). */
    static void bounced(ServerPlayer player, net.minecraft.world.entity.Entity striker) {
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        if (now - s.bouncedAt < 4) {
            return;
        }
        s.bouncedAt = now;
        Vec3 way = striker != null ? player.m_20182_().m_82546_(striker.m_20182_()) : Lesser.flat(player).m_82490_(-1.0);
        double flat = Math.max(0.05, Math.hypot(way.f_82479_, way.f_82481_));
        fx(player, BOUNCED, 0, StyleCombat.middle(player), new Vec3(way.f_82479_ / flat, 0, way.f_82481_ / flat), 0, 0, 0);
        Lesser.sound(player, player.m_20182_(), BerrySounds.BOUNCE, 0.8F, 1.1F);
    }

    /** Whether the body is balls bouncing over the ground now: nothing but Haki strikes them. */
    static boolean scattered(Lesser.State s) {
        return s != null && s.scatterAt >= 0;
    }

    static void tick(ServerPlayer player, Lesser.State s, long now) {
        if (s.scatterAt >= 0 && now >= s.scatterAt) {
            gathered(player, s);
        }
        if (s.clapAt >= 0 && now >= s.clapAt) {
            s.clapAt = -1;
            clap(player);
        } else if (now < s.splitUntil && s.clapAt < 0 && (now - s.splitSince) % BATTER_EVERY == BATTER_EVERY - 1) {
            batter(player);
        }
        if (now == s.splitSince + DRAWN && now < s.splitUntil) {
            Lesser.sound(player, player.m_20182_(), BerrySounds.SPLIT, 1.0F, 1.0F);
        }
        if (now == s.splitUntil - GATHERING && s.clapAt < 0) {
            Lesser.sound(player, player.m_20182_(), BerrySounds.JOIN, 0.8F, 1.1F);
        }
        for (Iterator<Shot> it = s.shots.iterator(); it.hasNext();) {
            if (fly(player, it.next())) {
                it.remove();
            }
        }
    }

    /** How the user goes, from where they stand tick by tick: a player walks on their own client, the server's motion of them stays still. */
    static void follow(Lesser.State s, Vec3 at) {
        if (s.stood != null) {
            Vec3 step = at.m_82546_(s.stood);
            s.going = step.m_82556_() > 4.0 ? Vec3.f_82478_ : s.going.m_82490_(0.4).m_82549_(step.m_82490_(0.6)); // (a teleport is no step)
        }
        s.stood = at;
    }

    @Override
    public void tick(ServerPlayer player) {
        follow(Lesser.state(player), player.m_20182_());
        Lesser.tick(player);
    }

    @Override
    public void removed(ServerPlayer player) {
        Lesser.State s = Lesser.peek(player);
        if (s != null && Lesser.now(player) < s.splitUntil) {
            fx(player, JOIN, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, CLAP_TICKS); // the body whole again
        }
        Lesser.forget(player);
    }

    @Override
    public void reset() {
        Lesser.clear();
    }
}
