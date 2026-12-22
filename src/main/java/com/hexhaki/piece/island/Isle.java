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
package com.hexhaki.piece.island;

/**
 * An island on the chart: its number, its name, its shape (world/IslandField: its middle, its radius, its coast's three phases), who holds
 * it (world/IslandSide), its town's place ({@code town} false: it has none) and people, what is made there and what is wanted there, who
 * found it, and whose it is ("" no one's; {@code mine}: the one who looks at the chart), and the tax its people pay a day.
 */
public record Isle(long id, String name, int x, int z, float radius, float a, float b, float c, int side, boolean town, int townX, int townZ,
                   int people, String made, String wanted, String finder, String owner, boolean mine, int tax) {
    /** As world/IslandField has it. */
    public double[] shape() {
        return new double[] {this.x, this.z, this.radius, this.a, this.b, this.c};
    }
}
