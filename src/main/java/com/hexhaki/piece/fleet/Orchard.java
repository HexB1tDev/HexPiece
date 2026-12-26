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

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The fruit trees in a ship's tubs (the pieces of {@link Decor#ORCHARD}): one more fruit ripens on each every other day or so ({@link #RIPENS}),
 * {@link #MOST} hang on it at the most, and what is picked grows again. A tree's mark (fleet/FleetShip.marks) is when it began on the fruit that
 * hang there now, in seconds of the world's days, so that they ripen through a night slept away as well, and a ship nobody was aboard has
 * grown hers meanwhile; a clock that stands still or is set back is made up for ({@link #behind}). Pure: the count, the words, how large each
 * fruit hangs. Who picks them: server/DecorServer (a player), fleet/Harvest (their partner).
 */
public final class Orchard {
    /** How long one fruit takes to ripen (ticks of the world's day time: two days of 24000), and how many a tree bears at once. */
    public static final long RIPENS = 48000L;
    public static final int MOST = 6;
    /** A mark's unit (ticks), and the mark of a tree planted as the world began: a mark is never 0, which is that of a tree not planted yet. */
    static final long UNIT = 20L;
    static final int BEGAN = 1 << 30;
    /** How far the days may fall behind before the trees' marks are set right (ticks), so that a clock standing still costs next to nothing. */
    public static final long BEHIND = 1200L;
    /** How large a fruit hangs as it sets, and just before it is ripe (of its full size). */
    static final double SET = 0.26;
    static final double NEAR = 0.74;

    /** The tick of a picking its fruit is off the branch by. */
    public static final int OFF = 10;

    private static final Map<String, String> CROPS = new LinkedHashMap<>();
    private static final Map<String, String> ONE = new LinkedHashMap<>();
    private static final Map<String, Integer> INKS = new LinkedHashMap<>();

    static {
        crop("orange", "an orange", 0xF08A24);
        crop("lemon", "a lemon", 0xF4D13B);
        crop("apple", "an apple", 0xD6322E);
        crop("pear", "a pear", 0xB9CC4A);
        crop("peach", "a peach", 0xF2A07B);
        crop("cherry", "the cherries", 0xB5162A);
        crop("mango", "a mango", 0xFFBE2C);
        crop("plum", "a plum", 0x7B3F86);
        crop("coconut", "a coconut", 0x7A4E2E);
        crop("banana", "the bananas", 0xF5D442);
        crop("pomegranate", "a pomegranate", 0xC22F45);
        crop("fig", "a fig", 0x5B3A5E);
    }

    private Orchard() {
    }

    private static void crop(String fruit, String one, int ink) {
        CROPS.put("grove_" + fruit + "_tree", fruit);
        ONE.put(fruit, one);
        INKS.put(fruit, ink);
    }

    /** The trees, and the fruit each bears ("orange"). */
    public static Map<String, String> crops() {
        return Collections.unmodifiableMap(CROPS);
    }

    /** Every fruit there is a tree for, each once. */
    public static java.util.Collection<String> fruits() {
        return new java.util.LinkedHashSet<>(CROPS.values());
    }

    /** What the tree {@code piece} bears, null if it is none. */
    public static String fruit(String piece) {
        return piece == null ? null : CROPS.get(piece);
    }

    /** The colour of what the tree {@code piece} bears, as it lies in a hand or a basket. */
    public static int ink(String piece) {
        return INKS.getOrDefault(String.valueOf(fruit(piece)), 0xF08A24);
    }

    /** The item of a fruit (com.hexhaki.piece.PieceItems registers one for each). */
    public static String item(String fruit) {
        return "orchard_" + fruit;
    }

    /** What eating one does (food points, and its saturation's measure): a tree bears one in two days, so it is worth more than a wild apple. */
    public static final int HUNGER = 6;
    public static final float SATURATION = 0.6F;

    // ------------------------------------------------------------------------------------------------------ growing

    /** The mark of a tree planted at {@code time} (the world's day time). */
    public static int plant(long time) {
        return mark(Math.floorDiv(time, UNIT));
    }

    private static int mark(long units) {
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, BEGAN + units));
    }

    /** How long the tree of {@code mark} has been at the fruit that hang on it (ticks): never more than all of them take. */
    public static long age(int mark, long time) {
        return mark == 0 ? 0L : Math.max(0L, Math.min(RIPENS * MOST, time - (mark - (long) BEGAN) * UNIT));
    }

    /** How many are ripe. */
    public static int ripe(int mark, long time) {
        return (int) (age(mark, time) / RIPENS);
    }

    /** How long till the next one is ripe (ticks), 0 with all of them ripe. */
    public static long next(int mark, long time) {
        long age = age(mark, time);
        return age >= RIPENS * MOST ? 0L : RIPENS - age % RIPENS;
    }

    /** The mark once {@code many} of the ripe ones are picked: what was still growing goes on from where it was. */
    public static int pick(int mark, long time, int many) {
        long left = age(mark, time) - RIPENS * Math.max(0, Math.min(many, ripe(mark, time)));
        return mark(Math.floorDiv(time - left, UNIT));
    }

    /** By how much the days fell behind the ticks that went by since they were last looked at (a clock standing still, or set back). */
    public static long behind(long was, long now, long passed) {
        return Math.max(0L, passed - (now - was));
    }

    /** The mark with {@code ticks} the days fell behind made up for. */
    public static int catchUp(int mark, long ticks) {
        return mark == 0 ? 0 : mark(mark - (long) BEGAN - Math.floorDiv(ticks, UNIT));
    }

    // ------------------------------------------------------------------------------------------------------ the words

    /** Under the crosshair: "Pick an orange · 3 ripe"; null with none ripe ({@link #waits}). */
    public static String verb(String piece, int mark, long time) {
        String fruit = fruit(piece);
        int ripe = ripe(mark, time);
        return fruit == null || ripe == 0 ? null : "Pick " + ONE.get(fruit) + " · " + ripe + " ripe";
    }

    /** ... and with none ripe: "Ripe in about 2 days". */
    public static String waits(int mark, long time) {
        long ticks = mark == 0 ? RIPENS : next(mark, time);
        return "Ripe in " + Decor.about(ticks);
    }

    // ------------------------------------------------------------------------------------------------------ how it stands

    /** What a tree at {@code socket} is told apart by: no two aboard her sway and ripen alike. */
    public static int seed(String piece, String socket) {
        return (piece + socket).hashCode() & 0xFFFF;
    }

    /** The fruit that comes off next ("fruit_1" is 1), 0 with none ripe. */
    public static int off(int mark, long time, int seed) {
        int ripe = ripe(mark, time);
        return ripe == 0 ? 0 : place(ripe - 1, seed);
    }

    /** Which of its fruit ripens {@code k}th on the tree {@code seed}: no two trees go round the same way. */
    static int place(int k, int seed) {
        int first = Math.floorMod(seed, MOST);
        int step = (seed >> 4 & 1) == 0 ? 1 : 5; // (both pass every one of the six)
        return Math.floorMod(first + k * step, MOST) + 1;
    }

    /**
     * How large each fruit hangs ("fruit_1" to "fruit_6"): the ripe ones whole, the next one swelling, the rest just set; the one just picked
     * ({@code v.since}, {@code v.arg} of them) tugged off its branch, a new one setting in its place; all of them nodding with the sea.
     */
    static void pose(Decor.View v, int moves, Decor.Pose out) {
        long time = (long) Math.floor(v.time());
        int ripe = ripe(v.mark(), time);
        double grown = (age(v.mark(), time) % RIPENS + (v.time() - time)) / RIPENS;
        boolean picking = v.within(moves);
        int gone = picking ? Math.max(1, v.arg()) : 0;
        for (int k = 0; k < MOST; k++) {
            double[] fruit = out.at("fruit_" + place(k, v.seed()));
            double size = k < ripe ? 1.0 : k == ripe ? SET + (NEAR - SET) * grown + (1.0 - NEAR) * Decor.smooth((grown - 0.98) / 0.02) : SET;
            double sway = Decor.sea(v, 2.2) * (1.0 + 0.12 * k);
            if (picking) {
                sway += Decor.sway(v.since() - 7.0, 7.0, 0.8, 9.0);
                if (k >= ripe && k < ripe + gone) {
                    double t = v.since();
                    if (t < OFF) {
                        fruit[Decor.Pose.Y] = -2.4 * Decor.smooth(t / 7.0);
                        size = 1.0 - Decor.smooth((t - 6.0) / (OFF - 6.0));
                    } else {
                        size *= Decor.smooth((t - OFF) / 16.0);
                    }
                }
            }
            fruit[Decor.Pose.RZ] = sway;
            fruit[Decor.Pose.RX] = 0.6 * sway;
            fruit[Decor.Pose.SX] = fruit[Decor.Pose.SY] = fruit[Decor.Pose.SZ] = Math.max(0.0, size);
        }
    }
}
