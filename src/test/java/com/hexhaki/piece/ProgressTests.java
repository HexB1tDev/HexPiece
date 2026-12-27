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
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.haki.HakiEnergy;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.FruitShop;
import com.hexhaki.piece.progress.MoveBook;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.ui.HealthBarView;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.MasteriesView;
import com.hexhaki.piece.ui.UiCanvas;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The levels and their points (progress/ProgressRules), what the four masteries and the three Haki do, the Energy they are paid with
 * (haki/HakiEnergy), the config (progress/ProgressConfig: written, read back, overridden, clamped), the fruits' moves for sale
 * (progress/MoveBook, FruitShop), the Masteries and Haki pages and the health bar (their boxes), and the wiring (every hook the points
 * and the XP need).
 */
public final class ProgressTests {
    private ProgressTests() {
    }

    public static void main(String[] args) throws Exception {
        ProgressConfig.use(null);
        levels();
        effects();
        config();
        energy();
        shop();
        legends();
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
        // level 25 in hours, 350 in a long campaign (at some 10,000 XP an hour)
        Check.that(ProgressRules.total(25) > 5_000 && ProgressRules.total(25) < 20_000, "level 25: " + ProgressRules.total(25) + " XP");
        Check.that(ProgressRules.total(100) > 150_000, "level 100: " + ProgressRules.total(100) + " XP");
        Check.that(ProgressRules.total(350) > 5_000_000, "level 350: " + ProgressRules.total(350) + " XP");
    }

    /** Every attribute's effect grows with each of its hundred points, in a straight line to its top, and never past it. */
    static void effects() {
        ProgressConfig c = ProgressConfig.get();
        double[] last = new double[10];
        for (int p = 0; p <= 140; p++) {
            double[] now = {ProgressRules.strength(p), ProgressRules.energy(p), ProgressRules.health(p), ProgressRules.toughness(p),
                ProgressRules.workSpeed(p), ProgressRules.luck(p), ProgressRules.dodge(p), ProgressRules.conquerorRange(p),
                1.0 - ProgressRules.armamentDrain(p), 1.0 - ProgressRules.visualDrain(p)};
            for (int i = 0; i < now.length; i++) {
                Check.that(now[i] >= last[i] - 1e-12, "effect " + i + " never falls as points grow (" + p + ")");
                Check.that(p <= 100 || i == 7 || now[i] == last[i], "effect " + i + " stops at a hundred points"); // (7: the Conqueror's Legend ranks go on)
                last[i] = now[i];
            }
        }
        Check.that(ProgressRules.strength(0) == 1.0 && ProgressRules.health(0) == 0.0 && ProgressRules.toughness(0) == 1.0
            && ProgressRules.conquerorRange(0) == 1.0 && ProgressRules.armamentDrain(0) == 1.0, "no points, no change");
        Check.near(ProgressRules.strength(100), 3.0, 1e-9, "Strength: three times the damage at its top");
        Check.near(ProgressRules.strength(50), 2.0, 1e-9, "and half of that gain halfway");
        Check.near(ProgressRules.health(1), c.vitalityHealth, 1e-9, "Vitality: the first point its health");
        for (int p = 0; p <= 100; p++) {
            Check.that(20.0 + ProgressRules.health(p) <= 1024.0, "Vitality never past Minecraft's most health, 1024 (" + p + " points)");
        }
        Check.near(ProgressRules.health(100), c.vitalityMost, 1e-9, "Vitality reaches its most by the top");
        Check.near(ProgressRules.toughness(100), 1.0 + c.vitalityToughness, 1e-9, "and its toughness");
        double most = (20.0 + ProgressRules.health(100)) * ProgressRules.toughness(100);
        Check.that(most > 4000 && most < 5500, "a maxed Vitality's health bar: " + most);
        Check.that(ProgressRules.dodge(0) > 0.1 && ProgressRules.dodge(100) < 0.95, "Visual: worth having at once, never certain at its top");
        for (Attribute a : Attribute.values()) {
            Check.that(ProgressRules.cap(a) == 100, a + " takes a hundred points");
            Check.that(!ProgressRules.effect(a, 0).isEmpty() && !ProgressRules.effect(a, 50).equals(ProgressRules.effect(a, 0)),
                a + ": its effect said, and it changes with points");
            Check.that(Attribute.byOrdinal(a.ordinal()) == a, a + " by its ordinal");
            Check.that(a.haki() == (ProgressRules.lock(a) != null) && a.haki() == (ProgressRules.advanced(a) != null),
                a + ": a Haki's quests open it, a mastery is always open");
            Check.that(Attribute.MASTERIES.contains(a) != Attribute.HAKI.contains(a), a + " on one page");
        }
        Check.that(Attribute.values().length == 7 && Attribute.byOrdinal(7) == null && Attribute.byOrdinal(-1) == null
            && Attribute.MASTERIES.size() == 4 && Attribute.HAKI.size() == 3, "four masteries and three Haki");
        // what the original mod reads as its mastery of a Haki
        Check.that(ProgressRules.haki(Attribute.ARMAMENT, false, false, 100) == 0
            && ProgressRules.haki(Attribute.ARMAMENT, true, false, 100) == ProgressRules.haki(Attribute.ARMAMENT, true, false, 0)
            && ProgressRules.haki(Attribute.ARMAMENT, true, true, 0) == 1000, "Armament hits by its quests, never by its points");
        Check.that(ProgressRules.haki(Attribute.CONQUEROR, true, false, 0) < ProgressRules.haki(Attribute.CONQUEROR, true, false, 50)
            && ProgressRules.haki(Attribute.CONQUEROR, true, false, 100) == 1000, "the Conqueror's grows with its points");
    }

