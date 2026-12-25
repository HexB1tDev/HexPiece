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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.mind.Nerve;
import com.hexhaki.piece.mind.Nerve.Stance;
import com.hexhaki.piece.server.Minds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/**
 * How a pirate or a Marine goes about a fight (the rules: mind/Nerve): once a second it weighs its foe against itself and whoever stands
 * beside it, and fights, keeps its distance, falls back on its comrades and calls them, runs, or gives itself up. Those who fight one foe
 * together come at it from different sides and do not fire through each other. A foe who gets out of its sight is looked for where it was
 * last seen, and lost if it is not there.
 *
 * <p>Those who came for the fight stand it whatever the odds: a ship's crew at their posts, a landing force, a warband.
 */
final class Wits {
    /** How near a comrade stands beside it; how far off its call is heard (blocks). */
    static final double BESIDE = 14.0;
    static final double CALL = 38.0;
    /** How long it goes after a foe it no longer sees, and when it gives it up (ticks). */
    static final int UNSEEN = 50;
    static final int LOST = 260;
    /** How many answer one call. */
    static final int ANSWER = 5;

    private final SeaFighter body;
    private Stance stance;
    private LivingEntity about;
    private long nextThink;
    private long nextCall;
    private long since;
    /** It has seen an opening: it goes in until then. */
    private long opening = -1;
    /** Those beside it who fight the same foe; which of them it is. */
    private List<SeaFighter> beside = List.of();
    private int place;
    private SeaFighter comrade;
    private double sx;
    private double sy;
    private double sz;
    private long seenAt;
    private boolean sees = true;
    private double lastX;
    private double lastZ;
    private int still;
    private int round = 1;

    Wits(SeaFighter body) {
        this.body = body;
    }

    /** Whether it has given itself up. */
    boolean yields() {
        return this.stance == Stance.YIELD && this.about != null;
    }

    /** Whether it runs from its foe, or falls back: no battle cry of its. */
    boolean losing() {
        return this.stance == Stance.FLEE || this.stance == Stance.RALLY || this.stance == Stance.YIELD;
    }

    private SeaTalk.Temper temper() {
        return SeaTalk.Temper.of(this.body.faction() == com.hexhaki.piece.Faction.MARINE ? SeaTalk.Speaker.MARINE : SeaTalk.Speaker.PIRATE,
            this.body.seed());
    }

    /** Whether it is one to give itself up. */
    private boolean gives() {
        return Math.floorMod(this.body.seed() >> 5, 100) < Nature.of(this.temper()).yields() * 100.0;
    }

    void forget() {
        this.stance = null;
        this.about = null;
        this.beside = List.of();
        this.comrade = null;
        this.opening = -1;
    }

    /** Its fight with {@code foe} this tick: true while it does something other than go at them. */
    boolean drives(ServerLevel level, long now, LivingEntity foe) {
        if (foe != this.about) {
            this.forget();
            this.about = foe;
            this.sees = true;
            this.saw(now, foe);
            this.nextThink = now;
        }
        double distance = Math.sqrt(foe.m_20280_(this.body));
        if (PathPace.beat(now, this.body, 10)) {
            this.sees = distance < 4.0 || Minds.sees(this.body, foe, this.sees, now);
            if (this.sees) {
                this.saw(now, foe);
            }
            double mx = this.body.m_20185_() - this.lastX;
            double mz = this.body.m_20189_() - this.lastZ;
            this.still = mx * mx + mz * mz < 0.12 ? this.still + 1 : 0;
            this.lastX = this.body.m_20185_();
            this.lastZ = this.body.m_20189_();
        }
        if (now >= this.nextThink) {
            this.nextThink = now + 20;
            this.think(level, now, foe, distance);
        }
        boolean gun = this.body.gun() != null;
        if (this.stance != Stance.FLEE && this.stance != Stance.YIELD && now - this.seenAt > UNSEEN) {
            return this.looksFor(now);
        }
        return switch (this.stance) {
            case FIGHT -> false;
            case HOLD -> this.holds(level, now, foe, distance, gun);
            case RALLY -> this.rallies(level, now, foe, distance);
            case FLEE -> {
                this.body.flee(foe, now);
                yield true;
            }
            case YIELD -> {
                this.body.m_21573_().m_26573_();
                this.body.face(foe);
                if (this.body.gesture() != Gesture.HANDS_UP) {
                    this.body.act(Gesture.HANDS_UP, now);
                }
                yield true;
            }
        };
    }

