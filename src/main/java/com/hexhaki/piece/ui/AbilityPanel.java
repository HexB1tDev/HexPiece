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
package com.hexhaki.piece.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 2.2.2 (the owner: "all the abilities, everything has to be in the same menu, like HUD on the left. Like, I don't care about mastery
 * in the bottom. I want you to copy the one from Hex Ghoul and put it here, basically in our way"): what the one abilities panel on the
 * left shows (pure, tested), HexGhoul's {@code AbilityGuide} in our way.
 * <p>5.5.2 (the owner: "On screen hud overhaul and useability. Colors and themes: Fruit Tab - green/pink with plants Style/Combat - fists
 * and swords, red ... Small text at the bottom of every hud (very small and grey) Change Preset key: R Toggle powers: hold R"): two
 * presets, each its own card ({@link Theme}): the Style preset (the style's moves, or the Swordsman's blade) in red, the Fruit preset
 * (the fruit's moves, or Gear 5's) in green and pink. Under the moves, in either preset, one strip of the Haki keys ({@link Chip}: G the
 * Conqueror's Haki, H Visual Haki, J Armament and Ryou, lit while on); under it the small grey line of the preset keys (R to change the
 * preset, R held for the powers, P the Captain's Log). One line a move: the keys the player bound, the move's name, dim when it is locked
 * (with the mastery it needs) or recharging (with the seconds left).
 */
public final class AbilityPanel {
    public static final int TEXT = 0xFFEDE3D6;
    public static final int DIM = 0xFF7D7480;
    public static final int HAKI = 0xFFE0464E;
    public static final int OBSERVATION = 0xFF6FB8FF;
    public static final int ENERGY = 0xFFB77BFF;
    /** 5.5.2: the Style preset's red (its title and accents) and its moves' names. */
    public static final int STYLE_RED = 0xFFEE4A50;
    public static final int STYLE_NAME = 0xFFF4D8D0;
    /** 5.5.2: the Fruit preset's pink (its title and accents), its green, and its moves' names. */
    public static final int FRUIT_PINK = 0xFFF59AC4;
    public static final int FRUIT_NAME = 0xFFE2F5DA;
    /** 5.5.2: the Conqueror's Haki on its chip (gold: the will's own colour is drawn by the Haki itself). */
    public static final int CONQUEROR = 0xFFF2C14E;
    /** 5.5.2: the small grey line at the bottom ("very small and grey"). */
    public static final int FOOT = 0xFF8D8893;

    /** 5.5.2: the two presets' cards. */
    public enum Theme {
        STYLE, FRUIT
    }

    /** One line: its keys, the move, its colour, what it needs if locked ("" if not), how long it still recharges and out of how long (ticks). */
    public record Row(String keys, String name, int colour, String needs, long left, long of) {
        public boolean locked() {
            return !this.needs.isEmpty();
        }

        /** How far its recharge has come (0..1; 1 ready). */
        public double ready() {
            return this.left <= 0 || this.of <= 0 ? 1.0 : Math.max(0.0, Math.min(1.0, 1.0 - this.left / (double)this.of));
        }

        public static Row of(String keys, String name, int colour) {
            return new Row(keys, name, colour, "", 0, 0);
        }
    }

    /** 5.5.2: one Haki key on the strip: its key, its name, its colour, lit while it is on. */
    public record Chip(String key, String name, int colour, boolean on) {
    }

    /**
     * The panel: its title, subtitle and colour, the energy gauge (0..1, or -1 none), its lines; 5.5.2: its preset's card, the Haki
     * strip (empty: none) and the small grey line at the bottom ("" none).
     */
    public record Panel(String title, String subtitle, int accent, double energy, List<Row> rows, Theme theme, List<Chip> haki,
                        String footer) {
        public Panel(String title, String subtitle, int accent, double energy, List<Row> rows) {
            this(title, subtitle, accent, energy, rows, Theme.STYLE, List.of(), "");
        }
    }

    /** A fruit's or Gear 5's move as the client knows it: its keys, its name, what it needs ("" nothing), its recharge (ticks left, of). */
    public record Move(String keys, String name, String needs, long left, long of) {
    }

    /**
     * Everything the panel is made from (the client gathers it): {@code keys} the player's own key names ({@code attack}, {@code use},
     * {@code special_a}, {@code special_b}, {@code extra_c} to {@code extra_n}, {@code toggle} (R: the preset; absent while it is locked),
     * {@code armament} (J), {@code observation} (H), {@code conqueror} (G), {@code menu} (P)); the style (its name, colour, whether its
     * preset is on, its moves' names), the Swordsman's katana ({@code sword}: null without one, else "sheathed", "drawing", "drawn" or
     * "not selected"); the fruit (null none; its colour; whether its own preset is on, its moves); Haki (unlocked, Armament, Observation and
     * Ryou on), the Haki quick slots (the King's Awakening: the Conqueror's Haki is unlocked); the energy (and its most); {@code iai} (4.8.8:
     * the active blade's right click is the iai, a katana's or a saber's, not the charged cut); {@code futureSight} (5.5.2: Observation's
     * Future Sight lasts now, client/haki/FutureSight: the Visual key says so, lit).
     */
    public record Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                        String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                        boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy, boolean iai,
                        boolean futureSight) {
        public Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                     String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                     boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy, boolean iai) {
            this(keys, style, styleColour, combat, styleMoves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki, armament, observation,
                ryou, hakiSlots, energy, maxEnergy, iai, false);
        }

        public Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                     String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                     boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy) {
            this(keys, style, styleColour, combat, styleMoves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki, armament, observation,
                ryou, hakiSlots, energy, maxEnergy, false, false);
        }

        /** The Conqueror's Haki is unlocked (its quick slot, the King's Awakening, is there). */
        public boolean conqueror() {
            return !this.hakiSlots.isEmpty();
        }
    }

    private AbilityPanel() {
    }

    static String key(Input in, String name) {
        String k = in.keys().get(name);
        return k == null || k.isEmpty() ? "-" : k;
    }

    /** The panel for {@code in}. */
    public static Panel of(Input in) {
        List<Row> rows = new ArrayList<>();
        double energy = in.haki() && in.maxEnergy() > 0 ? Math.max(0.0, Math.min(1.0, in.energy() / in.maxEnergy())) : -1.0;
        // 2.2.2 (the owner: "the only menu that is separate is the devil fruit powers"): the fruit's own card in its preset
        if (in.fruitMode() && in.fruit() != null) {
            for (Move move : in.fruitMoves()) {
                rows.add(move(move, FRUIT_NAME));
            }
            // 5.7.0 (the owner: "it does not have to say the fucking fruit name"): the card never names the fruit
            return new Panel("DEVIL FRUIT", "", FRUIT_PINK, energy, rows, Theme.FRUIT,
                haki(in), footer(in, in.style().equals("Bare Hands") ? null : "Style preset"));
        }
        // 4.2.2 (the owner: "why is there a mode? ... I don't need this"): no "combat mode off"; a style whose moves cannot come out now
        // (the Swordsman without the katana selected) shows them dim
        String subtitle;
        if (in.sword() != null) {
            subtitle = "katana " + in.sword();
        } else {
            subtitle = in.style().equals("Bare Hands") ? "no style yet" : "style";
        }
        if (in.sword() != null) {
            sword(in, rows);
        } else {
            style(in, rows);
        }
        if (!in.combat()) {
            for (int i = 0; i < rows.size(); i++) {
                Row row = rows.get(i);
                rows.set(i, new Row(row.keys(), row.name(), DIM, row.needs(), row.left(), row.of()));
            }
        }
        return new Panel(in.style().toUpperCase(java.util.Locale.ROOT), subtitle, STYLE_RED, energy, rows, Theme.STYLE, haki(in),
            footer(in, in.fruit() == null ? null : "Fruit preset"));
    }

    /** The Swordsman's lines: the draw (slow) while sheathed, the string once drawn, the iai (or Yoru's charge), the quick draw, WiFi Haki. */
    static void sword(Input in, List<Row> rows) {
        boolean out = in.sword().equals("drawn");
        String attack = key(in, "attack");
        rows.add(Row.of(attack, out ? "Cut string" : "Draw (slow)", out ? STYLE_NAME : TEXT));
        if (in.iai()) {
            rows.add(Row.of(key(in, "use") + " hold", "Iai", in.armament() ? HAKI : STYLE_NAME)); // 4.8.8: the katanas' and sabers' right click
        } else {
            rows.add(Row.of(key(in, "use") + " hold", in.armament() ? "Haki slash" : "Charged cut", in.armament() ? HAKI : STYLE_NAME));
        }
        rows.add(Row.of("Ctrl+" + attack, "Quick draw", STYLE_NAME));
        if (in.conqueror()) {
            rows.add(Row.of(key(in, "extra_n") + " hold", "WiFi Haki", HAKI)); // 5.5.2: off the quick slots, the Swordsman's N
        }
    }

    /** A fighting style's lines: its string, its heavy, its two specials, its three extras (2.8.4). */
    static void style(Input in, List<Row> rows) {
        String[] slots = {"attack", "use", "special_a", "special_b", "extra_c", "extra_v", "extra_b", "extra_n"};
        for (int i = 0; i < Math.min(slots.length, in.styleMoves().size()); i++) {
            String name = in.styleMoves().get(i);
            if (name != null && !name.isEmpty()) {
                rows.add(Row.of(key(in, slots[i]), name, i == 0 ? TEXT : STYLE_NAME));
            }
        }
    }

    static Row move(Move move, int colour) {
        boolean locked = !move.needs().isEmpty();
        return new Row(move.keys(), move.name(), locked ? DIM : colour, move.needs(), locked ? 0 : move.left(), move.of());
    }

    /**
     * 5.5.2: the Haki strip (either preset): G the Conqueror's Haki once unlocked, H Visual, J Armament (Ryou once it is on); 5.5.9: each
     * once its quest is done (the owner's Progression list).
     */
    static List<Chip> haki(Input in) {
        List<Chip> chips = new ArrayList<>();
        if (!in.haki()) {
            return chips;
        }
        // 5.5.9 (the owner's Progression list): a power shows once its quest is done (QuestsView.unlocked, as the server last said)
        if (in.conqueror() && QuestsView.unlocked(com.hexhaki.piece.quest.QuestBook.CONQUEROR)) {
            chips.add(new Chip(key(in, "conqueror"), "Conqueror", CONQUEROR, false));
        }
        if (QuestsView.unlocked(com.hexhaki.piece.quest.QuestBook.OBSERVATION)) {
            chips.add(new Chip(key(in, "observation"), in.futureSight() ? "Future Sight" : "Visual", OBSERVATION,
                in.observation() || in.futureSight()));
        }
        if (QuestsView.unlocked(com.hexhaki.piece.quest.QuestBook.ARMAMENT)) {
            chips.add(new Chip(key(in, "armament"), in.armament() && in.ryou() ? "Ryou" : "Armament", HAKI, in.armament()));
        }
        return chips;
    }

    /**
     * 5.5.2: the small grey line: R and the other preset ({@code other}: null when there is none), R held for the powers, P the log.
     * While R is locked (a dragon: no {@code toggle} key) only the log.
     */
    static String footer(Input in, String other) {
        StringBuilder out = new StringBuilder();
        String toggle = in.keys().get("toggle");
        if (toggle != null && !toggle.isEmpty() && !toggle.equals("-")) {
            if (other != null) {
                out.append(toggle).append(' ').append(other).append("  ·  ");
            }
            out.append("hold ").append(toggle).append(" powers").append("  ·  ");
        }
        out.append(key(in, "menu")).append(" log");
        return out.toString();
    }

    /** {@code ticks} as seconds, one decimal under ten. */
    public static String seconds(long ticks) {
        double s = ticks / 20.0;
        return s < 10.0 ? String.format(java.util.Locale.ROOT, "%.1fs", s) : Math.round(s) + "s";
    }
}
