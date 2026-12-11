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
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Pyrrhax, the Crimson Tyrant: the Red Dragon (the owner, 2026-12-10: "another legendary creature that spawns on the islands. Only on
 * islands ... Breath of fire, Bite, Flies and breaths fire, Bite, Wing slap, Jumps away if the enemy gets too close"): the owner's
 * red_dragon model on an island's ground. It walks at its foe and bites (its jaws close at {@link #BITE_AT}), breathes fire in a cone (from
 * its jaws while they are open: {@link #BREATH_FROM} to {@link #BREATH_TO}), sweeps whoever is at its side with its wings, leaps back from
 * anyone too close. Beaten, it falls; server/BossServer drops its mythical chest.
 * <p>5.6.7, 5.6.8: its neck reaches for its foe (its jaws closing where its foe is; its fire aimed from its fire socket at whoever it
 * burns); in the water it takes wing at once for the nearest dry land. It moves by the owner's clips alone (boss/BossPose, BossMotion).
 * <p>5.8.7, the owner's rework (a new, more detailed model with its own clips: hover, fast_flight, dive, takeoff, landing, look_*; the
 * owner: "make him look at the player when they're near, he always spawns flying and then crash landing on the floor by the player and
 * roar (cutscene) even with the command, he looks at players, bites, flies to gain distance and then shoots a bunch of fire balls (slow
 * that can be dodged ...) or a breath of fire. he can also slam his front paws on the ground to make an earthquake (shakes the player (s)
 * cameras a ton)"):
 * <ul>
 * <li>its entrance ({@link #enter}): it comes in from far off and high up, dives, crashes down by its foe (its landing clip, the ground
 * quaking) and roars (its roar: boss/BossPose.roar), everyone near watching (the intro's letterbox, the view turned on it), however it
 * came (found on an island or called by /hp dragon);</li>
 * <li>its look: its neck and head turn to whoever is nearest by the owner's look clips (boss/BossPose.look), never further;</li>
 * <li>its flight ({@link #SKY}): it takes off (its takeoff clip), flies off to gain distance, hovers facing its foe and either looses a
 * volley of slow fireballs at everyone near (each aimed where its mark stands as it flies: a step aside and it misses) or breathes a
 * long cone of fire from the air, then dives down in front of its foe and bites;</li>
 * <li>its paw slam: it crouches, springs and comes down on its forepaws (boss/BossPose.pawSlam); the ground quakes round it (whoever
 * stands on it within BossRules.QUAKE_REACH is hurt and thrown; whoever is in the air is missed) and everyone's view shakes hard.</li>
 * </ul>
 */
public final class RedDragon extends LegendBoss {
    static final String[] CLIPS = BossMotion.PYRRHAX_CLIPS;
    public static final double BITE_AT = 0.75;
    public static final double BREATH_FROM = 1.1;
    public static final double BREATH_TO = 3.0;
    /** The breath from the air: when it begins pouring in its hover_breath (seconds) and how long it pours (ticks). */
    public static final double AIR_BREATH_FROM = BossMotion.AIR_BREATH_FROM;
    public static final int AIR_BREATH = BossMotion.AIR_BREATH;
    /** When its flame began pouring from the air (its own age; the renderer draws it), and the wing slap's blow (ticks in). */
    static final EntityDataAccessor<Integer> FLAME_START = SynchedEntityData.m_135353_(RedDragon.class, EntityDataSerializers.f_135028_);
    static final int SLAP_HIT = 9;
    /** Its fireballs' ids (client/dragon/UoFx: S2CUoFx.PYRE), apart from the dragon fruit's own shots. */
    static final int SHOT_IDS = 0x40000000;
    private static int shots;
    /** Its paw slam's spring (seconds into it): it leaves the ground. */
    public static final double SLAM_LEAVE = 0.55;
    /** Its landing clip played from here as it crashes down (seconds: its legs part unfolded); its landing's feet touch at TOUCH. */
    public static final double CRASH_FROM = 0.85;

    static final int GROUND = 0;
    static final int AIR = 1;
    static final int LEAP = 2;
    static final int ENTER = 3;
    static final int SKY = 4;
    /** Its entrance's steps: coming in, crashed down, roaring. */
    static final int IN = 0;
    static final int DOWN = 1;
    static final int ROARING = 2;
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
    private int nextSlap;
    private int nextLeap;
    private int nextSlam;
    private int slapAt = -1000;
    private int alone;
    private int stuck;
    private double lastDistance = Double.MAX_VALUE;
    /** Dry land it makes for (out of the water), or null. */
    private BlockPos land;
    /** Where it comes down in its entrance, and where it hovers in its flight; null none. */
    private Vec3 aimed;
    private int volleyLeft;
    private int nextShot;
    private int volleyTurn;
    private int nextRoar;
    private boolean sprang;
    private double slamFrom;
    /** Its fireballs in flight (the server's own; each one drawn by every client near: S2CUoFx.PYRE). */
    private final List<Fire> fires = new ArrayList<>();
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
     * 5.8.7: its entrance, from where it is (far off and high up: server/BossServer.dragon) down onto {@code at} (dry ground by its foe):
     * it flies in fast, dives, crashes down and roars, all of it its intro (nothing struck, nothing taken).
     */
    public void enter(Vec3 at) {
        this.mode = ENTER;
        this.step = IN;
        this.modeAt = this.f_19797_;
        this.stepAt = this.f_19797_;
        this.aimed = at;
        this.met = true;
        this.m_20242_(true);
        this.play("fast_flight");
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
        return "fire_breath".equals(this.clip()) || "hover_breath".equals(this.clip());
    }

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.m_6084_()) {
            return;
        }
        this.fly(level);
        ServerPlayer foe = this.foe(level);
        this.alone = foe == null ? this.alone + 1 : 0;
        if (this.alone > 2400) {
            com.hexhaki.piece.server.BossServer.gone(level, this);
            this.m_146870_();
            return;
        }
        this.aim(foe);
        if (this.mode == ENTER) {
            this.entering(level, foe);
            return;
        }
        if (!this.met && foe != null) {
            // one met before its entrance was made (an old world's): its intro and its roar as it stands
            this.met = true;
            this.intro(BossRules.DRAGON, BossRules.DRAGON_TITLE);
            this.roarShow();
        }
        if (this.m_20069_() && this.mode != AIR && this.mode != SKY && !"bite".equals(this.clip())) {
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
        if ("fire_breath".equals(clip) || "roar".equals(clip) || "landing".equals(clip)) {
            if (foe != null && !"landing".equals(clip)) {
                this.face(foe.m_20182_(), 4.0F);
            }
            if (this.clipDone()) {
                this.play("ground_idle");
            }
            return;
        }
        if ("paw_slam".equals(clip)) {
            this.slamming(level, foe);
            return;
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
     * Where it looks and where its fire goes: its mark on its foe (5.8.7: its neck and head turned to it by the owner's look clips,
     * boss/BossPose.look), followed closely while it breathes (its flame turned from its fire socket toward it: client/dragon/UoFx and
     * {@link #breathing}); with no one near, straight ahead at its own height.
     */
    void aim(ServerPlayer foe) {
        if (foe == null) {
            double yaw = Math.toRadians(this.m_146908_());
            // along its snout as its clips hold it (about 13 degrees down from its head): no look laid on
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

    /** Its entrance: in fast, down in a dive, crashed down on its feet (the ground quaking), then its roar. */
    void entering(ServerLevel level, ServerPlayer foe) {
        int t = this.f_19797_ - this.stepAt;
        if (this.aimed == null || this.f_19797_ - this.modeAt > BossRules.ENTER_MOST + 60) {
            this.settle(); // never left hanging: down where it is
            return;
        }
        switch (this.step) {
            case IN -> {
                Vec3 to = this.aimed;
                Vec3 want = to.m_82546_(this.m_20182_());
                double far = Math.hypot(want.f_82479_, want.f_82481_);
                if (this.f_19797_ == this.modeAt + 1) {
                    this.intro(BossRules.DRAGON, BossRules.DRAGON_TITLE, Math.min(BossRules.ENTER_MOST, this.enterTicks()));
                    this.sound(BossSounds.WINGS, 6.0F, 0.6F);
                }
                if (far < 28.0 && !"dive".equals(this.clip())) {
                    this.play("dive");
                    this.sound(BossSounds.WINGS, 6.0F, 0.5F);
                }
                double speed = BossRules.ENTER_SPEED * (far < 12.0 ? 0.75 : 1.0);
                Vec3 v = want.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : want.m_82541_().m_82490_(speed);
                this.m_20256_(this.m_20184_().m_82490_(0.6).m_82549_(v.m_82490_(0.4)));
                this.face(to, 12.0F);
                double above = this.m_20186_() - to.f_82480_;
                if (above < 3.5 && far < 4.0 || this.m_20096_() || this.f_19862_ && far < 10.0) {
                    // the last of it: its landing clip from its legs unfolding, falling hard
                    this.step = DOWN;
                    this.stepAt = this.f_19797_;
                    this.playFrom("landing", CRASH_FROM);
                    this.m_20242_(false);
                    this.m_20256_(new Vec3(this.m_20184_().f_82479_ * 0.3, -0.8, this.m_20184_().f_82481_ * 0.3));
                }
            }
            case DOWN -> {
                if (this.m_20096_() || t > 20) {
                    if (t <= 20 || this.m_20096_()) {
                        this.crash(level);
                    }
                    this.step = ROARING;
                    this.stepAt = this.f_19797_;
                    this.m_20256_(Vec3.f_82478_);
                }
            }
            default -> {
                if (foe != null) {
                    this.face(foe.m_20182_(), 3.0F);
                }
                if ("landing".equals(this.clip()) && this.clipDone()) {
                    this.roarShow();
                }
                if ("roar".equals(this.clip()) && this.clipDone() || t > 140) {
                    this.mode = GROUND;
                    this.modeAt = this.f_19797_;
                    this.aimed = null;
                    this.play("ground_idle");
                    this.nextMove = this.f_19797_ + 10;
                }
            }
        }
    }

    /** About how long its entrance takes from now (ticks): its flight in, its landing, its roar. */
    int enterTicks() {
        double far = this.aimed == null ? 0.0 : this.aimed.m_82554_(this.m_20182_());
        return (int) Math.ceil(far / BossRules.ENTER_SPEED) + 22 + (int) Math.ceil(BossMotion.ROAR_LENGTH * 20.0) + 10;
    }

    /** Its entrance cut short (stuck, or loaded mid-way): down where it is, ready. */
    void settle() {
        this.mode = GROUND;
        this.modeAt = this.f_19797_;
        this.aimed = null;
        this.m_20242_(false);
        this.play("ground_idle");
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
        int ground = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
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

    /** Its roar: the owner's roar heard far off, the view of everyone near shaken, its head thrown up and its jaws wide (its roar clip). */
    void roarShow() {
        this.play("roar");
        this.roar();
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
                if (!level.m_46749_(BlockPos.m_274561_(x, level.m_5736_(), z))) {
                    continue;
                }
                int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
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
        int y = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz);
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

    // ------------------------------------------------------------------------------------------------------------ on the ground

    /** On the ground: walk at its foe; bite, breathe, slam, slap or leap by how near it is; take off now and then. */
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
        if (this.f_19797_ >= this.nextRoar && this.f_19797_ >= this.nextMove && this.m_217043_().m_188501_() < 0.015F) {
            this.roarShow();
            this.nextRoar = this.f_19797_ + 600 + this.m_217043_().m_188503_(400);
            this.nextMove = this.f_19797_ + 70;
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
            // 5.8.7: its paw slam, for a foe on its feet within its quake (more likely with more of them near)
            int near = this.near(level, BossRules.QUAKE_REACH);
            if (d <= BossRules.QUAKE_REACH && this.f_19797_ >= this.nextSlam && rel < 70.0
                && this.m_217043_().m_188501_() < (near > 1 ? 0.5F : 0.3F)) {
                this.slam();
                return;
            }
            if (d <= BossRules.BREATH_LENGTH && rel < 45.0 && this.m_217043_().m_188501_() < 0.5F) {
                this.play("fire_breath");
                this.nextMove = this.f_19797_ + 90;
                return;
            }
            // 5.7.0: it keeps to its feet (the owner: "not flying over and over"): up only for a foe far off, on the water or out of its
            // reach, or now and then after a while on the ground (5.8.7: to strike from afar, "flies to gain distance")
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

    // ------------------------------------------------------------------------------------------------------------ its paw slam

    void slam() {
        this.play("paw_slam");
        this.struck = false;
        this.sprang = false;
        this.nextSlam = this.f_19797_ + BossRules.PAW_SLAM_EVERY;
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
        if (this.clipDone()) {
            this.play("ground_idle");
        }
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

    // ------------------------------------------------------------------------------------------------------------ in the air

    void takeOff(ServerPlayer foe) {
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
     * 5.8.7 (the owner: "flies to gain distance and then shoots a bunch of fire balls (slow that can be dodged a the player(s)) or a
     * breath of fire"): up off the ground (its takeoff clip), away from its foe to {@link BossRules#SKY_FAR} off and
     * {@link BossRules#SKY_HEIGHT} up (fast), round to hover facing it, then its volley or its breath, then down in its dive to bite.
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
                if (s < 0.5) {
                    this.m_20256_(new Vec3(0.0, 0.0, 0.0)); // its crouch
                } else {
                    this.m_20256_(new Vec3(away.f_82479_ * 0.2, 0.55, away.f_82481_ * 0.2));
                    this.face(this.m_20182_().m_82549_(away), 6.0F);
                }
                if (this.clipDone()) {
                    this.aimed = this.perch(level, foe, away);
                    this.step = AWAY;
                    this.stepAt = this.f_19797_;
                    this.play("fast_flight");
                    this.sound(BossSounds.WINGS, 4.0F, 0.8F);
                }
            }
            case AWAY -> {
                Vec3 want = this.aimed.m_82546_(this.m_20182_());
                if (want.m_82553_() < 5.0 || t > BossRules.SKY_AWAY_MOST) {
                    this.step = HOVER;
                    this.stepAt = this.f_19797_;
                    this.play("hover");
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
                        this.play("hover_breath");
                        this.f_19804_.m_135381_(FLAME_START, this.f_19797_ + (int) Math.round(AIR_BREATH_FROM * 20.0));
                        this.sound(BossSounds.BREATH, 5.0F, 0.55F);
                    } else {
                        this.step = VOLLEY;
                        this.volleyLeft = Math.min(BossRules.VOLLEY_MOST, BossRules.VOLLEY + this.near(level, 48.0) - 1);
                        this.nextShot = this.f_19797_ + 4;
                    }
                }
            }
            case VOLLEY -> {
                this.keep();
                this.face(foe.m_20182_(), 7.0F);
                if (this.volleyLeft > 0 && this.f_19797_ >= this.nextShot) {
                    this.volleyLeft--;
                    this.nextShot = this.f_19797_ + BossRules.VOLLEY_EVERY;
                    this.shoot(level, this.target(level, foe));
                }
                if (this.volleyLeft <= 0 && this.f_19797_ >= this.nextShot + 12) {
                    this.toDive();
                }
            }
            default -> {
                this.keep();
                this.face(foe.m_20182_(), 5.0F);
                if ("hover_breath".equals(this.clip()) && this.clipDone()) {
                    this.play("hover");
                }
                if (t > AIR_BREATH + (int) Math.round(AIR_BREATH_FROM * 20.0) + 14) {
                    this.toDive();
                }
            }
        }
    }

    /** Where it hovers to strike from: {@link BossRules#SKY_FAR} from its foe the way it rose, {@link BossRules#SKY_HEIGHT} up. */
    Vec3 perch(ServerLevel level, ServerPlayer foe, Vec3 away) {
        double x = foe.m_20185_() + away.f_82479_ * BossRules.SKY_FAR;
        double z = foe.m_20189_() + away.f_82481_ * BossRules.SKY_FAR;
        int ground = level.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) Math.floor(x), (int) Math.floor(z));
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

    /** Its flight ended in its dive (in front of its foe, to bite: {@link #dive}). */
    void toDive() {
        this.mode = AIR;
        this.modeAt = this.f_19797_ - BossRules.FLY_TIME - 1;
        this.aimed = null;
        this.play("dive");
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
            if (!"hover".equals(this.clip())) {
                this.play("hover");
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

    /** Down on its feet from the air (its landing clip's last of it), facing on. */
    void touchDown(boolean hard) {
        this.mode = GROUND;
        this.modeAt = this.f_19797_;
        this.m_20242_(false);
        this.playFrom("landing", BossMotion.TOUCH - 0.1);
        this.shake(hard ? 1.2 : 0.8, 14, 48.0);
        this.nextMove = this.f_19797_ + 6;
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
            this.m_20256_(Vec3.f_82478_);
            this.face(foe.m_20182_(), 180.0F);
            this.touchDown(true);
            this.sound(BossSounds.WINGS, 4.0F, 0.6F);
            level.m_8767_(ParticleTypes.f_123796_, this.m_20185_(), ground + 0.2, this.m_20189_(), 60, 4.0, 0.3, 4.0, 0.08);
            this.nextMove = this.f_19797_ + 8; // and it bites at once
            return true;
        }
        if (!"dive".equals(this.clip())) {
            this.play("dive");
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
        String clip = air ? "hover_breath" : "fire_breath";
        double at = air ? AIR_BREATH_FROM + flame : BREATH_FROM + flame;
        Vec3 mouth = this.boneAt("fire_socket", clip, at);
        // 5.6.8: from its fire socket where its clip holds its head, toward its foe (the flame drawn the same way: client/dragon/UoFx)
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

    /** Its fireballs fly on: each bursts on whoever it comes upon, on the ground (or the sea), or at the end of its flight. */
    void fly(ServerLevel level) {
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
            boolean solid = level.m_46749_(pos) && !level.m_8055_(pos).m_60795_();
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

    // ------------------------------------------------------------------------------------------------------------ its blows

    void biteLands(ServerLevel level) {
        Vec3 jaw = this.boneAt("jaw", "bite", BITE_AT);
        this.shake(1.0, 10, 32.0);
        level.m_8767_(ParticleTypes.f_123796_, jaw.f_82479_, jaw.f_82480_, jaw.f_82481_, 18, 1.0, 0.6, 1.0, 0.05);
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

    /** The owner's roar (5.8.7: theirs at last), and the view of everyone near shaken. */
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
