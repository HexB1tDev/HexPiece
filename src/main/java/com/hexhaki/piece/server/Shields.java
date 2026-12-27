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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.mind.Shield;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;

/**
 * One man's stand between a danger and somebody weaker, carried out (the rules: mind/Shield): he keeps in its way as they run, guards the
 * doorstep they hid behind, strikes at it when it comes within reach, and says when it is over. It thinks on the beat of its own every
 * quarter of a second; every way and every look it asks for comes out of the purse all share ({@link Minds#take}).
 */
final class Shields {
    /** Who stands before whom: by the one covered, the first straight in the way. */
    private static final Map<Integer, List<Shields>> BEFORE = WorldMemory.of(new HashMap<>());
    /** How hard a blow of his throws it back. */
    private static final double SHOVE = 0.55;
    /** How long an arm that struck takes to come back (ticks). */
    private static final int SWING = 9;
    /** A way that cannot be found is asked for again after so long. */
    private static final int STUCK = 30;

    private final Civilian body;
    private final Shield shield;
    private LivingEntity from;
    private int how;
    private PathfinderMob charge;
    private boolean housed;
    private boolean seen = true;
    private double[] went;
    private long stuck;
    private long nextPunch;
    private long swung = Long.MIN_VALUE / 2;

    private Shields(Civilian body, LivingEntity from, int how, long now) {
        this.body = body;
        this.from = from;
        this.how = how;
        this.shield = new Shield(now);
    }

    /** Whether {@code body} is one who may stand up for others: a man, not badly hurt, with nobody's scene to play. */
    static boolean may(PathfinderMob body) {
        return body instanceof Civilian man && !man.female() && man.m_21223_() >= man.m_21233_() * Shield.WHOLE;
    }

    /** {@code man} of {@code temper} sees to it that {@code by} gets at nobody weaker, if there is somebody and he dares; else null: he runs too. */
    static Shields rises(Civilian man, SeaTalk.Temper temper, LivingEntity by, int how, long now, ServerLevel level) {
        if (by.m_20280_(man) > Shield.DANGER * Shield.DANGER) {
            return null;
        }
        Shields stand = new Shields(man, by, how, now);
        PathfinderMob who = stand.weaker(level, false);
        if (who == null || !Shield.dares(temper, man.m_20148_().hashCode(), Minds.danger(by, now), who instanceof Child)) {
            return null;
        }
        stand.covers(who);
        Minds.voice(man, "shield", 0.9, now);
        return stand;
    }

    /** The man who stands nearest before {@code body}, or null. */
    static Shields before(LivingEntity body) {
        List<Shields> all = BEFORE.isEmpty() ? null : BEFORE.get(body.m_19879_());
        return all == null || all.isEmpty() ? null : all.get(0);
    }

    /** {@code body} is gone from the world: it stands before nobody, and nobody before it. */
    static void gone(net.minecraft.world.entity.Entity body) {
        if (!BEFORE.isEmpty()) {
            BEFORE.remove(body.m_19879_());
            BEFORE.values().removeIf(all -> all.removeIf(one -> one.body == body) && all.isEmpty());
        }
    }

    PathfinderMob body() {
        return this.body;
    }

    LivingEntity from() {
        return this.from;
    }

    /** Whether {@code by} is what he stands up to: a blow of its does not send him running. */
    boolean against(LivingEntity by) {
        return by == this.from && this.body.m_21223_() > this.body.m_21233_() * Shield.BROKE;
    }

    /** Whether he is through because he can no more: he runs himself. */
    boolean broken() {
        return this.shield.stage() == Shield.Stage.BROKEN;
    }

    /** Something else happened while he stands: he turns to whichever is nearer. */
    void hears(LivingEntity by, int how) {
        this.how = Math.max(this.how, how);
        if (by != this.from && (!this.from.m_6084_() || by.m_20280_(this.body) < this.from.m_20280_(this.body))) {
            this.from = by;
            this.seen = true;
        }
    }

