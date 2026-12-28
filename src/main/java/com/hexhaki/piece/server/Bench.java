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
package com.hexhaki.piece.server;

import com.hexhaki.piece.chore.Larder;
import com.hexhaki.piece.chore.Making;
import com.hexhaki.piece.chore.Shelf;
import com.hexhaki.piece.chore.Sorting;
import com.hexhaki.piece.fleet.Locker;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What lies in a family's chests, by number, for chore/Sorting and chore/Making to reckon with, and what they come to written back in one go: worked out on copies
 * first, so that either all of it happens or nothing does. Only plain things are used up (nothing named, enchanted, worn or holding anything).
 */
final class Bench {
    private static final String COAL = "minecraft:coal";
    private static final String CHARCOAL = "minecraft:charcoal";

    /** Something they can make now: what comes of it, one time of it, and how many times. */
    record Thing(Recipe<?> recipe, ItemStack gives, boolean cooked, int times) {
        /** How many of it that makes. */
        int many() {
            return this.gives.m_41613_() * this.times;
        }
    }

    private final List<Container> boxes = new ArrayList<>();
    private final List<ItemStack> kinds = new ArrayList<>();
    private final Map<Item, List<Integer>> by = new HashMap<>();
    private int[] counted;
    /** What may go into each place of a recipe looked at already, and what may be made on the way. */
    private final Map<Recipe<?>, int[][]> open = new java.util.IdentityHashMap<>();
    private List<Making.Recipe> simple;
    /** The recipes as the world has them, by what they make. */
    private static RecipeManager read;
    private static Map<Item, List<Recipe<?>>> crafts = Map.of();
    private static Map<Item, List<Recipe<?>>> cooks = Map.of();

    Bench(List<Stores.Box> boxes, Locker bag) {
        for (Stores.Box box : boxes) {
            this.boxes.add(box.in());
        }
        if (bag != null) {
            this.boxes.add(bag);
        }
    }

    static String id(ItemStack stack) {
        return String.valueOf(ForgeRegistries.ITEMS.getKey(stack.m_41720_()));
    }

    static boolean plain(ItemStack stack) {
        return !stack.m_41619_() && stack.m_41783_() == null && !stack.m_41768_();
    }

    /** The number of {@code stack}'s kind, a new one if it has none yet. */
    private int kind(ItemStack stack) {
        List<Integer> same = this.by.computeIfAbsent(stack.m_41720_(), k -> new ArrayList<>());
        for (int i : same) {
            if (ItemStack.m_150942_(this.kinds.get(i), stack)) {
                return i;
            }
        }
        ItemStack one = stack.m_41777_();
        one.m_41764_(1);
        this.kinds.add(one);
        same.add(this.kinds.size() - 1);
        return this.kinds.size() - 1;
    }

    // ------------------------------------------------------------------------------------------------------------- in order

    /** What came of tidying: nothing to do, done, or left alone because it did not add up. */
    enum Tidied {
        ALREADY, DONE, WRONG
    }

    /** {@code boxes} (this bench's, no bag among them) put in order, all of them in this one moment. */
    Tidied tidy(List<Stores.Box> boxes) {
        Sorting.Pile[][] was = new Sorting.Pile[boxes.size()][];
        Shelf[] meant = new Shelf[was.length];
        for (int i = 0; i < was.length; i++) {
            Container in = this.boxes.get(i);
            meant[i] = boxes.get(i).meant();
            was[i] = new Sorting.Pile[in.m_6643_()];
            for (int k = 0; k < was[i].length; k++) {
                ItemStack stack = in.m_8020_(k);
                was[i][k] = stack.m_41619_() ? null : new Sorting.Pile(this.kind(stack), stack.m_41613_());
            }
        }
        List<Sorting.Ware> wares = new ArrayList<>();
        for (ItemStack kind : this.kinds) {
            wares.add(new Sorting.Ware(shelf(kind), kind.m_41741_(), id(kind)));
        }
        Sorting.Pile[][] now = Sorting.sorted(was, meant, wares);
        if (!Sorting.same(was, now, wares.size())) {
            return Tidied.WRONG;
        }
        boolean any = false;
        for (int i = 0; i < was.length; i++) {
            boolean here = false;
            for (int k = 0; k < was[i].length; k++) {
                if (java.util.Objects.equals(was[i][k], now[i][k])) {
                    continue;
                }
                ItemStack stack = ItemStack.f_41583_;
                if (now[i][k] != null) {
                    stack = this.kinds.get(now[i][k].what()).m_41777_();
                    stack.m_41764_(now[i][k].many());
                }
                this.boxes.get(i).m_6836_(k, stack);
                here = true;
            }
            if (here) {
                this.boxes.get(i).m_6596_();
                any = true;
            }
        }
        return any ? Tidied.DONE : Tidied.ALREADY;
    }

