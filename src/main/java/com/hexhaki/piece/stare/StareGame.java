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
package com.hexhaki.piece.stare;

import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.List;

/**
 * Who blinks first, the best of three (pure, tested). Each of the two has a nerve that runs out by itself, slowly, and faster the longer
 * the round goes. The player's runs out much faster while their look strays from the partner's eyes. The partner tries things to make
 * them blink, each with one right answer; the player has three tricks of their own, worth more on whoever has a weakness for them, less each
 * time the same one is used, and twice as much in the moments the partner wavers. The winner of the match has a prize.
 *
 * <p>It is played a tick at a time from nothing but its seed and what the player does in that tick ({@link #tick}), so that the player's
 * screen and the server, given the same, come to the same end.
 */
public final class StareGame {
    /** Rounds it takes to win the match. */
    public static final int ROUNDS = 2;
    /** How far the look may stray from their eyes (tenths of a degree) before it tells, where it tells all it can, and the most there is. */
    public static final int STEADY = 30;
    public static final int STRAY = 100;
    public static final int FAR = 120;
    /** The count before the first round, and before the others; how long a blink is laughed about; the longest wait for a choice, and for a rematch (ticks). */
    public static final int COUNT = 70;
    public static final int COUNT_AGAIN = 46;
    public static final int BLINKED = 74;
    public static final int CHOICE = 240;
    public static final int REMATCH = 180;
    /** A trick of theirs: the wind-up, how long it can be answered from its first tick, and all of it. */
    public static final int WIND = 16;
    public static final int WINDOW = 48;
    public static final int TRICK = 62;
    /** One of the player's: when it lands, all of it, and how soon after it the next. */
    public static final int LANDS = 8;
    public static final int MINE = 30;
    public static final int REST = 46;
    /** How long they waver. */
    public static final int WAVER = 36;
    /** The ability key that ends it. */
    public static final int STOP = 6;

    static final double RUNS = 0.00105;
    static final double THEY_RUN = 0.00100;
    /** The longer the round, the faster: twice as fast after so many ticks. */
    static final double HASTE = 480.0;
    static final double STRAYS = 0.0046;
    static final double RIGHT = 0.03;
    static final double SHARP = 0.06;
    static final double WRONG = 0.15;
    static final double MISSED = 0.19;
    /** What the partner takes heart from a flinch of the player's. */
    static final double HEART = 0.05;
    static final double WORTH = 0.088;
    /** What a trick of one's own costs one's own nerve. */
    static final double COSTS = 0.033;

    public enum Phase {
        /** The count: three, two, one. */
        READY,
        STARE,
        /** Somebody blinked. */
        BLINK,
        /** The player won and picks their prize. */
        CHOOSE,
        /** The prize, or the partner's own. */
        PRIZE,
        /** Another? */
        AGAIN,
        OVER;

        public static Phase byOrdinal(int ordinal) {
            Phase[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : OVER;
        }
    }

    /** What the winner may have, on the first three ability keys; how long it takes (ticks). */
    public enum Prize {
        KISS("A kiss", 74),
        SECRET("A secret", 110),
        PRAISE("A compliment", 100);

        public final String title;
        public final int ticks;

        Prize(String title, int ticks) {
            this.title = title;
            this.ticks = ticks;
        }

        public static Prize byOrdinal(int ordinal) {
            Prize[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : KISS;
        }
    }

    /** What has come of it. */
    public enum Event {
        /** The stare begins. */
        GO,
        /** They try something. */
        TRIES,
        /** ... and the player answered it, or did so before it had even begun, or wrongly, or not at all. */
        HELD, SHARP, WRONG, MISSED,
        /** A trick of the player's landed: it did little, it did something, it is what they are weak for, it caught them wavering. */
        SHRUGS, LANDS, SOFT, GOTCHA,
        WAVERS,
        THEY_BLINK, I_BLINK,
        WON, LOST,
        PRIZE,
        AGAIN,
        /** Another match begins. */
        REMATCH,
        /** The player has had enough before it was done. */
        LEFT,
        OVER
    }

    private final StareTrick soft;
    private final StareTrick strong;
    private final StareTrick own;
    private final double steady;
    /** How steady they are this round: some days are better than others. */
    private double mood = 1.0;
    private long random;
    private int at;
    private Phase phase = Phase.READY;
    private int since;
    private int count = COUNT;
    private double nerve = 1.0;
    private double theirNerve = 1.0;
    private int wins;
    private int theirWins;
    private int matches;
    private boolean blinked;
    private StareTrick theirs = StareTrick.NONE;
    private int theirsAge;
    private int answer;
    private StareTrick last = StareTrick.NONE;
    private int tries;
    private StareTrick mine = StareTrick.NONE;
    private int mineAge;
    private int rest;
    private final double[] fresh = {1.0, 1.0, 1.0};
    private int waver = -1;
    private int wavers;
    private int found;
    private Prize prize = Prize.KISS;
    private final List<Event> events = new ArrayList<>();

