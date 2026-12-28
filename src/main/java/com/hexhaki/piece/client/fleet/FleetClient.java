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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.DeckState;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetPlayback;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.network.C2SFleet;
import com.hexhaki.piece.network.C2SFleetMove;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFleet;
import com.hexhaki.piece.network.S2CFleetPlace;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.9.5: the fleet on the client. Each ship is played from what the server said of her (network/S2CFleet, fleet/FleetPlayback) at the
 * tick's start, and everyone aboard goes with her: this client's player carried by her (her place on the deck kept), the others put
 * where the server says they stand in her frame, so no one slides on her planks however she moves. Her player's own place on the ship
 * goes to the server every tick in her frame (network/C2SFleetMove). Right-click at a station takes it, attack at a gun fires it,
 * jump at the helm lets go or weighs the anchor (network/C2SFleet); nothing reaches the world through her hull.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FleetClient {
    /** How far a station may be taken from (blocks, the eyes to its middle) and how big it is to the eye. */
    static final double STATION_REACH = 4.0;
    static final double STATION_RADIUS = 0.8;
    /** A bed's size to the eye (blocks about its middle). */
    static final double BED_RADIUS = 0.75;
    /** How far to either side of its middle, along it, a bed is looked at as well (blocks). */
    static final double BED_PART = 0.6;
    /** 5.1.9: how near a seat's middle the look must pass (blocks): a sitter's width. */
    static final double SEAT_RADIUS = 0.45;
    /** How long a place waits for its ship (ticks), the player held still meanwhile. */
    static final int PLACE_WAIT = 200;
    /** Ticks someone placed by a ship stays hers after she last named them. */
    static final int PLACED_KEEP = 4;

    /** Who the ships placed (other players, creatures aboard), with where they were a tick ago. */
    private static final List<Entity> PLACED = new ArrayList<>();
    private static S2CFleetPlace pending;
    private static int pendingAge;
    private static double heldX;
    private static double heldY;
    private static double heldZ;
    private static boolean heldGravity;
    /** The ship this client's player last told the server she stands on (-1 none). */
    private static int told = -1;
    /** The turn (degrees) this client's player was carried by this tick. */
    private static float carriedTurn;
    private static boolean wasJumping;
    private static int hintAge;

    private FleetClient() {
    }

    // ---------------------------------------------------------------------------------------------------------- messages

    public static void state(S2CFleet message) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return;
        }
        FleetShip ship = Decks.ship(mc.f_91073_, message.ship());
        if (ship != null) {
            ship.playback.add(message.state());
        }
    }

    public static void place(S2CFleetPlace message) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null) {
            return;
        }
        if (S2CFleetPlace.NONE.equals(message.ship())) {
            if (pending != null) {
                p.m_20242_(heldGravity); // 5.4.9: the wait let go (the server is taking them back)
                pending = null;
            }
            return;
        }
        if (pending == null) {
            heldX = p.m_20185_();
            heldY = p.m_20186_();
            heldZ = p.m_20189_();
            heldGravity = p.m_20068_();
        }
        pending = message;
        pendingAge = 0;
    }

    // ---------------------------------------------------------------------------------------------------------- ticking

    @SubscribeEvent
    public static void clientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        ClientLevel level = mc.f_91073_;
        if (level == null) {
            PLACED.clear();
            SailingSound.clear();
            ShipTextures.sweep(id -> false); // 5.0.5: every painted ship's texture let go
            ChartTextures.sweep(id -> false); // 5.2.1: and every chart
            pending = null;
            told = -1;
            return;
        }
        if (event.phase == TickEvent.Phase.START) {
            start(mc, level);
        } else {
            end(mc, level);
        }
    }

    /** The tick's start: the ships sail on, and everyone aboard with them. */
    static void start(Minecraft mc, ClientLevel level) {
        List<FleetShip> ships = Decks.ships(level);
        for (FleetShip ship : ships) {
            ship.clientTick();
        }
        if (!mc.m_91104_()) {
            SailingSound.tick(ships); // 5.0.2: her way through the sea, swelling in as she gathers way
        }
        if (level.m_46467_() % 100 == 0) {
            ShipTextures.sweep(id -> level.m_6815_(id) instanceof FleetShip s && s.m_6084_()); // 5.0.5: a gone ship's paint let go
            ChartTextures.sweep(id -> level.m_6815_(id) instanceof FleetShip s && s.m_6084_()); // 5.2.1: and her chart
        }
        LocalPlayer p = mc.f_91074_;
        carriedTurn = 0.0F;
        if (p != null) {
            DeckState st = Decks.state(p);
            st.carried = false;
            if (pending != null) {
                placePending(p, level);
            } else if (st.bedShip >= 0 && (p.m_5803_() || !st.bedAsleep)) {
                // asleep in her bed (or told so and Minecraft's word that she sleeps not here yet): held in it as she sails
                st.bedAsleep |= p.m_5803_();
                if (com.hexhaki.piece.client.RestClient.rests(p) && !com.hexhaki.piece.client.cosy.CosyFx.holds() && Decks.ship(level, st.bedShip) != null) {
                    carriedTurn = (float) com.hexhaki.piece.fleet.Frame.turnDegrees(Decks.ship(level, st.bedShip).before, Decks.ship(level, st.bedShip).frame);
                    p.m_146922_(p.m_146908_() + carriedTurn);
                }
                inBed(p, st, level);
            } else if (p.m_20202_() instanceof FleetShip ship) {
                carryTurn(p, ship);
            } else if (st.aboard >= 0) {
                FleetShip ship = Decks.ship(level, st.aboard);
                if (ship != null && ship.solid()) {
                    carryLocal(p, st, ship);
                    settleLocal(p, ship); // 5.8.2: her planks changed under them this tick: set clear on them
                }
            }
            if (!p.m_20159_() && !p.m_5833_() && !p.m_5803_()) {
                shoveLocal(p, st, ships); // 5.8.3: out of the side of a ship they are not aboard that has sailed into them
            }
        }
        BoardingClient.tick(p, level, p != null && Decks.state(p).carried); // 5.8.0: a boarding hook's pull, the ships sailed and carried
        // the others aboard: where their ships say they are
        for (Entity e : PLACED) {
            Decks.state(e).placedAge++;
        }
        float[] now = new float[7];
        float[] was = new float[7];
        double[] a = new double[3];
        double[] b = new double[3];
        for (FleetShip ship : ships) {
            if (!ship.ready() || !ship.playback.known() || Double.isNaN(ship.playback.clock)) {
                continue;
            }
            double t = ship.playback.clock;
            for (FleetPlayback.Rider r : ship.playback.riders(t)) {
                if (p != null && r.id() == p.m_19879_()) {
                    continue;
                }
                Entity e = level.m_6815_(r.id());
                if (e == null || e.m_20159_() || e instanceof FleetShip || !ship.playback.rider(r.id(), t, now)) {
                    continue;
                }
                if (!ship.playback.rider(r.id(), t - 1.0, was)) {
                    System.arraycopy(now, 0, was, 0, 7);
                }
                placeOther(e, ship, now, was, a, b);
            }
        }
        PLACED.removeIf(e -> {
            DeckState st = Decks.state(e);
            if (e.m_213877_() || st.placedAge > PLACED_KEEP) {
                st.placedBy = -1;
                return true;
            }
            return false;
        });
    }

    /** Someone else aboard put on her deck: carried from a tick ago, eased to now within this tick (their drawing starts a tick ago). */
    static void placeOther(Entity e, FleetShip ship, float[] now, float[] was, double[] a, double[] b) {
        DeckState st = Decks.state(e);
        float shipYaw = ship.yawDegrees();
        float shipYawBefore = (float) Math.toDegrees(ship.before.yaw);
        ship.before.toWorld(was[0], was[1], was[2], a);
        st.carriedFromX = a[0];
        st.carriedFromY = a[1];
        st.carriedFromZ = a[2];
        st.carriedFromYaw = was[3] + shipYawBefore;
        st.carriedFromHead = was[4] + shipYawBefore;
        st.carried = true;
        ship.frame.toWorld(was[0], was[1], was[2], b);
        e.m_6034_(b[0], b[1], b[2]);
        ship.frame.toWorld(now[0], now[1], now[2], b);
        if (st.placedBy != ship.m_19879_()) {
            st.placedBy = ship.m_19879_();
            PLACED.add(e);
        }
        st.placedAge = 0;
        float turn = shipYaw - shipYawBefore;
        st.carriedTurn = turn;
        float yaw = now[3] + shipYaw;
        float head = now[4] + shipYaw;
        int bed = e instanceof LivingEntity sleeper && sleeper.m_5803_()
            ? com.hexhaki.piece.fleet.Beds.nearest(ship.type, now[0], now[1], now[2], 0.6) : -1;
        if (bed >= 0) {
            // asleep in one of her beds: lying along it as she turns (fleet/Beds)
            ShipType.Point point = ship.type.beds().get(bed);
            yaw = com.hexhaki.piece.fleet.Beds.bodyYaw(shipYaw, point);
            head = yaw;
            float lying = com.hexhaki.piece.fleet.Beds.bodyYaw(shipYawBefore, point);
            st.carriedFromYaw = lying;
            st.carriedFromHead = lying;
            st.carriedTurn = lying - yaw + turn;
        }
        st.letLerp = true;
        try {
            e.m_6453_(b[0], b[1], b[2], yaw, now[6], 1, false);
            if (e instanceof LivingEntity living) {
                living.m_6541_(head, 1);
                living.f_20883_ = bed >= 0 ? yaw : living.f_20883_ + turn;
            }
        } finally {
            st.letLerp = false;
        }
    }

    /**
     * 5.0.1: this client's player asleep in a ship's bed: kept lying in it as the ship sails and turns (from where she lay a tick ago),
     * not where Minecraft's own lying down put her (a block's middle: no bed block under her).
     */
    /** 5.1.4: the longest this client waits for Minecraft's word that its player sleeps, once told her bed (ticks). */
    static final int BED_WAIT = 40;
    /** 5.2.4: a place told this near her bed's (blocks, each way) is her bed's. */
    static final double BED_SAME = 0.35;
    /** 5.2.4: asleep aboard with no bed held this many ticks, the nearest bed (within BED_FIND blocks of her bed's lying place) taken again. */
    static final int BED_LOST = 8;
    static final double BED_FIND = 1.6;

    static void inBed(LocalPlayer p, DeckState st, ClientLevel level) {
        FleetShip ship = Decks.ship(level, st.bedShip);
        if (ship == null || !ship.solid() || st.bedIndex < 0 || st.bedIndex >= ship.type.beds().size()) {
            return;
        }
        ShipType.Point bed = ship.type.beds().get(st.bedIndex);
        double[] w = new double[3];
        ship.before.toWorld(st.bedX, st.bedY, st.bedZ, w);
        p.f_19854_ = w[0];
        p.f_19855_ = w[1];
        p.f_19856_ = w[2];
        p.f_19790_ = w[0];
        p.f_19791_ = w[1];
        p.f_19792_ = w[2];
        ship.frame.toWorld(st.bedX, st.bedY, st.bedZ, w);
        p.m_6034_(w[0], w[1], w[2]);
        p.m_20334_(0.0, 0.0, 0.0);
        float was = com.hexhaki.piece.fleet.Beds.bodyYaw(Math.toDegrees(ship.before.yaw), bed);
        float yaw = com.hexhaki.piece.fleet.Beds.bodyYaw(ship.yawDegrees(), bed);
        if (!com.hexhaki.piece.client.RestClient.rests(p)) {
            p.m_146922_(yaw);
            p.f_19859_ = was;
        }
        p.m_5616_(yaw);
        p.f_20883_ = yaw;
        p.f_20884_ = was;
        p.f_20886_ = was;
    }

    /** 5.2.4: this client's player asleep aboard with no bed held: put in the bed of a ship of hers nearest (its lying place), if one is near. */
    static void retake(LocalPlayer p, DeckState st, ClientLevel level) {
        double[] l = new double[3];
        double[] at = new double[3];
        for (FleetShip ship : Decks.ships(level)) {
            if (!ship.solid() || !ship.near(p.m_20191_(), 2.0)) {
                continue;
            }
            ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), l);
            int bed = com.hexhaki.piece.fleet.Beds.nearest(ship.type, l[0], l[1], l[2], BED_FIND);
            if (bed < 0) {
                continue;
            }
            com.hexhaki.piece.fleet.Beds.lie(ship.type.beds().get(bed), at);
            st.bedShip = ship.m_19879_();
            st.bedIndex = bed;
            st.bedAsleep = true;
            st.bedWait = 0;
            st.bedLost = 0;
            st.bedX = at[0];
            st.bedY = at[1];
            st.bedZ = at[2];
            inBed(p, st, level);
            return;
        }
    }

    /** This client's player at a station: turned with the ship (her place there is the station's, Minecraft's own riding). */
    static void carryTurn(LocalPlayer p, FleetShip ship) {
        float turn = (float) Frame.turnDegrees(ship.before, ship.frame);
        if (turn == 0.0F) {
            return;
        }
        p.m_146922_(p.m_146908_() + turn);
        p.m_5616_(p.m_6080_() + turn);
        p.f_20883_ += turn;
        carriedTurn = turn;
    }

    /** This client's player on a ship's deck: carried with her (her place in the ship's frame kept, turned with her). */
    static void carryLocal(LocalPlayer p, DeckState st, FleetShip ship) {
        if (ship.before.x == ship.frame.x && ship.before.z == ship.frame.z && ship.before.yaw == ship.frame.yaw
            && ship.before.y == ship.frame.y) {
            return;
        }
        double[] s = new double[3];
        double[] w = new double[3];
        st.carriedFromX = p.m_20185_();
        st.carriedFromY = p.m_20186_();
        st.carriedFromZ = p.m_20189_();
        Frame.carry(ship.before, ship.frame, p.m_20185_(), p.m_20186_(), p.m_20189_(), s, w);
        p.m_6034_(w[0], w[1], w[2]);
        float turn = (float) Frame.turnDegrees(ship.before, ship.frame);
        if (turn != 0.0F) {
            p.m_146922_(p.m_146908_() + turn);
            p.m_5616_(p.m_6080_() + turn);
            p.f_20883_ += turn;
            Vec3 v = p.m_20184_();
            ship.before.vecToLocal(v.f_82479_, v.f_82480_, v.f_82481_, s);
            ship.frame.vecToWorld(s[0], s[1], s[2], w);
            p.m_20334_(w[0], w[1], w[2]);
        }
        carriedTurn = turn;
        st.carried = true;
    }

    /** A place the server gave this client's player on a ship: done once the ship is here and played, held still till then. */
    /**
     * 5.8.2, THE FLEET: her planks changed under this client's player this tick (her outfit as the server sent it refitted her: her hull
     * to another shape, a fitting set or taken off): where they stand in the way of it (fleet/Refit.inTheWay: inside her new planks, where
     * her collision lifts no one out and lets one leave through them freely, her hold's floor risen into their feet so they fell through
     * it; or her deck gone from under them), they are set clear on her new planks (Refit.place), here, the tick their game first has
     * them; FleetClient.playerTick tells the server their new place on her, and it takes their word (FleetServer.said).
     */
    /**
     * 5.8.3: the player pushed out of the solids of every ship they are not aboard that her move this tick has run into them (pressed
     * against her tall side as she turns, at another ship's rail as she sweeps in, on a dock as she comes alongside, swimming at her
     * bow): fleet/Decks.shove, as her server tick does for mobs. Never left inside her side, so never walking on through it.
     */
    static void shoveLocal(LocalPlayer p, DeckState st, List<FleetShip> ships) {
        for (FleetShip ship : ships) {
            if (ship.m_19879_() != st.aboard && ship.ready()) {
                Decks.shove(p, ship);
            }
        }
    }

    static void settleLocal(LocalPlayer p, FleetShip ship) {
        if (ship.typeBefore == null || ship.typeBefore == ship.type) {
            return;
        }
        double[] l = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), l);
        com.hexhaki.piece.fleet.DeckSolver solver = new com.hexhaki.piece.fleet.DeckSolver();
        double half = p.m_20205_() * 0.5;
        if (!com.hexhaki.piece.fleet.Refit.inTheWay(solver, ship.typeBefore, ship.type, l[0], l[1], l[2], half, p.m_20206_())) {
            return;
        }
        double[] to = new double[3];
        com.hexhaki.piece.fleet.Refit.place(solver, ship.type, l[0], l[1], l[2], half, p.m_20206_(), to);
        double[] w = new double[3];
        ship.frame.toWorld(to[0], to[1], to[2], w);
        p.m_6034_(w[0], w[1], w[2]);
        p.f_19854_ = w[0];
        p.f_19855_ = w[1];
        p.f_19856_ = w[2];
        p.f_19790_ = w[0];
        p.f_19791_ = w[1];
        p.f_19792_ = w[2];
        p.m_20334_(0.0, 0.0, 0.0);
        p.f_19789_ = 0.0F;
    }

    static void placePending(LocalPlayer p, ClientLevel level) {
        FleetShip ship = Decks.ship(level, pending.ship());
        pendingAge++;
        if (ship != null && ship.ready() && ship.playback.known() && !p.m_20159_()) {
            double[] w = new double[3];
            double[] at = {pending.x(), pending.y(), pending.z()};
            boolean bed = pending.bed() || Decks.state(p).bedShip == ship.m_19879_() && p.m_5803_();
            com.hexhaki.piece.fleet.DeckSolver solver = new com.hexhaki.piece.fleet.DeckSolver();
            double half = p.m_20205_() * 0.5;
            if (!bed && com.hexhaki.piece.fleet.Refit.unsafe(solver, ship.type, at[0], at[1], at[2], half, p.m_20206_())) {
                // 5.8.2: a place kept from before (a logout) her planks have since taken (a crate set there, a fitting, her hull reshaped)
                // or her deck no longer under: set clear on her as she is now
                com.hexhaki.piece.fleet.Refit.place(solver, ship.type, at[0], at[1], at[2], half, p.m_20206_(), at);
            }
            ship.frame.toWorld(at[0], at[1], at[2], w);
            p.m_6034_(w[0], w[1], w[2]);
            p.f_19854_ = w[0];
            p.f_19855_ = w[1];
            p.f_19856_ = w[2];
            p.f_19790_ = w[0];
            p.f_19791_ = w[1];
            p.f_19792_ = w[2];
            float yaw = pending.yaw() + ship.yawDegrees();
            p.m_146922_(yaw);
            p.f_19859_ = yaw;
            p.m_5616_(yaw);
            p.f_20883_ = yaw;
            p.m_20334_(0.0, 0.0, 0.0);
            p.f_19789_ = 0.0F;
            p.m_20242_(heldGravity);
            DeckState st = Decks.state(p);
            st.aboard = ship.m_19879_();
            boolean atBed = st.bedShip == ship.m_19879_() && p.m_5803_() && Math.abs(pending.x() - st.bedX) < BED_SAME
                && Math.abs(pending.y() - st.bedY) < BED_SAME && Math.abs(pending.z() - st.bedZ) < BED_SAME;
            if (pending.bed() || atBed) {
                // (5.2.4: a place told while she sleeps, at her bed, is her bed: she is kept lying in it)
                st.bedShip = ship.m_19879_();
                st.bedAsleep = p.m_5803_();
                st.bedWait = 0;
                st.bedIndex = com.hexhaki.piece.fleet.Beds.nearest(ship.type, pending.x(), pending.y(), pending.z(), 0.6);
                st.bedX = pending.x();
                st.bedY = pending.y();
                st.bedZ = pending.z();
                if (st.bedIndex < 0) {
                    st.bedShip = -1;
                }
            } else {
                st.bedShip = -1;
            }
            pending = null;
            return;
        }
        if (pendingAge > PLACE_WAIT) {
            p.m_20242_(heldGravity);
            pending = null;
            return;
        }
        // held where she was till her ship is here
        p.m_20242_(true);
        p.m_6034_(heldX, heldY, heldZ);
        p.m_20334_(0.0, 0.0, 0.0);
        p.f_19789_ = 0.0F;
    }

    /** The tick's end: those placed this tick drawn from where they were a tick ago on their ship (not where she left them). */
    static void end(Minecraft mc, ClientLevel level) {
        for (Entity e : PLACED) {
            DeckState st = Decks.state(e);
            if (!st.carried) {
                continue;
            }
            st.carried = false;
            uncarry(e, st);
            e.f_19859_ = st.carriedFromYaw;
            if (e instanceof LivingEntity living) {
                // its body is its own client's (turned with her at the tick's start): drawn from before that turn
                living.f_20884_ -= st.carriedTurn;
                living.f_20886_ = st.carriedFromHead;
            }
        }
        LocalPlayer p = mc.f_91074_;
        if (p == null) {
            return;
        }
        // the helm's anchor: jump pressed
        boolean jumping = mc.f_91066_.f_92089_.m_90857_();
        if (jumping && !wasJumping && p.m_20202_() instanceof FleetShip ship && ship.stationOf(p) == 0) {
            PieceNetwork.toServer(new C2SFleet(C2SFleet.ANCHOR, ship.m_19879_(), 0));
        }
        wasJumping = jumping;
        hint(mc, p, level);
    }

    /**
     * One's own view asleep in a ship's bed, held steady as she moves, as from Minecraft's own beds: level, toward one's feet along
     * the bed, turning with her. Minecraft turns a sleeper's view by the bed block's facing; with none under her (Forge's UP) it
     * looked one fixed way of the world whatever her heading, through her side as she swung. Her body's yaw lies along the bed
     * (fleet/Beds.bodyYaw, 90 less the head's yaw): the feet are the head's yaw turned half round.
     */
    @SubscribeEvent
    public static void bedView(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        if (p == null || mc.m_91288_() != p || !p.m_5803_() || Decks.state(p).bedShip < 0 || com.hexhaki.piece.client.RestClient.rests(p)
            || mc.f_91066_.m_92176_() != net.minecraft.client.CameraType.FIRST_PERSON) {
            return;
        }
        double partial = event.getPartialTick();
        float was = p.f_20884_;
        float body = was + (float) (partial * wrap(p.f_20883_ - was));
        event.setYaw(-90.0F - body);
        event.setPitch(0.0F);
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        return d >= 180.0F ? d - 360.0F : d < -180.0F ? d + 360.0F : d;
    }

    /** Where an entity is drawn from this tick: where it was before its ship carried it. */
    static void uncarry(Entity e, DeckState st) {
        e.f_19854_ = st.carriedFromX;
        e.f_19855_ = st.carriedFromY;
        e.f_19856_ = st.carriedFromZ;
        e.f_19790_ = st.carriedFromX;
        e.f_19791_ = st.carriedFromY;
        e.f_19792_ = st.carriedFromZ;
    }

    /** This client's player, her tick done (before Minecraft sends her move): drawn from before her carry; her place told. */
    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        Minecraft mc = Minecraft.m_91087_();
        if (event.phase != TickEvent.Phase.END || event.player != mc.f_91074_ || mc.f_91073_ == null) {
            return;
        }
        LocalPlayer p = mc.f_91074_;
        DeckState st = Decks.state(p);
        if (st.carried) {
            st.carried = false;
            uncarry(p, st);
            p.f_19859_ -= carriedTurn;
            p.f_20884_ -= carriedTurn;
            p.f_20886_ -= carriedTurn;
        } else if (carriedTurn != 0.0F && st.bedShip >= 0 && p.m_5803_()) {
            p.f_19859_ -= carriedTurn;
        } else if (carriedTurn != 0.0F && p.m_20159_()) {
            p.f_19859_ -= carriedTurn;
            p.f_20884_ -= carriedTurn;
            p.f_20886_ -= carriedTurn;
        }
        carriedTurn = 0.0F;
        if (pending != null) {
            return;
        }
        if (st.bedShip >= 0 && p.m_5803_()) {
            // (at rest the look is their own, turned with her: drawn from before her turn, as on her deck)
            // held in her bed again once Minecraft's own tick is done, so the sleeper lies still as she moves. Held only at the tick's
            // start, her tick then took her old place as where she was (its setOldPosAndRot), let her fall 0.08 onto the mattress and
            // turned her body toward that move: drawn sinking and snapping back twenty times a second, in steps while her ship glides.
            // Now from where her bed was a tick ago to where it is, as her ship herself is drawn, still and lying along it.
            inBed(p, st, mc.f_91073_);
        }
        if (st.bedShip >= 0 && !p.m_5803_() && (st.bedAsleep || ++st.bedWait > BED_WAIT)) {
            st.bedShip = -1; // awake (or never fell asleep)
        }
        if (st.bedShip < 0 && p.m_5803_() && !p.m_20159_()) {
            // asleep on top of her bed, never beside it on the floor: asleep aboard with no bed of hers held, Minecraft's own lying
            // down leaves her at a block's middle beside it: the bed nearest taken again (a few ticks first: waking, her place on her
            // feet is told before Minecraft's word that she is up)
            if (++st.bedLost >= BED_LOST) {
                retake(p, st, mc.f_91073_);
            }
        } else {
            st.bedLost = 0;
        }
        FleetShip ship = p.m_20159_() || p.m_5833_() ? null : Decks.aboard(p);
        if (ship == null && !p.m_20159_() && !p.m_5833_()) {
            ship = BoardingClient.hanging(p, mc.f_91073_); // 5.8.0: on a boarding hook's rope near her: on her word, carried with her
        }
        st.aboard = ship == null ? -1 : ship.m_19879_();
        if (ship == null) {
            if (told >= 0) {
                PieceNetwork.toServer(new C2SFleetMove(-1, 0.0, 0.0, 0.0, 0.0F));
                told = -1;
            }
            return;
        }
        double[] l = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), l);
        PieceNetwork.toServer(new C2SFleetMove(ship.m_19879_(), l[0], l[1], l[2], p.m_146908_() - ship.yawDegrees()));
        told = ship.m_19879_();
    }

    // ---------------------------------------------------------------------------------------------------------- stations

    /**
     * The station this client's player looks at, within reach: its helm wheel or gun (their bones' pivots), or the spot where its
     * hand stands, each a ball to the eye: {ship id, station}, or null.
     */
    static int[] lookedStation(LocalPlayer p, ClientLevel level) {
        return lookedStation(p, level, false);
    }

    /** 5.1.8: the gun (manned or not) of a ship this client's player looks at, within reach: {ship id, station}, or null. */
    static int[] lookedGun(LocalPlayer p, ClientLevel level) {
        return lookedStation(p, level, true);
    }

    /** 5.1.8: whether this client's player holds cannonballs (either hand). */
    static boolean holdsCannonballs(LocalPlayer p) {
        net.minecraft.world.item.Item ball = com.hexhaki.piece.PieceItems.CANNONBALL.get();
        return p.m_21205_().m_41720_() == ball || p.m_21206_().m_41720_() == ball;
    }

    /** Whether this client's player holds an ancient cannon (the main hand). */
    static boolean holdsAncient(LocalPlayer p) {
        return p.m_21205_().m_41720_() instanceof com.hexhaki.piece.ancient.AncientCannonItem;
    }

    /** The free station looked at ({@code guns}: any gun, manned or not, and never the helm). */
    static int[] lookedStation(LocalPlayer p, ClientLevel level, boolean guns) {
        Vec3 eye = p.m_146892_();
        Vec3 look = p.m_20154_();
        double[] best = {STATION_REACH};
        int[] found = null;
        double[] w = new double[3];
        for (FleetShip ship : Decks.ships(level)) {
            if (!ship.solid() || !ship.near(p.m_20191_(), STATION_REACH)) {
                continue;
            }
            int last = guns ? Math.min(ship.stations() - 1, ship.type.guns.size()) : ship.stations() - 1;
            for (int i = guns ? 1 : 0; i <= last; i++) {
                if (!guns && ship.stationRider[i] >= 0 && !(ship.isGun(i) && !ship.natural
                    && level.m_6815_(ship.stationRider[i]) instanceof net.minecraft.world.entity.Mob)) { // (one of her own people makes room)
                    continue;
                }
                com.hexhaki.piece.fleet.Seats.Seat seat = ship.seat(i);
                if (seat != null && seat.socket() != null) {
                    continue; // 5.1.9: a piece's seat is sat on through the piece (client/fleet/FurnitureAim)
                }
                boolean hit = false;
                if (seat != null) {
                    // 5.1.9: her own seat (a thwart, a locker seat, a sea chest): a ball on its middle
                    ship.frame.toWorld(seat.x(), seat.y() + 0.15, seat.z(), w);
                    if (ball(eye, look, w, SEAT_RADIUS, best)) {
                        found = new int[] {ship.m_19879_(), i};
                    }
                    continue;
                }
                ShipType.Point point = ship.stationPoint(i);
                double[] bone = ship.type.pivots.get(i == 0 ? "helm" : ship.type.guns.get(i - 1).pitchBone());
                if (bone != null) {
                    ship.frame.toWorld(bone[0], bone[1], bone[2], w);
                    hit = ball(eye, look, w, STATION_RADIUS, best);
                }
                if (point != null) {
                    ship.frame.toWorld(point.x(), point.y() + 1.0, point.z(), w);
                    hit |= ball(eye, look, w, STATION_RADIUS, best);
                }
                if (hit) {
                    found = new int[] {ship.m_19879_(), i};
                }
            }
        }
        return found;
    }

    /** Whether the look meets a ball nearer than the nearest yet (best[0], then set to it). */
    static boolean ball(Vec3 eye, Vec3 look, double[] c, double radius, double[] best) {
        double ox = c[0] - eye.f_82479_;
        double oy = c[1] - eye.f_82480_;
        double oz = c[2] - eye.f_82481_;
        double along = ox * look.f_82479_ + oy * look.f_82480_ + oz * look.f_82481_;
        if (along <= 0.0 || along > best[0]) {
            return false;
        }
        double cx = ox - look.f_82479_ * along;
        double cy = oy - look.f_82480_ * along;
        double cz = oz - look.f_82481_ * along;
        if (cx * cx + cy * cy + cz * cz > radius * radius) {
            return false;
        }
        best[0] = along;
        return true;
    }

    /** 5.0.1: the bed of a ship this client's player looks at, within reach: {ship id, bed}, or null. */
    static int[] lookedBed(LocalPlayer p, ClientLevel level) {
        Vec3 eye = p.m_146892_();
        Vec3 look = p.m_20154_();
        double[] best = {STATION_REACH};
        int[] found = null;
        double[] w = new double[3];
        for (FleetShip ship : Decks.ships(level)) {
            if (!ship.solid() || !ship.near(p.m_20191_(), STATION_REACH)) {
                continue;
            }
            java.util.List<ShipType.Point> beds = ship.type.beds();
            for (int i = 0; i < beds.size(); i++) {
                ShipType.Point bed = beds.get(i);
                double f = Math.toRadians(com.hexhaki.piece.fleet.Beds.facing(bed));
                for (int part = -1; part <= 1; part++) { // from the pillow to the foot of it
                    ship.frame.toWorld(bed.x() + Math.sin(f) * BED_PART * part, bed.y(), bed.z() - Math.cos(f) * BED_PART * part, w);
                    if (ball(eye, look, w, BED_RADIUS, best)) {
                        found = new int[] {ship.m_19879_(), i};
                    }
                }
            }
        }
        return found;
    }

    /** 5.0.4: how near a chest's middle the look must pass (blocks). */
    static final double CHEST_RADIUS = 0.7;

    /** 5.0.4: the installed cargo chest of a ship this client's player looks at, within reach: {ship id, slot index}, or null. */
    static int[] lookedChest(LocalPlayer p, ClientLevel level) {
        Vec3 eye = p.m_146892_();
        Vec3 look = p.m_20154_();
        double[] best = {STATION_REACH};
        int[] found = null;
        double[] w = new double[3];
        for (FleetShip ship : Decks.ships(level)) {
            if (!ship.solid() || !ship.near(p.m_20191_(), STATION_REACH)) {
                continue;
            }
            java.util.List<ShipType.Slot> slots = ship.type.bare.slots;
            for (int i = 0; i < slots.size(); i++) {
                ShipType.Slot slot = slots.get(i);
                if (!slot.kind().startsWith("cargo") || !ship.type.installed.contains(slot.socket())) {
                    continue;
                }
                double x = slot.anchor()[0];
                double y = slot.anchor()[1];
                double z = slot.anchor()[2];
                if (!slot.solids().isEmpty()) {
                    com.hexhaki.piece.fleet.Prism c = slot.solids().get(0);
                    x = c.cx;
                    y = (c.minY + c.maxY) * 0.5;
                    z = c.cz;
                }
                ship.frame.toWorld(x, y, z, w);
                if (ball(eye, look, w, CHEST_RADIUS, best)) {
                    found = new int[] {ship.m_19879_(), i};
                }
            }
        }
        return found;
    }

    /** Looking at a free station: what it is and how to take it, over the hotbar. */
    static void hint(Minecraft mc, LocalPlayer p, ClientLevel level) {
        if (++hintAge < 5) {
            return;
        }
        hintAge = 0;
        if (p.m_20159_() || Decks.ships(level).isEmpty() || FurnitureAim.aiming()) {
            return; // 5.1.6: her furniture tells its own (client/fleet/FurnitureAim)
        }
        int[] gun = holdsCannonballs(p) ? lookedGun(p, level) : null;
        if (gun != null) {
            if (!seaOwn(level, gun)) {
            }
            return;
        }
        int[] looked = lookedStation(p, level);
        if (looked != null) {
            FleetShip at = Decks.ship(level, looked[0]);
            boolean seat = at != null && at.isSeat(looked[1]);
            if (seaOwn(level, looked) && !seat) {
                return; // 5.3.8: the sea's own ship's helm and guns are never a player's (server/SeaShipsServer)
            }
            String what = looked[1] == 0 ? "[Right-click] Take the helm" : seat ? "[Right-click] Sit down" : "[Right-click] Man the gun";
            return;
        }
        int[] chest = lookedChest(p, level);
        int[] bed = chest == null && !p.m_5803_() ? lookedBed(p, level) : null;
        if (chest != null && !seaOwn(level, chest)) {
        } else if (bed != null && !seaOwn(level, bed)) {
        }
    }

    /** 5.3.8: whether the ship of a looked-at place ({ship id, index}) is one of the sea's own (FleetShip.natural): no player's. */
    static boolean seaOwn(ClientLevel level, int[] looked) {
        FleetShip at = Decks.ship(level, looked[0]);
        return at != null && at.natural;
    }

    /**
     * 5.1.9: who is drawn now, for FleetShip.shouldRiderSit (Minecraft asks the vehicle, not of which rider): a sitter is drawn sitting,
     * the helmsman and the gunners standing.
     */
    @SubscribeEvent
    public static void drawing(net.minecraftforge.client.event.RenderLivingEvent.Pre<?, ?> event) {
        FleetShip.drawn = event.getEntity().m_19879_();
    }

    @SubscribeEvent
    public static void drawnDone(net.minecraftforge.client.event.RenderLivingEvent.Post<?, ?> event) {
        FleetShip.drawn = -1;
    }

    /** Right-click at a station takes it; attack at a gun fires it; nothing reaches the world through a ship's hull. */
    @SubscribeEvent
    public static void interact(InputEvent.InteractionKeyMappingTriggered event) {
        Minecraft mc = Minecraft.m_91087_();
        LocalPlayer p = mc.f_91074_;
        ClientLevel level = mc.f_91073_;
        if (p == null || level == null || Decks.ships(level).isEmpty()) {
            return;
        }
        if (GunHand.use(event)) {
            return; // 1.8.8: a gun set on her deck, or taken up from it
        }
        if (KitAim.use(event)) {
            return; // 5.1.1: a kit fitted into the slot it points at
        }
        if (FurnitureAim.use(event)) {
            return; // 5.1.6: her furniture set, used or taken up
        }
        if (p.m_20202_() instanceof FleetShip ship && !ship.isSeat(ship.stationOf(p))) {
            // (5.1.9: a sitter's hands are free: they eat, drink and use what they hold, as in a boat)
            int station = ship.stationOf(p);
            if (event.isAttack()) {
                if (ship.isGun(station)) {
                    PieceNetwork.toServer(new C2SFleet(C2SFleet.FIRE, ship.m_19879_(), station));
                }
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
            if (event.isUseItem() && ship.isGun(station) && (holdsCannonballs(p) || holdsAncient(p))) {
                // 5.1.8: her gunner loads her own gun from where she stands at it
                PieceNetwork.toServer(new C2SFleet(C2SFleet.LOAD, ship.m_19879_(), station));
                event.setCanceled(true);
                event.setSwingHand(true);
                return;
            }
            if (event.isUseItem() && station >= 0) {
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
        }
        if (event.isUseItem() && p.m_6144_() && !p.m_20159_() && p.m_21205_().m_204117_(com.hexhaki.piece.fleet.FleetServer.PLANKS)) {
            // sneaking with planks aboard: mend her hull
            FleetShip ship = Decks.aboard(p);
            if (ship != null) {
                PieceNetwork.toServer(new C2SFleet(C2SFleet.REPAIR, ship.m_19879_(), 0));
                event.setCanceled(true);
                event.setSwingHand(true);
                return;
            }
        }
        boolean off = p.m_6144_() && p.m_21205_().m_41619_() && p.m_21206_().m_41619_();
        if (event.isUseItem() && !p.m_20159_() && (off || holdsCannonballs(p) || holdsAncient(p))) {
            int[] gun = lookedGun(p, level); // 5.1.8: a ball into the gun looked at, manned or not; an ancient cannon set into it, or taken off it
            FleetShip on = gun == null || !off ? null : Decks.ship(level, gun[0]);
            if (gun != null && (!off || on != null && on.isGun(gun[1]) && on.ancient(gun[1] - 1))) {
                PieceNetwork.toServer(new C2SFleet(C2SFleet.LOAD, gun[0], gun[1]));
                event.setCanceled(true);
                event.setSwingHand(true);
                return;
            }
        }
        if (event.isUseItem() && p.m_21205_().m_41720_() instanceof com.hexhaki.piece.fleet.ShipwrightHammerItem) {
            return; // 5.0.4: the shipwright's hammer opens her menu (its own use), whatever it points at
        }
        if (event.isUseItem() && !p.m_20159_()) {
            int[] chest = lookedChest(p, level);
            if (chest != null) {
                PieceNetwork.toServer(new C2SFleet(C2SFleet.CHEST, chest[0], chest[1]));
                event.setCanceled(true);
                event.setSwingHand(true);
                return;
            }
        }
        if (event.isUseItem() && !p.m_20159_()) {
            boolean somebody = Minecraft.m_91087_().f_91077_ instanceof net.minecraft.world.phys.EntityHitResult hit
                && hit.m_82443_() instanceof LivingEntity body && !body.m_5803_();
            int[] bed = somebody ? null : lookedBed(p, level); // (somebody sitting on it is who is meant)
            if (bed != null) {
                PieceNetwork.toServer(new C2SFleet(C2SFleet.SLEEP, bed[0], bed[1]));
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
        }
        if (event.isUseItem()) {
            int[] looked = lookedStation(p, level);
            if (looked != null) {
                PieceNetwork.toServer(new C2SFleet(C2SFleet.STATION, looked[0], looked[1]));
                event.setCanceled(true);
                event.setSwingHand(false);
                return;
            }
        }
        HitResult hit = mc.f_91077_;
        if (hit != null && hit.m_6662_() != HitResult.Type.MISS && com.hexhaki.piece.fleet.HullRay.blocks(level, p.m_146892_(), hit.m_82450_())) {
            event.setCanceled(true);
            event.setSwingHand(false);
            net.minecraft.world.InteractionHand chest = event.isUseItem() ? chestHand(p) : null;
            if (chest != null && mc.f_91072_ != null) {
                // a sunk ship's chest in hand still opens (its own use), though nothing reaches the world through her hull
                mc.f_91072_.m_233721_(p, chest);
                p.m_6674_(chest);
            }
        }
    }

    /**
     * The hand a right-click would open a sunk ship's chest from (fleet/ShipCrateItem): the main hand holding one, or the off hand
     * holding one with the main hand empty; null if neither.
     */
    static net.minecraft.world.InteractionHand chestHand(LocalPlayer p) {
        if (p.m_21205_().m_41720_() instanceof com.hexhaki.piece.fleet.ShipCrateItem) {
            return net.minecraft.world.InteractionHand.MAIN_HAND;
        }
        if (p.m_21205_().m_41619_() && p.m_21206_().m_41720_() instanceof com.hexhaki.piece.fleet.ShipCrateItem) {
            return net.minecraft.world.InteractionHand.OFF_HAND;
        }
        return null;
    }
}
