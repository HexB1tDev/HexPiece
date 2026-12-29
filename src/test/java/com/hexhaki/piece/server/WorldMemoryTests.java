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
package com.hexhaki.piece.server;

import com.hexhaki.piece.Check;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Nothing the server keeps of a world outlives it: every table of the server's code that comes and goes is let go of as it closes. */
public final class WorldMemoryTests {
    /** A table of the server package that is filled and emptied as the world runs. */
    private static final Pattern TABLE = Pattern.compile("static (?:final )?(?:java\\.util\\.)?(?:Map|List|Set|Deque|Queue)<[^=;(){}]*> (\\w+)\\s*=\\s*([^;]*new [^;]*);");

    public static void main(String[] args) throws Exception {
        Map<UUID, Long> times = WorldMemory.of(new HashMap<>());
        List<String> live = WorldMemory.of(new ArrayList<>());
        Set<UUID> told = WorldMemory.of(new HashSet<>());
        times.put(UUID.randomUUID(), 1_000_000L);
        live.add("a move");
        told.add(UUID.randomUUID());
        Check.that(WorldMemory.forget() >= 3 && times.isEmpty() && live.isEmpty() && told.isEmpty(), "a closed world leaves nothing behind");

        // every table in the source that is both filled and emptied goes through WorldMemory
        int kept = 0;
        List<String> missed = new ArrayList<>();
        try (Stream<Path> files = Files.list(Path.of("src/main/java/com/hexhaki/piece/server"))) {
            for (Path file : files.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                String source = Files.readString(file);
                for (Matcher m = TABLE.matcher(source); m.find(); ) {
                    String name = m.group(1);
                    boolean filled = Pattern.compile("\\b" + name + "\\.(put|add|computeIfAbsent|merge|putIfAbsent|compute|addLast|offer|push)\\(").matcher(source).find();
                    boolean emptied = Pattern.compile("\\b" + name + "\\.(remove|clear|poll|pop|keySet\\(\\)|values\\(\\)|entrySet\\(\\)|iterator)").matcher(source).find();
                    if (m.group(2).startsWith("WorldMemory.of(") || m.group(2).startsWith("WorldMemory.times(")) {
                        kept++;
                    } else if (filled && (emptied || times(m.group())) && !file.endsWith("WorldMemory.java")) {
                        missed.add(file.getFileName() + " " + name);
                    }
                }
            }
        }
        Check.that(missed.isEmpty(), "tables a closed world would leave behind: " + missed);
        Check.that(kept > 150, "the server's tables were found: " + kept);

        // for real: a class of moves loaded and filled, then the world closes
        Field states = Class.forName("com.hexhaki.piece.server.SeaShipsServer").getDeclaredField("NEXT");
        states.setAccessible(true);
        Check.that(Modifier.isStatic(states.getModifiers()), "SeaShipsServer.NEXT is the server's");
        @SuppressWarnings("unchecked")
        Map<UUID, Long> next = (Map<UUID, Long>) states.get(null);
        next.put(UUID.randomUUID(), 5L);
        WorldMemory.forget();
        Check.that(next.isEmpty(), "the next world's ships wait on no other world's clock");
        Collection<?> none = next.values();
        Check.that(none.isEmpty(), "nothing is left");
        Check.done("WorldMemoryTests");
    }

    /** A table of times: even one that only ever grows would hold the next world to the clock of the last. */
    private static boolean times(String table) {
        return table.contains(", Long> ");
    }
}
