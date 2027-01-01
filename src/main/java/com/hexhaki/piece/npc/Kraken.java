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

import com.hexhaki.piece.PieceSounds;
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
 * The Kraken: a rare, legendary boss of the open sea, fought through many health bars. It stays hidden (never drawn:
 * client/boss/BossRenderer; untouchable, nothing to aim at) while its tentacles (npc/KrakenTentacle) rise ONE AT A TIME out of the sea
 * near whoever fights it, the next a little after the last goes down, and bubbles (npc/KrakenBubble) rise out of the deep at them now
 * and then. All eight beaten, it comes up near them in full (its intro for everyone near; nothing struck while it plays), roars, and
 * fights with a final bar, always turning to its foe, its eyes on it: its beak lunging; all eight arms slamming the sea round it, or
 * one after another, front pair to rear pair (ripple_slam), each striking all along itself (ships' hulls cracked); its ink thrown up
 * high over its foe to pour down slowly out of the sky as a column (boss/KrakenInk: there is time to get out from under it); volleys
 * of bubbles; a roar now and then. 6.6.0: the Kraken v3 model and clips (Bosses-Rework.zip), its arms 28 blocks long. Beaten, it plays
 * its defeat and sinks; server/BossServer drops its mythical chest and pays everyone who hurt it.
 */
public final class Kraken extends LegendBoss implements com.hexhaki.piece.haki.Strike.Thrower {
    static final String[] CLIPS = {"dive", "surface", "exposed_idle", "beak_lunge", "all_arm_slam", "ripple_slam", "defeat", "ink_beam",
        "bubble_volley", "roar"};
    /** Where its beak snaps shut, and its arms' tips meet the sea (seconds into their clips: its pack's own moments). */
    public static final double BEAK_AT = 1.05;
    public static final double ARMS_AT = 1.62;
    static final EntityDataAccessor<Integer> RISEN = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> DOWN = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);
    /** Its ink column (boss/KrakenInk): its spot (eighths of a block; {@link #NO_INK}: none) and the game tick its jet left its beak. */
    static final EntityDataAccessor<Integer> INK_X = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> INK_Z = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> INK_AT = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);
    static final int NO_INK = Integer.MIN_VALUE;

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
    /** Its ripple slam: how many of its arms have struck; whoever and whichever ship a blow has struck already. */
    private int rippled;
    private final java.util.Set<UUID> hit = new java.util.HashSet<>();
    private final java.util.Set<Integer> shipsHit = new java.util.HashSet<>();

    public Kraken(EntityType<? extends Kraken> type, Level level) {
        super(type, level, "kraken");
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
        this.f_19804_.m_135372_(RISEN, 0);
        this.f_19804_.m_135372_(DOWN, 0);
        this.f_19804_.m_135372_(INK_X, NO_INK);
        this.f_19804_.m_135372_(INK_Z, 0);
        this.f_19804_.m_135372_(INK_AT, 0);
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
        this.inkPours(level);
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
        if ("ripple_slam".equals(clip)) {
            double t = this.clipSeconds(0.0F);
            while (this.rippled < BossMotion.RIPPLE_AT.length && t >= BossMotion.RIPPLE_AT[this.rippled]) {
                this.ripple(level, this.rippled);
                this.rippled++;
            }
            if (this.clipDone()) {
                this.play("exposed_idle");
            }
            return;
        }
        if (beam) {
            if (!this.struck && this.clipSeconds(0.0F) >= BossMotion.INK_FROM) {
                this.struck = true;
                this.throwInk(level, foe);
            }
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
        this.rippled = 0;
        this.hit.clear();
        this.shipsHit.clear();
        double d = Math.sqrt(foe.m_20280_(this));
        float r = this.m_217043_().m_188501_();
        String next;
        if (d < BossRules.BEAK_REACH * 1.6) {
            next = r < 0.35 ? "beak_lunge" : r < 0.6 ? "all_arm_slam" : r < 0.8 ? "ripple_slam" : "ink_beam";
        } else if (d < BossRules.ARMS_RADIUS + 2.0) {
            next = r < 0.3 ? "all_arm_slam" : r < 0.6 ? "ripple_slam" : r < 0.8 ? "ink_beam" : "bubble_volley";
        } else {
            next = r < 0.5 ? "ink_beam" : "bubble_volley";
        }
        if ("ink_beam".equals(next) && this.inkAge(0.0F) >= 0.0) {
            next = d < BossRules.ARMS_RADIUS + 2.0 ? "ripple_slam" : "bubble_volley"; // one column at a time
        }
        this.play(next);
        switch (next) {
            case "beak_lunge" -> this.sound(BossSounds.BEAK, 3.0F, 0.6F);
            case "ink_beam" -> this.sound(BossSounds.INK, 4.0F, 0.5F);
            case "bubble_volley" -> this.sound(BossSounds.VOLLEY, 3.0F, 0.6F);
            default -> {
            }
        }
        this.nextAttack = this.f_19797_ + (int) Math.ceil(this.pose.length(next) * 20.0) + this.rest(25 + this.m_217043_().m_188503_(35));
    }

    @Override
    public boolean after(net.minecraft.world.entity.LivingEntity who) {
        return !this.quiet();
    }

    /** The blow of the clip it plays (Visual Haki sees it coming). */
    @Override
    public com.hexhaki.piece.haki.Strike next(net.minecraft.world.entity.LivingEntity at, long now, double closing) {
        double t = this.clipSeconds(0.0F);
        return switch (this.clip()) {
            case "beak_lunge" -> this.struck ? null : coming(now, BEAK_AT - t, BossRules.BEAK_REACH, false);
            case "all_arm_slam" -> this.struck ? null : coming(now, ARMS_AT - t, BossRules.ARMS_RADIUS, false);
            case "ripple_slam" -> this.rippled >= BossMotion.RIPPLE_AT.length ? null
                : coming(now, BossMotion.RIPPLE_AT[this.rippled] - t, BossRules.ARMS_RADIUS, false);
            case "ink_beam" -> this.struck ? null : coming(now, BossMotion.INK_FROM - t, BossRules.KRAKEN_SIGHT, true);
            case "bubble_volley" -> this.shot >= BossMotion.VOLLEY.length ? null
                : coming(now, BossMotion.VOLLEY[this.shot] - t, BossRules.KRAKEN_SIGHT, true);
            default -> null;
        };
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
        this.intro(BossRules.KRAKEN, com.hexhaki.piece.legend.Dread.title(this.dread(), BossRules.KRAKEN_TITLE));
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

    /** Its beak snaps shut: whoever is just before it. */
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

    /**
     * All eight arms slam the sea round it at once (its pack's all_arm_slam: their tips meet the sea about 34 blocks out): each strikes
     * all along itself, the sea thrown up along every one, screens shaken hard.
     */
    void arms(ServerLevel level) {
        this.sound(BossSounds.SLAM, 4.0F, 0.45F);
        this.shake(2.0, 30, 96.0);
        level.m_8767_(ParticleTypes.f_123796_, this.m_20185_(), level.m_5736_() + 0.6, this.m_20189_(), 60, 6.0, 0.6, 6.0, 0.1);
        for (int arm = 1; arm <= 8; arm++) {
            Vec3[] limb = this.bonesAt("all_arm_slam", ARMS_AT, com.hexhaki.piece.boss.Limb.arm(arm));
            this.limbSplash(level, limb, 30);
            this.limbStrikes(level, limb, BossRules.ARMS_DAMAGE, BossRules.ARMS_HULL, null, this.hit, this.shipsHit);
        }
    }

    /**
     * One arm of its ripple slam ({@code k}: its place in BossMotion.RIPPLE_ORDER) meets the sea at its moment: it strikes all along
     * itself, the sea thrown up along it, a lesser shake each time. Whoever one arm struck can be struck again by another.
     */
    void ripple(ServerLevel level, int k) {
        int arm = BossMotion.RIPPLE_ORDER[k];
        Vec3[] limb = this.bonesAt("ripple_slam", BossMotion.RIPPLE_AT[k], com.hexhaki.piece.boss.Limb.arm(arm));
        Vec3 tip = limb[limb.length - 1];
        PieceSounds.playAt(this, tip.f_82479_, level.m_5736_(), tip.f_82481_, BossSounds.SLAM, 3.0F, 0.5F + k * 0.04F);
        this.shake(0.8, 10, 80.0);
        this.limbSplash(level, limb, 24);
        this.hit.clear();
        this.limbStrikes(level, limb, BossRules.RIPPLE_DAMAGE, BossRules.RIPPLE_HULL, null, this.hit, this.shipsHit);
        this.shipsHit.clear();
    }

    // ------------------------------------------------------------------------------------------------------------ its ink

    /**
     * Its jet leaves its beak (its pack's ink_beam, BossMotion.INK_FROM): the spot its foe stands on now (or the sea ahead of it, with
     * no foe) is where its column will pour (boss/KrakenInk), never following anyone after.
     */
    void throwInk(ServerLevel level, ServerPlayer foe) {
        double x;
        double z;
        if (foe != null) {
            x = foe.m_20185_();
            z = foe.m_20189_();
        } else {
            double yaw = Math.toRadians(this.m_146908_());
            x = this.m_20185_() - Math.sin(yaw) * 24.0;
            z = this.m_20189_() + Math.cos(yaw) * 24.0;
        }
        this.f_19804_.m_135381_(INK_X, (int) Math.round(x * 8.0));
        this.f_19804_.m_135381_(INK_Z, (int) Math.round(z * 8.0));
        this.f_19804_.m_135381_(INK_AT, (int) level.m_46467_());
        PieceSounds.playAt(this, x, level.m_5736_() + com.hexhaki.piece.boss.KrakenInk.HIGH * 0.5, z, BossSounds.INK, 4.0F, 0.45F);
    }

    /** Its column's spot (x, z in the world), or null when it has none. */
    public double[] inkSpot() {
        int x = this.f_19804_.m_135370_(INK_X);
        return x == NO_INK ? null : new double[] {x / 8.0, this.f_19804_.m_135370_(INK_Z) / 8.0};
    }

    /** How long since its jet left its beak (ticks, {@code partial} into this one), or -1 with no column. */
    public double inkAge(float partial) {
        if (this.f_19804_.m_135370_(INK_X) == NO_INK) {
            return -1.0;
        }
        double age = (int) this.m_9236_().m_46467_() - this.f_19804_.m_135370_(INK_AT) + partial;
        return com.hexhaki.piece.boss.KrakenInk.alive(age) ? age : -1.0;
    }

    /**
     * Its column, each tick: whoever is under it from its front up to its cloud is hurt and blinded (every BossRules.INK_EVERY ticks),
     * a ship it pours on loses a share of her hull, ink drips from its front as it falls, and once on the sea it throws up ink and
     * water round its foot. Done, it is gone.
     */
    void inkPours(ServerLevel level) {
        double[] spot = this.inkSpot();
        if (spot == null) {
            return;
        }
        double age = this.inkAge(0.0F);
        if (age < 0.0) {
            this.f_19804_.m_135381_(INK_X, NO_INK);
            return;
        }
        double sea = level.m_5736_();
        double top = sea + com.hexhaki.piece.boss.KrakenInk.top(age);
        double bottom = sea + com.hexhaki.piece.boss.KrakenInk.bottom(age);
        double r = com.hexhaki.piece.boss.KrakenInk.RADIUS;
        boolean pours = com.hexhaki.piece.boss.KrakenInk.pours(age);
        int now = (int) age;
        if (now == com.hexhaki.piece.boss.KrakenInk.down()) {
            PieceSounds.playAt(this, spot[0], sea, spot[1], BossSounds.SLAM, 3.0F, 0.4F);
            com.hexhaki.piece.server.BossServer.shake(level, spot[0], sea, spot[1], 0.6, 12, 32.0);
        }
        if (pours && now % 2 == 0) {
            if (com.hexhaki.piece.boss.KrakenInk.onSea(age)) {
                level.m_8767_(ParticleTypes.f_123755_, spot[0], sea + 0.4, spot[1], 10, r * 0.8, 0.3, r * 0.8, 0.08);
                level.m_8767_(ParticleTypes.f_123769_, spot[0], sea + 0.4, spot[1], 24, r * 0.9, 0.4, r * 0.9, 0.5);
            } else {
                level.m_8767_(ParticleTypes.f_123755_, spot[0], bottom - 0.6, spot[1], 4, r * 0.4, 0.4, r * 0.4, 0.02);
            }
        }
        if (!pours) {
            return;
        }
        if (now % BossRules.INK_EVERY == 0) {
            for (ServerPlayer p : level.m_6907_()) {
                if (p.m_5833_() || p.m_7500_()) {
                    continue;
                }
                double off = Math.hypot(p.m_20185_() - spot[0], p.m_20189_() - spot[1]);
                if (com.hexhaki.piece.boss.KrakenInk.hits(age, p.m_20186_() + p.m_20206_() * 0.5 - sea, off, p.m_20205_() * 0.5)) {
                    p.m_6469_(this.m_269291_().m_269333_(this), BossRules.INK_DAMAGE);
                    p.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19610_, BossRules.INK_BLIND, 0, false, true));
                    p.m_7292_(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.f_19597_, 40, 1, false, true));
                }
            }
        }
        if (now % BossRules.INK_HULL_EVERY == 0) {
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.m_6084_() && ship.owner != null && ship.metBy(spot[0], top, spot[1], spot[0], bottom, spot[1], r)) {
                    ship.damage((float) (ship.maxHealth * BossRules.INK_HULL), this, true);
                }
            }
        }
    }

    /** One shot of its bubble volley: two bubbles from its ink socket at {@code foe}, spread. */
    void volley(ServerLevel level, ServerPlayer foe, int shot) {
        Vec3 mouth = this.boneAt("ink_socket", "bubble_volley", BossMotion.VOLLEY[Math.min(shot, BossMotion.VOLLEY.length - 1)]);
        this.sound(BossSounds.VOLLEY, 3.0F, 0.55F + shot * 0.08F);
        Vec3 aim = foe == null ? mouth.m_82549_(new Vec3(-Math.sin(Math.toRadians(this.m_146908_())), 0.0, Math.cos(Math.toRadians(this.m_146908_()))).m_82490_(20.0))
            : foe.m_20182_().m_82520_(0.0, 1.0, 0.0);
        for (int k = 0; k < 2; k++) {
            Vec3 side = new Vec3((this.m_217043_().m_188500_() - 0.5) * 5.0, (this.m_217043_().m_188500_() - 0.3) * 2.0,
                (this.m_217043_().m_188500_() - 0.5) * 5.0);
            this.blow(level, mouth, aim.m_82549_(side), BossRules.BUBBLE_SPEED * (0.9 + 0.2 * k));
        }
    }

    /** 6.6.0: its arms reach some 35 blocks round it and rise 27 over it: never culled while any of them is in view. */
    @Override
    public net.minecraft.world.phys.AABB m_6921_() {
        return super.m_6921_().m_82400_(36.0);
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
