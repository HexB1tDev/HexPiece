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
 * What the one Abilities board on the left shows (pure, tested): every ability in one place, above the chat, after HexGhoul's
 * {@code AbilityGuide}, with no mastery bars. 6.7.2: one board, the fruit's moves first, then every other ability gained. With a Devil
 * Fruit the board is the fruit's ({@link Theme#FRUIT}: green and pink with its plants), its moves on top and, under a red ABILITIES
 * heading ({@link Panel#split}), a carried blade's lines, WiFi Haki and Kingbreaker, the keys that reach them named as they are pressed
 * (the modifier held with a fruit: "Alt+M"); without a fruit the board is the Abilities' own, in red ({@link Theme#STYLE}). The
 * lines the keys do not reach now are dim: the fruit's while the modifier turns the keys over, the second page's in Gear 5, which
 * fights with the fruit alone, a blade's while it is not in the hand. Under the moves one strip of the Haki keys ({@link Chip}: G the
 * Conqueror's Haki, H Visual Haki, J Armament and Ryou, lit while on); under it the small grey line (R held for the powers, P the
 * Captain's Log). One line a move: the keys the player bound, the move's name, dim when it is locked (with what it needs) or recharging
 * (with the seconds left).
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

    /** The board's look: the Abilities' red, or a Devil Fruit's green and pink. */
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
     * The board: its title, subtitle and colour, the energy gauge (0..1, or -1 none), its lines, its look, the Haki strip (empty: none)
     * and the small grey line at the bottom ("" none); 6.7.2: {@code split}, the line where the ABILITIES heading starts the second part
     * of a fruit's board (-1: no heading), with {@code note} beside that heading ("" none).
     */
    public record Panel(String title, String subtitle, int accent, double energy, List<Row> rows, Theme theme, List<Chip> haki,
                        String footer, int split, String note) {
        public Panel(String title, String subtitle, int accent, double energy, List<Row> rows, Theme theme, List<Chip> haki,
                     String footer) {
            this(title, subtitle, accent, energy, rows, theme, haki, footer, -1, "");
        }

        public Panel(String title, String subtitle, int accent, double energy, List<Row> rows) {
            this(title, subtitle, accent, energy, rows, Theme.STYLE, List.of(), "");
        }
    }

    /** The heading over the second part of a fruit's board. */
    public static final String ABILITIES = "ABILITIES";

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
     * the active blade's right click is the iai, a katana's, not a saber's flurry nor the charged cut); {@code futureSight} (5.5.2: Observation's
     * Future Sight lasts now, client/haki/FutureSight: the Visual key says so, lit). 6.7.2: {@code combat} reads as "the keys reach the
     * Abilities' second page now", {@code fruitMode} as "the fruit's moves are listed" (always but with a kit fruit's powers off, which
     * show the key that brings them back), {@code modifier} as "a fruit holds Z to M, so the second page is reached with
     * the modifier held" ({@code second} its key), and {@code sword} "not selected" whenever the blade is not in the main hand.
     */
    public record Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                        String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                        boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy, boolean iai,
                        boolean futureSight, boolean modifier, String blade, int bladeLevel) {
        /** Without the held blade's name and mastery (6.7.4): every blade power read as open. */
        public Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                     String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                     boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy, boolean iai,
                     boolean futureSight, boolean modifier) {
            this(keys, style, styleColour, combat, styleMoves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki, armament, observation,
                ryou, hakiSlots, energy, maxEnergy, iai, futureSight, modifier, "", -1);
        }

        public Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                     String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                     boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy, boolean iai,
                     boolean futureSight) {
            this(keys, style, styleColour, combat, styleMoves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki, armament, observation,
                ryou, hakiSlots, energy, maxEnergy, iai, futureSight, false);
        }

        public Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                     String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                     boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy, boolean iai) {
            this(keys, style, styleColour, combat, styleMoves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki, armament, observation,
                ryou, hakiSlots, energy, maxEnergy, iai, false, false);
        }

        public Input(Map<String, String> keys, String style, int styleColour, boolean combat, List<String> styleMoves, String sword,
                     String fruit, int fruitColour, boolean fruitMode, List<Move> fruitMoves, boolean haki, boolean armament,
                     boolean observation, boolean ryou, List<Move> hakiSlots, double energy, double maxEnergy) {
            this(keys, style, styleColour, combat, styleMoves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki, armament, observation,
                ryou, hakiSlots, energy, maxEnergy, false, false, false);
        }

        /** The Conqueror's Haki is unlocked (its quick slot, the King's Awakening, is there). */
        public boolean conqueror() {
            return !this.hakiSlots.isEmpty();
        }

        /** Whether the carried blade is one WiFi Haki answers to (a katana; one not named: read as one). */
        public boolean wifi() {
            for (com.hexhaki.piece.sword.Katana k : com.hexhaki.piece.sword.Katana.values()) {
                if (k.display().equals(this.blade)) {
                    return com.hexhaki.piece.sword.BladeMastery.wifi(k);
                }
            }
            return true;
        }

        /** 6.7.4: whether the held blade's own mastery has reached {@code gate} (-1, unknown: open). */
        public boolean blade(int gate) {
            return this.bladeLevel < 0 || this.bladeLevel >= gate;
        }
    }

    private AbilityPanel() {
    }

    static String key(Input in, String name) {
        String k = in.keys().get(name);
        return k == null || k.isEmpty() ? "-" : k;
    }

    /** The board for {@code in}: the fruit's moves first, then every other ability gained. */
    public static Panel of(Input in) {
        double energy = in.haki() && in.maxEnergy() > 0 ? Math.max(0.0, Math.min(1.0, in.energy() / in.maxEnergy())) : -1.0;
        List<Row> abilities = abilities(in);
        // 6.7.4: the held blade and its own mastery ("katana not selected" while it is not in the main hand)
        String note = in.sword() == null ? "" : in.sword().equals("not selected") || in.blade().isEmpty() ? "katana " + in.sword()
            : in.blade() + (in.bladeLevel() < 0 ? "" : "  mastery " + in.bladeLevel());
        String footer = footer(in);
        if (in.fruit() == null) {
            return new Panel(ABILITIES, in.sword() != null ? note : abilities.isEmpty() ? "none yet" : "", STYLE_RED, energy, abilities,
                Theme.STYLE, haki(in), footer);
        }
        // the fruit's part: its moves, dim while the modifier turns the keys over to the second page; with every power off the one key
        // that brings them back
        List<Row> rows = new ArrayList<>();
        if (in.fruitMode()) {
            boolean over = in.modifier() && in.combat();
            for (Move move : in.fruitMoves()) {
                Row row = move(move, FRUIT_NAME);
                rows.add(over ? dim(row) : row);
            }
        } else {
            rows.add(Row.of(key(in, "toggle") + " hold", "Powers on", FRUIT_NAME));
        }
        int split = abilities.isEmpty() ? -1 : rows.size();
        rows.addAll(abilities);
        // the board never names the fruit
        return new Panel("DEVIL FRUIT", "", FRUIT_PINK, energy, rows, Theme.FRUIT, haki(in), footer, split, note);
    }

    /**
     * The Abilities' lines, the powers that are not the fruit's: a carried blade's (dim while it is not in the hand), WiFi Haki with a
     * katana once the Conqueror's Haki is open, Kingbreaker once its quest is done; a key of the second page named with the modifier when a
     * fruit holds the keys, dim while Gear 5 fights with the fruit alone.
     */
    static List<Row> abilities(Input in) {
        List<Row> rows = new ArrayList<>();
        String page = in.modifier() ? key(in, "second") + "+" : "";
        boolean reached = in.modifier() || in.combat();
        if (in.sword() != null) {
            boolean selected = !in.sword().equals("not selected");
            List<Row> blade = new ArrayList<>();
            sword(in, blade);
            for (Row row : blade) {
                rows.add(selected ? row : dim(row));
            }
            if (in.conqueror() && in.wifi()) {
                Row wifi = Row.of(page + key(in, "extra_n") + " hold", "WiFi Haki", HAKI);
                rows.add(selected && reached && in.blade(com.hexhaki.piece.sword.BladeMastery.WIFI) ? wifi : dim(wifi));
            }
        }
        if (in.styleMoves().size() > 8 && !in.styleMoves().get(8).isEmpty()) {
            Row king = Row.of(page + key(in, "extra_m") + " hold", in.styleMoves().get(8), HAKI);
            rows.add(reached ? king : dim(king));
        }
        return rows;
    }

    static Row dim(Row row) {
        return new Row(row.keys(), row.name(), DIM, row.needs(), row.left(), row.of());
    }

    /** Whether the Abilities' second page has a line: a carried blade or Kingbreaker ({@link Input#styleMoves}' ninth). */
    static boolean second(Input in) {
        return !abilities(in).isEmpty();
    }

    /** A blade's lines: the draw (slow) while sheathed, the string once drawn, the iai (or the charged cut), the quick draw. */
    static void sword(Input in, List<Row> rows) {
        boolean out = in.sword().equals("drawn");
        String attack = key(in, "attack");
        rows.add(Row.of(attack, out ? "Cut string" : "Draw (slow)", out ? STYLE_NAME : TEXT));
        if (in.iai()) {
            rows.add(Row.of(key(in, "use") + " hold", "Iai", in.armament() ? HAKI : STYLE_NAME)); // a katana's right click
        } else if (saber(in)) {
            rows.add(Row.of(key(in, "use") + " hold", "Flurry", in.armament() ? HAKI : STYLE_NAME)); // a saber's
        } else {
            // 6.7.4: the flying slash only once the blade's own mastery opens it
            boolean slash = in.armament() && in.blade(com.hexhaki.piece.sword.BladeMastery.SLASH);
            rows.add(Row.of(key(in, "use") + " hold", slash ? "Haki slash" : "Charged cut", slash ? HAKI : STYLE_NAME));
        }
        rows.add(Row.of("Ctrl+" + attack, "Quick draw", STYLE_NAME));
    }

    /** Whether the blade held is a saber (its right click is the flurry). */
    private static boolean saber(Input in) {
        for (com.hexhaki.piece.sword.Katana blade : com.hexhaki.piece.sword.Katana.values()) {
            if (blade.category() == com.hexhaki.piece.sword.Katana.Category.SABER && blade.display().equals(in.blade())) {
                return true;
            }
        }
        return false;
    }

    static Row move(Move move, int colour) {
        boolean locked = !move.needs().isEmpty();
        return new Row(move.keys(), move.name(), locked ? DIM : colour, move.needs(), locked ? 0 : move.left(), move.of());
    }

    /**
     * 5.5.2: the Haki strip (either preset): G the Conqueror's Haki once unlocked, H Visual, J Armament (Ryou once it is on); 5.5.9: each
     * once its quest is done (the progression design).
     */
    static List<Chip> haki(Input in) {
        List<Chip> chips = new ArrayList<>();
        if (!in.haki()) {
            return chips;
        }
        // 5.5.9 (the progression design): a power shows once its quest is done (QuestsView.unlocked, as the server last said)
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

    /** The small grey line: R held for the powers; none while R is locked (a dragon: no {@code toggle} key). */
    static String footer(Input in) {
        String toggle = in.keys().get("toggle");
        return toggle == null || toggle.isEmpty() || toggle.equals("-") ? "" : "hold " + toggle + " powers";
    }

    /** {@code ticks} as seconds, one decimal under ten. */
    public static String seconds(long ticks) {
        double s = ticks / 20.0;
        return s < 10.0 ? String.format(java.util.Locale.ROOT, "%.1fs", s) : Math.round(s) + "s";
    }
}
