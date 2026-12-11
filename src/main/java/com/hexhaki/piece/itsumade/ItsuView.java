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
package com.hexhaki.piece.itsumade;

/**
 * After 4.8.2 (the owner: "The yokai beam ... You can't see the beam in your screen"): where one's own Itsumade's fire leaves in first
 * person (client/itsumade/ItsuFx, tools/preview/ItsuPreview --fp). Its body is not drawn there (the eye is between its eyes:
 * ItsuForm.eyeOffset) and its beak is out of sight under the brow, so the charge's ball, the Yokai Beam and Devil Embers leave from just
 * under the middle of the view, as the dragon's fire does (client/dragon/UoFx.mouthWay). Pure, so the preview draws the same.
 */
public final class ItsuView {
    /** This far ahead of the eye along the way and below its line (blocks). */
    public static final double FIRST_AHEAD = 4.0;
    public static final double FIRST_UNDER = 1.9;
    /** The charge's ball as if the beak gaped this wide (blocks: ItsuArt.ballRadius). */
    public static final double FIRST_GAPE = 0.95;

    private ItsuView() {
    }

    /** {@link #FIRST_AHEAD} along {@code w} (unit) from {@code eye} and {@link #FIRST_UNDER} down the view's up (world). */
    public static double[] underView(double[] eye, double[] w) {
        // the view's up: the world's up less its part along the way (the way straight up or down: the world's up)
        double ux = -w[0] * w[1];
        double uy = 1.0 - w[1] * w[1];
        double uz = -w[2] * w[1];
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ul < 1.0E-4) {
            ux = 0.0;
            uy = 1.0;
            uz = 0.0;
            ul = 1.0;
        }
        return new double[] {eye[0] + w[0] * FIRST_AHEAD - ux / ul * FIRST_UNDER, eye[1] + w[1] * FIRST_AHEAD - uy / ul * FIRST_UNDER,
            eye[2] + w[2] * FIRST_AHEAD - uz / ul * FIRST_UNDER};
    }
}
