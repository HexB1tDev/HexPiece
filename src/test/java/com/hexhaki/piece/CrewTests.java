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

import com.hexhaki.piece.crew.CrewRules;
import com.hexhaki.piece.crew.CrewRules.Act;
import com.hexhaki.piece.crew.CrewRules.Role;
import com.hexhaki.piece.server.CrewStore;
import com.hexhaki.piece.ui.CrewView;
import com.hexhaki.piece.ui.LogbookView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.UUID;

/** 5.5.5: the crews: their rules (crew/CrewRules), the world's store (server/CrewStore), the log's Crew page (ui/CrewView) and the wiring. */
public final class CrewTests {
    private CrewTests() {
    }

    /** The store as the tests use it: its "save me" a no-op (the game's SavedData marks the world's file). */
    static final class Store extends CrewStore {
        int dirty;

        @Override
        public void m_77762_() {
            this.dirty++;
        }
    }

    public static void main(String[] args) throws Exception {
        rules();
        aboard();
        names();
        store();
        invites();
        page();
        typing();
        clicks();
        wiring();
        Check.done("CrewTests");
    }

    /** Who may do what: the captain everything, an officer invites, refits and puts out deckhands, a deckhand nothing. */
    static void rules() {
        for (Act act : Act.values()) {
            Check.that(!CrewRules.may(null, act, Role.HAND), "no crew: " + act + " refused");
            Check.that(!CrewRules.may(Role.HAND, act, Role.HAND), "a deckhand may not " + act);
        }
        for (Act act : new Act[] {Act.RENAME, Act.DISBAND, Act.INVITE, Act.BANNER, Act.REFIT}) {
            Check.that(CrewRules.may(Role.CAPTAIN, act, null), "the captain may " + act);
        }
        Check.that(CrewRules.may(Role.CAPTAIN, Act.PROMOTE, Role.HAND) && !CrewRules.may(Role.CAPTAIN, Act.PROMOTE, Role.OFFICER),
            "the captain promotes a deckhand, not an officer");
        Check.that(CrewRules.may(Role.CAPTAIN, Act.DEMOTE, Role.OFFICER) && !CrewRules.may(Role.CAPTAIN, Act.DEMOTE, Role.HAND),
            "the captain demotes an officer, not a deckhand");
        Check.that(CrewRules.may(Role.CAPTAIN, Act.CAPTAINCY, Role.OFFICER) && CrewRules.may(Role.CAPTAIN, Act.CAPTAINCY, Role.HAND)
            && !CrewRules.may(Role.CAPTAIN, Act.CAPTAINCY, Role.CAPTAIN), "the captaincy goes to an officer or a deckhand");
        Check.that(CrewRules.may(Role.CAPTAIN, Act.KICK, Role.OFFICER) && CrewRules.may(Role.CAPTAIN, Act.KICK, Role.HAND)
            && !CrewRules.may(Role.CAPTAIN, Act.KICK, Role.CAPTAIN), "the captain puts out anyone but the captain");
        for (Act act : new Act[] {Act.INVITE, Act.REFIT}) {
            Check.that(CrewRules.may(Role.OFFICER, act, null), "an officer may " + act);
        }
        // 7.1.8: the banner is the captain's alone to choose; a ship of no crew flies her owner's own
        Check.that(CrewRules.bannerRefused("Straw Hats", Role.CAPTAIN) == null && CrewRules.bannerRefused("Straw Hats", Role.OFFICER) != null
            && CrewRules.bannerRefused("Straw Hats", Role.HAND) != null && CrewRules.bannerRefused("Straw Hats", null) != null
            && CrewRules.bannerRefused("", null) == null, "the crew's banner: its captain chooses it, nobody else");
        for (Act act : new Act[] {Act.RENAME, Act.DISBAND, Act.BANNER, Act.PROMOTE, Act.DEMOTE, Act.CAPTAINCY}) {
            Check.that(!CrewRules.may(Role.OFFICER, act, Role.HAND), "an officer may not " + act);
        }
        Check.that(CrewRules.may(Role.OFFICER, Act.KICK, Role.HAND) && !CrewRules.may(Role.OFFICER, Act.KICK, Role.OFFICER)
            && !CrewRules.may(Role.OFFICER, Act.KICK, Role.CAPTAIN), "an officer puts out deckhands only");
        Check.that(CrewRules.sideProblem(Faction.UNSET) != null && CrewRules.sideProblem(Faction.PIRATE) == null
            && CrewRules.sideProblem(Faction.MARINE) == null, "a pirate or a Marine founds a crew; no side, none");
        Check.that(CrewRules.joinProblem(Faction.PIRATE, Faction.PIRATE) == null && CrewRules.joinProblem(Faction.MARINE, Faction.MARINE) == null,
            "one side joins its own side's crew");
        Check.that(CrewRules.joinProblem(Faction.PIRATE, Faction.MARINE) != null && CrewRules.joinProblem(Faction.MARINE, Faction.PIRATE) != null
            && CrewRules.joinProblem(Faction.PIRATE, Faction.UNSET) != null, "never across the sides, never with no side");
        LinkedHashMap<UUID, Role> members = new LinkedHashMap<>();
        UUID hand = UUID.randomUUID();
        UUID officer = UUID.randomUUID();
        members.put(hand, Role.HAND);
        Check.that(hand.equals(CrewRules.successor(members)), "a deckhand succeeds when there is no officer");
        members.put(officer, Role.OFFICER);
        Check.that(officer.equals(CrewRules.successor(members)), "an officer succeeds before a deckhand");
        Check.that(CrewRules.successor(new LinkedHashMap<>()) == null, "no one left: no successor");
        for (Role r : Role.values()) {
            Check.that(Role.byName(r.name()) == r && Role.byOrdinal(r.ordinal()) == r, r + " saved and read again");
        }
        Check.that(Role.byName("BOSUN") == Role.HAND && Role.byOrdinal(9) == Role.HAND, "an unknown place reads as a deckhand");
    }

