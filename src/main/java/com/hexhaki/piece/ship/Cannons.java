package com.hexhaki.piece.ship;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 4.4.3: a cannon fired (ship/ShipCannonBlock in the world, or aboard a ship: ship/ShipEdit): a cannonball and gunpowder taken from the
 * gunner's pack (none in creative), the shot (ship/Cannonball) sent toward where they look (ship/CannonAim: within the barrel's swing),
 * from the muzzle, with the ship's own way when aboard; the boom, the smoke and flame at the muzzle, the ship kicked back a little. A
 * cannon fires once every {@link #RELOAD} ticks.
 */
public final class Cannons {
    private Cannons() {
    }

    /** The barrel's height over its block's floor (the model's), how far ahead its muzzle is, the shot's speed (blocks a tick). */
    public static final double BORE = 0.48;
    static final double MUZZLE = 0.95;
    public static final double SPEED = 2.6;
    /** Ticks between two shots of one cannon; how hard a shot kicks her back (blocks a second). */
    static final int RELOAD = 40;
    static final double RECOIL = 0.35;

    /** When each cannon last fired (its key: a world block's, or a ship's id and cell). */
    static final Map<String, Long> LAST = new HashMap<>();

    /** A cannon of hers fired at sea: from her cell, her barrel turned with her. */
    static void fromShip(ServerLevel level, ServerPlayer gunner, ShipEntity ship, int cell, BlockState state) {
        ShipGrid g = ship.grid;
        int x = cell % g.sx;
        int z = (cell / g.sx) % g.sz;
        int y = cell / (g.sx * g.sz);
        double[] o = new double[3];
        ship.physics.toWorld(x + 0.5, y + BORE, z + 0.5, o);
        Direction d = state.m_61143_(HorizontalDirectionalBlock.f_54117_);
        double[] w = new double[3];
        ship.physics.turn(d.m_122429_(), 0.0, d.m_122431_(), w);
        fire(level, gunner, o[0], o[1], o[2], w[0], w[2], ship, "s" + ship.m_19879_() + ":" + cell);
    }

    /** A cannon at (x, y, z: its bore's middle) whose barrel lies along (bx, bz), fired by {@code gunner}. */
    public static void fire(ServerLevel level, ServerPlayer gunner, double x, double y, double z, double bx, double bz, ShipEntity ship,
        String key) {
        long now = level.m_46467_();
        Long last = LAST.get(key);
        if (last != null && now - last < RELOAD) {
            gunner.m_5661_(Component.m_237113_("The cannon is being sponged and loaded..."), true);
            return;
        }
        if (!gunner.m_7500_() && !take(gunner)) {
            gunner.m_5661_(Component.m_237113_("Load the cannon: a cannonball and gunpowder in your pack."), true);
            return;
        }
        LAST.put(key, now);
        // 4.4.4 (the owner: "the cannons should shoot forward from the barrel, not where the player is looking")
        shoot(level, gunner.m_19879_(), x, y, z, CannonAim.barrel(bx, bz), ship);
    }

    /**
     * 4.5.8: a cannon of a side's ship fired by her crew at her foe (ship/NpcShips' duels): no gunner's pack (her powder and shot are
     * her own), the shot along {@code way} (laid by ShipDuel.elevation, within the barrel's swing: CannonAim.aim), credited to
     * {@code shooter} (her captain's id, or -1). False while that cannon is still being loaded.
     */
    static boolean fromNpc(ServerLevel level, ShipEntity ship, int cell, double[] way, int shooter) {
        long now = level.m_46467_();
        String key = "s" + ship.m_19879_() + ":" + cell;
        Long last = LAST.get(key);
        if (last != null && now - last < RELOAD) {
            return false;
        }
        LAST.put(key, now);
        ShipGrid g = ship.grid;
        double[] o = new double[3];
        ship.physics.toWorld(cell % g.sx + 0.5, cell / (g.sx * g.sz) + BORE, (cell / g.sx) % g.sz + 0.5, o);
        shoot(level, shooter, o[0], o[1], o[2], way, ship);
        return true;
    }

    /**
     * 4.6.1: a cannon in the world (a side's ship at anchor: ship/NpcShips) fired by her crew along {@code way}, no gunner's pack, credited
     * to {@code shooter}. False while it is still being loaded.
     */
    static boolean fromWorld(ServerLevel level, net.minecraft.core.BlockPos pos, double[] way, int shooter) {
        long now = level.m_46467_();
        String key = "w" + pos.m_121878_();
        Long last = LAST.get(key);
        if (last != null && now - last < RELOAD) {
            return false;
        }
        LAST.put(key, now);
        shoot(level, shooter, pos.m_123341_() + 0.5, pos.m_123342_() + BORE, pos.m_123343_() + 0.5, way, null);
        return true;
    }

    /** The shot itself: from the muzzle along {@code way} (unit), with her way and her kick back when fired from a ship. */
    static void shoot(ServerLevel level, int shooter, double x, double y, double z, double[] way, ShipEntity ship) {
        double mx = x + way[0] * MUZZLE;
        double my = y + way[1] * MUZZLE;
        double mz = z + way[2] * MUZZLE;
        Cannonball ball = com.hexhaki.piece.PieceEntities.CANNONBALL.get().m_20615_(level);
        if (ball == null) {
            return;
        }
        double sx = 0.0;
        double sz = 0.0;
        if (ship != null) {
            sx = ship.physics.vx * 0.05;
            sz = ship.physics.vz * 0.05;
            ball.firedFrom = ship.m_19879_();
            // her kick back
            ship.physics.vx -= way[0] * RECOIL;
            ship.physics.vz -= way[2] * RECOIL;
        }
        ball.shooter = shooter;
        ball.m_6034_(mx, my, mz);
        ball.m_20334_(way[0] * SPEED + sx, way[1] * SPEED, way[2] * SPEED + sz);
        level.m_7967_(ball);
        level.m_8767_(ParticleTypes.f_123755_, mx, my, mz, 16, 0.25, 0.25, 0.25, 0.04);
        level.m_8767_(ParticleTypes.f_123744_, mx, my, mz, 6, 0.12, 0.12, 0.12, 0.02);
        level.m_6263_(null, mx, my, mz, com.hexhaki.piece.PieceSounds.event("piece.ship.cannon"), SoundSource.BLOCKS, 2.5F,
            0.9F + level.m_213780_().m_188501_() * 0.2F);
    }

    /** A cannonball and gunpowder taken from the gunner's pack (both, or neither). */
    static boolean take(ServerPlayer gunner) {
        Item ball = com.hexhaki.piece.PieceItems.CANNONBALL.get();
        Item powder = ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", "gunpowder"));
        Inventory inventory = gunner.m_150109_();
        int b = -1;
        int p = -1;
        for (int k = 0; k < inventory.m_6643_(); k++) {
            ItemStack stack = inventory.m_8020_(k);
            if (stack.m_41619_()) {
                continue;
            }
            if (b < 0 && stack.m_41720_() == ball) {
                b = k;
            }
            if (p < 0 && stack.m_41720_() == powder) {
                p = k;
            }
        }
        if (b < 0 || p < 0) {
            return false;
        }
        inventory.m_8020_(b).m_41774_(1);
        inventory.m_8020_(p).m_41774_(1);
        return true;
    }
}
