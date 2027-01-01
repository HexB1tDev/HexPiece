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

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.OwnerSounds;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.magu.MaguSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CSwordFx;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Warlord;
import com.hexhaki.piece.npc.WarlordRules;
import com.hexhaki.piece.npc.WarlordRules.Act;
import com.hexhaki.piece.npc.WarlordRules.Blow;
import com.hexhaki.piece.npc.WarlordRules.Hit;
import com.hexhaki.piece.npc.WarlordRules.Stroke;
import com.hexhaki.piece.npc.WarlordRules.Who;
import com.hexhaki.piece.npc.WarlordWill;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.Hit.Weight;
import com.hexhaki.piece.sword.BladePaths;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.sword.SwordRules;
import com.hexhaki.piece.sword.SwordSounds;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * What the warlords' acts do (npc/WarlordRules has them, npc/Warlord plays them): each blow of the act under way carried out on its
 * tick, along the very path the blade is drawn on, grown to his size. Nothing here breaks a block: a stronghold outlives its fights.
 * What everyone sees of them is client/npc/WarlordFx.
 */
public final class WarlordMoves {
    /** The effects' numbers (network/S2CUoFx to client/npc/WarlordFx): a colour in {@code id}, a radius in {@code size}. */
    public static final int FX = 1040;
    /** The weapon brought down on the ground at x, y, z. */
    public static final int SLAM = FX;
    /** He turns about himself; ticks: how long. */
    public static final int WHIRL = FX + 1;
    /** A wall of force from x, y, z along a; size: how far. */
    public static final int GUST = FX + 2;
    /** A field on the ground at x, y, z; ticks: how long. */
    public static final int PRESS = FX + 3;
    /** A meteor that lands at x, y, z, coming from a before it; ticks: the wait before its fall. */
    public static final int METEOR = FX + 4;
    public static final int LAST = FX + 9;
    /** A meteor's way down: how high it starts and how far aside. */
    static final double HIGH = 46.0;
    static final double ASIDE = 22.0;

    /** A cannonball thrown by hand: its speed (blocks a tick), how long it flies (ticks) and its breadth (blocks). */
    public static final double THROWN = 1.7;
    static final int FLIGHT = 40;
    static final double ROUND = 0.6;
    private static final List<Ball> THROWS = WorldMemory.of(new ArrayList<>());
    private static int seeds;

    private static final List<Meteor> FALLING = WorldMemory.of(new ArrayList<>());

    private record Meteor(Warlord by, ServerLevel level, Vec3 at, long lands, double radius, float damage) {
    }

    private WarlordMoves() {
    }

    // ------------------------------------------------------------------------------------------------------ the act under way

    /** One act as it is carried out: which of its blows have been struck, and whom. */
    public static final class Play {
        private Act act;
        private double before;
        private final List<Set<Integer>> struck = new ArrayList<>();
        private Vec3 way = Vec3.f_82478_;
        private double length;
        private Vec3 from;
        private Vec3 to;
        private Vec3 field;
        private Warlord aloft;

        public void begin(Act next) {
            this.end();
            this.act = next;
            this.before = 0.0;
            this.struck.clear();
            for (Stroke s : next.strokes()) {
                for (int i = 0; i < s.blows().size(); i++) {
                    this.struck.add(new HashSet<>());
                }
            }
        }

        public void end() {
            this.act = null;
            if (this.aloft != null) {
                this.aloft.m_20242_(false);
                this.aloft = null;
            }
        }

        /** Whether he is in the middle of a leap. */
        public boolean aloft() {
            return this.aloft != null;
        }

        /** Whether he may still turn on his foe {@code t} ticks in: until two ticks before a blow sets off, and again once it is over. */
        public boolean turns(Act act, double t) {
            double base = 0.0;
            for (Stroke s : act.strokes()) {
                for (Blow b : s.blows()) {
                    if (b.hit() != Hit.STEP && b.hit() != Hit.GUARD && b.hit() != Hit.PRESS && b.hit() != Hit.METEORS
                        && t > base + s.when(b.at()) - 2.0 && t <= base + s.when(b.to()) + 1.0) {
                        return false;
                    }
                }
                base += s.ticks();
            }
            return true;
        }

        public void tick(Warlord w, ServerLevel level, Act act, double t) {
            if (this.act != act) {
                return;
            }
            double base = 0.0;
            int k = 0;
            for (int i = 0; i < act.strokes().size(); i++) {
                Stroke s = act.strokes().get(i);
                for (Blow b : s.blows()) {
                    Set<Integer> hit = this.struck.get(k++);
                    double a = base + s.when(b.at());
                    double z = base + s.when(b.to());
                    boolean first = this.before < a && t >= a || a <= 0.0 && this.before == 0.0 && t > 0.0;
                    if (first) {
                        this.first(w, level, act, i, s, b);
                    }
                    if (z > a && t > a && this.before < z) {
                        double c0 = s.clip(Math.max(a, this.before) - base);
                        double c1 = s.clip(Math.min(z, t) - base);
                        this.during(w, level, s, b, c0, c1, (Math.min(z, t) - a) / (z - a), t >= z, hit);
                    }
                }
                base += s.ticks();
            }
            this.before = t;
        }

