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

import com.hexhaki.piece.aim.AimLines;
import com.hexhaki.piece.aim.Butt;
import com.hexhaki.piece.aim.Holding;
import com.hexhaki.piece.aim.Lesson;
import com.hexhaki.piece.aim.Lesson.Fault;
import com.hexhaki.piece.aim.Lesson.Sight;
import com.hexhaki.piece.aim.Marksman;
import com.hexhaki.piece.aim.Persuasion;
import com.hexhaki.piece.aim.Persuasion.Known;
import com.hexhaki.piece.aim.Persuasion.Say;
import com.hexhaki.piece.aim.Persuasion.Worry;
import com.hexhaki.piece.aim.Stances;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.npc.SeaTalk.Temper;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/** Somebody talked into a gun of their own (aim/Persuasion), taught to shoot it (aim/Lesson), and what that is worth (aim/Marksman). */
public final class AimTests {
    private static final List<Temper> TOWN = List.of(Temper.KIND, Temper.TIMID, Temper.GRUFF, Temper.CHATTY, Temper.SHREWD);

    private AimTests() {
    }

    public static void main(String[] args) throws Exception {
        persuaded();
        skill();
        stance();
        rings();
        sight();
        course();
        lines();
        stances();
        holding();
        target();
        wired();
        Check.done("AimTests");
    }

    /** Every temper can be won over by whoever listens, by nobody who only presses, and not by one word said over and over. */
    private static void persuaded() {
        Known bare = new Known(false, false, 60, 0);
        for (Temper temper : TOWN) {
            int won = 0;
            int all = 0;
            for (int seed = 0; seed < 4; seed++) {
                boolean any = false;
                for (Say a : Say.values()) {
                    for (Say b : Say.values()) {
                        for (Say c : Say.values()) {
                            Persuasion talk = new Persuasion(temper, seed, bare);
                            if (!talk.says(9).containsAll(List.of(a, b, c))) {
                                continue;
                            }
                            for (Say say : List.of(a, b, c)) {
                                if (!talk.over()) {
                                    talk.say(say);
                                }
                            }
                            Check.that(talk.over(), "three answers are enough");
                            any |= talk.yes();
                            if (a != b && b != c && a != c && a != Say.PUSH && b != Say.PUSH && c != Say.PUSH) {
                                all++;
                                won += talk.yes() ? 1 : 0;
                            }
                            Check.that(!(a == b && b == c) || !talk.yes(), temper + " is not talked round with one word: " + a);
                            Check.that(!(a == Say.PUSH && b == Say.PUSH) || !talk.yes(), "nor pressed into it");
                        }
                    }
                }
                Check.that(any, temper + " can be won over in one talk, with nothing but words");
            }
            Check.that(won > all * 0.2 && won < all, temper + ": of the talks with some sense in them " + won + " of " + all + " win them over at once");
            Persuasion tried = new Persuasion(temper, 1, new Known(true, true, 90, 5));
            Check.that(tried.says(9).size() == Say.values().length, "children and danger give the player more to say");
        }
        Persuasion talk = new Persuasion(Temper.TIMID, 0, bare);
        Check.that(!talk.says(9).contains(Say.KIDS) && !talk.says(9).contains(Say.PROOF), "nobody speaks of children there are not");
        Check.that(talk.worry() == Worry.NOISE, "a timid one fears the bang");
        talk.say(Say.SLOW);
        Check.that(talk.worry() != Worry.NOISE, "and then something else");
    }

    private static void skill() {
        for (int skill = 0; skill < 100; skill++) {
            Check.that(Marksman.spread(skill + 1, 12) < Marksman.spread(skill, 12), "the more they know the closer they shoot");
            Check.that(Marksman.aim(skill + 1) <= Marksman.aim(skill) && Marksman.berth(skill + 1) < Marksman.berth(skill), "and the sooner");
            Check.that(Marksman.taught(skill, 1.0, 0) > skill && Marksman.taught(skill, 1.0, 0) <= 100, "a good lesson always teaches something: " + skill);
            Check.that(Marksman.taught(skill, 1.0, 3) == skill, "a fourth one in a day nothing");
            for (Gun gun : Gun.values()) {
                Check.that(Marksman.reload(gun, skill + 1) <= Marksman.reload(gun, skill) && Marksman.range(gun, skill) >= 12, "each gun");
            }
        }
        Check.that(Marksman.spread(0, 10) > 8.0 && Marksman.spread(100, 10) < 1.1, "from a barn missed to a coin hit");
        Check.that(Marksman.rank(0) == 0 && Marksman.rank(100) == 5 && Marksman.name(100).equals("A deadeye"), "each has a name");
        int skill = 0;
        int days = 0;
        while (skill < 80 && days < 99) {
            skill = Marksman.taught(skill, 0.75, 0);
            skill = Marksman.taught(skill, 0.75, 1);
            days++;
        }
        Check.that(days >= 3 && days <= 9, "a sharpshooter in some days of it, not in one: " + days);
    }

