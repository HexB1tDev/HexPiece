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

import com.hexhaki.piece.fleet.MiniJson;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.ui.HealthBarView;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.MasteriesView;
import com.hexhaki.piece.ui.UiCanvas;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 5.5.7: the owner's Progression list, phase 1: the levels and their points (progress/ProgressRules), the attributes' effects, the
 * config (progress/ProgressConfig: written, read back, overridden, clamped), the fruit moves' keys and their points, the Masteries page
 * and the health bar (their boxes), and the wiring (every hook the attributes and the XP need).
 */
public final class ProgressTests {
    private ProgressTests() {
    }

    public static void main(String[] args) throws Exception {
        ProgressConfig.use(null);
        levels();
        effects();
        config();
        fruitKeys();
        ranks();
        alert();
        page();
        bar();
        wiring();
        Check.done("ProgressTests");
    }

    /** XP to the next level grows; a level gives a point; gains roll over levels and stop at the top; 350 is a long road. */
    static void levels() {
        long previous = 0;
        for (int l = 1; l < 500; l++) {
            long next = ProgressRules.toNext(l);
            Check.that(next > previous, "each level asks more than the last (" + l + ")");
            previous = next;
        }
        Check.that(ProgressRules.points(1) == 0 && ProgressRules.points(2) == 1 && ProgressRules.points(350) == 349, "a point a level, none at 1");
        long[] g = ProgressRules.gain(1, 0, ProgressRules.total(5) + 3);
        Check.that(g[0] == 5 && g[1] == 3, "XP rolls over several levels: " + g[0] + " " + g[1]);
        g = ProgressRules.gain(1, 0, Long.MAX_VALUE / 4);
        Check.that(g[0] == ProgressConfig.get().maxLevel && g[1] == 0, "never past the highest level");
        g = ProgressRules.gain(10, 5, 0);
        Check.that(g[0] == 10 && g[1] == 5, "no XP, no change");
        // the owner: "Progression should deliberately be grindy": level 25 in hours, 350 in a long campaign (per hour of ~10,000 XP)
        Check.that(ProgressRules.total(25) > 5_000 && ProgressRules.total(25) < 20_000, "level 25: " + ProgressRules.total(25) + " XP");
        Check.that(ProgressRules.total(100) > 150_000, "level 100: " + ProgressRules.total(100) + " XP");
        Check.that(ProgressRules.total(350) > 5_000_000, "level 350: " + ProgressRules.total(350) + " XP");
    }

    /** Every attribute's effect grows with its points and levels off below its most (no runaway stacking). */
    static void effects() {
        ProgressConfig c = ProgressConfig.get();
        double[] last = new double[14];
        for (int p = 0; p <= 2000; p += 5) {
            double[] now = {ProgressRules.reduction(p), ProgressRules.knockback(p), ProgressRules.combat(p), ProgressRules.armament(p),
                ProgressRules.guard(p), ProgressRules.durability(p), ProgressRules.dodge(p), ProgressRules.catchArrow(p), ProgressRules.senseRange(p),
                ProgressRules.conquerorRange(p), ProgressRules.conquerorStun(p), ProgressRules.fruit(p), ProgressRules.workSpeed(p), ProgressRules.luck(p)};
            for (int i = 0; i < now.length; i++) {
                Check.that(now[i] >= last[i] - 1e-12, "effect " + i + " never falls as points grow (" + p + ")");
                last[i] = now[i];
            }
            Check.that(ProgressRules.reduction(p) <= c.enduranceReduction + 1e-9 && ProgressRules.combat(p) <= 1 + c.combatBonus + 1e-9
                && ProgressRules.fruit(p) <= 1 + c.fruitBonus + 1e-9 && ProgressRules.dodge(p) <= c.visualDodge + 1e-9
                && ProgressRules.knockback(p) <= c.enduranceKnockbackMax + 1e-9, "each levels off under its most (" + p + ")");
        }
        Check.that(ProgressRules.combat(0) == 1.0 && ProgressRules.fruit(0) == 1.0 && ProgressRules.reduction(0) == 0.0
            && ProgressRules.health(0) == 0.0, "no points, no change");
        Check.near(ProgressRules.health(1), c.vitalityHealth, 0.01 * c.vitalityHealth, "Vitality: the first point its health");
        Check.that(ProgressRules.health(10) > 9.5 * c.vitalityHealth, "Vitality: early points nearly their full health each");
        for (int p = 0; p <= c.maxLevel; p += 50) {
            Check.that(20.0 + ProgressRules.health(p) <= 1024.0, "Vitality never past Minecraft's most health, 1024 (" + p + " points)");
        }
        Check.that(ProgressRules.health(ProgressRules.points(c.maxLevel)) > 0.99 * c.vitalityMost, "Vitality reaches its most by the top");
        for (Attribute a : Attribute.values()) {
            Check.that(!ProgressRules.effect(a, 0).isEmpty() && !ProgressRules.effect(a, 50).equals(ProgressRules.effect(a, 0)),
                a + ": its effect said, and it changes with points");
            Check.that(Attribute.byOrdinal(a.ordinal()) == a, a + " by its ordinal");
        }
        Check.that(Attribute.values().length == 8 && Attribute.byOrdinal(8) == null && Attribute.byOrdinal(-1) == null, "the owner's eight");
    }

