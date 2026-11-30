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
        ship.occludes = m.occludes();
        ship.bowX = m.bowX();
        ship.bowZ = m.bowZ();
        if (ship.grid != null && ship.physics != null) {
            // 4.4.0: her blocks changed at sea: she stays where she is (her riders, one's own place, her cracks moved with her cells)
            if (breakShip == ship.m_19879_()) {
                breakShip = -1; // the block being broken may have moved: begun again by holding on
            }
            ship.regrid(g, palette, m.ox(), m.oy(), m.oz());
            ship.helmCell = m.helm();
            ship.gridVersion = m.version();
            return;
        }
        ship.grid = g;
        ship.palette = palette;
        ship.helmCell = m.helm();
        ship.gridVersion = m.version();
        ship.countSails();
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
        } else if (m.kind() == com.hexhaki.piece.network.S2CShipEvent.BREAKING) {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91073_ != null && mc.f_91073_.m_6815_(m.ship()) instanceof ShipEntity ship) {
                if (m.b() < 0) {
                    ship.cracks.remove(m.a());
                } else if (!(breakShip == ship.m_19879_() && breakCell == m.a())) {
                    ship.cracks.put(m.a(), m.b()); // one's own breaking draws its own cracks
                }
            }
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

    /** 4.5.7: the ticks each ship has gone on by herself (no state came: ShipEntity.drift), by entity id. */
    static final java.util.Map<Integer, Integer> DRIFTED = new java.util.HashMap<>();
    /** How many ticks running a ship goes on by herself before she waits for the server. */
    static final int MOST_DRIFT = 3;

    /**
     * At a tick: the ship's next state taken (one a tick; a backlog caught up so that at most one waits). 4.5.7: none came: she goes on
     * as she was going (ShipEntity.drift, at most {@link #MOST_DRIFT} ticks running); after that the newest state is taken (the ones
     * between are where she has already been drawn going on).
     */
    static void takeState(ShipEntity ship, int me) {
        S2CShipState m = ship.pending.poll();
        int drifted = DRIFTED.getOrDefault(ship.m_19879_(), 0);
        if (m == null) {
            if (drifted < MOST_DRIFT) {
                ship.drift();
                DRIFTED.put(ship.m_19879_(), drifted + 1);
            }
            return;
        }
        while (ship.pending.size() > (drifted > 0 ? 0 : 1)) {
            m = ship.pending.poll();
        }
        DRIFTED.remove(ship.m_19879_());
        ship.told(m.x(), m.y(), m.z(), m.yaw(), m.pitch(), m.roll(), m.vx(), m.vy(), m.vz(), m.yawRate());
        ship.pilot = m.pilot();
        ship.physics.throttle = m.throttle();
        ship.physics.anchored = m.anchored();
        ship.physics.windAngle = m.wind();
        ship.physics.windStrength = m.windStrength();
        ship.physics.sailCover = m.sail();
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
        java.util.Set<Integer> near = new java.util.HashSet<>();
        for (Entity e : mc.f_91073_.m_45976_(ShipEntity.class, player.m_20191_().m_82400_(512.0))) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.physics != null) {
                takeState(ship, player.m_19879_());
            }
            light(ship);
            near.add(ship.m_19879_());
        }
        ShipMesh.forget(near); // 4.4.5
        DRIFTED.keySet().retainAll(near);
        // 4.3.9: the sea out of every near ship's dry hull (where she lies this tick)
        ShipHold.tick(player, mc.f_91073_);
        // 4.4.0: breaking her blocks while the key is held
        breakTick(mc, player);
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
                player.m_5661_(Component.m_237113_("Aboard. Walk her deck as on land; use her helm to sail her; hold Shift to get off her."),
                    true);
                shiftHeld = player.f_108618_.f_108573_ ? GET_OFF_TICKS : 0; // a Shift still held from before boarding never gets one off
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
        if (!board(player, mc)) {
            fend(player, mc);
        }
    }

    /**
     * 4.4.1: one's self (swimming at her side, walking into her from a pier) or the boat one drives, against her blocks: pushed out
     * across, the shortest way through an open face (ship/ShipRider.meet), one's way into her taken off. Her deck's top is boarded by
     * board(), not fended.
     */
    static void fend(LocalPlayer player, Minecraft mc) {
        Entity body = player;
        Entity vehicle = player.m_20202_();
        if (vehicle != null) {
            if (vehicle instanceof ShipEntity || !vehicle.m_6109_()) {
                return;
            }
            body = vehicle; // a boat one drives: one's own client moves it
        }
        double[] local = new double[3];
        double[] w = new double[3];
        for (Entity e : mc.f_91073_.m_45976_(ShipEntity.class, body.m_20191_().m_82400_(48.0))) {
            ShipEntity ship = (ShipEntity) e;
            if (ship.grid == null || ship.physics == null) {
                continue;
            }
            ship.physics.toLocal(body.m_20185_(), body.m_20186_(), body.m_20189_(), local);
            double[] m = ShipRider.meet(ship.grid, local[0], local[1], local[2], body.m_20205_() * 0.5, body.m_20206_());
            if (m == null || !Double.isNaN(m[2]) && body == player || Math.abs(m[0]) + Math.abs(m[1]) + Math.abs(m[3]) < 1.0E-9) {
                continue;
            }
            ship.physics.turn(m[0], m[3], m[1], w);
            body.m_6034_(body.m_20185_() + w[0], body.m_20186_() + w[1], body.m_20189_() + w[2]);
            double len = Math.sqrt(w[0] * w[0] + w[2] * w[2]);
            if (len > 1.0E-9) {
                double nx = w[0] / len;
                double nz = w[2] / len;
                net.minecraft.world.phys.Vec3 v = body.m_20184_();
                double into = v.f_82479_ * nx + v.f_82481_ * nz;
                double shipInto = (ship.physics.vx * nx + ship.physics.vz * nz) * 0.05;
                double want = Math.max(into, shipInto);
                body.m_20334_(v.f_82479_ + (want - into) * nx, v.f_82480_, v.f_82481_ + (want - into) * nz);
            }
        }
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

    /** 4.6.1: the jump key last tick, ticks since it was last pressed (a second press within FLY_GAP takes off, as Minecraft's 7). */
    static boolean jumpWas;
    static int jumpGap = 7;
    static final int FLY_GAP = 7;

    /** One's own walking aboard: the keys, in the ship's frame, against its blocks; told to the server. */
    /** Ticks Shift has been held aboard (not at her helm): held {@link #GET_OFF_TICKS}, one gets off her. */
    static int shiftHeld;
    static final int GET_OFF_TICKS = 15;

    static void walk(LocalPlayer player, ShipEntity ship) {
        ShipRider r = ship.rider(player);
        // 4.4.4: Shift held: off her (a tap is a crouch on her deck)
        if (player.f_108618_.f_108573_) {
            if (++shiftHeld == GET_OFF_TICKS) {
                PieceNetwork.toServer(new C2SShip(C2SShip.GET_OFF, ship.m_19879_(), 0, 0, 0, 0));
            }
        } else {
            shiftHeld = 0;
        }
        net.minecraft.client.player.Input in = player.f_108618_;
        // 4.6.1: one who may fly takes off from her deck as on land (jump twice quickly): off her where they are, flying
        if (in.f_108572_ && !jumpWas) {
            if (player.m_150110_().f_35936_ && jumpGap < FLY_GAP) {
                PieceNetwork.toServer(new C2SShip(C2SShip.FLY, ship.m_19879_(), 0, 0, 0, 0));
                player.m_150110_().f_35935_ = true;
                player.m_6885_();
                jumpWas = true;
                jumpGap = FLY_GAP;
                return;
            }
            jumpGap = 0;
        } else if (jumpGap < FLY_GAP) {
            jumpGap++;
        }
        jumpWas = in.f_108572_;
        double heading = Math.toRadians(player.m_146908_()) + ship.physics.yaw;
        boolean sprint = Minecraft.m_91087_().f_91066_.f_92091_.m_90857_();
        float forward = in.f_108567_;
        float strafe = in.f_108566_;
        double ox = r.x;
        double oz = r.z;
        r.step(ship.grid, forward, strafe, heading, in.f_108572_, in.f_108573_, sprint && forward > 0.0F);
        TARGETS.put(player.m_19879_(), RiderLegs.target(Math.sqrt((r.x - ox) * (r.x - ox) + (r.z - oz) * (r.z - oz))));
        PieceNetwork.toServer(new C2SShip(C2SShip.MOVE, ship.m_19879_(), (float) r.x, (float) r.y, (float) r.z, ship.gridVersion));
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
            shiftHeld = GET_OFF_TICKS; // leaving the helm never gets one off her with the same press
            // 4.6.0 (the owner: "shift also does not allow you to quit the helm"): let go at once here (not a tick or two later, when the
            // server's next state says so: meanwhile the helm's line stayed up and one stood held behind the wheel), and told so
            ship.pilot = -1;
            hintIn = 60;
            player.m_5661_(Component.m_237113_("You let go of the helm. Walk her deck; hold Shift to get off her."), true);
            return;
        }
        if (--hintIn <= 0) {
            hintIn = 10;
            helmTicks += 10;
            player.m_5661_(Component.m_237113_(helmLine(ship, anchor, sails, helmTicks)), true);
        }
    }

    /** Ticks at the helm since taking it (the keys are told first, then her sailing). */
    static int helmTicks;

    /**
     * 4.4.2: the helm's line: the keys for the first five seconds, then her sails, her speed and the wind (from where, how hard, her
     * point of sail), and a word when she carries too little sail for her size.
     */
    static String helmLine(ShipEntity ship, boolean anchored, int sails, int ticks) {
        if (anchored) {
            // 4.6.1: at anchor and still she lies at anchor as the world's blocks (ship/Mooring)
            return "Anchor down: once she lies still her blocks become the world's (Space weighs anchor)";
        }
        if (ticks <= 100) {
            return "W/S set her sails, A/D the rudder, Space the anchor, Shift leave the helm";
        }
        String[] names = {"Rowing astern", "Sails furled", "A third of her sail", "Two thirds of her sail", "Full sail"};
        ShipPhysics p = ship.physics;
        double speed = Math.sqrt(p.vx * p.vx + p.vz * p.vz);
        String line = names[sails + 1] + " | " + String.format("%.1f", speed) + " blocks/s";
        if (!Double.isNaN(p.windAngle)) {
            double[] bow = p.bow();
            line += " | wind from the " + com.hexhaki.piece.ship.Wind.from(p.windAngle) + ", " + com.hexhaki.piece.ship.Wind.force(p.windStrength)
                + ": " + com.hexhaki.piece.ship.Wind.point(p.offWind(bow[0], bow[1]));
            if (sails > 0 && p.sailCover < 0.35) {
                line += " | too little sail for her size: she is rowed";
            }
        }
        return line;
    }

    /**
     * Getting aboard: one's feet over a deck of a ship near (falling or standing on it) or one's body in its hull from the sea (climbing
     * out onto its deck there): told to the server, and held on that deck meanwhile.
     */
    static boolean board(LocalPlayer player, Minecraft mc) {
        // 4.6.1 (the owner: "I cant fly around the boat"): flying (or gliding) one never lands on her by passing over her deck
        if (player.m_150110_().f_35935_ || player.m_21255_()) {
            return false;
        }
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
            return true;
        }
        return false;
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

    /**
     * Each block's light: the world's at its place now (packed, as the game draws blocks). 4.4.5 (the owner: "avoid as much lag as
     * possible"): only her blocks with a face to draw (ShipMesh.lit: none buried in her hull), a quarter of them each tick (each one
     * every fifth of a second; all at once when her blocks have just changed).
     */
    static void light(ShipEntity ship) {
        if (ship.grid == null || ship.physics == null || ship.palette == null || ship.light.length != ship.grid.cells.length) {
            return;
        }
        ShipMesh mesh = ShipMesh.of(ship);
        ShipGrid g = ship.grid;
        net.minecraft.client.multiplayer.ClientLevel level = Minecraft.m_91087_().f_91073_;
        int[] lit = mesh.lit;
        boolean all = !mesh.litOnce;
        mesh.litOnce = true;
        int turn = mesh.lightTurn++ & 3;
        for (int k = all ? 0 : turn; k < lit.length; k += all ? 1 : 4) {
            int i = lit[k];
            int x = i % g.sx;
            int y = i / (g.sx * g.sz);
            int z = (i / g.sx) % g.sz;
            ship.light[i] = net.minecraft.client.renderer.LevelRenderer.m_109541_(level, ship.worldBlock(x + 0.5, y + 1.2, z + 0.5));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the helm, used

    /** What one looks at of a ship: her, the cell, the hit (point 0..2, distance 3, the face's normal 4..6, her frame); or null. */
    record Target(ShipEntity ship, int cell, double[] hit) {
        /** The face looked at as Direction's 3D index (0 down, 1 up, 2 north, 3 south, 4 west, 5 east). */
        int face() {
            return this.hit[5] < 0 ? 0 : this.hit[5] > 0 ? 1 : this.hit[6] < 0 ? 2 : this.hit[6] > 0 ? 3 : this.hit[4] < 0 ? 4 : 5;
        }
    }

    /**
     * The ship's block one looks at, if any is nearer than whatever the game itself found (the world beyond her deck, or nothing): a
     * ship is not in the world, so the game's own look passes through her.
     */
    static Target target(Minecraft mc, LocalPlayer player) {
        double ex = player.m_20185_();
        double ey = player.m_20186_() + player.m_20192_();
        double ez = player.m_20189_();
        net.minecraft.world.phys.Vec3 look = player.m_20154_();
        Target best = null;
        double nearest = REACH;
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
            int cell = ship.grid.ray(eye[0], eye[1], eye[2], way[0], way[1], way[2], nearest, hit);
            if (cell >= 0 && hit[3] < nearest) {
                best = new Target(ship, cell, hit);
                nearest = hit[3];
            }
        }
        if (best == null) {
            return null;
        }
        net.minecraft.world.phys.HitResult game = mc.f_91077_;
        if (game != null && game.m_6662_() != net.minecraft.world.phys.HitResult.Type.MISS) {
            net.minecraft.world.phys.Vec3 at = game.m_82450_();
            double d = Math.sqrt((at.f_82479_ - ex) * (at.f_82479_ - ex) + (at.f_82480_ - ey) * (at.f_82480_ - ey)
                + (at.f_82481_ - ez) * (at.f_82481_ - ez));
            if (d < nearest) {
                return null;
            }
        }
        return best;
    }

    /**
     * Using or hitting a ship's block (4.4.0: the owner, of 4.3.8's "building on her at sea": "fucking fix it"): nothing goes through
     * her deck to the world behind it. Hitting starts breaking it (held: tick()'s breakTick); using it is the server's (ship/ShipEdit:
     * her doors, chests, levers, crafting tables used, a block in the hand placed against her face); her helm, used aboard: taken, or
     * (at it, anchored) docks her.
     */
    @SubscribeEvent
    public static void use(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer player = mc.f_91074_;
        if (!event.isUseItem() && !event.isAttack() || player == null || mc.f_91073_ == null) {
            return;
        }
        // 4.5.7: a blow at someone aboard the same ship (the game's own aim passes over them)
        Entity mate = event.isAttack() ? mate(mc, player) : null;
        if (mate != null) {
            event.setCanceled(true); // the hand still swings (the event's own)
            mc.f_91072_.m_105223_(player, mate);
            return;
        }
        Target t = target(mc, player);
        if (t == null) {
            return;
        }
        event.setCanceled(true);
        ShipEntity ship = t.ship();
        if (event.isAttack()) {
            if (t.cell() == ship.helmCell) {
                player.m_5661_(Component.m_237113_("Her helm holds her together: dock her before you take it."), true);
            } else if (player.m_7500_() && breakDelay == 0) {
                PieceNetwork.toServer(new C2SShip(C2SShip.BREAK, ship.m_19879_(), t.cell(), 0, 0, 0));
                breakDelay = 5;
            }
            return; // survival breaking runs while the key is held (breakTick)
        }
        if (t.cell() == ship.helmCell && player.m_20202_() == ship) {
            event.setSwingHand(false);
            if (ship.pilot == player.m_19879_()) {
                if (anchor) {
                    PieceNetwork.toServer(new C2SShip(C2SShip.DOCK, ship.m_19879_(), 0, 0, 0, 0));
                }
            } else {
                sails = 0;
                helmTicks = 0;
                anchor = ship.physics.anchored;
                PieceNetwork.toServer(new C2SShip(C2SShip.HELM, ship.m_19879_(), 0, 0, 0, 0));
            }
            return;
        }
        PieceNetwork.toServer(new com.hexhaki.piece.network.C2SShipUse(ship.m_19879_(), t.cell(), t.face(), (float) t.hit()[0],
            (float) t.hit()[1], (float) t.hit()[2]));
    }

    /**
     * 4.5.7 (the owner: "The entities that are aboard the ship are barely like able to be hit ... It's very fucking hard"): the one
     * aboard one's own ship whom one's blow reaches, or null. Everyone aboard rides her (a passenger, as on a horse), and the game's own
     * aim passes over anyone who rides the same thing as the one aiming (a rider never strikes its horse-mate): from her deck no one else
     * aboard could be struck, and the blow went to the block of hers behind them. Here they are found as the game finds anyone: the
     * nearest whose box the look crosses within reach (3 blocks, 5 in creative), unless the world, someone not aboard or a block of hers
     * is nearer.
     */
    static Entity mate(Minecraft mc, LocalPlayer player) {
        if (!(player.m_20202_() instanceof ShipEntity ship)) {
            return null;
        }
        net.minecraft.world.phys.Vec3 eye = new net.minecraft.world.phys.Vec3(player.m_20185_(), player.m_20186_() + player.m_20192_(),
            player.m_20189_());
        net.minecraft.world.phys.Vec3 look = player.m_20154_();
        double reach = player.m_7500_() ? 5.0 : 3.0;
        net.minecraft.world.phys.Vec3 end = new net.minecraft.world.phys.Vec3(eye.f_82479_ + look.f_82479_ * reach,
            eye.f_82480_ + look.f_82480_ * reach, eye.f_82481_ + look.f_82481_ * reach);
        Entity best = null;
        double nearest = reach;
        for (Entity e : ship.m_20197_()) {
            // the living only (a blow at an item lying aboard would be refused by the server)
            if (e == player || !(e instanceof net.minecraft.world.entity.LivingEntity) || !e.m_6084_() || e.m_5833_()) {
                continue;
            }
            AABB box = e.m_20191_();
            double d;
            if (box.m_82390_(eye)) {
                d = 0.0;
            } else {
                java.util.Optional<net.minecraft.world.phys.Vec3> at = box.m_82371_(eye, end);
                if (at.isEmpty()) {
                    continue;
                }
                d = at.get().m_82554_(eye);
            }
            if (d < nearest) {
                best = e;
                nearest = d;
            }
        }
        if (best == null) {
            return null;
        }
        net.minecraft.world.phys.HitResult game = mc.f_91077_;
        if (game != null && game.m_6662_() != net.minecraft.world.phys.HitResult.Type.MISS && game.m_82450_().m_82554_(eye) < nearest) {
            return null; // the world, or someone not aboard, is nearer: the game's own
        }
        Target t = target(mc, player);
        if (t != null && t.hit()[3] < nearest) {
            return null; // a block of hers is in the way
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------------------------ breaking

    /** The ship and cell one is breaking (-1: none), how far (0 to 1), the ticks to wait before the next (the game's own five). */
    static int breakShip = -1;
    static int breakCell = -1;
    static float breakDone;
    static int breakDelay;

    /**
     * Each tick: while the attack key is held on a block of hers, it breaks as the game's own blocks do (ship/ShipEdit.perTick: her
     * rider stands on her, not on the world), the arm swinging, its cracks drawn; done, the server is told; let go or looking away, it
     * is left off. In creative a held key breaks one block every five ticks.
     */
    static void breakTick(Minecraft mc, LocalPlayer player) {
        if (breakDelay > 0) {
            breakDelay--;
        }
        boolean held = mc.f_91080_ == null && mc.f_91066_.f_92096_.m_90857_();
        Target t = held ? target(mc, player) : null;
        boolean same = t != null && breakShip == t.ship().m_19879_() && breakCell == t.cell();
        if (breakShip >= 0 && !same) {
            if (mc.f_91073_.m_6815_(breakShip) instanceof ShipEntity was) {
                was.cracks.remove(breakCell);
                PieceNetwork.toServer(new C2SShip(C2SShip.ABORT, was.m_19879_(), breakCell, 0, 0, 0));
            }
            breakShip = -1;
        }
        if (t == null || t.cell() == t.ship().helmCell || breakDelay > 0) {
            return;
        }
        ShipEntity ship = t.ship();
        if (player.m_7500_()) {
            PieceNetwork.toServer(new C2SShip(C2SShip.BREAK, ship.m_19879_(), t.cell(), 0, 0, 0));
            breakDelay = 5;
            return;
        }
        if (breakShip < 0) {
            breakShip = ship.m_19879_();
            breakCell = t.cell();
            breakDone = 0.0F;
            PieceNetwork.toServer(new C2SShip(C2SShip.START_BREAK, ship.m_19879_(), t.cell(), 0, 0, 0));
        }
        BlockState state = ship.state(breakCell);
        breakDone += com.hexhaki.piece.ship.ShipEdit.perTick(player, state, mc.f_91073_, ship.cellBlock(breakCell));
        player.m_6674_(net.minecraft.world.InteractionHand.MAIN_HAND); // seen by everyone (the game's own swing sends it)
        if (breakDone >= 1.0F) {
            PieceNetwork.toServer(new C2SShip(C2SShip.BREAK, ship.m_19879_(), breakCell, 0, 0, 0));
            ship.cracks.remove(breakCell);
            breakShip = -1;
            breakDelay = 5;
        } else {
            ship.cracks.put(breakCell, Math.min(9, (int) (breakDone * 10.0F)));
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
