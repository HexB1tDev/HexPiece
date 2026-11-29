import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import java.io.DataOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;

/**
 * 4.2.4: the Lord of the Coast posed and placed as the game places it (lord/LordPose.place: the entity's own frame, blocks, +Z ahead,
 * its feet at y 0), for tools/lord_preview.py: java -cp build/preview:build/classes LordDump OUT.bin swim idleSec swimSec shot shotSec
 * shotWeight size pitch. Writes the vertex count, then x, y, z of every vertex (floats), then the mouth's place.
 */
public final class LordDump {
    public static void main(String[] a) throws Exception {
        LordModel model = LordModel.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord.bin"));
        LordAnims anims = LordAnims.read(new FileInputStream("src/main/resources/assets/hexhaki/lord/lord_anims.bin"));
        LordPose pose = new LordPose(model);
        pose.mix(anims, Double.parseDouble(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3]), Integer.parseInt(a[4]),
            Double.parseDouble(a[5]), Double.parseDouble(a[6]));
        double size = Double.parseDouble(a[7]);
        double pitch = Double.parseDouble(a[8]);
        float[] pos = new float[model.vertices() * 3];
        pose.skin(pos, null);
        try (DataOutputStream out = new DataOutputStream(new FileOutputStream(a[0]))) {
            out.writeInt(model.vertices());
            double[] p = new double[3];
            for (int v = 0; v < model.vertices(); v++) {
                p[0] = pos[v * 3];
                p[1] = pos[v * 3 + 1];
                p[2] = pos[v * 3 + 2];
                double[] q = pose.place(p, size, pitch, LordRules.HEIGHT * 0.5);
                out.writeFloat((float) q[0]);
                out.writeFloat((float) q[1]);
                out.writeFloat((float) q[2]);
            }
            double[] mouth = pose.place(pose.mouth(), size, pitch, LordRules.HEIGHT * 0.5);
            out.writeFloat((float) mouth[0]);
            out.writeFloat((float) mouth[1]);
            out.writeFloat((float) mouth[2]);
        }
    }
}
