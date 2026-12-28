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

import com.hexhaki.piece.client.gun.GunSight;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunRules;
import com.hexhaki.piece.ui.ScopeView;

/** The view through the Dead Reckoning's glass (ui/ScopeView) over a stand-in view, as the rifle comes up, at three window sizes. Usage: ScopePreview out-dir */
public final class ScopePreview {
    public static void main(String[] args) throws Exception {
        new java.io.File(args[0]).mkdirs();
        double[][] shots = {{427, 240, 0.7, 30.0}, {427, 240, 1.0, 30.0}, {640, 360, 1.0, 200.0}, {480, 200, 1.0, 95.0}};
        for (int i = 0; i < shots.length; i++) {
            int w = (int) shots[i][0];
            int h = (int) shots[i][1];
            double aim = shots[i][2];
            double yaw = shots[i][3];
            UiPreview.save(args[0], "scope-" + i, w * 2, h * 2, 1, c -> {
                c.scale(2.0F);
                double z = 1.0 / (1.0 - GunRules.of(Gun.DEAD_RECKONING).zoom() * aim);
                c.gradient(0, 0, w, h * 55 / 100, 0xFF7FA6E0, 0xFFC4D8F0);
                c.gradient(0, h * 55 / 100, w, h, 0xFF3E86B8, 0xFF1E4F86);
                int bw = (int) (8 * z);
                int bh = (int) (26 * z);
                c.fill(w / 2 - (int) (70 * z), h / 2 + bh / 3, w / 2 + (int) (90 * z), h / 2 + bh / 3 + (int) (14 * z), 0xFF8A6A44);
                c.fill(w / 2 - bw / 2, h / 2 - bh / 2, w / 2 + bw / 2, h / 2 + bh / 2, 0xFFE4E0D4);
                c.fill(w / 2 - bw / 2, h / 2 - bh / 2, w / 2 + bw / 2, h / 2 - bh / 4, 0xFFC99A74);
                int cx = GunSight.middle(w);
                int cy = GunSight.middle(h);
                ScopeView.paint(c, w, h, cx, cy, ScopeView.near(aim), yaw);
                for (int grow = 1; grow >= 0; grow--) {
                    for (int[] r : GunSight.sight(cx, cy, 2, 4, grow)) {
                        c.fill(r[0], r[1], r[2], r[3], grow == 1 ? 0xC0101014 : 0xF0F4E8D0);
                    }
                }
            });
        }
    }
}
