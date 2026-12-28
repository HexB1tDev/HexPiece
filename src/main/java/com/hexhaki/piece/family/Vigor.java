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
package com.hexhaki.piece.family;

/**
 * How much a player's husband or wife can take (pure): many times what they were born with, so that a life at a pirate's side is not over with the
 * first stray blow, and no more than that: they bleed, they run home once they are badly hurt (family/Homeward) and they can die. What they are worth to
 * whoever strikes them down, and how strong others take them for, stays what they were born with. Their wounds close as a player's do
 * (progress/RecoveryRules, server/Vigors).
 */
public final class Vigor {
    /** The whole bar of one who is married. */
    public static final double HEALTH = 500.0;

    private Vigor() {
    }

    /** The whole bar of one born with {@code born}, married or not. */
    public static double most(double born, boolean wed) {
        return wed ? Math.max(born, HEALTH) : born;
    }

    /** Their health once a bar of {@code was} has become one of {@code now}: the same share of it, neither wounded nor healed by it. */
    public static float share(float health, double was, double now) {
        if (was <= 0.0 || health <= 0.0F) {
            return health;
        }
        return (float) Math.min(now, health * now / was);
    }
}
