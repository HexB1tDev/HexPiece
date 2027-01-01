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

import com.hexhaki.piece.chore.ChoreLines;
import com.hexhaki.piece.chore.Larder;
import com.hexhaki.piece.chore.Making;
import com.hexhaki.piece.chore.Making.Recipe;
import com.hexhaki.piece.chore.Shelf;
import com.hexhaki.piece.chore.Sorting;
import com.hexhaki.piece.chore.Sorting.Pile;
import com.hexhaki.piece.chore.Sorting.Ware;
import com.hexhaki.piece.duo.Solo;
import com.hexhaki.piece.family.Vigor;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaTalk.Temper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** A husband or wife lending a hand (chore/): the chests in order, a dish, a thing made, and nothing lost, doubled or taken from anybody else by it. */
public final class ChoreTests {
    private ChoreTests() {
    }

    public static void main(String[] args) throws Exception {
        shelves();
        sorted();
        meant();
        made();
        never();
        larder();
        health();
        motion();
        lines();
        wired();
        Check.done("ChoreTests");
    }

    private static void shelves() {
        Shelf.Known nothing = new Shelf.Known(false, false, false, false, false);
        Shelf.Known food = new Shelf.Known(true, false, false, false, false);
        Shelf.Known weapon = new Shelf.Known(false, true, false, false, false);
        Shelf.Known armor = new Shelf.Known(false, false, true, false, false);
        Shelf.Known tool = new Shelf.Known(false, false, false, true, false);
        Shelf.Known block = new Shelf.Known(false, false, false, false, true);
        Check.that(Shelf.of("minecraft:cooked_beef", food) == Shelf.FOOD, "a steak is food");
        Check.that(Shelf.of("minecraft:iron_sword", weapon) == Shelf.WEAPONS, "a sword is a weapon");
        Check.that(Shelf.of("minecraft:iron_chestplate", armor) == Shelf.ARMOR, "a chestplate is armor");
        Check.that(Shelf.of("minecraft:iron_pickaxe", tool) == Shelf.TOOLS, "a pickaxe is a tool");
        Check.that(Shelf.of("hexhaki:fleet_cannonball", nothing) == Shelf.SHIP, "a cannonball is the ship's");
        Check.that(Shelf.of("minecraft:iron_ingot", nothing) == Shelf.METALS, "an ingot is metal");
        Check.that(Shelf.of("minecraft:oak_log", block) == Shelf.WOOD && Shelf.of("minecraft:oak_planks", block) == Shelf.WOOD, "logs and planks are wood");
        Check.that(Shelf.of("minecraft:cobblestone", block) == Shelf.STONE, "cobblestone is stone");
        Check.that(Shelf.of("somebody:thing", nothing) != null && Shelf.of("somebody:thing", block) != null, "whatever another mod has goes somewhere");
    }

    private static List<Ware> wares(int many, Random random) {
        List<Ware> out = new ArrayList<>();
        int[] most = {64, 64, 16, 1};
        for (int i = 0; i < many; i++) {
            out.add(new Ware(Shelf.values()[random.nextInt(Shelf.values().length)], most[random.nextInt(most.length)], "thing_" + i));
        }
        return out;
    }

    private static Pile[][] mess(int chests, double full, List<Ware> wares, Random random) {
        Pile[][] out = new Pile[chests][];
        for (int i = 0; i < chests; i++) {
            out[i] = new Pile[random.nextBoolean() ? 27 : 54];
            for (int k = 0; k < out[i].length; k++) {
                if (random.nextDouble() < full) {
                    int what = random.nextInt(wares.size());
                    // now and then a pile that has grown past what one slot holds
                    int most = wares.get(what).most() * (random.nextInt(40) == 0 ? 3 : 1);
                    out[i][k] = new Pile(what, 1 + random.nextInt(most));
                }
            }
        }
        return out;
    }

