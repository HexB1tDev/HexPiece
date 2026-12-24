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
package com.hexhaki.piece.siege;

import com.hexhaki.piece.fleet.ShipLook;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * The flag someone raised over an island (siege/FlagArt draws it): it climbs its pole as the island is fought for (server/SiegeServer) and
 * flies from its top as long as the island is theirs. It is kept with the world, stands through everything, and strikes itself once the
 * island is no longer the one's who raised it.
 */
public final class IslandFlag extends Entity {
    /** How often it looks whether it still belongs there (ticks). */
    static final int LOOKS = 40;
    private static final EntityDataAccessor<Integer> UP = SynchedEntityData.m_135353_(IslandFlag.class, EntityDataSerializers.f_135028_);
    private static final EntityDataAccessor<String> CELLS = SynchedEntityData.m_135353_(IslandFlag.class, EntityDataSerializers.f_135030_);
    /** The steps its height is told in. */
    static final int STEPS = 1000;

    private UUID owner;
    private long island;
    /** Its height as drawn, eased after the one told (the client's). */
    private double seen = -1.0;
    private double was;
    private String told = "";
    private byte[] cells = ShipLook.blankFlag();

    public IslandFlag(EntityType<? extends IslandFlag> type, Level level) {
        super(type, level);
        this.f_19794_ = true;
        this.m_20242_(true);
    }

    /** {@code owner}'s flag {@code cells} at the foot of its pole at (x, y, z), blowing toward {@code yaw} (the server). */
    public static IslandFlag plant(ServerLevel level, UUID owner, long island, byte[] cells, double x, double y, double z, float yaw) {
        IslandFlag flag = com.hexhaki.piece.PieceEntities.ISLAND_FLAG.get().m_20615_(level);
        if (flag == null) {
            return null;
        }
        flag.m_7678_(x, y, z, yaw, 0.0F);
        flag.owner = owner;
        flag.island = island;
        flag.f_19804_.m_135381_(CELLS, FlagArt.pack(cells));
        level.m_7967_(flag);
        return flag;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(UP, 0);
        this.f_19804_.m_135372_(CELLS, "");
    }

    public UUID owner() {
        return this.owner;
    }

    public long island() {
        return this.island;
    }

    /** How far up its pole it is (0 to 1). */
    public double up() {
        return this.f_19804_.m_135370_(UP) / (double) STEPS;
    }

    public void up(double share) {
        int step = (int) Math.round(Math.max(0.0, Math.min(1.0, share)) * STEPS);
        if (step != this.f_19804_.m_135370_(UP)) {
            this.f_19804_.m_135381_(UP, step);
        }
    }

    /** Its height drawn {@code partial} through a tick. */
    public double drawn(float partial) {
        return this.seen < 0.0 ? this.up() : this.was + (this.seen - this.was) * partial;
    }

    /** Its cells as last told. */
    public byte[] cells() {
        String now = this.f_19804_.m_135370_(CELLS);
        if (!now.equals(this.told)) {
            this.told = now;
            this.cells = FlagArt.unpack(now);
        }
        return this.cells;
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20334_(0.0, 0.0, 0.0);
        if (this.m_9236_() instanceof ServerLevel level) {
            if (this.f_19797_ % LOOKS == 1 && !com.hexhaki.piece.server.SiegeServer.stands(level, this)) {
                this.strike(level);
            }
            return;
        }
        double to = this.up();
        this.was = this.seen < 0.0 ? to : this.seen;
        this.seen = this.was + (to - this.was) * 0.2;
    }

    /** It comes down for good. */
    public void strike(ServerLevel level) {
        level.m_8767_(net.minecraft.core.particles.ParticleTypes.f_123759_, this.m_20185_(), this.m_20186_() + 0.6 + this.up() * 4.0, this.m_20189_(), 14,
            0.4, 0.7, 0.4, 0.02);
        this.m_146870_();
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean m_6087_() {
        return false;
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 192.0 * 192.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        if (this.owner != null) {
            tag.m_128362_("flag_owner", this.owner);
        }
        tag.m_128356_("flag_island", this.island);
        tag.m_128405_("flag_up", this.f_19804_.m_135370_(UP));
        tag.m_128359_("flag_cells", this.f_19804_.m_135370_(CELLS));
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.owner = tag.m_128403_("flag_owner") ? tag.m_128342_("flag_owner") : null;
        this.island = tag.m_128454_("flag_island");
        this.f_19804_.m_135381_(UP, Math.max(0, Math.min(STEPS, tag.m_128451_("flag_up"))));
        this.f_19804_.m_135381_(CELLS, tag.m_128461_("flag_cells"));
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }
}
