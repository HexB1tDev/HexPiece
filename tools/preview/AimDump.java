import com.hexhaki.piece.gun.GunAimView;
import com.hexhaki.piece.gun.GunAnims;
import com.hexhaki.piece.gun.GunRules;

/**
 * 4.2.1: prints GunAimView's first-person aims as JSON for tools/aim_preview.py: the rise (aim 0 to 1), the shot and its kick, the
 * reload with the left hand and the ball. java -cp build/preview:build/classes AimDump [slim]
 */
public final class AimDump {
    public static void main(String[] args) {
        boolean slim = args.length > 0 && args[0].equals("slim");
        StringBuilder out = new StringBuilder("{\"rise\": [");
        for (int i = 0; i <= 6; i++) {
            out.append(i == 0 ? "" : ", ").append(view("aim " + i / 6.0, GunAimView.view(i / 6.0F, GunAnims.HOLD, 0, slim, 0, 0)));
        }
        out.append("], \"fire\": [");
        int fire = GunAnims.FIRE + GunAnims.bucket(0);
        for (int t = 0; t <= GunAnims.FIRE_TICKS; t++) {
            out.append(t == 0 ? "" : ", ").append(view("fire t" + t, GunAimView.view(1, fire, t, slim, 0, 0)));
        }
        out.append("], \"reload\": [");
        for (int t = 0; t <= GunRules.RELOAD; t += 2) {
            out.append(t == 0 ? "" : ", ").append(view("reload t" + t, GunAimView.view(1, GunAnims.RELOAD, t, slim, 0, 0)));
        }
        // every half tick of the shot and the reload and every step of the rise, for the checks (tools/aim_preview.py)
        out.append("], \"all\": [");
        boolean first = true;
        for (int i = 0; i <= 20; i++) {
            out.append(first ? "" : ", ").append(view("aim " + i / 20.0, GunAimView.view(i / 20.0F, GunAnims.HOLD, 0, slim, 0, 0)));
            first = false;
        }
        for (float t = 0; t <= GunAnims.FIRE_TICKS; t += 0.5F) {
            out.append(", ").append(view("fire t" + t, GunAimView.view(1, fire, t, slim, 0, 0)));
        }
        for (float t = 0; t <= GunRules.RELOAD; t += 0.5F) {
            out.append(", ").append(view("reload t" + t, GunAimView.view(1, GunAnims.RELOAD, t, slim, 0, 0)));
        }
        System.out.println(out.append("]}"));
    }

    static String view(String label, GunAimView.View v) {
        return "{\"label\": \"" + label + "\", \"gun\": " + json(v.gun()) + ", \"right\": " + json(v.right()) + ", \"left\": " + json(v.left())
            + ", \"ball\": " + json(v.ball()) + ", \"ballIn\": " + v.ballIn() + ", \"kick\": " + v.kick() + ", \"muzzle\": ["
            + v.muzzle()[0] + ", " + v.muzzle()[1] + ", " + v.muzzle()[2] + "]}";
    }

    static String json(float[][] steps) {
        if (steps == null) {
            return "null";
        }
        StringBuilder b = new StringBuilder("[");
        for (int i = 0; i < steps.length; i++) {
            b.append(i == 0 ? "" : ", ").append("[");
            for (int k = 0; k < steps[i].length; k++) {
                b.append(k == 0 ? "" : ", ").append(steps[i][k]);
            }
            b.append("]");
        }
        return b.append("]").toString();
    }
}
