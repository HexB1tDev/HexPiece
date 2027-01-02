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
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.ui.GateView;
import com.hexhaki.piece.ui.CreationView;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.ui.UiCanvas;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayDeque;
import java.util.Deque;
import javax.imageio.ImageIO;

/**
 * Renders HexPiece's menus offline (the same view code the game runs) to PNGs, in GUI pixels scaled up 2x, to judge them.
 * Usage: java -cp build/preview:build/classes UiPreview out-dir
 */
public class UiPreview {
    /** 4.1.9: the skin whose face ImageCanvas.face draws (null: a placeholder face). */
    static java.awt.image.BufferedImage FACE_SKIN;

    static final class ImageCanvas implements UiCanvas {
        final Graphics2D g;
        final Deque<AffineTransform> stack = new ArrayDeque<>();

        ImageCanvas(Graphics2D g) {
            this.g = g;
        }

        static Color colour(int argb) {
            return new Color((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, (argb >>> 24) & 255);
        }

        public void fill(int x0, int y0, int x1, int y1, int argb) {
            this.g.setColor(colour(argb));
            this.g.fillRect(Math.min(x0, x1), Math.min(y0, y1), Math.abs(x1 - x0), Math.abs(y1 - y0));
        }

        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
            for (int y = y0; y < y1; y++) {
                float t = (y - y0) / (float) Math.max(1, y1 - y0 - 1);
                int a = (int) (((top >>> 24) & 255) * (1 - t) + ((bottom >>> 24) & 255) * t);
                int r = (int) (((top >> 16) & 255) * (1 - t) + ((bottom >> 16) & 255) * t);
                int gr = (int) (((top >> 8) & 255) * (1 - t) + ((bottom >> 8) & 255) * t);
                int b = (int) ((top & 255) * (1 - t) + (bottom & 255) * t);
                this.fill(x0, y, x1, y + 1, a << 24 | r << 16 | gr << 8 | b);
            }
        }

        public void text(String text, int x, int y, int argb, boolean shadow) {
            if (shadow) {
                this.g.setColor(colour(argb & 0xFF000000 | (argb & 0xFCFCFC) >> 2));
                this.glyphs(text, x + 1, y + 8);
            }
            this.g.setColor(colour(argb));
            this.glyphs(text, x, y + 7);
        }