    private void saw(long now, LivingEntity foe) {
        this.seenAt = now;
        this.sx = foe.m_20185_();
        this.sy = foe.m_20186_();
        this.sz = foe.m_20189_();
    }

    /** The scales: itself and those beside it against its foe and theirs. */
    private void think(ServerLevel level, long now, LivingEntity foe, double distance) {
        List<SeaFighter> with = new ArrayList<>();
        SeaFighter nearest = null;
        double strength = 0.0;
        double danger = Minds.danger(foe, now);
        for (SeaFighter other : level.m_6443_(SeaFighter.class, this.body.m_20191_().m_82377_(CALL, 12.0, CALL), o -> o != this.body && o.m_6084_())) {
            double off = Math.sqrt(other.m_20280_(this.body));
            if (this.body.ally(other)) {
                if (off < BESIDE && !other.running()) {
                    strength += Danger.fighter(other.seaRank(), other.might(), other.gun() != null, other.m_21223_() / Math.max(1.0F, other.m_21233_()));
                    if (other.foeNow() == foe) {
                        with.add(other);
                    }
                } else if (off >= BESIDE && !other.running() && other.foeNow() != foe && (nearest == null || off < Math.sqrt(nearest.m_20280_(this.body)))) {
                    nearest = other;
                }
            } else if (other != foe && other.m_20280_(foe) < BESIDE * BESIDE && this.body.foe(other)) {
                danger += 0.6 * Minds.danger(other, now);
            }
        }
        ServerPlayer leader = this.body.leaderNow();
        if (leader != null && leader.m_20280_(this.body) < 24.0 * 24.0) {
            strength += Minds.danger(leader, now); // whoever sails with a strong captain has heart
        }
        with.add(this.body);
        with.sort(java.util.Comparator.comparingInt(net.minecraft.world.entity.Entity::m_19879_));
        this.place = with.indexOf(this.body);
        this.beside = with;
        this.comrade = nearest;
        if (this.body.resolved()) {
            this.stance = Stance.FIGHT;
            return;
        }
        double own = Danger.fighter(this.body.seaRank(), this.body.might(), this.body.gun() != null, this.body.m_21223_() / Math.max(1.0F, this.body.m_21233_()));
        double odds = Nerve.odds(own, strength, danger, this.temper()) * (this.body.sent(now) ? 2.2 : 1.0);
        boolean cornered = distance < 4.5 && this.losing() && this.still >= 2;
        boolean gives = this.gives();
        Stance next = this.stance == Stance.YIELD && distance < 9.0 && now - this.since < 200 ? Stance.YIELD
            : Nerve.stance(odds, this.stance, nearest != null && now - this.since < 400, cornered, gives);
        if (next != this.stance) {
            this.turns(level, now, foe, next, with.size());
        }
    }

    private void turns(ServerLevel level, long now, LivingEntity foe, Stance next, int together) {
        Stance was = this.stance;
        this.stance = next;
        this.since = now;
        if (was == Stance.YIELD) {
            this.body.endGesture(now);
        }
        switch (next) {
            case FIGHT -> {
                if (was != null && together > 1) {
                    Minds.voice(this.body, "charge", 0.8, now); // enough of them now
                }
            }
            case HOLD -> Minds.voice(this.body, "outmatched", was == null || was == Stance.FIGHT ? 0.5 : 0.0, now);
            case RALLY -> {
                Minds.voice(this.body, "callhelp", 0.9, now);
                this.calls(level, now, foe);
            }
            case YIELD -> Minds.voice(this.body, "yield", 1.0, now);
            default -> {
            }
        }
    }