    /**
     * 6.0.9: aboard a player's ship. Her owner does everything; on a crew captain's ship (the crew's official ship) every member does
     * everything her owner does; on a member's own ship the crew sails, mans the guns and sleeps, and only the captain and officers
     * build beside her owner; anyone outside the crew does nothing of it.
     */
    static void aboard() {
        CrewRules.Right[] all = CrewRules.Right.values();
        Check.that(all.length == 4, "four rights aboard: build, helm, guns, sleep");
        for (CrewRules.Right r : all) {
            Check.that(CrewRules.aboard(true, null, null, r), "her owner may " + r + " (in no crew)");
            for (Role owners : Role.values()) {
                Check.that(CrewRules.aboard(true, owners, owners, r), "her owner may " + r + " as " + owners);
            }
            Check.that(!CrewRules.aboard(false, null, null, r), "an outsider may not " + r);
            Check.that(!CrewRules.aboard(false, null, Role.CAPTAIN, r), "an outsider may not " + r + " on a captain's ship");
            for (Role mine : Role.values()) {
                Check.that(CrewRules.aboard(false, mine, Role.CAPTAIN, r), "on the crew's official ship a " + mine + " may " + r);
            }
            if (r != CrewRules.Right.BUILD) {
                for (Role mine : Role.values()) {
                    for (Role owners : new Role[] {Role.OFFICER, Role.HAND}) {
                        Check.that(CrewRules.aboard(false, mine, owners, r), "on a " + owners + "'s own ship a " + mine + " may " + r);
                    }
                }
            }
        }
        for (Role owners : new Role[] {Role.OFFICER, Role.HAND}) {
            Check.that(CrewRules.aboard(false, Role.CAPTAIN, owners, CrewRules.Right.BUILD),
                "the captain builds on a " + owners + "'s ship");
            Check.that(!CrewRules.aboard(false, Role.HAND, owners, CrewRules.Right.BUILD),
                "a deckhand builds on no " + owners + "'s own ship");
        }
        Check.that(CrewRules.aboard(false, Role.OFFICER, Role.HAND, CrewRules.Right.BUILD), "an officer builds on a deckhand's ship");
        Check.that(CrewRules.official(Role.CAPTAIN) && !CrewRules.official(Role.OFFICER) && !CrewRules.official(Role.HAND)
            && !CrewRules.official(null), "the captain's ship alone is the crew's official ship");
        java.util.Set<String> said = new java.util.HashSet<>();
        for (CrewRules.Right r : all) {
            String why = CrewRules.refusal(r, false);
            Check.that(why != null && !why.isBlank() && said.add(why), r + ": its own refusal");
            Check.that(!why.endsWith("."), r + ": said as the mod's other refusals are, no full stop");
        }
        Check.that(CrewRules.refusal(CrewRules.Right.BUILD, true).contains("captain"), "a crewmate is told who builds on a member's ship");
    }

