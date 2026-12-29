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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.mind.Dread;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.MindBudget;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.mind.Room;
import com.hexhaki.piece.mind.Shield;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PathPace;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;

/**
 * One body's fright carried out (the rules: mind/Fright): where it runs, the house it hides in and the door it peeks out of, how it stands
 * and what it says at each stage. It hides by a bed: the game keeps an index of them, so a house is found without searching the village,
 * and the way to it says which door it lies behind. With no house in reach it runs across open ground.
 *
 * <p>It thinks every quarter of a second, on beats of its own, and every search it makes comes out of the one purse all share
 * ({@link Minds#take}).
 */
public final class Fear {
    /** How far off it knows of a bed (blocks), up and down, and how many hide by one. */
    static final int REACH = 32;
    static final int UP = 12;
    static final int ROOM = 4;
    static final double RUNS = 1.4;
    static final double STEALS = 0.75;
    static final int TRIES = 4;
    /** How near one it shuns may come, and how long after a scare the next one of the kind waits (ticks). */
    static final double SHUNS_NEAR = 11.0;
    static final long SHUNS_GAP = 500L;
    /**
     * A Buster Call: how far off it knows of a house then, how long until it tries for one again, from how far off it runs towards one it sees no way to
     * yet, and how long an embrace holds it (blocks, ticks).
     */
    static final int REACH_DOOMED = 56;
    static final int AGAIN = 80;
    static final double FAR = 18.0;
    static final int TEARS_LOOSE = 50;

    /** A place to hide: the bed it is by, where to keep down, where to peek from, the door (null: none), the way out of it. */
    private record Refuge(long bed, double[] keep, double[] peek, BlockPos door, double[] out) {
        /** The way out of it that everybody in it shares. */
        long at() {
            return this.door != null ? this.door.m_121878_() : BlockPos.m_121882_((int) Math.floor(this.peek[0]), (int) this.peek[1], (int) Math.floor(this.peek[2]));
        }
    }

    /** Whether it keeps down in the house whose way out is {@code door}. */
    boolean behind(long door) {
        return this.refuge != null && this.fright.stage() == Fright.Stage.HIDE && this.refuge.at() == door;
    }

    /** Somebody who hid with it called that it is over. */
    void called(long now, int after) {
        this.fright.called(now, after);
    }

    /** The way out of the house it keeps down in, or null: it is in none. */
    double[] doorstep() {
        Fright.Stage stage = this.fright.stage();
        return this.refuge != null && (stage == Fright.Stage.HIDE || stage == Fright.Stage.PEEK) ? this.refuge.out : null;
    }

    /** Whoever stood before it says that it is over. */
    void safe(long now, int after) {
        this.fright.safe(now, after);
    }

    private final PathfinderMob body;
    private final SeaTalk.Temper temper;
    private final Fright fright;
    /** His stand before somebody weaker, or null. */
    private Shields stand;
    /** It keeps behind the back of somebody who stands before it. */
    private boolean backed;
    private final Nature nature;
    private LivingEntity from;
    /** Where what it fears was last seen. */
    private double fx;
    private double fz;
    private double[] where;
    private Refuge refuge;
    private final Set<Long> barred = new HashSet<>();
    private int tries;
    private long nextSeek;
    private long nextLeg;
    private double lastFar;
    private double lastX;
    private double lastZ;
    private int still;
    private boolean seen;
    private boolean flails;
    private boolean opened;
    private Fright.Stage shown = Fright.Stage.CALM;
    private Gesture posed = Gesture.NONE;
    private long nextShun;
    // a Buster Call over the island it is on: from when it knows, until when, and where from it comes
    private long doomFrom;
    private long doomUntil;
    private double doomX;
    private double doomZ;
    /** A house too far off to know the whole way to: it makes for it, a stretch at a time (x, z; null: none). */
    private double[] toward;
    // what it has heard of and has not taken in yet
    private long heardAt = -1;
    private int heardHow;
    private LivingEntity heardOf;
    private double[] heardWhere;
    private boolean heardMourned;

