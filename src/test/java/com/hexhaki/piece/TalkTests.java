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

import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.npc.SeaNames;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.SeaRomance;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.RomanceRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * The talk with pirates, marines and civilians (npc/SeaTalk, SeaBonds, SeaNames, CivilianRules).
 */
public final class TalkTests {
    static final String[] GHOUL = {"ghoul", "kagune", "kakugan", "ccg", "anteiku", "dove", "human flesh", "rc cell"};

    public static void main(String[] args) throws Exception {
        everyVoice();
        whoTalks();
        crew();
        bands();
        civilians();
        standing();
        romance();
        spokenFor();
        robbery();
        oneAtATime();
        Check.done("TalkTests");
    }

    /** A player's word that a talk is over ends their own talk alone: the one whom an NPC talks with by then keeps it. */
    static void oneAtATime() throws Exception {
        java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece/");
        for (String npc : new String[] {"SeaFighter", "Civilian", "Child"}) {
            String code = java.nio.file.Files.readString(src.resolve("npc/" + npc + ".java"));
            int at = code.indexOf("public void letGo(LivingEntity who)");
            Check.that(at > 0 && code.substring(at, Math.min(code.length(), at + 160)).contains("this.talkWith == who"),
                npc + " is let go only by whom they talk with");
        }
        for (String server : new String[] {"SeaTalkServer", "GalleyServer", "ShipwrightServer", "MarketServer"}) {
            String code = java.nio.file.Files.readString(src.resolve("server/" + server + ".java"));
            Check.that(code.contains("letGo(player)") && !code.contains(".talking(null"), server + " ends the asking player's talk alone");
        }
        String gun = java.nio.file.Files.readString(src.resolve("server/GunServer.java"));
        Check.that(gun.contains("Double.isFinite(aim."), "a flintlock's aim that is no number is not fired along");
    }

    static SeaTalk.Context context(SeaTalk.Speaker speaker, SeaTalk.Temper temper, Faction player, int regard, boolean ally, int seed) {
        return new SeaTalk.Context(speaker, temper, seed % 3, seed % 2 == 0, SeaNames.given(seed, seed % 2 == 0), seed,
            speaker == SeaTalk.Speaker.CIVILIAN ? SeaTalk.Trade.of(seed) : null, player, regard, ally, ally && seed % 2 == 0, seed % 3 == 0,
            seed % 4 == 0, seed % 64, seed % 5 == 0, seed % 7 == 0, seed % 2 == 1);
    }

