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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.pika.SolarArt;
import com.hexhaki.piece.radiance.Prism;

/**
 * The Light fruit's reworked art off-game (pika/SolarArt), with the glow pass drawn as JikiShots draws it; the player at the origin
 * facing +z, the right hand at about (-0.35, 1.45, 0.6), as FxPreview's own Light shots place it.
 * <p>
 * pklaser:t:reach, pkbeam:t:reach, pkcharge:t:charge, pkburst:t:radius, pkbullet:t, pkbead:t, pkdodge:t, pkkick:t, pkimpact:t, pkreflect:t,
 * pkflare:t, pkmirror:t, pkpalm:t, pkankle:t:charge, pkslash:t, pkwave:fade, pkecho:t, pkpath:t.
 */
public final class PikaShots {
    private PikaShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("pk") || !java.util.List.of("pklaser", "pkbeam", "pkcharge", "pkburst", "pkbullet",
            "pkbead", "pkdodge", "pkkick", "pkimpact", "pkreflect", "pkflare", "pkmirror", "pkpalm", "pkankle", "pkslash", "pkwave", "pkecho",
            "pkpath").contains(move[0])) {
            return false;
        }
        double t = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        double k = move.length > 2 ? Double.parseDouble(move[2]) : 1.0;
        double hx = -0.35 - eye[0];
        double hy = 1.45 - eye[1];
        double hz = 0.6 - eye[2];
        Prism.begin(JikiShots.cards(sink), 1);
        try {
            switch (move[0]) {
                case "pklaser" -> SolarArt.laser(sink, hx, hy, hz, 1.0 - eye[0], 1.0 - eye[1], k - eye[2], 0.25, t, 3);
                case "pkbeam" -> SolarArt.beam(sink, hx, hy, hz, -eye[0], 1.0 - eye[1], k - eye[2], 1.2, t, 3);
                case "pkcharge" -> SolarArt.charge(sink, hx, hy, hz, t, k, 3);
                case "pkburst" -> SolarArt.burst(sink, -eye[0], 1.0 - eye[1], 16.0 - eye[2], k, t, 3);
                case "pkbullet" -> SolarArt.bullet(sink, -eye[0], 3.0 - eye[1], 8.0 - eye[2], 0.4, -0.6, 2.0, 0.5, t, 3);
                case "pkbead" -> SolarArt.beadHit(sink, -eye[0], 0.3 - eye[1], 8.0 - eye[2], 1.4, t, 3);
                case "pkdodge" -> SolarArt.dodge(sink, -eye[0], 1.0 - eye[1], -eye[2], 1.0, t, 3);
                case "pkkick" -> SolarArt.kick(sink, -eye[0], 1.0 - eye[1], 1.2 - eye[2], 0, 0.15, 1, 3.2, t, 3);
                case "pkimpact" -> SolarArt.impact(sink, -eye[0], 1.0 - eye[1], 1.2 - eye[2], 1.6, t, 3);
                case "pkreflect" -> SolarArt.reflect(sink, -eye[0], 1.0 - eye[1], 6.0 - eye[2], 0, 0, -1, 1.0, t, 3);
                case "pkflare" -> SolarArt.flare(sink, -eye[0], 1.0 - eye[1], -eye[2], 1.6, t, 3);
                case "pkmirror" -> SolarArt.mirror(sink, -eye[0], 1.3 - eye[1], 0.55 - eye[2], 0, 0, 1, t, 3);
                case "pkpalm" -> SolarArt.palm(sink, hx, hy, hz, t, 3);
                case "pkankle" -> SolarArt.ankle(sink, 0.15 - eye[0], 0.15 - eye[1], 0.1 - eye[2], t, k, 3);
                case "pkslash" -> SolarArt.slash(sink, -eye[0], 1.2 - eye[1], 0.4 - eye[2], 0.3, 0.9, -0.3, 2.4, -2.2, 3.2, t);
                case "pkwave" -> SolarArt.wave(sink, -eye[0], 1.0 - eye[1], 4.0 - eye[2], 0, 1, 3.0, t);
                case "pkecho" -> SolarArt.echo(sink, -eye[0], 1.0 - eye[1], 3.0 - eye[2], t, 1);
                case "pkpath" -> SolarArt.path(sink, -eye[0], 1.3 - eye[1], 0.5 - eye[2], 4.0 - eye[0], 1.0 - eye[1], 24.0 - eye[2], t, 3);
                default -> {
                    return false;
                }
            }
        } finally {
            Prism.end();
        }
        return true;
    }
}