    /** A crew's name: cleaned, at least three letters, unique (any case). */
    static void names() {
        Check.that(CrewRules.cleanName("  Straw   Hat  Pirates ").equals("Straw Hat Pirates"), "spaces folded and trimmed");
        Check.that(CrewRules.cleanName("§cRed§r Tide").equals("Red Tide"), "formatting codes taken out");
        Check.that(CrewRules.cleanName("Red\u0007​Tide").equals("RedTide"), "control and invisible characters taken out");
        Check.that(CrewRules.cleanName("x".repeat(60)).length() == CrewRules.NAME_MAX, "at most " + CrewRules.NAME_MAX + " long");
        Check.that(CrewRules.cleanName(null).isEmpty(), "no name is an empty one");
        Check.that(CrewRules.nameProblem("ab", List.of()) != null, "too short");
        Check.that(CrewRules.nameProblem("- -", List.of()) != null, "no letters");
        Check.that(CrewRules.nameProblem("Red Tide", List.of("red tide")) != null, "taken, whatever the case");
        Check.that(CrewRules.nameProblem("Red Tide", List.of("Blue Tide")) == null, "free");
        Check.that(!CrewRules.typable('§') && !CrewRules.typable('\n') && CrewRules.typable('a') && CrewRules.typable(' '),
            "the section sign and controls are never typed");
    }

    /** Founding, joining, places, leaving (a captain's place handed on), disbanding; one crew a player. */
    static void store() {
        Store s = new Store();
        UUID cap = UUID.randomUUID();
        UUID a = UUID.randomUUID();
        UUID b = UUID.randomUUID();
        UUID stranger = UUID.randomUUID();
        CrewStore.Crew c = s.found("Red Tide", Faction.PIRATE, cap, "Morgan");
        Check.that(s.of(cap) == c && c.captain().equals(cap) && c.side == Faction.PIRATE, "the founder captains it");
        Check.that(s.dirty > 0, "a change marks the world's file");
        s.join(c, a, "Sable");
        s.join(c, b, "Pike");
        Check.that(c.members.size() == 3 && c.role(a) == Role.HAND, "joined as deckhands");
        Check.that(s.mates(cap, a) && s.mates(a, b) && !s.mates(a, a) && !s.mates(a, stranger) && !s.mates(null, a), "mates within one crew only");
        s.place(c, a, Role.OFFICER);
        Check.that(c.role(a) == Role.OFFICER, "promoted");
        s.place(c, b, Role.CAPTAIN);
        Check.that(c.role(b) == Role.CAPTAIN && c.role(cap) == Role.OFFICER && c.captain().equals(b), "the captaincy handed over: one captain");
        int captains = 0;
        for (Role r : c.members.values()) {
            captains += r == Role.CAPTAIN ? 1 : 0;
        }
        Check.that(captains == 1, "exactly one captain");
        s.leave(c, b);
        Check.that(s.of(b) == null && c.captain() != null && !c.captain().equals(b), "the captain left: the first officer takes over");
        Check.that(c.captain().equals(cap), "the earliest officer succeeds");
        Check.that(s.names(null).contains("Red Tide") && !s.names(c).contains("Red Tide"), "names: every crew's, or but one's");
        CrewStore.Crew other = s.found("Gulls", Faction.MARINE, stranger, "Wren");
        Check.that(s.byId(other.id) == other && s.of(stranger) == other, "a second crew");
        s.leave(other, stranger);
        Check.that(s.byId(other.id) == null && s.of(stranger) == null, "the last one out: the crew is gone");
        s.disband(c);
        Check.that(s.byId(c.id) == null && s.of(cap) == null && s.of(a) == null, "disbanded: no one in it");
    }

