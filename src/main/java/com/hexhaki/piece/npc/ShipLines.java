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

import com.hexhaki.piece.family.ShipLife;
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
 * What those who live aboard a player's ship say of the voyage, read once from {@code assets/hexhaki/talk/aboard.txt}: one line a line,
 * {@code who word tempers | words} (the file's head has the lists). Pure.
 */
public final class ShipLines {
    public static final String PATH = "/assets/hexhaki/talk/aboard.txt";
    public static final String[] WHO = {"partner", "friend", "child", "grown"};

    /** One line: whose, of what, in which tempers (empty: any), its words. */
    public record Line(String who, String word, Set<String> tempers, String text) {
    }

    private static ShipLines loaded;
    private final List<Line> lines;

    ShipLines(List<Line> lines) {
        this.lines = lines;
    }

    public List<Line> lines() {
        return this.lines;
    }

    public static ShipLines read(InputStream stream) throws IOException {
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
                if (head.length != 3) {
                    throw new IOException("aboard.txt line " + number + ": who word tempers | words");
                }
                out.add(new Line(head[0], head[1], head[2].equals("*") ? Set.of() : new HashSet<>(Arrays.asList(head[2].split(","))),
                    line.substring(bar + 3).trim()));
            }
        }
        return new ShipLines(out);
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized ShipLines get() {
        if (loaded == null) {
            try (InputStream in = ShipLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new ShipLines(List.of()) : read(in);
            } catch (IOException failure) {
                loaded = new ShipLines(List.of());
            }
        }
        return loaded;
    }

    /** Every line {@code who} of {@code temper} has for {@code word}. */
    public List<String> find(String who, ShipLife.Word word, String temper) {
        List<String> out = new ArrayList<>();
        String t = temper.toLowerCase(Locale.ROOT);
        for (Line line : this.lines) {
            if (line.who().equals(who) && line.word().equals(word.key()) && (line.tempers().isEmpty() || line.tempers().contains(t))) {
                out.add(line.text());
            }
        }
        return out;
    }

    /** {@code line} with what was seen in its {it} ("a cod", "an octopus": {@code name} as the game has it). */
    public static String it(String line, String name) {
        String called = name.toLowerCase(Locale.ROOT);
        return line.replace("{it}", (called.isEmpty() || "aeiou".indexOf(called.charAt(0)) < 0 ? "a " : "an ") + called);
    }

    /** One of them for {@code roll}, the player called {@code called}; "" if there is none. */
    public String pick(String who, ShipLife.Word word, String temper, int roll, String called) {
        List<String> found = this.find(who, word, temper);
        return found.isEmpty() ? "" : found.get(Math.floorMod(roll, found.size())).replace("{player}", called);
    }
}
