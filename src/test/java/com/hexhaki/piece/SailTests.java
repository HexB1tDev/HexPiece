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

import com.hexhaki.piece.fleet.SailPaint;
import com.hexhaki.piece.fleet.ShipLook;
import com.hexhaki.piece.fleet.ShipPose;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.ui.CreationView;
import com.hexhaki.piece.ui.ShipyardView;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.imageio.ImageIO;

/** Every sail in a colour of its own (fleet/SailPaint): her list of sails, the sheet, what a save and a trade-up carry, the menu, the wiring. */
public final class SailTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    private SailTests() {
    }

    public static void main(String[] args) throws Exception {
        values();
        device();
        for (String id : ShipTypes.IDS) {
            ShipType t = ShipTypes.get(id);
            list(t);
            sheet(t);
            old(t);
            menu(t);
        }
        carry();
        wiring();
        Check.done("SailTests");
    }

    /** A sail's number: any colour, her own cloth, the banner on it or not; anything else refused. */
    static void values() {
        for (int rgb : new int[] {0x000000, 0xFFFFFF, 0x123456, 0xB02E26}) {
            int v = SailPaint.coloured(SailPaint.AS_BUILT, rgb);
            Check.that(SailPaint.colour(v) == rgb && !SailPaint.bare(v), "a colour given and read back");
            Check.that(SailPaint.colour(SailPaint.bare(v, true)) == rgb && SailPaint.bare(SailPaint.bare(v, true)), "its banner hidden, the colour kept");
            Check.that(SailPaint.bare(SailPaint.bare(v, true), false) == v, "and shown again");
            Check.that(SailPaint.bare(SailPaint.coloured(SailPaint.bare(0, true), rgb)), "a new colour leaves the banner hidden");
            Check.that(SailPaint.coloured(v, -1) == SailPaint.AS_BUILT, "her own cloth again: as built");
        }
        Check.that(SailPaint.colour(SailPaint.AS_BUILT) == -1, "a sail as built has no colour of its own");
        ShipType t = ShipTypes.get("cinderfin_sloop");
        int[] good = SailPaint.blank(t);
        Check.that(SailPaint.valid(t, good) && SailPaint.plain(good) && SailPaint.plain(null), "as built is valid, and plain");
        Check.that(!SailPaint.valid(t, null) && !SailPaint.valid(t, new int[good.length + 1]) && !SailPaint.valid(t, new int[0]), "too many or too few sails refused");
        for (int bad : new int[] {-1, 0x123456, 1 << 26, Integer.MIN_VALUE, SailPaint.COLOURED | 1 << 30}) {
            int[] sails = good.clone();
            sails[0] = bad;
            Check.that(!SailPaint.valid(t, sails), "a number that is no sail's refused: " + Integer.toHexString(bad));
        }
    }

    /** What of a drawn flag a coloured sail carries: the emblem, its holes in their own colour, without the field round it. */
    static void device() {
        int w = ShipLook.FLAG_W;
        byte[] flag = ShipLook.blankFlag();
        Check.that(Arrays.equals(SailPaint.device(flag), flag) && !SailPaint.covers(flag), "nothing drawn, nothing taken off");
        Arrays.fill(flag, (byte) 4);
        Check.that(Arrays.equals(SailPaint.device(flag), ShipLook.blankFlag()), "one colour all over: the sail's own instead");
        for (int y = 4; y < 12; y++) {
            for (int x = 10; x < 22; x++) {
                flag[y * w + x] = 1;
            }
        }
        flag[7 * w + 15] = 4;
        byte[] skull = SailPaint.device(flag);
        for (int i = 0; i < flag.length; i++) {
            boolean in = i / w >= 4 && i / w < 12 && i % w >= 10 && i % w < 22;
            Check.that(skull[i] == (in ? flag[i] : 0), "a skull on black: the skull with its black eye, none of the black round it");
        }
        Check.that(flag[0] == 4 && !SailPaint.covers(flag), "the flag itself is not changed");
        for (int i = 0; i < flag.length; i++) {
            flag[i] = (byte) (i / w < 8 ? 6 : 13); // two halves: no field
        }
        Check.that(Arrays.equals(SailPaint.device(flag), flag) && SailPaint.covers(flag), "two halves: all of it the design, and the menu says that it covers the sail");
        for (int i = 0; i < flag.length; i++) {
            flag[i] = (byte) (i % w < 2 ? 6 : 0);
        }
        Check.that(Arrays.equals(SailPaint.device(flag), flag), "a flag drawn on the bare cloth is all device");
    }

    /** Her sails as build.py found them on her models: every one her rigs raise, each named, on the tile its cloth is drawn from. */
    static void list(ShipType t) {
        Check.that(!t.sails.isEmpty() && t.sails.size() <= SailPaint.MOST, t.id + ": " + t.sails.size() + " sails");
        Set<String> bones = new HashSet<>();
        Set<String> names = new HashSet<>();
        for (int i = 0; i < t.sails.size(); i++) {
            ShipType.Sail sail = t.sails.get(i);
            Check.that(bones.add(sail.bone()) && names.add(sail.name()) && !ShipPose.GONE.contains(sail.bone()), t.id + ": " + sail.name() + " once, and drawn");
            int[] q = sail.tile();
            Check.that(q[0] >= 0 && q[1] >= 0 && q[2] <= 512 && q[3] <= 512 && q[2] - q[0] == q[3] - q[1], t.id + ": " + sail.name() + " on a tile of her atlas");
            Check.that(sail.box()[2] > sail.box()[0] && sail.box()[3] > sail.box()[1], t.id + ": " + sail.name() + " has a size");
            Check.that(!sail.rigs().isEmpty(), t.id + ": " + sail.name() + " raised by a rig");
            if (i > 0) {
                ShipType.Sail before = t.sails.get(i - 1);
                Check.that(sail.mast() > before.mast() && sail.level() == 0 || sail.mast() == before.mast() && sail.level() == before.level() + 1
                    && sail.box()[1] > before.box()[1], t.id + ": from the bow aft, from the deck up");
            }
        }
        for (ShipType.Rig rig : t.rigs) {
            Check.that(t.sails.stream().anyMatch(s -> s.rigs().contains(rig.id())), t.id + ": sails in her " + rig.id() + " rig");
        }
        ShipType fitted = ShipTypes.fitted(t, List.of());
        Check.that(fitted.sails == t.sails, t.id + ": the same sails fitted");
    }

    private static int[] base;
    private static int w;
    private static int h;

    static void atlas(ShipType t, String livery) throws Exception {
        String name = ShipTypes.atlas(t.id) + ("standard".equals(livery) ? "" : "_" + livery);
        try (InputStream in = SailTests.class.getClassLoader().getResourceAsStream("assets/hexpiece/textures/entity/ship/" + name + ".png")) {
            BufferedImage img = ImageIO.read(in);
            w = img.getWidth();
            h = img.getHeight();
            base = img.getRGB(0, 0, w, h, null, 0, w);
        }
    }

    /** The coloured sails' sheet: each in its own colour and no other's, the emblem or the flag on it unless hidden, no cloth of hers left. */
    static void sheet(ShipType t) throws Exception {
        byte[] none = ShipLook.blankFlag();
        byte[] flag = ShipLook.blankFlag();
        for (int y = 5; y < 11; y++) {
            for (int x = 12; x < 20; x++) {
                flag[y * ShipLook.FLAG_W + x] = 6; // a block of one colour in the middle, near none of the sails'
            }
        }
        for (String livery : t.liveries) {
            atlas(t, livery);
            for (int cloth = 0; cloth <= (t.sailCloth == null ? 0 : 1); cloth++) {
                String rig = t.rigs.get(t.rigs.size() - 1).id();
                int[] sails = SailPaint.blank(t);
                Check.that(SailPaint.cells(t, rig, sails).isEmpty(), t.id + ": as built, no sheet is made");
                int[] colours = {0x2C7A3F, 0xC9A227, 0x7A2C74, 0x1E4E8C, 0x303030, 0xE8E8E8};
                for (int i = 0; i < sails.length; i++) {
                    sails[i] = SailPaint.bare(SailPaint.coloured(0, colours[i % 6]), true);
                }
                List<Integer> cells = SailPaint.cells(t, rig, sails);
                Check.that(cells.stream().allMatch(i -> t.sails.get(i).rigs().contains(rig)), t.id + ": only the sails she has up");
                int[] sheet = SailPaint.sheet(base, w, h, t, cells, sails, flag, cloth);
                int wide = SailPaint.width(cells.size());
                Check.that(sheet.length == wide * SailPaint.height(), t.id + ": the sheet's size");
                for (int c = 0; c < cells.size(); c++) {
                    int want = SailPaint.colour(sails[cells.get(c)]);
                    Check.that(hue(sheet, wide, c, want) == 0, t.id + " " + livery + ": hidden, neither flag nor emblem on her "
                        + t.sails.get(cells.get(c)).name() + ", all of it her new colour: " + hue(sheet, wide, c, want) + " pixels are not");
                }
                // the banner shown: with a flag its cells on every sail that flies it, the rest the sail's colour; without one her emblem
                for (int i = 0; i < sails.length; i++) {
                    sails[i] = SailPaint.bare(sails[i], false);
                }
                int[] flown = SailPaint.sheet(base, w, h, t, cells, sails, flag, cloth);
                int[] built = SailPaint.sheet(base, w, h, t, cells, sails, none, cloth);
                for (int c = 0; c < cells.size(); c++) {
                    ShipType.Sail sail = t.sails.get(cells.get(c));
                    int want = SailPaint.colour(sails[cells.get(c)]);
                    boolean flies = t.flagTiles.stream().anyMatch(q -> Arrays.equals(q, sail.tile()));
                    boolean heraldic = Arrays.equals(sail.tile(), t.emblemTile) && cloth == ShipLook.HERALDIC;
                    int off = hue(flown, wide, c, want);
                    Check.that(off == (flies ? 8 * 8 * 6 * 16 : 0), t.id + ": the drawn flag on her " + sail.name() + " and nothing else: " + off);
                    int emblem = hue(built, wide, c, want);
                    Check.that(heraldic ? emblem > 2000 && emblem < 20000 : emblem == 0, t.id + " " + livery + ": the emblem she was built with on her "
                        + sail.name() + ": " + emblem);
                    Check.that(SailPaint.carries(t, sail) == (flies || Arrays.equals(sail.tile(), t.emblemTile)), t.id + ": the menu offers the banner where one shows");
                }
                // her own cloth with the banner hidden: her cloth's colour alone
                for (int i = 0; i < sails.length; i++) {
                    sails[i] = SailPaint.bare(0, true);
                }
                int[] bare = SailPaint.sheet(base, w, h, t, cells, sails, flag, cloth);
                for (int c = 0; c < cells.size(); c++) {
                    ShipType.Sail sail = t.sails.get(cells.get(c));
                    int own = SailPaint.own(base, w, h, t, sail, cloth);
                    if (Arrays.equals(sail.tile(), t.emblemTile)) {
                        int off = hue(bare, wide, c, own);
                        Check.that(off == 0, t.id + " " + livery + ": her own cloth with no banner on her " + sail.name() + ": " + off);
                    }
                }
            }
        }
        // a cell is read inside itself, to its last pixel
        for (int n = 1; n <= SailPaint.MOST; n++) {
            for (int c = 0; c < n; c++) {
                Check.that(SailPaint.u(c, n, 0.0) * n * SailPaint.CLOTH >= c * SailPaint.CLOTH && SailPaint.u(c, n, 1.0) * n * SailPaint.CLOTH < (c + 1) * SailPaint.CLOTH,
                    "cell " + c + " of " + n + " keeps to itself");
            }
        }
        Check.that(SailPaint.v(1.0) * SailPaint.height() < SailPaint.CLOTH && SailPaint.edge() * SailPaint.height() > SailPaint.CLOTH, "the cloth over its edges' strip");
    }

    /** How many opaque pixels of cell {@code c}'s cloth are not {@code rgb} at some brightness. */
    static int hue(int[] sheet, int wide, int c, int rgb) {
        int off = 0;
        double light = Math.max(1.0, 0.299 * (rgb >> 16 & 0xFF) + 0.587 * (rgb >> 8 & 0xFF) + 0.114 * (rgb & 0xFF));
        for (int y = 0; y < SailPaint.CLOTH; y++) {
            for (int x = 0; x < SailPaint.CLOTH; x++) {
                int p = sheet[y * wide + c * SailPaint.CLOTH + x];
                if (p >>> 24 < 128) {
                    continue;
                }
                double k = (0.299 * (p >> 16 & 0xFF) + 0.587 * (p >> 8 & 0xFF) + 0.114 * (p & 0xFF)) / light;
                double d = Math.abs((p >> 16 & 0xFF) - Math.min(255.0, (rgb >> 16 & 0xFF) * k)) + Math.abs((p >> 8 & 0xFF) - Math.min(255.0, (rgb >> 8 & 0xFF) * k))
                    + Math.abs((p & 0xFF) - Math.min(255.0, (rgb & 0xFF) * k));
                off += d > 60.0 ? 1 : 0;
            }
        }
        return off;
    }

    /** A ship saved when her plain sails were painted together: the sails that showed the paint keep it, the others stay as they were. */
    static void old(ShipType t) {
        int group = SailPaint.group(t);
        Check.that(group >= 0, t.id + ": her saves' sail paint is found");
        int[] paint = ShipLook.originalPaint(t);
        byte[] none = ShipLook.blankFlag();
        byte[] flag = ShipLook.blankFlag();
        flag[40] = 3;
        Check.that(SailPaint.plain(SailPaint.fromPaint(t, paint, none, 0)), t.id + ": never painted: as built");
        paint[group] = 0x224466;
        int[] each = SailPaint.fromPaint(t, paint, none, 0);
        Check.that(SailPaint.valid(t, each), t.id + ": a save's paint read into sails");
        for (int i = 0; i < each.length; i++) {
            boolean banner = Arrays.equals(t.sails.get(i).tile(), t.emblemTile);
            boolean swatch = t.sails.get(i).tile()[1] < 256;
            Check.that(SailPaint.colour(each[i]) == (banner || swatch ? -1 : 0x224466), t.id + ": " + t.sails.get(i).name() + " as it was seen");
        }
        if (t.sailCloth != null) {
            int[] plain = SailPaint.fromPaint(t, paint, none, ShipLook.PLAIN);
            Check.that(Arrays.stream(plain).allMatch(v -> SailPaint.colour(v) == 0x224466), t.id + ": in plain cloth every sail was painted");
        }
        int[] under = SailPaint.fromPaint(t, paint, flag, 0);
        for (int i = 0; i < under.length; i++) {
            int[] tile = t.sails.get(i).tile();
            Check.that(t.flagTiles.stream().noneMatch(q -> Arrays.equals(q, tile)) || under[i] == 0, t.id + ": a sail under her flag stays her flag");
        }
    }

    /** The menu: one sail or all of them, any colour, the banner on or off, as built again, never a press outside the panel. */
    static void menu(ShipType t) throws Exception {
        atlas(t, "standard");
        for (ShipType.Rig rig : t.rigs) {
            for (int[] size : new int[][] {{427, 240}, {640, 360}, {960, 540}}) {
                CreationView.Layout l = CreationView.Layout.of(size[0], size[1]);
                ShipyardView.State s = new ShipyardView.State();
                s.tab = ShipyardView.STYLE;
                s.style = ShipyardView.SAILS;
                fill(s, t, rig.id());
                String at = t.id + " " + rig.id() + " at " + size[0] + ": ";
                int n = s.sailsShown.size();
                Check.that(n == t.sails.stream().filter(q -> q.rigs().contains(rig.id())).count() && n > 0, at + n + " sails listed");
                Check.that(s.groupNames.stream().noneMatch(g -> g.startsWith("Sails")) && s.groupNames.size() == t.paintGroups.size() - 1, at + "none left in the Paint part");
                Set<String> found = new HashSet<>();
                CreationView.Layout f = ShipyardView.frame(l, s);
                for (int y = 0; y < size[1]; y++) {
                    for (int x = 0; x < size[0]; x++) {
                        String word = ShipyardView.at(l, s, x, y);
                        if (word != null) {
                            found.add(word);
                            Check.that(x >= f.x0() && x < f.x1() && y >= f.y0() && y < f.y1(), at + word + " inside the panel");
                        }
                    }
                }
                for (int i = 0; i <= n; i++) {
                    Check.that(found.contains("sail:" + i), at + "sail " + i + " can be pressed");
                }
                Check.that(found.containsAll(Set.of("banner", "sv", "hue", "hex", "original", "preset:0", "preset:15", "style:2", "style:5")), at + "and all of the picker: " + found);
                // all black, one of them white
                ShipyardView.click(l, s, "sail:0", 0, 0);
                ShipyardView.click(l, s, "preset:3", 0, 0);
                for (int i : s.sailsShown) {
                    Check.that(SailPaint.colour(s.sailPaint[i]) == ShipLook.PRESETS[3], at + "all sails at once");
                }
                ShipyardView.click(l, s, "sail:" + n, 0, 0);
                ShipyardView.click(l, s, "preset:0", 0, 0);
                int last = s.sailsShown.get(n - 1);
                for (int i : s.sailsShown) {
                    Check.that(SailPaint.colour(s.sailPaint[i]) == ShipLook.PRESETS[i == last ? 0 : 3], at + "one alone");
                }
                fill(s, t, rig.id());
                Check.that(s.changed && SailPaint.valid(t, s.sailPaint), at + "a draft to apply");
                int[] before = s.sailPaint.clone();
                ShipyardView.click(l, s, "banner", 0, 0);
                Check.that(SailPaint.bare(s.sailPaint[last]) == s.sailCarries[last] && SailPaint.colour(s.sailPaint[last]) == ShipLook.PRESETS[0], at + "its banner hidden where it has one");
                ShipyardView.click(l, s, "banner", 0, 0);
                Check.that(Arrays.equals(before, s.sailPaint), at + "and shown again");
                ShipyardView.click(l, s, "original", 0, 0);
                Check.that(s.sailPaint[last] == SailPaint.AS_BUILT, at + "as built again");
                ShipyardView.click(l, s, "revert", 0, 0);
                fill(s, t, rig.id());
                Check.that(!s.changed && SailPaint.plain(s.sailPaint), at + "all of it taken back");
                // painting a part of her never touches a sail, and the other way round
                ShipyardView.click(l, s, "style:" + ShipyardView.PAINT, 0, 0);
                ShipyardView.click(l, s, "preset:7", 0, 0);
                Check.that(SailPaint.plain(s.sailPaint) && s.paint[0] == ShipLook.PRESETS[7], at + "the Paint part paints her");
            }
        }
    }

    private static void fill(ShipyardView.State s, ShipType t, String rig) {
        ShipyardView.fill(s, t, rig, Set.of(), Map.of(), 1.0F, false, false, false, m -> 0, null, null, "", base, w, h);
    }

    /** What a hull made into another carries: a sail of the same bone its own, a new one the like sail's of the nearest mast. */
    static void carry() {
        for (String from : ShipTypes.IDS) {
            for (String to : ShipTypes.IDS) {
                ShipType a = ShipTypes.get(from);
                ShipType b = ShipTypes.get(to);
                int[] black = SailPaint.blank(a);
                Arrays.fill(black, SailPaint.coloured(0, 0x101010));
                int[] got = SailPaint.carry(a, black, b);
                Check.that(SailPaint.valid(b, got) && Arrays.stream(got).allMatch(v -> v == black[0]), from + " to " + to + ": black sails on every mast");
                int[] each = SailPaint.blank(a);
                for (int i = 0; i < each.length; i++) {
                    each[i] = SailPaint.coloured(0, 0x100000 * i + 0x55);
                }
                int[] kept = SailPaint.carry(a, each, b);
                for (int i = 0; i < kept.length; i++) {
                    for (int j = 0; j < each.length; j++) {
                        if (a.sails.get(j).bone().equals(b.sails.get(i).bone())) {
                            Check.that(kept[i] == each[j], from + " to " + to + ": " + b.sails.get(i).name() + " keeps its own");
                        }
                    }
                }
                Check.that(SailPaint.plain(SailPaint.carry(a, SailPaint.blank(a), b)) && SailPaint.plain(SailPaint.carry(a, new int[] {1, 2, 3, 4, 5, 6, 7}, b)),
                    from + " to " + to + ": as built stays so, and nonsense is not carried");
            }
        }
    }

    static void wiring() throws Exception {
        String ship = Files.readString(SRC.resolve("fleet/FleetShip.java"));
        Check.that(ship.contains("tag.m_128385_(\"sailpaint\", this.sailPaint)") && ship.contains("SailPaint.valid(bare, each) ? each : SailPaint.blank(bare)")
            && ship.contains("SailPaint.fromPaint(bare, this.paint, this.flownFlag(), this.sails)"), "saved and synced with her outfit, checked as it is read, an older save read");
        String yard = Files.readString(SRC.resolve("server/ShipyardServer.java"));
        Check.that(yard.contains("SailPaint.valid(ship.type.bare, sails)") && yard.contains("ship.sailPaint = sails.clone();")
            && yard.contains("grown.sailPaint = com.hexhaki.piece.fleet.SailPaint.carry("), "the server checks them, and a bigger hull carries them");
        String packet = Files.readString(SRC.resolve("network/C2SShipLook.java"));
        Check.that(packet.contains("Math.min(com.hexhaki.piece.fleet.SailPaint.MOST, buf.readByte())"), "bounded on the wire");
        String textures = Files.readString(SRC.resolve("client/fleet/ShipTextures.java"));
        Check.that(textures.contains("all.addAll(SEWN.keySet())") && textures.indexOf("unsew(shipId);") > 0, "a sheet is let go with its ship");
        String geo = Files.readString(SRC.resolve("client/fleet/LitGeo.java"));
        Check.that(geo.indexOf("if (this.backTile >= 0) {") > 0 && geo.indexOf("if (this.backTile >= 0) {") < geo.indexOf("} else if (this.part == CLOTH) {"),
            "a leather back stays leather whatever the sail's colour");
        String screen = Files.readString(SRC.resolve("client/fleet/ShipyardScreen.java"));
        Check.that(screen.contains("ship.previewSails = null;") && screen.contains("this.state.appliedSails.clone()"), "a trial not applied is dropped, and a name saved alone applies none");
    }
}