    /** Of {@code body} (one of the {@link Acts}), of {@code temper}. */
    public Fear(PathfinderMob body, SeaTalk.Temper temper) {
        this.body = body;
        this.temper = temper;
        this.nature = Nature.of(temper);
        this.fright = new Fright(this.nature, body.m_20148_().hashCode());
    }

    public Nature nature() {
        return this.nature;
    }

    /** Whether it runs or hides now. */
    public boolean afraid() {
        return this.fright.stage().afraid();
    }

    /** Whether its fright, or what is left of it, moves it now: nothing else does. */
    public boolean on() {
        return this.stand != null || this.fright.stage() != Fright.Stage.CALM;
    }

    /** Whether he stands up to {@code by} now, for somebody weaker: a blow of its does not send him running. */
    public boolean stands(LivingEntity by) {
        return this.stand != null && this.stand.against(by);
    }

    /** Whether it is afraid, or about to be: something it has heard of has yet to sink in. */
    boolean stirred() {
        return this.heardAt >= 0 || this.on();
    }

    public Fright.Stage stage() {
        return this.fright.stage();
    }

    /** What it is afraid of (null: nothing). */
    public LivingEntity of() {
        return this.stand != null ? this.stand.from() : this.on() ? this.from : null;
    }

    /**
     * It takes in at {@code when} what {@code by} did ({@code how} bad: mind/Fright), at {@code at} (null: where they stand); {@code mourned}:
     * to someone it goes back for.
     */
    public void hear(LivingEntity by, int how, double[] at, boolean mourned, long when) {
        if (by == null || by == this.body || this.heardAt >= 0 && this.heardHow >= how || Minds.own(this.body, by) || Bonds.heard(this.body, by)
            || Homefront.holds(this.body, by)) {
            return; // (its player is beside it: it keeps to them; one of a player's family away from them goes home)
        }
        this.takes(by, how, at, mourned, when);
    }

    /** It gets away from {@code by} now, whoever is beside it (server/Bonds). */
    void flees(LivingEntity by, int how, long now) {
        this.takes(by, how, null, false, now + 1);
    }

    private void takes(LivingEntity by, int how, double[] at, boolean mourned, long when) {
        this.heardAt = when;
        this.heardHow = how;
        this.heardOf = by;
        this.heardWhere = at;
        this.heardMourned = mourned;
    }

    /**
     * A Buster Call is on over its island until {@code until} (server/BusterServer says so again and again): from {@code when} on it runs for its
     * life, whatever it is at, out of its bed, its chair or a dance. The guns are at (x, z).
     */
    void dooms(double x, double z, long until, long when) {
        if (when >= this.doomUntil) {
            this.doomFrom = when;
        }
        this.doomUntil = Math.max(this.doomUntil, until);
        this.doomX = x;
        this.doomZ = z;
    }

    /** Whether it runs for its life from a Buster Call. */
    public boolean doomed(long now) {
        return now >= this.doomFrom && now < this.doomUntil;
    }

    /** The first it does then: up, and nothing else matters. False: it is in somebody's arms, for a moment yet. */
    private boolean caught(ServerLevel level, long now) {
        Acts acts = (Acts) this.body;
        if (acts.gesture().together()) {
            if (now - this.doomFrom < TEARS_LOOSE) {
                return false;
            }
            RomanceActs.loose(this.body, level, now);
            acts.act(Gesture.NONE, now);
        }
        if (this.body.m_5803_()) {
            this.body.m_5796_();
        }
        if (this.body.m_20159_()) {
            this.body.m_8127_();
        }
        if (this.stand != null) {
            this.stand.ends(now);
            this.stand = null;
        }
        if (this.fright.doom(this.doomUntil, now)) {
            this.from = null;
            this.where = null;
            this.seen = false;
            this.backed = false;
            this.fx = this.doomX;
            this.fz = this.doomZ;
            this.tries = 0;
            this.nextSeek = now;
            this.shown = Fright.Stage.CALM; // (whoever ran already runs as from this)
        }
        return true;
    }

    /** It is calmed: whatever it ran from, it stops. */
    public void calm(long now) {
        this.heardAt = -1;
        if (this.stand != null) {
            this.stand.ends(now);
            this.stand = null;
        }
        if (this.on()) {
            this.fright.calm(now);
            this.over(now);
        }
    }

