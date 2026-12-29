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
import com.hexhaki.piece.fleet.FloatingCrate;
import com.hexhaki.piece.jewel.Trove;
import com.hexhaki.piece.jewel.TroveItem;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CAlert;
import com.hexhaki.piece.ui.AlertView;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The ten named treasures (jewel/Trove) on the server: how often one lies in a share, each player's luck counted by itself and kept with the world;
 * the whole server told when one is found; one worn at a time, kept in the profile and staying on its wearer through a death; and the one small thing
 * each does. None of them touches a blow: what they change is the dark, the breath, a step, a fall, a mast's wind, who takes notice.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class TroveServer {
    private static final String DATA = "hexpiece_troves";
    /** In the profile's root: the item worn. */
    private static final String WORN = "Trove";
    /** Until another is put on (ticks). */
    private static final int AGAIN = 10;
    /** How often what they do is looked after (ticks), how long the light of the halo is given for, and when it is given again: before the last ten seconds, in which it would flicker. */
    private static final int EVERY = 20;
    private static final int LIGHT = 600;
    private static final int DIMS = 260;
    /** How far off a hunter still counts, and from one heartbeat of the dragon's eye to the next (blocks, ticks). */
    private static final double HUNTED = 32.0;
    private static final long BEATS = 600L;
    /** How long a chest floats before the Krakenling reaches for it (ticks): whoever sank the ship has the first hand on it. */
    private static final int FLOATS = 100;
    private static final UUID STEP = UUID.fromString("5b0b3c2e-7f0e-4f1b-9a5e-2d3f6c1a8e71");

    /** What each player online wears, read once; whose eye is open, and when it last beat. */
    private static final Map<UUID, Trove> ON = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Boolean> AWAKE = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Long> BEAT = WorldMemory.of(new HashMap<>());

    private TroveServer() {
    }

    // ---------------------------------------------------------------------------------------------------------------- found

    /** How many times each player has missed each of the ten since they first tried; -1: they have found it. */
    static final class Luck extends WorldData {
        final Map<UUID, Map<String, Integer>> missed = new HashMap<>();

        static Luck load(CompoundTag tag) {
            Luck luck = new Luck();
            for (String who : tag.m_128431_()) {
                try {
                    Map<String, Integer> had = luck.missed.computeIfAbsent(UUID.fromString(who), id -> new HashMap<>());
                    CompoundTag all = tag.m_128469_(who);
                    for (String what : all.m_128431_()) {
                        had.put(what, all.m_128451_(what));
                    }
                } catch (IllegalArgumentException other) {
                    // no player's name
                }
            }
            return luck;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            this.missed.forEach((who, had) -> {
                CompoundTag all = new CompoundTag();
                had.forEach(all::m_128405_);
                tag.m_128365_(who.toString(), all);
            });
            return tag;
        }

        /** One more try of {@code who} for {@code t} from a foe at {@code depth}: whether it is theirs, their luck counted on. */
        boolean tries(UUID who, Trove t, int depth, java.util.function.DoubleSupplier roll) {
            Map<String, Integer> had = this.missed.computeIfAbsent(who, id -> new HashMap<>());
            int missed = had.getOrDefault(t.key, 0);
            boolean found = t.found(missed, depth, roll);
            had.put(t.key, found || missed < 0 ? -1 : missed + 1);
            return found;
        }
    }

    /**
     * What the share of {@code who} in the fall of {@code source} (Trove.source: "boss:kraken") holds of the ten, woken at {@code depth} of the Dread;
     * empty: nothing this time. To be asked once for every share paid, and only for one that is paid.
     */
    static ItemStack seek(ServerLevel level, UUID who, String source, int depth) {
        Trove t = Trove.from(source);
        if (t == null) {
            return ItemStack.f_41583_;
        }
        Luck luck = level.m_7654_().m_129783_().m_8895_().m_164861_(Luck::load, Luck::new, DATA);
        boolean found = luck.tries(who, t, depth, level.m_213780_()::m_188500_);
        luck.m_77762_();
        if (!found) {
            return ItemStack.f_41583_;
        }
        ItemStack out = new ItemStack(PieceItems.TROVES.get(t).get(), 1);
        CompoundTag tag = new CompoundTag();
        tag.m_128379_(TroveItem.FRESH, true);
        out.m_41751_(tag);
        return out;
    }

    /** {@code p} holds {@code stack}, which nobody had found: it bears their name from now on, and the whole server hears of it. */
    public static void finds(ServerPlayer p, ItemStack stack) {
        Trove t = TroveItem.of(stack);
        CompoundTag tag = stack.m_41783_();
        if (t != null && tag != null && tag.m_128471_(TroveItem.FRESH)) {
            stamp(tag, p);
            told(p, t);
        }
    }

    private static void stamp(CompoundTag tag, ServerPlayer p) {
        tag.m_128473_(TroveItem.FRESH);
        tag.m_128359_(TroveItem.FINDER, p.m_36316_().getName());
    }

    /** {@code p} opens a chest that holds {@code contents} (a BlockEntityTag): one of the ten in it is found the moment its lid is up. */
    public static void opened(ServerPlayer p, CompoundTag contents) {
        ListTag items = contents.m_128437_("Items", 10);
        for (int i = 0; i < items.size(); i++) {
            CompoundTag one = items.m_128728_(i);
            String id = one.m_128461_("id");
            Trove t = Trove.item(id);
            if (t != null && one.m_128469_("tag").m_128471_(TroveItem.FRESH)) {
                stamp(one.m_128469_("tag"), p);
                told(p, t);
            }
        }
    }

    private static void told(ServerPlayer finder, Trove t) {
        PieceNetwork.sendTo(finder, S2CAlert.of(AlertView.Kind.LEGEND, "A NAMED TREASURE", t.label, t.perk, "Taken from " + t.from + ". Use it to wear it"));
        sound(finder, "ui.toast.challenge_complete", 0.9F, 1.0F);
        Quests.post(finder, com.hexhaki.piece.quest.Deed.TROVE, t.name().toLowerCase(java.util.Locale.ROOT), 1);
        String line = Say.line(Say.Look.TREASURE, finder.m_36316_().getName() + " found " + (t.label.startsWith("The ") ? "the " + t.label.substring(4) : "the " + t.label), "taken from " + t.from);
        for (ServerPlayer p : ((ServerLevel) finder.m_9236_()).m_7654_().m_6846_().m_11314_()) {
            Say.raw(p, line);
            if (p != finder) {
                sound(p, "block.bell.use", 0.7F, 0.8F);
            }
        }
    }

    /** One of the game's own sounds for {@code p} alone. */
    private static void sound(ServerPlayer p, String name, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", name));
        if (sound != null) {
            p.m_6330_(sound, SoundSource.PLAYERS, volume, pitch);
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- worn

    private static ItemStack kept(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        return root.m_128441_(WORN) ? ItemStack.m_41712_(root.m_128469_(WORN)) : ItemStack.f_41583_;
    }

    /** What {@code player} wears, or null. */
    public static Trove worn(ServerPlayer player) {
        UUID id = player.m_20148_();
        if (!ON.containsKey(id)) {
            ON.put(id, TroveItem.of(kept(player)));
        }
        return ON.get(id);
    }

    /** What everyone who sees {@code player} is told of it (network/S2CProfile): Trove.code, and Trove.OPEN while the dragon's eye is. */
    static int told(ServerPlayer player) {
        return Trove.code(worn(player)) | (AWAKE.getOrDefault(player.m_20148_(), false) ? Trove.OPEN : 0);
    }

    /** {@code player} uses the treasure {@code stack} in hand: on with it, the one worn before back into the pack. */
    public static void wear(ServerPlayer player, ItemStack stack) {
        Trove t = TroveItem.of(stack);
        if (t == null || player.m_5833_()) {
            return;
        }
        ItemStack old = kept(player);
        if (TroveItem.of(old) == t) {
            Say.hint(player, Say.Look.TREASURE, "You wear one already");
            return;
        }
        ItemStack one = stack.m_41777_();
        one.m_41764_(1);
        stack.m_41774_(1);
        ProfileServer.root(player).m_128365_(WORN, one.m_41739_(new CompoundTag()));
        player.m_36335_().m_41524_(one.m_41720_(), AGAIN);
        if (!old.m_41619_()) {
            WorkshopServer.give(player, old);
        }
        changed(player, t);
        JewelServer.clinks(player, null);
    }

    /** The log's "Wear it": the treasure with {@code key}, if {@code player} has it in the pack. */
    static void wear(ServerPlayer player, String key) {
        if (player.m_6084_()) {
            for (ItemStack stack : player.m_150109_().f_35974_) {
                Trove t = TroveItem.of(stack);
                if (t != null && t.key.equals(key)) {
                    wear(player, stack);
                    return;
                }
            }
        }
    }

    /** The log's "Take it off": back into the pack. */
    static void off(ServerPlayer player) {
        ItemStack old = player.m_6084_() ? kept(player) : ItemStack.f_41583_;
        if (!old.m_41619_()) {
            ProfileServer.root(player).m_128473_(WORN);
            WorkshopServer.give(player, old);
            changed(player, null);
            JewelServer.clinks(player, null);
        }
    }

    private static void changed(ServerPlayer player, Trove now) {
        Trove before = ON.put(player.m_20148_(), now);
        AWAKE.remove(player.m_20148_());
        if (before == Trove.HALO && now != Trove.HALO) {
            MobEffectInstance light = player.m_21124_(MobEffects.f_19611_);
            if (light != null && light.m_19571_() && light.m_19557_() <= LIGHT) {
                player.m_21195_(MobEffects.f_19611_); // (its own light, not a potion's)
            }
        }
        steps(player, now);
        ProfileServer.sync(player);
    }

    // ---------------------------------------------------------------------------------------------------------------- what each does

    /** The kasa's higher step, there while it is worn and gone with it. */
    private static void steps(ServerPlayer player, Trove worn) {
        AttributeInstance step = player.m_21051_(net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get());
        if (step != null && step.m_22111_(STEP) != null != (worn == Trove.KASA)) {
            ProgressServer.modifier(player, net.minecraftforge.common.ForgeMod.STEP_HEIGHT_ADDITION.get(), STEP, "HexPiece kasa", worn == Trove.KASA ? Trove.STEP : 0.0);
        }
    }

    @SubscribeEvent
    public static void trovesTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Trove t = worn(player);
        if (t == Trove.HORNS && player.m_20094_() > Trove.BURNS) {
            player.m_7311_(Trove.BURNS);
        }
        if ((player.f_19797_ + player.m_19879_()) % EVERY != 0) {
            return;
        }
        steps(player, t); // (a new body, after a death or a gate, has none)
        if (t == null || !player.m_6084_()) {
            return;
        }
        switch (t) {
            case HALO -> {
                MobEffectInstance light = player.m_21124_(MobEffects.f_19611_);
                if (light == null || light.m_19557_() < DIMS) { // (a potion's own light is left alone while it lasts)
                    player.m_7292_(new MobEffectInstance(MobEffects.f_19611_, LIGHT, 0, true, false, false));
                }
            }
            case TIDE -> {
                if (player.m_20146_() < player.m_6062_()) {
                    player.m_20301_(player.m_6062_());
                }
            }
            case EYE -> {
                if (AWAKE.getOrDefault(player.m_20148_(), false) && !hunted(player)) {
                    AWAKE.remove(player.m_20148_());
                    ProfileServer.sync(player);
                }
            }
            case KRAKENLING -> reaches(player);
            default -> {
            }
        }
    }

    private static boolean hunted(ServerPlayer player) {
        for (Mob mob : player.m_9236_().m_45976_(Mob.class, player.m_20191_().m_82400_(HUNTED))) {
            if (mob.m_5448_() == player && mob.m_6084_()) {
                return true;
            }
        }
        return false;
    }

    /** Somebody sets out after whoever wears the dragon's eye: it opens, and beats once for its wearer. */
    @SubscribeEvent
    public static void trovesHunted(LivingChangeTargetEvent event) {
        if (event.getNewTarget() instanceof ServerPlayer player && event.getEntity() instanceof Mob mob && worn(player) == Trove.EYE
            && mob.m_20280_(player) < HUNTED * HUNTED && !AWAKE.getOrDefault(player.m_20148_(), false)) {
            AWAKE.put(player.m_20148_(), true);
            ProfileServer.sync(player);
            long now = player.m_9236_().m_46467_();
            if (now - BEAT.getOrDefault(player.m_20148_(), now - BEATS) >= BEATS) {
                BEAT.put(player.m_20148_(), now);
                sound(player, "entity.warden.heartbeat", 1.0F, 1.0F);
            }
        }
    }

    /** The Krakenling takes hold of one chest that floats near, if its wearer may have it, has room for it, and nobody else is as near to it. */
    private static void reaches(ServerPlayer player) {
        if (player.m_150109_().m_36062_() < 0) {
            return;
        }
        for (FloatingCrate crate : player.m_9236_().m_45976_(FloatingCrate.class, player.m_20191_().m_82400_(Trove.REACH))) {
            if (crate.f_19797_ < FLOATS || crate.reeling() || crate.m_213877_() || !crate.lets(player)) {
                continue;
            }
            boolean another = false;
            if (crate.keeper().isEmpty()) { // anybody's: only where nobody else could be after it
                for (ServerPlayer p : ((ServerLevel) player.m_9236_()).m_6907_()) {
                    another |= p != player && !p.m_5833_() && p.m_20280_(crate) < 2.0 * Trove.REACH * 2.0 * Trove.REACH;
                }
            }
            if (!another) {
                crate.fetched(player);
                return;
            }
        }
    }

    /** A fall does the epaulettes' wearer half its harm. */
    @SubscribeEvent
    public static void trovesFall(LivingFallEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && worn(player) == Trove.STAR) {
            event.setDamageMultiplier((float) (event.getDamageMultiplier() * Trove.FALL));
        }
    }

    /** Common monsters see the mask's wearer only from half as far; whoever is HexPiece's own is not fooled. */
    @SubscribeEvent
    public static void trovesSeen(LivingEvent.LivingVisibilityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getLookingEntity() instanceof Mob monster && monster instanceof Enemy && worn(player) == Trove.MASK) {
            ResourceLocation kind = ForgeRegistries.ENTITY_TYPES.getKey(monster.m_6095_());
            if (kind != null && !"hexhaki".equals(kind.m_135827_())) {
                event.modifyVisibility(Trove.SEEN);
            }
        }
    }

    /** How many times as fast the trade wind rises for {@code player} at a helm. */
    static double wind(ServerPlayer player) {
        return worn(player) == Trove.PELT ? Trove.WIND : 1.0;
    }

    @SubscribeEvent
    public static void trovesGone(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        UUID id = event.getEntity().m_20148_();
        ON.remove(id);
        AWAKE.remove(id);
        BEAT.remove(id);
    }
}
