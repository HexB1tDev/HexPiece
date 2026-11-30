package com.hexhaki.piece.ship;

/**
 * 4.3.9 (the owner: "fucking fix it", of 4.3.8's underwater fog in a hold): a ship is not in the world, so the world's sea fills her hull
 * where she floats: seen from her hold, the sea's surface cut through it, the view was under water (fog, the water overlay, the bubbles,
 * the underwater sounds). Each client takes the world's water out of every block her hull holds dry (client/ship/ShipHold), as she
 * moves: this finds those blocks. Pure (no Minecraft API).
 *
 * <p>A world block is hers to keep dry when its middle lies, in her frame, in a place of her hull the sea
 * outside has not reached (ShipGrid.floodLevel over the sea's height there), or any of its corners or the middles of its sides lies in such a place (a block across
 * her inside wall), under the sea's surface. Every world block is asked (inverse mapping: however she is turned, no block inside her is
 * missed). 4.4.4 (the owner: "avoid as much lag as possible"): no longer the water inside her own blocks (her walls hide it): only her
 * dry inside changes as she sails, so an open boat changes nothing and a hull only its hold (each change rebuilds the world's
 * section there on the client).
 */
public final class ShipDry {
    private ShipDry() {
    }

    /** A world block found (x, y, z). */
    public interface Found {
        void block(int x, int y, int z);
    }

    /** Where across a block it is asked (its corners a little in from them, the middles of its sides). */
    static final double[] SPOT = {0.02, 0.5, 0.98};

    /** Whether a world point lies in her dry inside (or, if {@code solid}, in one of her blocks too), her sea {@code seaLocal} high. */
    static boolean holds(ShipPhysics s, double wx, double wy, double wz, double seaLocal, boolean solid, double[] local) {
        return holds(s, wx, wy, wz, seaLocal, solid, null, local);
    }

    /** As above, her cells in {@code skip} (if given) never: 4.5.7, the hidden ones (ShipGrid.hidden). */
    static boolean holds(ShipPhysics s, double wx, double wy, double wz, double seaLocal, boolean solid, boolean[] skip, double[] local) {
        s.toLocal(wx, wy, wz, local);
        ShipGrid g = s.grid;
        int cx = (int) Math.floor(local[0]);
        int cy = (int) Math.floor(local[1]);
        int cz = (int) Math.floor(local[2]);
        if (!g.inside(cx, cy, cz)) {
            return false;
        }
        int i = g.index(cx, cy, cz);
        if (skip != null && i < skip.length && skip[i]) {
            return false;
        }
        return g.cells[i] != 0 ? solid : g.floodLevel[i] >= seaLocal;
    }

    /** Every world block under the sea's surface {@code seaY} (world y) that her hull keeps dry, where she lies now. */
    public static void cover(ShipPhysics s, double seaY, Found out) {
        cover(s, seaY, null, out);
    }

    /**
     * 4.5.7: as above, leaving out the blocks whose dry place of hers is in {@code skip} (her hidden cells, ShipGrid.hidden: a closed
     * hold no one sees into), unless null.
     */
    public static void cover(ShipPhysics s, double seaY, boolean[] skip, Found out) {
        ShipGrid g = s.grid;
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        double[] w = new double[3];
        for (int k = 0; k < 8; k++) {
            s.toWorld((k & 1) == 0 ? 0 : g.sx, (k & 2) == 0 ? 0 : g.sy, (k & 4) == 0 ? 0 : g.sz, w);
            minX = Math.min(minX, w[0]);
            minY = Math.min(minY, w[1]);
            minZ = Math.min(minZ, w[2]);
            maxX = Math.max(maxX, w[0]);
            maxZ = Math.max(maxZ, w[2]);
        }
        int x0 = (int) Math.floor(minX);
        int x1 = (int) Math.floor(maxX);
        int z0 = (int) Math.floor(minZ);
        int z1 = (int) Math.floor(maxZ);
        int y0 = (int) Math.floor(minY);
        // only the blocks whose middle is under the surface
        int y1 = (int) Math.ceil(seaY - 0.5) - 1;
        double[] local = new double[3];
        double[] sea = new double[3];
        for (int z = z0; z <= z1; z++) {
            for (int x = x0; x <= x1; x++) {
                s.toLocal(x + 0.5, seaY, z + 0.5, sea);
                for (int y = y0; y <= y1; y++) {
                    if (holds(s, x + 0.5, y + 0.5, z + 0.5, sea[1], false, skip, local)) {
                        out.block(x, y, z);
                        continue;
                    }
                    // a block across her inside wall: any of its corners, the middles of its sides, at its middle height, in her dry
                    // inside (its water would stand into her hold)
                    for (int k = 0; k < 9; k++) {
                        if (k != 4 && holds(s, x + SPOT[k % 3], y + 0.5, z + SPOT[k / 3], sea[1], false, skip, local)) {
                            out.block(x, y, z);
                            break;
                        }
                    }
                }
            }
        }
    }
}