    /** The woman or the child who needs him most, or null; {@code afraid}: only of those who are. */
    private PathfinderMob weaker(ServerLevel level, boolean afraid) {
        PathfinderMob best = null;
        double least = Double.MAX_VALUE;
        for (PathfinderMob one : Minds.people(level, this.body, Shield.REACH)) {
            boolean child = one instanceof Child;
            if (one == this.from || !child && !(one instanceof Civilian woman && woman.female()) || one.m_5803_() || one.m_20159_() || Bonds.on(one)
                || Minds.own(one, this.from) || afraid && !Minds.fear(one).stirred()) {
                continue;
            }
            List<Shields> others = BEFORE.get(one.m_19879_());
            int many = others == null ? 0 : others.size() - (others.contains(this) ? 1 : 0);
            if (many >= Shield.MOST) {
                continue;
            }
            double score = Shield.calls(child, Math.sqrt(one.m_20280_(this.body)), Math.sqrt(one.m_20280_(this.from)), many);
            if (score < least) {
                least = score;
                best = one;
            }
        }
        return best;
    }

    private void covers(PathfinderMob who) {
        this.leaves();
        this.charge = who;
        if (who != null) {
            BEFORE.computeIfAbsent(who.m_19879_(), k -> new ArrayList<>()).add(this);
        }
    }

    private void leaves() {
        List<Shields> all = this.charge == null ? null : BEFORE.get(this.charge.m_19879_());
        if (all != null) {
            all.remove(this);
            if (all.isEmpty()) {
                BEFORE.remove(this.charge.m_19879_());
            }
        }
        this.charge = null;
    }

    /** He is through with it. */
    void ends(long now) {
        this.leaves();
        this.act(Gesture.NONE, now);
    }

    /** His tick: false once he is through. */
    boolean drives(ServerLevel level, long now) {
        if (PathPace.beat(now, this.body, 5) && !this.think(level, now)) {
            return false;
        }
        LivingEntity at = this.from;
        if (this.strikes(at, now)) {
            return true;
        }
        PathfinderMob who = this.charge;
        double[] step = who == null || !this.housed ? null : Minds.fear(who).doorstep();
        double[] spot = who == null ? null : step != null ? new double[] {step[0], step[2]}
            : Shield.spot(who.m_20185_(), who.m_20189_(), at.m_20185_(), at.m_20189_(), this.place());
        double off = spot == null ? 0.0 : Math.hypot(spot[0] - this.body.m_20185_(), spot[1] - this.body.m_20189_());
        boolean there = spot == null || now < this.stuck || (step != null ? off < (this.went == null ? 1.6 : 0.7)
            : Shield.covers(this.body.m_20185_(), this.body.m_20189_(), who.m_20185_(), who.m_20189_(), at.m_20185_(), at.m_20189_(), this.place()));
        if (!there) {
            this.goes(spot, step != null ? step[1] : who.m_20186_(), off, now);
            if (off > 2.2) {
                this.act(Gesture.NONE, now);
                return true; // (on his way, his eyes where he goes)
            }
        } else if (this.went != null) {
            this.went = null;
            this.body.m_21573_().m_26573_();
        }
        this.body.m_21563_().m_24960_(at, 30.0F, 30.0F);
        if (there && (step == null || this.seen)) {
            this.faces(at.m_20185_(), at.m_20189_());
        }
        double near = Math.sqrt(at.m_20280_(this.body));
        this.act(!there || now - this.swung < SWING ? Gesture.NONE : step == null ? Gesture.SHIELD : near < 9.0 ? Gesture.FISTS : Gesture.NONE, now);
        return true;
    }

