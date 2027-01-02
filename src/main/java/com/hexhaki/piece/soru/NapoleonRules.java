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
package com.hexhaki.piece.soru;

/**
 * 5.3.2: Napoleon, Big Mom's living hat (the Soru Soru no Mi's X; the owner's spec, section 5 and X): his forms, the X's eight steps on
 * one clock, and how big he is. Pure: the server (server/NapoleonServer), the client (client/sword/NapoleonDraw), the clips
 * (tools/soru_anims.py napoleon) and the tests read the same numbers.
 * <p>
 * He is one item (sword/NapoleonItem) whose form is written on it, so his identity and his dye never leave him whatever he turns into:
 * <ul>
 *   <li>{@link #HAT}: worn in the head slot (or carried), the owner's hat model;</li>
 *   <li>{@link #DEPLOY}: X pressed, in the right hand through the eight steps of the spec's transformation (the hat taken off the head,
 *       held up and looked at, his face turning angry, the blade shooting out of his crown with a metallic snap, a start backwards, the
 *       grip taken on his handle, into the Kanabo's stance);</li>
 *   <li>{@link #BLADE}: his longsword, a weapon of the Kanabo category (sword/Katana.NAPOLEON);</li>
 *   <li>{@link #RETRACT}: X again, the blade drawn back into his crown and him set back on the head.</li>
 * </ul>
 */
public final class NapoleonRules {
    public static final int HAT = 0;
    public static final int DEPLOY = 1;
    public static final int BLADE = 2;
    public static final int RETRACT = 3;

    // ------------------------------------------------------------------------------------------------------ the X, hat to blade (ticks)

    /** 1: the right hand goes up to the head; 2: it takes him by his brim over the right ear at {@link #GRAB} and lifts him off, over {@link #LIFT}. */
    public static final int GRAB = 9;
    public static final int LIFT = 4;
    /** 3: he is held up before the face and looked at; 4: his face turns angry at {@link #ANGRY} (his blade form, the brows down). */
    public static final int ANGRY = 22;
    /** 5, 6: the blade shoots out of his crown at {@link #SNAP} with the metallic snap, out in {@link #SHOOT} ticks, overshooting (he is
     * drawn in to his fighting size as it does: {@link #size}). */
    public static final int SNAP = 27;
    public static final int SHOOT = 3;
    /** 7: the start backwards, until {@link #GRIP}; 8: the grip adjusted on his handle until {@link #STANCE}; 9: into the Kanabo's stance. */
    public static final int GRIP = 34;
    public static final int STANCE = 44;
    /** The whole transformation: at its end he is a blade and the Kanabo's own animations take over. */
    public static final int DEPLOY_TICKS = 54;
    /**
     * 5.3.3: at the X's end the Kanabo's
     * stance is started under the clip and the clip let go only {@link #HANDOVER} ticks later, fading over {@link #HANDOVER_FADE}, so
     * the arm is never the game's own for a frame (it was: the clip cleared in one tick while the stance faded in over three, his blade
     * pointing straight ahead out of a hanging fist). The clip holds its last frame {@link #CLIP_HOLD} ticks past the X so it never
     * runs out before it is let go.
     */
    public static final int HANDOVER = 4;
    public static final int HANDOVER_FADE = 3;
    public static final int CLIP_HOLD = 10;

    // ------------------------------------------------------------------------------------------------------ the X again, blade to hat

    /** The blade brought up before him and taken by the brim, drawn back into his crown at {@link #SHEATHE} over {@link #SHOOT} (he grows
     * back to the worn size as it goes), his face calm again at {@link #CALM}; he is lifted onto the head and let go there at {@link #SET};
     * the arm comes down until {@link #RETRACT_TICKS}. */
    public static final int SHEATHE = 7;
    public static final int CALM = 11;
    public static final int SET = 21;
    public static final int RETRACT_TICKS = 28;

    // ------------------------------------------------------------------------------------------------------ his size

