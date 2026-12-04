import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.ShipClips;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import java.util.Map;

/**
 * 4.9.5: a ship's bones as the game lays them (fleet/ShipPose) and her guns' muzzles as the game fires them (fleet/GunAim), for
 * tools/fleet_view.py. Usage: FleetDump id seconds way sail anchor rudder gunYaw gunPitch sinceFired [sinceHurt sinking]. Prints "B bone rx ry rz px py pz
 * sx sy sz", "M gun muzzle x y z dx dy dz" (her frame, blocks) and "P point x y z".
 */
public final class FleetDump {
    public static void main(String[] a) {
        String id = a[0];
        ShipType t = ShipTypes.get(id);
        int n = t.guns.size();
        float[] yaw = new float[n];
        float[] pitch = new float[n];
        double[] since = new double[n];
        java.util.Arrays.fill(yaw, Float.parseFloat(a[6]));
        java.util.Arrays.fill(pitch, Float.parseFloat(a[7]));
        java.util.Arrays.fill(since, Double.parseDouble(a[8]));
        ShipPose pose = new ShipPose(t, ShipClips.get(id));
        Map<String, double[]> bones = pose.compute(Double.parseDouble(a[1]), Double.parseDouble(a[2]), Double.parseDouble(a[3]),
            Double.parseDouble(a[4]), Double.parseDouble(a[5]), yaw, pitch, since, a.length > 9 ? Double.parseDouble(a[9]) : 99.0,
            a.length > 10 ? Double.parseDouble(a[10]) : -1.0);
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, double[]> e : bones.entrySet()) {
            out.append("B ").append(e.getKey());
            for (double v : e.getValue()) {
                out.append(' ').append(v);
            }
            out.append('\n');
        }
        double[] pos = new double[3];
        double[] dir = new double[3];
        for (ShipType.Gun g : t.guns) {
            for (String m : g.muzzles()) {
                double r = 0.0;
                GunAim.muzzle(t, g, m, Math.toRadians(yaw[0]), Math.toRadians(pitch[0]), r, pos, dir);
                out.append("M ").append(g.id()).append(' ').append(m).append(' ').append(pos[0]).append(' ').append(pos[1]).append(' ')
                    .append(pos[2]).append(' ').append(dir[0]).append(' ').append(dir[1]).append(' ').append(dir[2]).append('\n');
            }
        }
        for (ShipType.Point p : t.points.values()) {
            out.append("P ").append(p.name()).append(' ').append(p.x()).append(' ').append(p.y()).append(' ').append(p.z()).append('\n');
        }
        System.out.print(out);
    }
}
