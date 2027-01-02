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
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What the sea's people and a player's own family make of a Devil Fruit's power: their words ({@code assets/hexhaki/talk/powers.txt}, see
 * the file's head) and what their bodies do ({@link #gesture}). Pure, read once (server/PowerTalk asks it; PowerTests).
 */
public final class PowerLines {
    public static final String PATH = "/assets/hexhaki/talk/powers.txt";
    public static final String[] WHO = {"civilian", "pirate", "marine", "kid", "partner", "friend", "child", "grown"};
    /** The powers with lines of their own; {@link #ODD} takes every other fruit's. */
    public static final String[] POWERS = {"gura", "hie", "magu", "noro", "supa", "horo", "ito", "mochi", "pika", "uo", "ushi", "suna", "jiki",
        "lucci", "allo", "mera", "yami", "phoenix", "soru", "odd", "dragon", "any", "nika", "awaken", "gear5", "giant", "stargun", "bolt", "bajrang"};
    public static final String ANY = "any";
    public static final String ODD = "odd";
    /** Those that frighten whoever does not know their user. */
    static final Set<String> DREADFUL = Set.of("gura", "magu", "horo", "lucci", "allo", "soru", "dragon", "yami", "giant", "bajrang");

    /** One line: whose, of what, in which tempers (empty: any), its words. */
    public record Line(String who, String power, Set<String> tempers, String text) {
    }

    private static PowerLines loaded;
    private final List<Line> lines;

    PowerLines(List<Line> lines) {
        this.lines = lines;
    }

    public List<Line> lines() {
        return this.lines;
    }

    public static PowerLines read(InputStream stream) throws IOException {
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
                    throw new IOException("powers.txt line " + number + ": who power tempers | words");
                }
                out.add(new Line(head[0], head[1], head[2].equals("*") ? Set.of() : new HashSet<>(Arrays.asList(head[2].split(","))),
                    line.substring(bar + 3).trim()));
            }
        }
        return new PowerLines(out);
    }

    /** The lines from the jar (none if they cannot be read). */
    public static synchronized PowerLines get() {
        if (loaded == null) {
            try (InputStream in = PowerLines.class.getResourceAsStream(PATH)) {
                loaded = in == null ? new PowerLines(List.of()) : read(in);
            } catch (IOException failure) {
                loaded = new PowerLines(List.of());
            }
        }
        return loaded;
    }

    /** The power of a move from its cooldown's key ("gura_kaishin": gura; a fruit with no lines of its own: {@link #ODD}). */
    public static String power(String cooldown) {
        int bar = cooldown.indexOf('_');
        String power = bar < 0 ? cooldown : cooldown.substring(0, bar);
        return Arrays.asList(POWERS).contains(power) ? power : ODD;
    }

    /**
     * Every line {@code who} of {@code temper} has for {@code power}: its own first; with fewer than two of them, those for any power as well
     * ({@link #ANY}), and a grown child's what a child would say.
     */
    public List<String> find(String who, String power, String temper) {
        List<String> out = this.exact(who, power, temper);
        if (out.isEmpty() && who.equals("grown")) {
            out.addAll(this.exact("child", power, "grown"));
        }
        if (out.size() < 2) {
            out.addAll(this.exact(who, ANY, temper));
        }
        return out;
    }

    private List<String> exact(String who, String power, String temper) {
        List<String> out = new ArrayList<>();
        String t = temper.toLowerCase(Locale.ROOT);
        for (Line line : this.lines) {
            if (line.who.equals(who) && line.power.equals(power) && (line.tempers.isEmpty() || line.tempers.contains(t))) {
                out.add(line.text);
            }
        }
        return out;
    }

    /** One of them for {@code roll}, the player called {@code called}; "" if there is none. */
    public String pick(String who, String power, String temper, int roll, String called) {
        List<String> found = this.find(who, power, temper);
        return found.isEmpty() ? "" : found.get(Math.floorMod(roll, found.size())).replace("{player}", called);
    }

    /**
     * What {@code who}'s body does at {@code power}, for a random draw {@code roll} (0 to 1): Gear 5's drums set everyone dancing but the
     * Marines; a dreadful power has strangers start back and children cheer; anything else is pointed at or cheered.
     */
    public static Gesture gesture(String who, String power, double roll) {
        boolean half = roll < 0.5;
        if (who.equals("marine")) {
            return half ? Gesture.GASP : Gesture.POINT;
        }
        boolean small = who.equals("kid") || who.equals("child");
        boolean own = who.equals("partner") || who.equals("friend") || who.equals("grown");
        return switch (power) {
            case "gear5" -> Gesture.DANCE;
            case "awaken" -> half ? Gesture.GASP : Gesture.CHEER;
            case "nika" -> small ? Gesture.CHEER : half ? Gesture.LAUGH : Gesture.POINT;
            default -> small ? Gesture.CHEER
                : DREADFUL.contains(power) && !own ? who.equals("pirate") && roll > 0.75 ? Gesture.LAUGH : roll < 0.65 ? Gesture.GASP : Gesture.POINT
                : half ? Gesture.CHEER : Gesture.POINT;
        };
    }
}