    private static void stance() {
        int[] seen = new int[4];
        for (long seed = 0; seed < 400; seed++) {
            int novice = Integer.bitCount(Lesson.faults(seed, 0));
            int good = Integer.bitCount(Lesson.faults(seed, 90));
            Check.that(novice == 3 && good <= 1, "a novice has it nearly all wrong, one who can shoot nearly nothing");
            for (Fault fault : Fault.values()) {
                seen[fault.ordinal()] += (Lesson.faults(seed, 0) & fault.bit()) != 0 ? 1 : 0;
            }
        }
        for (int n : seen) {
            Check.that(n > 220, "each of them comes up");
        }
        Check.that(Fault.at(0.05) == Fault.FEET && Fault.at(0.4) == Fault.HIPS && Fault.at(0.65) == Fault.ARMS && Fault.at(0.95) == Fault.HEAD
            && Fault.at(2.0) == Fault.HEAD, "touched where it is");
    }

    private static void rings() {
        Check.that(Lesson.score(0, 0) == 10 && Lesson.score(0.064, 0) == 10 && Lesson.score(0.066, 0) == 9 && Lesson.score(0, -0.649) == 1
            && Lesson.score(0.46, 0.47) == 0, "ten rings");
        Check.that(Lesson.well(50, 0) > 0.99 && Lesson.well(0, 9) == 0.0 && Lesson.well(30, 1) > Lesson.well(30, 3), "what a lesson is worth");
        double before = 9.0;
        for (int shot = 0; shot < Lesson.SHOTS; shot++) {
            double by = 0.0;
            for (long seed = 0; seed < 300; seed++) {
                double[] f = Lesson.flinch(seed, shot, 0);
                by += Math.hypot(f[0], f[1]) / 300.0;
                double[] none = Lesson.flinch(seed, shot, 100);
                Check.that(Math.hypot(none[0], none[1]) < 1.0E-9, "a deadeye never flinches");
            }
            Check.that(by < before && by > 0.05, "they flinch less with every shot: " + by);
            before = by;
        }
    }

    /** Points of a lesson: {@code leads} the player leads the sight back, {@code waits} they wait for the end of a breath. */
    private static double lesson(int skill, boolean leads, boolean waits) {
        double points = 0.0;
        int lessons = 60;
        for (long seed = 0; seed < lessons; seed++) {
            for (int shot = 0; shot < Lesson.SHOTS; shot++) {
                Sight sight = new Sight(seed, shot, skill);
                double toX = 0.0;
                double toY = 0.0;
                for (int t = 0; t < 400; t++) {
                    if (leads) { // (a hand's delay, and no more than a hand can do)
                        toX += (-sight.x() * 1.1 - toX) * 0.16;
                        toY += (-sight.y() * 1.1 - toY) * 0.16;
                    }
                    boolean calm = sight.lungs() < 0.12;
                    sight.tick(toX, toY, waits && calm && t > 40);
                    if (t > 50 && (!waits || calm && sight.left() < 0.8 && Math.hypot(sight.x(), sight.y()) < 0.14)) {
                        break;
                    }
                    Check.that(Double.isFinite(sight.x()) && Math.hypot(sight.x(), sight.y()) < 5.0, "it stays about the target");
                }
                double[] f = Lesson.flinch(seed, shot, skill);
                points += Lesson.score(sight.x() + f[0], sight.y() + f[1]);
            }
        }
        return points / lessons;
    }