    private static Shelf shelf(ItemStack kind) {
        Item item = kind.m_41720_();
        boolean gun = com.hexhaki.piece.gun.GunItem.of(kind) != null;
        boolean block = item instanceof BlockItem;
        return Shelf.of(id(kind), new Shelf.Known(kind.m_41614_(), item instanceof SwordItem || gun || id(kind).endsWith("bow") || id(kind).endsWith("trident"), item instanceof ArmorItem,
            !block && kind.m_41763_(), block));
    }

    // ------------------------------------------------------------------------------------------------------------- made

    /** What there is of each kind that may be used up (counted once: this bench is for one moment). */
    private int[] stock() {
        if (this.counted == null) {
            this.counted = this.counts();
        }
        return java.util.Arrays.copyOf(this.counted, this.kinds.size());
    }

    private int[] counts() {
        int[] out = new int[this.kinds.size()];
        for (Container in : this.boxes) {
            for (int k = 0; k < in.m_6643_(); k++) {
                ItemStack stack = in.m_8020_(k);
                if (plain(stack)) {
                    int kind = this.kind(stack);
                    if (kind >= out.length) {
                        out = java.util.Arrays.copyOf(out, this.kinds.size());
                    }
                    out[kind] += stack.m_41613_();
                }
            }
        }
        return out;
    }

    private static void recipes(ServerLevel level) {
        RecipeManager manager = level.m_7465_();
        if (manager == read) {
            return;
        }
        RegistryAccess access = level.m_9598_();
        Map<Item, List<Recipe<?>>> made = new HashMap<>();
        Map<Item, List<Recipe<?>>> cooked = new HashMap<>();
        index(manager.m_44013_(RecipeType.f_44107_), access, made);
        index(manager.m_44013_(RecipeType.f_44108_), access, cooked);
        index(manager.m_44013_(RecipeType.f_44110_), access, cooked);
        index(manager.m_44013_(RecipeType.f_44111_), access, cooked);
        crafts = made;
        cooks = cooked;
        read = manager;
    }

    private static void index(List<? extends Recipe<?>> all, RegistryAccess access, Map<Item, List<Recipe<?>>> to) {
        for (Recipe<?> recipe : all) {
            ItemStack gives = recipe.m_5598_() ? ItemStack.f_41583_ : recipe.m_8043_(access);
            if (gives != null && !gives.m_41619_()) {
                to.computeIfAbsent(gives.m_41720_(), k -> new ArrayList<>()).add(recipe);
            }
        }
    }

    /** What of all there is may go into each place of {@code recipe}. */
    private int[][] places(Recipe<?> recipe) {
        return this.open.computeIfAbsent(recipe, k -> {
            this.stock();
            List<int[]> places = new ArrayList<>();
            for (Ingredient ingredient : recipe.m_7527_()) {
                if (!ingredient.m_43947_()) {
                    places.add(this.which(kind -> ingredient.test(kind)));
                }
            }
            return places.toArray(new int[0][]);
        });
    }

