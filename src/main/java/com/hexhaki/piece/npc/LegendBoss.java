package com.hexhaki.piece.npc;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossPose;
import com.hexhaki.piece.boss.BossRules;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The owner's legendary bosses' common body (npc/Kraken, npc/KrakenTentacle, npc/RedDragon): the owner's GeckoLib model, its clips
 * played by name and synced to every client (the clip, when it began, the one before for the fade: boss/BossPose lays them on its bones
 * on the server and on each client alike), its introduction (the owner: "black bars, one at the top of the screen, one at the bottom,
 * like a movie ... without them actually attacking you while the cutscene is playing": network/S2CBossIntro to everyone near, no blow
 * struck while it plays), the screen shaking at its roars and slams (network/S2CBossShake), never drowned, choked or stunned, never let
 * go by distance, and everyone who hurt it remembered (each is paid its one-time quest when it falls: server/BossServer).
 */
public abstract class LegendBoss extends PathfinderMob implements GeoAnimatable {
    static final EntityDataAccessor<Integer> CLIP = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> CLIP_START = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BEFORE = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BEFORE_START = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SLAP_START = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);
    /** Its health's share over what Minecraft keeps, in hundredths (BossRules.scale: its bar shows the whole). */
    static final EntityDataAccessor<Integer> SCALE = SynchedEntityData.m_135353_(LegendBoss.class, EntityDataSerializers.f_135028_);

    protected final BossPose pose;
    private AnimatableInstanceCache cache;
    /** The frame's share of a tick (its renderer sets it). */
    public float renderPartial;
    /** Its intro plays until this tick (its own age; nothing struck before it). */
    protected int introUntil;
    /** Everyone who hurt it. */
    protected final Set<UUID> hurtBy = new HashSet<>();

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
        this.f_19804_.m_135372_(SLAP_START, -1000);
        this.f_19804_.m_135372_(SCALE, 100);
    }

    /** Its health set to {@code health} in all (held at most BossRules.REAL_MOST, every blow divided by the rest), full. */
    public void health(double health) {
        double scale = com.hexhaki.piece.boss.BossRules.scale(health);
        this.m_21051_(net.minecraft.world.entity.ai.attributes.Attributes.f_22276_).m_22100_(health / scale);
        this.m_21153_(this.m_21233_());
        this.f_19804_.m_135381_(SCALE, (int) Math.round(scale * 100.0));
    }

    /** Each blow's divisor. */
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

    /** The dragon's wing slap from now. */
    protected void slap() {
        this.f_19804_.m_135381_(SLAP_START, this.f_19797_);
    }

    /** Its bones' pose now (with the frame's share of a tick). */
    public double[][] posed(float partial) {
        String[] names = this.clips();
        int before = this.f_19804_.m_135370_(BEFORE);
        double since = this.clipSeconds(partial);
        double beforeSeconds = (this.f_19804_.m_135370_(CLIP_START) - this.f_19804_.m_135370_(BEFORE_START)) / 20.0;
        double slap = (this.f_19797_ - this.f_19804_.m_135370_(SLAP_START) + partial) / 20.0;
        return this.pose.compute(this.clip(), since, before >= 0 && before < names.length ? names[before] : null, beforeSeconds, slap);
    }

    /** Where bone {@code bone}'s middle is in the world at {@code seconds} into {@code clip} (its body as drawn then, turned to its heading). */
    public net.minecraft.world.phys.Vec3 boneAt(String bone, String clip, double seconds) {
        com.hexhaki.piece.beast.BeastRig rig = this.pose.rig();
        int i = rig.index(bone);
        if (i < 0) {
            return this.m_20182_();
        }
        double[][] mats = new double[rig.size()][12];
        rig.solve(this.pose.compute(clip, seconds, null, 0.0, -1.0), mats);
        double[] c = rig.centre(i);
        double[] m = new double[3];
        com.hexhaki.piece.beast.BeastRig.apply(mats[i], c[0], c[1], c[2], m);
        double[] w = new double[3];
        com.hexhaki.piece.beast.BeastBody.world(m[0], m[1], m[2], this.m_146908_(), 0.0, w);
        return new net.minecraft.world.phys.Vec3(this.m_20185_() + w[0], this.m_20186_() + w[1], this.m_20189_() + w[2]);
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

    /** Its intro for everyone near: the letterbox, "LEGENDARY", its name; nothing struck while it plays. */
    protected void intro(String name, String title) {
        this.introUntil = this.f_19797_ + BossRules.INTRO;
        if (this.m_9236_() instanceof ServerLevel level) {
            com.hexhaki.piece.server.BossServer.intro(level, this, name, title);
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

    // ------------------------------------------------------------------------------------------------------ never drowned, never stunned

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        String id = source.m_19385_();
        if ("drown".equals(id) || "inWall".equals(id) || "cramming".equals(id) || "fall".equals(id) || "inFire".equals(id)
            || "onFire".equals(id) || "lava".equals(id) || this.quiet()) {
            return false;
        }
        boolean hurt = super.m_6469_(source, (float) (amount / this.scale()));
        if (hurt && source.m_7639_() instanceof ServerPlayer p) {
            this.hurtBy.add(p.m_20148_());
        }
        return hurt;
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false; // never let go by distance (server/BossServer lets it go when no one has been near a long while)
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20095_(); // never on fire (its own breath)
        if (!this.m_9236_().f_46443_ && this.f_19797_ % 20 == 0) {
            this.m_21195_(MobEffects.f_19597_);
            this.m_21195_(MobEffects.f_19613_);
            this.getPersistentData().m_128473_("HexHakiForcedConquerorStunUntil");
        }
    }

    /** Everyone who hurt it (server/BossServer pays them). */
    public Set<UUID> hurtBy() {
        return this.hurtBy;
    }

    @Override
    public void m_7380_(CompoundTag tag) {
        super.m_7380_(tag);
        tag.m_128405_("BossIntro", Math.max(0, this.introUntil - this.f_19797_));
        tag.m_128405_("BossScale", this.f_19804_.m_135370_(SCALE));
    }

    @Override
    public void m_7378_(CompoundTag tag) {
        super.m_7378_(tag);
        this.introUntil = this.f_19797_ + tag.m_128451_("BossIntro");
        this.f_19804_.m_135381_(SCALE, Math.max(100, tag.m_128451_("BossScale")));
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
