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
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruSounds;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.NapoleonItem;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.allay.Allay;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerContainerEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.3.2, X: Napoleon (the owner's spec: "Napoleon must function as an actual wearable headpiece ... When the player presses X while
 * wearing Napoleon, play this exact 8-step sequence ... Preserve Napoleon's item identity and dye information when switching between
 * forms. Prevent item duplication through transformations or equipment manipulation"). One stack (sword/NapoleonItem) whose form is
 * written on it, turned on the server's clock (soru/NapoleonRules):
 * <ul>
 *   <li>X with no Napoleon of the eater's about them: a new one is born on the head (or in the pack), in the dye the last one wore; every
 *       copy of an older one is dead from then on and goes wherever it is next found ({@link #sweep});</li>
 *   <li>X with him a hat (worn or carried): the eight steps, him taken into the right hand (whatever it held goes to a free slot, or he
 *       stays put: nothing is ever thrown away); at the end he is the blade and the Kanabo's whole system fights with him;</li>
 *   <li>X with his blade in the hand: drawn back into his crown and set on the head again (left in the hand as the hat when the head is
 *       taken); X with his blade elsewhere: a hat at once, where he is.</li>
 * </ul>
 * Never his while it is anyone else's: a non-eater's Napoleon is only ever a hat, a dead one (lost fruit, an older copy) is gone. Each
 * move's clip ends the tick its turn ends (the owner: "There must be absolutely no delay between the ability ending and its animation
 * ending").
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NapoleonServer {
    /** The eater's persisted data (ProfileServer.root): which of their Napoleons is the live one, and the dye he last wore. */
    static final String LIVE = "SoruNapoleon";
    static final String DYE = "SoruNapoleonDye";
    /** How often every player's inventory is looked through for dead copies and forms left half-turned (ticks). */
    static final int SWEEP_EVERY = 10;
    /** After a turn, X waits this long (no spam turning). */
    static final int COOL = 10;

    /** A turn under way: which way and since when. */
    static final class Turn {
        final int form;
        final long born;
        boolean growled;
        boolean snapped;
        /** RETRACT: set on the head (or left in the hand as the hat): the arm still coming down. */
        boolean set;

        Turn(int form, long born) {
            this.form = form;
            this.born = born;
        }
    }

    private static final Map<UUID, Turn> TURNS = WorldMemory.of(new HashMap<>());
    /** 5.3.3: an X just ended in the blade: when its clip is let go (the Kanabo's stance already under it, NapoleonRules.HANDOVER). */
    private static final Map<UUID, Long> HANDOVERS = WorldMemory.of(new HashMap<>());

    private NapoleonServer() {
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static long live(ServerPlayer player) {
        return ProfileServer.root(player).m_128454_(LIVE);
    }

    static boolean eater(Player player) {
        return FruitData.owns(player, Fruit.SORU);
    }

    /** Where {@code player} keeps their live Napoleon (an inventory slot: 39 the head, 40 the off hand), or -1. */
    static int find(ServerPlayer player) {
        long live = live(player);
        if (live == 0L) {
            return -1;
        }
        Inventory inventory = player.m_150109_();
        for (int slot = 0; slot < inventory.m_6643_(); slot++) {
            ItemStack stack = inventory.m_8020_(slot);
            if (NapoleonItem.is(stack) && player.m_20148_().equals(NapoleonItem.owner(stack)) && NapoleonItem.id(stack) == live) {
                return slot;
            }
        }
        return -1;
    }

    /** 5.3.5: whether an X's turn (or its hand-over to the stance) is under way: Ikoku Sovereignty waits for it. */
    static boolean turning(ServerPlayer player) {
        return TURNS.containsKey(player.m_20148_()) || HANDOVERS.containsKey(player.m_20148_());
    }

    static boolean mainHand(ServerPlayer player, ItemStack stack) {
        return player.m_21205_() == stack;
    }

    static void say(ServerPlayer player, String line) {
    }

    // ------------------------------------------------------------------------------------------------------ X

    /** X pressed (server/SoruMoves.press). */
    public static void x(ServerPlayer player) {
        if (!eater(player) || !player.m_6084_() || player.m_5833_() || Powers.off(player) || FruitServer.inSea(player)) {
            return;
        }
        if (TURNS.containsKey(player.m_20148_()) || !ItoMoves.ready(player, SoruKit.NAPOLEON)) {
            return; // mid-turn, or just turned
        }
        if (SoruMoves.state(player).move != null) {
            return; // the owner: "Never interrupt an active Devil Fruit ability"
        }
        int slot = find(player);
        if (slot < 0) {
            summon(player);
            return;
        }
        ItemStack napoleon = player.m_150109_().m_8020_(slot);
        int form = NapoleonItem.form(napoleon);
        if (form == NapoleonRules.HAT) {
            deploy(player, napoleon, slot);
        } else if (form == NapoleonRules.BLADE) {
            if (mainHand(player, napoleon)) {
                if (!SwordServer.fighting(player)) {
                    retract(player, napoleon);
                }
            } else {
                hatNow(player, napoleon, slot);
            }
        }
    }

    /** A new Napoleon on the head (or in the pack), the eater's next; every older copy dead from now. */
    static void summon(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        long id = root.m_128454_(LIVE) + 1L;
        int dye = root.m_128441_(DYE) ? root.m_128451_(DYE) : -1;
        ItemStack napoleon = new ItemStack(PieceItems.KATANAS.get(Katana.NAPOLEON).get(), 1);
        NapoleonItem.stamp(napoleon, player.m_20148_(), id, dye);
        boolean worn = player.m_6844_(EquipmentSlot.HEAD).m_41619_();
        if (worn) {
            player.m_8061_(EquipmentSlot.HEAD, napoleon);
        } else if (!player.m_150109_().m_36054_(napoleon) || !napoleon.m_41619_()) {
            say(player, "No room for Napoleon: the head and every slot are taken");
            return;
        }
        root.m_128356_(LIVE, id);
        ItoMoves.cool(player, SoruKit.NAPOLEON, COOL);
        ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_BORN, 1.0F, 1.0F);
        if (worn) {
            ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_ON, 1.0F, 1.0F);
        }
        HomieTalkServer.moment(player, com.hexhaki.piece.soru.HomieTalk.Moment.BORN); // 5.4.5
    }

    /** The eight steps: him into the right hand, the clip, his form DEPLOY from now. */
    static void deploy(ServerPlayer player, ItemStack napoleon, int slot) {
        ItemStack held = player.m_21205_();
        if (held != napoleon) {
            Inventory inventory = player.m_150109_();
            if (slot == 39) {
                // off the head into the hand: whatever the hand held goes to a free slot, or nothing moves
                player.m_8061_(EquipmentSlot.HEAD, ItemStack.f_41583_);
                player.m_21008_(InteractionHand.MAIN_HAND, napoleon);
                if (!held.m_41619_() && (!inventory.m_36054_(held) || !held.m_41619_())) {
                    player.m_21008_(InteractionHand.MAIN_HAND, held);
                    player.m_8061_(EquipmentSlot.HEAD, napoleon);
                    say(player, "No free slot for what the hand holds");
                    return;
                }
            } else {
                // from the pack or the off hand: the two change places
                inventory.m_6836_(slot, held);
                player.m_21008_(InteractionHand.MAIN_HAND, napoleon);
            }
        }
        long now = now(player);
        NapoleonItem.form(napoleon, NapoleonRules.DEPLOY, now);
        TURNS.put(player.m_20148_(), new Turn(NapoleonRules.DEPLOY, now));
        ItoMoves.animate(player, "soru_napoleon");
        SwordServer.refresh(player);
        HomieTalkServer.moment(player, com.hexhaki.piece.soru.HomieTalk.Moment.NAPOLEON); // 5.4.5
    }

    /** X with his blade in the hand: back into his crown and onto the head. */
    static void retract(ServerPlayer player, ItemStack napoleon) {
        long now = now(player);
        NapoleonItem.form(napoleon, NapoleonRules.RETRACT, now);
        TURNS.put(player.m_20148_(), new Turn(NapoleonRules.RETRACT, now));
        ItoMoves.animate(player, "soru_napoleon_back");
        SwordServer.refresh(player);
    }

    /** His blade not in the hand: a hat at once, on the head if it is free, else where he is. */
    static void hatNow(ServerPlayer player, ItemStack napoleon, int slot) {
        NapoleonItem.form(napoleon, NapoleonRules.HAT, 0L);
        if (slot != 39 && player.m_6844_(EquipmentSlot.HEAD).m_41619_()) {
            player.m_150109_().m_6836_(slot, ItemStack.f_41583_);
            player.m_8061_(EquipmentSlot.HEAD, napoleon);
            ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_ON, 1.0F, 1.0F);
        } else {
            ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_SHEATHE, 0.8F, 1.0F);
        }
        ItoMoves.cool(player, SoruKit.NAPOLEON, COOL);
        SwordServer.refresh(player);
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void turnTick(ServerPlayer player, Turn turn, long now) {
        long t = now - turn.born;
        if (turn.set) {
            if (t >= NapoleonRules.RETRACT_TICKS) {
                stop(player); // the arm down: the clip ends with the turn
            }
            return;
        }
        int slot = find(player);
        ItemStack napoleon = slot < 0 ? ItemStack.f_41583_ : player.m_150109_().m_8020_(slot);
        if (slot < 0 || NapoleonItem.form(napoleon) != turn.form || !mainHand(player, napoleon)) {
            // dropped, moved or put away mid-turn: he is a hat again where he is, the clip gone with the turn
            if (slot >= 0) {
                NapoleonItem.form(napoleon, NapoleonRules.HAT, 0L);
            }
            stop(player);
            return;
        }
        if (turn.form == NapoleonRules.DEPLOY) {
            if (!turn.growled && t >= NapoleonRules.ANGRY) {
                turn.growled = true;
                ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_GROWL, 1.0F, 1.0F);
            }
            if (!turn.snapped && t >= NapoleonRules.SNAP) {
                turn.snapped = true;
                ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_SNAP, 1.0F, 1.0F);
            }
            if (t >= NapoleonRules.DEPLOY_TICKS) {
                NapoleonItem.form(napoleon, NapoleonRules.BLADE, now);
                player.f_36095_.m_38946_(); // his blade form told now, not with the next tick's inventory
                handOver(player, now);
            }
            return;
        }
        if (!turn.snapped && t >= NapoleonRules.SHEATHE) {
            turn.snapped = true;
            ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_SHEATHE, 1.0F, 1.0F);
        }
        if (t >= NapoleonRules.SET) {
            turn.set = true;
            NapoleonItem.form(napoleon, NapoleonRules.HAT, 0L);
            if (player.m_6844_(EquipmentSlot.HEAD).m_41619_()) {
                player.m_21008_(InteractionHand.MAIN_HAND, ItemStack.f_41583_);
                player.m_8061_(EquipmentSlot.HEAD, napoleon);
                ItoMoves.sound(player, player.m_146892_(), SoruSounds.NAPOLEON_ON, 1.0F, 1.0F);
            }
            // the arm comes down to the clip's end (the hat on the head, or held: either way no longer a turn of the item)
        }
    }

    /** The turn over: its clip cleared that tick, X ready again soon, the sword system told at once. */
    static void stop(ServerPlayer player) {
        HANDOVERS.remove(player.m_20148_());
        if (TURNS.remove(player.m_20148_()) != null) {
            FruitUtil.animate(player, "__clear__", 1);
            ItoMoves.cool(player, SoruKit.NAPOLEON, COOL);
        }
        SwordServer.refresh(player);
    }

    /**
     * 5.3.3 (the owner: "it flashes forward for some reason ... when you pull out Napoleon from your head. Just one frame"): the X ended
     * in his blade. The sword system is told first, so the Kanabo's stance starts under the clip (whose last frame is the stance's first),
     * and the clip is let go only {@link NapoleonRules#HANDOVER} ticks later, fading out over {@link NapoleonRules#HANDOVER_FADE}: the
     * arm goes from the one to the other with no frame of the game's own pose between (his blade straight ahead out of a hanging fist).
     */
    static void handOver(ServerPlayer player, long now) {
        TURNS.remove(player.m_20148_());
        ItoMoves.cool(player, SoruKit.NAPOLEON, COOL);
        SwordServer.refresh(player);
        HANDOVERS.put(player.m_20148_(), now + NapoleonRules.HANDOVER);
    }

    /** The X's clip let go once the stance is under it, or at once when a cut starts or he leaves the hand meanwhile. */
    static void handOverTick(ServerPlayer player, long due, long now) {
        ItemStack held = player.m_21205_();
        boolean blade = NapoleonItem.is(held) && NapoleonItem.form(held) == NapoleonRules.BLADE;
        if (now < due && blade && !SwordServer.fighting(player)) {
            return;
        }
        HANDOVERS.remove(player.m_20148_());
        // a new X, or another of the fruit's moves begun meanwhile, has its own clip on the layer now: never cleared from under it
        if (!TURNS.containsKey(player.m_20148_()) && !SoruMoves.moving(player)) {
            FruitUtil.animate(player, "__clear__", now < due ? 1 : NapoleonRules.HANDOVER_FADE);
        }
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.f_36096_ != player.f_36095_) {
            keep(player, player.f_36096_); // a chest, a barrel, a villager... open: he is never left in it
        }
        Turn turn = TURNS.get(player.m_20148_());
        if (turn != null) {
            turnTick(player, turn, now(player));
        }
        Long due = HANDOVERS.get(player.m_20148_());
        if (due != null) {
            handOverTick(player, due, now(player));
        }
        if (player.f_19797_ % SWEEP_EVERY == 0) {
            sweep(player);
        }
    }

    /**
     * Every Napoleon {@code player} carries, looked at: a dead one (its eater lost the fruit, or an older copy than the live one, or a
     * second copy of it) is gone; one that is not the carrier's own is a hat; a form left half-turned with no turn under way (a relog, a
     * crash) is a hat again. The live one's dye is remembered for the next.
     */
    static void sweep(ServerPlayer player) {
        Inventory inventory = player.m_150109_();
        boolean turning = TURNS.containsKey(player.m_20148_());
        boolean kept = false;
        for (int slot = 0; slot < inventory.m_6643_(); slot++) {
            ItemStack stack = inventory.m_8020_(slot);
            if (!NapoleonItem.is(stack)) {
                continue;
            }
            UUID owner = NapoleonItem.owner(stack);
            if (owner == null) {
                continue; // nobody's: only ever a hat (an operator's /give), never anyone's blade
            }
            int form = NapoleonItem.form(stack);
            if (owner.equals(player.m_20148_())) {
                if (!eater(player) || NapoleonItem.id(stack) != live(player) || kept) {
                    inventory.m_6836_(slot, ItemStack.f_41583_);
                    continue;
                }
                kept = true;
                if ((form == NapoleonRules.DEPLOY || form == NapoleonRules.RETRACT) && !turning) {
                    NapoleonItem.form(stack, NapoleonRules.HAT, 0L);
                }
                int dye = NapoleonItem.dye(stack);
                CompoundTag root = ProfileServer.root(player);
                if (!root.m_128441_(DYE) || root.m_128451_(DYE) != dye) {
                    root.m_128405_(DYE, dye);
                }
                continue;
            }
            Player eater = player.m_9236_().m_46003_(owner);
            if (eater instanceof ServerPlayer other && (!eater(other) || NapoleonItem.id(stack) != live(other) || find(other) >= 0)) {
                inventory.m_6836_(slot, ItemStack.f_41583_); // dead, or its eater has him: a copy
                continue;
            }
            if (form != NapoleonRules.HAT) {
                NapoleonItem.form(stack, NapoleonRules.HAT, 0L); // never anyone else's blade
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ never dropped, never stored

    /*
     * The owner (5.3.2): "it is NOT a droppable item ... or storeable". He lives on his wearer and nowhere else: never thrown (Q, or
     * dragged out of the inventory: sword/NapoleonItem refuses Q, and anything tossed comes back here), never put in anything that keeps
     * items (a chest, a barrel, an ender chest, a hopper, a furnace, a villager's or a donkey's slots: taken back out the moment he is
     * in one, and again as it closes; a shulker box or a bundle never takes him: NapoleonItem), never given to an item frame, an armour
     * stand or an allay, never left on the ground at death (taken off the body before anything drops, given back at the respawn).
     */

    /** The Napoleon kept through a death until the respawn, in the player's own data: saved with them, so leaving the game at the death
     *  screen loses nothing. */
    static final String KEPT = "HexPieceNapoleonKept";

    /** Every Napoleon in {@code menu}'s own slots (not the player's inventory, not a result slot: those are only what a recipe would
     *  make; not a crafting table's grid, where he is dyed) given back to {@code player}. */
    static void keep(ServerPlayer player, AbstractContainerMenu menu) {
        if (menu instanceof CraftingMenu) {
            return; // a crafting table is where he is dyed, and it gives its grid back itself when it closes (anything it would drop is a toss)
        }
        boolean moved = false;
        Inventory inventory = player.m_150109_();
        for (Slot slot : menu.f_38839_) {
            if (slot.f_40218_ == inventory || slot.f_40218_ instanceof ResultContainer) {
                continue;
            }
            ItemStack stack = slot.m_7993_();
            if (NapoleonItem.is(stack)) {
                slot.m_5852_(ItemStack.f_41583_);
                giveBack(player, stack);
                moved = true;
            }
        }
        if (moved) {
            menu.m_38946_();
            say(player, "Napoleon stays at his captain's side");
        }
    }

    /** Napoleon back on {@code player}: in the pack, else on the head (a hat, the head free), else in the off hand; with every slot
     *  full he takes the hand's and what it held falls, as a full inventory's overflow does. Never on the ground himself. */
    static void giveBack(ServerPlayer player, ItemStack napoleon) {
        Inventory inventory = player.m_150109_();
        if (inventory.m_36054_(napoleon) && napoleon.m_41619_()) {
            return;
        }
        if (NapoleonItem.form(napoleon) == NapoleonRules.HAT && player.m_6844_(EquipmentSlot.HEAD).m_41619_()) {
            player.m_8061_(EquipmentSlot.HEAD, napoleon);
            return;
        }
        if (player.m_6844_(EquipmentSlot.OFFHAND).m_41619_()) {
            player.m_8061_(EquipmentSlot.OFFHAND, napoleon);
            return;
        }
        ItemStack was = player.m_21205_();
        player.m_21008_(InteractionHand.MAIN_HAND, napoleon);
        player.m_36176_(was, false);
    }

    /** Thrown (dragged out of the inventory, or out of a closed screen's hand): he never lands; back on his thrower at once. */
    @SubscribeEvent
    public static void tossed(ItemTossEvent event) {
        ItemStack stack = event.getEntity().m_32055_();
        if (!NapoleonItem.is(stack)) {
            return;
        }
        event.setCanceled(true);
        if (event.getPlayer() instanceof ServerPlayer player) {
            giveBack(player, stack.m_41777_());
            player.f_36095_.m_38946_();
        }
    }

    /** A screen closed: anything that keeps items lets him go first (a click and the close in one tick never leave him in it). */
    @SubscribeEvent
    public static void closed(PlayerContainerEvent.Close event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getContainer() != player.f_36095_) {
            keep(player, event.getContainer());
        }
    }

    /** No item frame, armour stand or allay takes him (an item frame and an allay by the interaction, a stand by its own). */
    @SubscribeEvent
    public static void given(PlayerInteractEvent.EntityInteract event) {
        refuse(event.getEntity(), event.getTarget(), event.getHand(), event);
    }

    @SubscribeEvent
    public static void givenAt(PlayerInteractEvent.EntityInteractSpecific event) {
        refuse(event.getEntity(), event.getTarget(), event.getHand(), event);
    }

    static void refuse(Player player, Entity target, InteractionHand hand, PlayerInteractEvent event) {
        if (!(target instanceof ItemFrame || target instanceof ArmorStand || target instanceof Allay)) {
            return;
        }
        if (!NapoleonItem.is(player.m_21120_(hand))) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.FAIL);
    }

    /** Death: he is taken off the body before anything drops (every Napoleon the body carries; the live one kept), a hat again. The
     *  last listener, so a death another mod cancels takes nothing. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Inventory inventory = player.m_150109_();
        int slot = find(player);
        if (slot >= 0) {
            ItemStack napoleon = inventory.m_8020_(slot);
            NapoleonItem.form(napoleon, NapoleonRules.HAT, 0L);
            ProfileServer.root(player).m_128365_(KEPT, napoleon.m_41739_(new CompoundTag()));
        }
        for (int i = 0; i < inventory.m_6643_(); i++) {
            if (NapoleonItem.is(inventory.m_8020_(i))) {
                inventory.m_6836_(i, ItemStack.f_41583_);
            }
        }
    }

    /** The respawn: the Napoleon kept through the death back on the head (or in the pack). */
    @SubscribeEvent
    public static void respawned(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && ProfileServer.root(player).m_128441_(KEPT)) {
            ItemStack napoleon = ItemStack.m_41712_(ProfileServer.root(player).m_128469_(KEPT));
            ProfileServer.root(player).m_128473_(KEPT);
            if (NapoleonItem.is(napoleon) && find(player) < 0) {
                giveBack(player, napoleon);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the fruit's hooks

    /** Everything stopped (death, a new dimension, logging out, the powers off): a turn under way ends with him a hat. */
    static void forget(ServerPlayer player) {
        if (HANDOVERS.remove(player.m_20148_()) != null && !TURNS.containsKey(player.m_20148_())) {
            FruitUtil.animate(player, "__clear__", 1);
        }
        if (!TURNS.containsKey(player.m_20148_())) {
            return;
        }
        int slot = find(player);
        if (slot >= 0) {
            NapoleonItem.form(player.m_150109_().m_8020_(slot), NapoleonRules.HAT, 0L);
        }
        stop(player);
    }

    /** The fruit lost: every Napoleon of theirs dead at once (the next eater's are their own), gone from their pack now. */
    static void removed(ServerPlayer player) {
        forget(player);
        CompoundTag root = ProfileServer.root(player);
        root.m_128356_(LIVE, root.m_128454_(LIVE) + 1L);
        root.m_128473_(DYE);
        sweep(player);
    }

    /** Whether {@code player}'s right click belongs to Napoleon (his blade, or a turn in his hand): Zeus's barrage leaves it alone. */
    static boolean inHand(ServerPlayer player) {
        ItemStack held = player.m_21205_();
        return NapoleonItem.is(held) && NapoleonItem.form(held) != NapoleonRules.HAT || TURNS.containsKey(player.m_20148_());
    }

    static void clear() {
        TURNS.clear();
        HANDOVERS.clear();
    }
}
