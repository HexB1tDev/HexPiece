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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.boss.BossMotion;
import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.mera.MeraSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.MeraMoves;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Pyrrhax, the Crimson Tyrant: the Red Dragon of the islands, moved by its own GeckoLib clips alone (boss/BossPose, BossMotion).
 * <ul>
 * <li>Its entrance ({@link #enter}): however it comes (found on an island or called by /hp dragon), it flies in from far behind where it
 * lands, brakes, touches down by its foe with the ground quaking and roars, its whole flight in its spawn clip (the body anchored where
 * it lands, its box drawn round the flight), everyone near watching (the intro's letterbox, the view turned on it).</li>
 * <li>Its look: its neck and head turn to whoever is nearest, as far as its look_around turns them and never further.</li>
 * <li>On its feet: it walks at its foe and bites (its jaws close at {@link #BITE_AT}), breathes a cone of fire (from {@link #BREATH_FROM}
 * to {@link #BREATH_TO}), throws a single fireball at a foe beyond its breath, slams its forepaws so the ground quakes, swipes with a
 * claw at whatever living comes too near its forepaws, sweeps its tail at whoever is behind it, and leaps away from anyone under it.</li>
 * <li>Its charged fireball, its strongest move ({@link #charge}): it rears and gathers a fireball of the Mera Mera no Mi's fire in front
 * of its open jaws for ten seconds. Struck enough by anything a fighter throws or fires (a fighting style's projectile, cannon fire, a
 * fruit's move, an arrow, a bullet), the fireball bursts in its face and stuns it for five seconds; otherwise it is thrown at its foe
 * and bursts in a great explosion (npc/ChargedFireball is the fireball to strike).</li>
 * <li>In the air: it takes off, flies off to gain distance and either looses a volley of slow fireballs (each a step aside misses) or
 * sweeps its fire from the air, then glides down in front of its foe and bites; in the water it takes wing at once for dry land.</li>
 * </ul>
 * Beaten, it falls on its side; server/BossServer drops its mythical chest.
 */
public final class RedDragon extends LegendBoss implements com.hexhaki.piece.haki.Strike.Thrower {
    static final String[] CLIPS = BossMotion.PYRRHAX_CLIPS;
    static final String MODEL = "red_dragon";
    public static final double BITE_AT = 0.75;
    public static final double BREATH_FROM = 1.1;
    public static final double BREATH_TO = 3.0;
    /** The breath from the air: when it begins pouring in its air_fire_breath (seconds) and how long it pours (ticks). */
    public static final double AIR_BREATH_FROM = BossMotion.AIR_BREATH_FROM;
    public static final int AIR_BREATH = BossMotion.AIR_BREATH;
    /** When its flame began pouring from the air (its own age; the renderer draws it). */
    static final EntityDataAccessor<Integer> FLAME_START = SynchedEntityData.m_135353_(RedDragon.class, EntityDataSerializers.f_135028_);
    /** Its fireballs' ids (client/dragon/UoFx: S2CUoFx.PYRE), apart from the dragon fruit's own shots. */
    static final int SHOT_IDS = 0x40000000;
    /** Its charged fireball's ids (client/mera/MeraFx: a float carries the one a burst ends, so kept under 2^24). */
    static final int SUN_IDS = 0x00E00000;
    private static int shots;
    private static int suns;
    /** Its paw slam's spring (seconds into it): it leaves the ground. */
    public static final double SLAM_LEAVE = 0.75;

    static final int GROUND = 0;
    static final int AIR = 1;
    static final int LEAP = 2;
    static final int ENTER = 3;
    static final int SKY = 4;
    /** Its flight's steps: rising, away to gain distance, hovering, its volley, its breath. */
    static final int RISE = 0;
    static final int AWAY = 1;
    static final int HOVER = 2;
    static final int VOLLEY = 3;
    static final int BREATH = 4;
    private int mode = GROUND;
    private int step;
    private int modeAt;
    private int stepAt;
    private boolean met;
    private boolean struck;
    private int nextMove;
    private int nextClaw;
    private int nextTail;
    private int nextLeap;
    private int nextSlam;
    private int nextCharge = 300;
    private int alone;
    private int stuck;
    private double lastDistance = Double.MAX_VALUE;
    /** Dry land it makes for (out of the water), or null. */
    private BlockPos land;
    /** Where it hovers in its flight; null none. */
    private Vec3 aimed;
    private int volleyLeft;
    private int nextShot;
    private int volleyTurn;
    private int nextRoar;
    private boolean sprang;
    private double slamFrom;
    /** Its fireballs in flight (the server's own; each one drawn by every client near: S2CUoFx.PYRE). */
    private final List<Fire> fires = new ArrayList<>();
    /** Its charged fireball: the body to strike while it gathers, whom it is for, its hits, each hand's last counted hit (its tick). */
    private ChargedFireball fireball;
    private UUID chargeFor;
    private int chargeHits;
    private final Map<Integer, Integer> chargeLast = new HashMap<>();
    private boolean thrown;
    /** Its charged fireball thrown and in flight, or null. */
    private Sun sun;
    /** When a client last saw one breathe fire (client/dragon/UoFx draws its fire then). */
    public static volatile long clientBreathAt;

    public RedDragon(EntityType<? extends RedDragon> type, Level level) {
        super(type, level, MODEL);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, BossRules.REAL_MOST)
            .m_22268_(Attributes.f_22279_, 0.25)
            .m_22268_(Attributes.f_22278_, 1.0)
            .m_22268_(Attributes.f_22277_, 64.0);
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
     * Its entrance, landing where it stands now (by its foe, facing it: server/BossServer.dragon): its spawn clip flies it in from far
     * behind and high up, sets it down and roars, all of it its intro (nothing struck, nothing taken).
     */
    public void enter() {
        this.mode = ENTER;
        this.modeAt = this.f_19797_;
        this.met = true;
        this.struck = false;
        this.sprang = false;
        this.play("spawn");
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

    /** Whether it is breathing fire now (on the ground, or from the air). */
    boolean breathing() {
        return "fire_breath".equals(this.clip()) || "air_fire_breath".equals(this.clip());
    }

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.m_6084_()) {
            return;
        }
        this.fly(level);
        ServerPlayer foe = this.foe(level);
        this.alone = foe == null && !this.company(level) ? this.alone + 1 : 0;
        if (this.alone > 2400) {
            com.hexhaki.piece.server.BossServer.gone(level, this);
            this.m_146870_();
            return;
        }
        this.aim(foe);
        if (this.mode == ENTER) {
            this.entering(level);
            return;
        }
        if (!this.met && foe != null) {
            // one met before its entrance was made (an old world's): its intro and its roar as it stands
            this.met = true;
            this.intro(BossRules.DRAGON, com.hexhaki.piece.legend.Dread.title(this.dread(), BossRules.DRAGON_TITLE));
            this.roarShow();
        }
        String clip = this.clip();
        if (this.m_20069_() && this.mode != AIR && this.mode != SKY && !"bite".equals(clip) && !"charged_fireball".equals(clip)) {
            this.outOfWater(level);
        }
        this.breathing(level);
        switch (clip) {
            case "bite" -> {
                if (!this.struck && this.clipSeconds(0.0F) >= BITE_AT) {
                    this.struck = true;
                    this.biteLands(level);
                }
                this.idleWhenDone();
                return;
            }
            case "claw_slap_l", "claw_slap_r" -> {
                this.still();
                if (!this.struck && this.clipSeconds(0.0F) >= BossMotion.CLAW_AT) {
                    this.struck = true;
                    this.clawLands(level, clip);
                }
                this.idleWhenDone();
                return;
            }
            case "tail_sweep" -> {
                this.still();
                if (!this.struck && this.clipSeconds(0.0F) >= BossMotion.TAIL_AT) {
                    this.struck = true;
                    this.tailLands(level);
                }
                this.idleWhenDone();
                return;
            }
            case "fireball" -> {
                this.still();
                if (foe != null && this.clipSeconds(0.0F) < BossMotion.FIREBALL_AT) {
                    this.face(foe.m_20182_(), 4.0F);
                }
                if (!this.struck && this.clipSeconds(0.0F) >= BossMotion.FIREBALL_AT && foe != null) {
                    this.struck = true;
                    this.shoot(level, foe);
                }
                this.idleWhenDone();
                return;
            }
            case "charged_fireball" -> {
                this.charging(level, foe);
                return;
            }
            case "charge_interrupted" -> {
                this.stunned(level);
                return;
            }
            case "fire_breath", "roar", "land" -> {
                if (foe != null && !"land".equals(clip)) {
                    this.face(foe.m_20182_(), 4.0F);
                }
                this.idleWhenDone();
                return;
            }
            case "paw_slam" -> {
                this.slamming(level, foe);
                return;
            }
            default -> {
            }
        }
        if (this.quiet()) {
            this.m_20256_(new Vec3(0.0, this.m_20184_().f_82480_, 0.0));
            return;
        }
        switch (this.mode) {
            case AIR -> this.air(level, foe);
            case SKY -> this.sky(level, foe);
            case LEAP -> {
                if (this.f_19797_ - this.modeAt > 8 && this.m_20096_()) {
                    this.mode = GROUND;
                    this.play("ground_idle");
                }
            }
            default -> this.ground(level, foe);
        }
    }

    /** Standing where it is (its clip alone moves it). */
    void still() {
        this.m_20256_(new Vec3(0.0, this.m_20184_().f_82480_, 0.0));
    }

    /** Back to standing once the clip playing has played out. */
    void idleWhenDone() {
        if (this.clipDone()) {
            this.play("ground_idle");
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

    /** Whether a creative player is about: no foe of it, but it stays for them as for any other. */
    private boolean company(ServerLevel level) {
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_7500_() && !p.m_5833_() && p.m_20280_(this) < 160.0 * 160.0) {
                return true;
            }
        }
        return false;
    }

    /**
     * Where it looks and where its fire goes: its mark on its foe (its neck and head turned to it: boss/BossPose.look), followed closely
     * while it breathes (its flame turned from its fire socket toward it: client/dragon/UoFx and {@link #breathing}); with no one near,
     * straight ahead at its own height.
     */
    void aim(ServerPlayer foe) {
        if (foe == null) {
            double yaw = Math.toRadians(this.m_146908_());
            this.aimAt(this.m_20182_().m_82520_(-Math.sin(yaw) * 30.0, 2.0, Math.cos(yaw) * 30.0), 0.0, 0.06);
            return;
        }
        Vec3 at = foe.m_20182_().m_82520_(0.0, 0.6, 0.0);
        if (this.breathing()) {
            this.aimAt(at, 1.0, 0.22);
        } else {
            this.aimAt(at, 0.0, 0.3);
        }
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

    // ------------------------------------------------------------------------------------------------------------ its entrance

    /** Its entrance under way: its spawn clip flies it in; it touches down (the ground quaking), roars, then stands to fight. */
    void entering(ServerLevel level) {
        double t = this.clipSeconds(0.0F);
        this.m_20256_(new Vec3(0.0, Math.min(0.0, this.m_20184_().f_82480_), 0.0)); // anchored where it lands: its clip flies it in
        int age = this.f_19797_ - this.modeAt;
        if (age == 1) {
            this.intro(BossRules.DRAGON, com.hexhaki.piece.legend.Dread.title(this.dread(), BossRules.DRAGON_TITLE), BossRules.ENTER_MOST);
        }
        if (age == 1 || age == 20) {
            this.sound(BossSounds.WINGS, 6.0F, 0.6F); // its two wingbeats as it comes in
        }
        if (!this.struck && t >= BossMotion.SPAWN_TOUCH) {
            this.struck = true;
            this.crash(level);
        }
        if (!this.sprang && t >= BossMotion.SPAWN_ROAR) {
            this.sprang = true;
            this.roar();
        }
        if (this.clipDone() || age > BossRules.ENTER_MOST + 40) {
            this.mode = GROUND;
            this.modeAt = this.f_19797_;
            this.play("ground_idle");
            this.nextMove = this.f_19797_ + 10;
        }
    }

    /** It hits the ground: the quake (no blow: its entrance is a show), its dust, the shake. */
    void crash(ServerLevel level) {
        this.shake(4.0, 40, 110.0);
        this.sound(com.hexhaki.piece.gura.GuraSounds.QUAKE, 5.0F, 0.7F);
        this.sound(BossSounds.WINGS, 6.0F, 0.5F);
        this.dust(level, 1.3);
    }

    /** The ground round its feet thrown up (its crash and its slam), {@code big} as big as its crash's. */
    void dust(ServerLevel level, double big) {
        double x = this.m_20185_();
        double z = this.m_20189_();
        int ground = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        double y = Math.min(this.m_20186_(), ground) + 0.2;
        level.m_8767_(ParticleTypes.f_123796_, x, y, z, (int) (140 * big), 6.0 * big, 0.4, 6.0 * big, 0.12);
        level.m_8767_(ParticleTypes.f_123755_, x, y + 0.6, z, (int) (50 * big), 5.0 * big, 0.6, 5.0 * big, 0.05);
        level.m_8767_(ParticleTypes.f_123759_, x, y, z, (int) (70 * big), 7.0 * big, 0.3, 7.0 * big, 0.25);
        double yaw = Math.toRadians(this.m_146908_());
        // the Gura fruit's quake drawn round its feet (client/gura/GuraFx: the ground cracking and thrown up in a ring)
        PieceNetwork.around(this, new S2CUoFx(com.hexhaki.piece.server.GuraMoves.QUAKE, 0, this.m_19879_(), x, y, z, (float) -Math.sin(yaw), 0.0F,
            (float) Math.cos(yaw), (float) Math.min(1.0, 0.75 * big), 0.0F, 0.0F, (float) (BossRules.QUAKE_REACH * 0.8 * big),
            this.f_19797_ * 31 + this.m_19879_()));
    }

    /** Its roar: its roar heard far off, the view of everyone near shaken, its head thrown up and its jaws wide (its roar clip). */
    void roarShow() {
        this.play("roar");
        this.roar();
    }

    /** While it flies in, its box is drawn round its whole flight (its clip carries it far from where it stands). */
    @Override
    public AABB m_6921_() {
        AABB box = super.m_6921_();
        return "spawn".equals(this.clip()) ? box.m_82400_(BossMotion.SPAWN_BEHIND + 16.0) : box;
    }

    // ------------------------------------------------------------------------------------------------------------ the water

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
        level.m_8767_(ParticleTypes.f_123769_, this.m_20185_(), this.m_20186_() + 1.0, this.m_20189_(), 260, 4.0, 1.0, 4.0, 0.8);
        this.shake(0.8, 14, 48.0);
    }

    /** The nearest dry ground (the top of it) within 96 blocks, or null. */
    BlockPos dryLand(ServerLevel level) {
        for (int r = 8; r <= 96; r += 8) {
            for (int k = 0; k < 16; k++) {
                double a = Math.PI * 2.0 * k / 16.0;
                int x = (int) Math.floor(this.m_20185_() + Math.cos(a) * r);
                int z = (int) Math.floor(this.m_20189_() + Math.sin(a) * r);
                if (!Loaded.at(level, BlockPos.m_274561_(x, level.m_5736_(), z))) {
                    continue;
                }
                int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                if (y > level.m_5736_() && level.m_6425_(BlockPos.m_274561_(x, y - 1, z)).m_76178_()) {
                    return BlockPos.m_274561_(x, y, z);
                }
            }
        }
        return null;
    }

    /** Whether the ground under (x, z) is dry. */
    boolean dryUnder(ServerLevel level, double x, double z) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int y = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
        return y > level.m_5736_() && level.m_6425_(BlockPos.m_274561_(bx, y - 1, bz)).m_76178_();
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

    /** How far round from straight ahead {@code at} is (degrees, 0 to 180). */
    double off(Vec3 at) {
        return Math.abs(wrap(Math.toDegrees(Math.atan2(-(at.f_82479_ - this.m_20185_()), at.f_82481_ - this.m_20189_())) - this.m_146908_()));
    }

    // ------------------------------------------------------------------------------------------------------------ on the ground

    /**
     * On the ground: a claw for whatever comes too near its forepaws, its tail for whoever is behind it, a leap away from anyone under
     * it; then, by how far its foe is: a bite, its paw slam, its charged fireball, its breath, a single fireball; it walks at its foe and
     * takes off now and then.
     */
    void ground(ServerLevel level, ServerPlayer foe) {
        this.m_20242_(false);
        LivingEntity near = this.clawable(level);
        if (near != null && this.f_19797_ >= this.nextClaw) {
            this.claw(near);
            return;
        }
        if (foe == null) {
            if (!"ground_idle".equals(this.clip()) && !"look_around".equals(this.clip())) {
                this.play("ground_idle");
            }
            if ("ground_idle".equals(this.clip()) && this.m_217043_().m_188501_() < 0.004F) {
                this.play("look_around"); // no one near: it looks about
            }
            this.idleLooked();
            return;
        }
        double d = Math.sqrt(foe.m_20280_(this));
        double rel = this.off(foe.m_20182_());
        if (rel > 110.0 && d < BossRules.TAIL_REACH && this.f_19797_ >= this.nextTail) {
            this.tail();
            return;
        }
        this.face(foe.m_20182_(), 9.0F);
        // under it, too close for its jaws or its claws: it leaps away now and then
        if (d < BossRules.TOO_CLOSE + 3.0 && this.f_19797_ >= this.nextLeap) {
            this.nextLeap = this.f_19797_ + 70;
            if (this.m_217043_().m_188501_() < 0.5F) {
                Vec3 back = this.m_20182_().m_82546_(foe.m_20182_()).m_82541_();
                this.m_20256_(new Vec3(back.f_82479_ * 1.4, 0.9, back.f_82481_ * 1.4));
                this.f_19864_ = true;
                this.play("glide");
                this.sound(BossSounds.WINGS, 3.0F, 1.0F);
                this.mode = LEAP;
                this.modeAt = this.f_19797_;
                this.nextMove = Math.min(this.nextMove, this.f_19797_ + 20);
                return;
            }
        }
        if (this.f_19797_ >= this.nextRoar && this.f_19797_ >= this.nextMove && this.m_217043_().m_188501_() < 0.015F) {
            this.roarShow();
            this.nextRoar = this.f_19797_ + 600 + this.m_217043_().m_188503_(400);
            this.nextMove = this.f_19797_ + 70;
            return;
        }
        if (this.f_19797_ >= this.nextMove) {
            if (Math.abs(d - this.biteAhead()) <= BossRules.BITE_SLACK && rel < 30.0) {
                this.struck = false;
                this.play("bite");
                this.sound(BossSounds.BITE, 3.0F, 0.7F);
                this.nextMove = this.f_19797_ + 40;
                return;
            }
            // its paw slam, for a foe on its feet within its quake (more likely with more of them near)
            int near2 = this.near(level, BossRules.QUAKE_REACH);
            if (d <= BossRules.QUAKE_REACH && this.f_19797_ >= this.nextSlam && rel < 70.0
                && this.m_217043_().m_188501_() < (near2 > 1 ? 0.5F : 0.3F)) {
                this.slam();
                return;
            }
            // its charged fireball, now and then, at a foe out of its jaws' reach
            if (d >= BossRules.CHARGE_NEAR && d <= BossRules.CHARGE_FAR && rel < 40.0 && this.f_19797_ >= this.nextCharge
                && this.m_20096_() && !this.m_20069_() && this.m_217043_().m_188501_() < BossRules.CHARGE_CHANCE) {
                this.charge(foe);
                return;
            }
            if (d <= BossRules.BREATH_LENGTH && rel < 45.0 && this.m_217043_().m_188501_() < 0.5F) {
                this.play("fire_breath");
                this.nextMove = this.f_19797_ + 90;
                return;
            }
            if (d > BossRules.BREATH_LENGTH && d <= BossRules.GROUND_SHOT_FAR && rel < 30.0
                && this.m_217043_().m_188501_() < BossRules.GROUND_SHOT) {
                this.struck = false;
                this.play("fireball");
                this.nextMove = this.f_19797_ + 50;
                return;
            }
            // it keeps to its feet: up only for a foe far off, on the water or out of its reach, or now and then after a while on the
            // ground (to strike from afar)
            boolean sea = !this.dryUnder(level, foe.m_20185_(), foe.m_20189_());
            boolean rested = this.f_19797_ - this.modeAt > BossRules.GROUNDED;
            if (d > BossRules.GROUND_SHOT_FAR + 6.0 || this.stuck > 100 || sea && d > this.biteAhead() + BossRules.BITE_SLACK
                || rested && this.m_217043_().m_188501_() < BossRules.TAKE_OFF) {
                this.takeOff();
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

    /** Its look about played out: it stands again. */
    void idleLooked() {
        if ("look_around".equals(this.clip()) && this.clipDone()) {
            this.play("ground_idle");
        }
    }

    /** How many players (not watching) are within {@code reach} of it. */
    int near(ServerLevel level, double reach) {
        int n = 0;
        for (ServerPlayer p : level.m_6907_()) {
            if (!p.m_5833_() && !p.m_7500_() && p.m_20280_(this) < reach * reach) {
                n++;
            }
        }
        return n;
    }

    /** Whether {@code body} is one its blows may strike: alive, not itself, its fireball, another legend, nor a player watching. */
    boolean strikable(LivingEntity body) {
        return body != this && body.m_6084_() && !(body instanceof ChargedFireball) && !(body instanceof LegendBoss)
            && !(body instanceof Player p && (p.m_5833_() || p.m_7500_()));
    }

    /** Every living body it may strike within {@code reach} of {@code at}. */
    List<LivingEntity> bodies(ServerLevel level, Vec3 at, double reach) {
        return level.m_6443_(LivingEntity.class, new AABB(at.f_82479_ - reach, at.f_82480_ - reach, at.f_82481_ - reach,
            at.f_82479_ + reach, at.f_82480_ + reach, at.f_82481_ + reach), this::strikable);
    }

    // ------------------------------------------------------------------------------------------------------------ its claws and tail

    /** The nearest living body within {@link BossRules#CLAW_NEAR} of its forepaws, ahead of it; null none. */
    LivingEntity clawable(ServerLevel level) {
        double yaw = Math.toRadians(this.m_146908_());
        // its forepaws stand some four blocks ahead of its middle
        Vec3 paws = this.m_20182_().m_82520_(-Math.sin(yaw) * 4.5, 1.0, Math.cos(yaw) * 4.5);
        LivingEntity best = null;
        double bestD = BossRules.CLAW_NEAR * BossRules.CLAW_NEAR;
        for (LivingEntity body : this.bodies(level, paws, BossRules.CLAW_NEAR)) {
            double d = body.m_20238_(paws);
            if (d < bestD && this.off(body.m_20182_()) < 80.0 && Math.abs(body.m_20186_() - this.m_20186_()) < 5.0) {
                bestD = d;
                best = body;
            }
        }
        return best;
    }

    /** A claw at {@code body}: the forepaw on its side swipes across in front of its chest. */
    void claw(LivingEntity body) {
        Vec3[] paws = this.bonesAt("ground_idle", 0.0, "foot_front_l", "foot_front_r");
        Vec3 left = paws[0];
        Vec3 right = paws[1];
        // the paw whose side the body is on (its sweep starts out on that side and crosses in)
        boolean useLeft = body.m_20238_(left) <= body.m_20238_(right);
        this.struck = false;
        this.play(useLeft ? "claw_slap_l" : "claw_slap_r");
        this.face(body.m_20182_(), 20.0F);
        this.nextClaw = this.f_19797_ + this.rest(BossRules.CLAW_EVERY);
        this.nextMove = Math.max(this.nextMove, this.f_19797_ + 24);
        this.sound(BossSounds.WINGS, 3.0F, 1.35F);
    }

    /** Its claw strikes: whoever is in its paw's sweep is hurt and thrown aside, the way it swept. */
    void clawLands(ServerLevel level, String clip) {
        String paw = "claw_slap_l".equals(clip) ? "foot_front_l" : "foot_front_r";
        Vec3 from = this.boneAt(paw, clip, BossMotion.CLAW_AT - 0.15);
        Vec3 to = this.boneAt(paw, clip, BossMotion.CLAW_AT + 0.05);
        Vec3 way = to.m_82546_(from);
        way = way.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : new Vec3(way.f_82479_, 0.0, way.f_82481_).m_82541_();
        this.shake(0.8, 10, 32.0);
        level.m_8767_(ParticleTypes.f_123796_, to.f_82479_, to.f_82480_, to.f_82481_, 20, 1.2, 0.5, 1.2, 0.06);
        Vec3 mid = from.m_82549_(to).m_82490_(0.5);
        for (LivingEntity body : this.bodies(level, mid, BossRules.CLAW_HIT + 6.0)) {
            Vec3 c = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0);
            if (across(c, from, to) > BossRules.CLAW_HIT + body.m_20205_() * 0.5) {
                continue;
            }
            body.m_6469_(this.m_269291_().m_269333_(this), BossRules.CLAW_DAMAGE);
            body.m_20256_(body.m_20184_().m_82520_(way.f_82479_ * 1.4, 0.45, way.f_82481_ * 1.4));
            body.f_19864_ = true;
        }
    }

    /** Its tail at whoever is behind it. */
    void tail() {
        this.struck = false;
        this.play("tail_sweep");
        this.nextTail = this.f_19797_ + this.rest(BossRules.TAIL_EVERY);
        this.nextMove = Math.max(this.nextMove, this.f_19797_ + 30);
        this.sound(BossSounds.WINGS, 3.5F, 0.8F);
    }

    /** Its tail strikes as it sweeps across behind it: whoever its last length crosses is hurt and thrown. */
    void tailLands(ServerLevel level) {
        this.shake(0.8, 10, 32.0);
        List<LivingEntity> hit = new ArrayList<>();
        for (double t = BossMotion.TAIL_AT - 0.15; t <= BossMotion.TAIL_AT + 0.25; t += 0.1) {
            Vec3 a = this.boneAt("tail_05", "tail_sweep", t);
            Vec3 b = this.boneAt("tail_07", "tail_sweep", t);
            for (LivingEntity body : this.bodies(level, b, BossRules.TAIL_HIT + 8.0)) {
                Vec3 c = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0);
                if (!hit.contains(body) && across(c, a, b) < BossRules.TAIL_HIT + body.m_20205_() * 0.5) {
                    hit.add(body);
                }
            }
        }
        for (LivingEntity body : hit) {
            body.m_6469_(this.m_269291_().m_269333_(this), BossRules.TAIL_DAMAGE);
            Vec3 away = body.m_20182_().m_82546_(this.m_20182_());
            away = away.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : new Vec3(away.f_82479_, 0.0, away.f_82481_).m_82541_();
            body.m_20256_(body.m_20184_().m_82520_(away.f_82479_ * 1.6, 0.6, away.f_82481_ * 1.6));
            body.f_19864_ = true;
        }
    }

    // ------------------------------------------------------------------------------------------------------------ its paw slam

    void slam() {
        this.play("paw_slam");
        this.struck = false;
        this.sprang = false;
        this.nextSlam = this.f_19797_ + this.rest(BossRules.PAW_SLAM_EVERY);
        this.nextMove = this.f_19797_ + (int) Math.ceil(BossMotion.SLAM_SPRING * 20.0 + (BossMotion.LANDED - BossMotion.SLAM_FALL) * 20.0) + 10;
        this.sound(BossSounds.WINGS, 3.0F, 0.6F);
    }

    /**
     * Its paw slam under way: it crouches (its takeoff's start), springs {@link BossRules#SLAM_HOP} high at {@link #SLAM_LEAVE} and comes
     * down on its forepaws at BossMotion.SLAM_HIT, its rise and fall laid out so its feet touch the ground as its clip puts them down.
     */
    void slamming(ServerLevel level, ServerPlayer foe) {
        double t = this.clipSeconds(0.0F);
        if (foe != null && t < SLAM_LEAVE) {
            this.face(foe.m_20182_(), 3.0F);
        }
        double flight = BossMotion.SLAM_HIT - SLAM_LEAVE;
        if (t >= SLAM_LEAVE && t < BossMotion.SLAM_HIT) {
            if (!this.sprang) {
                this.sprang = true;
                this.slamFrom = this.m_20186_();
                this.sound(BossSounds.WINGS, 4.0F, 0.5F);
            }
            this.m_20242_(true);
            // up and down in an arc, its next tick's height reached by its motion
            double next = Math.min(1.0, (t + 0.05 - SLAM_LEAVE) / flight);
            double y = this.slamFrom + BossRules.SLAM_HOP * Math.sin(Math.PI * next);
            double yaw = Math.toRadians(this.m_146908_());
            this.m_20256_(new Vec3(-Math.sin(yaw) * 0.12, (y - this.m_20186_()) / 0.98, Math.cos(yaw) * 0.12));
        } else {
            this.m_20242_(false);
            if (t < SLAM_LEAVE) {
                this.m_20256_(new Vec3(0.0, this.m_20184_().f_82480_, 0.0));
            }
        }
        if (!this.struck && t >= BossMotion.SLAM_HIT) {
            this.struck = true;
            this.m_20256_(new Vec3(0.0, -0.6, 0.0));
            this.quake(level);
        }
        this.idleWhenDone();
    }

    /** Its forepaws strike: the ground quakes (whoever is on it near is hurt and thrown, the rest missed), everyone's view shakes hard. */
    void quake(ServerLevel level) {
        this.shake(BossRules.QUAKE_SHAKE, BossRules.QUAKE_SHAKE_TICKS, BossRules.QUAKE_SHAKE_REACH);
        this.sound(com.hexhaki.piece.gura.GuraSounds.QUAKE, 5.0F, 0.75F);
        this.dust(level, 1.0);
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_() || !p.m_20096_() || Math.abs(p.m_20186_() - this.m_20186_()) > 4.0) {
                continue; // in the air (or far above or below): the quake goes under them
            }
            double d = Math.hypot(p.m_20185_() - this.m_20185_(), p.m_20189_() - this.m_20189_());
            if (d > BossRules.QUAKE_REACH) {
                continue;
            }
            double share = 1.0 - 0.6 * d / BossRules.QUAKE_REACH;
            p.m_6469_(this.m_269291_().m_269333_(this), (float) (BossRules.QUAKE_DAMAGE * share));
            double ax = p.m_20185_() - this.m_20185_();
            double az = p.m_20189_() - this.m_20189_();
            double l = Math.max(1.0E-3, Math.hypot(ax, az));
            p.m_20256_(p.m_20184_().m_82520_(ax / l * 0.6 * share, BossRules.QUAKE_THROW * share, az / l * 0.6 * share));
            p.f_19864_ = true;
        }
    }

    // ------------------------------------------------------------------------------------------------------------ its charged fireball

    /** Its charged fireball begun at {@code foe}: it crouches, rears and opens its jaws; the fireball gathers from its clip's opening. */
    void charge(ServerPlayer foe) {
        this.play("charged_fireball");
        this.chargeFor = foe.m_20148_();
        this.chargeHits = 0;
        this.chargeLast.clear();
        this.thrown = false;
        this.nextCharge = this.f_19797_ + this.rest(BossRules.CHARGE_EVERY + this.m_217043_().m_188503_(400));
        this.nextMove = this.f_19797_ + 20;
        this.sound(BossSounds.DRAGON_ROAR, 5.0F, 0.8F);
    }

    /** Whom its charged fireball is for: its foe when it began (while near), else its foe now. */
    ServerPlayer chargeMark(ServerLevel level, ServerPlayer foe) {
        if (this.chargeFor != null && level.m_46003_(this.chargeFor) instanceof ServerPlayer p && p.m_6084_() && !p.m_5833_()
            && p.m_20280_(this) < 64.0 * 64.0) {
            return p;
        }
        return foe;
    }

    /** Its charged fireball's middle in the world {@code t} seconds into its clip (in front of its jaws, never touching them). */
    Vec3 chargeCentre(double t) {
        Vec3[] at = this.bonesAt("charged_fireball", t, "fire_socket", "head");
        double r = BossRules.chargeRadius(t - BossMotion.CHARGE_OPEN);
        double[] c = new double[3];
        BossRules.chargeCentre(new double[] {at[0].f_82479_, at[0].f_82480_, at[0].f_82481_},
            new double[] {at[1].f_82479_, at[1].f_82480_, at[1].f_82481_}, r, c);
        return new Vec3(c[0], c[1], c[2]);
    }

    /** Whether {@code ball} is the fireball it is gathering now (npc/ChargedFireball lives only while it is). */
    boolean gathering(ChargedFireball ball) {
        return ball == this.fireball && "charged_fireball".equals(this.clip()) && !this.thrown;
    }

    /**
     * Its charge under way: it turns slowly with its mark while the fireball gathers (laid each tick where its clip holds its jaws, as big
     * as it has grown), throws it at the clip's release, and stands again at the clip's end.
     */
    void charging(ServerLevel level, ServerPlayer foe) {
        double t = this.clipSeconds(0.0F);
        this.still();
        double commit = BossMotion.real(MODEL, "charged_fireball", BossMotion.CHARGE_COMMIT);
        double release = BossMotion.real(MODEL, "charged_fireball", BossMotion.CHARGE_RELEASE);
        ServerPlayer mark = this.chargeMark(level, foe);
        if (mark != null && t < commit) {
            this.face(mark.m_20182_(), 1.5F);
        }
        if (t >= BossMotion.CHARGE_OPEN && !this.thrown) {
            if (this.fireball == null || this.fireball.m_213877_() || !this.fireball.m_6084_()) {
                this.fireball = com.hexhaki.piece.PieceEntities.CHARGED_FIREBALL.get().m_20615_(level);
                if (this.fireball != null) {
                    this.fireball.of(this);
                    this.fireball.lay(this.chargeCentre(t), BossRules.chargeRadius(t - BossMotion.CHARGE_OPEN));
                    level.m_7967_(this.fireball);
                    this.sound(MeraSounds.IGNITE, 4.0F, 0.6F);
                }
            } else {
                this.fireball.lay(this.chargeCentre(t), BossRules.chargeRadius(t - BossMotion.CHARGE_OPEN));
            }
            int age = (int) Math.round((t - BossMotion.CHARGE_OPEN) * 20.0);
            if (age % 72 == 0) { // (the clip's own length: one after the other it never stops)
                // its roar of gathering fire, louder and deeper as it grows
                float grown = (float) Math.min(1.0, (t - BossMotion.CHARGE_OPEN) / BossMotion.CHARGE_SECONDS);
                Vec3 at = this.fireball != null ? this.fireball.m_20182_() : this.m_20182_();
                com.hexhaki.piece.PieceSounds.playAt(this, at.f_82479_, at.f_82480_, at.f_82481_, MeraSounds.SUN, 2.5F + 3.0F * grown,
                    1.0F);
            }
        }
        if (!this.thrown && t >= release) {
            this.thrown = true;
            this.throwFireball(level, mark, t);
        }
        if (this.clipDone()) {
            this.play("ground_idle");
            this.nextMove = this.f_19797_ + 10;
        }
    }

    /**
     * A blow on its fireball (npc/ChargedFireball): counted while it gathers and before it commits to the throw (one hand's blows once
     * each BossRules.CHARGE_HIT_EVERY ticks; each cannonball by itself, counted twice); enough of them and it bursts in its face.
     */
    boolean fireballStruck(ChargedFireball ball, DamageSource source) {
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.gathering(ball)) {
            return false;
        }
        double t = this.clipSeconds(0.0F);
        if (t >= BossMotion.real(MODEL, "charged_fireball", BossMotion.CHARGE_COMMIT)) {
            return false;
        }
        Entity direct = source.m_7640_();
        Entity by = source.m_7639_() != null ? source.m_7639_() : direct;
        if (by == null || by == this || by == ball || by instanceof LegendBoss) {
            return false; // its own fire, the world's harm
        }
        boolean cannon = direct instanceof com.hexhaki.piece.fleet.FleetShot;
        int hand = cannon ? direct.m_19879_() : by.m_19879_();
        Integer last = this.chargeLast.get(hand);
        if (!cannon && last != null && this.f_19797_ - last < BossRules.CHARGE_HIT_EVERY) {
            return true; // the same hand's blow a moment ago: taken, not counted again
        }
        this.chargeLast.put(hand, this.f_19797_);
        this.chargeHits += cannon ? BossRules.CHARGE_CANNON_HITS : 1;
        if (by instanceof ServerPlayer p) {
            this.shares.add(p.m_20148_(), p.m_36316_().getName(), this.healthMost() * 0.004 * (cannon ? BossRules.CHARGE_CANNON_HITS : 1)); // breaking its breath is a part of the fight
        }
        // a flare where it was struck, on its side toward the blow
        Vec3 centre = ball.m_20182_().m_82520_(0.0, ball.radius(), 0.0);
        Vec3 from = (direct != null ? direct : by).m_20182_();
        Vec3 toward = from.m_82546_(centre);
        Vec3 at = toward.m_82556_() < 1.0E-6 ? centre : centre.m_82549_(toward.m_82541_().m_82490_(ball.radius() * 0.9));
        PieceNetwork.around(this, new S2CUoFx(MeraMoves.BURST, nextSun(), this.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, 0.0F, 1.0F,
            0.0F, 0.0F, 0.0F, 0.0F, 1.1F, 0));
        com.hexhaki.piece.PieceSounds.playAt(this, at.f_82479_, at.f_82480_, at.f_82481_, MeraSounds.HISS, 3.0F, 0.8F + this.chargeHits * 0.05F);
        if (this.chargeHits >= BossRules.chargeHits(Math.max(1, this.near(level, 48.0)))) {
            this.chargeBroken(level);
        }
        return true;
    }

    /**
     * Its fireball broken before it could throw it: it bursts in its face (a share of its health lost, whoever is near the burst hurt and
     * set alight) and it reels, stunned (its charge_interrupted, held for BossMotion.STUN_SECONDS).
     */
    void chargeBroken(ServerLevel level) {
        ChargedFireball ball = this.fireball;
        this.fireball = null;
        this.thrown = true;
        if (ball == null) {
            return;
        }
        double r = ball.radius();
        Vec3 at = ball.m_20182_().m_82520_(0.0, r, 0.0);
        ball.m_146870_();
        PieceNetwork.around(this, new S2CUoFx(MeraMoves.NOVA, nextSun(), this.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, 0.0F, 1.0F, 0.0F,
            0.0F, 0.0F, 0.0F, (float) Math.max(5.0, r * 2.4), 0));
        com.hexhaki.piece.PieceSounds.playAt(this, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.magu.MaguSounds.BOOM, 5.0F, 0.7F);
        this.sound(BossSounds.DRAGON_ROAR, 6.0F, 1.3F);
        this.shake(3.0, 40, 80.0);
        float lost = (float) (this.m_21233_() * BossRules.CHARGE_BREAK_SHARE);
        this.m_21153_(Math.max(1.0F, this.m_21223_() - lost));
        for (LivingEntity body : this.bodies(level, at, BossRules.CHARGE_BREAK_REACH)) {
            if (body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0).m_82554_(at) <= BossRules.CHARGE_BREAK_REACH) {
                body.m_6469_(this.m_269291_().m_269333_(this), BossRules.CHARGE_BREAK_DAMAGE);
                body.m_20254_(4);
            }
        }
        this.play("charge_interrupted");
        this.nextMove = this.f_19797_ + 10;
    }

    /** Stunned: it reels and sways, smoke curling from its singed jaws, until its stun clip has played out. */
    void stunned(ServerLevel level) {
        this.still();
        double t = this.clipSeconds(0.0F);
        double from = BossMotion.STUN_FROM;
        double to = BossMotion.real(MODEL, "charge_interrupted", BossMotion.STUN_TO);
        if (t >= from && t < to && this.f_19797_ % 4 == 0) {
            Vec3 head = this.boneAt("head", "charge_interrupted", t);
            level.m_8767_(ParticleTypes.f_123755_, head.f_82479_, head.f_82480_ + 1.0, head.f_82481_, 4, 1.2, 0.6, 1.2, 0.02);
        }
        if (this.clipDone()) {
            this.play("ground_idle");
            this.nextMove = this.f_19797_ + 6;
        }
    }

    /** Its charged fireball in flight: its id, where it is, its step (blocks a tick), its radius, its age (ticks). */
    static final class Sun {
        final int id;
        Vec3 at;
        final Vec3 step;
        final double radius;
        int age;

        Sun(int id, Vec3 at, Vec3 step, double radius) {
            this.id = id;
            this.at = at;
            this.step = step;
            this.radius = radius;
        }
    }

    static int nextSun() {
        suns = (suns + 1) & 0xFFFFF;
        return SUN_IDS + suns;
    }

    /** Its fireball thrown at {@code mark} (where it stands now: a dash aside may yet carry one to the edge of the blast). */
    void throwFireball(ServerLevel level, ServerPlayer mark, double t) {
        ChargedFireball ball = this.fireball;
        this.fireball = null;
        double r = BossRules.chargeRadius(t - BossMotion.CHARGE_OPEN);
        Vec3 from = ball != null ? ball.m_20182_().m_82520_(0.0, ball.radius(), 0.0) : this.chargeCentre(t);
        if (ball != null) {
            r = ball.radius();
            ball.m_146870_();
        }
        Vec3 to;
        if (mark != null) {
            to = mark.m_20182_().m_82520_(0.0, 0.9, 0.0);
        } else {
            double yaw = Math.toRadians(this.m_146908_());
            to = this.m_20182_().m_82520_(-Math.sin(yaw) * 30.0, 0.0, Math.cos(yaw) * 30.0);
        }
        Vec3 way = to.m_82546_(from);
        way = way.m_82556_() < 1.0E-6 ? new Vec3(0.0, -1.0, 0.0) : way.m_82541_();
        Vec3 step = way.m_82490_(BossRules.CHARGE_SPEED);
        this.sun = new Sun(nextSun(), from, step, r);
        PieceNetwork.around(this, new S2CUoFx(MeraMoves.SUN, this.sun.id, this.m_19879_(), from.f_82479_, from.f_82480_, from.f_82481_,
            (float) step.f_82479_, (float) step.f_82480_, (float) step.f_82481_, 0.0F, 0.0F, 0.0F, (float) r, BossRules.CHARGE_LIFE));
        com.hexhaki.piece.PieceSounds.playAt(this, from.f_82479_, from.f_82480_, from.f_82481_, MeraSounds.SHOOT, 5.0F, 0.45F);
        this.roar();
    }

    /** Its thrown fireball flies on and bursts on the first body, block or water it touches, or at the end of its flight. */
    void sunFlies(ServerLevel level) {
        Sun s = this.sun;
        if (s == null) {
            return;
        }
        s.age++;
        Vec3 to = s.at.m_82549_(s.step);
        Vec3 way = s.step.m_82541_();
        Vec3 front = to.m_82549_(way.m_82490_(s.radius * 0.8));
        HitResult wall = level.m_45547_(new ClipContext(s.at, front, ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, this));
        boolean body = false;
        for (LivingEntity b : this.bodies(level, to, s.radius + 2.0)) {
            if (b.m_20191_().m_82400_(s.radius * 0.9).m_82390_(to)) {
                body = true;
                break;
            }
        }
        boolean blocked = wall.m_6662_() != HitResult.Type.MISS;
        s.at = blocked ? wall.m_82450_().m_82546_(way.m_82490_(s.radius * 0.4)) : to;
        if (blocked || body || s.age >= BossRules.CHARGE_LIFE) {
            this.sun = null;
            this.sunBursts(level, s);
        }
    }

    /** Its thrown fireball bursts: a great explosion of fire, everyone within its blast hurt (most at its heart) and set alight. */
    void sunBursts(ServerLevel level, Sun s) {
        Vec3 at = s.at;
        Vec3 way = s.step.m_82541_();
        PieceNetwork.around(this, new S2CUoFx(MeraMoves.NOVA, nextSun(), this.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, 0.0F, (float) s.id, 0.0F, (float) BossRules.CHARGE_BLAST, 0));
        com.hexhaki.piece.PieceSounds.playAt(this, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.magu.MaguSounds.BOOM, 6.0F, 0.5F);
        com.hexhaki.piece.PieceSounds.playAt(this, at.f_82479_, at.f_82480_, at.f_82481_, MeraSounds.SCORCH, 5.0F, 0.6F);
        com.hexhaki.piece.server.BossServer.shake(level, at.f_82479_, at.f_82480_, at.f_82481_, 5.0, 50, 96.0);
        for (LivingEntity body : this.bodies(level, at, BossRules.CHARGE_BLAST + 2.0)) {
            Vec3 c = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0);
            double d = c.m_82554_(at);
            if (d > BossRules.CHARGE_BLAST) {
                continue;
            }
            body.m_6469_(this.m_269291_().m_269333_(this), (float) (BossRules.CHARGE_DAMAGE * (1.0 - 2.0 / 3.0 * d / BossRules.CHARGE_BLAST)));
            body.m_20254_(BossRules.CHARGE_FIRE);
            Vec3 away = c.m_82546_(at);
            away = away.m_82556_() < 1.0E-6 ? new Vec3(0.0, 1.0, 0.0) : away.m_82541_();
            double push = 1.6 * (1.0 - d / BossRules.CHARGE_BLAST) + 0.4;
            body.m_20256_(body.m_20184_().m_82520_(away.f_82479_ * push, 0.5 + 0.4 * push, away.f_82481_ * push));
            body.f_19864_ = true;
        }
        level.m_8767_(ParticleTypes.f_123755_, at.f_82479_, at.f_82480_ + 1.0, at.f_82481_, 60, 4.0, 2.0, 4.0, 0.05);
    }

    // ------------------------------------------------------------------------------------------------------------ in the air

    void takeOff() {
        this.mode = SKY;
        this.step = RISE;
        this.modeAt = this.f_19797_;
        this.stepAt = this.f_19797_;
        this.play("takeoff");
        this.sound(BossSounds.WINGS, 4.0F, 0.7F);
        this.stuck = 0;
        this.aimed = null;
    }

    /**
     * Its flight to strike from afar: up off the ground (its takeoff clip), away from its foe to {@link BossRules#SKY_FAR} off and
     * {@link BossRules#SKY_HEIGHT} up (fast), round to hover facing it, then its volley or its breath, then down in a glide to bite.
     */
    void sky(ServerLevel level, ServerPlayer foe) {
        this.m_20242_(true);
        int t = this.f_19797_ - this.stepAt;
        if (foe == null) {
            this.down(); // no one left to fight: it glides down where it is
            return;
        }
        switch (this.step) {
            case RISE -> {
                double s = this.clipSeconds(0.0F);
                Vec3 away = this.m_20182_().m_82546_(foe.m_20182_());
                away = Math.hypot(away.f_82479_, away.f_82481_) < 1.0E-3 ? new Vec3(1.0, 0.0, 0.0) : new Vec3(away.f_82479_, 0.0, away.f_82481_).m_82541_();
                if (s < 0.65) {
                    this.m_20256_(new Vec3(0.0, 0.0, 0.0)); // its crouch
                } else {
                    this.m_20256_(new Vec3(away.f_82479_ * 0.2, 0.55, away.f_82481_ * 0.2));
                    this.face(this.m_20182_().m_82549_(away), 6.0F);
                }
                if (this.clipDone()) {
                    this.aimed = this.perch(level, foe, away);
                    this.step = AWAY;
                    this.stepAt = this.f_19797_;
                    this.play("fly_fast");
                    this.sound(BossSounds.WINGS, 4.0F, 0.8F);
                }
            }
            case AWAY -> {
                Vec3 want = this.aimed.m_82546_(this.m_20182_());
                if (want.m_82553_() < 5.0 || t > BossRules.SKY_AWAY_MOST) {
                    this.step = HOVER;
                    this.stepAt = this.f_19797_;
                    this.play("fly");
                    return;
                }
                Vec3 v = this.m_20184_().m_82490_(0.85).m_82549_(want.m_82541_().m_82490_(0.16));
                double speed = v.m_82553_();
                this.m_20256_(speed > 1.1 ? v.m_82490_(1.1 / speed) : v);
                this.face(this.aimed, 9.0F);
            }
            case HOVER -> {
                this.keep();
                this.face(foe.m_20182_(), 7.0F);
                if (t >= 16) {
                    double d = Math.sqrt(foe.m_20280_(this));
                    this.stepAt = this.f_19797_;
                    if (d <= BossRules.SKY_BREATH_LENGTH - 2.0 && this.m_217043_().m_188501_() < 0.45F) {
                        this.step = BREATH;
                        this.play("air_fire_breath");
                        this.f_19804_.m_135381_(FLAME_START, this.f_19797_ + (int) Math.round(AIR_BREATH_FROM * 20.0));
                        this.sound(BossSounds.BREATH, 5.0F, 0.55F);
                    } else {
                        this.step = VOLLEY;
                        this.volleyLeft = Math.min(BossRules.VOLLEY_MOST, BossRules.VOLLEY + this.near(level, 48.0) - 1);
                        this.nextShot = this.f_19797_ + 2;
                    }
                }
            }
            case VOLLEY -> {
                this.keep();
                this.face(foe.m_20182_(), 7.0F);
                if (this.volleyLeft > 0 && this.f_19797_ >= this.nextShot) {
                    // each shot its own air_fireball: its head drawn back, then thrown forward as its jaws snap open
                    this.volleyLeft--;
                    this.nextShot = this.f_19797_ + BossRules.VOLLEY_EVERY;
                    this.struck = false;
                    this.play("air_fireball");
                }
                if ("air_fireball".equals(this.clip()) && !this.struck && this.clipSeconds(0.0F) >= BossMotion.AIR_FIREBALL_AT) {
                    this.struck = true;
                    this.shoot(level, this.target(level, foe));
                }
                if ("air_fireball".equals(this.clip()) && this.clipDone()) {
                    this.play("fly");
                }
                if (this.volleyLeft <= 0 && this.struck && this.f_19797_ >= this.nextShot) {
                    this.toDive();
                }
            }
            default -> {
                this.keep();
                this.face(foe.m_20182_(), 5.0F);
                if ("air_fire_breath".equals(this.clip()) && this.clipDone()) {
                    this.play("fly");
                }
                if (t > AIR_BREATH + (int) Math.round(AIR_BREATH_FROM * 20.0) + 24) {
                    this.toDive();
                }
            }
        }
    }

    /** Where it hovers to strike from: {@link BossRules#SKY_FAR} from its foe the way it rose, {@link BossRules#SKY_HEIGHT} up. */
    Vec3 perch(ServerLevel level, ServerPlayer foe, Vec3 away) {
        double x = foe.m_20185_() + away.f_82479_ * BossRules.SKY_FAR;
        double z = foe.m_20189_() + away.f_82481_ * BossRules.SKY_FAR;
        int ground = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
        double y = Math.max(Math.max(ground, level.m_5736_()), foe.m_20186_()) + BossRules.SKY_HEIGHT;
        return new Vec3(x, y, z);
    }

    /** Where it hovers kept: drawn back to its perch, its motion dying away. */
    void keep() {
        Vec3 v = this.m_20184_().m_82490_(0.8);
        if (this.aimed != null) {
            v = v.m_82549_(this.aimed.m_82546_(this.m_20182_()).m_82490_(0.02));
        }
        this.m_20256_(v);
    }

    /** Its flight ended in a dive (in front of its foe, to bite: {@link #dive}). */
    void toDive() {
        this.mode = AIR;
        this.modeAt = this.f_19797_ - BossRules.FLY_TIME - 1;
        this.aimed = null;
        this.play("glide");
    }

    /** Its flight ended where it is: it glides down. */
    void down() {
        this.mode = AIR;
        this.modeAt = this.f_19797_ - BossRules.FLY_TIME - BossRules.DIVE_TIME - 1;
        this.aimed = null;
    }

    /** Whom its next fireball is for: each of those near it in turn (its foe first). */
    ServerPlayer target(ServerLevel level, ServerPlayer foe) {
        List<ServerPlayer> near = new ArrayList<>();
        near.add(foe);
        for (ServerPlayer p : level.m_6907_()) {
            if (p != foe && !p.m_5833_() && !p.m_7500_() && p.m_20280_(this) < 48.0 * 48.0) {
                near.add(p);
            }
        }
        return near.get(this.volleyTurn++ % near.size());
    }

    /** In the air (making for land out of the water, or its dive): it flies for its land, dives at its foe, or glides down. */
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
            this.modeAt = this.f_19797_ - BossRules.FLY_TIME - 1; // over it: down it comes
        }
        if (foe != null && t > BossRules.FLY_TIME && t < BossRules.FLY_TIME + BossRules.DIVE_TIME && this.dive(level, foe)) {
            return;
        }
        if (foe != null && t <= BossRules.FLY_TIME) {
            // out of the water with no dry land near: it hovers, facing its foe, before it dives
            if (!"fly".equals(this.clip())) {
                this.play("fly");
            }
            this.m_20256_(this.m_20184_().m_82490_(0.8));
            this.face(foe.m_20182_(), 6.0F);
            return;
        }
        if (!"glide".equals(this.clip())) {
            this.play("glide");
        }
        this.m_20242_(false);
        this.m_20256_(new Vec3(this.m_20184_().f_82479_ * 0.9, this.m_20184_().f_82480_ - 0.02, this.m_20184_().f_82481_ * 0.9));
        if (this.m_20096_()) {
            this.touchDown(false);
        }
    }

    /** Down on its feet from the air (its land clip from its feet touching), facing on. */
    void touchDown(boolean hard) {
        this.mode = GROUND;
        this.modeAt = this.f_19797_;
        this.m_20242_(false);
        this.playFrom("land", BossMotion.TOUCH - 0.1);
        this.shake(hard ? 1.2 : 0.8, 14, 48.0);
        this.nextMove = this.f_19797_ + 6;
    }

    /**
     * Its flight's end: it comes down in front of its foe, its jaws' reach from them, lands with a quake facing them and bites at once.
     * False when there is no dry ground there (it glides down where it is).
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
        int ground = Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(lx), (int) Math.floor(lz));
        if (this.m_20096_() || this.m_20186_() - ground < 0.6 && Math.hypot(lx - this.m_20185_(), lz - this.m_20189_()) < 3.0) {
            this.m_20256_(Vec3.f_82478_);
            this.face(foe.m_20182_(), 180.0F);
            this.touchDown(true);
            this.sound(BossSounds.WINGS, 4.0F, 0.6F);
            level.m_8767_(ParticleTypes.f_123796_, this.m_20185_(), ground + 0.2, this.m_20189_(), 60, 4.0, 0.3, 4.0, 0.08);
            this.nextMove = this.f_19797_ + 8; // and it bites at once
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

    // ------------------------------------------------------------------------------------------------------------ its fire

    /** Its flame: whoever is in its cone burns (on the ground, or from the air: a longer cone from its hover). */
    void breathing(ServerLevel level) {
        double flame = this.flameSeconds(0.0F);
        if (flame < 0.0 || this.f_19797_ % BossRules.BREATH_EVERY != 0) {
            return;
        }
        if ("fire_breath".equals(this.clip()) && flame < 0.06) {
            this.sound(BossSounds.BREATH, 4.0F, 0.55F);
        }
        boolean air = !"fire_breath".equals(this.clip());
        String clip = air ? "air_fire_breath" : "fire_breath";
        double at = air ? AIR_BREATH_FROM + flame : BREATH_FROM + flame;
        Vec3 mouth = this.boneAt("fire_socket", clip, at);
        // from its fire socket where its clip holds its head, toward its foe (the flame drawn the same way: client/dragon/UoFx)
        Vec3 way = this.reach() > 0.0 ? this.markWorld(0.0F).m_82546_(mouth) : mouth.m_82546_(this.boneAt("head", clip, at));
        way = way.m_82556_() < 1.0E-6 ? new Vec3(-Math.sin(Math.toRadians(this.m_146908_())), 0.0, Math.cos(Math.toRadians(this.m_146908_())))
            : way.m_82541_();
        double length = air ? BossRules.SKY_BREATH_LENGTH : BossRules.BREATH_LENGTH;
        double cos = Math.cos(Math.toRadians(BossRules.BREATH_ANGLE * 0.75));
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_()) {
                continue;
            }
            Vec3 d = p.m_20182_().m_82520_(0.0, 0.9, 0.0).m_82546_(mouth);
            double l = d.m_82553_();
            if (l < 2.0 || l < length && d.m_82526_(way) / l >= cos) {
                p.m_6469_(this.m_269291_().m_269333_(this), BossRules.BREATH_DAMAGE);
                p.m_20254_(BossRules.BREATH_FIRE);
            }
        }
    }

    /** One of its fireballs in flight: its id, where it is, its motion (blocks a tick), its age (ticks). */
    static final class Fire {
        final int id;
        Vec3 at;
        final Vec3 velocity;
        int age;

        Fire(int id, Vec3 at, Vec3 velocity) {
            this.id = id;
            this.at = at;
            this.velocity = velocity;
        }
    }

    /** A fireball from its jaws at where {@code at} stands now (not where it will be: a step aside and it misses). */
    void shoot(ServerLevel level, ServerPlayer at) {
        Vec3 mouth = this.boneAt("fire_socket", this.clip(), this.clipSeconds(0.0F));
        Vec3 to = at.m_20182_().m_82520_(0.0, 0.9, 0.0).m_82546_(mouth);
        if (to.m_82556_() < 1.0E-6) {
            return;
        }
        Vec3 v = to.m_82541_().m_82490_(BossRules.FIREBALL_SPEED);
        Fire fire = new Fire(SHOT_IDS | (++shots & 0x3FFFFFFF), mouth, v);
        this.fires.add(fire);
        PieceNetwork.around(this, new S2CUoFx(S2CUoFx.PYRE, fire.id, this.m_19879_(), mouth.f_82479_, mouth.f_82480_, mouth.f_82481_,
            (float) v.f_82479_, (float) v.f_82480_, (float) v.f_82481_, 0.0F, 0.0F, 0.0F, (float) BossRules.FIREBALL_SIZE, BossRules.FIREBALL_LIFE));
        this.sound(UoSounds.FIREBALL, 4.0F, 0.75F + this.m_217043_().m_188501_() * 0.15F);
    }

    /** Its fireballs (and its thrown charged fireball) fly on: each bursts on whoever it comes upon, on the ground, or at its end. */
    void fly(ServerLevel level) {
        this.sunFlies(level);
        for (Iterator<Fire> it = this.fires.iterator(); it.hasNext(); ) {
            Fire fire = it.next();
            Vec3 from = fire.at;
            Vec3 to = from.m_82549_(fire.velocity);
            fire.at = to;
            fire.age++;
            ServerPlayer hit = null;
            for (ServerPlayer p : level.m_6907_()) {
                if (p.m_5833_() || p.m_7500_()) {
                    continue;
                }
                if (across(p.m_20182_().m_82520_(0.0, 0.9, 0.0), from, to) < BossRules.FIREBALL_HIT) {
                    hit = p;
                    break;
                }
            }
            BlockPos pos = BlockPos.m_274561_(Math.floor(to.f_82479_), Math.floor(to.f_82480_), Math.floor(to.f_82481_));
            boolean solid = Loaded.at(level, pos) && !level.m_8055_(pos).m_60795_();
            if (hit != null || solid || fire.age >= BossRules.FIREBALL_LIFE) {
                it.remove();
                this.burst(level, fire, to, hit);
            }
        }
    }

    /** How far {@code p} is from the line from {@code a} to {@code b}. */
    static double across(Vec3 p, Vec3 a, Vec3 b) {
        Vec3 ab = b.m_82546_(a);
        double l = ab.m_82556_();
        double t = l < 1.0E-9 ? 0.0 : Math.max(0.0, Math.min(1.0, p.m_82546_(a).m_82526_(ab) / l));
        return p.m_82554_(a.m_82549_(ab.m_82490_(t)));
    }

    /** A fireball bursts: whoever it struck takes its blow, everyone round it its splash, all of them set alight. */
    void burst(ServerLevel level, Fire fire, Vec3 at, ServerPlayer hit) {
        PieceNetwork.around(this, new S2CUoFx(S2CUoFx.BURST, fire.id, this.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            (float) fire.velocity.f_82479_, (float) fire.velocity.f_82480_, (float) fire.velocity.f_82481_, 0.0F, 0.0F, S2CUoFx.PYRE,
            (float) BossRules.FIREBALL_BURST, 0));
        com.hexhaki.piece.PieceSounds.playAt(this, at.f_82479_, at.f_82480_, at.f_82481_, UoSounds.EMBER_HIT, 4.0F, 0.8F);
        if (hit != null) {
            hit.m_6469_(this.m_269291_().m_269333_(this), BossRules.FIREBALL_DAMAGE);
            hit.m_20254_(BossRules.FIREBALL_FIRE);
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (p == hit || p.m_5833_() || p.m_7500_()) {
                continue;
            }
            double d = p.m_20182_().m_82520_(0.0, 0.9, 0.0).m_82554_(at);
            if (d < BossRules.FIREBALL_BURST) {
                p.m_6469_(this.m_269291_().m_269333_(this), (float) (BossRules.FIREBALL_SPLASH * (1.0 - 0.5 * d / BossRules.FIREBALL_BURST)));
                p.m_20254_(BossRules.FIREBALL_FIRE);
            }
        }
        level.m_8767_(ParticleTypes.f_123755_, at.f_82479_, at.f_82480_, at.f_82481_, 12, 1.0, 0.6, 1.0, 0.04);
    }

    // ------------------------------------------------------------------------------------------------------------ its bite

    @Override
    public boolean after(LivingEntity who) {
        return this.met && !this.quiet();
    }

    /** The blow of the clip it plays (Visual Haki sees it coming). */
    @Override
    public com.hexhaki.piece.haki.Strike next(LivingEntity at, long now, double closing) {
        double t = this.clipSeconds(0.0F);
        if (this.struck) {
            return null;
        }
        return switch (this.clip()) {
            case "bite" -> {
                Vec3 jaw = this.boneAt("jaw", "bite", BITE_AT);
                yield coming(now, BITE_AT - t, Math.hypot(jaw.f_82479_ - this.m_20185_(), jaw.f_82481_ - this.m_20189_()) + BossRules.BITE_HIT, false);
            }
            case "claw_slap_l", "claw_slap_r" -> coming(now, BossMotion.CLAW_AT - t, this.m_20205_() * 0.5 + BossRules.CLAW_NEAR, false);
            case "tail_sweep" -> coming(now, BossMotion.TAIL_AT - t, BossRules.TAIL_REACH, false);
            case "paw_slam" -> coming(now, BossMotion.SLAM_HIT - t, BossRules.QUAKE_REACH, false);
            case "fireball" -> coming(now, BossMotion.FIREBALL_AT - t, BossRules.GROUND_SHOT_FAR, true);
            case "air_fireball" -> coming(now, BossMotion.AIR_FIREBALL_AT - t, BossRules.GROUND_SHOT_FAR, true);
            case "fire_breath" -> coming(now, BREATH_FROM - t, BossRules.BREATH_LENGTH, false);
            case "air_fire_breath" -> coming(now, AIR_BREATH_FROM - t, BossRules.SKY_BREATH_LENGTH, false);
            default -> null;
        };
    }

    void biteLands(ServerLevel level) {
        Vec3 jaw = this.boneAt("jaw", "bite", BITE_AT);
        this.shake(1.0, 10, 32.0);
        level.m_8767_(ParticleTypes.f_123796_, jaw.f_82479_, jaw.f_82480_, jaw.f_82481_, 18, 1.0, 0.6, 1.0, 0.05);
        for (ServerPlayer p : level.m_6907_()) {
            // its jaws close where its own clip puts them, over whoever stands under them (it is far taller than a man)
            double across = Math.hypot(p.m_20185_() - jaw.f_82479_, p.m_20189_() - jaw.f_82481_);
            if (!p.m_5833_() && !p.m_7500_() && across < BossRules.BITE_HIT && p.m_20186_() > jaw.f_82480_ - 7.0 && p.m_20186_() < jaw.f_82480_ + 1.0) {
                p.m_6469_(this.m_269291_().m_269333_(this), BossRules.BITE_DAMAGE);
            }
        }
    }

    /** Its roar heard far off, and the view of everyone near shaken. */
    void roar() {
        this.sound(BossSounds.DRAGON_ROAR, 6.0F, 1.0F);
        this.shake(2.0, 50, 110.0);
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        boolean hurt = super.m_6469_(source, amount);
        if (hurt && this.m_217043_().m_188501_() < 0.03F && this.mode == GROUND && "ground_idle".equals(this.clip())) {
            this.roarShow();
        }
        return hurt;
    }

    @Override
    public void m_6667_(DamageSource source) {
        super.m_6667_(source);
        this.m_20242_(false);
        this.play("glide");
        this.roar();
        this.fires.clear();
        this.sun = null;
        if (this.fireball != null) {
            this.fireball.m_146870_();
            this.fireball = null;
        }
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