    /** It calls the others: those free to come make for it. */
    private void calls(ServerLevel level, long now, LivingEntity foe) {
        if (now < this.nextCall) {
            return;
        }
        this.nextCall = now + 200;
        this.body.act(Gesture.CALL, now);
        int answered = 0;
        for (SeaFighter other : level.m_6443_(SeaFighter.class, this.body.m_20191_().m_82377_(CALL, 12.0, CALL), o -> o != this.body
            && o.free() && this.body.ally(o))) {
            other.march(this.body.m_20185_(), this.body.m_20189_(), now + 260);
            if (++answered >= ANSWER) {
                return;
            }
        }
    }

    /** At arm's length: back a step when they come on, round them, and in when their back is turned. */
    private boolean holds(ServerLevel level, long now, LivingEntity foe, double distance, boolean gun) {
        if (now < this.opening) {
            return false;
        }
        double least = Nerve.least(gun);
        if (!gun && distance < 9.0 && PathPace.beat(now, this.body, 10)) {
            Vec3 look = foe.m_20252_(1.0F);
            double back = (look.f_82479_ * (this.body.m_20185_() - foe.m_20185_()) + look.f_82481_ * (this.body.m_20189_() - foe.m_20189_())) / Math.max(0.1, distance);
            if (back < -0.3) {
                this.opening = now + 45;
                return false;
            }
        }
        if (distance < least - 2.0) {
            if (this.body.m_21573_().m_26571_() || PathPace.beat(now, this.body, 15)) {
                this.leg(level, now, foe, 8.0, 1.3);
            }
            return true;
        }
        if (distance < least || !gun && distance < Nerve.most(false)) {
            this.body.m_21573_().m_26573_();
            this.body.face(foe);
            if (PathPace.beat(now, this.body, 60) || this.still >= 2 && PathPace.beat(now, this.body, 10)) {
                this.round = -this.round; // the other way round
            }
            this.body.m_21566_().m_24988_(distance < least ? -0.75F : 0.0F, 0.6F * this.round);
            return gun ? this.body.m_21573_().m_26571_() && distance < least : true;
        }
        if (gun && distance <= MarineGuns.RANGE) {
            return false; // from here it shoots
        }
        this.body.near(foe, 1.0, now, 8);
        return true;
    }

    /** Back to the others; once it stands with them it weighs the odds anew. */
    private boolean rallies(ServerLevel level, long now, LivingEntity foe, double distance) {
        SeaFighter to = this.comrade;
        if (to == null || !to.m_6084_() || to.m_20280_(foe) < 36.0) {
            this.leg(level, now, foe, 11.0, 1.35);
            return true;
        }
        if (to.m_20280_(this.body) < 25.0) {
            this.nextThink = Math.min(this.nextThink, now + 2);
            this.calls(level, now, foe);
            this.body.m_21573_().m_26573_();
            this.body.face(foe);
            return true;
        }
        this.body.near(to, 1.35, now, 10);
        return true;
    }

    private void leg(ServerLevel level, long now, LivingEntity foe, double far, double speed) {
        if (!this.body.m_21573_().m_26571_() && !PathPace.beat(now, this.body, 20) || !Minds.take(MindBudget.Cost.PATH, now)) {
            return;
        }
        double[] to = Minds.away(this.body, foe.m_20185_(), foe.m_20189_(), far, level);
        if (to != null) {
            this.body.m_21573_().m_26519_(to[0], to[1], to[2], speed);
        }
    }

