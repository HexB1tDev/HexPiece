import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.mochi.MochiArt;

/**
 * 3.5.5: the Mochi Mochi no Mi's previews (mochi/MochiArt, the very quads client/mochi/MochiFx draws), in FxPreview:
 * {@code |mparts:coat} the pieces side by side (fists, a ball, a drill, a ring, a box).
 */
public final class MochiShots {
    private MochiShots() {
    }

    /** Targets (5 a punch: ring, x, y, z, age) made eye-relative. */
    static double[] toEye(double[] p, double ex, double ey, double ez) {
        double[] out = p.clone();
        for (int k = 0; k < out.length / 5; k++) {
            out[k * 5 + 1] -= ex;
            out[k * 5 + 2] -= ey;
            out[k * 5 + 3] -= ez;
        }
        return out;
    }

    /** The user, posed in {@code clip} {@code tick} ticks in, standing at the origin facing +z (ItoShots.posed: the game's own skin). */
    static void user(FireMesh.Sink sink, String clip, double tick, double ex, double ey, double ez) {
        ItoShots.posed(sink, clip, (float) Math.max(0.0, tick), 0.0, 0.0, 0.0, 0.0, 0.9, 0.0, ex, ey, ez, 0.0, 0.0);
    }

    /** 3.6.3: the user with the limbs in {@code hide} turned into mochi (not drawn: AstralArt.hide, as MochiFx.mochiArms in the game). */
    static void user(FireMesh.Sink sink, String clip, double tick, double ex, double ey, double ez, int hide) {
        com.hexhaki.piece.horo.AstralArt.hide = hide;
        user(sink, clip, tick, ex, ey, ez);
        com.hexhaki.piece.horo.AstralArt.hide = 0;
    }

