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

import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.npc.Dialogue;
import com.hexhaki.piece.npc.SeaBonds;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A conversation (pure: tools/preview/UiPreview renders it), in the mod's dark glass and brass (ui/DeckUi). The one talking stays in sight,
 * left of the middle (client/npc/SeaTalkScreen turns the view); along the foot the box they speak in: their portrait, which wears
 * their mood, their name and what they are, how they stand with the player (the family's five hearts, anybody else's bar) and what they
 * believe in once it is known, then their words, typed out as they say them, what they do set softer. What it is about stands over the box.
 * The answers stand in a column on the right, each with its number, its symbol, and, where it takes a side, the name of the ideal it
 * stands for in that ideal's colour. Going back and leaving are two small keys in the box's own foot.
 */
public final class SeaTalkView {
    /** The box: its widest, its padding, its header, a line of words, the fewest and the most lines, its foot. */
    static final int WIDEST = 620;
    static final int PAD = 12;
    static final int HEADER = 27;
    static final int LINE = 11;
    static final int LEAST_LINES = 3;
    static final int MOST_LINES = 7;
    static final int FOOT = 17;
    /** The portrait, and how far it stands out over the box. */
    static final int FACE = 40;
    static final int OUT = 18;
    /** An answer: its height with one line of words, a line more, the gap below it, the words' start. */
    static final int CARD = 18;
    static final int MORE = 10;
    static final int GAP = 3;
    static final int WORDS = 31;
    /** The column of answers: as wide as this for short ones and for whole sentences. */
    static final int COLUMN = 214;
    static final int COLUMN_LONG = 306;
    static final int LONG = 34;
    /** How quickly the words come (characters a second), the pauses after a comma and a sentence (seconds). */
    static final double PER_SECOND = 52.0;
    static final double COMMA = 0.11;
    static final double STOP = 0.3;
    /** How long the answers take to come in (each after the one before), to fade in, and the box to rise. */
    static final double STAGGER = 0.05;
    static final double FADE = 0.2;
    static final double RISE = 0.28;
    /** Each band of trust in its colour (enemy, cold, stranger, friendly, friend), and what is only done, not said. */
    static final int[] BANDS = {0xFFE0564C, 0xFFD08A4E, 0xFF96A0AD, 0xFF7FCF8E, 0xFFF0CF7E};
    static final int SOFT = 0xFFAFA38C;
    static final int ROSE = 0xFFF09AB0;
    static final int HEART = 0xFFE8506E;

    /**
     * Who is talking (0 a pirate, 1 a marine, 2 a civilian, 3 the player's child: SeaTalk.Speaker), how they trust the player, whether they
     * sail with them, whether they are the player's partner, their tag ("" none), what they say; what the conversation is about ("": nothing
     * in particular), their mood and what they believe in (Dialogue.Mood, Dialogue.Word; -1 not known); the answers, what kind each is and
     * what each stands for (Dialogue.Word, -1 nothing).
     */
    public record Model(String name, String title, String temper, int speaker, int regard, boolean ally, boolean partner, String tag, String line,
                        String subject, int mood, int creed, List<String> labels, List<Kind> kinds, int[] stands) {
        public Model(String name, String title, String temper, int speaker, int regard, boolean ally, boolean partner, String tag, String line,
                     List<String> labels, List<Kind> kinds) {
            this(name, title, temper, speaker, regard, ally, partner, tag, line, "", -1, -1, labels, kinds, new int[0]);
        }

        Kind kind(int i) {
            return i < this.kinds.size() ? this.kinds.get(i) : Kind.WORD;
        }

        Dialogue.Word stands(int i) {
            return i < this.stands.length ? Dialogue.Word.byOrdinal(this.stands[i]) : null;
        }

        /** Which answer the number key {@code number} (from 0) picks: only those in the column have one; -1 none. */
        public int numbered(int number) {
            int n = 0;
            for (int i = 0; i < this.labels.size(); i++) {
                if (!this.kind(i).foot() && n++ == number) {
                    return i;
                }
            }
            return -1;
        }

        /** The answer that goes back, or -1. */
        public int back() {
            return this.kinds.indexOf(Kind.BACK);
        }
    }