    private int[] which(java.util.function.Predicate<ItemStack> of) {
        List<Integer> may = new ArrayList<>();
        for (int i = 0; i < this.kinds.size(); i++) {
            if (plain(this.kinds.get(i)) && of.test(this.kinds.get(i))) {
                may.add(i);
            }
        }
        return may.stream().mapToInt(i -> i).toArray();
    }

    /** {@code recipe}, {@code many} of it at once, by the numbers of what there is; a cooked one with the coal under it. Null: it takes nothing. */
    private Making.Recipe reads(Recipe<?> recipe, ItemStack gives, boolean cooked, int many) {
        int[][] one = this.places(recipe);
        if (one.length == 0) {
            return null;
        }
        List<int[]> places = new ArrayList<>();
        for (int n = 0; n < many; n++) {
            places.addAll(List.of(one));
        }
        if (cooked) {
            int[] coal = this.which(kind -> id(kind).equals(COAL) || id(kind).equals(CHARCOAL));
            for (int n = 0; n < many; n += Larder.COAL) {
                places.add(coal);
            }
        }
        return new Making.Recipe(places.toArray(new int[0][]), this.kind(gives), gives.m_41613_() * many);
    }

    /** Planks of the logs there are and sticks of planks: what may be made on the way to something else. */
    private List<Making.Recipe> helpers(ServerLevel level) {
        if (this.simple != null) {
            return this.simple;
        }
        this.stock();
        List<Recipe<?>> simple = new ArrayList<>();
        for (Map.Entry<Item, List<Recipe<?>>> e : crafts.entrySet()) {
            String id = String.valueOf(ForgeRegistries.ITEMS.getKey(e.getKey()));
            if (id.endsWith("_planks") || id.equals("minecraft:stick")) {
                simple.addAll(e.getValue());
            }
        }
        simple.sort(Comparator.comparing(r -> String.valueOf(r.m_6423_())));
        for (Recipe<?> recipe : simple) {
            this.kind(recipe.m_8043_(level.m_9598_())); // (known before what may go where is read)
        }
        List<Making.Recipe> out = new ArrayList<>();
        for (Recipe<?> recipe : simple) {
            Making.Recipe one = this.reads(recipe, recipe.m_8043_(level.m_9598_()), false, 1);
            if (one != null) {
                out.add(one);
            }
        }
        this.simple = out;
        return out;
    }

    private int[] leaves() {
        int[] back = new int[this.kinds.size()];
        for (int i = 0; i < back.length; i++) {
            ItemStack kind = this.kinds.get(i);
            back[i] = kind.hasCraftingRemainingItem() ? this.kind(kind.getCraftingRemainingItem()) : -1;
        }
        return back;
    }

    /** Whether {@code recipe} can be made {@code times} over, and what of every kind that takes and gives; null: it cannot. */
    private int[] change(Recipe<?> recipe, ItemStack gives, boolean cooked, int times, List<Making.Recipe> helpers) {
        Making.Recipe one = this.reads(recipe, gives, cooked, cooked ? times : 1);
        if (one == null) {
            return null;
        }
        this.leaves(); // (what is left behind has its number too)
        return Making.change(one, cooked ? 1 : times, helpers, this.stock(), this.leaves());
    }

    /** The best way to make {@code item} now, {@code most} of it at the most; null: there is none. */
    Thing thing(ServerLevel level, Item item, int most, boolean only) {
        recipes(level);
        List<Making.Recipe> helpers = this.helpers(level);
        Thing best = null;
        for (int way = 0; way < 2; way++) {
            boolean cooked = way == 1;
            for (Recipe<?> recipe : (cooked ? cooks : crafts).getOrDefault(item, List.of())) {
                ItemStack gives = recipe.m_8043_(level.m_9598_());
                int times = only ? 1 : Math.max(1, most / gives.m_41613_());
                for (int n = times; n >= 1; n = n > 1 ? n / 2 : 0) {
                    if ((best == null || gives.m_41613_() * n > best.many()) && this.change(recipe, gives, cooked, n, cooked ? List.of() : helpers) != null) {
                        best = new Thing(recipe, gives, cooked, n);
                        break;
                    }
                }
            }
        }
        return best;
    }

