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

import com.hexhaki.piece.soru.HomieTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SplittableRandom;

/**
 * 5.4.5: the Soul-Soul eater's homies talking (the owner: "SOMETIMES when you use an ability they send a message to you saying 'Yes
 * mama!' or 'Yes papa!' depending on the players gender ... and other conversation lots of lines"): soru/HomieTalk's lines (many, each
 * with its speaker, none twice), mama and papa, how often they speak, never the same line twice running, Napoleon and the Block Homies
 * only when they are there, the idle moments, and the wiring (server/HomieTalkServer from server/SoruMoves and the rest).
 */
public final class HomieTalkTests {
    private HomieTalkTests() {
    }

    public static void main(String[] args) throws Exception {
        lines();
        words();
        often();
        idle();
        wiring();
        Check.done("HomieTalkTests");
    }

    static void lines() {
        Check.that(HomieTalk.count() >= 300, "lots of lines: " + HomieTalk.count());
        Set<String> seen = new HashSet<>();
        for (HomieTalk.Moment m : HomieTalk.Moment.values()) {
            List<HomieTalk.Line> lines = HomieTalk.lines(m);
            Check.that(lines.size() >= 5, m + " has lines enough: " + lines.size());
            for (HomieTalk.Line l : lines) {
                Check.that(!l.text().isBlank() && l.text().length() <= 90, m + " line fits the chat: " + l.text());
                Check.that(seen.add(l.text()), "no line twice: " + l.text());
                Check.that(l.text().replace("{p}", "").replace("{P}", "").indexOf('{') < 0, "only {p}/{P} in " + l.text());
            }
        }
        for (int k = 0; k < HomieTalk.exchanges(); k++) {
            List<HomieTalk.Line> ex = HomieTalk.exchange(k);
            Check.that(ex.size() >= 2, "an exchange is two lines or more: " + k);
            Set<HomieTalk.Homie> who = new HashSet<>();
            for (HomieTalk.Line l : ex) {
                who.add(l.who());
                Check.that(l.who() != HomieTalk.Homie.BLOCK, "the Block Homies keep out of the big three's talk");
            }
            Check.that(who.size() >= 2, "an exchange is two homies talking: " + k);
        }
        // 5.4.8: the Conqueror's talk and the talk after their moves together: two homies or more, Napoleon-less ones always there
        java.util.List<java.util.List<HomieTalk.Line>> more = new java.util.ArrayList<>();
        for (int k = 0; k < HomieTalk.hakis(); k++) {
            more.add(HomieTalk.haki(k, true));
        }
        int afters = 0;
        for (HomieTalk.Moment m : HomieTalk.Moment.values()) {
            for (int k = 0; k < HomieTalk.afters(m); k++) {
                more.add(HomieTalk.after(m, k, true));
                afters++;
            }
        }
        Check.that(HomieTalk.hakis() >= 6 && afters >= 15, "talk of Haki (" + HomieTalk.hakis() + ") and after their moves (" + afters + ")");
        for (HomieTalk.Moment m : List.of(HomieTalk.Moment.MASER, HomieTalk.Moment.HEAVENLY, HomieTalk.Moment.BLITZ)) {
            Check.that(HomieTalk.afters(m) >= 3, "they talk over " + m);
            // (the Maser Cannon fires through Napoleon: its talk is always the three of them)
            Check.that(m == HomieTalk.Moment.MASER || HomieTalk.after(m, 0, false) != null, "without Napoleon too: " + m);
        }
        Check.that(HomieTalk.haki(0, false) != null, "the Haki talk without Napoleon too");
        for (java.util.List<HomieTalk.Line> ex : more) {
            Check.that(ex != null && ex.size() >= 2, "an exchange is two lines or more");
            Set<HomieTalk.Homie> who = new HashSet<>();
            for (HomieTalk.Line l : ex) {
                who.add(l.who());
                Check.that(l.who() != HomieTalk.Homie.BLOCK, "the Block Homies keep out of the big three's talk");
            }
            Check.that(who.size() >= 2, "an exchange is two homies talking: " + ex.get(0).text());
        }
        // the speakers fit the moves
        for (HomieTalk.Line l : HomieTalk.lines(HomieTalk.Moment.BEAM)) {
            Check.that(l.who() == HomieTalk.Homie.PROMETHEUS, "Prometheus breathes the fire");
        }
        for (HomieTalk.Moment m : List.of(HomieTalk.Moment.BARRAGE, HomieTalk.Moment.STORM)) {
            for (HomieTalk.Line l : HomieTalk.lines(m)) {
                Check.that(l.who() == HomieTalk.Homie.ZEUS, "Zeus throws the thunder: " + m);
            }
        }
        for (HomieTalk.Moment m : List.of(HomieTalk.Moment.NAPOLEON, HomieTalk.Moment.IKOKU, HomieTalk.Moment.BORN)) {
            for (HomieTalk.Line l : HomieTalk.lines(m)) {
                Check.that(l.who() == HomieTalk.Homie.NAPOLEON, "Napoleon's own: " + m);
            }
        }
        for (HomieTalk.Line l : HomieTalk.lines(HomieTalk.Moment.BLOCK)) {
            Check.that(l.who() == HomieTalk.Homie.BLOCK, "a Block Homie speaks for itself");
        }
        Set<HomieTalk.Homie> maser = new HashSet<>();
        for (HomieTalk.Line l : HomieTalk.lines(HomieTalk.Moment.MASER)) {
            maser.add(l.who());
        }
        Check.that(maser.size() == 3, "all three homies in the Maser Cannon");
    }

