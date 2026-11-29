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
 * 4.2.5: a Lord of the Coast swimming a set course, drawn as client/npc/LordRenderer draws it (lord/LordLook, LordPose, LordTrail: the
 * very same code), for tools/lord_swim_preview.py. Its head moves as server/npc/LordOfTheCoast steers it: on along its heading at
 * LordRules.ROAM (hunting LordRules.HUNT), turning no tighter than LordRules.turn allows, pitching at most 2.5 degrees a tick; the
 * course: roaming deep, straight, a long turn; then hunting, up to the surface turning back, at the surface, slowing to a stop (it coils). java -cp build/preview:build/classes LordSwimDump OUT.bin
 * size tick [tick ...]: writes the frame count, then each frame's tick, its head (x, y, z), its swim, then every vertex (x, y, z).
 */
public final class LordSwimDump {
    /** The tick the lunge begins (it stopped at 440 and has coiled). */
    static final int STRIKE = 490;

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
        double xo = x;
        double yo = y;
        double zo = z;
        double yawO = yaw;
        double pitchO = pitch;
        try (DataOutputStream o = new DataOutputStream(new FileOutputStream(a[0]))) {
            o.writeInt(wanted.length);
            for (int tick = 0; tick <= last; tick++) {
                // the course: roaming deep, straight then a long turn; then hunting: up to the surface, turning back; at the surface at
                // its prey; slowing to a stop there (it coils to strike)
                boolean hunting = tick >= 260;
                double wantV = tick < 440 ? hunting ? LordRules.HUNT : LordRules.ROAM : 0.0;
                double turn = LordRules.turn(v, size);
                double steer = tick < 80 ? 0.0 : tick < 260 ? turn : tick < 360 ? -turn : 0.0;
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
                v += (wantV - v) * 0.15;
                double yr = Math.toRadians(yaw);
                double pr = Math.toRadians(pitch);
                x += -Math.sin(yr) * Math.cos(pr) * v;
                y += -Math.sin(pr) * v;
                z += Math.cos(yr) * Math.cos(pr) * v;
                y = Math.min(y, ceiling - lift);
                look.tick(tick, x, y, z, xo, yo, zo, lift, size);
                for (int w : wanted) {
                    if (w != tick) {
                        continue;
                    }
                    double partial = 0.5;
                    double swim = look.swim(partial);
                    // from STRIKE on, the owner's lunge (as the server begins it once it has coiled), eased as the renderer eases it
                    int shot = tick >= STRIKE ? LordAnims.LUNGE : -1;
                    double age = tick - STRIKE + partial;
                    double weight = shot < 0 ? 0.0 : smooth(age / 3.0) * smooth((anims.seconds(shot) * 20.0 - age) / 5.0);
                    pose.mix(anims, swim, (tick + partial) / 20.0, look.swimSeconds(partial), shot, age / 20.0, weight);
                    swim *= 1.0 - weight;
                    pose.skin(pos, nrm);
                    double by = Math.toRadians(yawO + (yaw - yawO) * partial);
                    double bp = Math.toRadians((pitchO + (pitch - pitchO) * partial) * (1.0 - pose.coil * 0.8));
                    double ox = xo + (x - xo) * partial;
                    double oy = yo + (y - yo) * partial;
                    double oz = zo + (z - zo) * partial;
                    look.trail.frame(ox, oy, oz, 0.0, lift, 0.0, -Math.sin(by) * Math.cos(bp), -Math.sin(bp), Math.cos(by) * Math.cos(bp), swim,
                        LordRules.LENGTH * size + 4.0, LordTrail.SMOOTH * size);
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
