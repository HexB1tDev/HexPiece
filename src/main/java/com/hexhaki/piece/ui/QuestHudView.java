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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.List;

/**
 * The owner's Progression list, phase 2 (the owner: "Allow players to track selected quests directly on their HUD"): the tracked quests
 * (at most QuestsView.TRACKED) on the right of the screen, a third of the way down, out of the way of the hotbar, the boss bars and the
 * effects: each quest's title in gold after its category's mark, each objective with its count and a thin bar in that colour, on a faint
 * dark card (pure;
 * client/QuestHud draws it).
 */
public final class QuestHudView {
    public static final int WIDTH = 132;
    static final int PAD = 4;

    private QuestHudView() {
    }

    /** The tracked lines, in the order the server keeps them. */
    public static List<QuestsView.Line> tracked(List<QuestsView.Line> lines) {
        List<QuestsView.Line> out = new ArrayList<>();
        for (QuestsView.Line l : lines) {
            if (l.tracked() && !l.done() && l.quest() != null && out.size() < QuestsView.TRACKED) {
                out.add(l);
            }
        }
        return out;
    }

    /** The card's height for {@code tracked}. */
    public static int height(List<QuestsView.Line> tracked) {
        int h = PAD;
        for (QuestsView.Line l : tracked) {
            h += 11 + 13 * l.quest().objectives().size() + 3;
        }
        return h + PAD - 3;
    }

    public static void draw(UiCanvas c, int width, int height, List<QuestsView.Line> lines) {
        draw(c, width, height, lines, EventInfo.EMPTY, 0L, 0.0, 0.0);
    }

    /** As above, phase 6's event card on top (ui/EventHudView), where the player stands for its bearing. */
    public static void draw(UiCanvas c, int width, int height, List<QuestsView.Line> lines, EventInfo event, long now, double hereX,
        double hereZ) {
        List<QuestsView.Line> tracked = tracked(lines);
        int eh = EventHudView.height(event, now);
        if (tracked.isEmpty() && eh == 0) {
            return;
        }
        int x1 = width - 4;
        int x0 = x1 - WIDTH;
        int h = tracked.isEmpty() ? 0 : height(tracked);
        int y = Math.max(24 + (eh > 0 ? eh + 3 : 0), height / 3 - h / 2);
        if (eh > 0) {
            EventHudView.draw(c, x0, y - eh - 3, WIDTH, event, now, hereX, hereZ);
        }
        if (tracked.isEmpty()) {
            return;
        }
        c.fill(x0, y, x1, y + h, 0x70000000);
        c.fill(x0, y, x0 + 1, y + h, 0x90E3B341);
        y += PAD;
        for (QuestsView.Line l : tracked) {
            QuestDef q = l.quest();
            c.fill(x0 + PAD, y, x0 + PAD + 2, y + 8, 0xFF000000 | q.category().colour); // its category's mark
            c.text(c.fit(q.title(), WIDTH - 2 * PAD - 5), x0 + PAD + 5, y, 0xFFF4D67A, true);
            y += 11;
            for (int k = 0; k < q.objectives().size(); k++) {
                QuestDef.Objective o = q.objectives().get(k);
                int n = k < l.counts().length ? Math.min(l.counts()[k], o.count()) : 0;
                String fraction = String.format(java.util.Locale.ROOT, "%,d/%,d", n, o.count());
                int fw = c.width(fraction);
                c.text(c.fit(o.label(), WIDTH - 2 * PAD - fw - 4), x0 + PAD, y, 0xFFE8E0C8, true);
                c.text(fraction, x1 - PAD - fw, y, n >= o.count() ? 0xFF7FD87F : 0xFFFFFFFF, true);
                int bw = WIDTH - 2 * PAD;
                int fill = (int) Math.round(bw * Math.min(1.0, n / (double) Math.max(1, o.count())));
                c.fill(x0 + PAD, y + 9, x0 + PAD + bw, y + 10, 0x60FFFFFF);
                c.fill(x0 + PAD, y + 9, x0 + PAD + fill, y + 10, 0xFF000000 | q.category().colour);
                y += 13;
            }
            y += 3;
        }
    }
}