    /**
     * 3.6.4: the Lotus combo's body's tumble at {@code age} as pitch and roll (degrees; client/mochi/MochiFx.lotusTumble turns it about
     * each blow's own axis: here summed into the two, near enough for a preview).
     */
    static double[] lotusTurn(double age) {
        double pitch = 0;
        double roll = 0;
        if (age <= com.hexhaki.piece.mochi.MochiDraw.LOTUS_LAUNCH || age >= com.hexhaki.piece.mochi.MochiDraw.LOTUS_GROUND) {
            return new double[] {0, 0};
        }
        double up = Math.min(1.0, (age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_LAUNCH) / com.hexhaki.piece.mochi.MochiDraw.LOTUS_RISE);
        up = 1.0 - (1.0 - up) * (1.0 - up);
        pitch -= Math.toDegrees(1.3 * up);
        int[] air = com.hexhaki.piece.mochi.MochiDraw.LOTUS_AIR;
        double[] dn = new double[6];
        for (int i = 0; i < air.length && age > air[i]; i++) {
            com.hexhaki.piece.mochi.MochiDraw.lotusDonut(i, 0, 1, dn);
            double ax = dn[5];
            double az = -dn[3];
            double al = Math.max(1.0E-6, Math.hypot(ax, az));
            double u = Math.min(1.0, (age - air[i]) / (com.hexhaki.piece.mochi.MochiDraw.LOTUS_CARRY + 2.0));
            double spin = Math.toDegrees(3.4 * (1.0 - (1.0 - u) * (1.0 - u)));
            pitch += spin * ax / al;
            roll += spin * az / al;
        }
        return new double[] {pitch, roll};
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 4;
        boolean coat = move.length > 2 && move[2].equals("c");
        switch (move[0]) {
            case "mparts" -> {
                MochiArt.fist(sink, -3 - ex, 1.5 - ey, -ez, 0, 0, 1, 1, 0, 0, 0.8, false, age, 1);
                MochiArt.fist(sink, -1 - ex, 1.5 - ey, -ez, 0, 0, 1, 1, 0, 0, 0.8, true, age, 2);
                MochiArt.ball(sink, 1.2 - ex, 1.5 - ey, -ez, 0.8, 0, 1, 0, 1.0, 0.12, age, 3, MochiArt.MOCHI);
                MochiArt.tubeBegin();
                for (int k = 0; k <= 10; k++) {
                    double t = k / 10.0;
                    MochiArt.tubePoint(3.2 - ex, 0.6 + 2.0 * t - ey, -ez, 0.5 * (1.0 - t) + 0.02);
                }
                MochiArt.tube(sink, 12, MochiArt.MOCHI, 2.5, age * 0.3);
                MochiArt.torus(sink, -2 - ex, 3.6 - ey, -ez, 0, 0, 1, 0.8, 0.32, 1.0, MochiArt.MOCHI);
                MochiArt.blob(sink, 1.0 - ex, 3.6 - ey, -ez, 1, 0, 0, 0, 1, 0, 0.8, 0.6, 0.5, 0.35, 0.0, age, 5, coat ? MochiArt.HAKI : MochiArt.MOCHI, 1.0);
            }
            case "mdonut" -> {
                // 3.6.3: the fruit's donut: lumpy, dripping, its fist filling its hole (one punching), at three sizes
                com.hexhaki.piece.mochi.MochiDraw.donut(sink, -2.6 - ex, 2.2 - ey, -ez, 0, 0, -1, 1.0, 0.0, 3, 0.0, 0, 0, 0, coat, age, 1, false);
                com.hexhaki.piece.mochi.MochiDraw.donut(sink, 0.2 - ex, 2.4 - ey, -ez, 0.3, 0.1, -0.95, 1.4, 0.0, 3, 1.0, 2.5 - ex, 2.0 - ey,
                    -6.5 - ez, coat, age, 2, false);
                com.hexhaki.piece.mochi.MochiDraw.donut(sink, 2.8 - ex, 1.6 - ey, -ez, -0.2, 0, -0.98, 0.7, 0.0, 2, 0.0, 0, 0, 0, coat, age, 3, true);
            }
            case "mmuddle" -> {
                // 3.6.3 |mmuddle:age: Mochi Muddle from the press (the reference's beats: MochiDraw.MUDDLE_*), the user at the origin
                // facing +z, a body 6 ahead stuck once the puddle reaches it
                user(sink, "mochi_muddle", Math.min(age, 60), ex, ey, ez);
                double a = age - com.hexhaki.piece.mochi.MochiDraw.MUDDLE_START;
                HieShots.body(sink, 0.4 - ex, -ey, 6.0 - ez);
                com.hexhaki.piece.mochi.MochiDraw.muddle(sink, -ex, -ey, -ez, 0, 1, a, 3);
                double reached = com.hexhaki.piece.mochi.MochiDraw.muddleReach(a);
                if (reached >= 6.0) {
                    double since = a - (com.hexhaki.piece.mochi.MochiDraw.MUDDLE_RUN + 6.0 / com.hexhaki.piece.mochi.MochiDraw.MUDDLE_SPEED);
                    com.hexhaki.piece.mochi.MochiDraw.stuck(sink, 0.4 - ex, -ey, 6.0 - ez, 1.8, Math.min(1.0, since / 3.0), since, 4);
                }
            }
            case "mcombo" -> {
                // 4.8.2 |mcombo:age[:c]: the redone Lotus Mochi Combo (mochi/LotusArm) from the press, the user at the origin facing +z, a
                // body 10 ahead: the arm shot out, the uppercut, the blows in the air, the slam
                user(sink, "mochi_lotus", age, ex, ey, ez, age <= com.hexhaki.piece.mochi.LotusArm.LIFE ? 1 : 0);
                double[] o = new double[3];
                if (age > com.hexhaki.piece.mochi.LotusArm.PUNCH) {
                    com.hexhaki.piece.mochi.LotusArm.body(Math.min(age, com.hexhaki.piece.mochi.LotusArm.GROUND), 0, 1, o);
                }
                double bx = o[0];
                double by = o[1];
                double bz = 10.0 + o[2];
                HieShots.body(sink, bx - ex, by - ey, bz - ez);
                double[] f = com.hexhaki.piece.mochi.LotusArm.fist(age, -0.36 - ex, 1.37 - ey, -ez, bx - ex, by + 0.9 - ey, bz - ez, 1.8, 0, 1,
                    new double[7]);
                com.hexhaki.piece.mochi.LotusArm.draw(sink, -0.36 - ex, 1.37 - ey, -ez, f, age, coat, 5);
            }
            case "mclaw" -> {
                // 4.8.2 |mclaw:age[:c]: X's claw bursting up 8 ahead of the user (facing +z), a body standing on its puddle
                user(sink, "mochi_claw", age, ex, ey, ez);
                double lift = age > com.hexhaki.piece.mochi.MochiDraw.CLAW_RISE ? Math.min(3.0, (age - com.hexhaki.piece.mochi.MochiDraw.CLAW_RISE) * 0.6) : 0.0;
                HieShots.body(sink, 1.2 - ex, lift - ey, 8.6 - ez);
                com.hexhaki.piece.mochi.MochiDraw.claw(sink, -ex, -ey, 8.0 - ez, age, coat, 6);
            }
            case "mlotus" -> {
                // 3.6.3 |mlotus:age[:c]: the whole combo as the reference times it (MochiDraw.LOTUS_*): the user at the origin facing +z,
                // the one hit 7 ahead, thrown up at LOTUS_LAUNCH; 3.6.4: knocked from donut to donut in the air, tumbling as client/mochi/
                // MochiFx.lotusTumble turns it (here as pitch and roll), driven down by the giant fist into the ground
                user(sink, "mochi_lotus", Math.min(age, 46), ex, ey, ez);
                double[] d = com.hexhaki.piece.mochi.MochiDraw.lotusAt(0, 1, new double[3]);
                double[] b = com.hexhaki.piece.mochi.MochiDraw.lotusBody(age, 0, 1, new double[3]);
                double[] turn = lotusTurn(age);
                ItoShots.posed(sink, "mochi_punch_1", 0.0F, b[0], b[1], b[2] + 7.0, b[0], b[1] + 0.9, b[2] + 7.0, ex, ey, ez, turn[0], turn[1]);
                com.hexhaki.piece.mochi.MochiDraw.lotusRise(sink, b[0] - ex, b[1] - ey, b[2] + 7.0 - ez, -ey,
                    age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_LAUNCH, 41);
                com.hexhaki.piece.mochi.MochiDraw.lotus(sink, 0.4 - ex, 1.3 - ey, 0.3 - ez, d[0] - ex, d[1] - ey, d[2] - ez, 0, 1, -ex, 1.0 - ey,
                    7.0 - ez, -ey, age, coat, 5);
                int[] air = com.hexhaki.piece.mochi.MochiDraw.LOTUS_AIR;
                double[] dn = new double[6];
                for (int k = 0; k < air.length; k++) {
                    com.hexhaki.piece.mochi.MochiDraw.lotusDonut(k, 0, 1, dn);
                    com.hexhaki.piece.mochi.MochiDraw.lotusChain(sink, dn[0] - ex, dn[1] - ey, dn[2] + 7.0 - ez, dn[3], dn[4], dn[5], b[0] - ex,
                        b[1] + 1.0 - ey, b[2] + 7.0 - ez, age - air[k], coat, 11 + 13 * k);
                }
                double[] last = com.hexhaki.piece.mochi.MochiDraw.lotusBody(com.hexhaki.piece.mochi.MochiDraw.LOTUS_FALL, 0, 1, new double[3]);
                com.hexhaki.piece.mochi.MochiDraw.lotusSlam(sink, last[0] - ex, last[1] + 7.0 - ey, last[2] + 7.0 - ez, b[0] - ex, b[1] - ey,
                    b[2] + 7.0 - ez, -ey, age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_DROP, coat, 21);
                com.hexhaki.piece.mochi.MochiDraw.lotusGround(sink, last[0] - ex, -ey, last[2] + 7.0 - ez,
                    age - com.hexhaki.piece.mochi.MochiDraw.LOTUS_GROUND, 31);
            }
            case "mchestnut" -> {
                // 3.6.3 |mchestnut:age[:c]: the whole move on its beats (MochiDraw.CHESTNUT_*), the user at the origin facing +z, a body 8
                // ahead (1 to the side) struck every 4 ticks while it fires; past the firing its fall and splat
                user(sink, "mochi_chestnut", Math.min(age, 22), ex, ey, ez);
                double[] at = com.hexhaki.piece.mochi.MochiDraw.chestnutOffset(0.0, 1.8, new double[3]);
                HieShots.body(sink, 1.0 - ex, -ey, 8.0 - ez);
                double fire = com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FORM + com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FIRE;
                double ended = age > fire ? age - fire : -1.0;
                double fired = (age - com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FORM) % 4.0;
                com.hexhaki.piece.mochi.MochiDraw.chestnut(sink, at[0] - ex, at[1] - ey, at[2] - ez, -0.4 - ex, 1.4 - ey, 0.2 - ez, 0, 1, -ey, age,
                    ended, fired, coat, 7);
                if (age > com.hexhaki.piece.mochi.MochiDraw.CHESTNUT_FORM && ended < 0) {
                    com.hexhaki.piece.mochi.MochiDraw.spike(sink, at[0] - ex, at[1] - ey, at[2] - ez, 1.0 - ex, 1.0 - ey, 8.0 - ez, fired);
                }
            }
            case "marea" -> {
                // 3.6.3 |marea:age[:c[:ended]]: the Anemone over a place 8 ahead (radius 3.4) on its GIF's beats, two bars every 3 ticks
                // into it; a 4th field: ticks since let go (the burst and the splats)
                user(sink, "mochi_donuts", Math.min(age, 10), ex, ey, ez);
                double ended = move.length > 3 ? Double.parseDouble(move[3]) : -1.0;
                HieShots.body(sink, 0.6 - ex, -ey, 8.3 - ez);
                double[] strikes = new double[12 * 5];
                int n = 0;
                for (int k = 0; k < 12 && age >= 5 && ended < 0; k++) {
                    double start = 5 + (k / 2) * 3 + (k % 2);
                    double pa = age - start;
                    double cycle = 18.0;
                    pa = ((pa % cycle) + cycle) % cycle;
                    strikes[n * 5] = (k * 7) % com.hexhaki.piece.mochi.MochiDraw.ANEMONE_DONUTS;
                    strikes[n * 5 + 1] = 0.6 + Math.cos(k * 1.3) * 1.6 - ex;
                    strikes[n * 5 + 2] = 0.3 - ey;
                    strikes[n * 5 + 3] = 8.0 + Math.sin(k * 1.3) * 1.6 - ez;
                    strikes[n * 5 + 4] = pa;
                    n++;
                }
                com.hexhaki.piece.mochi.MochiDraw.anemoneArea(sink, -ex, -ey, 8.0 - ez, com.hexhaki.piece.server.MochiMoves.ANEMONE_RADIUS, 1.0, strikes, n,
                    coat, ended >= 0 ? 60 + ended : age, 9, ended);
            }
            case "mtrident" -> {
                // 3.6.4 |mtrident:k:age: the awakened left click's swing k (0 to 4) age ticks in, the user at the origin facing +z, a body 2.6
                // ahead: the posed user, Mogura in their right hand (as client/mochi/MochiClient holds it), the swing's trail, its marks
                int k = (int) Double.parseDouble(move[1]);
                double t = move.length > 2 ? Double.parseDouble(move[2]) : 3;
                String clip = "mochi_trident_" + (k + 1);
                float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample(clip, (float) Math.min(t, com.hexhaki.piece.mochi.MochiV2.TRIDENT_SWING));
                user(sink, clip, Math.min(t, com.hexhaki.piece.mochi.MochiV2.TRIDENT_SWING), ex, ey, ez);
                double by = k == 4 && t > com.hexhaki.piece.mochi.MochiV2.TRIDENT_HIT ? Math.min(9.0, 1.7 * (t - com.hexhaki.piece.mochi.MochiV2.TRIDENT_HIT)) : 0.0;
                HieShots.body(sink, -ex, by - ey, 2.6 - ez);
                // 3.6.7: Mogura formed out of mochi as the swings begin (swing 0's first ticks), as client/mochi/MochiClient scales it
                double form = k == 0 ? Math.min(1.0, com.hexhaki.piece.mochi.MochiV2.moguraForm(t, t)) : 1.0;
                double[] a = com.hexhaki.piece.mochi.MochiV2.mogura(pose, -com.hexhaki.piece.mochi.MochiV2.BACK * form, 0, new double[3]);
                double[] h = com.hexhaki.piece.mochi.MochiV2.mogura(pose, com.hexhaki.piece.mochi.MochiV2.CROSS * form, 0, new double[3]);
                double[] sd = com.hexhaki.piece.mochi.MochiV2.mogura(pose, com.hexhaki.piece.mochi.MochiV2.CROSS * form, 4, new double[3]);
                double[] tp = com.hexhaki.piece.mochi.MochiV2.mogura(pose, com.hexhaki.piece.mochi.MochiV2.TIP * form, 0, new double[3]);
                double[] hd = com.hexhaki.piece.mochi.MochiV2.mogura(pose, 0, 0, new double[3]);
                com.hexhaki.piece.mochi.MochiV2.moguraMochi(sink, a[0] - ex, a[1] - ey, a[2] - ez, tp[0] - ex, tp[1] - ey, tp[2] - ez, hd[0] - ex, hd[1] - ey,
                    hd[2] - ez, k == 0 ? com.hexhaki.piece.mochi.MochiV2.moguraForm(t, t) : 1.0, t, 3);
                double sl = Math.sqrt((sd[0] - h[0]) * (sd[0] - h[0]) + (sd[1] - h[1]) * (sd[1] - h[1]) + (sd[2] - h[2]) * (sd[2] - h[2]));
                com.hexhaki.piece.mochi.MochiDraw.trident(sink, a[0] - ex, a[1] - ey, a[2] - ez, h[0] - ex, h[1] - ey, h[2] - ez, (sd[0] - h[0]) / sl,
                    (sd[1] - h[1]) / sl, (sd[2] - h[2]) / sl);
                double[] w = com.hexhaki.piece.mochi.MochiV2.TRIDENT_SWEEP[k];
                int n = 0;
                double[] in = new double[3 * 32];
                double[] out = new double[3 * 32];
                for (double u = w[0]; u <= Math.min(t, w[1]) + 1.0E-6 && n < 32; u += 0.4) {
                    float[][] q = com.hexhaki.piece.client.npc.StylePoser.sample(clip, (float) u);
                    double[] i0 = com.hexhaki.piece.mochi.MochiV2.mogura(q, com.hexhaki.piece.mochi.MochiV2.CROSS * 0.3, 0, new double[3]);
                    double[] o0 = com.hexhaki.piece.mochi.MochiV2.mogura(q, com.hexhaki.piece.mochi.MochiV2.TIP, 0, new double[3]);
                    in[n * 3] = i0[0] - ex;
                    in[n * 3 + 1] = i0[1] - ey;
                    in[n * 3 + 2] = i0[2] - ez;
                    out[n * 3] = o0[0] - ex;
                    out[n * 3 + 1] = o0[1] - ey;
                    out[n * 3 + 2] = o0[2] - ez;
                    n++;
                }
                double fade = 1.0 - Math.max(0.0, Math.min(1.0, (t - w[1]) / (com.hexhaki.piece.mochi.MochiV2.TRIDENT_LIFE - w[1])));
                com.hexhaki.piece.mochi.MochiV2.tridentTrail(sink, in, out, n, k == 2 || k == 3, fade);
                if (k == 2) {
                    com.hexhaki.piece.mochi.MochiV2.tridentSpin(sink, -ex, 0.02 - ey, -ez, 0.0, t, 5);
                }
                com.hexhaki.piece.mochi.MochiV2.tridentMark(sink, -ex, by + 1.1 - ey, 2.6 - ez, k, -ey, t - com.hexhaki.piece.mochi.MochiV2.TRIDENT_HIT, 9);
            }
            case "mpower" -> {
                // 3.6.6 |mpower:age[:punch[:side]]: Power Mochi age ticks from the press, the user at the origin facing +z; a punch that many
                // ticks in from donut side (0 the right) at a body 5.5 ahead
                double punch = move.length > 2 ? Double.parseDouble(move[2]) : -1.0;
                int side = move.length > 3 ? (int) Double.parseDouble(move[3]) : 0;
                user(sink, punch >= 0 ? (side == 0 ? "mochi_power_1" : "mochi_power_2") : "mochi_power", punch >= 0 ? punch : Math.min(age, 14), ex, ey,
                    ez);
                HieShots.body(sink, 0.3 - ex, -ey, 5.5 - ez);
                double[] at = new double[3];
                for (int k = 0; k < 2; k++) {
                    com.hexhaki.piece.mochi.MochiV2.powerAt(k, 0.0, age, at);
                    double out = punch >= 0 && side == k ? com.hexhaki.piece.mochi.MochiV2.powerOut(punch) : 0.0;
                    com.hexhaki.piece.mochi.MochiV2.powerDonut(sink, at[0] - ex, at[1] - ey, at[2] - ez, 0, 0, 1, age, -1.0, out, 7 + k * 7);
                }
                if (punch >= 0) {
                    com.hexhaki.piece.mochi.MochiV2.powerAt(side, 0.0, age, at);
                    com.hexhaki.piece.mochi.MochiV2.powerPunch(sink, at[0] - ex, at[1] - ey, at[2] - ez, 0.3 - ex, 1.1 - ey, 5.5 - ez, punch, 21);
                }
            }
            case "mlance" -> {
                // 3.6.6 |mlance:age: Grilled Lance from the press (let go at MochiV2.LANCE_FULL: a tap), the user at the origin facing +z,
                // the ball flying onto a body 6 ahead, then what it does there
                double full = com.hexhaki.piece.mochi.MochiV2.LANCE_FULL;
                double speed = com.hexhaki.piece.mochi.MochiV2.LANCE_SPEED;
                double hx = -0.36;
                double hy = 1.35;
                double hz = 0.7;
                double to = 6.0;
                double flight = (to - hz - 0.6) / speed;
                user(sink, age < full ? "mochi_lance_charge" : "mochi_lance_fire", age < full ? age : age - full, ex, ey, ez, age < full ? 1 : 0);
                if (age < full + flight + 6) {
                    HieShots.body(sink, 0.0 - ex, -ey, to - ez);
                }
                if (age < full) {
                    // the whole arm the mochi from the shoulder, the ball at its fist (as client/mochi/MochiFx.drawLance)
                    double charge = Math.min(1.0, age / full);
                    double up = com.hexhaki.piece.mochi.MochiDraw.UPPER_ARM;
                    double reach = com.hexhaki.piece.mochi.MochiDraw.swellReach(charge, age, 1.0, up) - 0.2;
                    com.hexhaki.piece.mochi.MochiDraw.swell(sink, hx - ex, 1.37 - ey, -ez, 0, 0, 1, charge, age, false, 5, -ey, 1.0, up);
                    com.hexhaki.piece.mochi.MochiV2.lanceCharge(sink, hx - ex, 1.37 - ey, reach - ez, 0, 0, 1, age, 5);
                } else if (age < full + flight) {
                    double t = age - full;
                    com.hexhaki.piece.mochi.MochiV2.lanceFly(sink, hx - ex, hy - ey, hz + 0.6 + t * speed - ez, 0, 0, 1, t, 5);
                } else {
                    com.hexhaki.piece.mochi.MochiV2.lanceHit(sink, hx * 0.3 - ex, 1.0 - ey, to - ez, -ey, age - full - flight, 5);
                }
            }
            case "mlasso" -> {
                // 3.6.6 |mlasso:age[:miss]: Elastic Lasso from the press, the user at the origin facing +z, a body 9 ahead caught and yanked
                // back to 1.6 ahead (or missed: the band springs back)
                boolean miss = move.length > 2 && move[2].equals("miss");
                double thrown = 40.0; // 4.8.2: whirled over the head 40 ticks, then let go
                double caughtAt = thrown + com.hexhaki.piece.mochi.MochiV2.LASSO_SHOOT;
                double pullFrom = caughtAt + com.hexhaki.piece.mochi.MochiV2.LASSO_HOLD;
                double arrive = pullFrom + com.hexhaki.piece.mochi.MochiV2.LASSO_PULL;
                double bz = miss ? 15.0 : age <= pullFrom ? 9.0 : age >= arrive ? 1.6 : 9.0 - 7.4 * (age - pullFrom) / (arrive - pullFrom);
                double by = miss ? 0.0 : age > pullFrom && age < arrive ? 0.5 * Math.sin(Math.PI * (age - pullFrom) / (arrive - pullFrom)) : 0.0;
                user(sink, age < thrown ? "mochi_lasso_hold" : "mochi_lasso", age < thrown ? age : age - thrown, ex, ey, ez, 1); // the arm is the lasso
                HieShots.body(sink, 0.2 - ex, by - ey, bz - ez);
                double hx = -0.36;
                double hy = 1.37;
                double hz = 0.0;
                double spin = age * com.hexhaki.piece.mochi.MochiV2.LASSO_SPIN;
                com.hexhaki.piece.mochi.MochiV2.lassoWhirl(sink, -ex, -ey, -ez, -0.36 - ex, 1.37 - ey, -ez,
                    age, Math.min(1.0, Math.min(age, thrown) / 80.0), age > thrown ? Math.max(0.0, 1.0 - (age - thrown) / 3.0) : 1.0, 7, -1.0, 0.0);
                if (age >= thrown) {
                    // the throw's burst is quick (frames 21 to 23): played twice as fast
                    com.hexhaki.piece.mochi.MochiV2.pinkBurst(sink, hx - ex, hy - ey, hz + 0.4 - ez, 1.4, (age - thrown) * 2.0, 8);
                    double ez0 = miss ? com.hexhaki.piece.mochi.MochiV2.LASSO_REACH : bz;
                    com.hexhaki.piece.mochi.MochiV2.lassoBand(sink, hx - ex, hy - ey, hz - ez, 0.2 - ex, (miss ? 1.2 : by + 1.0) - ey, ez0 - ez, age - thrown,
                        !miss, !miss && age >= arrive ? age - arrive : -1.0, 9);
                }
                if (!miss && age >= caughtAt) {
                    com.hexhaki.piece.mochi.MochiV2.pinkBurst(sink, 0.2 - ex, 1.0 - ey, 9.0 - ez, 0.8, age - caughtAt, 10);
                }
                if (!miss && age >= arrive) {
                    com.hexhaki.piece.mochi.MochiV2.pinkBurst(sink, 0.2 - ex, 1.0 - ey, 1.6 - ez, 1.8, age - arrive, 11);
                }
            }
            case "mobliv" -> {
                // 3.6.6 |mobliv:age: Oblivion from the press, the user at the origin facing +z, the one it holds 5 ahead
                user(sink, "mochi_oblivion", age, ex, ey, ez);
                if (age < com.hexhaki.piece.mochi.MochiV2.OBL_BURST + 3) {
                    HieShots.body(sink, 0.2 - ex, -ey, 5.0 - ez);
                }
                com.hexhaki.piece.mochi.MochiV2.oblivion(sink, -ex, -ey, -ez, 0.2 - ex, -ey, 5.0 - ez, age, 7);
            }
            case "mstorm" -> {
                // 3.6.6 |mstorm:age: Blazing Storm from the press, the user at the origin facing +z, the point aimed at 8 ahead
                user(sink, "mochi_storm", age, ex, ey, ez);
                HieShots.body(sink, 0.0 - ex, -ey, 8.0 - ez);
                com.hexhaki.piece.mochi.MochiV2.storm(sink, -ex, -ey, -ez, 0, 1, -ex, 1.0 - ey, 8.0 - ez, age, 7);
            }
            case "mpunch" -> {
                user(sink, "mochi_punch_1", age, ex, ey, ez, age <= com.hexhaki.piece.mochi.MochiDraw.PUNCH_LIFE ? 1 : 0);
                com.hexhaki.piece.mochi.MochiDraw.punch(sink, -0.36 - ex, 1.4 - ey, -ez, 0, 0, 1, 10.0, age, coat, 3);
            }
            case "myaki" -> {
                // |myaki:t[:c[:held]]: t < 0 held that many ticks back from now (MochiMoves.YAKI_FULL to full: t = -60 a tap, 0 full), else
                // the fist flying 2.2 a tick, the blast at 14 ahead; 3.6.3: the explosion by how long it was held (held, default full)
                double held = move.length > 3 ? Double.parseDouble(move[3]) : com.hexhaki.piece.server.MochiMoves.YAKI_FULL;
                double charge = com.hexhaki.piece.server.MochiMoves.yakiCharge(age < 0 ? com.hexhaki.piece.server.MochiMoves.YAKI_FULL + age : held);
                user(sink, age < 0 ? "mochi_yaki_charge" : "mochi_yaki_fire", age < 0 ? com.hexhaki.piece.server.MochiMoves.YAKI_FULL + age : age, ex, ey, ez,
                    age < 0 ? 1 : 0);
                if (age < 0) {
                    // the whole arm the mochi from the shoulder (as client/mochi/MochiFx: the body's own arm hidden)
                    com.hexhaki.piece.mochi.MochiDraw.swell(sink, -0.36 - ex, 1.37 - ey, -ez, 0, 0, 1, charge, age + 60, coat, 2, -ey, 1.0,
                        com.hexhaki.piece.mochi.MochiDraw.UPPER_ARM);
                } else if (age < 6) {
                    com.hexhaki.piece.mochi.MochiDraw.yakiPuff(sink, -0.36 - ex, 1.3 - ey, 1.0 - ez, 0, 0, 1, age, 13);
                    com.hexhaki.piece.mochi.MochiDraw.yaki(sink, -0.36 - ex, 1.3 - ey, 1.0 + age * 2.2 - ez, 0, 0, 1, age, coat, 2, charge);
                } else {
                    HieShots.body(sink, -ex, -ey, 14.0 - ez);
                    com.hexhaki.piece.mochi.MochiDraw.boom(sink, -ex, 1.0 - ey, 14.0 - ez, com.hexhaki.piece.server.MochiMoves.yakiRadius(charge) * 0.65,
                        age - 6, 5);
                }
            }
            case "mbuzz", "mscorch" -> {
                // 3.6.6 |mscorch:age: Scorching Buzz Cut (the same, the wheel spiked and on fire, the whirl's ring of fire and Haki, the
                // column of fire, the ball on fire, the slam's fire and the great block)
                boolean scorch = move[0].equals("mscorch");
                // 3.6.3 |mbuzz:age: Buzz Cut Mochi from the press: the wheel rolling along +z from the origin (speeding up), the body 10
                // ahead caught when the wheel reaches it, then the cinematic (MochiDraw.BUZZ_*): unroll, swing, whirl, raise, slam
                double rolled = 0.0;
                double speed = 0.0;
                double caught = -1.0;
                int most = com.hexhaki.piece.mochi.MochiDraw.BUZZ_PATH_MOST;
                double[] path = new double[3 * most];
                double[] ages = new double[most];
                int count = 0;
                double next = 0.0;
                for (int t = 0; t <= Math.min(age, 200); t++) {
                    speed = Math.min(1.0, (t + 2) / 12.0);
                    if (caught < 0 && rolled >= 9.0) {
                        caught = t;
                    }
                    if (caught >= 0) {
                        break;
                    }
                    rolled += com.hexhaki.piece.mochi.MochiDraw.BUZZ_SPEED * speed;
                    while (next <= rolled && count < most) {
                        path[count * 3] = 0;
                        path[count * 3 + 1] = 0;
                        path[count * 3 + 2] = next;
                        ages[count] = t;
                        count++;
                        next += com.hexhaki.piece.mochi.MochiDraw.BUZZ_TILE_GAP;
                    }
                }
                for (int k = 0; k < count; k++) {
                    ages[k] = age - ages[k];
                    path[k * 3] -= ex;
                    path[k * 3 + 1] -= ey;
                    path[k * 3 + 2] -= ez;
                }
                com.hexhaki.piece.mochi.MochiDraw.buzzTiles(sink, path, ages, count, 5);
                double r = com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHEEL;
                if (caught < 0 || age < caught + 3) {
                    double form = Math.min(1.0, age / 4.0) * (caught < 0 ? 1.0 : 1.0 - (age - caught) / 3.0);
                    com.hexhaki.piece.mochi.MochiDraw.buzzWheel(sink, -ex, r - ey, rolled - ez, 0, 1, rolled, caught < 0 ? speed : 0.3, form, age, 3);
                    if (scorch) {
                        com.hexhaki.piece.mochi.MochiV2.scorchWheel(sink, -ex, r - ey, rolled - ez, 0, 1, rolled, caught < 0 ? speed : 0.3, form, age, 3);
                    }
                }
                if (caught < 0) {
                    HieShots.body(sink, -ex, -ey, 10.5 - ez);
                    return true;
                }
                double t = age - caught;
                double turns = scorch ? com.hexhaki.piece.mochi.MochiDraw.SCORCH_TURNS : com.hexhaki.piece.mochi.MochiDraw.BUZZ_TURNS;
                double[] arm = com.hexhaki.piece.mochi.MochiDraw.buzzArm(t, 0, 0, rolled, 0.0, new double[8], turns);
                boolean armOut = t <= com.hexhaki.piece.mochi.MochiDraw.BUZZ_END;
                if (t >= 2) {
                    // 4.8.2: the right arm is mochi (MochiFx.mochiArms hides the real one; MochiDraw.buzzUpperArm draws it)
                    com.hexhaki.piece.horo.AstralArt.hide = t < com.hexhaki.piece.mochi.MochiDraw.BUZZ_END ? 1 : 0;
                    ItoShots.posed(sink, "mochi_buzz", (float) t, 0.0, 0.0, rolled, 0.0, 0.9, rolled, ex, ey, ez, 0.0, 0.0);
                    com.hexhaki.piece.horo.AstralArt.hide = 0;
                }
                double[] bend = com.hexhaki.piece.mochi.MochiDraw.buzzBend(t, 0.0, new double[4], turns);
                // the living arm (bowing behind the hand, a wave up it); the preview's figure does not twist (posed takes no yaw): only the
                // shoulder the arm leaves from follows MochiDraw.buzzBodyYaw
                if (armOut) com.hexhaki.piece.mochi.MochiDraw.buzzUpperArm(sink, -ex, -ey, rolled - ez,
                    com.hexhaki.piece.mochi.MochiDraw.buzzBodyYaw(t, 0.0F, turns), 0.0, arm[0] - ex, arm[1] - ey, arm[2] - ez, arm[3], arm[4], arm[5],
                    com.hexhaki.piece.mochi.MochiDraw.buzzSwell(t), t, turns);
                if (armOut) com.hexhaki.piece.mochi.MochiDraw.buzzMace(sink, arm[0] - ex, arm[1] - ey, arm[2] - ez, arm[3], arm[4], arm[5], arm[6],
                    com.hexhaki.piece.mochi.MochiDraw.buzzSwell(t), bend[0], bend[1], bend[2], bend[3], t, 7, scorch);
                if (scorch && armOut) {
                    com.hexhaki.piece.mochi.MochiV2.scorchBall(sink, arm[0] + arm[3] * arm[6] - ex, arm[1] + arm[4] * arm[6] - ey, arm[2] + arm[5] * arm[6] - ez,
                        com.hexhaki.piece.mochi.MochiDraw.buzzBall(t) * com.hexhaki.piece.mochi.MochiDraw.LEAN_GIRTH, t, 7);
                }
                if (scorch) {
                    double col = com.hexhaki.piece.mochi.MochiV2.scorchColumnAlpha(t);
                    com.hexhaki.piece.mochi.MochiV2.scorchColumn(sink, -ex, -ey, rolled - ez, 6.5, col, t, 13);
                }
                // the one caught: before the blow where the wheel met them, after it stuck at the mace's end, in the crater after the slam
                double bx = 0;
                double by = 0;
                double bz = 10.5;
                if (t >= com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT) {
                    double[] st = com.hexhaki.piece.mochi.MochiDraw.buzzStuck(t, 0, 0, 0, rolled, 0.0, new double[3], turns,
                        scorch ? com.hexhaki.piece.mochi.MochiDraw.LEAN_GIRTH : 1.0);
                    bx = st[0];
                    by = st[1];
                    bz = st[2];
                }
                HieShots.body(sink, bx - ex, by - ey, bz - ez);
                if (t >= com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT && t < com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL + 4) {
                    double turn = Math.atan2(arm[5], arm[3]);
                    double a = Math.min(1.0, (t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_HIT) / 6.0)
                        * (1.0 - Math.max(0.0, (t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_WHIRL) / 4.0));
                    com.hexhaki.piece.mochi.MochiDraw.buzzVortex(sink, -ex, -ey, rolled - ez, turn, arm[6], scorch ? a * 0.4 : a);
                    if (scorch) {
                        com.hexhaki.piece.mochi.MochiV2.scorchWhirl(sink, -ex, -ey, rolled - ez, turn, arm[6], a, t, 9);
                    }
                }
                if (t >= com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM) {
                    com.hexhaki.piece.mochi.MochiDraw.buzzCrater(sink, bx - ex, -ey, bz - ez, t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 11,
                        scorch ? com.hexhaki.piece.mochi.MochiDraw.SCORCH_CRATER_SCALE : 1.0);
                    if (scorch) {
                        com.hexhaki.piece.mochi.MochiV2.scorchCrater(sink, bx - ex, -ey, bz - ez, t - com.hexhaki.piece.mochi.MochiDraw.BUZZ_SLAM, 15);
                    }
                }
            }
            case "mfirst" -> {
                // |mfirst:age:what[:c]: one's own move in first person, as client/mochi/MochiFx starts it there (the arm from below and
                // to the right of the view, 0.55 ahead); the camera at the eye (0, 1.62, 0) looking along +z
                String what = move.length > 3 ? move[3] : "punch";
                double sx = -0.4;
                double sy = 1.62 - 0.45;
                double sz = 0.45;
                switch (what) {
                    case "punch" -> {
                        // 4.8.2: as MochiFx: from the hand at the side of the view in to the crosshair (10 ahead)
                        double px = -0.5;
                        double py = 1.62 - 0.55;
                        double pz = 0.35;
                        double ax = -px;
                        double ay = 1.62 - py;
                        double az = 10.0 - pz;
                        double al = Math.sqrt(ax * ax + ay * ay + az * az);
                        com.hexhaki.piece.mochi.MochiDraw.punch(sink, px - ex, py - ey, pz - ez, ax / al, ay / al, az / al, 10.0, age, coat, 3, false,
                            true);
                    }
                    case "swell" -> {
                        // 4.8.2: as MochiFx.ownCorner, pointed in at the crosshair 12 ahead
                        double px = -0.52;
                        double py = 1.62 - 0.52;
                        double pz = 0.45;
                        double ax = -px;
                        double ay = 1.62 - py;
                        double az = 12.0 - pz;
                        double al = Math.sqrt(ax * ax + ay * ay + az * az);
                        com.hexhaki.piece.mochi.MochiDraw.swell(sink, px - ex, py - ey, pz - ez, ax / al, ay / al, az / al, Math.min(1.0, age / 60.0),
                            age, coat, 2, Double.NaN, com.hexhaki.piece.mochi.MochiDraw.OWN_FIST);
                    }
                    case "power" -> {
                        // 3.6.6 |mfirst:age:-:power[:punch[:side]]: Power Mochi's donuts where client/mochi/MochiFx.powerPlace puts them
                        // in one's own first person (2 ahead, 1.7 out, 0.55 low), a punch from side onto the crosshair 6 out
                        double punch = move.length > 4 ? Double.parseDouble(move[4]) : -1.0;
                        int side = move.length > 5 ? (int) Double.parseDouble(move[5]) : 0;
                        for (int k = 0; k < 2; k++) {
                            double px = k == 0 ? -1.7 : 1.7;
                            double py = 1.62 - 0.55 + 0.05 * Math.sin(age * 0.16 + k * 2.1);
                            double out = punch >= 0 && side == k ? com.hexhaki.piece.mochi.MochiV2.powerOut(punch) : 0.0;
                            com.hexhaki.piece.mochi.MochiV2.powerDonut(sink, px - ex, py - ey, 2.0 - ez, 0, 0, 1, age, -1.0, out, 7 + k * 7);
                            if (punch >= 0 && side == k) {
                                com.hexhaki.piece.mochi.MochiV2.powerPunch(sink, px - ex, py - ey, 2.0 - ez, -ex, 1.62 - ey, 6.0 - ez, punch, 21);
                            }
                        }
                    }
                    default -> {
                    }
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
