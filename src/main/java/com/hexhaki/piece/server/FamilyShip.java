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

import com.hexhaki.piece.family.HomeShip;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * The ship a captain's family lives aboard ({@link HomeShip}), written down with the ships' berths ({@link ShipBerths}). A captain with a
 * second ship has one home all the same: only she calls them back aboard, whoever is sent home goes to her, and the others leave them be
 * until the captain says that the family moves ({@link #moves}: told to one of them, or pressed in the shipwright's menu).
 */
public final class FamilyShip {
    private FamilyShip() {
    }

    /** The id of the ship {@code owner}'s family lives aboard, or would (null: the captain has none afloat). */
    static UUID of(MinecraftServer server, UUID owner) {
        ShipBerths.Saved saved = ShipBerths.saved(server);
        UUID written = saved.homes.get(owner);
        ShipBerths.Berth berth = written == null ? null : saved.berths.get(written);
        if (berth != null && owner.equals(berth.owner())) {
            return written;
        }
        ServerPlayer player = server.m_6846_().m_11259_(owner);
        FleetShip under = player == null ? null : player.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(player);
        List<HomeShip.Ship> afloat = new ArrayList<>();
        for (Map.Entry<UUID, ShipBerths.Berth> e : ShipBerths.owned(server, owner)) {
            ShipBerths.Berth at = e.getValue();
            double away = player == null || !at.level().equals(ShipBerths.name(player.m_284548_())) ? Double.MAX_VALUE
                : Math.hypot(at.x() - player.m_20185_(), at.z() - player.m_20189_());
            afloat.add(new HomeShip.Ship(e.getKey(), under != null && under.m_20148_().equals(e.getKey()), away, at.time()));
        }
        UUID found = HomeShip.of(written, afloat);
        if (found != null) {
            write(server, owner, found);
        }
        return found;
    }

    private static void write(MinecraftServer server, UUID owner, UUID ship) {
        ShipBerths.Saved saved = ShipBerths.saved(server);
        if (!ship.equals(saved.homes.put(owner, ship))) {
            saved.m_77762_();
            Homefront.moved(owner);
        }
    }

    /** Whether {@code ship} is the one her owner's family lives aboard. */
    static boolean is(FleetShip ship) {
        if (ship.owner == null || ship.natural || !(ship.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        MinecraftServer server = level.m_7654_();
        UUID home = of(server, ship.owner);
        if (home == null) {
            ShipBerths.note(ship, level); // new in the world: written down now, not in two seconds
            home = of(server, ship.owner);
        }
        return home == null || home.equals(ship.m_20148_());
    }

    /** {@code owner}'s family's ship where she is loaded and afloat; null: she is not. */
    static FleetShip loaded(MinecraftServer server, UUID owner) {
        UUID home = of(server, owner);
        FleetShip found = null;
        for (ServerLevel level : server.m_129785_()) {
            for (FleetShip s : Decks.ships(level)) {
                if (ShipBoard.afloat(s, owner) && (home == null || home.equals(s.m_20148_()))) {
                    found = s;
                }
            }
        }
        return found;
    }

    /** Her berth, in a level the server has (null: none). */
    static ShipBerths.Berth noted(MinecraftServer server, UUID owner) {
        UUID home = of(server, owner);
        ShipBerths.Berth berth = home == null ? null : ShipBerths.where(server, home);
        return berth == null || ShipBerths.level(server, berth.level()) == null ? null : berth;
    }

    /** Her name, as her captain is told of her. */
    static String named(MinecraftServer server, UUID owner) {
        FleetShip ship = loaded(server, owner);
        ShipBerths.Berth berth = ship != null ? null : noted(server, owner);
        com.hexhaki.piece.fleet.ShipType hull = ship != null ? ship.type.bare : berth == null ? null : com.hexhaki.piece.fleet.ShipTypes.get(berth.hull());
        return ShipBoard.named(ship == null ? "" : ship.name, hull == null ? "another ship" : hull.name);
    }

    /** Whether anybody lives aboard {@code owner}'s ship at all; {@code friends} alone: how many who are neither partner nor child. */
    static int living(MinecraftServer server, UUID owner, boolean friends, LivingEntity but) {
        int n = 0;
        for (FamilyRoll.One one : FamilyRoll.clan(server, owner).people.values()) {
            if (but != null && one.id.equals(but.m_20148_()) || friends && one.kind != FamilyRoll.Kind.FRIEND) {
                continue;
            }
            Mob body = FamilyRoll.body(server, one.id);
            n += body != null ? Homefront.aboard(body, owner) ? 1 : 0 : FamilyRoll.aboard(one, owner) ? 1 : 0;
        }
        return n;
    }

    /** What her owner's family is to {@code ship} ({@link HomeShip#NONE}, HERS or ELSEWHERE). */
    static int kin(FleetShip ship, ServerLevel level) {
        return living(level.m_7654_(), ship.owner, false, null) == 0 ? HomeShip.NONE : is(ship) ? HomeShip.HERS : HomeShip.ELSEWHERE;
    }

    /** The ship {@code player} speaks of moving to: the one of theirs they stand on, else the nearest; null: none, or it is their home already. */
    static FleetShip other(ServerPlayer player) {
        FleetShip ship = ShipFamily.shipNear(player);
        return ship == null || is(ship) ? null : ship;
    }

    /** {@code ship} is home from now on, without a word: nobody lived aboard another. */
    static void claims(ServerPlayer player, FleetShip ship) {
        ShipBerths.note(ship, (ServerLevel) ship.m_9236_());
        write(player.m_284548_().m_7654_(), player.m_20148_(), ship.m_20148_());
    }

    /**
     * The captain says that the family moves to {@code ship}: she is home from now on. Whoever lives aboard comes over at once, those in a
     * part of the world that is put away too; one who follows the captain, or is talking with them, as soon as they are free.
     */
    static void moves(ServerPlayer player, FleetShip ship) {
        MinecraftServer server = player.m_284548_().m_7654_();
        UUID owner = player.m_20148_();
        if (!(ship.m_9236_() instanceof ServerLevel level) || !ShipBoard.afloat(ship, owner) || is(ship)) {
            return;
        }
        claims(player, ship);
        long now = level.m_46467_();
        boolean open = ship.ready() && ship.walkable();
        for (FamilyRoll.One one : new ArrayList<>(FamilyRoll.clan(server, owner).people.values())) {
            Mob body = FamilyRoll.body(server, one.id);
            if (body != null) {
                if (!Homefront.aboard(body, owner) || !ShipFamily.fetched(body, now)) {
                    continue;
                }
                if (body.m_9236_() == level && open) {
                    risen(body);
                    ship.bringAboard(body);
                } else if (body.m_9236_() instanceof ServerLevel there) {
                    risen(body);
                    FamilyRoll.keeps(body, FamilyRoll.Where.ABOARD, there, now);
                }
            } else if (FamilyRoll.aboard(one, owner) && one.where == FamilyRoll.Where.ABOUT) {
                FamilyRoll.away(one, server, FamilyRoll.Where.ABOARD);
            }
        }
        ship.kinStamp(kin(ship, level));
        Say.to(player, Say.Look.FAMILY, ShipBoard.named(ship.name, ship.type.bare.name), "the family lives aboard her now");
    }

    /** {@code body} up from its bed or its seat on whichever ship it is on. */
    private static void risen(Mob body) {
        FleetShip on = body.m_20202_() instanceof FleetShip seat ? seat : Decks.aboard(body);
        if (on != null) {
            on.rise(body);
        }
        body.m_8127_();
    }
}