    /** Where the screen's motion is: seconds since it opened, seconds the words have come (infinite: all), the trust as it is shown. */
    public record Motion(double opened, double typed, float regardShown, int delta, double deltaAge) {
        public static Motion still(int regard) {
            return new Motion(10.0, Double.POSITIVE_INFINITY, regard, 0, 10.0);
        }
    }

    /** What kind of answer it is: its symbol, its colour. */
    public enum Kind {
        WORD(Glyph.NOTE), ASK(Glyph.SCROLL), CREW(Glyph.FLAG), GO(Glyph.ARROW_UP), LEAVE(null), CRUEL(Glyph.HEART_BROKEN), KIND(Glyph.SPARKLE), BACK(null),
        LOVE(Glyph.HEART_PINK), KISS(Glyph.HEART_RED), TEACH(Glyph.STRENGTH), TRADE(Glyph.HEX), SHIP(Glyph.WHEEL), HOME(Glyph.HOUSE), LAND(Glyph.ISLAND),
        STARS(Glyph.STAR), LOOK(Glyph.EYE), RINGS(Glyph.RINGS), DATE(Glyph.CANDLE), NAME(Glyph.CROWN), POSTER(Glyph.POSTER), MAP(Glyph.MAP), WORK(Glyph.TOOLS),
        ROB(Glyph.SKULL), RUMOUR(Glyph.BELL), GIFT(Glyph.GIFT), TALK(Glyph.NOTE);

        public final Glyph glyph;

        Kind(Glyph glyph) {
            this.glyph = glyph;
        }

        /** Whether it stands in the box's foot, not in the column. */
        public boolean foot() {
            return this == BACK || this == LEAVE;
        }
    }

    /** On a child's lessons' page ({@code page} 2) a lesson is taught, not asked. */
    public static Kind kind(SeaTalk.Choice choice, int page) {
        return page == 2 && choice.topic() >= 0 ? Kind.TEACH : kind(choice);
    }

    public static Kind kind(SeaTalk.Choice choice) {
        return switch (choice) {
            case NEWS, TOPIC_1, TOPIC_2, TOPIC_3, TOPIC_4, TOPIC_5, TOPIC_6, ADVICE -> Kind.ASK;
            case INVITE -> Kind.CREW;
            case FOLLOW, STAY, PART, PICK_UP, ALL_COME, ALL_WAIT -> Kind.GO;
            case LEAVE -> Kind.LEAVE;
            case BACK -> Kind.BACK;
            case INSULT -> Kind.CRUEL;
            case ROB -> Kind.ROB;
            case GUN -> Kind.TEACH;
            case KIND_WORD, COMPLIMENT, DRINK -> Kind.KIND;
            case COURT, FLIRT, SWEET, LOVE_YOU, HUG, CLOSE, HEART, HEART_FLIRT, HEART_LOVING, HEART_CUTE, US_LOVE, US_SWEET, US_LIKES, SAY_1, SAY_2, SAY_3,
                PLAY, TICKLE -> Kind.LOVE;
            case KISS, KISS_LIPS, KISS_CHEEK, KISS_BROW, KISS_HAND, KISS_DIP, KISS_LIFT -> Kind.KISS;
            case PROPOSE, US, US_MET, US_FUTURE -> Kind.RINGS;
            case DATE -> Kind.DATE;
            case STARS, HEART_DREAMS -> Kind.STARS;
            case STARE, US_JEALOUS -> Kind.LOOK;
            case BED, ASHORE, HEART_KIDS, GO_HOME, ALL_HOME, SET_HOME -> Kind.HOME;
            case ABOARD, NEW_SHIP, SHIPYARD, HEART_SHIP -> Kind.SHIP;
            case TRADE, GALLEY -> Kind.TRADE;
            case DEED, HEART_VILLAGE -> Kind.LAND;
            case HEART_PLACES -> Kind.MAP;
            case BRAG, HEART_TITLES -> Kind.NAME;
            case HEART_BOUNTY -> Kind.POSTER;
            case HEART_WORK -> Kind.WORK;
            case RUMOURS -> Kind.RUMOUR;
            case TEACH -> Kind.TEACH;
            case DANCE, US_QUIZ -> Kind.KIND;
            case ASK_1, ASK_2, ASK_3, ASK_4, ASK_5, ASK_6 -> Kind.ASK;
            default -> Kind.WORD;
        };
    }

