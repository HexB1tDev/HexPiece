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

import java.util.Set;

/**
 * 5.1.1 (the owner's pack prompt: "While an authorized player holds a kit ... raycast eye-to-reticle in ship-local space. Draw a thin
 * green outline and translucent preview on the closest compatible, empty, visible socket within reach ... Give occupied, incompatible
 * and locked locations distinct feedback and a reason"): which of her slots a held kit is pointed at (pure: client/fleet/KitAim shows
 * and fits it; FleetTests).
 */
public final class KitPick {
    /** What a pointed-at slot is for the held kit: it fits there, the slot is taken, or the slot is for another kind. */
    public static final int FITS = 0;
    public static final int TAKEN = 1;
    public static final int WRONG = 2;

    /** The pick: her slot's index and what it is for the kit. */
    public record Pick(int slot, int state) {
    }

    /** How far the look may reach, and how close it must pass a slot's middle (beyond its own size). */
    public static final double REACH = 6.0;
    public static final double SLACK = 0.6;

    private KitPick() {
    }

    /** A slot's middle in her frame: its shapes' middle, or its anchor. */
    public static double[] middle(ShipType.Slot slot) {
        if (slot.solids().isEmpty()) {
            return slot.anchor().clone();
        }
        double x = 0;
        double y = 0;
        double z = 0;
        for (Prism p : slot.solids()) {
            x += p.cx;
            y += (p.minY + p.maxY) * 0.5;
            z += p.cz;
        }
        int n = slot.solids().size();
        return new double[] {x / n, y / n, z / n};
    }

    /** A slot's size (its widest half-extent: how near the look must pass it). */
    public static double size(ShipType.Slot slot) {
        double r = 0.4;
        for (Prism p : slot.solids()) {
            r = Math.max(r, Math.max(Math.max(p.a, p.b), (p.maxY - p.minY) * 0.5));
        }
        return Math.min(1.5, r);
    }

    /**
     * The slot the look ({@code eye}, unit {@code look}, both in her frame) points at, for a kit of {@code kind}: the nearest empty slot
     * of its kind within reach if there is one, else the nearest other slot (taken, or another kind: its feedback), else null.
     */
    public static Pick pick(ShipType bare, Set<String> installed, String kind, double[] eye, double[] look) {
        Pick best = null;
        double bestScore = Double.MAX_VALUE;
        Pick other = null;
        double otherScore = Double.MAX_VALUE;
        for (int i = 0; i < bare.slots.size(); i++) {
            ShipType.Slot slot = bare.slots.get(i);
            double[] m = middle(slot);
            double rx = m[0] - eye[0];
            double ry = m[1] - eye[1];
            double rz = m[2] - eye[2];
            double along = rx * look[0] + ry * look[1] + rz * look[2];
            if (along <= 0.2 || along > REACH) {
                continue;
            }
            double px = rx - look[0] * along;
            double py = ry - look[1] * along;
            double pz = rz - look[2] * along;
            double off = Math.sqrt(px * px + py * py + pz * pz);
            if (off > size(slot) + SLACK) {
                continue;
            }
            double score = off + along * 0.05;
            boolean fits = slot.kind().equals(kind) && !installed.contains(slot.socket());
            if (fits && score < bestScore) {
                bestScore = score;
                best = new Pick(i, FITS);
            } else if (!fits && score < otherScore) {
                otherScore = score;
                other = new Pick(i, installed.contains(slot.socket()) ? TAKEN : WRONG);
            }
        }
        return best != null ? best : other;
    }
}
