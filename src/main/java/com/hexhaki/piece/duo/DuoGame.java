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
package com.hexhaki.piece.duo;

import java.util.ArrayList;
import java.util.List;

/**
 * Two at a decoration (pure): the player's keys against {@link Duo}'s moves, one flowing into the next, and what comes of them. Each warms
 * the two of them, more when it is not the one just before, most of all when it is what the partner wishes for just then; nothing is ever
 * lost by it. The player's own screen and the server each run one, so that a key answers at once; everybody else's follows the server's.
 */
public final class DuoGame {
    /** To the piece and into the first pose, both of them; and out of it again (ticks). */
    public static final int INTRO = 24;
    public static final int OUTRO = 20;
    /** A key is heard from here on. */
    static final int READY = 16;
    /** Between one wish and the next, and as much again at the most; how long one waits (ticks). */
    static final int WISHES = 130;
    public static final int WAITS = 260;
    static final double WARMS = 0.075;
    static final double AGAIN = 0.02;
    static final double GRANTS = 0.17;
    static final double HELD = 0.0012;
    /** The tick a flower changes hands, or is tucked in; the tick a slice is bitten into. */
    public static final int TAKEN = 20;
    public static final int BITTEN = 19;
    /** So many bites and the slice is gone; there is another. */
    public static final int BITES = 4;

    /** What has come of it since the last look. */
    public enum Event {
        BEGAN, WISHED, GRANTED, WARMED, FULL, OVER
    }

    public final Duo scene;
    public final int seed;
    /** Which side of the player the partner is on, seen toward the piece (1: the right). */
    public final int side;
    private int since;
    private int gone = -1;
    private DuoMove move = DuoMove.NONE;
    private DuoMove next = DuoMove.NONE;
    private DuoMove last = DuoMove.NONE;
    private boolean nextHeld;
    private int age;
    private int end;
    private boolean held;
    private double warmth;
    private boolean full;
    private DuoMove wish = DuoMove.NONE;
    private int wished;
    private int wishes;
    private int nextWish;
    /** The flower in their hair, the one they were given; how much of the player's slice and of theirs is eaten. */
    private boolean tucked;
    private boolean given;
    private int mine;
    private int theirs;
    /** How high over the floor the piece is that they reach to (blocks). */
    public double high = 0.98;
    private boolean follows;
    private final List<Event> events = new ArrayList<>();

    public DuoGame(Duo scene, int seed, int side) {
        this.scene = scene;
        this.seed = seed;
        this.side = side;
        this.nextWish = 70 + Math.floorMod(seed, 50);
    }

    /** A player's own copy: the moves begin with their keys, the hearts and the wishes are as the server says ({@link #heard}). */
    public DuoGame follows() {
        this.follows = true;
        return this;
    }

    /** The server's word to such a copy: the hearts, what the partner wishes for and since how long. */
    public void heard(double warmth, DuoMove wish, int waited) {
        this.warmth = warmth;
        this.wish = wish;
        this.wished = this.since - waited;
    }

    /** How long the wish has waited (ticks). */
    public int waited() {
        return this.wish == DuoMove.NONE ? 0 : this.since - this.wished;
    }

    /** One tick on. */
    public void tick() {
        this.since++;
        if (this.gone >= 0) {
            if (++this.gone == OUTRO) {
                this.events.add(Event.OVER);
            }
        }
        if (this.move != DuoMove.NONE) {
            this.age++;
            if (this.held && this.age + 1 >= this.end && this.end < this.move.most) {
                this.end = this.age + 2;
            }
            this.comes();
            if (this.age >= this.end + DuoMove.OUT) {
                this.last = this.move;
                this.move = DuoMove.NONE;
                this.held = false;
                if (this.next != DuoMove.NONE && this.gone < 0) {
                    this.begin(this.next, this.nextHeld);
                }
                this.next = DuoMove.NONE;
            }
        }
        this.wishing();
    }

    /** What the move does as it goes. */
    private void comes() {
        if (this.age == TAKEN && this.move == DuoMove.TUCK) {
            this.tucked = true;
        }
        if (this.age == TAKEN && this.move == DuoMove.GIVE) {
            this.given = true;
        }
        if (this.age == BITTEN && this.move == DuoMove.FEED) {
            this.mine = this.mine % BITES + 1;
        }
        if (this.age == BITTEN && this.move == DuoMove.FED) {
            this.theirs = this.theirs % BITES + 1;
        }
        if (this.age == 1) {
            // a slice eaten up is a new one by the time a hand comes with it
            if (this.mine >= BITES) {
                this.mine = 0;
            }
            if (this.theirs >= BITES) {
                this.theirs = 0;
            }
        }
        if (this.held && this.age > this.move.least) {
            this.warm(HELD);
        }
        if (this.age == this.move.least) {
            this.events.add(Event.WARMED);
            this.warm(this.move == this.last ? AGAIN : WARMS);
        }
        if (this.age == Math.min(this.move.least, 30) && this.move == this.wish) {
            this.wish = DuoMove.NONE;
            this.nextWish = this.since + this.pause();
            this.events.add(Event.GRANTED);
            this.warm(GRANTS);
        }
    }