    public StareGame(SeaTalk.Temper temper, long seed) {
        this.soft = StareTrick.soft(temper);
        this.strong = StareTrick.strong(temper);
        this.own = StareTrick.own(temper);
        this.steady = StareTrick.steady(temper);
        this.random = seed;
    }

    private int roll(int most) {
        this.random += 0x9E3779B97F4A7C15L;
        long z = this.random;
        z = (z ^ z >>> 30) * 0xBF58476D1CE4E5B9L;
        z = (z ^ z >>> 27) * 0x94D049BB133111EBL;
        return (int) Math.floorMod(z ^ z >>> 31, (long) most);
    }

    /** A tick: the look {@code off} their eyes (tenths of a degree), the ability key pressed in it ({@code key}, 0 to 6; -1: none). */
    public void tick(int off, int key) {
        if (this.phase == Phase.OVER) {
            return;
        }
        this.at++;
        this.since++;
        if (key == STOP) {
            this.events.add(this.phase == Phase.AGAIN ? Event.OVER : Event.LEFT);
            this.go(Phase.OVER);
            return;
        }
        switch (this.phase) {
            case READY -> {
                if (this.since >= this.count) {
                    this.begin();
                }
            }
            case STARE -> this.stare(Math.max(0, Math.min(FAR, off)), key);
            case BLINK -> {
                this.fades();
                if (this.theirs != StareTrick.NONE && ++this.theirsAge >= TRICK) {
                    this.theirs = StareTrick.NONE;
                }
                if (this.since >= BLINKED) {
                    this.next();
                }
            }
            case CHOOSE -> {
                if (key >= 0 && key < Prize.values().length || this.since >= CHOICE) {
                    this.prize = Prize.byOrdinal(key);
                    this.go(Phase.PRIZE);
                    this.events.add(Event.PRIZE);
                }
            }
            case PRIZE -> {
                if (this.since >= this.prize.ticks) {
                    this.go(Phase.AGAIN);
                    this.events.add(Event.AGAIN);
                }
            }
            case AGAIN -> {
                if (key == 0) {
                    this.wins = 0;
                    this.theirWins = 0;
                    this.count = COUNT_AGAIN;
                    this.go(Phase.READY);
                    this.events.add(Event.REMATCH);
                } else if (this.since >= REMATCH) {
                    this.go(Phase.OVER);
                    this.events.add(Event.OVER);
                }
            }
            default -> {
            }
        }
    }

    private void go(Phase next) {
        this.phase = next;
        this.since = 0;
    }

    private void begin() {
        this.go(Phase.STARE);
        this.nerve = 1.0;
        this.theirNerve = 1.0;
        this.theirs = StareTrick.NONE;
        this.mine = StareTrick.NONE;
        this.rest = 0;
        this.waver = -1;
        java.util.Arrays.fill(this.fresh, 1.0);
        this.tries = 50 + this.roll(30);
        this.wavers = 90 + this.roll(60);
        this.mood = this.steady * (0.86 + 0.0034 * this.roll(100));
        this.events.add(Event.GO);
    }

    private void stare(int off, int key) {
        double haste = 1.0 + this.since / HASTE;
        this.nerve -= RUNS * haste + STRAYS * Math.max(0.0, Math.min(1.0, (off - STEADY) / (double) (STRAY - STEADY)));
        this.theirNerve -= THEY_RUN * haste / this.mood;
        StareTrick pressed = StareTrick.key(key);
        this.theyTry(pressed);
        this.fades();
        if (this.rest > 0) {
            this.rest--;
        }
        for (int i = 0; i < 3; i++) {
            this.fresh[i] = Math.min(1.0, this.fresh[i] + 0.0013);
        }
        if (pressed != StareTrick.NONE && !pressed.theirs() && this.rest == 0) {
            this.mine = pressed;
            this.mineAge = 0;
            this.rest = REST;
            this.nerve -= COSTS;
        } else if (this.mine != StareTrick.NONE && this.mineAge == LANDS) {
            this.lands();
        }
        if (this.waver < 0 && --this.wavers <= 0) {
            this.waver = 0;
            this.wavers = 110 + this.roll(70);
            this.events.add(Event.WAVERS);
        }
        this.nerve = Math.min(1.0, this.nerve);
        if (this.theirNerve <= 0.0 || this.nerve <= 0.0) {
            // (both at once: they blink first, and never say so)
            this.blinked = this.theirNerve > 0.0;
            if (this.blinked) {
                this.theirWins++;
            } else {
                this.wins++;
            }
            this.nerve = Math.max(0.0, this.nerve);
            this.theirNerve = Math.max(0.0, this.theirNerve);
            // (what they were at runs out by itself: cosy/StareScene lets go of it over a few ticks)
            this.go(Phase.BLINK);
            this.events.add(this.blinked ? Event.I_BLINK : Event.THEY_BLINK);
        }
    }

