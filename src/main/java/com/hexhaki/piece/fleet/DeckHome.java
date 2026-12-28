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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.duo.Solo;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.server.ChoreServer;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Swim;
import com.hexhaki.piece.server.SunServer;
import com.hexhaki.piece.npc.DeckBrush;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.server.Hearts;
import com.hexhaki.piece.server.RomanceActs;
import com.hexhaki.piece.server.ShipFamily;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * One who lives aboard (server/ShipFamily) about the ship: what the hour has them do (family/ShipLife), walked to over her own graph
 * (fleet/DeckNav) and done there: lying in a bed of hers as a player does (fleet/Beds), sitting at a seat station of hers (fleet/Seats), at
 * her rail with their face to the sea, beside her helm, below. The server's; fleet/FleetShip asks it before a mob's own strolling.
 */
final class DeckHome {
    /** What is left to do this tick: nothing (it stays where it is), follow the path in its state, or its ordinary strolling. */
    static final int HOLD = 0;
    static final int WALK = 1;
    static final int FREE = 2;

    static final double SPEED = 0.75;
    static final double HURRY = 1.15;
    /** How close to a bed or a seat one must have come over the graph to get into it (blocks across). */
    static final double INTO = 1.8;
    static final double OVER_TWIN = 3.4;
    /** How long one waits before looking for a way again when there was none (ticks). */
    static final int AGAIN = 100;
    /** Held up this often on the way to a spot, one gives it up; near enough to it (blocks across), it does as well as the spot. */
    static final int HELD_UP = 2;
    static final double AS_GOOD = 1.6;
    /** Beside a player it goes along with, one stops this near them and sets out again once they are so far off (blocks across). */
    static final double BY = 1.5;
    static final double OFF = 2.6;
    /** Going about her, one stops at each place this long, and as much again at the most (ticks). */
    static final int STOP = 50;
    /** Scrubbing: the way to the next spot at most (links), the pace there, how far ahead of the feet the bristles go (blocks). */
    static final int SCRUB_LINKS = 9;
    static final double SCRUB_SPEED = 0.55;
    static final double BRUSH = 0.95;
    /** Two do not stand on one spot: this far apart at the least (blocks across), a few spots tried. */
    static final double APART = 0.9;
    static final int TRIES = 6;
    /** A towel on her deck: how far it reaches to either end (blocks), and how many spots are looked at for it. */
    static final double TOWEL = 1.0;
    static final int TOWEL_TRIES = 120;

    ShipLife.Doing doing;
    long spell = Long.MIN_VALUE;
    /** Whether it was chosen for the night, and in a fight: chosen again as either changes. */
    boolean night;
    boolean battle;
    /** Where it leads: a node of the graph, the bed or the seat station there, the point looked at from it (her frame). */
    DeckNav nav;
    int goal = -1;
    int place = -1;
    double lookX;
    double lookZ;
    boolean arrived;
    long tryAt;
    /** Until when it stays where it has come to, before the next place of a stroll or of the scrubbing; which way it scrubs (her frame, radians). */
    long until;
    double way;
    /** The decoration it is at or on its way to, what it does there, whether that has begun, and the last one it was at. */
    String piece;
    Solo solo;
    boolean begun;
    String last;
    /** Whether it lies down, or is on its way to, beside the captain ({@link #beside}). */
    boolean joins;

    /** The land it is to call out, while it is about that ({@link ShipLife.Doing#HAIL}); since when, and when it began to shout (-1 not yet). */
    com.hexhaki.piece.world.Shores.Shore land;
    long landSince;
    long landCalled = -1L;

    private DeckHome() {
    }

    static DeckHome of(DeckState st) {
        if (st.home == null) {
            st.home = new DeckHome();
        }
        return st.home;
    }

    /** {@code mob} called to whoever stands at ({@code x}, {@code y}, {@code z}) in the world (the pans banged): whether it comes; it goes on with its day after. */
    static boolean called(FleetShip ship, Mob mob, double x, double y, double z, ServerLevel level) {
        DeckState st = Decks.state(mob);
        DeckHome h = st == null ? null : st.home;
        if (h == null || h.nav == null || h.doing == null || h.doing == ShipLife.Doing.BED || h.doing == ShipLife.Doing.BELOW) {
            return false;
        }
        double[] at = new double[3];
        ship.frame.toLocal(x, y, z, at);
        int goal = h.nav.inboard(h.nav.beside(at[0], at[1], at[2], new java.util.Random(level.m_213780_().m_188505_())));
        if (goal < 0) {
            return false;
        }
        up(ship, mob, st);
        brushDown(mob, level.m_46467_());
        h.doing = ShipLife.Doing.STROLL;
        h.goal = goal;
        h.arrived = false;
        h.tryAt = 0L;
        st.navPath = null;
        st.navFailed = false;
        return true;
    }

    /**
     * {@code mob} goes up on {@code ship}'s open deck, if it is not there, and calls out {@code shore} (family/Landfall); false if it has its
     * hands full, or no way there.
     */
    static boolean hails(FleetShip ship, Mob mob, com.hexhaki.piece.world.Shores.Shore shore, ServerLevel level) {
        long now = level.m_46467_();
        DeckNav nav = DeckNav.of(ship.type);
        DeckState st = Decks.state(mob);
        if (nav == null || st == null || mob.m_5803_() || !(mob instanceof Acts body)) {
            return false;
        }
        Gesture at = body.gesture();
        if (at != Gesture.NONE && !at.solo() && !DeckBrush.held(at) && !at.sun() && !at.idle() && !at.over((now - body.gestureStart()) & 0x3FFFFFFF)) {
            return false;
        }
        double[] l = new double[3];
        double[] to = new double[3];
        ship.frame.toLocal(mob.m_20185_(), mob.m_20186_(), mob.m_20189_(), l);
        ship.frame.toLocal(shore.x(), ship.m_20186_(), shore.z(), to);
        double far = Math.max(1.0e-6, Math.hypot(to[0] - l[0], to[2] - l[2]));
        int goal = Lookout.spot(ship.met(), nav, ship.type.deckY, nav.nearest(l[0], l[1], l[2], 1.5), (to[0] - l[0]) / far, (to[2] - l[2]) / far,
            node -> taken(ship, mob, nav, node), new java.util.Random(level.m_213780_().m_188505_()));
        if (goal < 0) {
            return false;
        }
        DeckHome h = of(st);
        up(ship, mob, st);
        brushDown(mob, now);
        soloDown(mob, now);
        h.nav = nav;
        h.doing = ShipLife.Doing.HAIL;
        h.land = shore;
        h.landSince = now;
        h.landCalled = -1L;
        h.goal = goal;
        h.arrived = false;
        h.tryAt = 0L;
        st.navPath = null;
        st.navFailed = false;
        st.navStuck = 0;
        return true;
    }

    /** Whether {@code mob} is about calling out land. */
    static boolean hailing(Mob mob) {
        DeckState st = Decks.state(mob);
        return st != null && st.home != null && st.home.land != null && st.home.doing == ShipLife.Doing.HAIL;
    }

    /** The land called out, or given up: on with its day. */
    private void landDone() {
        this.land = null;
        this.landCalled = -1L;
        this.doing = ShipLife.Doing.STROLL;
        this.goal = -1;
        this.arrived = false;
        this.spell = Long.MIN_VALUE;
    }

    /** Which way {@code mob} turns to face the land it calls out (degrees). */
    private float landward(Mob mob) {
        return (float) Math.toDegrees(Math.atan2(mob.m_20185_() - this.land.x(), this.land.z() - mob.m_20189_()));
    }

