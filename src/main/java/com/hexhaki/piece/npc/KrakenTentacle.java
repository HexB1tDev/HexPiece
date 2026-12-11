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
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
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
 * One of the Kraken's eight tentacles (the owner: "each tentacle is gonna emerge first out of the water, and it's gonna like slap around,
 * and can destroy ships. Although it requires a lot of like slaps ... it takes more damage from cannon fire ... the tentacles can be
 * destroyed with devil fruit powers, like explosions, sword slashes, punches. Kicks ... each tentacle is gonna have an health bar"): the
 * owner's kraken_tentacle model rooted in the sea round its Kraken, rising (emerge), swaying (idle), slamming down on whoever comes near
 * (slam: the blow lands where its tip comes down at {@link #IMPACT} seconds, on players and on ships' hulls a little each time), flinching
 * (hurt) and, beaten, sinking back (repelled). Cannon fire hits it {@link BossRules#CANNON} times as hard. Its own health bar on the HUD.
 * 5.6.7 (the owner: "far too stiff ... more tentacle movement, more attacks ... beter tentacle slams"): it writhes all the while
 * (boss/BossMotion), keeps turning to its mark, slams with a deeper coil and a ripple after (a ring of sea thrown up where it lands),
 * and sweeps: coiled aside, it whips across the water at deck height, throwing everyone in its arc.
 */
public final class KrakenTentacle extends LegendBoss {
    static final String[] CLIPS = {"emerge", "idle", "slam", "hurt", "repelled", "sweep"};
    /** Where its slam lands in the clip (seconds), and its tip's bone. */
    public static final double IMPACT = 1.15;
    static final String TIP = "arm_07";
    static final EntityDataAccessor<Integer> INDEX = SynchedEntityData.m_135353_(KrakenTentacle.class, EntityDataSerializers.f_135028_);

    /** Its Kraken. */
    UUID kraken;
    private int nextSlam;
    private boolean landed;

    public KrakenTentacle(EntityType<? extends KrakenTentacle> type, Level level) {
        super(type, level, "kraken_tentacle");
        this.m_20242_(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, BossRules.REAL_MOST)
            .m_22268_(Attributes.f_22279_, 0.0)
            .m_22268_(Attributes.f_22278_, 1.0)
            .m_22268_(Attributes.f_22284_, 4.0);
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
            if (!this.landed && this.clipSeconds(0.0F) >= com.hexhaki.piece.boss.BossMotion.SWEEP_HIT) {
                this.landed = true;
                this.sweepLands(level);
            }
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
        double d = Math.hypot(target.f_82479_ - this.m_20185_(), target.f_82481_ - this.m_20189_());
        if (d > 3.0 && d < BossRules.SWEEP_REACH && this.m_217043_().m_188500_() < BossRules.SWEEP_CHANCE) {
            this.play("sweep");
            this.sound(BossSounds.SWEEP, 3.0F, 0.5F);
        } else {
            this.play("slam");
        }
        this.nextSlam = this.f_19797_ + BossRules.SLAM_EVERY + this.m_217043_().m_188503_(40);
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
     * Its sweep lands: everyone in the arc it whips across (from its root out to {@link BossRules#SWEEP_REACH}, up to deck height) hurt
     * and thrown aside, ships' hulls cracked a little, the sea thrown up along its way.
     */
    void sweepLands(ServerLevel level) {
        double sea = level.m_5736_();
        double heading = Math.toRadians(this.m_146908_());
        this.shake(0.9, 12, 40.0);
        for (int k = 0; k < 9; k++) {
            double turn = com.hexhaki.piece.boss.BossMotion.SWEEP_FROM + (com.hexhaki.piece.boss.BossMotion.SWEEP_TO
                - com.hexhaki.piece.boss.BossMotion.SWEEP_FROM) * k / 8.0;
            double a = heading - turn;
            double r = BossRules.SWEEP_REACH * 0.7;
            level.m_8767_(ParticleTypes.f_123769_, this.m_20185_() - Math.sin(a) * r, sea + 0.4, this.m_20189_() + Math.cos(a) * r, 24, 1.4, 0.4,
                1.4, 0.5);
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_()) {
                continue;
            }
            double dx = p.m_20185_() - this.m_20185_();
            double dz = p.m_20189_() - this.m_20189_();
            double d = Math.hypot(dx, dz);
            if (d < 1.5 || d > BossRules.SWEEP_REACH || p.m_20186_() > sea + 9.0) {
                continue;
            }
            double rel = RedDragon.wrap(Math.toDegrees(Math.atan2(-dx, dz)) - this.m_146908_());
            if (rel < -95.0 || rel > 80.0) {
                continue;
            }
            p.m_6469_(this.m_269291_().m_269333_(this), BossRules.SWEEP_DAMAGE);
            // thrown along the whip's way
            double across = Math.toRadians(this.m_146908_() + 90.0);
            p.m_20256_(p.m_20184_().m_82520_(-Math.sin(across) * 1.5, 0.7, Math.cos(across) * 1.5));
            p.f_19864_ = true;
        }
        for (FleetShip ship : Decks.ships(level)) {
            if (ship.m_6084_() && ship.owner != null && Math.hypot(ship.frame.x - this.m_20185_(), ship.frame.z - this.m_20189_()) < BossRules.SWEEP_REACH + ship.radius() * 0.5) {
                ship.damage((float) (ship.maxHealth * BossRules.SLAM_HULL * 0.6), this, true);
            }
        }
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

    /** Its slam comes down where its tip is: players thrown and hurt, the sea splashed, ships' hulls cracked a little, screens shaken. */
    void land(ServerLevel level) {
        Vec3 at = this.boneAt(TIP, "slam", IMPACT);
        double sea = level.m_5736_();
        Vec3 hit = new Vec3(at.f_82479_, Math.min(at.f_82480_, sea + 1.0), at.f_82481_);
        this.sound(BossSounds.SLAM, 3.0F, 0.6F + this.m_217043_().m_188501_() * 0.15F);
        this.shake(1.0, 14, 40.0);
        level.m_8767_(ParticleTypes.f_123769_, hit.f_82479_, sea + 0.3, hit.f_82481_, 140, 2.2, 0.8, 2.2, 0.7);
        level.m_8767_(ParticleTypes.f_123796_, hit.f_82479_, sea + 0.5, hit.f_82481_, 40, 1.8, 0.4, 1.8, 0.2);
        for (int k = 0; k < 12; k++) {
            // a ring of sea thrown up round where it lands
            double a = Math.PI * 2.0 * k / 12.0;
            level.m_8767_(ParticleTypes.f_123769_, hit.f_82479_ + Math.cos(a) * BossRules.SLAM_RADIUS, sea + 0.4,
                hit.f_82481_ + Math.sin(a) * BossRules.SLAM_RADIUS, 18, 0.6, 0.5, 0.6, 0.6);
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_() || p.m_20182_().m_82554_(hit) > BossRules.SLAM_RADIUS + 1.0) {
                continue;
            }
            p.m_6469_(this.m_269291_().m_269333_(this), BossRules.SLAM_DAMAGE);
            Vec3 away = p.m_20182_().m_82546_(this.m_20182_()).m_82541_();
            p.m_20256_(p.m_20184_().m_82520_(away.f_82479_ * 1.2, 0.6, away.f_82481_ * 1.2));
            p.f_19864_ = true;
        }
        for (FleetShip ship : Decks.ships(level)) {
            if (ship.m_6084_() && ship.owner != null && Math.hypot(ship.frame.x - hit.f_82479_, ship.frame.z - hit.f_82481_) < BossRules.SLAM_RADIUS + 6.0) {
                ship.damage((float) (ship.maxHealth * BossRules.SLAM_HULL), this, true);
            }
        }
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
