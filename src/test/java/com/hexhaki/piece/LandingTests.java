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

import com.hexhaki.piece.fleet.DeckMover;
import com.hexhaki.piece.fleet.Rail;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.SeaShips;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.landing.Berth;
import com.hexhaki.piece.landing.Column;
import com.hexhaki.piece.landing.Gangway;
import com.hexhaki.piece.landing.GangwayArt;
import com.hexhaki.piece.landing.LandingRules;
import com.hexhaki.piece.server.LandingServer;
import com.hexhaki.piece.wanted.WantedRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * The Navy comes ashore (landing/, server/LandingServer): the hotter the likelier and the more of them; a berth on any coast lies in deep
 * enough water from end to end, its run in is clear, its foot dry; a gangway from every hull of theirs goes over her rail where nothing
 * stands in the way, can be walked up and down by anybody, and nobody walks through it or falls off her rail beside it; a squad keeps its
 * two files round every corner, in one step.
 */
public final class LandingTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final String[] HULLS = {"tern_patrol_cutter", "marine_patrol_brig", "g8_breakwater"};

    private LandingTests() {
    }

    public static void main(String[] args) throws Exception {
        rules();
        berths();
        gangways();
        walked();
        below();
        railed();
        column();
        wired();
        Check.done("LandingTests");
    }

    static void rules() {
        Check.that(LandingRules.chance(0) == 0.0 && LandingRules.chance(LandingRules.LEAST - 1) == 0.0, "no ship for a blow or two");
        for (int h = LandingRules.LEAST + 1; h <= WantedRules.MOST; h++) {
            Check.that(LandingRules.chance(h) > LandingRules.chance(h - 1) || h == LandingRules.LEAST, "the hotter the likelier: " + h);
            Check.that(LandingRules.again(h) <= LandingRules.again(h - 1), "the hotter the sooner again: " + h);
        }
        // at the most of it a ship is on her way within a minute or so; at two parts in five, within about three
        double hot = LandingRules.TRY_EVERY / 20.0 / LandingRules.chance(WantedRules.MOST);
        double warm = LandingRules.TRY_EVERY / 20.0 / LandingRules.chance(200);
        Check.that(hot < 60.0 && warm > 60.0 && warm < 240.0, "how soon (seconds): " + hot + ", " + warm);
        for (int level = 1; level <= WantedRules.LEVELS; level++) {
            int party = LandingRules.party(level);
            Check.that(party >= LandingRules.party(level - 1) && LandingRules.tier(level) >= LandingRules.tier(level - 1 < 1 ? 1 : level - 1)
                && party <= 8 && party + LandingRules.hands(LandingRules.tier(level)) <= 12, "more of them, on a bigger ship, never a crowd: " + level);
            for (int i = 0; i < party; i++) {
                Check.that(i % LandingRules.SQUAD == 0 || LandingRules.rank(level, i) == 0, "one officer a squad, in front");
            }
        }
        Check.that(LandingRules.rank(5, 0) == 2 && LandingRules.rank(1, 0) == 0, "a captain leads the biggest");
        Check.that(LandingRules.shown(LandingRules.Phase.LOOKING) == LandingRules.NONE && LandingRules.shown(LandingRules.Phase.COMING) == LandingRules.SIGHTED
            && LandingRules.shown(LandingRules.Phase.ASHORE) == LandingRules.ASHORE && LandingRules.shown(LandingRules.Phase.LEAVING) == LandingRules.NONE,
            "what the gauge says of her");
    }

    /** A made-up coast: land where {@code f} is positive, its height by it; the sea at 63, deeper the further out. */
    private interface Coast {
        double at(double x, double z);
    }

    private static Berth.Shore shore(Coast coast) {
        return new Berth.Shore() {
            @Override
            public int depth(int x, int z) {
                double f = coast.at(x + 0.5, z + 0.5);
                return f >= 0 ? 0 : (int) Math.min(24, Math.floor(-f * 0.55));
            }

            @Override
            public int ground(int x, int z) {
                double f = coast.at(x + 0.5, z + 0.5);
                int deep = this.depth(x, z);
                return f >= 0 ? 63 + (int) Math.min(12, f * 0.2) : deep <= 1 ? 63 - deep : Integer.MIN_VALUE;
            }

            @Override
            public int sea() {
                return 63;
            }
        };
    }

    static void berths() {
        Coast round = (x, z) -> 120.0 - Math.hypot(x, z);
        Coast ragged = (x, z) -> {
            double a = Math.atan2(z, x);
            return 110.0 + 12.0 * Math.sin(3 * a) + 6.0 * Math.sin(7 * a + 1.0) - Math.hypot(x, z);
        };
        Coast straight = (x, z) -> x * 0.8 + z * 0.6;
        Coast[] coasts = {round, ragged, straight};
        double[][] stands = {{80, 20}, {-70, 40}, {15, 10}};
        for (String id : HULLS) {
            ShipType t = fitted(id);
            Berth.Hull hull = new Berth.Hull(Math.max(-t.minZ, t.maxZ), Math.max(-t.minX, t.maxX), (int) Math.ceil(-t.minY) + 1, t.deckY + 0.6);
            for (int c = 0; c < coasts.length; c++) {
                Berth.Shore shore = shore(coasts[c]);
                Berth search = new Berth(shore, hull, stands[c][0], stands[c][1], 0.3);
                int looks = 0;
                while (!search.step()) {
                    Check.that(++looks < 40, "the search ends");
                }
                List<Berth.Place> found = search.found(p -> p.run());
                Check.that(!found.isEmpty(), id + ": a berth on coast " + c);
                for (Berth.Place p : found) {
                    Frame f = new Frame();
                    f.set(p.x(), 63.0, p.z(), p.yaw());
                    double[] w = new double[3];
                    for (double z = -hull.half(); z <= hull.half(); z += 1.0) {
                        double half = Math.max(0.0, t.halfWidth(z, t.deckY));
                        for (double x = -half; x <= half; x += 1.0) {
                            f.toWorld(x, 0, z, w);
                            Check.that(shore.depth((int) Math.floor(w[0]), (int) Math.floor(w[2])) >= -t.minY, id + ": afloat all along in her berth");
                        }
                    }
                    for (double d = 0; d <= p.run(); d += 2.0) {
                        double x = p.x() + Math.sin(p.yaw()) * d;
                        double z = p.z() - Math.cos(p.yaw()) * d;
                        Check.that(shore.depth((int) Math.floor(x), (int) Math.floor(z)) >= -t.minY, id + ": deep water on her way in");
                    }
                    Check.near(p.fromX(), p.x() + Math.sin(p.yaw()) * p.run(), 1e-6, "she starts at her run's end");
                    Check.that(p.run() >= 36.0 && Math.hypot(p.fromX() - stands[c][0], p.fromZ() - stands[c][1]) <= 124.5, "far enough, near enough");
                    Check.that(shore.ground((int) Math.floor(p.footX()), (int) Math.floor(p.footZ())) != Integer.MIN_VALUE, "its foot on the ground");
                    f.toLocal(p.footX(), p.footY(), p.footZ(), w);
                    Check.that(w[0] * p.side() > 0 && Math.abs(w[0]) - t.halfWidth(0, t.deckY) <= Gangway.SPAN, "the shore on that side of her, within a gangway");
                }
            }
        }
        // far inland, or no water about: none, and the search ends all the same
        Berth none = new Berth(shore((x, z) -> 50.0), new Berth.Hull(11, 4, 3, 2.8), 0, 0, 0.0);
        while (!none.step()) {
            Check.that(true, "looking");
        }
        Check.that(none.found(p -> 1.0).isEmpty(), "no berth on dry land");
    }

    private static ShipType fitted(String id) {
        ShipType bare = ShipTypes.get(id);
        return ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
    }

    /** Each hull's gangways, by hand as the server lays them: its head on her rail at {@code z}, its foot {@code out} blocks off, {@code foot} over the water. */
    private static Gangway lay(ShipType t, int side, double z, double out, double foot) throws Exception {
        java.lang.reflect.Method rail = LandingServer.class.getDeclaredMethod("rail", ShipType.class, int.class, double.class);
        rail.setAccessible(true);
        double head = (Double) rail.invoke(null, t, side, z);
        if (Double.isNaN(head)) {
            return null;
        }
        double x = side * t.halfWidth(z, t.deckY);
        return new Gangway(side, x, head, z, x + side * out, foot, z, t.deckY);
    }

    static void gangways() throws Exception {
        for (String id : HULLS) {
            ShipType t = fitted(id);
            for (int side = -1; side <= 1; side += 2) {
                int places = 0;
                for (double z = -7.0; z <= 7.0; z += 0.5) {
                    Gangway g = lay(t, side, z, 9.0, 0.5);
                    if (g == null) {
                        continue;
                    }
                    places++;
                    Check.that(g.headY >= t.deckY && g.headY <= t.deckY + 1.6 && g.steps() <= 4, id + ": a rail one steps over");
                    Check.near(g.angle(1.0), g.slope(), 1e-9, "down, it lies as steep as it is");
                    Check.that(g.angle(0.0) < -1.3, "up, it stands");
                    List<double[]> way = g.way();
                    double[] a = new double[5];
                    double last = 0;
                    for (double s = 0; s <= Gangway.length(way); s += 0.1) {
                        double wasX = a[0];
                        double wasY = a[1];
                        Gangway.at(way, s, a);
                        Check.that(s == 0 || Math.hypot(a[0] - wasX, a[1] - wasY) < 0.11, "no leap on the way over it");
                        Check.that(a[3] * side > 0.99, "ashore all the way");
                        last = a[0];
                    }
                    Check.that(last * side > g.footX * side, "and off its foot");
                    Gangway back = Gangway.unpack(g.pack());
                    Check.that(back.side == g.side && back.footY == g.footY && back.deckY == g.deckY, "packed and unpacked");
                    for (double down : new double[] {0.0, 0.4, 1.0}) {
                        List<GangwayArt.Face> faces = GangwayArt.faces(g, down);
                        Check.that(faces.size() < 1600, "faces: " + faces.size());
                        double low = 1e9;
                        double far = 0;
                        for (GangwayArt.Face f : faces) {
                            Check.near(Math.sqrt(f.nx() * f.nx() + f.ny() * f.ny() + f.nz() * f.nz()), 1.0, 1e-4, "a face's normal");
                            for (float[] p : f.corners()) {
                                low = Math.min(low, p[1]);
                                far = Math.max(far, p[0] * side);
                            }
                        }
                        Check.that(down < 1.0 || Math.abs(far - g.footX * side) < 0.5 && low > g.footY - 0.4, "its foot where it should be: " + far + ", " + low);
                    }
                }
                Check.that(places >= 4, id + ": room for a gangway on side " + side + " (" + places + ")");
            }
        }
        Check.that(Gangway.down(0) == 0.0 && Gangway.down(Gangway.LOWERS) == 1.0 && Gangway.down(20) > 0.2 && Gangway.down(20) < 0.6, "it swings down");
        Check.that(Gangway.APART * Gangway.PACE > 1.6, "one behind the other, never on each other's heels");
        Check.that(Gangway.steep(9.0, 9.0) && !Gangway.steep(3.0, 9.0), "never a ladder");
    }

    /** A body (a player's box) walked over it by the game's own rules: up it and down it, over her rail and on to her deck. */
    static void walked() throws Exception {
        java.lang.reflect.Method planked = ShipType.class.getDeclaredMethod("planked", ShipType.class, Gangway.class);
        planked.setAccessible(true);
        for (String id : HULLS) {
            ShipType t = fitted(id);
            for (int side = -1; side <= 1; side += 2) {
                Gangway g = null;
                for (double z = 0.0; z <= 7.0 && g == null; z += 0.5) {
                    g = lay(t, side, z, 9.0, 0.6);
                    g = g == null ? lay(t, side, -z, 9.0, 0.6) : g;
                }
                ShipType with = (ShipType) planked.invoke(null, t, g);
                Frame f = new Frame();
                f.set(0, 64, 0, 0.7);
                DeckMover.Hull[] hulls = {new DeckMover.Hull(with, f, 5)};
                for (int way = -1; way <= 1; way += 2) {
                    // way 1: from her deck ashore; -1: from the shore aboard (the ground is a floor at the foot's height)
                    double[] l = way > 0 ? new double[] {g.hingeX() - side * (g.inboard() + 0.9), t.deckY, g.headZ} : new double[] {g.footX + side * 1.2, g.footY, g.headZ};
                    double[] w = new double[3];
                    f.toWorld(l[0], l[1], l[2], w);
                    double[] d = new double[3];
                    f.vecToWorld(side * way * 0.16, 0, 0, d);
                    DeckMover mover = new DeckMover();
                    boolean ground = true;
                    double highest = -1e9;
                    double[] here = new double[3];
                    for (int tick = 0; tick < 160; tick++) {
                        mover.collide(hulls, 1, w[0], w[1], w[2], 0.3, 1.8, d[0], -0.0784, d[2], ground, 0.6);
                        w[0] += mover.mx;
                        w[1] += mover.my;
                        w[2] += mover.mz;
                        ground = mover.landed;
                        f.toLocal(w[0], w[1], w[2], here);
                        if (here[0] * side > g.footX * side - 0.3 && here[1] < g.footY) {
                            here[1] = g.footY; // ashore: the ground itself
                            f.toWorld(here[0], here[1], here[2], w);
                            ground = true;
                        }
                        highest = Math.max(highest, here[1]);
                        Check.that(here[1] > g.footY - 0.35, id + ": nobody falls through it (" + here[1] + " at " + here[0] + ")");
                    }
                    double end = here[0] * side;
                    Check.that(way > 0 ? end > g.footX * side + 0.2 : end < (g.hingeX() * side - g.inboard()) + 0.4, id + ", side " + side + ", way " + way + ": walked over it (" + end + ")");
                    Check.that(highest >= g.top() - 1e-3 && highest < g.top() + 0.1, id + ": over her rail (" + highest + ")");
                }
                // beside it her rail holds as ever
                DeckMover mover = new DeckMover();
                double z = g.headZ + (g.headZ > 0 ? -1 : 1) * (Gangway.WIDTH * 0.5 + 1.2);
                double[] w = new double[3];
                double[] here = new double[3];
                f.toWorld(side * (t.halfWidth(z, t.deckY) - 1.5), t.deckY, z, w);
                double[] d = new double[3];
                f.vecToWorld(side * 0.16, 0, 0, d);
                for (int tick = 0; tick < 40; tick++) {
                    mover.collide(hulls, 1, w[0], w[1], w[2], 0.3, 1.8, d[0], -0.0784, d[2], true, 0.6);
                    w[0] += mover.mx;
                    w[1] += mover.my;
                    w[2] += mover.mz;
                }
                f.toLocal(w[0], w[1], w[2], here);
                Check.that(here[0] * side < t.halfWidth(z, t.deckY) + 0.1 && here[1] > t.deckY - 0.1, id + ": her rail beside it holds (" + here[0] + ")");
            }
        }
    }

    static void column() {
        Column c = new Column();
        double x = 0;
        double z = 0;
        double yaw = 0;
        double[][] was = new double[14][];
        double[] at = new double[5];
        for (int tick = 0; tick < 900; tick++) {
            yaw += 0.02 * Math.sin(tick * 0.013); // a winding street
            x += -Math.sin(yaw) * Column.PACE;
            z += Math.cos(yaw) * Column.PACE;
            c.led(x, 64, z);
            for (int i = 0; i < 14; i++) {
                c.place(i, x, 64, z, at);
                if (tick > 220) {
                    Check.that(was[i] == null || Math.hypot(at[0] - was[i][0], at[2] - was[i][2]) < 0.34, "a place goes on as the leader does: " + i);
                    Check.that(Math.abs(Math.hypot(at[0] - x, at[2] - z) - Column.behind(i)) < 1.6, "so far behind him");
                }
                was[i] = at.clone();
            }
            if (tick > 220) {
                for (int i = 0; i < 14; i++) {
                    for (int j = 0; j < i; j++) {
                        Check.that(Math.hypot(was[i][0] - was[j][0], was[i][2] - was[j][2]) > 0.8, "nobody inside anybody");
                    }
                }
            }
        }
        // straight on: the left file on his left, the right on his right
        Column straight = new Column();
        for (int i = 0; i < 40; i++) {
            straight.led(0, 64, i * 0.5);
        }
        straight.place(0, 0, 64, 19.5, at);
        double leftX = at[0];
        straight.place(1, 0, 64, 19.5, at);
        Check.that(leftX > 0.5 && at[0] < -0.5 && at[4] > 0.99, "facing south his left is east: " + leftX + ", " + at[0]);
        Check.that(Column.pace(0) == 1.0 && Column.pace(1) > 1.2 && Column.pace(-3) == 0.0 && Column.pace(9) <= 2.0, "faster when behind, slower when ahead");
        // one step for all, and no leap in it
        float last = Column.stride(1000);
        for (double t = 1000; t < 6000; t += 0.25) {
            float now = Column.stride(t);
            double off = Math.abs(Math.cos(now * 0.6662F) - Math.cos(last * 0.6662F));
            Check.that(off < 0.12, "the step goes on: " + off + " at " + t);
            last = now;
        }
        Check.near(Column.stride(20) - Column.stride(19), Column.PACE * 4.0, 1e-3, "as the game counts a walk");
    }

    /** Every hull's Marines come up out of her hold: the walk begins out of sight, goes over her own floors and stairs, and ends ashore. */
    static void below() throws Exception {
        java.lang.reflect.Method made = LandingServer.class.getDeclaredMethod("way", DeckNav.class, Gangway.class);
        made.setAccessible(true);
        for (String id : HULLS) {
            ShipType t = fitted(id);
            DeckNav nav = DeckNav.build(t);
            for (int side = -1; side <= 1; side += 2) {
                for (double z = -7.0; z <= 7.0; z += 0.5) {
                    Gangway g = lay(t, side, z, 9.0, 0.5);
                    if (g == null) {
                        continue;
                    }
                    @SuppressWarnings("unchecked")
                    List<double[]> way = (List<double[]>) made.invoke(null, nav, g);
                    Check.that(way != null, id + ": a way up out of her hold to her gangway at " + side + ", " + z);
                    double[] from = way.get(0);
                    Check.that(from[1] <= t.deckY - LandingRules.BELOW, id + ": he is out of sight at first: " + from[1] + " under " + t.deckY);
                    double onDeck = Gangway.length(way) - Gangway.length(g.way());
                    Check.that(onDeck < 40.0, id + ": no tour of the ship: " + onDeck);
                    double[] a = new double[5];
                    double[] was = null;
                    for (double s = 0.0; s <= onDeck; s += 0.15) {
                        Gangway.at(way, s, a);
                        double off = Double.MAX_VALUE;
                        for (int n = 0; n < nav.size(); n++) {
                            if (Math.abs(nav.ny[n] - a[1]) < 0.75) {
                                off = Math.min(off, Math.hypot(nav.nx[n] - a[0], nav.nz[n] - a[2]));
                            }
                        }
                        Check.that(off < 0.5, id + ": over her own floors and stairs all the way: " + off + " at " + a[0] + ", " + a[1] + ", " + a[2]);
                        Check.that(was == null || Math.hypot(Math.hypot(a[0] - was[0], a[2] - was[2]), a[1] - was[1]) < 0.16, id + ": no leap in it");
                        was = a.clone();
                    }
                }
            }
        }
    }

    /** A crew with a foe ashore: a few go to her side, each to a place of his own, and stay there while the foe stands about. */
    static void railed() {
        for (String id : HULLS) {
            ShipType t = fitted(id);
            DeckNav nav = DeckNav.build(t);
            java.util.Random random = new java.util.Random(7);
            int[] from = new int[10];
            for (int i = 0; i < from.length; i++) {
                do {
                    from[i] = random.nextInt(nav.size());
                } while (!nav.firm[from[i]] || Math.abs(nav.ny[from[i]] - t.deckY) > 0.5);
            }
            Rail rail = new Rail();
            int[] at = new int[from.length];
            int went = 0;
            for (int i = 0; i < from.length; i++) {
                at[i] = rail.place(nav, i, from[i], 30.0, 0.0, 2.0, 100);
                went += at[i] >= 0 ? 1 : 0;
            }
            Check.that(went == Rail.MOST, id + ": " + went + " go to her side, the others stay where they are");
            for (int i = 0; i < at.length; i++) {
                for (int j = 0; j < i; j++) {
                    Check.that(at[i] < 0 || at[j] < 0 || Math.hypot(nav.nx[at[i]] - nav.nx[at[j]], nav.nz[at[i]] - nav.nz[at[j]]) >= Rail.APART
                        || Math.abs(nav.ny[at[i]] - nav.ny[at[j]]) >= 1.5, id + ": no two at one spot");
                }
                Check.that(at[i] < 0 || nav.path(from[i], at[i]) != null, id + ": a place he can walk to");
                Check.that(at[i] < 0 || nav.nx[at[i]] > 0.0, id + ": on the foe's side of her");
            }
            // the foe about where they were: everybody keeps his place, however often he asks and wherever he has been pushed
            for (int k = 1; k < 40; k++) {
                for (int i = 0; i < at.length; i++) {
                    int now = rail.place(nav, i, from[(i + k) % from.length], 30.0 + Math.sin(k) * 1.5, 0.0, 2.0 + Math.cos(k) * 1.5, 100 + k * 20);
                    Check.that(now == at[i], id + ": he keeps his place");
                }
            }
            // one of them gone: another takes his place; the foe on her other side: they cross
            int first = 0;
            while (at[first] < 0) {
                first++;
            }
            int taken = 0;
            for (int i = 0; i < at.length; i++) {
                taken += i != first && at[i] >= 0 && rail.place(nav, i, from[i], 30.0, 0.0, 2.0, 900) >= 0 ? 1 : 0;
            }
            Check.that(taken == Rail.MOST - 1, id + ": the others hold theirs");
            int spare = 0;
            while (at[spare] >= 0) {
                spare++;
            }
            Check.that(rail.place(nav, spare, from[spare], 30.0, 0.0, 2.0, 900 + Rail.KEPT - 1) >= 0, id + ": a fallen man's place is taken");
            int other = -1;
            for (int i = 0; i < at.length && other < 0; i++) {
                other = i != first && at[i] >= 0 ? i : -1;
            }
            int across = rail.place(nav, other, at[other], -30.0, 0.0, 2.0, 910);
            Check.that(across >= 0 && nav.nx[across] < 0.0, id + ": to her other side after a foe who has gone round her");
        }
    }

    static void wired() throws Exception {
        String server = Files.readString(SRC.resolve("server/LandingServer.java"));
        String wanted = Files.readString(SRC.resolve("server/WantedServer.java"));
        String fighter = Files.readString(SRC.resolve("npc/SeaFighter.java"));
        Check.that(wanted.contains("LandingServer.consider(level, player, island, here, now)") && !wanted.contains("SeaSpawner.place"),
            "more Marines come by ship: none is put down anywhere");
        Check.that(server.contains("Arrivals.hidden(level, player") && server.contains("Arrivals.unseen(level, x, z, WantedRules.NEAR)"), "on foot only out of everybody's sight");
        Check.that(server.split("Minds.take\\(MindBudget.Cost.PATH, now\\)", -1).length >= 4
            && Files.readString(SRC.resolve("npc/PathPace.java")).contains("Minds.chase(this.waited(now), now)"), "every search for a way asks the budget");
        // a party and a crew come one at a time, the party only once her gangway is down, and nobody of it is there at sea
        Check.that(server.contains("int i = l.called++;") && server.split("rises\\(level, l\\);", -1).length == 2
            && server.indexOf("rises(level, l);") > server.indexOf("private static void files(") && !server.contains("musters(level, l)"),
            "a landing party is never made in one tick, nor before it goes ashore");
        Check.that(server.contains("body.m_146870_();") && server.contains("ship.crewWanted = LandingRules.hands(l.tier);"), "back below they are gone; few sail her");
        String sea = Files.readString(SRC.resolve("server/SeaShipsServer.java"));
        Check.that(sea.contains("s.crewWanted--;") && !sea.contains("i < s.crewWanted") && sea.contains("s.crewAll - s.crewWanted"), "nor a ship's crew");
        String ship = Files.readString(SRC.resolve("fleet/FleetShip.java"));
        Check.that(ship.contains("this.rail.place(nav, mob.m_19879_(), from, g[0], g[1], g[2], now)") && !ship.contains("nav.toward("), "each to a place of his own");
        Check.that(!server.contains("m_5624_("), "nobody is told where the player is");
        Check.that(fighter.indexOf("LandingServer.drives(this, level, now)") < fighter.indexOf("if (this.foe != null && (!this.foe.m_6084_()"), "over the gangway first, whatever else");
        Check.that(fighter.contains("!com.hexhaki.piece.server.LandingServer.marked(this)"), "nobody else calls them away");
        Check.that(Files.readString(SRC.resolve("fleet/FleetShip.java")).contains("drilled.drill() != com.hexhaki.piece.npc.SeaFighter.FREE"), "standing to on deck they stay where they stand");
        Check.that(Files.readString(SRC.resolve("client/fleet/FleetRenderer.java")).contains("GangwayDraw.draw(ship, pose"), "the gangway is seen");
        String command = Files.readString(SRC.resolve("server/PieceCommands.java"));
        Check.that(command.contains("\"heat\"") && command.contains("\"warship\"") && !command.contains("\"wanted\""), "/hp heat, /hp warship");
        Check.that(FleetShip.class.getMethod("walked") != null, "feet meet it");
    }
}
