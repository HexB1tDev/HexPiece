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

import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.PowerLines;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * A player's family (server/Kin): out of the reach of everything that player does; and what people make of a Devil Fruit's power
 * (npc/PowerLines, server/PowerTalk): everybody has something to say of every power, in their own voice, and answers with their body.
 */
public final class KinTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    static final String[][] TEMPERS = {{"civilian", "kind", "timid", "gruff", "chatty", "shrewd"}, {"pirate", "rowdy", "cunning", "loyal"},
        {"marine", "dutiful", "stern", "easy"}, {"kid", "cheerful", "shy", "cheeky"}, {"child", "cheerful", "shy", "cheeky"}, {"grown", "cheerful", "shy", "cheeky"},
        {"partner", "kind", "timid", "gruff", "chatty", "shrewd", "rowdy", "cunning", "loyal", "dutiful", "stern", "easy"},
        {"friend", "kind", "timid", "gruff", "chatty", "shrewd", "rowdy", "cunning", "loyal", "dutiful", "stern", "easy"}};

    public static void main(String[] args) throws Exception {
        lines();
        bodies();
        shield();
        alone();
        doors();
        flights();
        Check.done("KinTests");
    }

    /** Nothing of a player's holds, stuns or drags whoever they may not hurt, nor anybody out of a clash or into one. */
    static void doors() throws Exception {
        String crowd = source("server/CrowdControl.java");
        for (String door : new String[] {"public static int hard(", "public static boolean allow("}) {
            String body = crowd.substring(crowd.indexOf(door));
            Check.that(body.indexOf("truce(body, by)") > 0 && body.indexOf("truce(body, by)") < body.indexOf("pvp(body, by)"), "the truce comes first: " + door);
        }
        String guard = source("boss/BossGuard.java");
        String fixed = guard.substring(guard.indexOf("public static boolean immovable("), guard.indexOf("public static boolean refused("));
        Check.that(fixed.contains("ConquerorClash.busy(body)") && fixed.contains("TremorGuard.on(body)"), "no move takes either out of a clash");
        String clash = source("server/ConquerorClash.java");
        String begin = clash.substring(clash.indexOf("static boolean begin("), clash.indexOf("static boolean hostile("));
        Check.that(begin.contains("apart(player)") && begin.contains("apart(other)"), "no clash of wills begins with one held in a scene");
        String step = clash.substring(clash.indexOf("Vec3 meet = loser"), clash.indexOf("static boolean drawn("));
        Check.that(step.indexOf("BY_PLAYER.remove(loser") < step.indexOf("immovable(loser)"), "the loser is out of the clash before they are felled");
        Check.that(source("server/FistClash.java").contains("ConquerorClash.apart(player)"), "nor one of fists");
        Check.that(source("server/TremorTheft.java").contains("ConquerorClash.cut(player)"), "a theft ends the clash its two are in");
    }

    /** Every flight a move lends is asked for and given back in one place, which marks it: a server gone down leaves nobody flying. */
    static void flights() throws Exception {
        Set<String> own = Set.of("FlightBack.java", "BajrangGun.java", "GomuMoves.java");
        int lent = 0;
        try (java.util.stream.Stream<Path> all = Files.list(SRC.resolve("server"))) {
            for (Path file : all.filter(f -> f.toString().endsWith(".java")).sorted().toList()) {
                String name = file.getFileName().toString();
                String text = Files.readString(file);
                if (own.contains(name) || !text.matches("(?s).*f_35936_\\s*=\\s*true.*")) {
                    continue;
                }
                lent++;
                Check.that(text.contains("FlightBack.own(") && (text.contains("FlightBack.giveBack(") || text.contains("FlightBack.drop(")), "lent and given back by FlightBack: " + name);
                Check.that(!text.matches("(?s).*f_35936_\\s*=(?!=)\\s*+(?!true).*"), "nobody gives a flight back by hand: " + name);
            }
        }
        Check.that(lent >= 9, "the moves that lend a flight: " + lent);
        String back = source("server/FlightBack.java");
        Check.that(back.contains("PlayerLoggedInEvent") && back.contains("BajrangGun.active(player)") && back.contains("GomuMoves.busy(player)"), "a flight left over is taken at the door");
    }

    static String source(String name) throws Exception {
        return Files.readString(SRC.resolve(name));
    }

    static void lines() throws Exception {
        PowerLines all = PowerLines.get();
        Set<String> who = new HashSet<>(Arrays.asList(PowerLines.WHO));
        Set<String> powers = new HashSet<>(Arrays.asList(PowerLines.POWERS));
        Set<String> heard = new HashSet<>();
        Check.that(all.lines().size() >= 340, "the lines are there: " + all.lines().size());
        for (PowerLines.Line line : all.lines()) {
            Check.that(who.contains(line.who()) && powers.contains(line.power()), "known: " + line);
            Check.that(!line.text().isEmpty() && line.text().length() <= 130, "fits a bubble: " + line.text());
            Check.that(heard.add(line.who() + line.power() + line.text()), "said once: " + line.text());
            Check.that(!line.text().replace("{player}", "").contains("{"), "nothing left to fill in: " + line.text());
            for (String temper : line.tempers()) {
                Check.that(Arrays.stream(TEMPERS).anyMatch(row -> row[0].equals(line.who()) && Arrays.asList(row).contains(temper)), "a temper of theirs: " + line);
            }
        }
        for (String[] row : TEMPERS) {
            for (String power : PowerLines.POWERS) {
                for (int i = 1; i < row.length; i++) {
                    List<String> found = all.find(row[0], power, row[i]);
                    Check.that(found.size() >= 2, row[0] + " (" + row[i] + ") has something to say of " + power);
                    Check.that(!all.pick(row[0], power, row[i], 12345 * i, "Dad").contains("{"), "the player is named");
                }
            }
        }
        // the Nika fruit's own words outnumber any other fruit's many times over
        long nika = all.lines().stream().filter(l -> Set.of("nika", "awaken", "gear5", "giant", "stargun", "bolt", "bajrang").contains(l.power())).count();
        Check.that(nika > 150, "above all the Nika fruit: " + nika);
        Check.that(PowerLines.power("gura_kaishin").equals("gura") && PowerLines.power("bomu_kick").equals(PowerLines.ODD), "a move's fruit from its key");
    }

    static void bodies() {
        for (String who : PowerLines.WHO) {
            for (String power : PowerLines.POWERS) {
                for (double roll = 0.0; roll < 1.0; roll += 0.1) {
                    Gesture gesture = PowerLines.gesture(who, power, roll);
                    Check.that(gesture != Gesture.NONE && !gesture.together(), who + " answers " + power);
                    Check.that(gesture != Gesture.DANCE || power.equals("gear5") && !who.equals("marine"), "danced to Gear 5's drums alone, by no Marine");
                }
            }
            Check.that(who.equals("marine") || PowerLines.gesture(who, "gear5", 0.3) == Gesture.DANCE, who + " dances to the drums");
        }
    }

    /** While their player is away nobody gets at a family: every way there is asks Kin.alone, and it asks who is on the server. */
    static void alone() throws Exception {
        String kin = source("server/Kin.java");
        String alone = kin.substring(kin.indexOf("public static boolean alone("), kin.indexOf("static boolean ours("));
        Check.that(alone.contains("FamilyRoll.owner(mob)") && alone.contains("fighter.leader()") && alone.contains("m_11259_(player) == null"), "family and crew of whoever is not on the server");
        Check.that(alone.contains("instanceof ServerLevel"), "never decided on a client");
        for (String way : new String[] {"attacked(LivingAttackEvent", "moved(LivingEvent.LivingTickEvent", "flies(ProjectileImpactEvent", "mounted(EntityMountEvent",
            "hunted(LivingChangeTargetEvent", "falls(LivingDeathEvent"}) {
            int at = kin.indexOf("public static void " + way);
            Check.that(at > 0 && kin.substring(at, kin.indexOf("\n    }\n", at)).contains("alone("), way + ") asks");
        }
        String shielded = kin.substring(kin.indexOf("public static boolean shielded("), kin.indexOf("private static void shield("));
        Check.that(shielded.contains("|| alone(body)") && kin.contains("&& shielded(event.getEntity())"), "no harmful effect");
        int struck = kin.indexOf("public static void attacked(");
        Check.that(kin.indexOf("alone(striker)", struck) < kin.indexOf("alone(body)", struck) && kin.indexOf("f_268738_", struck) < kin.indexOf("alone(striker)", struck),
            "whoever cannot be struck does not strike; the void and a command still do what they do");
        Check.that(source("boss/BossGuard.java").contains("|| com.hexhaki.piece.server.Kin.alone(body)"), "no move holds, freezes, grabs or stuns them");
        Check.that(Files.readString(Path.of("patch/PiecePatch.java")).contains("\"com/hexhaki/piece/server/Kin\", \"spares\""), "no fruit's move takes them");
        for (String body : new String[] {"Child", "Civilian", "SeaFighter"}) {
            String npc = source("npc/" + body + ".java");
            int pushed = npc.indexOf("public boolean m_6094_()");
            Check.that(pushed > 0 && npc.substring(pushed, npc.indexOf("\n    }\n", pushed)).contains("Kin.alone(this)"), body + " is not shoved about");
        }
        Check.that(source("server/HoldupServer.java").contains("|| Kin.alone(body)") && source("server/RobberyServer.java").contains("|| Kin.alone(npc)"), "nor robbed");
        // a rod's pull, a move's throw; never a walk, a run, a jump or a fall
        Check.that(com.hexhaki.piece.server.KinMotion.thrown(0.5, 0.0, 0.0) && com.hexhaki.piece.server.KinMotion.thrown(0.0, 0.9, 0.0) && com.hexhaki.piece.server.KinMotion.thrown(0.4, 0.0, -0.4), "thrown");
        Check.that(!com.hexhaki.piece.server.KinMotion.thrown(0.3, 0.42, 0.0) && !com.hexhaki.piece.server.KinMotion.thrown(0.0, -3.0, 0.0), "gone by themselves");
    }

    static void shield() throws Exception {
        String kin = source("server/Kin.java");
        Check.that(kin.contains("child.parent()") && kin.contains("ShipFamily.homeOf(mob)") && kin.contains("FamilyServer.partnerOf(mob)"), "partner, children, those aboard");
        Check.that(kin.contains("LivingAttackEvent event") && kin.contains("LivingTickEvent event") && kin.contains("MobEffectEvent.Applicable event"),
            "no blow, no push, no effect");
        Check.that(Files.readString(Path.of("patch/PiecePatch.java")).contains("PiecePatch::kin"), "the one rule of whom a move takes asks first");
        for (String[] asks : new String[][] {{"server/ConquerorRelease.java", "!Kin.of(source, body)"}, {"server/HakiFalls.java", "Kin.of(by, body) || Kin.truce(by, body) || Kin.shielded(body)"},
            {"server/HieFreeze.java", "Kin.of(owner, body)"}, {"server/ConquerorClash.java", "Kin.of(clash.a, e) || Kin.of(clash.b, e)"},
            {"server/GunShots.java", "!Kin.of(ball.owner, e)"}, {"server/StormBolt.java", "Kin.of(player, body)"}, {"server/RubberChaos.java", "!Kin.of(f.user, e)"}}) {
            Check.that(source(asks[0]).contains(asks[1]), asks[0] + " passes the family by");
        }
        // whoever a player may not hurt is not held by what they do either
        Check.that(kin.contains("of(player, body) || alone(body) || truce(player, body)") && kin.contains("!one.m_7099_(other) || CrewServer.mates(one, other)"), "no crewmate, nor anybody where players do not fight");
        for (String asks : new String[] {"ConquerorRelease", "HieFreeze", "GunShots"}) {
            Check.that(source("server/" + asks + ".java").contains("Kin.truce("), asks + " keeps to it");
        }
        for (String great : new String[] {"BajrangGun", "StormBolt", "StarGun", "NikaAwakening"}) {
            Check.that(source("server/" + great + ".java").contains("PowerTalk.great(player, "), great + " is seen");
        }
        Check.that(source("server/MoveRests.java").contains("PowerTalk.used(player, ") && source("server/GomuMoves.java").contains("PowerTalk.used(player, \"nika\""),
            "every fruit's moves are seen");
    }
}
