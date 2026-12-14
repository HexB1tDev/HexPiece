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
package com.hexhaki.piece.fleet;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * A whirlpool on the open sea (fleet/WhirlRules): its middle stands at the sea's surface, it gathers, turns and dies away over
 * {@link WhirlRules#LIFE} ticks, and it is never saved (a world that lets go of its waters, or a game closed, ends it). The server forms
 * them ahead of ships under sail and works their pull on ships, swimmers and whatever floats (server/Whirlpools);
 * client/fleet/WhirlpoolRenderer draws it (fleet/WhirlArt) and client/fleet/SeaSway rocks the view of whoever is aboard a ship in one.
 * Its age is sent every second and counted on between, so a player who comes upon it late sees it as it is.
 */
public class Whirlpool extends Entity {
    static final EntityDataAccessor<Integer> AGE = SynchedEntityData.m_135353_(Whirlpool.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> TURN = SynchedEntityData.m_135353_(Whirlpool.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> SEED = SynchedEntityData.m_135353_(Whirlpool.class, EntityDataSerializers.f_135028_);
    /** How far it is seen (blocks). */
    static final double SEEN = 192.0;
    /** How often its roar is heard again (ticks). */
    static final int ROAR_EVERY = 50;

    /** Its age (ticks): the server's own; a client's counted on from the last sent. */
    public int age;
    private int sent = -1;

    public Whirlpool(EntityType<? extends Whirlpool> type, Level level) {
        super(type, level);
        this.f_19794_ = true;
    }

    /** A whirlpool formed at (x, y, z), {@code y} the sea's surface, turning {@code turn} (+1 or -1). */
    public static Whirlpool form(ServerLevel level, double x, double y, double z, int turn, int seed) {
        Whirlpool w = com.hexhaki.piece.PieceEntities.WHIRLPOOL.get().m_20615_(level);
        if (w == null) {
            return null;
        }
        w.m_6034_(x, y, z);
        w.f_19804_.m_135381_(TURN, turn < 0 ? -1 : 1);
        w.f_19804_.m_135381_(SEED, seed);
        level.m_7967_(w);
        return w;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(AGE, 0);
        this.f_19804_.m_135372_(TURN, 1);
        this.f_19804_.m_135372_(SEED, 0);
    }

    @Override
    public void m_8119_() {
        if (this.m_9236_().f_46443_) {
            int now = this.f_19804_.m_135370_(AGE);
            if (now != this.sent) {
                this.sent = now;
                this.age = now;
            } else {
                this.age++;
            }
            return;
        }
        this.age++;
        if (this.age >= WhirlRules.LIFE) {
            this.m_146870_();
            return;
        }
        if (this.age % 20 == 0) {
            this.f_19804_.m_135381_(AGE, this.age);
        }
        com.hexhaki.piece.server.Whirlpools.drown((ServerLevel) this.m_9236_(), this);
        if (this.age % ROAR_EVERY == 1) {
            // its roar, as loud as it is strong (heard within about 16 blocks a unit of loudness)
            double s = this.strength();
            if (s > 0.1) {
                FleetSounds.at(this.m_9236_(), this.m_20185_(), this.m_20186_(), this.m_20189_(), FleetSounds.WHIRLPOOL, (float) (4.5 * s),
                    0.85F + this.m_9236_().m_213780_().m_188501_() * 0.2F);
            }
        }
    }

    /** Its strength now (0 to 1), {@code partial} of a tick on. */
    public double strength(double partial) {
        return WhirlRules.strength((int) Math.round(this.age + partial));
    }

    /** Its strength now (0 to 1). */
    public double strength() {
        return WhirlRules.strength(this.age);
    }

    /** +1: it turns as a ship's yaw grows; -1 the other way. */
    public int turn() {
        return this.f_19804_.m_135370_(TURN);
    }

    public int seed() {
        return this.f_19804_.m_135370_(SEED);
    }

    /** Its reach now (blocks from its middle). */
    public double reach() {
        return WhirlRules.RADIUS * (0.35 + 0.65 * this.strength());
    }

    /** How deep in it (0 outside, 1 at its eye) the point (x, z) is now. */
    public double depth(double x, double z) {
        return WhirlRules.depth(Math.hypot(x - this.m_20185_(), z - this.m_20189_()), this.strength());
    }

    @Override
    public AABB m_6921_() {
        return this.m_20191_().m_82400_(WhirlRules.RADIUS + 2.0);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < SEEN * SEEN;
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
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
    }
}
