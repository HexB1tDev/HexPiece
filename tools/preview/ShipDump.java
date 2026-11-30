import com.hexhaki.piece.ship.ShipGrid;
import com.hexhaki.piece.ship.ShipPhysics;
import com.hexhaki.piece.ship.ShipRider;
import java.io.DataOutputStream;
import java.io.FileOutputStream;

/**
 * 4.3.8: a sloop (planks hull, a deck, a mast and a sail, a helm) on the sea, run by the game's own ship/ShipPhysics with someone walking
 * its deck by ship/ShipRider, for tools/ship_preview.py. The course: still at sea, full ahead, the rudder to starboard, straight again,
 * the rider walking from the stern to the bow and back.
 * java -cp build/preview:build/classes ShipDump OUT.bin seconds fps: writes the grid (sx, sy, sz, then each cell's palette index), then
 * the frame count, then each frame: the ship's x, y, z, yaw, pitch, roll, com x, y, z, and the rider's ship-local x, y, z and heading.
 */
public final class ShipDump {
    static final float[] FULL = {0, 0, 0, 1, 1, 1};

    public static void main(String[] a) throws Exception {
        // palette: 0 air, 1 planks, 2 log (mast), 3 white wool (sail), 4 the helm, 5 dark planks (the rail)
        int sx = 7;
        int sy = 12;
        int sz = 18;
        int[] cells = new int[sx * sy * sz];
        int[] block = {0, 1, 2, 3, 4, 5};
        float[] mass = {0, 0.5F, 0.6F, 0.1F, 0.5F, 0.5F};
        float[][] boxes = {null, FULL, {0.3F, 0, 0.3F, 0.7F, 1, 0.7F}, FULL, {0.2F, 0, 0.2F, 0.8F, 0.9F, 0.8F}, {0, 0, 0, 1, 0.5F, 1}};
        boolean[] tight = {false, true, false, true, false, false};
        ShipGrid probe = new ShipGrid(sx, sy, sz, cells.clone(), block, mass, boxes, tight);
        // the hull: narrowing to a bow at z 0 and a squared stern at z 17; floor at y 0, sides to y 2, a deck at y 2
        for (int z = 0; z < sz; z++) {
            int half = z < 5 ? 1 + z / 2 : 3;
            int lo = 3 - half;
            int hi = 3 + half;
            for (int x = lo; x <= hi; x++) {
                cells[probe.index(x, 0, z)] = 1;
                cells[probe.index(x, 2, z)] = 1;
                if (x == lo || x == hi || z == sz - 1 || z == 0) {
                    cells[probe.index(x, 1, z)] = 1;
                    cells[probe.index(x, 3, z)] = 5;
                }
            }
        }
        // the mast and the sail
        for (int y = 3; y < sy; y++) {
            cells[probe.index(3, y, 8)] = 2;
        }
        for (int y = 5; y < sy - 1; y++) {
            for (int x = 1; x <= 5; x++) {
                if (x != 3) {
                    cells[probe.index(x, y, 9)] = 3;
                }
            }
        }
        cells[probe.index(3, 3, 15)] = 4;
        ShipGrid g = new ShipGrid(sx, sy, sz, cells, block, mass, boxes, tight);
        ShipPhysics s = new ShipPhysics(g, 0, -1);
        ShipPhysics.World w = new ShipPhysics.World() {
            @Override
            public double water(double x, double y, double z) {
                return 63.0;
            }

            @Override
            public boolean solid(int x, int y, int z) {
                return y < 40;
            }
        };
        s.settle(w, 0, 63, 0);
        ShipRider r = new ShipRider(3.5, 3.0, 13.5);
        double seconds = Double.parseDouble(a[1]);
        int fps = Integer.parseInt(a[2]);
        int ticks = (int) Math.round(seconds * 20);
        int every = Math.max(1, 20 / fps);
        try (DataOutputStream o = new DataOutputStream(new FileOutputStream(a[0]))) {
            o.writeInt(sx);
            o.writeInt(sy);
            o.writeInt(sz);
            for (int c : cells) {
                o.writeByte(c);
            }
            o.writeInt(ticks / every + 1);
            double heading = Math.PI;
            for (int t = 0; t <= ticks; t++) {
                double sec = t / 20.0;
                s.throttle = sec < 2.0 ? 0.0 : 1.0;
                s.rudder = sec >= 6.0 && sec < 10.0 ? 1.0 : 0.0;
                // the rider walks to the bow (heading pi: along -Z), then back to the stern
                double fwd = 0.0;
                if (sec > 1.0 && sec < 4.0) {
                    heading = Math.PI;
                    fwd = 1.0;
                } else if (sec > 8.0 && sec < 11.0) {
                    heading = 0.0;
                    fwd = 1.0;
                }
                r.step(g, fwd, 0.0, heading, false, false, false);
                s.step(w, 0.05);
                if (t % every == 0) {
                    o.writeDouble(s.x);
                    o.writeDouble(s.y);
                    o.writeDouble(s.z);
                    o.writeDouble(s.yaw);
                    o.writeDouble(s.pitch);
                    o.writeDouble(s.roll);
                    o.writeDouble(g.comX);
                    o.writeDouble(g.comY);
                    o.writeDouble(g.comZ);
                    o.writeDouble(r.x);
                    o.writeDouble(r.y);
                    o.writeDouble(r.z);
                    o.writeDouble(heading);
                }
            }
        }
    }
}
