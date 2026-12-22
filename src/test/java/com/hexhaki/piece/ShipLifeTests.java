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

import com.hexhaki.piece.family.ShipLife;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.ShipHomeProbe;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.npc.ShipLines;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Life aboard: the day of those who live on a player's ship, where it leads on every ship of the fleet, and what they say. */
public final class ShipLifeTests {
    private ShipLifeTests() {
    }

    public static void main(String[] args) throws Exception {
        day();
        noticed();
        decks();
        lines();
        talk();
        still();
        Check.done("ShipLifeTests");
    }

    static void day() {
        for (int seed = -5000; seed < 5000; seed += 37) {
            Check.that(!ShipLife.night(6000L, seed, false) && !ShipLife.night(6000L, seed, true), "up at noon");
            Check.that(ShipLife.night(18000L, seed, false) && ShipLife.night(18000L, seed, true), "in bed at midnight");
            Check.that(ShipLife.night(13000L, seed, true) && !ShipLife.night(13000L, seed, false), "the children first");
            Set<ShipLife.Doing> did = EnumSet.noneOf(ShipLife.Doing.class);
            for (long spell = 0; spell < 200; spell++) {
                ShipLife.Doing d = ShipLife.doing(new ShipLife.Sea(6000L, false, false), spell, seed, false, true, true);
                Check.that(d != ShipLife.Doing.BED && d != ShipLife.Doing.BELOW, "a day on deck: " + d);
                did.add(d);
                Check.that(ShipLife.doing(new ShipLife.Sea(6000L, false, false), spell, seed, false, true, false) != ShipLife.Doing.SEAT, "no seat, no sitting");
            }
            Check.that(did.size() == 4, "a day of many things: " + did);
            Check.that(ShipLife.doing(new ShipLife.Sea(18000L, false, false), 3, seed, false, true, true) == ShipLife.Doing.BED, "to bed");
            Check.that(ShipLife.doing(new ShipLife.Sea(18000L, false, true), 3, seed, false, true, true) == ShipLife.Doing.BELOW, "a fight wakes them");
            Check.that(ShipLife.doing(new ShipLife.Sea(6000L, true, false), 3, seed, true, true, true) == ShipLife.Doing.BELOW, "out of the storm");
        }
        Check.that(ShipLife.spared(50.0F, 20.0F) == 19.0F && ShipLife.spared(3.0F, 20.0F) == 3.0F && ShipLife.spared(5.0F, 0.5F) == 0.0F, "never the last blow");
    }

    static void noticed() {
        ShipLife.Watch rest = new ShipLife.Watch(false, false, true, false, false, true);
        ShipLife.Watch off = new ShipLife.Watch(true, false, true, false, false, true);
        ShipLife.Watch out = new ShipLife.Watch(true, false, false, false, false, true);
        ShipLife.Watch hit = new ShipLife.Watch(true, false, false, false, true, true);
        Check.that(ShipLife.noticed(null, rest) == null && ShipLife.noticed(rest, rest) == null, "nothing new, nothing said");
        Check.that(ShipLife.noticed(rest, off) == ShipLife.Word.DEPART && ShipLife.noticed(off, out) == ShipLife.Word.OPENSEA
            && ShipLife.noticed(out, off) == ShipLife.Word.LAND, "off, out of sight of land, land again");
        Check.that(ShipLife.noticed(out, hit) == ShipLife.Word.BATTLE && ShipLife.noticed(hit, out) == ShipLife.Word.WON, "a fight, and after");
    }

    /** On every ship, fitted: from her helm a walk to her beds, a seat, her rail and below, near enough to use them. */
    static void decks() throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType bare = DeckTests.load(id);
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            DeckNav nav = DeckNav.build(t);
            System.out.println(id + ": " + ShipHomeProbe.report(t, nav));
            String wrong = ShipHomeProbe.wrong(t, nav);
            Check.that(wrong == null, id + ": " + wrong);
        }
    }

    static void lines() throws IOException {
        ShipLines lines;
        try (var in = Files.newInputStream(Path.of("src/main/resources" + ShipLines.PATH))) {
            lines = ShipLines.read(in);
        }
        Set<String> words = new HashSet<>();
        for (ShipLife.Word w : ShipLife.Word.values()) {
            words.add(w.key());
        }
        Set<String> tempers = new HashSet<>();
        for (SeaTalk.Temper t : SeaTalk.Temper.values()) {
            tempers.add(t.name().toLowerCase(java.util.Locale.ROOT));
        }
        Set<String> seen = new HashSet<>();
        for (ShipLines.Line line : lines.lines()) {
            Check.that(List.of(ShipLines.WHO).contains(line.who()) && words.contains(line.word()) && tempers.containsAll(line.tempers()), "known: " + line);
            Check.that(seen.add(line.text()), "no line twice: " + line.text());
            Check.that(!line.text().replace("{player}", "").contains("{"), "nothing left unfilled: " + line.text());
        }
        for (String who : ShipLines.WHO) {
            for (ShipLife.Word w : ShipLife.Word.values()) {
                Check.that(!lines.find(who, w, "none").isEmpty(), who + " has a word for " + w + " in any temper");
            }
        }
        Check.that(lines.lines().size() >= 150, "many lines: " + lines.lines().size());
    }

    /** One standing still aboard keeps still: its head turned by one mind at a time, no walk against what holds it up, nobody in another's spot. */
    static void still() throws Exception {
        java.nio.file.Path src = java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet");
        String home = java.nio.file.Files.readString(src.resolve("DeckHome.java"));
        Check.that(home.contains("m_186069_()") && home.split("m_24946_\\(|m_24950_\\(", -1).length == 2, "the ship turns a head only through look(), when it looks at nothing");
        Check.that(home.contains("st.navStuck >= HELD_UP") && home.contains("taken(ship, mob, nav, this.goal)"), "held up, it gives up; a spot is one person's");
        Check.that(java.nio.file.Files.readString(src.resolve("FleetShip.java")).contains("navStuck"), "the walk counts what holds it up");
    }

    static void talk() {
        for (int home = 0; home < 3; home++) {
            SeaTalk.Context c = new SeaTalk.Context(SeaTalk.Speaker.CIVILIAN, SeaTalk.Temper.KIND, 0, true, "Mira", 7, SeaTalk.Trade.FARMER,
                Faction.PIRATE, 60, false, false, false, true, 0, false, false, true, SeaTalk.Family.NONE, Standing.NONE, home);
            List<SeaTalk.Choice> offered = SeaTalk.choices(c);
            Check.that(offered.contains(SeaTalk.Choice.ABOARD) == (home == 1) && offered.contains(SeaTalk.Choice.ASHORE) == (home == 2), "asked aboard, or ashore");
            Check.that(home != 2 || !offered.contains(SeaTalk.Choice.ROB) && !offered.contains(SeaTalk.Choice.INSULT), "no robbing one's own");
            Check.that(SeaTalk.answer(c, SeaTalk.Choice.ABOARD).effect() == (home == 1 ? SeaTalk.Effect.MOVE_IN : SeaTalk.Effect.NONE), "only when asked");
            Check.that(SeaTalk.answer(c, SeaTalk.Choice.ASHORE).effect() == (home == 2 ? SeaTalk.Effect.MOVE_OUT : SeaTalk.Effect.NONE), "only from aboard");
        }
    }
}
