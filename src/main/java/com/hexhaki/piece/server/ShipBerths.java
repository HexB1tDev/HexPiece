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
import com.hexhaki.piece.fleet.Frame;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.4.8 (the owner: "if the player disconnects on the ship and leaves the server, when he comes back, even if the ship was moved, that the
 * ship does not disappear or the player spawns on it"): where every player's ship last was (her level, origin and heading), kept in the
 * world's saved data (the overworld's, as the fruit ledger is) and noted every two seconds while she is afloat. A player who logged out
 * aboard and comes back where she no longer is (sailed off by a crewmate, the server restarted since) is brought to her: her place on deck
 * worked out from where she is now (fleet/FleetServer.loggedIn), the client then sets them on it (client/fleet/FleetClient.place). A ship
 * that sinks is struck off.
 *
 * <p>5.4.9 (the owner: "the player will be capped at one ship per player"; "/hp board (teleports the player to their ship whereever the
 * ship is"): each berth also keeps her owner, her hull and when she was noted, so a player's ship is found while she is unloaded
 * (server/ShipBoard, the one-ship rule in fleet/Shipyard.oneShip). A ship gone from the world for good (killed by a command, broken up for
 * her next hull) is struck off at once ({@link #gone}); a ship traded up for her next hull leaves her successor's id behind
 * ({@link #succeed}), so a crewmate who logged out aboard the old hull comes back aboard the new one.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShipBerths {
    static final String DATA = "hexpiece_ship_berths";
    /** Ticks between two notes of a ship's place, and how far she must have moved for a new one (blocks). */
    public static final int NOTE_EVERY = 40;
    static final double MOVED = 2.0;
    /** The most hulls a successor chain is followed through (a ship traded up twice while a crewmate was away: two). */
    static final int CHAIN = 8;

    private ShipBerths() {
    }

    /**
     * One ship's last place, her owner (null: noted before 5.4.9, until she is noted again), her hull (her line's id, "" if unknown) and
     * the game time she was last noted.
     */
    public record Berth(String level, double x, double y, double z, double yaw, UUID owner, String hull, long time) {
    }

    static final class Saved extends WorldData {
        final Map<UUID, Berth> berths = new HashMap<>();
        /** 5.4.9: a ship traded up: her old id to her new hull's. */
        final Map<UUID, UUID> successors = new HashMap<>();
        /** 1.8.9: which of their ships each captain's family lives aboard: the captain's id to hers (server/FamilyShip). */
        final Map<UUID, UUID> homes = new HashMap<>();

        /** Kept as "n" berths, "b0", "b1"...: each its ship's id, level, origin and heading (5.4.9: owner, hull, time); "sn" successors; "hn" homes. */
        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = many(tag, "n");
            for (int i = 0; i < n; i++) {
                CompoundTag b = tag.m_128469_("b" + i);
                if (b.m_128403_("id")) {
                    saved.berths.put(b.m_128342_("id"), new Berth(b.m_128461_("level"), b.m_128459_("x"), b.m_128459_("y"),
                        b.m_128459_("z"), b.m_128459_("yaw"), b.m_128403_("owner") ? b.m_128342_("owner") : null, b.m_128461_("hull"),
                        b.m_128454_("t")));
                }
            }
            int s = many(tag, "sn");
            for (int i = 0; i < s; i++) {
                CompoundTag b = tag.m_128469_("s" + i);
                if (b.m_128403_("from") && b.m_128403_("to")) {
                    saved.successors.put(b.m_128342_("from"), b.m_128342_("to"));
                }
            }
            int h = many(tag, "hn");
            for (int i = 0; i < h; i++) {
                CompoundTag b = tag.m_128469_("h" + i);
                if (b.m_128403_("owner") && b.m_128403_("ship")) {
                    saved.homes.put(b.m_128342_("owner"), b.m_128342_("ship"));
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<UUID, Berth> e : this.berths.entrySet()) {
                CompoundTag b = new CompoundTag();
                Berth berth = e.getValue();
                b.m_128362_("id", e.getKey());
                b.m_128359_("level", berth.level());
                b.m_128347_("x", berth.x());
                b.m_128347_("y", berth.y());
                b.m_128347_("z", berth.z());
                b.m_128347_("yaw", berth.yaw());
                if (berth.owner() != null) {
                    b.m_128362_("owner", berth.owner());
                }
                b.m_128359_("hull", berth.hull() == null ? "" : berth.hull());
                b.m_128356_("t", berth.time());
                tag.m_128365_("b" + i++, b);
            }
            tag.m_128405_("n", i);
            int s = 0;
            for (Map.Entry<UUID, UUID> e : this.successors.entrySet()) {
                CompoundTag b = new CompoundTag();
                b.m_128362_("from", e.getKey());
                b.m_128362_("to", e.getValue());
                tag.m_128365_("s" + s++, b);
            }
            tag.m_128405_("sn", s);
            int h = 0;
            for (Map.Entry<UUID, UUID> e : this.homes.entrySet()) {
                CompoundTag b = new CompoundTag();
                b.m_128362_("owner", e.getKey());
                b.m_128362_("ship", e.getValue());
                tag.m_128365_("h" + h++, b);
            }
            tag.m_128405_("hn", h);
            return tag;
        }
    }

    static Saved saved(ServerLevel any) {
        return saved(any.m_7654_());
    }

    static Saved saved(MinecraftServer server) {
        ServerLevel overworld = server.m_129783_();
        return overworld.m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** A level's name as a berth keeps it. */
    public static String name(ServerLevel level) {
        return level.m_46472_().m_135782_().toString();
    }

    /** The level a berth names, or null if the server has none by that name now. */
    public static ServerLevel level(MinecraftServer server, String name) {
        for (ServerLevel level : server.m_129785_()) {
            if (name(level).equals(name)) {
                return level;
            }
        }
        return null;
    }

    /** A player's ship afloat (her server tick, every {@link #NOTE_EVERY}): her place noted if she moved (or her owner was not kept). */
    public static void note(FleetShip ship, ServerLevel level) {
        if (ship.owner == null || !ship.solid()) {
            return;
        }
        Saved saved = saved(level);
        String dimension = name(level);
        Berth was = saved.berths.get(ship.m_20148_());
        Frame f = ship.frame;
        String hull = ship.type.bare.id;
        if (was != null && was.level().equals(dimension) && Math.abs(was.x() - f.x) < MOVED && Math.abs(was.y() - f.y) < MOVED
            && Math.abs(was.z() - f.z) < MOVED && Math.abs(was.yaw() - f.yaw) < 0.05 && ship.owner.equals(was.owner())
            && hull.equals(was.hull())) {
            return;
        }
        saved.berths.put(ship.m_20148_(), new Berth(dimension, f.x, f.y, f.z, f.yaw, ship.owner, hull, level.m_46467_()));
        saved.m_77762_();
    }

    /** A ship gone down (or broken up): struck off. */
    public static void forget(FleetShip ship, ServerLevel level) {
        forget(level.m_7654_(), ship.m_20148_());
    }

    /** The ship {@code id} struck off (true if she was kept). */
    public static boolean forget(MinecraftServer server, UUID id) {
        Saved saved = saved(server);
        if (saved.berths.remove(id) != null) {
            saved.m_77762_();
            return true;
        }
        return false;
    }

    /** Where the ship {@code id} last was, if it was in {@code level}; null if unknown or elsewhere. */
    public static Berth where(ServerLevel level, UUID id) {
        Berth berth = saved(level).berths.get(id);
        return berth != null && berth.level().equals(name(level)) ? berth : null;
    }

    /** Where the ship {@code id} last was, wherever (null if unknown). */
    public static Berth where(MinecraftServer server, UUID id) {
        return saved(server).berths.get(id);
    }

    /**
     * 5.4.9: a ship traded up for her next hull ({@code next}): the old hull struck off, her successor's id kept for whoever logged out
     * aboard her. 1.8.9: the new hull is written down where the old one lay at once, and is home to the family that lived aboard that one.
     */
    public static void succeed(ServerLevel level, FleetShip old, FleetShip next) {
        Saved saved = saved(level);
        Berth was = saved.berths.remove(old.m_20148_());
        if (was != null) {
            saved.berths.put(next.m_20148_(), new Berth(was.level(), was.x(), was.y(), was.z(), was.yaw(), was.owner(), next.type.bare.id, was.time()));
        }
        saved.homes.replaceAll((owner, ship) -> ship.equals(old.m_20148_()) ? next.m_20148_() : ship);
        saved.successors.put(old.m_20148_(), next.m_20148_());
        // whoever followed an older hull of hers now follows the newest
        for (Map.Entry<UUID, UUID> e : saved.successors.entrySet()) {
            if (e.getValue().equals(old.m_20148_())) {
                e.setValue(next.m_20148_());
            }
        }
        saved.m_77762_();
    }

    /** 5.4.9: the ship {@code id} is now (her newest hull's id if she was traded up since; {@code id} itself otherwise). */
    public static UUID now(MinecraftServer server, UUID id) {
        Saved saved = saved(server);
        UUID at = id;
        for (int i = 0; i < CHAIN; i++) {
            UUID next = saved.successors.get(at);
            if (next == null) {
                break;
            }
            at = next;
        }
        return at;
    }

    /** 5.4.9: the berths of every ship of {@code owner}'s, newest noted first. */
    public static List<Map.Entry<UUID, Berth>> owned(MinecraftServer server, UUID owner) {
        List<Map.Entry<UUID, Berth>> out = new ArrayList<>();
        for (Map.Entry<UUID, Berth> e : saved(server).berths.entrySet()) {
            if (owner.equals(e.getValue().owner())) {
                out.add(Map.entry(e.getKey(), e.getValue()));
            }
        }
        out.sort((a, b) -> Long.compare(b.getValue().time(), a.getValue().time()));
        return out;
    }

    /** 5.4.9: every berth of {@code owner}'s struck off (an operator freeing a player's one ship): how many. */
    public static int forgetOwner(MinecraftServer server, UUID owner) {
        Saved saved = saved(server);
        int n = 0;
        for (java.util.Iterator<Map.Entry<UUID, Berth>> it = saved.berths.entrySet().iterator(); it.hasNext();) {
            if (owner.equals(it.next().getValue().owner())) {
                it.remove();
                n++;
            }
        }
        if (n > 0) {
            saved.m_77762_();
        }
        return n;
    }

    /**
     * 5.4.9: a player's ship leaving the world with her waters: noted where she lies then, to the block (a ship under way has sailed on
     * since her last note). Leaving it for good (killed by a command, discarded: broken up for her next hull; not unloaded nor
     * sunk, which strikes her off as she goes down): struck off, so a ship no longer in the world never holds her owner's one ship.
     */
    @SubscribeEvent
    public static void gone(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof FleetShip ship) || ship.owner == null) {
            return;
        }
        Entity.RemovalReason why = ship.m_146911_();
        if (why == Entity.RemovalReason.KILLED || why == Entity.RemovalReason.DISCARDED) {
            forget(level.m_7654_(), ship.m_20148_());
        } else if (why == Entity.RemovalReason.UNLOADED_TO_CHUNK) {
            note(ship, level);
        }
    }
}
