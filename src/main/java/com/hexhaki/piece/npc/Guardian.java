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

import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.server.VaultServer;
import com.hexhaki.piece.vault.Colossus;
import com.hexhaki.piece.vault.Colossus.Move;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What waits at the bottom of a vault: a colossus of stone (vault/Colossus: its body, its moves; ruin/ColossusParts: what it is built of),
 * asleep on one knee until the light falls on it. It never leaves its hall. Its stone turns a little of every blow; twice in a fight it
 * breaks to one knee with its heart bare, and then every blow goes in. Its low sweep is jumped, its shocks run along the floor under
 * whoever is in the air, and the columns stand between it and whoever hides from its eyes. Never saved: server/VaultServer sets it in its place.
 */
public final class Guardian extends PathfinderMob implements com.hexhaki.piece.boss.Vast, com.hexhaki.piece.haki.Strike.Thrower {
    static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.m_135353_(Guardian.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.m_135353_(Guardian.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SINCE = SynchedEntityData.m_135353_(Guardian.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SCALE = SynchedEntityData.m_135353_(Guardian.class, EntityDataSerializers.f_135028_);
    /** Where the stone it throws comes down, or its gaze falls: how far off, how much lower (hundredths of a block). */
    static final EntityDataAccessor<Integer> FAR = SynchedEntityData.m_135353_(Guardian.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> DROP = SynchedEntityData.m_135353_(Guardian.class, EntityDataSerializers.f_135028_);
    private static final int CLOCK = 0x3FFFFFFF;

    public static final String[] NAME = {"THE SUN'S CHAMPION", "THE DRAGON'S CHAMPION", "THE DEEP'S CHAMPION"};
    public static final String[] TITLE = {"IT HAS WAITED FOR THE LIGHT", "IT HAS WAITED FOR THE FIRE", "IT HAS WAITED FOR THE TIDE"};
    /** Its health and the damage of its plain blow in the nearest sea; both grow with the seas (world/Seas.worth). */
    public static final double HEALTH = 3_500.0;
    public static final double BLOW = 28.0;
    /** What its stone lets through, and what goes in while its heart is bare. */
    public static final double STONE = 0.85;
    public static final double BARE = 1.7;
    /** How far from the middle of its hall it goes, how near someone wakes it, how long it stays awake with no one there (ticks). */
    static final double LEASH = 9.5;
    static final double WAKES = 13.0;
    static final long FORGETS = 300L;
    static final double PACE = 0.17;
    static final float TURNS = 5.0F;
    /** How fast its gaze goes after someone who runs from it (blocks a tick, towards it and away). */
    static final double FOLLOWS = 0.12;

    private Vec3 home;
    private float homeYaw;
    private double might = 1.0;
    private LivingEntity foe;
    private long foeSeen;
    private long next;
    private Move last;
    private int broken;
    private final com.hexhaki.piece.treasure.Shares shares = new com.hexhaki.piece.treasure.Shares();
    /** Whom the move under way has struck, and when. */
    private final Map<UUID, Long> struck = new HashMap<>();
    private Vec3 aim;
    /** The client's: how far it has come in its two steps, how much of a stride it is in. */
    private double step;
    private double stepWas;
    private double pace;
    private double paceWas;

    public Guardian(EntityType<? extends Guardian> type, Level level) {
        super(type, level);
        this.f_19794_ = true;
        this.f_19811_ = true;
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(LOOK, 0);
        this.f_19804_.m_135372_(MOVE, 0);
        this.f_19804_.m_135372_(SINCE, 0);
        this.f_19804_.m_135372_(SCALE, 100);
        this.f_19804_.m_135372_(FAR, 1000);
        this.f_19804_.m_135372_(DROP, 0);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_().m_22268_(Attributes.f_22276_, 100.0).m_22268_(Attributes.f_22279_, 0.2).m_22268_(Attributes.f_22277_, 48.0).m_22268_(Attributes.f_22278_, 1.0);
    }

    /** Set on the dais at {@code home} (the hall's floor under it), its face to {@code yaw}. */
    public void setup(int look, Vec3 home, float yaw, double might) {
        this.f_19804_.m_135381_(LOOK, look);
        this.home = home;
        this.homeYaw = yaw;
        this.might = might;
        this.m_20242_(true);
        this.m_7678_(home.f_82479_, home.f_82480_ + 1.0, home.f_82481_, yaw, 0.0F);
        this.look(yaw);
        this.health(HEALTH * might);
        this.m_6593_(com.hexhaki.piece.chat.Chat.of(NAME[look]));
    }

    private void look(float yaw) {
        this.m_146922_(yaw);
        this.f_20883_ = yaw;
        this.f_20885_ = yaw;
    }

    private void health(double health) {
        double scale = BossRules.scale(health);
        this.m_21051_(Attributes.f_22276_).m_22100_(health / scale);
        this.m_21153_(this.m_21233_());
        this.f_19804_.m_135381_(SCALE, (int) Math.round(scale * 100.0));
    }

    @Override
    public double scale() {
        return Math.max(1.0, this.f_19804_.m_135370_(SCALE) / 100.0);
    }

    public double healthShown() {
        return this.m_21223_() * this.scale();
    }

    public double healthMost() {
        return this.m_21233_() * this.scale();
    }

    /** Which vault's it is: the sun's, the dragon's, the sea's. */
    public int kind() {
        return Math.max(0, Math.min(2, this.f_19804_.m_135370_(LOOK)));
    }

    public Move move() {
        Move[] all = Move.values();
        return all[Math.floorMod(this.f_19804_.m_135370_(MOVE), all.length)];
    }

    public double ticks(float partial) {
        return (((int) (this.m_9236_().m_46467_() & CLOCK) - this.f_19804_.m_135370_(SINCE)) & CLOCK) + partial;
    }

    public double far() {
        return this.f_19804_.m_135370_(FAR) / 100.0;
    }

    public double drop() {
        return this.f_19804_.m_135370_(DROP) / 100.0;
    }

    /** What it shows at this moment (the client). */
    public Colossus.Now now(float partial) {
        return new Colossus.Now(this.move(), this.ticks(partial), this.f_19797_ + partial, this.paceWas + (this.pace - this.paceWas) * partial, this.stepWas + (this.step - this.stepWas) * partial);
    }

    public boolean fighting() {
        Move m = this.move();
        return m != Move.ASLEEP;
    }

    public com.hexhaki.piece.treasure.Shares shares() {
        return this.shares;
    }

    private void begin(Move move) {
        this.f_19804_.m_135381_(MOVE, move.ordinal());
        this.f_19804_.m_135381_(SINCE, (int) (this.m_9236_().m_46467_() & CLOCK));
        this.struck.clear();
        VaultServer.guardianBegins(this, move);
    }

    // ------------------------------------------------------------------------------------------------------ its mind

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || this.home == null || !this.m_6084_()) {
            return;
        }
        long now = level.m_46467_();
        this.m_20256_(Vec3.f_82478_);
        Move move = this.move();
        if (move == Move.ASLEEP) {
            if (now % 5L == 0L) {
                for (ServerPlayer p : level.m_6907_()) {
                    if (this.fair(p) && this.away(p) < WAKES) {
                        this.wake(p, level, now);
                        return;
                    }
                }
            }
            return;
        }
        if (now % 10L == 0L || !this.fair(this.foe)) {
            this.seek(level, now);
        }
        double t = this.ticks(0.0F);
        switch (move) {
            case STANDS -> this.stands(level, now);
            case WAKES -> {
                if (t == Move.WAKES.strikes) {
                    VaultServer.guardianRoars(this, level);
                }
            }
            case BROKEN, FALLS -> {
            }
            default -> this.carry(level, move, t, now);
        }
        if (move.ticks > 0 && t >= move.ticks) {
            this.begin(Move.STANDS);
            this.next = now + (long) ((move == Move.WAKES ? 6 : 16) * (this.broken > 1 ? 0.5 : this.broken > 0 ? 0.75 : 1.0));
        }
        this.floor();
    }

    /** Whole and on its knee again where it slept. */
    private void sleep() {
        this.foe = null;
        this.last = null;
        this.broken = 0;
        this.shares.clear();
        this.health(HEALTH * this.might);
        this.m_7678_(this.home.f_82479_, this.home.f_82480_ + 1.0, this.home.f_82481_, this.homeYaw, 0.0F);
        this.look(this.homeYaw);
        this.begin(Move.ASLEEP);
    }

    private void wake(LivingEntity who, ServerLevel level, long now) {
        this.foe = who;
        this.foeSeen = now;
        int players = 0;
        for (ServerPlayer p : level.m_6907_()) {
            players += this.fair(p) ? 1 : 0;
        }
        this.health(HEALTH * this.might * BossRules.toughness(players));
        this.begin(Move.WAKES);
        VaultServer.guardianWakes(this, level);
    }

    private void stands(ServerLevel level, long now) {
        if (this.foe == null) {
            if (now - this.foeSeen > FORGETS) {
                this.sleep();
            }
            return;
        }
        if (this.broken < 2 && this.m_21223_() < this.m_21233_() * (this.broken == 0 ? 0.66F : 0.33F)) {
            this.broken++;
            this.begin(Move.BROKEN);
            return;
        }
        double off = this.turnTo(this.foe, TURNS);
        double away = this.away(this.foe);
        if (now >= this.next && Math.abs(off) < 14.0) {
            this.choose(away);
            return;
        }
        if (away > 5.2 && Math.abs(off) < 50.0) {
            double yaw = Math.toRadians(this.m_146908_());
            double x = this.m_20185_() - Math.sin(yaw) * PACE;
            double z = this.m_20189_() + Math.cos(yaw) * PACE;
            if (Math.hypot(x - this.home.f_82479_, z - this.home.f_82481_) < LEASH) {
                this.m_6034_(x, this.m_20186_(), z);
            }
        }
    }

    private void choose(double away) {
        java.util.List<Move> can = new java.util.ArrayList<>();
        if (away < 5.0) {
            can.add(Move.STOMP);
        }
        if (away < 8.6) {
            can.add(Move.SWEEP);
            can.add(Move.SWEEP);
        }
        if (away > 3.0 && away < 11.5) {
            can.add(Move.SLAM);
            can.add(Move.SLAM);
        }
        if (away > 6.0) {
            can.add(Move.HURL);
        }
        if (away > 5.0) {
            can.add(Move.GAZE);
        }
        can.removeIf(m -> m == this.last && can.stream().anyMatch(o -> o != this.last));
        if (can.isEmpty()) {
            return;
        }
        this.last = can.get(this.m_217043_().m_188503_(can.size()));
        this.begin(this.last);
    }

    @Override
    public boolean after(LivingEntity who) {
        return this.fighting() && this.move() != Move.BROKEN && this.move() != Move.FALLS && this.fair(who);
    }

    /** The blow of the move it is in the middle of (Visual Haki sees it coming). */
    @Override
    public com.hexhaki.piece.haki.Strike next(LivingEntity at, long now, double closing) {
        Move move = this.move();
        // what it hurls strikes where it comes down
        double left = move.strikes + (move == Move.HURL ? com.hexhaki.piece.vault.Colossus.FLIES - 1 : 0) - this.ticks(0.0F);
        return move.reach <= 0.0 || left < 0.0 ? null
            : new com.hexhaki.piece.haki.Strike(now + (long) left, move.reach, move == Move.GAZE || move == Move.HURL);
    }

    /** The move under way: its face on whom it means until shortly before it strikes, then the blow. */
    private void carry(ServerLevel level, Move move, double t, long now) {
        if (t < move.strikes - 6 && this.foe != null) {
            this.turnTo(this.foe, TURNS);
        }
        double yaw = Math.toRadians(this.m_146908_());
        Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        Vec3 at = this.m_20182_();
        double floor = this.home.f_82480_;
        double blow = BLOW * this.might;
        switch (move) {
            case SWEEP -> {
                // from its right round to its left, low: over it is out of it
                if (t >= 19 && t <= 27) {
                    double to = -110.0 + 220.0 * (t - 18.0) / 9.0;
                    for (LivingEntity e : this.about(level, at, move.reach, 4.0)) {
                        double a = this.bearing(e);
                        if (a > -115.0 && a < to && e.m_20186_() < floor + 2.3 && this.once(e, now, 40)) {
                            Vec3 side = new Vec3(ahead.f_82481_, 0.0, -ahead.f_82479_);
                            VaultServer.guardianHits(this, e, (float) (blow * 1.15), 2, side.m_82490_(0.9).m_82549_(ahead.m_82490_(0.5)).m_82520_(0.0, 0.45, 0.0));
                        }
                    }
                }
            }
            case SLAM -> {
                if (t >= move.strikes && t < move.strikes + 9) {
                    Vec3 mid = at.m_82549_(ahead.m_82490_(Colossus.BEFORE));
                    double r = 1.6 + (move.reach - 1.6) * (t - move.strikes) / 8.0;
                    for (LivingEntity e : this.about(level, mid, r, 5.0)) {
                        double far = Math.hypot(e.m_20185_() - mid.f_82479_, e.m_20189_() - mid.f_82481_);
                        boolean under = far < 3.0 && t < move.strikes + 2;
                        if ((under || e.m_20096_()) && this.once(e, now, 40)) {
                            Vec3 out = away(mid, e);
                            VaultServer.guardianHits(this, e, (float) (blow * (under ? 1.9 : 0.8)), under ? 2 : 1, out.m_82490_(under ? 1.1 : 0.7).m_82520_(0.0, under ? 0.7 : 0.45, 0.0));
                        }
                    }
                }
                if (t == move.strikes) {
                    VaultServer.guardianStrikes(this, level, at.m_82549_(ahead.m_82490_(Colossus.BEFORE)), 2.6);
                }
            }
            case STOMP -> {
                if (t >= move.strikes && t < move.strikes + 6) {
                    double r = 2.0 + (move.reach - 2.0) * (t - move.strikes) / 5.0;
                    for (LivingEntity e : this.about(level, at, r, 5.0)) {
                        if (e.m_20096_() && this.once(e, now, 40)) {
                            VaultServer.guardianHits(this, e, (float) (blow * 0.85), 1, away(at, e).m_82490_(0.8).m_82520_(0.0, 0.85, 0.0));
                        }
                    }
                }
                if (t == move.strikes) {
                    VaultServer.guardianStrikes(this, level, at.m_82549_(ahead.m_82490_(1.4)), 1.8);
                }
            }
            case GAZE -> {
                double q = t - move.strikes;
                if (this.foe != null) {
                    // it falls where whoever it means stands, and is slow to follow them nearer or further off
                    double want = Math.max(5.0, Math.min(move.reach, this.away(this.foe)));
                    double is = this.far();
                    this.far(q < 0 ? want : is + Math.max(-FOLLOWS, Math.min(FOLLOWS, want - is)), this.m_20186_() - floor);
                }
                if (q >= 0 && q < Colossus.GAZES) {
                    Vec3 eyes = this.eyes();
                    Vec3 to = this.gazes(q);
                    for (LivingEntity e : this.about(level, at, this.far() + 2.0, 9.0)) {
                        if (gap(eyes, to, e.m_20182_().m_82520_(0.0, e.m_20206_() * 0.5, 0.0)) < 1.35 && this.once(e, now, 6)) {
                            VaultServer.guardianHits(this, e, (float) (blow * 0.55), 0, away(at, e).m_82490_(0.35).m_82520_(0.0, 0.12, 0.0));
                        }
                    }
                }
            }
            case HURL -> {
                if (t == move.strikes - 5 || this.aim == null) {
                    Vec3 to = this.foe != null ? this.foe.m_20182_() : at.m_82549_(ahead.m_82490_(10.0));
                    double far = Math.max(4.0, Math.min(move.reach, Math.hypot(to.f_82479_ - at.f_82479_, to.f_82481_ - at.f_82481_)));
                    this.far(far, this.m_20186_() - floor);
                    if (this.foe != null) {
                        this.turnTo(this.foe, 40.0F);
                        yaw = Math.toRadians(this.m_146908_());
                    }
                    this.aim = new Vec3(at.f_82479_ - Math.sin(yaw) * far, floor, at.f_82481_ + Math.cos(yaw) * far);
                }
                if (t == move.strikes - 1 + Colossus.FLIES) {
                    for (LivingEntity e : this.about(level, this.aim, 4.2, 5.0)) {
                        VaultServer.guardianHits(this, e, (float) (blow * 1.35), 2, away(this.aim, e).m_82490_(0.9).m_82520_(0.0, 0.6, 0.0));
                    }
                    VaultServer.guardianStrikes(this, level, this.aim, 1.8);
                }
                if (t >= move.ticks) {
                    this.aim = null;
                }
            }
            default -> {
            }
        }
    }

    private void far(double far, double drop) {
        this.f_19804_.m_135381_(FAR, (int) Math.round(far * 100.0));
        this.f_19804_.m_135381_(DROP, (int) Math.round(drop * 100.0));
    }

    /** Its eyes' place, and where its gaze ends {@code q} ticks after it began: at the first stone in its way. */
    public Vec3 eyes() {
        double yaw = Math.toRadians(this.f_20883_);
        return this.m_20182_().m_82520_(-Math.sin(yaw) * Colossus.EYES, Colossus.EYES_HIGH, Math.cos(yaw) * Colossus.EYES);
    }

    public Vec3 gazes(double q) {
        Vec3 eyes = this.eyes();
        double yaw = Math.toRadians(this.f_20883_ - Colossus.gaze(q));
        double most = this.far();
        Vec3 to = new Vec3(this.m_20185_() - Math.sin(yaw) * most, this.m_20186_() + 0.15 - this.drop(), this.m_20189_() + Math.cos(yaw) * most);
        net.minecraft.world.phys.HitResult hit = this.m_9236_().m_45547_(new net.minecraft.world.level.ClipContext(eyes, to, net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
        return hit.m_6662_() == net.minecraft.world.phys.HitResult.Type.MISS ? to : hit.m_82450_();
    }

    private static double gap(Vec3 a, Vec3 b, Vec3 p) {
        Vec3 d = b.m_82546_(a);
        double l = Math.max(1.0E-6, d.m_82556_());
        double t = Math.max(0.0, Math.min(1.0, p.m_82546_(a).m_82526_(d) / l));
        return a.m_82549_(d.m_82490_(t)).m_82554_(p);
    }

    /** Whoever it can hurt within {@code r} of {@code at} across the floor. */
    private java.util.List<LivingEntity> about(ServerLevel level, Vec3 at, double r, double high) {
        return level.m_6443_(LivingEntity.class, new net.minecraft.world.phys.AABB(at.f_82479_ - r - 1.0, this.home.f_82480_ - 2.0, at.f_82481_ - r - 1.0, at.f_82479_ + r + 1.0, this.home.f_82480_ + high, at.f_82481_ + r + 1.0),
            e -> e != this && this.fair(e) && !com.hexhaki.piece.server.Ashore.with(e) && Math.hypot(e.m_20185_() - at.f_82479_, e.m_20189_() - at.f_82481_) < r + e.m_20205_() * 0.5);
    }

    private boolean once(LivingEntity e, long now, int rest) {
        Long before = this.struck.get(e.m_20148_());
        if (before != null && now - before < rest) {
            return false;
        }
        this.struck.put(e.m_20148_(), now);
        return true;
    }

    private static Vec3 away(Vec3 from, LivingEntity e) {
        double dx = e.m_20185_() - from.f_82479_;
        double dz = e.m_20189_() - from.f_82481_;
        double l = Math.max(0.1, Math.hypot(dx, dz));
        return new Vec3(dx / l, 0.0, dz / l);
    }

    /** How far round to its left {@code e} stands (degrees; to its right below zero). */
    private double bearing(LivingEntity e) {
        double want = Math.toDegrees(Math.atan2(-(e.m_20185_() - this.m_20185_()), e.m_20189_() - this.m_20189_()));
        return -Math.IEEEremainder(want - this.m_146908_(), 360.0);
    }

    /** Whether {@code who} can be fought: alive, playing, in its hall. */
    public boolean fair(LivingEntity who) {
        if (who == null || !who.m_6084_() || who.m_9236_() != this.m_9236_() || this.home == null || who instanceof Player p && (p.m_7500_() || p.m_5833_())) {
            return false;
        }
        return Math.abs(who.m_20185_() - this.home.f_82479_) < 21.0 && Math.abs(who.m_20189_() - this.home.f_82481_) < 21.0 && who.m_20186_() > this.home.f_82480_ - 2.0 && who.m_20186_() < this.home.f_82480_ + 15.0;
    }

    private void seek(ServerLevel level, long now) {
        LivingEntity best = this.fair(this.foe) ? this.foe : null;
        double nearest = best == null ? Double.MAX_VALUE : this.away(best) - 5.0;
        for (ServerPlayer p : level.m_6907_()) {
            if (p != best && this.fair(p) && this.away(p) < nearest) {
                nearest = this.away(p);
                best = p;
            }
        }
        this.foe = best;
        if (best != null) {
            this.foeSeen = now;
        }
    }

    private double away(LivingEntity who) {
        return Math.hypot(who.m_20185_() - this.m_20185_(), who.m_20189_() - this.m_20189_());
    }

    /** Turned on {@code who}, at most {@code most} degrees; how far off it still is. */
    private double turnTo(LivingEntity who, float most) {
        double dx = who.m_20185_() - this.m_20185_();
        double dz = who.m_20189_() - this.m_20189_();
        if (dx * dx + dz * dz < 0.25) {
            return 0.0;
        }
        double by = Math.IEEEremainder(Math.toDegrees(Math.atan2(-dx, dz)) - this.m_146908_(), 360.0);
        this.look((float) (this.m_146908_() + Math.max(-most, Math.min(most, by))));
        return by;
    }

    /** Its feet on what is under them: the dais in the middle of its hall is a step higher. */
    private void floor() {
        double r = Math.hypot(this.m_20185_() - this.home.f_82479_, this.m_20189_() - this.home.f_82481_);
        double want = this.home.f_82480_ + (r < 4.6 ? 1.0 : r < 6.0 ? (6.0 - r) / 1.4 : 0.0);
        double by = Math.max(-0.2, Math.min(0.2, want - this.m_20186_()));
        if (Math.abs(by) > 1.0E-4) {
            this.m_6034_(this.m_20185_(), this.m_20186_() + by, this.m_20189_());
        }
    }

    // ------------------------------------------------------------------------------------------------------ what reaches it

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        String id = source.m_19385_();
        if ("drown".equals(id) || "inWall".equals(id) || "cramming".equals(id) || "fall".equals(id) || "inFire".equals(id) || "onFire".equals(id) || "lava".equals(id)) {
            return false;
        }
        if (!(this.m_9236_() instanceof ServerLevel level) || this.home == null) {
            return super.m_6469_(source, (float) (amount / this.scale()));
        }
        LivingEntity by = source.m_7639_() instanceof LivingEntity l && l != this ? l : null;
        if (by != null && !this.fair(by)) {
            return false; // from outside its hall nothing reaches it
        }
        Move move = this.move();
        if (move == Move.ASLEEP && by != null) {
            this.wake(by, level, level.m_46467_());
        }
        if (move == Move.ASLEEP || move == Move.WAKES) {
            return false;
        }
        boolean bare = move == Move.BROKEN && this.ticks(0.0F) > 12.0 && this.ticks(0.0F) < 97.0;
        if (by instanceof net.minecraft.server.level.ServerPlayer p) {
            this.shares.strikes(p.m_20148_(), p.m_36316_().getName(), this.healthShown());
        }
        boolean hurt = super.m_6469_(source, (float) (amount * (bare ? BARE : STONE) / this.scale()));
        this.shares.lands(this.healthShown());
        return hurt;
    }

    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        if (this.m_9236_() instanceof ServerLevel level) {
            this.begin(Move.FALLS);
            this.shares.lands(0.0);
            VaultServer.guardianFalls(level, this);
        }
    }

    @Override
    protected void m_6153_() {
        this.f_20919_++;
        if (this.f_20919_ >= Move.FALLS.ticks && !this.m_9236_().f_46443_ && !this.m_213877_()) {
            this.m_142687_(Entity.RemovalReason.KILLED);
        }
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20095_();
        this.f_19789_ = 0.0F;
        if (!this.m_9236_().f_46443_) {
            // its steps counted as they are seen: a foot comes down at every half of a round
            double was = this.step;
            this.step += Math.hypot(this.m_20185_() - this.f_19790_, this.m_20189_() - this.f_19792_) / Colossus.ROUND;
            if (Math.floor(was * 2.0) != Math.floor(this.step * 2.0) && this.move() == Move.STANDS) {
                VaultServer.guardianSteps(this);
            }
        }
        if (this.m_9236_().f_46443_) {
            double gone = Math.hypot(this.m_20185_() - this.f_19790_, this.m_20189_() - this.f_19792_);
            double turned = Math.abs(Math.IEEEremainder(this.f_20883_ - this.f_20884_, 360.0));
            this.stepWas = this.step;
            this.paceWas = this.pace;
            double by = gone + turned * 0.02;
            this.step += by / Colossus.ROUND;
            this.pace += ((by > 0.02 ? 1.0 : 0.0) - this.pace) * 0.22;
            if (this.step > 1024.0) {
                this.step -= 1024.0;
                this.stepWas -= 1024.0;
            }
        }
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false;
    }

    @Override
    public boolean m_142391_() {
        return false;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    public boolean m_20068_() {
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ the bosses' guard (boss/BossGuard)

    @Override
    public void m_20256_(Vec3 motion) {
        if (!BossGuard.refused(this)) {
            super.m_20256_(motion);
        }
    }

    @Override
    public void m_6034_(double x, double y, double z) {
        if (!BossGuard.refused(this)) {
            super.m_6034_(x, y, z);
        }
    }

    @Override
    public void m_7678_(double x, double y, double z, float yaw, float pitch) {
        if (!BossGuard.refused(this)) {
            super.m_7678_(x, y, z, yaw, pitch);
        }
    }

    @Override
    public boolean m_7998_(Entity vehicle, boolean force) {
        return !BossGuard.refused(this) && super.m_7998_(vehicle, force);
    }

    @Override
    public void m_20242_(boolean noGravity) {
        if (!BossGuard.refused(this)) {
            super.m_20242_(noGravity);
        }
    }

    @Override
    public void m_21557_(boolean noAi) {
        if (!BossGuard.refused(this)) {
            super.m_21557_(noAi);
        }
    }

    @Override
    public void m_147240_(double strength, double x, double z) {
        // never knocked back
    }

    @Override
    public boolean m_7301_(MobEffectInstance effect) {
        return !BossGuard.stuns(effect.m_19544_()) && super.m_7301_(effect);
    }
}
