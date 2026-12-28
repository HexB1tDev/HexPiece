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
package com.hexhaki.piece.ancient;

import com.hexhaki.piece.fleet.ShipType;

/**
 * How an ancient cannon stands on a ship (pure): on a carriage of its own, in the place of the gun it is set into, turned and laid as that gun
 * is. The measures are its model's (assets/hexpiece/geo/cannons: the deck at 0, the muzzle toward -z, sixteen to a block); every ship's rail is
 * another height, so it is sized to hers.
 */
public final class AncientMount {
    /** Its trunnions over the deck, its mouth in front of them, the top of its barrel over the deck (blocks, at its own size). */
    public static final double TRUNNION = 16.48 / 16.0;
    public static final double MOUTH = 22.528 / 16.0;
    static final double TOP = 21.6 / 16.0;
    /** Its carriage: how far it reaches before and behind the middle it turns about, and to either side. */
    private static final double AHEAD = 8.71 / 16.0;
    private static final double BEHIND = 8.47 / 16.0;
    private static final double ASIDE = 9.1 / 16.0;
    /** How near the middle of a gun's place the rail stands at the nearest, and the room a gunner's body takes. */
    private static final double RAIL = 0.5;
    private static final double BODY = 0.32;
    /** The bones of its model that lay its barrel and run it back. */
    public static final String PITCH = "bow_gun_pitch";
    public static final String SLIDE = "bow_gun_slide";
    /** A gunner's eye over the deck, and how far under it the barrel stays where the ship's rail allows it. */
    private static final double EYE = 1.62;
    private static final double UNDER = 0.15;

    private AncientMount() {
    }

    /** Whether {@code gun} can give its place to one: a single barrel on a carriage that can be taken off (never a turret). */
    public static boolean takes(ShipType type, ShipType.Gun gun) {
        return gun.muzzles().size() == 1 && gun.socket() != null && type.slot(gun.socket()) != null;
    }

    /**
     * Its size in the place of {@code gun}: as high as that gun's own trunnions, so it clears the same rail; longer toward that gun's own
     * length as far as its gunner still sees over it.
     */
    public static double size(ShipType type, ShipType.Gun gun) {
        double deck = type.slot(gun.socket()).anchor()[1];
        double[] trunnion = type.pivots.get(gun.pitchBone());
        ShipType.Point mouth = type.points.get(gun.muzzles().get(0));
        double[] f = gun.forward();
        double ahead = (mouth.x() - trunnion[0]) * f[0] + (mouth.y() - trunnion[1]) * f[1] + (mouth.z() - trunnion[2]) * f[2];
        ShipType.Point stands = type.points.get(gun.operator());
        double eye = (stands == null ? deck : stands.y()) + EYE - UNDER - deck;
        return Math.max((trunnion[1] - deck) / TRUNNION, Math.min(ahead / MOUTH, eye / TOP));
    }

    /**
     * The point of her deck it stands on and turns about (her frame, blocks): the place of {@code gun}, set back from the rail as far as its
     * wheels need when it is turned all the way, never into who mans it.
     */
    public static double[] foot(ShipType type, ShipType.Gun gun) {
        double[] at = type.slot(gun.socket()).anchor();
        double[] f = gun.forward();
        double size = size(type, gun);
        double turn = Math.toRadians(Math.max(Math.abs(gun.yawMin()), Math.abs(gun.yawMax())));
        double wants = size * (AHEAD * Math.cos(turn) + ASIDE * Math.sin(turn)) - RAIL;
        ShipType.Point stands = type.points.get(gun.operator());
        double has = stands == null ? wants : (at[0] - stands.x()) * f[0] + (at[2] - stands.z()) * f[2] - BODY - size * BEHIND;
        double back = Math.max(0.0, Math.min(wants, has));
        return new double[] {at[0] - f[0] * back, at[1], at[2] - f[2] * back};
    }

    /** Where {@code gun} faces at rest (degrees about her upright axis, from her bow). */
    public static double heading(ShipType.Gun gun) {
        return Math.toDegrees(Math.atan2(-gun.forward()[0], -gun.forward()[2]));
    }

    /**
     * Its glass, deep in its mouth, where its light is born, into {@code pos} and its barrel's way into {@code dir} (her frame, blocks): laid at
     * {@code alpha} and {@code beta} (radians), its barrel run back {@code back} blocks.
     */
    public static void glass(ShipType type, ShipType.Gun gun, AncientGun ancient, double alpha, double beta, double back, double[] pos, double[] dir) {
        double[] foot = foot(type, gun);
        double size = size(type, gun);
        double h = Math.toRadians(heading(gun)) + alpha;
        dir[0] = -Math.sin(h) * Math.cos(beta);
        dir[1] = Math.sin(beta);
        dir[2] = -Math.cos(h) * Math.cos(beta);
        double out = ancient.glass / 16.0 * size - back;
        pos[0] = foot[0] + dir[0] * out;
        pos[1] = foot[1] + TRUNNION * size + dir[1] * out;
        pos[2] = foot[2] + dir[2] * out;
    }
}
