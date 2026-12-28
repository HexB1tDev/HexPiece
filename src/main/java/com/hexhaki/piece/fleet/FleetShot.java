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

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 4.9.5: a ship gun's shot (FleetShip.fire): an iron ball flying out of the muzzle, falling as it goes, that bursts where it meets the
 * world, a creature or a ship (not her own until it is clear of her). Its burst hurts and throws whoever is near (no blocks broken),
 * and, fired by someone with Ryou and the Conqueror's Haki, throws the Conqueror's lightning out of the blast (POINT ONE). Drawn by
 * client/fleet/ShotRenderer.
 */
public class FleetShot extends Entity {
    /** Its fall a tick (blocks a tick a tick) and the air's drag. */
    public static final double GRAVITY = 0.035;
    public static final double DRAG = 0.995;
    /** How long it flies before it is gone (ticks). */
    static final int LIFE = 200;
    /** Its blast's power (Minecraft's: TNT is 4). */
    static final float BLAST = 2.6F;
    /** What its burst takes off a ship's hull it hits (fleet/ShipBlows: from the sloop's 450 to the Breakwater's 2,000). */
    static final float HULL_DAMAGE = 40.0F;

    private UUID owner;
    private int fromShip = -1;
    /** A shell lobbed ashore from a warship (landing/BlockadeRules): where it comes down, and at which age (0: none such). */
    private double[] falls;
    private int fallsAt;
    /** Its burst spares the town, the Marines and whoever is with the player: a shot of a ship sent for somebody. */
    private boolean spares;
    /** Fired by the people of its owner's ship (fleet/HomeGuns), not by the owner's own hand. */
    private boolean crewed;
    /** A Buster Call's (server/BusterServer): who called it, and whether players may harm one another where it falls. */
    private UUID caller;
    private boolean pvp;
    /** What a ship's gun sent up over the horizon: seen to climb, and gone at this age (0: none such). */
    private int climbs;
    /** For the client: a Buster Call's shell coming down (client/buster/BusterFx draws its fire). */
    static final net.minecraft.network.syncher.EntityDataAccessor<Integer> CALLED =
        net.minecraft.network.syncher.SynchedEntityData.m_135353_(FleetShot.class, net.minecraft.network.syncher.EntityDataSerializers.f_135028_);
    public int age;
    /** The ship its flight met this tick, if a hull was what it met. */
    private FleetShip hitShip;
    /** 5.7.0: the body its flight met, if a body was what it met. */
    private Entity hitBody;

    /** The player who fired it (null: none, or a ship of the sea's own): its blast is theirs in PvP (server/PvpDamage). */
    public UUID gunner() {
        return this.owner;
    }

    public FleetShot(EntityType<? extends FleetShot> type, Level level) {
        super(type, level);
    }

    /** Sent from a muzzle (world) with a velocity (blocks a tick) by a gunner of a ship. */
    public void launch(ServerPlayer gunner, FleetShip ship, double x, double y, double z, double vx, double vy, double vz) {
        this.owner = gunner == null ? null : gunner.m_20148_();
        this.fromShip = ship == null ? -1 : ship.m_19879_();
        this.m_6034_(x, y, z);
        this.f_19854_ = x;
        this.f_19855_ = y;
        this.f_19856_ = z;
        this.m_20334_(vx, vy, vz);
    }

    /** A ball fired by the people of {@code owner}'s ship: the owner's in everything but their Haki. */
    void crewed(UUID owner) {
        this.owner = owner;
        this.crewed = true;
    }

    /** A shell thrown high, to come down at (x, y, z) {@code after} ticks from now. */
    void lobbed(double x, double y, double z, int after) {
        this.spares = true;
        this.falls = new double[] {x, y, z};
        this.fallsAt = after;
    }

    /** A shell of the Buster Call of {@code caller}, to come down at (x, y, z) {@code after} ticks from now. */
    public void called(UUID caller, boolean pvp, double x, double y, double z, int after) {
        this.caller = caller;
        this.pvp = pvp;
        this.falls = new double[] {x, y, z};
        this.fallsAt = after;
        this.f_19804_.m_135381_(CALLED, 1);
    }

    /** Whether it is a Buster Call's, coming down (both sides). */
    public boolean called() {
        return this.f_19804_.m_135370_(CALLED) == 1;
    }

    /** Sent up over the horizon: it meets nothing, and is lost to sight after {@code ticks}. */
    void climbs(int ticks) {
        this.climbs = ticks;
    }

