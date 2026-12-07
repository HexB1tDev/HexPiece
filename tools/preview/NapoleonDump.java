import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.soru.HomieModel;
import com.hexhaki.piece.soru.SoruArt;
import java.io.FileInputStream;
import java.util.Locale;

/**
 * 5.3.2: Napoleon's two forms as soru/SoruArt draws them (the hat, the longsword), in their own units, for tools/napoleon_preview.py to
 * pose through the game's own head and hand chains. One line per quad: x y z four times, then the four colours (ARGB, hex).
 * <p>
 * Usage (from the repository's root): {@code java -cp <classes>:build/preview NapoleonDump <hat|sword> <blade> <coat> <dye or -1> <pop>
 * <age>}
 */
public final class NapoleonDump {
    private NapoleonDump() {
    }

    public static void main(String[] args) throws Exception {
        HomieModel model;
        try (FileInputStream in = new FileInputStream("src/main/resources/assets/hexhaki/soru/homies.hom")) {
            model = HomieModel.read(in);
        }
        String form = "sword".equals(args[0]) ? HomieModel.NAPOLEON_SWORD : HomieModel.NAPOLEON_HAT;
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.scale = 1.0;
        pose.blade = Double.parseDouble(args[1]);
        pose.coat = Double.parseDouble(args[2]);
        pose.dye = Integer.parseInt(args[3]);
        pose.pop = Double.parseDouble(args[4]);
        pose.age = Double.parseDouble(args[5]);
        pose.light = 1.0;
        pose.alpha = 1.0;
        pose.seed = 5;
        StringBuilder out = new StringBuilder();
        FireMesh.Sink sink = (xyz, argb) -> {
            for (double v : xyz) {
                out.append(String.format(Locale.ROOT, "%.5f ", v));
            }
            for (int c : argb) {
                out.append(Integer.toHexString(c)).append(' ');
            }
            out.append('\n');
        };
        SoruArt.homie(sink, model.form(form), pose);
        System.out.print(out);
    }
}