    /** What the player does matters: leading helps, and waiting for the breath helps more; and what they know shows. */
    private static void sight() {
        double careless = lesson(10, false, false);
        double leading = lesson(10, true, false);
        double all = lesson(10, true, true);
        Check.that(leading > careless + 2.0 && all > leading + 3.0, "a lesson is played: " + careless + ", " + leading + ", " + all);
        Check.that(all > 22.0 && all < 44.0, "a novice taught well does well, and not perfectly: " + all);
        Check.that(lesson(90, true, true) > all + 5.0, "and one who can shoot does better");
        Sight sight = new Sight(5, 0, 20);
        int until = 0;
        while (!sight.spent()) {
            sight.tick(0, 0, true);
            Check.that(++until < 200, "nobody holds their breath for ever");
        }
        Check.that(until > Lesson.EASE && sight.left() == 0.0, "but for a while: " + until);
        while (sight.spent()) {
            sight.tick(0, 0, true);
            Check.that(++until < 400, "and gets it back");
        }
        sight.tick(Double.NaN, Double.POSITIVE_INFINITY, false);
        Check.that(Double.isFinite(sight.x()) && Double.isFinite(sight.y()), "whatever is sent");
    }

    /** From the first lesson to the last of them. */
    private static void course() {
        double before = 0.0;
        for (int skill : new int[] {0, 25, 50, 75, 100}) {
            double points = lesson(skill, true, true);
            Check.that(points > before, "every step of it shows on the target: " + skill + ": " + points);
            before = points;
        }
        Check.that(before > 42.0, "and at the end of it they hit what they look at: " + before);
    }

    /** Every word has something said to it by every temper, and nothing is said that no word asks for. */
    private static void lines() throws Exception {
        List<String> words = new ArrayList<>(AimLines.WORDS);
        for (Worry worry : Worry.values()) {
            words.add(worry.word());
            words.add(worry.word().replace("worry_", "still_"));
        }
        for (Say say : Say.values()) {
            words.add("say_" + say.word());
            if (say != Say.PUSH) {
                words.add("glad_" + say.word());
            }
        }
        for (Fault fault : Fault.values()) {
            words.add("fix_" + fault.word());
        }
        for (String word : words) {
            for (Temper temper : TOWN) {
                for (int roll = 0; roll < 12; roll++) {
                    String said = AimLines.pick(word, temper.name(), roll, "Ada");
                    Check.that(!said.isEmpty() && said.length() <= 100 && !said.contains("{") && !said.contains("  "), temper + " has something to say to " + word + ": " + said);
                }
            }
        }
        for (String raw : Files.readAllLines(Path.of("src/main/resources" + AimLines.PATH))) {
            if (!raw.isBlank() && !raw.startsWith("#")) {
                Check.that(words.contains(raw.split(" ")[0]), "a line nobody says: " + raw);
            }
        }
    }

    private static float[] wrong(int bits, float by) {
        float[] out = new float[Fault.values().length];
        for (Fault fault : Fault.values()) {
            out[fault.ordinal()] = (bits & fault.bit()) != 0 ? by : 0.0F;
        }
        return out;
    }

    /** However they stand, no joint goes where a body's cannot, and none of it jumps: up and down, each fault put right, the shot. */
    private static void stances() {
        for (boolean two : new boolean[] {false, true}) {
            for (int bits = 0; bits < 16; bits++) {
                for (int yaw = -60; yaw <= 60; yaw += 20) {
                    for (int pitch = -60; pitch <= 60; pitch += 20) {
                        float[][] before = null;
                        for (int t = 0; t <= 60; t++) {
                            // up over nine ticks, put right from the 12th on, a shot at the 30th, lowered at the 45th
                            float up = t < 45 ? Stances.raised(t) : 1.0F - Stances.raised(t - 45);
                            float by = Math.max(0.0F, Math.min(1.0F, 1.0F - (t - 12) / 9.0F));
                            float[] wrong = wrong(bits, by * by * (3.0F - 2.0F * by));
                            float kick = t < 30 ? 0.0F : Stances.kick(t - 30);
                            float[][] p = Stances.pose(two, up, yaw, pitch, wrong, kick, 0.5F, 1.0F);
                            for (int part = 0; part < 6; part++) {
                                for (int i = 0; i < 8; i++) {
                                    Check.that(Float.isFinite(p[part][i]), "a number");
                                }
                                Check.that(part < 2 || p[part][3] > -175.0F && p[part][3] < 65.0F && Math.abs(p[part][4]) < 100.0F && p[part][6] == 0.0F,
                                    "limb " + part + " as a limb goes: " + p[part][3] + ", " + p[part][4]);
                                if (before != null) {
                                    float most = part < 2 ? 14.0F : 34.0F;
                                    Check.that(t == 31 || Math.abs(p[part][3] * p[part][7] - before[part][3] * before[part][7]) < most
                                        && Math.abs(p[part][4] * p[part][7] - before[part][4] * before[part][7]) < most, "nothing jumps: part " + part + " at " + t);
                                }
                            }
                            Check.that(Math.abs(p[1][4]) <= 42.0F && Math.abs(p[1][5]) < 16.0F, "the head stays on its neck");
                            before = p;
                        }
                    }
                }
            }
            // aimed, the barrel points where they look; lowered, at the floor ahead of them
            float[] way = Stances.barrel(two, 1.0F, 20.0F, -10.0F, new float[4], 0.0F);
            float lean = Stances.pose(two, 1.0F, 20.0F, -10.0F, new float[4], 0.0F, 0.0F, 1.0F)[0][3];
            Check.that(lean == 0.0F, "whoever stands as taught stands upright");
            Check.that(Math.abs(way[0] - 20.0F) < 0.01F && Math.abs(way[1] - lean + 10.0F) < 0.01F, "straight at it: " + way[0] + ", " + way[1]);
            float[] low = Stances.barrel(two, 0.0F, 0.0F, 0.0F, new float[4], 0.0F);
            Check.that(two ? low[1] < -40.0F && low[0] < -40.0F : low[1] > 40.0F, "lowered: a pistol at the floor, a long gun up across the chest");
            if (two) {
                across(low);
            }
            Check.that(Stances.barrel(two, 1.0F, 0.0F, 0.0F, new float[4], 1.0F)[1] < Stances.barrel(two, 1.0F, 0.0F, 0.0F, new float[4], 0.0F)[1] - 8.0F, "it kicks up");
        }
    }

