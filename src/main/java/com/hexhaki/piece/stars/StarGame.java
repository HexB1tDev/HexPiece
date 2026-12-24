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
package com.hexhaki.piece.stars;

import com.hexhaki.piece.dragon.FireMesh;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * A night of watching the stars with one's partner, as a game of two (pure, tested; run by server/StarServer, followed by
 * client/cosy/StarFx). The partner points out three figures, one after the other ({@link StarFigure}): each lights up for a moment, and the
 * player draws it after them from star to star; then they tell what they know of it. The fourth is nobody's yet: the player draws one of
 * their own and the partner names it ({@link OwnStars}); a couple who has one finds it again. Then a shower of falling stars. Now and then
 * one falls between: whoever is quick makes a wish. Nothing can be lost: whoever is stuck is shown it again, and helped in the end.
 */
public final class StarGame {
    public enum Phase {
        /** They lie down and look up. */
        ARRIVE,
        /** The partner shows a figure; the player draws it; the partner tells of it. */
        SHOW, TRACE, TOLD,
        /** Their own: drawn, and named; or found again. */
        DRAW, NAMED, REMEMBER,
        /** The falling stars; and then as long as they like. */
        SHOWER, FREE;

        public static Phase byOrdinal(int ordinal) {
            Phase[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : FREE;
        }
    }

    /** Whether there are stars at {@code time} of the day. */
    public static boolean dark(long time) {
        long of = Math.floorMod(time, 24_000L);
        return of >= 13_100L && of <= 22_700L;
    }

    /** What came of a tick or a key: the server has the partner speak of it (stars/StarLines). */
    public enum Event {
        SHOW, STUCK, HELPED, TRACED, DRAW, NAMED, REMEMBER, SHOWER, FREE,
        /** One falls; a wish made in time. */
        FALLS, WISHED
    }

    /** One falling star: which, how far it has come (0..1), where it starts and where it goes (degrees: to the right of ahead, up; the way it falls). */
    public record Fall(int id, double age, double yaw, double up, double way) {
    }

    public static final int ROUNDS = 3;
    static final int ARRIVES = 100;
    static final int SHOWS = 120;
    static final int TELLS = 170;
    static final int NAMES = 170;
    static final int SHOWERS = 280;
    /** No star joined for so long (ticks): shown again; then done together. */
    static final int STUCK = 460;
    static final int HELPS = 1_100;
    /** So long without a figure of their own drawn: another night, then. */
    static final int WAITS = 2_400;
    /** A star falls over so many ticks, and a wish is in time for so many more. */
    public static final int FALLS = 24;
    static final int LATE = 18;
    /** From this number on: the shower's. */
    static final int SHOWERED = 1_000;
    static final int EVERY = 7;

    private final int seed;
    private final StarFigure[] order;
    private final boolean own;
    private Phase phase = Phase.ARRIVE;
    private int at;
    private int since;
    private int index;
    private int reached;
    private boolean back;
    private int still;
    private int shower = -1;
    private int wished = -1;
    private final List<Event> events = new ArrayList<>();

    /** {@code own}: they have a figure of their own already. */
    public StarGame(int seed, boolean own) {
        this.seed = seed;
        this.own = own;
        List<StarFigure> all = new ArrayList<>(List.of(StarFigure.values()));
        java.util.Collections.shuffle(all, new Random(seed));
        this.order = all.toArray(new StarFigure[0]);
    }

    // ------------------------------------------------------------------------------------------------------ the player's hand

    /** Which star would go on with the stroke of the figure shown (-1: either end of it, or none). */
    public int next() {
        int[] path = this.figure().path;
        if (this.phase != Phase.TRACE || this.reached == 0 || this.reached >= path.length) {
            return this.phase == Phase.TRACE && this.reached == 0 ? path[0] : -1;
        }
        return path[this.back ? path.length - 1 - this.reached : this.reached];
    }

    /** The hand comes to {@code star} of the figure; whether the stroke goes on to it. It can be drawn from either end, and round either way. */
    public boolean trace(int star) {
        if (this.phase != Phase.TRACE) {
            return false;
        }
        int[] path = this.figure().path;
        int last = path.length - 1;
        if (this.reached == 0) {
            if (star != path[0] && star != path[last]) {
                return false;
            }
            this.back = star != path[0];
        } else if (this.reached == 1 && path[0] == path[last]) {
            if (star != path[1] && star != path[last - 1]) {
                return false;
            }
            this.back = star != path[1];
        } else if (star != this.next()) {
            return false;
        }
        this.reached++;
        this.still = 0;
        if (this.reached == path.length) {
            this.go(Phase.TOLD);
            this.events.add(Event.TRACED);
        }
        return true;
    }

    /** They have drawn one of their own; whether it is one. */
    public boolean drawn(byte[] path) {
        if (this.phase != Phase.DRAW || !OwnStars.drawn(path)) {
            return false;
        }
        this.go(Phase.NAMED);
        this.events.add(Event.NAMED);
        return true;
    }

    /** The player wishes on the star {@code id}; whether it was in time (the word may come {@code slack} ticks late). */
    public boolean wish(int id, int slack) {
        if (id < 0 || id <= this.wished && (id < SHOWERED || this.wished >= SHOWERED) || id >= SHOWERED && this.shower < 0) {
            return false;
        }
        int age = this.at - this.starts(id);
        if (age < -slack || age > FALLS + LATE + slack) {
            return false;
        }
        this.wished = id;
        this.events.add(Event.WISHED);
        return true;
    }

