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
package com.hexhaki.piece.ironfist;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Galaxy Impact's keys: {@link #COUNT} arrows drawn at random from the move's seed (never three alike in a row), pressed in order while
 * the galaxy hangs over the user, each within {@link #WINDOW} ticks of the one before. A wrong key, or a key left too long, breaks the
 * run there; all of them in time is a perfect run. Pure: client/ironfist/IronFx plays it and draws it (ui/GalaxyKeysView), and the
 * server hears how it ended (server/IronFist.GALAXY plus the keys hit) and throws the punch at that power (IronMove.impactPower). The
 * arrow keys count, and W, A, S and D with them.
 */
public final class GalaxyKeys {
    public static final int UP = 0;
    public static final int RIGHT = 1;
    public static final int DOWN = 2;
    public static final int LEFT = 3;
    public static final int COUNT = IronMove.IMPACT_KEYS;
    public static final int WINDOW = IronMove.IMPACT_KEY_WINDOW;
    /** What a press did: nothing (the run is over, or not an arrow), a hit, a miss. */
    public static final int NONE = 0;
    public static final int HIT = 1;
    public static final int MISS = 2;

    private final int[] keys;
    private int hit;
    private int missed = -1;
    private double shownAt;
    private double lastHit = -1.0E9;
    private double endedAt = -1.0;

    public GalaxyKeys(int seed, double now) {
        this.keys = sequence(seed);
        this.shownAt = now;
    }

    /** The arrows for a move's {@code seed}: at random, never three alike in a row. */
    public static int[] sequence(int seed) {
        int[] out = new int[COUNT];
        for (int k = 0; k < COUNT; k++) {
            int a = Math.min(3, (int) (FireMesh.rand(seed, k + 500) * 4.0));
            if (k >= 2 && out[k - 1] == out[k - 2] && a == out[k - 1]) {
                a = (a + 1 + Math.min(2, (int) (FireMesh.rand(seed, k + 600) * 3.0))) & 3;
            }
            out[k] = a;
        }
        return out;
    }

    /** The arrow a key stands for (GLFW key codes: the arrow keys, and W, A, S, D), or -1. */
    public static int arrow(int key) {
        return switch (key) {
            case 265, 87 -> UP;
            case 262, 68 -> RIGHT;
            case 264, 83 -> DOWN;
            case 263, 65 -> LEFT;
            default -> -1;
        };
    }

    /** {@code arrow} pressed at {@code now} (ticks): {@link #HIT}, {@link #MISS} (the run broken), or {@link #NONE}. */
    public int press(int arrow, double now) {
        if (this.ended() || arrow < 0) {
            return NONE;
        }
        if (arrow != this.keys[this.hit]) {
            this.missed = this.hit;
            this.endedAt = now;
            return MISS;
        }
        this.hit++;
        this.lastHit = now;
        this.shownAt = now;
        if (this.hit >= COUNT) {
            this.endedAt = now;
        }
        return HIT;
    }

    /** The clock moved on to {@code now}: true if the current key was left too long (the run broken there). */
    public boolean tick(double now) {
        if (this.ended() || now - this.shownAt <= WINDOW) {
            return false;
        }
        this.missed = this.hit;
        this.endedAt = now;
        return true;
    }

    public int[] keys() {
        return this.keys.clone();
    }

    public int key(int k) {
        return this.keys[k];
    }

    public int hits() {
        return this.hit;
    }

    /** The key the run broke on, or -1. */
    public int missed() {
        return this.missed;
    }

    public boolean ended() {
        return this.endedAt >= 0.0;
    }

    public boolean perfect() {
        return this.hit >= COUNT;
    }

    public double endedAt() {
        return this.endedAt;
    }

    /** How much of the current key's time is left at {@code now} (1 when it comes up, 0 when it runs out). */
    public double left(double now) {
        return Math.max(0.0, Math.min(1.0, 1.0 - (now - this.shownAt) / WINDOW));
    }

    /** Ticks since the last hit at {@code now} (a large number before the first). */
    public double sinceHit(double now) {
        return now - this.lastHit;
    }
}