    /** One tick of {@code mob}'s life aboard {@code ship} ({@code l}: where it stands in her frame). */
    static int steer(FleetShip ship, Mob mob, DeckState st, DeckNav nav, double[] l, ServerLevel level, long now) {
        if (com.hexhaki.piece.server.CosyServer.lies(mob) || com.hexhaki.piece.server.CarryServer.carried(mob)
            || com.hexhaki.piece.server.DanceServer.dances(mob) || com.hexhaki.piece.server.StareServer.stares(mob) || com.hexhaki.piece.server.DuoServer.with(mob)) {
            st.navPath = null;
            return HOLD; // in bed with their player, or in their arms
        }
        if (mob instanceof com.hexhaki.piece.npc.Child baby && !baby.age().walks()) {
            cradled(ship, baby, st, level, l, now);
            return HOLD; // too small to walk: where it was put, or in its bed
        }
        LivingEntity kisses = RomanceActs.comesTo(mob) != null ? RomanceActs.comesTo(mob) : Hearts.follows(mob);
        boolean out = Hearts.out(mob);
        boolean home = ShipFamily.atHome(mob, ship);
        if (mob instanceof Bathes && ship.owner != null && !ship.natural && (home || ShipFamily.heels(mob))) {
            SunServer.aboard((Mob & Bathes) mob, level, now, ship.threatened() || ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < ShipLife.CALM_AFTER);
        }
        if (st.home != null && st.home.doing == ShipLife.Doing.HAIL && (st.home.land == null || now - st.home.landSince > com.hexhaki.piece.family.Landfall.LASTS
            || now < st.home.landSince || ship.threatened())) {
            st.home.landDone();
        }
        boolean asked = ship.owner != null && !ship.natural && com.hexhaki.piece.server.ChoreServer.on(mob, level);
        if (!home && !asked && !hailing(mob) && kisses == null && !out && !RomanceActs.holds(mob) && !ShipFamily.talking(mob, now)) {
            up(ship, mob, st);
            return FREE;
        }
        DeckHome h = of(st);
        if (h.doing != ShipLife.Doing.CLEAN) {
            brushDown(mob, now);
        }
        if (h.doing != ShipLife.Doing.SUN && mob instanceof Bathes) {
            SunServer.dress((Mob & Bathes) mob, now);
        }
        if (kisses == null && !out && !RomanceActs.holds(mob) && ShipFamily.talking(mob, now) && h.sitsUp(ship, mob, level, now)) {
            return HOLD; // a talk in bed
        }
        if (kisses != null || out || RomanceActs.holds(mob) || ShipFamily.talking(mob, now)) {
            // someone to attend to: out of bed or off the seat, to them, and still while it lasts
            brushDown(mob, now);
            soloDown(mob, now);
            if (kisses != null || mob.m_5803_() || com.hexhaki.piece.server.Bedtime.sits(mob)) {
                up(ship, mob, st);
            }
            h.spell = Long.MIN_VALUE;
            if (kisses == null || nav == null) {
                st.navPath = null;
                return HOLD;
            }
            double[] o = new double[3];
            ship.frame.toLocal(kisses.m_20185_(), kisses.m_20186_(), kisses.m_20189_(), o);
            double off = Math.hypot(o[0] - l[0], o[2] - l[2]);
            if (RomanceActs.comesTo(mob) == null && Math.abs(o[1] - l[1]) < 1.2 && (off <= BY || st.navPath == null && off <= OFF)) {
                st.navPath = null; // by their side: it stands there, looking at them
                look(mob, kisses.m_20185_(), kisses.m_20188_(), kisses.m_20189_());
                return HOLD;
            }
            int goal = nav.nearest(o[0], o[1], o[2], 1.5);
            if (goal >= 0 && (st.navPath == null || goal != st.navGoal) && now - st.navPlanned >= 5) {
                ship.plan(nav, st, mob, l, goal, DeckLead.NONE, now);
            }
            st.navSpeed = SPEED;
            return WALK;
        }
        if (nav == null) {
            return HOLD;
        }
        if (mob instanceof Acts body && body.gesture() != Gesture.NONE && !DeckBrush.held(body.gesture()) && !body.gesture().together()
            && !body.gesture().down()
            && !body.gesture().over((now - body.gestureStart()) & 0x3FFFFFFF)) {
            st.navMovedAt = now; // a yawn, a look at something: it stands for it, and goes on
            if (body.gesture() == Gesture.HAIL && hailing(mob)) {
                long into = now - h.landCalled;
                ServerPlayer captain = into < Gesture.CALLS || into >= Gesture.CALLED || ship.owner == null
                    || !(level.m_46003_(ship.owner) instanceof ServerPlayer one) || one.m_20280_(mob) < 1.0 ? null : one;
                turnTo(mob, captain != null ? toward(mob, captain) : h.landward(mob)); // (she sails on under them: the arm stays on it)
                if (into == Gesture.NAMED) {
                    ShipFamily.landNamed(ship, mob, h.land, level);
                }
            }
            if (body.gesture().solo()) {
                if (ship.threatened() || ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < ShipLife.CALM_AFTER) {
                    soloDown(mob, now); // no time for tea
                } else if (h.doing == ShipLife.Doing.USE && h.arrived) {
                    turnTo(mob, (float) Math.toDegrees(h.way) + ship.yawDegrees());
                } else if ((h.doing == ShipLife.Doing.PICK || h.doing == ShipLife.Doing.CHORE) && h.arrived) {
                    h.hands(ship, mob, level, (now - body.gestureStart()) & 0x3FFFFFFF);
                }
            }
            return HOLD;
        }
        if (h.nav != nav) {
            // her graph is new (just come aboard, or a refit): whatever was chosen on the old one is chosen again
            h.nav = nav;
            h.spell = Long.MIN_VALUE;
            up(ship, mob, st);
        }
        ShipLife.Sea sea = new ShipLife.Sea(level.m_46468_(), level.m_46470_(), ship.threatened()
            || ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < ShipLife.CALM_AFTER);
        int seed = mob.m_20148_().hashCode();
        boolean child = ShipFamily.young(mob);
        long spell = ShipLife.spell(now, seed);
        boolean asleep = mob.m_5803_();
        boolean moored = FleetServer.moored(ship); // (nobody goes to bed, or stays in it, on a ship under way)
        boolean nap = mob instanceof com.hexhaki.piece.npc.Child little && little.napping(now);
        boolean bedtime = (ShipLife.night(sea.time(), seed, child) || nap) && !sea.battle() && moored;
        if (!moored && !sea.battle() && partner(ship, mob) && ShipLife.night(sea.time(), seed, child)) {
            com.hexhaki.piece.server.Bedtime.underWay(mob, level, now);
        }
        int half = sea.battle() || !moored ? -1 : beside(ship, mob, level);
        if (asleep && half < 0 && bedtime && h.arrived && h.doing == ShipLife.Doing.BED && h.place == st.bedIndex
            && com.hexhaki.piece.server.Bedtime.waitsFor(mob, level) != null) {
            // the captain is up again, or back: so are they, sitting where they lay
            st.bedShip = -1;
            mob.m_5796_();
            asleep = false;
        }
        if (asleep && (half < 0 ? bedtime : st.bedIndex == half) && lies(ship, mob, st, level)) {
            return HOLD;
        }
        if (asleep && nap && !moored) {
            ((com.hexhaki.piece.npc.Child) mob).nap(-1L);
        }
        boolean chore = asked && !sea.battle() && nav != null;
        if (chore && h.doing != ShipLife.Doing.CHORE) {
            up(ship, mob, st);
            brushDown(mob, now);
            asleep = false;
            h.choose(ship, mob, nav, l, ShipLife.Doing.CHORE, level);
            st.navPath = null;
            st.navFailed = false;
        } else if (!chore && h.doing == ShipLife.Doing.CHORE) {
            h.doing = ShipLife.Doing.STROLL;
            h.spell = Long.MIN_VALUE;
        }
        if (h.doing == ShipLife.Doing.CHORE) {
            h.spell = spell;
            h.night = bedtime;
            h.battle = sea.battle();
            h.joins = half >= 0;
        }
        if (!home && h.doing != ShipLife.Doing.CHORE && !hailing(mob)) {
            return FREE; // (done with it: after the captain again)
        }
        if (h.spell != spell || asleep || h.night != bedtime || h.battle != sea.battle() || h.joins != half >= 0) {
            // through the night one stays on the way to the bed, or on the seat, it chose at dusk
            boolean keeps = hailing(mob) && half < 0 && !sea.battle() || h.basking(sea, spell, seed, child, level) && half < 0 || h.doing == ShipLife.Doing.PICK && h.goal >= 0 && half < 0 && !bedtime && !sea.battle()
                || bedtime && h.night && !asleep && h.battle == sea.battle() && h.spell != Long.MIN_VALUE && h.goal >= 0
                && (h.doing == ShipLife.Doing.BED || mob.m_20202_() == ship) && (half < 0 || h.doing == ShipLife.Doing.BED && h.place == half);
            h.spell = spell;
            h.night = bedtime;
            h.battle = sea.battle();
            h.joins = half >= 0;
            if (!keeps) {
                up(ship, mob, st);
                brushDown(mob, now);
                ShipLife.Doing next = half >= 0 ? ShipLife.Doing.BED
                    : ShipLife.doing(sea, spell, seed, child, moored && freeBed(ship, mob, level, l) >= 0, freeSeat(ship, l) >= 0);
                if (mob instanceof com.hexhaki.piece.npc.Child little && little.age().carried() && (next == ShipLife.Doing.CLEAN || next == ShipLife.Doing.SEAT)) {
                    next = ShipLife.Doing.STROLL; // (no brush and no bench is that small)
                }
                if (mob instanceof Bathes && ShipLife.suns(next, spell, seed, child, !sea.battle() && Swim.sunny(sea.time(), level.m_46471_()))) {
                    next = ShipLife.Doing.SUN;
                }
                if (mob instanceof Acts && ShipLife.uses(next, spell, seed, child, partner(ship, mob))) {
                    next = ShipLife.Doing.USE;
                }
                if (mob instanceof Acts && partner(ship, mob) && ShipLife.picks(next, spell, seed) && Harvest.ripe(ship, sea.time())) {
                    next = ShipLife.Doing.PICK;
                }
                h.choose(ship, mob, nav, l, next, level);
                st.navPath = null;
                st.navFailed = false;
            }
        }
        if (h.goal < 0) {
            return FREE;
        }
        if (mob.m_20202_() == ship) {
            return HOLD; // sitting
        }
        if (h.arrived && hailing(mob)) {
            st.navMovedAt = now;
            if (h.landCalled >= 0L) {
                h.landDone(); // said and shown
            } else if (turnTo(mob, h.landward(mob))) {
                h.landCalled = now;
                ((Acts) mob).act(Gesture.HAIL, now);
                ShipFamily.landCalled(ship, mob, h.land, level);
            }
            return HOLD;
        }
        if (h.arrived && (h.doing == ShipLife.Doing.STROLL || h.doing == ShipLife.Doing.CLEAN)) {
            if (h.doing == ShipLife.Doing.CLEAN) {
                if (!brushing(mob)) {
                    h.until = now; // it put the brush down for something: it takes it up at the next spot
                }
                h.scrub(ship, mob, level, now);
            }
            if (now < h.until) {
                return HOLD;
            }
            h.onward(ship, mob, nav, l, level, now);
            if (h.goal < 0) {
                return FREE;
            }
        }
        if (h.arrived && h.doing == ShipLife.Doing.USE) {
            st.navMovedAt = now;
            if (!h.begun) {
                if (h.solo == null || h.piece == null || Solo.of(Decor.of(ship.furniture.get(h.piece))) != h.solo) {
                    h.begun = true; // (it was taken away meanwhile)
                    h.until = now;
                } else if (turnTo(mob, (float) Math.toDegrees(h.way) + ship.yawDegrees())) {
                    h.begun = true;
                    h.until = now + h.solo.ticks() + STOP / 2 + level.m_213780_().m_188503_(STOP);
                    ((Acts) mob).act(h.solo.gesture, now);
                    com.hexhaki.piece.server.DuoServer.own(mob, h.solo, level);
                }
                return HOLD;
            }
            if (now < h.until) {
                return HOLD;
            }
            h.onward(ship, mob, nav, l, level, now);
            return h.goal < 0 ? FREE : HOLD;
        }
        if (h.doing == ShipLife.Doing.PICK || h.doing == ShipLife.Doing.CHORE) {
            if (h.arrived) {
                st.navMovedAt = now;
                h.harvests(ship, mob, st, nav, l, level, now);
                return HOLD;
            }
            if (h.errand == CAPTAIN) {
                h.seek(ship, mob, st, nav, l, level);
            }
        }
        if (h.arrived && h.doing == ShipLife.Doing.SUN) {
            if (!Swim.sunny(sea.time(), level.m_46471_())) {
                h.spell = Long.MIN_VALUE; // the rain, or the evening
                h.doing = ShipLife.Doing.STROLL;
                return HOLD;
            }
            st.navMovedAt = now;
            SunServer.lie((Mob & Bathes) mob, level, now, (float) Math.toDegrees(h.way) + ship.yawDegrees());
            return HOLD;
        }
        if (h.arrived && h.doing == ShipLife.Doing.BED) {
            st.navMovedAt = now;
            if (h.joins || !h.sitsUp(ship, mob, level, now)) {
                h.arrive(ship, mob, st, level, now); // nobody to wait up for (any more): asleep
            }
            return HOLD;
        }
        if (h.arrived) {
            h.face(ship, mob);
            return HOLD;
        }
        double dx = nav.nx[h.goal] - l[0];
        double dz = nav.nz[h.goal] - l[2];
        boolean there = dx * dx + dz * dz <= DeckNav.REACHED * DeckNav.REACHED * 2.0 && Math.abs(nav.ny[h.goal] - l[1]) < 0.9;
        if (there) {
            st.navPath = null;
            h.arrive(ship, mob, st, level, now);
            return HOLD;
        }
        if (st.navPath == null) {
            if (st.navStuck >= HELD_UP && st.navGoal == h.goal) {
                // something holds it up on the way there, time and again: from here will do, or something else instead
                st.navStuck = 0;
                if (h.carries()) {
                    h.arrive(ship, mob, st, level, now);
                    return HOLD;
                }
                if ((h.doing == ShipLife.Doing.RAIL || h.doing == ShipLife.Doing.HELM || h.doing == ShipLife.Doing.HAIL) && dx * dx + dz * dz <= AS_GOOD * AS_GOOD) {
                    h.arrived = true;
                    return HOLD;
                }
                brushDown(mob, now);
                h.doing = ShipLife.Doing.STROLL;
                h.goal = nav.anywhere(nav.nearest(l[0], l[1], l[2], 1.0), new java.util.Random(level.m_213780_().m_188505_()));
                return h.goal < 0 ? FREE : HOLD;
            }
            if (now < h.tryAt) {
                return HOLD;
            }
            h.tryAt = now + 10;
            ship.plan(nav, st, mob, l, h.goal, DeckLead.NONE, now);
            if (st.navPath == null && h.carries()) {
                h.arrive(ship, mob, st, level, now);
                return HOLD;
            }
            if (st.navPath == null) {
                h.tryAt = now + AGAIN; // no walk there from here
                brushDown(mob, now);
                h.doing = ShipLife.Doing.STROLL;
                h.goal = -1;
                return FREE;
            }
        }
        if (h.doing == ShipLife.Doing.CLEAN) {
            carry(mob, now);
        }
        st.navSpeed = h.doing == ShipLife.Doing.BELOW || h.doing == ShipLife.Doing.HAIL ? HURRY : h.doing == ShipLife.Doing.CLEAN && brushing(mob) ? SCRUB_SPEED : SPEED;
        return WALK;
    }