    private boolean held() {
        return ((Acts) this.body).gesture().together() || this.body.m_20159_() || this.body.m_5803_();
    }

    /** Its tick: true while its fright moves it. */
    public boolean drives(ServerLevel level, long now) {
        if (this.heardAt >= 0 && now >= this.heardAt) {
            this.takesIn(level, now);
        }
        if (this.doomed(now) && Decks.aboard(this.body) == null && !(this.body.m_20202_() instanceof com.hexhaki.piece.fleet.FleetShip) && !this.caught(level, now)) {
            return false;
        }
        if (this.stand != null) {
            if (this.held()) {
                this.calm(now);
                return false;
            }
            if (this.stand.drives(level, now)) {
                return true;
            }
            Shields was = this.stand;
            this.stand = null;
            was.ends(now);
            if (was.broken()) {
                this.takes(was.from(), Fright.BLOWS, null, false, now + 1); // he can no more: he runs himself
            }
            return false;
        }
        Fright.Stage stage = this.fright.stage();
        if (stage == Fright.Stage.CALM) {
            if (PathPace.beat(now, this.body, 40) && now >= this.nextShun) {
                this.meets(level, now);
            }
            return false;
        }
        if (this.held()) {
            this.calm(now);
            return false;
        }
        if (PathPace.beat(now, this.body, 5)) {
            stage = this.think(level, now);
        }
        if (stage != this.shown) {
            this.enter(level, stage, now);
        }
        if (stage == Fright.Stage.CALM) {
            this.over(now);
            return false;
        }
        this.keep(level, stage, now);
        return true;
    }

    private void takesIn(ServerLevel level, long now) {
        if (this.doomed(now)) {
            this.heardAt = -1; // what is one man to a Buster Call?
            this.heardOf = null;
            return;
        }
        boolean may = this.stand == null && !this.on() && Shields.may(this.body);
        if (may && !Minds.take(MindBudget.Cost.PLACE, now)) {
            this.heardAt = now + 1;
            return;
        }
        this.heardAt = -1;
        LivingEntity by = this.heardOf;
        this.heardOf = null;
        if (by == null || by.m_9236_() != this.body.m_9236_() || this.held() || ShipFamily.stands(this.body) || Decks.aboard(this.body) != null) {
            return; // (aboard there is nowhere to run to, and a ship's people hold together)
        }
        if (this.stand != null) {
            this.stand.hears(by, this.heardHow);
            return;
        }
        if (may) {
            this.stand = Shields.rises((com.hexhaki.piece.npc.Civilian) this.body, this.temper, by, this.heardHow, now, level);
            if (this.stand != null) {
                return; // somebody weaker is about: he does not run
            }
        }
        double far = Math.sqrt(by.m_20280_(this.body));
        boolean anew = this.fright.alarm(this.heardHow, far, this.heardMourned, now);
        if (anew || this.from == null) {
            if (this.from != by) {
                this.tries = 0;
                this.nextSeek = now;
            }
            this.from = by;
            this.fx = by.m_20185_();
            this.fz = by.m_20189_();
            this.lastFar = far;
            this.seen = true;
        }
        if (this.heardWhere != null && this.heardMourned) {
            this.where = this.heardWhere;
        }
    }

    /** A player it saw kill, near again. */
    private void meets(ServerLevel level, long now) {
        ServerPlayer player = Minds.shunned(this.body, level, SHUNS_NEAR, now);
        if (player == null) {
            return;
        }
        this.nextShun = now + SHUNS_GAP;
        Minds.voice(this.body, "dread", 0.7, now);
        this.hear(player, Minds.dreads(this.body, player, now) >= Dread.KILLED * 0.8 ? Fright.BLOWS : Fright.NOISE, null, false, now + 4);
    }

