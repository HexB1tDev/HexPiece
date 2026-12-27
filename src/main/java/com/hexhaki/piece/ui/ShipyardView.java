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
 * The shipwright's menu, drawn (pure: previewed by tools/preview/UiPreview "shipyard", run by client/fleet/ShipyardScreen). 6.6.3: in the
 * deck theme (ui/DeckUi), five tabs:
 * <ul>
 *   <li>Ship: her name, her hull and mending it, her rig, and trading her up to her line's next hull.</li>
 *   <li>Fittings: her outfit slots as tiles (her deck cannons and turrets), each shown large when chosen, with its kit made in the
 *       workshop or the fitting taken off.</li>
 *   <li>Workshop: everything the shipwright makes for her, furniture and figureheads, on shelves by kind: a grid of their icons, the one
 *       chosen shown large with what it is made of (each material with how much one has of what it takes) and how long it takes; made
 *       pieces are worked on in a queue of five, each with its progress bar (fleet/Workshop, server/WorkshopServer).</li>
 *   <li>Style: her look, tried on her where she floats beside the menu (docked to the left): her fitting choices, paint, flag,
 *       figurehead and the shape of her hull.</li>
 *   <li>Ships (1.8.9): the other ships of her size she can be made into, each tried on her where she floats, docked as Style is.</li>
 * </ul>
 * Every cost is shown in her owner's materials, what is missing in red; a button one cannot use yet is greyed. The menu only asks: the
 * server checks everything again (server/ShipyardServer).
 */
public final class ShipyardView {
    private ShipyardView() {
    }

    /**
     * One material line: its words ("6 iron ingots"), whether one has enough, and (6.6.3) the material ("minecraft:iron_ingot",
     * "#minecraft:planks"), how many it takes and how many one has.
     */
    public record Cost(String text, boolean enough, String material, int need, int have) {
        public Cost(String text, boolean enough) {
            this(text, enough, "", 0, 0);
        }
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
     * 5.2.6: one of the carvings in the Figurehead tab: its id, name and group, whether it is colossal, what its button does for
     * her now (fleet/Figureheads.press), what that takes and how many one carries.
     */
    public record Carve(String id, String name, String group, boolean colossal, int press, List<Cost> cost, int held, List<Cost> carve) {
        /** 6.6.3: {@code carve} is what carving one more takes, whatever the press does now. */
    }

    public record Furnish(String id, String name, String category, List<Cost> cost, int held, String where) {
    }

    /**
     * 5.5.4: one hull she may have: a shape of hers (its name, how it sails, "+10% speed, ...", whether she wears it, what refitting to it
     * takes), or 1.8.7: {@code design}: another hull of her size she can be made into (its name, its size, strength and guns).
     */
    public record Shape(String id, String name, String traits, boolean worn, List<Cost> cost, boolean design) {
    }

    public record Rig(String name, boolean current, List<Cost> cost) {
    }

    /** One fitting slot: its name, its choices' names (the standard first), the one chosen. */
    public record Option(String name, List<String> choices, int chosen) {
    }

    /** 6.6.3: the tabs; 1.8.9: the other ships of her size on their own, apart from the shapes of her hull. */
    public static final String[] TABS = {"Ship", "Fittings", "Workshop", "Style", "Ships"};
    public static final int SHIP = 0;
    public static final int FITTINGS = 1;
    public static final int WORKSHOP = 2;
    /** Her look, docked to the left so her ship shows beside the menu. */
    public static final int STYLE = 3;
    /** The other ships of her size she can be made into, docked as Style is. */
    public static final int SHIPS = 4;
    /** The Style tab's parts. */
    public static final String[] STYLES = {"Look", "Paint", "Sails", "Flag", "Figurehead", "Hull"};
    public static final int LOOK = 0;
    public static final int PAINT = 1;
    public static final int SAILS = 2;
    public static final int FLAG = 3;
    public static final int FIGUREHEAD = 4;
    public static final int SHAPE = 5;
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
        /** The shipwright's last word (what a press did, or why not), and the clock it is read by (seconds). */
        public final YardWord word = new YardWord();
        public double clock;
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
         * 7.1.8: her owner's crew's name ("": none), whose banner she flies with every other ship of it, and why one may not choose that
         * banner (null: one may: its captain, or a ship of no crew's owner): the Flag tab is then closed to change.
         */
        public String crew = "";
        /** 1.8.9: what her owner's family is to her (family/HomeShip: NONE, HERS, ELSEWHERE). */
        public int kin;
        public String bannerLocked;
        /** Whether the draft differs from her look as applied. */
        public boolean changed;
        public final List<String> groupNames = new ArrayList<>();
        /** Each paint group's colour as built (its swatch's mean). */
        public int[] groupBase = new int[0];
        public int group;
        public int groupScroll;
        /**
         * Her sails (fleet/SailPaint): each one's colour as she has it (set by the screen before {@link #fill}; null: as built) and as
         * the menu tries it, the ones her rig carries, what each shows as built, the row chosen (0 all of them) and the list's scroll.
         */
        public int[] sailsNow;
        public int[] sailPaint = new int[0];
        public int[] appliedSails = new int[0];
        public final List<com.hexhaki.piece.fleet.ShipType.Sail> sailList = new ArrayList<>();
        public final List<Integer> sailsShown = new ArrayList<>();
        public int[] sailBase = new int[0];
        /** What {@link #sailBase} was read for (her hull, livery and cloth). */
        String sailBaseOf = "";
        /** Whether a banner can show on each of them. */
        public boolean[] sailCarries = new boolean[0];
        public int sailAt;
        public int sailScroll;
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
        /** 5.5.4: the shapes of the Hull part ({@link ShipyardView#fillShapes}), the one tried on her (-1 none), its scroll. */
        public final List<Shape> shapes = new ArrayList<>();
        public int shapeTrial = -1;
        /** 1.8.9: the Ships tab's ({@link ShipyardView#fillShips}), the one she is shown as (-1 none), its scroll. */
        public final List<Shape> ships = new ArrayList<>();
        public int shipTrial = -1;
        public int shipScroll;
        /** 1.8.7: the hull the other hulls of her size were listed for, and they (their facts are read once). */
        public String shapesOf = "";
        final List<Shape> designs = new ArrayList<>();
        public int shapeScroll;
        /** The row last pressed and until when it shines (the menu's seconds): the press answered at once, before the server's word. */
        public String pressed;
        public double pressedUntil;
        /** 6.6.3: the Style tab's part open ({@link #LOOK} .. {@link #SHAPE}). */
        public int style;
        /** 6.6.3: the Fittings tab's slot shown large (its row in {@link #slots}). */
        public int slot;
        /** 6.6.3: the Workshop's shelf open (its line in {@link ShipyardView#shelves}), its rail's and grid's scroll (rows). */
        public int shelf = 1;
        /** 6.6.3: the Workshop's rail opened on the figureheads (else on the furniture). */
        public boolean carvingShelf;
        /** 6.6.3: what she is and what her next hull would be (the Ship tab's tables; null: none). */
        public com.hexhaki.piece.fleet.Shipyard.Facts facts;
        public com.hexhaki.piece.fleet.Shipyard.Facts nextFacts;
        /** 1.8.9: her hull's strength and the next hull's; whether that one is her own decks grown stronger (ShipType.sameDecks). */
        public int strength;
        public int nextStrength;
        public boolean nextSame;
        public int railScroll;
        public int gridScroll;
        /** 6.6.3: the piece shown large in the Workshop ("f:N" furniture N, "c:N" carving N; null: the shelf's first). */
        public String pick;
        /** 6.6.3: the carving shown large in the Style tab's Figurehead part (its index in {@link #carvings}; -1: hers or the first). */
        public int head = -1;
        /** 6.6.3: one's workshop queue (fleet/Workshop), the piece worked on first, as the server last said and counted down since. */
        public final List<com.hexhaki.piece.fleet.Workshop.Job> jobs = new ArrayList<>();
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
     * look the first time (and again for a new hull); after that it is the menu's until applied or reverted. 7.1.8: a flag not drawn on
     * here, or not one's to choose ({@link State#bannerLocked}), stays what she flies as that changes (her crew's new banner).
     */
    public static List<Integer> fill(State s, com.hexhaki.piece.fleet.ShipType bare, String rig, java.util.Set<String> installed,
        java.util.Map<String, String> options, float health, boolean creative, boolean sinking, boolean manned,
        java.util.function.ToIntFunction<String> have, int[] paint, byte[] flag, String name, int[] atlas, int atlasW, int atlasH) {
        bare = bare.bare;
        com.hexhaki.piece.fleet.ShipType hull = bare;
        int[] applied = paint != null && paint.length == bare.paintGroups.size() ? paint : com.hexhaki.piece.fleet.ShipLook.originalPaint(bare);
        byte[] appliedFlag = flag != null ? flag : com.hexhaki.piece.fleet.ShipLook.blankFlag();
        int[] appliedSails = com.hexhaki.piece.fleet.SailPaint.valid(bare, s.sailsNow) ? s.sailsNow : com.hexhaki.piece.fleet.SailPaint.blank(bare);
        boolean fresh = !bare.id.equals(s.lookType);
        if (fresh) {
            s.lookType = bare.id;
            s.paint = applied.clone();
            s.flag = appliedFlag.clone();
            s.sailPaint = appliedSails.clone();
            s.sailAt = 0;
            s.sailScroll = 0;
            s.groupNames.clear();
            s.groupBase = new int[bare.paintGroups.size()];
            for (int i = 0; i < bare.paintGroups.size(); i++) {
                com.hexhaki.piece.fleet.ShipType.PaintGroup g = bare.paintGroups.get(i);
                // (her sails are coloured one by one, in the Sails part)
                if (!g.id().equals("sails")) {
                    s.groupNames.add(g.where().isEmpty() ? g.name() : g.name() + " - " + g.where());
                }
                s.groupBase[i] = atlas == null ? 0x808080 : com.hexhaki.piece.fleet.ShipLook.meanColour(atlas, atlasW, atlasH, g.rects());
            }
            s.shade = atlas == null ? null : com.hexhaki.piece.fleet.ShipLook.foldShade();
            s.cloth = atlas == null ? null : clothColours(atlas, atlasW, atlasH);
            s.group = 0;
            s.groupScroll = 0;
            s.undo.clear();
            s.redo.clear();
        }
        if (s.bannerLocked != null || java.util.Arrays.equals(s.flag, s.appliedFlag)) {
            if (!java.util.Arrays.equals(s.flag, appliedFlag)) {
                s.flag = appliedFlag.clone();
                s.undo.clear();
                s.redo.clear();
            }
        }
        s.changed = !java.util.Arrays.equals(s.paint, applied) || !java.util.Arrays.equals(s.flag, appliedFlag)
            || !java.util.Arrays.equals(s.sailPaint, appliedSails);
        s.appliedSails = appliedSails;
        s.sailList.clear();
        s.sailList.addAll(bare.sails);
        s.sailsShown.clear();
        for (int i = 0; i < bare.sails.size(); i++) {
            if (bare.sails.get(i).rigs().contains(rig)) {
                s.sailsShown.add(i);
            }
        }
        // (their own colours are read out of her atlas: once a livery and a cloth, never a frame)
        String cloths = bare.id + "|" + s.livery + "|" + s.sails + "|" + (atlas != null);
        if (!cloths.equals(s.sailBaseOf)) {
            s.sailBaseOf = cloths;
            s.sailBase = new int[bare.sails.size()];
            s.sailCarries = new boolean[s.sailBase.length];
            for (int i = 0; i < s.sailBase.length; i++) {
                s.sailBase[i] = com.hexhaki.piece.fleet.SailPaint.own(atlas, atlasW, atlasH, bare, bare.sails.get(i), s.sails);
                s.sailCarries[i] = com.hexhaki.piece.fleet.SailPaint.carries(bare, bare.sails.get(i));
            }
        }
        if (s.sailAt > s.sailsShown.size()) {
            s.sailAt = 0; // (the rig that carried it is gone)
        }
        if (fresh) {
            pickColour(s);
        }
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
        s.facts = com.hexhaki.piece.fleet.Shipyard.facts(bare, rig);
        s.nextFacts = next == null ? null : com.hexhaki.piece.fleet.Shipyard.facts(next, "working");
        s.strength = Math.round(bare.hullStrength);
        s.nextStrength = next == null ? 0 : Math.round(next.hullStrength);
        s.nextSame = next != null && next.sameDecks(bare);
        // 7.1.9: the bigger hull and the parts she carries more of; her old hull comes back
        s.nextCost = next == null ? List.of() : costs(com.hexhaki.piece.fleet.Shipyard.tradeUp(bare, next), have);
        s.nextBlocked = next == null ? null : com.hexhaki.piece.fleet.Shipwright.upgradeBlocked(bare, sinking, manned);
        return order;
    }

    public static List<Cost> costs(List<com.hexhaki.piece.fleet.Shipwright.Part> parts, java.util.function.ToIntFunction<String> have) {
        List<Cost> out = new ArrayList<>();
        for (com.hexhaki.piece.fleet.Shipwright.Part part : parts) {
            int had = have.applyAsInt(part.material());
            out.add(new Cost(com.hexhaki.piece.fleet.Shipwright.materialName(part.material(), part.count()), had >= part.count(),
                part.material(), part.count(), had));
        }
        return out;
    }



    // ------------------------------------------------------------------------------------------------------------ 6.6.3: the layout

    /** The header's height, the tabs' line under it, and where the content begins. */
    static final int HEAD = 31;
    static final int TABS_H = 15;
    /** The workshop queue's strip at the foot of the Fittings and Workshop tabs. */
    static final int QUEUE_H = 32;

    /** Whether the tab open is one that tries things on her, the menu docked beside her (Style, Ships). */
    public static boolean docked(State s) {
        return s.tab == STYLE || s.tab == SHIPS;
    }

    /**
     * The menu's panel: centred over the darkened world, or (the Style and Ships tabs) docked to the left so her ship shows beside it, trying on
     * what the menu tries.
     */
    public static CreationView.Layout frame(CreationView.Layout l, State s) {
        int w = l.width();
        int h = l.height();
        if (docked(s)) {
            int pw = Math.min(w - 12, Math.max(250, Math.min(330, w / 2 - 6)));
            int ph = Math.min(h - 12, 344);
            int y0 = (h - ph) / 2;
            return new CreationView.Layout(w, h, 6, y0, 6 + pw, y0 + ph);
        }
        int pw = Math.min(w - 12, 540);
        int ph = Math.min(h - 12, 316);
        int x0 = (w - pw) / 2;
        int y0 = (h - ph) / 2;
        return new CreationView.Layout(w, h, x0, y0, x0 + pw, y0 + ph);
    }

    /** The content's box (x0, y0, x1, y1): under the tabs (and the Style tab's parts), over the foot. */
    static int[] content(CreationView.Layout l, State s) {
        int top = l.y0() + HEAD + TABS_H + 6 + (s.tab == STYLE ? 16 : 0);
        return new int[] {l.x0() + 10, top, l.x1() - 10, l.y1() - 22};
    }

