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
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;

/**
 * 5.2.8: the Soru Soru no Mi's homies (soru/SoruArt over soru/HomieRig, each face of a cube in its texture's middle colour: tools/preview/SoulShots draws them textured) for FxPreview, round the scene's middle (a body standing there
 * facing +z). Shots after the camera:
 * <ul>
 *   <li>{@code |shomie:form:age[:fury[:unused[:yaw[:squash]]]]}: one form alone (0 to 5: Prometheus calm, enraged, Zeus calm, enraged, Napoleon's
 *       hat, his longsword), its middle 1.2 blocks up at the origin, facing +z (turned by yaw);</li>
 *   <li>{@code |spair:age:p:z}: the body with both homies at their shoulders (p, z: 1 enraged);</li>
 *   <li>{@code |sact:scene:t[:age[:enraged[:nobody]]]}: the pair acting scene (soru/SoruArt's REST to ARGUE) at its own time t;</li>
 *   <li>{@code |ssoul:pull:age}: a soul pulled out of a body 1.6 blocks ahead toward the hand;</li>
 *   <li>{@code |sflight:u:age}: a taken soul flying home.</li>
 * </ul>
 * The model is read from src/main/resources (run from the repository's root).
 */
public final class SoruShots {
    private SoruShots() {
    }

    static HomieRig model() {
        return RigShots.rig();
    }

    /** A homie into the effects' own sink: each quad in the colour its texture has in its middle, shaded by the way it looks. */
    static void homie(FireMesh.Sink sink, HomieRig.Form form, SoruArt.Pose pose) {
        java.awt.image.BufferedImage skin = RigShots.skin(form.name);
        int[] out = new int[4];
        boolean sun = form.name.startsWith("prometheus");
        SoruArt.homie((xyz, uv, nx, ny, nz, argb, bright) -> {
            int x = Math.min(skin.getWidth() - 1, (int) ((uv[0] + uv[4]) * 0.5 * skin.getWidth()));
            int y = Math.min(skin.getHeight() - 1, (int) ((uv[1] + uv[5]) * 0.5 * skin.getHeight()));
            int c = skin.getRGB(x, y);
            if (c >>> 24 < 26) {
                return;
            }
            double lit = sun || bright ? 1.0 : 0.72 + 0.28 * ny / Math.max(1.0E-9, Math.sqrt(nx * nx + ny * ny + nz * nz));
            for (int k = 0; k < 4; k++) {
                int t = argb[k];
                out[k] = t & 0xFF000000 | (int) ((c >> 16 & 255) * (t >> 16 & 255) / 255 * lit) << 16
                    | (int) ((c >> 8 & 255) * (t >> 8 & 255) / 255 * lit) << 8 | (int) ((c & 255) * (t & 255) / 255 * lit);
            }
            sink.quad(xyz, out);
        }, form, pose);
    }

    static final String[] FORMS = {HomieRig.PROMETHEUS_CALM, HomieRig.PROMETHEUS_ENRAGED, HomieRig.ZEUS_CALM, HomieRig.ZEUS_ENRAGED,
        HomieRig.NAPOLEON_HAT, HomieRig.NAPOLEON_SWORD};

