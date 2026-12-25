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

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.ShipLight;
import com.hexhaki.piece.fleet.ShipType;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.CompletableFuture;
import net.minecraft.world.entity.Entity;

/**
 * 5.2.0 (the owner's list: "lanterns lighting the ship at night (no particles)"): each ship's lights on this client (fleet/ShipLight):
 * her hull's lanterns, her lamps alight and her stoves burning, laid through her off the render thread whenever her outfit changes (a
 * lamp set, lit or put out, a stove catching or going out), the last one laid kept meanwhile. Her model and furniture are drawn in it
 * (client/fleet/LitGeo), and whatever stands aboard her takes it as its block light (mixin/client/ShipLightMixin: Minecraft's
 * EntityRenderer.getBlockLightLevel, so a player, a mob, a dropped item and one's own hands are lit by her lamps).
 */
public final class ShipLights {
    private static final Map<FleetShip, Entry> SHIPS = new WeakHashMap<>();

    static final class Entry {
        Object stamp;
        ShipType type;
        /** The lights she has now (her field is laid for these when no other is being laid), and their sources. */
        String wanted = "";
        List<ShipLight.Source> sources = List.of();
        /** The lights her field was laid for, and the field. */
        String key = "";
        ShipLight field;
        /** The field being laid, and for which lights. */
        CompletableFuture<ShipLight> job;
        String building;
    }

    private ShipLights() {
    }

    /** Her lights now (null: she has none, or they are being laid for the first time). Called as she is drawn (the render thread). */
    static ShipLight field(FleetShip ship) {
        Entry e = SHIPS.computeIfAbsent(ship, k -> new Entry());
        Object stamp = ship.outfitStamp();
        if (stamp != e.stamp || ship.type != e.type) {
            e.stamp = stamp;
            e.type = ship.type;
            e.sources = ShipLight.sources(ship.type, ship.furniture, ship.lit, ship.dark, ship.rooms());
            e.wanted = e.sources.isEmpty() ? "" : ShipLight.key(ship.type, e.sources);
        }
        if (e.job != null && e.job.isDone()) {
            try {
                e.field = e.job.join();
            } catch (RuntimeException failed) {
                com.hexhaki.piece.Guard.failed(failed, "ShipLights.field");
                e.field = null; // (never her whole ship for a light: she is drawn as before)
            }
            e.key = e.building;
            e.job = null;
        }
        if (e.job == null && !e.wanted.equals(e.key)) {
            if (e.wanted.isEmpty()) {
                e.key = "";
                e.field = null;
            } else {
                ShipType type = ship.type;
                List<ShipLight.Source> sources = e.sources;
                e.building = e.wanted;
                e.job = CompletableFuture.supplyAsync(() -> ShipLight.of(type, sources));
            }
        }
        return e.wanted.isEmpty() ? null : e.field;
    }

    /**
     * The block light (0 to 15) Minecraft gives {@code e}, raised to her lights' where it stands aboard (or beside) a ship drawn on this
     * client: read at its middle. A ship herself keeps Minecraft's (her own model is lit vertex by vertex).
     */
    public static int block(Entity e, int original) {
        if (original >= 15 || e instanceof FleetShip) {
            return original;
        }
        List<FleetShip> ships = Decks.ships(e.m_9236_());
        if (ships.isEmpty()) {
            return original;
        }
        int best = original;
        double[] local = new double[3];
        for (FleetShip s : ships) {
            Entry en = SHIPS.get(s);
            if (en == null || en.field == null || en.wanted.isEmpty()) {
                continue;
            }
            s.frame.toLocal(e.m_20185_(), e.m_20186_() + e.m_20206_() * 0.5, e.m_20189_(), local);
            best = Math.max(best, en.field.level(local[0], local[1], local[2]));
        }
        return Math.min(15, best);
    }
}
