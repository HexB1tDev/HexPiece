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
import com.hexhaki.piece.boss.BossGrounds;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyJewels;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Trove;
import com.hexhaki.piece.jewel.TroveArt;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.WornArt;
import com.hexhaki.piece.legend.Dread;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.WarlordRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** The ten named treasures: whom each is taken from, how often, what they look like on a body in every pose, and what they do and never do. */
public final class TroveTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final Path ASSETS = Path.of("src/main/resources/assets/hexhaki");

    public static void main(String[] args) throws Exception {
        ten();
        luck();
        small();
        worn();
        close();
        wiring();
        Check.done("TroveTests");
    }

    /** One for each vault, each warlord of a stronghold, the Kraken and Pyrrhax; each with its own name, colour, picture and model. */
    static void ten() throws Exception {
        String lang = Files.readString(ASSETS.resolve("lang/en_us.json"));
        Set<String> from = new HashSet<>();
        Set<Object> own = new HashSet<>();
        for (WarlordRules.Who w : WarlordRules.Who.values()) {
            if (w.keep != null) {
                from.add("warlord:" + w.key);
            }
        }
        from.addAll(Set.of("boss:" + BossGrounds.KRAKEN, "boss:" + BossGrounds.DRAGON, "vault:sun", "vault:dragon", "vault:deep"));
        Check.that(from.size() == 10 && Trove.values().length == 10, "ten of them: " + from);
        for (Trove t : Trove.values()) {
            Check.that(from.remove(t.source) && Trove.from(t.source) == t, "each foe and vault its own: " + t);
            Check.that(own.add(t.label) && own.add(t.colour) && own.add(t.perk), "no two alike: " + t);
            Check.that(lang.contains("\"item.hexhaki." + t.item + "\": \"" + t.label + "\""), "named the same everywhere: " + t);
            java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(ASSETS.resolve("textures/item/" + t.item + ".png").toFile());
            int drawn = 0;
            Set<Integer> shades = new HashSet<>();
            for (int i = 0; i < 64 * 64; i++) {
                int p = im.getRGB(i % 64, i / 64);
                drawn += p >>> 24 == 0 ? 0 : 1;
                shades.add(p);
            }
            Check.that(im.getWidth() == 64 && im.getHeight() == 64 && drawn > 500 && drawn < 3_300 && shades.size() > 40, "a drawn picture on nothing: " + t + " " + drawn + " " + shades.size());
            Check.that(Files.readString(ASSETS.resolve("models/item/" + t.item + ".json")).contains("hexhaki:item/" + t.item + "\""), "its model shows it: " + t);
            Check.that(Trove.of(t.key) == t && Trove.item("hexhaki:" + t.item) == t && Trove.coded(Trove.code(t)) == t && Trove.code(t) < Trove.OPEN, "told by its key, its item and its number: " + t);
            for (String rank : new String[] {"Common", "Rare", "Epic", "Legendary", "Mythical", "Ancient"}) {
                Check.that(!t.label.contains(rank), "no rank in its name: " + t);
            }
            Goods.Good g = Goods.of("hexhaki:" + t.item);
            Check.that(g != null && g.kind() == Goods.Kind.JEWELS && g.base() == Trove.WORTH && Goods.share(SeaTalk.Trade.JEWELER, g) == 1.0, "a town's jeweler buys it: " + t);
        }
        Check.that(from.isEmpty() && Trove.from("boss:none") == null && Trove.coded(0) == null && Trove.coded(11) == null && Trove.item("hexhaki:jewel_garnet") == null && Trove.item(null) == null, "nothing else");
        for (Jewel j : Jewel.values()) {
            Check.that(j.worth < Trove.WORTH, "above any jewel");
        }
    }

    /** Five on a server, one of whom does nothing else: each player's luck is their own, nobody waits for ever, and a second one is rare. */
    static void luck() {
        Random r = new Random(41);
        for (Trove t : new Trove[] {Trove.HALO, Trove.KASA, Trove.KRAKENLING, Trove.HORNS}) {
            boolean beast = t.source.startsWith("boss:");
            Check.that(t.beast() == beast, "a beast's or not: " + t);
            for (int depth = 0; depth <= Dread.DEEPEST; depth++) {
                int[] tries = new int[20_000];
                for (int i = 0; i < tries.length; i++) {
                    int missed = 0;
                    while (!t.found(missed, depth, r::nextDouble)) {
                        missed++;
                    }
                    tries[i] = missed + 1;
                }
                java.util.Arrays.sort(tries);
                int half = tries[tries.length / 2];
                int slow = tries[tries.length * 99 / 100];
                // a warlord or a vault pays once in three hours, a beast is seen once in many
                Check.that(beast ? half >= 3 && half <= 4 && slow <= 11 : half >= 5 && half <= 16 && slow <= 50,
                    t + ": half have it after " + half + " falls, all but one in a hundred after " + slow + ", at depth " + depth);
                if (depth > 0) {
                    Check.that(t.chance(0, depth) > t.chance(0, depth - 1) && t.chance(-1, depth) > t.chance(-1, depth - 1), "the deeper the oftener");
                }
                Check.that(t.chance(-1, depth) * 2 <= t.chance(0, depth), "whoever has found it finds another far less often: " + depth);
                Check.that(t.chance(-1, depth) / 1000.0 * Trove.WORTH < (beast ? 12_000 : 6_000), "no trade to live on: " + t.chance(-1, depth) / 1000.0 * Trove.WORTH);
            }
            Check.that(t.chance(0, 0) == (beast ? 150 : 30) && t.chance(500, 0) == 1000 && t.chance(3, 99) == t.chance(3, Dread.DEEPEST), "from the first chance to certain");
            for (int missed = 0; missed < 200; missed++) {
                Check.that(t.chance(missed + 1, 0) >= t.chance(missed, 0), "never worse for having missed");
            }
        }
    }

    /** What they do is small, and none of it is a blow's. */
    static void small() {
        for (Trove t : Trove.values()) {
            Check.that(!t.perk.toLowerCase(java.util.Locale.ROOT).matches(".*(damage|stronger|attack|strike).*") && t.perk.length() <= 56, "no harm in it, in a line: " + t.perk);
        }
        Check.that(Trove.FALL >= 0.5 && Trove.SEEN >= 0.5 && Trove.WIND <= 1.5 && Trove.SNEAK < 1.0, "small");
        Check.that(0.6 + Trove.STEP > 1.0 && 0.6 + Trove.STEP < 1.25, "up a block, not a fence");
        for (float step = -1.0F; step <= 1.0F; step += 0.05F) {
            float now = Trove.quick(step);
            Check.that(Math.abs(now) >= Math.abs(step) - 1.0E-6F && Math.signum(now) == Math.signum(step) && Math.abs(now) <= Math.max(Trove.SNEAK, Math.abs(step)) + 1.0E-6, "the same way and never past it: " + step);
        }
        Check.that(Math.abs(Trove.quick(0.3F) - Trove.SNEAK) < 1.0E-6 && Trove.quick(0.0F) == 0.0F && Math.abs(Trove.quick(-0.3F) + Trove.SNEAK) < 1.0E-6, "a sneak's 0.3 is " + Trove.SNEAK);
    }

    private static int lay(Trove t, TroveArt.Now now, boolean still, ClothDrape.Pose pose, float[] head, JewelMesh.Sink to) {
        int[] n = new int[1];
        TroveArt.lay(t, now, still, pose, head, 0.0, WornArt.Chest.SHIRT, (at, nx, ny, nz, rgb) -> {
            n[0]++;
            for (double v : at) {
                Check.that(Double.isFinite(v) && Math.abs(v) < 60.0, "on the body: " + t);
            }
            Check.that(Math.abs(nx * nx + ny * ny + nz * nz - 1.0) < 1.0E-3, "a face looks one way: " + t);
            to.face(at, nx, ny, nz, rgb);
        });
        return n[0];
    }

    /** How long a face is, corner to corner; what has shrunk to a point is not seen. */
    private static double size(float[] p) {
        double most = 0.0;
        for (int i = 0; i < 12; i += 3) {
            for (int j = i + 3; j < 12; j += 3) {
                most = Math.max(most, Math.hypot(p[i] - p[j], Math.hypot(p[i + 1] - p[j + 1], p[i + 2] - p[j + 2])));
            }
        }
        return most;
    }

    private static double middle(float[] p, int axis) {
        return (p[axis] + p[axis + 3] + p[axis + 6] + p[axis + 9]) / 4.0;
    }

    /** On a body in every way it can be posed: whole, moving without a jump, going with its part, off the face. */
    static void worn() {
        ClothDrape.Pose rest = new ClothDrape.Pose().rest(false);
        float[] skull = {0, 0, 0, 0, 0, 0, 1, 1, 1};
        for (Trove t : Trove.values()) {
            int faces = lay(t, new TroveArt.Now(0.0, 1.0, 0.0), false, rest, skull, (at, nx, ny, nz, rgb) -> { });
            Check.that(faces > 60 && faces < 2_600, "a model of its own, not too heavy: " + t + " " + faces);
            Check.that(lay(t, new TroveArt.Now(3.0, 1.0, 0.0), true, rest, skull, (at, nx, ny, nz, rgb) -> { }) == faces, "the same from far off: " + t);
            // from frame to frame nothing of it leaps, over two of its loops and the seam between them
            java.util.List<float[]> before = new java.util.ArrayList<>();
            double[] most = new double[1];
            for (double time = 0.0; time < 12.0; time += 1.0 / 30.0) {
                java.util.List<float[]> now = new java.util.ArrayList<>();
                lay(t, new TroveArt.Now(time, 1.0, 0.0), false, rest, skull, (at, nx, ny, nz, rgb) -> now.add(at.clone()));
                Check.that(before.isEmpty() || before.size() == now.size(), "as many faces in every frame: " + t);
                for (int f = 0; f < before.size(); f++) {
                    double far = 0.0;
                    for (int i = 0; size(now.get(f)) > 0.12 && size(before.get(f)) > 0.12 && i < 12; i += 3) {
                        far = Math.max(far, Math.hypot(now.get(f)[i] - before.get(f)[i], Math.hypot(now.get(f)[i + 1] - before.get(f)[i + 1], now.get(f)[i + 2] - before.get(f)[i + 2])));
                    }
                    if (far > 2.0) { // the end of a loop, where each part is where another was: the one now there counts
                        far = 99.0;
                        for (float[] was : before) {
                            far = Math.min(far, Math.hypot(middle(was, 0) - middle(now.get(f), 0), Math.hypot(middle(was, 1) - middle(now.get(f), 1), middle(was, 2) - middle(now.get(f), 2))));
                        }
                    }
                    most[0] = Math.max(most[0], far);
                }
                before = now;
            }
            // (the spark that runs over the pelt is lightning: it is there at once)
            Check.that(most[0] < (t == Trove.PELT ? 1.5 : 0.45), "nothing on it jumps from frame to frame: " + t + " " + most[0]);
        }
        // over poses of every kind
        Random r = new Random(12);
        for (int k = 0; k < 160; k++) {
            ClothDrape.Pose pose = new ClothDrape.Pose().rest(k % 2 == 0);
            for (float[] part : pose.part) {
                for (int i = 3; i < 6; i++) {
                    part[i] += r.nextFloat() * 2.0F - 1.0F;
                }
            }
            float[] head = {0, 0, 0, r.nextFloat() * 2 - 1, r.nextFloat() * 2 - 1, r.nextFloat() - 0.5F, 1, 1, 1};
            for (Trove t : Trove.values()) {
                Check.that(lay(t, new TroveArt.Now(k * 0.21, r.nextDouble(), r.nextDouble() * 2.4), false, pose, head, (at, nx, ny, nz, rgb) -> { }) > 60, "all of it drawn: " + t);
            }
            // the halo never cuts the head it stands behind
            ClothDrape.Way skullWay = new ClothDrape.Way(pose, head);
            float[] body = pose.part[ClothGeo.BODY];
            double[] hindmost = {-99.0};
            for (int i = 0; i < 8; i++) {
                float[] p = {(i & 1) == 0 ? -4 : 4, (i & 2) == 0 ? -8 : 0, (i & 4) == 0 ? -4 : 4};
                skullWay.put(p, 0);
                ClothDrape.unplace(p, body);
                hindmost[0] = Math.max(hindmost[0], p[2]);
            }
            double[] nearest = {99.0};
            lay(Trove.HALO, new TroveArt.Now(k * 0.4, 0.0, 0.0), false, pose, head, (at, nx, ny, nz, rgb) -> {
                float[] q = at.clone();
                for (int i = 0; i < 12; i += 3) {
                    float[] p = {q[i], q[i + 1], q[i + 2]};
                    ClothDrape.unplace(p, body);
                    nearest[0] = Math.min(nearest[0], p[2]);
                }
            });
            Check.that(nearest[0] > Math.min(hindmost[0], 10.0) - 0.6, "the halo behind the head: " + nearest[0] + " against " + hindmost[0]);
        }
        // nothing on a head hangs before the eyes (they are 3 to 5 pixels up from the chin, on a face 4 before the middle)
        for (Trove t : Trove.values()) {
            if (t.spot == Trove.Spot.HEAD) {
                for (double time = 0.0; time < 4.0; time += 0.17) {
                    lay(t, new TroveArt.Now(time, 0.0, 0.0), false, rest, skull, (at, nx, ny, nz, rgb) -> {
                        double x = (at[0] + at[3] + at[6] + at[9]) / 4.0;
                        double y = (at[1] + at[4] + at[7] + at[10]) / 4.0;
                        double z = (at[2] + at[5] + at[8] + at[11]) / 4.0;
                        Check.that(!(Math.abs(x) < 3.0 && y > -4.8 && y < -3.0 && z < -3.9), "the eyes are free: " + t + " " + x + " " + y + " " + z);
                    });
                }
            }
        }
        // a head out of the frame takes what is on it away, an arm its shoulder's piece
        Check.that(lay(Trove.KASA, TroveArt.Now.STILL, false, rest, null, (at, nx, ny, nz, rgb) -> { }) == 0, "no head, no hat");
        int both = lay(Trove.STAR, TroveArt.Now.STILL, false, rest, skull, (at, nx, ny, nz, rgb) -> { });
        ClothDrape.Pose one = new ClothDrape.Pose().rest(false);
        one.hidden[ClothGeo.LEFT_ARM] = true;
        Check.that(lay(Trove.STAR, TroveArt.Now.STILL, false, one, skull, (at, nx, ny, nz, rgb) -> { }) < both, "no arm, no epaulette on it");
        // the dragon's eye opens and shuts
        Set<String> shut = new HashSet<>();
        Set<String> open = new HashSet<>();
        lay(Trove.EYE, new TroveArt.Now(0.0, 0.0, 0.0), false, rest, skull, (at, nx, ny, nz, rgb) -> shut.add(java.util.Arrays.toString(at)));
        lay(Trove.EYE, new TroveArt.Now(0.0, 1.0, 0.0), false, rest, skull, (at, nx, ny, nz, rgb) -> open.add(java.util.Arrays.toString(at)));
        Check.that(!shut.equals(open), "the eye opens");
    }

    /** On two who dance: what stays on is whole and goes with them, off the partner's head; what is wide is off. */
    static void close() {
        CosyBody.Figure figure = CosyBody.Figure.PLAIN;
        double[] size = {1.0, 1.0};
        for (Trove t : Trove.values()) {
            int[] n = new int[1];
            for (DanceMove move : DanceMove.values()) {
                for (double age = 2; age < 40; age += 12) {
                    double[] c = DanceTests.at(8 + age / 10.0, move, age, size, new double[CosyStand.LEGS]);
                    double[] hers = new double[3];
                    CosyScene.head(c, CosyScene.HEAD, 0, -4, 0, hers);
                    CosyJewels.trove(t, age, c, CosyScene.ME, figure, (rgb, at, nx, ny, nz) -> {
                        n[0]++;
                        for (int i = 0; i < 12; i += 3) {
                            double far = Math.sqrt((at[i] - hers[0]) * (at[i] - hers[0]) + (at[i + 1] - hers[1]) * (at[i + 1] - hers[1]) + (at[i + 2] - hers[2]) * (at[i + 2] - hers[2]));
                            Check.that(far > 0.2, move + ": " + t + " out of the other's face: " + far);
                        }
                    });
                }
            }
            Check.that(TroveArt.close(t) == n[0] > 0, "on or off, as it is told: " + t);
        }
        CosyJewels.trove(null, 0.0, new double[64], CosyScene.ME, figure, (rgb, at, nx, ny, nz) -> Check.that(false, "nothing worn, nothing drawn"));
    }

    static void wiring() throws Exception {
        String server = Files.readString(SRC.resolve("server/TroveServer.java"));
        String boss = Files.readString(SRC.resolve("server/BossServer.java"));
        String warlord = Files.readString(SRC.resolve("server/WarlordServer.java"));
        String vault = Files.readString(SRC.resolve("server/VaultServer.java"));
        for (String one : new String[] {boss, warlord, vault}) {
            Check.that(one.split("TroveServer.seek\\(").length == 2, "each share asks once");
        }
        int paid = warlord.indexOf("TroveServer.seek(");
        Check.that(warlord.lastIndexOf("left == 0L", paid) > 0, "a warlord's only with a share that is paid");
        Check.that(Files.readString(SRC.resolve("fleet/ShipCrateItem.java")).contains("TroveServer.opened(opener, contents);\n            contents = Stowed.strewn("), "found as the chest opens, before its things are strewn");
        Check.that(Files.readString(SRC.resolve("jewel/TroveItem.java")).contains("TroveServer.finds(p, stack)"), "or when it is first held");
        Check.that(!server.contains("m_6469_") && !server.contains("LivingHurtEvent") && !server.contains("LivingDamageEvent") && !server.contains("ATTACK"), "no blow is touched");
        Check.that(server.contains("crate.lets(player)") && server.contains("crate.keeper().isEmpty()"), "the Krakenling takes nobody's chest");
        Check.that(Files.readString(SRC.resolve("server/FindsServer.java")).contains("Math.max(pelt, FindRules.WIND)"), "the pelt and the Eternal Pose are not one on top of the other");
        String layer = Files.readString(SRC.resolve("client/jewel/JewelLayer.java"));
        Check.that(layer.contains("TroveArt.lay(") && layer.contains("0xF000F0"), "drawn in the world, what shines shining");
        Check.that(Files.readString(SRC.resolve("client/cosy/DuoFx.java")).contains("CosyJewels.trove("), "and in the scenes");
        String profile = Files.readString(SRC.resolve("network/S2CProfile.java"));
        Check.that(profile.contains("writeByte(message.trove)") && profile.contains("int trove = buffer.readByte()"), "told to everyone who sees them");
        Check.that(Wear.PLACES == 6, "beside the six places of the jewelry");
    }
}
