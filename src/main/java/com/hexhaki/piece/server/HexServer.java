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

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.gun.GunLoot;
import com.hexhaki.piece.hexes.Account;
import com.hexhaki.piece.hexes.HexItem;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.network.C2SHexes;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CHexes;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Hexes on the server: every player's account (hexes/Account), kept with the world and not with the player, so one who is away is still
 * paid; the pouches picked up, which stay in the pack until a right click puts them into the purse; what the sea's people drop; the purse that falls with its owner; and
 * the bank of the Captain's Log. Everything that pays or is paid goes through {@link #earn}, {@link #credit}, {@link #pay} or
 * {@link #draft}: the client is only ever told.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HexServer {
    static final String DATA = "hexhaki_hexes";

    /** Every account of the world. */
    static final class Saved extends WorldData {
        final Map<UUID, Account> accounts = new LinkedHashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = many(tag, "Count");
            for (int i = 0; i < n; i++) {
                try {
                    saved.accounts.put(UUID.fromString(tag.m_128461_("Who" + i)), Account.read(tag.m_128461_("Account" + i)));
                } catch (IllegalArgumentException unreadable) {
                    // no one's: left out
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<UUID, Account> one : this.accounts.entrySet()) {
                tag.m_128359_("Who" + i, one.getKey().toString());
                tag.m_128359_("Account" + i, one.getValue().text());
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    /** When each player last fought (the server's ticks). */
    private static final Map<UUID, Long> FOUGHT = WorldMemory.of(new HashMap<>());
    /** Who last struck each player, another player of no crew of theirs, and when (the server's ticks). */
    private record Blow(UUID by, long at) {
    }

    private static final Map<UUID, Blow> STRUCK = WorldMemory.of(new HashMap<>());
    /** When each player was last thanked in Hexes. */
    private static final Map<UUID, Long> THANKED = WorldMemory.of(new HashMap<>());

    private HexServer() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    private static Account account(ServerLevel any, UUID who) {
        Saved saved = saved(any);
        return saved.accounts.computeIfAbsent(who, id -> new Account());
    }

    private static Account account(ServerPlayer player) {
        return account((ServerLevel) player.m_9236_(), player.m_20148_());
    }

    /** The day of the world's own clock (the one sleep does not turn). */
    static int day(ServerLevel any) {
        return (int) Math.floorDiv(any.m_7654_().m_129783_().m_46467_(), 24000L);
    }

    private static void changed(ServerPlayer player) {
        saved((ServerLevel) player.m_9236_()).m_77762_();
        sync(player);
    }

    /** The player's own copy (their purse, their bank, their statement). */
    public static void sync(ServerPlayer player) {
        sync(player, false);
    }

    private static void sync(ServerPlayer player, boolean login) {
        Account a = account(player);
        PieceNetwork.sendTo(player, new S2CHexes(a.purse(), a.bank(), day((ServerLevel) player.m_9236_()), a.lines(), login));
    }

    // ------------------------------------------------------------------------------------------------------ earned and paid

    public static long purse(ServerPlayer player) {
        return account(player).purse();
    }

    /** All a player owns: the purse and the bank. */
    public static long total(ServerPlayer player) {
        return account(player).total();
    }

    /** {@code amount} into {@code player}'s purse for {@code why}. */
    public static void earn(ServerPlayer player, long amount, String why) {
        if (amount > 0 && account(player).earn(amount, why, day((ServerLevel) player.m_9236_())) > 0) {
            jingle(player, 0.45F, 1.5F);
            changed(player);
        }
    }

    /** {@code amount} into the bank of {@code who}, on the server or away. */
    public static void credit(ServerLevel any, UUID who, long amount, String why) {
        if (amount <= 0 || account(any, who).credit(amount, why, day(any)) <= 0) {
            return;
        }
        saved(any).m_77762_();
        ServerPlayer on = any.m_7654_().m_6846_().m_11259_(who);
        if (on != null) {
            sync(on);
        }
    }

    /** {@code amount} out of {@code player}'s purse (a creative player pays nothing); false, and nothing paid, if it is not all there. */
    public static boolean pay(ServerPlayer player, long amount, String why) {
        if (player.m_150110_().f_35937_) {
            return true;
        }
        if (!account(player).pay(amount, why, day((ServerLevel) player.m_9236_()))) {
            ShipyardServer.refuse(player, shortOf(player, amount));
            return false;
        }
        jingle(player, 0.4F, 1.2F);
        changed(player);
        return true;
    }

    /** {@code amount} by a banker's draft: the bank first, then the purse. */
    public static boolean draft(ServerPlayer player, long amount, String why) {
        if (player.m_150110_().f_35937_) {
            return true;
        }
        if (!account(player).draft(amount, why, day((ServerLevel) player.m_9236_()))) {
            return false;
        }
        jingle(player, 0.4F, 1.1F);
        changed(player);
        return true;
    }

    /** Coins heard changing hands: Minecraft's own rings of a chain, high. */
    static void jingle(ServerPlayer player, float volume, float pitch) {
        player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_(), player.m_20189_(),
            SoundEvent.m_262824_(new ResourceLocation("minecraft", "block.chain.place")), SoundSource.PLAYERS, volume,
            pitch + player.m_217043_().m_188501_() * 0.2F);
    }

    // ------------------------------------------------------------------------------------------------------ the bank

    /** The Bank page's word (network/C2SHexes). */
    public static void asked(ServerPlayer player, int op, long amount) {
        if (amount <= 0 || !player.m_6084_() || player.m_5833_()) {
            return;
        }
        Account a = account(player);
        long moved = 0L;
        if (op == C2SHexes.HAND) {
            moved = Math.min(amount, a.purse());
            if (moved > 0 && a.pay(moved, "Handed over", day((ServerLevel) player.m_9236_()))) {
                player.m_36176_(HexItem.of(moved), false);
            }
        } else {
            long now = player.m_9236_().m_46467_();
            long since = now - FOUGHT.getOrDefault(player.m_20148_(), Long.MIN_VALUE / 2);
            if (op == C2SHexes.DEPOSIT && since < HexRules.FIGHT) {
                ShipyardServer.refuse(player, "Not in the middle of a fight");
                return;
            }
            moved = op == C2SHexes.DEPOSIT ? a.deposit(amount) : op == C2SHexes.WITHDRAW ? a.withdraw(amount) : 0L;
        }
        if (moved > 0) {
            jingle(player, 0.4F, op == C2SHexes.DEPOSIT ? 1.1F : 1.4F);
            changed(player);
        }
    }

    /** {@code /hp hexes}: the purse set to {@code purse} (the bank as it was). */
    static void set(ServerPlayer player, long purse) {
        Account a = account(player);
        a.set(purse, a.bank());
        changed(player);
    }

    // ------------------------------------------------------------------------------------------------------ found, dropped, lost

    /** A pouch walked over: poured into the one already carried, if there is one, else picked up as any item is. */
    @SubscribeEvent
    public static void pickedUp(EntityItemPickupEvent event) {
        ItemEntity item = event.getItem();
        long amount = HexItem.amount(item.m_32055_());
        if (amount <= 0 || item.m_213877_() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        taught(player);
        if (!poured(player, amount)) {
            return;
        }
        event.setCanceled(true);
        player.m_7938_(item, 1);
        item.m_146870_();
    }

    /** {@code amount} into a pouch already in {@code player}'s pack; false if they carry none with room for it. */
    private static boolean poured(ServerPlayer player, long amount) {
        Inventory pack = player.m_150109_();
        for (int i = 0; i < pack.m_6643_(); i++) {
            long there = HexItem.amount(pack.m_8020_(i));
            if (there > 0 && there + amount <= HexRules.MOST) {
                pack.m_6836_(i, HexItem.of(there + amount));
                return true;
            }
        }
        return false;
    }

    /** {@code amount} found or taken: a pouch of it into {@code player}'s pack (at their feet if it is full), theirs to put into the purse. */
    public static void hand(ServerPlayer player, long amount) {
        if (amount <= 0) {
            return;
        }
        if (!poured(player, amount)) {
            ItemStack pouch = HexItem.of(amount);
            if (!player.m_150109_().m_36054_(pouch)) {
                player.m_36176_(pouch, false);
            }
        }
        jingle(player, 0.45F, 1.3F);
        taught(player);
    }

    /** What a pouch is for, told the first few times one is picked up. */
    private static void taught(ServerPlayer player) {
        LongingServer.teach(player, Say.Look.TREASURE, "hexes", "Right click with the Hexes in your hand to put them into your purse.");
    }

    /** The Hexes in {@code player}'s pack, not in the purse. */
    static long carried(ServerPlayer player) {
        Inventory pack = player.m_150109_();
        long all = 0L;
        for (int i = 0; i < pack.m_6643_(); i++) {
            all += HexItem.amount(pack.m_8020_(i));
        }
        return all;
    }

    /** Every pouch out of {@code player}'s pack: how many Hexes were in them. */
    private static long emptied(ServerPlayer player) {
        long all = carried(player);
        Inventory pack = player.m_150109_();
        for (int i = 0; all > 0 && i < pack.m_6643_(); i++) {
            if (HexItem.amount(pack.m_8020_(i)) > 0) {
                pack.m_6836_(i, ItemStack.f_41583_);
            }
        }
        return all;
    }

    /** Why {@code player} cannot pay {@code cost}: how much is short, and where the rest is if they have it. */
    static String shortOf(ServerPlayer player, long cost) {
        long need = cost - purse(player);
        return HexRules.say(need) + " short" + (carried(player) >= need ? ": right click the Hexes in your pack first"
            : total(player) >= cost ? ": the rest is in the bank" : "");
    }

    /** A pouch of {@code amount} at {@code from}'s feet. */
    static void drop(LivingEntity from, long amount) {
        if (amount > 0) {
            from.m_19983_(HexItem.of(amount));
        }
    }

    /** A fighter or a townsperson beaten by a player leaves what they carried; a player who falls, their purse (unless packs are kept). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hexesFall(LivingDeathEvent event) {
        LivingEntity fallen = event.getEntity();
        if (!(fallen.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (fallen instanceof ServerPlayer player) {
            ServerPlayer by = CrewServer.player(event.getSource().m_7639_());
            Blow last = STRUCK.get(player.m_20148_());
            if ((by == null || by == player) && last != null && level.m_46467_() - last.at <= HexRules.FLED) {
                by = level.m_7654_().m_6846_().m_11259_(last.by); // pushed off a cliff, into the sea, into the fire, or by a blast of their own
            }
            PlayerBounty.claimed(level, by, player);
            if (!level.m_46469_().m_46207_(GameRules.f_46133_) && !player.m_5833_()) {
                long lost = account(player).spill(day(level));
                if (lost > 0) {
                    drop(player, lost);
                    changed(player);
                }
            }
            STRUCK.remove(player.m_20148_());
            return;
        }
        if (!(event.getSource().m_7639_() instanceof ServerPlayer by) || WantedServer.own(by, fallen)) {
            return;
        }
        thanked(level, by, fallen);
        if (fallen instanceof SeaFighter fighter) {
            drop(fighter, Math.round(HexRules.fighter(fighter.rank(), level.m_213780_()::m_188503_) * fighter.worth()));
            BladeServer.leaves(fighter, level.m_213780_()::m_188503_);
            if (fighter.gun() != null) {
                fighter.m_19983_(new ItemStack(PieceItems.BULLET.get(), GunLoot.fallen(level.m_213780_()::m_188503_)));
            }
        } else if (fallen instanceof Civilian) {
            drop(fallen, HexRules.townsfolk(level.m_213780_()::m_188503_));
        }
    }

    /** Whom they were after, or whoever ran from them near by, thanks {@code by} in Hexes (once in a while: HexRules.THANKS_EVERY). */
    private static void thanked(ServerLevel level, ServerPlayer by, LivingEntity fallen) {
        if (!(fallen instanceof Mob mob) || fallen instanceof Civilian) {
            return;
        }
        Civilian saved = mob.m_5448_() instanceof Civilian hunted && hunted.m_6084_() ? hunted : null;
        if (saved == null && fallen instanceof SeaFighter) {
            for (Civilian c : level.m_6443_(Civilian.class, fallen.m_20191_().m_82400_(HexRules.THANKS_NEAR), c -> c.m_6084_() && c.running())) {
                saved = c;
                break;
            }
        }
        long now = level.m_46467_();
        if (saved == null || Kin.of(by, saved) || now - THANKED.getOrDefault(by.m_20148_(), Long.MIN_VALUE / 2) < HexRules.THANKS_EVERY) {
            return;
        }
        THANKED.put(by.m_20148_(), now);
        Bubbles.say(saved, HexRules.THANKS[level.m_213780_().m_188503_(HexRules.THANKS.length)]);
        earn(by, HexRules.thanks(level.m_213780_()::m_188503_), "Thanks from " + saved.title());
    }

    /** A blow between a player and anyone who can fight back: the bank stays shut to them for a moment. */
    @SubscribeEvent
    public static void hexesFought(LivingHurtEvent event) {
        if (!(event.getSource().m_7639_() instanceof LivingEntity striker) || striker == event.getEntity()) {
            return;
        }
        if (event.getEntity() instanceof ServerPlayer struck) {
            FOUGHT.put(struck.m_20148_(), struck.m_9236_().m_46467_());
            if (striker instanceof ServerPlayer by && !CrewServer.mates(by, struck)) {
                STRUCK.put(struck.m_20148_(), new Blow(by.m_20148_(), struck.m_9236_().m_46467_()));
            }
        }
        if (striker instanceof ServerPlayer player && (event.getEntity() instanceof Player || event.getEntity() instanceof SeaFighter)) {
            FOUGHT.put(player.m_20148_(), player.m_9236_().m_46467_());
        }
    }

    @SubscribeEvent
    public static void hexesLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player, true);
        }
    }

    /** The server is going down: nobody who is put out of the world by it has run from anyone. */
    @SubscribeEvent
    public static void hexesStopping(ServerStoppingEvent event) {
        STRUCK.clear();
    }

    /**
     * Someone who leaves the game with another player's blow still fresh leaves their Hexes where they stood, the purse and the pouches in
     * their pack, as if they had fallen: quitting is no way to save them. What they have in the bank and the rest of their pack stay theirs;
     * the server going down is nobody's flight.
     */
    @SubscribeEvent
    public static void hexesLeft(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Blow blow = STRUCK.remove(player.m_20148_());
        if (blow == null || level.m_46467_() - blow.at() > HexRules.FLED || !player.m_6084_() || player.m_7500_()
            || player.m_5833_()) {
            return;
        }
        PlayerBounty.claimed(level, level.m_7654_().m_6846_().m_11259_(blow.by()), player);
        if (level.m_46469_().m_46207_(GameRules.f_46133_)) {
            return;
        }
        long left = account(player).spill("Left behind in a fight", day(level)) + emptied(player);
        if (left <= 0) {
            return;
        }
        saved(level).m_77762_();
        drop(player, left);
        ServerPlayer by = level.m_7654_().m_6846_().m_11259_(blow.by());
        if (by != null) {
            Say.to(by, Say.Look.BOUNTY, player.m_36316_().getName(), "ran from the world, and left their purse where they stood");
        }
    }
}
