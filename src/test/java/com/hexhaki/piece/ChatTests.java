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
package com.hexhaki.piece;

import com.hexhaki.piece.chat.ChatName;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.chat.Markup;
import com.hexhaki.piece.server.Say;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import javax.imageio.ImageIO;

/** The chat: the symbols and their font, the written text's looks, what stands before a player's name, and every line's shape. */
public final class ChatTests {
    private ChatTests() {
    }

    public static void main(String[] args) throws Exception {
        symbols();
        markup();
        names();
        lines();
        Check.done("ChatTests");
    }

    static String read(String path) throws Exception {
        return Files.readString(new File(path).toPath(), StandardCharsets.UTF_8);
    }

    static void symbols() throws Exception {
        String assets = "src/main/resources/assets/hexhaki/";
        String font = read(assets + "font/glyphs.json");
        BufferedImage sheet = ImageIO.read(new File(assets + "textures/font/glyphs.png"));
        int cell = Glyph.WIDTH - 1;
        Check.that(sheet.getWidth() == 16 * cell && sheet.getHeight() % cell == 0, "sixteen symbols a row, nine pixels each");
        String art = read("tools/glyphs.py");
        int last = 0;
        for (Glyph g : Glyph.values()) {
            Check.that(font.contains(String.format("\\u%04x", (int) g.character)), g.name() + " is in the font");
            int at = art.indexOf("(\"" + g.name() + "\", ");
            Check.that(at > last, g.name() + " is drawn, in the texture's order");
            last = at;
            int x0 = g.ordinal() % 16 * cell;
            int y0 = g.ordinal() / 16 * cell;
            int inked = 0;
            for (int i = 0; i < cell * cell; i++) {
                inked += (sheet.getRGB(x0 + i % cell, y0 + i / cell) >>> 24) != 0 ? 1 : 0;
            }
            Check.that(inked >= 18, g.name() + " has something to see (" + inked + ")");
            Check.that(Glyph.is(g.character) && g.toString().length() == 1, "one character each");
        }
        // the Hexes' coin is a picture of its own, given before the others and left out of theirs
        BufferedImage coin = ImageIO.read(new File(assets + "textures/font/hexes_coin.png"));
        String hex = String.format("\\u%04x", (int) Glyph.HEX.character);
        Check.that(coin.getWidth() == 64 && coin.getHeight() == 64 && font.indexOf("hexes_coin.png") < font.indexOf("glyphs.png")
            && font.indexOf(hex) == font.lastIndexOf(hex) && font.indexOf(hex) < font.indexOf("glyphs.png"), "one coin, the fine one");
        Check.that(!Glyph.is('A') && !Glyph.is((char) (Glyph.values()[Glyph.values().length - 1].character + 1)), "and nothing else is one");
        Check.that(Glyph.in("a" + Glyph.STAR) && !Glyph.in("plain"), "found in a text");
        String said = read("src/main/resources/data/minecraft/chat_type/chat.json");
        String lang = read(assets + "lang/en_us.json");
        Check.that(said.contains("\"translation_key\": \"chat.hexhaki.said\"") && said.contains("\"sender\"") && said.contains("\"content\"")
            && lang.contains("\"chat.hexhaki.said\": \"%s"), "a player's line is the name, a colon and the words");
        Check.that(!lang.contains("<%s>"), "no angle brackets round a name");
    }

    static void markup() {
        List<Markup.Run> runs = Markup.parse("a\u00a7cb\u00a7lc\u00a7rd" + Glyph.STAR + "e");
        Check.that(runs.size() == 6 && runs.get(0).colour() == Markup.NONE && runs.get(1).colour() == 0xFF5555 && !runs.get(1).bold()
            && runs.get(2).bold() && runs.get(2).colour() == 0xFF5555 && runs.get(3).colour() == Markup.NONE && !runs.get(3).bold()
            && runs.get(4).symbol() && runs.get(4).colour() == 0xFFFFFF && !runs.get(5).symbol(), "Minecraft's codes and a symbol: " + runs);
        runs = Markup.parse(Markup.colour(0xE8A33D) + "gold " + Glyph.HEX + "still");
        Check.that(runs.size() == 3 && runs.get(0).colour() == 0xE8A33D && runs.get(2).colour() == 0xE8A33D, "a colour of its own goes on past a symbol");
        Check.that(Markup.parse("\u00a7#12 no \u00a7z").size() == 1, "what is no code is left as written");
        Check.that(Markup.parse("").isEmpty() && Markup.plain("\u00a7a" + Glyph.HEX + " 5").equals(" 5"), "plain words");
        for (String s : new String[] {"\u00a7", "\u00a7#", "\u00a7#FFFFF", "x\u00a7"}) {
            Check.that(Markup.parse(s).size() == 1, "cut short: " + s.length());
        }
    }

