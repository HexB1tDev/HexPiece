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
package com.hexhaki.piece.vault;

import com.hexhaki.piece.ruin.VaultPlan;
import com.hexhaki.piece.ruin.VaultPlan.Trial;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

/**
 * How far a vault has been opened (pure), as it is kept with the world: the relics in its door, the trial that is on, what has been done to
 * each trial, who had a hand in it and who has had their share.
 */
public final class VaultState {
    /** The door shut; then one stage to each trial; the guardian awake; the guardian fallen, everything open. */
    public static final int SEALED = 0;
    public static final int GUARDIAN = 4;
    public static final int OPEN = 5;
    /** An emptied vault stays open so long at least, and at most (ticks: half a minute, five); and once it is to close, so long still. */
    public static final long LEAST = 600L;
    public static final long LAST = 6_000L;
    public static final long WARNS = 1_200L;
    /** From its door's opening to its guardian's fall, at most (ticks: twenty minutes); and how long its door rests if that was not enough. */
    public static final long TIME = 24_000L;
    public static final long REST = com.hexhaki.piece.treasure.Shares.REST;
    /** So long the opening of its door may take, which is not counted. */
    static final long OPENING = 1_200L;

    /** The vault's own: the relics its door asks for go by it. */
    public final long seed;
    /** How often it has sealed itself again, and what its trials are dealt by for that. */
    public int round;
    public long roll;
    public VaultPlan plan;
    /** Sealed again, but its halls are not all put back yet. */
    public boolean mending;
    /** Those with a share of an earlier round to come, who were away as it closed. */
    public final Set<UUID> owed = new LinkedHashSet<>();
    /** The hollows of the door that are filled, a bit each. */
    public int relics;
    public int stage;
    /** What has been done to each trial (vault/Trials). */
    public final int[][] done = new int[3][];
    /** When the guardian fell (the world's own time). */
    public long fell;
    /** When its door had opened (0: not yet, or not known), and until when it takes no relic. */
    public long begun;
    public long rests;
    public final Set<UUID> helped = new LinkedHashSet<>();
    public final Set<UUID> paid = new LinkedHashSet<>();

    public VaultState(long seed) {
        this.seed = seed;
        this.deal(0);
    }

    /** What its trials are dealt by in round {@code n}: its own seed at first. */
    public static long roll(long seed, int n) {
        return n == 0 ? seed : new java.util.Random(seed * 31L + n * 0x9E3779B97F4A7C15L).nextLong();
    }

    /** It seals itself again: other trials, everything shut, a guardian that has never been beaten; whoever has not had their share is still owed it. */
    public void renew() {
        for (UUID id : this.helped) {
            if (this.stage == OPEN && !this.paid.contains(id)) {
                this.owed.add(id);
            }
        }
        this.deal(this.round + 1);
        this.mending = true;
    }

    /** Whether the time for it runs: its door open, its guardian not fallen. */
    public boolean runs() {
        return this.stage > SEALED && this.stage < OPEN;
    }

    /** The time left for it at {@code now} (0: it is up), or -1 where none runs. A start that is not known, or cannot be, is {@code now}. */
    public long left(long now) {
        if (!this.runs()) {
            return -1L;
        }
        if (this.begun <= 0L || this.begun > now + OPENING) {
            this.begun = Math.max(1L, now);
        }
        return Math.max(0L, Math.min(TIME, this.begun + TIME - now));
    }

    /** Its time is up: it seals itself with nobody paid, and its door rests from when it was, however long nobody has been there since. */
    public void late(long now) {
        long up = this.begun > 0L ? Math.min(now, this.begun + TIME) : now;
        this.renew();
        this.rests = up + REST;
    }

    /** How long yet its door takes no relic from anybody (ticks; 0: it does). */
    public long resting(long now) {
        long left = this.rests - now;
        return left > REST ? 0L : Math.max(0L, left);
    }

    /** Shut, as it is before anyone comes in round {@code n}. */
    private void deal(int n) {
        this.round = n;
        this.roll = roll(this.seed, n);
        this.plan = new VaultPlan(this.roll);
        this.relics = 0;
        this.stage = SEALED;
        this.fell = 0L;
        this.begun = 0L;
        this.helped.clear();
        this.paid.clear();
        for (int i = 0; i < 3; i++) {
            this.done[i] = Trials.start(this.plan.trials[i], this.roll);
        }
    }

    /** The hollow of the door that takes {@code r} and is empty yet, or -1. */
    public int hollow(Relic r) {
        Relic[] asked = Relic.asked(this.seed);
        for (int i = 0; i < asked.length; i++) {
            if (asked[i] == r && (this.relics >> i & 1) == 0) {
                return i;
            }
        }
        return -1;
    }

    /** {@code r} set into the door: whether that was the last it asked for. */
    public boolean set(Relic r) {
        int i = this.stage == SEALED ? this.hollow(r) : -1;
        if (i < 0) {
            return false;
        }
        this.relics |= 1 << i;
        if (this.relics == (1 << Relic.ASKED) - 1) {
            this.stage = 1;
            return true;
        }
        return false;
    }

