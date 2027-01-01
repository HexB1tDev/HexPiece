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
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.beast.BeastBody;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.beast.BeastKind;
import com.hexhaki.piece.beast.BeastPose;
import com.hexhaki.piece.beast.BeastRules;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * A giant sea beast, one of beast/BeastKind (the Lord of the Coast, the Sea Cow, the Sea Lion, the Sea Zebra), a GeckoLib model at its
 * pack's own size, drawn by client/npc/SeaBeastRenderer with its clips laid by beast/BeastPose from what it is doing (synced: its pace,
 * its way in the water and since when, the action playing and since when). The pack's rules (Integration.txt): "Start surfacing below the
 * waterline and move the entity up with its controller ... Start bite and lunge from the underwater locomotion pose. Trigger damage
 * server-side at jaw contact".
 * <ul>
 *   <li>It swims itself through the water (steering its own motion): roaming deep (its back never shows), hunting, fleeing; it stops and
 *       turns at the water's edge; it never drowns. Out of the water it falls as anything does; ashore it goes back to the sea.</li>
 *   <li>It goes after players and the sea's people within {@link BeastRules#FOLLOW} who are in the water or within {@link
 *       BeastRules#NEAR_WATER} blocks of it. Finding them, it may rise to show itself first ({@link BeastRules#display}: surface,
 *       surface_idle, its roar, dive), then it chases (the chase loop) and strikes as it swims: a bite when its jaws are on them, a lunge
 *       (a dash) at them ahead, the Sea Cow's horn ram (a dash that throws), the Sea Zebra's head toss (throws up), a breach at someone
 *       over the water (it rears up out of it). The hit lands at the tick its clip's jaws meet (the pack's contact times), where its
 *       mouth is as it is drawn (beast/BeastBody over BeastRig), never from its middle.</li>
 *   <li>Its body is boxes nose to tail (npc/SeaBeastPart) laid where its bones are drawn: a blow anywhere on it hurts it and it flashes
 *       red.</li>
 *   <li>Every other mob near it swims away from it; the sea's people who see it run (4.2.8).</li>
 *   <li>Nothing stuns it; a Conqueror's Haki from a releaser of its kind's mastery or more spooks it ({@link #spook}): it dives and swims
 *       off, and is gone.</li>
 * </ul>
 * The world's count of them: server/SeaBeastServer (the Lord one at a time); alone a minute (no player near) it leaves.
 */
public class SeaBeast extends PathfinderMob implements GeoAnimatable, com.hexhaki.piece.world.Seas.Born, com.hexhaki.piece.haki.Strike.Thrower {
    static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.m_135353_(SeaBeast.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> ACTION_START = SynchedEntityData.m_135353_(SeaBeast.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> MODE = SynchedEntityData.m_135353_(SeaBeast.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> MODE_START = SynchedEntityData.m_135353_(SeaBeast.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> PACE = SynchedEntityData.m_135353_(SeaBeast.class, EntityDataSerializers.f_135028_);
    /** The game ticks' low bits the synced starts are kept in. */
    static final int LOW = 0x3FFFFFFF;
    /** Its pace's and lean's ease toward what it does (a share a tick), and its death's length past its clip (ticks). */
    static final double EASE = 0.12;
    static final int DEATH_AFTER = 30;
    /** The scripts it plays out: none, rising to the surface, lying at it, diving from it, a breach. */
    static final int FREE = 0;
    static final int RISING = 1;
    static final int LYING = 2;
    static final int DIVING = 3;
    static final int BREACHING = 4;

    public final BeastKind kind;
    private final BeastPose pose;
    private final BeastBody body;
    private final BeastPose.State state = new BeastPose.State();
    private final double[][] mats;
    private final double[][] partAt;
    private final double[] scratch = new double[3];
    final SeaBeastPart[] parts;
    private AnimatableInstanceCache cache;

    /** Drawn between ticks: the share of the tick the frame is at (client/npc/SeaBeastRenderer sets it). */
    public float renderPartial;
    /** Its pace and lean as its clips show them (eased toward what it does: both sides alike), last tick's and this tick's. */
    private double paceShown;
    private double paceShownO;
    private double lean;
    private double leanO;

    // the server's own
    private LivingEntity target;
    private long nextStrike;
    private boolean struck;
    private long nextLook;
    private Vec3 roamTo;
    private long roamUntil;
    private Vec3 fleeFrom;
    private long fleeUntil = -1;
    private long lonelySince = -1;
    /** 5.4.8: since when its prey has stood aboard a ship (-1: not aboard), and until when it leaves those aboard ships be. */
    private long campSince = -1;
    private long shipsAloofUntil = -1;
    private long strandedSince = -1;
    private long nextSound;
    private Vec3 cruise = Vec3.f_82478_;
    private long lastSwim = -10;
    private boolean turning;
    private long lastShown = -BeastRules.DISPLAY_EVERY;
    private int script = FREE;
    private long scriptStart;
    private double scriptFrom;
    private double scriptTo;
    private int action = -1;
    private long actionStart;
    private int pace = BeastRules.STILL;

    @SuppressWarnings("this-escape") // its parts hold their beast from the start (as the Ender Dragon's): they do nothing with it then
    public SeaBeast(EntityType<? extends SeaBeast> type, Level level, BeastKind kind) {
        super(type, level);
        this.kind = kind;
        this.f_19811_ = true; // drawn whatever its box shows: its body reaches far past it
        this.pose = BeastPose.of(kind);
        this.body = new BeastBody(this.pose.rig());
        this.mats = new double[this.pose.rig().size()][12];
        this.partAt = new double[this.body.bones.length][3];
        this.parts = new SeaBeastPart[this.body.bones.length];
        for (int i = 0; i < this.parts.length; i++) {
            this.parts[i] = new SeaBeastPart(this, (float) (this.body.width[i] * BeastKind.SIZE), (float) (this.body.height[i] * BeastKind.SIZE));
        }
    }

    /** Its mark of how far out it was born (world/Seas.far, blocks). */
    static final String FAR = "HexPieceFar";
    /** How far out it was born, and each blow's divisor: a creature holds only so much health (BossRules.scale). */
    private double far;
    private double scale = 1.0;

    /** Come into the world (server/SeaBeastServer): as strong as the sea it was born in, wherever it swims since. */
    public void born() {
        CompoundTag data = this.getPersistentData();
        boolean first = !data.m_128441_(FAR);
        if (first) {
            data.m_128347_(FAR, com.hexhaki.piece.server.SeasServer.far(this.m_9236_(), this.m_20185_(), this.m_20189_()));
        }
        this.far = data.m_128459_(FAR);
        double health = this.kind.health * com.hexhaki.piece.world.Seas.beast(this.far);
        this.scale = com.hexhaki.piece.boss.BossRules.scale(health);
        if (first) {
            this.m_21051_(Attributes.f_22276_).m_22100_(health / this.scale);
            this.m_21153_(this.m_21233_());
        }
    }

    /** Its health in all, as fought through. */
    public double healthMost() {
        return this.m_21233_() * this.scale;
    }

    @Override
    public double might() {
        return com.hexhaki.piece.world.Seas.damage(this.far);
    }

    @Override
    public double worth() {
        return com.hexhaki.piece.world.Seas.beast(this.far);
    }

    public static AttributeSupplier.Builder attributes(BeastKind kind) {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, kind.health)
            .m_22268_(Attributes.f_22279_, kind.hunt)
            .m_22268_(Attributes.f_22277_, BeastRules.FOLLOW)
            .m_22268_(Attributes.f_22278_, 1.0)
            .m_22268_(Attributes.f_22284_, 6.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(ACTION, -1);
        this.f_19804_.m_135372_(ACTION_START, 0);
        this.f_19804_.m_135372_(MODE, BeastPose.UNDER);
        this.f_19804_.m_135372_(MODE_START, 0);
        this.f_19804_.m_135372_(PACE, BeastRules.STILL);
    }

    // ------------------------------------------------------------------------------------------------------ its body

    @Override
    public void m_20234_(int id) {
        super.m_20234_(id);
        for (int i = 0; i < this.parts.length; i++) {
            this.parts[i].m_20234_(id + i + 1);
        }
    }

    public boolean isMultipartEntity() {
        return true;
    }

    public net.minecraftforge.entity.PartEntity<?>[] getParts() {
        return this.parts;
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        // its pace and lean eased toward what it does (its clips blend by them), then its body's boxes laid where its bones are
        this.paceShownO = this.paceShown;
        double want = this.f_19804_.m_135370_(PACE);
        this.paceShown += Math.max(-EASE, Math.min(EASE, want - this.paceShown));
        this.leanO = this.lean;
        double turned = wrap(this.m_146908_() - this.f_19859_);
        double target = this.state.mode == BeastPose.SURFACE ? 0.0 : BeastRules.lean(turned, this.kind.length);
        this.lean += (target - this.lean) * 0.2;
        placeParts();
    }

    /** Its bones as they are drawn {@code partial} into this tick: its clips by its state (BeastPose), into {@link #mats}. */
    public double[][] posed(float partial) {
        long now = this.m_9236_().m_46467_();
        BeastPose.State s = this.state;
        s.seconds = (this.f_19797_ + partial) / 20.0;
        s.pace = this.paceShownO + (this.paceShown - this.paceShownO) * partial;
        s.turn = this.leanO + (this.lean - this.leanO) * partial;
        s.mode = this.f_19804_.m_135370_(MODE);
        s.modeAge = age(this.f_19804_.m_135370_(MODE_START), now, partial);
        s.action = this.f_19804_.m_135370_(ACTION);
        s.actionAge = age(this.f_19804_.m_135370_(ACTION_START), now, partial);
        s.hurtAge = this.f_20916_ > 0 ? (10 - this.f_20916_ + partial) / 20.0 : -1.0;
        s.deathAge = this.f_20919_ > 0 ? (this.f_20919_ - 1 + partial) / 20.0 : -1.0;
        double[][] bones = this.pose.compute(s);
        this.pose.rig().solve(bones, this.mats);
        return bones;
    }

    /** Its bones' names, in the order {@link #posed} lays them. */
    public String[] rigNames() {
        return this.pose.rig().names;
    }

    /** Seconds since a synced start (the game ticks' low bits), {@code partial} into this tick. */
    static double age(int start, long now, float partial) {
        int ticks = ((int) (now & LOW) - start) & LOW;
        if (ticks > LOW / 2) {
            ticks = 0; // a start a moment ahead of this side's clock
        }
        return (ticks + partial) / 20.0;
    }

    /** Its body's boxes laid where its bones are, both sides (a player's blow is aimed on its own side). */
    void placeParts() {
        posed(0.0F);
        this.body.place(this.mats, this.partAt);
        double yaw = this.m_146908_();
        double pitch = this.m_146909_();
        for (int i = 0; i < this.parts.length; i++) {
            double[] c = this.partAt[i];
            BeastBody.world(c[0] * BeastKind.SIZE, c[1] * BeastKind.SIZE, c[2] * BeastKind.SIZE, yaw, pitch, this.scratch);
            SeaBeastPart part = this.parts[i];
            part.f_19854_ = part.m_20185_();
            part.f_19855_ = part.m_20186_();
            part.f_19856_ = part.m_20189_();
            part.m_6034_(this.m_20185_() + this.scratch[0], this.m_20186_() + this.scratch[1] - this.body.height[i] * BeastKind.SIZE * 0.5,
                this.m_20189_() + this.scratch[2]);
        }
    }

    /** Where its mouth is in the world now (its jaws as they are drawn this tick). */
    public Vec3 mouth() {
        posed(0.0F);
        this.body.mouth(this.mats, this.scratch);
        return world(this.scratch[0], this.scratch[1], this.scratch[2]);
    }

    /** Where its mouth would be at {@code seconds} into the strike {@code action}, swimming as it is now. */
    Vec3 mouthAt(int action, double seconds) {
        BeastPose.State s = this.state;
        posed(0.0F);
        s.action = action;
        s.actionAge = seconds;
        s.hurtAge = -1.0;
        this.pose.rig().solve(this.pose.compute(s), this.mats);
        this.body.mouth(this.mats, this.scratch);
        return world(this.scratch[0], this.scratch[1], this.scratch[2]);
    }

    /** A point of its model frame in the world (about its feet, turned to its heading, tilted by its pitch). */
    Vec3 world(double x, double y, double z) {
        double[] out = new double[3];
        BeastBody.world(x * BeastKind.SIZE, y * BeastKind.SIZE, z * BeastKind.SIZE, this.m_146908_(), this.m_146909_(), out);
        return new Vec3(this.m_20185_() + out[0], this.m_20186_() + out[1], this.m_20189_() + out[2]);
    }

    /** Its head: its head bone's middle in the world. */
    public Vec3 head() {
        posed(0.0F);
        int i = this.pose.rig().index(this.kind.head);
        if (i < 0) {
            return this.m_20182_();
        }
        double[] c = this.pose.rig().centre(i);
        com.hexhaki.piece.beast.BeastRig.apply(this.mats[i], c[0], c[1], c[2], this.scratch);
        return world(this.scratch[0], this.scratch[1], this.scratch[2]);
    }

    // ------------------------------------------------------------------------------------------------------ never stunned, never drowned

    // ------------------------------------------------------------------------------------------------------ the bosses' guard

    /* No move moves, holds or stuns a sea beast (boss/BossGuard): only its own code changes its motion, place, mount, gravity or AI. */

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

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        String id = source.m_19385_();
        if ("drown".equals(id) || "inWall".equals(id) || "cramming".equals(id)) {
            return false; // a sea king does not drown, nor choke in the sea floor it brushes
        }
        boolean hurt = super.m_6469_(source, (float) (amount / this.scale));
        if (hurt && this.m_9236_() instanceof ServerLevel level && level.m_46467_() >= this.nextSound) {
            this.nextSound = level.m_46467_() + 12;
            cry("hurt", 2.5F);
        }
        if (hurt && this.fleeUntil < 0 && source.m_7639_() instanceof LivingEntity attacker && attacker != this && wanted(attacker)) {
            this.target = attacker; // whoever strikes it from the water or its edge is its next meal
        }
        return hurt;
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false; // never despawned by distance: server/SeaBeastServer and its own loneliness let it go
    }

    /**
     * Dead, what it ate comes up to the surface over it: fish of The Catch and a few of the cookbook's dishes (npc/BeastSpoils picks them;
     * the Lord of the Coast gives twice as much, and a chest it had swallowed: CrateLoot.LORD).
     */
    @Override
    protected void m_7472_(DamageSource source, int looting, boolean recentlyHit) {
        super.m_7472_(source, looting, recentlyHit);
        if (!(this.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        int top = surface(level, this.m_20185_(), this.m_20189_());
        double y = Math.max(this.m_20186_(), top + 0.3);
        if (this.kind == BeastKind.LORD) {
            java.util.function.IntUnaryOperator rand = this.m_217043_()::m_188503_;
            int rank = com.hexhaki.piece.fleet.CrateLoot.rank(
                com.hexhaki.piece.world.Seas.tilt(com.hexhaki.piece.fleet.CrateLoot.LORD, com.hexhaki.piece.world.Seas.sea(this.far)), rand);
            java.util.List<net.minecraft.world.item.ItemStack> stacks = com.hexhaki.piece.fleet.FloatingCrate.stacks(
                com.hexhaki.piece.fleet.CrateLoot.roll(rank, rand.applyAsInt(2) == 0 ? "pirate" : "marine", rand));
            stacks.add(0, com.hexhaki.piece.hexes.HexItem.of(com.hexhaki.piece.hexes.HexRules.cargo(2, new int[] {rank}, rand)[0]));
            com.hexhaki.piece.fleet.FloatingCrate.throwUp(level, this.m_20185_(), y + 1.0, this.m_20189_(), 0.0, 0.3, 0.0, stacks, rank);
        }
        for (String id : BeastSpoils.pick(this.kind == BeastKind.LORD, looting, this.m_217043_()::m_188503_)) {
            net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> food = com.hexhaki.piece.PieceItems.SEAFOOD.get(id);
            if (food == null) {
                continue;
            }
            net.minecraft.world.entity.item.ItemEntity item = this.m_19983_(new net.minecraft.world.item.ItemStack(food.get()));
            if (item != null) {
                double a = this.m_217043_().m_188500_() * Math.PI * 2.0;
                double r = 1.0 + this.m_217043_().m_188500_() * this.kind.boxWidth() * 0.5;
                item.m_6034_(this.m_20185_() + Math.cos(a) * r, y, this.m_20189_() + Math.sin(a) * r);
            }
        }
    }

    /** Dead, it plays its death clip out and sinks, then is gone (Minecraft's own takes a second and puffs smoke). */
    @Override
    protected void m_6153_() {
        this.f_20919_++;
        this.m_20256_(new Vec3(0.0, -0.03, 0.0));
        if (!this.m_9236_().f_46443_ && this.f_20919_ >= (int) Math.ceil(this.pose.length("death") * 20.0) + DEATH_AFTER && !this.m_213877_()) {
            this.m_146870_();
        }
    }

    /** It shrugs off every stun the game knows: slowness, weakness, and the original's forced Conqueror's stun. */
    void unstunned() {
        this.m_21195_(MobEffects.f_19597_);
        this.m_21195_(MobEffects.f_19613_);
        this.getPersistentData().m_128473_("HexHakiForcedConquerorStunUntil");
    }

    /** A strong Conqueror's Haki from {@code from} spooks it: it dives and swims off, and is gone (BeastRules.FLEE_TICKS). */
    public void spook(Vec3 from) {
        if (this.fleeUntil >= 0 || !(this.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        this.fleeFrom = from;
        this.fleeUntil = level.m_46467_() + BeastRules.FLEE_TICKS;
        this.target = null;
        end();
        if (this.script == RISING || this.script == LYING) {
            dive(level.m_46467_());
        } else {
            this.script = FREE;
        }
        cry("spooked", 3.0F);
    }

    /** Whom it hunts now, or null (the server's). */
    public LivingEntity prey() {
        return this.target;
    }

    public boolean fleeing() {
        return this.fleeUntil >= 0;
    }

    void cry(String what, float volume) {
        PieceSounds.play(this, BeastRules.sound(this.kind, what), volume, 1.0F);
    }

    // ------------------------------------------------------------------------------------------------------ the tick

    @Override
    protected void m_8024_() {
        super.m_8024_();
        if (!(this.m_9236_() instanceof ServerLevel level) || !this.m_6084_()) {
            return;
        }
        long now = level.m_46467_();
        unstunned();
        this.m_20242_(this.m_20069_() || this.script == BREACHING);
        if (PathPace.beat(now, this, 4)) {
            avoided(level);
        }
        if (PathPace.beat(now, this, 10)) {
            scares(level, now);
        }
        if (now >= this.nextSound && this.m_217043_().m_188501_() < 0.01F) {
            this.nextSound = now + 160;
            cry("ambient", 3.5F);
        }
        int paceNow = BeastRules.STILL;
        if (this.fleeUntil >= 0) {
            if (this.script == DIVING) {
                scripted(level, now);
            } else {
                flee(level, now);
            }
            setPace(BeastRules.CHASE);
            return;
        }
        if (lonely(level, now) || stranded(level, now)) {
            return;
        }
        if (this.action >= 0) {
            strike(level, now);
        }
        if (this.script != FREE) {
            scripted(level, now);
            setPace(this.script == DIVING ? BeastRules.SWIM : BeastRules.STILL);
            return;
        }
        if (this.action >= 0) {
            setPace(BeastRules.CHASE);
            return;
        }
        if (now >= this.nextLook) {
            this.nextLook = now + 10;
            if (this.target == null || !wanted(this.target)) {
                LivingEntity found = find(level);
                if (found != null && this.target == null && BeastRules.display(now, this.lastShown, found.m_20182_().m_82554_(this.m_20182_()),
                    this.m_217043_().m_188500_())) {
                    this.target = found;
                    rise(level, now);
                    return;
                }
                this.target = found;
            }
        }
        if (this.target != null && camped(level, now)) {
            return;
        }
        if (this.target != null) {
            hunt(level, now);
            paceNow = BeastRules.CHASE;
        } else {
            roam(level, now);
            paceNow = BeastRules.SWIM;
        }
        setPace(paceNow);
    }

    void setPace(int pace) {
        if (this.pace != pace) {
            this.pace = pace;
            this.f_19804_.m_135381_(PACE, pace);
        }
    }

    void setMode(int mode, long now) {
        this.f_19804_.m_135381_(MODE, mode);
        this.f_19804_.m_135381_(MODE_START, (int) (now & LOW));
    }

    /** Everything else near it swims away from it: fish, squids, guardians. */
    void avoided(ServerLevel level) {
        double reach = BeastRules.avoid(this.kind);
        Vec3 middle = this.m_20182_();
        for (Mob mob : level.m_6443_(Mob.class, this.m_20191_().m_82400_(reach), m -> m != this && m.m_6084_() && !(m instanceof SeaBeast))) {
            Vec3 away = mob.m_20182_().m_82546_(middle);
            double d = away.m_82553_();
            if (d < 1.0E-3 || d > reach) {
                continue;
            }
            Vec3 push = new Vec3(away.f_82479_ / d, mob.m_20069_() ? away.f_82480_ / d * 0.4 : 0.0, away.f_82481_ / d)
                .m_82490_(BeastRules.AVOID_PUSH * (0.5 + 0.5 * (1.0 - d / reach)));
            mob.m_20256_(mob.m_20184_().m_82549_(push));
            float yaw = (float) Math.toDegrees(Math.atan2(-away.f_82479_, away.f_82481_));
            mob.m_146922_(yaw);
            mob.f_20883_ = yaw;
        }
    }

    /**
     * The sea's people who see it (within SCARES blocks of its head
     * while it is at or near the surface, within SCARES_CLOSE whatever its depth) run from it: pirates and marines leave their fights,
     * townsfolk and children flee inland.
     */
    void scares(ServerLevel level, long now) {
        if (!seen()) {
            return;
        }
        Vec3 head = head();
        double reach = nearSurface() ? BeastRules.SCARES : BeastRules.SCARES_CLOSE;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, this.m_20191_().m_82400_(reach + this.kind.length * 0.5), b -> b.m_6084_()
            && b.m_20182_().m_82554_(head) < reach)) {
            if (body instanceof SeaFighter fighter) {
                fighter.flee(this, now);
            } else if (body instanceof Civilian civilian) {
                civilian.run(this, now);
            } else if (body instanceof Child child) {
                child.run(this, now);
            }
        }
    }

    /** 4.2.8: whether the sea's people can see it to fear it (alive, not fleeing off itself). */
    boolean seen() {
        return this.m_6084_() && this.fleeUntil < 0;
    }

    /** 4.2.8: whether it is about {@code at} (near it at the surface, close at any depth): the sea's talk is afraid. */
    public boolean about(Vec3 at) {
        double d = at.m_82554_(this.m_20182_());
        return seen() && (d < BeastRules.SCARES_CLOSE + this.kind.length * 0.5 || d < BeastRules.SCARES * 2.0 && nearSurface());
    }

    /** Whether it may go after {@code body}: alive, a player (not creative, not a spectator) or one of the sea's people, near, wet. */
    /**
     * It never camps a ship: its prey aboard one for {@link BeastRules#CAMP_TICKS}, it gives up: it lets go, dives if it lies at the
     * surface, swims off the other way and leaves everyone aboard a ship be for {@link BeastRules#ALOOF_TICKS}. True when it gave up this
     * tick.
     */
    boolean camped(ServerLevel level, long now) {
        if (!com.hexhaki.piece.fleet.Decks.onShip(this.target)) {
            this.campSince = -1;
            return false;
        }
        if (this.campSince < 0) {
            this.campSince = now;
        }
        if (now - this.campSince < BeastRules.CAMP_TICKS || this.action >= 0) {
            return false;
        }
        this.campSince = -1;
        this.shipsAloofUntil = now + BeastRules.ALOOF_TICKS;
        this.target = null;
        if (this.script == RISING || this.script == LYING) {
            dive(now);
        }
        this.roamTo = place(level, this.m_20182_(), true);
        this.roamUntil = now + 400;
        return true;
    }

    boolean wanted(LivingEntity body) {
        if (body == null || body == this || !body.m_6084_() || body.m_5833_() || body.m_9236_() != this.m_9236_()) {
            return false;
        }
        if (this.shipsAloofUntil >= 0 && this.m_9236_().m_46467_() < this.shipsAloofUntil && com.hexhaki.piece.fleet.Decks.onShip(body)) {
            return false; // 5.4.8: it gave up on those aboard ships a while (camped)
        }
        if (body instanceof Player player) {
            if (player.m_7500_()) {
                return false; // creative
            }
        } else if (!(body instanceof SeaFighter) && !(body instanceof Civilian) && !(body instanceof Child)) {
            return false;
        }
        return body.m_20280_(this) < BeastRules.FOLLOW * BeastRules.FOLLOW && near(body);
    }

    /** In the water, or within BeastRules.NEAR_WATER blocks of it: it goes after no one further inland. */
    boolean near(LivingEntity body) {
        if (body.m_20069_()) {
            return true;
        }
        int r = BeastRules.NEAR_WATER;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                for (int dy = -r; dy <= 1; dy++) {
                    BlockPos at = BlockPos.m_274561_(body.m_20185_() + dx, body.m_20186_() + dy + 0.1, body.m_20189_() + dz);
                    if (!this.m_9236_().m_6425_(at).m_76178_()) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    LivingEntity find(ServerLevel level) {
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, this.m_20191_().m_82400_(BeastRules.FOLLOW), this::wanted)) {
            double d = body.m_20280_(this);
            if (d < bestD) {
                bestD = d;
                best = body;
            }
        }
        return best;
    }

    /** The sea's surface over it (the first block above the water's top), and the sea floor under it. */
    int surface(ServerLevel level, double x, double z) {
        return Loaded.height(level, Heightmap.Types.WORLD_SURFACE, (int) Math.floor(x), (int) Math.floor(z));
    }

    int floor(ServerLevel level, double x, double z) {
        return Loaded.height(level, Heightmap.Types.OCEAN_FLOOR, (int) Math.floor(x), (int) Math.floor(z));
    }

    /** Its feet as high as they lie when it is at the surface (the kind's waterline under the surface). */
    double surfaceY(ServerLevel level) {
        return surface(level, this.m_20185_(), this.m_20189_()) - this.kind.waterline();
    }

    /** Within its waterline and a little of the surface: near enough to breach, seen by the sea's people. */
    boolean nearSurface() {
        if (!(this.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        return this.m_20186_() > surfaceY(level) - 3.0;
    }

    /**
     * Swims toward {@code to} at {@code speed} (blocks a tick) as a sea serpent does: on along its own heading, turning toward it no
     * tighter than its body allows (BeastRules.turn), climbing or diving toward it (20 degrees at most); roaming ({@code rise} false) its
     * back always under (BeastKind.under), hunting up to the surface (its waterline), never down into the sea floor. Its motion is its own
     * (what the water's drag takes is made up each tick). Land, or water too shallow for it, ahead: it slows and turns hard, true then.
     */
    boolean swim(ServerLevel level, Vec3 to, double speed, long now, boolean rise) {
        Vec3 here = this.m_20182_();
        Vec3 way = to.m_82546_(here);
        double d = way.m_82553_();
        if (now - this.lastSwim > 2) {
            this.cruise = this.m_20184_(); // from a strike, a breach: on from what it is doing
        }
        this.lastSwim = now;
        float most = BeastRules.turn(speed, this.kind.length);
        face(way, most);
        if (!this.m_20069_()) {
            return false;
        }
        double flat = Math.hypot(way.f_82479_, way.f_82481_);
        double ceiling = surface(level, here.f_82479_, here.f_82481_) - (rise ? this.kind.waterline() + 0.5 : this.kind.under());
        double bottom = floor(level, here.f_82479_, here.f_82481_) + 0.5;
        double goalY = Math.max(bottom, Math.min(ceiling, to.f_82480_));
        double pitch = flat < 1.0E-3 ? 0.0 : Math.max(-20.0, Math.min(20.0, Math.toDegrees(-Math.atan2(goalY - here.f_82480_, Math.max(1.0, flat)))));
        float tilt = this.m_146909_();
        this.m_146926_(tilt + (float) Math.max(-1.5, Math.min(1.5, pitch - tilt)));
        double yaw = Math.toRadians(this.m_146908_());
        Vec3 ahead = new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
        boolean shore = shore(level, ahead);
        if (shore) {
            face(way, most * 2.0F); // 4.3.2: at the shore it slows and turns hard, never stopping dead
        }
        double go = Math.min(shore ? speed * 0.35 : speed, Math.max(d * 0.25, this.kind.roam * 0.5));
        double climb = Math.max(-0.25, Math.min(0.25, (goalY - here.f_82480_) * 0.08));
        Vec3 want = new Vec3(ahead.f_82479_ * go, climb, ahead.f_82481_ * go);
        this.cruise = this.cruise.m_82549_(want.m_82546_(this.cruise).m_82490_(0.15));
        this.m_20256_(this.cruise);
        return shore;
    }

    /** Land, or water too shallow for it, ahead of its head on its heading {@code ahead} (half its length on and some). */
    boolean shore(ServerLevel level, Vec3 ahead) {
        Vec3 head = head();
        double reach = 4.0 + this.kind.length * 0.3;
        double x = head.f_82479_ + ahead.f_82479_ * reach;
        double z = head.f_82481_ + ahead.f_82481_ * reach;
        int top = surface(level, x, z);
        if (level.m_6425_(BlockPos.m_274561_(x, top - 1.0, z)).m_76178_()) {
            return true; // land
        }
        return top - floor(level, x, z) < this.kind.waterline() + 2.0;
    }

    /** Turns its body toward {@code way} (level), at most {@code most} degrees this tick. */
    void face(Vec3 way, float most) {
        if (Math.hypot(way.f_82479_, way.f_82481_) < 1.0E-3) {
            return;
        }
        float yaw = (float) Math.toDegrees(Math.atan2(-way.f_82479_, way.f_82481_));
        float now = this.m_146908_();
        float turned = now + Math.max(-most, Math.min(most, (float) wrap(yaw - now)));
        this.m_146922_(turned);
        this.f_20883_ = turned;
        this.f_20885_ = turned;
    }

    static double wrap(double degrees) {
        double d = degrees % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        }
        if (d < -180.0) {
            d += 360.0;
        }
        return d;
    }

    /** Roaming: on to a place in open water 40 to 100 blocks off, mostly ahead of it, deep; land ahead: a place behind it, turning round. */
    void roam(ServerLevel level, long now) {
        Vec3 here = this.m_20182_();
        if (this.roamTo == null || now >= this.roamUntil || this.roamTo.m_82554_(here) < 10.0) {
            this.roamTo = place(level, here, false);
            this.roamUntil = now + 300 + this.m_217043_().m_188503_(300);
        }
        if (swim(level, this.roamTo, this.kind.roam, now, false) && !this.turning) {
            this.roamTo = place(level, here, true);
            this.roamUntil = now + 300;
            this.turning = true;
        } else if (this.turning && !shore(level, aheadLevel())) {
            this.turning = false;
        }
    }

    /** Its heading, level. */
    Vec3 aheadLevel() {
        double yaw = Math.toRadians(this.m_146908_());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    /** A place in open water to roam to: ahead of it (or behind it, {@code back}), deep enough for it. */
    Vec3 place(ServerLevel level, Vec3 here, boolean back) {
        double heading = Math.toRadians(this.m_146908_());
        for (int tries = 0; tries < 12; tries++) {
            double spread = tries < 8 ? Math.toRadians(100.0) : Math.PI;
            double a = heading + (back ? Math.PI : 0.0) + (this.m_217043_().m_188500_() * 2.0 - 1.0) * spread;
            double r = 40.0 + this.m_217043_().m_188500_() * 60.0;
            double x = here.f_82479_ - Math.sin(a) * r;
            double z = here.f_82481_ + Math.cos(a) * r;
            int top = surface(level, x, z);
            int bottom = floor(level, x, z);
            if (top - bottom < this.kind.under() + 2 || level.m_6425_(BlockPos.m_274561_(x, top - 1.0, z)).m_76178_()) {
                continue;
            }
            double high = top - this.kind.under();
            double low = bottom + 1.0;
            double y = low >= high ? low : low + this.m_217043_().m_188500_() * (high - low);
            return new Vec3(x, y, z);
        }
        return here.m_82549_(aheadLevel().m_82490_(back ? -40.0 : 40.0));
    }

    /** Swims at its prey and strikes as it comes (BeastRules.strike): a bite, a lunge, its own move, a breach at someone over the water. */
    void hunt(ServerLevel level, long now) {
        LivingEntity t = this.target;
        Vec3 aim = t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0);
        if (now >= this.nextStrike) {
            Vec3 head = head();
            double distance = aim.m_82554_(head);
            if (distance < BeastRules.lungeReach(this.kind) * 1.5) {
                double jaws = mouthAt(0, this.kind.biteAt).m_82554_(aim);
                int water = surface(level, aim.f_82479_, aim.f_82481_);
                boolean over = !t.m_20069_() && this.m_20069_() && nearSurface();
                double above = t.m_20186_() - water;
                int chosen = BeastRules.strike(this.kind, distance, ahead(aim, 50.0), over, above, jaws, this.m_217043_().m_188500_());
                if (chosen >= 0) {
                    begin(chosen, now, t);
                    return;
                }
            }
        }
        swim(level, aim, this.kind.hunt, now, true);
    }

    /** Whether {@code at} is within {@code degrees} of the way it faces (level). */
    boolean ahead(Vec3 at, double degrees) {
        Vec3 way = at.m_82546_(this.m_20182_());
        double flat = Math.hypot(way.f_82479_, way.f_82481_);
        if (flat < 1.0E-3) {
            return true;
        }
        Vec3 facing = aheadLevel();
        double cos = (way.f_82479_ * facing.f_82479_ + way.f_82481_ * facing.f_82481_) / flat;
        return cos >= Math.cos(Math.toRadians(degrees));
    }

    /** A strike begins (BeastPose.ACTIONS' number): its clip on every client, its sound (one: the snap or its roar). */
    void begin(int action, long now, LivingEntity at) {
        this.action = action;
        this.actionStart = now;
        this.struck = false;
        this.f_19804_.m_135381_(ACTION, action);
        this.f_19804_.m_135381_(ACTION_START, (int) (now & LOW));
        if (action == 2 && this.m_9236_() instanceof ServerLevel level) {
            // the breach: it rears up out of the water at them (its clip's own lift and pitch, and the controller's: BeastRules.breach)
            this.script = BREACHING;
            this.scriptStart = now;
            this.scriptFrom = Math.min(this.m_20186_(), surfaceY(level));
            this.scriptTo = Math.max(0.0, Math.min(5.0, at.m_20186_() - surface(level, at.m_20185_(), at.m_20189_()) - 1.5));
            cry("splash", 3.0F);
            return;
        }
        cry(action == 0 ? "snap" : "roar", 3.0F);
    }

    void end() {
        this.action = -1;
        this.f_19804_.m_135381_(ACTION, -1);
    }

    /** Its strike played out: the dash of a lunge or a horn ram, and the hit at the clip's contact, where its jaws (or horns) are. */
    void strike(ServerLevel level, long now) {
        String name = BeastPose.ACTIONS[this.action];
        double length = this.pose.length(name);
        double age = (now - this.actionStart) / 20.0;
        double contact = BeastRules.contact(this.kind, this.action, length);
        LivingEntity t = this.target != null && this.target.m_6084_() ? this.target : null;
        if (this.script != BREACHING && this.action != 3) {
            if (t != null) {
                face(t.m_20182_().m_82546_(this.m_20182_()), BeastRules.turn(this.kind.hunt, this.kind.length) * 1.5F);
            }
            boolean dash = (this.action == 1 || this.action == 4) && age >= contact * 0.35 && age < contact;
            if (dash && t != null) {
                // the dash: at its prey, no further than its jaws reaching them by the contact
                Vec3 way = t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0).m_82546_(mouthAt(this.action, contact));
                double d = way.m_82553_();
                double ticks = Math.max(1.0, (contact - age) * 20.0);
                double go = Math.min(BeastRules.lungeReach(this.kind) / Math.max(1.0, contact * 0.65 * 20.0) * 1.6, d / ticks);
                Vec3 v = d < 1.0E-3 ? Vec3.f_82478_ : way.m_82490_(go / d);
                this.m_20256_(this.m_20069_() ? v : new Vec3(v.f_82479_, this.m_20184_().f_82480_, v.f_82481_));
                this.cruise = this.m_20184_();
            } else if (t != null && this.m_20069_()) {
                swim(level, t.m_20182_().m_82520_(0.0, t.m_20206_() * 0.5, 0.0), this.kind.hunt * 0.6, now, true);
            } else {
                this.m_20256_(this.m_20184_().m_82490_(0.9));
            }
        }
        if (!this.struck && contact >= 0.0 && age >= contact) {
            this.struck = true;
            land(level, t);
        }
        if (age >= length) {
            end();
            this.nextStrike = now + BeastRules.REST;
            if (this.script == BREACHING) {
                this.script = FREE;
            }
        }
    }

    @Override
    public boolean after(LivingEntity who) {
        return who != null && this.target == who;
    }

    /** The strike under way, its jaws (or horns) where they will be at the contact (Visual Haki sees it coming). */
    @Override
    public com.hexhaki.piece.haki.Strike next(LivingEntity at, long now, double closing) {
        if (this.action < 0 || this.action >= BeastPose.ACTIONS.length || this.struck) {
            return null;
        }
        double contact = BeastRules.contact(this.kind, this.action, this.pose.length(BeastPose.ACTIONS[this.action]));
        if (contact < 0.0) {
            return null;
        }
        Vec3 jaws = mouthAt(this.action, contact);
        double out = Math.hypot(jaws.f_82479_ - this.m_20185_(), jaws.f_82481_ - this.m_20189_());
        double dash = this.action == 1 || this.action == 4 ? BeastRules.lungeReach(this.kind) : 0.0;
        return com.hexhaki.piece.haki.Strike.blow(Math.max(now, this.actionStart + (long) Math.ceil(contact * 20.0)),
            out + dash + BeastRules.biteReach(this.kind) * (this.action == 2 ? 1.6 : 1.4));
    }

    /** The contact: whoever is at its mouth now is bitten (or rammed, or tossed). */
    void land(ServerLevel level, LivingEntity t) {
        Vec3 mouth = mouth();
        boolean special = this.action == 4 || this.action == 5;
        float damage = special ? this.kind.specialHit : this.kind.bite;
        double reach = BeastRules.biteReach(this.kind) * (this.action == 2 ? 1.6 : special ? 1.4 : 1.0);
        boolean bit = false;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, this.m_20191_().m_82400_(this.kind.length * 0.6 + reach + 2.0), this::wanted)) {
            if (!body.m_20191_().m_82400_(reach).m_82390_(mouth)) {
                continue;
            }
            body.m_6469_(this.m_269291_().m_269333_(this), damage);
            if (this.action == 4) {
                Vec3 ahead = aheadLevel();
                body.m_20256_(body.m_20184_().m_82549_(new Vec3(ahead.f_82479_ * BeastRules.RAM_THROW, 0.6, ahead.f_82481_ * BeastRules.RAM_THROW)));
                body.f_19864_ = true;
            } else if (this.action == 5) {
                body.m_20256_(body.m_20184_().m_82520_(0.0, BeastRules.TOSS_THROW, 0.0));
                body.f_19864_ = true;
            }
            bit = true;
        }
        // a ship's hull at its jaws takes the strike (FleetShip.damage: an offline owner's
        // ship is untouched), once a strike, quietly (its bite is the moment's one sound)
        double[] l = new double[3];
        for (com.hexhaki.piece.fleet.FleetShip ship : com.hexhaki.piece.fleet.Decks.ships(level)) {
            if (!ship.solid()) {
                continue;
            }
            ship.frame.toLocal(mouth.f_82479_, mouth.f_82480_, mouth.f_82481_, l);
            if (l[1] <= ship.type.deckY + 1.0 && ship.type.inside(l[0], l[1], l[2], reach)) {
                ship.damage(BeastRules.hullBite(this.kind, special), this, false);
                bit = true;
                break;
            }
        }
        PieceSounds.playAt(this, mouth.f_82479_, mouth.f_82480_, mouth.f_82481_, BeastRules.sound(this.kind, bit ? "bite" : "snap"), 3.0F, 1.0F);
    }

    // ------------------------------------------------------------------------------------------------------ surfacing, lying, diving

    /** It rises to show itself: up from under the waterline (the controller's lift: BeastRules.rise) as its surface clip plays. */
    void rise(ServerLevel level, long now) {
        this.lastShown = now;
        this.script = RISING;
        this.scriptStart = now;
        this.scriptFrom = this.m_20186_();
        this.scriptTo = surfaceY(level);
        this.scriptFrom = Math.min(this.scriptFrom, this.scriptTo - 2.0);
        setMode(BeastPose.SURFACE, now);
        this.m_146926_(0.0F);
        cry("splash", 3.0F);
    }

    void dive(long now) {
        this.script = DIVING;
        this.scriptStart = now;
        this.scriptFrom = this.m_20186_();
        this.scriptTo = this.m_20186_() - this.kind.waterline() - 2.0;
        setMode(BeastPose.DIVE, now);
        end();
    }

    /** The surfacing, the lying at the surface (facing its prey, its roar), the dive, and the breach, played out by the clock. */
    void scripted(ServerLevel level, long now) {
        double age = (now - this.scriptStart) / 20.0;
        LivingEntity t = this.target != null && this.target.m_6084_() ? this.target : null;
        switch (this.script) {
            case RISING -> {
                double length = this.kind.surface;
                double y = this.scriptFrom + (this.scriptTo - this.scriptFrom) * BeastRules.rise(age / length);
                hold(y, 0.6);
                if (t != null) {
                    face(t.m_20182_().m_82546_(this.m_20182_()), 1.5F);
                }
                if (age >= length) {
                    this.script = LYING;
                    this.scriptStart = now;
                }
            }
            case LYING -> {
                hold(this.scriptTo, 0.0);
                if (t != null) {
                    face(t.m_20182_().m_82546_(this.m_20182_()), 2.0F);
                }
                double roar = this.kind.roarer ? this.pose.length("roar") : 0.0;
                if (this.kind.roarer && this.action < 0 && age >= 0.4 && age < 0.5) {
                    begin(3, now, t);
                }
                if (age >= 0.4 + Math.max(roar, BeastRules.LIE) + 0.4 && this.action < 0) {
                    dive(now);
                }
            }
            case DIVING -> {
                double length = this.pose.length("dive");
                double y = this.scriptFrom + (this.scriptTo - this.scriptFrom) * BeastRules.rise(age / length);
                hold(y, 0.5);
                if (age >= length) {
                    this.script = FREE;
                    this.cruise = this.m_20184_();
                }
            }
            case BREACHING -> {
                String name = BeastPose.ACTIONS[2];
                double length = this.pose.length(name) * 0.9;
                double y = this.scriptFrom + BeastRules.breach(age / length, this.scriptTo);
                hold(y, t != null && Math.hypot(t.m_20185_() - this.m_20185_(), t.m_20189_() - this.m_20189_()) > this.kind.length * 0.3 ? 2.0 : 0.0);
                if (age >= length) {
                    this.script = FREE;
                }
            }
            default -> this.script = FREE;
        }
    }

    /** Its feet brought to {@code y} this tick, going on ahead at {@code ahead} tenths of a block a tick (0: holding still). */
    void hold(double y, double ahead) {
        Vec3 forward = aheadLevel().m_82490_(ahead * 0.1);
        this.m_20256_(new Vec3(forward.f_82479_, Math.max(-0.8, Math.min(0.8, y - this.m_20186_())), forward.f_82481_));
        this.cruise = this.m_20184_();
    }

    // ------------------------------------------------------------------------------------------------------ leaving

    void flee(ServerLevel level, long now) {
        Vec3 away = this.m_20182_().m_82546_(this.fleeFrom == null ? this.m_20182_().m_82520_(1.0, 0.0, 0.0) : this.fleeFrom);
        Vec3 flat = new Vec3(away.f_82479_, 0.0, away.f_82481_);
        double l = flat.m_82553_();
        Vec3 to = this.m_20182_().m_82549_(l < 1.0E-3 ? new Vec3(30.0, -8.0, 0.0) : flat.m_82490_(30.0 / l).m_82520_(0.0, -8.0, 0.0));
        swim(level, to, this.kind.flee, now, false);
        if (now >= this.fleeUntil || !anyone(level, BeastRules.GONE)) {
            gone();
        }
    }

    /** Out of the water on the ground for STRANDED ticks (a breach that landed it ashore): it goes back to the sea (it leaves). */
    boolean stranded(ServerLevel level, long now) {
        if (this.m_20069_() || !this.m_20096_()) {
            this.strandedSince = -1;
            return false;
        }
        if (this.strandedSince < 0) {
            this.strandedSince = now;
        }
        if (now - this.strandedSince > BeastRules.STRANDED) {
            cry("splash", 3.0F);
            gone();
            return true;
        }
        return false;
    }

    /**
     * Any player (not a spectator) within {@code reach} blocks. 5.7.8: the level's players looked over, as the bosses do (npc/Kraken,
     * RedDragon), in place of an entity search: lonely() asks it every tick with a reach of 192 blocks, a box of some 600 chunk
     * columns walked for every beast on every tick (and flee(), 64, every tick it flees). The answer is the same: the search's box held
     * every player the distance let through.
     */
    boolean anyone(ServerLevel level, double reach) {
        double r2 = reach * reach;
        for (net.minecraft.server.level.ServerPlayer p : level.m_6907_()) {
            if (p.m_6084_() && !p.m_5833_() && p.m_20280_(this) < r2) {
                return true;
            }
        }
        return false;
    }

    /** Alone (no player within LONELY) for LONELY_TICKS: it leaves. True when it is gone. */
    boolean lonely(ServerLevel level, long now) {
        if (anyone(level, BeastRules.LONELY)) {
            this.lonelySince = -1;
            return false;
        }
        if (this.lonelySince < 0) {
            this.lonelySince = now;
        }
        if (now - this.lonelySince > BeastRules.LONELY_TICKS) {
            gone();
            return true;
        }
        return false;
    }

    void gone() {
        com.hexhaki.piece.server.SeaBeastServer.gone(this);
        this.m_146870_();
    }

    // ------------------------------------------------------------------------------------------------------ GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: its clips are laid on its bones by hand from its state (client/npc/SeaBeastModel, beast/BeastPose)
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        if (this.cache == null) {
            this.cache = GeckoLibUtil.createInstanceCache(this);
        }
        return this.cache;
    }

    @Override
    public double getTick(Object object) {
        // with the frame's share of a tick: GeckoLib lays its bones again only when this changes
        return this.f_19797_ + this.renderPartial;
    }
}
