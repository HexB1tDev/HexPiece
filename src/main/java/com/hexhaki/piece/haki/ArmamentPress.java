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
package com.hexhaki.piece.haki;

/**
 * J, the Armament key (6.7.3), as time goes (pure, tested in {@code RyouTests}): a tap raises Armament Haki or lowers whatever coat is
 * on; held {@link #HOLD} ticks, once Ryou is unlocked, it raises Ryou (Armament comes with it), or, with Ryou already on, brings it down
 * to the plain coat. Before Ryou is unlocked there is nothing to hold for, so the press acts at once, as it always did; after, a tap
 * acts when J is let go. A bar shows the hold from {@link #SHOWN} ticks on, so a tap never flashes it.
 */
public final class ArmamentPress {
    /** Ticks J is held for Ryou. */
    public static final int HOLD = 8;
    /** Ticks after which the hold's bar shows. */
    public static final int SHOWN = 3;

    /** What J does: nothing yet, the Armament toggle (a tap), or Ryou's (the hold). */
    public enum Act {
        NONE, ARMAMENT, RYOU
    }

    private long pressedAt = -1;
    private boolean fired;

    /**
     * One tick of J: {@code down} whether it is held now, {@code clicks} presses since the last tick, {@code ryou} whether Ryou is
     * unlocked, {@code now} the tick. Returns what to do this tick.
     */
    public Act tick(boolean down, int clicks, boolean ryou, long now) {
        if (!ryou) {
            this.pressedAt = -1;
            this.fired = false;
            return clicks > 0 ? Act.ARMAMENT : Act.NONE;
        }
        if (down && this.pressedAt < 0) {
            this.pressedAt = now;
            this.fired = false;
        }
        if (down && !this.fired && now - this.pressedAt >= HOLD) {
            this.fired = true;
            return Act.RYOU;
        }
        if (!down && this.pressedAt >= 0) {
            boolean tap = !this.fired;
            this.pressedAt = -1;
            this.fired = false;
            return tap ? Act.ARMAMENT : Act.NONE;
        }
        if (!down && clicks > 0) {
            return Act.ARMAMENT; // pressed and let go within one tick
        }
        return Act.NONE;
    }

    /** How far the hold has come (0 to 1) at {@code now} plus {@code partial}, or -1 while there is no bar to show. */
    public double holding(long now, float partial) {
        if (this.pressedAt < 0 || this.fired) {
            return -1.0;
        }
        double held = now - this.pressedAt + partial;
        return held < SHOWN ? -1.0 : Math.min(1.0, (held - SHOWN) / (HOLD - SHOWN));
    }

    /** Everything let go (a screen opened, the world left). */
    public void reset() {
        this.pressedAt = -1;
        this.fired = false;
    }
}
