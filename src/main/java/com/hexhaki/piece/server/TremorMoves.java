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
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLock;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.yami.TremorBend;
import com.hexhaki.piece.yami.TremorClock;
import com.hexhaki.piece.yami.TremorScenes;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The darkness and the tremor in one body ({@link Tremor}): the right hand drags in, the left breaks. Black Quake on the use button (tapped a
 * jab, held a blow that grows for seven seconds, and at seven the whole air breaks, {@link Ruin}), Void Breaker on V ({@link Breaker}),
 * Earthrender on B ({@link Render}), Horizon Breaker on N ({@link Horizon}) and World's End on M ({@link End}). One of them at a time is under way ({@link Act}); the clients are told in
 * small messages (S2CUoFx 1140 to 1169, yami/TremorClock), which client/yami/TremorFx draws.
 */
final class TremorMoves {
    static final double JAB_DAMAGE = 9.0;
    static final double BLOW_DAMAGE = 14.0;
    static final double BLOW_MORE = 20.0;
    static final double RUIN_DAMAGE = 55.0;
    static final double VOID_DAMAGE = 18.0;
    static final double VOID_MORE = 14.0;
    static final double REND_DAMAGE = 20.0;
    static final double REND_MORE = 18.0;
    /** Horizon Breaker: taken out of the air, and landing ({@link TremorClock#lands} the harder the higher); and on whoever stands on the ground. */
    static final double TEAR_DAMAGE = 9.0;
    static final double TEAR_MORE = 7.0;
    static final double LAND_DAMAGE = 12.0;
    static final double LAND_MORE = 6.0;
    static final double JOLT_DAMAGE = 6.0;
    static final double JOLT_MORE = 9.0;
    /** How many of them leave a hole in the ground where they land. */
    private static final int HOLES = 5;
    static final double END_DAMAGE = 44.0;
    static final double END_MORE = 16.0;
    /** The use button's number among the keys a move is held with. */
    static final int USE = -2;
    private static final int ASKED = 200;
    /** How long the ground stays bent: after a tap, after a blow, and after the greatest of them (ticks). */
    private static final long BENT = 500L;
    private static final long BROKEN = 800L;
    private static final long RUINED = 1200L;

    private TremorMoves() {
    }

    /** A move of both powers under way in {@code player}'s hands. */
    abstract static class Act {
        final ServerPlayer player;
        final YamiMoves.State s;
        final ServerLevel level;
        final int key;
        final long born;
        boolean letGo;

