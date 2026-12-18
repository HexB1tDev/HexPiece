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

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * 6.5.9: Pyrrhax's charged fireball as something to strike (npc/RedDragon's charge): a body as big as the fireball, laid each tick where
 * the fireball gathers in front of its jaws (boss/BossRules.chargeCentre, from its own clip's pose). It is a living body so that every
 * blow that seeks one finds it: an arrow, a gun's shot, a cannonball's burst, a fighting style's projectile, a fruit's move, a fist. Each
 * blow is counted by its dragon (RedDragon.fireballStruck) and does it no harm. It draws nothing (client/mera/MeraFx draws the fireball
 * from its dragon's pose), never moves of its own, is never kept: one without its dragon charging is gone on its next tick.
 */
public final class ChargedFireball extends PathfinderMob {
    /** Its dragon's id, and its radius in hundredths of a block (its box as big as the fireball). */
    static final EntityDataAccessor<Integer> DRAGON = SynchedEntityData.m_135353_(ChargedFireball.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> RADIUS = SynchedEntityData.m_135353_(ChargedFireball.class, EntityDataSerializers.f_135028_);

    private RedDragon dragon;
    private int sized = -1;

    public ChargedFireball(EntityType<? extends ChargedFireball> type, Level level) {
        super(type, level);
        this.m_20242_(true);
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.m_21552_().m_22268_(Attributes.f_22276_, 20.0).m_22268_(Attributes.f_22279_, 0.0).m_22268_(Attributes.f_22277_, 16.0);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(DRAGON, -1);
        this.f_19804_.m_135372_(RADIUS, 50);
    }

    @Override
    protected void m_8099_() {
        // no mind of its own: its dragon lays it
    }

    /** Gathered by {@code dragon} (server side). */
    public void of(RedDragon dragon) {
        this.dragon = dragon;
        this.f_19804_.m_135381_(DRAGON, dragon.m_19879_());
    }

    /** Laid with its middle at {@code centre}, {@code radius} blocks round (server side: its box follows on both sides). */
    public void lay(Vec3 centre, double radius) {
        this.f_19804_.m_135381_(RADIUS, (int) Math.round(Math.max(0.2, radius) * 100.0));
        this.resize();
        this.m_6034_(centre.f_82479_, centre.f_82480_ - this.radius(), centre.f_82481_);
        this.m_20256_(Vec3.f_82478_);
    }

    /** Its radius (blocks). */
    public double radius() {
        return this.f_19804_.m_135370_(RADIUS) / 100.0;
    }

    /** Its box made as big as the fireball whenever its radius changes. */
    void resize() {
        int r = this.f_19804_.m_135370_(RADIUS);
        if (r != this.sized) {
            this.sized = r;
            this.m_6210_();
        }
    }

    @Override
    public EntityDimensions m_6972_(Pose pose) {
        float d = (float) (2.0 * this.radius());
        return EntityDimensions.m_20395_(d, d);
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.resize();
        this.m_20095_();
    }

    @Override
    protected void m_8024_() {
        if (this.m_9236_() instanceof ServerLevel) {
            if (this.dragon == null || !this.dragon.m_6084_() || this.dragon.m_213877_() || !this.dragon.gathering(this)) {
                this.m_146870_();
                return;
            }
            this.m_20256_(Vec3.f_82478_);
        }
    }

    /** Every blow is counted by its dragon; none harms it. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (this.m_9236_() instanceof ServerLevel && this.dragon != null && !this.m_213877_()) {
            return this.dragon.fireballStruck(this, source);
        }
        return false;
    }

    @Override
    public boolean m_7301_(MobEffectInstance effect) {
        return false;
    }

    @Override
    public void m_147240_(double strength, double x, double z) {
        // nothing knocks it about
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    public boolean m_6785_(double distanceSqr) {
        return false;
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return false; // drawn by client/mera/MeraFx from its dragon, never by itself
    }
}