    static void names() {
        String whole = ChatName.before(ChatName.MARRIED, "Straw Hats", Faction.PIRATE, 4);
        String plate = com.hexhaki.piece.chat.RankTag.pirate(4);
        Check.that(whole.indexOf(Glyph.HEART_RED.character) == 0 && whole.indexOf("Straw Hats") < whole.indexOf(plate) && whole.endsWith(plate + " "),
            "the heart, the crew, the rank: " + Markup.plain(whole));
        Check.that(Markup.plain(whole).equals(" [Straw Hats]  "), "as it reads: '" + Markup.plain(whole) + "'");
        Markup.Run tag = Markup.parse(whole).stream().filter(r -> r.text().equals(plate)).findFirst().orElseThrow();
        Check.that(tag.symbol() && tag.colour() == 0xFFFFFF, "a plate stands in its own font and colours");
        Check.that(ChatName.before(ChatName.COURTING, "", Faction.MARINE, 0).startsWith(Glyph.HEART_PINK + " " + Glyph.ANCHOR),
            "a pink heart while courting, no crew, a marine's anchor");
        Check.that(ChatName.before(0, "", Faction.UNSET, 1).isEmpty() && ChatName.before(0, null, null, 1).isEmpty(), "a drifter's name stands alone");
        Check.that(ChatName.before(0, "Reds", Faction.UNSET, 0).endsWith("] "), "a space before the name");
    }

    static void lines() throws Exception {
        for (Say.Look look : Say.Look.values()) {
            String line = Say.line(look, "Title", "words \u00a77(aside)");
            Check.that(line.startsWith(look.symbol + " ") && Markup.plain(line).equals(" Title \u00b7 words (aside)"), look + ": " + Markup.plain(line));
            Check.that(Markup.plain(Say.line(look, "", "words")).equals(" words") && Markup.plain(Say.line(look, "Title", "")).equals(" Title"),
                "with no title, with no words");
        }
        Check.that(Markup.plain(Say.speech(Faction.PIRATE, "Rookie Ann", "Ahoy")).equals(" Rookie Ann: Ahoy")
            && Markup.plain(Say.speech("Ann", 0xFFFFFF, "Ahoy")).equals("Ann: Ahoy"), "somebody's words read as a player's");
        // one way of saying it: nothing else in the expansion writes to the chat
        for (File f : sources(new File("src/main/java"))) {
            String s = read(f.getPath());
            if (!f.getName().equals("Say.java") && !f.getName().equals("OldLines.java")) {
                for (int i = s.indexOf("m_5661_("); i >= 0; i = s.indexOf("m_5661_(", i + 1)) {
                    Check.that(call(s, i + 8).trim().endsWith("true"), f.getName() + ": a line for the chat is server/Say's to say");
                }
            }
        }
    }

    /** What is written between the parentheses open at {@code from}, strings left out of the count. */
    static String call(String s, int from) {
        int depth = 1;
        boolean text = false;
        for (int i = from; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"' && s.charAt(i - 1) != '\\') {
                text = !text;
            } else if (!text && (c == '(' || c == ')')) {
                depth += c == '(' ? 1 : -1;
                if (depth == 0) {
                    return s.substring(from, i);
                }
            }
        }
        return "";
    }

    static List<File> sources(File dir) {
        List<File> out = new java.util.ArrayList<>();
        for (File f : dir.listFiles()) {
            if (f.isDirectory()) {
                out.addAll(sources(f));
            } else if (f.getName().endsWith(".java")) {
                out.add(f);
            }
        }
        return out;
    }
}
