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
package com.hexhaki.piece.jewel;

import static com.hexhaki.piece.jewel.Smith.AMETHYST;
import static com.hexhaki.piece.jewel.Smith.COPPER;
import static com.hexhaki.piece.jewel.Smith.DIAMOND;
import static com.hexhaki.piece.jewel.Smith.DISC;
import static com.hexhaki.piece.jewel.Smith.EMERALD;
import static com.hexhaki.piece.jewel.Smith.GOLD;
import static com.hexhaki.piece.jewel.Smith.HEART;
import static com.hexhaki.piece.jewel.Smith.LOZENGE;
import static com.hexhaki.piece.jewel.Smith.OLD_GOLD;
import static com.hexhaki.piece.jewel.Smith.ONYX;
import static com.hexhaki.piece.jewel.Smith.PEAR;
import static com.hexhaki.piece.jewel.Smith.PEARL;
import static com.hexhaki.piece.jewel.Smith.ROUND;
import static com.hexhaki.piece.jewel.Smith.RUBY;
import static com.hexhaki.piece.jewel.Smith.SAPPHIRE;
import static com.hexhaki.piece.jewel.Smith.TURQUOISE;

import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.cosy.DuoProps.Paint;

/**
 * The sea's jewelry as it is worn (pure): each piece modelled after its own picture and laid on the body it is on: a necklace round the neck and
 * down the chest as that chest is, a crown round the brow, earrings that hang straight, a bracelet round the wrist, a ring on a finger. All in
 * the frame of the part that wears it, in model pixels (x to the wearer's left, y down, -z before them), painted in blocks.
 */
public final class WornArt {
    private static final double HALF_PI = Math.PI / 2.0;
    /** How wide a loop round the neck is where it goes over the shoulders. */
    private static final double SHOULDER = 3.2;

    private WornArt() {
    }

    /**
     * The chest a necklace lies on: {@code over}: how far what is worn stands off it (0.3 a shirt, 1.2 a chestplate); a woman's bust ({@code bust}: how
     * full, 0 none) with its tip {@code rise} above and {@code aside} of its rest; {@code belly}: 0 to 1, a child on the way.
     */
    public record Chest(double over, double bust, double rise, double aside, double belly) {
        public static final Chest SHIRT = new Chest(0.32, 0.0, 0.0, 0.0, 0.0);
        public static final Chest PLATE = new Chest(1.15, 0.0, 0.0, 0.0, 0.0);

        /** How far before the trunk's middle its front is at ({@code x}, {@code y}): less than 0. */
        public double front(double x, double y) {
            double z = -2.0 - this.over;
            if (this.bust > 0.0) {
                double out = FemaleBody.bustAt((float) y, (float) this.rise);
                z -= out * FemaleBody.bustAcross((float) (x - this.aside * out)) * (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * this.bust;
            }
            if (this.belly > 0.0) {
                float[][] p = FemaleBody.BELLY_PROFILE;
                for (int i = 0; i + 1 < p.length; i++) {
                    if (y >= p[i][0] && y < p[i + 1][0]) {
                        z -= (p[i][1] + (p[i + 1][1] - p[i][1]) * (y - p[i][0]) / (p[i + 1][0] - p[i][0])) * com.hexhaki.piece.family.Pregnancy.BELLY_OUT * this.belly;
                    }
                }
            }
            return z;
        }
    }

    // ================================================================================================================ the neck

