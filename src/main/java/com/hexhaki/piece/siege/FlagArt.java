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
package com.hexhaki.piece.siege;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.ShipLook;

/**
 * A flag over an island as a 3D mesh, pure: a tarred pole on a cairn of stones, a gilt ball on its top, and the crew's own flag (the ships'
 * canvas: fleet/ShipLook, 32 by 16 cells) hoisted on it as high as it has been fought for, its cloth running in the wind. Drawn by
 * client/siege/IslandFlagRenderer from the pole's foot.
 */
public final class FlagArt {
    /** The pole's height and half width (blocks). */
    public static final double POLE = 7.2;
    static final double HALF = 0.075;
    /** The cloth: its length, its height, and how high its lower edge hangs at first and once it is up. */
    public static final double LONG = 3.6;
    public static final double TALL = 1.8;
    static final double LOW = 0.9;
    static final double HIGH = POLE - TALL - 0.25;
    /** Its cells to a bend: the cloth is drawn in strips this many cells wide. */
    static final int STRIP = 2;

    private FlagArt() {
    }

    /** The height of the cloth's lower edge with {@code up} (0 to 1) of the way climbed. */
    public static double edge(double up) {
        return LOW + (HIGH - LOW) * Math.max(0.0, Math.min(1.0, up));
    }

    /** How far the cloth is blown aside {@code u} (0 at the pole to 1) along it, {@code v} (0 to 1) up it, at {@code t} ticks. */
    static double blown(double u, double v, double t) {
        double wave = Math.sin(u * 7.2 - t * 0.21 + v * 0.7) * 0.7 + Math.sin(u * 12.5 - t * 0.33 - v * 1.1) * 0.3;
        return wave * 0.3 * u * (0.55 + 0.45 * u);
    }

    /** How far its fly end droops. */
    static double droop(double u, double t) {
        return -(0.16 + 0.05 * Math.sin(t * 0.07)) * u * u;
    }

    /** The whole of it at {@code t} ticks: the flag {@code cells} at {@code up} of the pole, blowing toward {@code yaw} (degrees). */
    public static void flag(FireMesh.Sink sink, byte[] cells, double up, double yaw, double light, double t) {
        double a = Math.toRadians(yaw);
        double fx = -Math.sin(a);
        double fz = Math.cos(a);
        pole(sink, light);
        double foot = edge(up);
        double cw = LONG / ShipLook.FLAG_W;
        double ch = TALL / ShipLook.FLAG_H;
        for (int cy = 0; cy < ShipLook.FLAG_H; cy++) {
            double v1 = 1.0 - cy / (double) ShipLook.FLAG_H;
            double v0 = 1.0 - (cy + 1) / (double) ShipLook.FLAG_H;
            for (int cx = 0; cx < ShipLook.FLAG_W; ) {
                int from = cx;
                int cell = cells[cy * ShipLook.FLAG_W + cx];
                do {
                    cx++;
                } while (cx < ShipLook.FLAG_W && cx % STRIP != 0 && cells[cy * ShipLook.FLAG_W + cx] == cell);
                double u0 = from / (double) ShipLook.FLAG_W;
                double u1 = cx / (double) ShipLook.FLAG_W;
                double slope = (blown(u1, v1, t) - blown(u0, v1, t)) / ((cx - from) * cw);
                double shade = light * Math.max(0.55, Math.min(1.1, 0.93 + slope * 0.45));
                int rgb = cell <= 0 || cell > ShipLook.PALETTE.length ? 0xEFE6D2 : ShipLook.PALETTE[cell - 1] == 0 ? 0x17171C : ShipLook.PALETTE[cell - 1];
                int argb = lit(rgb, shade);
                double[] p = new double[12];
                corner(p, 0, u0, v0, foot, fx, fz, t);
                corner(p, 3, u1, v0, foot, fx, fz, t);
                corner(p, 6, u1, v1, foot, fx, fz, t);
                corner(p, 9, u0, v1, foot, fx, fz, t);
                sink.quad(p, new int[] {argb, argb, argb, argb});
            }
        }
        // the two rings it runs on
        for (double v : new double[] {0.04, 0.96}) {
            box(sink, 0.0, foot + v * TALL, 0.0, HALF + 0.035, 0.035, HALF + 0.035, 0xD9A93C, light);
        }
    }

