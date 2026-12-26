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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.piece.kuku.KukuArt;
import com.hexhaki.piece.kuku.KukuSounds;
import com.hexhaki.piece.lesser.KukuMenu;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The Kuku Kuku no Mi (Cook-Cook Fruit, Common), anything cooked into food. Food Conversion (Z): what the hand holds, if it is a block or one of
 * a few plain materials, is tossed like a pan and a few of it leap out of the flare as dishes; with nothing to cook in hand the flare is swept
 * across in front instead, and every arrow or other shot that flies into it is food before it lands. Emergency Meal (X): a dish cooked in the
 * hand and eaten in three bites. Quick Feast (C): a great silver dome drops onto the ground ahead, knocking aside whoever stands there, and is
 * blown open by its own steam over a spread for everyone near. Every dish is drawn at random from both kitchens, Minecraft's own foods and
 * HexPiece's seafood (lesser/KukuMenu). What it looks like: kuku/KukuArt and client/kuku/KukuFx; its sounds: kuku/KukuSounds.
 */
public final class KukuKit extends FruitKit {
    public static final FruitMove CONVERT = new FruitMove("Food Conversion", "[Z]", 0, "kuku_convert",
        "The held item tossed in a flare: up to 4 blocks or plain materials (sticks, string, bones, paper, leather, feathers) become random dishes."
            + " With nothing to cook, the flare sweeps ahead: it sears, and shots that fly into it turn into food.");
    public static final FruitMove MEAL = new FruitMove("Emergency Meal", "[X]", 0, "kuku_meal",
        "A dish cooked in the hand and eaten in three bites: hunger and saturation come back.");
    public static final FruitMove FEAST = new FruitMove("Quick Feast", "[C]", 0, "kuku_feast",
        "A great silver dome drops ahead, knocks aside whoever stands there and is blown open by its own steam: a feast for everyone near.");
    public static final List<FruitMove> MOVES = List.of(CONVERT, MEAL, FEAST);

    /** Food Conversion: the most turned at once, and the plain materials (besides any block) it takes. */
    public static final int CONVERT_MOST = 4;
    public static final List<String> MATERIALS = List.of("minecraft:stick", "minecraft:string", "minecraft:bone", "minecraft:paper",
        "minecraft:leather", "minecraft:feather", "minecraft:wheat", "minecraft:sugar_cane", "minecraft:kelp");
    /** When the pan is tossed (ticks after the key; the clip kuku_convert) and how long the move rests. */
    public static final int TOSS = 7;
    public static final int CONVERT_REST = 60;
    /** The empty hand's flare: from and until when it burns, how far it reaches, how wide it is (the cosine off the look), its sear. */
    public static final int FLARE_FROM = 3;
    public static final int FLARE_UNTIL = 12;
    public static final double FLARE_REACH = 4.5;
    public static final double FLARE_WIDE = 0.35;
    public static final float FLARE_DAMAGE = 3.0F;
    public static final int FLARE_BURN = 2;
    /** Shots it leaves alone: a thrower's own things, which come back to them or take them somewhere. */
    public static final Set<String> KEPT = Set.of("minecraft:trident", "minecraft:fishing_bobber", "minecraft:ender_pearl");
    /** Emergency Meal: what it gives back (a steak's), bite by bite, and when each bite falls (the clip kuku_meal). */
    public static final int[] BITES = {8, 13, 18};
    public static final int[] BITE_FOOD = {3, 3, 2};
    public static final float MEAL_SATURATION = 0.8F;
    public static final int MEAL_REST = 600;
    /** Quick Feast: how many dishes it lays out (lesser/KukuMenu.spread: the two kitchens by turns) and the most of each. */
    public static final int FEAST_DISHES = 6;
    public static final int FEAST_EACH = 2;
    public static final int FEAST_REST = 900;
    /** Where the dome comes down (blocks ahead), whom it knocks aside landing and whom its steam throws back, and how hard. */
    public static final double FEAST_AHEAD = 2.8;
    public static final double DOME_REACH = 1.9;
    public static final float DOME_DAMAGE = 5.0F;
    public static final double STEAM_REACH = 4.2;
    public static final float STEAM_DAMAGE = 4.0F;

