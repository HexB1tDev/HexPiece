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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.fleet.Stowed;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Keeps;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.RuinLoot;
import com.hexhaki.piece.treasure.Shares;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The chests and barrels of the old world: each player finds their own things in them, whoever came first. The block keeps them itself, a share
 * a player, drawn the first time they open it and again a long while after they emptied it (treasure/Shares). Such a chest is everyone's, so
 * nothing breaks it (server/Seals); one that still holds what was put in by hand opens as any other until that is out. Those set before are
 * made so as somebody comes near.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class RuinChests {
    private static final String DATA = "hexpiece_ruin_chests";
    /** The mark on the block, and in it: the find it lies in, whether it is a chest, the players' shares. */
    private static final String MARK = "hexpiece_keeps";
    private static final int SLOTS = 27;
    private static final double REACH = 8.0;
    private static final double NEAR = 160.0;
    private static final long LOOK = 40L;
    /** One whose ground is not all there after this long lets another go first (ticks). */
    private static final long PATIENCE = 600L;

    /** The finds whose chests have all been made so. */
    static final class Saved extends WorldData {
        final Set<String> done = new HashSet<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            for (String one : unpaged(tag, "Done").split(";")) {
                if (!one.isEmpty()) {
                    saved.done.add(one);
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            paged(tag, "Done", String.join(";", this.done));
            return tag;
        }
    }

    /** A find being gone through: where its chests and barrels were set. */
    private record Job(String key, OldWorld.Site site, CompletableFuture<List<int[]>> found, long since) {
    }

    private static final List<Job> JOB = WorldMemory.of(new ArrayList<>());
    private static final Map<String, Long> LATER = WorldMemory.of(new HashMap<>());

    private RuinChests() {
    }

    private static Saved saved(ServerLevel level) {
        return level.m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    // ------------------------------------------------------------------------------------------------------------- made so
    /** The chest or barrel at {@code at}, of {@code find}, is everyone's from now on. */
    static void keep(ServerLevel level, BlockPos at, Find find) {
        BlockEntity store = level.m_7702_(at);
        Block block = level.m_8055_(at).m_60734_();
        if (!(store instanceof Container) || !stores(block) || store.getPersistentData().m_128441_(MARK)) {
            return;
        }
        CompoundTag mark = new CompoundTag();
        mark.m_128359_("Find", find.name());
        mark.m_128379_("Chest", block == chest());
        store.getPersistentData().m_128365_(MARK, mark);
        store.m_6596_();
    }

    /** It is a chest like any other again: the find it lay in goes. */
    static void free(Object store) {
        if (store instanceof BlockEntity one && one.getPersistentData().m_128441_(MARK)) {
            one.getPersistentData().m_128473_(MARK);
            one.m_6596_();
        }
    }

    /** What anybody has left in the chests and barrels of {@code chunk} below {@code y} is gone: each player's next share is drawn anew, after the same rest. */
    static void wiped(net.minecraft.world.level.chunk.LevelChunk chunk, int y) {
        if (chunk == null) {
            return;
        }
        for (Map.Entry<BlockPos, BlockEntity> one : List.copyOf(chunk.m_62954_().entrySet())) {
            BlockEntity store = one.getValue();
            if (one.getKey().m_123342_() >= y || !everyones(store)) {
                continue;
            }
            CompoundTag mark = store.getPersistentData().m_128469_(MARK);
            for (String who : List.copyOf(mark.m_128431_())) {
                if (who.length() == 36) { // a player's own
                    CompoundTag mine = mark.m_128469_(who);
                    mine.m_128473_("Items");
                    mark.m_128365_(who, mine);
                }
            }
            store.getPersistentData().m_128365_(MARK, mark);
            store.m_6596_();
        }
    }

    /** Whether {@code store} is one of a find's that everybody has something of their own in. */
    static boolean everyones(BlockEntity store) {
        return store.getPersistentData().m_128441_(MARK);
    }

    /** Whether {@code store} is a chest or a barrel with something still to be found in it by {@code p}. */
    static boolean waits(BlockEntity store, ServerPlayer p, long now) {
        if (!(store instanceof Container)) {
            return false;
        }
        CompoundTag data = store.getPersistentData();
        if (!data.m_128441_(MARK)) {
            return Stores.unseen(store);
        }
        CompoundTag mark = data.m_128469_(MARK);
        CompoundTag mine = mark.m_128469_(p.m_20148_().toString());
        return Shares.left(mine.m_128441_("At") ? mine.m_128454_("At") : null, now, Find.valueOf(mark.m_128461_("Find")).vault() ? Shares.REST : Shares.RUIN) <= 0L;
    }

    private static Block chest() {
        return RuinServer.state("minecraft:chest").m_60734_();
    }

    private static boolean stores(Block block) {
        return block == chest() || block == RuinServer.state("minecraft:barrel").m_60734_();
    }

    /** The mark on what stands at {@code at}, or null: it is nobody's concern. */
    private static CompoundTag mark(Level level, BlockPos at, BlockState is) {
        if (!stores(is.m_60734_())) {
            return null;
        }
        BlockEntity store = level.m_7702_(at);
        return store == null || !store.getPersistentData().m_128441_(MARK) ? null : store.getPersistentData().m_128469_(MARK);
    }

    /** Whether the block at {@code at} is everyone's and may not become {@code to} (server/Seals: asked before every change). */
    static boolean holds(ServerLevel level, BlockPos at, BlockState to) {
        if (level.m_46472_() != Level.f_46428_) {
            return false;
        }
        BlockState is = level.m_8055_(at);
        return is.m_60734_() != to.m_60734_() && mark(level, at, is) != null;
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || level.m_46472_() != Level.f_46428_ || level.m_46467_() % LOOK != 29L) {
            return;
        }
        long now = level.m_46467_();
        try {
            if (JOB.isEmpty()) {
                next(level, now);
            } else if (JOB.get(0).found.isDone() && step(level, JOB.get(0), now)) {
                JOB.clear();
            }
        } catch (RuntimeException failure) {
            JOB.clear();
            Guard.failed(failure, "RuinChests: what each player finds of their own");
        }
    }

    private static void next(ServerLevel level, long now) {
        Saved saved = saved(level);
        for (ServerPlayer p : level.m_6907_()) {
            for (RuinServer.Standing s : RuinServer.standing(level, p.m_20185_(), p.m_20189_(), NEAR)) {
                String key = RuinServer.key(s.island(), s.site().find);
                Long until = LATER.get(key);
                if (!saved.done.contains(key) && (until == null || now >= until || until - now > PATIENCE)) {
                    OldWorld.Site site = s.site();
                    JOB.add(new Job(key, site, RuinServer.aside(() -> Keeps.of(site), "a find's chests"), now));
                    return;
                }
            }
        }
    }

    /** Whether {@code job} is over, done or put off. */
    private static boolean step(ServerLevel level, Job job, long now) {
        List<int[]> cells = job.found.join();
        if (cells == null || now - job.since > PATIENCE) {
            LATER.put(job.key, now + PATIENCE);
            return true;
        }
        for (int[] c : cells) {
            if (!RuinServer.ready(level, c[0] >> 4, c[2] >> 4)) {
                return false;
            }
        }
        for (int[] c : cells) {
            keep(level, new BlockPos(c[0], c[1], c[2]), job.site.find);
        }
        Saved saved = saved(level);
        saved.done.add(job.key);
        saved.m_77762_();
        return true;
    }

    // ------------------------------------------------------------------------------------------------------------- opened
    /** One player's things in one chest, kept in the block as they are taken. */
    private static final class Box extends SimpleContainer {
        private final ServerLevel level;
        private final BlockPos at;
        private final BlockEntity store;
        private boolean filled;

        Box(ServerLevel level, BlockPos at, BlockEntity store) {
            super(SLOTS);
            this.level = level;
            this.at = at;
            this.store = store;
        }

        boolean empty() {
            for (int k = 0; k < SLOTS; k++) {
                if (!this.m_8020_(k).m_41619_()) {
                    return false;
                }
            }
            return true;
        }

        private boolean stands() {
            return this.level.m_7702_(this.at) == this.store && this.store.getPersistentData().m_128441_(MARK);
        }

        void write(CompoundTag into) {
            ListTag items = new ListTag();
            for (int k = 0; k < SLOTS; k++) {
                if (!this.m_8020_(k).m_41619_()) {
                    CompoundTag one = this.m_8020_(k).m_41739_(new CompoundTag());
                    one.m_128405_("Slot", k);
                    items.add(one);
                }
            }
            into.m_128365_("Items", items);
        }

        @Override
        public boolean m_6542_(Player player) {
            return this.stands() && player.m_20275_(this.at.m_123341_() + 0.5, this.at.m_123342_() + 0.5, this.at.m_123343_() + 0.5) <= REACH * REACH;
        }

        @Override
        public void m_5785_(Player player) {
            lid(this.level, this.at, false);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void uses(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer p) || !(event.getLevel() instanceof ServerLevel level) || p.m_5833_()
            || p.m_6047_() && !p.m_21120_(event.getHand()).m_41619_()) {
            return;
        }
        try {
            BlockPos at = event.getPos();
            CompoundTag mark = mark(level, at, level.m_8055_(at));
            if (mark == null || !bare(level.m_7702_(at))) {
                return;
            }
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getHand() == InteractionHand.MAIN_HAND) {
                open(level, at, level.m_7702_(at), mark, p);
            }
        } catch (RuntimeException failure) {
            Guard.failed(failure, "RuinChests: a chest opened");
        }
    }

    /** Whether nothing was put into the block itself. */
    private static boolean bare(BlockEntity store) {
        if (store instanceof Container in) {
            for (int k = 0; k < in.m_6643_(); k++) {
                if (!in.m_8020_(k).m_41619_()) {
                    return false;
                }
            }
        }
        return true;
    }

    private static void open(ServerLevel level, BlockPos at, BlockEntity store, CompoundTag mark, ServerPlayer p) {
        Find find = Find.valueOf(mark.m_128461_("Find"));
        String who = p.m_20148_().toString();
        CompoundTag mine = mark.m_128469_(who);
        Box box = new Box(level, at, store);
        ListTag items = mine.m_128437_("Items", 10);
        for (int k = 0; k < items.size(); k++) {
            box.m_6836_(items.m_128728_(k).m_128451_("Slot") % SLOTS, ItemStack.m_41712_(items.m_128728_(k)));
        }
        long now = level.m_46467_();
        if (box.empty()) {
            long left = Shares.left(mine.m_128441_("At") ? mine.m_128454_("At") : null, now, find.vault() ? Shares.REST : Shares.RUIN);
            if (left > 0L) {
                Say.hint(p, Say.Look.TREASURE, "You have had what lay here for you. There is more in " + Shares.told(left) + ".");
                return;
            }
            RandomSource random = level.m_213780_();
            List<ItemStack> in = FloatingCrate.stacks(mark.m_128471_("Chest") ? RuinLoot.chest(find, random::m_188503_) : RuinLoot.barrel(random::m_188503_));
            Stowed.into(box, in, random::m_188503_);
            mine.m_128356_("At", now);
            Quests.post(p, com.hexhaki.piece.quest.Deed.LOOT, find.key(), 1);
        }
        keep(box, mark, who, mine);
        box.m_19164_(changed -> keep(box, mark, who, mine));
        if (p.m_5893_(new SimpleMenuProvider((window, inventory, by) -> ChestMenu.m_39237_(window, inventory, box), Component.m_237113_(find.label))).isPresent()) {
            lid(level, at, true);
        }
    }

    /** What is in {@code box} now is what {@code who} has in the block. */
    private static void keep(Box box, CompoundTag mark, String who, CompoundTag mine) {
        if (box.stands()) {
            box.write(mine);
            mark.m_128365_(who, mine);
            box.store.getPersistentData().m_128365_(MARK, mark);
            box.store.m_6596_();
        }
    }

    /** Its lid goes up or down, with its sound. */
    static void lid(ServerLevel level, BlockPos at, boolean up) {
        BlockState is = level.m_8055_(at);
        if (!stores(is.m_60734_())) {
            return;
        }
        boolean chest = is.m_60734_() == chest();
        if (chest) {
            level.m_7696_(at, is.m_60734_(), 1, up ? 1 : 0);
        } else {
            level.m_7731_(at, RuinServer.with(is, "open", String.valueOf(up)), 3);
        }
        level.m_6263_(null, at.m_123341_() + 0.5, at.m_123342_() + 0.5, at.m_123343_() + 0.5,
            SoundEvent.m_262824_(new ResourceLocation("minecraft", "block." + (chest ? "chest" : "barrel") + (up ? ".open" : ".close"))),
            SoundSource.BLOCKS, 0.5F, 0.9F + level.m_213780_().m_188501_() * 0.1F);
    }

    // ------------------------------------------------------------------------------------------------------------- not to be broken
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void broken(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getPlayer() instanceof ServerPlayer p) || mark(level, event.getPos(), level.m_8055_(event.getPos())) == null) {
            return;
        }
        if (p.m_7500_() && p.m_6047_()) {
            free(level.m_7702_(event.getPos())); // an operator who means it
            return;
        }
        event.setCanceled(true);
        Say.hint(p, Say.Look.TREASURE, "Everyone finds something of their own in it. Open it.");
    }
}
