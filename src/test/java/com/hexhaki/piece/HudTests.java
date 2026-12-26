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
package com.hexhaki.piece;

import com.hexhaki.piece.ironfist.GalaxyClock;
import com.hexhaki.piece.ironfist.GalaxyKeys;
import com.hexhaki.piece.ironfist.IronMove;
import com.hexhaki.piece.ui.AbilityHudView;
import com.hexhaki.piece.ui.AbilityPanel;
import com.hexhaki.piece.ui.EnergyBarView;
import com.hexhaki.piece.ui.UiCanvas;
import java.util.List;
import java.util.Map;

/** 2.2.2: the one abilities panel on the left (HexGhoul's): what it lists in each mode, and its card's size. */
public final class HudTests {
    static final Map<String, String> KEYS = Map.ofEntries(Map.entry("attack", "LMB"), Map.entry("use", "RMB"), Map.entry("special_a", "Z"),
        Map.entry("special_b", "X"), Map.entry("extra_n", "N"), Map.entry("toggle", "R"), Map.entry("armament", "J"),
        Map.entry("observation", "H"), Map.entry("conqueror", "G"), Map.entry("menu", "P"));

    public static void main(String[] args) throws Exception {
        energy();
        nika();
        ranks();
        sword();
        style();
        fruit();
        off();
        layout();
        chatPlace();
        Check.done("HudTests");
    }

    /** The chat stands over the HUD's rows, whichever show, and at the game's own place where it does not reach them. */
    static void chatPlace() {
        for (int bits = 0; bits < 32; bits++) {
            boolean energy = (bits & 1) != 0;
            boolean air = (bits & 2) != 0;
            boolean armour = (bits & 4) != 0;
            boolean souls = (bits & 8) != 0;
            boolean bars = (bits & 16) != 0;
            int foot = com.hexhaki.piece.ui.ChatPlace.OWN
                + com.hexhaki.piece.ui.ChatPlace.lift(640, 332, com.hexhaki.piece.ui.ChatPlace.top(bars, energy, air, armour, souls));
            if (!bars) {
                Check.that(foot == com.hexhaki.piece.ui.ChatPlace.OWN, "no rows in creative: the game's own place");
                continue;
            }
            // client/EnergyBar, SoulBar, HealthBar: the rows' tops
            Check.that(foot > 40, "over the health");
            Check.that(!energy || foot > 49 + (air ? 10 : 0) + 2, "over the Energy and its bolt: " + foot);
            Check.that(!armour || foot > 50, "over the armour: " + foot);
            Check.that(!souls || foot > 49 + (armour ? 10 : 0) + 2, "over the souls: " + foot);
            Check.that(foot <= 66, "and no higher than it has to be: " + foot);
        }
        int rows = com.hexhaki.piece.ui.ChatPlace.top(true, true, false, true, true);
        for (int[] scene : new int[][] {{com.hexhaki.piece.ui.CosyHudView.HIGH, com.hexhaki.piece.ui.CosyHudView.HALF},
            {com.hexhaki.piece.ui.DanceHudView.HIGH, com.hexhaki.piece.ui.DanceHudView.WIDE}}) {
            for (int width : new int[] {427, 480, 640, 960}) {
                int foot = com.hexhaki.piece.ui.ChatPlace.OWN + com.hexhaki.piece.ui.ChatPlace.lift(width, 332, scene[0], scene[1]);
                Check.that(foot > scene[0] || 332 < width / 2 - scene[1], "the chat over a scene's own screen or beside it, never across it");
            }
        }
        Check.that(com.hexhaki.piece.ui.ChatPlace.lift(960, 332, rows) == 0, "a wide screen: the chat ends before the HUD begins");
        Check.that(com.hexhaki.piece.ui.ChatPlace.lift(640, 332, rows) > 0 && com.hexhaki.piece.ui.ChatPlace.lift(427, 332, rows) > 0, "a narrow one: over it");
        com.hexhaki.piece.ui.ChatPlace place = new com.hexhaki.piece.ui.ChatPlace();
        Check.that(place.step(14, 1000L) == 14 && place.step(24, 1050L) == 24, "up at once");
        Check.that(place.step(14, 2000L) == 24 && place.step(24, 3000L) == 24 && place.step(14, 5000L) == 24 && place.step(14, 5600L) == 14, "down a while after");
    }

    static boolean chip(AbilityPanel.Panel panel, String key, String name, boolean on) {
        for (AbilityPanel.Chip chip : panel.haki()) {
            if (chip.key().equals(key) && chip.name().equals(name) && chip.on() == on) {
                return true;
            }
        }
        return false;
    }

    static boolean has(AbilityPanel.Panel panel, String keys, String name) {
        for (AbilityPanel.Row row : panel.rows()) {
            if (row.keys().equals(keys) && row.name().equals(name)) {
                return true;
            }
        }
        return false;
    }

    /** The keys the panel names, the Abilities' second page's included (6.7.1: Left Alt to it, M Galaxy Impact). */
    static final Map<String, String> PAGES;

    static {
        Map<String, String> keys = new java.util.HashMap<>(KEYS);
        keys.put("second", "Alt");
        keys.put("extra_m", "M");
        PAGES = Map.copyOf(keys);
    }

    /**
     * A player's input as client/AbilityHud builds it with no fighting style (6.7.1): "Bare Hands", eight empty style lines and the
     * ninth Galaxy Impact once its quest is done; {@code modifier} (6.7.2): a kit fruit holds Z to M, the second page is behind Alt.
     */
    static AbilityPanel.Input board(boolean combat, String sword, String fruit, boolean fruitMode, boolean armament, boolean galaxy,
                                    boolean modifier) {
        List<String> moves = new java.util.ArrayList<>(java.util.Collections.nCopies(8, ""));
        moves.add(galaxy ? "Galaxy Impact" : "");
        return new AbilityPanel.Input(PAGES, "Bare Hands", 0xFFB0B0B0, combat, moves, sword, fruit, 0xFFFFE070, fruitMode,
            List.of(new AbilityPanel.Move("G", "Light Beam", "", 30, 60), new AbilityPanel.Move("K", "Yata Mirror", "400", 0, 0)), true,
            armament, false, false, List.of(new AbilityPanel.Move("G", "King's Awakening (tap / hold)", "", 0, 0)), 60, 100, false, false,
            modifier);
    }

    static AbilityPanel.Input bare(boolean combat, String sword, String fruit, boolean fruitMode, boolean armament, boolean galaxy) {
        return board(combat, sword, fruit, fruitMode, armament, galaxy, false);
    }

    static AbilityPanel.Row row(AbilityPanel.Panel panel, String name) {
        for (AbilityPanel.Row row : panel.rows()) {
            if (row.name().equals(name)) {
                return row;
            }
        }
        return null;
    }

    static void sword() {
        AbilityPanel.Panel sheathed = AbilityPanel.of(bare(true, "sheathed", null, false, false, false));
        Check.that(sheathed.title().equals("ABILITIES") && sheathed.subtitle().equals("katana sheathed") && sheathed.split() < 0,
            "no fruit: a blade's lines on the Abilities' own board, the katana in its saya: " + sheathed.title() + " / " + sheathed.subtitle());
        Check.that(has(sheathed, "LMB", "Draw (slow)"), "sheathed: the attack key draws, slowly");
        Check.that(has(sheathed, "Ctrl+LMB", "Quick draw"), "the quick draw on Ctrl and the attack key");
        Check.that(has(sheathed, "RMB hold", "Charged cut"), "held right click: the charged cut (Yoru's)");
        AbilityPanel.Input k = bare(true, "sheathed", null, false, false, false);
        AbilityPanel.Panel katana = AbilityPanel.of(new AbilityPanel.Input(k.keys(), k.style(), k.styleColour(), k.combat(), k.styleMoves(),
            k.sword(), k.fruit(), k.fruitColour(), k.fruitMode(), k.fruitMoves(), k.haki(), k.armament(), k.observation(), k.ryou(),
            k.hakiSlots(), k.energy(), k.maxEnergy(), true));
        Check.that(has(katana, "RMB hold", "Iai") && !has(katana, "RMB hold", "Charged cut"),
            "4.8.8: a katana's or a saber's held right click is the iai");
        AbilityPanel.Panel drawn = AbilityPanel.of(bare(true, "drawn", null, false, true, true));
        Check.that(has(drawn, "LMB", "Cut string") && has(drawn, "RMB hold", "Haki slash"), "drawn with Armament on: the string and the Haki slash");
        Check.that(chip(drawn, "J", "Armament", true), "5.5.2: Armament on J, lit");
        Check.that(has(drawn, "N hold", "WiFi Haki") && has(drawn, "M", "Galaxy Impact"),
            "no fruit: WiFi Haki on N and Galaxy Impact on M, no modifier needed");
        Check.that(drawn.theme() == AbilityPanel.Theme.STYLE && drawn.accent() == AbilityPanel.STYLE_RED, "the Abilities' red board");
        Check.near(drawn.energy(), 0.6, 1e-9, "the Haki energy under the title");
        AbilityPanel.Panel away = AbilityPanel.of(bare(true, "not selected", null, false, false, true));
        for (AbilityPanel.Row row : away.rows()) {
            boolean galaxy = row.name().equals("Galaxy Impact");
            Check.that(galaxy ? row.colour() != AbilityPanel.DIM : row.colour() == AbilityPanel.DIM,
                "a blade carried but not in the hand: its lines dim, Galaxy Impact not (" + row.name() + ")");
        }
    }

    /** 6.7.1: no fighting style for a player: the board is the Abilities, the fists the game's own (no string, no signature). */
    static void style() {
        AbilityPanel.Panel empty = AbilityPanel.of(bare(true, null, null, false, false, false));
        Check.that(empty.title().equals("ABILITIES") && empty.subtitle().equals("none yet") && empty.rows().isEmpty(),
            "nothing gained yet: an empty Abilities board, no fist moves: " + empty.title() + " / " + empty.subtitle());
        Check.that(chip(empty, "G", "Conqueror", false) && chip(empty, "H", "Visual", false) && chip(empty, "J", "Armament", false),
            "5.5.2: the Haki strip: G the Conqueror's Haki, H Visual, J Armament");
        Check.that(empty.footer().equals("hold R powers"), "R held for the powers: " + empty.footer());
        AbilityPanel.Panel galaxy = AbilityPanel.of(bare(true, null, null, false, false, true));
        Check.that(has(galaxy, "M", "Galaxy Impact") && galaxy.rows().size() == 1 && galaxy.subtitle().isEmpty(),
            "Galaxy Impact alone on M once its quest is done");
        Check.that(!has(galaxy, "LMB", "Combo") && !has(galaxy, "RMB", "Heavy Kick"), "no style string or heavy on the fists");
        Check.that(!has(galaxy, "P", "Captain's Log"), "no rows for the page keys: the grey line has them");
        // a fruit with every power off: the one key that brings them back
        AbilityPanel.Panel gomu = AbilityPanel.of(bare(true, null, "Gomu Gomu", false, false, true));
        Check.that(gomu.theme() == AbilityPanel.Theme.FRUIT && has(gomu, "R hold", "Powers on") && gomu.split() == 1
            && !has(gomu, "R", "Devil Fruit mode"), "the powers off: R held brings them back; no fruit has a mode to switch");
        AbilityPanel.Panel gear = AbilityPanel.of(bare(false, null, "Gear 5", true, false, true));
        Check.that(has(gear, "G", "Light Beam") && row(gear, "Galaxy Impact").colour() == AbilityPanel.DIM && !has(gear, "Alt+M", "Galaxy Impact"),
            "Gear 5 fights with the fruit alone: Galaxy Impact listed, dim, never behind Alt");
        Check.that(gomu.footer().equals("hold R powers") && gear.footer().equals(gomu.footer()),
            "6.7.2: one board, so the grey line never names another card: " + gomu.footer());
    }

    static void fruit() {
        AbilityPanel.Panel panel = AbilityPanel.of(board(false, null, "Pika Pika", true, false, false, true));
        Check.that(panel.title().equals("DEVIL FRUIT") && !panel.title().contains("PIKA"), "the fruit's board: never the fruit's name (5.7.0)");
        AbilityPanel.Row beam = panel.rows().get(0);
        Check.that(beam.name().equals("Light Beam") && !beam.locked() && Math.abs(beam.ready() - 0.5) < 1e-9, "a recharging move, half way");
        AbilityPanel.Row mirror = panel.rows().get(1);
        Check.that(mirror.locked() && mirror.needs().equals("400") && mirror.colour() == AbilityPanel.DIM, "a move not reached yet: dim, with what it needs");
        Check.that(panel.theme() == AbilityPanel.Theme.FRUIT && panel.accent() == AbilityPanel.FRUIT_PINK, "5.5.2: the fruit's green and pink board");
        Check.that(chip(panel, "J", "Armament", false) && chip(panel, "H", "Visual", false), "5.5.2: Haki's keys on the fruit's board too");
        Check.that(panel.split() < 0 && panel.rows().size() == 2, "6.7.2: nothing else gained: no ABILITIES heading");
        Check.that(panel.footer().equals("hold R powers"), "the grey line: R held: " + panel.footer());
        // 6.7.2: one board: the fruit's moves, then the Abilities under their heading, their second-page keys behind Alt
        AbilityPanel.Panel both = AbilityPanel.of(board(false, "drawn", "Pika Pika", true, false, true, true));
        Check.that(both.split() == 2 && both.note().equals("katana drawn") && both.rows().get(0).name().equals("Light Beam")
            && both.rows().get(2).name().equals("Cut string"), "the fruit's moves first, then the ABILITIES heading at the blade's lines");
        Check.that(has(both, "Alt+N hold", "WiFi Haki") && has(both, "Alt+M", "Galaxy Impact") && has(both, "LMB", "Cut string"),
            "behind Alt only the keys the fruit holds: WiFi Haki and Galaxy Impact; the mouse stays the blade's");
        Check.that(row(both, "Galaxy Impact").colour() != AbilityPanel.DIM && row(both, "Light Beam").colour() != AbilityPanel.DIM,
            "Alt not held: both parts lit (the second page one key away)");
        AbilityPanel.Panel over = AbilityPanel.of(board(true, "drawn", "Pika Pika", true, false, true, true));
        Check.that(row(over, "Light Beam").colour() == AbilityPanel.DIM && row(over, "Galaxy Impact").colour() != AbilityPanel.DIM,
            "Alt held: the fruit's lines dim, the Abilities lit");
        AbilityPanel.Input in = board(false, null, "Pika Pika", true, false, false, true);
        AbilityPanel.Panel sight = AbilityPanel.of(new AbilityPanel.Input(in.keys(), in.style(), in.styleColour(), in.combat(), in.styleMoves(),
            in.sword(), in.fruit(), in.fruitColour(), in.fruitMode(), in.fruitMoves(), in.haki(), in.armament(), in.observation(), in.ryou(),
            in.hakiSlots(), in.energy(), in.maxEnergy(), false, true));
        Check.that(chip(sight, "H", "Future Sight", true), "5.5.2: Future Sight lights the Visual key (the letterbox gone)");
        java.util.Map<String, String> dragon = new java.util.HashMap<>(PAGES);
        dragon.remove("toggle");
        AbilityPanel.Panel locked = AbilityPanel.of(new AbilityPanel.Input(dragon, in.style(), in.styleColour(), in.combat(), in.styleMoves(),
            in.sword(), in.fruit(), in.fruitColour(), in.fruitMode(), in.fruitMoves(), in.haki(), in.armament(), in.observation(), in.ryou(),
            in.hakiSlots(), in.energy(), in.maxEnergy()));
        Check.that(locked.footer().isEmpty(), "R locked (a dragon): no grey line");
    }

    static void off() {
        AbilityPanel.Panel panel = AbilityPanel.of(bare(false, null, null, false, false, false));
        Check.that(panel.title().equals("ABILITIES") && !has(panel, "R", "Combat mode") && !panel.subtitle().contains("combat mode off"),
            "4.2.2: no combat mode to turn on, never \"combat mode off\"");
        Check.that(chip(panel, "J", "Armament", false) && chip(panel, "G", "Conqueror", false), "Haki's keys on the strip, in any form");
        Check.that(AbilityPanel.seconds(30).equals("1.5s") && AbilityPanel.seconds(400).equals("20s"), "recharges in seconds");
    }

