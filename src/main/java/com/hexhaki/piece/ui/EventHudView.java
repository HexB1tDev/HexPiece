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

import com.hexhaki.piece.event.WorldEvent;

/**
 * Phase 6 (the owner's timed world events: "Events should have countdowns"): the event coming or on, on the HUD's right, above the
 * tracked quests (ui/QuestHudView): a red pennant and its name, its countdown, where it is from the player, its objective with a bar,
 * and their own points and place (or what keeps them out); after it ends, its outcome a little while. Pure; client/QuestHud draws it.
 */
public final class EventHudView {
    static final int PAD = 4;
    static final int GOLD = 0xFFF4D67A;
    static final int RED = 0xFFD8483A;

    private EventHudView() {
    }

    /** The card's height for {@code info} at {@code now} (0: nothing to show). */
    public static int height(EventInfo info, long now) {
        if (info.live()) {
            return PAD + 11 + 10 + (info.phase() == EventInfo.ON ? 13 : 0) + (info.blocked().isEmpty() ? 0 : 10) + PAD - 1;
        }
        return info.showOutcome(now) ? PAD + 11 + 30 + PAD - 1 : 0;
    }

    /** The card at (x0, y), {@code width} wide; where the player stands for the bearing. */
    public static void draw(UiCanvas c, int x0, int y, int width, EventInfo info, long now, double hereX, double hereZ) {
        int h = height(info, now);
        if (h == 0) {
            return;
        }
        int x1 = x0 + width;
        c.fill(x0, y, x1, y + h, 0x80000000);
        c.fill(x0, y, x0 + 1, y + h, 0xC0D8483A);
        int ty = y + PAD;
        pennant(c, x0 + PAD, ty);
        WorldEvent e = info.event();
        if (!info.live() || e == null) {
            c.text(c.fit("Event over", width - 2 * PAD - 8), x0 + PAD + 8, ty, GOLD, true);
            c.wrap(info.outcome(), x0 + PAD, ty + 11, width - 2 * PAD, 0xFFE8E0C8, 10, 3);
            return;
        }
        c.text(c.fit(e.title, width - 2 * PAD - 8), x0 + PAD + 8, ty, GOLD, true);
        ty += 11;
        String clock = info.phase() == EventInfo.COMING ? "In " + com.hexhaki.piece.event.EventRules.clock(info.secondsLeft(now)) : info.countdown(now);
        int cw = c.width(clock);
        c.text(clock, x0 + PAD, ty, info.phase() == EventInfo.COMING ? 0xFFFFFFFF : 0xFFF0A0A0, true);
        String where = c.fit(info.whereShort(hereX, hereZ), width - 2 * PAD - cw - 6);
        c.text(where, x1 - PAD - c.width(where), ty, 0xFFB8C8D8, true);
        ty += 10;
        if (info.phase() == EventInfo.ON) {
            String fraction = info.done() + "/" + info.target();
            int fw = c.width(fraction);
            c.text(c.fit(e.objective(info.target()), width - 2 * PAD - fw - 4), x0 + PAD, ty, 0xFFE8E0C8, true);
            c.text(fraction, x1 - PAD - fw, ty, info.done() >= info.target() ? 0xFF7FD87F : 0xFFFFFFFF, true);
            int bw = width - 2 * PAD;
            int fill = (int) Math.round(bw * Math.min(1.0, info.done() / (double) Math.max(1, info.target())));
            c.fill(x0 + PAD, ty + 9, x0 + PAD + bw, ty + 10, 0x60FFFFFF);
            c.fill(x0 + PAD, ty + 9, x0 + PAD + fill, ty + 10, RED);
            ty += 13;
        }
        if (!info.blocked().isEmpty()) {
            c.text(c.fit(info.brief(), width - 2 * PAD), x0 + PAD, ty, 0xFFF07060, true);
        }
    }

    /** A small red pennant on a pole (the events' mark). */
    static void pennant(UiCanvas c, int x, int y) {
        c.fill(x, y, x + 1, y + 9, 0xFFE8E0C8);
        c.fill(x + 1, y, x + 6, y + 2, RED);
        c.fill(x + 1, y + 2, x + 5, y + 3, RED);
        c.fill(x + 1, y + 3, x + 4, y + 4, RED);
        c.fill(x + 1, y + 4, x + 2, y + 5, RED);
    }
}