    private Fright.Stage think(ServerLevel level, long now) {
        boolean gone = this.from == null || !this.from.m_6084_() || this.from.m_9236_() != level;
        double far = gone ? Fright.GONE : Math.sqrt(this.from.m_20280_(this.body));
        Fright.Stage stage = this.fright.stage();
        if (gone) {
            this.seen = false;
        } else if (far < 40.0) {
            this.seen = Minds.sees(this.body, this.from, this.seen && far < 12.0, now);
            if (this.seen) {
                this.fx = this.from.m_20185_();
                this.fz = this.from.m_20189_();
            }
        } else {
            this.seen = false;
        }
        boolean chased = !gone && far < 15.0 && this.lastFar - far > (stage == Fright.Stage.RUN ? -0.35 : 0.55);
        this.lastFar = far;
        double mx = this.body.m_20185_() - this.lastX;
        double mz = this.body.m_20189_() - this.lastZ;
        this.still = mx * mx + mz * mz < 0.03 ? this.still + 1 : 0;
        this.lastX = this.body.m_20185_();
        this.lastZ = this.body.m_20189_();
        if (stage == Fright.Stage.HIDE && this.refuge != null && Minds.watched(this.refuge.at(), this.body.m_19879_(), now)) {
            this.fright.waits(now); // somebody is at the door: one at a time
        }
        Fright.Stage next = this.fright.step(new Fright.In(now, far, this.seen, chased, this.still >= 3, this.place(stage)));
        if (this.refuge != null) {
            if (next == Fright.Stage.PEEK) {
                Minds.watches(this.refuge.at(), this.body.m_19879_(), now);
            } else if (stage == Fright.Stage.PEEK) {
                Minds.passes(this.refuge.at(), this.body.m_19879_());
            }
        }
        return next;
    }

    private boolean at(double[] spot, double near) {
        double dx = spot[0] - this.body.m_20185_();
        double dz = spot[2] - this.body.m_20189_();
        return dx * dx + dz * dz < near * near && Math.abs(spot[1] - this.body.m_20186_()) < 1.7;
    }

    private Fright.Place place(Fright.Stage stage) {
        if (stage == Fright.Stage.MOURN) {
            return this.where != null && this.at(this.beside(), 1.6) ? Fright.Place.DOOR : Fright.Place.WAY;
        }
        if (this.backed && (stage == Fright.Stage.RUN || stage == Fright.Stage.COWER)) {
            return Fright.Place.BACKED;
        }
        if (this.refuge == null) {
            return Fright.Place.NONE;
        }
        if (stage == Fright.Stage.PEEK) {
            return this.at(this.refuge.peek, 1.0) ? Fright.Place.DOOR : Fright.Place.WAY;
        }
        return this.at(this.refuge.keep, 0.8) ? Fright.Place.THERE : Fright.Place.WAY;
    }

    /** Where it stands by the place it mourns at: each on a side of their own. */
    private double[] beside() {
        double a = this.body.m_19879_() * 2.399963; // (no two of them on the same side)
        return new double[] {this.where[0] + Math.cos(a) * 1.7, this.where[1], this.where[2] + Math.sin(a) * 1.7};
    }

    private void pose(Gesture gesture, long now) {
        Acts acts = (Acts) this.body;
        if (this.posed != gesture || gesture != Gesture.NONE && (acts.gesture() != gesture || ((now - acts.gestureStart()) & 0x3FFFFFFF) > 1150)) {
            this.posed = gesture;
            acts.act(gesture, now);
        }
    }