    void spares() {
        this.spares = true;
    }

    /** Whether the burst of {@code shot} hurts {@code e}. */
    static boolean hurts(FleetShot shot, Entity e) {
        if (shot.caller != null) {
            return false; // (its own reach and harm: server/BusterServer.strikes)
        }
        return !shot.spares || e instanceof net.minecraft.world.entity.player.Player || e instanceof net.minecraft.world.entity.monster.Enemy
            || e instanceof com.hexhaki.piece.npc.SeaFighter f && f.faction() == com.hexhaki.piece.Faction.PIRATE && f.leader().isEmpty();
    }

    @Override
    public void m_8119_() {
        this.age++;
        if (this.falls != null && this.age == Math.max(1, this.fallsAt - com.hexhaki.piece.landing.BlockadeRules.WHISTLE)) {
            FleetSounds.whistle(this.m_9236_(), this.falls[0], this.falls[1] + 6.0, this.falls[2]);
        }
        Vec3 v = this.m_20184_();
        Vec3 from = this.m_20182_();
        Vec3 to = from.m_82520_(v.f_82479_, v.f_82480_, v.f_82481_);
        Level level = this.m_9236_();
        if (!level.f_46443_ && this.climbs > 0 && this.age <= this.climbs) {
            // (nothing in its way: it is only seen to go)
        } else if (!level.f_46443_) {
            if (this.age > (this.climbs > 0 ? this.climbs : LIFE)) {
                this.m_146870_();
                return;
            }
            HitResult block = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            Vec3 end = block.m_6662_() == HitResult.Type.MISS ? to : block.m_82450_();
            Vec3 hit = this.hitShipOrBody((ServerLevel) level, from, end);
            if (hit != null) {
                this.burst((ServerLevel) level, hit);
                return;
            }
            if (block.m_6662_() != HitResult.Type.MISS) {
                this.burst((ServerLevel) level, ((BlockHitResult) block).m_82450_());
                return;
            }
            if (level.m_6425_(net.minecraft.core.BlockPos.m_274446_(to)).m_205070_(net.minecraft.tags.FluidTags.f_13131_)) {
                FleetSounds.splash((ServerLevel) level, to.f_82479_, to.f_82480_, to.f_82481_);
                this.m_146870_();
                return;
            }
        }
        if (level.f_46443_ && this.age > 1) {
            // a thin trail of powder smoke behind it
            for (int i = 0; i < 3; i++) {
                double u = i / 3.0;
                level.m_7106_(net.minecraft.core.particles.ParticleTypes.f_123762_, from.f_82479_ + v.f_82479_ * u,
                    from.f_82480_ + v.f_82480_ * u, from.f_82481_ + v.f_82481_ * u, 0.0, 0.01, 0.0);
            }
        }
        this.m_6034_(to.f_82479_, to.f_82480_, to.f_82481_);
        this.m_20334_(v.f_82479_ * DRAG, v.f_82480_ * DRAG - GRAVITY, v.f_82481_ * DRAG);
    }

    /**
     * The first ship hull (her outline, not her own in its first ticks) or creature the flight from {@code from} to {@code to} meets, or
     * null.
     */
    private Vec3 hitShipOrBody(ServerLevel level, Vec3 from, Vec3 to) {
        Vec3 d = to.m_82546_(from);
        double length = d.m_82553_();
        int steps = Math.max(1, (int) Math.ceil(length / 0.25));
        double[] l = new double[3];
        for (int i = 1; i <= steps; i++) {
            double u = (double) i / steps;
            double x = from.f_82479_ + d.f_82479_ * u;
            double y = from.f_82480_ + d.f_82480_ * u;
            double z = from.f_82481_ + d.f_82481_ * u;
            for (FleetShip s : Decks.ships(level)) {
                if (!s.solid() || (s.m_19879_() == this.fromShip && this.age < 12)
                    || com.hexhaki.piece.server.CrewServer.passes(s, this.owner)) {
                    // 6.0.9: a ball passes through its gunner's own ship and every ship of the gunner's crew
                    continue;
                }
                s.frame.toLocal(x, y, z, l);
                if (s.type.inside(l[0], l[1], l[2], 0.0) && l[1] <= s.type.deckY + 1.5) {
                    this.hitShip = s;
                    return new Vec3(x, y, z);
                }
            }
        }
        AABB sweep = new AABB(Math.min(from.f_82479_, to.f_82479_), Math.min(from.f_82480_, to.f_82480_), Math.min(from.f_82481_, to.f_82481_),
            Math.max(from.f_82479_, to.f_82479_), Math.max(from.f_82480_, to.f_82480_), Math.max(from.f_82481_, to.f_82481_)).m_82400_(0.6);
        Entity best = null;
        double bestD = Double.MAX_VALUE;
        for (Entity e : level.m_45933_(this, sweep)) {
            if (e instanceof FleetShip || e instanceof FleetShot || !e.m_6084_() || e.m_5833_()
                || (this.age < 6 && this.owner != null && this.owner.equals(e.m_20148_()))) {
                continue;
            }
            java.util.Optional<Vec3> at = e.m_20191_().m_82400_(0.3).m_82371_(from, to);
            if (at.isPresent()) {
                double dd = at.get().m_82557_(from);
                if (dd < bestD) {
                    bestD = dd;
                    best = e;
                }
            }
        }
        this.hitBody = best;
        return best == null ? null : from.m_82549_(d.m_82490_(Math.sqrt(bestD) / Math.max(1e-6, length)));
    }

