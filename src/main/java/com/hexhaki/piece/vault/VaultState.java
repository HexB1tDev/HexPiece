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
    /** How long an emptied vault stays open before it seals itself again once nobody is near (ticks: half an hour). */
    public static final long SHUTS = 36_000L;

    public final long seed;
    public final VaultPlan plan;
    /** The hollows of the door that are filled, a bit each. */
    public int relics;
    public int stage;
    /** What has been done to each trial (vault/Trials). */
    public final int[][] done = new int[3][];
    /** When the guardian fell (the world's own time). */
    public long fell;
    public final Set<UUID> helped = new LinkedHashSet<>();
    public final Set<UUID> paid = new LinkedHashSet<>();

    public VaultState(long seed) {
        this.seed = seed;
        this.plan = new VaultPlan(seed);
        this.anew();
    }

    /** Shut again, as it was before anyone came. */
    public void anew() {
        this.relics = 0;
        this.stage = SEALED;
        this.fell = 0L;
        this.helped.clear();
        this.paid.clear();
        for (int i = 0; i < 3; i++) {
            this.done[i] = Trials.start(this.plan.trials[i], this.seed);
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
            case KINGS -> Trials.Kings.turn(d, this.seed, what);
            case BELLS -> Trials.Bells.ring(d, this.seed, what);
            case STONES -> Trials.Stones.step(d, this.seed, what);
            case FIRES -> Trials.Fires.touch(d, what);
            case MIRRORS -> Trials.Mirrors.of(this.seed).turn(d, what);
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
            this.touch(i, Hints.next(this.of(i), this.seed, this.done[i]));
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
        return out.append(names(this.helped)).append(' ').append(names(this.paid)).toString();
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
        if (w.length != 8) {
            return s;
        }
        try {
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
            s.relics = relics;
            s.stage = Math.max(SEALED, Math.min(OPEN, stage));
            s.fell = fell;
            System.arraycopy(was, 0, s.done, 0, 3);
            s.helped.addAll(helped);
            s.paid.addAll(paid);
        } catch (IllegalArgumentException other) {
            s.anew();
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
