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
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.bakotsu.BakoForm;
import com.hexhaki.piece.hie.HieSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Bakotsu's moves (5.9.0, reworked in 6.1.2 around speed: dashes that pass through a foe and freeze it, the cut landing a moment
 * later). Every dash, all damage and every collision here on the server, on the ticks the clips strike (BakoForm's *_AT; the form's
 * clips are entered past their slow openings, *_ENTER); the effects drawn by client/bakotsu/BakoMoveFx and bakotsu/BakoArt (soul fire,
 * crystals of ice, freezing crescents, the hands of the dead), the freezing the Ice fruit's own (HieFreeze). Ice forms on what is
 * struck, never along the ground. With the Conqueror's Haki and Ryou on, its lightning out of every
 * strike, and outward from every explosion (ConquerorAura.mixed at the blast).
 *
 * <p>Sized to the giant (BakoForm.SCALE: about 10.5 blocks tall), and aimed where the crosshair is: its camera sits on the line through
 * BakoForm.aimEye along the look, and {@link #aimed} follows that same line, so whatever the crosshair is on is what Absolute Zero
 * strikes.
 *
 * <p>As a human: X the Itsumade's Abyss Teleport (server/ItsuGates), C Frozen Impact, V Phantom Rush, B Glacial Slash, N Underworld
 * Pulse. In its form: X the same gates, C Absolute Zero, V Death's Gallop, B Hell's Stomp, N Frozen Underworld, the bite (LMB) and the
 * hoof slam (RMB), both chilling more with each blow (slowness that stacks).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BakoMoves {
    /** S2CUoFx kinds (client/bakotsu/BakoMoveFx; 600 and 601 are server/BakoServer's). */
    /** The summoning circle: x, y, z its middle (on the ground), size its radius, ticks its life. */
    public static final int CIRCLE = 602;
    /** Phantom Rush: x, y, z where it ends, a where it began, ticks how long it takes. */
    public static final int RUSH = 603;
    /**
     * Glacial Slash: x, y, z where it is thrown from, a its way (unit, the look), bx its speed (blocks a tick), by its roll (radians),
     * size its radius, ticks how long it flies before it breaks (on a wall, or at its reach).
     */
    public static final int SLASH = 604;
    /** Underworld Pulse gathering: x, y, z the feet, ticks how long. */
    public static final int GATHER = 605;
    /** Underworld Pulse let go: x, y, z its middle, size its reach, bx the ticks it spreads over, ticks its life. */
    public static final int PULSE = 606;
    /** Absolute Zero's beam: id 1 begun (ticks its life), 2 where it strikes now (x, y, z), 0 stopped. */
    public static final int BEAM = 607;
    /**
     * Death's Gallop begun: bx its speed (blocks a tick), by how much of it may climb or dive with the look (0 to 1), ticks how long
     * (the galloper's own client carries it).
     */
    public static final int GALLOP = 608;
    /** The cut landing on a body a dash passed through: x, y, z its middle, a the way the dash went (unit), size the body's height. */
    public static final int CUT = 609;
    /** Frozen Underworld's domain: x, y, z its middle, size its radius, ticks its life. */
    public static final int DOMAIN = 610;
    /** The underworld's lightning: from x, y, z onto a. */
    public static final int BOLT = 611;
    /** Absolute Zero's end: x, y, z, size its reach, ticks its life. */
    public static final int BLAST = 613;
    /** Hell's Stomp: x, y, z where the hooves came down, size its reach, bx the ticks it spreads over, ticks its life. */
    public static final int STOMP = 614;
    /** One of the dead's hands under a foe: x, y, z, ax its facing (radians), size, ticks its life. */
    public static final int GRASP = 615;
    /** The bite's frost: x, y, z the jaws, a the facing (flat), size. */
    public static final int BITE = 616;
    /** The hoof slam: x, y, z the hooves, a the facing (flat), size. */
    public static final int SLAM = 617;
    /** Frozen Impact's blast of frost: x, y, z the fist, a its way (unit, the look), size its reach, ticks its life. */
    public static final int CHILL = 618;
    /** The underworld's violet for its lightning. */
    public static final int BOLT_COLOUR = 0x8A3FD8;

    // ---- the human's numbers
    static final int IMPACT_COOL = 100;
    static final int IMPACT_SWING = 4;
    static final double IMPACT_DASH = 4.0;
    static final int IMPACT_HOLD = 50;
    static final float IMPACT_DAMAGE = 9.0F;
    /** Frozen Impact's blast of frost, in the air along the look: its reach, its half angle, its bite, how long it is drawn. */
    static final double CHILL_REACH = 10.0;
    static final double CHILL_HALF = Math.toRadians(32.0);
    static final float CHILL_DAMAGE = 6.0F;
    static final int CHILL_LIFE = 22;
    static final int RUSH_COOL = 100;
    static final double RUSH_LENGTH = 18.0;
    static final int RUSH_TICKS = 8;
    static final int RUSH_FROM = 4;
    static final double RUSH_REACH = 1.8;
    static final float RUSH_DAMAGE = 9.0F;
    /** How long a body the rush passes through stays frozen, and when the cut lands on it after the rush ends (ticks). */
    static final int RUSH_HOLD = 40;
    public static final int CUT_AFTER = 6;
    static final float CUT_DAMAGE = 6.0F;
    /** Glacial Slash: its cooldown, the tick its clip throws it, how fast and far it flies, its radius, its bite and its freeze. */
    static final int SLASH_COOL = 140;
    public static final int SLASH_AT = 6;
    public static final double SLASH_SPEED = 2.4;
    public static final double SLASH_RANGE = 34.0;
    public static final double SLASH_RADIUS = 3.4;
    static final float SLASH_DAMAGE = 12.0F;
    static final int SLASH_HOLD = 50;
    static final int PULSE_COOL = 320;
    public static final int PULSE_GATHER = 8;
    static final double PULSE_RADIUS = 14.0;
    static final int PULSE_SPREAD = 10;
    static final int PULSE_LIFE = 40;
    static final int PULSE_HOLD = 60;
    static final float PULSE_DAMAGE = 10.0F;
    // ---- the form's
    static final int ZERO_COOL = 200;
    /** Where each form move's clip is entered: past its slow opening, so it strikes within about a second of the key. */
    public static final int ZERO_ENTER = 8;
    public static final int GALLOP_ENTER = 16;
    public static final int STOMP_ENTER = 20;
    public static final int SLAM_ENTER = 10;
    /** How far Absolute Zero reaches (blocks). */
    public static final double ZERO_RANGE = 48.0;
    static final double ZERO_REACH = 2.2;
    static final double ZERO_BLOOM = 5.0;
    static final float ZERO_DAMAGE = 5.0F;
    static final int ZERO_FREEZE_AFTER = 8;
    static final int ZERO_HOLD = 60;
    static final double BLAST_RADIUS = 9.0;
    static final float BLAST_DAMAGE = 16.0F;
    static final int BLAST_LIFE = 46;
    static final int GALLOP_COOL = 120;
    static final double GALLOP_LENGTH = 56.0;
    static final double GALLOP_SPEED = GALLOP_LENGTH / BakoForm.GALLOP_TICKS;
    static final double GALLOP_WIDE = 4.5;
    static final float GALLOP_DAMAGE = 14.0F;
    /** How long a trampled body stays frozen before the cut lands on it (ticks after it is trampled) and how far the gallop climbs. */
    static final int TRAMPLE_HOLD = 40;
    static final int TRAMPLE_CUT = 10;
    public static final double GALLOP_CLIMB = 0.55;
    static final int STOMP_COOL = 240;
    static final double STOMP_RADIUS = 22.0;
    static final int STOMP_SPREAD = 14;
    static final int STOMP_LIFE = 70;
    static final int STOMP_HOLD = 60;
    static final float STOMP_DAMAGE = 16.0F;
    static final int UNDERWORLD_COOL = 600;
    static final double UNDERWORLD_RADIUS = 30.0;
    static final int UNDERWORLD_TICKS = 240;
    static final float UNDERWORLD_DAMAGE = 4.0F;
    static final int UNDERWORLD_FREEZE_AFTER = 60;
    static final int UNDERWORLD_HOLD = 40;
    static final int UNDERWORLD_AGAIN = 80;
    static final int GRASP_EVERY = 40;
    static final int GRASP_LIFE = 34;
    static final int GRASP_AT = 8;
    static final int GRASP_HOLD = 24;
    static final float GRASP_DAMAGE = 7.0F;
    static final double GRASP_SIZE = 3.4;
    static final float BITE_DAMAGE = 13.0F;
    static final double BITE_REACH = 3.6;
    static final float SLAM_DAMAGE = 15.0F;
    static final double SLAM_REACH = 4.5;

    static final class State {
        long busyUntil;
        long zeroUntil = -1;
        Vec3 zeroEnd;
        final Map<Integer, Integer> inStream = new HashMap<>();
        final Set<Integer> streamFrozen = new HashSet<>();
        long gallopFrom = -1;
        final Set<Integer> trampled = new HashSet<>();
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    private static final List<Domain> DOMAINS = new ArrayList<>();
    private static int seeds = 1 << 28;

    private BakoMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), id -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return UoMoves.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        UoMoves.cool(player, move, ticks);
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double bz, double size, int ticks) {
        HieMoves.fx(player, kind, id, at, a, bx, by, bz, size, ticks);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    public static void press(ServerPlayer player, int slot) {
        int phase = BakoServer.phase(player);
        if (phase != BakoForm.HUMAN && phase != BakoForm.BAKO) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        boolean form = phase == BakoForm.BAKO;
        if (slot == BakoKit.TELEPORT.slot()) {
            ItsuGates.menu(player); // the Itsumade's Abyss Teleport, its very menu
        } else if (slot == BakoKit.IMPACT.slot()) {
            if (form) {
                absoluteZero(player, s, now);
            } else {
                frozenImpact(player, s, now);
            }
        } else if (slot == BakoKit.RUSH.slot()) {
            if (form) {
                deathsGallop(player, s, now);
            } else {
                phantomRush(player, s, now);
            }
        } else if (slot == BakoKit.SLASH.slot()) {
            if (form) {
                hellsStomp(player, s, now);
            } else {
                glacialSlash(player, s, now);
            }
        } else if (slot == ItsuSaint.N_SLOT) {
            if (form) {
                frozenUnderworld(player, s, now);
            } else {
                underworldPulse(player, s, now);
            }
        }
    }

    /** LMB in its form: the bite, a short lunge and the jaws snapped shut ahead of it. */
    public static void attack(ServerPlayer player) {
        if (!BakoServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        s.busyUntil = now + BakoForm.TICKS[BakoForm.BITE] - 4;
        BakoServer.clip(player, BakoForm.BITE);
        later(player, Math.max(0, BakoForm.BITE_AT - 4), () -> {
            Vec3 f = MaguMoves.flat(player);
            player.m_20334_(f.f_82479_ * 0.7, Math.max(0.0, player.m_20184_().f_82480_), f.f_82481_ * 0.7);
            player.f_19864_ = true;
        });
        later(player, BakoForm.BITE_AT, () -> {
            Vec3 jaws = ahead(player, 4.7, 2.4);
            Vec3 f = MaguMoves.flat(player);
            ItoMoves.sound(player, jaws, BakoServer.BITE, 2.0F, 0.7F);
            ItoMoves.sound(player, jaws, HieSounds.HIT, 1.4F, 0.7F);
            fx(player, BITE, ++seeds, jaws, f, 0, 0, 0, 3.0, 16);
            ShipStrikes.sphere(player, jaws, BITE_REACH, BITE_DAMAGE);
            boolean any = false;
            // from the ground ahead up to the skull: the jaws come down on whatever stands there
            Set<LivingEntity> bitten = new HashSet<>(PikaMoves.foes(player, jaws, BITE_REACH));
            bitten.addAll(PikaMoves.foes(player, mouth(player), BITE_REACH));
            for (LivingEntity body : bitten) {
                MaguMoves.hurt(player, body, BITE_DAMAGE);
                chill(body);
                body.m_20256_(body.m_20184_().m_82549_(f.m_82490_(0.6)).m_82520_(0, 0.3, 0));
                body.f_19864_ = true;
                any = true;
            }
            ConquerorAura.mixed(player, jaws, any ? 3.0 : 2.0, any ? 8 : 5, -1.0);
        });
    }

    /** RMB in its form: the hoof slam, both front hooves down and ice thrust up out of the ground ahead of them. */
    public static void use(ServerPlayer player) {
        if (!BakoServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        s.busyUntil = now + BakoForm.TICKS[BakoForm.HOOF_SLAM] - 4 - SLAM_ENTER;
        BakoServer.clip(player, BakoForm.HOOF_SLAM, SLAM_ENTER);
        BakoServer.hold(player, BakoForm.SLAM_AT + 4 - SLAM_ENTER);
        later(player, BakoForm.SLAM_AT - SLAM_ENTER, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 guess = ahead(player, 3.9, 0.0);
            Vec3 g = MaguMoves.ground(level, guess.m_82520_(0, 1.5, 0), 1.0, 4.0);
            Vec3 hooves = g != null ? g : guess;
            Vec3 f = MaguMoves.flat(player);
            fx(player, SLAM, ++seeds, hooves, f, 0, 0, 0, 3.0, 26);
            ItoMoves.sound(player, hooves, BakoServer.HOOF, 2.6F, 0.5F);
            ItoMoves.sound(player, hooves, HieSounds.CRACK, 1.8F, 0.7F);
            Impact.quake(level, hooves, 26.0, 0.5F, 10);
            ShipStrikes.sphere(player, hooves, SLAM_REACH, SLAM_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, hooves.m_82520_(0, 1.0, 0), SLAM_REACH)) {
                MaguMoves.hurt(player, body, SLAM_DAMAGE);
                chill(body);
                Vec3 out = flatAway(hooves, body);
                body.m_20256_(body.m_20184_().m_82549_(out.m_82490_(0.8)).m_82520_(0, 0.45, 0));
                body.f_19864_ = true;
            }
            ConquerorAura.mixed(player, hooves.m_82520_(0, 0.8, 0), 4.0, 10, -0.2);
        });
    }

    /** The bite and the slam chill a little more each time (slowness one stronger, up to IV, three seconds). */
    static void chill(LivingEntity body) {
        MobEffectInstance had = body.m_21124_(MobEffects.f_19597_);
        int amp = had == null ? 0 : Math.min(3, had.m_19564_() + 1);
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 60, amp, false, true, true));
    }

    // ------------------------------------------------------------------------------------------------------ C: Frozen Impact

    /**
     * Right arm back, a 4-block dash, the swing: everyone 5 ahead and 3 wide frozen solid, and a blast of frost thrown out of the fist
     * along the look (in the air, 10 blocks, 64 degrees across): everyone it catches hurt and slowed, the frost forming on them.
     */
    static void frozenImpact(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.IMPACT)) {
            return;
        }
        cool(player, BakoKit.IMPACT, IMPACT_COOL);
        s.busyUntil = now + 15;
        ItoMoves.animate(player, "bako_impact");
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FORM, 0.9F, 0.8F);
        later(player, IMPACT_SWING, () -> {
            Vec3 from = player.m_20182_();
            Vec3 way = MaguMoves.flat(player);
            Vec3 to = PikaMoves.room(player, from, from.m_82549_(way.m_82490_(IMPACT_DASH)));
            fx(player, HieMoves.SLIDE, -1, to, from, 4, 0, 0, 0, 2);
            ItoMoves.sound(player, from, "piece.uo.gust", 0.8F, 1.3F);
            later(player, 2, () -> {
                Vec3 at = player.m_20182_();
                Vec3 f = MaguMoves.flat(player);
                Vec3 look = player.m_20154_();
                Vec3 hand = MaguMoves.fist(player).m_82549_(f.m_82490_(0.4));
                fx(player, CHILL, ++seeds, hand, look, 0, 0, 0, CHILL_REACH, CHILL_LIFE);
                HieMoves.burst(player, hand, 1.0, 0.6, 0);
                ItoMoves.sound(player, hand, HieSounds.FREEZE, 1.4F, 0.9F);
                ItoMoves.sound(player, hand, HieSounds.HIT, 1.0F, 0.8F);
                ItoMoves.sound(player, hand.m_82549_(look.m_82490_(5.0)), HieSounds.FROST, 1.4F, 1.2F);
                ShipStrikes.sphere(player, at.m_82549_(f.m_82490_(2.5)).m_82520_(0, 1.0, 0), 2.5, IMPACT_DAMAGE);
                Set<Integer> frozen = new HashSet<>();
                for (LivingEntity body : inBox(player, at, f, 0.0, 5.0, 1.5)) {
                    MaguMoves.hurt(player, body, IMPACT_DAMAGE);
                    HieFreeze.freeze(player, body, IMPACT_HOLD, false);
                    HieMoves.fx(player, HieMoves.SHATTER, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, 0, 0.8, 0);
                    frozen.add(body.m_19879_());
                }
                // the blast: everyone in its cone hurt and slowed as it reaches them, the frost forming on each
                for (LivingEntity body : PikaMoves.foes(player, hand.m_82549_(look.m_82490_(CHILL_REACH * 0.5)), CHILL_REACH * 0.6)) {
                    Vec3 d = StyleCombat.middle(body).m_82546_(hand);
                    double along = d.m_82526_(look);
                    double off = d.m_82546_(look.m_82490_(along)).m_82553_();
                    if (along < 0.3 || along > CHILL_REACH + 1.0 || Math.atan2(off, along) > CHILL_HALF || frozen.contains(body.m_19879_())) {
                        continue;
                    }
                    int delay = (int) Math.round(along / CHILL_REACH * 3.0);
                    later(player, delay, () -> {
                        MaguMoves.hurt(player, body, CHILL_DAMAGE);
                        body.m_20256_(body.m_20184_().m_82549_(look.m_82490_(0.5)).m_82520_(0, 0.2, 0));
                        body.f_19864_ = true;
                        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 80, 2, false, true, true));
                        HieMoves.fx(player, HieMoves.SHATTER, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, 0, 0.6, 0);
                    });
                }
                ConquerorAura.mixed(player, hand, 2.5, 8, -1.0);
                later(player, 3, () -> ConquerorAura.mixed(player, hand.m_82549_(look.m_82490_(CHILL_REACH * 0.7)), 3.0, 8, -1.0));
            });
        });
    }

    // ------------------------------------------------------------------------------------------------------ V: Phantom Rush

    /**
     * Arms swept back, 18 blocks along the look in 8 ticks, straight through whoever stands there: everyone within 1.8 of the path
     * struck and frozen where they stand as it passes; ghosts left behind; and a moment after the rush ends the cut lands on every body
     * it passed through, breaking the ice.
     */
    static void phantomRush(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.RUSH)) {
            return;
        }
        cool(player, BakoKit.RUSH, RUSH_COOL);
        s.busyUntil = now + RUSH_FROM + RUSH_TICKS + 8;
        ItoMoves.animate(player, "bako_rush");
        later(player, RUSH_FROM, () -> {
            Vec3 from = player.m_20182_();
            Vec3 way = MaguMoves.flat(player);
            Vec3 to = PikaMoves.room(player, from, from.m_82549_(way.m_82490_(RUSH_LENGTH)));
            int ticks = Math.max(2, (int) Math.round(RUSH_TICKS * to.m_82554_(from) / RUSH_LENGTH));
            fx(player, HieMoves.SLIDE, -1, to, from, 6, 0, 0, 0, ticks);
            fx(player, RUSH, ++seeds, to, from, 0, 0, 0, 0, ticks);
            ItoMoves.sound(player, from, "piece.uo.gust", 1.6F, 0.6F);
            ItoMoves.sound(player, from, ItsuServer.VANISH, 1.0F, 1.1F);
            player.f_19789_ = 0.0F;
            List<LivingEntity> passed = new ArrayList<>();
            Set<Integer> struck = new HashSet<>();
            for (int k = 1; k <= ticks; k++) {
                Vec3 at = from.m_82549_(to.m_82546_(from).m_82490_(k / (double) ticks)).m_82520_(0, 1.0, 0);
                later(player, k, () -> {
                    ShipStrikes.sphere(player, at, RUSH_REACH, RUSH_DAMAGE);
                    for (LivingEntity body : PikaMoves.foes(player, at, RUSH_REACH)) {
                        if (struck.add(body.m_19879_())) {
                            MaguMoves.hurt(player, body, RUSH_DAMAGE);
                            HieFreeze.freeze(player, body, RUSH_HOLD, false);
                            HieMoves.fx(player, HieMoves.SHATTER, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, 0, 0.7, 0);
                            ItoMoves.sound(player, body.m_20182_(), HieSounds.FREEZE, 1.0F, 1.2F);
                            passed.add(body);
                        }
                    }
                });
            }
            later(player, ticks, () -> {
                ItoMoves.animate(player, "bako_rush_end");
                Vec3 end = player.m_20182_().m_82520_(0, 1.0, 0);
                ItoMoves.sound(player, end, HieSounds.FROST, 1.0F, 0.9F);
                ConquerorAura.mixed(player, end.m_82549_(way.m_82490_(0.8)), 2.2, 6, -1.0);
            });
            later(player, ticks + CUT_AFTER, () -> {
                for (LivingEntity body : passed) {
                    cut(player, body, way, CUT_DAMAGE, 0.35);
                }
            });
        });
    }

    /**
     * The cut landing on {@code body} after a dash passed through it ({@code way} the dash's): a white slash across it, the blow, and
     * the ice it was frozen in breaking (HieFreeze.smash); thrown on along the dash and {@code up}.
     */
    static void cut(ServerPlayer player, LivingEntity body, Vec3 way, float damage, double up) {
        if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
            return;
        }
        Vec3 mid = StyleCombat.middle(body);
        fx(player, CUT, ++seeds, mid, way, 0, 0, 0, Math.max(1.2, body.m_20206_()), 14);
        ItoMoves.sound(player, mid, HieSounds.SHATTER, 1.3F, 1.1F);
        ItoMoves.sound(player, mid, HieSounds.HIT, 1.2F, 0.7F);
        boolean smashed = HieFreeze.smash(player, body);
        MaguMoves.hurt(player, body, damage);
        if (!smashed) {
            body.m_20256_(body.m_20184_().m_82549_(way.m_82490_(0.5)).m_82520_(0, up, 0));
            body.f_19864_ = true;
        }
        ConquerorAura.mixed(player, mid, 2.0, 6, -1.0);
    }

    // ------------------------------------------------------------------------------------------------------ B: Glacial Slash

    /**
     * The right arm swept across: a freezing crescent thrown along the look (up or down with it, in the air on its own line), flying
     * 34 blocks in about half a second and cutting through everyone it passes, each hurt and frozen solid; it breaks on the first
     * wall in a burst of frost.
     */
    static void glacialSlash(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.SLASH)) {
            return;
        }
        cool(player, BakoKit.SLASH, SLASH_COOL);
        s.busyUntil = now + SLASH_AT + 8;
        ItoMoves.animate(player, "bako_slash");
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FORM, 1.0F, 1.1F);
        later(player, SLASH_AT, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 look = player.m_20154_();
            Vec3 from = player.m_20299_(1.0F).m_82520_(0, -0.35, 0).m_82549_(look.m_82490_(1.2));
            Vec3 far = from.m_82549_(look.m_82490_(SLASH_RANGE));
            BlockHitResult wall = level.m_45547_(new ClipContext(from, far, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            boolean broke = wall.m_6662_() == HitResult.Type.BLOCK;
            double reach = broke ? wall.m_82450_().m_82554_(from) : SLASH_RANGE;
            int ticks = Math.max(1, (int) Math.ceil(reach / SLASH_SPEED));
            double roll = 0.18;
            fx(player, SLASH, ++seeds, from, look, SLASH_SPEED, roll, 0, SLASH_RADIUS, ticks);
            ItoMoves.sound(player, from, "piece.uo.gust", 1.8F, 1.4F);
            ItoMoves.sound(player, from, HieSounds.AGE, 1.4F, 1.3F);
            ConquerorAura.mixed(player, from, 2.0, 6, -1.0);
            Set<Integer> struck = new HashSet<>();
            for (int k = 1; k <= ticks; k++) {
                double out = Math.min(reach, SLASH_SPEED * k);
                double back = Math.min(reach, SLASH_SPEED * (k - 1));
                later(player, k, () -> {
                    // the crescent's sweep this tick: every body within its radius of the stretch it crossed
                    Vec3 a = from.m_82549_(look.m_82490_(back));
                    Vec3 b = from.m_82549_(look.m_82490_(out));
                    ShipStrikes.sphere(player, b, SLASH_RADIUS * 0.7, SLASH_DAMAGE);
                    for (LivingEntity body : PikaMoves.foes(player, a.m_82549_(b).m_82490_(0.5), SLASH_RADIUS + SLASH_SPEED)) {
                        Vec3 p = StyleCombat.middle(body);
                        double along = Math.max(back, Math.min(out, p.m_82546_(from).m_82526_(look)));
                        if (p.m_82554_(from.m_82549_(look.m_82490_(along))) > SLASH_RADIUS + body.m_20205_() * 0.5 || !struck.add(body.m_19879_())) {
                            continue;
                        }
                        MaguMoves.hurt(player, body, SLASH_DAMAGE);
                        HieFreeze.freeze(player, body, SLASH_HOLD, false);
                        fx(player, CUT, ++seeds, p, look, 0, 0, 0, Math.max(1.2, body.m_20206_()), 14);
                        ItoMoves.sound(player, p, HieSounds.FREEZE, 1.3F, 1.0F);
                        ConquerorAura.mixed(player, p, 2.2, 6, -1.0);
                    }
                });
            }
            if (broke) {
                Vec3 end = from.m_82549_(look.m_82490_(Math.max(0.0, reach - 0.4)));
                later(player, ticks, () -> {
                    HieMoves.burst(player, end, 1.6, 0.8, 0);
                    ItoMoves.sound(player, end, HieSounds.SHATTER, 1.6F, 0.9F);
                    ConquerorAura.mixed(player, end, 3.0, 8, -0.2);
                });
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ N: Underworld Pulse

    /** Arms out, a second's gathering standing still, then a shockwave 14 round: thrown back, frozen for 3 seconds. */
    static void underworldPulse(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.PULSE)) {
            return;
        }
        cool(player, BakoKit.PULSE, PULSE_COOL);
        s.busyUntil = now + PULSE_GATHER + PULSE_SPREAD + 6;
        ItoMoves.animate(player, "bako_pulse");
        BakoServer.hold(player, PULSE_GATHER + 4);
        ServerLevel level0 = (ServerLevel) player.m_9236_();
        Vec3 g0 = MaguMoves.ground(level0, player.m_20182_().m_82520_(0, 0.5, 0), 0.5, 3.0);
        fx(player, GATHER, ++seeds, g0 != null ? g0 : player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, PULSE_GATHER);
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FROST, 1.4F, 0.6F);
        ItoMoves.sound(player, player.m_20182_(), ItsuServer.GATE_HUM, 1.2F, 0.7F);
        later(player, PULSE_GATHER, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 at = player.m_20182_();
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 0.5, 0), 0.5, 3.0);
            Vec3 centre = g != null ? g : at;
            fx(player, PULSE, ++seeds, centre, Vec3.f_82478_, PULSE_SPREAD, 0, 0, PULSE_RADIUS, PULSE_LIFE);
            ItoMoves.sound(player, at, ItsuServer.THROWN, 2.4F, 0.7F);
            ItoMoves.sound(player, at, HieSounds.FREEZE, 2.0F, 0.6F);
            ItoMoves.sound(player, at, HieSounds.SHATTER, 1.6F, 0.7F);
            Impact.quake(level, at, 36.0, 0.6F, 14);
            ConquerorAura.mixed(player, at.m_82520_(0, 1.0, 0), 4.0, 10, -1.0);
            for (int k = 0; k < 5; k++) {
                double a = k * Math.PI * 0.4 + level.m_213780_().m_188500_() * 1.0;
                double r = PULSE_RADIUS * (0.45 + 0.45 * level.m_213780_().m_188500_());
                Vec3 spot = centre.m_82520_(Math.cos(a) * r, 0.2, Math.sin(a) * r);
                later(player, (int) Math.round(PULSE_SPREAD * r / PULSE_RADIUS), () -> HieMoves.fx(player, BOLT, 0,
                    spot.m_82520_(0, 8.0 + level.m_213780_().m_188500_() * 4.0, 0), spot, 0, 0, 0, 0, 0));
            }
            wave(player, centre, PULSE_RADIUS, PULSE_SPREAD, PULSE_DAMAGE, (body, out) -> {
                body.m_20256_(out.m_82490_(1.3).m_82520_(0, 0.45, 0));
                body.f_19864_ = true;
                later(player, 10, () -> HieFreeze.freeze(player, body, PULSE_HOLD, false));
            });
        });
    }

    /** What a shockwave does to a body it reaches ({@code out}: flat, away from its middle). */
    interface Reached {
        void hit(LivingEntity body, Vec3 out);
    }

    /** A shockwave out of {@code at} reaching {@code radius} over {@code ticks}: each body hurt once as its front passes it. */
    static void wave(ServerPlayer player, Vec3 at, double radius, int ticks, float damage, Reached reached) {
        Set<Integer> done = new HashSet<>();
        for (int k = 1; k <= ticks; k++) {
            double r = radius * k / ticks;
            later(player, k - 1, () -> {
                for (LivingEntity body : PikaMoves.foes(player, at.m_82520_(0, 1.0, 0), r)) {
                    if (done.add(body.m_19879_())) {
                        MaguMoves.hurt(player, body, damage);
                        reached.hit(body, flatAway(at, body));
                    }
                }
                ShipStrikes.sphere(player, at, r, damage * 0.5F);
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------ C (form): Absolute Zero

    /**
     * The jaws open and a freezing beam shoots out of them onto whatever the crosshair is on (48 blocks at most), turned with the look,
     * the body held where it stands: everyone on its line or round where it strikes hurt every 4 ticks and frozen solid after 8; at its
     * end everything there bursts. Ice forms only where it strikes now (its star of ice, client/bakotsu/BakoMoveFx), never left along
     * the ground it swept.
     */
    static void absoluteZero(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.ZERO)) {
            return;
        }
        cool(player, BakoKit.ZERO, ZERO_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.ABSOLUTE_ZERO] - 6 - ZERO_ENTER;
        s.zeroUntil = now + BakoForm.ZERO_FROM - ZERO_ENTER + BakoForm.ZERO_TICKS;
        s.zeroEnd = null;
        s.inStream.clear();
        s.streamFrozen.clear();
        BakoServer.clip(player, BakoForm.ABSOLUTE_ZERO, ZERO_ENTER);
        BakoServer.hold(player, BakoForm.TICKS[BakoForm.ABSOLUTE_ZERO] - 8 - ZERO_ENTER);
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FROST, 1.6F, 0.6F);
        later(player, BakoForm.ZERO_FROM - ZERO_ENTER, () -> {
            fx(player, BEAM, 1, mouth(player), Vec3.f_82478_, 0, 0, 0, ZERO_RANGE, BakoForm.ZERO_TICKS);
            ItoMoves.sound(player, mouth(player), HieSounds.AGE, 2.4F, 0.7F);
            ItoMoves.sound(player, mouth(player), HieSounds.FREEZE, 2.0F, 0.5F);
        });
    }

    /** One tick of the beam: from the jaws onto the crosshair's point, the line and the bloom where it strikes. */
    static void beamTick(ServerPlayer player, State s, long now) {
        long t = now - (s.zeroUntil - BakoForm.ZERO_TICKS);
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 from = mouth(player);
        Vec3 end = struck(player, from, ZERO_RANGE);
        s.zeroEnd = end;
        if (t % 2 == 0) {
            fx(player, BEAM, 2, end, Vec3.f_82478_, 0, 0, 0, 0, 0);
        }
        boolean hurts = t % 4 == 0;
        Vec3 line = end.m_82546_(from);
        double len = Math.max(1.0E-3, line.m_82553_());
        Vec3 way = line.m_82490_(1.0 / len);
        for (LivingEntity body : PikaMoves.foes(player, from.m_82549_(line.m_82490_(0.5)), len * 0.5 + ZERO_BLOOM)) {
            Vec3 p = StyleCombat.middle(body).m_82546_(from);
            double along = p.m_82526_(way);
            boolean onLine = along >= 0.0 && along <= len && p.m_82546_(way.m_82490_(along)).m_82553_() <= ZERO_REACH + body.m_20205_() * 0.5;
            boolean inBloom = StyleCombat.middle(body).m_82554_(end) <= ZERO_BLOOM + body.m_20205_() * 0.5;
            if (!onLine && !inBloom) {
                continue;
            }
            int id = body.m_19879_();
            int in = s.inStream.merge(id, 1, Integer::sum);
            if (hurts) {
                MaguMoves.hurt(player, body, ZERO_DAMAGE);
            }
            if (in >= ZERO_FREEZE_AFTER && s.streamFrozen.add(id)) {
                HieFreeze.freeze(player, body, ZERO_HOLD, false);
                ConquerorAura.mixed(player, StyleCombat.middle(body), 2.0, 6, -1.0);
            }
        }
        if (hurts) {
            ShipStrikes.sphere(player, end, 3.0, ZERO_DAMAGE);
        }
        if (t % 6 == 0) {
            ItoMoves.sound(player, end, HieSounds.CRACK, 1.2F, 0.9F + level.m_213780_().m_188501_() * 0.3F);
        }
        if (t % 6 == 0) {
            ConquerorAura.mixed(player, end, 2.6, 5, -0.4);
        }
    }

    /** Absolute Zero's end where it last struck: a blast of frost and soul fire, and everything it froze there breaking. */
    static void zeroBlast(ServerPlayer player, Vec3 end) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 g = MaguMoves.ground(level, end.m_82520_(0, 1.0, 0), 2.0, 6.0);
        Vec3 at = g != null ? g : end;
        fx(player, BLAST, ++seeds, at, Vec3.f_82478_, 0, 0, 0, BLAST_RADIUS, BLAST_LIFE);
        ItoMoves.sound(player, at, HieSounds.SHATTER, 2.6F, 0.6F);
        ItoMoves.sound(player, at, "piece.gura.quake", 2.0F, 1.1F);
        Impact.quake(level, at, 40.0, 0.7F, 14);
        ConquerorAura.mixed(player, at.m_82520_(0, 1.0, 0), BLAST_RADIUS * 0.6, 14, -0.2);
        ShipStrikes.sphere(player, at, BLAST_RADIUS * 0.6, BLAST_DAMAGE);
        for (LivingEntity body : PikaMoves.foes(player, at.m_82520_(0, 1.0, 0), BLAST_RADIUS)) {
            boolean frozen = HieFreeze.frozen(body);
            MaguMoves.hurt(player, body, frozen ? BLAST_DAMAGE * 1.5F : BLAST_DAMAGE);
            Vec3 out = flatAway(at, body);
            body.m_20256_(out.m_82490_(0.9).m_82520_(0, 0.9, 0));
            body.f_19864_ = true;
            if (frozen) {
                HieMoves.fx(player, HieMoves.SHATTER, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, 0, 1.2, 0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ V (form): Death's Gallop

    /**
     * Rear back and gallop 56 blocks in a second and a half along the look, up into the air and down with it as the look goes (its own
     * client carries it; ghosts of the horse left behind, nothing on the ground): whoever is in the way trampled and frozen where they
     * stand, and half a second later the cut lands on each, breaking the ice and throwing it up.
     */
    static void deathsGallop(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.GALLOP)) {
            return;
        }
        cool(player, BakoKit.GALLOP, GALLOP_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.DEATHS_GALLOP] - 4 - GALLOP_ENTER;
        s.gallopFrom = now + BakoForm.GALLOP_FROM - GALLOP_ENTER;
        s.trampled.clear();
        BakoServer.clip(player, BakoForm.DEATHS_GALLOP, GALLOP_ENTER);
        BakoServer.hold(player, BakoForm.GALLOP_FROM - GALLOP_ENTER);
        ItoMoves.sound(player, player.m_20182_(), BakoServer.ROAR, 2.0F, 1.1F);
        later(player, BakoForm.GALLOP_FROM - GALLOP_ENTER, () -> {
            player.m_21195_(MobEffects.f_19597_);
            fx(player, GALLOP, 0, player.m_20182_(), Vec3.f_82478_, GALLOP_SPEED, GALLOP_CLIMB, 0, 0, BakoForm.GALLOP_TICKS);
            ItoMoves.sound(player, player.m_20182_(), "piece.uo.gust", 2.0F, 0.5F);
        });
    }

    static void gallopTick(ServerPlayer player, State s, long now) {
        long t = now - s.gallopFrom;
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 at = player.m_20182_();
        Vec3 way = MaguMoves.flat(player);
        player.f_19789_ = 0.0F; // a gallop through the air is no fall
        if (t % 4 == 0) {
            ItoMoves.sound(player, at, BakoServer.HOOF, 2.2F, 0.55F + 0.05F * (t % 3));
        }
        if (t % 8 == 0 && player.m_20096_()) {
            Impact.quake(level, at, 22.0, 0.25F, 6);
        }
        ShipStrikes.sphere(player, at.m_82520_(0, 2.0, 0), GALLOP_WIDE, GALLOP_DAMAGE);
        for (LivingEntity body : PikaMoves.foes(player, at.m_82520_(0, 2.0, 0), GALLOP_WIDE)) {
            if (s.trampled.add(body.m_19879_())) {
                MaguMoves.hurt(player, body, GALLOP_DAMAGE);
                HieFreeze.freeze(player, body, TRAMPLE_HOLD, false);
                HieMoves.fx(player, HieMoves.SHATTER, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, 0, 0.9, 0);
                ItoMoves.sound(player, body.m_20182_(), HieSounds.HIT, 1.4F, 0.6F);
                ItoMoves.sound(player, body.m_20182_(), HieSounds.FREEZE, 1.2F, 0.9F);
                ConquerorAura.mixed(player, StyleCombat.middle(body), 2.4, 7, -1.0);
                later(player, TRAMPLE_CUT, () -> cut(player, body, way, CUT_DAMAGE, 0.9));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ B (form): Hell's Stomp

    /**
     * Rear up and slam both front hooves down: a crater under them and a shockwave 22 round over 14 ticks, everyone it reaches thrown
     * 10 up, slowed and frozen where they land (the ice forms on them, never along the ground).
     */
    static void hellsStomp(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.STOMP)) {
            return;
        }
        cool(player, BakoKit.STOMP, STOMP_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.HELLS_STOMP] - 4 - STOMP_ENTER;
        BakoServer.clip(player, BakoForm.HELLS_STOMP, STOMP_ENTER);
        BakoServer.hold(player, BakoForm.TICKS[BakoForm.HELLS_STOMP] - 6 - STOMP_ENTER);
        ItoMoves.sound(player, player.m_20182_(), BakoServer.ROAR, 2.6F, 0.8F);
        later(player, BakoForm.STOMP_AT - STOMP_ENTER, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 at = ahead(player, 3.2, 0.0);
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 1.5, 0), 1.0, 4.0);
            Vec3 centre = g != null ? g : at;
            fx(player, STOMP, ++seeds, centre, Vec3.f_82478_, STOMP_SPREAD, 0, 0, STOMP_RADIUS, STOMP_LIFE);
            ItoMoves.sound(player, centre, "piece.gura.quake", 3.0F, 0.7F);
            ItoMoves.sound(player, centre, HieSounds.SHATTER, 2.4F, 0.55F);
            ItoMoves.sound(player, centre, BakoServer.HOOF, 3.0F, 0.45F);
            Impact.quake(level, centre, 64.0, 1.0F, 26);
            ConquerorAura.mixed(player, centre.m_82520_(0, 0.8, 0), 6.0, 14, -0.2);
            // the underworld's lightning falling on the field as the shock passes
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI * 2.0 / 8 + level.m_213780_().m_188500_() * 0.5;
                double r = STOMP_RADIUS * (0.35 + 0.55 * level.m_213780_().m_188500_());
                Vec3 spot = centre.m_82520_(Math.cos(a) * r, 0.0, Math.sin(a) * r);
                Vec3 ground = MaguMoves.ground(level, spot.m_82520_(0, 2.0, 0), 1.0, 5.0);
                Vec3 strike = ground != null ? ground : spot;
                int delay = (int) Math.round(STOMP_SPREAD * r / STOMP_RADIUS);
                later(player, delay, () -> HieMoves.fx(player, BOLT, 0, strike.m_82520_(0, 10.0 + level.m_213780_().m_188500_() * 5.0, 0),
                    strike, 0, 0, 0, 0, 0));
            }
            List<LivingEntity> flying = new ArrayList<>();
            wave(player, centre, STOMP_RADIUS, STOMP_SPREAD, STOMP_DAMAGE, (body, out) -> {
                body.m_20256_(new Vec3(out.f_82479_ * 0.35, 1.45, out.f_82481_ * 0.35));
                body.f_19864_ = true;
                body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 120, 2, false, true, true));
                flying.add(body);
            });
            // frozen where each lands (looked for over the next three seconds)
            for (int k = 8; k <= 70; k += 2) {
                later(player, k, () -> flying.removeIf(body -> {
                    if (!body.m_6084_()) {
                        return true;
                    }
                    if (body.m_20096_()) {
                        HieFreeze.freeze(player, body, STOMP_HOLD, false);
                        HieMoves.fx(player, HieMoves.SHATTER, 0, body.m_20182_().m_82520_(0, 0.2, 0), Vec3.f_82478_, 0, 0, 0, 0.9, 0);
                        return true;
                    }
                    return false;
                }));
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ N (form): Frozen Underworld

    /** The head raised, a roar, and the underworld opens where it stands: a domain 30 round for 12 seconds. */
    static void frozenUnderworld(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.UNDERWORLD)) {
            return;
        }
        cool(player, BakoKit.UNDERWORLD, UNDERWORLD_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.FROZEN_UNDERWORLD] - 6;
        BakoServer.clip(player, BakoForm.FROZEN_UNDERWORLD);
        BakoServer.hold(player, BakoForm.UNDERWORLD_AT + 4);
        circle(player, player.m_20182_(), 7.0, BakoForm.UNDERWORLD_AT + 6);
        ItoMoves.sound(player, player.m_20182_(), ItsuServer.GATE_FORM, 1.8F, 0.6F);
        later(player, BakoForm.UNDERWORLD_AT, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 feet = player.m_20182_();
            Vec3 g = MaguMoves.ground(level, feet.m_82520_(0, 0.5, 0), 0.5, 3.0);
            Vec3 at = g != null ? g : feet;
            ItoMoves.sound(player, at, BakoServer.ROAR, 3.4F, 0.85F);
            ItoMoves.sound(player, at, ItsuServer.GATE_GO, 2.6F, 0.55F);
            Impact.quake(level, at, 48.0, 0.6F, 18);
            fx(player, DOMAIN, ++seeds, at, Vec3.f_82478_, 0, 0, 0, UNDERWORLD_RADIUS, UNDERWORLD_TICKS);
            ConquerorAura.mixed(player, at.m_82520_(0, 3.0, 0), 6.0, 14, -1.0);
            DOMAINS.add(new Domain(player, level, at, now(player)));
        });
    }

    /**
     * One Frozen Underworld: whoever is in it hurt every second, slowed more the longer, frozen after three seconds in it; every two
     * seconds a hand of the dead comes up under each foe in it and grips it fast; the underworld's lightning falls inside it.
     */
    static final class Domain {
        final ServerPlayer user;
        final ServerLevel level;
        final Vec3 at;
        final long from;
        final Map<Integer, Integer> inside = new HashMap<>();
        final Map<Integer, Long> again = new HashMap<>();

        Domain(ServerPlayer user, ServerLevel level, Vec3 at, long from) {
            this.user = user;
            this.level = level;
            this.at = at;
            this.from = from;
        }

        /** One tick; false once it is over. */
        boolean tick(long now) {
            long t = now - this.from;
            if (t > UNDERWORLD_TICKS || !this.user.m_6084_() || this.user.m_9236_() != this.level) {
                return false;
            }
            Set<Integer> seen = new HashSet<>();
            int hands = 0;
            for (LivingEntity body : PikaMoves.foes(this.user, this.at, UNDERWORLD_RADIUS)) {
                if (Math.abs(body.m_20186_() - this.at.f_82480_) > 14.0) {
                    continue;
                }
                int id = body.m_19879_();
                seen.add(id);
                int in = this.inside.merge(id, 1, Integer::sum);
                if (t % 20 == 0) {
                    MaguMoves.hurt(this.user, body, UNDERWORLD_DAMAGE);
                }
                // slowness that grows: I, then II after a second, III after two
                body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 25, Math.min(2, in / 20), false, true, true));
                Long next = this.again.get(id);
                if (in >= UNDERWORLD_FREEZE_AFTER && (next == null || now >= next)) {
                    HieFreeze.freeze(this.user, body, UNDERWORLD_HOLD, false);
                    this.again.put(id, now + UNDERWORLD_HOLD + UNDERWORLD_AGAIN);
                    this.inside.put(id, 0);
                    ConquerorAura.mixed(this.user, StyleCombat.middle(body), 1.8, 5, -1.0);
                }
                if (t % GRASP_EVERY == 20 && hands < 8) {
                    hands++;
                    grasp(body);
                }
            }
            this.inside.keySet().retainAll(seen); // three seconds in a row: leaving it starts the count again
            if (t % 9 == 0) {
                double a = this.level.m_213780_().m_188500_() * Math.PI * 2.0;
                double r = 4.0 + this.level.m_213780_().m_188500_() * (UNDERWORLD_RADIUS - 5.0);
                Vec3 to = this.at.m_82520_(Math.cos(a) * r, 0.2, Math.sin(a) * r);
                HieMoves.fx(this.user, BOLT, 0, to.m_82520_(0, 9.0 + this.level.m_213780_().m_188500_() * 6.0, 0), to, 0, 0, 0, 0, 0);
            }
            return true;
        }

        /** A hand of the dead up out of the ground under {@code body}: gripped fast and crushed. */
        void grasp(LivingEntity body) {
            Vec3 feet = body.m_20182_();
            Vec3 g = MaguMoves.ground(this.level, feet.m_82520_(0, 0.5, 0), 0.5, 3.0);
            Vec3 spot = g != null ? g : feet;
            double yaw = Math.atan2(this.at.f_82479_ - spot.f_82479_, this.at.f_82481_ - spot.f_82481_);
            HieMoves.fx(this.user, GRASP, ++seeds, spot, new Vec3(yaw, 0, 0), 0, 0, 0, GRASP_SIZE, GRASP_LIFE);
            ItoMoves.sound(this.user, spot, HieSounds.CRACK, 1.4F, 0.6F);
            HieMoves.later(this.user, GRASP_AT, () -> {
                if (!body.m_6084_() || body.m_20182_().m_82554_(spot) > 2.5) {
                    return; // it got away before the fingers closed
                }
                MaguMoves.hurt(this.user, body, GRASP_DAMAGE);
                ItoMoves.sound(this.user, spot, BakoServer.BITE, 1.2F, 0.5F);
                if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
                    return; // a boss is crushed, never held
                }
                body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, GRASP_HOLD, 9, false, true, true));
                body.m_20256_(Vec3.f_82478_);
                body.f_19864_ = true;
                if (body instanceof Mob mob) {
                    mob.m_21573_().m_26573_();
                }
                if (body instanceof ServerPlayer caught) {
                    PieceNetwork.sendTo(caught, new S2CLock(GRASP_HOLD));
                }
            });
        }
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** The summoning circle {@code radius} round under {@code at} for {@code ticks}. */
    static void circle(ServerPlayer player, Vec3 at, double radius, int ticks) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 0.5, 0), 0.5, 3.0);
        fx(player, CIRCLE, ++seeds, g != null ? g : at, Vec3.f_82478_, 0, 0, 0, radius, ticks);
    }

    /** Where its jaws are in its form (the skull's place in its model, turned with the body). */
    static Vec3 mouth(ServerPlayer player) {
        return ahead(player, 4.6, 5.75);
    }

    /** {@code out} model units ahead of the player (flat) and {@code up} over its feet, at its size (BakoForm.SCALE). */
    static Vec3 ahead(ServerPlayer player, double out, double up) {
        return player.m_20182_().m_82549_(MaguMoves.flat(player).m_82490_(out * BakoForm.SCALE)).m_82520_(0, up * BakoForm.SCALE, 0);
    }

    /**
     * The point under the crosshair: along the look from the aim's eye (BakoForm.aimEye, the line the camera sits on; kept off any block
     * between the eye and it, as the camera is), the first foe or block within {@code range}, or the line's end.
     */
    static Vec3 aimed(ServerPlayer player, double range) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 eye = player.m_20299_(1.0F);
        Vec3 feet = player.m_20182_();
        double[] a = new double[3];
        BakoForm.aimEye(feet.f_82479_, feet.f_82480_, feet.f_82481_, player.m_146908_(), a);
        Vec3 origin = off(player, eye, new Vec3(a[0], a[1], a[2]));
        Vec3 end = origin.m_82549_(player.m_20154_().m_82490_(range));
        BlockHitResult wall = level.m_45547_(new ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 to = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : end;
        double best = 1.0;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(origin, to).m_82400_(1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            double along = WaterServer.closest(origin, to, StyleCombat.middle(body));
            Vec3 point = origin.m_82549_(to.m_82546_(origin).m_82490_(along));
            if (along < best && body.m_20191_().m_82400_(0.6).m_82390_(point)) {
                best = along;
            }
        }
        return origin.m_82549_(to.m_82546_(origin).m_82490_(best));
    }

    /** {@code to}, or short of the first block on the way to it from {@code from} (as the camera is kept off a wall). */
    static Vec3 off(ServerPlayer player, Vec3 from, Vec3 to) {
        BlockHitResult hit = player.m_9236_().m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (hit.m_6662_() == HitResult.Type.MISS) {
            return to;
        }
        Vec3 way = to.m_82546_(from);
        double length = way.m_82553_();
        if (length < 1.0E-6) {
            return from;
        }
        double keep = Math.max(0.0, from.m_82554_(hit.m_82450_()) - 0.4);
        return from.m_82549_(way.m_82490_(keep / length));
    }

    /** Where a beam from {@code from} onto the crosshair's point strikes: the first block or foe on that line, within {@code range}. */
    static Vec3 struck(ServerPlayer player, Vec3 from, double range) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 target = aimed(player, range);
        Vec3 way = target.m_82546_(from);
        if (way.m_82556_() < 4.0 || way.m_82541_().m_82526_(player.m_20154_()) < 0.3) {
            way = player.m_20154_();
        }
        Vec3 end = from.m_82549_(way.m_82541_().m_82490_(range));
        BlockHitResult wall = level.m_45547_(new ClipContext(from, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 to = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : end;
        double best = 1.0;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(from, to).m_82400_(1.5),
            e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
            double along = WaterServer.closest(from, to, StyleCombat.middle(body));
            Vec3 point = from.m_82549_(to.m_82546_(from).m_82490_(along));
            if (along < best && body.m_20191_().m_82400_(0.8).m_82390_(point)) {
                best = along;
            }
        }
        return from.m_82549_(to.m_82546_(from).m_82490_(best));
    }

    /** Flat, unit, from {@code at} toward {@code body} (the way it is thrown). */
    static Vec3 flatAway(Vec3 at, LivingEntity body) {
        Vec3 d = body.m_20182_().m_82546_(at);
        Vec3 f = new Vec3(d.f_82479_, 0, d.f_82481_);
        return f.m_82556_() < 1.0E-4 ? new Vec3(0, 0, 1) : f.m_82541_();
    }

    /** Foes in a box ahead of {@code at} along {@code f}: from {@code near} to {@code far} ahead, {@code half} each side. */
    static List<LivingEntity> inBox(ServerPlayer player, Vec3 at, Vec3 f, double near, double far, double half) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 mid = at.m_82549_(f.m_82490_((near + far) * 0.5)).m_82520_(0, 1.0, 0);
        for (LivingEntity body : PikaMoves.foes(player, mid, (far - near) * 0.5 + half + 1.0)) {
            Vec3 p = body.m_20182_().m_82546_(at);
            double along = p.f_82479_ * f.f_82479_ + p.f_82481_ * f.f_82481_;
            double side = -p.f_82479_ * f.f_82481_ + p.f_82481_ * f.f_82479_;
            if (along >= near - 0.3 && along <= far + body.m_20205_() * 0.5 && Math.abs(side) <= half + body.m_20205_() * 0.5
                && Math.abs(p.f_82480_) < 3.0) {
                out.add(body);
            }
        }
        return out;
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        HieMoves.later(player, ticks, action);
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    public static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (s.zeroUntil >= 0) {
            if (now >= s.zeroUntil || !BakoServer.inForm(player)) {
                boolean finished = now >= s.zeroUntil && BakoServer.inForm(player);
                s.zeroUntil = -1;
                fx(player, BEAM, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
                if (finished && s.zeroEnd != null) {
                    zeroBlast(player, s.zeroEnd);
                }
            } else if (now >= s.zeroUntil - BakoForm.ZERO_TICKS) {
                beamTick(player, s, now);
            }
        }
        if (s.gallopFrom >= 0 && now >= s.gallopFrom) {
            if (now >= s.gallopFrom + BakoForm.GALLOP_TICKS || !BakoServer.inForm(player)) {
                s.gallopFrom = -1;
            } else {
                gallopTick(player, s, now);
            }
        }
    }

    /** The domains, every tick. */
    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || DOMAINS.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        DOMAINS.removeIf(d -> d.level == level && !d.tick(now));
    }

    /** Its moves cut short (the form gone, the fruit taken, Z pressed). */
    public static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        if (s != null && s.zeroUntil >= 0) {
            fx(player, BEAM, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        STATES.clear();
        DOMAINS.clear();
    }
}
