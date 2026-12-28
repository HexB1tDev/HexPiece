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
package com.hexhaki.piece.mind;

/**
 * One person's fright from its first moment to its last (pure, one step at a time; server/Fear gives it what the person sees and carries out
 * what it says): they stand rooted a moment, run for cover, stop now and then to look back over the shoulder, hide, go to the door and peek
 * out, hide again if it is not over, and in the end come out with care, some of them to the place where it happened. Cornered, they cower.
 *
 * <p>How badly they take it goes by what they met ({@link #NOISE}: a fight near them, {@link #BLOWS}: somebody struck, {@link #DEATH}:
 * somebody killed) and by their {@link Nature}. A fight alone sends them only out of its way, where they turn round and watch it.
 */
public final class Fright {
    /** What they are at. */
    public enum Stage {
        /** Nothing is the matter. */
        CALM,
        /** Rooted to the spot. */
        START,
        /** Running: to the place they know, or away. */
        RUN,
        /** Stopped, turned round: is it coming? */
        LOOK,
        /** Out of sight, down. */
        HIDE,
        /** At the door, one eye round it. */
        PEEK,
        /** On the way out again, slowly, looking about. */
        OUT,
        /** Where it happened, the head bowed. */
        MOURN,
        /** Nowhere to go: down, the arms over the head. */
        COWER;

        /** Whether they are still running from it or hiding from it (not up for a talk, a walk or a game). */
        public boolean afraid() {
            return this != CALM && this != OUT && this != MOURN;
        }
    }

    /** How bad it was. */
    public static final int NOISE = 1;
    public static final int BLOWS = 2;
    public static final int DEATH = 3;

    /**
     * Where they stand as to a hiding place: they know of none, they are on the way to it, they are in it, they are at its door; or they keep
     * behind somebody who stands in its way (mind/Shield).
     */
    public enum Place {
        NONE, WAY, THERE, DOOR, BACKED
    }

    /**
     * What they know at one step.
     *
     * @param now the time (ticks)
     * @param far how far off what they fear is (blocks; {@link #GONE} once it is dead or gone)
     * @param seen whether they see it
     * @param chased whether it comes after them
     * @param stuck whether they cannot get on
     * @param place where they stand as to a hiding place
     */
    public record In(long now, double far, boolean seen, boolean chased, boolean stuck, Place place) {
    }

    public static final double GONE = 1.0e6;
    /** So near and with nowhere to go, they cower; so far off again, they dare to run. */
    static final double CORNERED = 3.4;
    static final double LET_GO = 7.0;
    /** Nearer than this they never stop to look back, and in hiding they are found. */
    static final double NEAR = 9.0;
    static final double FOUND = 5.0;
    /** How far off a fight is watched from; how far one runs from the others in the open. */
    static final double WATCH = 16.0;
    static final double SAFE = 30.0;
    /** In a peek it is still there if it is seen nearer than this. */
    static final double THERE_STILL = 30.0;
    static final int GLANCE = 22;
    static final int PEEK = 58;
    static final int WALK_OUT = 170;
    static final int BOWED = 130;
    /** Whatever happens they are themselves again after so long (ticks). */
    static final int LONGEST = 6000;
    /** A mercy: held cowering so long with nothing done to them, they make a break for it. */
    static final int COWERS = 150;
    /** A fight has gone quiet after so long. */
    static final int QUIET = 100;

    private final Nature nature;
    private Stage stage = Stage.CALM;
    private int level;
    private long since;
    private long begun;
    private long heard;
    private long nextLook;
    private long nextPeek;
    private long arrived = -1;
    private int quiet;
    private boolean mourns;
    /** Until when the sky itself comes down on them ({@link #doom}). */
    private long doomed;
    private int seed;

    public Fright(Nature nature, int seed) {
        this.nature = nature;
        this.seed = seed;
    }

    public Stage stage() {
        return this.stage;
    }

    /** How bad it is (0: nothing). */
    public int level() {
        return this.stage == Stage.CALM ? 0 : this.level;
    }

    /** How long they have been at this stage (ticks). */
    public long at(long now) {
        return now - this.since;
    }

    /** A number of their own between 0 and {@code n} - 1: no two of a crowd do a thing on the same tick. */
    private int own(int n) {
        this.seed = this.seed * 1103515245 + 12345;
        return Math.floorMod(this.seed >>> 8, Math.max(1, n));
    }

    private Stage go(Stage next, long now) {
        this.stage = next;
        this.since = now;
        this.arrived = -1;
        return next;
    }