    /** It comes to {@code stage}. */
    private void enter(ServerLevel level, Fright.Stage stage, long now) {
        if (this.opened && stage != Fright.Stage.PEEK && stage != Fright.Stage.OUT) {
            this.door(level, false);
        }
        this.shown = stage;
        boolean worst = this.fright.level() >= Fright.DEATH;
        boolean doomed = this.doomed(now);
        switch (stage) {
            case START -> {
                this.body.m_21573_().m_26573_();
                this.pose(Gesture.GASP, now);
                Minds.voice(this.body, doomed ? "buster" : worst ? "murder" : "scared", doomed ? 1.0 : this.nature.warns(), now);
            }
            case RUN -> {
                this.flails = !this.man() && (doomed || this.fright.level() >= Fright.BLOWS && this.body.m_217043_().m_188500_() < this.nature.flails());
                this.pose(this.flails ? Gesture.PANIC : Gesture.NONE, now);
                this.nextLeg = 0L;
                if (doomed) {
                    Minds.voice(this.body, "buster", 0.8, now);
                } else if (!worst) {
                    Minds.voice(this.body, "scared", this.nature.warns() * 0.4, now);
                }
                this.runs(level, now, true);
            }
            case LOOK -> {
                this.body.m_21573_().m_26573_();
                this.pose(this.fright.level() >= Fright.BLOWS ? Gesture.GLANCE : Gesture.NONE, now);
            }
            case HIDE -> {
                this.body.m_21573_().m_26573_();
                Minds.voice(this.body, doomed ? "roof" : "hush", doomed ? 0.7 : 0.3, now);
            }
            case PEEK -> {
                this.pose(Gesture.NONE, now);
                this.go(this.refuge == null ? null : this.refuge.peek, STEALS, now);
            }
            case OUT -> {
                this.pose(Gesture.NONE, now);
                Minds.voice(this.body, "allclear", 0.8, now);
                if (this.refuge != null) {
                    Minds.passes(this.refuge.at(), this.body.m_19879_());
                    Minds.clear(this.body, level, this.refuge.at(), now);
                }
                this.go(this.refuge == null ? null : this.refuge.out, STEALS, now);
            }
            case MOURN -> {
                this.pose(Gesture.NONE, now);
                this.nextLeg = 0L;
            }
            case COWER -> {
                this.body.m_21573_().m_26573_();
                this.pose(this.man() ? Gesture.FISTS : Gesture.COWER, now); // (a man with his back to the wall puts up his fists)
                if (!this.man()) {
                    Minds.voice(this.body, "plead", 0.9, now);
                }
            }
            default -> {
            }
        }
    }

    /** It keeps at {@code stage} for this tick. */
    private void keep(ServerLevel level, Fright.Stage stage, long now) {
        switch (stage) {
            case START -> this.turn(this.fx, this.fz, 30.0F);
            case COWER -> {
                if (PathPace.beat(now, this.body, 5)) {
                    this.backs(now);
                }
                this.turn(this.fx, this.fz, 30.0F);
            }
            case RUN -> {
                if (PathPace.beat(now, this.body, 10)) {
                    this.runs(level, now, false);
                }
                if (this.backed && this.posed == Gesture.SHELTER) {
                    this.turn(this.fx, this.fz, 20.0F);
                }
            }
            case LOOK -> {
                this.turn(this.fx, this.fz, 26.0F);
                this.body.m_21563_().m_24946_(this.fx, this.body.m_146892_().f_82480_ - 0.1, this.fz);
            }
            case HIDE -> {
                if (this.refuge == null || this.at(this.refuge.keep, 0.8)) {
                    if (this.body.m_21573_().m_26571_() || this.fright.at(now) > 8) {
                        this.body.m_21573_().m_26573_();
                        this.pose(this.man() && !this.doomed(now) ? Gesture.NONE : Gesture.HUDDLE, now); // (a man waits on his feet, but not under fire)
                    }
                } else if (this.body.m_21573_().m_26571_() && PathPace.beat(now, this.body, 20)) {
                    this.pose(Gesture.NONE, now);
                    this.go(this.refuge.keep, STEALS, now);
                }
            }
            case PEEK -> {
                if (!this.fright.arrived()) {
                    if (this.body.m_21573_().m_26571_() && PathPace.beat(now, this.body, 20)) {
                        this.go(this.refuge == null ? null : this.refuge.peek, STEALS, now);
                    }
                    return;
                }
                if (this.posed != Gesture.PEEK) {
                    this.body.m_21573_().m_26573_();
                    this.door(level, true);
                    Minds.voice(this.body, "peek", 0.4, now);
                }
                this.pose(Gesture.PEEK, now);
                double[] out = this.refuge == null ? null : this.refuge.out;
                if (out == null || this.at(out, 0.7)) {
                    this.turn(this.fx, this.fz, 18.0F);
                } else {
                    this.turn(out[0], out[2], 18.0F);
                }
            }
            case OUT -> {
                if (this.opened && this.refuge != null && this.refuge.door != null
                    && this.body.m_20275_(this.refuge.door.m_123341_() + 0.5, this.refuge.door.m_123342_(), this.refuge.door.m_123343_() + 0.5) > 5.0) {
                    this.door(level, false);
                }
                if (this.body.m_21573_().m_26571_()) {
                    this.pose(this.fright.at(now) % 90 < 45 ? Gesture.LOOKOUT : Gesture.NONE, now); // is it really over?
                }
            }
            case MOURN -> {
                if (this.where == null) {
                    return;
                }
                if (this.fright.arrived()) {
                    this.turn(this.where[0], this.where[2], 14.0F);
                    if (this.posed != Gesture.MOURN) {
                        this.body.m_21573_().m_26573_();
                        Minds.voice(this.body, "mourn", 0.85, now);
                    }
                    this.pose(Gesture.MOURN, now);
                } else if (this.body.m_21573_().m_26571_() && PathPace.beat(now, this.body, 20)) {
                    this.go(this.beside(), STEALS, now);
                }
            }
            default -> {
            }
        }
    }

