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
package com.hexhaki.piece.server;

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.island.Deeds;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.island.VoyageRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFleetPlace;
import com.hexhaki.piece.network.S2CVoyage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A ship taken to the waters off an island of her helmsman's own (server/Realm), with everyone and everything aboard. While those aboard
 * see the crossing on a chart (client/island/VoyageClient), the sea off that island is loaded, before its town first, until a place is
 * found with deep water round her whole length. Then she goes over as she would be saved and loaded: made again there from her own data
 * under her own id, so her chests, her fittings, her berth and everyone's home aboard stay as they are, and each one aboard is set on the
 * very spot of her deck where they stood. Nothing moves until that place is found; with none, she stays where she is.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Voyage {
    /** Keeps the sea there loaded: it lets go by itself five seconds after it was last renewed. */
    private static final TicketType<Integer> ROOM = TicketType.m_9465_("hexpiece_voyage", Integer::compare, 100);
    /** Ticks after a ball or a blow on her hull in which she cannot slip away. */
    static final int HIT = 200;
    /** How far round her a chest of hers may stand open (blocks). */
    static final double OPEN = 96.0;

    /** One under way. */
    static final class Trip {
        final int serial;
        final ServerLevel level;
        final UUID ship;
        final UUID captain;
        final Isle isle;
        final List<VoyageRules.Place> places;
        final long begun;
        /** Who sees the crossing, by id: one who dies on the way is another ServerPlayer when it ends. */
        final List<UUID> told = new ArrayList<>();
        int at;
        long since;

        Trip(int serial, ServerLevel level, UUID ship, UUID captain, Isle isle, List<VoyageRules.Place> places, long begun) {
            this.serial = serial;
            this.level = level;
            this.ship = ship;
            this.captain = captain;
            this.isle = isle;
            this.places = places;
            this.begun = begun;
            this.since = begun;
        }
    }

    private static final Map<UUID, Trip> TRIPS = WorldMemory.of(new HashMap<>());
    /** Until when each ship rests. */
    private static final Map<UUID, Long> RESTS = WorldMemory.of(new HashMap<>());
    private static int serial;

    private Voyage() {
    }

    /** {@code player}, at a helm, would sail to {@code island}. */
    public static void asked(ServerPlayer player, long island) {
        if (!(player.m_20202_() instanceof FleetShip ship) || ship.stationOf(player) != 0 || !(player.m_9236_() instanceof ServerLevel level)
            || TRIPS.containsKey(ship.m_20148_())) {
            return;
        }
        Deeds.Deed deed = level.m_46472_() == Level.f_46428_ ? Realm.deed(level, island) : null;
        Isle isle = deed == null || !deed.owner().equals(player.m_20148_()) ? null : IslandServer.isle(player, level, island);
        String why = isle == null ? "That island is not in these waters" : refused(player, ship, level, isle);
        if (why != null) {
            ShipyardServer.refuse(player, why);
            return;
        }
        long now = level.m_46467_();
        Trip trip = new Trip(++serial, level, ship.m_20148_(), player.m_20148_(), isle, VoyageRules.places(isle, ship.radius()), now);
        for (Entity e : aboard(ship)) {
            if (e instanceof ServerPlayer p) {
                trip.told.add(p.m_20148_());
                PieceNetwork.sendTo(p, new S2CVoyage(S2CVoyage.BEGUN, island, (int) ship.frame.x, (int) ship.frame.z));
            }
        }
        TRIPS.put(trip.ship, trip);
    }

    /** Why she cannot leave now, or null. */
    private static String refused(ServerPlayer player, FleetShip ship, ServerLevel level, Isle isle) {
        if (ship.natural || !ship.solid()) {
            return "She cannot sail now";
        }
        if (VoyageRules.there(isle, ship.frame.x, ship.frame.z)) {
            return "Already off " + isle.name();
        }
        long rest = RESTS.getOrDefault(ship.m_20148_(), 0L) - level.m_46467_();
        if (rest > 0 && !player.m_150110_().f_35937_) {
            return "The crew rests for " + VoyageRules.left(rest);
        }
        return trouble(ship, level);
    }

    /** What aboard her keeps her here, or null: a fight, or someone asleep. */
    private static String trouble(FleetShip ship, ServerLevel level) {
        if (ship.hitAt > level.m_46467_() - HIT) {
            return "Not under fire";
        }
        for (Entity e : aboard(ship)) {
            if (e instanceof ServerPlayer p) {
                if (p.m_5803_()) {
                    return "Someone aboard is asleep";
                }
                if (p.m_21188_() != null && !p.m_150110_().f_35937_) {
                    return "Not in the middle of a fight";
                }
            }
        }
        return null;
    }

    /** Everyone and everything on her decks and at her stations. */
    private static Set<Entity> aboard(FleetShip ship) {
        Set<Entity> all = new LinkedHashSet<>(ship.aboard);
        all.addAll(ship.m_20197_());
        all.removeIf(e -> e.m_213877_() || e instanceof FleetShip || e.m_9236_() != ship.m_9236_());
        return all;
    }

    @SubscribeEvent
    public static void voyageTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || TRIPS.isEmpty()) {
            return;
        }
        Iterator<Trip> it = new ArrayList<>(TRIPS.values()).iterator();
        while (it.hasNext()) {
            Trip trip = it.next();
            String end = step(trip);
            if (end == null) {
                continue;
            }
            TRIPS.remove(trip.ship);
            boolean in = end.isEmpty();
            for (UUID id : trip.told) {
                ServerPlayer p = trip.level.m_7654_().m_6846_().m_11259_(id);
                if (p != null) {
                    PieceNetwork.sendTo(p, new S2CVoyage(in ? S2CVoyage.IN : S2CVoyage.OFF, trip.isle.id(), 0, 0));
                    if (!in) {
                        ShipyardServer.refuse(p, end);
                    }
                }
            }
        }
    }

    /** One tick of {@code trip}: null while it goes on, "" once she is there, else why it is off. */
    private static String step(Trip trip) {
        if (!(trip.level.m_8791_(trip.ship) instanceof FleetShip ship) || !ship.solid()) {
            return "The voyage is off";
        }
        Entity captain = trip.level.m_8791_(trip.captain);
        if (captain == null || !captain.m_6084_() || captain.m_20202_() != ship || ship.stationOf(captain) != 0) {
            return "No one is at the helm";
        }
        String trouble = trouble(ship, trip.level);
        if (trouble != null) {
            return trouble;
        }
        ship.motion.sails = 0;
        ship.motion.anchored = true;
        long now = trip.level.m_46467_();
        if (trip.at >= trip.places.size() || now - trip.begun > VoyageRules.MOST) {
            return "No way in to " + trip.isle.name() + " was found";
        }
        VoyageRules.Place place = trip.places.get(trip.at);
        double half = ship.radius() + SeaShips.ROOM + 2.0;
        double mid = VoyageRules.OUT[VoyageRules.OUT.length - 1] / 2.0;
        int cx = (int) Math.floor((place.x() + place.outX() * mid) / 16.0);
        int cz = (int) Math.floor((place.z() + place.outZ() * mid) / 16.0);
        int reach = (int) Math.ceil((half + mid) / 16.0) + 1;
        if ((now - trip.since) % 40 == 0) {
            // (two chunks more than are looked at: those then tick, and whoever is set down there is at once part of the world)
            trip.level.m_7726_().m_8387_(ROOM, new ChunkPos(cx, cz), reach + 2, trip.serial);
        }
        if (now - trip.begun < VoyageRules.LEAST) {
            return null;
        }
        if (!loaded(trip.level, cx, cz, reach)) {
            if (now - trip.since > VoyageRules.EACH) {
                trip.at++;
                trip.since = now + 1;
            }
            return null;
        }
        for (double out : VoyageRules.OUT) {
            double x = place.x() + place.outX() * out;
            double z = place.z() + place.outZ() * out;
            double y = SeaShipsServer.surface(trip.level, x, z);
            if (Double.isNaN(y) || !SeaShipsServer.open(trip.level, ship.type, x, z)
                || ship.blocked(trip.level, new Frame(x, y, z, place.yaw())) > 0 || !trip.level.m_143340_(BlockPos.m_274561_(x, y, z))) {
                continue;
            }
            return cross(ship, trip.level, x, y, z, place.yaw()) ? "" : "The voyage is off";
        }
        trip.at++;
        trip.since = now + 1;
        return null;
    }

    private static boolean loaded(ServerLevel level, int cx, int cz, int reach) {
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dz = -reach; dz <= reach; dz++) {
                if (!Loaded.at(level, new BlockPos((cx + dx) * 16 + 8, level.m_5736_(), (cz + dz) * 16 + 8))) {
                    return false;
                }
            }
        }
        return true;
    }

    /** One aboard: where they stand in her frame, and which way they face from her bow. */
    private record Place(Entity body, double x, double y, double z, float turn) {
    }

    /** She and everyone aboard, over to (x, y, z). False if the world would not have her: she is where she was, and so are they. */
    private static boolean cross(FleetShip ship, ServerLevel level, double x, double y, double z, double yaw) {
        // a chest of hers left open would go on in the hands of whoever looks into it: every one shut before she is written down
        for (ServerPlayer p : level.m_6907_()) {
            if (p.m_20280_(ship) < OPEN * OPEN) {
                p.m_6915_();
            }
        }
        List<Place> places = new ArrayList<>();
        double[] l = new double[3];
        Set<Entity> all = aboard(ship);
        for (Entity e : all) {
            if (e.m_20202_() != null && e.m_20202_() != ship && !(e instanceof ServerPlayer)) {
                continue; // (it rides one of the others, and goes over with it)
            }
            int station = ship.stationOf(e);
            if (station < 0 || !ship.leavePoint(station, l)) {
                ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
            }
            places.add(new Place(e, l[0], l[1], l[2], e.m_146908_() - ship.yawDegrees()));
        }
        FleetShip next = ship.again(level);
        if (next == null) {
            return false;
        }
        Frame was = new Frame().set(ship.frame);
        next.place(x, y, z, yaw);
        ship.m_20153_();
        ship.m_142687_(Entity.RemovalReason.CHANGED_DIMENSION); // gone from there, not from the world: her berth and her things are kept
        boolean there = level.m_7967_(next);
        if (!there) {
            next = ship.again(level);
            next.place(was.x, was.y, was.z, was.yaw);
            level.m_7967_(next);
        }
        next.motion.sails = 0;
        next.motion.speed = 0.0;
        next.motion.anchored = true;
        double[] w = new double[3];
        for (Place p : places) {
            next.frame.toWorld(p.x(), p.y(), p.z(), w);
            float facing = next.yawDegrees() + p.turn();
            if (p.body() instanceof ServerPlayer player) {
                Decks.state(player).saidShip = -1;
                player.m_8999_(level, w[0], w[1] + 0.5, w[2], facing, player.m_146909_());
                PieceNetwork.sendTo(player, new S2CFleetPlace(next.m_20148_(), p.x(), p.y(), p.z(), p.turn()));
            } else {
                p.body().m_146922_(facing);
                p.body().m_6021_(w[0], w[1] + 0.05, w[2]);
            }
        }
        ShipBerths.note(next, level);
        if (there) {
            RESTS.put(next.m_20148_(), level.m_46467_() + VoyageRules.REST);
        }
        return there;
    }
}
