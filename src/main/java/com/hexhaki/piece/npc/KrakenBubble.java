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

import com.hexhaki.piece.boss.BossRules;
import com.hexhaki.piece.boss.BossSounds;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 5.6.7 (the owner: "bubbles that explode on contact"): one of the Kraken's bubbles, a great ball of sea and air blown at a foe: from its
 * open beak once it has risen (npc/Kraken's bubble volley), and up out of the deep at whoever fights its tentacles while it is still
 * hidden. It drifts straight on (a foe can step aside: the server and every client move it alike) and bursts on whatever it touches: a
 * player, a ship's hull, the land, or at the end of its way; the burst hurts and throws everyone near and cracks a hull a little. Struck
 * or shot first, it pops harmlessly. Drawn by client/boss/KrakenFx (a clear shell, its sheen, its wobble).
 */
public class KrakenBubble extends Entity {
    public int age;
    /** Its Kraken (the blow is its). */
    private net.minecraft.world.entity.LivingEntity kraken;

    public KrakenBubble(EntityType<? extends KrakenBubble> type, Level level) {
        super(type, level);
    }

    /** Blown by {@code kraken} from (x, y, z) at (vx, vy, vz) blocks a tick. */
    public void launch(net.minecraft.world.entity.LivingEntity kraken, double x, double y, double z, double vx, double vy, double vz) {
        this.kraken = kraken;
        this.m_6034_(x, y, z);
        this.f_19854_ = x;
        this.f_19855_ = y;
        this.f_19856_ = z;
        this.m_20334_(vx, vy, vz);
    }

    @Override
    public void m_8119_() {
        super.m_8119_();
        this.age++;
        Vec3 v = this.m_20184_();
        Vec3 from = this.m_20182_();
        Vec3 to = from.m_82549_(v);
        if (this.m_9236_() instanceof ServerLevel level) {
            if (this.age > BossRules.BUBBLE_LIFE) {
                this.burst(level, from, true);
                return;
            }
            HitResult hit = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            if (hit.m_6662_() == HitResult.Type.BLOCK) {
                this.burst(level, hit.m_82450_(), true);
                return;
            }
            for (ServerPlayer p : level.m_6907_()) {
                if (!p.m_5833_() && !p.m_7500_() && p.m_20191_().m_82400_(BossRules.BUBBLE_RADIUS * 0.6).m_82390_(to)) {
                    this.burst(level, to, true);
                    return;
                }
            }
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.m_6084_() && ship.box(ship.frame, 0.0).m_82390_(to)
                    && Math.hypot(ship.frame.x - to.f_82479_, ship.frame.z - to.f_82481_) < ship.radius() * 0.8) {
                    this.burst(level, to, true);
                    return;
                }
            }
        }
        this.m_6034_(to.f_82479_, to.f_82480_, to.f_82481_);
    }

    /** It bursts at {@code at}: everyone near hurt and thrown ({@code harm}), hulls cracked, the sea and the air thrown about. */
    void burst(ServerLevel level, Vec3 at, boolean harm) {
        com.hexhaki.piece.PieceSounds.playAt(this.kraken, at.f_82479_, at.f_82480_, at.f_82481_, BossSounds.BUBBLE, harm ? 3.0F : 1.5F, 0.8F + this.m_9236_().m_213780_().m_188501_() * 0.3F);
        level.m_8767_(ParticleTypes.f_123795_, at.f_82479_, at.f_82480_, at.f_82481_, harm ? 70 : 30, 1.2, 1.2, 1.2, 0.4);
        level.m_8767_(ParticleTypes.f_123796_, at.f_82479_, at.f_82480_, at.f_82481_, harm ? 24 : 8, 0.9, 0.9, 0.9, 0.08);
        level.m_8767_(ParticleTypes.f_123769_, at.f_82479_, at.f_82480_, at.f_82481_, harm ? 60 : 20, 1.0, 1.0, 1.0, 0.5);
        if (harm) {
            double r = BossRules.BUBBLE_BLAST;
            for (ServerPlayer p : level.m_6907_()) {
                double d = p.m_20182_().m_82520_(0.0, 0.9, 0.0).m_82554_(at);
                if (p.m_5833_() || p.m_7500_() || d > r) {
                    continue;
                }
                p.m_6469_(this.kraken != null && this.kraken.m_6084_() ? this.m_269291_().m_269333_(this.kraken) : this.m_269291_().m_287172_(), (float) (BossRules.BUBBLE_DAMAGE * (1.0 - 0.5 * d / r)));
                Vec3 away = p.m_20182_().m_82546_(at);
                away = away.m_82556_() < 1.0E-4 ? new Vec3(0.0, 1.0, 0.0) : away.m_82541_();
                p.m_20256_(p.m_20184_().m_82520_(away.f_82479_ * 0.9, 0.55, away.f_82481_ * 0.9));
                p.f_19864_ = true;
            }
            for (FleetShip ship : Decks.ships(level)) {
                if (ship.m_6084_() && ship.owner != null && Math.hypot(ship.frame.x - at.f_82479_, ship.frame.z - at.f_82481_) < ship.radius() + r) {
                    ship.damage((float) (ship.maxHealth * BossRules.BUBBLE_HULL), this, true);
                }
            }
            com.hexhaki.piece.server.BossServer.shake(level, at.f_82479_, at.f_82480_, at.f_82481_, 0.6, 10, 24.0);
        }
        this.m_146870_();
    }

    @Override
    public boolean m_6469_(DamageSource source, float amount) {
        if (this.m_9236_() instanceof ServerLevel level && !this.m_213877_()) {
            this.burst(level, this.m_20182_(), false); // struck or shot first: it pops
        }
        return true;
    }

    @Override
    public boolean m_6087_() {
        return true;
    }

    @Override
    public boolean m_6094_() {
        return false;
    }

    @Override
    protected void m_8097_() {
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 160.0 * 160.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.m_146870_(); // a bubble is never kept for later
    }
}
