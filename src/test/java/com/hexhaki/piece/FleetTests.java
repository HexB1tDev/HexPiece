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

import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.fleet.DeckLead;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.DeckSolver;
import com.hexhaki.piece.fleet.FleetPlayback;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.SeaFlags;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipMotion;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.Prism;
import com.hexhaki.piece.fleet.ShipBlows;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.WhirlArt;
import com.hexhaki.piece.fleet.WhirlRules;
import com.hexhaki.piece.ui.ShipyardView;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.zip.ZipFile;

/**
 * 4.9.5: the fleet beyond its decks (DeckTests): the guns' chain (Coordinates.md's worked example; every gun of both ships laid where it
 * is aimed, its muzzle and bore as fleet/GunAim gives them, the same chain tools/fleet_view.py draws on the fleet's model), how a ship
 * sails and turns (fleet/ShipMotion), her clips sampled as GeckoLib would play them (fleet/ShipClips, ShipPose: every bone they and the
 * guns move is one of her model's), and how a client plays her from the server's states (fleet/FleetPlayback: a steady clock two ticks
 * behind, smooth through late and bunched states, snapped after a long gap, coasting a little past the last).
 */
public final class FleetTests {
    static final String ZIP = "input/fleet/HexPiece_Modular_Fleet.zip";

    private FleetTests() {
    }

    public static void main(String[] args) throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            Map<String, ShipClips.Clip> clips = clips(id);
            ShipType full = outfits(t);
            guns(full);
            gunnery(full);
            pose(full, clips);
            clipsSampled(clips);
        }
        workedExample();
        motion();
        tradeWind();
        playback();
        idle();
        crowd();
        midVoyage();
        sailing(load(ShipTypes.IDS[0]));
        rigs(load("cinderfin_sloop"));
        hullAlerts();
        kitPick(load("cinderfin_sloop"));
        for (String id : ShipTypes.IDS) {
            look(load(id));
        }
        lookRules();
        rigs(load("tern_patrol_cutter"));
        for (String id : ShipTypes.IDS) {
            decks(load(id));
            decks(DeckTests.furnished(load(id), true)); // 5.1.6: furnished as the showroom, her mobs still walk every level of her
        }
        leadRules();
        for (String id : ShipTypes.IDS) {
            for (ShipType t : new ShipType[] {load(id), DeckTests.furnished(load(id), true)}) {
                besides(t);
                following(t);
            }
        }
        String[][] alongside = {{"cinderfin_sloop", "pirate_brig"}, {"marine_patrol_brig", "pirate_brig"}, {"vermilion_wyrm", "g8_breakwater"},
            {"tern_patrol_cutter", "vermilion_wyrm"}, {"g8_breakwater", "cinderfin_sloop"}};
        for (String[] pair : alongside) {
            sides(load(pair[0]), load(pair[1]));
        }
        shipyard();
        counter();
        liveries();
        ownerTest514();
        furniture();
        middleFloor();
        seats();
        furnitureMenu();
        workshop();
        sailBacks();
        lights();
        chartTables();
        hullSway();
        figureheads();
        seaShips();
        seaBattle();
        detail();
        lightCover();
        shellsMenu();
        for (String id : ShipTypes.IDS) {
            seaCombat(load(id));
        }
        seaCombatSites();
        mending();
        seaCrews();
        crates();
        chestRanks();
        upgradeKeepsAll();
        boarding();
        boardingUnderWay();
        whirlpools();
        storms();
        Check.done("FleetTests");
    }

    /**
     * 6.0.8: a whirlpool (fleet/WhirlRules, fleet/WhirlArt): it gathers and dies away smoothly; it forms well ahead of the ship it is
     * for, never under her; likelier in rain, likeliest in thunder; it carries a ship round, in and about, nothing beyond its reach;
     * and getting out is hard but possible, sailed here with ShipMotion as the server sails her (a starter's rig under every sail, her
     * helmsman steering out): straight in at WhirlRules.ESCAPE she still comes about and gets out, heading out from deeper she gets
     * away, near the eye none does, and a ship lying with her sails furled is drawn to its eye. Its mesh is opaque (the game draws its
     * sea after its entities), its edge under the sea's surface and its face over it.
     */
    static void whirlpools() {
        Check.that(WhirlRules.strength(0) == 0.0 && WhirlRules.strength(WhirlRules.LIFE) == 0.0, "whirlpool: nothing before or after");
        Check.near(WhirlRules.strength(WhirlRules.FORM + 10), 1.0, 1e-9, "whirlpool: full once formed");
        for (int age = 1; age <= WhirlRules.LIFE; age++) {
            double step = Math.abs(WhirlRules.strength(age) - WhirlRules.strength(age - 1));
            Check.that(step < 0.02, "whirlpool: gathers and dies away smoothly (" + step + " at " + age + ")");
        }
        java.util.Random r = new java.util.Random(3);
        for (int i = 0; i < 500; i++) {
            double yaw = r.nextDouble() * Math.PI * 2.0;
            double[] at = WhirlRules.ahead(100.0, -40.0, yaw, r.nextDouble(), r.nextDouble());
            double dx = at[0] - 100.0;
            double dz = at[1] + 40.0;
            double along = -Math.sin(yaw) * dx + Math.cos(yaw) * dz;
            Check.that(along >= WhirlRules.AHEAD - WhirlRules.AHEAD_SPREAD - 1e-9 && Math.hypot(dx, dz) - WhirlRules.RADIUS >= 40.0,
                "whirlpool: forms ahead of her, never under her, her helmsman given room (" + along + ")");
        }
        Check.that(WhirlRules.chance(false, false) < WhirlRules.chance(true, false) && WhirlRules.chance(true, false)
            < WhirlRules.chance(true, true) && WhirlRules.chance(true, true) <= 0.15, "whirlpool: likelier in rain, likeliest in thunder");
        Check.that(WhirlRules.TRY_EVERY >= 3600 && WhirlRules.chance(false, false) <= 0.03 && WhirlRules.APART >= 320.0,
            "whirlpool: rare, a try every three minutes of sailing at most, about one in an hour and a half in fair weather");
        double[] out = new double[3];
        WhirlRules.push(0.0, 0.0, 1, 1.0, 20.0, 0.0, out);
        Check.that(out[0] < 0.0 && out[1] > 0.0 && out[2] > 0.0, "whirlpool: in toward its eye, round it and about the way it turns");
        WhirlRules.push(0.0, 0.0, -1, 1.0, 20.0, 0.0, out);
        Check.that(out[0] < 0.0 && out[1] < 0.0 && out[2] < 0.0, "whirlpool: turning the other way, the other way round");
        WhirlRules.push(0.0, 0.0, 1, 1.0, WhirlRules.RADIUS + 0.5, 0.0, out);
        Check.that(out[0] == 0.0 && out[1] == 0.0 && out[2] == 0.0, "whirlpool: nothing beyond its reach");
        Check.that(WhirlRules.swirl(1.0) > ShipMotion.SAIL_SPEED[ShipMotion.SAIL_SPEED.length - 1] * 1.5
            && WhirlRules.spin(1.0) > ShipMotion.MAX_TURN, "whirlpool: at its eye its current outruns her and its turn outturns her");
        StringBuilder table = new StringBuilder();
        for (double f = 0.1; f < 0.95; f += 0.1) {
            table.append(String.format(java.util.Locale.ROOT, "%n  depth %.1f: in %s, across %s, out %s", f, sailOut(f, 180.0, true),
                sailOut(f, 90.0, true), sailOut(f, 0.0, true)));
        }
        System.out.println("FleetTests.whirlpools: a starter under every sail, steering out (ticks; out +, eye -):" + table);
        Check.that(sailOut(WhirlRules.ESCAPE, 180.0, true) > 0, "whirlpool: straight in at its ESCAPE depth she comes about and gets out");
        Check.that(sailOut(0.6, 0.0, true) > 0, "whirlpool: heading out from 0.6 she gets away");
        Check.that(sailOut(0.6, 180.0, true) < 0 && sailOut(0.9, 0.0, true) < 0, "whirlpool: deep in, heading in, or near its eye, none does");
        Check.that(sailOut(0.15, 0.0, false) < 0, "whirlpool: a ship lying with her sails furled is drawn to its eye");
        // its mesh: opaque, its edge under the sea, its face over it, within a budget
        double[] reach = {WhirlRules.RADIUS};
        int[] quads = {0};
        double[] lowEdge = {99.0};
        double[] lowFace = {99.0};
        boolean[] opaque = {true};
        WhirlArt.draw((xyz, argb) -> {
            quads[0]++;
            for (int k = 0; k < 4; k++) {
                opaque[0] &= (argb[k] >>> 24) == 255;
                double d = Math.hypot(xyz[k * 3], xyz[k * 3 + 2]);
                if (d > reach[0] * 0.995) {
                    lowEdge[0] = Math.min(lowEdge[0], -xyz[k * 3 + 1]);
                } else if (d < reach[0] * 0.9) {
                    lowFace[0] = Math.min(lowFace[0], xyz[k * 3 + 1]);
                }
            }
        }, 0.0, 0.0, 0.0, 1.0, 600.0, 1, 77, 1.0);
        Check.that(opaque[0], "whirlpool: every quad opaque");
        Check.that(lowEdge[0] > 0.2 && lowFace[0] > 0.05, "whirlpool: its edge under the sea (" + -lowEdge[0] + "), its face over it ("
            + lowFace[0] + ")");
        Check.that(quads[0] > 1500 && quads[0] < 4500, "whirlpool: " + quads[0] + " quads");
    }

    /**
     * A ship under every sail (a starter's rig) {@code f} deep in a whirlpool at full strength, heading {@code off} degrees from
     * straight out, her helmsman steering out ({@code sailing}; else her sails furled and her helm let go): the ticks until she is out
     * of it, negative when she reaches its eye, 0 if neither in four minutes.
     */
    static int sailOut(double f, double off, boolean sailing) {
        double reach = WhirlRules.RADIUS;
        double d0 = reach - (reach - WhirlRules.EYE) * f;
        ShipMotion m = new ShipMotion();
        m.rig(new double[] {1.16, 1.09, 0.96});
        m.anchored = false;
        if (sailing) {
            m.setSails(ShipMotion.SAILS_MAX);
            m.speed = ShipMotion.SAIL_SPEED[ShipMotion.SAIL_SPEED.length - 1] * m.speedFactor;
        }
        Frame at = new Frame(d0, 62.0, 0.0, -Math.PI / 2.0 + Math.toRadians(off));
        Frame next = new Frame();
        double[] push = new double[3];
        for (int tick = 1; tick <= 4800; tick++) {
            double d = Math.hypot(at.x, at.z);
            if (d >= reach + 1.0) {
                return tick;
            }
            if (d < WhirlRules.EYE * 0.6) {
                return -tick;
            }
            int steer = 0;
            if (sailing) {
                double outward = Math.atan2(-at.x / d, at.z / d);
                double err = Math.IEEEremainder(outward - at.yaw, Math.PI * 2.0);
                steer = err > 0.05 ? 1 : err < -0.05 ? -1 : 0;
            }
            m.step(steer);
            m.advance(at, next);
            WhirlRules.push(0.0, 0.0, 1, 1.0, at.x, at.z, push);
            next.x += push[0];
            next.z += push[1];
            next.yaw += push[2];
            at.set(next);
        }
        return 0;
    }

    /**
     * 6.0.8: a thunderstorm at sea (fleet/StormRules): bolts round her come down within NEAR to FAR, their blast felt less the farther;
     * a ship sailed through it loses her hull at a pace she can outlast with mending (a few hundredths a minute), and the view aboard
     * rolls more in thunder than in rain, more still in a whirlpool, never past their bounds.
     */
    static void storms() {
        java.util.Random r = new java.util.Random(9);
        for (int i = 0; i < 500; i++) {
            double[] at = com.hexhaki.piece.fleet.StormRules.near(r.nextDouble(), r.nextDouble());
            double d = Math.hypot(at[0], at[1]);
            Check.that(d >= com.hexhaki.piece.fleet.StormRules.NEAR - 1e-9 && d <= com.hexhaki.piece.fleet.StormRules.FAR + 1e-9,
                "storm: a bolt round her comes down near, never on top of her (" + d + ")");
        }
        Check.that(com.hexhaki.piece.fleet.StormRules.nearShake(12.0) > com.hexhaki.piece.fleet.StormRules.nearShake(30.0)
            && com.hexhaki.piece.fleet.StormRules.nearShake(30.0) > 0.0
            && com.hexhaki.piece.fleet.StormRules.nearShake(12.0) < com.hexhaki.piece.fleet.StormRules.HIT_SHAKE, "storm: blasts felt by distance");
        double perMinute = 1200.0 / com.hexhaki.piece.fleet.StormRules.EVERY * com.hexhaki.piece.fleet.StormRules.BOLT
            * com.hexhaki.piece.fleet.StormRules.HIT * com.hexhaki.piece.fleet.StormRules.HIT_HULL;
        Check.that(perMinute >= 0.02 && perMinute <= 0.08, "storm: her hull struck away at " + perMinute + " a minute");
        double rain = 0.0;
        double thunder = 0.0;
        double whirl = 0.0;
        for (double t = 0.0; t < 2000.0; t += 0.5) {
            rain = Math.max(rain, Math.abs(com.hexhaki.piece.fleet.StormRules.roll(t, 0.5, 1.0, 0.0)));
            thunder = Math.max(thunder, Math.abs(com.hexhaki.piece.fleet.StormRules.roll(t, 1.0, 1.0, 0.0)));
            whirl = Math.max(whirl, Math.abs(com.hexhaki.piece.fleet.StormRules.roll(t, 1.0, 1.0, 1.0)));
            Check.that(com.hexhaki.piece.fleet.StormRules.roll(t, 0.0, 1.0, 0.0) == 0.0, "storm: fair weather, no roll");
        }
        Check.that(rain > 0.3 && rain < thunder && thunder < whirl && whirl < 6.0, "storm: the roll " + rain + " in rain, " + thunder
            + " in thunder, " + whirl + " in a whirlpool");
    }

    /** What her hull's bone does to a plank (ShipPose.swayed) undone exactly (ShipPose.still): a plank stays put in her hull's frame. */
    static void stillPlanks() {
        java.util.Random random = new java.util.Random(12);
        double worst = 0.0;
        double moved = 0.0;
        double[] at = new double[3];
        for (int k = 0; k < 2000; k++) {
            double[] bone = {random.nextGaussian() * 0.2, random.nextGaussian() * 0.2, random.nextGaussian() * 0.2, random.nextGaussian() * 8.0,
                random.nextGaussian() * 8.0, random.nextGaussian() * 8.0, 0.8 + random.nextDouble() * 0.4, 0.8 + random.nextDouble() * 0.4,
                0.8 + random.nextDouble() * 0.4};
            float[] m = {1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 1.0F};
            com.hexhaki.piece.fleet.ShipPose.still(bone, m);
            double x = random.nextGaussian() * 5.0;
            double y = random.nextGaussian() * 10.0;
            double z = random.nextGaussian() * 20.0;
            com.hexhaki.piece.fleet.ShipPose.swayed(bone, x, y, z, at);
            moved = Math.max(moved, Math.abs(at[1] - y));
            for (int r = 0; r < 3; r++) {
                double back = m[r] * at[0] + m[4 + r] * at[1] + m[8 + r] * at[2] + m[12 + r];
                worst = Math.max(worst, Math.abs(back - (r == 0 ? x : r == 1 ? y : z)));
            }
        }
        Check.that(moved > 1.0 && worst < 1.0E-4, "a plank rocked by up to " + moved + " blocks is back in its place (" + worst + " off at worst)");
    }

    /**
     * 5.5.6: a lit face's squares in stretches (fleet/LightCover): together they cover the face exactly once, every grid point shown
     * within TOL of its light, a slope of light is one stretch, a lantern's peak is cut finer; and LitGeo keeps each face's cut.
     */
    static void lightCover() throws Exception {
        java.util.Random random = new java.util.Random(55);
        int[] out = new int[4 * 48 * 48];
        long squares = 0;
        long stretches = 0;
        for (int trial = 0; trial < 400; trial++) {
            int ns = 1 + random.nextInt(trial < 200 ? 12 : 48);
            int nt = 1 + random.nextInt(trial < 200 ? 12 : 48);
            int w = ns + 1;
            int[] v = new int[w * (nt + 1)];
            int kind = trial % 4;
            // a lantern somewhere near, light falling a level (16) a block, as her field lays it; a flat face; a slope; noise
            double lx = random.nextDouble() * ns;
            double ly = random.nextDouble() * nt;
            for (int j = 0; j <= nt; j++) {
                for (int i = 0; i <= ns; i++) {
                    int light = switch (kind) {
                        case 0 -> (int) Math.max(0, Math.round(240 - 16 * (Math.abs(i - lx) + Math.abs(j - ly))));
                        case 1 -> 96;
                        case 2 -> 3 * i + j; // (never past full light: a plain slope)
                        default -> random.nextInt(241);
                    };
                    v[j * w + i] = light;
                }
            }
            int n = com.hexhaki.piece.fleet.LightCover.cover(v, ns, nt, com.hexhaki.piece.fleet.LightCover.TOL, out);
            int[] covered = new int[ns * nt];
            for (int k = 0; k < n; k++) {
                int i0 = out[k * 4];
                int j0 = out[k * 4 + 1];
                int i1 = out[k * 4 + 2];
                int j1 = out[k * 4 + 3];
                Check.that(i0 < i1 && j0 < j1 && i0 >= 0 && j0 >= 0 && i1 <= ns && j1 <= nt, "a stretch within the face");
                for (int j = j0; j < j1; j++) {
                    for (int i = i0; i < i1; i++) {
                        covered[j * ns + i]++;
                    }
                }
                double l0 = v[j0 * w + i0];
                double l1 = v[j0 * w + i1];
                double l2 = v[j1 * w + i1];
                double l3 = v[j1 * w + i0];
                boolean fine = true;
                for (int j = j0; j <= j1 && fine; j++) {
                    for (int i = i0; i <= i1 && fine; i++) {
                        double shown = com.hexhaki.piece.fleet.LightCover.shown(l0, l1, l2, l3, (double) (i - i0) / (i1 - i0),
                            (double) (j - j0) / (j1 - j0));
                        fine = Math.abs(shown - v[j * w + i]) <= com.hexhaki.piece.fleet.LightCover.TOL
                            || i1 - i0 == 1 && j1 - j0 == 1;
                    }
                }
                Check.that(fine, "every grid point shown within TOL of its light (or a single square, drawn as before)");
            }
            boolean once = true;
            for (int c : covered) {
                once &= c == 1;
            }
            Check.that(once, "the stretches cover the face once, no gap, no overlap (" + ns + " x " + nt + ", kind " + kind + ")");
            if (kind == 1 || kind == 2) {
                Check.that(n == 1, "a flat face or a plain slope of light: one stretch (" + n + ")");
            }
            if (kind == 0) {
                squares += (long) ns * nt;
                stretches += n;
            }
        }
        Check.that(stretches * 3 < squares, "a lantern's light: under a third of the squares drawn (" + stretches + " of " + squares + ")");
        // a quad's corners blend as a card blends its two triangles
        Check.near(com.hexhaki.piece.fleet.LightCover.shown(0, 16, 32, 16, 1, 0), 16, 1e-9, "v1 at (1, 0)");
        Check.near(com.hexhaki.piece.fleet.LightCover.shown(0, 16, 32, 16, 1, 1), 32, 1e-9, "v2 at (1, 1)");
        Check.near(com.hexhaki.piece.fleet.LightCover.shown(0, 16, 32, 16, 0, 1), 16, 1e-9, "v3 at (0, 1)");
        Check.near(com.hexhaki.piece.fleet.LightCover.shown(0, 16, 32, 16, 0.5, 0.5), 16, 1e-9, "the middle, on the diagonal");
        String geo = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/LitGeo.java"));
        Check.that(geo.contains("LightCover.cover(") && geo.contains("this.kept(face, at, block)"), "LitGeo draws stretches and keeps its cuts");
        Check.that(!geo.contains("for (int j = 0; j < nt; j++) {\n            for (int i = 0; i < ns; i++) {"), "no square-by-square drawing left");
        stillPlanks();
        Check.that(geo.contains("ShipPose.still(this.hull, this.toShipMat)"), "a face's place is taken in her hull's own frame: a rocking ship"
            + " cuts none of her planks anew");
        String eye = java.nio.file.Files.readString(java.nio.file.Path.of("tools/deck_eye.py"));
        Check.that(eye.contains("def cover(") && eye.contains("def shown("), "deck_eye draws the stretches as the game does (--cover=1)");
    }

    /**
     * 5.4.9 (a way up a ship's side for a fruit user, who cannot swim: a rope and grappling hook for ships alone): the boarding hook on
     * every hull. Thrown
     * from the water's edge (a fruit user on a dock or in a dinghy) 12 blocks off either side amidships, off her quarter and off either
     * end, it bites her (fleet/Boarding.hit); its thrower, drawn tick by tick by Boarding.pull through her own collision (DeckSolver, as
     * one walking is moved), lands on her deck by where it bit within Boarding.PULL_TICKS: never inside her, never below the sea's
     * surface (her waterline, y 0), rising first and only then coming in over her deck. A throw over her (past her rails' band) and one
     * at open water beside her miss her.
     */
    static void boarding() throws Exception {
        com.hexhaki.piece.fleet.DeckSolver solver = new com.hexhaki.piece.fleet.DeckSolver();
        com.hexhaki.piece.fleet.DeckSolver.Result r = new com.hexhaki.piece.fleet.DeckSolver.Result();
        double w = com.hexhaki.piece.fleet.DeckNav.W;
        double h = com.hexhaki.piece.fleet.DeckNav.H;
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            com.hexhaki.piece.fleet.DeckNav nav = com.hexhaki.piece.fleet.DeckNav.build(t);
            double half = t.halfWidth(0.0, t.deckY - 1.0);
            double quarter = t.maxZ * 0.55;
            double halfQ = Math.max(0.5, t.halfWidth(quarter, t.deckY - 1.0));
            // {start x, start z, aim x, aim z}: aimed at her middle line a block under her deck
            double[][] throwsFrom = {
                {half + 12.0, 0.0, 0.0, 0.0}, {-half - 12.0, 0.0, 0.0, 0.0}, {halfQ + 10.0, quarter, 0.0, quarter},
                {0.0, t.maxZ + 12.0, 0.0, t.maxZ - 1.5}, {0.0, t.minZ - 12.0, 0.0, t.minZ + 1.5}};
            for (double[] from : throwsFrom) {
                String where = String.format(java.util.Locale.ROOT, "%s from (%.1f, %.1f)", id, from[0], from[1]);
                double[] eye = {from[0], 0.2 + 1.62, from[1]};
                double[] aim = {from[2], t.deckY - 1.0, from[3]};
                double[] far = {eye[0] + (aim[0] - eye[0]) * 2.0, eye[1] + (aim[1] - eye[1]) * 2.0, eye[2] + (aim[2] - eye[2]) * 2.0};
                double[] bit = com.hexhaki.piece.fleet.Boarding.hit(t, eye, far, 0.2);
                Check.that(bit != null, where + ": the hook bites her");
                double[] land = com.hexhaki.piece.fleet.Boarding.landing(t, nav, solver, bit);
                double[] over = com.hexhaki.piece.fleet.Boarding.over(t, bit, land);
                Check.that(land[1] >= t.deckY - 0.6 && Math.hypot(land[0] - bit[0], land[2] - bit[2]) <= com.hexhaki.piece.fleet.Boarding.REACH,
                    where + ": its thrower lands on her deck or one raised over it, by where it bit (" + land[1] + " by " + t.deckY + ")");
                Check.that(t.inside(land[0], land[1], land[2], -w), where + ": its thrower lands within her sides, never on her outer planking's lip ("
                    + land[0] + ", her half width " + t.halfWidth(land[2], land[1]) + ")");
                double x = from[0];
                double y = 0.2;
                double z = from[1];
                boolean ground = true;
                int phase = com.hexhaki.piece.fleet.Boarding.RISING;
                double[] v = new double[3];
                double lowest = y;
                double risen = y;
                boolean cameDown = false;
                int tick = 0;
                for (; tick < com.hexhaki.piece.fleet.Boarding.PULL_TICKS && phase != com.hexhaki.piece.fleet.Boarding.THERE; tick++) {
                    phase = com.hexhaki.piece.fleet.Boarding.pull(new double[] {x, y, z}, over, land, phase, v);
                    if (phase == com.hexhaki.piece.fleet.Boarding.THERE) {
                        break;
                    }
                    solver.move(t, x, y, z, w, h, v[0], v[1], v[2], ground, com.hexhaki.piece.fleet.DeckNav.STEP, r);
                    x += r.dx;
                    y += r.dy;
                    z += r.dz;
                    ground = r.landed;
                    lowest = Math.min(lowest, y);
                    if (phase == com.hexhaki.piece.fleet.Boarding.RISING) {
                        Check.that(y >= risen - 1e-6, where + ": it only rises toward her rail (" + y + " after " + risen + ")");
                        risen = y;
                    } else {
                        cameDown = true;
                    }
                    Check.that(solver.penetration(t, x, y, z, w, h) < 0.02, where + ": never inside her (tick " + tick + ")");
                }
                Check.that(phase == com.hexhaki.piece.fleet.Boarding.THERE, where + String.format(java.util.Locale.ROOT,
                    ": drawn onto her deck in time (at %.2f %.2f %.2f after %d ticks, phase %d, to %.2f %.2f %.2f)", x, y, z, tick, phase, land[0], land[1], land[2]));
                Check.that(cameDown && lowest >= 0.0, where + ": never into the sea (lowest " + lowest + ")");
                // let go: her deck takes them
                double vy = 0.0;
                for (int k = 0; k < 20; k++) {
                    vy = (vy - 0.08) * 0.98;
                    solver.move(t, x, y, z, w, h, 0.0, vy, 0.0, ground, com.hexhaki.piece.fleet.DeckNav.STEP, r);
                    x += r.dx;
                    y += r.dy;
                    z += r.dz;
                    ground = r.landed;
                    if (r.landed) {
                        vy = 0.0;
                    }
                }
                Check.that(ground && Math.abs(y - land[1]) < 0.35, where + ": standing on her deck (" + y + ", her floor " + land[1] + ")");
            }
            // misses: over her (above her rails' band) and open water beside her
            Check.that(com.hexhaki.piece.fleet.Boarding.hit(t, new double[] {half + 12.0, t.deckY + 6.0, 0.0},
                new double[] {-half - 12.0, t.deckY + 6.0, 0.0}, 0.2) == null, id + ": a throw over her misses her");
            Check.that(com.hexhaki.piece.fleet.Boarding.hit(t, new double[] {half + 12.0, 1.0, 0.0},
                new double[] {half + 2.0, 0.5, t.maxZ + 6.0}, 0.2) == null, id + ": a throw at open water misses her");
        }
    }

    /**
     * 5.8.0 (THE FLEET in multiplayer, its second part): the boarding hook bitten into a ship under way, faster than she can sail and
     * turning harder than she can turn (her fastest is a topsail on her fastest hull: 0.12 x root 1.16 x 1.1 since 6.0.8, about 0.14 blocks a tick, and 0.45 here;
     * her hardest turn 1.2 degrees x 1.1 a tick), each way, and slowly astern. Its thrower is drawn in exactly as
     * client/fleet/BoardingClient draws them, once she has sailed and carried whoever is aboard (client/fleet/FleetClient's tick start):
     * fleet/Boarding.follow, on her, given up when no nearer for its STALLED ticks (a snag); their way through her own collision
     * (DeckTests' body, fleet/DeckMover), carried by her once aboard (DeckTests.shipsTick), still or holding ahead (their own input added
     * as the game adds it). Every throw: never inside her, never into the sea, never snagged, on her deck within Boarding.PULL_TICKS; let
     * go, standing on her deck and carried with her. (Measured in the world, as before 5.8.0, the point over her rail sailed on more than
     * Boarding.ARRIVE a tick on a ship at her fastest: never reached, its thrower hung there till let go into the sea.)
     */
    static void boardingUnderWay() throws Exception {
        double[][] motions = {{0.45, 0.0, 0.04}, {0.45, 1.4, 0.04}, {0.45, -1.4, 0.04}, {0.1, 0.4, 0.0}, {-0.07, -0.4, 0.0}};
        int stalled = 15; // client/fleet/BoardingClient.STALLED
        int runs = 0;
        int longest = 0;
        int hung = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            com.hexhaki.piece.fleet.DeckNav nav = com.hexhaki.piece.fleet.DeckNav.build(t);
            DeckSolver solver = new DeckSolver();
            double half = t.halfWidth(0.0, t.deckY - 1.0);
            double quarter = t.maxZ * 0.55;
            double halfQ = Math.max(0.5, t.halfWidth(quarter, t.deckY - 1.0));
            // the throws of boarding(): {start x, start z, aim x, aim z}, aimed at her middle line a block under her deck
            double[][] throwsFrom = {
                {half + 12.0, 0.0, 0.0, 0.0}, {-half - 12.0, 0.0, 0.0, 0.0}, {halfQ + 10.0, quarter, 0.0, quarter},
                {0.0, t.maxZ + 12.0, 0.0, t.maxZ - 1.5}, {0.0, t.minZ - 12.0, 0.0, t.minZ + 1.5}};
            for (double[] from : throwsFrom) {
                double[] eye = {from[0], 0.2 + 1.62, from[1]};
                double[] aim = {from[2], t.deckY - 1.0, from[3]};
                double[] far = {eye[0] + (aim[0] - eye[0]) * 2.0, eye[1] + (aim[1] - eye[1]) * 2.0, eye[2] + (aim[2] - eye[2]) * 2.0};
                double[] bit = com.hexhaki.piece.fleet.Boarding.hit(t, eye, far, 0.2);
                double[] land = com.hexhaki.piece.fleet.Boarding.landing(t, nav, solver, bit);
                double[] overHers = com.hexhaki.piece.fleet.Boarding.over(t, bit, land);
                for (double[] m : motions) {
                    for (boolean pressing : new boolean[] {false, true}) {
                        String where = String.format(java.util.Locale.ROOT, "%s under way (%.2f a tick, turning %.1f) from (%.1f, %.1f)%s", id,
                            m[0], m[1], from[0], from[1], pressing ? ", holding ahead" : "");
                        DeckTests.Ship s = new DeckTests.Ship(t, 1, 40.0, 62.9, -25.0, 33.0);
                        s.speed = m[0];
                        s.turn = m[1];
                        s.heave = m[2];
                        DeckTests.Ship[] ships = {s};
                        DeckTests.Body b = DeckTests.player();
                        DeckTests.Body[] bodies = {b};
                        double[] w = new double[3];
                        s.now.toWorld(from[0], 0.2, from[1], w);
                        b.x = w[0];
                        b.y = w[1];
                        b.z = w[2];
                        b.yaw = Math.toDegrees(s.now.yaw) + (from[0] > 0.0 ? 90.0 : from[0] < 0.0 ? -90.0 : from[1] > 0.0 ? 180.0 : 0.0);
                        double[] v = new double[4];
                        double[] l = new double[3];
                        int phase = com.hexhaki.piece.fleet.Boarding.RISING;
                        double best = Double.MAX_VALUE;
                        int stall = 0;
                        double lowest = Double.MAX_VALUE;
                        int tick = 0;
                        for (; tick <= com.hexhaki.piece.fleet.Boarding.PULL_TICKS; tick++) {
                            DeckTests.shipsTick(ships, bodies);
                            boolean carried = b.aboard == s.id;
                            s.before.toLocal(b.x, b.y, b.z, l);
                            if (!carried && com.hexhaki.piece.fleet.Boarding.near(t, l[0], l[1], l[2])) {
                                // on her rope near her, as their client told it at its tick's end: on her word, carried with her
                                Frame.carry(s.before, s.now, b.x, b.y, b.z, l, w);
                                b.x = w[0];
                                b.y = w[1];
                                b.z = w[2];
                                b.yaw += Frame.turnDegrees(s.before, s.now);
                                carried = true;
                                hung++;
                            }
                            int was = phase;
                            phase = com.hexhaki.piece.fleet.Boarding.follow(s.before, s.now, carried, b.x, b.y, b.z, overHers, land, phase, v);
                            if (phase == com.hexhaki.piece.fleet.Boarding.THERE) {
                                break;
                            }
                            if (phase != was) {
                                best = Double.MAX_VALUE;
                                stall = 0;
                            }
                            if (v[3] < best - 0.05) {
                                best = v[3];
                                stall = 0;
                            } else {
                                stall++;
                            }
                            Check.that(stall <= stalled, where + ": snagged (no nearer for " + stall + " ticks, phase " + phase + ", tick " + tick + ")");
                            b.vx = v[0];
                            b.vy = v[1];
                            b.vz = v[2];
                            DeckTests.bodyTick(b, ships, pressing ? 1 : 0, 0, false, false);
                            DeckTests.sound(b, ships, where + " tick " + tick, false);
                            s.now.toLocal(b.x, b.y, b.z, l);
                            lowest = Math.min(lowest, l[1]);
                        }
                        Check.that(phase == com.hexhaki.piece.fleet.Boarding.THERE, where + ": drawn onto her deck in time (" + tick + " ticks, phase "
                            + phase + ")");
                        Check.that(lowest >= 0.0, where + ": never into the sea (lowest " + lowest + " in her frame)");
                        longest = Math.max(longest, tick);
                        // let go: her deck takes them, and she carries them
                        DeckTests.run(ships, bodies, new DeckTests.Input[] {DeckTests.STILL}, 40, true, where + ", let go");
                        s.now.toLocal(b.x, b.y, b.z, l);
                        Check.that(b.aboard == 1 && b.onGround && Math.abs(l[1] - land[1]) < 0.35,
                            where + ": standing on her deck, carried (" + l[1] + ", her floor " + land[1] + ", aboard " + b.aboard + ")");
                        runs++;
                    }
                }
            }
        }
        Check.that(runs == ShipTypes.IDS.length * 5 * motions.length * 2, "every throw at every ship under way: " + runs);
        Check.that(longest < com.hexhaki.piece.fleet.Boarding.PULL_TICKS, "the longest pull under way: " + longest + " ticks");
        Check.that(hung > runs, "near her, on her rope, carried with her (" + hung + " ticks of " + runs + " pulls)");
    }

    /**
     * 5.4.9 (a trade up to the bigger hull loses nothing aboard): every hull's trade up to her next (fleet/Shipwright.carry, the plan
     * server/ShipyardServer.upgrade follows), fitted in every slot she has and furnished as the showroom. Every slot is kept on the new
     * hull (the same kind) or given back, never both nor neither; every piece is moved to a place of its own or given back (two on one
     * place would bury a chest's contents under another's); no piece's place is the name of a kept slot (their chests are kept by name);
     * the bigger hull takes all her furniture. 1.8.7: the same into every other hull of her size (fleet/Shipyard.designs, what
     * server/ShipyardServer.design makes her into), whose furniture without room comes back into the pack.
     */
    static void upgradeKeepsAll() throws Exception {
        int lines = 0;
        int made = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            if (t.bare.upgradeTo != null) {
                com.hexhaki.piece.fleet.Shipwright.Carry plan = carried(t, load(t.bare.upgradeTo));
                Check.that(plan.back().isEmpty(), id + " -> " + t.bare.upgradeTo + ": her bigger hull takes all her furniture; given back: "
                    + plan.back());
                // the Clover grown into the Grand Clover: her own decks, so that nothing aboard her is moved at all
                Check.that(!load(t.bare.upgradeTo).sameDecks(t.bare) || plan.moves().entrySet().stream().allMatch(e -> e.getKey().equals(e.getValue())),
                    id + " -> " + t.bare.upgradeTo + ": the same decks, everything where it stood");
                lines++;
            }
            for (String to : com.hexhaki.piece.fleet.Shipyard.designs(t)) {
                long at = System.nanoTime();
                com.hexhaki.piece.fleet.Shipwright.Carry plan = carried(t, load(to));
                Check.that(plan.back().size() <= plan.moves().size() / 3, id + " made a " + to + ": most of her furniture has a place aboard her ("
                    + plan.back().size() + " pieces back, " + plan.moves().size() + " kept)");
                System.out.println("FleetTests.upgradeKeepsAll: " + id + " made a " + to + ": " + plan.kept().size() + " guns kept, "
                    + plan.returned().size() + " back; " + plan.moves().size() + " pieces of furniture kept, " + plan.back().size() + " back, in "
                    + (System.nanoTime() - at) / 1000000L + " ms");
                made++;
            }
        }
        Check.that(lines >= 7 && made == 30, "every trade-up and every design checked: " + lines + ", " + made);
    }

    /** What goes where when {@code t}, fitted in every slot and furnished as the showroom, becomes {@code next}: nothing lost, nothing twice. */
    static com.hexhaki.piece.fleet.Shipwright.Carry carried(ShipType t, ShipType next) throws Exception {
        String line = t.id + " -> " + next.id;
        java.util.List<String> installed = new java.util.ArrayList<>();
        for (ShipType.Slot slot : t.bare.slots) {
            installed.add(slot.socket());
        }
        Map<String, String> show = com.hexhaki.piece.fleet.Dockyard.showroom(t.id, null);
        com.hexhaki.piece.fleet.Shipwright.Carry plan = com.hexhaki.piece.fleet.Shipwright.carry(t.bare, next, installed,
            com.hexhaki.piece.fleet.Dockyard.rooms(t.id), show, Map.of(), com.hexhaki.piece.fleet.Dockyard.rooms(next.id));
        java.util.Set<String> slots = new java.util.HashSet<>(plan.kept());
        java.util.Set<String> all = new java.util.HashSet<>(plan.kept());
        all.addAll(plan.returned());
        Check.that(all.size() == installed.size() && plan.kept().size() + plan.returned().size() == installed.size()
            && all.containsAll(installed), line + ": every slot of hers kept or given back, once: " + plan.kept() + " / " + plan.returned());
        for (String socket : plan.kept()) {
            Check.that(next.slot(socket) != null && next.slot(socket).kind().equals(t.bare.slot(socket).kind()),
                line + ": " + socket + " kept as the same kind");
        }
        java.util.Set<String> pieces = new java.util.HashSet<>(plan.moves().keySet());
        pieces.addAll(plan.back());
        Check.that(pieces.equals(show.keySet()) && plan.moves().size() + plan.back().size() == show.size(),
            line + ": every piece of her furniture moved or given back, once (" + plan.moves().size() + " moved, " + plan.back().size()
                + " back of " + show.size() + ")");
        java.util.Set<String> places = new java.util.HashSet<>(plan.moves().values());
        Check.that(places.size() == plan.moves().size() && plan.into().size() == plan.moves().size(),
            line + ": no two pieces on one place");
        for (Map.Entry<String, String> e : plan.moves().entrySet()) {
            Check.that(show.get(e.getKey()).equals(plan.into().get(e.getValue())), line + ": the " + show.get(e.getKey()) + " is itself at "
                + e.getValue());
            Check.that(!slots.contains(e.getValue()), line + ": the " + show.get(e.getKey()) + "'s place is no kept slot's name");
        }
        return plan;
    }

    /**
     * 7.1.9: what the ships are built from (fleet/ShipParts, data/hexhaki/ship_parts.json): every ship takes her line's hull, a mast for each
     * she has, a helm, an anchor and her side's banner, and more gold the bigger she is; the crafting table's own recipes are exactly the
     * list's, no two alike (nor mirrored: the table takes a recipe either way round), each told to the recipe book; trading up takes the
     * bigger hull and the parts she carries more of; a finished ship in the pack is launched instead of built.
     */
    static void parts(ShipType sloop, ShipType brig) throws Exception {
        java.util.Set<String> shapes = new java.util.HashSet<>();
        java.util.Map<String, String> files = new java.util.TreeMap<>();
        for (com.hexhaki.piece.fleet.ShipParts.Made p : com.hexhaki.piece.fleet.ShipParts.parts()) {
            files.put(p.id(), "hexhaki:" + p.id());
            java.nio.file.Path icon = java.nio.file.Path.of("src/main/resources/assets/hexhaki/textures/item/fleet/" + p.id() + ".png");
            Check.that(java.nio.file.Files.exists(icon) && java.nio.file.Files.exists(java.nio.file.Path.of(
                "src/main/resources/assets/hexhaki/models/item/" + p.id() + ".json")), p.id() + " has its icon and its model");
            Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"))
                .contains("\"item.hexhaki." + p.id() + "\": \"" + p.name() + "\""), p.id() + " has its name");
        }
        for (String id : ShipTypes.IDS) {
            files.put("fleet_" + id, com.hexhaki.piece.fleet.ShipParts.item(id));
        }
        for (Map.Entry<String, String> e : files.entrySet()) {
            Map<?, ?> made = (Map<?, ?>) com.hexhaki.piece.fleet.MiniJson.parse(java.nio.file.Files.readString(
                java.nio.file.Path.of("src/main/resources/data/hexhaki/recipes/ships/" + e.getKey() + ".json")));
            Check.that("minecraft:crafting_shaped".equals(made.get("type")) && e.getValue().equals(((Map<?, ?>) made.get("result")).get("item")),
                e.getKey() + ": a shaped recipe for " + e.getValue());
            String[] grid = new String[9];
            java.util.Arrays.fill(grid, "");
            java.util.List<?> rows = (java.util.List<?>) made.get("pattern");
            for (int y = 0; y < rows.size(); y++) {
                String row = (String) rows.get(y);
                for (int x = 0; x < row.length(); x++) {
                    if (row.charAt(x) != ' ') {
                        Map<?, ?> in = (Map<?, ?>) ((Map<?, ?>) made.get("key")).get(String.valueOf(row.charAt(x)));
                        grid[y * 3 + x] = in.containsKey("tag") ? "#" + in.get("tag") : (String) in.get("item");
                    }
                }
            }
            Check.that(java.util.Arrays.equals(grid, com.hexhaki.piece.fleet.ShipParts.grid(e.getValue())), e.getKey()
                + ": the crafting table's recipe is the counter's");
            String[] mirrored = {grid[2], grid[1], grid[0], grid[5], grid[4], grid[3], grid[8], grid[7], grid[6]};
            Check.that(!shapes.contains(String.join(",", grid)) && !shapes.contains(String.join(",", mirrored)), e.getKey() + ": no other's recipe");
            shapes.add(String.join(",", grid));
            Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/data/hexhaki/advancements/recipes/ships/"
                + e.getKey() + ".json")).contains("hexhaki:ships/" + e.getKey()), e.getKey() + ": told to the recipe book");
        }
        try (java.util.stream.Stream<java.nio.file.Path> all = java.nio.file.Files.list(java.nio.file.Path.of("src/main/resources/data/hexhaki/recipes/ships"))) {
            Check.that(all.count() == files.size(), "and no recipe beside the list's");
        }
        for (int i = 0; i < com.hexhaki.piece.fleet.Shipyard.hulls().size(); i++) {
            ShipType t = load(com.hexhaki.piece.fleet.Shipyard.hulls().get(i));
            java.util.Map<String, Integer> takes = new java.util.HashMap<>();
            for (com.hexhaki.piece.fleet.Shipwright.Part p : com.hexhaki.piece.fleet.ShipParts.cost(com.hexhaki.piece.fleet.ShipParts.item(t.id))) {
                takes.put(p.material(), p.count());
            }
            String hull = com.hexhaki.piece.fleet.ShipParts.hull(t.id);
            Check.that(hull.endsWith(t.tier == 1 ? "sloop" : t.tier == 2 ? "brig" : "flagship") && takes.get(hull) == 1, t.name + ": her hull, " + hull);
            Check.that(takes.getOrDefault("hexhaki:ship_mast", 0) == t.tier && takes.get("hexhaki:ship_wheel") == 1 && takes.get("hexhaki:ship_anchor") == 1
                && takes.get("hexhaki:ship_sail") >= 1, t.name + ": a mast for each she carries, sails, a helm, an anchor: " + takes);
            Check.that(takes.containsKey(t.design ? Map.of("clover", "minecraft:emerald", "grand_clover", "minecraft:emerald_block",
                "crownwake", "minecraft:gold_block").getOrDefault(t.id,
                "minecraft:feather") : "pirate".equals(t.side) ? "minecraft:black_banner" : "minecraft:white_banner"), t.name
                + ": her side's banner, a design's own token: " + takes);
            int blocks = 0;
            for (com.hexhaki.piece.fleet.Shipwright.Part p : com.hexhaki.piece.fleet.ShipParts.raw(com.hexhaki.piece.fleet.ShipParts.item(t.id))) {
                Check.that(!p.material().startsWith("hexhaki:"), t.name + ": from the raw materials up");
                blocks += "minecraft:gold_block".equals(p.material()) ? p.count() : 0;
            }
            Check.that(blocks == new int[] {1, 3, 6}[t.tier - 1] + (t.id.equals("crownwake") ? 1 : 0), t.name
                + ": more blocks of gold the bigger she is: " + blocks);
        }
        java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> up = com.hexhaki.piece.fleet.Shipyard.tradeUp(sloop, brig);
        Check.that(up.equals(java.util.List.of(new com.hexhaki.piece.fleet.Shipwright.Part("hexhaki:ship_hull_brig", 1),
            new com.hexhaki.piece.fleet.Shipwright.Part("hexhaki:ship_mast", 1), new com.hexhaki.piece.fleet.Shipwright.Part("hexhaki:ship_sail", 1))),
            "a sloop traded up: a brig hull, one more mast, one more sail: " + up);
        Check.that(com.hexhaki.piece.fleet.Shipyard.tradeUp(brig, load("vermilion_wyrm")).equals(java.util.List.of(
            new com.hexhaki.piece.fleet.Shipwright.Part("hexhaki:ship_hull_flagship", 1), new com.hexhaki.piece.fleet.Shipwright.Part("hexhaki:ship_mast", 1))),
            "a brig: a flagship hull and one more mast");
        Check.that(com.hexhaki.piece.fleet.Shipyard.build("pirate_brig", m -> m.equals("hexhaki:fleet_pirate_brig") ? 1 : 64).equals(
            java.util.List.of(new com.hexhaki.piece.fleet.Shipwright.Part("hexhaki:fleet_pirate_brig", 1))), "a finished ship is launched, no part taken");
        Check.that(com.hexhaki.piece.fleet.Shipyard.build("pirate_brig", m -> 0).size() == 7
            && !com.hexhaki.piece.fleet.Shipyard.covered(com.hexhaki.piece.fleet.Shipyard.build("pirate_brig", m -> 0), m -> 0), "else her parts, all of them");
        Check.that("2 masts".equals(com.hexhaki.piece.fleet.Shipwright.materialName("hexhaki:ship_mast", 2))
            && "1 brig hull".equals(com.hexhaki.piece.fleet.Shipwright.materialName("hexhaki:ship_hull_brig", 1))
            && "4 string".equals(com.hexhaki.piece.fleet.Shipwright.materialName("minecraft:string", 4)), "the parts by name");
    }

    /**
     * 1.8.7: the captains' designs: made of any other hull of their size and into any; never one of the sea's own ships (fleet/SeaShips.hull
     * gives each side its own hull in every size, and it stays the one it was); the sockets her guns stand on as the hulls of her side
     * name them, so a gun fitted goes across; her carvings another hull's, moved to her bow; she can be traded up as any of her size.
     */
    static void designs() throws Exception {
        java.util.Set<String> designs = new java.util.TreeSet<>();
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            java.util.List<String> others = com.hexhaki.piece.fleet.Shipyard.designs(t);
            Check.that(!others.contains(id) && others.size() == (t.tier == 1 ? 2 : 3), id + ": every other hull of her size: " + others);
            for (String to : others) {
                Check.that(com.hexhaki.piece.fleet.Shipyard.designs(load(to)).contains(id), id + ": and back from the " + to);
            }
            if (!t.design) {
                Check.that(t.carvings.equals(id) && t.carvingAt[0] == 0.0 && t.carvingAt[1] == 0.0 && t.carvingAt[2] == 0.0, id
                    + ": her own carvings, where they are");
                continue;
            }
            designs.add(id);
            ShipType base = load(t.carvings);
            Check.that(!base.design && base.side.equals(t.side) && t.carvingAt[0] == 0.0 && t.carvings.equals(load(t.decksOf).carvings)
                && load(t.decksOf).tier == base.tier && t.decksOf.equals(load(t.decksOf).decksOf), id + ": the carvings of the " + base.id);
            base = load(SeaShips.hull(true, t.tier)); // her guns: a hull's of her size
            java.util.Set<String> mine = new java.util.TreeSet<>();
            java.util.Set<String> hers = new java.util.TreeSet<>();
            t.slots.forEach(s -> mine.add(s.socket() + s.kind()));
            base.slots.forEach(s -> hers.add(s.socket() + s.kind()));
            Check.that(hers.containsAll(mine) && mine.size() >= 2, id + ": her guns' places by the same names as the " + base.id + "'s: " + mine);
            Check.that((t.upgradeTo == null) == (base.upgradeTo == null) && (t.upgradeTo == null || load(t.upgradeTo).tier == t.tier + 1), id
                + ": traded up as any of her size: " + t.upgradeTo);
            ShipType fitted = outfits(t);
            Check.that(fitted.design && fitted.carvings.equals(t.carvings) && fitted.carvingAt == t.carvingAt, id + ": fitted, still herself");
        }
        Check.that(designs.equals(java.util.Set.of("pipit", "clover", "kestrel", "crownwake", "grand_clover")), "the five designs: " + designs);
        for (int tier = 1; tier <= com.hexhaki.piece.fleet.Shipyard.SIZES; tier++) {
            Check.that(SeaShips.hull(true, tier).equals(new String[] {"cinderfin_sloop", "pirate_brig", "vermilion_wyrm"}[tier - 1])
                && SeaShips.hull(false, tier).equals(new String[] {"tern_patrol_cutter", "marine_patrol_brig", "g8_breakwater"}[tier - 1]),
                "the sea's own ships of size " + tier + ": never a design");
        }
        Check.that(SeaShips.hull(true, 4) == null, "and no hull of a size there is none of");
        java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> small = com.hexhaki.piece.fleet.Shipwright.design(load("pipit"));
        java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> big = com.hexhaki.piece.fleet.Shipwright.design(load("crownwake"));
        for (int i = 0; i < small.size(); i++) {
            Check.that(big.get(i).count() > small.get(i).count(), "a bigger hull takes more to make into another");
        }
    }

    /**
     * The shipwright's yard: every hull of both lines on the counter and what each is built from ({@link #parts}); her facts are the pack's
     * (the sloop: 18 blocks, 4 seats, 2 mounts, one mast; 5.1.9: her 4 thwarts); the berth is looked for nearest first, her bow away from
     * the shipwright; a shipwright asked about ships opens the counter (and only a shipwright offers it); the villages' shipwright look is
     * the trade's.
     */
    static void shipyard() throws Exception {
        for (String id : ShipTypes.IDS) {
            load(id);
        }
        Check.that(com.hexhaki.piece.fleet.Shipyard.hulls().equals(java.util.List.of("cinderfin_sloop", "tern_patrol_cutter", "pipit",
            "pirate_brig", "marine_patrol_brig", "clover", "kestrel", "vermilion_wyrm", "g8_breakwater", "crownwake", "grand_clover")),
            "every hull is on the counter, size by size, the designs of a size after her sides' own: " + com.hexhaki.piece.fleet.Shipyard.hulls());
        designs();
        ShipType sloop = load("cinderfin_sloop");
        ShipType brig = load("pirate_brig");
        parts(sloop, brig);
        com.hexhaki.piece.fleet.Shipyard.Facts f = com.hexhaki.piece.fleet.Shipyard.facts(sloop, "working");
        // (5.1.9: her seats her four thwarts and her two places for a chair or a stool; 5.2.4: her floors and their squares, hers to furnish)
        Check.that(f.length() == 18 && f.seats() == 4 && f.mounts() == 2 && f.floors() == 2 && f.squares() > 400 && f.side().equals("pirate")
            && f.tier() == 1, "the sloop's facts: " + f);
        Check.that(f.sails().equals("Working rig, 1 mast") && f.handling().equals("2.4 blocks/s, turns 24\u00b0/s"), "her sails and handling: " + f);
        Check.that(com.hexhaki.piece.fleet.Shipyard.facts(sloop, "topsail").handling().startsWith("2.6"), "the topsail sails faster: "
            + com.hexhaki.piece.fleet.Shipyard.facts(sloop, "topsail").handling());
        Check.that(com.hexhaki.piece.fleet.Shipyard.facts(load("vermilion_wyrm"), "working").sails().endsWith("3 masts"), "the flagship: 3 masts");
        for (String id : ShipTypes.IDS) {
            double[] box = load(id).box();
            ShipType t = load(id);
            Check.that(box[4] >= t.maxY - 0.01 && box[1] <= t.minY + 0.5 && box[5] - box[2] >= t.maxZ - t.minZ - 0.5,
                id + ": her model's extent holds her (the counter frames her by it): " + java.util.Arrays.toString(box));
        }
        Check.that(sloop.box()[4] > 12.5, "the sloop's mast top is over 12.5 blocks (her solids stop at " + sloop.maxY + ")");
        java.util.List<int[]> order = com.hexhaki.piece.fleet.Shipyard.berthOrder(10, 2);
        Check.that(order.get(0)[0] == 0 && order.get(0)[1] == 0, "the berth: nearest first");
        int last = 0;
        for (int[] o : order) {
            int d = o[0] * o[0] + o[1] * o[1];
            Check.that(d >= last && d <= 100, "the berth's search goes outward, within its range");
            last = d;
        }
        double h = com.hexhaki.piece.fleet.Shipyard.headings(6, 0)[0];
        Check.near(-Math.sin(h), 1.0, 1e-9, "a berth east of the shipwright: her bow east (x)");
        Check.near(Math.cos(h), 0.0, 1e-9, "a berth east of the shipwright: her bow east (z)");
        // 6.8.4: an inland shipwright (a village at its island's heart) finds the shore along rays, out past BERTH_RANGE
        for (int r = 0; r < com.hexhaki.piece.fleet.Shipyard.SHORE_RAYS; r += 7) {
            java.util.List<int[]> ray = com.hexhaki.piece.fleet.Shipyard.ray(r);
            int[] first = ray.get(0);
            int[] end = ray.get(ray.size() - 1);
            Check.near(Math.hypot(first[0], first[1]), com.hexhaki.piece.fleet.Shipyard.BERTH_RANGE, 1.0, "a ray starts where the near search stops");
            Check.near(Math.hypot(end[0], end[1]), com.hexhaki.piece.fleet.Shipyard.SHORE_RANGE, 1.0, "a ray reaches SHORE_RANGE");
            double a = 2.0 * Math.PI * r / com.hexhaki.piece.fleet.Shipyard.SHORE_RAYS;
            Check.that(end[0] * Math.sin(a) + end[1] * Math.cos(a) > 0.99 * com.hexhaki.piece.fleet.Shipyard.SHORE_RANGE, "a ray runs on its heading");
        }
        // a village's square lies 94 to 180 blocks from the nearest water (seeds 1-3, 21 villages): the rays reach past it
        Check.that(com.hexhaki.piece.fleet.Shipyard.SHORE_RANGE >= 200, "the shore is looked for well past a village's dry ground");
        java.util.List<int[]> shores = com.hexhaki.piece.fleet.Shipyard.shores(java.util.List.of(new int[] {120, 0}, new int[] {60, 5},
            new int[] {62, 8}, new int[] {-70, 0}, new int[] {0, 90}, new int[] {0, -100}, new int[] {90, 90}, new int[] {-90, -90},
            new int[] {-100, 60}));
        Check.that(shores.size() == com.hexhaki.piece.fleet.Shipyard.SHORE_TRIES, "at most SHORE_TRIES shore points are tried");
        Check.that(shores.get(0)[0] == 60 && shores.get(1)[0] == -70, "the nearest shore first, a point close to one taken skipped");
        for (int i = 0; i < shores.size(); i++) {
            for (int j = 0; j < i; j++) {
                Check.that(Math.hypot(shores.get(i)[0] - shores.get(j)[0], shores.get(i)[1] - shores.get(j)[1])
                    >= com.hexhaki.piece.fleet.Shipyard.SHORE_APART, "shore points tried lie apart");
            }
        }
        String wright = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ShipwrightServer.java"));
        Check.that(wright.contains("Shipyard.shores(found)") && wright.contains("dockDistance(c, ship) <= Shipyard.DOCK")
            && wright.contains("double d = dockDistance(npc, s);"), "the berth falls back to the shore, and a ship at a berth is at the dock");
        Check.that(com.hexhaki.piece.npc.CivilianRules.lookOf(com.hexhaki.piece.npc.SeaTalk.Trade.SHIPWRIGHT) == 6,
            "the shipwright's look is 6 (tools/village3_build.py SHIPWRIGHT_LOOK)");
        Check.that(com.hexhaki.piece.npc.CivilianRules.trade(6) == com.hexhaki.piece.npc.SeaTalk.Trade.SHIPWRIGHT, "look 6 is a shipwright");
        for (com.hexhaki.piece.npc.SeaTalk.Trade trade0 : com.hexhaki.piece.npc.SeaTalk.Trade.values()) {
            com.hexhaki.piece.npc.SeaTalk.Context c = new com.hexhaki.piece.npc.SeaTalk.Context(com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN,
                com.hexhaki.piece.npc.SeaTalk.Temper.KIND, 0, false, "Tomas", 7, trade0, com.hexhaki.piece.Faction.PIRATE, 0, false, false, false, false, 0,
                false, false, false);
            boolean offered = com.hexhaki.piece.npc.SeaTalk.choices(c).contains(com.hexhaki.piece.npc.SeaTalk.Choice.SHIPYARD);
            Check.that(offered == (trade0 == com.hexhaki.piece.npc.SeaTalk.Trade.SHIPWRIGHT), trade0 + ": ships talked of only by a shipwright");
            if (offered) {
                Check.that(com.hexhaki.piece.npc.SeaTalk.choices(c).get(0) == com.hexhaki.piece.npc.SeaTalk.Choice.SHIPYARD, "and first");
                Check.that(com.hexhaki.piece.npc.SeaTalk.answer(c, com.hexhaki.piece.npc.SeaTalk.Choice.SHIPYARD).effect()
                    == com.hexhaki.piece.npc.SeaTalk.Effect.SHIPYARD, "the shipwright's answer opens the counter");
            }
        }
    }

    /**
     * 5.2.4 (her whole layout in squares, each piece taking one to three by its size, set anywhere, beds side by side; no fixed spots):
     * every floor of every hull is her squares; every piece at every square it fits on, every turn, is never set in
     * her solids (her walls, strakes, rails, stairs) and stands on her floor; a wall's piece hangs on her walls only, a floor's piece
     * never on a wall; she comes with nothing (her bench and stove to her buyer's hands); two beds side by side; a taken square and a
     * crowded one refused; Shift + left-click turns a piece in place; a place is aimed at from before it and never through a wall;
     * tabletop pieces only on their tables; a trade-up takes her furniture to the next hull piece by piece, the same hull keeps it.
     */
    static void furniture() throws Exception {
        String bench = com.hexhaki.piece.fleet.Dockyard.BENCH;
        String stove = com.hexhaki.piece.fleet.Dockyard.STOVE;
        String bedId = "captains_single_bed";
        String[] floorPieces = {bedId, stove, bench, "cedar_sea_chest", "stores_crate", "salon_side_table", "captains_runner", "gilded_library",
            "writing_desk", "navigation_table"};
        String[] hungPieces = {"framed_sea_chart", "life_ring", "hanging_pan_rack"};
        Map<String, String> none = Map.of();
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(id);
            Check.that(rooms != null && rooms.grid.floors.size() >= 2, id + " has her floors as squares");
            int fits = 0;
            int hung = 0;
            com.hexhaki.piece.fleet.DeckGrid.Floor lowest = rooms.grid.floors.get(0);
            for (com.hexhaki.piece.fleet.DeckGrid.Floor f : rooms.grid.floors) {
                lowest = f.y < lowest.y ? f : lowest;
                int[] g = gridBounds(rooms, f);
                int squares = 0;
                for (int gx = g[0]; gx <= g[2]; gx++) {
                    for (int gz = g[1]; gz <= g[3]; gz++) {
                        squares += rooms.grid.square(f, gx, gz) ? 1 : 0;
                    }
                }
                Check.that(squares >= 30, id + ": her " + f.name + " is " + squares + " squares");
                for (String pid : floorPieces) {
                    com.hexhaki.piece.fleet.Dockyard.Piece p = com.hexhaki.piece.fleet.Dockyard.piece(pid);
                    for (int turn = 0; turn < 4; turn++) {
                        int[] n = com.hexhaki.piece.fleet.DeckGrid.footprint(p.bounds(), turn);
                        for (int gx = g[0]; gx <= g[2]; gx++) {
                            for (int gz = g[1]; gz <= g[3]; gz++) {
                                String sid = com.hexhaki.piece.fleet.Dockyard.floorSocket(f.index, com.hexhaki.piece.fleet.DeckGrid.snap((gx + 0.5) * 0.5, n[0]),
                                    com.hexhaki.piece.fleet.DeckGrid.snap((gz + 0.5) * 0.5, n[1]), turn);
                                if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, none, sid, pid) != null) {
                                    continue;
                                }
                                fits++;
                                com.hexhaki.piece.fleet.Dockyard.Socket s = rooms.socket(none, sid, pid);
                                com.hexhaki.piece.fleet.Prism solid = com.hexhaki.piece.fleet.Dockyard.solid(s, p);
                                String clash = solid == null ? null : clash(t, solid); // (a rug: no solid of its own)
                                Check.that(clash == null, id + ": a " + pid + " at " + sid + " is set in her " + clash);
                                double under = floorUnder(t, s.x(), s.y() + 0.05, s.z());
                                Check.that(s.y() - under <= 0.36 && s.y() >= under - 0.03, id + ": a " + pid + " at " + sid + " stands on her floor ("
                                    + s.y() + " over her deck's " + under + ")");
                            }
                        }
                    }
                }
                for (String pid : hungPieces) {
                    com.hexhaki.piece.fleet.Dockyard.Piece p = com.hexhaki.piece.fleet.Dockyard.piece(pid);
                    int n = com.hexhaki.piece.fleet.DeckGrid.squares(p.width());
                    for (int side = 0; side < 4; side++) {
                        boolean alongX = com.hexhaki.piece.fleet.DeckGrid.DIRS[side][1] != 0;
                        for (int gx = g[0]; gx <= g[2]; gx++) {
                            for (int gz = g[1]; gz <= g[3]; gz++) {
                                double mx = (gx + 0.5) * 0.5;
                                double mz = (gz + 0.5) * 0.5;
                                String sid = com.hexhaki.piece.fleet.Dockyard.wallSocket(f.index, com.hexhaki.piece.fleet.DeckGrid.snap(mx, alongX ? n : 1),
                                    com.hexhaki.piece.fleet.DeckGrid.snap(mz, alongX ? 1 : n), side);
                                if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, none, sid, pid) != null) {
                                    continue;
                                }
                                hung++;
                                com.hexhaki.piece.fleet.Dockyard.Socket s = rooms.socket(none, sid, pid);
                                // flush on her wall, its back toward it (a quarter turn), over her floor
                                Check.that(Math.abs(Math.IEEEremainder(s.yaw(), 90.0)) < 1e-6 && s.y() > f.y + 0.5 && s.y() < f.y + 2.5,
                                    id + ": a " + pid + " at " + sid + " hangs on her wall over her " + f.name + " (" + s.y() + ", yaw " + s.yaw() + ")");
                                String floorAt = com.hexhaki.piece.fleet.Dockyard.floorSocket(f.index, com.hexhaki.piece.fleet.DeckGrid.snap(mx, 1),
                                    com.hexhaki.piece.fleet.DeckGrid.snap(mz, 1), 0);
                                Check.that(com.hexhaki.piece.fleet.Dockyard.refused(rooms, none, floorAt, pid) != null, id + ": a " + pid + " never stands on her floor");
                            }
                        }
                    }
                }
            }
            Check.that(fits > 300 && hung > 20, id + ": " + fits + " floor places and " + hung + " wall places looked at");
            // she comes with nothing: her bench and stove come to her buyer's hands (Shipyard), set by hand where they like
            double cx = lowest.x0 + lowest.w / (double) rooms.grid.res * 0.5;
            double cz = lowest.z0 + lowest.h / (double) rooms.grid.res * 0.5;
            String stoveAt = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, none, stove, cx, lowest.y, cz, 0, lowest.name);
            Check.that(stoveAt != null && rooms.floorOf(stoveAt) == lowest, id + ": a stove fits on her " + lowest.name + ": " + stoveAt);
            Check.that(com.hexhaki.piece.fleet.Dockyard.refused(rooms, none, com.hexhaki.piece.fleet.Dockyard.wallSocket(lowest.index, 0, 0, 0), stove) != null,
                id + ": a stove never hangs on a wall");
            // aimed at from before it, within reach: its place, then the piece placed there
            com.hexhaki.piece.fleet.Dockyard.Socket s = rooms.socket(none, stoveAt, stove);
            com.hexhaki.piece.fleet.Dockyard.Piece p = com.hexhaki.piece.fleet.Dockyard.piece(stove);
            double[] m = com.hexhaki.piece.fleet.Dockyard.middle(s, p);
            double yaw = Math.toRadians(s.yaw());
            double fx = -Math.sin(yaw);
            double fz = -Math.cos(yaw);
            double half = (p.bounds()[5] - p.bounds()[2]) * 0.5;
            double[] eye = {m[0] + fx * (half + 1.0), s.floorY() + 1.62, m[2] + fz * (half + 1.0)};
            double[] floorLook = unit(m[0] - eye[0], s.y() - eye[1], m[2] - eye[2]);
            int facing = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(floorLook[0], floorLook[2])) / 90.0), 4);
            int stoveTurn = Math.floorMod((int) Math.round(s.yaw() / 90.0), 4);
            String aimed = com.hexhaki.piece.fleet.Dockyard.aimPlace(t, rooms, none, stove, Math.floorMod(stoveTurn - facing, 4), eye, floorLook);
            Check.that(stoveAt.equals(aimed), id + ": the stove's place aimed at from before it: " + aimed + " (" + stoveAt + ")");
            Check.that(facing == stoveTurn, id + ": set as one faces it, its front toward one (turn " + facing + " of " + stoveTurn + ")");
            Map<String, String> one = Map.of(stoveAt, stove);
            ShipType fitted = ShipTypes.fitted(t, java.util.List.of(), one);
            double[] look = unit(m[0] - eye[0], m[1] - eye[1], m[2] - eye[2]);
            com.hexhaki.piece.fleet.Dockyard.Aim aim = com.hexhaki.piece.fleet.Dockyard.aimPiece(fitted, rooms, one, eye, look);
            Check.that(aim != null && aim.socket().socket().equals(stoveAt), id + ": her stove aimed at");
            Check.that(fitted.solids.length == t.solids.length + 1, id + ": her stove is solid");
            Check.that(com.hexhaki.piece.fleet.Dockyard.refused(rooms, one, stoveAt, bench).startsWith("Taken"), id + ": its square is taken");
            String benchAt = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, one, bench, s.x(), s.y(), s.z(), 0, lowest.name);
            Check.that(benchAt != null && !benchAt.equals(stoveAt) && com.hexhaki.piece.fleet.Dockyard.refused(rooms, one, benchAt, bench) == null,
                id + ": her bench beside it: " + benchAt);
            // two beds side by side, touching (no square left between them): somewhere on her
            String pair = null;
            com.hexhaki.piece.fleet.Dockyard.Piece bed = com.hexhaki.piece.fleet.Dockyard.piece(bedId);
            for (com.hexhaki.piece.fleet.DeckGrid.Floor f : rooms.grid.floors) {
                int[] g = gridBounds(rooms, f);
                for (int gx = g[0]; gx <= g[2] && pair == null; gx++) {
                    for (int gz = g[1]; gz <= g[3] && pair == null; gz++) {
                        int[] n = com.hexhaki.piece.fleet.DeckGrid.footprint(bed.bounds(), 0);
                        int x4 = com.hexhaki.piece.fleet.DeckGrid.snap((gx + 0.5) * 0.5, n[0]);
                        int z4 = com.hexhaki.piece.fleet.DeckGrid.snap((gz + 0.5) * 0.5, n[1]);
                        String a = com.hexhaki.piece.fleet.Dockyard.floorSocket(f.index, x4, z4, 0);
                        String b = com.hexhaki.piece.fleet.Dockyard.floorSocket(f.index, x4 + n[0] * 2, z4, 0);
                        if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, none, a, bedId) == null
                            && com.hexhaki.piece.fleet.Dockyard.refused(rooms, Map.of(a, bedId), b, bedId) == null) {
                            pair = a;
                            double[] ea = rooms.socket(none, a, bedId).envelope();
                            double[] eb = rooms.socket(none, b, bedId).envelope();
                            Check.that(eb[0] - ea[3] < 0.1, id + ": two beds side by side, touching (" + (eb[0] - ea[3]) + " apart)");
                            String over = com.hexhaki.piece.fleet.Dockyard.floorSocket(f.index, x4 + 2, z4, 0);
                            String why = com.hexhaki.piece.fleet.Dockyard.refused(rooms, Map.of(a, bedId), over, bedId);
                            Check.that(why != null && why.startsWith("Too near"), id + ": a bed half on another refused: " + why);
                            String turned = com.hexhaki.piece.fleet.Dockyard.turned(rooms, Map.of(a, bedId), a, bedId);
                            Check.that(turned == null || com.hexhaki.piece.fleet.Dockyard.refused(rooms, Map.of(), turned, bedId) == null
                                && !turned.equals(a), id + ": turned in place where it fits: " + turned);
                        }
                    }
                }
            }
            Check.that(pair != null, id + ": two beds fit side by side");
            // the same hull again: every piece stays where it is
            Map<String, String> show = com.hexhaki.piece.fleet.Dockyard.showroom(id, null);
            Check.that(show.size() >= 8 && com.hexhaki.piece.fleet.Dockyard.valid(rooms, show).equals(show), id + ": the showroom set on her squares: " + show.size());
            for (Map.Entry<String, String> e : show.entrySet()) {
                Check.that(e.getKey().indexOf('^') > 0 || com.hexhaki.piece.fleet.Dockyard.refused(rooms, show, e.getKey(), e.getValue(), e.getKey()) == null,
                    id + ": the showroom's " + e.getValue() + " fits at " + e.getKey());
            }
            Map<String, String> into = new java.util.TreeMap<>();
            Map<String, String> moved = com.hexhaki.piece.fleet.Dockyard.moved(rooms, show, rooms, into);
            Check.that(moved.size() == show.size() && into.equals(show), id + ": all her pieces kept in their places");
            String ring = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, none, "life_ring", cx, lowest.y + 1.5, cz, 0, null);
            Check.that(ring != null && ring.startsWith("w"), id + ": a life ring finds a wall of hers: " + ring);
        }
        // never through a wall: the sloop's stove by her aft wall in her galley, from her aft salon behind it (5.2.7: her wall at the
        // foot of her stairs is gone; her aft wall's port panel runs from her side to her door, x -2.18 to 0.23)
        com.hexhaki.piece.fleet.Dockyard.Rooms sloop = com.hexhaki.piece.fleet.Dockyard.rooms("cinderfin_sloop");
        ShipType t = load("cinderfin_sloop");
        com.hexhaki.piece.fleet.Dockyard.Socket old = com.hexhaki.piece.fleet.Dockyard.legacy("cinderfin_sloop").socket("galley_oven_1");
        String ovenAt = com.hexhaki.piece.fleet.Dockyard.nearest(sloop, Map.of(), stove, -1.2, old.y(), 2.9, 2, null);
        com.hexhaki.piece.fleet.Dockyard.Socket oven = sloop.socket(Map.of(), ovenAt, stove);
        double[] m = com.hexhaki.piece.fleet.Dockyard.middle(oven, com.hexhaki.piece.fleet.Dockyard.piece(stove));
        Check.that(m[2] < 3.4 && m[2] > 1.5 && m[0] < -0.3, "her stove in her galley, before her aft wall's port panel: " + m[0] + ", " + m[2]);
        double[] behind = {m[0], oven.floorY() + 1.62, 4.4};
        String aim = com.hexhaki.piece.fleet.Dockyard.aimPlace(t, sloop, Map.of(), stove, 0, behind, unit(m[0] - behind[0], oven.y() - behind[1], m[2] - behind[2]));
        Check.that(aim == null || sloop.socket(Map.of(), aim, stove).z() > 3.6,
            "her galley's floor is never aimed at through her aft wall, only the foot of it on this side: " + aim);
        double[] before = {m[0] + 0.3, oven.floorY() + 1.62, 0.8};
        aim = com.hexhaki.piece.fleet.Dockyard.aimPlace(t, sloop, Map.of(), stove, 0, before, unit(m[0] - before[0], oven.y() - before[1], m[2] - before[2]));
        Check.that(aim != null && sloop.floorOf(aim) == sloop.floorOf(ovenAt), "from her galley it is: " + aim);
        // a tabletop piece only on its table, and taken up with it
        String table = "salon_side_table";
        String tableAt = com.hexhaki.piece.fleet.Dockyard.nearest(sloop, Map.of(), table, old.x(), old.y(), old.z(), 0, null);
        String teaAt = com.hexhaki.piece.fleet.Dockyard.topSocket(tableAt, 0);
        Check.that(com.hexhaki.piece.fleet.Dockyard.refused(sloop, Map.of(), teaAt, "tea_service") != null, "no tea service with no table under it");
        Check.that(com.hexhaki.piece.fleet.Dockyard.refused(sloop, Map.of(tableAt, table), teaAt, "tea_service") == null, "a tea service on its table");
        Check.that(com.hexhaki.piece.fleet.Dockyard.refused(sloop, Map.of(tableAt, table), teaAt, bench) != null, "no bench on a side table");
        Map<String, String> tea = Map.of(tableAt, table, teaAt, "tea_service");
        Check.that(com.hexhaki.piece.fleet.Dockyard.valid(sloop, tea).equals(tea), "a tea service on its table is kept");
        Check.that(com.hexhaki.piece.fleet.Dockyard.valid(sloop, Map.of(teaAt, "tea_service")).isEmpty(), "a tea service with no table is left out");
        Check.that(com.hexhaki.piece.fleet.Dockyard.onTop(tea, tableAt).equals(java.util.List.of(teaAt)), "the tea service goes with its table");
        com.hexhaki.piece.fleet.Dockyard.Socket cup = sloop.socket(tea, teaAt);
        com.hexhaki.piece.fleet.Dockyard.Socket under = sloop.socket(tea, tableAt);
        Check.that(cup != null && Math.abs(cup.y() - (under.y() + com.hexhaki.piece.fleet.Dockyard.piece(table).bounds()[4])) < 1e-9,
            "the tea service on the table's top");
        Check.that(com.hexhaki.piece.fleet.Dockyard.valid(sloop, Map.of("nowhere", table, "f99_0_0_0", table)).isEmpty(),
            "a place she does not have is left out");
        // a trade-up: the sloop's showroom into the brig, every piece found a place on her floor of the same name
        Map<String, String> show = com.hexhaki.piece.fleet.Dockyard.showroom("cinderfin_sloop", null);
        com.hexhaki.piece.fleet.Dockyard.Rooms brig = com.hexhaki.piece.fleet.Dockyard.rooms("pirate_brig");
        Map<String, String> into = new java.util.TreeMap<>();
        Map<String, String> moved = com.hexhaki.piece.fleet.Dockyard.moved(sloop, show, brig, into);
        Check.that(moved.size() == show.size() && into.size() == show.size(), "every piece of the sloop's found a place in the brig: " + moved.size() + " of " + show.size());
        for (Map.Entry<String, String> e : moved.entrySet()) {
            Check.that(show.get(e.getKey()).equals(into.get(e.getValue())), "the " + show.get(e.getKey()) + " went to " + e.getValue());
            Check.that(brig.floorOf(e.getValue()).name.equals(sloop.floorOf(e.getKey()).name), "the " + show.get(e.getKey()) + " on the brig's "
                + sloop.floorOf(e.getKey()).name + " too, at " + e.getValue());
        }
        Check.that(com.hexhaki.piece.fleet.Dockyard.valid(brig, into).equals(into), "all of it where it may stand (the tea on its table)");
        // the brig's showroom into the sloop: what finds no place is not in it (it is given back)
        Map<String, String> big = com.hexhaki.piece.fleet.Dockyard.showroom("pirate_brig", null);
        Map<String, String> small = new java.util.TreeMap<>();
        moved = com.hexhaki.piece.fleet.Dockyard.moved(brig, big, sloop, small);
        Check.that(moved.size() <= big.size() && moved.size() == small.size() && com.hexhaki.piece.fleet.Dockyard.valid(sloop, small).equals(small),
            "a smaller hull takes what it has room for (" + moved.size() + " of " + big.size() + ")");
        for (Map.Entry<String, String> e : small.entrySet()) {
            Check.that(e.getKey().indexOf('^') > 0 || com.hexhaki.piece.fleet.Dockyard.refused(sloop, small, e.getKey(), e.getValue(), e.getKey()) == null,
                "the brig's " + e.getValue() + " fits in the sloop at " + e.getKey());
        }
        // the words: what a right-click does, where a piece goes
        Check.that("Open the Cedar Sea Chest".equals(com.hexhaki.piece.fleet.Dockyard.verb(com.hexhaki.piece.fleet.Dockyard.piece("cedar_sea_chest")))
            && com.hexhaki.piece.fleet.Dockyard.verb(com.hexhaki.piece.fleet.Dockyard.piece("salon_side_table")) == null
            && com.hexhaki.piece.fleet.Dockyard.verb(com.hexhaki.piece.fleet.Dockyard.piece(bench)).equals("Use the Joiner's Bench"),
            "a chest opens, a side table does nothing, the bench is used");
        Check.that(com.hexhaki.piece.fleet.Dockyard.where(bedId).equals("3 × 6 squares of her floor")
            && com.hexhaki.piece.fleet.Dockyard.where("life_ring").startsWith("hangs on a wall of hers")
            && com.hexhaki.piece.fleet.Dockyard.where("tea_service").endsWith("or on a table or crate"),
            "where a piece goes: " + com.hexhaki.piece.fleet.Dockyard.where(bedId));
    }

    /**
     * 5.2.4 (her furniture sways with her hull, solid where set, as 5.2.3 did not have it): her furniture is drawn under her hull bone's own transform as GeckoLib draws the bone
     * (its offset, then Z, Y and X turns, then its scale, about her origin), and the aim's squares and ghost go through
     * ShipPose.swayed, that same transform; her hull bone pivots at her origin on every hull and it moves as she rides.
     */
    static void hullSway() throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            double[] pivot = t.pivots.get(ShipPose.HULL);
            Check.that(pivot != null && pivot[0] == 0.0 && pivot[1] == 0.0 && pivot[2] == 0.0, id + ": her hull bone pivots at her origin");
            ShipPose pose = new ShipPose(t, clips(id));
            boolean rocks = false;
            double[] out = new double[3];
            for (double sec = 0.0; sec < 9.0; sec += 0.37) {
                for (double sinking : new double[] {-1.0, 2.0}) {
                    double[] b = pose.compute(sec, 0.3, 1.0, 0.0, 0.0, new float[0], new float[0], new double[0], -1.0, sinking).get(ShipPose.HULL);
                    Check.that(b != null && b.length >= 9, id + ": her hull bone posed");
                    rocks |= Math.abs(b[0]) > 1e-4 || Math.abs(b[2]) > 1e-4 || Math.abs(b[4]) > 1e-3;
                    double[][] m = matrix(b);
                    for (double[] q : new double[][] {{1.3, 0.4, -2.1}, {-3.0, 2.2, 5.0}, {0.0, -0.8, 12.5}}) {
                        ShipPose.swayed(b, q[0], q[1], q[2], out);
                        for (int r = 0; r < 3; r++) {
                            double want = m[r][0] * q[0] + m[r][1] * q[1] + m[r][2] * q[2] + m[r][3];
                            Check.near(out[r], want, 1e-9, id + ": a piece at " + java.util.Arrays.toString(q) + " moves as her hull bone");
                        }
                    }
                }
            }
            Check.that(rocks, id + ": she rocks as she rides, and her furniture with her");
        }
    }

    /** A GeckoLib bone's transform as its renderer builds it: translate(-x/16, y/16, z/16), then Z, Y, X (right-handed), then scale. */
    static double[][] matrix(double[] b) {
        double[][] m = {{1, 0, 0, -b[3] / 16.0}, {0, 1, 0, b[4] / 16.0}, {0, 0, 1, b[5] / 16.0}, {0, 0, 0, 1}};
        double cz = Math.cos(b[2]);
        double sz = Math.sin(b[2]);
        double cy = Math.cos(b[1]);
        double sy = Math.sin(b[1]);
        double cx = Math.cos(b[0]);
        double sx = Math.sin(b[0]);
        m = mul(m, new double[][] {{cz, -sz, 0, 0}, {sz, cz, 0, 0}, {0, 0, 1, 0}, {0, 0, 0, 1}});
        m = mul(m, new double[][] {{cy, 0, sy, 0}, {0, 1, 0, 0}, {-sy, 0, cy, 0}, {0, 0, 0, 1}});
        m = mul(m, new double[][] {{1, 0, 0, 0}, {0, cx, -sx, 0}, {0, sx, cx, 0}, {0, 0, 0, 1}});
        return mul(m, new double[][] {{b[6], 0, 0, 0}, {0, b[7], 0, 0}, {0, 0, b[8], 0}, {0, 0, 0, 1}});
    }

    static double[][] mul(double[][] a, double[][] b) {
        double[][] r = new double[4][4];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                for (int k = 0; k < 4; k++) {
                    r[i][j] += a[i][k] * b[k][j];
                }
            }
        }
        return r;
    }

    /** The squares (min gx, gz, max gx, gz) about floor {@code f}'s raster. */
    static int[] gridBounds(com.hexhaki.piece.fleet.Dockyard.Rooms rooms, com.hexhaki.piece.fleet.DeckGrid.Floor f) {
        return new int[] {(int) Math.floor(f.x0 / 0.5), (int) Math.floor(f.z0 / 0.5), (int) Math.ceil((f.x0 + (double) f.w / rooms.grid.res) / 0.5),
            (int) Math.ceil((f.z0 + (double) f.h / rooms.grid.res) / 0.5)};
    }

    /**
     * 5.1.8/5.1.9 (seats to sit on): every seat of every hull, her own (the starters' thwarts) and every chair's, stool's
     * and bench's at every place that takes one: free (nothing where a sitter's body is), stood up from onto her floor in front of it or
     * beside it (never left on the seat), facing the piece's front; a bench seats two; a sitter's look kept within its reach.
     */
    static void seats() throws Exception {
        int own = 0;
        int pieces = 0;
        double[] at = new double[3];
        double[] ahead = new double[2];
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id).bare;
            int points = 0;
            for (ShipType.Point p : bare.points.values()) {
                points += "seat".equals(p.kind()) ? 1 : 0;
            }
            java.util.List<com.hexhaki.piece.fleet.Seats.Seat> mine = com.hexhaki.piece.fleet.Seats.of(bare);
            Check.that(mine.size() == points, id + ": her own seats all free (" + mine.size() + " of " + points + ")");
            for (com.hexhaki.piece.fleet.Seats.Seat s : mine) {
                standsUp(id, bare, s, at);
                own++;
            }
            com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(id);
            if (rooms == null) {
                continue;
            }
            // 5.2.4: every seat piece on her squares (every third square of every floor, every turn; at most six of each a floor)
            for (com.hexhaki.piece.fleet.Dockyard.Piece piece : com.hexhaki.piece.fleet.Dockyard.pieces()) {
                if (!com.hexhaki.piece.fleet.Dockyard.SEAT.equals(piece.behavior())) {
                    continue;
                }
                String pid = piece.id();
                for (com.hexhaki.piece.fleet.DeckGrid.Floor fl : rooms.grid.floors) {
                    int[] g = gridBounds(rooms, fl);
                    int found = 0;
                    for (int turn = 0; turn < 4 && found < 6; turn++) {
                        int[] n = com.hexhaki.piece.fleet.DeckGrid.footprint(piece.bounds(), turn);
                        for (int gx = g[0] + turn; gx <= g[2] && found < 6; gx += 3) {
                            for (int gz = g[1] + turn; gz <= g[3] && found < 6; gz += 3) {
                                String sid = com.hexhaki.piece.fleet.Dockyard.floorSocket(fl.index, com.hexhaki.piece.fleet.DeckGrid.snap((gx + 0.5) * 0.5, n[0]),
                                    com.hexhaki.piece.fleet.DeckGrid.snap((gz + 0.5) * 0.5, n[1]), turn);
                                if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, Map.of(), sid, pid) != null) {
                                    continue;
                                }
                                found++;
                                com.hexhaki.piece.fleet.Dockyard.Socket socket = rooms.socket(Map.of(), sid, pid);
                                ShipType f = ShipTypes.fitted(bare, java.util.List.of(), Map.of(sid, pid));
                                java.util.List<com.hexhaki.piece.fleet.Seats.Seat> its = new java.util.ArrayList<>();
                                for (com.hexhaki.piece.fleet.Seats.Seat s : com.hexhaki.piece.fleet.Seats.of(f)) {
                                    if (sid.equals(s.socket())) {
                                        its.add(s);
                                    }
                                }
                                // one for each 0.6 of the seat between its arms
                                double[] across = com.hexhaki.piece.fleet.OrchardTests.cushions(piece);
                                int want = Math.max(1, (int) Math.floor((across[1] - across[0]) / 0.6 + 1e-9));
                                Check.that(its.size() == want, id + ": the " + pid + " at " + sid + " seats " + want + " (" + its.size() + " free)");
                                for (com.hexhaki.piece.fleet.Seats.Seat s : its) {
                                    com.hexhaki.piece.fleet.Seats.ahead(s, ahead);
                                    double yaw = Math.toRadians(socket.yaw());
                                    Check.that(Math.abs(ahead[0] + Math.sin(yaw)) < 1e-6 && Math.abs(ahead[1] + Math.cos(yaw)) < 1e-6,
                                        id + ": the " + pid + " at " + sid + " is sat in facing its front");
                                    Check.that(Math.abs(s.y() - (socket.y() + piece.seatY())) < 1e-6, id + ": " + s.name() + " at its seat's height");
                                    standsUp(id, f, s, at);
                                    pieces++;
                                }
                            }
                        }
                    }
                }
            }
        }
        Check.that(own >= 10 && pieces > 20, "seats looked at: " + own + " of the hulls', " + pieces + " of the pieces'");
        Check.that(com.hexhaki.piece.fleet.Dockyard.piece("galley_bench") != null
            && com.hexhaki.piece.fleet.Seats.points(new com.hexhaki.piece.fleet.Dockyard.Socket("t", "r", 0.0, 0.0, 0.0, 0.0, 0.0,
                java.util.List.of("galley_bench"), null, null, null, 0.0, 0.0), com.hexhaki.piece.fleet.Dockyard.piece("galley_bench")).size() == 2, "a bench seats two");
        // the look: kept within its reach of the seat's way, either side, across the turn
        Check.that(com.hexhaki.piece.fleet.Seats.clamp(50.0F, 0.0F) == 50.0F && com.hexhaki.piece.fleet.Seats.clamp(150.0F, 0.0F) == 105.0F
            && com.hexhaki.piece.fleet.Seats.wrap(com.hexhaki.piece.fleet.Seats.clamp(200.0F, 0.0F)) == -105.0F
            && com.hexhaki.piece.fleet.Seats.clamp(-170.0F, 0.0F) == -105.0F && Math.abs(com.hexhaki.piece.fleet.Seats.clamp(10.0F, 170.0F) - 65.0F) < 1e-4
            && com.hexhaki.piece.fleet.Seats.wrap(190.0F) == -170.0F && com.hexhaki.piece.fleet.Seats.wrap(-190.0F) == 170.0F, "a sitter looks about, not behind");
    }

    /**
     * 5.2.0 (lanterns lighting the ship at night, no particles): (5.2.5: no hull's own lanterns any more: her deck
     * lanterns are crafted and set by hand, {@link #deckLanterns}) every lamp of her furniture alight, each stove while it burns (fleet/ShipLight). Each light is as bright as
     * its level beside it; the lanterns light her weather deck, every spot of it as brightly as its way to the nearest lets it; a lamp below decks keeps to her rooms: with her hatches and companionways
     * closed over, nothing of it gets out through her skin, and the flagships' fore cabin lamps light none of the deck over them; a lamp
     * put out gives no light, a stove only while it burns; lights fade by Minecraft's own one level a block; a lamp's right-click reads
     * "Put out the ..." or "Light the ...".
     */
    static void lights() throws Exception {
        int lamps = 0;
        int sealed = 0;
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            ShipType bare = t.bare;
            boolean flagship = id.equals("vermilion_wyrm") || id.equals("g8_breakwater");
            int above = 0;
            for (double[] l : bare.lanterns) {
                above += l[1] > bare.deckY + 0.5 && Math.abs(l[0]) <= bare.maxX + 0.5 && l[2] >= bare.minZ && l[2] <= bare.maxZ ? 1 : 0;
            }
            // 5.2.5 (a ship's lights are crafted and placed one by one, never all there at once): no hull keeps lanterns of her own (the flagships' eight rail lanterns gone)
            Check.that(bare.lanterns.isEmpty() && above == 0 && t.bare.optionBones.get("lantern") == null,
                id + ": no lanterns of her own (" + bare.lanterns.size() + "), no caged lamp to choose");
            com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(id);
            // (5.2.4: the cabin collection's showroom set on her squares; {@code was}: each place's in her old rooms)
            Map<String, String> was = new java.util.TreeMap<>();
            Map<String, String> furniture = rooms == null ? Map.of() : com.hexhaki.piece.fleet.Dockyard.showroom(id, was);
            java.util.Set<String> burning = new java.util.TreeSet<>(furniture.keySet());
            java.util.List<com.hexhaki.piece.fleet.ShipLight.Source> all = com.hexhaki.piece.fleet.ShipLight.sources(t, furniture, burning,
                java.util.Set.of(), rooms);
            com.hexhaki.piece.fleet.ShipLight field = com.hexhaki.piece.fleet.ShipLight.of(t, all);
            Check.that(com.hexhaki.piece.fleet.ShipLight.of(t, java.util.List.of()).level(0.0, bare.deckY + 1.0, 0.0) == 0, id + ": dark with no lights");
            for (com.hexhaki.piece.fleet.ShipLight.Source s : all) {
                double near = 0.0;
                for (double[] d : new double[][] {{0, 0.6, 0}, {0.4, 0.3, 0}, {-0.4, 0.3, 0}, {0, 0.3, 0.4}, {0, 0.3, -0.4}, {0, -0.5, 0}}) {
                    near = Math.max(near, field.at(s.x() + d[0], s.y() + d[1], s.z() + d[2]) / com.hexhaki.piece.fleet.ShipLight.LEVEL);
                }
                Check.that(near >= s.level() - 1.0 && near <= 15.0, id + ": the " + s.what() + " lights beside it (" + near + " of " + s.level() + ")");
                if (s.what().startsWith("lantern_")) {
                    continue;
                }
                lamps++;
                // alone, below her weather deck, with every way up closed over: none of it outside her skin
                com.hexhaki.piece.fleet.ShipLight alone = com.hexhaki.piece.fleet.ShipLight.of(t, java.util.List.of(s), bare.deckY - 0.25);
                double outside = 0.0;
                double inside = 0.0;
                for (int k = 0; k < alone.nz; k++) {
                    for (int j = 0; j < alone.ny; j++) {
                        for (int i = 0; i < alone.nx; i++) {
                            int v = alone.cell(i, j, k);
                            double x = alone.x0 + (i + 0.5) * com.hexhaki.piece.fleet.ShipLight.CELL;
                            double y = alone.y0 + (j + 0.5) * com.hexhaki.piece.fleet.ShipLight.CELL;
                            double z = alone.z0 + (k + 0.5) * com.hexhaki.piece.fleet.ShipLight.CELL;
                            double w = bare.halfWidth(z, y);
                            if (v == 0 || w < 0.0 || y >= bare.deckY - 0.5) {
                                continue;
                            }
                            if (Math.abs(x) > w + 0.6) {
                                outside = Math.max(outside, v);
                            } else {
                                inside = Math.max(inside, v);
                            }
                        }
                    }
                }
                Check.that(outside == 0.0 && inside > 0.0, id + ": the " + s.what() + " keeps to her rooms (" + outside / 16 + " outside her skin)");
                sealed++;
                // the flagships' fore cabins: none of their lamps' light on the deck over them
                if (flagship && was.getOrDefault(s.what(), "").startsWith("fore_cabin")) {
                    com.hexhaki.piece.fleet.ShipLight own = com.hexhaki.piece.fleet.ShipLight.of(t, java.util.List.of(s));
                    for (double dx = -2.0; dx <= 2.0; dx += 0.5) {
                        for (double dz = -2.0; dz <= 2.0; dz += 0.5) {
                            Check.that(own.level(s.x() + dx, bare.deckY + 0.35, s.z() + dz) == 0, id + ": the " + s.what() + " lights none of the deck over it");
                        }
                    }
                }
            }
            if (rooms != null) {
                deckLanterns(id, t, rooms);
            }
            if (rooms != null) {
                // a lamp put out gives no light; a stove only while it burns
                for (Map.Entry<String, String> e : furniture.entrySet()) {
                    com.hexhaki.piece.fleet.Dockyard.Piece piece = com.hexhaki.piece.fleet.Dockyard.piece(e.getValue());
                    boolean lamp = com.hexhaki.piece.fleet.Dockyard.LAMP.equals(piece.behavior());
                    if (!lamp && !piece.stove()) {
                        continue;
                    }
                    java.util.Set<String> cold = new java.util.TreeSet<>(burning);
                    cold.remove(e.getKey());
                    java.util.List<com.hexhaki.piece.fleet.ShipLight.Source> out = com.hexhaki.piece.fleet.ShipLight.sources(t, furniture,
                        lamp ? burning : cold, lamp ? java.util.Set.of(e.getKey()) : java.util.Set.of(), rooms);
                    Check.that(out.size() == all.size() - 1 && out.stream().noneMatch(x -> x.what().equals(e.getKey()))
                        && !com.hexhaki.piece.fleet.ShipLight.key(t, out).equals(com.hexhaki.piece.fleet.ShipLight.key(t, all)),
                        id + ": the " + e.getValue() + " at " + e.getKey() + " gives no light " + (lamp ? "put out" : "cold"));
                }
            }
        }
        Check.that(lamps >= 10 && sealed == lamps, "lamps looked at below decks: " + lamps);
        // Minecraft's own fall: one level a block, in the open (a lantern alone in the sky, far over her mast)
        ShipType sloop = load("cinderfin_sloop");
        double top = sloop.bare.maxY + 5.0;
        com.hexhaki.piece.fleet.ShipLight sky = com.hexhaki.piece.fleet.ShipLight.of(sloop, java.util.List.of(
            new com.hexhaki.piece.fleet.ShipLight.Source("test", 0.25, top + 0.25, 0.25, 15)));
        Check.that(sky.level(0.25, top + 0.25, 0.25) == 15 && sky.level(0.25 + 4.0, top + 0.25, 0.25) == 11
            && sky.level(0.25, top + 0.25, 0.25 + 8.0) == 7, "a light fades a level a block ("
            + sky.level(0.25 + 4.0, top + 0.25, 0.25) + ", " + sky.level(0.25, top + 0.25, 0.25 + 8.0) + ")");
        // the right-click's words
        com.hexhaki.piece.fleet.Dockyard.Piece lamp = null;
        for (com.hexhaki.piece.fleet.Dockyard.Piece p : com.hexhaki.piece.fleet.Dockyard.pieces()) {
            if (com.hexhaki.piece.fleet.Dockyard.LAMP.equals(p.behavior()) && lamp == null) {
                lamp = p;
            }
        }
        Check.that(lamp != null && lamp.used() && com.hexhaki.piece.fleet.Dockyard.verb(lamp).startsWith("Put out the ")
            && com.hexhaki.piece.fleet.Dockyard.verb(lamp, true).startsWith("Light the ")
            && com.hexhaki.piece.fleet.ShipLight.lampLevel("reading_lamp") == 14 && com.hexhaki.piece.fleet.ShipLight.lampLevel("three_candle_stand") == 9,
            "a lamp is lit and put out by hand");
    }

    /**
     * 5.2.5: her deck lanterns (tools/deck_lantern.py: the flagships' rail lantern made a piece of furniture), crafted and set by hand: one
     * square each, a lamp at Minecraft's lantern's 15; set along both sides of her weather deck every five blocks where they fit (as a
     * captain would set them), every one stands on her squares, lights the planks beside it as bright as a lantern does, and gives none
     * put out.
     */
    static void deckLanterns(String id, ShipType t, com.hexhaki.piece.fleet.Dockyard.Rooms rooms) {
        com.hexhaki.piece.fleet.Dockyard.Piece lantern = com.hexhaki.piece.fleet.Dockyard.piece(com.hexhaki.piece.fleet.Dockyard.DECK_LANTERN);
        Check.that(lantern != null && com.hexhaki.piece.fleet.Dockyard.LAMP.equals(lantern.behavior()) && lantern.used()
            && "hexpiece:textures/furniture/deck_lantern.png".equals(lantern.texture())
            && FleetTests.class.getResource("/assets/hexpiece/textures/furniture/deck_lantern.png") != null
            && FleetTests.class.getResource("/assets/hexpiece/geo/dockyard/deck_lantern.geo.json") != null
            && com.hexhaki.piece.fleet.DeckGrid.squares(lantern.width()) == 1 && lantern.height() > 2.2 && lantern.height() < 2.6
            && com.hexhaki.piece.fleet.ShipLight.lampLevel(lantern.id()) == 15 && !com.hexhaki.piece.fleet.Dockyard.hangs(lantern)
            && !com.hexhaki.piece.fleet.Dockyard.materials(lantern.id()).isEmpty(),
            "the deck lantern: a lamp of one square, its own texture, a lantern's light, made of materials");
        ShipType bare = t.bare;
        Map<String, String> deck = new java.util.TreeMap<>();
        for (double z = bare.minZ + 2.0; z <= bare.maxZ - 2.0; z += 5.0) {
            for (int side = -1; side <= 1; side += 2) {
                double x = side * Math.max(0.5, bare.halfWidth(z, bare.deckY + 0.5) - 1.0);
                String at = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, deck, lantern.id(), x, bare.deckY, z, 0, "Weather deck");
                com.hexhaki.piece.fleet.Dockyard.Socket s = at == null ? null : rooms.socket(deck, at, lantern.id());
                if (s != null && Math.abs(s.floorY() - bare.deckY) < 1.0 && Math.hypot(s.x() - x, s.z() - z) < 2.0) {
                    Check.that(com.hexhaki.piece.fleet.Dockyard.refused(rooms, deck, at, lantern.id()) == null, id + ": a deck lantern fits at " + at);
                    deck.put(at, lantern.id());
                }
            }
        }
        Check.that(deck.size() >= 4, id + ": deck lanterns set along her weather deck (" + deck.size() + ")");
        java.util.List<com.hexhaki.piece.fleet.ShipLight.Source> sources = com.hexhaki.piece.fleet.ShipLight.sources(t, deck, java.util.Set.of(),
            java.util.Set.of(), rooms);
        Check.that(sources.size() == deck.size(), id + ": every deck lantern alight (" + sources.size() + " of " + deck.size() + ")");
        com.hexhaki.piece.fleet.ShipLight field = com.hexhaki.piece.fleet.ShipLight.of(t, sources);
        for (com.hexhaki.piece.fleet.ShipLight.Source src : sources) {
            com.hexhaki.piece.fleet.Dockyard.Socket s = rooms.socket(deck, src.what());
            // the planks a square inboard of it, at a walker's knee
            double in = -Math.signum(s.x()) * 0.75;
            int beside = field.level(s.x() + in, s.floorY() + 0.6, s.z());
            Check.that(beside >= 12, id + ": the deck beside her lantern at " + src.what() + " lit (" + beside + ")");
            Check.that(src.y() > s.floorY() + 0.8, id + ": the lantern's light from its glass, up its post (" + (src.y() - s.floorY()) + ")");
            java.util.List<com.hexhaki.piece.fleet.ShipLight.Source> out = com.hexhaki.piece.fleet.ShipLight.sources(t, deck, java.util.Set.of(),
                java.util.Set.of(src.what()), rooms);
            Check.that(out.size() == sources.size() - 1, id + ": the deck lantern at " + src.what() + " gives no light put out");
        }
    }

    /** One stands up from seat {@code s} onto her floor (under the seat, near it; a rug's own floor, beside where they sat), never left on it. */
    static void standsUp(String id, ShipType t, com.hexhaki.piece.fleet.Seats.Seat s, double[] at) {
        com.hexhaki.piece.fleet.Seats.stand(t, s, at);
        double away = Math.hypot(at[0] - s.x(), at[2] - s.z());
        String on = s.socket() == null ? null : t.furniture.get(s.socket());
        boolean rug = java.util.Set.of("captains_runner", "seafoam_rug", "round_compass_mat").contains(String.valueOf(on));
        Check.that((rug ? Math.abs(at[1] - s.y()) < 0.1 : at[1] < s.y() - 0.1 && at[1] > s.y() - 1.7) && away > 0.3 && away < 1.95,
            id + ": one stands up from " + s.name() + " onto her floor beside it (" + String.format("%.2f %.2f %.2f", at[0], at[1], at[2]) + ")");
    }

    /**
     * 5.1.9 (the middle floor furnished: decorations, a room and upgradable storage in place of rows of seats): the brigs' and
     * flagships' seat rows gone (the starters' thwarts kept); their
     * cargo deck takes two-high stacks of stores crates side by side (5.2.4: set by hand on her squares), the flagships' fore cabin behind
     * its own wall; the crates' line (27 to 54 slots), each climbing in place, any of the line bearing a crate on top, a crate on a crate
     * solid.
     */
    static void middleFloor() throws Exception {
        java.util.Set<String> middle = java.util.Set.of("pirate_brig", "marine_patrol_brig", "vermilion_wyrm", "g8_breakwater");
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            int seats = 0;
            for (ShipType.Point p : t.bare.points.values()) {
                seats += "seat".equals(p.kind()) ? 1 : 0;
            }
            com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(id);
            if (t.design) { // 1.8.7: every floor of hers bare, to furnish as her captain likes
                Check.that(seats == 0 && rooms.grid.floors.size() == Map.of("pipit", 4, "clover", 5, "kestrel", 4, "crownwake", 6, "grand_clover", 5).get(id),
                    id + ": her floors: " + rooms.grid.floors.size());
                continue;
            }
            if (!middle.contains(id)) {
                Check.that(seats >= 2, id + ": her thwarts kept to sit on: " + seats);
                Check.that(rooms.grid.floors.size() == 2, id + ": her two floors, no middle floor: " + rooms.grid.floors.size());
                continue;
            }
            Check.that(seats == 0, id + ": her middle floor's seat rows gone: " + seats);
            for (com.hexhaki.piece.fleet.Prism q : t.bare.solids) {
                Check.that(!q.id.startsWith("seats/") && !q.id.matches("seat_\\d+/.*"), id + ": her seat rows' solids gone: " + q.id);
            }
            boolean flagship = id.equals("vermilion_wyrm") || id.equals("g8_breakwater");
            if (flagship) {
                boolean wall = false;
                for (com.hexhaki.piece.fleet.Prism q : t.bare.solids) {
                    wall |= q.id.startsWith("partitions/fore cabin");
                }
                Check.that(wall, id + ": her fore cabin has its wall");
            }
            // 5.2.4: lots of storage on her middle floor (her cargo deck): stores crates set side by side on her squares by hand, two high
            String floorName = flagship ? "Middle deck" : "Lower deck";
            com.hexhaki.piece.fleet.DeckGrid.Floor mid = null;
            for (com.hexhaki.piece.fleet.DeckGrid.Floor f : rooms.grid.floors) {
                mid = f.name.equals(floorName) ? f : mid;
            }
            Check.that(mid != null, id + ": her " + floorName);
            Map<String, String> stores = new java.util.TreeMap<>();
            int want = flagship ? 48 : 16;
            double cx = mid.x0 + mid.w / (double) rooms.grid.res * 0.5;
            double cz = mid.z0 + mid.h / (double) rooms.grid.res * 0.5;
            int crates = 0;
            int tops = 0;
            while (tops < want) {
                String at = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, stores, "stores_crate", cx, mid.y, cz, 0, floorName);
                if (at == null || rooms.floorOf(at) != mid) {
                    break;
                }
                stores.put(at, "stores_crate");
                crates++;
                String top = com.hexhaki.piece.fleet.Dockyard.topSocket(at, 0);
                if (com.hexhaki.piece.fleet.Dockyard.refused(rooms, stores, top, "iron_banded_crate") == null) {
                    stores.put(top, "iron_banded_crate");
                    tops++;
                }
            }
            Check.that(tops == want && crates <= want * 3 / 2, id + ": lots of storage: " + tops + " two-high stacks of crates on her " + floorName
                + " (" + crates + " crates)");
            Check.that(com.hexhaki.piece.fleet.Dockyard.valid(rooms, stores).equals(stores), id + ": every crate where it may stand");
        }
        // the line
        String[] line = {"stores_crate", "iron_banded_crate", "brass_bound_crate", "strongroom_chest"};
        for (int k = 0; k < line.length; k++) {
            com.hexhaki.piece.fleet.Dockyard.Piece p = com.hexhaki.piece.fleet.Dockyard.piece(line[k]);
            Check.that(p != null && p.rows() == 3 + k && p.family().equals("stores_crate"), line[k] + ": " + (27 + 9 * k) + " slots, of the line");
            Check.that(k + 1 < line.length ? line[k + 1].equals(p.upgradeTo()) && !com.hexhaki.piece.fleet.Dockyard.upgrade(line[k]).isEmpty()
                : p.upgradeTo() == null && com.hexhaki.piece.fleet.Dockyard.upgrade(line[k]).isEmpty(), line[k] + " climbs to the next one up");
            Check.that(com.hexhaki.piece.fleet.Dockyard.bears("stores_crate", line[k]), "a crate stands on the " + line[k]);
            Check.that(java.util.Arrays.equals(p.bounds(), com.hexhaki.piece.fleet.Dockyard.piece(line[0]).bounds()), line[k] + ": one size for all");
        }
        Check.that(com.hexhaki.piece.fleet.Dockyard.upgrade("stores_crate").get(0).material().equals("minecraft:iron_ingot")
            && com.hexhaki.piece.fleet.Dockyard.upgrade("stores_crate").get(0).count() == 8, "an iron-banded crate takes 8 iron ingots");
        Check.that(!com.hexhaki.piece.fleet.Dockyard.bears("salon_side_table", "stores_crate")
            && !com.hexhaki.piece.fleet.Dockyard.bears("stores_crate", "cedar_sea_chest"), "a crate is no side table, a sea chest no crate");
        Check.that(com.hexhaki.piece.fleet.Dockyard.does(com.hexhaki.piece.fleet.Dockyard.piece("stores_crate")).contains("27 slots")
            && com.hexhaki.piece.fleet.Dockyard.does(com.hexhaki.piece.fleet.Dockyard.piece("strongroom_chest")).contains("54 slots"), "their words");
        // a stack: its top refused with no crate under it, taken on any crate of the line, solid (walked into, stood on) from the crate's top
        com.hexhaki.piece.fleet.Dockyard.Rooms wyrm = com.hexhaki.piece.fleet.Dockyard.rooms("vermilion_wyrm");
        String baseAt = com.hexhaki.piece.fleet.Dockyard.nearest(wyrm, Map.of(), "stores_crate", 0.0, 2.28, 0.0, 0, "Middle deck");
        String topAt = com.hexhaki.piece.fleet.Dockyard.topSocket(baseAt, 0);
        Check.that(baseAt != null && com.hexhaki.piece.fleet.Dockyard.refused(wyrm, Map.of(), topAt, "stores_crate") != null, "no crate on nothing");
        Map<String, String> under = Map.of(baseAt, "brass_bound_crate");
        Check.that(com.hexhaki.piece.fleet.Dockyard.refused(wyrm, under, topAt, "iron_banded_crate") == null
            && com.hexhaki.piece.fleet.Dockyard.valid(wyrm, Map.of(baseAt, "brass_bound_crate", topAt, "stores_crate")).size() == 2,
            "a crate on a brass-bound crate");
        Check.that(com.hexhaki.piece.fleet.Dockyard.refused(wyrm, Map.of(baseAt, "brass_bound_crate", topAt, "stores_crate"),
            com.hexhaki.piece.fleet.Dockyard.topSocket(baseAt, 1), "stores_crate") != null, "one crate on a crate");
        com.hexhaki.piece.fleet.Dockyard.Socket base = wyrm.socket(under, baseAt);
        com.hexhaki.piece.fleet.Dockyard.Socket top = wyrm.socket(Map.of(baseAt, "brass_bound_crate", topAt, "stores_crate"), topAt);
        com.hexhaki.piece.fleet.Prism lower = com.hexhaki.piece.fleet.Dockyard.solid(base, com.hexhaki.piece.fleet.Dockyard.piece("brass_bound_crate"));
        com.hexhaki.piece.fleet.Prism upper = com.hexhaki.piece.fleet.Dockyard.solid(top, com.hexhaki.piece.fleet.Dockyard.piece("stores_crate"));
        Check.that(lower != null && upper != null && Math.abs(upper.minY - lower.maxY) < 1e-6 && Math.abs(upper.cx - lower.cx) < 1e-6,
            "the crate on top is solid, from the lower one's top up");
    }

    /**
     * Every piece has its materials and says where it goes; the hammer's Workshop, at the large, the small and a wide screen, shows
     * both sections on its rail (Furniture and Figureheads, every kind "All" first), every piece of every shelf as a tile under the mouse
     * (the grid scrolled to its end by the wheel), a "Craft" or "Carve" for the piece shown large, nothing placed from the menu, and the
     * queue's five places each with its cancel, reached from the other tabs by the queue's chip.
     */
    static void furnitureMenu() throws Exception {
        java.util.List<String[]> pieces = new java.util.ArrayList<>();
        for (com.hexhaki.piece.fleet.Dockyard.Piece piece : com.hexhaki.piece.fleet.Dockyard.pieces()) {
            java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> parts = com.hexhaki.piece.fleet.Dockyard.materials(piece.id());
            Check.that(!parts.isEmpty(), piece.id() + " has its materials");
            for (com.hexhaki.piece.fleet.Shipwright.Part part : parts) {
                Check.that(part.count() > 0 && part.material().matches("#?[a-z0-9_]+:[a-z0-9_/]+"), piece.id() + ": " + part.material() + " x" + part.count());
            }
            pieces.add(new String[] {piece.id(), com.hexhaki.piece.fleet.Dockyard.name(piece.id()), piece.category().isEmpty() ? "other" : piece.category()});
        }
        for (String[] p : pieces) {
            String where = com.hexhaki.piece.fleet.Dockyard.where(p[0]);
            Check.that(where.contains(p[2].equals("doors") ? "door frame" : "square"), p[0] + " says where it goes: " + where);
        }
        ShipType t = load(ShipTypes.IDS[0]);
        for (int[] size : new int[][] {{640, 360}, {427, 240}, {960, 400}}) {
            com.hexhaki.piece.ui.CreationView.Layout l = com.hexhaki.piece.ui.CreationView.Layout.of(size[0], size[1]);
            com.hexhaki.piece.ui.ShipyardView.State st = new com.hexhaki.piece.ui.ShipyardView.State();
            com.hexhaki.piece.ui.ShipyardView.fill(st, t, "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, m -> 64);
            com.hexhaki.piece.ui.ShipyardView.fillFurniture(st, pieces,
                p -> com.hexhaki.piece.ui.ShipyardView.costs(com.hexhaki.piece.fleet.Dockyard.materials(p), m -> 64),
                com.hexhaki.piece.fleet.Dockyard::where, p -> p.equals("cedar_sea_chest") ? 1 : 0);
            com.hexhaki.piece.ui.ShipyardView.fillFigureheads(st, "", c -> 0, m -> 64);
            st.tab = com.hexhaki.piece.ui.ShipyardView.WORKSHOP;
            String where = size[0] + "x" + size[1];
            java.util.List<com.hexhaki.piece.ui.ShipyardView.Shelf> rail = com.hexhaki.piece.ui.ShipyardView.shelves(st);
            Check.that(st.kinds.get(0).equals("All") && st.kinds.size() > 5, where + ": every kind, All first: " + st.kinds);
            Check.that(rail.get(0).heading() && rail.get(0).label().equals("Furniture") && rail.get(rail.size() - 1).heading()
                && rail.get(rail.size() - 1).label().equals("Figureheads") && rail.size() == st.kinds.size() + 2,
                where + ": the rail, Furniture and its kinds, then Figureheads: " + rail.size());
            // the rail: every line under the mouse but the open section's heading (the wheel over it scrolls it)
            java.util.Set<String> lines = new java.util.TreeSet<>(hits(l, st, size, "shelf:"));
            double[] railAt = first(l, st, size, "shelf:");
            for (int n = 0; n < 20 && railAt != null; n++) {
                com.hexhaki.piece.ui.ShipyardView.wheel(l, st, -1, railAt[0], railAt[1]);
                lines.addAll(hits(l, st, size, "shelf:"));
            }
            for (int i = 1; i < rail.size(); i++) {
                Check.that(lines.contains("shelf:" + i), where + ": " + rail.get(i).label() + " under the mouse: " + lines);
            }
            Check.that(!lines.contains("shelf:0"), where + ": the open section's heading is no button");
            // every shelf: every piece a tile under the mouse, the wheel taking the grid to its end
            for (int i = 1; i <= st.kinds.size(); i++) {
                com.hexhaki.piece.ui.ShipyardView.click(l, st, "shelf:" + i);
                java.util.List<String> on = com.hexhaki.piece.ui.ShipyardView.shelved(st);
                Check.that(!on.isEmpty() && on.size() == com.hexhaki.piece.ui.ShipyardView.shown(st).size(), where + " " + st.kinds.get(i - 1) + ": its pieces");
                shelf(l, st, size, on, where + " " + st.kinds.get(i - 1));
            }
            // the button under the piece shown large: its Craft for every piece
            com.hexhaki.piece.ui.ShipyardView.click(l, st, "shelf:1");
            st.pick = "f:0";
            double[] button = first(l, st, size, "craft:");
            Check.that(button != null, where + ": the piece shown large has its Craft");
            for (int f = 0; f < st.furniture.size(); f++) {
                com.hexhaki.piece.ui.ShipyardView.click(l, st, "pick:f:" + f);
                Check.that(("craft:" + f).equals(com.hexhaki.piece.ui.ShipyardView.at(l, st, button[0], button[1])), where + ": "
                    + st.furniture.get(f).name() + "'s Craft");
            }
            // the Figureheads: their heading opens their All, every carving a tile and its Carve
            com.hexhaki.piece.ui.ShipyardView.click(l, st, "shelf:" + (rail.size() - 1));
            java.util.List<com.hexhaki.piece.ui.ShipyardView.Shelf> carved = com.hexhaki.piece.ui.ShipyardView.shelves(st);
            Check.that(carved.size() == st.carvingGroups.size() + 2 && carved.get(1).heading() && carved.get(1).carvings(),
                where + ": the Figureheads open, the Furniture closed: " + carved.size());
            java.util.List<String> all = com.hexhaki.piece.ui.ShipyardView.shelved(st);
            Check.that(all.size() == st.carvings.size() && all.get(0).equals("c:0"), where + ": the Figureheads open on All: " + all.size());
            shelf(l, st, size, all, where + " figureheads");
            for (int c = 0; c < st.carvings.size(); c++) {
                com.hexhaki.piece.ui.ShipyardView.click(l, st, "pick:c:" + c);
                Check.that(("make:" + c).equals(com.hexhaki.piece.ui.ShipyardView.at(l, st, button[0], button[1])), where + ": "
                    + st.carvings.get(c).name() + "'s Carve");
            }
            // the queue: its five places each a cancel, here and in the Fittings; the chip on the other tabs opens the Workshop
            for (int k = 0; k < com.hexhaki.piece.fleet.Workshop.MOST; k++) {
                st.jobs.add(new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.FURNITURE, "stores_crate", 100, 100 - k));
            }
            for (int tab : new int[] {com.hexhaki.piece.ui.ShipyardView.WORKSHOP, com.hexhaki.piece.ui.ShipyardView.FITTINGS}) {
                st.tab = tab;
                java.util.Set<String> cancels = new java.util.TreeSet<>(hits(l, st, size, "cancel:"));
                Check.that(cancels.size() == com.hexhaki.piece.fleet.Workshop.MOST, where + " tab " + tab + ": every place in the queue has its cancel: " + cancels);
            }
            for (int tab : new int[] {com.hexhaki.piece.ui.ShipyardView.SHIP, com.hexhaki.piece.ui.ShipyardView.STYLE}) {
                st.tab = tab;
                double[] chip = first(l, st, size, "queue");
                if (chip == null && tab == com.hexhaki.piece.ui.ShipyardView.STYLE && size[0] < 480) {
                    continue; // (beside the ship on the smallest screen the five tabs take the line, the Workshop's among them)
                }
                Check.that(chip != null, where + " tab " + tab + ": the queue's chip");
                com.hexhaki.piece.ui.ShipyardView.click(l, st, com.hexhaki.piece.ui.ShipyardView.at(l, st, chip[0], chip[1]));
                Check.that(st.tab == com.hexhaki.piece.ui.ShipyardView.WORKSHOP, where + ": the chip opens the Workshop");
            }
            st.jobs.clear();
            st.tab = com.hexhaki.piece.ui.ShipyardView.SHIP;
            Check.that(first(l, st, size, "queue") == null, where + ": no chip with nothing in the works");
        }
    }

    /** The open shelf's grid at every scroll: every piece in {@code on} a tile under the mouse, the wheel taking it to its end. */
    static void shelf(com.hexhaki.piece.ui.CreationView.Layout l, com.hexhaki.piece.ui.ShipyardView.State st, int[] size,
                      java.util.List<String> on, String where) {
        int max = com.hexhaki.piece.ui.ShipyardView.maxScroll(l, st);
        java.util.Set<String> picks = new java.util.TreeSet<>();
        for (int g = 0; g <= max; g++) {
            st.gridScroll = g;
            picks.addAll(hits(l, st, size, "pick:"));
        }
        java.util.Set<String> want = new java.util.TreeSet<>();
        for (String p : on) {
            want.add("pick:" + p);
        }
        Check.that(picks.equals(want), where + ": every piece a tile under the mouse (" + picks.size() + " of " + want.size() + ")");
        st.gridScroll = 0;
        for (int n = 0; n < max + 3; n++) {
            com.hexhaki.piece.ui.ShipyardView.wheel(l, st, -1);
        }
        Check.that(st.gridScroll == max, where + ": the wheel takes it to its end");
        st.gridScroll = 0;
    }

    /** The words under the mouse that start with {@code prefix}, the screen swept every 3 pixels (nothing placed from the menu). */
    static java.util.List<String> hits(com.hexhaki.piece.ui.CreationView.Layout l, com.hexhaki.piece.ui.ShipyardView.State st, int[] size, String prefix) {
        java.util.List<String> out = new java.util.ArrayList<>();
        for (int y = 0; y < size[1]; y += 3) {
            for (int x = 0; x < size[0]; x += 3) {
                String hit = com.hexhaki.piece.ui.ShipyardView.at(l, st, x + 0.5, y + 0.5);
                if (hit != null) {
                    Check.that(!hit.startsWith("carried:") && !hit.startsWith("place:"), "nothing placed from the menu: " + hit);
                    if (hit.startsWith(prefix) && !out.contains(hit)) {
                        out.add(hit);
                    }
                }
            }
        }
        return out;
    }

    /** Where the first word that starts with {@code prefix} is under the mouse, or null. */
    static double[] first(com.hexhaki.piece.ui.CreationView.Layout l, com.hexhaki.piece.ui.ShipyardView.State st, int[] size, String prefix) {
        for (int y = 0; y < size[1]; y += 2) {
            for (int x = 0; x < size[0]; x += 2) {
                String hit = com.hexhaki.piece.ui.ShipyardView.at(l, st, x + 0.5, y + 0.5);
                if (hit != null && hit.startsWith(prefix)) {
                    return new double[] {x + 0.5, y + 0.5};
                }
            }
        }
        return null;
    }

    /**
     * The workshop's clock: a piece takes longer the more it is made of, within its kind's bounds; the time left reads m:ss; what it
     * makes is the catalogue's own item; a piece the catalogue does not know is never started.
     */
    /**
     * The flagships' banner sails backed in leather (fleet/SailBacks, client/fleet/LitGeo): only the two flagships, only a face of the
     * backed side whose middle is in one of her flag tiles, laid across the leather by its place in that tile; every vertex of the
     * ship's model goes through the one path that keeps them aside, and they are put down after her model in their own texture.
     */
    static void sailBacks() throws Exception {
        Check.that(com.hexhaki.piece.fleet.SailBacks.backed("vermilion_wyrm", false) && com.hexhaki.piece.fleet.SailBacks.backed("g8_breakwater", false),
            "both flagships backed");
        for (String small : new String[] {"cinderfin_sloop", "tern_patrol_cutter", "pirate_brig", "marine_patrol_brig", null}) {
            Check.that(!com.hexhaki.piece.fleet.SailBacks.backed(small, false), "no other ship backed: " + small);
        }
        Check.that(com.hexhaki.piece.fleet.SailBacks.BACK_Z == 1, "the face toward her stern (the sail's hollow) is the leather");
        java.util.List<int[]> tiles = java.util.List.of(new int[] {0, 256, 256, 512}, new int[] {256, 256, 512, 512});
        Check.that(com.hexhaki.piece.fleet.SailBacks.tile(tiles, 25.6, 288.0) == 0 && com.hexhaki.piece.fleet.SailBacks.tile(tiles, 486.4, 480.0) == 1,
            "a face in the heraldic tile or the plain cloth's");
        Check.that(com.hexhaki.piece.fleet.SailBacks.tile(tiles, 100.0, 128.0) == -1 && com.hexhaki.piece.fleet.SailBacks.tile(tiles, 100.0, 255.0) == -1,
            "a face of her hull's tiles is never backed");
        Check.near(com.hexhaki.piece.fleet.SailBacks.across(256.0, 256, 512), 0.0, 1e-6, "a tile's start is the leather's edge");
        Check.near(com.hexhaki.piece.fleet.SailBacks.across(512.0, 256, 512), 1.0, 1e-6, "its end the leather's other edge");
        Check.near(com.hexhaki.piece.fleet.SailBacks.across(307.2, 256, 512), 0.2, 1e-6, "a fifth across the tile, a fifth across the leather");
        Check.near(com.hexhaki.piece.fleet.SailBacks.across(600.0, 256, 512), 1.0, 1e-6, "never off the leather");
        // the sails of every ship that is backed, as the pack builds them: every backed face is a sail's, and every sail has its back
        for (String ship : ShipTypes.IDS) {
            if (!com.hexhaki.piece.fleet.SailBacks.backed(ship, ShipTypes.get(ship).design)) {
                continue;
            }
            java.util.Map<String, Object> geo;
            try (java.io.InputStream in = FleetTests.class.getResourceAsStream("/assets/hexpiece/geo/" + ship + ".geo.json")) {
                if (in == null) {
                    continue; // (the fleet pack is in the built jar only)
                }
                geo = obj(com.hexhaki.piece.fleet.MiniJson.parse(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8)));
            }
            java.util.Map<String, Object> model = obj(((java.util.List<?>) geo.get("minecraft:geometry")).get(0));
            int backed = 0;
            int sails = 0;
            for (Object b : (java.util.List<?>) model.get("bones")) {
                java.util.Map<String, Object> bone = obj(b);
                String name = (String) bone.get("name");
                for (Object c : bone.get("cubes") instanceof java.util.List<?> l ? l : java.util.List.of()) {
                    java.util.Map<String, Object> cube = obj(c);
                    if (!(cube.get("uv") instanceof java.util.Map<?, ?> uv) || !(uv.get("south") instanceof java.util.Map<?, ?> south)) {
                        continue;
                    }
                    java.util.List<?> at = (java.util.List<?>) south.get("uv");
                    java.util.List<?> size = (java.util.List<?>) south.get("uv_size");
                    double cu = ((Number) at.get(0)).doubleValue() + ((Number) size.get(0)).doubleValue() / 2.0;
                    double cv = ((Number) at.get(1)).doubleValue() + ((Number) size.get(1)).doubleValue() / 2.0;
                    if (com.hexhaki.piece.fleet.SailBacks.tile(tiles, cu, cv) >= 0) {
                        backed++;
                        Check.that(name.startsWith("sail_"), ship + ": only a sail is backed (" + name + ")");
                    }
                    sails += name.startsWith("sail_") ? 1 : 0;
                }
            }
            Check.that(backed == sails && backed >= (ShipTypes.get(ship).design ? 16 : 100), ship + ": every sail's back in leather (" + backed + " of " + sails + ")");
        }
        java.awt.image.BufferedImage leather = javax.imageio.ImageIO.read(
            java.nio.file.Path.of("src/main/resources/assets/hexhaki/textures/piece/fleet/sail_leather.png").toFile());
        Check.that(leather.getWidth() == 256 && leather.getHeight() == 256, "the leather a sail's tile's size");
        boolean opaque = true;
        long warm = 0;
        for (int y = 0; y < 256; y++) {
            for (int x = 0; x < 256; x++) {
                int p = leather.getRGB(x, y);
                opaque &= (p >>> 24) == 255;
                int r = p >> 16 & 255;
                int g = p >> 8 & 255;
                int b = p & 255;
                warm += r > g && g > b && r < 200 ? 1 : 0;
            }
        }
        Check.that(opaque, "the leather has no holes");
        Check.that(warm > 256L * 256L * 9 / 10, "and is a warm brown (red over green over blue, not light)");
        String lit = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/LitGeo.java"));
        String fleet = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/FleetRenderer.java"));
        Check.that(lit.split("buffer\\.m_5954_\\(", -1).length == 2, "every vertex of the model goes through put (one write to her buffer)");
        Check.that(lit.contains("RenderType.m_110458_(texture)") && lit.contains("this.backs.put(buffers, leather);")
            && lit.contains("this.sewn.put(buffers, this.sails.sheet());"), "the leather and the coloured sails drawn cut out, both sides, as her own model is");
        for (String drawn : new String[] {"this.geo.render(pose, ship, buffers, null, null, light);\n        } finally {\n            this.geo.light(null, null, null);\n        }\n        this.geo.putBacks(buffers, SAIL_LEATHER);",
            "this.geo.render(pose, ship, buffers, null, null, light);\n        this.geo.putBacks(buffers, SAIL_LEATHER);"}) {
            Check.that(fleet.contains(drawn), "the backs put down after her model, at sea and in the shipwright's stage");
        }
        Check.that(fleet.split("this\\.backs\\(ship\\);", -1).length == 3, "and chosen before each");
    }

    @SuppressWarnings("unchecked")
    static java.util.Map<String, Object> obj(Object o) {
        return (java.util.Map<String, Object>) o;
    }

    static void workshop() throws Exception {
        java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> none = java.util.List.of();
        java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> heaps = java.util.List.of(new com.hexhaki.piece.fleet.Shipwright.Part("minecraft:iron_ingot", 200));
        Check.that(com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.KIT, none) == 120
            && com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.KIT, heaps) == 400, "a kit takes 6 to 20 seconds");
        Check.that(com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.FURNITURE, none) == 80
            && com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.FURNITURE, heaps) == 480, "furniture takes 4 to 24 seconds");
        Check.that(com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.CARVING, none) == 240
            && com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.CARVING, heaps) == 800, "a carving takes 12 to 40 seconds");
        Check.that(com.hexhaki.piece.fleet.Workshop.clock(0).equals("0:00") && com.hexhaki.piece.fleet.Workshop.clock(1).equals("0:01")
            && com.hexhaki.piece.fleet.Workshop.clock(20 * 75).equals("1:15"), "the time left reads m:ss");
        com.hexhaki.piece.fleet.Workshop.Job job = new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.FURNITURE, "stores_crate", 200, 200);
        Check.that(job.progress() == 0.0 && job.worked(50).progress() == 0.25 && job.worked(500).left() == 0 && job.worked(500).progress() == 1.0,
            "a job's progress runs 0 to 1, never past");
        Check.that(com.hexhaki.piece.fleet.Workshop.remaining(java.util.List.of(job, job.worked(150))) == 250, "the queue's time is every job's");
        for (com.hexhaki.piece.fleet.Dockyard.Piece piece : com.hexhaki.piece.fleet.Dockyard.pieces()) {
            int ticks = com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.FURNITURE,
                com.hexhaki.piece.fleet.Workshop.cost(com.hexhaki.piece.fleet.Workshop.FURNITURE, piece.id()));
            Check.that(com.hexhaki.piece.fleet.Workshop.known(com.hexhaki.piece.fleet.Workshop.FURNITURE, piece.id()) && ticks >= 80 && ticks <= 480
                && com.hexhaki.piece.fleet.Workshop.item(com.hexhaki.piece.fleet.Workshop.FURNITURE, piece.id()).equals("hexhaki:" + piece.id()),
                piece.id() + ": made in " + com.hexhaki.piece.fleet.Workshop.clock(ticks));
        }
        for (com.hexhaki.piece.fleet.Figureheads.Carving c : com.hexhaki.piece.fleet.Figureheads.all()) {
            Check.that(com.hexhaki.piece.fleet.Workshop.known(com.hexhaki.piece.fleet.Workshop.CARVING, c.id())
                && com.hexhaki.piece.fleet.Workshop.item(com.hexhaki.piece.fleet.Workshop.CARVING, c.id()).equals("hexhaki:figurehead_" + c.id())
                && !com.hexhaki.piece.fleet.Workshop.cost(com.hexhaki.piece.fleet.Workshop.CARVING, c.id()).isEmpty(), c.id() + ": carved in the workshop");
        }
        for (String kit : com.hexhaki.piece.fleet.Shipwright.KITS) {
            if (!com.hexhaki.piece.fleet.Shipwright.OLD_KITS.containsKey(kit)) {
                Check.that(com.hexhaki.piece.fleet.Workshop.known(com.hexhaki.piece.fleet.Workshop.KIT, kit)
                    && com.hexhaki.piece.fleet.Workshop.name(com.hexhaki.piece.fleet.Workshop.KIT, kit).endsWith(" kit"), kit + ": a kit the workshop makes");
            }
        }
        Check.that(!com.hexhaki.piece.fleet.Workshop.known(com.hexhaki.piece.fleet.Workshop.FURNITURE, "no_such_piece")
            && !com.hexhaki.piece.fleet.Workshop.known(com.hexhaki.piece.fleet.Workshop.CARVING, "no_such_carving")
            && !com.hexhaki.piece.fleet.Workshop.known(7, "stores_crate"), "nothing the catalogue does not know");
        // the server: every make goes through the workshop's queue, refunded to the stack when cancelled
        String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ShipyardServer.java"));
        Check.that(server.contains("WorkshopServer.start(player, com.hexhaki.piece.fleet.Workshop.KIT")
            || server.contains("WorkshopServer.start(player, Workshop.KIT"), "a kit is made in the workshop");
        Check.that(server.contains("Workshop.FURNITURE") && server.contains("Workshop.CARVING") && server.contains("WorkshopServer.cancel("),
            "furniture and carvings too, and a cancel");
        String shop = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/WorkshopServer.java"));
        Check.that(shop.contains("Workshop.MOST") && shop.contains("\"Paid\"") && shop.contains("PlayerTickEvent"),
            "the workshop keeps five at most, what was paid, and works on the player's tick");
    }

    static double[] unit(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    /** The solid of hers a piece's solid {@code g} is set in (its inside, 0.06 in from its faces, inside hers), or null. */
    static String clash(ShipType t, com.hexhaki.piece.fleet.Prism g) {
        double in = 0.06;
        for (double u : new double[] {-g.a + in, 0.0, g.a - in}) {
            for (double v : new double[] {-g.b + in, 0.0, g.b - in}) {
                for (double y : new double[] {g.minY + in, (g.minY + g.maxY) * 0.5, g.maxY - in}) {
                    double x = g.cx + g.ux * u - g.uz * v;
                    double z = g.cz + g.uz * u + g.ux * v;
                    double hw = t.halfWidth(z, y);
                    if (hw < 0.0 || Math.abs(x) > hw + 0.05) {
                        return "hull's outside";
                    }
                    for (com.hexhaki.piece.fleet.Prism q : t.solids) {
                        double dx = x - q.cx;
                        double dz = z - q.cz;
                        if (y >= q.minY && y <= q.maxY && Math.abs(dx * q.ux + dz * q.uz) <= q.a && Math.abs(-dx * q.uz + dz * q.ux) <= q.b) {
                            return q.id;
                        }
                    }
                }
            }
        }
        return null;
    }

    /** The top of her highest solid under (x, z) at or below {@code y} (a little over): the floor a piece stands on. */
    static double floorUnder(ShipType t, double x, double y, double z) {
        double top = -99.0;
        for (com.hexhaki.piece.fleet.Prism q : t.solids) {
            double dx = x - q.cx;
            double dz = z - q.cz;
            if (Math.abs(dx * q.ux + dz * q.uz) <= q.a && Math.abs(-dx * q.uz + dz * q.ux) <= q.b && q.maxY <= y + 0.05) {
                top = Math.max(top, q.maxY);
            }
        }
        return top;
    }

    /**
     * 5.1.4 (the sloop's fixes): her berth's sleeper lies on its drawn bedding (the sloop's blanket at 0.25, above the frame's
     * -0.08); her furled mainsail lies along its boom (its foot stays where it is) and her jib is stowed away; her triangle sails' faces
     * put the same triangle on both sides (the jib's and topsail's swapped east and west UVs) and every flag of every hull reads the
     * right way from both sides (no mirrored face).
     */
    @SuppressWarnings("unchecked")
    static void ownerTest514() throws Exception {
        ShipType sloop = load("cinderfin_sloop");
        // 5.1.6: her bed is the cabin collection's (her old berth slots are gone): its sleeper on its bedding, facing its head
        // (5.2.4: set by hand on her squares where her old berth was, turned as it was)
        com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms("cinderfin_sloop");
        com.hexhaki.piece.fleet.Dockyard.Socket was = com.hexhaki.piece.fleet.Dockyard.legacy("cinderfin_sloop").socket("aft_salon_bed_1");
        String bedId = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, Map.of(), "captains_single_bed", was.x(), was.y(), was.z(),
            Math.floorMod((int) Math.round(was.yaw() / 90.0), 4), null);
        com.hexhaki.piece.fleet.Dockyard.Socket bedAt = rooms.socket(Map.of(), bedId, "captains_single_bed");
        com.hexhaki.piece.fleet.Dockyard.Piece bed = com.hexhaki.piece.fleet.Dockyard.piece("captains_single_bed");
        ShipType fitted = ShipTypes.fitted(sloop, java.util.List.of(), Map.of(bedId, "captains_single_bed"));
        ShipType.Point sleeper = fitted.beds().size() == 1 ? fitted.beds().get(0) : null;
        Check.that(sleeper != null && Math.abs(sleeper.y() - (bedAt.y() + bed.sleepY())) < 1e-9 && bed.sleepY() > 0.5 && bed.sleepY() < 0.9,
            "the sloop's sleeper on her bed's bedding: " + sleeper + " (bedding " + bed.sleepY() + " over her floor)");
        Check.that(Math.abs(Math.IEEEremainder(sleeper.facing() - (180.0 - bedAt.yaw()), 360.0)) < 1e-9 && Math.abs(bedAt.yaw() - was.yaw()) < 1e-9,
            "the sleeper faces the bed's head: " + sleeper.facing() + " (the bed turned " + bedAt.yaw() + ")");
        // 5.2.4 (on the bed, never beside it on the floor, as 5.2.3 had it): the sleeper lies on its middle, within its frame,
        // never off it
        double[] mid = com.hexhaki.piece.fleet.Dockyard.middle(bedAt, bed);
        Check.that(Math.hypot(sleeper.x() - mid[0], sleeper.z() - mid[2]) < 0.6, "the sleeper lies on the bed, not beside it: " + sleeper + " (its middle "
            + mid[0] + ", " + mid[2] + ")");
        com.hexhaki.piece.fleet.Prism solid = com.hexhaki.piece.fleet.Dockyard.solid(bedAt, bed);
        Check.that(solid != null && Math.abs(solid.maxY - sleeper.y()) < 1e-9 && Math.abs(solid.minY - bedAt.floorY()) < 0.05,
            "her bed stands on her floor, solid to its bedding (one walks onto it, not into it)");
        java.util.List<com.hexhaki.piece.fleet.ShipPose.Furl> furls = com.hexhaki.piece.fleet.ShipPose.furls(sloop);
        Check.that(furls.size() == 2, "the sloop's two fore-and-aft sails furl her own way: " + furls);
        com.hexhaki.piece.fleet.ShipPose pose = new com.hexhaki.piece.fleet.ShipPose(sloop, clips("cinderfin_sloop"));
        java.util.Map<String, double[]> bones = pose.compute(1.0, 0.0, 0.0, 1.0, 0.0, new float[0], new float[0], new double[0], -1.0, -1.0);
        double[] main = bones.get("sail_1");
        double[] sheet = sloop.sheets.get("sail_1");
        double[] pivot = sloop.pivots.get("sail_1");
        double foot = pivot[1] + main[7] * (sheet[1] - pivot[1]) + main[4] / 16.0;
        Check.that(main[7] < 0.1 && Math.abs(foot - sheet[1]) < 1e-6 && main[8] == 1.0, "furled, the mainsail lies along its boom (foot "
            + foot + ", scale " + main[7] + ")");
        double[] jib = bones.get("sail_jib");
        Check.that(jib[7] <= 0.003 && jib[8] <= 0.003, "furled, the jib is stowed away");
        bones = pose.compute(1.0, 0.0, 1.0, 1.0, 0.0, new float[0], new float[0], new double[0], -1.0, -1.0);
        Check.that(bones.get("sail_1")[7] == 1.0 && bones.get("sail_jib")[8] == 1.0 && bones.get("sail_1")[4] == 0.0, "set, the sails as drawn");
        java.net.URL at = ShipTypes.class.getResource("/assets/hexpiece/geo/cinderfin_sloop.geo.json");
        if (at == null) {
            return;
        }
        for (String id : ShipTypes.IDS) {
            String text = new String(ShipTypes.class.getResourceAsStream("/assets/hexpiece/geo/" + id + ".geo.json").readAllBytes(), StandardCharsets.UTF_8);
            Map<String, Object> geo = (Map<String, Object>) ((java.util.List<Object>) ((Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(text))
                .get("minecraft:geometry")).get(0);
            for (Object b : (java.util.List<Object>) geo.get("bones")) {
                Map<String, Object> bone = (Map<String, Object>) b;
                String name = (String) bone.get("name");
                if (!(name.startsWith("flag") || name.equals("sail_jib") || name.equals("sail_2")) || bone.get("cubes") == null) {
                    continue;
                }
                for (Object c : (java.util.List<Object>) bone.get("cubes")) {
                    Map<String, Object> cube = (Map<String, Object>) c;
                    java.util.List<Object> size = (java.util.List<Object>) cube.get("size");
                    Map<String, Object> uv = (Map<String, Object>) cube.get("uv");
                    if ((Double) size.get(0) > 2.0 || Math.min((Double) size.get(1), (Double) size.get(2)) < 8.0 || uv == null) {
                        continue;
                    }
                    double east = (Double) ((java.util.List<Object>) ((Map<String, Object>) uv.get("east")).get("uv_size")).get(0);
                    double west = (Double) ((java.util.List<Object>) ((Map<String, Object>) uv.get("west")).get("uv_size")).get(0);
                    if (name.startsWith("flag")) {
                        Check.that(east > 0 && west > 0, id + " " + name + ": reads the right way from both sides");
                    } else if (id.equals("cinderfin_sloop") || id.equals("tern_patrol_cutter")) {
                        Check.that(east < 0 && west > 0, id + " " + name + ": its triangle on the mast from both sides (east " + east + ", west " + west + ")");
                    }
                }
            }
        }
    }

    /**
     * 5.1.3 (the pack's customization README: "Each ship has its own 512x512 atlas, a complete alternate livery, a clean sail tile ... The
     * heraldic sail occupies (0,256)-(256,512) in atlas pixels, and plain canvas occupies the adjacent 256-square tile"): every hull has
     * the standard and the alternate livery, its atlas in the jar; the two flagships have sail cloth; the plain canvas is copied over the
     * heraldic tile and nothing else; what is not hers is refused; the Look tab lists her livery and sail cloth first.
     */
    static void liveries() throws Exception {
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            if (t.design) { // 1.8.7: one livery of her own, plain cloth for her sails
                Check.that(t.liveries.equals(java.util.List.of("standard")) && t.sailCloth != null, id + ": her one livery, plain cloth to choose");
                Check.that(com.hexhaki.piece.fleet.ShipLook.validCloth(t, 0, 1) && !com.hexhaki.piece.fleet.ShipLook.validCloth(t, 1, 0),
                    id + ": only her own livery and cloth");
                com.hexhaki.piece.ui.ShipyardView.State st = new com.hexhaki.piece.ui.ShipyardView.State();
                com.hexhaki.piece.ui.ShipyardView.fill(st, t, "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, m -> 0);
                Check.that(st.liveryRow < 0 && st.sailRow == 0, id + ": the Look tab: her sail cloth, no livery to choose");
                continue;
            }
            Check.that(t.liveries.equals(java.util.List.of("standard", "alternate")), id + ": the standard and the alternate livery");
            Check.that(ShipTypes.class.getResource("/assets/hexpiece/textures/entity/ship/" + ShipTypes.atlas(id) + "_alternate.png") != null,
                id + ": her alternate atlas is in the jar");
            boolean flagship = id.equals("vermilion_wyrm") || id.equals("g8_breakwater");
            Check.that((t.sailCloth != null) == flagship, id + ": sail cloth only where the pack gives a plain tile");
            Check.that(com.hexhaki.piece.fleet.ShipLook.validCloth(t, 1, 0) && !com.hexhaki.piece.fleet.ShipLook.validCloth(t, 2, 0)
                && com.hexhaki.piece.fleet.ShipLook.validCloth(t, 0, 1) == flagship && !com.hexhaki.piece.fleet.ShipLook.validCloth(t, -1, 0),
                id + ": only her own livery and cloth");
            com.hexhaki.piece.ui.ShipyardView.State st = new com.hexhaki.piece.ui.ShipyardView.State();
            st.livery = 1;
            com.hexhaki.piece.ui.ShipyardView.fill(st, t, "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, m -> 0);
            Check.that(st.liveryRow == 0 && st.options.get(0).chosen() == 1 && (st.sailRow == 1) == flagship
                && com.hexhaki.piece.ui.ShipyardView.optionIndex(st, st.options.size() - 1) == t.optionBones.size() - 1,
                id + ": the Look tab's livery and sail rows first, her fittings after");
        }
        int w = 512;
        int[] atlas = new int[w * w];
        for (int i = 0; i < atlas.length; i++) {
            atlas[i] = 0xFF000000 | i;
        }
        int[][] tiles = load("vermilion_wyrm").sailCloth;
        int[] plain = com.hexhaki.piece.fleet.ShipLook.cloth(atlas, w, w, tiles);
        Check.that(plain[300 * w + 10] == atlas[300 * w + 266] && plain[511 * w + 255] == atlas[511 * w + 511], "the plain tile over the heraldic");
        Check.that(plain[300 * w + 300] == atlas[300 * w + 300] && plain[100 * w + 10] == atlas[100 * w + 10], "and nothing else");
        Check.that(com.hexhaki.piece.fleet.ShipLook.cloth(atlas, w, w, null) == atlas, "no sail cloth: the atlas as it is");
        Check.that(com.hexhaki.piece.fleet.ShipLook.plain(null, null, 0, 0) && !com.hexhaki.piece.fleet.ShipLook.plain(null, null, 1, 0)
            && !com.hexhaki.piece.fleet.ShipLook.plain(null, null, 0, 1), "as built only in her standard livery and heraldic sails");
    }

    /**
     * The counter as the menu has it (ui/CounterView): a ship whose parts are not all there is greyed and says so, one with no berth with the
     * berth's reason, a finished one is launched; creative pays nothing; with no ship at the dock, refit and the next hull give the reason;
     * with the sloop at the dock, the brig is offered for her hull and the parts she carries more of; a part's recipe opens on the stage in
     * her place, its own parts from there, and closes the way it came.
     */
    static void counter() throws Exception {
        com.hexhaki.piece.ui.CounterView.State s = new com.hexhaki.piece.ui.CounterView.State();
        java.util.List<String> hulls = com.hexhaki.piece.fleet.Shipyard.hulls();
        java.util.List<String> why = java.util.List.of("", "No open water near this yard where she fits", "", "", "", "", "", "", "", "");
        com.hexhaki.piece.ui.CounterView.fill(s, "Tomas the Shipwright", hulls, why, -1, null, "", 100, "No ship of one's own lies at this dock", "",
            false, m -> 0);
        Check.that(!com.hexhaki.piece.ui.CounterView.enabled(s, "build") && com.hexhaki.piece.ui.CounterView.why(s, "build").equals("Parts still missing"),
            "a ship whose parts are not there: greyed, and why");
        s.pick = 1;
        Check.that(com.hexhaki.piece.ui.CounterView.why(s, "build").startsWith("No open water"), "a ship with no berth: why");
        // 1.8.7: the hulls by size: a size's tab shows its hulls, every one of them within reach of the mouse; 1.8.9: the captains'
        // designs on the New ships tab alone, the pirates' and the Marines' on Build a ship
        for (int[] screen : new int[][] {{640, 360}, {427, 240}, {320, 240}}) {
            com.hexhaki.piece.ui.CreationView.Layout l = com.hexhaki.piece.ui.CounterView.layout(screen[0], screen[1]);
            java.util.Set<Integer> seen = new java.util.TreeSet<>();
            for (int tab : new int[] {com.hexhaki.piece.ui.CounterView.NEW, com.hexhaki.piece.ui.CounterView.BUILD}) {
                boolean designs = tab == com.hexhaki.piece.ui.CounterView.NEW;
                int before = load(hulls.get(s.pick)).tier;
                Check.that(com.hexhaki.piece.ui.CounterView.click(s, find(l, s, "tab:" + tab)) && load(hulls.get(s.pick)).design == designs
                    && load(hulls.get(s.pick)).tier == before, "the tab opens on a hull of its own, of the size looked at: " + hulls.get(s.pick));
                for (int tier = 1; tier <= 3; tier++) {
                    Check.that(com.hexhaki.piece.ui.CounterView.click(s, find(l, s, "size:" + tier)), "the size's tab: " + tier);
                    for (int i = 0; i < hulls.size(); i++) {
                        ShipType one = load(hulls.get(i));
                        if (one.tier == tier && one.design != designs) {
                            Check.that(find(l, s, "pick:" + i) == null, hulls.get(i) + ": not on tab " + tab);
                        } else if (one.tier == tier) {
                            Check.that(com.hexhaki.piece.ui.CounterView.click(s, find(l, s, "pick:" + i)) && s.pick == i, "her card: " + hulls.get(i));
                            Check.that(hulls.get(i).equals(com.hexhaki.piece.ui.CounterView.staged(s)), "and she is on the stage");
                            seen.add(i);
                        }
                    }
                }
            }
            Check.that(seen.size() == hulls.size(), "every hull can be picked: " + seen);
        }
        Check.that(!com.hexhaki.piece.ui.CounterView.enabled(s, "refit") && com.hexhaki.piece.ui.CounterView.why(s, "next").startsWith("No ship"),
            "no ship at the dock: refit and the next hull say so");
        com.hexhaki.piece.ui.CounterView.fill(s, "Tomas the Shipwright", hulls, why, -1, null, "", 100, "", "", false,
            m -> m.equals("hexhaki:fleet_pirate_brig") ? 1 : 0);
        s.pick = 3;
        Check.that(com.hexhaki.piece.ui.CounterView.enabled(s, "build") && s.hulls.get(3).finished(), "a finished ship in the pack: launched");
        java.util.Map<String, Integer> bag = new java.util.HashMap<>();
        for (com.hexhaki.piece.fleet.Shipwright.Part p : com.hexhaki.piece.fleet.ShipParts.cost("hexhaki:fleet_cinderfin_sloop")) {
            bag.put(p.material(), p.count());
        }
        com.hexhaki.piece.ui.CounterView.fill(s, "Tomas the Shipwright", hulls, why, -1, null, "", 100, "", "", false, m -> bag.getOrDefault(m, 0));
        s.pick = 0;
        Check.that(com.hexhaki.piece.ui.CounterView.enabled(s, "build"), "all her parts there: built");
        com.hexhaki.piece.ui.CounterView.fill(s, "Tomas the Shipwright", hulls, why, 42, load("cinderfin_sloop"), "Wren", 80, "", "", true, m -> 0);
        Check.that(com.hexhaki.piece.ui.CounterView.enabled(s, "build") && com.hexhaki.piece.ui.CounterView.enabled(s, "refit")
            && com.hexhaki.piece.ui.CounterView.enabled(s, "next"), "creative: free");
        Check.that("pirate_brig".equals(s.next) && s.nextCost.size() == 3 && "sloop hull".equals(s.back), "her next hull, what it takes, what comes back: "
            + s.next + " " + s.nextCost + " " + s.back);
        s.tab = com.hexhaki.piece.ui.CounterView.NEXT;
        Check.that("pirate_brig".equals(com.hexhaki.piece.ui.CounterView.staged(s)), "the stage shows the brig on the Next hull tab");
        s.tab = com.hexhaki.piece.ui.CounterView.REFIT;
        Check.that("cinderfin_sloop".equals(com.hexhaki.piece.ui.CounterView.staged(s)), "and her on the Refit tab");
        s.tab = com.hexhaki.piece.ui.CounterView.BUILD;
        s.pick = 7;
        for (int[] screen : new int[][] {{640, 360}, {427, 240}, {320, 240}}) {
            com.hexhaki.piece.ui.CreationView.Layout l = com.hexhaki.piece.ui.CounterView.layout(screen[0], screen[1]);
            // the flagship's hull, middle of the bottom row of her grid; then the brig hull, middle of its own grid on the stage
            String hull = find(l, s, "part:hexhaki:ship_hull_flagship");
            Check.that(hull != null && com.hexhaki.piece.ui.CounterView.click(s, hull) && com.hexhaki.piece.ui.CounterView.staged(s).isEmpty(),
                "a part clicked: its recipe on the stage");
            String inner = find(l, s, "part:hexhaki:ship_hull_brig");
            Check.that(inner != null && com.hexhaki.piece.ui.CounterView.click(s, inner) && s.open.size() == 2, "and a part of it from there");
            for (int k = 0; k < 2; k++) {
                Check.that(com.hexhaki.piece.ui.CounterView.click(s, find(l, s, "back")), "back");
            }
            Check.that(s.open.isEmpty() && "vermilion_wyrm".equals(com.hexhaki.piece.ui.CounterView.staged(s)) && find(l, s, "build") != null,
                "to the ship; the button where the grid does not cover it");
        }
    }

    /** {@code what} if some place of the counter answers it (null: none). */
    private static String find(com.hexhaki.piece.ui.CreationView.Layout l, com.hexhaki.piece.ui.CounterView.State s, String what) {
        for (int y = 0; y < l.height(); y += 3) {
            for (int x = 0; x < l.width(); x += 3) {
                if (what.equals(com.hexhaki.piece.ui.CounterView.at(l, s, x, y))) {
                    return what;
                }
            }
        }
        return null;
    }

    /**
     * 5.0.2 (her sailing sound comes in gently as she gets under way, never all at once): her sailing sound (fleet/Sailing) silent while she is still or sinking; as she gathers way from a standstill (her own
     * ShipMotion, full sail set) it swells in, never more than a step a tick, taking seconds to come up; as she stops it dies away the
     * same; heard from her keel line's nearest point, inside her length.
     */
    static void sailing(ShipType t) {
        Check.near(com.hexhaki.piece.fleet.Sailing.target(0.0, false), 0.0, 1e-12, "still: silent");
        Check.near(com.hexhaki.piece.fleet.Sailing.target(0.3, true), 0.0, 1e-12, "sinking: silent");
        Check.near(com.hexhaki.piece.fleet.Sailing.target(com.hexhaki.piece.fleet.Sailing.FULL, false), 1.0, 1e-12, "full sail: all of it");
        com.hexhaki.piece.fleet.ShipMotion m = new com.hexhaki.piece.fleet.ShipMotion();
        m.anchored = false;
        for (int i = 0; i < 4; i++) {
            m.setSails(1);
        }
        double level = 0.0;
        int heard = -1;
        int full = -1;
        for (int tick = 0; tick < 2000; tick++) {
            m.step(0);
            double next = com.hexhaki.piece.fleet.Sailing.step(level, com.hexhaki.piece.fleet.Sailing.target(m.speed, false));
            Check.that(next - level <= com.hexhaki.piece.fleet.Sailing.RISE + 1e-12 && level - next <= com.hexhaki.piece.fleet.Sailing.FALL + 1e-12,
                "never a jump (tick " + tick + ")");
            level = next;
            heard = heard < 0 && level > 0.0 ? tick : heard;
            full = full < 0 && level > 0.999 ? tick : full;
        }
        Check.that(heard >= 0 && heard < 20, "it starts as soon as she moves (" + heard + ")");
        Check.that(full > 60, "and swells in over seconds, never popping out of nowhere (full after " + full + " ticks)");
        m.anchored = true;
        int quiet = -1;
        for (int tick = 0; tick < 400 && quiet < 0; tick++) {
            m.step(0);
            level = com.hexhaki.piece.fleet.Sailing.step(level, com.hexhaki.piece.fleet.Sailing.target(m.speed, false));
            quiet = level <= 0.0 ? tick : -1;
        }
        Check.that(quiet > 30 && quiet < 200, "anchored it dies away over seconds (" + quiet + " ticks)");
        // 5.1.5 (very low volumes; while one of her sounds plays, no other starts until it finishes)
        Check.that(com.hexhaki.piece.fleet.Sailing.LEAST >= 0.6 && com.hexhaki.piece.fleet.Sailing.VOLUME >= 1.0F,
            "heard well from a crawl, all of it at full sail");
        Check.near(com.hexhaki.piece.fleet.Sailing.heard(1.0, 0.0), 1.0, 1e-12, "beside her: all of it");
        Check.near(com.hexhaki.piece.fleet.Sailing.heard(1.0, com.hexhaki.piece.fleet.Sailing.REACH), 0.0, 1e-12, "at her reach: none");
        Check.that(com.hexhaki.piece.fleet.Sailing.pick(new double[] {0.0, 0.0}, -1, -1) == -1, "no ship under way: no sound");
        Check.that(com.hexhaki.piece.fleet.Sailing.pick(new double[] {0.2, 0.9, 0.5}, -1, -1) == 1, "the loudest of three: ONE sound");
        Check.that(com.hexhaki.piece.fleet.Sailing.pick(new double[] {0.2, 0.9, 0.5}, 0, -1) == 0, "the one she is aboard first");
        Check.that(com.hexhaki.piece.fleet.Sailing.pick(new double[] {0.2, 0.9, 0.5}, -1, 2) == 2,
            "the one already heard kept while she is heard (never hopping between ships)");
        Check.that(com.hexhaki.piece.fleet.Sailing.pick(new double[] {0.2, 0.9, 0.0}, -1, 2) == 1, "a ship stopped: the next heard");
        Check.that(com.hexhaki.piece.fleet.Sailing.pick(new double[] {0.0, 0.9}, 0, -1) == 1, "aboard a still ship: the one under way");
        double[] at = new double[3];
        com.hexhaki.piece.fleet.Sailing.source(t, 20.0, -500.0, at);
        Check.that(at[2] >= t.minZ - 1e-9 && at[2] <= t.maxZ + 1e-9 && at[0] == 0.0, "heard from her keel line, inside her length");
    }

    /**
     * 5.0.4 (the pack: "All ships start with zero guns, zero installed berths and zero shared cargo slots"; its docs/outfit_validation.json
     * counts each hull's mounts and kits): bare, she has no gun that needs a slot; every slot of hers is a kit the pack lists, as many of
     * each kind as it counts; fitted with every slot, she has all her mounts' guns. Returns her fully fitted.
     */
    @SuppressWarnings("unchecked")
    static ShipType outfits(ShipType t) throws Exception {
        Map<String, Object> v;
        try (ZipFile zip = new ZipFile(ZIP)) {
            // (1.8.7: a design carries the guns of her side's hull of her size)
            v = (Map<String, Object>) ((Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(read(zip, "docs/outfit_validation.json")))
                .get(t.design ? SeaShips.hull("pirate".equals(t.side), t.tier) : t.id);
        }
        Check.that(v != null, t.id + " is in the pack's outfit validation");
        Check.that(t.guns.size() == ((Double) v.get("barrels_at_purchase")).intValue(), t.id + ": bare, " + t.guns.size() + " guns as bought");
        Map<String, Integer> kinds = new java.util.TreeMap<>();
        for (ShipType.Slot slot : t.slots) {
            kinds.merge(slot.kind(), 1, Integer::sum);
        }
        Map<String, Integer> listed = new java.util.TreeMap<>();
        for (Map.Entry<String, Object> e : ((Map<String, Object>) v.get("available_outfits")).entrySet()) {
            listed.put(e.getKey(), ((Double) e.getValue()).intValue());
        }
        // 5.1.6: the cabin collection corrects every hull: her berths and chests are furniture in her rooms now (fleet/Dockyard),
        // no longer the pack's berth and chest kits' slots; her guns' slots are as the pack counts them
        listed.remove("berth_kit");
        listed.remove("cargo_chest_kit");
        Check.that(kinds.equals(listed), t.id + ": her slots " + kinds + " are the pack's gun kits " + listed);
        ShipType full = ShipTypes.fitted(t, t.slots.stream().map(ShipType.Slot::socket).toList());
        Check.that(full.guns.size() == ((Double) v.get("mounts")).intValue(), t.id + ": fitted, " + full.guns.size() + " guns, one a mount");
        Check.that(full.bare == t && t.bare == t && full.installed.size() == t.slots.size(), t.id + ": fitted from her bare hull");
        return full;
    }

    /**
     * 5.0.4 (the pack's catalog: the starters' topsail, sail area 1.16, mast mass 1.09, turn response 0.96): under full sail with the
     * topsail she sails faster and gathers way sooner than with her working rig, and turns a little slower; the working rig is as before.
     */
    static void rigs(ShipType t) {
        ShipType.Rig topsail = t.rig("topsail");
        Check.that(topsail != null && t.rig("working") != null, t.id + " has her working rig and a topsail");
        double[] speed = new double[2];
        int[] reach = new int[2];
        double[] turn = new double[2];
        for (int r = 0; r < 2; r++) {
            com.hexhaki.piece.fleet.ShipMotion m = new com.hexhaki.piece.fleet.ShipMotion();
            m.rig(r == 0 ? t.rig("working").factors() : topsail.factors());
            m.anchored = false;
            for (int i = 0; i < 4; i++) {
                m.setSails(1);
            }
            reach[r] = -1;
            for (int tick = 0; tick < 600; tick++) {
                m.step(0);
                if (reach[r] < 0 && m.speed >= com.hexhaki.piece.fleet.ShipMotion.SAIL_SPEED[com.hexhaki.piece.fleet.ShipMotion.SAIL_SPEED.length - 1] * 0.9) {
                    reach[r] = tick;
                }
            }
            speed[r] = m.speed;
            for (int tick = 0; tick < 100; tick++) {
                m.step(1);
            }
            turn[r] = m.yawRate;
        }
        Check.near(speed[0], com.hexhaki.piece.fleet.ShipMotion.SAIL_SPEED[com.hexhaki.piece.fleet.ShipMotion.SAIL_SPEED.length - 1], 1e-9, t.id + ": working rig, full sail as before");
        Check.near(speed[1] / speed[0], Math.sqrt(1.16), 1e-6, t.id + ": the topsail sails faster (" + speed[1] + ")");
        Check.that(reach[1] < reach[0], t.id + ": the topsail gathers way sooner (" + reach[1] + " < " + reach[0] + " ticks)");
        Check.that(turn[1] < turn[0] && turn[1] > turn[0] * 0.9, t.id + ": and turns a little slower (" + turn[1] + " < " + turn[0] + ")");
    }

    /**
     * 5.0.5 (a ship painted in colours of the player's choice, her flag drawn by the player): her paint groups (found
     * from her model's swatches, her sails last); her atlas painted keeps every pixel outside the painted parts, every alpha, the grain
     * (a darker pixel stays darker) and comes out near the colour asked; a flag cell drawn red is red on her ensign, shaded by its cloth.
     */
    static void look(ShipType t) throws Exception {
        Check.that(!t.paintGroups.isEmpty() && t.paintGroups.size() <= 11, t.id + " has parts to paint (" + t.paintGroups.size() + ")");
        Check.that(t.paintGroups.get(t.paintGroups.size() - 1).id().equals("sails"), t.id + ": her sails are the last part to paint");
        java.awt.image.BufferedImage img;
        try (java.io.InputStream in = FleetTests.class.getResourceAsStream("/assets/hexpiece/textures/entity/ship/" + ShipTypes.atlas(t.id) + ".png")) {
            if (in == null) {
                return; // (no built jar at hand)
            }
            img = javax.imageio.ImageIO.read(in);
        }
        int w = img.getWidth();
        int h = img.getHeight();
        int[] base = img.getRGB(0, 0, w, h, null, 0, w);
        int[] paint = com.hexhaki.piece.fleet.ShipLook.originalPaint(t);
        byte[] flag = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        Check.that(java.util.Arrays.equals(base, com.hexhaki.piece.fleet.ShipLook.apply(base, w, h, t.paintGroups, paint, flag)),
            t.id + ": as built, her atlas unchanged");
        for (int g = 0; g < t.paintGroups.size(); g++) {
            int[] p = paint.clone();
            int target = 0x2050A0;
            p[g] = target;
            int[] out = com.hexhaki.piece.fleet.ShipLook.apply(base, w, h, t.paintGroups, p, flag);
            int[] q = t.paintGroups.get(g).rects().get(0);
            long sr = 0;
            long sg = 0;
            long sb = 0;
            long n = 0;
            boolean outsideKept = true;
            boolean alphaKept = true;
            boolean grainKept = true;
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int i = y * w + x;
                    boolean in = false;
                    for (int[] r : t.paintGroups.get(g).rects()) {
                        in |= x >= r[0] && x < r[2] && y >= r[1] && y < r[3];
                    }
                    if (!in) {
                        outsideKept &= out[i] == base[i];
                        continue;
                    }
                    alphaKept &= (out[i] >>> 24) == (base[i] >>> 24);
                    if ((base[i] >>> 24) > 8) {
                        sr += out[i] >> 16 & 0xFF;
                        sg += out[i] >> 8 & 0xFF;
                        sb += out[i] & 0xFF;
                        n++;
                        if (x + 1 < q[2] && (base[i + 1] >>> 24) > 8 && luma(base[i]) + 4 < luma(base[i + 1])) {
                            grainKept &= luma(out[i]) <= luma(out[i + 1]) + 1e-9;
                        }
                    }
                }
            }
            String part = t.id + " " + t.paintGroups.get(g).id();
            Check.that(outsideKept, part + ": only that part is painted");
            Check.that(alphaKept, part + ": its alpha kept");
            Check.that(grainKept, part + ": its grain kept (a darker pixel stays darker)");
            Check.that(n > 0 && Math.abs(sr / n - 0x20) <= 12 && Math.abs(sg / n - 0x50) <= 12 && Math.abs(sb / n - 0xA0) <= 12,
                part + ": comes out near the colour asked (" + (n == 0 ? 0 : sr / n) + ", " + (n == 0 ? 0 : sg / n) + ", " + (n == 0 ? 0 : sb / n) + ")");
        }
        byte[] red = flag.clone();
        red[3 * com.hexhaki.piece.fleet.ShipLook.FLAG_W + 5] = 6; // red (the palette's sixth)
        int[] out = com.hexhaki.piece.fleet.ShipLook.apply(base, w, h, t.paintGroups, paint, red);
        int changed = 0;
        for (int dy = 0; dy < 3; dy++) {
            for (int dx = 0; dx < 3; dx++) {
                int i = (com.hexhaki.piece.fleet.ShipLook.FLAG_Y + 9 + dy) * w + com.hexhaki.piece.fleet.ShipLook.FLAG_X + 15 + dx;
                if ((base[i] >>> 24) > 0) {
                    int c = out[i];
                    Check.that((c >> 16 & 0xFF) > 2 * (c >> 8 & 0xFF) && (c >> 16 & 0xFF) > 2 * (c & 0xFF), t.id + ": a red flag cell is red");
                    changed++;
                }
            }
        }
        Check.that(changed > 0, t.id + ": her ensign has cloth where the flag is drawn");
        // 5.1.4 (no pack skull left showing behind a drawn flag): a drawn flag is all of her ensign: every undrawn cell her ensign's own
        // plain cloth (one colour, folds only), nothing outside the ensign touched
        int field = com.hexhaki.piece.fleet.ShipLook.field(base, w, h, com.hexhaki.piece.fleet.ShipLook.flagRect());
        int[] er = com.hexhaki.piece.fleet.ShipLook.flagRect();
        for (int i = 0; i < base.length; i++) {
            int x = i % w;
            int y = i / w;
            boolean inEnsign = x >= er[0] && x < er[2] && y >= er[1] && y < er[3];
            boolean cell = x >= 15 && x < 18 && y >= com.hexhaki.piece.fleet.ShipLook.FLAG_Y + 9 && y < com.hexhaki.piece.fleet.ShipLook.FLAG_Y + 12;
            if (!inEnsign && out[i] != base[i]) {
                Check.that(false, t.id + ": the flag drew outside her ensign at " + x + ", " + y);
            }
            if (inEnsign && !cell && (base[i] >>> 24) > 0) {
                int c = out[i];
                double k = com.hexhaki.piece.fleet.ShipLook.fold(x - er[0], er[2] - er[0]);
                Check.that(c == com.hexhaki.piece.fleet.ShipLook.shade(field, k, 255), t.id + ": an undrawn cell is her plain cloth (no emblem) at " + x + ", " + y);
            }
        }
        // her sails' heraldic tile: the drawn flag in place of the emblem; her name on her stern's plate (where she has them)
        byte[] mark = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        for (int cx = 10; cx < 22; cx++) {
            for (int cy = 4; cy < 12; cy++) {
                mark[cy * com.hexhaki.piece.fleet.ShipLook.FLAG_W + cx] = 13; // a block of blue (the palette's thirteenth)
            }
        }
        int[] composed = com.hexhaki.piece.fleet.ShipLook.compose(base, w, h, t, paint, mark, com.hexhaki.piece.fleet.ShipLook.HERALDIC, "Black Pearl");
        banners(t, base, w, h, paint, mark, composed, field);
        Check.that((t.namePlate != null) == (t.id.equals("cinderfin_sloop") || t.id.equals("tern_patrol_cutter")), t.id + ": a stern plate on the starters");
        if (t.namePlate != null) {
            int[] r = t.namePlate;
            int inkPixels = 0;
            for (int y = r[1]; y < r[3]; y++) {
                for (int x = r[0]; x < r[2]; x++) {
                    if (composed[y * w + x] != base[y * w + x]) {
                        inkPixels++;
                    }
                }
            }
            Check.that(inkPixels > 40, t.id + ": her name written on her plate (" + inkPixels + " pixels changed)");
            int[] unnamed = com.hexhaki.piece.fleet.ShipLook.compose(base, w, h, t, paint, mark, com.hexhaki.piece.fleet.ShipLook.HERALDIC, "");
            for (int y = r[1]; y < r[3]; y++) {
                for (int x = r[0]; x < r[2]; x++) {
                    Check.that(unnamed[y * w + x] == base[y * w + x], t.id + ": no name of her own: her plate as built");
                }
            }
        }
    }

    /**
     * 5.1.7 (every banner sail is the flag, filling the whole sail on every hull; the flag's black is true black): every hull has banner
     * sails;
     * a drawn flag is ALL of their tile (each pixel its cell's colour stretched over the tile, an undrawn cell her ensign's cloth, only
     * the seams shading it, every alpha kept); her sails' paint never reaches the banner tile while her sails are heraldic, and does
     * with plain cloth; the flag's Black is pure black on her banner sails and her ensign.
     */
    static void banners(ShipType t, int[] base, int w, int h, int[] paint, byte[] mark, int[] composed, int field) {
        int[] r = t.emblemTile;
        Check.that(r != null && r[0] == 0 && r[1] == 256 && r[2] == 256 && r[3] == 512, t.id + ": her banner sails' tile is (0,256)-(256,512)");
        if (r == null) {
            return;
        }
        // 5.1.8 (every sail of hers in the flag's colours): the brigs' and the flagships' other square sails are her flag too; the starters' jib keeps its cloth
        // (1.8.7: a design's sails all wear the one tile; the one beside it is her plain cloth, as the flagships' is)
        boolean starter = t.design || t.id.equals("cinderfin_sloop") || t.id.equals("tern_patrol_cutter");
        Check.that(t.flagTiles.size() == (starter ? 1 : 2) && java.util.Arrays.equals(t.flagTiles.get(0), r),
            t.id + ": her flag fills " + t.flagTiles.size() + " tiles");
        Check.that(starter || java.util.Arrays.equals(t.flagTiles.get(1), new int[] {256, 256, 512, 512}),
            t.id + ": her other square sails' tile (256,256)-(512,512) is her flag too");
        for (int[] q : t.flagTiles) {
            int tw = q[2] - q[0];
            int th = q[3] - q[1];
            int wrong = 0;
            for (int y = q[1]; y < q[3]; y++) {
                for (int x = q[0]; x < q[2]; x++) {
                    int cell = (y - q[1]) * com.hexhaki.piece.fleet.ShipLook.FLAG_H / th * com.hexhaki.piece.fleet.ShipLook.FLAG_W
                        + (x - q[0]) * com.hexhaki.piece.fleet.ShipLook.FLAG_W / tw;
                    int colour = mark[cell] > 0 ? com.hexhaki.piece.fleet.ShipLook.PALETTE[mark[cell] - 1] : field;
                    int want = com.hexhaki.piece.fleet.ShipLook.shade(colour, com.hexhaki.piece.fleet.ShipLook.seam(x - q[0], y - q[1], tw, th),
                        base[y * w + x] >>> 24);
                    wrong += composed[y * w + x] == want ? 0 : 1;
                }
            }
            Check.that(wrong == 0, t.id + ": her drawn flag is all of tile " + java.util.Arrays.toString(q) + " (" + wrong + " pixels otherwise)");
        }
        // her sails painted, no flag drawn: the banner tile as built, her other sails painted
        int[] p = paint.clone();
        p[p.length - 1] = 0x20A040;
        byte[] none = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        int[] heraldic = com.hexhaki.piece.fleet.ShipLook.compose(base, w, h, t, p, none, com.hexhaki.piece.fleet.ShipLook.HERALDIC, "");
        boolean kept = true;
        for (int y = r[1]; y < r[3]; y++) {
            for (int x = r[0]; x < r[2]; x++) {
                kept &= heraldic[y * w + x] == base[y * w + x];
            }
        }
        Check.that(kept, t.id + ": her sails' paint leaves her banner sails as they are (they are her flag)");
        int others = 0;
        for (int y = 256; y < 512; y++) {
            for (int x = 256; x < 512; x++) {
                others += heraldic[y * w + x] != base[y * w + x] ? 1 : 0;
            }
        }
        Check.that(others > 1000, t.id + ": her plain sails are painted (" + others + " pixels)");
        if (t.sailCloth != null) {
            int[] plain = com.hexhaki.piece.fleet.ShipLook.compose(base, w, h, t, p, none, com.hexhaki.piece.fleet.ShipLook.PLAIN, "");
            int[] cloth = com.hexhaki.piece.fleet.ShipLook.cloth(base, w, h, t.sailCloth);
            int painted = 0;
            for (int y = r[1]; y < r[3]; y++) {
                for (int x = r[0]; x < r[2]; x++) {
                    painted += plain[y * w + x] != cloth[y * w + x] ? 1 : 0;
                }
            }
            Check.that(painted > 1000, t.id + ": plain cloth has no banner: her paint reaches those sails too (" + painted + " pixels)");
            // 5.2.3 (a flagship in plain cloth showed a drawn flag on her banner only): a drawn flag fills her banner sails and her other square sails in plain cloth too, her paint never on them
            int[] flagged = com.hexhaki.piece.fleet.ShipLook.compose(base, w, h, t, p, mark, com.hexhaki.piece.fleet.ShipLook.PLAIN, "");
            for (int[] q : t.flagTiles) {
                int tw = q[2] - q[0];
                int th = q[3] - q[1];
                int wrong = 0;
                for (int y = q[1]; y < q[3]; y++) {
                    for (int x = q[0]; x < q[2]; x++) {
                        int cell = (y - q[1]) * com.hexhaki.piece.fleet.ShipLook.FLAG_H / th * com.hexhaki.piece.fleet.ShipLook.FLAG_W
                            + (x - q[0]) * com.hexhaki.piece.fleet.ShipLook.FLAG_W / tw;
                        int colour = mark[cell] > 0 ? com.hexhaki.piece.fleet.ShipLook.PALETTE[mark[cell] - 1] : field;
                        int want = com.hexhaki.piece.fleet.ShipLook.shade(colour, com.hexhaki.piece.fleet.ShipLook.seam(x - q[0], y - q[1], tw, th),
                            cloth[y * w + x] >>> 24);
                        wrong += flagged[y * w + x] == want ? 0 : 1;
                    }
                }
                Check.that(wrong == 0, t.id + ": plain cloth, a flag drawn: her flag is all of tile " + java.util.Arrays.toString(q) + " ("
                    + wrong + " pixels otherwise)");
            }
        }
        // the flag's Black: pure black on her banner sails and her ensign
        byte[] black = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        java.util.Arrays.fill(black, (byte) 4);
        Check.that(com.hexhaki.piece.fleet.ShipLook.PALETTE[3] == 0x000000, "the flag's Black is pure black");
        int[] dark = com.hexhaki.piece.fleet.ShipLook.compose(base, w, h, t, paint, black, com.hexhaki.piece.fleet.ShipLook.HERALDIC, "");
        int grey = 0;
        int[] er = com.hexhaki.piece.fleet.ShipLook.flagRect();
        java.util.List<int[]> blackTiles = new java.util.ArrayList<>(t.flagTiles);
        blackTiles.add(er);
        for (int[] q : blackTiles) {
            for (int y = q[1]; y < q[3]; y++) {
                for (int x = q[0]; x < q[2]; x++) {
                    int c = dark[y * w + x];
                    grey += (c >>> 24) > 0 && (c & 0xFFFFFF) != 0 ? 1 : 0;
                }
            }
        }
        Check.that(grey == 0, t.id + ": a black flag is pure black on her banner sails and her ensign (" + grey + " pixels not)");
    }

    static double luma(int argb) {
        return 0.299 * (argb >> 16 & 0xFF) + 0.587 * (argb >> 8 & 0xFF) + 0.114 * (argb & 0xFF);
    }

    /** 5.0.5: what the server accepts of a look, a name as kept, the flag's tools, the colour picker's sums. */
    static void lookRules() throws Exception {
        ShipType t = load("cinderfin_sloop");
        int[] paint = com.hexhaki.piece.fleet.ShipLook.originalPaint(t);
        byte[] flag = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        Check.that(com.hexhaki.piece.fleet.ShipLook.valid(t, paint, flag), "a look as built is valid");
        Check.that(!com.hexhaki.piece.fleet.ShipLook.valid(t, new int[paint.length + 1], flag), "too many paints refused");
        Check.that(!com.hexhaki.piece.fleet.ShipLook.valid(t, paint, new byte[10]), "a flag of the wrong size refused");
        byte[] bad = flag.clone();
        bad[0] = 17;
        Check.that(!com.hexhaki.piece.fleet.ShipLook.valid(t, paint, bad), "a flag colour past the palette refused");
        int[] badPaint = paint.clone();
        badPaint[0] = 0x1000000;
        Check.that(!com.hexhaki.piece.fleet.ShipLook.valid(t, badPaint, flag), "a paint past 24 bits refused");
        Check.that(com.hexhaki.piece.fleet.ShipLook.cleanName("\u00A7cBad\nName   x").equals("cBadName x"), "a name loses formatting codes and controls");
        Check.that(com.hexhaki.piece.fleet.ShipLook.cleanName("A very long name that goes on and on").length() <= com.hexhaki.piece.fleet.ShipLook.NAME_MAX,
            "a name is kept short");
        byte[] f = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        com.hexhaki.piece.fleet.ShipLook.fill(f, 3, 3, (byte) 5);
        boolean all = true;
        for (byte b : f) {
            all &= b == 5;
        }
        Check.that(all, "a fill of a blank flag fills it all");
        f = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        com.hexhaki.piece.fleet.ShipLook.brush(f, 2, 4, 1, true, (byte) 7);
        Check.that(f[4 * 32 + 2] == 7 && f[4 * 32 + 29] == 7, "the mirrored brush draws both sides");
        for (int rgb : new int[] {0x000000, 0xFFFFFF, 0x2050A0, 0xB02E26, 0x7FFF00}) {
            double[] hsv = com.hexhaki.piece.fleet.ShipLook.toHsv(rgb);
            int back = com.hexhaki.piece.fleet.ShipLook.hsv(hsv[0], hsv[1], hsv[2]);
            for (int sh = 0; sh <= 16; sh += 8) {
                Check.that(Math.abs((back >> sh & 0xFF) - (rgb >> sh & 0xFF)) <= 1, "HSV round trip of " + Integer.toHexString(rgb));
            }
        }
        Check.that(com.hexhaki.piece.fleet.ShipLook.parseHex("#abc") == 0xAABBCC && com.hexhaki.piece.fleet.ShipLook.parseHex("zz") == -1
            && com.hexhaki.piece.fleet.ShipLook.parseHex("A0B1C2") == 0xA0B1C2, "hex colours read");
    }

    /**
     * 5.1.0 (the pack's prompt: alerts "on transitions ... Prioritize sinking over lesser warnings ... hysteresis, deduplication ... A new
     * boarder may receive the active critical alert once"): a hull run down and patched again warns once a step, worst first, never twice
     * in a row while it wavers about a line, and again after it has been patched well above it.
     */
    static void hullAlerts() {
        int level = com.hexhaki.piece.fleet.HullAlerts.FINE;
        java.util.List<String> heard = new java.util.ArrayList<>();
        double[] hull = {1.0, 0.6, 0.49, 0.51, 0.48, 0.52, 0.3, 0.24, 0.26, 0.24, 0.2, 0.4, 0.49, 0.7, 0.45, 0.1};
        for (double f : hull) {
            int now = com.hexhaki.piece.fleet.HullAlerts.level(f, false, level);
            String a = com.hexhaki.piece.fleet.HullAlerts.alert(level, now);
            if (a != null) {
                heard.add(a);
            }
            level = now;
        }
        int sinking = com.hexhaki.piece.fleet.HullAlerts.level(0.0, true, level);
        String last = com.hexhaki.piece.fleet.HullAlerts.alert(level, sinking);
        heard.add(last);
        Check.that(heard.equals(java.util.List.of("Repairs needed", "Taking on water", "Repairs needed", "Taking on water", "Ship sinking")),
            "hull alerts: once a step on the way down, again only after a real patch, sinking last (" + heard + ")");
        Check.that(com.hexhaki.piece.fleet.HullAlerts.critical(com.hexhaki.piece.fleet.HullAlerts.SINKING)
            && !com.hexhaki.piece.fleet.HullAlerts.critical(com.hexhaki.piece.fleet.HullAlerts.REPAIRS), "hull alerts: a boarder told only a critical one");
        Check.that((com.hexhaki.piece.fleet.HullAlerts.colour(1.0) >> 8 & 0xFF) > 200 && (com.hexhaki.piece.fleet.HullAlerts.colour(0.0) >> 16 & 0xFF) > 200,
            "hull strip: green when whole, red when gone");
    }

    /**
     * 5.1.1 (the pack's prompt: "the closest compatible, empty, visible socket within reach ... occupied, incompatible ... distinct
     * feedback"): a deck cannon kit pointed from her deck at her port gun's slot fits it; fitted, the slot is taken; a berth kit there is
     * the wrong kind; looking away, nothing; every kit kind of hers is one the hammer makes.
     */
    static void kitPick(ShipType t) {
        ShipType.Slot gun = null;
        for (ShipType.Slot slot : t.slots) {
            if (slot.kind().equals("deck_cannon_kit") && gun == null) {
                gun = slot;
            }
            Check.that(com.hexhaki.piece.fleet.Shipwright.KITS.contains(slot.kind()), t.id + ": a kit is made for her " + slot.kind() + " slots");
        }
        Check.that(gun != null, t.id + " has a deck cannon slot");
        double[] m = com.hexhaki.piece.fleet.KitPick.middle(gun);
        double[] eye = {m[0] * 0.3, t.deckY + 1.62, m[2] + 2.5};
        double[] look = {m[0] - eye[0], m[1] - eye[1], m[2] - eye[2]};
        double len = Math.sqrt(look[0] * look[0] + look[1] * look[1] + look[2] * look[2]);
        for (int k = 0; k < 3; k++) {
            look[k] /= len;
        }
        int index = t.slots.indexOf(gun);
        com.hexhaki.piece.fleet.KitPick.Pick fits = com.hexhaki.piece.fleet.KitPick.pick(t, java.util.Set.of(), "deck_cannon_kit", eye, look);
        Check.that(fits != null && fits.slot() == index && fits.state() == com.hexhaki.piece.fleet.KitPick.FITS,
            "kit aim: a deck cannon kit fits the gun slot it points at (" + fits + ")");
        com.hexhaki.piece.fleet.KitPick.Pick taken = com.hexhaki.piece.fleet.KitPick.pick(t, java.util.Set.of(gun.socket()), "deck_cannon_kit", eye, look);
        Check.that(taken == null || taken.slot() != index || taken.state() == com.hexhaki.piece.fleet.KitPick.TAKEN,
            "kit aim: a fitted slot is taken (" + taken + ")");
        com.hexhaki.piece.fleet.KitPick.Pick wrong = com.hexhaki.piece.fleet.KitPick.pick(t, java.util.Set.of(), "berth_kit", eye, look);
        Check.that(wrong == null || wrong.slot() != index || wrong.state() == com.hexhaki.piece.fleet.KitPick.WRONG,
            "kit aim: a berth kit at a gun slot is the wrong kind (" + wrong + ")");
        double[] away = {-look[0], -look[1], -look[2]};
        com.hexhaki.piece.fleet.KitPick.Pick none = com.hexhaki.piece.fleet.KitPick.pick(t, java.util.Set.of(), "deck_cannon_kit", eye, away);
        Check.that(none == null || none.slot() != index, "kit aim: looking away from it, not that slot");
    }

    static String read(ZipFile zip, String entry) throws Exception {
        return new String(zip.getInputStream(zip.getEntry("HexPiece_Fleet/" + entry)).readAllBytes(), StandardCharsets.UTF_8);
    }

    /**
     * 5.3.8 (sea exploration): the sea's own ships. The biggest the rarest (the tiers' weights fall and sum to one, and
     * rolls land on them in those shares); half pirates, half Marines; each side has a hull of each tier; a bigger hull a bigger crew;
     * her rudder takes the short way round and holds amidships on course; at her helm the autopilot brings her round to a new course and
     * holds it without hunting, the short way across north; her flags are valid canvases for every hull, a pirate's with its skull's
     * white or yellow (each crew its own: hundreds of different ones), a Marine's the Navy's one emblem, blue and white; her names fit a name plate; she goes only after GONE_AFTER
     * ticks alone, and her ring of coming lies well inside her going.
     */
    static void seaShips() throws Exception {
        com.hexhaki.piece.world.Seas.Sea home = com.hexhaki.piece.world.Seas.Sea.EAST_BLUE;
        double biggest = 0.0;
        for (double[] weights : SeaShips.TIER_WEIGHT) {
            double sum = weights[0] + weights[1] + weights[2];
            Check.that(weights.length == 3 && Math.abs(sum - 1.0) < 1e-9, "sea ships: the tiers' weights sum to one (" + sum + ")");
            Check.that(weights[2] > biggest, "sea ships: a flagship likelier in every next sea");
            biggest = weights[2];
        }
        Check.that(SeaShips.TIER_WEIGHT.length == com.hexhaki.piece.world.Seas.Sea.values().length, "sea ships: every sea has its ships");
        for (int i = 1; i < 3; i++) {
            Check.that(SeaShips.TIER_WEIGHT[0][i] < SeaShips.TIER_WEIGHT[0][i - 1], "sea ships: tier " + (i + 1) + " rarer than the one below in the East Blue");
        }
        Check.that(SeaShips.tier(home, 0.0) == 1 && SeaShips.tier(home, 0.61) == 1 && SeaShips.tier(home, 0.63) == 2 && SeaShips.tier(home, 0.91) == 2
            && SeaShips.tier(home, 0.93) == 3 && SeaShips.tier(home, 0.99999) == 3, "sea ships: the rolls' tiers at the edges");
        java.util.Random r = new java.util.Random(538L);
        int[] count = new int[4];
        int pirates = 0;
        int n = 200000;
        for (int i = 0; i < n; i++) {
            count[SeaShips.tier(home, r.nextDouble())]++;
            pirates += SeaShips.pirate(r.nextDouble()) ? 1 : 0;
        }
        for (int t = 1; t <= 3; t++) {
            Check.that(Math.abs(count[t] / (double) n - SeaShips.TIER_WEIGHT[0][t - 1]) < 0.005, "sea ships: tier " + t + " comes "
                + count[t] + " times in " + n);
        }
        Check.that(count[3] < count[2] && count[2] < count[1], "sea ships: the biggest the rarest");
        Check.that(Math.abs(pirates / (double) n - 0.5) < 0.005, "sea ships: half pirates, half Marines (" + pirates + ")");
        for (String side : new String[] {"pirate", "marine"}) {
            for (int tier = 1; tier <= 3; tier++) {
                int found = 0;
                for (String id : ShipTypes.IDS) {
                    ShipType t = load(id);
                    found += !t.design && side.equals(t.side) && t.tier == tier ? 1 : 0;
                }
                Check.that(found == 1, "sea ships: the " + side + "s' tier " + tier + " hull (" + found + ")");
            }
        }
        for (int tier = 1; tier <= 3; tier++) {
            Check.that(SeaShips.crew(tier) >= 3 && (tier == 1 || SeaShips.crew(tier) > SeaShips.crew(tier - 1)), "sea ships: tier " + tier
                + "'s crew " + SeaShips.crew(tier));
            Check.that(SeaShips.officers(tier) == (tier == 1 ? 0 : 1), "sea ships: tier " + tier + "'s officers");
        }
        // her rudder
        Check.that(SeaShips.rudder(0.0, Math.toRadians(10)) == 1 && SeaShips.rudder(0.0, Math.toRadians(-10)) == -1
            && SeaShips.rudder(0.0, Math.toRadians(3)) == 0 && SeaShips.rudder(Math.toRadians(720), Math.toRadians(-2)) == 0,
            "sea ships: starboard to a bigger yaw, port to a smaller, amidships on course (whole turns aside)");
        Check.that(SeaShips.rudder(Math.toRadians(170), Math.toRadians(-170)) == 1 && SeaShips.rudder(Math.toRadians(-170), Math.toRadians(170)) == -1,
            "sea ships: the short way round across north");
        for (double a = -20.0; a <= 20.0; a += 0.37) {
            double w = SeaShips.wrap(a);
            Check.that(w >= -Math.PI && w <= Math.PI && Math.abs(Math.sin(w) - Math.sin(a)) < 1e-9 && Math.abs(Math.cos(w) - Math.cos(a)) < 1e-9,
                "sea ships: wrap(" + a + ")");
        }
        // at her helm: round to a new course and held there, the short way
        double[][] turns = {{0.0, 90.0}, {0.0, -120.0}, {170.0, -170.0}, {-150.0, 160.0}, {45.0, 45.0 + SeaShips.VEER}};
        for (double[] turn : turns) {
            ShipMotion m = new ShipMotion();
            m.anchored = false;
            m.setSails(SeaShips.CRUISE);
            Frame f = new Frame(0.0, 0.0, 0.0, Math.toRadians(turn[0]));
            Frame next = new Frame();
            double want = Math.toRadians(turn[1]);
            double shortWay = Math.abs(SeaShips.wrap(want - f.yaw));
            double worst = 0.0;
            double late = 0.0;
            for (int tick = 0; tick < 1200; tick++) {
                m.step(SeaShips.rudder(f.yaw, want));
                m.advance(f, next);
                f.set(next);
                worst = Math.max(worst, Math.abs(SeaShips.wrap(want - f.yaw)));
                if (tick >= 900) {
                    late = Math.max(late, Math.abs(Math.toDegrees(SeaShips.wrap(want - f.yaw))));
                }
            }
            Check.that(worst <= shortWay + Math.toRadians(8.0), "sea ships: from " + turn[0] + " to " + turn[1] + " the short way ("
                + Math.toDegrees(worst) + " degrees off at worst)");
            Check.that(late <= SeaShips.ON_COURSE + 4.0, "sea ships: from " + turn[0] + " to " + turn[1] + " she holds her course (" + late
                + " degrees off at most, late on)");
        }
        // her flags and names
        ShipType hull = load(ShipTypes.IDS[0]);
        java.util.Set<String> designs = new java.util.HashSet<>();
        for (long seed = 0; seed < 300; seed++) {
            for (boolean pirate : new boolean[] {true, false}) {
                byte[] flag = SeaFlags.of(pirate, seed * 7919L + 13L);
                Check.that(ShipLook.valid(hull, ShipLook.originalPaint(hull), flag), "sea ships: flag " + seed + (pirate ? " (pirate)" : " (marine)")
                    + " a valid canvas");
                boolean[] has = new boolean[17];
                int drawn = 0;
                for (byte b : flag) {
                    has[b] = true;
                    drawn += b != 0 ? 1 : 0;
                }
                Check.that(drawn == flag.length, "sea ships: flag " + seed + " drawn all over (" + drawn + ")");
                Check.that(pirate ? has[1] || has[8] : has[13] && has[1], "sea ships: flag " + seed + (pirate ? "'s skull white or yellow"
                    : " Marine blue and white"));
                designs.add(pirate + java.util.Arrays.toString(flag));
                String name = SeaShips.name(pirate, seed * 31L + 5L);
                Check.that(!name.isEmpty() && name.length() <= 24 && ShipLook.cleanName(name).equals(name), "sea ships: the name " + name
                    + " fits her name plate");
            }
        }
        long pirateDesigns = designs.stream().filter(d -> d.startsWith("true")).count();
        Check.that(pirateDesigns >= 150, "sea ships: 300 pirate crews' flags, " + pirateDesigns + " different ones (each crew its own)");
        Check.that(designs.size() - pirateDesigns == 2, "sea ships: the Marines' one emblem, blue on white or white on blue ("
            + (designs.size() - pirateDesigns) + ")");
        Check.that(!SeaShips.gone(SeaShips.GONE_AFTER - 1) && SeaShips.gone(SeaShips.GONE_AFTER), "sea ships: she goes after GONE_AFTER ticks alone");
        // done here she leaves once she is off and nobody looks; frozen where the world moves nothing, she goes, in the end whoever looks
        Check.that(!SeaShips.over(SeaShips.LEFT - 1.0, 0, false, 0) && SeaShips.over(SeaShips.LEFT, 0, false, 0)
            && !SeaShips.over(SeaShips.LEFT, 0, true, 9000) && !SeaShips.over(500.0, 0, false, -1), "sea ships: out of sight before she goes");
        Check.that(!SeaShips.over(SeaShips.LEFT_SHUT, 0, false, SeaShips.LINGERS - 1) && SeaShips.over(SeaShips.LEFT_SHUT, 0, false, SeaShips.LINGERS)
            && !SeaShips.over(SeaShips.LEFT_SHUT - 1.0, 0, false, 9000), "sea ships: one shut in a bay goes as well, never from under anybody");
        Check.that(!SeaShips.over(200.0, SeaShips.FROZEN - 20, false, -1) && SeaShips.over(200.0, SeaShips.FROZEN, false, -1)
            && !SeaShips.over(200.0, SeaShips.FROZEN, true, -1) && SeaShips.over(200.0, SeaShips.FROZEN_SEEN, true, -1),
            "sea ships: none lies frozen on the horizon");
        Check.that(SeaShips.AROUND >= 256.0 && SeaShips.MOST_AROUND <= 2 && SeaShips.STAYS <= 6000 && SeaShips.LEFT < 128.0,
            "sea ships: one on the horizon counts, and none stays for good");
        Check.that(SeaShips.WRECK_LIES <= 2400 && SeaShips.WRECK_GOES * SeaShips.WRECK_DIVES > 24.0, "sea ships: a wreck goes down into the floor, masts and all");
        Check.that(SeaShips.FAR + 64.0 <= SeaShips.GONE && SeaShips.NEAR < SeaShips.FAR && SeaShips.GONE_AFTER >= 600,
            "sea ships: she comes up well inside her going, and goes only after half a minute alone");
        Check.that(SeaShips.MOST_AROUND >= 1 && SeaShips.MOST >= SeaShips.MOST_AROUND && SeaShips.HOME > SeaShips.FAR,
            "sea ships: her caps and the harbour's room");
    }

    /**
     * 5.3.9 (the sea exploration's item 4, "pirates usually fight marines"): the sea's own ships at war (fleet/SeaBattle). Her bearing
     * points her bow at her foe; far off she makes for her under every sail; near, with guns on her beams, she lays her side to her (the
     * side nearer her heading) and too near bears away; with only a bow gun she runs at her and away. Her gun crews' elevation sends the
     * ball on its own flight (FleetShot) to the mark, the low shot, and none past its reach. Every hull's guns: the broadside ones bear on
     * their beam, a bow gun on neither, and only the cutter fights bow on. Two ships of every size meeting from any side close and circle
     * in range, their guns bearing much of the time, never touching.
     */
    static void seaBattle() throws Exception {
        for (int i = 0; i < 36; i++) {
            double a = Math.toRadians(i * 10 + 3);
            double tx = Math.cos(a) * 50.0;
            double tz = Math.sin(a) * 50.0;
            double b = com.hexhaki.piece.fleet.SeaBattle.bearing(0.0, 0.0, tx, tz);
            Check.that(Math.abs(-Math.sin(b) * 50.0 - tx) < 1e-6 && Math.abs(Math.cos(b) * 50.0 - tz) < 1e-6, "sea battle: bearing " + i
                + " along her bow");
        }
        double room = 20.0;
        double far = room + com.hexhaki.piece.fleet.SeaBattle.CLOSE + 1.0;
        double near = room + com.hexhaki.piece.fleet.SeaBattle.CLOSE - 1.0;
        double tooNear = room + com.hexhaki.piece.fleet.SeaBattle.KEEP_OFF - 1.0;
        Check.that(com.hexhaki.piece.fleet.SeaBattle.course(0.3, 1.0, far, room, true) == 1.0, "sea battle: far off, straight for her");
        double c = com.hexhaki.piece.fleet.SeaBattle.course(0.0, Math.toRadians(80.0), near, room, true);
        Check.that(Math.abs(Math.toDegrees(c) + 10.0) < 1e-6, "sea battle: near, her side to her, the side nearer her heading ("
            + Math.toDegrees(c) + ")");
        c = com.hexhaki.piece.fleet.SeaBattle.course(Math.toRadians(170.0), Math.toRadians(80.0), near, room, true);
        Check.that(Math.abs(Math.toDegrees(c) - 170.0) < 1e-6, "sea battle: near, the other side when that is nearer (" + Math.toDegrees(c) + ")");
        c = com.hexhaki.piece.fleet.SeaBattle.course(0.0, Math.toRadians(80.0), tooNear, room, true);
        Check.that(Math.abs(Math.toDegrees(c) + 45.0) < 1e-6, "sea battle: too near, she bears away (" + Math.toDegrees(c) + ")");
        double run = room + com.hexhaki.piece.fleet.SeaBattle.BOW_OFF;
        Check.that(com.hexhaki.piece.fleet.SeaBattle.course(0.0, 1.0, run - 1.0, room, false) == 1.0
            && Math.abs(com.hexhaki.piece.fleet.SeaBattle.course(0.0, Math.toRadians(80.0), tooNear, room, false)
                - Math.toRadians(80.0 - com.hexhaki.piece.fleet.SeaBattle.BOW_AWAY)) < 1e-9,
            "sea battle: a bow gun's run: her bow on her, then away when too near");
        Check.that(com.hexhaki.piece.fleet.SeaBattle.sails(0.0, 0.0, far, room, true) == com.hexhaki.piece.fleet.SeaBattle.CLOSING_SAILS
            && com.hexhaki.piece.fleet.SeaBattle.sails(0.0, 1.0, near, room, true) == com.hexhaki.piece.fleet.SeaBattle.FIGHT_SAILS,
            "sea battle: her sails, broadside");
        Check.that(com.hexhaki.piece.fleet.SeaBattle.sails(0.0, 0.0, run + 1.0, room, false) == com.hexhaki.piece.fleet.SeaBattle.CLOSING_SAILS
            && com.hexhaki.piece.fleet.SeaBattle.sails(0.0, 0.0, run - 1.0, room, false) == 0
            && com.hexhaki.piece.fleet.SeaBattle.sails(0.0, Math.toRadians(40.0), run - 1.0, room, false) == 1
            && com.hexhaki.piece.fleet.SeaBattle.sails(0.0, 0.0, tooNear, room, false) == com.hexhaki.piece.fleet.SeaBattle.FIGHT_SAILS,
            "sea battle: her sails, a bow gun: hove to with her bow on her, a little sail to come round, sail to get away");
        // her gun crews' elevation: the ball's own flight to the mark
        int lastFlight = 0;
        for (double across = 14.0; across <= 110.0; across += 4.0) {
            for (double up = -4.0; up <= 4.0; up += 2.0) {
                double el = com.hexhaki.piece.fleet.SeaBattle.elevation(across, up, com.hexhaki.piece.fleet.FleetShip.SHOT_SPEED);
                Check.that(!Double.isNaN(el) && el >= -20.0 && el <= 40.0, "sea battle: an elevation for " + across + " across, " + up + " up");
                double h = com.hexhaki.piece.fleet.SeaBattle.height(across, el, com.hexhaki.piece.fleet.FleetShip.SHOT_SPEED);
                Check.that(Math.abs(h - up) < 0.01, "sea battle: the ball comes to the mark (" + h + " for " + up + ")");
                Check.that(el < 30.0, "sea battle: the low shot (" + el + " degrees for " + across + ")");
            }
            int flight = com.hexhaki.piece.fleet.SeaBattle.flight(across, 5.0, com.hexhaki.piece.fleet.FleetShip.SHOT_SPEED);
            Check.that(flight >= lastFlight, "sea battle: further, longer in flight");
            lastFlight = flight;
        }
        Check.that(Double.isNaN(com.hexhaki.piece.fleet.SeaBattle.elevation(2000.0, 0.0, com.hexhaki.piece.fleet.FleetShip.SHOT_SPEED)),
            "sea battle: none past its reach");
        // every hull's guns
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            java.util.Set<String> all = new java.util.TreeSet<>();
            for (ShipType.Slot slot : bare.slots) {
                all.add(slot.socket());
            }
            ShipType t = ShipTypes.fitted(bare, all);
            boolean beam = false;
            for (ShipType.Gun g : t.guns) {
                boolean port = com.hexhaki.piece.fleet.SeaBattle.bears(g, -1.0, 0.0);
                boolean starboard = com.hexhaki.piece.fleet.SeaBattle.bears(g, 1.0, 0.0);
                boolean ahead = com.hexhaki.piece.fleet.SeaBattle.bears(g, 0.0, -1.0);
                Check.that(port || starboard || ahead || com.hexhaki.piece.fleet.SeaBattle.bears(g, 0.0, 1.0), "sea battle: " + id + "'s "
                    + g.id() + " bears somewhere");
                Check.that(!(g.id().startsWith("port") && (!port || starboard)) && !(g.id().startsWith("starboard") && (!starboard || port)),
                    "sea battle: " + id + "'s " + g.id() + " bears on its own beam");
                beam |= port || starboard;
            }
            Check.that(beam == com.hexhaki.piece.fleet.SeaBattle.broadside(t.guns) && beam == !id.equals("tern_patrol_cutter"),
                "sea battle: " + id + (beam ? " fights broadside on" : " fights bow on"));
        }
        // two ships meeting: they close and circle in range, guns bearing, never touching
        for (boolean bowOnly : new boolean[] {false, true}) {
            for (double r : new double[] {18.0, 46.0}) {
                java.util.Random random = new java.util.Random(59L);
                for (int trial = 0; trial < 6; trial++) {
                    ShipMotion[] m = {new ShipMotion(), new ShipMotion()};
                    Frame[] f = {new Frame(0.0, 0.0, 0.0, random.nextDouble() * Math.PI * 2.0),
                        new Frame(120.0 * Math.cos(trial), 0.0, 120.0 * Math.sin(trial), random.nextDouble() * Math.PI * 2.0)};
                    double[] course = new double[2];
                    m[0].anchored = false;
                    m[1].anchored = false;
                    double least = Double.MAX_VALUE;
                    int inRange = 0;
                    int bearing = 0;
                    for (int tick = 0; tick < 2400; tick++) {
                        double d = Math.hypot(f[1].x - f[0].x, f[1].z - f[0].z);
                        for (int i = 0; i < 2; i++) {
                            Frame me = f[i];
                            Frame foe = f[1 - i];
                            if (tick % 20 == 0) {
                                course[i] = com.hexhaki.piece.fleet.SeaBattle.course(me.yaw, com.hexhaki.piece.fleet.SeaBattle.bearing(me.x, me.z,
                                    foe.x, foe.z), d, r, i == 0 || !bowOnly);
                                m[i].setSails(com.hexhaki.piece.fleet.SeaBattle.sails(me.yaw, com.hexhaki.piece.fleet.SeaBattle.bearing(me.x, me.z,
                                    foe.x, foe.z), d, r, i == 0 || !bowOnly) - m[i].sails);
                            }
                            m[i].step(SeaShips.rudder(me.yaw, course[i]));
                            Frame next = new Frame();
                            m[i].advance(me, next);
                            me.set(next);
                        }
                        if (tick >= 600) {
                            least = Math.min(least, d);
                            inRange += com.hexhaki.piece.fleet.SeaBattle.inRange(d, r) ? 1 : 0;
                            double rel = Math.abs(Math.toDegrees(SeaShips.wrap(com.hexhaki.piece.fleet.SeaBattle.bearing(f[1].x, f[1].z, f[0].x, f[0].z)
                                - f[1].yaw)));
                            bearing += (bowOnly ? rel < 25.0 : rel > 65.0 && rel < 115.0) && com.hexhaki.piece.fleet.SeaBattle.inRange(d, r) ? 1 : 0;
                        }
                    }
                    String what = "sea battle: " + (bowOnly ? "a bow gun against a broadside" : "broadside against broadside") + ", " + r
                        + " of room, meeting " + trial;
                    Check.that(least > r, what + ": never touching (" + least + ")");
                    Check.that(inRange >= 1700, what + ": in range (" + inRange + " of 1800 ticks)");
                    Check.that(bearing >= (bowOnly ? 250 : 1200), what + ": her guns bearing (" + bearing + " of 1800 ticks)");
                }
            }
        }
    }

    static ShipType load(String id) throws Exception {
        // 5.0.4: as the game loads her (the built jar's data/hexpiece/ships: the pack's definition with what the build adds, her rails'
        // collision for the hulls whose definitions lack it); the pack's own file only where no built jar is at hand
        if (ShipTypes.class.getResource("/data/hexpiece/ships/" + id + ".json") != null) {
            return ShipTypes.get(id);
        }
        try (ZipFile zip = new ZipFile(ZIP)) {
            ShipType t = ShipTypes.parse(id, read(zip, "definitions/" + id + ".json"));
            ShipTypes.bones(t, read(zip, "assets/hexpiece/geo/" + id + ".geo.json"));
            return t;
        }
    }

    static Map<String, ShipClips.Clip> clips(String id) throws Exception {
        // 1.8.7: a design's clips are put together by the build, so they are read from its jar
        try (java.io.InputStream in = load(id).design ? ShipTypes.class.getResourceAsStream("/assets/hexpiece/animations/" + id + ".animation.json") : null) {
            if (in != null) {
                return ShipClips.parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        }
        try (ZipFile zip = new ZipFile(ZIP)) {
            return ShipClips.parse(read(zip, "assets/hexpiece/animations/" + id + ".animation.json"));
        }
    }

    /** Coordinates.md: the Breakwater's fore turret, its middle muzzle (0, 6.58, -18.28) about the pitch pivot (0, 6.58, -16), +30 degrees. */
    static void workedExample() throws Exception {
        ShipType bare = load("g8_breakwater");
        ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList()); // (her turrets fitted)
        ShipType.Gun fore = null;
        for (ShipType.Gun g : t.guns) {
            if (g.id().equals("fore_turret")) {
                fore = g;
            }
        }
        Check.that(fore != null, "the Breakwater has her fore turret");
        String middle = null;
        for (String m : fore.muzzles()) {
            if (Math.abs(t.points.get(m).x()) < 1e-6) {
                middle = m;
            }
        }
        Check.that(middle != null, "the fore turret has a middle muzzle");
        double[] p = t.pivots.get(fore.pitchBone());
        Check.near(p[1], 6.58, 0.01, "the fore turret's pitch pivot height");
        Check.near(p[2], -16.0, 0.01, "the fore turret's pitch pivot along her");
        double[] pos = new double[3];
        double[] dir = new double[3];
        GunAim.muzzle(t, fore, middle, 0.0, Math.toRadians(30.0), 0.0, pos, dir);
        Check.near(pos[0], 0.0, 0.01, "worked example x");
        Check.near(pos[1], 7.72, 0.01, "worked example y (Coordinates.md: 7.72)");
        Check.near(pos[2], -17.975, 0.01, "worked example z (Coordinates.md: -17.975)");
        Check.near(dir[1], 0.5, 1e-6, "laid 30 degrees: the bore rises at sin 30");
        Check.that(dir[2] < 0.0, "the fore turret fires ahead");
    }

    /** Every gun: aimed anywhere in its arc, laid exactly there; its bore and its muzzles' offsets turn together; recoil runs back. */
    /**
     * 5.1.8 (craftable cannonballs, loaded by right-clicking a gun, a triple taking three): every gun of every fitted hull
     * holds one ball a barrel (a deck cannon one, a triple turret three); it fires only what is loaded, never more than its barrels, every
     * barrel in creative with nothing spent; a part-loaded triple's middle barrel fires first and every barrel once; each gun's saved key
     * is its own; the gunner's line says what is loaded.
     */
    static void gunnery(ShipType t) {
        java.util.Set<String> keys = new java.util.HashSet<>();
        double[] pos = new double[3];
        double[] dir = new double[3];
        for (ShipType.Gun g : t.guns) {
            int cap = com.hexhaki.piece.fleet.Gunnery.capacity(g);
            Check.that(cap == g.muzzles().size(), g.id() + ": holds one ball a barrel (" + cap + ")");
            String kind = g.socket() == null ? "" : t.bare.slot(g.socket()).kind();
            if (kind.equals("deck_cannon_kit")) {
                Check.that(cap == 1, t.id + " " + g.id() + ": a deck cannon takes one ball");
            } else if (kind.equals("triple_turret_kit")) {
                Check.that(cap == 3, t.id + " " + g.id() + ": a triple turret takes three balls");
            }
            Check.that(keys.add(com.hexhaki.piece.fleet.Gunnery.key(g)), g.id() + ": its own saved key");
            for (int loaded = 0; loaded <= cap + 2; loaded++) {
                int fired = com.hexhaki.piece.fleet.Gunnery.firing(loaded, g.muzzles().size(), false);
                Check.that(fired == Math.min(loaded, cap), g.id() + ": " + loaded + " loaded fires " + fired);
                Check.that(com.hexhaki.piece.fleet.Gunnery.afterShot(loaded, fired, false) == loaded - fired, g.id() + ": the shot spends them");
                Check.that(com.hexhaki.piece.fleet.Gunnery.firing(loaded, g.muzzles().size(), true) == cap, g.id() + ": creative fires all");
                Check.that(com.hexhaki.piece.fleet.Gunnery.afterShot(loaded, cap, true) == loaded, g.id() + ": creative spends none");
            }
            double[][] places = new double[g.muzzles().size()][];
            for (int i = 0; i < places.length; i++) {
                GunAim.muzzle(t, g, g.muzzles().get(i), Math.toRadians(g.yawMin() * 0.5), Math.toRadians(g.pitchMax() * 0.5), 0.0, pos, dir);
                places[i] = pos.clone();
            }
            int[] order = com.hexhaki.piece.fleet.Gunnery.order(places);
            Check.that(java.util.Arrays.equals(java.util.Arrays.stream(order).sorted().toArray(), java.util.stream.IntStream.range(0,
                places.length).toArray()), g.id() + ": every barrel fires once in the order " + java.util.Arrays.toString(order));
            if (places.length == 3) {
                double[] c = new double[3];
                for (double[] m : places) {
                    for (int k = 0; k < 3; k++) {
                        c[k] += m[k] / 3.0;
                    }
                }
                double best = Double.MAX_VALUE;
                int middle = -1;
                for (int i = 0; i < 3; i++) {
                    double d = Math.pow(places[i][0] - c[0], 2) + Math.pow(places[i][1] - c[1], 2) + Math.pow(places[i][2] - c[2], 2);
                    if (d < best) {
                        best = d;
                        middle = i;
                    }
                }
                Check.that(order[0] == middle, g.id() + ": one ball in a triple fires its middle barrel (" + g.muzzles().get(middle) + ")");
            }
            String empty = com.hexhaki.piece.fleet.Gunnery.status(0, 0, cap, false, 100);
            Check.that(empty.startsWith("Empty") && empty.contains("Loaded 0/" + cap), g.id() + ": an empty gun says so: " + empty);
            String ready = com.hexhaki.piece.fleet.Gunnery.status(0, cap, cap, false, 80);
            Check.that(ready.startsWith("Ready to fire") && ready.contains("Loaded " + cap + "/" + cap) && ready.contains("Hull 80%"),
                g.id() + ": a loaded gun: " + ready);
            Check.that(com.hexhaki.piece.fleet.Gunnery.status(10, 1, cap, false, 80).startsWith("Reloading"), g.id() + ": reloading");
            String free = com.hexhaki.piece.fleet.Gunnery.status(0, 0, cap, true, 80);
            Check.that(free.startsWith("Ready to fire") && !free.contains("Loaded"), g.id() + ": in creative, ready unloaded: " + free);
        }
    }

    static void guns(ShipType t) {
        Check.that(!t.guns.isEmpty(), t.id + " has guns");
        double[] pos = new double[3];
        double[] dir = new double[3];
        double[] rest = new double[3];
        double[] restDir = new double[3];
        double[] aim = new double[2];
        for (ShipType.Gun g : t.guns) {
            Check.that(t.pivots.containsKey(g.yawBone()) && t.pivots.containsKey(g.pitchBone()) && t.pivots.containsKey(g.recoilBone()),
                g.id() + ": its bones are her model's");
            Check.that(t.points.containsKey(g.operator()), g.id() + ": its gunner's station");
            for (String m : g.muzzles()) {
                Check.that(t.points.containsKey(m), g.id() + ": muzzle " + m);
                GunAim.muzzle(t, g, m, 0.0, 0.0, 0.0, rest, restDir);
                Check.near(rest[0], t.points.get(m).x(), 1e-9, g.id() + ": at rest the muzzle is the definitions' point (x)");
                Check.near(rest[1], t.points.get(m).y(), 1e-9, g.id() + ": at rest (y)");
                Check.near(rest[2], t.points.get(m).z(), 1e-9, g.id() + ": at rest (z)");
                for (int k = 0; k < 3; k++) {
                    Check.near(restDir[k], g.forward()[k], 1e-9, g.id() + ": at rest the bore is the gun's forward");
                }
            }
            for (double a = g.yawMin(); a <= g.yawMax() + 1e-9; a += (g.yawMax() - g.yawMin()) / 8.0) {
                for (double b = g.pitchMin(); b <= g.pitchMax() + 1e-9; b += (g.pitchMax() - g.pitchMin()) / 8.0) {
                    String m = g.muzzles().get(0);
                    GunAim.muzzle(t, g, m, Math.toRadians(a), Math.toRadians(b), 0.0, pos, dir);
                    Check.near(Math.sqrt(dir[0] * dir[0] + dir[1] * dir[1] + dir[2] * dir[2]), 1.0, 1e-9, g.id() + ": a unit bore");
                    Check.near(dir[1], Math.sin(Math.toRadians(b)), 1e-9, g.id() + ": laid " + b + " degrees, the bore rises so much");
                    GunAim.aim(g, dir[0], dir[1], dir[2], aim);
                    Check.near(aim[0], a, 1e-6, g.id() + ": aimed along its bore, trained the same (" + a + ")");
                    Check.near(aim[1], b, 1e-6, g.id() + ": aimed along its bore, laid the same (" + b + ")");
                    // the muzzle keeps its distance from the trunnions (the pitch pivot turned with the yaw bone about her up)
                    double[] p = t.pivots.get(g.pitchBone());
                    double[] q = t.pivots.get(g.yawBone());
                    GunAim.muzzle(t, g, m, 0.0, 0.0, 0.0, rest, restDir);
                    double ca = Math.cos(Math.toRadians(a));
                    double sa = Math.sin(Math.toRadians(a));
                    double px = q[0] + (p[0] - q[0]) * ca + (p[2] - q[2]) * sa;
                    double pz = q[2] - (p[0] - q[0]) * sa + (p[2] - q[2]) * ca;
                    double now = Math.sqrt((pos[0] - px) * (pos[0] - px) + (pos[1] - p[1]) * (pos[1] - p[1]) + (pos[2] - pz) * (pos[2] - pz));
                    double then = Math.sqrt((rest[0] - p[0]) * (rest[0] - p[0]) + (rest[1] - p[1]) * (rest[1] - p[1])
                        + (rest[2] - p[2]) * (rest[2] - p[2]));
                    Check.near(now, then, 1e-9, g.id() + ": the muzzle keeps its distance from the trunnions");
                    // recoil: the muzzle back along the bore by the slide's run
                    double[] back = new double[3];
                    double[] backDir = new double[3];
                    GunAim.muzzle(t, g, m, Math.toRadians(a), Math.toRadians(b), GunAim.RECOIL, back, backDir);
                    for (int k = 0; k < 3; k++) {
                        Check.near(back[k], pos[k] - dir[k] * GunAim.RECOIL, 1e-9, g.id() + ": recoil runs straight back along the bore");
                    }
                }
            }
            // a look outside the arc: held at its limits
            GunAim.aim(g, -g.forward()[0], 0.0, -g.forward()[2], aim);
            Check.that(aim[0] >= g.yawMin() - 1e-9 && aim[0] <= g.yawMax() + 1e-9, g.id() + ": never trained past its arc");
            GunAim.aim(g, g.forward()[0], 10.0, g.forward()[2], aim);
            Check.near(aim[1], g.pitchMax(), 1e-9, g.id() + ": never laid past its highest");
            GunAim.aim(g, g.forward()[0], -10.0, g.forward()[2], aim);
            Check.near(aim[1], g.pitchMin(), 1e-9, g.id() + ": never laid past its lowest");
        }
        Check.near(GunAim.recoil(0.1125), GunAim.RECOIL, 1e-9, "the slide fully back a ninth of a second after the shot");
        Check.near(GunAim.recoil(0.45), 0.0, 1e-9, "home by 0.45 seconds");
    }

    /** Her pose: every bone the clips and the guns move is her model's; at rest nothing moves but what the clips keep moving. */
    static void pose(ShipType t, Map<String, ShipClips.Clip> clips) {
        for (String need : new String[] {"idle_float", "slow_sailing", "full_sailing", "wind", "ensigns", "deploy_sails", "lower_anchor",
            "turn_port", "turn_starboard"}) {
            Check.that(clips.containsKey(need), t.id + ": her clip " + need);
        }
        for (ShipType.Gun g : t.guns) {
            Check.that(clips.containsKey(g.id() + "_fire") && clips.containsKey(g.id() + "_reload"), t.id + ": " + g.id() + " fire and reload");
        }
        ShipPose pose = new ShipPose(t, clips);
        int n = t.guns.size();
        float[] yaw = new float[n];
        float[] pitch = new float[n];
        double[] since = new double[n];
        java.util.Arrays.fill(since, 99.0);
        Map<String, double[]> bones = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since);
        for (String bone : bones.keySet()) {
            Check.that(t.pivots.containsKey(bone), t.id + ": " + bone + " is a bone of her model");
        }
        for (ShipType.Gun g : t.guns) {
            double[] y = bones.get(g.yawBone());
            double[] p = bones.get(g.pitchBone());
            double[] s = bones.get(g.recoilBone());
            Check.that(y[0] == 0.0 && y[1] == 0.0 && y[2] == 0.0 && p[0] == 0.0 && p[1] == 0.0 && p[2] == 0.0, g.id() + ": at rest, unturned");
            Check.that(s[3] == 0.0 && s[4] == 0.0 && s[5] == 0.0, g.id() + ": at rest, run out");
        }
        // sails: furled is the deploy clip's start, set its end (full size)
        // 5.0.4: every hull of the pack (the starters' sails are named their own way): a sail her deploy clip scales, rolled up furled
        Map<String, double[]> furled = new java.util.HashMap<>();
        for (Map.Entry<String, double[]> e : pose.compute(0.0, 0.0, 0.0, 0.0, 0.0, yaw, pitch, since).entrySet()) {
            furled.put(e.getKey(), e.getValue().clone()); // (compute fills one map again each time)
        }
        Map<String, double[]> set = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since);
        String sail = null;
        for (ShipClips.Track track : clips.get("deploy_sails").tracks()) {
            String bone = track.bone();
            if (track.scale() != null && furled.containsKey(bone) && set.containsKey(bone) && furled.get(bone)[7] < set.get(bone)[7] - 0.2) {
                sail = bone;
                break;
            }
        }
        Check.that(sail != null, t.id + ": a sail her deploy clip rolls up");
        Check.that(furled.get(sail)[7] < 0.2, t.id + ": furled, the sail rolled up (" + sail + ")");
        Check.near(set.get(sail)[7], 1.0, 1e-9, t.id + ": set, the sail full");
        // the anchor: home at 0, down at 1
        Check.near(pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since).get("anchor")[4], 0.0, 1e-9, t.id + ": anchor home");
        Check.that(pose.compute(0.0, 0.0, 1.0, 1.0, 0.0, yaw, pitch, since).get("anchor")[4] < -50.0, t.id + ": anchor let go, down");
        // the helm: hard to port as the pack's turn_port ends, hard to starboard as turn_starboard ends, the two opposite
        double port = pose.compute(0.0, 0.0, 1.0, 0.0, -1.0, yaw, pitch, since).get("helm")[2];
        double starboard = pose.compute(0.0, 0.0, 1.0, 0.0, 1.0, yaw, pitch, since).get("helm")[2];
        Check.that(Math.abs(port) > Math.toRadians(20.0), t.id + ": helm hard to port as the pack has it (" + Math.toDegrees(port) + ")");
        Check.near(starboard, -port, 1e-6, t.id + ": helm hard to starboard the other way");
        // a gun trained and laid: its bones carry exactly that; fired, its slide runs back as its clip has it
        java.util.Arrays.fill(yaw, 12.0F);
        java.util.Arrays.fill(pitch, 20.0F);
        java.util.Arrays.fill(since, 0.1125);
        Map<String, double[]> laid = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since);
        for (ShipType.Gun g : t.guns) {
            Check.near(laid.get(g.yawBone())[1], Math.toRadians(12.0), 1e-9, g.id() + ": trained");
            double[] p = laid.get(g.pitchBone());
            double[] across = new double[3];
            double[] ahead = new double[3];
            com.hexhaki.piece.fleet.ShipPose.swayed(p, g.lateral()[0], g.lateral()[1], g.lateral()[2], across);
            com.hexhaki.piece.fleet.ShipPose.swayed(p, g.forward()[0], g.forward()[1], g.forward()[2], ahead);
            double up = 0.0;
            for (int k = 0; k < 3; k++) {
                Check.near(across[k], g.lateral()[k], 1e-9, g.id() + ": laid about its own lateral axis");
                up += ahead[k] * g.forward()[k];
            }
            Check.near(Math.toDegrees(Math.acos(up)), 20.0, 1e-6, g.id() + ": raised by exactly as much");
            double[] s = laid.get(g.recoilBone());
            // five pixels as her clip has it (5.0.1's chasers, turned 12 degrees out, are written to four places: 4.9998)
            Check.near(Math.sqrt(s[3] * s[3] + s[4] * s[4] + s[5] * s[5]), 5.0, 1e-3, g.id() + ": run back five pixels at the shot's peak");
        }
        // her sway stays small (a walker's feet are where her frame says: the hull's roll at her widest stays under a pixel)
        double width = Math.max(Math.abs(t.minX), Math.abs(t.maxX));
        double length = Math.max(Math.abs(t.minZ), Math.abs(t.maxZ));
        double lift = 0.0;
        double roll = 0.0;
        for (double s = 0.0; s < 6.0; s += 0.05) {
            for (double way : new double[] {0.0, 0.04, 0.08, 0.12}) {
                double[] v = pose.compute(s, way, 1.0, 0.0, 0.0, yaw, pitch, since).get("visual");
                lift = Math.max(lift, Math.abs(v[0]) * length + Math.abs(v[2]) * width);
                roll = Math.max(roll, Math.abs(v[2]));
            }
        }
        Check.that(lift < 1.0 / 16.0, t.id + ": her sway lifts or drops no deck of hers by a pixel (" + lift + ")");
        // her hull hit: the pack's damage pulse on her visual bone, gone after it
        java.util.Arrays.fill(since, 99.0);
        double[] calm = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since, 99.0, -1.0).get("visual").clone();
        double[] hit = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since, 0.1833, -1.0).get("visual");
        Check.near(hit[2] - calm[2], Math.toRadians(0.45), 1e-4, t.id + ": hit, she shudders as the pack's damage clip has her");
        double[] after = pose.compute(0.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since, 0.6, -1.0).get("visual");
        Check.near(after[2], calm[2], 1e-9, t.id + ": and settles after it");
        // sinking: the pack's sink clip on her visual bone, her sway faded out, held at its end
        double[] down = pose.compute(5.0, 0.12, 1.0, 0.0, 0.0, yaw, pitch, since, 99.0, 12.0).get("visual");
        Check.near(down[4], -165.0, 1e-6, t.id + ": sunk 165 pixels down at the clip's end");
        Check.near(down[0], Math.toRadians(15.0), 1e-6, t.id + ": her bow up 15 degrees (GeckoLib's x)");
        Check.near(down[2], Math.toRadians(19.0), 1e-6, t.id + ": heeled 19 degrees");
        double[] held = pose.compute(9.0, 0.0, 1.0, 0.0, 0.0, yaw, pitch, since, 99.0, 30.0).get("visual");
        Check.near(held[4], -165.0, 1e-6, t.id + ": and held there");
        Check.that(roll > Math.toRadians(t.design ? 0.15 : 0.4), t.id + ": and she still sways as the pack's clips have her (" + Math.toDegrees(roll) + ")");
    }

    static void clipsSampled(Map<String, ShipClips.Clip> clips) {
        ShipClips.Clip idle = clips.get("idle_float");
        Check.that(idle.loop(), "idle_float loops");
        Check.near(idle.time(idle.length() + 0.5), 0.5, 1e-9, "a loop wraps");
        ShipClips.Clip deploy = clips.get("deploy_sails");
        Check.that(!deploy.loop(), "deploy_sails holds its last frame");
        Check.near(deploy.time(99.0), deploy.length(), 1e-9, "a held clip stays at its end");
        double[] v = new double[3];
        for (ShipClips.Track track : deploy.tracks()) {
            track.scale().sample(-1.0, v);
            Check.near(v[1], 0.075, 1e-9, "before its first key, its first key");
            track.scale().sample(0.45, v);
            Check.near(v[1], (0.075 + 0.36) / 2.0, 1e-9, "between keys, straight between them");
        }
    }

    /** The trade wind: three times her way on the open sea under full sail, none near land, spilled by a hard helm, gone in a moment. */
    static void tradeWind() {
        ShipMotion m = new ShipMotion();
        m.anchored = false;
        m.setSails(3);
        int ticks = 0;
        while (m.speed < m.full() * com.hexhaki.piece.fleet.TradeWind.MOST - 1e-9 && ticks < 2000) {
            m.wind = com.hexhaki.piece.fleet.TradeWind.step(m.wind, true, m.sails, m.rudder);
            m.step(0);
            ticks++;
        }
        Check.that(ticks > 200 && ticks < 400, "it fills her sails slowly (" + ticks + " ticks)");
        Check.near(m.speed, 0.36, 1e-9, "7.2 blocks a second for the working rig");
        Check.near(com.hexhaki.piece.fleet.TradeWind.shown(m.speed, m.full()), 1.0, 1e-9, "all of it shown");
        double way = 0.0;
        ticks = 0;
        while (m.speed > m.full() + 1e-9 && ticks < 2000) {
            m.wind = com.hexhaki.piece.fleet.TradeWind.step(m.wind, false, m.sails, m.rudder);
            m.step(0);
            way += m.speed;
            ticks++;
        }
        Check.that(m.wind == 1.0 && way < com.hexhaki.piece.fleet.TradeWind.CLEAR[0] && way < com.hexhaki.piece.fleet.TradeWind.OFFING, "gone, she is at full sail again within " + way + " blocks");
        Check.near(com.hexhaki.piece.fleet.TradeWind.shown(m.full(), m.full()), 0.0, 1e-9, "none of it shown at full sail");
        Check.near(com.hexhaki.piece.fleet.TradeWind.step(3.0, true, 2, 0.0), 1.0, 0.0, "never but under full sail");
        double w = com.hexhaki.piece.fleet.TradeWind.MOST;
        for (int i = 0; i < com.hexhaki.piece.fleet.TradeWind.SPILLS + 1; i++) {
            w = com.hexhaki.piece.fleet.TradeWind.step(w, true, 3, i % 2 == 0 ? 1.0 : -1.0);
        }
        Check.near(w, 1.0, 1e-9, "a hard helm spills it");
        // where it blows: off every coast, and over most of the sea
        long seed = 77L;
        int open = 0;
        int all = 0;
        for (double x = -9_000; x <= 9_000; x += 150) {
            for (double z = -9_000; z <= 9_000; z += 150) {
                boolean blows = com.hexhaki.piece.fleet.TradeWind.open(x, z, seed);
                all++;
                open += blows ? 1 : 0;
                for (double a = 0; blows && a < 6.2; a += Math.PI / 4) {
                    double r = com.hexhaki.piece.fleet.TradeWind.OFFING * 0.7;
                    Check.that(com.hexhaki.piece.world.IslandField.field(x + Math.cos(a) * r, z + Math.sin(a) * r, seed) < com.hexhaki.piece.world.IslandField.COAST,
                        "no wind this near a coast: " + x + ", " + z);
                }
            }
        }
        Check.that(open > all * 0.6, "most of the sea is open: " + open + " of " + all);
        // the passages it is for: from near the middle to the seas beyond
        double pace = ShipMotion.SAIL_SPEED[4] * com.hexhaki.piece.fleet.TradeWind.MOST;
        Check.that(com.hexhaki.piece.world.Seas.Sea.GRAND_LINE.from / pace / 1200 < 30, "the Grand Line within half an hour");
        Check.that(pace * Math.sqrt(1.16) * 1.1 < 0.45, "her fastest is slower than the hook, the decks and her saved way are proven for");
    }

    /** ShipMotion: still at anchor, her way gathered and lost, her turn the helm's way, her advance along her heading. */
    static void motion() {
        ShipMotion m = new ShipMotion();
        for (int i = 0; i < 200; i++) {
            m.step(1);
        }
        Check.that(m.speed == 0.0 && m.yawRate == 0.0, "at anchor with sails furled she lies still, the helm over or not");
        m.setSails(3);
        Check.that(!m.setSails(1), "no more sail than she has");
        m.anchored = false;
        int ticks = 0;
        while (m.speed < ShipMotion.SAIL_SPEED[4] - 1e-9 && ticks < 1000) {
            m.step(0);
            ticks++;
        }
        Check.that(ticks > 60 && ticks < 300, "full sail gathered slowly (" + ticks + " ticks)");
        for (int i = 0; i < 100; i++) {
            m.step(0);
        }
        Check.near(m.speed, ShipMotion.SAIL_SPEED[4], 1e-9, "and held");
        Frame a = new Frame(0, 62, 0, Math.toRadians(30));
        Frame b = new Frame();
        m.advance(a, b);
        Check.near(b.x, -Math.sin(a.yaw) * m.speed, 1e-9, "ahead is Minecraft's look (x)");
        Check.near(b.z, Math.cos(a.yaw) * m.speed, 1e-9, "ahead is Minecraft's look (z)");
        Check.near(b.y, a.y, 0.0, "she never heaves");
        for (int i = 0; i < 60; i++) {
            m.step(1);
        }
        Check.that(m.yawRate > 0.0 && m.yawRate <= ShipMotion.MAX_TURN + 1e-12, "helm to starboard: her yaw grows (Minecraft's right turn)");
        for (int i = 0; i < 80; i++) {
            m.step(-1);
        }
        Check.that(m.yawRate < 0.0, "helm to port: her yaw shrinks");
        double fast = Math.abs(m.yawRate);
        m.sails = 0;
        for (int i = 0; i < 400; i++) {
            m.step(-1);
        }
        Check.that(m.speed == 0.0 && Math.abs(m.yawRate) < fast, "furled, she loses her way and turns less");
        m.anchored = true;
        m.sails = 2;
        for (int i = 0; i < 50; i++) {
            m.step(-1);
        }
        Check.that(m.speed == 0.0 && Math.abs(m.yawRate) < 1e-6, "at anchor she neither sails nor turns");
        m.anchored = false;
        m.sails = -1;
        for (int i = 0; i < 300; i++) {
            m.step(1);
        }
        Check.that(m.speed < 0.0 && m.yawRate < 0.0, "backed sails: astern, and the helm turns her the other way");
    }

    /** A state of a ship sailing ahead (+z, heading 0) at 0.3 a tick; someone aboard whose place along her marks the same. */
    static FleetPlayback.State state(long tick, double z) {
        return new FleetPlayback.State(tick, 0.0, 62.0, z, 0.0, 0.3F, 0.0F, (byte) 3, false, 0.0F, new int[] {-1}, new float[0], new float[0],
            new int[0], new FleetPlayback.Rider[] {new FleetPlayback.Rider(7, 1.0F, 2.0F, (float) (z % 1000.0), 0.0F, 0.0F, 0.0F, 0.0F)}, 1.0F, 0,
            0);
    }

    /** FleetPlayback: two ticks behind, a steady clock through late and bunched states, a snap after a long gap, a little coasting. */
    static void playback() {
        FleetPlayback p = new FleetPlayback();
        Check.that(!p.advance(), "nothing known: no clock");
        long tick = 1000;
        p.add(state(tick, tick * 0.3));
        Check.that(p.advance(), "a state known: the clock runs");
        Check.near(p.clock, tick - FleetPlayback.DELAY, 1e-9, "two ticks behind the newest");
        java.util.Random random = new java.util.Random(495);
        double last = p.clock;
        Frame f = new Frame();
        double lastZ = Double.NaN;
        for (int i = 0; i < 2000; i++) {
            // the network: states one a tick, now and then two at once after a late one, never older than the clock
            int arrive = random.nextInt(10) == 0 ? 0 : random.nextInt(10) == 0 ? 2 : 1;
            for (int k = 0; k < arrive; k++) {
                tick++;
                p.add(state(tick, tick * 0.3));
            }
            if (arrive == 0) {
                tick++;
            }
            p.advance();
            double step = p.clock - last;
            Check.that(step >= 0.0 && step <= 2.0, "the clock never runs back nor leaps (" + step + ")");
            Check.that(p.clock <= p.newest().tick() + 4.0, "never far past what is known");
            last = p.clock;
            p.frame(p.clock, f);
            if (!Double.isNaN(lastZ)) {
                Check.that(f.z - lastZ >= -1e-9 && f.z - lastZ <= 0.3 * 2.0 + 1e-9, "her place moves on steadily (" + (f.z - lastZ) + ")");
            }
            lastZ = f.z;
            float[] r = new float[7];
            if (p.rider(7, p.clock, r) && f.z % 1000.0 > 1.0 && f.z % 1000.0 < 999.0) {
                Check.near(r[2], f.z % 1000.0, 0.3 * 4.0 + 1e-3, "who is aboard is played on the same clock as she is");
            }
        }
        Check.near(p.clock, tick - FleetPlayback.DELAY, 1.5, "after it all, still about two ticks behind");
        // a long gap: snapped to the news
        tick += 200;
        p.add(state(tick, tick * 0.3));
        p.advance();
        Check.near(p.clock, tick - FleetPlayback.DELAY, 1e-9, "after a long silence, snapped to the news");
        // coasting past the newest by her way, at most a few ticks
        Frame a = new Frame();
        Frame b = new Frame();
        p.frame(tick, a);
        p.frame(tick + 2, b);
        Check.near(b.z - a.z, 0.3 * 2.0, 1e-6, "past the newest she coasts on by her way");
        Frame c = new Frame();
        p.frame(tick + 50, c);
        Check.that(c.z - a.z <= 0.3 * 4.0 + 1e-6, "but only a few ticks");
    }

    /** A ship with no one aboard at {@code z} (heading 0), at {@code speed} a tick (0: anchored), her one gun at rest. */
    static FleetPlayback.State empty(long tick, double z, float speed) {
        return new FleetPlayback.State(tick, 0.0, 62.0, z, 0.0, speed, 0.0F, (byte) 3, speed == 0.0F, 0.0F, new int[] {-1}, new float[] {0.5F},
            new float[] {0.1F}, new int[0], new FleetPlayback.Rider[0], 1.0F, 0, 0);
    }

    /**
     * 5.7.8: FleetPlayback.same, and server/FleetServer's rule (a ship with no one aboard told every IDLE_EVERY ticks while nothing about her
     * changes): a client so told plays her just where one told every tick does, lying still and then setting off.
     */
    static void idle() {
        FleetPlayback.State a = empty(10, 100.0, 0.0F);
        Check.that(FleetPlayback.same(a, empty(11, 100.0, 0.0F)), "the same a tick later: the same");
        Check.that(!FleetPlayback.same(a, empty(11, 100.01, 0.0F)), "moved: not the same");
        Check.that(!FleetPlayback.same(a, empty(11, 100.0, 0.01F)), "under way: not the same");
        Check.that(!FleetPlayback.same(a, new FleetPlayback.State(11, 0.0, 62.0, 100.0, 0.0, 0.0F, 0.0F, (byte) 3, true, 0.0F, new int[] {-1},
            new float[] {0.5F}, new float[] {0.1F}, new int[] {0}, new FleetPlayback.Rider[0], 1.0F, 0, 0)), "a gun fired: not the same");
        Check.that(!FleetPlayback.same(a, new FleetPlayback.State(11, 0.0, 62.0, 100.0, 0.0, 0.0F, 0.0F, (byte) 3, true, 0.0F, new int[] {-1},
            new float[] {0.6F}, new float[] {0.1F}, new int[0], new FleetPlayback.Rider[0], 1.0F, 0, 0)), "a gun turned: not the same");
        Check.that(!FleetPlayback.same(a, new FleetPlayback.State(11, 0.0, 62.0, 100.0, 0.0, 0.0F, 0.0F, (byte) 3, true, 0.0F, new int[] {5},
            new float[] {0.5F}, new float[] {0.1F}, new int[0], new FleetPlayback.Rider[0], 1.0F, 0, 0)), "a station taken: not the same");
        Check.that(!FleetPlayback.same(a, new FleetPlayback.State(11, 0.0, 62.0, 100.0, 0.0, 0.0F, 0.0F, (byte) 3, true, 0.0F, new int[] {-1},
            new float[] {0.5F}, new float[] {0.1F}, new int[0], new FleetPlayback.Rider[0], 0.9F, 0, 1)), "struck: not the same");
        Check.that(!FleetPlayback.same(a, new FleetPlayback.State(11, 0.0, 62.0, 100.0, 0.0, 0.0F, 0.0F, (byte) 3, true, 0.0F, new int[] {-1},
            new float[] {0.5F}, new float[] {0.1F}, new int[0], new FleetPlayback.Rider[] {new FleetPlayback.Rider(7, 1.0F, 2.0F, 3.0F, 0.0F, 0.0F,
            0.0F, 0.0F)}, 1.0F, 0, 0)), "someone aboard: not the same");
        // the server's rule against two clients, one told every tick: still 300 ticks, then gathering way to 0.3 a tick
        FleetPlayback every = new FleetPlayback();
        FleetPlayback sparse = new FleetPlayback();
        FleetPlayback.State told = null;
        double z = 100.0;
        float speed = 0.0F;
        Frame fe = new Frame();
        Frame fs = new Frame();
        double worst = 0.0;
        double last = Double.NaN;
        int sent = 0;
        for (long tick = 1000; tick < 1600; tick++) {
            if (tick >= 1300) {
                speed = Math.min(0.3F, speed + 0.01F);
                z += speed;
            }
            FleetPlayback.State s = empty(tick, z, speed);
            every.add(s);
            if (told == null || tick - told.tick() >= FleetPlayback.IDLE_EVERY || !FleetPlayback.same(told, s)) {
                sparse.add(s);
                told = s;
                sent++;
            }
            every.advance();
            sparse.advance();
            if (!Double.isNaN(last)) {
                Check.that(sparse.clock - last >= 0.0 && sparse.clock - last <= 2.0, "told less often, the clock never runs back nor leaps");
            }
            last = sparse.clock;
            every.frame(every.clock, fe);
            sparse.frame(sparse.clock, fs);
            worst = Math.max(worst, Math.abs(fs.z - fe.z));
        }
        Check.that(worst < 0.05, "told less often while still, she is where she would be, still and setting off (" + worst + ")");
        Check.that(sent <= 300 / FleetPlayback.IDLE_EVERY + 300 + 1, "while still, one state in " + FleetPlayback.IDLE_EVERY + " told (" + sent
            + ")");
    }

    /** 5.7.9: the ship's frame and three riders at server tick {@code k} (truth), in her frame: x, y, z; null when not aboard. */
    static final double CROWD_SPEED = 0.25;
    static final double CROWD_TURN = 0.02;

    static double[] crowdShip(long k) {
        // integrated as FleetPlayback coasts her: each tick along her heading at its middle
        double x = 0.0;
        double z = 0.0;
        double yaw = 0.0;
        for (long i = 0; i < k; i++) {
            double mid = yaw + CROWD_TURN * 0.5;
            x -= Math.sin(mid) * CROWD_SPEED;
            z += Math.cos(mid) * CROWD_SPEED;
            yaw += CROWD_TURN;
        }
        return new double[] {x, 62.0, z, yaw};
    }

    static float[] crowdRider(int id, long k) {
        return switch (id) {
            case 11 -> {
                // walks across her deck and back, 0.1 a tick (a walk), turning to face the way
                long m = k % 120;
                double x = m < 60 ? -3.0 + m * 0.1 : 3.0 - (m - 60) * 0.1;
                yield new float[] {(float) x, 1.0F, 2.0F, m < 60 ? 90.0F : -90.0F, 0.0F, 0.0F, 0.0F};
            }
            case 12 -> new float[] {0.5F, 1.0F, -4.0F, 180.0F, 170.0F, 180.0F, 10.0F}; // at the helm, still
            case 13 -> k >= 1100 && k < 1300 ? new float[] {-1.0F, 1.0F, (float) (-5.0 + (k - 1100) * 0.13), 0.0F, 0.0F, 0.0F, 0.0F}
                : null; // comes aboard at 1100, sprints along her, gone at 1300
            default -> null;
        };
    }

    static FleetPlayback.State crowdState(long k) {
        double[] s = crowdShip(k);
        java.util.List<FleetPlayback.Rider> riders = new java.util.ArrayList<>();
        for (int id = 11; id <= 13; id++) {
            float[] r = crowdRider(id, k);
            if (r != null) {
                riders.add(new FleetPlayback.Rider(id, r[0], r[1], r[2], r[3], r[4], r[5], r[6]));
            }
        }
        return new FleetPlayback.State(k, s[0], s[1], s[2], s[3], (float) CROWD_SPEED, (float) CROWD_TURN, (byte) 3, false, 0.0F,
            new int[] {-1}, new float[] {0.5F}, new float[] {0.1F}, new int[0], riders.toArray(new FleetPlayback.Rider[0]), 1.0F, 0, 0);
    }

    /** The truth at fractional {@code t}: the server's frame and the rider's place both taken straight between the ticks round it. */
    static boolean crowdTruth(int id, double t, double[] world) {
        long k = (long) Math.floor(t);
        double u = t - k;
        float[] a = crowdRider(id, k);
        float[] b = crowdRider(id, k + 1);
        if (a == null || b == null) {
            return false;
        }
        double[] sa = crowdShip(k);
        double[] sb = crowdShip(k + 1);
        Frame f = new Frame(sa[0] + (sb[0] - sa[0]) * u, sa[1], sa[2] + (sb[2] - sa[2]) * u, sa[3] + (sb[3] - sa[3]) * u);
        f.toWorld(a[0] + (b[0] - a[0]) * u, a[1] + (b[1] - a[1]) * u, a[2] + (b[2] - a[2]) * u, world);
        return true;
    }

    /**
     * 5.7.9, THE FLEET in multiplayer: three players aboard one ship under way and turning, as another player's client draws them
     * (FleetPlayback.rider in her frame at the clock, client/fleet/FleetClient.placeOther): one walking across her deck and back, one
     * still at the helm, one who comes aboard, sprints along her and steps off; the states come as the network brings them (late,
     * bunched, now and then a silence). Each is drawn just where the server had them whenever the clock is inside what is known; never
     * moved further in a tick than they truly go in the clock's step; the one at the helm never drifts on her deck; after a silence, the
     * catch-up is no more than they walked meanwhile.
     */
    static void crowd() {
        FleetPlayback p = new FleetPlayback();
        java.util.Random random = new java.util.Random(580);
        long tick = 1000;
        p.add(crowdState(tick));
        p.advance();
        Frame f = new Frame();
        float[] now = new float[7];
        double[] world = new double[3];
        double[] truth = new double[3];
        java.util.Map<Integer, double[]> drawn = new java.util.HashMap<>();
        double last = p.clock;
        int exact = 0;
        int boarded = 0;
        double worstHeld = 0.0;
        // a rider's true world speed at most: her way, her turn at their distance from her middle (under 7 blocks), their own pace
        double most = CROWD_SPEED + CROWD_TURN * 7.0 + 0.13;
        java.util.ArrayDeque<FleetPlayback.State> wire = new java.util.ArrayDeque<>();
        for (int i = 0; i < 600; i++) {
            // the server: a state every tick, onto the wire
            tick++;
            wire.add(crowdState(tick));
            int arrive;
            if (i >= 400 && i < 406) {
                arrive = 0; // a silence of six ticks (a lag spike)
            } else if (i == 406) {
                arrive = wire.size(); // then all at once
            } else {
                arrive = random.nextInt(10) == 0 ? 0 : random.nextInt(10) == 0 ? 2 : 1;
            }
            for (int k = 0; k < arrive && !wire.isEmpty(); k++) {
                p.add(wire.poll());
            }
            p.advance();
            double step = p.clock - last;
            last = p.clock;
            Check.that(step >= 0.0 && step <= 2.0, "the clock never runs back nor leaps (" + step + ")");
            Check.that(p.frame(p.clock, f), "her frame is known");
            boolean inside = p.clock >= 1000.0 && p.clock <= p.newest().tick();
            java.util.Set<Integer> seen = new java.util.HashSet<>();
            for (FleetPlayback.Rider r : p.riders(p.clock)) {
                Check.that(p.rider(r.id(), p.clock, now), "who the state holds is placed");
                seen.add(r.id());
                f.toWorld(now[0], now[1], now[2], world);
                Check.that(Double.isFinite(world[0]) && Double.isFinite(world[1]) && Double.isFinite(world[2]), "a place, not NaN");
                if (r.id() == 12) {
                    Check.near(now[0], 0.5, 1e-6, "the one at the helm never drifts on her deck (x)");
                    Check.near(now[2], -4.0, 1e-6, "the one at the helm never drifts on her deck (z)");
                    Check.near(now[4], 170.0, 1e-4, "nor turns their head");
                }
                if (inside && crowdTruth(r.id(), p.clock, truth)) {
                    double d = Math.sqrt(Math.pow(world[0] - truth[0], 2) + Math.pow(world[1] - truth[1], 2) + Math.pow(world[2] - truth[2], 2));
                    Check.that(d < 1e-3, "drawn where the server had them (" + r.id() + ", off " + d + " at " + p.clock + ")");
                    exact++;
                } else if (!inside && p.clock >= 1000.0 && crowdTruth(r.id(), p.clock, truth)) {
                    worstHeld = Math.max(worstHeld, Math.hypot(world[0] - truth[0], world[2] - truth[2]));
                }
                double[] before = drawn.get(r.id());
                if (before != null) {
                    double moved = Math.hypot(world[0] - before[0], world[2] - before[2]);
                    // past what is known the ship coasts and they hold on her deck; when the news comes they catch up what they walked
                    double allowance = most * Math.max(step, 1.0) + (inside ? 1e-3 : 0.0) + 0.13 * 6.0 * (i >= 406 && i < 410 ? 1 : 0);
                    Check.that(moved <= allowance, "never a leap (" + r.id() + " moved " + moved + " in a step of " + step + ")");
                }
                drawn.put(r.id(), world.clone());
                if (r.id() == 13) {
                    boarded++;
                }
            }
            drawn.keySet().retainAll(seen);
        }
        Check.that(exact > 1000, "most of it inside what is known, drawn exactly (" + exact + ")");
        Check.that(boarded > 150 && boarded < 220, "the one who boarded was drawn aboard about as long as they were (" + boarded + ")");
        Check.that(worstHeld < 0.13 * 6.0 + 0.3, "in a silence nobody is further from the truth than a few steps (" + worstHeld + ")");
    }

    /**
     * 5.8.1, THE FLEET in multiplayer: a ship far into a voyage, under way and turning with people aboard, first seen by a player's game
     * (they come within range, log in, come through a portal). Her entity comes first, where the server had her a tick before (Minecraft
     * sends its add packet as it tracks, before her tick; her yaw as a byte), then her states as the network brings them, the first ones
     * now and then bunched or after a silence. From her first state on: she is drawn there at once, and everyone aboard in their places
     * (FleetPlayback.rider before the clock reaches her first state is that state's); she holds there no longer than DELAY + 1 ticks;
     * never a leap (no further in a tick than she sails in the clock's step), the clock never running back; everyone drawn just where the
     * server had them (at the clock, or at her first state while the clock is before it); and soon two ticks behind, as ever.
     */
    static void midVoyage() {
        Frame f = new Frame();
        Frame was = new Frame();
        Frame truthFrame = new Frame();
        float[] now = new float[7];
        double[] world = new double[3];
        double[] truth = new double[3];
        int starts = 0;
        int withBoarder = 0;
        int placedAtOnce = 0;
        int longestHold = 0;
        for (int seed = 0; seed < 60; seed++) {
            java.util.Random random = new java.util.Random(5810L + seed);
            long first = 1050 + random.nextInt(300); // sometimes with the one who boards at 1100 and steps off at 1300 aboard
            FleetPlayback p = new FleetPlayback();
            Check.that(!p.advance() && !p.known(), "nothing known before her first state");
            // her entity as Minecraft adds it (ClientboundAddEntityPacket): her place a tick before her first state, her yaw a signed byte
            // (a 256th of a turn, floored, and so within one turn), from which FleetShip.place sets her frame
            double[] spawn = crowdShip(first - 1);
            Check.that(spawn[3] > 2.0 * Math.PI, "she has turned more than a whole turn since she was launched");
            byte packed = (byte) Math.floor(Math.toDegrees(spawn[3]) * 256.0 / 360.0);
            double yawByte = Math.toRadians(packed * 360.0 / 256.0);
            f.set(spawn[0], spawn[1], spawn[2], yawByte);
            // the client ticks a little before the first states come, then they come (one, or a few bunched)
            int waitTicks = random.nextInt(3);
            for (int i = 0; i < waitTicks; i++) {
                Check.that(!p.advance(), "still nothing known: she stays where her entity was added");
            }
            java.util.ArrayDeque<FleetPlayback.State> wire = new java.util.ArrayDeque<>();
            long tick = first;
            wire.add(crowdState(tick));
            int bunch = random.nextInt(4); // 0 to 3 more already on their way with it
            for (int k = 0; k < bunch; k++) {
                tick++;
                wire.add(crowdState(tick));
            }
            while (!wire.isEmpty()) {
                p.add(wire.poll());
            }
            int silenceAt = random.nextInt(3) == 0 ? 1 + random.nextInt(4) : -1; // now and then a lag spike just after
            java.util.Map<Integer, double[]> drawn = new java.util.HashMap<>();
            double last = Double.NaN;
            int held = 0;
            double lag = 0.0;
            int insideTicks = 0;
            boolean moved = false;
            boolean firstTick = true;
            for (int i = 0; i < 160; i++) {
                if (i > 0) {
                    tick++;
                    wire.add(crowdState(tick));
                    int arrive;
                    if (silenceAt >= 0 && i >= silenceAt && i < silenceAt + 6) {
                        arrive = 0;
                    } else if (silenceAt >= 0 && i == silenceAt + 6) {
                        arrive = wire.size();
                    } else {
                        arrive = random.nextInt(10) == 0 ? 0 : random.nextInt(10) == 0 ? 2 : 1;
                    }
                    for (int k = 0; k < arrive && !wire.isEmpty(); k++) {
                        p.add(wire.poll());
                    }
                }
                was.set(f); // FleetShip.clientTick: her last frame, her new one from the playback, the last unwound onto it
                Check.that(p.advance() && p.known(), "known from her first state on");
                double step = Double.isNaN(last) ? 0.0 : p.clock - last;
                last = p.clock;
                Check.that(step >= 0.0 && step <= 2.0, "the clock never runs back nor leaps (" + step + ")");
                if (firstTick) {
                    Check.near(p.clock, p.newest().tick() - FleetPlayback.DELAY, 1e-9, "her clock starts two ticks behind the newest");
                }
                Check.that(p.frame(p.clock, f), "her frame is known");
                Frame.unwind(was, f);
                // the truth: the server's frame at the clock, or at her first state while the clock is before it
                double tau = Math.max(p.clock, first);
                boolean inside = p.clock <= p.newest().tick();
                if (inside) {
                    insideTicks++;
                    long k = (long) Math.floor(tau);
                    double u = tau - k;
                    double[] sa = crowdShip(k);
                    double[] sb = crowdShip(k + 1);
                    truthFrame.set(sa[0] + (sb[0] - sa[0]) * u, sa[1], sa[2] + (sb[2] - sa[2]) * u, sa[3] + (sb[3] - sa[3]) * u);
                    Check.near(f.x, truthFrame.x, 1e-6, "drawn where the server had her (x)");
                    Check.near(f.z, truthFrame.z, 1e-6, "drawn where the server had her (z)");
                    Check.near(f.yaw, truthFrame.yaw, 1e-9, "drawn where the server had her (yaw)");
                }
                // never a leap: no further than she sails in the clock's step (from her entity's place: the ticks since it, and its byte)
                double gone = Math.hypot(f.x - was.x, f.z - was.z);
                double ticks = firstTick ? Math.max(1.0, p.clock - (first - 1)) : Math.max(step, 1.0);
                Check.that(gone <= CROWD_SPEED * ticks + 1e-6, "never a leap (" + gone + " in " + ticks + " ticks, seed " + seed + ")");
                double turned = Math.abs(f.yaw - was.yaw);
                Check.that(turned <= CROWD_TURN * ticks + (firstTick ? Math.toRadians(360.0 / 256.0) : 0.0) + 1e-9,
                    "nor a lurch round, nor a spin of whole turns (" + turned + ", seed " + seed + ")");
                Check.that(Math.abs(Frame.turnDegrees(was, f)) <= Math.toDegrees(turned) + 1e-6, "her turn the short way is the one drawn");
                if (!moved && f.x == was.x && f.z == was.z && f.yaw == was.yaw && !firstTick) {
                    held++;
                } else if (!firstTick) {
                    moved = true;
                }
                if (p.clock <= first) {
                    Check.that(f.x == p.at(p.clock).x() && f.z == p.at(p.clock).z(), "before her first state: drawn at it");
                }
                java.util.Set<Integer> seen = new java.util.HashSet<>();
                for (FleetPlayback.Rider r : p.riders(p.clock)) {
                    Check.that(p.rider(r.id(), p.clock, now), "who the state holds is placed");
                    seen.add(r.id());
                    f.toWorld(now[0], now[1], now[2], world);
                    if (firstTick) {
                        placedAtOnce++;
                        if (r.id() == 13) {
                            withBoarder++;
                        }
                        float[] at = crowdRider(r.id(), first);
                        if (p.clock <= first && at != null) {
                            Check.near(now[0], at[0], 1e-6, "aboard from the first frame, in their place (x)");
                            Check.near(now[2], at[2], 1e-6, "aboard from the first frame, in their place (z)");
                        }
                    }
                    if (r.id() == 12) {
                        Check.near(now[0], 0.5, 1e-6, "the one at the helm never drifts on her deck (x)");
                        Check.near(now[2], -4.0, 1e-6, "the one at the helm never drifts on her deck (z)");
                    }
                    if (inside && crowdTruth(r.id(), tau, truth)) {
                        double d = Math.sqrt(Math.pow(world[0] - truth[0], 2) + Math.pow(world[1] - truth[1], 2) + Math.pow(world[2] - truth[2], 2));
                        Check.that(d < 1e-3, "drawn where the server had them (" + r.id() + ", off " + d + ", seed " + seed + ")");
                    }
                    double[] before = drawn.get(r.id());
                    if (before != null) {
                        double walked = Math.hypot(world[0] - before[0], world[2] - before[2]);
                        double allowance = (CROWD_SPEED + CROWD_TURN * 7.0 + 0.13) * Math.max(step, 1.0) + 1e-3
                            + (silenceAt >= 0 && i >= silenceAt + 6 && i < silenceAt + 10 ? 0.13 * 6.0 : 0.0);
                        Check.that(walked <= allowance, "never a leap aboard (" + r.id() + " moved " + walked + ", seed " + seed + ")");
                    }
                    drawn.put(r.id(), world.clone());
                }
                drawn.keySet().retainAll(seen);
                firstTick = false;
                if (i >= 100) {
                    lag += p.newest().tick() - p.clock;
                }
            }
            Check.that(held <= (int) FleetPlayback.DELAY + 1, "she holds at her first state no longer than " + ((int) FleetPlayback.DELAY + 1)
                + " ticks (" + held + ", seed " + seed + ")");
            longestHold = Math.max(longestHold, held);
            // (on a network this rough, a state in ten late, she runs about a tick behind the newest come: inside what is known)
            Check.that(lag / 60.0 > 0.3 && lag / 60.0 <= FleetPlayback.DELAY + 0.5, "then behind the newest, as ever (on average " + lag / 60.0
                + ")");
            Check.that(insideTicks >= 0.7 * 160, "inside what is known most of the while (" + insideTicks + " of 160, seed " + seed + ")");
            starts++;
        }
        Check.that(starts == 60, "every start played (" + starts + ")");
        Check.that(withBoarder > 5 && withBoarder < starts, "some starts with the one who boards aboard, some without (" + withBoarder + ")");
        Check.that(placedAtOnce >= starts * 2, "everyone aboard placed from her first frame (" + placedAtOnce + ")");
        Check.that(longestHold >= 1, "the hold seen (" + longestHold + ")");
    }


    /**
     * 4.10.0: mobs finding their way about her decks (fleet/DeckNav): her walking graph joins her hold, her decks (and the Breakwater's
     * bridge) by her stairs; and a mob following its paths (the game's own rule, DeckNav.follow and aim) under her own collision
     * (fleet/DeckSolver, a zombie's box, its walking pace, gravity, Minecraft's step) gets there every time, never inside a wall.
     */
    /** The nodes reachable from {@code from} by her links (or, {@code reverse}, those from which it is reached). */
    static boolean[] reach(com.hexhaki.piece.fleet.DeckNav nav, int from, boolean reverse) {
        int n = nav.size();
        java.util.List<java.util.List<Integer>> into = new java.util.ArrayList<>();
        if (reverse) {
            for (int i = 0; i < n; i++) {
                into.add(new java.util.ArrayList<>());
            }
            for (int i = 0; i < n; i++) {
                for (int j : nav.links(i)) {
                    into.get(j).add(i);
                }
            }
        }
        boolean[] seen = new boolean[n];
        java.util.ArrayDeque<Integer> q = new java.util.ArrayDeque<>();
        q.add(from);
        seen[from] = true;
        while (!q.isEmpty()) {
            int k = q.poll();
            Iterable<Integer> next = reverse ? into.get(k) : java.util.Arrays.stream(nav.links(k)).boxed().toList();
            for (int j : next) {
                if (!seen[j]) {
                    seen[j] = true;
                    q.add(j);
                }
            }
        }
        return seen;
    }

    static void decks(ShipType t) {
        com.hexhaki.piece.fleet.DeckNav nav = com.hexhaki.piece.fleet.DeckNav.build(t);
        int n = nav.size();
        // her one walk: what a mob on her weather deck amidships can walk to and back from (5.0.1: links one way only, a drop off a gun's
        // carriage onto her deck, made the old grouping by links alone take in places one can leave but never reach)
        int seed = nav.nearest(0.0, t.deckY, 0.0, 2.0);
        Check.that(seed >= 0, t.id + ": a node amidships on her weather deck");
        boolean[] to = reach(nav, seed, false);
        boolean[] back = reach(nav, seed, true);
        int[] comp = new int[n];
        int biggest = 0;
        int biggestSize = 0;
        for (int i = 0; i < n; i++) {
            comp[i] = to[i] && back[i] ? 0 : -1;
            biggestSize += comp[i] == 0 ? 1 : 0;
        }
        // her levels all in one: the hold, the lower deck, the weather deck
        boolean hold = false;
        boolean lower = false;
        boolean weather = false;
        java.util.List<Integer> main = new java.util.ArrayList<>();
        for (int i = 0; i < n; i++) {
            if (comp[i] != biggest) {
                continue;
            }
            main.add(i);
            hold |= nav.ny[i] < (t.design ? 0.05 : 0.0); // (a design's lowest floor lies at her waterline)
            lower |= nav.ny[i] > 1.5 && nav.ny[i] < 3.0;
            weather |= Math.abs(nav.ny[i] - t.deckY) < 0.05;
        }
        Check.that(hold && lower && weather, t.id + ": her hold, lower deck and weather deck are one walk (" + biggestSize + " of " + n + ")");
        Check.that(biggestSize > n / 2, t.id + ": most of her floor is one walk");
        // walked by a mob under her collision, both ways, between far points and between her levels
        java.util.Random random = new java.util.Random(4100);
        DeckSolver solver = new DeckSolver();
        DeckSolver.Result r = new DeckSolver.Result();
        int walks = 0;
        int lowest = main.get(0);
        int highest = main.get(0);
        for (int i : main) {
            lowest = nav.ny[i] < nav.ny[lowest] ? i : lowest;
            highest = Math.abs(nav.ny[i] - t.deckY) < 0.05 && nav.nz[i] < nav.nz[highest] ? i : highest;
        }
        int[][] pairs = new int[100][];
        pairs[0] = new int[] {lowest, highest};
        pairs[1] = new int[] {highest, lowest};
        for (int k = 2; k < pairs.length; k++) {
            pairs[k] = new int[] {main.get(random.nextInt(main.size())), main.get(random.nextInt(main.size()))};
        }
        // 5.0.1: the Breakwater's bridge (9.06, up her open starboard stair) is in her one walk: from her hold to it and back
        int top = -1;
        int bridgeNodes = 0;
        for (int i = 0; i < n; i++) {
            if (Math.abs(nav.ny[i] - 9.06) < 0.05) {
                bridgeNodes++;
                top = comp[i] == biggest && (top < 0 || nav.nz[i] > nav.nz[top]) ? i : top;
            }
        }
        // (the Wyrm's 9.06 is her captain's cabin's roof, with no way up: only a ship with a command bridge is held to it)
        boolean hasBridge = java.util.Arrays.stream(t.solids).anyMatch(p -> p.bone().equals("command_bridge"));
        if (hasBridge && bridgeNodes > 0) {
            Check.that(top >= 0, t.id + ": her bridge is in her one walk (" + bridgeNodes + " nodes up there)");
            pairs[2] = new int[] {lowest, top};
            pairs[3] = new int[] {top, lowest};
        }
        for (int[] pair : pairs) {
            int[] path = nav.path(pair[0], pair[1]);
            Check.that(path != null, t.id + ": a path between two points of one walk");
            double x = nav.nx[pair[0]];
            double y = nav.ny[pair[0]] + 0.001;
            double z = nav.nz[pair[0]];
            double vy = 0.0;
            boolean ground = true;
            int index = 0;
            double length = 0.0;
            for (int k = 1; k < path.length; k++) {
                length += Math.hypot(nav.nx[path[k]] - nav.nx[path[k - 1]], nav.nz[path[k]] - nav.nz[path[k - 1]]);
            }
            int most = (int) (length / 0.12 * 3.0) + 60;
            int end = path[path.length - 1];
            boolean there = false;
            for (int tick = 0; tick < most && !there; tick++) {
                index = nav.follow(path, index, x, y, z);
                int aim = nav.aim(path, index, x, y, z);
                double dx = nav.nx[aim] - x;
                double dz = nav.nz[aim] - z;
                double d = Math.hypot(dx, dz);
                double speed = Math.min(0.12, d);
                double vx = d < 1e-6 ? 0.0 : dx / d * speed;
                double vz = d < 1e-6 ? 0.0 : dz / d * speed;
                vy = (vy - 0.08) * 0.98;
                solver.move(t, x, y, z, com.hexhaki.piece.fleet.DeckNav.W, com.hexhaki.piece.fleet.DeckNav.H, vx, vy, vz, ground,
                    com.hexhaki.piece.fleet.DeckNav.STEP, r);
                x += r.dx;
                y += r.dy;
                z += r.dz;
                ground = r.landed;
                if (r.landed || r.ceiling) {
                    vy = 0.0;
                }
                Check.that(solver.penetration(t, x, y, z, com.hexhaki.piece.fleet.DeckNav.W, com.hexhaki.piece.fleet.DeckNav.H) < 0.02,
                    t.id + ": a walking mob is never inside her walls");
                there = Math.hypot(nav.nx[end] - x, nav.nz[end] - z) < 0.4 && Math.abs(nav.ny[end] - y) < 0.3;
            }
            Check.that(there, t.id + String.format(java.util.Locale.ROOT, ": a mob walks her path from (%.2f %.2f %.2f) to (%.2f %.2f %.2f)",
                nav.nx[pair[0]], nav.ny[pair[0]], nav.nz[pair[0]], nav.nx[end], nav.ny[end], nav.nz[end]));
            walks++;
        }
        Check.that(walks == pairs.length, t.id + ": every walk made");
    }
    // ------------------------------------------------------------------------------------------------- 5.9.2: led about her decks

    /**
     * 5.9.2: whom a mob aboard makes for when no foe stands aboard her (fleet/DeckLead): a pet sets off after its owner past
     * FOLLOW_START across or for another of her levels and keeps on until FOLLOW_STOP on their level (no flicker between the two); it is
     * brought aboard to them from FETCH off (from FETCH_SWIMMING overboard), and set down beside them aboard with no walk to them from
     * FETCH_STUCK (the game's own teleport); a foe off her decks is heeded within SIDE_REACH; a led walk is planned again at once when there, only now and then when
     * no walk was found.
     */
    static void leadRules() {
        Check.that(!DeckLead.follows(false, 5.9, 0.0) && DeckLead.follows(false, 6.1, 0.0) && DeckLead.follows(false, 1.0, 2.5)
            && DeckLead.follows(false, 1.0, -2.5) && !DeckLead.follows(false, 1.0, 1.9), "lead: a pet sets off past six blocks across or for another level");
        Check.that(DeckLead.follows(true, 2.6, 0.0) && !DeckLead.follows(true, 2.4, 0.0) && DeckLead.follows(true, 2.0, 1.6)
            && !DeckLead.follows(true, 2.0, -1.4), "lead: following, a pet stops within two and a half blocks on its owner's level");
        for (double across = 0.0; across < 20.0; across += 0.05) {
            for (double rise = -4.0; rise <= 4.0; rise += 0.1) {
                Check.that(!DeckLead.follows(false, across, rise) || DeckLead.follows(true, across, rise),
                    "lead: a pet once set off keeps on (" + across + ", " + rise + ")");
                Check.that(DeckLead.follows(true, across, rise) || across <= DeckLead.FOLLOW_STOP, "lead: it stops only by its owner");
            }
        }
        Check.that(!DeckLead.fetched(false, false, false, 9.99) && DeckLead.fetched(false, false, false, DeckLead.FETCH)
            && DeckLead.fetched(false, true, false, 30.0), "lead: a pet ashore or on another ship is brought aboard from ten blocks off");
        Check.that(!DeckLead.fetched(false, false, true, 5.99) && DeckLead.fetched(false, false, true, 6.0),
            "lead: one overboard, from where it would set off after them on her decks");
        Check.that(!DeckLead.fetched(true, true, false, 100.0) && !DeckLead.fetched(true, false, false, 11.99)
            && DeckLead.fetched(true, false, false, 12.0) && !DeckLead.fetched(true, true, true, 100.0),
            "lead: one aboard her walks to them; with no walk, set down beside them from twelve blocks (the game's teleport)");
        Check.that(DeckLead.FETCH > DeckLead.FOLLOW_START && DeckLead.FETCH_SWIMMING > DeckNav.BESIDE_FAR + 1.0
            && DeckLead.FETCH_STUCK >= DeckLead.FETCH && DeckLead.FETCH_LOOK > DeckLead.FETCH_STUCK
            && DeckLead.FOLLOW_STOP < DeckLead.FOLLOW_START && DeckLead.FOLLOW_STOP >= DeckNav.BESIDE_FAR - 1.0,
            "lead: the distances in order (one set down beside its owner does not set off again at once)");
        Check.that(DeckLead.toSide(false, 48.0) && !DeckLead.toSide(false, 48.5) && !DeckLead.toSide(true, 3.0),
            "lead: a foe off her decks within 48 blocks brings a mob to her side");
        Check.that(DeckLead.replan(false, true, false, true, 0) && DeckLead.replan(true, false, false, true, 0),
            "lead: newly led, or there, planned at once");
        Check.that(!DeckLead.replan(true, false, true, true, 9) && DeckLead.replan(true, false, true, true, 10),
            "lead: no walk found, planned again only ten ticks on");
        Check.that(!DeckLead.replan(true, true, false, false, 9) && DeckLead.replan(true, true, false, false, 10)
            && !DeckLead.replan(true, true, false, true, 59) && DeckLead.replan(true, true, false, true, 60),
            "lead: walking, planned again ten ticks after its goal moved, and every three seconds");
    }

    /** Her one walk: the firm nodes a mob on her weather deck amidships can walk to and back from. */
    static java.util.List<Integer> oneWalk(ShipType t, DeckNav nav) {
        int seed = nav.nearest(0.0, t.deckY, 0.0, 2.0);
        Check.that(seed >= 0, t.id + ": a node amidships on her weather deck");
        boolean[] to = reach(nav, seed, false);
        boolean[] back = reach(nav, seed, true);
        java.util.List<Integer> main = new java.util.ArrayList<>();
        int size = 0;
        for (int i = 0; i < nav.size(); i++) {
            if (to[i] && back[i] && nav.firm[i]) {
                main.add(i);
            }
            size += to[i] && back[i] ? 1 : 0;
            // 5.9.2: her walks as DeckNav labels them are the nodes walked to and back from
            Check.that((nav.walk(i) == nav.walk(seed)) == (to[i] && back[i]), t.id + ": a node in her one walk by its label, as walked");
        }
        Check.that(nav.walkSize(seed) == size, t.id + ": her one walk's size by its label");
        return main;
    }

    /** A path's length across her decks (blocks). */
    static double length(DeckNav nav, int[] path) {
        double length = 0.0;
        for (int k = 1; k < path.length; k++) {
            length += Math.hypot(nav.nx[path[k]] - nav.nx[path[k - 1]], nav.nz[path[k]] - nav.nz[path[k - 1]]);
        }
        return length;
    }

    /**
     * 5.9.2: a pet set down beside its owner on her decks (DeckNav.beside, as FleetShip.besideOwner does) wherever the owner stands on
     * her one walk: a firm spot on their level, BESIDE_NEAR to BESIDE_FAR across, a short walk from them (never round a wall from them),
     * not inside her, standing on her floor under Minecraft's gravity; a spot found almost everywhere.
     */
    static void besides(ShipType t) {
        DeckNav nav = DeckNav.build(t);
        java.util.List<Integer> main = oneWalk(t, nav);
        java.util.Random random = new java.util.Random(5920);
        DeckSolver solver = new DeckSolver();
        DeckSolver.Result r = new DeckSolver.Result();
        int owners = 0;
        int spots = 0;
        for (int k = 0; k < main.size(); k += 23) {
            int i = main.get(k);
            double ox = nav.nx[i];
            double oy = nav.ny[i];
            double oz = nav.nz[i];
            int at = nav.nearest(ox, oy, oz, 1.5);
            int s = nav.beside(ox, oy, oz, random);
            owners++;
            Check.that(s >= 0 && at >= 0, t.id + ": someone on her deck has a spot beside them, or their own");
            if (s == at) {
                continue;
            }
            spots++;
            String what = t.id + String.format(java.util.Locale.ROOT, ": beside (%.2f %.2f %.2f) at (%.2f %.2f %.2f)", ox, oy, oz, nav.nx[s],
                nav.ny[s], nav.nz[s]);
            double across = Math.hypot(nav.nx[s] - ox, nav.nz[s] - oz);
            Check.that(nav.firm[s] && across >= DeckNav.BESIDE_NEAR - 1e-6 && across <= DeckNav.BESIDE_FAR + 1e-6
                && Math.abs(nav.ny[s] - nav.ny[at]) <= DeckNav.STEP + 1e-6, what + ": firm, on their level, near them");
            int[] home = nav.path(s, at);
            Check.that(home != null && length(nav, home) <= DeckNav.BESIDE_WINDING * across + DeckNav.BESIDE_SLACK + 0.5,
                what + ": a short walk to them (none round a wall)");
            double x = nav.nx[s];
            double y = nav.ny[s] + 0.001;
            double z = nav.nz[s];
            Check.that(solver.penetration(t, x, y, z, DeckNav.W, DeckNav.H) < 0.02, what + ": not inside her");
            double vy = 0.0;
            boolean ground = false;
            for (int tick = 0; tick < 6; tick++) {
                vy = (vy - 0.08) * 0.98;
                solver.move(t, x, y, z, DeckNav.W, DeckNav.H, 0.0, vy, 0.0, ground, DeckNav.STEP, r);
                y += r.dy;
                ground = r.landed;
                if (r.landed) {
                    vy = 0.0;
                }
            }
            Check.that(ground && Math.abs(y - nav.ny[s]) < 0.02, what + ": standing on her floor where set down");
        }
        Check.that(owners >= 20 && spots >= owners * 0.9, t.id + ": a spot beside her people almost everywhere (" + spots + " of " + owners + ")");
        System.out.println("FleetTests.besides " + t.id + ": a spot beside " + spots + " of " + owners);
    }

    /** One body walking its path a tick (DeckNav.follow and aim, at {@code speed}, under her collision): its feet into {@code at}. */
    static int walkTick(ShipType t, DeckNav nav, DeckSolver solver, DeckSolver.Result r, int[] path, int index, double[] at, double speed) {
        index = nav.follow(path, index, at[0], at[1], at[2]);
        int aim = nav.aim(path, index, at[0], at[1], at[2]);
        double dx = nav.nx[aim] - at[0];
        double dz = nav.nz[aim] - at[2];
        double d = Math.hypot(dx, dz);
        double v = Math.min(speed, d);
        at[3] = (at[3] - 0.08) * 0.98;
        solver.move(t, at[0], at[1], at[2], DeckNav.W, DeckNav.H, d < 1e-6 ? 0.0 : dx / d * v, at[3], d < 1e-6 ? 0.0 : dz / d * v, at[4] > 0,
            DeckNav.STEP, r);
        at[0] += r.dx;
        at[1] += r.dy;
        at[2] += r.dz;
        at[4] = r.landed ? 1 : 0;
        if (r.landed || r.ceiling) {
            at[3] = 0.0;
        }
        return index;
    }

    /** Gravity alone a tick (one standing). */
    static void standTick(ShipType t, DeckSolver solver, DeckSolver.Result r, double[] at) {
        at[3] = (at[3] - 0.08) * 0.98;
        solver.move(t, at[0], at[1], at[2], DeckNav.W, DeckNav.H, 0.0, at[3], 0.0, at[4] > 0, DeckNav.STEP, r);
        at[1] += r.dy;
        at[4] = r.landed ? 1 : 0;
        if (r.landed) {
            at[3] = 0.0;
        }
    }

    /**
     * 5.9.2: a pet following its owner about her decks (FleetShip.steer's rule: DeckLead.follows, replan, the node nearest them) while
     * they walk from one end of her one walk to another, at a player's pace, and then stand: never inside her walls, stopping only within
     * FOLLOW_STOP of them, and by them within a bounded time after they stop, where it stays (no setting off again). Between her levels
     * too (her hold, her decks).
     */
    static void following(ShipType t) {
        DeckNav nav = DeckNav.build(t);
        java.util.List<Integer> main = oneWalk(t, nav);
        java.util.Random random = new java.util.Random(5921);
        DeckSolver solver = new DeckSolver();
        DeckSolver.Result r = new DeckSolver.Result();
        int trials = 0;
        for (int trial = 0; trial < 40 && trials < 12; trial++) {
            int petAt = main.get(random.nextInt(main.size()));
            int from = main.get(random.nextInt(main.size()));
            int to = main.get(random.nextInt(main.size()));
            int[] ownerPath = nav.path(from, to);
            double startAcross = Math.hypot(nav.nx[petAt] - nav.nx[from], nav.nz[petAt] - nav.nz[from]);
            if (ownerPath == null || !DeckLead.follows(false, startAcross, nav.ny[from] - nav.ny[petAt]) && length(nav, ownerPath) < 8.0) {
                continue;
            }
            trials++;
            double[] owner = {nav.nx[from], nav.ny[from] + 0.001, nav.nz[from], 0.0, 1.0};
            double[] pet = {nav.nx[petAt], nav.ny[petAt] + 0.001, nav.nz[petAt], 0.0, 1.0};
            int ownerIndex = 0;
            boolean following = false;
            int[] path = null;
            int index = 0;
            int goal = -1;
            long planned = -1000;
            boolean failed = false;
            int stoppedAt = -1;
            int most = (int) ((length(nav, ownerPath) / 0.2 + 600));
            String what = t.id + String.format(java.util.Locale.ROOT, ": a pet from (%.1f %.1f %.1f) after its owner (%.1f %.1f %.1f) to (%.1f %.1f %.1f)",
                pet[0], pet[1], pet[2], owner[0], owner[1], owner[2], nav.nx[to], nav.ny[to], nav.nz[to]);
            int settled = 0;
            for (int tick = 0; tick < most; tick++) {
                // the owner walks at a player's pace, then stands
                int end = ownerPath[ownerPath.length - 1];
                boolean ownerThere = ownerIndex >= ownerPath.length - 1
                    && Math.hypot(nav.nx[end] - owner[0], nav.nz[end] - owner[2]) <= DeckNav.REACHED;
                if (!ownerThere) {
                    ownerIndex = walkTick(t, nav, solver, r, ownerPath, ownerIndex, owner, 0.2);
                } else {
                    standTick(t, solver, r, owner);
                    stoppedAt = stoppedAt < 0 ? tick : stoppedAt;
                }
                // the pet, by FleetShip.steer's rule
                double across = Math.hypot(owner[0] - pet[0], owner[2] - pet[2]);
                boolean wasFollowing = following;
                following = DeckLead.follows(following, across, owner[1] - pet[1]);
                if (!following) {
                    path = null;
                    standTick(t, solver, r, pet);
                    if (stoppedAt >= 0) {
                        Check.that(!wasFollowing || across <= DeckLead.FOLLOW_STOP, what + ": stops only by its owner");
                        settled++;
                    }
                } else {
                    int g = nav.nearest(owner[0], owner[1], owner[2], 1.5);
                    if (DeckLead.replan(wasFollowing, path != null, failed, g == goal, tick - planned)) {
                        int f = nav.nearest(pet[0], pet[1], pet[2], 1.0);
                        path = f < 0 || g < 0 ? null : nav.path(f, g);
                        failed = path == null;
                        index = 0;
                        goal = g;
                        planned = tick;
                    }
                    if (path != null) {
                        int last = path[path.length - 1];
                        index = walkTick(t, nav, solver, r, path, index, pet, 0.12);
                        if (index >= path.length - 1 && Math.hypot(nav.nx[last] - pet[0], nav.nz[last] - pet[2]) <= DeckNav.REACHED) {
                            path = null;
                        }
                    } else {
                        standTick(t, solver, r, pet);
                    }
                    settled = 0;
                }
                Check.that(solver.penetration(t, pet[0], pet[1], pet[2], DeckNav.W, DeckNav.H) < 0.02, what + ": never inside her walls");
                if (settled >= 40) {
                    break;
                }
            }
            double across = Math.hypot(owner[0] - pet[0], owner[2] - pet[2]);
            // by them: within FOLLOW_STOP where it last stopped following (checked as it stopped), and not far enough off to set out
            // again since (they may have walked past it)
            Check.that(stoppedAt >= 0 && settled >= 40 && !DeckLead.follows(false, across, owner[1] - pet[1]), what
                + String.format(java.util.Locale.ROOT, ": by them, and stays (%.2f across, %.2f up, at %.1f %.1f %.1f)", across, owner[1] - pet[1],
                pet[0], pet[1], pet[2]));
        }
        Check.that(trials >= 8, t.id + ": pets follow their owners all about her (" + trials + " walks)");
    }

    /**
     * 5.9.2: a mob aboard whose foe stands off her decks comes to her side nearest it (DeckNav.toward, as FleetShip.steer plans it): the
     * other ship alongside, her beam and a block off; foes along the other's deck, on a quay at her side, in the sea off her far side, her
     * bow and her stern. From mobs about her one walk: the spot is firm, in that walk (the mob walks there, never inside her walls, and
     * back: never down onto a perch it cannot leave), and none of her floor in it is nearer the foe. Alongside, where the decks meet, the spot is within a
     * blade's reach (SeaRules.STRIKE) of the foe at the other's near rail.
     */
    static void sides(ShipType a, ShipType b) {
        DeckNav nav = DeckNav.build(a);
        DeckNav other = DeckNav.build(b);
        java.util.List<Integer> main = oneWalk(a, nav);
        java.util.List<Integer> theirs = oneWalk(b, other);
        double off = a.maxX - b.minX + 1.0; // the other's frame in hers: alongside her starboard, a block between
        DeckSolver solver = new DeckSolver();
        DeckSolver.Result r = new DeckSolver.Result();
        java.util.Random random = new java.util.Random(5922);
        java.util.List<double[]> foes = new java.util.ArrayList<>();
        for (int k = 0; k < 10; k++) {
            int j = theirs.get(random.nextInt(theirs.size()));
            foes.add(new double[] {other.nx[j] + off, other.ny[j], other.nz[j]});
        }
        // the other's near rail: her firm nodes nearest this ship, along her
        double nearX = Double.MAX_VALUE;
        for (int j : theirs) {
            nearX = Math.abs(other.ny[j] - b.deckY) < 0.05 ? Math.min(nearX, other.nx[j]) : nearX;
        }
        java.util.List<double[]> rail = new java.util.ArrayList<>();
        for (int j : theirs) {
            if (Math.abs(other.ny[j] - b.deckY) < 0.05 && other.nx[j] <= nearX + 0.3 && other.nz[j] > a.minZ + 2.0 && other.nz[j] < a.maxZ - 2.0
                && rail.size() < 6 && random.nextInt(4) == 0) {
                rail.add(new double[] {other.nx[j] + off, other.ny[j], other.nz[j]});
            }
        }
        foes.addAll(rail);
        foes.add(new double[] {a.maxX + 2.0, a.deckY + 0.5, 0.0}); // a quay at her side
        foes.add(new double[] {a.minX - 3.0, -1.0, 2.0}); // in the sea off her far side
        foes.add(new double[] {0.0, -1.0, a.maxZ + 4.0}); // off her bow
        foes.add(new double[] {0.5, -1.0, a.minZ - 4.0}); // off her stern
        double worst = 0.0;
        for (int m = 0; m < 3; m++) {
            int from = main.get(random.nextInt(main.size()));
            boolean[] to = reach(nav, from, false);
            boolean[] back = reach(nav, from, true);
            for (double[] foe : foes) {
                String what = a.id + " beside " + b.id + String.format(java.util.Locale.ROOT, ": from (%.1f %.1f %.1f) toward a foe at (%.1f %.1f %.1f)",
                    nav.nx[from], nav.ny[from], nav.nz[from], foe[0], foe[1], foe[2]);
                int goal = nav.toward(from, foe[0], foe[1], foe[2]);
                Check.that(goal >= 0 && nav.firm[goal] && to[goal] && back[goal], what + ": a firm spot of hers it walks to and back from");
                double best = Double.MAX_VALUE;
                for (int i = 0; i < nav.size(); i++) {
                    if (to[i] && back[i] && nav.firm[i]) {
                        best = Math.min(best, sq(nav.nx[i] - foe[0]) + sq(nav.nz[i] - foe[2]) + 4.0 * sq(nav.ny[i] - foe[1]));
                    }
                }
                double got = sq(nav.nx[goal] - foe[0]) + sq(nav.nz[goal] - foe[2]) + 4.0 * sq(nav.ny[goal] - foe[1]);
                Check.that(got <= best + 1e-6, what + ": none of her floor it walks to and back from is nearer");
                int[] path = nav.path(from, goal);
                Check.that(path != null, what + ": her path there");
                double[] at = {nav.nx[from], nav.ny[from] + 0.001, nav.nz[from], 0.0, 1.0};
                int index = 0;
                boolean there = false;
                int most = (int) (length(nav, path) / 0.12 * 3.0) + 60;
                for (int tick = 0; tick < most && !there; tick++) {
                    index = walkTick(a, nav, solver, r, path, index, at, 0.12);
                    Check.that(solver.penetration(a, at[0], at[1], at[2], DeckNav.W, DeckNav.H) < 0.02, what + ": never inside her walls");
                    there = Math.hypot(nav.nx[goal] - at[0], nav.nz[goal] - at[2]) < 0.4 && Math.abs(nav.ny[goal] - at[1]) < 0.3;
                }
                Check.that(there, what + ": walks there");
                if (rail.contains(foe) && Math.abs(b.deckY - a.deckY) < 1.0) {
                    double reach = Math.sqrt(sq(nav.nx[goal] - foe[0]) + sq(nav.nz[goal] - foe[2]) + sq(nav.ny[goal] - foe[1]));
                    worst = Math.max(worst, reach);
                    Check.that(reach <= com.hexhaki.piece.npc.SeaRules.STRIKE + 1.0, what + String.format(java.util.Locale.ROOT,
                        ": at her side, near the foe across the gap (%.2f)", reach));
                }
            }
        }
        System.out.println("FleetTests.sides " + a.id + " beside " + b.id + ": " + foes.size() + " foes, nearest across the gap at most "
            + String.format(java.util.Locale.ROOT, "%.2f", worst));
    }

    static double sq(double v) {
        return v * v;
    }

    /**
     * 5.2.1 (the chart table's self-updating journey map): her chart lies on the two chart tables' own chart tiles and
     * nowhere else; each face within its table, on its top, the chart's own 3:2; the flagships' showroom has both in the fore cabin,
     * every hull has room for both (5.2.4: set by hand on her squares).
     */
    static void chartTables() {
        int charted = 0;
        for (com.hexhaki.piece.fleet.Dockyard.Piece p : com.hexhaki.piece.fleet.Dockyard.pieces()) {
            boolean table = p.id().equals("navigation_table") || p.id().equals("mapmakers_desk");
            Check.that(table == (p.chart() != null), p.id() + (table ? " carries her chart" : " carries no chart"));
            if (p.chart() == null) {
                continue;
            }
            charted++;
            double[] r = p.chart();
            double[] b = p.bounds();
            double across = r[3] - r[0];
            double deep = r[4] - r[2];
            Check.that(r.length == 5 && r[0] >= b[0] && r[3] <= b[3] && r[2] >= b[2] && r[4] <= b[5] && across > 0.6 && deep > 0.4,
                p.id() + "'s chart within its table (" + java.util.Arrays.toString(r) + ")");
            Check.that(r[1] > b[4] - 0.12 && r[1] <= b[4] + 1e-6, p.id() + "'s chart on its top (" + r[1] + " of " + b[4] + ")");
            Check.that(Math.abs(across / deep - (double) com.hexhaki.piece.fleet.Chart.W / com.hexhaki.piece.fleet.Chart.H) < 0.12,
                p.id() + "'s chart the chart's own 3:2 (" + across / deep + ")");
        }
        Check.that(charted == 2, "two chart tables (" + charted + ")");
        // the flagships' showroom has both in her fore cabin; every hull has room for both
        for (String ship : new String[] {"vermilion_wyrm", "g8_breakwater"}) {
            Map<String, String> was = new java.util.TreeMap<>();
            Map<String, String> show = com.hexhaki.piece.fleet.Dockyard.showroom(ship, was);
            java.util.Set<String> cabin = new java.util.TreeSet<>();
            for (Map.Entry<String, String> e : show.entrySet()) {
                if (e.getValue().equals("navigation_table") || e.getValue().equals("mapmakers_desk")) {
                    cabin.add(e.getValue() + "@" + was.get(e.getKey()));
                }
            }
            Check.that(cabin.equals(java.util.Set.of("navigation_table@fore_cabin_table_1", "mapmakers_desk@fore_cabin_table_2")),
                ship + "'s showroom has both chart tables in her fore cabin: " + cabin);
        }
        for (String ship : ShipTypes.IDS) {
            com.hexhaki.piece.fleet.Dockyard.Rooms rooms = com.hexhaki.piece.fleet.Dockyard.rooms(ship);
            String one = com.hexhaki.piece.fleet.Dockyard.nearest(rooms, Map.of(), "navigation_table", 0.0, 0.0, 0.0, 0, null);
            String two = one == null ? null : com.hexhaki.piece.fleet.Dockyard.nearest(rooms, Map.of(one, "navigation_table"), "mapmakers_desk", 0.0, 0.0, 0.0, 0, null);
            Check.that(one != null && two != null, ship + " has room for both chart tables (" + one + ", " + two + ")");
        }
    }

    /**
     * 5.2.6 (the fleet's figureheads: crafted, fitted in place of a hull's own, upgradable, each made to measure for its place): the
     * catalogue holds the fleet's 46 carvings and 8 colossal ones, each with its materials, each colossal one carved up from a regular one (its upgrade:
     * its recipe less that carving); every carving's item, model, icon, recipe and name are in the jar; each is fitted to every hull, one
     * bone `figurehead` on her own atlas, where her own figurehead is (its box meets hers); every hull's model and rig has the
     * `figurehead` bone the game hides, at her origin, unturned (client/fleet/Carving draws the carving there); the menu's press for
     * each state and what it takes.
     */
    @SuppressWarnings("unchecked")
    static void figureheads() throws Exception {
        java.util.List<com.hexhaki.piece.fleet.Figureheads.Carving> all = com.hexhaki.piece.fleet.Figureheads.all();
        if (all.isEmpty() && FleetTests.class.getResource("/data/hexpiece/ships/index.json") == null) {
            return; // (no built jar on the path)
        }
        long colossal = all.stream().filter(com.hexhaki.piece.fleet.Figureheads.Carving::colossal).count();
        Check.that(all.size() == 54 && colossal == 8, "figureheads: the fleet's 46 carvings and 8 colossal ones (" + all.size() + ", " + colossal + ")");
        Check.that(new java.util.HashSet<>(com.hexhaki.piece.fleet.Figureheads.ids()).size() == all.size(), "figureheads: every id once");
        Check.that(com.hexhaki.piece.fleet.Shipwright.materialName("hexhaki:figurehead_sea_dragon", 1).equals("1 sea dragon figurehead"),
            "figureheads: a carving named in a cost as it reads");
        // a cost as one says it (the colossal ones' materials among them)
        String[][] said = {{"minecraft:rose_bush", "4", "4 rose bushes"}, {"minecraft:blue_ice", "4", "4 blue ice"},
            {"minecraft:tropical_fish", "2", "2 tropical fish"}, {"minecraft:lapis_lazuli", "2", "2 lapis lazuli"},
            {"minecraft:dark_prismarine", "4", "4 dark prismarine"}, {"minecraft:prismarine_crystals", "4", "4 prismarine crystals"},
            {"minecraft:blaze_powder", "2", "2 blaze powder"}, {"minecraft:diamond", "4", "4 diamonds"}, {"#minecraft:logs", "3", "3 logs"},
            {"#minecraft:wool", "3", "3 wool"}, {"minecraft:gunpowder", "2", "2 gunpowder"}, {"minecraft:iron_ingot", "1", "1 iron ingot"},
            {"hexhaki:figurehead_stag", "2", "2 stag figureheads"}};
        for (String[] w : said) {
            String got = com.hexhaki.piece.fleet.Shipwright.materialName(w[0], Integer.parseInt(w[1]));
            Check.that(got.equals(w[2]), "a cost as one says it: " + got + " (" + w[2] + ")");
        }
        java.util.Set<String> recipes = new java.util.HashSet<>();
        for (com.hexhaki.piece.fleet.Figureheads.Carving c : all) {
            Check.that(!c.materials().isEmpty() && !c.name().isEmpty() && !c.groupName().isEmpty(), c.id() + ": named, grouped, with materials");
            Check.that(recipes.add(c.materials().toString()), c.id() + ": a recipe of its own (" + c.materials() + ")");
            if (c.colossal()) {
                com.hexhaki.piece.fleet.Figureheads.Carving from = com.hexhaki.piece.fleet.Figureheads.get(c.from());
                Check.that(from != null && !from.colossal() && c.id().equals(from.upgradeTo()), c.id() + ": carved up from a regular carving");
                Check.that(c.materials().stream().anyMatch(p -> p.material().equals(com.hexhaki.piece.fleet.Figureheads.item(c.from()))),
                    c.id() + ": its recipe takes the carving it is carved up from");
                java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> up = new java.util.ArrayList<>(c.materials());
                up.removeIf(p -> p.material().equals(com.hexhaki.piece.fleet.Figureheads.item(c.from())));
                Check.that(up.equals(c.upgrade()) && !up.isEmpty(), c.id() + ": its upgrade is its recipe less that carving");
                // the menu: carved up in place when she wears the regular one
                Check.that(com.hexhaki.piece.fleet.Figureheads.press(c, c.from(), 0) == com.hexhaki.piece.fleet.Figureheads.UPGRADE
                    && com.hexhaki.piece.fleet.Figureheads.cost(c, com.hexhaki.piece.fleet.Figureheads.UPGRADE).equals(c.upgrade()),
                    c.id() + ": Upgrade on her regular carving, its upgrade paid");
            } else {
                Check.that(c.from() == null && c.upgrade().isEmpty(), c.id() + ": a regular carving is carved from its materials");
            }
            Check.that(com.hexhaki.piece.fleet.Figureheads.press(c, "", 0) == com.hexhaki.piece.fleet.Figureheads.CARVE
                && com.hexhaki.piece.fleet.Figureheads.cost(c, com.hexhaki.piece.fleet.Figureheads.CARVE).equals(c.materials()),
                c.id() + ": Carve, its materials paid");
            Check.that(com.hexhaki.piece.fleet.Figureheads.press(c, "", 1) == com.hexhaki.piece.fleet.Figureheads.FIT
                && com.hexhaki.piece.fleet.Figureheads.cost(c, com.hexhaki.piece.fleet.Figureheads.FIT).isEmpty(), c.id() + ": carried, Fit (free)");
            Check.that(com.hexhaki.piece.fleet.Figureheads.press(c, c.id(), 1) == com.hexhaki.piece.fleet.Figureheads.TAKE_OFF,
                c.id() + ": worn, Take off");
            String item = "figurehead_" + c.id();
            for (String entry : new String[] {"/assets/hexhaki/models/item/" + item + ".json", "/assets/hexhaki/textures/item/figurehead/"
                + c.id() + ".png", "/data/hexhaki/recipes/figurehead/" + c.id() + ".json"}) {
                Check.that(FleetTests.class.getResource(entry) != null, c.id() + ": " + entry + " in the jar");
            }
            String recipe = new String(FleetTests.class.getResourceAsStream("/data/hexhaki/recipes/figurehead/" + c.id() + ".json").readAllBytes(),
                StandardCharsets.UTF_8);
            Check.that(recipe.contains("\"hexhaki:" + item + "\""), c.id() + ": its recipe makes its item");
        }
        // (the built jar's language file: the original's, first on the tests' path, is the same name)
        boolean named = false;
        for (java.util.Enumeration<java.net.URL> e = FleetTests.class.getClassLoader().getResources("assets/hexhaki/lang/en_us.json"); e.hasMoreElements(); ) {
            try (java.io.InputStream in = e.nextElement().openStream()) {
                named |= new String(in.readAllBytes(), StandardCharsets.UTF_8).contains("\"item.hexhaki.figurehead_wyvern\": \"Wyvern Figurehead\"");
            }
        }
        Check.that(named, "figureheads: named in the language file");
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            java.util.List<String> models = new java.util.ArrayList<>();
            for (ShipType.Rig rig : t.rigs) {
                models.add(rig.geo().substring(rig.geo().indexOf(':') + 1));
            }
            double[] own = null;
            for (String model : models) {
                Map<String, Object> geo = geometry("/assets/hexpiece/" + model);
                Map<String, Map<String, Object>> bones = new java.util.HashMap<>();
                for (Object b : (java.util.List<Object>) geo.get("bones")) {
                    bones.put((String) ((Map<String, Object>) b).get("name"), (Map<String, Object>) b);
                }
                Check.that(bones.containsKey("figurehead"), id + " " + model + ": her figurehead bone (hidden while she wears a carving)");
                for (String name = "figurehead"; name != null; name = (String) bones.get(name).get("parent")) {
                    Map<String, Object> bone = bones.get(name);
                    Check.that(zero(bone.get("pivot")) && zero(bone.get("rotation")), id + " " + model + ": " + name
                        + " at her origin, unturned (a carving is drawn there)");
                }
                if (own == null) {
                    // her own figurehead's box (px): its cubes, and its standard's where the look moved them (fleet_merge's replace)
                    own = box(bones.get("figurehead"), null);
                    Map<String, Object> standard = bones.get("option__figurehead__default__figurehead");
                    own = standard == null ? own : box(standard, own);
                }
            }
            if (t.design) {
                // 1.8.7: a design's stem is bare; the carvings of the hull she names, moved to it (client/fleet/Carving)
                Check.that(own == null, id + ": her stem bare");
                own = new double[] {-16, 0, Double.MAX_VALUE, 16, 0, -Double.MAX_VALUE};
                for (com.hexhaki.piece.fleet.Prism q : t.solids) {
                    if (q.id.startsWith("cutwater/")) {
                        own[2] = Math.min(own[2], q.minZ * 16);
                        own[5] = Math.max(own[5], q.maxZ * 16);
                    }
                }
            }
            Check.that(own != null, id + ": her own figurehead has cubes");
            int width = ((Number) ((Map<String, Object>) geometry("/assets/hexpiece/geo/" + id + ".geo.json").get("description"))
                .get("texture_width")).intValue();
            for (com.hexhaki.piece.fleet.Figureheads.Carving c : all) {
                String res = com.hexhaki.piece.fleet.Figureheads.geo(t.carvings, c.id());
                Map<String, Object> geo = geometry("/assets/" + res.replace(':', '/'));
                java.util.List<Object> bones = (java.util.List<Object>) geo.get("bones");
                Map<String, Object> bone = (Map<String, Object>) bones.get(0);
                Check.that(bones.size() == 1 && "figurehead".equals(bone.get("name")) && zero(bone.get("pivot")) && zero(bone.get("rotation")),
                    id + " " + c.id() + ": one bone `figurehead`, in her bind space");
                Check.that(((Number) ((Map<String, Object>) geo.get("description")).get("texture_width")).intValue() == width,
                    id + " " + c.id() + ": on her own atlas");
                double[] b = box(bone, null);
                for (int k = 0; k < 3; k++) {
                    b[k] += t.carvingAt[k] * 16;
                    b[k + 3] += t.carvingAt[k] * 16;
                }
                // (its foot at her stem, where her own figurehead stands fore and aft, and on her middle line; the G-8's own is her
                // icebreaker cheeks low on her stem, so not its height)
                Check.that(own[2] - 16 <= b[5] && b[5] <= own[5] + 16 && Math.abs(b[0] + b[3]) < 2,
                    id + " " + c.id() + ": on her bow, at her stem, on her middle line (" + b[5] + " in " + own[2] + ".." + own[5] + ")");
                // (a small carving, the skull or the sun, stands a block shorter than the flagships' own dragon: as it was fitted)
                Check.that(b[2] < own[5] - 8, id + " " + c.id() + ": stands out before her bow as hers does (" + b[2] + " / " + own[5] + ")");
            }
        }
    }

    @SuppressWarnings("unchecked")
    static Map<String, Object> geometry(String resource) throws Exception {
        try (java.io.InputStream in = FleetTests.class.getResourceAsStream(resource)) {
            Check.that(in != null, resource + " in the jar");
            String text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            return (Map<String, Object>) ((java.util.List<Object>) ((Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(text))
                .get("minecraft:geometry")).get(0);
        }
    }

    @SuppressWarnings("unchecked")
    static boolean zero(Object v) {
        if (v == null) {
            return true;
        }
        for (Object o : (java.util.List<Object>) v) {
            if (((Number) o).doubleValue() != 0.0) {
                return false;
            }
        }
        return true;
    }

    /** A bone's cubes' box (px: min x, y, z, max x, y, z; unturned), grown over {@code into}. */
    @SuppressWarnings("unchecked")
    static double[] box(Map<String, Object> bone, double[] into) {
        double[] b = into != null ? into.clone() : new double[] {1e9, 1e9, 1e9, -1e9, -1e9, -1e9};
        Object cubes = bone.get("cubes");
        if (cubes == null) {
            return into;
        }
        for (Object o : (java.util.List<Object>) cubes) {
            Map<String, Object> cube = (Map<String, Object>) o;
            java.util.List<Object> origin = (java.util.List<Object>) cube.get("origin");
            java.util.List<Object> size = (java.util.List<Object>) cube.get("size");
            for (int k = 0; k < 3; k++) {
                double lo = ((Number) origin.get(k)).doubleValue();
                b[k] = Math.min(b[k], lo);
                b[k + 3] = Math.max(b[k + 3], lo + ((Number) size.get(k)).doubleValue());
            }
        }
        return b;
    }

    /**
     * A blow on a hull (fleet/ShipBlows): three quarters of it off a player's ship, half again more with Armament Haki, capped; the
     * sea's own ships in full; nothing from nothing; one user's blows once a GAP, a harder one in between for the difference; a blow's
     * line sampled finely enough never to step over a hull; Gear 5's effects as blows (its beats, bounces and lightning none); and her
     * hull met (ShipType.hullMet): inside her outline up to her bulwarks' band, and for someone standing on her only her deck and under.
     */
    static void seaCombat(ShipType t) {
        Check.that(ShipBlows.share(10.0F, false) == 7.5F && ShipBlows.share(10.0F, true) == 11.25F, "sea combat: its share of a blow, more with Haki");
        Check.that(ShipBlows.share(0.0F, true) == 0.0F && ShipBlows.share(-4.0F, false) == 0.0F && ShipBlows.share(Float.NaN, false) == 0.0F,
            "sea combat: nothing from nothing");
        Check.that(ShipBlows.share(39.0F, true) <= ShipBlows.MOST, "sea combat: a blow never more than a ball and a half's");
        Check.that(ShipBlows.share(ShipBlows.ULTIMATE_BLOW, false) == 120.0F && ShipBlows.share(ShipBlows.ULTIMATE_BLOW, true) == ShipBlows.MOST_ULTIMATE
            && ShipBlows.share(1000.0F, true) == ShipBlows.MOST_ULTIMATE, "sea combat: an ultimate's 120, at most 160");
        float hull = t.hullStrength;
        Check.that(hull / ShipBlows.onHull(ShipBlows.MOST_ULTIMATE, hull) >= 8.0F && ShipBlows.onHull(5.0F, hull) == 5.0F
            && ShipBlows.onHull(ShipBlows.MOST_ULTIMATE, 450.0F) <= 450.0F / 8.0F,
            "sea combat: " + t.id + " (" + hull + ") never sunk in fewer than eight of the hardest blows, nor the sloop; a small one whole");
        long none = Long.MIN_VALUE;
        Check.that(ShipBlows.counts(none, 0L) && !ShipBlows.counts(100L, 100L + ShipBlows.GAP - 1) && ShipBlows.counts(100L, 100L + ShipBlows.GAP)
            && ShipBlows.counts(100L, 50L), "sea combat: one user's blows once a GAP (and after the clock went back)");
        Check.that(ShipBlows.counted(none, 0.0F, 0L, 9.0F) == 9.0F && ShipBlows.counted(100L, 5.0F, 104L, 90.0F) == 85.0F
            && ShipBlows.counted(100L, 90.0F, 104L, 5.0F) == 0.0F && ShipBlows.counted(100L, 90.0F, 100L + ShipBlows.GAP, 5.0F) == 5.0F,
            "sea combat: a jab never spares her the blow after it, and a volley is never more than its hardest");
        Check.that(ShipBlows.blast(0.0) == 0.0F && ShipBlows.blast(Double.NaN) == 0.0F && ShipBlows.blast(1.5) > 0.0F
            && ShipBlows.blast(6.0) > ShipBlows.blast(3.0) && ShipBlows.blast(1000.0) < ShipBlows.ULTIMATE,
            "sea combat: every explosion hurts a hull, the wider the more, never as an ultimate does");
        for (double radius = 0.1; radius <= 12.0; radius += 0.7) {
            for (double length = 0.0; length <= 300.0; length += 13.0) {
                int n = ShipBlows.samples(length, radius);
                double step = n > 1 ? length / (n - 1) : 0.0;
                Check.that(n >= 1 && n <= 161 && (n == 161 || step <= Math.max(0.5, radius) + 1e-9), "sea combat: a blow's line sampled, "
                    + length + " long, " + radius + " round: " + n);
                Check.that(ShipBlows.step(length, radius) == 1.0 / Math.max(1, n - 1), "sea combat: how far apart its samples lie");
            }
        }
        Check.that(ShipBlows.gear("IMPACT", 1.0F) > 0.0F && ShipBlows.gear("STAR_GUN", 1.5F) > ShipBlows.gear("IMPACT", 1.5F)
            && ShipBlows.gear("AWAKEN_LAND", 4.0F) == ShipBlows.ULTIMATE_BLOW && ShipBlows.gear("RUBBER_FIELD", 40.0F) > 0.0F,
            "sea combat: Gear 5's blows");
        for (String no : new String[] {"AWAKEN_BURST", "BOUNCE", "THROW_LIGHTNING", "AWAKEN_LIGHTNING", "LIGHTNING_LANCE", "STAR_TRAIL", null}) {
            Check.that(ShipBlows.gear(no, 2.0F) == 0.0F, "sea combat: Gear 5's " + no + " is no blow");
        }
        Check.that(ShipBlows.gearReach("RUBBER_FIELD", 42.0F) == 30.0 && ShipBlows.gearReach("IMPACT", Float.NaN) > 1.0
            && ShipBlows.gear("STAR_GUN", Float.NaN) > 0.0F, "sea combat: Gear 5's reaches kept in bounds");
        double z = (t.minZ + t.maxZ) * 0.5;
        Check.that(t.hullMet(0.0, t.deckY - 0.5, z, 0.0) && t.hullMet(0.0, t.deckY - 0.5, z, 0.0, true), t.id + ": her hull met under her deck");
        Check.that(t.hullMet(0.0, t.deckY + 1.5, z, 0.0) && !t.hullMet(0.0, t.deckY + 1.5, z, 0.0, true),
            t.id + ": a blow at her rail's height meets her, but not from her own deck");
        Check.that(!t.hullMet(0.0, t.deckY + 4.0, z, 0.0) && !t.hullMet(0.0, t.deckY + 1.6, z, 1.0, true) && t.hullMet(0.0, t.deckY + 1.6, z, 2.0, true),
            t.id + ": over her band nothing; from her own deck only a blow reaching down into it");
        // what stands over her bulwarks stops a move too: each solid up there met from every side, just short of its face
        for (Prism p : t.solids) {
            double low = Math.max(p.minY, t.deckY + 2.0);
            if (p.rail || p.maxY <= low + 0.05) {
                continue;
            }
            double y = (low + p.maxY) * 0.5;
            Check.that(t.upperMet(p.cx, y, p.cz, p.cx, y, p.cz, 0.05) == 0.0, t.id + ": inside " + p.id);
            for (double[] from : new double[][] {{p.cx + 60.0, y, p.cz}, {p.cx - 60.0, y, p.cz}, {p.cx, y, p.cz + 90.0}, {p.cx, y + 60.0, p.cz}}) {
                double u = t.upperMet(from[0], from[1], from[2], p.cx, y, p.cz, 0.05);
                Check.that(u > 0.0 && u <= 1.0, t.id + ": a beam at " + p.id + " passes through her (" + u + ")");
            }
        }
        Check.that(t.upperMet(-60.0, t.maxY + 2.0, z, 60.0, t.maxY + 2.0, z, 0.5) < 0.0 && t.upperMet(60.0, t.deckY + 3.0, t.minZ - 20.0,
            61.0, t.maxY, t.maxZ + 20.0, 0.5) < 0.0, t.id + ": nothing over her or beside her");
        Prism wall = Prism.box("wall", -1.0, 0.0, -1.0, 1.0, 4.0, 1.0);
        Check.near(wall.met(-11.0, 2.0, 0.0, 20.0, 0.0, 0.0, 0.0), 0.5, 1.0E-9, "a wall met at its face");
        Check.that(wall.met(-11.0, 5.0, 0.0, 20.0, 0.0, 0.0, 0.5) < 0.0 && wall.met(-11.0, 5.0, 0.0, 20.0, 0.0, 0.0, 1.5) > 0.0
            && wall.met(-11.0, 2.0, 0.0, 9.0, 0.0, 0.0, 0.0) < 0.0, "over it, reaching down onto it, and short of it");
        Check.that(!t.hullMet(40.0, t.deckY - 0.5, z, 1.0) && !t.hullMet(0.0, t.deckY - 0.5, t.maxZ + 3.0, 1.0), t.id + ": nothing off her sides");
    }

    /** 5.4.0: every fruit's, blade's and Haki's move lands on ships as on bodies (the files that strike bodies call server/ShipStrikes). */
    static void seaCombatSites() throws Exception {
        String[] files = {"UoMoves", "WindForce", "DragonJaws", "PikaMoves", "GuraMoves", "GuraUltimate", "PhoenixMoves", "MaguMoves", "HieMoves", "HoroMoves",
            "SupaMoves", "ItoMoves", "MochiMoves", "SoruMoves", "IronFist", "NikaWhip", "BaneKit", "BeriKit", "JikiMoves", "SunaMoves",
            "AlloMoves", "MeraMoves", "NoroMoves", "LucciMoves", "UshiMoves", "AwakenedMoves", "GomuMoves", "StormBolt", "SixPowers",
            "BomuKit", "KiroKit", "ShariKit", "SubeKit", "StyleCombat", "SwordServer", "HakiSlashes", "IkokuServer",
            "ConquestServer", "MaserServer", "AirServer", "GunShots", "ConquerorAura"};
        for (String f : files) {
            String src = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/" + f + ".java"));
            Check.that(src.contains("ShipStrikes."), "sea combat: " + f + " lands its blows on ships");
        }
        // 5.5.3 (the Conqueror's held release does no damage at all): the Conqueror's release no longer strikes ships
        Check.that(!java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ConquerorRelease.java"))
            .contains("ShipStrikes."), "sea combat: the Conqueror's release no longer strikes ships (5.5.3)");
        String strikes = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/ShipStrikes.java"));
        Check.that(strikes.contains("ship.owner == null ? Float.isNaN(this.sea) ? ShipBlows.onSea(this.damage, haki) : ShipBlows.offSea(this.sea, haki)")
            && strikes.contains("ShipBlows.onPlayers(this.damage, haki, ship.maxHealth)") && strikes.contains("ship.damage(counted, this.user, false)") && !strikes.contains("FleetSounds"),
            "sea combat: a blow on a hull is quiet (THE SOUND RULE: the move's own sound is the moment's one)");
        // the sea's own ships by a blow's own strength: an end-game one sinks a brig, two the Wyrm, three the Breakwater
        float ultimate = ShipBlows.onSea(ShipBlows.ULTIMATE_BLOW, false);
        Check.that(ultimate >= 850.0F && ultimate < 1400.0F && ultimate * 2.0F >= 1400.0F && ultimate * 2.0F < 2000.0F && ultimate * 3.0F >= 2000.0F,
            "sea combat: an end-game blow sinks a brig of the sea's, two the Wyrm, three the Breakwater (" + ultimate + ")");
        Check.that(ShipBlows.onSea(1000.0F, true) == ShipBlows.MOST_ON_SEA, "sea combat: no blow over the most one takes");
        Check.that(ShipBlows.onSea(10.0F, false) == 10.0F * ShipBlows.SEA_SCALE && ShipBlows.onSea(20.0F, false) == 2.0F * ShipBlows.onSea(10.0F, false)
            && ShipBlows.onSea(10.0F, true) > ShipBlows.onSea(10.0F, false) && ShipBlows.onSea(0.0F, true) == 0.0F
            && ShipBlows.onSea(Float.NaN, true) == 0.0F, "sea combat: on the sea's own ship a blow in proportion to it");
        Check.that(ShipBlows.onPlayers(1000.0F, true, 1400.0F) == 160.0F && ShipBlows.onPlayers(30.0F, false, 1400.0F) * 5.0F
            < ShipBlows.onSea(30.0F, false), "sea combat: a player's ship, their base, takes far less of it");
        // the Slow fruit's photons: she barely makes way while they last, and gathers way again after
        ShipMotion slowed = new ShipMotion();
        slowed.anchored = false;
        slowed.sails = ShipMotion.SAILS_MAX;
        for (int i = 0; i < 400; i++) {
            slowed.step(0);
        }
        double way = slowed.speed;
        slowed.drag = ShipMotion.SLOWED;
        for (int i = 0; i < 20; i++) {
            slowed.step(0);
        }
        Check.that(way > 0.1 && slowed.speed < way * 0.2 && slowed.speed > 0.0, "a slowed ship: " + way + " to " + slowed.speed);
        slowed.drag = 1.0;
        for (int i = 0; i < 400; i++) {
            slowed.step(0);
        }
        Check.near(slowed.speed, way, 1.0E-6, "she gathers way again");
        // how strong each hull is (build.py's FLEET_STRENGTH, by side and tier): every size far stronger than the last, a flagship's 1,000 and more
        java.util.regex.Matcher strengths = java.util.regex.Pattern.compile("\\(\"(pirate|marine)\", (\\d)\\): (\\d+)").matcher(
            java.nio.file.Files.readString(java.nio.file.Path.of("build.py")).split("FLEET_STRENGTH = ", 2)[1].split("\n", 2)[0]);
        Map<String, Integer> strong = new java.util.HashMap<>();
        while (strengths.find()) {
            strong.put(strengths.group(1) + strengths.group(2), Integer.parseInt(strengths.group(3)));
        }
        for (String side : new String[] {"pirate", "marine"}) {
            Check.that(strong.get(side + 1) >= 400 && strong.get(side + 2) >= 1.8 * strong.get(side + 1) && strong.get(side + 3) >= 1.5 * strong.get(side + 2)
                && strong.get(side + 3) >= 1000, "sea combat: the " + side + " hulls' strengths " + strong);
        }
        // her hull stops every move as rock does: the flights and beams ask fleet/Hulls, never the blocks alone
        java.nio.file.Path root = java.nio.file.Path.of("src/main/java/com/hexhaki/piece");
        for (String f : new String[] {"server/JikiMoves", "server/PikaMoves", "server/MeraMoves", "server/SunaMoves", "server/MaguMoves",
            "server/HieMoves", "server/MochiMoves", "server/IronFist", "server/NoroMoves", "server/UoMoves", "server/DragonEmbers", "server/UshiMoves",
            "server/LucciMoves", "server/MaserServer", "server/StormBolt", "server/ItoMoves", "server/PhoenixMoves", "server/GuraMoves",
            "server/GunShots", "client/jiki/JikiFx", "client/dragon/UoFx", "client/soru/SoruFx", "client/noro/NoroFx", "client/gear/BoltFx"}) {
            Check.that(java.nio.file.Files.readString(root.resolve(f + ".java")).contains("Hulls.clip("), "sea combat: " + f + " stopped by a hull");
        }
        String aura = java.nio.file.Files.readString(root.resolve("server/ConquerorAura.java"));
        Check.that(aura.contains("ShipStrikes.blast(player, at, radius)"), "sea combat: every move's explosion strikes the hulls it reaches");
        Check.that(java.nio.file.Files.readString(java.nio.file.Path.of("patch/PiecePatch.java")).contains("hullClips(node, \"throwLimb\""),
            "sea combat: Gear 5's fists stopped by a hull");
        String hulls = java.nio.file.Files.readString(root.resolve("fleet/Hulls.java"));
        Check.that(hulls.contains("ship == aboard && !ship.natural") && !hulls.contains(".client."),
            "sea combat: no move stopped by the deck its user stands on, but the sea's own");
        Check.that(strikes.contains("!CrewServer.passes(ship, this.user.m_20148_())"),
            "sea combat: never the striker's own ship nor a crewmate's (it passes through them: CrewServer.passes)");
        Check.that(strikes.contains("ship == this.aboard() && !ship.natural"), "sea combat: never the ship she stands on but the sea's own");
    }

    /**
     * A ship's mending (fleet/Mending). Under fire for 10 seconds after a hit; by hand a
     * plank mends 25 at each carpenter's pace, under fire 7 at her whole crew's plank a second, which never keeps up with one gun (a
     * cannonball's 40 every 5 seconds); the hammer mends her whole for the planks it takes by hand, never under fire, sinking, whole or
     * the sea's own.
     */
    static void mending() {
        long never = Long.MIN_VALUE;
        Check.that(!com.hexhaki.piece.fleet.Mending.underFire(never, 1000L) && com.hexhaki.piece.fleet.Mending.underFire(100L, 100L)
            && com.hexhaki.piece.fleet.Mending.underFire(100L, 299L) && !com.hexhaki.piece.fleet.Mending.underFire(100L, 300L)
            && !com.hexhaki.piece.fleet.Mending.underFire(100L, 50L), "mending: under fire for 10 seconds after a hit");
        Check.that(com.hexhaki.piece.fleet.Mending.ready(0L, never, 5L, false) && !com.hexhaki.piece.fleet.Mending.ready(10L, never, 14L, false)
            && com.hexhaki.piece.fleet.Mending.ready(10L, 13L, 15L, false), "mending: by hand at each carpenter's own pace");
        Check.that(!com.hexhaki.piece.fleet.Mending.ready(0L, 100L, 119L, true) && com.hexhaki.piece.fleet.Mending.ready(118L, 100L, 120L, true)
            && com.hexhaki.piece.fleet.Mending.ready(never, never, 0L, true) && com.hexhaki.piece.fleet.Mending.ready(0L, 500L, 120L, true),
            "mending: under fire at her whole crew's pace (and after the clock went back)");
        float underFire = com.hexhaki.piece.fleet.Mending.perPlank(true) * 20.0F / com.hexhaki.piece.fleet.Mending.FIRE_TICKS;
        float calm = com.hexhaki.piece.fleet.Mending.perPlank(false) * 20.0F / com.hexhaki.piece.fleet.Mending.HAND_TICKS;
        Check.that(underFire < 40.0F / 5.0F && calm > underFire, "mending: under fire, slower than one gun's balls come in (" + underFire + "/s)");
        Check.that(com.hexhaki.piece.fleet.Mending.planks(200.0F, 200.0F) == 0 && com.hexhaki.piece.fleet.Mending.planks(180.0F, 200.0F) == 1
            && com.hexhaki.piece.fleet.Mending.planks(195.0F, 200.0F) == 1 && com.hexhaki.piece.fleet.Mending.planks(0.0F, 200.0F) == 8
            && com.hexhaki.piece.fleet.Mending.planks(-5.0F, 200.0F) == 8 && com.hexhaki.piece.fleet.Mending.planks(199.9999F, 200.0F) == 0
            && com.hexhaki.piece.fleet.Mending.planks(10.0F, 0.0F) == 0 && com.hexhaki.piece.fleet.Mending.planks(105.6F, 480.0F) == 15,
            "mending: the planks a hull takes");
        Check.that(com.hexhaki.piece.fleet.Mending.cost(480.0F, 480.0F).isEmpty()
            && com.hexhaki.piece.fleet.Mending.cost(400.0F, 480.0F).equals(java.util.List.of(new com.hexhaki.piece.fleet.Shipwright.Part(
                com.hexhaki.piece.fleet.Shipwright.PLANKS, 4))), "mending: the hammer asks the planks mending by hand takes");
        Check.that(com.hexhaki.piece.fleet.Mending.blocked(false, false, false, false) == null
            && com.hexhaki.piece.fleet.Mending.blocked(true, false, false, false) != null
            && com.hexhaki.piece.fleet.Mending.blocked(false, true, false, false) != null
            && com.hexhaki.piece.fleet.Mending.blocked(false, false, true, false) != null
            && com.hexhaki.piece.fleet.Mending.blocked(false, false, false, true).contains("by hand"), "mending: when the hammer cannot");
        ShipyardView.State s = new ShipyardView.State();
        ShipyardView.fill(s, ShipTypes.get("cinderfin_sloop"), "working", java.util.Set.of(), java.util.Map.of(), 0.5F, false, false, false, m -> 64);
        Check.that(s.mendCost.size() == 1 && s.mendCost.get(0).enough() && s.mendCost.get(0).text().startsWith(
                com.hexhaki.piece.fleet.Mending.planks(0.5F * ShipTypes.get("cinderfin_sloop").hullStrength, ShipTypes.get("cinderfin_sloop").hullStrength) + " "),
            "mending: the Hull tab shows her mending's cost (" + s.mendCost + ")");
        ShipyardView.fill(s, ShipTypes.get("cinderfin_sloop"), "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, m -> 0);
        Check.that(s.mendCost.isEmpty(), "mending: nothing to mend on a whole hull");
    }

    /**
     * 5.4.2 (a sea ship needs a helmsman: killed, she stops; her whole crew killed, she goes down; her gunners walk to a gun, man it,
     * fire and reload; the sea's ships slower and rarer, more likely the more stars and only near an island; the starters' jib gone):
     * fleet/CrewPosts, the sea's own ships'
     * speeds and odds, and the jib gone.
     */
    static void seaCrews() throws Exception {
        // her sailors: her helmsman first, her officers next, the rest her deckhands
        Check.that(com.hexhaki.piece.fleet.CrewPosts.role(0, 0) == com.hexhaki.piece.fleet.CrewPosts.HELMSMAN
            && com.hexhaki.piece.fleet.CrewPosts.role(0, 1) == com.hexhaki.piece.fleet.CrewPosts.HELMSMAN
            && com.hexhaki.piece.fleet.CrewPosts.role(1, 1) == com.hexhaki.piece.fleet.CrewPosts.OFFICER
            && com.hexhaki.piece.fleet.CrewPosts.role(1, 0) == com.hexhaki.piece.fleet.CrewPosts.HAND
            && com.hexhaki.piece.fleet.CrewPosts.role(2, 1) == com.hexhaki.piece.fleet.CrewPosts.HAND, "sea crews: helmsman, officers, deckhands");
        // enough deckhands for a whole broadside (her guns bearing one way) on every hull of the sea's own
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            java.util.Set<String> all = new java.util.TreeSet<>();
            for (ShipType.Slot slot : bare.slots) {
                all.add(slot.socket());
            }
            ShipType t = ShipTypes.fitted(bare, all);
            int port = 0;
            int starboard = 0;
            int ahead = 0;
            for (ShipType.Gun g : t.guns) {
                port += com.hexhaki.piece.fleet.SeaBattle.bears(g, -1.0, 0.0) ? 1 : 0;
                starboard += com.hexhaki.piece.fleet.SeaBattle.bears(g, 1.0, 0.0) ? 1 : 0;
                ahead += com.hexhaki.piece.fleet.SeaBattle.bears(g, 0.0, -1.0) ? 1 : 0;
            }
            int hands = SeaShips.crew(t.tier) - 1; // (her officers are besides)
            Check.that(hands >= Math.max(ahead, Math.max(port, starboard)) && hands >= 1, "sea crews: " + id + "'s " + hands
                + " deckhands man a whole broadside (" + port + " port, " + starboard + " starboard, " + ahead + " ahead)");
            Check.that(t.points.get("helm_control") != null, "sea crews: " + id + " has a helm for her helmsman");
        }
        // her guns dealt: the guns that bear first, never one gun to two, a gunner at a bearing gun keeps it
        int[] dealt = com.hexhaki.piece.fleet.CrewPosts.deal(new boolean[] {true, true, false}, new int[] {-1, -1},
            new double[][] {{1.0, 5.0, 2.0}, {2.0, 6.0, 1.0}});
        Check.that(dealt[0] >= 0 && dealt[1] >= 0 && dealt[0] != dealt[1] && dealt[0] <= 1 && dealt[1] <= 1,
            "sea crews: two free deckhands to the two guns that bear (" + dealt[0] + ", " + dealt[1] + ")");
        dealt = com.hexhaki.piece.fleet.CrewPosts.deal(new boolean[] {true, false}, new int[] {1}, new double[][] {{4.0, 0.0}});
        Check.that(dealt[0] == 0, "sea crews: a gunner leaves a gun that does not bear for one that does (" + dealt[0] + ")");
        dealt = com.hexhaki.piece.fleet.CrewPosts.deal(new boolean[] {true, true}, new int[] {1, -1}, new double[][] {{0.0, 3.0}, {0.5, 9.0}});
        Check.that(dealt[0] == 1 && dealt[1] == 0, "sea crews: a gunner at a bearing gun keeps it (" + dealt[0] + ", " + dealt[1] + ")");
        dealt = com.hexhaki.piece.fleet.CrewPosts.deal(new boolean[] {false}, new int[] {-1, -1, 0}, new double[][] {{1.0}, {2.0}, {3.0}});
        Check.that(dealt[2] == 0 && dealt[0] == com.hexhaki.piece.fleet.CrewPosts.NONE && dealt[1] == com.hexhaki.piece.fleet.CrewPosts.NONE,
            "sea crews: more deckhands than guns, the rest have none; a gunner keeps a gun no one else needs");
        java.util.Random random = new java.util.Random(542L);
        for (int trial = 0; trial < 4000; trial++) {
            int guns = 1 + random.nextInt(16);
            int hands = random.nextInt(9);
            boolean[] bears = new boolean[guns];
            int bearing = 0;
            for (int g = 0; g < guns; g++) {
                bears[g] = random.nextInt(3) == 0;
                bearing += bears[g] ? 1 : 0;
            }
            int[] holding = new int[hands];
            boolean[] held = new boolean[guns];
            double[][] way = new double[hands][guns];
            for (int k = 0; k < hands; k++) {
                int g = random.nextInt(guns + 3) - 3;
                holding[k] = g >= 0 && !held[g] ? g : -1;
                if (holding[k] >= 0) {
                    held[holding[k]] = true;
                }
                for (int j = 0; j < guns; j++) {
                    way[k][j] = random.nextDouble() * 20.0;
                }
            }
            int[] out = com.hexhaki.piece.fleet.CrewPosts.deal(bears, holding, way);
            boolean[] taken = new boolean[guns];
            int manned = 0;
            int mannedBearing = 0;
            boolean ok = out.length == hands;
            for (int k = 0; k < hands && ok; k++) {
                int g = out[k];
                if (g == com.hexhaki.piece.fleet.CrewPosts.NONE) {
                    continue;
                }
                ok = g >= 0 && g < guns && !taken[g];
                if (ok) {
                    taken[g] = true;
                    manned++;
                    mannedBearing += bears[g] ? 1 : 0;
                }
                ok &= holding[k] < 0 || !bears[holding[k]] || g == holding[k];
            }
            Check.that(ok, "sea crews: deal " + trial + ": every gun to one at most, a gunner at a bearing gun keeps it");
            Check.that(manned == Math.min(hands, guns), "sea crews: deal " + trial + ": every deckhand at a gun while there are guns ("
                + manned + " of " + hands + " for " + guns + ")");
            Check.that(mannedBearing == Math.min(hands, bearing), "sea crews: deal " + trial + ": the guns that bear manned first ("
                + mannedBearing + " of " + bearing + ")");
        }
        // she goes down with no one left; she stands to her guns while her foe is in sight and a while after
        Check.that(com.hexhaki.piece.fleet.CrewPosts.founders(true, 0) && !com.hexhaki.piece.fleet.CrewPosts.founders(true, 1)
            && !com.hexhaki.piece.fleet.CrewPosts.founders(false, 0), "sea crews: her whole crew dead, she founders (not before she had one)");
        Check.that(com.hexhaki.piece.fleet.CrewPosts.atQuarters(0) && com.hexhaki.piece.fleet.CrewPosts.atQuarters(
            com.hexhaki.piece.fleet.CrewPosts.STAND_DOWN - 1) && !com.hexhaki.piece.fleet.CrewPosts.atQuarters(com.hexhaki.piece.fleet.CrewPosts.STAND_DOWN)
            && !com.hexhaki.piece.fleet.CrewPosts.atQuarters(-5), "sea crews: at quarters while her foe is in sight and 20 seconds after");
        // a gunner's arm works the reload, its strokes within it
        int strokes = 0;
        for (int left = 0; left <= com.hexhaki.piece.fleet.SeaBattle.RELOAD; left++) {
            strokes += com.hexhaki.piece.fleet.CrewPosts.stroke(left) ? 1 : 0;
        }
        Check.that(strokes == com.hexhaki.piece.fleet.CrewPosts.STROKES.length && !com.hexhaki.piece.fleet.CrewPosts.stroke(0)
            && !com.hexhaki.piece.fleet.CrewPosts.stroke(com.hexhaki.piece.fleet.SeaBattle.RELOAD), "sea crews: the reload's strokes inside it");
        // the ship's own wiring (no server here): she sails only with her helmsman at her helm, her guns fire only by her gunners at them
        String ship = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/FleetShip.java"));
        Check.that(ship.contains("if (!this.helmManned(level)) {") && ship.contains("this.headed && this.helmManned(level) ? SeaShips.rudder"),
            "sea crews: no helmsman at her helm, her sails come in and her rudder goes amidships");
        Check.that(ship.contains("continue; // no one at it: silent") && ship.contains("this.layOn(level, g, f, l, aim, gunner)")
            && ship.contains("    void layOn(ServerLevel level, int g, FleetShip f, double[] l, double[] aim, Mob gunner)"),
            "sea crews: a gun no one mans is silent; the sea's own guns are laid only by their gunners");
        Check.that(ship.contains("CrewPosts.founders(this.mustered, alive.size())") && ship.contains("this.founder();"),
            "sea crews: her whole crew dead, she goes down");
        String server = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/SeaShipsServer.java"));
        Check.that(server.contains("s.takePost(fighter, 0)") && server.contains("s.mustered = !s.crew.isEmpty()"),
            "sea crews: her helmsman mustered at her helm");
        Check.that(server.contains("random.m_188500_() < chance && (random.m_188500_() < SeaShips.OPEN_SEA || nearLand(level"),
            "sea ships: by the player's stars, near an island or (less often) on the open sea");
        // a ship whose sails come in drifts to a stop within a couple of seconds
        ShipMotion m = new ShipMotion();
        m.anchored = false;
        m.setSails(SeaShips.CRUISE);
        for (int tick = 0; tick < 400; tick++) {
            m.step(0);
        }
        Check.that(m.speed > 0.05, "sea crews: under way at her cruise (" + m.speed + ")");
        m.setSails(-m.sails);
        int stopped = -1;
        for (int tick = 0; tick < 200 && stopped < 0; tick++) {
            m.step(0);
            stopped = Math.abs(m.speed) < 1e-6 ? tick : -1;
        }
        Check.that(stopped >= 0 && stopped <= 60, "sea crews: her helmsman dead, she drifts to a stop (" + stopped + " ticks)");
        // slower: her cruise a slow walk's way, never every sail in a fight
        double cruise = ShipMotion.SAIL_SPEED[SeaShips.CRUISE - ShipMotion.SAILS_MIN] * 20.0;
        Check.that(cruise <= 2.5, "sea ships: her cruise " + cruise + " blocks a second (no faster than 2.5)");
        for (double d = 0.0; d <= 200.0; d += 5.0) {
            for (boolean broadside : new boolean[] {true, false}) {
                int sails = com.hexhaki.piece.fleet.SeaBattle.sails(0.0, 0.3, d, 18.0, broadside);
                Check.that(sails < ShipMotion.SAILS_MAX && sails <= com.hexhaki.piece.fleet.SeaBattle.CLOSING_SAILS,
                    "sea battle: never every sail (" + sails + " at " + d + ")");
            }
        }
        // the odds: a ship now and then near an island, likelier with stars, Marines likelier with stars
        // 5.5.1 (pirate ships more common, still not one every five minutes): one look a minute, a ship every four to five minutes by an island with no stars, fewer on the open sea
        // rarer again, and only under sail: a look every minute and a half of sailing, about one ship in half an hour by an island
        Check.that(SeaShips.TRY_EVERY >= 1800 && SeaShips.chance(0) >= 0.03 && SeaShips.chance(0) <= 0.08 && SeaShips.OPEN_SEA < 1.0,
            "sea ships: now and then, never one after another (" + SeaShips.chance(0) + " a look)");
        // 6.0.7: two of the sea's ships of the two sides fight in about AT_WAR of their meetings, the same either way round
        int wars = 0;
        java.util.Random pairs = new java.util.Random(11);
        for (int i = 0; i < 4000; i++) {
            long a = pairs.nextLong();
            long b = pairs.nextLong();
            Check.that(SeaShips.atWar(a, b) == SeaShips.atWar(b, a), "sea ships: at war or not, both agree");
            wars += SeaShips.atWar(a, b) ? 1 : 0;
        }
        Check.that(Math.abs(wars / 4000.0 - SeaShips.AT_WAR) < 0.04, "sea ships: at war in about " + SeaShips.AT_WAR + " of meetings (" + wars
            / 4000.0 + ")");
        // 5.5.1: what they are: civilians common with no stars and rare when hunted, warships often passing by; passengers by size
        int civilians = 0;
        int passing = 0;
        int hunted = 0;
        java.util.Random kinds = new java.util.Random(5);
        for (int i = 0; i < 4000; i++) {
            int k = SeaShips.kind(kinds.nextDouble(), kinds.nextDouble(), 0);
            civilians += k == SeaShips.CIVILIAN ? 1 : 0;
            passing += k == SeaShips.PASSING ? 1 : 0;
            hunted += SeaShips.kind(kinds.nextDouble(), kinds.nextDouble(), 5) == SeaShips.CIVILIAN ? 1 : 0;
        }
        Check.that(civilians > 800 && civilians < 1200 && passing > 1000 && hunted < civilians / 4,
            "sea ships: civilians common, warships passing by, civilians few for the hunted (" + civilians + ", " + passing + ", " + hunted + ")");
        Check.that(SeaShips.passengers(1) >= 3 && SeaShips.passengers(2) > SeaShips.passengers(1), "a passenger ship's passengers by her size");
        Check.that(server.contains("return false; // 5.5.1: a passenger ship is no one's foe, and fights no one")
            && server.contains("return false; // 5.5.1: a warship passing by: only a ship that fires on her"),
            "sea ships: no one hunts a passenger ship; a passing warship fights only who fires on her");
        Check.that(!SeaShips.civilianName(1).isEmpty() && !SeaShips.civilianName(-7).isEmpty(), "a passenger ship's name");
        for (int heat = 1; heat <= 5; heat++) {
            Check.that(SeaShips.chance(heat) > SeaShips.chance(heat - 1) && SeaShips.chance(heat) <= SeaShips.MOST_CHANCE,
                "sea ships: the hotter, the likelier (" + SeaShips.chance(heat) + ")");
            Check.that(SeaShips.marine(heat) > SeaShips.marine(heat - 1) && SeaShips.marine(heat) <= 0.9, "sea ships: the hotter, the more Marines");
        }
        Check.that(Math.abs(SeaShips.marine(0) - 0.5) < 1e-9 && SeaShips.pirate(0.6, 0) && !SeaShips.pirate(0.4, 0) && !SeaShips.pirate(0.6, 5),
            "sea ships: half pirates with no heat, nearly all Marines at five");
        // the starters' jib never drawn (and only theirs: the brigs and flagships have none)
        Check.that(ShipPose.GONE.contains("sail_jib"), "the jib: gone");
        for (String id : ShipTypes.IDS) {
            ShipType t = load(id);
            boolean starter = t.tier == 1 && !t.design;
            for (String bone : ShipPose.GONE) {
                Check.that(t.pivots.containsKey(bone) == starter, "the jib: " + id + (starter ? " had it" : " never had it"));
            }
        }
        String model = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/FleetModel.java"));
        Check.that(model.contains("ShipPose.GONE") && model.contains("gone.setHidden(true)"), "the jib: hidden in every rig");
    }

    /**
     * What the chests hold: their ranks by the ship (the bigger, the finer), everything in them by their rank, every blade in the chests of
     * its own rank and Napoleon in none, the Magical Root likelier the finer the chest.
     */
    static void cargo(java.util.function.IntUnaryOperator rand) {
        // the ranks: every weight a chance, a bigger ship's chests finer, the treasure fleet's and the Lord's rare at least
        for (int tier = 1; tier <= 3; tier++) {
            double finer = -1.0;
            for (com.hexhaki.piece.world.Seas.Sea sea : com.hexhaki.piece.world.Seas.Sea.values()) {
                double mean = 0.0;
                for (int i = 0; i < 40_000; i++) {
                    mean += com.hexhaki.piece.fleet.CrateLoot.rank(tier, sea, rand) / 40_000.0;
                }
                Check.that(mean > finer + 0.03, "cargo: the farther out, the finer the chests (tier " + tier + ", " + sea.label + ": " + mean + ")");
                finer = mean;
            }
        }
        double before = -1.0;
        for (int tier = 1; tier <= 3; tier++) {
            double mean = 0.0;
            for (int i = 0; i < 20_000; i++) {
                mean += com.hexhaki.piece.fleet.CrateLoot.rank(tier, com.hexhaki.piece.world.Seas.Sea.EAST_BLUE, rand) / 20_000.0;
            }
            Check.that(mean > before + 0.2, "cargo: the bigger she is, the finer her chests (tier " + tier + ": " + mean + ")");
            before = mean;
        }
        for (int[] weights : new int[][] {com.hexhaki.piece.fleet.CrateLoot.FLEET, com.hexhaki.piece.fleet.CrateLoot.LORD}) {
            for (int i = 0; i < 4000; i++) {
                Check.that(com.hexhaki.piece.fleet.CrateLoot.rank(weights, rand) >= ChestArt.RARE, "cargo: rare at least");
            }
        }
        // every store is an item of the game's or of the mod's, a chapter with something in it, its counts and ranks in order
        java.util.Set<String> own = new java.util.HashSet<>();
        for (com.hexhaki.piece.cooking.Seafood.Food f : com.hexhaki.piece.cooking.Seafood.all()) {
            own.add("hexhaki:" + f.id());
        }
        java.util.List<com.hexhaki.piece.fleet.CrateLoot.Store> all = new java.util.ArrayList<>(com.hexhaki.piece.fleet.CrateLoot.FOOD);
        all.addAll(com.hexhaki.piece.fleet.CrateLoot.STORES);
        all.addAll(com.hexhaki.piece.fleet.CrateLoot.FINE);
        java.util.Set<String> once = new java.util.HashSet<>();
        for (com.hexhaki.piece.fleet.CrateLoot.Store st : all) {
            Check.that(once.add(st.item()) && st.pirate() > 0 && st.marine() > 0 && st.least() >= 1 && st.least() <= st.most()
                && st.from() >= ChestArt.COMMON && st.from() <= st.to() && st.to() <= ChestArt.MYTHICAL, "cargo: " + st.item() + " in order");
            for (int rank = st.from(); rank <= st.to(); rank++) {
                Check.that(com.hexhaki.piece.fleet.CrateLoot.one(st, rank, rand) != null, "cargo: a rank " + rank + " chest has " + st.item());
            }
        }
        // the chests, rank by rank and side by side
        java.util.Map<Integer, java.util.Set<String>> blades = new java.util.TreeMap<>();
        java.util.Set<String> dishes = new java.util.HashSet<>();
        double worthBefore = 0.0;
        for (int rank = ChestArt.COMMON; rank <= ChestArt.MYTHICAL; rank++) {
            int n = 12_000;
            int roots = 0;
            int swords = 0;
            int guns = 0;
            int most = 0;
            double stacks = 0.0;
            blades.put(rank, new java.util.TreeSet<>());
            for (int i = 0; i < n; i++) {
                java.util.List<String[]> crate = com.hexhaki.piece.fleet.CrateLoot.roll(rank, i % 2 == 0 ? "pirate" : "marine", rand);
                java.util.Set<String> seen = new java.util.HashSet<>();
                boolean food = false;
                for (String[] stack : crate) {
                    String id = stack[0];
                    int count = Integer.parseInt(stack[1]);
                    Check.that(seen.add(id), "cargo: never two stacks of one thing in a chest (" + id + ")");
                    Check.that(count >= 1 && count <= 64, "cargo: a stack is 1 to 64 (" + id + " " + count + ")");
                    Check.that(!id.startsWith("#") && !id.contains("napoleon") && !id.contains("kibble"), "cargo: " + id + " may lie in a chest");
                    Check.that(rank >= ChestArt.LEGENDARY || !id.equals("minecraft:diamond"), "cargo: no diamond in a rank " + rank + " chest");
                    Check.that(rank >= ChestArt.MYTHICAL || !id.contains("netherite"), "cargo: netherite in a mythical chest alone");
                    if (id.startsWith("hexhaki:katana_")) {
                        blades.get(rank).add(id);
                        swords++;
                    } else if (id.equals("hexhaki:magical_root")) {
                        roots++;
                    } else if (id.startsWith("hexhaki:gun_")) {
                        guns++;
                    } else if (own.contains(id)) {
                        food = true;
                        dishes.add(id);
                    }
                }
                Check.that(seen.stream().noneMatch(id -> id.startsWith("hexhaki:gun_")) || seen.contains("hexhaki:bullet"), "cargo: a gun lies with its bullets");
                most = Math.max(most, crate.size());
                stacks += crate.size() / (double) n;
            }
            Check.near(swords / (double) n, com.hexhaki.piece.treasure.TreasureBlades.CARGO[rank] / 100.0, 0.02, "cargo: blades in rank " + rank);
            Check.near(roots / (double) n, com.hexhaki.piece.treasure.TreasureRules.rootCargo(rank) / 1000.0, 0.01, "cargo: roots in rank " + rank);
            Check.that(guns > 0 == rank >= ChestArt.UNCOMMON, "cargo: a gun from an uncommon chest up (rank " + rank + ": " + guns + ")");
            Check.that(most <= 16 && stacks > worthBefore, "cargo: the finer the chest, the more in it (rank " + rank + ": " + stacks + ", at most "
                + most + ")");
            worthBefore = stacks;
        }
        Check.that(dishes.size() > 350, "cargo: the cookbook's dishes and stores found at sea (" + dishes.size() + ")");
        // a chest holds blades of its own rank and of those below, by its odds; Napoleon and those the warlords guard lie in none
        java.util.Set<com.hexhaki.piece.sword.Katana> found = java.util.EnumSet.noneOf(com.hexhaki.piece.sword.Katana.class);
        for (int rank = ChestArt.COMMON; rank <= ChestArt.MYTHICAL; rank++) {
            int[] odds = com.hexhaki.piece.treasure.TreasureBlades.OF[rank];
            java.util.Set<String> may = new java.util.TreeSet<>();
            java.util.Set<String> must = new java.util.TreeSet<>();
            int whole = 0;
            for (int of = ChestArt.COMMON; of <= ChestArt.MYTHICAL; of++) {
                whole += odds[of];
                Check.that(of <= rank || odds[of] == 0, "cargo: nothing above its own rank in a rank " + rank + " chest");
                for (com.hexhaki.piece.sword.Katana blade : com.hexhaki.piece.treasure.TreasureBlades.of(of)) {
                    Check.that(of != rank || found.add(blade), "cargo: " + blade + " has one rank");
                    if (odds[of] > 0) {
                        may.add(com.hexhaki.piece.treasure.TreasureBlades.item(blade));
                    }
                    if (odds[of] >= 300) {
                        must.add(com.hexhaki.piece.treasure.TreasureBlades.item(blade));
                    }
                }
            }
            Check.that(whole == 1000 && odds[rank] > 0, "cargo: a rank " + rank + " chest's odds make a thousand");
            Check.that(!must.isEmpty() && may.containsAll(blades.get(rank)) && blades.get(rank).containsAll(must),
                "cargo: a rank " + rank + " chest's blades " + blades.get(rank) + " are " + may);
        }
        int lords = com.hexhaki.piece.npc.WarlordRules.Who.lords().size();
        Check.that(found.size() == com.hexhaki.piece.sword.Katana.values().length - 1 - lords
            && !found.contains(com.hexhaki.piece.sword.Katana.NAPOLEON) && java.util.Arrays.stream(com.hexhaki.piece.npc.WarlordRules.Who.values())
                .noneMatch(who -> found.contains(who.blade)), "cargo: every blade but Napoleon and the warlords' is found (" + found.size() + ")");
        for (com.hexhaki.piece.sword.Katana blade : com.hexhaki.piece.sword.Katana.values()) {
            String where = com.hexhaki.piece.treasure.TreasureBlades.where(blade);
            Check.that(blade == com.hexhaki.piece.sword.Katana.NAPOLEON ? where == null : where != null && !where.contains("you"),
                "cargo: " + blade + "'s tooltip says where it is found");
        }
        Check.that(com.hexhaki.piece.treasure.TreasureBlades.rank(com.hexhaki.piece.sword.Katana.GRYPHON) == ChestArt.MYTHICAL
            && com.hexhaki.piece.treasure.TreasureBlades.rank(com.hexhaki.piece.sword.Katana.SILVER_CRANE) == ChestArt.RARE,
            "cargo: Gryphon in a mythical chest, the Silver Crane in a rare one");
        treasured();
    }

    /** How seldom a fine blade is found, chest by chest: a crew's blade is what a chest holds, a rare one a find, a mythical one a lifetime's. */
    static void treasured() {
        double[][] cargo = new double[5][5];
        for (int rank = 0; rank < 5; rank++) {
            for (int of = 0; of < 5; of++) {
                cargo[rank][of] = com.hexhaki.piece.treasure.TreasureBlades.CARGO[rank] / 100.0 * com.hexhaki.piece.treasure.TreasureBlades.OF[rank][of] / 1000.0;
            }
        }
        Check.that(cargo[2][2] < 0.03 && cargo[3][2] < 0.04 && cargo[4][2] < 0.1, "cargo: a rare blade is a find");
        Check.that(cargo[3][3] < 0.005 && cargo[4][3] < 0.015 && cargo[4][4] < 0.003, "cargo: a legendary or a mythical blade is hardly ever found");
        for (int tier = 0; tier < 3; tier++) {
            double[] all = new double[5];
            for (int rank = 0; rank < 5; rank++) {
                for (int of = 0; of < 5; of++) {
                    all[of] += com.hexhaki.piece.fleet.CrateLoot.SHIP[tier][rank] / 1000.0 * cargo[rank][of];
                }
            }
            Check.that(all[0] + all[1] > 6 * (all[2] + all[3] + all[4]) && all[2] > 5 * (all[3] + all[4]),
                "cargo: of a ship's blades nearly all are the crews' (tier " + (tier + 1) + ": " + java.util.Arrays.toString(all) + ")");
        }
        int[] beast = com.hexhaki.piece.treasure.TreasureBlades.BEAST;
        Check.that(beast[0] + beast[1] == 0 && beast[2] + beast[3] + beast[4] == 1000, "a beast's and a vault's blade is a rare one at the least");
        Check.that(com.hexhaki.piece.treasure.TreasureBlades.FALLEN > 0 && com.hexhaki.piece.treasure.TreasureBlades.FALLEN <= 10, "a beaten pirate's blade: now and then");
    }

    /**
     * A sunk ship leaves chests of cargo floating, better the bigger she was ({@link #cargo}); a spear cast like a
     * fishing rod hauls a crate in, and a click on one in the world pulls it in the same way, into the empty hand; a chest opens only
     * from the hand, what is not taken falling at its opener's feet; unclaimed, it is gone after five minutes, its countdown floating
     * over it: fleet/CrateLoot, the chests thrown clear of every hull, ShipCrateItem's slots, the rocking (afloat only), the countdown, and
     * the wiring by source.
     */
    static void crates() throws Exception {
        java.util.Random random = new java.util.Random(543);
        java.util.function.IntUnaryOperator rand = bound -> random.nextInt(bound);
        // her chests: none as often as not from a starter, the likelier one, or more, the bigger she is, never a sure thing
        double some = 0.0;
        for (int tier = 1; tier <= 3; tier++) {
            int[] left = new int[6];
            for (int i = 0; i < 100_000; i++) {
                left[com.hexhaki.piece.fleet.CrateLoot.crates(tier, rand)]++;
            }
            double any = 1.0 - left[0] / 100_000.0;
            Check.that(any > some && any < 0.85 && left[4] == 0 && left[5] == 0 && (tier == 3 || left[3] == 0),
                "crates: a tier " + tier + " hull leaves " + java.util.Arrays.toString(left));
            Check.that(tier > 1 || any > 0.3 && any < 0.55, "crates: a starter's is about even (" + any + ")");
            some = any;
        }
        cargo(rand);
        // placed, a chest's stacks are spread over its 27 slots, never two in one
        for (int n = 1; n <= 27; n++) {
            java.util.Set<Integer> slots = new java.util.HashSet<>();
            for (int k = 0; k < n; k++) {
                int slot = com.hexhaki.piece.fleet.ShipCrateItem.slot(k, n);
                Check.that(slot >= 0 && slot <= 26 && slots.add(slot), "crates: stack " + k + " of " + n + " in its own slot (" + slot + ")");
            }
        }
        // a floating chest rocks gently, still while reeled in
        double bob = 0.0;
        double roll = 0.0;
        double pitch = 0.0;
        for (int id = 0; id < 40; id++) {
            for (double t = 0.0; t < 600.0; t += 0.5) {
                double[] r = com.hexhaki.piece.client.fleet.CrateRenderer.rock(t, id, false);
                bob = Math.max(bob, Math.abs(r[0]));
                roll = Math.max(roll, Math.abs(r[1]));
                pitch = Math.max(pitch, Math.abs(r[2]));
            }
            double[] still = com.hexhaki.piece.client.fleet.CrateRenderer.rock(123.0, id, true);
            Check.that(still[0] == 0.0 && still[1] == 0.0 && still[2] == 0.0, "crates: still while reeled in");
            // on the ground it lies still; half afloat (coming ashore or afloat) it rocks half as much, never more than afloat
            for (double t = 0.0; t < 600.0; t += 7.25) {
                double[] ground = com.hexhaki.piece.client.fleet.CrateRenderer.rock(t, id, false, 0.0);
                Check.that(ground[0] == 0.0 && ground[1] == 0.0 && ground[2] == 0.0,
                    "crates: still on the ground (" + id + " at " + t + ")");
                double[] sea = com.hexhaki.piece.client.fleet.CrateRenderer.rock(t, id, false, 1.0);
                double[] old = com.hexhaki.piece.client.fleet.CrateRenderer.rock(t, id, false);
                double[] half = com.hexhaki.piece.client.fleet.CrateRenderer.rock(t, id, false, 0.5);
                double[] over = com.hexhaki.piece.client.fleet.CrateRenderer.rock(t, id, false, 3.0);
                for (int k = 0; k < 3; k++) {
                    Check.that(sea[k] == old[k] && over[k] == sea[k], "crates: afloat it rocks as it always has, and never more");
                    Check.near(half[k], sea[k] * 0.5, 1e-12, "crates: half afloat, half the rocking");
                }
            }
        }
        Check.that(bob > 0.02 && bob <= 0.05 && roll > 3.0 && roll <= 5.0 && pitch > 2.0 && pitch <= 3.5,
            "crates: it rocks on the swell, gently (bob " + bob + ", roll " + roll + ", pitch " + pitch + ")");
        // its rocking's share eases in as it comes afloat and out as it comes ashore: smoothly, never past its end, settled within 2 s
        for (boolean afloat : new boolean[] {true, false}) {
            float sway = afloat ? 0.0F : 1.0F;
            float to = afloat ? 1.0F : 0.0F;
            int ticks = 0;
            while (sway != to && ticks < 200) {
                float next = com.hexhaki.piece.fleet.ChestArt.sway(sway, afloat);
                Check.that(afloat ? next > sway && next <= 1.0F : next < sway && next >= 0.0F,
                    "crates: its rocking eases toward its state");
                Check.that(Math.abs(next - sway) <= com.hexhaki.piece.fleet.ChestArt.SWAY_EASE + 1e-6F,
                    "crates: never a jolt (" + (next - sway) + ")");
                sway = next;
                ticks++;
            }
            Check.that(sway == to && ticks >= 10 && ticks <= 40, "crates: its rocking settles " + (afloat ? "afloat" : "ashore") + " in "
                + ticks + " ticks");
            Check.that(com.hexhaki.piece.fleet.ChestArt.sway(to, afloat) == to, "crates: settled, it stays");
        }
        // thrown from every hull of the sea's own, fully fitted: it starts clear of her, never lands on her, and falls into the sea outside her
        com.hexhaki.piece.fleet.DeckSolver solver = new com.hexhaki.piece.fleet.DeckSolver();
        com.hexhaki.piece.fleet.DeckMover mover = new com.hexhaki.piece.fleet.DeckMover();
        double h = com.hexhaki.piece.fleet.CrateLoot.HALF;
        for (String id : ShipTypes.IDS) {
            ShipType bare = load(id);
            ShipType t = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            com.hexhaki.piece.fleet.DeckMover.Hull[] hull = {new com.hexhaki.piece.fleet.DeckMover.Hull(t,
                new com.hexhaki.piece.fleet.Frame(0.0, 0.0, 0.0, 0.0), 1)};
            for (int n = 2; n <= 5; n++) {
                for (int k = 0; k < n; k++) {
                    double[] at = com.hexhaki.piece.fleet.CrateLoot.overSide(t, k, n, solver);
                    Check.that(solver.penetration(t, at[0], at[1], at[2], h, com.hexhaki.piece.fleet.CrateLoot.HIGH) <= 0.0
                        && at[1] >= t.deckY + 0.6 && Math.abs(at[3]) == 1.0 && Math.signum(at[0]) == at[3],
                        "crates: " + id + "'s chest " + k + " of " + n + " starts clear of her, over her side (" + at[0] + ", " + at[1] + ", "
                            + at[2] + ")");
                    for (double[] v : new double[][] {{com.hexhaki.piece.fleet.CrateLoot.OUT, com.hexhaki.piece.fleet.CrateLoot.UP},
                        {com.hexhaki.piece.fleet.CrateLoot.OUT + com.hexhaki.piece.fleet.CrateLoot.OUT_MORE,
                            com.hexhaki.piece.fleet.CrateLoot.UP + com.hexhaki.piece.fleet.CrateLoot.UP_MORE},
                        {com.hexhaki.piece.fleet.CrateLoot.OUT, com.hexhaki.piece.fleet.CrateLoot.UP + com.hexhaki.piece.fleet.CrateLoot.UP_MORE}}) {
                        // her frame (yaw 0) turns her local x and z about: the throw as the game makes it, through her frame
                        double[] w = new double[3];
                        double[] wv = new double[3];
                        hull[0].frame().toWorld(at[0], at[1], at[2], w);
                        hull[0].frame().vecToWorld(at[3] * v[0], v[1], 0.0, wv);
                        double x = w[0];
                        double y = w[1];
                        double z = w[2];
                        double vx = wv[0];
                        double vy = wv[1];
                        double vz = wv[2];
                        boolean onHer = false;
                        int ticks = 0;
                        // FloatingCrate's flight in the air: gravity 0.04, the air's drag 0.98; moved through her collision as the game's hook does
                        while (y > -0.5 && ticks++ < 200) {
                            vy -= 0.04;
                            vx *= 0.98;
                            vy *= 0.98;
                            vz *= 0.98;
                            mover.collide(hull, 1, x, y, z, h, com.hexhaki.piece.fleet.CrateLoot.HIGH, vx, vy, vz, false, 0.0);
                            onHer |= mover.landed || mover.hits > 0;
                            x += mover.mx;
                            y += mover.my;
                            z += mover.mz;
                            vx = mover.mx;
                            vy = mover.my;
                            vz = mover.mz;
                        }
                        hull[0].frame().toLocal(x, y, z, w);
                        double side = Math.max(t.halfWidth(w[2], 0.0), t.halfWidth(w[2], w[1] + 0.5));
                        Check.that(!onHer && y <= -0.5 && Math.abs(w[0]) - h > side && Math.signum(w[0]) == at[3],
                            "crates: " + id + "'s chest " + k + " of " + n + " falls clear of her into the sea on its side (at " + w[0] + ", "
                                + w[1] + ", " + w[2] + " after " + ticks + " ticks, her side " + side + ")");
                    }
                }
            }
        }
        // the wiring
        String item = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/ShipCrateItem.java"));
        Check.that(item.contains("public final class ShipCrateItem extends Item {") && !item.contains("BlockItem")
            && !item.contains("m_6192_") && !item.contains("removeFromBlockToItemMap"),
            "crates: the chest item is no block's item: it is never placed, and Minecraft's chest stays the chest block's item");
        Check.that(item.contains("public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {")
            && item.contains("CrateBox box = new CrateBox(contents);\n            held.m_41774_(1);")
            && item.contains("CrateBox.open(opener, box, title);")
            && item.contains("return InteractionResultHolder.m_19092_(held, level.f_46443_);")
            && item.contains("Right-click to open it anywhere."),
            "crates: a right-click opens the chest from the hand, anywhere, spending it (the server)");
        String box = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/CrateBox.java"));
        Check.that(box.contains("public final class CrateBox extends SimpleContainer {")
            && box.contains("public void m_5785_(Player player) {\n        this.spill(player);")
            && box.contains("if (this.spilled) {\n            return;\n        }\n        this.spilled = true;")
            && box.contains("this.m_6836_(i, ItemStack.f_41583_);\n            ItemEntity item = ((Entity) player).m_19983_(stack);")
            && box.contains("item.m_32010_(SETTLE);") && box.contains("if (id.isEmpty()) {\n            box.spill(player);")
            && box.contains("ChestMenu.m_39237_(window, inventory, box)"),
            "crates: an opened chest's menu closing drops what is left at its user's feet, once (and at once if no menu opens)");
        Check.that(com.hexhaki.piece.fleet.CrateBox.SLOTS == 27 && com.hexhaki.piece.fleet.CrateBox.SETTLE == 40,
            "crates: an opened chest is a chest's 27 slots; what falls out lies as a thrown item");
        String floating = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/FloatingCrate.java"));
        Check.that(com.hexhaki.piece.fleet.FloatingCrate.LIFE == 6000, "crates: an unclaimed chest is gone after five minutes");
        Check.that(com.hexhaki.piece.fleet.FloatingCrate.KEPT == 18_000 && floating.contains("return this.whose == null ? LIFE : KEPT;"),
            "crates: one kept for a player waits a quarter of an hour");
        Check.that(floating.contains("if (!level.f_46443_ && ++this.life > this.most()) {") && floating.contains("ParticleTypes.f_123759_")
            && floating.contains("double wet = this.m_204036_(net.minecraft.tags.FluidTags.f_13131_);\n        this.sway(wet > 0.0);")
            && floating.contains("this.sway = ChestArt.sway(this.sway, afloat);"),
            "crates: a chest in the world times out unclaimed, and rocks only afloat");
        Check.that(floating.contains("            return InteractionResult.m_19078_(false);\n        }\n        this.reelTo(player);\n"
            + "        return InteractionResult.m_19078_(false);") && !floating.contains("CrateBox.open(") && !floating.contains("void open("),
            "crates: a click on a chest in the world pulls it in as the spear's line does (a spear still catches it); it never opens there");
        Check.that(floating.contains("if (!this.fetched && taker.m_21205_().m_41619_()) {\n                taker.m_21008_(InteractionHand.MAIN_HAND, chest);\n"
            + "            } else if (!taker.m_150109_().m_36054_(chest)) {") && floating.contains("Deed.CRATE, \"\", 1); // the crate deed"),
            "crates: a chest pulled in comes into the empty hand, otherwise the inventory, claimed as a catch");
        Check.that(floating.contains("this.fetched = true;\n        this.reelTo(taker);") && floating.contains("this.fetched = false;\n        if (held.m_41720_() instanceof CrateSpearItem) {"),
            "crates: one the Krakenling fetches goes into the pack, never into the hand; a player's own click makes it a catch again");
        // the countdown over it: minutes and seconds, rounded up, every second from 5:00 to 0:00 as the server sends it
        Check.that(com.hexhaki.piece.fleet.ChestArt.countdown(6000).equals("5:00")
            && com.hexhaki.piece.fleet.ChestArt.countdown(5980).equals("4:59")
            && com.hexhaki.piece.fleet.ChestArt.countdown(5981).equals("5:00")
            && com.hexhaki.piece.fleet.ChestArt.countdown(1200).equals("1:00")
            && com.hexhaki.piece.fleet.ChestArt.countdown(200).equals("0:10")
            && com.hexhaki.piece.fleet.ChestArt.countdown(1).equals("0:01")
            && com.hexhaki.piece.fleet.ChestArt.countdown(0).equals("0:00")
            && com.hexhaki.piece.fleet.ChestArt.countdown(-40).equals("0:00"), "crates: the countdown reads m:ss, rounded up");
        Check.that(com.hexhaki.piece.fleet.ChestArt.countdownColour(6000).equals("\u00a7f")
            && com.hexhaki.piece.fleet.ChestArt.countdownColour(1201).equals("\u00a7f")
            && com.hexhaki.piece.fleet.ChestArt.countdownColour(1200).equals("\u00a7e")
            && com.hexhaki.piece.fleet.ChestArt.countdownColour(201).equals("\u00a7e")
            && com.hexhaki.piece.fleet.ChestArt.countdownColour(200).equals("\u00a7c")
            && com.hexhaki.piece.fleet.ChestArt.countdownColour(0).equals("\u00a7c"),
            "crates: the countdown is white, yellow in its last minute, red in its last ten seconds");
        java.util.List<String> shown = new java.util.ArrayList<>();
        for (int life = 0; life <= com.hexhaki.piece.fleet.FloatingCrate.LIFE; life++) {
            int left = com.hexhaki.piece.fleet.FloatingCrate.LIFE - life;
            if (left % 20 == 0) {
                shown.add(com.hexhaki.piece.fleet.ChestArt.countdown(left));
            }
        }
        Check.that(shown.size() == 301 && shown.get(0).equals("5:00") && shown.get(1).equals("4:59") && shown.get(300).equals("0:00")
            && new java.util.HashSet<>(shown).size() == 301, "crates: the countdown shows every second from 5:00 to 0:00 once");
        Check.that(floating.contains("if (!level.f_46443_ && (this.most() - this.life) % 20 == 0) {\n            this.f_19804_.m_135381_(LEFT, this.most() - this.life);")
            && floating.contains("this.f_19804_.m_135372_(LEFT, LIFE);")
            && floating.contains("this.f_19804_.m_135381_(LEFT, Math.max(0, this.most() - this.life));"),
            "crates: the server sends the time left each whole second, from the start and after a load");
        String render = java.nio.file.Files.readString(
            java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/CrateRenderer.java"));
        Check.that(render.contains("double afloat = crate.swayO + (crate.sway - crate.swayO) * partial;")
            && render.contains("rock(t, crate.m_19879_(), crate.reeling(), afloat)"), "crates: drawn rocking only as much as it is afloat");
        Check.that(render.contains("if (!crate.reeling()) {\n            int left = crate.left();\n")
            && render.contains("String whose = crate.keeper().isEmpty() ? \"\" : ")
            && render.contains("this.m_7649_(crate, Component.m_237113_(whose + ChestArt.countdownColour(left) + ChestArt.countdown(left)), pose, buffers, light);"),
            "crates: the countdown floats over it as Minecraft's name tags do, after the name of the one it is kept for, none while it is pulled in");
        String fleetClient = java.nio.file.Files.readString(
            java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/FleetClient.java"));
        String furniture = java.nio.file.Files.readString(
            java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/fleet/FurnitureAim.java"));
        Check.that(fleetClient.contains("net.minecraft.world.InteractionHand chest = event.isUseItem() ? chestHand(p) : null;")
            && fleetClient.contains("mc.f_91072_.m_233721_(p, chest);")
            && furniture.contains("if (action < 0 && FleetClient.chestHand(p) != null) {\n            return false;"),
            "crates: a chest in hand opens aboard, though her hull or her furniture is what is looked at");
        String ship = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/FleetShip.java"));
        Check.that(ship.contains("if (this.natural && this.sinkTicks == CRATES_AT) {\n            this.provisions(level);")
            && ship.contains("if (!this.natural) {\n                    this.salvage(level);"),
            "crates: only a sunk ship of the sea's own throws her chests; a player's own leaves her salvage chest");
        String salvage = ship.substring(ship.indexOf("private void salvage(ServerLevel level) {"));
        salvage = salvage.substring(0, salvage.indexOf("\n    }\n"));
        Check.that(salvage.contains("FloatingCrate.throwUp(") && !salvage.contains("m_7731_") && !salvage.contains("\"chest\""),
            "crates: a player's own sunk ship's salvage rises in a floating chest on the same five-minute countdown, never a chest block");
        String crate = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/FloatingCrate.java"));
        String hook = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/CrateHook.java"));
        Check.that(crate.contains("crate.m_20225_(true)") && hook.contains("public boolean m_142391_() {\n        return false;")
            && hook.contains("this.bite(near); // its bite is the moment's one sound"),
            "crates: the chests splash quietly, a spear on its line is never saved, its bite never stacks on its splash");
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        String sounds = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/sounds.json"));
        for (String key : new String[] {"item.hexhaki.fleet_crate\"", "item.hexhaki.fleet_crate_spear\"", "entity.hexhaki.fleet_crate\"",
            "entity.hexhaki.fleet_crate_hook\""}) {
            Check.that(lang.contains("\"" + key), "crates: named (" + key + ")");
        }
        for (String sound : new String[] {com.hexhaki.piece.fleet.FleetSounds.SPEAR_THROW, com.hexhaki.piece.fleet.FleetSounds.SPEAR_SPLASH,
            com.hexhaki.piece.fleet.FleetSounds.SPEAR_BITE, com.hexhaki.piece.fleet.FleetSounds.SPEAR_REEL,
            com.hexhaki.piece.fleet.FleetSounds.CRATE_CATCH}) {
            Check.that(sounds.contains("\"" + sound + "\": {") && lang.contains("\"subtitles.hexhaki." + sound + "\""),
                "crates: " + sound + " in sounds.json with its subtitle");
        }
        Check.that(FleetTests.class.getResource("/data/hexhaki/recipes/fleet_crate_spear.json") != null
            || java.nio.file.Files.exists(java.nio.file.Path.of("src/main/resources/data/hexhaki/recipes/fleet_crate_spear.json")),
            "crates: the crate spear has its recipe");
    }

    /**
     * A chest is coloured by its rank, a legendary's gold, a mythical's diamond; the bigger the ship, the finer her chests; each rank drawn in its own colour, whole and in its block, the gold and the
     * diamond glinting; the spear's mesh whole along it.
     */
    static void chestRanks() throws Exception {
        // the ranks seen by the ship: a starter's common for the most part, a flagship's every rank, a mythical chest never a starter's
        for (int tier = 1; tier <= 3; tier++) {
            java.util.Random rand = new java.util.Random(tier * 977L);
            int[] seen = new int[5];
            int n = 20_000;
            for (int i = 0; i < n; i++) {
                seen[com.hexhaki.piece.fleet.CrateLoot.rank(tier, com.hexhaki.piece.world.Seas.Sea.EAST_BLUE, rand::nextInt)]++;
            }
            for (int k = 0; k < 5; k++) {
                Check.near(seen[k] / (double) n, com.hexhaki.piece.fleet.CrateLoot.SHIP[tier - 1][k] / 1000.0, 0.012,
                    "chest ranks: tier " + tier + "'s rank " + k + " as often as its weight");
            }
            Check.that(tier > 1 || seen[0] > n / 2 && seen[4] == 0, "chest ranks: a starter's chests common for the most part, never mythical");
            Check.that(tier < 3 || seen[4] > 0 && seen[4] < seen[3] && seen[3] < seen[2], "chest ranks: a flagship's of every rank, the finest the fewest");
        }
        // the meshes
        double[][] body = new double[5][3];
        for (int rank = 0; rank < 5; rank++) {
            final int k = rank;
            java.util.List<double[]> quads = new java.util.ArrayList<>();
            java.util.List<int[]> cols = new java.util.ArrayList<>();
            com.hexhaki.piece.fleet.ChestArt.chest((xyz, argb) -> {
                quads.add(xyz.clone());
                cols.add(argb.clone());
            }, k, com.hexhaki.piece.fleet.ChestArt.still(), 0.5, com.hexhaki.piece.fleet.ChestArt.HALF, 0.5, 1.0, 17.0);
            Check.that(quads.size() > 40 && quads.size() < 3000, "chest ranks: rank " + k + "'s chest is whole (" + quads.size() + " quads)");
            for (int q = 0; q < quads.size(); q++) {
                for (int v = 0; v < 4; v++) {
                    double x = quads.get(q)[v * 3];
                    double y = quads.get(q)[v * 3 + 1];
                    double z = quads.get(q)[v * 3 + 2];
                    Check.that(Double.isFinite(x + y + z) && x > -0.01 && x < 1.01 && y > -0.03 && y < 0.95 && z > -0.1 && z < 1.01,
                        "chest ranks: rank " + k + "'s chest stays in its block (" + x + ", " + y + ", " + z + ")");
                    Check.that((cols.get(q)[v] >>> 24) == 255, "chest ranks: rank " + k + "'s chest is opaque");
                }
            }
            // its body's colour: the mean of its quads' (the first are its body's planks)
            for (int q = 0; q < 12; q++) {
                int col = cols.get(q)[0];
                body[k][0] += ((col >> 16) & 255) / 12.0;
                body[k][1] += ((col >> 8) & 255) / 12.0;
                body[k][2] += (col & 255) / 12.0;
            }
            // the gold and the diamond glint (their colours change as it passes), the others never
            java.util.List<Integer> early = new java.util.ArrayList<>();
            java.util.List<Integer> later = new java.util.ArrayList<>();
            com.hexhaki.piece.fleet.ChestArt.chest((xyz, argb) -> early.add(argb[0]), k, com.hexhaki.piece.fleet.ChestArt.still(), 0, 0, 0,
                1.0, 0.0);
            com.hexhaki.piece.fleet.ChestArt.chest((xyz, argb) -> later.add(argb[0]), k, com.hexhaki.piece.fleet.ChestArt.still(), 0, 0, 0,
                1.0, 31.0);
            boolean glints = !early.equals(later);
            Check.that(glints == (k >= com.hexhaki.piece.fleet.ChestArt.LEGENDARY), "chest ranks: rank " + k
                + (k >= com.hexhaki.piece.fleet.ChestArt.LEGENDARY ? " glints" : " never glints"));
        }
        for (int a = 0; a < 5; a++) {
            for (int b = a + 1; b < 5; b++) {
                double d = Math.abs(body[a][0] - body[b][0]) + Math.abs(body[a][1] - body[b][1]) + Math.abs(body[a][2] - body[b][2]);
                Check.that(d > 60.0, "chest ranks: ranks " + a + " and " + b + " are told apart by their colour at a glance (" + d + ")");
            }
        }
        // the gold one is golden (red over green over blue) and the diamond one is the sea's cyan
        Check.that(body[3][0] > body[3][1] && body[3][1] > body[3][2] * 1.6, "chest ranks: the legendary chest is gold");
        Check.that(body[4][2] > body[4][0] && body[4][1] > body[4][0] * 1.3, "chest ranks: the mythical chest is diamond");
        // the item's latch to the south, as Minecraft's chest item's
        double[] turned = com.hexhaki.piece.fleet.ChestArt.rotation(180.0, 0.0, 0.0);
        Check.near(turned[8], -1.0, 1e-9, "chest ranks: the item's turn sends its latch (north) south");
        double[] still = com.hexhaki.piece.fleet.ChestArt.rotation(0.0, 0.0, 0.0);
        for (int i = 0; i < 9; i++) {
            Check.near(still[i], i % 4 == 0 ? 1.0 : 0.0, 1e-12, "chest ranks: no turn leaves it as it is");
        }
        // the spear: its point foremost, its quads along it, its line tied where its lashing is
        for (double yaw : new double[] {0.0, 73.0, -140.0}) {
            for (double pitch : new double[] {-60.0, 0.0, 35.0}) {
                double[] f = com.hexhaki.piece.fleet.SpearArt.forward(yaw, pitch);
                double[] most = {-1e9};
                double[] least = {1e9};
                int[] count = {0};
                com.hexhaki.piece.fleet.SpearArt.spear((xyz, argb) -> {
                    count[0]++;
                    for (int v = 0; v < 4; v++) {
                        double along = xyz[v * 3] * f[0] + xyz[v * 3 + 1] * f[1] + xyz[v * 3 + 2] * f[2];
                        most[0] = Math.max(most[0], along);
                        least[0] = Math.min(least[0], along);
                    }
                }, yaw, pitch, 1.0, 1.0);
                Check.near(most[0], 0.0, 1e-9, "chest ranks: the spear's point is foremost (" + yaw + ", " + pitch + ")");
                Check.near(least[0], -com.hexhaki.piece.fleet.SpearArt.LENGTH, 1e-9, "chest ranks: the spear is its length long");
                Check.that(count[0] > 100, "chest ranks: the spear is whole");
                double[] tie = com.hexhaki.piece.fleet.SpearArt.tie(yaw, pitch);
                Check.near(tie[0] * f[0] + tie[1] * f[1] + tie[2] * f[2], -com.hexhaki.piece.fleet.SpearArt.TIED, 1e-9,
                    "chest ranks: its line is tied at its lashing");
            }
        }
        // the wiring
        String item = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/ShipCrateItem.java"));
        Check.that(item.contains("client.fleet.ChestItemRenderer.register(consumer)") && item.contains("public Component m_7626_(ItemStack stack)")
            && java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/client/RankTooltip.java")).contains("ShipCrateItem"),
            "chest ranks: the chest item is drawn in its rank, named in its colour, its rank's tag beside its name");
        String crate = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/FloatingCrate.java"));
        Check.that(crate.contains("tag.m_128405_(\"fleet_rank\", this.rank());") && crate.contains("ShipCrateItem.stack(this.loot, this.rank())"),
            "chest ranks: a floating chest keeps its rank, saved and in its taker's hands");
        String ship = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/fleet/FleetShip.java"));
        // its rank by the ship, raised to a treasure map's when it holds one, and only then what is in it
        int drawn = ship.indexOf("ranks[k] = CrateLoot.rank(this.type.tier, sea, r::m_188503_);");
        int raised = ship.indexOf("ranks[mapIn] = Math.max(ranks[mapIn], ((com.hexhaki.piece.treasure.TreasureMapItem) map.m_41720_()).rank);");
        int filled = ship.indexOf("FloatingCrate.stacks(CrateLoot.roll(ranks[k], this.type.side, r::m_188503_));");
        Check.that(drawn > 0 && raised > drawn && filled > raised && ship.contains("stacks, ranks[k]);"),
            "chest ranks: a sunk ship's chest filled by its rank, its map's at least");
        String model = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/models/item/fleet_crate.json"));
        Check.that(model.contains("minecraft:item/chest"), "chest ranks: the chest item's model is Minecraft's chest's (its builtin renderer)");
    }

    /** 5.5.2 (ships kept light on the game): her furniture and her lights' glow only up close. */
    static void detail() {
        Check.that(com.hexhaki.piece.fleet.ShipDetail.furniture(0.0) && com.hexhaki.piece.fleet.ShipDetail.lights(0.0),
            "aboard or alongside: everything drawn");
        Check.that(com.hexhaki.piece.fleet.ShipDetail.furniture(40.0) && !com.hexhaki.piece.fleet.ShipDetail.furniture(40.5),
            "her furniture within 40 blocks of her hull");
        Check.that(com.hexhaki.piece.fleet.ShipDetail.lights(56.0) && !com.hexhaki.piece.fleet.ShipDetail.lights(56.5),
            "her lanterns' glow within 56");
        Check.that(com.hexhaki.piece.fleet.ShipDetail.LIGHTS > com.hexhaki.piece.fleet.ShipDetail.FURNITURE,
            "the glow reaches farther than the furniture (it shows on her outside)");
    }

    /** 5.5.4 (the hull collection): each hull shape's line in the menu and what refitting to it takes. */
    static void shellsMenu() {
        ShipType.Shell standard = new ShipType.Shell(ShipType.STANDARD_SHELL, "Standard hull", java.util.List.of(), java.util.Set.of(),
            java.util.List.of(), 1, 1, 1, false);
        ShipType.Shell clipper = new ShipType.Shell("deep_v", "Copperfin clipper", java.util.List.of(), java.util.Set.of(), java.util.List.of(),
            1.10, 0.95, 1.0, false);
        ShipType.Shell ice = new ShipType.Shell("icebreaker", "Armored icebreaker", java.util.List.of(), java.util.Set.of(), java.util.List.of(),
            0.92, 0.95, 1.25, true);
        Check.that(com.hexhaki.piece.fleet.Shipwright.traits(standard).startsWith("As built"), "the standard: as built");
        Check.that(com.hexhaki.piece.fleet.Shipwright.traits(clipper).equals("+10% speed, -5% turning"), "a clipper: " + com.hexhaki.piece.fleet.Shipwright.traits(clipper));
        Check.that(com.hexhaki.piece.fleet.Shipwright.traits(ice).equals("-8% speed, -5% turning, +25% hull, breaks ice"), "an icebreaker: " + com.hexhaki.piece.fleet.Shipwright.traits(ice));
        ShipType big = com.hexhaki.piece.fleet.ShipTypes.get("vermilion_wyrm");
        ShipType small = com.hexhaki.piece.fleet.ShipTypes.get("cinderfin_sloop");
        Check.that(big.tier == 3 && small.tier == 1, "a flagship and a starter");
        java.util.List<com.hexhaki.piece.fleet.Shipwright.Part> iceBig = com.hexhaki.piece.fleet.Shipwright.shell(big, ice);
        Check.that(iceBig.stream().anyMatch(p -> p.material().equals(com.hexhaki.piece.fleet.Shipwright.IRON_BLOCK) && p.count() == 6), "an icebreaker's armour: blocks of iron");
        Check.that(com.hexhaki.piece.fleet.Shipwright.shell(small, standard).size() == 1 && com.hexhaki.piece.fleet.Shipwright.shell(small, standard).get(0).material().equals(com.hexhaki.piece.fleet.Shipwright.PLANKS),
            "back to her standard hull: planks alone");
        int planksSmall = com.hexhaki.piece.fleet.Shipwright.shell(small, clipper).get(0).count();
        int planksBig = com.hexhaki.piece.fleet.Shipwright.shell(big, clipper).get(0).count();
        Check.that(planksBig > planksSmall, "a bigger hull takes more to refit");
        // 1.8.9: the menu's Ships tab: the other ships of her size (Shipwright.DESIGN's order); its Hull part: her hull's shapes (SHELL's)
        for (String id : ShipTypes.IDS) {
            ShipType t = ShipTypes.get(id);
            ShipyardView.State s = new ShipyardView.State();
            ShipyardView.fillShips(s, t, m -> 64);
            ShipyardView.fillShapes(s, t, ShipType.STANDARD_SHELL, m -> 64);
            java.util.List<String> designs = com.hexhaki.piece.fleet.Shipyard.designs(t);
            Check.that(s.ships.stream().map(ShipyardView.Shape::id).toList().equals(designs) && s.ships.stream().allMatch(d -> d.design() && !d.worn()),
                id + ": the ships of her size, in the order the shipwright's word means: " + s.ships);
            Check.that(s.shapes.size() == (t.shells.size() > 1 ? t.shells.size() : 0), id + ": " + s.shapes.size() + " shapes to choose from");
            for (int i = 0; i < s.shapes.size(); i++) {
                Check.that(!s.shapes.get(i).design() && s.shapes.get(i).id().equals(t.shells.get(i).id()), id + ": the menu's " + i
                    + "th shape is the one the shipwright's word means");
                Check.that(s.shapes.get(i).worn() == (i == 0), id + ": the one she wears marked");
            }
            // one tried on her: only while its own tab is open
            s.shipTrial = 0;
            s.shapeTrial = s.shapes.isEmpty() ? -1 : 1;
            s.tab = ShipyardView.SHIPS;
            Check.that(ShipyardView.tried(s) == s.ships.get(0), id + ": shown as the ship picked");
            s.tab = ShipyardView.STYLE;
            s.style = ShipyardView.SHAPE;
            Check.that(ShipyardView.tried(s) == (s.shapes.isEmpty() ? null : s.shapes.get(1)), id + ": in the shape picked");
            s.tab = ShipyardView.SHIP;
            Check.that(ShipyardView.tried(s) == null, id + ": as herself elsewhere");
        }
    }
}