    /** A necklace, a collar or the brooch, in the trunk's frame. */
    public static void neck(Paint to, Jewel jewel, Chest chest) {
        Smith s = new Smith(to);
        switch (jewel) {
            case GOLD_LINK_CHAIN -> {
                double[][] way = loop(chest, SHOULDER, 4.1, 1.0, 18);
                for (int i = 0; i + 1 < way.length; i++) { // a curb chain: broad links, each lying on the next
                    double[] a = way[i];
                    double[] b = way[i + 1];
                    double[] u = Smith.unit(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
                    Smith at = frame(s, (a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2 - 0.05, u, new double[] {-u[1], u[0], 0}).turn(2, 0.42).turn(1, 0.34);
                    at.plate(GOLD, Smith.LINK, 0, 0, 0, 0.66, 0.74, 0.42);
                    at.plate(OLD_GOLD, Smith.LINK, 0, 0, -0.40, 0.30, 0.34, 0.04);
                    at.face(OLD_GOLD[4], new double[] {-0.17, -0.22, -0.46, 0.17, -0.22, -0.46, 0.17, 0.22, -0.46, -0.17, 0.22, -0.46}, 0, 0, 0);
                }
                nape(s, chest, GOLD, 0.62);
            }
            case ENGRAVED_GOLD_COLLAR -> {
                Collar c = new Collar(chest, 2.45, 1.5, 3.95, 4.5);
                c.band(s, 16, new double[] {0.0, 0.16, 0.86, 1.0}, (i, row) -> row == 1 ? OLD_GOLD : GOLD, (i, row) -> row == 1 ? 0.3 : -0.5);
                double[][] wave = new double[41][]; // one vine cut into it from end to end, a curl in every bend
                for (int i = 0; i < wave.length; i++) {
                    double a = (i / 20.0 - 1.0) * 1.38;
                    wave[i] = c.point(a, 0.50 + 0.20 * Math.sin(a * 8.5));
                    wave[i][2] -= 0.03;
                }
                s.rod(OLD_GOLD, wave, 0.17, 0.17, false);
                for (int i = -4; i <= 3; i++) {
                    double a = (i + 0.5) * Math.PI / 8.5;
                    c.on(s, a, 0.50 - 0.13 * Math.sin(a * 8.5)).pearl(GOLD, 0, 0, 0.05, 0.30);
                }
                nape(s, chest, GOLD, 0.8);
            }
            case TURQUOISE_COLLAR -> {
                Collar c = new Collar(chest, 2.5, 1.35, 3.7, 3.5);
                c.band(s, 14, new double[] {0.0, 0.2, 1.0}, (i, row) -> row == 0 ? GOLD : OLD_GOLD, (i, row) -> 0.0);
                for (int i = -5; i <= 5; i++) { // golden feathers under it, the middle ones longest
                    Smith at = c.hang(s, i * 0.24, 0.98);
                    double tall = 1.95 - Math.abs(i) * 0.17;
                    at.box(GOLD, -0.10, -0.1, -0.12, 0.10, tall * 0.35, 0.05);
                    at.at(0, tall * 0.3, 0).fang(GOLD, 0.26, tall * 0.7, 0);
                    if (i % 2 == 0) {
                        at.bead(TURQUOISE, 0, tall * 0.3, -0.12, 0.25, 5);
                    }
                }
                for (int i = -3; i <= 3; i++) {
                    double k = 1.0 - Math.abs(i) * 0.15;
                    c.on(s, i * 0.40, 0.55).set(GOLD, TURQUOISE, ROUND, 0, 0, 0, 0.62 * k, 0.86 * k, 0.55, 0.18);
                }
                nape(s, chest, GOLD, 0.5);
            }
            case GALLEON_NECKLACE -> {
                for (int k = 0; k < 3; k++) {
                    s.rod(k == 1 ? OLD_GOLD : GOLD, loop(chest, SHOULDER - k * 0.12, 2.3 + k * 1.3, 0.85, 20), 0.27, 0.27, true);
                }
                for (int side = -1; side <= 1; side += 2) {
                    on(s, chest, side * 2.95, 0.95).plate(GOLD, ROUND, 0, 0, -0.1, 0.72, 0.72, 0.35);
                }
                Smith m = hung(s, chest, 0.0, 4.75, 1.5, 2.6);
                m.plate(GOLD, DISC, 0, 1.15, 0, 1.42, 1.42, 0.4);
                m.plate(OLD_GOLD, DISC, 0, 1.15, -0.4, 1.05, 1.05, 0.06);
                for (int k = 0; k < 3; k++) {
                    m.box(GOLD, -0.62 + (k == 1 ? 0 : 0.15), 0.62 + k * 0.42, -0.62, 0.62 - (k == 1 ? 0 : 0.15), 0.84 + k * 0.42, -0.45);
                }
                nape(s, chest, GOLD, 0.6);
            }
            case ONYX_FANG_COLLAR -> {
                double[][] way = loop(chest, 3.2, 3.0, 1.0, 16);
                for (int i = 0; i <= 16; i++) {
                    if (i % 2 == 0) {
                        s.pearl(ONYX, way[i][0], way[i][1], way[i][2], 0.72);
                    } else {
                        s.pearl(GOLD, way[i][0], way[i][1], way[i][2] - 0.05, 0.40);
                    }
                }
                for (int i = -2; i <= 2; i++) {
                    Collar c = new Collar(chest, 3.2, 3.0, 3.6, 3.8);
                    Smith at = c.hang(s, i * 0.36, 0.25).at(0, 0, -0.25);
                    double tall = 2.5 - Math.abs(i) * 0.42;
                    at.box(OLD_GOLD, -0.42, -0.32, -0.35, 0.42, 0.22, 0.1);
                    at.at(0, 0.2, 0).fang(GOLD, 0.42, tall, -0.22 * i);
                }
                nape(s, chest, GOLD, 0.6);
            }
            case AMETHYST_COLLAR -> {
                Collar c = new Collar(chest, 2.5, 1.35, 3.6, 3.1);
                c.band(s, 14, new double[] {0.0, 0.25, 1.0}, (i, row) -> row == 0 ? GOLD : OLD_GOLD, (i, row) -> 0.0);
                double[] tall = {3.3, 2.5, 2.0, 1.5, 1.1, 0.8};
                for (int i = -5; i <= 5; i++) { // crystals, the middle one a whole point of the stone
                    double k = 0.66 - Math.abs(i) * 0.055;
                    Smith at = c.hang(s, i * 0.25, 0.92).at(0, 0, -0.1);
                    at.box(AMETHYST, -k * 0.72, -0.1, -k * 0.75, k * 0.72, tall[Math.abs(i)] * 0.45, 0.0);
                    at.at(0, tall[Math.abs(i)] * 0.45, 0).fang(AMETHYST, k * 0.86, tall[Math.abs(i)] * 0.55, 0);
                }
                for (int i = -4; i <= 4; i++) {
                    c.on(s, i * 0.31, 0.6).set(GOLD, AMETHYST, LOZENGE, 0, 0, 0, i == 0 ? 0.62 : 0.42, i == 0 ? 0.72 : 0.5, 0.5, 0.16);
                }
                nape(s, chest, GOLD, 0.5);
            }
            case LAPIS_COLLAR -> {
                Collar c = new Collar(chest, 2.3, 1.2, 3.95, 4.6);
                c.band(s, 26, new double[] {0.0, 0.16, 0.86, 1.0}, (i, row) -> row != 1 ? GOLD : i % 2 == 0 ? SAPPHIRE : GOLD, (i, row) -> row == 1 && i % 2 == 0 ? 0.35 : 0.0);
                Smith at = c.on(s, 0.0, 0.62).at(0, 0, -0.12);
                for (int side = -1; side <= 1; side += 2) { // the wings about the great stone
                    for (int k = 0; k < 4; k++) {
                        at.at(side * 0.5, 0.15, -0.05 * k).turn(2, side * (0.75 + k * 0.33)).leaf(GOLD, 0.34, 2.15 - k * 0.22, 0.10);
                    }
                }
                at.set(GOLD, SAPPHIRE, ROUND, 0, 0.1, -0.15, 0.66, 0.95, 0.65, 0.2);
                at.set(GOLD, TURQUOISE, ROUND, 0, -1.25, -0.1, 0.32, 0.32, 0.4, 0.14);
                nape(s, chest, GOLD, 0.8);
            }
            case PEARL_SHELL_NECKLACE -> {
                double[][] way = loop(chest, 3.1, 3.2, 1.0, 10);
                for (int i = 0; i <= 10; i++) {
                    s.pearl(PEARL, way[i][0], way[i][1], way[i][2] - 0.05, 0.44 + 0.10 * Math.sin(Math.PI * i / 10.0));
                }
                Smith m = hung(s, chest, 0.0, 3.7, 1.5, 2.7);
                double[][] rim = new double[15][]; // a scallop: ribs and furrows by turns, spread from its hinge
                for (int k = 0; k < rim.length; k++) {
                    double a = (k - 7) / 7.0 * 1.12;
                    double far = (k % 2 == 1 ? 2.45 : 2.25) - 0.35 * a * a;
                    rim[k] = new double[] {Math.sin(a) * far, 0.1 + Math.cos(a) * far, k % 2 == 1 ? -0.55 : -0.12};
                }
                for (int k = 0; k + 1 < rim.length; k++) {
                    double[] p = rim[k];
                    double[] q = rim[k + 1];
                    m.tone(k / 2 % 2 == 0 ? GOLD : COPPER, k % 2 == 0 ? -0.3 : 0.7, new double[] {0, 0.05, -0.35, p[0], p[1], p[2], q[0], q[1], q[2], 0, 0.05, -0.35}, 0, 1.2, 1.5);
                    m.tone(GOLD, 0.9, new double[] {p[0], p[1], p[2], q[0], q[1], q[2], q[0], q[1], 0.12, p[0], p[1], 0.12}, 0, 0, 0);
                }
                m.plate(GOLD, Smith.CUT, 0, 0.12, -0.05, 0.72, 0.34, 0.5);
                m.pearl(PEARL, 0, 1.62, -0.5, 0.50);
                nape(s, chest, PEARL, 0.6);
            }
            case MOON_NECKLACE -> {
                chain(s, chest, loop(chest, SHOULDER, 3.3, 1.1, 16), GOLD, 0.95, 0.42);
                Smith m = hung(s, chest, -0.1, 3.9, 1.6, 3.2);
                moon(m.at(0, 1.55, 0), 1.6);
                m.rod(GOLD, new double[][] {{0.55, 0.15, -0.2}, {0.62, 0.85, -0.3}}, 0.10, 0.10, false);
                m.stone(DIAMOND, LOZENGE, 0.62, 1.65, -0.15, 0.62, 0.85, 0.42, 0.35);
                m.set(GOLD, DIAMOND, LOZENGE, 0.1, -0.35, -0.1, 0.3, 0.42, 0.35, 0.12);
                nape(s, chest, GOLD, 0.42);
            }
            case SUN_MEDALLION -> {
                chain(s, chest, loop(chest, SHOULDER, 3.1, 1.1, 14), GOLD, 1.1, 0.5);
                sun(hung(s, chest, 0.0, 3.4, 2.0, 3.8).at(0, 1.75, 0), 1.15, 2.05, 12);
                nape(s, chest, GOLD, 0.5);
            }
            case CORSAIR_NECKLACE -> {
                chain(s, chest, loop(chest, SHOULDER, 2.9, 1.1, 14), OLD_GOLD, 1.1, 0.5);
                Smith m = hung(s, chest, 0.0, 3.2, 2.2, 4.2);
                for (int side = -1; side <= 1; side += 2) { // two cutlasses crossed under the skull, their points out beside its jaw
                    Smith b = m.at(0, 2.75, side < 0 ? 0.05 : -0.12).turn(2, side * 1.08);
                    b.rod(GOLD, new double[][] {{0, 0.9, 0}, {-0.10 * side, -0.6, 0}, {0, -1.8, 0}, {0.42 * side, -2.9, 0}}, 0.46, 0.12, false);
                    b.box(OLD_GOLD, -0.60, 0.80, -0.36, 0.60, 1.05, 0.12);
                    b.rod(COPPER, new double[][] {{0, 1.0, 0}, {0, 1.8, 0}}, 0.28, 0.28, false);
                    b.bead(GOLD, 0, 1.95, 0, 0.32, 5);
                }
                skull(m.at(0, 1.35, -0.25), 1.30, GOLD, RUBY);
                nape(s, chest, OLD_GOLD, 0.5);
            }
            case EMERALD_DROP_NECKLACE -> {
                chain(s, chest, loop(chest, SHOULDER, 2.9, 1.15, 14), GOLD, 1.0, 0.46);
                Smith m = hung(s, chest, 0.0, 3.1, 1.5, 3.6);
                scrolls(m, 1.0, EMERALD);
                m.set(GOLD, EMERALD, PEAR, 0, 2.05, 0, 1.12, 1.35, 0.85, 0.24);
                nape(s, chest, GOLD, 0.46);
            }
            case RUBY_HEART_NECKLACE -> {
                chain(s, chest, loop(chest, SHOULDER, 2.8, 1.15, 14), GOLD, 1.05, 0.5);
                Smith m = hung(s, chest, 0.0, 2.9, 2.0, 3.8);
                scrolls(m, 1.35, RUBY);
                m.set(GOLD, RUBY, HEART, 0, 1.95, -0.05, 1.42, 1.42, 0.95, 0.30);
                m.set(GOLD, RUBY, LOZENGE, 0, 0.0, -0.1, 0.3, 0.4, 0.4, 0.14);
                nape(s, chest, GOLD, 0.5);
            }
            case SAPPHIRE_COLLAR -> {
                Collar c = new Collar(chest, 2.4, 1.2, 3.85, 3.9);
                c.band(s, 16, new double[] {0.0, 0.18, 0.88, 1.0}, (i, row) -> row == 1 ? OLD_GOLD : GOLD, (i, row) -> 0.0);
                for (int i = -3; i <= 3; i++) {
                    double k = 1.0 - Math.abs(i) * 0.12;
                    c.on(s, i * 0.41, 0.55).set(GOLD, SAPPHIRE, ROUND, 0, 0, 0, 0.72 * k, 0.98 * k, 0.65, 0.2);
                }
                for (int i = 0; i < 6; i++) {
                    c.on(s, (i - 2.5) * 0.41, 0.68).set(GOLD, SAPPHIRE, LOZENGE, 0, 0, 0, 0.24, 0.3, 0.4, 0.1);
                    c.on(s, (i - 2.5) * 0.41, 1.0).bead(GOLD, 0, 0.05, -0.1, 0.34, 5);
                }
                nape(s, chest, GOLD, 0.6);
            }
            case SERPENT_COLLAR -> serpent(s, chest);
            case DIAMOND_COLLAR -> {
                Collar c = new Collar(chest, 2.5, 1.5, 3.75, 3.7);
                c.band(s, 16, new double[] {0.0, 0.2, 0.86, 1.0}, (i, row) -> row == 1 ? OLD_GOLD : GOLD, (i, row) -> 0.0);
                for (int i = -5; i <= 5; i++) {
                    double k = 1.0 - Math.abs(i) * 0.10;
                    c.on(s, i * 0.27, 0.56).set(GOLD, DIAMOND, ROUND, 0, 0, -0.05, 0.86 * k * (i == 0 ? 1.15 : 1.0), 0.86 * k * (i == 0 ? 1.15 : 1.0), 0.75, 0.16);
                }
                for (int i = -2; i <= 2; i++) {
                    c.hang(s, i * 0.40, 1.0).fang(GOLD, 0.26, 0.8 - Math.abs(i) * 0.1, 0);
                }
                c.hang(s, 0.0, 1.0).set(GOLD, DIAMOND, LOZENGE, 0, 0.75, 0, 0.34, 0.46, 0.4, 0.12);
                nape(s, chest, GOLD, 0.6);
            }
            case NAUTILUS_BROOCH -> {
                Smith at = on(s, chest, 2.15, 2.5).turn(2, -0.25);
                at.plate(COPPER, DISC, 0, 0, 0, 1.55, 1.42, 0.45);
                double[][] way = new double[20][];
                for (int i = 0; i < way.length; i++) {
                    double u = i / (way.length - 1.0);
                    double a = 0.9 + u * 4.6 * Math.PI;
                    double r = 1.12 * (1.0 - u) + 0.05;
                    way[i] = new double[] {Math.cos(a) * r, Math.sin(a) * r * 0.92, -0.55 - 0.45 * u};
                }
                at.rod(COPPER, way, 0.44, 0.12, true);
                for (int i = 0; i < 8; i++) {
                    double a = -2.9 + i * 0.40;
                    at.pearl(PEARL, Math.cos(a) * 1.62, Math.sin(a) * 1.5, -0.1, 0.34 + (i % 3 == 0 ? 0.08 : 0));
                }
            }
            default -> {
            }
        }
    }

    /** The way of a loop round the neck down the chest: from the right shoulder to the left, {@code low} down in the middle, evenly in {@code n} steps. */
    static double[][] loop(Chest chest, double wide, double low, double sharp, int n) {
        int fine = 72;
        double[][] all = new double[fine + 1][];
        double[] gone = new double[fine + 1];
        for (int i = 0; i <= fine; i++) {
            double a = (2.0 * i / fine - 1.0) * HALF_PI;
            double x = wide * Math.sin(a);
            double y = low * Math.pow(Math.max(0.0, Math.cos(a)), sharp);
            all[i] = new double[] {x, y, chest.front(x, y)};
            gone[i] = i == 0 ? 0.0 : gone[i - 1] + Math.sqrt(sq(all[i][0] - all[i - 1][0]) + sq(all[i][1] - all[i - 1][1]) + sq(all[i][2] - all[i - 1][2]));
        }
        double[][] out = new double[n + 1][];
        int k = 0;
        for (int i = 0; i <= n; i++) {
            double to = gone[fine] * i / n;
            while (k < fine - 1 && gone[k + 1] < to) {
                k++;
            }
            double f = Math.max(0.0, Math.min(1.0, (to - gone[k]) / Math.max(1.0E-9, gone[k + 1] - gone[k])));
            out[i] = new double[3];
            for (int c = 0; c < 3; c++) {
                out[i][c] = all[k][c] + (all[k + 1][c] - all[k][c]) * f;
            }
        }
        return out;
    }

    private static double sq(double v) {
        return v * v;
    }

    /** A chain along {@code way}: links by turns flat on the chest and on their edge, {@code tall} high, {@code thick} their half height. */
    private static void chain(Smith s, Chest chest, double[][] way, int[] tones, double tall, double thick) {
        for (int i = 0; i + 1 < way.length; i++) {
            double[] a = way[i];
            double[] b = way[i + 1];
            double[] u = Smith.unit(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
            double len = Math.sqrt(sq(b[0] - a[0]) + sq(b[1] - a[1]) + sq(b[2] - a[2]));
            Smith at = frame(s, (a[0] + b[0]) / 2, (a[1] + b[1]) / 2, (a[2] + b[2]) / 2, u, new double[] {-u[1], u[0], 0});
            double l = len * 0.78;
            double t = thick * 0.55;
            if (i % 2 == 0) {
                double h = tall / 2;
                for (int side = -1; side <= 1; side += 2) {
                    double y0 = side < 0 ? -h : h - t;
                    at.tone(tones, 0, new double[] {-l, y0, -t, l, y0, -t, l, y0 + t, -t, -l, y0 + t, -t}, 0, y0 + t / 2, 0);
                    at.tone(tones, 0, new double[] {-l, side * h, -t, l, side * h, -t, l, side * h, 0.1, -l, side * h, 0.1}, 0, 0, 0);
                    at.tone(tones, 0.8, new double[] {-l, side * (h - t), -t, l, side * (h - t), -t, l, side * (h - t), 0.1, -l, side * (h - t), 0.1}, 0, side * h, 0);
                    at.tone(tones, 0, new double[] {side * l, -h + t, -t, side * (l - t), -h + t, -t, side * (l - t), h - t, -t, side * l, h - t, -t}, side * l, 0, 0);
                }
            } else {
                at.box(tones, -l, -t * 0.62, -thick * 0.95, l, t * 0.62, 0.0);
            }
        }
    }

    /** What closes a necklace: over both shoulders and across the nape. */
    private static void nape(Smith s, Chest chest, int[] tones, double thick) {
        double z = 2.05 + chest.over();
        double t = thick * 0.5;
        double y = -0.02 - Math.max(0.0, chest.over() - 0.32);
        for (int side = -1; side <= 1; side += 2) {
            s.box(tones, side * SHOULDER - t, y - t * 0.7, -2.0 - chest.over(), side * SHOULDER + t, y + t * 0.5, z);
        }
        double[][] way = new double[9][];
        for (int i = 0; i < way.length; i++) {
            double v = i / 4.0 - 1.0;
            way[i] = new double[] {v * SHOULDER, y + 1.15 * (1.0 - v * v), z};
        }
        s.rod(tones, way, t * 1.15, t * 1.15, true);
    }

    /** The frame at a point, x along {@code u}, y toward {@code v} (square to u), z into the body. */
    private static Smith frame(Smith s, double x, double y, double z, double[] u, double[] v) {
        double d = u[0] * v[0] + u[1] * v[1] + u[2] * v[2];
        double[] w = Smith.unit(v[0] - u[0] * d, v[1] - u[1] * d, v[2] - u[2] * d);
        return s.at(x, y, z).axes(u, w, new double[] {u[1] * w[2] - u[2] * w[1], u[2] * w[0] - u[0] * w[2], u[0] * w[1] - u[1] * w[0]});
    }

    /** The frame on the chest at ({@code x}, {@code y}), lying as the chest does there. */
    private static Smith on(Smith s, Chest chest, double x, double y) {
        double e = 0.7;
        double[] u = Smith.unit(2 * e, 0, chest.front(x + e, y) - chest.front(x - e, y));
        return frame(s, x, y, chest.front(x, y) - 0.05, u, new double[] {0, 2 * e, chest.front(x, y + e) - chest.front(x, y - e)});
    }

    /**
     * The frame a pendant hangs in from ({@code x}, {@code y}): straight down, before whatever stands out most behind it, {@code wide} to each side and
     * {@code tall} down.
     */
    private static Smith hung(Smith s, Chest chest, double x, double y, double wide, double tall) {
        double z = 0.0;
        for (int i = 0; i <= 4; i++) {
            for (int k = -2; k <= 2; k++) {
                z = Math.min(z, chest.front(x + k * wide / 2.4, y + tall * i / 4.6));
            }
        }
        return s.at(x, y, z - 0.12);
    }

    /** A collar: the ring between two loops, laid on the chest, bulging a little between its edges. */
    private record Collar(Chest chest, double wide, double low, double wider, double lower) {
        /** A tone or its shift by the piece along it and the row down it. */
        private interface Pick<T> {
            T at(int i, int row);
        }

        double[] point(double a, double r) {
            double x = (this.wide + (this.wider - this.wide) * r) * Math.sin(a);
            double y = (this.low + (this.lower - this.low) * r) * Math.cos(a);
            return new double[] {x, y, this.chest.front(x, y) - 0.12 - 0.34 * Math.sin(Math.PI * Math.max(0.0, Math.min(1.0, r)))};
        }

        void band(Smith s, int n, double[] rows, Pick<int[]> tones, Pick<Double> by) {
            for (int i = 0; i < n; i++) {
                double a = (2.0 * i / n - 1.0) * HALF_PI;
                double b = (2.0 * (i + 1) / n - 1.0) * HALF_PI;
                for (int k = 0; k + 1 < rows.length; k++) {
                    double[] p = this.point(a, rows[k]);
                    double[] q = this.point(b, rows[k]);
                    double[] r = this.point(b, rows[k + 1]);
                    double[] t = this.point(a, rows[k + 1]);
                    s.tone(tones.at(i, k), by.at(i, k), new double[] {p[0], p[1], p[2], q[0], q[1], q[2], r[0], r[1], r[2], t[0], t[1], t[2]}, p[0], p[1], p[2] + 4.0);
                }
                double[] p = this.point(a, 1.0); // its lower edge, down to the chest
                double[] q = this.point(b, 1.0);
                s.tone(tones.at(i, rows.length - 2), 0.7, new double[] {p[0], p[1], p[2], q[0], q[1], q[2], q[0], q[1], q[2] + 0.3, p[0], p[1], p[2] + 0.3}, 0, 0, p[2]);
            }
        }

        /** The frame at {@code a} along it and {@code r} down it, lying in it, y away from the neck. */
        Smith on(Smith s, double a, double r) {
            double[] p = this.point(a, r);
            double[] l = this.point(a - 0.08, r);
            double[] m = this.point(a + 0.08, r);
            double[] h = this.point(a, r - 0.1);
            double[] k = this.point(a, r + 0.1);
            return frame(s, p[0], p[1], p[2], Smith.unit(m[0] - l[0], m[1] - l[1], m[2] - l[2]), new double[] {k[0] - h[0], k[1] - h[1], k[2] - h[2]});
        }

        /** ... for what hangs from it: straight down but for a little of the collar's own spread. */
        Smith hang(Smith s, double a, double r) {
            double[] p = this.point(a, r);
            double lean = Math.sin(a) * 0.45;
            double z = Math.min(p[2], this.chest.front(p[0], p[1] + 1.4) - 0.12);
            return s.at(p[0], p[1], z).turn(2, -lean);
        }
    }

    /** Scrolls of gold to both sides of a pendant's head, a small stone in each. */
    private static void scrolls(Smith m, double wide, int[] stones) {
        for (int side = -1; side <= 1; side += 2) {
            m.rod(GOLD, new double[][] {{0, 0.15, 0}, {side * wide * 0.7, -0.25, -0.1}, {side * wide * 1.25, 0.15, -0.1}, {side * wide * 1.2, 0.75, -0.1}, {side * wide * 0.75, 0.8, -0.12},
                {side * wide * 0.72, 0.42, -0.14}}, 0.24, 0.12, false);
            m.set(GOLD, stones, ROUND, side * wide * 1.55, -0.15, -0.05, 0.32, 0.32, 0.4, 0.13);
        }
    }

    private static void moon(Smith s, double r) {
        int n = 14;
        double[][] out = new double[n + 1][];
        double[][] in = new double[n + 1][];
        for (int i = 0; i <= n; i++) {
            double a = Math.toRadians(-20.0 - 250.0 * i / n) - 0.15; // open to the upper right
            out[i] = new double[] {Math.cos(a) * r, -Math.sin(a) * r};
            double b = 1.0 - Math.sin(Math.PI * i / n) * 0.62;
            in[i] = new double[] {Math.cos(a) * r * b, -Math.sin(a) * r * b};
        }
        for (int i = 0; i < n; i++) {
            double[] mid = {(out[i][0] + in[i][0]) / 2, (out[i][1] + in[i][1]) / 2};
            double[] mie = {(out[i + 1][0] + in[i + 1][0]) / 2, (out[i + 1][1] + in[i + 1][1]) / 2};
            s.tone(GOLD, 0, new double[] {out[i][0], out[i][1], 0, out[i + 1][0], out[i + 1][1], 0, mie[0], mie[1], -0.5, mid[0], mid[1], -0.5}, mid[0], mid[1], 0.6);
            s.tone(GOLD, 0, new double[] {in[i][0], in[i][1], 0, in[i + 1][0], in[i + 1][1], 0, mie[0], mie[1], -0.5, mid[0], mid[1], -0.5}, mid[0], mid[1], 0.6);
        }
    }

    /** The sun with its face: a disc of radius {@code r}, rays out to {@code far}. */
    private static void sun(Smith s, double r, double far, int rays) {
        for (int i = 0; i < rays; i++) {
            Smith at = s.turn(2, 2.0 * Math.PI * i / rays);
            boolean tall = i % 2 == 0;
            at.at(0, -r * 0.82, -0.05).leaf(tall ? GOLD : OLD_GOLD, r * 0.30, tall ? far - r * 0.75 : (far - r) * 0.8, 0.12);
        }
        s.plate(OLD_GOLD, DISC, 0, 0, 0, r, r, 0.35);
        s.egg(GOLD, 0, 0, -0.3, r * 0.82, r * 0.82, 0.42, 10);
        double z = -0.3 - 0.44;
        for (int side = -1; side <= 1; side += 2) {
            s.face(OLD_GOLD[4], new double[] {side * r * 0.42, -r * 0.24, z, side * r * 0.16, -r * 0.24, z, side * r * 0.16, -r * 0.10, z, side * r * 0.42, -r * 0.10, z}, 0, 0, 0);
        }
        s.box(GOLD, -r * 0.07, -r * 0.18, z - 0.14, r * 0.07, r * 0.16, z + 0.1);
        s.face(OLD_GOLD[4], new double[] {-r * 0.28, r * 0.32, z, r * 0.28, r * 0.32, z, r * 0.18, r * 0.42, z, -r * 0.18, r * 0.42, z}, 0, 0, 0);
    }

    /** A skull {@code r} to each side, stones for eyes. */
    private static void skull(Smith s, double r, int[] bone, int[] eyes) {
        s.egg(bone, 0, -r * 0.18, 0, r * 0.98, r * 0.92, r * 0.72, 8);
        s.box(bone, -r * 0.50, r * 0.38, -r * 0.62, r * 0.50, r * 1.02, r * 0.1);
        double z = -r * 0.73;
        for (int side = -1; side <= 1; side += 2) {
            s.plate(OLD_GOLD, ROUND, side * r * 0.40, -r * 0.08, z + 0.12, r * 0.33, r * 0.33, 0.06);
            s.bead(eyes, side * r * 0.40, -r * 0.08, z + 0.12, r * 0.24, 6);
            s.box(bone, side * r * 0.72 - r * 0.14, r * 0.12, z + r * 0.18, side * r * 0.72 + r * 0.14, r * 0.38, 0);
        }
        int dark = OLD_GOLD[4];
        s.face(dark, new double[] {0, r * 0.12, z - 0.02, r * 0.13, r * 0.36, z - 0.02, 0, r * 0.32, z - 0.02, -r * 0.13, r * 0.36, z - 0.02}, 0, 0, 0);
        double t = -r * 0.62 - 0.02;
        s.face(dark, new double[] {-r * 0.46, r * 0.66, t, r * 0.46, r * 0.66, t, r * 0.46, r * 0.72, t, -r * 0.46, r * 0.72, t}, 0, 0, 0);
        for (int k = -1; k <= 1; k++) {
            s.face(dark, new double[] {k * r * 0.25 - r * 0.03, r * 0.48, t, k * r * 0.25 + r * 0.03, r * 0.48, t, k * r * 0.25 + r * 0.03, r * 0.92, t, k * r * 0.25 - r * 0.03, r * 0.92, t}, 0, 0, 0);
        }
    }

    /** The snake round the neck: twice about it on the right, its head raised in the middle of the chest. */
    private static void serpent(Smith s, Chest chest) {
        double[][] low = loop(chest, 3.3, 3.5, 1.0, 26);
        double[][] high = loop(chest, 3.0, 1.75, 1.0, 20);
        for (double[] p : low) {
            p[2] -= 0.35;
        }
        for (double[] p : high) {
            p[2] -= 0.3;
        }
        s.rod(GOLD, java.util.Arrays.copyOfRange(low, 0, 14), 0.62, 0.66, true);
        s.rod(GOLD, java.util.Arrays.copyOfRange(low, 13, 27), 0.66, 0.40, true);
        s.rod(OLD_GOLD, high, 0.55, 0.55, true);
        Smith h = hung(s, chest, 0.0, 2.7, 1.0, 2.0).at(0, 0, -0.45).turn(0, -0.22);
        // the head: broad at the jaws, a flat brow, narrow at the nose
        double[][] rows = {{-0.35, 0.55, 0.45}, {0.35, 1.05, 0.72}, {1.0, 0.92, 0.66}, {1.75, 0.42, 0.36}};
        for (int i = 0; i + 1 < rows.length; i++) {
            double[] a = rows[i];
            double[] b = rows[i + 1];
            double my = (a[0] + b[0]) / 2;
            for (int side = -1; side <= 1; side += 2) {
                h.tone(GOLD, 0, new double[] {0, a[0], -a[2], side * a[1] * 0.7, a[0], -a[2] * 0.85, side * b[1] * 0.7, b[0], -b[2] * 0.85, 0, b[0], -b[2]}, 0, my, 0.4);
                h.tone(OLD_GOLD, 0, new double[] {side * a[1] * 0.7, a[0], -a[2] * 0.85, side * a[1], a[0], 0.1, side * b[1], b[0], 0.1, side * b[1] * 0.7, b[0], -b[2] * 0.85}, 0, my, 0.4);
            }
        }
        h.tone(GOLD, 0.6, new double[] {-0.29, 1.75, -0.31, 0.29, 1.75, -0.31, 0.42, 1.75, 0.1, -0.42, 1.75, 0.1}, 0, 0, 0);
        for (int side = -1; side <= 1; side += 2) {
            h.at(side * 0.62, 0.72, -0.60).turn(1, side * 0.5).stone(EMERALD, ROUND, 0, 0, 0, 0.26, 0.20, 0.16, 0.5);
            h.rod(RUBY, new double[][] {{0, 1.75, -0.12}, {0, 2.25, -0.2}, {side * 0.22, 2.7, -0.18}}, 0.10, 0.06, false);
            h.face(OLD_GOLD[4], new double[] {side * 0.12, 1.45, -0.50, side * 0.22, 1.45, -0.48, side * 0.22, 1.56, -0.46, side * 0.12, 1.56, -0.48}, 0, 0, 1);
        }
        nape(s, chest, GOLD, 1.0);
    }
}
