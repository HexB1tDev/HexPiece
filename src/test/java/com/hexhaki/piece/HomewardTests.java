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

import com.hexhaki.piece.family.Homeward;
import com.hexhaki.piece.family.Homeward.Home;
import com.hexhaki.piece.family.Sought;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.FamilyView;
import com.hexhaki.piece.ui.FamilyView.Member;
import com.hexhaki.piece.ui.LogbookView;
import java.io.ByteArrayOutputStream;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.GZIPOutputStream;

/** A player's family when the island turns hot, their way home, how they are found again (family/Homeward, family/Sought) and the log's Family page. */
public final class HomewardTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private HomewardTests() {
    }

    public static void main(String[] args) throws Exception {
        homes();
        rallies();
        way();
        circle();
        words();
        sought();
        page();
        talk();
        wired();
        Check.done("HomewardTests");
    }

    private static void homes() {
        Check.that(Homeward.home(true, true, true, true) == Home.SHIP, "whoever lives aboard goes back aboard");
        Check.that(Homeward.home(false, true, true, true) == Home.HOUSE, "everybody else to the home the player set");
        Check.that(Homeward.home(true, false, true, true) == Home.HOUSE, "and whoever has no ship to go to any more");
        Check.that(Homeward.home(false, true, false, true) == Home.BED, "with none set, to the player's bed");
        Check.that(Homeward.home(false, true, false, false) == Home.BERTH && Home.BERTH.ship(), "with no bed either, aboard the ship");
        Check.that(Homeward.home(true, false, false, false) == Home.NONE && Home.NONE.place.isEmpty(), "and nowhere if there is nothing");
    }

    private static void rallies() {
        Check.that(Homeward.HEAT == com.hexhaki.piece.landing.LandingRules.LEAST, "from the heat at which a warship may come");
        Check.that(Homeward.rallies(Homeward.HEAT, false, false, false, false) && !Homeward.rallies(Homeward.HEAT - 1, false, false, false, false), "from that heat on");
        Check.that(Homeward.rallies(0, true, false, false, false), "or with a fright near by");
        Check.that(!Homeward.rallies(100, true, true, false, false) && !Homeward.rallies(100, true, false, true, false) && !Homeward.rallies(100, true, false, false, true),
            "never one at home, sent home, or told to wait");
    }

    /** They run where they can be seen running, and are gone where they cannot. */
    private static void way() {
        Check.that(!Homeward.gone(5, 60.0, false), "nobody vanishes on the spot");
        Check.that(!Homeward.gone(60, 5.0, false) && !Homeward.gone(60, 14.0, true) && Homeward.gone(60, 14.0, false), "out of sight, some way off");
        Check.that(Homeward.gone(60, 27.0, true), "or far enough");
        Check.that(Homeward.gone(Homeward.MOST, 1.0, true), "and one who is held up by a fence is there in the end");
        Check.that(Homeward.MOST <= 200 && Homeward.LEAST < Homeward.MOST, "soon");
    }

    /** Round the player: nobody in anybody, nobody in front, the children behind the grown. */
    private static void circle() {
        for (double front = -180.0; front < 180.0; front += 15.0) {
            double r = Math.toRadians(front);
            List<double[]> all = new ArrayList<>();
            double nearest = 0.0;
            for (int place = 0; place < 12; place++) {
                all.add(Homeward.spot(10.0, -20.0, front, false, place));
            }
            for (int place = 0; place < 6; place++) {
                double[] at = Homeward.spot(10.0, -20.0, front, true, place);
                double ahead = (at[0] - 10.0) * -Math.sin(r) + (at[1] + 20.0) * Math.cos(r);
                Check.that(ahead < -1.2, "a child is behind the player: " + ahead);
                all.add(at);
            }
            for (int i = 0; i < all.size(); i++) {
                double[] a = all.get(i);
                double ahead = (a[0] - 10.0) * -Math.sin(r) + (a[1] + 20.0) * Math.cos(r);
                Check.that(ahead < 0.0 && Math.hypot(a[0] - 10.0, a[1] + 20.0) > 1.2, "nobody in the player's way, nor inside them");
                for (int k = 0; k < i; k++) {
                    Check.that(Math.hypot(a[0] - all.get(k)[0], a[1] - all.get(k)[1]) > 0.95, "nobody inside anybody: " + i + ", " + k);
                }
            }
        }
        Check.that(!Homeward.turns(0.0, 60.0, 400) && !Homeward.turns(0.0, 120.0, 5) && Homeward.turns(0.0, 120.0, 40), "they do not run round at every glance");
        Check.that(!Homeward.turns(170.0, -170.0, 400) && Homeward.elsewhere(-90.0, 90.0) && !Homeward.elsewhere(720.0, 5.0), "however often the player has turned");
    }

    private static void words() {
        Check.that(Homeward.names(List.of("Nami")).equals("Nami") && Homeward.names(List.of("Nami", "Luka")).equals("Nami and Luka")
            && Homeward.names(List.of("Nami", "Luka", "Mira")).equals("Nami, Luka and Mira"), "names, as one says them");
        Check.that(Homeward.off(1.0, 2.0).equals("right here"), "right here");
        String far = Homeward.off(-950.0, 950.0);
        Check.that(far.startsWith("1,344 blocks ") && far.contains("south") && far.contains("west"), "how far and which way: " + far);
        Check.that(Homeward.off(0.0, -40.0).equals("40 blocks north"), "north: " + Homeward.off(0.0, -40.0));
        Check.that(Homeward.world("minecraft:the_nether").equals("in the Nether") && Homeward.world("some:place").equals("in another world"), "or in which world");
    }

    // ------------------------------------------------------------------------------------------------------ the world's files

    private static byte[] packed(byte[] raw, int how) throws Exception {
        if (how == 3) {
            return raw;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (java.io.OutputStream pack = how == 1 ? new GZIPOutputStream(out) : new DeflaterOutputStream(out)) {
            pack.write(raw);
        }
        return out.toByteArray();
    }

    private static byte[] join(byte[]... parts) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            out.writeBytes(part);
        }
        return out.toByteArray();
    }

    /** A region file as the game writes one: found in every packing, a broken chunk and a broken file passed over, nothing changed. */
    private static void sought() throws Exception {
        String player = "b8f1c2d4-0000-4000-8000-1234567890ab";
        byte[] mark = Sought.text("HexPieceParent", player);
        Check.that(mark[0] == 8 && mark[2] == 14 && mark[18] == 36 && mark.length == 5 + 14 + 36, "a text as the game saves it");
        Check.that(Sought.holds(join(new byte[] {8, 0, 14}, mark, new byte[3]), List.of(mark)) && !Sought.holds(mark, List.of(Sought.text("HexPieceParent", "somebody")))
            && !Sought.holds(new byte[3], List.of(mark)) && Sought.holds(mark, List.of(new byte[] {9, 9}, mark)), "found among other bytes");
        Path folder = Files.createTempDirectory("sought");
        Path file = folder.resolve("r.0.-1.mca");
        try {
            byte[][] chunks = new byte[6][];
            for (int i = 0; i < chunks.length; i++) {
                chunks[i] = join(new byte[] {10, 0, 0}, new byte[5000 + i], i % 2 == 0 ? mark : Sought.text("HexPieceParent", "somebody else"), new byte[] {(byte) i, 0});
            }
            try (RandomAccessFile out = new RandomAccessFile(file.toFile(), "rw")) {
                out.setLength(4096 * 2);
                int sector = 2;
                for (int i = 0; i < chunks.length; i++) {
                    int how = i % 3 + 1;
                    byte[] body = packed(chunks[i], how);
                    if (i == 5) {
                        body = new byte[] {1, 2, 3, 4}; // broken: no such packing holds it
                    }
                    int sectors = (body.length + 5 + 4095) / 4096;
                    out.seek(i * 37L * 4);
                    out.writeInt(sector << 8 | sectors);
                    out.seek(sector * 4096L);
                    out.writeInt(body.length + 1);
                    out.writeByte(i == 5 ? 2 : how);
                    out.write(body);
                    sector += sectors;
                    out.setLength(sector * 4096L);
                }
                out.seek(1000 * 4L);
                out.writeInt(9000 << 8 | 1); // a table that points past the end of the file
            }
            Files.write(folder.resolve("r.1.0.mca"), new byte[100]);
            Files.write(folder.resolve("notes.txt"), mark);
            byte[] was = Files.readAllBytes(file);
            Set<Integer> found = new HashSet<>();
            int looked = Sought.through(folder, List.of(mark), chunk -> found.add((int) chunk[chunk.length - 2]), () -> false);
            Check.that(found.equals(Set.of(0, 2, 4)), "each of theirs, however it is packed: " + found);
            Check.that(looked == 5, "every chunk that can be read: " + looked);
            Check.that(java.util.Arrays.equals(was, Files.readAllBytes(file)), "and nothing is written");
            Check.that(Sought.through(folder, List.of(mark), chunk -> found.add(-1), () -> true) == 0 && !found.contains(-1), "it stops when it is told to");
        } finally {
            for (String name : List.of("r.0.-1.mca", "r.1.0.mca", "notes.txt")) {
                Files.deleteIfExists(folder.resolve(name));
            }
            Files.delete(folder);
        }
        Check.that(Sought.through(folder, List.of(mark), chunk -> {
        }, () -> false) == 0, "a world with no such files yet");
    }

    // ------------------------------------------------------------------------------------------------------ the page

    private static final List<Member> OWN = List.of(
        new Member("a", "Tobias the Fisherman", FamilyView.PARTNER, true, "running home, 64 blocks north-east", true, 312, 71, -1204, true, true, false, false),
        new Member("b", "Finn", FamilyView.SON, false, "by your side", true, 268, 70, -1160, true, true, true, false),
        new Member("c", "Marigold", FamilyView.DAUGHTER, false, "at home, 1,340 blocks south-west", true, -690, 68, -212, true, false, false, true),
        new Member("d", "Rosalind", FamilyView.DAUGHTER, false, "being looked for...", false, 0, 0, 0, true, false, false, false),
        new Member("e", "Old Barnaby", FamilyView.FRIEND, false, "aboard your ship, 210 blocks east", true, 480, 64, -1150, true, true, false, false));

    private static final LogbookView.Data LOG = LogbookView.sample(0, false);

    /** What the page answers to under the mouse: every button is over ten pixels high and over twenty wide. */
    private static Set<String> under(LogbookView.Layout l, LogbookView.State s) {
        Set<String> found = new HashSet<>();
        ProgressTests.Measure m = new ProgressTests.Measure();
        for (int y = l.y0() + 50; y < l.y1(); y += 5) {
            for (int x = l.x0(); x < l.x1(); x += 10) {
                String at = LogbookView.at(m, l, LOG, s, x, y);
                if (at != null && at.startsWith("family:")) {
                    found.add(at);
                }
            }
        }
        return found;
    }

    /** Everybody can be picked, and asked what there is to ask of them, at every size; and nothing is drawn off the screen. */
    private static void page() {
        try {
            Chart.here = true;
            Chart.x = 268.0;
            Chart.z = -1160.0;
            for (int[] size : new int[][] {{427, 240}, {480, 270}, {640, 360}, {960, 540}}) {
                LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1], LogbookView.FAMILY);
                FamilyView.latest = new FamilyView.Data(OWN, "Where you set it, 1,338 blocks south-west", true, false, "");
                Set<String> picks = new HashSet<>();
                for (Member m : OWN) {
                    LogbookView.State s = new LogbookView.State(LogbookView.FAMILY);
                    s.familyPick = m.id();
                    Set<String> found = under(l, s);
                    found.stream().filter(f -> f.startsWith("family:pick:")).forEach(picks::add);
                    Check.that(found.containsAll(Set.of("family:come:" + m.id(), "family:allcome", "family:allhome", "family:set")), m.name() + " can be called at " + size[0]);
                    Check.that(found.contains("family:home:" + m.id()) == !m.home() && found.contains("family:show:" + m.id()) == (m.near() && !m.beside()),
                        m.name() + ", only what there is to do: " + found);
                    ProgressTests.Measure drawn = new ProgressTests.Measure();
                    LogbookView.draw(drawn, l, LOG, s, "family:come:" + m.id(), 2.0);
                    Check.that(drawn.minX >= 0 && drawn.maxX <= size[0] && drawn.minY >= 0 && drawn.maxY <= size[1], "on the screen at " + size[0]);
                }
                Check.that(picks.size() == OWN.size(), "everybody in reach at " + size[0] + ": " + picks);
                List<Member> many = new ArrayList<>();
                for (int i = 0; i < 40; i++) {
                    many.add(new Member("m" + i, "Child " + i, FamilyView.SON, false, "at home", true, i, 64, i, true, false, false, true));
                }
                FamilyView.latest = new FamilyView.Data(many, "", false, true, "");
                LogbookView.State s = new LogbookView.State(LogbookView.FAMILY);
                for (int i = 0; i < 60; i++) {
                    FamilyView.step(l, FamilyView.latest, s, 1);
                    Check.that(under(l, s).contains("family:pick:" + s.familyPick), "the one picked stays in sight");
                }
                Check.that(s.familyPick.equals("m39") && s.scroll == FamilyView.maxScroll(l, FamilyView.latest), "down to the last");
                FamilyView.latest = FamilyView.Data.NONE;
                Check.that(under(l, new LogbookView.State(LogbookView.FAMILY)).equals(Set.of("family:set")), "with nobody yet a home can be set");
            }
        } finally {
            FamilyView.latest = FamilyView.Data.NONE;
        }
        LogbookView.State s = new LogbookView.State(LogbookView.FAMILY);
        Check.that(FamilyView.click(s, "family:pick:c") == null && s.familyPick.equals("c"), "a pick is the page's own");
        Check.that(FamilyView.click(s, "family:come:c").equals(new FamilyView.Send(FamilyView.COME, "c")) && FamilyView.click(s, "family:home:c").act() == FamilyView.HOME
            && FamilyView.click(s, "family:show:c").act() == FamilyView.SHOW && FamilyView.click(s, "family:allcome").act() == FamilyView.ALL_COME
            && FamilyView.click(s, "family:allhome").act() == FamilyView.ALL_HOME && FamilyView.click(s, "family:set").act() == FamilyView.SET, "every press asks for its own");
    }

    private static SeaTalk.Context married(int home, boolean following) {
        return new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, false, "Tobias", 7, SeaTalk.Trade.FARMER, Faction.PIRATE, 90, false, following,
            false, true, 0, false, false, true, new SeaTalk.Family(true, 2, false, true, -1.0, true, null), Standing.NONE, home);
    }

    /** What a partner can be told, by how things stand: home is always the first thing to say in danger, and never offered with nowhere to go. */
    private static void talk() {
        int goes = SeaTalk.Context.GOES;
        for (int berth = 0; berth < 3; berth++) {
            List<SeaTalk.Choice> danger = SeaTalk.choices(married(berth | goes | SeaTalk.Context.HOT, true));
            Check.that(danger.size() <= 5 && danger.get(0) == SeaTalk.Choice.GO_HOME && danger.get(1) == SeaTalk.Choice.ALL_HOME && danger.contains(SeaTalk.Choice.STAY)
                && danger.get(danger.size() - 1) == SeaTalk.Choice.LEAVE, "in danger there is little to say, and home is first: " + danger);
            List<SeaTalk.Choice> hunted = SeaTalk.choices(married(berth | goes | SeaTalk.Context.WARM, true));
            Check.that(hunted.get(0) == SeaTalk.Choice.GO_HOME && hunted.contains(SeaTalk.Choice.ALL_HOME) && hunted.indexOf(SeaTalk.Choice.GO_HOME)
                == hunted.lastIndexOf(SeaTalk.Choice.GO_HOME), "hunted, home is first, said once, and the rest is there too: " + hunted);
            List<SeaTalk.Choice> calm = SeaTalk.choices(married(berth | goes | SeaTalk.Context.HERE, false));
            Check.that(calm.contains(SeaTalk.Choice.SET_HOME) && calm.contains(SeaTalk.Choice.GO_HOME) && !calm.contains(SeaTalk.Choice.ALL_HOME)
                && calm.get(0) != SeaTalk.Choice.GO_HOME, "on a quiet day it is one thing among others: " + calm);
            for (int home : new int[] {berth, berth | SeaTalk.Context.HOT, berth | SeaTalk.Context.WARM}) {
                List<SeaTalk.Choice> nowhere = SeaTalk.choices(married(home, false));
                Check.that(!nowhere.contains(SeaTalk.Choice.GO_HOME) && !nowhere.contains(SeaTalk.Choice.ALL_HOME) && !nowhere.contains(SeaTalk.Choice.SET_HOME),
                    "at home already, or with none, nobody is sent there");
                Check.that(SeaTalk.answer(married(home, false), SeaTalk.Choice.GO_HOME).effect() == SeaTalk.Effect.NONE
                    && SeaTalk.answer(married(home, false), SeaTalk.Choice.SET_HOME).effect() == SeaTalk.Effect.NONE, "nor by a press that was not offered");
            }
        }
        SeaTalk.Context all = married(goes | SeaTalk.Context.HERE, true);
        Check.that(SeaTalk.answer(all, SeaTalk.Choice.GO_HOME).effect() == SeaTalk.Effect.GO_HOME && SeaTalk.answer(all, SeaTalk.Choice.ALL_HOME).effect()
            == SeaTalk.Effect.ALL_HOME && SeaTalk.answer(all, SeaTalk.Choice.SET_HOME).effect() == SeaTalk.Effect.SET_HOME, "each does what it says");
        SeaTalk.Page quiet = SeaTalk.open(married(goes, true));
        SeaTalk.Page loud = SeaTalk.open(married(goes | SeaTalk.Context.HOT, true));
        Check.that(quiet.labels().get(quiet.choices().indexOf(SeaTalk.Choice.GO_HOME)).startsWith("Go on home") && loud.labels().get(0).isEmpty(),
            "said gently on a quiet day: " + quiet.labels());
    }

    private static String read(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    private static void wired() throws Exception {
        String front = read("server/Homefront.java");
        Check.that(front.contains("com.hexhaki.piece.wanted") || front.contains("WantedServer.heat("), "the heat is the player's own");
        String kin = read("server/Kin.java");
        Check.that(kin.contains("Homefront.away("), "nothing hurts one on the way home");
        Check.that(read("server/Fear.java").contains("Homefront.holds("), "none of a player's own runs into a stranger's house");
        for (String who : List.of("npc/Civilian.java", "npc/Child.java", "npc/SeaFighter.java")) {
            String body = read(who);
            Check.that(body.contains("Homefront.beat(") && body.contains("Homefront.goes(") && body.contains("Homefront.rallies("), who + ": home, and round the player");
        }
        String roll = read("server/FamilyRoll.java");
        Check.that(roll.contains("ServerStoppingEvent") && roll.contains("EntityLeaveLevelEvent") && roll.contains("EntityJoinLevelEvent"), "everybody is written down where they were last");
        String net = read("network/PieceNetwork.java");
        Check.that(net.contains("registerMessage(117, C2SFamily.class") && net.contains("registerMessage(118, S2CFamily.class"), "the page's two packets");
        Check.that(read("server/FamilyPage.java").contains("FamilyRoll.one(server, player.m_20148_(), id)"), "a press is only ever about one of the player's own");
    }
}
