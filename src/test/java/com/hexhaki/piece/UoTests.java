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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.dragon.UoRules;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.dragon.WyrmArt;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The Uo Uo no Mi's moves: the numbers of its blasts, its tornado, its embers and its jaws (dragon/UoRules), each move's art finite, over
 * when it should be and within the draw budget (dragon/WyrmArt), what the server tells the clients, the keys pressed a second time, and
 * its sounds.
 */
public final class UoTests {
    static final Path SRC = Path.of("src/main/java/com/hexhaki/piece/");
    /** The most quads one move may take at once: a fight has several. */
    static final int MOST = 12000;

    private UoTests() {
    }

    public static void main(String[] args) throws Exception {
        air();
        clips();
        tornado();
        embers();
        jaws();
        art();
        wiring();
        sounds();
        Check.done("Uo");
    }

    static String read(String file) throws Exception {
        return Files.readString(SRC.resolve(file));
    }

    // ------------------------------------------------------------------------------------------------------ the numbers

    static void air() throws Exception {
        Check.that(UoRules.AIR_BEATS.length == 3 && UoRules.AIR_DAMAGE.length == 3 && UoRules.AIR_KNOCK.length == 3 && UoRules.AIR_RADIUS.length == 3
            && UoRules.AIR_SIZE.length == 3, "three palms, each with its blast");
        Check.that(UoRules.AIR_KNOCK[0] < 0.6 && UoRules.AIR_KNOCK[1] < 0.6 && UoRules.AIR_KNOCK[2] > 2.0, "the first two hold them there, the third sends them off");
        String made = Files.readString(Path.of("tools/uo_anims.py"));
        Check.that(made.contains("AIR_BEATS = (" + UoRules.AIR_BEATS[0] + ", " + UoRules.AIR_BEATS[1] + ", " + UoRules.AIR_BEATS[2] + ")"), "its clip's beats are the blasts'");
    }

    /** Its clips: the arms and the upper body's work, the legs and the look the player's own, nobody stooped; the first-person hand in each. */
    static void clips() throws Exception {
        String moves = read("server/UoMoves.java");
        for (String clip : new String[] {"uo_air_pressure", "uo_blast_breath", "uo_wind_force", "uo_burst", "uo_embers", "uo_send"}) {
            Check.that(moves.contains("animate(player, \"" + clip + "\""), clip + ": played");
            String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/player_animation/" + clip + ".json"));
            Check.that(!json.contains("Leg\"") && !json.contains("\"head\"") && !json.contains("\"pitch\": 1.0E"), clip + ": no leg, no head keyed");
            java.util.regex.Matcher bend = java.util.regex.Pattern.compile("\"body\": \\{\\s*\"bend\": (-?[0-9.]+)").matcher(json);
            int seen = 0;
            while (bend.find()) {
                seen++;
                Check.that(Math.abs(Double.parseDouble(bend.group(1))) <= 10.0, clip + ": upright (" + bend.group(1) + ")");
            }
            Check.that(seen > 2, clip + ": its back's bend read");
            Check.that(com.hexhaki.piece.style.HandMoves.moves(clip), clip + ": the first-person hand moves with it");
        }
    }