    /** The client's effects (S2CUoFx kinds; the lesser fruits own 480 to 499): the flare tossed, swept, a dish on its way, a meal, a feast, something cooked. */
    public static final int COOK_FX = 493;
    public static final int SWEEP_FX = 494;
    public static final int DISH_FX = 495;
    public static final int MEAL_FX = 496;
    public static final int FEAST_FX = 497;
    public static final int POP_FX = 498;

    /** What one cook has under way. */
    static final class Cooking {
        long tossAt = -1;
        long flareAt = -1;
        final List<LivingEntity> seared = new ArrayList<>();
        long mealAt = -1;
        long feastAt = -1;
        ServerLevel level;
        Vec3 table;
        Vec3 way = Vec3.f_82478_;
    }

    @Override
    public Fruit fruit() {
        return Fruit.KUKU;
    }

    @Override
    public List<FruitMove> moves() {
        return MOVES;
    }

    @Override
    public void action(ServerPlayer player, int kind, int ability, int flags) {
        if (kind != 0) {
            return;
        }
        if (Lesser.now(player) < Lesser.state(player).busyUntil) { // (a cook works from the saddle, too)
            Lesser.keep(player, ability);
            return;
        }
        if (ability == CONVERT.slot()) {
            convert(player);
        } else if (ability == MEAL.slot()) {
            meal(player);
        } else if (ability == FEAST.slot()) {
            feast(player);
        }
    }

