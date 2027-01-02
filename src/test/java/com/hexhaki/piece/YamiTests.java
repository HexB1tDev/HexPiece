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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.npc.PowerLines;
import com.hexhaki.piece.server.YamiKit;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.yami.DarkArt;
import com.hexhaki.piece.yami.DarkMoves;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.Ink;
import com.hexhaki.piece.yami.OwnView;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import javax.imageio.ImageIO;

/**
 * The Yami Yami no Mi: its place among the fruits (Mythical, a Logia nothing passes through), its keys, the Hoard, the hold by the neck and
 * the kick that ends it, what it does to every other Devil Fruit, its clips and first-person hands, its sounds, its one picture (black and
 * grey alone), its effects finite and within the draw budget, and its wiring.
 */
public final class YamiTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    static final Path RES = Path.of("src/main/resources/assets/hexhaki/");
    /** Every clip of its own moves; the two whose arms are not the eater's have no first-person hand. */
    static final String[] CLIPS = {"awaken", "ball", "call", "close", "devour", "fist", "grip", "hole", "kick", "liberate", "punch", "rain", "reach",
        "rip", "rise", "sink", "slam", "snap", "spread", "vortex", "world"};
    static final Set<String> KICKS = Set.of("kick");

    private YamiTests() {
    }

    public static void main(String[] args) throws Exception {
        fruit();
        kit();
        hoard();
        hold();
        clock();
        clips();
        hands();
        sounds();
        picture();
        effects();
        sealed();
        wiring();
        talk();
        Check.done("YamiTests");
    }

    /** The last of the fruits (every saved fruit keeps its id), Mythical, with its lore and its picture of 64 by 64. */
    static void fruit() throws Exception {
        Fruit[] all = Fruit.values();
        Check.that(Fruit.YAMI.ordinal() == all.length - 1, "the Yami fruit after every other");
        Check.that(FruitRanks.of(Fruit.YAMI) == FruitRanks.Rank.MYTHICAL, "it is Mythical");
        FruitLore.Lore lore = FruitLore.LORE.get("YAMI");
        Check.that(lore != null && lore.kind().equals("Logia"), "its lore: a Logia");
        Check.that(Files.readString(RES.resolve("lang/en_us.json")).contains("\"item.hexhaki.yami_yami_no_mi\": \"" + lore.colour() + "§l"), "its name in its colour, bold");
        BufferedImage icon = ImageIO.read(RES.resolve("textures/item/yami_yami_no_mi.png").toFile());
        Check.that(icon.getWidth() == 64 && icon.getHeight() == 64, "its icon 64 by 64");
        Check.that(Files.mismatch(Path.of("input/yami/yami_yami_no_mi.png"), RES.resolve("textures/item/yami_yami_no_mi.png")) < 0, "its icon is the original picture, byte for byte");
        BufferedImage held = ImageIO.read(RES.resolve("textures/mob_effect/darkness_held.png").toFile());
        Check.that(held.getWidth() == 18 && held.getHeight() == 18, "the effect's icon 18 by 18");
    }

    /** Seven keys and two things it simply is. */
    static void kit() {
        List<FruitMove> moves = new YamiKit().moves();
        String[][] want = {{"Black Vortex", "[Z]"}, {"Black Hole", "[X]"}, {"Liberation", "[C]"}, {"Sink", "[V]"}, {"Devour", "[B]"}, {"Singularity", "[N]"},
            {"The Dark Awakens", "[M]"}, {"The Hoard", "passive"}, {"Body of Darkness", "passive"}};
        Check.that(new YamiKit().fruit() == Fruit.YAMI && moves.size() == want.length, "seven moves and two passives");
        for (int i = 0; i < want.length; i++) {
            Check.that(moves.get(i).name().equals(want[i][0]) && moves.get(i).key().startsWith(want[i][1]), want[i][0] + " on " + want[i][1]);
        }
        Check.that(YamiKit.pressed(com.hexhaki.piece.server.SoruKit.N_SLOT) == YamiKit.SINGULARITY && YamiKit.pressed(com.hexhaki.piece.server.SoruKit.M_SLOT) == YamiKit.AWAKEN,
            "N and M by their own numbers");
        for (int i = 0; i < 5; i++) {
            Check.that(YamiKit.pressed(moves.get(i).slot()) == moves.get(i), moves.get(i).name() + " by its key's number");
        }
        Check.near(YamiKit.DRAWN_IN, 1.2, 1.0E-6, "every blow hurts a fifth more");
    }

    static void hoard() {
        Hoard h = new Hoard();
        Check.that(h.held() == 0.0 && !h.full(), "empty at first");
        Check.near(h.feed(30.0), 30.0, 1.0E-9, "fed what there is room for");
        Check.near(h.feed(500.0), 70.0, 1.0E-9, "and no more than that");
        Check.that(h.full(), "full");
        Check.near(h.feed(-20.0), 0.0, 1.0E-9, "nothing is ever fed out of it");
        Check.near(h.spend(true), 1.0, 1.0E-9, "a full one throws with all its might");
        Check.near(h.held(), Hoard.FULL - Hoard.AWAKE_COST, 1.0E-9, "awake a part of it alone goes");
        h.spend(false);
        Check.that(h.held() == 0.0, "asleep all of it goes");
        Check.near(h.spend(false), Hoard.LEAST_POWER, 1.0E-9, "an empty one still throws a little");
        for (int i = 0; i < Hoard.KEPT + 5; i++) {
            h.keep(i);
        }
        int[] out = h.throwOut(4);
        Check.that(out.length == 4 && out[0] == Hoard.KEPT + 4 && out[3] == Hoard.KEPT + 1, "the newest blocks come out first");
        Check.that(h.throwOut(100).length == Hoard.KEPT - 4, "and the rest once each");
        Check.that(h.throwOut(100).length == 0, "then there are none");
        Check.near(Hoard.blow(0.5), Hoard.BLOW_LEAST, 1.0E-9, "a small blow devoured is worth something");
        Check.near(Hoard.blow(1000.0), Hoard.BLOW_MOST, 1.0E-9, "a huge one has its limit");
    }

    /** Held by the neck at arm's length, lifted off the ground, let down a little at last; the kick's reach. */
    static void hold() throws Exception {
        Check.near(YamiClock.neck(0.0), YamiClock.NECK_LOW, 1.0E-6, "taken where a throat is");
        Check.near(YamiClock.neck(YamiClock.LIFTS), YamiClock.NECK_HIGH, 1.0E-6, "and lifted");
        Check.that(YamiClock.NECK_HIGH - YamiClock.NECK_LOW > 0.2, "the feet leave the ground");
        Check.that(YamiClock.GRIP_HELD > YamiClock.GRIP && YamiClock.GRIP_LEAST < YamiClock.GRIP, "held longer while the key is");
        Check.that(YamiClock.KICK_SPEED >= 2.0, "the kick throws far");
        String moves = Files.readString(SRC.resolve("server/YamiMoves.java"));
        Check.that(moves.contains("YamiClock.KICKED") && moves.contains("YamiClock.NECKED"), "the hold and the kick are told to everyone who sees them");
        float[][] limp = StylePoser.sample("yami_choked", 30.0F);
        Check.that(limp != null, "the held one hangs by a clip of their own");
        float[][] kick = StylePoser.sample("yami_kick", YamiClock.KICKS);
        float most = Math.min(kick[4][3], kick[5][3]);
        Check.that(most < -60.0F, "a leg is up in the chest as the kick lands: " + most);
    }

    static void clock() {
        Check.near(YamiClock.dark(0.0, 1.0E6), 0.0, 1.0E-6, "the sun goes out, not at once");
        Check.near(YamiClock.dark(YamiClock.WORLD_DARK + 5, 1.0E6), 1.0, 1.0E-6, "but entirely");
        Check.near(YamiClock.dark(200.0 + YamiClock.WORLD_FIST + YamiClock.WORLD_FADES + 2, 200.0), 0.0, 1.0E-6, "and comes back after the fist");
        Check.that(YamiClock.AWAKE_FOR == 1200, "awake for a minute");
        Check.that(YamiClock.FX == 1100 && YamiClock.LAST < 1200, "its messages in a hundred of their own");
        Check.near(OwnView.trails(22.0, 30.0), 22.0, 1.0E-9, "a torrent far off has its whole body");
        Check.that(OwnView.trails(22.0, 6.0) <= 6.0, "and never reaches back into the eye");
    }

    /** No head keyed, no back bent, no leg but the kick's. */
    static void clips() throws Exception {
        for (String name : CLIPS) {
            String json = Files.readString(RES.resolve("player_animation/yami_" + name + ".json"));
            Check.that(json.contains("\"degrees\": true") && !json.contains("\"head\""), name + ": in degrees, the head left alone");
            boolean legs = json.contains("\"leftLeg\"") || json.contains("\"rightLeg\"");
            Check.that(legs == KICKS.contains(name), name + ": the legs move in a kick alone");
            for (float t = 0.0F; t <= StylePoser.length("yami_" + name); t += 1.0F) {
                float[][] pose = StylePoser.sample("yami_" + name, t);
                Check.that(Math.abs(pose[0][3] * pose[0][StylePoser.WEIGHT]) <= 14.0F, name + " stands upright at " + t + ": " + pose[0][3]);
            }
        }
    }

    static void hands() {
        double[] fist = {0.42, -0.42, -0.85};
        double[] m = new double[6];
        double[] at = new double[3];
        double[] was = new double[3];
        for (String name : CLIPS) {
            String clip = "yami_" + name;
            if (name.equals("world") && !HandMoves.moves(clip)) {
                continue;
            }
            Check.that(HandMoves.moves(clip), "hands: " + clip + " moves the first-person hand");
            double most = 0.0;
            for (int i = 0; i <= 320; i++) {
                HandMoves.at(clip, i * 0.25, m);
                HandMoves.apply(m, fist, at);
                if (i > 0) {
                    most = Math.max(most, Math.sqrt((at[0] - was[0]) * (at[0] - was[0]) + (at[1] - was[1]) * (at[1] - was[1]) + (at[2] - was[2]) * (at[2] - was[2])));
                }
                System.arraycopy(at, 0, was, 0, 3);
            }
            Check.that(most < 0.25, "hands: " + clip + " never jumps the fist: " + most);
        }
    }

    static void sounds() throws Exception {
        String json = Files.readString(RES.resolve("sounds.json"));
        String lang = Files.readString(RES.resolve("lang/en_us.json"));
        for (String[] event : YamiSounds.EVENTS) {
            int at = json.indexOf("\"" + event[0] + "\": {");
            Check.that(at >= 0, event[0] + " in sounds.json");
            Check.that(json.substring(at, json.indexOf("\n  }", at)).contains("\"minecraft:"), event[0] + " is a sound of the game's own");
            Check.that(lang.contains("\"subtitles.hexhaki." + event[0] + "\""), event[0] + "'s subtitle");
        }
        Check.that(Files.readString(SRC.resolve("PieceSounds.java")).contains("com.hexhaki.piece.yami.YamiSounds.EVENTS"), "its sounds registered");
    }

    /** The one picture: the size the drawing counts on, and not a colour in it: black, and the grey that shows its shape. */
    static void picture() throws Exception {
        BufferedImage ink = ImageIO.read(RES.resolve("textures/piece/ink.png").toFile());
        Check.that(ink.getWidth() == (int) Ink.WIDE && ink.getHeight() == (int) Ink.HIGH, "the picture's size");
        long seen = 0;
        long black = 0;
        int coloured = 0;
        for (int y = 0; y < ink.getHeight(); y += 3) {
            for (int x = 0; x < ink.getWidth(); x += 3) {
                int p = ink.getRGB(x, y);
                if (p >>> 24 < 128) {
                    continue;
                }
                int r = p >> 16 & 255;
                int g = p >> 8 & 255;
                int b = p & 255;
                seen++;
                black += Math.max(r, Math.max(g, b)) < 40 ? 1 : 0;
                coloured = Math.max(coloured, Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)));
            }
        }
        Check.that(coloured <= 24, "no colour anywhere in the darkness: " + coloured);
        Check.that(black > seen * 0.6, "most of it is pure black: " + 100 * black / Math.max(1, seen) + "%");
    }

    interface Draw {
        void at(Ink ink, double t);
    }

    /** One effect over its life: every corner finite, on the picture, and how many quads it takes at most. */
    static long most(String what, double until, Draw draw) {
        long[] count = {0};
        boolean[] fine = {true};
        Ink ink = (xyz, uv, alpha) -> {
            count[0]++;
            for (double v : xyz) {
                fine[0] &= Double.isFinite(v) && Math.abs(v) < 400.0;
            }
            for (float v : uv) {
                fine[0] &= v >= -0.0001F && v <= 1.0001F || Float.isFinite(v) && Math.abs(v) < 64.0F;
            }
            fine[0] &= alpha >= 0.0 && alpha <= 1.0;
        };
        long most = 0;
        for (double t = 0.0; t <= until; t += 0.5) {
            count[0] = 0;
            draw.at(ink, t);
            most = Math.max(most, count[0]);
        }
        Check.that(fine[0], what + ": every corner finite, its strength from 0 to 1");
        Check.that(most > 0, what + " is drawn");
        return most;
    }

    static void effects() {
        long most = 0;
        most = Math.max(most, most("the reach", DarkMoves.REACH_LIFE, (i, t) -> DarkMoves.reach(i, 0, 1, 2, 3, 1, 14, t, t, 1)));
        most = Math.max(most, most("the vortex", 60, (i, t) -> DarkMoves.vortex(i, 0, 1.4, 6, 0, 0, -1, YamiClock.MOUTH_SIZE, Math.min(1, t / 8), 20, 0, t, 2)));
        most = Math.max(most, most("the pit", YamiClock.PIT_LIFE - 1, (i, t) -> DarkMoves.pit(i, 0, 0, 8, YamiClock.PIT_SIZE, t, YamiClock.PIT_LIFE, t, 3, null)));
        most = Math.max(most, most("the burst", DarkMoves.burstLife(3.0) - 1, (i, t) -> DarkMoves.burst(i, 0, 1, 8, 0, 0, 1, 3.0, t, 0, t, 4)));
        most = Math.max(most, most("the torrent", 30, (i, t) -> DarkMoves.torrent(i, 0, 1.4, 6 + t, 0, 0, 1, 2.2, Math.min(DarkMoves.TORRENT_BODY, 1 + t), 0, t, 5)));
        most = Math.max(most, most("the ball in the air", 52, (i, t) -> DarkMoves.hang(i, 0, 4, 14, t, YamiClock.HANGS, YamiClock.HANG_PULLS, 0, t, 6)));
        Check.that(most < 2500, "each move's effects are light to draw: " + most + " quads at most");
        long great = most("the nova", DarkMoves.novaLife(YamiClock.NOVA_SIZE) - 1, (i, t) -> DarkMoves.nova(i, 0, 4, 16, YamiClock.NOVA_SIZE, t, 0, t, 7));
        great = Math.max(great, most("the spread", 80, (i, t) -> DarkMoves.spread(i, 0, 0, 0, YamiClock.spread(t, YamiClock.SPREAD_SIZE), 0, t, 8, null)));
        great = Math.max(great, most("the Black World", 150, (i, t) -> DarkMoves.world(i, 0, 0, 0, YamiClock.WORLD_SIZE, t, 120, t, 9, null)));
        Check.that(great < 5000, "the greatest ones too: " + great + " quads at most");
        long hand = most("the black hand", 60, (i, t) -> DarkArt.glove(i, 0, 1, 0, 0, 1, 0.5, 1, 0, 0, 0.14, 1, t, 10));
        Check.that(hand < 400, "the hand that is always there hardly costs anything: " + hand + " quads");
    }

    /** What makes it the end of every other fruit, without one line in the fruits' own files. */
    static void sealed() throws Exception {
        String sea = Files.readString(SRC.resolve("FruitSea.java"));
        Check.that(sea.contains("dark("), "a body the darkness holds has no fruit, as in the sea");
        String seal = Files.readString(SRC.resolve("server/YamiSeal.java"));
        Check.that(seal.contains("kit.cancel(t);") && seal.contains("putOut(t);"), "the move it is in ends, and whatever it has in flight");
        Check.that(seal.contains("GearServerController.endGearFive(t, false)"), "Gear 5 ends by the original's own way out");
        Check.that(seal.contains("ticks = BOSS_SEAL;") && seal.contains("BOSS_SEAL + BOSS_REST"), "a boss is sealed briefly, and not again at once");
        Check.that(seal.contains("seaEffect("), "the arms of whoever it holds stay strong");
        Check.that(Files.readString(SRC.resolve("PieceEffects.java")).contains("darkness_held"), "the effect is registered");
    }

    static void wiring() throws Exception {
        String patch = Files.readString(Path.of("patch/PiecePatch.java"));
        Check.that(patch.contains("static final String[] YAMI = {\"yami\", \"Yami Yami no Mi\""), "added to the original's fruits");
        Check.that(Files.readString(SRC.resolve("HexPiece.java")).contains("Fruit.YAMI, com.hexhaki.piece.server.YamiKit::new"), "its kit registered");
        String fx = Files.readString(SRC.resolve("client/yami/YamiFx.java"));
        Check.that(fx.contains("ClientKits.KITS.put(Fruit.YAMI"), "its client kit");
        String uo = Files.readString(SRC.resolve("client/dragon/UoFx.java"));
        Check.that(uo.indexOf("YamiFx.accept") > 0 && uo.indexOf("YamiFx.accept") < uo.indexOf("ConquerorSparksClient.accept"),
            "its messages reach its client before the Conqueror's catch-all");
        String hand = Files.readString(SRC.resolve("client/HandPass.java"));
        Check.that(hand.contains("YamiFx.handWanted") && hand.contains("YamiFx.handPass"), "the black hand on the game's own first-person arm");
        StringBuilder all = new StringBuilder(fx);
        for (String file : new String[] {"YamiMoves", "YamiHole", "YamiFall", "YamiBall", "YamiWorld"}) {
            all.append(Files.readString(SRC.resolve("server/" + file + ".java")));
        }
        String text = all.toString();
        Check.that(text.contains("UoMoves.explode(") || text.contains("ConquerorAura.exploded("), "the Conqueror's lightning out of every blast");
        Check.that(!text.contains("impactLines"), "no black impact lines");
        String hud = Files.readString(SRC.resolve("client/yami/YamiHud.java"));
        Check.that(hud.contains("registerBelowAll(\"hexpiece_hoard\"") && hud.contains("HoardView.draw("), "the Hoard on its eater's screen");
        Check.that(hud.contains("Dusk.sky(") && hud.contains("ComputeFogColor"), "the sun goes out in a Black World");
    }

    static void talk() {
        Check.that(List.of(PowerLines.POWERS).contains("yami"), "people have words of their own for it");
    }
}
