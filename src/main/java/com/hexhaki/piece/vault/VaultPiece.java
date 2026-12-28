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
package com.hexhaki.piece.vault;

import java.util.ArrayList;
import java.util.List;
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
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Something in a vault that moves (vault/Show: what each is and how it is drawn): a king, a mirror, a bell, the round door, a relic over its
 * stone, a ray of light. It only shows what server/VaultServer says and hands every touch on to it. Never saved: it is set in its place again
 * as someone comes.
 */
public final class VaultPiece extends Entity {
    /** Its kind, which of its kind, the vault's look and how it is turned, in one number each ({@link #pack}). */
    static final EntityDataAccessor<Integer> WHAT = SynchedEntityData.m_135353_(VaultPiece.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> STATE = SynchedEntityData.m_135353_(VaultPiece.class, EntityDataSerializers.f_135028_);
    /** A ray's points, "x,y,z;x,y,z", from its place, along the vault's own axes. */
    static final EntityDataAccessor<String> POINTS = SynchedEntityData.m_135353_(VaultPiece.class, EntityDataSerializers.f_135030_);

    /** The client's: what it showed before, since when it shows what it does. */
    private int shown = Integer.MIN_VALUE;
    private int was;
    private double since = 1.0E6;
    private String read = "";
    private List<double[]> points = List.of();
    private int sized = -1;
    /** The client's, of a relic's stone: 0 not looked at yet, 1 the relic lies there for this player, 2 it is bare for them. */
    private int eyes;

    public VaultPiece(EntityType<? extends VaultPiece> type, Level level) {
        super(type, level);
        this.f_19794_ = true;
        this.f_19811_ = true;
        this.m_20242_(true);
    }

    static int pack(Show.Kind kind, int which, int look, int quarters) {
        return kind.ordinal() | which << 4 | look << 20 | (quarters & 3) << 24;
    }

    /** One set at (x, y, z) (the server); not in the world yet. */
    public static VaultPiece of(ServerLevel level, Show.Kind kind, int which, int look, int quarters, int state, double x, double y, double z) {
        VaultPiece p = com.hexhaki.piece.PieceEntities.VAULT_PIECE.get().m_20615_(level);
        if (p == null) {
            return null;
        }
        p.f_19804_.m_135381_(WHAT, pack(kind, which, look, quarters));
        p.f_19804_.m_135381_(STATE, state);
        p.m_6210_();
        p.m_6034_(x, y, z);
        return p;
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(WHAT, 0);
        this.f_19804_.m_135372_(STATE, 0);
        this.f_19804_.m_135372_(POINTS, "");
    }

    public Show.Kind kind() {
        Show.Kind[] all = Show.Kind.values();
        return all[(this.f_19804_.m_135370_(WHAT) & 15) % all.length];
    }

    public int which() {
        return this.f_19804_.m_135370_(WHAT) >> 4 & 0xFFFF;
    }

    public int look() {
        return Math.min(2, this.f_19804_.m_135370_(WHAT) >> 20 & 3);
    }

    public int quarters() {
        return this.f_19804_.m_135370_(WHAT) >> 24 & 3;
    }

    public int state() {
        return this.f_19804_.m_135370_(STATE);
    }

    public void state(int to) {
        this.f_19804_.m_135381_(STATE, to);
    }

    public void points(List<double[]> of) {
        StringBuilder out = new StringBuilder();
        for (double[] p : of) {
            out.append(out.length() > 0 ? ";" : "").append(p[0]).append(',').append(p[1]).append(',').append(p[2]);
        }
        if (!out.toString().equals(this.f_19804_.m_135370_(POINTS))) {
            this.f_19804_.m_135381_(POINTS, out.toString());
        }
    }

    /** A ray's points (the client). */
    public List<double[]> points() {
        String now = this.f_19804_.m_135370_(POINTS);
        if (!now.equals(this.read)) {
            this.read = now;
            List<double[]> to = new ArrayList<>();
            for (String one : now.split(";")) {
                String[] w = one.split(",");
                if (w.length == 3) {
                    try {
                        to.add(new double[] {Double.parseDouble(w[0]), Double.parseDouble(w[1]), Double.parseDouble(w[2])});
                    } catch (NumberFormatException other) {
                        to.clear();
                        break;
                    }
                }
            }
            this.points = to;
        }
        return this.points;
    }

    /** A relic's stone: whose hand has had it not long ago, each by the end of their name in numbers; it is bare to them and to nobody else. */
    public void bare(List<java.util.UUID> to) {
        StringBuilder out = new StringBuilder();
        for (java.util.UUID id : to) {
            out.append(out.length() > 0 ? "," : "").append(mark(id));
        }
        if (!out.toString().equals(this.f_19804_.m_135370_(POINTS))) {
            this.f_19804_.m_135381_(POINTS, out.toString());
        }
    }

    static String mark(java.util.UUID id) {
        return Long.toHexString(id.getLeastSignificantBits());
    }

    /** The client: {@code id} looks at it (its renderer says so before it is drawn). */
    public void seen(java.util.UUID id) {
        if (this.kind() == Show.Kind.RELIC) {
            this.eyes = 1;
            for (String one : this.f_19804_.m_135370_(POINTS).split(",")) {
                this.eyes = one.equals(mark(id)) ? 2 : this.eyes;
            }
        }
    }

    /** What the one who looks at it sees of it (the client). */
    private int told() {
        return this.kind() == Show.Kind.RELIC ? this.eyes - 1 : this.state();
    }

    /** What it shows at this moment (the client). */
    public Show.Now now(float partial) {
        int state = Math.max(0, this.told());
        double age = this.f_19797_ + partial;
        return this.shown == Integer.MIN_VALUE ? Show.Now.still(state, age) : new Show.Now(this.shown, this.was, this.since + partial, age);
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.m_20334_(0.0, 0.0, 0.0);
        int what = this.f_19804_.m_135370_(WHAT);
        if (what != this.sized) {
            this.sized = what;
            this.m_6210_();
        }
        if (!this.m_9236_().f_46443_) {
            if (this.kind() == Show.Kind.PLATE && this.f_19797_ > 30) {
                this.m_146870_();
            }
            return;
        }
        int state = this.told();
        if (state < 0) {
            return; // a relic's stone nobody has looked at yet
        }
        if (this.shown == Integer.MIN_VALUE) {
            this.shown = state;
            this.was = state;
        } else if (state != this.shown) {
            this.was = this.shown;
            this.shown = state;
            this.since = 0.0;
        } else {
            this.since++;
        }
    }

    @Override
    public EntityDimensions m_6972_(Pose pose) {
        Show.Kind kind = this.kind();
        return EntityDimensions.m_20395_(kind.wide, kind.high);
    }

    /** A bell hangs down from its place, the round door lies about its middle: their boxes with them. */
    @Override
    protected net.minecraft.world.phys.AABB m_142242_() {
        net.minecraft.world.phys.AABB box = super.m_142242_();
        Show.Kind kind = this.kind();
        double down = kind == Show.Kind.BELL ? kind.high : kind == Show.Kind.SEAL || kind == Show.Kind.MIRROR ? kind.high * 0.5 : 0.0;
        return down == 0.0 ? box : box.m_82386_(0.0, -down, 0.0);
    }

    /** The kings, the mirrors and a relic's stone stand in the way as stone does. */
    @Override
    public boolean m_5829_() {
        Show.Kind kind = this.kind();
        return !this.m_213877_() && (kind == Show.Kind.KING || kind == Show.Kind.MIRROR || kind == Show.Kind.RELIC);
    }

    @Override
    public boolean m_6087_() {
        return !this.m_213877_() && switch (this.kind()) {
            case RAY, PLATE -> false;
            case SEAL -> (this.state() & Show.OPENS) == 0;
            default -> true;
        };
    }

    @Override
    public InteractionResult m_6096_(Player player, InteractionHand hand) {
        if (this.m_9236_().f_46443_) {
            return InteractionResult.m_19078_(true);
        }
        if (hand == InteractionHand.MAIN_HAND && player instanceof ServerPlayer p) {
            com.hexhaki.piece.server.VaultServer.touched(p, this);
        }
        return InteractionResult.m_19078_(false);
    }

    /** A blow does what a touch does: a bell is there to be struck. */
    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (!this.m_9236_().f_46443_ && source.m_7639_() instanceof ServerPlayer p && source.m_7640_() == p) {
            com.hexhaki.piece.server.VaultServer.touched(p, this);
        }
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
        return distanceSq < 80.0 * 80.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
        tag.m_128405_("vault_what", this.f_19804_.m_135370_(WHAT));
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.f_19804_.m_135381_(WHAT, tag.m_128451_("vault_what"));
    }
}
