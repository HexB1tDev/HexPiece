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
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitKit;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.FruitSea;
import com.hexhaki.piece.PieceEffects;
import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.find.EternalPoseItem;
import com.hexhaki.piece.find.FindRules;
import com.hexhaki.piece.find.ImpactDialItem;
import com.hexhaki.piece.find.SeastoneCuffsItem;
import com.hexhaki.piece.find.VivreCardItem;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CFind;
import com.hexhaki.piece.npc.SeaFighter;
import com.hexhaki.piece.wanted.WantedRules;
import com.hexhaki.piece.world.IslandField;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * What the sea's four small finds do (find/FindRules): the Seastone Cuffs shut on somebody, a blow taken into the Impact Dial and given back, a
 * Vivre Card's pieces told where their maker is, an Eternal Pose set to its island. How long the cuffs and the dial rest is kept by player, not
 * by the thing in the hand, so a second one or a new login shortens nothing.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class FindsServer {
    /** A dial held up: until when, in which hand. */
    private record Guard(long until, InteractionHand hand) {
    }

    private static final Map<UUID, Long> CUFFS = WorldMemory.of(new HashMap<>());
    /** When each one bound can be bound again. */
    private static final Map<UUID, Long> FREE = WorldMemory.times(new HashMap<>());
    private static final Map<UUID, Long> DIALS = WorldMemory.of(new HashMap<>());
    private static final Map<UUID, Guard> GUARDS = WorldMemory.of(new HashMap<>());
    /** When each dial's holder took a blow in: the same click never lets it out again. */
    private static final Map<UUID, Long> TAKEN = WorldMemory.of(new HashMap<>());
    /** Blows on their way out of a dial: when, from which hand (the arm is thrust out first). */
    private static final Map<UUID, Guard> THRUST = WorldMemory.of(new HashMap<>());
    /** When each holder was last told of a piece that caught fire. */
    private static final Map<UUID, Long> WARNED = WorldMemory.of(new HashMap<>());
    private static final int WARNS = 1200;
    /** What a blast leaves of the blow for whoever is not its nearest. */
    private static final float OTHERS = 0.4F;
    /** The name a player's last sheet is kept under (server/Payouts: when it was made). */
    private static final String SHEET = "vivre";

    private FindsServer() {
    }

    private static long rests(Map<UUID, Long> until, Entity who, long now) {
        long left = until.getOrDefault(who.m_20148_(), 0L) - now;
        return left > FindRules.CUFFS_REST ? 0L : Math.max(0L, left);
    }

    private static String seconds(long ticks) {
        long s = (ticks + 19L) / 20L;
        return s + (s == 1L ? " second" : " seconds");
    }

    // ------------------------------------------------------------------------------------------------------------------ the Seastone Cuffs

    /** Used on somebody: before any talk, gift or saddle of theirs. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void used(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        if (!(player.m_21120_(event.getHand()).m_41720_() instanceof SeastoneCuffsItem)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (player instanceof ServerPlayer p) {
            bind(p, event.getTarget());
        }
    }

    /** {@code p} claps the cuffs on {@code target}, if they can be. */
    private static void bind(ServerPlayer p, Entity target) {
        long now = p.m_9236_().m_46467_();
        String no = refused(p, target, now);
        if (no != null) {
            if (!no.isEmpty()) {
                Say.hint(p, Say.Look.EVENT, no);
            }
            return;
        }
        LivingEntity body = (LivingEntity) target;
        CUFFS.put(p.m_20148_(), now + FindRules.CUFFS_REST);
        FREE.put(body.m_20148_(), now + FindRules.FREE);
        p.m_36335_().m_41524_(PieceItems.SEASTONE_CUFFS.get(), FindRules.CUFFS_REST);
        body.m_7292_(new MobEffectInstance(PieceEffects.SEASTONE.get(), FindRules.BOUND, 0, false, false, true));
        FruitUtil.animate(p, "find_cuffs_snap", 2);
        PieceNetwork.around(body, S2CFind.bound(body, FindRules.BOUND));
        vanilla(body, "item.trident.hit_ground", 0.9F, 1.35F);
        vanilla(body, "block.chain.place", 1.2F, 0.8F);
        if (body instanceof ServerPlayer t) {
            sleeps(t);
            Say.hint(t, Say.Look.EVENT, "Seastone! Your fruit sleeps for " + seconds(FindRules.BOUND));
        } else {
            body.m_6469_(StyleCombat.of(p), 1.0F); // a pirate who is laid in irons knows by whom
        }
        Say.hint(p, Say.Look.EVENT, body.m_5446_().getString() + " is bound for " + seconds(FindRules.BOUND));
    }

    /** Why {@code p} cannot bind {@code target} at {@code now}; "" where nothing need be said; null: they can. */
    private static String refused(ServerPlayer p, Entity target, long now) {
        if (!(target instanceof LivingEntity body) || !body.m_6084_() || body == p || p.m_5833_()) {
            return "";
        }
        if (Math.sqrt(p.m_20280_(body)) > FindRules.REACH + body.m_20205_() * 0.5) {
            return "";
        }
        long rest = rests(CUFFS, p, now);
        if (rest > 0L) {
            return "The cuffs rest for " + seconds(rest);
        }
        if (BossGuard.immovable(body)) {
            return "Nothing holds them";
        }
        if (body instanceof ServerPlayer t) {
            if (!p.m_7099_(t) || !FruitUtil.foe(p, t) || t.m_150110_().f_35937_ || t.m_5833_()) {
                return "The cuffs are for foes";
            }
            if (!FruitData.owns(t) && !GearData.hasFruit(t)) {
                return t.m_7755_().getString() + " has eaten no fruit";
            }
        } else if (!(body instanceof SeaFighter f)) {
            return "The cuffs fit a pirate or a Marine";
        } else if (!FruitUtil.foe(p, f) || f.following() || !ShipFamily.homeOf(f).isEmpty()) {
            return "The cuffs are for foes";
        }
        long free = rests(FREE, body, now);
        return free > 0L ? body.m_5446_().getString() + " cannot be bound again for " + seconds(free) : null;
    }

    /** What {@code t}'s fruit does now ends, as it does when the sea closes over them. */
    private static void sleeps(ServerPlayer t) {
        if (FruitData.owns(t)) {
            FruitKit kit = FruitServer.kit(t);
            if (kit != null) {
                kit.cancel(t);
            }
        }
        if (GearData.hasFruit(t)) {
            GearServerController.cancelAll(t);
        }
    }

    /** Whoever comes to see somebody bound sees the cuffs on them. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof LivingEntity body && FruitSea.cuffed(body) && event.getEntity() instanceof ServerPlayer viewer) {
            PieceNetwork.sendTo(viewer, S2CFind.bound(body, body.m_21124_(PieceEffects.SEASTONE.get()).m_19557_()));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the Impact Dial

    /** The dial in {@code hand} is used: held up to a blow, or, with one in it, let go. */
    public static void dial(ServerPlayer p, ItemStack stack, InteractionHand hand) {
        long now = p.m_9236_().m_46467_();
        if (p.m_5833_() || Clashes.staggered(p, now) || HakiFalls.down(p) || Rage.grieving(p) || NikaAwakening.on(p)) {
            return;
        }
        float blow = ImpactDialItem.blow(stack, now);
        if (blow > 0.0F) {
            if (!THRUST.containsKey(p.m_20148_()) && now - TAKEN.getOrDefault(p.m_20148_(), Long.MIN_VALUE / 2) >= 6L) {
                rest(p, now, FindRules.THRUST + FindRules.DIAL_REST);
                THRUST.put(p.m_20148_(), new Guard(now + FindRules.THRUST, hand));
                FruitUtil.animate(p, "find_dial_blast", 2);
            }
            return;
        }
        long rest = rests(DIALS, p, now);
        if (rest > 0L) {
            Say.hint(p, Say.Look.EVENT, "The dial rests for " + seconds(rest));
            return;
        }
        GUARDS.put(p.m_20148_(), new Guard(now + FindRules.GUARD, hand));
        rest(p, now, FindRules.GUARD + FindRules.MISSED);
        FruitUtil.animate(p, "find_dial_raise", 2);
        vanilla(p, "item.armor.equip_turtle", 0.8F, 1.3F);
    }

    /** {@code p}'s dials, all of them, rest for {@code ticks} from {@code now}. */
    private static void rest(ServerPlayer p, long now, int ticks) {
        DIALS.put(p.m_20148_(), now + ticks);
        p.m_36335_().m_41524_(PieceItems.IMPACT_DIAL.get(), ticks);
    }

    /** A blow at somebody who holds a dial up to it goes into the dial, once every dodge has had its say. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void swallowed(LivingAttackEvent event) {
        if (!GUARDS.isEmpty() && event.getEntity() instanceof ServerPlayer p) {
            Guard guard = GUARDS.get(p.m_20148_());
            long now = p.m_9236_().m_46467_();
            if (guard != null && (now > guard.until || guard.until > now + FindRules.GUARD)) {
                GUARDS.remove(p.m_20148_());
            } else if (guard != null && takes(p, event)) {
                ItemStack stack = p.m_21120_(guard.hand);
                GUARDS.remove(p.m_20148_());
                if (stack.m_41720_() instanceof ImpactDialItem && ImpactDialItem.blow(stack, now) <= 0.0F) {
                    event.setCanceled(true);
                    take(p, stack, event.getAmount(), now);
                }
            }
        }
        if (!event.isCanceled() && !(event.getSource().m_7639_() instanceof Player) && event.getSource().m_7639_() instanceof LivingEntity by && FruitSea.bound(by)) {
            event.setCanceled(true); // hands in irons
        }
    }

    /** Whether the blow of {@code event} is one a dial can take: somebody's, from in front of {@code p}. */
    private static boolean takes(ServerPlayer p, LivingAttackEvent event) {
        Entity by = event.getSource().m_7639_();
        Entity direct = event.getSource().m_7640_();
        if (!(by instanceof LivingEntity) || by == p || event.getAmount() < 1.0F || event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return false;
        }
        Entity from = direct != null ? direct : by;
        Vec3 look = p.m_20154_();
        double dx = from.m_20185_() - p.m_20185_();
        double dz = from.m_20189_() - p.m_20189_();
        return dx * dx + dz * dz < 0.25 || dx * look.f_82479_ + dz * look.f_82481_ > 0.0;
    }

    private static void take(ServerPlayer p, ItemStack stack, float amount, long now) {
        float kept = (float) FindRules.kept(amount);
        ImpactDialItem.keep(stack, kept, now);
        TAKEN.put(p.m_20148_(), now);
        rest(p, now, 6);
        FruitUtil.animate(p, "find_dial_take", 2);
        Vec3 way = p.m_20154_();
        PieceNetwork.around(p, S2CFind.swallow(p, mouth(p), way, kept, p.m_217043_().m_188503_(1 << 20)));
        PieceSounds.tone(p, "piece.gura.whoosh", 1.0F, 1.5F);
        vanilla(p, "item.shield.block", 0.9F, 0.7F);
    }

    @SubscribeEvent
    public static void dialTick(TickEvent.PlayerTickEvent event) {
        if (THRUST.isEmpty() || event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer p)) {
            return;
        }
        Guard out = THRUST.get(p.m_20148_());
        long now = p.m_9236_().m_46467_();
        if (out == null || now < out.until && out.until <= now + FindRules.THRUST) {
            return;
        }
        THRUST.remove(p.m_20148_());
        ItemStack stack = p.m_21120_(out.hand);
        float blow = stack.m_41720_() instanceof ImpactDialItem ? ImpactDialItem.blow(stack, now) : 0.0F;
        if (blow > 0.0F && p.m_6084_()) {
            blast(p, stack, blow);
        }
    }

    /** Where the shell's mouth is as {@code p} holds it out. */
    private static Vec3 mouth(ServerPlayer p) {
        Vec3 look = p.m_20154_();
        Vec3 eye = p.m_146892_();
        double flat = Math.max(1.0E-3, Math.hypot(look.f_82479_, look.f_82481_));
        return new Vec3(eye.f_82479_ + look.f_82479_ * 0.85 - look.f_82481_ / flat * 0.26, eye.f_82480_ + look.f_82480_ * 0.85 - 0.30, eye.f_82481_ + look.f_82481_ * 0.85 + look.f_82479_ / flat * 0.26);
    }

    private static void blast(ServerPlayer p, ItemStack stack, float blow) {
        if (!(p.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        ImpactDialItem.keep(stack, 0.0F, 0L);
        Vec3 from = mouth(p);
        Vec3 way = p.m_20154_();
        List<LivingEntity> met = new ArrayList<>();
        for (LivingEntity body : level.m_45976_(LivingEntity.class, p.m_20191_().m_82400_(FindRules.BLAST + 2.0))) {
            double dx = body.m_20185_() - from.f_82479_;
            double dy = body.m_20186_() + body.m_20206_() * 0.5 - from.f_82480_;
            double dz = body.m_20189_() - from.f_82481_;
            if (body != p && body.m_6084_() && FindRules.struck(dx, dy, dz, Math.max(body.m_20205_(), body.m_20206_()) * 0.5, way.f_82479_, way.f_82480_, way.f_82481_)
                && FruitUtil.foe(p, body) && p.m_142582_(body)) {
                met.add(body);
            }
        }
        met.sort(Comparator.comparingDouble(p::m_20280_));
        for (LivingEntity body : met) {
            float share = body == met.get(0) ? blow : blow * OTHERS;
            body.f_19802_ = 0;
            boolean hurt = body.m_6469_(PvpDamage.given(StyleCombat.of(p)), share);
            if (hurt && !BossGuard.immovable(body)) {
                double s = FindRules.shove(blow, Math.sqrt(p.m_20280_(body)));
                StyleCombat.push(body, new Vec3(way.f_82479_ * s, Math.max(0.28, way.f_82480_ * s + 0.18), way.f_82481_ * s));
            }
        }
        PieceNetwork.around(p, S2CFind.blast(p, from, way, blow, p.m_217043_().m_188503_(1 << 20)));
        PieceSounds.tone(p, "piece.gura.boom", 0.9F, 1.35F);
        PieceSounds.tone(p, "piece.gura.whoosh", 1.0F, 0.8F);
        ConquerorAura.mixed(p, from.m_82549_(way.m_82490_(2.4)), 2.8, 9, -1.0);
    }

    // ------------------------------------------------------------------------------------------------------------------ the Vivre Card

    /** The blank sheet {@code stack} becomes {@code p}'s: itself the first piece of it, the others into their pack; the last sheet's pieces crumble. */
    public static void tear(ServerPlayer p, ItemStack stack) {
        ServerLevel level = (ServerLevel) p.m_9236_();
        long made = Payouts.mark(level, p.m_20148_(), SHEET);
        for (int i = 0; i < FindRules.PIECES; i++) {
            ItemStack piece = i == 0 ? stack : new ItemStack(PieceItems.VIVRE_CARD.get(), 1);
            CompoundTag tag = piece.m_41783_() == null ? new CompoundTag() : piece.m_41783_();
            tag.m_128359_(VivreCardItem.MAKER, p.m_20148_().toString());
            tag.m_128359_(VivreCardItem.NAME, p.m_7755_().getString());
            tag.m_128356_(VivreCardItem.MADE, made);
            piece.m_41751_(tag);
            com.hexhaki.piece.treasure.FoundItem.told(piece);
            if (i > 0 && !p.m_150109_().m_36054_(piece)) {
                p.m_36176_(piece, false);
            }
        }
        vanilla(p, "item.book.page_turn", 1.0F, 0.8F);
        vanilla(p, "block.wool.break", 0.6F, 1.5F);
        Say.hint(p, Say.Look.TREASURE, "Torn in " + FindRules.PIECES + ": give your friends a piece");
    }

    /** The piece {@code stack} in {@code p}'s pack is told where its maker is and how they fare, or crumbles if they have made a new sheet since. */
    public static void points(ServerPlayer p, ItemStack stack) {
        UUID maker = VivreCardItem.maker(stack);
        CompoundTag tag = stack.m_41783_();
        ServerLevel level = (ServerLevel) p.m_9236_();
        String name = tag.m_128461_(VivreCardItem.NAME);
        if (Payouts.at(level, maker, SHEET) != tag.m_128454_(VivreCardItem.MADE)) {
            stack.m_41774_(1);
            Say.hint(p, Say.Look.EVENT, "A piece of " + name + "'s old Vivre Card crumbles");
            return;
        }
        ServerPlayer of = level.m_7654_().m_6846_().m_11259_(maker);
        boolean lost = of == null || of.m_9236_() != level || of.m_5833_();
        boolean burns = !lost && of.m_21223_() < of.m_21233_() * FindRules.BURNS;
        boolean burnt = tag.m_128471_(VivreCardItem.BURNS);
        set(tag, VivreCardItem.LOST, lost);
        set(tag, VivreCardItem.BURNS, burns);
        if (!lost) {
            double far = Math.sqrt(of.m_20280_(p));
            put(tag, VivreCardItem.X, FindRules.told(of.m_20185_(), far));
            put(tag, VivreCardItem.Z, FindRules.told(of.m_20189_(), far));
        }
        long now = level.m_46467_();
        if (burns && !burnt && of != p && now - WARNED.getOrDefault(p.m_20148_(), Long.MIN_VALUE / 2) >= WARNS) {
            WARNED.put(p.m_20148_(), now);
            Say.hint(p, Say.Look.EVENT, name + "'s Vivre Card is burning");
            vanilla(p, "item.firecharge.use", 0.5F, 1.4F);
        }
    }

    /** (Only what has changed is written: a stack that is written on goes over the wire.) */
    private static void set(CompoundTag tag, String name, boolean value) {
        if (tag.m_128471_(name) != value) {
            tag.m_128379_(name, value);
        }
    }

    private static void put(CompoundTag tag, String name, int value) {
        if (!tag.m_128441_(name) || tag.m_128451_(name) != value) {
            tag.m_128405_(name, value);
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the Eternal Pose

    /** The pose {@code stack} takes to the island {@code p} stands on. */
    public static void sets(ServerPlayer p, ItemStack stack) {
        if (p.m_9236_() instanceof ServerLevel level && level.m_46472_() == Level.f_46428_) {
            long island = WantedRules.island(p.m_20185_(), p.m_20189_());
            double[] is = WantedServer.shape(level, island);
            if (is != null && Math.hypot(p.m_20185_() - is[0], p.m_20189_() - is[1]) < IslandField.coast(is, Math.atan2(p.m_20189_() - is[1], p.m_20185_() - is[0])) + 8.0) {
                String name = IslandServer.name(level, island);
                CompoundTag tag = stack.m_41783_() == null ? new CompoundTag() : stack.m_41783_();
                tag.m_128359_(EternalPoseItem.ISLAND, name);
                tag.m_128405_(EternalPoseItem.X, (int) Math.round(is[0]));
                tag.m_128405_(EternalPoseItem.Z, (int) Math.round(is[1]));
                stack.m_41751_(tag);
                vanilla(p, "item.lodestone_compass.lock", 1.0F, 1.0F);
                Say.hint(p, Say.Look.TREASURE, "The needle takes to " + name + " and will not let go");
                return;
            }
        }
        Say.hint(p, Say.Look.EVENT, "The needle finds no island under you");
    }

    /** How many times as fast the trade wind rises in {@code ship}'s sails: whoever is at her helm carries a pose set to an island she steers for. */
    public static double wind(FleetShip ship, double x, double z, double yaw) {
        for (Entity rider : ship.m_20197_()) {
            if (rider instanceof ServerPlayer p && ship.stationOf(p) == 0) {
                double pelt = TroveServer.wind(p);
                for (int i = 0; i < p.m_150109_().m_6643_(); i++) {
                    ItemStack stack = p.m_150109_().m_8020_(i);
                    if (stack.m_41720_() instanceof EternalPoseItem && EternalPoseItem.set(stack)
                        && FindRules.steers(stack.m_41783_().m_128451_(EternalPoseItem.X) - x, stack.m_41783_().m_128451_(EternalPoseItem.Z) - z, yaw)) {
                        return Math.max(pelt, FindRules.WIND);
                    }
                }
                return pelt;
            }
        }
        return 1.0;
    }

    // ------------------------------------------------------------------------------------------------------------------

    /** One of the game's own sounds at {@code body}. */
    private static void vanilla(LivingEntity body, String name, float volume, float pitch) {
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", name));
        if (sound != null) {
            body.m_9236_().m_6263_(null, body.m_20185_(), body.m_20186_() + 1.0, body.m_20189_(), sound, SoundSource.PLAYERS, volume, pitch);
        }
    }
}