    /** The Style tab's content (its parts' editors lay themselves out in it). */
    static int[] styleBox(CreationView.Layout l) {
        return new int[] {l.x0() + 10, l.y0() + HEAD + TABS_H + 22, l.x1() - 10, l.y1() - 24};
    }

    static int[] close(CreationView.Layout l) {
        return new int[] {l.x1() - 17, l.y0() + 6, l.x1() - 6, l.y0() + 17};
    }

    /** A tab's box on the line under the header (each as wide as its word). */
    static int[] tab(UiCanvasWidth c, CreationView.Layout l, int i) {
        int x = l.x0() + 8;
        for (int k = 0; k < i; k++) {
            x += c.width(TABS[k]) + 16;
        }
        int y = l.y0() + HEAD + 1;
        return new int[] {x, y, x + c.width(TABS[i]) + 12, y + TABS_H};
    }

    /** The Style tab's parts' boxes, on a line under the tabs. */
    static int[] styleTab(UiCanvasWidth c, CreationView.Layout l, int i) {
        int room = l.x1() - l.x0() - 20;
        int total = 0;
        for (String part : STYLES) {
            total += c.width(part);
        }
        // (ten pixels about a word where there is room, less in the smallest menu)
        int pad = Math.max(4, Math.min(10, (room - total - 2 * (STYLES.length - 1)) / STYLES.length));
        int gap = Math.max(2, Math.min(8, (room - total - pad * STYLES.length) / (STYLES.length - 1)));
        int x = l.x0() + 10;
        for (int k = 0; k < i; k++) {
            x += c.width(STYLES[k]) + pad + gap;
        }
        int y = l.y0() + HEAD + TABS_H + 4;
        return new int[] {x, y, x + c.width(STYLES[i]) + pad, y + 13};
    }

    /** The queue's place on the tabs' line (its right end): a glance at the piece worked on; pressed, the Workshop. */
    /** Its box beside the tabs: with its bar where there is room, else its clock alone; null where the tabs take the whole line. */
    static int[] queueChip(CreationView.Layout l) {
        int y = l.y0() + HEAD + 2;
        int room = l.x1() - 8 - tab(ESTIMATE, l, TABS.length - 1)[2] - 4;
        int w = room >= 104 ? 104 : 54;
        return room < w ? null : new int[] {l.x1() - 8 - w, y, l.x1() - 8, y + 12};
    }

    /** The foot's buttons, from the right: Apply (or the tab's own), then Revert. */
    static int[] applyButton(CreationView.Layout l) {
        return new int[] {l.x1() - 66, l.y1() - 19, l.x1() - 10, l.y1() - 5};
    }

    static int[] revertButton(CreationView.Layout l) {
        return new int[] {l.x1() - 126, l.y1() - 19, l.x1() - 70, l.y1() - 5};
    }

    /** The width the menu's font gives a text (the drawing canvas's, or an estimate where none is at hand: the mouse's questions). */
    public interface UiCanvasWidth {
        int width(String text);
    }

    /** Minecraft's font as near as the mouse needs it: most letters 6 pixels, the narrow ones less. */
    static final UiCanvasWidth ESTIMATE = text -> {
        int w = 0;
        for (int i = 0; i < text.length(); i++) {
            char ch = text.charAt(i);
            w += "il.,:;'!|".indexOf(ch) >= 0 ? 2 : "It[]".indexOf(ch) >= 0 ? 4 : "fk<>\"() ".indexOf(ch) >= 0 ? 5 : 6;
        }
        return w;
    };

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

    /** Whether the workshop's queue has room for one more piece. */
    static boolean room(State s) {
        return s.creative || s.jobs.size() < com.hexhaki.piece.fleet.Workshop.MOST;
    }

    // ---------------------------------------------------------------------------------------------------------- the Ship tab

    /** The Ship tab's two columns: her name, hull and rig on the left; trading her up on the right. */
    static int[] leftColumn(int[] box) {
        int mid = box[0] + (box[2] - box[0]) * 54 / 100;
        return new int[] {box[0], box[1], mid - 6, box[3]};
    }

    static int[] rightColumn(int[] box) {
        int mid = box[0] + (box[2] - box[0]) * 54 / 100;
        return new int[] {mid + 6, box[1], box[2], box[3]};
    }

    static int[] renameButton(CreationView.Layout l, State s) {
        int[] col = leftColumn(content(l, s));
        return new int[] {col[2] - 52, col[1] + 11, col[2], col[1] + 25};
    }

    static int[] mendButton(CreationView.Layout l, State s) {
        int[] col = leftColumn(content(l, s));
        return new int[] {col[2] - 52, col[1] + 55, col[2], col[1] + 69};
    }

    /** The rig cards (under her hull). */
    static int[] rigRow(CreationView.Layout l, State s, int i) {
        int[] col = leftColumn(content(l, s));
        int top = col[1] + 88;
        return new int[] {col[0], top + i * 24, col[2], top + i * 24 + 21};
    }

    static int[] rigButton(int[] row) {
        int mid = (row[1] + row[3]) / 2;
        return new int[] {row[2] - 40, mid - 7, row[2] - 4, mid + 7};
    }

    /** The trade-up card and its button. */
    static int[] tradeCard(CreationView.Layout l, State s) {
        int[] col = rightColumn(content(l, s));
        return new int[] {col[0], col[1] + 11, col[2], col[3] - (s.kin != com.hexhaki.piece.family.HomeShip.NONE ? FAMILY_H : 0)};
    }

    /** 1.8.9: the room under it for who lives aboard her, and the button that has them move to her. */
    static final int FAMILY_H = 34;

    static int[] familyButton(CreationView.Layout l, State s) {
        int[] col = rightColumn(content(l, s));
        return new int[] {col[2] - 52, col[3] - 17, col[2], col[3] - 3};
    }

    static int[] upgradeButton(CreationView.Layout l, State s) {
        int[] card = tradeCard(l, s);
        return new int[] {card[0] + 6, card[3] - 20, card[2] - 6, card[3] - 6};
    }

    // ---------------------------------------------------------------------------------------------------------- the Fittings tab

    /** The detail panel's width: a third of the content, 118 to 156 pixels. */
    static int detailWidth(int[] box) {
        return Math.max(118, Math.min(156, (box[2] - box[0]) / 3));
    }

    /** The grid's area in the Fittings tab: left of the detail, over the queue. */
    static int[] slotArea(CreationView.Layout l, State s) {
        int[] box = content(l, s);
        return new int[] {box[0], box[1], box[2] - detailWidth(box) - 8, box[3] - QUEUE_H - 6};
    }

    static int[] detail(CreationView.Layout l, State s) {
        int[] box = content(l, s);
        return new int[] {box[2] - detailWidth(box), box[1], box[2], box[3] - QUEUE_H - 6};
    }

    static final int SLOT_W = 58;
    static final int SLOT_H = 46;

    static int slotColumns(int[] area) {
        return Math.max(1, (area[2] - area[0] - 6 + 4) / (SLOT_W + 4));
    }

    /** A slot tile's width: the columns widened to fill the area (at most 84). */
    static int slotWidth(int[] area) {
        int cols = slotColumns(area);
        return Math.min(84, (area[2] - area[0] - 6 - 4 * (cols - 1)) / cols);
    }

    static int slotRows(int[] area) {
        return Math.max(1, (area[3] - area[1] + 4) / (SLOT_H + 4));
    }

    static int[] slotTile(int[] area, int k) {
        int cols = slotColumns(area);
        int w = slotWidth(area);
        int x = area[0] + (k % cols) * (w + 4);
        int y = area[1] + (k / cols) * (SLOT_H + 4);
        return new int[] {x, y, x + w, y + SLOT_H};
    }

    /** The detail panel's action button (Make kit, Remove, Craft, Carve, Fit, ...). */
    static int[] detailButton(int[] d) {
        return new int[] {d[0] + 6, d[3] - 20, d[2] - 6, d[3] - 6};
    }

    /**
     * The detail panel's display (the chosen piece shown large): as tall as the panel spares over {@code below} pixels of words and
     * its button, 24 to 64 pixels.
     */
    static int[] display(int[] d, int below) {
        int side = Math.max(24, Math.min(64, Math.min(d[2] - d[0] - 32, d[3] - d[1] - 12 - below)));
        int cx = (d[0] + d[2]) / 2;
        return new int[] {cx - side / 2 - 10, d[1] + 6, cx + side / 2 + 10, d[1] + 6 + side};
    }

    // ---------------------------------------------------------------------------------------------------------- the Workshop

    /** One line of the Workshop's rail: a heading ("Furniture", "Figureheads") or a shelf (its kind, "All" first). */
    public record Shelf(String label, boolean heading, boolean carvings, int index) {
    }

    /**
     * The rail: two headings, Furniture and Figureheads, the open one's shelves under it (its kinds, "All" first); a heading pressed
     * opens it on its "All".
     */
    public static List<Shelf> shelves(State s) {
        List<Shelf> out = new ArrayList<>();
        out.add(new Shelf("Furniture", true, false, -1));
        for (int i = 0; !s.carvingShelf && i < s.kinds.size(); i++) {
            out.add(new Shelf(s.kinds.get(i), false, false, i));
        }
        out.add(new Shelf("Figureheads", true, true, -1));
        for (int i = 0; s.carvingShelf && i < s.carvingGroups.size(); i++) {
            out.add(new Shelf(s.carvingGroups.get(i), false, true, i));
        }
        return out;
    }

    /** A rail line pressed: a heading opens its section on its first shelf; a shelf opens. */
    static void openShelf(State s, int i) {
        List<Shelf> all = shelves(s);
        if (i < 0 || i >= all.size()) {
            return;
        }
        Shelf sh = all.get(i);
        if (sh.heading()) {
            s.carvingShelf = sh.carvings();
            List<Shelf> now = shelves(s);
            for (int k = 0; k < now.size(); k++) {
                if (now.get(k).heading() && now.get(k).carvings() == s.carvingShelf) {
                    s.shelf = k + 1;
                }
            }
            s.railScroll = 0;
        } else {
            s.shelf = i;
        }
        s.gridScroll = 0;
        s.pick = null;
    }

    /** The shelf open (a heading never is: the shelf under it). */
    static Shelf shelf(State s) {
        List<Shelf> all = shelves(s);
        int i = Math.max(0, Math.min(all.size() - 1, s.shelf));
        if (all.get(i).heading() && i + 1 < all.size()) {
            i++;
        }
        s.shelf = i;
        return all.get(i);
    }

    /** What the open shelf shows, as picks ("f:N" or "c:N"). */
    public static List<String> shelved(State s) {
        Shelf sh = shelf(s);
        List<String> out = new ArrayList<>();
        if (sh.carvings()) {
            s.carvingGroup = sh.index();
            for (int i : shownCarvings(s)) {
                out.add("c:" + i);
            }
        } else {
            s.kind = sh.index();
            for (int i : shown(s)) {
                out.add("f:" + i);
            }
        }
        return out;
    }

    static final int RAIL_ROW = 12;
    static final int CELL = 30;

    static int railWidth(int[] box) {
        return box[2] - box[0] >= 460 ? 92 : 78;
    }

    static int[] rail(CreationView.Layout l, State s) {
        int[] box = content(l, s);
        return new int[] {box[0], box[1], box[0] + railWidth(box), box[3] - QUEUE_H - 6};
    }

    static int railRows(int[] rail) {
        return Math.max(1, (rail[3] - rail[1] - 4) / RAIL_ROW);
    }

    static int[] grid(CreationView.Layout l, State s) {
        int[] box = content(l, s);
        return new int[] {box[0] + railWidth(box) + 8, box[1], box[2] - detailWidth(box) - 8, box[3] - QUEUE_H - 6};
    }

    static int gridColumns(int[] g) {
        return Math.max(1, (g[2] - g[0] - 6 + 3) / (CELL + 3));
    }

    /** A cell's side: as many {@link #CELL}-pixel cells as fit across, widened to fill it (at most 40). */
    static int cellSide(int[] g) {
        int cols = gridColumns(g);
        return Math.max(16, Math.min(40, (g[2] - g[0] - 6 - 3 * (cols - 1)) / cols));
    }

    static int gridRows(int[] g) {
        return Math.max(1, (g[3] - g[1] + 3) / (cellSide(g) + 3));
    }

    static int[] cell(int[] g, int k) {
        int cols = gridColumns(g);
        int side = cellSide(g);
        int x = g[0] + (k % cols) * (side + 3);
        int y = g[1] + (k / cols) * (side + 3);
        return new int[] {x, y, x + side, y + side};
    }

    /** The most the grid scrolls (rows). */
    static int gridMax(CreationView.Layout l, State s) {
        int[] g = grid(l, s);
        int cols = gridColumns(g);
        int rows = (shelved(s).size() + cols - 1) / cols;
        return Math.max(0, rows - gridRows(g));
    }

    static int railMax(CreationView.Layout l, State s) {
        return Math.max(0, shelves(s).size() - railRows(rail(l, s)));
    }

    /** The piece shown large: the one picked if the shelf shows it, else the shelf's first (null: an empty shelf). */
    static String picked(State s) {
        List<String> on = shelved(s);
        if (s.pick != null && on.contains(s.pick)) {
            return s.pick;
        }
        return on.isEmpty() ? null : on.get(0);
    }

    // ---------------------------------------------------------------------------------------------------------- the queue

    /** The queue's strip, and its five places. */
    static int[] queueStrip(CreationView.Layout l, State s) {
        int[] box = content(l, s);
        return new int[] {box[0], box[3] - QUEUE_H, box[2], box[3]};
    }

    static int[] queueSlot(int[] strip, int i) {
        int left = strip[0] + 58;
        int w = (strip[2] - left - 4 * 4) / com.hexhaki.piece.fleet.Workshop.MOST;
        int x = left + i * (w + 4);
        return new int[] {x, strip[1] + 2, x + w, strip[3] - 2};
    }

    static int[] cancelBox(int[] slot) {
        return new int[] {slot[2] - 10, slot[1] + 1, slot[2] - 1, slot[1] + 10};
    }

    // ---------------------------------------------------------------------------------------------------------- the Style tab

    /** The Look part's rows. */
    static final int ROW = 24;

    static int lookRows(CreationView.Layout l) {
        int[] box = styleBox(l);
        return Math.max(1, (box[3] - box[1]) / ROW);
    }

    /** 5.1.3: the Look part's fitting rows, for her options' order (her livery and sail cloth rows not counted). */
    public static int optionIndex(State s, int row) {
        return row - (s.liveryRow >= 0 ? 1 : 0) - (s.sailRow >= 0 ? 1 : 0);
    }

    /** The choice boxes of an option row (x0, y0, x1, y1 each). */
    static int[][] choiceBoxes(int[] row, int count) {
        int left = row[0] + Math.min(96, (row[2] - row[0]) / 3);
        int gap = 3;
        int w = Math.max(30, Math.min(90, (row[2] - left - gap * (count - 1)) / Math.max(1, count)));
        int[][] out = new int[count][];
        for (int i = 0; i < count; i++) {
            int x = left + i * (w + gap);
            out[i] = new int[] {x, row[1] + 3, x + w, row[3] - 3};
        }
        return out;
    }