    /** The Energy: a first pool that carries a fight, a deep one at the top, and Armament's and Visual's points burning less of it. */
    static void energy() {
        double first = ProgressRules.energy(0);
        double top = ProgressRules.energy(100);
        Check.that(first == 200.0 && top == 1000.0, "200 Energy to start with, 1,000 at a hundred points of Stamina");
        double coat = HakiEnergy.lasts(first, HakiEnergy.coat(false, 0));
        double both = HakiEnergy.lasts(first, HakiEnergy.coat(true, 0) + HakiEnergy.visual(0));
        Check.that(coat >= 60 && coat <= 120, "Armament alone from the first pool: a minute at least (" + coat + " s)");
        Check.that(both >= 15 && both <= 40, "Ryou and Visual together from the first pool: a short fight (" + both + " s)");
        double all = HakiEnergy.lasts(top, HakiEnergy.coat(true, 100) + HakiEnergy.visual(100));
        Check.that(all >= 180 && all <= 420, "everything on at the top of everything: minutes, not for ever (" + all + " s)");
        Check.that(HakiEnergy.coat(true, 0) > HakiEnergy.coat(false, 0) && HakiEnergy.coat(true, 100) < HakiEnergy.coat(true, 0)
            && HakiEnergy.visual(100) < HakiEnergy.visual(0) && HakiEnergy.dodge(100) < HakiEnergy.dodge(0), "points burn less");
        Check.that(HakiEnergy.dodge(0) * 10 < first, "the first pool pays for more than ten dodges");
        Check.that(com.hexhaki.piece.fist.KingRules.HELD_ENERGY * 3 <= first, "the first pool pays for a coated Kingbreaker held in full, three times over");
        double refill = top / HakiEnergy.refill(top);
        Check.that(refill >= 20 && refill <= 60 && Math.abs(first / HakiEnergy.refill(first) - refill) < 1e-6,
            "a pool of any depth fills in the same half minute or so (" + refill + " s)");
    }