    /** On its feet and away: to a house it knows of, else across open ground. {@code first}: it has only just set off. */
    private void runs(ServerLevel level, long now, boolean first) {
        boolean done = this.body.m_21573_().m_26571_();
        boolean doomed = this.doomed(now);
        this.backed = false;
        if (doomed && this.refuge == null && this.tries >= TRIES && now >= this.nextSeek + AGAIN) {
            this.tries = 0; // somewhere there must be a roof
            this.nextSeek = now;
            this.barred.clear();
        }
        if (this.refuge != null && (first || done)) {
            if (++this.tries > TRIES * 2) {
                this.barred.add(this.refuge.bed);
                this.leave();
            } else {
                this.go(this.refuge.keep, RUNS, now);
            }
            return;
        }
        if (this.refuge != null) {
            return;
        }
        if (this.fright.level() >= Fright.BLOWS && this.tries < TRIES && now >= this.nextSeek && Minds.take(MindBudget.Cost.PLACE, now)
            && this.seek(level, now)) {
            return;
        }
        if (!doomed && this.fright.level() >= Fright.BLOWS && this.backs(now)) {
            return;
        }
        if ((done || now >= this.nextLeg) && Minds.take(MindBudget.Cost.PATH, now)) {
            if (doomed) {
                // towards a house, or else up the street and down again: there is no way that leads out of it
                double a = this.toward != null ? Math.atan2(this.body.m_20189_() - this.toward[1], this.body.m_20185_() - this.toward[0]) : this.body.m_217043_().m_188500_() * Math.PI * 2.0;
                this.toward = null;
                this.fx = this.body.m_20185_() + Math.cos(a) * 6.0;
                this.fz = this.body.m_20189_() + Math.sin(a) * 6.0;
            }
            double[] to = Minds.away(this.body, this.fx, this.fz, 11.0, level);
            if (to != null) {
                this.body.m_21573_().m_26519_(to[0], to[1], to[2], RUNS);
            }
            this.nextLeg = now + 30 + this.body.m_217043_().m_188503_(10);
        }
    }

    private boolean man() {
        return this.body instanceof com.hexhaki.piece.npc.Civilian c && !c.female();
    }

    /** Behind the back of the man who stands before it, if one does and is near: there, or on its way there. */
    private boolean backs(long now) {
        Shields before = Shields.before(this.body);
        PathfinderMob man = before == null ? null : before.body();
        this.backed = man != null && man.m_20280_(this.body) < 64.0 && Math.abs(man.m_20186_() - this.body.m_20186_()) < 2.0;
        if (!this.backed) {
            return false;
        }
        if (Shield.kept(this.body.m_20185_(), this.body.m_20189_(), man.m_20185_(), man.m_20189_(), this.fx, this.fz)) {
            this.body.m_21573_().m_26573_();
            this.pose(Gesture.SHELTER, now);
            return true;
        }
        double[] spot = Shield.behind(man.m_20185_(), man.m_20189_(), this.fx, this.fz, 0);
        this.pose(Gesture.NONE, now);
        this.go(new double[] {spot[0], man.m_20186_(), spot[1]}, RUNS, now);
        return true;
    }

