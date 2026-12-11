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

import com.hexhaki.piece.fleet.Boarding;
import com.hexhaki.piece.fleet.BoardingHook;
import com.hexhaki.piece.fleet.FleetShip;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

/**
 * 5.4.9: this client's player drawn in on their boarding hook's rope (fleet/BoardingHook biting into a ship): each tick, before they move,
 * their way is set by fleet/Boarding toward over her rail where it bit, then across over her deck to above their landing and down onto
 * it. 5.8.0: run by client/fleet/FleetClient's tick start once the ships have sailed and carried whoever is aboard (so always in that
 * order), and made on her, in her frame (fleet/Boarding.follow): hanging on her rope they are dragged on with her, and they reach over
 * her rail as surely on a ship at her fastest and turning hard as at anchor (measured in the world, those points sailed away from
 * them every tick: they hung there till let go into the sea). Drawn here, on their own client, the pull is as smooth as walking and
 * goes through the same collision as walking (her solids stop them as they stop anyone). It ends on her deck, when they stop getting
 * nearer (something in the way: they are let go, as from a rope that snagged), or after Boarding.PULL_TICKS.
 */
public final class BoardingClient {
    /** Ticks without getting nearer before a pull is given up. */
    static final int STALLED = 15;

    static int hookId = -1;
    /** 5.8.0: the ship of the pull under way, or -1. */
    static int shipId = -1;
    static int phase = Boarding.THERE;
    static int ticks;
    static int stall;
    static double best;

    private BoardingClient() {
    }

    /**
     * 5.8.0: the ship this client's player hangs on by their boarding hook's rope (a pull under way), once near her
     * (fleet/Boarding.near), or null: client/fleet/FleetClient tells the server their place on her and carries them with her as anyone
     * aboard, so the server takes their moves on her, in her frame.
     */
    static FleetShip hanging(LocalPlayer p, ClientLevel level) {
        if (hookId < 0 || shipId < 0 || phase == Boarding.THERE) {
            return null;
        }
        FleetShip ship = com.hexhaki.piece.fleet.Decks.ship(level, shipId);
        if (ship == null || !ship.solid()) {
            return null;
        }
        double[] l = new double[3];
        ship.frame.toLocal(p.m_20185_(), p.m_20186_(), p.m_20189_(), l);
        return Boarding.near(ship.type, l[0], l[1], l[2]) ? ship : null;
    }

    /** The tick's start, the ships sailed and this client's player carried if aboard ({@code carried}): their way on the rope set. */
    static void tick(LocalPlayer p, ClientLevel level, boolean carried) {
        if (p == null) {
            hookId = -1;
            shipId = -1;
            return;
        }
        BoardingHook hook = null;
        for (BoardingHook h : level.m_6443_(BoardingHook.class, p.m_20191_().m_82400_(Boarding.LINE + 8.0),
            h -> h.owner() == p.m_19879_() && h.state() == BoardingHook.HOOKED)) {
            hook = h;
        }
        if (hook == null) {
            hookId = -1;
            shipId = -1;
            return;
        }
        FleetShip ship = hook.ship();
        if (ship == null || !ship.ready()) {
            return;
        }
        if (hook.m_19879_() != hookId) {
            hookId = hook.m_19879_();
            phase = Boarding.RISING;
            ticks = 0;
            stall = 0;
            best = Double.MAX_VALUE;
        }
        shipId = ship.m_19879_();
        if (phase == Boarding.THERE || p.m_20159_()) {
            return;
        }
        if (ticks++ > Boarding.PULL_TICKS) {
            phase = Boarding.THERE; // the longest pull: let go
            return;
        }
        double[] l = hook.land();
        double[] o = Boarding.over(ship.type, hook.bit(), l);
        double[] v = new double[4];
        int was = phase;
        phase = Boarding.follow(ship.before, ship.frame, carried, p.m_20185_(), p.m_20186_(), p.m_20189_(), o, l, phase, v);
        if (phase == Boarding.THERE) {
            return;
        }
        double d = v[3];
        if (phase != was) {
            best = Double.MAX_VALUE;
            stall = 0;
        }
        if (d < best - 0.05) {
            best = d;
            stall = 0;
        } else if (++stall > STALLED) {
            phase = Boarding.THERE; // caught on something: let go, as a rope that snagged
            return;
        }
        p.m_20334_(v[0], v[1], v[2]);
        p.f_19789_ = 0.0F;
    }
}