    /** The file: the defaults written read back the same; a value set is taken, a wrong one clamped, an unknown one ignored. */
    static void config() {
        ProgressConfig d = new ProgressConfig();
        ProgressConfig back = ProgressConfig.read(MiniJson.parse(d.write()));
        Check.that(back.write().equals(d.write()), "the defaults written and read back are the same");
        Check.that(d.maxLevel == 9999, "no level is the last anyone is told of: the count stops at 9,999");
        ProgressConfig old = ProgressConfig.read(MiniJson.parse("{\"version\": 2, \"levels\": {\"xp_base\": 80, \"max_level\": 5000},"
            + " \"xp\": {\"fish\": 9}}"));
        Check.that(old.stale && old.maxLevel == 9999, "an older file: its 5,000 levels raised to 9,999");
        Check.that(old.xp("fish") == 9, "its experience settings kept");
        Check.that(!ProgressConfig.read(MiniJson.parse(old.write())).stale && !back.stale, "written again, it is current");
        // a version 3 file with the Vitality it was written with takes the weaker one; one that set its own keeps it
        String third = d.write().replace("\"version\": 5", "\"version\": 3").replace("\"vitality_health_per_point\": 16", "\"vitality_health_per_point\": 20")
            .replace("\"vitality_health_most\": 800", "\"vitality_health_most\": 1000")
            .replace("\"vitality_toughness_at_top\": 5", "\"vitality_toughness_at_top\": 9");
        ProgressConfig was = ProgressConfig.read(MiniJson.parse(third));
        Check.that(third.contains("\"vitality_toughness_at_top\": 9") && was.stale && was.write().equals(d.write()), "1.0.1's file takes the new Vitality");
        ProgressConfig own = ProgressConfig.read(MiniJson.parse(third.replace("\"vitality_health_most\": 1000", "\"vitality_health_most\": 600")));
        Check.that(own.vitalityMost == 600 && own.vitalityHealth == 20 && own.vitalityToughness == 9, "a server's own Vitality is kept");
        ProgressConfig same = ProgressConfig.read(MiniJson.parse(third.replace("\"version\": 3", "\"version\": 5")));
        Check.that(same.vitalityMost == 1000 && !same.stale, "and so is the old one, set again by hand");
        String text = "{\"version\": 3, \"levels\": {\"xp_base\": 80, \"max_level\": 400}, \"attributes\": {\"vitality_health_per_point\": 3,"
            + " \"visual_dodge_at_top\": 7, \"strength_max_points\": 50}, \"fruits\": {\"prices\": {\"ultimate\": 9}, \"cooldown_times\": 0.5,"
            + " \"moves\": {\"pika\": {\"Yata no Kagami\": 12}}}, \"xp\": {\"fish\": 9, \"nonsense\": 4}}";
        ProgressConfig c = ProgressConfig.read(MiniJson.parse(text));
        Check.that(c.xpBase == 80 && c.maxLevel == 400 && c.vitalityHealth == 3 && c.cap(Attribute.STRENGTH) == 50, "values set are taken");
        Check.that(c.visualDodge <= 1.0, "a wrong value is clamped (a dodge of 7)");
        Check.that(c.prices.get(MoveBook.Weight.ULTIMATE) == 9 && c.cooldowns == 0.5, "a weight's price and the rests' length set");
        Check.that(c.xp("fish") == 9 && !c.xp.containsKey("nonsense"), "an XP set; an unknown one ignored");
        MoveBook.Line yata = MoveBook.line("pika_yata");
        Check.that(c.price("PIKA", "Yata no Kagami", yata) == 12 && d.price("PIKA", "Yata no Kagami", yata) == yata.weight().price,
            "a fruit's own move's price (any case), its weight's otherwise");
        ProgressConfig again = ProgressConfig.read(MiniJson.parse(c.write()));
        Check.that(again.price("PIKA", "Yata no Kagami", yata) == 12 && again.write().equals(c.write()), "the overrides written and read back");
        Check.that(ProgressConfig.read(null).write().equals(d.write()) && ProgressConfig.read("x").write().equals(d.write()),
            "no file, or a broken one: the defaults");
    }