    static void tornado() {
        Check.that(UoRules.windRadius(0.0) == UoRules.WIND_LOW && Math.abs(UoRules.windRadius(UoRules.WIND_TALL) - UoRules.WIND_HIGH) < 1.0E-9
            && UoRules.windRadius(99.0) == UoRules.windRadius(UoRules.WIND_TALL), "a funnel: narrow at the ground, wide at the top");
        for (double h = 0.5; h <= UoRules.WIND_TALL; h += 0.5) {
            Check.that(UoRules.windRadius(h) > UoRules.windRadius(h - 0.5), "wider the higher");
        }
        Check.that(UoRules.windShare(0.0, 40.0) == 0.0 && UoRules.windShare(10.0, 40.0) == 1.0 && UoRules.windShare(60.0, 0.0) == 0.0, "it rises, stands, falls");
        Check.that(UoRules.windPull(0.5) == 0.0 && UoRules.windPull(3.0) > UoRules.windPull(8.0) && UoRules.windPull(8.0) > 0.0
            && UoRules.windPull(UoRules.WIND_REACH) == 0.0, "it draws in who stands near, less the farther out");
        // it is led, never driven: at most its turn a tick, the short way round
        double yaw = 0.0;
        for (int i = 0; i < 200; i++) {
            double next = UoRules.turned(yaw, Math.toRadians(170.0), UoRules.WIND_TURN);
            Check.that(Math.abs(next - yaw) <= UoRules.WIND_TURN + 1.0E-9, "no faster than its turn");
            yaw = next;
        }
        Check.near(yaw, Math.toRadians(170.0), 1.0E-6, "it comes round to the look");
        double short_ = UoRules.turned(Math.toRadians(170.0), Math.toRadians(-170.0), 1.0);
        Check.near(short_, Math.toRadians(190.0), 1.0E-6, "the short way round");
        // over the ground: up a step at once, down a drop no faster than it sinks, over a pit it sinks
        Check.near(UoRules.foot(10.0, 12.0), 12.0, 0.0, "up a slope at once");
        Check.near(UoRules.foot(10.0, 9.5), 9.5, 0.0, "down a step");
        Check.near(UoRules.foot(10.0, 2.0), 10.0 - 2.0 * UoRules.WIND_SINK, 1.0E-9, "off a ledge it sinks, never drops");
        Check.near(UoRules.foot(10.0, Double.NaN), 10.0 - UoRules.WIND_SINK, 1.0E-9, "over nothing it sinks");
        // fire through it lights it
        Check.that(UoRules.crosses(0, 0, 0, -20, 5, 0, 20, 5, 0, 0.5), "a beam through its middle");
        Check.that(!UoRules.crosses(0, 0, 0, -20, 5, 9, 20, 5, 9, 0.5), "one that goes past it does not");
        Check.that(!UoRules.crosses(0, 0, 0, -20, 15, 0, 20, 15, 0, 0.5), "nor one over it");
        Check.that(!UoRules.crosses(0, 0, 0, -20, 5, 0, -8, 5, 0, 0.5), "nor one that ends short of it");
        Check.that(UoRules.crosses(0, 0, 0, 0.5, 14, 0.5, 0.5, 4, 0.5, 0.6), "an ember falling into it does");
        Check.that(UoRules.WIND_READY > 2 && UoRules.WIND_READY < UoRules.WIND_RUN, "the key that raises it never ends it");
        Check.that(UoRules.WIND_FIRE_BURST > UoRules.WIND_BURST && UoRules.WIND_FIRE_BURST_DAMAGE > UoRules.WIND_BURST_DAMAGE, "alight its burst is the greater");
    }

    static void embers() {
        Check.that(UoRules.embers(0) == UoRules.EMBERS_LEAST && UoRules.embers(50) == UoRules.EMBERS_MOST && UoRules.embers(4) == 12, "some for everybody, never a storm of them");
        int packed = UoRules.flight(6, 16, 13);
        Check.that((packed >> 16 & 255) == 6 && (packed >> 8 & 255) == 16 && (packed & 255) == 13, "a flight in one number");
        double[] from = {0, 65, 0};
        double[] top = {3, 76, -2};
        double[] to = {9, 64, 6};
        double[] p = new double[3];
        int over = UoRules.landing(14, 12);
        Check.near(dist(UoRules.ember(from, top, to, 14, 12, 0.0, p), from), 0.0, 1.0E-9, "it leaves the mouth");
        Check.near(dist(UoRules.ember(from, top, to, 14, 12, over, p), to), 0.0, 1.0E-6, "it lands where it was sent");
        double[] was = from.clone();
        for (double age = 0.25; age <= over; age += 0.25) {
            UoRules.ember(from, top, to, 14, 12, age, p);
            Check.that(dist(p, was) < 1.6, "no jump on its way at " + age);
            was = p.clone();
        }
        for (double age = 14.0; age <= 14.0 + UoRules.EMBER_HANG; age += 0.5) {
            Check.that(dist(UoRules.ember(from, top, to, 14, 12, age, p), top) < 0.6, "it hangs in the sky");
        }
        // after its mark, but no farther than it can be led
        double[] land = to.clone();
        UoRules.follow(land, to, 12, 64, 6);
        Check.near(land[0], 12.0, 1.0E-9, "after its mark");
        UoRules.follow(land, to, 109, 64, 6);
        Check.near(dist(land, to), UoRules.EMBER_LED, 1.0E-6, "led no farther than that");
        Check.that(UoRules.EMBER_LOCK > 2 && UoRules.EMBER_LOCK < UoRules.EMBER_FALL, "a dodge at the last moment is left to them");
    }

