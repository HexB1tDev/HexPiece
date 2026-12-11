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
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.style.StyleMove;

/** Prints every style move (style, slot, name, animation, duration, hit ticks) as JSON for tools/style_gif.py. */
public final class StyleDump {
    public static void main(String[] args) {
        StringBuilder out = new StringBuilder("[");
        boolean first = true;
        for (StyleMove move : StyleMove.values()) {
            out.append(first ? "" : ",").append("{\"style\":\"").append(move.style().id()).append("\",\"styleName\":\"").append(move.style().display())
                .append("\",\"slot\":\"").append(move.slot()).append("\",\"name\":\"").append(move.display()).append("\",\"animation\":\"")
                .append(move.animation()).append("\",\"duration\":").append(move.duration()).append(",\"cancel\":").append(move.cancel()).append(",\"hits\":[");
            Hit[] hits = move.hits();
            for (int i = 0; i < hits.length; i++) {
                out.append(i == 0 ? "" : ",").append(hits[i].tick());
            }
            out.append("]}");
            first = false;
        }
        System.out.println(out.append("]"));
    }
}
