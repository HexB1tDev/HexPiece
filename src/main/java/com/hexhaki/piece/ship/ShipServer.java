package com.hexhaki.piece.ship;

import com.hexhaki.piece.network.C2SShip;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CShipGrid;
import com.hexhaki.piece.network.S2CShipState;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

/**
 * 4.3.8: the ships on the server: each tick a ship sails (ship/ShipPhysics with the level's sea and land), its riders are kept where
 * they stand on it (or let go overboard), and its state goes to everyone who sees it; its blocks go to each client that starts to see it;
 * what players do with it (network/C2SShip) is checked here: where they walk on it, getting aboard, the helm, docking.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShipServer {
    private ShipServer() {
    }

    /** How far from where it stood a rider may say it moved in a tick (blocks), how near it must be to get aboard or take the helm. */
    static final double MOST_STEP = 1.6;
    static final double BOARD_REACH = 3.5;
    static final double HELM_REACH = 3.0;

    static void tick(ShipEntity ship, ServerLevel level) {
        if (NpcShips.orphan(ship)) {
            ship.m_146870_(); // 4.5.4: a side's ship from before a restart: never kept (NpcShips)
            return;
        }
        if (NpcShips.sinking(ship)) {
            NpcShips.sink(ship, level); // 4.5.5: going down (no lift), her riders with her
            ShipCrowd.tick(ship, level);
            return;
        }
        ShipPhysics s = ship.physics;
        // the helm: whoever holds it must still be aboard
        if (ship.pilot >= 0 && ship.pilotPlayer() == null) {
            ship.pilot = -1;
            s.throttle = 0.0;
            s.rudder = 0.0;
        }
        // 4.4.2: the wind where she sails, and her sail against what she needs
        s.windAngle = Wind.angle(level.m_7328_(), level.m_46467_());
        s.windStrength = Wind.strength(level.m_7328_(), level.m_46467_());
        s.sailCover = ship.sailCover();
        s.step(new ShipEntity.ShipWorld(level), 0.05);
        // 4.4.4: what she struck (the land) and the ships she meets
        ShipDamage.rammed(level, ship);
        ShipDamage.meet(level, ship);
        if (ship.m_213877_() || ship.grid == null) {
            return; // nothing left of her
        }
        s = ship.physics; // broken blocks gave her a new grid and physics
        ship.m_6034_(s.x, s.y, s.z);
        ship.snapshot();
        // 4.4.1: mobs, items and boats meeting her: aboard, or pushed out of her blocks
        ShipCrowd.tick(ship, level);
        // riders: those no longer aboard forgotten; the one at the helm kept behind it; mobs and items aboard walk and lie in her frame
        List<Integer> aboard = new ArrayList<>();
        for (Entity e : ship.m_20197_()) {
            aboard.add(e.m_19879_());
            ShipRider r = ship.rider(e);
            if (e.m_19879_() == ship.pilot) {
                helmStand(ship, r);
            } else if (!(e instanceof net.minecraft.world.entity.player.Player)) {
                ShipCrowd.ride(ship, e, r);
            }
        }
        ship.riders.keySet().removeIf(id -> !aboard.contains(id));
        breathe(ship, level);
        ShipEdit.tick(ship, level);
        // 4.6.1: at anchor and still, her blocks become the world's (ship/Mooring)
        Mooring.tick(ship, level);
        if (ship.m_213877_()) {
            return;
        }
        // the state, to everyone who sees it
        int[] ids = new int[ship.riders.size()];
        float[] places = new float[ids.length * 3];
        int k = 0;
        for (var e : ship.riders.entrySet()) {
            ids[k] = e.getKey();
            places[k * 3] = (float) e.getValue().x;
            places[k * 3 + 1] = (float) e.getValue().y;
            places[k * 3 + 2] = (float) e.getValue().z;
            k++;
        }
        PieceNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> ship), new S2CShipState(ship.m_19879_(), s.x, s.y, s.z,
            (float) s.yaw, (float) s.pitch, (float) s.roll, (float) s.vx, (float) s.vy, (float) s.vz, (float) s.yawRate, ship.pilot,
            (float) s.throttle, s.anchored, ids, places, (float) s.windAngle, (float) s.windStrength, (float) s.sailCover));
    }

    /**
     * Riders breathe inside her hull: the world under a ship is the sea (she is not in the world), so a rider whose eyes are in her hull
     * under the waterline is in the world's water: kept in breath while that place of her hull is dry (the sea outside has not reached
     * it: ShipGrid.floodLevel over the sea's height there).
     */
    static void breathe(ShipEntity ship, ServerLevel level) {
        ShipGrid g = ship.grid;
        ShipEntity.ShipWorld world = null;
        for (Entity e : ship.m_20197_()) {
            ShipRider r = ship.riders.get(e.m_19879_());
            if (r == null) {
                continue;
            }
            double eye = r.y + e.m_20192_();
            int cx = (int) Math.floor(r.x);
            int cy = (int) Math.floor(eye);
            int cz = (int) Math.floor(r.z);
            if (!g.inside(cx, cy, cz) || g.watertight(cx, cy, cz)) {
                continue;
            }
            if (world == null) {
                world = new ShipEntity.ShipWorld(level);
            }
            double[] w = new double[3];
            ship.physics.toWorld(r.x, eye, r.z, w);
            double sea = world.water(w[0], w[1], w[2]);
            if (Double.isNaN(sea)) {
                continue;
            }
            double[] local = new double[3];
            ship.physics.toLocal(w[0], sea, w[2], local);
            if (local[1] > eye && g.floodLevel[g.index(cx, cy, cz)] >= local[1]) {
                e.m_20301_(e.m_6062_());
            }
        }
    }

    /** Where the one at the helm stands: on the helm's own deck, a block behind it (away from the bow). */
    static void helmStand(ShipEntity ship, ShipRider r) {
        if (ship.helmCell < 0) {
            return;
        }
        ShipGrid g = ship.grid;
        int hx = ship.helmCell % g.sx;
        int hz = (ship.helmCell / g.sx) % g.sz;
        int hy = ship.helmCell / (g.sx * g.sz);
        r.x = hx + 0.5 - ship.bowX * 1.1;
        r.y = hy;
        r.z = hz + 0.5 - ship.bowZ * 1.1;
        r.vx = 0.0;
        r.vy = 0.0;
        r.vz = 0.0;
        r.onGround = true;
    }

    /** The ship's blocks as a client needs them (a client that starts to see her: nothing moved). */
    public static S2CShipGrid gridMessage(ShipEntity ship) {
        return gridMessage(ship, 0, 0, 0);
    }

    /** The ship's blocks as a client needs them, her old cells moved (ox, oy, oz) in them (4.4.0: her grid grown at sea). */
    public static S2CShipGrid gridMessage(ShipEntity ship, int ox, int oy, int oz) {
        ShipGrid g = ship.grid;
        boolean[] occludes = new boolean[ship.palette.length];
        for (int i = 1; i < ship.palette.length; i++) {
            // 4.4.5: a whole opaque cube (isSolidRender: stone, planks, logs; not a slab, a stair, glass, leaves): only such a block
            // hides the face of a block beside it whole (client/ship/ShipMesh leaves that face out)
            occludes[i] = ship.palette[i].m_60815_() && ship.palette[i].m_60804_(ship.m_9236_(), net.minecraft.core.BlockPos.f_121853_);
        }
        return new S2CShipGrid(ship.m_19879_(), g.sx, g.sy, g.sz, g.cells, g.block, g.mass, g.boxes, g.tight, occludes, ship.bowX, ship.bowZ,
            ship.helmCell, ox, oy, oz, ship.gridVersion);
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ShipEntity ship && ship.grid != null && event.getEntity() instanceof ServerPlayer player) {
            PieceNetwork.sendTo(player, gridMessage(ship));
        }
    }

    /**
     * A rider's sneak never takes it off a ship (it walks the deck crouched): the game lets a sneaking passenger go each tick, and that is
     * refused. Anything else that takes it off (a teleport, a portal, death) goes through (4.3.8: every let-go was refused, so a rider
     * teleported away was put back on the deck the next tick).
     */
    @SubscribeEvent
    public static void mount(EntityMountEvent event) {
        if (event.isDismounting() && event.getEntityBeingMounted() instanceof ShipEntity ship && !ship.lettingGo && !ship.m_213877_()
            && event.getEntityMounting().m_6084_() && event.getEntityMounting().m_6144_()) {
            event.setCanceled(true);
        }
    }

    /**
     * Leaving the game aboard: let go first, so the ship stays in the world (the game takes a vehicle with its only player into that
     * player's save and out of the world: a ship would vanish with whoever logged out on her).
     */
    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().m_20202_() instanceof ShipEntity ship) {
            ship.letGo(event.getEntity());
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the players

    public static void handle(ServerPlayer player, C2SShip m) {
        if (!(player.m_9236_().m_6815_(m.ship()) instanceof ShipEntity ship) || ship.physics == null) {
            return;
        }
        boolean aboard = player.m_20202_() == ship;
        switch (m.kind()) {
            case C2SShip.MOVE -> {
                if (!aboard || ship.pilot == player.m_19879_()) {
                    return;
                }
                if ((int) m.d() != ship.gridVersion) {
                    return; // stepped on her grid before it changed: its frame is not hers now
                }
                ShipRider r = ship.rider(player);
                double dx = m.a() - r.x;
                double dy = m.b() - r.y;
                double dz = m.c() - r.z;
                if (dx * dx + dy * dy + dz * dz > MOST_STEP * MOST_STEP || !Float.isFinite(m.a() + m.b() + m.c())) {
                    return; // too far for one tick: the client is corrected by the ship's next state
                }
                r.x = m.a();
                r.y = m.b();
                r.z = m.c();
                if (r.overboard(ship.grid)) {
                    overboard(ship, player);
                }
            }
            case C2SShip.BOARD -> {
                if (aboard || player.m_20159_()) {
                    return;
                }
                double[] w = new double[3];
                ship.physics.toWorld(m.a(), m.b(), m.c(), w);
                double dx = w[0] - player.m_20185_();
                double dy = w[1] - player.m_20186_();
                double dz = w[2] - player.m_20189_();
                if (dx * dx + dy * dy + dz * dz > BOARD_REACH * BOARD_REACH) {
                    return;
                }
                ShipRider r = new ShipRider(m.a(), m.b(), m.c());
                r.width = player.m_20205_();
                r.height = player.m_20206_();
                ship.riders.put(player.m_19879_(), r);
                player.m_7998_(ship, true);
                player.f_19789_ = 0.0F;
            }
            case C2SShip.HELM -> {
                if (!aboard || ship.helmCell < 0 || ship.pilot >= 0 && ship.pilot != player.m_19879_()) {
                    return;
                }
                ShipRider r = ship.rider(player);
                ShipGrid g = ship.grid;
                double hx = ship.helmCell % g.sx + 0.5;
                double hz = (ship.helmCell / g.sx) % g.sz + 0.5;
                double hy = ship.helmCell / (g.sx * g.sz);
                if ((r.x - hx) * (r.x - hx) + (r.y - hy) * (r.y - hy) + (r.z - hz) * (r.z - hz) > HELM_REACH * HELM_REACH) {
                    return;
                }
                ship.pilot = player.m_19879_();
            }
            case C2SShip.LEAVE -> {
                if (ship.pilot == player.m_19879_()) {
                    ship.pilot = -1;
                    ship.physics.throttle = 0.0;
                    ship.physics.rudder = 0.0;
                }
            }
            case C2SShip.CONTROL -> {
                if (ship.pilot != player.m_19879_()) {
                    return;
                }
                ship.physics.throttle = clamp(m.a(), -0.5, 1.0);
                ship.physics.rudder = clamp(m.b(), -1.0, 1.0);
                ship.physics.anchored = m.c() > 0.5F;
            }
            case C2SShip.GET_OFF -> {
                if (aboard) {
                    getOff(ship, player);
                }
            }
            case C2SShip.FLY -> {
                // 4.6.1 (the owner: "I cant fly around the boat"): one who may fly takes off from her deck: let go where they are
                if (aboard && player.m_150110_().f_35936_) {
                    ShipRider r = ship.rider(player);
                    double[] at = new double[3];
                    ship.physics.toWorld(r.x, r.y + 0.1, r.z, at);
                    ship.letGo(player);
                    player.m_6021_(at[0], at[1], at[2]);
                    player.m_20334_(ship.physics.vx * 0.05, 0.0, ship.physics.vz * 0.05);
                    player.f_19864_ = true;
                }
            }
            case C2SShip.START_BREAK -> ShipEdit.start(player, ship, (int) m.a());
            case C2SShip.BREAK -> ShipEdit.finish(player, ship, (int) m.a());
            case C2SShip.ABORT -> ShipEdit.stop(player);
            case C2SShip.DOCK -> {
                if (ship.pilot != player.m_19879_()) {
                    return;
                }
                double speed = Math.sqrt(ship.physics.vx * ship.physics.vx + ship.physics.vz * ship.physics.vz);
                if (!ship.physics.anchored || speed > 0.6) {
                    player.m_5661_(net.minecraft.network.chat.Component.m_237113_("Drop anchor and let her stop before docking."), true);
                    return;
                }
                ShipAssembly.dock(ship, player);
            }
            default -> {
            }
        }
    }

    /** 4.4.0: a block of hers used at sea (ship/ShipEdit.use). */
    public static void use(ServerPlayer player, com.hexhaki.piece.network.C2SShipUse m) {
        if (player.m_9236_().m_6815_(m.ship()) instanceof ShipEntity ship && ship.physics != null && ship.grid != null) {
            ShipEdit.use(player, ship, m.cell(), m.face(), m.hx(), m.hy(), m.hz());
        }
    }

    /**
     * 4.4.4 (the owner: "after riding a ship I cannot unmount it"): off her by one's own will (Shift held): over her side nearest
     * where one stands (a block clear of her box, at one's height: into the sea, or onto the pier or shore she lies at), with her way.
     */
    static void getOff(ShipEntity ship, ServerPlayer player) {
        ShipRider r = ship.rider(player);
        ShipGrid g = ship.grid;
        double half = player.m_20205_() * 0.5 + 0.4;
        double[][] ways = {{-half - r.x, 0}, {g.sx + half - r.x, 0}, {0, -half - r.z}, {0, g.sz + half - r.z}};
        double[] best = ways[0];
        for (double[] w : ways) {
            if (Math.abs(w[0]) + Math.abs(w[1]) < Math.abs(best[0]) + Math.abs(best[1])) {
                best = w;
            }
        }
        double[] at = new double[3];
        ship.physics.toWorld(r.x + best[0], r.y + 0.1, r.z + best[1], at);
        ship.letGo(player);
        player.m_6021_(at[0], at[1], at[2]);
        player.m_20334_(ship.physics.vx * 0.05, 0.0, ship.physics.vz * 0.05);
        player.f_19864_ = true;
    }

    /** A rider over the side: let go where it is, with the ship's way. */
    static void overboard(ShipEntity ship, ServerPlayer player) {
        ship.letGo(player);
        player.m_20334_(ship.physics.vx * 0.05, 0.0, ship.physics.vz * 0.05);
        player.f_19864_ = true;
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }
}
