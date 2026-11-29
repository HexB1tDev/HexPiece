import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordLook;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import com.hexhaki.piece.lord.LordTrail;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/**
 * 4.2.5, 4.3.2: a Lord of the Coast swimming a set course, drawn as client/npc/LordRenderer draws it (lord/LordLook, LordPose, LordTrail:
 * the very same code), for tools/lord_swim_preview.py. Its head moves as server/npc/LordOfTheCoast steers it: on along its heading,
 * turning no tighter than LordRules.turn allows, pitching at most 2.5 degrees a tick. The course: roaming deep, a turn; hunting, up to
 * the surface; a bite as it swims (STRIKE_BITE), a lunge and its dash (STRIKE_LUNGE), then a breach (LEAP: out of the water and back,
 * its way not kept out of the water). java -cp build/preview:build/classes LordSwimDump OUT.bin size tick [tick ...]: writes the frame
 * count, then each frame's tick, its head (x, y, z), its swim, its yaw, then every vertex (x, y, z).
 */
public final class LordSwimDump {
    static final int STRIKE_BITE = 300;
    static final int STRIKE_LUNGE = 330;
    static final int LEAP = 372;
    static final int LEAP_TAKEOFF = LEAP + 8;

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    public static void main(String[] a) throws Exception {
        LordModel model = LordModel.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord.bin"));
        LordAnims anims = LordAnims.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord_anims.bin"));
        double size = Double.parseDouble(a[1]);
        int[] wanted = new int[a.length - 2];
        int last = 0;
        for (int i = 2; i < a.length; i++) {
            wanted[i - 2] = Integer.parseInt(a[i]);
            last = Math.max(last, wanted[i - 2]);
        }
        LordPose pose = new LordPose(model);
        LordLook look = new LordLook();
        float[] pos = new float[model.vertices() * 3];
        float[] nrm = new float[model.vertices() * 3];
        float[] out = new float[model.vertices() * 3];
        float[] outN = new float[model.vertices() * 3];
        double lift = LordRules.HEIGHT * 0.5;
        // its feet; the surface at y 0: the head roaming deep (LordRules.under its size)
        double deep = LordRules.under(size);
        double x = 0.0;
        double y = -deep - lift;
        double z = 0.0;
        double yaw = 0.0;
        double pitch = 0.0;
        double v = LordRules.ROAM;
        double vy = 0.0;
        double vh = 0.0;
        boolean flying = false;
        double xo = x;
        double yo = y;
        double zo = z;
        double yawO = yaw;
        double pitchO = pitch;
        try (DataOutputStream o = new DataOutputStream(new FileOutputStream(a[0]))) {
            o.writeInt(wanted.length);
            for (int tick = 0; tick <= last; tick++) {
                boolean hunting = tick >= 200;
                double wantV = hunting ? LordRules.HUNT : LordRules.ROAM;
                double turn = LordRules.turn(v, size);
                double steer = tick < 80 ? 0.0 : tick < 200 ? turn : tick < 260 ? -turn : tick < 300 ? turn * 0.3 : 0.0;
                double head = y + lift;
                double ceiling = hunting ? -1.0 : -deep;
                double wantPitch = hunting && head < ceiling - 0.5 ? -25.0 : head > ceiling ? 8.0 : 0.0;
                xo = x;
                yo = y;
                zo = z;
                yawO = yaw;
                pitchO = pitch;
                yaw += steer;
                pitch += Math.max(-2.5, Math.min(2.5, wantPitch - pitch));
                // the lunge's dash
                int lungeAge = tick - STRIKE_LUNGE;
                if (lungeAge >= 6 && lungeAge < LordRules.LUNGE_AT) {
                    v = Math.max(v, 0.45 * size * 0.6);
                } else {
                    v += (wantV - v) * 0.15;
                }
                double yr = Math.toRadians(yaw);
                double pr = Math.toRadians(pitch);
                if (tick == LEAP_TAKEOFF) {
                    flying = true;
                    vy = 1.05 * Math.pow(size, 0.25);
                    vh = 0.5 * size;
                }
                if (flying) {
                    // as the server throws it (LEAP_AHEAD 0.5 a size ahead, LEAP_UP up), the air slowing it as any falling body
                    x += -Math.sin(yr) * vh;
                    z += Math.cos(yr) * vh;
                    vh *= 0.91;
                    y += vy;
                    vy = (vy - 0.08) * 0.98;
                    if (y + lift < -1.0 && vy < 0) {
                        flying = false;
                        y = -1.0 - lift;
                    }
                } else {
                    x += -Math.sin(yr) * Math.cos(pr) * v;
                    y += -Math.sin(pr) * v;
                    z += Math.cos(yr) * Math.cos(pr) * v;
                    y = Math.min(y, ceiling - lift);
                }
                int shot = tick >= LEAP && tick < LEAP + LordRules.JUMP_TICKS ? LordAnims.JUMP
                    : tick >= STRIKE_LUNGE && tick < STRIKE_LUNGE + LordRules.LUNGE_TICKS ? LordAnims.LUNGE
                    : tick >= STRIKE_BITE && tick < STRIKE_BITE + LordRules.BITE_TICKS ? LordAnims.BITE : -1;
                boolean inWater = y + lift < 0.0 && shot != LordAnims.JUMP;
                look.tick(tick, x, y, z, xo, yo, zo, lift, size, inWater);
                for (int w : wanted) {
                    if (w != tick) {
                        continue;
                    }
                    double partial = 0.5;
                    double swim = look.swim(partial);
                    int start = shot == LordAnims.JUMP ? LEAP : shot == LordAnims.LUNGE ? STRIKE_LUNGE : STRIKE_BITE;
                    double age = tick - start + partial;
                    double weight = shot < 0 ? 0.0 : smooth(age / 3.0) * smooth((anims.seconds(shot) * 20.0 - age) / 5.0);
                    double rear = shot < 0 ? 0.0 : LordRules.rear(shot, age) * LordRules.REAR * size;
                    pose.mix(anims, swim, (tick + partial) / 20.0, look.swimSeconds(partial), shot, age / 20.0, weight);
                    pose.skin(pos, nrm);
                    double by = Math.toRadians(yawO + (yaw - yawO) * partial);
                    double bp = Math.toRadians((pitchO + (pitch - pitchO) * partial) * (1.0 - pose.coil * 0.8));
                    double[] f = LordRules.flight(-Math.sin(by) * Math.cos(bp), -Math.sin(bp), Math.cos(by) * Math.cos(bp), x - xo, y - yo, z - zo,
                        flying);
                    double ox = xo + (x - xo) * partial;
                    double oy = yo + (y - yo) * partial;
                    double oz = zo + (z - zo) * partial;
                    look.trail.frame(ox, oy, oz, 0.0, lift, 0.0, f[0], f[1], f[2], swim,
                        LordRules.LENGTH * size + 4.0, LordTrail.SMOOTH * size, rear, LordRules.NECK * size, 3.0 * size);
                    LordLook.lay(model, pose, size, pos, nrm, look.trail, out, outN);
                    o.writeInt(tick);
                    o.writeFloat((float) ox);
                    o.writeFloat((float) (oy + lift));
                    o.writeFloat((float) oz);
                    o.writeFloat((float) swim);
                    o.writeFloat((float) Math.toDegrees(by));
                    for (int k = 0; k < model.vertices() * 3; k += 3) {
                        o.writeFloat((float) (out[k] + ox));
                        o.writeFloat((float) (out[k + 1] + oy));
                        o.writeFloat((float) (out[k + 2] + oz));
                    }
                }
            }
        }
    }
}