    /** The fruits' moves for sale: every one priced by its weight, transformations the dearest, a form's moves only after the form. */
    static void shop() {
        MoveBook.Weight[] w = MoveBook.Weight.values();
        for (MoveBook.Weight attack : w) {
            Check.that(attack == MoveBook.Weight.FORM || attack == MoveBook.Weight.AWAKENING || attack.price < MoveBook.Weight.FORM.price,
                attack + " costs less than a transformation");
        }
        Check.that(MoveBook.Weight.AWAKENING.price > MoveBook.Weight.FORM.price, "an Awakening the most of all");
        for (String fruit : new String[] {FruitShop.NIKA, "UO"}) {
            java.util.Set<String> bought = new java.util.HashSet<>();
            java.util.Set<String> ids = new java.util.HashSet<>();
            int total = FruitShop.total(fruit);
            Check.that(total >= 25 && total <= 200, fruit + ": all of it for a reasonable number of points (" + total + ")");
            Check.that(FruitShop.mastery(fruit, bought) == 0, fruit + ": nothing bought yet");
            boolean first = false;
            for (FruitShop.Offer o : FruitShop.offers(fruit)) {
                Check.that(ids.add(o.id()), fruit + ": one of each (" + o.id() + ")");
                Check.that(!o.name().isEmpty() && !o.about().isEmpty() && o.about().length() <= 420, o.name() + " says what it does, briefly");
                Check.that(!o.about().matches("(?i).*\\byou(r|rself)?\\b.*"), o.name() + ": in-game text never addresses the player");
                Check.that(o.form().isEmpty() || FruitShop.offer(fruit, o.form()) != null, o.name() + "'s form is one of the fruit's");
                first |= FruitShop.open(fruit, o, bought) && !o.always() && o.form().isEmpty();
            }
            Check.that(first || FruitShop.NIKA.equals(fruit), fruit + ": something to fight with from the first bite");
            for (FruitShop.Offer o : FruitShop.offers(fruit)) {
                int price = FruitShop.price(fruit, o);
                if (price > 0 && o.form().isEmpty()) {
                    Check.that(!FruitShop.refusal(fruit, o, bought, price - 1).isEmpty() && FruitShop.refusal(fruit, o, bought, price).isEmpty(),
                        o.name() + ": bought for " + price + ", not for one less");
                } else if (!o.form().isEmpty() && !FruitShop.open(fruit, FruitShop.offer(fruit, o.form()), bought)) {
                    Check.that(!FruitShop.refusal(fruit, o, bought, 1000).isEmpty() && !FruitShop.open(fruit, o, java.util.Set.of(o.id())),
                        o.name() + " waits for its form");
                }
            }
            bought.addAll(ids);
            Check.that(FruitShop.spent(fruit, bought) == total && FruitShop.mastery(fruit, bought) == 1000, fruit + ": all bought");
            Check.that(FruitShop.read(FruitShop.write(bought)).equals(bought), "what is bought, kept and read back");
        }
        kits();
        Check.that(FruitShop.offers("").isEmpty() && FruitShop.refusal("UO", null, java.util.Set.of(), 99).length() > 0, "no fruit, nothing for sale");
        // the rests: a charged move's grows with its charge, a quarter at least; the config's times count
        MoveBook.Line charged = new MoveBook.Line(MoveBook.Weight.HEAVY, 20, 200, false);
        Check.that(MoveBook.rest(charged, 200) == 400 && MoveBook.rest(charged, 100) == 200 && MoveBook.rest(charged, 1) == 100
            && MoveBook.rest(charged, 0) == 0, "a charged move rests by its charge");
        java.util.Set<Integer> clocks = new java.util.TreeSet<>(java.util.List.of(GomuClock.JET, GomuClock.ROCKET, GomuClock.FLURRY, GomuClock.ROPE,
            GomuClock.STAR, GomuClock.BAJRANG, GomuClock.BALL, GomuClock.DAWN, GomuClock.GIANT, GomuClock.WORLD, GomuClock.BOLT));
        Check.that(clocks.size() == GomuClock.MOVES && clocks.contains(0) && clocks.contains(GomuClock.MOVES - 1),
            "each of the Nika fruit's moves its own clock on the panel");
    }

