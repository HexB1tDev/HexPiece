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

import com.hexhaki.piece.legend.Aura;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.FruitShop;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** /hp op reads everything as unlocked and writes nothing of it; /hp is a short list of commands, each one its help names in place. */
public final class OpModeTests {
    private static final String SERVER = "src/main/java/com/hexhaki/piece/server/";

    public static void main(String[] args) throws Exception {
        everything();
        nothingWritten();
        choices();
        quiet();
        commands();
        legends();
        System.out.println("OpModeTests passed");
    }

    /** The level op mode reads as has the points for every attribute, every aura and any fruit whole. */
    static void everything() {
        int[] full = ProgressRules.full();
        for (Attribute a : Attribute.values()) {
            Check.that(full[a.ordinal()] == ProgressRules.cap(a), a + " at its cap");
        }
        for (String fruit : new String[] {"", FruitShop.NIKA, "UO"}) {
            int need = FruitShop.total(fruit) + Aura.spent((1 << Aura.values().length) - 1);
            for (int p : full) {
                need += p;
            }
            int level = ProgressRules.fullLevel(fruit);
            Check.that(level > 1 && level <= ProgressConfig.get().maxLevel, fruit + ": a level there is (" + level + ")");
            Check.that(ProgressRules.points(level) >= need && ProgressRules.points(level - 1) < need, fruit + ": the points for all of it, no more");
            java.util.Set<String> all = new java.util.HashSet<>();
            for (FruitShop.Offer offer : FruitShop.offers(fruit)) {
                all.add(offer.id());
            }
            for (FruitShop.Offer offer : FruitShop.offers(fruit)) {
                Check.that(FruitShop.open(fruit, offer, all), fruit + ": " + offer.id() + " open");
            }
        }
    }

    /** What is read as complete is never what is saved: each place that writes a player's progress stops in op mode, or reads the saved. */
    static void nothingWritten() throws Exception {
        String progress = read("ProgressServer");
        before(progress, "static void award(", "OpMode.on(player)", "m_128405_(\"Level\"");
        before(progress, "public static void asked(", "OpMode.on(player)", "tag(player)");
        before(progress, "public static void tick(", "OpMode.on(player)", "Quests.post(");
        String quests = read("Quests");
        before(quests, "private static void count(", "OpMode.on(player)", "QuestBook.counting(deed)");
        before(quests, "private static void take(", "OpMode.on(player)", "begin(t, taken");
        for (String writes : new String[] {"static List<Board.Paper> papers(", "static int grant(", "static void complete("}) {
            String body = body(quests, writes);
            Check.that(body.contains("list(t, \"Done\")") && !body.contains(" done(player)"), writes + "...) keeps what was done, not what op mode shows");
        }
        before(read("BladeServer"), "void gain(", "OpMode.on(player)", "m_128405_(");
        before(read("LegendServer"), "public static void beaten(", "OpMode.on(player)", "m_128385_(");
        String commands = read("PieceCommands");
        for (String set : new String[] {"ProgressServer.setLevel(player", "ProgressServer.award(player", "ProgressServer.respec(player",
            "ProgressServer.setStats(player", "BladeServer.set(player"}) {
            int at = commands.indexOf(set);
            int guard = commands.lastIndexOf("if (full(context, player))", at);
            Check.that(at > 0 && guard > 0 && at - guard < 160, set + "...) refused while op is on");
        }
        before(commands, "static int hakiUnlock(", "full(context, player)", "Quests.grant(");
        // the difficulty of a world event and the dailies drawn follow the level earned
        Check.that(read("WorldEvents").contains("levels += ProgressServer.own(p)") && quests.contains("Dailies.Who(ProgressServer.own(player)"),
            "nobody else's event grows harder for it");
    }

    /** What was worn and chosen before is kept as it goes on and put back as it goes off, whichever way it went off. */
    static void choices() throws Exception {
        String op = read("OpMode");
        String keep = body(op, "private static void keep(");
        String restore = body(op, "private static void restore(");
        for (String kept : new String[] {"\"Title\"", "\"Aura\"", "\"Head\"", "\"Depth\"", "u.nbtKey()", "SPENT"}) {
            Check.that(keep.contains(kept) && restore.contains(kept), kept + " kept and put back");
        }
        Check.that(restore.contains("m_128473_(KEPT)"), "put back once");
        before(op, "static boolean set(", "keep(player)", "HakiData.flag(player, FLAG, on)");
        Check.that(body(op, "static void check(").contains("restore(player)"), "a switch lost another way puts it back too");
        Check.that(body(op, "static boolean set(").contains("if (player.m_6084_())"), "no health given to a fallen player");
        String shut = body(op, "private static void shut(");
        for (String haki : new String[] {"ARMAMENT", "RYOU", "OBSERVATION"}) {
            Check.that(shut.contains("QuestBook." + haki), haki + " let go of where op mode alone had opened it");
        }
    }

    /** Nothing is announced: no alert, no quest line, no chime, and no questions of the will. */
    static void quiet() throws Exception {
        String op = read("OpMode");
        Check.that(!op.contains("Say.") && !op.contains("S2CAlert") && !op.contains("PieceSounds") && !op.contains("award("), "op mode says nothing itself");
        Check.that(body(read("WillServer"), "static void check(").contains("!OpMode.on(player)"), "the will's questions wait for the player's own Haki");
    }

