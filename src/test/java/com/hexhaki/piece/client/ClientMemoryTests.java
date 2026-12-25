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
package com.hexhaki.piece.client;

import com.hexhaki.piece.Check;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Nothing the client keeps of a world outlives it: what is kept by a body's number is let go of, and no body or level is held by a name. */
public final class ClientMemoryTests {
    /** A body or a level kept by name in the client's code. */
    private static final Pattern NAMED = Pattern.compile("^    (?:private |public )?static (?:volatile )?(?:[a-z]+\\.)*(?:ClientLevel|Level|LivingEntity|Entity|"
        + "Player|LocalPlayer|AbstractClientPlayer|Mob|Civilian|SeaFighter|FleetShip|SeaBeast|LegendBoss) (\\w+)(?: = null)?;", Pattern.MULTILINE);

    public static void main(String[] args) throws Exception {
        Map<Integer, String> bodies = ClientMemory.of(new HashMap<>());
        Set<Integer> told = ClientMemory.of(new HashSet<>());
        String[] held = {"a level"};
        ClientMemory.holds(() -> held[0] = null);
        bodies.put(7, "a stranger's clothes");
        told.add(7);
        ClientMemory.released();
        Check.that(held[0] == null && bodies.size() == 1 && told.size() == 1, "another dimension: the level left is let go of, the rest kept");
        held[0] = "the next level";
        Check.that(ClientMemory.forget() >= 2 && held[0] == null && bodies.isEmpty() && told.isEmpty(), "a world left leaves nothing behind");

        // every body and every level kept by name is let go of somewhere: by its own user (name = null), by its scene (the level's own
        // change, asked every tick), or by ClientMemory
        int named = 0;
        List<String> missed = new ArrayList<>();
        try (Stream<Path> files = Files.walk(Path.of("src/main/java/com/hexhaki/piece/client"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                String source = Files.readString(file);
                for (Matcher m = NAMED.matcher(source); m.find(); ) {
                    String name = m.group(1);
                    named++;
                    if (!source.contains(name + " = null") && !source.contains("if(level==" + name + ")return;") && !source.contains("if(l!=" + name + "){")) {
                        missed.add(file.getFileName() + " " + name);
                    }
                }
            }
        }
        Check.that(missed.isEmpty(), "bodies and levels a world left would be held by: " + missed);
        Check.that(named > 8, "the bodies and levels kept by name were found: " + named);
        Check.done("ClientMemoryTests");
    }
}
