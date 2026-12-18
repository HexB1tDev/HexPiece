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
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * 6.1.9: a wild animal of the sea (WildKind, its brain WildBrain, which steers it through the water), drawn as WildAnimal is. It
 * breathes only in water (the game's own water animal); it spawns by itself in its oceans in water deep enough for its body, never where
 * its kind would crowd ({@link #m_5545_}); it leaves when no player is near.
 */
public class WildFish extends net.minecraft.world.entity.animal.WaterAnimal implements GeoAnimatable, WildBrain.Body {
    static final EntityDataAccessor<Integer> ACTION = SynchedEntityData.m_135353_(WildFish.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> ACTION_START = SynchedEntityData.m_135353_(WildFish.class, EntityDataSerializers.f_135028_);

    public final WildKind kind;
    private final WildBrain brain;
    private AnimatableInstanceCache cache;
    /** Drawn between ticks: the share of the tick the frame is at (client/wild/WildRenderer sets it). */
    public float renderPartial;

    @SuppressWarnings("this-escape") // its brain only keeps it: it does nothing with it until the body ticks
    public WildFish(EntityType<? extends WildFish> type, Level level, WildKind kind) {
        super(type, level);
        this.kind = kind;
        this.brain = new WildBrain(this);
        // a giant's body reaches far past its box: drawn whatever its box shows (as the sea beasts are)
        this.f_19811_ = kind.width >= 3.0F;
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
        // weightless in the water (it swims by its own steering), falling out of it
        this.m_20242_(this.m_20069_());
        if (!this.m_20069_() && this.m_20096_() && this.f_19797_ % 12 == 0) {
            // stranded: it flops
            this.m_20256_(this.m_20184_().m_82520_((this.m_217043_().m_188500_() - 0.5) * 0.3, 0.35, (this.m_217043_().m_188500_() - 0.5) * 0.3));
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

    /** A natural spawn: in water deep enough for its body, never where its kind would crowd (a floor fish only by the deep floor). */
    @Override
    public boolean m_5545_(LevelAccessor level, MobSpawnType reason) {
        if (reason != MobSpawnType.NATURAL && reason != MobSpawnType.CHUNK_GENERATION) {
            return true;
        }
        if (!(level instanceof Level l)) {
            return true;
        }
        BlockPos at = this.m_20183_();
        int deep = (int) Math.ceil(this.kind.height) + 1;
        for (int k = 0; k <= deep; k++) {
            if (l.m_6425_(at.m_7918_(0, k, 0)).m_76178_()) {
                return false;
            }
        }
        if (WildRules.bottom(this.kind)) {
            // a fish of the deep floor: deep water over it and the floor just under it
            int[] d = WildBrain.depth(l, at);
            if (!WildRules.deepEnough(d[0], d[1])) {
                return false;
            }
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