        /** A blow sets off. */
        private void first(Warlord w, ServerLevel level, Act act, int place, Stroke s, Blow b) {
            Who who = w.who();
            LivingEntity foe = w.foe();
            Vec3 ahead = StyleCombat.facing(w);
            switch (b.hit()) {
                case BLADE -> swing(w, b.power() >= 1.3);
                case STEP -> {
                    if (foe != null) {
                        Vec3 d = flat(foe.m_20182_().m_82546_(w.m_20182_()));
                        double far = Math.sqrt(foe.m_20280_(w)) - 1.0 - who.size;
                        double by = Math.min(b.size(), far);
                        if (by > 0.1) {
                            w.m_20256_(d.m_82490_(by * 0.42).m_82520_(0.0, w.m_20184_().f_82480_, 0.0));
                        }
                    }
                }
                case SLASH -> {
                    swing(w, true);
                    Vec3 chest = w.m_20182_().m_82520_(0.0, w.m_20192_(), 0.0).m_82549_(ahead.m_82490_(0.8 * who.size));
                    Vec3 aim = foe == null ? ahead : StyleCombat.middle(foe).m_82546_(chest.m_82520_(0.0, -0.4, 0.0));
                    double off = Math.acos(Math.max(-1.0, Math.min(1.0, flat(aim).m_82526_(ahead))));
                    HakiSlashes.launch(w, chest, off > 1.2 ? ahead : aim, b.size(), WarlordRules.FLIES, WarlordRules.FLIGHT + b.size() * 0.05,
                        power(w, b), who.glow, false, false, source(w), w::hurts);
                    PieceSounds.play(w, who.blade == null ? IronSounds.SWING : SwordSounds.of(SwordSounds.SLASH, who.blade), (float) Math.min(2.4, 0.9 + b.size() * 0.08),
                        (float) Math.max(0.6, 1.1 - b.size() * 0.02));
                }
                case DASH -> {
                    Vec3 d = foe == null ? ahead : foe.m_20182_().m_82546_(w.m_20182_());
                    this.way = flat(d);
                    this.length = foe == null ? b.size() * 0.6 : Math.min(b.size(), Math.hypot(d.f_82479_, d.f_82481_) + 2.5 * who.size);
                    this.from = w.m_20182_();
                    if (who.commander()) {
                        PieceSounds.play(w, IronSounds.DASH, 1.6F, 0.9F);
                        PieceSounds.play(w, FightSounds.SHAVE, 1.2F, 0.8F);
                    } else if (who == Who.RASHOMARU) {
                        WarlordHaki.tellColour(w);
                        PieceSounds.play(w, OwnerSounds.THUNDER_BAGUA, 2.2F, 0.95F);
                    } else {
                        PieceSounds.play(w, SwordSounds.SHING, 1.4F, 1.0F);
                        PieceSounds.play(w, FightSounds.SHAVE, 1.0F, 0.9F);
                    }
                }
                case LEAP -> this.leap(w, level, act, place, s, b, foe, ahead);
                case SLAM -> slam(w, level, tip(w, s.clip(), b.at()), b);
                case WHIRL -> {
                    swing(w, true);
                    if (w.phase() == 2) {
                        WarlordHaki.tellColour(w);
                        bolts(w, w.m_20182_().m_82520_(0.0, 1.1 * who.size, 0.0), b.size() * who.size, 8, 1.2);
                    }
                    fx(w, WHIRL, w.m_20182_().m_82520_(0.0, 1.1 * who.size, 0.0), ahead, b.size() * who.size, (int) Math.round(s.when(b.to()) - s.when(b.at())));
                }
                case GUST -> gust(w, level, ahead, b);
                case PRESS -> {
                    this.field = ground(level, foe == null ? w.m_20182_().m_82549_(ahead.m_82490_(5.0)) : foe.m_20182_());
                    fx(w, PRESS, this.field, ahead, b.size(), (int) Math.round(s.when(b.to()) - s.when(b.at())));
                    PieceSounds.playAt(w, this.field.f_82479_, this.field.f_82480_, this.field.f_82481_, IronSounds.RUMBLE, 1.8F, 0.6F);
                }
                case METEORS -> meteors(w, level, b);
                case HAKI -> haki(w, level, b);
                case GUARD -> PieceSounds.play(w, SwordSounds.GUARD_CLICK, 1.2F, 0.8F);
                case FIST -> fist(w, s.clip(), ahead, b);
                case BALL -> ball(w, level, ahead, b);
                case BEAM -> beam(w, level, ahead, b);
            }
        }