    private SeaTalkView() {
    }

    // ---------------------------------------------------------------- the whole of it

    /** An answer as it is laid out: which, its words' lines, its box. */
    private record Card(int index, int number, List<String> lines, int[] box) {
    }

    /** Draws the talk as it is now and returns its clickable areas: "choice:N" -> {x0, y0, x1, y1} (only the answers already in). */
    public static Map<String, int[]> draw(UiCanvas c, int width, int height, Model model, double mouseX, double mouseY, double time, Motion m) {
        Map<String, int[]> hits = new LinkedHashMap<>();
        String text = plain(model.line());
        int boxW = Math.min(WIDEST, width - 16);
        int x = (width - boxW) / 2;
        List<String> lines = wrap(c, text, boxW - PAD * 2 - 4);
        int rows = Math.max(LEAST_LINES, Math.min(MOST_LINES, lines.size()));
        int boxH = HEADER + 6 + rows * LINE + FOOT + 2;
        double up = ease(m.opened() / RISE);
        int still = height - 6 - boxH;
        int y = still + (int) Math.round((1.0 - up) * 40.0);
        int shown = revealed(text, m.typed());
        boolean talking = shown < text.length();

        c.gradient(0, Math.max(0, still - 70), width, height, 0x00060910, fade(0xD0060910, (float) up));
        box(c, x, y, x + boxW, y + boxH);
        header(c, model, x, y, boxW, talking, time, m);
        words(c, model, text, lines, rows, shown, talking, x + PAD + 2, y + HEADER + 7, time);
        subject(c, model.subject(), x + PAD + FACE + 12, y, boxW, (float) up);
        foot(c, hits, model, x, y + boxH - FOOT, boxW, talking, mouseX, mouseY, time);
        if (talking) {
            return hits;
        }
        double since = m.typed() == Double.POSITIVE_INFINITY ? 10.0 : m.typed() - duration(text);
        int k = 0;
        for (Card card : cards(c, model, x, still, boxW)) {
            float in = (float) ease((since - k++ * STAGGER) / FADE);
            if (in <= 0.01F) {
                continue;
            }
            int[] b = card.box();
            boolean hover = in > 0.95F && inside(b, mouseX, mouseY);
            card(c, model, card, Math.round((1.0F - in) * 18.0F) - (hover ? 3 : 0), hover, in);
            if (in > 0.95F) {
                hits.put("choice:" + card.index(), b);
            }
        }
        return hits;
    }

    /** Where every answer of the column goes: one column over the box's right end, tighter where there is little room, two where there is less. */
    private static List<Card> cards(UiCanvas c, Model model, int x, int boxTop, int boxW) {
        List<Integer> column = new ArrayList<>();
        boolean full = false;
        for (int i = 0; i < model.labels().size(); i++) {
            if (!model.kind(i).foot()) {
                column.add(i);
                full |= model.labels().get(i).length() > LONG;
            }
        }
        int wide = full ? Math.min(COLUMN_LONG, boxW * 66 / 100) : Math.min(COLUMN, boxW / 2);
        int over = OUT + 6; // two columns reach over their face and the subject's plate: they end above those
        for (int[] way : new int[][] {{CARD, GAP, 1}, {CARD - 2, 1, 1}, {CARD, GAP, 2}, {CARD - 3, 1, 2}}) {
            int across = way[2] == 1 ? wide : (boxW - 6) / 2;
            int each = way[2] == 1 ? column.size() : (column.size() + 1) / 2;
            List<Card> out = new ArrayList<>();
            int[] tall = new int[2];
            for (int n = 0; n < column.size(); n++) {
                int i = column.get(n);
                Dialogue.Word stands = model.stands(i);
                int before = stands != null && stands.ideal() ? c.width(stands.label.toUpperCase(Locale.ROOT)) + 6 : 0;
                List<String> words = wrap(c, model.labels().get(i), across - WORDS - 7, before);
                int high = way[0] + MORE * (words.size() - 1);
                int in = n / Math.max(1, each);
                int left = way[2] == 1 ? x + boxW - across : x + in * (across + 6);
                out.add(new Card(i, n + 1, words, new int[] {left, tall[in], left + across, tall[in] + high}));
                tall[in] += high + way[1];
            }
            int most = Math.max(tall[0], tall[1]) - way[1];
            int low = boxTop - 8 - (way[2] == 1 ? 0 : over);
            if (most <= low - 4 || way[0] == CARD - 3) {
                int top = Math.max(4, low - most);
                for (Card card : out) {
                    card.box()[1] += top;
                    card.box()[3] += top;
                }
                return out;
            }
        }
        return List.of();
    }