    /** Invitations last two minutes, at most a few at once, and go with a crew that is gone. */
    static void invites() {
        Store s = new Store();
        UUID cap = UUID.randomUUID();
        UUID who = UUID.randomUUID();
        CrewStore.Crew c = s.found("Red Tide", Faction.PIRATE, cap, "Morgan");
        s.invite(who, c, "Morgan", 100 + CrewRules.INVITE_TICKS);
        Check.that(s.invited(who, c, 100) && s.invitation(who, c.id, 100) != null, "invited");
        Check.that(!s.invited(who, c, 100 + CrewRules.INVITE_TICKS), "lapsed after two minutes");
        Check.that(s.invites(who, 100 + CrewRules.INVITE_TICKS).isEmpty(), "a lapsed one is dropped");
        List<CrewStore.Crew> crews = new ArrayList<>();
        for (int i = 0; i < CrewRules.INVITES_MAX + 3; i++) {
            CrewStore.Crew k = s.found("Crew " + i, Faction.PIRATE, UUID.randomUUID(), "C" + i);
            crews.add(k);
            s.invite(who, k, "C" + i, 10_000);
        }
        List<CrewStore.Invite> held = s.invites(who, 0);
        Check.that(held.size() == CrewRules.INVITES_MAX, "at most " + CrewRules.INVITES_MAX + " invitations held");
        Check.that(held.get(held.size() - 1).crew().equals(crews.get(crews.size() - 1).id), "the newest kept, the oldest gone");
        CrewStore.Crew last = crews.get(crews.size() - 1);
        s.disband(last);
        Check.that(s.invitation(who, last.id, 0) == null, "a disbanded crew's invitation goes with it");
        s.drop(who, crews.get(crews.size() - 2).id);
        Check.that(s.invitation(who, crews.get(crews.size() - 2).id, 0) == null, "declined");
        s.join(crews.get(crews.size() - 3), who, "Who");
        Check.that(s.invites(who, 0).isEmpty(), "joining a crew drops every other invitation");
    }