    /** Every kit's moves: known to the book, resting, said in a few words; every fruit's picture where the Fruit tab looks for it. */
    static void kits() {
        int moves = 0;
        try {
            for (Path file : Files.list(Path.of("src/main/java/com/hexhaki/piece/server")).filter(f -> f.toString().endsWith("Kit.java")).toList()) {
                String name = file.getFileName().toString().replace(".java", "");
                for (java.lang.reflect.Field f : Class.forName("com.hexhaki.piece.server." + name).getFields()) {
                    if (!java.lang.reflect.Modifier.isStatic(f.getModifiers()) || !java.util.List.class.isAssignableFrom(f.getType())) {
                        continue;
                    }
                    for (Object o : (java.util.List<?>) f.get(null)) {
                        if (!(o instanceof com.hexhaki.fruit.FruitMove m)) {
                            continue;
                        }
                        moves++;
                        Check.that(m.cooldown() == null || MoveBook.knows(m.cooldown()), name + ": the book has " + m.name());
                        Check.that(m.description().length() <= 260 && !m.description().matches("(?i).*\\byou(r|rself)?\\b.*"),
                            name + ": " + m.name() + " said briefly, never addressing the player");
                    }
                }
            }
            for (com.hexhaki.fruit.Fruit fruit : com.hexhaki.fruit.Fruit.values()) {
                String item = com.hexhaki.piece.ui.FruitView.item(FruitShop.key(fruit));
                Check.that(item.isEmpty() || Files.exists(Path.of("src/main/resources/assets/hexhaki/models/item/" + item.substring(item.indexOf(':') + 1) + ".json"))
                    || ProgressTests.class.getResource("/assets/hexhaki/models/item/" + item.substring(item.indexOf(':') + 1) + ".json") != null,
                    fruit + "'s picture: " + item);
            }
        } catch (java.io.IOException | ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
        Check.that(moves > 150, "every kit read: " + moves);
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

    /**
     * The Legend ranks: a Haki's bar starts over at its cap with nothing lost, every point past it adds to Armament and the Conqueror's, each rank
     * less than the one before, without end and without breaking a fight; Visual's add nothing.
     */
    static void legends() {
        for (Attribute a : Attribute.values()) {
            int cap = ProgressRules.cap(a);
            Check.that(ProgressRules.legend(a, cap - 1) == 0 && ProgressRules.legend(a, cap) == (a.haki() ? 1 : 0), a + ": a Haki alone is a Legend");
            Check.that(ProgressRules.room(a, 40) == cap - 40 && ProgressRules.room(a, cap) == (a.haki() ? cap : 0), a + ": room at its cap");
            Check.that(ProgressRules.takes(a, cap) == (ProgressRules.grows(a) ? Integer.MAX_VALUE : 0), a + ": nothing goes on its own where it adds nothing");
            if (!a.haki()) {
                Check.that(ProgressRules.effect(a, cap).equals(ProgressRules.effect(a, cap + 500)), a + ": nothing past its cap");
                continue;
            }
            Check.that(ProgressRules.shown(a, 99) == 99 && ProgressRules.shown(a, 100) == 0 && ProgressRules.shown(a, 240) == 40 && ProgressRules.legend(a, 240) == 2,
                a + ": the bar starts over");
            Check.that(ProgressRules.standing(a, 240).equals("Legend II, 40 / 100") && ProgressRules.standing(a, 40).equals("40 / 100"), "in words");
            double[] last = null;
            for (int p = 0; p <= 9_998; p++) {
                double[] now = {ProgressRules.armamentPower(p), ProgressRules.armamentGuard(p), ProgressRules.conquerorRange(p), ProgressRules.conquerorHold(p),
                    -ProgressRules.armamentDrain(p), -ProgressRules.visualDrain(p), ProgressRules.dodge(p), ProgressRules.will(1000, p)};
                for (int k = 0; last != null && k < now.length; k++) {
                    Check.that(now[k] >= last[k], a + ": a point never takes anything away, " + p + ", " + k);
                }
                if (last != null && p > 100) {
                    Check.that(now[0] > last[0] && now[1] > last[1] && now[2] > last[2] && now[3] > last[3], "every point past the cap adds something: " + p);
                    Check.that(now[6] == last[6] && now[5] == last[5], "and nothing to Visual: " + p);
                }
                last = now;
            }
        }
        double before = 0.0;
        double step = Double.MAX_VALUE;
        for (int legend = 1; legend <= 99; legend++) {
            double power = ProgressRules.armamentPower(100 * legend);
            double more = power - (legend == 1 ? 1.0 : before);
            Check.that(more > 0.0 && more < step, "each rank adds less than the last: " + legend);
            step = more;
            before = power;
        }
        Check.near(ProgressRules.armamentPower(100), 1.25, 1e-9, "Legend I: a quarter more of what the Haki adds");
        Check.near(ProgressRules.armamentPower(300), 1.5, 1e-9, "Legend III: half as much again");
        Check.near(ProgressRules.conquerorRange(100), 3.3, 1e-9, "the Conqueror's reaches a tenth further at once");
        // a fight stays one: the hits of a Legend on somebody with none, and on their equal
        double infused = 1.5;
        for (int legend : new int[] {1, 3, 10, 50, 99}) {
            double hits = com.hexhaki.piece.pvp.PvpRules.legend(infused, ProgressRules.armamentPower(100 * legend)) / infused;
            double even = hits / ProgressRules.armamentGuard(100 * legend);
            Check.that(hits > 1.05 && hits < 1.6, "Legend " + legend + " on a newcomer: x" + hits);
            Check.that(even > 0.97 && even < 1.15, "Legend " + legend + " on their equal: x" + even);
        }
        Check.near(com.hexhaki.piece.pvp.PvpRules.legend(1.0, 5.0), 1.0, 1e-9, "no Haki on, no Legend in the hit");
        double strong = com.hexhaki.piece.haki.ConquerorClashRules.weight(ProgressRules.will(1000, 300), 1000);
        Check.that(strong > 1.1 && strong < 1.4 && com.hexhaki.piece.haki.ConquerorClashRules.weight(ProgressRules.will(1000, 9_900), 1000) < 1.75,
            "a Legend's will weighs more, and faster hands can still turn it: " + strong);
        String[] numerals = {"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
        for (int n = 0; n < numerals.length; n++) {
            Check.that(ProgressRules.numeral(n).equals(numerals[n]), "numeral " + n);
        }
        Check.that(ProgressRules.numeral(49).equals("XLIX") && ProgressRules.numeral(94).equals("XCIV"), "and the long ones");
        Check.that(ProgressRules.two(1.0).equals("1") && ProgressRules.two(1.25).equals("1.25") && ProgressRules.two(1.4).equals("1.4") && ProgressRules.two(1.06).equals("1.06"),
            "to the hundredth");
        int[] spread = ProgressRules.spread(new int[] {0, 0, 0, 0, 90, 90, 90}, Attribute.HAKI, new boolean[] {true, true, true, true, true, true, true}, 130);
        Check.that(spread[5] == 100 && spread[4] + spread[6] == 300 && Math.abs(spread[4] - spread[6]) <= 1, "spread evenly, none lost on Visual: "
            + java.util.Arrays.toString(spread));
        com.hexhaki.piece.progress.ProgressConfig own = com.hexhaki.piece.progress.ProgressConfig.read(com.hexhaki.piece.fleet.MiniJson.parse(
            "{\"version\": 5, \"attributes\": {\"legend_armament_power\": 0.5}}"));
        Check.that(own.legendArmament == 0.5 && own.legendRange == 0.1, "a server sets its own");
        java.util.Set<String> given = new java.util.HashSet<>();
        for (com.hexhaki.piece.legend.Titles.Rise r : com.hexhaki.piece.legend.Titles.RISES) {
            Check.that(given.add(r.name()) && r.haki().haki() && com.hexhaki.piece.legend.Titles.rise(r.haki(), r.rank()) == r
                && com.hexhaki.piece.legend.Titles.of(r.name()) == r.metal(), "a title for " + r.haki() + " at Legend " + r.rank());
        }
        Check.that(com.hexhaki.piece.legend.Titles.rise(Attribute.VISUAL, 0) == null && com.hexhaki.piece.legend.Titles.rise(Attribute.VISUAL, 7).rank() == 5, "the greatest won");
        // the page: a Legend's buttons are there still, Visual warns before a point is lost to it
        LogbookView.Layout l = LogbookView.Layout.of(640, 360);
        int[] spent = {100, 0, 0, 0, 240, 100, 1034};
        MasteriesView.Progress p = new MasteriesView.Progress(1900, 0, 100, spent, 50, new boolean[7], -1);
        Check.that(p.room(Attribute.STRENGTH) == 0 && p.room(Attribute.ARMAMENT) == 50 && p.room(Attribute.CONQUEROR) == 50, "Legends take on");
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
        boolean[] open = {true, true, true, true, true, false, false};
        int[] even = ProgressRules.spread(new int[] {6, 2, 4, 1, 9, 0, 0}, Attribute.MASTERIES, open, 10);
        Check.that(java.util.Arrays.equals(even, new int[] {6, 6, 6, 5, 9, 0, 0}) || even[0] + even[1] + even[2] + even[3] == 23 && even[4] == 9,
            "the lowest first, only this page's: " + java.util.Arrays.toString(even));
        int[] haki = ProgressRules.spread(new int[] {6, 2, 4, 1, 9, 0, 0}, Attribute.HAKI, open, 10);
        Check.that(haki[4] == 19 && haki[5] == 0 && haki[6] == 0 && haki[0] == 6, "none into a Haki in chains: " + java.util.Arrays.toString(haki));
        int[] full = ProgressRules.spread(new int[] {99, 100, 100, 100, 0, 0, 0}, Attribute.MASTERIES, open, 10);
        Check.that(full[0] == 100 && full[1] == 100, "never past a hundred");
        Check.that(java.util.Arrays.equals(ProgressRules.spread(new int[7], Attribute.HAKI, new boolean[7], 5), new int[7]), "none open: none spent");
        int most = 0;
        for (long t = 0; t < 6000; t += 90) {
            int n = MasteriesView.heldStep(t);
            Check.that(n >= most, "held longer, never fewer at once");
            most = n;
        }
        Check.that(MasteriesView.heldStep(0) == 1 && most <= 5, "a press puts in one, a long hold a few at once");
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
            for (int i = 0; i < Attribute.MASTERIES.size(); i++) {
                int[] row = rowBox(l, i);
                String name = Attribute.MASTERIES.get(i).display;
                Check.that(row[3] <= l.bottom(), name + "'s tile above the bottom at " + size[0] + "x" + size[1]);
                Check.that(("attr:" + i).equals(MasteriesView.at(l, p, s, row[0] + 3, (row[1] + row[3]) / 2.0)), name + "'s tile picks it");
                Check.that(("plus:" + i).equals(MasteriesView.at(l, p, s, row[2] - 8, (row[1] + row[3]) / 2.0)), name + "'s + spends");
            }
            s.picked = 1;
            Check.that(LogbookView.at(new Measure(), l, data, s, l.x0() + 1, l.y0() + 1) == null, "nothing in the corner");
            Check.that("attr:-1".equals(MasteriesView.at(l, p, s, l.list()[0] + 10, l.top() + 10)), "the medal: the player at a glance");
            for (int i = 0; i < Attribute.MASTERIES.size(); i++) {
                LogbookView.State one = new LogbookView.State(LogbookView.OVERVIEW);
                one.picked = i;
                java.util.Set<String> found = new java.util.TreeSet<>();
                for (int y = l.top(); y < l.bottom(); y += 2) {
                    for (int x = l.detail()[0]; x < l.detail()[1]; x += 2) {
                        String at = MasteriesView.at(l, p, one, x, y);
                        if (at != null) {
                            found.add(at);
                        }
                    }
                }
                Check.that(found.equals(java.util.Set.of("spend:1", "spend:5", "spend:10", "spend:5000", "auto:" + (p.focus() == i ? -1 : i))),
                    Attribute.MASTERIES.get(i) + "'s buttons at " + size[0] + "x" + size[1] + ": " + found);
            }
            hakiPage(LogbookView.Layout.of(size[0], size[1], LogbookView.HAKI), data);
            MasteriesView.Progress none = new MasteriesView.Progress(p.level(), p.xp(), p.toNext(), p.spent(), 0);
            int[] row = rowBox(l, 0);
            Check.that(("attr:0").equals(MasteriesView.at(l, none, s, row[2] - 6, (row[1] + row[3]) / 2.0)), "no points free: no +");
        }
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            for (int picked = -1; picked < Attribute.MASTERIES.size(); picked++) {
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

    /** The Haki page: three cards, each with its buttons where they are drawn; one in chains takes no points and shows its quest. */
    static void hakiPage(LogbookView.Layout l, LogbookView.Data data) {
        MasteriesView.Progress p = data.progress();
        String size = l.width() + "x" + l.height();
        java.util.Map<Attribute, java.util.Set<String>> found = new java.util.EnumMap<>(Attribute.class);
        for (int y = l.top(); y < l.bottom(); y += 2) {
            for (int x = l.x0(); x < l.x1(); x += 2) {
                String at = com.hexhaki.piece.ui.HakiView.at(l, p, x, y);
                if (at != null) {
                    int third = Math.min(2, Math.max(0, (x - l.x0()) * 3 / (l.x1() - l.x0())));
                    found.computeIfAbsent(Attribute.HAKI.get(third), k -> new java.util.TreeSet<>()).add(at);
                }
            }
        }
        for (Attribute a : Attribute.HAKI) {
            java.util.Set<String> at = found.getOrDefault(a, java.util.Set.of());
            Check.that(at.contains("haki:" + a.ordinal()) && at.contains("goto:" + ProgressRules.lock(a)) && at.contains("goto:" + ProgressRules.advanced(a)),
                a + "'s card and the quests of its two stages at " + size + ": " + at);
            boolean puts = at.contains("put:" + a.ordinal() + ":1") && at.contains("put:" + a.ordinal() + ":5")
                && at.contains("put:" + a.ordinal() + ":10") && at.contains("put:" + a.ordinal() + ":5000");
            Check.that(puts == (p.room(a) > 0) && (!p.locked(a) || at.stream().noneMatch(v -> v.startsWith("put:") || v.startsWith("auto:"))),
                a + (p.locked(a) ? " in chains takes no points" : "'s buttons") + " at " + size + ": " + at);
        }
        int[] put = com.hexhaki.piece.ui.HakiView.put("put:5:10");
        Check.that(put[0] == 5 && put[1] == 10 && com.hexhaki.piece.ui.HakiView.put("haki:5") == null, "what a button puts, and where");
        for (double time = 0; time < 3; time += 0.7) {
            Measure m = new Measure();
            com.hexhaki.piece.ui.HakiView.draw(m, l, data, new LogbookView.State(LogbookView.HAKI), "", time);
            Check.that(m.minX >= l.x0() && m.maxX <= l.x1() && m.minY >= l.y0() && m.maxY <= l.y1(), "the Haki page inside its panel at " + size);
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
        Check.that(read(src + "server/ObservationServer.java").contains("ProgressRules.dodge(") && read(src + "server/ObservationServer.java").contains("HakiEnergy.dodge("),
            "Visual: its odds by its points, each dodge paid for");
        Check.that(read(src + "server/ConquerorRelease.java").contains("radius *= range(player)")
            && read(src + "server/ConquerorRelease.java").contains("ProgressRules.conquerorRange(")
            && read(src + "server/ConquerorRelease.java").contains("ProgressRules.CONQUEROR_ADVANCED"), "Conqueror's: range by its points, force by its quests");
        String pays = read(src + "server/EnergyServer.java");
        Check.that(pays.contains("HakiEnergy.coat(") && pays.contains("HakiEnergy.visual(") && pays.contains("HakiEnergy.refill("),
            "Armament, Ryou and Visual burn the one Energy");
        try (java.util.stream.Stream<Path> all = Files.walk(Path.of("src/main/java"))) {
            for (Path file : all.filter(f -> f.toString().endsWith(".java")).toList()) {
                Check.that(!Files.readString(file).contains("FruitEnergy"), "no fruit energy left: " + file);
            }
        }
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
        Check.that(commands.contains("stats.then(Commands.m_82127_(\"all\").then(anyone(Commands.m_82129_(\"value\", IntegerArgumentType.integer(0, 100))")
            && commands.contains("stats(context, null, IntegerArgumentType.getInteger(context, \"value\"))))"),
            "/hp stats all <n>: every attribute at once");
        Check.that(commands.contains("stats all 50"), "/hp stats all in the operator's help");
        // every command that sets something of a player's takes a player's name at its end (the server's console has no player of its own)
        for (String own : new String[] {"static int stats(", "static int statsSay(", "static int hakiUnlock(", "static int fruitGive(",
            "static int willSet(", "static int willReset(", "static int op(", "static int awaken(", "static int rest(", "static int rage(", "static int renown(", "static int heat(", "static int warship(", "static int reset("}) {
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