    /** Where one at {@code from} gets into {@code bed}: the floor by it they can walk to; without one, the nearest spot to it ({@link #carries}). */
    static int toBed(DeckNav nav, int from, ShipType.Point bed) {
        int goal = nav.by(from, bed.x(), bed.y() - 0.6, bed.z(), INTO);
        if (goal < 0) {
            goal = nav.by(from, bed.x(), bed.y() - 0.6, bed.z(), OVER_TWIN); // (against a wall: from the other half's side)
        }
        return goal >= 0 ? goal : nav.nearest(bed.x(), bed.y() - 0.6, bed.z(), FleetServer.WAKE_REACH);
    }

    /** Whether one with no way there on foot is brought there all the same: to their bed at night, whatever stands in the way. */
    private boolean carries() {
        return this.doing == ShipLife.Doing.BED;
    }

    /** Where {@code what} leads on her decks from where {@code mob} stands. */
    private void choose(FleetShip ship, Mob mob, DeckNav nav, double[] l, ShipLife.Doing what, ServerLevel level) {
        this.doing = what;
        this.goal = -1;
        this.place = -1;
        this.arrived = false;
        this.tryAt = 0L;
        java.util.Random random = new java.util.Random(level.m_213780_().m_188505_());
        int from = nav.nearest(l[0], l[1], l[2], 1.0);
        switch (what) {
            case BED -> {
                this.place = freeBed(ship, mob, level, l);
                int twin = this.place < 0 || !partner(ship, mob) || captainBed(ship, level) >= 0 ? -1 : ship.type.bedPairs()[this.place];
                if (twin >= 0 && FleetServer.right(ship.type, this.place, twin) && bedFree(ship, mob, level, twin)) {
                    this.place = twin; // the captain's side is the left one
                }
                if (this.place >= 0) {
                    ShipType.Point bed = ship.type.beds().get(this.place);
                    this.goal = toBed(nav, from, bed);
                }
            }
            case SEAT -> {
                this.place = freeSeat(ship, l);
                if (this.place >= 0) {
                    double[] out = new double[3];
                    ship.leavePoint(this.place, out);
                    this.goal = nav.nearest(out[0], out[1], out[2], INTO);
                }
            }
            case RAIL -> {
                // her side abreast of some place along her, the sea beyond it to look at
                for (int t = 0; t < TRIES; t++) {
                    double side = random.nextBoolean() ? 1.0 : -1.0;
                    double along = ship.type.minZ + (ship.type.maxZ - ship.type.minZ) * (0.15 + 0.7 * random.nextDouble());
                    this.lookX = side * 200.0;
                    this.lookZ = along;
                    this.goal = nav.inboard(nav.toward(from, side * (ship.type.maxX + 6.0), ship.type.deckY, along));
                    if (!taken(ship, mob, nav, this.goal)) {
                        break;
                    }
                }
            }
            case HELM -> {
                ShipType.Point helm = ship.stationPoint(0);
                if (helm != null) {
                    for (int t = 0; t < TRIES; t++) {
                        this.goal = nav.inboard(nav.beside(helm.x(), helm.y(), helm.z(), random));
                        if (!taken(ship, mob, nav, this.goal)) {
                            break;
                        }
                    }
                    this.lookX = helm.x();
                    this.lookZ = helm.z();
                }
            }
            case BELOW -> this.goal = below(nav, from);
            case SUN -> this.goal = this.towel(ship, mob, nav, from, random, level);
            case PICK -> this.goal = this.errand(ship, mob, nav, from, random, level);
            case CHORE -> this.goal = this.chore(ship, mob, nav, from, random, level);
            case USE -> {
                this.goal = this.piece(ship, mob, nav, from, random);
                if (this.goal < 0) {
                    this.doing = ShipLife.Doing.STROLL; // she has none to go to
                    this.goal = nav.anywhere(from, random);
                }
            }
            default -> {
                for (int t = 0; t < TRIES; t++) {
                    this.goal = nav.anywhere(from, random);
                    if (this.goal < 0 || !taken(ship, mob, nav, this.goal)) {
                        break;
                    }
                }
            }
        }
        if (this.goal < 0) {
            this.doing = ShipLife.Doing.STROLL;
        }
    }