    /** The file: the defaults written read back the same; a value set is taken, a wrong one clamped, an unknown one ignored. */
    static void config() {
        ProgressConfig d = new ProgressConfig();
        ProgressConfig back = ProgressConfig.read(MiniJson.parse(d.write()));
        Check.that(back.write().equals(d.write()), "the defaults written and read back are the same");
        Check.that(d.maxLevel == 5000, "the owner's highest level, 5,000");
        ProgressConfig old = ProgressConfig.read(MiniJson.parse("{\"levels\": {\"xp_base\": 80, \"max_level\": 500}}"));
        Check.that(old.stale && old.maxLevel == 5000 && old.xpBase == 80, "an older file: its 500 levels raised to 5,000, its own values kept");
        Check.that(!ProgressConfig.read(MiniJson.parse(old.write())).stale && !back.stale, "written again, it is current");
        String text = "{\"version\": 2, \"levels\": {\"xp_base\": 80, \"max_level\": 400}, \"attributes\": {\"vitality_health_per_point\": 3,"
            + " \"endurance_reduction_at_top\": 7}, \"fruit_unlocks\": {\"keys\": {\"X\": 3, \"Q\": 9}, \"awakening\": 60,"
            + " \"moves\": {\"pika\": {\"Amaterasu\": 12}}}, \"xp\": {\"fish\": 9, \"nonsense\": 4}}";
        ProgressConfig c = ProgressConfig.read(MiniJson.parse(text));
        Check.that(c.xpBase == 80 && c.maxLevel == 400 && c.vitalityHealth == 3, "values set are taken");
        Check.that(c.enduranceReduction == 0.95, "a wrong value is clamped (7 to 0.95)");
        Check.that(c.keys.get("X") == 3 && !c.keys.containsKey("Q") && c.awakening == 60, "a key's points set; no key outside Z to M");
        Check.that(c.xp("fish") == 9 && !c.xp.containsKey("nonsense"), "an XP set; an unknown one ignored");
        Check.that(c.fruitPoints("PIKA", "Amaterasu", "C") == 12, "a fruit's own move's points (any case)");
        ProgressConfig again = ProgressConfig.read(MiniJson.parse(c.write()));
        Check.that(again.fruitPoints("PIKA", "Amaterasu", "C") == 12 && again.keys.get("X") == 3, "the overrides written and read back");
        Check.that(ProgressConfig.read(null).write().equals(d.write()) && ProgressConfig.read("x").write().equals(d.write()),
            "no file, or a broken one: the defaults");
    }