    /** What they try, and how the player answers it. */
    private void theyTry(StareTrick pressed) {
        if (this.theirs == StareTrick.NONE) {
            if (--this.tries > 0) {
                return;
            }
            int roll = this.roll(100);
            StareTrick next = roll < 46 ? this.own : StareTrick.key(this.roll(3));
            if (next == this.last && this.roll(3) != 0) {
                next = StareTrick.key((next.key() + 1 + this.roll(2)) % 3);
            }
            this.theirs = next;
            this.last = next;
            this.theirsAge = 0;
            this.answer = 0;
            this.events.add(Event.TRIES);
            return;
        }
        this.theirsAge++;
        if (this.answer == 0 && pressed.theirs()) {
            if (pressed == this.theirs) {
                boolean sharp = this.theirsAge <= WIND;
                this.nerve += sharp ? SHARP : RIGHT;
                this.answer = 1;
                this.events.add(sharp ? Event.SHARP : Event.HELD);
            } else {
                this.nerve -= WRONG;
                this.theirNerve = Math.min(1.0, this.theirNerve + HEART);
                this.answer = -1;
                this.events.add(Event.WRONG);
            }
        } else if (this.answer == 0 && this.theirsAge >= WINDOW) {
            this.nerve -= MISSED;
            this.theirNerve = Math.min(1.0, this.theirNerve + HEART);
            this.answer = -1;
            this.events.add(Event.MISSED);
        }
        if (this.theirsAge >= TRICK) {
            this.theirs = StareTrick.NONE;
            this.tries = Math.max(26, 64 - this.since / 14) + this.roll(34);
        }
    }

    /** The player's own trick reaches them. */
    private void lands() {
        int which = this.mine.key() - 3;
        double like = this.mine == this.soft ? 1.6 : this.mine == this.strong ? 0.5 : 1.0;
        boolean gotcha = this.waver >= 0;
        double worth = WORTH * like * this.fresh[which] * (gotcha ? 2.0 : 1.0) / this.mood;
        this.theirNerve -= worth;
        this.fresh[which] *= 0.5;
        if (this.mine == this.soft) {
            this.found |= 1 << which;
        }
        this.events.add(gotcha ? Event.GOTCHA : this.mine == this.soft && worth > 0.08 ? Event.SOFT : worth < 0.06 ? Event.SHRUGS : Event.LANDS);
        if (gotcha) {
            this.waver = -1;
        }
    }

    private void fades() {
        if (this.mine != StareTrick.NONE && ++this.mineAge >= MINE) {
            this.mine = StareTrick.NONE;
        }
        if (this.waver >= 0 && ++this.waver >= WAVER) {
            this.waver = -1;
        }
    }

    /** After a blink: another round, or the prize. */
    private void next() {
        this.mine = StareTrick.NONE;
        if (this.wins >= ROUNDS) {
            this.matches++;
            this.go(Phase.CHOOSE);
            this.events.add(Event.WON);
        } else if (this.theirWins >= ROUNDS) {
            this.matches++;
            this.prize = Prize.KISS;
            this.go(Phase.PRIZE);
            this.events.add(Event.LOST);
        } else {
            this.count = COUNT_AGAIN;
            this.go(Phase.READY);
        }
    }

    /** What has come of it since this was last asked. */
    public List<Event> events() {
        List<Event> out = new ArrayList<>(this.events);
        this.events.clear();
        return out;
    }

    /** How it stands, into {@code to}. */
    public StareMoment moment(StareMoment to) {
        to.phase = this.phase;
        to.since = this.since;
        to.theirs = this.theirs;
        to.theirsAge = this.theirsAge;
        to.answer = this.answer;
        to.mine = this.mine;
        to.mineAge = this.mineAge;
        to.waver = this.waver;
        to.blinked = this.blinked;
        to.prize = this.prize;
        to.nerve = this.nerve;
        to.theirNerve = this.theirNerve;
        return to;
    }

    /** Ticks since the very first. */
    public int at() {
        return this.at;
    }

    public Phase phase() {
        return this.phase;
    }

    public int since() {
        return this.since;
    }

    /** Ticks left of the count. */
    public int counts() {
        return this.phase == Phase.READY ? this.count - this.since : 0;
    }

    public int wins() {
        return this.wins;
    }

    public int theirWins() {
        return this.theirWins;
    }

    public int matches() {
        return this.matches;
    }

    /** Whether the player, not the partner, was the last to blink. */
    public boolean blinked() {
        return this.blinked;
    }

    public StareTrick theirs() {
        return this.theirs;
    }

    public Prize prize() {
        return this.prize;
    }

    /** Whether the player's trick on ability key {@code key} is known to be the one they are weak for. */
    public boolean found(int key) {
        return key >= 3 && key < 6 && (this.found & 1 << key - 3) != 0;
    }

    /** How ready the player's own tricks are again (0..1), and how new the one on {@code key} still is to them (0..1). */
    public double ready() {
        return 1.0 - this.rest / (double) REST;
    }

    public double fresh(int key) {
        return key >= 3 && key < 6 ? this.fresh[key - 3] : 1.0;
    }
}