    static void layout() {
        UiCanvas measure = new UiCanvas() {
            public void fill(int x0, int y0, int x1, int y1, int argb) {
            }

            public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
            }

            public void text(String text, int x, int y, int argb, boolean shadow) {
            }

            public int width(String text) {
                return text.length() * 6;
            }

            public void face(int x, int y, int size) {
            }

            public void push() {
            }

            public void translate(float x, float y) {
            }

            public void scale(float factor) {
            }

            public void pop() {
            }
        };
        AbilityPanel.Panel panel = AbilityPanel.of(bare(true, "drawn", null, false, true, true));
        AbilityHudView.Layout layout = AbilityHudView.layout(measure, panel);
        Check.that(layout.height() == 4 + 16 + 5 + panel.rows().size() * 10 // 5.7.0: the header 22 to 16 with the smaller emblems
            + 3 + 10 + 2 + 8 + 4 - 2,
            "one line a move under the title and the gauge, then the Haki strip and the grey line: " + layout.height());
        Check.that(layout.width() >= AbilityHudView.FOOT_SCALE * measure.width(panel.footer()) && layout.footTop() > layout.chipsTop()
            && layout.chipsTop() > layout.rowsTop(), "the strip under the moves, the grey line under the strip, and wide enough for it");
        float[] box = layout.rule().bounds();
        Check.that(layout.emblem().fills() > 0 && layout.rule().fills() > 0 && layout.emblem().fills() < 600 && layout.rule().fills() < 400,
            "the art is a few hundred fills at most: " + layout.emblem().fills() + ", " + layout.rule().fills());
        Check.that(box[2] <= layout.width() - 4 && box[0] >= -2, "the sword rule stays inside the card: " + java.util.Arrays.toString(box));
        AbilityPanel.Panel green = AbilityPanel.of(bare(false, null, "Pika Pika", true, false, false));
        AbilityHudView.Layout leafy = AbilityHudView.layout(measure, green);
        float[] vine = leafy.decor().bounds();
        Check.that(leafy.decor().fills() > 0 && leafy.decor().fills() < 1500 && vine[0] >= -1 && vine[1] >= -6
            && vine[2] <= leafy.width() + 5 && vine[3] <= leafy.height() + 2,
            "the vine keeps to the card's edges: " + java.util.Arrays.toString(vine) + " fills " + leafy.decor().fills() + " card " + leafy.width() + "x" + leafy.height());
        int longest = 0;
        for (AbilityPanel.Row row : panel.rows()) {
            longest = Math.max(longest, measure.width(row.name()));
        }
        Check.that(layout.width() >= longest + layout.keyWidth(), "wide enough for every name after the keys");
        // 6.7.2: a fruit's board with the Abilities under it: the heading's band, each part's own keys' column
        AbilityPanel.Panel both = AbilityPanel.of(board(false, "drawn", "Pika Pika", true, false, true, true));
        AbilityHudView.Layout two = AbilityHudView.layout(measure, both);
        Check.that(two.height() == 4 + 16 + 5 + both.rows().size() * 10 + AbilityHudView.SECTION + 3 + 10 + 2 + 8 + 4 - 2 + 2,
            "the ABILITIES heading adds its band: " + two.height());
        Check.that(AbilityHudView.rowTop(two, 1) == two.rowsTop() + 10 && AbilityHudView.rowTop(two, 2) == two.rowsTop() + 20 + AbilityHudView.SECTION,
            "the lines under the heading start below its band");
        Check.that(two.keys(0) == measure.width("G") + 4 && two.keys(2) == measure.width("Alt+N hold") + 4 && two.keys(0) < two.keys(2),
            "each part its own keys' column: the fruit's short keys never pushed across by Alt+N hold");
        int widest = 0;
        for (int i = 0; i < both.rows().size(); i++) {
            widest = Math.max(widest, two.keys(i) + AbilityHudView.GAP + measure.width(both.rows().get(i).name()));
        }
        Check.that(two.keyWidth() + AbilityHudView.GAP + two.nameWidth() >= widest && two.width() >= widest + 12,
            "wide enough for every line of both parts");
        Check.that(layout.height() * AbilityHudFits.SCALE < 140, "small on screen: it fits above the chat");
    }

    /** The game's scale (client/AbilityHud.SCALE: 0.6), kept here so the pure test does not load the client class. */
    static final class AbilityHudFits {
        static final float SCALE = 0.6F;
    }

    /**
     * The Energy bar (ui/EnergyBarView) draws only inside its place over the food bar (the food row's width, its thunderbolt
     * at the right end), whatever the energy, the white chip, the time and a refused move's shake.
     */
    static void energy() {
        int right = 200;
        int top = 100;
        int[] box = {right - EnergyBarView.WIDTH - 3, top - EnergyBarView.EMBLEM, right + EnergyBarView.EMBLEM / 2 + 4, top + EnergyBarView.HEIGHT + 4};
        for (double fill : new double[] {0.0, 0.05, 0.18, 0.5, 1.0}) {
            for (double denied : new double[] {0.0, 1.0}) {
                for (double time = 0; time < 40; time += 7) {
                    boolean[] inside = {true};
                    int[] drawn = {0};
                    UiCanvas canvas = new UiCanvas() {
                        @Override
                        public void fill(int x0, int y0, int x1, int y1, int argb) {
                            drawn[0]++;
                            inside[0] &= x0 >= box[0] && x1 <= box[2] && y0 >= box[1] && y1 <= box[3];
                        }

                        @Override
                        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
                            this.fill(x0, y0, x1, y1, top);
                        }

                        @Override
                        public void text(String text, int x, int y, int argb, boolean shadow) {
                            inside[0] = false;
                        }

                        @Override
                        public int width(String text) {
                            return text.length() * 6;
                        }

                        @Override
                        public void face(int x, int y, int size) {
                            inside[0] = false;
                        }

                        @Override
                        public void push() {
                        }

                        @Override
                        public void translate(float x, float y) {
                        }

                        @Override
                        public void scale(float factor) {
                        }

                        @Override
                        public void pop() {
                        }
                    };
                    EnergyBarView.draw(canvas, right, top, fill, Math.min(1.0, fill + 0.2), time, denied, time > 20);
                    Check.that(drawn[0] > 40 && inside[0], "energy bar: drawn in its place (fill " + fill + ", denied " + denied + ", t " + time + ")");
                }
            }
        }
    }

    /**
     * 3.2.0: each fruit's rarity shown in its name and everywhere it is named (Mythical the Nika fruit and the Uo Uo no Mi, Legendary
     * the rest at the time): every fruit has its rank, its name in the language file is written in that rank's colour, the Devil Fruits tab's title is
     * there, and every fruit move with a cooldown has its line in the book of moves (progress/MoveBook).
     */
    /**
     * The Nika fruit's moves the original's controller still runs: Gear 5's Goof Ball, Gigante, Rubber World and Star Gun alone (the base
     * form's are server/GomuMoves'; the stretching click, the original's Rocket, Gatling and Coil Spring are gone).
     */
    static void nika() {
        java.util.Set<String> awake = java.util.Set.of("WHIP", "GIANT_START", "GIANT_RELEASE", "RUBBER_WORLD_START", "RUBBER_WORLD_RELEASE", "STAR_GUN");
        for (com.hexhaki.network.GearAction action : com.hexhaki.network.GearAction.values()) {
            Check.that(com.hexhaki.piece.server.NikaRules.awake(action) == awake.contains(action.name()),
                "nika: " + action + (awake.contains(action.name()) ? " is Gear 5's" : " is refused"));
        }
        for (String needed : awake) {
            Check.that(java.util.Arrays.stream(com.hexhaki.network.GearAction.values()).anyMatch(a -> a.name().equals(needed)),
                "nika: the original has " + needed);
        }
        // 3.2.6: the Bajrang Gun's slam clip turns the body and points the arm by gear/NikaSlam's very numbers (client/gear/NikaFist
        // draws the fist where they say): at each key, the body's pitch (PlayerAnimator's: back positive) and the arm's
        String clip;
        try {
            clip = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/gear5_bajrang_slam.json"));
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
        for (int k = 0; k < com.hexhaki.piece.gear.NikaSlam.T.length; k++) {
            int tick = (int) com.hexhaki.piece.gear.NikaSlam.T[k];
            double body = -com.hexhaki.piece.gear.NikaSlam.PITCH[k];
            double arm = com.hexhaki.piece.gear.NikaSlam.armPitch(k);
            Check.that(keyed(clip, tick, "body", fmt(body)), "nika: the slam's body pitch at " + tick + " is NikaSlam's (" + body + ")");
            Check.that(keyed(clip, tick, "rightArm", fmt(arm)), "nika: the slam's arm pitch at " + tick + " is NikaSlam's (" + arm + ")");
        }
        giantHold();
        starRubber();
        rubberWorld();
        toonForce();
        rubberJump();
        dawnPistol();
        goofAndDawnWhip();
        brokenBones();
        giantThrow();
    }

    /**
     * 3.3.9: Dawn Pistol (as designed; first person left alone): its two clips keep every arm move of gear5_pistol
     * exactly (first person is the original's own, and the third-person arms match it), key no head and no leg, and hold the body square
     * (within 6 degrees, no overshooting easing) while the stretched arm is out (ticks 6 to 13: the original draws it in the turned body's
     * frame); the POW is a Nika kind of its own, cheap, and gone after its life.
     */
    static void dawnPistol() {
        java.util.regex.Pattern arms = java.util.regex.Pattern.compile("\\{\"tick\":[^{}]*\"(?:rightArm|leftArm)\":\\{[^{}]*\\}\\}");
        java.util.regex.Pattern yaw = java.util.regex.Pattern.compile("\\{\"tick\":([0-9.]+),\"easing\":\"(\\w+)\",\"body\":\\{\"yaw\":(-?[0-9.]+)\\}\\}");
        java.util.List<String> pistol = matches(arms, clipText("gear5_pistol"));
        Check.that(pistol.size() >= 16, "dawnPistol: gear5_pistol's arm moves read (" + pistol.size() + ")");
        for (String name : new String[] {com.hexhaki.piece.server.NikaPistol.CLIP_RIGHT, com.hexhaki.piece.server.NikaPistol.CLIP_LEFT}) {
            String text = clipText(name);
            Check.that(matches(arms, text).equals(pistol), "dawnPistol: " + name + "'s arms are gear5_pistol's exactly");
            Check.that(!text.contains("\"head\"") && !text.contains("Leg\""), "dawnPistol: " + name + " keys no head and no leg");
            java.util.regex.Matcher m = yaw.matcher(text);
            int keys = 0;
            double wound = 0;
            while (m.find()) {
                double tick = Double.parseDouble(m.group(1));
                double value = Double.parseDouble(m.group(3));
                wound = Math.max(wound, Math.abs(value));
                keys++;
                if (tick >= 6 && tick <= 13) {
                    Check.that(Math.abs(value) <= 6 && !m.group(2).contains("back") && !m.group(2).contains("elastic"),
                        "dawnPistol: " + name + " square while the arm is out (" + value + " at " + tick + ")");
                }
            }
            Check.that(keys >= 6 && wound >= 30, "dawnPistol: " + name + " winds the body up (" + wound + ")");
        }
        int pow = com.hexhaki.piece.server.NikaPistol.POW;
        Check.that(pow >= 160 && pow < 180 && pow != com.hexhaki.piece.server.NikaJump.LAND
            && pow != com.hexhaki.piece.server.GiantHold.HOLD && pow != com.hexhaki.piece.server.GiantHold.LET_GO, "dawnPistol: the POW's own Nika kind");
        int[] quads = new int[1];
        com.hexhaki.piece.dragon.FireMesh.Sink count = (xyz, argb) -> quads[0]++;
        int most = 0;
        for (double age = 0; age <= com.hexhaki.piece.gear.NikaArt.POW_LIFE; age += 0.5) {
            quads[0] = 0;
            com.hexhaki.piece.gear.NikaArt.pow(count, 0.3, 1.0, 5.0, 0, 0, 1, age, 1.9, 7);
            most = Math.max(most, quads[0]);
        }
        Check.that(most > 60 && most < 400, "dawnPistol: the POW drawn, cheaply (" + most + " quads at most)");
        quads[0] = 0;
        com.hexhaki.piece.gear.NikaArt.pow(count, 0.3, 1.0, 5.0, 0, 0, 1, com.hexhaki.piece.gear.NikaArt.POW_LIFE + 0.5, 1.9, 7);
        Check.that(quads[0] == 0, "dawnPistol: the POW gone after its life");
        Check.that(com.hexhaki.piece.server.NikaPistol.PISTOL_AWARD == 5, "dawnPistol: the Pistol's landing (the original's award 5)");
        // 3.4.0: the fist goes through the body, stretching the skin enormously, then a catastrophic knock-back that destroys every
        // block in the way: the skin out of the body, held while the body is pinned, snapped back as it
        // is launched; through every block up to obsidian
        Check.that(com.hexhaki.piece.gear.NikaSkin.out(-0.1) == 0 && com.hexhaki.piece.gear.NikaSkin.out(com.hexhaki.piece.gear.NikaSkin.life()) == 0,
            "dawnPistol: no skin before the blow or after it snaps back");
        // 3.4.1: the skin stretches to its limit slower and slower the further it gets: fast at first, slowing, at its
        // limit when the body is launched
        double first = com.hexhaki.piece.gear.NikaSkin.out(1) - com.hexhaki.piece.gear.NikaSkin.out(0);
        double lastTick = com.hexhaki.piece.gear.NikaSkin.out(com.hexhaki.piece.gear.NikaSkin.PIN - 0.01)
            - com.hexhaki.piece.gear.NikaSkin.out(com.hexhaki.piece.gear.NikaSkin.PIN - 1);
        Check.that(first > 5 * lastTick && com.hexhaki.piece.gear.NikaSkin.out(com.hexhaki.piece.gear.NikaSkin.PIN - 0.01) > 0.98,
            "dawnPistol: the skin stretches slower and slower to its limit (" + first + " then " + lastTick + ")");
        Check.that(com.hexhaki.piece.server.NikaPistol.STRAIGHT >= 5 && com.hexhaki.piece.server.NikaPistol.LAUNCH_SPEED >= 4.5
            && com.hexhaki.piece.server.NikaPistol.LAUNCH_SPEED < 10, "dawnPistol: launched in a straight line, fast (and under the game's check)");
        Check.that(com.hexhaki.piece.gear.NikaSkin.out(com.hexhaki.piece.gear.NikaSkin.PIN + com.hexhaki.piece.gear.NikaSkin.SNAP * 0.6) < 0.3,
            "dawnPistol: snapped back as the body is launched");
        Check.that(com.hexhaki.piece.gear.NikaSkin.LENGTH >= 5.0, "dawnPistol: the skin stretched to insane amounts (" + com.hexhaki.piece.gear.NikaSkin.LENGTH + ")");
        Check.that(com.hexhaki.piece.server.NikaPistol.LAUNCH_HARDEST >= 50.0F, "dawnPistol: launched through every block up to obsidian");
        int[] skinQuads = new int[1];
        com.hexhaki.piece.horo.AstralArt.Skin skinCount = (xyz, uv, argb, nx, ny, nz) -> skinQuads[0]++;
        com.hexhaki.piece.gear.NikaSkin.skin(skinCount, 0, 1, 5, 0, 0, 1, com.hexhaki.piece.gear.NikaSkin.LENGTH, 0.4,
            com.hexhaki.piece.gear.NikaSkin.BULB, 0, 1, 0, 1, -1, 0);
        quads[0] = 0;
        com.hexhaki.piece.gear.NikaSkin.heat(count, 0, 1, 5, 0, 0, 1, com.hexhaki.piece.gear.NikaSkin.LENGTH, 0.4, com.hexhaki.piece.gear.NikaSkin.BULB,
            1.0, 0);
        Check.that(skinQuads[0] > 50 && skinQuads[0] + quads[0] < 1200, "dawnPistol: the stretched skin cheap (" + skinQuads[0] + " + " + quads[0] + ")");
    }

    /**
     * 3.4.4: Goof Ball and Dawn Whip reworked (Goof Ball only transformed): the
     * clips key no head and last what the timelines say (gear/NikaGoof, gear/NikaDawn, server/NikaWhip run them); Dawn Whip's yaw has
     * the leg along the look at the impact and lands on whole turns where it hands over; their own message kinds (none of the Nika
     * fruit's others); the leg's stretch sent so it is out at the impact; the art cheap (one user's busiest moment under 16,000 quads)
     * and gone after its life; only the limbs' faces turned to the eye drawn.
     */
    static void goofAndDawnWhip() {
        for (String name : new String[] {"gear5_goof_spin", "gear5_goof_dizzy", "gear5_dawn_whip", "gear5_dawn_pop"}) {
            String text = clipText(name);
            Check.that(!text.contains("\"head\""), "goofWhip: " + name + " keys no head");
            Check.that(com.hexhaki.piece.gear.ToonForce.score(name) != null, "goofWhip: " + name + " has Toon Force beats");
        }
        Check.that(clipText("gear5_goof_spin").contains("\"endTick\":" + (com.hexhaki.piece.gear.NikaGoof.SPIN + 4) + ",")
            && clipText("gear5_goof_spin").contains("\"returnTick\":" + com.hexhaki.piece.gear.NikaGoof.SPIN + ","),
            "goofWhip: the spin-up loops from the ball's tick");
        Check.that(clipText("gear5_dawn_whip").contains("\"endTick\":" + (com.hexhaki.piece.gear.NikaDawn.POP + 1) + ","),
            "goofWhip: Dawn Whip's clip runs to the pop");
        Check.that(clipText("gear5_dawn_pop").contains("\"endTick\":" + com.hexhaki.piece.gear.NikaDawn.POP_CLIP + ","),
            "goofWhip: the pop's clip");
        // the body's yaw at the impact: the leg along the look (a whole number of turns), and whole turns where the clip hands over
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\{\"tick\":(\\d+),\"easing\":\"\\w+\",\"body\":\\{\"yaw\":(-?[0-9.]+)\\}\\}")
            .matcher(clipText("gear5_dawn_whip"));
        java.util.Map<Integer, Double> yaws = new java.util.HashMap<>();
        while (m.find()) {
            yaws.put(Integer.parseInt(m.group(1)), Double.parseDouble(m.group(2)));
        }
        Double impact = yaws.get(com.hexhaki.piece.gear.NikaDawn.IMPACT);
        Check.that(impact != null && Math.abs(impact % 360.0) < 1.0E-6 && impact > 0, "goofWhip: the leg along the look at the impact (" + impact + ")");
        Double last = yaws.get(com.hexhaki.piece.gear.NikaDawn.POP);
        Check.that(last != null && Math.abs(last % 360.0) < 1.0E-6, "goofWhip: whole turns where the clip hands over (" + last + ")");
        Double wound = yaws.get(com.hexhaki.piece.gear.NikaDawn.WIND);
        Check.that(wound != null && wound < -250, "goofWhip: wound up the wrong way first (" + wound + ")");
        // 3.4.6: the leg once did not show in the render; the leg drawn by gear/NikaDawn.leg turns as the clip turns the body
        // (its yaw table is the clip's at every key from 10 to 28), is at its full reach at the impact, and back in after
        for (int k = 0; k < com.hexhaki.piece.gear.NikaDawn.YAW_TICKS.length; k++) {
            int tick = (int) com.hexhaki.piece.gear.NikaDawn.YAW_TICKS[k];
            Double keyed = yaws.get(tick);
            Check.that(keyed != null && Math.abs(keyed - com.hexhaki.piece.gear.NikaDawn.YAW[k]) < 1.0E-6,
                "goofWhip: the leg's turn at " + tick + " is the clip's (" + keyed + ", " + com.hexhaki.piece.gear.NikaDawn.YAW[k] + ")");
        }
        Check.that(Math.abs(com.hexhaki.piece.gear.NikaDawn.legLength(com.hexhaki.piece.gear.NikaDawn.IMPACT) - com.hexhaki.piece.gear.NikaDawn.REACH) < 1.0E-9
            && com.hexhaki.piece.gear.NikaDawn.legLength(com.hexhaki.piece.gear.NikaDawn.LEG_OUT - 0.5) == 0.0
            && com.hexhaki.piece.gear.NikaDawn.legLength(com.hexhaki.piece.gear.NikaDawn.LEG_BACK + 0.5) == 0.0,
            "goofWhip: the leg at its full reach at the impact, not out before or after");
        int[] legQuads = new int[1];
        com.hexhaki.piece.gear.NikaDawn.leg((xyz, uv, argb, nx, ny, nz) -> legQuads[0]++, new com.hexhaki.piece.style.StyleShow.Place(0.3, -1.6,
            4.0, 0.4), com.hexhaki.piece.gear.NikaDawn.IMPACT, false, com.hexhaki.piece.gear.NikaDawn.COAT);
        Check.that(legQuads[0] > 12 && legQuads[0] < 80, "goofWhip: the leg drawn, cheaply (" + legQuads[0] + " quads)");
        Check.that(com.hexhaki.piece.gear.NikaDawn.WIND < com.hexhaki.piece.gear.NikaDawn.IMPACT
            && com.hexhaki.piece.gear.NikaDawn.IMPACT < com.hexhaki.piece.gear.NikaDawn.OVERSPIN
            && com.hexhaki.piece.gear.NikaDawn.OVERSPIN + com.hexhaki.piece.gear.NikaDawn.DEPTH * com.hexhaki.piece.gear.NikaDawn.DRILL_STEP
                <= com.hexhaki.piece.gear.NikaDawn.DRILL
            && com.hexhaki.piece.gear.NikaDawn.DRILL < com.hexhaki.piece.gear.NikaDawn.POP, "goofWhip: the six phases in order, the shaft dug before the drill ends");
        int[] kinds = {com.hexhaki.piece.server.NikaWhip.GOOF, com.hexhaki.piece.server.NikaWhip.GOOF_HIT, com.hexhaki.piece.server.NikaWhip.GOOF_POP,
            com.hexhaki.piece.server.NikaWhip.DAWN, com.hexhaki.piece.server.NikaWhip.DAWN_HIT, com.hexhaki.piece.server.NikaWhip.DAWN_DRILL,
            com.hexhaki.piece.server.NikaWhip.DAWN_POP, com.hexhaki.piece.server.NikaWhip.STOP};
        for (int i = 0; i < kinds.length; i++) {
            int k = kinds[i];
            Check.that(k == 165 + i, "goofWhip: kind " + k + " in order from 165");
            Check.that(k != com.hexhaki.piece.server.NikaPistol.POW
                && k != com.hexhaki.piece.server.NikaJump.LAND && k != com.hexhaki.piece.server.GiantHold.HOLD
                && k != com.hexhaki.piece.server.GiantHold.LET_GO && k < 180, "goofWhip: kind " + k + " is its own");
        }
        // the busiest moment: one ball with its limbs, three bursts, a pop and the stars, then Dawn Whip's every effect at its height
        int[] quads = new int[1];
        com.hexhaki.piece.dragon.FireMesh.Sink count = (xyz, argb) -> quads[0]++;
        int[] skins = new int[1];
        boolean[] outward = {true};
        com.hexhaki.piece.horo.AstralArt.Skin skin = (xyz, uv, argb, nx, ny, nz) -> {
            skins[0]++;
            // only the faces turned to the eye (the phone culls nothing: a far face would show through)
            double cx = (xyz[0] + xyz[6]) * 0.5;
            double cy = (xyz[1] + xyz[7]) * 0.5;
            double cz = (xyz[2] + xyz[8]) * 0.5;
            if (nx * cx + ny * cy + nz * cz > 1.0E-9) {
                outward[0] = false;
            }
        };
        int most = 0;
        for (double age = 0; age <= 30; age += 0.5) {
            quads[0] = 0;
            com.hexhaki.piece.gear.NikaGoof.ball(count, 0.4, 0.9, 3.0, age, 7);
            com.hexhaki.piece.gear.NikaGoof.limbs(skin, 0.4, 0.9, 3.0, age, 7, false);
            com.hexhaki.piece.gear.NikaGoof.burst(count, 1.0, 1.0, 3.0, age % 6, 0.32, 3);
            com.hexhaki.piece.gear.NikaGoof.burst(count, -1.0, 1.0, 3.0, (age + 2) % 6, 0.32, 4);
            com.hexhaki.piece.gear.NikaGoof.pop(count, 3.0, 0.9, 3.0, age % 10, 5);
            com.hexhaki.piece.gear.NikaGoof.dizzy(count, 3.0, 2.0, 3.0, age, com.hexhaki.piece.gear.NikaGoof.DIZZY, 5);
            most = Math.max(most, quads[0]);
        }
        Check.that(most > 1000 && most < 16000, "goofWhip: Goof Ball drawn, under 16,000 quads (" + most + ")");
        Check.that(skins[0] > 0 && outward[0], "goofWhip: the limbs' skin faces drawn, only those turned to the eye");
        most = 0;
        for (double age = 0; age <= com.hexhaki.piece.gear.NikaDawn.POP; age += 0.5) {
            quads[0] = 0;
            double t = age - com.hexhaki.piece.gear.NikaDawn.WIND;
            com.hexhaki.piece.gear.NikaDawn.coil(count, 0.4, -1.0, 3.0, age, 5);
            com.hexhaki.piece.gear.NikaDawn.smear(count, new com.hexhaki.piece.style.StyleShow.Place(0.4, -1.0, 3.0, 0.3), age, 5);
            for (int k = 0; k < 4; k++) {
                com.hexhaki.piece.gear.NikaDawn.crack(count, 3.0 + k, 0, 6.0, 1, 0, age - com.hexhaki.piece.gear.NikaDawn.IMPACT, 1.8, k);
            }
            com.hexhaki.piece.gear.NikaDawn.whirl(count, 0.4, -1.0, 3.0, age - com.hexhaki.piece.gear.NikaDawn.IMPACT, 0.5, 5);
            com.hexhaki.piece.gear.NikaDawn.drill(count, 0.4, -1.0, 3.0, age - com.hexhaki.piece.gear.NikaDawn.OVERSPIN, true, 5);
            com.hexhaki.piece.gear.NikaDawn.pop(count, 0.4, -1.0, 3.0, age - com.hexhaki.piece.gear.NikaDawn.POP + 6, 5);
            most = Math.max(most, quads[0]);
        }
        Check.that(most > 300 && most < 16000, "goofWhip: Dawn Whip drawn, under 16,000 quads (" + most + ")");
        quads[0] = 0;
        com.hexhaki.piece.gear.NikaGoof.pop(count, 0, 0.9, 3.0, com.hexhaki.piece.gear.NikaGoof.POP_LIFE + 0.5, 5);
        com.hexhaki.piece.gear.NikaDawn.crack(count, 0, 0.9, 3.0, 1, 0, com.hexhaki.piece.gear.NikaDawn.CRACK_LIFE + 0.5, 1.8, 5);
        com.hexhaki.piece.gear.NikaDawn.pop(count, 0, 0.9, 3.0, com.hexhaki.piece.gear.NikaDawn.POP_LIFE + 0.5, 5);
        com.hexhaki.piece.gear.NikaGoof.dizzy(count, 0, 2.0, 3.0, com.hexhaki.piece.gear.NikaGoof.DIZZY + 1, com.hexhaki.piece.gear.NikaGoof.DIZZY, 5);
        Check.that(quads[0] == 0, "goofWhip: every effect gone after its life");
        Check.that(com.hexhaki.piece.gear.NikaGoof.reach(0) < 0.01 && com.hexhaki.piece.gear.NikaGoof.reach(0.4) > 0.99
            && com.hexhaki.piece.gear.NikaGoof.reach(1.0) < 0.01, "goofWhip: a limb punches out and comes back in");
    }

    /**
     * 3.4.5: Broken Bones (Slowness I and a fall into ragdoll at random times while it lasts: 20 s, a fall every 3 to 6 s): its numbers, its own X-ray message kind (none of the Gura fruit's others), the GIF's timing (12
     * frames of 240 ms, played once), its name.
     */
    static void brokenBones() {
        Check.that(com.hexhaki.piece.server.BrokenBones.TICKS == 400, "brokenBones: 20 seconds");
        Check.that(com.hexhaki.piece.server.BrokenBones.LEAST == 60 && com.hexhaki.piece.server.BrokenBones.LEAST
            + com.hexhaki.piece.server.BrokenBones.SPREAD == 120, "brokenBones: a fall every 3 to 6 seconds");
        Check.that(com.hexhaki.piece.server.BrokenBones.FALL > 0 && com.hexhaki.piece.server.BrokenBones.FALL < 60,
            "brokenBones: each fall short (" + com.hexhaki.piece.server.BrokenBones.FALL + " ticks)");
        int xray = com.hexhaki.piece.server.BrokenBones.XRAY;
        int[] gura = {com.hexhaki.piece.server.GuraMoves.CRACK, com.hexhaki.piece.server.GuraMoves.BUBBLE_ON, com.hexhaki.piece.server.GuraMoves.BUBBLE_OFF,
            com.hexhaki.piece.server.GuraMoves.SHOCK, com.hexhaki.piece.server.GuraMoves.QUAKE, com.hexhaki.piece.server.GuraMoves.SHAKE_ON,
            com.hexhaki.piece.server.GuraMoves.SHAKE_OFF, com.hexhaki.piece.server.GuraMoves.RIFT, com.hexhaki.piece.server.GuraMoves.TSUNAMI,
            com.hexhaki.piece.server.GuraMoves.LEAP, com.hexhaki.piece.server.GuraMoves.DASH, com.hexhaki.piece.server.GuraMoves.TREMOR,
            com.hexhaki.piece.server.GuraMoves.HEAVE};
        for (int k : gura) {
            Check.that(k != xray, "brokenBones: the X-ray's kind is its own (" + k + ")");
        }
        Check.that(xray >= 60 && xray < 80, "brokenBones: the X-ray in the Gura fruit's kinds");
        Check.that(text("src/main/resources/assets/hexhaki/lang/en_us.json").contains("\"effect.hexhaki.broken_bones\": \"Broken Bones\""),
            "brokenBones: its name");
        Check.that(text("src/main/java/com/hexhaki/piece/client/gura/BonesOverlay.java").contains("FRAMES = 12;")
            && text("src/main/java/com/hexhaki/piece/client/gura/BonesOverlay.java").contains("FRAME_MS = 240L;"),
            "brokenBones: the GIF's own timing (12 frames of 240 ms)");
    }

    /**
     * 3.4.7: the Giant's throw on a horizontal line like the others, with HexPiece's own effect where the one thrown crashes into
     * something: the flight flat and straight (well under the game's movement check), its own message kinds (none of
     * the Nika fruit's others), the trail and the crash cheap and gone after their life, the patch row in place.
     */
    static void giantThrow() {
        Check.that(com.hexhaki.piece.server.GiantThrow.SPEED > 2.0 && com.hexhaki.piece.server.GiantThrow.SPEED < 10.0
            && com.hexhaki.piece.server.GiantThrow.STRAIGHT >= 8, "giantThrow: a fast, long, straight flight");
        int fly = com.hexhaki.piece.server.GiantThrow.FLY;
        int crash = com.hexhaki.piece.server.GiantThrow.CRASH;
        Check.that(fly == 173 && crash == 174 && fly > com.hexhaki.piece.server.NikaWhip.STOP, "giantThrow: its own kinds after Dawn Whip's");
        int[] quads = new int[1];
        com.hexhaki.piece.dragon.FireMesh.Sink count = (xyz, argb) -> quads[0]++;
        int most = 0;
        for (double age = 0; age <= 16; age += 0.5) {
            quads[0] = 0;
            com.hexhaki.piece.gear.NikaThrow.trail(count, 0.3, 4.0, 6.0, 0, 1, age, 1.9, 5);
            com.hexhaki.piece.gear.NikaThrow.crash(count, 0.3, 1.0, 6.0, 0, 1, age, 1.9, 5);
            most = Math.max(most, quads[0]);
        }
        Check.that(most > 200 && most < 6000, "giantThrow: the trail and crash drawn, cheaply (" + most + ")");
        quads[0] = 0;
        com.hexhaki.piece.gear.NikaThrow.trail(count, 0.3, 4.0, 6.0, 0, 1, com.hexhaki.piece.gear.NikaThrow.TRAIL_LIFE + 0.5, 1.9, 5);
        com.hexhaki.piece.gear.NikaThrow.crash(count, 0.3, 1.0, 6.0, 0, 1, com.hexhaki.piece.gear.NikaThrow.CRASH_LIFE + 0.5, 1.9, 5);
        Check.that(quads[0] == 0, "giantThrow: gone after their life");
        Check.that(text("patch/PiecePatch.java").contains("\"com/hexhaki/piece/server/GiantThrow\", \"integer\", 2}"),
            "giantThrow: GiantGrab.release's two GearData.integer calls go through GiantThrow");
    }

    static String text(String path) {
        try {
            return java.nio.file.Files.readString(java.nio.file.Path.of(path));
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    static String clipText(String name) {
        try {
            return java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/" + name + ".json"))
                .replaceAll("\\s+", "");
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    static java.util.List<String> matches(java.util.regex.Pattern pattern, String text) {
        java.util.List<String> out = new java.util.ArrayList<>();
        java.util.regex.Matcher m = pattern.matcher(text);
        while (m.find()) {
            out.add(m.group());
        }
        java.util.Collections.sort(out);
        return out;
    }

    /**
     * 3.3.2: in Gear 5 the jump is much higher and always turns the ground to rubber (about 5 blocks): the jump goes about five blocks up, its ground only ever rises, springs up under the take-off and not under the landing feet,
     * settles within its life and its reach; Rubber World throws what stands where a crest rises, harder for a faster rise.
     */
    static void rubberJump() {
        double y = 0;
        double v = com.hexhaki.piece.gear.RubberJump.lifted(0.42);
        double peak = 0;
        for (int t = 0; t < 60 && y >= 0; t++) {
            y += v;
            v = (v - 0.08) * 0.98;
            peak = Math.max(peak, y);
        }
        Check.that(peak > 4.5 && peak < 5.5, "rubberJump: a Gear 5 jump goes about five blocks up (" + peak + ")");
        Check.that(com.hexhaki.piece.gear.RubberJump.lifted(-0.1) == -0.1, "rubberJump: a body not going up is not lifted");
        for (boolean landing : new boolean[] {false, true}) {
            double most = 0;
            for (double t = -1; t <= com.hexhaki.piece.gear.RubberJump.LIFE + 2; t += 0.5) {
                for (double r = 0; r < 8; r += 0.25) {
                    for (double a = 0; a < 6.3; a += 0.7) {
                        double h = com.hexhaki.piece.gear.RubberJump.hop(r, a, t, landing);
                        Check.that(h >= 0 && h < 2.4, "rubberJump: the ground rises 0 to 2.4 (" + h + " at r " + r + ", t " + t + ")");
                        most = Math.max(most, h);
                        if (t > com.hexhaki.piece.gear.RubberJump.LIFE || t < 0
                            || r > (landing ? com.hexhaki.piece.gear.RubberJump.LAND_RADIUS : com.hexhaki.piece.gear.RubberJump.HOP_RADIUS)) {
                            Check.that(h == 0, "rubberJump: still outside its life and reach (" + h + " at r " + r + ", t " + t + ")");
                        }
                    }
                }
            }
            Check.that(most > 0.4, "rubberJump: the ground visibly rises (" + most + ")");
            // 3.3.8: the ripples lift higher, about twice as much: the first ring lifts about twice 3.3.2's
            Check.that(most > (landing ? 0.85 : 1.0), "rubberJump: 3.3.8's ripples lift about twice as high (" + most + ")");
        }
        Check.that(!com.hexhaki.piece.gear.RubberJump.ripples(peak, 0.0), "rubberJump: a jump on level ground leaves the ground still");
        Check.that(!com.hexhaki.piece.gear.RubberJump.ripples(69.0, 64.0) && com.hexhaki.piece.gear.RubberJump.ripples(69.1, 64.0),
            "rubberJump: only a fall of more than five blocks ripples the landing");
        Check.that(com.hexhaki.piece.gear.RubberJump.hop(0, 0, 1.5, false) > 0.4, "rubberJump: the take-off's ground springs up under the feet");
        Check.that(com.hexhaki.piece.gear.RubberJump.hop(0.3, 0, 1, true) < 0.05, "rubberJump: the landing feet's own footing stays still");
        Check.that(com.hexhaki.piece.gear.RubberWave.toss(0.01) == 0, "rubberJump: a still ground throws nothing");
        Check.that(com.hexhaki.piece.gear.RubberWave.toss(0.3) > com.hexhaki.piece.gear.RubberWave.toss(0.08)
            && com.hexhaki.piece.gear.RubberWave.toss(0.08) > 0, "rubberJump: a faster crest throws harder");
        // the very waves every client draws throw bodies: a ring's front rising under a body standing in its way
        double rise = com.hexhaki.piece.gear.RubberWave.rise(5, 0, 5, 40, Double.POSITIVE_INFINITY)
            - com.hexhaki.piece.gear.RubberWave.rise(5, 0, 4, 40, Double.POSITIVE_INFINITY);
        Check.that(com.hexhaki.piece.gear.RubberWave.toss(rise) > 0, "rubberJump: Rubber World's first ring throws a body 5 blocks out (" + rise + ")");
        Check.that(com.hexhaki.piece.gear.ToonForce.score("gear5_jump") != null && com.hexhaki.piece.gear.ToonForce.score("gear5_land") != null,
            "rubberJump: the jump and the landing have Toon Force beats");
        // 3.4.9: the giant's ground ripples as a normal body's does, only scaled to its size:
        // a normal body's ripple is exactly as before; the giant's (4x) reaches 4 times as far round, rises about twice as high, lasts twice
        // as long, and is 0 outside its reach and life
        java.util.Random random = new java.util.Random(7);
        for (int i = 0; i < 2000; i++) {
            double r = random.nextDouble() * 7;
            double a = random.nextDouble() * 6.3;
            double t = random.nextDouble() * 20 - 1;
            boolean landing = random.nextBoolean();
            Check.that(com.hexhaki.piece.gear.RubberJump.hop(r, a, t, landing, 1.0) == com.hexhaki.piece.gear.RubberJump.hop(r, a, t, landing),
                "rubberJump: a normal body's ripple is unchanged");
        }
        for (boolean landing : new boolean[] {false, true}) {
            double most = 0;
            double far = 0;
            double life = com.hexhaki.piece.gear.RubberJump.life(4.0);
            double radius = (landing ? com.hexhaki.piece.gear.RubberJump.LAND_RADIUS : com.hexhaki.piece.gear.RubberJump.HOP_RADIUS) * 4;
            for (double t = -1; t <= life + 2; t += 0.5) {
                for (double r = 0; r < radius + 3; r += 0.5) {
                    for (double a = 0; a < 6.3; a += 0.9) {
                        double h = com.hexhaki.piece.gear.RubberJump.hop(r, a, t, landing, 4.0);
                        most = Math.max(most, h);
                        if (h > 0.05) {
                            far = Math.max(far, r);
                        }
                        if (t > life || t < 0 || r > radius) {
                            Check.that(h == 0, "rubberJump: a giant's ripple is still outside its life and reach (" + h + ")");
                        }
                    }
                }
            }
            Check.that(most > 1.6 && most < 4.8, "rubberJump: a giant's ripple rises about twice as high (" + most + ")");
            Check.that(far > radius * 0.6, "rubberJump: a giant's ripple runs out about 4 times as far (" + far + " of " + radius + ")");
        }
        Check.that(com.hexhaki.piece.gear.RubberJump.life(4.0) == 2 * com.hexhaki.piece.gear.RubberJump.LIFE, "rubberJump: a giant's lasts twice as long");
        // 3.4.9: Gear 5's smoke (a photon smoke in place of the white outline): every wisp starts on the
        // body (within its box, a little out), rises, grows, and the giant's are its size; a modest number a tick
        double[] w = new double[com.hexhaki.piece.gear.NikaSmoke.FIELDS];
        for (double scale : new double[] {1.0, 4.0}) {
            for (int i = 0; i < 500; i++) {
                com.hexhaki.piece.gear.NikaSmoke.spawn(scale, random.nextDouble() * 360 - 180, random, w);
                double out = Math.hypot(w[com.hexhaki.piece.gear.NikaSmoke.X], w[com.hexhaki.piece.gear.NikaSmoke.Z]);
                Check.that(out <= 0.5 * scale && w[com.hexhaki.piece.gear.NikaSmoke.Y] >= 0.15 * scale && w[com.hexhaki.piece.gear.NikaSmoke.Y] <= 1.85 * scale,
                    "nikaSmoke: a wisp starts on the body (" + out + ", " + w[com.hexhaki.piece.gear.NikaSmoke.Y] + ")");
                Check.that(w[com.hexhaki.piece.gear.NikaSmoke.VY] > 0, "nikaSmoke: smoke rises");
                Check.that(w[com.hexhaki.piece.gear.NikaSmoke.SIZE1] > w[com.hexhaki.piece.gear.NikaSmoke.SIZE0], "nikaSmoke: a wisp grows");
                Check.that(w[com.hexhaki.piece.gear.NikaSmoke.LIFETIME] >= 10 && w[com.hexhaki.piece.gear.NikaSmoke.LIFETIME] <= 40,
                    "nikaSmoke: a wisp lives under two seconds");
                Check.that(w[com.hexhaki.piece.gear.NikaSmoke.SIZE1] <= 1.5 * scale, "nikaSmoke: a wisp is the body's size at most");
            }
        }
        Check.that(com.hexhaki.piece.gear.NikaSmoke.rate(1.0, 1.0) * (com.hexhaki.piece.gear.NikaSmoke.LIFE + com.hexhaki.piece.gear.NikaSmoke.LIFE_SPREAD) < 120
            && com.hexhaki.piece.gear.NikaSmoke.rate(4.0, 1.0) * (com.hexhaki.piece.gear.NikaSmoke.LIFE + com.hexhaki.piece.gear.NikaSmoke.LIFE_SPREAD) < 200,
            "nikaSmoke: a body keeps at most a couple of hundred wisps alive");
        Check.that(com.hexhaki.piece.gear.NikaSmoke.rate(1.0, 0.0) == 0, "nikaSmoke: none while the transformation's presence is gone");
        Check.that((com.hexhaki.piece.gear.NikaSmoke.FROM >>> 24) < 0xC0, "nikaSmoke: see-through smoke");
    }

    /**
     * 3.3.1: Toon Force (gear/ToonForce): the Nika moves have beats, the transformation and the lance none (kept as they are), the
     * spring rings and settles within bounds, a loop's beats come again, and the body never folds to nothing.
     */
    static void toonForce() {
        for (String clip : new String[] {"gear5_pistol", "gear5_dawn_pistol", "gear5_dawn_pistol_left", "gear5_gatling", "gear5_rocket",
            "gear5_whip", "gear5_dawn_whip", "gear5_giant_grab",
            "gear5_giant_throw", "gear5_gigante_laugh", "gear5_coil_charge", "gear5_coil_release", "gear5_bounce", "gear5_bajrang_slam",
            "gear5_dodge_backflip", "gear5_stance"}) {
            Check.that(com.hexhaki.piece.gear.ToonForce.score(clip) != null, "nika: " + clip + " has Toon Force beats");
            Check.that(new java.io.File("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json").exists(),
                "nika: Toon Force's " + clip + " is a real clip");
        }
        for (String clip : new String[] {"nika_turn", "gear5_lance_charge", "gear5_lance_throw", "pika_beam", "__clear__"}) {
            Check.that(com.hexhaki.piece.gear.ToonForce.score(clip) == null, "nika: no Toon Force on " + clip);
        }
        com.hexhaki.piece.gear.ToonForce.Score rocket = com.hexhaki.piece.gear.ToonForce.score("gear5_rocket");
        double[] spring = new double[2];
        double most = 0;
        double least = 0;
        double played = -1.0E-6;
        for (int t = 1; t < 80; t++) {
            com.hexhaki.piece.gear.ToonForce.step(spring, rocket.kicks(played, t));
            played = t;
            most = Math.max(most, spring[0]);
            least = Math.min(least, spring[0]);
            Check.that(Math.abs(spring[0]) <= com.hexhaki.piece.gear.ToonForce.MOST, "nika: Toon Force within its most");
        }
        Check.that(most > 0.3 && least < -0.5, "nika: the rocket squashes and stretches (" + least + " to " + most + ")");
        Check.that(com.hexhaki.piece.gear.ToonForce.still(spring), "nika: the spring settles after the move (" + spring[0] + ")");
        com.hexhaki.piece.gear.ToonForce.Score gatling = com.hexhaki.piece.gear.ToonForce.score("gear5_gatling");
        Check.that(Math.abs(gatling.kicks(12, 16.5) - gatling.kicks(3, 7.5)) < 1e-9 && gatling.kicks(20, 40) != 0,
            "nika: the Gatling's beats come again as it loops");
        Check.that(Math.abs(Math.abs(gatling.kicks(11.9, 12.1)) - 0.28) < 1e-9, "nika: one beat on the loop's end, not two");
        Check.that(com.hexhaki.piece.gear.ToonForce.tall(com.hexhaki.piece.gear.ToonForce.MOST) > 0.5
            && com.hexhaki.piece.gear.ToonForce.wide(-com.hexhaki.piece.gear.ToonForce.MOST) > 0.6, "nika: the body never folds to nothing");
    }

    /**
     * 3.3.0: Rubber World's ground (gear/RubberWave): only ever up and never past its most, nothing outside the field or before the
     * release, the rings going outward, the ground under the user's feet left still at the release, waves rolling while it lasts and
     * settled once it has ended.
     */
    static void rubberWorld() {
        double inf = Double.POSITIVE_INFINITY;
        double radius = 40;
        for (double t = -2; t < 140; t += 1.5) {
            for (double r = 0; r < 46; r += 0.7) {
                for (double a = -3; a < 3.2; a += 1.1) {
                    double h = com.hexhaki.piece.gear.RubberWave.rise(r, a, t, radius, inf);
                    Check.that(h >= 0 && h <= com.hexhaki.piece.gear.RubberWave.MOST, "nika: Rubber World's ground within 0 and its most (" + h + ")");
                    if (r > radius || t < 0) {
                        Check.that(h == 0, "nika: no rubber ground outside the field or before the release");
                    }
                }
            }
        }
        Check.that(com.hexhaki.piece.gear.RubberWave.rise(0.3, 0, 0.5, radius, inf) < 0.05, "nika: the user's own footing still at the release");
        double before = crest(6);
        double after = crest(14);
        Check.that(after > before + 1.5 && after < before + 3.5, "nika: Rubber World's first ring goes outward, slowly (3.3.3: " + before
            + " to " + after + ")");
        // 3.3.3: waves of different sizes, some much bigger than others, and slower: the waves differ, a few much bigger
        double low = 9;
        double high = 0;
        for (int i = 0; i < 12; i++) {
            low = Math.min(low, com.hexhaki.piece.gear.RubberWave.waveHeight(i));
            high = Math.max(high, com.hexhaki.piece.gear.RubberWave.waveHeight(i));
        }
        Check.that(high > 2.5 * low && high > 1.2, "nika: Rubber World's waves of different sizes, some much bigger (" + low + " to " + high + ")");
        // 3.3.8: Rubber World's ripples lift about twice as high: twice 3.3.3's 0.35 to 1.9
        Check.that(com.hexhaki.piece.gear.RubberWave.WAVE_HIGH > 3.5 && com.hexhaki.piece.gear.RubberWave.WAVE_LOW > 0.6
            && com.hexhaki.piece.gear.RubberWave.MOST >= com.hexhaki.piece.gear.RubberWave.WAVE_HIGH,
            "nika: Rubber World's waves twice as high as 3.3.3's, and room for the biggest");
        Check.that(com.hexhaki.piece.gear.RubberWave.SPEED_HIGH <= 0.2, "nika: Rubber World's waves roll slowly");
        double most = 0;
        for (double r = 10; r < 30; r += 0.25) {
            most = Math.max(most, com.hexhaki.piece.gear.RubberWave.rise(r, 0.4, 80, radius, inf));
        }
        Check.that(most > 0.3, "nika: the ground still rolling in waves while the field lasts (" + most + ")");
        double settled = 0;
        for (double r = 0; r < radius; r += 0.25) {
            settled = Math.max(settled, com.hexhaki.piece.gear.RubberWave.rise(r, 0.4, 100 + com.hexhaki.piece.gear.RubberWave.FADE + 0.01, radius, 100));
        }
        Check.that(settled == 0, "nika: the ground settled once the field has ended");
        Check.that(com.hexhaki.piece.client.gear.RubberWorldDraw.MOST_DRAWN <= 520, "nika: Rubber World draws at most 520 blocks a frame");
    }

    /** Where the release's first ring is highest along one way at {@code t}. */
    static double crest(double t) {
        double best = 0;
        double at = 0;
        for (double r = 0; r < 30; r += 0.1) {
            double h = com.hexhaki.piece.gear.RubberWave.rise(r, 0, t, 40, Double.POSITIVE_INFINITY);
            if (h > best) {
                best = h;
                at = r;
            }
        }
        return at;
    }

    /**
     * 3.2.9: Star Gun's struck body as rubber (gear/NikaBend): from rest and back to rest, never a jump between frames, stretched further
     * than the original's 2.35 at full strength, past its own shape into a squash after the let go, alive through the hold.
     */
    static void starRubber() {
        double[] a = new double[5];
        double[] b = new double[5];
        double hold = 26;
        double release = 17;
        double end = com.hexhaki.piece.gear.NikaBend.length(hold, release);
        com.hexhaki.piece.gear.NikaBend.shape(0, hold, release, 1, a);
        Check.that(Math.abs(a[0] - 1) + Math.abs(a[1] - 1) + Math.abs(a[2] - 1) + Math.abs(a[3]) + Math.abs(a[4]) < 1e-9, "nika: Star Gun's body starts at rest");
        Check.that(!com.hexhaki.piece.gear.NikaBend.shape(end + 0.01, hold, release, 1, a), "nika: Star Gun's bend ends");
        com.hexhaki.piece.gear.NikaBend.shape(end - 0.01, hold, release, 1, a);
        Check.that(Math.abs(a[2] - 1) < 0.02 && Math.abs(a[3]) < 0.02, "nika: Star Gun's body back at rest by the end (" + a[2] + ", " + a[3] + ")");
        double longest = 0;
        double shortest = 9;
        double leanMin = 9;
        double leanMax = -9;
        double holdMin = 9;
        double holdMax = 0;
        for (double t = 0; t < end; t += 0.05) {
            com.hexhaki.piece.gear.NikaBend.shape(t, hold, release, 1, a);
            com.hexhaki.piece.gear.NikaBend.shape(t + 0.05, hold, release, 1, b);
            double jump = Math.max(Math.abs(a[2] - b[2]), Math.max(Math.abs(a[3] - b[3]), Math.abs(a[4] - b[4])));
            Check.that(jump < (t < com.hexhaki.piece.gear.NikaBend.RAMP ? 0.2 : 0.06), "nika: Star Gun's body never jumps (" + t + ": " + jump + ")");
            Check.that(a[0] > 0.3 && a[0] < 2 && a[1] > 0.5 && a[1] < 1.6 && a[2] >= 0.42, "nika: Star Gun's body within bounds at " + t);
            longest = Math.max(longest, a[2]);
            if (t > com.hexhaki.piece.gear.NikaBend.RAMP + hold) {
                shortest = Math.min(shortest, a[2]);
            }
            if (t > com.hexhaki.piece.gear.NikaBend.RAMP + 8 && t < com.hexhaki.piece.gear.NikaBend.RAMP + hold) {
                holdMin = Math.min(holdMin, a[2]);
                holdMax = Math.max(holdMax, a[2]);
            }
            leanMin = Math.min(leanMin, a[3]);
            leanMax = Math.max(leanMax, a[3]);
        }
        Check.that(longest > 2.6, "nika: Star Gun stretches the body further than the original's 2.35 (" + longest + ")");
        Check.that(shortest < 0.7, "nika: let go, it springs back past its shape into a squash (" + shortest + ")");
        Check.that(holdMax - holdMin > 0.2, "nika: still quivering late in the hold (" + holdMin + " to " + holdMax + ")");
        Check.that(leanMin < -0.15 && leanMax > 0.6, "nika: the top left behind by the smack, then whipping forward (" + leanMin + ", " + leanMax + ")");
        com.hexhaki.piece.gear.NikaBend.shape(com.hexhaki.piece.gear.NikaBend.RAMP + 10, hold, release, 0.4, a);
        com.hexhaki.piece.gear.NikaBend.shape(com.hexhaki.piece.gear.NikaBend.RAMP + 10, hold, release, 1, b);
        Check.that(a[2] < b[2], "nika: a weaker blow (knockback resistance) stretches less");
    }

    /**
     * 3.2.8: the Giant's hold (gear/NikaHold): the fist is the middle of the right arm's box 8 pixels down it, the arm held straight out,
     * the model placed as PlayerRenderer places it (worked out here the long way, box corner by corner), for any turn and size; the
     * body flies in from where it stood, all the way by the clip's reach.
     */
    static void giantHold() {
        double[] fist = new double[3];
        for (double yaw : new double[] {0, 37, 90, -150, 270}) {
            for (double scale : new double[] {1, 2.5, 4}) {
                com.hexhaki.piece.gear.NikaHold.fist(3, 64, -7, yaw, scale, scale, fist);
                // the arm's box (pixels from its pivot -5, 2, 0): x -3 to 1, y -2 to 10, z -2 to 2; its middle line x -1, z 0
                double[] arm = model(-5 - 1, 2 + 8, 0, yaw, scale);
                double[] armRot = new double[3];
                // pitched -90: the pivot's (0, 8, 0) goes to (0, 0, -8)
                armRot[0] = -5 - 1;
                armRot[1] = 2;
                armRot[2] = -8;
                double[] out = model(armRot[0], armRot[1], armRot[2], yaw, scale);
                double gap = Math.abs(out[0] + 3 - fist[0]) + Math.abs(out[1] + 64 - fist[1]) + Math.abs(out[2] - 7 - fist[2]);
                Check.that(gap < 1e-9, "nika: the Giant's fist (" + yaw + ", x" + scale + ") is the arm's, held out (" + gap + ")");
                Check.that(Math.abs(arm[1] - out[1]) > 0.1 * scale, "nika: the arm held out raises the fist");
                // the fist to the body's right and in front of it
                double r = Math.toRadians(yaw);
                double ahead = -(fist[0] - 3) * Math.sin(r) + (fist[2] + 7) * Math.cos(r);
                double right = -(fist[0] - 3) * Math.cos(r) - (fist[2] + 7) * Math.sin(r);
                Check.that(ahead > 0.4 * scale && right > 0.3 * scale, "nika: the fist ahead and to the right (" + ahead + ", " + right + ")");
            }
        }
        Check.that(com.hexhaki.piece.gear.NikaHold.reach(0) == 0 && com.hexhaki.piece.gear.NikaHold.reach(com.hexhaki.piece.gear.NikaHold.REACH_FROM) == 0,
            "nika: a grabbed body waits for the arm");
        Check.that(com.hexhaki.piece.gear.NikaHold.reach(com.hexhaki.piece.gear.NikaHold.REACH) == 1
            && com.hexhaki.piece.gear.NikaHold.reach(1000) == 1, "nika: in the fist by the reach");
        for (double t = 0; t < 12; t += 0.25) {
            Check.that(com.hexhaki.piece.gear.NikaHold.reach(t + 0.25) >= com.hexhaki.piece.gear.NikaHold.reach(t), "nika: the fly-in never goes back");
        }
        // the grab: the hand reaches about 9 blocks from the giant's eye (the original's 24), in a cone about the look, and the body is
        // carried in smoothly (no jolt where it is lifted or where it lands in the fist) over the arm's own reach
        double reach = com.hexhaki.piece.server.GiantHold.REACH * com.hexhaki.piece.server.GiantHold.SCALE;
        Check.that(reach >= 7 && reach <= 10, "nika: the giant's hand reaches " + reach + " blocks, not the original's 24");
        Check.that(com.hexhaki.piece.server.GiantHold.CONE >= 0.6, "nika: the giant takes what it looks at, not bodies far off its look");
        Check.that(com.hexhaki.piece.gear.NikaHold.REACH - com.hexhaki.piece.gear.NikaHold.REACH_FROM >= 10, "nika: the carry takes its time");
        double step = 0.0;
        for (double t = 0; t < 20; t += 0.5) {
            step = Math.max(step, com.hexhaki.piece.gear.NikaHold.reach(t + 0.5) - com.hexhaki.piece.gear.NikaHold.reach(t));
        }
        Check.that(step < 0.12, "nika: the carry has no jump in it (" + step + " a half tick at most)");
        Check.that(com.hexhaki.piece.gear.NikaHold.reach(com.hexhaki.piece.gear.NikaHold.REACH_FROM + 0.5) < 0.01
            && com.hexhaki.piece.gear.NikaHold.reach(com.hexhaki.piece.gear.NikaHold.REACH - 0.5) > 0.99, "nika: the carry eases out and in");
        try {
            String grab = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/gear5_giant_grab.json"));
            for (String part : new String[] {"leftArm", "head", "body", "torso", "rightLeg", "leftLeg"}) {
                Check.that(!grab.contains("\"" + part + "\""), "nika: the grab keys only the holding arm (not " + part + ")");
            }
            java.util.regex.Matcher pitch = java.util.regex.Pattern.compile(
                "\"tick\":\\s*(\\d+),\\s*\"easing\":\\s*\"\\w+\",\\s*\"rightArm\":\\s*\\{\\s*\"pitch\":\\s*(-?[\\d.]+)").matcher(grab);
            int settled = -1;
            while (pitch.find()) {
                if (Double.parseDouble(pitch.group(2)) == -90.0 && settled < 0) {
                    settled = Integer.parseInt(pitch.group(1));
                }
            }
            java.util.regex.Matcher back = java.util.regex.Pattern.compile("\"returnTick\":\\s*(\\d+)").matcher(grab);
            int returnTick = back.find() ? Integer.parseInt(back.group(1)) : -1;
            Check.that(settled == com.hexhaki.piece.gear.NikaHold.REACH && returnTick == settled,
                "nika: the arm settles straight out (" + settled + ") as the body arrives in the fist, and holds there");
            String patch = java.nio.file.Files.readString(java.nio.file.Path.of("patch/PiecePatch.java"));
            Check.that(patch.contains("new FieldInsnNode(GETSTATIC, GIANT_HOLD, d == 6.0 ? \"REACH\" : \"CONE\", \"D\")"),
                "nika: the giant's grab asks GiantHold for its reach and cone");
            String camera = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/gear/GiantCamera.java"));
            String dragon = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/dragon/DragonCamera.java"));
            Check.that(camera.contains("DragonCamera.shoulder(entity, high, look, BACK * scale, front)")
                && dragon.contains("com.hexhaki.piece.client.gear.GiantCamera.aim(self, partial)"),
                "nika: the giant has the shoulder camera, turned onto where it aims");
            String jump = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/NikaJump.java"));
            Check.that(jump.contains("        if (giant(player)) {\n            return;\n        }\n        PieceNetwork.around(player, new S2CUoFx(LAND"),
                "nika: the giant's jumps and landings never turn the ground to rubber");
            Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/gear/NikaJumpClient.java"))
                .contains("GearClientState.gearFive && !NikaKeys.giant()"), "nika: nor on the giant's own screen");
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
        Check.that(com.hexhaki.piece.server.GiantHold.HOLD >= 160 && com.hexhaki.piece.server.GiantHold.LET_GO < 180,
            "nika: the hold's kinds are the Nika fruit's (160 to 179, UoFx sends them to NikaHoldClient)");
    }

    /** A model point (pixels) to the world, relative to the feet: PlayerRenderer's 1.501 lift, 0.9375, flip, turn; then the giant's size. */
    static double[] model(double px, double py, double pz, double yaw, double scale) {
        double mx = px / 16.0;
        double my = py / 16.0 - 1.501;
        double mz = pz / 16.0;
        double fx = -0.9375 * mx;
        double fy = -0.9375 * my;
        double fz = 0.9375 * mz;
        double r = Math.toRadians(180 - yaw);
        return new double[] {scale * (fx * Math.cos(r) + fz * Math.sin(r)), scale * fy, scale * (-fx * Math.sin(r) + fz * Math.cos(r))};
    }

    /** Whether {@code clip} keys {@code part}'s pitch at {@code tick} to {@code value} (whatever the indentation). */
    static boolean keyed(String clip, int tick, String part, String value) {
        return java.util.regex.Pattern.compile("\"tick\":\\s*" + tick + ",\\s*\"easing\":\\s*\"inoutsine\",\\s*\"" + part
            + "\":\\s*\\{\\s*\"pitch\":\\s*" + java.util.regex.Pattern.quote(value) + "\\s*\\}").matcher(clip).find();
    }

    /** A number as the clip writer (Python's json) writes it: 70.0, -12.0. */
    static String fmt(double v) {
        return String.valueOf(Math.round(v * 1000.0) / 1000.0);
    }

    /**
     * 5.0.7 (the rework of the common and uncommon Devil Fruits: none of them reaches the rare tier, they use Z, X, C and V, and their
     * sounds are the game's own): the Kiro Kiro, Sube Sube, Bane Bane and Bomu Bomu no Mi: their ranks, keys, passives
     * and sounds.
     */
    /**
     * 5.9.3: the lesser fruits' 3D bursts (lesser/LesserBursts): every style lasts a while, draws something through its life and
     * nothing after it, every corner a real number near where it burst; every lesser fruit sends them, the client keeps them, and a
     * Bomu blast is one burst with the Conqueror's lightning thrown out of it.
     */
    static void bursts() throws Exception {
        double[] box = new double[2];
        int[] quads = new int[1];
        com.hexhaki.piece.dragon.FireMesh.Sink count = (xyz, argb) -> {
            quads[0]++;
            for (int k = 0; k < 12; k++) {
                if (!Double.isFinite(xyz[k])) {
                    box[0] = Double.NaN;
                }
            }
            for (int k = 0; k < 4; k++) {
                double d = Math.sqrt(xyz[k * 3] * xyz[k * 3] + xyz[k * 3 + 1] * xyz[k * 3 + 1] + xyz[k * 3 + 2] * xyz[k * 3 + 2]);
                box[1] = Math.max(box[1], d);
            }
        };
        int styles = 0;
        for (int style = com.hexhaki.piece.lesser.LesserBursts.KIRO_LIGHT; style <= com.hexhaki.piece.lesser.LesserBursts.UPROOT; style++) {
            if (style == com.hexhaki.piece.lesser.LesserBursts.SHARI_TRAIL) {
                continue; // nothing of its own: the client leaves dust behind the wheels
            }
            double size = style == com.hexhaki.piece.lesser.LesserBursts.KIRO_CRUSH ? com.hexhaki.piece.server.KiroKit.PRESS_RADIUS
                : style == com.hexhaki.piece.lesser.LesserBursts.BOMU_BLAST ? com.hexhaki.piece.server.BomuKit.DETONATION_POWER : 1.0;
            int life = style == com.hexhaki.piece.lesser.LesserBursts.BOMU_BOMB ? 61 : style == com.hexhaki.piece.lesser.LesserBursts.SUBE_SLIDE
                ? 28 : com.hexhaki.piece.lesser.LesserBursts.life(style, size);
            Check.that(life >= 8 && life <= 70, "bursts: style " + style + " lasts a while (" + life + " ticks)");
            int drawn = 0;
            box[0] = 0.0;
            box[1] = 0.0;
            for (double age = 0.5; age < life; age += 1.5) {
                quads[0] = 0;
                // 6 ahead of the eye on the ground; its slider 4 along its way
                com.hexhaki.piece.lesser.LesserBursts.draw(count, style, 0.0, -1.6, 6.0, 0.0, 0.12, 0.99, size, 0xC9D3DD, age, life, 0.0, -1.6, 10.0,
                    11);
                drawn += quads[0] > 0 ? 1 : 0;
            }
            Check.that(drawn >= 3, "bursts: style " + style + " drawn through its life (" + drawn + " frames)");
            Check.that(!Double.isNaN(box[0]), "bursts: style " + style + " every corner a real number");
            // (a bomb flies its whole arc: a block a tick for 60 ticks here, falling as it goes)
            double reach = style == com.hexhaki.piece.lesser.LesserBursts.BOMU_BOMB ? 6.0 + 120.0 : 6.0 + 16.0;
            Check.that(box[1] < reach, "bursts: style " + style + " near where it burst (" + box[1] + ")");
            quads[0] = 0;
            com.hexhaki.piece.lesser.LesserBursts.draw(count, style, 0.0, -1.6, 6.0, 0.0, 0.0, 1.0, size, 0, life + 1.0, life, 0.0, -1.6, 6.0, 11);
            Check.that(quads[0] == 0, "bursts: style " + style + " gone after its life");
            styles++;
        }
        Check.that(styles == 18, "bursts: every style looked at (" + styles + ")");
        // the bomb flies as server/BomuKit throws it
        double[] p = {0, 0, 0};
        double[] v = {0.3, 0.4, 1.2};
        for (int t = 1; t <= 30; t++) {
            p[0] += v[0];
            p[1] += v[1];
            p[2] += v[2];
            v[1] -= com.hexhaki.piece.lesser.LesserBursts.BOMB_FALL;
            double[] q = com.hexhaki.piece.lesser.LesserBursts.bombAt(0, 0, 0, 0.3, 0.4, 1.2, t);
            Check.near(q[1], p[1], 1e-9, "bursts: the bomb drawn where the server has it, tick " + t);
            Check.near(q[2], p[2], 1e-9, "bursts: the bomb drawn where the server has it, tick " + t);
        }
        Check.near(com.hexhaki.piece.lesser.LesserBursts.BOMB_FALL, com.hexhaki.piece.server.BomuKit.SHOT_FALL, 1e-12,
            "bursts: the bomb falls as the server's");
        for (String kit : new String[] {"BaneKit", "BomuKit", "FukuKit", "KiroKit", "KukuKit", "ShariKit", "SubeKit"}) {
            String source = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/" + kit + ".java"));
            Check.that(source.contains("LesserBursts.") && (source.contains("Lesser.burst(") || source.contains("Lesser.blast(")),
                "bursts: " + kit + "'s moves send their bursts");
        }
        String lesser = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/Lesser.java"));
        int blast = lesser.indexOf("static void blast(");
        String body = lesser.substring(blast, lesser.indexOf("\n    }", blast));
        Check.that(body.contains("LesserBursts.BOMU_BLAST") && body.contains("ConquerorAura.exploded("),
            "bursts: a Bomu blast drawn, its lightning thrown out of the explosion");
        String fx = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/lesser/LesserFx.java"));
        Check.that(fx.contains("case LesserBursts.KIND -> burst(") && fx.contains("LesserBursts.draw("), "bursts: kept and drawn on every client");
        Check.that(fx.contains("CLIP.of(b.style)") && fx.contains("new LesserBursts.EyeClip(SINK)"),
            "bursts: the user's own bursts in first person drawn through the eye clip");
        eyeClip();
    }

    /**
     * 5.9.3: the user's own bursts from their own eye (lesser/LesserBursts.EyeClip): nothing within the clip's reach, every corner
     * thinned toward the eye and whole past the band, and a blast round the body still shows its fire (rolling out along the ground).
     */
    static void eyeClip() {
        java.util.List<int[]> got = new java.util.ArrayList<>();
        java.util.List<double[]> at = new java.util.ArrayList<>();
        com.hexhaki.piece.dragon.FireMesh.Sink keep = (xyz, argb) -> {
            got.add(argb.clone());
            at.add(xyz.clone());
        };
        com.hexhaki.piece.lesser.LesserBursts.EyeClip clip = new com.hexhaki.piece.lesser.LesserBursts.EyeClip(keep);
        double near = com.hexhaki.piece.lesser.LesserBursts.EyeClip.NEAR;
        double band = com.hexhaki.piece.lesser.LesserBursts.EyeClip.BAND;
        int white = 0xFFFFFFFF;
        // a small quad at a distance d straight ahead
        for (double d = 0.1; d < 3.0; d += 0.05) {
            got.clear();
            clip.of(com.hexhaki.piece.lesser.LesserBursts.KIRO_LIGHT).quad(new double[] {-0.01, -0.01, d, 0.01, -0.01, d, 0.01, 0.01, d, -0.01, 0.01, d},
                new int[] {white, white, white, white});
            if (d < near - 0.01) {
                Check.that(got.isEmpty(), "eye clip: nothing drawn " + d + " from the eye");
            } else if (d > near + band + 0.01) {
                Check.that(got.size() == 1 && (got.get(0)[0] >>> 24) == 255, "eye clip: whole " + d + " from the eye");
            } else if (!got.isEmpty()) {
                int a = got.get(0)[0] >>> 24;
                Check.that(a <= 255 && (got.get(0)[0] & 0xFFFFFF) == 0xFFFFFF, "eye clip: only thinned, never recoloured, " + d + " from the eye");
            }
        }
        double last = -1.0;
        for (double d = near; d <= near + band; d += 0.02) {
            double k = com.hexhaki.piece.lesser.LesserBursts.EyeClip.keep(d, near);
            Check.that(k >= last - 1e-12 && k >= 0.0 && k <= 1.0, "eye clip: thinner the nearer to the eye (" + d + ")");
            last = k;
        }
        Check.near(com.hexhaki.piece.lesser.LesserBursts.EyeClip.keep(near, near), 0.0, 1e-12, "eye clip: nothing at its edge");
        Check.near(com.hexhaki.piece.lesser.LesserBursts.EyeClip.keep(near + band, near), 1.0, 1e-12, "eye clip: whole past its band");
        Check.near(clip.of(com.hexhaki.piece.lesser.LesserBursts.SUBE_SHEEN).near, com.hexhaki.piece.lesser.LesserBursts.EyeClip.WRAPPED, 1e-12,
            "eye clip: wider round what wraps the body");
        Check.near(clip.of(com.hexhaki.piece.lesser.LesserBursts.BOMU_BLAST).near, near, 1e-12, "eye clip: a blast clipped at NEAR");
        // every style from the user's own eye: no corner of a drawn quad within the clip, every alpha a real byte
        for (int style = com.hexhaki.piece.lesser.LesserBursts.KIRO_LIGHT; style <= com.hexhaki.piece.lesser.LesserBursts.UPROOT; style++) {
            double size = style == com.hexhaki.piece.lesser.LesserBursts.KIRO_CRUSH ? com.hexhaki.piece.server.KiroKit.PRESS_RADIUS
                : style == com.hexhaki.piece.lesser.LesserBursts.BOMU_BLAST ? com.hexhaki.piece.server.BomuKit.DETONATION_POWER : 1.0;
            int life = style == com.hexhaki.piece.lesser.LesserBursts.BOMU_BOMB ? 61 : style == com.hexhaki.piece.lesser.LesserBursts.SUBE_SLIDE
                ? 28 : com.hexhaki.piece.lesser.LesserBursts.life(style, size);
            clip.of(style);
            for (double age = 0.5; age < life; age += 2.0) {
                got.clear();
                at.clear();
                // at the user's feet, the eye 1.62 over them
                com.hexhaki.piece.lesser.LesserBursts.draw(clip, style, 0.0, -1.62, 0.0, 0.0, 0.12, 0.99, size, 0xC9D3DD, age, life, 0.0, -1.62, 0.0,
                    5);
                for (double[] q : at) {
                    for (double c : q) {
                        Check.that(Double.isFinite(c), "eye clip: style " + style + " every corner a real number");
                    }
                    double mx = (q[0] + q[3] + q[6] + q[9]) * 0.25;
                    double my = (q[1] + q[4] + q[7] + q[10]) * 0.25;
                    double mz = (q[2] + q[5] + q[8] + q[11]) * 0.25;
                    Check.that(Math.sqrt(mx * mx + my * my + mz * mz) >= clip.near - 1e-9, "eye clip: style " + style + " nothing on the eye");
                }
            }
        }
        // a glance straight up (a blow from under the user) still has a side to slide off along
        at.clear();
        com.hexhaki.piece.lesser.LesserBursts.draw(keep, com.hexhaki.piece.lesser.LesserBursts.SUBE_GLANCE, 0.0, 0.0, 3.0, 0.0, 1.0, 0.0, 1.0, 0, 3.0,
            10, 0.0, 0.0, 3.0, 5);
        Check.that(!at.isEmpty() && at.stream().allMatch(q -> java.util.Arrays.stream(q).allMatch(Double::isFinite)),
            "eye clip: a glance straight up drawn with real corners");
        // Bomu's Detonation round the body: from outside a fireball, from the user's own eye a ring of fire along the ground
        int[] fire = new int[2];
        com.hexhaki.piece.dragon.FireMesh.Sink hot = (xyz, argb) -> {
            for (int c : argb) {
                int r = (c >>> 16) & 255;
                int g = (c >>> 8) & 255;
                int b = c & 255;
                if ((c >>> 24) > 20 && r > 180 && b < 120 && r > g) {
                    fire[0]++;
                    double my = (xyz[1] + xyz[4] + xyz[7] + xyz[10]) * 0.25;
                    fire[1] += my < -0.6 ? 1 : 0;
                    return;
                }
            }
        };
        com.hexhaki.piece.lesser.LesserBursts.EyeClip own = new com.hexhaki.piece.lesser.LesserBursts.EyeClip(hot)
            .of(com.hexhaki.piece.lesser.LesserBursts.BOMU_BLAST);
        double power = com.hexhaki.piece.server.BomuKit.DETONATION_POWER;
        int blastLife = com.hexhaki.piece.lesser.LesserBursts.life(com.hexhaki.piece.lesser.LesserBursts.BOMU_BLAST, power);
        for (double age = 2.0; age <= 10.0; age += 2.0) {
            fire[0] = 0;
            fire[1] = 0;
            com.hexhaki.piece.lesser.LesserBursts.draw(own, com.hexhaki.piece.lesser.LesserBursts.BOMU_BLAST, 0.0, 0.9 - 1.62, 0.0, 0.0, 1.0, 0.0,
                power, 0, age, blastLife, 0.0, -1.62, 0.0, 9);
            Check.that(fire[0] > 40 && fire[1] > fire[0] / 3, "eye clip: the user's own Detonation shows its fire round their feet at " + age
                + " (" + fire[0] + " quads, " + fire[1] + " low)");
        }
    }

    /**
     * 5.9.3: the Kuku Kuku no Mi's dishes (lesser/KukuMenu): always random, Minecraft's own and HexPiece's Sea Living dishes at even odds, a feast
     * always with both kitchens on it; only ready food (nothing poisonous, nothing raw, no golden apple, no devil fruit).
     */
    static void kukuMenu() throws Exception {
        java.util.Set<String> never = java.util.Set.of("minecraft:golden_apple", "minecraft:enchanted_golden_apple", "minecraft:chorus_fruit",
            "minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:poisonous_potato", "minecraft:pufferfish", "minecraft:suspicious_stew",
            "minecraft:beef", "minecraft:porkchop", "minecraft:chicken", "minecraft:mutton", "minecraft:rabbit", "minecraft:cod",
            "minecraft:salmon", "minecraft:tropical_fish");
        for (String id : com.hexhaki.piece.lesser.KukuMenu.MINECRAFT) {
            Check.that(id.startsWith("minecraft:") && !never.contains(id), "kuku: " + id + " a ready Minecraft food");
        }
        java.util.List<String> ours = com.hexhaki.piece.lesser.KukuMenu.ours();
        Check.that(ours.size() > 100, "kuku: HexPiece's own dishes on the menu (" + ours.size() + ")");
        for (String id : ours) {
            com.hexhaki.piece.cooking.Seafood.Food f = com.hexhaki.piece.cooking.Seafood.of(id);
            Check.that(id.startsWith("hexhaki:sl_") && f != null && f.dish(), "kuku: " + id + " one of HexPiece's ready Sea Living dishes");
        }
        java.util.Random random = new java.util.Random(593);
        int minecraft = 0;
        java.util.Set<String> seen = new java.util.HashSet<>();
        int rolls = 4000;
        for (int i = 0; i < rolls; i++) {
            String dish = com.hexhaki.piece.lesser.KukuMenu.pick(random);
            minecraft += dish.startsWith("minecraft:") ? 1 : 0;
            seen.add(dish);
        }
        Check.that(minecraft > rolls * 0.42 && minecraft < rolls * 0.58, "kuku: both kitchens at even odds (" + minecraft + " of " + rolls + ")");
        Check.that(seen.containsAll(com.hexhaki.piece.lesser.KukuMenu.MINECRAFT), "kuku: every Minecraft dish turns up");
        Check.that(seen.size() > com.hexhaki.piece.lesser.KukuMenu.MINECRAFT.size() + ours.size() / 2, "kuku: random, not a few dishes again and again");
        for (int i = 0; i < 500; i++) {
            java.util.List<String> feast = com.hexhaki.piece.lesser.KukuMenu.spread(random, com.hexhaki.piece.server.KukuKit.FEAST_DISHES);
            boolean mc = feast.stream().anyMatch(d -> d.startsWith("minecraft:"));
            boolean hp = feast.stream().anyMatch(d -> d.startsWith("hexhaki:"));
            Check.that(feast.size() == com.hexhaki.piece.server.KukuKit.FEAST_DISHES && mc && hp, "kuku: a feast with both kitchens on it");
        }
        String kit = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/KukuKit.java"));
        Check.that(kit.contains("KukuMenu.pick(") && kit.contains("KukuMenu.spread("), "kuku: conversion and feast cook from the random menu");
    }

    static void lesser(String lang) throws Exception {
        com.hexhaki.fruit.Fruit kiro = com.hexhaki.fruit.Fruit.KIRO;
        com.hexhaki.fruit.Fruit sube = com.hexhaki.fruit.Fruit.SUBE;
        com.hexhaki.fruit.Fruit bane = com.hexhaki.fruit.Fruit.BANE;
        com.hexhaki.fruit.Fruit bomu = com.hexhaki.fruit.Fruit.BOMU;
        Check.that(com.hexhaki.piece.FruitRanks.of(kiro) == com.hexhaki.piece.FruitRanks.Rank.COMMON
            && com.hexhaki.piece.FruitRanks.of(sube) == com.hexhaki.piece.FruitRanks.Rank.COMMON
            && com.hexhaki.piece.FruitRanks.of(bane) == com.hexhaki.piece.FruitRanks.Rank.UNCOMMON
            && com.hexhaki.piece.FruitRanks.of(bomu) == com.hexhaki.piece.FruitRanks.Rank.UNCOMMON, "lesser: Kiro and Sube Common, Bane and Bomu Uncommon");
        // 5.0.8: the Shari Shari, Beri Beri and Kuku Kuku no Mi, Common all
        for (com.hexhaki.fruit.Fruit f : new com.hexhaki.fruit.Fruit[] {com.hexhaki.fruit.Fruit.SHARI, com.hexhaki.fruit.Fruit.BERI,
            com.hexhaki.fruit.Fruit.KUKU, com.hexhaki.fruit.Fruit.FUKU}) {
            Check.that(com.hexhaki.piece.FruitRanks.of(f) == com.hexhaki.piece.FruitRanks.Rank.COMMON, "lesser: " + f + " Common");
        }
        Check.near(com.hexhaki.piece.server.Lesser.kept(com.hexhaki.fruit.Fruit.BERI, "mob", true, false, false, false, false, false, false),
            0.75, 1e-9, "Beri: a blunt blow sinks in");
        Check.near(com.hexhaki.piece.server.Lesser.kept(com.hexhaki.fruit.Fruit.BERI, "player", true, false, false, false, false, false, true),
            0.4, 1e-9, "Beri: apart, blunt blows do little");
        Check.near(com.hexhaki.piece.server.Lesser.kept(com.hexhaki.fruit.Fruit.BERI, "player", true, false, false, false, false, true, true),
            1.0, 1e-9, "Beri: a blade cuts the spheres");
        Check.near(com.hexhaki.piece.server.Lesser.kept(com.hexhaki.fruit.Fruit.BERI, "player", true, true, false, false, false, false, true),
            1.0, 1e-9, "Beri: Haki is not fooled");
        Check.that(com.hexhaki.piece.server.ShariKit.WHEELS >= 480 && com.hexhaki.piece.server.ShariKit.WHEELS < 500
            && com.hexhaki.piece.server.BeriKit.SPLIT_FX >= 480 && com.hexhaki.piece.server.BeriKit.BOUNCED < 500,
            "lesser: their drawings in the kinds the client hands to LesserFx (480 to 499)");
        String[][] keys = {
            keys(com.hexhaki.piece.server.ShariKit.MOVES), {"[Z]", "[X]", "[C]"},
            keys(com.hexhaki.piece.server.BeriKit.MOVES), {"passive", "[Z]", "[X]", "[C]"},
            keys(com.hexhaki.piece.server.KukuKit.MOVES), {"[Z]", "[X]", "[C]"},
            keys(com.hexhaki.piece.server.FukuKit.MOVES), {"[Z]", "[X]", "[C]"},
            keys(com.hexhaki.piece.server.KiroKit.MOVES), {"passive", "[Z]", "[X]", "[C]"},
            keys(com.hexhaki.piece.server.SubeKit.MOVES), {"passive", "[Z]", "[X]", "[C]"},
            keys(com.hexhaki.piece.server.BaneKit.MOVES), {"passive", "[Z]", "[X]", "[C]", "[V]"},
            keys(com.hexhaki.piece.server.BomuKit.MOVES), {"passive", "[Z]", "[X]", "[C]", "[V]"},
        };
        for (int i = 0; i < keys.length; i += 2) {
            Check.that(java.util.Arrays.equals(keys[i], keys[i + 1]), "lesser: keys as the rework file has them " + java.util.Arrays.toString(keys[i]));
        }
        java.util.function.Function<Object[], Double> kept = a -> com.hexhaki.piece.server.Lesser.kept((com.hexhaki.fruit.Fruit) a[0],
            (String) a[1], (Boolean) a[2], (Boolean) a[3], (Boolean) a[4], (Boolean) a[5], (Boolean) a[6]);
        Check.near(kept.apply(new Object[] {kiro, "fall", false, false, false, false, false}), 0.4, 1e-9, "Kiro: falls hurt less");
        Check.near(kept.apply(new Object[] {bane, "fall", false, false, false, false, false}), 0.4, 1e-9, "Bane: falls hurt less");
        Check.near(kept.apply(new Object[] {bane, "fall", false, false, false, true, false}), 0.0, 1e-9, "a move's own landing: no fall damage");
        Check.near(kept.apply(new Object[] {sube, "player", true, false, false, false, false}), 0.75, 1e-9, "Sube: a blow glances off");
        Check.near(kept.apply(new Object[] {sube, "mob", true, false, false, false, true}), 0.3, 1e-9, "Sube: Slippery Defense");
        Check.near(kept.apply(new Object[] {sube, "player", true, true, false, false, true}), 1.0, 1e-9, "Sube: Haki is not fooled");
        Check.near(kept.apply(new Object[] {sube, "fall", false, false, false, false, false}), 1.0, 1e-9, "Sube: a fall is no blow");
        Check.near(kept.apply(new Object[] {bomu, "explosion.player", false, false, true, false, false}), 0.0, 1e-9, "Bomu: own blasts never hurt");
        Check.near(kept.apply(new Object[] {bomu, "explosion", false, false, false, false, false}), 0.5, 1e-9, "Bomu: others' blasts half");
        Check.near(kept.apply(new Object[] {kiro, "explosion", false, false, false, false, false}), 1.0, 1e-9, "Kiro: blasts as anyone");
        // weaker than the legendary fruits: no blow of theirs past 10 hearts' half
        Check.that(com.hexhaki.piece.server.KiroKit.PRESS_DAMAGE <= 10 && com.hexhaki.piece.server.BaneKit.CANNON_DAMAGE <= 10
            && com.hexhaki.piece.server.SubeKit.KICK_DAMAGE <= 10 && com.hexhaki.piece.server.BomuKit.DETONATION_POWER < 3.0F,
            "lesser: their blows below the legendary fruits' (the detonation under a creeper's blast)");
        String sounds = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        @SuppressWarnings("unchecked")
        java.util.Map<String, Object> json = (java.util.Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(sounds);
        for (String[] event : com.hexhaki.piece.LesserSounds.EVENTS) {
            Object entry = json.get(event[0]);
            Check.that(entry != null && entry.toString().contains("minecraft:" + event[1]), "lesser: " + event[0] + " is Minecraft's own " + event[1]);
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), "lesser: " + event[0] + " has a subtitle");
        }
    }

    /**
     * 5.8.6: the Spring fruit's legs turned into real springs, every Wheel fruit move redone, and no leg animated unless the move needs
     * it: the spring legs a real spring (squeezed
     * by a coil, squashed by a landing, bouncing back past rest and settling), the springs and wheels drawn where the limbs are, and no
     * lesser move plays a clip that keys a leg (but the Slip Slip's kick, which is one).
     */
    static void limbs() throws Exception {
        double[] spring = {com.hexhaki.piece.lesser.Limbs.REST, 0.0};
        for (int t = 0; t < 30; t++) {
            com.hexhaki.piece.lesser.Limbs.spring(spring, com.hexhaki.piece.lesser.Limbs.COILED);
        }
        Check.near(spring[0], com.hexhaki.piece.lesser.Limbs.COILED, 0.02, "springs: coiled tight as the body winds up");
        spring[0] = com.hexhaki.piece.lesser.Limbs.REST;
        spring[1] = 0.0;
        com.hexhaki.piece.lesser.Limbs.land(spring, 0.8);
        double low = spring[0];
        double high = spring[0];
        for (int t = 0; t < 40; t++) {
            com.hexhaki.piece.lesser.Limbs.spring(spring, com.hexhaki.piece.lesser.Limbs.REST);
            low = Math.min(low, spring[0]);
            if (t > 2) {
                high = Math.max(high, spring[0]);
            }
        }
        Check.that(low < com.hexhaki.piece.lesser.Limbs.REST - 0.12, "springs: a landing squashes them (" + low + ")");
        Check.that(high > com.hexhaki.piece.lesser.Limbs.REST + 0.01, "springs: they bounce back past rest (" + high + ")");
        Check.near(spring[0], com.hexhaki.piece.lesser.Limbs.REST, 0.01, "springs: and settle at rest");
        Check.near(com.hexhaki.piece.lesser.Limbs.drop(com.hexhaki.piece.lesser.Limbs.REST, true), 0.0, 1e-9, "springs: at rest the body where it is");
        Check.near(com.hexhaki.piece.lesser.Limbs.drop(com.hexhaki.piece.lesser.Limbs.COILED, true),
            com.hexhaki.piece.lesser.Limbs.REST - com.hexhaki.piece.lesser.Limbs.COILED, 1e-9, "springs: coiled, the body let down onto them");
        Check.near(com.hexhaki.piece.lesser.Limbs.drop(com.hexhaki.piece.lesser.Limbs.STRETCHED, false), 0.0, 1e-9,
            "springs: stretched in the air, the body not raised");
        Check.near(com.hexhaki.piece.lesser.Limbs.roll(0.0, 2 * Math.PI * 0.3, 0.3), 2 * Math.PI, 1e-9, "wheels: as far round as they rolled");
        Check.that(com.hexhaki.piece.lesser.Limbs.blur(0.05) == 0.0 && com.hexhaki.piece.lesser.Limbs.blur(2.0) == 1.0,
            "wheels: still spokes slow, a disc fast");
        // the art where the limbs are: a spring leg from the hip to the sole, a wheel within its tyre
        double[] r = {-1, 0, 0};
        double[] u = {0, 1, 0};
        double[] f = {0, 0, 1};
        double[] box = {1e9, -1e9, 1e9, -1e9, 1e9, -1e9};
        int[] quads = {0};
        com.hexhaki.piece.dragon.FireMesh.Sink bounds = (xyz, argb) -> {
            quads[0]++;
            for (int k = 0; k < 4; k++) {
                for (int axis = 0; axis < 3; axis++) {
                    box[axis * 2] = Math.min(box[axis * 2], xyz[k * 3 + axis]);
                    box[axis * 2 + 1] = Math.max(box[axis * 2 + 1], xyz[k * 3 + axis]);
                }
            }
        };
        com.hexhaki.piece.lesser.LimbArt.springLeg(bounds, -0.111, com.hexhaki.piece.lesser.Limbs.HIP, 0.0, r, u, f,
            com.hexhaki.piece.lesser.Limbs.REST);
        Check.that(quads[0] > 200, "springs: a leg is a real coil (" + quads[0] + " faces)");
        Check.that(box[2] > -0.02 && box[2] < 0.03 && box[3] < com.hexhaki.piece.lesser.Limbs.HIP + 0.1,
            "springs: a leg from the hip to the ground (" + box[2] + " to " + box[3] + ")");
        Check.that(box[0] > -0.111 - 0.15 && box[1] < -0.111 + 0.15 && box[4] > -0.2 && box[5] < 0.25,
            "springs: a leg as wide as a leg, its boot ahead of it");
        java.util.Arrays.fill(box, 0, 6, 0.0);
        box[0] = box[2] = box[4] = 1e9;
        box[1] = box[3] = box[5] = -1e9;
        com.hexhaki.piece.lesser.LimbArt.wheel(bounds, 0.0, 0.3, 0.0, r, f, 0.3, 0.15, 0.7, 0.8);
        Check.that(box[2] > -0.02 && box[3] < 0.62 && Math.abs(box[4]) < 0.33 && box[0] > -0.2 && box[1] < 0.2,
            "wheels: a wheel within its tyre, on the ground");
        // the kinds every client hands on, and the clips the lesser moves play
        int[] kinds = {com.hexhaki.piece.server.BeriKit.SPLIT_FX, com.hexhaki.piece.server.BeriKit.JOIN,
            com.hexhaki.piece.server.BeriKit.SCATTER_FX, com.hexhaki.piece.server.BeriKit.VOLLEY, com.hexhaki.piece.server.BeriKit.LEG,
            com.hexhaki.piece.server.BeriKit.KNOCK, com.hexhaki.piece.server.BeriKit.BOUNCED, com.hexhaki.piece.server.ShariKit.WHEELS,
            com.hexhaki.piece.server.BaneKit.SPRINGS, com.hexhaki.piece.server.BaneKit.SPRING_ARM, com.hexhaki.piece.lesser.LesserBursts.KIND};
        java.util.Set<Integer> seen = new java.util.HashSet<>();
        for (int kind : kinds) {
            Check.that(kind >= 480 && kind < 500 && seen.add(kind), "lesser: kind " + kind + " its own, among those LesserFx is handed");
        }
        bursts();
        kukuMenu();
        java.util.regex.Pattern animate = java.util.regex.Pattern.compile("Lesser\\.animate\\(player, \"([a-z0-9_]+)\"\\)");
        int clips = 0;
        for (String kit : new String[] {"BaneKit", "BeriKit", "BomuKit", "FukuKit", "KiroKit", "KukuKit", "ShariKit", "SubeKit"}) {
            String source = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/" + kit + ".java"));
            java.util.regex.Matcher m = animate.matcher(source);
            while (m.find()) {
                String clip = m.group(1);
                clips++;
                java.nio.file.Path file = java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json");
                Check.that(java.nio.file.Files.exists(file), "lesser: " + kit + "'s clip " + clip + " is there");
                String json = java.nio.file.Files.readString(file);
                boolean legs = json.contains("\"rightLeg\"") || json.contains("\"leftLeg\"");
                Check.that(!legs || clip.equals("light_dash_kick"), "lesser: " + kit + "'s " + clip + " keys no leg (no leg is animated"
                    + " unless the move needs it)");
            }
        }
        Check.that(clips >= 14, "lesser: every move's clip looked at (" + clips + ")");
    }

    static String[] keys(java.util.List<com.hexhaki.fruit.FruitMove> moves) {
        return moves.stream().map(com.hexhaki.fruit.FruitMove::key).toArray(String[]::new);
    }

    static void ranks() throws Exception {
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (com.hexhaki.fruit.Fruit fruit : com.hexhaki.fruit.Fruit.values()) {
            com.hexhaki.piece.FruitRanks.Rank rank = com.hexhaki.piece.FruitRanks.of(fruit);
            if (fruit == com.hexhaki.fruit.Fruit.NONE) {
                Check.that(rank == null, "ranks: no fruit, no rank");
                continue;
            }
            Check.that(rank != null, "ranks: " + fruit + " has a rank");
            // 5.0.6: the fruits' names styled: its name in its own colour and bold (FruitLore), its rank
            // in the star line under it; its kind and English name and a description that fits the tooltip
            com.hexhaki.piece.FruitLore.Lore lore = com.hexhaki.piece.FruitLore.of(fruit.name());
            Check.that(lore != null, "lore: " + fruit + " has its words");
            Check.that(lang.contains("\"item.hexhaki." + fruit.id + "_" + fruit.id + "_no_mi\": \"" + lore.colour() + "§l"),
                "names: " + fruit + "'s name in its own colour, bold");
            for (String line : com.hexhaki.piece.FruitLore.lines(lore)) {
                Check.that(line.length() <= com.hexhaki.piece.FruitLore.WRAP, "lore: " + fruit + "'s description wraps");
            }
        }
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.NORO) == com.hexhaki.piece.FruitRanks.Rank.COMMON,
            "ranks: the Noro fruit Common");
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.SUPA) == com.hexhaki.piece.FruitRanks.Rank.UNCOMMON,
            "ranks: the Supa fruit Uncommon");
        // the Tori Tori no Mi, Model: Phoenix: Mythical; Z its forms (a tap the half form, held the full phoenix), a short rest after
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.TORI) == com.hexhaki.piece.FruitRanks.Rank.MYTHICAL
            && com.hexhaki.piece.server.PhoenixKit.MOVES.get(0).key().equals("[Z]") && com.hexhaki.piece.phoenix.PhoenixRules.FORM_REST > 0
            && com.hexhaki.piece.phoenix.PhoenixRules.FORM_REST <= 100, "the Phoenix: Mythical, Z changes its forms, a short rest after");
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.ITO) == com.hexhaki.piece.FruitRanks.Rank.RARE,
            "ranks: the Ito fruit Rare");
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.HIE) == com.hexhaki.piece.FruitRanks.Rank.RARE
            && com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.MAGU) == com.hexhaki.piece.FruitRanks.Rank.RARE
            && com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.GURA) == com.hexhaki.piece.FruitRanks.Rank.LEGENDARY,
            "ranks: the Ice and Magma fruits Rare (demoted from Legendary), the Gura still Legendary");
        // 3.3.7: the Birdcage (40 blocks, 45 s) and the Ito keys as designed (M the Awakening, two passives)
        Check.that(com.hexhaki.piece.server.ItoMoves.CAGE_RADIUS == 40.0 && com.hexhaki.piece.server.ItoMoves.CAGE_TICKS == 900,
            "the Birdcage: 40 blocks, 45 seconds");
        Check.that(com.hexhaki.piece.server.ItoKit.AWAKEN.key().equals("[M]") && com.hexhaki.piece.server.ItoKit.CAGE.key().equals("[N] hold")
            && com.hexhaki.piece.server.ItoKit.OVERHEAT.key().equals("[X] hold")
            && com.hexhaki.piece.server.ItoKit.MOVES.size() == 11, "the Ito keys as accepted");
        Check.that(com.hexhaki.piece.client.FruitKeyN.ABILITY_M == 41 && com.hexhaki.piece.client.FruitKeyN.ABILITY_SKY == 42,
            "the M key and the air step reach the kit");
        lesser(lang);
        limbs();
        skyRoad();
        birdcage();
        mochi();
        ironFist();
        impactSprite();
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.HORO) == com.hexhaki.piece.FruitRanks.Rank.COMMON,
            "ranks: the Horo fruit Common");
        // 3.3.6: Gloom is its own effect, and those under it miss often (8 in 10, for 8 seconds)
        Check.that(com.hexhaki.piece.server.Gloom.MISS == 0.8 && com.hexhaki.piece.server.Gloom.TICKS == 160
            && com.hexhaki.piece.server.HoroMoves.DESPAIR_TICKS == com.hexhaki.piece.server.Gloom.TICKS
            && com.hexhaki.piece.server.HoroMoves.DOWN_TICKS <= 40, "Gloom: 8 in 10 attacks miss, 8 seconds, after a short fall");
        Check.that(lang.contains("\"effect.hexhaki.gloom\": \"Gloom\""), "Gloom: its name");
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.UO) == com.hexhaki.piece.FruitRanks.Rank.MYTHICAL
            && com.hexhaki.piece.FruitRanks.NIKA == com.hexhaki.piece.FruitRanks.Rank.MYTHICAL, "ranks: the Uo Uo and Nika fruits Mythical");
        Check.that(lang.contains("\"item.hexhaki.nika_fruit\": \"" + com.hexhaki.piece.FruitLore.of("NIKA").colour() + "§l"),
            "names: the Nika fruit's name in its own colour, bold");
        for (java.util.List<com.hexhaki.fruit.FruitMove> moves : java.util.List.of(com.hexhaki.piece.server.GuraKit.MOVES,
            com.hexhaki.piece.server.HieKit.MOVES, com.hexhaki.piece.server.MaguKit.MOVES, com.hexhaki.piece.server.NoroKit.MOVES,
            com.hexhaki.piece.server.PikaKit.MOVES, com.hexhaki.piece.server.SupaKit.MOVES, com.hexhaki.piece.server.HoroKit.MOVES,
            com.hexhaki.piece.server.ItoKit.MOVES, com.hexhaki.piece.server.MochiKit.ALL,
            com.hexhaki.piece.server.UoKit.MOVES, com.hexhaki.piece.server.SoruKit.MOVES)) {
            for (com.hexhaki.fruit.FruitMove move : moves) {
                if (move.cooldown() != null) {
                    Check.that(com.hexhaki.piece.progress.MoveBook.knows(move.cooldown()), "the book of moves has " + move.name());
                }
            }
        }
    }

    /**
     * 3.5.5: Katakuri's Mochi Mochi no Mi, a Legendary fruit: the Awakening on M a 30 s mode whose Z X C V B are its own five
     * techniques, the dodge a three-second window on a double tap of sneak with a 20 s cooldown.
     */
    /** 3.5.8: Iron Fist remade (its seven moves, their keys, needs and beats). */
    /** Iron Fist's punches: four blows chained by pressing on, the Iron Hammer last, each with its own clip and beat. */
    static void punchChain() {
        int combo = com.hexhaki.piece.ironfist.IronMove.COMBO;
        int[] every = com.hexhaki.piece.ironfist.IronMove.PUNCH_EVERY;
        int[] hits = com.hexhaki.piece.ironfist.IronMove.PUNCH_HITS;
        Check.that(combo == 4 && com.hexhaki.piece.ironfist.IronMove.PUNCH_CLIPS.length == combo && every.length == combo
            && hits.length == combo && com.hexhaki.piece.ironfist.IronMove.PUNCH_REACHES.length == combo
            && com.hexhaki.piece.ironfist.IronMove.PUNCH_DAMAGE.length == combo && com.hexhaki.piece.ironfist.IronMove.PUNCH_PUSH.length == combo
            && com.hexhaki.piece.ironfist.IronMove.PUNCH_LIFT.length == combo, "Iron Fist: four blows to the chain, each with its beats");
        java.util.Set<String> clips = new java.util.HashSet<>();
        for (int k = 0; k < combo; k++) {
            Check.that(hits[k] >= 1 && hits[k] < every[k], "Iron Fist: blow " + k + " lands within its length");
            Check.that(clips.add(com.hexhaki.piece.ironfist.IronMove.PUNCH_CLIPS[k]), "Iron Fist: blow " + k + " has its own clip");
            Check.that(com.hexhaki.piece.ironfist.IronMove.PUNCH_REACHES[k] >= 3.0, "Iron Fist: blow " + k + " reaches past arm's length");
            if (k > 0) {
                Check.that(com.hexhaki.piece.ironfist.IronMove.PUNCH_DAMAGE[k] >= com.hexhaki.piece.ironfist.IronMove.PUNCH_DAMAGE[k - 1]
                    && com.hexhaki.piece.ironfist.IronMove.PUNCH_PUSH[k] >= com.hexhaki.piece.ironfist.IronMove.PUNCH_PUSH[k - 1],
                    "Iron Fist: each blow of the chain at least as hard as the last");
            }
        }
        Check.that(every[combo - 1] > every[0] * 2 - 1 && com.hexhaki.piece.ironfist.IronMove.PUNCH_PUSH[combo - 1] >= 1.0
            && com.hexhaki.piece.ironfist.IronMove.PUNCH_DAMAGE[combo - 1] > com.hexhaki.piece.ironfist.IronMove.PUNCH_DAMAGE[0],
            "Iron Fist: the Iron Hammer is slower, harder and throws them back");
        // pressed on, on each beat: jab, straight, hook, hammer, then the jab again
        int last = -1;
        int[] seen = new int[8];
        for (int i = 0; i < 8; i++) {
            int next = com.hexhaki.piece.ironfist.IronMove.nextPunch(last, last < 0 ? 0 : every[last]);
            seen[i] = next;
            last = next;
        }
        Check.that(java.util.Arrays.equals(seen, new int[] {0, 1, 2, 3, 0, 1, 2, 3}), "Iron Fist: the chain in order and round again");
        // a pause longer than the keep starts it again; a press within it carries it
        int keep = com.hexhaki.piece.ironfist.IronMove.COMBO_KEEP;
        for (int k = 0; k < combo - 1; k++) {
            Check.that(com.hexhaki.piece.ironfist.IronMove.nextPunch(k, every[k] + keep) == k + 1
                && com.hexhaki.piece.ironfist.IronMove.nextPunch(k, every[k] + keep + 1) == 0, "Iron Fist: the chain kept, then dropped, after " + k);
        }
        Check.that(com.hexhaki.piece.ironfist.IronMove.nextPunch(-1, 0) == 0 && com.hexhaki.piece.ironfist.IronMove.nextPunch(3, 1) == 0,
            "Iron Fist: the chain starts at the jab and the hammer ends it");
    }

    static void ironFist() {
        com.hexhaki.piece.ironfist.IronMove[] panel = com.hexhaki.piece.ironfist.IronMove.PANEL;
        String[] keys = {"LMB", "RMB", "Z hold", "X", "C", "V", "B", "N"};
        Check.that(panel.length == keys.length, "Iron Fist: the punches and the seven moves");
        for (int i = 0; i < keys.length; i++) {
            Check.that(panel[i].key().equals(keys[i]), "Iron Fist: " + panel[i].display() + " on " + keys[i]);
        }
        com.hexhaki.piece.ironfist.IronMove.Need none = com.hexhaki.piece.ironfist.IronMove.Need.NONE;
        com.hexhaki.piece.ironfist.IronMove.Need ryou = com.hexhaki.piece.ironfist.IronMove.Need.RYOU;
        Check.that(panel[0].need() == none && panel[1].need() == none && panel[2].need() == none, "Iron Fist: the punches, Fist of Love and "
            + "Meteor Fist need nothing");
        Check.that(com.hexhaki.piece.ironfist.IronMove.CRUSHER.need() == com.hexhaki.piece.ironfist.IronMove.Need.ARMAMENT,
            "Mountain Crusher needs Armament (or Ryou)");
        Check.that(com.hexhaki.piece.ironfist.IronMove.BLUE_HOLE.need() == ryou && com.hexhaki.piece.ironfist.IronMove.DIVIDE.need() == ryou
            && com.hexhaki.piece.ironfist.IronMove.INFINITUM.need() == ryou, "Blue Hole, Galaxy Divide and Infinitum Explosion need Ryou");
        Check.that(com.hexhaki.piece.ironfist.IronMove.IMPACT.need() == com.hexhaki.piece.ironfist.IronMove.Need.CONQUEROR_RYOU
            && com.hexhaki.piece.ironfist.IronMove.IMPACT.cooldown() == 3600, "Galaxy Impact: Conqueror's and Ryou, three minutes' cooldown");
        Check.that(com.hexhaki.piece.haki.HakiEnergy.GALAXY > 0.0 && com.hexhaki.piece.haki.HakiEnergy.GALAXY
            <= com.hexhaki.piece.progress.ProgressRules.energy(0), "Galaxy Impact burns Energy, never more than the first pool holds");
        Check.that(com.hexhaki.piece.ironfist.IronMove.DIVIDE_LENGTH == 40.0 && com.hexhaki.piece.ironfist.IronMove.DIVIDE_HEIGHT == 20.0
            && com.hexhaki.piece.ironfist.IronMove.DIVIDE_WIDTH == 5.0, "Galaxy Divide: 40 forward, 20 up, 5 across");
        punchChain();
        // every throw is the full one, however long Z is held
        for (int held = 0; held <= com.hexhaki.piece.ironfist.IronMove.METEOR_MOST; held++) {
            Check.that(com.hexhaki.piece.ironfist.IronMove.meteorCharge(held) == 1.0, "Meteor Fist: full power at any hold (" + held + ")");
        }
        Check.that(com.hexhaki.piece.ironfist.IronMove.meteorSpeed(1.0) == 4.2 && com.hexhaki.piece.ironfist.IronMove.meteorBlast(1.0) == 6.0,
            "Meteor Fist: the full hold's speed and 6-block blast");
        // Meteor Fist's cannonball: one size
        Check.that(com.hexhaki.piece.ironfist.IronMove.METEOR_RADIUS > 0.3 && com.hexhaki.piece.ironfist.IronMove.METEOR_RADIUS < 1.0,
            "Meteor Fist: one cannonball size");
        // 3.5.9 Blue Hole: an uppercut at arm's reach; a hit flies up and slows to the top, the user leaps after it and grabs it there,
        // throws it down faster and faster, and comes down after it, all within the clip
        Check.that(com.hexhaki.piece.ironfist.IronMove.HOLE_REACH > 2.5
            && com.hexhaki.piece.ironfist.IronMove.HOLE_REACH < 5.0, "Blue Hole: an uppercut at arm's reach");
        Check.that(com.hexhaki.piece.ironfist.IronMove.holeRise(0) == 0.0
            && com.hexhaki.piece.ironfist.IronMove.holeRise(com.hexhaki.piece.ironfist.IronMove.HOLE_RISE) == com.hexhaki.piece.ironfist.IronMove.HOLE_HEIGHT,
            "Blue Hole: the body flies up to its height");
        for (int t = 1; t <= com.hexhaki.piece.ironfist.IronMove.HOLE_RISE; t++) {
            double rise = com.hexhaki.piece.ironfist.IronMove.holeRise(t) - com.hexhaki.piece.ironfist.IronMove.holeRise(t - 1);
            double before = t < 2 ? Double.MAX_VALUE : com.hexhaki.piece.ironfist.IronMove.holeRise(t - 1) - com.hexhaki.piece.ironfist.IronMove.holeRise(t - 2);
            Check.that(rise > 0.0 && rise <= before, "Blue Hole: the body rises and slows to the top at " + t);
        }
        Check.that(com.hexhaki.piece.ironfist.IronMove.holeThrow(0) == 0.0
            && com.hexhaki.piece.ironfist.IronMove.holeThrow(com.hexhaki.piece.ironfist.IronMove.HOLE_FALL) == 1.0
            && com.hexhaki.piece.ironfist.IronMove.holeThrow(1) < 0.5, "Blue Hole: thrown down faster and faster");
        Check.that(com.hexhaki.piece.ironfist.IronMove.HOLE_JUMP + com.hexhaki.piece.ironfist.IronMove.HOLE_LEAP == com.hexhaki.piece.ironfist.IronMove.HOLE_RISE,
            "Blue Hole: the user reaches the top as the body does");
        Check.that(com.hexhaki.piece.ironfist.IronMove.HOLE_HIT + com.hexhaki.piece.ironfist.IronMove.HOLE_RISE + com.hexhaki.piece.ironfist.IronMove.HOLE_HANG
            + 1 + com.hexhaki.piece.ironfist.IronMove.HOLE_DROP <= com.hexhaki.piece.ironfist.IronMove.HOLE_TICKS, "Blue Hole: the user is down before the clip ends");
        Check.that(com.hexhaki.piece.ironfist.IronMove.HOLE_MISS_COOLDOWN < com.hexhaki.piece.ironfist.IronMove.BLUE_HOLE.cooldown(),
            "Blue Hole: a miss ends it with a short cooldown");
        int n = com.hexhaki.piece.ironfist.IronMove.barrageCount();
        Check.that(n >= 18, "Infinitum Explosion: a barrage (" + n + " punches)");
        for (int k = 1; k < n; k++) {
            Check.that(com.hexhaki.piece.ironfist.IronMove.barrageTick(k) >= com.hexhaki.piece.ironfist.IronMove.barrageTick(k - 1)
                && com.hexhaki.piece.ironfist.IronMove.barrageTick(k) < com.hexhaki.piece.ironfist.IronMove.INF_END,
                "the barrage's punches come in order before its end");
        }
        Check.that(com.hexhaki.piece.ironfist.IronMove.INF_END < com.hexhaki.piece.ironfist.IronMove.INF_FINISH
            && com.hexhaki.piece.ironfist.IronMove.INF_FINISH < com.hexhaki.piece.ironfist.IronMove.INF_TICKS, "the barrage, then the last punch");
        galaxyImpact();
        galaxyClock();
    }

    /**
     * Galaxy Impact: up seventy blocks and eased out, never faster in a tick than the server lets a body move; held in the sky while the
     * keys run; down after the punch, the force landing before the body comes down. The keys: ten arrows at random, a perfect run, a
     * wrong key, a slow one; the power, the dome and the windup of a perfect run and a broken one; the codes the client sends fit a byte.
     */
    static void galaxyImpact() {
        double top = IronMove.IMPACT_HEIGHT;
        Check.that(top >= 60.0, "Galaxy Impact leaps high into the sky (" + top + " blocks)");
        Check.that(IronMove.impactRise(0) == 0.0 && IronMove.impactRise(IronMove.IMPACT_JUMP) == 0.0
            && IronMove.impactRise(IronMove.IMPACT_TOP) == top && IronMove.impactRise(IronMove.IMPACT_KEYS_MOST) == top,
            "Galaxy Impact: still through the look and the crouch, up at the top, held there while the keys run");
        double last = 0.0;
        for (int t = 0; t <= IronMove.IMPACT_KEYS_MOST; t++) {
            double h = IronMove.impactRise(t);
            Check.that(h >= 0.0 && h <= top && Math.abs(h - last) < 9.0, "Galaxy Impact's leap is smooth and within a tick's reach at " + t);
            last = h;
        }
        for (int hits = 0; hits <= IronMove.IMPACT_KEYS; hits++) {
            double power = IronMove.impactPower(hits);
            int hang = IronMove.impactHang(power);
            Check.that(IronMove.impactDescent(0, power) == top && IronMove.impactDescent(hang + IronMove.IMPACT_DOWN, power) == 0.0,
                "Galaxy Impact: held up after the punch, then all the way down (" + hits + " keys)");
            last = top;
            for (int a = 0; a <= hang + IronMove.IMPACT_DOWN; a++) {
                double h = IronMove.impactDescent(a, power);
                Check.that(h <= last && last - h < 9.0, "Galaxy Impact's way down is smooth at " + a + " (" + hits + " keys)");
                last = h;
            }
            Check.that(IronMove.impactLanding(top) + 4 < hang, "Galaxy Impact's force lands before the body comes down (" + hits + " keys)");
            Check.that(IronMove.impactAfter(power) == IronMove.impactWindup(power) + hang + IronMove.IMPACT_DOWN,
                "Galaxy Impact: the windup, the hang and the way down make the rest of the move");
            if (hits < IronMove.IMPACT_KEYS) {
                Check.that(power >= 0.3 && power < 0.6 && power > IronMove.impactPower(hits - 1) - 1.0E-9,
                    "a broken run's punch is far weaker, a little stronger for more keys (" + hits + ": " + power + ")");
                Check.that(IronMove.impactDome(power) < IronMove.IMPACT_DOME * 0.5 && IronMove.impactDomeTicks(power) < IronMove.IMPACT_DOME_TICKS
                    && IronMove.impactWindup(power) < IronMove.impactWindup(1.0), "a broken run's dome is smaller and its punch comes at once");
            }
        }
        Check.that(IronMove.impactPower(IronMove.IMPACT_KEYS) == 1.0 && IronMove.impactDome(1.0) == IronMove.IMPACT_DOME
            && IronMove.impactDomeTicks(1.0) == IronMove.IMPACT_DOME_TICKS, "a perfect run's punch is the whole one");
        Check.that(IronMove.impactDamage(1.0) > 50.0 && IronMove.impactDamage(0.0) >= 10.0, "a perfect punch is among the strongest blows");
        Check.that(IronMove.impactCharge(IronMove.IMPACT_TOP, 0) == 0.0 && IronMove.impactCharge(IronMove.IMPACT_KEYS_FROM, IronMove.IMPACT_KEYS) == 1.0,
            "the fist is full when every key is hit");
        for (int hits = 1; hits <= IronMove.IMPACT_KEYS; hits++) {
            Check.that(IronMove.impactCharge(IronMove.IMPACT_KEYS_FROM, hits) > IronMove.impactCharge(IronMove.IMPACT_KEYS_FROM, hits - 1),
                "every key hit fills the fist more (" + hits + ")");
        }
        Check.that(IronMove.IMPACT_KEYS == 10 && IronMove.IMPACT_KEYS_FROM > IronMove.IMPACT_TOP
            && IronMove.IMPACT_KEYS_MOST >= IronMove.IMPACT_KEYS_FROM + IronMove.IMPACT_KEYS * IronMove.IMPACT_KEY_WINDOW,
            "ten keys, up once the body is at the top, with time for every one before the server throws the punch by itself");
        // the keys
        int[] seq = GalaxyKeys.sequence(7);
        Check.that(seq.length == IronMove.IMPACT_KEYS && java.util.Arrays.equals(seq, GalaxyKeys.sequence(7)), "ten keys, the same for a seed");
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int seed = 0; seed < 200; seed++) {
            int[] keys = GalaxyKeys.sequence(seed);
            seen.add(java.util.Arrays.toString(keys));
            for (int k = 0; k < keys.length; k++) {
                Check.that(keys[k] >= 0 && keys[k] <= 3, "an arrow is one of four");
                Check.that(k < 2 || !(keys[k] == keys[k - 1] && keys[k] == keys[k - 2]), "never three alike in a row (" + seed + ")");
            }
        }
        Check.that(seen.size() > 190, "the keys come at random (" + seen.size() + " runs of 200 differ)");
        GalaxyKeys run = new GalaxyKeys(7, 0.0);
        for (int k = 0; k < seq.length; k++) {
            Check.that(run.press(seq[k], 5.0 * k) == GalaxyKeys.HIT, "a right key is a hit (" + k + ")");
        }
        Check.that(run.ended() && run.perfect() && run.hits() == 10 && run.press(seq[0], 60.0) == GalaxyKeys.NONE,
            "all ten hit: a perfect run, over");
        GalaxyKeys wrong = new GalaxyKeys(7, 0.0);
        Check.that(wrong.press(seq[0], 1.0) == GalaxyKeys.HIT && wrong.press((seq[1] + 1) & 3, 2.0) == GalaxyKeys.MISS && wrong.ended()
            && !wrong.perfect() && wrong.hits() == 1 && wrong.missed() == 1, "a wrong key breaks the run there");
        GalaxyKeys slow = new GalaxyKeys(7, 0.0);
        Check.that(!slow.tick(IronMove.IMPACT_KEY_WINDOW) && slow.tick(IronMove.IMPACT_KEY_WINDOW + 1) && slow.ended() && slow.hits() == 0,
            "a key left too long breaks the run");
        GalaxyKeys timely = new GalaxyKeys(7, 0.0);
        timely.press(seq[0], IronMove.IMPACT_KEY_WINDOW - 1);
        Check.that(!timely.tick(2 * IronMove.IMPACT_KEY_WINDOW - 2) && !timely.ended(), "each key has its own time");
        int[][] arrows = {{265, GalaxyKeys.UP}, {87, GalaxyKeys.UP}, {262, GalaxyKeys.RIGHT}, {68, GalaxyKeys.RIGHT}, {264, GalaxyKeys.DOWN},
            {83, GalaxyKeys.DOWN}, {263, GalaxyKeys.LEFT}, {65, GalaxyKeys.LEFT}, {32, -1}, {69, -1}};
        for (int[] a : arrows) {
            Check.that(GalaxyKeys.arrow(a[0]) == a[1], "key " + a[0] + " is arrow " + a[1]);
        }
        Check.that(com.hexhaki.piece.server.IronFist.GALAXY > com.hexhaki.piece.server.IronFist.N_KEY
            && com.hexhaki.piece.server.IronFist.GALAXY + IronMove.IMPACT_KEYS < com.hexhaki.piece.server.IronFist.GALAXY_HIT
            && com.hexhaki.piece.server.IronFist.GALAXY_HIT + IronMove.IMPACT_KEYS < 128, "the keys' codes apart, each in a byte");
    }

    /** 6.7.0: Galaxy Impact's clip and effects follow the live move's phases and never lead them. */
    static void galaxyClock() {
        double nan = Double.NaN;
        double prev = -1.0;
        for (double t = 0.0; t <= IronMove.IMPACT_KEYS_MOST; t += 0.25) {
            double at = GalaxyClock.track(t, nan, nan, 0.0, 0.0);
            Check.that(at >= prev, "the track only runs forward while the keys run (" + t + ")");
            Check.that(at < GalaxyClock.GATHER, "the stars are not poured into the fist before the run ends (" + t + ")");
            prev = at;
        }
        Check.near(GalaxyClock.track(IronMove.IMPACT_JUMP, nan, nan, 0, 0), GalaxyClock.LOOK, 1e-9, "the leap starts with the jump");
        Check.near(GalaxyClock.track(IronMove.IMPACT_TOP, nan, nan, 0, 0), GalaxyClock.LEAP, 1e-9, "the leap ends at the top");
        Check.near(GalaxyClock.track(IronMove.IMPACT_KEYS_FROM, nan, nan, 0, 0), GalaxyClock.OPEN, 1e-9,
            "the galaxy has opened when the keys come up");
        double[][] runs = {{1.0, 10, 120.0, 70.0}, {0.4, 3, 90.0, 70.0}, {0.15, 0, IronMove.IMPACT_KEYS_MOST, 4.0}, {1.0, 10, 70.0, 0.0}};
        for (double[] run : runs) {
            double power = run[0];
            int hits = (int) run[1];
            double release = run[2];
            double drop = run[3];
            double punch = release + IronMove.impactWindup(power);
            String name = " (power " + power + ", run ending at " + release + ")";
            prev = -1.0;
            for (double t = 0.0; t < punch + 200.0; t += 0.25) {
                double at = GalaxyClock.track(t, release, t < punch ? nan : punch, power, drop);
                Check.that(at >= prev - 1e-9 && at <= GalaxyClock.END, "the track only runs forward" + name + " at " + t);
                if (t < punch) {
                    Check.that(at < GalaxyClock.FIRE, "nothing past the wind-up before the punch" + name);
                }
                prev = at;
            }
            double late = punch + 400.0;
            Check.that(GalaxyClock.track(punch + 60.0, release, nan, power, drop) < GalaxyClock.FIRE
                && GalaxyClock.track(late, release, nan, power, drop) == GalaxyClock.FIRE - GalaxyClock.HOLD,
                "a punch not yet confirmed holds the wind-up just short of it" + name);
            Check.near(GalaxyClock.track(punch, release, punch, power, drop), GalaxyClock.FIRE, 1e-9, "the punch is thrown with the server's" + name);
            double land = IronMove.impactLanding(drop);
            Check.near(GalaxyClock.track(punch + land, release, punch, power, drop), GalaxyClock.HIT, 1e-9,
                "the beam reaches the ground with the force" + name);
            double hang = Math.max(IronMove.impactHang(power), land + 4.0);
            Check.near(GalaxyClock.track(punch + hang, release, punch, power, drop), GalaxyClock.FALL, 1e-9,
                "the way down starts with the move's" + name);
            Check.near(GalaxyClock.track(punch + hang + IronMove.IMPACT_DOWN, release, punch, power, drop), GalaxyClock.LAND, 1e-9,
                "the body lands with the move" + name);
            Check.that(GalaxyClock.track(punch + hang + IronMove.IMPACT_DOWN + GalaxyClock.SETTLE - 0.5, release, punch, power, drop) < GalaxyClock.END
                && GalaxyClock.track(punch + hang + IronMove.IMPACT_DOWN + GalaxyClock.SETTLE, release, punch, power, drop) == GalaxyClock.END,
                "the recovery ends after the move" + name);
            Check.that(punch + hang + IronMove.IMPACT_DOWN <= release + IronMove.impactAfter(power) + land + 4.0,
                "the shown landing is no later than the move's own, past a slow beam" + name);
            double held = GalaxyClock.charge(release, release, hits);
            Check.that(held == GalaxyClock.charge(release + 50.0, release, hits) && held == GalaxyClock.charge(late, release, hits),
                "the earned charge is kept through the gathering, the punch and the burst" + name);
            Check.near(held, IronMove.impactCharge(release, hits), 1e-12, "the galaxy is the size the move earned" + name);
        }
        Check.near(GalaxyClock.charge(IronMove.IMPACT_KEYS_MOST, IronMove.IMPACT_KEYS_MOST, IronMove.IMPACT_KEYS), 1.0, 1e-12,
            "a full run draws the galaxy at full size");
        Check.that(GalaxyClock.charge(IronMove.IMPACT_KEYS_FROM + 10, nan, 3) < GalaxyClock.charge(IronMove.IMPACT_KEYS_FROM + 10, nan, 4),
            "each accepted key feeds the galaxy");
        Check.that(GalaxyClock.ease(0.2, 0.6, 0.0) == 0.2 && GalaxyClock.ease(0.2, 0.6, 1.0) > 0.2 && GalaxyClock.ease(0.2, 0.6, 1.0) < 0.6
            && Math.abs(GalaxyClock.ease(0.2, 0.6, 30.0) - 0.6) < 1e-3 && GalaxyClock.ease(0.6, 0.6, 5.0) == 0.6
            && GalaxyClock.ease(0.2, 0.6, -4.0) == 0.2, "a gain is shown smoothly and settles on the charge");
        double shown = 0.0;
        for (int i = 0; i < 60; i++) {
            double next = GalaxyClock.ease(shown, 0.85, 1.0 / 3.0);
            Check.that(next >= shown && next <= 0.85, "the shown charge never overshoots");
            shown = next;
        }
        Check.that(GalaxyClock.pulse(0.0) == 1.0 && GalaxyClock.pulse(GalaxyClock.PULSE / 2) == 0.5 && GalaxyClock.pulse(GalaxyClock.PULSE) == 0.0
            && GalaxyClock.pulse(100.0) == 0.0 && GalaxyClock.pulse(Double.NaN) == 0.0 && GalaxyClock.pulse(-1.0) == 0.0,
            "a key's pulse is short, and none without a key");
    }

    /** 3.5.8: HexPiece's impact frame: plays once, its veil falls with the white flash and lifts, it fits the screen. */
    static void impactSprite() {
        double length = com.hexhaki.piece.clash.ImpactSprite.length();
        Check.that(length > 15.0 && length < 40.0, "the impact frame plays about a second (" + length + " ticks)");
        Check.that(com.hexhaki.piece.clash.ImpactSprite.frame(0.0) == 0 && com.hexhaki.piece.clash.ImpactSprite.frame(length + 0.01) == -1,
            "the impact frame plays from its first frame once");
        int prev = 0;
        for (double age = 0.0; age < length; age += 0.05) {
            int f = com.hexhaki.piece.clash.ImpactSprite.frame(age);
            Check.that(f >= prev && f < com.hexhaki.piece.clash.ImpactSprite.FRAMES, "the impact frame's frames in order");
            Check.that(com.hexhaki.piece.clash.ImpactSprite.u(f) + com.hexhaki.piece.clash.ImpactSprite.CELL <= com.hexhaki.piece.clash.ImpactSprite.SHEET
                && com.hexhaki.piece.clash.ImpactSprite.v(f) + com.hexhaki.piece.clash.ImpactSprite.CELL <= com.hexhaki.piece.clash.ImpactSprite.SHEET,
                "the impact frame's frame " + f + " is on the sheet");
            prev = f;
        }
        double flash = com.hexhaki.piece.clash.ImpactSprite.FLASH / com.hexhaki.piece.clash.ImpactSprite.PER_SECOND * 20.0;
        for (float power = 1.0F; power <= 5.0F; power += 1.0F) {
            Check.that(com.hexhaki.piece.clash.ImpactSprite.veil(flash - 0.1, power) == 0.0
                && com.hexhaki.piece.clash.ImpactSprite.veil(flash, power) > 0.3
                && com.hexhaki.piece.clash.ImpactSprite.veil(flash + 8.0, power) == 0.0, "the veil falls with the flash and lifts");
            int side = com.hexhaki.piece.clash.ImpactSprite.side(power, 1920, 1080);
            Check.that(side >= 700 && side <= 1080 * 1.45 + 1, "the impact frame's size on a 1080p screen (" + side + ")");
        }
        Check.that(com.hexhaki.piece.network.S2CClash.CLASSIC == 8, "the Gura ultimate keeps the old impact frame (S2CClash.CLASSIC)");
        // 6.8.2: the blue impact frame plays only for a Conqueror's clash, and then for both who clashed
        com.hexhaki.piece.network.S2CClash met = new com.hexhaki.piece.network.S2CClash(1, 0, 0, 0, 1, 0, 2, 0, 0, 10, 20,
            com.hexhaki.piece.network.S2CClash.CLASH | com.hexhaki.piece.network.S2CClash.CONQUEROR);
        Check.that(met.framed(10) && met.framed(20), "a Conqueror's clash's impact frame plays for both who clashed");
        Check.that(!met.framed(30) && !met.framed(-1), "and for no one else");
        com.hexhaki.piece.network.S2CClash fists = new com.hexhaki.piece.network.S2CClash(3, 0, 0, 0, 1, 0, 3, 0xFFE0242C, 0xFF2A7BFF, 10, 20,
            com.hexhaki.piece.network.S2CClash.CLASH | com.hexhaki.piece.network.S2CClash.OVERWHELMED);
        Check.that(!fists.framed(10) && !fists.framed(20), "an ordinary clash (fists, blades, powers, NPCs) is an air burst: no impact frame");
        Check.that(com.hexhaki.piece.network.S2CClash.CONQUEROR <= Short.MAX_VALUE, "the Conqueror flag fits the message's flag short");
        String conqueror = text("src/main/java/com/hexhaki/piece/client/haki/ConquerorClashFx.java");
        Check.that(conqueror.contains("S2CClash.CLASH | S2CClash.OVERWHELMED | S2CClash.CONQUEROR"),
            "the Conqueror's clash is the one that asks for the impact frame");
        com.hexhaki.piece.network.S2CClash hit = new com.hexhaki.piece.network.S2CClash(2, 0, 0, 0, 1, 0, 2, 0, 0, 10, 20, 0);
        Check.that(!hit.framed(10) && !hit.framed(20), "a hit's burst plays no impact frame");
        Check.that((com.hexhaki.piece.network.S2CClash.CLASH & 0xFF) == com.hexhaki.piece.network.S2CClash.CLASH,
            "the clash flag fits the message's flag byte");
    }

    static void mochi() {
        Check.that(com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.MOCHI) == com.hexhaki.piece.FruitRanks.Rank.LEGENDARY,
            "ranks: the Mochi fruit Legendary");
        // 3.6.3: the reference's moves in place of the earlier ones (the Dough base, the V2 awakened, the left-click punches kept):
        // the reference's six on Z X C V B N, the punches on LMB, the Awakening on M
        java.util.List<com.hexhaki.fruit.FruitMove> base = com.hexhaki.piece.server.MochiKit.MOVES;
        String[] keys = {"[LMB]", "[Z]", "[X]", "[C]", "[V]", "[B]", "[N]", "[M]"};
        String[] names = {"Mochi Punch", "Grilled Mochi", "Mochi Muddle", "Lotus Mochi Combo", "Chestnut Mochi", "Mochi Anemone",
            "Buzz Cut Mochi", "Awakening"};
        Check.that(base.size() == keys.length, "the Mochi keys: eight (" + base.size() + ")");
        for (int i = 0; i < keys.length; i++) {
            Check.that(base.get(i).key().startsWith(keys[i]) && base.get(i).name().equals(names[i]), "the Mochi keys: " + keys[i] + " is "
                + names[i] + " (" + base.get(i).name() + ")");
        }
        for (String gone : new String[] {"Tsuki", "Yanagi", "Kaku", "Zan Giri", "Sticky", "Future Sight", "Nagare", "Kagami", "Amadare",
            "Muso", "Ginkaku"}) {
            for (com.hexhaki.fruit.FruitMove move : com.hexhaki.piece.server.MochiKit.ALL) {
                Check.that(!move.name().contains(gone), "the old Mochi move " + gone + " is gone");
            }
        }
        Check.that(com.hexhaki.piece.server.MochiKit.GRILLED.hold() && com.hexhaki.piece.server.MochiKit.ANEMONE.hold(),
            "Grilled Mochi and the Anemone are held");
        Check.that(com.hexhaki.piece.server.MochiMoves.yakiCharge(0) > 0.0 && com.hexhaki.piece.server.MochiMoves.yakiCharge(1000) == 1.0
            && com.hexhaki.piece.server.MochiMoves.yakiRadius(1.0) > 2.5 * com.hexhaki.piece.server.MochiMoves.yakiRadius(0.0),
            "Grilled Mochi: the longer the hold, the bigger the explosion");
        Check.that(com.hexhaki.piece.server.MochiMoves.BUZZ_COOLDOWN == 6000, "Buzz Cut Mochi: five minutes' cooldown");
        Check.that(com.hexhaki.piece.mochi.MochiDraw.PUNCH_OUT == 7.0, "the Mochi fruit's strikes land on the drawn beats");
        // 3.6.3 (the moves as the reference GIFs show them): Lotus Mochi Combo's beats in the reference's order and
        // its body thrown up, held high and driven down onto the ground it left
        int[] air = com.hexhaki.piece.mochi.MochiDraw.LOTUS_AIR;
        Check.that(com.hexhaki.piece.mochi.MochiDraw.LOTUS_OPEN < com.hexhaki.piece.mochi.MochiDraw.LOTUS_CHARGE
            && com.hexhaki.piece.mochi.MochiDraw.LOTUS_CHARGE < com.hexhaki.piece.mochi.MochiDraw.LOTUS_PUNCH
            && com.hexhaki.piece.mochi.MochiDraw.LOTUS_PUNCH < com.hexhaki.piece.mochi.MochiDraw.LOTUS_LAUNCH
            && com.hexhaki.piece.mochi.MochiDraw.LOTUS_LAUNCH + com.hexhaki.piece.mochi.MochiDraw.LOTUS_RISE < air[0]
            && air[air.length - 1] < com.hexhaki.piece.mochi.MochiDraw.LOTUS_DROP
            && com.hexhaki.piece.mochi.MochiDraw.LOTUS_DROP < com.hexhaki.piece.mochi.MochiDraw.LOTUS_FALL
            && com.hexhaki.piece.mochi.MochiDraw.LOTUS_FALL < com.hexhaki.piece.mochi.MochiDraw.LOTUS_GROUND,
            "Lotus: ribbon, donut, punch, launch, blows in the air, the giant fist, the fall and the ground, in the reference's order");
        Check.that(com.hexhaki.piece.mochi.MochiDraw.lotusHeight(com.hexhaki.piece.mochi.MochiDraw.LOTUS_PUNCH) == 0.0
            && com.hexhaki.piece.mochi.MochiDraw.lotusHeight(com.hexhaki.piece.mochi.MochiDraw.LOTUS_GROUND - 0.2) < 1.0
            && com.hexhaki.piece.mochi.MochiDraw.lotusHeight(com.hexhaki.piece.mochi.MochiDraw.LOTUS_GROUND) == 0.0,
            "Lotus: the one hit is on the ground for the punch, back on the ground at the slam");
        // 3.6.4: the one hit is carried in ragdoll from side to side, from donut to donut, held to each punch until the next, fast:
        // every blow in the air carries the body fast across to somewhere else, the side it goes alternating, the
        // donut struck from on the far side of it
        double[] here = new double[3];
        double[] there = new double[3];
        double[] dn = new double[6];
        double lastSide = 0;
        for (int i = 0; i < air.length; i++) {
            com.hexhaki.piece.mochi.MochiDraw.lotusBody(air[i], 0, 1, here);
            com.hexhaki.piece.mochi.MochiDraw.lotusBody(air[i] + com.hexhaki.piece.mochi.MochiDraw.LOTUS_CARRY, 0, 1, there);
            double moved = Math.sqrt((there[0] - here[0]) * (there[0] - here[0]) + (there[1] - here[1]) * (there[1] - here[1])
                + (there[2] - here[2]) * (there[2] - here[2]));
            Check.that(here[1] > 9.0 && moved > 2.5 && moved / com.hexhaki.piece.mochi.MochiDraw.LOTUS_CARRY > 0.8,
                "Lotus: blow " + i + " in the air carries the body fast across (" + moved + " blocks)");
            double side = there[0] - here[0];
            Check.that(i == 0 || side * lastSide < 0, "Lotus: the blows knock the body side to side");
            lastSide = side;
            com.hexhaki.piece.mochi.MochiDraw.lotusDonut(i, 0, 1, dn);
            double gx = here[0] - dn[0];
            double gy = here[1] + 1.0 - dn[1];
            double gz = here[2] - dn[2];
            Check.that(gx * dn[3] + gy * dn[4] + gz * dn[5] > 1.5, "Lotus: blow " + i + "'s donut stands behind the body, its fist driving it on");
        }
        double[] d = com.hexhaki.piece.mochi.MochiDraw.lotusAt(0, 1, new double[3]);
        Check.that(d[0] > 2.0 && d[2] > 0.0, "Lotus: the donut stands at the user's left, a little ahead (facing +z, the left is +x)");
        buzzCut();
        // 3.6.5: stretchier, squishier, more elastic arms: a punch shoots out past
        // its reach and springs back onto it; the dough churns faster
        double most = 0;
        for (double u = 0; u <= 1.0; u += 0.01) {
            most = Math.max(most, com.hexhaki.piece.mochi.MochiDraw.elastic(u));
        }
        Check.that(most > 1.05 && most < 1.25 && Math.abs(com.hexhaki.piece.mochi.MochiDraw.elastic(1.0) - 1.0) < 1.0E-9
            && com.hexhaki.piece.mochi.MochiArt.CHURN >= 0.1, "Mochi: the arms overshoot and spring back (" + most + "), the dough alive");
        // 3.6.4 (the Dough base, the V2 awakened): M turns the Awakening on; its kit, the reference's DoughV2, in the same keys
        java.util.List<com.hexhaki.fruit.FruitMove> awake = com.hexhaki.piece.server.MochiKit.AWAKENED;
        String[] awakeNames = {"Fist", "Grilled Lance", "Elastic Lasso", "Oblivion", "Power Mochi", "Blazing Storm",
            "Scorching Buzz Cut", "Awakening"};
        Check.that(awake.size() == keys.length, "the awakened Mochi keys: eight");
        for (int i = 0; i < keys.length; i++) {
            Check.that(awake.get(i).key().startsWith(keys[i]) && awake.get(i).name().equals(awakeNames[i]), "the awakened Mochi keys: " + keys[i]
                + " is " + awakeNames[i] + " (" + awake.get(i).name() + ")");
            Check.that(awake.get(i).slot() == base.get(i).slot(), "the awakened move takes its base move's key: " + keys[i]);
        }
        for (com.hexhaki.fruit.FruitMove move : com.hexhaki.piece.server.MochiKit.ALL) {
            Check.that(move.cooldown() == null || com.hexhaki.piece.progress.MoveBook.knows(move.cooldown()), "every Mochi move in the book: " + move.name());
        }
        powerMochi();
        // 3.6.8: Scorching Buzz Cut caught too few into the full move; the wheel meets whoever is
        // within its own size and more (they are carried under it until it is let go)
        // 3.6.8: the more it spins, the wider it gets, and the awakened version spins twice more: the whirl a
        // spiral widening every turn, for both; Scorching's two turns more, ending facing the way it began
        double wasReach = 0;
        for (double t = com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT; t < com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL; t += 1.0) {
            double r = com.hexhaki.piece.mochi.MochiDraw.buzzReach(t);
            Check.that(r >= wasReach - 1.0E-9, "Buzz Cut: the whirl widens as it spins, at " + t);
            wasReach = r;
        }
        Check.that(wasReach > 12.0, "Buzz Cut: the whirl ends wide (" + wasReach + ")");
        Check.that(com.hexhaki.piece.mochi.MochiDraw.SCORCH_TURNS == com.hexhaki.piece.mochi.MochiDraw.BUZZ_TURNS + 2
            && Math.abs(com.hexhaki.piece.mochi.MochiDraw.buzzTurn(com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL, com.hexhaki.piece.mochi.MochiDraw.SCORCH_TURNS)
            - 2 * Math.PI * com.hexhaki.piece.mochi.MochiDraw.SCORCH_TURNS) < 1.0E-9 && com.hexhaki.piece.mochi.MochiDraw.SCORCH_CRATER_SCALE >= 1.8
            && com.hexhaki.piece.server.MochiMoves.SCORCH_CRATER > 7.0, "Scorching Buzz Cut: two turns more and a far bigger crater");
        Check.that(com.hexhaki.piece.server.MochiMoves.SCORCH_MEET > com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHEEL + 1.0
            && com.hexhaki.piece.server.MochiMoves.SCORCH_NEAR > com.hexhaki.piece.server.MochiMoves.SCORCH_MEET,
            "Scorching Buzz Cut: the wheel meets whoever is near it, and lets go of none it met");
        // 3.6.6: Grilled Lance's beats (the reference's 1205.gif): the spin, the ink, full; struck, the first blast, then the second far
        // bigger and harder; the ball as big as the reference's (bigger than the torso)
        Check.that(com.hexhaki.piece.mochi.MochiV2.LANCE_SPIN < com.hexhaki.piece.mochi.MochiV2.LANCE_INK
            && com.hexhaki.piece.mochi.MochiV2.LANCE_INK < com.hexhaki.piece.mochi.MochiV2.LANCE_FULL
            && com.hexhaki.piece.mochi.MochiV2.LANCE_FULL < com.hexhaki.piece.mochi.MochiV2.LANCE_MOST,
            "Grilled Lance: the mochi round the hand, the Haki spinning, the ink, the ball full, in order");
        Check.that(com.hexhaki.piece.mochi.MochiV2.LANCE_BOOM > 15 && com.hexhaki.piece.mochi.MochiV2.LANCE_BOOM2 > com.hexhaki.piece.mochi.MochiV2.LANCE_BOOM + 15
            && com.hexhaki.piece.mochi.MochiV2.LANCE_BOOM2_SIZE > com.hexhaki.piece.mochi.MochiV2.LANCE_BOOM_SIZE
            && com.hexhaki.piece.server.MochiMoves.LANCE_BOOM2_HURT > com.hexhaki.piece.server.MochiMoves.LANCE_BOOM_HURT,
            "Grilled Lance: it burns in them, explodes, then explodes again far bigger (\"explodes after a few seconds\")");
        Check.that(com.hexhaki.piece.mochi.MochiV2.LANCE_BALL >= 0.6, "Grilled Lance: the ball bigger than the torso (the reference's frame 30)");
        // 3.6.6: Elastic Lasso (the reference: thrown "at an opponent to bring them towards the user, allowing itself as a combo extender"):
        // whirled, thrown, caught, yanked in, in the reference's beats; it reaches far, lands them in front of the user and holds them a moment
        Check.that(com.hexhaki.piece.mochi.MochiV2.LASSO_THROW >= 6 && com.hexhaki.piece.mochi.MochiV2.LASSO_SHOOT <= 4
            && com.hexhaki.piece.mochi.MochiV2.LASSO_PULL >= 5 && com.hexhaki.piece.mochi.MochiV2.LASSO_REACH >= 12.0,
            "Elastic Lasso: whirled, shot out fast, yanked in, far reaching");
        Check.that(com.hexhaki.piece.server.MochiMoves.LASSO_LAND > 1.0 && com.hexhaki.piece.server.MochiMoves.LASSO_LAND < 2.5
            && com.hexhaki.piece.server.MochiMoves.LASSO_STUN >= 10, "Elastic Lasso: they land in front of the user, held a moment (a combo extender)");
        double lassoMost = 0;
        for (double t = 0; t <= com.hexhaki.piece.mochi.MochiV2.LASSO_SHOOT; t += 0.1) {
            lassoMost = Math.max(lassoMost, com.hexhaki.piece.mochi.MochiV2.lassoOut(t, true));
        }
        Check.that(lassoMost > 1.03 && com.hexhaki.piece.mochi.MochiV2.lassoOut(20.0, false) < 1.0E-6,
            "Elastic Lasso: the band shoots past its reach and springs back (the mochi alive); a miss goes back into the hand");
        // 3.6.6: Oblivion (the reference: "User stomps the ground, sending a surge of mochi in its path with low range, grabbing the opponent
        // and exploding on them if caught"): its beats in order, a low range, walls round the one held, the burst harder than the grab
        Check.that(com.hexhaki.piece.mochi.MochiV2.OBL_STOMP < com.hexhaki.piece.mochi.MochiV2.OBL_SURGE
            && com.hexhaki.piece.mochi.MochiV2.OBL_SURGE < com.hexhaki.piece.mochi.MochiV2.OBL_GRAB
            && com.hexhaki.piece.mochi.MochiV2.OBL_GRAB < com.hexhaki.piece.mochi.MochiV2.OBL_BREAK
            && com.hexhaki.piece.mochi.MochiV2.OBL_BREAK < com.hexhaki.piece.mochi.MochiV2.OBL_BURST,
            "Oblivion: the stomp, the surge, the grab, the walls breaking, the burst, in order");
        Check.that(com.hexhaki.piece.mochi.MochiV2.OBL_RANGE <= 10.0 && com.hexhaki.piece.mochi.MochiV2.OBL_WALL > 1.5
            && com.hexhaki.piece.server.MochiMoves.OBL_BURST_HURT > com.hexhaki.piece.server.MochiMoves.OBL_GRAB_HURT,
            "Oblivion: a low range, walls round the one held, the burst the harder blow");
        // 3.6.6: Blazing Storm (the reference: "6 Haki coloured flaming dough arms that barrage the opponent violently, ending with a final
        // strike"): six arms, a barrage, then all six out at once, then the explosion; each arm jabs out and back again and again
        Check.that(com.hexhaki.piece.mochi.MochiV2.STORM_ARMS == 6 && com.hexhaki.piece.mochi.MochiV2.STORM_FORM < com.hexhaki.piece.mochi.MochiV2.STORM_BARRAGE
            && com.hexhaki.piece.mochi.MochiV2.STORM_BARRAGE < com.hexhaki.piece.mochi.MochiV2.STORM_LAST
            && com.hexhaki.piece.mochi.MochiV2.STORM_LAST < com.hexhaki.piece.mochi.MochiV2.STORM_BOOM, "Blazing Storm: six arms, the barrage, the last strike, the explosion");
        for (int i = 0; i < 6; i++) {
            int jabs = 0;
            boolean wasOut = false;
            for (double t = com.hexhaki.piece.mochi.MochiV2.STORM_FORM; t <= com.hexhaki.piece.mochi.MochiV2.STORM_BARRAGE; t += 0.25) {
                boolean out = com.hexhaki.piece.mochi.MochiV2.stormOut(i, t) > 0.9;
                if (out && !wasOut) {
                    jabs++;
                }
                wasOut = out;
            }
            Check.that(jabs >= 10, "Blazing Storm: arm " + i + " jabs again and again (" + jabs + ")");
            Check.that(com.hexhaki.piece.mochi.MochiV2.stormOut(i, com.hexhaki.piece.mochi.MochiV2.STORM_LAST + 4) > 0.95,
                "Blazing Storm: every arm fully out in the last strike");
        }
    }

    /**
     * 3.6.6: Power Mochi's beats (the reference's Power Dough: "two dough donuts with coated haki flaming fists for ~20 seconds that will
     * act as your new and improved M1s with increased range"): out about 20 s; one donut at each side of the user, about head high; the
     * left click their punches, longer than the Mochi Punch, one donut then the other, each fist back in its hole before that donut
     * punches again; a punch shoots out past its reach, springs back and is drawn in by its end.
     */
    static void powerMochi() {
        Check.that(com.hexhaki.piece.mochi.MochiV2.POWER_TICKS == 400, "Power Mochi: out 20 seconds (the reference's ~20)");
        Check.that(com.hexhaki.piece.mochi.MochiV2.POWER_REACH > 6.0, "Power Mochi: its punches reach further than the Mochi Punch's");
        Check.that(2 * com.hexhaki.piece.server.MochiMoves.POWER_EVERY >= com.hexhaki.piece.mochi.MochiV2.POWER_LIFE
            && com.hexhaki.piece.server.MochiMoves.POWER_EVERY < com.hexhaki.piece.mochi.MochiV2.POWER_LIFE,
            "Power Mochi: the donuts take turns, each fist back in its hole before its donut punches again");
        double[] right = com.hexhaki.piece.mochi.MochiV2.powerAt(0, 0.0, 0.0, new double[3]);
        double[] left = com.hexhaki.piece.mochi.MochiV2.powerAt(1, 0.0, 0.0, new double[3]);
        // facing +z (yaw 0) the right is -x
        Check.that(right[0] < -1.0 && left[0] > 1.0 && Math.abs(right[2]) < 0.5 && Math.abs(left[2]) < 0.5,
            "Power Mochi: a donut at each side of the user (the reference's frame 30)");
        Check.that(right[1] > 1.5 && right[1] < 2.1 && left[1] > 1.5 && left[1] < 2.1, "Power Mochi: the donuts hang about head high");
        double most = 0;
        for (double t = 0; t <= com.hexhaki.piece.mochi.MochiV2.POWER_LIFE; t += 0.25) {
            most = Math.max(most, com.hexhaki.piece.mochi.MochiV2.powerOut(t));
        }
        Check.that(most > 1.03 && com.hexhaki.piece.mochi.MochiV2.powerOut(com.hexhaki.piece.mochi.MochiV2.POWER_LIFE) < 1.0E-6
            && com.hexhaki.piece.mochi.MochiV2.powerOut(com.hexhaki.piece.mochi.MochiV2.POWER_OUT) > 0.95,
            "Power Mochi: a punch shoots out past its reach and is drawn back in by its end (the mochi alive)");
    }

    /**
     * 3.6.3: Buzz Cut Mochi's beats (the reference's Buzzcut and its show clip): the beats in order; the whirl level and round the user
     * (a horizontal whirl), ending where it began; the arm shot up to an enormous length overhead, then slammed far ahead with the ones caught under the ball
     * on the ground; the cutscene camera never inside the rubble the slam heaves up; the torn ground a close double row.
     */
    static void buzzCut() {
        Check.that(com.hexhaki.piece.mochi.MochiDraw.BUZZ_UNROLL < com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT < com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL < com.hexhaki.piece.mochi.MochiDraw.BUZZ_RAISED
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_RAISED < com.hexhaki.piece.mochi.MochiDraw.BUZZ_DOWN
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_DOWN < com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM < com.hexhaki.piece.mochi.MochiDraw.BUZZ_BACK
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_BACK < com.hexhaki.piece.mochi.MochiDraw.BUZZ_END,
            "Buzz Cut: unroll, the blow, the whirl, raised, a beat, the slam, the arm back, in order");
        double[] arm = new double[8];
        for (double t = com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT; t < com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL; t += 1.0) {
            com.hexhaki.piece.mochi.MochiDraw.buzzArm(t, 0, 0, 0, 0.0, arm);
            Check.that(Math.abs(arm[4]) < 0.35, "Buzz Cut: the whirl is level (a horizontal whirl), at " + t);
            double[] at = com.hexhaki.piece.mochi.MochiDraw.buzzStuck(t, 0, 0, 0, 0, 0.0, new double[3]);
            Check.that(at[1] > 0.5, "Buzz Cut: the one caught is carried off the ground on the ball as it whirls, at " + t);
        }
        // 4.8.7: the one caught was carried behind the ball, not in front of it; round the whole whirl the
        // one caught is on the ball's leading face (the way the ball goes), never its trailing one
        double[] next = new double[8];
        for (double t = com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT + 1; t < com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL - 1; t += 1.0) {
            com.hexhaki.piece.mochi.MochiDraw.buzzArm(t, 0, 0, 0, 0.0, arm);
            com.hexhaki.piece.mochi.MochiDraw.buzzArm(t + 0.3, 0, 0, 0, 0.0, next);
            double cx = arm[0] + arm[3] * arm[6];
            double cy = arm[1] + arm[4] * arm[6];
            double cz = arm[2] + arm[5] * arm[6];
            double vx = next[0] + next[3] * next[6] - cx;
            double vy = next[1] + next[4] * next[6] - cy;
            double vz = next[2] + next[5] * next[6] - cz;
            double[] at = com.hexhaki.piece.mochi.MochiDraw.buzzStuck(t, 0, 0, 0, 0, 0.0, new double[3]);
            double dx = at[0] - cx;
            double dy = at[1] + 0.9 - cy;
            double dz = at[2] - cz;
            double lead = (dx * vx + dy * vy + dz * vz) / Math.max(1.0E-9, Math.sqrt(dx * dx + dy * dy + dz * dz) * Math.sqrt(vx * vx + vy * vy + vz * vz));
            Check.that(lead > 0.9, "Buzz Cut: the one caught leads the ball round the whirl (in front, not behind), at " + t + " (" + lead + ")");
        }
        Check.that(Math.abs(com.hexhaki.piece.mochi.MochiDraw.buzzTurn(com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL)
            - 2 * Math.PI * com.hexhaki.piece.mochi.MochiDraw.BUZZ_TURNS) < 1.0E-9 && com.hexhaki.piece.mochi.MochiDraw.BUZZ_TURNS >= 3.0,
            "Buzz Cut: whirled round whole turns, ending facing the way it began");
        com.hexhaki.piece.mochi.MochiDraw.buzzArm(com.hexhaki.piece.mochi.MochiDraw.BUZZ_RAISED, 0, 0, 0, 0.0, arm);
        Check.that(arm[4] > 0.95 && arm[6] > 15.0, "Buzz Cut: raised straight up to an insane length overhead (" + arm[6] + ")");
        com.hexhaki.piece.mochi.MochiDraw.buzzArm(com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 0, 0, 0, 0.0, arm);
        double bx = arm[0] + arm[3] * arm[6];
        double bz = arm[2] + arm[5] * arm[6];
        double[] under = com.hexhaki.piece.mochi.MochiDraw.buzzStuck(com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 0, 0, 0, 0, 0.0, new double[3]);
        Check.that(bz > 12.0 && Math.hypot(under[0] - bx, under[2] - bz) < 0.5 && under[1] == 0.0,
            "Buzz Cut: slammed far ahead, the one caught on the ground under the ball (under the forearm)");
        // 3.6.4: the heavy end always comes after the elastic part: the band bows toward where the arm is going
        // (the heavy ball trailing), never back against it; it hangs under the straight way in the slam and stays over the ground
        double[] bend = new double[4];
        double[] was = new double[8];
        for (double t = com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT + 2; t < com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM; t += 1.0) {
            com.hexhaki.piece.mochi.MochiDraw.buzzArm(t, 0, 0, 0, 0.0, arm);
            com.hexhaki.piece.mochi.MochiDraw.buzzArm(t - 1.5, 0, 0, 0, 0.0, was);
            com.hexhaki.piece.mochi.MochiDraw.buzzBend(t, 0.0, bend);
            double moving = (arm[3] - was[3]) * bend[0] + (arm[4] - was[4]) * bend[1] + (arm[5] - was[5]) * bend[2];
            Check.that(moving >= -1.0E-9, "Buzz Cut: the band bows the way the arm goes, the ball trailing, at " + t);
            double middle = arm[1] + arm[4] * arm[6] * 0.5 + bend[1] * bend[3];
            Check.that(middle > 0.2, "Buzz Cut: the band's middle over the ground, at " + t + " (" + middle + ")");
        }
        com.hexhaki.piece.mochi.MochiDraw.buzzBend(com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM + 2, 0.0, bend);
        Check.that(bend[1] < -0.5 && bend[3] > 0.3, "Buzz Cut: after the slam the band hangs under the straight way to the ball");
        Check.that(com.hexhaki.piece.mochi.MochiDraw.BUZZ_TILE_GAP <= 0.7 && com.hexhaki.piece.mochi.MochiDraw.BUZZ_TILES >= 80.0
            && com.hexhaki.piece.mochi.MochiDraw.BUZZ_PATH_MOST * com.hexhaki.piece.mochi.MochiDraw.BUZZ_TILE_GAP
            >= com.hexhaki.piece.mochi.MochiDraw.BUZZ_ROLL * com.hexhaki.piece.mochi.MochiDraw.BUZZ_SPEED,
            "Buzz Cut: the torn ground a close double row lying for seconds, the whole longest roll of it kept");
    }

    /**
     * 3.5.2: Sky Walk reworked from two constant lines holding the body up into a climb like stairs while Space is held, leaps from
     * one string to another further away, and a swing from string to string: held forward, swings one string at a time
     * hold their height and carry the body far and fast (never past the game's movement check), each let go ahead of its anchor; a leap
     * lands where it aims; a climb's step rises a step; a string never yanks the body in nor swings the feet into the ground.
     * 3.8.0: the Ito Ito no Mi's swing never stops nor loses its momentum: {@link #skyRun} runs client/ito/SkyRoad.drive's swing, let go and flight with its numbers: held forward it builds to its
     * speed and holds it (sprinting faster); a moment off the keys or a turn keeps the speed; let go of the keys, it coasts on for swings
     * and only then hangs; a string snapping taut keeps the speed; the swings keep clear of the ground; a wall stops only what it blocks.
     */
    static void skyRoad() {
        double cruise = 30 + com.hexhaki.piece.ito.SkyPhysics.GRIP;
        SkyStats held = skyRun(400, t -> 0.0, false, 30.0, Double.NaN, -1);
        Check.that(held.swings >= 10 && held.z > 300, "Sky Road: swinging carries the body far: " + held.swings + " swings, " + held.z
            + " blocks in 20 s");
        Check.that(held.low > cruise - 5 && held.high < cruise + 6, "Sky Road: a swing holds its height: " + held.low + " to " + held.high);
        Check.that(held.fastest <= com.hexhaki.piece.ito.SkyPhysics.TOP + 1.0E-9 && com.hexhaki.piece.ito.SkyPhysics.TOP < 3.0,
            "Sky Road: never faster than the movement check allows");
        Check.that(held.hangs == 0 && held.lateSpeed > 0.85, "Sky Road: held forward the swings keep their speed: " + held.lateSpeed);
        SkyStats sprint = skyRun(400, t -> 0.0, true, 30.0, Double.NaN, -1);
        Check.that(sprint.lateSpeed > held.lateSpeed + 0.15, "Sky Road: sprinting swings faster: " + sprint.lateSpeed + " against "
            + held.lateSpeed);
        // a moment off the keys (half a second every three) or a steady turn: no speed lost, never a hang
        SkyStats blink = skyRun(400, t -> t % 60 >= 50 ? Double.NaN : 0.0, false, 30.0, Double.NaN, -1);
        Check.that(blink.hangs == 0 && blink.lateSpeed > held.lateSpeed * 0.92, "Sky Road: a moment off the keys keeps the momentum: "
            + blink.lateSpeed + " against " + held.lateSpeed);
        SkyStats turn = skyRun(400, t -> t * 0.5, false, 30.0, Double.NaN, -1);
        Check.that(turn.hangs == 0 && turn.lateSpeed > held.lateSpeed * 0.92, "Sky Road: turning keeps the momentum: " + turn.lateSpeed);
        // let go of the keys: it coasts on string after string, slowing a little a swing, and only then hangs by one hand
        SkyStats coast = skyRun(900, t -> t < 200 ? 0.0 : Double.NaN, false, 30.0, Double.NaN, 200);
        Check.that(coast.swingsAfter >= 5 && coast.speedAfter[2] > coast.speedAfter[0] * 0.7, "Sky Road: off the keys the run coasts on: "
            + coast.swingsAfter + " swings, " + coast.speedAfter[0] + " then " + coast.speedAfter[2]);
        Check.that(coast.hangs == 1 && coast.end < com.hexhaki.piece.ito.SkyPhysics.CARRY, "Sky Road: a spent coast hangs by one hand");
        // off a start a block over the ground the swings rise clear of it and never touch it
        SkyStats low = skyRun(400, t -> 0.0, false, 1.2, 0.0, -1);
        Check.that(low.grounded == 0 && low.lowFeetLate >= com.hexhaki.piece.ito.SkyPhysics.CLEAR - 0.5,
            "Sky Road: the swings keep clear of the ground: the feet " + low.lowFeetLate + " over it at the least");
        // a slack string snapping taut (the body past its anchor, plunging on out to the end of it) keeps the speed and lands the grip on
        // its string
        double[] ah = {0, 0, 0};
        double[] hh = {3, -8.5, 0};
        double[] vh = {1.2, -0.8, 0.0};
        double fall = 0.8 + com.hexhaki.piece.ito.SkyPhysics.GRAVITY;
        double speed0 = Math.sqrt(1.44 + fall * fall);
        com.hexhaki.piece.ito.SkyPhysics.swing(hh, vh, ah, 9.5, new double[3], 1.0, true);
        double sp = Math.sqrt(vh[0] * vh[0] + vh[1] * vh[1] + vh[2] * vh[2]);
        double on = Math.sqrt((hh[0] + vh[0]) * (hh[0] + vh[0]) + (hh[1] + vh[1]) * (hh[1] + vh[1]) + (hh[2] + vh[2]) * (hh[2] + vh[2]));
        Check.that(Math.abs(sp - speed0) < 1.0E-6 && Math.abs(on - 9.5) < 1.0E-6, "Sky Road: a string snapping taut keeps the speed: "
            + sp + " of " + speed0 + ", on the string at " + on);
        double[] vp = {1.2, -0.8, 0.0};
        double[] hp = {3, -8.5, 0};
        com.hexhaki.piece.ito.SkyPhysics.swing(hp, vp, ah, 9.5, new double[3], 1.0);
        Check.that(Math.sqrt(vp[0] * vp[0] + vp[1] * vp[1]) < sp - 0.4, "Sky Road: (the plain projection, the hang's, loses it)");
        // the next swing's way: a turn leans it toward the drift; keys against the drift still win; no key, on along the drift or none
        double[] w = new double[2];
        Check.that(com.hexhaki.piece.ito.SkyPhysics.way(1, 0, 0, 1.0, w) && w[0] > 0.6 && w[1] > 0.3 && w[1] < 0.8,
            "Sky Road: a turn bends the run round");
        Check.that(com.hexhaki.piece.ito.SkyPhysics.way(0, -1, 0, 1.0, w) && w[1] < -0.9, "Sky Road: the keys against the drift turn it back");
        Check.that(com.hexhaki.piece.ito.SkyPhysics.way(0, 0, 0.8, 0, w) && w[0] > 0.999, "Sky Road: no key, the momentum carries it on");
        Check.that(!com.hexhaki.piece.ito.SkyPhysics.way(0, 0, 0.2, 0, w), "Sky Road: no key and slow, it hangs");
        // a wall stops only the way it blocks
        Check.that(com.hexhaki.piece.ito.SkyPhysics.slide(0.9, 0.0) == 0.0 && com.hexhaki.piece.ito.SkyPhysics.slide(0.7, 0.7) == 0.7,
            "Sky Road: a wall stops only the way it blocks, the body slides on along it");
        Check.that(com.hexhaki.piece.server.ItoMoves.SKY_MOST > 20 * 60 * 60 * 24, "Sky Road: no time limit");
        // near the ground the anchor is raised so the swing's bottom keeps the feet off it
        double[] an = new double[5];
        double[] g = {0, 3.5, 0};
        com.hexhaki.piece.ito.SkyPhysics.anchor(g, 1, 0, 0.5, 0.0, 3.5, 0.0, an);
        Check.that(an[1] - an[3] >= com.hexhaki.piece.ito.SkyPhysics.GRIP + com.hexhaki.piece.ito.SkyPhysics.CLEAR - 1.0E-9,
            "Sky Road: a swing's bottom keeps the feet off the ground");
        // low over the ground the string catches long and reels the body up to it, a little a tick
        Check.that(an[4] > an[3] && com.hexhaki.piece.ito.SkyPhysics.reel(an[4], an[3]) == an[4] - com.hexhaki.piece.ito.SkyPhysics.PULL,
            "Sky Road: low down the string reels the body up, never snapping it");
        // a leap lands on the string it aims at
        double[] from = {5, 40, -3};
        double[] at = new double[3];
        double[] lv = new double[3];
        com.hexhaki.piece.ito.SkyPhysics.leap(from, 30, -15, at, lv);
        for (int t = 0; t < com.hexhaki.piece.ito.SkyPhysics.LEAP_TICKS; t++) {
            from[0] += lv[0];
            from[1] += lv[1];
            from[2] += lv[2];
            com.hexhaki.piece.ito.SkyPhysics.fly(lv, com.hexhaki.piece.ito.SkyPhysics.FLY_GRAVITY);
        }
        Check.that(Math.abs(from[0] - at[0]) < 0.05 && Math.abs(from[1] - at[1]) < 0.05 && Math.abs(from[2] - at[2]) < 0.05,
            "Sky Road: a leap lands where it aims");
        Check.that(Math.hypot(at[0] - 5, at[2] + 3) > 10.0, "Sky Road: a leap reaches a string further away");
        // a climbing step rises a step
        double up = 0;
        double[] sv = new double[3];
        for (int k = 0; k < com.hexhaki.piece.ito.SkyPhysics.STEP_TICKS; k++) {
            com.hexhaki.piece.ito.SkyPhysics.step(k, 0, 1, sv);
            up += sv[1];
        }
        Check.that(Math.abs(up - com.hexhaki.piece.ito.SkyPhysics.STEP_RISE) < 1.0E-9, "Sky Road: a step climbs one step");
    }

    /** What {@link #skyRun} saw. */
    static final class SkyStats {
        int swings;
        int hangs;
        int grounded;
        int swingsAfter;
        double z;
        double low = 1.0E9;
        double high = -1.0E9;
        double fastest;
        double lateSpeed;
        double lowFeetLate = 1.0E9;
        double end;
        final double[] speedAfter = new double[3];
    }

    /**
     * A Sky Road run as client/ito/SkyRoad.drive moves one's own body (its swing, let go, flight and next string; the ground at
     * {@code groundY}, NaN for none), from the feet at {@code feet}: {@code key.applyAsDouble(t)} is the yaw the forward key is held
     * toward at tick t (NaN: no key); from {@code letGoAt} on (when given) no key is held any more and the swings after are counted.
     */
    static SkyStats skyRun(int ticks, java.util.function.IntToDoubleFunction key, boolean sprint, double feet, double groundY,
                           int letGoAt) {
        SkyStats st = new SkyStats();
        double[] p = {0, feet, 0};
        double[] v = {0, 0.05, 0.3};
        double[] h = new double[3];
        double[] a = new double[3];
        double[] out = new double[5];
        double[] push = new double[3];
        double[] way = new double[2];
        double cruise = feet + com.hexhaki.piece.ito.SkyPhysics.GRIP;
        double swingX = 0;
        double swingZ = 1;
        double length = 0;
        double target = 0;
        int mode = 2;
        int since = com.hexhaki.piece.ito.SkyPhysics.NEXT_LATEST;
        int ropeAge = 0;
        double sum = 0;
        int counted = 0;
        for (int t = 0; t < ticks; t++) {
            double yaw = key.applyAsDouble(t);
            boolean moving = !Double.isNaN(yaw);
            double wx = moving ? -Math.sin(Math.toRadians(yaw)) : 0.0;
            double wz = moving ? Math.cos(Math.toRadians(yaw)) : 0.0;
            boolean after = letGoAt >= 0 && t >= letGoAt;
            h[0] = p[0];
            h[1] = p[1] + com.hexhaki.piece.ito.SkyPhysics.GRIP;
            h[2] = p[2];
            since++;
            ropeAge++;
            if (mode == 2) {
                com.hexhaki.piece.ito.SkyPhysics.fly(v, com.hexhaki.piece.ito.SkyPhysics.FLY_GRAVITY);
                if (since >= com.hexhaki.piece.ito.SkyPhysics.NEXT_LATEST || since >= com.hexhaki.piece.ito.SkyPhysics.NEXT_SOONEST && v[1] < 0.05) {
                    if (com.hexhaki.piece.ito.SkyPhysics.way(wx, wz, v[0], v[2], way)) {
                        if (!Double.isNaN(groundY)) {
                            cruise = Math.max(cruise, com.hexhaki.piece.ito.SkyPhysics.floor(groundY));
                        }
                        com.hexhaki.piece.ito.SkyPhysics.anchor(h, way[0], way[1], Math.hypot(v[0], v[2]), 0.5, cruise, groundY, out);
                        swingX = way[0];
                        swingZ = way[1];
                        length = out[4];
                        target = out[3];
                        mode = 1;
                        st.swings++;
                        if (after) {
                            if (st.swingsAfter < 3) {
                                st.speedAfter[st.swingsAfter] = Math.hypot(v[0], v[2]);
                            }
                            st.swingsAfter++;
                        }
                    } else {
                        com.hexhaki.piece.ito.SkyPhysics.hangAnchor(h, v[0], v[2], out);
                        length = out[3];
                        target = out[3];
                        mode = 0;
                        st.hangs++;
                    }
                    a[0] = out[0];
                    a[1] = out[1];
                    a[2] = out[2];
                    ropeAge = 0;
                    since = 0;
                }
            } else if (ropeAge < com.hexhaki.piece.ito.SkyPhysics.THROW) {
                com.hexhaki.piece.ito.SkyPhysics.fly(v, com.hexhaki.piece.ito.SkyPhysics.FLY_GRAVITY);
            } else if (mode == 1) {
                double pump = moving ? com.hexhaki.piece.ito.SkyPhysics.pump(v, sprint) : 0.0;
                push[0] = wx * pump;
                push[2] = wz * pump;
                length = com.hexhaki.piece.ito.SkyPhysics.reel(length, target);
                com.hexhaki.piece.ito.SkyPhysics.swing(h, v, a, length, push, com.hexhaki.piece.ito.SkyPhysics.SWING_DRAG, true);
                if (com.hexhaki.piece.ito.SkyPhysics.letGo(h, a, v, swingX, swingZ)) {
                    Check.that((h[0] - a[0]) * swingX + (h[2] - a[2]) * swingZ > 0.0, "Sky Road: a swing lets go ahead of its anchor");
                    if (com.hexhaki.piece.ito.SkyPhysics.kicks(v, moving, sprint)) {
                        com.hexhaki.piece.ito.SkyPhysics.kick(v);
                    }
                    mode = 2;
                    since = 0;
                } else if (!moving && com.hexhaki.piece.ito.SkyPhysics.spent(h, a, v, swingX, swingZ)) {
                    mode = 0;
                    st.hangs++;
                }
                Check.that(since < 80, "Sky Road: every swing lets go");
            } else {
                com.hexhaki.piece.ito.SkyPhysics.swing(h, v, a, length, new double[3], com.hexhaki.piece.ito.SkyPhysics.HANG_DRAG);
            }
            p[0] += v[0];
            p[1] += v[1];
            p[2] += v[2];
            if (!Double.isNaN(groundY) && p[1] <= groundY) {
                st.grounded++;
                p[1] = groundY;
                v[1] = Math.max(0.0, v[1]);
            }
            st.fastest = Math.max(st.fastest, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]));
            if (t >= 100) {
                st.low = Math.min(st.low, p[1] + com.hexhaki.piece.ito.SkyPhysics.GRIP);
                st.high = Math.max(st.high, p[1] + com.hexhaki.piece.ito.SkyPhysics.GRIP);
                if (!Double.isNaN(groundY)) {
                    st.lowFeetLate = Math.min(st.lowFeetLate, p[1] - groundY);
                }
                if (!after) {
                    sum += Math.hypot(v[0], v[2]);
                    counted++;
                }
            }
        }
        st.z = Math.hypot(p[0], p[2]);
        st.lateSpeed = counted > 0 ? sum / counted : 0.0;
        st.end = Math.hypot(v[0], v[2]);
        return st;
    }

    /**
     * 3.5.4: the Birdcage froze those inside and forced them to the middle; they move freely at all times, and those who touch the cage
     * take its damage and are pushed along with it, free only at the end after the full damage: away from the wall a body is left alone (its own movement kept), standing or closing; at the
     * wall it slides along it as it likes, only its push through the wall taken away, and the closing wall sweeps it in at least as fast
     * as the wall comes.
     */
    static void birdcage() {
        double sweep = 0.12;
        Check.that(com.hexhaki.piece.server.ItoMoves.cageShove(1, 0, 0, -6.0, 0.3, 0.0, -0.2, true, sweep) == null
            && com.hexhaki.piece.server.ItoMoves.cageShove(1, 0, 0, -6.0, 0.3, 0.0, -0.2, true, 0.0) == null,
            "Birdcage: inside, away from its strings, a body moves freely (no pull to the middle)");
        double[] v = com.hexhaki.piece.server.ItoMoves.cageShove(1, 0, 0, -0.5, 0.4, 0.0, 0.25, true, sweep);
        Check.that(v != null && v[0] <= -(com.hexhaki.piece.server.ItoMoves.CAGE_PUSH + sweep) + 1.0E-9 && Math.abs(v[2] - 0.25) < 1.0E-9,
            "Birdcage: touching the closing wall, swept in with it, still free to slide along it");
        double[] w = com.hexhaki.piece.server.ItoMoves.cageShove(1, 0, 0, -0.5, -0.3, 0.0, 0.0, true, sweep);
        Check.that(w != null && w[0] < -0.3, "Birdcage: moving away from the wall, a body keeps its own speed");
        double[] o = com.hexhaki.piece.server.ItoMoves.cageShove(1, 0, 0, 0.6, -0.4, 0.0, 0.0, false, 0.0);
        Check.that(o != null && o[0] >= com.hexhaki.piece.server.ItoMoves.CAGE_PUSH - 1.0E-9, "Birdcage: outside, kept out");
    }
}
