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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.GuraArt;
import com.hexhaki.piece.ironfist.IronArt;
import com.hexhaki.piece.ironfist.GalaxyArt;
import com.hexhaki.piece.ironfist.IronMove;

/**
 * Iron Fist's previews (ironfist/IronArt, ironfist/GalaxyArt and gura/GuraArt, the very quads client/ironfist/IronFx and GalaxyFx
 * draw), in FxPreview: {@code |iball:age} the cannonball flying, {@code |iboom:age[:c]} its blast, {@code |icrush:age} Mountain Crusher's
 * shock, {@code |ihup:age} Blue Hole's uppercut, {@code |ithrow:age} its throw down, {@code |ihole:age} its hole, {@code |idivide:age}
 * Galaxy Divide's shock, {@code |iinf:age} the barrage, {@code |iglow:power} Galaxy Impact's fist, {@code |igal:form[:spin]} its galaxy
 * alone, {@code |iscene:t[:release[:hits[:sinceHit]]]} the move in the sky, {@code |ibloom:age} and {@code |idome:age} its blast (age from
 * the force landing), {@code |ipose:tick:clip} a clip alone, {@code |im1:age:step[:c][:m]} a blow of the punches' chain.
 */
public final class IronShots {
    private IronShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 4;
        boolean c = move.length > 2 && move[2].equals("c");
        switch (move[0]) {
            case "iball" -> {
                user(sink, "style_brawler_meteor_throw", 6, ex, ey, ez);
                double speed = IronMove.meteorSpeed(1.0);
                double r = IronMove.METEOR_RADIUS;
                IronArt.cannonball(sink, -ex, 1.8 - ey, 2.0 + age * speed - ez, r, age * 0.9, age, 3);
                IronArt.trail(sink, -ex, 1.8 - ey, 2.0 + age * speed - ez, 0, 0, 1, speed, r, age, 3);
            }
            case "iboom" -> {
                double radius = IronMove.meteorBlast(c ? 1.0 : 0.4);
                GuraArt.quake(sink, -ex, -ey, -ez, radius * 1.3, 0.8, age, 5);
                IronArt.pressure(sink, -ex, 0.5 - ey, -ez, 0, 1, 0, radius * 1.8, age, 10.0);
                IronArt.pressure(sink, -ex, 0.5 - ey, -ez, 0, 0, 1, radius * 1.2, age - 1.0, 8.0);
                if (age < 6.0) {
                    FireMesh.shell(sink, -ex, 0.5 - ey, -ez, radius * (0.5 + age * 0.15), IronArt.WHITE, 0.8 * (1.0 - age / 6.0), 0.3 * (1.0 - age / 6.0));
                }
                debris(sink, -ex, 0.2 - ey, -ez, radius * 1.6, 0.8, 16, age, 7);
            }
            case "icrush" -> {
                user(sink, "style_brawler_crusher", 13 + age, ex, ey, ez);
                HieShots.body(sink, -ex, -ey, 2.5 - ez);
                double ux = 0.0;
                double uy = 0.75;
                double uz = 0.66;
                GuraArt.shock(sink, -ex, 1.5 - ey, 1.1 - ez, ux, uy, uz, 11.0, 0.42, 1.0, 3.2, age, 9);
                IronArt.pressure(sink, -ex, 1.5 - ey, 1.1 - ez, ux, uy, uz, 2.4, age, 8.0);
            }
            case "ihup" -> {
                // 3.5.9 Blue Hole's uppercut landing (IronFx.hole phase 1: a Crush up from the fist at 0.6 of its size), the body flying up
                user(sink, "style_brawler_blue_hole", IronMove.HOLE_HIT + age, ex, ey, ez);
                HieShots.body(sink, -ex, IronMove.holeRise(age) - ey, 1.4 - ez);
                double size = 0.6;
                GuraArt.shock(sink, -0.3 - ex, 1.9 - ey, 0.9 - ez, 0, 1, 0, 11.0 * size, 0.42, 1.0, 3.2, age, 9);
                IronArt.pressure(sink, -0.3 - ex, 1.9 - ey, 0.9 - ez, 0, 1, 0, 2.4, age, 8.0);
            }
            case "ithrow" -> {
                // the throw from the top (IronFx.thrown): the user hanging where they grabbed, the body streaking down to the ground
                double top = IronMove.HOLE_HEIGHT;
                user(sink, "style_brawler_blue_hole", IronMove.HOLE_HIT + IronMove.HOLE_RISE + IronMove.HOLE_HANG + age, ex, ey - top + 0.07, ez);
                double e = IronMove.holeThrow(age);
                double ticks = IronMove.HOLE_FALL;
                HieShots.body(sink, -ex, top * (1.0 - e) - ey, 1.25 - ez);
                IronArt.pressure(sink, -ex, top + 0.9 - ey, 1.25 - ez, 0, -1, 0, 2.2, age, 7.0);
                if (age <= ticks) {
                    double speed = top / ticks * (0.6 + 1.4 * e);
                    IronArt.trail(sink, -ex, top * (1.0 - e) + 0.9 - ey, 1.25 - ez, 0, -1, 0, Math.min(3.0, speed * 0.45), 0.6, age, 21);
                }
            }
            case "ihole" -> {
                user(sink, "style_brawler_blue_hole", 30, ex, ey, ez);
                GuraArt.quake(sink, -ex, -ey, 3.1 - ez, 10.0, 1.0, age, 11);
                double u = Math.min(1.0, age / 16.0);
                IronArt.groundRing(sink, -ex, -ey, 3.1 - ez, 1.0 + 15.0 * (1.0 - (1.0 - u) * (1.0 - u)), 0.8 * (1.0 - u));
                IronArt.dustWall(sink, -ex, -ey, 3.1 - ez, 1.2 + 3.0 * u, 2.6, 0.7 * (1.0 - age / GuraArt.QUAKE_LIFE), age, 11);
                debris(sink, -ex, -ey, 3.1 - ez, 7.0, 0.8, 16, age, 12);
            }
            case "idivide" -> {
                // Galaxy Divide, age from the punch: idivide:age[:far] the user in the air (the clip at its punch), the beam from the fist
                // to a body (or 30 blocks to a cliff face with far), the cut where it lands; as client/ironfist/IronFx draws them
                boolean far = move.length > 2 && move[2].equals("far");
                double top = 5.0;
                user(sink, "style_brawler_divide", IronMove.DIVIDE_PUNCH + Math.min(age, 9.0), ex, ey - top, ez);
                double fx0 = -0.35;
                double fy0 = top + 1.35;
                double fz0 = 0.9;
                double tx = 0.0;
                double ty = far ? 3.0 : 1.0;
                double tz = far ? 30.0 : 14.0;
                if (!far) {
                    HieShots.body(sink, -ex, -ey, tz - ez);
                }
                double len = Math.sqrt((tx - fx0) * (tx - fx0) + (ty - fy0) * (ty - fy0) + (tz - fz0) * (tz - fz0));
                int travel = IronMove.divideTravel(len);
                IronArt.divideBeam(sink, fx0 - ex, fy0 - ey, fz0 - ez, tx - ex, ty - ey, tz - ez, age / travel, (age - travel) / IronMove.DIVIDE_BEAM_FADE,
                    age, 13);
                IronArt.divideSplit(sink, tx - ex, ty - ey, tz - ez, 0, 1, IronMove.DIVIDE_HEIGHT, age - travel, age, 13);
            }
            case "iinf" -> {
                user(sink, "style_brawler_infinitum", age, ex, ey, ez);
                double speed = Math.max(0.0, Math.min(1.0, (age - IronMove.INF_STANCE) / (IronMove.INF_END - IronMove.INF_STANCE)));
                IronArt.afterimages(sink, -ex, 1.3 - ey, -ez, 0, 1, speed, age, 15);
                for (int k = 0; k < 3; k++) {
                    double a = (age + k * 2.0) % 6.0;
                    IronArt.pressure(sink, (k - 1) * 0.5 - ex, 1.3 - ey, 2.2 - ez, 0, 0, 1, 1.5, a, 6.0);
                    if (a < 3.0) {
                        FireMesh.shell(sink, (k - 1) * 0.5 - ex, 1.3 - ey, 2.2 - ez, 0.25 + a * 0.12, IronArt.GOLD, 0.45 * (1.0 - a / 3.0), 0.5 * (1.0 - a / 3.0));
                    }
                }
                GuraArt.shock(sink, -ex, 1.3 - ey, 2.0 - ez, 0, 0, 1, 5.0, 0.3, 0.5, 2.5, age % 4.0, 16);
            }
            case "iglow" -> {
                user(sink, "style_brawler_impact", 80, ex, ey, ez);
                double power = age;
                IronArt.fistGlow(sink, -0.45 - ex, 2.0 - ey, -0.2 - ez, power, 3.0, 17);
                IronArt.gather(sink, -0.45 - ex, 2.0 - ey, -0.2 - ez, 3.0 + 6.0 * power, Math.min(1.0, 0.4 + power), 3.0, 17);
            }
            case "igal" -> {
                // a galaxy on its own about the y axis, 42 over the preview's ground: igal:form[:spin]
                double spin = move.length > 2 ? Double.parseDouble(move[2]) : 0.0;
                GalaxyArt.galaxy(sink, -ex, 42.0 - ey, -ez, 0, 1, 0, GalaxyArt.RADIUS, age, spin, 1.0, 40.0, 23);
            }
            case "iscene" -> {
                // Galaxy Impact t ticks into the move, the user at its top over the ground: iscene:t[:release[:hits[:sinceHit]]], the
                // keys' run ended at release (ticks into the move) with so many hits (ten: perfect), the last hit sinceHit ago
                double t = age;
                double release = move.length > 2 ? Double.parseDouble(move[2]) : 1.0E9;
                int hits = move.length > 3 ? Integer.parseInt(move[3]) : IronMove.IMPACT_KEYS;
                double top = IronMove.IMPACT_HEIGHT;
                GalaxyArt.Beat b = new GalaxyArt.Beat();
                b.t = t;
                boolean released = t >= release;
                b.power = released ? IronMove.impactPower(hits) : 1.0;
                b.release = released ? release : Double.NaN;
                b.windup = IronMove.impactWindup(b.power);
                double punch = release + b.windup;
                b.punch = t >= punch ? punch : Double.NaN;
                int sofar = released ? hits : Math.min(hits, (int) Math.max(0.0, (t - IronMove.IMPACT_KEYS_FROM) / 6.0));
                b.charge = IronMove.impactCharge(t, sofar);
                b.sinceHit = move.length > 4 ? Double.parseDouble(move[4]) : 1.0E9;
                String clip = !released ? "style_brawler_impact" : b.perfect() ? "style_brawler_impact_punch" : "style_brawler_impact_snap";
                float tick = (float) Math.max(0.0, released ? t - release : t);
                user(sink, clip, tick, ex, ey - top, ez);
                // the fist where the clip has it (as client/FirstPersonLight.fist finds it in the third person)
                double[] hand = com.hexhaki.piece.style.StyleRig.limb(com.hexhaki.piece.client.npc.StylePoser.sample(clip, tick),
                    com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 0.95, 0.0);
                double fx = hand[0];
                double fy = hand[1];
                double fz = hand[2];
                if (Double.isNaN(b.punch) || t < b.punch + 3) {
                    double pulse = b.sinceHit < GalaxyArt.PULSE ? 0.35 * (1.0 - b.sinceHit / GalaxyArt.PULSE) : 0.0;
                    IronArt.fistGlow(sink, fx - ex, fy + top - ey, fz - ez, Math.min(1.0, 0.3 + 0.6 * b.charge + pulse + 0.4 * GalaxyArt.collapse(b)),
                        t, 17);
                }
                GalaxyArt.scene(sink, b, -ex, top - ey, -ez, fx - ex, fy + top - ey, fz - ez, top + fy, t, 23);
            }
            case "iopen" -> {
                // Galaxy Impact's look at the fist t ticks in, as GalaxyFx.run draws it: iopen:t
                double t = age;
                float tick = (float) t;
                user(sink, "style_brawler_impact", tick, ex, ey, ez);
                double[] hand = com.hexhaki.piece.style.StyleRig.limb(com.hexhaki.piece.client.npc.StylePoser.sample("style_brawler_impact", tick),
                    com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 0.95, 0.0);
                double u = Math.min(1.0, t / IronMove.IMPACT_LOOK);
                double glow = u * u * (3.0 - 2.0 * u);
                IronArt.fistGlow(sink, hand[0] - ex, hand[1] - ey, hand[2] - ez, 0.15 + 0.35 * glow, t, 17);
                if (t > 6.0) {
                    IronArt.sparks(sink, hand[0] - ex, hand[1] - ey, hand[2] - ez, 0.35 + 0.3 * glow, t, 17);
                }
            }
            case "ipose" -> {
                // a clip alone on the ground at a tick, a small glow where the fist is found: ipose:tick:clip
                float tick = Float.parseFloat(move[1]);
                user(sink, move[2], tick, ex, ey, ez);
                double[] hand = com.hexhaki.piece.style.StyleRig.limb(com.hexhaki.piece.client.npc.StylePoser.sample(move[2], tick),
                    com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 0.95, 0.0);
                IronArt.fistGlow(sink, hand[0] - ex, hand[1] - ey, hand[2] - ez, 0.1, 0.0, 17);
            }
            case "im1" -> {
                // the punches' chain: im1:age:step[:c coated][:m a miss], the clip at its beat plus age, a body ahead, the blow where the
                // server throws it (ItoMoves.chest + 0.3 right + 1.6 ahead, 2.0 for the hammer)
                int step = Integer.parseInt(move[2]);
                boolean coated = java.util.Arrays.asList(move).contains("c");
                boolean miss = java.util.Arrays.asList(move).contains("m");
                user(sink, IronMove.PUNCH_CLIPS[step], IronMove.PUNCH_HITS[step] + age, ex, ey, ez);
                if (!miss) {
                    HieShots.body(sink, -ex, -ey, 2.6 - ez);
                }
                // a landed blow on the body's near side, a quarter of its width toward the striking fist (server/IronFist.struck: the
                // body 0.6 wide), a miss in the air ahead of that fist; both at chin height (IronMove.PUNCH_UP); x+ is the user's left
                double hand = IronMove.PUNCH_SIDE[step];
                double out = miss ? (step == 3 ? 2.0 : 1.6) : 2.6 - 0.4;
                double side = -hand * (miss ? 0.3 : 0.15);
                double dy = step == 3 ? -IronMove.HAMMER_DOWN : 0.0;
                double dl = Math.sqrt(1.0 + dy * dy);
                IronArt.blow(sink, side - ex, 1.22 + IronMove.PUNCH_UP - ey, out - ez, 0, dy / dl, 1 / dl, step, !miss, coated, age,
                    31 + step);
            }
            case "ilove" -> {
                // Fist of Love: ilove:tick, the user in the clip, a body ahead, the breath onto the fist (the mouth as client/ironfist/
                // IronFx finds it: 0.3 ahead of the eye at 1.62, 0.14 under it)
                user(sink, IronMove.LOVE_CLIP, age, ex, ey, ez);
                HieShots.body(sink, -ex, -ey, 1.6 - ez);
                double[] hand = com.hexhaki.piece.style.StyleRig.limb(com.hexhaki.piece.client.npc.StylePoser.sample(IronMove.LOVE_CLIP,
                    (float) age), com.hexhaki.piece.style.StyleRig.RIGHT_ARM, 0.0, 0.95, 0.0);
                IronArt.breath(sink, -ex, 1.62 - 0.14 - ey, 0.3 - ez, hand[0] - ex, hand[1] - ey, hand[2] - ez, true, age, 5);
            }
            case "ibloom" -> {
                // where a perfect punch lands, age from the force landing: the galaxy across the ground under the dome
                GalaxyArt.bloom(sink, -ex, -ey, -ez, age, age, 23);
                double b = age - 4.0;
                if (b >= 0.0) {
                    double u = Math.min(1.0, b / IronMove.IMPACT_DOME_TICKS);
                    IronArt.dome(sink, -ex, -ey, -ez, IronMove.IMPACT_DOME * (1.0 - (1.0 - u) * (1.0 - u)), 1.0, age, 19);
                }
            }
            case "idome" -> {
                double b = age - 4.0;
                if (age < 8.0) {
                    IronArt.point(sink, -ex, 0.5 - ey, -ez, 1.2 + age * 0.3, 1.0 - Math.max(0.0, age - 4.0) / 4.0, age, 19);
                }
                GuraArt.quake(sink, -ex, -ey, -ez, IronMove.IMPACT_DOME, 1.0, age * 0.8, 19);
                if (b >= 0.0) {
                    double u = Math.min(1.0, b / IronMove.IMPACT_DOME_TICKS);
                    double grow = 1.0 - (1.0 - u) * (1.0 - u);
                    IronArt.dome(sink, -ex, -ey, -ez, IronMove.IMPACT_DOME * grow, 1.0, age, 19);
                    double[] reach = {IronMove.IMPACT_DOME * 1.05, 90.0, 140.0};
                    double[] ticks = {IronMove.IMPACT_DOME_TICKS, 26.0, 22.0};
                    for (int k = 0; k < 3; k++) {
                        double v = b / ticks[k];
                        if (v < 1.0) {
                            IronArt.groundRing(sink, -ex, -ey, -ez, reach[k] * (1.0 - (1.0 - v) * (1.0 - v)), 0.8 * (1.0 - v));
                        }
                    }
                    IronArt.dustWall(sink, -ex, -ey, -ez, IronMove.IMPACT_DOME * grow * 0.96, 6.0 + 8.0 * grow, Math.min(0.75, b / 6.0), age, 19);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    static final double[] T = new double[4];

    static void debris(FireMesh.Sink sink, double x, double y, double z, double reach, double lift, int count, double age, int seed) {
        for (int k = 0; k < count; k++) {
            IronArt.thrown(k, seed, reach, lift, age, T);
            if (T[1] < -3.0) {
                continue;
            }
            IronArt.chunk(sink, x + T[0], y + T[1], z + T[2], 0.3 + 0.55 * FireMesh.rand(seed, k + 240), T[3], seed + k, 1.0);
        }
    }

    static void user(FireMesh.Sink sink, String clip, double tick, double ex, double ey, double ez) {
        ItoShots.posed(sink, clip, (float) Math.max(0.0, tick), 0.0, 0.0, 0.0, 0.0, 0.9, 0.0, ex, ey, ez, 0.0, 0.0);
    }
}