    /** Whatever mess there is, not one thing is lost, doubled or without a place, and once in order it stays as it is. */
    private static void sorted() {
        Random random = new Random(33);
        for (int turn = 0; turn < 1500; turn++) {
            List<Ware> wares = wares(1 + random.nextInt(90), random);
            Pile[][] was = mess(1 + random.nextInt(8), turn % 5 == 0 ? 1.0 : random.nextDouble(), wares, random);
            Pile[][] now = Sorting.sorted(was, new Shelf[was.length], wares);
            Check.that(Sorting.same(was, now, wares.size()), "the same things are there afterwards, mess " + turn);
            for (Pile[] chest : now) {
                boolean end = false;
                for (Pile pile : chest) {
                    Check.that(pile == null || pile.many() > 0 && !end, "no hole between the piles, no pile of nothing");
                    end |= pile == null;
                }
            }
            Pile[][] again = Sorting.sorted(now, new Shelf[was.length], wares);
            Check.that(Sorting.same(now, again, wares.size()), "nor is anything lost the second time");
        }
        // the plain case, chests to spare: every kind in one chest, and nothing moves the second time
        for (int turn = 0; turn < 300; turn++) {
            List<Ware> wares = wares(24, random);
            Pile[][] was = mess(20, 0.1, wares, random);
            Pile[][] now = Sorting.sorted(was, new Shelf[was.length], wares);
            Check.that(kindsApart(now, wares), "with room enough every kind has one chest, mess " + turn);
            Check.that(Arrays.deepEquals(now, Sorting.sorted(now, new Shelf[was.length], wares)), "in order already: nothing moves");
        }
        Pile[][] two = {{new Pile(0, 5)}, {new Pile(0, 6)}};
        Check.that(!Sorting.same(two, new Pile[][] {{new Pile(0, 5)}, {new Pile(0, 7)}}, 1) && !Sorting.same(two, new Pile[][] {{new Pile(0, 11)}}, 1), "one more, or a chest less, is not the same");
    }

    private static boolean kindsApart(Pile[][] chests, List<Ware> wares) {
        int[] in = new int[Shelf.values().length];
        Arrays.fill(in, -1);
        for (int i = 0; i < chests.length; i++) {
            for (Pile pile : chests[i]) {
                if (pile != null) {
                    int kind = wares.get(pile.what()).shelf().ordinal();
                    if (in[kind] >= 0 && in[kind] != i) {
                        return false;
                    }
                    in[kind] = i;
                }
            }
        }
        return true;
    }

    /** A ship's larder takes the food and her stores the shot, whatever lay in them. */
    private static void meant() {
        List<Ware> wares = List.of(new Ware(Shelf.FOOD, 64, "bread"), new Ware(Shelf.SHIP, 64, "cannonball"), new Ware(Shelf.WOOD, 64, "planks"));
        Pile[][] was = new Pile[3][27];
        was[0][3] = new Pile(1, 40);
        was[0][4] = new Pile(2, 40);
        was[1][0] = new Pile(0, 12);
        was[1][9] = new Pile(2, 9);
        was[2][5] = new Pile(0, 3);
        Pile[][] now = Sorting.sorted(was, new Shelf[] {Shelf.FOOD, null, Shelf.SHIP}, wares);
        Check.that(new Pile(0, 15).equals(now[0][0]) && now[0][1] == null, "the food in the larder, nothing else in it");
        Check.that(new Pile(1, 40).equals(now[2][0]) && now[2][1] == null, "the shot in the stores");
        Check.that(new Pile(2, 49).equals(now[1][0]), "the planks in the chest between");
        Check.that(Arrays.deepEquals(now, Sorting.sorted(now, new Shelf[] {Shelf.FOOD, null, Shelf.SHIP}, wares)), "and so it stays");
    }

    private static final int LOG = 0;
    private static final int PLANK = 1;
    private static final int STICK = 2;
    private static final int IRON = 3;
    private static final int PICK = 4;
    private static final int MILK = 5;
    private static final int BUCKET = 6;
    private static final int CAKE = 7;
    private static final Recipe PLANKS = new Recipe(new int[][] {{LOG}}, PLANK, 4);
    private static final Recipe STICKS = new Recipe(new int[][] {{PLANK}, {PLANK}}, STICK, 4);
    private static final Recipe PICKS = new Recipe(new int[][] {{IRON}, {IRON}, {IRON}, {STICK}, {STICK}}, PICK, 1);
    private static final Recipe CAKES = new Recipe(new int[][] {{MILK}, {MILK}, {MILK}}, CAKE, 1);
    private static final int[] BACK = {-1, -1, -1, -1, -1, BUCKET, -1, -1};