    /**
     * Something happened: {@code how} bad, {@code far} off; {@code mourned}: someone they would mourn was killed. True if it takes hold of
     * them anew (they were calm, or it is worse than what they were running from).
     */
    public boolean alarm(int how, double far, boolean mourned, long now) {
        boolean anew = this.stage == Stage.CALM || how > this.level;
        this.heard = now;
        this.mourns |= mourned && this.nature.mourns();
        if (this.stage == Stage.CALM) {
            this.level = how;
            this.begun = now;
            this.quiet = 0;
            this.mourns = mourned && this.nature.mourns();
            this.nextLook = now + this.nature.looks() / 2 + this.own(20);
            // a fight is stepped away from; a killing roots them to the spot
            this.go(how >= BLOWS && far > FOUND ? Stage.START : Stage.RUN, now);
            return true;
        }
        this.level = Math.max(this.level, how);
        this.quiet = 0;
        switch (this.stage) {
            case LOOK, OUT, MOURN -> this.go(Stage.RUN, now);
            case HIDE, PEEK -> {
                if (this.stage == Stage.PEEK) {
                    this.go(Stage.HIDE, now);
                }
                this.nextPeek = Math.max(this.nextPeek, now + this.hides() / 2);
            }
            default -> {
            }
        }
        return anew;
    }

    /**
     * A Buster Call over the island they are on, until {@code until}: there is nobody to run from and nothing to watch. They run for a roof and
     * keep under it with no look outside; with no roof to go to they run on and on; and whatever else they were at, a peek, a rest, a grave, is
     * over. True if it takes hold of them anew.
     */
    public boolean doom(long until, long now) {
        boolean anew = now >= this.doomed;
        this.doomed = until;
        if (anew) {
            this.heard = now;
            this.quiet = 0;
            this.mourns = false;
            this.level = Math.max(this.stage == Stage.CALM ? 0 : this.level, BLOWS);
            if (this.stage == Stage.CALM) {
                this.begun = now;
                this.go(Stage.START, now);
            }
        }
        return anew;
    }

    /** One step of theirs while it lasts. */
    private Stage doomed(In in, long now) {
        boolean roof = in.place() == Place.THERE || in.place() == Place.DOOR;
        switch (this.stage) {
            case START -> {
                if (now - this.since >= this.nature.freeze()) {
                    return this.go(Stage.RUN, now);
                }
            }
            case RUN -> {
                if (roof) {
                    this.nextPeek = this.doomed + 20 + this.own(this.hides()); // (not before it is over)
                    return this.go(Stage.HIDE, now);
                }
            }
            case HIDE -> {
                if (in.place() == Place.NONE) {
                    return this.go(Stage.RUN, now); // no roof over this one
                }
                this.nextPeek = Math.max(this.nextPeek, this.doomed + 20);
            }
            default -> {
                return this.go(Stage.RUN, now);
            }
        }
        return this.stage;
    }

    /** How long they keep down before a peek, by how bad it was. */
    private int hides() {
        int all = this.nature.hides();
        return this.level >= DEATH ? all : this.level == BLOWS ? all * 2 / 5 : Math.min(90, all / 4);
    }

    private int peeks() {
        return this.level >= DEATH ? this.nature.peeks() : 1;
    }

    /** Somebody else stands at the door now: they keep down and wait for their turn. */
    public void waits(long now) {
        if (this.stage == Stage.HIDE) {
            this.nextPeek = Math.max(this.nextPeek, now + 25);
        }
    }

    /** Somebody who hid with them went out and called that it is over: one quick look of their own, {@code after} ticks on, and out. */
    public void called(long now, int after) {
        if (this.stage == Stage.HIDE) {
            this.quiet = Math.max(this.quiet, this.peeks() - 1);
            this.nextPeek = Math.min(this.nextPeek, now + after);
        }
    }

    /** Whoever stood before them says that it is over: those behind his back or on the run look about them; those in hiding, as {@link #called}. */
    public void safe(long now, int after) {
        if (this.stage == Stage.HIDE) {
            this.called(now, after);
        } else if (this.stage == Stage.RUN || this.stage == Stage.LOOK || this.stage == Stage.COWER) {
            this.go(Stage.OUT, now);
        }
    }

    /** They are themselves again. */
    public void calm(long now) {
        this.level = 0;
        this.doomed = 0L;
        this.go(Stage.CALM, now);
    }

