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
import com.hexhaki.piece.phoenix.PhoenixArt;
import com.hexhaki.piece.phoenix.PhoenixRules;

/**
 * The Tori Tori no Mi's previews (phoenix/PhoenixArt, the very quads client/phoenix/PhoenixFx draws), in FxPreview, the user's feet at
 * the origin facing +z (a figure standing there for scale where it helps):
 * {@code |pbullets:age} a volley of Phoenix Bullets {@code age} ticks after its first left the hand (the server's own scatter),
 * {@code |pflames:age} Blue Flames' vortex, {@code |ptalon:time[:power]} the half form's leg as a talon of flame (raised for the kick),
 * {@code |pkick:age[:full]} Majestic Kick landing 3 blocks ahead, {@code |pburst:age[:size]} a blow's burst, {@code |prush:age} Flame Rush's
 * blaze, {@code |ptwister:up[:over]} the tornado, {@code |pgather:t} its charge, {@code |psun:age[:charge]} Morning Sun in the beak,
 * {@code |psunfly:age[:charge]} in flight, {@code |pboom:age[:charge]} its burst 8 blocks ahead with the flames on the floor,
 * {@code |ppool:age[:radius]} the flames alone, {@code |pchain:age[:length]} the vortex set off, {@code |pscatter:age[:grown]} the tornado's burst, {@code |pregen:age} the regeneration's flames on the body, {@code |pchange:t[:full]} a change
 * of form, {@code |pmend:age} a crewmate mended.
 */
public final class PhoenixShots {
    private PhoenixShots() {
    }

    static double num(String[] move, int i, double fallback) {
        return move.length > i && !move[i].isEmpty() ? Double.parseDouble(move[i]) : fallback;
    }

    static void figure(FireMesh.Sink sink, double[] eye) {
        IronShots.user(sink, "none", 0, eye[0], eye[1], eye[2]);
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = num(move, 1, 2);
        switch (move[0]) {
            case "pbullets" -> {
                figure(sink, eye);
                double[] hand = {-0.3, 1.3, 0.85};
                double[] off = new double[3];
                for (int k = 0; k < PhoenixRules.BULLETS; k++) {
                    double a = age - k;
                    if (a < 0.0 || a > PhoenixRules.BULLET_LIFE) {
                        continue;
                    }
                    PhoenixRules.bullet(1234, k, off);
                    double yaw = Math.toRadians(off[0]);
                    double pitch = Math.toRadians(off[1]);
                    double vx = -Math.sin(yaw) * Math.cos(pitch) * PhoenixRules.BULLET_SPEED * off[2];
                    double vy = -Math.sin(pitch) * PhoenixRules.BULLET_SPEED * off[2];
                    double vz = Math.cos(yaw) * Math.cos(pitch) * PhoenixRules.BULLET_SPEED * off[2];
                    PhoenixArt.bullet(sink, hand[0] + vx * a - ex, hand[1] + vy * a - ey, hand[2] + vz * a - ez, vx, vy, vz, a, 40 + k);
                }
            }
            case "pflames" -> {
                figure(sink, eye);
                PhoenixArt.vortex(sink, -ex, 1.27 - ey, 1.1 - ez, 0, 0, 1, 1, 0, 0, 0, 1, 0, PhoenixRules.flamesLength(age, PhoenixRules.FLAMES_REACH), age, 7);
            }
            case "ptalon" -> {
                double power = num(move, 2, 1.0);
                figure(sink, eye);
                // the right leg raised and drawn back, about to kick (its knee up, the foot forward)
                double kx = -0.12;
                double ky = 0.95;
                double kz = 0.25;
                double fx = -0.12;
                double fy = 0.55;
                double fz = 0.7;
                PhoenixArt.talonLeg(sink, kx - ex, ky - ey, kz - ez, fx - ex, fy - ey, fz - ez, 0, -0.25, 1, 0, 0, 0.2, power, age, 9);
            }
            case "pkick" -> PhoenixArt.kickBurst(sink, -ex, 1.2 - ey, 3.0 - ez, 0, 0, 1, num(move, 2, 0) > 0.5, age, 11);
            case "pburst" -> PhoenixArt.burst(sink, -ex, 1.2 - ey, 2.0 - ez, 0, 0, 1, num(move, 2, 1.0), age, 12);
            case "prush" -> PhoenixArt.rush(sink, -ex, 1.0 - ey, age * 1.0 - ez, 0, 0, 1, PhoenixRules.FULL_SCALE * 1.8, age, 13);
            case "ptwister" -> PhoenixArt.twister(sink, -ex, -ey, -ez, age, num(move, 2, -1.0), 14);
            case "pgather" -> PhoenixArt.gathering(sink, -ex, -ey, -ez, age, 15);
            case "psun" -> {
                double charge = PhoenixRules.sunCharge(num(move, 2, age));
                PhoenixArt.sunBall(sink, -ex, 2.0 - ey, 1.2 - ez, PhoenixRules.sunBall(charge), age, 16);
            }
            case "psunfly" -> {
                double charge = num(move, 2, 1.0);
                PhoenixArt.sunFlight(sink, -ex, 2.0 - ey, 1.2 + age * PhoenixRules.SUN_SPEED - ez, 0, 0, PhoenixRules.SUN_SPEED,
                    PhoenixRules.sunBall(charge), age, 17);
            }
            case "pboom" -> {
                double charge = num(move, 2, 1.0);
                double radius = PhoenixRules.sunBlast(charge);
                PhoenixArt.boom(sink, -ex, 1.0 - ey, 8.0 - ez, radius, age, 18);
                PhoenixArt.pool(sink, -ex, -ey, 8.0 - ez, PhoenixRules.poolRadius(radius), age, 19, null);
            }
            case "ppool" -> PhoenixArt.pool(sink, -ex, -ey, 4.0 - ez, num(move, 2, 3.0), age, 20, null);
            case "pchain" -> PhoenixArt.chain(sink, -ex, 1.27 - ey, 1.1 - ez, 0, 0, 1, num(move, 2, PhoenixRules.FLAMES_REACH), age, 21);
            case "pscatter" -> PhoenixArt.scatter(sink, -ex, -ey, -ez, num(move, 2, 1.0), age, 22);
            case "pregen" -> {
                figure(sink, eye);
                PhoenixArt.regen(sink, -ex, -ey, -ez, 1.8, age, PhoenixRules.REGEN_BURN, 21);
            }
            case "pchange" -> {
                figure(sink, eye);
                // a change's fire on the human's shape (0) or on the arms and wings (1), as client/phoenix/PhoenixFx.change burns it
                double[] pts = num(move, 2, 0) > 0.5 ? PhoenixArt.wingShape(-ex, -ey, -ez, 180.0F) : PhoenixArt.humanShape(-ex, -ey, -ez, 180.0F,
                    1.8);
                com.hexhaki.piece.blackleg.LegFire.flames(sink, pts, pts.length / 3, 0.22, PhoenixRules.firePower(PhoenixRules.FULL_IN, age), age,
                    PhoenixArt.BANDS, 0.8, PhoenixArt.GOLD, 22);
            }
            case "pmend" -> {
                figure(sink, eye);
                PhoenixArt.mend(sink, -ex, 0.9 - ey, -ez, 1.8, age, 23);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
