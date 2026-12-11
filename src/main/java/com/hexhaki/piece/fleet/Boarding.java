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
 * 5.4.9 (the owner: "a ladder or something to climb into the ship. Because the player is, if he's a fruit user, like getting into the ship
 * is going to be really frustrating ... a rope that it serves as the grappling hook only for the ship ... pretty much like the harpoon for
 * the catching crates, but ... just to get into the ship"): the boarding hook's rules, pure. fleet/BoardingHook flies and bites,
 * client/fleet/BoardingClient draws its thrower in; FleetTests.boarding runs a body through her own collision with these very steps.
 *
 * <p>Thrown on its rope ({@link #SPEED}, falling as it goes), it takes only on a ship ({@link #hit}: her hull's side, or her deck within
 * her rails' band), any ship afloat, one's own or another's; the world's blocks never hold it (it clatters off and its rope is drawn back).
 * Once it bites, its thrower is drawn up along her side to over her rail where it bit ({@link #over}: off her side, clear above her deck),
 * then in over her deck to straight above her nearest floor there ({@link #landing}) and down onto it, where her deck takes them as it
 * takes anyone. The way rises from
 * where they were to over her rail and only then comes down onto her deck: never into the sea (a fruit user hanging on it stays dry),
 * and her solids stop them as they stop anyone walking (never through her hull). Its rope parts beyond {@link #LINE}, when its thrower
 * lets go of the hook, or after {@link #LIFE}; a pull lasts at most {@link #PULL_TICKS}.
 */
public final class Boarding {
    /** Thrown this fast (blocks a tick), falling this much a tick a tick, with the air's drag. */
    public static final double SPEED = 1.6;
    public static final double GRAVITY = 0.05;
    public static final double DRAG = 0.99;
    /** Its rope's length (blocks). */
    public static final double LINE = 32.0;
    /** How long it is out, flying or waiting (ticks). */
    public static final int LIFE = 600;
    /** How fast its thrower is drawn (blocks a tick) and the longest a pull lasts (ticks: under the 80 a server lets one off the ground). */
    public static final double PULL = 0.85;
    public static final int PULL_TICKS = 70;
    /** Over her rail: this far over her deck's top (blocks: her bulwarks and rails stand lower), and this far off her side. */
    public static final double CLEAR = 2.0;
    public static final double OFF = 0.6;
    /** A waypoint is reached within this (blocks). */
    public static final double ARRIVE = 0.5;
    /** Her floor where one lands is looked for within this of where it bit (blocks across). */
    public static final double REACH = 9.0;
    /** The boardings it makes before it breaks. */
    public static final int USES = 96;
    /** Over her deck, it stops above its landing within this before it comes straight down (blocks across). */
    public static final double ABOVE = 0.15;
    /**
     * 5.8.0: within this of her bounds (blocks; the server takes a word within 3, fleet/FleetServer.said) one on her rope is on her: told
     * to the server as their place on her and carried with her as anyone aboard ({@link #near}).
     */
    public static final double NEAR = 2.5;
    /** The phases of a pull: rising to over her rail, across over her deck to above its landing, down onto it, there. */
    public static final int RISING = 0;
    public static final int IN = 1;
    public static final int DOWN = 2;
    public static final int THERE = 3;

    private Boarding() {
    }

    /**
     * Where a flight from {@code from} to {@code to} (her frame) first meets her: her hull's side or bottom, or her deck within her rails'
     * band ({@link ShipType#BAND_ABOVE} over it); null if it misses her. Sampled every {@code step} blocks along it.
     */
    public static double[] hit(ShipType t, double[] from, double[] to, double step) {
        double dx = to[0] - from[0];
        double dy = to[1] - from[1];
        double dz = to[2] - from[2];
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        int n = Math.max(1, (int) Math.ceil(length / step));
        for (int i = 0; i <= n; i++) {
            double f = (double) i / n;
            double x = from[0] + dx * f;
            double y = from[1] + dy * f;
            double z = from[2] + dz * f;
            if (y <= t.deckY + ShipType.BAND_ABOVE && t.inside(x, y, z, 0.0)) {
                return new double[] {x, y, z};
            }
        }
        return null;
    }

    /**
     * Over her rail where it bit at {@code bit} for a landing at {@code land} (her frame): off her side (her beam's side where it bit by
     * her side, else her bow's or stern's end), {@link #CLEAR} over her deck and over the landing's own floor (a raised forecastle's or
     * quarterdeck's), or where it bit if higher.
     */
    public static double[] over(ShipType t, double[] bit, double[] land) {
        double half = t.halfWidth(bit[2], Math.min(bit[1], t.deckY));
        double ox;
        double oz;
        if (half > 0.0 && Math.abs(bit[0]) >= half - 1.0) {
            ox = Math.signum(bit[0]) == 0.0 ? 1.0 : Math.signum(bit[0]);
            oz = 0.0;
        } else {
            ox = 0.0;
            oz = Math.signum(bit[2]) == 0.0 ? 1.0 : Math.signum(bit[2]);
        }
        double y = Math.max(Math.max(t.deckY, land[1]) + CLEAR, bit[1]);
        return new double[] {bit[0] + ox * OFF, y, bit[2] + oz * OFF};
    }

    /**
     * Where one boarding at {@code bit} lands (her frame): her walking graph's floor nearest it across ({@code nav}; null while it is
     * being built), on her weather deck or any deck raised over it (never her hold, her cabins' floors under their roofs), within her
     * sides (5.8.0: her graph also holds the lip of her outer planking outside her bulwarks, a couple of hundredths wide: one set down
     * there stood outside her rail, and a step off it fell into the pocket under it), whose way in is
     * open: nothing of hers ({@code solver}, her own collision) in the column from that floor up to over her rail, nor along the way in
     * across at that height. Else her deck straight in from it.
     */
    public static double[] landing(ShipType t, DeckNav nav, DeckSolver solver, double[] bit) {
        if (nav != null) {
            int n = nav.size();
            Integer[] order = new Integer[n];
            int m = 0;
            for (int i = 0; i < n; i++) {
                double dx = nav.nx[i] - bit[0];
                double dz = nav.nz[i] - bit[2];
                if (nav.ny[i] >= t.deckY - 0.5 && dx * dx + dz * dz <= REACH * REACH && t.inside(nav.nx[i], nav.ny[i], nav.nz[i], -DeckNav.W)) {
                    order[m++] = i;
                }
            }
            Integer[] near = java.util.Arrays.copyOf(order, m);
            java.util.Arrays.sort(near, java.util.Comparator.comparingDouble(i -> (nav.nx[i] - bit[0]) * (nav.nx[i] - bit[0])
                + (nav.nz[i] - bit[2]) * (nav.nz[i] - bit[2])));
            for (int i : near) {
                double[] land = {nav.nx[i], nav.ny[i] + 0.001, nav.nz[i]};
                if (open(t, solver, bit, land)) {
                    return land;
                }
            }
        }
        return new double[] {bit[0] * 0.66, t.deckY + 0.05, bit[2] * 0.9};
    }

    /**
     * Whether the way in to {@code land} from over her rail at {@code bit} is clear of her: a body run through her own collision as it
     * moves ({@code solver}: her rails raised as they are to anyone walking), from over her rail (and from every side of it a rise may end
     * at) across and down by the very steps of a pull ({@link #pull}), reaches it.
     */
    static boolean open(ShipType t, DeckSolver solver, double[] bit, double[] land) {
        double[] over = over(t, bit, land);
        // from over her rail, and from wherever within ARRIVE of it a rise may end
        double e = ARRIVE * 0.9;
        double[][] starts = {{0.0, 0.0}, {e, 0.0}, {-e, 0.0}, {0.0, e}, {0.0, -e}};
        for (double[] d : starts) {
            double[] from = {over[0] + d[0], over[1], over[2] + d[1]};
            if (!reaches(t, solver, from, over, land)) {
                return false;
            }
        }
        return true;
    }

    /** Whether a body from {@code from} (over her rail), pulled across and down by {@link #pull}, reaches {@code land}. */
    static boolean reaches(ShipType t, DeckSolver solver, double[] from, double[] over, double[] land) {
        if (solver.penetration(t, from[0], from[1], from[2], DeckNav.W, DeckNav.H) > 0.02) {
            return false;
        }
        DeckSolver.Result r = new DeckSolver.Result();
        double[] at = from.clone();
        double[] v = new double[3];
        int phase = IN;
        boolean ground = false;
        for (int tick = 0; tick < PULL_TICKS; tick++) {
            phase = pull(at, over, land, phase, v);
            if (phase == THERE) {
                return true;
            }
            solver.move(t, at[0], at[1], at[2], DeckNav.W, DeckNav.H, v[0], v[1], v[2], ground, DeckNav.STEP, r);
            if (Math.abs(r.dx) + Math.abs(r.dy) + Math.abs(r.dz) < 1e-4) {
                return false; // caught on something of hers
            }
            at[0] += r.dx;
            at[1] += r.dy;
            at[2] += r.dz;
            ground = r.landed;
        }
        return false;
    }

    /**
     * One tick of a pull: the thrower's feet {@code at}, drawn toward {@code over} while {@link #RISING}, then across at that height to
     * straight above {@code land} ({@link #IN}), then straight down onto it ({@link #DOWN}), so nothing on her deck beside the landing (a
     * thwart, a gun) is ever come down on: this tick's way into out[0..2] (blocks, the frame they are given in) and the phase after it
     * ({@link #THERE}: landed, nothing drawn).
     */
    public static int pull(double[] at, double[] over, double[] land, int phase, double[] out) {
        out[0] = 0.0;
        out[1] = 0.0;
        out[2] = 0.0;
        if (phase == RISING) {
            double across = Math.hypot(over[0] - at[0], over[2] - at[2]);
            if (dist(at, over) < ARRIVE || at[1] >= over[1] - 0.1 && across < ARRIVE) {
                phase = IN;
            }
        }
        double toLand = Math.hypot(land[0] - at[0], land[2] - at[2]);
        if (phase == IN && toLand < ABOVE) {
            phase = DOWN;
        }
        if (phase == DOWN && Math.abs(land[1] - at[1]) < 0.6 && toLand < ARRIVE) {
            return THERE;
        }
        if (phase == THERE) {
            return THERE;
        }
        double[] to = waypoint(at, over, land, phase);
        double d = dist(at, to);
        if (d < 1e-6) {
            return phase;
        }
        double speed = Math.min(PULL, d);
        out[0] = (to[0] - at[0]) / d * speed;
        out[1] = (to[1] - at[1]) / d * speed;
        out[2] = (to[2] - at[2]) / d * speed;
        return phase;
    }

    /**
     * 5.8.0: one tick of a pull as its thrower's client makes it on a ship under way (client/fleet/BoardingClient, once she has sailed
     * this tick: {@code before} her frame a tick ago, {@code now} her frame now). The pull is {@link #pull} in her own frame, {@code over}
     * and {@code land} hers: whether they are over her rail or above their landing yet is measured on her, never in the world, where
     * those points sail on half a block a tick and more on her (a ship at her fastest, the ends of a long one turning), so a thrower
     * there was never "arrived" and hung by her rail till let go into the sea. Their feet at (x, y, z): in her frame now if she carried
     * them this tick ({@code carried}: aboard, or on her rope {@link #near} her), else as she left them, in her frame a tick ago (on her
     * rope farther off, they are dragged on with her: her own way at them is in the way given). Into {@code out}: this tick's way
     * (world, out[0..2]) and how far
     * the waypoint is, on her (out[3], for the snag rule); the phase after ({@link #THERE}: landed, nothing drawn).
     */
    public static int follow(Frame before, Frame now, boolean carried, double x, double y, double z, double[] over, double[] land, int phase,
                             double[] out) {
        double[] at = new double[3];
        (carried ? now : before).toLocal(x, y, z, at);
        int next = pull(at, over, land, phase, out);
        if (next == THERE) {
            out[3] = 0.0;
            return THERE;
        }
        out[3] = dist(at, waypoint(at, over, land, next));
        double[] w = new double[3];
        now.toWorld(at[0] + out[0], at[1] + out[1], at[2] + out[2], w);
        out[0] = w[0] - x;
        out[1] = w[1] - y;
        out[2] = w[2] - z;
        return next;
    }

    /**
     * 5.8.0: whether one on her rope at (x, y, z) (her frame) is near her ({@link #NEAR}): from there on they are on her word and carried
     * with her as anyone aboard (client/fleet/BoardingClient.hanging), the pull alone their own way through her solids, the server
     * taking their moves on her as it takes anyone's aboard (its own view of her is a few ticks ahead of their client's: in the world,
     * a move up her bow as she sails on to them met her there on the server, and was put back).
     */
    public static boolean near(ShipType t, double x, double y, double z) {
        return x > t.minX - NEAR && x < t.maxX + NEAR && z > t.minZ - NEAR && z < t.maxZ + NEAR && y > t.minY - NEAR && y < t.maxY + NEAR;
    }

    /** Where a pull in {@code phase} heads now: over her rail, above the landing (at least as high as over her rail), the landing. */
    public static double[] waypoint(double[] at, double[] over, double[] land, int phase) {
        return phase == RISING ? over : phase == IN ? new double[] {land[0], Math.max(over[1], at[1]), land[2]} : land;
    }

    static double dist(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }
}