    /** Which star there is to wish on now, or -1. */
    public int wishing() {
        if (this.shower >= 0 && this.at < this.shower + SHOWERS) {
            return this.wished >= SHOWERED || this.at < this.shower + 4 ? -1 : SHOWERED + (this.at - this.shower) / EVERY;
        }
        for (int i = Math.max(0, this.at / GAP - 2); i * GAP <= this.at; i++) {
            int age = this.at - this.starts(i);
            if (i > this.wished && age >= 0 && age <= FALLS + LATE) {
                return i;
            }
        }
        return -1;
    }

    /** Another figure, once there is nothing else going on; whether there is one. */
    public boolean another() {
        if (this.phase != Phase.FREE) {
            return false;
        }
        this.index++;
        this.reached = 0;
        this.back = false;
        this.go(Phase.SHOW);
        this.events.add(Event.SHOW);
        return true;
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    /** A tick goes by. */
    public void tick() {
        this.passes();
        if (this.phase != Phase.SHOWER && this.wishing() >= 0 && this.at == this.starts(this.wishing())) {
            this.events.add(Event.FALLS);
        }
        switch (this.phase) {
            case ARRIVE -> {
                if (this.since >= ARRIVES) {
                    this.go(Phase.SHOW);
                    this.events.add(Event.SHOW);
                }
            }
            case SHOW -> {
                if (this.since >= SHOWS) {
                    this.go(Phase.TRACE);
                }
            }
            case TRACE -> {
                if (++this.still == STUCK) {
                    this.events.add(Event.STUCK);
                } else if (this.still >= HELPS) {
                    this.reached = this.figure().path.length;
                    this.go(Phase.TOLD);
                    this.events.add(Event.HELPED);
                }
            }
            case TOLD -> {
                if (this.since >= TELLS) {
                    this.follows();
                }
            }
            case DRAW -> {
                if (this.since >= WAITS) {
                    this.showers();
                }
            }
            case NAMED, REMEMBER -> {
                if (this.since >= NAMES) {
                    this.showers();
                }
            }
            case SHOWER -> {
                if (this.since >= SHOWERS) {
                    this.go(Phase.FREE);
                    this.events.add(Event.FREE);
                }
            }
            default -> {
            }
        }
    }

    /** Time goes by and nothing else: all there is to do for whoever only follows it. */
    public void passes() {
        this.at++;
        this.since++;
    }

    private void follows() {
        if (this.index + 1 < ROUNDS) {
            this.index++;
            this.reached = 0;
            this.back = false;
            this.go(Phase.SHOW);
            this.events.add(Event.SHOW);
        } else if (this.index + 1 == ROUNDS) {
            this.go(this.own ? Phase.REMEMBER : Phase.DRAW);
            this.events.add(this.own ? Event.REMEMBER : Event.DRAW);
        } else {
            this.go(Phase.FREE);
        }
    }

    private void showers() {
        this.go(Phase.SHOWER);
        this.shower = this.at;
        this.events.add(Event.SHOWER);
    }

    private void go(Phase next) {
        this.phase = next;
        this.since = 0;
        this.still = 0;
    }

    /** What has come of it since the last time. */
    public List<Event> events() {
        List<Event> out = new ArrayList<>(this.events);
        this.events.clear();
        return out;
    }

    // ------------------------------------------------------------------------------------------------------ what falls

    /** One falls about so often (ticks), never two at once. */
    static final int GAP = 330;

    int starts(int id) {
        return id >= SHOWERED ? this.shower + (id - SHOWERED) * EVERY : 150 + id * GAP + (int) (190.0 * FireMesh.rand(this.seed, id + 400));
    }

    /** Every star that falls just now ({@code partial} of a tick on). */
    public List<Fall> falls(double partial) {
        List<Fall> out = new ArrayList<>();
        for (int i = Math.max(0, this.at / GAP - 2); i * GAP <= this.at; i++) {
            this.fall(i, partial, out);
        }
        if (this.shower >= 0) {
            int from = (this.at - this.shower) / EVERY;
            for (int i = Math.max(0, from - FALLS / EVERY - 1); i <= from && i < SHOWERS / EVERY; i++) {
                this.fall(SHOWERED + i, partial, out);
            }
        }
        return out;
    }

    private void fall(int id, double partial, List<Fall> out) {
        double age = (this.at + partial - this.starts(id)) / FALLS;
        if (age < 0.0 || age >= 1.0) {
            return;
        }
        double side = FireMesh.rand(this.seed, id * 3 + 700) < 0.5 ? -1.0 : 1.0;
        out.add(new Fall(id, age, side * (6.0 + 34.0 * FireMesh.rand(this.seed, id * 3 + 701)), 52.0 + 22.0 * FireMesh.rand(this.seed, id * 3 + 702),
            -side * (28.0 + 34.0 * FireMesh.rand(this.seed, id * 3 + 703))));
    }

    // ------------------------------------------------------------------------------------------------------ how it stands

    /** As the server says it is. */
    public void sync(Phase phase, int since, int at, int index, int reached, boolean back, int shower, int wished) {
        this.phase = phase;
        this.since = since;
        this.at = at;
        this.index = index;
        this.reached = reached;
        this.back = back;
        this.shower = shower;
        this.wished = wished;
        this.events.clear();
    }

    /** The figure it is about now, and one before it. */
    public StarFigure figure() {
        return this.figure(this.index);
    }

    public StarFigure figure(int i) {
        return this.order[Math.floorMod(i, this.order.length)];
    }

    public Phase phase() {
        return this.phase;
    }

    public int since() {
        return this.since;
    }

    public int at() {
        return this.at;
    }

    public int index() {
        return this.index;
    }

    /** How many stars of the stroke are joined, and whether it is drawn from its end. */
    public int reached() {
        return this.reached;
    }

    public boolean back() {
        return this.back;
    }

    public int shower() {
        return this.shower;
    }

    public int wished() {
        return this.wished;
    }

    public int seed() {
        return this.seed;
    }

    public boolean own() {
        return this.own;
    }
}
