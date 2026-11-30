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