    /** Where its foe was last seen; not there, it looks about and lets it go. */
    private boolean looksFor(long now) {
        double dx = this.sx - this.body.m_20185_();
        double dz = this.sz - this.body.m_20189_();
        if (now - this.seenAt > LOST) {
            Minds.voice(this.body, "lost", 0.7, now);
            this.body.lose(now);
            this.forget();
            return true;
        }
        if (dx * dx + dz * dz > 4.0) {
            this.body.near(this.sx, this.sy, this.sz, 1.1, now, 10);
        } else {
            this.body.m_21573_().m_26573_();
            if (this.body.gesture() != Gesture.LOOKOUT) {
                this.body.act(Gesture.LOOKOUT, now);
            }
        }
        return true;
    }

    /**
     * The spot it comes at {@code foe} from, {@code distance} off, when others go for them too: each from a side of their own; null: straight
     * at them.
     */
    double[] side(LivingEntity foe, double distance) {
        int of = this.beside.size();
        if (of < 2 || this.place == 0 || distance < 5.0) {
            return null;
        }
        SeaFighter first = this.beside.get(0);
        double a = Math.atan2(first.m_20189_() - foe.m_20189_(), first.m_20185_() - foe.m_20185_()) + Nerve.side(this.place, of);
        return new double[] {foe.m_20185_() + Math.cos(a) * 3.2, foe.m_20186_(), foe.m_20189_() + Math.sin(a) * 3.2};
    }

    /** Whether nobody of its own stands in the line of a shot from {@code eye} along {@code way}, {@code reach} long. */
    boolean clear(Vec3 eye, Vec3 way, double reach) {
        LivingEntity held = com.hexhaki.piece.server.HoldupServer.hostage(this.about);
        if (held != null && held.m_20191_().m_82400_(0.5).m_82371_(eye, eye.m_82549_(way.m_82490_(reach))).isPresent()) {
            return false; // somebody is held in front of them
        }
        for (SeaFighter other : this.beside) {
            if (other == this.body || !other.m_6084_()) {
                continue;
            }
            double x = other.m_20185_() - eye.f_82479_;
            double y = other.m_20186_() + other.m_20206_() * 0.6 - eye.f_82480_;
            double z = other.m_20189_() - eye.f_82481_;
            double along = x * way.f_82479_ + y * way.f_82480_ + z * way.f_82481_;
            if (along > 0.4 && along < reach && x * x + y * y + z * z - along * along < 0.8) {
                return false;
            }
        }
        return true;
    }

    /** A step to one side: somebody stood in the line. */
    void steps(long now) {
        this.body.m_21573_().m_26573_();
        this.body.m_21566_().m_24988_(0.0F, (this.place % 2 == 0 ? 0.8F : -0.8F));
    }

    /** It runs from {@code foe} (npc/SeaFighter.terror) and gets no further, with them upon it: it gives itself up, or turns on them. */
    boolean caught(LivingEntity foe, long now) {
        double mx = this.body.m_20185_() - this.lastX;
        double mz = this.body.m_20189_() - this.lastZ;
        this.lastX = this.body.m_20185_();
        this.lastZ = this.body.m_20189_();
        this.still = mx * mx + mz * mz < 0.12 && foe.m_20280_(this.body) < 14.0 ? this.still + 1 : 0;
        if (this.still < 3) {
            return false;
        }
        this.forget();
        this.about = foe;
        this.saw(now, foe);
        this.still = 0;
        this.since = now;
        this.nextThink = now + 60;
        boolean gives = this.gives();
        this.stance = gives ? Stance.YIELD : Stance.FIGHT;
        Minds.voice(this.body, gives ? "yield" : "battle", 1.0, now);
        return true;
    }

    /** Struck with its hands up: it is over with that. */
    void struck(long now) {
        if (this.stance == Stance.YIELD) {
            this.stance = Stance.FLEE;
            this.since = now;
            this.body.endGesture(now);
        }
        this.nextThink = Math.min(this.nextThink, now + 3);
    }
}
