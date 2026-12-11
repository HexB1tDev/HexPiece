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

import java.util.ArrayList;
import java.util.List;

/**
 * 5.0.4 (the owner: "make at least like a hammer to change the upgrades like with a custom menu like in the same style as the others
 * menus we got"): the shipwright's menu, drawn (pure: previewed by tools/preview/UiPreview "shipyard", run by client/fleet/ShipyardScreen).
 * The start menu's parchment over the sea at dusk, the ship's name over it and three tabs:
 * <ul>
 *   <li>Fittings: every outfit slot she has (her deck cannons and turrets, berths, cargo chests), fitted or empty, what fitting it costs,
 *       Fit or Remove; a long list scrolls (the wheel, or the arrows).</li>
 *   <li>Hull: what she is, the next hull of her line and what trading up costs (or why she cannot), and her rigs.</li>
 *   <li>Look: her fitting choices (her figurehead, her stern, her lanterns, ...), each a row of choices.</li>
 * </ul>
 * Every cost is shown in her owner's materials, what is missing in red; a button one cannot use yet is greyed. The menu only asks: the
 * server checks everything again (server/ShipyardServer).
 */
public final class ShipyardView {
    private ShipyardView() {
    }

    /** One material line: its words ("6 iron ingots") and whether one has enough. */
    public record Cost(String text, boolean enough) {
    }

    /** One outfit slot as the menu shows it. */
    public record Slot(String kind, String place, boolean fitted, List<Cost> cost) {
    }

    /** One rig: its name, whether she carries it, its cost. */
    /**
     * 5.1.8, 5.2.4: a piece in the Furniture tab: its id and name, its kind, what it is made of (each part with whether one has enough),
     * how many one carries, and where it goes ("2 × 3 squares of her floor", "a wall of hers", fleet/Dockyard.where).
     */
    /**
     * 5.2.6: one of the owner's carvings in the Figurehead tab: its id, name and group, whether it is colossal, what its button does for
     * her now (fleet/Figureheads.press), what that takes and how many one carries.
     */
    public record Carve(String id, String name, String group, boolean colossal, int press, List<Cost> cost, int held) {
    }

    public record Furnish(String id, String name, String category, List<Cost> cost, int held, String where) {
    }

    /** 5.5.4: one hull shape she may wear: its name, how it sails ("+10% speed, ..."), whether she wears it, what refitting to it takes. */
    public record Shape(String name, String traits, boolean worn, List<Cost> cost) {
    }

    public record Rig(String name, boolean current, List<Cost> cost) {
    }

    /** One fitting slot: its name, its choices' names (the standard first), the one chosen. */
    public record Option(String name, List<String> choices, int chosen) {
    }

    public static final String[] TABS = {"Fittings", "Hull", "Look", "Paint", "Flag", "Furniture", "Figurehead", "Shape"};
    /** 5.0.5: the tabs drawn docked to the left of the screen, her ship (and her colours tried on her) seen beside them. */
    public static final int PAINT = 3;
    public static final int FLAG = 4;
    /**
     * 5.1.8 (the owner: "I want the menu more interactive"), 5.2.4 (the owner: "No fixed places, no auto placing. The user crafts it on
     * the menu and places it wherever they please"): her furniture, each piece of the cabin collection crafted into one's pack with one
     * press (fleet/Shipwright.FURNISH), then set by hand on her squares (client/fleet/FurnitureAim); sorted by kind.
     */
    public static final int FURNITURE = 5;
    /**
     * 5.2.6 (the owner: "These are figureheads for the ships. They can be included, bought, purchased, crafted. They are replacements for
     * the ones in the front that can be like upgradable"): the owner's carvings by group, each carved from its materials into one's pack,
     * fitted to her bow, taken off, or carved up into its colossal one; a carving clicked is tried on her (docked left: she shows beside).
     */
    public static final int FIGUREHEAD = 6;
    /** 5.5.4 (the hull collection): her hull's shape (fleet/ShipType.Shell), docked beside her as she tries each on. */
    public static final int SHAPE = 7;
    /** The flag's tools. */
    public static final int BRUSH = 0;
    public static final int BIG = 1;
    public static final int FILL = 2;

    /** What the menu shows: her, her slots, rigs, fittings and upgrade; the tab open and the list's scroll. */
    public static final class State {
        public String name = "";
        public String hull = "";
        public String side = "pirate";
        public int tier = 1;
        public float health = 1.0F;
        public final List<Slot> slots = new ArrayList<>();
        public final List<Rig> rigs = new ArrayList<>();
        public final List<Option> options = new ArrayList<>();
        public String next;
        public List<Cost> nextCost = List.of();
        public String nextBlocked;
        /** 5.4.1: what mending her whole hull at once costs (empty: she is whole), and whether she is sinking (past mending). */
        public List<Cost> mendCost = List.of();
        public boolean sinking;
        public boolean creative;
        public int tab;
        public int scroll;
        /**
         * 5.1.3: the Look tab's own scroll; her livery and sail cloth (set by the screen before {@link #fill}) and the rows they have at
         * the top of the Look tab (-1: none for her).
         */
        public int lookScroll;
        public int livery;
        public int sails;
        public int liveryRow = -1;
        public int sailRow = -1;
        // 5.0.5: her look (fleet/ShipLook) as the menu edits it: the draft tried on her, and her name
        /** Her own name ("" for none) and her hull's. */
        public String shipName = "";
        /** The type the draft was made for (a trade-up starts it again). */
        public String lookType;
        public int[] paint = new int[0];
        public byte[] flag = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        /**
         * 5.5.5: the crew's banner (null: none set, or no crew), whether one is in a crew, and whether one may set its banner (its
         * captain or an officer): the Flag tab's crew row.
         */
        public byte[] crewBanner;
        public boolean crewIn;
        public boolean crewSets;
        /** Whether the draft differs from her look as applied. */
        public boolean changed;
        public final List<String> groupNames = new ArrayList<>();
        /** Each paint group's colour as built (its swatch's mean). */
        public int[] groupBase = new int[0];
        public int group;
        public int groupScroll;
        /** The colour picker: hue (0..360), saturation and value (0..1). */
        public double[] hsv = {0, 0, 0};
        public boolean hexEdit;
        public String hexText = "";
        /** The flag: each cell's cloth shading, the brush colour (0 the cloth, 1..16 the palette), the tool, mirroring, undo and redo. */
        public double[] shade;
        public byte colour = 6;
        public int tool = BRUSH;
        public boolean mirror;
        public final java.util.ArrayDeque<byte[]> undo = new java.util.ArrayDeque<>();
        public final java.util.ArrayDeque<byte[]> redo = new java.util.ArrayDeque<>();
        /** "Clear" asks again until this time (the menu's seconds). */
        public double clearArmed = -1;
        /** The name being typed (null: not renaming). */
        public String nameText;
        /** What the mouse is dragging: "sv", "hue", "cell" or null. */
        public String dragging;
        /** The menu's clock (seconds), as last drawn. */
        public double time;
        /** Her look as applied (for Revert, and a name saved alone). */
        public int[] appliedPaint = new int[0];
        public byte[] appliedFlag = com.hexhaki.piece.fleet.ShipLook.blankFlag();
        /** Each flag cell's cloth colour as built (ARGB). */
        public int[] cloth;
        /** 5.1.8: the Furniture tab: every piece, the kinds ("All" first) and the one shown, its list's scroll. */
        public final List<Furnish> furniture = new ArrayList<>();
        public final List<String> kinds = new ArrayList<>();
        public int kind;
        public int furnitureScroll;
        /** 5.2.6: the Figurehead tab: every carving, its groups ("All" first) and the one shown, its scroll, hers, the one tried on her. */
        public final List<Carve> carvings = new ArrayList<>();
        public final List<String> carvingGroups = new ArrayList<>();
        public int carvingGroup;
        public int carvingScroll;
        public String fitted = "";
        /** The carving tried on her (null: none). */
        public String trial;
        /** 5.5.4: her hull shapes, the one tried on her in the Shape tab (-1 none), its scroll. */
        public final List<Shape> shapes = new ArrayList<>();
        public int shapeTrial = -1;
        public int shapeScroll;
        /** The row last pressed and until when it shines (the menu's seconds): the press answered at once, before the server's word. */
        public String pressed;
        public double pressedUntil;
        /** 5.2.6: the tabs' labels as last drawn and their buttons' widths (measured in the font they are drawn in; null: not drawn yet). */
        String[] tabLabels;
        int[] tabWidths;
    }

    /** A slot kind's place in the Fittings list: guns, then turrets, berths, chests. */
    static int rank(String kind) {
        return switch (kind) {
            case "deck_cannon_kit" -> 0;
            case "triple_turret_kit" -> 1;
            case "berth_kit" -> 2;
            case "cargo_chest_kit" -> 3;
            default -> 4;
        };
    }

    /**
     * The menu filled from a ship as she is (pure: the screen fills it from her every frame, the preview from samples): her bare hull,
     * her rig, installed slots and fitting choices, her health, whether one plays in creative, whether she is sinking or manned, and how
     * much of each material ({@link com.hexhaki.piece.fleet.Shipwright.Part#material()}) one has. Returns the list's rows' slots (each
     * row's index in her outfit slots).
     */
    public static List<Integer> fill(State s, com.hexhaki.piece.fleet.ShipType bare, String rig, java.util.Set<String> installed,
        java.util.Map<String, String> options, float health, boolean creative, boolean sinking, boolean manned,
        java.util.function.ToIntFunction<String> have) {
        return fill(s, bare, rig, installed, options, health, creative, sinking, manned, have, null, null, "", null, 0, 0);
    }

