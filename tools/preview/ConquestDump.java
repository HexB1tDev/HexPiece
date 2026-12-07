import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.soru.ConquestMesh;

/** 5.3.4: Conquest of the Sea's quads (soru/ConquestMesh) for tools/conquest_preview.py. Usage: ConquestDump vortex|blast radius age [eye x y z]. */
public final class ConquestDump {
    public static void main(String[] args) {
        String what = args[0];
        double radius = Double.parseDouble(args[1]);
        double age = Double.parseDouble(args[2]);
        double ex = args.length > 5 ? Double.parseDouble(args[3]) : 0.0;
        double ey = args.length > 5 ? Double.parseDouble(args[4]) : 0.0;
        double ez = args.length > 5 ? Double.parseDouble(args[5]) : 0.0;
        StringBuilder out = new StringBuilder();
        FireMesh.Sink sink = (xyz, argb) -> {
            for (int i = 0; i < 12; i++) {
                out.append(i % 3 == 0 ? xyz[i] + ex : i % 3 == 1 ? xyz[i] + ey : xyz[i] + ez).append(' ');
            }
            for (int i = 0; i < 4; i++) {
                out.append(Integer.toUnsignedString(argb[i])).append(i < 3 ? " " : "\n");
            }
        };
        // the scene: the head at (0, 1.5, 6) in world, flying +z; the eye at (ex, ey, ez): coordinates relative to it
        if (what.equals("vortex")) {
            ConquestMesh.vortex(sink, 0.0 - ex, 1.5 - ey, 6.0 - ez, 0, 0, 1, radius, age, 1.0, 7);
        } else {
            ConquestMesh.blast(sink, 0.0 - ex, 1.5 - ey, 6.0 - ez, radius, age, 7);
        }
        System.out.print(out);
    }
}
