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
package com.hexhaki.piece.wild;

import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.levelgen.Heightmap;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 6.1.9: a wild animal of the land (WildKind, its brain WildBrain), drawn by GeckoLib with its clips laid on its bones by hand
 * (client/wild/WildModel), as the sea beasts are. It spawns by itself where its biomes are (data/hexhaki/forge/biome_modifier/wild_*),
 * never where its kind would crowd ({@link #m_5545_}), only on open ground under the sky; it leaves when no player is near.
 */
public class WildAnimal extends PathfinderMob implements GeoAnimatable, WildBrain.Body {
    static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.m_135353_(WildAnimal.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> ACTION_START = SynchedEntityData.m_135353_(WildAnimal.class, EntityDataSerializers.f_135028_);

    public final WildKind kind;
    private final WildBrain brain;
    private AnimatableInstanceCache cache;
    /** Drawn between ticks: the share of the tick the frame is at (client/wild/WildRenderer sets it). */
    public float renderPartial;

    @SuppressWarnings("this-escape") // its brain only keeps it: it does nothing with it until the body ticks
    public WildAnimal(EntityType<? extends WildAnimal> type, Level level, WildKind kind) {
        super(type, level);
        this.kind = kind;
        this.brain = new WildBrain(this);
    }

    public static AttributeSupplier.Builder attributes(WildKind kind) {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, kind.health)
            .m_22268_(Attributes.f_22279_, kind.pace)
            .m_22268_(Attributes.f_22277_, 32.0)
            .m_22268_(Attributes.f_22278_, 0.6);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(ACTION, WildBrain.NONE);
        this.f_19804_.m_135372_(ACTION_START, 0);
    }

    @Override
    public WildKind kind() {
        return this.kind;
    }

    @Override
    public PathfinderMob self() {
        return this;
    }

    @Override
    public void act(int action, long start) {
        this.f_19804_.m_135381_(ACTION, action);
        this.f_19804_.m_135381_(ACTION_START, (int) (start & 0x3FFFFFFF));
    }

    @Override
    public void partial(float partial) {
        this.renderPartial = partial;
    }

    @Override
    public float renderPartial() {
        return this.renderPartial;
    }

    private final com.hexhaki.piece.anim.Gait gait = new com.hexhaki.piece.anim.Gait();

    @Override
    public com.hexhaki.piece.anim.Gait gait() {
        return this.gait;
    }

    @Override
    public int action() {
        return this.f_19804_.m_135370_(ACTION);
    }

    @Override
    public int actionStart() {
        return this.f_19804_.m_135370_(ACTION_START);
    }

    @Override
    protected void m_8024_() {
        super.m_8024_();
        // afloat in deep water: kept up (it swims to the shore by its path)
        if (this.m_20069_() && !this.m_9236_().m_6425_(BlockPos.m_274561_(this.m_20185_(), this.m_20186_() + this.m_20206_() * 0.5,
            this.m_20189_())).m_76178_()) {
            this.m_20256_(this.m_20184_().m_82520_(0.0, 0.04, 0.0));
        }
        this.brain.tick();
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        boolean hurt = super.m_6469_(source, amount);
        if (hurt && !this.m_9236_().f_46443_) {
            Entity by = source.m_7639_();
            this.brain.hurtBy(by instanceof LivingEntity l ? l : null);
        }
        return hurt;
    }

    @Override
    protected SoundEvent m_7975_(DamageSource source) {
        return WildSounds.get(this.kind, WildSounds.HURT);
    }

    @Override
    protected SoundEvent m_5592_() {
        return WildSounds.get(this.kind, WildSounds.DEATH);
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return true;
    }

    /** A natural spawn: on open ground under the sky, never in water, never where its kind would crowd. */
    @Override
    public boolean m_5545_(LevelAccessor level, MobSpawnType reason) {
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) {
            return true;
        }
        if (!(level instanceof Level l)) {
            return true;
        }
        BlockPos at = this.m_20183_();
        if (!l.m_6425_(at).m_76178_() || l.m_8055_(at.m_7495_()).m_60795_() || !l.m_6425_(at.m_7495_()).m_76178_()) {
            return false;
        }
        if (l.m_6924_(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.m_123341_(), at.m_123343_()) > at.m_123342_() + 1) {
            return false;
        }
        return WildRules.comes(this.kind, this.m_217043_().m_188500_()) && !WildBrain.crowded(l, this.kind, this.m_20182_());
    }

    // ------------------------------------------------------------------------------------------------------ GeckoLib

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        // none: its clips are laid on its bones by hand (client/wild/WildModel, wild/WildPose)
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
