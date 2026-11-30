package com.hexhaki.piece.ship;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * 4.4.3 (the owner, of 4.3.8's "no damage": "fucking fix it"): a ship's blocks broken by explosions: a cannon's shot (ship/Cannonball),
 * TNT, a creeper, a fireball, anything that bursts near her. Each of her blocks near the burst is broken as the game's own explosions
 * break blocks, roughly: the burst's strength at it (its power, a little random, less with distance) against the block's blast
 * resistance (wood gives way, iron holds longer, obsidian never). Holed under her waterline she takes the sea and settles or sinks (her
 * physics: what her hull keeps dry carries her). Her helm is never broken.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShipDamage {
    private ShipDamage() {
    }

    /** The speed under which striking does no harm (blocks a second), and how a stronger blow becomes a burst at the blocks that struck. */
    static final double RAM_SPEED = 2.0;
    static final double RAM_POWER = 0.35;
    /** How hard two ships bounce off each other (0 to 1), how far they are stepped apart a tick while they still meet. */
    static final double BOUNCE = 0.2;
    static final double PART = 0.08;

    /**
     * 4.4.4: she struck the land this tick (ShipPhysics.impact, contact): over RAM_SPEED, the blocks of hers that struck are broken as a
     * burst of RAM_POWER x the speed over it would break them, there (the bow of a ship run hard ashore gives way; iron holds longer).
     */
    static void rammed(ServerLevel level, ShipEntity ship) {
        ShipPhysics s = ship.physics;
        if (s.impact <= RAM_SPEED || s.contacts == 0) {
            return;
        }
        crush(level, ship, s.contact, s.contacts, RAM_POWER * (s.impact - RAM_SPEED));
    }

    /** Her cells that struck, broken by a blow of {@code power} where they are (never her helm). */
    static void crush(ServerLevel level, ShipEntity ship, int[] cells, int n, double power) {
        java.util.Random rnd = new java.util.Random(level.m_46467_() * 31L + ship.m_19879_());
        List<Integer> broken = new ArrayList<>();
        for (int k = 0; k < n; k++) {
            int cell = cells[k];
            if (cell < 0 || cell >= ship.grid.cells.length || ship.grid.cells[cell] == 0 || cell == ship.helmCell || broken.contains(cell)) {
                continue;
            }
            if (ShipBlocks.breaks(power, 0.7 + 0.6 * rnd.nextDouble(), 0.0, ship.palette[ship.grid.cells[cell]].m_60734_().m_7325_())) {
                broken.add(cell);
            }
        }
        if (!broken.isEmpty()) {
            ShipEdit.clear(level, ship, broken);
        }
    }

    /**
     * 4.4.4: ships meeting (each pair once, by the lower id): never through each other: pushed apart across the line between them, their
     * closing turned to parting by their masses (ShipPhysics.bump); met over RAM_SPEED, the blocks where they met broken on both.
     */
    static void meet(ServerLevel level, ShipEntity ship) {
        int[] mine = new int[ShipPhysics.MOST_CONTACTS];
        int[] theirs = new int[ShipPhysics.MOST_CONTACTS];
        for (Entity e : level.m_45976_(ShipEntity.class, ShipCrowd.box(ship))) {
            if (!(e instanceof ShipEntity other) || other == ship || other.m_19879_() < ship.m_19879_() || other.grid == null
                || other.physics == null || other.m_213877_()) {
                continue;
            }
            int a = ShipPhysics.meeting(ship.physics, other.physics, mine);
            int b = ShipPhysics.meeting(other.physics, ship.physics, theirs);
            if (a + b == 0) {
                continue;
            }
            double met = ShipPhysics.bump(ship.physics, other.physics, BOUNCE, PART);
            if (met > RAM_SPEED) {
                double power = RAM_POWER * (met - RAM_SPEED);
                crush(level, ship, mine, a, power);
                crush(level, other, theirs, b, power);
            }
        }
    }

    /** Any explosion on the server: every ship near it hurt. */
    @SubscribeEvent
    public static void detonate(ExplosionEvent.Detonate event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Explosion explosion = event.getExplosion();
        Vec3 at = explosion.getPosition();
        float power = 4.0F;
        try {
            Float radius = ObfuscationReflectionHelper.getPrivateValue(Explosion.class, explosion, "f_46017_");
            if (radius != null) {
                power = radius;
            }
        } catch (RuntimeException e) {
            power = 4.0F; // TNT's
        }
        blast(level, at, power);
    }

    /** A burst of {@code power} at a world point: every ship near it hurt. */
    public static void blast(ServerLevel level, Vec3 at, float power) {
        AABB near = new AABB(at.f_82479_, at.f_82480_, at.f_82481_, at.f_82479_, at.f_82480_, at.f_82481_).m_82400_(power + 96.0);
        for (Entity e : level.m_45976_(ShipEntity.class, near)) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.grid != null && ship.physics != null && !ship.m_213877_()) {
                hurt(level, ship, at, power);
            }
        }
    }

    /** Her blocks broken by a burst of {@code power} at a world point. */
    static void hurt(ServerLevel level, ShipEntity ship, Vec3 at, float power) {
        ShipGrid g = ship.grid;
        double[] c = new double[3];
        ship.physics.toLocal(at.f_82479_, at.f_82480_, at.f_82481_, c);
        double reach = power * 1.3 / ShipBlocks.FALL;
        int x0 = Math.max(0, (int) Math.floor(c[0] - reach));
        int y0 = Math.max(0, (int) Math.floor(c[1] - reach));
        int z0 = Math.max(0, (int) Math.floor(c[2] - reach));
        int x1 = Math.min(g.sx - 1, (int) Math.floor(c[0] + reach));
        int y1 = Math.min(g.sy - 1, (int) Math.floor(c[1] + reach));
        int z1 = Math.min(g.sz - 1, (int) Math.floor(c[2] + reach));
        if (x0 > x1 || y0 > y1 || z0 > z1) {
            return;
        }
        java.util.Random rnd = new java.util.Random(level.m_46467_() * 7919L + ship.m_19879_());
        List<Integer> broken = new ArrayList<>();
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    int cell = g.index(x, y, z);
                    if (g.cells[cell] == 0 || cell == ship.helmCell) {
                        continue;
                    }
                    double dx = x + 0.5 - c[0];
                    double dy = y + 0.5 - c[1];
                    double dz = z + 0.5 - c[2];
                    double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    BlockState state = ship.palette[g.cells[cell]];
                    if (ShipBlocks.breaks(power, 0.7 + 0.6 * rnd.nextDouble(), d, state.m_60734_().m_7325_())) {
                        broken.add(cell);
                    }
                }
            }
        }
        if (!broken.isEmpty()) {
            ShipEdit.clear(level, ship, broken);
        }
    }

}