    /** The defaults: Z 0, X 5, C 10, V 20, B 30, N 40, M 50 by the key a move sits on; an Awakening last of all (60). */
    static void fruitKeys() {
        ProgressConfig c = new ProgressConfig();
        String[][] cases = {{"Z", "0"}, {"X", "5"}, {"C", "10"}, {"V", "20"}, {"B", "30"}, {"[N]", "40"}, {"[M]", "50"}, {"LMB hold", "0"},
            {"passive", "0"}, {null, "0"}, {"G", "0"}};
        for (String[] k : cases) {
            Check.that(c.fruitPoints("PIKA", "A Move", k[0]) == Integer.parseInt(k[1]), "key " + k[0] + " needs " + k[1]);
        }
        // 6.2.9: an Awakening is the last thing a fruit's leveling unlocks: ten over the most any key needs (M 50), wherever it sits
        Check.that(c.fruitPoints("ITO", "Awakening", "[M]") == 60 && c.fruitPoints("MOCHI", "Mochi Awakening", "Z") == 60,
            "an Awakening needs 60 wherever it sits: after every key's moves");
        c.awakening = 50;
        Check.that(c.fruitPoints("ITO", "Awakening", "[M]") == 60, "an older setting of 50 still leaves it last");
        Check.that("Z".equals(ProgressConfig.key("z")) && ProgressConfig.key("Ctrl+B") == null && ProgressConfig.key("Zoom") == null,
            "a key letter read alone, never a word's first letter");
    }

    static final class Measure implements UiCanvas {
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int depth;

        public void fill(int x0, int y0, int x1, int y1, int argb) {
            if (this.depth == 0) {
                this.minX = Math.min(this.minX, Math.min(x0, x1));
                this.minY = Math.min(this.minY, Math.min(y0, y1));
                this.maxX = Math.max(this.maxX, Math.max(x0, x1));
                this.maxY = Math.max(this.maxY, Math.max(y0, y1));
            }
        }

        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
            this.fill(x0, y0, x1, y1, top);
        }

        public void text(String text, int x, int y, int argb, boolean shadow) {
            if (this.depth == 0) {
                this.fill(x, y, x + this.width(text), y + 8, argb);
            }
        }

        public int width(String text) {
            return text.length() * 6;
        }

        public void face(int x, int y, int size) {
        }

        public void push() {
            this.depth++;
        }

        public void translate(float x, float y) {
        }

        public void scale(float factor) {
        }