        /**
         * 5.2.6: each glyph at Minecraft's own advance (its default font: most glyphs 5 pixels and a pixel's gap), so a line here is as
         * long as in the game (this font's are a third narrower: menus judged here fitted text the game cuts).
         */
        void glyphs(String text, int x, int baseline) {
            java.awt.FontMetrics m = this.g.getFontMetrics();
            int at = x;
            for (int i = 0; i < text.length(); i++) {
                char ch = text.charAt(i);
                int cell = advance(ch);
                if (com.hexhaki.piece.chat.Glyph.is(ch)) {
                    // the mod's own symbols, in their own colours (a pixel over a letter's top)
                    int k = ch - com.hexhaki.piece.chat.Glyph.values()[0].character;
                    java.awt.Composite was = this.g.getComposite();
                    this.g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, this.g.getColor().getAlpha() / 255F));
                    if (ch == com.hexhaki.piece.chat.Glyph.HEX.character) {
                        this.g.drawImage(coin(), at, baseline - 8, 9, 9, null); // a finer picture of its own
                    } else {
                        this.g.drawImage(symbols(), at, baseline - 8, at + 9, baseline + 1, k % 16 * 9, k / 16 * 9, k % 16 * 9 + 9, k / 16 * 9 + 9, null);
                    }
                    this.g.setComposite(was);
                } else if (ASCII != null) {
                    if (ch == '\u00b7') {
                        this.g.fillRect(at, baseline - 3, 1, 1);
                        at += cell;
                        continue;
                    }
                    int k = ch < 256 ? ch : '?';
                    for (int p = 0; p < 64; p++) {
                        if (ASCII.getRGB(k % 16 * 8 + p % 8, k / 16 * 8 + p / 8) >>> 24 != 0) {
                            this.g.fillRect(at + p % 8, baseline - 7 + p / 8, 1, 1);
                        }
                    }
                } else {
                    String one = String.valueOf(ch);
                    this.g.drawString(one, at + Math.max(0, (cell - 1 - m.stringWidth(one)) / 2), baseline);
                }
                at += cell;
            }
        }

        /** The game's own letters (its ascii.png, given with -Dascii=...: it is not kept here), or null: this machine's font stands in. */
        static final BufferedImage ASCII = sheet(System.getProperty("ascii"));
        private static BufferedImage symbols;
        private static BufferedImage coin;

        static BufferedImage sheet(String path) {
            try {
                return path == null ? null : ImageIO.read(new File(path));
            } catch (java.io.IOException missing) {
                return null;
            }
        }

        static BufferedImage coin() {
            if (coin == null) {
                coin = sheet("src/main/resources/assets/hexhaki/textures/font/hexes_coin.png");
            }
            return coin;
        }

        static BufferedImage symbols() {
            if (symbols == null) {
                symbols = sheet("src/main/resources/assets/hexhaki/textures/font/glyphs.png");
            }
            return symbols;
        }

        /** The last column with ink of a cell of {@code sheet}. */
        static int right(BufferedImage sheet, int x, int y, int cell) {
            for (int i = cell - 1; i >= 0; i--) {
                for (int k = 0; k < cell; k++) {
                    if (sheet.getRGB(x + i, y + k) >>> 24 != 0) {
                        return i;
                    }
                }
            }
            return 0;
        }

        /** A glyph's advance in Minecraft's default font (its ascii sheet: a glyph's width and one pixel), or a symbol's. */
        static int advance(char ch) {
            if (com.hexhaki.piece.chat.Glyph.is(ch)) {
                int k = ch - com.hexhaki.piece.chat.Glyph.values()[0].character;
                return right(symbols(), k % 16 * 9, k / 16 * 9, 9) + 2;
            }
            return switch (ch) {
                case ' ', '"', '(', ')', '*', 'I', '[', ']', 't', '{', '}' -> 4;
                case '!', '\'', ',', '.', ':', ';', 'i', '|', '\u00b7' -> 2;
                case '`', 'l' -> 3;
                case '<', '>', 'f', 'k' -> 5;
                case '@', '~' -> 7;
                default -> 6;
            };
        }

        public int width(String text) {
            int w = 0;
            for (int i = 0; i < text.length(); i++) {
                w += advance(text.charAt(i));
            }
            return w;
        }

        public void face(int x, int y, int size) {
            if (FACE_SKIN != null) {
                // 4.1.9: a real skin's face (the head's front and its hat layer over it), as GuiCanvas draws it
                int k = FACE_SKIN.getWidth() / 64;
                this.g.drawImage(FACE_SKIN, x, y, x + size, y + size, 8 * k, 8 * k, 16 * k, 16 * k, null);
                this.g.drawImage(FACE_SKIN, x, y, x + size, y + size, 40 * k, 8 * k, 48 * k, 16 * k, null);
                return;
            }
            this.fill(x, y, x + size, y + size, 0xFF8A6A50);
            this.fill(x, y, x + size, y + size / 4, 0xFF3A2A1E);
            this.fill(x + size / 4, y + size / 2, x + size * 3 / 8, y + size * 5 / 8, 0xFFFFFFFF);
            this.fill(x + size * 5 / 8, y + size / 2, x + size * 3 / 4, y + size * 5 / 8, 0xFFFFFFFF);
        }

        private static BufferedImage marks;

        /** The title as legend/TitleTag draws it: rim, letters lit pixel by pixel, marks and stones. */
        public void title(String title, double cx, double y, double size, double t) {
            com.hexhaki.piece.legend.Titles.Metal m = com.hexhaki.piece.legend.Titles.of(title);
            int s = (int) Math.max(4, Math.ceil(size * this.g.getTransform().getScaleX()));
            int letters = this.width(title) - 1;
            double wide = com.hexhaki.piece.legend.TitleArt.wide(letters);
            int w = (int) Math.ceil(wide) + 4;
            int h = 24;
            double x0 = w / 2.0 - letters / 2.0;
            BufferedImage mask = new BufferedImage(w * s, h * s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D mg = mask.createGraphics();
            mg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            mg.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            mg.scale(s, s);
            mg.translate(x0, 0);
            mg.setFont(this.g.getFont());
            mg.setColor(Color.WHITE);
            new ImageCanvas(mg).glyphs(title, 0, 8 + 7);
            mg.dispose();
            BufferedImage out = new BufferedImage(w * s, h * s, BufferedImage.TYPE_INT_ARGB);
            if (marks == null) {
                marks = sheet("src/main/resources/assets/hexhaki/textures/piece/title_marks.png");
            }
            Graphics2D og = out.createGraphics();
            og.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            BufferedImage marked = new BufferedImage(w * s, h * s, BufferedImage.TYPE_INT_ARGB);
            for (int layer = 0; layer < (m == com.hexhaki.piece.legend.Titles.Metal.BRONZE ? 1 : 2); layer++) {
                marked = new BufferedImage(w * s, h * s, BufferedImage.TYPE_INT_ARGB);
                Graphics2D k = marked.createGraphics();
                k.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                int top = (int) Math.round((8 + com.hexhaki.piece.legend.TitleArt.MIDDLE - 8) * s);
                int a = (int) Math.round((x0 - com.hexhaki.piece.legend.TitleArt.GAP) * s);
                int b = (int) Math.round((x0 + letters + com.hexhaki.piece.legend.TitleArt.GAP) * s);
                int row = m.ordinal() * 64;
                k.drawImage(marks, a - 24 * s, top, a, top + 16 * s, layer * 96, row, layer * 96 + 96, row + 64, null);
                k.drawImage(marks, b, top, b + 24 * s, top + 16 * s, layer * 96 + 96, row, layer * 96, row + 64, null);
                k.dispose();
                int stone = com.hexhaki.piece.legend.TitleArt.stone(m, t);
                for (int py = 0; py < h * s; py++) {
                    for (int px = 0; px < w * s; px++) {
                        int c = marked.getRGB(px, py);
                        if (c >>> 24 > 0) {
                            int tint = layer == 1 ? stone : com.hexhaki.piece.legend.TitleArt.colour(m, (px + 0.5) / s - w / 2.0, (py - top) / (16.0 * s), wide, t);
                            int l = c & 255;
                            int al = layer == 1 ? (c >>> 24) * (stone >>> 24) / 255 : c >>> 24;
                            marked.setRGB(px, py, al << 24 | (tint >> 16 & 255) * l / 255 << 16 | (tint >> 8 & 255) * l / 255 << 8 | (tint & 255) * l / 255);
                        }
                    }
                }
                og.drawImage(marked, 0, 0, null);
            }
            BufferedImage face = new BufferedImage(w * s, h * s, BufferedImage.TYPE_INT_ARGB);
            BufferedImage rim = new BufferedImage(w * s, h * s, BufferedImage.TYPE_INT_ARGB);
            for (int py = 0; py < h * s; py++) {
                for (int px = 0; px < w * s; px++) {
                    int c = mask.getRGB(px, py) >>> 24;
                    if (c > 0) {
                        face.setRGB(px, py, c << 24 | com.hexhaki.piece.legend.TitleArt.colour(m, (px + 0.5) / s - w / 2.0, ((py + 0.5) / s - 8) / 7.0, wide, t));
                        rim.setRGB(px, py, c * (com.hexhaki.piece.legend.TitleArt.RIM >>> 24) / 255 << 24 | com.hexhaki.piece.legend.TitleArt.RIM & 0xFFFFFF);
                    }
                }
            }
            for (int[] o : new int[][] {{-1, 0}, {1, 0}, {0, -1}, {0, 1}}) {
                og.drawImage(rim, o[0] * s, o[1] * s, null);
            }
            og.drawImage(face, 0, 0, null);
            og.dispose();
            AffineTransform at = new AffineTransform();
            at.translate(cx - w / 2.0 * size, y - 8 * size);
            at.scale(size / s, size / s);
            this.g.drawImage(out, at, null);
        }

        /** The shades between the corners, as the game's own quads have them: cut into small flat ones that meet without a seam. */
        public void shade(float[] xs, float[] ys, int[] argb) {
            double most = 0.0;
            for (int k = 0; k < 4; k++) {
                most = Math.max(most, Math.hypot(xs[k] - xs[k + 1 & 3], ys[k] - ys[k + 1 & 3]));
            }
            int n = (int) Math.max(1, Math.min(10, Math.ceil(most * this.g.getTransform().getScaleX() / 5.0)));
            java.awt.RenderingHints was = this.g.getRenderingHints();
            this.g.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_OFF);
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    java.awt.geom.Path2D.Double path = new java.awt.geom.Path2D.Double();
                    for (int k = 0; k < 4; k++) {
                        double u = (i + (k == 1 || k == 2 ? 1 : 0)) / (double) n;
                        double v = (j + (k >= 2 ? 1 : 0)) / (double) n;
                        double x = (xs[0] * (1 - u) + xs[1] * u) * (1 - v) + (xs[3] * (1 - u) + xs[2] * u) * v;
                        double y = (ys[0] * (1 - u) + ys[1] * u) * (1 - v) + (ys[3] * (1 - u) + ys[2] * u) * v;
                        if (k == 0) {
                            path.moveTo(x, y);
                        } else {
                            path.lineTo(x, y);
                        }
                    }
                    path.closePath();
                    double u = (i + 0.5) / n;
                    double v = (j + 0.5) / n;
                    int c = 0;
                    for (int b = 0; b < 32; b += 8) {
                        double sum = ((argb[0] >>> b & 255) * (1 - u) + (argb[1] >>> b & 255) * u) * (1 - v) + ((argb[3] >>> b & 255) * (1 - u) + (argb[2] >>> b & 255) * u) * v;
                        c |= (int) Math.round(sum) << b;
                    }
                    this.g.setColor(colour(c));
                    this.g.fill(path);
                }
            }
            this.g.setRenderingHints(was);
        }

        public void push() {
            this.stack.push(this.g.getTransform());
        }

        public void translate(float x, float y) {
            this.g.translate(x, y);
        }

        public void scale(float factor) {
            this.g.scale(factor, factor);
        }

        public void pop() {
            this.g.setTransform(this.stack.pop());
        }

        public void rotate(float degrees) {
            this.g.rotate(Math.toRadians(degrees));
        }

        final java.util.Map<String, BufferedImage> sheets = new java.util.HashMap<>();

        public void tinted(String id, int u, int v, int uw, int vh, int texW, int texH, int argb) {
            int colon = id.indexOf(':');
            try {
                BufferedImage sheet = this.sheets.get(id);
                if (sheet == null) {
                    sheet = ImageIO.read(new File("src/main/resources/assets/" + id.substring(0, colon) + "/" + id.substring(colon + 1)));
                    this.sheets.put(id, sheet);
                }
                BufferedImage part = new BufferedImage(uw, vh, BufferedImage.TYPE_INT_ARGB);
                float r = (argb >> 16 & 255) / 255.0F;
                float gr = (argb >> 8 & 255) / 255.0F;
                float b = (argb & 255) / 255.0F;
                float a = (argb >>> 24 & 255) / 255.0F;
                for (int py = 0; py < vh; py++) {
                    for (int px = 0; px < uw; px++) {
                        int p = sheet.getRGB(u + px, v + py);
                        int pa = Math.round((p >>> 24) * a);
                        int pr = Math.round((p >> 16 & 255) * r);
                        int pg = Math.round((p >> 8 & 255) * gr);
                        int pb = Math.round((p & 255) * b);
                        part.setRGB(px, py, pa << 24 | pr << 16 | pg << 8 | pb);
                    }
                }
                java.awt.RenderingHints.Key key = java.awt.RenderingHints.KEY_INTERPOLATION;
                Object was = this.g.getRenderingHint(key);
                this.g.setRenderingHint(key, java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                this.g.drawImage(part, 0, 0, null);
                if (was != null) {
                    this.g.setRenderingHint(key, was);
                }
            } catch (Exception missing) {
                this.fill(0, 0, uw, vh, 0xFFFF00FF);
            }
        }

        /** 5.4.7: an item's icon: ours from its texture (the cooking's from build/cooking, tools/cooking_data.py), Minecraft's own (whose
         * textures are not here) as a coloured stand-in of its colour. */
        public void item(String id, int x, int y, int size) {
            BufferedImage icon = ICONS.computeIfAbsent(id, UiPreview::icon);
            java.awt.RenderingHints.Key key = java.awt.RenderingHints.KEY_INTERPOLATION;
            Object was = this.g.getRenderingHint(key);
            this.g.setRenderingHint(key, java.awt.RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            this.g.drawImage(icon, x, y, x + size, y + size, 0, 0, icon.getWidth(), icon.getHeight(), null);
            if (was != null) {
                this.g.setRenderingHint(key, was);
            }
        }

        public void texture(String id, int x, int y, int w, int h, int u, int v, int uw, int vh, int texW, int texH) {
            int colon = id.indexOf(':');
            File file = new File("src/main/resources/assets/" + id.substring(0, colon) + "/" + id.substring(colon + 1));
            try {
                BufferedImage sheet = ImageIO.read(file);
                float sx = sheet.getWidth() / (float) texW;
                float sy = sheet.getHeight() / (float) texH;
                this.g.drawImage(sheet, x, y, x + w, y + h, Math.round(u * sx), Math.round(v * sy), Math.round((u + uw) * sx),
                    Math.round((v + vh) * sy), null);
            } catch (Exception missing) {
                this.fill(x, y, x + w, y + h, 0xFFFF00FF);
            }
        }
    }

    /**
     * 3.9.9: the Hellish Teleport menu (ui/GateView): none bound; two bound (the mouse on OPEN), one in another world; renaming; the gates
     * closed for a while; at GUI scale 2 on 1080p (960 x 540) and on a small screen (427 x 240).
     */
    static void gates(String dir) throws Exception {
        int[][] sizes = {{480, 270}, {427, 240}};
        for (int z = 0; z < sizes.length; z++) {
            int w = sizes[z][0];
            int h = sizes[z][1];
            GateView.Layout l = GateView.Layout.of(w, h);
            GateView.Data none = new GateView.Data();
            none.here = "minecraft:overworld";
            GateView.Data some = new GateView.Data();
            some.here = "minecraft:overworld";
            some.set = new boolean[] {true, false, true};
            some.names = new String[] {"Mary Geoise", "", "The Pantheon of the Five Elders"};
            some.xs = new int[] {1204, 0, -38};
            some.ys = new int[] {71, 0, 112};
            some.zs = new int[] {-5530, 0, 288};
            some.worlds = new String[] {"minecraft:overworld", "", "minecraft:the_nether"};
            GateView.State plain = new GateView.State();
            GateView.State renaming = new GateView.State();
            renaming.renaming = 0;
            renaming.typed = "Holy Land";
            GateView.Data closed = new GateView.Data();
            closed.here = some.here;
            closed.set = some.set;
            closed.names = some.names;
            closed.xs = some.xs;
            closed.ys = some.ys;
            closed.zs = some.zs;
            closed.worlds = some.worlds;
            closed.cooldown = 860;
            String tag = z == 0 ? "" : "-small";
            com.hexhaki.piece.ui.VaultView.Door door = new com.hexhaki.piece.ui.VaultView.Door();
            door.look = tag.isEmpty() ? 0 : 2;
            door.bits = 1;
            door.asked = new com.hexhaki.piece.vault.Relic[] {com.hexhaki.piece.vault.Relic.SUN, com.hexhaki.piece.vault.Relic.TIDE, com.hexhaki.piece.vault.Relic.PHOENIX};
            door.homes = java.util.List.of(new com.hexhaki.piece.ui.VaultView.Home(1, com.hexhaki.piece.ruin.Find.SERPENT, 0, 0, 1L, "3,240 NE", true),
                new com.hexhaki.piece.ui.VaultView.Home(1, com.hexhaki.piece.ruin.Find.WRECK, 0, 0, 2L, "8,010 S", false));
            save(dir, "vault-door" + tag, w, h, c -> com.hexhaki.piece.ui.VaultView.door(c, w, h, door, com.hexhaki.piece.ruin.Find.VAULT_SUN, "go:0", 1.0));
            save(dir, "vault-words" + tag, w, h, c -> com.hexhaki.piece.ui.VaultView.words(c, w, h, 1, com.hexhaki.piece.vault.Trials.Kings.words(77L, 1), false));
            save(dir, "gates-none" + tag, w, h, c -> GateView.draw(c, l, none, plain, "bind:1", 3.0));
            save(dir, "gates-some" + tag, w, h, c -> GateView.draw(c, l, some, plain, "open:0", 5.2));
            save(dir, "gates-rename" + tag, w, h, c -> GateView.draw(c, l, some, renaming, "rename:0", 7.0));
            save(dir, "gates-closed" + tag, w, h, c -> GateView.draw(c, l, closed, plain, "clear:2", 9.1));
        }
    }

    /**
     * 4.1.9: the talk with a pirate, a marine and a civilian (ui/SeaTalkView, the words from npc/SeaTalk itself), over a stand-in of the
     * world (sky and grass), each with its own skin's face: the first page, the topics, an answer typed half out, sailing with you, a
     * friend's trust; at the game's GUI size for a 1080p screen (480 x 270) and a small window (427 x 240).
     */
    static void talk(String dir) throws Exception {
        String npc = "src/main/resources/assets/hexhaki/textures/piece/npc/";
        Object[][] shots = {
            {"talk-pirate", "pirate_6", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.ROWDY, Faction.PIRATE, 10,
                false, "open", 2},
            {"talk-marine", "marine_4", com.hexhaki.piece.npc.SeaTalk.Speaker.MARINE, com.hexhaki.piece.npc.SeaTalk.Temper.STERN, Faction.MARINE, 30,
                false, "open", 1},
            {"talk-civilian", "civilian_7", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.CHATTY,
                Faction.PIRATE, -8, false, "open", 0},
            {"talk-traveler", "civilian_18", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.SHREWD,
                Faction.PIRATE, 4, false, "open", 0},
            {"talk-topics", "civilian_0", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.GRUFF, Faction.MARINE,
                8, false, "topics", 0},
            {"talk-typing", "pirate_9", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.CUNNING, Faction.PIRATE,
                20, false, "typing", 0},
            {"talk-ally", "marine_10", com.hexhaki.piece.npc.SeaTalk.Speaker.MARINE, com.hexhaki.piece.npc.SeaTalk.Temper.EASY, Faction.MARINE, 55,
                true, "open", 1},
            // 4.2.0: courting a townswoman, a wife expecting, the player's child, its lessons
            {"talk-court", "civilian_5", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.KIND, Faction.PIRATE,
                48, false, "open", 0, true, new com.hexhaki.piece.npc.SeaTalk.Family(true, 0, false, false, -1.0, false, null)},
            {"talk-expecting", "civilian_5", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.KIND,
                Faction.PIRATE, 92, false, "open", 0, true, new com.hexhaki.piece.npc.SeaTalk.Family(true, 2, false, false, 0.55, false, null)},
            {"talk-child", "child_0", com.hexhaki.piece.npc.SeaTalk.Speaker.CHILD, com.hexhaki.piece.npc.SeaTalk.Temper.CHEERFUL, Faction.PIRATE,
                64, false, "open", 0, true, new com.hexhaki.piece.npc.SeaTalk.Family(false, 0, false, false, -1.0, false,
                    new com.hexhaki.piece.npc.SeaTalk.Kid(com.hexhaki.piece.family.ChildRules.Age.CHILD, new int[] {40, 0, 100, 20, 60, 0}, 0, "Dad",
                        "Mira", "Black Leg"))},
            {"talk-lessons", "child_8", com.hexhaki.piece.npc.SeaTalk.Speaker.CHILD, com.hexhaki.piece.npc.SeaTalk.Temper.CHEEKY, Faction.MARINE,
                70, false, "lessons", 0, false, new com.hexhaki.piece.npc.SeaTalk.Family(false, 0, false, false, -1.0, true,
                    new com.hexhaki.piece.npc.SeaTalk.Kid(com.hexhaki.piece.family.ChildRules.Age.CHILD, new int[] {40, 0, 100, 20, 60, 0}, 1, "Mom",
                        "Tomas", "Fishman Karate"))},
        };
        for (Object[] shot : shots) {
            FACE_SKIN = ImageIO.read(new File(npc + shot[1] + ".png"));
            com.hexhaki.piece.npc.SeaTalk.Speaker speaker = (com.hexhaki.piece.npc.SeaTalk.Speaker) shot[2];
            com.hexhaki.piece.npc.SeaTalk.Temper temper = (com.hexhaki.piece.npc.SeaTalk.Temper) shot[3];
            int regard = (Integer) shot[5];
            boolean ally = (Boolean) shot[6];
            int seed = ((String) shot[1]).hashCode();
            boolean female = shot.length > 9 && (Boolean) shot[9];
            com.hexhaki.piece.npc.SeaTalk.Family family = shot.length > 10 ? (com.hexhaki.piece.npc.SeaTalk.Family) shot[10]
                : com.hexhaki.piece.npc.SeaTalk.Family.NONE;
            com.hexhaki.piece.npc.SeaTalk.Context c = new com.hexhaki.piece.npc.SeaTalk.Context(speaker, temper, (Integer) shot[8], female,
                com.hexhaki.piece.npc.SeaNames.given(seed, female), seed, speaker == com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN
                ? com.hexhaki.piece.npc.CivilianRules.trade(Integer.parseInt(((String) shot[1]).substring(9))) : null, (Faction) shot[4], regard, ally, ally, false, false, 0, false, false, true,
                family);
            com.hexhaki.piece.npc.SeaTalk.Page page = shot[7].equals("topics") ? com.hexhaki.piece.npc.SeaTalk.topics(c)
                : shot[7].equals("lessons") ? com.hexhaki.piece.npc.SeaTalk.lessons(c) : com.hexhaki.piece.npc.SeaTalk.open(c);
            String line = shot[7].equals("typing") ? com.hexhaki.piece.npc.SeaTalk.answer(c, com.hexhaki.piece.npc.SeaTalk.Choice.topic(2)).line()
                : page.line();
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<com.hexhaki.piece.ui.SeaTalkView.Kind> kinds = new java.util.ArrayList<>();
            for (int i = 0; i < page.choices().size(); i++) {
                labels.add(page.label(i));
                kinds.add(com.hexhaki.piece.ui.SeaTalkView.kind(page.choices().get(i), shot[7].equals("lessons") ? 2 : 0));
            }
            com.hexhaki.piece.ui.SeaTalkView.Model model = new com.hexhaki.piece.ui.SeaTalkView.Model(c.given(),
                com.hexhaki.piece.npc.SeaTalk.title(c), temper.label, speaker.ordinal(), regard, ally, c.family().partner(), com.hexhaki.piece.npc.SeaTalk.tag(c), line,
                labels, kinds);
            com.hexhaki.piece.ui.SeaTalkView.Motion motion = shot[7].equals("typing")
                ? new com.hexhaki.piece.ui.SeaTalkView.Motion(5.0, 1.1, regard, 3, 0.5)
                : com.hexhaki.piece.ui.SeaTalkView.Motion.still(regard);
            for (int[] size : new int[][] {{480, 270}, {427, 240}}) {
                int w = size[0];
                int h = size[1];
                save(dir, shot[0] + (w == 480 ? "" : "-small"), w, h, cv -> {
                    cv.gradient(0, 0, w, h * 55 / 100, 0xFF7FB0E8, 0xFFB9D6F2);
                    cv.fill(0, h * 55 / 100, w, h, 0xFF5E8C3A);
                    cv.fill(w / 2 - 6, h * 30 / 100, w / 2 + 6, h * 55 / 100, 0xFF3A4A7A);
                    com.hexhaki.piece.ui.SeaTalkView.draw(cv, w, h, model, w * 0.5, h - 30, 4.0, motion);
                });
            }
        }
        standing(dir, npc);
        heart(dir, npc);
        scenes(dir, npc);
        FACE_SKIN = null;
    }

    /** Conversations that go somewhere (npc/Dialogue): what there is to ask, and what is said and answered, at three sizes of the screen. */
    static void scenes(String dir, String npc) throws Exception {
        Object[][] shots = {
            {"scene-asks", "civilian_26", null, 0, "asks"}, {"scene-folk", "civilian_26", "p.folk", 0, ""}, {"scene-typing", "civilian_26", "p.blood.first", 0, "typing"},
            {"scene-tender", "civilian_40", "p.grow.old", 0, ""}, {"scene-end", "civilian_40", "p.grow.old", 9, ""}, {"scene-child", "child_0", "k.blood", 0, ""},
            {"scene-pirate", "pirate_6", "r.bounty.proud", 0, ""}, {"scene-longest", "civilian_18", "", 0, ""},
        };
        for (Object[] shot : shots) {
            FACE_SKIN = ImageIO.read(new File(npc + shot[1] + ".png"));
            boolean child = ((String) shot[1]).startsWith("child");
            boolean partner = !child && !((String) shot[1]).startsWith("pirate");
            com.hexhaki.piece.npc.SeaTalk.Speaker speaker = child ? com.hexhaki.piece.npc.SeaTalk.Speaker.CHILD : partner ? com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN
                : com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE;
            com.hexhaki.piece.npc.SeaTalk.Temper temper = child ? com.hexhaki.piece.npc.SeaTalk.Temper.CHEEKY : partner ? com.hexhaki.piece.npc.SeaTalk.Temper.KIND
                : com.hexhaki.piece.npc.SeaTalk.Temper.ROWDY;
            com.hexhaki.piece.npc.SeaTalk.Context c = new com.hexhaki.piece.npc.SeaTalk.Context(speaker, temper, 1, true, "Mira", 26,
                partner ? com.hexhaki.piece.npc.SeaTalk.Trade.INNKEEPER : null, Faction.PIRATE, 78, false, false, true, true, 0, false, false, true,
                new com.hexhaki.piece.npc.SeaTalk.Family(partner, partner ? 2 : 0, false, false, -1.0, false, !child ? null
                    : new com.hexhaki.piece.npc.SeaTalk.Kid(com.hexhaki.piece.family.ChildRules.Age.CHILD, new int[] {40, 0, 100, 20, 60, 0}, 0, "Dad", "Mira", "Black Leg")));
            com.hexhaki.piece.npc.HeartTalk.Facts facts = new com.hexhaki.piece.npc.HeartTalk.Facts();
            for (String name : com.hexhaki.piece.npc.HeartTalk.NAMES) {
                facts.name(name, name.equals("bounty") ? "1,250,000,000" : name.equals("player") ? "Captain" : name);
            }
            com.hexhaki.piece.npc.Dialogue.Life life = new com.hexhaki.piece.npc.Dialogue.Life(facts);
            for (String count : com.hexhaki.piece.npc.Dialogue.COUNTS) {
                life.count(count, 27);
            }
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<com.hexhaki.piece.ui.SeaTalkView.Kind> kinds = new java.util.ArrayList<>();
            int[] stands = new int[0];
            String line;
            String subject = "";
            int mood = -1;
            java.util.List<com.hexhaki.piece.npc.SeaTalk.Choice> choices = new java.util.ArrayList<>();
            if (shot[4].equals("asks")) {
                java.util.List<String> asks = new java.util.ArrayList<>();
                for (com.hexhaki.piece.npc.Dialogue.Scene one : com.hexhaki.piece.npc.Dialogue.get().subjects(com.hexhaki.piece.npc.Dialogue.Who.PARTNER, temper, life,
                    java.util.List.of(), 3, 6)) {
                    asks.add(com.hexhaki.piece.npc.HeartTalk.fill(one.ask(), facts));
                }
                com.hexhaki.piece.npc.SeaTalk.Page page = com.hexhaki.piece.npc.SeaTalk.talk(c, asks);
                line = page.line();
                choices.addAll(page.choices());
                for (int i = 0; i < choices.size(); i++) {
                    labels.add(page.label(i));
                }
            } else {
                com.hexhaki.piece.npc.Dialogue.Scene scene = com.hexhaki.piece.npc.Dialogue.get().get((String) shot[2]);
                com.hexhaki.piece.npc.Dialogue.Node node = null;
                if (scene == null) { // the longest there is
                    int most = 0;
                    for (com.hexhaki.piece.npc.Dialogue.Scene one : com.hexhaki.piece.npc.Dialogue.get().all()) {
                        for (com.hexhaki.piece.npc.Dialogue.Node n : one.nodes()) {
                            int letters = n.text().length();
                            for (com.hexhaki.piece.npc.Dialogue.Answer a : n.answers()) {
                                letters += a.text().length();
                            }
                            if (letters > most) {
                                most = letters;
                                scene = one;
                                node = n;
                            }
                        }
                    }
                } else {
                    java.util.List<com.hexhaki.piece.npc.Dialogue.Node> nodes = scene.nodes();
                    node = nodes.get(Math.min(nodes.size() - 1, (Integer) shot[3] == 0 ? 0 : nodes.size() - 1));
                }
                line = com.hexhaki.piece.npc.HeartTalk.fill(node.text(), facts);
                subject = com.hexhaki.piece.npc.HeartTalk.fill(scene.subject(), facts);
                mood = node.mood().ordinal();
                stands = new int[node.answers().size()];
                for (int i = 0; i < stands.length; i++) {
                    choices.add(com.hexhaki.piece.npc.SeaTalk.Choice.values()[com.hexhaki.piece.npc.SeaTalk.Choice.ANSWER_1.ordinal() + i]);
                    labels.add(com.hexhaki.piece.npc.HeartTalk.fill(node.answers().get(i).text(), facts));
                    stands[i] = node.answers().get(i).word().ordinal();
                }
                if (stands.length == 0) {
                    choices.addAll(java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.HUG, com.hexhaki.piece.npc.SeaTalk.Choice.TALK, com.hexhaki.piece.npc.SeaTalk.Choice.BACK));
                    labels.addAll(java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.HUG.text(), "There's something else.", com.hexhaki.piece.npc.SeaTalk.Choice.BACK.text()));
                }
                choices.add(com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE);
                labels.add(com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE.text());
            }
            for (com.hexhaki.piece.npc.SeaTalk.Choice one : choices) {
                kinds.add(com.hexhaki.piece.ui.SeaTalkView.kind(one, 0));
            }
            com.hexhaki.piece.ui.SeaTalkView.Model model = new com.hexhaki.piece.ui.SeaTalkView.Model(c.given(), com.hexhaki.piece.npc.SeaTalk.title(c), temper.label,
                speaker.ordinal(), c.regard(), false, partner, com.hexhaki.piece.npc.SeaTalk.tag(c), line, subject, mood,
                com.hexhaki.piece.npc.Dialogue.Creed.of(temper, 26).most().ordinal(), labels, kinds, stands);
            com.hexhaki.piece.ui.SeaTalkView.Motion motion = shot[4].equals("typing") ? new com.hexhaki.piece.ui.SeaTalkView.Motion(5.0, 1.4, 78, 4, 0.5)
                : com.hexhaki.piece.ui.SeaTalkView.Motion.still(78);
            for (int[] size : new int[][] {{640, 360}, {480, 270}, {427, 240}}) {
                int w = size[0];
                int h = size[1];
                save(dir, shot[0] + (w == 640 ? "" : w == 480 ? "-mid" : "-small"), w, h, cv -> {
                    cv.gradient(0, 0, w, h * 55 / 100, 0xFF7FB0E8, 0xFFB9D6F2);
                    cv.fill(0, h * 55 / 100, w, h, 0xFF5E8C3A);
                    cv.fill(w * 28 / 100 - w / 40, h * 22 / 100, w * 28 / 100 + w / 40, h * 70 / 100, 0xFF3A4A7A);
                    File behind = new File(System.getProperty("behind", "none"), shot[0] + ".png"); // (a picture of whoever speaks, where one was made: PeopleShots talk:)
                    if (behind.isFile()) {
                        try {
                            ((ImageCanvas) cv).g.drawImage(ImageIO.read(behind), 0, 0, w, h, null);
                        } catch (java.io.IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                    }
                    com.hexhaki.piece.ui.SeaTalkView.draw(cv, w, h, model, w * 0.75, h * 0.5, 4.0, motion);
                });
            }
        }
    }

    /**
     * One conversation as it goes, a frame every two ticks (npc/Dialogue): {@code answers} the number picked each time, the last one what is left
     * standing; behind it BEHIND/f0000.png on, where there are any (tools/dev/people.sh talk: shots). Prints each beat's mood and its frames.
     */
    static void film(String dir, String npc, String look, String id, com.hexhaki.piece.npc.SeaTalk.Temper temper, int[] answers) throws Exception {
        FACE_SKIN = ImageIO.read(new File(npc + look + ".png"));
        com.hexhaki.piece.npc.SeaTalk.Context c = new com.hexhaki.piece.npc.SeaTalk.Context(com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, temper, 1, true, "Mira", 26,
            com.hexhaki.piece.npc.SeaTalk.Trade.INNKEEPER, Faction.PIRATE, 78, false, false, true, true, 0, false, false, true,
            new com.hexhaki.piece.npc.SeaTalk.Family(true, 2, false, false, -1.0, false, null));
        com.hexhaki.piece.npc.HeartTalk.Facts facts = new com.hexhaki.piece.npc.HeartTalk.Facts();
        for (String name : com.hexhaki.piece.npc.HeartTalk.NAMES) {
            facts.name(name, name.equals("player") ? "Captain" : name);
        }
        com.hexhaki.piece.npc.Dialogue.Scene scene = com.hexhaki.piece.npc.Dialogue.get().get(id);
        com.hexhaki.piece.npc.Dialogue.Node node = scene.first();
        int frame = 0;
        for (int beat = 0; beat <= answers.length; beat++) {
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<com.hexhaki.piece.npc.SeaTalk.Choice> choices = new java.util.ArrayList<>();
            int[] stands = new int[node.answers().size()];
            for (int i = 0; i < stands.length; i++) {
                choices.add(com.hexhaki.piece.npc.SeaTalk.Choice.values()[com.hexhaki.piece.npc.SeaTalk.Choice.ANSWER_1.ordinal() + i]);
                labels.add(com.hexhaki.piece.npc.HeartTalk.fill(node.answers().get(i).text(), facts));
                stands[i] = node.answers().get(i).word().ordinal();
            }
            if (stands.length == 0) {
                choices.addAll(java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.BED, com.hexhaki.piece.npc.SeaTalk.Choice.HUG, com.hexhaki.piece.npc.SeaTalk.Choice.TALK,
                    com.hexhaki.piece.npc.SeaTalk.Choice.BACK));
                labels.addAll(java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.BED.text(), com.hexhaki.piece.npc.SeaTalk.Choice.HUG.text(), "There's something else.", "Never mind."));
            }
            choices.add(com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE);
            labels.add(com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE.text());
            java.util.List<com.hexhaki.piece.ui.SeaTalkView.Kind> kinds = new java.util.ArrayList<>();
            choices.forEach(one -> kinds.add(com.hexhaki.piece.ui.SeaTalkView.kind(one, 0)));
            String line = com.hexhaki.piece.npc.HeartTalk.fill(node.text(), facts);
            com.hexhaki.piece.ui.SeaTalkView.Model model = new com.hexhaki.piece.ui.SeaTalkView.Model(c.given(), com.hexhaki.piece.npc.SeaTalk.title(c), temper.label,
                0, c.regard(), false, true, com.hexhaki.piece.npc.SeaTalk.tag(c), line, scene.subject(), node.mood().ordinal(), -1, labels, kinds, stands);
            int frames = 34 + line.length() / 3;
            System.out.println("beat " + beat + " " + node.mood() + " frames " + frame + " to " + (frame + frames));
            int[] picked = {-1, -1};
            for (int k = 0; k < frames; k++, frame++) {
                File behind = new File(System.getProperty("behind", "none"), String.format("f%04d.png", frame));
                double typed = k / 10.0;
                boolean picks = beat < answers.length && k > frames - 10;
                int pick = beat < answers.length ? answers[beat] : -1;
                save(dir, String.format("f%04d", frame), 640, 360, cv -> {
                    cv.fill(0, 0, 640, 360, 0xFF5E8C3A);
                    if (behind.isFile()) {
                        try {
                            ((ImageCanvas) cv).g.drawImage(ImageIO.read(behind), 0, 0, 640, 360, null);
                        } catch (java.io.IOException e) {
                            throw new java.io.UncheckedIOException(e);
                        }
                    }
                    java.util.Map<String, int[]> hits = com.hexhaki.piece.ui.SeaTalkView.draw(cv, 640, 360, model, picks ? picked[0] : -1, picks ? picked[1] : -1, 4.0,
                        new com.hexhaki.piece.ui.SeaTalkView.Motion(10.0, typed, 78, 0, 10.0));
                    int[] box = hits.get("choice:" + pick);
                    if (box != null) {
                        picked[0] = (box[0] + box[2]) / 2;
                        picked[1] = (box[1] + box[3]) / 2;
                    }
                });
            }
            if (beat < answers.length) {
                node = node.answers().get(answers[beat]).said(0);
            }
        }
    }

    /** Heart to heart (npc/HeartTalk): what there is to talk about, the longest conversation there is with its answers, and what follows one. */
    static void heart(String dir, String npc) throws Exception {
        FACE_SKIN = ImageIO.read(new File(npc + "civilian_26.png"));
        com.hexhaki.piece.npc.SeaTalk.Context c = new com.hexhaki.piece.npc.SeaTalk.Context(com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN,
            com.hexhaki.piece.npc.SeaTalk.Temper.KIND, 0, true, "Mira", 26, com.hexhaki.piece.npc.SeaTalk.Trade.TOWNSFOLK, Faction.PIRATE, 78, false, false, true, true,
            0, false, false, true, new com.hexhaki.piece.npc.SeaTalk.Family(true, 2, false, false, -1.0, false, null));
        com.hexhaki.piece.npc.HeartTalk.Facts facts = new com.hexhaki.piece.npc.HeartTalk.Facts();
        for (String name : com.hexhaki.piece.npc.HeartTalk.NAMES) {
            facts.name(name, name.equals("bounty") ? "1,250,000,000" : name.equals("player") ? "Captain" : name);
        }
        com.hexhaki.piece.npc.HeartTalk.Talk longest = null;
        int letters = 0;
        for (com.hexhaki.piece.npc.HeartTalk.Talk one : com.hexhaki.piece.npc.HeartTalk.get().all()) {
            int n = one.opens().length() + Math.max(one.says()[0].length(), Math.max(one.says()[1].length(), one.says()[2].length())) * 4;
            if (n > letters) {
                letters = n;
                longest = one;
            }
        }
        java.util.List<com.hexhaki.piece.npc.SeaTalk.Choice> says = java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.SAY_1,
            com.hexhaki.piece.npc.SeaTalk.Choice.SAY_2, com.hexhaki.piece.npc.SeaTalk.Choice.SAY_3, com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE);
        java.util.List<String> words = new java.util.ArrayList<>();
        String answer = "";
        for (int i = 0; i < 3; i++) {
            words.add(com.hexhaki.piece.npc.HeartTalk.fill(longest.says()[i], facts));
        }
        words.add("");
        for (com.hexhaki.piece.npc.HeartTalk.Talk one : com.hexhaki.piece.npc.HeartTalk.get().all()) {
            for (String a : one.answers()) {
                answer = a.length() > answer.length() ? a : answer;
            }
        }
        java.util.List<com.hexhaki.piece.npc.SeaTalk.Choice> about = new java.util.ArrayList<>(java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.HEARTS));
        about.add(com.hexhaki.piece.npc.SeaTalk.Choice.BACK);
        about.add(com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE);
        com.hexhaki.piece.npc.SeaTalk.Page told = com.hexhaki.piece.npc.SeaTalk.told(c);
        Object[][] pages = {
            {"heart-topics", new com.hexhaki.piece.npc.SeaTalk.Page(com.hexhaki.piece.npc.SeaTalk.heart(c, false), about, java.util.List.of())},
            {"heart-says", new com.hexhaki.piece.npc.SeaTalk.Page(com.hexhaki.piece.npc.HeartTalk.fill(longest.opens(), facts), says, words)},
            {"heart-told", new com.hexhaki.piece.npc.SeaTalk.Page(com.hexhaki.piece.npc.HeartTalk.fill(answer, facts), told.choices(), told.labels())},
            {"heart-romance", com.hexhaki.piece.npc.SeaTalk.romance(c)},
            {"heart-us", com.hexhaki.piece.npc.SeaTalk.aboutUs(c)},
            {"heart-quiz", new com.hexhaki.piece.npc.SeaTalk.Page("Wrong! It's {t}. I'm a little bit hurt. Next. What do I dream of doing?".replace("{t}", "lilies of the valley"),
                java.util.List.of(com.hexhaki.piece.npc.SeaTalk.Choice.SAY_1, com.hexhaki.piece.npc.SeaTalk.Choice.SAY_2, com.hexhaki.piece.npc.SeaTalk.Choice.SAY_3,
                    com.hexhaki.piece.npc.SeaTalk.Choice.LEAVE), java.util.List.of("Finding a treasure of my own", "Sailing round the whole world", "Dancing in a palace once", ""))},
        };
        for (Object[] one : pages) {
            com.hexhaki.piece.npc.SeaTalk.Page page = (com.hexhaki.piece.npc.SeaTalk.Page) one[1];
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<com.hexhaki.piece.ui.SeaTalkView.Kind> kinds = new java.util.ArrayList<>();
            for (int i = 0; i < page.choices().size(); i++) {
                labels.add(page.label(i));
                kinds.add(com.hexhaki.piece.ui.SeaTalkView.kind(page.choices().get(i), 0));
            }
            com.hexhaki.piece.ui.SeaTalkView.Model model = new com.hexhaki.piece.ui.SeaTalkView.Model(c.given(), com.hexhaki.piece.npc.SeaTalk.title(c),
                c.temper().label, c.speaker().ordinal(), c.regard(), false, c.family().partner(), com.hexhaki.piece.npc.SeaTalk.tag(c), page.line(), labels, kinds);
            for (int[] size : new int[][] {{480, 270}, {427, 240}}) {
                int w = size[0];
                int h = size[1];
                save(dir, one[0] + (w == 480 ? "" : "-small"), w, h, cv -> {
                    cv.gradient(0, 0, w, h * 55 / 100, 0xFF7FB0E8, 0xFFB9D6F2);
                    cv.fill(0, h * 55 / 100, w, h, 0xFF5E8C3A);
                    com.hexhaki.piece.ui.SeaTalkView.draw(cv, w, h, model, w * 0.3, h - 60, 4.0, com.hexhaki.piece.ui.SeaTalkView.Motion.still(c.regard()));
                });
            }
        }
    }

    /**
     * 4.2.7: the talk by where the player stands (npc/SeaLines): a pirate before an Admiral (its terror, its page), the longest answers
     * (who it is and what it makes of a Yonko; a topic's answer and its word on the Fleet Admiral) to see they fit.
     */
    static void standing(String dir, String npc) throws Exception {
        try (java.io.InputStream in = new java.io.FileInputStream("src/main/resources/assets/hexhaki/talk/standing.txt")) {
            com.hexhaki.piece.npc.SeaLines.use(com.hexhaki.piece.npc.SeaLines.read(in));
        }
        Object[][] shots = {
            {"talk-terrified", "pirate_6", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.ROWDY,
                new com.hexhaki.piece.Standing(Faction.MARINE, 4000), "open", -1},
            {"talk-terrified-news", "pirate_9", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.CUNNING,
                new com.hexhaki.piece.Standing(Faction.MARINE, 7000), "news", -1},
            {"talk-yonko-who", "pirate_6", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.LOYAL,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 3_200_000_000L), "who", -1},
            {"talk-king-greet", "civilian_7", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.CHATTY,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 5_564_800_000L), "open", -1},
            {"talk-admiral-topic", "civilian_0", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.KIND,
                new com.hexhaki.piece.Standing(Faction.MARINE, 7000), "topic", 4},
            {"talk-marine-admiral", "marine_4", com.hexhaki.piece.npc.SeaTalk.Speaker.MARINE, com.hexhaki.piece.npc.SeaTalk.Temper.EASY,
                new com.hexhaki.piece.Standing(Faction.MARINE, 4500), "open", -1},
            // 4.3.3: the page of other things (more interactions), its longest answer, the first page at its fullest
            {"talk-social", "civilian_0", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.CHATTY,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 3_000_000_000L), "social", -1},
            {"talk-social-pirate", "pirate_6", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.ROWDY,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 120_000_000L), "social", -1},
            {"talk-full", "civilian_5", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.KIND,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 0), "open", -1},
            // 7.1.8: another player's spouse: a friend, nothing romantic to press, and the tag says why
            {"talk-taken", "civilian_5", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.KIND,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 0), "open", -1},
            // 4.2.8: a sea king about
            {"talk-seaking", "civilian_7", com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN, com.hexhaki.piece.npc.SeaTalk.Temper.CHATTY,
                com.hexhaki.piece.Standing.NONE, "seaking", -1},
            {"talk-seaking-pirate", "pirate_9", com.hexhaki.piece.npc.SeaTalk.Speaker.PIRATE, com.hexhaki.piece.npc.SeaTalk.Temper.LOYAL,
                new com.hexhaki.piece.Standing(Faction.PIRATE, 40_000_000L), "seaking", -1},
        };
        for (Object[] shot : shots) {
            FACE_SKIN = ImageIO.read(new File(npc + shot[1] + ".png"));
            com.hexhaki.piece.npc.SeaTalk.Speaker speaker = (com.hexhaki.piece.npc.SeaTalk.Speaker) shot[2];
            com.hexhaki.piece.npc.SeaTalk.Temper temper = (com.hexhaki.piece.npc.SeaTalk.Temper) shot[3];
            com.hexhaki.piece.Standing st = (com.hexhaki.piece.Standing) shot[4];
            String what = (String) shot[5];
            int seed = ((String) shot[1]).hashCode();
            boolean taken = shot[0].equals("talk-taken");
            boolean full = taken || shot[0].equals("talk-full"); // 4.3.3: the first page with every answer it can offer (courting too)
            // the longest it may say: over seeds, the longest line of the kind asked
            com.hexhaki.piece.npc.SeaTalk.Context best = null;
            String line = "";
            for (int s = 0; s < 400; s++) {
                com.hexhaki.piece.npc.SeaTalk.Context c = new com.hexhaki.piece.npc.SeaTalk.Context(speaker, temper, 1, false,
                    com.hexhaki.piece.npc.SeaNames.given(seed + s, false), seed + s, speaker == com.hexhaki.piece.npc.SeaTalk.Speaker.CIVILIAN
                    ? com.hexhaki.piece.npc.SeaTalk.Trade.of(s) : null, st.side(), full ? 50 : 0, false, false, false, false, 0, false, false, true,
                    full ? new com.hexhaki.piece.npc.SeaTalk.Family(true, 0, taken, false, -1.0, false, null) : com.hexhaki.piece.npc.SeaTalk.Family.NONE,
                    st);
                String said = switch (what) {
                    case "who" -> com.hexhaki.piece.npc.SeaTalk.answer(c, com.hexhaki.piece.npc.SeaTalk.Choice.WHO).line();
                    case "news" -> com.hexhaki.piece.npc.SeaTalk.answer(c, com.hexhaki.piece.npc.SeaTalk.Choice.NEWS).line();
                    case "topic" -> com.hexhaki.piece.npc.SeaTalk.answer(c, com.hexhaki.piece.npc.SeaTalk.Choice.topic((Integer) shot[6])).line();
                    case "seaking" -> com.hexhaki.piece.npc.SeaTalk.seaKing(c);
                    case "social" -> {
                        String longest = "";
                        for (com.hexhaki.piece.npc.SeaTalk.Choice ch : com.hexhaki.piece.npc.SeaTalk.Choice.SOCIAL) {
                            String l = com.hexhaki.piece.npc.SeaTalk.answer(c, ch).line();
                            longest = l.length() > longest.length() ? l : longest;
                        }
                        yield longest;
                    }
                    default -> com.hexhaki.piece.npc.SeaTalk.open(c).line();
                };
                if (said.length() > line.length()) {
                    line = said;
                    best = c;
                }
            }
            com.hexhaki.piece.npc.SeaTalk.Context c = best;
            com.hexhaki.piece.npc.SeaTalk.Page page = what.equals("social") ? com.hexhaki.piece.npc.SeaTalk.social(c)
                : com.hexhaki.piece.npc.SeaTalk.open(c);
            java.util.List<String> labels = new java.util.ArrayList<>();
            java.util.List<com.hexhaki.piece.ui.SeaTalkView.Kind> kinds = new java.util.ArrayList<>();
            for (int i = 0; i < page.choices().size(); i++) {
                labels.add(page.label(i));
                kinds.add(com.hexhaki.piece.ui.SeaTalkView.kind(page.choices().get(i), 0));
            }
            com.hexhaki.piece.ui.SeaTalkView.Model model = new com.hexhaki.piece.ui.SeaTalkView.Model(c.given(),
                com.hexhaki.piece.npc.SeaTalk.title(c), temper.label, speaker.ordinal(), c.regard(), false, false, com.hexhaki.piece.npc.SeaTalk.tag(c),
                line, labels, kinds);
            com.hexhaki.piece.ui.SeaTalkView.Motion motion = com.hexhaki.piece.ui.SeaTalkView.Motion.still(c.regard());
            for (int[] size : new int[][] {{480, 270}, {427, 240}}) {
                int w = size[0];
                int h = size[1];
                save(dir, shot[0] + (w == 480 ? "" : "-small"), w, h, cv -> {
                    cv.gradient(0, 0, w, h * 55 / 100, 0xFF7FB0E8, 0xFFB9D6F2);
                    cv.fill(0, h * 55 / 100, w, h, 0xFF5E8C3A);
                    cv.fill(w / 2 - 6, h * 30 / 100, w / 2 + 6, h * 55 / 100, 0xFF3A4A7A);
                    com.hexhaki.piece.ui.SeaTalkView.draw(cv, w, h, model, w * 0.5, h - 30, 4.0, motion);
                });
            }
        }
    }

    /**
     * The heat (ui/WantedView) over a stand-in of the game: a little, half, all of it, a crime just now, a warship sighted, her Marines ashore,
     * and away as the island forgets. {@code wanted-play/}: frames of a minute of it, for a clip.
     */
    static void wanted(String dir) throws Exception {
        Object[][] shots = {{"wanted-10", 10, 0, 0.0, 0, -1.0, 0.0}, {"wanted-45", 45, 0, 0.0, 1, -1.0, 0.2}, {"wanted-100", 100, 0, 0.0, 14, 2.0, 0.0}, {"wanted-80", 80, 0, 0.0, 5, 2.0, 0.3},
            {"wanted-crime", 62, 0, 0.0, 0, 0.3, 0.1}, {"wanted-away", 0, 80, 0.35, 0, -1.0, 0.3}};
        for (Object[] shot : shots) {
            for (int[] size : new int[][] {{480, 270}, {427, 240}}) {
                int w = size[0];
                int h = size[1];
                save(dir, shot[0] + (w == 480 ? "" : "-small"), w, h, cv -> {
                    behind(cv, w, h);
                    com.hexhaki.piece.ui.WantedView.draw(cv, w, (Integer) shot[1], (Integer) shot[1], (Integer) shot[2], (Double) shot[3], (Integer) shot[4],
                        (Double) shot[5], (Double) shot[6]);
                });
            }
        }
        new java.io.File(dir, "wanted-play").mkdirs();
        double shown = 0.0;
        int[][] at = {{0, 0}, {20, 8}, {60, 28}, {100, 60}, {160, 92}, {320, 0}}; // tick, heat
        for (int t = 0; t < 400; t += 2) {
            int heat = 0;
            double rose = -1.0;
            for (int[] a : at) {
                if (t >= a[0]) {
                    heat = a[1];
                    rose = (t - a[0]) / 20.0;
                }
            }
            boolean away = t >= 320;
            shown += (heat - shown) * 0.45;
            double show = shown;
            int hot = heat;
            double since = rose;
            double time = t / 20.0;
            int ship = away ? 0 : t >= 260 ? 2 : t >= 190 ? 1 : 0;
            save(dir, String.format("wanted-play/%04d", t), 160, 60, 4, cv -> {
                behind(cv, 160, 60);
                com.hexhaki.piece.ui.WantedView.draw(cv, 160, show, hot, away ? 92 : 0, away ? (time - 16.0) / 4.0 : 0.0, ship, hot > 0 ? since : -1.0, time);
            });
        }
    }

    private static void behind(UiCanvas cv, int w, int h) {
        cv.gradient(0, 0, w, h * 55 / 100, 0xFF7FB0E8, 0xFFB9D6F2);
        cv.fill(0, h * 55 / 100, w, h, 0xFF5E8C3A);
    }

    static void save(String dir, String name, int w, int h, java.util.function.Consumer<UiCanvas> draw) throws Exception {
        save(dir, name, w, h, 2, draw);
    }

    static final java.util.Map<String, BufferedImage> ICONS = new java.util.HashMap<>();
    /** Minecraft's own items' colours (their textures are not in the repository): a stand-in blob of each. */
    static final java.util.Map<String, Integer> VANILLA = java.util.Map.ofEntries(
        java.util.Map.entry("wheat_seeds", 0xFF9FC46A), java.util.Map.entry("dried_kelp", 0xFF2F4A2A), java.util.Map.entry("kelp", 0xFF4F9A3A),
        java.util.Map.entry("seagrass", 0xFF5FAE45), java.util.Map.entry("apple", 0xFFD8312C), java.util.Map.entry("melon_slice", 0xFFE0503C),
        java.util.Map.entry("glow_berries", 0xFFF2A23A), java.util.Map.entry("beetroot", 0xFF8E1E2E),
        java.util.Map.entry("brown_mushroom", 0xFF9A6E4A), java.util.Map.entry("red_mushroom", 0xFFC8302A),
        java.util.Map.entry("honey_bottle", 0xFFE9A22A), java.util.Map.entry("milk_bucket", 0xFFE8E8E8), java.util.Map.entry("wheat", 0xFFD9B44A),
        java.util.Map.entry("sea_pickle", 0xFF9AB43A), java.util.Map.entry("sweet_berries", 0xFFB8243A), java.util.Map.entry("sugar", 0xFFF4F4F4),
        java.util.Map.entry("pumpkin_seeds", 0xFFE8DCA8), java.util.Map.entry("cocoa_beans", 0xFF6E4024),
        java.util.Map.entry("iron_nugget", 0xFFC8C8C8), java.util.Map.entry("glass_bottle", 0xFFBFE0F0), java.util.Map.entry("sunflower", 0xFFF2CE2A),
        java.util.Map.entry("stick", 0xFF8A6438), java.util.Map.entry("bowl", 0xFF7A5232), java.util.Map.entry("egg", 0xFFF0E2C0),
        java.util.Map.entry("carrot", 0xFFF08A24), java.util.Map.entry("potato", 0xFFD8B064), java.util.Map.entry("baked_potato", 0xFFC88A3A),
        java.util.Map.entry("book", 0xFF8A4A2A), java.util.Map.entry("fishing_rod", 0xFF8A6438), java.util.Map.entry("oak_leaves", 0xFF4A8A2A),
        java.util.Map.entry("emerald", 0xFF3AD06A), java.util.Map.entry("cod", 0xFFC8A878), java.util.Map.entry("salmon", 0xFFC85A4A),
        java.util.Map.entry("cooked_cod", 0xFFD8B888), java.util.Map.entry("cooked_salmon", 0xFFD8846A),
        java.util.Map.entry("beetroot_seeds", 0xFFC8B87A), java.util.Map.entry("melon_seeds", 0xFF3A2A1A),
        java.util.Map.entry("book_and_quill", 0xFF8A4A2A), java.util.Map.entry("string", 0xFFEDEDED),
        java.util.Map.entry("leather", 0xFF8A4E2A), java.util.Map.entry("flint", 0xFF4A4A4A), java.util.Map.entry("gold_nugget", 0xFFF2CE2A),
        java.util.Map.entry("blue_dye", 0xFF2F45B8), java.util.Map.entry("red_dye", 0xFFB02E26), java.util.Map.entry("bread", 0xFFC8963A));

    static BufferedImage egg(int shell, int spots) {
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int dark = 0xFF000000 | ((shell >> 1) & 0x7F7F7F);
        for (int py = 1; py < 15; py++) {
            for (int px = 2; px < 14; px++) {
                double dx = (px - 7.5) / 5.5;
                double dy = (py - 8.5) / 6.5 * (py < 8 ? 1.15 : 1.0);
                double d = dx * dx + dy * dy;
                if (d < 1.0) {
                    boolean spot = (px * 7 + py * 13) % 11 < 3;
                    img.setRGB(px, py, d > 0.72 ? dark : spot ? 0xFF000000 | spots : shell);
                }
            }
        }
        return img;
    }

    static BufferedImage icon(String id) {
        int colon = id.indexOf(':');
        String ns = id.substring(0, colon);
        String path = id.substring(colon + 1);
        try {
            if (ns.equals("hexhaki")) {
                for (String f : new String[] {"build/sea_living/assets/hexhaki/textures/item/sea_living/" + path + ".png",
                    "build/sea_living/assets/hexhaki/textures/item/" + path + ".png",
                    "src/main/resources/assets/hexhaki/textures/item/" + path + ".png"}) {
                    if (new File(f).isFile()) {
                        return ImageIO.read(new File(f));
                    }
                }
            }
            if (ns.equals("hexhaki")) {
                // a Sea Living icon the build packs with the Grand Fleet's clothing: from HexB1tDev's pack itself
                try (java.util.zip.ZipFile pack = new java.util.zip.ZipFile("input/sea_living/Sea-Living.zip")) {
                    java.util.zip.ZipEntry e = pack.getEntry("Sea-Living/resources/assets/hexhaki/textures/item/sea_living/" + path + ".png");
                    if (e != null) {
                        return ImageIO.read(pack.getInputStream(e));
                    }
                }
            }
            if (ns.equals("hexhaki")) {
                // 6.6.3: an item the build generates (furniture, figureheads, kits): its model's texture, from the built jar on the class path
                try (java.io.InputStream model = UiPreview.class.getResourceAsStream("/assets/hexhaki/models/item/" + path + ".json")) {
                    if (model != null) {
                        String json = new String(model.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
                        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"layer0\"\\s*:\\s*\"hexhaki:([^\"]+)\"").matcher(json);
                        if (m.find()) {
                            try (java.io.InputStream tex = UiPreview.class.getResourceAsStream("/assets/hexhaki/textures/" + m.group(1) + ".png")) {
                                if (tex != null) {
                                    return ImageIO.read(tex);
                                }
                            }
                        }
                    }
                }
            }
            if (ns.equals("minecraft") && System.getProperty("mcassets") != null) {
                // a vanilla item's own texture where a copy is at hand (-Dmcassets=dir: a preview's aid, never shipped)
                File f = new File(System.getProperty("mcassets"), path + ".png");
                f = f.isFile() ? f : new File(System.getProperty("mcassets"), "../block/" + path + ".png");
                if (f.isFile()) {
                    BufferedImage img = ImageIO.read(f);
                    return img.getHeight() > img.getWidth() ? img.getSubimage(0, 0, img.getWidth(), img.getWidth()) : img;
                }
            }
            if (path.endsWith("_spawn_egg")) {
                // Forge's spawn egg, tinted by the species' two colours
                for (com.hexhaki.piece.wild.WildKind kind : com.hexhaki.piece.wild.WildKind.values()) {
                    if ((kind.id + "_spawn_egg").equals(path)) {
                        return egg(0xFF000000 | kind.shell(), 0xFF000000 | kind.spots());
                    }
                }
            }
        } catch (Exception missing) {
            // a stand-in
        }
        int colour = VANILLA.getOrDefault(path, 0xFFFF00FF);
        BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        int dark = 0xFF000000 | ((colour >> 1) & 0x7F7F7F);
        for (int py = 0; py < 16; py++) {
            for (int px = 0; px < 16; px++) {
                double d = Math.hypot(px - 7.5, py - 7.5);
                if (d < 6.0) {
                    img.setRGB(px, py, d > 5.0 ? dark : colour);
                }
            }
        }
        return img;
    }

    /** {@code up}: the image's pixels made {@code up} x {@code up} blocks (1 when the drawing scales itself). */
    static void save(String dir, String name, int w, int h, int up, java.util.function.Consumer<UiCanvas> draw) throws Exception {
        // drawn at its full size, as the game's own GUI scale does: a quarter of a pixel shows
        BufferedImage big = new BufferedImage(w * up, h * up, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = big.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
        g.scale(up, up);
        draw.accept(new ImageCanvas(g));
        g.dispose();
        ImageIO.write(big, "png", new File(dir, name + ".png"));
    }

    /** 3.3.4: a kit's panel rows as client/AbilityHud.kit makes them in game: "[Z]" -> "Z", "[RMB]" -> "RMB", a passive "-". */
    static java.util.List<com.hexhaki.piece.ui.AbilityPanel.Move> kitRows(java.util.List<com.hexhaki.fruit.FruitMove> moves, String cooling) {
        java.util.List<com.hexhaki.piece.ui.AbilityPanel.Move> out = new java.util.ArrayList<>();
        for (com.hexhaki.fruit.FruitMove move : moves) {
            String key = "passive".equals(move.key()) ? "-" : move.key().replace("[", "").replace("]", "");
            key = key.indexOf(' ') > 0 ? key.substring(0, key.indexOf(' ')) : key;
            boolean cool = cooling.equals(move.cooldown());
            out.add(new com.hexhaki.piece.ui.AbilityPanel.Move(key, move.name(), "", cool ? 90 : 0, cool ? 240 : 0));
        }
        return out;
    }

    /**
     * 4.2.0: a family's moments on the screen (ui/FamilyScene) over a stand-in of the world: the night together and a birth, as they
     * fade in, hold their words, and fade back, at the game's GUI size for a 1080p screen.
     */
    static void family(String dir) throws Exception {
        int w = 480;
        int h = 270;
        double[] at = {0.7, 2.4, 4.0, 6.4};
        String[][] scenes = {{"Later that night...", "You stay with Mira until morning."},
            {"Some time later...", "Mira gave birth to a girl. Her name is Lia."}};
        for (int kind = 0; kind < 2; kind++) {
            for (double seconds : at) {
                final int k = kind;
                save(dir, (kind == 0 ? "night-" : "birth-") + (int) (seconds * 10), w, h, cv -> {
                    cv.gradient(0, 0, w, h * 55 / 100, 0xFF7FB0E8, 0xFFB9D6F2);
                    cv.fill(0, h * 55 / 100, w, h, 0xFF5E8C3A);
                    com.hexhaki.piece.ui.FamilyScene.draw(cv, w, h, k, scenes[k][0], scenes[k][1], seconds);
                });
            }
        }
    }

    /** The decorations' few words over the sea, on the smallest screen and a usual one, the spyglass and the mirror (ui/DecorView). */
    static void decor(String dir) throws Exception {
        save(dir, "decor_prompt", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.prompt(c, 213, 120, "RMB", com.hexhaki.piece.fleet.Decor.TEA.verb, 1.0);
        });
        save(dir, "decor_place", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.placing(c, 213, 120, "RMB", "Set the " + com.hexhaki.piece.fleet.Dockyard.name("grove_orange_tree"), true, "Shift + wheel turns it", 1.0);
        });
        save(dir, "decor_place_no", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.placing(c, 213, 120, "RMB", "Taken: a Captain's Globe stands there", false, "Shift + wheel turns it", 1.0);
        });
        save(dir, "decor_tree", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.prompt(c, 213, 120, "RMB", com.hexhaki.piece.fleet.Orchard.verb("grove_cherry_tree", com.hexhaki.piece.fleet.Orchard.plant(0L), 200000L), 1.0);
        });
        save(dir, "decor_tree_waits", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.prompt(c, 213, 120, "", com.hexhaki.piece.fleet.Orchard.waits(com.hexhaki.piece.fleet.Orchard.plant(0L), 9000L), 1.0);
        });
        save(dir, "decor_words", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.words(c, 213, 120, "Heading NW · your bed is 1,240 blocks SSE", 1.0);
        });
        save(dir, "decor_tale", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.words(c, 213, 120, "Day 388. A man may steal gold, a ship or a crown. Steal his dinner and he'll follow you to the end of the world.", 1.0);
        });
        save(dir, "decor_spyglass", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.spyglass(c, 427, 240, 240, "Vermilion Wyrm", "312 blocks");
        });
        save(dir, "decor_mirror", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.mirror(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.shine(c, 427, 240);
        });
    }

    /** Two at a decoration (ui/DuoHudView): over tea with a wish, on the smallest screen before the mirror, on a rug with a full heart; the prompt that asks for it. */
    static void duo(String dir) throws Exception {
        Object[][] shots = {{"duo_tea", 427, 240, com.hexhaki.piece.duo.Duo.TEA, 1, 0}, {"duo_mirror", 320, 240, com.hexhaki.piece.duo.Duo.MIRROR, -1, 4},
            {"duo_rug", 640, 360, com.hexhaki.piece.duo.Duo.RUG, 5, 1}, {"duo_flower", 427, 240, com.hexhaki.piece.duo.Duo.FLOWER, -1, 2},
            {"duo_towel", 427, 240, com.hexhaki.piece.duo.Duo.TOWEL, 4, -1}, {"duo_bread", 427, 240, com.hexhaki.piece.duo.Duo.BREAD, 0, -1},
            {"duo_spyglass", 427, 240, com.hexhaki.piece.duo.Duo.SPYGLASS, 2, -1}};
        for (Object[] a : shots) {
            save(dir, (String) a[0], (int) a[1], (int) a[2], c -> {
                world(c, (int) a[1], (int) a[2]);
                com.hexhaki.piece.ui.DuoHudView.State s = new com.hexhaki.piece.ui.DuoHudView.State();
                s.name = "Nadia";
                s.scene = (com.hexhaki.piece.duo.Duo) a[3];
                s.move = (int) a[4] < 0 ? com.hexhaki.piece.duo.DuoMove.NONE : s.scene.move((int) a[4]);
                s.holding = true;
                s.wish = (int) a[5] < 0 ? com.hexhaki.piece.duo.DuoMove.NONE : s.scene.move((int) a[5]);
                s.wishLeft = 0.7;
                s.warmth = s.scene == com.hexhaki.piece.duo.Duo.RUG ? 1.0 : 0.46;
                s.said = "You make it better than anyone. Don't tell the cook.";
                s.saidFor = 20.0;
                s.time = 100.0;
                if (s.scene == com.hexhaki.piece.duo.Duo.TOWEL) {
                    s.pop = "Just what they wanted!";
                    s.popFor = 8.0;
                    s.leaving = 0.6;
                }
                com.hexhaki.piece.ui.DuoHudView.draw(c, (int) a[1], (int) a[2], s);
            });
        }
        save(dir, "duo_prompt", 427, 240, c -> {
            world(c, 427, 240);
            com.hexhaki.piece.ui.DecorView.prompt(c, 213, 120, "RMB", com.hexhaki.piece.fleet.Decor.TEA.verb, 1.0);
            com.hexhaki.piece.ui.DecorView.together(c, 213, 120, "RMB", "Tea with Nadia", 1.0, 0.5, true);
        });
    }

    /** 4.5.2: the wanted poster's sheet as the held map draws it (wanted/PosterSheet), 4 px a map unit; a short name and a long one. */
    static void poster(String dir) throws Exception {
        String[][] cases = {{"HexB1t", "152000000"}, {"Monkey_D_Explorer", "5564800000"}};
        for (int i = 0; i < cases.length; i++) {
            com.hexhaki.piece.wanted.PosterSheet.Sheet sheet = com.hexhaki.piece.wanted.PosterSheet.of(cases[i][0], Long.parseLong(cases[i][1]), "Rookie", false);
            int k = 4;
            int off = 7 * k;
            save(dir, "poster-" + i, 142 * k / 2, 142 * k / 2, c -> {
                c.scale(k / 2.0F);
                c.translate(7, 7);
                for (com.hexhaki.piece.wanted.PosterSheet.Rect r : sheet.rects()) {
                    c.fill(Math.round(r.x0()), Math.round(r.y0()), Math.round(r.x1()), Math.round(r.y1()), r.argb());
                }
                // 4.6.2: tools/preview/PosterShots draws the new sheet with Minecraft's pixel font and a skin; this is the rough one
                for (com.hexhaki.piece.wanted.PosterSheet.Text t : sheet.texts()) {
                    c.push();
                    c.translate(t.left(), t.y());
                    c.scale(t.sy());
                    c.text(t.text(), 0, 0, t.argb(), false);
                    c.pop();
                }
            });
        }
    }

    /** 4.4.9: the Conqueror's will's questions: the opening page, a question (hovered, picked, the last), each will's page, a small screen. */
    static void will(String dir) throws Exception {
        int w = 480;
        int h = 300;
        CreationView.Layout layout = CreationView.Layout.of(w, h);
        int seed = 0x2C49A1;
        com.hexhaki.piece.ui.WillView.State intro = new com.hexhaki.piece.ui.WillView.State(seed);
        save(dir, "will-0-intro", w, h, c -> com.hexhaki.piece.ui.WillView.draw(c, layout, intro, "next", 3.0));
        com.hexhaki.piece.ui.WillView.State q = new com.hexhaki.piece.ui.WillView.State(seed);
        q.step = 1;
        save(dir, "will-1-question", w, h, c -> com.hexhaki.piece.ui.WillView.draw(c, layout, q, "pick:1", 4.0));
        com.hexhaki.piece.ui.WillView.State q4 = new com.hexhaki.piece.ui.WillView.State(seed);
        for (int k = 0; k < 4; k++) {
            q4.shown[k] = k % 3;
        }
        q4.step = 5;
        q4.shown[4] = 2;
        save(dir, "will-5-picked", w, h, c -> com.hexhaki.piece.ui.WillView.draw(c, layout, q4, "pick:0", 5.0));
        com.hexhaki.piece.ui.WillView.State last = new com.hexhaki.piece.ui.WillView.State(seed);
        java.util.Arrays.fill(last.shown, 0);
        last.step = com.hexhaki.piece.haki.WillQuiz.ASKED;
        save(dir, "will-10-last", w, h, c -> com.hexhaki.piece.ui.WillView.draw(c, layout, last, "next", 6.0));
        // every question of the pool on its page, to check every one fits
        for (int i = 0; i < com.hexhaki.piece.haki.WillQuiz.POOL; i += 1) {
            int found = -1;
            int at = -1;
            for (int s = 1; s < 5000 && found < 0; s++) {
                int[] drawn = com.hexhaki.piece.haki.WillQuiz.draw(s);
                for (int k = 0; k < drawn.length; k++) {
                    if (drawn[k] == i) {
                        found = s;
                        at = k;
                    }
                }
            }
            com.hexhaki.piece.ui.WillView.State each = new com.hexhaki.piece.ui.WillView.State(found);
            each.step = at + 1;
            String name = String.format("will-pool-%02d", i);
            save(dir, name, w, h, c -> com.hexhaki.piece.ui.WillView.draw(c, layout, each, null, 1.0));
        }
        for (com.hexhaki.piece.haki.ConquerorWill will : com.hexhaki.piece.haki.ConquerorWill.CHOSEN) {
            com.hexhaki.piece.ui.WillView.State result = new com.hexhaki.piece.ui.WillView.State(seed);
            result.step = com.hexhaki.piece.ui.WillView.RESULT;
            result.result = will;
            save(dir, "will-result-" + will.name().toLowerCase(), w, h, c -> com.hexhaki.piece.ui.WillView.draw(c, layout, result, "next", 7.0));
        }
        // a small screen (427 x 240: GUI scale 3 at 720p)
        CreationView.Layout small = CreationView.Layout.of(427, 240);
        save(dir, "will-small-question", 427, 240, c -> com.hexhaki.piece.ui.WillView.draw(c, small, q, null, 4.0));
        com.hexhaki.piece.ui.WillView.State king = new com.hexhaki.piece.ui.WillView.State(seed);
        king.step = com.hexhaki.piece.ui.WillView.RESULT;
        king.result = com.hexhaki.piece.haki.ConquerorWill.KING;
        save(dir, "will-small-result", 427, 240, c -> com.hexhaki.piece.ui.WillView.draw(c, small, king, null, 4.0));
        save(dir, "will-small-intro", 427, 240, c -> com.hexhaki.piece.ui.WillView.draw(c, small, intro, null, 4.0));
    }

    /** The Map page: a sea half known, one's own island and another's, an island picked, close by, far off, a small screen, nothing yet. */
    static void chart(String dir) throws Exception {
        long seed = 20261222L;
        java.util.List<com.hexhaki.piece.island.Isle> isles = new java.util.ArrayList<>();
        int n = 0;
        for (int i = -4; i <= 4; i++) {
            for (int j = -3; j <= 3; j++) {
                double[] is = com.hexhaki.piece.world.IslandField.held(i, j, seed);
                if (is == null || Math.hypot(i, j) > 3.4) {
                    continue;
                }
                long id = com.hexhaki.piece.world.Islands.of(i, j);
                n++;
                int[] town = com.hexhaki.piece.world.VillageGround.chosen(is[0], is[1], seed);
                isles.add(new com.hexhaki.piece.island.Isle(id, com.hexhaki.piece.world.IslandNames.name(seed, id), (int) is[0], (int) is[1], (float) is[2],
                    (float) is[3], (float) is[4], (float) is[5], com.hexhaki.piece.world.IslandSide.of(id, seed), town != null, town == null ? 0 : town[0] * 16,
                    town == null ? 0 : town[1] * 16, town == null ? 0 : 24 + n % 9, "Wheat, Sugar Cane, Iron, Gold", "Salmon, Coal, Emerald, Wool", "HexB1tDev",
                    n % 7 == 3 ? "HexB1tDev" : n % 7 == 5 ? "Marrow" : "", n % 7 == 3, 3360));
            }
        }
        com.hexhaki.piece.island.Isle sold = isles.stream().filter(i -> i.town() && i.owner().isEmpty()).findFirst().get();
        com.hexhaki.piece.island.Isle own = isles.stream().filter(i -> i.town() && i.mine()).findFirst().get();
        Object[][] deeds = {{"deed", sold, com.hexhaki.piece.Faction.MARINE, "", 640, 360, "raise"},
            {"deed-short", sold, com.hexhaki.piece.Faction.PIRATE, "The island is still on its guard: 4 min", 427, 240, null},
            {"deed-own", own, com.hexhaki.piece.Faction.UNSET, "", 640, 360, null}, {"deed-small", sold, com.hexhaki.piece.Faction.MARINE, "", 320, 200, null}};
        for (Object[] shot : deeds) {
            int w = (Integer) shot[4];
            int h = (Integer) shot[5];
            com.hexhaki.piece.network.S2CDeed deed = new com.hexhaki.piece.network.S2CDeed(1, (com.hexhaki.piece.island.Isle) shot[1],
                (com.hexhaki.piece.Faction) shot[2], (String) shot[3], 1, 12480L, com.hexhaki.piece.island.DeedRules.price(((com.hexhaki.piece.island.Isle) shot[1]).tax(), 1));
            save(dir, (String) shot[0], w, h, c -> com.hexhaki.piece.ui.DeedView.draw(c, com.hexhaki.piece.ui.DeedView.Layout.of(w, h), deed,
                (String) shot[6], 7.2));
        }
        java.util.List<com.hexhaki.piece.island.Isle> known = isles;
        for (Object[] shot : new Object[][] {{"helm", 640, 360, "sail"}, {"helm-small", 320, 200, "isle:1"}, {"helm-none", 427, 240, null}}) {
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            com.hexhaki.piece.ui.VoyageView.State helm = new com.hexhaki.piece.ui.VoyageView.State(
                shot[0].equals("helm-none") ? java.util.List.of() : known, own.x() + 300, own.z() + 700);
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF2C5F86);
                com.hexhaki.piece.ui.VoyageView.hint(c, "Y", w / 2, 6);
                com.hexhaki.piece.ui.VoyageView.draw(c, com.hexhaki.piece.ui.VoyageView.Layout.of(w, h, helm.isles.size()), helm, (String) shot[3]);
            });
        }
        // (the last two: in, and the dark lifting again)
        Object[][] voyages = {{"voyage-1", 1.4, -1.0, 640, 360}, {"voyage-2", 4.6, -1.0, 640, 360}, {"voyage-3", 7.4, 0.8, 640, 360},
            {"voyage-small", 3.0, -1.0, 427, 240}, {"voyage-veil", 0.62, -1.0, 427, 240}};
        for (Object[] shot : voyages) {
            int w = (Integer) shot[3];
            int h = (Integer) shot[4];
            com.hexhaki.piece.ui.VoyageView.Crossing v = new com.hexhaki.piece.ui.VoyageView.Crossing(own.x() - 5200, own.z() + 2300, own, known);
            save(dir, (String) shot[0], w, h, c -> com.hexhaki.piece.ui.VoyageView.crossing(c, w, h, v, (Double) shot[1], (Double) shot[2], true, -1.0));
        }
        Object[][] shots = {{"chart", 17.0, 0, "chart:sea", 640, 360, true}, {"chart-pick", 13.0, 3, "chart:in", 640, 360, true},
            {"chart-far", 34.0, 0, "", 640, 360, true}, {"chart-near", 3.0, 3, "", 640, 360, true}, {"chart-small", 17.0, 1, "", 427, 240, true},
            {"chart-none", 13.0, 0, "", 427, 240, false}, {"chart-seas", 200.0, 0, "chart:kraken", 640, 360, true},
            {"chart-border", 9.0, 9, "", 640, 360, true}, {"chart-holds", 230.0, 0, "chart:hold:halvard", 640, 360, true},
            {"chart-hold", 13.0, 0, "chart:hold:sojin", 427, 240, true}};
        java.util.List<com.hexhaki.piece.network.S2CWarlords.Mark> lords = new java.util.ArrayList<>();
        for (com.hexhaki.piece.npc.WarlordRules.Who who : com.hexhaki.piece.npc.WarlordRules.Who.lords()) {
            com.hexhaki.piece.world.Strongholds.Site site = com.hexhaki.piece.world.Strongholds.of(seed).get(who.keep);
            boolean near = who.ordinal() == 0;
            lords.add(new com.hexhaki.piece.network.S2CWarlords.Mark(who.ordinal(), near ? isles.get(10).x() : (int) site.x(), near ? isles.get(10).z() : (int) site.z(),
                who.ordinal() == 2 ? 16_000 : 0, who.ordinal() == 0 || who.ordinal() == 3 ? 152_000 : 0));
        }
        com.hexhaki.piece.island.Chart.warlords(lords, System.currentTimeMillis());
        com.hexhaki.piece.island.Chart.grounds(java.util.List.of(new com.hexhaki.piece.network.S2CGrounds.Mark(false, isles.get(9).x() - 1300, isles.get(9).z() + 900, 170, 9300),
            new com.hexhaki.piece.network.S2CGrounds.Mark(true, isles.get(9).x() + 60, isles.get(9).z() - 90, 80, 4100)), System.currentTimeMillis());
        finds(dir, isles);
        for (Object[] shot : shots) {
            com.hexhaki.piece.island.Chart.set((Boolean) shot[6] ? isles : java.util.List.of(), true);
            com.hexhaki.piece.island.Chart.here = true;
            com.hexhaki.piece.island.Chart.x = isles.get(9).x() + 420;
            com.hexhaki.piece.island.Chart.z = isles.get(9).z() + 560;
            com.hexhaki.piece.island.Chart.yaw = 215.0F;
            LogbookView.State state = new LogbookView.State(LogbookView.MAP);
            state.chartScale = (Double) shot[1];
            if ((Integer) shot[2] > 0) {
                com.hexhaki.piece.island.Isle pick = isles.get((Integer) shot[2] == 3 ? 9 : 10);
                state.chartPick = pick.id();
                state.chartX = pick.x() + 150;
                state.chartZ = pick.z();
            }
            if ((Integer) shot[2] == 9) {
                state.chartPick = null;
                state.chartX = 6900;
                state.chartZ = -7200;
            }
            int w = (Integer) shot[4];
            int h = (Integer) shot[5];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h, LogbookView.MAP);
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, LogbookView.sample(0, false), state, (String) shot[3], 7.2));
        }
    }

    /** An island's market: everything on a merchant's stall, one kind, a small screen, an inn, and a noble with a fruit to buy or none. */
    static void market(String dir) throws Exception {
        com.hexhaki.piece.npc.SeaTalk.Trade merchant = com.hexhaki.piece.npc.SeaTalk.Trade.MERCHANT;
        com.hexhaki.piece.npc.SeaTalk.Trade inn = com.hexhaki.piece.npc.SeaTalk.Trade.INNKEEPER;
        com.hexhaki.piece.npc.SeaTalk.Trade noble = com.hexhaki.piece.npc.SeaTalk.Trade.NOBLE;
        com.hexhaki.piece.npc.SeaTalk.Trade dealer = com.hexhaki.piece.npc.SeaTalk.Trade.DEALER;
        Object[][] shots = {{"market", merchant, "minecraft:cocoa_beans", -1, "buy:5", 640, 360}, {"market-yard", merchant, "minecraft:iron_ingot", 2, "sell:5", 640, 360},
            {"market-jewels", merchant, "hexhaki:jewel_dragon_ring", com.hexhaki.piece.market.Goods.Kind.JEWELS.ordinal(), "sell:1", 640, 360},
            {"market-jeweler", com.hexhaki.piece.npc.SeaTalk.Trade.JEWELER, "hexhaki:jewel_corsair_necklace", -1, "sell:1", 640, 360},
            {"market-jeweler-none", com.hexhaki.piece.npc.SeaTalk.Trade.JEWELER, "", -1, "", 427, 240},
            {"market-small", merchant, "minecraft:wheat", -1, "sell:1", 427, 240}, {"market-inn", inn, "", -1, "row:2", 640, 360},
            {"market-noble", noble, "", -1, "sell:1", 640, 360}, {"market-noble-none", noble, "", -1, "", 427, 240},
            {"market-dealer", dealer, "", -1, "row:1", 640, 360}, {"market-dealer-none", dealer, "", -1, "", 640, 360}, {"market-dealer-small", dealer, "", -1, "sell:1", 427, 240}};
        for (Object[] shot : shots) {
            java.util.List<com.hexhaki.piece.network.S2CMarket.Row> rows = new java.util.ArrayList<>();
            java.util.Random r = new java.util.Random(6);
            boolean rich = shot[1] == noble || shot[1] == dealer;
            if (rich && !((String) shot[0]).endsWith("none")) {
                rows.add(new com.hexhaki.piece.network.S2CMarket.Row("hexhaki:gura_gura_no_mi", "Gura Gura no Mi", shot[1] == dealer ? com.hexhaki.piece.market.FruitTrade.price("GURA", 7, true) : com.hexhaki.piece.market.FruitTrade.price("GURA", 7, false), 1, 0));
                rows.add(new com.hexhaki.piece.network.S2CMarket.Row("hexhaki:sube_sube_no_mi", "Sube Sube no Mi", shot[1] == dealer ? com.hexhaki.piece.market.FruitTrade.price("SUBE", 7, true) : com.hexhaki.piece.market.FruitTrade.price("SUBE", 7, false), 1, 0));
                if (shot[1] == noble) {
                    com.hexhaki.piece.jewel.Jewel crown = com.hexhaki.piece.jewel.Jewel.RUBY_CROWN;
                    rows.add(new com.hexhaki.piece.network.S2CMarket.Row("hexhaki:" + crown.item, crown.label, com.hexhaki.piece.jewel.JewelLoot.noble(crown, 7), 1, 0));
                }
            }
            for (com.hexhaki.piece.market.Goods.Good g : com.hexhaki.piece.market.Goods.dealt((com.hexhaki.piece.npc.SeaTalk.Trade) shot[1], 11L, 5L, 9L)) {
                float over = r.nextInt(3) > 0 ? 0.0F : r.nextInt(5) == 0 ? -g.stock() : (float) (r.nextDouble() * 5 - 2);
                rows.add(new com.hexhaki.piece.network.S2CMarket.Row(g.id(), "", 0, (float) com.hexhaki.piece.market.Market.factor(11L, 5L, g.id(), 9L),
                    g.sold() ? over : Math.abs(over)));
            }
            if (shot[0].equals("market-jewels") || shot[0].equals("market-jeweler")) {
                for (String name : new String[] {"garnet", "raw_emerald", "white_pearl", "gold_pouch", "oval_sapphire", "corsair_necklace", "ruby_rose", "dragon_ring", "heart_ruby", "trident_crown"}) {
                    rows.add(new com.hexhaki.piece.network.S2CMarket.Row("hexhaki:jewel_" + name, "", 0,
                        (float) com.hexhaki.piece.market.Market.factor(11L, 5L, "hexhaki:jewel_" + name, 9L), 0.0F));
                }
            }
            com.hexhaki.piece.ui.MarketView.State s = new com.hexhaki.piece.ui.MarketView.State(new com.hexhaki.piece.network.S2CMarket(3,
                shot[1] == dealer ? "Silas the Devil Fruit Dealer" : rich ? "Aurelio the Noble" : shot[1] == com.hexhaki.piece.npc.SeaTalk.Trade.JEWELER ? "Rosalind" : shot[1] == inn ? "Marta the Innkeeper" : "Tomas the Merchant", rich, shot[1] == dealer, 862L, 1_084,
                shot[1] == com.hexhaki.piece.npc.SeaTalk.Trade.JEWELER ? "Nothing that glitters on you? Rings, chains, earrings, crowns: bring me one, I pay better than any merchant."
                    : rich ? "I pay handsomely for Devil Fruits, and for truly fine jewelry. Bring me one, and we shall talk." : "", rows));
            s.have = id -> id.contains("jewel_") ? 1 : Math.floorMod(id.hashCode(), 5) == 0 ? 0 : Math.floorMod(id.hashCode(), 90);
            s.kind = (Integer) shot[3];
            if (!((String) shot[2]).isEmpty()) {
                s.picked = (String) shot[2];
            }
            int w = (Integer) shot[5];
            int h = (Integer) shot[6];
            com.hexhaki.piece.ui.MarketView.Layout l = com.hexhaki.piece.ui.MarketView.Layout.of(w, h);
            save(dir, (String) shot[0], w, h, c -> com.hexhaki.piece.ui.MarketView.draw(c, l, s, (String) shot[4]));
        }
    }

    /**
     * The shipwright's counter (ui/CounterView, filled as client/fleet/CounterScreen fills it): Build a ship (a sloop with some of her parts
     * there; a part's recipe under the mouse and looked into; a flagship; a finished ship; no berth; creative), Refit, Next hull, on a big
     * and a small screen. The stage's sketch stands where the game draws the hull; each shot's stage rectangle is printed.
     */
    static void counter(String dir) throws Exception {
        java.util.Map<String, Integer> bag = new java.util.HashMap<>(java.util.Map.of("#minecraft:planks", 24, "#minecraft:logs", 9,
            "minecraft:iron_ingot", 3, "minecraft:gold_ingot", 1, "minecraft:stick", 4, "#minecraft:wool", 6, "minecraft:black_banner", 1,
            "hexhaki:ship_mast", 1, "hexhaki:ship_sail", 1, "hexhaki:ship_planking", 1));
        java.util.Map<String, Integer> whole = java.util.Map.of("hexhaki:fleet_pirate_brig", 1);
        java.util.List<String> hulls = com.hexhaki.piece.fleet.Shipyard.hulls();
        com.hexhaki.piece.fleet.ShipType sloop = com.hexhaki.piece.fleet.ShipTypes.get("cinderfin_sloop");
        Object[][] shots = {
            // name, tab, pick, with ship, creative, berth reason of the cutter, hover, width, height, parts looked into, the pack
            {"counter-build", 0, 0, false, false, "", null, 640, 360, "", bag},
            {"counter-build-hover", 0, 0, false, false, "", "part:hexhaki:ship_mast", 640, 360, "", bag},
            {"counter-build-open", 0, 7, false, false, "", "part:hexhaki:ship_frame", 640, 360, "hexhaki:ship_hull_flagship,hexhaki:ship_hull_brig", bag},
            {"counter-build-flagship", 0, 7, false, false, "", "pick:8", 640, 360, "", bag},
            {"counter-build-finished", 0, 3, false, false, "", "build", 640, 360, "", whole},
            {"counter-build-berth", 0, 1, false, false, "No open water near this yard where she fits", "pick:0", 640, 360, "", bag},
            {"counter-build-creative", 0, 4, false, true, "", "build", 640, 360, "", bag},
            {"counter-new", 1, 5, false, false, "", "pick:6", 640, 360, "", bag},
            {"counter-new-flagship", 1, 10, false, false, "", null, 640, 360, "", bag},
            {"counter-refit", 2, 0, true, false, "", "refit", 640, 360, "", bag},
            {"counter-refit-none", 2, 0, false, false, "", "hammer", 640, 360, "", bag},
            {"counter-next", 3, 0, true, false, "", null, 640, 360, "", bag},
            {"counter-next-creative", 3, 0, true, true, "", "next", 640, 360, "", bag},
            {"counter-small-build", 0, 0, false, false, "", "pick:1", 427, 240, "", bag},
            {"counter-small-clover", 1, 5, false, false, "", "pick:6", 427, 240, "", bag},
            {"counter-small-open", 0, 7, false, false, "", null, 427, 240, "hexhaki:ship_hull_flagship", bag},
            {"counter-small-refit", 2, 0, true, false, "", "refit", 427, 240, "", bag},
            {"counter-small-next", 3, 0, true, false, "", null, 427, 240, "", bag},
        };
        for (Object[] shot : shots) {
            com.hexhaki.piece.ui.CounterView.State state = new com.hexhaki.piece.ui.CounterView.State();
            boolean ship = (Boolean) shot[3];
            boolean creative = (Boolean) shot[4];
            @SuppressWarnings("unchecked")
            java.util.Map<String, Integer> pack = (java.util.Map<String, Integer>) shot[10];
            com.hexhaki.piece.ui.CounterView.fill(state, "Tomas the Shipwright", hulls, hulls.stream().map(h -> h.equals("tern_patrol_cutter") ? (String) shot[5] : "").toList(),
                ship ? 7 : -1, ship ? sloop : null, ship ? "Black Pearl" : "", 82, ship ? "" : "No ship of one's own lies at this dock (within 48 blocks)",
                "", creative, m -> pack.getOrDefault(m, 0));
            state.tab = (Integer) shot[1];
            state.pick = (Integer) shot[2];
            for (String part : ((String) shot[9]).split(",")) {
                if (!part.isEmpty()) {
                    state.open.add(part);
                }
            }
            int w = (Integer) shot[7];
            int h = (Integer) shot[8];
            CreationView.Layout layout = com.hexhaki.piece.ui.CounterView.layout(w, h);
            int[] st = com.hexhaki.piece.ui.CounterView.stage(layout);
            System.out.println(shot[0] + ": stage " + st[0] + " " + st[1] + " " + st[2] + " " + st[3] + " staged " + com.hexhaki.piece.ui.CounterView.staged(state));
            save(dir, (String) shot[0], w, h, c -> com.hexhaki.piece.ui.CounterView.draw(c, layout, state, (String) shot[6], 6.5));
        }
    }

    /**
     * 5.0.4: the shipwright's menu (ui/ShipyardView, filled as client/fleet/ShipyardScreen fills it): a bare starter's fittings, a
     * fitted brig's long list scrolled, the Hull tab (trading up, the rigs; the biggest hull), the Look tab, creative, a small screen.
     */
    static void shipyard(String dir) throws Exception {
        java.util.Map<String, Integer> bag = java.util.Map.of(com.hexhaki.piece.fleet.Shipwright.PLANKS, 40, com.hexhaki.piece.fleet.Shipwright.IRON, 8,
            com.hexhaki.piece.fleet.Shipwright.GUNPOWDER, 3, com.hexhaki.piece.fleet.Shipwright.WOOL, 2, com.hexhaki.piece.fleet.Shipwright.CHEST, 1);
        java.util.function.ToIntFunction<String> have = m -> bag.getOrDefault(m, 0);
        Object[][] shots = {
            // name, hull, installed, rig, tab, scroll, creative, hover, width, height
            {"shipyard-sloop-fittings", "cinderfin_sloop", java.util.Set.of("gun__port_gun"), "working", 0, 0, false, "fit:1", 640, 360},
            {"shipyard-brig-fittings", "pirate_brig", java.util.Set.of("gun__port_1", "gun__starboard_1", "bed__captain", "chest__hold_1"), "working", 0, 3, false, "remove:0", 640, 360},
            {"shipyard-sloop-hull", "cinderfin_sloop", java.util.Set.of(), "working", 1, 0, false, "rig:1", 640, 360},
            {"shipyard-wyrm-hull", "vermilion_wyrm", java.util.Set.of(), "working", 1, 0, false, null, 640, 360},
            {"shipyard-breakwater-look", "g8_breakwater", java.util.Set.of(), "working", 2, 0, true, "option:0:1", 640, 360},
            {"shipyard-cutter-creative", "tern_patrol_cutter", java.util.Set.of(), "working", 0, 0, true, "fit:0", 640, 360},
            {"shipyard-small", "marine_patrol_brig", java.util.Set.of("gun__port_1"), "working", 0, 0, false, "fit:1", 427, 240},
            {"shipyard-small-hull", "marine_patrol_brig", java.util.Set.of(), "working", 1, 0, false, "upgrade", 427, 240},
            // 1.8.9: who lives aboard her: another ship of theirs is home, or she is
            {"shipyard-family", "clover", java.util.Set.of(), "working", 1, 0, false, "family", 640, 360},
            {"shipyard-family-hers", "vermilion_wyrm", java.util.Set.of(), "working", 1, 0, false, null, 640, 360},
            {"shipyard-family-small", "pirate_brig", java.util.Set.of(), "working", 1, 0, false, null, 427, 240},
            // 5.1.3: the Look tab's livery and sail cloth rows (the alternate livery and plain sails chosen), scrolled on the flagship
            {"shipyard-wyrm-look", "vermilion_wyrm", java.util.Set.of(), "working", 2, 0, false, "option:1:0", 640, 360},
            {"shipyard-wyrm-look-scrolled", "vermilion_wyrm", java.util.Set.of(), "working", 2, 3, false, "down", 640, 360},
            {"shipyard-sloop-look", "cinderfin_sloop", java.util.Set.of(), "working", 2, 0, false, "option:0:0", 640, 360},
            {"shipyard-small-look", "g8_breakwater", java.util.Set.of(), "working", 2, 2, false, "option:2:1", 427, 240},
            // 5.4.1: the Hull tab's mending row: worn (82%), badly holed (22%, more planks than in the bag), whole, on a small screen
            {"shipyard-sloop-mend", "cinderfin_sloop", java.util.Set.of(), "working", 1, 0, false, "mend", 640, 360},
            {"shipyard-wyrm-mend-low", "vermilion_wyrm", java.util.Set.of(), "working", 1, 0, false, "mend", 640, 360},
            {"shipyard-cutter-mend-whole", "tern_patrol_cutter", java.util.Set.of(), "working", 1, 0, false, null, 640, 360},
            {"shipyard-small-mend-low", "pirate_brig", java.util.Set.of(), "working", 1, 0, false, "mend", 427, 240},
        };
        // 5.0.5: the Paint and Flag tabs (docked left; the world behind them stands in as a dark sea here), and the Hull tab renaming
        Object[][] looks = {
            {"shipyard-paint", "cinderfin_sloop", PAINT_TAB, "sv", 640, 360},
            {"shipyard-paint-small", "g8_breakwater", PAINT_TAB, "preset:5", 427, 240},
            {"shipyard-flag", "vermilion_wyrm", FLAG_TAB, "cell:10:6", 640, 360},
            {"shipyard-flag-small", "tern_patrol_cutter", FLAG_TAB, "pal:6", 427, 240},
            {"shipyard-sails", "crownwake", SAILS_TAB, "sail:4", 640, 360},
            {"shipyard-sails-one", "cinderfin_sloop", SAILS_TAB, "banner", 640, 360},
            {"shipyard-sails-small", "vermilion_wyrm", SAILS_TAB, "sail:2", 427, 240},
            {"shipyard-sails-small-brig", "pirate_brig", SAILS_TAB, "preset:5", 427, 240},
            {"shipyard-rename", "pirate_brig", 1, "name-save", 640, 360},
        };
        for (Object[] shot : looks) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get((String) shot[1]);
            int[] atlas = atlas(bare.id);
            com.hexhaki.piece.ui.ShipyardView.State state = new com.hexhaki.piece.ui.ShipyardView.State();
            int[] paint = com.hexhaki.piece.fleet.ShipLook.originalPaint(bare);
            byte[] flag = com.hexhaki.piece.fleet.ShipLook.blankFlag();
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, have,
                paint, flag, shot[0].equals("shipyard-rename") ? "Black Pearl" : "", atlas, ATLAS_W, ATLAS_H);
            yardTab(state, (Integer) shot[2]);
            int w = (Integer) shot[4];
            int h = (Integer) shot[5];
            CreationView.Layout layout = CreationView.Layout.of(w, h);
            // a draft: her hull navy, her trim white; a skull-and-bar flag drawn in black and white, mirrored
            com.hexhaki.piece.ui.ShipyardView.click(layout, state, "group:1", 0, 0);
            com.hexhaki.piece.ui.ShipyardView.click(layout, state, "preset:12", 0, 0);
            com.hexhaki.piece.ui.ShipyardView.click(layout, state, "group:0", 0, 0);
            com.hexhaki.piece.ui.ShipyardView.click(layout, state, "preset:0", 0, 0);
            state.flag = sampleFlag();
            if (((String) shot[0]).startsWith("shipyard-sails")) {
                // black sails, the mainsail crimson, a topsail in a colour of the picker's, the last sail without its banner
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "sail:0", 0, 0);
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "preset:3", 0, 0);
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "sail:" + state.sailsShown.size(), 0, 0);
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "preset:9", 0, 0);
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "banner", 0, 0);
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "sail:" + (state.sailsShown.size() + 1) / 2, 0, 0);
                com.hexhaki.piece.ui.ShipyardView.click(layout, state, "preset:5", 0, 0);
                System.out.println(shot[0] + ": sails " + java.util.Arrays.toString(state.sailPaint));
            }
            if (shot[0].equals("shipyard-rename")) {
                state.paint = paint.clone();
                state.flag = flag.clone();
                state.nameText = "Black Pearl II";
            }
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, have,
                paint, flag, shot[0].equals("shipyard-rename") ? "Black Pearl" : "", atlas, ATLAS_W, ATLAS_H);
            state.mirror = shot[0].equals("shipyard-flag");
            System.out.println(shot[0] + ": groups " + state.groupNames);
            save(dir, (String) shot[0], w, h, c -> {
                world(c, w, h);
                com.hexhaki.piece.ui.ShipyardView.draw(c, layout, state, (String) shot[3], 3.2);
            });
            // the ship's own painted atlas (what her texture becomes), beside
            int[] painted = com.hexhaki.piece.fleet.ShipLook.compose(atlas, ATLAS_W, ATLAS_H, bare, state.paint, state.flag, state.sails, "");
            java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(ATLAS_W, ATLAS_H, java.awt.image.BufferedImage.TYPE_INT_ARGB);
            img.setRGB(0, 0, ATLAS_W, ATLAS_H, painted, 0, ATLAS_W);
            javax.imageio.ImageIO.write(img, "png", new File(dir, shot[0] + "-atlas.png"));
        }
        // 5.1.7 (sails painted black, a black flag with a red emblem): every hull's atlas so, her banner sails
        // her flag; and the flagships with plain cloth (no banner: every sail painted)
        for (String id : com.hexhaki.piece.fleet.ShipTypes.IDS) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get(id).bare;
            int[] atlas = atlas(id);
            int[] paint = com.hexhaki.piece.fleet.ShipLook.originalPaint(bare);
            // 5.1.8 (the Wyrm: every sail takes the flag's colour, the big hull's too): her sails left in their own colour, so a sail that does not
            // take the flag shows as her plain cloth
            byte[] flag = sampleFlag();
            for (int i = 0; i < flag.length; i++) {
                flag[i] = flag[i] == 1 ? (byte) 6 : flag[i];
            }
            for (int sails = 0; sails <= (bare.sailCloth != null ? 1 : 0); sails++) {
                int[] out = com.hexhaki.piece.fleet.ShipLook.compose(atlas, ATLAS_W, ATLAS_H, bare, paint, flag, sails, "Black Pearl");
                java.awt.image.BufferedImage img = new java.awt.image.BufferedImage(ATLAS_W, ATLAS_H, java.awt.image.BufferedImage.TYPE_INT_ARGB);
                img.setRGB(0, 0, ATLAS_W, ATLAS_H, out, 0, ATLAS_W);
                javax.imageio.ImageIO.write(img, "png", new File(dir, "sails-" + id + (sails == 1 ? "-plain" : "") + "-atlas.png"));
            }
        }
        for (Object[] shot : shots) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get((String) shot[1]);
            com.hexhaki.piece.ui.ShipyardView.State state = new com.hexhaki.piece.ui.ShipyardView.State();
            @SuppressWarnings("unchecked")
            java.util.Set<String> installed = (java.util.Set<String>) shot[2];
            java.util.Map<String, String> options = new java.util.TreeMap<>();
            if (!bare.optionBones.isEmpty()) {
                String slot = bare.optionBones.keySet().iterator().next();
                for (String choice : bare.optionBones.get(slot).keySet()) {
                    if (!choice.equals("default") && options.isEmpty()) {
                        options.put(slot, choice);
                    }
                }
            }
            state.livery = 1;
            state.sails = 1;
            float health = ((String) shot[0]).endsWith("-low") ? 0.22F : ((String) shot[0]).endsWith("-whole") ? 1.0F : 0.82F;
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, (String) shot[3], installed, options, health, (Boolean) shot[6], false, false, have);
            state.kin = !((String) shot[0]).startsWith("shipyard-family") ? 0 : ((String) shot[0]).endsWith("-hers") ? 1 : 2;
            yardTab(state, (Integer) shot[4]);
            state.scroll = (Integer) shot[5];
            state.lookScroll = (Integer) shot[5];
            sampleJobs(state, (String) shot[0]);
            int w = (Integer) shot[8];
            int h = (Integer) shot[9];
            CreationView.Layout layout = CreationView.Layout.of(w, h);
            System.out.println(shot[0] + ": " + bare.name + " slots " + state.slots.size() + " rigs " + state.rigs.size() + " options " + state.options.size()
                + " next " + state.next + " blocked " + state.nextBlocked);
            save(dir, (String) shot[0], w, h, c -> {
                world(c, w, h);
                com.hexhaki.piece.ui.ShipyardView.draw(c, layout, state, (String) shot[7], 3.0);
            });
        }
    }

    /** 5.1.8 (furniture crafted and attached in one press, put at once where it belongs): the Furniture tab, every hull's rooms empty, a bag of wood, wool and logs, a sea chest carried. */
    static void furnitureShots(String dir) throws Exception {
        java.util.Map<String, Integer> bag = new java.util.HashMap<>();
        bag.put(com.hexhaki.piece.fleet.Shipwright.PLANKS, 40);
        bag.put(com.hexhaki.piece.fleet.Shipwright.WOOL, 6);
        bag.put(com.hexhaki.piece.fleet.Shipwright.IRON, 8);
        bag.put("#minecraft:logs", 3);
        java.util.function.ToIntFunction<String> have = m -> bag.getOrDefault(m, 0);
        Object[][] shots = {
            // name, hull, kind chip, scroll, hover, width, height, pressed
            {"shipyard-furniture", "cinderfin_sloop", 0, 0, "craft:1", 640, 360, null},
            {"shipyard-furniture-kind", "pirate_brig", 2, 0, "craft:0", 640, 360, "craft:0"},
            {"shipyard-furniture-doors", "pirate_brig", 2, 0, "craft:14", 640, 360, "craft:14"},
            {"shipyard-furniture-carried", "pirate_brig", 10, 0, "craft:*", 640, 360, "craft:*"},
            {"shipyard-furniture-scrolled", "vermilion_wyrm", 0, 6, "kind:3", 640, 360, null},
            {"shipyard-furniture-full", "cinderfin_sloop", 0, 0, "craft:2", 640, 360, null},
            {"shipyard-furniture-small", "tern_patrol_cutter", 0, 0, "craft:0", 427, 240, null},
            {"shipyard-furniture-small-kind", "marine_patrol_brig", 1, 1, "down", 427, 240, "craft:0"},
        };
        for (Object[] shot : shots) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get((String) shot[1]);
            com.hexhaki.piece.ui.ShipyardView.State state = new com.hexhaki.piece.ui.ShipyardView.State();
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, "working", java.util.Set.of(), java.util.Map.of(), 0.82F, false, false, false, have);
            java.util.List<String[]> pieces = new java.util.ArrayList<>();
            for (com.hexhaki.piece.fleet.Dockyard.Piece piece : com.hexhaki.piece.fleet.Dockyard.pieces()) {
                pieces.add(new String[] {piece.id(), com.hexhaki.piece.fleet.Dockyard.name(piece.id()), piece.category().isEmpty() ? "other" : piece.category()});
            }
            com.hexhaki.piece.ui.ShipyardView.fillFurniture(state, pieces,
                id -> com.hexhaki.piece.ui.ShipyardView.costs(com.hexhaki.piece.fleet.Dockyard.materials(id), have),
                com.hexhaki.piece.fleet.Dockyard::where,
                id -> id.equals("cedar_sea_chest") || id.equals("captains_single_bed") ? 2 : 0);
            int w = (Integer) shot[5];
            int h = (Integer) shot[6];
            CreationView.Layout layout = CreationView.Layout.of(w, h);
            state.tab = com.hexhaki.piece.ui.ShipyardView.WORKSHOP;
            com.hexhaki.piece.ui.ShipyardView.click(layout, state, "shelf:" + (1 + (Integer) shot[2]), 0, 0);
            state.gridScroll = Math.min((Integer) shot[3], com.hexhaki.piece.ui.ShipyardView.maxScroll(layout, state));
            sampleJobs(state, (String) shot[0]);
            int held = -1;
            for (int i = 0; i < state.furniture.size() && held < 0; i++) {
                held = state.furniture.get(i).held() > 0 && state.furniture.get(i).category().equals("storage") ? i : -1;
            }
            String hover = ((String) shot[4]).replace("*", String.valueOf(held));
            if (hover.startsWith("craft:")) {
                state.pick = "f:" + hover.substring(6); // (the piece hovered shown large: its Craft under the mouse)
            }
            System.out.println(shot[0] + ": " + bare.name + " pieces " + state.furniture.size() + " kinds " + state.kinds + " scroll "
                + state.gridScroll + "/" + com.hexhaki.piece.ui.ShipyardView.maxScroll(layout, state));
            save(dir, (String) shot[0], w, h, c -> {
                world(c, w, h);
                com.hexhaki.piece.ui.ShipyardView.draw(c, layout, state, hover, 0.2);
            });
        }
    }

    /**
     * 5.2.6: the hammer's Figurehead tab (docked left: her ship shows beside it): every carving by group, a carving she wears (Take off),
     * one carried (Fit), the colossal one of hers (Upgrade), one tried on her, and a small screen.
     */
    static void figureheadShots(String dir) throws Exception {
        java.util.Map<String, Integer> bag = new java.util.HashMap<>();
        bag.put("#minecraft:logs", 6);
        bag.put("minecraft:blaze_powder", 2);
        bag.put("minecraft:diamond", 4);
        bag.put("minecraft:magma_block", 2);
        java.util.function.ToIntFunction<String> have = m -> bag.getOrDefault(m, 0);
        Object[][] shots = {
            // name, hull, she wears, one carries, group chip, scroll, hover, tried, width, height, pressed
            {"shipyard-figurehead", "cinderfin_sloop", "", "", 0, 0, "carve:0", null, 640, 360, null},
            {"shipyard-figurehead-wings", "pirate_brig", "wyvern", "eagle", 3, 0, "carve:*", "griffin", 640, 360, null},
            {"shipyard-figurehead-colossal", "vermilion_wyrm", "wyvern", "", 7, 0, "carve:47", "cinder_sovereign", 640, 360, "carve:47"},
            {"shipyard-figurehead-small", "tern_patrol_cutter", "", "", 0, 3, "kind:next", null, 427, 240, null},
        };
        for (Object[] shot : shots) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get((String) shot[1]);
            com.hexhaki.piece.ui.ShipyardView.State state = new com.hexhaki.piece.ui.ShipyardView.State();
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, "working", java.util.Set.of(), java.util.Map.of(), 0.82F, false, false, false, have);
            String carried = (String) shot[3];
            com.hexhaki.piece.ui.ShipyardView.fillFigureheads(state, (String) shot[2], id -> id.equals(carried) ? 1 : 0, have);
            int w = (Integer) shot[8];
            int h = (Integer) shot[9];
            CreationView.Layout layout = CreationView.Layout.of(w, h);
            state.tab = com.hexhaki.piece.ui.ShipyardView.STYLE;
            state.style = com.hexhaki.piece.ui.ShipyardView.FIGUREHEAD;
            state.carvingGroup = (Integer) shot[4];
            state.carvingScroll = Math.min((Integer) shot[5], com.hexhaki.piece.ui.ShipyardView.maxScroll(layout, state));
            state.trial = (String) shot[7];
            int carriedAt = com.hexhaki.piece.fleet.Figureheads.index(carried);
            String hover = ((String) shot[6]).replace("*", String.valueOf(carriedAt)).replace("carve:", "press:");
            if (hover.startsWith("press:")) {
                state.head = Integer.parseInt(hover.substring(6));
            }
            if (shot[10] != null) {
                com.hexhaki.piece.ui.ShipyardView.pressed(state, (String) shot[10]);
            }
            System.out.println(shot[0] + ": " + bare.name + " carvings " + state.carvings.size() + " groups " + state.carvingGroups + " scroll "
                + state.carvingScroll + "/" + com.hexhaki.piece.ui.ShipyardView.maxScroll(layout, state));
            save(dir, (String) shot[0], w, h, c -> {
                world(c, w, h);
                com.hexhaki.piece.ui.ShipyardView.draw(c, layout, state, hover, 0.2);
            });
        }
    }

    /** The preview's names for the shipwright's menu's places (6.6.3: the Style tab's Paint and Flag parts). */
    static final int PAINT_TAB = 101;
    static final int FLAG_TAB = 102;
    static final int SAILS_TAB = 103;

    /** A place in the shipwright's menu by the preview's names for them: 0 Fittings, 1 the Ship tab, 2 Look, Paint, Flag. */
    static void yardTab(com.hexhaki.piece.ui.ShipyardView.State s, int code) {
        switch (code) {
            case 0 -> s.tab = com.hexhaki.piece.ui.ShipyardView.FITTINGS;
            case 1 -> s.tab = com.hexhaki.piece.ui.ShipyardView.SHIP;
            default -> {
                s.tab = com.hexhaki.piece.ui.ShipyardView.STYLE;
                s.style = code == PAINT_TAB ? com.hexhaki.piece.ui.ShipyardView.PAINT : code == SAILS_TAB
                    ? com.hexhaki.piece.ui.ShipyardView.SAILS : code == FLAG_TAB ? com.hexhaki.piece.ui.ShipyardView.FLAG
                    : com.hexhaki.piece.ui.ShipyardView.LOOK;
            }
        }
    }

    /** A workshop queue to show (a kit half made, a piece of furniture and a carving waiting), on the shots named for it. */
    static void sampleJobs(com.hexhaki.piece.ui.ShipyardView.State s, String name) {
        s.jobs.clear();
        if (name.contains("-full")) {
            for (String id : new String[] {"cedar_sea_chest", "mooring_bitts", "captains_single_bed", "tackle_block", "flemished_rope"}) {
                s.jobs.add(new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.FURNITURE, id, 200, 200));
            }
            s.jobs.set(0, new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.FURNITURE, "cedar_sea_chest", 200, 64));
        } else if (!name.contains("-idle") && !name.contains("small-hull")) {
            s.jobs.add(new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.KIT, "deck_cannon_kit", 240, 92));
            s.jobs.add(new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.FURNITURE, "mooring_bitts", 160, 160));
            s.jobs.add(new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.CARVING, "skull", 340, 340));
        }
    }

    /** The world behind the menu as the game shows it: a dusk sky, the sea, her ship off to the right. */
    static void world(UiCanvas c, int w, int h) {
        int horizon = h * 3 / 5;
        com.hexhaki.piece.ui.PirateUi.sky(c, 0, 0, w, horizon, 3.0);
        com.hexhaki.piece.ui.PirateUi.sea(c, 0, horizon, w, h, 3.0, com.hexhaki.piece.ui.PirateUi.SEA_TOP, com.hexhaki.piece.ui.PirateUi.SEA_LOW,
            com.hexhaki.piece.ui.PirateUi.CREST);
        com.hexhaki.piece.ui.PirateUi.ship(c, w * 0.76F, horizon + h * 0.08F, h * 0.55F, 3.0, 0xFF3A2414, 0xFFEDE6D6, 0xFF111111, false);
    }
    static int ATLAS_W;
    static int ATLAS_H;

    /** A ship's atlas from the built jar on the classpath, ARGB. */
    static int[] atlas(String id) throws Exception {
        try (java.io.InputStream in = UiPreview.class.getResourceAsStream("/assets/hexpiece/textures/entity/ship/"
            + com.hexhaki.piece.fleet.ShipTypes.atlas(id) + ".png")) {
            java.awt.image.BufferedImage img = javax.imageio.ImageIO.read(in);
            ATLAS_W = img.getWidth();
            ATLAS_H = img.getHeight();
            return img.getRGB(0, 0, ATLAS_W, ATLAS_H, null, 0, ATLAS_W);
        }
    }

    /** A sample flag: a black field, a white skull over crossed bars (mirrored, as the Mirror tool draws). */
    static byte[] sampleFlag() {
        byte[] f = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        com.hexhaki.piece.fleet.ShipLook.fill(f, 0, 0, (byte) 4);
        String[] skull = {
            "......XXXX",
            "....XXXXXX",
            "...XXXXXXX",
            "...XX..XXX",
            "...XX..XXX",
            "...XXXXXXX",
            "....XXXX.X",
            ".....XXXXX",
            "......X.X.",
        };
        for (int y = 0; y < skull.length; y++) {
            for (int x = 0; x < skull[y].length(); x++) {
                if (skull[y].charAt(x) == 'X') {
                    com.hexhaki.piece.fleet.ShipLook.brush(f, 6 + x, 2 + y, 1, true, (byte) 1);
                }
            }
        }
        for (int i = 0; i < 6; i++) {
            com.hexhaki.piece.fleet.ShipLook.brush(f, 10 + i, 12 + (i % 2), 1, true, (byte) 1);
        }
        return f;
    }

    /** Minecraft's sixteen text colours by code. */
    static final String CODES = "0123456789abcdef";
    static final int[] COLOURS = {0x000000, 0x0000AA, 0x00AA00, 0x00AAAA, 0xAA0000, 0xAA00AA, 0xFFAA00, 0xAAAAAA, 0x555555, 0x5555FF,
        0x55FF55, 0x55FFFF, 0xFF5555, 0xFF55FF, 0xFFFF55, 0xFFFFFF};

    /** One tooltip line with its formatting codes drawn as Minecraft does (colours; bold one pixel wider; shadow); its width back. */
    static int formatted(com.hexhaki.piece.ui.UiCanvas c, String line, int x, int y, int base) {
        int colour = base;
        boolean bold = false;
        int at = x;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '\u00A7' && i + 1 < line.length()) {
                char k = Character.toLowerCase(line.charAt(++i));
                int idx = CODES.indexOf(k);
                if (idx >= 0) {
                    colour = 0xFF000000 | COLOURS[idx];
                    bold = false;
                } else if (k == 'l') {
                    bold = true;
                } else if (k == 'r') {
                    colour = base;
                    bold = false;
                }
                continue;
            }
            String one = String.valueOf(ch);
            c.text(one, at, y, colour, true);
            if (bold) {
                c.text(one, at + 1, y, colour, false);
            }
            at += c.width(one) + (bold ? 1 : 0);
        }
        return at - x;
    }

    /** 5.0.6: every fruit's tooltip (FruitLore under its rank, its name as the language file writes it) beside HexPiece's logo. */
    static void tooltips(String dir) throws Exception {
        String lang = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/assets/hexhaki/lang/en_us.json"));
        String[][] fruits = {{"GURA", "gura_gura_no_mi"}, {"PIKA", "pika_pika_no_mi"}, {"MAGU", "magu_magu_no_mi"}, {"HIE", "hie_hie_no_mi"},
            {"UO", "uo_uo_no_mi"}, {"NIKA", "nika_fruit"}, {"TORI", "tori_tori_no_mi"}, {"MOCHI", "mochi_mochi_no_mi"},
            {"ITO", "ito_ito_no_mi"}, {"SUPA", "supa_supa_no_mi"}, {"NORO", "noro_noro_no_mi"}, {"HORO", "horo_horo_no_mi"},
            {"KIRO", "kiro_kiro_no_mi"}, {"SUBE", "sube_sube_no_mi"}, {"BANE", "bane_bane_no_mi"}, {"BOMU", "bomu_bomu_no_mi"},
            {"SHARI", "shari_shari_no_mi"}, {"BERI", "beri_beri_no_mi"}, {"KUKU", "kuku_kuku_no_mi"}, {"FUKU", "fuku_fuku_no_mi"},
            {"SORU", "soru_soru_no_mi"}};
        int w = 300;
        int h = 150;
        for (int f = 0; f < fruits.length; f++) {
            @SuppressWarnings("unchecked")
            String name = (String) ((java.util.Map<String, Object>) com.hexhaki.piece.fleet.MiniJson.parse(lang)).get("item.hexhaki." + fruits[f][1]);
            com.hexhaki.piece.FruitLore.Lore lore = com.hexhaki.piece.FruitLore.of(fruits[f][0]);
            java.util.List<String> lines = new java.util.ArrayList<>();
            lines.add(name);
            lines.add((fruits[f][0].equals("NIKA") ? com.hexhaki.piece.FruitRanks.NIKA
                : com.hexhaki.piece.FruitRanks.of(com.hexhaki.fruit.Fruit.valueOf(fruits[f][0]))).line());
            lines.add(com.hexhaki.piece.FruitLore.kindLine(lore));
            for (String l : com.hexhaki.piece.FruitLore.lines(lore)) {
                lines.add("\u00A77\u00A7o" + l);
            }
            String file = fruits[f][1].equals("nika_fruit") ? "Hito_Hito_No_Mi.png"
                : fruits[f][1].equals("tori_tori_no_mi") ? "tori_tori_no_mi_model_phoenix.png" : fruits[f][1].equals("uo_uo_no_mi")
                ? "uo_uo_no_mi_model_seiryu.png" : fruits[f][1] + ".png";
            java.awt.image.BufferedImage logo = null;
            try (java.util.zip.ZipFile zip = new java.util.zip.ZipFile("input/rework/REWORK.zip")) {
                java.util.zip.ZipEntry e = zip.getEntry("New_Item_Logos/" + file);
                if (e != null) {
                    logo = javax.imageio.ImageIO.read(zip.getInputStream(e));
                }
            }
            final java.awt.image.BufferedImage icon = logo;
            save(dir, "tooltip-" + fruits[f][0].toLowerCase(), w, h, c -> {
                c.fill(0, 0, w, h, 0xFF8B8B8B);
                // the slot and its icon (GUI scale 2: 32 pixels), as the inventory draws it
                c.fill(8, 8, 44, 44, 0xFF373737);
                c.fill(10, 10, 44, 44, 0xFFFFFFFF);
                c.fill(10, 10, 42, 42, 0xFF8B8B8B);
                if (icon != null) {
                    for (int y = 0; y < 32; y++) {
                        for (int x = 0; x < 32; x++) {
                            int argb = icon.getRGB(x * icon.getWidth() / 32, y * icon.getHeight() / 32);
                            if ((argb >>> 24) > 16) {
                                c.fill(10 + x, 10 + y, 11 + x, 11 + y, argb | 0xFF000000);
                            }
                        }
                    }
                }
                int tw = 0;
                for (String l : lines) {
                    tw = Math.max(tw, c.width(l.replaceAll("\u00A7.", "")) + 6);
                }
                int x0 = 52;
                int y0 = 14;
                int th = 10 * lines.size() + 4;
                c.fill(x0 - 3, y0 - 4, x0 + tw + 3, y0 + th, 0xF0100010);
                c.fill(x0 - 2, y0 - 3, x0 + tw + 2, y0 - 2, 0x505000FF);
                c.fill(x0 - 2, y0 + th - 2, x0 + tw + 2, y0 + th - 1, 0x5028007F);
                c.fill(x0 - 2, y0 - 3, x0 - 1, y0 + th - 1, 0x505000FF);
                c.fill(x0 + tw + 1, y0 - 3, x0 + tw + 2, y0 + th - 1, 0x505000FF);
                for (int i = 0; i < lines.size(); i++) {
                    formatted(c, lines.get(i), x0, y0 + i * 10 + (i > 0 ? 2 : 0), 0xFFFFFFFF);
                }
            });
        }
    }

    /** 6.7.1: a player's second-page lines as client/AbilityHud builds them with no style: eight empty, the ninth Kingbreaker. */
    static java.util.List<String> bare(boolean king) {
        java.util.List<String> moves = new java.util.ArrayList<>(java.util.Collections.nCopies(8, ""));
        moves.add(king ? "Kingbreaker" : "");
        return moves;
    }

    /** 2.2.2: the one abilities panel on the left (HexGhoul's), in each preset, at the game's scale over a scene and a chat. */
    static void huds(String dir) throws Exception {
        // 2.2.2: the one abilities panel on the left (HexGhoul's), in each mode, at the game's scale over a scene and a chat
        // 5.5.2: the default keys (Z X C V B N M; G, H, J; R; P)
        java.util.Map<String, String> keys = java.util.Map.ofEntries(java.util.Map.entry("attack", "LMB"), java.util.Map.entry("use", "RMB"),
            java.util.Map.entry("special_a", "Z"), java.util.Map.entry("special_b", "X"), java.util.Map.entry("extra_c", "C"),
            java.util.Map.entry("extra_v", "V"), java.util.Map.entry("extra_b", "B"), java.util.Map.entry("extra_n", "N"),
            java.util.Map.entry("toggle", "R"), java.util.Map.entry("armament", "J"), java.util.Map.entry("observation", "H"),
            java.util.Map.entry("conqueror", "G"), java.util.Map.entry("menu", "P"), java.util.Map.entry("second", "Alt"),
            java.util.Map.entry("extra_m", "M"));
        java.util.Map<String, String> locked = new java.util.HashMap<>(keys);
        locked.remove("toggle");
        java.util.List<com.hexhaki.piece.ui.AbilityPanel.Move> haki = java.util.List.of(
            new com.hexhaki.piece.ui.AbilityPanel.Move("G", "King's Awakening (tap / hold)", "", 0, 0)); // WiFi Haki is the blade's N
        java.util.List<com.hexhaki.piece.ui.AbilityPanel.Move> pika = java.util.List.of(
            new com.hexhaki.piece.ui.AbilityPanel.Move("Z", "Yata no Kagami", "", 0, 0), new com.hexhaki.piece.ui.AbilityPanel.Move("X", "Light Beam", "", 34, 60),
            new com.hexhaki.piece.ui.AbilityPanel.Move("C", "Light Speed Kick", "", 0, 0), new com.hexhaki.piece.ui.AbilityPanel.Move("V", "Yasakani", "", 0, 0),
            new com.hexhaki.piece.ui.AbilityPanel.Move("B", "Amaterasu", "650", 0, 0));
        Object[][] huds = {
            // 6.7.2: one board, the fruit's moves first, then every other ability gained; without a fruit the Abilities' own
            {"No fruit, nothing gained yet", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), true,
                bare(false), null, null, 0, false, java.util.List.of(), true, false, false, false, haki, 82, 100)},
            {"No fruit, katana sheathed, Kingbreaker", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), true,
                bare(true), "sheathed", null, 0, false, java.util.List.of(), true, false, false, false, haki, 82, 100, true, false, false,
                "Silver Crane", 2)},
            // a blade fights only in the main hand: otherwise its lines are dim
            {"No fruit, katana not selected", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), true,
                bare(true), "not selected", null, 0, false, java.util.List.of(), true, false, false, false, haki, 82, 100)},
            {"Pika Pika alone", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                bare(false), null, "Pika Pika", 0xFFFFE070, true, pika, true, false, false, false, haki, 64, 100, false, false, true)},
            {"Pika Pika, blade drawn, Galaxy, Ryou", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                bare(true), "drawn", "Pika Pika", 0xFFFFE070, true, pika, true, true, true, true, haki, 41, 100, false, true, true,
                "Imperial Phoenix", 10)},
            // the modifier held: the keys reach the second page, the fruit's lines dim
            {"Pika Pika, Alt held", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), true,
                bare(true), "drawn", "Pika Pika", 0xFFFFE070, true, pika, true, true, false, false, haki, 64, 100, true, false, true,
                "Frostglass", 5)},
            // the powers off: R held brings them back
            {"A fruit with its powers off", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), true,
                bare(true), null, "Gomu Gomu", 0xFFF2F0E6, false, java.util.List.of(), true, false, false, false, haki, 64, 100)},
            // 2.7.5: the Uo moves on their keys (each by its ability, AbilityHud.kit via LogbookData.moveKey), human and dragon
            {"Uo Uo, human form", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                java.util.List.of(), null, "Uo Uo no Mi", 0xFF4FB7E8, true, java.util.List.of(
                    new com.hexhaki.piece.ui.AbilityPanel.Move("Z", "Dragon Form", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("X", "Air Pressure", "", 20, 60),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("C", "Blast Breath", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("V", "Wind Force", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("B", "Dragon Embers", "", 0, 0)), true, false, false, false, haki, 64, 100)},
            {"Uo Uo, dragon form", new com.hexhaki.piece.ui.AbilityPanel.Input(locked, "Bare Hands", FightingStyle.NONE.colour(), false,
                java.util.List.of(), null, "Uo Uo no Mi", 0xFF4FB7E8, true, java.util.List.of(
                    new com.hexhaki.piece.ui.AbilityPanel.Move("Z", "Dragon Form", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("LMB", "Dragon: Fire Breath", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("X", "Dragon: Blast Breath", "", 40, 100),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("C", "Dragon: Gigantic Bite", "", 0, 0)), false, false, false, false,
                java.util.List.of(), 64, 100)},
            // 3.2.3: the Nika fruit on Z X C V B N M (client/AbilityHud.gearKeys), white; untransformed, then Gear 5 with Haki on
            {"Gomu Gomu, untransformed", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                java.util.List.of(), null, "Gomu Gomu", 0xFFF2F0E6, true, java.util.List.of(
                    new com.hexhaki.piece.ui.AbilityPanel.Move("Z", "Gear 5", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("LMB", "Gum-Gum Pistol", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("X hold", "Gum-Gum Rocket", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("C hold", "Goof Ball", "Gear 5", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("V hold", "Gum-Gum Gatling", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("B hold", "Gum-Gum Gigante", "Gear 5", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("N hold", "Gum-Gum Coil Spring", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("M hold", "Gum-Gum Rubber World", "Gear 5", 0, 0)), true, false, false, false,
                java.util.List.of(), 64, 100)},
            {"Gear 5, Armament on, Kingbreaker", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                bare(true), null, "Gear 5", 0xFFF2F0E6, true, java.util.List.of(
                    new com.hexhaki.piece.ui.AbilityPanel.Move("Z", "Gear 5 (end)", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("LMB", "Dawn Pistol", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("X", "Gum-Gum Star Gun", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("C", "Dawn Whip", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("V hold", "Gum-Gum Gatling", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("B hold", "Bajrang Gun", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("N hold", "Lightning Lance", "", 0, 0),
                    new com.hexhaki.piece.ui.AbilityPanel.Move("M hold", "Gum-Gum Rubber World", "", 0, 0)), true, true, false, false,
                java.util.List.of(), 64, 100)},
            // 3.3.4: the Noro Noro no Mi, its rows from NoroKit.MOVES as client/AbilityHud.kit makes them (the key in its brackets, a
            // passive "-"), the Mirror recharging
            {"Noro Noro no Mi", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                java.util.List.of(), null, "Noro Noro no Mi", 0xFF000000 | com.hexhaki.fruit.Fruit.NORO.colour, true, kitRows(
                    com.hexhaki.piece.server.NoroKit.MOVES, "noro_mirror"), true, false, false, false, haki, 64, 100)},
            // 3.3.6: the Horo Horo no Mi, its rows from HoroKit.MOVES, the Toku Hollow recharging
            {"Horo Horo no Mi", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                java.util.List.of(), null, "Horo Horo no Mi", 0xFF000000 | com.hexhaki.fruit.Fruit.HORO.colour, true, kitRows(
                    com.hexhaki.piece.server.HoroKit.MOVES, "horo_toku"), true, false, false, false, haki, 64, 100)},
            // 3.3.7: the Ito Ito no Mi, its rows from ItoKit.MOVES (M the Awakening, two passives), the Birdcage recharging
            {"Ito Ito no Mi", new com.hexhaki.piece.ui.AbilityPanel.Input(keys, "Bare Hands", FightingStyle.NONE.colour(), false,
                java.util.List.of(), null, "Ito Ito no Mi", 0xFF000000 | com.hexhaki.fruit.Fruit.ITO.colour, true, kitRows(
                    com.hexhaki.piece.server.ItoKit.MOVES, "ito_cage"), true, false, false, false, haki, 64, 100)}};
        for (int i = 0; i < huds.length; i++) {
            com.hexhaki.piece.ui.AbilityPanel.Input input = (com.hexhaki.piece.ui.AbilityPanel.Input)huds[i][1];
            String label = (String)huds[i][0];
            // drawn at the GUI scale 2 most screens use, so the text reads as it does in game
            save(dir, "hud-" + i, 427 * 2, 240 * 2, c -> {
                c.scale(2.0F);
                c.gradient(0, 0, 427, 150, 0xFF7FA8D8, 0xFFB9D3EE);
                c.gradient(0, 150, 427, 240, 0xFF5E8A48, 0xFF3F6A2E);
                c.fill(0, 158, 200, 180, 0x80000000);
                c.text("<Brina> where did he go", 2, 160, 0xFFFFFFFF, true);
                c.text("<Buggy> behind you", 2, 170, 0xFFFFFFFF, true);
                c.fill(123, 218, 305, 240, 0xFF3A3A3A);
                c.text(label, 4, 4, 0xFF101010, false);
                com.hexhaki.piece.ui.AbilityHudView.Layout l = com.hexhaki.piece.ui.AbilityHudView.layout(c, com.hexhaki.piece.ui.AbilityPanel.of(input));
                com.hexhaki.piece.ui.AbilityHudView.draw(c, l, 2, 240 - 40 - 90 - 4, com.hexhaki.piece.ui.AbilityHudView.SCALE);
            });
        }
    }

    /**
     * 5.5.4 (the hull collection): the shipwright's menu's Shape tab (filled as client/fleet/ShipyardScreen fills it): her hull shapes,
     * one tried on her, a Refit hovered; a flagship and a starter, a big screen and a small one.
     */
    static void shapes(String dir) throws Exception {
        java.util.Map<String, Integer> bag = java.util.Map.of(com.hexhaki.piece.fleet.Shipwright.PLANKS, 64, com.hexhaki.piece.fleet.Shipwright.IRON, 10);
        java.util.function.ToIntFunction<String> have = m -> bag.getOrDefault(m, 0);
        Object[][] shots = {
            {"shipyard-shape-wyrm", "vermilion_wyrm", "icebreaker", 0, "reshape:0", 640, 360},
            {"shipyard-shape-sloop", "cinderfin_sloop", "standard", 1, "shape:1", 640, 360},
            {"shipyard-shape-small", "pirate_brig", "deep_v", 1, "reshape:1", 427, 240},
            {"shipyard-ships-brig", "pirate_brig", "standard", 1, "convert:1", 640, 360},
            {"shipyard-ships-clover", "clover", "standard", 2, "convert:2", 640, 360},
            {"shipyard-ships-wyrm", "vermilion_wyrm", "standard", 0, "ship:1", 640, 360},
            {"shipyard-ships-small", "pirate_brig", "standard", 0, "convert:0", 427, 240},
        };
        for (Object[] shot : shots) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get((String) shot[1]);
            com.hexhaki.piece.ui.ShipyardView.State state = new com.hexhaki.piece.ui.ShipyardView.State();
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, "working", java.util.Set.of(), java.util.Map.of(), 0.8F, false, false, false, have,
                com.hexhaki.piece.fleet.ShipLook.originalPaint(bare), com.hexhaki.piece.fleet.ShipLook.blankFlag(), "Black Pearl", atlas(bare.id),
                ATLAS_W, ATLAS_H);
            com.hexhaki.piece.ui.ShipyardView.fillShips(state, bare, have);
            com.hexhaki.piece.ui.ShipyardView.fillShapes(state, bare, (String) shot[2], have);
            state.tab = ((String) shot[0]).contains("-ships-") ? com.hexhaki.piece.ui.ShipyardView.SHIPS : com.hexhaki.piece.ui.ShipyardView.STYLE;
            state.style = com.hexhaki.piece.ui.ShipyardView.SHAPE;
            state.shapeTrial = (Integer) shot[3];
            state.shipTrial = (Integer) shot[3];
            state.jobs.add(new com.hexhaki.piece.fleet.Workshop.Job(com.hexhaki.piece.fleet.Workshop.FURNITURE, "sea_chest", 200, 400));
            int w = (Integer) shot[5];
            int h = (Integer) shot[6];
            CreationView.Layout layout = CreationView.Layout.of(w, h);
            // (the shipwright's word on the last press: refused aboard the sloop and the brig, done aboard the wyrm)
            boolean done = shot[0].equals("shipyard-shape-wyrm");
            state.word.say(done ? "Her hull refitted: Twin-keel coaster" : "Her cedar sea chest has no room in that hull: take it up first", !done, 0.0);
            state.clock = 1.0;
            save(dir, (String) shot[0], w, h, c -> {
                world(c, w, h); // (the world, her ship in the shape tried, shows beside the docked menu)
                com.hexhaki.piece.ui.ShipyardView.draw(c, layout, state, (String) shot[4], 6.5);
            });
        }
    }

    /** 5.5.7: the Progression rules: the log's Masteries page (an attribute picked, Fruit's keys, none) and the health bar. */
    /** 5.6.2: a legendary boss's intro (the letterbox, "LEGENDARY", its name) at three moments, and the bosses' bars, over a stormy sea. */
    /** The Hoard's bar over day and night: empty, filling, full, awake. */
    static void hoard(String dir) throws Exception {
        Object[][] states = {{0.0, 0.0, 0}, {0.18, 0.0, 0}, {0.64, 0.0, 0}, {1.0, 0.0, 0}, {1.0, 0.72, 43}, {1.0, 0.1, 6}};
        save(dir, "hoard", 190, 132, 4, c -> {
            c.gradient(0, 0, 95, 132, 0xFF7FB2E5, 0xFF6F9A4B);
            c.gradient(95, 0, 190, 132, 0xFF101522, 0xFF1D2618);
            for (int i = 0; i < states.length * 2; i++) {
                Object[] s = states[i % states.length];
                com.hexhaki.piece.ui.HoardView.draw(c, 10 + 95 * (i / states.length), 3 + 21 * (i % states.length), (Double) s[0], (Double) s[1], (Integer) s[2], "M", 40.0 + 7 * i);
            }
        });
    }

    /** In the darkness up to the knees, the chest and the eyes, as one's own eyes see it, and from behind. */
    static void mire(String dir) throws Exception {
        Object[][] states = {{"mire-knees", 0.25, true}, {"mire-chest", 0.6, true}, {"mire-eyes", 0.9, true}, {"mire-behind", 0.6, false}};
        for (Object[] s : states) {
            save(dir, (String) s[0], 427, 240, c -> {
                c.gradient(0, 0, 427, 120, 0xFF7FB2E5, 0xFFB9D5EE);
                c.gradient(0, 120, 427, 240, 0xFF7FA856, 0xFF5E8340);
                com.hexhaki.piece.ui.MireView.draw(c, 427, 240, (Double) s[1], (Boolean) s[2], "SPACE", 0.4, 57.0);
            });
        }
    }

    static void bosses(String dir) throws Exception {
        double len = com.hexhaki.piece.boss.BossRules.INTRO / 20.0;
        Object[][] intros = {{"intro-kraken-in", "KRAKEN", "Terror of the Deep", 0.35}, {"intro-kraken", "KRAKEN", "Terror of the Deep", 2.5},
            {"intro-dragon", "PYRRHAX", "the Crimson Tyrant", 2.5}};
        for (Object[] i : intros) {
            save(dir, (String) i[0], 427, 240, c -> {
                c.gradient(0, 0, 427, 240, 0xFF3A4A5E, 0xFF15202C);
                c.fill(0, 150, 427, 240, 0xFF1C3448);
                com.hexhaki.piece.ui.BossIntroView.draw(c, 427, 240, (String) i[1], (String) i[2], (Double) i[3], len);
            });
        }
        java.util.List<com.hexhaki.piece.ui.BossBarView.Bar> tentacles = new java.util.ArrayList<>();
        double[] left = {1.0, 0.7, 0.0, 0.42, 1.0, 0.0, 0.15, 0.9};
        for (int k = 0; k < 8; k++) {
            if (left[k] > 0.0) {
                tentacles.add(new com.hexhaki.piece.ui.BossBarView.Bar("Tentacle", 1700 * left[k], 1700, k));
            }
        }
        // 5.6.7: the tentacles one at a time: three beaten, the fourth up, the rest to rise
        java.util.List<com.hexhaki.piece.ui.BossBarView.Bar> oneByOne = java.util.List.of(
            new com.hexhaki.piece.ui.BossBarView.Bar("KRAKEN", 3, 8, com.hexhaki.piece.ui.BossBarView.HIDDEN),
            new com.hexhaki.piece.ui.BossBarView.Bar("Tentacle", 1700 * 0.62, 1700, 3));
        Object[][] bars = {{"bars-tentacles", tentacles}, {"bars-one-by-one", oneByOne},
            {"bars-kraken", java.util.List.of(new com.hexhaki.piece.ui.BossBarView.Bar("KRAKEN", 4213, 6000, -1))},
            {"bars-dragon", java.util.List.of(new com.hexhaki.piece.ui.BossBarView.Bar("PYRRHAX, THE CRIMSON TYRANT", 8902, 12000, -1))}};
        for (Object[] b : bars) {
            @SuppressWarnings("unchecked")
            java.util.List<com.hexhaki.piece.ui.BossBarView.Bar> list = (java.util.List<com.hexhaki.piece.ui.BossBarView.Bar>) b[1];
            save(dir, (String) b[0], 427, 90, c -> {
                c.gradient(0, 0, 427, 90, 0xFF6A88B0, 0xFF1C3A5A);
                com.hexhaki.piece.ui.BossBarView.draw(c, 427, 22, list);
            });
        }
    }

    /** The chart with the old world's places found and marks of the player's own, each card, and the album over it. */
    static void finds(String dir, java.util.List<com.hexhaki.piece.island.Isle> isles) throws Exception {
        java.util.Random r = new java.util.Random(4);
        java.util.List<com.hexhaki.piece.island.Chart.Place> places = new java.util.ArrayList<>();
        com.hexhaki.piece.ruin.Find[] all = com.hexhaki.piece.ruin.Find.values();
        com.hexhaki.piece.island.Isle home = isles.get(9);
        for (int k = 0; k < 26; k++) {
            com.hexhaki.piece.island.Isle i = isles.get(k < 9 ? 9 : r.nextInt(isles.size()));
            double a = r.nextDouble() * 6.28;
            double d = com.hexhaki.piece.world.IslandField.coast(i.shape(), a) * (0.25 + 0.6 * r.nextDouble());
            places.add(new com.hexhaki.piece.island.Chart.Place(k == 0 ? com.hexhaki.piece.ruin.Find.SKULL : k == 1 ? com.hexhaki.piece.ruin.Find.STONE : all[r.nextInt(all.length)],
                (int) (i.x() + Math.cos(a) * d), 70, (int) (i.z() + Math.sin(a) * d), i.id()));
        }
        com.hexhaki.piece.island.Chart.places(places, true);
        java.util.List<com.hexhaki.piece.island.Marks.Mark> marks = java.util.List.of(new com.hexhaki.piece.island.Marks.Mark(1, home.x() - 90, home.z() + 60, 1, "Chest under the arch"),
            new com.hexhaki.piece.island.Marks.Mark(2, home.x() + 130, home.z() + 190, 5, ""), new com.hexhaki.piece.island.Marks.Mark(3, isles.get(10).x(), isles.get(10).z(), 8, "Sealed door, sun key"),
            new com.hexhaki.piece.island.Marks.Mark(4, home.x() - 900, home.z() - 300, 2, "Kraken got me here"));
        String skull = places.get(0).target();
        Object[][] shots = {{"finds-chart", 13.0, "chart:sea", 640, 360, "", "m3"}, {"finds-near", 2.6, "", 640, 360, "", "m1"}, {"finds-peek", 6.0, "chart:place:" + skull, 640, 360, "", ""},
            {"finds-place", 6.0, "chart:follow", 640, 360, "place", ""}, {"finds-mark", 6.0, "chart:sign:3", 640, 360, "mark", "m1"}, {"finds-name", 6.0, "", 427, 240, "name", ""},
            {"finds-small", 6.0, "", 427, 240, "place", skull}, {"finds-isle", 9.0, "", 427, 240, "isle", ""}, {"album", 9.0, "finds:pick:temple", 640, 360, "album", ""},
            {"album-none", 9.0, "", 640, 360, "album-none", ""}, {"album-small", 9.0, "", 427, 240, "album", ""}, {"album-large", 9.0, "", 960, 540, "album", ""}};
        for (Object[] shot : shots) {
            com.hexhaki.piece.island.Chart.set(isles, true);
            com.hexhaki.piece.island.Chart.here = true;
            com.hexhaki.piece.island.Chart.x = home.x() + 220;
            com.hexhaki.piece.island.Chart.z = home.z() + 260;
            com.hexhaki.piece.island.Chart.yaw = 145.0F;
            com.hexhaki.piece.island.Chart.marks(marks, (String) shot[6]);
            LogbookView.State state = new LogbookView.State(LogbookView.MAP);
            state.chartScale = (Double) shot[1];
            state.chartX = home.x() + 60;
            state.chartZ = home.z() + 60;
            String how = (String) shot[5];
            state.placePick = how.equals("place") ? skull : null;
            state.markPick = how.equals("mark") ? (Integer) 1 : how.equals("name") ? (Integer) 2 : null;
            state.naming = how.equals("name");
            state.markTyped = "Where she waits";
            state.chartPick = how.equals("isle") ? (Long) home.id() : null;
            state.finds = how.startsWith("album");
            state.findPick = how.equals("album-none") ? com.hexhaki.piece.ruin.Find.LAUGH : com.hexhaki.piece.ruin.Find.SKULL;
            int w = (Integer) shot[3];
            int h = (Integer) shot[4];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h, LogbookView.MAP);
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, LogbookView.sample(0, false), state, (String) shot[2], 7.2));
        }
        com.hexhaki.piece.island.Chart.marks(java.util.List.of(), "");
        com.hexhaki.piece.island.Chart.places(java.util.List.of(), true);
        com.hexhaki.piece.island.Chart.Goal to = new com.hexhaki.piece.island.Chart.Goal("Skull Mountain", com.hexhaki.piece.chat.Glyph.STAR, 0xFFF0CF7E, 0, 0, 0);
        double[][] ways = {{0.05, 0.1, 1}, {0.55, 0.3, 1}, {1.7, 0.1, 1}, {-0.4, 0.0, -1}};
        for (int k = 0; k < ways.length; k++) {
            double[] at = ways[k];
            int far = k == 1 ? 12_840 : 640;
            save(dir, "guide-" + k, 427, 240, c -> {
                c.gradient(0, 0, 427, 130, 0xFF86B4E0, 0xFFBFD8EA);
                c.gradient(0, 130, 427, 240, 0xFF3A7AA8, 0xFF245A84);
                c.fill(210, 120, 217, 121, 0xC0FFFFFF);
                c.fill(213, 117, 214, 124, 0xC0FFFFFF);
                com.hexhaki.piece.ui.GuideView.draw(c, 427, 240, to, far, at, 0.4);
            });
        }
    }

    /** The alerts at moments of their life over a bright sea, and the XP line over the health bar. */
    static void alerts(String dir) throws Exception {
        com.hexhaki.piece.ui.AlertView.Alert level = new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.LEVEL, "",
            "LEVEL 24", "+1 point to spend", "New quest: A Name on the Sea");
        com.hexhaki.piece.ui.AlertView.Alert isle = new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.ISLAND,
            "DISCOVERED", "Coral Hollow", "Nobody's land yet", "");
        Object[][] shots = {{"alert-level-a", level, 0.12}, {"alert-level-b", level, 0.3}, {"alert-level-c", level, 0.7}, {"alert-level-d", level, 1.4},
            {"alert-level-e", level, 3.1}, {"alert-island", isle, 1.2},
            {"alert-sea", new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.SEA, "ENTERING", "New World",
                "Only the strongest survive here", "Level 250 or higher advised"), 1.2},
            {"alert-find", new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.ISLAND, "DISCOVERED",
                com.hexhaki.piece.ruin.Find.TEMPLE.label, com.hexhaki.piece.ruin.Find.TEMPLE.said, "Windmill Island"), 1.6},
            {"alert-legend", new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.LEGEND, "", "Kraken sighted",
                "640 blocks north-east", "On the map for 10 minutes"), 1.2}};
        for (Object[] shot : shots) {
            save(dir, (String) shot[0], 427, 130, 3, c -> {
                c.gradient(0, 0, 427, 90, 0xFF86B4E0, 0xFFBFD8EA);
                c.gradient(0, 90, 427, 130, 0xFF3A7AA8, 0xFF245A84);
                com.hexhaki.piece.ui.AlertView.draw(c, 427, 240, (com.hexhaki.piece.ui.AlertView.Alert) shot[1], (Double) shot[2]);
            });
        }
        save(dir, "xp", 120, 40, 4, c -> {
            c.fill(0, 0, 120, 40, 0xFF5E8A4A);
            com.hexhaki.piece.ui.XpView.draw(c, 10, 24, 135, 0.3, 0.55, 0.8);
            com.hexhaki.piece.ui.HealthBarView.draw(c, 10, 26, 34F, 40F, 0F, 24, 0, 0.0, 0.0);
        });
        // Hexes gained and paid, over where the food bar is (its row drawn as a plain strip)
        save(dir, "hexes-line", 120, 70, 4, c -> {
            c.fill(0, 0, 120, 70, 0xFF5E8A4A);
            c.fill(29, 24, 110, 33, 0xFF6B4A2A);
            c.fill(29, 56, 110, 65, 0xFF6B4A2A);
            com.hexhaki.piece.ui.HexView.draw(c, 110, 21, 312, 4_174, 0.6);
            com.hexhaki.piece.ui.HexView.draw(c, 110, 53, -1_600, 1_248_250, 0.6);
        });
    }

    /** The log's Quests page (its three lists, two sizes), a town's quest board, the quests on the screen and a vault's clock. */
    static void quests(String dir) throws Exception {
        new File(dir).mkdirs();
        int hand = com.hexhaki.piece.ui.QuestsView.HAND;
        int training = com.hexhaki.piece.ui.QuestsView.TRAINING;
        int life = com.hexhaki.piece.ui.QuestsView.MILESTONES;
        Object[][] quests = {
            // name, filter, list, picked, hover, w, h
            {"quests-guide", -1, hand, "", "qtrack:lt_islands_25", 640, 360},
            {"quests-all", -1, hand, "fq_dust", "qdrop:fq_dust", 640, 360},
            {"quests-training", -1, training, "pq_armament_2", "", 640, 360},
            {"quests-ready", -1, training, "pq_observation_1", "qboard", 640, 360},
            {"quests-locked", -1, training, "pq_ryou_1", "quest:pq_ryou_2", 640, 360},
            {"quests-life", -1, life, "lt_sink_100", "", 640, 360},
            {"quests-done", -1, life, "lt_first_ship", "", 640, 360},
            {"quests-family", com.hexhaki.piece.quest.QuestDef.Category.FAMILY.ordinal(), life, "rf_marry", "qfilter:6", 640, 360},
            {"quests-faction", -1, hand, "fq_raid", "", 640, 360},
            {"quests-small", -1, hand, "fq_raid", "", 427, 240},
            {"quests-small-training", -1, training, "pq_ryou_1", "", 427, 240},
            {"quests-small-life", -1, life, "lt_foods_50", "", 427, 240},
            {"quests-big", -1, hand, "daily_old_chest", "", 960, 540}};
        com.hexhaki.piece.ui.QuestsView.received(com.hexhaki.piece.ui.QuestsView.sample(), 14_760L, 86_760L, 52, System.currentTimeMillis());
        com.hexhaki.piece.ui.QuestsView.near = new com.hexhaki.piece.network.S2CQuests.Near("Coral Hollow", 1_060, -1_480);
        com.hexhaki.piece.ui.EventInfo.hereX = 820.0;
        com.hexhaki.piece.ui.EventInfo.hereZ = -1240.0;
        for (Object[] shot : quests) {
            LogbookView.Data data = LogbookView.sample(0, false);
            LogbookView.State state = new LogbookView.State(LogbookView.QUESTS);
            state.questFilter = (Integer) shot[1];
            state.questList = (Integer) shot[2];
            state.questPick = (String) shot[3];
            int w = (Integer) shot[5];
            int h = (Integer) shot[6];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h);
            // the list scrolled so the picked quest is in sight
            java.util.List<com.hexhaki.piece.ui.QuestsView.Row> rows = com.hexhaki.piece.ui.QuestsView.rows(com.hexhaki.piece.ui.QuestsView.latest, state);
            for (int i = 0, head = 0; i < rows.size(); i++) {
                head = rows.get(i).line() == null ? i : head;
                if (rows.get(i).line() != null && rows.get(i).line().id().equals(state.questPick) && i > 5) {
                    state.scroll = Math.min(Math.max(head, i - 3), com.hexhaki.piece.ui.QuestsView.maxScroll(layout, rows, state.questList));
                }
            }
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, data, state, (String) shot[4], 7.2));
        }
        com.hexhaki.piece.ui.BoardView.Told told = com.hexhaki.piece.ui.BoardView.sample();
        com.hexhaki.piece.ui.BoardView.Told full = new com.hexhaki.piece.ui.BoardView.Told(told.town(), told.papers(), com.hexhaki.piece.quest.Board.CARRY, 900L, 95_400L, 130, told.at());
        Object[][] boards = {{"board-jobs", 0, "", "", 640, 360, told}, {"board-contracts", 1, "", "take:x", 640, 360, told}, {"board-training", 2, "", "sign:0", 640, 360, told},
            {"board-small", 0, "", "", 427, 240, told}, {"board-small-contracts", 1, "", "", 427, 240, full}, {"board-big", 1, "", "", 960, 540, told}};
        for (Object[] shot : boards) {
            com.hexhaki.piece.ui.BoardView.State state = new com.hexhaki.piece.ui.BoardView.State();
            state.sign = (Integer) shot[1];
            state.pick = (String) shot[2];
            int w = (Integer) shot[4];
            int h = (Integer) shot[5];
            save(dir, (String) shot[0], w, h, c -> {
                c.gradient(0, 0, w, h, 0xFF7FA6C8, 0xFF5E7A4A);
                com.hexhaki.piece.ui.BoardView.draw(c, w, h, (com.hexhaki.piece.ui.BoardView.Told) shot[6], state, (String) shot[3], System.currentTimeMillis());
            });
        }
        save(dir, "quest-screen", 427, 240, c -> {
            c.gradient(0, 0, 427, 240, 0xFF6A88B0, 0xFF1C3A5A);
            com.hexhaki.piece.ui.QuestHudView.draw(c, 427, 240, com.hexhaki.piece.ui.QuestsView.sample());
            com.hexhaki.piece.ui.AlertView.draw(c, 427, 240, new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.QUEST, "CONTRACT DONE", "Raid the Marines",
                "2,718 XP, 1,500 Hexes", ""), 1.3);
        });
        save(dir, "bounty-screen", 427, 240, c -> {
            c.gradient(0, 0, 427, 240, 0xFF6A88B0, 0xFF1C3A5A);
            com.hexhaki.piece.ui.AlertView.draw(c, 427, 240, new com.hexhaki.piece.ui.AlertView.Alert(com.hexhaki.piece.ui.AlertView.Kind.BOUNTY, "BOUNTY COLLECTED", "Marlow",
                "84,000,000 on their head", "+4,200 Hexes"), 1.3);
        });
    }

    /** The Legend page: its four lists, won and not, at two sizes. */
    /** Titles over names as they stand in the world, by night and by day: one picture, or a clip of {@code frames} a tenth of a second apart. */
    static void titles(String out, int frames) throws Exception {
        String[][] all = {{"Emperor of the Sea", "HexB1t"}, {"King of Kings", "Marlow"}, {"Army of One", "Ines"}, {"Dreadwalker", "Rook"}, {"Dragonslayer", "HexB1t"}, {"Treasure Hunter", "Sable"},
            {"Cartographer", "Bram"}, {"Haki Master", "Odette"}, {"Old Salt", "Finn"}, {"Captain", "Wren"}};
        for (int f = 0; f < frames; f++) {
            int w = 460;
            int h = all.length / 2 * 44 + 10;
            BufferedImage img = new BufferedImage(w * 3, h * 3, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            g.scale(3, 3);
            g.setFont(new java.awt.Font("SansSerif", java.awt.Font.PLAIN, 9));
            ImageCanvas c = new ImageCanvas(g);
            c.gradient(0, 0, w, h / 2, 0xFF0B1024, 0xFF232B4A);
            c.gradient(0, h / 2, w, h, 0xFF7FB8E6, 0xFFDDEFF7);
            for (int i = 0; i < all.length; i++) {
                int cx = i % 2 * w / 2 + w / 4;
                int y = i / 2 * 44 + 32;
                double size = com.hexhaki.piece.legend.TitleArt.size(com.hexhaki.piece.legend.Titles.of(all[i][0]));
                c.title(all[i][0], cx, y - 11.4 - 8 * (size - 1), size, f * 0.1 + 0.6 + i * 0.35);
                int n = c.width(all[i][1]);
                c.fill(cx - n / 2 - 1, y - 1, cx + n / 2 + 1, y + 8, 0x40000000);
                c.centered(all[i][1], cx, y, 0xFFFFFFFF, false);
            }
            g.dispose();
            ImageIO.write(img, "png", new File(frames == 1 ? out : String.format("%s/f_%03d.png", out, f)));
        }
    }

    static void legend(String dir) throws Exception {
        com.hexhaki.piece.ui.LegendView.sample();
        Object[][] shots = {{"legend-titles", 0, -1, "legend:do", 640, 360, 7.2}, {"legend-title-far", 0, 9, "legend:row:3", 640, 360, 7.2}, {"legend-title-gold", 0, 24, "", 640, 360, 7.2},
            {"legend-aura", 1, -1, "", 640, 360, 7.2}, {"legend-aura-tyrant", 1, 5, "", 640, 360, 6.1}, {"legend-aura-moon", 1, 7, "", 640, 360, 6.1},
            {"legend-aura-buy", 1, 9, "legend:do", 640, 360, 6.1}, {"legend-head", 2, -1, "", 640, 360, 7.2}, {"legend-head-nebula", 2, 2, "", 640, 360, 7.2},
            {"legend-head-scorching", 2, 1, "", 640, 360, 7.2}, {"legend-head-bubbles", 2, 12, "", 640, 360, 7.2}, {"legend-head-small", 2, 19, "", 427, 240, 7.2},
            {"legend-jewels", 3, -1, "", 640, 360, 8.6}, {"legend-jewels-none", 3, 5, "legend:row:2", 640, 360, 6.4}, {"legend-jewels-small", 3, 2, "", 427, 240, 8.6},
            {"legend-jewels-pack", 3, 7, "legend:do", 640, 360, 8.6}, {"legend-jewels-pack-small", 3, 9, "", 427, 240, 8.6}, {"legend-trove", 3, 6, "legend:do", 640, 360, 8.6}, {"legend-trove-pack", 3, 11, "legend:do", 640, 360, 8.6}, {"legend-trove-small", 3, 6, "", 427, 240, 8.6},
            {"legend-dread", 4, -1, "", 640, 360, 7.2}, {"legend-dread-0", 4, 0, "", 640, 360, 7.2},
            {"legend-dread-5", 4, 5, "", 640, 360, 7.2}, {"legend-titles-small", 0, -1, "", 427, 240, 7.2}, {"legend-aura-small", 1, 12, "", 427, 240, 7.2},
            {"legend-dread-small", 4, 3, "", 427, 240, 7.2}, {"legend-dread-0-small", 4, 0, "", 427, 240, 7.2}, {"legend-big", 1, 12, "", 960, 540, 7.2}};
        for (Object[] shot : shots) {
            LogbookView.State state = new LogbookView.State(LogbookView.LEGEND);
            state.legendList = (Integer) shot[1];
            state.legendPick[state.legendList] = (Integer) shot[2];
            LogbookView.Layout layout = LogbookView.Layout.of((Integer) shot[4], (Integer) shot[5]);
            save(dir, (String) shot[0], (Integer) shot[4], (Integer) shot[5], c -> LogbookView.draw(c, layout, LogbookView.sample(0, false), state, (String) shot[3], (Double) shot[6]));
        }
    }

    static void masteries(String dir) throws Exception {
        new File(dir).mkdirs();
        Object[][] shots = {
            // name, picked, hover, free points (-1: the sample's), w, h
            {"masteries-strength", 0, "spend:1", -1, 640, 360},
            {"masteries-stamina", 1, "plus:1", -1, 640, 360},
            {"masteries-vitality", 2, "plus:2", -1, 640, 360},
            {"masteries-glance", -1, "attr:2", 0, 640, 360},
            {"masteries-mid", 3, "auto:3", -1, 480, 270},
            {"masteries-small", 0, "", -1, 427, 240},
            {"masteries-small-glance", -1, "", -1, 427, 240},
        };
        for (Object[] shot : shots) {
            LogbookView.Data base = LogbookView.sample(0, false);
            com.hexhaki.piece.ui.MasteriesView.Progress p = base.progress();
            if ((Integer) shot[3] >= 0) {
                int[] spent = p.spent().clone();
                spent[0] += p.free();
                p = new com.hexhaki.piece.ui.MasteriesView.Progress(p.level(), p.xp(), p.toNext(), spent, 0, p.locked(), p.focus());
            }
            LogbookView.Data data = new LogbookView.Data(base.name(), base.profile(), base.fruit(), base.powers(), base.slotKeys(), base.slotNames(),
                base.slotAbilities(), base.crew(), 0.0, p, base.quests(), base.haki(), base.shop());
            LogbookView.State state = new LogbookView.State(LogbookView.OVERVIEW);
            state.picked = (Integer) shot[1];
            int w = (Integer) shot[4];
            int h = (Integer) shot[5];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h);
            com.hexhaki.piece.wanted.MyPoster.waiting = (Integer) shot[3] >= 0 ? 0L : 45_000_000L; // (what waits for the next poster)
            com.hexhaki.piece.wanted.MyPoster.days = 3;
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, data, state, (String) shot[2], 7.2));
        }
        // the Bank page: a captain with savings, all or a thousand picked, a small screen, nothing owned yet
        java.util.List<com.hexhaki.piece.hexes.Account.Line> lines = new java.util.ArrayList<>();
        Object[][] did = {{450L, "Pirate Raid", 12}, {-75L, "Bought: Sea Living", 12}, {312L, "Found", 12}, {38L, "Thanks from Marta the Farmer", 11},
            {-1240L, "Dropped in defeat", 11}, {1600L, "Terror of the Seas", 10}, {925L, "Buried treasure", 9}, {-225L, "Bought: Deck Cannon Kit", 9},
            {64L, "Taken by force", 8}, {-100L, "Handed over", 7}, {5000L, "Found", 5}, {-1600L, "Bought: Devil Fruit Map", 4}};
        for (Object[] one : did) {
            lines.add(new com.hexhaki.piece.hexes.Account.Line((Long) one[0], (String) one[1], (Integer) one[2]));
        }
        Object[][] banks = {{"bank", 3862L, 48_250L, 4, "deposit", 640, 360, true}, {"bank-some", 3862L, 1_248_250L, 2, "withdraw", 640, 360, true},
            {"bank-small", 862L, 48_250L, 1, "hand", 427, 240, true}, {"bank-none", 0L, 0L, 4, "amount:1", 640, 360, false}};
        for (Object[] shot : banks) {
            com.hexhaki.piece.hexes.MyHexes.set((Long) shot[1], (Long) shot[2], 12, (Boolean) shot[7] ? lines : java.util.List.of(), true);
            LogbookView.State state = new LogbookView.State(LogbookView.BANK);
            state.amount = (Integer) shot[3];
            int w = (Integer) shot[5];
            int h = (Integer) shot[6];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h);
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, LogbookView.sample(0, false), state, (String) shot[4], 7.2));
        }
        com.hexhaki.piece.hexes.MyHexes.set(862L, 48_250L, 12, lines, true);
        market(dir);
        chart(dir);
        quests(dir);
        // 5.6.0: titles earned, one worn, and the Change button under the pointer
        com.hexhaki.piece.ui.QuestsView.titles(java.util.List.of("the Wayfarer", "Sea King's Bane", "the Sea Cook"), "Sea King's Bane");
        {
            LogbookView.Data data = LogbookView.sample(0, false);
            LogbookView.State state = new LogbookView.State(LogbookView.OVERVIEW);
            state.picked = -1;
            LogbookView.Layout layout = LogbookView.Layout.of(640, 360);
            save(dir, "masteries-titles", 640, 360, c -> LogbookView.draw(c, layout, data, state, "title", 7.2));
            // the fight for an island on the HUD, at each of its moments
            com.hexhaki.piece.network.S2CSiege[] fights = {
                new com.hexhaki.piece.network.S2CSiege(1, "Saltmarrow Island", 0, 0, 0, 8, true, 0, 0),
                new com.hexhaki.piece.network.S2CSiege(2, "Saltmarrow Island", 410, 2, 4, 0, true, 0, 0),
                new com.hexhaki.piece.network.S2CSiege(3, "Saltmarrow Island", 720, 3, 9, 0, false, 0, 0),
                new com.hexhaki.piece.network.S2CSiege(4, "Saltmarrow Island", 720, 3, 9, 41, false, 48, 0),
                new com.hexhaki.piece.network.S2CSiege(5, "Saltmarrow Island", 1000, 3, 2, 0, true, 0, 0)};
            for (int k = 0; k < fights.length; k++) {
                com.hexhaki.piece.network.S2CSiege fight = fights[k];
                int w = k == 3 ? 320 : 427;
                save(dir, "siege-" + k, w, 90, c -> {
                    c.gradient(0, 0, w, 90, 0xFF6FA8DC, 0xFF9CC5E8);
                    com.hexhaki.piece.ui.SiegeHudView.still(c, w, 22, fight);
                });
            }
            LogbookView.Layout small = LogbookView.Layout.of(427, 240);
            save(dir, "masteries-titles-small", 427, 240, c -> LogbookView.draw(c, small, data, state, "", 7.2));
        }
        legend(dir);
        com.hexhaki.piece.ui.QuestsView.titles(java.util.List.of(), "");
        // 5.6.1: the timed world event on the HUD (coming, on, over) over the tracked quests, and on the Quests tab
        long when = System.currentTimeMillis();
        Object[][] cards = {{"event-hud-coming", com.hexhaki.piece.ui.EventInfo.sample(com.hexhaki.piece.ui.EventInfo.COMING)},
            {"event-hud-on", com.hexhaki.piece.ui.EventInfo.sample(com.hexhaki.piece.ui.EventInfo.ON)},
            {"event-hud-over", new com.hexhaki.piece.ui.EventInfo(-1, 0, 0L, 0, 0, 0, 0, 0, 0, 0, 0, "", java.util.List.of(), java.util.List.of(),
                "The raiders were driven off! Top: Nami 240, HexB1t 120, Zoro 85")}};
        for (Object[] card : cards) {
            com.hexhaki.piece.ui.EventInfo info = (com.hexhaki.piece.ui.EventInfo) card[1];
            com.hexhaki.piece.ui.EventInfo.received(info, when);
            save(dir, (String) card[0], 427, 240, c -> {
                c.gradient(0, 0, 427, 240, 0xFF6A88B0, 0xFF1C3A5A);
                com.hexhaki.piece.ui.QuestHudView.draw(c, 427, 240, com.hexhaki.piece.ui.QuestsView.sample(), info, when, 820.0, -1240.0);
            });
        }
        com.hexhaki.piece.ui.EventInfo.received(com.hexhaki.piece.ui.EventInfo.sample(com.hexhaki.piece.ui.EventInfo.ON), when);
        com.hexhaki.piece.ui.EventInfo.hereX = 820.0;
        com.hexhaki.piece.ui.EventInfo.hereZ = -1240.0;
        {
            LogbookView.Data data = LogbookView.sample(0, false);
            LogbookView.State state = new LogbookView.State(LogbookView.QUESTS);
            state.questPick = com.hexhaki.piece.ui.QuestsView.EVENT;
            LogbookView.Layout layout = LogbookView.Layout.of(640, 360);
            save(dir, "quests-event", 640, 360, c -> LogbookView.draw(c, layout, data, state, "", 7.2));
            LogbookView.Layout small = LogbookView.Layout.of(427, 240);
            save(dir, "quests-event-small", 427, 240, c -> LogbookView.draw(c, small, data, state, "", 7.2));
        }
        com.hexhaki.piece.ui.EventInfo.received(com.hexhaki.piece.ui.EventInfo.EMPTY, when);
        // the time a vault gives: just opened, half way, its last minute
        save(dir, "vault-clock", 427, 240, c -> {
            c.gradient(0, 0, 427, 240, 0xFF2A2620, 0xFF100E14);
            com.hexhaki.piece.ui.VaultClockView.draw(c, 427, 14, 0, 23_300.0, 0L);
            com.hexhaki.piece.ui.VaultClockView.draw(c, 427, 74, 1, 11_000.0, 0L);
            com.hexhaki.piece.ui.VaultClockView.draw(c, 427, 134, 2, 840.0, 250L);
        });
        // 5.5.8: the tracked quests on the HUD, over a dusk sea
        save(dir, "quest-hud", 427, 240, c -> {
            c.gradient(0, 0, 427, 240, 0xFF6A88B0, 0xFF1C3A5A);
            com.hexhaki.piece.ui.QuestHudView.draw(c, 427, 240, com.hexhaki.piece.ui.QuestsView.sample());
        });
        // the health bar over a hotbar's width, in its states (GUI pixels, scaled up)
        Object[][] bars = {{"full", 40F, 40F, 0F, 23, 0, 0.0}, {"hurt", 31F, 60F, 0F, 23, 0, 0.8}, {"low", 8F, 44F, 0F, 12, 0, 0.0},
            {"poison", 22F, 40F, 0F, 9, 1, 0.0}, {"wither", 14F, 40F, 0F, 9, 2, 0.0}, {"absorb", 40F, 40F, 8F, 47, 0, 0.0},
            {"big", 388F, 520F, 0F, 260, 0, 0.0}};
        save(dir, "health-bars", 200, 14 * bars.length + 8, c -> {
            c.fill(0, 0, 200, 14 * bars.length + 8, 0xFF5A6E4A);
            for (int i = 0; i < bars.length; i++) {
                Object[] b = bars[i];
                c.text((String) b[0], 104, 6 + i * 14, 0xFFFFFFFF, true);
                com.hexhaki.piece.ui.HealthBarView.draw(c, 8, 4 + i * 14, (Float) b[1], (Float) b[2], (Float) b[3], (Integer) b[4],
                    (Integer) b[5], (Double) b[6], 1.3);
            }
        });
    }

    /** 5.5.5: the log's Crew page (a captain, an officer, a deckhand, out of a crew, renaming) and the hammer's Flag tab's crew row. */
    static void crews(String dir) throws Exception {
        new File(dir).mkdirs();
        com.hexhaki.piece.ui.CrewView.Data captain = com.hexhaki.piece.ui.CrewView.sample(0, true);
        Object[][] shots = {
            // name, crew (0 captain, 1 officer, 2 deckhand, 3 none), pick, hover, renaming, typed, armed, w, h
            {"crew-captain", 0, "m:o2", "crew:captaincy:o2", false, "", "", 640, 360},
            {"crew-captain-sure", 0, "m:h1", "crew:kick:h1", false, "", "crew:kick:h1", 640, 360},
            {"crew-invite", 1, "c:p1", "crew:invite:p1", false, "", "", 640, 360},
            {"crew-deckhand", 2, "", "", false, "", "", 640, 360},
            {"crew-free", 3, "", "crew:join:c1", false, "Straw Hat Pir", "", 640, 360},
            {"crew-free-short", 3, "", "", false, "St", "", 640, 360},
            {"crew-rename", 0, "", "crew:save", true, "Red Tide Raiders", "", 640, 360},
            {"crew-small", 0, "m:o2", "", false, "", "", 427, 240},
            {"crew-free-small", 3, "", "", false, "Gulls", "", 427, 240},
        };
        for (Object[] shot : shots) {
            int who = (Integer) shot[1];
            com.hexhaki.piece.ui.CrewView.Data crew = who == 3 ? com.hexhaki.piece.ui.CrewView.sample(0, false)
                : com.hexhaki.piece.ui.CrewView.sample(who, true);
            LogbookView.Data base = LogbookView.sample(0, false);
            LogbookView.Data data = new LogbookView.Data(base.name(), base.profile(), base.fruit(), base.powers(), base.slotKeys(), base.slotNames(),
                base.slotAbilities(), crew, 21.0, base.progress(), base.quests(), base.haki(), base.shop());
            LogbookView.State state = new LogbookView.State(LogbookView.CREW);
            state.crewPick = (String) shot[2];
            state.renaming = (Boolean) shot[4];
            state.typed = (String) shot[5];
            state.armed = (String) shot[6];
            state.armedAt = 7.0;
            int w = (Integer) shot[7];
            int h = (Integer) shot[8];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h);
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, data, state, (String) shot[3], 7.2));
            if (((String) shot[0]).startsWith("crew-free")) { // the same with the server's word at its foot (client/MenuWord)
                com.hexhaki.piece.ui.YardWord word = new com.hexhaki.piece.ui.YardWord();
                word.say("Another crew sails under that name", true, 7.0);
                save(dir, shot[0] + "-refused", w, h, c -> {
                    LogbookView.draw(c, layout, data, state, (String) shot[3], 7.2);
                    word.draw(c, layout.x0(), layout.x1(), layout.y1(), 7.2);
                });
            }
        }
        // the Family page: a household spread over the sea, a small screen, one of them picked far away, nobody yet; then the map with them on it
        java.util.List<com.hexhaki.piece.ui.FamilyView.Member> own = java.util.List.of(
            new com.hexhaki.piece.ui.FamilyView.Member("a", "Tobias the Fisherman", 0, true, "running home, 64 blocks north-east", true, 312, 71, -1204, true, true, false, false),
            new com.hexhaki.piece.ui.FamilyView.Member("b", "Finn", 1, false, "by your side", true, 268, 70, -1160, true, true, true, false),
            new com.hexhaki.piece.ui.FamilyView.Member("c", "Marigold", 2, false, "at home, 1,340 blocks south-west", true, -690, 68, -212, true, false, false, true),
            new com.hexhaki.piece.ui.FamilyView.Member("d", "Rosalind", 2, false, "being looked for...", false, 0, 0, 0, true, false, false, false),
            new com.hexhaki.piece.ui.FamilyView.Member("e", "Old Barnaby", 3, false, "aboard your ship, 210 blocks east", true, 480, 64, -1150, true, true, false, false));
        Object[][] families = {
            {"family", "a", "family:come:a", 640, 360, 5}, {"family-far", "c", "family:pick:b", 640, 360, 5}, {"family-small", "a", "", 427, 240, 5},
            {"family-lost", "d", "family:set", 480, 270, 5}, {"family-none", "", "", 640, 360, 0}, {"family-wide", "a", "family:allhome", 960, 540, 5}};
        for (Object[] shot : families) {
            int n = (Integer) shot[5];
            com.hexhaki.piece.ui.FamilyView.latest = new com.hexhaki.piece.ui.FamilyView.Data(own.subList(0, n), n == 0 ? "" : "Where you set it, 1,338 blocks south-west",
                n > 0, n > 0, n == 0 ? "" : "Tobias the Fisherman is on the way to you");
            com.hexhaki.piece.island.Chart.here = true;
            com.hexhaki.piece.island.Chart.x = 268;
            com.hexhaki.piece.island.Chart.z = -1160;
            com.hexhaki.piece.island.Chart.yaw = 180.0F; // facing north
            LogbookView.State state = new LogbookView.State(LogbookView.FAMILY);
            state.familyPick = (String) shot[1];
            int w = (Integer) shot[3];
            int h = (Integer) shot[4];
            LogbookView.Layout layout = LogbookView.Layout.of(w, h);
            save(dir, (String) shot[0], w, h, c -> LogbookView.draw(c, layout, LogbookView.sample(0, false), state, (String) shot[2], 7.2));
        }
        for (int[] size : new int[][] {{640, 360}, {427, 240}}) { // the same household on the map
            com.hexhaki.piece.ui.FamilyView.latest = new com.hexhaki.piece.ui.FamilyView.Data(own, "", true, false, "");
            LogbookView.State state = new LogbookView.State(LogbookView.MAP);
            state.chartScale = 5.0;
            LogbookView.Layout layout = LogbookView.Layout.of(size[0], size[1], LogbookView.MAP);
            save(dir, "family-map-" + size[0], size[0], size[1], c -> LogbookView.draw(c, layout, LogbookView.sample(0, false), state, "", 7.2));
        }
        // the hammer's Flag tab aboard a crew's ship: its captain's to draw on; closed to a deckhand, under the crew's banner
        Object[][] flags = {{"crew-flag", true, "tool:fill", 640, 360}, {"crew-flag-closed", false, "", 640, 360},
            {"crew-flag-small", false, "", 427, 240}};
        for (Object[] shot : flags) {
            com.hexhaki.piece.fleet.ShipType bare = com.hexhaki.piece.fleet.ShipTypes.get("vermilion_wyrm");
            com.hexhaki.piece.ui.ShipyardView.State state = new com.hexhaki.piece.ui.ShipyardView.State();
            java.util.function.ToIntFunction<String> have = m -> 64;
            state.crew = captain.name();
            state.bannerLocked = com.hexhaki.piece.crew.CrewRules.bannerRefused(captain.name(),
                (Boolean) shot[1] ? com.hexhaki.piece.crew.CrewRules.Role.CAPTAIN : com.hexhaki.piece.crew.CrewRules.Role.HAND);
            com.hexhaki.piece.ui.ShipyardView.fill(state, bare, "working", java.util.Set.of(), java.util.Map.of(), 1.0F, false, false, false, have,
                com.hexhaki.piece.fleet.ShipLook.originalPaint(bare), captain.banner(), "", atlas(bare.id), ATLAS_W, ATLAS_H);
            yardTab(state, FLAG_TAB);
            int w = (Integer) shot[3];
            int h = (Integer) shot[4];
            CreationView.Layout layout = CreationView.Layout.of(w, h);
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF1F3A55);
                com.hexhaki.piece.ui.ShipyardView.draw(c, layout, state, (String) shot[2], 6.5);
            });
        }
    }

    /** Somebody held up (ui/HoldupView) over a plain street, the player's own bars and the sight in their places, on a wide and on a small screen. */
    static void holdups(String dir) throws Exception {
        new File(dir).mkdirs();
        com.hexhaki.piece.mind.Holdup.Word[] w = com.hexhaki.piece.mind.Holdup.Word.values();
        Object[][] shots = {
            {"ask", 640, 360, "Freya", "What do you want? My valuables? Take them, take them all, just don't shoot!", java.util.List.of(w[0], w[2], w[3], w[4], w[5]), 3.0, -1.0},
            {"gives", 640, 360, "Old Barnaby", "Here. Here! That's all I have, I swear on my mother!", java.util.List.of(w[1], w[2], w[3], w[4]), 6.0, 0.1},
            {"small", 427, 240, "Constantine", "Oh, that's easy: Marguerite, the devil fruit dealer, to the south-west! You didn't hear it from me!",
                java.util.List.of(w[0], w[2], w[3], w[4], w[5]), 6.0, -1.0},
            {"typing", 427, 240, "Freya", "What do you want? My valuables? Take them, take them all, just don't shoot!", java.util.List.of(w[0], w[2], w[3], w[4], w[5]), 1.0, -1.0}};
        for (Object[] shot : shots) {
            int wide = (Integer) shot[1];
            int high = (Integer) shot[2];
            save(dir, "holdup-" + shot[0], wide, high, c -> {
                c.fill(0, 0, wide, high * 3 / 5, 0xFF7FA9D6);
                c.fill(0, high * 3 / 5, wide, high, 0xFF9A8A5C);
                c.fill(wide / 2 - 91, high - 22, wide / 2 + 91, high, 0xC0303030);
                c.fill(wide / 2 - 91, high - 49, wide / 2 - 10, high - 24, 0x90B03030);
                c.fill(wide / 2 + 10, high - 49, wide / 2 + 91, high - 24, 0x9030A0C0);
                c.fill(wide / 2 - 5, high / 2, wide / 2 + 5, high / 2 + 1, 0xFFFFFFFF);
                c.fill(wide / 2, high / 2 - 5, wide / 2 + 1, high / 2 + 5, 0xFFFFFFFF);
                com.hexhaki.piece.ui.HoldupView.State s = new com.hexhaki.piece.ui.HoldupView.State();
                s.name = (String) shot[3];
                s.said = (String) shot[4];
                @SuppressWarnings("unchecked")
                java.util.List<com.hexhaki.piece.mind.Holdup.Word> words = (java.util.List<com.hexhaki.piece.mind.Holdup.Word>) shot[5];
                s.words = words;
                s.time = (Double) shot[6];
                s.all = (Double) shot[6];
                s.picked = (Double) shot[7];
                s.pick = s.picked >= 0 ? words.get(0) : null;
                s.bars = 53;
                com.hexhaki.piece.ui.HoldupView.draw(c, wide, high, s);
            });
        }
    }

    /** 6.7.3: J's hold bar at a few moments of the hold, over a plain scene and a hotbar's place, at GUI scale 2 (as CombatMode.powers). */
    static void jbars(String dir) throws Exception {
        new File(dir).mkdirs();
        double[] fills = {0.0, 0.4, 0.85};
        for (boolean on : new boolean[] {false, true}) {
            for (double fill : fills) {
                int w = 480;
                int h = 270;
                save(dir, "jbar-" + (on ? "ryou-on-" : "") + Math.round(fill * 100), w, h, c -> {
                    c.fill(0, 0, w, h * 3 / 5, 0xFF7FA9D6);
                    c.fill(0, h * 3 / 5, w, h, 0xFF5A8A3C);
                    c.fill(w / 2 - 91, h - 22, w / 2 + 91, h, 0xC0303030);
                    String line = on ? "Hold J: plain Armament" : "Hold J: Ryou";
                    int jw = c.width(line) + 16;
                    int jx = w / 2 - jw / 2;
                    int jy = h - 74;
                    c.fill(jx, jy, jx + jw, jy + 16, 0xB0101014);
                    c.fill(jx, jy + 14, jx + jw, jy + 16, 0xFF2A2A30);
                    c.fill(jx, jy + 14, jx + (int) Math.round(jw * fill), jy + 16, 0xFFE0464E);
                    c.text(line, jx + 8, jy + 4, 0xFFF4E8D0, true);
                });
            }
        }
    }

    public static void main(String[] args) throws Exception {
        String dir = args[0];
        if (args.length > 1 && args[1].equals("quests")) {
            quests(args[0]);
            return;
        }
        if (args.length > 1 && args[1].equals("mire")) {
            mire(dir); // sinking into a Black Hole
            return;
        }
        if (args.length > 1 && args[1].equals("hoard")) {
            hoard(dir); // the Yami fruit's bar beside the hotbar
            return;
        }
        if (args.length > 1 && args[1].equals("bosses")) {
            bosses(dir); // 5.6.2: the legendary bosses' intro and health bars
            return;
        }
        if (args.length > 2 && args[1].equals("titles")) {
            titles(args[2], args.length > 3 ? Integer.parseInt(args[3]) : 1);
            return;
        }
        if (args.length > 1 && args[1].equals("legend")) {
            legend(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("masteries")) {
            alerts(dir);
            masteries(dir); // 5.5.7: the Masteries page and the health bar
            return;
        }
        if (args.length > 1 && args[1].equals("crews")) {
            crews(dir); // 5.5.5: the Crew page and the Flag tab's crew row
            return;
        }
        if (args.length > 1 && args[1].equals("shapes")) {
            shapes(dir); // 5.5.4: the Shape tab alone
            return;
        }
        if (args.length > 1 && args[1].equals("hud")) {
            huds(dir); // 5.5.2: the abilities panel alone
            return;
        }
        if (args.length > 1 && args[1].equals("holdup")) {
            holdups(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("jbar")) {
            jbars(dir); // 6.7.3: J held toward Ryou, drawn as client/CombatMode.powers draws it
            return;
        }
        new File(dir).mkdirs();
        if (args.length > 1 && args[1].equals("log")) {
            log(dir);
            energy(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("souls")) {
            souls(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("hull")) {
            // 5.1.0: the ship's hull strip, alone, under a boss bar, and with each warning, at GUI scale 2 and on a small screen
            Object[][] shots = {{"hull-full", 640, 360, 3, 480F, null, 0.0}, {"hull-boss", 640, 360, 31, 300F, null, 0.0},
                {"hull-repairs", 640, 360, 3, 220F, "Repairs needed", 1.0}, {"hull-water", 640, 360, 3, 100F, "Taking on water", 1.0},
                {"hull-sinking", 427, 240, 3, 0F, "Ship sinking", 1.0}, {"hull-wind", 640, 360, 3, 480F, null, 0.0},
                {"hull-wind-small", 427, 240, 3, 480F, null, 0.0}};
            for (Object[] shot : shots) {
                int w = (Integer) shot[1];
                int h = (Integer) shot[2];
                int level = shot[5] == null ? 0 : shot[5].equals("Repairs needed") ? 1 : shot[5].equals("Taking on water") ? 2 : 3;
                save(dir, (String) shot[0], w, h, c -> {
                    c.fill(0, 0, w, h * 2 / 3, 0xFF7FA9D6);
                    c.fill(0, h * 2 / 3, w, h, 0xFF2D5C86);
                    if ((Integer) shot[3] > 10) {
                        c.centered("Elder Guardian", w / 2, 3, 0xFFFFFFFF, true);
                        c.fill(w / 2 - 91, 12, w / 2 + 91, 17, 0xFFB03CC8);
                    }
                    com.hexhaki.piece.ui.HullBarView.draw(c, w, h, (Integer) shot[3], "Black Pearl", (Float) shot[4], 480F, (String) shot[5],
                        com.hexhaki.piece.fleet.HullAlerts.subtitle(level), (Double) shot[6]);
                    com.hexhaki.piece.ui.HullBarView.wind(c, w, (Integer) shot[3], shot[0].equals("hull-wind") ? 1.0 : shot[0].equals("hull-wind-small") ? 0.5 : 0.0);
                });
            }
            return;
        }
        if (args.length > 1 && args[1].equals("sealiving")) {
            seaLiving(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("cookbook")) {
            seaLiving(dir);
            galley(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("treasure")) {
            treasure(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("tooltips")) {
            tooltips(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("shipyard")) {
            shipyard(dir);
            furnitureShots(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("furniture")) {
            furnitureShots(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("figureheads")) {
            figureheadShots(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("counter")) {
            counter(dir);
            return;
        }
        if (args.length > 4 && args[1].startsWith("film:")) { // film:SCENE LOOK TEMPER ANSWER...
            int[] answers = java.util.Arrays.stream(args, 4, args.length).mapToInt(Integer::parseInt).toArray();
            film(args[0] + "/", "src/main/resources/assets/hexhaki/textures/piece/npc/", args[2], args[1].substring(5), com.hexhaki.piece.npc.SeaTalk.Temper.valueOf(args[3]), answers);
            return;
        }
        if (args.length > 1 && args[1].equals("talk")) {
            talk(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("wanted")) {
            wanted(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("gates")) {
            gates(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("family")) {
            family(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("duo")) {
            duo(args[0]);
            return;
        }
        if (args.length > 1 && args[1].equals("decor")) {
            decor(args[0]);
            return;
        }
        if (args.length > 1 && args[1].equals("poster")) {
            poster(dir);
            return;
        }
        if (args.length > 1 && args[1].equals("will")) {
            will(dir);
            return;
        }
        int w = 480;
        int h = 300;
        CreationView.Layout layout = CreationView.Layout.of(w, h);
        for (int k = 0; k < 2; k++) {
            CreationView.State state = new CreationView.State();
            state.gender = k == 0 ? Gender.UNSET : Gender.FEMALE;
            int on = k;
            save(dir, "creation-" + k, w, h, c -> CreationView.draw(c, layout, state, on == 0 ? "pick:0" : "next", 12.0 + on));
        }
        // 2.2.4: the silhouettes as the game draws them at GUI scale 3 (a 1080p screen): quarter-pixel rows on real pixels
        CreationView.State genders = new CreationView.State();
        genders.gender = Gender.MALE;
        CreationView.Layout small = CreationView.Layout.of(427, 240);
        save(dir, "creation-0-x3", 427 * 3, 240 * 3, 1, c -> {
            c.scale(3.0F);
            CreationView.draw(c, small, genders, "pick:1", 12.0);
        });
        if (args.length > 1 && args[1].equals("creation")) {
            return;
        }
        // the Captain's Log at GUI scale 2 and on a small screen (427 x 240, GUI scale 3 at 720p); its Haki and Fruit pages: log()
        int[][] sizes = {{640, 360}, {427, 240}};
        String[] tags = {"", "-small"};
        for (int z = 0; z < sizes.length; z++) {
            int lw = sizes[z][0];
            int lh = sizes[z][1];
            LogbookView.Layout log = LogbookView.Layout.of(lw, lh);
            Object[][] pages = {
                {"logbook-overview", 0, false, 0, "tab:1"}, {"logbook-marine", 1, false, 0, "close"},
                {"logbook-abilities-galaxy", LogbookView.ABILITIES, false, 1, "row:2"},
                {"logbook-blades", LogbookView.ABILITIES, false, 10, "row:11"}, {"logbook-blade-held", LogbookView.ABILITIES, false, 11, "row:12"},
                {"logbook-blade-frost", LogbookView.ABILITIES, false, 12, "row:13"}, {"logbook-blade-yoru", LogbookView.ABILITIES, false, 13, "row:10"}};
            for (Object[] page : pages) {
                int tab = (Integer) page[1];
                LogbookView.Data data = LogbookView.sample(page[0].equals("logbook-marine") ? 1 : 2, (Boolean) page[2]);
                LogbookView.State state = new LogbookView.State(page[0].equals("logbook-marine") ? 0 : tab);
                state.picked = (Integer) page[3];
                java.util.List<LogbookView.Row> rows = LogbookView.rows(data.page(state.tab));
                if (state.picked > 0) {
                    state.scroll = Math.min(LogbookView.maxScroll(log, rows), Math.max(0, state.picked - 6));
                }
                String hover = (String) page[4];
                save(dir, page[0] + tags[z], lw, lh, c -> LogbookView.draw(c, log, data, state, hover, 7.2));
            }
        }
        huds(dir);
        energy(dir);
        log(dir);
        souls(dir);
        System.out.println("wrote previews to " + dir);
    }

    /** The Energy bar over the food bar (ui/EnergyBarView), at GUI scale 3 (args: dir energy). */
    static void energy(String dir) throws Exception {
        Object[][] bars = {{"full", 1.0, 1.0, 0.0, 30.0, false}, {"a Haki burning it", 0.72, 0.72, 0.0, 36.0, true},
            {"a dodge just paid for", 0.55, 0.68, 0.0, 30.0, true}, {"low (blinking)", 0.18, 0.18, 0.0, 36.0, false},
            {"refused", 0.06, 0.06, 1.0, 30.0, false}, {"empty", 0.0, 0.0, 0.0, 30.0, false}};
        save(dir, "energy", 230 * 3, bars.length * 64 * 3, 1, c -> {
            c.scale(3.0F);
            for (int i = 0; i < bars.length; i++) {
                int oy = i * 64;
                int bw = 230;
                int bh = 64;
                c.gradient(0, oy, bw, oy + bh, 0xFF6F9A58, 0xFF4E7A3C);
                c.text((String) bars[i][0], 2, oy + 2, 0xFF101010, false);
                int mid = bw / 2;
                int bottom = oy + bh;
                c.fill(mid - 91, bottom - 22, mid + 91, bottom, 0xC0303030);
                for (int k = 0; k < 10; k++) {
                    c.fill(mid - 91 + k * 8, bottom - 39, mid - 91 + k * 8 + 7, bottom - 32, 0xFFD02020);
                    c.fill(mid + 91 - (k + 1) * 8 + 1, bottom - 39, mid + 91 - k * 8, bottom - 32, 0xFF9A6A30);
                }
                com.hexhaki.piece.ui.EnergyBarView.draw(c, mid + 91 - com.hexhaki.piece.ui.EnergyBarView.EMBLEM / 2, bottom - 49,
                    (Double) bars[i][1], (Double) bars[i][2], (Double) bars[i][4], (Double) bars[i][3], (Boolean) bars[i][5]);
            }
        });
    }

    /** The log's Haki and Fruit pages in their states, at three sizes of screen (args: dir log). */
    static void log(String dir) throws Exception {
        int[][] sizes = {{640, 360}, {480, 270}, {427, 240}};
        String[] tags = {"", "-mid", "-small"};
        Object[][] pages = {
            // name, page, the fruit (0 a kit's, 1 the Nika fruit, 2 none), hover, the move picked, the card burst, rows down
            {"haki", LogbookView.HAKI, 0, "put:4:10", "", "", 0}, {"haki-goto", LogbookView.HAKI, 0, "goto:conqueror", "", "", 0},
            {"haki-pulse", LogbookView.HAKI, 0, "haki:5", "", "", 0}, {"haki-open", LogbookView.HAKI, 3, "haki:6", "", "", 0},
            {"haki-legend", LogbookView.HAKI, 4, "put:4:10", "", "", 0}, {"haki-legend-show", LogbookView.HAKI, 4, "put:5:1", "", "", 0},
            {"fruit", LogbookView.FRUIT, 0, "", "", "", 0}, {"fruit-locked", LogbookView.FRUIT, 0, "unlock", "uo_locked", "", 0},
            {"fruit-burst", LogbookView.FRUIT, 0, "", "first", "first", 0}, {"fruit-down", LogbookView.FRUIT, 0, "", "last", "", 99},
            {"fruit-nika", LogbookView.FRUIT, 1, "", "nika_star", "", 0}, {"fruit-nika-up", LogbookView.FRUIT, 1, "buy", "up:0", "", 99},
            {"fruit-none", LogbookView.FRUIT, 2, "", "", "", 0}};
        for (int z = 0; z < sizes.length; z++) {
            LogbookView.Layout layout = LogbookView.Layout.of(sizes[z][0], sizes[z][1]);
            for (Object[] page : pages) {
                int fruit = (Integer) page[2];
                LogbookView.Data base = LogbookView.sample(0, fruit == 1);
                com.hexhaki.piece.ui.MasteriesView.Progress p = base.progress();
                if (fruit == 3) { // every Haki open, the Conqueror's far on
                    int[] spent = p.spent().clone();
                    spent[6] = 74;
                    p = new com.hexhaki.piece.ui.MasteriesView.Progress(p.level(), p.xp(), p.toNext(), spent, 140, new boolean[p.locked().length], 6);
                }
                if (fruit == 4) { // Legends: Armament's second rank, Visual full and for show, the Conqueror's twelfth
                    int[] spent = p.spent().clone();
                    spent[4] = 240;
                    spent[5] = 130;
                    spent[6] = 1274;
                    p = new com.hexhaki.piece.ui.MasteriesView.Progress(1830, p.xp(), p.toNext(), spent, 140, new boolean[p.locked().length], 6);
                }
                com.hexhaki.piece.ui.FruitView.Data shop = fruit == 2 ? com.hexhaki.piece.ui.FruitView.Data.NONE : base.shop();
                LogbookView.Data data = new LogbookView.Data(base.name(), base.profile(), shop.name(), base.powers(), base.slotKeys(),
                    base.slotNames(), base.slotAbilities(), base.crew(), 0.0, p, base.quests(),
                    fruit == 3 ? new com.hexhaki.piece.ui.HakiView.Data(new boolean[] {true, true, true}, 0xFF7A1FD0, 0xFFFF6AD5, 260, 300) : base.haki(), shop);
                LogbookView.State state = new LogbookView.State((Integer) page[1]);
                String pick = (String) page[4];
                java.util.List<com.hexhaki.piece.ui.FruitView.Card> cards = shop.cards();
                for (com.hexhaki.piece.ui.FruitView.Card card : cards) {
                    if (pick.equals("uo_locked") && !shop.bought().contains(card.offer().id()) && !card.offer().always()) {
                        pick = card.offer().id();
                    }
                }
                pick = pick.equals("first") ? cards.get(1).offer().id() : pick.equals("last") ? cards.get(cards.size() - 1).offer().id() : pick;
                state.movePick = pick;
                state.burst = page[5].equals("first") ? pick : "";
                state.burstAt = 6.8;
                state.scroll = Math.min(com.hexhaki.piece.ui.FruitView.maxScroll(layout, shop), (Integer) page[6]);
                if (page[0].equals("haki-pulse")) {
                    state.pulse = 5;
                    state.pulseAt = 7.0;
                }
                String hover = (String) page[3];
                save(dir, page[0] + tags[z], sizes[z][0], sizes[z][1], c -> LogbookView.draw(c, layout, data, state, hover, 7.2));
            }
        }
    }

    /** The soul bar's states (args: dir souls). */
    static void souls(String dir) throws Exception {
        // 5.2.8: the Soru fruit's souls (ui/SoulBarView) over the health side, the energy bar over the food side, at GUI scale 3
        Object[][] souls = {{"no souls", 0.0, 0, 0.0, 10.0}, {"three souls", 3.0, 3, 0.0, 20.0}, {"a soul just taken", 5.0, 5, 0.8, 30.0},
            {"a soul being spent", 5.4, 6, 0.0, 34.0}, {"full (seven)", 7.0, 7, 0.0, 40.0}};
        save(dir, "souls", 230 * 3, souls.length * 64 * 3, 1, c -> {
            c.scale(3.0F);
            for (int i = 0; i < souls.length; i++) {
                int oy = i * 64;
                int bw = 230;
                int bh = 64;
                c.gradient(0, oy, bw, oy + bh, 0xFF6F9A58, 0xFF4E7A3C);
                c.text((String) souls[i][0], 2, oy + 2, 0xFF101010, false);
                int mid = bw / 2;
                int bottom = oy + bh;
                c.fill(mid - 91, bottom - 22, mid + 91, bottom, 0xC0303030);
                for (int k = 0; k < 10; k++) {
                    c.fill(mid - 91 + k * 8, bottom - 39, mid - 91 + k * 8 + 7, bottom - 32, 0xFFD02020);
                    c.fill(mid + 91 - (k + 1) * 8 + 1, bottom - 39, mid + 91 - k * 8, bottom - 32, 0xFF9A6A30);
                    if (i % 2 == 1) {
                        c.fill(mid - 91 + k * 8, bottom - 49, mid - 91 + k * 8 + 7, bottom - 42, 0xFFB8C0C8); // armour
                    }
                }
                int top = bottom - 49 - (i % 2 == 1 ? 10 : 0);
                com.hexhaki.piece.ui.SoulBarView.draw(c, mid - 91 + com.hexhaki.piece.ui.SoulBarView.EMBLEM / 2, top, (Double) souls[i][1],
                    (Integer) souls[i][2], (Double) souls[i][3], (Double) souls[i][4]);
                com.hexhaki.piece.ui.EnergyBarView.draw(c, mid + 91 - com.hexhaki.piece.ui.EnergyBarView.EMBLEM / 2, bottom - 49, 0.8, 0.8,
                    (Double) souls[i][4], 0.0, false);
            }
        });
    }

    /**
     * Sea Living (ui/SeaLivingView): the opening spread, an animal of the Field Guide, a roasted cut (its furnace and campfire as tabs),
     * a Grand Fleet top's shaped grid, a shapeless dish, an outfit's spread, a plan, a search, the Cooking tab's chapters, and a small screen.
     */
    static void seaLiving(String dir) throws Exception {
        java.util.Map<String, Integer> held = java.util.Map.of("sl_marine_recruit_cloth", 6, "minecraft:string", 3, "sl_raw_wolf_haunch", 2,
            "minecraft:wheat", 4);
        Object[][] shots = {
            {"sea-open", 480, 270, null, -1, null, null, 0, false},
            {"sea-animal", 480, 270, "animal:frostfang", 0, "open:item:sl_frostfang_pelt", null, 0, false},
            {"sea-roast", 480, 270, "item:sl_cooked_wolf_haunch", 2, "alt:1", null, 1, false},
            {"sea-top", 480, 270, "item:sl_marine_recruit_chest", 4, null, null, 0, false},
            {"sea-dish", 480, 270, "item:sl_wolf_haunch_noodle_soup", 2, null, null, 0, false},
            {"sea-outfit", 480, 270, "outfit:marine_recruit", 4, null, null, 0, false},
            {"sea-plan", 480, 270, "outfit:marine_recruit", 4, null, null, 0, true},
            {"sea-search", 480, 270, "item:sl_raw_wolf_haunch", 0, "row:2", "wolf", 0, false},
            {"sea-cooking", 480, 270, "item:sl_frostwatch_lodge_platter", 2, "chip:2", null, 0, false},
            {"sea-small-list", 320, 200, null, 2, "row:1", null, 0, false},
            {"sea-small-item", 320, 200, "item:sl_marine_recruit_cloth", 3, null, null, 0, false},
            {"sea-mid", 427, 240, "animal:starwake_whale_shark", 0, null, null, 0, false},
            {"sea-filter", 480, 270, "item:sl_rice", 1, "filter:1", null, 0, false},
            // 6.5.4: a page turning (a third and two thirds through), on a small screen, and the two settings off with the mouse on one
            {"sea-turn", 480, 270, "item:sl_cooked_wolf_haunch", 2, null, null, 0, false},
            {"sea-turn-late", 480, 270, "item:sl_cooked_wolf_haunch", 2, null, null, 0, false},
            {"sea-small-turn", 320, 200, "item:sl_marine_recruit_cloth", 3, null, null, 0, false},
            {"sea-settings-off", 480, 270, "animal:frostfang", 0, "toggle:motion", null, 0, false},
            // 2.4.7: the Ships tab: a flagship, a part, her gear, a figurehead, a piece of furniture, a plan, the sizes in between and a small screen
            {"sea-ships", 480, 270, "item:fleet_grand_clover", 5, null, null, 0, false},
            {"sea-ships-part", 480, 270, "item:ship_mast", 5, "chip:1", null, 0, false},
            {"sea-ships-hook", 480, 270, "item:fleet_boarding_hook", 5, "tab:5", null, 0, false},
            {"sea-ships-spear", 640, 360, "item:fleet_crate_spear", 5, null, null, 0, false},
            {"sea-ships-bow", 427, 240, "item:figurehead_kraken", 5, null, null, 0, false},
            {"sea-ships-plan", 480, 270, "item:fleet_grand_clover", 5, null, null, 0, true},
            {"sea-ships-plan-small", 320, 200, "item:fleet_grand_clover", 5, null, null, 0, true},
            {"sea-ships-narrow", 400, 230, "item:fleet_pipit", 5, null, null, 0, false},
            {"sea-ships-search", 480, 270, "item:fleet_cannonball", 0, null, "ship iron", 0, false},
            {"sea-ships-open", 480, 270, null, 5, null, null, 0, false},
            {"sea-ships-open-narrow", 400, 230, null, 5, null, null, 0, false},
            {"sea-ships-small-list", 320, 200, null, 5, null, null, 0, false},
            {"sea-ships-small", 320, 200, "item:fleet_grand_clover", 5, null, null, 0, false}};
        for (Object[] shot : shots) {
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            com.hexhaki.piece.ui.SeaLivingView.Layout layout = com.hexhaki.piece.ui.SeaLivingView.Layout.of(w, h);
            com.hexhaki.piece.ui.SeaLivingView.State state = new com.hexhaki.piece.ui.SeaLivingView.State();
            state.inventory = held;
            if ((Integer) shot[4] >= 0) {
                state.tab = (Integer) shot[4];
            }
            if (shot[6] != null) {
                state.query = (String) shot[6];
            }
            if (shot[3] != null) {
                state.open("animal:frostfang");
                state.open((String) shot[3]);
            }
            if (((String) shot[0]).equals("sea-filter")) {
                state.filter = 1; // the Pantry's "Missing one", with wheat held
            }
            state.recipe = (Integer) shot[7];
            state.planning = (Boolean) shot[8];
            String name = (String) shot[0];
            if (name.equals("sea-settings-off")) {
                state.sound = false;
                state.motion = false;
            }
            double turn = name.equals("sea-turn") ? 0.3 : name.equals("sea-turn-late") ? 0.65 : name.equals("sea-small-turn") ? 0.4 : -1.0;
            String hover = (String) shot[5];
            // a first frame lays out the regions; the mouse is put on the one asked for, then the frame is drawn again
            int[] mouse = {-50, -50};
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF2A2A30);
                com.hexhaki.piece.ui.SeaLivingView.draw(c, layout, state, -50, -50, 1.2);
                if (hover != null) {
                    for (int i = 0; i < state.boxesForPreview().size(); i++) {
                        if (state.keysForPreview().get(i).equals(hover)) {
                            int[] b = state.boxesForPreview().get(i);
                            mouse[0] = (b[0] + b[2]) / 2;
                            mouse[1] = (b[1] + b[3]) / 2;
                        }
                    }
                }
                if (turn >= 0) {
                    state.turnedAt = 1.2 - turn * 0.24;
                }
                c.fill(0, 0, w, h, 0xFF2A2A30);
                com.hexhaki.piece.ui.SeaLivingView.draw(c, layout, state, mouse[0], mouse[1], 1.2);
            });
        }
        seaLivingLoaded(dir, held);
        seaLivingPin(dir, held);
    }

    /**
     * 6.5.6: the plan page's foot (two Marine Recruit sets, then pinned, the mouse on "Missing only"), the opening page with its pin, and the
     * pinned list on the HUD over a daylit scene: what is missing only, everything, a dish whose things are all in hand, a small screen.
     */
    static void seaLivingPin(String dir, java.util.Map<String, Integer> held) throws Exception {
        Object[][] pages = {
            {"sea-plan-pin", 480, 270, "outfit:marine_recruit", false, null},
            {"sea-plan-pinned", 480, 270, "outfit:marine_recruit", true, "pin:missing"},
            {"sea-plan-pinned-small", 320, 200, "item:sl_bluefin_loin_onigiri", true, null},
            {"sea-open-pinned", 480, 270, null, true, null}};
        for (Object[] shot : pages) {
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            com.hexhaki.piece.ui.SeaLivingView.Layout layout = com.hexhaki.piece.ui.SeaLivingView.Layout.of(w, h);
            com.hexhaki.piece.ui.SeaLivingView.State state = new com.hexhaki.piece.ui.SeaLivingView.State();
            state.inventory = held;
            String page = (String) shot[3];
            if (page != null) {
                state.tab = page.startsWith("outfit:") ? com.hexhaki.piece.ui.SeaLivingView.WARDROBE : com.hexhaki.piece.ui.SeaLivingView.COOKING;
                state.open(page);
                state.planning = true;
                state.want = 2;
            }
            if ((Boolean) shot[4]) {
                state.pin = page == null ? "outfit:marine_recruit" : page;
                state.pinCount = 2;
            }
            String hover = (String) shot[5];
            int[] mouse = {-50, -50};
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF2A2A30);
                com.hexhaki.piece.ui.SeaLivingView.draw(c, layout, state, -50, -50, 1.2);
                for (int i = 0; hover != null && i < state.boxesForPreview().size(); i++) {
                    if (state.keysForPreview().get(i).equals(hover)) {
                        int[] b = state.boxesForPreview().get(i);
                        mouse[0] = (b[0] + b[2]) / 2;
                        mouse[1] = (b[1] + b[3]) / 2;
                    }
                }
                c.fill(0, 0, w, h, 0xFF2A2A30);
                com.hexhaki.piece.ui.SeaLivingView.draw(c, layout, state, mouse[0], mouse[1], 1.2);
            });
        }
        Object[][] huds = {
            {"hud-pin-missing", 480, 270, "outfit:marine_recruit", 2, true, held},
            {"hud-pin-all", 480, 270, "outfit:marine_recruit", 2, false, held},
            {"hud-pin-ready", 480, 270, "item:sl_cooked_wolf_haunch", 2, true, java.util.Map.of("sl_raw_wolf_haunch", 3)},
            {"hud-pin-small", 320, 200, "item:sl_bluefin_loin_onigiri", 1, false, java.util.Map.of("sl_rice", 1, "minecraft:dried_kelp", 4)},
            {"hud-pin-small-outfit", 320, 200, "outfit:marine_recruit", 2, false, java.util.Map.of("minecraft:string", 30)}};
        for (Object[] shot : huds) {
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            @SuppressWarnings("unchecked")
            java.util.Map<String, Integer> inv = (java.util.Map<String, Integer>) shot[6];
            com.hexhaki.piece.cooking.SeaPlan.Plan plan = com.hexhaki.piece.cooking.SeaPlan.page((String) shot[3], (Integer) shot[4], inv);
            save(dir, (String) shot[0], w, h, c -> {
                // a daylit world behind the HUD: sky, a far hill line and grass, so the card's contrast is judged as it is played
                c.gradient(0, 0, w, h * 2 / 3, 0xFF7FB4E8, 0xFFB9D7F0);
                c.fill(0, h * 2 / 3 - 18, w, h * 2 / 3, 0xFF6F8F5A);
                c.gradient(0, h * 2 / 3, w, h, 0xFF5E9A3C, 0xFF3F6F2A);
                com.hexhaki.piece.ui.PinnedHudView.draw(c, w, h, (String) shot[3], (Integer) shot[4], plan, (Boolean) shot[5]);
            });
        }
    }

    /**
     * 6.5.5: the book against a world whose datapack changed the roast's furnace recipe (two from a haunch, in half the time) and removed
     * its campfire one, on a small screen too; and the Cooking tab's "Undiscovered" filter with a few recipes known.
     */
    static void seaLivingLoaded(String dir, java.util.Map<String, Integer> held) throws Exception {
        java.util.List<java.util.List<String>> cells = java.util.List.of(java.util.List.of("sl_raw_wolf_haunch", "minecraft:beef"));
        com.hexhaki.piece.cooking.SeaBook.Recipe changed = com.hexhaki.piece.cooking.SeaBook.as("sea_living/sl_cooked_wolf_haunch_smelting",
            com.hexhaki.piece.cooking.SeaBook.FURNACE, "sl_cooked_wolf_haunch", 2, 100, 0, cells);
        com.hexhaki.piece.cooking.SeaBook.loaded(java.util.Map.of(changed.id(), changed),
            java.util.Set.of("sea_living/sl_cooked_wolf_haunch_campfire_cooking"), java.util.Set.of());
        java.util.Set<String> known = new java.util.HashSet<>();
        for (com.hexhaki.piece.cooking.SeaBook.Recipe r : com.hexhaki.piece.cooking.SeaBook.recipes()) {
            if (r.id().hashCode() % 3 == 0) {
                known.add(r.id());
            }
        }
        Object[][] shots = {
            {"sea-loaded-changed", 480, 270, 0, -1},
            {"sea-loaded-removed", 480, 270, 1, -1},
            {"sea-loaded-small", 320, 200, 1, -1},
            {"sea-undiscovered", 480, 270, 0, 4}};
        for (Object[] shot : shots) {
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            com.hexhaki.piece.ui.SeaLivingView.Layout layout = com.hexhaki.piece.ui.SeaLivingView.Layout.of(w, h);
            com.hexhaki.piece.ui.SeaLivingView.State state = new com.hexhaki.piece.ui.SeaLivingView.State();
            state.inventory = held;
            state.known = known;
            state.tab = com.hexhaki.piece.ui.SeaLivingView.COOKING;
            state.open("item:sl_cooked_wolf_haunch");
            state.recipe = (Integer) shot[3];
            state.filter = (Integer) shot[4];
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF2A2A30);
                com.hexhaki.piece.ui.SeaLivingView.draw(c, layout, state, -50, -50, 1.2);
            });
        }
        com.hexhaki.piece.cooking.SeaBook.loaded(java.util.Map.of(), java.util.Set.of(), java.util.Set.of());
    }

    /**
     * 5.4.7: a cook's menu (ui/GalleyView): a day's menu with a dish picked and the mouse on "Buy 5", the cookbook picked, one too poor
     * for the dish picked, a creative player; and the small screens.
     */
    static void galley(String dir) throws Exception {
        java.util.List<String> menu = com.hexhaki.piece.cooking.Galley.menu(1234567, 12);
        Object[][] shots = {
            {"galley-menu", 480, 270, 5, 350, "buy:5"},
            {"galley-cookbook", 480, 270, 0, 350, "buy:1"},
            {"galley-poor", 480, 270, 8, 12, "dish:3"},
            {"galley-creative", 480, 270, 12, -1, null},
            {"galley-small", 427, 240, 3, 50, "buy:1"},
            {"galley-tiny", 320, 200, 15, 150, null},
            // 5.6.1: a merchant of the merchant fleet (her wares: fittings, stores, furniture, catches, grand dishes, a fruit map)
            {"galley-merchant", 480, 270, 0, 750, "buy:1"},
            {"galley-merchant-map", 480, 270, 14, 1000, "buy:1"}};
        java.util.List<String> wares = com.hexhaki.piece.cooking.Galley.wares(5);
        for (Object[] shot : shots) {
            boolean merchant = ((String) shot[0]).contains("merchant");
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            com.hexhaki.piece.ui.GalleyView.Layout layout = com.hexhaki.piece.ui.GalleyView.Layout.of(w, h);
            com.hexhaki.piece.ui.GalleyView.State state = new com.hexhaki.piece.ui.GalleyView.State();
            state.picked = (Integer) shot[3];
            state.fill(merchant ? "Merchant Abel" : "Marta the Cook", merchant ? wares : menu, (Integer) shot[4]);
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF2A2A30);
                com.hexhaki.piece.ui.GalleyView.draw(c, layout, state, (String) shot[5], 1.2);
            });
        }
    }

    /**
     * 5.4.4: a treasure map read (ui/TreasureMapView): the five ranks far from the island (the reader off the chart, the arrow at its
     * edge), a reader on the island on their way, one close to the X (the chart closed in), and one on it; and a small screen.
     */
    static void treasure(String dir) throws Exception {
        long seed = 1234567L;
        java.util.List<double[]> near = com.hexhaki.piece.treasure.TreasureRules.islands(1400.0, 1400.0, seed);
        double[] island = near.get(0);
        int[] x = com.hexhaki.piece.treasure.TreasureRules.spot(island, seed, new java.util.Random(7)::nextInt);
        com.hexhaki.piece.ui.TreasureMapView.Data data = new com.hexhaki.piece.ui.TreasureMapView.Data(3, island, x[0], x[1]);
        Object[][] shots = {
            {"treasure-far", 640, 360, 3, island[0] - 2400.0, island[1] + 900.0, 210F},
            {"treasure-common", 640, 360, 0, island[0] + 2000.0, island[1] - 2000.0, 45F},
            {"treasure-uncommon", 640, 360, 1, island[0] + 2000.0, island[1] - 2000.0, 45F},
            {"treasure-rare", 640, 360, 2, island[0] + 2000.0, island[1] - 2000.0, 45F},
            {"treasure-mythical", 640, 360, 4, island[0] + 2000.0, island[1] - 2000.0, 45F},
            {"treasure-ashore", 640, 360, 3, (island[0] + x[0]) / 2.0 + 150.0, (island[1] + x[1]) / 2.0, 90F},
            {"treasure-near", 640, 360, 3, x[0] + 30.0, x[1] - 18.0, 120F},
            {"treasure-on", 640, 360, 3, x[0] + 0.5, x[1] + 0.5, 0F},
            {"treasure-small", 427, 240, 3, island[0] - 2400.0, island[1] + 900.0, 210F},
            // 5.4.8: a far map: the X 2,738 blocks east, the reader facing west; and one past FARTHEST
            {"treasure-owner", 640, 360, 3, x[0] - 2738.0, (double) x[1], 90F},
            {"treasure-owner-small", 427, 240, 3, x[0] - 2738.0, (double) x[1], 90F},
            {"treasure-farthest", 640, 360, 3, island[0] + 6000.0, island[1] + 2500.0, 180F}};
        for (Object[] shot : shots) {
            int w = (Integer) shot[1];
            int h = (Integer) shot[2];
            com.hexhaki.piece.ui.TreasureMapView.Data d = new com.hexhaki.piece.ui.TreasureMapView.Data((Integer) shot[3], data.island(),
                data.x(), data.z());
            com.hexhaki.piece.ui.TreasureMapView.Reader r = new com.hexhaki.piece.ui.TreasureMapView.Reader((Double) shot[4], (Double) shot[5],
                (Float) shot[6]);
            save(dir, (String) shot[0], w, h, c -> {
                c.fill(0, 0, w, h, 0xFF101418);
                c.fill(0, 0, w, h, 0xA0000000);
                com.hexhaki.piece.ui.TreasureMapView.draw(c, com.hexhaki.piece.ui.TreasureMapView.Layout.of(w, h), d, r);
            });
        }
    }
}
