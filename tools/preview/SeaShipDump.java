import java.io.File;

/**
 * 5.3.8: the sea's own ships' looks (tools/sea_ship_preview.py): for each "hull:side:seed" given, her texture painted as the game
 * paints her (fleet/ShipLook.compose: her original paint, her heraldic sails and her crew's flag, fleet/SeaFlags) written to
 * OUT_DIR/hull-seed.png, and her name (fleet/SeaShips.name) printed.
 *
 * Usage: java -cp build/classes:build/hexpiece-*.jar SeaShipDump OUT_DIR hull:pirate|marine:seed ...
 */
public final class SeaShipDump {
    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        dir.mkdirs();
        for (int i = 1; i < args.length; i++) {
            String[] part = args[i].split(":");
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get(part[0]).bare;
            boolean pirate = part[1].equals("pirate");
            long seed = Long.parseLong(part[2]);
            java.awt.image.BufferedImage img;
            try (java.io.InputStream in = SeaShipDump.class.getResourceAsStream("/assets/hexpiece/textures/entity/ship/" + part[0] + ".png")) {
                img = javax.imageio.ImageIO.read(in);
            }
            int w = img.getWidth();
            int h = img.getHeight();
            int[] atlas = img.getRGB(0, 0, w, h, null, 0, w);
            byte[] flag = com.hexhaki.piece.fleet.SeaFlags.of(pirate, seed);
            int[] painted = com.hexhaki.piece.fleet.ShipLook.compose(atlas, w, h, bare, com.hexhaki.piece.fleet.ShipLook.originalPaint(bare), flag,
                com.hexhaki.piece.fleet.ShipLook.HERALDIC, "");
            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            out.setRGB(0, 0, w, h, painted, 0, w);
            javax.imageio.ImageIO.write(out, "png", new File(dir, part[0] + "-" + seed + ".png"));
            System.out.println(part[0] + "-" + seed + "\t" + com.hexhaki.piece.fleet.SeaShips.name(pirate, seed));
        }
    }
}
