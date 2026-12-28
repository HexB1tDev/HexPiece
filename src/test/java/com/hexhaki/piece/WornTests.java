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

import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyJewels;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.jewel.Habit;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelLoot;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.Worn;
import com.hexhaki.piece.jewel.WornArt;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.HeartLines;
import com.hexhaki.piece.npc.JewelLines;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** The jewels as they are worn: every piece's shape and place, how it keeps to a body that moves, who may put on what, a partner's habits and words, the jeweler. */
public final class WornTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final Path ASSETS = Path.of("src/main/resources/assets/hexhaki");
    /** The most faces a piece may have: a crowd wears them. */
    private static final int MOST = 1_400;

    public static void main(String[] args) throws Exception {
        places();
        shapes();
        bodies();
        dances();
        habits();
        words();
        jeweler();
        wiring();
        Check.done("WornTests");
    }

    static List<Jewel> pieces() {
        List<Jewel> out = new ArrayList<>();
        for (Jewel j : Jewel.values()) {
            if (Wear.of(j) != null) {
                out.add(j);
            }
        }
        return out;
    }

    static int with(Jewel j, Wear place) {
        Jewel[] worn = new Jewel[Wear.PLACES];
        worn[place.ordinal()] = j;
        return Wear.pack(worn);
    }

    static void places() {
        Check.that(pieces().size() == 37, "every ring, chain, earring, bracelet and crown: " + pieces().size());
        for (Jewel j : Jewel.values()) {
            Check.that((Wear.of(j) == null) == (j.kind == Jewel.Kind.GEM || j.kind == Jewel.Kind.REGALIA && Wear.of(j) == null), "what is made to be worn is worn: " + j);
        }
        Random r = new Random(5);
        for (int k = 0; k < 4_000; k++) {
            Jewel[] worn = new Jewel[Wear.PLACES];
            for (Wear w : Wear.values()) {
                Jewel[] all = w.pieces();
                worn[w.ordinal()] = r.nextInt(3) == 0 ? null : all[r.nextInt(all.length)];
            }
            int packed = Wear.pack(worn);
            for (Wear w : Wear.values()) {
                Check.that(Wear.at(packed, w) == worn[w.ordinal()], "told as it is: " + w);
                int less = Wear.without(packed, w);
                for (Wear other : Wear.values()) {
                    Check.that(Wear.at(less, other) == (other == w ? null : worn[other.ordinal()]), "one off, the others stay");
                }
            }
            Jewel next = pieces().get(r.nextInt(37));
            int then = Wear.with(packed, next);
            int changed = 0;
            for (Wear w : Wear.values()) {
                changed += Wear.at(then, w) != Wear.at(packed, w) ? 1 : 0;
            }
            Check.that(changed <= 1 && (Wear.at(then, Wear.of(next)) == next || Wear.of(next) == Wear.RIGHT_HAND && Wear.at(then, Wear.LEFT_HAND) == next), "one goes on where it belongs: " + next);
        }
        Check.that(Wear.at(Wear.with(with(Jewel.GOLD_BAND, Wear.RIGHT_HAND), Jewel.DRAGON_RING), Wear.LEFT_HAND) == Jewel.DRAGON_RING, "a second ring on the other hand");
        List<Jewel> pack = Wear.among(java.util.Arrays.asList(Jewel.GARNET, null, Jewel.GOLD_HOOPS, Jewel.DRAGON_RING, Jewel.GOLD_HOOPS));
        Check.that(pack.equals(List.of(Jewel.DRAGON_RING, Jewel.GOLD_HOOPS)), "of a pack, each once and the finest first: " + pack);
    }

    /** What {@code jewel} looks like in {@code place}. */
    static JewelMesh mesh(Jewel jewel, Wear place, WornArt.Chest chest, boolean slim) {
        return switch (place) {
            case HEAD -> JewelMesh.head(jewel, 0.0);
            case EARS -> JewelMesh.ears(jewel, new double[] {0, 1, 0}, 0.0);
            case NECK -> JewelMesh.neck(jewel, chest);
            default -> JewelMesh.arm(jewel, place, place != Wear.LEFT_HAND, slim);
        };
    }

    static void shapes() {
        for (Jewel j : pieces()) {
            for (Wear place : Wear.values()) {
                if (Wear.of(j) != place && !(place == Wear.LEFT_HAND && Wear.of(j) == Wear.RIGHT_HAND)) {
                    continue;
                }
                JewelMesh mesh = mesh(j, place, WornArt.Chest.SHIRT, false);
                Check.that(mesh.faces() >= 16 && mesh.faces() <= MOST, "a real shape, and not too dear: " + j + " " + mesh.faces());
                double[] box = {9, 9, 9, -9, -9, -9};
                mesh.plain((at, nx, ny, nz, rgb) -> {
                    Check.near(Math.sqrt(nx * nx + ny * ny + nz * nz), 1.0, 0.01, "a face has its way: " + j);
                    for (int i = 0; i < 12; i++) {
                        Check.that(Double.isFinite(at[i]), "somewhere: " + j);
                        box[i % 3] = Math.min(box[i % 3], at[i]);
                        box[3 + i % 3] = Math.max(box[3 + i % 3], at[i]);
                    }
                });
                // (model pixels) nothing of a crown at the feet, of a ring at the shoulder, or far off the body
                double[] most = switch (place) {
                    case HEAD -> new double[] {-6.5, -17, -6.5, 6.5, -4.5, 6.5};
                    case EARS -> new double[] {-7.5, -8.5, -2.5, 7.5, 1.5, 3.0};
                    case NECK -> new double[] {-6, -2, -5.5, 6, 11, 3.5};
                    default -> new double[] {-6.5, 5, -4.5, 5.5, 11, 4.5};
                };
                for (int i = 0; i < 3; i++) {
                    Check.that(box[i] >= most[i] && box[i + 3] <= most[i + 3], j + " in its place (" + place + "): " + java.util.Arrays.toString(box));
                }
            }
        }
        // an earring hangs straight down from the ear, not up past it nor out to the side
        for (Jewel j : new Jewel[] {Jewel.PEARL_EARRINGS, Jewel.EMERALD_EARRING}) {
            double[] low = {0, 0, 0};
            JewelMesh.ears(j, new double[] {0, 1, 0}, 0.0).plain((at, nx, ny, nz, rgb) -> {
                for (int i = 0; i < 12; i += 3) {
                    low[0] = Math.max(low[0], at[i + 1]);
                    low[1] = Math.min(low[1], at[i + 1] + 4.0);
                    low[2] = Math.max(low[2], Math.abs(at[i]));
                }
            });
            Check.that(low[2] < 5.9, "close to the cheek: " + j + " " + low[2]);
        }
    }

    /** A necklace keeps to the chest as it is: at every height it stands no further off the skin than its own stones do, and nothing of its front is under it. */
    static void bodies() {
        // flat, at rest, and thrown as far up, down and aside as a chest ever goes
        double up = FemaleBody.rise(new double[] {0.5, 0, 0, 0}, 1.0F);
        double low = FemaleBody.rise(new double[] {-0.5, 0, 0, 0}, 1.0F);
        double aside = FemaleBody.aside(new double[] {0, 0, 0.5, 0}, 1.0F);
        Check.that(up > 0.5 && low < -0.5 && aside > 0.3, "it moves: " + up + " " + low + " " + aside);
        for (double[] bust : new double[][] {{0, 0, 0}, {1, 0, 0}, {1, up, 0}, {1, low, 0}, {1, 0, aside}, {0.6, low, -aside}}) {
            for (double over : new double[] {WornArt.Chest.SHIRT.over(), WornArt.Chest.PLATE.over()}) {
                WornArt.Chest chest = new WornArt.Chest(over, bust[0], bust[1], bust[2], 0.0);
                WornArt.Chest skin = new WornArt.Chest(0.0, bust[0], bust[1], bust[2], 0.0);
                for (Jewel j : pieces()) {
                    if (Wear.of(j) != Wear.NECK) {
                        continue;
                    }
                    double[] seen = {0, 0, 0};
                    JewelMesh.neck(j, chest).plain((at, nx, ny, nz, rgb) -> {
                        for (int i = 0; i < 12; i += 3) {
                            if (Math.abs(at[i]) < 3.4 && at[i + 1] > 0.6 && at[i + 2] < 0.0) {
                                double off = skin.front(at[i], at[i + 1]) - at[i + 2];
                                seen[0]++;
                                seen[1] += off < -0.05 ? 1 : 0;
                                seen[2] = Math.max(seen[2], off - over);
                            }
                        }
                    });
                    Check.that(seen[0] > 20 && seen[1] / seen[0] < 0.12, j + " is not under the skin (" + java.util.Arrays.toString(bust) + ", " + over + "): " + seen[1] + " of " + seen[0]);
                    Check.that(seen[2] < 3.2, j + " lies on it (" + java.util.Arrays.toString(bust) + ", " + over + "): " + seen[2]);
                }
            }
        }
        // whatever the pose, a jewel goes where the skin under it goes: the same fold, the same place
        Random r = new Random(11);
        for (int k = 0; k < 300; k++) {
            ClothDrape.Pose pose = new ClothDrape.Pose().rest(k % 2 == 0);
            pose.bodyAxis = r.nextFloat() * 6.28F;
            pose.bodyBend = r.nextFloat() * 1.6F - 0.8F;
            pose.torsoAxis = r.nextFloat() * 6.28F;
            pose.torsoBend = r.nextFloat() * 1.6F - 0.8F;
            for (float[] limb : pose.limb) {
                limb[0] = r.nextFloat() * 6.28F;
                limb[1] = r.nextFloat() * 3.0F - 1.5F;
            }
            for (float[] part : pose.part) {
                for (int i = 0; i < 6; i++) {
                    part[i] += r.nextFloat() * 2.0F - 1.0F;
                }
            }
            for (int part = ClothGeo.BODY; part <= ClothGeo.LEFT_ARM; part++) {
                float[] a = {r.nextFloat() * 8 - 4, r.nextFloat() * 11, r.nextFloat() * 6 - 3};
                float[] b = a.clone();
                new ClothDrape.Way(pose, part).put(a, 0);
                ClothDrape.carry(b, part, pose);
                Check.that(Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) + Math.abs(a[2] - b[2]) < 0.004F, "a jewel goes with the skin under it: part " + part + " " + java.util.Arrays.toString(a)
                    + " " + java.util.Arrays.toString(b));
            }
            int[] faces = new int[1];
            Worn.lay(Wear.with(Wear.with(with(Jewel.MOON_NECKLACE, Wear.NECK), Jewel.GOLD_HOOPS), Jewel.SAPPHIRE_RING), 0, pose, new float[] {0, 0, 0, 0.4F, 0.3F, 0.2F, 1, 1, 1}, 0.0,
                WornArt.Chest.SHIRT, new double[] {0, 1, 0}, (at, nx, ny, nz, rgb) -> {
                    faces[0]++;
                    for (double v : at) {
                        Check.that(Double.isFinite(v) && Math.abs(v) < 60.0, "on the body");
                    }
                });
            Check.that(faces[0] > 200, "all of it drawn");
        }
    }

    /** On two who dance: the bracelet round the wrist, the ring by the hand, the earrings by the head, all through every figure. */
    static void dances() {
        CosyBody.Figure figure = CosyBody.Figure.PLAIN;
        int bracelet = with(Jewel.GOLD_BAND, Wear.RIGHT_HAND) | with(Jewel.DIAMOND_BRACELET, Wear.WRIST);
        int ears = with(Jewel.PEARL_EARRINGS, Wear.EARS) | with(Jewel.RUBY_CROWN, Wear.HEAD);
        double[] size = {1.0, 1.0};
        for (DanceMove move : DanceMove.values()) {
            for (double age = 2; age < 40; age += 6) {
                double[] c = DanceTests.at(8 + age / 10.0, move, age, size, new double[com.hexhaki.piece.cosy.CosyStand.LEGS]);
                for (int body : new int[] {CosyScene.ME, CosyScene.HEAD}) {
                    double[][] a = new double[3][3];
                    CosyBody.arm(c, body, 0, figure.shoulders(), a);
                    double[] head = new double[3];
                    CosyScene.head(c, body, 0, -4, 0, head);
                    CosyJewels.draw(bracelet, 0, c, body, figure, (rgb, at, nx, ny, nz) -> Check.that(far(at, a[1]) < 0.55, move + ": round the hand's own end of the arm: " + far(at, a[1])));
                    CosyJewels.draw(ears, 0, c, body, figure, (rgb, at, nx, ny, nz) -> Check.that(far(at, head) < 0.95, move + ": on the head: " + far(at, head)));
                }
            }
        }
    }

    static double far(double[] at, double[] from) {
        double most = 0.0;
        for (int i = 0; i < 12; i += 3) {
            most = Math.max(most, Math.sqrt((at[i] - from[0]) * (at[i] - from[0]) + (at[i + 1] - from[1]) * (at[i + 1] - from[1]) + (at[i + 2] - from[2]) * (at[i + 2] - from[2])));
        }
        return most;
    }

    /** When and how much a partner wears of what they were given. */
    static void habits() {
        Jewel[] on = {Jewel.RUBY_CROWN, Jewel.PEARL_EARRINGS, Jewel.CORSAIR_NECKLACE, Jewel.DIAMOND_BRACELET, Jewel.DRAGON_RING, Jewel.GOLD_BAND};
        int all = Wear.pack(on);
        double[] hours = new double[3];
        for (int seed : new int[] {3, -77, 123_456_789, Integer.MIN_VALUE}) {
            Set<Integer> outfits = new HashSet<>();
            for (Habit habit : Habit.values()) {
                Set<Long> days = new HashSet<>();
                for (long t = 24_000L * 9; t < 24_000L * 69; t += 200) {
                    int worn = habit.worn(all, t, seed, -5L);
                    boolean night = ShipLife.night(t, seed, false);
                    long into = Math.floorMod(t, 24_000L);
                    Check.that(worn == 0 || !night || habit == Habit.MORE && into < ShipLife.BEDTIME + ShipLife.BEDTIME_SPREAD + 3_500, habit + ": none in the night: " + into);
                    for (Wear w : Wear.values()) {
                        Check.that(Wear.at(worn, w) == null || Wear.at(worn, w) == Wear.at(all, w), "only their own");
                    }
                    Check.that(habit != Habit.MORE || worn == all || worn == 0, "all of them");
                    Check.that(habit != Habit.LESS || Integer.bitCount(places(worn)) <= 1, "one at most");
                    Check.that(habit != Habit.WHATEVER || night || worn != 0, "something every day");
                    hours[habit.ordinal()] += Integer.bitCount(places(worn));
                    if (worn != 0) {
                        days.add(Habit.day(t, seed));
                    }
                    if (habit == Habit.WHATEVER && worn != 0) {
                        outfits.add(worn);
                    }
                    Check.that(night && habit != Habit.MORE || habit.worn(all, t, seed, Habit.day(t, seed)) == all || worn == 0 && night, habit + ": what was given today is worn today: " + into);
                    Check.that(habit.worn(0, t, seed, 0L) == 0, "none given, none worn");
                }
                Check.that(habit == Habit.LESS ? days.size() >= 5 && days.size() <= 28 : days.size() >= 60, habit + " on " + days.size() + " of 60 days");
            }
            Check.that(outfits.size() >= 10, "their own mind every day: " + outfits.size());
        }
        Check.that(hours[1] > hours[0] * 1.6 && hours[0] > hours[2] * 8, "more, as they like, and seldom: " + java.util.Arrays.toString(hours));
        Check.that(Habit.byOrdinal(1) == Habit.MORE && Habit.byOrdinal(9) == Habit.WHATEVER && Habit.byOrdinal(-1) == Habit.WHATEVER, "what a save holds");
    }

    static int places(int worn) {
        int out = 0;
        for (Wear w : Wear.values()) {
            out |= Wear.at(worn, w) == null ? 0 : 1 << w.ordinal();
        }
        return out;
    }

    static void words() throws Exception {
        HeartLines lines = JewelLines.get();
        for (String word : JewelLines.words()) {
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                Set<String> heard = new HashSet<>();
                for (int roll = 0; roll < 60; roll++) {
                    String line = com.hexhaki.piece.npc.WantLines.about(lines.pick(word, temper.name(), roll, "Hex", 0), "Moon Necklace");
                    heard.add(line);
                    Check.that(!line.isEmpty() && line.length() <= 150 && !line.contains("{") && !line.contains("%"), "a line for " + word + ", " + temper + ": " + line);
                }
                Check.that(heard.size() >= 2, "more than one line for " + word + ", " + temper);
            }
        }
        Set<String> known = new HashSet<>(JewelLines.words());
        for (String line : Files.readAllLines(Path.of("src/main/resources" + JewelLines.PATH))) {
            Check.that(line.isBlank() || line.startsWith("#") || known.contains(line.substring(0, line.indexOf(' '))), "said some time: " + line);
        }
        for (String word : List.of("sulk_jewels", "forgiven_jewels")) {
            Check.that(!HeartLines.get().pick(word, "KIND", 3, "Hex", 0).isEmpty(), "cross over the jewels, and over it: " + word);
        }
        for (Jewel j : pieces()) {
            Check.that(!JewelLines.colour(j).isEmpty(), "it has a colour to like: " + j);
        }
    }

    static void jeweler() throws Exception {
        SeaTalk.Trade trade = SeaTalk.Trade.JEWELER;
        Check.that(trade.title.equals("Jeweler") && Goods.kinds(trade).equals(List.of(Goods.Kind.JEWELS)), "buys jewelry, and deals in nothing else");
        Check.that(Goods.dealt(trade, 3L, 4L, 5L).isEmpty(), "and sells none");
        for (Jewel j : Jewel.values()) {
            Goods.Good g = Goods.of("hexhaki:" + j.item);
            int best = Market.pays(g, Goods.share(trade, g), 0.0, 1);
            int merchant = Market.pays(g, Goods.share(SeaTalk.Trade.MERCHANT, g), 0.0, 1);
            Check.that(best > merchant && merchant > best * 0.8 && best < j.worth, "a jeweler pays more than a merchant, and never more than it is worth: " + j + " " + best + " " + merchant);
            Check.that(j.rank.ordinal() < JewelLoot.NOBLE || JewelLoot.noble(j, 7) > best, "and a noble more for the finest: " + j);
        }
        Check.near(Goods.share(SeaTalk.Trade.MERCHANT, Goods.of("minecraft:wheat")), 1.0, 0.0, "a merchant's other goods at their price");
        int looks = 0;
        for (int look = 0; look < CivilianRules.LOOKS.length; look++) {
            if (CivilianRules.trade(look) == trade) {
                looks++;
                Check.that(look >= CivilianRules.ORDINARY, "never one who only passes through: " + look);
                for (String end : new String[] {"", "_own", "_closed", "_swim"}) {
                    Check.that(Files.exists(ASSETS.resolve("textures/piece/npc/civilian_" + look + end + ".png")), "drawn: " + look + end);
                }
            }
        }
        Check.that(looks == 4, "two men and two women: " + looks);
        String gifts = Files.readString(SRC.resolve("server/JewelGifts.java"));
        Check.that(gifts.contains("over(own(npc), saved") && !gifts.contains("give(player, own"), "what a jeweler wears of the shop's is nobody's to take");
        Check.that(com.hexhaki.piece.npc.Robbery.loot(trade, false, new Random(4)::nextInt).stream().noneMatch(t -> t.item().contains("jewel_")), "nor to rob");
    }

    static void wiring() throws Exception {
        String server = Files.readString(SRC.resolve("server/JewelServer.java"));
        Check.that(server.contains("carried(player.m_150109_().f_35974_, name)") && server.contains("wear(player, stack);"), "worn from the menu only out of the player's own pack");
        int put = server.indexOf("ItemStack old = put(kept, place, stack);");
        int taken = server.indexOf("stack.m_41774_(1);", put);
        Check.that(put > 0 && taken > put && server.indexOf("WorkshopServer.give(player, old);", taken) > taken, "the one worn leaves the stack, the one it takes the place of comes back");
        Check.that(server.contains("one.m_41764_(1)"), "one of a stack");
        Check.that(Files.readString(SRC.resolve("server/LegendServer.java")).contains("case \"wear\" -> JewelServer.wear(player, about);"), "the page asks, the server looks");
        String gifts = Files.readString(SRC.resolve("server/JewelGifts.java"));
        Check.that(gifts.contains("Hearts.crosses(npc, Hearts.OVER_JEWELS)") && gifts.contains("if (home) {"), "all of them borrowed is minded; one brought home is no new gift");
        String talk = Files.readString(SRC.resolve("npc/SeaTalk.java"));
        Check.that(talk.contains("JEWELS(\"About what you're wearing...\")"), "asked about in their talk");
        String protocol = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        java.util.regex.Matcher number = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(protocol);
        Check.that(number.find() && Integer.parseInt(number.group(1)) >= 133, "an older client is turned away");
    }
}