    private static void made() {
        List<Recipe> helpers = List.of(PLANKS, STICKS);
        int[] change = Making.change(PICKS, 1, helpers, new int[] {1, 0, 0, 3, 0, 0, 0, 0}, BACK);
        Check.that(Arrays.equals(change, new int[] {-1, 2, 2, -3, 1, 0, 0, 0}), "a pickaxe of three iron and a log: two planks and two sticks are left: " + Arrays.toString(change));
        Check.that(Making.change(PICKS, 1, helpers, new int[] {1, 0, 0, 2, 0, 0, 0, 0}, BACK) == null, "not of two iron");
        Check.that(Making.change(PICKS, 2, helpers, new int[] {1, 0, 0, 5, 0, 0, 0, 0}, BACK) == null, "nor two of five");
        Check.that(Making.times(PICKS, 9, helpers, new int[] {1, 0, 0, 30, 0, 0, 0, 0}, BACK) == 4, "a log makes the sticks of four of them, planks first");
        change = Making.change(CAKES, 1, List.of(), new int[] {0, 0, 0, 0, 0, 3, 0, 0}, BACK);
        Check.that(change[BUCKET] == 3 && change[MILK] == -3 && change[CAKE] == 1, "the buckets come back empty");
        // two places, two things, one of which only one place takes: both find theirs, whichever comes first
        Recipe either = new Recipe(new int[][] {{0, 1}, {0}}, 2, 1);
        Check.that(Making.change(either, 1, List.of(), new int[] {1, 1, 0}, new int[] {-1, -1, -1}) != null, "a place gives up what only another can use");
        Check.that(Making.change(new Recipe(new int[][] {{}}, 2, 1), 1, List.of(), new int[] {9, 9, 0}, new int[] {-1, -1, -1}) == null, "a place that nothing goes into: no coal, no supper");
    }

    /** Whatever the recipe and the stock: never less than nothing left, and never more out of it than the recipes give. */
    private static void never() {
        Random random = new Random(7);
        for (int turn = 0; turn < 4000; turn++) {
            int kinds = 3 + random.nextInt(8);
            int[] stock = new int[kinds];
            int[] back = new int[kinds];
            Arrays.fill(back, -1);
            for (int i = 0; i < kinds; i++) {
                stock[i] = random.nextInt(6);
            }
            int[][] places = new int[1 + random.nextInt(9)][];
            for (int p = 0; p < places.length; p++) {
                places[p] = random.ints(1 + random.nextInt(3), 0, kinds - 1).distinct().toArray();
            }
            int times = 1 + random.nextInt(3);
            int many = 1 + random.nextInt(4);
            int[] change = Making.change(new Recipe(places, kinds - 1, many), times, List.of(), stock, back);
            if (change == null) {
                continue;
            }
            int used = 0;
            for (int i = 0; i < kinds; i++) {
                Check.that(stock[i] + change[i] >= 0, "nothing is used that was not there");
                used -= i < kinds - 1 ? change[i] : 0;
            }
            Check.that(used == places.length * times && change[kinds - 1] == many * times, "just what the recipe takes, just what it gives");
        }
    }

    private static void larder() {
        Check.that(Larder.worth("minecraft:cooked_beef") == 8 && Larder.worth("minecraft:bread") == 5, "good plain food");
        for (String never : List.of("minecraft:golden_apple", "minecraft:enchanted_golden_apple", "minecraft:rotten_flesh", "minecraft:spider_eye", "minecraft:pufferfish", "minecraft:poisonous_potato",
            "minecraft:chicken", "minecraft:beef", "minecraft:suspicious_stew", "minecraft:chorus_fruit", "hexhaki:gomu_gomu_no_mi", "hexhaki:mera_mera_no_mi", "minecraft:diamond", "")) {
            Check.that(Larder.worth(never) == 0, "never cooked nor brought: " + never);
        }
        for (int food = 0; food <= Larder.HUNGRY; food++) {
            for (int worth = 1; worth <= 12; worth++) {
                int many = Larder.brings(food, worth);
                Check.that(many >= 1 && many <= Larder.BRINGS && (many - 1) * worth < 20 - food, "enough and none to waste: " + food + " " + worth);
            }
        }
    }

    /** Many times the bar they were born with, and marrying, or coming back into the world, never heals a wound. */
    private static void health() {
        Check.near(Vigor.most(20.0, true), 500.0, 1.0E-9, "the married have a warden's health");
        Check.near(Vigor.most(20.0, false), 20.0, 1.0E-9, "the others what they were born with");
        Check.that(Vigor.most(900.0, true) >= 900.0, "and nobody less than that");
        Check.near(Vigor.share(5.0F, 20.0, 500.0), 125.0, 1.0E-3, "a quarter of it stays a quarter");
        Check.near(Vigor.share(500.0F, 500.0, 20.0), 20.0, 1.0E-3, "and the other way round");
        Check.that(Vigor.share(0.4F, 500.0, 20.0) > 0.0F, "nobody dies of it");
    }