    /** The trial that is on (0 to 2), or -1. */
    public int trial() {
        return this.stage >= 1 && this.stage <= 3 ? this.stage - 1 : -1;
    }

    /** What touching {@code what} of trial {@code i} does (a king, a bell, a plate, a fire, a mirror: vault/Trials). */
    public Trials.Did touch(int i, int what) {
        if (i != this.trial()) {
            return Trials.Did.NOTHING;
        }
        int[] d = this.done[i];
        Trials.Did did = switch (this.plan.trials[i]) {
            case KINGS -> Trials.Kings.turn(d, this.roll, what);
            case BELLS -> Trials.Bells.ring(d, this.roll, what);
            case STONES -> Trials.Stones.step(d, this.roll, what);
            case FIRES -> Trials.Fires.touch(d, what);
            case MIRRORS -> Trials.Mirrors.of(this.roll).turn(d, what);
        };
        if (did == Trials.Did.DONE) {
            this.stage++;
        }
        return did;
    }

    /** The next of its puzzles done as if by hand: a sealed door has its relics, the trial that is on every touch it asks for. Whether there was one. */
    public boolean solve() {
        if (this.stage == SEALED) {
            for (Relic r : Relic.asked(this.seed)) {
                this.set(r);
            }
            return this.stage != SEALED;
        }
        int i = this.trial();
        if (i < 0) {
            return false;
        }
        for (int k = 0; k < 200 && this.trial() == i; k++) {
            this.touch(i, Hints.next(this.of(i), this.roll, this.done[i]));
        }
        return this.trial() != i;
    }

    /** How many puzzles lie between here and the guardian: the door, the trials. */
    public int puzzles() {
        return Math.max(0, GUARDIAN - this.stage);
    }

    /** Whether trial {@code i} is over. */
    public boolean over(int i) {
        return this.stage > i + 1;
    }

    public Trial of(int i) {
        return this.plan.trials[i];
    }

    // ------------------------------------------------------------------------------------------------------------- kept
    public String text() {
        StringBuilder out = new StringBuilder().append(this.relics).append(' ').append(this.stage).append(' ').append(this.fell).append(' ');
        for (int[] d : this.done) {
            for (int i = 0; i < d.length; i++) {
                out.append(i > 0 ? "," : "").append(d[i]);
            }
            out.append(' ');
        }
        return out.append(names(this.helped)).append(' ').append(names(this.paid)).append(' ').append(this.round).append(' ').append(this.mending ? 1 : 0)
            .append(' ').append(names(this.owed)).append(' ').append(this.begun).append(' ').append(this.rests).toString();
    }

    private static String names(Set<UUID> of) {
        StringBuilder out = new StringBuilder("-");
        of.forEach(id -> out.append(',').append(id));
        return out.toString();
    }

    /** What {@link #text} says of the vault of {@code seed}; as it was before anyone came where that makes no sense. */
    public static VaultState read(long seed, String text) {
        VaultState s = new VaultState(seed);
        String[] w = text.split(" ");
        if (w.length != 8 && w.length != 11 && w.length != 13) {
            return s;
        }
        try {
            if (w.length >= 11) {
                Set<UUID> owed = ids(w[10]);
                s.deal(Math.max(0, Integer.parseInt(w[8])));
                s.mending = w[9].equals("1");
                s.owed.addAll(owed);
            }
            int[][] was = new int[3][];
            for (int i = 0; i < 3; i++) {
                String[] n = w[3 + i].split(",");
                if (n.length != s.done[i].length) {
                    return s;
                }
                was[i] = new int[n.length];
                for (int k = 0; k < n.length; k++) {
                    was[i][k] = Integer.parseInt(n[k]);
                }
            }
            int stage = Integer.parseInt(w[1]);
            int relics = Integer.parseInt(w[0]);
            long fell = Long.parseLong(w[2]);
            Set<UUID> helped = ids(w[6]);
            Set<UUID> paid = ids(w[7]);
            long begun = w.length == 13 ? Long.parseLong(w[11]) : 0L;
            s.rests = w.length == 13 ? Long.parseLong(w[12]) : 0L;
            s.begun = begun;
            s.relics = relics;
            s.stage = Math.max(SEALED, Math.min(OPEN, stage));
            s.fell = fell;
            System.arraycopy(was, 0, s.done, 0, 3);
            s.helped.addAll(helped);
            s.paid.addAll(paid);
        } catch (IllegalArgumentException other) {
            s.deal(s.round);
        }
        return s;
    }

    private static Set<UUID> ids(String text) {
        Set<UUID> out = new LinkedHashSet<>();
        for (String one : text.split(",")) {
            if (one.length() > 1) {
                out.add(UUID.fromString(one));
            }
        }
        return out;
    }
}