    /** Whether it lies in the sun, or is on its way to it, and stays for this spell as well. */
    private boolean basking(ShipLife.Sea sea, long spell, int seed, boolean child, ServerLevel level) {
        return this.doing == ShipLife.Doing.SUN && this.goal >= 0 && this.spell != Long.MIN_VALUE && !sea.battle() && !sea.storm()
            && ShipLife.suns(ShipLife.Doing.STROLL, spell, seed, child, Swim.sunny(sea.time(), level.m_46471_()));
    }

    /** A spot of her open deck with room to lie along her or across her ({@link #way}), nothing of hers over it and no one near it; -1 none. */
    private int towel(FleetShip ship, Mob mob, DeckNav nav, int from, java.util.Random random, ServerLevel level) {
        if (from < 0) {
            return -1;
        }
        int walk = nav.walk(from);
        double[] w = new double[3];
        for (int t = 0; t < TOWEL_TRIES; t++) {
            int node = random.nextInt(nav.size());
            if (nav.walk(node) != walk || !nav.open(node) || nav.ny[node] < ship.type.deckY - 0.6) {
                continue;
            }
            ship.frame.toWorld(nav.nx[node], nav.ny[node], nav.nz[node], w);
            if (Decks.deckTop(level, w[0], w[2]) > w[1] + 1.0) {
                continue; // a deck or a roof of hers over it
            }
            double at = random.nextInt(4) * Math.PI / 2.0;
            double dx = Math.sin(at);
            double dz = -Math.cos(at);
            boolean room = true;
            for (double off = -TOWEL; off <= TOWEL && room; off += 0.25) {
                room = nav.ahead(node, dx * off + dz * 0.3, dz * off - dx * 0.3, 1.0) && nav.ahead(node, dx * off - dz * 0.3, dz * off + dx * 0.3, 1.0);
            }
            if (room && !taken(ship, mob, nav, node)) {
                this.way = at;
                return node;
            }
        }
        return -1;
    }

    /** How far off a decoration one stands at it (blocks), the best first, and how many ways round it are tried. */
    private static final double[] BEFORE = {0.72, 0.62, 0.84, 0.95};
    private static final int ROUND = 16;

    /** A place before one of her decorations that there is something to do at ({@link #piece}, {@link #solo}, {@link #way}), not the last one; -1 none. */
    private int piece(FleetShip ship, Mob mob, DeckNav nav, int from, java.util.Random random) {
        if (from < 0) {
            return -1;
        }
        java.util.List<String> sockets = new java.util.ArrayList<>();
        for (java.util.Map.Entry<String, String> e : ship.furniture.entrySet()) {
            Solo own = Solo.of(Decor.of(e.getValue()));
            if (own != null && own.leisure() && !e.getKey().equals(this.last)) {
                sockets.add(e.getKey());
            }
        }
        java.util.Collections.shuffle(sockets, random);
        for (String socket : sockets) {
            int node = this.before(ship, mob, nav, from, random, socket, Solo.of(Decor.of(ship.furniture.get(socket))));
            if (node >= 0) {
                this.last = socket;
                return node;
            }
        }
        return -1;
    }

    /** Before a chest, a wide one's end too. */
    private static final double[] BY_CHEST = {0.72, 0.84, 0.95, 1.08};