    private void wishing() {
        if (this.follows) {
            return;
        }
        if (this.gone >= 0) {
            this.wish = DuoMove.NONE;
        } else if (this.wish != DuoMove.NONE) {
            if (this.since - this.wished > WAITS && this.move != this.wish) {
                this.wish = DuoMove.NONE;
                this.nextWish = this.since + this.pause();
            }
        } else if (this.since >= this.nextWish && this.move == DuoMove.NONE) {
            int at = Math.floorMod(this.seed * 31 + this.wishes * 7 + this.wishes * this.wishes * 3, Duo.LEAVE);
            DuoMove what = this.scene.move(at);
            this.wish = what == this.last ? this.scene.move((at + 1) % Duo.LEAVE) : what;
            this.wished = this.since;
            this.wishes++;
            this.events.add(Event.WISHED);
        }
    }

    private int pause() {
        return WISHES + Math.floorMod(this.seed * 17 + this.wishes * 53, WISHES);
    }

    private void warm(double by) {
        if (this.follows) {
            return;
        }
        this.warmth = Math.min(1.0, this.warmth + by);
        if (this.warmth >= 1.0 && !this.full) {
            this.full = true;
            this.events.add(Event.FULL);
        }
    }

    /** A key: {@code what} begins, or comes next; false if it is not to be done now. */
    public boolean press(DuoMove what) {
        if (this.gone >= 0 || this.since < READY || !this.scene.has(what)) {
            return false;
        }
        if (this.move == DuoMove.NONE) {
            this.begin(what, true);
            return true;
        }
        if (what == this.move && this.age < this.end) {
            this.held = true;
            return true;
        }
        this.next = what;
        this.nextHeld = true;
        if (!this.held && this.age >= this.move.least) {
            this.end = Math.min(this.end, this.age);
        }
        return true;
    }

    /** The key of {@code what} let go. */
    public void let(DuoMove what) {
        if (what == this.next) {
            this.nextHeld = false;
        }
        if (what == this.move && this.held) {
            this.held = false;
            this.end = Math.max(this.move.least, Math.min(this.end, this.age));
        }
    }

    private void begin(DuoMove what, boolean held) {
        this.move = what;
        this.age = 0;
        this.end = what.least;
        this.held = held && what.most > 0;
        this.events.add(Event.BEGAN);
    }

    /** It ends: whatever goes on now fades out with it. */
    public void leave() {
        if (this.gone < 0) {
            this.gone = 0;
            this.held = false;
            this.next = DuoMove.NONE;
            this.end = Math.min(this.end, this.age);
        }
    }

    /** As the server has it. */
    public void put(int since, int gone, DuoMove move, int age, int end, int flags, double warmth) {
        this.since = since;
        this.gone = gone;
        this.move = move;
        this.age = age;
        this.end = end;
        this.tucked = (flags & 1) != 0;
        this.given = (flags & 2) != 0;
        this.mine = flags >> 2 & 7;
        this.theirs = flags >> 5 & 7;
        this.warmth = warmth;
        this.wish = DuoMove.NONE;
        this.nextWish = Integer.MAX_VALUE;
    }

    public int flags() {
        return (this.tucked ? 1 : 0) | (this.given ? 2 : 0) | this.mine << 2 | this.theirs << 5;
    }

    public List<Event> events() {
        List<Event> out = new ArrayList<>(this.events);
        this.events.clear();
        return out;
    }

    public int since() {
        return this.since;
    }

    /** Ticks since it began to end, -1 while it goes on. */
    public int gone() {
        return this.gone;
    }

    public boolean over() {
        return this.gone >= OUTRO;
    }

    public DuoMove move() {
        return this.move;
    }

    public int age() {
        return this.age;
    }

    public int end() {
        return this.end;
    }

    public boolean held() {
        return this.held;
    }

    public double warmth() {
        return this.warmth;
    }

    /** What the partner wishes for just now ({@link DuoMove#NONE}: nothing), and how much longer (0 to 1). */
    public DuoMove wish() {
        return this.wish;
    }

    public double wishLeft() {
        return this.wish == DuoMove.NONE ? 0.0 : Math.max(0.0, 1.0 - (this.since - this.wished) / (double) WAITS);
    }

    public boolean tucked() {
        return this.tucked;
    }

    public boolean given() {
        return this.given;
    }

    /** Bites out of the player's slice, and out of the partner's. */
    public int mine() {
        return this.mine;
    }

    public int theirs() {
        return this.theirs;
    }
}
