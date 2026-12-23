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
package com.hexhaki.piece.progress;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.Fruits;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * What a Devil Fruit offers its eater in the Fruit tab: every move, the form it belongs to, and the skill points it costs ({@link MoveBook}
 * weighs it, ProgressConfig prices the weight). A fruit is named by its key (treasure/FruitLedger's: the enum's name, or "NIKA"). Both
 * sides read it: the server sells by it (server/FruitPoints), the client shows and locks by it. A move is remembered by its name in
 * lower case. A form's moves are sold only to whoever has the form, and the first of them comes with it.
 */
public final class FruitShop {
    public static final String NIKA = "NIKA";

    /**
     * One move for sale. {@code id}: what it is remembered by; {@code form}: the id of the transformation it needs ("" none);
     * {@code group}: the heading it stands under; {@code always}: a passive or an attack button's own blow, never bought.
     */
    public record Offer(String id, String name, String key, String about, MoveBook.Line line, String form, String group, boolean always,
                        FruitMove move) {
        /** Whether it is a transformation itself. */
        public boolean transformation() {
            return this.line.weight() == MoveBook.Weight.FORM || this.line.weight() == MoveBook.Weight.AWAKENING;
        }
    }

    /** The cooldown keys of the moves that need a form, by that form's id. */
    private static final Map<String, String> FORMS = new HashMap<>();
    /** What stands over a form's moves. */
    private static final Map<String, String> GROUPS = new HashMap<>();

    private static void form(String id, String group, String... keys) {
        GROUPS.put(id, group);
        for (String key : keys) {
            FORMS.put(key, id);
        }
    }

    static {
        form("dragon form", "The dragon", "uo_flame", "uo_blast", "uo_bite");
        form("phoenix half form", "The half form", "phoenix_kick");
        form("awakening: full phoenix", "The full phoenix", "phoenix_rush", "phoenix_twister", "phoenix_sun", "phoenix_kick_full");
        form("giraffe hybrid", "The hybrid", "hybrid: long-reach punches", "ushi_bigan", "ushi_sweep", "ushi_sky", "ushi_axe");
        form("leopard hybrid", "The hybrid", "lucci_barrage", "lucci_rake", "lucci_pounce", "lucci_wheel", "lucci_guard", "lucci_rokuogan");
        form("awakening", "The awakened", "awakened: six styles", "lucci_pistol", "lucci_sonic", "lucci_drive", "lucci_demise",
            "mochi_lance", "mochi_lasso", "mochi_oblivion", "mochi_power", "mochi_storm", "mochi_scorch", "fist");
        form("ancient transformation", "The hybrid", "predator's bite", "allo_grasp", "allo_whip", "allo_roar", "allo_rush", "allo_extinction");
        form("awakening: ancient beast", "The Ancient Beast");
    }