    /** A place to stand at {@code what} before her piece at {@code socket}, which is what they are at from now on; -1 none to walk to. */
    private int before(FleetShip ship, Mob mob, DeckNav nav, int from, java.util.Random random, String socket, Solo what) {
        Dockyard.Rooms rooms = ship.rooms();
        Dockyard.Piece p = Dockyard.piece(ship.furniture.get(socket));
        Dockyard.Socket s = rooms == null ? null : rooms.socket(ship.furniture, socket);
        if (from < 0 || p == null || s == null) {
            return -1;
        }
        double[] m = Dockyard.middle(s, p);
        for (double off : what.leisure() ? BEFORE : BY_CHEST) {
            int first = random.nextInt(ROUND);
            for (int i = 0; i < ROUND; i++) {
                double a = (first + i) * Math.PI * 2.0 / ROUND;
                int node = nav.nearest(m[0] + Math.cos(a) * off, what.leisure() ? m[1] - 0.9 : s.y(), m[2] + Math.sin(a) * off, 0.16);
                if (node < 0 || nav.walk(node) != nav.walk(from) || what.leisure() && !fits(m, nav, node) || taken(ship, mob, nav, node)) {
                    continue;
                }
                double met = ship.met().wallMet(nav.nx[node], nav.ny[node] + 1.35, nav.nz[node], m[0], Math.max(m[1], nav.ny[node] + 0.5) + 0.12, m[2], 0.02);
                if (met >= 0.0 && met < (what.leisure() ? 0.7 : 0.45)) {
                    continue; // a wall of hers between
                }
                this.piece = socket;
                this.solo = what;
                this.begun = false;
                this.way = Math.atan2(m[0] - nav.nx[node], nav.nz[node] - m[2]);
                return node;
            }
        }
        return -1;
    }

    /** A place to stand under a ripe fruit of her tree at {@code socket}, the one that comes off next if it can be; -1 none to walk to. */
    private int under(FleetShip ship, Mob mob, DeckNav nav, int from, String socket, long time) {
        Dockyard.Rooms rooms = ship.rooms();
        String tree = ship.furniture.get(socket);
        double[][] fruits = Dockyard.fruits(tree);
        Dockyard.Socket s = rooms == null ? null : rooms.socket(ship.furniture, socket);
        int first = Orchard.off(ship.mark(socket), time, Orchard.seed(tree, socket));
        if (from < 0 || fruits == null || s == null || first == 0) {
            return -1;
        }
        double[] at = new double[3];
        for (int i = 0; i < fruits.length; i++) {
            double[] f = fruits[(first - 1 + i) % fruits.length];
            double r = Math.hypot(f[0], f[2]);
            double out = (r + Solo.UNDER) / r;
            Dockyard.toShip(s, f[0] * out, f[2] * out, at);
            int node = nav.nearest(at[0], s.y(), at[2], 0.2);
            if (node < 0 || nav.walk(node) != nav.walk(from) || taken(ship, mob, nav, node)) {
                continue;
            }
            Dockyard.toShip(s, f[0], f[2], at);
            double met = ship.met().wallMet(nav.nx[node], nav.ny[node] + 1.35, nav.nz[node], at[0], s.y() + 1.35, at[2], 0.02);
            if (met >= 0.0) {
                continue; // a wall of hers between
            }
            this.piece = socket;
            this.solo = Solo.PICK;
            this.begun = false;
            this.way = Math.atan2(at[0] - nav.nx[node], nav.nz[node] - at[2]);
            return node;
        }
        return -1;
    }

    // ------------------------------------------------------------------------------------------------------------ the harvest

    /** What a step of the harvest leads to: a tree with something ripe, a chest with room, the captain. */
    static final int TREE = 0;
    static final int CHEST = 1;
    static final int CAPTAIN = 2;
    /** So near the captain (blocks across) they stop and hold the basket out; and how often their way there is looked at again (ticks). */
    static final double HANDS = 1.45;
    static final int SEEKS = 12;
    private int errand;

    /** The harvest's next step and the way to it: another ripe tree while the basket has room, then the captain, else a chest; -1 it is over. */
    private int errand(FleetShip ship, Mob mob, DeckNav nav, int from, java.util.Random random, ServerLevel level) {
        int had = Harvest.carries(ship, mob);
        if (had < Harvest.BASKET) {
            List<String> trees = new java.util.ArrayList<>();
            for (String socket : ship.furniture.keySet()) {
                if (Harvest.ripe(ship, socket, level.m_46468_())) {
                    trees.add(socket);
                }
            }
            java.util.Collections.shuffle(trees, random);
            for (String socket : trees) {
                int node = this.under(ship, mob, nav, from, socket, level.m_46468_());
                if (node >= 0) {
                    this.errand = TREE;
                    return node;
                }
            }
        }
        if (had == 0) {
            return -1;
        }
        int node = toCaptain(ship, mob, nav, from, level);
        if (node >= 0) {
            this.errand = CAPTAIN;
            this.solo = Solo.OFFER;
            this.begun = false;
            return node;
        }
        return this.toChest(ship, mob, nav, from, random);
    }

    /** The next step of what the captain has asked for: a chest of hers after another, then the captain with what came of it; -1 it is over. */
    private int chore(FleetShip ship, Mob mob, DeckNav nav, int from, java.util.Random random, ServerLevel level) {
        for (String socket = ChoreServer.stop(mob, level); socket != null; socket = ChoreServer.stop(mob, level)) {
            int node = this.before(ship, mob, nav, from, random, socket, Solo.TIDY);
            if (node >= 0) {
                this.errand = CHEST;
                return node;
            }
            ChoreServer.passed(mob); // (no way to it: it is seen to with the others)
        }
        int node = this.toCaptain(ship, mob, nav, from, level);
        if (node < 0) {
            ChoreServer.over(mob, level);
            return -1;
        }
        this.errand = CAPTAIN;
        this.solo = Solo.OFFER;
        this.begun = false;
        return node;
    }

    /** Whom {@code mob} brings what it carries: her captain, if they can take it now. */
    private ServerPlayer taker(FleetShip ship, Mob mob, ServerLevel level) {
        if (this.doing != ShipLife.Doing.CHORE) {
            return Harvest.captain(ship, mob, level);
        }
        ServerPlayer player = ChoreServer.taker(mob, level);
        return player != null && Decks.aboard(player) == ship ? player : null;
    }

    private int toChest(FleetShip ship, Mob mob, DeckNav nav, int from, java.util.Random random) {
        for (String socket : Harvest.chests(ship, mob)) {
            int node = this.before(ship, mob, nav, from, random, socket, Solo.STORE);
            if (node >= 0) {
                this.errand = CHEST;
                return node;
            }
        }
        return -1; // (nowhere to put it: fleet/Harvest.lost sees to it)
    }

    /** Her floor by the captain, if they are to be had now and there is a way to them; else -1. */
    private int toCaptain(FleetShip ship, Mob mob, DeckNav nav, int from, ServerLevel level) {
        ServerPlayer captain = this.taker(ship, mob, level);
        if (captain == null || from < 0) {
            return -1;
        }
        double[] o = new double[3];
        ship.frame.toLocal(captain.m_20185_(), captain.m_20186_(), captain.m_20189_(), o);
        int node = nav.nearest(o[0], o[1], o[2], 1.5);
        return node >= 0 && nav.walk(node) == nav.walk(from) ? node : -1;
    }

    /** On the way to the captain with the basket: after them as they go about; near enough, there. */
    private void seek(FleetShip ship, Mob mob, DeckState st, DeckNav nav, double[] l, ServerLevel level) {
        long now = level.m_46467_();
        ServerPlayer captain = this.taker(ship, mob, level);
        if (captain != null && near(mob, captain, HANDS)) {
            st.navPath = null;
            this.arrived = true;
            return;
        }
        if (captain != null && now - st.navPlanned < SEEKS) {
            return;
        }
        int from = nav.nearest(l[0], l[1], l[2], 1.0);
        int node = captain == null ? -1 : toCaptain(ship, mob, nav, from, level);
        if (node < 0 && this.doing == ShipLife.Doing.CHORE) {
            ChoreServer.over(mob, level); // (it stays in the bag)
            this.goal = -1;
            st.navPath = null;
            return;
        }
        if (node < 0) {
            // below, asleep, gone ashore: into a chest with it
            node = this.toChest(ship, mob, nav, from, new java.util.Random(level.m_213780_().m_188505_()));
            this.tryAt = 0L;
        }
        if (node != this.goal) {
            this.goal = node;
            st.navPath = null;
        }
    }