    /**
     * The rules of robbing people (npc/Robbery). A pirate is offered it before a townsperson, nobody else; tried once, it is ALREADY
     * whatever the roll; a Yonko's bounty is handed everything, shaking; no Marine near, no running for one; the timid never fight; the
     * bigger the bounty, the fewer fight; every trade hands over something real (the seafood by its id); the Navy pays more for a bigger
     * pirate.
     */
    static void robbery() {
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker != SeaTalk.Speaker.CIVILIAN) {
                continue;
            }
            SeaTalk.Context pirate = context(SeaTalk.Speaker.CIVILIAN, temper, Faction.PIRATE, 0, false, 1);
            SeaTalk.Context marine = context(SeaTalk.Speaker.CIVILIAN, temper, Faction.MARINE, 0, false, 1);
            Check.that(SeaTalk.open(pirate).choices().contains(SeaTalk.Choice.ROB) && !SeaTalk.open(marine).choices().contains(SeaTalk.Choice.ROB),
                temper + ": a pirate may rob it, a Marine never");
            for (int level = 0; level <= 5; level++) {
                int fights = 0;
                int fetches = 0;
                int fightsAlone = 0;
                for (int i = 0; i < 100; i++) {
                    double roll = i / 100.0;
                    Check.that(com.hexhaki.piece.npc.Robbery.outcome(true, level, temper, true, roll) == com.hexhaki.piece.npc.Robbery.ALREADY,
                        temper + ": never twice");
                    int near = com.hexhaki.piece.npc.Robbery.outcome(false, level, temper, true, roll);
                    int alone = com.hexhaki.piece.npc.Robbery.outcome(false, level, temper, false, roll);
                    Check.that(alone != com.hexhaki.piece.npc.Robbery.FETCH, temper + ": no Marine near, none fetched");
                    if (level >= com.hexhaki.piece.npc.Robbery.DARE_NOT) {
                        Check.that(near == com.hexhaki.piece.npc.Robbery.SHAKING, temper + ": a Yonko is handed it all, shaking");
                    }
                    fights += near == com.hexhaki.piece.npc.Robbery.FIGHT ? 1 : 0;
                    fetches += near == com.hexhaki.piece.npc.Robbery.FETCH ? 1 : 0;
                    fightsAlone += alone == com.hexhaki.piece.npc.Robbery.FIGHT ? 1 : 0;
                }
                if (temper == SeaTalk.Temper.TIMID) {
                    Check.that(fights == 0, "the timid never fight");
                }
                if (level == 0 && temper != SeaTalk.Temper.GRUFF) {
                    Check.that(fetches > 0, temper + ": with a Marine near, some run for one");
                }
                if (level == 0 && temper == SeaTalk.Temper.GRUFF) {
                    Check.that(fightsAlone >= 40, "the gruff fight a small pirate often (" + fightsAlone + " in 100)");
                }
                if (level == 3 && temper == SeaTalk.Temper.GRUFF) {
                    Check.that(fightsAlone < 25, "a big bounty: few dare (" + fightsAlone + " in 100)");
                }
            }
        }
        java.util.Set<String> foods = new java.util.HashSet<>();
        for (com.hexhaki.piece.cooking.Seafood.Food f : com.hexhaki.piece.cooking.Seafood.all()) {
            foods.add("hexhaki:" + f.id());
        }
        for (SeaTalk.Trade trade : SeaTalk.Trade.values()) {
            for (int seed = 0; seed < 20; seed++) {
                java.util.Random r = new java.util.Random(seed);
                List<com.hexhaki.piece.npc.Robbery.Take> loot = com.hexhaki.piece.npc.Robbery.loot(trade, false, r::nextInt);
                List<com.hexhaki.piece.npc.Robbery.Take> shaking = com.hexhaki.piece.npc.Robbery.loot(trade, true, new java.util.Random(seed)::nextInt);
                Check.that(!loot.isEmpty(), trade + ": hands over something");
                int n = 0;
                int m = 0;
                for (com.hexhaki.piece.npc.Robbery.Take t : loot) {
                    boolean purse = t.item().equals(com.hexhaki.piece.hexes.HexRules.ITEM);
                    Check.that(t.count() > 0 && t.count() <= (purse ? trade == SeaTalk.Trade.NOBLE ? 300 : 130 : 64), trade + ": " + t);
                    Check.that(purse || t.item().startsWith("minecraft:") || foods.contains(t.item()), trade + ": a real thing: " + t.item());
                    n += t.count();
                }
                for (com.hexhaki.piece.npc.Robbery.Take t : shaking) {
                    m += t.count();
                }
                Check.that(m > n, trade + ": shaking, more of it (" + m + " > " + n + ")");
            }
        }
    }

    /** Every speaker, temper, flag and trust says something on every page and to every answer it offers, and no ghoul is left in it. */
    static void everyVoice() {
        int checked = 0;
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (Faction player : new Faction[] {Faction.PIRATE, Faction.MARINE, Faction.UNSET}) {
                for (int regard : new int[] {-30, 0, 25, 60}) {
                    for (boolean ally : new boolean[] {false, true}) {
                        for (int seed = 0; seed < 12; seed++) {
                            SeaTalk.Context c = context(temper.speaker, temper, player, regard, ally, seed);
                            SeaTalk.Page open = SeaTalk.open(c);
                            line(open.line(), temper + " greeting");
                            Check.that(open.choices().contains(SeaTalk.Choice.LEAVE), "a page can always be left");
                            Check.that(open.choices().size() <= com.hexhaki.piece.network.S2CSeaTalk.MOST, "a page fits");
                            for (SeaTalk.Choice choice : open.choices()) {
                                SeaTalk.Reply reply = SeaTalk.answer(c, choice);
                                if (choice == SeaTalk.Choice.ROB) {
                                    // 5.4.9: the server's (server/RobberyServer): every answer it can give, in this temper's words
                                    Check.that(player == Faction.PIRATE && temper.speaker == SeaTalk.Speaker.CIVILIAN,
                                        "only a pirate robs, and only a townsperson");
                                    for (int o = com.hexhaki.piece.npc.Robbery.HAND_OVER; o <= com.hexhaki.piece.npc.Robbery.ALREADY; o++) {
                                        line(com.hexhaki.piece.npc.Robbery.line(o, temper, seed), temper + " robbed " + o);
                                    }
                                } else if (choice != SeaTalk.Choice.LEAVE) {
                                    line(reply.line(), temper + " " + choice);
                                }
                                checked++;
                            }
                            SeaTalk.Page topics = SeaTalk.topics(c);
                            Check.that(topics.choices().contains(SeaTalk.Choice.BACK) && topics.choices().contains(SeaTalk.Choice.LEAVE),
                                "the topics' page goes back and out");
                            for (int i = 0; i < topics.choices().size(); i++) {
                                SeaTalk.Choice choice = topics.choices().get(i);
                                Check.that(!topics.label(i).isEmpty(), "every topic has its question");
                                if (choice.topic() >= 0) {
                                    line(SeaTalk.answer(c, choice).line(), temper + " topic " + choice.topic());
                                    checked++;
                                }
                            }
                        }
                    }
                }
            }
        }
        Check.that(checked > 5000, "every voice heard (" + checked + ")");
    }

    static void line(String line, String what) {
        Check.that(line != null && line.length() > 3 && line.length() < 400, what + ": says something");
        String low = line.toLowerCase(Locale.ROOT);
        for (String word : GHOUL) {
            Check.that(!low.contains(word), what + ": no ghoul talk (" + word + ")");
        }
    }

    /**
     * HexGhoul's romance in the talk: a flirt for one who could fall for the player, a partner's romance page (I love you, a kiss, a hug,
     * talking about us), every line of it in every temper's voice, nothing of HexGhoul's world left in it; the kiss's rules HexGhoul's.
     */
    static void romance() {
        String[] foreign = {"village", "tokyo", "ward", "eto", "kaneki", "touka"};
        for (String said : SeaRomance.all()) {
            line(said, "romance line");
            String low = said.toLowerCase(Locale.ROOT);
            for (String word : foreign) {
                Check.that(!low.matches(".*\\b" + word + "\\b.*"), "romance line: nothing of HexGhoul's world (" + word + "): " + said);
            }
        }
        int seed = 0;
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (int regard : new int[] {0, SeaBonds.FRIEND, 90}) {
                seed++;
                SeaTalk.Family single = new SeaTalk.Family(true, 0, false, false, -1.0, false, null);
                SeaTalk.Family partner = new SeaTalk.Family(true, 1, false, false, -1.0, false, null);
                SeaTalk.Context alone = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, temper, 0, true, "Nami", seed, SeaTalk.Trade.of(seed),
                    Faction.PIRATE, regard, false, false, false, true, 0, false, false, true, single);
                SeaTalk.Context loved = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, temper, 0, true, "Nami", seed, SeaTalk.Trade.of(seed),
                    Faction.PIRATE, regard, false, false, false, true, 0, false, false, true, partner);
                List<SeaTalk.Choice> first = SeaTalk.open(alone).choices();
                Check.that(first.contains(SeaTalk.Choice.FLIRT) && !first.contains(SeaTalk.Choice.SWEET), temper + ": one who could fall for them is flirted with");
                List<SeaTalk.Choice> theirs = SeaTalk.open(loved).choices();
                Check.that(!theirs.contains(SeaTalk.Choice.WHO) && !SeaTalk.social(loved).choices().contains(SeaTalk.Choice.INSULT), temper + ": nobody asks their own partner who they are");
                Check.that(theirs.contains(SeaTalk.Choice.SWEET) && !theirs.contains(SeaTalk.Choice.FLIRT), temper + ": a partner's romance page");
                line(SeaTalk.answer(alone, SeaTalk.Choice.FLIRT).line(), temper + " flirted with");
                Check.that(SeaTalk.answer(alone, SeaTalk.Choice.FLIRT).regard() == SeaTalk.FLIRTED, temper + ": a flirt that lands brings trust");
                SeaTalk.Page page = SeaTalk.romance(loved);
                Check.that(page.choices().containsAll(List.of(SeaTalk.Choice.ROMANCE)) && page.choices().contains(SeaTalk.Choice.BACK),
                    temper + ": the romance page: I love you, their hands, a kiss, us, back");
                Check.that(page.labels().contains("Kiss Nami.") && page.labels().contains("Take Nami's hands."), temper + ": the kiss and the hands by name");
                Check.that(SeaTalk.answer(loved, SeaTalk.Choice.CLOSE).effect() == SeaTalk.Effect.NEAR
                    && SeaTalk.answer(alone, SeaTalk.Choice.CLOSE).effect() == SeaTalk.Effect.NONE, temper + ": hand in hand, and only with a partner");
                Check.that(SeaTalk.answer(loved, SeaTalk.Choice.KISS).effect() == SeaTalk.Effect.KISSES, temper + ": a kiss: which one?");
                line(SeaTalk.answer(loved, SeaTalk.Choice.KISS).line(), temper + " asked for a kiss");
                SeaTalk.Page kisses = SeaTalk.kisses(loved);
                Check.that(kisses.choices().containsAll(List.of(SeaTalk.Choice.KISSES)) && kisses.choices().contains(SeaTalk.Choice.BACK)
                    && kisses.choices().contains(SeaTalk.Choice.HUG) && kisses.labels().contains("Hug Nami.")
                    && kisses.labels().size() == kisses.choices().size(), temper + ": the page of kisses, a hug among them");
                for (int i = 0; i < SeaTalk.Choice.KISSES.length; i++) {
                    SeaTalk.Choice one = SeaTalk.Choice.KISSES[i];
                    Check.that(one.kiss() == Kiss.values()[i] && SeaTalk.answer(loved, one).effect() == SeaTalk.Effect.KISS
                        && SeaTalk.answer(alone, one).effect() == SeaTalk.Effect.NONE, temper + " " + one + ": acted, and only by a partner");
                    line(SeaRomance.after(one.kiss(), temper, seed), temper + " after " + one);
                }
                Check.that(SeaTalk.answer(loved, SeaTalk.Choice.HUG).effect() == SeaTalk.Effect.HUG, temper + ": a hug is acted, not said");
                line(SeaTalk.answer(loved, SeaTalk.Choice.LOVE_YOU).line(), temper + " told I love you");
                for (SeaTalk.Choice topic : SeaTalk.Choice.ABOUT_US) {
                    SeaTalk.Reply reply = SeaTalk.answer(loved, topic);
                    line(reply.line(), temper + " " + topic);
                    Check.that(reply.effect() == SeaTalk.Effect.ABOUT_US, temper + " " + topic + ": stays on the page about us");
                }
                Check.that(SeaTalk.answer(alone, SeaTalk.Choice.KISS).effect() != SeaTalk.Effect.KISSES, temper + ": no kiss before they are together");
                line(SeaRomance.kissed(temper, seed), temper + " kissed");
                line(SeaRomance.hugged(temper, seed), temper + " hugged");
            }
        }
        // a pirate or a Marine of the other side, a child: no romance
        SeaTalk.Context foe = new SeaTalk.Context(SeaTalk.Speaker.MARINE, SeaTalk.Temper.DUTIFUL, 0, true, "Hina", 4, null, Faction.PIRATE, 90, false,
            false, false, true, 0, false, false, true, new SeaTalk.Family(true, 0, false, false, -1.0, false, null));
        Check.that(!SeaTalk.open(foe).choices().contains(SeaTalk.Choice.FLIRT), "no flirting with the other side's fighters");
        // one of its own accord leans in and waits: a right click or the sneak key answers it; walked away from or never answered, left hanging.
        // any kind but the one on the lips, asked for, needs no key at all: it begins and ends by itself, the sneak key held only makes it last
        Check.that(RomanceRules.lean(10, false, 1.0) == RomanceRules.Lean.WAIT, "it waits");
        Check.that(RomanceRules.lean(10, true, 1.0) == RomanceRules.Lean.KISS, "answered: they kiss");
        Check.that(RomanceRules.lean(10, true, RomanceRules.AWAY + 1) == RomanceRules.Lean.HANGING, "walked off: hanging");
        Check.that(RomanceRules.lean(RomanceRules.WAIT, false, 1.0) == RomanceRules.Lean.HANGING, "never answered: hanging");
        Check.that(!RomanceRules.parts(Kiss.LEAST - 1, false, false) && RomanceRules.parts(Kiss.LEAST, false, false), "the key let go: they part, a peck at least");
        Check.that(!RomanceRules.parts(300, true, false) && RomanceRules.parts(RomanceRules.HOLD_MOST, true, false), "held for as long as they like, to a limit");
        for (Kiss kiss : Kiss.values()) {
            Check.that(RomanceRules.waits(kiss, true) && RomanceRules.waits(kiss, false) == (kiss == Kiss.LIPS), "the kiss on the lips waits for the key: " + kiss);
        }
    }

    /**
     * 7.1.8: another player's partner or spouse: a friend, and nothing more. Whatever their trust, nothing romantic is offered on any page,
     * and every romantic word there is, asked all the same (two players talking with one person at once), is turned down.
     */
    static void spokenFor() {
        java.util.EnumSet<SeaTalk.Choice> romantic = java.util.EnumSet.of(SeaTalk.Choice.COURT, SeaTalk.Choice.PROPOSE,
            SeaTalk.Choice.FLIRT, SeaTalk.Choice.SWEET, SeaTalk.Choice.LOVE_YOU, SeaTalk.Choice.KISS, SeaTalk.Choice.HUG, SeaTalk.Choice.DATE,
            SeaTalk.Choice.US, SeaTalk.Choice.CLOSE);
        romantic.addAll(List.of(SeaTalk.Choice.ROMANCE));
        romantic.addAll(List.of(SeaTalk.Choice.KISSES));
        romantic.addAll(List.of(SeaTalk.Choice.ABOUT_US));
        romantic.addAll(List.of(SeaTalk.Choice.HEARTS));
        romantic.addAll(List.of(SeaTalk.Choice.LIFE));
        romantic.addAll(List.of(SeaTalk.Choice.SAY_1, SeaTalk.Choice.SAY_2, SeaTalk.Choice.SAY_3, SeaTalk.Choice.HEART_NEXT));
        java.util.EnumSet<SeaTalk.Effect> never = java.util.EnumSet.of(SeaTalk.Effect.PARTNER, SeaTalk.Effect.MARRY,
            SeaTalk.Effect.KISS, SeaTalk.Effect.KISSES, SeaTalk.Effect.HUG, SeaTalk.Effect.DATE, SeaTalk.Effect.ROMANCE, SeaTalk.Effect.ABOUT_US,
            SeaTalk.Effect.HEART, SeaTalk.Effect.NEAR);
        int seed = 0;
        for (SeaTalk.Speaker speaker : new SeaTalk.Speaker[] {SeaTalk.Speaker.CIVILIAN, SeaTalk.Speaker.PIRATE, SeaTalk.Speaker.MARINE}) {
            for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
                for (int regard : new int[] {0, SeaBonds.FRIEND, SeaBonds.MOST}) {
                    seed++;
                    Faction flag = speaker == SeaTalk.Speaker.MARINE ? Faction.MARINE : Faction.PIRATE;
                    SeaTalk.Context theirs = new SeaTalk.Context(speaker, temper, 0, true, "Nami", seed, speaker == SeaTalk.Speaker.CIVILIAN
                        ? SeaTalk.Trade.of(seed) : null, flag, regard, false, false, false, true, 0, false, false, true,
                        new SeaTalk.Family(true, 0, true, false, -1.0, false, null));
                    String who = speaker + " " + temper + " " + regard;
                    List<SeaTalk.Choice> offered = SeaTalk.open(theirs).choices();
                    Check.that(java.util.Collections.disjoint(offered, romantic), who + ": nothing romantic offered to another player's: " + offered);
                    Check.that(!offered.contains(SeaTalk.Choice.INVITE), who + ": not asked away from their own");
                    Check.that(SeaTalk.tag(theirs).equals("SPOKEN FOR"), who + ": the talk says why");
                    for (SeaTalk.Choice one : romantic) {
                        SeaTalk.Reply reply = SeaTalk.answer(theirs, one);
                        Check.that(!never.contains(reply.effect()) && reply.regard() <= 0 && !reply.line().isEmpty(),
                            who + ": " + one + " turned down: " + reply);
                        line(reply.line(), who + " " + one);
                    }
                    Check.that(SeaTalk.answer(theirs, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.NONE, who + ": stays with their own");
                    Check.that(offered.contains(SeaTalk.Choice.TALK) && offered.contains(SeaTalk.Choice.MORE), who + ": a friend to talk with");
                    SeaTalk.Reply chat = SeaTalk.answer(theirs, SeaTalk.Choice.CHAT);
                    Check.that(chat.regard() == SeaBonds.CHAT, who + ": and their friendship grows: " + chat);
                    // the player with a partner of their own; no match: no yes either, however much they are trusted
                    for (SeaTalk.Family f : new SeaTalk.Family[] {new SeaTalk.Family(true, 0, false, true, -1.0, false, null),
                        new SeaTalk.Family(false, 0, false, false, -1.0, false, null)}) {
                        SeaTalk.Context no = new SeaTalk.Context(speaker, temper, 0, true, "Nami", seed, speaker == SeaTalk.Speaker.CIVILIAN
                            ? SeaTalk.Trade.of(seed) : null, flag, regard, false, false, false, true, 0, false, false, true, f);
                        for (SeaTalk.Choice one : new SeaTalk.Choice[] {SeaTalk.Choice.COURT, SeaTalk.Choice.PROPOSE}) {
                            SeaTalk.Reply reply = SeaTalk.answer(no, one);
                            Check.that(reply.effect() == SeaTalk.Effect.NONE, who + ": " + one + " turned down: " + f);
                            line(reply.line(), who + " " + one);
                        }
                    }
                }
            }
        }
        // the first of two to ask has the yes
        SeaTalk.Context free = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Nami", 3, SeaTalk.Trade.of(3),
            Faction.PIRATE, SeaBonds.MOST, false, false, false, true, 0, false, false, true, new SeaTalk.Family(true, 0, false, false, -1.0, false, null));
        Check.that(SeaTalk.answer(free, SeaTalk.Choice.COURT).effect() == SeaTalk.Effect.PARTNER, "one who is free says yes");
    }

    /** The other side's fighters never talk; one that hates the player never does; civilians talk to anyone. */
    static void whoTalks() {
        Check.that(!SeaTalk.talks(SeaTalk.Speaker.PIRATE, Faction.MARINE, 0), "a pirate never talks to a Marine");
        Check.that(!SeaTalk.talks(SeaTalk.Speaker.MARINE, Faction.PIRATE, 0), "a marine never talks to a pirate");
        Check.that(SeaTalk.talks(SeaTalk.Speaker.PIRATE, Faction.PIRATE, 0) && SeaTalk.talks(SeaTalk.Speaker.MARINE, Faction.MARINE, 0),
            "a fighter talks to its own side");
        Check.that(SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE, 0) && SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.MARINE, 0),
            "a civilian talks to anyone");
        Check.that(!SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.MARINE, SeaBonds.ENEMY), "one that hates the player does not");
        // a first meeting is never "you again": townsfolk meet a pirate as a stranger, a pirate's start is not soured
        Check.that(SeaBonds.mended(SeaBonds.ENEMY, 0) == SeaBonds.ENEMY && SeaBonds.mended(SeaBonds.LEAST, 1) > SeaBonds.LEAST, "a grudge mends by the day");
        Check.that(SeaBonds.mended(SeaBonds.LEAST, 30) == SeaBonds.SOURED && SeaBonds.mended(SeaBonds.ENEMY, 4000) == SeaBonds.SOURED
            && SeaTalk.talks(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE, SeaBonds.SOURED), "in time they talk again, and are no warmer than soured");
        Check.that(SeaBonds.mended(SeaBonds.ENEMY + 1, 9) == SeaBonds.ENEMY + 1 && SeaBonds.mended(50, 9) == 50, "any other trust stays as it is");
        Check.that(SeaBonds.start(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE) > SeaBonds.SOURED, "a pirate's first meeting is not soured");
        // pirate- and marine-specific: the same civilian greets a pirate and a Marine differently
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CIVILIAN) {
                String toPirate = SeaTalk.open(context(SeaTalk.Speaker.CIVILIAN, temper, Faction.PIRATE, 0, false, 3)).line();
                String toMarine = SeaTalk.open(context(SeaTalk.Speaker.CIVILIAN, temper, Faction.MARINE, 0, false, 3)).line();
                Check.that(!toPirate.equals(toMarine), temper + ": a pirate and a Marine are greeted differently");
            }
        }
    }

    /** Only a fighter of the player's own side is asked to sail with them, and only once it trusts them as a friend. */
    static void crew() {
        SeaTalk.Context stranger = context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, 5, false, 1);
        Check.that(!SeaTalk.open(stranger).choices().contains(SeaTalk.Choice.INVITE), "no invitation to a stranger");
        SeaTalk.Context friendly = context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, SeaBonds.FRIENDLY, false, 1);
        Check.that(SeaTalk.open(friendly).choices().contains(SeaTalk.Choice.INVITE), "the invitation once friendly");
        Check.that(SeaTalk.answer(friendly, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.NONE, "turned down until a friend");
        SeaTalk.Context friend = context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.LOYAL, Faction.PIRATE, SeaBonds.FRIEND + 5, false, 1);
        Check.that(SeaTalk.answer(friend, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.ALLY, "a friend sails with them");
        SeaTalk.Context full = new SeaTalk.Context(SeaTalk.Speaker.MARINE, SeaTalk.Temper.DUTIFUL, 1, false, "Bram", 1, null, Faction.MARINE,
            SeaBonds.FRIEND + 5, false, false, false, false, 0, false, false, false);
        Check.that(SeaTalk.answer(full, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.NONE, "no room, no new ally");
        SeaTalk.Context civilian = context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, Faction.PIRATE, 90, false, 1);
        Check.that(!SeaTalk.open(civilian).choices().contains(SeaTalk.Choice.INVITE), "a civilian is never asked to fight");
        SeaTalk.Context ally = context(SeaTalk.Speaker.MARINE, SeaTalk.Temper.STERN, Faction.MARINE, 60, true, 2);
        List<SeaTalk.Choice> choices = SeaTalk.open(ally).choices();
        Check.that(choices.contains(SeaTalk.Choice.PART) && (choices.contains(SeaTalk.Choice.FOLLOW) || choices.contains(SeaTalk.Choice.STAY))
            && !choices.contains(SeaTalk.Choice.INSULT), "an ally follows, holds or parts, never insulted");
        Check.that(SeaTalk.answer(ally, SeaTalk.Choice.PART).effect() == SeaTalk.Effect.PART, "parting ends it");
        Check.that(SeaTalk.answer(context(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.ROWDY, Faction.PIRATE, 0, false, 1), SeaTalk.Choice.INSULT)
            .effect() == SeaTalk.Effect.ANGER, "an insulted rowdy pirate fights");
        Check.that(SeaTalk.answer(context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.TIMID, Faction.PIRATE, 0, false, 1), SeaTalk.Choice.INSULT)
            .effect() == SeaTalk.Effect.FLEE, "a scared civilian runs");
    }

    /** The trust's bands in order, starting points by side, and once-a-day talk not paid twice. */
    static void bands() {
        Check.that(SeaBonds.band(SeaBonds.ENEMY) == SeaBonds.Band.ENEMY && SeaBonds.band(-1) == SeaBonds.Band.COLD
            && SeaBonds.band(0) == SeaBonds.Band.STRANGER && SeaBonds.band(SeaBonds.FRIENDLY) == SeaBonds.Band.FRIENDLY
            && SeaBonds.band(SeaBonds.FRIEND) == SeaBonds.Band.FRIEND, "the bands, enemy to friend");
        Check.that(SeaBonds.clamp(500) == SeaBonds.MOST && SeaBonds.clamp(-500) == SeaBonds.LEAST, "trust kept in range");
        Check.that(SeaBonds.start(SeaTalk.Speaker.PIRATE, Faction.PIRATE) > 0 && SeaBonds.start(SeaTalk.Speaker.MARINE, Faction.PIRATE) == 0,
            "own side trusts a little");
        Check.that(SeaBonds.start(SeaTalk.Speaker.CIVILIAN, Faction.MARINE) > SeaBonds.start(SeaTalk.Speaker.CIVILIAN, Faction.PIRATE),
            "townsfolk trust a Marine more than a pirate");
        SeaTalk.Context today = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Ada", 4, SeaTalk.Trade.FISHER,
            Faction.MARINE, 10, false, false, true, true, 0b111111, true, true, false);
        Check.that(SeaTalk.answer(today, SeaTalk.Choice.WHO).regard() == 0 && SeaTalk.answer(today, SeaTalk.Choice.CHAT).regard() == 0
            && SeaTalk.answer(today, SeaTalk.Choice.NEWS).regard() == 0 && SeaTalk.answer(today, SeaTalk.Choice.KIND_WORD).regard() == 0
            && SeaTalk.answer(today, SeaTalk.Choice.TOPIC_3).regard() == 0, "what was said already is not paid again");
        // a friend is reachable in a few days of talk (own side: name, a chat, every topic, the news)
        int first = SeaBonds.SAME_SIDE + SeaBonds.WHO + SeaBonds.CHAT + 6 * SeaBonds.TOPIC + SeaBonds.NEWS;
        Check.that(first >= SeaBonds.FRIENDLY && first + 2 * (SeaBonds.CHAT + SeaBonds.NEWS) >= SeaBonds.FRIEND, "a friend in a few days");
    }

    /** Townsfolk: their looks dressed for their trades, painted, men and women, names from both lists. */
    static void civilians() throws java.io.IOException {
        boolean men = false;
        boolean women = false;
        java.util.Set<SeaTalk.Trade> trades = java.util.EnumSet.noneOf(SeaTalk.Trade.class);
        String page = Files.readString(Path.of("src/main/java/com/hexhaki/piece/network/S2CSeaTalk.java"));
        Check.that(CivilianRules.LOOKS.length > 127 && page.contains("writeInt(m.look)") && page.contains("int look = buffer.readInt()"), "a look past a byte's reach arrives as it was sent");
        for (int look = 0; look < CivilianRules.LOOKS.length; look++) {
            Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + ".png"))
                && Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_closed.png")),
                "every civilian look has its skin and its shut eyes: " + look);
            men |= !CivilianRules.female(look);
            women |= CivilianRules.female(look);
            trades.add(CivilianRules.trade(look));
        }
        Check.that(men && women, "townsmen and townswomen");
        Check.that(trades.size() == SeaTalk.Trade.values().length, "every trade has a look");
        Check.that(!SeaNames.given(1, true).equals(SeaNames.given(1, false)), "women's and men's names");
        Check.that(CivilianRules.FAR > CivilianRules.NEAR, "townsfolk spawn numbers in range");
    }

    // ------------------------------------------------------------------ 4.2.7: by where the player stands

    static SeaTalk.Context stood(SeaTalk.Speaker speaker, SeaTalk.Temper temper, Standing standing, int regard, int seed) {
        return new SeaTalk.Context(speaker, temper, seed % 3, seed % 2 == 0, SeaNames.given(seed, seed % 2 == 0), seed,
            speaker == SeaTalk.Speaker.CIVILIAN ? SeaTalk.Trade.of(seed) : null, standing.side(), regard, false, false, false, false, 0, false,
            false, true, SeaTalk.Family.NONE, standing);
    }

    /** The bands each speaker talks to (a pirate to pirates, drifters, and in terror to Admirals; a marine to marines and drifters). */
    static String[] bandsOf(String speaker) {
        return switch (speaker) {
            case "pirate" -> new String[] {"p0", "p1", "p2", "p3", "p4", "p5", "n", "m4", "m5"};
            case "marine" -> new String[] {"m0", "m1", "m2", "m3", "m4", "m5", "n"};
            default -> new String[] {"p0", "p1", "p2", "p3", "p4", "p5", "m0", "m1", "m2", "m3", "m4", "m5", "n"};
        };
    }

    static String[] tempersOf(String speaker) {
        return switch (speaker) {
            case "pirate" -> new String[] {"rowdy", "cunning", "loyal"};
            case "marine" -> new String[] {"dutiful", "stern", "easy"};
            case "child" -> new String[] {"cheerful", "shy", "cheeky"};
            default -> new String[] {"kind", "timid", "gruff", "chatty", "shrewd"};
        };
    }

    /**
     * Every speaker has words for every band it talks to, in every temper, in every situation; the bands and titles by renown; a pirate
     * before an Admiral begs and runs; the great are let off what a small name is not; famous names find crews sooner.
     */
    static void standing() {
        SeaLines lines;
        try (java.io.InputStream in = Files.newInputStream(Path.of("src/main/resources/assets/hexhaki/talk/standing.txt"))) {
            lines = SeaLines.read(in);
        } catch (java.io.IOException failure) {
            Check.that(false, "standing.txt reads: " + failure);
            return;
        }
        SeaLines.use(lines);
        java.util.Set<String> speakers = new java.util.HashSet<>(java.util.Set.of(SeaLines.SPEAKERS));
        speakers.add("child"); // 4.2.8: a child's fear of a sea king
        java.util.Set<String> situations = new java.util.HashSet<>(java.util.Set.of(SeaLines.SITUATIONS));
        situations.addAll(java.util.List.of(SeaLines.FIGHTER_EVENTS)); // 4.7.2: shouted in the world (server/NpcBarks)
        situations.addAll(java.util.List.of(SeaLines.TOWN_EVENTS));
        situations.addAll(java.util.List.of(SeaLines.LANDING_EVENTS));
        situations.addAll(java.util.List.of(SeaLines.LORE)); // 4.8.0: more answers to the topics
        java.util.Set<String> distinct = new java.util.HashSet<>();
        for (SeaLines.Line line : lines.lines()) {
            Check.that(speakers.contains(line.speaker()) && situations.contains(line.situation()), "a known speaker and situation: " + line);
            for (String band : line.bands()) {
                Check.that(java.util.Arrays.asList(bandsOf(line.speaker())).contains(band), line.speaker() + " talks to " + band + ": " + line);
                // A marine's honor is counted like a bounty: spoken of the same way
                Check.that(!line.text().contains("{figure}") || !band.equals("n"), "a bounty or an honor only for one with a flag: " + line);
            }
            for (String temper : line.tempers()) {
                Check.that(java.util.Arrays.asList(tempersOf(line.speaker())).contains(temper), "its own temper: " + line);
            }
            line(line.text(), "standing line");
            Check.that(distinct.add(line.speaker() + line.situation() + line.text()), "no line twice: " + line.text());
        }
        Check.that(lines.lines().size() >= 450, "hundreds of hand-written lines (" + lines.lines().size() + ")");
        // every speaker, band, temper and situation it has
        java.util.Set<String> sentences = new java.util.HashSet<>();
        for (String speaker : SeaLines.SPEAKERS) {
            for (String band : bandsOf(speaker)) {
                for (String temper : tempersOf(speaker)) {
                    for (String situation : SeaLines.SITUATIONS) {
                        boolean social = java.util.List.of("brag", "joke", "advice", "rumours", "compliment", "drink").contains(situation);
                        boolean needed = !(situation.equals("kind") && !speaker.equals("civilian")) && !(situation.startsWith("topic")
                            && speaker.equals("pirate") && band.startsWith("m") && !band.equals("m4") && !band.equals("m5"))
                            && !(social && speaker.equals("pirate") && band.startsWith("m"))
                            && !(situation.equals("invite") && (speaker.equals("civilian") || band.equals("n") || speaker.equals("pirate")
                            && band.startsWith("m")));
                        java.util.List<String> found = lines.find(speaker, situation, band, temper);
                        Check.that(!needed || !found.isEmpty(), speaker + " " + temper + " has a " + situation + " for " + band);
                        Check.that(!situation.equals("greet") || found.size() >= 3, speaker + " " + temper + " greets " + band + " three ways or more");
                        // 4.3.3: the page of other things: every one answered two ways at least, whoever asks
                        Check.that(!needed || !social || found.size() + lines.find(speaker, situation, "*", temper).size() >= 2,
                            speaker + " " + temper + " answers " + situation + " to " + band + " two ways at least");
                        // every title of the band, filled
                        for (long renown : renownsOf(band)) {
                            Standing st = new Standing(band.startsWith("p") ? Faction.PIRATE : band.startsWith("m") ? Faction.MARINE : Faction.UNSET,
                                renown);
                            Check.that(st.band().equals(band), "renown " + renown + " is " + band);
                            for (String text : found) {
                                String filled = SeaLines.fill(text, st, "Ann");
                                Check.that(!filled.contains("{") && !filled.contains("}"), "every placeholder filled: " + filled);
                                sentences.add(filled);
                            }
                        }
                    }
                }
            }
        }
        // Every fighter's temper has every fighter's shout, every townsperson's theirs, at least two ways each, whoever is near (band "n"
        // stands for anyone: the shouts are written for every band)
        for (String speaker : new String[] {"pirate", "marine", "civilian"}) {
            String[] events = speaker.equals("civilian") ? SeaLines.TOWN_EVENTS : SeaLines.FIGHTER_EVENTS;
            for (String temper : tempersOf(speaker)) {
                for (String event : events) {
                    Check.that(lines.find(speaker, event, "n", temper).size() >= 2, speaker + " " + temper + " shouts " + event + " two ways or more");
                    Check.that(lines.find(speaker, event, "p5", temper).equals(lines.find(speaker, event, "n", temper)),
                        speaker + " " + event + ": the same whoever is near");
                }
            }
        }
        for (String temper : tempersOf("marine")) {
            for (String event : SeaLines.LANDING_EVENTS) {
                Check.that(lines.find("marine", event, "n", temper).size() >= 2, "a " + temper + " leader calls " + event + " two ways or more");
            }
        }
        // 4.7.7: the children speak up too: every child's temper reacts to every band and chatters, two ways or more
        for (String temper : tempersOf("child")) {
            for (String band : bandsOf("child")) {
                Check.that(lines.find("child", "react", band, temper).size() >= 2, "a " + temper + " child reacts to " + band + " two ways or more");
            }
            for (String word : new String[] {"idle", "rain", "storm", "night", "haki", "bounty", "playerfell", "playerwon", "seakingslain", "morning", "evening",
                "wounded"}) {
                Check.that(lines.find("child", word, "n", temper).size() >= 2, "a " + temper + " child says " + word + " two ways or more");
            }
        }
        // the word said unprompted: the storm first, then the rain, the night, else its own
        Check.that(SeaLines.idleWord(true, true, true, 0.6).equals("storm")
            && SeaLines.idleWord(false, true, true, 0.55).equals("rain") && SeaLines.idleWord(false, false, true, 0.4).equals("night")
            && SeaLines.idleWord(false, false, true, 0.9).equals("idle") && SeaLines.idleWord(false, false, false, 0.0).equals("idle"),
            "the idle word by the world: storm, rain, night, else its own");
        // 4.7.2: a famous player is reacted to by who they are: the King of the Pirates, the Fleet Admiral, an Admiral (pirates in terror)
        Check.that(!lines.find("civilian", "react", "p5", "timid").isEmpty() && !lines.find("marine", "react", "m5", "stern").isEmpty()
            && !lines.find("pirate", "react", "m4", "rowdy").isEmpty(), "reactions to the greatest names");
        Check.that(sentences.size() >= 2000, "thousands of things said (" + sentences.size() + " distinct)");
        Check.that(lines.lines().size() >= 1000, "a thousand hand-written lines and more (" + lines.lines().size() + ")");
        // The page of other things, from the first page, its answers, its way back
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            if (temper.speaker == SeaTalk.Speaker.CHILD) {
                continue;
            }
            for (Standing st : new Standing[] {new Standing(Faction.PIRATE, 0), new Standing(Faction.PIRATE, 3_000_000_000L),
                new Standing(Faction.MARINE, 30_000_000L), new Standing(Faction.MARINE, 5_000_000_000L), Standing.NONE}) {
                if (temper.speaker == SeaTalk.Speaker.PIRATE && st.side() == Faction.MARINE
                    || temper.speaker == SeaTalk.Speaker.MARINE && st.side() == Faction.PIRATE) {
                    continue; // the other side's fighters do not talk
                }
                SeaTalk.Context c = stood(temper.speaker, temper, st, 25, 9);
                Check.that(SeaTalk.open(c).choices().contains(SeaTalk.Choice.MORE), temper + ": something else to talk about");
                Check.that(SeaTalk.answer(c, SeaTalk.Choice.MORE).effect() == SeaTalk.Effect.SOCIAL, "it opens the page of other things");
                SeaTalk.Page social = SeaTalk.social(c);
                Check.that(social.choices().containsAll(List.of(SeaTalk.Choice.SOCIAL)) && social.choices().contains(SeaTalk.Choice.BACK)
                    && social.choices().contains(SeaTalk.Choice.LEAVE) && social.choices().size() <= 11, "its page: six things, what suits who it is, back, leave");
                Check.that(!SeaTalk.open(c).choices().contains(SeaTalk.Choice.INSULT) && social.choices().contains(SeaTalk.Choice.INSULT),
                    "cruelty is not among the first things there are to say");
                Check.that(SeaTalk.open(c).choices().contains(SeaTalk.Choice.TALK) && SeaTalk.answer(c, SeaTalk.Choice.TALK).effect() == SeaTalk.Effect.TALK,
                    temper + ": a conversation comes first");
                java.util.Set<String> said = new java.util.HashSet<>();
                for (SeaTalk.Choice choice : SeaTalk.Choice.SOCIAL) {
                    for (int seed = 0; seed < 12; seed++) {
                        SeaTalk.Reply r = SeaTalk.answer(stood(temper.speaker, temper, st, 25, seed), choice);
                        line(r.line(), temper + " " + choice);
                        Check.that(r.effect() == SeaTalk.Effect.NONE && r.regard() == SeaTalk.socialRegard(choice), "it answers, the page stays");
                        said.add(r.line());
                    }
                }
                Check.that(said.size() >= 12, temper + " to " + st.band() + ": many different answers (" + said.size() + ")");
            }
        }
        Check.that(SeaTalk.socialRegard(SeaTalk.Choice.JOKE) > 0 && SeaTalk.socialRegard(SeaTalk.Choice.DRINK) > 0
            && SeaTalk.socialRegard(SeaTalk.Choice.BRAG) == 0, "a joke, a compliment, a drink warm it (once a day)");
        // 4.2.8: a sea king about: every speaker, every temper, whoever the player is, afraid
        for (SeaTalk.Temper temper : SeaTalk.Temper.values()) {
            for (Standing st : new Standing[] {Standing.NONE, new Standing(Faction.PIRATE, 3_000_000_000L), new Standing(Faction.MARINE, 5_000_000_000L)}) {
                SeaTalk.Context c = stood(temper.speaker, temper, st, 0, 5);
                String scared = SeaTalk.seaKing(c);
                Check.that(scared != null && lines.find(temper.speaker == SeaTalk.Speaker.CHILD ? "child" : temper.speaker.name().toLowerCase(Locale.ROOT),
                    "seaking", st.band(), temper.name()).size() >= 2, temper + ": afraid of a sea king, more than one way");
            }
        }
        // the bands and titles
        Check.that(new Standing(Faction.PIRATE, 0).band().equals("p0") && new Standing(Faction.PIRATE, 150_000_000L).band().equals("p2")
            && new Standing(Faction.PIRATE, 150_000_000L).title().equals("Super-Nova"), "a pirate's band and title by bounty");
        Check.that(new Standing(Faction.PIRATE, PieceRules.top(Faction.PIRATE)).band().equals("p5"), "the King's band");
        Check.that(new Standing(Faction.MARINE, 2_500_000_000L).admiral() && !new Standing(Faction.MARINE, 2_499_999_999L).admiral()
            && new Standing(Faction.MARINE, 5_000_000_000L).admiral() && !new Standing(Faction.PIRATE, 9_000_000_000L).admiral(),
            "an Admiral from 2.5 billion honor");
        Check.that(Standing.NONE.band().equals("n") && new Standing(Faction.MARINE, 5_000_000_000L).band().equals("m5"),
            "the drifter's and the Fleet Admiral's");
        // a pirate before an Admiral: it talks (begs), terror on every page, it runs when told to
        for (SeaTalk.Temper temper : new SeaTalk.Temper[] {SeaTalk.Temper.ROWDY, SeaTalk.Temper.CUNNING, SeaTalk.Temper.LOYAL}) {
            for (long merit : new long[] {2_500_000_000L, 5_000_000_000L}) {
                for (int seed = 0; seed < 9; seed++) {
                    Standing admiral = new Standing(Faction.MARINE, merit);
                    SeaTalk.Context c = stood(SeaTalk.Speaker.PIRATE, temper, admiral, seed * 7 - 20, seed);
                    Check.that(c.terrified() && SeaTalk.talks(c), "a pirate talks to an Admiral: it begs");
                    Check.that(!SeaTalk.talks(stood(SeaTalk.Speaker.PIRATE, temper, new Standing(Faction.MARINE, 2_000_000_000L), 0, seed)),
                        "a Vice Admiral it still fights");
                    SeaTalk.Page page = SeaTalk.open(c);
                    Check.that(lines.find("pirate", "greet", admiral.band(), temper.name()).stream()
                        .anyMatch(t -> SeaLines.fill(t, admiral, c.given()).equals(page.line())), "terrified: " + page.line());
                    Check.that(page.choices().equals(List.of(SeaTalk.Choice.WHO, SeaTalk.Choice.CHAT, SeaTalk.Choice.NEWS, SeaTalk.Choice.INSULT,
                        SeaTalk.Choice.LEAVE)), "terrified: no crew, no romance, it answers and it runs");
                    Check.that(SeaTalk.answer(c, SeaTalk.Choice.INSULT).effect() == SeaTalk.Effect.FLEE, "told off, it runs for its life");
                    String news = SeaTalk.answer(c, SeaTalk.Choice.NEWS).line();
                    Check.that(lines.find("pirate", "news", admiral.band(), temper.name()).stream()
                        .anyMatch(t -> SeaLines.fill(t, admiral, c.given()).equals(news)), "terrified: it spills its crew's secrets");
                }
            }
        }
        // the great are let off: a Yonko told off by a pirate of their own side is never fought; a small name may be
        for (int seed = 0; seed < 30; seed++) {
            for (SeaTalk.Temper temper : new SeaTalk.Temper[] {SeaTalk.Temper.ROWDY, SeaTalk.Temper.CUNNING, SeaTalk.Temper.LOYAL}) {
                SeaTalk.Context yonko = stood(SeaTalk.Speaker.PIRATE, temper, new Standing(Faction.PIRATE, 3_500_000_000L), -30, seed);
                Check.that(SeaTalk.answer(yonko, SeaTalk.Choice.INSULT).effect() == SeaTalk.Effect.CLOSE, "nobody draws on a Yonko");
            }
            SeaTalk.Context admiralToMarine = stood(SeaTalk.Speaker.MARINE, SeaTalk.Temper.STERN, new Standing(Faction.MARINE, 2_500_000_000L), -30, seed);
            Check.that(SeaTalk.answer(admiralToMarine, SeaTalk.Choice.INSULT).effect() == SeaTalk.Effect.CLOSE, "a Marine never fights an Admiral");
            SeaTalk.Context king = stood(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.GRUFF, new Standing(Faction.PIRATE, PieceRules.top(Faction.PIRATE)),
                0, seed);
            Check.that(SeaTalk.answer(king, SeaTalk.Choice.INSULT).effect() == SeaTalk.Effect.FLEE, "even the gruff run from the King");
        }
        // famous names find a crew sooner: a Yonko at a stranger's trust, a nobody only a friend's
        SeaTalk.Context yonko = stood(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.LOYAL, new Standing(Faction.PIRATE, 3_000_000_000L), 0, 3);
        Check.that(SeaTalk.open(yonko).choices().contains(SeaTalk.Choice.INVITE)
            && SeaTalk.answer(yonko, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.ALLY, "a Yonko's invitation is never refused");
        SeaTalk.Context nobody = stood(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.LOYAL, new Standing(Faction.PIRATE, 0), 15, 3);
        Check.that(SeaTalk.answer(nobody, SeaTalk.Choice.INVITE).effect() != SeaTalk.Effect.ALLY, "a nobody earns their crew");
        SeaTalk.Context supernova = stood(SeaTalk.Speaker.PIRATE, SeaTalk.Temper.LOYAL, new Standing(Faction.PIRATE, 120_000_000L), 25, 3);
        Check.that(SeaTalk.answer(supernova, SeaTalk.Choice.INVITE).effect() == SeaTalk.Effect.ALLY, "a Supernova at a friendly trust");
        // a stranger always greets who they are (from the lines of their band)
        for (String band : new String[] {"p0", "p3", "p5", "n"}) {
            Standing st = new Standing(band.equals("n") ? Faction.UNSET : Faction.PIRATE, renownsOf(band)[0]);
            for (int seed = 0; seed < 12; seed++) {
                SeaTalk.Context c = stood(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.of(SeaTalk.Speaker.CIVILIAN, seed), st, 0, seed);
                String greet = SeaTalk.open(c).line();
                Check.that(lines.find("civilian", "greet", band, c.temper().name()).stream()
                    .anyMatch(t -> SeaLines.fill(t, st, c.given()).equals(greet)), "a stranger greets a " + band + " as one: " + greet);
            }
        }
    }

    /** Renown in each band (every title it holds). */
    static long[] renownsOf(String band) {
        return switch (band) {
            // Every title of the tables in its band
            case "p0" -> new long[] {0L, 1_000_000L, 10_000_000L, 15_000_000L};
            case "p1" -> new long[] {20_000_000L, 45_000_000L, 80_000_000L};
            case "p2" -> new long[] {100_000_000L, 300_000_000L, 600_000_000L};
            case "p3" -> new long[] {750_000_000L, 1_200_000_000L, 2_000_000_000L};
            case "p4" -> new long[] {2_500_000_000L, 3_200_000_000L, 4_000_000_000L};
            case "p5" -> new long[] {5_000_000_000L, 5_564_800_000L, 7_000_000_000L};
            case "m0" -> new long[] {0L, 1_000_000L, 10_000_000L, 15_000_000L};
            case "m1" -> new long[] {20_000_000L, 45_000_000L, 80_000_000L};
            case "m2" -> new long[] {100_000_000L, 300_000_000L, 600_000_000L};
            case "m3" -> new long[] {750_000_000L, 1_200_000_000L, 2_000_000_000L};
            case "m4" -> new long[] {2_500_000_000L, 3_200_000_000L, 4_000_000_000L};
            case "m5" -> new long[] {5_000_000_000L, 6_000_000_000L, 7_000_000_000L};
            default -> new long[] {0L};
        };
    }
}
