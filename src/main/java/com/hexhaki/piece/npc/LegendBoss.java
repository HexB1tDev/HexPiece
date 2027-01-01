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
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.boss.BossPose;
import com.hexhaki.piece.boss.BossRules;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The legendary bosses' common body (npc/Kraken, npc/KrakenTentacle, npc/RedDragon): a GeckoLib model, its clips played by name and
 * synced to every client (the clip, when it began, the one before for the fade: boss/BossPose lays them on its bones on the server and
 * on each client alike), its introduction (network/S2CBossIntro to everyone near: black bars at the top and bottom of the screen like a
 * film, no blow struck while it plays), the screen shaking at its roars and slams (network/S2CBossShake), never drowned, choked or
 * stunned, never let go by distance, and everyone who hurt it remembered (each is paid its one-time quest when it falls:
 * server/BossServer).
 */
public abstract class LegendBoss extends PathfinderMob implements GeoAnimatable, com.hexhaki.piece.world.Seas.Born, com.hexhaki.piece.boss.Vast {
    static final EntityDataAccessor<Integer> CLIP = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> CLIP_START = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BEFORE = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BEFORE_START = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    /** Its health's share over what Minecraft keeps, in hundredths (BossRules.scale: its bar shows the whole). */
    static final EntityDataAccessor<Integer> SCALE = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    /** 5.6.7: its mark in its own frame (hundredths of a block, baked: boss/BossMotion) and how far it reaches for it (thousandths). */
    static final EntityDataAccessor<Integer> MARK_X = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> MARK_Y = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> MARK_Z = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> REACH = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);

    /** How deep a Dread it came at (legend/Dread; 0: as it always is). */
    static final EntityDataAccessor<Integer> DREAD = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);

    protected final BossPose pose;
    private AnimatableInstanceCache cache;
    /** The frame's share of a tick (its renderer sets it). */
    public float renderPartial;
    /** Its intro plays until this tick (its own age; nothing struck before it). */
    protected int introUntil;
    /** What each player had of it (treasure/Shares), kept with it. */
    protected final com.hexhaki.piece.treasure.Shares shares = new com.hexhaki.piece.treasure.Shares();
    /** 5.6.7: its mark as it eases (the server's, in its own frame: x, y, z, reach), and on a client the tick before (drawn between). */
    protected final double[] mark = new double[4];
    private final double[] markBefore = new double[4];
    private final double[] markNow = new double[4];

    protected LegendBoss(EntityType<? extends LegendBoss> type, Level level, String model) {
        super(type, level);
        this.pose = new BossPose(model);
        this.f_19811_ = true; // drawn whatever its box shows: its body reaches far past it
    }

    /** Its clips' names (their order is what the clients are told). */
    protected abstract String[] clips();

    /** Its id for the quests ("kraken", "dragon"). */
    public abstract String bossId();

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(CLIP, 0);
        this.f_19804_.m_135372_(CLIP_START, 0);
        this.f_19804_.m_135372_(BEFORE, -1);
        this.f_19804_.m_135372_(BEFORE_START, 0);
        this.f_19804_.m_135372_(SCALE, 100);
        this.f_19804_.m_135372_(MARK_X, 0);
        this.f_19804_.m_135372_(MARK_Y, 0);
        this.f_19804_.m_135372_(MARK_Z, -1000);
        this.f_19804_.m_135372_(REACH, 0);
        this.f_19804_.m_135372_(DREAD, 0);
    }

    /** It comes at {@code depth} (before its health is set). */
    public void dread(int depth) {
        this.f_19804_.m_135381_(DREAD, com.hexhaki.piece.legend.Dread.clamp(depth));
    }

    public int dread() {
        return this.f_19804_.m_135370_(DREAD);
    }

    /** {@code ticks} of rest between two of its moves, as short as its Dread makes them. */
    protected int rest(int ticks) {
        return com.hexhaki.piece.legend.Dread.rest(ticks, this.dread());
    }

    /**
     * 5.6.7: its mark eased toward {@code at} (the world; null: its reach let go) and its reach toward {@code reach} (0 to 1), told to
     * every client: its eyes and neck follow it (boss/BossMotion), and its blows land where its reaching body puts them.
     */
    protected void aimAt(net.minecraft.world.phys.Vec3 at, double reach, double ease) {
        if (at != null) {
            double a = Math.toRadians(180.0 - this.m_146908_());
            double dx = at.f_82479_ - this.m_20185_();
            double dy = at.f_82480_ - this.m_20186_();
            double dz = at.f_82481_ - this.m_20189_();
            double mx = dx * Math.cos(a) - dz * Math.sin(a);
            double mz = dx * Math.sin(a) + dz * Math.cos(a);
            this.mark[0] += (mx - this.mark[0]) * ease;
            this.mark[1] += (dy - this.mark[1]) * ease;
            this.mark[2] += (mz - this.mark[2]) * ease;
        }
        double want = at == null ? 0.0 : reach;
        this.mark[3] += Math.max(-0.12, Math.min(0.12, want - this.mark[3]));
        this.f_19804_.m_135381_(MARK_X, (int) Math.round(this.mark[0] * 100.0));
        this.f_19804_.m_135381_(MARK_Y, (int) Math.round(this.mark[1] * 100.0));
        this.f_19804_.m_135381_(MARK_Z, (int) Math.round(this.mark[2] * 100.0));
        this.f_19804_.m_135381_(REACH, (int) Math.round(this.mark[3] * 1000.0));
    }

    /** 5.6.8: its mark in the world ({@code partial}: a frame's share of a tick on a client). */
    public net.minecraft.world.phys.Vec3 markWorld(float partial) {
        com.hexhaki.piece.boss.BossMotion.Life life = new com.hexhaki.piece.boss.BossMotion.Life();
        this.lifeNow(partial, life);
        boolean client = this.m_9236_().f_46443_;
        double yaw = client ? this.f_19859_ + com.hexhaki.piece.npc.RedDragon.wrap(this.m_146908_() - this.f_19859_) * partial : this.m_146908_();
        double[] w = new double[3];
        com.hexhaki.piece.beast.BeastBody.world(life.markX, life.markY, life.markZ, yaw, 0.0, w);
        double x = client ? this.f_19790_ + (this.m_20185_() - this.f_19790_) * partial : this.m_20185_();
        double y = client ? this.f_19791_ + (this.m_20186_() - this.f_19791_) * partial : this.m_20186_();
        double z = client ? this.f_19792_ + (this.m_20189_() - this.f_19792_) * partial : this.m_20189_();
        return new net.minecraft.world.phys.Vec3(x + w[0], y + w[1], z + w[2]);
    }

    /** Its reach now (0 to 1). */
    public double reach() {
        return this.f_19804_.m_135370_(REACH) / 1000.0;
    }

    /** How fast it goes, 0 to 1 (its tail swings harder). */
    protected double moving(float partial) {
        return 0.0;
    }

    /** Its life for a pose drawn now ({@code partial}: the frame's share of a tick): its age, flinch, stride and mark. */
    void lifeNow(float partial, com.hexhaki.piece.boss.BossMotion.Life life) {
        life.age = (this.f_19797_ + partial) / 20.0;
        life.look = 1.0;
        double left = this.f_20916_ - partial; // its hurt time: 10 when struck, down to 0
        double s = Math.max(0.0, Math.min(1.0, left / 10.0));
        life.hurt = s <= 0.0 ? 0.0 : Math.min(1.0, Math.sin(Math.PI * Math.pow(1.0 - s, 0.6)) * 1.15);
        life.moving = this.moving(partial);
        double[] m = this.m_9236_().f_46443_ ? this.markLerp(partial) : this.mark;
        life.markX = m[0];
        life.markY = m[1];
        life.markZ = m[2];
        life.reach = m[3];
    }

    private double[] markLerp(float partial) {
        double[] out = new double[4];
        for (int i = 0; i < 4; i++) {
            out[i] = this.markBefore[i] + (this.markNow[i] - this.markBefore[i]) * partial;
        }
        return out;
    }

    /** Its health set to {@code health} in all (held at most BossRules.REAL_MOST, every blow divided by the rest), full. */
    public void health(double health) {
        double scale = com.hexhaki.piece.boss.BossRules.scale(health);
        this.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(health / scale);
        this.m_21153_(this.m_21233_());
        this.f_19804_.m_135381_(SCALE, (int) Math.round(scale * 100.0));
    }

    /** How far out it stands (world/Seas.far): a legend is as terrible as the sea it shows itself in, a dread one as the farthest. */
    private double far() {
        return this.dread() > 0 ? com.hexhaki.piece.world.Seas.FARTHEST
            : com.hexhaki.piece.server.SeasServer.far(this.m_9236_(), this.m_20185_(), this.m_20189_());
    }

    @Override
    public double might() {
        return com.hexhaki.piece.world.Seas.legendBlow(this.far()) * com.hexhaki.piece.legend.Dread.blow(this.dread());
    }

    @Override
    public double worth() {
        return com.hexhaki.piece.world.Seas.worth(this.far());
    }

    /** Each blow's divisor. */
    @Override
    public double scale() {
        return Math.max(1.0, this.f_19804_.m_135370_(SCALE) / 100.0);
    }

    /** Its health and its most as fought through (its bar's numbers). */
    public double healthShown() {
        return this.m_21223_() * this.scale();
    }

    public double healthMost() {
        return this.m_21233_() * this.scale();
    }

    /** {@code clip} played from now (the one playing faded out under it). */
    protected void play(String clip) {
        String[] names = this.clips();
        for (int i = 0; i < names.length; i++) {
            if (names[i].equals(clip)) {
                this.f_19804_.m_135381_(BEFORE, this.f_19804_.m_135370_(CLIP));
                this.f_19804_.m_135381_(BEFORE_START, this.f_19804_.m_135370_(CLIP_START));
                this.f_19804_.m_135381_(CLIP, i);
                this.f_19804_.m_135381_(CLIP_START, this.f_19797_);
                return;
            }
        }
    }

    /** 5.8.7: {@code clip} played from {@code seconds} into it (Pyrrhax's landing from its legs unfolding). */
    protected void playFrom(String clip, double seconds) {
        this.play(clip);
        this.f_19804_.m_135381_(CLIP_START, this.f_19797_ - (int) Math.round(seconds * 20.0));
    }

    /** The clip playing now. */
    public String clip() {
        String[] names = this.clips();
        int i = this.f_19804_.m_135370_(CLIP);
        return names[Math.max(0, Math.min(names.length - 1, i))];
    }

    /** Seconds the clip playing now has played. */
    public double clipSeconds(float partial) {
        return (this.f_19797_ - this.f_19804_.m_135370_(CLIP_START) + partial) / 20.0;
    }

    /** Whether the clip playing now has played to its end (a clip that holds or ends). */
    public boolean clipDone() {
        return this.clipSeconds(0.0F) >= this.pose.length(this.clip());
    }

    /** Its bones' pose now (with the frame's share of a tick). */
    public double[][] posed(float partial) {
        String[] names = this.clips();
        int before = this.f_19804_.m_135370_(BEFORE);
        double since = this.clipSeconds(partial);
        double beforeSeconds = (this.f_19804_.m_135370_(CLIP_START) - this.f_19804_.m_135370_(BEFORE_START)) / 20.0;
        this.lifeNow(partial, this.pose.life);
        return this.pose.compute(this.clip(), since, before >= 0 && before < names.length ? names[before] : null, beforeSeconds);
    }

    /** Where bone {@code bone}'s middle is in the world at {@code seconds} into {@code clip} (its body as drawn then, turned to its heading). */
    public net.minecraft.world.phys.Vec3 boneAt(String bone, String clip, double seconds) {
        return this.bonesAt(clip, seconds, bone)[0];
    }

    /** Where each of {@code bones}' middles is in the world at {@code seconds} into {@code clip}, its pose solved once for them all. */
    public net.minecraft.world.phys.Vec3[] bonesAt(String clip, double seconds, String... bones) {
        com.hexhaki.piece.beast.BeastRig rig = this.pose.rig();
        net.minecraft.world.phys.Vec3[] out = new net.minecraft.world.phys.Vec3[bones.length];
        double[][] mats = new double[rig.size()][12];
        this.lifeNow(0.0F, this.pose.life);
        this.pose.life.age = -1.0; // where a blow lands: its clip and its reach, not its writhing
        this.pose.life.hurt = 0.0;
        rig.solve(this.pose.compute(clip, seconds, null, 0.0), mats);
        for (int k = 0; k < bones.length; k++) {
            int i = rig.index(bones[k]);
            if (i < 0) {
                out[k] = this.m_20182_();
                continue;
            }
            double[] c = rig.centre(i);
            double[] m = new double[3];
            com.hexhaki.piece.beast.BeastRig.apply(mats[i], c[0], c[1], c[2], m);
            double[] w = new double[3];
            com.hexhaki.piece.beast.BeastBody.world(m[0], m[1], m[2], this.m_146908_(), 0.0, w);
            out[k] = new net.minecraft.world.phys.Vec3(this.m_20185_() + w[0], this.m_20186_() + w[1], this.m_20189_() + w[2]);
        }
        return out;
    }

    /** Where bone {@code bone}'s middle is in its own frame (blocks, before its heading) as it is drawn now. */
    public double[] boneNow(String bone, float partial) {
        com.hexhaki.piece.beast.BeastRig rig = this.pose.rig();
        int i = rig.index(bone);
        if (i < 0) {
            return new double[3];
        }
        double[][] mats = new double[rig.size()][12];
        rig.solve(this.posed(partial), mats);
        double[] c = rig.centre(i);
        double[] m = new double[3];
        com.hexhaki.piece.beast.BeastRig.apply(mats[i], c[0], c[1], c[2], m);
        return m;
    }

    /**
     * Where each of {@code bones}' middles is in the world as it is drawn now (its pose solved once; its place and heading eased by the
     * frame's share of a tick, as client/boss/BossRenderer draws it).
     */
    public net.minecraft.world.phys.Vec3[] bonesWorldNow(float partial, String... bones) {
        com.hexhaki.piece.beast.BeastRig rig = this.pose.rig();
        double[][] mats = new double[rig.size()][12];
        rig.solve(this.posed(partial), mats);
        double wrapped = (this.m_146908_() - this.f_19859_) % 360.0;
        wrapped = wrapped >= 180.0 ? wrapped - 360.0 : wrapped < -180.0 ? wrapped + 360.0 : wrapped;
        float yaw = this.f_19859_ + (float) wrapped * partial;
        double x = this.f_19790_ + (this.m_20185_() - this.f_19790_) * partial;
        double y = this.f_19791_ + (this.m_20186_() - this.f_19791_) * partial;
        double z = this.f_19792_ + (this.m_20189_() - this.f_19792_) * partial;
        net.minecraft.world.phys.Vec3[] out = new net.minecraft.world.phys.Vec3[bones.length];
        for (int k = 0; k < bones.length; k++) {
            int i = rig.index(bones[k]);
            double[] m = new double[3];
            if (i >= 0) {
                double[] c = rig.centre(i);
                com.hexhaki.piece.beast.BeastRig.apply(mats[i], c[0], c[1], c[2], m);
            }
            double[] w = new double[3];
            com.hexhaki.piece.beast.BeastBody.world(m[0], m[1], m[2], yaw, 0.0, w);
            out[k] = new net.minecraft.world.phys.Vec3(x + w[0], y + w[1], z + w[2]);
        }
        return out;
    }

    /** The clip {@code clip} held at its end (already played out: the Kraken hidden under the sea). */
    protected void holdEnd(String clip) {
        this.play(clip);
        this.f_19804_.m_135381_(CLIP_START, this.f_19797_ - 10_000);
        this.f_19804_.m_135381_(BEFORE, -1);
    }

    public String[] rigNames() {
        return this.pose.rig().names;
    }

    // ------------------------------------------------------------------------------------------------------ the intro and the shake

    /** The blow a clip has {@code seconds} from now (null: it has been), for Visual Haki. */
    protected static com.hexhaki.piece.haki.Strike coming(long now, double seconds, double reach, boolean flies) {
        return seconds < 0.0 ? null : new com.hexhaki.piece.haki.Strike(now + (long) Math.ceil(seconds * 20.0), reach, flies);
    }

    /** Its intro for everyone near: the letterbox, "LEGENDARY", its name; nothing struck while it plays. */
    protected void intro(String name, String title) {
        this.intro(name, title, BossRules.INTRO);
    }

    /** Its intro {@code ticks} long (Pyrrhax's entrance: its flight in, its landing and its roar). */
    protected void intro(String name, String title, int ticks) {
        this.introUntil = this.f_19797_ + ticks;
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BossServer.intro(level, this, name, title, ticks);
        }
    }

    /** Whether its intro is playing (it strikes nothing, takes nothing). */
    public boolean quiet() {
        return this.f_19797_ < this.introUntil;
    }

    /** The screen of everyone within {@code reach} shaken by {@code strength} for {@code ticks}. */
    protected void shake(double strength, int ticks, double reach) {
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BossServer.shake(level, this.m_20185_(), this.m_20186_(), this.m_20189_(), strength, ticks, reach);
        }
    }

    protected void sound(String name, float volume, float pitch) {
        PieceSounds.play(this, name, volume, pitch);
    }

    /**
     * 6.6.0: a limb of the Kraken's strikes all along itself ({@code limb}: its bones' places in the world, root to tip): every player
     * within BossRules.LIMB of it across (boss/Limb), between a little under the sea and BossRules.LIMB_HIGH over it, is hurt by
     * {@code damage} and thrown along {@code push} (null: away from the limb, and up); every player's ship it meets cracked by
     * {@code hull} of her hull. Each only once a blow: {@code struck} and {@code ships} hold those it has already struck.
     */
    protected void limbStrikes(ServerLevel level, Vec3[] limb, float damage, double hull, Vec3 push, Set<UUID> struck, Set<Integer> ships) {
        double sea = level.m_5736_();
        double[] xz = new double[limb.length * 2];
        for (int i = 0; i < limb.length; i++) {
            xz[i * 2] = limb[i].f_82479_;
            xz[i * 2 + 1] = limb[i].f_82481_;
        }
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_5833_() || p.m_7500_() || struck.contains(p.m_20148_()) || p.m_20186_() < sea - 3.0
                || p.m_20186_() > sea + BossRules.LIMB_HIGH) {
                continue;
            }
            if (com.hexhaki.piece.boss.Limb.across(xz, limb.length, p.m_20185_(), p.m_20189_()) > BossRules.LIMB + p.m_20205_() * 0.5) {
                continue;
            }
            struck.add(p.m_20148_());
            p.m_6469_(this.m_269291_().m_269333_(this), damage);
            Vec3 way = push;
            if (way == null) {
                Vec3 off = new Vec3(p.m_20185_() - this.m_20185_(), 0.0, p.m_20189_() - this.m_20189_());
                way = off.m_82556_() < 1.0E-4 ? new Vec3(0.0, 0.6, 0.0) : off.m_82541_().m_82490_(1.2).m_82520_(0.0, 0.6, 0.0);
            }
            p.m_20256_(p.m_20184_().m_82549_(way));
            p.f_19864_ = true;
        }
        for (com.hexhaki.piece.fleet.FleetShip ship : com.hexhaki.piece.fleet.Decks.ships(level)) {
            if (!ship.m_6084_() || ship.owner == null || ships.contains(ship.m_19879_())) {
                continue;
            }
            for (int i = 0; i + 1 < limb.length; i++) {
                Vec3 a = limb[i];
                Vec3 b = limb[i + 1];
                if (ship.metBy(a.f_82479_, Math.max(a.f_82480_, sea), a.f_82481_, b.f_82479_, Math.max(b.f_82480_, sea), b.f_82481_,
                    BossRules.LIMB * 0.6)) {
                    ships.add(ship.m_19879_());
                    ship.damage((float) (ship.maxHealth * hull), this, true);
                    break;
                }
            }
        }
    }

    /** 6.6.0: the sea thrown up all along a limb that meets it ({@code limb}: root to tip, in the world). */
    protected void limbSplash(ServerLevel level, Vec3[] limb, int each) {
        double sea = level.m_5736_();
        for (int i = 1; i < limb.length; i++) {
            Vec3 b = limb[i];
            if (b.f_82480_ < sea + 2.0) {
                level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123769_, b.f_82479_, sea + 0.3, b.f_82481_, each, 1.2, 0.4, 1.2, 0.5);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ never drowned, never stunned

    /** 5.7.0: true while a cannonball's own blow is dealt ({@link #cannon}); its blast's own damage is refused. */
    private boolean cannonHit;

    /**
     * 5.7.0 (cannonballs hurt the bosses: three fell a tentacle): a ship's
     * cannonball bursting on (or by) it, fired by {@code gunner} (null: no one): BossRules.cannonDamage of its health, wherever on its
     * body it bursts, through its armour, each ball of a broadside counted (no moment unhurt between them). True if it took it.
     */
    public boolean cannon(ServerPlayer gunner) {
        if (!this.m_6084_() || this.quiet()) {
            return false;
        }
        float amount = com.hexhaki.piece.boss.BossRules.cannonDamage(this.healthMost(), this instanceof KrakenTentacle);
        this.cannonHit = true;
        try {
            this.f_19802_ = 0;
            if (gunner != null) {
                this.strikes(gunner);
            }
            boolean hurt = this.m_6469_(this.m_269291_().m_287172_(), amount);
            this.shares().lands(this.healthShown());
            return hurt;
        } finally {
            this.cannonHit = false;
        }
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (!this.cannonHit && source.m_7640_() instanceof com.hexhaki.piece.fleet.FleetShot) {
            return false; // 5.7.0: a cannonball's blast: its own blow is cannon's
        }
        String id = source.m_19385_();
        if ("drown".equals(id) || "inWall".equals(id) || "cramming".equals(id) || "fall".equals(id) || "inFire".equals(id)
            || "onFire".equals(id) || "lava".equals(id) || this.quiet()) {
            return false;
        }
        if (source.m_7639_() instanceof ServerPlayer p) {
            this.strikes(p);
        }
        boolean hurt = super.m_6469_(source, (float) (amount / this.scale()));
        this.shares().lands(this.healthShown());
        return hurt;
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false; // never let go by distance (server/BossServer lets it go when no one has been near a long while)
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        if (this.m_9236_().f_46443_) {
            System.arraycopy(this.markNow, 0, this.markBefore, 0, 4);
            this.markNow[0] = this.f_19804_.m_135370_(MARK_X) / 100.0;
            this.markNow[1] = this.f_19804_.m_135370_(MARK_Y) / 100.0;
            this.markNow[2] = this.f_19804_.m_135370_(MARK_Z) / 100.0;
            this.markNow[3] = this.reach();
            if (this.f_19797_ < 2) {
                System.arraycopy(this.markNow, 0, this.markBefore, 0, 4);
            }
        }
        if (!this.m_9236_().f_46443_) {
            com.hexhaki.piece.server.BossMusic.here(this); // its theme, for everyone in reach
        }
        this.m_20095_(); // never on fire (its own breath)
        if (!this.m_9236_().f_46443_ && this.f_19797_ % 20 == 0) {
            this.m_21195_(MobEffects.f_19597_);
            this.m_21195_(MobEffects.f_19613_);
            this.getPersistentData().m_128473_("HexHakiForcedConquerorStunUntil");
        }
        if (this.f_19797_ % 20 == 0 && this.m_9236_() instanceof ServerLevel level && this.m_6084_() && !this.quiet()
            && !(this instanceof KrakenTentacle)) {
            com.hexhaki.piece.server.Dreadfall.watch(this, this.dread(), level, BossRules.INTRO_REACH * 0.6);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the bosses' guard

    /* No move moves, holds or stuns a boss (boss/BossGuard): only its own code changes its motion, place, mount, gravity or AI. */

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

    /** What each player had of it (server/BossServer pays whoever did a real part). */
    public com.hexhaki.piece.treasure.Shares shares() {
        return this.shares;
    }

    private void strikes(ServerPlayer by) {
        this.shares().strikes(by.m_20148_(), by.m_36316_().getName(), this.healthShown());
    }

    @Override
    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        tag.m_128405_("BossIntro", Math.max(0, this.introUntil - this.f_19797_));
        tag.m_128405_("BossScale", this.f_19804_.m_135370_(SCALE));
        tag.m_128405_("BossDread", this.dread());
        tag.m_128359_("BossShares", this.shares.text());
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.introUntil = this.f_19797_ + tag.m_128451_("BossIntro");
        this.f_19804_.m_135381_(SCALE, Math.max(100, tag.m_128451_("BossScale")));
        this.dread(tag.m_128451_("BossDread"));
        this.shares.read(tag.m_128461_("BossShares"));
    }

    // ------------------------------------------------------------------------------------------------------ GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: its clips are laid on its bones by hand (client/boss/BossModel, boss/BossPose)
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
        return this.f_19797_ + this.renderPartial;
    }
}
