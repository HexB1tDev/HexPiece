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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** What holds for every fruit's clips. */
final class Clips {
    private Clips() {
    }

    /**
     * No clip whose name starts with {@code prefix} stoops: these bodies have no waist, so none bends the back more than a few degrees or tips
     * the body forward, and none keys a leg or the head. At least {@code least} clips are looked at.
     */
    static void upright(String prefix, int least) throws Exception {
        int clips = 0;
        try (java.util.stream.Stream<Path> list = Files.list(Path.of("src/main/resources/assets/hexhaki/player_animation"))) {
            for (Path file : (Iterable<Path>) list::iterator) {
                if (!file.getFileName().toString().startsWith(prefix)) {
                    continue;
                }
                clips++;
                String json = Files.readString(file);
                Check.that(json.contains("\"degrees\": true"), file.getFileName() + ": in degrees");
                Check.that(!json.contains("\"leftLeg\"") && !json.contains("\"rightLeg\"") && !json.contains("\"head\""), file.getFileName() + ": no leg, no head");
                int bends = 0;
                Matcher bend = Pattern.compile("\"(?:torso|body)\"\\s*:\\s*\\{[^}]*\"bend\"\\s*:\\s*(-?[0-9.]+)").matcher(json);
                while (bend.find()) {
                    bends++;
                    Check.that(Math.abs(Double.parseDouble(bend.group(1))) <= 11.0, file.getFileName() + " stands upright: " + bend.group(1));
                }
                Matcher tip = Pattern.compile("\"body\"\\s*:\\s*\\{[^}]*\"pitch\"\\s*:\\s*(-?[0-9.]+)").matcher(json);
                while (tip.find()) {
                    Check.that(Math.abs(Double.parseDouble(tip.group(1))) <= 0.1, file.getFileName() + " is not tipped over: " + tip.group(1));
                }
                Check.that(bends > 0 || !json.contains("\"bend\"") || !json.contains("\"body\""), file.getFileName() + ": its back was read");
            }
        }
        Check.that(clips >= least, "every " + prefix + " clip looked at: " + clips);
    }
}
