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

import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.SeaBattle;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.landing.BlockadeRules;
import com.hexhaki.piece.landing.LandingRules;
import com.hexhaki.piece.landing.Shelling;
import com.hexhaki.piece.npc.SeaLines;
import com.hexhaki.piece.wanted.WantedRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Random;

/**
 * The blockade and the shelling of an island (landing/BlockadeRules, server/BlockadeServer): the hotter the more ships; a shell flown as
 * the game flies it comes down where it was meant for, over a hill, with time to run after its boom; the shells of one shelling close in;
 * every hull of theirs has guns that bear on the shore from her beat; nobody of the town is hurt, no block broken, nobody fired on at their
 * moorings or before they were hailed.
 */
public final class BlockadeTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private BlockadeTests() {
    }

    public static void main(String[] args) throws Exception {
        rules();
        flight();
        closing();
        guns();
        wired();
        Check.done("BlockadeTests");
    }

    static void rules() {
        for (int level = 0; level <= WantedRules.LEVELS; level++) {
            int ships = BlockadeRules.ships(level);
            Check.that(ships >= (level == 0 ? 0 : BlockadeRules.ships(level - 1)) && ships <= 2, "the hotter the more ships, two at most: " + level);
            Check.that(ships > 0 == level >= BlockadeRules.FROM && BlockadeRules.shells(level) > 0 == level >= BlockadeRules.SHELLS_FROM,
                "from which heat: " + level);
            for (int i = 0; i < ships; i++) {
                Check.that(BlockadeRules.tier(level, i) >= 1 && BlockadeRules.tier(level, i) <= 2, "never a flagship with ten aboard: " + level);
            }
        }
        Check.that(BlockadeRules.SHELLS_FROM > BlockadeRules.FROM && BlockadeRules.every(5) < BlockadeRules.every(4)
            && BlockadeRules.shells(5) > BlockadeRules.shells(4), "shelled later than closed off, and worse the hotter");
        Check.that(BlockadeRules.aside(0, 1) == 0.0 && BlockadeRules.aside(0, 2) == -BlockadeRules.aside(1, 2) && BlockadeRules.aside(1, 2) > 25.0,
            "two of them lie well apart");
        Check.that(BlockadeRules.sight(true, false) <= BlockadeRules.sight(false, false) * 0.6
            && BlockadeRules.sight(false, true) > BlockadeRules.sight(false, false), "the dark hides a boat, and one sighted is kept in sight");
        Check.that(BlockadeRules.HAILS >= 80 && BlockadeRules.FORGETS > BlockadeRules.HAILS * 4, "hailed in time, and no second warning for heaving to a moment");
        Check.that((LandingRules.RINGED | LandingRules.SHELLED | LandingRules.ASHORE) == LandingRules.RINGED + LandingRules.SHELLED + LandingRules.ASHORE
            && LandingRules.RINGED + LandingRules.SHELLED + LandingRules.ASHORE < 128, "what the gauge shows of it all fits in its byte");
        Check.that(Math.abs(BlockadeRules.course(0.0, 0.0, 0.0, 10.0)) < 1e-9 && Math.abs(BlockadeRules.course(0.0, 0.0, -10.0, 0.0) - Math.PI / 2) < 1e-9,
            "a course as the game turns: south is nought, west a quarter");
    }

    /** A shell flown tick by tick as fleet/FleetShot flies it. */
    static void flight() {
        double gravity = 0.035;
        double drag = 0.995;
        int most = 0;
        for (double across = BlockadeRules.NEAR; across <= BlockadeRules.FAR + 0.01; across += 6.0) {
            for (double up = -12.0; up <= 20.0; up += 4.0) {
                double speed = BlockadeRules.charge(across, up);
                Check.that(!Double.isNaN(speed), "a charge for " + across + ", " + up);
                int after = SeaBattle.flight(across, BlockadeRules.LOB, speed);
                double vx = Math.cos(Math.toRadians(BlockadeRules.LOB)) * speed;
                double vy = Math.sin(Math.toRadians(BlockadeRules.LOB)) * speed;
                double x = 0.0;
                double y = 0.0;
                double top = 0.0;
                double[] met = null;
                int ticks = 0;
                while (met == null && ticks < 200) {
                    ticks++;
                    double nx = x + vx;
                    double ny = y + vy;
                    if (vy < 0.0 && y >= up && ny <= up) {
                        met = new double[] {x + vx * (y - up) / (y - ny), ticks};
                    }
                    x = nx;
                    y = ny;
                    top = Math.max(top, y);
                    vx *= drag;
                    vy = vy * drag - gravity;
                }
                Check.that(met != null && Math.abs(met[0] - across) < 0.6, "it comes down where it was meant for: " + across + ", " + up + ": "
                    + (met == null ? "never" : String.valueOf(met[0])));
                Check.that(Math.abs(ticks - after) <= 1, "and when: " + ticks + " / " + after);
                Check.that(up > 4.0 || top > across * 0.22, "over whatever stands between: " + top + " at " + across);
                Check.that(after >= 40, "time to run from its boom: " + after);
                most = Math.max(most, after);
            }
        }
        Check.that(most < 190, "every one lands before its life is over: " + most);
        Check.that(Double.isNaN(BlockadeRules.charge(4000.0, 0.0)) && !BlockadeRules.reaches(10.0) && !BlockadeRules.reaches(400.0), "nothing thrown too near or too far");
    }

    static void closing() {
        Shelling s = new Shelling(100.0, 64.0, -40.0, 9, 1000L);
        Check.that(!s.open(1000L) && !s.open(1000L + BlockadeRules.ALARM - 1L) && s.open(1000L + BlockadeRules.ALARM), "the bell first, then the guns");
        s.held = true;
        Check.that(!s.open(1200L), "never a shell on their own people");
        s.held = false;
        Random random = new Random(5);
        double before = Double.MAX_VALUE;
        while (!s.over(1200L)) {
            double worst = 0.0;
            for (int k = 0; k < 400; k++) {
                double[] at = s.next(random.nextDouble(), random.nextDouble());
                worst = Math.max(worst, Math.hypot(at[0] - 100.0, at[1] + 40.0));
            }
            Check.that(worst <= BlockadeRules.wide(s.fired(), s.of) + 1e-6 && worst < before, "each may fall nearer than the last: " + worst);
            Check.that(s.fired() > 0 || worst > 14.0, "the first are wide: " + worst);
            before = worst;
            s.fires();
        }
        Check.that(s.fired() == 9 && before < 6.0, "nine of them, the last close: " + before);
        Check.that(new Shelling(0, 0, 0, 3, 0L).over(BlockadeRules.LASTS), "nor does it last for ever");
    }

    /**
     * Broadside to the shore, on either side of her, guns of every hull they send bear on the place; a hull with no broadside turns the gun in
     * her bow on it (FleetShip.turns).
     */
    static void guns() {
        for (String id : new String[] {"tern_patrol_cutter", "marine_patrol_brig"}) {
            ShipType bare = ShipTypes.get(id);
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            boolean broadside = SeaBattle.broadside(t.guns);
            for (int side = -1; side <= 1; side += 2) {
                int bears = 0;
                double[] aim = new double[2];
                for (ShipType.Gun gun : t.guns) {
                    ShipType.Point at = t.points.get(gun.operator());
                    double dx = (broadside ? side * 90.0 : 0.0) - at.x();
                    double dz = (broadside ? 0.0 : -90.0) - at.z();
                    if (SeaBattle.bears(gun, dx, dz)) {
                        bears++;
                        GunAim.aim(gun, dx, Math.tan(Math.toRadians(BlockadeRules.LOB)) * Math.hypot(dx, dz), dz, aim);
                        Check.that(aim[1] >= 20.0, id + ": her barrels go up for it: " + aim[1]);
                    }
                }
                Check.that(bears >= 1, id + ": a gun of hers bears on the shore from her beat, side " + side);
            }
        }
    }

    static void wired() throws Exception {
        String server = read("server/BlockadeServer.java");
        Check.that(server.contains("WorldMemory.of(new HashMap<>())") && server.contains("Minds.take(MindBudget.Cost.PLACE, now)"), "forgotten with the world, and in the one budget");
        Check.that(server.contains("s.held = held(level, s);") && server.contains("Fright.BLOWS"), "none on their own, and the town runs");
        Check.that(read("server/WantedServer.java").contains("BlockadeServer.consider(player, island, here, now);")
            && read("server/WantedServer.java").contains("LandingServer.shown(player) + BlockadeServer.shown(player)"), "asked for by the heat, shown on its gauge");
        String ships = read("server/SeaShipsServer.java");
        Check.that(ships.contains("if (ship.sent()) {\n            return !pirate && BlockadeServer.carries(other);") && server.contains("!Activity.under(other)"),
            "a ship at her moorings, or hove to, is never fired on by one sent for somebody");
        String shot = read("fleet/FleetShot.java");
        Check.that(shot.contains("Level.ExplosionInteraction.NONE") && shot.contains("if (this.falls != null) {\n            FleetSounds.earth("), "no block broken, no hull holed by a shell meant for the shore");
        Check.that(read("fleet/FleetServer.java").contains("event.getAffectedEntities().removeIf(e -> !FleetShot.hurts(shot, e));"), "the town is spared");
        String ship = read("fleet/FleetShip.java");
        Check.that(ship.contains("this.lob(level, g, l, aim, gunner);") && ship.contains("this.gunReload[g] = 20; // hailed first"), "thrown by a gunner at his gun; hailed before it");
        Check.that(Arrays.asList(SeaLines.LANDING_EVENTS).containsAll(Arrays.asList("shells", "heave")), "said out loud");
        String view = read("ui/WantedView.java");
        Check.that(view.contains("LandingRules.SHELLED") && view.contains("LandingRules.RINGED") && view.contains("int landed = ship & 3;"), "on the gauge");
    }

    private static String read(String file) throws Exception {
        return Files.readString(SRC.resolve(file));
    }
}