    private void go(double[] spot, double speed, long now) {
        if (spot != null && Minds.take(MindBudget.Cost.PATH, now)) {
            this.body.m_21573_().m_26519_(spot[0], spot[1], spot[2], speed);
        }
    }

    /** A bed to hide by: the nearest that does not lie past what it runs from and is not full. True once it is on its way there. */
    private boolean seek(ServerLevel level, long now) {
        BlockPos me = this.body.m_20183_();
        List<BlockPos> beds = level.m_8904_().m_27138_(type -> type.m_203565_(PoiTypes.f_218060_), at -> Math.abs(at.m_123342_() - me.m_123342_()) <= UP
            && !this.barred.contains(at.m_121878_()), me, this.doomed(level.m_46467_()) ? REACH_DOOMED : REACH, PoiManager.Occupancy.ANY).limit(64).toList();
        BlockPos best = null;
        double least = Double.MAX_VALUE;
        for (BlockPos bed : beds) {
            int others = Minds.hiding(bed.m_121878_());
            if (others >= ROOM) {
                continue;
            }
            double score = score(this.body.m_20185_(), this.body.m_20189_(), this.fx, this.fz, bed.m_123341_() + 0.5, bed.m_123343_() + 0.5,
                Math.abs(bed.m_123342_() - me.m_123342_()), others);
            if (score < least) {
                least = score;
                best = bed;
            }
        }
        if (best == null) {
            this.tries = TRIES; // no house about: open ground
            return false;
        }
        if (!Minds.take(MindBudget.Cost.PATH, now)) {
            this.nextSeek = now + 5;
            return false;
        }
        this.tries++;
        Path way = this.body.m_21573_().m_7864_(best, 1);
        if (way == null || way.m_77398_() == 0 || !way.m_77403_()) {
            if (this.doomed(now) && Math.hypot(best.m_123341_() - me.m_123341_(), best.m_123343_() - me.m_123343_()) > FAR) {
                this.toward = new double[] {best.m_123341_() + 0.5, best.m_123343_() + 0.5};
                this.tries--;
                this.nextSeek = now + 20;
                return false;
            }
            this.barred.add(best.m_121878_());
            this.nextSeek = now + 10;
            return false;
        }
        Refuge found = this.house(level, best, way);
        if (found == null) {
            this.barred.add(best.m_121878_()); // no room left in it
            this.nextSeek = now + 5;
            return false;
        }
        this.refuge = found;
        Minds.hides(found.bed, this.body.m_19879_(), found.keep);
        this.tries = 0;
        this.body.m_21573_().m_26536_(way, RUNS);
        return true;
    }

    /** How little one at (x, z), running from (fx, fz), likes to run to (bx, bz), {@code up} storeys' blocks away and with {@code others} in it. */
    static double score(double x, double z, double fx, double fz, double bx, double bz, double up, int others) {
        double way = Math.hypot(bx - x, bz - z);
        double there = Math.hypot(bx - fx, bz - fz);
        // how near the straight way there comes to it
        double t = way < 1.0e-6 ? 0.0 : Math.max(0.0, Math.min(1.0, ((fx - x) * (bx - x) + (fz - z) * (bz - z)) / (way * way)));
        double past = Math.hypot(x + (bx - x) * t - fx, z + (bz - z) * t - fz);
        return way + up * 1.5 + others * 7.0 + Math.max(0.0, 14.0 - there) * 2.0 + Math.max(0.0, 7.0 - past) * 4.0;
    }

