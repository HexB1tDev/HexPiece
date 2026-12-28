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

import com.hexhaki.piece.Standing;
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
 * 4.2.7 (the owner: "We need like reactions to every different like rank for every single thing ... You need like thousands ... of
 * interactions"): what the sea's people say by where the player stands, read from {@code assets/hexhaki/talk/standing.txt} (one line a
 * line: {@code speaker situation bands tempers | words}, see the file's head): pure, read once (npc/SeaTalk asks it; TalkTests).
 */
public final class SeaLines {
    public static final String PATH = "/assets/hexhaki/talk/standing.txt";
    public static final String[] SPEAKERS = {"pirate", "marine", "civilian"};
    public static final String[] SITUATIONS = {"greet", "who", "news", "invite", "insult", "kind", "chat", "topic0", "topic1", "topic2", "topic3",
        "topic4", "topic5", "seaking", "brag", "joke", "advice", "rumours", "compliment", "drink",
        // 4.7.2 (the owner: "more like reactions to admirals, King of the Pirates, like the speech bubbles showing up for everyone"): said out
        // loud when a player of some name comes near (server/NpcBarks), by who they are
        "react"};
    /**
     * 4.7.2 (the owner: "more voice lines, more events"): what a fighter or a townsperson shouts in the world, whoever is near (band *):
     * a fighter's battle cry, struck, a win, running, a comrade down; a townsperson's hurt and scared.
     */
    public static final String[] FIGHTER_EVENTS = {"battle", "struck", "victory", "flee", "allydown", "idle", "playerfell", "bounty",
        "rain", "storm", "night", "haki", "seakingslain", "morning", "evening", "wounded",
        // weighing a foe (npc/Wits)
        "outmatched", "callhelp", "charge", "yield", "lost",
        // a Buster Call over the island it is on
        "buster"};
    /**
     * A squad come ashore for somebody (server/LandingServer), its leader's words: marching off, at a place to search, nobody there, back aboard;
     * the ships about to shell the place; and one aboard a ship of the blockade, to somebody putting to sea (server/BlockadeServer). */
    public static final String[] LANDING_EVENTS = {"march", "search", "noone", "aboard", "shells", "heave"};
    /**
     * 4.7.4: and both: "idle", a word to itself or its crew now and then with a player near to hear it; "playerfell", a player died near
     * it; "bounty", a player near it got a new bounty.
     */
    public static final String[] TOWN_EVENTS = {"hurt", "scared", "idle", "playerfell", "bounty", "rain", "storm", "night", "haki",
        "playerwon", "seakingslain", "morning", "evening", "wounded",
        // afraid (server/Fear)
        "murder", "hush", "peek", "allclear", "mourn", "plead", "dread",
        // a man before somebody weaker (server/Shields)
        "shield", "safe",
        // Marines off a warship marching through the street (server/LandingServer)
        "marines",
        // a Buster Call over the island: running for their lives, and under a roof (server/Fear)
        "buster", "roof"};

    /**
     * 4.7.6: which word an NPC standing about says unprompted (server/NpcBarks.idle), for a draw {@code roll} (0 to 1): in
     * a storm, rain or the night, most of the time that; else its own "idle" word.
     */
    public static String idleWord(boolean storm, boolean rain, boolean night, double roll) {
        if (storm && roll < 0.7) {
            return "storm";
        }
        if (rain && roll < 0.6) {
            return "rain";
        }
        if (night && roll < 0.5) {
            return "night";
        }
        return "idle";
    }

    /** The same with the hour of the day in it ({@code time}, 0 to 23999): the morning and the evening have words of their own. */
    public static String idleWord(boolean storm, boolean rain, long time, double roll) {
        String word = idleWord(storm, rain, time >= 13500L && time < 23000L, roll);
        String hour = Chatter.hour(time);
        return word.equals("idle") && roll < 0.45 && (hour.equals("morning") || hour.equals("evening")) ? hour : word;
    }

    /**
     * 4.8.0 (the owner: "more messages ... to literally everything in the tab"): more answers to the topics' page (npc/SeaTalk.topic), by
     * the topic's index: kept here so the pool grows without code; they join its own few (n of n + 2 times).
     */
    public static final String[] LORE = {"lore0", "lore1", "lore2", "lore3", "lore4", "lore5"};

    /** One line: whose, when, for which bands and tempers (empty: every one), its words. */
    public record Line(String speaker, String situation, Set<String> bands, Set<String> tempers, String text) {
    }

    private static SeaLines loaded;
    private final List<Line> lines;

    SeaLines(List<Line> lines) {
        this.lines = lines;
    }

    public List<Line> lines() {
        return this.lines;
    }

    public static SeaLines read(InputStream stream) throws IOException {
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
                if (head.length != 4) {
                    throw new IOException("standing.txt line " + number + ": speaker situation bands tempers | words");
                }
                out.add(new Line(head[0], head[1], set(head[2]), set(head[3]), line.substring(bar + 3).trim()));
            }
        }
        return new SeaLines(out);
    }

    static Set<String> set(String list) {
        return list.equals("*") ? Set.of() : new HashSet<>(Arrays.asList(list.split(",")));
    }

    /** The lines from the jar (read once; none if they cannot be read). */
    public static synchronized SeaLines get() {
        if (loaded == null) {
            try (InputStream in = SeaLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new SeaLines(List.of()) : read(in);
            } catch (IOException failure) {
                loaded = new SeaLines(List.of());
            }
        }
        return loaded;
    }

    /** These lines from now on (the tests: they read the file where it is made, not from a jar). */
    public static synchronized void use(SeaLines lines) {
        loaded = lines;
    }

    /** Every line {@code speaker} has for {@code situation} to a player of {@code band}, in its {@code temper}. */
    public List<String> find(String speaker, String situation, String band, String temper) {
        List<String> out = new ArrayList<>();
        String t = temper.toLowerCase(Locale.ROOT);
        for (Line line : this.lines) {
            if (line.speaker().equals(speaker) && line.situation().equals(situation) && (line.bands().isEmpty() || line.bands().contains(band))
                && (line.tempers().isEmpty() || line.tempers().contains(t))) {
                out.add(line.text());
            }
        }
        return out;
    }

    /** {@code line} with the player's title, bounty or merit, and the speaker's own name in it. */
    public static String fill(String line, Standing standing, String name) {
        return line.replace("{title}", standing.title()).replace("{figure}", standing.figure()).replace("{name}", name == null ? "" : name);
    }
}