    /** What he sees, and whether he goes on. */
    private boolean think(ServerLevel level, long now) {
        LivingEntity at = this.from;
        double far = !at.m_6084_() || at.m_9236_() != level ? Fright.GONE : Math.sqrt(at.m_20280_(this.body));
        this.seen = far < 40.0 && Minds.sees(this.body, at, this.seen && far < 12.0, now);
        PathfinderMob who = this.charge;
        boolean theirs = who != null && who.m_6084_() && who.m_9236_() == level && Minds.fear(who).stirred() && !Bonds.on(who)
            && who.m_20280_(this.body) < 30.0 * 30.0;
        if (!theirs && far < Shield.DANGER && PathPace.beat(now, this.body, 10) && Minds.take(MindBudget.Cost.PLACE, now)) {
            PathfinderMob next = this.weaker(level, true);
            if (next != null) {
                this.covers(next);
                theirs = true;
            }
        }
        this.housed = theirs && Minds.fear(this.charge).doorstep() != null;
        Shield.Stage stage = this.shield.step(new Shield.In(now, far, this.seen, this.body.m_21223_() / this.body.m_21233_(), theirs, this.housed));
        if (stage == Shield.Stage.OVER) {
            if (far > 20.0 || !this.seen) {
                Minds.voice(this.body, "safe", 0.85, now);
                this.frees(now);
            }
        }
        return stage.stands();
    }

    /** It is over: those he stood before come out from behind him, or out of the house. */
    private void frees(long now) {
        if (this.charge != null && this.charge.m_6084_()) {
            Minds.fear(this.charge).safe(now, 25);
        }
    }

    private int place() {
        List<Shields> all = this.charge == null ? null : BEFORE.get(this.charge.m_19879_());
        return all == null ? 0 : Math.max(0, all.indexOf(this));
    }

    private void goes(double[] spot, double y, double off, long now) {
        boolean moved = this.went == null || Math.hypot(this.went[0] - spot[0], this.went[1] - spot[1]) > 0.9;
        if (!moved && !this.body.m_21573_().m_26571_() || !PathPace.beat(now, this.body, 5) || !Minds.take(MindBudget.Cost.PATH, now)) {
            return;
        }
        if (this.body.m_21573_().m_26519_(spot[0], y, spot[1], off > 3.0 ? Fear.RUNS * 1.08 : 1.1)) {
            this.went = spot;
        } else {
            this.stuck = now + STUCK;
        }
    }

    /** Whether a blow at {@code at} is called for: a Marine who struck somebody by mishap in a fight with others gets none. */
    private static boolean foul(LivingEntity at) {
        return !(at instanceof SeaFighter fighter) || fighter.faction() != Faction.MARINE || fighter.foeNow() instanceof Civilian
            || fighter.foeNow() instanceof Child;
    }

    /** A blow at it when it is within reach and somebody was struck; true while the arm is on its way. */
    private boolean strikes(LivingEntity at, long now) {
        if (this.how < Fright.BLOWS || !this.seen || now < this.nextPunch || !at.m_6084_() || !foul(at)
            || this.body.m_20280_(at) > CivilianRules.PUNCH_REACH * CivilianRules.PUNCH_REACH) {
            return false;
        }
        this.nextPunch = now + CivilianRules.PUNCH_EVERY;
        this.swung = now;
        this.faces(at.m_20185_(), at.m_20189_());
        this.act(Gesture.NONE, now);
        this.body.m_6674_(InteractionHand.MAIN_HAND);
        if (at.m_6469_(this.body.m_269291_().m_269333_(this.body), CivilianRules.PUNCH)) {
            at.m_147240_(SHOVE, this.body.m_20185_() - at.m_20185_(), this.body.m_20189_() - at.m_20189_());
        }
        return true;
    }

    private void act(Gesture gesture, long now) {
        if (this.body.gesture() != gesture || gesture != Gesture.NONE && ((now - ((Acts) this.body).gestureStart()) & 0x3FFFFFFF) > 1150) {
            this.body.act(gesture, now);
        }
    }

    private void faces(double x, double z) {
        float to = (float) Math.toDegrees(Math.atan2(this.body.m_20185_() - x, z - this.body.m_20189_()));
        float yaw = this.body.f_20883_ + Math.max(-24.0F, Math.min(24.0F, (float) Math.IEEEremainder(to - this.body.f_20883_, 360.0)));
        this.body.m_146922_(yaw);
        this.body.f_20883_ = yaw;
        this.body.f_20885_ = yaw;
    }
}