    /** Blocks per unit (a pixel of his model) of the hat form while he is a hat (worn, carried, held up in the X): his own size, made
     * round a head of eight pixels: a block and a third from brim to brim. */
    public static final double WORN_SCALE = 1.0 / 16.0;
    /** How far (px) his brims' foot comes down past the top of the head when worn: round the forehead, the eyes clear. */
    public static final double WORN_SINK = 4.0;
    /** Worn, he is this much wider than his model: clear of the skin's own outer layer over the head (half a pixel each way). */
    public static final double WORN_LOOSE = 1.07;
    /** The blade form's hat is the hat form this many times over, its face turned about (the blade form's looks along -z), then leaning
     * {@link #GUARD_TURN} degrees at ({@link #GUARD_X}, {@link #GUARD_Y}) of the blade form (fitted on the two models: their brims,
     * skulls and corners). */
    public static final double GUARD = 0.638;
    public static final double GUARD_TURN = 40.5;
    public static final double GUARD_X = -2.0626;
    public static final double GUARD_Y = 3.3013;
    /** Blocks per unit of the blade form: his point a little over three blocks from the fist, over its own line ({@link #LEAN}), where the
     * cuts are aimed ({@link #TIP}). */
    public static final double SWORD_SCALE = 1.0 / 16.0;
    /** Blocks per unit of the hat form at his guard (the two models: his hat there is {@link #GUARD} of the hat form's size). */
    public static final double HAT_SCALE = SWORD_SCALE * GUARD;
    /** Where the fist holds his handle in the katanas' frame (model px: client/sword/KatanaRenderer.GRIP): the fist's middle. */
    public static final double GRIP_PX = -2.4;
    /** The place on his handle the fist closes round (the blade form's x and y): up under his guard, his pommel out below the hand. */
    public static final double[] GRIP_AT = {-1.0, 1.18};
    /** The way his handle runs out from under him, toward its pommel (the blade form's x and y, of length one). */
    public static final double[] HANDLE = {0.65, -0.76};
    /** Where it comes out from under his brim (the blade form's x and y). */
    public static final double[] UNDER = {-0.6, 1.0};
    /** Where his owner's fist has it, as they see it themselves: closed all round it right under his brim, which rests on the fist as a guard does. */
    public static final double OWN_GRIP_DOWN = 2.6;
    public static final double[] OWN_GRIP_AT = {UNDER[0] + OWN_GRIP_DOWN * HANDLE[0], UNDER[1] + OWN_GRIP_DOWN * HANDLE[1]};
    /**
     * While he is a hat in the hand, the fist holds him by his brim over the right ear, from under it (the hat form's units): the one
     * part of the worn hat the hand reaches (the arm straight up beside the head), never under his middle, where his handle comes out,
     * nor at his crown, where his blade shoots out.
     */
    public static final double[] BRIM = {-4.6, -0.21, 0.59};
    /** How the brim lies in the fist (a turn from the hat form's axes to the katanas' frame's, rows): as the worn hat lies in the fist
     * raised straight up to it, the wrist straight (tools/napoleon_preview.py), so he is taken off the head with no turn at all. */
    public static final double[] HOLD_TURN = {-0.14190442, -0.98987934, -0.00142090,
        -0.57466287, 0.08354955, -0.81411428, 0.80599362, -0.11470988, -0.58070296};
    /** Step 8 of the X: the hand moves from his brim to his handle over this many ticks from {@link #GRIP}; in the X again, from his
     * handle back to his brim over {@link #REGRIP_BACK}, ending as his blade starts going in ({@link #SHEATHE}). */
    public static final int REGRIP = 6;
    public static final int REGRIP_BACK = 3;
    /** His turn in the fist about the axis he faces along (degrees): his handle near the fist's own line, his blade up over it, its
     * edge forward as every blade's is (the model's -x, the katanas'). */
    public static final double LEAN = -22.0;
    /** The blade's foot and point in the blade form (how far up it the Armament coat has to run). */
    public static final double BLADE_FOOT = 7.0;
    public static final double BLADE_POINT = 45.3;
    /** The very point of his blade and the foot of it over his crown (the blade form's x and y): what Maser Cannon leaves from, and gathers along. */
    public static final double[] TIP_AT = {9.2, 43.0};
    public static final double[] FOOT_AT = {-6.3, 8.0};
    /** Model pixels per unit of the blade form (the katanas' frame: SWORD_SCALE in blocks, sixteen pixels a block). */
    public static final double PX = SWORD_SCALE * 16.0;
    /** How far he cuts in the katanas' frame (model px from the guard): about 50, the longest blade (the Kanabo's 29.65, Yoru's 32.2).
     * The server's reach and his cuts' sweeps are made with it. */
    public static final float TIP = 50.2F;