    private static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 way, int item, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) way.f_82479_, (float) way.f_82480_,
            (float) way.f_82481_, (float) item, 0.0F, 0.0F, (float) size, ticks));
    }

    static Item item(String id) {
        return ForgeRegistries.ITEMS.getValue(ShipyardServer.id(id));
    }

    /**
     * Whether {@code stack} is something Food Conversion takes: a block, or one of the plain materials; never food already, and nothing that
     * carries data of its own (a packed box and all that is in it, a thing with a name).
     */
    static boolean convertible(ItemStack stack) {
        if (stack.m_41619_() || stack.m_41782_()) {
            return false;
        }
        Item held = stack.m_41720_();
        if (held instanceof BlockItem) {
            return true;
        }
        for (String id : MATERIALS) {
            if (held == item(id)) {
                return true;
            }
        }
        return false;
    }

    /** {@code count} of the dish {@code id}; bread if the dish is not there. */
    static ItemStack dish(String id, int count) {
        Item item = item(id);
        if (item == null || new ItemStack(item, 1).m_41619_()) {
            item = item("minecraft:bread");
        }
        return item == null ? ItemStack.f_41583_ : new ItemStack(item, count);
    }

    /** {@code food} into the player's inventory (dropped if it is full). */
    static void give(ServerPlayer player, ItemStack food) {
        if (!food.m_41619_() && !player.m_150109_().m_36054_(food)) {
            player.m_36176_(food, false);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ Z: Food Conversion

    static void convert(ServerPlayer player) {
        if (!Lesser.ready(player, CONVERT)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        long now = Lesser.now(player);
        Lesser.cool(player, CONVERT, CONVERT_REST);
        s.busyUntil = now + TOSS + 3;
        if (convertible(player.m_21205_())) {
            s.cooking.tossAt = now;
            Lesser.animate(player, "kuku_convert");
            fx(player, COOK_FX, 0, NoroMoves.hands(player), Lesser.flat(player), 0, 1.0, TOSS);
            Lesser.sound(player, player.m_20182_(), KukuSounds.TOSS, 1.0F, 1.0F);
        } else {
            s.cooking.flareAt = now;
            s.cooking.seared.clear();
            Lesser.animate(player, "kuku_sweep");
            fx(player, SWEEP_FX, 0, NoroMoves.hands(player), player.m_20154_(), 0, FLARE_REACH, FLARE_UNTIL);
            Lesser.sound(player, player.m_20182_(), KukuSounds.FLARE, 1.0F, 1.0F);
        }
    }

    /** What the hand holds leaps out of the pan as food: read now, so a hand that changed since loses nothing. */
    private static void toss(ServerPlayer player) {
        ItemStack held = player.m_21205_();
        if (!convertible(held)) {
            return;
        }
        int n = Math.min(CONVERT_MOST, held.m_41613_());
        held.m_41774_(n);
        Random random = ThreadLocalRandom.current();
        Vec3 from = NoroMoves.hands(player);
        for (int i = 0; i < n; i++) {
            ItemStack food = dish(KukuMenu.pick(random), 1); // each one its own random dish
            fx(player, DISH_FX, i, from, new Vec3(n, 0.0, 0.0), Item.m_41393_(food.m_41720_()), 1.0, KukuArt.HOME);
            give(player, food);
        }
        Lesser.sound(player, from, KukuSounds.POP, 1.0F, 1.0F);
        ConquerorAura.mixed(player, from, 1.2, 3, -0.8);
    }

    /** Whether something {@code off} from the eye that looks along {@code look} (unit) is in the swept flare. Pure. */
    public static boolean flared(double ox, double oy, double oz, double lx, double ly, double lz, double reach) {
        double d = Math.sqrt(ox * ox + oy * oy + oz * oz);
        return d < 0.8 || d <= reach && ox * lx + oy * ly + oz * lz >= FLARE_WIDE * d;
    }

    private static boolean flared(ServerPlayer player, Vec3 at, double reach) {
        Vec3 o = at.m_82546_(player.m_146892_());
        Vec3 l = player.m_20154_();
        return flared(o.f_82479_, o.f_82480_, o.f_82481_, l.f_82479_, l.f_82480_, l.f_82481_, reach);
    }

    /** The flare while it burns: whoever it reaches is seared once, whatever is shot into it is cooked in the air. */
    private static void flare(ServerPlayer player, Cooking c) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 eye = player.m_146892_();
        for (Projectile shot : level.m_6443_(Projectile.class, UoMoves.box(eye, eye).m_82400_(FLARE_REACH + 4.0), e -> e.m_6084_() && e.m_19749_() != player)) {
            Vec3 v = shot.m_20184_();
            // (one that is about to fly into it is as good as in it: an arrow crosses three blocks in a tick)
            if (v.m_82556_() < 0.01 || !flared(player, shot.m_20182_(), FLARE_REACH) && !flared(player, shot.m_20182_().m_82549_(v), FLARE_REACH)
                || KEPT.contains(String.valueOf(ForgeRegistries.ENTITY_TYPES.getKey(shot.m_6095_())))) {
                continue;
            }
            cook(player, level, shot, eye);
        }
        for (LivingEntity body : PikaMoves.foes(player, eye, FLARE_REACH)) {
            Vec3 middle = StyleCombat.middle(body);
            if (c.seared.contains(body) || !flared(player, middle, FLARE_REACH + body.m_20205_() * 0.5) || Lesser.wall(player, eye, middle) != null) {
                continue;
            }
            c.seared.add(body);
            Vec3 way = middle.m_82546_(eye);
            Vec3 flat = new Vec3(way.f_82479_, 0.0, way.f_82481_);
            flat = flat.m_82556_() < 1.0E-6 ? Lesser.flat(player) : flat.m_82541_();
            if (Lesser.hit(player, body, FLARE_DAMAGE, flat.m_82490_(0.45).m_82520_(0.0, 0.15, 0.0), false)) {
                body.m_20254_(FLARE_BURN);
            }
        }
    }

    /** {@code shot} is a dish in the air: it goes on falling from there. */
    private static void cook(ServerPlayer player, ServerLevel level, Projectile shot, Vec3 eye) {
        Vec3 at = shot.m_20182_();
        if (at.m_82554_(eye) > FLARE_REACH) { // caught a tick early: where it meets the flare
            at = eye.m_82549_(at.m_82546_(eye).m_82541_().m_82490_(FLARE_REACH));
        }
        shot.m_146870_();
        ItemStack food = dish(KukuMenu.pick(ThreadLocalRandom.current()), 1);
        lay(level, food, at, eye.m_82546_(at).m_82541_().m_82490_(0.08).m_82520_(0.0, 0.22, 0.0));
        fx(player, POP_FX, 0, at, Vec3.f_82478_, 0, 0.8, KukuArt.POP_LIFE);
        Lesser.sound(player, at, KukuSounds.POP, 1.0F, 1.1F);
    }

    /** {@code food} in the world at {@code at}, thrown at {@code v}. */
    private static void lay(ServerLevel level, ItemStack food, Vec3 at, Vec3 v) {
        if (food.m_41619_()) {
            return;
        }
        ItemEntity lying = new ItemEntity(level, at.f_82479_, at.f_82480_, at.f_82481_, food);
        lying.m_20256_(v);
        lying.m_32010_(10);
        level.m_7967_(lying);
    }

    // ------------------------------------------------------------------------------------------------------------ X: Emergency Meal

    static void meal(ServerPlayer player) {
        if (!Lesser.ready(player, MEAL)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        s.cooking.mealAt = Lesser.now(player);
        s.busyUntil = s.cooking.mealAt + BITES[BITES.length - 1] + 1;
        Lesser.animate(player, "kuku_meal");
        ItemStack food = dish(KukuMenu.pick(ThreadLocalRandom.current()), 1);
        fx(player, MEAL_FX, 0, NoroMoves.hands(player), Vec3.f_82478_, Item.m_41393_(food.m_41720_()), 1.0, BITES[BITES.length - 1] + 14);
        Lesser.sound(player, player.m_20182_(), KukuSounds.POP, 1.0F, 1.0F);
        Lesser.cool(player, MEAL, MEAL_REST);
    }

    private static void bite(ServerPlayer player, int k) {
        player.m_36324_().m_38707_(BITE_FOOD[k], MEAL_SATURATION);
        Lesser.sound(player, player.m_146892_(), k == BITES.length - 1 ? KukuSounds.GULP : KukuSounds.BITE, 1.0F, 1.0F);
    }

    // ------------------------------------------------------------------------------------------------------------ C: Quick Feast

    static void feast(ServerPlayer player) {
        if (!Lesser.ready(player, FEAST)) {
            return;
        }
        Lesser.State s = Lesser.state(player);
        Cooking c = s.cooking;
        c.feastAt = Lesser.now(player);
        s.busyUntil = c.feastAt + 20;
        c.way = Lesser.flat(player);
        // never through a wall: this side of it, with room for the dome
        Vec3 from = player.m_20182_().m_82520_(0.0, 1.0, 0.0);
        Vec3 wall = Lesser.wall(player, from, from.m_82549_(c.way.m_82490_(FEAST_AHEAD + KukuArt.DOME)));
        double ahead = wall == null ? FEAST_AHEAD : Math.max(0.6, Math.min(FEAST_AHEAD, wall.m_82554_(from) - KukuArt.DOME));
        Vec3 at = player.m_20182_().m_82549_(c.way.m_82490_(ahead));
        Vec3 ground = ItoMoves.ground((ServerLevel) player.m_9236_(), at, 1.5, 4.0);
        c.table = ground == null ? at : ground;
        c.level = (ServerLevel) player.m_9236_();
        Lesser.animate(player, "kuku_feast");
        fx(player, FEAST_FX, 0, c.table, c.way, 0, 1.0, KukuArt.serving());
        Lesser.sound(player, c.table, KukuSounds.DROP, 1.0F, 1.0F);
        Lesser.cool(player, FEAST, FEAST_REST);
    }

    /** Everybody within {@code reach} of the table hit and thrown away from it. */
    private static void around(ServerPlayer player, Cooking c, double reach, float damage, double out, double up, boolean heavy) {
        for (LivingEntity body : PikaMoves.foes(player, c.table.m_82520_(0.0, 0.9, 0.0), reach)) {
            Vec3 off = body.m_20182_().m_82546_(c.table);
            Vec3 flat = new Vec3(off.f_82479_, 0.0, off.f_82481_);
            flat = flat.m_82556_() < 0.01 ? c.way : flat.m_82541_();
            Lesser.hit(player, body, damage, flat.m_82490_(out).m_82520_(0.0, up, 0.0), heavy);
        }
    }

    private static void landed(ServerPlayer player, Cooking c) {
        around(player, c, DOME_REACH, DOME_DAMAGE, 0.55, 0.2, true);
        Lesser.shake(player, c.table, 10.0, 0.35F, 6);
        Lesser.sound(player, c.table, KukuSounds.DOME, 1.0F, 1.0F);
    }

    private static void opened(ServerPlayer player, Cooking c) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        around(player, c, STEAM_REACH, STEAM_DAMAGE, 0.95, 0.4, true);
        ConquerorAura.exploded(player, level, c.table.m_82520_(0.0, 0.8, 0.0), STEAM_REACH);
        Lesser.shake(player, c.table, 14.0, 0.5F, 8);
        Lesser.sound(player, c.table, KukuSounds.FEAST, 1.0F, 1.0F);
        Random random = ThreadLocalRandom.current();
        List<String> spread = KukuMenu.spread(random, FEAST_DISHES);
        for (int i = 0; i < spread.size(); i++) {
            double a = Math.PI * 2.0 * (i + 0.3 * random.nextDouble()) / spread.size();
            Vec3 out = new Vec3(Math.cos(a), 0.0, Math.sin(a));
            lay(level, dish(spread.get(i), 1 + random.nextInt(FEAST_EACH)), c.table.m_82549_(out.m_82490_(0.45)).m_82520_(0.0, 0.45, 0.0),
                out.m_82490_(0.045 + 0.02 * random.nextDouble()).m_82520_(0.0, 0.3 + 0.08 * random.nextDouble(), 0.0));
        }
    }

    // ------------------------------------------------------------------------------------------------------------ every tick

    static void tick(ServerPlayer player, Lesser.State s, long now) {
        Cooking c = s.cooking;
        if (c.tossAt >= 0 && now >= c.tossAt + TOSS) {
            c.tossAt = -1;
            toss(player);
        }
        if (c.flareAt >= 0 && now >= c.flareAt + FLARE_FROM) {
            if (now > c.flareAt + FLARE_UNTIL) {
                c.flareAt = -1;
                c.seared.clear();
            } else {
                flare(player, c);
            }
        }
        if (c.mealAt >= 0) {
            for (int k = 0; k < BITES.length; k++) {
                if (now == c.mealAt + BITES[k]) {
                    bite(player, k);
                }
            }
            if (now >= c.mealAt + BITES[BITES.length - 1]) {
                c.mealAt = -1;
            }
        }
        if (c.feastAt >= 0 && c.level != player.m_9236_()) {
            c.feastAt = -1; // gone to another world with the table still being laid
        }
        if (c.feastAt >= 0) {
            if (now == c.feastAt + KukuArt.FALL) {
                landed(player, c);
            } else if (now >= c.feastAt + KukuArt.FALL + KukuArt.SHUT) {
                c.feastAt = -1;
                opened(player, c);
            }
        }
    }

    @Override
    public void tick(ServerPlayer player) {
        Lesser.tick(player, this);
    }

    @Override
    public void removed(ServerPlayer player) {
        Lesser.forget(player);
    }

    @Override
    public void reset() {
        Lesser.clear();
    }
}