    private static boolean near(Mob mob, LivingEntity one, double reach) {
        double dx = one.m_20185_() - mob.m_20185_();
        double dz = one.m_20189_() - mob.m_20189_();
        return dx * dx + dz * dz <= reach * reach && Math.abs(one.m_20186_() - mob.m_20186_()) < 1.2;
    }

    /** At a tree, a chest or the captain: turned to it, the hands at it, and on to the next. */
    private void harvests(FleetShip ship, Mob mob, DeckState st, DeckNav nav, double[] l, ServerLevel level, long now) {
        if (this.begun) {
            java.util.Random random = new java.util.Random(level.m_213780_().m_188505_());
            this.arrived = false;
            this.tryAt = 0L;
            st.navPath = null;
            int from = nav.nearest(l[0], l[1], l[2], 1.0);
            if (this.doing == ShipLife.Doing.CHORE) {
                if (this.errand == CAPTAIN) {
                    ChoreServer.over(mob, level);
                    this.goal = -1;
                } else {
                    ChoreServer.passed(mob);
                    this.goal = this.chore(ship, mob, nav, from, random, level);
                }
            } else {
                this.goal = this.errand(ship, mob, nav, from, random, level);
            }
            if (this.goal < 0) {
                this.doing = ShipLife.Doing.STROLL;
                this.spell = Long.MIN_VALUE;
            }
            return;
        }
        float to = (float) Math.toDegrees(this.way) + ship.yawDegrees();
        if (this.errand == CAPTAIN) {
            ServerPlayer captain = this.taker(ship, mob, level);
            if (captain == null || !near(mob, captain, HANDS + 0.9)) {
                this.arrived = false; // (they went on: after them, or to a chest)
                return;
            }
            to = toward(mob, captain);
        }
        if (turnTo(mob, to)) {
            this.begun = true;
            ((Acts) mob).act(this.solo.gesture, now);
            if (this.doing != ShipLife.Doing.CHORE) {
                com.hexhaki.piece.server.DuoServer.own(mob, this.solo, level);
            } else if (this.errand == CAPTAIN) {
                ChoreServer.offers(mob, level);
            }
        }
    }

    private static float toward(Mob mob, LivingEntity one) {
        return (float) Math.toDegrees(Math.atan2(mob.m_20185_() - one.m_20185_(), one.m_20189_() - mob.m_20189_()));
    }

    /** What the hands do at tick {@code age} of it: the fruit off the tree, handed over, put away. */
    private void hands(FleetShip ship, Mob mob, ServerLevel level, long age) {
        if (this.errand == CAPTAIN) {
            ServerPlayer captain = this.taker(ship, mob, level);
            if (captain != null && near(mob, captain, HANDS + 1.6)) {
                turnTo(mob, toward(mob, captain));
                if (age == Solo.GIVEN && this.doing == ShipLife.Doing.CHORE) {
                    ChoreServer.hand(mob, level);
                } else if (age == Solo.GIVEN) {
                    Harvest.hand(ship, mob, captain);
                }
            }
            return;
        }
        turnTo(mob, (float) Math.toDegrees(this.way) + ship.yawDegrees());
        if (this.doing == ShipLife.Doing.CHORE) {
            if (age == Solo.TIDIED) {
                ChoreServer.tidied(mob, level);
            }
        } else if (this.errand == TREE && (age == Solo.PLUCKED || age == Solo.GATHERED)) {
            Harvest.pluck(ship, mob, this.piece, level.m_46468_(), age == Solo.PLUCKED ? 1 : Harvest.BASKET);
        } else if (this.errand == CHEST && age == Solo.STORED) {
            Harvest.store(ship, mob, this.piece);
        }
    }

    /** Whether what is at {@code m} is at a height, and as far off {@code node}, as hands go. */
    private static boolean fits(double[] m, DeckNav nav, int node) {
        double high = m[1] - nav.ny[node];
        double far = Math.hypot(m[0] - nav.nx[node], m[2] - nav.nz[node]);
        return high > 0.45 && high < 1.5 && far > Solo.nearest(high) - 0.06 && far < Solo.farthest(high) + 0.12;
    }

    /** {@code mob} turned a little further toward {@code to} (degrees), the whole body and the head; whether it is there. */
    private static boolean turnTo(Mob mob, float to) {
        float off = ((to - mob.f_20883_) % 360.0F + 540.0F) % 360.0F - 180.0F;
        float yaw = mob.f_20883_ + Math.max(-12.0F, Math.min(12.0F, off));
        mob.m_146922_(yaw);
        mob.f_20883_ = yaw;
        mob.m_5616_(yaw);
        return Math.abs(off) <= 12.0F;
    }

    /** What {@code mob} was at by itself put down (someone comes to it, or there is trouble). */
    private static void soloDown(Mob mob, long now) {
        if (mob instanceof Acts body && body.gesture().solo()) {
            body.act(Gesture.NONE, now);
        }
    }

    /** From one place of a stroll, or one spot of the scrubbing, or one decoration to the next. */
    private void onward(FleetShip ship, Mob mob, DeckNav nav, double[] l, ServerLevel level, long now) {
        java.util.Random random = new java.util.Random(level.m_213780_().m_188505_());
        int from = nav.nearest(l[0], l[1], l[2], 1.0);
        this.arrived = false;
        this.tryAt = 0L;
        if (this.doing == ShipLife.Doing.USE) {
            this.goal = this.piece(ship, mob, nav, from, random);
            if (this.goal >= 0) {
                return;
            }
            this.last = null; // (the only one she has: again after a turn about her)
            this.doing = ShipLife.Doing.STROLL;
        }
        for (int t = 0; t < TRIES; t++) {
            this.goal = this.doing == ShipLife.Doing.CLEAN ? nav.stroll(from, SCRUB_LINKS, random) : nav.anywhere(from, random);
            if (this.goal < 0 || !taken(ship, mob, nav, this.goal)) {
                break;
            }
        }
        if (this.doing == ShipLife.Doing.CLEAN) {
            if (this.goal < 0) {
                brushDown(mob, now);
            } else {
                carry(mob, now);
            }
        }
    }

    /** At a spot to scrub: the brush goes where there is floor for it, away from the walls. */
    private void begin(FleetShip ship, Mob mob, long now) {
        java.util.Random random = new java.util.Random(now * 31L + mob.m_19879_());
        this.way = Math.toRadians(mob.f_20883_ - ship.yawDegrees()); // (her bow is at -z of her frame)
        for (int t = 0; t < 8; t++) {
            double at = t == 0 ? this.way : random.nextDouble() * Math.PI * 2.0;
            if (this.nav.ahead(this.goal, Math.sin(at), -Math.cos(at), BRUSH)) {
                this.way = at;
                break;
            }
        }
        this.until = now + Gesture.SWEEP.ticks - 1; // (the brush never out of its hands between two spots)
        if (mob instanceof Acts body) {
            body.act(Gesture.SWEEP, now);
        }
    }

    /** One tick of the scrubbing: turned to it as she turns, water and the bristles' sound under every stroke. */
    private void scrub(FleetShip ship, Mob mob, ServerLevel level, long now) {
        float to = (float) Math.toDegrees(this.way) + ship.yawDegrees();
        float off = ((to - mob.f_20883_) % 360.0F + 540.0F) % 360.0F - 180.0F;
        float yaw = mob.f_20883_ + Math.max(-12.0F, Math.min(12.0F, off));
        mob.m_146922_(yaw);
        mob.f_20883_ = yaw;
        mob.m_5616_(yaw);
        long t = Gesture.SWEEP.ticks - (this.until - now);
        if (t > 8 && this.until - now > 10 && t % 9 == 0) {
            double a = Math.toRadians(yaw);
            level.m_8767_(ParticleTypes.f_123769_, mob.m_20185_() - Math.sin(a) * BRUSH, mob.m_20186_() + 0.05, mob.m_20189_() + Math.cos(a) * BRUSH,
                4, 0.16, 0.02, 0.16, 0.02);
            FleetSounds.at(level, mob.m_20185_(), mob.m_20186_(), mob.m_20189_(), FleetSounds.SCRUB, 0.55F, t % 18 == 0 ? 0.8F : 0.95F);
        }
    }

