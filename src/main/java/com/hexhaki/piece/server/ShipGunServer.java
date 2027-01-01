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

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.FleetSounds;
import com.hexhaki.piece.fleet.GunPlaces;
import com.hexhaki.piece.fleet.KitPick;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.C2SShipGun;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 1.8.8: a ship's guns set, turned and taken up where her captain points (network/C2SShipGun). The client aims by the same rules
 * (fleet/GunPlaces); here they are asked again against the ship as she is, with who may work on her, who stands there and who mans the gun.
 */
public final class ShipGunServer {
    private ShipGunServer() {
    }

    public static void act(ServerPlayer p, int shipId, int action, String socket, String where) {
        if (!(p.m_9236_() instanceof ServerLevel level) || !(level.m_6815_(shipId) instanceof FleetShip ship) || !ship.m_6084_()
            || !p.m_6084_() || p.m_5833_() || !ship.solid() || HakiFalls.helpless(p)) {
            return;
        }
        ShipType.Slot slot = ship.type.bare.slot(socket);
        if (!GunPlaces.holds(slot)) {
            return;
        }
        GunPlaces.Place place = GunPlaces.Place.parse(where);
        if (place == null && !where.isEmpty()) {
            return;
        }
        boolean set = action == C2SShipGun.PLACE;
        if (ship.installed.contains(socket) == set || !reaches(p, ship, slot, set ? place : ship.gunPlaces.get(socket))) {
            return; // (the client aims as the server does: a word from further is stale or false)
        }
        String why = ShipyardServer.refused(p, ship);
        if (why == null && !set && manned(ship, socket)) {
            why = "Someone is at that gun";
        }
        if (why != null) {
            ShipyardServer.refuse(p, why);
            return;
        }
        switch (action) {
            case C2SShipGun.PLACE -> place(p, ship, slot, place);
            case C2SShipGun.TURN -> turn(p, ship, socket, 1);
            case C2SShipGun.BACK -> turn(p, ship, socket, -1);
            case C2SShipGun.TAKE -> ShipyardServer.remove(p, ship, socket);
            default -> {
            }
        }
    }

    private static void place(ServerPlayer p, FleetShip ship, ShipType.Slot slot, GunPlaces.Place place) {
        if (place == null) {
            ShipyardServer.place(p, ship, slot.socket());
            return;
        }
        Item kit = ShipyardServer.kitItem(slot.kind());
        ItemStack held = kit == null ? null : p.m_21205_().m_41720_() == kit ? p.m_21205_() : p.m_21206_().m_41720_() == kit ? p.m_21206_() : null;
        if (held == null) {
            return;
        }
        String why = GunPlaces.refused(ship.type, slot.socket(), place);
        Set<String> with = new TreeSet<>(ship.installed);
        with.add(slot.socket());
        if (why == null && !free(ship, with, slot.socket(), place)) {
            why = "Someone is standing there";
        }
        if (why != null) {
            ShipyardServer.refuse(p, why);
            return;
        }
        if (!p.m_150110_().f_35937_) {
            held.m_41774_(1);
        }
        ship.installed.add(slot.socket());
        ship.gunPlaces.put(slot.socket(), place);
        ship.refit();
        FleetSounds.repair(ship, p);
        ShipyardServer.tell(p, Shipwright.kindName(slot.kind()) + " set, facing " + GunPlaces.side(place.heading()));
        Quests.post(p, com.hexhaki.piece.quest.Deed.SHIP_FIT, slot.kind(), 1);
    }

    private static void turn(ServerPlayer p, FleetShip ship, String socket, int way) {
        ShipType bare = ship.type.bare;
        ShipType without = GunPlaces.without(bare, ship.installed, ship.furniture, ship.gunPlaces, socket);
        GunPlaces.Place to = GunPlaces.turned(without, socket, ship.gunPlaces.get(socket), way);
        if (to == null || !free(ship, ship.installed, socket, to)) {
            ShipyardServer.refuse(p, to == null ? "No room to turn it here" : "Someone is standing there");
            return;
        }
        ship.gunPlaces.put(socket, to);
        ship.refit();
        FleetSounds.repair(ship, p);
    }

    /** Whether nobody stands where the gun of {@code socket} would at {@code place}. */
    private static boolean free(FleetShip ship, Set<String> with, String socket, GunPlaces.Place place) {
        Map<String, GunPlaces.Place> places = new TreeMap<>(ship.gunPlaces);
        places.put(socket, place);
        return ship.inTheWay(ShipTypes.fitted(ShipTypes.shelled(ship.type, ship.shell), with, ship.furniture, places)) == null;
    }

    private static boolean manned(FleetShip ship, String socket) {
        int g = ship.gunAt(socket);
        return g >= 0 && ship.stationRider[g + 1] >= 0;
    }

    /** Whether the gun's place is within reach of one's eyes. */
    private static boolean reaches(ServerPlayer p, FleetShip ship, ShipType.Slot slot, GunPlaces.Place place) {
        double[] eye = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20188_(), p.m_20189_(), eye);
        double x = place == null ? slot.anchor()[0] : place.atX();
        double z = place == null ? slot.anchor()[2] : place.atZ();
        double y = place == null ? slot.anchor()[1] : GunPlaces.deck(ship.type.bare, place);
        double dx = x - eye[0];
        double dy = y - eye[1];
        double dz = z - eye[2];
        double far = KitPick.REACH + 2.0;
        return dx * dx + dy * dy + dz * dz <= far * far; // (false where there is no deck: y is not a number)
    }
}