    /**
     * 5.0.5: the same with her look: her applied paint and flag (null: as built), her name, and her atlas (ARGB, w x h; null if it
     * cannot be read: the groups' colours then grey) for the groups' colours as built and the flag's cloth. The draft starts from her
     * look the first time (and again for a new hull); after that it is the menu's until applied or reverted.
     */
    public static List<Integer> fill(State s, com.hexhaki.piece.fleet.ShipType bare, String rig, java.util.Set<String> installed,
        java.util.Map<String, String> options, float health, boolean creative, boolean sinking, boolean manned,
        java.util.function.ToIntFunction<String> have, int[] paint, byte[] flag, String name, int[] atlas, int atlasW, int atlasH) {
        bare = bare.bare;
        com.hexhaki.piece.fleet.ShipType hull = bare;
        int[] applied = paint != null && paint.length == bare.paintGroups.size() ? paint : com.hexhaki.piece.fleet.ShipLook.originalPaint(bare);
        byte[] appliedFlag = flag != null ? flag : com.hexhaki.piece.fleet.ShipLook.blankFlag();
        if (!bare.id.equals(s.lookType)) {
            s.lookType = bare.id;
            s.paint = applied.clone();
            s.flag = appliedFlag.clone();
            s.groupNames.clear();
            s.groupBase = new int[bare.paintGroups.size()];
            for (int i = 0; i < bare.paintGroups.size(); i++) {
                com.hexhaki.piece.fleet.ShipType.PaintGroup g = bare.paintGroups.get(i);
                // 5.1.7: her banner sails are her flag, never painted: the group paints her plain sails (and her banner sails only
                // when plain cloth takes their banner away)
                boolean sails = g.id().equals("sails");
                // 5.1.8: the brigs' and flagships' other square sails are her flag too once one is drawn (ShipType.flagTiles); the
                // starters' plain cloth was their jib alone; 5.4.2: their jib is gone (fleet/ShipPose.GONE), so the group paints their
                // square sail once plain cloth takes its banner away
                String sailsName = bare.flagTiles.size() > 1 ? "Sails (until a flag is drawn)" : "Sails (plain cloth)";
                s.groupNames.add(sails && bare.emblemTile != null ? sailsName : g.where().isEmpty() || sails ? g.name() : g.name() + " - " + g.where());
                s.groupBase[i] = atlas == null ? 0x808080 : com.hexhaki.piece.fleet.ShipLook.meanColour(atlas, atlasW, atlasH,
                    com.hexhaki.piece.fleet.ShipLook.outside(g.rects(), sails ? bare.emblemTile : null));
            }
            s.shade = atlas == null ? null : com.hexhaki.piece.fleet.ShipLook.foldShade();
            s.cloth = atlas == null ? null : clothColours(atlas, atlasW, atlasH);
            s.group = 0;
            s.groupScroll = 0;
            pickGroup(s, 0);
            s.undo.clear();
            s.redo.clear();
        }
        s.changed = !java.util.Arrays.equals(s.paint, applied) || !java.util.Arrays.equals(s.flag, appliedFlag);
        s.appliedPaint = applied;
        s.appliedFlag = appliedFlag;
        s.shipName = name == null ? "" : name;
        s.name = s.shipName.isEmpty() ? bare.name : s.shipName;
        s.hull = bare.name;
        s.side = bare.side;
        s.tier = bare.tier;
        s.health = health;
        s.creative = creative;
        s.sinking = sinking;
        float strength = bare.hullStrength;
        s.mendCost = costs(com.hexhaki.piece.fleet.Mending.cost(Math.max(0.0F, Math.min(1.0F, health)) * strength, strength), have);
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i < bare.slots.size(); i++) {
            order.add(i);
        }
        order.sort(java.util.Comparator.comparingInt((Integer i) -> rank(hull.slots.get(i).kind())).thenComparing(i -> hull.slots.get(i).socket()));
        s.slots.clear();
        for (int i : order) {
            com.hexhaki.piece.fleet.ShipType.Slot slot = bare.slots.get(i);
            s.slots.add(new Slot(com.hexhaki.piece.fleet.Shipwright.kindName(slot.kind()), com.hexhaki.piece.fleet.Shipwright.slotName(slot.socket()),
                installed.contains(slot.socket()), costs(com.hexhaki.piece.fleet.Shipwright.kit(slot.kind()), have)));
        }
        s.rigs.clear();
        for (com.hexhaki.piece.fleet.ShipType.Rig r : bare.rigs) {
            s.rigs.add(new Rig("working".equals(r.id()) ? "Working rig" : com.hexhaki.piece.fleet.Shipwright.choiceName(r.id()) + " rig",
                r.id().equals(rig), costs(com.hexhaki.piece.fleet.Shipwright.rig(r), have)));
        }
        s.options.clear();
        // 5.1.3: her livery (the pack's alternate atlas) and her sail cloth (where the pack gives a plain tile), first
        s.liveryRow = -1;
        s.sailRow = -1;
        if (bare.liveries.size() > 1) {
            List<String> names = new ArrayList<>();
            for (String livery : bare.liveries) {
                names.add(com.hexhaki.piece.fleet.Shipwright.choiceName(livery));
            }
            s.liveryRow = s.options.size();
            s.options.add(new Option("Livery", names, Math.max(0, Math.min(names.size() - 1, s.livery))));
        }
        if (bare.sailCloth != null) {
            s.sailRow = s.options.size();
            s.options.add(new Option("Sail cloth", List.of("Heraldic", "Plain"), s.sails == com.hexhaki.piece.fleet.ShipLook.PLAIN ? 1 : 0));
        }
        for (java.util.Map.Entry<String, java.util.Map<String, List<String>>> e : bare.optionBones.entrySet()) {
            List<String> names = new ArrayList<>();
            names.add(com.hexhaki.piece.fleet.Shipwright.choiceName("default"));
            List<String> choices = new ArrayList<>(e.getValue().keySet());
            choices.remove("default");
            int chosen = 0;
            for (int m = 0; m < choices.size(); m++) {
                names.add(com.hexhaki.piece.fleet.Shipwright.choiceName(choices.get(m)));
                if (choices.get(m).equals(options.get(e.getKey()))) {
                    chosen = m + 1;
                }
            }
            s.options.add(new Option(com.hexhaki.piece.fleet.Shipwright.choiceName(e.getKey()), names, chosen));
        }
        com.hexhaki.piece.fleet.ShipType next = bare.upgradeTo == null ? null : com.hexhaki.piece.fleet.ShipTypes.get(bare.upgradeTo);
        s.next = next == null ? null : next.name;
        // 5.1.2: less the trade-in allowance of her as she is (fleet/Shipyard.commission)
        s.nextCost = next == null ? List.of() : costs(com.hexhaki.piece.fleet.Shipyard.commission(bare, next, s.health), have);
        s.nextBlocked = next == null ? null : com.hexhaki.piece.fleet.Shipwright.upgradeBlocked(bare, sinking, manned);
        return order;
    }

    public static List<Cost> costs(List<com.hexhaki.piece.fleet.Shipwright.Part> parts, java.util.function.ToIntFunction<String> have) {
        List<Cost> out = new ArrayList<>();
        for (com.hexhaki.piece.fleet.Shipwright.Part part : parts) {
            out.add(new Cost(com.hexhaki.piece.fleet.Shipwright.materialName(part.material(), part.count()),
                have.applyAsInt(part.material()) >= part.count()));
        }
        return out;
    }

    /** The row height of the lists, and the content box. */
    static final int ROW = 26;

    /** The menu's panel: the parchment in the middle, or (Paint and Flag) docked to the left so her ship shows beside it. */
    public static CreationView.Layout frame(CreationView.Layout l, State s) {
        if (s.tab < PAINT || s.tab == FURNITURE) {
            return l;
        }
        int w = Math.min(330, Math.max(280, l.width() / 2 - 10));
        return new CreationView.Layout(l.width(), l.height(), 10, l.y0(), Math.min(l.width() - 10, 10 + w), l.y1());
    }

    static int[] content(CreationView.Layout l) {
        return new int[] {l.x0() + 14, l.y0() + 56, l.x1() - 14, l.y1() - 30};
    }

    /**
     * 5.2.6 (seven tabs: equal buttons left "Fur" and "Fig" in Minecraft's font): the tabs' labels, the first set whose buttons, each as
     * wide as its label, fit across her menu: in full, then the Furniture tab's shortened, then the longest three.
     */
    static final String[][] TAB_LABELS = {TABS, {"Fittings", "Hull", "Look", "Paint", "Flag", "Furn.", "Figurehead", "Shape"},
        {"Fit.", "Hull", "Look", "Paint", "Flag", "Furn.", "Fig.", "Shape"},
        // 5.5.4: eight tabs on a small screen's docked menu (GUI scale 3 at 720p)
        {"Fit", "Hull", "Look", "Pnt", "Flag", "Fur", "Fig", "Shp"}};
    static final int TAB_GAP = 3;
    static final int TAB_PAD = 8;

    /** The tabs' labels and widths measured in {@code c}'s font, kept in {@code s} for the mouse (at). */
    static void measureTabs(UiCanvas c, CreationView.Layout l, State s) {
        int room = l.x1() - l.x0() - 24 - TAB_GAP * (TABS.length - 1);
        for (int k = 0; k < TAB_LABELS.length; k++) {
            int[] w = new int[TABS.length];
            int total = 0;
            for (int i = 0; i < TABS.length; i++) {
                w[i] = c.width(TAB_LABELS[k][i]) + TAB_PAD;
                total += w[i];
            }
            if (total <= room || k == TAB_LABELS.length - 1) {
                if (total > room) {
                    // (narrower still: every button the same share, its label cut to it)
                    java.util.Arrays.fill(w, room / TABS.length);
                }
                s.tabLabels = TAB_LABELS[k];
                s.tabWidths = w;
                return;
            }
        }
    }

    static int[] tab(CreationView.Layout l, State s, int i) {
        if (s == null || s.tabWidths == null) {
            // (before the menu is first drawn: equal buttons)
            int gap = 6;
            int w = Math.min(80, (l.x1() - l.x0() - 24 - gap * (TABS.length - 1)) / TABS.length);
            int total = TABS.length * w + (TABS.length - 1) * gap;
            int x = (l.x0() + l.x1()) / 2 - total / 2 + i * (w + gap);
            return new int[] {x, l.y0() + 32, x + w, l.y0() + 48};
        }
        int total = (TABS.length - 1) * TAB_GAP;
        for (int w : s.tabWidths) {
            total += w;
        }
        int x = (l.x0() + l.x1()) / 2 - total / 2;
        for (int k = 0; k < i; k++) {
            x += s.tabWidths[k] + TAB_GAP;
        }
        return new int[] {x, l.y0() + 32, x + s.tabWidths[i], l.y0() + 48};
    }

    static int[] close(CreationView.Layout l) {
        return new int[] {l.x1() - 102, l.y1() - 24, l.x1() - 12, l.y1() - 8};
    }

    /** How many list rows fit, and the most it may scroll. */
    public static int rows(CreationView.Layout l) {
        int[] box = content(l);
        return Math.max(1, (box[3] - box[1]) / ROW);
    }

    public static int maxScroll(CreationView.Layout l, State s) {
        if (s.tab == FURNITURE) {
            return Math.max(0, shown(s).size() - furnitureRows(l, s));
        }
        if (s.tab == FIGUREHEAD) {
            return Math.max(0, shownCarvings(s).size() - carvingRows(l, s));
        }
        if (s.tab == SHAPE) {
            return Math.max(0, s.shapes.size() - shapeRows(l));
        }
        return Math.max(0, (s.tab == 2 ? s.options.size() : s.slots.size()) - rows(l));
    }

    /** 5.1.3: the Look tab's fitting rows, for her options' order (her livery and sail cloth rows not counted). */
    public static int optionIndex(State s, int row) {
        return row - (s.liveryRow >= 0 ? 1 : 0) - (s.sailRow >= 0 ? 1 : 0);
    }

    static int[] button(int[] row) {
        return new int[] {row[2] - 70, row[1] + 4, row[2] - 4, row[3] - 4};
    }

    static boolean affordable(State s, List<Cost> cost) {
        if (s.creative) {
            return true;
        }
        for (Cost c : cost) {
            if (!c.enough()) {
                return false;
            }
        }
        return true;
    }

    /** The choice boxes of an option row (x0, y0, x1, y1 each). */
    static int[][] choiceBoxes(int[] row, int count) {
        int left = row[0] + 110;
        int gap = 4;
        int w = Math.max(40, Math.min(96, (row[2] - left - gap * (count - 1)) / Math.max(1, count)));
        int[][] out = new int[count][];
        for (int i = 0; i < count; i++) {
            int x = left + i * (w + gap);
            out[i] = new int[] {x, row[1] + 4, x + w, row[3] - 4};
        }
        return out;
    }

    /**
     * What is under the mouse: "tab:N", "close", "fit:N" / "remove:N" (the slot's index in the list), "up", "down", "upgrade",
     * "rig:N", "option:N:M" (fitting N's choice M; 0 its standard), or null.
     */
    public static String at(CreationView.Layout l, State s, double x, double y) {
        l = frame(l, s);
        for (int i = 0; i < TABS.length; i++) {
            if (CreationView.inside(tab(l, s, i), x, y)) {
                return "tab:" + i;
            }
        }
        if (CreationView.inside(close(l), x, y)) {
            return "close";
        }
        if (s.changed && CreationView.inside(applyButton(l), x, y)) {
            return "apply";
        }
        if (s.changed && CreationView.inside(revertButton(l), x, y)) {
            return "revert";
        }
        int[] box = content(l);
        if (s.tab == PAINT) {
            return atPaint(l, s, x, y);
        }
        if (s.tab == FLAG) {
            return atFlag(l, s, x, y);
        }
        if (s.tab == FURNITURE) {
            return atFurniture(l, s, x, y);
        }
        if (s.tab == FIGUREHEAD) {
            return atFigurehead(l, s, x, y);
        }
        if (s.tab == SHAPE) {
            return atShape(l, s, x, y);
        }
        if (s.tab == 1) {
            if (CreationView.inside(renameButton(l), x, y)) {
                return s.nameText == null ? "rename" : "name-save";
            }
        }
        if (s.tab == 0) {
            int rows = rows(l);
            for (int r = 0; r < rows && s.scroll + r < s.slots.size(); r++) {
                int[] row = {box[0], box[1] + r * ROW, box[2] - 12, box[1] + (r + 1) * ROW - 2};
                if (CreationView.inside(button(row), x, y)) {
                    int i = s.scroll + r;
                    return (s.slots.get(i).fitted() ? "remove:" : "fit:") + i;
                }
            }
            if (maxScroll(l, s) > 0 && x >= box[2] - 10 && x < box[2]) {
                return y < (box[1] + box[3]) / 2.0 ? "up" : "down";
            }
        } else if (s.tab == 1) {
            if (!s.mendCost.isEmpty() && CreationView.inside(mendButton(l), x, y)) {
                return "mend";
            }
            if (CreationView.inside(upgradeButton(l), x, y)) {
                return "upgrade";
            }
            for (int i = 0; i < s.rigs.size(); i++) {
                if (CreationView.inside(button(rigRow(l, i)), x, y)) {
                    return "rig:" + i;
                }
            }
        } else {
            int rows = rows(l);
            boolean scrolls = maxScroll(l, s) > 0;
            for (int r = 0; r < rows && s.lookScroll + r < s.options.size(); r++) {
                int i = s.lookScroll + r;
                int[] row = {box[0], box[1] + r * ROW, box[2] - (scrolls ? 12 : 0), box[1] + (r + 1) * ROW - 2};
                int[][] boxes = choiceBoxes(row, s.options.get(i).choices().size());
                for (int m = 0; m < boxes.length; m++) {
                    if (CreationView.inside(boxes[m], x, y)) {
                        return "option:" + i + ":" + m;
                    }
                }
            }
            if (scrolls && x >= box[2] - 10 && x < box[2]) {
                return y < (box[1] + box[3]) / 2.0 ? "up" : "down";
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------------ 5.0.5: her look

    static int[] applyButton(CreationView.Layout l) {
        return new int[] {l.x1() - 172, l.y1() - 24, l.x1() - 108, l.y1() - 8};
    }

    static int[] revertButton(CreationView.Layout l) {
        return new int[] {l.x1() - 240, l.y1() - 24, l.x1() - 178, l.y1() - 8};
    }

    /** The Hull tab's Rename (or Save) button, on her name's line. */
    static int[] renameButton(CreationView.Layout l) {
        int[] box = content(l);
        return new int[] {box[2] - 64, box[1] - 2, box[2] - 4, box[1] + 11};
    }

    /** The Paint tab: the groups' list width, a row's height, the picker's left and its colour square's side. */
    static final int GROUP_ROW = 14;

    static int listWidth(CreationView.Layout l) {
        int[] box = content(l);
        return Math.min(130, (box[2] - box[0]) / 2 - 4);
    }

    static int groupRows(CreationView.Layout l) {
        int[] box = content(l);
        return Math.max(1, (box[3] - box[1]) / GROUP_ROW);
    }

    static int[] sv(CreationView.Layout l) {
        int[] box = content(l);
        int x = box[0] + listWidth(l) + 8;
        int side = Math.max(24, Math.min(Math.min(80, box[3] - box[1] - 44), box[2] - x - 18));
        return new int[] {x, box[1], x + side, box[1] + side};
    }

    static int[] hue(CreationView.Layout l) {
        int[] q = sv(l);
        return new int[] {q[2] + 4, q[1], q[2] + 12, q[3]};
    }

    static int[] preset(CreationView.Layout l, int i) {
        int[] q = sv(l);
        int x = q[0] + (i % 8) * 12;
        int y = q[3] + 4 + (i / 8) * 12;
        return new int[] {x, y, x + 10, y + 10};
    }

    static int[] hexBox(CreationView.Layout l) {
        int[] q = sv(l);
        return new int[] {q[0], q[3] + 30, q[0] + 52, q[3] + 43};
    }

    static int[] originalButton(CreationView.Layout l) {
        int[] q = sv(l);
        return new int[] {q[0] + 56, q[3] + 30, q[0] + 118, q[3] + 43};
    }

    static String atPaint(CreationView.Layout l, State s, double x, double y) {
        int[] box = content(l);
        int lw = listWidth(l);
        for (int r = 0; r < groupRows(l) && s.groupScroll + r < s.groupNames.size(); r++) {
            if (CreationView.inside(new int[] {box[0], box[1] + r * GROUP_ROW, box[0] + lw, box[1] + (r + 1) * GROUP_ROW - 1}, x, y)) {
                return "group:" + (s.groupScroll + r);
            }
        }
        if (s.groupNames.isEmpty()) {
            return null;
        }
        if (CreationView.inside(sv(l), x, y)) {
            return "sv";
        }
        if (CreationView.inside(hue(l), x, y)) {
            return "hue";
        }
        for (int i = 0; i < com.hexhaki.piece.fleet.ShipLook.PRESETS.length; i++) {
            if (CreationView.inside(preset(l, i), x, y)) {
                return "preset:" + i;
            }
        }
        if (CreationView.inside(hexBox(l), x, y)) {
            return "hex";
        }
        if (CreationView.inside(originalButton(l), x, y)) {
            return "original";
        }
        return null;
    }

    /** The flag canvas: its cells' side (pixels) and its box. */
    static int cell(CreationView.Layout l) {
        int[] box = content(l);
        return Math.max(3, Math.min((box[2] - box[0]) / com.hexhaki.piece.fleet.ShipLook.FLAG_W,
            (box[3] - box[1] - 36) / com.hexhaki.piece.fleet.ShipLook.FLAG_H));
    }

    static int[] canvas(CreationView.Layout l) {
        int[] box = content(l);
        int c = cell(l);
        int w = c * com.hexhaki.piece.fleet.ShipLook.FLAG_W;
        int x = (box[0] + box[2]) / 2 - w / 2;
        return new int[] {x, box[1], x + w, box[1] + c * com.hexhaki.piece.fleet.ShipLook.FLAG_H};
    }

    static int[] swatch(CreationView.Layout l, int i) {
        int[] box = content(l);
        int[] cv = canvas(l);
        int n = com.hexhaki.piece.fleet.ShipLook.PALETTE.length + 1;
        int step = Math.min(14, (box[2] - box[0]) / n);
        int x = (box[0] + box[2]) / 2 - step * n / 2 + i * step;
        return new int[] {x, cv[3] + 4, x + step - 2, cv[3] + 4 + step - 2};
    }

    static final String[] TOOLS = {"brush", "big", "fill", "mirror", "undo", "redo", "clear"};
    static final String[] TOOL_NAMES = {"Brush", "Big", "Fill", "Mirror", "Undo", "Redo", "Clear"};

    static int[] toolButton(CreationView.Layout l, int i) {
        int[] box = content(l);
        int[] sw = swatch(l, 0);
        int gap = 3;
        int w = (box[2] - box[0] - gap * (TOOLS.length - 1)) / TOOLS.length;
        int x = box[0] + i * (w + gap);
        return new int[] {x, sw[3] + 4, x + w, sw[3] + 18};
    }

    /** 5.5.5: the Flag tab's crew row (under the tools): Fly the crew's banner, Make it the crew's banner. */
    static int[] crewButton(CreationView.Layout l, int i) {
        int[] box = content(l);
        int[] tb = toolButton(l, 0);
        int half = (box[0] + box[2]) / 2;
        return i == 0 ? new int[] {box[0], tb[3] + 4, half - 2, tb[3] + 18} : new int[] {half + 2, tb[3] + 4, box[2], tb[3] + 18};
    }

    /** Whether the crew row is shown (in a crew, with room above Apply). */
    static boolean crewRow(CreationView.Layout l, State s) {
        return s.crewIn && crewButton(l, 0)[3] + 2 <= applyButton(l)[1];
    }

    static String atFlag(CreationView.Layout l, State s, double x, double y) {
        if (crewRow(l, s)) {
            if (s.crewBanner != null && CreationView.inside(crewButton(l, 0), x, y)) {
                return "crew:fly";
            }
            if (s.crewSets && CreationView.inside(crewButton(l, 1), x, y)) {
                return "crew:set";
            }
        }
        int[] cv = canvas(l);
        if (CreationView.inside(cv, x, y)) {
            int c = cell(l);
            int cx = Math.min(com.hexhaki.piece.fleet.ShipLook.FLAG_W - 1, (int) ((x - cv[0]) / c));
            int cy = Math.min(com.hexhaki.piece.fleet.ShipLook.FLAG_H - 1, (int) ((y - cv[1]) / c));
            return "cell:" + cx + ":" + cy;
        }
        for (int i = 0; i <= com.hexhaki.piece.fleet.ShipLook.PALETTE.length; i++) {
            if (CreationView.inside(swatch(l, i), x, y)) {
                return "pal:" + i;
            }
        }
        for (int i = 0; i < TOOLS.length; i++) {
            if (CreationView.inside(toolButton(l, i), x, y)) {
                return "tool:" + TOOLS[i];
            }
        }
        return null;
    }

    /** A paint group chosen: the picker set to its colour now. */
    static void pickGroup(State s, int i) {
        if (i < 0 || i >= s.paint.length) {
            return;
        }
        s.group = i;
        int c = s.paint[i] == com.hexhaki.piece.fleet.ShipLook.ORIGINAL ? s.groupBase[i] : s.paint[i];
        s.hsv = com.hexhaki.piece.fleet.ShipLook.toHsv(c);
        s.hexEdit = false;
    }

    static void colour(State s, int rgb) {
        if (s.group >= 0 && s.group < s.paint.length) {
            s.paint[s.group] = rgb & 0xFFFFFF;
        }
    }

    /** The picker's square and hue bar read at (x, y). */
    static void pick(CreationView.Layout l, State s, String what, double x, double y) {
        if ("sv".equals(what)) {
            int[] q = sv(l);
            s.hsv[1] = Math.max(0, Math.min(1, (x - q[0]) / (q[2] - q[0] - 1)));
            s.hsv[2] = Math.max(0, Math.min(1, 1 - (y - q[1]) / (q[3] - q[1] - 1)));
        } else {
            int[] q = hue(l);
            s.hsv[0] = Math.max(0, Math.min(359.9, 360 * (y - q[1]) / (q[3] - q[1])));
        }
        colour(s, com.hexhaki.piece.fleet.ShipLook.hsv(s.hsv[0], s.hsv[1], s.hsv[2]));
    }

    static void stroke(CreationView.Layout l, State s, double x, double y) {
        int[] cv = canvas(l);
        if (!CreationView.inside(cv, x, y)) {
            return;
        }
        int c = cell(l);
        int cx = Math.min(com.hexhaki.piece.fleet.ShipLook.FLAG_W - 1, (int) ((x - cv[0]) / c));
        int cy = Math.min(com.hexhaki.piece.fleet.ShipLook.FLAG_H - 1, (int) ((y - cv[1]) / c));
        com.hexhaki.piece.fleet.ShipLook.brush(s.flag, cx, cy, s.tool == BIG ? 2 : 1, s.mirror, s.colour);
    }

    static void remember(State s) {
        s.undo.push(s.flag.clone());
        while (s.undo.size() > 64) {
            s.undo.removeLast();
        }
        s.redo.clear();
    }

    /**
     * 5.0.5: a press at (x, y) on {@code what} (from {@link #at}) handled here (true), or left to the screen: "apply", "name-save",
     * "close", and the 5.0.4 actions.
     */
    public static boolean click(CreationView.Layout l, State s, String what, double x, double y) {
        l = frame(l, s);
        if (what == null) {
            s.hexEdit = false;
            return false;
        }
        if (!what.equals("hex")) {
            s.hexEdit = false;
        }
        if (what.startsWith("tab:")) {
            s.nameText = null;
        }
        if (what.startsWith("group:")) {
            pickGroup(s, Integer.parseInt(what.substring(6)));
            return true;
        }
        if (what.equals("sv") || what.equals("hue")) {
            pick(l, s, what, x, y);
            s.dragging = what;
            return true;
        }
        if (what.startsWith("preset:")) {
            int rgb = com.hexhaki.piece.fleet.ShipLook.PRESETS[Integer.parseInt(what.substring(7))];
            colour(s, rgb);
            s.hsv = com.hexhaki.piece.fleet.ShipLook.toHsv(rgb);
            return true;
        }
        if (what.equals("original")) {
            if (s.group < s.paint.length) {
                s.paint[s.group] = com.hexhaki.piece.fleet.ShipLook.ORIGINAL;
                pickGroup(s, s.group);
            }
            return true;
        }
        if (what.equals("hex")) {
            s.hexEdit = true;
            s.hexText = com.hexhaki.piece.fleet.ShipLook.hex(com.hexhaki.piece.fleet.ShipLook.hsv(s.hsv[0], s.hsv[1], s.hsv[2]));
            return true;
        }
        if (what.startsWith("cell:")) {
            String[] p = what.split(":");
            remember(s);
            if (s.tool == FILL) {
                com.hexhaki.piece.fleet.ShipLook.fill(s.flag, Integer.parseInt(p[1]), Integer.parseInt(p[2]), s.colour);
                if (s.mirror) {
                    com.hexhaki.piece.fleet.ShipLook.fill(s.flag, com.hexhaki.piece.fleet.ShipLook.FLAG_W - 1 - Integer.parseInt(p[1]),
                        Integer.parseInt(p[2]), s.colour);
                }
            } else {
                stroke(l, s, x, y);
                s.dragging = "cell";
            }
            return true;
        }
        if (what.startsWith("pal:")) {
            s.colour = (byte) Integer.parseInt(what.substring(4));
            return true;
        }
        if (what.equals("crew:fly") && s.crewBanner != null) {
            remember(s); // 5.5.5: the crew's banner as her draft (Apply flies it)
            s.flag = s.crewBanner.clone();
            return true;
        }
        if (what.startsWith("tool:")) {
            switch (what.substring(5)) {
                case "brush" -> s.tool = BRUSH;
                case "big" -> s.tool = BIG;
                case "fill" -> s.tool = FILL;
                case "mirror" -> s.mirror = !s.mirror;
                case "undo" -> {
                    if (!s.undo.isEmpty()) {
                        s.redo.push(s.flag.clone());
                        s.flag = s.undo.pop();
                    }
                }
                case "redo" -> {
                    if (!s.redo.isEmpty()) {
                        s.undo.push(s.flag.clone());
                        s.flag = s.redo.pop();
                    }
                }
                case "clear" -> {
                    if (s.clearArmed >= 0 && s.time <= s.clearArmed) {
                        remember(s);
                        s.flag = com.hexhaki.piece.fleet.ShipLook.blankFlag();
                        s.clearArmed = -1;
                    } else {
                        s.clearArmed = s.time + 3.0;
                    }
                }
                default -> {
                }
            }
            return true;
        }
        if (what.equals("revert")) {
            s.paint = s.appliedPaint.clone();
            s.flag = s.appliedFlag.clone();
            pickGroup(s, s.group);
            return true;
        }
        if (what.equals("rename")) {
            s.nameText = s.shipName;
            return true;
        }
        return click(l, s, what);
    }

    /** The mouse dragged to (x, y) with its button held: the colour square or hue bar followed, the brush drawn on. */
    public static void drag(CreationView.Layout l, State s, double x, double y) {
        l = frame(l, s);
        if ("sv".equals(s.dragging) || "hue".equals(s.dragging)) {
            pick(l, s, s.dragging, x, y);
        } else if ("cell".equals(s.dragging) && s.tab == FLAG) {
            stroke(l, s, x, y);
        }
    }

    public static void release(State s) {
        s.dragging = null;
    }

    /** A character typed: into her name or the colour's hex (true: taken). */
    public static boolean typed(State s, char ch) {
        if (s.nameText != null) {
            if (ch >= ' ' && ch != '\u00A7' && s.nameText.length() < com.hexhaki.piece.fleet.ShipLook.NAME_MAX) {
                s.nameText += ch;
            }
            return true;
        }
        if (s.hexEdit) {
            if ((Character.digit(ch, 16) >= 0 || ch == '#') && s.hexText.length() < 7) {
                s.hexText += Character.toUpperCase(ch);
            }
            return true;
        }
        return false;
    }

    /**
     * A key pressed (GLFW codes): Backspace, Enter, Escape while typing; Ctrl+Z / Ctrl+Y on the flag. Returns null (not taken), ""
     * (taken), or "name-save" (her name to be sent).
     */
    public static String key(State s, int key, boolean ctrl) {
        boolean back = key == 259;
        boolean enter = key == 257 || key == 335;
        boolean escape = key == 256;
        if (s.nameText != null) {
            if (back && !s.nameText.isEmpty()) {
                s.nameText = s.nameText.substring(0, s.nameText.length() - 1);
            } else if (enter) {
                return "name-save";
            } else if (escape) {
                s.nameText = null;
            }
            return back || enter || escape ? "" : null;
        }
        if (s.hexEdit) {
            if (back && !s.hexText.isEmpty()) {
                s.hexText = s.hexText.substring(0, s.hexText.length() - 1);
            } else if (enter) {
                int rgb = com.hexhaki.piece.fleet.ShipLook.parseHex(s.hexText);
                if (rgb >= 0) {
                    colour(s, rgb);
                    s.hsv = com.hexhaki.piece.fleet.ShipLook.toHsv(rgb);
                }
                s.hexEdit = false;
            } else if (escape) {
                s.hexEdit = false;
            }
            return back || enter || escape ? "" : null;
        }
        if (ctrl && s.tab == FLAG && (key == 90 || key == 89)) {
            click(CreationView.Layout.of(1, 1), s, key == 90 ? "tool:undo" : "tool:redo", 0, 0);
            return "";
        }
        return null;
    }

    /** The mouse wheel: the Paint tab's list, else the Fittings list. */
    public static void wheel(CreationView.Layout l, State s, double delta) {
        l = frame(l, s);
        if (s.tab == PAINT) {
            int max = Math.max(0, s.groupNames.size() - groupRows(l));
            s.groupScroll = Math.max(0, Math.min(max, s.groupScroll + (delta > 0 ? -1 : 1)));
        } else {
            click(l, s, delta > 0 ? "up" : "down");
        }
    }

    /** Each flag cell's cloth colour as built (the mean of its 3 x 3 pixels of the ensign), ARGB. */
    static int[] clothColours(int[] atlas, int w, int h) {
        // 5.1.4 (the owner: "the skull is always in the back"): the canvas's cloth is the ensign's own plain cloth, folds and all, no
        // emblem: what the drawn flag shows on her (fleet/ShipLook)
        int n = com.hexhaki.piece.fleet.ShipLook.FLAG_W * com.hexhaki.piece.fleet.ShipLook.FLAG_H;
        int[] out = new int[n];
        int field = com.hexhaki.piece.fleet.ShipLook.field(atlas, w, h, com.hexhaki.piece.fleet.ShipLook.flagRect());
        int cs = com.hexhaki.piece.fleet.ShipLook.FLAG_CELL;
        for (int i = 0; i < n; i++) {
            int cx = i % com.hexhaki.piece.fleet.ShipLook.FLAG_W;
            double k = com.hexhaki.piece.fleet.ShipLook.fold(cx * cs + cs / 2, com.hexhaki.piece.fleet.ShipLook.FLAG_W * cs);
            out[i] = com.hexhaki.piece.fleet.ShipLook.shade(field, k, 255);
        }
        return out;
    }

    /** Room for the Hull tab's line on what a trade-up keeps (not on a small screen: GUI scale 3 at 720p). */
    static boolean tall(CreationView.Layout l) {
        int[] box = content(l);
        return box[3] - box[1] >= 150;
    }

    static int[] upgradeButton(CreationView.Layout l) {
        int[] box = content(l);
        return new int[] {box[2] - 104, box[1] + 16 + MEND_ROW, box[2] - 4, box[1] + 32 + MEND_ROW};
    }

    /** 5.4.1: the Hull tab's mending row (under her name), and how far it moves the trade-up and the rigs down. */
    static final int MEND_ROW = 18;

    static int[] mendButton(CreationView.Layout l) {
        int[] box = content(l);
        return new int[] {box[2] - 104, box[1] + 15, box[2] - 4, box[1] + 29};
    }

    /** The rig rows: under the trade-up, below a rule. */
    static int[] rigRow(CreationView.Layout l, int i) {
        int[] box = content(l);
        int top = box[1] + (tall(l) ? 58 : 46) + MEND_ROW;
        return new int[] {box[0], top + i * ROW, box[2], top + (i + 1) * ROW - 2};
    }

    /** A tab or a scroll applied here (true: handled); the screen sends the rest. */
    public static boolean click(CreationView.Layout l, State s, String what) {
        if (what == null) {
            return false;
        }
        if (what.startsWith("tab:")) {
            s.tab = Integer.parseInt(what.substring(4));
            return true;
        }
        if (what.startsWith("kind:")) {
            int n = Math.max(1, kinds(s).size());
            String k = what.substring(5);
            int now = kindOf(s);
            int kind = k.equals("prev") ? (now + n - 1) % n : k.equals("next") ? (now + 1) % n : Integer.parseInt(k);
            if (s.tab == FIGUREHEAD) {
                s.carvingGroup = kind;
                s.carvingScroll = 0;
            } else {
                s.kind = kind;
                s.furnitureScroll = 0;
            }
            return true;
        }
        if (what.startsWith("shape:")) {
            // 5.5.4: a hull shape clicked is tried on her (clicked again: her own again)
            int i = Integer.parseInt(what.substring(6));
            s.shapeTrial = s.shapeTrial == i ? -1 : i;
            return true;
        }
        if (what.startsWith("carving:")) {
            // 5.2.6: a carving clicked is tried on her (clicked again: no longer)
            int i = Integer.parseInt(what.substring(8));
            if (i >= 0 && i < s.carvings.size()) {
                String id = s.carvings.get(i).id();
                s.trial = id.equals(s.trial) ? null : id;
            }
            return true;
        }
        if (what.equals("up")) {
            if (s.tab == SHAPE) {
                s.shapeScroll = Math.max(0, s.shapeScroll - 1);
                return true;
            }
            if (s.tab == FURNITURE) {
                s.furnitureScroll = Math.max(0, s.furnitureScroll - 1);
                return true;
            }
            if (s.tab == FIGUREHEAD) {
                s.carvingScroll = Math.max(0, s.carvingScroll - 1);
                return true;
            }
            if (s.tab == 2) {
                s.lookScroll = Math.max(0, s.lookScroll - 1);
            } else {
                s.scroll = Math.max(0, s.scroll - 1);
            }
            return true;
        }
        if (what.equals("down")) {
            if (s.tab == SHAPE) {
                s.shapeScroll = Math.min(maxScroll(l, s), s.shapeScroll + 1);
                return true;
            }
            if (s.tab == FURNITURE) {
                s.furnitureScroll = Math.min(maxScroll(l, s), s.furnitureScroll + 1);
                return true;
            }
            if (s.tab == FIGUREHEAD) {
                s.carvingScroll = Math.min(maxScroll(l, s), s.carvingScroll + 1);
                return true;
            }
            if (s.tab == 2) {
                s.lookScroll = Math.min(maxScroll(l, s), s.lookScroll + 1);
            } else {
                s.scroll = Math.min(maxScroll(l, s), s.scroll + 1);
            }
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------ drawing

    public static void draw(UiCanvas c, CreationView.Layout full, State s, String hover, double time) {
        s.time = time;
        CreationView.Layout l = frame(full, s);
        if (s.tab < PAINT || s.tab == FURNITURE) {
            int horizon = l.height() * 2 / 3;
            PirateUi.sky(c, 0, 0, l.width(), horizon, time);
            PirateUi.sea(c, 0, horizon, l.width(), l.height(), time, PirateUi.SEA_TOP, PirateUi.SEA_LOW, PirateUi.CREST);
        }
        // (Paint and Flag: no backdrop; the world, her ship wearing the colours tried, shows beside the docked menu)
        c.bigCentered("SHIPWRIGHT", (l.x0() + l.x1()) / 2, Math.max(4, l.y0() - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0(), l.y0(), l.x1(), l.y1());
        int cx = (l.x0() + l.x1()) / 2;
        c.bigCentered(c.fit(s.name, (int) ((l.x1() - l.x0() - 20) / 1.35F)), cx, l.y0() + 8, PirateUi.INK, false, 1.35F);
        String sub = (s.shipName.isEmpty() ? "" : s.hull + " - ") + tierName(s.tier) + " - " + ("marine".equals(s.side) ? "Marine" : "Pirate")
            + " - hull " + Math.round(s.health * 100) + "%";
        c.centered(c.fit(sub, l.x1() - l.x0() - 20), cx, l.y0() + 21, PirateUi.INK_SOFT, false);
        measureTabs(c, l, s);
        for (int i = 0; i < TABS.length; i++) {
            int[] t = tab(l, s, i);
            String label = c.fit(s.tabLabels[i], t[2] - t[0] - 4);
            PirateUi.ropeButton(c, t[0], t[1], t[2], t[3], label, ("tab:" + i).equals(hover) || s.tab == i, true);
        }
        if (s.tab == 0) {
            fittings(c, l, s, hover);
        } else if (s.tab == 1) {
            hull(c, l, s, hover);
        } else if (s.tab == 2) {
            look(c, l, s, hover);
        } else if (s.tab == PAINT) {
            paint(c, l, s, hover);
        } else if (s.tab == FURNITURE) {
            furniture(c, l, s, hover);
        } else if (s.tab == FIGUREHEAD) {
            figureheads(c, l, s, hover);
        } else if (s.tab == SHAPE) {
            shapes(c, l, s, hover);
        } else {
            flag(c, l, s, hover);
        }
        int[] close = close(l);
        PirateUi.ropeButton(c, close[0], close[1], close[2], close[3], "Done", "close".equals(hover), true);
        if (s.changed) {
            // her look tried on her, not yet hers: Apply keeps it, Revert (or Done) drops it
            int[] a = applyButton(l);
            int[] r = revertButton(l);
            PirateUi.ropeButton(c, a[0], a[1], a[2], a[3], "Apply", "apply".equals(hover), true);
            PirateUi.ropeButton(c, r[0], r[1], r[2], r[3], "Revert", "revert".equals(hover), true);
        } else {
            String foot = s.tab == FURNITURE ? furnitureFoot(s, hover)
                : s.tab == FIGUREHEAD ? figureheadFoot(s, hover)
                : s.tab == SHAPE ? "Click a hull to try it on her"
                : s.tab >= PAINT ? "Try colours on her: Apply keeps them"
                : s.tab == 0 ? "Make a kit, then hold it aboard her: right-click the slot that glows"
                : s.creative ? "Creative: nothing costs anything" : "Paid from your inventory";
            c.text(c.fit(foot, close[0] - l.x0() - 22), l.x0() + 16, l.y1() - 20, PirateUi.INK_SOFT, false);
        }
    }

    /** A colour as an opaque ARGB. */
    static int opaque(int rgb) {
        return 0xFF000000 | rgb & 0xFFFFFF;
    }

    static void paint(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        if (s.groupNames.isEmpty()) {
            c.centered("Her hull has no parts to paint.", (box[0] + box[2]) / 2, box[1] + 20, PirateUi.INK_SOFT, false);
            return;
        }
        int lw = listWidth(l);
        int rows = groupRows(l);
        for (int r = 0; r < rows && s.groupScroll + r < s.groupNames.size(); r++) {
            int i = s.groupScroll + r;
            int[] row = {box[0], box[1] + r * GROUP_ROW, box[0] + lw, box[1] + (r + 1) * GROUP_ROW - 1};
            rowCard(c, row, i == s.group, ("group:" + i).equals(hover), 0);
            int now = s.paint[i] == com.hexhaki.piece.fleet.ShipLook.ORIGINAL ? s.groupBase[i] : s.paint[i];
            c.fill(row[0] + 3, row[1] + 2, row[0] + 12, row[3] - 2, opaque(now));
            PirateUi.border(c, row[0] + 3, row[1] + 2, row[0] + 12, row[3] - 2, PirateUi.INK);
            c.text(c.fit(s.groupNames.get(i), lw - 18), row[0] + 15, row[1] + 3, PirateUi.INK, false);
        }
        if (s.groupNames.size() > rows) {
            int x0 = box[0] + lw + 1;
            int h = rows * GROUP_ROW;
            int thumb = Math.max(8, h * rows / s.groupNames.size());
            int y = box[1] + (h - thumb) * s.groupScroll / Math.max(1, s.groupNames.size() - rows);
            c.fill(x0, box[1], x0 + 3, box[1] + h, PirateUi.PARCHMENT_DARK);
            c.fill(x0, y, x0 + 3, y + thumb, PirateUi.WOOD);
        }
        // the picker: saturation across and brightness up the square, hue down the bar
        int[] q = sv(l);
        int side = q[2] - q[0];
        int step = 2;
        for (int y = 0; y < side; y += step) {
            for (int x = 0; x < side; x += step) {
                int rgb = com.hexhaki.piece.fleet.ShipLook.hsv(s.hsv[0], (x + step / 2.0) / side, 1 - (y + step / 2.0) / side);
                c.fill(q[0] + x, q[1] + y, Math.min(q[2], q[0] + x + step), Math.min(q[3], q[1] + y + step), opaque(rgb));
            }
        }
        PirateUi.border(c, q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, PirateUi.INK);
        int mx = q[0] + (int) Math.round(s.hsv[1] * (side - 1));
        int my = q[1] + (int) Math.round((1 - s.hsv[2]) * (side - 1));
        PirateUi.border(c, mx - 2, my - 2, mx + 3, my + 3, s.hsv[2] > 0.5 ? 0xFF000000 : 0xFFFFFFFF);
        int[] hb = hue(l);
        for (int y = hb[1]; y < hb[3]; y++) {
            c.fill(hb[0], y, hb[2], y + 1, opaque(com.hexhaki.piece.fleet.ShipLook.hsv(360.0 * (y - hb[1]) / (hb[3] - hb[1]), 1, 1)));
        }
        PirateUi.border(c, hb[0] - 1, hb[1] - 1, hb[2] + 1, hb[3] + 1, PirateUi.INK);
        int hy = hb[1] + (int) Math.round(s.hsv[0] / 360.0 * (hb[3] - hb[1] - 1));
        c.fill(hb[0] - 2, hy, hb[2] + 2, hy + 1, 0xFF000000);
        for (int i = 0; i < com.hexhaki.piece.fleet.ShipLook.PRESETS.length; i++) {
            int[] p = preset(l, i);
            c.fill(p[0], p[1], p[2], p[3], opaque(com.hexhaki.piece.fleet.ShipLook.PRESETS[i]));
            PirateUi.border(c, p[0], p[1], p[2], p[3], ("preset:" + i).equals(hover) ? PirateUi.GOLD : PirateUi.INK);
        }
        int[] hx = hexBox(l);
        int now = s.paint[s.group] == com.hexhaki.piece.fleet.ShipLook.ORIGINAL ? s.groupBase[s.group] : s.paint[s.group];
        c.fill(hx[0], hx[1], hx[2], hx[3], s.hexEdit ? 0xFFFFF7E0 : 0xFFE6D5AE);
        PirateUi.border(c, hx[0], hx[1], hx[2], hx[3], s.hexEdit || "hex".equals(hover) ? PirateUi.GOLD : 0xFFB59A68);
        String text = s.hexEdit ? s.hexText + ((int) (s.time * 2) % 2 == 0 ? "_" : "") : com.hexhaki.piece.fleet.ShipLook.hex(now);
        c.text(text, hx[0] + 3, hx[1] + 3, PirateUi.INK, false);
        int[] ob = originalButton(l);
        boolean painted = s.paint[s.group] != com.hexhaki.piece.fleet.ShipLook.ORIGINAL;
        PirateUi.ropeButton(c, ob[0], ob[1], ob[2], ob[3], "Original", "original".equals(hover), painted);
    }

    static void flag(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] cv = canvas(l);
        int size = cell(l);
        int w = com.hexhaki.piece.fleet.ShipLook.FLAG_W;
        c.fill(cv[0] - 2, cv[1] - 2, cv[2] + 2, cv[3] + 2, PirateUi.WOOD);
        for (int i = 0; i < s.flag.length; i++) {
            int x = cv[0] + (i % w) * size;
            int y = cv[1] + (i / w) * size;
            int v = s.flag[i];
            int argb;
            if (v <= 0) {
                argb = s.cloth != null ? s.cloth[i] : 0xFFD8CFB8;
            } else {
                double k = s.shade != null ? s.shade[i] : 1.0;
                argb = com.hexhaki.piece.fleet.ShipLook.shade(com.hexhaki.piece.fleet.ShipLook.PALETTE[v - 1], k, 255);
            }
            c.fill(x, y, x + size, y + size, argb);
        }
        if (size >= 6) {
            for (int x = 1; x < w; x++) {
                c.fill(cv[0] + x * size, cv[1], cv[0] + x * size + 1, cv[3], 0x22000000);
            }
            for (int y = 1; y < com.hexhaki.piece.fleet.ShipLook.FLAG_H; y++) {
                c.fill(cv[0], cv[1] + y * size, cv[2], cv[1] + y * size + 1, 0x22000000);
            }
        }
        if (s.mirror) {
            int mid = (cv[0] + cv[2]) / 2;
            for (int y = cv[1]; y < cv[3]; y += 4) {
                c.fill(mid, y, mid + 1, Math.min(cv[3], y + 2), PirateUi.GOLD);
            }
        }
        if (hover != null && hover.startsWith("cell:")) {
            String[] p = hover.split(":");
            int x = cv[0] + Integer.parseInt(p[1]) * size;
            int y = cv[1] + Integer.parseInt(p[2]) * size;
            int span = s.tool == BIG ? 2 * size : size;
            PirateUi.border(c, x, y, Math.min(cv[2], x + span), Math.min(cv[3], y + span), 0xFFFFFFFF);
        }
        for (int i = 0; i <= com.hexhaki.piece.fleet.ShipLook.PALETTE.length; i++) {
            int[] q = swatch(l, i);
            if (i == 0) {
                // the cloth (to rub out): her own cloth, crossed
                c.fill(q[0], q[1], q[2], q[3], s.cloth != null ? s.cloth[w * 8 + 16] : 0xFFD8CFB8);
                PirateUi.line(c, q[0] + 1, q[3] - 1, q[2] - 1, q[1] + 1, 1, 0xFF7A1020);
            } else {
                c.fill(q[0], q[1], q[2], q[3], opaque(com.hexhaki.piece.fleet.ShipLook.PALETTE[i - 1]));
            }
            boolean on = s.colour == i;
            PirateUi.border(c, q[0], q[1], q[2], q[3], on ? PirateUi.GOLD : ("pal:" + i).equals(hover) ? 0xFFF4E2C0 : PirateUi.INK);
            if (on) {
                PirateUi.border(c, q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, PirateUi.GOLD);
            }
        }
        for (int i = 0; i < TOOLS.length; i++) {
            int[] b = toolButton(l, i);
            String id = TOOLS[i];
            boolean active = (id.equals("brush") && s.tool == BRUSH) || (id.equals("big") && s.tool == BIG) || (id.equals("fill") && s.tool == FILL)
                || (id.equals("mirror") && s.mirror);
            boolean enabled = !(id.equals("undo") && s.undo.isEmpty()) && !(id.equals("redo") && s.redo.isEmpty());
            String label = id.equals("clear") && s.clearArmed >= 0 && s.time <= s.clearArmed ? "Sure?" : TOOL_NAMES[i];
            PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], c.fit(label, b[2] - b[0] - 2), active || ("tool:" + id).equals(hover), enabled);
        }
        // 5.5.5: the crew's banner: flown from here, set from here by the captain or an officer
        int[] tb = toolButton(l, 0);
        int[] box = content(l);
        int under = tb[3];
        if (crewRow(l, s)) {
            int[] fly = crewButton(l, 0);
            int[] set = crewButton(l, 1);
            PirateUi.ropeButton(c, fly[0], fly[1], fly[2], fly[3], c.fit(s.crewBanner == null ? "No crew banner yet" : "Fly the crew's banner",
                fly[2] - fly[0] - 2), "crew:fly".equals(hover), s.crewBanner != null);
            PirateUi.ropeButton(c, set[0], set[1], set[2], set[3], c.fit("Make this the crew's", set[2] - set[0] - 2), "crew:set".equals(hover),
                s.crewSets);
            under = fly[3];
        }
        // 5.1.7: where it flies (the owner: "It's like the entire fucking sail is the flag")
        if (under + 14 <= applyButton(l)[1]) {
            c.centered(c.fit("Flies on her ensign and fills her sails", box[2] - box[0]), (box[0] + box[2]) / 2, under + 5,
                PirateUi.INK_SOFT, false);
        }
    }

    static String tierName(int tier) {
        return switch (tier) {
            case 1 -> "Starter";
            case 2 -> "Medium";
            default -> "Flagship";
        };
    }

    static void costs(UiCanvas c, List<Cost> cost, int x, int y, int maxX) {
        costs(c, cost, x, y, maxX, false);
    }

    /**
     * {@code cost} on one line from {@code x} to {@code maxX}, each part red when one has too little of it; {@code goesOn}: the list
     * goes on on the next line (a comma after the last). 5.2.6: a part that does not fit is cut short with "..." (never a part left
     * out after a dangling comma).
     */
    static void costs(UiCanvas c, List<Cost> cost, int x, int y, int maxX, boolean goesOn) {
        int at = x;
        for (int i = 0; i < cost.size(); i++) {
            Cost part = cost.get(i);
            boolean comma = i + 1 < cost.size() || goesOn;
            String text = part.text() + (comma ? "," : "");
            int w = c.width(text);
            int colour = part.enough() ? PirateUi.INK_SOFT : PirateUi.RED;
            if (at + w > maxX) {
                if (maxX - at >= c.width("4 a...")) {
                    c.text(c.fit(part.text(), maxX - at), at, y, colour, false);
                }
                break;
            }
            c.text(text, at, y, colour, false);
            at += w + 4;
        }
    }

    static void fittings(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        if (s.slots.isEmpty()) {
            c.centered("She has no fittings to fit.", (box[0] + box[2]) / 2, box[1] + 20, PirateUi.INK_SOFT, false);
            return;
        }
        int rows = rows(l);
        for (int r = 0; r < rows && s.scroll + r < s.slots.size(); r++) {
            int i = s.scroll + r;
            Slot slot = s.slots.get(i);
            int[] row = {box[0], box[1] + r * ROW, box[2] - 12, box[1] + (r + 1) * ROW - 2};
            String key = (slot.fitted() ? "remove:" : "fit:") + i;
            rowCard(c, row, slot.fitted(), key.equals(hover), accent(slot.kind()));
            c.text(slot.kind() + " - " + slot.place(), row[0] + 7, row[1] + 4, PirateUi.INK, false);
            int[] b = button(row);
            if (slot.fitted()) {
                c.text("Fitted", row[0] + 7, row[1] + 14, PirateUi.INK_SOFT, false);
                PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Remove", key.equals(hover), true);
            } else {
                costs(c, slot.cost(), row[0] + 7, row[1] + 14, b[0] - 6);
                // 5.1.1: a kit to carry and fit by hand (the pack's prompt: buying never fits it)
                PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Make kit", key.equals(hover), affordable(s, slot.cost()));
            }
        }
        int max = maxScroll(l, s);
        if (max > 0) {
            // the list's place: a thin bar at its right
            int x0 = box[2] - 8;
            int h = box[3] - box[1];
            int thumb = Math.max(12, h * rows / s.slots.size());
            int y = box[1] + (h - thumb) * s.scroll / max;
            c.fill(x0, box[1], x0 + 4, box[3], PirateUi.PARCHMENT_DARK);
            c.fill(x0, y, x0 + 4, y + thumb, PirateUi.WOOD);
        }
    }

    static void hull(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        int x = box[0] + 6;
        // 5.0.5: her name (typed here: Enter saves it, Escape leaves it)
        int[] rb = renameButton(l);
        if (s.nameText != null) {
            c.fill(box[0], box[1] - 2, rb[0] - 4, box[1] + 11, 0xFFFFF7E0);
            PirateUi.border(c, box[0], box[1] - 2, rb[0] - 4, box[1] + 11, PirateUi.GOLD);
            c.text(c.fit("Name: " + s.nameText, rb[0] - x - 12) + ((int) (s.time * 2) % 2 == 0 ? "_" : ""), x, box[1] + 1, PirateUi.INK, false);
            PirateUi.ropeButton(c, rb[0], rb[1], rb[2], rb[3], "Save", "name-save".equals(hover), true);
        } else {
            c.text(c.fit(s.shipName.isEmpty() ? "She is the " + s.hull + ", a " + (s.tier == 2 ? "medium hull" : tierName(s.tier).toLowerCase(java.util.Locale.ROOT))
                + ". Give her a name:" : "Her name: " + s.shipName, rb[0] - x - 6), x, box[1] + 1, PirateUi.INK, false);
            PirateUi.ropeButton(c, rb[0], rb[1], rb[2], rb[3], "Rename", "rename".equals(hover), true);
        }
        c.fill(box[0], box[1] + 13, box[2], box[1] + 14, PirateUi.PARCHMENT_DARK);
        // 5.4.1 (the sea exploration's item 6, "A way to repair our ship"): her hull, and mending it whole at once for its planks
        int hullPercent = Math.round(Math.max(0.0F, Math.min(1.0F, s.health)) * 100.0F);
        if (s.mendCost.isEmpty()) {
            c.text("Her hull is whole (" + hullPercent + "%).", x, box[1] + 19, PirateUi.INK_SOFT, false);
        } else {
            int[] m = mendButton(l);
            String said = s.sinking ? "Hull " + hullPercent + "%: she is past mending" : "Hull " + hullPercent + "%: mend her for ";
            c.text(c.fit(said, m[0] - x - 6), x, box[1] + 19, s.sinking ? PirateUi.RED : hullPercent < 35 ? PirateUi.RED : PirateUi.INK, false);
            if (!s.sinking) {
                costs(c, s.mendCost, x + c.width(said), box[1] + 19, m[0] - 6);
            }
            PirateUi.ropeButton(c, m[0], m[1], m[2], m[3], "Mend", "mend".equals(hover), !s.sinking && affordable(s, s.mendCost));
        }
        c.fill(box[0], box[1] + 13 + MEND_ROW, box[2], box[1] + 14 + MEND_ROW, PirateUi.PARCHMENT_DARK);
        boolean tall = tall(l);
        int t = box[1] + MEND_ROW;
        if (s.next == null) {
            c.text("She is the biggest hull of her line.", x, t + 19, PirateUi.INK_SOFT, false);
        } else {
            int[] b = upgradeButton(l);
            c.text(c.fit("Trade up to the " + s.next, b[0] - x - 6), x, t + 18, PirateUi.INK, false);
            // what it costs (or, on a small screen, why she cannot yet), and on a tall one what a trade keeps
            if (s.nextBlocked != null && !tall) {
                c.text(c.fit(s.nextBlocked, b[0] - x - 6), x, t + 29, PirateUi.RED, false);
            } else {
                costs(c, s.nextCost, x, t + 29, b[0] - 6);
            }
            if (tall) {
                c.text(c.fit(s.nextBlocked != null ? s.nextBlocked : "Her fittings move with her where the new hull has them; the rest come back to you in part.",
                    box[2] - x - 4), x, t + 41, s.nextBlocked != null ? PirateUi.RED : PirateUi.INK_SOFT, false);
            }
            boolean can = s.nextBlocked == null && affordable(s, s.nextCost);
            PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Trade up", "upgrade".equals(hover), can);
        }
        int rule = rigRow(l, 0)[1] - 5;
        c.fill(box[0], rule, box[2], rule + 1, PirateUi.PARCHMENT_DARK);
        for (int i = 0; i < s.rigs.size(); i++) {
            Rig rig = s.rigs.get(i);
            int[] row = rigRow(l, i);
            String key = "rig:" + i;
            rowCard(c, row, rig.current(), key.equals(hover), SAILCLOTH);
            c.text(rig.name(), row[0] + 7, row[1] + 4, PirateUi.INK, false);
            int[] b = button(row);
            if (rig.current()) {
                c.text("Carried now", row[0] + 7, row[1] + 14, PirateUi.INK_SOFT, false);
            } else {
                if (rig.cost().isEmpty()) {
                    c.text("Free", row[0] + 7, row[1] + 14, PirateUi.INK_SOFT, false);
                } else {
                    costs(c, rig.cost(), row[0] + 7, row[1] + 14, b[0] - 6);
                }
                PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Set", key.equals(hover), affordable(s, rig.cost()));
            }
        }
        if (s.rigs.size() <= 1) {
            c.text("Her hull carries one rig.", x, rigRow(l, 1)[1] + 4, PirateUi.INK_SOFT, false);
        }
    }

    /** A row's edge by what it fits: iron for guns, a blanket's red for berths, wood for chests; sailcloth for rigs. */
    static final int IRON = 0xFF4E545C;
    static final int BLANKET = 0xFF9B3B2F;
    static final int CRATE = 0xFF8A5A2B;
    static final int SAILCLOTH = 0xFFB8AC8C;

    static int accent(String kind) {
        return kind.startsWith("Berth") ? BLANKET : kind.startsWith("Cargo") ? CRATE : IRON;
    }

    /**
     * A list row's card (the start menu's card without its tick, which a row's button would hide): parchment, its kind's colour down its
     * left edge ({@code accent} 0: none), framed in gold when fitted or chosen; lifted a pixel under the mouse.
     */
    static void rowCard(UiCanvas c, int[] r, boolean picked, boolean hover, int accent) {
        int lift = hover && !picked ? 1 : 0;
        c.fill(r[0] + 2, r[1] + 3, r[2] + 2, r[3] + 3, 0x40000000);
        c.fill(r[0], r[1] - lift, r[2], r[3] - lift, picked ? 0xFFF7EBCB : hover ? 0xFFF3E6C6 : 0xFFE6D5AE);
        if (accent != 0) {
            c.fill(r[0], r[1] - lift, r[0] + 3, r[3] - lift, accent);
        }
        PirateUi.border(c, r[0], r[1] - lift, r[2], r[3] - lift, picked ? PirateUi.GOLD : 0xFFB59A68);
        if (picked) {
            PirateUi.border(c, r[0] + 1, r[1] + 1 - lift, r[2] - 1, r[3] - 1 - lift, PirateUi.GOLD);
        }
    }

    static void look(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        if (s.options.isEmpty()) {
            c.centered("Her hull has no fittings to choose between.", (box[0] + box[2]) / 2, box[1] + 20, PirateUi.INK_SOFT, false);
            return;
        }
        int rows = rows(l);
        int max = maxScroll(l, s);
        s.lookScroll = Math.max(0, Math.min(max, s.lookScroll));
        for (int r = 0; r < rows && s.lookScroll + r < s.options.size(); r++) {
            int i = s.lookScroll + r;
            Option o = s.options.get(i);
            int[] row = {box[0], box[1] + r * ROW, box[2] - (max > 0 ? 12 : 0), box[1] + (r + 1) * ROW - 2};
            c.text(c.fit(o.name(), 102), row[0] + 6, row[1] + 8, PirateUi.INK, false);
            int[][] boxes = choiceBoxes(row, o.choices().size());
            for (int m = 0; m < boxes.length; m++) {
                int[] b = boxes[m];
                String key = "option:" + i + ":" + m;
                rowCard(c, b, o.chosen() == m, key.equals(hover), 0);
                c.centered(c.fit(o.choices().get(m), b[2] - b[0] - 4), (b[0] + b[2]) / 2, b[1] + 4, PirateUi.INK, false);
            }
        }
        if (max > 0) {
            // the list's place, as the Fittings list shows it
            int x0 = box[2] - 8;
            int h = box[3] - box[1];
            int thumb = Math.max(12, h * rows / s.options.size());
            int y = box[1] + (h - thumb) * s.lookScroll / max;
            c.fill(x0, box[1], x0 + 4, box[3], PirateUi.PARCHMENT_DARK);
            c.fill(x0, y, x0 + 4, y + thumb, PirateUi.WOOD);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ 5.1.8: her furniture

    /** The Furniture tab's rows: a little taller than the other lists' (a piece's name, its materials and where it goes). */
    static final int FURNITURE_ROW = 30;
    /** The kinds' chips over the list. */
    static final int CHIP_H = 13;

    /**
     * The Furniture tab filled: every piece of the catalogue ({@code pieces}: id, name, kind), what it is made of ({@code cost}), where
     * it goes ({@code where}) and how many one carries ({@code carried}).
     */
    public static void fillFurniture(State s, List<String[]> pieces, java.util.function.Function<String, List<Cost>> cost,
        java.util.function.Function<String, String> where, java.util.function.ToIntFunction<String> carried) {
        s.furniture.clear();
        java.util.Set<String> kinds = new java.util.TreeSet<>();
        for (String[] p : pieces) {
            s.furniture.add(new Furnish(p[0], p[1], p[2], cost.apply(p[0]), carried.applyAsInt(p[0]), where.apply(p[0])));
            kinds.add(p[2]);
        }
        s.furniture.sort(java.util.Comparator.comparing(Furnish::category).thenComparing(Furnish::name));
        s.kinds.clear();
        s.kinds.add("All");
        for (String k : kinds) {
            s.kinds.add(Character.toUpperCase(k.charAt(0)) + k.substring(1));
        }
        s.kind = Math.max(0, Math.min(s.kinds.size() - 1, s.kind));
    }

    /** The pieces shown: the kind chosen ("All": every one), by their index in {@link State#furniture}. */
    public static List<Integer> shown(State s) {
        List<Integer> out = new ArrayList<>();
        String kind = s.kind <= 0 || s.kind >= s.kinds.size() ? null : s.kinds.get(s.kind).toLowerCase(java.util.Locale.ROOT);
        for (int i = 0; i < s.furniture.size(); i++) {
            if (kind == null || s.furniture.get(i).category().equals(kind)) {
                out.add(i);
            }
        }
        return out;
    }

    /** The kinds' chips (x0, y0, x1, y1 each), wrapped onto as many lines as they need. */
    static int[][] wrapped(UiCanvasWidth c, CreationView.Layout l, State s) {
        int[] box = content(l);
        List<String> kinds = kinds(s);
        int[][] out = new int[kinds.size()][];
        int x = box[0];
        int y = box[1] - 2;
        for (int i = 0; i < kinds.size(); i++) {
            int w = c.width(kinds.get(i)) + 10;
            if (x + w > box[2] && x > box[0]) {
                x = box[0];
                y += CHIP_H + 3;
            }
            out[i] = new int[] {x, y, x + w, y + CHIP_H};
            x += w + 4;
        }
        return out;
    }

    /**
     * Whether the chips go on one line between two arrows (5.1.8: a small screen, where wrapped they would take three lines or leave the
     * list fewer than four rows).
     */
    static boolean strip(UiCanvasWidth c, CreationView.Layout l, State s) {
        int[][] wrapped = wrapped(c, l, s);
        if (wrapped.length == 0) {
            return false;
        }
        int lines = (wrapped[wrapped.length - 1][1] - wrapped[0][1]) / (CHIP_H + 3) + 1;
        int rows = (content(l)[3] - (wrapped[wrapped.length - 1][3] + 5)) / FURNITURE_ROW;
        return lines > 2 || rows < 4;
    }

    /** The strip's arrows: the kind before (left) and after (right). */
    static int[] kindArrow(CreationView.Layout l, boolean next) {
        int[] box = content(l);
        int y = box[1] - 2;
        return next ? new int[] {box[2] - 13, y, box[2], y + CHIP_H} : new int[] {box[0], y, box[0] + 13, y + CHIP_H};
    }

    /**
     * The kinds' chips as drawn and clicked: wrapped, or on a small screen one line between the arrows, the window of chips that shows
     * the kind chosen (a chip out of it is null).
     */
    static int[][] chips(UiCanvasWidth c, CreationView.Layout l, State s) {
        if (!strip(c, l, s)) {
            return wrapped(c, l, s);
        }
        int[] box = content(l);
        List<String> kinds = kinds(s);
        int kind = kindOf(s);
        int n = kinds.size();
        int left = box[0] + 17;
        int right = box[2] - 17;
        int y = box[1] - 2;
        int[][] out = new int[n][];
        for (int first = 0; first < n; first++) {
            out = new int[n][];
            int x = left;
            for (int i = first; i < n; i++) {
                int w = c.width(kinds.get(i)) + 10;
                if (x + w > right) {
                    break;
                }
                out[i] = new int[] {x, y, x + w, y + CHIP_H};
                x += w + 4;
            }
            if (kind < 0 || kind >= n || out[kind] != null) {
                break;
            }
        }
        return out;
    }

    /** A text's width, for laying out the chips. */
    public interface UiCanvasWidth {
        int width(String text);
    }

    /** A text's width for the chips: 6 a character (Minecraft's font is narrower), the same for drawing and for the mouse. */
    static final UiCanvasWidth ESTIMATE = text -> text.length() * 6;

    static int listTop(CreationView.Layout l, State s) {
        int bottom = content(l)[1];
        for (int[] q : chips(ESTIMATE, l, s)) {
            bottom = q == null ? bottom : Math.max(bottom, q[3] + 5);
        }
        return bottom;
    }

    /** 5.2.6: a carving's row: its name and its costs over up to two lines (a colossal one's three parts do not fit on one). */
    static final int CARVING_ROW = 34;

    static int carvingRows(CreationView.Layout l, State s) {
        return Math.max(1, (content(l)[3] - listTop(l, s) + 3) / CARVING_ROW);
    }

    /** A carving row's height: at least {@link #CARVING_ROW}, the rows that fit stretched to fill the list (no gap over the foot). */
    static int carvingHeight(CreationView.Layout l, State s) {
        return Math.max(CARVING_ROW, (content(l)[3] - listTop(l, s) + 3) / carvingRows(l, s));
    }

    static int[] carvingRow(CreationView.Layout l, State s, int r, boolean scrolls) {
        int[] box = content(l);
        int top = listTop(l, s);
        int h = carvingHeight(l, s);
        return new int[] {box[0], top + r * h, box[2] - (scrolls ? 12 : 0), top + (r + 1) * h - 3};
    }

    /** {@code cost} laid in lines at most {@code width} wide, a part never split (one too long alone cut short with "..."). */
    static List<List<Cost>> costLines(UiCanvas c, List<Cost> cost, int width) {
        List<List<Cost>> lines = new ArrayList<>();
        List<Cost> line = new ArrayList<>();
        int at = 0;
        for (int i = 0; i < cost.size(); i++) {
            int w = c.width(cost.get(i).text() + (i + 1 < cost.size() ? "," : ""));
            if (!line.isEmpty() && at + w > width) {
                lines.add(line);
                line = new ArrayList<>();
                at = 0;
            }
            line.add(cost.get(i));
            at += w + 4;
        }
        if (!line.isEmpty()) {
            lines.add(line);
        }
        return lines;
    }

    static int furnitureRows(CreationView.Layout l, State s) {
        return Math.max(1, (content(l)[3] - listTop(l, s) + 3) / FURNITURE_ROW);
    }

    static int[] furnitureRow(CreationView.Layout l, State s, int r, boolean scrolls) {
        int[] box = content(l);
        int top = listTop(l, s);
        return new int[] {box[0], top + r * FURNITURE_ROW, box[2] - (scrolls ? 12 : 0), top + (r + 1) * FURNITURE_ROW - 3};
    }

    /** A row's button: "Craft" at its right. */
    static int[] craftButton(int[] row) {
        return new int[] {row[2] - 60, row[1] + 6, row[2] - 4, row[3] - 6};
    }

    static String atFurniture(CreationView.Layout l, State s, double x, double y) {
        int[][] chips = chips(ESTIMATE, l, s);
        for (int i = 0; i < chips.length; i++) {
            if (chips[i] != null && CreationView.inside(chips[i], x, y)) {
                return "kind:" + i;
            }
        }
        if (strip(ESTIMATE, l, s)) {
            if (CreationView.inside(kindArrow(l, false), x, y)) {
                return "kind:prev";
            }
            if (CreationView.inside(kindArrow(l, true), x, y)) {
                return "kind:next";
            }
        }
        List<Integer> shown = shown(s);
        int rows = furnitureRows(l, s);
        boolean scrolls = shown.size() > rows;
        s.furnitureScroll = Math.max(0, Math.min(Math.max(0, shown.size() - rows), s.furnitureScroll));
        for (int r = 0; r < rows && s.furnitureScroll + r < shown.size(); r++) {
            int i = shown.get(s.furnitureScroll + r);
            int[] row = furnitureRow(l, s, r, scrolls);
            if (CreationView.inside(craftButton(row), x, y)) {
                return "craft:" + i;
            }
            if (CreationView.inside(row, x, y)) {
                return "piece:" + i;
            }
        }
        int[] box = content(l);
        if (scrolls && x >= box[2] - 10 && x < box[2] && y >= listTop(l, s)) {
            return y < (listTop(l, s) + box[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }

    /** Whether the piece's "Craft" can be pressed: one has its materials (creative: always). */
    static boolean craftable(State s, Furnish f) {
        return affordable(s, f.cost());
    }

    /** The row pressed shines a moment (the press answered at once; the server's word follows in the action bar). */
    public static void pressed(State s, String what) {
        s.pressed = what;
        s.pressedUntil = s.time + 0.6;
    }

    /** 5.2.6: the chips of the tab open (the Furniture tab's kinds, the Figurehead tab's groups) and the one chosen. */
    static List<String> kinds(State s) {
        return s.tab == FIGUREHEAD ? s.carvingGroups : s.kinds;
    }

    static int kindOf(State s) {
        return s.tab == FIGUREHEAD ? s.carvingGroup : s.kind;
    }

    /** The chips drawn (and on a small screen their arrows). */
    static void drawChips(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[][] chips = chips(ESTIMATE, l, s);
        if (strip(ESTIMATE, l, s)) {
            for (int side = 0; side < 2; side++) {
                int[] q = kindArrow(l, side == 1);
                boolean over = ("kind:" + (side == 1 ? "next" : "prev")).equals(hover);
                c.fill(q[0], q[1], q[2], q[3], over ? 0xFF7A5232 : PirateUi.WOOD);
                PirateUi.border(c, q[0], q[1], q[2], q[3], PirateUi.GOLD);
                c.centered(side == 1 ? ">" : "<", (q[0] + q[2]) / 2 + 1, q[1] + 3, PirateUi.GOLD, false);
            }
        }
        for (int i = 0; i < chips.length; i++) {
            int[] q = chips[i];
            if (q == null) {
                continue;
            }
            boolean on = kindOf(s) == i;
            boolean over = ("kind:" + i).equals(hover);
            c.fill(q[0], q[1], q[2], q[3], on ? PirateUi.WOOD : over ? 0xFFF3E6C6 : 0xFFE6D5AE);
            PirateUi.border(c, q[0], q[1], q[2], q[3], on || over ? PirateUi.GOLD : 0xFFB59A68);
            c.centered(kinds(s).get(i), (q[0] + q[2]) / 2, q[1] + 3, on ? PirateUi.GOLD : PirateUi.INK, false);
        }
    }

    static void furniture(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        drawChips(c, l, s, hover);
        List<Integer> shown = shown(s);
        if (shown.isEmpty()) {
            c.centered("No furniture of this kind.", (box[0] + box[2]) / 2, listTop(l, s) + 20, PirateUi.INK_SOFT, false);
            return;
        }
        int rows = furnitureRows(l, s);
        boolean scrolls = shown.size() > rows;
        s.furnitureScroll = Math.max(0, Math.min(Math.max(0, shown.size() - rows), s.furnitureScroll));
        for (int r = 0; r < rows && s.furnitureScroll + r < shown.size(); r++) {
            int i = shown.get(s.furnitureScroll + r);
            Furnish f = s.furniture.get(i);
            int[] row = furnitureRow(l, s, r, scrolls);
            boolean shine = s.pressed != null && s.time <= s.pressedUntil && s.pressed.equals("craft:" + i);
            boolean over = hover != null && hover.endsWith(":" + i) && (hover.startsWith("craft:") || hover.startsWith("piece:"));
            rowCard(c, row, shine, over, f.held() > 0 ? PirateUi.GOLD : PirateUi.PARCHMENT_DARK);
            int[] cb = craftButton(row);
            int textEnd = cb[0] - 6;
            String title = f.name() + (f.held() > 0 ? "  (you carry " + f.held() + ")" : "");
            c.text(c.fit(title, textEnd - row[0] - 8), row[0] + 7, row[1] + 4, PirateUi.INK, false);
            costs(c, f.cost(), row[0] + 7, row[1] + 15, textEnd);
            PirateUi.ropeButton(c, cb[0], cb[1], cb[2], cb[3], "Craft", ("craft:" + i).equals(hover), craftable(s, f));
        }
        if (scrolls) {
            int top = listTop(l, s);
            int x0 = box[2] - 8;
            int h = rows * FURNITURE_ROW - 3;
            int thumb = Math.max(12, h * rows / shown.size());
            int y = top + (h - thumb) * s.furnitureScroll / Math.max(1, shown.size() - rows);
            c.fill(x0, top, x0 + 4, top + h, PirateUi.PARCHMENT_DARK);
            c.fill(x0, y, x0 + 4, y + thumb, PirateUi.WOOD);
        }
    }

    /** The Furniture tab's foot: where the piece under the mouse goes, else what the tab does. */
    static String furnitureFoot(State s, String hover) {
        if (hover != null && (hover.startsWith("craft:") || hover.startsWith("piece:"))) {
            int i = Integer.parseInt(hover.substring(hover.indexOf(':') + 1));
            if (i >= 0 && i < s.furniture.size()) {
                Furnish f = s.furniture.get(i);
                return f.name() + ": " + f.where() + ". Hold it aboard her and right-click where it goes";
            }
        }
        return (s.creative ? "Creative: crafted for free" : "Crafted from your inventory into your pack")
            + "; set it by hand on her squares (Shift + left-click turns it)";
    }

    // ------------------------------------------------------------------------------------------------------------ 5.2.6: her figurehead

    /**
     * The Figurehead tab filled: every carving of the catalogue (fleet/Figureheads), the one she wears ({@code fitted}: "" her own), how
     * many of each one carries ({@code carried}) and how much of a material one has ({@code have}): each row's press and what it takes.
     */
    public static void fillFigureheads(State s, String fitted, java.util.function.ToIntFunction<String> carried,
                                       java.util.function.ToIntFunction<String> have) {
        s.carvings.clear();
        s.fitted = fitted == null ? "" : fitted;
        List<String> groups = new ArrayList<>();
        for (com.hexhaki.piece.fleet.Figureheads.Carving c : com.hexhaki.piece.fleet.Figureheads.all()) {
            int held = carried.applyAsInt(c.id());
            int press = com.hexhaki.piece.fleet.Figureheads.press(c, s.fitted, held);
            s.carvings.add(new Carve(c.id(), c.name(), c.groupName(), c.colossal(), press,
                costs(com.hexhaki.piece.fleet.Figureheads.cost(c, press), have), held));
            if (!groups.contains(c.groupName())) {
                groups.add(c.groupName());
            }
        }
        s.carvingGroups.clear();
        s.carvingGroups.add("All");
        s.carvingGroups.addAll(groups);
        s.carvingGroup = Math.max(0, Math.min(s.carvingGroups.size() - 1, s.carvingGroup));
    }

    /** The carvings shown: the group chosen ("All": every one), by their index in {@link State#carvings}. */
    public static List<Integer> shownCarvings(State s) {
        List<Integer> out = new ArrayList<>();
        String group = s.carvingGroup <= 0 || s.carvingGroup >= s.carvingGroups.size() ? null : s.carvingGroups.get(s.carvingGroup);
        for (int i = 0; i < s.carvings.size(); i++) {
            if (group == null || s.carvings.get(i).group().equals(group)) {
                out.add(i);
            }
        }
        return out;
    }

    static String atFigurehead(CreationView.Layout l, State s, double x, double y) {
        int[][] chips = chips(ESTIMATE, l, s);
        for (int i = 0; i < chips.length; i++) {
            if (chips[i] != null && CreationView.inside(chips[i], x, y)) {
                return "kind:" + i;
            }
        }
        if (strip(ESTIMATE, l, s)) {
            if (CreationView.inside(kindArrow(l, false), x, y)) {
                return "kind:prev";
            }
            if (CreationView.inside(kindArrow(l, true), x, y)) {
                return "kind:next";
            }
        }
        List<Integer> shown = shownCarvings(s);
        int rows = carvingRows(l, s);
        boolean scrolls = shown.size() > rows;
        s.carvingScroll = Math.max(0, Math.min(Math.max(0, shown.size() - rows), s.carvingScroll));
        for (int r = 0; r < rows && s.carvingScroll + r < shown.size(); r++) {
            int i = shown.get(s.carvingScroll + r);
            int[] row = carvingRow(l, s, r, scrolls);
            if (CreationView.inside(carveButton(row), x, y)) {
                return "carve:" + i;
            }
            if (CreationView.inside(row, x, y)) {
                return "carving:" + i;
            }
        }
        int[] box = content(l);
        if (scrolls && x >= box[2] - 10 && x < box[2] && y >= listTop(l, s)) {
            return y < (listTop(l, s) + box[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }

    /** A carving row's button at its right (a little wider than Craft: "Take off", "Upgrade"). */
    static int[] carveButton(int[] row) {
        int mid = (row[1] + row[3]) / 2;  // (its height a button's, however tall the row is stretched)
        return new int[] {row[2] - 64, mid - 9, row[2] - 4, mid + 9};
    }

    static void figureheads(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        drawChips(c, l, s, hover);
        List<Integer> shown = shownCarvings(s);
        if (shown.isEmpty()) {
            c.centered("No carvings of this kind.", (box[0] + box[2]) / 2, listTop(l, s) + 20, PirateUi.INK_SOFT, false);
            return;
        }
        int rows = carvingRows(l, s);
        boolean scrolls = shown.size() > rows;
        s.carvingScroll = Math.max(0, Math.min(Math.max(0, shown.size() - rows), s.carvingScroll));
        for (int r = 0; r < rows && s.carvingScroll + r < shown.size(); r++) {
            int i = shown.get(s.carvingScroll + r);
            Carve f = s.carvings.get(i);
            int[] row = carvingRow(l, s, r, scrolls);
            boolean fitted = f.id().equals(s.fitted);
            boolean tried = f.id().equals(s.trial);
            boolean shine = s.pressed != null && s.time <= s.pressedUntil && s.pressed.equals("carve:" + i);
            boolean over = hover != null && hover.endsWith(":" + i) && (hover.startsWith("carve:") || hover.startsWith("carving:"));
            rowCard(c, row, shine || tried, over, fitted ? PirateUi.GOLD : f.held() > 0 ? PirateUi.WOOD : f.colossal() ? 0xFF9A6A2A
                : PirateUi.PARCHMENT_DARK);
            int[] cb = carveButton(row);
            int textEnd = cb[0] - 6;
            int width = textEnd - row[0] - 8;
            String title = f.name() + (f.colossal() ? " (colossal)" : "") + (fitted ? "  - on her bow"
                : f.held() > 0 ? "  (you carry " + f.held() + ")" : tried ? "  - trying on" : "");
            // its name and what it takes (a line, or two for a colossal one's three parts), the block centred in the row
            List<List<Cost>> lines = f.press() == com.hexhaki.piece.fleet.Figureheads.FIT || f.press() == com.hexhaki.piece.fleet.Figureheads.TAKE_OFF
                ? List.of() : costLines(c, f.cost(), width);
            int count = 1 + Math.max(1, Math.min(2, lines.size()));
            int y = row[1] + (row[3] - row[1] - (8 + (count - 1) * 10)) / 2;
            c.text(c.fit(title, width), row[0] + 7, y, fitted ? 0xFF7A5232 : PirateUi.INK, false);
            if (f.press() == com.hexhaki.piece.fleet.Figureheads.FIT) {
                c.text(c.fit("In your pack: fits her free", width), row[0] + 7, y + 10, PirateUi.INK_SOFT, false);
            } else if (f.press() == com.hexhaki.piece.fleet.Figureheads.TAKE_OFF) {
                c.text(c.fit("Taken off, it goes back into your pack", width), row[0] + 7, y + 10, PirateUi.INK_SOFT, false);
            } else {
                for (int k = 0; k < Math.min(2, lines.size()); k++) {
                    List<Cost> line = lines.get(k);
                    boolean more = k == 1 && lines.size() > 2;
                    costs(c, line, row[0] + 7, y + 10 + k * 10, textEnd, k + 1 < Math.min(2, lines.size()) || more);
                }
            }
            PirateUi.ropeButton(c, cb[0], cb[1], cb[2], cb[3], com.hexhaki.piece.fleet.Figureheads.label(f.press()), ("carve:" + i).equals(hover),
                affordable(s, f.cost()));
        }
        if (scrolls) {
            int top = listTop(l, s);
            int x0 = box[2] - 8;
            int h = rows * carvingHeight(l, s) - 3;
            int thumb = Math.max(12, h * rows / shown.size());
            int y = top + (h - thumb) * s.carvingScroll / Math.max(1, shown.size() - rows);
            c.fill(x0, top, x0 + 4, top + h, PirateUi.PARCHMENT_DARK);
            c.fill(x0, y, x0 + 4, y + thumb, PirateUi.WOOD);
        }
    }

    /** The Figurehead tab's foot: what the button under the mouse does, else what she wears and how to try one on. */
    static String figureheadFoot(State s, String hover) {
        if (hover != null && (hover.startsWith("carve:") || hover.startsWith("carving:"))) {
            int i = Integer.parseInt(hover.substring(hover.indexOf(':') + 1));
            if (i >= 0 && i < s.carvings.size()) {
                Carve f = s.carvings.get(i);
                String what = switch (f.press()) {
                    case com.hexhaki.piece.fleet.Figureheads.FIT -> "Fit: onto her bow; hers comes back to you";
                    case com.hexhaki.piece.fleet.Figureheads.TAKE_OFF -> "Take off: her own figurehead again";
                    case com.hexhaki.piece.fleet.Figureheads.UPGRADE -> "Upgrade: hers carved up in place";
                    default -> (s.creative ? "Carve (creative: free)" : "Carve from your inventory") + " into your pack, then Fit";
                };
                return f.name() + ": " + what + (hover.startsWith("carving:") ? ". Click to try it on her" : "");
            }
        }
        com.hexhaki.piece.fleet.Figureheads.Carving on = com.hexhaki.piece.fleet.Figureheads.get(s.fitted);
        return (on == null ? "Her own figurehead" : "On her bow: the " + on.name()) + ". Click a carving to try it on her";
    }

    // ------------------------------------------------------------------------------------------------------------ 5.5.4: her shape

    /** The Shape tab's rows' height (three lines: the name, how it sails, what it takes) and how many fit under its note. */
    static final int SHAPE_ROW = 36;

    static int shapeRows(CreationView.Layout l) {
        int[] box = content(l);
        return Math.max(1, (box[3] - box[1] - 26) / SHAPE_ROW);
    }

    static int[] shapeRow(CreationView.Layout l, int r, boolean scrolls) {
        int[] box = content(l);
        int top = box[1] + 26 + r * SHAPE_ROW;
        return new int[] {box[0], top, box[2] - (scrolls ? 12 : 0), top + SHAPE_ROW - 3};
    }

    static int[] shapeButton(int[] row) {
        int mid = (row[1] + row[3]) / 2;
        return new int[] {row[2] - 64, mid - 8, row[2] - 6, mid + 8};
    }

    static String atShape(CreationView.Layout l, State s, double x, double y) {
        int rows = shapeRows(l);
        boolean scrolls = s.shapes.size() > rows;
        s.shapeScroll = Math.max(0, Math.min(Math.max(0, s.shapes.size() - rows), s.shapeScroll));
        for (int r = 0; r < rows && s.shapeScroll + r < s.shapes.size(); r++) {
            int i = s.shapeScroll + r;
            int[] row = shapeRow(l, r, scrolls);
            if (!s.shapes.get(i).worn() && CreationView.inside(shapeButton(row), x, y)) {
                return "reshape:" + i;
            }
            if (CreationView.inside(row, x, y)) {
                return "shape:" + i;
            }
        }
        int[] box = content(l);
        if (scrolls && x >= box[2] - 10 && x < box[2] && y >= box[1] + 26) {
            return y < (box[1] + 26 + box[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }

    /**
     * 5.5.4 (the owner's list: "the hull collection"): her hull's shapes, each a card: its name (worn now, or tried on her), how it
     * sails against her standard hull, what refitting her to it takes, and Refit; above them when it can be done. Her ship shows beside
     * the docked menu in the shape tried on her.
     */
    static void shapes(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l);
        int x = box[0] + 4;
        if (s.shapes.size() <= 1) {
            c.text(c.fit("Her hull comes in one shape.", box[2] - x - 4), x, box[1] + 2, PirateUi.INK_SOFT, false);
            return;
        }
        c.text(c.fit("Refit only at a shipwright's dock, stopped,", box[2] - x - 4), x, box[1] + 1, PirateUi.INK_SOFT, false);
        c.text(c.fit("helm and guns clear, furniture with room.", box[2] - x - 4), x, box[1] + 11, PirateUi.INK_SOFT, false);
        int rows = shapeRows(l);
        boolean scrolls = s.shapes.size() > rows;
        s.shapeScroll = Math.max(0, Math.min(Math.max(0, s.shapes.size() - rows), s.shapeScroll));
        for (int r = 0; r < rows && s.shapeScroll + r < s.shapes.size(); r++) {
            int i = s.shapeScroll + r;
            Shape sh = s.shapes.get(i);
            int[] row = shapeRow(l, r, scrolls);
            boolean tried = s.shapeTrial == i;
            boolean over = hover != null && hover.endsWith(":" + i) && (hover.startsWith("shape:") || hover.startsWith("reshape:"));
            rowCard(c, row, tried, over, sh.worn() ? PirateUi.GOLD : PirateUi.WOOD);
            int[] b = shapeButton(row);
            int end = (sh.worn() ? row[2] : b[0]) - 6;
            int width = end - row[0] - 8;
            c.text(c.fit(sh.name() + (sh.worn() ? "  - her hull now" : tried ? "  - trying on" : ""), width), row[0] + 7, row[1] + 4,
                sh.worn() ? 0xFF7A5232 : PirateUi.INK, false);
            c.text(c.fit(sh.traits(), width), row[0] + 7, row[1] + 14, PirateUi.INK_SOFT, false);
            if (!sh.worn()) {
                costs(c, sh.cost(), row[0] + 7, row[1] + 24, end);
                PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Refit", ("reshape:" + i).equals(hover), affordable(s, sh.cost()));
            }
        }
        if (scrolls) {
            int top = box[1] + 26;
            int x0 = box[2] - 8;
            int h = rows * SHAPE_ROW - 3;
            int thumb = Math.max(12, h * rows / s.shapes.size());
            int at = top + (h - thumb) * s.shapeScroll / Math.max(1, s.shapes.size() - rows);
            c.fill(x0, top, x0 + 4, top + h, PirateUi.PARCHMENT_DARK);
            c.fill(x0, at, x0 + 4, at + thumb, PirateUi.WOOD);
        }
    }
}
