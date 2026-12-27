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
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.CrashArt;
import com.hexhaki.piece.haki.CrashRules;
import com.hexhaki.piece.haki.StunFall;
import com.hexhaki.piece.matter.Matter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/**
 * Bodies thrown into walls (haki/CrashRules, haki/CrashArt, haki/StunFall.slammed, server/Crashes): a throw goes over steps and through
 * nothing, whatever its speed and its way; what the crash looks like; and that nobody is left lying in the wall.
 */
public final class CrashTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private CrashTests() {
    }

    public static void main(String[] args) throws Exception {
        walls();
        steps();
        everyWay();
        numbers();
        slammed();
        art();
        wired();
        Check.done("CrashTests");
    }

    /** A body 0.6 wide and 1.8 high among whole blocks, moved as the game moves one: up and down first, then along x and z, each up to what it touches. */
    private static final class World implements CrashRules.Body {
        private static final double HALF = 0.3;
        private static final double TALL = 1.8;
        private static final double E = 1.0E-7;
        final Set<Long> blocks = new HashSet<>();
        double x;
        double y;
        double z;
        /** Whether it was ever inside a block. */
        boolean inside;

        private static long key(int bx, int by, int bz) {
            return (bx + 512L) << 40 | (by + 512L) << 20 | bz + 512L;
        }

        World block(int bx, int by, int bz) {
            this.blocks.add(key(bx, by, bz));
            return this;
        }

        World wall(int bx, int fromY, int toY) {
            for (int by = fromY; by <= toY; by++) {
                for (int bz = -40; bz <= 40; bz++) {
                    this.block(bx, by, bz);
                }
            }
            return this;
        }

        boolean free(double px, double py, double pz) {
            for (int bx = (int) Math.floor(px - HALF + E); bx <= (int) Math.floor(px + HALF - E); bx++) {
                for (int by = (int) Math.floor(py + E); by <= (int) Math.floor(py + TALL - E); by++) {
                    for (int bz = (int) Math.floor(pz - HALF + E); bz <= (int) Math.floor(pz + HALF - E); bz++) {
                        if (this.blocks.contains(key(bx, by, bz))) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }

        /** How far of {@code d} it goes along one axis (0 x, 1 y, 2 z): to within a ten thousandth of what it touches. */
        private double go(int axis, double d) {
            double went = 0.0;
            for (double step = d; Math.abs(step) > 1.0E-4; ) {
                double by = Math.signum(step) * Math.min(Math.abs(step), 0.2);
                double t = went + by;
                if (this.free(this.x + (axis == 0 ? t : 0.0), this.y + (axis == 1 ? t : 0.0), this.z + (axis == 2 ? t : 0.0))) {
                    went = t;
                    step = d - went;
                } else {
                    step = by * 0.5;
                    if (Math.abs(by) <= 2.0E-4) {
                        break;
                    }
                    d = went + step;
                }
            }
            return went;
        }

        @Override
        public void move(double dx, double dy, double dz) {
            this.y += this.go(1, dy);
            if (Math.abs(dx) >= Math.abs(dz)) {
                this.x += this.go(0, dx);
                this.z += this.go(2, dz);
            } else {
                this.z += this.go(2, dz);
                this.x += this.go(0, dx);
            }
            this.inside |= !this.free(this.x, this.y, this.z);
        }

        @Override
        public void back(double px, double py, double pz) {
            this.x = px;
            this.y = py;
            this.z = pz;
        }

        @Override
        public double x() {
            return this.x;
        }

        @Override
        public double y() {
            return this.y;
        }

        @Override
        public double z() {
            return this.z;
        }
    }

    /** A wall stops every throw at its face, from a crawl to the fastest a Legend throws. */
    private static void walls() {
        for (double speed : new double[] {0.35, 0.8, 1.2, 1.6, 2.6, ConquerorClashRules.THROW_SPEED, 6.0, 12.0}) {
            World w = new World().wall(7, 0, 4);
            boolean crashed = false;
            for (int t = 0; t < 60 && !crashed; t++) {
                crashed = CrashRules.go(w, 1.0, 0.0, speed).crashed();
            }
            Check.that(crashed && !w.inside, "stopped by the wall at " + speed);
            Check.near(w.x, 6.7, 0.02, "against its face at " + speed);
            Check.near(w.y, 0.0, 1.0E-6, "at the height it flew at");
        }
        World open = new World();
        CrashRules.Went went = CrashRules.go(open, 0.6, 0.8, 3.2);
        Check.that(!went.crashed() && went.climbed() == 0, "nothing in the way: nothing happens");
        Check.near(Math.hypot(open.x, open.z), 3.2, 1.0E-3, "as far as it was to go");
    }

    /** A step a block high it goes over and stays on; two are a wall; a low roof over a step makes a wall of it too. */
    private static void steps() {
        World step = new World().wall(4, 0, 0).wall(5, 0, 0).wall(6, 0, 0);
        CrashRules.Went went = CrashRules.go(step, 1.0, 0.0, 5.4);
        Check.that(!went.crashed() && went.climbed() == 1 && !step.inside, "over a step");
        Check.near(step.x, 5.4, 0.05, "as far as on level ground");
        Check.near(step.y, 1.0, 0.01, "on it, not over it");
        World two = new World().wall(4, 0, 1);
        Check.that(CrashRules.go(two, 1.0, 0.0, 5.4).crashed() && !two.inside, "two blocks are a wall");
        Check.near(two.y, 0.0, 1.0E-6, "never left half way up it");
        World low = new World().wall(4, 0, 0);
        for (int bx = -4; bx < 9; bx++) {
            low.wall(bx, 2, 2);
        }
        Check.that(CrashRules.go(low, 1.0, 0.0, 5.4).crashed() && !low.inside, "no room over it: a wall");
        // a hillside: a block up for every block on, each costing it speed
        World hill = new World();
        for (int k = 0; k < 40; k++) {
            hill.wall(2 + k, 0, k);
        }
        double speed = ConquerorClashRules.THROW_SPEED;
        int ticks = 0;
        while (speed > ConquerorClashRules.PLOUGH_STOP && ticks++ < 100) {
            CrashRules.Went up = CrashRules.go(hill, 1.0, 0.0, speed);
            Check.that(!hill.inside, "never in the hill");
            if (up.crashed()) {
                break;
            }
            speed = speed * ConquerorClashRules.PLOUGH_DRAG - up.climbed() * CrashRules.CLIMB_COST;
        }
        Check.that(hill.y > 3.0 && hill.y < 20.0, "some way up a hill, never over a mountain (" + hill.y + ")");
    }

    /** Every way round, into rooms, corners and pillars, at every speed: never in a block, never past one. */
    private static void everyWay() {
        java.util.Random random = new java.util.Random(7);
        int crashes = 0;
        for (int run = 0; run < 400; run++) {
            World w = new World();
            for (int bx = -9; bx <= 9; bx++) {
                for (int bz = -9; bz <= 9; bz++) {
                    boolean edge = Math.abs(bx) == 9 || Math.abs(bz) == 9;
                    boolean pillar = !edge && Math.hypot(bx, bz) > 2.5 && random.nextInt(16) == 0;
                    for (int by = 0; by <= 5 && (edge || pillar); by++) {
                        w.block(bx, by, bz);
                    }
                }
            }
            w.x = 0.5;
            w.z = 0.5;
            double a = random.nextDouble() * Math.PI * 2.0;
            double speed = 0.4 + random.nextDouble() * 6.0;
            boolean crashed = false;
            for (int t = 0; t < 80 && !crashed; t++) {
                crashed = CrashRules.go(w, Math.cos(a), Math.sin(a), speed).crashed();
            }
            crashes += crashed ? 1 : 0;
            Check.that(!w.inside && Math.abs(w.x - 0.5) < 9.0 && Math.abs(w.z - 0.5) < 9.0, "still in the room, run " + run);
        }
        Check.that(crashes == 400, "every throw in a closed room ends at a wall (" + crashes + ")");
    }

    private static void numbers() {
        Check.that(CrashRules.force(CrashRules.SOFT) == 0.0 && CrashRules.force(CrashRules.HARD) == 1.0 && CrashRules.force(9.0) == 1.0, "from a stop to its hardest");
        double last = -1.0;
        for (double v = 0.4; v <= 3.4; v += 0.1) {
            double f = CrashRules.force(v);
            Check.that(f >= last, "the faster the harder");
            last = f;
            Check.that(CrashRules.shake(f) <= 1.2F && CrashRules.shakeTicks(f) <= 20 && CrashRules.shakeReach(f) <= 36.0 && CrashRules.cloud(f) <= 4.3,
                "felt near it, never for long");
        }
        Check.that(CrashRules.force(ConquerorClashRules.THROW_SPEED) == 1.0, "a loser thrown into a wall beside them hits it as hard as anybody can");
        Check.that(CrashRules.force(ConquerorClashRules.DRAW_SPEED) > 0.3, "neither does a draw go unfelt");
    }

    /** Against a wall: up flat, still, down out of it; no jump; as long down as ever. */
    private static void slammed() {
        for (int down : new int[] {40, 60, 100}) {
            for (double met : new double[] {1.0, 4.0, 9.0, 20.0}) {
                double was = Double.NaN;
                for (double t = met; t <= down + StunFall.GETUP_TICKS; t += 0.05) {
                    double s = t - met;
                    StunFall.Frame f = StunFall.slammed(t, s, down, 5L);
                    if (!StunFall.off(s)) {
                        Check.that(f.angle() <= StunFall.at(t, down, 5L).angle() + 1.0E-9, "straight up at once");
                    } else if (s < StunFall.SLAM_TICKS + StunFall.PINNED_TICKS) {
                        Check.that(f.angle() == 0.0, "flat against it");
                    }
                    Check.that(Double.isNaN(was) || Math.abs(f.angle() - was) < 0.09, "no jump at " + t + " (met " + met + ", down " + down + "): " + (f.angle() - was));
                    was = f.angle();
                    Check.that(f.angle() >= -1.0E-9 && f.angle() <= StunFall.LIE + 0.06, "never further over than lying");
                }
                Check.near(was, 0.0, 0.02, "up again when anybody would be");
                if (down - met > 25.0) {
                    Check.that(StunFall.slammed(met + 20.0, 20.0, down, 5L).angle() > Math.toRadians(75.0), "lying before its stun is over");
                }
            }
        }
        StunFall.Frame before = StunFall.slammed(12.0, -1.0, 60, 5L);
        Check.near(before.angle(), StunFall.at(12.0, 60, 5L).angle(), 1.0E-12, "no wall met: a fall as ever");
        Check.near(StunFall.slammed(12.0, Double.NEGATIVE_INFINITY, 60, 5L).angle(), StunFall.at(12.0, 60, 5L).angle(), 1.0E-12, "nor ever");
    }

    private static double wide;
    private static int quads;

    private static void art() {
        FireMesh.quality = 1.0;
        int[] stone = {0xFF7F7F7F, 0xFF6E6E70};
        for (double size : new double[] {1.6, 2.8, 4.2}) {
            double life = CrashArt.life(size);
            for (double age = 0.0; age <= life; age += 1.0) {
                wide = 0.0;
                quads = 0;
                // the eye 12 off the wall, 1.6 over the ground; the wall's face at z = 12, the way out of it toward the eye
                FireMesh.Sink sink = (p, c) -> {
                    quads++;
                    for (int k = 0; k < 4; k++) {
                        if (c[k] >>> 24 > 8) {
                            wide = Math.max(wide, Math.hypot(p[k * 3], p[k * 3 + 1]));
                        }
                    }
                };
                CrashArt.crash(sink, 0.0, -0.6, 12.0, 0.0, -1.0, 1.0, size, age, CrashArt.dust(stone[0]), stone, 3);
                Check.that(quads < 12000, "never heavy: " + quads);
                Check.that(age < 1.0 || age > life - 4.0 || quads > 60, "seen all along (" + quads + " at " + age + ")");
                Check.that(wide < size * 3.2 + 2.0, "no bigger than it is to be (" + wide + " at " + age + ")");
            }
            quads = 0;
            CrashArt.crash((p, c) -> quads++, 0.0, 0.0, 9.0, 0.0, -1.0, 1.0, size, life, CrashArt.dust(0), null, 3);
            Check.that(quads == 0, "gone in the end");
        }
        // the dust stands in the light there is, and is of its wall
        Matter noon = CrashArt.dust(0xFF8A8A8A);
        Matter night = CrashArt.dust(0x28161616);
        Check.that(sum(night.light(6.0, 1.0)) < sum(noon.light(6.0, 1.0)) * 0.4, "dark at night");
        int red = CrashArt.dust(0xFFA04A38).light(5.0, 1.0);
        Check.that((red >> 16 & 255) > (red & 255) + 25, "a brick wall's dust is reddish");
        int grey = noon.light(5.0, 1.0);
        Check.that(Math.abs((grey >> 16 & 255) - (grey & 255)) < 40, "a stone wall's is grey");
    }

    private static int sum(int rgb) {
        return (rgb >> 16 & 255) + (rgb >> 8 & 255) + (rgb & 255);
    }

    /** Who is stopped by walls, and what is told of it. */
    private static void wired() throws Exception {
        String clash = Files.readString(SRC.resolve("server/ConquerorClash.java"));
        Check.that(clash.contains("fling(clash.level, loser, winner,") && !clash.contains("throwThrough"), "a clash's loser goes through no wall");
        Check.that(Files.readString(SRC.resolve("server/FistClash.java")).contains("ConquerorClash.fling(m.level, loser, winner,"), "nor the loser of two fists");
        int fly = clash.indexOf("static boolean fly(Blast blast)");
        String flight = clash.substring(fly, clash.indexOf("static boolean plough(Blast blast)"));
        Check.that(flight.contains("CrashRules.go(thrown, ux, uz, blast.speed)") && flight.contains("Crashes.into(blast.level, body, ux, uz, blast.crashes ? speed : 0.0)"),
            "a flight is stopped by what is in its way, with a crash for the two who clashed");
        Check.that(flight.indexOf("blast.owner != null") < flight.indexOf("CrashRules.go("), "only a hurled one ploughs");
        String crashes = Files.readString(SRC.resolve("server/Crashes.java"));
        Check.that(crashes.contains("Impact.quake(") && crashes.contains("HakiFalls.turned(") && !crashes.contains("m_6469_("), "a shake for those near, and no hurt");
        Check.that(Files.readString(SRC.resolve("client/dragon/UoFx.java")).contains("client.haki.CrashFx.accept(m)"), "and it is seen");
    }
}
