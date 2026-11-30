package com.hexhaki.piece.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 4.4.3 (the owner, of 4.3.8's "no cannons": "fucking fix it"): a cannon's round shot (ship/Cannons fires it). It flies under its
 * own weight (gravity, a little drag), trailing smoke; where it first meets anything (the world's blocks, a body, a ship's block: her
 * blocks found by her own ray in her frame) it bursts (Level.explode: the world's blocks broken as a creeper breaks them, bodies hurt and
 * thrown, a ship's blocks broken by ship/ShipDamage from the same burst). Into the sea it splashes and sinks.
 */
public class Cannonball extends Entity {
    /** Gravity and drag a tick, the burst's power (a creeper's is 3), its longest flight (ticks). */
    public static final double GRAVITY = 0.03;
    public static final double DRAG = 0.996;
    public static final float POWER = 2.2F;
    static final int LIFE = 240;
    /** Ticks after firing the cannon that fired it cannot be hit (it leaves its own muzzle). */
    static final int CLEAR = 3;

    /** Who fired it (its id: their own body is not hit in its first ticks), ticks flown, ticks in the water. */
    public int shooter = -1;
    int flown;
    int wet;

    public Cannonball(EntityType<? extends Cannonball> type, Level level) {
        super(type, level);
    }

    @Override
    public void m_8119_() {
        Level level = this.m_9236_();
        Vec3 v = this.m_20184_();
        Vec3 from = this.m_20182_();
        boolean water = level.m_6425_(BlockPos.m_274561_(from.f_82479_, from.f_82480_, from.f_82481_)).m_205070_(net.minecraft.tags.FluidTags.f_13131_);
        double drag = water ? 0.7 : DRAG;
        v = new Vec3(v.f_82479_ * drag, (v.f_82480_ - (water ? GRAVITY * 0.3 : GRAVITY)) * drag, v.f_82481_ * drag);
        this.m_20256_(v);
        Vec3 to = from.m_82549_(v);
        this.flown++;
        if (!level.f_46443_ && level instanceof ServerLevel server) {
            if (water) {
                if (this.wet++ == 0) {
                    server.m_8767_(ParticleTypes.f_123769_, from.f_82479_, from.f_82480_ + 0.2, from.f_82481_, 18, 0.4, 0.1, 0.4, 0.2);
                    server.m_6263_(null, from.f_82479_, from.f_82480_, from.f_82481_, com.hexhaki.piece.PieceSounds.event("piece.ship.splash"),
                        net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
                }
                if (this.wet > 30) {
                    this.m_146870_();
                    return;
                }
            } else if (hit(server, from, to)) {
                return;
            } else {
                server.m_8767_(ParticleTypes.f_123762_, from.f_82479_, from.f_82480_, from.f_82481_, 1, 0.02, 0.02, 0.02, 0.0);
            }
            if (this.flown > LIFE || to.f_82480_ < -128.0) {
                this.m_146870_();
                return;
            }
        }
        this.m_6034_(to.f_82479_, to.f_82480_, to.f_82481_);
    }

    /** What it meets first between {@code from} and {@code to}: it bursts there (true). */
    boolean hit(ServerLevel level, Vec3 from, Vec3 to) {
        double best = from.m_82554_(to);
        Vec3 at = null;
        boolean ship = false;
        // the world's blocks
        BlockHitResult block = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        if (block != null && block.m_6662_() != HitResult.Type.MISS) {
            double d = from.m_82554_(block.m_82450_());
            if (d <= best) {
                best = d;
                at = block.m_82450_();
            }
        }
        AABB sweep = new AABB(from.f_82479_, from.f_82480_, from.f_82481_, to.f_82479_, to.f_82480_, to.f_82481_).m_82400_(1.0);
        // bodies (not its shooter in its first ticks, not ships: their blocks are asked below)
        for (Entity e : level.m_45976_(Entity.class, sweep)) {
            if (e == this || e instanceof ShipEntity || e instanceof Cannonball || !e.m_6084_() || e.m_19879_() == this.shooter && this.flown <= CLEAR) {
                continue;
            }
            java.util.Optional<Vec3> on = e.m_20191_().m_82400_(0.2).m_82371_(from, to);
            if (on.isPresent()) {
                double d = from.m_82554_(on.get());
                if (d < best) {
                    best = d;
                    at = on.get();
                    ship = false;
                }
            }
        }
        // ships' blocks (her own ray, in her frame), not the one it was fired from in its first ticks
        Vec3 way = to.m_82546_(from);
        double len = way.m_82553_();
        if (len > 1.0E-9) {
            for (Entity e : level.m_45976_(ShipEntity.class, sweep.m_82400_(64.0))) {
                ShipEntity s = (ShipEntity) e;
                if (s.grid == null || s.physics == null || s.m_19879_() == this.firedFrom && this.flown <= CLEAR) {
                    continue;
                }
                double[] o = new double[3];
                s.physics.toLocal(from.f_82479_, from.f_82480_, from.f_82481_, o);
                double[] dir = new double[3];
                s.physics.unturn(way.f_82479_ / len, way.f_82480_ / len, way.f_82481_ / len, dir);
                double[] h = new double[7];
                if (s.grid.ray(o[0], o[1], o[2], dir[0], dir[1], dir[2], best, h) >= 0 && h[3] < best) {
                    best = h[3];
                    double[] w = new double[3];
                    s.physics.toWorld(h[0], h[1], h[2], w);
                    at = new Vec3(w[0], w[1], w[2]);
                    ship = true;
                }
            }
        }
        if (at == null) {
            return false;
        }
        // the burst (a ship's blocks broken by ship/ShipDamage from it, as from any explosion; over a ship the world's own blocks under
        // her are the sea's: left alone)
        Entity source = level.m_6815_(this.shooter);
        if (ship) {
            com.hexhaki.piece.server.WillDeeds.shipBroken(source, 2); // 4.4.9: the Itsumade's will, "destroying ships"
        }
        NpcShips.struck(level, at, POWER, source, false); // 4.5.5: who fired on a side's ship (her blocks broken by the explosion)
        level.m_254849_(source != null ? source : this, at.f_82479_, at.f_82480_, at.f_82481_, POWER,
            ship ? Level.ExplosionInteraction.NONE : Level.ExplosionInteraction.MOB);
        this.m_146870_();
        return true;
    }

    /** The ship it was fired from (its id, -1 none): her own blocks are not hit in its first ticks. */
    public int firedFrom = -1;

    @Override
    protected void m_8097_() {
    }

    @Override
    protected void m_7378_(CompoundTag tag) {
        this.m_146870_(); // a shot in flight is not kept
    }

    @Override
    protected void m_7380_(CompoundTag tag) {
    }

    @Override
    public Packet<ClientGamePacketListener> m_5654_() {
        return new ClientboundAddEntityPacket(this);
    }
}
