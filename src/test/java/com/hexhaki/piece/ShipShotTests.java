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
package com.hexhaki.piece;

import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Minecraft's own shots against every hull of the fleet (ShipType.shotMet, fleet/ShipShots): what is thrown from under the keel, from the water
 * beside her or from her hold does not come through her planks; what is shot over her rail, across her deck or down on her from above does.
 */
public final class ShipShotTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");

    private ShipShotTests() {
    }

    public static void main(String[] args) throws Exception {
        int under = 0;
        int beside = 0;
        int over = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = ShipTypes.get(id);
            for (double z = t.minZ + 2.0; z <= t.maxZ - 2.0; z += 1.0) {
                double w = t.halfWidth(z, t.deckY - 0.1);
                if (w < 1.2 || t.halfWidth(z, t.deckY - 1.5) < w * 0.6) { // (her overhanging ends: the sea is seen past them)
                    continue;
                }
                double head = t.deckY + 1.6;
                String at = id + " at z " + z;
                // from the bottom of the sea, straight up and aslant, at somebody's head on her deck
                for (double x : new double[] {-w * 0.6, 0.0, w * 0.6}) {
                    for (double off : new double[] {-w * 0.5, 0.0, w * 0.5}) { // (further out it would come over her rail)
                        double u = t.shotMet(x + off, t.minY - 6.0, z + off * 0.5, x, head, z);
                        Check.that(u > 0.0 && u < 1.0, at + ": thrown from under her keel, it does not come through");
                        double y = t.minY - 6.0 + (head - t.minY + 6.0) * u;
                        Check.that(y < t.deckY, at + ": and stops at her bottom or her side, under her deck (" + y + ")");
                        under++;
                    }
                }
                // from the water beside her, rising at a foot on her deck: her side stops it
                for (int side = -1; side <= 1; side += 2) {
                    double u = t.shotMet(side * (w + 6.0), t.deckY - 6.0, z, 0.0, t.deckY + 0.4, z);
                    Check.that(u > 0.0, at + ": thrown from the water beside her at a foot on her deck, her side stops it");
                    beside++;
                    // from aboard her own rail, away and down at the sea well off her: it leaves her
                    double x = side * (w - 0.6);
                    double out = t.shotMet(x, head, z, side * (w + 14.0), head - 3.0, z);
                    if (t.upperMet(x, head, z, side * (w + 14.0), head - 3.0, z, 0.0) < 0.0) {
                        Check.that(out < 0.0, at + ": shot over her own rail it flies on (" + out + ")");
                        over++;
                    }
                }
                Check.that(t.shotMet(0.0, head, z, 0.0, t.minY - 1.0, z) > 0.0, at + ": shot straight down it stops in her");
            }
        }
        Check.that(under > 400 && beside > 100 && over > 60, "every hull was shot at: " + under + ", " + beside + ", " + over);

        String shots = Files.readString(SRC.resolve("fleet/ShipShots.java"));
        Check.that(shots.contains("(flown ? ship.before : ship.frame).toLocal("), "a ship under way does not run past a shot");
        Check.that(shots.contains("EventPriority.HIGHEST") && shots.contains("SKIP_ENTITY"), "nobody is struck through her planks");
        Check.that(shots.contains("held.hexpiece$inGround(false)"), "an arrow falls from a ship that is gone");
        Check.that(Files.readString(SRC.resolve("mixin/LivingEntityMixin.java")).contains("ShipShots.hidden("), "a monster under her sees nobody aboard");
        String mixins = Files.readString(Path.of("src/main/resources/hexpiece.mixins.json"));
        Check.that(mixins.contains("\"ProjectileMixin\"") && mixins.contains("\"ArrowAccessor\""), "both mixins are listed");
        Check.done("ShipShotTests");
    }
}