    /** The Figurehead part: its group's selector, its grid of carvings and the carving shown large under it. */
    static int[] headGroup(CreationView.Layout l) {
        int[] box = styleBox(l);
        return new int[] {box[0], box[1], box[2], box[1] + 13};
    }

    static int[] headArrow(CreationView.Layout l, boolean next) {
        int[] g = headGroup(l);
        return next ? new int[] {g[2] - 14, g[1], g[2], g[3]} : new int[] {g[0], g[1], g[0] + 14, g[3]};
    }

    static int[] headGrid(CreationView.Layout l) {
        int[] box = styleBox(l);
        int[] wide = {box[0], box[1] + 17, box[2], box[3]};
        int side = cellSide(wide);
        int rows = Math.max(1, Math.min(3, (box[3] - box[1] - 17 - 64) / (side + 3)));
        return new int[] {box[0], box[1] + 17, box[2], box[1] + 17 + rows * (side + 3) - 3};
    }

    static int[] headDetail(CreationView.Layout l) {
        int[] box = styleBox(l);
        int[] g = headGrid(l);
        return new int[] {box[0], g[3] + 4, box[2], box[3]};
    }

    static int headMax(CreationView.Layout l, State s) {
        int[] g = headGrid(l);
        int cols = gridColumns(g);
        return Math.max(0, (shownCarvings(s).size() + cols - 1) / cols - gridRows(g));
    }

    /**
     * 1.8.9: the Ships tab's cards: the other ships of her size, whichever side built them (fleet/Shipyard.designs, in its order:
     * Shipwright.DESIGN's).
     */
    public static void fillShips(State s, com.hexhaki.piece.fleet.ShipType ship, java.util.function.ToIntFunction<String> have) {
        com.hexhaki.piece.fleet.ShipType bare = ship.bare;
        if (!bare.id.equals(s.shapesOf)) {
            s.shapesOf = bare.id;
            s.designs.clear();
            for (String id : com.hexhaki.piece.fleet.Shipyard.designs(bare)) {
                com.hexhaki.piece.fleet.ShipType to = com.hexhaki.piece.fleet.ShipTypes.get(id);
                s.designs.add(new Shape(id, to.name, com.hexhaki.piece.fleet.Shipwright.design(to,
                    com.hexhaki.piece.fleet.Shipyard.facts(to, "working")), false, List.of(), true));
            }
            s.shipTrial = -1;
            s.shapeTrial = -1;
        }
        s.ships.clear();
        List<Cost> cost = costs(com.hexhaki.piece.fleet.Shipwright.design(bare), have);
        for (Shape d : s.designs) {
            s.ships.add(new Shape(d.id(), d.name(), d.traits(), false, cost, true));
        }
        if (s.shipTrial >= s.ships.size()) {
            s.shipTrial = -1;
        }
    }

    /** The Hull part's cards: the shapes her hull is made in (ShipType.shells, in its order: Shipwright.SHELL's; none where she has one). */
    public static void fillShapes(State s, com.hexhaki.piece.fleet.ShipType ship, String shell, java.util.function.ToIntFunction<String> have) {
        com.hexhaki.piece.fleet.ShipType bare = ship.bare;
        s.shapes.clear();
        if (bare.shells.size() > 1) {
            for (com.hexhaki.piece.fleet.ShipType.Shell one : bare.shells) {
                s.shapes.add(new Shape(one.id(), one.name(), com.hexhaki.piece.fleet.Shipwright.traits(one), one.id().equals(shell),
                    costs(com.hexhaki.piece.fleet.Shipwright.shell(bare, one), have), false));
            }
        }
        if (s.shapeTrial >= s.shapes.size()) {
            s.shapeTrial = -1;
        }
    }

    /** The Hull part's and the Ships tab's cards. */
    static final int SHAPE_ROW = 36;

    /** The cards of the tab open: the other ships' on Ships, else the shapes of her hull. */
    static List<Shape> cards(State s) {
        return s.tab == SHIPS ? s.ships : s.shapes;
    }

    /** Where they are drawn: on Ships from the line the Style tab's parts take. */
    static int[] cardBox(CreationView.Layout l, State s) {
        int[] box = styleBox(l);
        return s.tab == SHIPS ? new int[] {box[0], box[1] - 14, box[2], box[3]} : box;
    }

    static int cardScroll(CreationView.Layout l, State s) {
        int scroll = Math.max(0, Math.min(Math.max(0, cards(s).size() - shapeRows(l, s)), s.tab == SHIPS ? s.shipScroll : s.shapeScroll));
        if (s.tab == SHIPS) {
            s.shipScroll = scroll;
        } else {
            s.shapeScroll = scroll;
        }
        return scroll;
    }

    static int shapeRows(CreationView.Layout l, State s) {
        int[] box = cardBox(l, s);
        return Math.max(1, (box[3] - box[1] - 24) / SHAPE_ROW);
    }

    static int[] shapeRow(CreationView.Layout l, State s, int r, boolean scrolls) {
        int[] box = cardBox(l, s);
        int top = box[1] + 24 + r * SHAPE_ROW;
        return new int[] {box[0], top, box[2] - (scrolls ? 8 : 0), top + SHAPE_ROW - 4};
    }

    /** Its button, over the line its cost runs along ({@link #shapes}). */
    static int[] shapeButton(int[] row) {
        return new int[] {row[2] - 60, row[1] + 5, row[2] - 6, row[1] + 20};
    }

    /** How far the list under the mouse may scroll. */
    public static int maxScroll(CreationView.Layout l, State s) {
        l = frame(l, s);
        if (s.tab == FITTINGS) {
            int[] area = slotArea(l, s);
            int cols = slotColumns(area);
            return Math.max(0, (s.slots.size() + cols - 1) / cols - slotRows(area));
        }
        if (s.tab == WORKSHOP) {
            return gridMax(l, s);
        }
        if (s.tab == SHIPS) {
            return Math.max(0, s.ships.size() - shapeRows(l, s));
        }
        if (s.tab == STYLE) {
            return switch (s.style) {
                case LOOK -> Math.max(0, s.options.size() - lookRows(l));
                case FIGUREHEAD -> headMax(l, s);
                case SHAPE -> Math.max(0, s.shapes.size() - shapeRows(l, s));
                case PAINT -> Math.max(0, s.groupNames.size() - groupRows(l));
                case SAILS -> Math.max(0, sailCount(s) - sailRows(l));
                default -> 0;
            };
        }
        return 0;
    }


    // ---------------------------------------------------------------------------------------------------------- the mouse

