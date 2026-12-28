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

/**
 * 4.9.5: how a ship of the fleet sails (pure, the server steps it every tick; the tests too). Her sails are set in steps (-1 backed,
 * 0 furled, 1 to 3 more sail), each with a speed she gathers slowly and loses a little faster; her rudder follows the helm and turns her
 * the more the faster she goes (a little at rest, none at anchor). She lies on the sea's surface: no heave, no pitch, no roll in the
 * frame people walk in (her rocking is drawn only, on her {@code visual} bone, docs/Coordinates.md).
 */
public final class ShipMotion {
    /**
     * Her speed with each sail setting, -1 to 3 (blocks a tick; positive ahead). 6.0.8: a ship under every sail makes the way one sail
     * used to give (0.12, about 2.5 blocks a second for the working rig); her sails between come up to it in steps.
     */
    public static final double[] SAIL_SPEED = {-0.04, 0.0, 0.08, 0.10, 0.12};
    public static final int SAILS_MIN = -1;
    public static final int SAILS_MAX = 3;
    /**
     * Speed gathered and lost a tick (blocks a tick a tick); at anchor she is brought up hard. 6.0.8: with her slower sails, full sail
     * gathered in about three and a half seconds and lost in two.
     */
    public static final double ACCEL = 0.0018;
    public static final double DECEL = 0.003;
    public static final double ANCHOR_DECEL = 0.02;
    /** Her fastest turn (radians a tick, at full speed or more) and the share of it she has at rest. */
    public static final double MAX_TURN = Math.toRadians(1.2);
    public static final double REST_TURN = 0.25;
    /** The speed her full turn needs (blocks a tick): her full sail's. */
    public static final double TURN_SPEED = 0.12;
    /** The rudder's travel a tick (of its full -1..1) and how fast her turn follows it. */
    public static final double RUDDER_RATE = 0.1;
    public static final double TURN_EASE = 0.15;
    /** At anchor her turn is stopped as hard as her way. */
    public static final double ANCHOR_EASE = 0.5;

    public int sails;
    public boolean anchored = true;
    /** Ahead (blocks a tick, negative astern). */
    public double speed;
    /** -1 hard to port, +1 hard to starboard. */
    public double rudder;
    /** Her turn (radians a tick; positive to starboard, Minecraft's yRot growing). */
    public double yawRate;

    /**
     * 5.0.4: her rig's handling (the shipyard catalog's factors: sail area, mast mass, turn response; the starters' topsail 1.16, 1.09,
     * 0.96): her way under sail grows as the root of her sail area, she gathers it as her sail area over her mast's mass, and turns by
     * her turn response. The working rig is 1, 1, 1.
     */
    public double speedFactor = 1.0;
    public double accelFactor = 1.0;
    public double turnFactor = 1.0;

    /** Her rig's factors ({@code {sail area, mast mass, turn response, extra height}}; null: the working rig's). */
    public void rig(double[] factors) {
        double sail = factors == null ? 1.0 : Math.max(0.5, Math.min(2.0, factors[0]));
        double mass = factors == null ? 1.0 : Math.max(0.5, Math.min(2.0, factors[1]));
        double turn = factors == null ? 1.0 : Math.max(0.5, Math.min(2.0, factors[2]));
        this.speedFactor = Math.sqrt(sail);
        this.accelFactor = sail / mass;
        this.turnFactor = turn;
    }

    /**
     * 5.2.3: her hull shell's handling over her rig's (fleet/ShipType.Shell: her way under sail and her turn as factors, between a half
     * and twice), set after {@link #rig}.
     */
    public void shell(double speed, double turn) {
        this.speedFactor *= Math.max(0.5, Math.min(2.0, speed));
        this.turnFactor *= Math.max(0.5, Math.min(2.0, turn));
    }

    /** Sails a step up (more sail) or down; false if already at the end. */
    public boolean setSails(int step) {
        int next = Math.max(SAILS_MIN, Math.min(SAILS_MAX, this.sails + step));
        boolean changed = next != this.sails;
        this.sails = next;
        return changed;
    }

    /** The share of her way left while something holds her back ({@link #SLOWED}: the Slow fruit's photons), else 1. */
    public double drag = 1.0;
    public static final double SLOWED = 0.1;

    /** The trade wind in her sails (fleet/TradeWind): how many times her full sail's way, 1 near land and in a fight. */
    public double wind = 1.0;

    /** Her way under full sail with no trade wind (blocks a tick). */
    public double full() {
        return SAIL_SPEED[SAIL_SPEED.length - 1] * this.speedFactor;
    }

    /** One tick of the helm ({@code steer}: -1 port, +1 starboard, 0 the rudder let go back amidships) and of her way. */
    public void step(int steer) {
        double target = this.anchored ? 0.0 : SAIL_SPEED[this.sails - SAILS_MIN] * this.speedFactor * this.drag
            * (this.sails == SAILS_MAX ? this.wind : 1.0);
        boolean slowing = Math.abs(target) < Math.abs(this.speed) || (this.speed != 0.0 && Math.signum(target) != Math.signum(this.speed));
        double rate = this.anchored || slowing && this.drag < 1.0 ? ANCHOR_DECEL : slowing ? DECEL : ACCEL * this.accelFactor;
        this.speed += Math.max(-rate, Math.min(rate, target - this.speed));
        double want = Math.max(-1, Math.min(1, steer));
        this.rudder += Math.max(-RUDDER_RATE, Math.min(RUDDER_RATE, want - this.rudder));
        double turn = 0.0;
        if (!this.anchored) {
            double share = REST_TURN + (1.0 - REST_TURN) * Math.min(1.0, Math.abs(this.speed) / TURN_SPEED);
            turn = this.rudder * MAX_TURN * this.turnFactor * this.drag * share * (this.speed < -1e-4 ? -1.0 : 1.0);
        }
        this.yawRate += (turn - this.yawRate) * (this.anchored ? ANCHOR_EASE : TURN_EASE);
        if (Math.abs(this.yawRate) < 1e-7 && turn == 0.0) {
            this.yawRate = 0.0;
        }
        if (Math.abs(this.speed) < 1e-6 && target == 0.0) {
            this.speed = 0.0;
        }
    }

    /** Where her way takes her from {@code from} in one tick, into {@code to} (along her heading halfway through her turn). */
    public void advance(Frame from, Frame to) {
        double mid = from.yaw + this.yawRate * 0.5;
        to.set(from.x - Math.sin(mid) * this.speed, from.y, from.z + Math.cos(mid) * this.speed, from.yaw + this.yawRate);
    }

    /** She is still: no way on and no turn. */
    public boolean still() {
        return this.speed == 0.0 && this.yawRate == 0.0;
    }
}
