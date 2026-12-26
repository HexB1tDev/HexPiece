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
package com.hexhaki.piece.fleet;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

/**
 * One ship's hung doors as they stand (fleet/Doors has the rules). The server opens and shuts them, for whoever clicks one and for the
 * people who walk through one on their way about her decks: those shut it behind them, while a door a player left open stays open. Every
 * client is told how they stand in one word (FleetShip.DOORS), and swings them from there.
 */
final class DoorKeeper {
    private final FleetShip ship;
    /** Which doors are open, and to which side; any other is shut. */
    private final Map<String, Integer> open = new TreeMap<>();
    /** The doors someone opened on their way, and until when each is still held for them (the server's game time). */
    private final Map<String, Long> held = new HashMap<>();
    /** When each door began to swing, and from how far open (a client's: what is drawn). */
    private final Map<String, double[]> swings = new HashMap<>();
    private String seen = "";
    private ShipType of;
    private String stands;
    private ShipType met;

    DoorKeeper(FleetShip ship) {
        this.ship = ship;
    }

    /** How the door at {@code socket} stands. */
    int side(String socket) {
        return this.open.getOrDefault(socket, Doors.SHUT);
    }

    /** Her type with her doors as they stand, as feet, hands, eyes and shots meet her. */
    ShipType type() {
        ShipType now = this.ship.type;
        if (now.hung.isEmpty()) {
            return now;
        }
        if (this.of != now || !this.word().equals(this.stands)) {
            this.of = now;
            this.stands = this.word();
            this.met = now.doored(this.open);
        }
        return this.met;
    }

    private String word;

    /** How they stand, in one word: {@code d0:1,d3:-1}. */
    String word() {
        if (this.word == null) {
            StringBuilder out = new StringBuilder();
            for (Map.Entry<String, Integer> e : this.open.entrySet()) {
                out.append(out.length() == 0 ? "" : ",").append(e.getKey()).append(':').append(e.getValue());
            }
            this.word = out.toString();
        }
        return this.word;
    }

    /** Takes them as {@code told}; what is no door of hers is left out. */
    void read(String told) {
        this.open.clear();
        for (String one : told.split(",")) {
            int colon = one.indexOf(':');
            if (colon > 0 && Dockyard.kind(one.substring(0, colon)) == Dockyard.DOOR) {
                this.open.put(one.substring(0, colon), one.endsWith("-1") ? Doors.FORE : Doors.AFT);
            }
        }
        this.word = null;
    }

    /** The client's: her doors as the server last told them, each that changed beginning to swing now. */
    void hear(String told, long now) {
        if (told.equals(this.seen)) {
            return;
        }
        Map<String, Integer> was = new TreeMap<>(this.open);
        boolean first = this.ship.f_19797_ < 3; // (a ship just come into sight: her doors stand as they are)
        this.seen = told;
        this.read(told);
        java.util.Set<String> all = new java.util.TreeSet<>(was.keySet());
        all.addAll(this.open.keySet());
        for (String socket : all) {
            int side = this.side(socket);
            if (side != was.getOrDefault(socket, Doors.SHUT) && !first) {
                this.swings.put(socket, new double[] {now, side != Doors.SHUT ? side : was.get(socket)});
            }
        }
    }

    /** How far the door at {@code socket} stands open now as it is drawn (degrees; below 0 toward her bow). */
    double angle(String socket, double now) {
        int side = this.side(socket);
        double[] swing = this.swings.get(socket);
        if (swing == null || now - swing[0] >= Doors.SWING) {
            return side * Doors.turned(Doors.SWING, true);
        }
        return swing[1] * Doors.turned(now - swing[0], side != Doors.SHUT);
    }

    // ------------------------------------------------------------------------------------------------------------ the server

    /** The door at {@code socket} opened, or shut, for {@code who}: null, or why not. */
    String use(ServerLevel level, String socket, LivingEntity who) {
        Doors.Frame f = this.ship.type.hung.get(socket);
        if (f == null) {
            return null;
        }
        this.held.remove(socket); // (theirs now: it stands as they leave it)
        if (this.side(socket) != Doors.SHUT) {
            if (this.blocked(f)) {
                return "Someone stands in the doorway";
            }
            this.set(level, socket, f, Doors.SHUT);
            return null;
        }
        double[] l = new double[3];
        this.ship.frame.toLocal(who.m_20185_(), who.m_20186_(), who.m_20189_(), l);
        int way = Doors.opens(this.ship.type, f, l[2], side -> this.struck(f, side));
        if (way == Doors.SHUT) {
            return "Something stands in its way";
        }
        this.set(level, socket, f, way);
        return null;
    }

    private void set(ServerLevel level, String socket, Doors.Frame f, int side) {
        if (side == Doors.SHUT) {
            this.open.remove(socket);
        } else {
            this.open.put(socket, side);
        }
        this.word = null;
        this.ship.tellDoors(this.word());
        Dockyard.Piece door = Dockyard.piece(this.ship.furniture.get(socket));
        if (door != null) {
            double[] w = new double[3];
            this.ship.frame.toWorld(f.x(), f.y() + 1.0, f.z(), w);
            FleetSounds.own(level, w[0], w[1], w[2], Doors.sound(door, side != Doors.SHUT), 1.0F, 0.9F + level.m_213780_().m_188501_() * 0.1F);
        }
    }

