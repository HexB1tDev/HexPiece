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
package com.hexhaki.piece;

/** A tiny assertion helper for the pure-logic suites (they run as plain mains, without JUnit, in build.py). */
public final class Check {
    private static int passed;

    private Check() {
    }

    public static void that(boolean condition, String what) {
        if (!condition) {
            throw new AssertionError("FAILED: " + what);
        }
        passed++;
    }

    public static void near(double actual, double expected, double tolerance, String what) {
        that(Math.abs(actual - expected) <= tolerance, what + " (expected " + expected + " +- " + tolerance + ", was " + actual + ")");
    }

    public static void done(String suite) {
        System.out.println(suite + ": " + passed + " checks passed");
    }
}