    /** The shot bursts at a point: Minecraft's explosion (no blocks broken), and the Conqueror's lightning out of it (POINT ONE). */
    private void burst(ServerLevel level, Vec3 at) {
        ServerPlayer gunner = this.owner == null ? null : (ServerPlayer) level.m_46003_(this.owner);
        level.m_254849_(this, at.f_82479_, at.f_82480_, at.f_82481_, BLAST, Level.ExplosionInteraction.NONE);
        if (this.falls != null) {
            FleetSounds.earth(level, at.f_82479_, at.f_82480_, at.f_82481_);
            if (this.caller == null) { // (under a Buster Call everybody runs already: server/BusterServer)
                com.hexhaki.piece.server.BlockadeServer.lands(level, at.f_82479_, at.f_82480_, at.f_82481_, level.m_6815_(this.fromShip) instanceof FleetShip s ? s : null);
            }
            if (this.caller != null) {
                com.hexhaki.piece.network.PieceNetwork.tracking(this, new com.hexhaki.piece.network.S2CBuster(at.f_82479_, at.f_82480_, at.f_82481_, this.m_19879_()));
                com.hexhaki.piece.server.BusterServer.strikes(level, this, this.caller, this.pvp, at);
                if (this.hitShip != null && !this.hitShip.called) {
                    this.hitShip.damage(com.hexhaki.piece.buster.BusterRules.HULL, null);
                }
                this.m_146870_();
                return; // no beast and no legend of the sea is worn down by it
            }
        } else if (this.hitShip != null) {
            this.hitShip.damage(HULL_DAMAGE, gunner);
            this.hitShip.provoke(level.m_6815_(this.fromShip)); // 5.3.9: the sea's own ship fights back
        }
        // 5.7.0: cannonballs hurt the kraken and the other bosses and creatures too: a boss by the burst takes the ball
        // by its own rule (three fell a tentacle; the body less, still felt), wherever on its body; a sea beast hit, a share of its own
        double reach = com.hexhaki.piece.boss.BossRules.CANNON_REACH;
        for (com.hexhaki.piece.npc.LegendBoss boss : level.m_6443_(com.hexhaki.piece.npc.LegendBoss.class,
            new AABB(at.f_82479_ - 32.0, at.f_82480_ - 32.0, at.f_82481_ - 32.0, at.f_82479_ + 32.0, at.f_82480_ + 32.0, at.f_82481_ + 32.0),
            b -> b.m_20191_().m_82400_(reach).m_82390_(at))) {
            boss.cannon(gunner);
        }
        if (this.hitBody instanceof com.hexhaki.piece.npc.SeaBeast beast && beast.m_6084_()) {
            beast.f_19802_ = 0;
            beast.m_6469_(gunner != null ? beast.m_269291_().m_269333_(gunner) : beast.m_269291_().m_287172_(),
                (float) (beast.healthMost() * com.hexhaki.piece.boss.BossRules.BEAST_BALL));
        }
        if (gunner != null && !this.crewed) {
            com.hexhaki.piece.server.ConquerorAura.lightning(gunner, level, at, BLAST * 1.2); // (its harm to a hull is the ball's own)
        }
        this.m_146870_();
    }

    @Override
    protected void m_8097_() {
        this.f_19804_.m_135372_(CALLED, 0);
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }

    @Override
    public boolean m_6783_(double distanceSq) {
        return distanceSq < 256.0 * 256.0;
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.m_146870_(); // a shot is never saved for later
    }
}
