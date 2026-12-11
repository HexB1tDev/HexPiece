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

import java.util.ArrayList;
import java.util.List;

/**
 * 4.9.5: a ship as a client plays her (pure). The server tells her state every tick (network/S2CFleet: her frame, her helm and guns,
 * everyone aboard in her frame); the client plays them a little behind the newest ({@link #DELAY} ticks) on a clock of its own that
 * runs a tick a tick and leans toward that mark, so a late or early packet never makes her jump or stall: her deck under the client's
 * own player moves as smoothly as the server moved it. Between two states she is interpolated; past the newest, carried on by her way
 * for a few ticks.
 */
public final class FleetPlayback {
    /** How far behind the newest state she is played (ticks). */
    public static final double DELAY = 2.0;
    /** How hard the clock leans toward its mark (a tick's share of the gap), how far it may run ahead before it snaps. */
    static final double LEAN = 0.2;
    static final double SNAP = 20.0;
    /** How far past the newest state she is carried on by her way (ticks). */
    static final double COAST = 4.0;
    static final int KEEP = 64;
    /**
     * 5.7.8: how often a ship with no one aboard is told again while her state stays {@link #same} (ticks), in place of every tick: about
     * as far as the clock runs on past the newest by itself (it settles 1 / {@link #LEAN} ticks ahead of its mark), so it never falls
     * behind and nothing it shows changes. server/FleetServer.fleetTick.
     */
    public static final int IDLE_EVERY = 5;

    /** Someone aboard: entity id, place in her frame (blocks), look (degrees: yaw and head in her frame, body likewise; pitch). */
    public record Rider(int id, float x, float y, float z, float yaw, float head, float body, float pitch) {
    }

    /** One tick of hers as the server told it. */
    public record State(long tick, double x, double y, double z, double yaw, float speed, float yawRate, byte sails, boolean anchored,
                        float rudder, int[] stations, float[] gunYaw, float[] gunPitch, int[] shots, Rider[] riders, float hull, int sinking,
                        int hits) {
    }

    private final List<State> states = new ArrayList<>();
    /** The clock (server ticks); NaN until the first state. */
    public double clock = Double.NaN;

    /** A state told (kept in tick order; one already held for that tick is replaced). */
    public void add(State s) {
        int i = this.states.size();
        while (i > 0 && this.states.get(i - 1).tick() >= s.tick()) {
            if (this.states.get(i - 1).tick() == s.tick()) {
                this.states.set(i - 1, s);
                return;
            }
            i--;
        }
        this.states.add(i, s);
        while (this.states.size() > KEEP) {
            this.states.remove(0);
        }
    }

    /**
     * 5.7.8: whether two states tell just the same but for their tick: her frame, her way and helm, her stations and guns, no gun fired,
     * the same ones aboard in the same places, her hull, her sinking, no hit.
     */
    public static boolean same(State a, State b) {
        return a.x() == b.x() && a.y() == b.y() && a.z() == b.z() && a.yaw() == b.yaw() && a.speed() == b.speed() && a.yawRate() == b.yawRate()
            && a.sails() == b.sails() && a.anchored() == b.anchored() && a.rudder() == b.rudder()
            && java.util.Arrays.equals(a.stations(), b.stations()) && java.util.Arrays.equals(a.gunYaw(), b.gunYaw())
            && java.util.Arrays.equals(a.gunPitch(), b.gunPitch()) && a.shots().length == 0 && b.shots().length == 0
            && java.util.Arrays.equals(a.riders(), b.riders()) && a.hull() == b.hull() && a.sinking() == b.sinking() && a.hits() == 0
            && b.hits() == 0;
    }

    public boolean known() {
        return !this.states.isEmpty() && !Double.isNaN(this.clock);
    }

    public State newest() {
        return this.states.isEmpty() ? null : this.states.get(this.states.size() - 1);
    }

    /** One client tick: the clock runs on, leaning toward its mark. False until a state is known. */
    public boolean advance() {
        if (this.states.isEmpty()) {
            return false;
        }
        double mark = this.states.get(this.states.size() - 1).tick() - DELAY;
        if (Double.isNaN(this.clock) || Math.abs(mark - this.clock) > SNAP) {
            this.clock = mark;
        } else {
            this.clock += Math.max(0.0, Math.min(2.0, 1.0 + LEAN * (mark - this.clock)));
        }
        // what is too old to be needed again
        while (this.states.size() > 2 && this.states.get(1).tick() < this.clock - 2.0) {
            this.states.remove(0);
        }
        return true;
    }