    static boolean brushing(Mob mob) {
        return mob instanceof Acts body && DeckBrush.held(body.gesture());
    }

    /** On the way to the next spot: the brush carried, taken up first if {@code mob} does not have it. */
    private static void carry(Mob mob, long now) {
        if (!(mob instanceof Acts body)) {
            return;
        }
        Gesture gesture = body.gesture();
        long left = gesture.ticks - 1 - ((now - body.gestureStart()) & 0x3FFFFFFF);
        if (!DeckBrush.held(gesture) || gesture == Gesture.STOW) {
            body.act(Gesture.TAKE, now);
        } else if (gesture == Gesture.SWEEP || left <= 0) {
            body.act(Gesture.CARRY, now);
        }
    }

    /** The brush put away, if {@code mob} has it (called until it has: {@link ShipFamily#brush} sees to the rest). */
    static void brushDown(Mob mob, long now) {
        if (brushing(mob)) {
            Acts body = (Acts) mob;
            if (body.gesture() != Gesture.STOW) {
                body.act(Gesture.STOW, now);
            } else if (body.gesture().over((now - body.gestureStart()) & 0x3FFFFFFF)) {
                body.act(Gesture.NONE, now);
            }
        }
    }

    /** Whether someone else aboard stands on {@code node} or is on the way to it. */
    private static boolean taken(FleetShip ship, Mob mob, DeckNav nav, int node) {
        if (node < 0) {
            return false;
        }
        double[] at = new double[3];
        for (Entity e : ship.aboard) {
            if (e == mob || !(e instanceof LivingEntity)) {
                continue;
            }
            ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), at);
            DeckHome other = Decks.state(e).home;
            if (Math.abs(at[1] - nav.ny[node]) < 1.5 && Math.hypot(at[0] - nav.nx[node], at[2] - nav.nz[node]) < APART
                || other != null && other.nav == nav && other.goal >= 0 && Math.abs(nav.ny[other.goal] - nav.ny[node]) < 1.5
                && Math.hypot(nav.nx[other.goal] - nav.nx[node], nav.nz[other.goal] - nav.nz[node]) < APART) {
                return true;
            }
        }
        return false;
    }

    /** There: into the bed, onto the seat, or standing with a face to what it came to look at. */
    private void arrive(FleetShip ship, Mob mob, DeckState st, ServerLevel level, long now) {
        this.arrived = true;
        if (this.doing == ShipLife.Doing.STROLL) {
            this.until = now + STOP + level.m_213780_().m_188503_(STOP);
            return;
        }
        if (this.doing == ShipLife.Doing.CLEAN) {
            this.begin(ship, mob, now);
            return;
        }
        if (this.doing == ShipLife.Doing.BED) {
            if (!bedFree(ship, mob, level, this.place)) {
                this.spell = Long.MIN_VALUE;
                return;
            }
            if (!this.joins && com.hexhaki.piece.server.Bedtime.waitsFor(mob, level) != null) {
                return; // they sit up in it for the captain ({@link #sitsUp})
            }
            ShipType.Point bed = ship.type.beds().get(this.place);
            double[] at = new double[3];
            double[] w = new double[3];
            Beds.lie(bed, at);
            ship.frame.toWorld(at[0], at[1], at[2], w);
            mob.m_5802_(BlockPos.m_274446_(new Vec3(w[0], w[1], w[2])));
            st.bedShip = ship.m_19879_();
            st.bedIndex = this.place;
            lies(ship, mob, st, level);
        } else if (this.doing == ShipLife.Doing.SEAT) {
            if (!ship.seatOne(mob, this.place)) {
                this.spell = Long.MIN_VALUE;
            }
        }
    }

    /** The bed of hers {@code mob} has got to and waits up in, -1 none. */
    static int waits(Mob mob) {
        DeckHome h = Decks.state(mob).home;
        return h != null && h.arrived && h.doing == ShipLife.Doing.BED && com.hexhaki.piece.server.Bedtime.sits(mob) ? h.place : -1;
    }

    /** Sitting up in the bed they have got to while the captain is awake (server/Bedtime), as she lies or sails; false if there is no waiting. */
    private boolean sitsUp(FleetShip ship, Mob mob, ServerLevel level, long now) {
        if (!this.arrived || this.doing != ShipLife.Doing.BED || !(mob instanceof Acts) || mob.m_5803_() || !bedFree(ship, mob, level, this.place)) {
            return false;
        }
        ServerPlayer captain = com.hexhaki.piece.server.Bedtime.waitsFor(mob, level);
        if (captain == null) {
            return false;
        }
        int twin = ship.type.bedPairs()[this.place];
        com.hexhaki.piece.cosy.CosyBed bed = FleetServer.bedFrame(ship,
            new int[] {twin >= 0 && FleetServer.right(ship.type, twin, this.place) ? twin : this.place, this.place});
        double[] l = new double[3];
        double[] at = new double[3];
        double[] foot = new double[3];
        bed.place(bed.pillow(), 0.0, com.hexhaki.piece.cosy.CosyBed.SEAT, l);
        ship.frame.toWorld(l[0], l[1], l[2], at);
        bed.place(bed.pillow(), 0.0, com.hexhaki.piece.cosy.CosyBed.SEAT - 1.0, l);
        ship.frame.toWorld(l[0], l[1], l[2], foot);
        com.hexhaki.piece.server.Bedtime.sit((Mob & Acts) mob, captain, at, foot, now);
        return true;
    }

    private void face(FleetShip ship, Mob mob) {
        if (this.doing != ShipLife.Doing.RAIL && this.doing != ShipLife.Doing.HELM) {
            return;
        }
        double[] w = new double[3];
        ship.frame.toWorld(this.lookX, 0.0, this.lookZ, w);
        look(mob, w[0], mob.m_20188_(), w[2]);
    }

    /**
     * A look of the ship's giving, only while the mob has none of its own: its goals (a glance at a player near it) turn its head every
     * other tick, so a look set over theirs each tick swung the head to and fro between the two.
     */
    static void look(Mob mob, double x, double y, double z) {
        if (!mob.m_21563_().m_186069_()) {
            mob.m_21563_().m_24946_(x, y, z);
        }
    }

    /** Laid in her bed {@code index}, whoever else is in it (server/CosyServer). */
    static void laid(FleetShip ship, Mob mob, int index) {
        DeckState st = Decks.state(mob);
        if (mob.m_20202_() != null) {
            mob.m_8127_();
        }
        double[] at = new double[3];
        double[] w = new double[3];
        Beds.lie(ship.type.beds().get(index), at);
        ship.frame.toWorld(at[0], at[1], at[2], w);
        if (!mob.m_5803_()) {
            mob.m_5802_(BlockPos.m_274446_(new Vec3(w[0], w[1], w[2])));
        }
        st.bedShip = ship.m_19879_();
        st.bedIndex = index;
        lay(ship, mob, st, w);
    }

    /** {@code child} put to sleep in her bed {@code index} (-1: the nearest single one); false if there is none, or somebody has it. */
    static boolean tucks(FleetShip ship, com.hexhaki.piece.npc.Child child, int index) {
        if (!(child.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        double[] l = new double[3];
        ship.frame.toLocal(child.m_20185_(), child.m_20186_(), child.m_20189_(), l);
        int bed = index < 0 ? freeBed(ship, child, level, l) : index;
        if (bed < 0 || !bedFree(ship, child, level, bed)) {
            return false;
        }
        laid(ship, child, bed);
        DeckHome h = of(Decks.state(child));
        h.nav = null; // (whatever it was about is over)
        h.spell = Long.MIN_VALUE;
        return true;
    }

    /** A baby aboard: in a bed of its own at night and for its naps while she lies at anchor, else sitting where it was put. */
    private static void cradled(FleetShip ship, com.hexhaki.piece.npc.Child baby, DeckState st, ServerLevel level, double[] l, long now) {
        st.navPath = null;
        boolean battle = ship.threatened() || ship.hitAt != Long.MIN_VALUE && now - ship.hitAt < ShipLife.CALM_AFTER;
        boolean bedtime = !battle && FleetServer.moored(ship) && com.hexhaki.piece.server.ChildBeds.sleepy(baby, level, now);
        if (baby.m_5803_()) {
            if (!bedtime || !lies(ship, baby, st, level)) {
                up(ship, baby, st);
            }
            return;
        }
        if (bedtime && ship.owner != null && baby.parent().equals(ship.owner.toString()) && now % 20 == Math.floorMod(baby.m_19879_(), 20) && !ShipFamily.talking(baby, now)) {
            int bed = freeBed(ship, baby, level, l);
            if (bed >= 0) {
                laid(ship, baby, bed);
            }
        }
    }

    /** Kept lying in its bed as she sails and turns; false when it can lie there no longer (a refit, a player in it). */
    private static boolean lies(FleetShip ship, Mob mob, DeckState st, ServerLevel level) {
        if (st.bedShip != ship.m_19879_() || !bedFree(ship, mob, level, st.bedIndex)) {
            return false;
        }
        ShipType.Point bed = ship.type.beds().get(st.bedIndex);
        double[] at = new double[3];
        double[] w = new double[3];
        Beds.lie(bed, at);
        ship.frame.toWorld(at[0], at[1], at[2], w);
        lay(ship, mob, st, w);
        return true;
    }

    private static void lay(FleetShip ship, Mob mob, DeckState st, double[] w) {
        mob.m_6034_(w[0], w[1], w[2]);
        mob.m_20334_(0.0, 0.0, 0.0);
        mob.f_19789_ = 0.0F;
        float yaw = Beds.bodyYaw(ship.yawDegrees(), ship.type.beds().get(st.bedIndex));
        mob.m_146922_(yaw);
        mob.m_5616_(yaw);
        mob.f_20883_ = yaw;
        st.navPath = null;
    }

    /** Up from a bed (set down on the floor beside it) or a seat. */
    static void up(FleetShip ship, Mob mob, DeckState st) {
        if (mob.m_20202_() == ship && ship.isSeat(ship.stationOf(mob))) {
            mob.m_8127_();
        }
        int waits = waits(mob);
        if (waits < 0 && (!mob.m_5803_() || st.bedShip < 0)) {
            return;
        }
        int index = waits < 0 ? st.bedIndex : waits;
        st.bedShip = -1;
        if (mob.m_5803_()) {
            mob.m_5796_();
        }
        com.hexhaki.piece.server.Bedtime.risen(mob);
        DeckNav nav = DeckNav.of(ship.type);
        List<ShipType.Point> beds = ship.type.beds();
        if (nav == null || index < 0 || index >= beds.size()) {
            return;
        }
        ShipType.Point bed = beds.get(index);
        int node = nav.nearest(bed.x(), bed.y() - 1.0, bed.z(), FleetServer.WAKE_REACH);
        if (node < 0) {
            return;
        }
        double[] w = new double[3];
        ship.frame.toWorld(nav.nx[node], nav.ny[node] + 0.001, nav.nz[node], w);
        mob.m_6034_(w[0], w[1], w[2]);
    }

    /** The bed of hers {@code mob}, at a point of her frame, goes to ({@link Beds#choose}), -1 none. */
    private static int freeBed(FleetShip ship, Mob mob, ServerLevel level, double[] l) {
        List<ShipType.Point> beds = ship.type.beds();
        if (beds.isEmpty()) {
            return -1;
        }
        boolean[] free = new boolean[beds.size()];
        double[] way = new double[beds.size()];
        for (int i = 0; i < free.length; i++) {
            free[i] = bedFree(ship, mob, level, i);
            way[i] = Math.hypot(beds.get(i).x() - l[0], beds.get(i).z() - l[2]) + 3.0 * Math.abs(beds.get(i).y() - l[1]);
        }
        boolean couple = false;
        for (Entity e : ship.aboard) {
            couple |= e instanceof Mob other && partner(ship, other) && ShipFamily.atHome(other, ship);
        }
        Beds.Who who = ShipFamily.young(mob) ? Beds.Who.CHILD : partner(ship, mob) ? Beds.Who.PARTNER : Beds.Who.FRIEND;
        return Beds.choose(who, free, way, ship.type.bedPairs(), captainBed(ship, level), couple);
    }

    /** Whether {@code mob} is the partner of {@code ship}'s owner. */
    private static boolean partner(FleetShip ship, Mob mob) {
        return ship.owner != null && com.hexhaki.piece.server.FamilyServer.partnerOf(mob).equals(ship.owner.toString());
    }

    /** The bed of hers her owner lies in, asleep or at rest, -1 none. */
    private static int captainBed(FleetShip ship, ServerLevel level) {
        if (ship.owner == null || !(level.m_46003_(ship.owner) instanceof ServerPlayer captain) || !captain.m_5803_()) {
            return -1;
        }
        DeckState st = Decks.state(captain);
        return st.bedShip == ship.m_19879_() && st.bedIndex >= 0 && st.bedIndex < ship.type.beds().size() ? st.bedIndex : -1;
    }

    /** The half of a couple's bed beside her owner, lying in the other, for their partner {@code mob}, at any hour; -1 otherwise. */
    private static int beside(FleetShip ship, Mob mob, ServerLevel level) {
        if (!partner(ship, mob)) {
            return -1;
        }
        int captain = captainBed(ship, level);
        int half = captain < 0 ? -1 : ship.type.bedPairs()[captain];
        return half >= 0 && bedFree(ship, mob, level, half) ? half : -1;
    }

    /** Whether no player and no one else lies in her bed {@code index} or is on the way to it. */
    private static boolean bedFree(FleetShip ship, Mob mob, ServerLevel level, int index) {
        return free(ship, mob, null, index);
    }

    /** Whether nobody but {@code mob} and {@code with} has her bed {@code index}. */
    static boolean free(FleetShip ship, Mob mob, LivingEntity with, int index) {
        if (index < 0 || index >= ship.type.beds().size()) {
            return false;
        }
        for (Entity e : ship.aboard) {
            if (e == mob || e == with || !(e instanceof LivingEntity living)) {
                continue;
            }
            DeckState st = Decks.state(e);
            if (living.m_5803_() && st.bedShip == ship.m_19879_() && st.bedIndex == index
                || !(e instanceof ServerPlayer) && st.home != null && st.home.doing == ShipLife.Doing.BED && st.home.place == index) {
                return false;
            }
        }
        return true;
    }

    /** The free seat station of hers nearest a point of her frame, -1 none. */
    private static int freeSeat(FleetShip ship, double[] l) {
        List<Seats.Seat> seats = ship.type.seats();
        int best = -1;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < seats.size(); i++) {
            int station = ship.seatStation(i);
            double d = Math.hypot(seats.get(i).x() - l[0], seats.get(i).z() - l[2]) + Math.abs(seats.get(i).y() - l[1]);
            if (d < bestD && ship.vacant(station)) {
                bestD = d;
                best = station;
            }
        }
        return best;
    }

    /** The lowest floor of the walk {@code from} is on, nearest her middle: below, or the well of an open boat. */
    static int below(DeckNav nav, int from) {
        if (from < 0) {
            return -1;
        }
        int walk = nav.walk(from);
        int best = -1;
        double bestD = Double.MAX_VALUE;
        for (int i = 0; i < nav.size(); i++) {
            if (nav.walk(i) != walk || !nav.firm[i]) {
                continue;
            }
            double d = nav.ny[i] * 100.0 + Math.hypot(nav.nx[i], nav.nz[i]);
            if (d < bestD) {
                bestD = d;
                best = i;
            }
        }
        return best;
    }
}
