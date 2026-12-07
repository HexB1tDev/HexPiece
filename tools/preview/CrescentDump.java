import com.hexhaki.piece.sword.CrescentCut;
import com.hexhaki.piece.sword.SlashMesh;

/**
 * 5.3.3: Napoleon's slash (sword/CrescentCut) as the game builds it, for tools/crescent_preview.py: round the middle (0, 1, 0), the
 * striker facing +z. Usage: CrescentDump colourHex height ticks...; prints "t ticks" then one line a quad: 12 coordinates, 4 ARGB.
 */
public final class CrescentDump {
    public static void main(String[] args) {
        int colour = Integer.parseUnsignedInt(args[0], 16);
        double height = Double.parseDouble(args[1]);
        StringBuilder text = new StringBuilder();
        for (int i = 2; i < args.length; i++) {
            double ticks = Double.parseDouble(args[i]);
            SlashMesh.Quads q = new SlashMesh.Quads();
            CrescentCut.build(q, new double[] {0.0, 1.0, 0.0}, 0.0, 1.0, height, colour, ticks);
            text.append("t ").append(ticks).append('\n');
            for (int k = 0; k < q.n; k++) {
                for (int j = 0; j < 12; j++) {
                    text.append(q.v[k * 12 + j]).append(' ');
                }
                for (int j = 0; j < 4; j++) {
                    text.append(Integer.toUnsignedString(q.c[k * 4 + j])).append(j < 3 ? " " : "\n");
                }
            }
        }
        System.out.print(text);
    }
}
