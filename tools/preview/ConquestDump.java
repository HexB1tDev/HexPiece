import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.soru.ConquestMesh;
import com.hexhaki.piece.soru.ConquestRules;

/**
 * Conquest of the Sea's quads (soru/ConquestMesh) for tools/conquest_preview.py. Usage: ConquestDump radius age [eye x y z]. The scene
 * (5.3.7's drill): a player standing at the origin facing +z, the vortex leaving from over their right shoulder (ConquestRules.UP,
 * RIGHT, AHEAD) aimed at the point ConquestRules.AIM down the look, as the server sends it; its length and unwinding at {@code age} as
 * client/soru/ConquestFx draws them.
 */
public final class ConquestDump {
    public static void main(String[] args) {
        double radius = Double.parseDouble(args[0]);
        double age = Double.parseDouble(args[1]);
        double ex = args.length > 4 ? Double.parseDouble(args[2]) : 0.0;
        double ey = args.length > 4 ? Double.parseDouble(args[3]) : 0.0;
        double ez = args.length > 4 ? Double.parseDouble(args[4]) : 0.0;
        StringBuilder out = new StringBuilder();
        FireMesh.Sink sink = (xyz, argb) -> {
            for (int i = 0; i < 12; i++) {
                out.append(i % 3 == 0 ? xyz[i] + ex : i % 3 == 1 ? xyz[i] + ey : xyz[i] + ez).append(' ');
            }
            for (int i = 0; i < 4; i++) {
                out.append(Integer.toUnsignedString(argb[i])).append(i < 3 ? " " : "\n");
            }
        };
        // the eye at (0, 1.62, 0) looking +z: the right is -x
        double[] from = {-ConquestRules.RIGHT, 1.62 + ConquestRules.UP, ConquestRules.AHEAD};
        double[] aim = {0.0, 1.62, ConquestRules.AIM};
        double[] dir = {aim[0] - from[0], aim[1] - from[1], aim[2] - from[2]};
        double n = Math.sqrt(dir[0] * dir[0] + dir[1] * dir[1] + dir[2] * dir[2]);
        for (int i = 0; i < 3; i++) {
            dir[i] /= n;
        }
        double length = ConquestRules.length(age);
        double[] head = {from[0] + dir[0] * length, from[1] + dir[1] * length, from[2] + dir[2] * length};
        ConquestMesh.vortex(sink, head[0] - ex, head[1] - ey, head[2] - ez, dir[0], dir[1], dir[2], ConquestMesh.drawnLength(age),
            radius * ConquestMesh.drawnGirth(age), age, ConquestMesh.drawnFade(age), 7);
        System.out.print(out);
    }
}