    /** The index of the last state at or before {@code t}, -1 if every state is after it. */
    int before(double t) {
        int found = -1;
        for (int i = 0; i < this.states.size(); i++) {
            if (this.states.get(i).tick() <= t) {
                found = i;
            } else {
                break;
            }
        }
        return found;
    }

    /** The state that holds at {@code t} (the last at or before it, else the first). */
    public State at(double t) {
        if (this.states.isEmpty()) {
            return null;
        }
        int i = before(t);
        return this.states.get(Math.max(0, i));
    }

    /** Her frame at {@code t}, into {@code out}; false if nothing is known. */
    public boolean frame(double t, Frame out) {
        if (this.states.isEmpty()) {
            return false;
        }
        int i = before(t);
        if (i < 0) {
            State s = this.states.get(0);
            out.set(s.x(), s.y(), s.z(), s.yaw());
            return true;
        }
        State a = this.states.get(i);
        if (i + 1 < this.states.size()) {
            State b = this.states.get(i + 1);
            double u = (t - a.tick()) / (double) (b.tick() - a.tick());
            out.set(a.x() + (b.x() - a.x()) * u, a.y() + (b.y() - a.y()) * u, a.z() + (b.z() - a.z()) * u, a.yaw() + (b.yaw() - a.yaw()) * u);
            return true;
        }
        // past the newest: carried on by her way for a little
        double dt = Math.min(COAST, t - a.tick());
        double yaw = a.yaw() + a.yawRate() * dt;
        double mid = a.yaw() + a.yawRate() * dt * 0.5;
        out.set(a.x() - Math.sin(mid) * a.speed() * dt, a.y(), a.z() + Math.cos(mid) * a.speed() * dt, yaw);
        return true;
    }

    /**
     * Someone aboard at {@code t} (between the two states about it), into out: x, y, z, yaw, head, body, pitch; false if no state about
     * {@code t} has them.
     */
    public boolean rider(int id, double t, float[] out) {
        if (this.states.isEmpty()) {
            return false;
        }
        int i = Math.max(0, before(t));
        Rider a = find(this.states.get(i), id);
        Rider b = i + 1 < this.states.size() ? find(this.states.get(i + 1), id) : null;
        if (a == null && b == null) {
            return false;
        }
        if (a == null || b == null) {
            Rider r = a != null ? a : b;
            put(r, r, 0.0F, out);
            return true;
        }
        long ta = this.states.get(i).tick();
        long tb = this.states.get(i + 1).tick();
        put(a, b, (float) Math.max(0.0, Math.min(1.0, (t - ta) / (double) (tb - ta))), out);
        return true;
    }

    static Rider find(State s, int id) {
        for (Rider r : s.riders()) {
            if (r.id() == id) {
                return r;
            }
        }
        return null;
    }

    static void put(Rider a, Rider b, float u, float[] out) {
        out[0] = a.x() + (b.x() - a.x()) * u;
        out[1] = a.y() + (b.y() - a.y()) * u;
        out[2] = a.z() + (b.z() - a.z()) * u;
        out[3] = angle(a.yaw(), b.yaw(), u);
        out[4] = angle(a.head(), b.head(), u);
        out[5] = angle(a.body(), b.body(), u);
        out[6] = a.pitch() + (b.pitch() - a.pitch()) * u;
    }

    /** Degrees between two, the short way. */
    static float angle(float a, float b, float u) {
        float d = (b - a) % 360.0F;
        if (d > 180.0F) {
            d -= 360.0F;
        } else if (d < -180.0F) {
            d += 360.0F;
        }
        return a + d * u;
    }

    /** The guns fired in the states after {@code from} up to {@code to} (gun indices; each shot once as the clock passes it). */
    public List<Integer> shots(double from, double to) {
        List<Integer> out = new ArrayList<>();
        for (State s : this.states) {
            if (s.tick() > from && s.tick() <= to) {
                for (int g : s.shots()) {
                    out.add(g);
                }
            }
        }
        return out;
    }

    /** Hits her hull took in the states after {@code from} up to {@code to}. */
    public int hits(double from, double to) {
        int out = 0;
        for (State s : this.states) {
            if (s.tick() > from && s.tick() <= to) {
                out += s.hits();
            }
        }
        return out;
    }

    /** Everyone aboard in the state that holds at {@code t}. */
    public Rider[] riders(double t) {
        State s = at(t);
        return s == null ? new Rider[0] : s.riders();
    }
}
