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
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** No tick waits for land that is still being made: a long look ends where the world does, and the server asks piece/Loaded about chunks. */
public final class LoadedTests {
    /** The game's own answers, true from the moment a chunk is wanted: isLoaded, hasChunkAt, and the heightmaps, which wait for it. */
    private static final Pattern GAME = Pattern.compile("\\.(m_46749_|m_46805_|m_6924_)\\(");
    /** Where they may stand: Loaded itself, land asked for first (LandPlot, RuinServer.ready), and the finished fruits as they were left. */
    private static final Pattern MAY = Pattern.compile("piece/Loaded\\.java|server/LandPlot\\.java|/client/|/bajrang/|server/(Bajrang|BlockHomie|Gomu|Ikoku)\\w*\\.java");

    public static void main(String[] args) throws Exception {
        Check.that(Loaded.share(3.0, 3.0, 9.0, 12.0, (x, z) -> x == 0 && z == 0) == 1.0, "a look within one chunk goes all the way");
        Check.that(Loaded.share(3.0, 3.0, 90.0, 12.0, (x, z) -> x > 0) == 0.0, "a shot in land that is gone goes nowhere");
        Check.that(Loaded.share(8.0, 8.0, 108.0, 8.0, (x, z) -> true) == 1.0, "a look over land that is there goes all the way");
        double east = Loaded.share(8.0, 8.0, 108.0, 8.0, (x, z) -> x < 3);
        Check.that(Math.abs(east * 100.0 - 40.0) < 0.2 && 8.0 + east * 100.0 < 48.0, "it ends short of the first chunk that is not there");
        double west = Loaded.share(8.0, 8.0, -92.0, 8.0, (x, z) -> x >= -2);
        Check.that(8.0 - west * 100.0 > -32.0 && 8.0 - west * 100.0 < -31.7, "to the west as to the east");

        // any look, against a walk along it in small steps
        Random r = new Random(5);
        int short_ = 0;
        for (int n = 0; n < 4000; n++) {
            double ax = r.nextDouble() * 64.0 - 32.0;
            double az = r.nextDouble() * 64.0 - 32.0;
            double bx = ax + (r.nextDouble() - 0.5) * 300.0;
            double bz = az + (r.nextDouble() - 0.5) * 300.0;
            Set<Long> gone = new HashSet<>();
            for (int k = 0; k < 60; k++) {
                gone.add((long) (r.nextInt(24) - 12) << 32 | (r.nextInt(24) - 12) & 0xFFFFFFFFL);
            }
            gone.remove((long) ((int) Math.floor(ax) >> 4) << 32 | ((int) Math.floor(az) >> 4) & 0xFFFFFFFFL);
            double share = Loaded.share(ax, az, bx, bz, (x, z) -> !gone.contains((long) x << 32 | z & 0xFFFFFFFFL));
            for (int k = 0; k <= 400; k++) {
                double u = share * k / 400.0;
                int cx = (int) Math.floor(ax + (bx - ax) * u) >> 4;
                int cz = (int) Math.floor(az + (bz - az) * u) >> 4;
                Check.that(!gone.contains((long) cx << 32 | cz & 0xFFFFFFFFL), "no part of the look that is left lies in a chunk that is not there");
            }
            short_ += share < 1.0 ? 1 : 0;
        }
        Check.that(short_ > 400, "looks were cut short: " + short_);

        List<String> asks = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/hexhaki/piece"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                String name = file.toString().replace('\\', '/');
                if (!MAY.matcher(name).find() && GAME.matcher(Files.readString(file)).find()) {
                    asks.add(file.getFileName().toString());
                }
            }
        }
        Check.that(asks.isEmpty(), "the server asks Loaded whether land is there, not the game: " + asks);
        Check.done("LoadedTests");
    }
}