    static double d(String[] move, int i, double fallback) {
        return move.length > i ? Double.parseDouble(move[i]) : fallback;
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        switch (move[0]) {
            case "shomie" -> {
                String form = FORMS[(int) d(move, 1, 0)];
                SoruArt.Pose pose = new SoruArt.Pose();
                pose.x = -ex;
                pose.y = 1.2 - ey;
                pose.z = -ez;
                pose.age = d(move, 2, 10);
                pose.fury = d(move, 3, 0);
                pose.yaw = d(move, 5, 0);
                pose.squash = d(move, 6, 0);
                pose.scale = form.startsWith("zeus") ? SoruRules.ZEUS_SCALE : form.startsWith("prometheus") ? SoruRules.PROMETHEUS_SCALE : 0.12;
                pose.seed = 3;
                double[] gaze = new double[2];
                SoruArt.idleGaze(pose.age, pose.seed, gaze);
                pose.gazeX = gaze[0];
                pose.gazeY = gaze[1];
                homie(sink, model().form(form), pose);
            }
            case "spair" -> {
                double age = d(move, 1, 10);
                boolean p = d(move, 2, 0) > 0;
                boolean z = d(move, 3, 0) > 0;
                HieShots.body(sink, -ex, -ey, -ez);
                double[] at = new double[3];
                for (int k = 0; k < 2; k++) {
                    boolean right = k == 0;
                    boolean angry = right ? p : z;
                    SoruRules.anchor(0, 0, 0, 0, right, angry ? 1.0 : 0.0, at);
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = at[0] - ex;
                    pose.y = at[1] + 0.12 * Math.sin(age * 0.08 + k * 2.1) - ey;
                    pose.z = at[2] - ez;
                    pose.age = age + k * 37;
                    pose.yaw = right ? -10 : 10;
                    pose.roll = 4 * Math.sin(age * 0.05 + k);
                    pose.scale = (right ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * (angry ? SoruRules.ENRAGED_GROWTH : 1.0);
                    pose.seed = 5 + k;
                    double[] gaze = new double[2];
                    SoruArt.idleGaze(pose.age, pose.seed, gaze);
                    pose.gazeX = gaze[0];
                    pose.gazeY = gaze[1];
                    String form = right ? (angry ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.PROMETHEUS_CALM)
                        : (angry ? HomieRig.ZEUS_ENRAGED : HomieRig.ZEUS_CALM);
                    homie(sink, model().form(form), pose);
                }
            }
            case "sact" -> {
                // the pair playing scene move[1] at its own time move[2] (their clock at move[3]), both calm or both enraged (move[4])
                int scene = (int) d(move, 1, 1);
                double t = d(move, 2, 20);
                double age = d(move, 3, 1000) + t;
                boolean angry = d(move, 4, 0) > 0;
                if (d(move, 5, 0) == 0) {
                    HieShots.body(sink, -ex, -ey, -ez);
                }
                double[] at = new double[3];
                for (int k = 0; k < 2; k++) {
                    boolean right = k == 0;
                    SoruRules.anchor(0, 0, 0, 0, right, angry ? 1.0 : 0.0, at);
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = at[0] - ex;
                    pose.y = at[1] - ey;
                    pose.z = at[2] - ez;
                    pose.age = age;
                    pose.seed = 5;
                    pose.scale = (right ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * (angry ? SoruRules.ENRAGED_GROWTH : 1.0);
                    SoruArt.idle(pose, right, age);
                    if (scene > 0) {
                        SoruArt.act(pose, right, scene, t, SoruArt.SCENE_LENGTH[scene]);
                    }
                    String form = right ? (angry ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.PROMETHEUS_CALM)
                        : (angry ? HomieRig.ZEUS_ENRAGED : HomieRig.ZEUS_CALM);
                    homie(sink, model().form(form), pose);
                }
            }
            case "sbeam", "sheld" -> {
                // the moves as client/soru/SoruFx places them, the body at the origin facing +z looking down move[2] degrees:
                // sbeam:t:pitch[:nobody] Prometheus up over the shoulder breathing (the fire from t 6), sheld:t:pitch[:nobody] Zeus held out
                boolean beam = move[0].equals("sbeam");
                double t = d(move, 1, 20);
                double pitch = d(move, 2, 0);
                double age = 1000 + t;
                if (d(move, 3, 0) == 0) {
                    HieShots.body(sink, -ex, -ey, -ez);
                }
                double pr = Math.toRadians(pitch);
                double[] look = {0, -Math.sin(pr), Math.cos(pr)};
                double[] eyeAt = {0, 1.62, 0};
                double[] aim = {look[0] * 22, 1.62 + look[1] * 22, look[2] * 22};
                double[] at = new double[3];
                for (int k = 0; k < 2; k++) {
                    boolean right = k == 0;
                    boolean angry = right == beam;
                    boolean held = !right && !beam;
                    if (right && beam) {
                        SoruRules.beamHome(0, 1.62, 0, 0, pitch, at);
                    } else if (held) {
                        // SoruFx.held: ahead of the eyes, out to the left (the body's left is +x facing +z)
                        boolean first = d(move, 3, 0) != 0;
                        double ahead = first ? SoruRules.FIRST_AHEAD : SoruRules.HELD_AHEAD;
                        at[0] = look[0] * ahead + (first ? SoruRules.FIRST_LEFT : SoruRules.HELD_LEFT);
                        at[1] = 1.62 + look[1] * ahead + (first ? SoruRules.FIRST_UP : SoruRules.HELD_UP);
                        at[2] = look[2] * ahead;
                    } else {
                        SoruRules.anchor(0, 0, 0, 0, right, angry ? 1.0 : 0.0, at);
                    }
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = at[0] - ex;
                    pose.y = at[1] - ey;
                    pose.z = at[2] - ez;
                    pose.age = age;
                    pose.seed = 5;
                    pose.scale = (right ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * (angry ? SoruRules.ENRAGED_GROWTH : 1.0)
                        * (held ? (d(move, 3, 0) != 0 ? SoruRules.FIRST_SCALE : SoruRules.HELD_SCALE) : 1.0);
                    SoruArt.idle(pose, right, age);
                    if (angry) {
                        double tx = aim[0] - (pose.x + ex);
                        double ty = aim[1] - (pose.y + ey);
                        double tz = aim[2] - (pose.z + ez);
                        pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                        pose.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-ty, Math.sqrt(tx * tx + tz * tz)))));
                        pose.gazeX = 0;
                        pose.gazeY = 0;
                        pose.flare = 1;
                        pose.fury = 1;
                    }
                    String form = right ? (angry ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.PROMETHEUS_CALM)
                        : (angry ? HomieRig.ZEUS_ENRAGED : HomieRig.ZEUS_CALM);
                    HomieRig.Form f = model().form(form);
                    homie(sink, f, pose);
                    if (right && beam && t >= 6) {
                        double[] m = new double[6];
                        SoruArt.mouth(f, pose, m);
                        double dx = aim[0] - ex - m[0];
                        double dy = aim[1] - ey - m[1];
                        double dz = aim[2] - ez - m[2];
                        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        double[] now = {m[0], m[1], m[2], dx / l, dy / l, dz / l, dx / l, dy / l, dz / l};
                        com.hexhaki.piece.dragon.UoFire.fireBeam(sink, (ago, out) -> System.arraycopy(now, 0, out, 0, 9), t - 6, 126, 1.1,
                            Math.min(SoruRules.BEAM_RANGE, l), 7);
                    }
                }
                if (eyeAt[0] != 0) {
                    return false;
                }
            }
            case "ssoul" -> {
                double pull = d(move, 1, 0.5);
                double age = d(move, 2, 10);
                HieShots.body(sink, -ex, -ey, -ez);
                double far = d(move, 3, 1.6);
                HieShots.body(sink, -ex, -ey, far - ez);
                // as client/soru/SoruFx.strand places it: from the chest (0.72 of a 1.8 body up) to the third-person hand (SoruFx.hand:
                // 0.75 ahead of the eyes, 0.33 to the right, 0.3 down)
                SoruArt.soulStrand(sink, -ex, 1.8 * 0.72 - ey, far - ez, -0.33 - ex, 1.62 - 0.3 - ey, 0.75 - ez, pull, age, 4);
            }
            case "sstrike" -> {
                // sstrike:prometheus(1/0):t[:distance]: a homie's own strike as client/soru/SoruFx draws it (SoruFx.lunge, SoruFx.strike):
                // the owner at the origin facing +z, a foe `distance` ahead; the homie lunging out of its anchor in its attack model, then
                // Prometheus's spit (UoFire.fireball for SPIT_TICKS, then UoFire.explosion 1.0) or Zeus's bolt (ConquerorStorm.between, purple)
                boolean prom = d(move, 1, 1) > 0;
                double t = d(move, 2, 9);
                double dist = d(move, 3, 6);
                double age = 1000 + t;
                HieShots.body(sink, -ex, -ey, -ez);
                HieShots.body(sink, -ex, -ey, dist - ez);
                double[] foe = {0, 1.08, dist};
                double[] at = new double[3];
                for (int k = 0; k < 2; k++) {
                    boolean right = k == 0;
                    boolean striking = right == prom;
                    SoruRules.anchor(0, 0, 0, 0, right, striking ? 1.0 : 0.0, at);
                    if (striking) {
                        double dx = foe[0] - at[0];
                        double dy = foe[1] - at[1];
                        double dz = foe[2] - at[2];
                        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        double out = SoruRules.lunge(l) * SoruRules.lungeAt(t);
                        at[0] += dx / l * out;
                        at[1] += dy / l * out;
                        at[2] += dz / l * out;
                    }
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = at[0] - ex;
                    pose.y = at[1] - ey;
                    pose.z = at[2] - ez;
                    pose.age = age;
                    pose.seed = 5;
                    pose.scale = (right ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * (striking ? SoruRules.ENRAGED_GROWTH : 1.0);
                    pose.pop = striking && t < 8 ? 1.0 - t / 8.0 : 0.0;
                    SoruArt.idle(pose, right, age);
                    if (striking) {
                        double tx = foe[0] - at[0];
                        double ty = foe[1] - at[1];
                        double tz = foe[2] - at[2];
                        pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                        pose.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-ty, Math.sqrt(tx * tx + tz * tz)))));
                        pose.gazeX = 0;
                        pose.gazeY = 0;
                        pose.flare = 1;
                        pose.fury = 1;
                    }
                    String form = right ? (striking ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.PROMETHEUS_CALM)
                        : (striking ? HomieRig.ZEUS_ENRAGED : HomieRig.ZEUS_CALM);
                    HomieRig.Form f = model().form(form);
                    homie(sink, f, pose);
                    if (!striking || t < SoruRules.STRIKE_AT) {
                        continue;
                    }
                    // the strike leaves from where the mouth was at STRIKE_AT (SoruFx.strike reads the mouth as last drawn then)
                    double[] m = new double[6];
                    SoruArt.Pose then = new SoruArt.Pose();
                    double[] home = new double[3];
                    SoruRules.anchor(0, 0, 0, 0, right, 1.0, home);
                    double hx = foe[0] - home[0];
                    double hy = foe[1] - home[1];
                    double hz = foe[2] - home[2];
                    double hl = Math.sqrt(hx * hx + hy * hy + hz * hz);
                    double o = SoruRules.lunge(hl);
                    then.x = home[0] + hx / hl * o - ex;
                    then.y = home[1] + hy / hl * o - ey;
                    then.z = home[2] + hz / hl * o - ez;
                    then.scale = pose.scale;
                    then.yaw = Math.toDegrees(Math.atan2(-hx, hz));
                    then.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-hy, Math.sqrt(hx * hx + hz * hz)))));
                    SoruArt.mouth(f, then, m);
                    double a = t - SoruRules.STRIKE_AT;
                    double fx2 = foe[0] - ex;
                    double fy2 = foe[1] - ey;
                    double fz2 = foe[2] - ez;
                    if (right) {
                        double spit = 5.0;
                        if (a < spit) {
                            double u = a / spit;
                            double vx = fx2 - m[0];
                            double vy = fy2 - m[1];
                            double vz = fz2 - m[2];
                            com.hexhaki.piece.dragon.UoFire.fireball(sink, m[0] + vx * u, m[1] + vy * u, m[2] + vz * u, vx, vy, vz, 0.35, a,
                                Math.sqrt(vx * vx + vy * vy + vz * vz) * u, false, 13);
                        } else {
                            com.hexhaki.piece.dragon.UoFire.explosion(sink, fx2, fy2, fz2, 1.0, a - spit, 13);
                        }
                    } else {
                        java.util.List<com.hexhaki.piece.haki.Bolt> bolts = new java.util.ArrayList<>(com.hexhaki.piece.haki.ConquerorStorm
                            .between(new double[3], new double[] {fx2 - m[0], fy2 - m[1], fz2 - m[2]}, 1.15, 0.0F, 17L));
                        bolts.replaceAll(b -> b.tinted(0x7A1CE8));
                        com.hexhaki.piece.haki.BoltPainter.point(bolts);
                        com.hexhaki.piece.haki.BoltMesh.light(0.4, 0.8, 0.3);
                        com.hexhaki.piece.haki.BoltMesh.Frame frame = com.hexhaki.piece.haki.BoltMesh.Frame.at(m[0], m[1], m[2]);
                        for (com.hexhaki.piece.haki.Bolt bolt : bolts) {
                            com.hexhaki.piece.haki.BoltMesh.build(bolt, frame, a, 0.002, (glow, xyz, argb) -> {
                                if (!glow) {
                                    sink.quad(xyz, argb); // the solid tubes (the game adds the glow over them)
                                }
                            });
                        }
                    }
                }
            }
            case "sblitz" -> {
                // 5.3.1: Heavenly Feuer Blitz as client/soru/SoruFx draws it, its foot `dist` ahead of the owner (at the origin facing +z):
                // sblitz:t[:dist[:burst]] t ticks into the move (the flight there, then the storm), a bolt's fire burst `burst` ticks old
                double t = d(move, 1, 40);
                double dist = d(move, 2, 16);
                double age = 1000 + t;
                HieShots.body(sink, -ex, -ey, -ez);
                double[] foot = {0, 0, dist};
                double storm = t - SoruRules.BLITZ_FLY;
                double strength = SoruRules.blitzStrength(storm);
                SoruArt.firestorm(sink, foot[0] - ex, foot[1] - ey, foot[2] - ez, SoruRules.BLITZ_RADIUS, SoruRules.BLITZ_TALL, storm, strength, 7);
                double burst = d(move, 3, -1); // a bolt's fire burst `burst` ticks old, on the ground in the storm (the bolt itself is particles)
                if (burst >= 0) {
                    com.hexhaki.piece.dragon.UoFire.explosion(sink, 3.0 - ex, -ey, dist - 2.0 - ez, 1.3, burst, 3);
                }
                double[] home = new double[3];
                for (int k = 0; k < 2; k++) {
                    boolean prometheus = k == 0;
                    double[] seat = new double[3];
                    SoruRules.blitzSeat(foot[0], foot[1], foot[2], Math.max(0, storm), prometheus, seat);
                    SoruRules.anchor(0, 0, 0, 0, prometheus, 0.0, home);
                    double f = SoruRules.blitzFlight(t);
                    double[] at = {home[0] + (seat[0] - home[0]) * f, home[1] + (seat[1] - home[1]) * f + Math.sin(Math.PI * f) * 2.0,
                        home[2] + (seat[2] - home[2]) * f};
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = at[0] - ex;
                    pose.y = at[1] - ey;
                    pose.z = at[2] - ez;
                    pose.age = age;
                    pose.seed = 5;
                    SoruArt.idle(pose, prometheus, age);
                    pose.scale = (prometheus ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * SoruRules.ENRAGED_GROWTH
                        * (1.0 + (SoruRules.BLITZ_GROW - 1.0) * f);
                    // both look back at their owner (Zeus down from over the funnel)
                    double tx = 0 - at[0];
                    double tz = 0 - at[2];
                    pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                    pose.pitch = prometheus ? 0.0 : 25.0;
                    pose.fury = 1.0;
                    pose.flare = 1.0;
                    homie(sink, model().form(prometheus ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.ZEUS_ENRAGED), pose);
                    if (prometheus) {
                        SoruArt.sunAura(sink, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, pose.scale * 1.9, 0.5 + 0.5 * strength, age, 5);
                    }
                }
            }
            case "sride" -> {
                // 5.3.0: Thundercloud Rider as client/soru/SoruFx draws it: the rider hovering soru/SoruRules.RIDE_HOVER over the ground at
                // the origin facing +z, Zeus swollen under the feet: sride:grow[:speed:turn:up] (grow 0 to 1 into the ride; the flight
                // blocks a tick ahead, degrees a tick turning, blocks a tick up: his lean, bank, squash and wake)
                double grow = d(move, 1, 1);
                double speed = d(move, 2, 0);
                double turn = d(move, 3, 0);
                double up = d(move, 4, 0);
                double age = 1000 + d(move, 5, 0);
                double hover = SoruRules.RIDE_HOVER * grow;
                HieShots.body(sink, -ex, hover - ey, -ez);
                SoruArt.Pose zp = new SoruArt.Pose();
                double[] zeus = new double[3];
                SoruRules.anchor(0, hover, 0, 0, false, 0.0, zeus);
                // as client/soru/SoruFx wants him (swooping in from the side, low): the spring's lag left out
                double[] at = {zeus[0] * (1 - grow) * 1.4, hover - SoruRules.rideDrop(grow), zeus[2] * (1 - grow) * 1.4};
                zp.x = at[0] - ex;
                zp.y = at[1] - ey;
                zp.z = at[2] - ez;
                zp.age = age;
                zp.seed = 5;
                SoruArt.idle(zp, false, age);
                zp.scale = SoruRules.ZEUS_SCALE * SoruRules.rideScale(grow);
                zp.pitch = SoruRules.rideLean(speed) * grow;
                zp.roll = SoruRules.rideBank(turn) * grow;
                zp.squash = zp.squash * (1 - grow) + (SoruRules.rideSquash(up) + 0.05 * Math.sin(age * 0.21)) * grow;
                double v = Math.sqrt(speed * speed + up * up);
                zp.jiggle = Math.max(zp.jiggle, (0.5 + Math.min(0.5, v * 1.2)) * grow);
                zp.gazeY = 0.3 * grow;
                homie(sink, model().form(HomieRig.ZEUS_CALM), zp);
                if (v > 0.08) {
                    SoruArt.cloudWake(sink, zp.x, zp.y, zp.z, 0, up, speed, zp.scale, age, 5);
                }
                double[] prom = new double[3];
                SoruRules.anchor(0, hover, 0, 0, true, 0.0, prom);
                SoruArt.Pose pp = new SoruArt.Pose();
                pp.x = prom[0] - ex;
                pp.y = prom[1] - ey;
                pp.z = prom[2] - ez;
                pp.age = age;
                pp.seed = 5;
                pp.scale = SoruRules.PROMETHEUS_SCALE;
                SoruArt.idle(pp, true, age);
                homie(sink, model().form(HomieRig.PROMETHEUS_CALM), pp);
            }
            case "sheaven" -> {
                // 5.2.9: Heavenly Fire as client/soru/SoruFx draws it, the owner at the origin facing +z, the target `dist` ahead on the
                // ground: sheaven:0:t[:dist] Prometheus rising and swelling over the head (t 0 to 24), sheaven:1:u[:dist] hurled (u 0 to 1 of
                // the flight), sheaven:2:age[:dist] the blast `age` ticks old and Prometheus on his way home (3: the burning ground alone)
                int stage = (int) d(move, 1, 0);
                double t = d(move, 2, 10);
                double dist = d(move, 3, 20);
                double age = 1000 + t;
                HieShots.body(sink, -ex, -ey, -ez);
                double[] home = new double[3];
                SoruRules.heavenHome(0, 1.62, 0, 0, home);
                double[] to = {0, 0, dist};
                double[] zeus = new double[3];
                SoruRules.anchor(0, 0, 0, 0, false, 0.0, zeus);
                SoruArt.Pose zp = new SoruArt.Pose();
                zp.x = zeus[0] - ex;
                zp.y = zeus[1] - ey;
                zp.z = zeus[2] - ez;
                zp.age = age;
                zp.seed = 5;
                zp.scale = SoruRules.ZEUS_SCALE;
                SoruArt.idle(zp, false, age);
                homie(sink, model().form(HomieRig.ZEUS_CALM), zp);
                double body = 1.9;
                if (stage == 0) {
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = home[0] - ex;
                    pose.y = home[1] - ey;
                    pose.z = home[2] - ez;
                    pose.age = age;
                    pose.seed = 5;
                    pose.scale = SoruRules.PROMETHEUS_SCALE * SoruRules.heavenSwell(t);
                    pose.pop = t < 8 ? 1.0 - t / 8.0 : 0.0;
                    SoruArt.idle(pose, true, age);
                    double tx = 0 - home[0];
                    double ty = 1.62 - home[1];
                    double tz = 22 - home[2];
                    pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                    pose.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-ty, Math.sqrt(tx * tx + tz * tz)))));
                    pose.gazeX = 0;
                    pose.gazeY = 0;
                    pose.fury = 1;
                    pose.flare = 1;
                    homie(sink, model().form(HomieRig.PROMETHEUS_ENRAGED), pose);
                    SoruArt.sunAura(sink, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, pose.scale * body, Math.min(1.0, t / SoruRules.HEAVEN_RISE),
                        age, 5);
                } else if (stage == 1) {
                    double u = t;
                    double dx = to[0] - home[0];
                    double dy = to[1] - home[1];
                    double dz = to[2] - home[2];
                    double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    int ticks = SoruRules.heavenFlight(distance);
                    double a = SoruRules.heavenAlong(u);
                    double a2 = SoruRules.heavenAlong(Math.min(1.0, u + 0.05));
                    double lift = SoruRules.heavenBow(u, distance);
                    double lift2 = SoruRules.heavenBow(Math.min(1.0, u + 0.05), distance);
                    double x = home[0] + dx * a;
                    double y = home[1] + dy * a + lift;
                    double z = home[2] + dz * a;
                    double vx = dx * (a2 - a);
                    double vy = dy * (a2 - a) + lift2 - lift;
                    double vz = dz * (a2 - a);
                    double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
                    double ux = vx / vl;
                    double uy = vy / vl;
                    double uz = vz / vl;
                    double scale = SoruRules.PROMETHEUS_SCALE * SoruRules.heavenSwell(SoruRules.HEAVEN_RISE + 1);
                    double radius = scale * body;
                    SoruArt.sunTrail(sink, x - ex, y - ey, z - ez, ux, uy, uz, radius, distance * a, age, 9);
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = x - ex;
                    pose.y = y - ey;
                    pose.z = z - ez;
                    pose.age = age;
                    pose.seed = 9;
                    pose.scale = scale;
                    pose.yaw = Math.toDegrees(Math.atan2(-ux, uz));
                    pose.pitch = Math.max(-60.0, Math.min(60.0, Math.toDegrees(Math.atan2(-uy, Math.sqrt(ux * ux + uz * uz)))));
                    pose.fury = 1;
                    pose.flare = 1;
                    homie(sink, model().form(HomieRig.PROMETHEUS_ENRAGED), pose);
                    SoruArt.sunAura(sink, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, radius, 1.0, age, 9);
                } else {
                    if (stage == 2) {
                        com.hexhaki.piece.dragon.UoFire.bomb(sink, to[0] - ex, to[1] - ey, to[2] - ez, SoruRules.HEAVEN_BOMB, t, 11);
                    }
                    SoruArt.burningGround(sink, to[0] - ex, to[1] - ey, to[2] - ez, SoruRules.HEAVEN_BURN_RADIUS, t, SoruRules.HEAVEN_BURN, 11,
                        null);
                    double[] anchor = new double[3];
                    SoruRules.anchor(0, 0, 0, 0, true, 0.0, anchor);
                    double k = SoruRules.heavenHomeAt(t);
                    if (t <= SoruRules.HEAVEN_HOME + 4) {
                        SoruArt.Pose pose = new SoruArt.Pose();
                        pose.x = to[0] + (anchor[0] - to[0]) * k - ex;
                        pose.y = to[1] + (anchor[1] - to[1]) * k + Math.sin(Math.PI * k) * 2.0 - ey;
                        pose.z = to[2] + (anchor[2] - to[2]) * k - ez;
                        pose.age = age;
                        pose.seed = 5;
                        pose.scale = SoruRules.PROMETHEUS_SCALE;
                        pose.pop = t < 8 ? 1.0 - t / 8.0 : 0.0;
                        SoruArt.idle(pose, true, age);
                        homie(sink, model().form(HomieRig.PROMETHEUS_CALM), pose);
                    }
                }
            }
            case "sflight" -> {
                double u = d(move, 1, 0.5);
                double age = d(move, 2, 10);
                HieShots.body(sink, -ex, -ey, -ez);
                SoruArt.soulFlight(sink, -0.2 - ex, 1.25 - ey, 3.0 - ez, -ex, 1.2 - ey, -ez, u, age, 4);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
