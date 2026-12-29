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
package com.hexhaki.piece.town;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * A town's quest board: solid, not to be broken, moved or burnt; a touch opens it (server/QuestBoards). It is never saved: it is set in its
 * place again as somebody comes. Its looks are town/BoardArt's.
 */
public final class QuestBoard extends Entity {
    private static final EntityDataAccessor<Integer> FACING = SynchedEntityData.m_135353_(QuestBoard.class, EntityDataSerializers.f_135028_);
    /** Half as wide, half as deep, as high as it is (blocks). */
    public static final double WIDE = 1.5;
    public static final double DEEP = 0.3;
    public static final double HIGH = 3.2;

    /** The island whose town it stands in (the server). */
    public long island;
    /** The way its box lies. */
    private int turned = -1;

    public QuestBoard(EntityType<? extends QuestBoard> type, Level level) {
        super(type, level);
        this.f_19794_ = true;
        this.f_19811_ = true;
        this.m_20242_(true);
    }

    /** One set at {@code s} (the server); not in the world yet. */
    public static QuestBoard of(ServerLevel level, long island, BoardSpot.Spot s) {
        QuestBoard b = com.hexhaki.piece.PieceEntities.QUEST_BOARD.get().m_20615_(level);
        if (b == null) {
            return null;
        }
        b.island = island;
        b.f_19804_.m_135381_(FACING, s.facing());
        b.m_6034_(s.x() + 0.5, s.y(), s.z() + 0.5);
        return b;
    }

    /** The way it looks: 0 south, 1 west, 2 north, 3 east. */
    public int facing() {
        return this.f_19804_.m_135370_(FACING) & 3;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(FACING, 0);
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20334_(0.0, 0.0, 0.0);
        if (this.turned != this.facing()) {
            this.turned = this.facing();
            this.m_6034_(this.m_20185_(), this.m_20186_(), this.m_20189_()); // its box with the way it looks
        }
    }

    @Override
    protected AABB m_142242_() {
        boolean along = (this.facing() & 1) == 1;
        double x = along ? DEEP : WIDE;
        double z = along ? WIDE : DEEP;
        return new AABB(this.m_20185_() - x, this.m_20186_(), this.m_20189_() - z, this.m_20185_() + x, this.m_20186_() + HIGH, this.m_20189_() + z);
    }

    @Override
    public boolean m_5829_() {
        return !this.m_213877_();
    }

    @Override
    public boolean m_6087_() {
        return !this.m_213877_();
    }

    @Override
    public InteractionResult m_6096_(Player player, InteractionHand hand) {
        if (this.m_9236_().f_46443_) {
            return InteractionResult.m_19078_(true);
        }
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            com.hexhaki.piece.server.QuestBoards.touched(p, this);
        }
        return InteractionResult.m_19078_(false);
    }

    /** A blow does it no harm and opens nothing. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    public boolean m_142391_() {
        return false;
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 96.0 * 96.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        tag.m_128405_("board_facing", this.facing());
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.f_19804_.m_135381_(FACING, tag.m_128451_("board_facing") & 3);
    }
}