    /** Every command the help names is there; the old ones it replaced are gone. */
    static void commands() throws Exception {
        String code = read("PieceCommands");
        String help = code.substring(code.indexOf("static final String[][] HELP"), code.indexOf("static int help("));
        Matcher lines = Pattern.compile("\\{\"/hp ([a-z]+)( [a-z]+)?").matcher(help);
        int named = 0;
        while (lines.find()) {
            named++;
            Check.that(code.contains("Commands.m_82127_(\"" + lines.group(1) + "\")"), "/hp " + lines.group(1) + " is there");
            if (lines.group(2) != null) {
                Check.that(code.contains("Commands.m_82127_(\"" + lines.group(2).trim() + "\")"), "/hp " + lines.group(1) + lines.group(2) + " is there");
            }
        }
        Check.that(named >= 10 && named <= 15, "a short list (" + named + ")");
        for (String gone : new String[] {"alignment", "respec", "honor", "warlord", "slumber", "good", "kibble"}) {
            Check.that(!code.contains("Commands.m_82127_(\"" + gone + "\")"), "/hp " + gone + " gone");
        }
        gated(body(code, "static void hp("));
        String sheet = read("StatsSheet");
        for (String line : new String[] {"Level ", "Masteries", "Haki", "Energy", "Fruit", "Blade", "Bounty", "Legend", "Hexes", "Home"}) {
            Check.that(sheet.contains("\"" + line), "/hp stats: " + line.trim());
        }
        Check.that(!sheet.contains("\"Honor"), "/hp stats: no player has a Marine's honor");
    }

    /** Of all that hangs on /hp, only the way back to one's own ship is every player's; the rest asks for an operator where it hangs on. */
    private static void gated(String hp) {
        Matcher child = Pattern.compile("\\bhp\\.then\\((?:anyone\\()?(?:Commands\\.m_82127_\\(\"(\\w+)\"\\)|kept\\.getOrDefault\\(\"\\w+\", Commands\\.m_82127_\\(\"(\\w+)\"\\)|(\\w+)[),])(\\.requires\\(OPERATOR\\))?").matcher(hp);
        int seen = 0;
        List<String> open = new java.util.ArrayList<>();
        while (child.find()) {
            seen++;
            String name = child.group(1) != null ? child.group(1) : child.group(2) != null ? child.group(2) : child.group(3);
            boolean asks = child.group(4) != null;
            if (child.group(3) != null) {
                int made = hp.indexOf(" " + name + " = ");
                asks = made > 0 && hp.substring(made, hp.indexOf(";", made)).contains(".requires(OPERATOR)");
            }
            if (!asks) {
                open.add(name);
            }
        }
        Check.that(seen == hp.split("\\bhp\\.then\\(", -1).length - 1 && seen > 15, "every line of /hp read: " + seen);
        Check.that(open.equals(List.of("board")), "only the way back to one's ship is every player's: " + open);
    }

    /** Op mode's Haki are Legends, /hp legend sets their rank, in op mode and out of it, and what op mode shows goes with it. */
    static void legends() throws Exception {
        for (Attribute a : Attribute.HAKI) {
            for (int rank : new int[] {1, 7, 50, 100, 999}) {
                Check.that(ProgressRules.legend(a, ProgressRules.ranked(a, rank)) == rank && ProgressRules.shown(a, ProgressRules.ranked(a, rank)) == 0, a + " at Legend " + rank);
            }
            Check.that(ProgressRules.legend(a, ProgressRules.ranked(a, 0)) == 0, a + " without a Legend");
        }
        String op = read("OpMode");
        Check.that(op.contains("static final int LEGEND = 100;") && body(op, "static int[] points(").contains("kept - 1 : LEGEND"), "a great rank of its own");
        Check.that(body(op, "private static void restore(").contains("m_128473_(RANKS)"), "gone as op mode goes");
        String progress = read("ProgressServer");
        Check.that(body(progress, "public static int[] spent(").contains("OpMode.points(player)"), "read by everything that asks for points");
        String set = body(progress, "static void setLegend(");
        int kept = set.indexOf("OpMode.legend(player, haki, to)");
        Check.that(kept > 0 && set.indexOf("continue;", kept) < set.indexOf("m_128385_("), "a player's own points are not written while op is on");
        Check.that(set.contains("Quests.grant(player, ProgressRules.lock(haki))"), "a Haki in chains is opened with it");
        String code = read("PieceCommands");
        Check.that(code.contains("ranked(\"all\", null)") && code.contains("ranked(\"observation\", ") && !body(code, "ranked(String name").contains("full(context"), "/hp legend works with op on too");
    }

    private static void before(String code, String method, String first, String then) {
        String body = body(code, method);
        int a = body.indexOf(first);
        int b = body.indexOf(then);
        Check.that(a > 0 && b > a, method + "...): " + first + " before " + then);
    }

    private static String body(String code, String method) {
        int at = code.indexOf(method);
        Check.that(at > 0, method + "...) is there");
        return code.substring(at, code.indexOf("\n    }\n", at));
    }

    private static String read(String name) throws Exception {
        return Files.readString(Path.of(SERVER + name + ".java"));
    }
}