    static void jaws() {
        Check.that(UoRules.BITE_OPEN < UoRules.BITE_SHUT && UoRules.SPIT_READY > 2, "open, then shut, then the spit");
        Check.that(UoRules.HOLD_MOST <= 60 && UoRules.GRIND * (UoRules.HOLD_MOST / UoRules.GRIND_EVERY) <= UoRules.BITE_DAMAGE, "held three seconds at most, the bite the greater part");
        Check.that(UoRules.SPIT_SPEED > UoRules.DROP_SPEED, "spat out harder than let go");
    }

    static double dist(double[] a, double[] b) {
        return Math.sqrt((a[0] - b[0]) * (a[0] - b[0]) + (a[1] - b[1]) * (a[1] - b[1]) + (a[2] - b[2]) * (a[2] - b[2]));
    }

    // ------------------------------------------------------------------------------------------------------ the art

    static final int[] COUNT = {0};
    static final boolean[] FINITE = {true};
    static final FireMesh.Sink SINK = (xyz, argb) -> {
        COUNT[0]++;
        for (double v : xyz) {
            FINITE[0] &= Double.isFinite(v);
        }
    };

    interface Drawn {
        void at(double age);
    }

    /** {@code what} drawn from before it begins to after it ends: finite, within {@code most} quads, seen in the middle, gone at the end. */
    static void drawn(String what, double life, int most, Drawn draw) {
        int peak = 0;
        for (double age = -1.0; age <= life + 4.0; age += Math.max(0.25, life / 60.0)) {
            COUNT[0] = 0;
            draw.at(age);
            Check.that(FINITE[0], what + ": finite at " + age);
            peak = Math.max(peak, COUNT[0]);
            Check.that(age <= life || COUNT[0] == 0, what + ": over at " + age + " (" + COUNT[0] + " quads)");
        }
        Check.that(peak > 20 && peak <= most, what + ": seen, within its budget (" + peak + " of " + most + " quads)");
    }

    static void art() {
        UoFire.Aim aim = (ago, out) -> {
            out[0] = 0.5;
            out[1] = -1.5;
            out[2] = 6.0;
            out[3] = 0.0;
            out[4] = -0.1;
            out[5] = 0.995;
            out[6] = 0.0;
            out[7] = -0.3;
            out[8] = 0.954;
        };
        double[] flat = new double[WyrmArt.FIRES];
        drawn("the gust", WyrmArt.GUST_LIFE, 2500, age -> WyrmArt.gust(SINK, 0, 0, 12, 0, 0, 1, 3.2, age, 5));
        drawn("a blast", WyrmArt.blastLife(5.0), 6000, age -> WyrmArt.blast(SINK, 0, 0, 14, 5.0, age, true, 5));
        drawn("an ember's blast", WyrmArt.blastLife(2.4), 4500, age -> WyrmArt.blast(SINK, 0, 0, 12, 2.4, age, true, 5));
        drawn("the bomb", UoFire.BOMB_LIFE, MOST, age -> WyrmArt.bomb(SINK, 0, -2, 40, 16.0, age, flat, 5));
        drawn("the tornado's end", WyrmArt.UNWOUND_LIFE, 4000, age -> WyrmArt.unwound(SINK, 0, -2, 16, 6.0, age, 0.0, 5));
        drawn("the bite", WyrmArt.SNAP_LIFE, 2500, age -> WyrmArt.snap(SINK, 0, 0, 7, 0, 0, 1, 2.6, age, 5));
        for (double lit = 0.0; lit <= 1.0; lit += 0.5) {
            for (double age = 0.0; age <= UoRules.WIND_LIFE; age += 3.0) {
                COUNT[0] = 0;
                WyrmArt.cyclone(SINK, 0, -2, 14, age, UoRules.windShare(age, UoRules.WIND_LIFE - age), lit, 0x808080, 5);
                Check.that(FINITE[0] && COUNT[0] <= 9000, "the tornado, " + lit + " alight, at " + age + ": " + COUNT[0] + " quads");
            }
        }
        for (double age = 0.0; age <= 40.0; age += 1.0) {
            for (boolean stopped : new boolean[] {false, true}) {
                COUNT[0] = 0;
                WyrmArt.breath(SINK, aim, age, age > 20.0 ? age - 20.0 : -1.0, 35.0, stopped, 5);
                Check.that(FINITE[0] && COUNT[0] <= MOST, "the breath at " + age + ": " + COUNT[0] + " quads");
            }
            COUNT[0] = 0;
            WyrmArt.beam(SINK, aim, age, 40.0, 14.0, 160.0, 5);
            Check.that(FINITE[0] && COUNT[0] <= MOST, "the greatest beam at " + age + ": " + COUNT[0] + " quads");
            COUNT[0] = 0;
            WyrmArt.gale(SINK, 0, 0, 5 + age, 0, 0, 4.2, 1.25, Math.min(age, 6.0), Math.min(age, 6.0) * 4.2, 5);
            WyrmArt.comet(SINK, 0, 3, 14, 0.2, -1.2, 0.3, 0.55, age, age * 1.2, 5);
            WyrmArt.lunge(SINK, 0, 0, 6, 0, 0, 1, 1.5, age / 40.0, 5);
            Check.that(FINITE[0] && COUNT[0] <= 4000, "the air shot, an ember and the lunge at " + age + ": " + COUNT[0] + " quads");
        }
        COUNT[0] = 0;
        WyrmArt.breath(SINK, aim, 60.0, 30.0, 35.0, true, 5);
        Check.that(COUNT[0] == 0, "a breath long over leaves nothing");
        // the same moment, the same picture: every viewer sees one fire
        COUNT[0] = 0;
        WyrmArt.cyclone(SINK, 0, -2, 14, 20.0, 1.0, 1.0, 0x808080, 5);
        int once = COUNT[0];
        COUNT[0] = 0;
        WyrmArt.cyclone(SINK, 0, -2, 14, 20.0, 1.0, 1.0, 0x808080, 5);
        Check.that(COUNT[0] == once, "the same for everybody");
        Check.that(FireMesh.BAND != null && FireMesh.BAND.length > 3, "the fire's own bands left as they were");
    }

