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

import com.hexhaki.piece.hexes.Account;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.hexes.MyHexes;
import com.hexhaki.piece.ui.BankView;
import com.hexhaki.piece.ui.HexView;
import com.hexhaki.piece.ui.LogbookView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

/** Hexes: an account that never makes or loses one, what the sea pays, the Bank page, and every way in and out on the server. */
public final class HexTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        account();
        paid();
        written();
        page();
        line();
        wiring();
        Check.done("HexTests");
    }

    /** A hundred thousand random orders on one account, against a plain count kept beside it. */
    static void account() {
        Random r = new Random(77);
        Account a = new Account();
        long purse = 0;
        long bank = 0;
        for (int k = 0; k < 100_000; k++) {
            long n = r.nextInt(12) == 0 ? -r.nextInt(500) : r.nextInt(40) == 0 ? Long.MAX_VALUE - r.nextInt(9) : r.nextInt(5000);
            int day = k / 1000;
            switch (r.nextInt(7)) {
                case 0 -> {
                    long in = a.earn(n % 1_000_000, "Found", day);
                    Check.that(in == Math.max(0, n % 1_000_000), "earned whole");
                    purse += in;
                }
                case 1 -> bank += a.credit(Math.min(n, 9000), "Tax", day);
                case 2 -> {
                    boolean paid = a.pay(n, "Bought", day);
                    Check.that(paid == (n >= 0 && n <= purse), "paid only when it is all there: " + n + " of " + purse);
                    purse -= paid ? n : 0;
                }
                case 3 -> {
                    boolean paid = a.draft(n, "An island", day);
                    Check.that(paid == (n >= 0 && n <= purse + bank), "a draft only when the two hold it");
                    if (paid) {
                        long from = Math.min(n, bank);
                        bank -= from;
                        purse -= n - from;
                    }
                }
                case 4 -> {
                    long moved = a.deposit(n);
                    Check.that(moved == Math.max(0, Math.min(n, purse)), "deposited what was there");
                    purse -= moved;
                    bank += moved;
                }
                case 5 -> {
                    long moved = a.withdraw(n);
                    Check.that(moved == Math.max(0, Math.min(n, bank)), "withdrawn what was there");
                    purse += moved;
                    bank -= moved;
                }
                default -> {
                    if (r.nextInt(50) == 0) {
                        Check.that(a.spill(day) == purse, "the whole purse falls");
                        purse = 0;
                    }
                }
            }
            Check.that(a.purse() == purse && a.bank() == bank && purse >= 0 && bank >= 0 && a.total() <= HexRules.MOST, "the account counts as it should");
            Check.that(a.lines().size() <= Account.LINES, "a statement of the last lines only");
        }
        Account full = new Account();
        Check.that(full.earn(Long.MAX_VALUE, "All of it", 1) == HexRules.MOST && full.earn(5, "More", 1) == 0 && full.credit(5, "More", 1) == 0,
            "never past the most an account holds");
        Account day = new Account();
        day.earn(10, "Found", 3);
        day.earn(5, "Found", 3);
        day.pay(4, "Bought", 3);
        day.earn(5, "Found", 4);
        Check.that(day.lines().equals(List.of(new Account.Line(5, "Found", 4), new Account.Line(-4, "Bought", 3), new Account.Line(15, "Found", 3))),
            "the same thing on the same day is one line: " + day.lines());
    }

    /** Written with the world and read back the same; what cannot be read is left out. */
    static void written() {
        Account a = new Account();
        a.earn(1234, "Thanks from Marta; the | Farmer", 2);
        a.deposit(1000);
        a.pay(34, "Bought: Sea Living", 3);
        Account b = Account.read(a.text());
        Check.that(b.text().equals(a.text()) && b.purse() == 200 && b.bank() == 1000 && b.lines().equals(a.lines()), "read back as written: " + a.text());
        for (String bad : new String[] {null, "", ";", "x;y;z", "-5;-9", "12", "3;4;1|2", "3;4;nine|2|Found", "3;4;0|2|Found"}) {
            Account c = Account.read(bad);
            Check.that(c.purse() >= 0 && c.bank() >= 0 && c.lines().isEmpty(), "nothing guessed from " + bad);
        }
        Check.that(HexRules.say(1).equals("1 Hex") && HexRules.say(1250).equals("1,250 Hexes"), "said plainly");
        Check.that(HexRules.brief(9999).equals("9,999") && HexRules.brief(12_549).equals("12.5K") && HexRules.brief(999_999).equals("999.9K")
            && HexRules.brief(3_000_000).equals("3M") && HexRules.brief(HexRules.MOST).equals("999.9B"), "short, never rounded up: " + HexRules.brief(999_999));
    }

    /** What the sea pays grows with the danger of getting it, and stays small against what is sold for it. */
    static void paid() {
        Random r = new Random(5);
        int[][] seen = {{Integer.MAX_VALUE, 0}, {Integer.MAX_VALUE, 0}, {Integer.MAX_VALUE, 0}};
        for (int k = 0; k < 4000; k++) {
            for (int rank = 0; rank < 3; rank++) {
                int n = HexRules.fighter(rank, r::nextInt);
                seen[rank][0] = Math.min(seen[rank][0], n);
                seen[rank][1] = Math.max(seen[rank][1], n);
            }
        }
        Check.that(seen[0][0] > 0 && seen[0][1] < seen[1][0] && seen[1][1] < seen[2][0], "an officer always more than a grunt, a captain than an officer");
        int before = 0;
        for (int tier = 1; tier <= 3; tier++) {
            int most = 0;
            int least = Integer.MAX_VALUE;
            for (int k = 0; k < 2000; k++) {
                int crates = 1 + r.nextInt(5);
                int sum = 0;
                int[] ranks = r.ints(crates, 0, 5).toArray();
                int[] each = HexRules.cargo(tier, ranks, r::nextInt);
                Check.that(each.length == crates, "a share for each chest");
                for (int one : each) {
                    Check.that(one > 0, "no chest without");
                    sum += one;
                }
                most = Math.max(most, sum);
                least = Math.min(least, sum);
            }
            Check.that(least > before, "a bigger ship's strongbox is always fuller: " + least + " over " + before);
            before = most;
        }
        long common = 0;
        long mythical = 0;
        for (int k = 0; k < 4000; k++) {
            int[] each = HexRules.cargo(3, new int[] {0, 4}, r::nextInt);
            common += each[0];
            mythical += each[1];
        }
        Check.that(mythical > 2 * common, "the finer chest holds more of her strongbox");
        before = 0;
        for (int rank = 0; rank < 5; rank++) {
            int most = 0;
            for (int k = 0; k < 2000; k++) {
                int n = HexRules.buried(rank, r::nextInt);
                Check.that(n > before, "a rarer map's chest is always fuller");
                most = Math.max(most, n);
            }
            before = most;
        }
        // a bought map's own chest never pays the map back in Hexes: the fruit is what one buys it for
        Check.that(com.hexhaki.piece.cooking.Galley.MAP_COST >= 1600 && com.hexhaki.piece.cooking.Galley.price("cookbook")[0] == 75, "prices in Hexes");
        for (com.hexhaki.piece.quest.QuestDef q : com.hexhaki.piece.quest.QuestBook.all()) {
            Check.that(q.reward().hexes() % HexRules.GEM == 0 && q.reward().hexes() <= (q.kind() == com.hexhaki.piece.quest.QuestDef.Kind.FACTION ? 12_000 : 1600), q.id() + " pays in Hexes: " + q.reward().hexes());
        }
    }

    /** The Bank page: every button found where it is drawn, apart from the others, inside the panel at every size. */
    static void page() {
        MyHexes.set(3862, 48_250, 12, List.of(new Account.Line(5, "Found", 12), new Account.Line(-75, "Bought: Sea Living", 2)), true);
        for (int[] size : new int[][] {{320, 200}, {427, 240}, {480, 270}, {640, 360}, {960, 540}, {1920, 1080}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            Set<String> found = new TreeSet<>();
            for (int y = l.y0(); y < l.y1(); y++) {
                for (int x = l.x0(); x < l.x1(); x += 2) {
                    String at = BankView.at(l, x, y);
                    if (at != null) {
                        found.add(at);
                        Check.that(y >= l.top() && y < l.bottom() && x >= l.list()[0] && x < l.list()[1], at + " within the list's column at " + size[0]);
                    }
                }
            }
            Check.that(found.equals(Set.of("amount:0", "amount:1", "amount:2", "amount:3", "amount:4", "deposit", "withdraw", "hand")),
                "every button at " + size[0] + "x" + size[1] + ": " + found);
            LogbookView.State state = new LogbookView.State(LogbookView.BANK);
            for (String hover : new String[] {null, "deposit", "amount:2", "hand"}) {
                ProgressTests.Measure m = new ProgressTests.Measure();
                LogbookView.draw(m, l, LogbookView.sample(0, false), state, hover, 3.0);
                Check.that(m.minX >= 0 && m.maxX <= size[0] && m.minY >= 0 && m.maxY <= size[1], "on the screen at " + size[0] + "x" + size[1]);
            }
        }
        LogbookView.State state = new LogbookView.State(LogbookView.BANK);
        Check.that(BankView.amount(state) == HexRules.MOST, "all of it unless an amount is picked");
        state.amount = 1;
        Check.that(BankView.amount(state) == 100, "the amount picked");
    }

    static void line() {
        for (double age = -1.0; age < HexView.LENGTH + 1.0; age += 0.05) {
            for (long change : new long[] {25, -1_250_000, 0}) {
                ProgressTests.Measure m = new ProgressTests.Measure();
                HexView.draw(m, 300, 200, change, 999_999_999_999L, age);
                boolean none = m.minX > m.maxX;
                Check.that(!none || age < 0.05 || age > HexView.LENGTH - 0.05 || change == 0, "seen while it lasts");
                Check.that(none || change != 0 && m.maxX <= 300 && m.maxY <= 200 + 3 && m.minX >= 180, "over the food bar, nothing past it");
            }
        }
    }

    static String read(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void wiring() throws Exception {
        String server = read("server/HexServer.java");
        Check.that(server.contains("extends WorldData") && server.contains("m_129783_().m_8895_()"), "accounts kept with the world");
        String picked = server.substring(server.indexOf("public static void pickedUp("));
        picked = picked.substring(0, picked.indexOf("\n    }\n"));
        Check.that(picked.contains("poured(player, amount)") && picked.contains("item.m_146870_()") && !picked.contains("earn("),
            "a pouch picked up joins the one already carried, and never the purse");
        String pouch = read("hexes/HexItem.java");
        String clicked = pouch.substring(pouch.indexOf("InteractionResultHolder<ItemStack> m_7203_("));
        Check.that(clicked.contains("HexServer.earn(owner, amount") && clicked.indexOf("stack.m_41764_(0)") < clicked.indexOf("HexServer.earn(")
            && !pouch.contains("m_6883_"), "a right click alone puts it into the purse, once");
        String handed = server.substring(server.indexOf("public static void hand("), server.indexOf("static long carried("));
        Check.that(!handed.contains("earn(") && handed.contains("m_36176_(pouch, false)"), "what is found or taken is a pouch, at one's feet if the pack is full");
        for (String finds : new String[] {"treasure/BuriedChest.java", "server/VaultServer.java", "server/RobberyServer.java", "server/HoldupServer.java"}) {
            String text = read(finds);
            Check.that(text.contains("HexServer.hand(") && !text.contains("HexServer.earn("), "Hexes found or taken are put away by hand: " + finds);
        }
        Check.that(server.contains("EventPriority.LOWEST") && server.contains("GameRules.f_46133_"), "the purse falls only in a death that is one, and not with packs kept");
        Check.that(server.contains("since < HexRules.FIGHT"), "no deposit in the middle of a fight");
        String left = server.substring(server.indexOf("public static void hexesLeft("));
        left = left.substring(0, left.indexOf("\n    }\n"));
        Check.that(left.contains("> HexRules.FLED") && left.contains("GameRules.f_46133_") && left.contains("spill(\"Left behind in a fight\"") && left.contains("+ emptied(player)") && left.contains("drop(player, left)"),
            "whoever quits a fight with another player leaves their purse and the pouches they carry, but not where packs are kept");
        Check.that(server.contains("!CrewServer.mates(by, struck)") && server.contains("hexesStopping(ServerStoppingEvent event)") && HexRules.FLED > HexRules.FIGHT,
            "a crewmate's blow is no fight, and the server going down nobody's flight");
        Account fled = new Account();
        fled.set(900L, 4_000L);
        Check.that(fled.spill("Left behind in a fight", 3) == 900L && fled.purse() == 0L && fled.bank() == 4_000L && fled.lines().get(0).why().equals("Left behind in a fight"),
            "the purse alone, and the statement says why");
        String net = read("network/PieceNetwork.java");
        Check.that(net.contains("registerMessage(80, S2CHexes.class") && net.contains("registerMessage(81, C2SHexes.class"), "the messages");
        // nothing pays or takes an emerald as money any more
        List<String> still = new ArrayList<>();
        try (java.util.stream.Stream<Path> all = Files.walk(SRC)) {
            for (Path p : all.filter(f -> f.toString().endsWith(".java")).toList()) {
                String text = Files.readString(p);
                if (text.contains("emeralds") && !p.endsWith("ProgressConfig.java") || text.contains("give(player, \"minecraft:emerald\"")
                    || text.contains("Galley.EMERALD")) {
                    still.add(p.getFileName().toString());
                }
            }
        }
        Check.that(still.isEmpty(), "Hexes are the sea's only money: " + still);
        String assets = "src/main/resources/assets/hexhaki/";
        for (String one : new String[] {"few", "handful", "pouch"}) {
            Check.that(Files.exists(Path.of(assets + "textures/item/hexes_" + one + ".png")) && Files.exists(Path.of(assets + "models/item/hexes_" + one + ".json")),
                "the pouch's look: " + one);
        }
        Check.that(HexRules.look(3) == 1 && HexRules.look(50) == 2 && HexRules.look(500) == 3 && Files.readString(Path.of(assets + "models/item/hexes.json"))
            .contains("custom_model_data"), "as full as it is");
        Check.that(read("fleet/FleetShip.java").contains("HexRules.cargo(") && read("treasure/BuriedChest.java").contains("HexRules.buried(")
            && read("server/Quests.java").contains("HexServer.earn(player, r.hexes()") && read("server/WorldEvents.java").contains("HexServer.earn(hand, hexes"),
            "cargo, treasure, quests and events pay in Hexes");
    }
}
