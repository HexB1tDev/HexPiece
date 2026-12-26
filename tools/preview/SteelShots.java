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
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.server.SupaMoves;
import com.hexhaki.piece.style.StyleShow;
import com.hexhaki.piece.supa.SupaArt;
import com.hexhaki.piece.supa.SupaPace;
import com.hexhaki.piece.supa.SupaRig;
import com.hexhaki.piece.supa.SupaSteel;

/**
 * The Supa Supa no Mi's moves whole ({@link MoveScene}), the blades on the user's own limbs: {@code SteelShots MOVE …}, MOVE one of claws,
 * slash, charged, spar, saw, drill, skate, spider, daisy, back, whirl; near-CLIP-TICK-MASK a moment close by, the eye going round it.
 */
public final class SteelShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, SteelShots::new);
    }

    private static final int GRASS = 0x7FA05A;
    private static final int[] GROUND = new int[QuakeArt.BLOW_SLABS * 2];

    static {
        java.util.Arrays.fill(GROUND, GRASS);
    }

    static final int ARMS = 1;
    static final int CLAWS = 2;
    static final int DRILLS = 4;
    static final int SKATES = 8;
    static final int STEEL = 16;
    private int mask;
    private double grown = 1.0;
    private double skin;
    private double size = 1.0;
    private double heat;

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private void act(String clip, double ticks, int blades) {
        this.clip = "supa_" + clip;
        this.tick = ticks;
        this.mask = blades;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static int marine(int k) {
        return 1 + k % 2;
    }

    @Override
    void set(String move, int t) {
        switch (move) {
            case "claws" -> {
                int k = Math.min(3, t / 6);
                this.act("claw_" + (k + 1), t - k * 6, CLAWS);
                this.grown = clamp(t * 0.3);
                this.look(-4.0, 2.4, -0.6, 0.0, 1.3, 1.6, 58.0);
                People.Body b = this.somebody(0.0, 2.3, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 21, 0.6, 0.3);
            }
            case "slash" -> {
                boolean second = t >= 8;
                this.act(second ? "slash_l" : "slash_r", second ? t - 8 : t, ARMS);
                this.grown = clamp(t * 0.3);
                this.look(-6.2, 3.1, -1.4, 0.0, 1.2, 4.3, 60.0);
                People.Body b = this.somebody(0.0, 9.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 14, 0.4, 0.2);
            }
            case "charged" -> {
                boolean let = t >= 36;
                this.act(let ? "release" : "draw", let ? t - 36 : t, ARMS);
                this.grown = clamp(t * 0.3);
                double c = clamp((let ? 30 : t - 5) / 30.0);
                this.size = 1.0 + 0.66 * (let ? Math.max(0.0, 1.0 - 0.14 * (t - 36)) : c);
                this.heat = 0.22 * c * (let ? 0.0 : 1.0);
                this.look(-6.2, 3.1, -1.4, 0.0, 1.2, 4.3, 60.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody(1.6 * (k - 1), 9.0 + k, "marine_" + marine(k), 180.0);
                    thrown(b, 0.3 * (k - 1), 1.0, t - 43, 0.6, 0.3);
                }
            }
            case "spar" -> {
                this.act("spar", t, ARMS);
                this.grown = clamp(t * 0.3);
                this.look(-6.2, 3.1, -1.4, 0.0, 1.2, 4.3, 60.0);
                People.Body b = this.somebody(0.0, 9.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 18, 0.1, 0.4);
            }
            case "saw" -> {
                this.act("spar", t, ARMS);
                this.grown = clamp(t * 0.3);
                this.look(-6.0, 3.0, 3.0, 0.0, 1.2, 7.6, 58.0);
                for (int k = 0; k < 3; k++) {
                    double a = 0.6 + 2.1 * k;
                    double in = 3.6 - 2.4 * clamp((t - 10) / 12.0);
                    People.Body b = this.somebody(Math.sin(a) * in, 8.7 + Math.cos(a) * in, "marine_" + marine(k), 180.0);
                    thrown(b, Math.sin(a), Math.cos(a), t - 34, 0.7, 0.4);
                }
            }
            case "drill" -> {
                int ticks = SupaPace.ticks(13.0, SupaPace.DRILL_SPEED, SupaPace.DRILL_WIND);
                this.act(t < ticks ? "drill" : "drill_end", t < ticks ? t : t - ticks, DRILLS);
                this.grown = clamp(t * 0.25);
                this.me[2] = 13.0 * SupaPace.at(t, SupaPace.DRILL_WIND, ticks);
                this.look(-5.2, 2.8, this.me[2] + 0.6, 0.0, 1.1, this.me[2] + 2.2, 58.0);
                People.Body b = this.somebody(0.0, Math.max(6.0, this.me[2] + 2.2), "marine_1", 180.0);
                b.y = this.me[2] > 3.8 ? 0.1 : 0.0;
                if (t > ticks + 2) {
                    b.z = 15.2;
                    thrown(b, 0.0, 1.0, t - ticks - 2, 1.0, 0.4);
                }
            }
            case "skate" -> {
                boolean spin = t >= 22 && t < 40;
                this.act(spin ? "spin" : "skate", spin ? t - 22 : t % 40, spin ? SKATES | ARMS : SKATES);
                this.grown = clamp(t * 0.3);
                this.me[2] = 0.55 * Math.min(t, 26) + 0.2 * Math.max(0, t - 26);
                this.look(-5.0, 2.6, this.me[2] - 0.6, 0.0, 1.0, this.me[2] + 2.4, 58.0);
                People.Body b = this.somebody(0.0, 22.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 31, 0.6, 0.3);
            }
            case "spider" -> {
                boolean let = t >= 26;
                this.act(let ? "burst" : "spider", let ? t - 26 : t, let ? ARMS : 0);
                this.grown = clamp((t - 26) * 0.3);
                this.skin = t < 31 ? clamp(t * 0.115) : clamp(1.0 - (t - 31) * 0.14);
                this.look(-5.0, 3.0, 4.4, 0.0, 1.1, 0.0, 58.0);
                for (int k = 0; k < 4; k++) {
                    double a = 0.7 + 1.57 * k;
                    People.Body b = this.somebody(Math.sin(a) * 2.6, Math.cos(a) * 2.6, "marine_" + marine(k), 180.0 - Math.toDegrees(a));
                    thrown(b, Math.sin(a), Math.cos(a), t - 30, 0.7, 0.4);
                }
            }
            case "daisy", "back" -> {
                int ticks = SupaPace.ticks(11.5, SupaPace.DAISY_SPEED, SupaPace.DAISY_WIND);
                int through = SupaPace.when(8.0 / 11.5, SupaPace.DAISY_WIND, ticks);
                this.act(t < through - 1 ? "daisy" : "daisy_cut", t < through - 1 ? t : t - through + 1, ARMS);
                this.grown = clamp(t * 0.3);
                this.me[2] = 11.5 * SupaPace.at(t, SupaPace.DAISY_WIND, ticks);
                this.look(-5.2, 2.6, 11.4, 0.0, 1.2, 8.4, 60.0);
                int opens = through + 10;
                if (move.equals("back")) {
                    int again = 12;
                    int back = SupaPace.ticks(7.0, SupaPace.DAISY_SPEED, SupaPace.DAISY_WIND);
                    if (t >= again) {
                        this.act("daisy_back", t - again, ARMS);
                        this.me[2] = 11.5 - 7.0 * SupaPace.at(t - again, SupaPace.DAISY_WIND, back);
                    }
                    opens = again + 5 + 10;
                }
                People.Body b = this.somebody(0.0, 8.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - opens, 0.2, 0.5);
            }
            case "whirl" -> {
                this.act("break", t, ARMS);
                this.grown = clamp(t * 0.3);
                this.look(-6.0, 4.4, 5.4, 0.0, 1.0, 0.0, 58.0);
                for (int k = 0; k < 4; k++) {
                    double a = 0.7 + 1.57 * k + 0.05 * Math.max(0, Math.min(25, t - 6));
                    double r = 3.6 - 1.3 * clamp((t - 6) / 12.0);
                    People.Body b = this.somebody(Math.sin(a) * r, Math.cos(a) * r, "marine_" + marine(k), 180.0 - Math.toDegrees(a));
                    thrown(b, Math.sin(a), Math.cos(a), t - 31, 0.7, 0.4);
                }
            }
            case "bore" -> {
                this.act("drill", 8 + t, DRILLS);
                this.look(-3.8, 2.2, 3.6, 0.0, 1.1, 1.0, 54.0);
            }
            case "own", "ownwhirl" -> {
                this.act(move.equals("own") ? "drill" : "break", t, 0);
                this.gone = true;
                this.look(0.0, 1.62, 0.0, 0.0, 1.5, 6.0, 70.0);
                this.somebody(0.0, 6.0, "marine_1", 180.0);
            }
            default -> {
                // near-CLIP-TICK-MASK: one moment of a clip close by, t turning the eye round it by so many degrees
                String[] m = move.split("-");
                this.act(m[1], Double.parseDouble(m[2]), Integer.parseInt(m[3]) & 15);
                this.skin = (Integer.parseInt(m[3]) & STEEL) != 0 ? 1.0 : 0.0;
                double a = Math.toRadians(t);
                this.look(Math.sin(a) * 3.6, 1.9, Math.cos(a) * 3.6, 0.0, 1.05, 0.0, 50.0);
            }
        }
    }

    /** The blades on the user's limbs and the trails of their edges. */
    private void blades(People.Canvas to) {
        float[][] pose = StylePoser.sample(this.clip, (float) this.tick);
        StyleShow.Place place = new StyleShow.Place(this.me[0] - this.eye[0], this.me[1] - this.eye[1], this.me[2] - this.eye[2], Math.toRadians(this.myYaw));
        SupaSteel.Frame f = new SupaSteel.Frame();
        for (int k = 0; k < 3; k++) {
            f.view[k] = to.right[k];
            f.view[3 + k] = to.up[k];
            f.view[6 + k] = -to.ahead[k];
        }
        f.heat = this.heat;
        SupaSteel.Plates out = (xyz, nrm, argb) -> {
            double[][] p = new double[4][3];
            int[] rgb = new int[3];
            for (int k = 0; k < 4; k++) {
                for (int c = 0; c < 3; c++) {
                    p[k][c] = xyz[k * 3 + c] + this.eye[c];
                    rgb[c] += argb[k] >> 16 - 8 * c & 255;
                }
            }
            if (argb[0] >>> 24 == 255) {
                to.quad(p, null, null, rgb[0] / 4 << 16 | rgb[1] / 4 << 8 | rgb[2] / 4, false);
            } else {
                this.sink.quad(xyz, argb);
            }
        };
        if (this.skin > 0.0) {
            f.heat = 0.0;
            for (int part = 0; part < SupaSteel.BOXES.length; part++) {
                SupaShots.skin(out, f, pose, place, part, this.skin);
            }
            f.heat = this.heat;
        }
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            if ((this.mask & 7) != 0) {
                SupaRig.frame(pose, false, right, place, f);
                double g = SupaArt.spring(this.grown);
                SupaSteel.sleeve(out, f, g, false);
                if ((this.mask & ARMS) != 0) {
                    SupaSteel.blade(out, f, SupaSteel.ARM, SupaSteel.ARM_MOUNT, g, right ? this.size : 1.0);
                }
                if ((this.mask & CLAWS) != 0) {
                    SupaSteel.claws(out, f, g, false);
                }
                if ((this.mask & DRILLS) != 0) {
                    SupaSteel.drill(out, f, this.tick * SupaSteel.DRILL_SPIN * (right ? 1 : -1), g, false);
                }
            }
            if ((this.mask & SKATES) != 0) {
                SupaRig.frame(pose, true, right, place, f);
                SupaSteel.blade(out, f, SupaSteel.SKATE, SupaSteel.SKATE_MOUNT, SupaArt.spring(this.grown), 1.0);
            }
            SupaArt.Cut cut = SupaArt.cut(this.clip);
            if (cut != null && (cut.sides() & (right ? 1 : 2)) != 0) {
                String clip = this.clip;
                SupaArt.trail(this.sink, s -> StylePoser.sample(clip, (float) s), cut, this.tick, right, place, 0.0, 1.0);
            }
        }
    }

    private void gash(double x, double y, double z, double angle, double length, double t, int seed) {
        SupaArt.gash(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], angle, length * 1.15, 0.055 + 0.05 * length, t, SupaArt.GASH_LIFE, 0.0);
        SupaArt.sparks(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], 0, 0.2, 1, 0.6, t, seed);
    }

    private void slash(double from, double t, double scale, double tilt, boolean cross, double range) {
        double last = range / SupaMoves.SLASH_SPEED;
        if (t < 0.0 || t > last + 4.0) {
            return;
        }
        double z = from + 1.7 * Math.min(t, last + (t - last) * 0.4);
        double show = t < last ? 1.0 : 1.0 - (t - last) / 4.0;
        if (cross) {
            SupaArt.crossed(this.sink, -this.eye[0], 1.2 - this.eye[1], z - this.eye[2], 0, 0, 1, 0.08 * t, scale, t, show, 0.0);
        } else {
            SupaArt.crescent(this.sink, -this.eye[0], 1.2 - this.eye[1], z - this.eye[2], 0, 0, 1, tilt, scale, t, show, 0.0);
        }
    }

    private void blades(double x, double y, double z, double reach, int count, double t, int seed, boolean ground) {
        if (t < 0.0) {
            return;
        }
        SupaArt.burst(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], reach, count, t, 0.0, seed);
        if (ground) {
            QuakeArt.blow(this.sink, x - this.eye[0], -this.eye[1], z - this.eye[2], 0.42 * reach, 0.7, t, seed, null, GROUND);
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        this.blades(to);
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "claws" -> {
                this.gash(0, 1.1, 2.1, -0.9, 1.0, t - 2, 1);
                this.gash(0, 1.1, 2.1, 0.9, 1.0, t - 8, 2);
                this.gash(0, 1.1, 2.1, 1.4, 1.0, t - 14, 3);
                this.gash(0, 1.1, 2.1, 0.1, 1.15, t - 21, 4);
            }
            case "slash" -> {
                this.slash(0.9, t - 2, 1.0, 0.5, false, 24.0);
                this.slash(0.9, t - 10, 1.0, -0.5, false, 24.0);
                this.gash(0, 1.1, 8.8, 0.5, 1.1, t - 7, 2);
            }
            case "charged" -> {
                this.slash(0.9, t - 38, 2.6, 0.2, false, 38.0);
                this.gash(0, 1.1, 9.8, 0.2, 1.7, t - 43, 2);
            }
            case "spar" -> {
                this.slash(0.9, t - 5, 1.7, 0.0, true, 20.0);
                if (t >= 10) {
                    SupaArt.brand(this.sink, -ex, 1.0 - ey, 8.9 - ez, 0.9, 8, t - 10, 0.0, 3);
                }
            }
            case "saw" -> {
                if (t < 10) {
                    this.slash(0.9, t - 5, 1.7, 0.0, true, 20.0);
                } else if (t < 34) {
                    double age = t - 10;
                    SupaArt.saw(this.sink, -ex, 1.3 - ey, 8.7 - ez, 0, 0, 1, 2.5, Math.PI / 4 + age * 0.95, Math.min(1.0, 0.6 + age * 0.15), 0.0, 5);
                    this.gash(0.5, 1.1, 8.4, age, 1.0, age % 4, t / 4);
                }
                this.blades(0, 1.3, 8.7, 4.3, 10, t - 34, 5, false);
            }
            case "drill" -> {
                int ticks = SupaPace.ticks(13.0, SupaPace.DRILL_SPEED, SupaPace.DRILL_WIND);
                double show = SupaArt.smooth(3, 5.5, t) * (1.0 - SupaArt.smooth(ticks, ticks + 4.0, t));
                SupaArt.bore(this.sink, -ex, 1.05 - ey, this.me[2] + SupaArt.POINT - ez, 0, 0, 1, t, show, 0.0, 3);
                if (this.me[2] > 3.8 && t < ticks) {
                    this.gash(0, 1.1, this.me[2] + 2.0, t * 0.9, 0.85, t % 3, t / 3);
                }
                SupaArt.thrust(this.sink, -ex, 1.0 - ey, 15.0 - ez, 0, 0, 1, 1.15, t - ticks - 2, 0.0, 4);
                this.gash(0, 1.0, 15.0, 0.3, 1.2, t - ticks - 2, 4);
            }
            case "skate" -> {
                for (int k = Math.max(4, t - 4); k <= t; k++) {
                    if (k % 2 == 0) {
                        double z = 0.55 * Math.min(k, 26) + 0.2 * Math.max(0, k - 26);
                        SupaArt.spray(this.sink, (k % 4 == 0 ? -0.16 : 0.16) - ex, -ey, z - 0.3 - ez, 0, 1, 0.4, t - k, k * 31);
                    }
                }
                this.slash(15.2, t - 26, 2.1, 0.12, false, 18.0);
                this.gash(0, 1.1, 21.8, 0.12, 1.4, t - 30, 3);
            }
            case "spider" -> this.blades(0, 1.0, 0, 5.6, 14, t - 30, 3, true);
            case "daisy", "back" -> {
                int ticks = SupaPace.ticks(11.5, SupaPace.DAISY_SPEED, SupaPace.DAISY_WIND);
                int through = SupaPace.when(8.0 / 11.5, SupaPace.DAISY_WIND, ticks);
                double show = SupaArt.smooth(2, 3.5, t) * (1.0 - SupaArt.smooth(ticks + 1, ticks + 7.0, t));
                double far = 11.5 * SupaPace.at(t, SupaPace.DAISY_WIND, ticks);
                SupaArt.pass(this.sink, -ex, 1.05 - ey, -ez, -ex, 1.05 - ey, far - ez, show, 0.0, 3);
                boolean back = move.equals("back") && t >= 17;
                if (back) {
                    SupaArt.bloom(this.sink, -ex, 1.0 - ey, 8.0 - ez, 1.1 * 1.35, 10, t - 17, 0.0, 3);
                } else if (t >= through) {
                    SupaArt.bloom(this.sink, -ex, 1.0 - ey, 8.0 - ez, 1.1, 10, t - through, 0.0, 3);
                }
                if (move.equals("back") && t >= 14) {
                    int over = 12 + SupaPace.ticks(7.0, SupaPace.DAISY_SPEED, SupaPace.DAISY_WIND);
                    SupaArt.pass(this.sink, -ex, 1.05 - ey, 11.5 - ez, -ex, 1.05 - ey, this.me[2] - ez, 1.0 - SupaArt.smooth(over + 1, over + 7.0, t), 0.0, 5);
                }
            }
            case "whirl" -> {
                SupaArt.whirl(this.sink, -ex, 1.15 - ey, -ez, SupaMoves.BREAK_REACH, t * SupaArt.WHIRLS, SupaArt.whirling(t), t, 0.0, 3, 1.0);
                this.blades(0, 1.0, 0, 5.4, 14, t - 31, 3, true);
            }
            case "bore" -> SupaArt.bore(this.sink, -ex, 1.05 - ey, SupaArt.POINT - ez, 0, 0, 1, 8 + t, 1.0, 0.0, 3);
            case "own" -> SupaArt.bore(this.sink, -ex, 0.9 - ey, SupaArt.POINT + 0.9 - ez, 0, 0, 1, t, 0.8, 0.0, 3);
            case "ownwhirl" -> SupaArt.whirl(this.sink, -ex, 1.15 - ey, -ez, SupaMoves.BREAK_REACH, t * SupaArt.WHIRLS, 1.0, t, 0.0, 3, 0.5);
            default -> {
            }
        }
    }
}