    /** A long gun across the chest ({@code way} its barrel's): the left fist is on it, the body behind it. */
    private static void across(float[] way) {
        float[][] p = Stances.pose(true, 0.0F, 0.0F, 0.0F, new float[4], 0.0F, 0.0F, 1.0F);
        double[] right = fist(p[2], -5.0, -0.5);
        double[] left = fist(p[3], 5.0, 0.5);
        double yaw = Math.toRadians(way[0]);
        double pitch = Math.toRadians(way[1]);
        double[] barrel = {-Math.sin(yaw) * Math.cos(pitch), Math.sin(pitch), -Math.cos(yaw) * Math.cos(pitch)};
        double along = 0.0;
        for (int i = 0; i < 3; i++) {
            along += (left[i] - right[i]) * barrel[i];
        }
        double off = 0.0;
        for (int i = 0; i < 3; i++) {
            off += Math.pow(left[i] - right[i] - along * barrel[i], 2.0);
        }
        Check.that(along > 4.0 && along < 10.0 && Math.sqrt(off) < 1.6, "the left hand on the fore-end: " + along + ", off it " + Math.sqrt(off));
        for (double t = -4.0; t < 20.0; t += 0.5) {
            Check.that(right[2] + barrel[2] * t < -2.5, "never through the chest");
        }
    }

    /** A straight arm's fist (model px, y down): the shoulder at {@code x}, 2, 0, {@code in} the fist's middle across the arm. */
    private static double[] fist(float[] arm, double x, double in) {
        double a = Math.toRadians(arm[3]);
        double b = Math.toRadians(arm[4]);
        double z = 8.5 * Math.sin(a);
        return new double[] {x + in * Math.cos(b) + z * Math.sin(b), 2.0 + 8.5 * Math.cos(a), -in * Math.sin(b) + z * Math.cos(b)};
    }

    private static void holding() {
        for (long now : new long[] {0L, 77L, 0x3FFFFFF0L, 0x40000005L, 123_456_789_012L}) {
            int up = Holding.up(now);
            int low = Holding.low(now);
            Check.that(up != Holding.AWAY && low != Holding.AWAY && Holding.raised(up) && !Holding.raised(low) && !Holding.raised(Holding.AWAY), "three things to do with it");
            Check.that(Holding.up(up, now, 0.0F) == 0.0F && Holding.up(up, now + 40, 0.5F) == 1.0F && Holding.up(low, now, 0.0F) == 1.0F && Holding.up(low, now + 40, 0.0F) == 0.0F
                && Holding.up(Holding.AWAY, now, 0.0F) == 0.0F, "it comes up and goes down, at any hour of the world: " + now);
        }
    }