    /** Everyone alive about her: whom she carries, and the players (who say for themselves where they stand). */
    private java.util.List<LivingEntity> people() {
        java.util.List<LivingEntity> out = new java.util.ArrayList<>();
        for (Entity e : this.ship.aboard) {
            if (e instanceof LivingEntity one && !(e instanceof net.minecraft.world.entity.player.Player) && e.m_6084_()) {
                out.add(one);
            }
        }
        if (this.ship.m_9236_() instanceof ServerLevel level) {
            for (net.minecraft.server.level.ServerPlayer p : level.m_6907_()) {
                if (p.m_6084_() && !p.m_5833_()) {
                    out.add(p);
                }
            }
        }
        return out;
    }

    /** Whether anybody's body is where the shut door would be. */
    boolean blocked(Doors.Frame f) {
        return this.met(f, Doors.SHUT);
    }

    /** Whether anybody's body is where a leaf would stand, open to {@code side}. */
    private boolean struck(Doors.Frame f, int side) {
        return this.met(f, side);
    }

    private boolean met(Doors.Frame f, int side) {
        double[] l = new double[3];
        for (LivingEntity e : this.people()) {
            if (!e.m_20159_()) {
                this.ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
                if (side == Doors.SHUT ? Doors.within(f, l[0], l[1], l[2], e.m_20205_() * 0.5, e.m_20206_())
                    : Doors.strikes(f, side, l[0], l[1], l[2], e.m_20205_() * 0.5, e.m_20206_())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * {@code mob} walks her decks along {@code path}: a shut door on their way is opened before them, one they opened is held for them. True: it
     * stays shut to them (a beast).
     */
    boolean comes(ServerLevel level, Mob mob, DeckNav nav, int[] path, int from, double[] l) {
        for (Map.Entry<String, Doors.Frame> e : this.ship.type.hung.entrySet()) {
            boolean shut = this.side(e.getKey()) == Doors.SHUT;
            if (!shut && !this.held.containsKey(e.getKey()) || !Doors.comes(e.getValue(), nav, path, from, l[0], l[1], l[2])) {
                continue;
            }
            if (shut) {
                if (!opens(mob)) {
                    return true;
                }
                int way = Doors.opens(this.ship.type, e.getValue(), l[2], side -> this.struck(e.getValue(), side));
                if (way == Doors.SHUT) {
                    continue; // (someone stands where every leaf would: tried again at the next step)
                }
                this.set(level, e.getKey(), e.getValue(), way);
                mob.m_6674_(InteractionHand.MAIN_HAND);
            }
            this.held.put(e.getKey(), level.m_46467_() + Doors.LINGERS);
        }
        return false;
    }

    /** Whether {@code mob} has the hands for a door: the people of the sea and of her own crew, and townsfolk; no beast. */
    static boolean opens(Mob mob) {
        return mob instanceof com.hexhaki.piece.npc.Civilian || mob instanceof com.hexhaki.piece.npc.SeaFighter || mob instanceof com.hexhaki.piece.npc.Child
            || mob instanceof net.minecraft.world.entity.npc.AbstractVillager;
    }

    private ShipType looked;

    /** Her tick: a door someone went through is shut behind them once nobody is by it; one that what was set down leaves no room is moved. */
    void tick(ServerLevel level) {
        if (this.looked != this.ship.type) {
            this.looked = this.ship.type;
            for (Map.Entry<String, Integer> e : new TreeMap<>(this.open).entrySet()) {
                Doors.Frame f = this.looked.hung.get(e.getKey());
                if (f == null) {
                    this.gone(e.getKey());
                } else if (!Doors.free(this.looked, f, e.getValue())) {
                    this.set(level, e.getKey(), f, Doors.free(this.looked, f, -e.getValue()) ? -e.getValue() : Doors.SHUT);
                }
            }
        }
        if (this.held.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        double[] l = new double[3];
        for (String socket : new java.util.ArrayList<>(this.held.keySet())) {
            Doors.Frame f = this.ship.type.hung.get(socket);
            if (f == null || this.side(socket) == Doors.SHUT) {
                this.held.remove(socket);
                continue;
            }
            boolean by = false;
            for (LivingEntity e : this.people()) {
                this.ship.frame.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), l);
                by |= Doors.by(f, l[0], l[1], l[2]);
            }
            if (by) {
                this.held.put(socket, Math.max(this.held.get(socket), now + Doors.LINGERS));
            } else if (now >= this.held.get(socket)) {
                this.held.remove(socket);
                this.set(level, socket, f, Doors.SHUT);
            }
        }
    }

    /** The door at {@code socket} is gone (taken down, or its frame with another hull): forgotten. */
    void gone(String socket) {
        this.held.remove(socket);
        this.swings.remove(socket);
        if (this.open.remove(socket) != null) {
            this.word = null;
            this.ship.tellDoors(this.word());
        }
    }
}