    static void words() {
        Check.that(HomieTalk.parent(true, true).equals("mama"), "a female player is mama");
        Check.that(HomieTalk.parent(true, false).equals("papa"), "a male player is papa");
        Check.that(HomieTalk.parent(false, false).equals("boss"), "no gender yet: boss");
        Check.that(HomieTalk.say("Yes {P}!", "mama").equals("Yes Mama!"), "Yes Mama!");
        Check.that(HomieTalk.say("Yes {P}!", "papa").equals("Yes Papa!"), "Yes Papa!");
        Check.that(HomieTalk.say("Hands off my {p}!", "papa").equals("Hands off my papa!"), "{p} small");
        String chat = HomieTalk.chat(new HomieTalk.Line(HomieTalk.Homie.PROMETHEUS, "Yes {P}!"), "mama");
        Check.that(chat.equals("§6Prometheus§7: §fYes Mama!"), "the chat line: " + chat);
        // the yes comes, said by whoever does the move
        SplittableRandom r = new SplittableRandom(7);
        int yes = 0;
        for (int i = 0; i < 4000; i++) {
            HomieTalk.Line l = HomieTalk.word(HomieTalk.Moment.BEAM, r.nextDouble(), r::nextInt, true, false, "");
            Check.that(l != null && l.who() == HomieTalk.Homie.PROMETHEUS, "the fire's answer is Prometheus's");
            if (isYes(l.text())) {
                yes++;
            }
        }
        Check.near(yes / 4000.0, HomieTalk.YES, 0.06, "the plain yes about as often as meant");
        // never the same line twice running
        String last = "";
        for (int i = 0; i < 4000; i++) {
            HomieTalk.Line l = HomieTalk.word(HomieTalk.Moment.BARRAGE, r.nextDouble(), r::nextInt, true, false, last);
            Check.that(!l.text().equals(last), "no line twice running");
            last = l.text();
        }
        // a soul taken, a homie's lunge, the wounds: no yes
        for (int i = 0; i < 2000; i++) {
            for (HomieTalk.Moment m : List.of(HomieTalk.Moment.SOUL, HomieTalk.Moment.GUARD, HomieTalk.Moment.HURT)) {
                HomieTalk.Line l = HomieTalk.word(m, 0.0, r::nextInt, true, false, "");
                Check.that(!isYes(l.text()), "nobody asked: no yes for " + m);
            }
        }
        // Napoleon only when he is there, a Block Homie only when one stands
        for (int i = 0; i < 2000; i++) {
            for (HomieTalk.Moment m : HomieTalk.Moment.values()) {
                HomieTalk.Line l = HomieTalk.word(m, r.nextDouble(), r::nextInt, false, false, "");
                if (l != null) {
                    Check.that(l.who() != HomieTalk.Homie.NAPOLEON && l.who() != HomieTalk.Homie.BLOCK, "only who is there: " + m);
                }
            }
        }
        Check.that(HomieTalk.word(HomieTalk.Moment.IKOKU, 0.9, r::nextInt, false, false, "") == null, "no Napoleon, no word of his");
        for (int i = 0; i < 500; i++) {
            for (HomieTalk.Homie who : List.of(HomieTalk.Homie.PROMETHEUS, HomieTalk.Homie.ZEUS)) {
                HomieTalk.Line l = HomieTalk.word(HomieTalk.Moment.GUARD, r.nextDouble(), r::nextInt, true, false, "", who);
                Check.that(l != null && l.who() == who, "the homie who lunged speaks for his lunge");
            }
        }
        Check.that(HomieTalk.word(HomieTalk.Moment.BLOCK, 0.9, r::nextInt, false, true, "") != null, "a Block Homie standing speaks");
        for (int i = 0; i < 200; i++) {
            List<HomieTalk.Line> ex = HomieTalk.talk(r.nextInt(HomieTalk.exchanges()), false);
            Check.that(ex != null, "an exchange without Napoleon there is");
            for (HomieTalk.Line l : ex) {
                Check.that(l.who() != HomieTalk.Homie.NAPOLEON, "no Napoleon in a talk he is not at");
            }
        }
    }

