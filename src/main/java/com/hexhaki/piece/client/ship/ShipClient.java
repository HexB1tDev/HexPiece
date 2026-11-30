package com.hexhaki.piece.client.ship;

import com.hexhaki.piece.network.C2SShip;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CShipGrid;
import com.hexhaki.piece.network.S2CShipState;
import com.hexhaki.piece.ship.ShipEntity;
import com.hexhaki.piece.ship.ShipGrid;
import com.hexhaki.piece.ship.RiderLegs;
import com.hexhaki.piece.ship.ShipPhysics;
import com.hexhaki.piece.ship.ShipRider;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.3.8: the ships on this client: their blocks and states from the server (network/S2CShipGrid, S2CShipState); one's own walking
 * aboard (ship/ShipRider, stepped here from the keys, in the ship's frame, sent to the server every tick: the deck never slides from
 * under one's feet); getting aboard (landing on a deck, or climbing out of the sea onto it); the helm (taken by using it: W/S set her
 * sails a step, A/D the rudder while held, Space the anchor, Shift leaves it; anchored, using it again docks her); one's view turned
 * with the ship as it turns, every frame.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ShipClient {
    private ShipClient() {
    }

    /** The helm's settings as this pilot holds them: the sails (steps of a third: -1 astern to 3 full), the anchor. */
    static int sails;
    static boolean anchor;
    static boolean wasForward;
    static boolean wasBack;
    static boolean wasJump;
    static int hintIn;
    /** The ship one was aboard last tick (-1 none): getting aboard is told once. */
    static int aboard = -1;
    /** The ship one rides and its yaw at the last frame (to turn one's view with it). */
    static int followShip = -1;
    static double followYaw;

    // ------------------------------------------------------------------------------------------------------------------ from the server

    public static void grid(S2CShipGrid m) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || !(mc.f_91073_.m_6815_(m.id()) instanceof ShipEntity ship)) {
            return;
        }
        BlockState[] palette = new BlockState[m.states().length];
        for (int i = 0; i < palette.length; i++) {
            palette[i] = Block.m_49803_(m.states()[i]);
        }
        ShipGrid g = new ShipGrid(m.sx(), m.sy(), m.sz(), m.cells(), m.states(), m.mass(), m.boxes(), m.tight());
        ship.grid = g;
        ship.palette = palette;
        ship.occludes = m.occludes();
        ship.helmCell = m.helm();
        ship.bowX = m.bowX();
        ship.bowZ = m.bowZ();
        ShipPhysics was = ship.physics;
        ship.physics = new ShipPhysics(g, m.bowX(), m.bowZ());
        if (was != null) {
            ship.physics.x = was.x;
            ship.physics.y = was.y;
            ship.physics.z = was.z;
            ship.physics.yaw = was.yaw;
            ship.physics.pitch = was.pitch;
            ship.physics.roll = was.roll;
        } else {
            ship.physics.x = ship.m_20185_();
            ship.physics.y = ship.m_20186_();
            ship.physics.z = ship.m_20189_();
            ship.snapshot();
            System.arraycopy(ship.now, 0, ship.was, 0, 6);
        }
        ship.light = new int[g.cells.length];
    }

    /** Something that happens to a ship (network/S2CShipEvent). */
    public static void event(com.hexhaki.piece.network.S2CShipEvent m) {
        if (m.kind() == com.hexhaki.piece.network.S2CShipEvent.DOCKING) {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91073_ != null && mc.f_91073_.m_6815_(m.ship()) instanceof ShipEntity ship) {
                ship.docking = true; // her hold is the world's from now on: never taken out again
            }
            ShipHold.putBack();
        }
    }

    /** A state from the server: kept until the next tick (see ShipEntity.pending). */
    public static void state(S2CShipState m) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null || !(mc.f_91073_.m_6815_(m.id()) instanceof ShipEntity ship) || ship.physics == null) {
            return;
        }
        ship.pending.add(m);
        while (ship.pending.size() > 4) {
            ship.pending.poll();
        }
    }

    /** At a tick: the ship's next state taken (one a tick; a backlog caught up so that at most one waits). */
    static void takeState(ShipEntity ship, int me) {
        S2CShipState m = ship.pending.poll();
        if (m == null) {
            return;
        }
        while (ship.pending.size() > 1) {
            m = ship.pending.poll();
        }
        ship.told(m.x(), m.y(), m.z(), m.yaw(), m.pitch(), m.roll(), m.vx(), m.vy(), m.vz(), m.yawRate());
        ship.pilot = m.pilot();
        ship.physics.throttle = m.throttle();
        ship.physics.anchored = m.anchored();
        for (int i = 0; i < m.riders().length; i++) {
            int id = m.riders()[i];
            // one's own place is one's own (stepped here), unless one is at the helm (the server stands one behind it)
            if (id == me && ship.pilot != me) {
                continue;
            }
            ShipRider r = ship.riders.get(id);
            if (r == null) {
                r = new ShipRider(m.places()[i * 3], m.places()[i * 3 + 1], m.places()[i * 3 + 2]);
                ship.riders.put(id, r);
            }
            double ox = r.x;
            double oz = r.z;
            r.x = m.places()[i * 3];
            r.y = m.places()[i * 3 + 1];
            r.z = m.places()[i * 3 + 2];
            // the walk of others aboard: how far they stepped on the deck (their legs: legs())
            if (id != me) {
                TARGETS.put(id, RiderLegs.target(Math.sqrt((r.x - ox) * (r.x - ox) + (r.z - oz) * (r.z - oz))));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ each tick

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null || mc.f_91073_ == null) {
            return;
        }
        // each ship's next state (before anything ticks: its riders are placed on it this tick), and the light at its blocks
        for (Entity e : mc.f_91073_.m_45976_(ShipEntity.class, player.m_20191_().m_82400_(512.0))) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.physics != null) {
                takeState(ship, player.m_19879_());
            }
            light(ship);
        }
        // 4.3.9: the sea out of every near ship's dry hull (where she lies this tick)
        ShipHold.tick(player, mc.f_91073_);
        try {
            aboardTick(player, mc);
        } finally {
            legs(player, mc);
        }
    }

    /** One's own part aboard (walking or at the helm), or getting aboard. */
    static void aboardTick(LocalPlayer player, Minecraft mc) {
        if (player.m_20202_() instanceof ShipEntity ship && ship.grid != null) {
            if (aboard != ship.m_19879_()) {
                // just aboard: the game's own "press Shift to dismount" is not how a ship is left
                aboard = ship.m_19879_();
                hintIn = 80;
                player.m_5661_(Component.m_237113_("Aboard. Walk the deck as on land; use the helm to sail her; go over the side to leave."),
                    true);
            }
            if (ship.pilot == player.m_19879_()) {
                helm(player, ship);
            } else {
                walk(player, ship);
            }
            return;
        }
        aboard = -1;
        followShip = -1;
        board(player, mc);
    }

    // ------------------------------------------------------------------------------------------------------------------ the legs

    /** Each rider's walk this tick (their legs' target), the game's own last v for each, what each began this tick at. */
    static final java.util.Map<Integer, Float> TARGETS = new java.util.HashMap<>();
    static final java.util.Map<Integer, Float> GAME_V = new java.util.HashMap<>();
    static final java.util.Map<Integer, Float> BEGAN = new java.util.HashMap<>();

    /** The tick's start: every rider's legs led by what the game's own update will leave out (ship/RiderLegs). */
    static void legs(LocalPlayer player, Minecraft mc) {
        BEGAN.clear();
        java.util.Set<Integer> riding = new java.util.HashSet<>();
        for (Entity e : mc.f_91073_.m_45976_(ShipEntity.class, player.m_20191_().m_82400_(512.0))) {
            ShipEntity ship = (ShipEntity) e;
            for (Entity passenger : ship.m_20197_()) {
                if (!(passenger instanceof net.minecraft.world.entity.LivingEntity living)) {
                    continue;
                }
                int id = living.m_19879_();
                riding.add(id);
                float target = id == ship.pilot ? 0.0F : TARGETS.getOrDefault(id, 0.0F);
                TARGETS.put(id, target);
                net.minecraft.world.entity.WalkAnimationState walk = living.f_267362_;
                float began = walk.m_267731_();
                walk.m_267566_(RiderLegs.lead(target, GAME_V.getOrDefault(id, 0.0F)), 1.0F);
                walk.m_267771_(began);
                BEGAN.put(id, began);
            }
        }
        TARGETS.keySet().retainAll(riding);
        GAME_V.keySet().retainAll(riding);
    }

    /** The tick's end: every rider's legs at the speed one walk update a tick leaves (ship/RiderLegs); the game's v kept. */
    @SubscribeEvent
    public static void legsEnd(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase != TickEvent.Phase.END || mc.f_91073_ == null || BEGAN.isEmpty()) {
            return;
        }
        for (java.util.Map.Entry<Integer, Float> b : BEGAN.entrySet()) {
            if (mc.f_91073_.m_6815_(b.getKey()) instanceof net.minecraft.world.entity.LivingEntity living) {
                net.minecraft.world.entity.WalkAnimationState walk = living.f_267362_;
                GAME_V.put(b.getKey(), RiderLegs.measured(b.getValue(), walk.m_267731_()));
                walk.m_267771_(RiderLegs.end(b.getValue(), TARGETS.getOrDefault(b.getKey(), 0.0F)));
            }
        }
        BEGAN.clear();
    }

    /** One's own walking aboard: the keys, in the ship's frame, against its blocks; told to the server. */
    static void walk(LocalPlayer player, ShipEntity ship) {
        ShipRider r = ship.rider(player);
        double heading = Math.toRadians(player.m_146908_()) + ship.physics.yaw;
        net.minecraft.client.player.Input in = player.f_108618_;
        boolean sprint = Minecraft.m_91087_().f_91066_.f_92091_.m_90857_();
        float forward = in.f_108567_;
        float strafe = in.f_108566_;
        double ox = r.x;
        double oz = r.z;
        r.step(ship.grid, forward, strafe, heading, in.f_108572_, in.f_108573_, sprint && forward > 0.0F);
        TARGETS.put(player.m_19879_(), RiderLegs.target(Math.sqrt((r.x - ox) * (r.x - ox) + (r.z - oz) * (r.z - oz))));
        PieceNetwork.toServer(new C2SShip(C2SShip.MOVE, ship.m_19879_(), (float) r.x, (float) r.y, (float) r.z, (float) heading));
        if (--hintIn <= 0) {
            hintIn = 60;
            if (near(ship, r, 3.0)) {
                player.m_5661_(Component.m_237113_("Use the helm to take it."), true);
            }
        }
    }

    /** At the helm: the sails a step at a time, the rudder while held, the anchor, Shift to let go of it. */
    static void helm(LocalPlayer player, ShipEntity ship) {
        net.minecraft.client.player.Input in = player.f_108618_;
        boolean forward = in.f_108567_ > 0.5F;
        boolean back = in.f_108567_ < -0.5F;
        if (forward && !wasForward) {
            sails = Math.min(3, sails + 1);
        }
        if (back && !wasBack) {
            sails = Math.max(-1, sails - 1);
        }
        if (in.f_108572_ && !wasJump) {
            anchor = !anchor;
            if (anchor) {
                sails = 0;
            }
        }
        wasForward = forward;
        wasBack = back;
        wasJump = in.f_108572_;
        // + rudder is starboard: D (strafe -1) turns her right
        float rudder = -in.f_108566_;
        PieceNetwork.toServer(new C2SShip(C2SShip.CONTROL, ship.m_19879_(), anchor ? 0.0F : sails / 3.0F, rudder, anchor ? 1.0F : 0.0F, 0.0F));
        if (in.f_108573_) {
            PieceNetwork.toServer(new C2SShip(C2SShip.LEAVE, ship.m_19879_(), 0, 0, 0, 0));
            sails = 0;
        }
        if (--hintIn <= 0) {
            hintIn = 10;
            String[] names = {"astern", "sails furled", "a third", "two thirds", "full sail"};
            double speed = Math.sqrt(ship.physics.vx * ship.physics.vx + ship.physics.vz * ship.physics.vz);
            player.m_5661_(Component.m_237113_((anchor ? "Anchored (use the helm to dock her) | " : "") + "Sails: " + names[sails + 1]
                + " | " + String.format("%.1f", speed) + " blocks/s | W/S sails, A/D rudder, Space anchor, Shift leave"), true);
        }
    }

    /**
     * Getting aboard: one's feet over a deck of a ship near (falling or standing on it) or one's body in its hull from the sea (climbing
     * out onto its deck there): told to the server, and held on that deck meanwhile.
     */
    static void board(LocalPlayer player, Minecraft mc) {
        for (Entity e : mc.f_91073_.m_45976_(ShipEntity.class, player.m_20191_().m_82400_(48.0))) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.grid == null || ship.physics == null) {
                continue;
            }
            double[] local = new double[3];
            ship.physics.toLocal(player.m_20185_(), player.m_20186_(), player.m_20189_(), local);
            ShipRider probe = new ShipRider(local[0], local[1], local[2]);
            probe.width = player.m_20205_();
            probe.height = player.m_20206_();
            ShipGrid g = ship.grid;
            if (local[0] < 0 || local[2] < 0 || local[0] > g.sx || local[2] > g.sz || local[1] < -2.5 || local[1] > g.sy + 1.0) {
                continue;
            }
            double deck = Double.NaN;
            // landing on it: a top under the feet within the fall of a tick or two
            if (player.m_20184_().f_82480_ <= 0.05) {
                double[] down = probe.collide(g, local[0], local[1] + 0.6, local[2], 0, -1.8, 0);
                if (down[1] > -1.8 + 1.0E-6) {
                    deck = local[1] + 0.6 + down[1];
                }
            }
            // climbing out of the sea: inside its hull, its deck within three blocks over one's feet
            if (Double.isNaN(deck) && inside(g, local[0], local[1], local[2])) {
                double[] down = probe.collide(g, local[0], local[1] + 3.2, local[2], 0, -3.2, 0);
                if (down[1] > -3.2 + 1.0E-6 && !inside(g, local[0], local[1] + 3.2 + down[1] + 0.05, local[2])) {
                    deck = local[1] + 3.2 + down[1];
                }
            }
            if (Double.isNaN(deck) || deck < local[1] - 1.6 || deck > local[1] + 3.3) {
                continue;
            }
            double[] w = new double[3];
            ship.physics.toWorld(local[0], deck, local[2], w);
            player.m_6034_(w[0], w[1], w[2]);
            player.m_20334_(ship.physics.vx * 0.05, 0.0, ship.physics.vz * 0.05);
            ShipRider r = new ShipRider(local[0], deck, local[2]);
            r.width = player.m_20205_();
            r.height = player.m_20206_();
            r.onGround = true;
            ship.riders.put(player.m_19879_(), r);
            PieceNetwork.toServer(new C2SShip(C2SShip.BOARD, ship.m_19879_(), (float) local[0], (float) deck, (float) local[2], 0));
            return;
        }
    }

    /** Whether a ship-local point lies inside one of its blocks' boxes. */
    static boolean inside(ShipGrid g, double x, double y, double z) {
        int cx = (int) Math.floor(x);
        int cy = (int) Math.floor(y);
        int cz = (int) Math.floor(z);
        if (!g.inside(cx, cy, cz)) {
            return false;
        }
        int p = g.cells[g.index(cx, cy, cz)];
        if (p == 0 || g.boxes[p] == null) {
            return false;
        }
        float[] b = g.boxes[p];
        for (int k = 0; k + 5 < b.length; k += 6) {
            if (x >= cx + b[k] && x <= cx + b[k + 3] && y >= cy + b[k + 1] && y <= cy + b[k + 4] && z >= cz + b[k + 2] && z <= cz + b[k + 5]) {
                return true;
            }
        }
        return false;
    }

    static boolean near(ShipEntity ship, ShipRider r, double reach) {
        if (ship.helmCell < 0) {
            return false;
        }
        ShipGrid g = ship.grid;
        double hx = ship.helmCell % g.sx + 0.5;
        double hz = (ship.helmCell / g.sx) % g.sz + 0.5;
        double hy = ship.helmCell / (g.sx * g.sz);
        return (r.x - hx) * (r.x - hx) + (r.y - hy) * (r.y - hy) + (r.z - hz) * (r.z - hz) < reach * reach;
    }

    /** Each block's light: the world's at its place now (packed, as the game draws blocks). */
    static void light(ShipEntity ship) {
        if (ship.grid == null || ship.physics == null || ship.light.length != ship.grid.cells.length) {
            return;
        }
        ShipGrid g = ship.grid;
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.m_91087_().f_91073_;
        for (int y = 0; y < g.sy; y++) {
            for (int z = 0; z < g.sz; z++) {
                for (int x = 0; x < g.sx; x++) {
                    int i = g.index(x, y, z);
                    if (g.cells[i] == 0) {
                        continue;
                    }
                    ship.light[i] = net.minecraft.client.renderer.LevelRenderer.m_109541_(level, ship.worldBlock(x + 0.5, y + 1.2, z + 0.5));
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the helm, used

    /**
     * Using or hitting what one looks at: a ship's block nearer than whatever the game found (the world beyond the deck, or nothing) is
     * the ship's: nothing goes through her deck to the world behind it (4.3.8: a ship is not in the world, so the game's own look passed
     * through her and broke or built on the seabed or the shore under her). Her helm, used aboard: taken, or (at it, anchored) docks her.
     */
    @SubscribeEvent
    public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (!event.isUseItem() && !event.isAttack() || player == null || mc.f_91073_ == null) {
            return;
        }
        double ex = player.m_20185_();
        double ey = player.m_20186_() + player.m_20192_();
        double ez = player.m_20189_();
        net.minecraft.world.phys.Vec3 look = player.m_20154_();
        ShipEntity hitShip = null;
        int hitCell = -1;
        double hitAt = REACH;
        for (Entity e : mc.f_91073_.m_45976_(ShipEntity.class, player.m_20191_().m_82400_(96.0))) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.grid == null || ship.physics == null) {
                continue;
            }
            double[] eye = new double[3];
            ship.physics.toLocal(ex, ey, ez, eye);
            double[] way = new double[3];
            ship.physics.unturn(look.f_82479_, look.f_82480_, look.f_82481_, way);
            double[] hit = new double[7];
            int cell = ship.grid.ray(eye[0], eye[1], eye[2], way[0], way[1], way[2], hitAt, hit);
            if (cell >= 0 && hit[3] < hitAt) {
                hitShip = ship;
                hitCell = cell;
                hitAt = hit[3];
            }
        }
        if (hitShip == null) {
            return;
        }
        // the game's own target, if nearer than her block, is what one meant
        net.minecraft.world.phys.HitResult target = mc.f_91077_;
        if (target != null && target.m_6662_() != net.minecraft.world.phys.HitResult.Type.MISS) {
            net.minecraft.world.phys.Vec3 at = target.m_82450_();
            double d = Math.sqrt((at.f_82479_ - ex) * (at.f_82479_ - ex) + (at.f_82480_ - ey) * (at.f_82480_ - ey)
                + (at.f_82481_ - ez) * (at.f_82481_ - ez));
            if (d < hitAt) {
                return;
            }
        }
        event.setCanceled(true);
        if (!event.isUseItem()) {
            return; // her blocks cannot be broken at sea yet: a swing, nothing more
        }
        event.setSwingHand(false);
        ShipEntity ship = hitShip;
        if (hitCell != ship.helmCell || player.m_20202_() != ship) {
            return;
        }
        if (ship.pilot == player.m_19879_()) {
            if (anchor) {
                PieceNetwork.toServer(new C2SShip(C2SShip.DOCK, ship.m_19879_(), 0, 0, 0, 0));
            }
        } else {
            sails = 0;
            anchor = ship.physics.anchored;
            PieceNetwork.toServer(new C2SShip(C2SShip.HELM, ship.m_19879_(), 0, 0, 0, 0));
        }
    }

    /** How far one reaches into a ship's blocks (the game's own reach in survival). */
    static final double REACH = 4.5;

    // ------------------------------------------------------------------------------------------------------------------ the view

    /** Every frame: one's view turned with the ship one rides as it turns (its yaw between its last two states, this frame's). */
    @SubscribeEvent
    public static void frame(TickEvent.RenderTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (player == null || !(player.m_20202_() instanceof ShipEntity ship) || ship.physics == null) {
            followShip = -1;
            return;
        }
        double[] st = new double[6];
        ship.between(event.renderTickTime, st);
        if (followShip != ship.m_19879_()) {
            followShip = ship.m_19879_();
            followYaw = st[3];
            return;
        }
        double d = st[3] - followYaw;
        d -= Math.floor((d + Math.PI) / (2.0 * Math.PI)) * 2.0 * Math.PI;
        followYaw = st[3];
        // + yaw here turns counter-clockwise seen from above; Minecraft's yaw turns clockwise
        float turn = (float) -Math.toDegrees(d);
        if (Math.abs(turn) < 1.0E-5F || Math.abs(turn) > 45.0F) {
            return;
        }
        player.m_146922_(player.m_146908_() + turn);
        player.f_19859_ += turn;
        player.f_20885_ += turn;
        player.f_20886_ += turn;
        player.f_20883_ += turn;
        player.f_20884_ += turn;
    }
}
