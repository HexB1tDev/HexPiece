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

import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * One of the Kraken's eight tentacles: each rises out of the sea on its own, slaps at whoever fights it and cracks ships' hulls, takes
 * a real beating to fell (cannon fire felling it fastest; fruit powers, blades, blows and kicks all hurt it) and has its own health bar.
 * The kraken_tentacle model rooted in the sea near its foe, rising (emerge, from under the sea with no blend), swaying (idle), slamming
 * down (slam: its limb, 28 blocks long, crashes down on the sea at {@link #IMPACT} seconds and strikes all along itself, players and
 * ships' hulls a little each time), sweeping (sweep: its limb swung low across the sea at deck height from right to left, striking
 * whoever it passes), flinching (hurt) and, beaten, sinking back (repelled). It writhes all the while (boss/BossMotion) and keeps
 * turning to its mark. Its own health bar on the HUD.
 */
public final class KrakenTentacle extends LegendBoss implements com.hexhaki.piece.haki.Strike.Thrower {
    static final String[] CLIPS = {"emerge", "idle", "slam", "hurt", "repelled", "sweep"};
    /** Where its slam meets the sea in the clip (seconds: its pack's slam, about tick 22), and its tip's bone. */
    public static final double IMPACT = 1.11;
    static final String TIP = "tip";
    static final EntityDataAccessor<Integer> INDEX = SynchedEntityData.m_135353_(KrakenTentacle.class, EntityDataSerializers.f_135028_);

    /** Its Kraken. */
    UUID kraken;
    private int nextSlam;
    private boolean landed;
    /** Its sweep: how far into the clip it has struck, and whoever and whichever ship it has struck this sweep. */
    private double swept;
    private final java.util.Set<UUID> struck = new java.util.HashSet<>();
    private final java.util.Set<Integer> shipsStruck = new java.util.HashSet<>();

    public KrakenTentacle(EntityType<? extends KrakenTentacle> type, Level level) {
        super(type, level, "kraken_tentacle");
        this.m_20242_(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, BossRules.REAL_MOST)
            .m_22268_(Attributes.f_22279_, 0.0)
            .m_22268_(Attributes.f_22278_, 1.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(INDEX, 0);
    }

    @Override
    protected String[] clips() {
        return CLIPS;
    }

    @Override
    public String bossId() {
        return "kraken_tentacle";
    }

    /** Which of the eight it is (0 to 7: its bar's place). */
    public int index() {
        return this.f_19804_.m_135370_(INDEX);
    }

    /** Set up round {@code kraken}: its place in the ring, its health for {@code toughness}; it rises. */
    public void setup(Kraken kraken, int index, double toughness) {
        this.kraken = kraken.m_20148_();
        this.f_19804_.m_135381_(INDEX, index);
        this.dread(kraken.dread());
        this.health(BossRules.TENTACLE_HEALTH * toughness);
        this.play("emerge");
        this.nextSlam = this.f_19797_ + 60 + index * 9;
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20256_(Vec3.f_82478_); // rooted where it rose
    }

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.m_6084_()) {
            return;
        }
        String clip = this.clip();
        if (("emerge".equals(clip) || "hurt".equals(clip)) && this.clipDone()) {
            this.play("idle");
        }
        if ("emerge".equals(clip) && this.f_19797_ % 5 == 0 && this.clipSeconds(0.0F) < 1.2) {
            level.m_8767_(ParticleTypes.f_123769_, this.m_20185_(), this.m_20186_() + 0.5, this.m_20189_(), 30, 1.4, 0.4, 1.4, 0.3);
        }
        if ("slam".equals(clip)) {
            double t = this.clipSeconds(0.0F);
            if (!this.landed && t >= IMPACT) {
                this.landed = true;
                this.land(level);
            }
            if (this.clipDone()) {
                this.play("idle");
            }
            return;
        }
        if ("sweep".equals(clip)) {
            this.sweeps(level, this.clipSeconds(0.0F));
            if (this.clipDone()) {
                this.play("idle");
            }
            return;
        }
        Vec3 target = this.target(level);
        if (target != null && ("idle".equals(clip) || "hurt".equals(clip))) {
            this.face(target, 3.0F); // it keeps its mark before it
        }
        if (!"idle".equals(clip) || this.quiet() || this.f_19797_ < this.nextSlam) {
            return;
        }
        Kraken boss = this.krakenOf(level);
        if (boss != null && boss.slamming() >= BossRules.SLAMMING_AT_ONCE) {
            this.nextSlam = this.f_19797_ + 10;
            return;
        }
        if (target == null) {
            this.nextSlam = this.f_19797_ + 20;
            return;
        }
        this.face(target, 360.0F);
        this.landed = false;
        this.swept = com.hexhaki.piece.boss.BossMotion.SWEEP_FROM;
        this.struck.clear();
        this.shipsStruck.clear();
        double d = Math.hypot(target.f_82479_ - this.m_20185_(), target.f_82481_ - this.m_20189_());
        if (d < BossRules.SWEEP_REACH && (d < BossRules.SWEEP_CLOSE || this.m_217043_().m_188500_() < BossRules.SWEEP_CHANCE)) {
            this.play("sweep");
            this.sound(BossSounds.SWEEP, 3.0F, 0.5F);
        } else {
            this.play("slam");
        }
        this.nextSlam = this.f_19797_ + this.rest(BossRules.SLAM_EVERY + this.m_217043_().m_188503_(40));
    }

    @Override
    public boolean after(net.minecraft.world.entity.LivingEntity who) {
        return !this.quiet();
    }

    /** Its slam coming down, or its sweep coming round (Visual Haki sees it coming). */
    @Override
    public com.hexhaki.piece.haki.Strike next(net.minecraft.world.entity.LivingEntity at, long now, double closing) {
        double t = this.clipSeconds(0.0F);
        return switch (this.clip()) {
            case "slam" -> this.landed ? null : coming(now, IMPACT - t, BossRules.SWEEP_REACH, false);
            case "sweep" -> t > com.hexhaki.piece.boss.BossMotion.SWEEP_TO ? null
                : coming(now, com.hexhaki.piece.boss.BossMotion.SWEEP_FROM - t, BossRules.SWEEP_REACH, false);
            default -> null;
        };
    }

    void face(Vec3 at, float most) {
        float want = (float) Math.toDegrees(Math.atan2(-(at.f_82479_ - this.m_20185_()), at.f_82481_ - this.m_20189_()));
        float now = this.m_146908_();
        float yaw = now + Math.max(-most, Math.min(most, (float) RedDragon.wrap(want - now)));
        this.m_146922_(yaw);
        this.f_20883_ = yaw;
        this.f_20885_ = yaw;
    }

    /**
     * Its sweep, {@code t} seconds in: from BossMotion.SWEEP_FROM to SWEEP_TO its limb swings low across the sea (its pack's sweep,
     * strongest there), and everything it passes over since the last tick is struck (four looks a tick, so its tip, travelling some
     * six blocks a tick, leaves no gap), thrown the way the limb swings, the sea thrown up where its tip skims it.
     */
    void sweeps(ServerLevel level, double t) {
        double to = Math.min(t, com.hexhaki.piece.boss.BossMotion.SWEEP_TO);
        if (to <= this.swept) {
            return;
        }
        if (!this.landed) {
            this.landed = true;
            this.shake(0.9, 12, 48.0);
        }
        Vec3 last = this.boneAt(TIP, "sweep", this.swept);
        for (int k = 1; k <= 4; k++) {
            double at = this.swept + (to - this.swept) * k / 4.0;
            Vec3[] limb = this.bonesAt("sweep", at, com.hexhaki.piece.boss.Limb.TENTACLE);
            Vec3 tip = limb[limb.length - 1];
            Vec3 way = tip.m_82546_(last);
            Vec3 push = way.m_82556_() < 1.0E-4 ? null : new Vec3(way.f_82479_, 0.0, way.f_82481_).m_82541_().m_82490_(1.5).m_82520_(0.0, 0.7, 0.0);
            this.limbStrikes(level, limb, BossRules.SWEEP_DAMAGE, BossRules.SLAM_HULL * 0.6, push, this.struck, this.shipsStruck);
            last = tip;
        }
        if (last.f_82480_ < level.m_5736_() + 3.0) {
            level.m_8767_(ParticleTypes.f_123769_, last.f_82479_, level.m_5736_() + 0.3, last.f_82481_, 30, 1.4, 0.4, 1.4, 0.5);
        }
        this.swept = to;
    }

    /** The nearest player in reach (or the ship under one), or null. */
    Vec3 target(ServerLevel level) {
        ServerPlayer best = null;
        double bestD = BossRules.TENTACLE_SIGHT;
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_()) {
                continue;
            }
            double d = Math.hypot(p.m_20185_() - this.m_20185_(), p.m_20189_() - this.m_20189_());
            if (d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best == null ? null : best.m_20182_();
    }

    /**
     * Its slam comes down: its limb crashes onto the sea all along itself, players struck and thrown, ships' hulls cracked a little, the
     * sea thrown up along it and in a ring round where its tip lands, screens shaken.
     */
    void land(ServerLevel level) {
        Vec3[] limb = this.bonesAt("slam", IMPACT, com.hexhaki.piece.boss.Limb.TENTACLE);
        Vec3 at = limb[limb.length - 1];
        double sea = level.m_5736_();
        Vec3 hit = new Vec3(at.f_82479_, Math.min(at.f_82480_, sea + 1.0), at.f_82481_);
        this.sound(BossSounds.SLAM, 3.0F, 0.6F + this.m_217043_().m_188501_() * 0.15F);
        this.shake(1.0, 14, 48.0);
        this.limbSplash(level, limb, 40);
        level.m_8767_(ParticleTypes.f_123769_, hit.f_82479_, sea + 0.3, hit.f_82481_, 140, 2.2, 0.8, 2.2, 0.7);
        level.m_8767_(ParticleTypes.f_123796_, hit.f_82479_, sea + 0.5, hit.f_82481_, 40, 1.8, 0.4, 1.8, 0.2);
        for (int k = 0; k < 12; k++) {
            // a ring of sea thrown up round where its tip lands
            double a = Math.PI * 2.0 * k / 12.0;
            level.m_8767_(ParticleTypes.f_123769_, hit.f_82479_ + Math.cos(a) * BossRules.SLAM_RADIUS, sea + 0.4,
                hit.f_82481_ + Math.sin(a) * BossRules.SLAM_RADIUS, 18, 0.6, 0.5, 0.6, 0.6);
        }
        this.struck.clear();
        this.shipsStruck.clear();
        this.limbStrikes(level, limb, BossRules.SLAM_DAMAGE, BossRules.SLAM_HULL, null, this.struck, this.shipsStruck);
    }

    /** 6.6.0: its limb reaches 28 blocks from its root and as high: never culled while any of it is in view. */
    @Override
    public net.minecraft.world.phys.AABB m_6921_() {
        return super.m_6921_().m_82400_(29.0);
    }

    Kraken krakenOf(ServerLevel level) {
        return this.kraken != null && level.m_8791_(this.kraken) instanceof Kraken k ? k : null;
    }

    public boolean slammingNow() {
        return "slam".equals(this.clip()) && !this.clipDone();
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        boolean hurt = super.m_6469_(source, amount); // 5.7.0: a cannonball's is LegendBoss.cannon's (three fell it)
        if (hurt && this.m_6084_() && "idle".equals(this.clip())) {
            this.play("hurt");
        }
        return hurt;
    }

    /** A blow on one of its arms is a part of the fight with the beast itself: written into the beast's own book. */
    @Override
    public com.hexhaki.piece.treasure.Shares shares() {
        Kraken boss = this.m_9236_() instanceof ServerLevel level ? this.krakenOf(level) : null;
        return boss == null ? super.shares() : boss.shares();
    }

    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        this.play("repelled");
        if (this.m_9236_() instanceof ServerLevel level) {
            this.sound(BossSounds.EMERGE, 3.0F, 0.7F);
            level.m_8767_(ParticleTypes.f_123769_, this.m_20185_(), this.m_20186_() + 0.5, this.m_20189_(), 60, 1.6, 0.5, 1.6, 0.35);
            Kraken boss = this.krakenOf(level);
            if (boss != null) {
                boss.tentacleDown(this);
            }
        }
    }

    /** Beaten, it sinks back out of sight (its repelled clip), then is gone. */
    @Override
    protected void m_6153_() {
        this.f_20919_++;
        if (!this.m_9236_().f_46443_ && this.f_20919_ >= (int) Math.ceil(this.pose.length("repelled") * 20.0) + 5 && !this.m_213877_()) {
            this.m_146870_();
        }
    }

    @Override
    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        if (this.kraken != null) {
            tag.m_128359_("Kraken", this.kraken.toString());
        }
        tag.m_128405_("Index", this.index());
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.kraken = com.hexhaki.piece.server.WorldEvents.uuid(tag.m_128461_("Kraken"));
        this.f_19804_.m_135381_(INDEX, tag.m_128451_("Index"));
        this.play("idle");
    }
}
