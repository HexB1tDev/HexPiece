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
import com.hexhaki.piece.fist.MeetRules;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.ui.ClashBarView;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * The tug's bar over KingShots' frames of a meeting, as client/fist/MeetFx shows it to the one who wins: {@code FistBar FOLDER/} (a frame a
 * tick from tick 0, KingShots {@code meet_A_B}, 640 wide), the GUI 427 by 240.
 */
public final class FistBar {
    public static void main(String[] args) throws Exception {
        int touch = MeetRules.meets(MeetRules.APART);
        for (int t = touch; t <= touch + KingShots.WON + 40; t++) {
            File file = new File(args[0], String.format("%04d.png", t));
            if (!file.exists()) {
                break;
            }
            double since = t - touch;
            double over = since - KingShots.WON;
            ClashBarView.State s = new ClashBarView.State();
            s.mine = Math.min(1.0, since < 25 ? -0.28 * Math.sin(Math.PI * since / 25.0) : (since - 25.0) / (KingShots.WON - 25.0));
            s.myColor = 0xFF000000 | HakiColour.RED.rim;
            s.foeColor = 0xFF000000 | HakiColour.STRENGTH.rim;
            s.myName = "You";
            s.foeName = "Rival";
            s.shown = Math.min(1.0, since / MeetRules.TELLS);
            s.age = since;
            s.tap = over >= 0 || since < MeetRules.TELLS ? 0.0 : 1.0 - 0.2 * (t % 3);
            s.left = (int) Math.max(0, Math.ceil((MeetRules.TELLS + MeetRules.GAME_MOST - since) / 20.0));
            s.won = over >= 0 ? 1 : 0;
            s.since = over >= 0 ? over : -1.0;
            BufferedImage frame = ImageIO.read(file);
            BufferedImage out = new BufferedImage(frame.getWidth(), frame.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = out.createGraphics();
            g.drawImage(frame, 0, 0, null);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
            g.scale(1.5, 1.5);
            ClashBarView.draw(new UiPreview.ImageCanvas(g), (int) Math.ceil(frame.getWidth() / 1.5), frame.getHeight() * 2 / 3, s);
            g.dispose();
            ImageIO.write(out, "png", file);
        }
    }
}