    /**
     * What is under the mouse, as a word the screen and {@link #click} act on: "tab:N", "style:N", "close", "apply", "revert", "queue",
     * "cancel:N" (the queue's piece N), "up" / "down" (a list's scroll); the Ship tab's "rename", "name-save", "mend", "upgrade", "family",
     * "rig:N"; the Fittings tab's "slot:N" (a slot shown large), "fit:N" (its kit made), "remove:N"; the Workshop's "shelf:N", "pick:f:N"
     * / "pick:c:N" (a piece shown large), "craft:N" (furniture N made), "make:N" (carving N carved); the Style tab's "option:N:M",
     * the paint's and flag's own words, "sail:N" (0: all of them), "banner" (shown on the sails chosen or not), "head:N" (a carving shown large and tried on her), "press:N" (its button: Carve, Fit, Take off,
     * Upgrade), "kind:prev" / "kind:next" (the carvings' group), "shape:N", "reshape:N"; the Ships tab's "ship:N" (shown as that ship), "convert:N"; or null.
     */
    public static String at(CreationView.Layout full, State s, double x, double y) {
        CreationView.Layout l = frame(full, s);
        if (CreationView.inside(close(l), x, y)) {
            return "close";
        }
        for (int i = 0; i < TABS.length; i++) {
            if (CreationView.inside(tab(ESTIMATE, l, i), x, y)) {
                return "tab:" + i;
            }
        }
        int[] chip = s.tab != WORKSHOP && !s.jobs.isEmpty() ? queueChip(l) : null;
        if (chip != null && CreationView.inside(chip, x, y)) {
            return "queue";
        }
        if (s.tab == SHIPS) {
            return atShape(l, s, x, y);
        }
        if (s.tab == STYLE) {
            for (int i = 0; i < STYLES.length; i++) {
                if (CreationView.inside(styleTab(ESTIMATE, l, i), x, y)) {
                    return "style:" + i;
                }
            }
            if (s.changed && CreationView.inside(applyButton(l), x, y)) {
                return "apply";
            }
            if (s.changed && CreationView.inside(revertButton(l), x, y)) {
                return "revert";
            }
            return switch (s.style) {
                case PAINT -> atPaint(l, s, x, y);
                case SAILS -> atSails(l, s, x, y);
                case FLAG -> atFlag(l, s, x, y);
                case FIGUREHEAD -> atHead(l, s, x, y);
                case SHAPE -> atShape(l, s, x, y);
                default -> atLook(l, s, x, y);
            };
        }
        if (s.tab == FITTINGS || s.tab == WORKSHOP) {
            int[] strip = queueStrip(l, s);
            for (int i = 0; i < s.jobs.size() && i < com.hexhaki.piece.fleet.Workshop.MOST; i++) {
                if (CreationView.inside(queueSlot(strip, i), x, y)) {
                    return "cancel:" + i;
                }
            }
        }
        if (s.tab == SHIP) {
            if (CreationView.inside(renameButton(l, s), x, y)) {
                return s.nameText == null ? "rename" : "name-save";
            }
            if (!s.mendCost.isEmpty() && CreationView.inside(mendButton(l, s), x, y)) {
                return "mend";
            }
            for (int i = 0; i < s.rigs.size(); i++) {
                if (!s.rigs.get(i).current() && CreationView.inside(rigButton(rigRow(l, s, i)), x, y)) {
                    return "rig:" + i;
                }
            }
            if (s.kin == com.hexhaki.piece.family.HomeShip.ELSEWHERE && CreationView.inside(familyButton(l, s), x, y)) {
                return "family";
            }
            if (s.next != null && CreationView.inside(upgradeButton(l, s), x, y)) {
                return "upgrade";
            }
            return null;
        }
        if (s.tab == FITTINGS) {
            int[] area = slotArea(l, s);
            int cols = slotColumns(area);
            int max = maxScroll(full, s);
            s.scroll = Math.max(0, Math.min(max, s.scroll));
            for (int k = 0; k < cols * slotRows(area); k++) {
                int i = s.scroll * cols + k;
                if (i < s.slots.size() && CreationView.inside(slotTile(area, k), x, y)) {
                    return "slot:" + i;
                }
            }
            if (!s.slots.isEmpty() && CreationView.inside(detailButton(detail(l, s)), x, y)) {
                int i = Math.max(0, Math.min(s.slots.size() - 1, s.slot));
                return (s.slots.get(i).fitted() ? "remove:" : "fit:") + i;
            }
            if (max > 0 && x >= area[2] - 6 && x < area[2] && y >= area[1] && y < area[3]) {
                return y < (area[1] + area[3]) / 2.0 ? "up" : "down";
            }
            return null;
        }
        // the Workshop
        int[] r = rail(l, s);
        List<Shelf> shelves = shelves(s);
        int rows = railRows(r);
        s.railScroll = Math.max(0, Math.min(railMax(l, s), s.railScroll));
        for (int k = 0; k < rows && s.railScroll + k < shelves.size(); k++) {
            int i = s.railScroll + k;
            int[] line = {r[0], r[1] + 2 + k * RAIL_ROW, r[2], r[1] + 2 + (k + 1) * RAIL_ROW};
            if (CreationView.inside(line, x, y) && !(shelves.get(i).heading() && shelves.get(i).carvings() == s.carvingShelf)) {
                return "shelf:" + i;
            }
        }
        int[] g = grid(l, s);
        List<String> on = shelved(s);
        int cols = gridColumns(g);
        s.gridScroll = Math.max(0, Math.min(gridMax(l, s), s.gridScroll));
        for (int k = 0; k < cols * gridRows(g); k++) {
            int i = s.gridScroll * cols + k;
            if (i < on.size() && CreationView.inside(cell(g, k), x, y)) {
                return "pick:" + on.get(i);
            }
        }
        String p = picked(s);
        if (p != null && CreationView.inside(detailButton(detail(l, s)), x, y)) {
            int i = Integer.parseInt(p.substring(2));
            return (p.startsWith("f:") ? "craft:" : "make:") + i;
        }
        if (gridMax(l, s) > 0 && x >= g[2] - 6 && x < g[2] && y >= g[1] && y < g[3]) {
            return y < (g[1] + g[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }

    static String atLook(CreationView.Layout l, State s, double x, double y) {
        int[] box = styleBox(l);
        int rows = lookRows(l);
        int max = Math.max(0, s.options.size() - rows);
        s.lookScroll = Math.max(0, Math.min(max, s.lookScroll));
        for (int r = 0; r < rows && s.lookScroll + r < s.options.size(); r++) {
            int i = s.lookScroll + r;
            int[] row = {box[0], box[1] + r * ROW, box[2] - (max > 0 ? 8 : 0), box[1] + (r + 1) * ROW - 2};
            int[][] boxes = choiceBoxes(row, s.options.get(i).choices().size());
            for (int m = 0; m < boxes.length; m++) {
                if (CreationView.inside(boxes[m], x, y)) {
                    return "option:" + i + ":" + m;
                }
            }
        }
        if (max > 0 && x >= box[2] - 6 && x < box[2] && y >= box[1] && y < box[3]) {
            return y < (box[1] + box[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }

    static String atHead(CreationView.Layout l, State s, double x, double y) {
        if (s.carvingGroups.size() > 1) {
            if (CreationView.inside(headArrow(l, false), x, y)) {
                return "kind:prev";
            }
            if (CreationView.inside(headArrow(l, true), x, y)) {
                return "kind:next";
            }
        }
        int[] g = headGrid(l);
        List<Integer> shown = shownCarvings(s);
        int cols = gridColumns(g);
        s.carvingScroll = Math.max(0, Math.min(headMax(l, s), s.carvingScroll));
        for (int k = 0; k < cols * gridRows(g); k++) {
            int i = s.carvingScroll * cols + k;
            if (i < shown.size() && CreationView.inside(cell(g, k), x, y)) {
                return "head:" + shown.get(i);
            }
        }
        int head = headShown(s);
        if (head >= 0 && CreationView.inside(headButton(headDetail(l)), x, y)) {
            return "press:" + head;
        }
        if (headMax(l, s) > 0 && x >= g[2] - 6 && x < g[2] && y >= g[1] && y < g[3]) {
            return y < (g[1] + g[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }

    /** The carving the Figurehead part shows large: the one chosen, else the one on her bow, else the group's first (-1: none). */
    static int headShown(State s) {
        if (s.head >= 0 && s.head < s.carvings.size()) {
            return s.head;
        }
        for (int i = 0; i < s.carvings.size(); i++) {
            if (s.carvings.get(i).id().equals(s.fitted)) {
                return i;
            }
        }
        List<Integer> shown = shownCarvings(s);
        return shown.isEmpty() ? -1 : shown.get(0);
    }

    static int[] headButton(int[] d) {
        return new int[] {d[2] - 70, d[3] - 18, d[2] - 4, d[3] - 4};
    }

    static String atShape(CreationView.Layout l, State s, double x, double y) {
        List<Shape> cards = cards(s);
        boolean ships = s.tab == SHIPS;
        int rows = shapeRows(l, s);
        boolean scrolls = cards.size() > rows;
        int from = cardScroll(l, s);
        for (int r = 0; r < rows && from + r < cards.size(); r++) {
            int i = from + r;
            int[] row = shapeRow(l, s, r, scrolls);
            if (!cards.get(i).worn() && CreationView.inside(shapeButton(row), x, y)) {
                return (ships ? "convert:" : "reshape:") + i;
            }
            if (CreationView.inside(row, x, y)) {
                return (ships ? "ship:" : "shape:") + i;
            }
        }
        int[] box = cardBox(l, s);
        if (scrolls && x >= box[2] - 6 && x < box[2] && y >= box[1] + 24) {
            return y < (box[1] + 24 + box[3]) / 2.0 ? "up" : "down";
        }
        return null;
    }


    /** A tab, a choice or a scroll applied here (true: handled); the screen sends the rest to the server. */
    public static boolean click(CreationView.Layout l, State s, String what) {
        if (what == null) {
            return false;
        }
        if (what.startsWith("tab:")) {
            s.tab = Integer.parseInt(what.substring(4));
            return true;
        }
        if (what.equals("queue")) {
            s.tab = WORKSHOP;
            return true;
        }
        if (what.startsWith("style:")) {
            s.style = Integer.parseInt(what.substring(6));
            pickColour(s);
            return true;
        }
        if (what.startsWith("slot:")) {
            s.slot = Integer.parseInt(what.substring(5));
            return true;
        }
        if (what.startsWith("shelf:")) {
            openShelf(s, Integer.parseInt(what.substring(6)));
            return true;
        }
        if (what.startsWith("pick:")) {
            s.pick = what.substring(5);
            return true;
        }
        if (what.startsWith("kind:")) {
            // the Figurehead part's group, a step either way
            int n = Math.max(1, s.carvingGroups.size());
            s.carvingGroup = what.endsWith("prev") ? (s.carvingGroup + n - 1) % n : (s.carvingGroup + 1) % n;
            s.carvingScroll = 0;
            s.head = -1;
            return true;
        }
        if (what.startsWith("shape:")) {
            // 5.5.4: a hull shape clicked is tried on her (clicked again: her own again)
            int i = Integer.parseInt(what.substring(6));
            s.shapeTrial = s.shapeTrial == i ? -1 : i;
            return true;
        }
        if (what.startsWith("ship:")) {
            // 1.8.9: another ship clicked: she is shown as that one (clicked again: as herself)
            int i = Integer.parseInt(what.substring(5));
            s.shipTrial = s.shipTrial == i ? -1 : i;
            return true;
        }
        if (what.startsWith("head:")) {
            // a carving clicked is shown large and tried on her (clicked again: no longer tried)
            int i = Integer.parseInt(what.substring(5));
            if (i >= 0 && i < s.carvings.size()) {
                String id = s.carvings.get(i).id();
                s.trial = id.equals(s.trial) ? null : id;
                s.head = i;
            }
            return true;
        }
        if (what.equals("up") || what.equals("down")) {
            scroll(l, s, what.equals("up") ? -1 : 1);
            return true;
        }
        return false;
    }

    /** The list the tab shows scrolled {@code by} rows. */
    static void scroll(CreationView.Layout l, State s, int by) {
        int max = maxScroll(l, s);
        if (s.tab == FITTINGS) {
            s.scroll = Math.max(0, Math.min(max, s.scroll + by));
        } else if (s.tab == WORKSHOP) {
            s.gridScroll = Math.max(0, Math.min(max, s.gridScroll + by));
        } else if (s.tab == SHIPS) {
            s.shipScroll = Math.max(0, Math.min(max, s.shipScroll + by));
        } else if (s.tab == STYLE) {
            switch (s.style) {
                case LOOK -> s.lookScroll = Math.max(0, Math.min(max, s.lookScroll + by));
                case FIGUREHEAD -> s.carvingScroll = Math.max(0, Math.min(max, s.carvingScroll + by));
                case SHAPE -> s.shapeScroll = Math.max(0, Math.min(max, s.shapeScroll + by));
                case PAINT -> s.groupScroll = Math.max(0, Math.min(max, s.groupScroll + by));
                case SAILS -> s.sailScroll = Math.max(0, Math.min(max, s.sailScroll + by));
                default -> {
                }
            }
        }
    }

    /** The mouse wheel at (x, y): the Workshop's rail when over it, else the list the tab shows. */
    public static void wheel(CreationView.Layout full, State s, double delta, double x, double y) {
        CreationView.Layout l = frame(full, s);
        int by = delta > 0 ? -1 : 1;
        if (s.tab == WORKSHOP && CreationView.inside(rail(l, s), x, y)) {
            s.railScroll = Math.max(0, Math.min(railMax(l, s), s.railScroll + by));
            return;
        }
        scroll(full, s, by);
    }

    public static void wheel(CreationView.Layout full, State s, double delta) {
        scroll(full, s, delta > 0 ? -1 : 1);
    }

    /** Whether her figurehead and hull shape tried on her are shown now (the Style tab's parts open). */
    public static boolean figureheadOpen(State s) {
        return s.tab == STYLE && s.style == FIGUREHEAD;
    }

    public static boolean shapeOpen(State s) {
        return s.tab == STYLE && s.style == SHAPE;
    }

    /** The shape of her hull and the ship she is shown as while the menu tries them on her (null: neither). */
    public static Shape tried(State s) {
        return shapeOpen(s) && s.shapeTrial >= 0 && s.shapeTrial < s.shapes.size() ? s.shapes.get(s.shapeTrial)
            : s.tab == SHIPS && s.shipTrial >= 0 && s.shipTrial < s.ships.size() ? s.ships.get(s.shipTrial) : null;
    }


    static final int GROUP_ROW = 14;
    static final String[] TOOL_NAMES = {"Brush", "Big", "Fill", "Mirror", "Undo", "Redo", "Clear"};
    static final String[] TOOLS = {"brush", "big", "fill", "mirror", "undo", "redo", "clear"};
    static int listWidth(CreationView.Layout l) {
        int[] box = styleBox(l);
        return Math.min(130, (box[2] - box[0]) / 2 - 4);
    }

    static int groupRows(CreationView.Layout l) {
        int[] box = styleBox(l);
        return Math.max(1, (box[3] - box[1]) / GROUP_ROW);
    }

    static int[] sv(CreationView.Layout l) {
        int[] box = styleBox(l);
        int x = box[0] + listWidth(l) + 8;
        int side = Math.max(24, Math.min(Math.min(120, box[3] - box[1] - 52), box[2] - x - 18));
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
        int[] box = styleBox(l);
        int lw = listWidth(l);
        for (int r = 0; r < groupRows(l) && s.groupScroll + r < s.groupNames.size(); r++) {
            if (CreationView.inside(new int[] {box[0], box[1] + r * GROUP_ROW, box[0] + lw, box[1] + (r + 1) * GROUP_ROW - 1}, x, y)) {
                return "group:" + (s.groupScroll + r);
            }
        }
        return s.groupNames.isEmpty() ? null : atPicker(l, x, y);
    }

    /** The colour picker's words, the same for a part of her and a sail. */
    static String atPicker(CreationView.Layout l, double x, double y) {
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

    /** The rows of the Sails part: all of them together, then each one her rig carries. */
    static int sailCount(State s) {
        return s.sailsShown.isEmpty() ? 0 : 1 + s.sailsShown.size();
    }

    /** How many rows show, over the banner's button at the foot of the list. */
    static int sailRows(CreationView.Layout l) {
        int[] box = styleBox(l);
        return Math.max(1, (box[3] - box[1] - 18) / GROUP_ROW);
    }

    static int[] bannerButton(CreationView.Layout l) {
        int[] box = styleBox(l);
        return new int[] {box[0], box[3] - 14, box[0] + listWidth(l), box[3]};
    }

    /** The widest a sail is drawn in the chart (pixels): a single sail does not fill it. */
    private static final double CHART_SAIL = 56.0;

    /** Her masts and sails drawn small under the list, as high as they need (null where there is no room for them). */
    static int[] sailChart(CreationView.Layout l, State s) {
        int[] box = styleBox(l);
        int top = box[1] + Math.min(sailRows(l), sailCount(s)) * GROUP_ROW + 5;
        int room = bannerButton(l)[1] - 5 - top;
        if (room < 34 || s.sailsShown.isEmpty()) {
            return null;
        }
        double[] span = sailSpan(s);
        double high = (span[1] - span[0]) * Math.min(CHART_SAIL, (listWidth(l) - 8.0) / span[3] - 4.0) / span[2];
        return new int[] {box[0], top, box[0] + listWidth(l), top + Math.min(room, (int) Math.ceil(high) + 15)};
    }

    /** Of the sails shown: the foot of the lowest and the head of the highest, the width of the widest (blocks), and how many masts. */
    private static double[] sailSpan(State s) {
        double[] span = {Double.MAX_VALUE, -Double.MAX_VALUE, 0.1, 1.0};
        for (int i : s.sailsShown) {
            com.hexhaki.piece.fleet.ShipType.Sail sail = s.sailList.get(i);
            span[0] = Math.min(span[0], sail.box()[1]);
            span[1] = Math.max(span[1], sail.box()[3]);
            span[2] = Math.max(span[2], sail.box()[2] - sail.box()[0]);
            span[3] = Math.max(span[3], sail.mast() + 1.0);
        }
        return span;
    }

    /** Sail {@code k} of those shown in {@link #sailChart}, seen from ahead: her masts side by side, the bow's on the left. */
    static int[] sailInChart(int[] chart, State s, int k) {
        double[] span = sailSpan(s);
        double low = span[0];
        double each = (chart[2] - chart[0] - 8.0) / span[3];
        double scale = Math.min((chart[3] - chart[1] - 14.0) / Math.max(0.1, span[1] - low), Math.min(CHART_SAIL, each - 4.0) / span[2]);
        com.hexhaki.piece.fleet.ShipType.Sail sail = s.sailList.get(s.sailsShown.get(k));
        double middle = chart[0] + 4.0 + each * (sail.mast() + 0.5);
        double half = (sail.box()[2] - sail.box()[0]) / 2.0 * scale;
        double foot = chart[3] - 7.0;
        return new int[] {(int) Math.round(middle - half), (int) Math.round(foot - (sail.box()[3] - low) * scale), (int) Math.round(middle + half),
            (int) Math.round(foot - (sail.box()[1] - low) * scale)};
    }

    static String atSails(CreationView.Layout l, State s, double x, double y) {
        if (s.sailsShown.isEmpty()) {
            return null;
        }
        int[] box = styleBox(l);
        for (int r = 0; r < sailRows(l) && s.sailScroll + r < sailCount(s); r++) {
            if (CreationView.inside(new int[] {box[0], box[1] + r * GROUP_ROW, box[0] + listWidth(l), box[1] + (r + 1) * GROUP_ROW - 1}, x, y)) {
                return "sail:" + (s.sailScroll + r);
            }
        }
        int[] chart = sailChart(l, s);
        for (int k = 0; chart != null && k < s.sailsShown.size(); k++) {
            if (CreationView.inside(sailInChart(chart, s, k), x, y)) {
                return "sail:" + (k + 1);
            }
        }
        return CreationView.inside(bannerButton(l), x, y) ? "banner" : atPicker(l, x, y);
    }

    /** The sails the row chosen stands for (their places in her list): one, or all her rig carries. */
    static List<Integer> sailsChosen(State s) {
        return s.sailAt <= 0 || s.sailAt > s.sailsShown.size() ? s.sailsShown : List.of(s.sailsShown.get(s.sailAt - 1));
    }

    /** A sail's colour as it is tried now. */
    static int sailColour(State s, int i) {
        int rgb = com.hexhaki.piece.fleet.SailPaint.colour(s.sailPaint[i]);
        return rgb < 0 ? s.sailBase[i] : rgb;
    }

    /** Whether the banner shows on one of the sails chosen, and whether one of them can carry it. */
    static boolean bannerShown(State s) {
        for (int i : sailsChosen(s)) {
            if (s.sailCarries[i] && !com.hexhaki.piece.fleet.SailPaint.bare(s.sailPaint[i])) {
                return true;
            }
        }
        return false;
    }

    static boolean bannerCarried(State s) {
        for (int i : sailsChosen(s)) {
            if (s.sailCarries[i]) {
                return true;
            }
        }
        return false;
    }

    /** The flag canvas: its cells' side (pixels) and its box. */
    static int flagCell(CreationView.Layout l) {
        int[] box = styleBox(l);
        return Math.max(3, Math.min((box[2] - box[0]) / com.hexhaki.piece.fleet.ShipLook.FLAG_W,
            (box[3] - box[1] - 36) / com.hexhaki.piece.fleet.ShipLook.FLAG_H));
    }

    static int[] canvas(CreationView.Layout l) {
        int[] box = styleBox(l);
        int c = flagCell(l);
        int w = c * com.hexhaki.piece.fleet.ShipLook.FLAG_W;
        int x = (box[0] + box[2]) / 2 - w / 2;
        return new int[] {x, box[1], x + w, box[1] + c * com.hexhaki.piece.fleet.ShipLook.FLAG_H};
    }

    static int[] swatch(CreationView.Layout l, int i) {
        int[] box = styleBox(l);
        int[] cv = canvas(l);
        int n = com.hexhaki.piece.fleet.ShipLook.PALETTE.length + 1;
        int step = Math.min(14, (box[2] - box[0]) / n);
        int x = (box[0] + box[2]) / 2 - step * n / 2 + i * step;
        return new int[] {x, cv[3] + 4, x + step - 2, cv[3] + 4 + step - 2};
    }

    static int[] toolButton(CreationView.Layout l, int i) {
        int[] box = styleBox(l);
        int[] sw = swatch(l, 0);
        int gap = 3;
        int w = (box[2] - box[0] - gap * (TOOLS.length - 1)) / TOOLS.length;
        int x = box[0] + i * (w + gap);
        return new int[] {x, sw[3] + 4, x + w, sw[3] + 18};
    }

    /** Whether {@code what} (a press or a key of the Flag tab's) would change a banner that is not one's to choose. */
    static boolean lockedPress(State s, String what) {
        return s.bannerLocked != null && (what.startsWith("cell:") || what.startsWith("pal:") || what.startsWith("tool:"));
    }

    static String atFlag(CreationView.Layout l, State s, double x, double y) {
        if (s.bannerLocked != null) {
            return null;
        }
        int[] cv = canvas(l);
        if (CreationView.inside(cv, x, y)) {
            int c = flagCell(l);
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
        s.hsv = com.hexhaki.piece.fleet.ShipLook.toHsv(shownColour(s));
        s.hexEdit = false;
    }

    /** The picker set to the colour of what is chosen: a sail while the Sails part is open, else a part of her. */
    static void pickColour(State s) {
        if (s.style == SAILS ? !s.sailsShown.isEmpty() : s.group < s.paint.length) {
            s.hsv = com.hexhaki.piece.fleet.ShipLook.toHsv(shownColour(s));
        }
        s.hexEdit = false;
    }

    /** The colour of what is chosen, as it is tried now. */
    static int shownColour(State s) {
        if (s.style == SAILS) {
            return sailColour(s, sailsChosen(s).get(0));
        }
        return s.paint[s.group] == com.hexhaki.piece.fleet.ShipLook.ORIGINAL ? s.groupBase[s.group] : s.paint[s.group];
    }

    static void colour(State s, int rgb) {
        if (s.style == SAILS) {
            for (int i : sailsChosen(s)) {
                s.sailPaint[i] = com.hexhaki.piece.fleet.SailPaint.coloured(s.sailPaint[i], rgb & 0xFFFFFF);
            }
            return;
        }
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
        int c = flagCell(l);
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
        if (what != null && lockedPress(s, what)) {
            return true;
        }
        if (what == null) {
            s.hexEdit = false;
            return false;
        }
        if (!what.equals("hex")) {
            s.hexEdit = false;
        }
        if (what.startsWith("tab:") || what.startsWith("style:")) {
            s.nameText = null;
        }
        if (what.startsWith("group:")) {
            pickGroup(s, Integer.parseInt(what.substring(6)));
            return true;
        }
        if (what.startsWith("sail:")) {
            s.sailAt = Math.max(0, Math.min(s.sailsShown.size(), Integer.parseInt(what.substring(5))));
            pickColour(s);
            return true;
        }
        if (what.equals("banner")) {
            boolean off = bannerShown(s);
            for (int i : sailsChosen(s)) {
                if (s.sailCarries[i]) {
                    s.sailPaint[i] = com.hexhaki.piece.fleet.SailPaint.bare(s.sailPaint[i], off);
                }
            }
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
        if (what.equals("original") && s.style == SAILS) {
            for (int i : sailsChosen(s)) {
                s.sailPaint[i] = com.hexhaki.piece.fleet.SailPaint.coloured(s.sailPaint[i], -1);
            }
            pickColour(s);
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
            s.sailPaint = s.appliedSails.clone();
            pickColour(s);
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
        } else if ("cell".equals(s.dragging) && s.tab == STYLE && s.style == FLAG) {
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
        if (ctrl && s.tab == STYLE && s.style == FLAG && (key == 90 || key == 89)) {
            click(CreationView.Layout.of(1, 1), s, key == 90 ? "tool:undo" : "tool:redo", 0, 0);
            return "";
        }
        return null;
    }

    /** Each flag cell's cloth colour as built (the mean of its 3 x 3 pixels of the ensign), ARGB. */
    static int[] clothColours(int[] atlas, int w, int h) {
        // The canvas's cloth is the ensign's own plain cloth, folds and all, no emblem: what the drawn flag shows on her (fleet/ShipLook)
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

    // ---------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, CreationView.Layout full, State s, String hover, double time) {
        s.time = time;
        CreationView.Layout l = frame(full, s);
        if (!docked(s)) {
            DeckUi.scrim(c, 0, 0, full.width(), full.height());
        }
        // (the Style tab: the world beside the menu left as it is, her ship wearing what is tried)
        DeckUi.panel(c, l.x0(), l.y0(), l.x1(), l.y1());
        header(c, l, s, hover);
        for (int i = 0; i < TABS.length; i++) {
            DeckUi.tab(c, tab(c::width, l, i), TABS[i], s.tab == i, ("tab:" + i).equals(hover));
        }
        DeckUi.rule(c, l.x0() + 1, l.y0() + HEAD + TABS_H + 1, l.x1() - 1);
        if (s.tab != WORKSHOP && !s.jobs.isEmpty()) {
            queueChip(c, l, s, "queue".equals(hover));
        }
        switch (s.tab) {
            case SHIP -> ship(c, l, s, hover);
            case FITTINGS -> fittings(c, l, s, hover);
            case WORKSHOP -> workshop(c, l, s, hover);
            case SHIPS -> shapes(c, l, s, hover);
            default -> style(c, l, s, hover);
        }
        DeckUi.closeButton(c, close(l), "close".equals(hover));
        foot(c, l, s, hover);
        s.word.draw(c, l.x0(), l.x1(), l.y1(), s.clock);
    }

    /** The header: her name large, what she is under it, her hull's bar on the right. */
    static void header(UiCanvas c, CreationView.Layout l, State s, String hover) {
        DeckUi.header(c, l.x0(), l.y0(), l.x1(), l.y0() + HEAD);
        int hullW = Math.min(84, (l.x1() - l.x0()) / 4);
        int hx1 = l.x1() - 24;
        int hx0 = hx1 - hullW;
        int nameRoom = hx0 - l.x0() - 22;
        c.bigText(c.fit(s.name, (int) (nameRoom / 1.5F)), l.x0() + 10, l.y0() + 6, DeckUi.TEXT, true, 1.5F);
        String sub = (s.shipName.isEmpty() ? "" : s.hull + "  \u00b7  ") + tierName(s.tier) + "  \u00b7  "
            + ("marine".equals(s.side) ? "Marine" : "Pirate");
        c.text(c.fit(sub, nameRoom), l.x0() + 10, l.y0() + 20, DeckUi.DIM, false);
        int pct = Math.round(Math.max(0.0F, Math.min(1.0F, s.health)) * 100.0F);
        c.text("HULL", hx0, l.y0() + 8, DeckUi.BRASS_DARK, false);
        String p = s.sinking ? "sinking" : pct + "%";
        c.text(p, hx1 - c.width(p), l.y0() + 8, s.sinking || pct < 35 ? DeckUi.RED : DeckUi.TEXT, false);
        DeckUi.healthBar(c, hx0, l.y0() + 18, hx1, l.y0() + 23, s.health);
    }

    /** The tabs' line's right end: the piece worked on, its bar and its time (pressed: the Workshop). */
    static void queueChip(UiCanvas c, CreationView.Layout l, State s, boolean hover) {
        com.hexhaki.piece.fleet.Workshop.Job job = s.jobs.get(0);
        int[] b = queueChip(l);
        if (b == null) {
            return;
        }
        if (hover) {
            c.fill(b[0] - 2, b[1] - 1, b[2] + 1, b[3] + 1, DeckUi.CARD_HOVER);
        }
        c.item(com.hexhaki.piece.fleet.Workshop.item(job.kind(), job.id()), b[0], b[1] - 1, 12);
        String clock = com.hexhaki.piece.fleet.Workshop.clock(job.left()) + (s.jobs.size() > 1 ? " +" + (s.jobs.size() - 1) : "");
        int cw = c.width(clock);
        c.text(clock, b[2] - cw, b[1] + 2, hover ? DeckUi.BRASS_LIGHT : DeckUi.DIM, false);
        if (b[2] - cw - 4 - (b[0] + 15) >= 12) {
            DeckUi.brassBar(c, b[0] + 15, b[1] + 4, b[2] - cw - 4, b[1] + 8, job.progress());
        }
    }

    /** The foot: Apply and Revert while a look is being tried; else a word on what the tab (or the thing under the mouse) does. */
    static void foot(UiCanvas c, CreationView.Layout l, State s, String hover) {
        if (s.tab == STYLE && s.changed) {
            DeckUi.button(c, applyButton(l), "Apply", true, true, "apply".equals(hover));
            DeckUi.button(c, revertButton(l), "Revert", false, true, "revert".equals(hover));
            c.text(c.fit("Tried on her: Apply keeps it", revertButton(l)[0] - l.x0() - 18), l.x0() + 10, l.y1() - 15, DeckUi.DIM, false);
            return;
        }
        String foot = switch (s.tab) {
            case SHIP -> s.creative ? "Creative: nothing costs anything" : "";
            case FITTINGS -> "A gun's kit in hand sets it anywhere on her open deck";
            case WORKSHOP -> workshopFoot(s, hover);
            case SHIPS -> "";
            default -> switch (s.style) {
                case FLAG -> s.bannerLocked != null ? s.bannerLocked : "";
                default -> "";
            };
        };
        if (hover != null && hover.startsWith("cancel:")) {
            foot = "Take it out of the workshop: its materials come back to you";
        }
        boolean why = s.tab == STYLE && s.style == FLAG && s.bannerLocked != null;
        c.text(c.fit(foot, l.x1() - l.x0() - 20), l.x0() + 10, l.y1() - 15, why ? DeckUi.BRASS : DeckUi.FAINT, false);
    }

    static String workshopFoot(State s, String hover) {
        if (!room(s)) {
            return "The workshop is full: a piece is handed over as each is done";
        }
        String p = picked(s);
        if (p != null && p.startsWith("f:")) {
            return "Made pieces go into your pack: hold one and right-click her floor to set it";
        }
        return "Carvings go into your pack: fit one from the Style tab's Figurehead part";
    }

    // ---------------------------------------------------------------------------------------------------------- the Ship tab

    static void ship(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = content(l, s);
        int[] col = leftColumn(box);
        // her name (typed here: Enter saves it, Escape leaves it)
        DeckUi.label(c, "Her name", col[0], col[1], col[2]);
        int[] rb = renameButton(l, s);
        int[] field = {col[0], rb[1], rb[0] - 4, rb[3]};
        if (s.nameText != null) {
            DeckUi.well(c, field);
            DeckUi.border(c, field[0], field[1], field[2], field[3], DeckUi.BRASS);
            c.text(c.fit(s.nameText, field[2] - field[0] - 12) + ((int) (s.time * 2) % 2 == 0 ? "_" : ""), field[0] + 4, field[1] + 4,
                DeckUi.TEXT, false);
            DeckUi.button(c, rb, "Save", true, true, "name-save".equals(hover));
        } else {
            String said = s.shipName.isEmpty() ? "Unnamed " + s.hull : s.shipName;
            c.text(c.fit(said, field[2] - field[0] - 4), field[0], field[1] + 4, s.shipName.isEmpty() ? DeckUi.DIM : DeckUi.TEXT, false);
            DeckUi.button(c, rb, "Rename", false, true, "rename".equals(hover));
        }
        // her hull, and mending it whole at once for its planks
        int hy = col[1] + 33;
        DeckUi.label(c, "Hull", col[0], hy, col[2]);
        int pct = Math.round(Math.max(0.0F, Math.min(1.0F, s.health)) * 100.0F);
        DeckUi.healthBar(c, col[0], hy + 12, col[2], hy + 19, s.health);
        int[] mb = mendButton(l, s);
        if (s.mendCost.isEmpty()) {
            c.text("Whole: " + pct + "%", col[0], mb[1] + 3, DeckUi.GREEN, false);
        } else if (s.sinking) {
            c.text(c.fit(pct + "%: she is past mending", mb[0] - col[0] - 6), col[0], mb[1] + 3, DeckUi.RED, false);
            DeckUi.button(c, mb, "Mend", true, false, false);
        } else {
            String said = pct + "%  mend: ";
            c.text(said, col[0], mb[1] + 3, pct < 35 ? DeckUi.RED : DeckUi.TEXT, false);
            inline(c, s.mendCost, col[0] + c.width(said), mb[1] + 3, mb[0] - 6);
            DeckUi.button(c, mb, "Mend", true, affordable(s, s.mendCost), "mend".equals(hover));
        }
        // her rig
        int ry = rigRow(l, s, 0)[1] - 13;
        DeckUi.label(c, "Rig", col[0], ry, col[2]);
        for (int i = 0; i < s.rigs.size(); i++) {
            Rig rig = s.rigs.get(i);
            int[] row = rigRow(l, s, i);
            if (row[3] > col[3]) {
                break;
            }
            boolean over = ("rig:" + i).equals(hover);
            DeckUi.card(c, row, rig.current(), over);
            int[] b = rigButton(row);
            c.text(c.fit(rig.name(), b[0] - row[0] - 10), row[0] + 6, row[1] + 3, rig.current() ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
            if (rig.current()) {
                c.text("Carried now", row[0] + 6, row[1] + 12, DeckUi.DIM, false);
            } else {
                if (rig.cost().isEmpty()) {
                    c.text("Free", row[0] + 6, row[1] + 12, DeckUi.DIM, false);
                } else {
                    inline(c, rig.cost(), row[0] + 6, row[1] + 12, b[0] - 4);
                }
                DeckUi.button(c, b, "Set", false, affordable(s, rig.cost()), over);
            }
        }
        // what she is
        int by = rigRow(l, s, Math.max(1, s.rigs.size()))[1] + 2;
        if (s.facts != null && by + 50 <= col[3]) {
            DeckUi.label(c, "Her build", col[0], by, col[2]);
            com.hexhaki.piece.fleet.Shipyard.Facts f = s.facts;
            String[][] rows = {{"Hull", f.length() + " \u00d7 " + f.beam() + " blocks"}, {"Seats", String.valueOf(f.seats())},
                {"Gun mounts", String.valueOf(f.mounts())}, {"Rooms", f.floors() + (f.floors() == 1 ? " floor, " : " floors, ") + f.squares() + " squares"},
                {"Sails", f.sails()}, {"Handling", f.handling()}};
            int yy = by + 12;
            for (String[] row : rows) {
                if (row[0].equals("Seats") && f.seats() == 0) {
                    continue;
                }
                if (yy + 9 > col[3]) {
                    break;
                }
                c.text(row[0], col[0], yy, DeckUi.DIM, false);
                c.text(c.fit(row[1], col[2] - col[0] - 64), col[0] + 64, yy, DeckUi.TEXT, false);
                yy += 10;
            }
        }
        int[] right = rightColumn(box);
        // who lives aboard her
        if (s.kin != com.hexhaki.piece.family.HomeShip.NONE) {
            int[] fb = familyButton(l, s);
            boolean elsewhere = s.kin == com.hexhaki.piece.family.HomeShip.ELSEWHERE;
            DeckUi.label(c, "Family", right[0], right[3] - FAMILY_H + 6, right[2]);
            c.text(c.fit(elsewhere ? "Aboard another ship" : "They live aboard her", (elsewhere ? fb[0] - 6 : right[2]) - right[0]), right[0], fb[1] + 3,
                elsewhere ? DeckUi.DIM : DeckUi.TEXT, false);
            if (elsewhere) {
                DeckUi.button(c, fb, "Move in", true, true, "family".equals(hover));
            }
        }
        // trading her up
        DeckUi.label(c, "Trade up", right[0], right[1], right[2]);
        int[] card = tradeCard(l, s);
        DeckUi.card(c, card, false, false);
        int x = card[0] + 7;
        int w = card[2] - card[0] - 14;
        if (s.next == null) {
            c.text("She is the biggest hull", x, card[1] + 8, DeckUi.TEXT, false);
            c.text("of her line.", x, card[1] + 18, DeckUi.TEXT, false);
            c.wrap("Fit her out, furnish her and make her look her own from the other tabs.", x, card[1] + 34, w, DeckUi.DIM, 10, 4);
            return;
        }
        c.text("Next in her line", x, card[1] + 6, DeckUi.DIM, false);
        c.bigText(c.fit(s.next, (int) (w / 1.25F)), x, card[1] + 17, DeckUi.BRASS_LIGHT, false, 1.25F);
        int[] ub = upgradeButton(l, s);
        int y = card[1] + 32;
        if (s.nextBlocked != null) {
            y = c.wrap(s.nextBlocked, x, y, w, DeckUi.RED, 10, 2) + 2;
        }
        y = materials(c, s.nextCost, x, y, card[2] - 7, ub[1] - 14);
        if (s.facts != null && s.nextFacts != null && y + 48 <= ub[1] - 4) {
            // what trading up gains: her numbers and the new hull's
            y += 4;
            DeckUi.rule(c, x, y, card[2] - 7);
            y += 5;
            com.hexhaki.piece.fleet.Shipyard.Facts a = s.facts;
            com.hexhaki.piece.fleet.Shipyard.Facts b = s.nextFacts;
            int[][] nums = {{a.length(), b.length()}, {s.strength, s.nextStrength}, {a.seats(), b.seats()}, {a.mounts(), b.mounts()},
                {a.squares(), b.squares()}};
            String[] names = {"Length", "Hull strength", "Seats", "Gun mounts", "Squares"};
            for (int k = 0; k < nums.length && y + 9 <= ub[1] - 4; k++) {
                if (nums[k][0] == nums[k][1]) {
                    continue;
                }
                c.text(names[k], x, y, DeckUi.DIM, false);
                String to = String.valueOf(nums[k][1]);
                String from = nums[k][0] + "  \u2192  ";
                int tw = c.width(to);
                c.text(to, card[2] - 7 - tw, y, nums[k][1] > nums[k][0] ? DeckUi.GREEN : DeckUi.TEXT, false);
                c.text(from, card[2] - 7 - tw - c.width(from), y, DeckUi.DIM, false);
                y += 10;
            }
        }
        if (y + 22 <= ub[1] - 4) {
            c.wrap(s.nextSame ? "Her own decks on a stronger hull: everyone and everything aboard stays in its place. Her old hull comes back."
                : "Everything aboard goes with her. Her old hull and any fitting with no place on the new one come back.", x, y + 3, w,
                DeckUi.FAINT, 10, Math.max(1, (ub[1] - 4 - y - 3) / 10));
        }
        DeckUi.button(c, ub, "Trade up", true, s.nextBlocked == null && affordable(s, s.nextCost), "upgrade".equals(hover));
    }

    /** A cost on one line, each part red when one has too little of it, cut short with "..." where it does not fit. */
    static void inline(UiCanvas c, List<Cost> cost, int x, int y, int maxX) {
        int at = x;
        for (int i = 0; i < cost.size(); i++) {
            Cost part = cost.get(i);
            String text = part.text() + (i + 1 < cost.size() ? "," : "");
            int w = c.width(text);
            int colour = part.enough() ? DeckUi.DIM : DeckUi.RED;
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

    /**
     * What a piece takes, a line a material: its icon, its name, and how much one has of what it takes on the right (green when one
     * has enough, red when not), from {@code y} down to {@code maxY}. Returns the y under the last line.
     */
    static int materials(UiCanvas c, List<Cost> cost, int x, int y, int x1, int maxY) {
        for (int i = 0; i < cost.size(); i++) {
            Cost part = cost.get(i);
            if (y + 10 > maxY) {
                if (i < cost.size()) {
                    c.text("and " + (cost.size() - i) + " more", x, y - 1, DeckUi.FAINT, false);
                }
                return y + 10;
            }
            String count = part.material().isEmpty() ? "" : Math.min(999, part.have()) + "/" + part.need();
            int cw = c.width(count);
            if (!part.material().isEmpty()) {
                c.item(DeckUi.materialIcon(part.material()), x, y, 9);
            }
            String name = part.material().isEmpty() ? part.text() : capital(part.text().substring(part.text().indexOf(' ') + 1));
            int nx = x + (part.material().isEmpty() ? 0 : 12);
            c.text(c.fit(name, x1 - nx - cw - 4), nx, y + 1, DeckUi.TEXT, false);
            c.text(count, x1 - cw, y + 1, part.enough() ? DeckUi.GREEN : DeckUi.RED, false);
            y += 11;
        }
        return y;
    }

    static String capital(String text) {
        return text.isEmpty() ? text : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    // ---------------------------------------------------------------------------------------------------------- the Fittings tab

    static void fittings(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] area = slotArea(l, s);
        int[] d = detail(l, s);
        queue(c, l, s, hover);
        if (s.slots.isEmpty()) {
            c.centered("She has no slots to fit.", (area[0] + area[2]) / 2, area[1] + 24, DeckUi.DIM, false);
            c.centered("Furnish her from the Workshop.", (area[0] + area[2]) / 2, area[1] + 36, DeckUi.FAINT, false);
            DeckUi.card(c, d, false, false);
            return;
        }
        s.slot = Math.max(0, Math.min(s.slots.size() - 1, s.slot));
        int cols = slotColumns(area);
        int max = maxScroll(l, s);
        s.scroll = Math.max(0, Math.min(max, s.scroll));
        for (int k = 0; k < cols * slotRows(area); k++) {
            int i = s.scroll * cols + k;
            if (i >= s.slots.size()) {
                break;
            }
            Slot slot = s.slots.get(i);
            int[] t = slotTile(area, k);
            boolean over = ("slot:" + i).equals(hover);
            DeckUi.card(c, t, i == s.slot, over);
            c.item(kitIcon(slot.kind()), (t[0] + t[2]) / 2 - 10, t[1] + 5, 20);
            c.centered(c.fit(place(c, slot.place(), t[2] - t[0] - 4), t[2] - t[0] - 4), (t[0] + t[2]) / 2, t[1] + 28,
                i == s.slot ? DeckUi.TEXT : DeckUi.DIM, false);
            c.centered(slot.fitted() ? "fitted" : "empty", (t[0] + t[2]) / 2, t[1] + 37, slot.fitted() ? DeckUi.GREEN : DeckUi.FAINT, false);
        }
        if (max > 0) {
            DeckUi.scrollbar(c, area[2] - 4, area[1], area[3], slotRows(area), (s.slots.size() + cols - 1) / cols, s.scroll, max);
        }
        // the slot chosen, large
        Slot slot = s.slots.get(s.slot);
        DeckUi.card(c, d, false, false);
        int[] disp = display(d, 22 + 24 + (slot.fitted() ? 30 : Math.min(4, slot.cost().size()) * 11 + 12));
        DeckUi.display(c, disp, kitIcon(slot.kind()));
        int x = d[0] + 7;
        int y = disp[3] + 5;
        c.text(c.fit(slot.kind(), d[2] - x - 6), x, y, DeckUi.TEXT, false);
        c.text(c.fit(slot.place(), d[2] - x - 6), x, y + 10, DeckUi.DIM, false);
        int[] b = detailButton(d);
        String key = (slot.fitted() ? "remove:" : "fit:") + s.slot;
        if (slot.fitted()) {
            c.text("Fitted", x, y + 24, DeckUi.GREEN, false);
            c.wrap("Taken off, its kit comes back to you.", x, y + 36, d[2] - x - 6, DeckUi.FAINT, 10, Math.max(1, (b[1] - y - 40) / 10));
            DeckUi.button(c, b, "Remove", false, true, key.equals(hover));
        } else {
            int my = materials(c, slot.cost(), x, y + 24, d[2] - 7, b[1] - 2);
            int ticks = com.hexhaki.piece.fleet.Workshop.ticks(com.hexhaki.piece.fleet.Workshop.KIT, parts(slot.cost()));
            if (my + 10 <= b[1] - 2) {
                c.text("Takes " + com.hexhaki.piece.fleet.Workshop.clock(ticks), x, b[1] - 12, DeckUi.FAINT, false);
            }
            boolean can = affordable(s, slot.cost()) && room(s);
            DeckUi.button(c, b, room(s) ? "Make kit" : "Workshop full", true, can, key.equals(hover));
        }
    }

    /** A slot's place in {@code room} pixels: the full words, or the sailor's short form ("Stbd 1") on a narrow tile. */
    static String place(UiCanvas c, String place, int room) {
        if (c.width(place) <= room) {
            return place;
        }
        return place.replace("Starboard", "Stbd").replace("Forward", "Fwd");
    }

    /** A slot's kit's icon, by the words its kind is shown in ("Deck cannon" -> hexhaki:deck_cannon_kit). */
    static String kitIcon(String kindName) {
        String k = kindName.toLowerCase(java.util.Locale.ROOT);
        return "hexhaki:" + (k.contains("turret") ? "triple_turret_kit" : k.contains("berth") ? "berth_kit" : k.contains("chest")
            ? "cargo_chest_kit" : "deck_cannon_kit");
    }

    /** A cost read back into parts (for the workshop's time). */
    static List<com.hexhaki.piece.fleet.Shipwright.Part> parts(List<Cost> cost) {
        List<com.hexhaki.piece.fleet.Shipwright.Part> out = new ArrayList<>();
        for (Cost part : cost) {
            out.add(new com.hexhaki.piece.fleet.Shipwright.Part(part.material(), part.need()));
        }
        return out;
    }

    // ---------------------------------------------------------------------------------------------------------- the queue

    /** The workshop's queue at the foot of the tab: five places, each piece with its icon, its name and its bar. */
    static void queue(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] strip = queueStrip(l, s);
        DeckUi.rule(c, strip[0], strip[1] - 4, strip[2]);
        c.text("WORKSHOP", strip[0], strip[1] + 5, DeckUi.BRASS_DARK, false);
        String count = s.jobs.size() + " of " + com.hexhaki.piece.fleet.Workshop.MOST;
        c.text(count, strip[0], strip[1] + 16, s.jobs.size() >= com.hexhaki.piece.fleet.Workshop.MOST ? DeckUi.RED : DeckUi.FAINT, false);
        for (int i = 0; i < com.hexhaki.piece.fleet.Workshop.MOST; i++) {
            int[] slot = queueSlot(strip, i);
            if (i >= s.jobs.size()) {
                // an empty place: a faint dashed outline
                for (int x = slot[0]; x < slot[2]; x += 4) {
                    c.fill(x, slot[1], Math.min(slot[2], x + 2), slot[1] + 1, DeckUi.RULE);
                    c.fill(x, slot[3] - 1, Math.min(slot[2], x + 2), slot[3], DeckUi.RULE);
                }
                if (i == s.jobs.size() && s.jobs.isEmpty()) {
                    c.text(c.fit("Nothing in the works", slot[2] - slot[0] - 6), slot[0] + 4, slot[1] + 10, DeckUi.FAINT, false);
                }
                continue;
            }
            com.hexhaki.piece.fleet.Workshop.Job job = s.jobs.get(i);
            boolean over = ("cancel:" + i).equals(hover);
            DeckUi.card(c, slot, i == 0, over);
            boolean narrow = slot[2] - slot[0] < 80;
            c.item(com.hexhaki.piece.fleet.Workshop.item(job.kind(), job.id()), slot[0] + (narrow ? 3 : 4), slot[1] + (narrow ? 7 : 5),
                narrow ? 14 : 18);
            int tx = slot[0] + (narrow ? 20 : 26);
            int room = slot[2] - tx - 4;
            c.text(c.fit(com.hexhaki.piece.fleet.Workshop.shortName(job.kind(), job.id()), room - (over ? 10 : 0)), tx, slot[1] + 4,
                DeckUi.TEXT, false);
            if (i == 0) {
                String clock = com.hexhaki.piece.fleet.Workshop.clock(job.left());
                int cw = c.width(clock);
                DeckUi.brassBar(c, tx, slot[1] + 16, slot[2] - cw - 7, slot[1] + 21, job.progress());
                c.text(clock, slot[2] - cw - 3, slot[1] + 15, DeckUi.BRASS_LIGHT, false);
            } else {
                String clock = com.hexhaki.piece.fleet.Workshop.clock(job.total());
                c.text(c.width("waits  " + clock) <= room ? "waits  " + clock : clock, tx, slot[1] + 15, DeckUi.FAINT, false);
            }
            if (over) {
                int[] x = cancelBox(slot);
                PirateUi.line(c, x[0] + 2, x[1] + 2, x[2] - 2, x[3] - 2, 1.2F, DeckUi.RED);
                PirateUi.line(c, x[0] + 2, x[3] - 2, x[2] - 2, x[1] + 2, 1.2F, DeckUi.RED);
            }
        }
    }

    // ---------------------------------------------------------------------------------------------------------- the Workshop

    static void workshop(UiCanvas c, CreationView.Layout l, State s, String hover) {
        queue(c, l, s, hover);
        // the rail: the shelves under their headings
        int[] r = rail(l, s);
        List<Shelf> shelves = shelves(s);
        shelf(s);
        int rows = railRows(r);
        s.railScroll = Math.max(0, Math.min(railMax(l, s), s.railScroll));
        for (int k = 0; k < rows && s.railScroll + k < shelves.size(); k++) {
            int i = s.railScroll + k;
            Shelf sh = shelves.get(i);
            int y = r[1] + 2 + k * RAIL_ROW;
            if (sh.heading()) {
                // a heading: open (its shelves under it) or closed (pressed, it opens), a caret before it
                boolean openHead = sh.carvings() == s.carvingShelf;
                boolean overHead = ("shelf:" + i).equals(hover);
                if (overHead) {
                    c.fill(r[0], y, r[2], y + RAIL_ROW - 1, DeckUi.CARD_HOVER);
                }
                int colour = openHead ? DeckUi.BRASS : overHead ? DeckUi.TEXT : DeckUi.DIM;
                float cy = y + 6.5F;
                if (openHead) {
                    PirateUi.triangle(c, r[0] + 2, cy - 2, r[0] + 8, cy - 2, r[0] + 5, cy + 2, colour);
                } else {
                    PirateUi.triangle(c, r[0] + 3, cy - 3, r[0] + 3, cy + 3, r[0] + 7, cy, colour);
                }
                c.text(sh.label().toUpperCase(java.util.Locale.ROOT), r[0] + 11, y + 3, colour, false);
                continue;
            }
            boolean open = i == s.shelf;
            boolean over = ("shelf:" + i).equals(hover);
            if (open || over) {
                c.fill(r[0], y, r[2], y + RAIL_ROW - 1, open ? DeckUi.CARD_ON : DeckUi.CARD_HOVER);
            }
            if (open) {
                c.fill(r[0], y, r[0] + 2, y + RAIL_ROW - 1, DeckUi.BRASS);
            }
            c.text(c.fit(sh.label(), r[2] - r[0] - 12), r[0] + 8, y + 2, open ? DeckUi.BRASS_LIGHT : over ? DeckUi.TEXT : DeckUi.DIM, false);
        }
        if (railMax(l, s) > 0) {
            DeckUi.scrollbar(c, r[2] - 3, r[1], r[3], rows, shelves.size(), s.railScroll, railMax(l, s));
        }
        c.fill(r[2] + 3, r[1], r[2] + 4, r[3], DeckUi.RULE);
        // the grid
        int[] g = grid(l, s);
        List<String> on = shelved(s);
        String p = picked(s);
        int cols = gridColumns(g);
        int max = gridMax(l, s);
        s.gridScroll = Math.max(0, Math.min(max, s.gridScroll));
        if (on.isEmpty()) {
            c.centered("Nothing on this shelf.", (g[0] + g[2]) / 2, g[1] + 24, DeckUi.DIM, false);
        }
        for (int k = 0; k < cols * gridRows(g); k++) {
            int i = s.gridScroll * cols + k;
            if (i >= on.size()) {
                break;
            }
            String key = on.get(i);
            int n = Integer.parseInt(key.substring(2));
            int[] t = cell(g, k);
            boolean over = ("pick:" + key).equals(hover);
            if (key.startsWith("f:")) {
                Furnish f = s.furniture.get(n);
                DeckUi.tile(c, t, "hexhaki:" + f.id(), key.equals(p), over, affordable(s, f.cost()) && room(s), f.held() > 0 ? "" + f.held() : null);
            } else {
                Carve f = s.carvings.get(n);
                DeckUi.tile(c, t, com.hexhaki.piece.fleet.Workshop.item(com.hexhaki.piece.fleet.Workshop.CARVING, f.id()), key.equals(p), over,
                    !carveCost(f).isEmpty() && affordable(s, carveCost(f)) && room(s), f.held() > 0 ? "" + f.held() : null);
                if (f.id().equals(s.fitted)) {
                    c.fill(t[0] + 2, t[1] + 2, t[0] + 6, t[1] + 6, DeckUi.BRASS);
                }
            }
        }
        if (max > 0) {
            DeckUi.scrollbar(c, g[2] - 4, g[1], g[3], gridRows(g), (on.size() + cols - 1) / cols, s.gridScroll, max);
        }
        // the piece chosen, large
        int[] d = detail(l, s);
        DeckUi.card(c, d, false, false);
        if (p == null) {
            return;
        }
        int n = Integer.parseInt(p.substring(2));
        boolean furniture = p.startsWith("f:");
        String item;
        String name;
        String kind;
        String where;
        int held;
        List<Cost> cost;
        if (furniture) {
            Furnish f = s.furniture.get(n);
            item = "hexhaki:" + f.id();
            name = f.name();
            kind = capital(f.category());
            where = f.where();
            held = f.held();
            cost = f.cost();
        } else {
            Carve f = s.carvings.get(n);
            item = com.hexhaki.piece.fleet.Workshop.item(com.hexhaki.piece.fleet.Workshop.CARVING, f.id());
            name = f.name() + " Figurehead";
            kind = f.group() + (f.colossal() ? "  \u00b7  colossal" : "");
            where = f.id().equals(s.fitted) ? "On her bow now" : "Fits her bow";
            held = f.held();
            cost = carveCost(f);
        }
        // the words under the display: its name, its kind, where it goes (left out when the panel is short), what it takes, the time
        boolean roomy = d[3] - d[1] - 12 - (22 + 36 + Math.min(4, cost.size()) * 11 + 12) >= 40;
        int[] disp = display(d, 22 + (roomy ? 36 : 26) + Math.min(4, cost.size()) * 11 + 12);
        DeckUi.display(c, disp, item);
        if (held > 0) {
            String note = "In your pack: " + held;
            c.text(c.fit(note, d[2] - d[0] - 10), d[0] + 5, disp[1] + 2, DeckUi.GREEN, false);
        }
        int x = d[0] + 7;
        int w = d[2] - x - 6;
        int[] b = detailButton(d);
        int y = roomy ? c.wrap(name, x, disp[3] + 5, w, DeckUi.TEXT, 10, 2) : disp[3] + 15;
        if (!roomy) {
            c.text(c.fit(name, w), x, disp[3] + 5, DeckUi.TEXT, false);
        }
        c.text(c.fit(kind, w), x, y, DeckUi.BRASS_DARK, false);
        if (roomy) {
            c.text(c.fit(where, w), x, y + 10, DeckUi.DIM, false);
            y += 10;
        }
        y = materials(c, cost, x, y + 14, d[2] - 7, b[1] - (roomy ? 12 : 2));
        int kindOf = furniture ? com.hexhaki.piece.fleet.Workshop.FURNITURE : com.hexhaki.piece.fleet.Workshop.CARVING;
        int ticks = com.hexhaki.piece.fleet.Workshop.ticks(kindOf, parts(cost));
        if (y + 10 <= b[1] - 2 && roomy) {
            c.text("Takes " + com.hexhaki.piece.fleet.Workshop.clock(ticks), x, b[1] - 12, DeckUi.FAINT, false);
        }
        String key = (furniture ? "craft:" : "make:") + n;
        boolean can = !cost.isEmpty() && affordable(s, cost) && room(s);
        String label = !room(s) ? "Workshop full" : cost.isEmpty() ? "Carved up on her bow" : furniture ? "Craft" : "Carve";
        DeckUi.button(c, b, label, true, can, key.equals(hover));
    }

    /** What carving one more of a carving takes (a colossal one with no materials of its own is carved up on her bow instead). */
    static List<Cost> carveCost(Carve f) {
        return f.press() == com.hexhaki.piece.fleet.Figureheads.CARVE ? f.cost() : f.carve();
    }

    // ---------------------------------------------------------------------------------------------------------- the Style tab

    static void style(UiCanvas c, CreationView.Layout l, State s, String hover) {
        for (int i = 0; i < STYLES.length; i++) {
            int[] b = styleTab(c::width, l, i);
            boolean open = s.style == i;
            boolean over = ("style:" + i).equals(hover);
            if (open) {
                c.fill(b[0], b[1], b[2], b[3], DeckUi.CARD_ON);
                DeckUi.border(c, b[0], b[1], b[2], b[3], DeckUi.BRASS_DARK);
            } else if (over) {
                c.fill(b[0], b[1], b[2], b[3], DeckUi.CARD_HOVER);
            }
            boolean closed = i == FLAG && s.bannerLocked != null;
            c.centered(STYLES[i], (b[0] + b[2]) / 2, b[1] + 3, closed ? DeckUi.FAINT : open ? DeckUi.BRASS_LIGHT : over ? DeckUi.TEXT : DeckUi.DIM,
                false);
        }
        switch (s.style) {
            case PAINT -> paint(c, l, s, hover);
            case SAILS -> sails(c, l, s, hover);
            case FLAG -> flag(c, l, s, hover);
            case FIGUREHEAD -> figurehead(c, l, s, hover);
            case SHAPE -> shapes(c, l, s, hover);
            default -> look(c, l, s, hover);
        }
    }

    static void look(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = styleBox(l);
        if (s.options.isEmpty()) {
            c.centered("Her hull has no fittings to choose between.", (box[0] + box[2]) / 2, box[1] + 20, DeckUi.DIM, false);
            return;
        }
        int rows = lookRows(l);
        int max = Math.max(0, s.options.size() - rows);
        s.lookScroll = Math.max(0, Math.min(max, s.lookScroll));
        for (int r = 0; r < rows && s.lookScroll + r < s.options.size(); r++) {
            int i = s.lookScroll + r;
            Option o = s.options.get(i);
            int[] row = {box[0], box[1] + r * ROW, box[2] - (max > 0 ? 8 : 0), box[1] + (r + 1) * ROW - 2};
            int[][] boxes = choiceBoxes(row, o.choices().size());
            c.text(c.fit(o.name(), boxes[0][0] - row[0] - 6), row[0], row[1] + 7, DeckUi.TEXT, false);
            for (int m = 0; m < boxes.length; m++) {
                int[] b = boxes[m];
                String key = "option:" + i + ":" + m;
                DeckUi.card(c, b, o.chosen() == m, key.equals(hover));
                c.centered(c.fit(o.choices().get(m), b[2] - b[0] - 4), (b[0] + b[2]) / 2, b[1] + (b[3] - b[1] - 8) / 2 + 1,
                    o.chosen() == m ? DeckUi.BRASS_LIGHT : DeckUi.DIM, false);
            }
            if (r + 1 < rows && i + 1 < s.options.size()) {
                DeckUi.rule(c, row[0], row[3] + 1, row[2]);
            }
        }
        if (max > 0) {
            DeckUi.scrollbar(c, box[2] - 4, box[1], box[3], rows, s.options.size(), s.lookScroll, max);
        }
    }

    /** The Figurehead part: her carvings by group, each tried on her when clicked; the one shown large with its press. */
    static void figurehead(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] gb = headGroup(l);
        String group = s.carvingGroups.isEmpty() ? "All" : s.carvingGroups.get(Math.max(0, Math.min(s.carvingGroups.size() - 1, s.carvingGroup)));
        DeckUi.well(c, gb);
        c.centered(c.fit(group, gb[2] - gb[0] - 34), (gb[0] + gb[2]) / 2, gb[1] + 3, DeckUi.TEXT, false);
        if (s.carvingGroups.size() > 1) {
            for (boolean next : new boolean[] {false, true}) {
                int[] a = headArrow(l, next);
                boolean over = (next ? "kind:next" : "kind:prev").equals(hover);
                float cx = (a[0] + a[2]) / 2.0F;
                float cy = (a[1] + a[3]) / 2.0F;
                int colour = over ? DeckUi.BRASS_LIGHT : DeckUi.DIM;
                if (next) {
                    PirateUi.triangle(c, cx - 2, cy - 3.5F, cx - 2, cy + 3.5F, cx + 2.5F, cy, colour);
                } else {
                    PirateUi.triangle(c, cx + 2, cy - 3.5F, cx + 2, cy + 3.5F, cx - 2.5F, cy, colour);
                }
            }
        }
        int[] g = headGrid(l);
        List<Integer> shown = shownCarvings(s);
        int cols = gridColumns(g);
        int max = headMax(l, s);
        s.carvingScroll = Math.max(0, Math.min(max, s.carvingScroll));
        int head = headShown(s);
        for (int k = 0; k < cols * gridRows(g); k++) {
            int i = s.carvingScroll * cols + k;
            if (i >= shown.size()) {
                break;
            }
            Carve f = s.carvings.get(shown.get(i));
            int[] t = cell(g, k);
            DeckUi.tile(c, t, com.hexhaki.piece.fleet.Workshop.item(com.hexhaki.piece.fleet.Workshop.CARVING, f.id()), shown.get(i) == head,
                ("head:" + shown.get(i)).equals(hover), f.held() > 0 && !f.id().equals(s.fitted), f.held() > 0 ? "" + f.held() : null);
            if (f.id().equals(s.fitted)) {
                c.fill(t[0] + 2, t[1] + 2, t[0] + 6, t[1] + 6, DeckUi.BRASS);
            }
        }
        if (max > 0) {
            DeckUi.scrollbar(c, g[2] - 4, g[1], g[3], gridRows(g), (shown.size() + cols - 1) / cols, s.carvingScroll, max);
        }
        int[] d = headDetail(l);
        DeckUi.card(c, d, false, false);
        if (head < 0) {
            return;
        }
        Carve f = s.carvings.get(head);
        int side = Math.max(30, Math.min(Math.min(96, (d[2] - d[0]) * 2 / 5), d[3] - d[1] - 10));
        int[] disp = {d[0] + 5, d[1] + 5, d[0] + 5 + side, d[1] + 5 + side};
        DeckUi.display(c, disp, com.hexhaki.piece.fleet.Workshop.item(com.hexhaki.piece.fleet.Workshop.CARVING, f.id()));
        int x = disp[2] + 7;
        int w = d[2] - x - 6;
        int y = c.wrap(f.name() + " Figurehead", x, d[1] + 6, w, DeckUi.TEXT, 10, 2);
        boolean fitted = f.id().equals(s.fitted);
        String status = fitted ? "On her bow" : f.id().equals(s.trial) ? "Trying it on her" : f.held() > 0 ? "In your pack: " + f.held()
            : "Not carved yet";
        c.text(c.fit(status, w), x, y, fitted ? DeckUi.BRASS_LIGHT : f.held() > 0 ? DeckUi.GREEN : DeckUi.DIM, false);
        int[] b = headButton(d);
        int press = f.press();
        if (press == com.hexhaki.piece.fleet.Figureheads.CARVE || press == com.hexhaki.piece.fleet.Figureheads.UPGRADE) {
            inline(c, f.cost(), x, y + 11, d[2] - 6);
        } else {
            c.wrap(press == com.hexhaki.piece.fleet.Figureheads.FIT ? "Fits her free; hers comes back to you"
                : "Taken off, it goes back into your pack", x, y + 11, w, DeckUi.FAINT, 10, 3);
        }
        String label = press == com.hexhaki.piece.fleet.Figureheads.CARVE ? (room(s) ? "Carve" : "Workshop full")
            : com.hexhaki.piece.fleet.Figureheads.label(press);
        boolean can = press == com.hexhaki.piece.fleet.Figureheads.CARVE ? room(s) && !f.cost().isEmpty() && affordable(s, f.cost())
            : affordable(s, f.cost());
        DeckUi.button(c, b, label, press != com.hexhaki.piece.fleet.Figureheads.TAKE_OFF, can, ("press:" + head).equals(hover));
    }

    /**
     * 5.5.4: the shapes of her hull, 1.8.9: or the other ships of her size, each a card: its name (worn now, or tried on her), how that
     * shape sails against her standard hull (a ship: her picture, her size, strength and guns), what it takes, and Refit (Convert). Her
     * ship shows beside the docked menu as the one tried on her.
     */
    static void shapes(UiCanvas c, CreationView.Layout l, State s, String hover) {
        boolean ships = s.tab == SHIPS;
        List<Shape> cards = cards(s);
        int[] box = cardBox(l, s);
        int x = box[0];
        if (cards.isEmpty()) {
            c.text(c.fit(ships ? "There is no other ship of her size." : "Her hull comes in one shape.", box[2] - x - 4), x, box[1] + 2, DeckUi.DIM,
                false);
            return;
        }
        c.text(c.fit(ships ? "Ships of her size she can be made into." : "Worked on where she lies still. She keeps", box[2] - x), x, box[1],
            DeckUi.DIM, false);
        c.text(c.fit(ships ? "She keeps her name, crew, chests and flag." : "her name, crew, health, chests and flag.", box[2] - x), x, box[1] + 10,
            DeckUi.DIM, false);
        int rows = shapeRows(l, s);
        boolean scrolls = cards.size() > rows;
        int from = cardScroll(l, s);
        String word = ships ? "ship:" : "shape:";
        String press = ships ? "convert:" : "reshape:";
        for (int r = 0; r < rows && from + r < cards.size(); r++) {
            int i = from + r;
            Shape sh = cards.get(i);
            int[] row = shapeRow(l, s, r, scrolls);
            boolean tried = (ships ? s.shipTrial : s.shapeTrial) == i;
            boolean over = (word + i).equals(hover) || (press + i).equals(hover);
            DeckUi.card(c, row, tried || sh.worn(), over);
            int[] b = shapeButton(row);
            int end = (sh.worn() ? row[2] : b[0]) - 6;
            int left = row[0] + 6;
            if (sh.design()) {
                c.item(com.hexhaki.piece.fleet.ShipParts.item(sh.id()), row[0] + 3, row[1] + 4, 24);
                left += 26;
            }
            int width = end - left - 2;
            c.text(c.fit(sh.name() + (sh.worn() ? "  \u00b7  her hull now" : tried ? "  \u00b7  trying on" : ""), width), left, row[1] + 4,
                sh.worn() ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
            c.text(c.fit(sh.traits(), width), left, row[1] + 14, DeckUi.DIM, false);
            if (!sh.worn()) {
                inline(c, sh.cost(), left, row[1] + 23, row[2] - 4);
                DeckUi.button(c, b, sh.design() ? "Convert" : "Refit", true, affordable(s, sh.cost()), (press + i).equals(hover));
            }
        }
        if (scrolls) {
            DeckUi.scrollbar(c, box[2] - 4, box[1] + 24, box[3], rows, cards.size(), from, Math.max(1, cards.size() - rows));
        }
    }


    /** A colour as an opaque ARGB. */
    static int opaque(int rgb) {
        return 0xFF000000 | rgb & 0xFFFFFF;
    }

    static void paint(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = styleBox(l);
        if (s.groupNames.isEmpty()) {
            c.centered("Her hull has no parts to paint.", (box[0] + box[2]) / 2, box[1] + 20, DeckUi.DIM, false);
            return;
        }
        int lw = listWidth(l);
        int rows = groupRows(l);
        for (int r = 0; r < rows && s.groupScroll + r < s.groupNames.size(); r++) {
            int i = s.groupScroll + r;
            int[] row = {box[0], box[1] + r * GROUP_ROW, box[0] + lw, box[1] + (r + 1) * GROUP_ROW - 1};
            DeckUi.card(c, row, i == s.group, ("group:" + i).equals(hover));
            int now = s.paint[i] == com.hexhaki.piece.fleet.ShipLook.ORIGINAL ? s.groupBase[i] : s.paint[i];
            c.fill(row[0] + 3, row[1] + 2, row[0] + 12, row[3] - 2, opaque(now));
            DeckUi.border(c, row[0] + 3, row[1] + 2, row[0] + 12, row[3] - 2, 0xFF05080C);
            c.text(c.fit(s.groupNames.get(i), lw - 18), row[0] + 15, row[1] + 3, DeckUi.TEXT, false);
        }
        if (s.groupNames.size() > rows) {
            int x0 = box[0] + lw + 1;
            int h = rows * GROUP_ROW;
            int thumb = Math.max(8, h * rows / s.groupNames.size());
            int y = box[1] + (h - thumb) * s.groupScroll / Math.max(1, s.groupNames.size() - rows);
            c.fill(x0, box[1], x0 + 3, box[1] + h, 0xFF151D28);
            c.fill(x0, y, x0 + 3, y + thumb, 0xFF52637A);
        }
        picker(c, l, s, hover, s.paint[s.group] != com.hexhaki.piece.fleet.ShipLook.ORIGINAL);
    }

    /** Her sails: the list, the same small on their masts, whether the banner shows on the one chosen, and the picker. */
    static void sails(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] box = styleBox(l);
        if (s.sailsShown.isEmpty()) {
            c.centered("She carries no sails to colour.", (box[0] + box[2]) / 2, box[1] + 20, DeckUi.DIM, false);
            return;
        }
        int lw = listWidth(l);
        int rows = sailRows(l);
        boolean painted = false;
        for (int i : sailsChosen(s)) {
            painted |= com.hexhaki.piece.fleet.SailPaint.colour(s.sailPaint[i]) >= 0;
        }
        for (int r = 0; r < rows && s.sailScroll + r < sailCount(s); r++) {
            int at = s.sailScroll + r;
            int[] row = {box[0], box[1] + r * GROUP_ROW, box[0] + lw, box[1] + (r + 1) * GROUP_ROW - 1};
            DeckUi.card(c, row, at == s.sailAt, ("sail:" + at).equals(hover));
            if (at == 0) {
                // (all of them: a stripe of each one's colour)
                int n = s.sailsShown.size();
                for (int y = row[1] + 2; y < row[3] - 2; y++) {
                    int k = (y - row[1] - 2) * n / Math.max(1, row[3] - row[1] - 4);
                    c.fill(row[0] + 3, y, row[0] + 12, y + 1, opaque(sailColour(s, s.sailsShown.get(Math.min(n - 1, k)))));
                }
            } else {
                c.fill(row[0] + 3, row[1] + 2, row[0] + 12, row[3] - 2, opaque(sailColour(s, s.sailsShown.get(at - 1))));
            }
            DeckUi.border(c, row[0] + 3, row[1] + 2, row[0] + 12, row[3] - 2, 0xFF05080C);
            c.text(c.fit(at == 0 ? "All sails" : s.sailList.get(s.sailsShown.get(at - 1)).name(), lw - 18), row[0] + 15, row[1] + 3, DeckUi.TEXT, false);
        }
        if (sailCount(s) > rows) {
            int h = rows * GROUP_ROW;
            int thumb = Math.max(8, h * rows / sailCount(s));
            int y = box[1] + (h - thumb) * s.sailScroll / Math.max(1, sailCount(s) - rows);
            c.fill(box[0] + lw + 1, box[1], box[0] + lw + 4, box[1] + h, 0xFF151D28);
            c.fill(box[0] + lw + 1, y, box[0] + lw + 4, y + thumb, 0xFF52637A);
        }
        int[] chart = sailChart(l, s);
        if (chart != null) {
            c.fill(chart[0], chart[1], chart[2], chart[3], DeckUi.WELL);
            DeckUi.border(c, chart[0], chart[1], chart[2], chart[3], DeckUi.RULE);
            int mast = -1;
            for (int k = 0; k < s.sailsShown.size(); k++) {
                int[] q = sailInChart(chart, s, k);
                int on = s.sailList.get(s.sailsShown.get(k)).mast();
                if (on != mast) {
                    // the mast behind her sails, from the deck to over the highest of them
                    int top = q[1];
                    for (int j = k; j < s.sailsShown.size() && s.sailList.get(s.sailsShown.get(j)).mast() == on; j++) {
                        top = Math.min(top, sailInChart(chart, s, j)[1]);
                    }
                    int x = (q[0] + q[2]) / 2;
                    c.fill(x, Math.max(chart[1] + 2, top - 3), x + 1, chart[3] - 3, 0xFF6B4A2C);
                    mast = on;
                }
            }
            c.fill(chart[0] + 5, chart[3] - 4, chart[2] - 5, chart[3] - 3, 0xFF6B4A2C);
            for (int k = 0; k < s.sailsShown.size(); k++) {
                int[] q = sailInChart(chart, s, k);
                int i = s.sailsShown.get(k);
                c.fill(q[0], q[1], q[2], q[3], opaque(sailColour(s, i)));
                boolean chosen = s.sailAt == 0 || s.sailAt == k + 1;
                boolean over = ("sail:" + (k + 1)).equals(hover);
                DeckUi.border(c, q[0], q[1], q[2], q[3], chosen ? DeckUi.BRASS : over ? DeckUi.TEXT : 0xFF05080C);
                if (s.sailCarries[i] && !com.hexhaki.piece.fleet.SailPaint.bare(s.sailPaint[i]) && q[2] - q[0] >= 12 && q[3] - q[1] >= 8) {
                    // (the banner's mark: light on a dark sail, dark on a light one)
                    int rgb = sailColour(s, i);
                    int ink = (rgb >> 16 & 0xFF) + (rgb >> 8 & 0xFF) + (rgb & 0xFF) > 384 ? 0xB0101418 : 0xB0FFFFFF;
                    int mx = (q[0] + q[2]) / 2;
                    int my = (q[1] + q[3]) / 2;
                    c.fill(mx - 2, my - 2, mx + 2, my + 1, ink);
                    c.fill(mx - 1, my + 1, mx + 1, my + 2, ink);
                }
            }
        }
        boolean carried = bannerCarried(s);
        boolean shown = bannerShown(s);
        DeckUi.button(c, bannerButton(l), !carried ? "No banner on this one" : !shown ? "Banner: hidden"
            : painted && com.hexhaki.piece.fleet.SailPaint.covers(s.flag) ? "Banner covers it: hide" : "Banner: shown", false, carried,
            "banner".equals(hover));
        picker(c, l, s, hover, painted);
    }

    /** The colour picker beside the list ({@link #atPicker}), showing what is chosen; {@code painted}: it has a colour to take off. */
    static void picker(UiCanvas c, CreationView.Layout l, State s, String hover, boolean painted) {
        // saturation across and brightness up the square, hue down the bar
        int[] q = sv(l);
        int side = q[2] - q[0];
        int step = 2;
        for (int y = 0; y < side; y += step) {
            for (int x = 0; x < side; x += step) {
                int rgb = com.hexhaki.piece.fleet.ShipLook.hsv(s.hsv[0], (x + step / 2.0) / side, 1 - (y + step / 2.0) / side);
                c.fill(q[0] + x, q[1] + y, Math.min(q[2], q[0] + x + step), Math.min(q[3], q[1] + y + step), opaque(rgb));
            }
        }
        DeckUi.border(c, q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, 0xFF05080C);
        int mx = q[0] + (int) Math.round(s.hsv[1] * (side - 1));
        int my = q[1] + (int) Math.round((1 - s.hsv[2]) * (side - 1));
        DeckUi.border(c, mx - 2, my - 2, mx + 3, my + 3, s.hsv[2] > 0.5 ? 0xFF000000 : 0xFFFFFFFF);
        int[] hb = hue(l);
        for (int y = hb[1]; y < hb[3]; y++) {
            c.fill(hb[0], y, hb[2], y + 1, opaque(com.hexhaki.piece.fleet.ShipLook.hsv(360.0 * (y - hb[1]) / (hb[3] - hb[1]), 1, 1)));
        }
        DeckUi.border(c, hb[0] - 1, hb[1] - 1, hb[2] + 1, hb[3] + 1, 0xFF05080C);
        int hy = hb[1] + (int) Math.round(s.hsv[0] / 360.0 * (hb[3] - hb[1] - 1));
        c.fill(hb[0] - 2, hy, hb[2] + 2, hy + 1, 0xFF000000);
        for (int i = 0; i < com.hexhaki.piece.fleet.ShipLook.PRESETS.length; i++) {
            int[] p = preset(l, i);
            c.fill(p[0], p[1], p[2], p[3], opaque(com.hexhaki.piece.fleet.ShipLook.PRESETS[i]));
            DeckUi.border(c, p[0], p[1], p[2], p[3], ("preset:" + i).equals(hover) ? DeckUi.BRASS : 0xFF05080C);
        }
        int[] hx = hexBox(l);
        int now = shownColour(s);
        c.fill(hx[0], hx[1], hx[2], hx[3], s.hexEdit ? DeckUi.CARD_ON : DeckUi.WELL);
        DeckUi.border(c, hx[0], hx[1], hx[2], hx[3], s.hexEdit || "hex".equals(hover) ? DeckUi.BRASS : DeckUi.RULE);
        String text = s.hexEdit ? s.hexText + ((int) (s.time * 2) % 2 == 0 ? "_" : "") : com.hexhaki.piece.fleet.ShipLook.hex(now);
        c.text(text, hx[0] + 3, hx[1] + 3, DeckUi.TEXT, false);
        int[] ob = originalButton(l);
        DeckUi.button(c, ob, "Original", false, painted, "original".equals(hover));
    }

    static void flag(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] cv = canvas(l);
        int size = flagCell(l);
        int w = com.hexhaki.piece.fleet.ShipLook.FLAG_W;
        c.fill(cv[0] - 2, cv[1] - 2, cv[2] + 2, cv[3] + 2, 0xFF05080C);
        DeckUi.border(c, cv[0] - 3, cv[1] - 3, cv[2] + 3, cv[3] + 3, DeckUi.BRASS_DARK);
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
                c.fill(mid, y, mid + 1, Math.min(cv[3], y + 2), DeckUi.BRASS);
            }
        }
        if (hover != null && hover.startsWith("cell:")) {
            String[] p = hover.split(":");
            int x = cv[0] + Integer.parseInt(p[1]) * size;
            int y = cv[1] + Integer.parseInt(p[2]) * size;
            int span = s.tool == BIG ? 2 * size : size;
            DeckUi.border(c, x, y, Math.min(cv[2], x + span), Math.min(cv[3], y + span), 0xFFFFFFFF);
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
            DeckUi.border(c, q[0], q[1], q[2], q[3], on ? DeckUi.BRASS : ("pal:" + i).equals(hover) ? DeckUi.TEXT : 0xFF05080C);
            if (on) {
                DeckUi.border(c, q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, DeckUi.BRASS);
            }
            if (s.bannerLocked != null) {
                c.fill(q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, LOCKED);
            }
        }
        for (int i = 0; i < TOOLS.length; i++) {
            int[] b = toolButton(l, i);
            String id = TOOLS[i];
            boolean active = (id.equals("brush") && s.tool == BRUSH) || (id.equals("big") && s.tool == BIG) || (id.equals("fill") && s.tool == FILL)
                || (id.equals("mirror") && s.mirror);
            boolean enabled = s.bannerLocked == null && !(id.equals("undo") && s.undo.isEmpty()) && !(id.equals("redo") && s.redo.isEmpty());
            active &= enabled;
            String label = id.equals("clear") && s.clearArmed >= 0 && s.time <= s.clearArmed ? "Sure?" : TOOL_NAMES[i];
            DeckUi.button(c, b, c.fit(label, b[2] - b[0] - 2), false, enabled, active || ("tool:" + id).equals(hover));
        }
        // 5.1.7: where it flies: on her ensign and the whole of her sails; 7.1.8: a crew's banner, on every ship of the crew
        int[] box = styleBox(l);
        int under = toolButton(l, 0)[3];
        if (under + 14 <= applyButton(l)[1]) {
            c.centered(c.fit(flies(s), box[2] - box[0]), (box[0] + box[2]) / 2, under + 5, DeckUi.DIM, false);
        }
    }

    /** The dark laid over what is closed to change. */
    static final int LOCKED = 0xB00A0F16;

    /** 7.1.8: where the flag shown flies. */
    static String flies(State s) {
        return s.crew.isEmpty() ? "Flies on her ensign and fills her sails" : "Flies on every ship of the " + s.crew;
    }

    static String tierName(int tier) {
        return switch (tier) {
            case 1 -> "Starter";
            case 2 -> "Medium";
            default -> "Flagship";
        };
    }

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
                costs(com.hexhaki.piece.fleet.Figureheads.cost(c, press), have), held, costs(c.materials(), have)));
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

    /** The row pressed shines a moment (the press answered at once; the server's word follows in the action bar). */
    public static void pressed(State s, String what) {
        s.pressed = what;
        s.pressedUntil = s.time + 0.6;
    }
}
