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

import com.hexhaki.piece.boss.BossMotion;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import java.util.ArrayList;
import java.util.List;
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
 * The Kraken (the owner, 2026-12-10: "a rare creature that is considered legendary ... a boss fight ... a bunch of health bars. But
 * first, like each tentacle is gonna emerge first out of the water ... once all 8 tentacles are destroyed, it emerges out of the water
 * in its full form, and it has a final health bar. Upon being killed, this guy drops ... a mythical chest"): the owner's kraken model at
 * the sea's surface.
 * <p>5.6.7 (the owner: "spawn tentacles 1 by 1 not all at the same time in a circle", "the full body ... IS NOT MEANT TO BE SEEN AT ALL
 * until the 8 tentacles are incapacitated", "far too stiff ... ink beam out of the beak ... bubbles that explode on contact"): hidden
 * (never drawn: client/boss/BossRenderer; untouchable, nothing to aim at) while its tentacles (npc/KrakenTentacle) rise ONE AT A TIME
 * out of the sea near whoever fights it, the next a little after the last goes down, and bubbles (npc/KrakenBubble) rise out of the
 * deep at them now and then. All eight beaten, it comes up near them in full (its intro for everyone near; nothing struck while it
 * plays), roars, and fights, always turning to its foe, its eyes on it: its beak lunging, all its arms slamming the sea round it (ships'
 * hulls cracked), an ink beam pouring from its open beak (it blinds and hurts whoever it sweeps over), volleys of bubbles, a roar now and
 * then. Beaten, it plays its defeat and sinks; server/BossServer drops its mythical chest and pays everyone who hurt it.
 */
public final class Kraken extends LegendBoss {
    static final String[] CLIPS = {"dive", "surface", "exposed_idle", "beak_lunge", "all_arm_slam", "defeat", "ink_beam", "bubble_volley",
        "roar"};
    /** Where its beak lands, and its arms slam (seconds into their clips). */
    public static final double BEAK_AT = 1.0;
    public static final double ARMS_AT = 1.5;
    static final EntityDataAccessor<Integer> RISEN = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> DOWN = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);

    /** Its tentacle up now (null: none), how many are yet to rise, when the next may, and the toughness it came up with. */
    final List<UUID> tentacles = new ArrayList<>();
    int toRise = BossRules.TENTACLES;
    int nextRise;
    double toughness = 1.0;
    private int nextAttack;
    private int nextRoar;
    private int nextDeep;
    private boolean struck;
    private int alone;
    private int shot;

    public Kraken(EntityType<? extends Kraken> type, Level level) {
        super(type, level, "kraken");
        this.m_20242_(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, BossRules.REAL_MOST)
            .m_22268_(Attributes.f_22279_, 0.0)
            .m_22268_(Attributes.f_22278_, 1.0)
            .m_22268_(Attributes.f_22284_, 10.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(RISEN, 0);
        this.f_19804_.m_135372_(DOWN, 0);
    }

    @Override
    protected String[] clips() {
        return CLIPS;
    }

    @Override
    public String bossId() {
        return "kraken";
    }

    /** Whether it has risen in full (its own bar on the HUD; drawn at all). */
    public boolean risen() {
        return this.f_19804_.m_135370_(RISEN) != 0;
    }

    /** How many of its tentacles are beaten (for its bar while it is hidden). */
    public int tentaclesDown() {
        return this.f_19804_.m_135370_(DOWN);
    }

    /** Come up at the sea's surface, as tough as {@code toughness}; hidden, its tentacles to rise. */
    public void setup(double toughness) {
        this.toughness = toughness;
        this.health(BossRules.KRAKEN_HEALTH * toughness);
        this.holdEnd("dive");
        this.nextRise = this.f_19797_ + 30;
        this.nextDeep = this.f_19797_ + BossRules.DEEP_BUBBLES;
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20256_(Vec3.f_82478_);
    }

    @Override
    public boolean m_6087_() {
        return this.risen(); // hidden under the sea: nothing to aim at
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.m_6084_()) {
            return;
        }
        // no one near a long while (a minute): it sinks away (server/BossServer forgets it)
        boolean someone = false;
        for (ServerPlayer p : level.m_6907_()) {
            someone |= !p.m_5833_() && p.m_20280_(this) < 160.0 * 160.0;
        }
        this.alone = someone ? 0 : this.alone + 1;
        if (this.alone > 1200) {
            this.leave(level);
            return;
        }
        if (!this.risen()) {
            this.hidden(level);
            return;
        }
        ServerPlayer foe = this.nearest(level, BossRules.KRAKEN_SIGHT);
        String clip = this.clip();
        boolean beam = "ink_beam".equals(clip);
        // its eyes (and its beam) on its foe; it turns to face it, slower while it pours its ink
        this.aimAt(foe == null ? null : foe.m_146892_(), 1.0, beam ? 0.09 : 0.35);
        if (foe != null && !"surface".equals(clip) && !"defeat".equals(clip)) {
            this.face(foe.m_20182_(), beam ? 0.9F : "beak_lunge".equals(clip) || "all_arm_slam".equals(clip) ? 1.0F : BossRules.KRAKEN_TURN);
        }
        if ("surface".equals(clip)) {
            if (this.clipDone()) {
                this.play("roar");
                this.roar();
                this.nextAttack = this.f_19797_ + 70;
            }
            return;
        }
        if ("beak_lunge".equals(clip) || "all_arm_slam".equals(clip)) {
            double t = this.clipSeconds(0.0F);
            if (!this.struck && t >= ("beak_lunge".equals(clip) ? BEAK_AT : ARMS_AT)) {
                this.struck = true;
                if ("beak_lunge".equals(clip)) {
                    this.beak(level);
                } else {
                    this.arms(level);
                }
            }
            if (this.clipDone()) {
                this.play("exposed_idle");
            }
            return;
        }
        if (beam) {
            this.inkBeam(level);
            if (this.clipDone()) {
                this.play("exposed_idle");
            }
            return;
        }
        if ("bubble_volley".equals(clip)) {
            double t = this.clipSeconds(0.0F);
            if (this.shot < BossMotion.VOLLEY.length && t >= BossMotion.VOLLEY[this.shot]) {
                this.volley(level, foe, this.shot);
                this.shot++;
            }
            if (this.clipDone()) {
                this.play("exposed_idle");
            }
            return;
        }
        if ("roar".equals(clip)) {
            if (this.clipDone()) {
                this.play("exposed_idle");
            }
            return;
        }
        if (this.quiet()) {
            return;
        }
        if (this.f_19797_ >= this.nextRoar && this.f_19797_ < this.nextAttack) {
            this.play("roar");
            this.roar();
            this.nextRoar = this.f_19797_ + 400 + this.m_217043_().m_188503_(300);
            return;
        }
        if (this.f_19797_ < this.nextAttack) {
            return;
        }
        if (foe == null) {
            this.nextAttack = this.f_19797_ + 20;
            return;
        }
        this.struck = false;
        this.shot = 0;
        double d = Math.sqrt(foe.m_20280_(this));
        float r = this.m_217043_().m_188501_();
        String next;
        if (d < BossRules.BEAK_REACH * 1.6) {
            next = r < 0.42 ? "beak_lunge" : r < 0.75 ? "all_arm_slam" : "ink_beam";
        } else if (d < BossRules.ARMS_RADIUS + 4.0) {
            next = r < 0.35 ? "all_arm_slam" : r < 0.7 ? "ink_beam" : "bubble_volley";
        } else {
            next = r < 0.5 ? "ink_beam" : "bubble_volley";
        }
        this.play(next);
        switch (next) {
            case "beak_lunge" -> this.sound(BossSounds.BEAK, 3.0F, 0.6F);
            case "ink_beam" -> this.sound(BossSounds.INK, 4.0F, 0.5F);
            case "bubble_volley" -> this.sound(BossSounds.VOLLEY, 3.0F, 0.6F);
            default -> {
            }
        }
        this.nextAttack = this.f_19797_ + (int) Math.ceil(this.pose.length(next) * 20.0) + 25 + this.m_217043_().m_188503_(35);
    }

    /** It turns toward {@code at} by at most {@code most} degrees. */
    void face(Vec3 at, float most) {
        float want = (float) Math.toDegrees(Math.atan2(-(at.f_82479_ - this.m_20185_()), at.f_82481_ - this.m_20189_()));
        float now = this.m_146908_();
        float yaw = now + Math.max(-most, Math.min(most, (float) RedDragon.wrap(want - now)));
        this.m_146922_(yaw);
        this.f_20883_ = yaw;
        this.f_20885_ = yaw;
    }

    /** Hidden: its tentacles rise one at a time near whoever fights it, bubbles rise out of the deep; all beaten, it surfaces. */
    void hidden(ServerLevel level) {
        this.tentacles.removeIf(id -> !(level.m_8791_(id) instanceof KrakenTentacle t) || !t.m_6084_());
        ServerPlayer near = this.nearest(level, 160.0);
        if (this.tentacles.isEmpty() && this.toRise > 0 && this.f_19797_ >= this.nextRise) {
            this.riseTentacle(level, near);
            return;
        }
        if (near != null && !this.tentacles.isEmpty() && this.f_19797_ >= this.nextDeep) {
            this.deepBubbles(level, near);
            this.nextDeep = this.f_19797_ + BossRules.DEEP_BUBBLES + this.m_217043_().m_188503_(BossRules.DEEP_BUBBLES / 2);
        }
        if (this.toRise == 0 && this.tentacles.isEmpty() && this.f_19797_ >= this.nextRise) {
            this.rise(level, near);
        }
    }

    /** The next tentacle out of the sea near {@code near} (by itself when no one is near), never under a ship. */
    void riseTentacle(ServerLevel level, ServerPlayer near) {
        int i = BossRules.TENTACLES - this.toRise;
        double[] at = near == null ? null : this.seaNear(level, near.m_20185_(), near.m_20189_(), BossRules.RISE_NEAR, BossRules.RISE_FAR, 3);
        if (at == null) {
            double a = this.m_217043_().m_188500_() * Math.PI * 2.0;
            at = new double[] {this.m_20185_() + Math.cos(a) * BossRules.RING, this.m_20189_() + Math.sin(a) * BossRules.RING};
        }
        KrakenTentacle t = com.hexhaki.piece.PieceEntities.KRAKEN_TENTACLE.get().m_20615_(level);
        if (t == null) {
            return;
        }
        double fx = near == null ? this.m_20185_() : near.m_20185_();
        double fz = near == null ? this.m_20189_() : near.m_20189_();
        float yaw = (float) Math.toDegrees(Math.atan2(-(fx - at[0]), fz - at[1]));
        t.m_7678_(at[0], level.m_5736_() - 0.6, at[1], yaw, 0.0F);
        t.m_146922_(yaw);
        t.setup(this, i, this.toughness);
        level.m_7967_(t);
        this.tentacles.add(t.m_20148_());
        this.sound(BossSounds.EMERGE, 3.0F, 0.6F + i * 0.03F);
        com.hexhaki.piece.server.BossServer.shake(level, at[0], level.m_5736_(), at[1], 0.9, 16, 48.0);
        level.m_8767_(ParticleTypes.f_123769_, at[0], level.m_5736_() + 0.5, at[1], 160, 2.0, 0.6, 2.0, 0.6);
        level.m_8767_(ParticleTypes.f_123795_, at[0], level.m_5736_() - 0.5, at[1], 80, 2.0, 0.8, 2.0, 0.3);
        this.toRise--;
    }

    /**
     * A spot of open sea (x, z) between {@code near} and {@code far} blocks of (x, z), at least {@code depth} deep and clear of every ship,
     * or null when none of a dozen tries is.
     */
    double[] seaNear(ServerLevel level, double x, double z, double near, double far, int depth) {
        for (int k = 0; k < 14; k++) {
            double a = this.m_217043_().m_188500_() * Math.PI * 2.0;
            double d = near + this.m_217043_().m_188500_() * (far - near);
            double sx = x + Math.cos(a) * d;
            double sz = z + Math.sin(a) * d;
            if (com.hexhaki.piece.server.SeaShipsServer.depth(level, sx, sz) < depth) {
                continue;
            }
            boolean clear = true;
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.m_6084_() && Math.hypot(ship.frame.x - sx, ship.frame.z - sz) < ship.radius() + 2.5) {
                    clear = false;
                    break;
                }
            }
            if (clear) {
                return new double[] {sx, sz};
            }
        }
        return null;
    }

    /** While hidden: three bubbles up out of the deep, drifting at {@code foe}. */
    void deepBubbles(ServerLevel level, ServerPlayer foe) {
        double[] from = this.seaNear(level, foe.m_20185_(), foe.m_20189_(), 7.0, 11.0, 2);
        if (from == null) {
            return;
        }
        this.sound(BossSounds.VOLLEY, 3.0F, 0.5F);
        for (int k = 0; k < 3; k++) {
            double sx = from[0] + (this.m_217043_().m_188500_() - 0.5) * 4.0;
            double sz = from[1] + (this.m_217043_().m_188500_() - 0.5) * 4.0;
            Vec3 start = new Vec3(sx, level.m_5736_() - 1.5, sz);
            Vec3 aim = foe.m_20182_().m_82520_((this.m_217043_().m_188500_() - 0.5) * 2.5, 1.0, (this.m_217043_().m_188500_() - 0.5) * 2.5);
            this.blow(level, start, aim, BossRules.BUBBLE_SPEED * (0.7 + 0.15 * k));
        }
    }

    /** One bubble from {@code from} toward {@code to} at {@code speed}. */
    void blow(ServerLevel level, Vec3 from, Vec3 to, double speed) {
        KrakenBubble b = com.hexhaki.piece.PieceEntities.KRAKEN_BUBBLE.get().m_20615_(level);
        if (b == null) {
            return;
        }
        Vec3 v = to.m_82546_(from);
        v = v.m_82556_() < 1.0E-4 ? new Vec3(0.0, speed, 0.0) : v.m_82541_().m_82490_(speed);
        b.launch(this, from.f_82479_, from.f_82480_, from.f_82481_, v.f_82479_, v.f_82480_, v.f_82481_);
        level.m_7967_(b);
    }

    /** All eight beaten: it comes up in full near whoever beat them, its intro for everyone near, a roar. */
    void rise(ServerLevel level, ServerPlayer near) {
        if (near != null) {
            double[] at = this.seaNear(level, near.m_20185_(), near.m_20189_(), 16.0, 22.0, 8);
            if (at != null) {
                this.m_6034_(at[0], this.m_20186_(), at[1]);
                this.face(near.m_20182_(), 360.0F);
                this.f_19859_ = this.m_146908_();
            }
        }
        this.f_19804_.m_135381_(RISEN, 1);
        this.play("surface");
        this.intro(BossRules.KRAKEN, BossRules.KRAKEN_TITLE);
        this.sound(BossSounds.EMERGE, 4.0F, 0.45F);
        this.roar();
        level.m_8767_(ParticleTypes.f_123769_, this.m_20185_(), level.m_5736_() + 0.5, this.m_20189_(), 400, 10.0, 1.2, 10.0, 0.7);
        level.m_8767_(ParticleTypes.f_123795_, this.m_20185_(), level.m_5736_() - 1.0, this.m_20189_(), 300, 9.0, 1.5, 9.0, 0.4);
    }

    void roar() {
        this.sound(BossSounds.KRAKEN_ROAR, 4.0F, 1.0F);
        this.shake(1.6, 40, 96.0);
    }

    /** How many of its tentacles slam right now. */
    int slamming() {
        if (!(this.m_9236_() instanceof ServerLevel level)) {
            return 0;
        }
        int n = 0;
        for (UUID id : this.tentacles) {
            if (level.m_8791_(id) instanceof KrakenTentacle t && t.slammingNow()) {
                n++;
            }
        }
        return n;
    }

    /** One of its tentacles beaten: the next rises a little later. */
    void tentacleDown(KrakenTentacle t) {
        this.tentacles.remove(t.m_20148_());
        this.f_19804_.m_135381_(DOWN, Math.min(BossRules.TENTACLES, this.tentaclesDown() + 1));
        this.nextRise = this.f_19797_ + BossRules.NEXT_TENTACLE;
        this.shake(0.8, 16, 64.0);
    }

    ServerPlayer nearest(ServerLevel level, double reach) {
        ServerPlayer best = null;
        double bestD = reach * reach;
        for (ServerPlayer p : level.m_6907_()) {
            double d = p.m_20280_(this);
            if (!p.m_5833_() && !p.m_7500_() && d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    /** Its beak lands: whoever is just before it. */
    void beak(ServerLevel level) {
        Vec3 at = this.boneAt("beak", "beak_lunge", BEAK_AT);
        this.shake(1.0, 12, 40.0);
        level.m_8767_(ParticleTypes.f_123769_, at.f_82479_, Math.max(at.f_82480_, level.m_5736_() + 0.3), at.f_82481_, 120, 2.5, 0.6, 2.5, 0.5);
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && !p.m_7500_() && p.m_20182_().m_82554_(at) < 5.5) {
                p.m_6469_(this.m_269291_().m_269333_(this), BossRules.BEAK_DAMAGE);
            }
        }
    }

    /** All its arms slam the sea round it: everyone near hurt and thrown, ships' hulls cracked, screens shaken hard. */
    void arms(ServerLevel level) {
        this.sound(BossSounds.SLAM, 4.0F, 0.45F);
        this.shake(2.0, 30, 96.0);
        for (int k = 0; k < 16; k++) {
            double a = Math.PI * 2.0 * k / 16.0;
            double rr = BossRules.ARMS_RADIUS * 0.85;
            level.m_8767_(ParticleTypes.f_123769_, this.m_20185_() + Math.cos(a) * rr, level.m_5736_() + 0.4, this.m_20189_() + Math.sin(a) * rr,
                40, 1.5, 0.8, 1.5, 0.7);
        }
        level.m_8767_(ParticleTypes.f_123796_, this.m_20185_(), level.m_5736_() + 0.6, this.m_20189_(), 60, BossRules.ARMS_RADIUS * 0.6, 0.6,
            BossRules.ARMS_RADIUS * 0.6, 0.1);
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_() || p.m_20280_(this) > BossRules.ARMS_RADIUS * BossRules.ARMS_RADIUS) {
                continue;
            }
            p.m_6469_(this.m_269291_().m_269333_(this), BossRules.ARMS_DAMAGE);
            Vec3 away = p.m_20182_().m_82546_(this.m_20182_()).m_82541_();
            p.m_20256_(p.m_20184_().m_82520_(away.f_82479_ * 1.6, 0.8, away.f_82481_ * 1.6));
            p.f_19864_ = true;
        }
        for (FleetShip ship : Decks.ships(level)) {
            if (ship.m_6084_() && ship.owner != null
                && Math.hypot(ship.frame.x - this.m_20185_(), ship.frame.z - this.m_20189_()) < BossRules.ARMS_RADIUS + 8.0) {
                ship.damage((float) (ship.maxHealth * BossRules.ARMS_HULL), this, true);
            }
        }
    }

    /** Where its ink beam starts now (its beak) and where it is aimed (its mark), in the world; null while it does not pour. */
    public Vec3[] beam(float partial) {
        if (!"ink_beam".equals(this.clip())) {
            return null;
        }
        double t = this.clipSeconds(partial);
        if (t < BossMotion.INK_FROM || t > BossMotion.INK_TO + 0.15) {
            return null;
        }
        double[] beak = this.m_9236_().f_46443_ ? this.boneNow("beak", partial) : this.beakNow(t);
        double yaw = this.m_9236_().f_46443_ ? this.f_19859_ + RedDragon.wrap(this.m_146908_() - this.f_19859_) * partial : this.m_146908_();
        double[] w = new double[3];
        com.hexhaki.piece.beast.BeastBody.world(beak[0], beak[1] - 0.4, beak[2] - 1.2, yaw, 0.0, w);
        double x = this.f_19790_ + (this.m_20185_() - this.f_19790_) * partial;
        double y = this.f_19791_ + (this.m_20186_() - this.f_19791_) * partial;
        double z = this.f_19792_ + (this.m_20189_() - this.f_19792_) * partial;
        Vec3 from = new Vec3(x + w[0], y + w[1], z + w[2]);
        com.hexhaki.piece.boss.BossMotion.Life life = new com.hexhaki.piece.boss.BossMotion.Life();
        this.lifeNow(partial, life);
        double[] m = new double[3];
        com.hexhaki.piece.beast.BeastBody.world(life.markX, life.markY, life.markZ, yaw, 0.0, m);
        Vec3 aim = new Vec3(x + m[0], y + m[1], z + m[2]).m_82546_(from);
        if (aim.m_82556_() < 1.0E-4) {
            return null;
        }
        return new Vec3[] {from, from.m_82549_(aim.m_82541_().m_82490_(BossRules.INK_REACH))};
    }

    double[] beakNow(double t) {
        Vec3 at = this.boneAt("beak", "ink_beam", t);
        double[] m = new double[3];
        double a = Math.toRadians(180.0 - this.m_146908_());
        double dx = at.f_82479_ - this.m_20185_();
        double dz = at.f_82481_ - this.m_20189_();
        m[0] = dx * Math.cos(a) - dz * Math.sin(a);
        m[1] = at.f_82480_ - this.m_20186_();
        m[2] = dx * Math.sin(a) + dz * Math.cos(a);
        return m;
    }

    /** Its ink pours: whoever it sweeps over is hurt and blinded, its spray thrown up where it meets the sea. */
    void inkBeam(ServerLevel level) {
        if (this.f_19797_ % BossRules.INK_EVERY != 0) {
            return;
        }
        Vec3[] b = this.beam(0.0F);
        if (b == null) {
            return;
        }
        Vec3 from = b[0];
        Vec3 way = b[1].m_82546_(from);
        double length = way.m_82553_();
        Vec3 u = way.m_82490_(1.0 / length);
        // where it meets the sea, a spray of ink and water
        if (u.f_82480_ < -0.02) {
            double s = (from.f_82480_ - level.m_5736_()) / -u.f_82480_;
            if (s > 0.0 && s < length) {
                Vec3 sea = from.m_82549_(u.m_82490_(s));
                level.m_8767_(ParticleTypes.f_123755_, sea.f_82479_, level.m_5736_() + 0.3, sea.f_82481_, 6, 1.0, 0.2, 1.0, 0.02);
                level.m_8767_(ParticleTypes.f_123769_, sea.f_82479_, level.m_5736_() + 0.3, sea.f_82481_, 20, 1.2, 0.3, 1.2, 0.4);
                length = s;
            }
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_()) {
                continue;
            }
            Vec3 c = p.m_20182_().m_82520_(0.0, 0.9, 0.0).m_82546_(from);
            double along = c.m_82526_(u);
            if (along < 0.0 || along > length) {
                continue;
            }
            if (c.m_82546_(u.m_82490_(along)).m_82553_() < BossRules.INK_WIDTH) {
                p.m_6469_(this.m_269291_().m_269333_(this), BossRules.INK_DAMAGE);
                p.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19610_, BossRules.INK_BLIND, 0, false, true));
                p.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_, 40, 1, false, true));
            }
        }
    }

    /** One shot of its bubble volley: two bubbles from its beak at {@code foe}, spread. */
    void volley(ServerLevel level, ServerPlayer foe, int shot) {
        Vec3 beak = this.boneAt("beak", "bubble_volley", BossMotion.VOLLEY[Math.min(shot, BossMotion.VOLLEY.length - 1)]);
        this.sound(BossSounds.VOLLEY, 3.0F, 0.55F + shot * 0.08F);
        Vec3 aim = foe == null ? beak.m_82549_(new Vec3(-Math.sin(Math.toRadians(this.m_146908_())), 0.0, Math.cos(Math.toRadians(this.m_146908_()))).m_82490_(20.0))
            : foe.m_20182_().m_82520_(0.0, 1.0, 0.0);
        for (int k = 0; k < 2; k++) {
            Vec3 side = new Vec3((this.m_217043_().m_188500_() - 0.5) * 5.0, (this.m_217043_().m_188500_() - 0.3) * 2.0,
                (this.m_217043_().m_188500_() - 0.5) * 5.0);
            this.blow(level, beak, aim.m_82549_(side), BossRules.BUBBLE_SPEED * (0.9 + 0.2 * k));
        }
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (!this.risen() || "surface".equals(this.clip())) {
            return false; // under the sea while its tentacles fight; then the moment it rises
        }
        return super.m_6469_(source, amount);
    }

    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        this.play("defeat");
        this.roar();
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BossServer.fallen(level, this);
        }
    }

    /** Beaten, it plays its defeat out and sinks, then is gone. */
    @Override
    protected void m_6153_() {
        this.f_20919_++;
        if (!this.m_9236_().f_46443_ && this.f_20919_ >= (int) Math.ceil(this.pose.length("defeat") * 20.0) + 10 && !this.m_213877_()) {
            this.m_146870_();
        }
    }

    /** No one near a long while: it and its tentacles sink away. */
    void leave(ServerLevel level) {
        for (UUID id : this.tentacles) {
            if (level.m_8791_(id) instanceof KrakenTentacle t) {
                t.m_146870_();
            }
        }
        com.hexhaki.piece.server.BossServer.gone(level, this);
        this.m_146870_();
    }

    @Override
    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        tag.m_128379_("Risen", this.risen());
        tag.m_128405_("ToRise", this.toRise);
        tag.m_128405_("Down", this.tentaclesDown());
        tag.m_128347_("Toughness", this.toughness);
        List<String> ids = new ArrayList<>();
        this.tentacles.forEach(id -> ids.add(id.toString()));
        tag.m_128359_("Tentacles", String.join(",", ids));
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.f_19804_.m_135381_(RISEN, tag.m_128471_("Risen") ? 1 : 0);
        this.f_19804_.m_135381_(DOWN, tag.m_128451_("Down"));
        this.toRise = tag.m_128451_("ToRise");
        this.toughness = Math.max(1.0, tag.m_128459_("Toughness"));
        this.tentacles.clear();
        for (String s : tag.m_128461_("Tentacles").split(",")) {
            UUID id = com.hexhaki.piece.server.WorldEvents.uuid(s);
            if (id != null) {
                this.tentacles.add(id);
            }
        }
        if (this.risen()) {
            this.play("exposed_idle");
        } else {
            this.holdEnd("dive");
        }
    }
}
