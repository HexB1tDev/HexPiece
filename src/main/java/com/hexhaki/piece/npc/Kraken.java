package com.hexhaki.piece.npc;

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
 * the sea's surface. Hidden under it (its dive held), untouchable, while its eight tentacles (npc/KrakenTentacle) rise round it one by
 * one and fight; all eight beaten, it surfaces in full (its intro for everyone near: the letterbox, "LEGENDARY", "KRAKEN"; it strikes
 * nothing while it plays), roars, and fights: its beak lunging at whoever is before it, all its arms slamming the sea round it (ships'
 * hulls cracked), screens shaken. Beaten, it plays its defeat and sinks; server/BossServer drops its mythical chest and pays everyone
 * who hurt it.
 */
public final class Kraken extends LegendBoss {
    static final String[] CLIPS = {"dive", "surface", "exposed_idle", "beak_lunge", "all_arm_slam", "defeat"};
    /** Where its beak lands, and its arms slam (seconds into their clips). */
    public static final double BEAK_AT = 1.0;
    public static final double ARMS_AT = 1.5;
    static final EntityDataAccessor<Integer> RISEN = SynchedEntityData.m_135353_(Kraken.class, EntityDataSerializers.f_135028_);

    /** Its tentacles (alive), how many are yet to rise, and the toughness it came up with. */
    final List<UUID> tentacles = new ArrayList<>();
    int toRise = BossRules.TENTACLES;
    double toughness = 1.0;
    private int nextAttack;
    private int nextRoar;
    private boolean struck;
    private int alone;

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
    }

    @Override
    protected String[] clips() {
        return CLIPS;
    }

    @Override
    public String bossId() {
        return "kraken";
    }

    /** Whether it has risen in full (its own bar on the HUD). */
    public boolean risen() {
        return this.f_19804_.m_135370_(RISEN) != 0;
    }

    /** Come up at the sea's surface, as tough as {@code toughness}; hidden, its tentacles to rise. */
    public void setup(double toughness) {
        this.toughness = toughness;
        this.health(BossRules.KRAKEN_HEALTH * toughness);
        this.holdEnd("dive");
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20256_(Vec3.f_82478_);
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
        String clip = this.clip();
        if ("surface".equals(clip)) {
            if (this.clipDone()) {
                this.play("exposed_idle");
                this.nextAttack = this.f_19797_ + 40;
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
        if (this.quiet()) {
            return;
        }
        if (this.f_19797_ >= this.nextRoar) {
            this.roar();
            this.nextRoar = this.f_19797_ + 300 + this.m_217043_().m_188503_(200);
        }
        if (this.f_19797_ < this.nextAttack) {
            return;
        }
        ServerPlayer near = this.nearest(level, BossRules.ARMS_RADIUS + 10.0);
        if (near == null) {
            this.nextAttack = this.f_19797_ + 20;
            return;
        }
        double yaw = Math.toDegrees(Math.atan2(-(near.m_20185_() - this.m_20185_()), near.m_20189_() - this.m_20189_()));
        this.m_146922_((float) yaw);
        this.f_20883_ = (float) yaw;
        this.f_20885_ = (float) yaw;
        this.struck = false;
        boolean close = near.m_20280_(this) < BossRules.BEAK_REACH * BossRules.BEAK_REACH * 2.5;
        this.play(close && this.m_217043_().m_188501_() < 0.6F ? "beak_lunge" : "all_arm_slam");
        if ("beak_lunge".equals(this.clip())) {
            this.sound(BossSounds.BEAK, 3.0F, 0.6F);
        }
        this.nextAttack = this.f_19797_ + 70 + this.m_217043_().m_188503_(40);
    }

    /** Hidden: its tentacles rise one by one round it; all beaten (or gone), it surfaces. */
    void hidden(ServerLevel level) {
        if (this.toRise > 0 && this.f_19797_ % 8 == 0) {
            int i = BossRules.TENTACLES - this.toRise;
            double a = Math.PI * 2.0 * i / BossRules.TENTACLES + this.m_146908_() * Math.PI / 180.0;
            double x = this.m_20185_() + Math.cos(a) * BossRules.RING;
            double z = this.m_20189_() + Math.sin(a) * BossRules.RING;
            KrakenTentacle t = com.hexhaki.piece.PieceEntities.KRAKEN_TENTACLE.get().m_20615_(level);
            if (t != null) {
                t.m_7678_(x, level.m_5736_() - 0.6, z, (float) Math.toDegrees(a) + 90.0F, 0.0F);
                t.setup(this, i, this.toughness);
                level.m_7967_(t);
                this.tentacles.add(t.m_20148_());
                this.sound(BossSounds.EMERGE, 3.0F, 0.6F + i * 0.03F);
                this.shake(0.5, 10, 48.0);
            }
            this.toRise--;
            return;
        }
        if (this.toRise == 0 && this.f_19797_ % 20 == 0) {
            this.tentacles.removeIf(id -> !(level.m_8791_(id) instanceof KrakenTentacle t) || !t.m_6084_());
            if (this.tentacles.isEmpty()) {
                this.rise(level);
            }
        }
    }

    /** All eight beaten: it surfaces in full, its intro for everyone near, a roar. */
    void rise(ServerLevel level) {
        this.f_19804_.m_135381_(RISEN, 1);
        this.play("surface");
        this.intro(BossRules.KRAKEN, BossRules.KRAKEN_TITLE);
        this.sound(BossSounds.EMERGE, 4.0F, 0.45F);
        this.roar();
        level.m_8767_(ParticleTypes.f_123769_, this.m_20185_(), level.m_5736_() + 0.5, this.m_20189_(), 300, 9.0, 1.0, 9.0, 0.5);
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

    /** One of its tentacles beaten. */
    void tentacleDown(KrakenTentacle t) {
        this.tentacles.remove(t.m_20148_());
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
        level.m_8767_(ParticleTypes.f_123769_, this.m_20185_(), level.m_5736_() + 0.4, this.m_20189_(), 400, BossRules.ARMS_RADIUS * 0.6, 0.8,
            BossRules.ARMS_RADIUS * 0.6, 0.6);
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
        tag.m_128347_("Toughness", this.toughness);
        List<String> ids = new ArrayList<>();
        this.tentacles.forEach(id -> ids.add(id.toString()));
        tag.m_128359_("Tentacles", String.join(",", ids));
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.f_19804_.m_135381_(RISEN, tag.m_128471_("Risen") ? 1 : 0);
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
