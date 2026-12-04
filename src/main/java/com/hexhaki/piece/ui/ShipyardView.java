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
    public record Rig(String name, boolean current, List<Cost> cost) {
    }

    /** One fitting slot: its name, its choices' names (the standard first), the one chosen. */
    public record Option(String name, List<String> choices, int chosen) {
    }

    public static final String[] TABS = {"Fittings", "Hull", "Look"};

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
        public boolean creative;
        public int tab;
        public int scroll;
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
        bare = bare.bare;
        com.hexhaki.piece.fleet.ShipType hull = bare;
        s.name = bare.name;
        s.hull = bare.name;
        s.side = bare.side;
        s.tier = bare.tier;
        s.health = health;
        s.creative = creative;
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
        s.nextCost = next == null ? List.of() : costs(com.hexhaki.piece.fleet.Shipwright.upgrade(next), have);
        s.nextBlocked = next == null ? null : com.hexhaki.piece.fleet.Shipwright.upgradeBlocked(bare, sinking, manned);
        return order;
    }

    static List<Cost> costs(List<com.hexhaki.piece.fleet.Shipwright.Part> parts, java.util.function.ToIntFunction<String> have) {
        List<Cost> out = new ArrayList<>();
        for (com.hexhaki.piece.fleet.Shipwright.Part part : parts) {
            out.add(new Cost(com.hexhaki.piece.fleet.Shipwright.materialName(part.material(), part.count()),
                have.applyAsInt(part.material()) >= part.count()));
        }
        return out;
    }

    /** The row height of the lists, and the content box. */
    static final int ROW = 26;

    static int[] content(CreationView.Layout l) {
        return new int[] {l.x0() + 14, l.y0() + 56, l.x1() - 14, l.y1() - 30};
    }

    static int[] tab(CreationView.Layout l, int i) {
        int w = 86;
        int gap = 8;
        int total = TABS.length * w + (TABS.length - 1) * gap;
        int x = (l.x0() + l.x1()) / 2 - total / 2 + i * (w + gap);
        return new int[] {x, l.y0() + 32, x + w, l.y0() + 48};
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
        return Math.max(0, s.slots.size() - rows(l));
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
        for (int i = 0; i < TABS.length; i++) {
            if (CreationView.inside(tab(l, i), x, y)) {
                return "tab:" + i;
            }
        }
        if (CreationView.inside(close(l), x, y)) {
            return "close";
        }
        int[] box = content(l);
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
            if (CreationView.inside(upgradeButton(l), x, y)) {
                return "upgrade";
            }
            for (int i = 0; i < s.rigs.size(); i++) {
                if (CreationView.inside(button(rigRow(l, i)), x, y)) {
                    return "rig:" + i;
                }
            }
        } else {
            for (int i = 0; i < s.options.size(); i++) {
                int[] row = {box[0], box[1] + i * ROW, box[2], box[1] + (i + 1) * ROW - 2};
                int[][] boxes = choiceBoxes(row, s.options.get(i).choices().size());
                for (int m = 0; m < boxes.length; m++) {
                    if (CreationView.inside(boxes[m], x, y)) {
                        return "option:" + i + ":" + m;
                    }
                }
            }
        }
        return null;
    }

    /** Room for the Hull tab's line on what a trade-up keeps (not on a small screen: GUI scale 3 at 720p). */
    static boolean tall(CreationView.Layout l) {
        int[] box = content(l);
        return box[3] - box[1] >= 150;
    }

    static int[] upgradeButton(CreationView.Layout l) {
        int[] box = content(l);
        return new int[] {box[2] - 104, box[1] + 16, box[2] - 4, box[1] + 32};
    }

    /** The rig rows: under the trade-up, below a rule. */
    static int[] rigRow(CreationView.Layout l, int i) {
        int[] box = content(l);
        int top = box[1] + (tall(l) ? 58 : 46);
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
        if (what.equals("up")) {
            s.scroll = Math.max(0, s.scroll - 1);
            return true;
        }
        if (what.equals("down")) {
            s.scroll = Math.min(maxScroll(l, s), s.scroll + 1);
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------------ drawing

    public static void draw(UiCanvas c, CreationView.Layout l, State s, String hover, double time) {
        int horizon = l.height() * 2 / 3;
        PirateUi.sky(c, 0, 0, l.width(), horizon, time);
        PirateUi.sea(c, 0, horizon, l.width(), l.height(), time, PirateUi.SEA_TOP, PirateUi.SEA_LOW, PirateUi.CREST);
        c.bigCentered("SHIPWRIGHT", l.width() / 2, Math.max(4, l.y0() - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0(), l.y0(), l.x1(), l.y1());
        int cx = (l.x0() + l.x1()) / 2;
        c.bigCentered(s.name, cx, l.y0() + 8, PirateUi.INK, false, 1.35F);
        String sub = tierName(s.tier) + " - " + ("marine".equals(s.side) ? "Marine" : "Pirate") + " - hull "
            + Math.round(s.health * 100) + "%";
        c.centered(sub, cx, l.y0() + 21, PirateUi.INK_SOFT, false);
        for (int i = 0; i < TABS.length; i++) {
            int[] t = tab(l, i);
            PirateUi.ropeButton(c, t[0], t[1], t[2], t[3], TABS[i], ("tab:" + i).equals(hover) || s.tab == i, true);
        }
        if (s.tab == 0) {
            fittings(c, l, s, hover);
        } else if (s.tab == 1) {
            hull(c, l, s, hover);
        } else {
            look(c, l, s, hover);
        }
        int[] close = close(l);
        PirateUi.ropeButton(c, close[0], close[1], close[2], close[3], "Done", "close".equals(hover), true);
        String foot = s.creative ? "Creative: nothing costs anything" : "Paid from your inventory";
        c.text(foot, l.x0() + 16, l.y1() - 20, PirateUi.INK_SOFT, false);
    }

    static String tierName(int tier) {
        return switch (tier) {
            case 1 -> "Starter";
            case 2 -> "Brig";
            default -> "Flagship";
        };
    }

    static void costs(UiCanvas c, List<Cost> cost, int x, int y, int maxX) {
        int at = x;
        for (int i = 0; i < cost.size(); i++) {
            Cost part = cost.get(i);
            String text = part.text() + (i + 1 < cost.size() ? "," : "");
            int w = c.width(text);
            if (at + w > maxX) {
                break;
            }
            c.text(text, at, y, part.enough() ? PirateUi.INK_SOFT : PirateUi.RED, false);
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
                PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Fit", key.equals(hover), affordable(s, slot.cost()));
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
        c.text("She is the " + s.hull + ", a " + tierName(s.tier).toLowerCase(java.util.Locale.ROOT) + ".", x, box[1] + 2, PirateUi.INK,
            false);
        c.fill(box[0], box[1] + 13, box[2], box[1] + 14, PirateUi.PARCHMENT_DARK);
        boolean tall = tall(l);
        if (s.next == null) {
            c.text("She is the biggest hull of her line.", x, box[1] + 19, PirateUi.INK_SOFT, false);
        } else {
            int[] b = upgradeButton(l);
            c.text(c.fit("Trade up to the " + s.next, b[0] - x - 6), x, box[1] + 18, PirateUi.INK, false);
            // what it costs (or, on a small screen, why she cannot yet), and on a tall one what a trade keeps
            if (s.nextBlocked != null && !tall) {
                c.text(c.fit(s.nextBlocked, b[0] - x - 6), x, box[1] + 29, PirateUi.RED, false);
            } else {
                costs(c, s.nextCost, x, box[1] + 29, b[0] - 6);
            }
            if (tall) {
                c.text(c.fit(s.nextBlocked != null ? s.nextBlocked : "Her fittings move with her where the new hull has them; the rest come back to you in part.",
                    box[2] - x - 4), x, box[1] + 41, s.nextBlocked != null ? PirateUi.RED : PirateUi.INK_SOFT, false);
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
        for (int i = 0; i < s.options.size(); i++) {
            Option o = s.options.get(i);
            int[] row = {box[0], box[1] + i * ROW, box[2], box[1] + (i + 1) * ROW - 2};
            c.text(o.name(), row[0] + 6, row[1] + 8, PirateUi.INK, false);
            int[][] boxes = choiceBoxes(row, o.choices().size());
            for (int m = 0; m < boxes.length; m++) {
                int[] b = boxes[m];
                String key = "option:" + i + ":" + m;
                rowCard(c, b, o.chosen() == m, key.equals(hover), 0);
                c.centered(c.fit(o.choices().get(m), b[2] - b[0] - 4), (b[0] + b[2]) / 2, b[1] + 4, PirateUi.INK, false);
            }
        }
    }
}
