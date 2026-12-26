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
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.sixpowers.SixArt;
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiArt;
import com.hexhaki.piece.ushi.UshiRules;

/**
 * The Ushi Ushi no Mi, Model: Giraffe's moves whole ({@link MoveScene}), the hybrid drawn from its own model in the game's own pose
 * ({@link KakuBody}): {@code GiraffeShots MOVE …}, MOVE one of the human's shigan, rankyaku, soru, onetwo; grow, shrink (the change); the hybrid's
 * punches, bigan, cannon, sweep, sky, axe, dive.
 */
public final class GiraffeShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, GiraffeShots::new);
    }

    private static final int GRASS = 0x7FA05A;
    private static final int[] GROUND = new int[QuakeArt.BLOW_SLABS * 2];

    static {
        java.util.Arrays.fill(GROUND, GRASS);
    }

    private KakuRig.State state;
    private double size = 1.0;

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    /** The hybrid {@code ticks} into {@code name}, begun at {@code from} seconds of it. */
    private void act(String name, double from, double ticks, boolean mirrored) {
        this.gone = true;
        this.state = new KakuRig.State();
        this.state.seconds = ticks / 20.0;
        this.state.action = name;
        this.state.actionTime = from + ticks / 20.0;
        double over = this.state.actionTime - KakuRig.get().length(name);
        this.state.actionWeight = over <= 0.0 ? 1.0 : Math.max(0.0, 1.0 - over / UshiRules.BLEND_OUT);
        this.state.mirrored = mirrored;
    }

    private void human(String clip, double ticks) {
        this.clip = "ushi_" + clip;
        this.tick = ticks;
    }

    private static int ticks(double seconds) {
        return UshiRules.ticks(seconds);
    }

    // the scripts' own ticks
    private static final int CROSS = UshiRules.JAB_AT + UshiRules.CROSS_GAP;
    private static final int HELD = ticks(UshiRules.CANNON_HOLD);
    private static final int LET = HELD + 28;
    private static final int SHOT = LET + ticks(UshiRules.BIGAN_AT - UshiRules.CANNON_FROM);
    private static final int BACK = 30;
    private static final int OPENED = 3;
    private static final double TOP = 9.0;
    private static final int FALL = 12;

    @Override
    void set(String move, int t) {
        switch (move) {
            case "shigan" -> {
                int k = Math.min(2, t / UshiRules.SHIGAN_BUSY);
                this.human(k % 2 == 0 ? "shigan" : "shigan_l", t - k * UshiRules.SHIGAN_BUSY);
                this.look(-3.6, 1.9, 0.4, 0.1, 1.35, 1.6, 54.0);
                People.Body b = this.somebody(0.0, 2.7, "marine_1", 180.0);
                b.z += 0.12 * Math.max(0, Math.min(3, (t + 4) / UshiRules.SHIGAN_BUSY));
            }
            case "rankyaku" -> {
                boolean second = t >= UshiRules.RANKYAKU_BUSY;
                this.human(second ? "rankyaku_l" : "rankyaku", second ? t - UshiRules.RANKYAKU_BUSY : t);
                this.look(-8.0, 3.4, -2.6, 0.0, 1.2, 4.8, 58.0);
                People.Body b = this.somebody(0.0, 10.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - UshiRules.RANKYAKU_BUSY - UshiRules.RANKYAKU_AT - 4, 0.4, 0.3);
            }
            case "soru" -> {
                boolean second = t >= 9;
                int k = second ? t - 9 : t;
                this.human("soru", k);
                double go = UshiRules.SORU_SPEED * Math.max(0, Math.min(UshiRules.SORU_TICKS, k - UshiRules.SORU_FROM));
                this.me[2] = second ? 8.0 : go;
                this.me[0] = second ? go : 0.0;
                this.myYaw = second ? -90.0 : 0.0;
                this.look(-7.5, 5.0, -3.0, 2.0, 1.0, 5.0, 62.0);
            }
            case "onetwo" -> {
                this.human("one_two", t);
                this.look(-4.4, 2.1, 0.6, 0.0, 1.3, 2.4, 56.0);
                People.Body b = this.somebody(0.0, 2.4, "marine_1", 180.0);
                b.base = null;
                thrown(b, 0.0, 1.0, t - CROSS, 0.6, 0.2);
            }
            case "grow", "shrink" -> {
                boolean out = move.equals("grow");
                this.look(-8.5, 4.2, 7.5, 0.0, 3.1, 0.0, 58.0);
                if (out || t < UshiRules.GROW) {
                    this.gone = true;
                    this.state = new KakuRig.State();
                    this.state.seconds = t / 20.0;
                    this.size = UshiRules.scale(t, out);
                }
                if (out) {
                    for (int k = 0; k < 3; k++) {
                        double a = 0.6 + k * 2.1;
                        People.Body b = this.somebody(Math.sin(a) * 2.2, Math.cos(a) * 2.2, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
                        double go = 0.55 * Math.min(5.0, Math.max(0.0, t)) * 0.8;
                        b.x += Math.sin(a) * go;
                        b.z += Math.cos(a) * go;
                    }
                }
            }
            case "punches" -> {
                this.act(UshiRules.PUNCH, 0.0, t, false);
                this.look(-8.6, 4.2, 1.0, 0.0, 2.8, 2.2, 56.0);
                People.Body b = this.somebody(0.0, 3.9, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - ticks(UshiRules.CROSS_HIT), 0.3, 0.15);
            }
            case "bigan" -> {
                this.act(UshiRules.BIGAN, 0.0, t, false);
                this.look(-10.5, 4.6, 1.4, 0.0, 2.7, 4.4, 56.0);
                People.Body b = this.somebody(0.0, 8.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - ticks(UshiRules.BIGAN_AT) - 1, 0.55, 0.2);
            }
            case "cannon" -> {
                if (t < LET) {
                    this.act(UshiRules.BIGAN, 0.0, Math.min(t, HELD), false);
                    this.state.drawn = FangArt.smooth((t - HELD) / (double) UshiRules.CANNON_FULL);
                } else {
                    this.act(UshiRules.BIGAN, UshiRules.CANNON_FROM, t - LET, false);
                    double s = t - LET;
                    this.state.drawn = s < 3 ? 1.0 - 1.16 * FangArt.smooth(s / 3.0) : -0.16 * (1.0 - FangArt.smooth((s - 3.0) / 11.0));
                }
                this.look(-11.0, 7.4, -2.6, 0.6, 2.2, 8.4, 62.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody((k - 1) * 0.8, 9.0 + k * 3.4, "marine_" + (1 + k % 2), 180.0);
                    thrown(b, 0.25 * (k - 1), 1.0, t - SHOT - 2 - k, 0.9, 0.35);
                }
            }
            case "sweep" -> {
                boolean back = t >= BACK;
                this.act(UshiRules.SWEEP, back ? UshiRules.BACK_FROM : 0.0, back ? t - BACK : t, back);
                this.look(-7.5, 7.6, 13.0, 0.0, 2.2, 1.6, 56.0);
                for (int k = 0; k < 4; k++) {
                    double a = Math.toRadians(-60.0 + 40.0 * k);
                    People.Body b = this.somebody(Math.sin(a) * 4.2, Math.cos(a) * 4.2, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
                    double at = ticks(UshiRules.SWEEP_FROM) + (3 - k) * 2.2;
                    thrown(b, Math.cos(a), -Math.sin(a), t - at, 0.55, 0.22);
                }
            }
            case "sky" -> {
                this.act(UshiRules.SKY, 0.0, t, false);
                this.look(-4.0, 9.5, -8.0, 0.4, 1.8, 9.0, 62.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody(k * 3.4 - 3.4, 13.0 + k % 2, "marine_" + (1 + k % 2), 180.0);
                    thrown(b, 0.0, 1.0, t - ticks(UshiRules.SKY_AT) - 5, 0.4, 0.3);
                }
            }
            case "axe" -> {
                this.act(UshiRules.AXE, 0.0, t, false);
                this.look(-9.5, 5.4, 5.0, 0.0, 2.2, 1.6, 58.0);
                this.crowd(t - ticks(UshiRules.AXE_AT), 2.0);
            }
            case "dive" -> {
                double fall = Math.max(0, t - 4) * UshiRules.DIVE_SPEED;
                boolean down = t >= FALL;
                this.me[1] = down ? 0.0 : Math.max(0.0, TOP - fall);
                this.act(UshiRules.AXE, down ? 0.9 : UshiRules.DIVE_HOLD - 0.3, down ? t - FALL : Math.min(t, 6), false);
                this.look(-13.0, 5.4, 7.0, 0.0, 3.6, 1.6, 62.0);
                this.crowd(t - FALL - 2, 3.4);
            }
            default -> throw new IllegalArgumentException(move);
        }
    }

    private void crowd(double since, double out) {
        for (int k = 0; k < 4; k++) {
            double a = 0.7 + k * 1.57;
            double x = Math.sin(a);
            double z = Math.cos(a);
            People.Body b = this.somebody(x * out, UshiRules.AXE_AHEAD + z * out, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
            thrown(b, x, z, since, 0.4, 0.5);
        }
    }

    private void blade(double[] from, double width, double range, double tilt, double t, int opened, int seed) {
        if (t < 0.0) {
            return;
        }
        double far = Math.min(range, UshiRules.BLADE_SPEED * t);
        double a = Math.toRadians(tilt);
        double w = opened >= 0 && t >= opened ? UshiRules.skyWidth(t - opened) : width;
        double fade = Math.max(0.0, Math.min(1.0, (t - range / UshiRules.BLADE_SPEED) / 4.0));
        double z = from[2] + far - this.eye[2];
        if (width >= UshiRules.SKY_WIDTH) {
            UshiArt.slicer(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], z, 0, 0, 1, -Math.cos(a), Math.sin(a), 0, w, t, fade, false, seed);
        } else {
            SixArt.yoru(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], z, 0, 0, 1, -Math.cos(a), Math.sin(a), 0, w, t, fade, false, seed);
        }
        FangArt.launch(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], from[2] - this.eye[2], 0, 0, 1, width, t, UshiArt.AIR, seed + 1);
        if (opened >= 0) {
            FangArt.launch(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], from[2] + UshiRules.BLADE_SPEED * opened - this.eye[2], 0, 0, 1,
                UshiRules.SKY_OPEN, t - opened, UshiArt.AIR, seed + 3);
        }
        UshiArt.blow(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], from[2] + range - this.eye[2], 0, 0, 1, 0.5 + 0.12 * width, false,
            t - range / UshiRules.BLADE_SPEED, seed + 5);
    }

    private double[] nose(String clip, double time) {
        double[] p = KakuRig.place(KakuRig.get().point(clip, time, "head", KakuRig.NOSE), 0.0, 1.0);
        return new double[] {p[0] + this.me[0] - this.eye[0], p[1] + this.me[1] - this.eye[1], p[2] + this.me[2] - this.eye[2]};
    }

    private void wake(double t, boolean mirrored) {
        double[][] w = KakuRig.get().wake(t, 0.0, mirrored);
        if (w == null) {
            return;
        }
        for (int k = 0; k < 2; k++) {
            for (int i = 0; i < w[k].length; i++) {
                w[k][i] -= this.eye[i % 3];
            }
        }
        UshiArt.swing(this.sink, w[0], w[1], KakuRig.WAKE, w[2][0]);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        if (this.state != null) {
            KakuBody.draw(to, this.state, this.me[0], this.me[1], this.me[2], this.myYaw, this.size);
        }
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "shigan" -> {
                for (int k = 0; k < 3; k++) {
                    UshiArt.blow(this.sink, -ex, 1.3 - ey, 2.4 + 0.12 * k - ez, 0, 0, 1, 0.8, false, t - k * UshiRules.SHIGAN_BUSY - UshiRules.SHIGAN_AT, 3 + k);
                }
            }
            case "rankyaku" -> {
                double[] from = {0.0, UshiRules.RANKYAKU_LAUNCH, UshiRules.RANKYAKU_AHEAD};
                this.blade(from, UshiRules.RANKYAKU_WIDTH, UshiRules.RANKYAKU_RANGE, 0.0, t - UshiRules.RANKYAKU_AT, -1, 5);
                this.blade(from, UshiRules.RANKYAKU_WIDTH, UshiRules.RANKYAKU_RANGE, UshiRules.RANKYAKU_TILT, t - UshiRules.RANKYAKU_BUSY - UshiRules.RANKYAKU_AT,
                    -1, 9);
            }
            case "soru" -> {
                FangArt.burst(this.sink, -ex, -ey, -ez, 0, 1, t, UshiArt.AIR, 4);
                FangArt.burst(this.sink, -ex, -ey, 8.0 - ez, 1, 0, t - 9, UshiArt.AIR, 5);
            }
            case "onetwo" -> {
                UshiArt.blow(this.sink, -ex, 1.35 - ey, 2.1 - ez, 0, 0, 1, 0.8, false, t - UshiRules.JAB_AT, 3);
                UshiArt.blow(this.sink, -ex, 1.35 - ey, 2.1 - ez, 0, 0, 1, 1.25, true, t - CROSS, 4);
            }
            case "grow" -> UshiArt.shift(this.sink, -ex, -ey, -ez, UshiRules.HEIGHT, true, t, 4);
            case "shrink" -> UshiArt.shift(this.sink, -ex, -ey, -ez, UshiRules.HEIGHT, false, t, 4);
            case "punches" -> {
                UshiArt.blow(this.sink, -ex, 1.6 - ey, 3.6 - ez, 0, -0.3, 0.95, 0.8, false, t - UshiRules.jabHit(), 3);
                UshiArt.blow(this.sink, -ex, 1.6 - ey, 3.6 - ez, 0, -0.3, 0.95, 1.25, true, t - ticks(UshiRules.CROSS_HIT), 4);
            }
            case "bigan" -> {
                double[] n = this.nose(UshiRules.BIGAN, UshiRules.BIGAN_AT);
                double age = t - ticks(UshiRules.BIGAN_AT);
                double dy = 1.0 - ey - n[1];
                double dz = 7.8 - ez - n[2];
                double l = Math.hypot(dy, dz);
                UshiArt.bullet(this.sink, n[0], n[1], n[2], 0, dy / l, dz / l, l, UshiRules.BIGAN_HALF, age, 5);
                UshiArt.blow(this.sink, -ex, 1.0 - ey, 7.8 - ez, 0, dy / l, dz / l, 1.25, true, age - 0.5, 6);
            }
            case "cannon" -> {
                if (t >= HELD && t < LET) {
                    double[] p = KakuRig.place(KakuRig.get().point(KakuRig.get().matrices(KakuRig.get().pose(this.state)), "head", KakuRig.NOSE), 0.0, 1.0);
                    UshiArt.charge(this.sink, p[0] - ex, p[1] - ey, p[2] - ez, 0, -0.1, 0.99, UshiRules.cannon(t - HELD), t, 7);
                }
                double[] n = this.nose(UshiRules.BIGAN, UshiRules.BIGAN_AT);
                double dy = -0.12;
                double dz = Math.sqrt(1.0 - dy * dy);
                double range = UshiRules.CANNON_RANGE;
                UshiArt.bullet(this.sink, n[0], n[1], n[2], 0, dy, dz, range, UshiRules.CANNON_HALF, t - SHOT, 5);
                UshiArt.burst(this.sink, n[0], n[1] + dy * range, n[2] + dz * range, 0, dy, dz, UshiRules.CANNON_BURST,
                    t - SHOT - Math.round(UshiArt.flight(range)), 6);
            }
            case "sweep" -> {
                boolean back = t >= BACK;
                this.wake(this.state.actionTime, back);
                int mid = (ticks(UshiRules.SWEEP_FROM) + ticks(UshiRules.SWEEP_TO)) / 2;
                UshiArt.gale(this.sink, -ex, 3.4 - ey, -ez, 0, 1, 1, UshiRules.SWEEP_REACH, t - mid, 5);
                UshiArt.gale(this.sink, -ex, 3.4 - ey, -ez, 0, 1, -1, UshiRules.SWEEP_REACH, t - BACK - mid + ticks(UshiRules.BACK_FROM), 6);
            }
            case "sky" -> {
                double[] h = KakuRig.place(KakuRig.get().point(UshiRules.SKY, UshiRules.SKY_AT, "foot_r", KakuRig.HOOF_R), 0.0, 1.0);
                this.blade(h, UshiRules.SKY_WIDTH, UshiRules.SKY_RANGE, 0.0, t - ticks(UshiRules.SKY_AT), OPENED, 5);
            }
            case "axe" -> UshiArt.heel(this.sink, -ex, -ey, UshiRules.AXE_AHEAD - ez, UshiRules.AXE_RADIUS, t - ticks(UshiRules.AXE_AT), 5, null, GROUND);
            case "dive" -> UshiArt.heel(this.sink, -ex, -ey, UshiRules.AXE_AHEAD - ez, UshiRules.diveRadius(TOP), t - FALL - 2, 5, null, GROUND);
            default -> {
            }
        }
    }
}