    static boolean isYes(String text) {
        for (String y : new String[] {"Yes {P}!", "Yes, {P}!!", "Yes {P}, right away!", "Right away, {P}!", "As you wish, {P}!",
            "On it, {P}!", "Yes {P}! Leave it to me!", "Yes {P}! Watch this!", "Whatever you say, {P}!", "Yes {P}, yes {P}!", "Coming, {P}!",
            "Of course, {P}!", "Yes {P}! Anything for you!", "Yes {P}! I won't let you down!", "Gladly, {P}!", "You got it, {P}!"}) {
            if (y.equals(text)) {
                return true;
            }
        }
        return false;
    }

    static void often() {
        // SOMETIMES: a move's start answered about three times in ten, never within the quiet
        Check.near(HomieTalk.chance(HomieTalk.Moment.BEAM), 0.3, 1e-9, "a move answered three times in ten");
        Check.that(HomieTalk.chance(HomieTalk.Moment.SOUL) > HomieTalk.CHANCE, "a soul taken is cheered more often");
        Check.that(HomieTalk.quiet(1000L, Long.MIN_VALUE), "the first word any time");
        Check.that(!HomieTalk.quiet(1000L, 1000L - HomieTalk.QUIET + 1), "never two words within the quiet");
        Check.that(HomieTalk.quiet(1000L, 1000L - HomieTalk.QUIET), "and again once it is over");
        // a long fight: a move a second for an hour; the words said, a line every so often, never a flood
        SplittableRandom r = new SplittableRandom(3);
        long last = Long.MIN_VALUE;
        int said = 0;
        for (long t = 0; t < 72000; t += 20) {
            if (HomieTalk.quiet(t, last) && r.nextDouble() < HomieTalk.CHANCE) {
                last = t;
                said++;
            }
        }
        Check.that(said > 100 && said <= 72000 / HomieTalk.QUIET, "now and then in a long fight: " + said + " in an hour");
        for (int i = 0; i < 1000; i++) {
            int gap = HomieTalk.gap(r.nextDouble());
            Check.that(gap >= HomieTalk.IDLE_LEAST && gap < HomieTalk.IDLE_MOST, "idle every three to six minutes");
        }
    }

