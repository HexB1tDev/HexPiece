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

import com.hexhaki.piece.boss.BossGuard;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;

/**
 * 5.4.6 (the owner, 4.9.2: "the sea beasts hitbox have to be the size of the entire body"): one bone of a sea beast's body as a box
 * (Forge's multipart parts, as the Ender Dragon's): as wide and tall as that bone's cubes (beast/BeastBody), laid where the bone is as
 * it is drawn each tick (npc/SeaBeast.placeParts, both sides). It is hit as any body is (a player's blow finds it) and passes every blow
 * to its beast. It is never saved nor sent: its beast makes and moves it.
 */
public final class SeaBeastPart extends net.minecraftforge.entity.PartEntity<SeaBeast> {
    private final EntityDimensions size;

    SeaBeastPart(SeaBeast parent, float width, float height) {
        super(parent);
        this.size = EntityDimensions.m_20395_(width, height);
        this.m_6210_();
    }

    @Override
    protected void m_8097_() {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    public boolean m_6087_() {
        return true;
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        return this.getParent().m_6469_(source, amount);
    }

    @Override
    public boolean m_7306_(Entity other) {
        return this == other || this.getParent() == other;
    }

    /* No move moves a sea beast's box (boss/BossGuard): only its beast lays it. */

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
    public EntityDimensions m_6972_(Pose pose) {
        return this.size;
    }
}
