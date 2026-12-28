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

import com.hexhaki.piece.family.Outing;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What a player's partner says of their own accord ({@code assets/hexhaki/talk/hearts.txt}, one line a line: {@code word tempers | words},
 * see the file's head): out of nowhere, coming over for a kiss, counting the days, jealous, on a date (family/Outing), and of whatever happens about them, where a stranger would say a stranger's words. Pure, read once.
 */
public final class HeartLines {
    public static final String PATH = "/assets/hexhaki/talk/hearts.txt";
    /** The words that are not a date's. */
    public static final String[] WORDS = {"love", "lean", "left", "days", "wed", "jealous", "sulk", "forgiven", "sulk_wish", "forgiven_wish", "sulk_jewels", "forgiven_jewels", "done", "broken", "sun",
        "morning", "evening", "night", "rain", "storm", "wounded", "bounty", "haki", "playerwon", "playerfell", "seakingslain", "scared", "realm",
        "murder", "hush", "peek", "allclear", "mourn", "plead", "dread", "shield", "safe", "marines", "buster", "roof"};
    /** What the sea's people call out as something happens (npc/SeaLines) that a partner has words of their own for: a stranger's are not theirs. */
    private static final Set<String> OWN = Set.of("morning", "evening", "night", "rain", "storm", "wounded", "bounty", "haki", "playerwon",
        "playerfell", "seakingslain", "scared", "murder", "hush", "peek", "allclear", "mourn", "plead", "dread", "shield", "safe", "marines", "buster", "roof");

    /** One line: of what, in which tempers (empty: any), its words. */
    public record Line(String word, Set<String> tempers, String text) {
    }

    private static HeartLines loaded;
    private final List<Line> lines;

    public HeartLines(List<Line> lines) {
        this.lines = lines;
    }

    public List<Line> lines() {
        return this.lines;
    }

    /** Those of {@link #OWN} that are about one player: a partner has them only for their own. */
    private static final Set<String> ABOUT = Set.of("wounded", "bounty", "haki", "playerwon", "playerfell");

    /** Whether {@code event} is about one player (what they did, or what became of them). */
    public static boolean about(String event) {
        return ABOUT.contains(event);
    }

    /** A partner's word for {@code event} (one of npc/SeaLines' own), or null where anyone's will do (a shout in a fight). */
    public static String own(String event) {
        return event.equals("idle") ? "love" : OWN.contains(event) ? event : null;
    }

    /** Every word there is: {@link #WORDS} and each date's own. */
    public static List<String> words() {
        List<String> out = new ArrayList<>(Arrays.asList(WORDS));
        for (Outing outing : Outing.values()) {
            out.add(outing.asked());
            out.add(outing.waits());
            for (int i = 1; i <= Outing.BEATS; i++) {
                out.add(outing.beat(i));
            }
            out.add(outing.ends());
        }
        return out;
    }

    public static HeartLines read(InputStream stream) throws IOException {
        List<Line> out = new ArrayList<>();
        try (BufferedReader in = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            String raw;
            int number = 0;
            while ((raw = in.readLine()) != null) {
                number++;
                String line = raw.strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                int bar = line.indexOf(" | ");
                String[] head = bar < 0 ? new String[0] : line.substring(0, bar).trim().split("\\s+");
                if (head.length != 2) {
                    throw new IOException("hearts.txt line " + number + ": word tempers | words");
                }
                out.add(new Line(head[0], head[1].equals("*") ? Set.of() : new HashSet<>(Arrays.asList(head[1].split(","))), line.substring(bar + 3).trim()));
            }
        }
        return new HeartLines(out);
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized HeartLines get() {
        if (loaded == null) {
            try (InputStream in = HeartLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new HeartLines(List.of()) : read(in);
            } catch (IOException failure) {
                loaded = new HeartLines(List.of());
            }
        }
        return loaded;
    }

    /** Every line of {@code word} in {@code temper}. */
    public List<String> find(String word, String temper) {
        List<String> out = new ArrayList<>();
        String t = temper.toLowerCase(Locale.ROOT);
        for (Line line : this.lines) {
            if (line.word().equals(word) && (line.tempers().isEmpty() || line.tempers().contains(t))) {
                out.add(line.text());
            }
        }
        return out;
    }

    /**
     * One of them for {@code roll}, the player called {@code called}, the days counted {@code days}; "" if there is none. Two times in three
     * one of the temper's own, where it has any.
     */
    public String pick(String word, String temper, int roll, String called, long days) {
        List<String> found = this.find(word, temper);
        if (found.isEmpty()) {
            return "";
        }
        String t = temper.toLowerCase(Locale.ROOT);
        List<String> own = new ArrayList<>();
        for (Line line : this.lines) {
            if (line.word().equals(word) && line.tempers().contains(t)) {
                own.add(line.text());
            }
        }
        List<String> from = !own.isEmpty() && Math.floorMod(roll / 7, 3) != 0 ? own : found;
        return from.get(Math.floorMod(roll, from.size())).replace("{player}", called).replace("{days}", Long.toString(days));
    }
}
