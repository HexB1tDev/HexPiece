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
package com.hexhaki.piece.npc;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;

/**
 * What the sea's people say to one another ({@code assets/hexhaki/talk/chatter.txt}, one conversation a line: {@code first second when |
 * words | words ...}, the two of them in turn, see the file's head). Pure, read once; server/ChatterServer has them said.
 */
public final class Chatter {
    public static final String PATH = "/assets/hexhaki/talk/chatter.txt";
    public static final String[] WHO = {"civilian", "pirate", "marine", "kid", "partner", "friend", "child", "grown"};
    public static final String[] WHEN = {"any", "morning", "day", "evening", "night", "rain", "storm", "sea", "ashore"};
    /** Those of {@link #WHO} who are somebody's own. */
    public static final List<String> OWN = List.of("partner", "friend", "child", "grown");

    /** One conversation: who begins, who answers, when, and what is said in turn. */
    public record Exchange(String first, String second, String when, List<String> says) {
        /** Whether it is of a player's own family's. */
        public boolean own() {
            return OWN.contains(this.first) || OWN.contains(this.second);
        }
    }

    private static Chatter loaded;
    private final List<Exchange> all;

    Chatter(List<Exchange> all) {
        this.all = all;
    }

    public List<Exchange> all() {
        return this.all;
    }

    public static Chatter read(InputStream stream) throws IOException {
        List<Exchange> out = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String raw;
            int number = 0;
            while ((raw = in.readLine()) != null) {
                number++;
                String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split(" \\| ");
                String[] head = parts[0].trim().split("\\s+");
                if (head.length != 3 || parts.length < 3) {
                    throw new IOException("chatter.txt line " + number + ": first second when | words | words");
                }
                out.add(new Exchange(head[0], head[1], head[2], Arrays.stream(parts).skip(1).map(String::strip).toList()));
            }
        }
        return new Chatter(out);
    }

    /** The conversations from the jar (none if they cannot be read). */
    public static synchronized Chatter get() {
        if (loaded == null) {
            try (InputStream in = Chatter.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new Chatter(List.of()) : read(in);
            } catch (IOException failure) {
                loaded = new Chatter(List.of());
            }
        }
        return loaded;
    }

    /** What {@code first} and {@code second} may talk of {@code now} (some of {@link #WHEN}; "any" always is). */
    public List<Exchange> find(String first, String second, Collection<String> now) {
        List<Exchange> out = new ArrayList<>();
        for (Exchange one : this.all) {
            if (one.first().equals(first) && one.second().equals(second) && (one.when().equals("any") || now.contains(one.when()))) {
                out.add(one);
            }
        }
        return out;
    }

    /** What the moment is to those who talk: the hour of the day {@code time} (0 to 23999), the weather, a deck under them or not. */
    public static List<String> moment(long time, boolean rain, boolean storm, boolean aboard) {
        List<String> now = new ArrayList<>();
        now.add(hour(time));
        if (storm) {
            now.add("storm");
        } else if (rain) {
            now.add("rain");
        }
        now.add(aboard ? "sea" : "ashore");
        return now;
    }

    /** Which part of the day {@code time} (0 to 23999) is. */
    public static String hour(long time) {
        return time >= 23000L || time < 3000L ? "morning" : time < 11000L ? "day" : time < 13500L ? "evening" : "night";
    }

    /** How long {@code said} is given before it is answered (ticks). */
    public static int pause(String said) {
        return Math.min(110, 34 + (int) Math.round(said.length() * 1.1));
    }
}