        /** A blow under way: {@code c0} to {@code c1} the clip's ticks it moved through, {@code share} how much of it is done. */
        private void during(Warlord w, ServerLevel level, Stroke s, Blow b, double c0, double c1, double share, boolean over, Set<Integer> hit) {
            switch (b.hit()) {
                case BLADE -> sweep(w, s.clip(), c0, c1, hit, b);
                case DASH -> {
                    Vec3 was = w.m_20182_();
                    Vec3 now = this.from.m_82549_(this.way.m_82490_(this.length * share));
                    w.m_6478_(MoverType.SELF, new Vec3(now.f_82479_ - was.f_82479_, -0.08, now.f_82481_ - was.f_82481_));
                    w.m_20256_(Vec3.f_82478_);
                    w.f_19864_ = true;
                    rush(w, was, w.m_20182_(), hit, b);
                }
                case LEAP -> {
                    if (this.to == null) {
                        return;
                    }
                    double up = 2.5 + 0.2 * this.from.m_82554_(this.to);
                    Vec3 want = this.from.m_82549_(this.to.m_82546_(this.from).m_82490_(share)).m_82520_(0.0, 4.0 * up * share * (1.0 - share), 0.0);
                    w.m_6478_(MoverType.SELF, want.m_82546_(w.m_20182_()));
                    w.m_20256_(Vec3.f_82478_);
                    w.f_19864_ = true;
                    if (over && this.aloft != null) {
                        this.aloft.m_20242_(false);
                        this.aloft = null;
                    }
                }
                case WHIRL -> {
                    double r = b.size() * w.who().size;
                    for (LivingEntity e : near(w, w.m_20182_(), r + 0.5, 2.4 * w.who().size)) {
                        if (hit.add(e.m_19879_())) {
                            Vec3 out = flat(e.m_20182_().m_82546_(w.m_20182_()));
                            strike(w, e, power(w, b), Weight.HEAVY, out.m_82490_(1.0).m_82520_(0.0, 0.35, 0.0), 0, out);
                        }
                    }
                }
                case PRESS -> {
                    if (this.field != null && w.f_19797_ % WarlordRules.PRESSES == 0) {
                        for (LivingEntity e : near(w, this.field, b.size(), 6.0)) {
                            e.f_19802_ = 0;
                            e.m_6469_(source(w), power(w, b));
                            e.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 12, 2, false, false, false));
                            e.m_20256_(new Vec3(e.m_20184_().f_82479_ * 0.5, -0.7, e.m_20184_().f_82481_ * 0.5));
                            e.f_19864_ = true;
                        }
                    }
                }
                default -> {
                }
            }
        }

        /** Up and onto his foe: where the weapon then comes down is where they stand. */
        private void leap(Warlord w, ServerLevel level, Act act, int place, Stroke s, Blow b, LivingEntity foe, Vec3 ahead) {
            this.from = w.m_20182_();
            Vec3 at = foe == null ? this.from.m_82549_(ahead.m_82490_(8.0)) : foe.m_20182_();
            Vec3 d = at.m_82546_(this.from);
            double far = Math.hypot(d.f_82479_, d.f_82481_);
            double reach = 0.0;
            if (place + 1 < act.strokes().size()) {
                Stroke next = act.strokes().get(place + 1);
                for (Blow after : next.blows()) {
                    if (after.hit() == Hit.SLAM) {
                        Vec3 t = tip(w, next.clip(), after.at());
                        reach = Math.hypot(t.f_82479_ - w.m_20185_(), t.f_82481_ - w.m_20189_());
                    }
                }
            }
            Vec3 way = far < 0.1 ? ahead : new Vec3(d.f_82479_ / far, 0.0, d.f_82481_ / far);
            Vec3 land = this.from.m_82549_(way.m_82490_(Math.max(0.0, far - reach)));
            Vec3 g = ItoMoves.ground(level, new Vec3(land.f_82479_, at.f_82480_ + 0.5, land.f_82481_), 3.0, 8.0);
            this.to = g == null ? land : g;
            w.m_20242_(true);
            this.aloft = w;
            PieceSounds.play(w, IronSounds.DASH, 1.6F, 0.7F);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blows

    static float power(Warlord w, Blow b) {
        return (float) (com.hexhaki.piece.legend.Dread.warlordBlow(w.who().damage, w.dread()) * w.might() * b.power());
    }

    static DamageSource source(Warlord w) {
        return w.m_269291_().m_269333_(w);
    }

    /** Where the point of his blade is at {@code clip}'s tick {@code at}, in the world. */
    static Vec3 tip(Warlord w, String clip, double at) {
        float[] path = BladePaths.of(clip);
        return path == null ? w.m_20182_().m_82549_(StyleCombat.facing(w).m_82490_(2.5 * w.who().size)) : world(w, SwordServer.blade(path, at / SwordAnims.pace(clip), 1.0, 0.0));
    }

    /** {@code p} (right, up, forward of a player's feet, the blade's paths) about him, at his size. */
    private static Vec3 world(Warlord w, double[] p) {
        double yaw = Math.toRadians(w.m_146908_());
        double k = w.who().size;
        double right = p[0] * k;
        double ahead = p[2] * k;
        return new Vec3(w.m_20185_() - Math.cos(yaw) * right - Math.sin(yaw) * ahead, w.m_20186_() + p[1] * k,
            w.m_20189_() - Math.sin(yaw) * right + Math.cos(yaw) * ahead);
    }

    /**
     * The blade through the clip's ticks {@code c0} to {@code c1}: whoever stands under or in its path is struck, once a blow. A giant's
     * blade passes over a man's head as it is drawn, but its edge comes down to him: the path counts from his size's reach downward.
     */
    static void sweep(Warlord w, String clip, double c0, double c1, Set<Integer> hit, Blow b) {
        float[] path = BladePaths.of(clip);
        if (path == null) {
            return;
        }
        double extend = w.who().blade == null ? 0.0 : w.who().blade.reach();
        double k = w.who().size;
        double wide = SwordRules.RADIUS * k + 0.15;
        int pace = SwordAnims.pace(clip);
        List<Vec3> points = new ArrayList<>();
        for (int step = 0; step <= 4; step++) {
            for (int j = 1; j <= 7; j++) {
                points.add(world(w, SwordServer.blade(path, (c0 + (c1 - c0) * step / 4.0) / pace, j / 7.0, extend)));
            }
        }
        for (LivingEntity e : near(w, w.m_20182_(), (3.2 + extend) * k + 1.0, 3.2 * k)) {
            if (hit.contains(e.m_19879_())) {
                continue;
            }
            AABB body = e.m_20191_().m_82400_(wide);
            for (Vec3 p : points) {
                if (p.f_82479_ > body.f_82288_ && p.f_82479_ < body.f_82291_ && p.f_82481_ > body.f_82290_ && p.f_82481_ < body.f_82293_
                    && p.f_82480_ > body.f_82289_ - 0.3 && p.f_82480_ < body.f_82292_ + 1.3 * (k - 1.0)) {
                    hit.add(e.m_19879_());
                    Vec3 out = flat(e.m_20182_().m_82546_(w.m_20182_()));
                    strike(w, e, power(w, b), b.power() >= 1.3 ? Weight.HEAVY : Weight.MEDIUM, out.m_82490_(0.3 + 0.18 * k).m_82520_(0.0, 0.08 + 0.08 * k, 0.0),
                        6, out);
                    break;
                }
            }
        }
    }

    private record Swing(Who who, String clip, Blow blow) {
    }

    private static final java.util.Map<Swing, double[]> SWINGS = new java.util.concurrent.ConcurrentHashMap<>();

    /**
     * Where a blade's blow strikes whoever stands right before him, in the same sweep as {@link #sweep}: from how near to how far (blocks;
     * a giant's blade passes over whoever stands at his feet), and how many of the clip's ticks after its beginning it meets them.
     */
    public static double[] swings(Who who, WarlordRules.Stroke s, Blow b) {
        return SWINGS.computeIfAbsent(new Swing(who, s.clip(), b), swing -> {
            float[] path = BladePaths.of(s.clip());
            double far = WarlordRules.reach(who, s, b);
            if (path == null) {
                return new double[] {0.0, far, 0.0};
            }
            double extend = who.blade == null ? 0.0 : who.blade.reach();
            double k = who.size;
            double wide = SwordRules.RADIUS * k + 0.15 + 0.3; // and half of whom it strikes
            int pace = SwordAnims.pace(s.clip());
            double near = Double.MAX_VALUE;
            double most = 0.0;
            double meets = 0.0;
            int met = 0;
            for (double d = 0.5; d < far + 1.0; d += 0.25) {
                for (double c = b.at(); c <= b.to(); c += 0.25) {
                    if (passes(path, c / pace, extend, k, wide, d)) {
                        near = Math.min(near, d);
                        most = d;
                        meets += c - b.at();
                        met++;
                        break;
                    }
                }
            }
            return met == 0 ? new double[] {0.0, far, 0.0} : new double[] {near <= 1.0 ? 0.0 : near, most, meets / met};
        });
    }

    /** Whether the blade at {@code tick} of its path is in a body standing {@code d} blocks right before him. */
    private static boolean passes(float[] path, double tick, double extend, double k, double wide, double d) {
        for (int j = 1; j <= 7; j++) {
            double[] p = SwordServer.blade(path, tick, j / 7.0, extend);
            if (Math.abs(p[0] * k) < wide && Math.abs(p[2] * k - d) < wide && p[1] * k > -wide && p[1] * k < 1.8 + wide + 1.3 * (k - 1.0)) {
                return true;
            }
        }
        return false;
    }

    /** Everyone he passes on his rush from {@code a} to {@code b}. */
    private static void rush(Warlord w, Vec3 a, Vec3 b, Set<Integer> hit, Blow blow) {
        Vec3 run = b.m_82546_(a);
        double l = Math.max(1.0E-6, Math.hypot(run.f_82479_, run.f_82481_));
        double r = 0.9 + 0.8 * w.who().size;
        boolean thunder = w.who() == Who.RASHOMARU;
        for (LivingEntity e : near(w, a.m_82549_(run.m_82490_(0.5)), l * 0.5 + r + 1.0, 2.6 * w.who().size)) {
            double t = Math.max(0.0, Math.min(1.0, ((e.m_20185_() - a.f_82479_) * run.f_82479_ + (e.m_20189_() - a.f_82481_) * run.f_82481_) / (l * l)));
            double dx = e.m_20185_() - a.f_82479_ - run.f_82479_ * t;
            double dz = e.m_20189_() - a.f_82481_ - run.f_82481_ * t;
            if (Math.hypot(dx, dz) > r + e.m_20205_() * 0.5 || !hit.add(e.m_19879_())) {
                continue;
            }
            Vec3 way = new Vec3(run.f_82479_ / l, 0.0, run.f_82481_ / l);
            strike(w, e, power(w, blow), Weight.FINISHER, way.m_82490_(thunder ? 2.4 : 0.9).m_82520_(0.0, thunder ? 0.45 : 0.25, 0.0), 10, way);
            if (thunder || w.phase() == 2) {
                bolts(w, StyleCombat.middle(e), 5.0, 9, 1.2);
            }
        }
    }

    /** A commander comes down on the island he was sent to: a shock that throws, and hurts no one much. */
    public static void lands(Warlord w, ServerLevel level) {
        slam(w, level, w.m_20182_(), new Blow(Hit.SLAM, 0.0, 0.0, 0.35, 5.5));
        PieceSounds.play(w, IronSounds.SMASH, 2.6F, 0.7F);
        BossServer.shake(level, w.m_20185_(), w.m_20186_(), w.m_20189_(), 3.4, 26, 90.0);
    }

    /** The side a clip's fist is thrown from: the jab's and the hook's the left (-1), the others the right. */
    private static double side(String clip) {
        return clip.endsWith("_jab") || clip.endsWith("_hook") ? -1.0 : 1.0;
    }

    /** Where his fist is as it lands: at a man's height before him, however tall he is. */
    private static Vec3 knuckles(Warlord w, Vec3 ahead, double far, double side) {
        double k = w.who().size;
        return w.m_20182_().m_82520_(-ahead.f_82481_ * side * 0.28 * k, 0.62 * w.m_20206_(), ahead.f_82479_ * side * 0.28 * k).m_82549_(ahead.m_82490_(far * k));
    }

    /** An Iron Fist effect of his (client/ironfist/IronFx), told as a player's are. */
    private static void iron(Warlord w, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double size, int ticks) {
        PieceNetwork.around(w, new S2CUoFx(kind, id, w.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_, (float) a.f_82480_,
            (float) a.f_82481_, (float) bx, (float) by, 0.0F, (float) size, ticks));
    }

    /** A coated fist: everyone before him within its reach is struck, thrown the harder the heavier it is. */
    private static void fist(Warlord w, String clip, Vec3 ahead, Blow b) {
        double k = w.who().size;
        double side = side(clip);
        boolean heavy = b.power() >= 1.3;
        Vec3 at = knuckles(w, ahead, 1.3, side);
        boolean landed = false;
        for (LivingEntity e : near(w, w.m_20182_(), b.size() * k, 2.6 * k)) {
            Vec3 d = e.m_20182_().m_82546_(w.m_20182_());
            double flat = Math.hypot(d.f_82479_, d.f_82481_);
            if (flat > 0.9 * k && (d.f_82479_ * ahead.f_82479_ + d.f_82481_ * ahead.f_82481_) / flat < 0.55) {
                continue;
            }
            at = StyleCombat.middle(e).m_82549_(ahead.m_82490_(-0.4));
            landed = true;
            strike(w, e, power(w, b), heavy ? Weight.HEAVY : Weight.MEDIUM, ahead.m_82490_(heavy ? 1.3 : 0.3).m_82520_(0.0, heavy ? 0.4 : 0.08, 0.0),
                heavy ? 8 : 4, ahead);
        }
        iron(w, IronFist.PUNCH, 1, at, ahead, heavy ? 3.0 : side < 0.0 ? 0.0 : 1.0, landed ? 1.0 : 0.0, 0.0, 0);
        PieceSounds.play(w, IronSounds.SWING, heavy ? 1.4F : 0.9F, heavy ? 0.75F : 1.05F);
        if (heavy && landed) {
            BossServer.shake((net.minecraft.server.level.ServerLevel) w.m_9236_(), at.f_82479_, at.f_82480_, at.f_82481_, 1.0, 6, 14.0);
            if (w.phase() == 2) {
                bolts(w, at, 3.0, 5, 1.0);
            }
        }
    }

    /** A cannonball on its way from his hand. */
    private static final class Ball {
        final Warlord by;
        final ServerLevel level;
        final Vec3 step;
        final double radius;
        final float damage;
        final int seed;
        final long until;
        Vec3 at;

        Ball(Warlord by, ServerLevel level, Vec3 at, Vec3 step, double radius, float damage, int seed, long until) {
            this.by = by;
            this.level = level;
            this.at = at;
            this.step = step;
            this.radius = radius;
            this.damage = damage;
            this.seed = seed;
            this.until = until;
        }
    }

    /** A cannonball thrown at his foe, a little ahead of where they are going. */
    private static void ball(Warlord w, ServerLevel level, Vec3 ahead, Blow b) {
        Vec3 from = knuckles(w, ahead, 1.0, 1.0).m_82520_(0.0, 0.5 * w.who().size, 0.0);
        LivingEntity foe = w.foe();
        Vec3 way = ahead;
        if (foe != null) {
            Vec3 to = StyleCombat.middle(foe);
            double flies = to.m_82554_(from) / THROWN;
            Vec3 aim = to.m_82549_(new Vec3(foe.m_20184_().f_82479_, 0.0, foe.m_20184_().f_82481_).m_82490_(Math.min(12.0, flies))).m_82546_(from);
            if (flat(aim).m_82526_(ahead) > 0.3) {
                way = aim.m_82541_();
            }
        }
        int seed = ++seeds;
        iron(w, IronFist.BALL, seed, from, way.m_82490_(THROWN), 0.0, 0.7, ROUND, FLIGHT);
        PieceSounds.play(w, IronSounds.THROW, 1.8F, 0.85F);
        THROWS.add(new Ball(w, level, from, way.m_82490_(THROWN), b.size(), power(w, b), seed, level.m_46467_() + FLIGHT));
    }

    /** The cannonballs in the air, a tick on: each bursts on the first body, hull or block it meets. */
    private static void thrown(ServerLevel level, long now) {
        for (Iterator<Ball> it = THROWS.iterator(); it.hasNext();) {
            Ball ball = it.next();
            if (ball.level != level) {
                continue;
            }
            if (!ball.by.m_6084_() || ball.until - now > 400L) {
                it.remove();
                iron(ball.by, IronFist.BALL_END, ball.seed, ball.at, ball.step.m_82541_(), 0.0, 0.2, 0.8, 0);
                continue;
            }
            Vec3 next = ball.at.m_82549_(ball.step);
            Vec3 way = ball.step.m_82541_();
            double length = ball.step.m_82553_();
            Vec3 burst = null;
            for (LivingEntity e : near(ball.by, ball.at.m_82549_(next).m_82490_(0.5), length * 0.5 + ROUND + 1.0, 4.0)) {
                Vec3 d = StyleCombat.middle(e).m_82546_(ball.at);
                double along = Math.max(0.0, Math.min(length, d.m_82526_(way)));
                if (d.m_82546_(way.m_82490_(along)).m_82553_() < ROUND + e.m_20205_() * 0.6 + 0.4) {
                    burst = ball.at.m_82549_(way.m_82490_(along));
                    break;
                }
            }
            if (burst == null) {
                net.minecraft.world.phys.BlockHitResult block = com.hexhaki.piece.fleet.Hulls.clip(level, ball.at, next, ball.by);
                if (block.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                    burst = block.m_82450_();
                } else if (now >= ball.until) {
                    burst = next;
                }
            }
            if (burst == null) {
                ball.at = next;
                continue;
            }
            it.remove();
            iron(ball.by, IronFist.BALL_END, ball.seed, burst, way, 0.0, 0.7, ball.radius, 0);
            PieceSounds.playAt(ball.by, burst.f_82479_, burst.f_82480_, burst.f_82481_, IronSounds.BOOM, 1.8F, 0.85F);
            BossServer.shake(level, burst.f_82479_, burst.f_82480_, burst.f_82481_, 1.5, 9, 22.0);
            burst(ball.by, burst, ball.radius, ball.damage, 0.7, 0.45);
            if (ball.by.phase() == 2) {
                bolts(ball.by, burst, ball.radius, 7, 1.1);
            }
        }
    }

    /** A beam punched forward: whoever stands in it is struck, and where it lands there is a shock. */
    private static void beam(Warlord w, ServerLevel level, Vec3 ahead, Blow b) {
        Vec3 from = knuckles(w, ahead, 1.2, 1.0);
        LivingEntity foe = w.foe();
        Vec3 way = ahead;
        if (foe != null) {
            Vec3 aim = StyleCombat.middle(foe).m_82546_(from);
            if (flat(aim).m_82526_(ahead) > 0.3) {
                way = aim.m_82541_();
            }
        }
        net.minecraft.world.phys.BlockHitResult block = com.hexhaki.piece.fleet.Hulls.clip(level, from, from.m_82549_(way.m_82490_(b.size())), w);
        boolean landed = block.m_6662_() == net.minecraft.world.phys.HitResult.Type.BLOCK;
        Vec3 to = landed ? block.m_82450_() : from.m_82549_(way.m_82490_(b.size()));
        double length = to.m_82554_(from);
        iron(w, IronFist.DIVIDE, ++seeds, from, to, 2.0, landed ? 1.0 : 0.0, length, Math.max(1, (int) Math.round(length / 8.0)));
        PieceSounds.play(w, IronSounds.SMASH, 2.2F, 0.95F);
        BossServer.shake(level, w.m_20185_(), w.m_20186_(), w.m_20189_(), 1.8, 12, 34.0);
        WarlordHaki.tellColour(w);
        bolts(w, from, 3.0, 8, 1.3);
        for (LivingEntity e : near(w, from.m_82549_(to).m_82490_(0.5), length * 0.5 + 1.0, 6.0 + length * 0.5)) {
            Vec3 d = StyleCombat.middle(e).m_82546_(from);
            double along = d.m_82526_(way);
            if (along > 0.0 && along < length + 1.0 && d.m_82546_(way.m_82490_(along)).m_82553_() < 1.5 + e.m_20205_() * 0.5) {
                strike(w, e, power(w, b), Weight.FINISHER, way.m_82490_(1.6).m_82520_(0.0, 0.35, 0.0), 12, flat(way));
            }
        }
        if (landed) {
            fx(w, SLAM, to, ahead, 3.6, 0);
            burst(w, to, 3.6, power(w, b) * 0.5F, 0.6, 0.45);
            bolts(w, to, 4.0, 8, 1.2);
        }
    }

    /** His weapon, or his fist, brought down at {@code at}. */
    private static void slam(Warlord w, ServerLevel level, Vec3 at, Blow b) {
        Vec3 g = ground(level, at.m_82520_(0.0, 0.8, 0.0));
        double r = b.size() * w.who().size;
        fx(w, SLAM, g, StyleCombat.facing(w), r, 0);
        PieceSounds.playAt(w, g.f_82479_, g.f_82480_, g.f_82481_, w.who().blade == Katana.IRON_MACE ? SwordSounds.MACE_SLAM : IronSounds.BOOM,
            (float) Math.min(3.0, 1.0 + r * 0.16), (float) Math.max(0.6, 1.05 - r * 0.035));
        BossServer.shake(level, g.f_82479_, g.f_82480_, g.f_82481_, Math.min(3.2, 0.6 + r * 0.26), 12, 14.0 + r * 3.0);
        burst(w, g, r, power(w, b), 0.55, 0.5);
        if (w.phase() == 2) {
            WarlordHaki.tellColour(w);
            bolts(w, g.m_82520_(0.0, 0.6, 0.0), r, 7, 1.2);
        }
    }

    /** Everyone within {@code r} of {@code at} on the ground, hurt less the farther off, thrown out and up. */
    private static void burst(Warlord w, Vec3 at, double r, float damage, double out, double up) {
        for (LivingEntity e : near(w, at, r, 3.0 + r * 0.3)) {
            double d = Math.hypot(e.m_20185_() - at.f_82479_, e.m_20189_() - at.f_82481_);
            double left = 1.0 - 0.55 * Math.min(1.0, d / r);
            Vec3 way = d < 0.05 ? StyleCombat.facing(w) : new Vec3((e.m_20185_() - at.f_82479_) / d, 0.0, (e.m_20189_() - at.f_82481_) / d);
            strike(w, e, (float) (damage * left), Weight.FINISHER, way.m_82490_(out + 0.5 * left).m_82520_(0.0, up * (0.6 + 0.4 * left), 0.0), 8, way);
        }
    }

    /** A wall of force: everyone before him pushed off, hurt less the farther they are. */
    private static void gust(Warlord w, ServerLevel level, Vec3 ahead, Blow b) {
        Vec3 from = w.m_20182_().m_82520_(0.0, 0.62 * w.m_20206_(), 0.0);
        fx(w, GUST, from, ahead, b.size(), 0);
        PieceSounds.play(w, com.hexhaki.piece.gura.GuraSounds.WHOOSH, 2.2F, 0.7F);
        PieceSounds.play(w, IronSounds.BOOM, 1.2F, 0.7F);
        BossServer.shake(level, w.m_20185_(), w.m_20186_(), w.m_20189_(), 1.4, 10, b.size() + 10.0);
        for (LivingEntity e : near(w, w.m_20182_(), b.size(), 5.0)) {
            double dx = e.m_20185_() - w.m_20185_();
            double dz = e.m_20189_() - w.m_20189_();
            double along = dx * ahead.f_82479_ + dz * ahead.f_82481_;
            double across = Math.abs(dx * ahead.f_82481_ - dz * ahead.f_82479_);
            if (along > 0.0 && across < 2.0 + 0.2 * along) {
                double left = 1.0 - 0.5 * along / b.size();
                strike(w, e, (float) (power(w, b) * left), Weight.HEAVY, ahead.m_82490_(0.9 + 1.1 * left).m_82520_(0.0, 0.4, 0.0), 0, ahead);
            }
        }
    }

    /** Meteors: the first on each who fights him, the rest about them. */
    private static void meteors(Warlord w, ServerLevel level, Blow b) {
        List<LivingEntity> on = new ArrayList<>();
        for (ServerPlayer p : level.m_6907_()) {
            if (w.fair(p)) {
                on.add(p);
            }
        }
        if (on.isEmpty() && w.foe() != null) {
            on.add(w.foe());
        }
        if (on.isEmpty()) {
            return;
        }
        RandomSource r = w.m_217043_();
        long now = level.m_46467_();
        int count = (int) b.size() + on.size() - 1;
        PieceSounds.play(w, IronSounds.RUMBLE, 2.4F, 0.5F);
        for (int i = 0; i < count; i++) {
            LivingEntity e = on.get(i % on.size());
            double a = r.m_188500_() * Math.PI * 2.0;
            double off = i < on.size() ? r.m_188500_() * 1.2 : 2.5 + r.m_188500_() * 9.0;
            Vec3 at = ground(level, e.m_20182_().m_82520_(Math.cos(a) * off, 1.0, Math.sin(a) * off));
            int waits = i * WarlordRules.BETWEEN;
            double from = r.m_188500_() * Math.PI * 2.0;
            FALLING.add(new Meteor(w, level, at, now + waits + WarlordRules.FALL, WarlordRules.CRATER, power(w, b)));
            fx(w, METEOR, at, new Vec3(Math.cos(from) * ASIDE, HIGH, Math.sin(from) * ASIDE), WarlordRules.CRATER, waits);
        }
    }

    /** The meteors that come down now. */
    static void falling(ServerLevel level, long now) {
        if (!THROWS.isEmpty()) {
            thrown(level, now);
        }
        if (FALLING.isEmpty()) {
            return;
        }
        for (Iterator<Meteor> it = FALLING.iterator(); it.hasNext();) {
            Meteor m = it.next();
            if (m.level != level) {
                continue;
            }
            if (m.lands - now > 400L) {
                it.remove(); // the clock was set back
                continue;
            }
            if (now < m.lands) {
                continue;
            }
            it.remove();
            if (!m.by.m_6084_()) {
                continue;
            }
            PieceSounds.playAt(m.by, m.at.f_82479_, m.at.f_82480_, m.at.f_82481_, MaguSounds.BOOM, 2.2F, 0.75F);
            BossServer.shake(level, m.at.f_82479_, m.at.f_82480_, m.at.f_82481_, 1.6, 12, 26.0);
            burst(m.by, m.at, m.radius, m.damage, 0.5, 0.55);
            if (m.by.phase() == 2) {
                bolts(m.by, m.at.m_82520_(0.0, 0.8, 0.0), m.radius, 6, 1.1);
            }
        }
    }

    /** A charge of his that no will met breaks over everyone near (server/WarlordHaki). */
    static void release(Warlord w, ServerLevel level) {
        haki(w, level, new Blow(Hit.HAKI, 0.0, 0.0, WarlordWill.POWER, WarlordWill.BURST + 3.0 * w.who().size));
    }

    /** His Conqueror's Haki let go. */
    private static void haki(Warlord w, ServerLevel level, Blow b) {
        WarlordHaki.tellColour(w);
        Vec3 at = w.m_20182_().m_82520_(0.0, 0.6 * w.m_20206_(), 0.0);
        bolts(w, at, b.size() * 0.8, 14, 2.2);
        PieceNetwork.around(w, new S2CUoFx(ConquerorAura.SKY, 6, w.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.6F,
            w.m_217043_().m_188503_(1 << 30)));
        ConquerorRelease.burst(w, level, w.m_20182_(), b.size(), 0.85F, w.m_217043_().m_188503_(1 << 30));
        PieceSounds.playAt(w, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.haki.ConquerorMix.EXPLOSION, com.hexhaki.piece.haki.ConquerorMix.SCALE,
            0.95F);
        BossServer.shake(level, w.m_20185_(), w.m_20186_(), w.m_20189_(), 3.4, 24, 70.0);
        for (LivingEntity e : near(w, w.m_20182_(), b.size(), 8.0)) {
            Vec3 out = flat(e.m_20182_().m_82546_(w.m_20182_()));
            strike(w, e, power(w, b), Weight.HEAVY, out.m_82490_(1.7).m_82520_(0.0, 0.5, 0.0), 0, out);
        }
    }

    // ------------------------------------------------------------------------------------------------------ what they share

    /** {@code count} of the Conqueror's own bolts out of {@code at}. */
    static void bolts(Warlord w, Vec3 at, double radius, int count, double thick) {
        PieceNetwork.around(w, new S2CUoFx(ConquerorAura.MIXED, count, w.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) thick, 0.0F, 0.0F, 0.0F,
            0.0F, 0.0F, (float) radius, w.m_217043_().m_188503_(1 << 30)));
    }

    static void fx(Warlord w, int kind, Vec3 at, Vec3 a, double size, int ticks) {
        PieceNetwork.around(w, new S2CUoFx(kind, w.who().glow, w.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_, (float) a.f_82480_,
            (float) a.f_82481_, 0.0F, 0.0F, 0.0F, (float) size, ticks));
    }

    private static void swing(Warlord w, boolean heavy) {
        PieceSounds.play(w, w.who().blade == null ? IronSounds.SWING : SwordSounds.of(heavy ? SwordSounds.SWING_HEAVY : SwordSounds.SWING, w.who().blade), (float) (0.8 + 0.4 * w.who().size),
            (float) (1.12 - 0.17 * w.who().size));
    }

    /** One of his blows lands. */
    private static void strike(Warlord w, LivingEntity e, float damage, Weight weight, Vec3 launch, int stun, Vec3 dir) {
        e.f_19802_ = 0;
        if (!e.m_6469_(source(w), damage)) {
            return;
        }
        Impact.hit(w, e, StyleCombat.spec(weight, launch));
        if (stun > 0) {
            e.m_7292_(new MobEffectInstance(MobEffects.f_19597_, stun, 1, false, false, false));
        }
        Vec3 at = StyleCombat.middle(e);
        if (w.who().blade == null) {
            PieceSounds.play(w, weight == Weight.MEDIUM ? IronSounds.PUNCH : IronSounds.HAKI, 1.1F, weight == Weight.MEDIUM ? 0.95F : 0.8F);
            return; // (the fist's own flash is told by its blow)
        }
        Wounds.cut(w, e, w.who().blade);
        PieceNetwork.around(e, new S2CSwordFx(S2CSwordFx.HIT, at.f_82479_, at.f_82480_, at.f_82481_, dir.f_82479_, weight.ordinal(), dir.f_82481_, 0));
        PieceSounds.play(w, w.who().blade == Katana.IRON_MACE ? OwnerSounds.MACE_HIT : SwordSounds.CUT, 1.0F, w.who().size > 1.5 ? 0.8F : 0.95F);
    }

    /** Whoever he can hurt within {@code r} of {@code at} (across the ground) and {@code high} up or down. */
    private static List<LivingEntity> near(Warlord w, Vec3 at, double r, double high) {
        AABB box = new AABB(at.f_82479_ - r - 1.0, at.f_82480_ - high, at.f_82481_ - r - 1.0, at.f_82479_ + r + 1.0, at.f_82480_ + high, at.f_82481_ + r + 1.0);
        return w.m_9236_().m_6443_(LivingEntity.class, box, e -> w.hurts(e)
            && Math.hypot(e.m_20185_() - at.f_82479_, e.m_20189_() - at.f_82481_) < r + e.m_20205_() * 0.5);
    }

    private static Vec3 flat(Vec3 v) {
        double l = Math.hypot(v.f_82479_, v.f_82481_);
        return l < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : new Vec3(v.f_82479_ / l, 0.0, v.f_82481_ / l);
    }

    private static Vec3 ground(ServerLevel level, Vec3 at) {
        return IronFist.ground(level, at, 2.0, 8.0);
    }

    /** A blow met his guard. */
    public static void glanced(Warlord w, ServerLevel level, LivingEntity by) {
        PieceSounds.play(w, SwordSounds.CLASH, 1.6F, 0.9F);
        Vec3 at = w.m_20182_().m_82520_(0.0, 0.65 * w.m_20206_(), 0.0).m_82549_(StyleCombat.facing(w).m_82490_(0.7));
        Vec3 dir = flat(w.m_20182_().m_82546_(by.m_20182_()));
        PieceNetwork.around(w, new S2CSwordFx(S2CSwordFx.HIT, at.f_82479_, at.f_82480_, at.f_82481_, dir.f_82479_, Weight.HEAVY.ordinal(), dir.f_82481_, 0));
    }

    /** His introduction is over: the fight is on. */
    public static void risen(Warlord w, ServerLevel level) {
        WarlordHaki.tellColour(w);
        w.gathersNext = level.m_46467_() + WarlordWill.GATHERS_EVERY / 3;
    }
}