    // ---------------------------------------------------------------- the box

    /** Dark glass with soft corners, a brass hairline along its top, the shade of it below. */
    private static void box(UiCanvas c, int x0, int y0, int x1, int y1) {
        DeckUi.round(c, x0 + 2, y0 + 3, x1 + 2, y1 + 3, 3, 0x50000000);
        DeckUi.round(c, x0, y0, x1, y1, 3, 0xF0131B27, 0xF00C121A);
        DeckUi.outline(c, x0, y0, x1, y1, 3, DeckUi.PANEL_EDGE);
        c.fill(x0 + 3, y0, x1 - 3, y0 + 1, DeckUi.BRASS_DARK);
        c.fill(x0 + 24, y0, x1 - 24, y0 + 1, DeckUi.BRASS);
    }

    /** What marks their kind: a pirate's red, the Navy's blue, a townsperson's brass, the family's rose. */
    static int own(Model model) {
        return model.partner() || model.speaker() == 3 ? ROSE : model.speaker() == 0 ? 0xFFD9584E : model.speaker() == 1 ? 0xFF6FA6E8 : DeckUi.BRASS;
    }

    private static void header(UiCanvas c, Model model, int x, int y, int boxW, boolean talking, double time, Motion m) {
        portrait(c, model, x + PAD - 2, y - OUT, talking, time);
        int right = bond(c, model, x + boxW - PAD, y + 7, m, time);
        int tx = x + PAD + FACE + 12;
        c.bigText(model.name(), tx, y + 7, DeckUi.TEXT, true, 1.5F);
        int at = tx + Math.round(c.width(model.name()) * 1.5F) + 8;
        String tag = model.tag() != null && !model.tag().isEmpty() ? model.tag() : model.ally() ? model.speaker() == 0 ? "SAILS WITH YOU" : "AT YOUR SIDE" : "";
        String title = model.title().toUpperCase(Locale.ROOT);
        String temper = model.temper() == null ? "" : model.temper().toUpperCase(Locale.ROOT);
        int chip = tag.isEmpty() ? 0 : c.width(tag) + 16;
        String sub = temper.isEmpty() ? title : title + "  \u00B7  " + temper;
        int room = right - 10 - at - (chip == 0 ? 0 : chip + 8);
        if (c.width(sub) > room) {
            sub = c.width(title) <= room ? title : temper.length() > 0 && c.width(temper) <= room ? temper : "";
        }
        if (!sub.isEmpty()) {
            c.text(sub, at, y + 11, DeckUi.DIM, false);
            at += c.width(sub) + 8;
        }
        if (chip > 0 && at + chip <= right - 6) {
            int colour = own(model);
            DeckUi.round(c, at, y + 8, at + chip, y + 21, 2, mix(colour, 0xFF0C1219, 0.78F));
            DeckUi.outline(c, at, y + 8, at + chip, y + 21, 2, mix(colour, 0xFF0C1219, 0.45F));
            c.text(tag, at + 8, y + 11, colour, false);
        }
        c.fill(x + PAD + FACE + 6, y + HEADER, x + boxW - PAD, y + HEADER + 1, DeckUi.RULE);
    }

