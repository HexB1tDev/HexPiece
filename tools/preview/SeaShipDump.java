/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
import java.io.File;

/**
 * 5.3.8: the sea's own ships' looks (tools/sea_ship_preview.py): for each "hull:side:seed" given, her texture painted as the game
 * paints her (fleet/ShipLook.compose: her original paint, her heraldic sails and her crew's flag, fleet/SeaFlags) written to
 * OUT_DIR/hull-seed.png, and her name (fleet/SeaShips.name) printed.
 *
 * 5.5.1: side "civilian": a passenger ship (server/SeaShipsServer.launch: a white flag, plain canvas where her hull has it, a
 * merchant's name), and the sockets she has fitted (all but her guns) printed after her name.
 *
 * Usage: java -cp build/classes:build/hexpiece-*.jar SeaShipDump OUT_DIR hull:pirate|marine|civilian:seed ...
 */
public final class SeaShipDump {
    public static void main(String[] args) throws Exception {
        File dir = new File(args[0]);
        dir.mkdirs();
        for (int i = 1; i < args.length; i++) {
            String[] part = args[i].split(":");
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get(part[0]).bare;
            boolean pirate = part[1].equals("pirate");
            boolean civilian = part[1].equals("civilian");
            long seed = Long.parseLong(part[2]);
            java.awt.image.BufferedImage img;
            try (java.io.InputStream in = SeaShipDump.class.getResourceAsStream("/assets/hexpiece/textures/entity/ship/" + part[0] + ".png")) {
                img = javax.imageio.ImageIO.read(in);
            }
            int w = img.getWidth();
            int h = img.getHeight();
            int[] atlas = img.getRGB(0, 0, w, h, null, 0, w);
            byte[] flag = civilian ? com.hexhaki.piece.fleet.SeaFlags.civilian(seed) : com.hexhaki.piece.fleet.SeaFlags.of(pirate, seed);
            int sails = civilian && com.hexhaki.piece.fleet.ShipLook.validCloth(bare, 0, com.hexhaki.piece.fleet.ShipLook.PLAIN)
                ? com.hexhaki.piece.fleet.ShipLook.PLAIN : com.hexhaki.piece.fleet.ShipLook.HERALDIC;
            int[] painted = com.hexhaki.piece.fleet.ShipLook.compose(atlas, w, h, bare, com.hexhaki.piece.fleet.ShipLook.originalPaint(bare), flag,
                sails, "");
            java.awt.image.BufferedImage out = new java.awt.image.BufferedImage(w, h, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            out.setRGB(0, 0, w, h, painted, 0, w);
            javax.imageio.ImageIO.write(out, "png", new File(dir, part[0] + "-" + seed + ".png"));
            StringBuilder fit = new StringBuilder();
            for (com.hexhaki.piece.fleet.ShipType.Slot slot : bare.slots) {
                if (!civilian || !(slot.kind().contains("cannon") || slot.kind().contains("turret"))) {
                    fit.append(fit.length() == 0 ? "" : ",").append(slot.socket());
                }
            }
            System.out.println(part[0] + "-" + seed + "\t" + (civilian ? com.hexhaki.piece.fleet.SeaShips.civilianName(seed)
                : com.hexhaki.piece.fleet.SeaShips.name(pirate, seed)) + "\t" + fit);
        }
    }
}