        Act(ServerPlayer player, YamiMoves.State s, int key) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) player.m_9236_();
            this.key = key;
            this.born = this.level.m_46467_();
        }

        /** One tick of it, {@code age} ticks in; true when it is over. */
        abstract boolean tick(int age);

        /** Ended where it is, with nothing done: the sea, a stun, the powers off. */
        void drop() {
        }
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** Whether {@code move} is one of both powers, and not of the darkness alone. */
    static boolean owns(FruitMove move) {
        return move == YamiKit.BLACK_QUAKE || move == YamiKit.VOID_BREAKER || move == YamiKit.EARTHRENDER || move == YamiKit.HORIZON
            || move == YamiKit.WORLDS_END;
    }

    static void press(ServerPlayer player, YamiMoves.State s, FruitMove move, int key, long now) {
        if (s.act != null) {
            return;
        }
        LivingEntity caught = null;
        if (s.grip != null) { // somebody hangs from the right hand: what follows has them
            if (!s.grip.near || s.grip.kicking >= 0 || !MoveRests.ready(player, move)) {
                return;
            }
            caught = s.grip.bodies.get(0);
            s.grip.loose();
        }
        if (YamiMoves.busy(s, now) || !MoveRests.ready(player, move)) {
            return;
        }
        if (move == YamiKit.VOID_BREAKER || move == YamiKit.BLACK_QUAKE && caught != null) {
            LivingEntity body = caught != null ? caught : PikaMoves.aimed(player, TremorClock.BREAKS_FROM, 0.06);
            if (body == null) {
                strikeAir(player, s);
            } else {
                s.act = new Breaker(player, s, key, body, caught != null);
            }
        } else if (move == YamiKit.BLACK_QUAKE) {
            s.act = new Charge(player, s, key);
        } else if (move == YamiKit.EARTHRENDER) {
            s.act = new Render(player, s, key);
        } else if (move == YamiKit.HORIZON) {
            s.act = new Horizon(player, s, key);
        } else if (s.hoard.full()) {
            if (Lines.sky(player, TremorScenes.END_HIGH) < TremorScenes.END_LEAST) {
                Say.hint(player, Say.Look.EVENT, "World's End needs the open sky overhead");
                return;
            }
            s.act = new End(player, s, key);
        } else {
            Say.hint(player, Say.Look.EVENT, "The Hoard holds " + (int) s.hoard.held() + " of 100: swallow more to end the world");
        }
    }

    static void release(YamiMoves.State s, int key) {
        if (s.act != null && s.act.key == key) {
            s.act.letGo = true;
        }
    }

    static void tick(YamiMoves.State s, long now) {
        Act act = s.act;
        if (act != null && act.tick((int) (now - act.born)) && s.act == act) {
            s.act = null;
        }
        if (s.borne != null && s.borne.over(s, now)) {
            s.borne = null;
        }
    }

    /** Somebody borne down out of the sky after a scene up there: free to do anything on the way, and on their feet again at its end. */
    static final class Borne {
        private final ServerPlayer player;
        private final long until;

        Borne(ServerPlayer player) {
            this(player, "yami_quake_borne");
        }

        Borne(ServerPlayer player, String clip) {
            this.player = player;
            this.until = YamiMoves.now(player) + TremorClock.BORNE;
            player.m_7292_(new MobEffectInstance(MobEffects.f_19591_, TremorClock.BORNE, 0, false, false, false));
            YamiMoves.animate(player, clip);
        }

        boolean over(YamiMoves.State s, long now) {
            if (!this.player.m_6084_() || now > this.until || s.act != null || YamiMoves.busy(s, now)) {
                return true;
            }
            this.player.f_19789_ = 0.0F;
            if (!this.player.m_20096_() && !this.player.m_20069_()) {
                return false;
            }
            this.player.m_21195_(MobEffects.f_19591_);
            if (this.player.m_20096_()) {
                YamiMoves.animate(this.player, "yami_quake_land");
                Impact.quake((ServerLevel) this.player.m_9236_(), this.player.m_20182_(), 14.0, 0.35F, 8);
                YamiMoves.sound(this.player, this.player.m_20182_(), YamiSounds.QUAKE_TAP, 1.2F, 0.6F);
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ what they share

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, Vec3 b, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_, (float) a.f_82480_,
            (float) a.f_82481_, (float) b.f_82479_, (float) b.f_82480_, (float) b.f_82481_, (float) size, ticks));
    }

    private static void tell(ServerPlayer player, int kind) {
        fx(player, kind, 0, player.m_20182_(), Vec3.f_82478_, Vec3.f_82478_, 0.0, 0);
    }

    /** Whether {@code player} is up in the air: no ground, water or deck under them for more than a jump. */
    static boolean aloft(ServerPlayer player) {
        return !player.m_20096_() && !player.m_20069_() && !player.m_20159_() && !Decks.onShip(player)
            && player.m_9236_().m_45756_(player, player.m_20191_().m_82386_(0.0, -1.6, 0.0));
    }

    /** The ground a blow breaks: what {@code player} stands on. In the air, in the water and on a deck there is none, and nothing of it goes up. */
    private static Vec3 footing(ServerPlayer player) {
        return aloft(player) || player.m_20069_() || Decks.onShip(player) ? null : ItoMoves.ground((ServerLevel) player.m_9236_(), player.m_20182_(), 1.0, 2.0);
    }

    /** The ground before {@code player} broken by {@code blow}: seen by everyone, and bent for {@code back} ticks where the world's rules allow it (0: only seen). */
    private static void broken(ServerPlayer player, TremorBend.Blow blow, long back) {
        Vec3 ground = footing(player);
        if (ground != null) {
            broken(player, ground, blow, back);
        }
    }

    /** The same at {@code ground}, which the caller has found to be there. */
    private static void broken(ServerPlayer player, Vec3 ground, TremorBend.Blow blow, long back) {
        fx(player, TremorClock.REND, blow.seed(), ground, new Vec3(blow.dx(), 0.0, blow.dz()), new Vec3(blow.spread(), blow.deep(), blow.speed()), blow.reach(), 0);
        if (back > 0L) {
            GroundBend.begin(player, ground, blow, back);
        }
    }

    /** Whether a blow along {@code way} has the ground before it in its way: not one thrown up at the sky. */
    private static boolean low(Vec3 way) {
        return way.f_82480_ < 0.4;
    }

    /** {@code move} on the ground ("charge", "jab" ...), or as it is done in the air. */
    private static String clip(ServerPlayer player, String move) {
        return aloft(player) ? "yami_quake_sky_" + move : "yami_quake_" + move;
    }

    /** The blow: on the ground, in the air, or out of it down at somebody beneath. */
    private static String blowing(ServerPlayer player) {
        return aloft(player) && player.m_20154_().f_82480_ < -0.5 ? "yami_quake_sky_down" : clip(player, "blow");
    }

    /** Where the left fist meets the air. */
    private static Vec3 struckAt(ServerPlayer player, Vec3 way) {
        Vec3 eye = player.m_146892_().m_82520_(0.0, -0.15, 0.0);
        Vec3 at = eye.m_82549_(way.m_82490_(TremorClock.AHEAD));
        return PikaMoves.seen(player, eye, at) ? at : eye.m_82549_(way.m_82490_(0.9));
    }

    private static float worth(YamiMoves.State s, double damage) {
        return (float) (damage * Tremor.deep(s));
    }

    private static boolean strike(ServerPlayer player, YamiMoves.State s, LivingEntity body, double damage, Vec3 thrown, boolean heavy) {
        return YamiMoves.strike(player, body, worth(s, damage), thrown, heavy);
    }

    /**
     * A quake let go at {@code from} along the unit {@code way}: {@code reach} far, {@code wide} across at its end, {@code speed} blocks a tick,
     * and whoever it meets struck as it gets to them and thrown, off their feet with {@code down}.
     */
    private static void quake(ServerPlayer player, YamiMoves.State s, Vec3 from, Vec3 way, double reach, double wide, double speed, double damage, double knock, boolean down) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        ShipStrikes.cone(player, from, way, reach, Math.toDegrees(Math.atan2(wide, reach)), worth(s, damage));
        Set<Integer> done = new HashSet<>();
        for (LivingEntity body : PikaMoves.foes(player, from.m_82549_(way.m_82490_(reach * 0.5)), reach * 0.5 + wide)) {
            Vec3 rel = YamiMoves.middle(body).m_82546_(from);
            double along = rel.m_82526_(way);
            double off = rel.m_82546_(way.m_82490_(along)).m_82553_();
            double room = 1.2 + (wide - 1.2) * Math.max(0.0, Math.min(1.0, along / reach)) + body.m_20205_() * 0.5;
            if (along < -0.8 || along > reach + body.m_20205_() * 0.5 || off > room || !done.add(body.m_19879_())) {
                continue;
            }
            Tremor.seal(player, body);
            double share = 1.0 - 0.35 * Math.max(0.0, along) / reach;
            Vec3 out = way.m_82549_(rel.m_82546_(way.m_82490_(along)).m_82490_(0.25 / Math.max(1.0, off)));
            Vec3 thrown = out.m_82490_(knock).m_82520_(0.0, 0.25 + 0.16 * knock, 0.0);
            YamiMoves.later(player, (int) (Math.max(0.0, along) / speed), () -> {
                if (body.m_6084_() && body.m_9236_() == level && strike(player, s, body, damage * share, thrown, knock > 1.5) && down && body.m_6084_()) {
                    Knockdowns.knocked(body, thrown);
                }
            });
        }
    }

    /** The ground and walls torn where the blow meets them, if the world's rules allow it. */
    private static void torn(ServerPlayer player, Vec3 at, double radius) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        if (YamiHole.terrain(level)) {
            Craters.open(level, player, at, radius);
        }
    }

    /** {@code player} can hardly walk as they gather it. */
    private static void slowed(ServerPlayer player, int how) {
        player.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 5, how, false, false, false));
    }

    /** Out of their senses for now: no step, no blow, no key. */
    private static void stunned(LivingEntity body, long now) {
        Pins.pin(body, now + 3);
        if (now % 8 == 0) {
            Clashes.stagger(body, now, 12);
        }
        if (body instanceof ServerPlayer held) {
            held.m_5810_();
            PieceNetwork.sendTo(held, new S2CLock(-4));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the use button: Black Quake

    /** The quake gathering on the left fist, until it is let go; held until it is full, it is {@link Ruin}. */
    static final class Charge extends Act {
        /** Whether they hang in the air with it, and since when that has been so. */
        private boolean up;
        private int turned;
        /** From how far on it can hardly be held. */
        private static final double SHAKES = 0.6;

        Charge(ServerPlayer player, YamiMoves.State s, int key) {
            super(player, s, key);
            this.up = aloft(player);
            YamiMoves.animate(player, clip(player, "charge"));
            fx(player, TremorClock.CHARGE, YamiMoves.seed(), player.m_20182_(), Vec3.f_82478_, Vec3.f_82478_, 0.0, TremorClock.FULL);
        }

        @Override
        boolean tick(int age) {
            if (this.letGo) {
                if (age < YamiClock.TAP) {
                    jab(this.player, this.s);
                } else {
                    blow(this.player, this.s, TremorClock.charge(age));
                }
                return true;
            }
            if (age >= TremorClock.FULL) {
                tell(this.player, TremorClock.CHARGE_OFF);
                this.s.act = new Ruin(this.player, this.s, this.key);
                return false;
            }
            double charge = TremorClock.charge(age);
            if (age - this.turned >= 4 && aloft(this.player) != this.up) { // off the ground with it, or back on it
                this.up = !this.up;
                this.turned = age;
                YamiMoves.animate(this.player, this.up ? "yami_quake_sky_charge" : "yami_quake_brace");
            }
            if (this.up) {
                this.player.f_19789_ = 0.0F;
            }
            if (age == YamiClock.TAP) {
                ConquerorAura.mixed(this.player, MeraMoves.leftHand(this.player), 1.2, 4, -1.0);
            }
            if (age >= YamiClock.TAP) {
                slowed(this.player, 1 + (int) (2.5 * charge));
                if ((age - YamiClock.TAP) % YamiSounds.GATHERS == 0) {
                    YamiMoves.sound(this.player, MeraMoves.leftHand(this.player), YamiSounds.QUAKE_GATHER, (float) (0.9 + 1.3 * charge), (float) (0.8 + 0.5 * charge));
                    Impact.quake(this.level, this.player.m_20182_(), 10.0 + 14.0 * charge, (float) (0.10 + 0.35 * charge), YamiSounds.GATHERS);
                }
                if (age % 30 == 0) {
                    ConquerorAura.mixed(this.player, MeraMoves.leftHand(this.player), 1.0 + charge, 3 + (int) (4 * charge), -1.0);
                }
                if (charge > SHAKES && age % 14 == 0) {
                    this.strains((charge - SHAKES) / (1.0 - SHAKES), age);
                }
            }
            return false;
        }

        /** Nearly full ({@code k} 0 to 1 of the last of it) it can hardly be held: everything about them shakes, the ground jumps round their feet, and lightning goes into it. */
        private void strains(double k, int age) {
            Impact.quake(this.level, this.player.m_20182_(), 22.0 + 14.0 * k, (float) (0.5 + 0.6 * k), 12);
            YamiMoves.sound(this.player, MeraMoves.leftHand(this.player), YamiSounds.QUAKE_STRAIN, (float) (1.4 + 1.2 * k), (float) (0.8 - 0.15 * k));
            broken(this.player, TremorClock.shaken(k, YamiMoves.seed()), 0L);
            double turn = age * 2.4;
            for (int i = 0; i < 2; i++) {
                double out = 2.2 + 1.6 * k;
                ConquerorAura.mixed(this.player, this.player.m_20182_().m_82520_(Math.cos(turn + i * 2.6) * out, 0.3, Math.sin(turn + i * 2.6) * out), 2.0 + 1.6 * k, 4 + (int) (3.0 * k), -0.6);
            }
        }

        @Override
        void drop() {
            tell(this.player, TremorClock.CHARGE_OFF);
            YamiMoves.missed(this.player, YamiKit.BLACK_QUAKE, 20);
        }
    }

    /** Tapped: a left straight that cracks the air before it. */
    private static void jab(ServerPlayer player, YamiMoves.State s) {
        YamiMoves.missed(player, YamiKit.BLACK_QUAKE, 13);
        s.busyUntil = YamiMoves.now(player) + 7;
        YamiMoves.animate(player, clip(player, "jab"));
        YamiMoves.later(player, TremorClock.HITS, () -> {
            tell(player, TremorClock.CHARGE_OFF);
            Vec3 way = player.m_20154_();
            Vec3 at = struckAt(player, way);
            fx(player, TremorClock.SHATTER, YamiMoves.seed(), at, way, Vec3.f_82478_, TremorClock.JAB_SIZE, 1);
            fx(player, TremorClock.SHOCK, YamiMoves.seed(), at, way, new Vec3(TremorClock.SPEED, 2.4, 0.0), TremorClock.JAB_REACH, 1);
            quake(player, s, at.m_82546_(way.m_82490_(0.8)), way, TremorClock.JAB_REACH, 2.4, TremorClock.SPEED, JAB_DAMAGE, 1.7, false);
            if (low(way)) {
                broken(player, TremorClock.jabbed(way.f_82479_, way.f_82481_, YamiMoves.seed()), BENT);
            }
            YamiMoves.sound(player, at, YamiSounds.QUAKE_TAP, 1.5F, 1.0F);
            Impact.quake((ServerLevel) player.m_9236_(), at, 18.0, 0.5F, 8);
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, 2.0);
        });
    }

    /** Let go after {@code charge} 0 to 1 of the whole: the air before the fist stands cracked for a moment, and bursts. */
    private static void blow(ServerPlayer player, YamiMoves.State s, double charge) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        MoveRests.start(player, YamiKit.BLACK_QUAKE, 50 + (int) (90 * charge));
        FruitServer.sync(player);
        s.busyUntil = YamiMoves.now(player) + 14;
        YamiMoves.animate(player, blowing(player));
        YamiMoves.later(player, TremorClock.HITS, () -> {
            tell(player, TremorClock.CHARGE_OFF);
            Vec3 way = player.m_20154_();
            Vec3 at = struckAt(player, way);
            double size = TremorClock.size(charge);
            double reach = TremorClock.reach(charge);
            fx(player, TremorClock.SHATTER, YamiMoves.seed(), at, way, Vec3.f_82478_, size, TremorClock.HOLDS);
            fx(player, TremorClock.SHOCK, YamiMoves.seed(), at, way, new Vec3(TremorClock.SPEED, TremorClock.wide(charge), 0.0), reach, TremorClock.HOLDS);
            YamiMoves.sound(player, at, YamiSounds.QUAKE_CRACK, (float) (1.4 + charge), (float) (1.15 - 0.2 * charge));
            ConquerorAura.exploded(player, level, at, 2.4 + 3.0 * charge);
            Impact.quake(level, at, 20.0, 0.4F, TremorClock.HOLDS);
            YamiMoves.later(player, TremorClock.HOLDS, () -> {
                quake(player, s, at.m_82546_(way.m_82490_(1.2)), way, reach, TremorClock.wide(charge), TremorClock.SPEED, BLOW_DAMAGE + BLOW_MORE * charge, 2.4 + 2.2 * charge, charge > 0.3);
                YamiMoves.sound(player, at, YamiSounds.QUAKE_BLOW, (float) (1.8 + 1.4 * charge), (float) (1.1 - 0.2 * charge));
                Impact.quake(level, at, 24.0 + 20.0 * charge, (float) (0.7 + 0.7 * charge), 10 + (int) (8 * charge));
                if (low(way)) {
                    broken(player, TremorClock.struck(way.f_82479_, way.f_82481_, charge, YamiMoves.seed()), BROKEN);
                }
                Vec3 wall = Lines.met(player, at, way, reach);
                if (wall != null) {
                    torn(player, wall, 1.8 + 3.6 * charge);
                }
            });
        });
    }

    /** C with nobody there to take: the air itself has it. */
    private static void strikeAir(ServerPlayer player, YamiMoves.State s) {
        MoveRests.brief(player, YamiKit.VOID_BREAKER, 60);
        FruitServer.sync(player);
        blowLight(player, s);
    }

    private static void blowLight(ServerPlayer player, YamiMoves.State s) {
        s.busyUntil = YamiMoves.now(player) + 12;
        YamiMoves.animate(player, blowing(player));
        YamiMoves.later(player, TremorClock.HITS, () -> {
            Vec3 way = player.m_20154_();
            Vec3 at = struckAt(player, way);
            fx(player, TremorClock.SHATTER, YamiMoves.seed(), at, way, Vec3.f_82478_, 2.7, 2);
            fx(player, TremorClock.SHOCK, YamiMoves.seed(), at, way, new Vec3(TremorClock.SPEED, 3.2, 0.0), 14.0, 2);
            quake(player, s, at.m_82546_(way.m_82490_(1.0)), way, 14.0, 3.2, TremorClock.SPEED, 12.0, 2.2, false);
            if (low(way)) {
                broken(player, TremorClock.struck(way.f_82479_, way.f_82481_, 0.0, YamiMoves.seed()), BENT);
            }
            YamiMoves.sound(player, at, YamiSounds.QUAKE_BLOW, 1.6F, 1.15F);
            Impact.quake((ServerLevel) player.m_9236_(), at, 20.0, 0.6F, 9);
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, 2.7);
        });
    }

    /**
     * The whole seven seconds of it ({@link TremorScenes}' full charge): the eater cannot be touched as it goes, whoever stands before them
     * cannot move, the air is cracked from the ground to the sky, and then it breaks, {@link TremorScenes#RUIN_REACH} blocks of it.
     */
    static final class Ruin extends Act {
        final Vec3 at;
        final Vec3 way;
        final Vec3 hit;
        /** Whether they hang in the air for it. */
        final boolean up;
        final List<LivingEntity> before = new ArrayList<>();

        Ruin(ServerPlayer player, YamiMoves.State s, int key) {
            super(player, s, key);
            this.at = player.m_20182_();
            this.way = Tremor.level(player, 0.42);
            this.hit = this.at.m_82520_(0.0, 1.35 + 0.85 * (1.0 - Math.abs(this.way.f_82480_)), 0.0).m_82549_(this.way.m_82490_(2.0));
            MoveRests.start(player, YamiKit.BLACK_QUAKE, ASKED);
            FruitServer.sync(player);
            TremorGuard.hold(player, TremorScenes.RUIN_OVER, false);
            player.m_20095_();
            this.up = aloft(player);
            YamiMoves.animate(player, clip(player, "ruin"));
            fx(player, TremorClock.RUIN, YamiMoves.seed(), this.at, this.way, this.hit.m_82546_(this.at), 0.0, 0);
            for (LivingEntity body : PikaMoves.foes(player, this.at.m_82549_(this.way.m_82490_(17.0)), 20.0)) {
                Vec3 rel = YamiMoves.middle(body).m_82546_(this.hit);
                double far = rel.m_82553_();
                if (this.before.size() < 8 && far <= 34.0 && rel.m_82526_(this.way) > 0.72 * far && !BossGuard.immovable(body) && !CrewServer.mates(player, body)
                    && CrowdControl.allow(body, player, TremorScenes.BREAK)) {
                    this.before.add(body);
                    fx(player, TremorClock.RUIN_IN, body.m_19879_(), body.m_20182_(), this.way, Vec3.f_82478_, 0.0, TremorScenes.RUIN_OVER);
                }
            }
            YamiMoves.sound(player, MeraMoves.leftHand(player), YamiSounds.QUAKE_PRESS, 2.4F, 1.0F);
            Impact.quake(this.level, this.at, 30.0, 0.35F, TremorScenes.PUNCH);
        }

        @Override
        boolean tick(int age) {
            if (!this.player.m_6084_() || this.player.m_9236_() != this.level) {
                this.over();
                return true;
            }
            long now = this.born + age;
            if (age < TremorScenes.BREAK + 8) {
                TremorGuard.still(this.player);
                if (this.player.m_20182_().m_82557_(this.at) > 0.5 && !Decks.onShip(this.player)) {
                    this.player.m_6021_(this.at.f_82479_, this.at.f_82480_, this.at.f_82481_);
                }
            }
            if (age < TremorScenes.BREAK) {
                for (LivingEntity body : this.before) {
                    if (body.m_6084_() && body.m_9236_() == this.level) {
                        stunned(body, now);
                        body.m_20256_(new Vec3(0.0, Math.min(0.0, body.m_20184_().f_82480_), 0.0));
                    }
                }
            }
            if (age == TremorScenes.PUNCH) {
                YamiMoves.sound(this.player, this.hit, YamiSounds.QUAKE_CRACK, 4.0F, 0.75F);
                Impact.quake(this.level, this.hit, 60.0, 1.2F, 5);
                ConquerorAura.exploded(this.player, this.level, this.hit, 7.0);
            } else if (age == TremorScenes.BREAK) {
                this.breaks();
            } else if (age == TremorScenes.BREAK + TremorScenes.AFTER[0] || age == TremorScenes.BREAK + TremorScenes.AFTER[1]) { // the ground heaves again
                Vec3 on = this.at.m_82549_(this.way.m_82490_(1.1 * (age - TremorScenes.BREAK)));
                Impact.quake(this.level, on, 70.0, 1.6F, 16);
                YamiMoves.sound(this.player, on, YamiSounds.QUAKE_TAP, 4.0F, 0.55F);
                ConquerorAura.exploded(this.player, this.level, on.m_82520_(0.0, 1.5, 0.0), 7.0);
            }
            if (age >= TremorScenes.RUIN_OVER) {
                this.over();
                if (this.up && aloft(this.player)) {
                    this.s.borne = new Borne(this.player);
                }
                return true;
            }
            return false;
        }

        private void breaks() {
            for (LivingEntity body : this.before) {
                Pins.unpin(body);
            }
            YamiMoves.sound(this.player, this.hit, YamiSounds.QUAKE_RUIN, 6.0F, 1.0F);
            Impact.quake(this.level, this.hit, 100.0, 2.4F, 40);
            ConquerorAura.exploded(this.player, this.level, this.hit.m_82549_(this.way.m_82490_(8.0)), 11.0);
            quake(this.player, this.s, this.hit, this.way, TremorScenes.RUIN_REACH, TremorScenes.RUIN_WIDE * 0.8, TremorScenes.RUIN_SPEED, RUIN_DAMAGE, 5.4, true);
            broken(this.player, TremorClock.ruined(this.way.f_82479_, this.way.f_82481_, YamiMoves.seed()), RUINED);
            double over = footing(this.player) == null ? 0.0 : 3.4; // (the ground under it goes its own way)
            for (int i = 0; i < 5; i++) { // what stands on the blow's own line goes with it
                double far = 7.0 + 12.0 * i;
                Vec3 on = this.hit.m_82549_(this.way.m_82490_(far)).m_82520_(0.0, over, 0.0);
                YamiMoves.later(this.player, (int) (far / TremorScenes.RUIN_SPEED), () -> {
                    if (this.player.m_9236_() == this.level) {
                        torn(this.player, on, 5.2);
                        YamiMoves.sound(this.player, on, YamiSounds.QUAKE_TAP, 2.6F, 0.7F);
                    }
                });
            }
        }

        private void over() {
            TremorGuard.free(this.player);
            for (LivingEntity body : this.before) {
                Pins.unpin(body);
            }
            tell(this.player, TremorClock.RUIN_OFF);
        }

        @Override
        void drop() {
            this.over();
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Void Breaker

    /**
     * The dark hand drags somebody in and closes on their throat, the quake grows on the left fist drawn back for them, the harder the longer it
     * is held; let go, it goes into them, the air cracks out through their back, and they fly through whatever is behind them. Who cannot be
     * moved has it where they stand.
     */
    static final class Breaker extends Act {
        final LivingEntity body;
        final boolean moved;
        int there = -1;

        /** {@code caught}: out of the right hand's grip, which has climbed the ladder of hard controls already. */
        Breaker(ServerPlayer player, YamiMoves.State s, int key, LivingEntity body, boolean caught) {
            super(player, s, key);
            this.body = body;
            this.moved = YamiMoves.holdable(player, body) && (caught || CrowdControl.allow(body, player, TremorClock.BREAK_FULL));
            YamiMoves.cool(player, YamiKit.VOID_BREAKER);
            Tremor.seal(player, body);
            YamiMoves.animate(player, "yami_quake_haul");
            fx(player, TremorClock.HAUL, body.m_19879_(), YamiMoves.middle(body), Vec3.f_82478_, Vec3.f_82478_, 0.0, TremorClock.BREAK_FULL);
            YamiMoves.sound(player, YamiMoves.palm(player), YamiSounds.REACH, 1.3F, 0.9F);
            YamiMoves.feed(player, com.hexhaki.piece.yami.Hoard.BODY);
        }

        /** Where their feet are as they hang from the hand. */
        private Vec3 place(int age) {
            return YamiMoves.hangs(this.player, this.body, YamiClock.neck(this.there < 0 ? 0.0 : age - this.there));
        }

        @Override
        boolean tick(int age) {
            long now = this.born + age;
            if (!this.body.m_6084_() || this.body.m_9236_() != this.level || !this.player.m_6084_()) {
                this.drop();
                return true;
            }
            if (this.moved) {
                Vec3 to = this.place(age).m_82546_(this.body.m_20182_());
                double off = to.m_82553_();
                boolean here = off <= TremorClock.DRAG;
                PhoenixMoves.place(this.body, here ? this.place(age) : this.body.m_20182_().m_82549_(to.m_82490_(TremorClock.DRAG / off)), here ? Vec3.f_82478_ : to.m_82490_(0.6 / off));
                stunned(this.body, now);
                if (this.there < 0 && (here || age > 20)) {
                    this.arrive(age);
                }
            } else if (this.there < 0) {
                this.arrive(age);
            }
            slowed(this.player, 2);
            if (this.there < 0) {
                return false;
            }
            int held = age - this.there;
            if (held % 8 == 4) {
                YamiMoves.sound(this.player, MeraMoves.leftHand(this.player), YamiSounds.QUAKE_STRAIN, 1.1F, (float) Math.min(1.4, 0.85 + 0.02 * held));
                Impact.quake(this.level, this.player.m_20182_(), 14.0, 0.25F, 7);
            }
            if (held >= 5 && this.letGo || held >= TremorClock.BREAK_MOST) {
                this.burst(Math.min(1.0, held / (double) TremorClock.BREAK_FULL));
                return true;
            }
            return false;
        }

        private void arrive(int age) {
            this.there = age;
            YamiMoves.sound(this.player, MeraMoves.leftHand(this.player), YamiSounds.QUAKE_GATHER, 1.6F, 0.9F);
            if (this.moved) {
                YamiMoves.sound(this.player, YamiMoves.palm(this.player), YamiSounds.CATCH, 1.3F, 1.0F);
                YamiMoves.fx(this.player, YamiClock.NECKED, this.body.m_19879_(), this.body.m_20182_(), Vec3.f_82478_, 1.0, TremorClock.BREAK_MOST + 20);
                if (this.body instanceof ServerPlayer held) {
                    YamiMoves.animate(held, "yami_choked");
                }
            }
            ConquerorAura.mixed(this.player, MeraMoves.leftHand(this.player), 1.2, 4, -1.0);
        }

        /** The hand is off them, and the quake off the fist. */
        private void loose() {
            Pins.unpin(this.body);
            tell(this.player, TremorClock.HAUL_OFF);
            if (this.moved) {
                YamiMoves.fx(this.player, YamiClock.LOOSE, this.body.m_19879_(), YamiMoves.middle(this.body), Vec3.f_82478_, 0.0, 0);
            }
        }

        private void burst(double charge) {
            this.s.busyUntil = YamiMoves.now(this.player) + 12;
            YamiMoves.animate(this.player, blowing(this.player));
            long until = this.level.m_46467_() + TremorClock.HITS + 2;
            if (this.moved) {
                Pins.pin(this.body, until);
            }
            YamiMoves.later(this.player, TremorClock.HITS, () -> {
                this.loose();
                if (!this.body.m_6084_() || this.body.m_9236_() != this.level) {
                    return;
                }
                Vec3 chest = YamiMoves.middle(this.body);
                Vec3 look = this.player.m_20154_();
                Vec3 way = new Vec3(look.f_82479_, Math.max(-0.35, Math.min(0.7, look.f_82480_ + 0.12)), look.f_82481_).m_82541_();
                fx(this.player, TremorClock.SHATTER, YamiMoves.seed(), chest.m_82549_(way.m_82490_(0.6)), way, Vec3.f_82478_, 2.6 + 1.4 * charge, 2);
                fx(this.player, TremorClock.SHOCK, YamiMoves.seed(), chest.m_82549_(way.m_82490_(0.8)), way, new Vec3(TremorClock.SPEED, 3.6, 0.0), 12.0 + 8.0 * charge, 2);
                YamiMoves.sound(this.player, chest, YamiSounds.QUAKE_BREAK, (float) (2.0 + charge), 1.0F);
                Impact.quake(this.level, chest, 28.0, (float) (0.9 + 0.4 * charge), 13);
                ConquerorAura.exploded(this.player, this.level, chest, 3.2);
                double damage = VOID_DAMAGE + VOID_MORE * charge;
                strike(this.player, this.s, this.body, damage, null, true);
                for (LivingEntity other : PikaMoves.foes(this.player, chest.m_82549_(way.m_82490_(5.0)), 5.0)) { // and whoever stood behind them
                    if (other != this.body) {
                        Vec3 thrown = way.m_82490_(1.9).m_82520_(0.0, 0.4, 0.0);
                        if (strike(this.player, this.s, other, damage * 0.5, thrown, true) && other.m_6084_()) {
                            Knockdowns.knocked(other, thrown);
                        }
                    }
                }
                if (this.body.m_6084_() && this.moved) {
                    Vec3 off = way.m_82490_(TremorClock.THROWN);
                    Knockdowns.knocked(this.body, off, 0, true);
                    PikaMoves.Launch launch = new PikaMoves.Launch(this.level, this.player, this.body, way, TremorClock.THROWN);
                    launch.straight = 7;
                    launch.tumbling = true;
                    launch.stopped = (by, at) -> {
                        fx(by, TremorClock.SHATTER, YamiMoves.seed(), at, way.m_82490_(-1.0), Vec3.f_82478_, 2.6, 1);
                        YamiMoves.burst(by, at, way.m_82490_(-1.0), 3.2, YamiMoves.SLAM_DAMAGE, 0.6, false);
                        YamiMoves.sound(by, at, YamiSounds.QUAKE_TAP, 2.2F, 0.85F);
                        torn(by, at, 2.4);
                    };
                    UoMoves.live(launch);
                }
            });
        }

        @Override
        void drop() {
            this.loose();
        }
    }

    // ------------------------------------------------------------------------------------------------------ B: Earthrender

    /**
     * The left fist drawn back behind the head, and thrown down past the hip: the air cracks from it in a star, and the ground ahead breaks and is
     * thrown up in pieces, farther and deeper the longer it was held. Whoever stands there goes up with it; in the air the blow goes on
     * the way it was thrown.
     */
    static final class Render extends Act {
        Render(ServerPlayer player, YamiMoves.State s, int key) {
            super(player, s, key);
            YamiMoves.cool(player, YamiKit.EARTHRENDER);
            YamiMoves.animate(player, clip(player, "wind"));
            fx(player, TremorClock.WIND, 0, player.m_20182_(), Vec3.f_82478_, Vec3.f_82478_, 0.0, TremorClock.WIND_FULL);
            YamiMoves.sound(player, player.m_146892_(), YamiSounds.REND_WIND, 1.8F, 1.0F);
            ConquerorAura.mixed(player, MeraMoves.leftHand(player), 1.4, 5, -1.5);
        }

        private static double charge(int age) {
            return Math.max(0.0, Math.min(1.0, (age - TremorClock.WIND_LEAST) / (double) (TremorClock.WIND_FULL - TremorClock.WIND_LEAST)));
        }

        @Override
        boolean tick(int age) {
            if (!this.player.m_6084_() || this.player.m_9236_() != this.level) {
                this.drop();
                return true;
            }
            slowed(this.player, 2);
            if (age >= TremorClock.WIND_LEAST && age % 9 == 0) {
                Impact.quake(this.level, this.player.m_20182_(), 16.0, (float) (0.15 + 0.35 * charge(age)), 9);
                YamiMoves.sound(this.player, MeraMoves.leftHand(this.player), YamiSounds.QUAKE_STRAIN, 1.2F, (float) (0.75 + 0.3 * charge(age)));
            }
            if (age >= TremorClock.WIND_LEAST && this.letGo || age >= TremorClock.WIND_MOST) {
                this.s.busyUntil = YamiMoves.now(this.player) + TremorClock.RENDS + 14;
                YamiMoves.animate(this.player, clip(this.player, "rend"));
                double charge = charge(age);
                YamiMoves.later(this.player, TremorClock.RENDS, () -> this.rend(charge));
                return true;
            }
            return false;
        }

        private void rend(double charge) {
            this.drop();
            if (this.player.m_9236_() != this.level) {
                return;
            }
            Vec3 flat = YamiMoves.flat(this.player);
            Vec3 look = this.player.m_20154_();
            Vec3 feet = this.player.m_20182_();
            Vec3 left = new Vec3(flat.f_82481_, 0.0, -flat.f_82479_);
            Vec3 fist = feet.m_82549_(flat.m_82490_(TremorClock.REND_AHEAD)).m_82549_(left.m_82490_(TremorClock.REND_LEFT)).m_82520_(0.0, TremorClock.REND_UP, 0.0);
            double reach = TremorClock.rend(charge);
            fx(this.player, TremorClock.STAR, YamiMoves.seed(), fist, look, Vec3.f_82478_, 3.4 + 1.8 * charge, 0);
            YamiMoves.sound(this.player, fist, YamiSounds.REND, (float) (3.0 + 1.5 * charge), 1.0F);
            Impact.quake(this.level, feet, reach + 26.0, (float) (1.0 + 0.5 * charge), 20);
            ConquerorAura.exploded(this.player, this.level, fist, 3.4 + charge);
            Vec3 ground = footing(this.player);
            if (ground == null) { // (nothing under them to tear: the blow goes on through the air)
                fx(this.player, TremorClock.SHOCK, YamiMoves.seed(), fist, look, new Vec3(TremorClock.SPEED, 5.5 + 2.0 * charge, 0.0), reach, 1);
                quake(this.player, this.s, fist, look, reach, 5.5 + 2.0 * charge, TremorClock.SPEED, REND_DAMAGE + REND_MORE * charge, 2.6, true);
                return;
            }
            broken(this.player, TremorClock.rent(flat.f_82479_, flat.f_82481_, charge, YamiMoves.seed()), BROKEN);
            ShipStrikes.cone(this.player, ground, flat, reach, Math.toDegrees(TremorClock.REND_SPREAD), worth(this.s, REND_DAMAGE));
            double high = TremorClock.tall(charge) + 2.0;
            for (LivingEntity body : PikaMoves.foes(this.player, ground.m_82549_(flat.m_82490_(reach * 0.5)), reach * 0.75 + 3.0)) {
                double dx = body.m_20185_() - ground.f_82479_;
                double dz = body.m_20189_() - ground.f_82481_;
                double far = Math.hypot(dx, dz);
                double up = body.m_20186_() - ground.f_82480_;
                double room = body.m_20205_() * 0.5 + 0.8;
                double ahead = dx * flat.f_82479_ + dz * flat.f_82481_;
                double aside = Math.abs(dx * left.f_82479_ + dz * left.f_82481_);
                if (far > reach + room || ahead < -room || aside > Math.max(1.6, ahead * Math.tan(TremorClock.REND_SPREAD)) + room || up > high || up < -8.0) {
                    continue;
                }
                Tremor.seal(this.player, body);
                Vec3 thrown = flat.m_82490_(0.9).m_82520_(0.0, 1.0 + 0.45 * charge, 0.0);
                double damage = (REND_DAMAGE + REND_MORE * charge) * (1.0 - 0.3 * far / reach);
                YamiMoves.later(this.player, (int) (TremorClock.REND_OVER * Math.min(1.0, far / reach)), () -> {
                    if (body.m_6084_() && body.m_9236_() == this.level && strike(this.player, this.s, body, damage, thrown, true) && body.m_6084_() && !BossGuard.immovable(body)) {
                        Knockdowns.knocked(body, thrown);
                    }
                });
            }
        }

        @Override
        void drop() {
            tell(this.player, TremorClock.WIND_OFF);
        }
    }

    // ------------------------------------------------------------------------------------------------------ N: Horizon Breaker

    /**
     * The left hand flung up, shut on the air high overhead and hauled at; let go of the key, the sky over everything ahead is ripped down.
     * Whoever is up in the air there goes down with it ({@link Hauled}), without their fruit; held, it reaches farther and wider, and those on
     * the ground are thrown off their feet. In the air it is done hanging from the sky by that hand, and the ground is left alone.
     */
    static final class Horizon extends Act {
        Horizon(ServerPlayer player, YamiMoves.State s, int key) {
            super(player, s, key);
            YamiMoves.cool(player, YamiKit.HORIZON);
            YamiMoves.animate(player, clip(player, "seize"));
            fx(player, TremorClock.SEIZE, YamiMoves.seed(), player.m_20182_(), Vec3.f_82478_, Vec3.f_82478_, 0.0, TremorClock.SEIZE_FULL);
            YamiMoves.sound(player, player.m_146892_(), YamiSounds.HORIZON_SEIZE, 2.0F, 1.0F);
        }

        private static double charge(int age) {
            return Math.max(0.0, Math.min(1.0, (age - TremorClock.SEIZE_LEAST) / (double) (TremorClock.SEIZE_FULL - TremorClock.SEIZE_LEAST)));
        }

        @Override
        boolean tick(int age) {
            if (!this.player.m_6084_() || this.player.m_9236_() != this.level) {
                this.drop();
                return true;
            }
            slowed(this.player, 2);
            if (aloft(this.player)) {
                this.player.f_19789_ = 0.0F;
            }
            if (age == TremorClock.SEIZE_SHUTS) {
                ConquerorAura.mixed(this.player, MeraMoves.leftHand(this.player), 1.6, 5, -1.0);
                Impact.quake(this.level, this.player.m_20182_(), 16.0, 0.35F, 8);
            }
            if (age > TremorClock.SEIZE_SHUTS && age % 9 == 0) {
                Impact.quake(this.level, this.player.m_20182_(), 18.0, (float) (0.15 + 0.40 * charge(age)), 9);
                YamiMoves.sound(this.player, MeraMoves.leftHand(this.player), YamiSounds.QUAKE_STRAIN, 1.3F, (float) (0.95 - 0.25 * charge(age)));
            }
            if (age >= TremorClock.SEIZE_LEAST && this.letGo || age >= TremorClock.SEIZE_MOST) {
                this.s.busyUntil = YamiMoves.now(this.player) + TremorClock.TEARS + 14;
                YamiMoves.animate(this.player, clip(this.player, "tear"));
                double charge = charge(age);
                YamiMoves.later(this.player, TremorClock.TEARS, () -> this.tear(charge));
                return true;
            }
            return false;
        }

        private void tear(double charge) {
            this.drop();
            if (this.player.m_9236_() != this.level) {
                return;
            }
            Vec3 flat = YamiMoves.flat(this.player);
            Vec3 feet = this.player.m_20182_();
            Vec3 hand = this.player.m_146892_().m_82549_(flat.m_82490_(0.9)).m_82520_(0.0, 0.3, 0.0);
            double reach = TremorClock.torn(charge);
            double spread = TremorClock.spread(charge);
            double high = TremorClock.high(charge);
            fx(this.player, TremorClock.TEAR, YamiMoves.seed(), feet, flat, new Vec3(spread, TremorClock.sheet(charge), 0.0), reach, 0);
            YamiMoves.sound(this.player, hand, YamiSounds.HORIZON_TEAR, (float) (3.0 + 1.5 * charge), (float) (1.05 - 0.1 * charge));
            Impact.quake(this.level, feet, reach + 24.0, (float) (0.9 + 0.5 * charge), 18);
            ConquerorAura.exploded(this.player, this.level, hand, 3.0 + charge);
            boolean fells = charge >= TremorClock.TEAR_FELLS;
            if (fells) {
                broken(this.player, TremorClock.jolted(flat.f_82479_, flat.f_82481_, charge, YamiMoves.seed()), 0L);
            }
            double jolt = JOLT_DAMAGE + JOLT_MORE * charge;
            ShipStrikes.cone(this.player, feet.m_82520_(0.0, 0.5, 0.0), flat, reach, Math.toDegrees(spread), worth(this.s, jolt));
            double tall = (high + TremorClock.TEAR_DEEP) * 0.5;
            Vec3 middle = feet.m_82549_(flat.m_82490_(reach * 0.5)).m_82520_(0.0, high - tall, 0.0);
            int holes = HOLES;
            for (LivingEntity body : PikaMoves.foes(this.player, middle, Math.hypot(reach * 0.5 * (1.0 + Math.sin(spread)), tall) + 2.0)) {
                double dx = body.m_20185_() - feet.f_82479_;
                double dz = body.m_20189_() - feet.f_82481_;
                double far = Math.hypot(dx, dz);
                double up = body.m_20186_() - feet.f_82480_;
                double room = body.m_20205_() * 0.5 + 0.8;
                double ahead = dx * flat.f_82479_ + dz * flat.f_82481_;
                double aside = Math.abs(dx * flat.f_82481_ - dz * flat.f_82479_);
                if (far > reach + room || ahead < -room || aside > Math.max(1.8, ahead * Math.tan(spread)) + room || up > high || up < -TremorClock.TEAR_DEEP) {
                    continue;
                }
                int when = (int) (TremorClock.TEAR_OVER * Math.min(1.0, far / reach));
                if (flies(body)) {
                    Tremor.seal(this.player, body);
                    boolean hole = holes-- > 0;
                    YamiMoves.later(this.player, when, () -> Hauled.begin(this.player, this.s, body, charge, hole));
                } else if (up < 8.0 && up > -8.0) {
                    Tremor.seal(this.player, body);
                    Vec3 thrown = flat.m_82490_(fells ? -0.35 : -0.12).m_82520_(0.0, fells ? 0.42 : 0.12, 0.0); // (toward whoever pulls it)
                    YamiMoves.later(this.player, when + 2, () -> {
                        if (body.m_6084_() && body.m_9236_() == this.level && strike(this.player, this.s, body, jolt, thrown, fells) && fells && body.m_6084_() && !BossGuard.immovable(body)) {
                            Knockdowns.knocked(body, thrown);
                        }
                    });
                }
            }
        }

        @Override
        void drop() {
            tell(this.player, TremorClock.SEIZE_OFF);
        }
    }

    /** Whether {@code body} is up in the air: neither ground, water nor a deck under it for more than a jump, and riding nothing. */
    private static boolean flies(LivingEntity body) {
        return !body.m_20096_() && !body.m_20069_() && !body.m_20159_() && !Decks.onShip(body) && body.m_9236_().m_45756_(body, body.m_20191_().m_82386_(0.0, -1.6, 0.0));
    }

    /**
     * Somebody taken out of the air by {@link Horizon}: struck where they are, their wings shut, and straight down, tumbling, until there is ground,
     * water or a deck under them, which they hit the harder the higher they were. Whoever cannot be held (a boss, a player who has been held too often)
     * is struck there and keeps their place.
     */
    static final class Hauled implements UoMoves.Live {
        /** So many ticks without getting any lower, and it is over: something they cannot fall past (a slow connection is given its time). */
        private static final int STALLS = 12;
        private final ServerPlayer player;
        private final YamiMoves.State s;
        private final ServerLevel level;
        private final LivingEntity body;
        private final double charge;
        private final boolean hole;
        private final double from;
        private double was;
        private int age;
        private int still;

        private Hauled(ServerPlayer player, YamiMoves.State s, LivingEntity body, double charge, boolean hole) {
            this.player = player;
            this.s = s;
            this.level = (ServerLevel) body.m_9236_();
            this.body = body;
            this.charge = charge;
            this.hole = hole;
            this.from = body.m_20186_();
            this.was = this.from;
        }

        static void begin(ServerPlayer player, YamiMoves.State s, LivingEntity body, double charge, boolean hole) {
            if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
                return;
            }
            strike(player, s, body, TEAR_DAMAGE + TEAR_MORE * charge, null, true);
            if (!body.m_6084_()) {
                return;
            }
            if (BossGuard.immovable(body) || !CrowdControl.allow(body, player, TremorClock.HAULED)) {
                strike(player, s, body, LAND_DAMAGE + LAND_MORE * charge, null, true); // (the whole of it there and then)
                return;
            }
            Vec3 down = new Vec3(0.0, -1.0, 0.0);
            Vec3 over = YamiMoves.middle(body).m_82520_(0.0, body.m_20206_() * 0.5 + 1.2, 0.0);
            fx(player, TremorClock.SHOCK, YamiMoves.seed(), over, down, new Vec3(TremorClock.HAULS, 1.5 + 0.7 * body.m_20205_(), 0.0), Math.max(6.0, Math.min(40.0, under(body, 40.0))), 0);
            YamiMoves.sound(player, over, YamiSounds.QUAKE_TAP, 1.6F, 0.8F);
            grounded(body);
            Knockdowns.knocked(body, down.m_82490_(TremorClock.HAULS), 0, true);
            UoMoves.live(new Hauled(player, s, body, charge, hole));
        }

        /** How far the land, or the water, is under {@code body}. */
        private static double under(LivingEntity body, double most) {
            Vec3 feet = body.m_20182_();
            BlockHitResult hit = body.m_9236_().m_45547_(new ClipContext(feet, feet.m_82520_(0.0, -most, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, null));
            return hit.m_6662_() == HitResult.Type.BLOCK ? feet.f_82480_ - hit.m_82450_().f_82480_ : most;
        }

        /** No wings and no flight of the game's own on the way down, but a creative player's. */
        private static void grounded(LivingEntity body) {
            if (body instanceof ServerPlayer held) {
                if (held.m_21255_()) {
                    held.m_36321_();
                }
                if (held.m_150110_().f_35935_ && !held.m_7500_()) {
                    held.m_150110_().f_35935_ = false;
                    held.m_6885_();
                }
            }
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public ServerPlayer user() {
            return this.player;
        }

        @Override
        public boolean tick(long now) {
            if (!this.body.m_6084_() || this.body.m_9236_() != this.level) {
                return true;
            }
            this.age++;
            double y = this.body.m_20186_();
            this.still = this.was - y > 0.2 ? 0 : this.still + 1;
            this.was = y;
            boolean down = this.age > 1 && (this.body.m_20096_() || this.body.m_20069_() || Decks.onShip(this.body));
            if (down || this.age >= TremorClock.HAULED || this.still > STALLS) {
                this.land(down);
                return true;
            }
            grounded(this.body);
            Vec3 v = this.body.m_20184_();
            this.body.m_20256_(new Vec3(v.f_82479_ * 0.2, -TremorClock.HAULS, v.f_82481_ * 0.2));
            this.body.f_19864_ = true;
            this.body.f_19812_ = true;
            this.body.f_19789_ = 0.0F;
            return false;
        }

        private void land(boolean down) {
            this.body.f_19789_ = 0.0F;
            this.body.m_20256_(Vec3.f_82478_);
            this.body.f_19864_ = true;
            double fell = Math.max(0.0, this.from - this.body.m_20186_());
            Vec3 at = this.body.m_20182_();
            if (down) {
                fx(this.player, TremorClock.SHATTER, YamiMoves.seed(), at.m_82520_(0.0, 0.3, 0.0), new Vec3(0.0, 1.0, 0.0), Vec3.f_82478_, 1.7 + 0.9 * this.charge, 1);
                YamiMoves.sound(this.player, at, YamiSounds.QUAKE_BREAK, (float) (1.8 + this.charge), 0.9F);
                Impact.quake(this.level, at, 20.0, (float) (0.6 + 0.4 * this.charge), 10);
                ConquerorAura.exploded(this.player, this.level, at.m_82520_(0.0, 0.6, 0.0), 2.4 + this.charge);
                Vec3 ground = this.body.m_20069_() || Decks.onShip(this.body) ? null : ItoMoves.ground(this.level, at, 0.5, 1.5);
                if (ground != null && this.hole) {
                    broken(this.player, ground, TremorClock.landed(this.charge, YamiMoves.seed()), BENT);
                }
            }
            strike(this.player, this.s, this.body, (LAND_DAMAGE + LAND_MORE * this.charge) * TremorClock.lands(fell), null, true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ M: World's End

    /**
     * The Hoard for the sky: a scene of its own ({@link TremorScenes#end}). Up over everything and over the place aimed at, turned over there while
     * nobody beneath keeps their feet, down head first, and the fist goes into the air high over it and is pressed in until all of it comes down.
     * Whoever did it drifts down again from up there, clear of what is left of the place: back to where they set out from, onto the same deck
     * wherever she has sailed by then, or to the edge of it. Their own ship's yards and sails are no hindrance on the way up or down.
     */
    static final class End extends Act {
        final Vec3 from;
        final Vec3 way;
        /** The place it falls on; whether that is ground to break; and how high over the origin they go. */
        final Vec3 on;
        private boolean grounded;
        final double high;
        private final Vec3 fist;
        /** The deck they set out from, and where on it they stood, and come down. */
        private final FleetShip ship;
        private final double[] spot = new double[3];
        /** Whether they set out from anything at all; where they come down, once that is known; and whether they are about there. */
        private final boolean stood;
        private Vec3 home;
        private boolean down;
        private final List<LivingEntity> before = new ArrayList<>();
        /** How far off the ship they leave the place is at the least. */
        private static final double CLEARS = 10.0;
        private static final int HELD_AT = TremorScenes.END_BREAKS - TremorScenes.END_HOLDS;
        /** Which way from the middle of it they come down (degrees from the way they came): the first of them where there is room. */
        private static final int[] TURNS = {0, 24, -24, 48, -48, 76, -76, 108, -108, 144, -144, 180};

        End(ServerPlayer player, YamiMoves.State s, int key) {
            super(player, s, key);
            this.from = player.m_20182_();
            this.stood = !aloft(player);
            this.ship = Decks.aboard(player);
            if (this.ship != null) {
                this.ship.frame.toLocal(this.from.f_82479_, this.from.f_82480_, this.from.f_82481_, this.spot);
            }
            this.high = Lines.sky(player, TremorScenes.END_HIGH);
            this.on = this.place();
            Vec3 flat = new Vec3(this.on.f_82479_ - this.from.f_82479_, 0.0, this.on.f_82481_ - this.from.f_82481_);
            this.way = flat.m_82553_() > 1.0 ? flat.m_82541_() : YamiMoves.flat(player);
            double meets = TremorScenes.meets(this.from.f_82480_ + this.high - this.on.f_82480_);
            this.fist = this.on.m_82520_(0.0, meets - TremorScenes.depth(meets), 0.0);
            YamiMoves.cool(player, YamiKit.WORLDS_END);
            FruitServer.sync(player);
            TremorGuard.hold(player, TremorScenes.END_OVER + 10, false);
            player.m_20095_();
            YamiMoves.animate(player, "yami_quake_end");
            Vec3 off = this.on.m_82546_(this.from);
            fx(player, TremorClock.SKY, YamiMoves.seed(), this.from, off, this.way, this.high, this.ship == null ? 0 : this.ship.m_19879_());
            YamiMoves.sound(player, MeraMoves.leftHand(player), YamiSounds.QUAKE_PRESS, 2.4F, 0.9F);
            Impact.quake(this.level, this.from, 30.0, 0.4F, TremorScenes.END_LEAPS);
        }

        /** What is aimed at, as far as the leap goes, clear of the ship they stand on; straight down where the way there or the air over it is not free. */
        private Vec3 place() {
            Vec3 look = this.player.m_20154_();
            if (this.high >= TremorScenes.END_HIGH - 0.5) {
                Vec3 to = PikaMoves.point(this.player, 46.0).m_82546_(this.from);
                Vec3 ahead = YamiMoves.flat(this.player);
                Vec3 flat = look.f_82480_ > 0.15 ? ahead.m_82490_(16.0) : new Vec3(to.f_82479_, 0.0, to.f_82481_);
                double far = Math.min(TremorScenes.END_FAR, flat.m_82553_());
                if (this.ship != null) {
                    far = Math.max(far, this.clear(ahead));
                }
                if (far > 3.0) {
                    Vec3 top = this.from.m_82549_(ahead.m_82490_(far)).m_82520_(0.0, this.high, 0.0);
                    Vec3 found = PikaMoves.seen(this.player, this.player.m_146892_(), top) ? this.under(top) : null;
                    if (found != null) {
                        return found;
                    }
                }
            }
            Vec3 found = this.under(this.from.m_82520_(0.0, this.high, 0.0));
            return found == null ? this.from : found;
        }

        /** How far along {@code ahead} the place has to be for the ship they stand on to lie outside the worst of it. */
        private double clear(Vec3 ahead) {
            double[] at = new double[3];
            for (double far = 8.0; far < TremorScenes.END_CLEARS; far += 2.0) {
                this.ship.frame.toLocal(this.from.f_82479_ + ahead.f_82479_ * far, this.from.f_82480_, this.from.f_82481_ + ahead.f_82481_ * far, at);
                com.hexhaki.piece.fleet.ShipType t = this.ship.type;
                if (at[0] < t.minX - CLEARS || at[0] > t.maxX + CLEARS || at[2] < t.minZ - CLEARS || at[2] > t.maxZ + CLEARS) {
                    return far;
                }
            }
            return TremorScenes.END_CLEARS;
        }

        /** What lies under {@code top}: ground, or the face of the water; null where there is neither, or too far down or up. */
        private Vec3 under(Vec3 top) {
            this.grounded = false;
            if (!Loaded.chunk(this.level, (int) Math.floor(top.f_82479_) >> 4, (int) Math.floor(top.f_82481_) >> 4)) {
                return null;
            }
            BlockHitResult met = this.level.m_45547_(new ClipContext(top, top.m_82520_(0.0, -this.high - TremorScenes.END_DEEP, 0.0), ClipContext.Block.COLLIDER,
                ClipContext.Fluid.ANY, this.player));
            if (met.m_6662_() != HitResult.Type.BLOCK || met.m_82450_().f_82480_ > top.f_82480_ - TremorScenes.END_LEAST) {
                return null;
            }
            this.grounded = this.level.m_6425_(met.m_82425_()).m_76178_();
            return met.m_82450_();
        }

        @Override
        boolean tick(int age) {
            if (!this.player.m_6084_() || this.player.m_9236_() != this.level) {
                this.over();
                return true;
            }
            long now = this.born + age;
            TremorGuard.still(this.player);
            this.passes(age);
            if (age < HELD_AT && age % 8 == 4) {
                this.shaken(now);
            }
            for (int i = 1; i < TremorScenes.PRESSES.length; i++) {
                if (age == TremorScenes.END_STRIKES + TremorScenes.PRESSES[i]) {
                    this.presses(i);
                }
            }
            switch (age) {
                case TremorScenes.END_LEAPS -> this.leaps();
                case TremorScenes.END_TAKES -> YamiMoves.sound(this.player, this.player.m_20182_(), YamiSounds.QUAKE_GATHER, 3.0F, 0.8F);
                case TremorScenes.END_CRACKS + 6 -> this.cracks(0.8F, 0.3F);
                case TremorScenes.END_CRACKS + 20 -> this.cracks(0.7F, 0.45F);
                case TremorScenes.END_DROPS - 8 -> YamiMoves.sound(this.player, this.player.m_20182_(), YamiSounds.END_DIVE, 4.0F, 1.0F);
                case TremorScenes.END_DROPS + 8 -> this.cracks(0.6F, 0.7F);
                case TremorScenes.END_STRIKES -> this.meets();
                case HELD_AT -> this.holds();
                case TremorScenes.END_BREAKS -> this.breaks();
                case TremorScenes.END_BREAKS + TremorScenes.END_FLIES -> this.falls();
                case TremorScenes.END_FLOATS - 4 -> this.turnsHome();
                default -> {
                }
            }
            if (age > HELD_AT && age < TremorScenes.END_BREAKS) {
                for (LivingEntity body : this.before) {
                    if (body.m_6084_() && body.m_9236_() == this.level) {
                        stunned(body, now);
                        body.m_20256_(new Vec3(0.0, Math.min(0.0, body.m_20184_().f_82480_), 0.0));
                    }
                }
            }
            if (age == TremorScenes.END_FLOATS && this.home == null) { // (nothing to come down on: up in the sky they were, and up there they are)
                this.over();
                this.s.borne = new Borne(this.player, "yami_quake_drift");
                return true;
            }
            if (age == TremorScenes.END_LANDS) {
                this.down = true;
                YamiMoves.sound(this.player, this.player.m_20182_(), YamiSounds.QUAKE_TAP, 0.7F, 0.6F);
            }
            if (age >= TremorScenes.END_OVER) {
                this.over();
                if (!this.player.m_20096_() && !this.player.m_20069_()) { // (something is under them that was not there: on down, as gently)
                    this.s.borne = new Borne(this.player, "yami_quake_drift");
                }
                return true;
            }
            return false;
        }

        /** Through the yards and sails of the ship they left, up and down again, until her deck is right under them (as client/yami/TremorFilm has it). */
        private void passes(int age) {
            if (this.ship == null) {
                return;
            }
            boolean through = age >= TremorScenes.END_LEAPS - 1 && !this.down;
            if (through && age > TremorScenes.END_FLOATS && this.home != null) {
                Vec3 to = this.deck();
                this.down = to == null || this.player.m_20186_() < to.f_82480_ + TremorClock.ALIGHTS + 0.6;
                through = !this.down;
            }
            Decks.state(this.player).passes = through ? this.ship.m_19879_() : -1;
        }

        /** The spot on the deck they come down on, in the world, as she is now; null: she is gone. */
        private Vec3 deck() {
            if (this.ship == null || !this.ship.m_6084_() || !this.ship.solid() || this.ship.m_9236_() != this.level) {
                return null;
            }
            double[] w = new double[3];
            this.ship.frame.toWorld(this.spot[0], this.spot[1], this.spot[2], w);
            return new Vec3(w[0], w[1], w[2]);
        }

        /** Where they come down is found as the land lies after the blow, and everybody told. */
        private void turnsHome() {
            if (this.deck() != null) {
                this.openDeck();
                this.home = this.deck();
                fx(this.player, TremorClock.SKY_HOME, 0, this.home, new Vec3(this.spot[0], this.spot[1], this.spot[2]), Vec3.f_82478_, 0.0, this.ship.m_19879_());
                return;
            }
            this.home = this.alights();
            if (this.home != null) {
                fx(this.player, TremorClock.SKY_HOME, 0, this.home, Vec3.f_82478_, Vec3.f_82478_, 0.0, 0);
            }
        }

        /** The spot on her deck: the one they left, or the nearest to it with nothing of hers over it. */
        private void openDeck() {
            double floor = Decks.floor(this.level, this.ship, this.spot[0], this.spot[1], this.spot[2], 6.0);
            if (!Double.isNaN(floor)) {
                this.spot[1] = floor;
            }
            for (int i = 0; i < 90; i++) {
                double r = 0.95 * Math.sqrt(i);
                double x = this.spot[0] + Math.cos(i * 2.39996) * r;
                double z = this.spot[2] + Math.sin(i * 2.39996) * r;
                double y = Decks.open(this.level, this.ship, new double[][] {{x, z}, {x + 0.35, z + 0.35}, {x - 0.35, z + 0.35}, {x + 0.35, z - 0.35}, {x - 0.35, z - 0.35}}, this.spot[1]);
                if (!Double.isNaN(y)) {
                    this.spot[0] = x;
                    this.spot[1] = y;
                    this.spot[2] = z;
                    return;
                }
            }
        }

        /** Where they set out from if the blow has not reached it, else at the edge of what it has left, the side they came from first; null: nowhere. */
        private Vec3 alights() {
            boolean clear = Math.hypot(this.on.f_82479_ - this.from.f_82479_, this.on.f_82481_ - this.from.f_82481_) >= TremorScenes.END_RIM - 1.0;
            if (this.stood && (clear || !this.grounded)) {
                Vec3 back = this.ground(this.from, 5.0, 14.0, true);
                if (back != null && this.free(back)) {
                    return back;
                }
            }
            if (this.grounded) {
                for (int turn : TURNS) {
                    double c = -TremorScenes.END_RIM * Math.cos(Math.toRadians(turn));
                    double n = -TremorScenes.END_RIM * Math.sin(Math.toRadians(turn));
                    Vec3 out = new Vec3(this.way.f_82479_ * c - this.way.f_82481_ * n, 0.0, this.way.f_82481_ * c + this.way.f_82479_ * n);
                    Vec3 edge = this.ground(this.on.m_82549_(out), 14.0, 18.0, false);
                    if (edge != null && this.free(edge)) {
                        return edge;
                    }
                }
            }
            Vec3 last = this.stood ? this.ground(this.from, 5.0, 40.0, true) : null;
            return last != null ? last : this.grounded ? this.ground(this.on, 4.0, 24.0, true) : null;
        }

        /** What one stands on about {@code at}, from {@code up} over it to {@code down} under it; the face of water only with {@code water}; null: nothing. */
        private Vec3 ground(Vec3 at, double up, double down, boolean water) {
            if (!Loaded.chunk(this.level, (int) Math.floor(at.f_82479_) >> 4, (int) Math.floor(at.f_82481_) >> 4)) {
                return null;
            }
            BlockHitResult met = this.level.m_45547_(new ClipContext(at.m_82520_(0.0, up, 0.0), at.m_82520_(0.0, -down, 0.0), ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this.player));
            if (met.m_6662_() != HitResult.Type.BLOCK || met.m_82434_() != net.minecraft.core.Direction.UP && this.level.m_6425_(met.m_82425_()).m_76178_()) {
                return null;
            }
            return water || this.level.m_6425_(met.m_82425_()).m_76178_() ? met.m_82450_() : null;
        }

        /** Whether the whole way down to {@code to} is free. */
        private boolean free(Vec3 to) {
            Vec3 off = to.m_82546_(this.from);
            Vec3 side = new Vec3(this.way.f_82481_, 0.0, -this.way.f_82479_); // (the scene's own frame: z the way, x to its left)
            double[] home = {off.m_82526_(side), off.f_82480_, off.m_82526_(this.way)};
            Vec3 flat = this.on.m_82546_(this.from);
            double[] at = new double[3];
            Vec3 was = null;
            for (int t = TremorScenes.END_FLOATS; t < TremorScenes.END_LANDS - 4; t += 8) {
                TremorScenes.fallen(t, Math.hypot(flat.f_82479_, flat.f_82481_), this.high, flat.f_82480_, home, at);
                Vec3 now = this.from.m_82549_(side.m_82490_(at[0])).m_82549_(this.way.m_82490_(at[2])).m_82520_(0.0, at[1] + 0.9, 0.0);
                if (was != null && !PikaMoves.seen(this.player, was, now)) {
                    return false;
                }
                was = now;
            }
            return true;
        }

        private void leaps() {
            YamiMoves.sound(this.player, this.from, YamiSounds.END_RISE, 3.5F, 1.0F);
            Impact.quake(this.level, this.from, 40.0, 1.1F, 12);
            ConquerorAura.exploded(this.player, this.level, this.from.m_82520_(0.0, 0.8, 0.0), 4.0);
            if (this.ship == null) {
                broken(this.player, TremorClock.leapt(YamiMoves.seed()), BENT);
            }
        }

        private void cracks(float pitch, float shakes) {
            YamiMoves.sound(this.player, this.player.m_20182_(), YamiSounds.QUAKE_STRAIN, 4.0F, pitch);
            Impact.quake(this.level, this.on, 60.0, shakes, 12);
        }

        /** The air over the place trembles: everybody there is slow, and cannot keep their feet. */
        private void shaken(long now) {
            int left = 32;
            for (LivingEntity body : PikaMoves.foes(this.player, this.on.m_82520_(0.0, 4.0, 0.0), TremorClock.SHAKES)) {
                if (left-- <= 0) {
                    break;
                }
                if (!BossGuard.immovable(body) && !TremorGuard.on(body)) {
                    Clashes.stagger(body, now, 8);
                    body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 12, 2, false, false, false));
                }
            }
        }

        /** The fist goes into the air up there. */
        private void meets() {
            YamiMoves.sound(this.player, this.fist, YamiSounds.QUAKE_CRACK, 7.0F, 0.7F);
            Impact.quake(this.level, this.fist, 110.0, 1.4F, 6);
            ConquerorAura.exploded(this.player, this.level, this.fist, 8.0);
        }

        /** And a notch deeper. */
        private void presses(int i) {
            YamiMoves.sound(this.player, this.fist, i % 2 == 0 ? YamiSounds.QUAKE_CRACK : YamiSounds.QUAKE_STRAIN, 7.0F, 0.62F + 0.07F * i);
            Impact.quake(this.level, this.on, 110.0, 0.9F + 0.25F * i, 8);
            ConquerorAura.exploded(this.player, this.level, this.fist, 8.0 + i);
        }

        /** The last of it: nobody under it moves. */
        private void holds() {
            for (LivingEntity body : PikaMoves.foes(this.player, this.on.m_82520_(0.0, 2.0, 0.0), TremorClock.END_SIZE)) {
                if (this.before.size() < 16 && !BossGuard.immovable(body) && !TremorGuard.on(body) && CrowdControl.allow(body, this.player, TremorScenes.END_HOLDS)) {
                    this.before.add(body);
                    fx(this.player, TremorClock.RUIN_IN, body.m_19879_(), body.m_20182_(), this.way, Vec3.f_82478_, 0.0, TremorScenes.END_HOLDS);
                }
            }
        }

        private void breaks() {
            for (LivingEntity body : this.before) {
                Pins.unpin(body);
            }
            YamiMoves.sound(this.player, this.fist, YamiSounds.QUAKE_RUIN, 8.0F, 0.9F);
            Impact.quake(this.level, this.fist, 120.0, 2.4F, 30);
            ConquerorAura.exploded(this.player, this.level, this.fist, 12.0);
        }

        /** All of it on the place. */
        private void falls() {
            double r = TremorClock.END_SIZE;
            int seed = YamiMoves.seed();
            fx(this.player, TremorClock.END, seed, this.on, this.fist.m_82546_(this.on), new Vec3(1.0, 0.0, 0.0), r, 0);
            if (this.grounded) {
                GroundBend.begin(this.player, this.on, TremorClock.ended(1.0, seed), RUINED);
            }
            YamiMoves.sound(this.player, this.on, YamiSounds.END_FALL, 8.0F, 1.0F);
            Impact.quake(this.level, this.on, 120.0, 2.4F, 44);
            ConquerorAura.exploded(this.player, this.level, this.on.m_82520_(0.0, 1.5, 0.0), 11.0);
            ShipStrikes.sphere(this.player, this.on, r, worth(this.s, END_DAMAGE));
            for (LivingEntity body : PikaMoves.foes(this.player, this.on.m_82520_(0.0, 2.0, 0.0), r + 6.0)) {
                Vec3 rel = YamiMoves.middle(body).m_82546_(this.on);
                double d = Math.hypot(rel.f_82479_, rel.f_82481_);
                if (d > r + body.m_20205_() * 0.5 || rel.f_82480_ > 16.0) {
                    continue;
                }
                Tremor.seal(this.player, body);
                Vec3 out = d < 0.3 ? this.way : new Vec3(rel.f_82479_ / d, 0.0, rel.f_82481_ / d);
                double share = 1.0 - 0.45 * d / r;
                Vec3 thrown = out.m_82490_(1.6 + 1.6 * share).m_82520_(0.0, 0.9 + 0.5 * share, 0.0);
                if (strike(this.player, this.s, body, (END_DAMAGE + END_MORE) * share, thrown, true) && body.m_6084_() && !BossGuard.immovable(body)) {
                    Knockdowns.knocked(body, thrown);
                }
            }
            this.s.hoard.spend(false);
            this.s.hoard.empty();
        }

        /** Cut short up there: back where they set out from at once, on the deck wherever that is by now. */
        private void home() {
            Vec3 deck = this.deck();
            Vec3 to = deck == null ? this.from : deck.m_82520_(0.0, 0.05, 0.0);
            this.player.f_19789_ = 0.0F;
            this.player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
        }

        private void over() {
            Decks.state(this.player).passes = -1;
            TremorGuard.free(this.player);
            for (LivingEntity body : this.before) {
                Pins.unpin(body);
            }
            tell(this.player, TremorClock.RUIN_OFF);
        }

        /** Cut short, up in the sky or on the way: nobody is left there to fall. */
        @Override
        void drop() {
            this.over();
            if (!this.down && this.player.m_6084_() && this.player.m_9236_() == this.level) {
                if (this.stood) {
                    this.home();
                } else {
                    this.s.borne = new Borne(this.player);
                }
            }
        }
    }

    /** Lines through the world. */
    private static final class Lines {
        private Lines() {
        }

        /** Where a block stands in the way from {@code from} along {@code way}, {@code far} at the most; or null. */
        static Vec3 met(ServerPlayer player, Vec3 from, Vec3 way, double far) {
            net.minecraft.world.phys.BlockHitResult wall = com.hexhaki.piece.fleet.Hulls.clip(player.m_9236_(), from, from.m_82549_(way.m_82490_(far)), player);
            return wall.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK ? wall.m_82450_() : null;
        }

        /**
         * How far up {@code player} can go for World's End, {@code most} at the most: past the yards and sails of the ship they stand on, but not
         * through a ceiling of hers.
         */
        static double sky(ServerPlayer player, double most) {
            FleetShip own = Decks.aboard(player);
            if (own == null) {
                return over(player, most);
            }
            Vec3 head = player.m_146892_();
            if (Decks.inHold(player.m_9236_(), head.f_82479_, head.f_82480_, head.f_82481_)
                || own.upperMet(head.f_82479_, head.f_82480_, head.f_82481_, head.f_82479_, head.f_82480_ + CEILING, head.f_82481_, 0.05) >= 0.0) {
                return 0.0;
            }
            Vec3 roof = com.hexhaki.piece.fleet.Hulls.past(player.m_9236_(), own, head, head.m_82520_(0.0, most + 1.0, 0.0), true);
            return Math.max(0.0, Math.min(most, roof.f_82480_ - head.f_82480_ - 0.8));
        }

        /** What is this near over somebody's eyes is a ceiling, and no yard. */
        private static final double CEILING = 3.2;

        /** How far up {@code player} can go, {@code most} at the most. */
        static double over(ServerPlayer player, double most) {
            Vec3 head = player.m_146892_();
            Vec3 roof = met(player, head, new Vec3(0.0, 1.0, 0.0), most + 1.0);
            return roof == null ? most : Math.max(0.0, Math.min(most, roof.f_82480_ - head.f_82480_ - 0.8));
        }
    }
}