    /** The dishes that can be made of what there is, the best first. */
    List<Thing> dishes(ServerLevel level, int most) {
        recipes(level);
        Map<Item, Integer> worth = new LinkedHashMap<>();
        for (Map<Item, List<Recipe<?>>> from : List.of(cooks, crafts)) {
            for (Item item : from.keySet()) {
                int one = Larder.worth(String.valueOf(ForgeRegistries.ITEMS.getKey(item)));
                if (one > 0) {
                    worth.put(item, one);
                }
            }
        }
        List<Item> order = new ArrayList<>(worth.keySet());
        order.sort(Comparator.<Item>comparingInt(i -> -worth.get(i)).thenComparing(i -> String.valueOf(ForgeRegistries.ITEMS.getKey(i))));
        List<Thing> out = new ArrayList<>();
        for (Item item : order) {
            if (out.size() >= most) {
                break;
            }
            Thing one = this.thing(level, item, Larder.COOKS, false);
            if (one != null) {
                out.add(one);
            }
        }
        return out;
    }

    /** Whether something raw lies there that would be a dish with coal under it. */
    boolean raw(ServerLevel level) {
        recipes(level);
        this.leaves();
        for (Map.Entry<Item, List<Recipe<?>>> e : cooks.entrySet()) {
            if (Larder.worth(String.valueOf(ForgeRegistries.ITEMS.getKey(e.getKey()))) <= 0) {
                continue;
            }
            for (Recipe<?> recipe : e.getValue()) {
                Making.Recipe one = this.reads(recipe, recipe.m_8043_(level.m_9598_()), false, 1);
                if (one != null && Making.times(one, 1, List.of(), this.stock(), this.leaves()) > 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /** {@code thing} made: what it takes gone from the chests, what comes of it in the bag. False: something is missing by now, or there is no room; nothing is changed. */
    boolean make(ServerLevel level, Thing thing) {
        recipes(level);
        List<Making.Recipe> helpers = thing.cooked() ? List.of() : this.helpers(level);
        int[] change = this.change(thing.recipe(), thing.gives(), thing.cooked(), thing.times(), helpers);
        return change != null && this.change(change);
    }

    /** {@code many} of {@code what} out of the chests into the bag; whether it was done. */
    boolean fetch(ItemStack what, int many) {
        for (int k = 0; k < this.last().m_6643_(); k++) {
            // (out of a chest, not out of the bag it goes to)
            if (this.last().m_8020_(k).m_41619_()) {
                return this.moves(what, many);
            }
        }
        return false;
    }

    private Container last() {
        return this.boxes.get(this.boxes.size() - 1);
    }

    private boolean moves(ItemStack what, int many) {
        ItemStack[][] now = this.copies();
        int left = many;
        for (int i = 0; i < now.length - 1 && left > 0; i++) {
            for (int k = 0; k < now[i].length && left > 0; k++) {
                if (plain(now[i][k]) && ItemStack.m_150942_(now[i][k], what)) {
                    int take = Math.min(left, now[i][k].m_41613_());
                    now[i][k].m_41774_(take);
                    left -= take;
                }
            }
        }
        if (left > 0 || !puts(now[now.length - 1], what, many)) {
            return false;
        }
        this.write(now);
        return true;
    }

    private ItemStack[][] copies() {
        ItemStack[][] now = new ItemStack[this.boxes.size()][];
        for (int i = 0; i < now.length; i++) {
            now[i] = new ItemStack[this.boxes.get(i).m_6643_()];
            for (int k = 0; k < now[i].length; k++) {
                now[i][k] = this.boxes.get(i).m_8020_(k).m_41777_();
            }
        }
        return now;
    }

    /** {@code change} of every kind carried out: taken from the smallest piles first; what comes of it into the bag, else wherever there is room. */
    private boolean change(int[] change) {
        ItemStack[][] now = this.copies();
        for (int what = 0; what < change.length; what++) {
            for (int left = -change[what]; left > 0;) {
                ItemStack least = null;
                for (ItemStack[] box : now) {
                    for (ItemStack stack : box) {
                        if (plain(stack) && ItemStack.m_150942_(stack, this.kinds.get(what)) && (least == null || stack.m_41613_() < least.m_41613_())) {
                            least = stack;
                        }
                    }
                }
                if (least == null) {
                    return false;
                }
                int take = Math.min(left, least.m_41613_());
                least.m_41774_(take);
                left -= take;
            }
        }
        for (int what = 0; what < change.length; what++) {
            if (change[what] <= 0) {
                continue;
            }
            boolean in = false;
            for (int i = now.length - 1; i >= 0 && !in; i--) {
                in = puts(now[i], this.kinds.get(what), change[what]);
            }
            if (!in) {
                return false;
            }
        }
        this.write(now);
        return true;
    }

    /** {@code many} of {@code what} into {@code box}, all of it or none. */
    private static boolean puts(ItemStack[] box, ItemStack what, int many) {
        int room = 0;
        for (ItemStack stack : box) {
            room += stack.m_41619_() ? what.m_41741_() : ItemStack.m_150942_(stack, what) ? Math.max(0, stack.m_41741_() - stack.m_41613_()) : 0;
        }
        if (room < many) {
            return false;
        }
        int left = many;
        for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k < box.length && left > 0; k++) {
                if (pass == 0 && !box[k].m_41619_() && ItemStack.m_150942_(box[k], what)) {
                    int more = Math.max(0, Math.min(left, box[k].m_41741_() - box[k].m_41613_()));
                    box[k].m_41769_(more);
                    left -= more;
                } else if (pass == 1 && box[k].m_41619_()) {
                    int more = Math.min(left, what.m_41741_());
                    box[k] = what.m_41777_();
                    box[k].m_41764_(more);
                    left -= more;
                }
            }
        }
        return true;
    }

    private void write(ItemStack[][] now) {
        for (int i = 0; i < now.length; i++) {
            Container in = this.boxes.get(i);
            boolean any = false;
            for (int k = 0; k < now[i].length; k++) {
                ItemStack was = in.m_8020_(k);
                if (was.m_41613_() == now[i][k].m_41613_() && (was.m_41619_() || ItemStack.m_150942_(was, now[i][k]))) {
                    continue;
                }
                in.m_6836_(k, now[i][k].m_41619_() ? ItemStack.f_41583_ : now[i][k]);
                any = true;
            }
            if (any) {
                in.m_6596_();
            }
        }
    }

    /** The best ready food there is for one who has {@code food} of twenty, none if there is none. */
    ItemStack ready() {
        ItemStack best = ItemStack.f_41583_;
        int most = 0;
        for (Container in : this.boxes) {
            for (int k = 0; k < in.m_6643_(); k++) {
                ItemStack stack = in.m_8020_(k);
                int worth = plain(stack) ? Larder.worth(id(stack)) : 0;
                if (worth > most) {
                    most = worth;
                    best = stack;
                }
            }
        }
        if (best.m_41619_()) {
            return best;
        }
        ItemStack one = best.m_41777_();
        one.m_41764_(1);
        return one;
    }

    /** How many plain ones of {@code what} there are. */
    int count(ItemStack what) {
        int many = 0;
        for (Container in : this.boxes) {
            for (int k = 0; k < in.m_6643_(); k++) {
                ItemStack stack = in.m_8020_(k);
                many += plain(stack) && ItemStack.m_150942_(stack, what) ? stack.m_41613_() : 0;
            }
        }
        return many;
    }
}