    /** One step. */
    public Stage step(In in) {
        long now = in.now();
        long t = now - this.since;
        if (now < this.doomed) {
            return this.doomed(in, now);
        }
        if (this.stage != Stage.CALM && this.stage != Stage.OUT && this.stage != Stage.MOURN && now - this.begun > LONGEST) {
            return this.go(Stage.OUT, now);
        }
        switch (this.stage) {
            case START -> {
                if (t >= this.nature.freeze() || in.far() < FOUND) {
                    return this.go(Stage.RUN, now);
                }
            }
            case RUN -> {
                if (in.place() == Place.BACKED && in.far() < SAFE) {
                    return this.stage; // behind his back: there they stay
                }
                if (in.far() < CORNERED && in.stuck()) {
                    return this.go(Stage.COWER, now);
                }
                if (in.place() == Place.THERE || in.place() == Place.DOOR) {
                    this.nextPeek = now + this.hides() * 2 / 3 + this.own(this.hides() / 2);
                    return this.go(Stage.HIDE, now);
                }
                if (this.level <= NOISE) {
                    if (in.far() > WATCH && !in.chased()) {
                        return this.go(Stage.LOOK, now); // far enough: they turn round and watch it
                    }
                } else if ((in.place() == Place.NONE || in.place() == Place.BACKED) && !in.seen() && in.far() > SAFE && t > 60) {
                    this.nextPeek = now + this.hides() / 2 + this.own(60);
                    return this.go(Stage.HIDE, now); // out in the open: down behind whatever is there
                } else if (now >= this.nextLook && in.far() > NEAR && !in.chased()) {
                    return this.go(Stage.LOOK, now);
                }
            }
            case LOOK -> {
                if (this.level <= NOISE) {
                    if (in.far() < WATCH - 5.0 || in.chased()) {
                        return this.go(Stage.RUN, now);
                    }
                    if (in.far() >= GONE || now - this.heard > QUIET) {
                        this.calm(now);
                    }
                } else if (t >= GLANCE || in.far() < NEAR || in.chased()) {
                    this.nextLook = now + this.nature.looks() + this.own(this.nature.looks() / 2);
                    return this.go(Stage.RUN, now);
                }
            }
            case HIDE -> {
                if (in.seen() && in.far() < FOUND) {
                    return this.go(in.stuck() || in.far() < CORNERED ? Stage.COWER : Stage.RUN, now); // found
                }
                if (now >= this.nextPeek) {
                    return this.go(Stage.PEEK, now);
                }
            }
            case PEEK -> {
                if (in.seen() && in.far() < FOUND) {
                    return this.go(Stage.RUN, now);
                }
                if (this.arrived < 0 && (in.place() == Place.DOOR || in.place() == Place.NONE || t > 100)) {
                    this.arrived = now;
                }
                if (this.arrived < 0) {
                    return this.stage; // on the way to the door
                }
                if (in.seen() && in.far() < THERE_STILL && now - this.arrived > 14) {
                    this.quiet = 0;
                    this.nextPeek = now + this.hides() * 2 / 3 + this.own(this.hides() / 2);
                    return this.go(Stage.HIDE, now); // it is still out there
                }
                if (now - this.arrived >= PEEK) {
                    this.quiet++;
                    if (this.quiet >= this.peeks()) {
                        return this.go(Stage.OUT, now);
                    }
                    this.nextPeek = now + this.hides() / 3 + this.own(this.hides() / 4);
                    return this.go(Stage.HIDE, now);
                }
            }
            case OUT -> {
                if (in.seen() && in.far() < NEAR * 2.0) {
                    return this.go(Stage.RUN, now);
                }
                if (t >= WALK_OUT) {
                    if (this.mourns) {
                        this.mourns = false;
                        return this.go(Stage.MOURN, now);
                    }
                    this.calm(now);
                }
            }
            case MOURN -> {
                if (in.seen() && in.far() < NEAR * 2.0) {
                    return this.go(Stage.RUN, now);
                }
                if (this.arrived < 0 && in.place() == Place.DOOR) {
                    this.arrived = now; // (the place itself stands for the door here)
                }
                if (this.arrived >= 0 && now - this.arrived >= BOWED || t > 700) {
                    this.calm(now);
                }
            }
            case COWER -> {
                if (in.far() > LET_GO || t >= COWERS || in.place() == Place.BACKED) {
                    this.nextLook = now + this.nature.looks();
                    return this.go(Stage.RUN, now);
                }
            }
            default -> {
            }
        }
        return this.stage;
    }

    /** Whether they stand where they peek or mourn now (server/Fear shows it). */
    public boolean arrived() {
        return this.arrived >= 0;
    }
}
