package com.hexhaki.piece.npc;

import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Pyrrhax, the Crimson Tyrant: the Red Dragon (the owner, 2026-12-10: "another legendary creature that spawns on the islands. Only on
 * islands ... Breath of fire, Bite, Flies and breaths fire, Bite, Wing slap, Jumps away if the enemy gets too close"): the owner's
 * red_dragon model on an island's ground. Met, its intro for everyone near (the letterbox, "LEGENDARY", "PYRRHAX"; it strikes nothing
 * while it plays) and a roar; then it walks at its foe and bites (its jaws close at {@link #BITE_AT}), breathes fire in a cone (its
 * flame, the owner's red_dragon_flame, from its jaws while they are open: {@link #BREATH_FROM} to {@link #BREATH_TO}), sweeps whoever
 * is at its side with its wings (a slap of its own: its pack has no clip for it), leaps back from anyone too close, and takes off to
 * circle and breathe fire from above before it glides down again. Beaten, it falls; server/BossServer drops its mythical chest.
 * <p>5.6.7 (the owner: "the neck should angle down to bite the player, the body should react more ... I cannot see his fire breath
 * ... if the dragon ever falls in water he is meant to fly to land instantly"): its neck reaches for its foe (boss/BossMotion: down to
 * the ground to bite, its jaws closing where its foe is; its fire socket aimed at whoever it burns; its head following its foe all the
 * while), it breathes, sways its tail, flinches when hurt and roars with its wings raised; its fire is drawn wherever it pours
 * (client/dragon/UoFx), its blows land where its reaching body puts them; in the water it takes wing at once for the nearest dry land.
 */
public final class RedDragon extends LegendBoss {
    static final String[] CLIPS = {"ground_idle", "walk", "fly", "glide", "bite", "fire_breath"};
    public static final double BITE_AT = 0.75;
    public static final double BREATH_FROM = 1.1;
    public static final double BREATH_TO = 3.0;
    /** The breath from the air: how long its flame pours (ticks). */
    public static final int AIR_BREATH = 38;
    /** When its flame began pouring from the air (its own age; the renderer draws it), and the wing slap's blow (ticks in). */
    static final EntityDataAccessor<Integer> FLAME_START = SynchedEntityData.m_135353_(RedDragon.class, EntityDataSerializers.f_135028_);
    static final int SLAP_HIT = 9;

    static final int GROUND = 0;
    static final int AIR = 1;
    static final int LEAP = 2;
    private int mode = GROUND;
    private int modeAt;
    private boolean met;
    private boolean struck;
    private int nextMove;
    private int nextSlap;
    private int nextLeap;
    private int slapAt = -1000;
    private double circle;
    private int alone;
    private int stuck;
    private double lastDistance = Double.MAX_VALUE;
    /** Dry land it makes for (out of the water), or null. */
    private net.minecraft.core.BlockPos land;
    private int nextRoar;
    /** 5.6.7: when a client last saw one breathe fire (client/dragon/UoFx draws its fire then). */
    public static volatile long clientBreathAt;

    public RedDragon(EntityType<? extends RedDragon> type, Level level) {
        super(type, level, "red_dragon");
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, BossRules.REAL_MOST)
            .m_22268_(Attributes.f_22279_, 0.25)
            .m_22268_(Attributes.f_22278_, 1.0)
            .m_22268_(Attributes.f_22277_, 64.0)
            .m_22268_(Attributes.f_22284_, 12.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(FLAME_START, -1000);
    }

    @Override
    protected String[] clips() {
        return CLIPS;
    }

    @Override
    public String bossId() {
        return "dragon";
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        if (this.m_9236_().f_46443_ && this.breath(0.0F) != null) {
            clientBreathAt = System.currentTimeMillis();
        }
    }

    /** As tough as {@code toughness}, standing. */
    public void setup(double toughness) {
        this.health(BossRules.DRAGON_HEALTH * toughness);
        this.play("ground_idle");
    }

    /**
     * Its breath as the dragon fruit's fire draws it (dragon/UoFire.breath, client/dragon/UoFx): {ticks since it began pouring, ticks
     * since it stopped (-1 while it pours), 1 from the air}, or null when none is pouring nor still flying out.
     */
    public double[] breath(float partial) {
        double tail = com.hexhaki.piece.dragon.UoFire.BREATH_LIFE + 2.0;
        if ("fire_breath".equals(this.clip())) {
            double t = (this.clipSeconds(partial) - BREATH_FROM) * 20.0;
            double length = (BREATH_TO - BREATH_FROM) * 20.0;
            if (t >= 0.0 && t <= length + tail) {
                return new double[] {t, t > length ? t - length : -1.0, 0.0};
            }
            return null;
        }
        double air = this.f_19797_ - this.f_19804_.m_135370_(FLAME_START) + partial;
        if (air >= 0.0 && air <= AIR_BREATH + tail) {
            return new double[] {air, air > AIR_BREATH ? air - AIR_BREATH : -1.0, 1.0};
        }
        return null;
    }

    /** Seconds its flame has poured: its fire breath's own time (on the ground), or from the air; negative: none. */
    public double flameSeconds(float partial) {
        if ("fire_breath".equals(this.clip())) {
            double t = this.clipSeconds(partial);
            return t >= BREATH_FROM && t <= BREATH_TO ? t - BREATH_FROM : -1.0;
        }
        double air = (this.f_19797_ - this.f_19804_.m_135370_(FLAME_START) + partial) / 20.0;
        return air >= 0.0 && air <= AIR_BREATH / 20.0 ? air : -1.0;
    }

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.m_6084_()) {
            return;
        }
        ServerPlayer foe = this.foe(level);
        this.alone = foe == null ? this.alone + 1 : 0;
        if (this.alone > 2400) {
            com.hexhaki.piece.server.BossServer.gone(level, this);
            this.m_146870_();
            return;
        }
        this.aim(foe);
        if (!this.met && foe != null) {
            this.met = true;
            this.intro(BossRules.DRAGON, BossRules.DRAGON_TITLE);
            this.roar();
        }
        if (this.m_20069_() && this.mode != AIR && !"bite".equals(this.clip())) {
            this.outOfWater(level);
        }
        this.breathing(level);
        if (this.f_19797_ - this.slapAt == SLAP_HIT) {
            this.slapLands(level);
        }
        String clip = this.clip();
        if ("bite".equals(clip)) {
            if (!this.struck && this.clipSeconds(0.0F) >= BITE_AT) {
                this.struck = true;
                this.biteLands(level);
            }
            if (this.clipDone()) {
                this.play("ground_idle");
            }
            return;
        }
        if ("fire_breath".equals(clip)) {
            if (foe != null) {
                this.face(foe.m_20182_(), 4.0F);
            }
            if (this.clipDone()) {
                this.play("ground_idle");
            }
            return;
        }
        if (this.quiet()) {
            this.m_20256_(new Vec3(0.0, this.m_20184_().f_82480_, 0.0));
            return;
        }
        switch (this.mode) {
            case AIR -> this.air(level, foe);
            case LEAP -> {
                if (this.f_19797_ - this.modeAt > 8 && this.m_20096_()) {
                    this.mode = GROUND;
                    this.play("ground_idle");
                }
            }
            default -> this.ground(level, foe);
        }
    }

    ServerPlayer foe(ServerLevel level) {
        ServerPlayer best = null;
        double bestD = 48.0 * 48.0;
        for (ServerPlayer p : level.m_6907_()) {
            double d = p.m_20280_(this);
            if (!p.m_5833_() && !p.m_7500_() && d < bestD) {
                bestD = d;
                best = p;
            }
        }
        return best;
    }

    /**
     * Where its fire goes: its mark on its foe while it breathes (5.6.8: its body moved by the owner's clips alone; only its flame is
     * turned from its fire socket toward its foe, client/dragon/UoFx and {@link #breathing}).
     */
    void aim(ServerPlayer foe) {
        if (foe == null || !"fire_breath".equals(this.clip())) {
            this.aimAt(foe == null ? null : foe.m_20182_().m_82520_(0.0, 0.6, 0.0), 0.0, 0.3);
            return;
        }
        this.aimAt(foe.m_20182_().m_82520_(0.0, 0.6, 0.0), 1.0, 0.22);
    }

    /** How far ahead of its middle its jaws close in its bite clip (blocks, level; found once). */
    private double biteAhead = -1.0;

    double biteAhead() {
        if (this.biteAhead < 0.0) {
            Vec3 jaw = this.boneAt("jaw", "bite", BITE_AT);
            this.biteAhead = Math.hypot(jaw.f_82479_ - this.m_20185_(), jaw.f_82481_ - this.m_20189_());
        }
        return this.biteAhead;
    }

    /** In the water: it thrashes up and takes wing at once for the nearest dry land. */
    void outOfWater(ServerLevel level) {
        this.land = this.dryLand(level);
        this.mode = AIR;
        this.modeAt = this.f_19797_;
        this.play("fly");
        this.m_20256_(new Vec3(this.m_20184_().f_82479_ * 0.5, 1.1, this.m_20184_().f_82481_ * 0.5));
        this.f_19864_ = true;
        this.sound(BossSounds.WATER, 4.0F, 0.6F);
        this.sound(BossSounds.WINGS, 4.0F, 0.7F);
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123769_, this.m_20185_(), this.m_20186_() + 1.0, this.m_20189_(), 260, 4.0, 1.0,
            4.0, 0.8);
        this.shake(0.8, 14, 48.0);
    }

    /** The nearest dry ground (the top of it) within 96 blocks, or null. */
    net.minecraft.core.BlockPos dryLand(ServerLevel level) {
        for (int r = 8; r <= 96; r += 8) {
            for (int k = 0; k < 16; k++) {
                double a = Math.PI * 2.0 * k / 16.0;
                int x = (int) Math.floor(this.m_20185_() + Math.cos(a) * r);
                int z = (int) Math.floor(this.m_20189_() + Math.sin(a) * r);
                if (!level.m_46749_(net.minecraft.core.BlockPos.m_274561_(x, level.m_5736_(), z))) {
                    continue;
                }
                int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y > level.m_5736_() && level.m_6425_(net.minecraft.core.BlockPos.m_274561_(x, y - 1, z)).m_76178_()) {
                    return net.minecraft.core.BlockPos.m_274561_(x, y, z);
                }
            }
        }
        return null;
    }

    /** Whether the ground under (x, z) is dry. */
    boolean dryUnder(ServerLevel level, double x, double z) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        return y > level.m_5736_() && level.m_6425_(net.minecraft.core.BlockPos.m_274561_(bx, y - 1, bz)).m_76178_();
    }

    public static double wrap(double degrees) {
        double d = degrees % 360.0;
        return d >= 180.0 ? d - 360.0 : d < -180.0 ? d + 360.0 : d;
    }

    void face(Vec3 at, float most) {
        float want = (float) Math.toDegrees(Math.atan2(-(at.f_82479_ - this.m_20185_()), at.f_82481_ - this.m_20189_()));
        float now = this.m_146908_();
        float turn = (float) wrap(want - now);
        float yaw = now + Math.max(-most, Math.min(most, turn));
        this.m_146922_(yaw);
        this.f_20883_ = yaw;
        this.f_20885_ = yaw;
    }

    /** On the ground: walk at its foe; bite, breathe, slap or leap by how near it is; take off now and then. */
    void ground(ServerLevel level, ServerPlayer foe) {
        this.m_20242_(false);
        if (foe == null) {
            if (!"ground_idle".equals(this.clip())) {
                this.play("ground_idle");
            }
            return;
        }
        double d = Math.sqrt(foe.m_20280_(this));
        this.face(foe.m_20182_(), 9.0F);
        // too close for its jaws (5.7.0: under its neck): it sweeps them off with its wings, or leaps back, then bites
        if (d < Math.max(BossRules.TOO_CLOSE + 3.0, this.biteAhead() - BossRules.BITE_SLACK) && this.f_19797_ >= this.nextLeap) {
            if (this.m_217043_().m_188501_() < 0.65F && this.f_19797_ >= this.nextSlap) {
                this.slap();
                this.slapAt = this.f_19797_;
                this.sound(BossSounds.WINGS, 3.0F, 0.9F);
                this.nextSlap = this.f_19797_ + 60;
            } else {
                Vec3 back = this.m_20182_().m_82546_(foe.m_20182_()).m_82541_();
                this.m_20256_(new Vec3(back.f_82479_ * 1.4, 0.9, back.f_82481_ * 1.4));
                this.f_19864_ = true;
                this.play("glide");
                this.sound(BossSounds.WINGS, 3.0F, 1.0F);
                this.mode = LEAP;
                this.modeAt = this.f_19797_;
            }
            this.nextLeap = this.f_19797_ + 70;
            this.nextMove = Math.min(this.nextMove, this.f_19797_ + 20);
            return;
        }
        if (this.f_19797_ >= this.nextRoar && this.f_19797_ >= this.nextMove && this.m_217043_().m_188501_() < 0.02F) {
            this.roar();
            this.nextRoar = this.f_19797_ + 500 + this.m_217043_().m_188503_(300);
            this.nextMove = this.f_19797_ + 60;
            return;
        }
        double rel = Math.abs(wrap(Math.toDegrees(Math.atan2(-(foe.m_20185_() - this.m_20185_()), foe.m_20189_() - this.m_20189_()))
            - this.m_146908_()));
        if (this.f_19797_ >= this.nextMove) {
            if (Math.abs(d - this.biteAhead()) <= BossRules.BITE_SLACK && rel < 30.0) {
                this.struck = false;
                this.play("bite");
                this.sound(BossSounds.BITE, 3.0F, 0.7F);
                this.nextMove = this.f_19797_ + 40;
                return;
            }
            if (d <= BossRules.BREATH_LENGTH && rel < 45.0 && this.m_217043_().m_188501_() < 0.55F) {
                this.play("fire_breath");
                this.nextMove = this.f_19797_ + 90;
                return;
            }
            // 5.7.0: it keeps to its feet (the owner: "not flying over and over"): up only for a foe far off, on the water or out of its
            // reach, or now and then after a while on the ground
            boolean sea = !this.dryUnder(level, foe.m_20185_(), foe.m_20189_());
            boolean rested = this.f_19797_ - this.modeAt > BossRules.GROUNDED;
            if (d > BossRules.BREATH_LENGTH + 10.0 || this.stuck > 100 || sea && d > this.biteAhead() + BossRules.BITE_SLACK
                || rested && this.m_217043_().m_188501_() < BossRules.TAKE_OFF) {
                this.takeOff(foe);
                return;
            }
            this.nextMove = this.f_19797_ + 20;
        }
        // it walks at its foe (never into the sea)
        if (d > this.biteAhead()) {
            double yaw = Math.toRadians(this.m_146908_());
            double ax = this.m_20185_() - Math.sin(yaw) * 6.0;
            double az = this.m_20189_() + Math.cos(yaw) * 6.0;
            if (!this.dryUnder(level, ax, az)) {
                if (!"ground_idle".equals(this.clip())) {
                    this.play("ground_idle");
                }
                this.stuck += 2;
                return;
            }
            if (!"walk".equals(this.clip())) {
                this.play("walk");
            }
            this.m_20256_(new Vec3(-Math.sin(yaw) * 0.22, this.m_20184_().f_82480_, Math.cos(yaw) * 0.22));
            this.stuck = d >= this.lastDistance - 0.02 ? this.stuck + 1 : 0;
            this.lastDistance = d;
            if (this.f_19862_ && this.m_20096_()) {
                this.m_20256_(this.m_20184_().m_82520_(0.0, 0.6, 0.0)); // a step up
            }
        } else if (!"ground_idle".equals(this.clip())) {
            this.play("ground_idle");
        }
    }

    void takeOff(ServerPlayer foe) {
        this.mode = AIR;
        this.modeAt = this.f_19797_;
        this.circle = Math.atan2(this.m_20189_() - foe.m_20189_(), this.m_20185_() - foe.m_20185_());
        this.play("fly");
        this.sound(BossSounds.WINGS, 4.0F, 0.7F);
        this.shake(0.6, 12, 40.0);
        this.stuck = 0;
    }

    /** In the air: it circles its foe high up, pouring fire down now and then, then glides back down onto dry ground (or makes for it). */
    void air(ServerLevel level, ServerPlayer foe) {
        this.m_20242_(true);
        int t = this.f_19797_ - this.modeAt;
        if (this.land == null && (foe == null || t > BossRules.FLY_TIME) && !this.dryUnder(level, this.m_20185_(), this.m_20189_())) {
            this.land = this.dryLand(level); // over the sea when it would come down: it makes for land
        }
        if (this.land != null) {
            Vec3 to = new Vec3(this.land.m_123341_() + 0.5, this.land.m_123342_() + 6.0, this.land.m_123343_() + 0.5);
            double far = Math.hypot(to.f_82479_ - this.m_20185_(), to.f_82481_ - this.m_20189_());
            if (far > 5.0) {
                if (!"fly".equals(this.clip())) {
                    this.play("fly");
                }
                Vec3 want = to.m_82546_(this.m_20182_());
                Vec3 v = this.m_20184_().m_82490_(0.85).m_82549_(want.m_82541_().m_82490_(0.12));
                double speed = v.m_82553_();
                this.m_20256_(speed > 0.95 ? v.m_82490_(0.95 / speed) : v);
                this.face(to, 8.0F);
                return;
            }
            this.land = null;
            this.modeAt = this.f_19797_ - BossRules.FLY_TIME - 1; // over it: down it glides
        }
        if (foe != null && t > BossRules.FLY_TIME && t < BossRules.FLY_TIME + BossRules.DIVE_TIME && this.dive(level, foe)) {
            return;
        }
        if (foe == null || t > BossRules.FLY_TIME) {
            if (!"glide".equals(this.clip())) {
                this.play("glide");
            }
            this.m_20242_(false);
            this.m_20256_(new Vec3(this.m_20184_().f_82479_ * 0.9, this.m_20184_().f_82480_ - 0.02, this.m_20184_().f_82481_ * 0.9));
            if (this.m_20096_()) {
                this.mode = GROUND;
                this.modeAt = this.f_19797_;
                this.play("ground_idle");
                this.shake(0.8, 12, 40.0);
                this.nextMove = this.f_19797_ + 20;
            }
            return;
        }
        this.circle += 0.045;
        double cx = foe.m_20185_() + Math.cos(this.circle) * BossRules.FLY_RADIUS;
        double cz = foe.m_20189_() + Math.sin(this.circle) * BossRules.FLY_RADIUS;
        int ground = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(cx), (int) Math.floor(cz));
        double cy = Math.max(ground, foe.m_20186_()) + BossRules.FLY_HEIGHT;
        Vec3 want = new Vec3(cx - this.m_20185_(), cy - this.m_20186_(), cz - this.m_20189_());
        Vec3 v = this.m_20184_().m_82490_(0.85).m_82549_(want.m_82490_(0.03));
        double speed = v.m_82553_();
        if (speed > 0.9) {
            v = v.m_82490_(0.9 / speed);
        }
        this.m_20256_(v);
        this.face(foe.m_20182_(), 6.0F);
        if (t > 40 && t % 70 == 0) {
            this.f_19804_.m_135381_(FLAME_START, this.f_19797_);
            this.sound(BossSounds.BREATH, 4.0F, 0.6F);
        }
    }

    /**
     * 5.7.0: its flight's end (the owner: "comes down, lowers its head and bites the player"): it dives at the ground in front of its foe,
     * its jaws' reach from them, lands with a quake facing them and bites at once. False when there is no dry ground there (it glides
     * down where it is).
     */
    boolean dive(ServerLevel level, ServerPlayer foe) {
        double ax = this.m_20185_() - foe.m_20185_();
        double az = this.m_20189_() - foe.m_20189_();
        double far = Math.hypot(ax, az);
        double ux = far < 1.0E-3 ? 1.0 : ax / far;
        double uz = far < 1.0E-3 ? 0.0 : az / far;
        double lx = foe.m_20185_() + ux * this.biteAhead();
        double lz = foe.m_20189_() + uz * this.biteAhead();
        if (!this.dryUnder(level, lx, lz)) {
            return false;
        }
        int ground = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(lx), (int) Math.floor(lz));
        if (this.m_20096_() || this.m_20186_() - ground < 0.6 && Math.hypot(lx - this.m_20185_(), lz - this.m_20189_()) < 3.0) {
            this.mode = GROUND;
            this.modeAt = this.f_19797_;
            this.m_20242_(false);
            this.m_20256_(Vec3.f_82478_);
            this.play("ground_idle");
            this.face(foe.m_20182_(), 180.0F);
            this.shake(1.2, 14, 48.0);
            this.sound(BossSounds.WINGS, 4.0F, 0.6F);
            if (this.m_217043_().m_188501_() < 0.5F) {
                this.sound(BossSounds.DRAGON_ROAR, 4.0F, 0.9F);
            }
            level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123796_, this.m_20185_(), ground + 0.2, this.m_20189_(), 60, 4.0, 0.3, 4.0,
                0.08);
            this.nextMove = this.f_19797_; // and it bites at once
            return true;
        }
        if (!"glide".equals(this.clip())) {
            this.play("glide");
        }
        this.m_20242_(true);
        Vec3 want = new Vec3(lx - this.m_20185_(), ground - this.m_20186_(), lz - this.m_20189_());
        Vec3 v = this.m_20184_().m_82490_(0.6).m_82549_(want.m_82541_().m_82490_(0.4));
        double speed = v.m_82553_();
        this.m_20256_(speed > BossRules.DIVE_SPEED ? v.m_82490_(BossRules.DIVE_SPEED / speed) : v);
        this.face(foe.m_20182_(), 10.0F);
        return true;
    }

    /** Its flame: whoever is in its cone burns. */
    void breathing(ServerLevel level) {
        double flame = this.flameSeconds(0.0F);
        if (flame < 0.0 || this.f_19797_ % BossRules.BREATH_EVERY != 0) {
            return;
        }
        if ("fire_breath".equals(this.clip()) && flame < 0.06) {
            this.sound(BossSounds.BREATH, 4.0F, 0.55F);
        }
        boolean air = !"fire_breath".equals(this.clip());
        String clip = air ? "fly" : "fire_breath";
        double at = air ? 0.0 : BREATH_FROM + flame;
        Vec3 mouth = this.boneAt("fire_socket", clip, at);
        // 5.6.8: from its fire socket where its clip holds its head, toward its foe (the flame drawn the same way: client/dragon/UoFx)
        Vec3 way = this.reach() > 0.0 ? this.markWorld(0.0F).m_82546_(mouth) : mouth.m_82546_(this.boneAt("head", clip, at));
        way = way.m_82556_() < 1.0E-6 ? new Vec3(-Math.sin(Math.toRadians(this.m_146908_())), 0.0, Math.cos(Math.toRadians(this.m_146908_())))
            : way.m_82541_();
        double cos = Math.cos(Math.toRadians(BossRules.BREATH_ANGLE * 0.75));
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_()) {
                continue;
            }
            Vec3 d = p.m_20182_().m_82520_(0.0, 0.9, 0.0).m_82546_(mouth);
            double l = d.m_82553_();
            boolean hit = air ? Math.hypot(d.f_82479_, d.f_82481_) < 7.0 && d.f_82480_ < 2.0 && d.f_82480_ > -BossRules.FLY_HEIGHT - 6.0
                : l < 2.0 || l < BossRules.BREATH_LENGTH && d.m_82526_(way) / l >= cos;
            if (hit) {
                p.m_6469_(this.m_269291_().m_269333_(this), BossRules.BREATH_DAMAGE);
                p.m_20254_(BossRules.BREATH_FIRE);
            }
        }
    }

    void biteLands(ServerLevel level) {
        Vec3 jaw = this.boneAt("jaw", "bite", BITE_AT);
        this.shake(1.0, 10, 32.0);
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123796_, jaw.f_82479_, jaw.f_82480_, jaw.f_82481_, 18, 1.0, 0.6, 1.0, 0.05);
        for (ServerPlayer p : level.m_6907_()) {
            // 5.6.8: its jaws close where its own clip puts them, over whoever stands under them (it is far taller than a man)
            double across = Math.hypot(p.m_20185_() - jaw.f_82479_, p.m_20189_() - jaw.f_82481_);
            if (!p.m_5833_() && !p.m_7500_() && across < BossRules.BITE_HIT && p.m_20186_() > jaw.f_82480_ - 7.0 && p.m_20186_() < jaw.f_82480_ + 1.0) {
                p.m_6469_(this.m_269291_().m_269333_(this), BossRules.BITE_DAMAGE);
            }
        }
    }

    void slapLands(ServerLevel level) {
        this.shake(1.0, 12, 32.0);
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_() || p.m_20280_(this) > (BossRules.SLAP_REACH + 3.0) * (BossRules.SLAP_REACH + 3.0)) {
                continue;
            }
            p.m_6469_(this.m_269291_().m_269333_(this), BossRules.SLAP_DAMAGE);
            Vec3 away = p.m_20182_().m_82546_(this.m_20182_()).m_82541_();
            p.m_20256_(p.m_20184_().m_82520_(away.f_82479_ * 2.0, 0.7, away.f_82481_ * 2.0));
            p.f_19864_ = true;
        }
    }

    void roar() {
        this.sound(BossSounds.DRAGON_ROAR, 4.0F, 1.0F);
        this.shake(1.4, 36, 96.0);
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        boolean hurt = super.m_6469_(source, amount);
        if (hurt && this.m_217043_().m_188501_() < 0.04F && this.mode == GROUND) {
            this.roar();
        }
        return hurt;
    }

    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        this.m_20242_(false);
        this.play("glide");
        this.roar();
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BossServer.fallen(level, this);
        }
    }

    /** Beaten, it falls on its side, then is gone. */
    @Override
    protected void m_6153_() {
        this.f_20919_++;
        if (!this.m_9236_().f_46443_ && this.f_20919_ >= 70 && !this.m_213877_()) {
            this.m_146870_();
        }
    }

    @Override
    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        tag.m_128379_("Met", this.met);
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.met = tag.m_128471_("Met");
        this.play("ground_idle");
    }
}