    /** The Nika fruit's moves (its powers are the original's own, with no FruitMove): id, name, key, form heading, text. */
    private static final String[][] NIKA_MOVES = {
        {"nika_pistol", "Jet Pistol", "[Z] hold", "", "The arm is pressed into the shoulder while the key is held and thrown wherever the"
            + " user looks as it is let go: 10 blocks at a tap, 50 fully held. The user stands still until the arm is back. With Haki the"
            + " hand is coated black and knocks whoever it strikes off their feet."},
        {"nika_rocket", "Rocket", "[X]", "", "Both hands shoot out and hold on to the target in sight (25 blocks at most), stunning it, and"
            + " the arms pull the user in at full speed to send it flying. With Haki both hands are coated and the target is thrown further,"
            + " knocked off its feet."},
        {"nika_gatling", "Gatling", "[C] hold", "", "A storm of rubber punches wherever the user looks, up to 10 blocks away, for as long as"
            + " the key is held. With Haki both hands are coated and strike harder."},
        {"nika_swing", "Swing", "[B] hold", "", "The hand takes hold of the block in sight, up to 48 blocks away, and the arm carries the"
            + " user like a rope: the movement keys swing, jump draws the arm in, letting go flings on. A tap pulls straight to the grip."},
        {"nika_five", "Gear 5", "On death", "Gear 5", "Instead of dying the body falls, stirs like rubber and stands up again in pure white"
            + " rubber, with moves of its own on the same keys. Z ends it, and the fruit rests for five minutes. Once rested, the next death"
            + " brings Gear 5 again. A death in Gear 5, during the rest or in water is final, and the one after it awakens the fruit."},
        {"nika_ball", "Goof Ball", "[X] hold", "Gear 5", "Curled into a rubber ball and bounced about for as long as the key is held. With"
            + " Haki the hands are coated black."},
        {"nika_dawn", "Dawn Whip", "[C]", "Gear 5", "A leg stretched and whipped round in a full circle, spinning out of control into the"
            + " ground before the rubber throws the user back out. With Haki the leg is coated black."},
        {"nika_giant", "Gigante", "[V]", "Gear 5", "The whole body inflates and stays that way until the key is pressed again: longer reach,"
            + " far heavier hits, much slower steps, and no other move. The right click snatches up what stands near and hurls it."},
        {"nika_world", "Rubber World", "[B] hold", "Gear 5", "The ground near turns to rubber, wider the longer the key is held: from a"
            + " small pad to a whole arena. Nothing is placed or broken, and it ends on its own."},
        {"nika_bolt", "Lightning Sling", "[B] at the sky", "Gear 5", "In a thunderstorm, with the view turned straight up, the same key calls"
            + " lightning down close by and freezes it like rubber, for twenty seconds. A right click on it leaps up, grabs it and swings"
            + " round it faster and faster; a left click then lets go toward the view, and the blast there is as strong as the swing was"
            + " fast. Anyone else who touches it is struck."},
        {"nika_star", "Star Gun", "[N]", "Gear 5", "The arm is drawn all the way back and thrown at one target up to fifty blocks away: it"
            + " folds round the hand, deeper and deeper, until the hand goes through and sends it flying, knocked off its feet. With Haki the"
            + " hand is coated black and shines."},
        {"nika_bajrang", "Bajrang Gun", "[M]", "Gear 5", "The fist raised over the world, swollen with every drum hit in time, then brought"
            + " down on it all."}};

    private static final Map<String, List<Offer>> CACHE = new HashMap<>();

    private FruitShop() {
    }

    /** What {@code move} is remembered by. */
    public static String id(FruitMove move) {
        return move.name().toLowerCase(Locale.ROOT);
    }

    /** The key of {@code fruit} (null or "" for none). */
    public static String key(Fruit fruit) {
        return fruit == null || fruit == Fruit.NONE ? "" : fruit.name();
    }

    /** Everything {@code fruit} (its key) has, in the order its keys come; nothing for no fruit. */
    public static synchronized List<Offer> offers(String fruit) {
        if (fruit == null || fruit.isEmpty()) {
            return List.of();
        }
        List<Offer> known = CACHE.get(fruit);
        if (known != null) {
            return known;
        }
        List<Offer> out = new ArrayList<>();
        if (NIKA.equals(fruit)) {
            for (String[] m : NIKA_MOVES) {
                MoveBook.Line line = MoveBook.line(m[0]);
                boolean five = "nika_five".equals(m[0]);
                out.add(new Offer(m[0], m[1], m[2], m[4], five ? new MoveBook.Line(MoveBook.Weight.BASIC, 0.0, 0, true) : line, "", m[3], five, null));
            }
        } else {
            List<FruitMove> moves = moves(fruit);
            if (moves.isEmpty()) {
                return List.of(); // its kit is not registered yet: asked again
            }
            for (FruitMove m : moves) {
                MoveBook.Line line = MoveBook.line(m);
                String form = form(m);
                out.add(new Offer(id(m), m.name(), m.key() == null ? "" : m.key(), m.description(), line, form, GROUPS.getOrDefault(form, ""),
                    line.weight() == MoveBook.Weight.BASIC, m));
            }
        }
        CACHE.put(fruit, List.copyOf(out));
        return CACHE.get(fruit);
    }