    /** Their face (the canvas's own), framed in the colour of their kind, brighter while they talk; their mood at its corner. */
    private static void portrait(UiCanvas c, Model model, int x, int y, boolean talking, double time) {
        int colour = own(model);
        float glow = talking ? 0.55F + 0.45F * (float) Math.sin(time * 8.0) : 0.0F;
        DeckUi.round(c, x + 1, y + 3, x + FACE + 5, y + FACE + 6, 3, 0x60000000);
        DeckUi.round(c, x, y, x + FACE + 4, y + FACE + 4, 3, mix(colour, 0xFFFFF4DC, glow * 0.45F));
        DeckUi.round(c, x + 1, y + 1, x + FACE + 3, y + FACE + 3, 2, 0xFF0C1219);
        c.gradient(x + 2, y + 2, x + FACE + 2, y + FACE + 2, mix(colour, 0xFF182231, 0.72F), 0xFF141C28);
        c.face(x + 2, y + 2, FACE);
        Dialogue.Mood mood = model.mood() < 0 ? null : Dialogue.Mood.byOrdinal(model.mood());
        if (mood != null && mood != Dialogue.Mood.CALM) {
            int bx = x + FACE - 6;
            int by = y - 5 - (int) Math.round(1.2 * Math.abs(Math.sin(time * 2.2)));
            DeckUi.round(c, bx, by, bx + 15, by + 14, 3, 0xFF0C1219);
            DeckUi.round(c, bx + 1, by + 1, bx + 14, by + 13, 2, 0xFFF4ECDA);
            c.polygon(new float[] {bx + 2, bx + 7, bx + 1}, new float[] {by + 12, by + 12, by + 17}, 0xFFF4ECDA);
            mood(c, mood, bx + 3, by + 2, time);
        }
    }

    /** A mood's sign, nine pixels square at ({@code x}, {@code y}) on pale paper. */
    private static void mood(UiCanvas c, Dialogue.Mood mood, int x, int y, double time) {
        switch (mood) {
            case TENDER -> DeckUi.symbol(c, Glyph.HEART_RED, x, y, 1);
            case SHY -> DeckUi.symbol(c, Glyph.HEART_PINK, x, y, 1);
            case HURT -> DeckUi.symbol(c, Glyph.HEART_BROKEN, x, y, 1);
            case ANGRY -> DeckUi.symbol(c, Glyph.FLAME, x, y, 1);
            case PROUD -> DeckUi.symbol(c, Glyph.STAR, x, y, 1);
            case GLAD, AMUSED -> {
                // two shut eyes and a wide smile
                int ink = 0xFF7A4A1E;
                c.fill(x + 1, y + 2, x + 3, y + 3, ink);
                c.fill(x + 6, y + 2, x + 8, y + 3, ink);
                c.fill(x, y + 3, x + 1, y + 4, ink);
                c.fill(x + 3, y + 3, x + 4, y + 4, ink);
                c.fill(x + 5, y + 3, x + 6, y + 4, ink);
                c.fill(x + 8, y + 3, x + 9, y + 4, ink);
                c.fill(x + 2, y + 6, x + 7, y + 8, mood == Dialogue.Mood.AMUSED ? 0xFFC8485A : ink);
                c.fill(x + 1, y + 5, x + 2, y + 6, ink);
                c.fill(x + 7, y + 5, x + 8, y + 6, ink);
            }
            case THINKING -> {
                int on = (int) (time * 2.5) % 4;
                for (int i = 0; i < 3; i++) {
                    c.fill(x + i * 3 + 1, y + 4, x + i * 3 + 3, y + 6, i < on ? 0xFF3A4658 : 0xFFB4AD9E);
                }
            }
            case SAD, WORRIED -> {
                // a tear, a bead of sweat
                int low = mood == Dialogue.Mood.SAD ? 0xFF3F86D8 : 0xFF58B4D8;
                c.polygon(new float[] {x + 4.5F, x + 7.4F, x + 1.6F}, new float[] {y, y + 5, y + 5}, low);
                PirateUi.circle(c, x + 4.5F, y + 5.6F, 3.0F, low);
                c.fill(x + 3, y + 5, x + 4, y + 7, 0xFFE4F4FF);
            }
            default -> {
                // struck: an exclamation mark
                c.fill(x + 3, y, x + 6, y + 6, 0xFFD0483C);
                c.fill(x + 3, y + 7, x + 6, y + 9, 0xFFD0483C);
            }
        }
    }