    private NapoleonRules() {
    }

    /** How far out of his crown the blade is at {@code t} ticks after {@link #SNAP} (0 in, 1 out; a switchblade's: fast, a little past
     * full, back). */
    public static double shoot(double t) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= SHOOT + 3.0) {
            return 1.0;
        }
        if (t < SHOOT) {
            double u = t / SHOOT;
            return 1.08 * (1.0 - (1.0 - u) * (1.0 - u));
        }
        double u = (t - SHOOT) / 3.0;
        return 1.08 - 0.08 * u * u * (3.0 - 2.0 * u);
    }

    /** How far out of his crown the blade is while it is drawn back, {@code t} ticks after {@link #SHEATHE}. */
    public static double sheathe(double t) {
        if (t <= 0.0) {
            return 1.0;
        }
        if (t >= SHOOT) {
            return 0.0;
        }
        double u = t / SHOOT;
        return 1.0 - u * u;
    }

    /** The blade's reach out of the crown in the X: {@code age} ticks into {@code form} (DEPLOY or RETRACT; a HAT none, a BLADE all). */
    public static double blade(int form, double age) {
        return switch (form) {
            case DEPLOY -> age < SNAP ? 0.0 : shoot(age - SNAP);
            case RETRACT -> sheathe(age - SHEATHE);
            case BLADE -> 1.0;
            default -> 0.0;
        };
    }

    /** Whether he shows his blade form (the brows down, the handle out) {@code age} ticks into {@code form}: from {@link #ANGRY} in the
     * X, until {@link #CALM} in the X again. */
    public static boolean angry(int form, double age) {
        return switch (form) {
            case DEPLOY -> age >= ANGRY;
            case RETRACT -> age < CALM;
            case BLADE -> true;
            default -> false;
        };
    }

    /** How grim his face is {@code age} ticks into {@code form} (0 his own, 1 a scowl): it darkens over the three ticks before
     * {@link #ANGRY} and clears again after {@link #CALM}; grim for as long as his blade is out. */
    public static double grim(int form, double age) {
        return switch (form) {
            case DEPLOY -> ease(clamp((age - ANGRY + 3.0) / 4.0));
            case RETRACT -> 1.0 - ease(clamp((age - CALM) / 5.0));
            case BLADE -> 1.0;
            default -> 0.0;
        };
    }

    /** How far his handle is out from under him {@code age} ticks into {@code form} (0 in, 1 out): it slides out between his face turning
     * and the snap, and in again with the blade. */
    public static double grip(int form, double age) {
        return switch (form) {
            case DEPLOY -> shoot((age - ANGRY) * SHOOT / (SNAP - ANGRY - 1.0));
            case RETRACT -> sheathe((age - SHEATHE) * 0.9);
            case BLADE -> 1.0;
            default -> 0.0;
        };
    }

    /** How much his plume lies over him as the hat's does {@code age} ticks into {@code form} (1), clear of his blade (0): it flops aside
     * as his face turns, and lies over him again before he is a hat. */
    public static double plume(int form, double age) {
        return switch (form) {
            case DEPLOY -> 1.0 - ease(clamp((age - ANGRY) / 4.0));
            case RETRACT -> ease(clamp((age - CALM + 2.0) / 2.0));
            default -> 0.0;
        };
    }

    /** From where the blade form's plume lies to where the hat form's does (the blade form's units). */
    static final double[] PLUME = {-3.30, -2.53, -0.44};

    /** Where he is drawn {@code age} ticks into {@code form}: 0 on the head, 1 in the hand (between, lifted off or set on: eased). */
    public static double inHand(int form, double age) {
        return switch (form) {
            case DEPLOY -> ease(clamp((age - GRAB) / LIFT));
            case RETRACT -> 1.0 - ease(clamp((age - (SET - LIFT)) / LIFT));
            case BLADE -> 1.0;
            default -> 0.0;
        };
    }

    /** How he is held {@code age} ticks into {@code form}: 1 by his brim (a hat in the hand), 0 by his handle (his blade); between, the
     * hand moving from one to the other (step 8 of the X, the grip taken; in the X again, the brim taken before his blade goes in). */
    public static double hold(int form, double age) {
        return switch (form) {
            case DEPLOY -> 1.0 - ease(clamp((age - GRIP) / REGRIP));
            case RETRACT -> ease(clamp((age - (SHEATHE - REGRIP_BACK)) / REGRIP_BACK));
            case BLADE -> 0.0;
            default -> 1.0;
        };
    }

    /** {@link #hold(int, double)}; {@code own}: through his owner's own eyes, where the fist under him closes on his handle as his blade shoots out, and opens
     * as it is in again: never halfway, where there would be air between the two. */
    public static double hold(int form, double age, boolean own) {
        if (!own) {
            return hold(form, age);
        }
        return switch (form) {
            case DEPLOY -> age > SNAP ? 0.0 : 1.0;
            case RETRACT -> age < SHEATHE + SHOOT ? 0.0 : 1.0;
            case BLADE -> 0.0;
            default -> 1.0;
        };
    }

    /** {@link #grip(int, double)}; {@code own}: through his owner's own eyes none of it is seen, the fist is closed over it. */
    public static double grip(int form, double age, boolean own) {
        return own ? 0.0 : grip(form, age);
    }

    /**
     * His size while held by his brim (blocks per unit of the hat form): the worn hat's ({@link #WORN_SCALE}) until his blade shoots out,
     * then drawn in to his guard's ({@link #HAT_SCALE}) as it does, so the blade comes out of him at his fighting size; in the X again,
     * grown back as his blade goes in. Held by his handle he is always at his fighting size ({@link #PX}).
     */
    public static double size(int form, double age) {
        double drawn = switch (form) {
            case DEPLOY -> ease(clamp((age - SNAP) / SHOOT));
            case RETRACT -> 1.0 - ease(clamp((age - SHEATHE) / SHOOT));
            case BLADE -> 1.0;
            default -> 0.0;
        };
        return WORN_SCALE + (HAT_SCALE - WORN_SCALE) * drawn;
    }

    /**
     * His blade form's frame in the katanas' frame (model px; the fist's middle at y {@link #GRIP_PX}) when he is held {@code hold} of
     * the way from his handle (0: at {@link #PX}, his handle in the fist, turned {@link #LEAN}) to his brim (1: the hat form at
     * {@code size} ({@link #size}), {@link #BRIM} in the fist turned {@link #HOLD_TURN}, his blade form about it), into {@code out} as
     * {@link #between} gives it (x, y, z, the turn's angle and axis, the scale).
     */
    public static void held(double hold, double size, double[] out) {
        held(hold, size, false, out);
    }

    /** {@link #held(double, double, double[])}; {@code own}: through his owner's own eyes, his skull toward them and his blade's hook to their right. */
    public static void held(double hold, double size, boolean own, double[] out) {
        double[] handle = translated(0.0, GRIP_PX, 0.0);
        handle = mul(handle, scaled(PX));
        handle = mul(handle, turnedZ(LEAN));
        handle = mul(handle, own ? translated(-OWN_GRIP_AT[0], -OWN_GRIP_AT[1], 0.0) : translated(-GRIP_AT[0], -GRIP_AT[1], 0.0));
        double[] brim = translated(0.0, GRIP_PX, 0.0);
        brim = mul(brim, turn(HOLD_TURN));
        brim = mul(brim, scaled(size * 16.0));
        brim = mul(brim, translated(-BRIM[0], -BRIM[1], -BRIM[2]));
        brim = mul(brim, scaled(1.0 / GUARD));
        if (!own) {
            brim = mul(brim, new double[] {-1, 0, 0, 0, 0, 1, 0, 0, 0, 0, -1, 0});
        }
        brim = mul(brim, turnedZ(-GUARD_TURN));
        brim = mul(brim, translated(-GUARD_X, -GUARD_Y, 0.0));
        between(handle, brim, clamp(hold), out);
    }

    // ------------------------------------------------------------------------------------------------------ 3 x 4 affine frames (rows)

    static double[] mul(double[] a, double[] b) {
        double[] o = new double[12];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 4; c++) {
                double v = a[r * 4] * b[c] + a[r * 4 + 1] * b[4 + c] + a[r * 4 + 2] * b[8 + c];
                o[r * 4 + c] = c == 3 ? v + a[r * 4 + 3] : v;
            }
        }
        return o;
    }

    static double[] translated(double x, double y, double z) {
        return new double[] {1, 0, 0, x, 0, 1, 0, y, 0, 0, 1, z};
    }

    static double[] scaled(double k) {
        return new double[] {k, 0, 0, 0, 0, k, 0, 0, 0, 0, k, 0};
    }

    static double[] turnedZ(double degrees) {
        double c = Math.cos(Math.toRadians(degrees));
        double s = Math.sin(Math.toRadians(degrees));
        return new double[] {c, -s, 0, 0, s, c, 0, 0, 0, 0, 1, 0};
    }

    static double[] turn(double[] rows) {
        return new double[] {rows[0], rows[1], rows[2], 0, rows[3], rows[4], rows[5], 0, rows[6], rows[7], rows[8], 0};
    }

    /** How long a form lasts before the next (DEPLOY into BLADE, RETRACT into HAT); 0 for the forms that stay. */
    public static int length(int form) {
        return form == DEPLOY ? DEPLOY_TICKS : form == RETRACT ? SET : 0;
    }

    // ------------------------------------------------------------------------------------------------------ lifted off, set on

    /**
     * {@code a}'s frame seen from {@code base}'s (both 3 x 4 row-major affine matrices, as client/render/Bulk reads a pose: the
     * rotation-and-scale's rows, each with its translation last), into {@code out}: base⁻¹ · a.
     */
    public static void relative(float[] base, float[] a, double[] out) {
        double a00 = base[0], a01 = base[1], a02 = base[2];
        double a10 = base[4], a11 = base[5], a12 = base[6];
        double a20 = base[8], a21 = base[9], a22 = base[10];
        double det = a00 * (a11 * a22 - a12 * a21) - a01 * (a10 * a22 - a12 * a20) + a02 * (a10 * a21 - a11 * a20);
        if (Math.abs(det) < 1.0E-12) {
            for (int i = 0; i < 12; i++) {
                out[i] = i % 5 == 0 ? 1.0 : 0.0;
            }
            return;
        }
        double[] inv = {
            (a11 * a22 - a12 * a21) / det, (a02 * a21 - a01 * a22) / det, (a01 * a12 - a02 * a11) / det,
            (a12 * a20 - a10 * a22) / det, (a00 * a22 - a02 * a20) / det, (a02 * a10 - a00 * a12) / det,
            (a10 * a21 - a11 * a20) / det, (a01 * a20 - a00 * a21) / det, (a00 * a11 - a01 * a10) / det};
        double tx = a[3] - base[3];
        double ty = a[7] - base[7];
        double tz = a[11] - base[11];
        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 3; c++) {
                out[r * 4 + c] = inv[r * 3] * a[c] + inv[r * 3 + 1] * a[4 + c] + inv[r * 3 + 2] * a[8 + c];
            }
            out[r * 4 + 3] = inv[r * 3] * tx + inv[r * 3 + 1] * ty + inv[r * 3 + 2] * tz;
        }
    }

    /**
     * Between two frames ({@link #relative}'s: a turn and one scale each, no mirror) {@code u} of the way (0 the first, 1 the second): the
     * place mixed, the size mixed, the turn slerped. Into {@code out}: x, y, z, the turn's angle (radians) and axis x, y, z, the scale.
     */
    public static void between(double[] a, double[] b, double u, double[] out) {
        double sa = scale(a);
        double sb = scale(b);
        double[] qa = quaternion(a, sa);
        double[] qb = quaternion(b, sb);
        double dot = qa[0] * qb[0] + qa[1] * qb[1] + qa[2] * qb[2] + qa[3] * qb[3];
        if (dot < 0.0) {
            for (int i = 0; i < 4; i++) {
                qb[i] = -qb[i];
            }
            dot = -dot;
        }
        double wa;
        double wb;
        if (dot > 0.9995) {
            wa = 1.0 - u;
            wb = u;
        } else {
            double theta = Math.acos(Math.min(1.0, dot));
            double sin = Math.sin(theta);
            wa = Math.sin((1.0 - u) * theta) / sin;
            wb = Math.sin(u * theta) / sin;
        }
        double x = wa * qa[0] + wb * qb[0];
        double y = wa * qa[1] + wb * qb[1];
        double z = wa * qa[2] + wb * qb[2];
        double w = wa * qa[3] + wb * qb[3];
        double n = Math.sqrt(x * x + y * y + z * z + w * w);
        x /= n;
        y /= n;
        z /= n;
        w /= n;
        out[0] = a[3] + (b[3] - a[3]) * u;
        out[1] = a[7] + (b[7] - a[7]) * u;
        out[2] = a[11] + (b[11] - a[11]) * u;
        double half = Math.sqrt(x * x + y * y + z * z);
        out[3] = 2.0 * Math.atan2(half, w);
        if (half < 1.0E-9) {
            out[4] = 0.0;
            out[5] = 1.0;
            out[6] = 0.0;
        } else {
            out[4] = x / half;
            out[5] = y / half;
            out[6] = z / half;
        }
        out[7] = sa + (sb - sa) * u;
    }

    /** A frame's one scale (the cube root of its determinant). */
    static double scale(double[] m) {
        double det = m[0] * (m[5] * m[10] - m[6] * m[9]) - m[1] * (m[4] * m[10] - m[6] * m[8]) + m[2] * (m[4] * m[9] - m[5] * m[8]);
        return Math.cbrt(Math.abs(det));
    }

    /** A frame's turn as a unit quaternion (x, y, z, w), its scale {@code s} taken out. */
    static double[] quaternion(double[] m, double s) {
        double r00 = m[0] / s, r01 = m[1] / s, r02 = m[2] / s;
        double r10 = m[4] / s, r11 = m[5] / s, r12 = m[6] / s;
        double r20 = m[8] / s, r21 = m[9] / s, r22 = m[10] / s;
        double trace = r00 + r11 + r22;
        double x;
        double y;
        double z;
        double w;
        if (trace > 0.0) {
            double k = 0.5 / Math.sqrt(trace + 1.0);
            w = 0.25 / k;
            x = (r21 - r12) * k;
            y = (r02 - r20) * k;
            z = (r10 - r01) * k;
        } else if (r00 > r11 && r00 > r22) {
            double k = 2.0 * Math.sqrt(1.0 + r00 - r11 - r22);
            w = (r21 - r12) / k;
            x = 0.25 * k;
            y = (r01 + r10) / k;
            z = (r02 + r20) / k;
        } else if (r11 > r22) {
            double k = 2.0 * Math.sqrt(1.0 + r11 - r00 - r22);
            w = (r02 - r20) / k;
            x = (r01 + r10) / k;
            y = 0.25 * k;
            z = (r12 + r21) / k;
        } else {
            double k = 2.0 * Math.sqrt(1.0 + r22 - r00 - r11);
            w = (r10 - r01) / k;
            x = (r02 + r20) / k;
            y = (r12 + r21) / k;
            z = 0.25 * k;
        }
        double n = Math.sqrt(x * x + y * y + z * z + w * w);
        return new double[] {x / n, y / n, z / n, w / n};
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double ease(double u) {
        return u * u * (3.0 - 2.0 * u);
    }
}
