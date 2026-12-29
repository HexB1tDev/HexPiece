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
package com.hexhaki.piece.wild;

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.npc.PathPace;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 6.1.9: what a wild animal does (the server's side), shared by the land's (WildAnimal) and the sea's (WildFish): it wanders and rests,
 * a passive one bolts when hurt, a defensive one warns a player who comes close and fights what hurts it or will not keep away, a hunter
 * stalks players near it; every strike is its attack clip, landing on the clip's own moment ({@link WildKind#strikeAt}). Land bodies
 * walk by the game's own path finding; sea bodies are steered through the water ({@link #swim}). Its actions are sent to every client
 * as its action and the tick it began (the body's synced data), so each plays the same clip from the same moment.
 */
public final class WildBrain {
    /** The actions it shows (synced): none, its attack, its warning, its rest, its species' display. */
    public static final int NONE = 0;
    public static final int ATTACK = 1;
    public static final int WARN = 2;
    public static final int REST = 3;
    public static final int DISPLAY = 4;

    /** The clip {@code action} plays for {@code kind} (null: none). */
    public static String clip(WildKind kind, int action) {
        return switch (action) {
            case ATTACK -> kind.attack;
            case WARN -> kind.warn;
            case REST -> kind.rest;
            case DISPLAY -> kind.display;
            default -> null;
        };
    }

    /** The body it drives: the land's or the sea's. */
    public interface Body {
        WildKind kind();

        PathfinderMob self();

        /** Its action now and the tick it began (as its synced data shows it). */
        void act(int action, long start);

        int action();

        /** The tick its action began, as every side sees it (the low bits of the game's ticks). */
        int actionStart();

        /** The frame's share of a tick, set while it is drawn (GeckoLib lays its bones again only when its time changes). */
        void partial(float partial);

        float renderPartial();

        /** Its walking and running cycles as its clients draw them (anim/Gait; pure, kept on the body). */
        com.hexhaki.piece.anim.Gait gait();
    }

    /** The ticks between two looks round for a player, and before water is looked for again where there was none. */
    static final int LOOK_EVERY = 10;
    static final int NO_WATER = 40;

    final Body body;
    final WildKind kind;
    final PathPace pace = new PathPace();
    LivingEntity target;
    long lastBlow;
    long nextRoam;
    long fleeUntil = -1;
    Vec3 fleeFrom;
    long actionStart;
    long actionEnd;
    boolean struck;
    long nextStrike;
    long nextWarn;
    long nextVoice;
    Vec3 swimTo;

    public WildBrain(Body body) {
        this.body = body;
        this.kind = body.kind();
    }

    PathfinderMob self() {
        return this.body.self();
    }

    long now() {
        return this.self().m_9236_().m_46467_();
    }

    /** Hurt by {@code by} (null: no one): a passive one bolts away from it, any other turns on it. */
    public void hurtBy(LivingEntity by) {
        if (by == null || by == this.self()) {
            return;
        }
        if (!this.kind.fights()) {
            this.fleeFrom = by.m_20182_();
            this.fleeUntil = this.now() + WildRules.FLEE_TICKS;
            this.nextRoam = 0;
            if (this.body.action() == NONE && this.kind.attack != null) {
                // its startled bolt (a passive one's "attack" clip) as it turns to run
                this.start(ATTACK);
            }
            return;
        }
        if (!(by instanceof Player p && (p.m_7500_() || p.m_5833_()))) {
            this.target = by;
            this.lastBlow = this.now();
        }
    }

    /** One server tick. */
    public void tick() {
        PathfinderMob self = this.self();
        long now = this.now();
        if (!self.m_6084_()) {
            return;
        }
        // the action under way: its blow at its moment, then it ends
        int action = this.body.action();
        if (action != NONE) {
            if (action == ATTACK && this.kind.fights() && !this.struck && now - this.actionStart >= WildRules.ticks(this.kind.strikeAt)) {
                this.struck = true;
                this.strike();
            }
            if (now >= this.actionEnd) {
                this.body.act(NONE, now);
            }
        }
        this.voice(now);
        if (this.fleeUntil > now) {
            this.flee();
            return;
        }
        this.choose(now);
        if (this.target != null) {
            this.chase(now);
            return;
        }
        if (this.kind.temper == WildKind.Temper.DEFENSIVE && this.kind.warn != null && now >= this.nextWarn && this.body.action() == NONE
            && PathPace.beat(now, self, LOOK_EVERY)) {
            Player near = this.nearest(WildRules.WARN_RANGE);
            if (near != null) {
                this.nextWarn = now + WildRules.WARN_EVERY;
                self.m_21563_().m_24960_(near, 30.0F, 30.0F);
                self.m_21573_().m_26573_();
                this.start(WARN);
                return;
            }
        }
        this.roam(now);
    }

    /** Who it fights: a hunter's nearest player in sight, a defensive one's player who would not keep away; given up when far. */
    void choose(long now) {
        PathfinderMob self = this.self();
        if (this.target != null) {
            boolean gone = !this.target.m_6084_() || this.target.m_9236_() != self.m_9236_()
                || this.target.m_20280_(self) > WildRules.GIVE_UP * WildRules.GIVE_UP
                || this.target instanceof Player p && (p.m_7500_() || p.m_5833_())
                || now - this.lastBlow > WildRules.FORGET;
            if (gone) {
                this.target = null;
                self.m_6710_(null);
            }
        }
        if (this.target != null || !this.kind.fights() || !PathPace.beat(now, self, LOOK_EVERY) || this.peaceful()) {
            return;
        }
        if (this.kind.temper == WildKind.Temper.HOSTILE) {
            Player prey = this.nearest(WildRules.HUNT_RANGE);
            if (prey != null && (!this.kind.sea || prey.m_20069_())) {
                this.target = prey;
                this.lastBlow = now;
            }
        } else {
            Player close = this.nearest(WildRules.WARN_RANGE * 0.45);
            if (close != null) {
                this.target = close;
                this.lastBlow = now;
            }
        }
        if (this.target != null) {
            self.m_6710_(this.target);
        }
    }

    boolean peaceful() {
        return this.self().m_9236_().m_46791_() == net.minecraft.world.Difficulty.PEACEFUL;
    }

    /** The nearest player within {@code range} the body can see (none in creative or watching). */
    Player nearest(double range) {
        PathfinderMob self = this.self();
        Player best = null;
        double bestD = range * range;
        for (Player p : ((ServerLevel) self.m_9236_()).m_6907_()) {
            double d = p.m_20280_(self);
            if (d < bestD && p.m_6084_() && !p.m_7500_() && !p.m_5833_() && self.m_142582_(p)) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    /** Closing on its target, and its attack once in reach. */
    void chase(long now) {
        PathfinderMob self = this.self();
        LivingEntity t = this.target;
        double reach = WildRules.reach(this.kind) + t.m_20205_() * 0.5;
        double d2 = self.m_20280_(t);
        self.m_21563_().m_24960_(t, 30.0F, 30.0F);
        if (this.body.action() == ATTACK) {
            self.m_21573_().m_26573_();
            this.face(t.m_20182_());
            return;
        }
        if (d2 <= reach * reach && now >= this.nextStrike) {
            self.m_21573_().m_26573_();
            this.face(t.m_20182_());
            this.start(ATTACK);
            return;
        }
        if (this.kind.sea) {
            this.swim(t.m_20182_().m_82520_(0, t.m_20206_() * 0.5, 0), WildRules.RUN);
        } else {
            this.pace.chase(self, t, WildRules.RUN, now, 5);
        }
    }

    /** The blow at its clip's moment: whoever it faces within reach takes it, and is thrown a little. */
    void strike() {
        PathfinderMob self = this.self();
        LivingEntity t = this.target;
        if (t == null || !t.m_6084_()) {
            return;
        }
        double reach = WildRules.reach(this.kind) + t.m_20205_() * 0.5 + 0.8;
        if (self.m_20280_(t) > reach * reach) {
            return;
        }
        if (t.m_6469_(self.m_269291_().m_269333_(self), this.kind.damage)) {
            Vec3 away = t.m_20182_().m_82546_(self.m_20182_());
            away = new Vec3(away.f_82479_, 0, away.f_82481_);
            if (away.m_82556_() > 1.0E-6) {
                away = away.m_82541_().m_82490_(0.5 + this.kind.damage * 0.03);
                t.m_20256_(t.m_20184_().m_82520_(away.f_82479_, 0.25, away.f_82481_));
                t.f_19864_ = true;
            }
            this.lastBlow = this.now();
        }
        WildSounds.play(self, this.kind, WildSounds.ATTACK);
    }

    /** Running from what hurt it, toward somewhere away from it. */
    void flee() {
        PathfinderMob self = this.self();
        Vec3 at = self.m_20182_();
        Vec3 away = at.m_82546_(this.fleeFrom);
        away = new Vec3(away.f_82479_, 0, away.f_82481_);
        if (away.m_82556_() < 1.0E-6) {
            away = new Vec3(self.m_217043_().m_188500_() - 0.5, 0, self.m_217043_().m_188500_() - 0.5);
        }
        away = away.m_82541_();
        Vec3 to = at.m_82549_(away.m_82490_(WildRules.FLEE_FAR));
        if (this.kind.sea) {
            this.swim(to, WildRules.RUN);
        } else {
            this.pace.go(self, to.f_82479_, to.f_82480_, to.f_82481_, WildRules.RUN, this.now(), 5);
        }
    }

    /** Wandering now and then, resting between (now and then with its rest clip). */
    void roam(long now) {
        PathfinderMob self = this.self();
        if (this.kind.sea) {
            if (now >= this.nextRoam || this.swimTo != null && this.swimTo.m_82557_(self.m_20182_()) < 4.0) {
                this.swimTo = this.waterNear();
                this.nextRoam = now + (this.swimTo == null ? NO_WATER : WildRules.ROAM_EVERY + self.m_217043_().m_188503_(WildRules.ROAM_SPREAD));
            }
            if (this.swimTo != null) {
                this.swim(this.swimTo, 1.0);
            }
            return;
        }
        if (self.m_20069_()) {
            this.ashore(now);
            return;
        }
        if (now < this.nextRoam || !self.m_21573_().m_26571_()) {
            return;
        }
        this.nextRoam = now + WildRules.ROAM_EVERY + self.m_217043_().m_188503_(WildRules.ROAM_SPREAD);
        if (self.m_217043_().m_188500_() < WildRules.REST_CHANCE && this.body.action() == NONE) {
            boolean show = this.kind.display != null && (this.kind.rest == null || self.m_217043_().m_188500_() < WildRules.DISPLAY_SHARE);
            if (show || this.kind.rest != null) {
                this.start(show ? DISPLAY : REST);
                return;
            }
        }
        double a = self.m_217043_().m_188500_() * Math.PI * 2.0;
        double r = WildRules.ROAM_FAR * (0.4 + 0.6 * self.m_217043_().m_188500_());
        double x = self.m_20185_() + Math.cos(a) * r;
        double z = self.m_20189_() + Math.sin(a) * r;
        int y = Loaded.height(self.m_9236_(), Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        if (Math.abs(y - self.m_20186_()) < 6.0 && dry(self.m_9236_(), (int) Math.floor(x), (int) Math.floor(z))) {
            self.m_21573_().m_26519_(x, y, z, 1.0);
        }
    }

    /** One of the land in the water makes for the nearest dry ground it finds, looking again every {@link #NO_WATER} ticks. */
    private void ashore(long now) {
        if (now < this.nextRoam) {
            return;
        }
        this.nextRoam = now + NO_WATER;
        PathfinderMob self = this.self();
        double turn = self.m_217043_().m_188500_() * Math.PI * 2.0;
        for (double r = 4.0; r <= 32.0; r += 4.0) {
            for (int k = 0; k < 12; k++) {
                double a = turn + k * Math.PI / 6.0;
                int x = (int) Math.floor(self.m_20185_() + Math.cos(a) * r);
                int z = (int) Math.floor(self.m_20189_() + Math.sin(a) * r);
                if (dry(self.m_9236_(), x, z)) {
                    self.m_21573_().m_26519_(x + 0.5, Loaded.height(self.m_9236_(), Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), z + 0.5, 1.0);
                    return;
                }
            }
        }
    }

    /** Whether the column (x, z) is known and its top is ground, with no water nor ice of it there. */
    public static boolean dry(Level level, int x, int z) {
        if (!Loaded.at(level, BlockPos.m_274561_(x, level.m_5736_(), z))) {
            return false;
        }
        int top = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        return level.m_6425_(BlockPos.m_274561_(x, top - 1, z)).m_76178_() && level.m_6425_(BlockPos.m_274561_(x, top - 2, z)).m_76178_();
    }

    /** A spot in open water near it (null: none found). */
    Vec3 waterNear() {
        PathfinderMob self = this.self();
        Level level = self.m_9236_();
        for (int tries = 0; tries < 8; tries++) {
            double a = self.m_217043_().m_188500_() * Math.PI * 2.0;
            double r = WildRules.ROAM_FAR * (0.5 + self.m_217043_().m_188500_());
            double x = self.m_20185_() + Math.cos(a) * r;
            double z = self.m_20189_() + Math.sin(a) * r;
            double y = self.m_20186_() + (self.m_217043_().m_188500_() - 0.5) * 8.0;
            if (WildRules.bottom(this.kind)) {
                // a fish of the deep floor wanders along it: just over the floor below the spot
                int[] d = depth(level, BlockPos.m_274561_(x, self.m_20186_() + 2.0, z));
                if (d[1] < 0) {
                    continue;
                }
                y = Math.floor(self.m_20186_() + 2.0) - d[1] + 0.5;
            }
            BlockPos p = BlockPos.m_274561_(x, y, z);
            if (!level.m_6425_(p).m_76178_() && !level.m_6425_(p.m_7918_(0, (int) Math.ceil(this.kind.height), 0)).m_76178_()) {
                return new Vec3(x, y, z);
            }
        }
        return null;
    }

    /** Steered through the water toward {@code to} at its pace times {@code pace}: turning toward it, never out of the water. */
    void swim(Vec3 to, double pace) {
        PathfinderMob self = this.self();
        if (!self.m_20069_()) {
            return;
        }
        Vec3 way = to.m_82546_(self.m_20182_());
        double len = way.m_82553_();
        if (len < 0.5) {
            return;
        }
        Vec3 want = way.m_82490_(this.kind.pace * pace / len);
        // never up out of the water: no rising where the water above ends
        BlockPos above = BlockPos.m_274446_(self.m_20182_().m_82520_(0, self.m_20206_() + 0.5, 0));
        if (want.f_82480_ > 0 && self.m_9236_().m_6425_(above).m_76178_()) {
            want = new Vec3(want.f_82479_, Math.min(0.0, want.f_82480_), want.f_82481_);
        }
        Vec3 v = self.m_20184_();
        self.m_20256_(v.m_82549_(want.m_82546_(v).m_82490_(0.12)));
        this.face(to);
    }

    /** Turned toward {@code at} (by its body: a sea body has no path finding to turn it). */
    void face(Vec3 at) {
        PathfinderMob self = this.self();
        Vec3 way = at.m_82546_(self.m_20182_());
        if (way.f_82479_ * way.f_82479_ + way.f_82481_ * way.f_82481_ < 1.0E-4) {
            return;
        }
        float want = (float) (Math.toDegrees(Math.atan2(way.f_82481_, way.f_82479_)) - 90.0);
        float yaw = self.m_146908_();
        float d = (float) WildRules.wrap(want - yaw);
        float turned = yaw + Math.max(-12.0F, Math.min(12.0F, d));
        self.m_146922_(turned);
        self.f_20883_ = turned;
        self.f_20885_ = turned;
    }

    /** Begins {@code action}: shown on every client from now, lasting its clip. */
    void start(int action) {
        long now = this.now();
        String clip = clip(this.kind, action);
        if (clip == null) {
            return;
        }
        double seconds = WildClips.length(this.kind, clip);
        if (seconds <= 0.0) {
            return;
        }
        this.actionStart = now;
        this.actionEnd = now + WildRules.ticks(seconds);
        this.struck = false;
        if (action == ATTACK) {
            this.nextStrike = this.actionEnd + WildRules.STRIKE_GAP;
        }
        this.body.act(action, now);
        if (action == WARN) {
            WildSounds.play(this.self(), this.kind, WildSounds.WARN);
        } else if (action == DISPLAY) {
            WildSounds.play(this.self(), this.kind, WildSounds.AMBIENT);
        }
    }

    /** Its voice now and then (a hunter's growl, a grazer's call). */
    void voice(long now) {
        if (now < this.nextVoice) {
            return;
        }
        PathfinderMob self = this.self();
        boolean first = this.nextVoice == 0;
        this.nextVoice = now + WildRules.VOICE_EVERY + self.m_217043_().m_188503_(WildRules.VOICE_SPREAD);
        if (!first) {
            WildSounds.play(self, this.kind, WildSounds.AMBIENT);
        }
    }

    /**
     * Whether a spawn of {@code kind} at {@code at} would crowd its area ({@link WildRules#crowded}): the wild animals of its realm (the
     * sea's or the land's) already within {@link WildRules#CROWD_RADIUS} of it counted.
     */
    public static boolean crowded(Level level, WildKind kind, Vec3 at) {
        double r = WildRules.CROWD_RADIUS;
        List<PathfinderMob> near = level.m_6443_(PathfinderMob.class, new AABB(at.f_82479_ - r, at.f_82480_ - r, at.f_82481_ - r,
            at.f_82479_ + r, at.f_82480_ + r, at.f_82481_ + r), e -> e instanceof Body b && b.kind().sea == kind.sea);
        int same = 0;
        for (PathfinderMob e : near) {
            if (((Body) e).kind() == kind) {
                same++;
            }
        }
        int colossi = 0;
        if (WildRules.colossal(kind)) {
            // a colossal body: no other of its realm, whatever its species, within the wider radius
            double g = WildRules.COLOSSAL_RADIUS;
            colossi = level.m_6443_(PathfinderMob.class, new AABB(at.f_82479_ - g, at.f_82480_ - g, at.f_82481_ - g, at.f_82479_ + g,
                at.f_82480_ + g, at.f_82481_ + g), e -> e instanceof Body b && WildRules.colossal(b.kind()) && b.kind().sea == kind.sea).size();
        }
        return WildRules.crowded(kind, same, near.size(), colossi);
    }

    /**
     * The water over {@code at} and the floor under it: {blocks of water from it up to the surface (counted up to 64), blocks of water
     * from it down to the floor (-1: no floor within 24)}.
     */
    public static int[] depth(Level level, BlockPos at) {
        int above = 0;
        while (above < 64 && !level.m_6425_(at.m_7918_(0, above + 1, 0)).m_76178_()) {
            above++;
        }
        int below = -1;
        for (int k = 1; k <= 24; k++) {
            if (level.m_6425_(at.m_7918_(0, -k, 0)).m_76178_()) {
                below = k - 1;
                break;
            }
        }
        return new int[] {above, below};
    }
}