    /**
     * How they stand with the player, its right end at {@code right}: a partner's or a child's five hearts, for anybody else the word for it and a bar;
     * under it what they believe in, once known; the last change floating up off it. Returns where it starts.
     */
    private static int bond(UiCanvas c, Model model, int right, int y, Motion m, double time) {
        float regard = m.regardShown();
        int left;
        int middle;
        if (model.partner() || model.speaker() == 3) {
            left = right - 5 * 11;
            middle = left + Math.round(55 * Math.max(0.0F, Math.min(1.0F, regard / SeaBonds.MOST)));
            float full = Math.max(0.0F, regard) / SeaBonds.MOST * 5.0F;
            for (int i = 0; i < 5; i++) {
                float beat = i == Math.min(4, (int) full) ? 1.0F + 0.10F * (float) Math.max(0.0, Math.sin(time * 5.0)) : 1.0F;
                float cx = left + i * 11 + 5.0F;
                heart(c, cx, y + 4.0F, 5.2F, 0xFF05080C);
                heart(c, cx, y + 4.0F, 4.3F, 0xFF2A3444);
                float share = Math.max(0.0F, Math.min(1.0F, full - i));
                if (share > 0.02F) {
                    heart(c, cx, y + 4.0F, 4.3F * beat * (0.55F + 0.45F * share), mix(0xFF7A3248, HEART, share));
                }
            }
        } else {
            SeaBonds.Band band = SeaBonds.band(Math.round(regard));
            int colour = BANDS[band.ordinal()];
            String word = band.label().toUpperCase(Locale.ROOT);
            int bar = 64;
            left = right - bar - 6 - c.width(word);
            c.text(word, left, y, colour, false);
            int from = right - bar;
            DeckUi.round(c, from, y + 1, right, y + 7, 1, 0xFF05080C);
            c.fill(from + 1, y + 2, right - 1, y + 6, 0xFF222D3D);
            middle = from + 1 + Math.round((regard - SeaBonds.LEAST) / (float) (SeaBonds.MOST - SeaBonds.LEAST) * (bar - 2));
            c.gradient(from + 1, y + 2, Math.max(from + 1, middle), y + 6, mix(colour, 0xFFFFFFFF, 0.25F), colour);
        }
        if (m.delta() != 0 && m.deltaAge() < 1.8) {
            float life = (float) (m.deltaAge() / 1.8);
            int alpha = Math.max(8, Math.round(255 * (1.0F - life * life)));
            String delta = (m.delta() > 0 ? "+" : "") + m.delta();
            c.text(delta, Math.min(right, middle + 4) - c.width(delta), y - 12 - Math.round(life * 12.0F), alpha << 24 | (m.delta() > 0 ? 0x9BE8A6 : 0xF07A6E), true);
        }
        Dialogue.Word creed = Dialogue.Word.byOrdinal(model.creed());
        if (creed != null && creed.ideal()) {
            String says = "believes in ";
            int all = Math.round((c.width(says) + c.width(creed.label)) * 0.8F);
            c.bigText(says, right - all, y + 10, DeckUi.FAINT, false, 0.8F);
            c.bigText(creed.label, right - Math.round(c.width(creed.label) * 0.8F), y + 10, colour(creed), false, 0.8F);
            left = Math.min(left, right - all);
        }
        return left;
    }

    /** What it is about, on a small plate of its own over the box. */
    private static void subject(UiCanvas c, String subject, int x, int boxY, int boxW, float in) {
        if (subject == null || subject.isEmpty() || in < 0.05F) {
            return;
        }
        String s = c.fit(subject, boxW / 3);
        int w = c.width(s) + 14;
        DeckUi.round(c, x, boxY - 15, x + w, boxY - 2, 2, fade(0xE6131B27, in));
        DeckUi.outline(c, x, boxY - 15, x + w, boxY - 2, 2, fade(DeckUi.BRASS_DARK, in));
        c.text(s, x + 7, boxY - 12, fade(DeckUi.BRASS_LIGHT, in), false);
    }

