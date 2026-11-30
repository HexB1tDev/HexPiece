package com.hexhaki.piece.ship;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CShipEvent;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * 4.4.0 (the owner, of 4.3.8's "building on her or opening chests at sea": "fucking fix it"): her blocks built, broken and used while
 * she sails. Her blocks are not in the world, so the game's own building and using cannot reach them: everything is done here on her
 * grid (in her frame), and the whole grid sent again to everyone who sees her.
 *
 * <p>Breaking: a player starts on a block of hers (network/C2SShip START_BREAK), the client counts the progress (the game's own
 * BlockState.getDestroyProgress, the "not on the ground" and "under water" slowdowns taken out: a rider stands on her, not on the
 * world) and says when it is done (BREAK); here the time it took is checked, her block's loot dropped (Block.getDrops with its block
 * entity, a container's contents), the block's break shown and heard (levelEvent 2001). Her helm never (dock her first). Everyone who
 * sees her is told the cracks' stage (S2CShipEvent BREAKING).
 *
 * <p>Using (network/C2SShipUse: her block, its face, the point used, in her frame): not sneaking (or with nothing in the hand), a block
 * of hers is used if it can be: doors, trapdoors and fence gates open and shut (a door's other half with it; iron ones only by redstone,
 * as in the game), levers flip, chests (a double chest whole), trapped chests and barrels open (their items kept per block while she
 * sails, saved into her block entity's data on every change: docked, they are the world's chest's), ender chests open one's own,
 * crafting tables craft. Otherwise a block in either hand is placed against the face used.
 */
public final class ShipEdit {
    private ShipEdit() {
    }

    /** How far from one's eyes a block of hers can be broken or used (blocks: the game's reach and a little). */
    static final double REACH = 6.0;
    /** The least share of the time a block takes to break before it may (lag, a slow tick). */
    static final double LEAST_TIME = 0.4;

    /** Who is breaking which of her blocks: by player id. */
    static final Map<Integer, Breaking> BREAKING = new HashMap<>();

    static final class Breaking {
        final int ship;
        final int cell;
        final long start;
        final float perTick;
        int told = -1;

        Breaking(int ship, int cell, long start, float perTick) {
            this.ship = ship;
            this.cell = cell;
            this.start = start;
            this.perTick = perTick;
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ her grid

    /**
     * A cell of hers (in her grid's present frame) set to {@code state} (air or null: taken out). Her grid grows if the cell is outside
     * it; {@code moved} gets how far her old cells moved (added to it). False if she would be too big (nothing changes).
     */
    static boolean set(ShipEntity ship, int x, int y, int z, BlockState state, int[] moved) {
        ShipGrid g = ship.grid;
        boolean clear = state == null || state.m_60795_();
        boolean inside = g.inside(x, y, z);
        if (clear && !inside) {
            return true;
        }
        int[] size = {g.sx, g.sy, g.sz, 0, 0, 0};
        int[] cells = inside ? g.cells.clone() : g.grownTo(x, y, z, size);
        if ((long) size[0] * size[1] * size[2] > ShipBlocks.MOST_CELLS) {
            return false;
        }
        int ox = size[3];
        int oy = size[4];
        int oz = size[5];
        int i = (x + ox) + size[0] * ((z + oz) + size[2] * (y + oy));
        if (!clear && cells[i] == 0 && g.blocks() >= ShipBlocks.MOST) {
            return false;
        }
        BlockState before = ship.palette[cells[i]];
        BlockState[] palette = ship.palette;
        int p = 0;
        if (!clear) {
            p = -1;
            for (int k = 1; k < palette.length; k++) {
                if (palette[k] == state) {
                    p = k;
                    break;
                }
            }
            if (p < 0) {
                palette = java.util.Arrays.copyOf(palette, palette.length + 1);
                palette[palette.length - 1] = state;
                p = palette.length - 1;
            }
        }
        cells[i] = p;
        ShipGrid ng = ShipAssembly.grid(ship.m_9236_(), size[0], size[1], size[2], cells, palette);
        ship.regrid(ng, palette, ox, oy, oz);
        if (clear || before.m_60734_() != state.m_60734_()) {
            ship.blockEntities.remove(i);
            SimpleContainer gone = ship.containers.remove(i);
            if (gone != null) {
                for (int k = 0; k < gone.m_6643_(); k++) {
                    gone.m_6836_(k, ItemStack.f_41583_); // whoever still looks into it sees it empty (its items dropped or moved)
                }
            }
        }
        moved[0] += ox;
        moved[1] += oy;
        moved[2] += oz;
        return true;
    }

    /**
     * 4.4.3: many of her blocks taken out at once (an explosion): one new grid; what her containers there held spilled into the world
     * where they were (it floats), their block entities gone; everyone who sees her told. Never her helm.
     */
    static void clear(ServerLevel level, ShipEntity ship, java.util.Collection<Integer> cells) {
        ShipGrid g = ship.grid;
        int[] after = g.cells.clone();
        for (int cell : cells) {
            if (cell < 0 || cell >= after.length || cell == ship.helmCell || after[cell] == 0) {
                continue;
            }
            BlockPos at = ship.cellBlock(cell);
            SimpleContainer open = ship.containers.remove(cell);
            CompoundTag tag = ship.blockEntities.remove(cell);
            if (open != null) {
                for (int k = 0; k < open.m_6643_(); k++) {
                    ItemStack stack = open.m_8020_(k);
                    if (!stack.m_41619_()) {
                        Block.m_49840_(level, at, stack);
                    }
                    open.m_6836_(k, ItemStack.f_41583_);
                }
            } else if (tag != null && tag.m_128441_("Items")) {
                NonNullList<ItemStack> items = NonNullList.m_122780_(54, ItemStack.f_41583_);
                ContainerHelper.m_18980_(tag, items);
                List<ItemStack> list = items;
                for (ItemStack stack : list) {
                    if (!stack.m_41619_()) {
                        Block.m_49840_(level, at, stack);
                    }
                }
            }
            level.m_46796_(2001, at, Block.m_49956_(ship.palette[after[cell]]));
            after[cell] = 0;
        }
        ShipGrid ng = ShipAssembly.grid(level, g.sx, g.sy, g.sz, after, ship.palette);
        ship.regrid(ng, ship.palette, 0, 0, 0);
        resend(ship, new int[] {0, 0, 0});
    }

    /** Her block at a cell (air outside her). */
    static BlockState at(ShipEntity ship, int x, int y, int z) {
        return ship.grid.inside(x, y, z) ? ship.palette[ship.grid.cells[ship.grid.index(x, y, z)]] : Blocks.f_50016_.m_49966_();
    }

    /** Her whole grid to everyone who sees her (her old cells moved by {@code moved} in it). */
    static void resend(ShipEntity ship, int[] moved) {
        if (ship.grid.blocks() == 0) {
            ship.m_146870_(); // nothing left of her
            return;
        }
        PieceNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> ship), ShipServer.gridMessage(ship, moved[0], moved[1], moved[2]));
    }

    static int cx(ShipGrid g, int cell) {
        return cell % g.sx;
    }

    static int cy(ShipGrid g, int cell) {
        return cell / (g.sx * g.sz);
    }

    static int cz(ShipGrid g, int cell) {
        return (cell / g.sx) % g.sz;
    }

    /** Whether one's eyes reach a point of hers (her frame). */
    static boolean reaches(ServerPlayer player, ShipEntity ship, double lx, double ly, double lz) {
        double[] eye = new double[3];
        ship.physics.toLocal(player.m_20185_(), player.m_20186_() + player.m_20192_(), player.m_20189_(), eye);
        double dx = eye[0] - lx;
        double dy = eye[1] - ly;
        double dz = eye[2] - lz;
        return dx * dx + dy * dy + dz * dz <= REACH * REACH;
    }

    static String path(Block block) {
        ResourceLocation key = ForgeRegistries.BLOCKS.getKey(block);
        return key == null ? "" : key.m_135815_();
    }

    // ------------------------------------------------------------------------------------------------------------------ breaking

    /** How much of a block one breaks a tick, as if standing on the ground out of the water (the game's own, its two slowdowns out). */
    public static float perTick(net.minecraft.world.entity.player.Player player, BlockState state, net.minecraft.world.level.Level level, BlockPos at) {
        float f = state.m_60625_(player, level, at);
        if (!player.m_20096_()) {
            f *= 5.0F;
        }
        if (player.m_204029_(net.minecraft.tags.FluidTags.f_13131_)) {
            f *= 5.0F;
        }
        return f;
    }

    static void start(ServerPlayer player, ShipEntity ship, int cell) {
        if (cell < 0 || cell >= ship.grid.cells.length || ship.grid.cells[cell] == 0 || cell == ship.helmCell) {
            return;
        }
        stop(player);
        BlockState state = ship.state(cell);
        BREAKING.put(player.m_19879_(), new Breaking(ship.m_19879_(), cell, player.m_9236_().m_46467_(),
            perTick(player, state, player.m_9236_(), ship.cellBlock(cell))));
    }

    /** One's breaking left off: its cracks gone for everyone. */
    static void stop(ServerPlayer player) {
        Breaking b = BREAKING.remove(player.m_19879_());
        if (b != null && b.told >= 0 && player.m_9236_().m_6815_(b.ship) instanceof ShipEntity ship) {
            tell(ship, b.cell, -1);
        }
    }

    static void tell(ShipEntity ship, int cell, int stage) {
        PieceNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> ship), new S2CShipEvent(ship.m_19879_(), S2CShipEvent.BREAKING, cell,
            stage));
    }

    /** Each tick of hers: the cracks of every block of hers being broken, told as they grow. */
    static void tick(ShipEntity ship, ServerLevel level) {
        if (BREAKING.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        BREAKING.entrySet().removeIf(e -> {
            Breaking b = e.getValue();
            if (b.ship != ship.m_19879_()) {
                return false;
            }
            if (!(level.m_6815_(e.getKey()) instanceof ServerPlayer) || b.cell >= ship.grid.cells.length || ship.grid.cells[b.cell] == 0) {
                if (b.told >= 0) {
                    tell(ship, b.cell, -1);
                }
                return true;
            }
            int stage = (int) Math.min(9, Math.floor((now - b.start) * b.perTick * 10.0));
            if (stage != b.told) {
                b.told = stage;
                tell(ship, b.cell, stage);
            }
            return false;
        });
    }

    /** A block of hers broken (the client says it is done): checked, dropped, taken out of her. */
    static void finish(ServerPlayer player, ShipEntity ship, int cell) {
        Breaking b = BREAKING.remove(player.m_19879_());
        boolean creative = player.m_7500_();
        ShipGrid g = ship.grid;
        if (b != null && b.told >= 0) {
            tell(ship, b.cell, -1);
        }
        if (cell < 0 || cell >= g.cells.length || g.cells[cell] == 0) {
            return;
        }
        if (cell == ship.helmCell) {
            player.m_5661_(Component.m_237113_("Her helm holds her together: dock her before you take it."), true);
            return;
        }
        if (!creative && (b == null || b.ship != ship.m_19879_() || b.cell != cell || b.perTick <= 0.0F
            || (player.m_9236_().m_46467_() - b.start + 1) * b.perTick < LEAST_TIME)) {
            return;
        }
        if (!reaches(player, ship, cx(g, cell) + 0.5, cy(g, cell) + 0.5, cz(g, cell) + 0.5)) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockState state = ship.state(cell);
        BlockPos at = ship.cellBlock(cell);
        int x = cx(g, cell);
        int y = cy(g, cell);
        int z = cz(g, cell);
        // a door's other half goes with it (its loot is the lower half's)
        int other = 0;
        if (state.m_60734_() instanceof DoorBlock) {
            for (int dy : new int[] {1, -1}) {
                if (g.inside(x, y + dy, z) && at(ship, x, y + dy, z).m_60734_() == state.m_60734_()) {
                    other = dy;
                }
            }
        }
        if (!creative) {
            drop(level, ship, cell, state, at, player);
        }
        com.hexhaki.piece.server.WillDeeds.shipBroken(player, 1); // 4.4.9: the Itsumade's will, "destroying ships"
        level.m_46796_(2001, at, Block.m_49956_(state));
        int[] moved = {0, 0, 0};
        set(ship, x, y, z, null, moved);
        if (other != 0) {
            set(ship, x + moved[0], y + other + moved[1], z + moved[2], null, moved);
        }
        resend(ship, moved);
    }

    /**
     * Her block's loot (and what it held) to the one who broke it: dropped where her block is, it would fall through her deck (nothing
     * of the world's stands on her); what does not fit is dropped at their feet.
     */
    static void drop(ServerLevel level, ShipEntity ship, int cell, BlockState state, BlockPos at, ServerPlayer player) {
        CompoundTag tag = ship.blockEntities.get(cell);
        BlockEntity be = null;
        if (tag != null && tag.m_128441_("id")) {
            try {
                be = BlockEntity.m_155241_(at, state, tag);
            } catch (RuntimeException e) {
                be = null;
            }
        }
        for (ItemStack stack : Block.m_49874_(state, level, at, be, player, player.m_21205_())) {
            give(level, player, stack);
        }
        if (path(state.m_60734_()).contains("shulker_box")) {
            return; // its loot is itself with what it holds
        }
        SimpleContainer open = ship.containers.get(cell);
        if (open != null) {
            for (int k = 0; k < open.m_6643_(); k++) {
                give(level, player, open.m_8020_(k));
            }
        } else if (tag != null && tag.m_128441_("Items")) {
            NonNullList<ItemStack> items = NonNullList.m_122780_(54, ItemStack.f_41583_);
            ContainerHelper.m_18980_(tag, items);
            List<ItemStack> list = items;
            for (ItemStack stack : list) {
                give(level, player, stack);
            }
        }
    }

    /** A stack into one's inventory, or at one's feet if it does not fit. */
    static void give(ServerLevel level, ServerPlayer player, ItemStack stack) {
        if (stack.m_41619_()) {
            return;
        }
        if (!player.m_150109_().m_36054_(stack) && !stack.m_41619_()) {
            Block.m_49840_(level, BlockPos.m_274561_(player.m_20185_(), player.m_20186_(), player.m_20189_()), stack);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ using

    /** A block of hers used (its face, the point used, in her frame). */
    static void use(ServerPlayer player, ShipEntity ship, int cell, int face, float hx, float hy, float hz) {
        ShipGrid g = ship.grid;
        if (cell < 0 || cell >= g.cells.length || g.cells[cell] == 0 || face < 0 || face > 5 || !Float.isFinite(hx + hy + hz)
            || !reaches(player, ship, hx, hy, hz)) {
            return;
        }
        BlockState state = ship.state(cell);
        ItemStack main = player.m_21205_();
        ItemStack off = player.m_21206_();
        boolean sneaking = player.m_6144_();
        if ((!sneaking || main.m_41619_() && off.m_41619_()) && interact(player, ship, cell, state)) {
            return;
        }
        if (main.m_41720_() instanceof BlockItem item) {
            place(player, ship, cell, face, hx, hy, hz, main, InteractionHand.MAIN_HAND, item);
        } else if (off.m_41720_() instanceof BlockItem item) {
            place(player, ship, cell, face, hx, hy, hz, off, InteractionHand.OFF_HAND, item);
        }
    }

    /** Her block used if it can be: true if it was. */
    static boolean interact(ServerPlayer player, ShipEntity ship, int cell, BlockState state) {
        ShipGrid g = ship.grid;
        String path = path(state.m_60734_());
        int x = cx(g, cell);
        int y = cy(g, cell);
        int z = cz(g, cell);
        double[] w = new double[3];
        ship.physics.toWorld(x + 0.5, y + 0.5, z + 0.5, w);
        boolean swings = path.endsWith("_door") || path.endsWith("_trapdoor") || path.endsWith("_fence_gate");
        if (swings && state.m_61138_(BlockStateProperties.f_61446_) && !path.contains("iron")) {
            boolean open = !state.m_61143_(BlockStateProperties.f_61446_);
            int[] moved = {0, 0, 0};
            set(ship, x, y, z, state.m_61124_(BlockStateProperties.f_61446_, open), moved);
            if (state.m_60734_() instanceof DoorBlock) {
                for (int dy : new int[] {1, -1}) {
                    BlockState half = at(ship, x, y + dy, z);
                    if (half.m_60734_() == state.m_60734_() && half.m_61138_(BlockStateProperties.f_61446_)) {
                        set(ship, x, y + dy, z, half.m_61124_(BlockStateProperties.f_61446_, open), moved);
                    }
                }
            }
            String kind = path.endsWith("_trapdoor") ? "trapdoor" : path.endsWith("_door") ? "door" : "gate";
            PieceSounds.playAt(player, w[0], w[1], w[2], "piece.ship." + kind + (open ? "_open" : "_close"), 1.0F, 1.0F);
            resend(ship, moved);
            return true;
        }
        if (path.equals("lever") && state.m_61138_(BlockStateProperties.f_61448_)) {
            boolean on = !state.m_61143_(BlockStateProperties.f_61448_);
            int[] moved = {0, 0, 0};
            set(ship, x, y, z, state.m_61124_(BlockStateProperties.f_61448_, on), moved);
            PieceSounds.playAt(player, w[0], w[1], w[2], "piece.ship.lever", 0.3F, on ? 0.6F : 0.5F);
            resend(ship, moved);
            return true;
        }
        switch (path) {
            case "ender_chest" -> {
                net.minecraft.world.inventory.PlayerEnderChestContainer ender = player.m_36327_();
                open(player, (id, inventory, who) -> ChestMenu.m_39237_(id, inventory, ender), "container.enderchest");
                PieceSounds.playAt(player, w[0], w[1], w[2], "piece.ship.ender", 0.5F, 1.0F);
                return true;
            }
            case "ship_cannon" -> {
                Cannons.fromShip((ServerLevel) player.m_9236_(), player, ship, cell, state);
                return true;
            }
            case "crafting_table" -> {
                open(player, (id, inventory, who) -> new CraftingMenu(id, inventory, ContainerLevelAccess.f_39287_), "container.crafting");
                return true;
            }
            case "barrel" -> {
                Container c = container(ship, cell, 27);
                open(player, (id, inventory, who) -> ChestMenu.m_39237_(id, inventory, c), "container.barrel");
                PieceSounds.playAt(player, w[0], w[1], w[2], "piece.ship.barrel", 0.5F, 1.0F);
                return true;
            }
            case "chest", "trapped_chest" -> {
                chest(player, ship, cell, state);
                PieceSounds.playAt(player, w[0], w[1], w[2], "piece.ship.chest", 0.5F, 1.0F);
                return true;
            }
            default -> {
                return false;
            }
        }
    }

    /** A chest of hers opened: a double chest whole, as the game joins one (its right half first). */
    static void chest(ServerPlayer player, ShipEntity ship, int cell, BlockState state) {
        ShipGrid g = ship.grid;
        ChestType type = state.m_61143_(ChestBlock.f_51479_);
        if (type != ChestType.SINGLE) {
            Direction d = ChestBlock.m_51584_(state);
            int px = cx(g, cell) + d.m_122429_();
            int py = cy(g, cell) + d.m_122430_();
            int pz = cz(g, cell) + d.m_122431_();
            BlockState partner = at(ship, px, py, pz);
            if (partner.m_60734_() == state.m_60734_() && partner.m_61143_(ChestBlock.f_51479_) != ChestType.SINGLE
                && partner.m_61143_(ChestBlock.f_51479_) != type) {
                int other = g.index(px, py, pz);
                Container first = container(ship, type == ChestType.RIGHT ? cell : other, 27);
                Container second = container(ship, type == ChestType.RIGHT ? other : cell, 27);
                Container both = new CompoundContainer(first, second);
                open(player, (id, inventory, who) -> ChestMenu.m_39246_(id, inventory, both), "container.chestDouble");
                return;
            }
        }
        Container c = container(ship, cell, 27);
        open(player, (id, inventory, who) -> ChestMenu.m_39237_(id, inventory, c), "container.chest");
    }

    static void open(ServerPlayer player, MenuConstructor menu, String title) {
        player.m_5893_(new SimpleMenuProvider(menu, Component.m_237115_(title)));
    }

    /** Her container at a cell: kept while she sails (everyone who opens it shares it), its items saved into her block's data. */
    static SimpleContainer container(ShipEntity ship, int cell, int size) {
        SimpleContainer open = ship.containers.get(cell);
        if (open != null) {
            return open;
        }
        SimpleContainer c = new SimpleContainer(size);
        CompoundTag tag = ship.blockEntities.get(cell);
        if (tag != null) {
            NonNullList<ItemStack> items = NonNullList.m_122780_(size, ItemStack.f_41583_);
            ContainerHelper.m_18980_(tag, items);
            List<ItemStack> list = items;
            for (int k = 0; k < size; k++) {
                c.m_6836_(k, list.get(k));
            }
        }
        c.m_19164_(changed -> save(ship, c));
        ship.containers.put(cell, c);
        return c;
    }

    /** A container's items into her block's data (wherever its cell is now). */
    static void save(ShipEntity ship, SimpleContainer c) {
        for (Map.Entry<Integer, SimpleContainer> e : ship.containers.entrySet()) {
            if (e.getValue() != c) {
                continue;
            }
            CompoundTag tag = ship.blockEntities.computeIfAbsent(e.getKey(), k -> new CompoundTag());
            NonNullList<ItemStack> items = NonNullList.m_122780_(c.m_6643_(), ItemStack.f_41583_);
            List<ItemStack> list = items;
            for (int k = 0; k < c.m_6643_(); k++) {
                list.set(k, c.m_8020_(k));
            }
            ContainerHelper.m_18973_(tag, items);
            return;
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ placing

    /**
     * A block placed against a face of hers. Its state as the game would place it (Block.getStateForPlacement, the player's facing
     * turned into her frame, the point used on the new block), asked in a place high in the empty sky so nothing of the world (its
     * water) touches it; then never waterlogged, a torch on a side its wall torch, and its shape fitted to her blocks beside it (and
     * theirs to it: fences, panes, walls and stairs join). A door is placed with its upper half; beds wait until she is docked.
     */
    static void place(ServerPlayer player, ShipEntity ship, int cell, int faceIndex, float hx, float hy, float hz, ItemStack stack,
        InteractionHand hand, BlockItem item) {
        ShipGrid g = ship.grid;
        Direction face = Direction.m_122376_(faceIndex);
        int x = cx(g, cell) + face.m_122429_();
        int y = cy(g, cell) + face.m_122430_();
        int z = cz(g, cell) + face.m_122431_();
        if (!at(ship, x, y, z).m_60795_()) {
            return;
        }
        Block block = item.m_40614_();
        String path = path(block);
        if (path.endsWith("_bed")) {
            player.m_5661_(Component.m_237113_("A bed is made aboard once she is docked."), true);
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockPos world = ship.worldBlock(x + 0.5, y + 0.5, z + 0.5);
        BlockPos virtual = new BlockPos(world.m_123341_(), level.m_151558_() - 20, world.m_123343_());
        Vec3 point = new Vec3(virtual.m_123341_() + (hx - x), virtual.m_123342_() + (hy - y), virtual.m_123343_() + (hz - z));
        float yaw = player.m_146908_();
        BlockState state = null;
        player.m_146922_(yaw + (float) Math.toDegrees(ship.physics.yaw));
        try {
            state = block.m_5573_(new BlockPlaceContext(player, hand, stack, new BlockHitResult(point, face, virtual, false)));
        } catch (RuntimeException e) {
            state = null;
        } finally {
            player.m_146922_(yaw);
        }
        boolean fallback = state == null;
        if (fallback) {
            state = block.m_49966_();
        }
        boolean side = faceIndex >= 2;
        if (side && (path.equals("torch") || path.equals("soul_torch") || path.equals("redstone_torch"))) {
            Block wall = ForgeRegistries.BLOCKS.getValue(new ResourceLocation("minecraft", path.replace("torch", "wall_torch")));
            if (wall != null && wall != Blocks.f_50016_) {
                state = wall.m_49966_().m_61124_(HorizontalDirectionalBlock.f_54117_, face);
            }
        } else if (fallback && side && state.m_61138_(HorizontalDirectionalBlock.f_54117_)) {
            state = state.m_61124_(HorizontalDirectionalBlock.f_54117_, face);
        }
        if (state.m_61138_(BlockStateProperties.f_61362_)) {
            state = state.m_61124_(BlockStateProperties.f_61362_, false);
        }
        state = fitted(ship, level, x, y, z, state, virtual);
        if (state.m_60795_() || blocksARider(ship, level, x, y, z, state)) {
            return;
        }
        boolean door = block instanceof DoorBlock && state.m_61138_(BlockStateProperties.f_61401_);
        if (door && (!at(ship, x, y + 1, z).m_60795_() || blocksARider(ship, level, x, y + 1, z, state))) {
            return;
        }
        int[] moved = {0, 0, 0};
        if (!set(ship, x, y, z, state, moved)) {
            player.m_5661_(Component.m_237113_("She cannot grow any bigger (at most " + ShipBlocks.MOST + " blocks, "
                + ShipBlocks.MOST_CELLS + " places in her box)."), true);
            return;
        }
        x += moved[0];
        y += moved[1];
        z += moved[2];
        if (door) {
            int[] more = {0, 0, 0};
            set(ship, x, y + 1, z, state.m_61124_(BlockStateProperties.f_61401_, DoubleBlockHalf.UPPER), more);
            moved[0] += more[0];
            moved[1] += more[1];
            moved[2] += more[2];
            x += more[0];
            y += more[1];
            z += more[2];
        }
        // her blocks beside it fitted to it (a fence joins the new one)
        for (int k = 0; k < 6; k++) {
            Direction d = Direction.m_122376_(k);
            int nx = x + d.m_122429_();
            int ny = y + d.m_122430_();
            int nz = z + d.m_122431_();
            BlockState near = at(ship, nx, ny, nz);
            if (near.m_60795_()) {
                continue;
            }
            BlockState fit = near.m_60728_(d.m_122424_(), state, level, virtual.m_7918_(d.m_122429_(), d.m_122430_(), d.m_122431_()), virtual);
            if (!fit.m_60795_() && fit != near) {
                int[] more = {0, 0, 0};
                set(ship, nx, ny, nz, fit, more);
                moved[0] += more[0];
                moved[1] += more[1];
                moved[2] += more[2];
                x += more[0];
                y += more[1];
                z += more[2];
            }
        }
        if (!player.m_7500_()) {
            stack.m_41774_(1);
        }
        SoundType sound = state.m_60827_();
        double[] w = new double[3];
        ship.physics.toWorld(x + 0.5, y + 0.5, z + 0.5, w);
        level.m_6263_(null, w[0], w[1], w[2], sound.m_56777_(), SoundSource.BLOCKS, (sound.m_56773_() + 1.0F) / 2.0F, sound.m_56774_() * 0.8F);
        resend(ship, moved);
    }

    /** A new block's shape fitted to her blocks beside it (each side asked as the game does when a neighbour changes). */
    static BlockState fitted(ShipEntity ship, ServerLevel level, int x, int y, int z, BlockState state, BlockPos virtual) {
        for (int k = 0; k < 6; k++) {
            Direction d = Direction.m_122376_(k);
            BlockState near = at(ship, x + d.m_122429_(), y + d.m_122430_(), z + d.m_122431_());
            BlockState fit = state.m_60728_(d, near, level, virtual, virtual.m_7918_(d.m_122429_(), d.m_122430_(), d.m_122431_()));
            if (!fit.m_60795_()) {
                state = fit; // a block that could not stand there by the world's rule stays as placed (her blocks hold it)
            }
        }
        return state;
    }

    /** Whether a block at a cell of hers would stand in anyone aboard. */
    static boolean blocksARider(ShipEntity ship, ServerLevel level, int x, int y, int z, BlockState state) {
        List<AABB> boxes = state.m_60812_(level, BlockPos.f_121853_).m_83299_();
        if (boxes.isEmpty()) {
            return false;
        }
        for (ShipRider r : ship.riders.values()) {
            double h = r.width * 0.5;
            for (AABB b : boxes) {
                if (r.x + h > x + b.f_82288_ && r.x - h < x + b.f_82291_ && r.y + r.height > y + b.f_82289_ && r.y < y + b.f_82292_
                    && r.z + h > z + b.f_82290_ && r.z - h < z + b.f_82293_) {
                    return true;
                }
            }
        }
        return false;
    }
}