    /** The page: its rows, its buttons and what may be pressed, for each place. */
    static void page() {
        CrewView.Data captain = CrewView.sample(0, true);
        CrewView.Data officer = CrewView.sample(1, true);
        CrewView.Data hand = CrewView.sample(2, true);
        CrewView.Data free = CrewView.sample(0, false);
        Check.that(captain.in() && !free.in() && captain.role() == Role.CAPTAIN && hand.role() == Role.HAND, "in a crew, or not");
        List<CrewView.Row> rows = CrewView.rows(captain);
        long members = rows.stream().filter(r -> r.kind() == 1).count();
        long candidates = rows.stream().filter(r -> r.kind() == 3).count();
        Check.that(members == captain.members().size() && candidates == captain.candidates().size(), "every member and candidate listed");
        Check.that(CrewView.rows(hand).stream().noneMatch(r -> r.kind() == 2 || r.kind() == 3), "a deckhand has no invite list");
        Check.that(CrewView.buttons(captain).size() == 2 && CrewView.buttons(hand).size() == 1 && CrewView.buttons(free).isEmpty(),
            "Disband for the captain, Leave crew for all in one, nothing out of one");
        LogbookView.State s = new LogbookView.State(LogbookView.CREW);
        s.crewPick = "m:o2";
        List<String> captainActs = ids(captain, s);
        Check.that(captainActs.contains("crew:demote:o2") && captainActs.contains("crew:captaincy:o2") && captainActs.contains("crew:kick:o2")
            && !captainActs.contains("crew:promote:o2"), "the captain on an officer: demote, captaincy, put out");
        s.crewPick = "m:h1";
        List<String> officerActs = ids(officer, s);
        Check.that(officerActs.equals(List.of("crew:kick:h1")), "an officer on a deckhand: put out only");
        s.crewPick = "m:o2";
        Check.that(ids(officer, s).isEmpty(), "an officer on an officer: nothing");
        s.crewPick = "m:h1";
        Check.that(ids(hand, s).isEmpty(), "a deckhand: nothing");
        s.crewPick = "m:me";
        Check.that(ids(captain, s).isEmpty(), "on oneself: nothing (Leave crew is below)");
        s.crewPick = "c:p1";
        Check.that(ids(captain, s).equals(List.of("crew:invite:p1")), "a free player: invite");
        s.crewPick = "c:p2";
        Check.that(ids(captain, s).isEmpty(), "invited already: nothing more");
        for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1]);
            Check.that(CrewView.maxScroll(l, rows) >= 0 && CrewView.maxScroll(l, rows) <= rows.size(), "scrolls within its rows at " + size[0]);
        }
    }

    static List<String> ids(CrewView.Data d, LogbookView.State s) {
        List<String> out = new ArrayList<>();
        for (String[] a : CrewView.actions(d, s)) {
            out.add(a[0]);
        }
        return out;
    }

    /** Typing a name: out of a crew always, a captain renaming; Enter founds or renames; Escape stops a rename. */
    static void typing() {
        CrewView.Data free = CrewView.sample(0, false);
        LogbookView.State s = new LogbookView.State(LogbookView.CREW);
        for (char ch : " Straw  Hat§".toCharArray()) {
            CrewView.typed(free, s, ch);
        }
        Check.that(s.typed.equals("Straw Hat"), "a leading space, a double space and the section sign never typed: " + s.typed);
        for (int i = 0; i < 40; i++) {
            CrewView.typed(free, s, 'x');
        }
        Check.that(s.typed.length() == CrewRules.NAME_MAX, "typing stops at " + CrewRules.NAME_MAX);
        CrewView.key(free, s, 259);
        Check.that(s.keyTaken && s.typed.length() == CrewRules.NAME_MAX - 1, "backspace rubs one out");
        s.typed = "St";
        Check.that(CrewView.key(free, s, 257) == null && s.typed.equals("St"), "too short: Enter sends nothing");
        s.typed = "Straw Hat";
        CrewView.Send send = CrewView.key(free, s, 257);
        Check.that(send != null && send.op() == CrewRules.Op.FOUND && send.text().equals("Straw Hat") && s.typed.isEmpty(), "Enter founds");
        CrewView.Data noSide = free.withSide(Faction.UNSET.ordinal());
        Check.that(!CrewView.typing(noSide, s) && !CrewView.typed(noSide, s, 'a'), "no side: nothing to type");
        CrewView.Data captain = CrewView.sample(0, true);
        CrewView.Data hand = CrewView.sample(2, true);
        Check.that(!CrewView.typing(captain, s), "in a crew, typing only while renaming");
        CrewView.click(captain, s, "crew:rename");
        Check.that(s.renaming && s.typed.equals(captain.name()) && CrewView.typing(captain, s), "Rename: the name to edit");
        CrewView.key(captain, s, 256);
        Check.that(!s.renaming && s.keyTaken, "Escape stops a rename");
        CrewView.click(captain, s, "crew:rename");
        s.typed = "Red Tide Raiders";
        send = CrewView.key(captain, s, 257);
        Check.that(send != null && send.op() == CrewRules.Op.RENAME && send.text().equals("Red Tide Raiders") && !s.renaming, "Enter renames");
        CrewView.click(captain, s, "crew:rename");
        Check.that(CrewView.key(captain, s, 257) == null, "the same name: nothing sent");
        s.renaming = true;
        Check.that(!CrewView.typing(hand, s), "a deckhand never renames");
    }

    /** The presses: "Sure?" first for what cannot be undone, each press sent with its text. */
    static void clicks() {
        CrewView.Data captain = CrewView.sample(0, true);
        LogbookView.State s = new LogbookView.State(LogbookView.CREW);
        s.time = 10.0;
        Check.that(CrewView.click(captain, s, "crew:kick:h1") == null && "crew:kick:h1".equals(s.armed), "Put out asks Sure? first");
        s.time = 11.0;
        CrewView.Send send = CrewView.click(captain, s, "crew:kick:h1");
        Check.that(send != null && send.op() == CrewRules.Op.KICK && send.text().equals("h1"), "and is sent on the second press");
        s.time = 20.0;
        CrewView.click(captain, s, "crew:disband");
        s.time = 24.0;
        Check.that(CrewView.click(captain, s, "crew:disband") == null, "a Sure? lapses after " + 3 + " seconds (asked again)");
        s.time = 25.0;
        send = CrewView.click(captain, s, "crew:disband");
        Check.that(send != null && send.op() == CrewRules.Op.DISBAND, "Disband sent once sure");
        send = CrewView.click(captain, s, "crew:promote:h1");
        Check.that(send != null && send.op() == CrewRules.Op.PROMOTE && send.text().equals("h1"), "Make Officer sent at once");
        send = CrewView.click(captain, s, "crew:invite:p1");
        Check.that(send != null && send.op() == CrewRules.Op.INVITE && send.text().equals("p1"), "Invite sent at once");
        send = CrewView.click(CrewView.sample(0, false), s, "crew:join:c1");
        Check.that(send != null && send.op() == CrewRules.Op.ACCEPT && send.text().equals("c1"), "Join sent with the crew's id");
        send = CrewView.click(CrewView.sample(0, false), s, "crew:decline:c2");
        Check.that(send != null && send.op() == CrewRules.Op.DECLINE && send.text().equals("c2"), "No sent with the crew's id");
        Check.that(CrewView.click(captain, s, "crew:pick:m:o2") == null && s.crewPick.equals("m:o2"), "a line picked, nothing sent");
        LogbookView.Layout l = LogbookView.Layout.of(640, 360);
        CrewView.Data free = CrewView.sample(0, false);
        Check.that(CrewView.standing(free, 0.0).size() == 2 && CrewView.standing(free, 21.0).size() == 1,
            "an invitation's time runs out on the page too");
        int[] join = CrewView.join(l, 0);
        Check.that("crew:join:c1".equals(CrewView.at(null, l, free, s, join[0] + 2, join[1] + 2, 0.0)), "Join is where it is drawn");
    }

    /** No /crew command (the owner: "/hp will now be the main and only command"); the crew reaches every system it promises. */
    static void wiring() throws Exception {
        Path src = Path.of("src/main/java/com/hexhaki/piece");
        try (var files = Files.walk(src)) {
            for (Path f : (Iterable<Path>) files.filter(p -> p.toString().endsWith(".java"))::iterator) {
                String text = Files.readString(f);
                Check.that(!text.contains("m_82127_(\"crew\")") && !text.contains("literal(\"crew\")"), f + ": no /crew command");
            }
        }
        String ship = Files.readString(src.resolve("fleet/FleetShip.java"));
        String server = Files.readString(src.resolve("server/CrewServer.java"));
        Check.that(ship.contains("CrewServer.spares(this, by)") && ship.contains("tag.m_128359_(\"crew\", this.crewName)"),
            "a crewmate's ball spares her; her crew's name rides in her outfit");
        Check.that(Files.readString(src.resolve("server/ShipyardServer.java")).contains("CrewServer.refusedAboard(player, ship, "
            + "com.hexhaki.piece.crew.CrewRules.Right.BUILD)"), "building on a ship (furniture, parts, look) by the crew's rule");
        Check.that(ship.contains("CrewServer.mayAboard(player, this,") && ship.contains("CrewRules.Right.HELM")
            && ship.contains("CrewRules.Right.GUNS"), "her helm and guns by the crew's rule");
        Check.that(Files.readString(src.resolve("fleet/FleetServer.java")).contains("CrewServer.mayAboard(p, ship, "
            + "com.hexhaki.piece.crew.CrewRules.Right.SLEEP)"), "her beds by the crew's rule");
        String strikes = Files.readString(src.resolve("server/ShipStrikes.java"));
        Check.that(strikes.contains("CrewServer.passes(ship, user.m_20148_())")
            && strikes.contains("!CrewServer.passes(ship, this.user.m_20148_())") && !strikes.contains("equals(ship.owner)"),
            "a move passes through her owner's and her crew's ships, as a wall to anyone else's");
        Check.that(Files.readString(src.resolve("fleet/FleetShot.java")).contains("CrewServer.passes(s, this.owner)"),
            "a ball passes through its gunner's ship and the gunner's crew's");
        Check.that(ship.contains("boolean held = this.held(level);")
            && ship.contains("if (!held) {\n            com.hexhaki.piece.server.Whirlpools.carry"),
            "her owner away and no player aboard: she lies at anchor, out of every whirlpool's reach");
        Check.that(!server.contains("mayWork"), "one rule for working aboard (CrewRules.aboard)");
        Check.that(Files.readString(src.resolve("server/ConquerorRelease.java")).contains("!CrewServer.mates(source, body)"),
            "the Conqueror's Haki passes crewmates by");
        Check.that(Files.readString(src.resolve("client/fleet/HullBar.java")).contains("ship.barName()"), "her crew over her hull bar");
        String net = Files.readString(src.resolve("network/PieceNetwork.java"));
        java.util.regex.Matcher protocol = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(net);
        Check.that(net.contains("registerMessage(62, S2CCrew.class") && net.contains("registerMessage(63, C2SCrew.class")
            && protocol.find() && Integer.parseInt(protocol.group(1)) >= 52, "the crew's messages on the channel, its protocol moved on");
        for (String op : new String[] {"FOUND", "RENAME", "INVITE", "ACCEPT", "DECLINE", "LEAVE", "KICK", "PROMOTE", "DEMOTE", "CAPTAINCY",
            "DISBAND", "REFRESH"}) {
            Check.that(server.contains("CrewRules.Op." + op), "the server answers " + op);
        }
        Check.that(LogbookView.TABS[LogbookView.CREW].equals("Crew"), "the log's Crew page");
    }
}