    /** Their words, as far as they have come; what they do ("*smiles*") set softer. */
    private static void words(UiCanvas c, Model model, String text, List<String> lines, int rows, int shown, boolean talking, int x, int y, double time) {
        boolean[] soft = soft(model.line());
        int from = 0;
        for (int i = 0; i < Math.min(rows, lines.size()); i++) {
            String line = lines.get(i);
            int to = Math.min(line.length(), shown - from);
            if (to <= 0) {
                break;
            }
            int at = x;
            int k = 0;
            while (k < to) {
                boolean is = from + k < soft.length && soft[from + k];
                int end = k;
                while (end < to && (from + end < soft.length && soft[from + end]) == is) {
                    end++;
                }
                String part = line.substring(k, end);
                c.text(part, at, y + i * LINE, is ? SOFT : DeckUi.TEXT, false);
                at += c.width(part);
                k = end;
            }
            if (i == rows - 1 && lines.size() > rows && !talking) {
                c.text(" ...", at, y + i * LINE, DeckUi.DIM, false);
            }
            if (talking && to < line.length() + (i == lines.size() - 1 ? 0 : 1) && (int) (time * 4.0) % 2 == 0) {
                c.fill(at + 1, y + i * LINE, at + 2, y + i * LINE + 8, DeckUi.BRASS_LIGHT);
            }
            from += line.length() + 1;
        }
    }

    /** The box's foot: which keys do what on the left, back and leaving on the right. */
    private static void foot(UiCanvas c, Map<String, int[]> hits, Model model, int x, int y, int boxW, boolean talking, double mouseX, double mouseY,
                             double time) {
        int right = x + boxW - PAD;
        for (int i = model.labels().size() - 1; i >= 0; i--) {
            Kind kind = model.kind(i);
            if (!kind.foot()) {
                continue;
            }
            String label = c.fit(model.labels().get(i), boxW / 4);
            String key = kind == Kind.LEAVE ? "ESC" : "0";
            int keyW = c.width(key) + 5;
            int w = keyW + 5 + c.width(label);
            int[] b = {right - w, y, right, y + 12};
            boolean hover = !talking && inside(b, mouseX, mouseY);
            key(c, key, b[0], y + 1, hover);
            c.text(label, b[0] + keyW + 5, y + 2, hover ? DeckUi.BRASS_LIGHT : talking ? DeckUi.FAINT : DeckUi.DIM, false);
            if (!talking) {
                hits.put("choice:" + i, b);
            }
            right = b[0] - 14;
        }
        if (talking) {
            key(c, "SPACE", x + PAD + 2, y + 1, false);
            c.text("skip", x + PAD + 2 + c.width("SPACE") + 10, y + 2, DeckUi.FAINT, false);
        }
    }

    private static void key(UiCanvas c, String key, int x, int y, boolean lit) {
        int w = c.width(key) + 5;
        DeckUi.round(c, x, y, x + w, y + 11, 1, lit ? DeckUi.BRASS : 0xFF35445A);
        DeckUi.round(c, x + 1, y + 1, x + w - 1, y + 9, 1, lit ? 0xFF3A2E16 : 0xFF1A2433);
        c.text(key, x + 3, y + 1, lit ? DeckUi.BRASS_LIGHT : 0xFFB9C2CE, false);
    }

    // ---------------------------------------------------------------- the answers

    /** An ideal's colour. */
    public static int colour(Dialogue.Word word) {
        return switch (word) {
            case JUSTICE -> 0xFF86B8F4;
            case FREEDOM -> 0xFF7FE0CC;
            case POWER -> 0xFFF4905E;
            case MERCY -> 0xFFF3E3A4;
            case FAMILY -> 0xFFF4A6BC;
            case FORTUNE -> 0xFFEBC04E;
            default -> DeckUi.TEXT;
        };
    }

    /** What an answer's symbol is by what it stands for. */
    static Glyph glyph(Dialogue.Word word) {
        return switch (word) {
            case JUSTICE -> Glyph.SHIELD;
            case FREEDOM -> Glyph.WIND;
            case POWER -> Glyph.FLAME;
            case MERCY -> Glyph.SPARKLE;
            case FAMILY -> Glyph.HOUSE;
            case FORTUNE -> Glyph.HEX;
            case SWEET -> Glyph.HEART_PINK;
            case HONEST -> Glyph.HEART_RED;
            case COLD -> Glyph.HEART_BROKEN;
            default -> Glyph.NOTE;
        };
    }