    static void idle() {
        Check.that(HomieTalk.idle(true, true, true, true, 0.0) == HomieTalk.Moment.WATER, "in the sea, the sea first");
        Check.that(HomieTalk.idle(false, true, true, true, 0.0) == HomieTalk.Moment.HURT, "then the wounds");
        Check.that(HomieTalk.idle(false, false, true, true, 0.1) == HomieTalk.Moment.RAIN, "the rain");
        Check.that(HomieTalk.idle(false, false, false, true, 0.1) == HomieTalk.Moment.NIGHT, "the night");
        Check.that(HomieTalk.idle(false, false, false, true, 0.9) == HomieTalk.Moment.IDLE, "not always of the night");
        Check.that(HomieTalk.idle(false, false, false, false, 0.0) == HomieTalk.Moment.IDLE, "a plain day");
    }

    static String read(String path) throws Exception {
        return Files.readString(Path.of(path));
    }

    static void wiring() throws Exception {
        String moves = read("src/main/java/com/hexhaki/piece/server/SoruMoves.java");
        String server = read("src/main/java/com/hexhaki/piece/server/HomieTalkServer.java");
        String napoleon = read("src/main/java/com/hexhaki/piece/server/NapoleonServer.java");
        String block = read("src/main/java/com/hexhaki/piece/server/BlockHomieServer.java");
        for (String m : new String[] {"BEAM", "BARRAGE", "POCUS", "HEAVENLY", "BLITZ", "IKOKU", "MASER", "RIDE", "STORM", "SOUL", "GUARD"}) {
            Check.that(moves.contains("HomieTalk.Moment." + m), "SoruMoves answers " + m);
        }
        Check.that(moves.contains("HomieTalkServer.tick(player"), "the idle chatter ticks with the fruit");
        Check.that(moves.contains("HomieTalkServer.forget(player)"), "and is dropped with the moves");
        Check.that(napoleon.contains("HomieTalk.Moment.NAPOLEON") && napoleon.contains("HomieTalk.Moment.BORN"), "Napoleon drawn and born");
        Check.that(block.contains("HomieTalk.Moment.BLOCK"), "a Block Homie standing");
        Check.that(server.contains("ProfileServer.of(player).gender()"), "mama or papa by the player's own gender");
        // 5.4.5 (the owner: "It should just be shift right click on a block, any block, to turn them into a homie. Napoleon shouldn't
        // be even mentioned here")
        String kit = read("src/main/java/com/hexhaki/piece/server/SoruKit.java");
        Check.that(!block.contains("NapoleonItem") && block.contains("player.m_6144_()") && block.contains("SoruMoves.out(player)")
            && block.contains("instanceof net.minecraft.world.item.BlockItem)"), "Block Homies: sneak and right-click a block in fruit mode, no Napoleon");
        Check.that(moves.contains("BlockHitResult aimed = homieGesture(player);") && moves.contains("if (aimed != null) {"),
            "Zeus's barrage never fires on the Block Homies' gesture");
        // 5.4.8 (the owner: "You can do it without anything in your hand"): the empty hand's right click (the fruit's use) gives the soul
        Check.that(moves.contains("BlockHomieServer.infuse(player, aimed.m_82425_());") && block.contains("static void infuse(ServerPlayer player, BlockPos pos)"),
            "an empty hand's sneaking right click at a block gives it a soul");
        Check.that(!kit.contains("Holding Napoleon, sneak") && kit.contains("In fruit mode, sneak and right-click a block"),
            "the move's text says so");
        Check.that(server.contains("m_5661_(") && server.contains(", false)"), "in the chat, to the eater alone");
    }
}