        public void pop() {
            this.depth--;
        }
    }

    /** Ranks, the table of what an attribute does, points spread evenly, and a held + putting in more and more. */
    static void ranks() {
        for (Attribute a : Attribute.values()) {
            int cap = ProgressRules.cap(a);
            int last = 0;
            for (int p = 0; p <= cap; p++) {
                int r = ProgressRules.rank(a, p);
                Check.that(r == last || r == last + 1, a + " climbs a rank at a time (" + p + ")");
                last = r;
                double to = ProgressRules.toRank(a, p);
                Check.that(to >= 0.0 && to <= 1.0 && ProgressRules.nextRank(a, p) >= p, a + "'s bar within itself (" + p + ")");
            }
            Check.that(ProgressRules.rank(a, 0) == 0 && ProgressRules.rank(a, 10) == 1 && ProgressRules.toRank(a, 0) == 0.0
                && ProgressRules.nextRank(a, cap) == cap && ProgressRules.toRank(a, cap) == 1.0, a + ": none at nothing, the first at ten, whole at the top");
            Check.that(!ProgressRules.stats(a, 0).isEmpty() && ProgressRules.stats(a, 0).size() <= 3
                && ProgressRules.stats(a, 0).size() == ProgressRules.stats(a, cap).size(), a + ": one to three things it does, always the same");
            Check.that(!ProgressRules.brief(a, 1).equals(ProgressRules.brief(a, 0)), a + ": a first point is seen: " + ProgressRules.brief(a, 1));
            Check.that(MasteriesView.symbol(a) != null, a + " has its symbol");
        }
        boolean[] open = {true, true, true, true, false, false, true, true};
        int[] even = ProgressRules.spread(new int[] {6, 2, 4, 1, 0, 0, 5, 0}, open, 10);
        int sum = 0;
        for (int v : even) {
            sum += v;
        }
        Check.that(sum == 28 && even[4] == 0 && even[5] == 0 && even[0] == 6 && even[7] >= 4 && even[3] >= 4, "the lowest first, none in chains: "
            + java.util.Arrays.toString(even));
        Check.that(java.util.Arrays.equals(ProgressRules.spread(new int[8], new boolean[8], 5), new int[8]), "none open: none spent");
        int most = 0;
        for (long t = 0; t < 6000; t += 90) {
            int n = MasteriesView.heldStep(t);
            Check.that(n >= most, "held longer, never fewer at once");
            most = n;
        }
        Check.that(MasteriesView.heldStep(0) == 1 && most >= 100, "a press puts in one, a long hold a hundred and more at once");
    }

    /** The alert: nothing before or after its time, on the screen at every size, a level's arrows either side of its words. */
    static void alert() {
        for (com.hexhaki.piece.ui.AlertView.Kind kind : com.hexhaki.piece.ui.AlertView.Kind.values()) {
            com.hexhaki.piece.ui.AlertView.Alert a = new com.hexhaki.piece.ui.AlertView.Alert(kind, "OVER", "LEVEL 5000", "+1 point to spend",
                "New quest: Something Long Enough To Matter");
            for (int[] size : new int[][] {{320, 200}, {427, 240}, {960, 540}, {1920, 1080}}) {
                for (double t = -0.2; t < kind.length + 0.4; t += 0.05) {
                    Measure m = new Measure();
                    com.hexhaki.piece.ui.AlertView.draw(m, size[0], size[1], a, t);
                    boolean none = m.minX > m.maxX;
                    Check.that(t >= 0.0 && t <= kind.length || none, kind + ": nothing outside its time");
                    Check.that(none || m.minX >= 0 && m.maxX <= size[0] && m.minY >= 0 && m.maxY <= size[1] * 0.5,
                        kind + " on the top half at " + size[0] + "x" + size[1] + ": " + m.minX + ".." + m.maxX + ", " + m.minY + ".." + m.maxY);
                }
            }
        }
        for (double t = -1.0; t < com.hexhaki.piece.ui.XpView.LENGTH + 1.0; t += 0.05) {
            Measure m = new Measure();
            com.hexhaki.piece.ui.XpView.draw(m, 100, 200, 1_250_000L, 0.2, 1.4, t);
            Check.that(m.minX > m.maxX || m.minX >= 100 && m.maxY <= 200 && m.maxX <= 200, "the XP over the health bar");
        }
    }

    /** The Masteries page: each attribute's row and its + where drawn, the spend buttons, every row above the bottom at every size. */
    static void page() {
        LogbookView.Data data = LogbookView.sample(0, false);
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}, {1920, 1080}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            LogbookView.State s = new LogbookView.State(LogbookView.OVERVIEW);
            MasteriesView.Progress p = data.progress();
            for (Attribute a : Attribute.values()) {
                int i = a.ordinal();
                int[] row = rowBox(l, i);
                Check.that(row[3] <= l.bottom(), "row " + a + " above the bottom at " + size[0] + "x" + size[1]);
                Check.that(("attr:" + i).equals(MasteriesView.at(l, p, s, row[0] + 3, (row[1] + row[3]) / 2.0)), a + "'s row picks it");
                // 5.7.0: a Haki in chains (the sample's Visual and Conqueror) has no seal: its row only
                Check.that((p.locked(a) ? "attr:" : "plus:").concat(String.valueOf(i)).equals(MasteriesView.at(l, p, s, row[2] - 6,
                    (row[1] + row[3]) / 2.0)), a + (p.locked(a) ? " in chains takes no points" : "'s + spends"));
            }
            s.picked = Attribute.FRUIT.ordinal();
            Check.that(LogbookView.at(new Measure(), l, data, s, l.x0() + 1, l.y0() + 1) == null, "nothing in the corner");
            Check.that("attr:-1".equals(MasteriesView.at(l, p, s, l.list()[0] + 10, l.top() + 10)), "the medal: the player at a glance");
            for (Attribute a : Attribute.values()) {
                LogbookView.State one = new LogbookView.State(LogbookView.OVERVIEW);
                one.picked = a.ordinal();
                java.util.Set<String> found = new java.util.TreeSet<>();
                for (int y = l.top(); y < l.bottom(); y += 2) {
                    for (int x = l.detail()[0]; x < l.detail()[1]; x += 2) {
                        String at = MasteriesView.at(l, p, one, x, y);
                        if (at != null) {
                            found.add(at);
                        }
                    }
                }
                Check.that(p.locked(a) ? found.isEmpty() : found.equals(java.util.Set.of("spend:1", "spend:10", "spend:100", "spend:5000",
                    "auto:" + (p.focus() == a.ordinal() ? -1 : a.ordinal()))), a + "'s buttons at " + size[0] + "x" + size[1] + ": " + found);
            }
            MasteriesView.Progress none = new MasteriesView.Progress(p.level(), p.xp(), p.toNext(), p.spent(), 0);
            int[] row = rowBox(l, 0);
            Check.that(("attr:0").equals(MasteriesView.at(l, none, s, row[2] - 6, (row[1] + row[3]) / 2.0)), "no points free: no +");
        }
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            for (int picked = -1; picked < Attribute.values().length; picked++) {
                Measure m = new Measure();
                LogbookView.State s = new LogbookView.State(LogbookView.OVERVIEW);
                s.picked = picked;
                MasteriesView.draw(m, l, data, s, "", 1.0);
                Check.that(m.minX >= l.x0() && m.maxX <= l.x1() && m.minY >= l.y0() && m.maxY <= l.y1() - 22,
                    "the page inside its panel, above its buttons (" + size[0] + "x" + size[1] + ", picked " + picked + "): " + m.maxX + " "
                    + m.maxY);
            }
        }
    }

    /** A row's box as MasteriesView lays it (its at() checked against these). */
    static int[] rowBox(LogbookView.Layout l, int i) {
        return MasteriesView.row(l, i);
    }

    /** The health bar: always the hearts' row's size, whatever the health, level or state. */
    static void bar() {
        for (float most : new float[] {1F, 20F, 40F, 520F, 9999F}) {
            for (int level : new int[] {1, 9, 99, 350, 9999, 100_000}) {
                for (int state = 0; state <= 3; state++) {
                    Measure m = new Measure();
                    HealthBarView.draw(m, 100, 200, most * 0.3F, most, most * 0.1F, level, state, 0.5, 1.0);
                    Check.that(m.minX >= 100 && m.maxX <= 100 + HealthBarView.WIDTH && m.minY >= 200 && m.maxY <= 200 + HealthBarView.HEIGHT,
                        "the bar inside the hearts' row (" + most + ", level " + level + ")");
                }
            }
        }
    }

    /** Every hook in place. */
    static void wiring() throws Exception {
        String src = "src/main/java/com/hexhaki/piece/";
        Check.that(Files.readString(Path.of("patch/PiecePatch.java")).contains("\"com/hexhaki/piece/progress/FruitUnlocks\", \"unlocked\""),
            "the original's fruit lock is Fruit points (PiecePatch)");
        Check.that(read(src + "fleet/FleetServer.java").contains("ProgressServer.repaired(p, ship.health - before)")
            && read(src + "fleet/FleetServer.java").contains("ProgressRules.repairYield(expertise)"), "repairs: XP and Expertise");
        Check.that(read(src + "fleet/FleetShip.java").contains("ProgressServer.sunk(this, by)") && read(src + "fleet/FleetShip.java").contains("st.speed = this.cookSpeed"),
            "a ship sunk: XP; her stoves: her captain's Expertise");
        Check.that(read(src + "treasure/BuriedChest.java").contains("ProgressServer.treasure(finder)"), "a treasure found: XP");
        Check.that(read(src + "server/RobberyServer.java").contains("ProgressServer.robbery(player)"), "a robbery: XP");
        Check.that(read(src + "server/ObservationServer.java").contains("ProgressRules.dodge(") && read(src + "server/ObservationServer.java").contains("catching(player)")
            && read(src + "server/ObservationServer.java").contains("ProgressRules.senseRange("), "Visual: dodge, catch, range");
        Check.that(read(src + "server/ConquerorRelease.java").contains("radius *= range(player)")
            && read(src + "server/ConquerorRelease.java").contains("ProgressRules.conquerorStun(")
            && read(src + "server/ConquerorGust.java").contains("ProgressRules.conquerorPressure(points)"), "Conqueror's: range, stun, pressure");
        Check.that(read(src + "client/HealthBar.java").contains("VanillaGuiOverlay.PLAYER_HEALTH") && read(src + "client/HealthBar.java").contains("event.setCanceled(true)")
            && read(src + "client/HealthBar.java").contains("gui.leftHeight += 10"), "the hearts replaced by the bar, the rows above kept in place");
        String net = read(src + "network/PieceNetwork.java");
        Check.that(net.contains("registerMessage(64, S2CProgress.class") && net.contains("registerMessage(65, C2SProgress.class"), "the messages");
        Check.that(net.contains("registerMessage(79, S2CAlert.class") && read(src + "server/ProgressServer.java").contains("AlertView.Kind.LEVEL")
            && read(src + "client/Alerts.java").contains("registerAboveAll(\"hexpiece_alerts\""), "a level gained: told on the screen");
        String screen = read(src + "client/LogbookScreen.java");
        Check.that(screen.contains("C2SProgress.FOCUS") && screen.contains("C2SProgress.SPREAD") && screen.contains("MasteriesView.heldStep(")
            && read(src + "server/ProgressServer.java").contains("Math.min(got, Math.min(free(player)"), "Auto, spread and a held +; Auto spends only what is free");
        String sounds = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        Check.that(sounds.contains("\"" + ProgressRules.SOUND + "\"") && sounds.contains("minecraft:entity.player.levelup"), "the level-up chime");
        Check.that(Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json")).contains("subtitles.hexhaki.piece.level_up"),
            "its subtitle");
        Check.that(read(src + "server/PieceCommands.java").contains("Commands.m_82127_(\"level\").requires(OPERATOR)"), "/hp level for operators");
        String commands = read(src + "server/PieceCommands.java");
        Check.that(commands.contains("stats.then(Commands.m_82127_(\"all\").then(anyone(Commands.m_82129_(\"value\", IntegerArgumentType.integer(0, 5000))")
            && commands.contains("stats(context, null, IntegerArgumentType.getInteger(context, \"value\"))))"),
            "/hp stats all <n>: every attribute at once");
        Check.that(commands.contains("/hp stats all <0-5000>"), "/hp stats all in the operator's help");
        // every command that sets something of a player's takes a player's name at its end (the server's console has no player of its own)
        for (String own : new String[] {"static int stats(", "static int statsSay(", "static int hakiUnlock(", "static int fruitGive(",
            "static int willSet(", "static int willReset(", "static int max(", "static int renown(", "static int wanted(", "static int reset("}) {
            int at = commands.indexOf(own);
            String body = commands.substring(at, commands.indexOf("\n    }\n", at));
            Check.that(at > 0 && body.contains("who(context)") && !body.contains("getSource().m_81375_()"), own + "...) runs for the player named");
        }
        for (Attribute a : Attribute.values()) {
            Check.that(!a.name().equalsIgnoreCase("all"), "no attribute is named like the all of /hp stats all");
        }
    }

    static String read(String path) throws Exception {
        return Files.readString(Path.of(path));
    }
}