    private static void card(UiCanvas c, Model model, Card card, int dx, boolean hover, float in) {
        int[] b = card.box();
        int x0 = b[0] + dx;
        int x1 = b[2] + dx;
        Dialogue.Word stands = model.stands(card.index());
        Kind kind = model.kind(card.index());
        boolean cruel = kind == Kind.CRUEL || kind == Kind.ROB;
        int accent = stands != null && stands.ideal() ? colour(stands) : cruel ? DeckUi.RED : DeckUi.BRASS;
        DeckUi.round(c, x0 + 1, b[1] + 2, x1 + 1, b[3] + 2, 2, fade(0x48000000, in));
        DeckUi.round(c, x0, b[1], x1, b[3], 2, fade(hover ? 0xF4283750 : 0xE61A2433, in), fade(hover ? 0xF41E2A3D : 0xE6131B27, in));
        DeckUi.outline(c, x0, b[1], x1, b[3], 2, fade(hover ? accent : 0xFF2C394B, in));
        c.fill(x0, b[1] + 2, x0 + 2, b[3] - 2, fade(hover ? accent : mix(accent, 0xFF131B27, 0.45F), in));
        int alpha = Math.round(255 * in);
        int first = b[1] + (b[3] - b[1] - (card.lines().size() * MORE - 2)) / 2;
        String number = card.number() < 10 ? String.valueOf(card.number()) : "";
        c.text(number, x0 + 10 - c.width(number) / 2, first, alpha << 24 | (hover ? accent : DeckUi.FAINT) & 0xFFFFFF, false);
        Glyph glyph = stands != null ? glyph(stands) : kind.glyph;
        if (glyph != null && in > 0.5F) {
            DeckUi.symbol(c, glyph, x0 + 18, first - 1, 1);
        }
        int tx = x0 + WORDS;
        int colour = cruel ? 0xF0A096 : hover ? 0xFFF8E8 : DeckUi.TEXT & 0xFFFFFF;
        for (int i = 0; i < card.lines().size(); i++) {
            int at = tx;
            if (i == 0 && stands != null && stands.ideal()) {
                String label = stands.label.toUpperCase(Locale.ROOT);
                c.text(label, at, first, alpha << 24 | accent & 0xFFFFFF, false);
                at += c.width(label) + 6;
            }
            c.text(card.lines().get(i), at, first + i * MORE, alpha << 24 | colour, false);
        }
    }

    /** A heart of half-width {@code r} centred at ({@code cx}, {@code cy}). */
    static void heart(UiCanvas c, float cx, float cy, float r, int colour) {
        PirateUi.circle(c, cx - r * 0.5F, cy - r * 0.2F, r * 0.56F, colour);
        PirateUi.circle(c, cx + r * 0.5F, cy - r * 0.2F, r * 0.56F, colour);
        c.polygon(new float[] {cx - r * 1.02F, cx + r * 1.02F, cx}, new float[] {cy - r * 0.05F, cy - r * 0.05F, cy + r * 1.05F}, colour);
    }

    // ---------------------------------------------------------------- the words coming

    /** What is said without the marks round what is only done. */
    public static String plain(String line) {
        return line == null ? "" : line.replace("*", "");
    }

    /** Which letters of {@link #plain} are of something done, not said. */
    static boolean[] soft(String line) {
        String text = plain(line);
        boolean[] out = new boolean[text.length()];
        if (text.length() == 0 || (line.length() - text.length()) % 2 != 0) {
            return out;
        }
        boolean on = false;
        int at = 0;
        for (int i = 0; i < line.length(); i++) {
            if (line.charAt(i) == '*') {
                on = !on;
            } else {
                out[at++] = on;
            }
        }
        return out;
    }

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

    static boolean inside(int[] b, double x, double y) {
        return x >= b[0] && x < b[2] && y >= b[1] && y < b[3];
    }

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
        return wrap(c, text, width, 0);
    }

    /** {@code text} in lines of at most {@code width}, the first of them {@code before} shorter. */
    static List<String> wrap(UiCanvas c, String text, int width, int before) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String tried = line.length() == 0 ? word : line + " " + word;
            if (c.width(tried) > width - (out.isEmpty() ? before : 0) && line.length() > 0) {
                out.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (line.length() > 0 || out.isEmpty()) {
            out.add(line.toString());
        }
        return out;
    }
}
