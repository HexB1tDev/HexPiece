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

/**
 * 5.5.2 (the owner: "your next task is going to be to optimize the ships to make sure they don't lag"): what of a ship is drawn by how
 * far the viewer is off her hull (pure; client/fleet/FleetRenderer asks it every frame). Her model, her sails and her carving always;
 * her furniture (every piece's cubes, most of them inside her rooms) only within {@link #FURNITURE} (beyond, a few pixels behind her
 * walls); her lanterns' light over her model (each lit face cut into squares, client/fleet/LitGeo) only within {@link #LIGHTS} (beyond,
 * drawn whole as by day: the light Minecraft gives her as a whole stays).
 */
public final class ShipDetail {
    /** How far off her hull (blocks) her furniture and her lights are still drawn. */
    public static final double FURNITURE = 40.0;
    public static final double LIGHTS = 56.0;

    private ShipDetail() {
    }

    /** Whether her furniture is drawn for a viewer {@code off} blocks off her hull. */
    public static boolean furniture(double off) {
        return off <= FURNITURE;
    }

    /** Whether her lanterns' light is laid over her model for a viewer {@code off} blocks off her hull. */
    public static boolean lights(double off) {
        return off <= LIGHTS;
    }
}
