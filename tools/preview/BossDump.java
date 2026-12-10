import com.hexhaki.piece.beast.BeastRig;
import com.hexhaki.piece.boss.BossPose;

/**
 * 5.6.2: a legendary boss's bones as the game lays them (boss/BossPose over beast/BeastRig) for tools/boss_view.py. Args: model clip
 * seconds [mark-bone] [slap-seconds]. Prints "B name rx ry rz px py pz sx sy sz" and "M x y z" (the mark bone's middle, model frame).
 */
public final class BossDump {
    public static void main(String[] args) {
        BossPose pose = new BossPose(args[0]);
        double slap = args.length > 4 ? Double.parseDouble(args[4]) : -1.0;
        // 5.6.7: its life (boss/BossMotion) from BOSS_LIFE="age,markX,markY,markZ,reach,hurt,moving" (its frame, blocks)
        String life = System.getenv("BOSS_LIFE");
        if (life != null && !life.isEmpty()) {
            String[] v = life.split(",");
            pose.life.age = Double.parseDouble(v[0]);
            pose.life.markX = Double.parseDouble(v[1]);
            pose.life.markY = Double.parseDouble(v[2]);
            pose.life.markZ = Double.parseDouble(v[3]);
            pose.life.reach = Double.parseDouble(v[4]);
            pose.life.hurt = v.length > 5 ? Double.parseDouble(v[5]) : 0.0;
            pose.life.moving = v.length > 6 ? Double.parseDouble(v[6]) : 0.0;
        }
        double[][] bones = pose.compute(args[1], Double.parseDouble(args[2]), null, 0.0, slap);
        BeastRig rig = pose.rig();
        for (int i = 0; i < rig.size(); i++) {
            StringBuilder line = new StringBuilder("B ").append(rig.names[i]);
            for (double v : bones[i]) {
                line.append(' ').append(v);
            }
            System.out.println(line);
        }
        if (args.length > 3 && rig.index(args[3]) >= 0) {
            double[][] mats = new double[rig.size()][12];
            rig.solve(bones, mats);
            int i = rig.index(args[3]);
            double[] c = rig.centre(i);
            double[] m = new double[3];
            BeastRig.apply(mats[i], c[0], c[1], c[2], m);
            System.out.println("M " + m[0] + " " + m[1] + " " + m[2]);
        }
    }
}
