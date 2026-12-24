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

import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 4.1.9 (the owner: "copy the system of dialog from HexGhoul ... the hud also has to be custom"): a talk with a pirate, a marine or a
 * civilian, drawn in HexPiece's own style (pure: tools/preview/UiPreview renders it): a wooden board low on the screen, a parchment
 * inside it, so the one talking stays in sight above. Their face in a frame of their own kind (a pirate's on a wanted poster, a marine's
 * on the Navy's plaque, a civilian's in a wooden frame), their name large in ink, their title and temper under it, their flag beside it;
 * how they trust the player as a rope of five bands from enemy to friend, a knot gliding to where they stand and what the last answer did
 * floating up off it; what they say typed out as if written (pausing at commas and at a sentence's end); then the answers, numbered on
 * parchment cards with a wooden key cap, coming in one after another (a click or the number key picks one).
 */
public final class SeaTalkView {
    /** The board's widest, its padding, the header's height, a line of the words, the most lines, an answer's card and the gap. */
    static final int WIDEST = 560;
    static final int PAD = 14;
    static final int HEADER = 64;
    static final int LINE = 11;
    static final int MOST_LINES = 5;
    static final int ROW = 17;
    static final int GAP = 3;
    /** The portrait's frame and the face in it. */
    static final int FRAME_W = 44;
    static final int FRAME_H = 52;
    static final int FACE = 34;
    /** The trust rope's width; each band's colour (enemy, cold, stranger, friendly, friend). */
    static final int ROPE = 180;
    static final int[] BANDS = {0xFFA0201C, 0xFFB0703A, 0xFF8C7A5C, 0xFF4E8F4A, 0xFFD9A21E};
    /** How quickly the words come (characters a second), the pauses after a comma and a sentence (seconds). */
    static final double PER_SECOND = 52.0;
    static final double COMMA = 0.11;
    static final double STOP = 0.3;
    /** How long the answers take to come in (each after the one before), to fade in, and the board to rise. */
    static final double STAGGER = 0.055;
    static final double FADE = 0.2;
    static final double RISE = 0.28;

    /**
     * Who is talking (0 a pirate, 1 a marine, 2 a civilian, 3 the player's child: SeaTalk.Speaker), how they trust the player, whether they
     * sail with them, their tag (4.2.0: a partner, a spouse, one expecting, a child following; "" none), what they say, the answers.
     */
    public record Model(String name, String title, String temper, int speaker, int regard, boolean ally, String tag, String line,
                        List<String> labels, List<Kind> kinds) {
    }

    /** Where the screen's motion is: seconds since it opened, seconds the words have come (infinite: all), the trust as the rope shows it. */
    public record Motion(double opened, double typed, float regardShown, int delta, double deltaAge) {
        public static Motion still(int regard) {
            return new Motion(10.0, Double.POSITIVE_INFINITY, regard, 0, 10.0);
        }
    }

    /** What kind of answer it is (its mark on its card). */
    public enum Kind {
        WORD, ASK, CREW, GO, LEAVE, CRUEL, KIND, BACK,
        /** 4.2.0: courting, marrying, a family (a heart and its spark); teaching a child (an open book). */
        LOVE, TEACH
    }

    /** 4.2.0: on a child's lessons' page ({@code page} 2), a lesson is taught (an open book), not asked. */
    public static Kind kind(SeaTalk.Choice choice, int page) {
        return page == 2 && choice.topic() >= 0 ? Kind.TEACH : kind(choice);
    }

    public static Kind kind(SeaTalk.Choice choice) {
        return switch (choice) {
            case NEWS, TOPIC_1, TOPIC_2, TOPIC_3, TOPIC_4, TOPIC_5, TOPIC_6 -> Kind.ASK;
            case INVITE -> Kind.CREW;
            case FOLLOW, STAY, ABOARD, ASHORE -> Kind.GO;
            case PART, LEAVE -> Kind.LEAVE;
            case INSULT -> Kind.CRUEL;
            case KIND_WORD -> Kind.KIND;
            case BACK -> Kind.BACK;
            case COURT, PROPOSE, HEART, SAY_1, SAY_2, SAY_3, LOVE_YOU, KISS, HUG, BED, DANCE, STARS, STARE, KISS_LIPS, KISS_CHEEK, KISS_BROW, KISS_HAND, KISS_DIP, KISS_LIFT -> Kind.LOVE;
            case TEACH -> Kind.TEACH;
            // 4.3.2: the page of other things: asking (advice, rumours), the kind ones (a compliment, a drink), the rest words
            case MORE, ADVICE, RUMOURS, HEART_ANY, HEART_FLIRT, HEART_CUTE, HEART_LOVING, HEART_DREAMS, HEART_WORK, HEART_BOUNTY, HEART_TITLES, HEART_PLACES,
                HEART_VILLAGE, HEART_SHIP, HEART_KIDS, HEART_OTHERS, HEART_MORE, HEART_NEXT -> Kind.ASK;
            case COMPLIMENT, DRINK -> Kind.KIND;
            default -> Kind.WORD;
        };
    }

    private SeaTalkView() {
    }

    /** Draws the talk as it is now and returns its clickable areas: "choice:N" -> {x0, y0, x1, y1} (only the answers already in). */
    public static Map<String, int[]> draw(UiCanvas c, int width, int height, Model model, double mouseX, double mouseY, double time, Motion m) {
        Map<String, int[]> hits = new LinkedHashMap<>();
        String text = model.line() == null ? "" : model.line();
        int count = model.labels().size();
        boolean two = count > 4;
        int rows = two ? (count + 1) / 2 : count;
        int boardW = Math.min(WIDEST, width - 16);
        int inner = boardW - PAD * 2;
        List<String> lines = wrap(c, text, inner - 12);
        int quoteLines = Math.max(2, Math.min(MOST_LINES, lines.size()));
        int boardH = HEADER + quoteLines * LINE + 12 + 14 + rows * (ROW + GAP) + 12;
        int rise = (int) Math.round((1.0 - ease(m.opened() / RISE)) * 36.0);
        int x = (width - boardW) / 2;
        int y = height - 6 - boardH + rise;
        int shown = revealed(text, m.typed());
        boolean talking = shown < text.length();

        PirateUi.board(c, x, y, x + boardW, y + boardH);
        PirateUi.parchment(c, x + 7, y + 7, x + boardW - 7, y + boardH - 7);

        // the portrait, framed as its kind
        int fx = x + PAD + 2;
        int fy = y + 10;
        portrait(c, model.speaker(), fx, fy, talking ? 0.5F + 0.5F * (float) Math.sin(time * 9.0) : 0.0F);
        // the name, the title and temper, the flag, sailing with the player
        int tx = fx + FRAME_W + 12;
        c.bigText(model.name(), tx, y + 12, PirateUi.INK, false, 1.5F);
        int nameRight = tx + Math.round(c.width(model.name()) * 1.5F);
        if (model.speaker() == 0) {
            PirateUi.jollyRoger(c, nameRight + 8, y + 11, 22, 14, time);
        } else if (model.speaker() == 1) {
            navyFlag(c, nameRight + 8, y + 11, 22, 14, time);
        }
        String sub = model.temper() == null || model.temper().isEmpty() ? model.title() : model.title() + "  ·  " + model.temper();
        sub = sub.toUpperCase(java.util.Locale.ROOT);
        int ropeX = x + boardW - PAD - ROPE - 4;
        if (c.width(sub) > ropeX - 8 - tx) {
            sub = c.fit(model.title().toUpperCase(java.util.Locale.ROOT), ropeX - 8 - tx); // no room for both: the title alone
        }
        c.text(sub, tx, y + 29, PirateUi.INK_SOFT, false);
        if (model.tag() != null && !model.tag().isEmpty()) {
            heartChip(c, tx, y + 41, model.tag(), time);
        } else if (model.ally()) {
            chip(c, tx, y + 41, model.speaker() == 0 ? "SAILS WITH YOU" : "AT YOUR SIDE");
        }
        // how they trust the player
        rope(c, ropeX, y + 12, m, time);

        // what they say, typed out, a quill line down its side
        int qx = x + PAD + 2;
        int qy = y + HEADER + 4;
        int qBottom = qy + quoteLines * LINE + 2;
        c.fill(qx, qy - 2, qx + 2, qBottom, talking ? PirateUi.RED : PirateUi.INK_SOFT);
        int left = shown;
        int ly = qy;
        for (int i = 0; i < Math.min(quoteLines, lines.size()) && left > 0; i++) {
            String line = lines.get(i);
            String part = line.substring(0, Math.min(line.length(), left));
            left -= line.length() + 1;
            if (i == quoteLines - 1 && lines.size() > quoteLines && !talking) {
                part = c.fit(part + " ...", inner - 12);
            }
            c.text(part, qx + 9, ly, PirateUi.INK, false);
            if (talking && left <= 0 && (int) (time * 4.0) % 2 == 0) {
                int caret = qx + 9 + c.width(part) + 1;
                c.fill(caret, ly, caret + 1, ly + 8, PirateUi.INK);
            }
            ly += LINE;
        }

        // the answers
        int ay = qBottom + 8;
        c.text("YOUR ANSWER", qx, ay, PirateUi.WOOD, false);
        String hint = talking ? "click to skip  »" : "";
        c.fill(qx + c.width("YOUR ANSWER") + 8, ay + 4, qx + inner - (hint.isEmpty() ? 0 : c.width(hint) + 8), ay + 5, PirateUi.PARCHMENT_DARK);
        int hintColour = talking ? (int) (150 + 80 * Math.sin(time * 3.0)) << 24 | 0x6A5640 : PirateUi.INK_SOFT;
        c.text(hint, qx + inner - c.width(hint), ay, hintColour, false);
        if (talking) {
            return hits;
        }
        int cardsY = ay + 14;
        int columnW = two ? (inner - 8) / 2 : inner;
        double since = m.typed() == Double.POSITIVE_INFINITY ? 10.0 : m.typed() - duration(text);
        for (int i = 0; i < count; i++) {
            float in = (float) ease((since - i * STAGGER) / FADE);
            if (in <= 0.01F) {
                continue;
            }
            int column = two ? i / rows : 0;
            int row = two ? i % rows : i;
            int slide = Math.round((1.0F - in) * -16.0F);
            int cx = qx + column * (columnW + 8);
            int cy = cardsY + row * (ROW + GAP);
            boolean hover = in > 0.95F && mouseX >= cx && mouseX < cx + columnW && mouseY >= cy && mouseY < cy + ROW;
            card(c, model, i, cx + slide + (hover ? 2 : 0), cy, columnW, hover, in, time);
            if (in > 0.95F) {
                hits.put("choice:" + i, new int[] {cx, cy, cx + columnW, cy + ROW});
            }
        }
        return hits;
    }

    /** The portrait's frame (its kind's), the face in it (the canvas's), lit while they talk. */
    static void portrait(UiCanvas c, int speaker, int x, int y, float speaking) {
        int faceX = x + (FRAME_W - FACE) / 2;
        int faceY = y + 14;
        switch (speaker) {
            case 0 -> {
                // a wanted poster: yellowed paper, "WANTED" over the face, "DEAD OR ALIVE" under it
                c.fill(x + 2, y + 3, x + FRAME_W + 2, y + FRAME_H + 3, 0x50000000);
                c.fill(x, y, x + FRAME_W, y + FRAME_H, 0xFFE9D7A6);
                PirateUi.border(c, x, y, x + FRAME_W, y + FRAME_H, 0xFFA68A58);
                c.gradient(x, y + FRAME_H - 12, x + FRAME_W, y + FRAME_H, 0x00805020, 0x30805020);
                c.centered("WANTED", x + FRAME_W / 2, y + 3, 0xFF3A2410, false);
                c.fill(faceX - 1, faceY - 1, faceX + FACE + 1, faceY + FACE + 1, 0xFF5A4028);
                c.face(faceX, faceY, FACE);
                // the reward's line under the face, as a poster's print
                c.fill(x + 8, y + FRAME_H - 3, x + FRAME_W - 8, y + FRAME_H - 2, 0xFF7A5A34);
            }
            case 1 -> {
                // the Navy's plaque: navy, a gold edge, "MARINE"
                c.fill(x + 2, y + 3, x + FRAME_W + 2, y + FRAME_H + 3, 0x50000000);
                c.fill(x, y, x + FRAME_W, y + FRAME_H, PirateUi.NAVY);
                PirateUi.border(c, x, y, x + FRAME_W, y + FRAME_H, PirateUi.GOLD);
                PirateUi.border(c, x + 2, y + 2, x + FRAME_W - 2, y + FRAME_H - 2, 0x80E3B341);
                c.centered("MARINE", x + FRAME_W / 2, y + 3, PirateUi.SAIL, false);
                c.fill(faceX - 1, faceY - 1, faceX + FACE + 1, faceY + FACE + 1, PirateUi.GOLD);
                c.face(faceX, faceY, FACE);
            }
            case 3 -> {
                // 4.2.0: the family's portrait: ivory in a rose frame, a ribbon and a heart over the face
                c.fill(x + 2, y + 3, x + FRAME_W + 2, y + FRAME_H + 3, 0x50000000);
                c.fill(x, y, x + FRAME_W, y + FRAME_H, ROSE_DARK);
                c.fill(x + 2, y + 2, x + FRAME_W - 2, y + FRAME_H - 2, ROSE);
                c.fill(x + 4, y + 4, x + FRAME_W - 4, y + FRAME_H - 4, 0xFFF6EEDC);
                PirateUi.border(c, x + 4, y + 4, x + FRAME_W - 4, y + FRAME_H - 4, 0x60A0505E);
                int top = y + FRAME_H - FACE - 7;
                c.fill(faceX - 1, top - 1, faceX + FACE + 1, top + FACE + 1, ROSE_DARK);
                c.face(faceX, top, FACE);
                heart(c, x + FRAME_W / 2.0F, y + 7.5F, 3.2F, HEART);
            }
            default -> {
                // a wooden frame
                PirateUi.board(c, x, y, x + FRAME_W, y + FRAME_H);
                int top = y + (FRAME_H - FACE) / 2;
                c.fill(faceX - 2, top - 2, faceX + FACE + 2, top + FACE + 2, 0xFF2A1A0C);
                c.face(faceX, top, FACE);
            }
        }
        if (speaking > 0.0F) {
            int glow = Math.round(120 * speaking);
            PirateUi.border(c, x - 2, y - 2, x + FRAME_W + 2, y + FRAME_H + 2, glow << 24 | 0xE3B341);
        }
    }

    /** The Navy's flag, small: white, a blue band top and bottom, the blue gull (no words: they would not fit). */
    static void navyFlag(UiCanvas c, int x, int y, int w, int h, double time) {
        float wave = (float) Math.sin(time * 3) * 1.5F;
        PirateUi.quad(c, x, y, x + w, y + wave, x + w, y + h + wave, x, y + h, PirateUi.SAIL);
        c.fill(x, y + 2, x + w, y + 3, PirateUi.BLUE);
        c.fill(x, y + h - 3, x + w, y + h - 2, PirateUi.BLUE);
        PirateUi.gull(c, x + w / 2F, y + h * 0.55F + wave / 2, Math.min(w, h) * 0.32F, PirateUi.BLUE);
    }

    /** 4.2.0: the family's colours: a rose frame, a heart's red. */
    static final int ROSE = 0xFFD9A3A8;
    static final int ROSE_DARK = 0xFF8E4A55;
    static final int HEART = 0xFFC8324A;

    /** A heart of half-width {@code r} centred at ({@code cx}, {@code cy}). */
    static void heart(UiCanvas c, float cx, float cy, float r, int colour) {
        PirateUi.circle(c, cx - r * 0.5F, cy - r * 0.2F, r * 0.56F, colour);
        PirateUi.circle(c, cx + r * 0.5F, cy - r * 0.2F, r * 0.56F, colour);
        c.polygon(new float[] {cx - r * 1.02F, cx + r * 1.02F, cx}, new float[] {cy - r * 0.05F, cy - r * 0.05F, cy + r * 1.05F}, colour);
    }

    /** 4.2.0: a rose chip with a beating heart and its words (a partner, a spouse, one expecting, a child). */
    static void heartChip(UiCanvas c, int x, int y, String text, double time) {
        int w = c.width(text) + 20;
        c.fill(x, y, x + w, y + 11, ROSE_DARK);
        PirateUi.border(c, x, y, x + w, y + 11, ROSE);
        float beat = 1.0F + 0.12F * (float) Math.max(0.0, Math.sin(time * 6.0));
        heart(c, x + 7.0F, y + 5.0F, 3.0F * beat, 0xFFFFD6DC);
        c.text(text, x + 14, y + 2, 0xFFFFEEF0, false);
    }

    /** A little gold-edged chip with its words (sailing with the player). */
    static void chip(UiCanvas c, int x, int y, String text) {
        int w = c.width(text) + 10;
        c.fill(x, y, x + w, y + 11, PirateUi.NAVY);
        PirateUi.border(c, x, y, x + w, y + 11, PirateUi.GOLD);
        c.text(text, x + 5, y + 2, PirateUi.GOLD, false);
    }

    /**
     * The trust rope: "TRUST" and where they stand in its band's colour; a rope of five bands, enemy to friend (bright up to where they
     * stand, faded past it), twisted; a knot where they stand, gliding there, and the last change floating up off it.
     */
    static void rope(UiCanvas c, int x, int y, Motion m, double time) {
        float regard = m.regardShown();
        SeaBonds.Band band = SeaBonds.band(Math.round(regard));
        int current = band.ordinal();
        c.text("TRUST", x, y, PirateUi.INK_SOFT, false);
        c.text(band.label().toUpperCase(java.util.Locale.ROOT), x + c.width("TRUST") + 8, y, BANDS[current], false);
        int ry = y + 14;
        int[] edges = {SeaBonds.LEAST, SeaBonds.ENEMY, 0, SeaBonds.FRIENDLY, SeaBonds.FRIEND, SeaBonds.MOST};
        int at = x + Math.round((regard - SeaBonds.LEAST) / (float) (SeaBonds.MOST - SeaBonds.LEAST) * ROPE);
        c.fill(x - 1, ry - 1, x + ROPE + 1, ry + 7, 0xFF3A2814);
        for (int b = 0; b < 5; b++) {
            int from = x + (edges[b] - SeaBonds.LEAST) * ROPE / (SeaBonds.MOST - SeaBonds.LEAST);
            int to = x + (edges[b + 1] - SeaBonds.LEAST) * ROPE / (SeaBonds.MOST - SeaBonds.LEAST);
            int start = from + (b == 0 ? 0 : 1);
            c.fill(start, ry, to, ry + 6, fade(BANDS[b], 0.25F));
            int lit = Math.min(to, at);
            if (lit > start) {
                c.fill(start, ry, lit, ry + 6, b == current ? BANDS[b] : fade(BANDS[b], 0.6F));
            }
        }
        // the rope's twist
        for (int px = x; px < x + ROPE; px += 4) {
            PirateUi.line(c, px, ry + 6, px + 3, ry, 1.0F, 0x40000000);
        }
        // the knot where they stand, breathing
        float breathe = 1.0F + 0.08F * (float) Math.sin(time * 3.2);
        PirateUi.circle(c, at, ry + 3, 6.5F * breathe, 0xFF3A2814);
        PirateUi.circle(c, at, ry + 3, 5.0F * breathe, BANDS[current]);
        PirateUi.line(c, at - 3, ry, at + 3, ry + 6, 1.2F, 0x70000000);
        PirateUi.line(c, at - 3, ry + 6, at + 3, ry, 1.2F, 0x40FFFFFF);
        // what changed, floating up off it
        if (m.delta() != 0 && m.deltaAge() < 1.8) {
            float life = (float) (m.deltaAge() / 1.8);
            int alpha = Math.max(8, Math.round(255 * (1.0F - life * life)));
            String delta = (m.delta() > 0 ? "+" : "") + m.delta();
            int colour = m.delta() > 0 ? 0x2E7A2E : 0xB0201C;
            c.text(delta, at - c.width(delta) / 2, ry - 14 - Math.round(life * 12.0F), alpha << 24 | colour, false);
        }
    }

    /** Answer {@code i}: a parchment card (lifted and gold-edged under the pointer), its number on a wooden key cap, its words, its mark. */
    static void card(UiCanvas c, Model model, int i, int x, int y, int width, boolean hover, float in, double time) {
        Kind kind = i < model.kinds().size() ? model.kinds().get(i) : Kind.WORD;
        boolean cruel = kind == Kind.CRUEL;
        c.fill(x + 1, y + 2, x + width + 1, y + ROW + 2, fade(0x40000000, in));
        c.fill(x, y, x + width, y + ROW, fade(hover ? 0xFFF7EBCB : 0xFFE6D5AE, in));
        PirateUi.border(c, x, y, x + width, y + ROW, fade(hover ? PirateUi.GOLD : cruel ? 0xFFB06050 : 0xFFB59A68, in));
        if (hover) {
            c.fill(x, y + 2, x + 2, y + ROW - 2, PirateUi.RED);
        }
        // the key cap
        c.fill(x + 3, y + 2, x + 16, y + ROW - 2, fade(PirateUi.WOOD, in));
        PirateUi.border(c, x + 3, y + 2, x + 16, y + ROW - 2, fade(PirateUi.WOOD_DARK, in));
        int alpha = Math.round(255 * in);
        String number = String.valueOf(i + 1);
        c.text(number, x + 10 - c.width(number) / 2, y + 5, alpha << 24 | (hover ? 0xFFE9B0 : 0xF0D8A8), false);
        int colour = hover ? PirateUi.INK : cruel ? 0xFF8A2A1E : kind == Kind.LEAVE ? PirateUi.INK_SOFT : 0xFF4A3828;
        String label = i < model.labels().size() ? model.labels().get(i) : "";
        c.text(c.fit(label, width - 44), x + 22, y + 5, alpha << 24 | colour & 0xFFFFFF, false);
        mark(c, kind, x + width - 15, y + 3, fade(markColour(kind, hover), in));
    }

    static int markColour(Kind kind, boolean lit) {
        int colour = switch (kind) {
            case ASK -> 0xFF2C6BB5;
            case CREW -> PirateUi.GOLD;
            case GO -> 0xFF3C8A3C;
            case CRUEL -> 0xFFB8322A;
            case KIND -> 0xFFD05A7A;
            case LOVE -> HEART;
            case TEACH -> 0xFF4A7A3A;
            case LEAVE, BACK -> 0xFF8A7A60;
            default -> 0xFF6A5640;
        };
        return lit ? mix(colour, 0xFF000000, 0.15F) : colour;
    }

    /** An answer's mark, about 11 pixels square at ({@code x}, {@code y}). */
    static void mark(UiCanvas c, Kind kind, int x, int y, int colour) {
        switch (kind) {
            case ASK -> {
                // a question mark in a bubble
                PirateUi.circle(c, x + 5.5F, y + 5.5F, 5.5F, colour);
                c.text("?", x + 3, y + 2, 0xFFF7EBCB, false);
            }
            case CREW -> {
                // an anchor
                c.fill(x + 5, y + 1, x + 7, y + 10, colour);
                c.fill(x + 3, y + 3, x + 9, y + 4, colour);
                PirateUi.line(c, x + 1, y + 7, x + 6, y + 11, 1.5F, colour);
                PirateUi.line(c, x + 11, y + 7, x + 6, y + 11, 1.5F, colour);
            }
            case GO -> {
                PirateUi.line(c, x + 1, y + 2, x + 4.5F, y + 5.5F, 1.6F, colour);
                PirateUi.line(c, x + 4.5F, y + 5.5F, x + 1, y + 9, 1.6F, colour);
                PirateUi.line(c, x + 6, y + 2, x + 9.5F, y + 5.5F, 1.6F, colour);
                PirateUi.line(c, x + 9.5F, y + 5.5F, x + 6, y + 9, 1.6F, colour);
            }
            case LEAVE, BACK -> {
                PirateUi.line(c, x + 1, y + 5.5F, x + 10, y + 5.5F, 1.6F, colour);
                PirateUi.line(c, x + 1, y + 5.5F, x + 4.5F, y + 2, 1.6F, colour);
                PirateUi.line(c, x + 1, y + 5.5F, x + 4.5F, y + 9, 1.6F, colour);
            }
            case CRUEL -> {
                PirateUi.line(c, x + 2, y + 2, x + 9, y + 9, 1.8F, colour);
                PirateUi.line(c, x + 9, y + 2, x + 2, y + 9, 1.8F, colour);
            }
            case KIND -> {
                PirateUi.circle(c, x + 3.5F, y + 4.5F, 2.6F, colour);
                PirateUi.circle(c, x + 7.5F, y + 4.5F, 2.6F, colour);
                c.polygon(new float[] {x + 1, x + 10, x + 5.5F}, new float[] {y + 5.5F, y + 5.5F, y + 10.5F}, colour);
            }
            case LOVE -> {
                // a heart, and its spark
                heart(c, x + 5.5F, y + 5.0F, 4.6F, colour);
                c.fill(x + 3, y + 3, x + 4, y + 4, 0xFFFFE4E8);
            }
            case TEACH -> {
                // an open book
                c.polygon(new float[] {x, x + 5.5F, x + 5.5F, x}, new float[] {y + 2, y + 3, y + 10, y + 9}, colour);
                c.polygon(new float[] {x + 5.5F, x + 11, x + 11, x + 5.5F}, new float[] {y + 3, y + 2, y + 9, y + 10}, colour);
                c.fill(x + 1, y + 4, x + 4, y + 5, 0xFFF7EBCB);
                c.fill(x + 1, y + 6, x + 4, y + 7, 0xFFF7EBCB);
                c.fill(x + 7, y + 4, x + 10, y + 5, 0xFFF7EBCB);
                c.fill(x + 7, y + 6, x + 10, y + 7, 0xFFF7EBCB);
            }
            default -> {
                // a word: a speech bubble
                c.fill(x, y + 1, x + 11, y + 8, colour);
                c.polygon(new float[] {x + 2, x + 5, x + 2}, new float[] {y + 7.5F, y + 7.5F, y + 10.5F}, colour);
                c.fill(x + 2, y + 4, x + 3, y + 5, 0xFFF7EBCB);
                c.fill(x + 5, y + 4, x + 6, y + 5, 0xFFF7EBCB);
                c.fill(x + 8, y + 4, x + 9, y + 5, 0xFFF7EBCB);
            }
        }
    }

    // ---------------------------------------------------------------- the words coming

    static double pause(String text, int i) {
        char at = text.charAt(i);
        char next = i + 1 >= text.length() ? ' ' : text.charAt(i + 1);
        if (at == ',' || at == ';' || at == ':') {
            return COMMA;
        }
        if ((at == '.' || at == '!' || at == '?') && next == ' ') {
            return STOP;
        }
        return at == '.' && next == '.' ? 0.06 : 0.0;
    }

    /** How many characters of {@code text} are out {@code seconds} after it began. */
    public static int revealed(String text, double seconds) {
        if (text == null || text.isEmpty() || seconds == Double.POSITIVE_INFINITY) {
            return text == null ? 0 : text.length();
        }
        double clock = 0.0;
        for (int i = 0; i < text.length(); i++) {
            clock += 1.0 / PER_SECOND;
            if (clock > seconds) {
                return i;
            }
            clock += pause(text, i);
        }
        return text.length();
    }

    /** How long {@code text} takes to come out (seconds). */
    public static double duration(String text) {
        double clock = 0.0;
        for (int i = 0; text != null && i < text.length(); i++) {
            clock += 1.0 / PER_SECOND + pause(text, i);
        }
        return clock;
    }

    // ---------------------------------------------------------------- helpers

    static double ease(double t) {
        double k = Math.max(0.0, Math.min(1.0, t));
        return k * k * (3.0 - 2.0 * k);
    }

    static int fade(int argb, float share) {
        int alpha = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 255) * share)));
        return alpha << 24 | argb & 0xFFFFFF;
    }

    static int mix(int a, int b, float t) {
        float k = Math.max(0.0F, Math.min(1.0F, t));
        int r = Math.round(((a >> 16) & 255) * (1 - k) + ((b >> 16) & 255) * k);
        int g = Math.round(((a >> 8) & 255) * (1 - k) + ((b >> 8) & 255) * k);
        int bl = Math.round((a & 255) * (1 - k) + (b & 255) * k);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    static List<String> wrap(UiCanvas c, String text, int width) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String tried = line.length() == 0 ? word : line + " " + word;
            if (c.width(tried) > width && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (line.length() > 0) {
            out.add(line.toString());
        }
        return out;
    }
}