    /**
     * The house about {@code bed}, as {@code way} goes into it: its last door on the way, or where the roof begins, and a spot of its own in
     * it to keep down at (mind/Room). Null: no room left.
     */
    private Refuge house(ServerLevel level, BlockPos bed, Path way) {
        int last = way.m_77398_() - 1;
        int in = -1;
        BlockPos door = null;
        for (int i = last; i >= 0 && door == null; i--) {
            BlockPos at = way.m_77375_(i).m_77288_();
            if (level.m_8055_(at).m_60734_() instanceof DoorBlock) {
                door = at;
                in = i;
            }
        }
        if (door == null) {
            in = last;
            while (in > 0 && Minds.covered(level, way.m_77375_(in - 1).m_77288_())) {
                in--;
            }
        }
        BlockPos end = way.m_77375_(last).m_77288_();
        int[] at = Room.pick(new int[] {end.m_123341_(), end.m_123342_(), end.m_123343_()},
            door == null ? null : new int[] {door.m_123341_(), door.m_123342_(), door.m_123343_()}, (x, y, z) -> stands(level, x, y, z), Minds.spots(),
            this.body.m_20148_().hashCode());
        if (at == null) {
            return null;
        }
        int peek = Math.min(last, door == null ? in : in + 1);
        int out = Math.max(0, in - 2 - Math.floorMod(this.body.m_19879_(), 3) * 2); // (not all to the same doorstep)
        return new Refuge(bed.m_121878_(), new double[] {at[0] + 0.5, at[1], at[2] + 0.5}, middle(way, peek), door, middle(way, out));
    }

    /** Whether somebody can stand at (x, y, z): room for the feet and the head, firm ground under them, a roof over them. */
    private static boolean stands(ServerLevel level, int x, int y, int z) {
        BlockPos feet = new BlockPos(x, y, z);
        BlockPos head = new BlockPos(x, y + 1, z);
        BlockPos under = new BlockPos(x, y - 1, z);
        return Loaded.at(level, feet) && level.m_8055_(feet).m_60812_(level, feet).m_83281_() && level.m_8055_(head).m_60812_(level, head).m_83281_()
            && !level.m_8055_(under).m_60812_(level, under).m_83281_() && Minds.covered(level, feet);
    }

    private static double[] middle(Path way, int i) {
        BlockPos at = way.m_77375_(i).m_77288_();
        return new double[] {at.m_123341_() + 0.5, at.m_123342_(), at.m_123343_() + 0.5};
    }

    /** The door of its hiding place opened to look out, and closed again. */
    private void door(ServerLevel level, boolean open) {
        BlockPos at = this.refuge == null ? null : this.refuge.door;
        this.opened = open && at != null;
        if (at == null || !Loaded.at(level, at)) {
            return;
        }
        BlockState state = level.m_8055_(at);
        if (state.m_60734_() instanceof DoorBlock door && DoorBlock.m_52817_(state) && door.m_52815_(state) != open) {
            door.m_153165_(this.body, level, state, at, open);
        }
    }

    /** It turns to face (x, z), by {@code most} degrees a tick, the body with the head. */
    private void turn(double x, double z, float most) {
        float to = (float) Math.toDegrees(Math.atan2(this.body.m_20185_() - x, z - this.body.m_20189_()));
        float way = (float) Math.IEEEremainder(to - this.body.f_20883_, 360.0);
        float yaw = this.body.f_20883_ + Math.max(-most, Math.min(most, way));
        this.body.m_146922_(yaw);
        this.body.f_20883_ = yaw;
        this.body.f_20885_ = yaw;
    }

    private void leave() {
        if (this.refuge != null) {
            Minds.passes(this.refuge.at(), this.body.m_19879_());
            Minds.leaves(this.refuge.bed, this.body.m_19879_());
            this.refuge = null;
        }
    }

    /** It is itself again. */
    private void over(long now) {
        if (this.opened && this.body.m_9236_() instanceof ServerLevel level) {
            this.door(level, false);
        }
        this.leave();
        this.backed = false;
        this.shown = Fright.Stage.CALM;
        this.from = null;
        this.where = null;
        this.barred.clear();
        this.tries = 0;
        Acts acts = (Acts) this.body;
        if (acts.gesture().fright() || acts.gesture() == Gesture.LOOKOUT || acts.gesture() == Gesture.SHELTER || acts.gesture() == Gesture.FISTS) {
            acts.act(Gesture.NONE, now);
        }
        this.posed = Gesture.NONE;
    }
}