    private static List<FruitMove> moves(String fruit) {
        if ("UO".equals(fruit)) {
            return com.hexhaki.piece.server.UoKit.MOVES; // its kit lists only the form it is in
        }
        try {
            FruitKit kit = Fruits.kit(Fruit.valueOf(fruit));
            return kit == null ? List.of() : kit.moves();
        } catch (IllegalArgumentException unknown) {
            return List.of();
        }
    }

    /** The id of the form {@code move} needs ("" none). */
    static String form(FruitMove move) {
        if (move.name().startsWith("Ancient Beast: ")) {
            return "awakening: ancient beast"; // the beast's moves share their rests with the hybrid's
        }
        String form = move.cooldown() == null ? null : FORMS.get(move.cooldown());
        return form != null ? form : FORMS.getOrDefault(id(move), "");
    }

    /** The offer remembered as {@code id} among {@code fruit}'s, or null. */
    public static Offer offer(String fruit, String id) {
        for (Offer o : offers(fruit)) {
            if (o.id().equals(id)) {
                return o;
            }
        }
        return null;
    }

    /** The points {@code offer} of {@code fruit} costs (0: it comes with the fruit or its form). */
    public static int price(String fruit, Offer offer) {
        return offer.always() ? 0 : ProgressConfig.get().price(fruit, offer.name(), offer.line());
    }

    /** Whether {@code offer} is open to an eater who bought {@code bought}: paid for, or a gift whose form is open. */
    public static boolean open(String fruit, Offer offer, Collection<String> bought) {
        if (!offer.form().isEmpty()) {
            Offer form = offer(fruit, offer.form());
            if (form != null && !open(fruit, form, bought)) {
                return false;
            }
        }
        return price(fruit, offer) <= 0 || bought.contains(offer.id());
    }

    /** What {@code bought} cost of {@code fruit}'s, and what everything it has costs. */
    public static int spent(String fruit, Collection<String> bought) {
        int sum = 0;
        for (Offer o : offers(fruit)) {
            sum += bought.contains(o.id()) ? price(fruit, o) : 0;
        }
        return sum;
    }

    public static int total(String fruit) {
        int sum = 0;
        for (Offer o : offers(fruit)) {
            sum += price(fruit, o);
        }
        return sum;
    }

    /** The original's 0 to 1000 mastery of a fruit: how much of it its eater has opened. */
    public static int mastery(String fruit, Collection<String> bought) {
        int total = total(fruit);
        return total <= 0 ? 1000 : (int) Math.round(1000.0 * spent(fruit, bought) / total);
    }

    /** Why {@code offer} cannot be bought now ("" it can): already open, its form first, too few points. */
    public static String refusal(String fruit, Offer offer, Collection<String> bought, int free) {
        if (offer == null) {
            return "Not one of this fruit's";
        }
        if (!offer.form().isEmpty()) {
            Offer form = offer(fruit, offer.form());
            if (form != null && !open(fruit, form, bought)) {
                return "Needs " + form.name() + " first";
            }
        }
        int price = price(fruit, offer);
        if (price <= 0 || bought.contains(offer.id())) {
            return "Open";
        }
        return free < price ? "Costs " + price + " points, " + (price - free) + " more to earn" : "";
    }

    /** The bought moves as they are kept and sent: one a line. */
    public static Set<String> read(String saved) {
        Set<String> out = new HashSet<>();
        if (saved != null) {
            for (String id : saved.split("\n")) {
                if (!id.isEmpty()) {
                    out.add(id);
                }
            }
        }
        return out;
    }

    public static String write(Collection<String> bought) {
        List<String> sorted = new ArrayList<>(bought);
        java.util.Collections.sort(sorted);
        return String.join("\n", sorted);
    }
}