    // ------------------------------------------------------------------------------------------------------ the wiring

    static void wiring() throws Exception {
        String moves = read("server/UoMoves.java");
        Check.that(moves.contains(".end(true)") && moves.contains("DragonEmbers.send(player)") && moves.contains(".spit()"), "V, B and C each a second time");
        Check.that(moves.contains("WindForce.light("), "the breath and the beam light the tornado");
        String jaws = read("server/DragonJaws.java");
        Check.that(jaws.contains("CrowdControl.allow(") && jaws.contains("BossGuard.immovable(") && jaws.contains("CrewServer.mates(") && jaws.contains("WindForce.light("),
            "the jaws hold nobody who cannot be held, never a boss nor a crewmate; the spat fire lights the tornado");
        String wind = read("server/WindForce.java");
        Check.that(wind.contains("SandFloor.at(") && wind.contains("CrowdControl.allow(") && wind.contains("this.over = true; // before its last blow"),
            "the tornado over the ground, its hold as every other's, ended once");
        String server = read("server/DragonServer.java");
        Check.that(server.contains("burstOut(player)") && server.contains("whirl(player, false"), "out of a whirlwind and back into one");
        String fx = read("client/dragon/UoFx.java");
        for (String kind : new String[] {"TORNADO_AT", "EMBER_AT", "JAWS", "WHIRL", "EMBER", "TORNADO", "BURST"}) {
            Check.that(fx.contains("case S2CUoFx." + kind + " ->"), "the clients answer " + kind);
        }
        for (String draw : new String[] {"cyclone", "unwound", "comet", "blast", "bomb", "breath", "beam", "gale", "gust", "lunge", "snap"}) {
            Check.that(fx.contains("WyrmArt." + draw + "("), "drawn by the game: " + draw);
        }
        Check.that(fx.contains("STORMS.clear();") && fx.contains("HELD.clear();") && fx.contains("held instanceof Player"), "nothing kept past a log out; a held player moved by the server alone");
        String art = read("dragon/WyrmArt.java");
        Check.that(!art.contains("tube(") && !art.contains("ribbon("), "no flame drawn along a path");
        Check.that(!read("dragon/UoSounds.java").contains("Freesound") && !Files.exists(Path.of("tools/dragon_sounds.py")), "its sounds HexPiece's own");
    }

    static void sounds() throws Exception {
        String json = Files.readString(Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        String lang = Files.readString(Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        for (String name : UoSounds.SHARED) {
            Check.that(json.contains("\"" + name + "\": {") && lang.contains("\"subtitles.hexhaki." + name + "\""), "shared with other powers, still there: " + name);
        }
        Check.that(!json.contains("\"piece.uo.charge\""), "the old charge gone");
    }
}
