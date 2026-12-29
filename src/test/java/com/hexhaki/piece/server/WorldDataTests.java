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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;

/** The world's own files: written whole, read however damaged they are, laid by at every start; and no table of times grows for ever. */
public final class WorldDataTests {
    private static final Path SERVER = Path.of("src/main/java/com/hexhaki/piece/server");

    public static void main(String[] args) throws Exception {
        readers();
        numbers();
        ages();
        Check.done("WorldDataTests");
    }

    /** Every file goes through WorldData, and no reader believes a count or a name it finds in one. */
    private static void readers() throws Exception {
        int files = 0;
        List<String> raw = new ArrayList<>();
        List<String> believed = new ArrayList<>();
        Pattern count = Pattern.compile("(?:int \\w = |\\w < )\\w+\\.m_128451_\\(\"\\w+\"\\)");
        Pattern who = Pattern.compile("(\\w+)\\.m_128342_\\((\"\\w+\"(?: \\+ \\w)?)\\)");
        try (Stream<Path> all = Files.walk(Path.of("src/main/java/com/hexhaki/piece"))) {
            for (Path file : all.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                String name = file.getFileName().toString();
                String source = Files.readString(file);
                if (source.contains("extends SavedData") && !name.equals("WorldData.java")) {
                    raw.add(name);
                }
                Matcher load = Pattern.compile("static \\w+ load\\(CompoundTag \\w+\\) \\{").matcher(source);
                if (!source.contains("extends WorldData") || !load.find()) {
                    continue;
                }
                files++;
                int end = load.end();
                for (int depth = 1; depth > 0; end++) {
                    depth += source.charAt(end) == '{' ? 1 : source.charAt(end) == '}' ? -1 : 0;
                }
                String reader = source.substring(load.end(), end);
                if (count.matcher(reader).find()) {
                    believed.add(name + ": a count");
                }
                if (Pattern.compile("(?<!try \\{\\n {0,40})Long\\.parseLong").matcher(reader).find()) {
                    believed.add(name + ": a number");
                }
                for (Matcher m = who.matcher(reader); m.find(); ) {
                    if (!reader.contains(m.group(1) + ".m_128403_(" + m.group(2) + ")")) {
                        believed.add(name + ": who " + m.group(2));
                    }
                }
            }
        }
        Check.that(files >= 22, "the world's files were found: " + files);
        Check.that(raw.isEmpty(), "written over the old file by the game itself: " + raw);
        Check.that(believed.isEmpty(), "a damaged file would be read for ever or not at all: " + believed);
        String data = Files.readString(SERVER.resolve("WorldData.java"));
        Check.that(data.contains("Files.move(fresh, file") && data.contains("ServerAboutToStartEvent") && data.contains("laid(world.resolve(folder))"),
            "written beside the old file and put in its place, mended and laid by before the world is read");
    }

    private static void numbers() {
        CompoundTag tag = new CompoundTag() {
            @Override
            public int m_128451_(String key) {
                return switch (key) {
                    case "endless" -> Integer.MAX_VALUE;
                    case "less" -> Integer.MIN_VALUE;
                    default -> 2;
                };
            }

            @Override
            public Set<String> m_128431_() {
                return new TreeSet<>(Set.of("a", "b", "c", "d"));
            }
        };
        Check.that(WorldData.many(tag, "endless") == 4 && WorldData.many(tag, "less") == 0 && WorldData.many(tag, "right") == 2, "a count is at most what is there");
        Check.that(WorldData.number("-42") == -42L && WorldData.number("") == null && WorldData.number("4x") == null
            && WorldData.number("99999999999999999999") == null, "a word that is no number is passed over");
    }

    private static void ages() {
        Map<UUID, Long> times = WorldMemory.times(new HashMap<>());
        long now = 10_000_000L;
        UUID lately = UUID.randomUUID();
        UUID later = UUID.randomUUID();
        for (int i = 0; i < 1000; i++) {
            times.put(UUID.randomUUID(), now - WorldMemory.OLD - 1 - i);
        }
        times.put(lately, now - WorldMemory.OLD);
        times.put(later, now + 500L);
        Check.that(WorldMemory.aged(now) >= 1000 && times.size() == 2 && times.containsKey(lately) && times.containsKey(later), "only the times of long ago go");
        WorldMemory.forget();
        Check.that(times.isEmpty(), "and all of them with the world");
    }
}
