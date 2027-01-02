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

import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitItem;
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLedger;
import com.hexhaki.piece.treasure.BuriedChest;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.treasure.TreasureMapItem;
import com.hexhaki.piece.treasure.TreasureRules;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The treasure maps' and the world's Devil Fruits' server: one of each fruit in a world, each found by a treasure map.
 * <ul>
 *   <li>The world's ledger of its fruits (treasure/FruitLedger) is kept in the overworld's saved data ({@link #DATA}), and sent to every
 *       player as they join and after every change (network/S2CLedger: their client refuses a hollow bite on its side too).</li>
 *   <li>A bite (a fruit's use starting, both sides) of a world-spawned fruit that is not the world's one is refused; a free fruit is
 *       claimed. 5.8.7: a fruit from the creative menu or a command (no token) is never refused.
 *       A fruit eaten is its eater's; one eaten and not kept (the original tears a second fruit's eater apart) is free again.</li>
 *   <li>The world's one lost (its item burned, despawned, fallen out of the world, eaten by a beast, its chest broken) is free again; so
 *       is a fruit its eater no longer has (looked at about every two seconds, for those online). One a hopper, a cart or an allay takes in
 *       is still the world's one. A fruit someone ate before this ledger is theirs.</li>
 *   <li>A map (treasure/TreasureMapItem) is drawn for a free fruit only ({@link #draw}); its buried chest (treasure/BuriedChest) is put
 *       under its X once a player comes near it, its ground loaded.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TreasureServer {
    /** The ledger's name in the overworld's saved data. */
    public static final String DATA = "hexhaki_fruit_ledger";
    /** Where a fruit item keeps its token (the world's one's, from its chest). */
    public static final String TOKEN = "hexhaki_fruit_token";
    /** How often the eaters are looked at and the buried chests put in (ticks). */
    static final int AUDIT_EVERY = 40;
    static final int PLACE_EVERY = 20;
    /** How near a player must come to an X before its chest is put under it (blocks, flat). */
    public static final double PLACE_NEAR = 96.0;
    /** The ledger's changes so far, and the count each player's client has seen. */
    private static int version;
    private static final Map<UUID, Integer> SENT = WorldMemory.of(new HashMap<>());

    private TreasureServer() {
    }

    /** The world's saved ledger (in the overworld's saved data, read once). */
    static final class Saved extends WorldData {
        final FruitLedger ledger = new FruitLedger();

        Saved() {
            this.ledger.onChange(() -> {
                this.m_77762_();
                version++;
            });
        }

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            for (String key : FruitLedger.keys()) {
                if (tag.m_128441_(key)) {
                    saved.ledger.read(key, tag.m_128461_(key));
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            for (Map.Entry<String, String> line : this.ledger.lines().entrySet()) {
                tag.m_128359_(line.getKey(), line.getValue());
            }
            return tag;
        }
    }

    /** The world's ledger of its devil fruits, from any of its levels. */
    public static FruitLedger ledger(ServerLevel any) {
        return saved(any).ledger;
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** How many players are at the game now, none of them only standing by. */
    private static int playing(ServerLevel any) {
        int n = 0;
        for (ServerPlayer p : any.m_7654_().m_6846_().m_11314_()) {
            n += !p.m_5833_() && Activity.active(p) ? 1 : 0;
        }
        return n;
    }

    /** The ledger's key of the fruit {@code stack} is (an enum fruit's name, the Nika fruit's), or null if it is no fruit. */
    public static String key(ItemStack stack) {
        Item item = stack.m_41720_();
        if (item instanceof FruitItem fruit) {
            return fruit.fruit == null || fruit.fruit == Fruit.NONE ? null : fruit.fruit.name();
        }
        if (item == com.hexhaki.registry.ModItems.NIKA_FRUIT.get()) {
            return FruitLedger.NIKA;
        }
        return null;
    }

    /** The token a fruit item carries (the world's one's, from its chest), or null. */
    public static UUID token(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag != null && tag.m_128403_(TOKEN) ? tag.m_128342_(TOKEN) : null;
    }

    /** The fruit {@code key} as an item carrying {@code token}; empty if the key is no fruit. */
    public static ItemStack fruit(String key, UUID token) {
        Item item = null;
        if (FruitLedger.NIKA.equals(key)) {
            item = com.hexhaki.registry.ModItems.NIKA_FRUIT.get();
        } else {
            for (Fruit fruit : Fruit.values()) {
                if (fruit != Fruit.NONE && fruit.name().equals(key)) {
                    item = com.hexhaki.fruit.Fruits.ITEM.get(fruit).get();
                }
            }
        }
        if (item == null) {
            return ItemStack.f_41583_;
        }
        ItemStack stack = new ItemStack(item, 1);
        if (token != null) {
            CompoundTag tag = new CompoundTag();
            tag.m_128362_(TOKEN, token);
            stack.m_41751_(tag);
        }
        return stack;
    }

    /** Whether {@code player} has the fruit {@code key}'s power. */
    static boolean has(Player player, String key) {
        if (FruitLedger.NIKA.equals(key)) {
            return GearData.hasFruit(player);
        }
        if (Tremor.FRUIT.equals(key) && Tremor.has(player)) {
            return true; // taken out of its eater: it lives in the darkness now
        }
        Fruit fruit = FruitData.fruit(player);
        return fruit != null && fruit != Fruit.NONE && fruit.name().equals(key);
    }

    /** The key of the fruit whose power {@code player} has (the enum's, else the Nika fruit's), or null. */
    static String held(Player player) {
        Fruit fruit = FruitData.fruit(player);
        if (fruit != null && fruit != Fruit.NONE) {
            return fruit.name();
        }
        return GearData.hasFruit(player) ? FruitLedger.NIKA : null;
    }

    /** Why a bite is refused, by where the world's one is. */
    public static String hollow(int state) {
        return switch (state) {
            case FruitLedger.EATEN -> "§7This fruit is hollow: its power already lives in someone. There is only one of each Devil Fruit.";
            case FruitLedger.MAPPED -> "§7This fruit is hollow: the world's one lies buried under a map's X. There is only one of each.";
            default -> "§7This fruit is hollow: the world's one is out there, in someone's hands. There is only one of each.";
        };
    }

    /** A bite starting (both sides: the server's ledger, a client's copy of it): refused unless the fruit is the world's one or free. */
    @SubscribeEvent
    public static void bite(LivingEntityUseItemEvent.Start event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = event.getItem();
        String key = key(stack);
        if (key == null) {
            return;
        }
        Level level = player.m_9236_();
        FruitLedger ledger = level instanceof ServerLevel server ? ledger(server) : FruitLedger.SEEN;
        if (ledger.mayEat(key, token(stack)) != FruitLedger.REFUSE) {
            return;
        }
        event.setCanceled(true);
    }

    /** A fruit eaten (the server): its eater's if they have its power now; else (they were torn apart) it is free again. */
    @SubscribeEvent
    public static void eaten(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        ItemStack stack = event.getItem();
        String key = key(stack);
        if (key == null) {
            return;
        }
        FruitLedger ledger = ledger(player.m_284548_());
        if (has(player, key)) {
            // 5.8.7: a fruit from the creative menu or a command (no token) is the ledger's only while the world has none of it out
            int state = ledger.state(key);
            if (state != FruitLedger.EATEN && (token(stack) != null || state == FruitLedger.FREE)) {
                ledger.eaten(key, player.m_20148_());
            }
        } else {
            UUID token = token(stack);
            if (token != null) {
                ledger.release(key, token);
            }
        }
    }

    /**
     * A fruit eaten by {@code eater} (called by the fruits' own items as they are eaten, before their stack shrinks): one a beast ate (a fox
     * eats what it picks up) is no one's power, so the world's one is free again. A player's is {@link #eaten}'s.
     */
    public static void bitten(ItemStack stack, Level level, net.minecraft.world.entity.LivingEntity eater) {
        if (level instanceof ServerLevel server && !(eater instanceof Player)) {
            lost(server, stack);
        }
    }

    /** Whether {@code item}, just discarded or killed, is gone for good, not taken into something (TreasureRules.gone). */
    static boolean destroyed(ServerLevel level, ItemEntity item, boolean killed) {
        CompoundTag tag = item.m_20240_(new CompoundTag());
        int life = tag.m_128441_("Lifespan") ? tag.m_128451_("Lifespan") : TreasureRules.ITEM_LIFE;
        return TreasureRules.gone(killed, tag.m_128451_("Health"), tag.m_128451_("Age"), life, item.m_20186_(), level.m_141937_());
    }

    /**
     * Something leaving the world for good (killed or discarded, not unloaded nor gone to another level): the world's one fruit as an item
     * (burned, despawned, fallen out of the world; not picked up, not taken in by a hopper: {@link #destroyed}) or a map to an unfound chest
     * ({@link #lost}), or a buried chest not yet opened, frees its fruit.
     */
    @SubscribeEvent
    public static void gone(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        Entity entity = event.getEntity();
        Entity.RemovalReason why = entity.m_146911_();
        if (why != Entity.RemovalReason.KILLED && why != Entity.RemovalReason.DISCARDED) {
            return;
        }
        if (entity instanceof ItemEntity item) {
            ItemStack stack = item.m_32055_();
            if (!stack.m_41619_() && tracked(stack) && destroyed(level, item, why == Entity.RemovalReason.KILLED)) {
                lost(level, stack);
            }
        } else if (entity instanceof BuriedChest chest && !chest.opened() && chest.token() != null) {
            ledger(level).release(chest.key(), chest.token());
        } else if (entity instanceof com.hexhaki.piece.fleet.FloatingCrate crate
            && TreasureRules.gone(why == Entity.RemovalReason.KILLED, 1, 0, 1, crate.m_20186_(), level.m_141937_())) {
            // killed or fallen out of the world (caught, it is discarded with its stores gone into its taker's chest; the sea's taking it:
            // its own tick)
            for (ItemStack stack : crate.provisions()) {
                lost(level, stack);
            }
        }
    }

    /** The fruit of {@code token}, kept uneaten for too long, is to be found under a new X: whoever carries it is told that theirs is hollow. */
    private static void hollowed(ServerLevel level, UUID token) {
        for (ServerPlayer p : level.m_7654_().m_6846_().m_11314_()) {
            for (int k = 0; k < p.m_150109_().m_6643_(); k++) {
                ItemStack stack = p.m_150109_().m_8020_(k);
                if (!stack.m_41619_() && token.equals(token(stack))) {
                    Say.to(p, Say.Look.TREASURE, stack.m_41786_().getString(), "was kept uneaten for too long: the sea took it back, and yours is hollow");
                }
            }
        }
    }

    /** Whether {@code stack} may hold a fruit of the ledger's: a fruit with its token, a map, a ship's chest. */
    static boolean tracked(ItemStack stack) {
        Item item = stack.m_41720_();
        return token(stack) != null || item instanceof TreasureMapItem || item instanceof com.hexhaki.piece.fleet.ShipCrateItem;
    }

    /**
     * {@code stack} gone from the world for good: the world's one fruit is free again; a map whose chest is still unfound frees its fruit
     * (its chest, if buried, is empty from now on); a sunk ship's chest, whatever it holds.
     */
    public static void lost(ServerLevel level, ItemStack stack) {
        if (stack == null || stack.m_41619_()) {
            return;
        }
        String key = key(stack);
        UUID token = token(stack);
        if (key != null && token != null) {
            ledger(level).release(key, token);
            return;
        }
        Object[] buried = TreasureMapItem.buried(stack);
        if (buried != null) {
            ledger(level).abandon((String) buried[0], (UUID) buried[1]);
            return;
        }
        if (stack.m_41720_() instanceof com.hexhaki.piece.fleet.ShipCrateItem) {
            for (ItemStack inside : com.hexhaki.piece.fleet.ShipCrateItem.contents(stack)) {
                lost(level, inside);
            }
        }
    }

    @SubscribeEvent
    public static void left(PlayerEvent.PlayerLoggedOutEvent event) {
        SENT.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) {
            return;
        }
        long now = level.m_46467_();
        if (now % 10L == 0L) {
            send(level);
        }
        if (now % AUDIT_EVERY == 0L) {
            audit(level);
            if (level.m_46472_() == Level.f_46428_ && playing(level) > 0 && ledger(level).passes(AUDIT_EVERY)) {
                saved(level).m_77762_(); // (kept with the world; nothing a player's client has to hear of)
            }
        }
        if (now % PLACE_EVERY == 0L && level.m_46472_() == Level.f_46428_) {
            place(level);
        }
    }

    /** The ledger to each of the level's players whose client has not seen its latest. */
    static void send(ServerLevel level) {
        S2CLedger message = null;
        for (ServerPlayer player : level.m_6907_()) {
            Integer seen = SENT.get(player.m_20148_());
            if (seen != null && seen == version) {
                continue;
            }
            if (message == null) {
                message = new S2CLedger(ledger(level).lines());
            }
            PieceNetwork.sendTo(player, message);
            SENT.put(player.m_20148_(), version);
        }
    }

    /** The level's players' fruits: one eaten before the ledger is claimed, one its eater no longer has is free again. */
    static void audit(ServerLevel level) {
        if (level.m_6907_().isEmpty()) {
            return;
        }
        FruitLedger ledger = ledger(level);
        for (ServerPlayer player : level.m_6907_()) {
            UUID id = player.m_20148_();
            for (Map.Entry<String, UUID> eaten : ledger.eaters().entrySet()) {
                if (id.equals(eaten.getValue()) && !has(player, eaten.getKey())) {
                    ledger.lost(eaten.getKey(), id);
                }
            }
            String mine = held(player);
            if (mine != null) {
                ledger.claim(mine, id);
            }
            if (Tremor.has(player)) {
                ledger.claim(Tremor.FRUIT, id);
            }
        }
    }

    /** The buried chests not yet in the world put under their X, each once a player is near it and its ground is loaded. */
    static void place(ServerLevel level) {
        FruitLedger ledger = ledger(level);
        for (String key : ledger.unplaced()) {
            FruitLedger.Entry e = ledger.entry(key);
            if (!near(level, e.x() + 0.5, e.z() + 0.5)) {
                continue;
            }
            BlockPos at = new BlockPos(e.x(), 64, e.z()); // in the build height: isLoaded says no outside it
            if (!Loaded.at(level, at)) {
                continue;
            }
            int top = TownWorks.footing(level, e.x(), e.z(), TownGrowth.footing(level, e.x(), e.z(), Loaded.height(level, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, e.x(), e.z())));
            BuriedChest chest = BuriedChest.bury(level, key, e.token(), FruitLedger.rank(key), e.x() + 0.5, top - BuriedChest.DEPTH, e.z() + 0.5);
            if (chest != null) {
                ledger.placed(key);
            }
        }
    }

    static boolean near(ServerLevel level, double x, double z) {
        for (ServerPlayer player : level.m_6907_()) {
            double dx = player.m_20185_() - x;
            double dz = player.m_20189_() - z;
            if (dx * dx + dz * dz < PLACE_NEAR * PLACE_NEAR) {
                return true;
            }
        }
        return false;
    }

    /**
     * A treasure map drawn for a ship of {@code tier} sunk at (x, z), or a blank map of {@code rank} inked where it is read (tier 0): a
     * free fruit of that rank (none left there, the rank below's), its X on an island about (x, z), its chest to be buried there. Null if
     * no fruit is free or no island about has dry ground (no map). The map's rank is its fruit's.
     */
    public static ItemStack draw(ServerLevel level, double x, double z, int rank, RandomSource random) {
        if (level.m_46472_() != Level.f_46428_) {
            return null;
        }
        FruitLedger ledger = ledger(level);
        String key = ledger.pick(rank, playing(level) > 1, random::m_188503_);
        if (key == null) {
            return null;
        }
        double[][] at = TreasureRules.place(x, z, level.m_7328_(), random::m_188503_);
        for (int k = 0; k < 12 && at != null && RuinServer.covers(level, at[1][0] + 0.5, at[1][1] + 0.5); k++) {
            at = TreasureRules.place(x, z, level.m_7328_(), random::m_188503_); // not under what the old world left
        }
        if (at == null) {
            return null;
        }
        UUID token = new UUID(random.m_188505_(), random.m_188505_());
        int tx = (int) at[1][0];
        int tz = (int) at[1][1];
        UUID kept = ledger.state(key) == FruitLedger.ITEM ? ledger.entry(key).token() : null;
        if (!ledger.map(key, token, tx, tz)) {
            return null;
        }
        if (kept != null) {
            hollowed(level, kept);
        }
        return TreasureMapItem.marked(FruitLedger.rank(key), at[0], tx, tz, key, token);
    }
}