    /** The straw: on the ground, its face where the rings are counted, every corner of it on its picture. */
    private static void target() throws Exception {
        BufferedImage picture = ImageIO.read(Path.of("src/main/resources/assets/hexhaki/" + Butt.TEXTURE).toFile());
        double[] box = {9, 9, 9, -9, -9, -9};
        Butt.draw((at, uv, nx, ny, nz) -> {
            Check.that(Math.abs(nx * nx + ny * ny + nz * nz - 1.0) < 1.0E-6, "a face has a side");
            for (int i = 0; i < 4; i++) {
                for (int k = 0; k < 3; k++) {
                    box[k] = Math.min(box[k], at[i * 3 + k]);
                    box[k + 3] = Math.max(box[k + 3], at[i * 3 + k]);
                }
                Check.that(uv[i * 2] >= 0.0 && uv[i * 2] <= 1.0 && uv[i * 2 + 1] >= 0.0 && uv[i * 2 + 1] <= 1.0, "on its picture");
            }
        });
        Check.that(Math.abs(box[2]) < 0.01 && box[5] < 2.4 && box[0] > -0.8 && box[3] < 0.8 && box[1] > -0.2 && box[4] < 1.1, "it stands on the ground, no bigger than its place");
        // the rings painted are the rings counted: gold in the middle, white at the edge
        double scale = 32.0 / 0.705;
        for (int ring = 1; ring <= Lesson.RINGS; ring += 1) {
            double off = (Lesson.RINGS - ring + 0.5) * Lesson.RING;
            Check.that(Lesson.score(off, 0.0) == ring, "the ring of " + ring);
            int[] sum = new int[3];
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2.0 * i / 40.0;
                int rgb = picture.getRGB((int) Math.round(31.5 + off * Math.cos(a) * scale), (int) Math.round(31.5 + off * Math.sin(a) * scale));
                sum[0] += rgb >> 16 & 255;
                sum[1] += rgb >> 8 & 255;
                sum[2] += rgb & 255;
            }
            boolean gold = sum[0] > sum[2] * 2 && sum[1] > sum[2] * 1.5;
            boolean white = Math.min(sum[0], sum[2]) > 40 * 150;
            Check.that(gold == (ring >= 9) && white == (ring <= 2), "painted as it counts: " + ring + ": " + sum[0] / 40 + ", " + sum[1] / 40 + ", " + sum[2] / 40);
        }
    }

    /** What only the running game would show, read from the sources: it is asked for, it lets go, and it hurts nobody it should not. */
    private static void wired() throws Exception {
        String server = source("server/AimServer.java");
        String shots = source("server/GunShots.java");
        String person = source("npc/Civilian.java");
        Check.that(source("server/SeaTalkServer.java").contains("AimServer.asked(player, npc, c)") && source("server/SeaTalkServer.java").contains("AimServer.heard(player, npc, c, choice.answer())"),
            "the talk goes to it");
        Check.that(shots.contains("!Kin.ours(ball.owner, e)") && shots.indexOf("if (ball.practice) {") < shots.indexOf("List<LivingEntity> bodies"),
            "a ball of theirs passes their own by, and one at straw hits nobody");
        int bonds = person.indexOf("Bonds.drives(this");
        int lesson = person.indexOf("AimServer.drives(this");
        Check.that(bonds > 0 && bonds < lesson && lesson < person.indexOf("this.fear().drives(level, now)"), "danger comes before straw, and nerve before fright");
        Check.that(person.contains("AimServer.restored(this)") && server.contains("body.m_19983_(gun)"), "what they were given is theirs, and is not lost with them");
        Check.that(source("network/PieceNetwork.java").contains("AimServer.teaching(supplier.get().getSender())") && server.contains("Powers.set(player, false)"),
            "no power goes off in a lesson, and they come back after it");
        String screen = source("client/gun/AimFx.java");
        Check.that(screen.contains("event.getInput().f_108573_ = false") && screen.contains("f_92090_.m_90857_()"), "the sneak key is their breath, and moves nobody's eyes");
        int gone = server.indexOf("if (foe == null) {");
        Check.that(gone > 0 && server.indexOf("lowers(body)", gone) > 0 && server.indexOf("lowers(body)", gone) < server.indexOf("boolean stands", gone), "the gun goes down with whatever it was for");
        Check.that(server.contains("!Minds.take(MindBudget.Cost.LOOK, now) || !harmless("), "a look down the line of fire is paid for");
        int talk = server.indexOf("private static void persuades(");
        Check.that(server.indexOf("\"Asked\"", talk) > 0 && server.indexOf("\"Asked\"", talk) < server.indexOf("if (!talk.over()) {", talk), "one talk a day, walked out of or not");
        Check.that(!source("npc/Child.java").contains("AimServer") && server.contains("npc instanceof Civilian"), "no gun for a child");
    }

    private static String source(String path) throws Exception {
        return Files.readString(Path.of("src/main/java/com/hexhaki/piece/" + path));
    }
}