    private static void motion() {
        Check.that(Solo.TIDY.gesture == Gesture.TIDY && Solo.TIDIED > 0 && Solo.TIDIED < Solo.TIDY.ticks() && !Gesture.TIDY.idle() && !Gesture.TIDY.together(), "a motion of its own, over by itself, done before its end");
        Check.that(Gesture.values()[Gesture.TIDY.ordinal() + 1] == Gesture.SHOVE && Gesture.values()[Gesture.values().length - 1] == Gesture.SLAP, "the newest gesture last: they are sent by number");
    }

    private static void lines() throws Exception {
        Set<String> all = new HashSet<>();
        for (String word : ChoreLines.WORDS) {
            for (Temper temper : Temper.values()) {
                Set<String> said = new HashSet<>();
                for (int roll = 0; roll < 40; roll++) {
                    String line = ChoreLines.pick(word, temper.name(), roll, "Ada", "Sea King Stew");
                    Check.that(!line.isEmpty() && line.length() <= 110 && !line.contains("{") && !line.contains("  "), temper + " has something to say to " + word + ": " + line);
                    said.add(line);
                }
                Check.that(said.size() >= 3, temper + " does not say the same every time: " + word);
                all.addAll(said);
            }
        }
        for (String raw : Files.readAllLines(Path.of("src/main/resources" + ChoreLines.PATH))) {
            if (!raw.isBlank() && !raw.startsWith("#")) {
                Check.that(ChoreLines.WORDS.contains(raw.split(" ")[0]), "a line nobody says: " + raw);
            }
        }
        Check.that(all.size() > 100, "a good many of them: " + all.size());
    }

    private static String code(String name) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/" + name + ".java"));
    }

    /** Where it is asked: whose chests, only the married, only near their player, the budget, and nothing that a longer bar of health would pay out. */
    private static void wired() throws Exception {
        String stores = code("server/Stores");
        Check.that(stores.contains("player.m_20148_().equals(ship.owner) && !ship.natural") && stores.contains("Dockyard.PRIVATE.equals(p.behavior()) ? null"), "only the player's own ship, and never the captain's locker");
        Check.that(stores.contains("!owner.isEmpty() && !owner.equals(who) || RuinChests.everyones(store) || unseen(store)"), "ashore nobody else's, no find's, none that is still to be opened");
        String chores = code("server/ChoreServer");
        Check.that(chores.contains("FamilyServer.stage(player, npc) >= FamilyServer.MARRIED"), "a husband or wife, nobody else");
        Check.that(chores.contains("player.m_20280_(npc) > FAR * FAR") && chores.contains("now - job.since > LASTS"), "only while the player is near, and not for ever");
        Check.that(count(chores, "m_26519_(") == count(chores, "Minds.take(MindBudget.Cost.PATH, now)"), "every way is asked of the budget first");
        Check.that(chores.contains("Minds.take(MindBudget.Cost.LOOK, now)"), "and every look");
        String bench = code("server/Bench");
        Check.that(bench.contains("if (!Sorting.same(was, now, wares.size())) {\n            return Tidied.WRONG;"), "what does not add up is not written");
        Check.that(bench.indexOf("this.write(now);") > bench.indexOf("return false;"), "worked out before it is written");
        Check.that(code("server/ProgressServer").contains("Vigors.worth(victim) * c.xp(\"kill_per_health\")") && code("server/BladeServer").contains("Vigors.worth(target)")
            && code("server/Minds").contains("Vigors.worth(who) / 9.0"), "a longer bar pays nobody more, and frightens nobody more");
        String fighter = code("npc/SeaFighter");
        Check.that(fighter.contains("this.m_21153_(this.m_21233_() * whole);"), "and leaving the world does not heal them");
        for (String body : List.of("npc/Civilian", "npc/SeaFighter")) {
            Check.that(code(body).contains("ChoreServer.drives(this, level, now)") && code(body).contains("Vigors.tick(this, now)") && code(body).contains("Vigors.set(this, !player.isEmpty())"), "both kinds of them: " + body);
        }
    }

    private static int count(String in, String what) {
        int out = 0;
        for (int at = in.indexOf(what); at >= 0; at = in.indexOf(what, at + 1)) {
            out++;
        }
        return out;
    }
}