    private static void corner(double[] p, int at, double u, double v, double foot, double fx, double fz, double t) {
        double out = HALF + 0.03 + u * LONG * 0.985;
        double side = blown(u, v, t);
        p[at] = fx * out + fz * side;
        p[at + 1] = foot + v * TALL + droop(u, t) * (0.7 + 0.3 * v);
        p[at + 2] = fz * out - fx * side;
    }

    private static void pole(FireMesh.Sink sink, double light) {
        // the cairn, stones laid round the foot
        for (int i = 0; i < 9; i++) {
            double a = i * Math.PI * 2.0 / 9.0 + 0.2 * FireMesh.rand(i, 3);
            double r = 0.36 + 0.1 * FireMesh.rand(i, 4);
            double s = 0.15 + 0.06 * FireMesh.rand(i, 5);
            box(sink, Math.cos(a) * r, s * 0.7, Math.sin(a) * r, s, s * 0.75, s * 0.9, FireMesh.mix(0x6F7378, 0x8E9298, FireMesh.rand(i, 6)), light);
        }
        for (int i = 0; i < 5; i++) {
            double a = i * Math.PI * 2.0 / 5.0 + 0.5;
            box(sink, Math.cos(a) * 0.19, 0.32, Math.sin(a) * 0.19, 0.13, 0.12, 0.12, FireMesh.mix(0x7C8086, 0x999DA3, FireMesh.rand(i, 9)), light);
        }
        box(sink, 0.0, POLE * 0.5, 0.0, HALF, POLE * 0.5, HALF, 0x5A3D22, light);
        for (double y : new double[] {1.4, 3.9}) {
            box(sink, 0.0, y, 0.0, HALF + 0.02, 0.05, HALF + 0.02, 0x3A2714, light);
        }
        box(sink, 0.0, POLE + 0.08, 0.0, 0.13, 0.09, 0.13, 0xE0B040, light);
        box(sink, 0.0, POLE + 0.2, 0.0, 0.07, 0.05, 0.07, 0xF4D06A, light);
    }

    static int lit(int rgb, double k) {
        int r = (int) Math.min(255, (rgb >> 16 & 255) * k);
        int g = (int) Math.min(255, (rgb >> 8 & 255) * k);
        int b = (int) Math.min(255, (rgb & 255) * k);
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** A box round (x, y, z), its faces lit as Minecraft lights a block's. */
    private static void box(FireMesh.Sink sink, double x, double y, double z, double hx, double hy, double hz, int rgb, double light) {
        int top = lit(rgb, light);
        int ew = lit(rgb, light * 0.62);
        int ns = lit(rgb, light * 0.8);
        int low = lit(rgb, light * 0.5);
        double x0 = x - hx;
        double x1 = x + hx;
        double y0 = y - hy;
        double y1 = y + hy;
        double z0 = z - hz;
        double z1 = z + hz;
        face(sink, top, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        face(sink, low, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        face(sink, ns, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        face(sink, ns, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
        face(sink, ew, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        face(sink, ew, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
    }

    private static void face(FireMesh.Sink sink, int argb, double... xyz) {
        sink.quad(xyz, new int[] {argb, argb, argb, argb});
    }

    /** A flag's cells as text, a letter each. */
    public static String pack(byte[] cells) {
        StringBuilder out = new StringBuilder(cells.length);
        for (byte cell : cells) {
            out.append((char) ('A' + Math.max(0, Math.min(ShipLook.PALETTE.length, cell))));
        }
        return out.toString();
    }

    /** ... and back; anything else is plain cloth. */
    public static byte[] unpack(String text) {
        byte[] cells = ShipLook.blankFlag();
        if (text.length() == cells.length) {
            for (int i = 0; i < cells.length; i++) {
                int cell = text.charAt(i) - 'A';
                cells[i] = (byte) (cell < 0 || cell > ShipLook.PALETTE.length ? 0 : cell);
            }
        }
        return cells;
    }
}
