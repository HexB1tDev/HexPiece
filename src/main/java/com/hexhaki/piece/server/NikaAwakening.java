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

import com.hexhaki.devilfruit.data.AbilityMode;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.network.GearAction;
import com.hexhaki.piece.OwnerSounds;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.gear.NikaWake;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Nika fruit's awakening ({@link NikaWake} has its beats, client/gear/NikaWakeFx shows it). The fruit's eater dies: the death does not
 * happen. The body falls flat and lies there, and from then until Gear 5 has taken hold nothing
 * reaches it: no blow, no push, no grab, no mount, no fire; nobody builds or digs beside it, and its owner neither walks, turns, uses,
 * throws nor opens anything. The Conqueror's lightning breaks out of it one strand at a time in the colour of its owner's will, it
 * comes back to life with them, stands up in Gear 2's crouch, and Gear 5 bursts out of it ({@link #turn}).
 * <p>A death is the only way into Gear 5: no key brings it. Once it is over the fruit rests for five minutes ({@link NikaWake#REST}), and
 * after that the next death awakens it again. A death in Gear 5, during the rest, in water or out of the world is a death like any other: the
 * rest is over with it, so that the next one awakens the fruit ({@link NikaWake#wakes}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class NikaAwakening {
    /** Nothing is built, dug or poured this near the body (blocks). */
    static final double NEAR = 5.0;
    /** The body is put back once it is this far from where it fell (blocks). */
    static final double DRIFT = 0.4;
    /** This far down a falling body is looked for the sea (blocks). */
    static final int SEA = 96;
    /** This far under the world the body is let go (blocks). */
    static final double UNDER = 24.0;
    /** How long no move answers once Gear 5 bursts out of the body (ticks). */
    static final int BUSY = 10;

    static final class Run {
        final ServerLevel level;
        final long start;
        final float yaw;
        double x;
        double z;
        boolean changing;

        Run(ServerLevel level, long start, float yaw, double x, double z) {
            this.level = level;
            this.start = start;
            this.yaw = yaw;
            this.x = x;
            this.z = z;
        }
    }

    private static final Map<UUID, Run> RUNS = WorldMemory.of(new ConcurrentHashMap<>());
    /** Until when (the world's time) nothing harms whoever just awakened. */
    private static final Map<UUID, Long> SAFE = WorldMemory.of(new ConcurrentHashMap<>());
    /** Until when (the world's time) the burst's own clip plays, before the walk's comes back. */
    private static final Map<UUID, Long> TURNING = WorldMemory.of(new ConcurrentHashMap<>());

    /** Those in Gear 5 as of the last tick. */
    private static final Set<UUID> GEARED = WorldMemory.of(ConcurrentHashMap.newKeySet());
    /** Those whose fruit rests, as they were last told. */
    private static final Set<UUID> RESTING = WorldMemory.of(ConcurrentHashMap.newKeySet());

    private NikaAwakening() {
    }

    // -------------------------------------------------------------------------------------------------- what others ask

    /** Whether {@code body} is awakening: nothing moves, stuns or harms it. */
    public static boolean on(Entity body) {
        return !RUNS.isEmpty() && body != null && RUNS.containsKey(body.m_20148_());
    }

    /** Whether no power of {@code player}'s answers (server/Powers): all through the awakening, until Gear 5 takes hold. */
    static boolean quiet(Player player) {
        Run run = RUNS.isEmpty() ? null : RUNS.get(player.m_20148_());
        return run != null && !run.changing;
    }

    /** In {@code GearServerController.onAction}, ahead of the giant's grab: no key brings Gear 5, only a death does ({@link #dies}). */
    public static boolean action(ServerPlayer player, GearAction action) {
        return action == GearAction.GEAR_FIVE_TOGGLE && !GearData.flag(player, "gear5") || com.hexhaki.patch.GiantGrab.action(player, action);
    }

    /** Gear 5's own key (in place of the original's {@code GearServerController.toggleGearFive}): it ends Gear 5, and nothing else. */
    public static void toggle(ServerPlayer player) {
        if (GearData.flag(player, "gear5")) {
            TURNING.remove(player.m_20148_());
            GearServerController.endGearFive(player, true);
        }
    }

    /** What is left of the fruit's rest after Gear 5 (ticks). */
    static long rest(ServerPlayer player) {
        return HakiServerController.noCooldowns(player) ? 0L : Math.max(0L, GearData.longValue(player, "cd_awaken") - player.m_9236_().m_46467_());
    }

    /** In place of the original's {@code GearServerController.tickTransform}: a body saved halfway through that change is simply in Gear 5. */
    public static void settle(ServerPlayer player) {
        turn(player);
    }

    /**
     * Gear 5 takes hold: the body curls up and bursts open white, in a whirl of cartoon smoke and stars (client/gear/NikaWakeFx,
     * gomu/GomuArt.turned) on one deep drum. It is in Gear 5 from the first tick, and free to move all through.
     */
    static void turn(ServerPlayer player) {
        long now = player.m_9236_().m_46467_();
        GomuMoves.end(player, true);
        GearData.flag(player, "gear5", true);
        GearData.integer(player, "transformTick", 0);
        GearData.longValue(player, "lockUntil", now + BUSY);
        TURNING.put(player.m_20148_(), now + NikaWake.BURST_CLIP);
        HakiServerController.animate(player, "nika_turn", 2);
        PieceNetwork.around(player, new S2CUoFx(NikaWake.BURST, 0, player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), 0.0F, 0.0F,
            0.0F, 0.0F, 0.0F, 0.0F, 0.0F, player.m_217043_().m_188503_(1 << 20)));
        sound(player, GearSounds.DRUM_BIG, 1.5F, 0.95F);
        sound(player, GearSounds.GOOF_POP, 1.0F, 0.8F);
        ConquerorAura.mixed(player, player.m_20182_().m_82520_(0.0, 1.0, 0.0), 1.6, 2, -1.0);
        GearServerController.award(player, 15);
        GearServerController.impulse(player, -0.3F);
        GearServerController.broadcast(player);
        GearServerController.sync(player);
    }

    /** Whether Gear 5 is bursting out of {@code player} right now. */
    static boolean turning(ServerPlayer player) {
        return !TURNING.isEmpty() && TURNING.containsKey(player.m_20148_());
    }

    /** The fruit's rest over at once (a death, the fruit lost, an operator's word): the next death awakens it. */
    static void sleep(ServerPlayer player) {
        GearData.longValue(player, "cd_awaken", 0L);
        RESTING.remove(player.m_20148_());
    }

    // -------------------------------------------------------------------------------------------------- the death that is not one

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dies(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (on(player)) {
            if (fallen(player)) {
                over(player, false);
                return;
            }
            event.setCanceled(true);
            player.m_21153_(1.0F);
            return;
        }
        if (GearData.hasFruit(player) && !player.m_5833_()
            && NikaWake.wakes(GearData.flag(player, "gear5"), rest(player), fallen(player) || drowned(player))) {
            event.setCanceled(true);
            begin(player);
        }
    }

    /** A death that is one: the rest is over with it and the fruit sleeps, whatever Gear 5's own end just wrote (it ends on this event too). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && GearData.hasFruit(player)) {
            GEARED.remove(player.m_20148_());
            sleep(player);
        }
    }

    /** Gear 5 ended, however it did: the fruit rests from here, five minutes whatever its Tempo. */
    static void rests(ServerPlayer player) {
        boolean on = GearData.hasFruit(player) && GearData.flag(player, "gear5");
        if (on) {
            GEARED.add(player.m_20148_());
        } else if (!GEARED.isEmpty() && GEARED.remove(player.m_20148_()) && player.m_6084_() && GearData.hasFruit(player)) {
            GearData.longValue(player, "cd_awaken", player.m_9236_().m_46467_() + NikaWake.REST);
        }
        if (player.f_19797_ % 20 == 0 && !on && player.m_6084_() && GearData.hasFruit(player)) {
            boolean resting = rest(player) > 0;
            if (resting && RESTING.add(player.m_20148_())) {
                player.m_5661_(Component.m_237113_("\u00a77The fruit rests for five minutes \u00b7 a death before then is final."), true);
            } else if (!resting && RESTING.remove(player.m_20148_())) {
                player.m_5661_(Component.m_237113_("\u00a7fThe fruit is rested \u00b7 the next death awakens it."), true);
            }
        }
    }

    /** Whether {@code player} is out of the world, under it. */
    static boolean fallen(ServerPlayer player) {
        return player.m_20186_() < player.m_9236_().m_141937_() - UNDER;
    }

    /** Whether the sea takes {@code player}: in water, or falling with nothing but water below. The fruit does not wake there: a death it stays, and the fruit sleeps on. */
    static boolean drowned(ServerPlayer player) {
        if (player.m_20069_()) {
            return true;
        }
        if (player.m_20096_() || com.hexhaki.piece.fleet.Decks.onShip(player)) {
            return false;
        }
        BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (int down = 0; down <= SEA; down++) {
            at.m_122169_(player.m_20185_(), player.m_20186_() - down, player.m_20189_());
            net.minecraft.world.level.block.state.BlockState there = player.m_9236_().m_8055_(at);
            if (there.m_60819_().m_205070_(net.minecraft.tags.FluidTags.f_13131_)) {
                return true;
            }
            if (!there.m_60812_(player.m_9236_(), at).m_83281_()) {
                return false;
            }
        }
        return false;
    }

    /** The awakening from its first beat. */
    static void begin(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level) || on(player)) {
            return;
        }
        BajrangGun.forget(player);
        StormBolt.forget(player);
        GomuMoves.end(player, true);
        GearServerController.cancelAll(player);
        HakiFalls.lift(level, player);
        Knockdowns.lift(player);
        player.m_8127_();
        player.m_6915_();
        player.m_5810_();
        player.m_20095_();
        player.m_21153_(1.0F);
        player.m_20334_(0.0, Math.min(0.0, player.m_20184_().f_82480_), 0.0);
        player.f_19864_ = true;
        player.f_19789_ = 0.0F;
        long now = level.m_46467_();
        GearData.mode(player, AbilityMode.DEVIL_FRUIT);
        GearData.longValue(player, "lockUntil", now + NikaWake.TURN + 1);
        Run run = new Run(level, now, player.m_146908_(), player.m_20185_(), player.m_20189_());
        RUNS.put(player.m_20148_(), run);
        Pins.pin(player, now + NikaWake.OVER);
        HakiServerController.animate(player, "nika_fallen", 1);
        PieceNetwork.around(player, message(player, run, 0));
        GearServerController.broadcast(player);
        GearServerController.sync(player);
        for (net.minecraft.world.entity.Mob mob : level.m_45976_(net.minecraft.world.entity.Mob.class, player.m_20191_().m_82400_(32.0))) {
            if (mob.m_5448_() == player) {
                mob.m_6710_(null); // what killed it leaves the body where it lies
            }
        }
    }

    static S2CUoFx message(ServerPlayer player, Run run, int over) {
        return new S2CUoFx(NikaWake.FX, 0, player.m_19879_(), run.x, player.m_20186_(), run.z, run.yaw, 0.0F, 0.0F, over, 0.0F, 0.0F, 0.0F,
            (int) Math.max(0L, run.level.m_46467_() - run.start));
    }

    /** The awakening over ({@code whole}: to its end; else cut short, by leaving or by falling out of the world). */
    static void over(ServerPlayer player, boolean whole) {
        Run run = RUNS.remove(player.m_20148_());
        if (run == null) {
            return;
        }
        Pins.unpin(player);
        PieceNetwork.around(player, message(player, run, 1));
        if (!whole) {
            song(player, run, 1);
        }
        if (whole) {
            SAFE.put(player.m_20148_(), run.level.m_46467_() + NikaWake.SAFE);
        } else {
            GearData.longValue(player, "lockUntil", 0L);
            HakiServerController.animate(player, "__clear__", 2);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        rests(player);
        Long until = TURNING.isEmpty() ? null : TURNING.get(player.m_20148_());
        if (until != null && player.m_9236_().m_46467_() >= until) {
            TURNING.remove(player.m_20148_());
            if (GearData.flag(player, "gear5") && !StarGun.busy(player) && !NikaWhip.busy(player) && !BajrangGun.active(player)) {
                HakiServerController.animate(player, NikaJump.idle(player), 5);
            }
        }
        Run run = RUNS.isEmpty() ? null : RUNS.get(player.m_20148_());
        if (run == null) {
            return;
        }
        long t = run.level.m_46467_() - run.start;
        if (player.m_9236_() != run.level || !player.m_6084_() || !GearData.hasFruit(player) || t < 0 || t > NikaWake.OVER + 200 || fallen(player)) {
            over(player, false);
            return;
        }
        try {
            step(player, run, (int) t);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the Nika fruit's awakening stopped", failure);
            player.m_21153_(player.m_21233_());
            over(player, false);
        }
    }

    /** Its song starts ({@code over} 0) or is cut short (1), for everyone within its reach, in any game mode (client/gear/NikaSong). */
    static void song(ServerPlayer player, Run run, int over) {
        S2CUoFx message = new S2CUoFx(NikaWake.SONG_FX, 0, player.m_19879_(), run.x, player.m_20186_(), run.z, 0.0F, 0.0F, 0.0F, over, 0.0F, 0.0F,
            0.0F, 0);
        for (ServerPlayer near : run.level.m_6907_()) {
            if (near == player || Math.hypot(near.m_20185_() - run.x, near.m_20189_() - run.z) <= NikaWake.SONG_REACH) {
                PieceNetwork.sendTo(near, message);
            }
        }
    }

    static void step(ServerPlayer player, Run run, int t) {
        hold(player, run);
        if (t == NikaWake.SONG) {
            song(player, run, 0);
        }
        for (int i = 0; i < NikaWake.HEART.length; i++) {
            if (t == (int) NikaWake.HEART[i][0]) {
                sound(player, GearSounds.DRUM, (float) NikaWake.HEART[i][1], 0.8F + 0.012F * i);
            }
        }
        for (int i = 0; i < NikaWake.STRANDS.length; i++) {
            if (t == NikaWake.STRANDS[i]) {
                // the life comes back with every strand of the lightning (client/gear/NikaWakeFx throws them)
                player.m_21153_(Math.max(player.m_21223_(), player.m_21233_() * (i + 1) / (NikaWake.STRANDS.length + 1)));
            }
        }
        if (t == NikaWake.RISE) {
            HakiServerController.animate(player, "nika_wake", 2);
            sound(player, OwnerSounds.STRETCH, 1.1F, 0.8F);
        }
        if (t == NikaWake.CROUCH) {
            player.m_21153_(player.m_21233_());
            sound(player, GearSounds.CRACK, 0.7F, 0.7F);
            sound(player, GearSounds.DRUM_BIG, 0.7F, 0.95F);
        }
        if (t == NikaWake.PUMPS[0]) {
            PowerTalk.great(player, "awaken", 4); // up again, and laughing: whoever is there sees it
        }
        for (int pump : NikaWake.PUMPS) {
            if (t == pump) {
                sound(player, GearSounds.DRUM_BIG, 0.6F, 1.05F);
                sound(player, OwnerSounds.STRETCH, 0.6F, 1.25F);
            }
        }
        if (t == NikaWake.TURN) {
            change(player, run);
        }
        if (t >= NikaWake.OVER) {
            over(player, true);
        }
    }

    /** The awakening ends in Gear 5. */
    static void change(ServerPlayer player, Run run) {
        GearData.longValue(player, "cd_awaken", 0L);
        GearData.mode(player, AbilityMode.DEVIL_FRUIT);
        run.changing = true;
        if (!GearData.flag(player, "gear5")) {
            turn(player);
        }
    }

    /** Nothing moves the body: it only falls to the ground under it, and goes with the deck it lies on. */
    static void hold(ServerPlayer player, Run run) {
        if (still(player, run.x, run.z, run.yaw)) {
            run.x = player.m_20185_();
            run.z = player.m_20189_();
        }
    }

    /**
     * {@code player}'s body kept at ({@code x}, {@code z}), turned to {@code yaw}, for a scene: nothing moves it but its fall to the ground.
     * True: a deck carries it, and its place is where it stands now.
     */
    static boolean still(ServerPlayer player, double x, double z, float yaw) {
        Vec3 motion = player.m_20184_();
        if (motion.f_82479_ != 0.0 || motion.f_82481_ != 0.0) {
            player.m_20334_(0.0, motion.f_82480_, 0.0);
        }
        player.f_19789_ = 0.0F;
        player.m_20260_(false);
        player.m_6858_(false);
        if (player.m_6060_()) {
            player.m_20095_();
        }
        if (player.m_20159_()) {
            player.m_8127_();
        }
        if (player.f_36096_ != player.f_36095_) {
            player.m_6915_();
        }
        if (com.hexhaki.piece.fleet.Decks.onShip(player)) {
            return true;
        }
        if (Math.hypot(player.m_20185_() - x, player.m_20189_() - z) > DRIFT) {
            player.f_8906_.m_9774_(x, player.m_20186_(), z, yaw, 0.0F);
        }
        return false;
    }

    static void sound(ServerPlayer player, String name, float volume, float pitch) {
        net.minecraft.sounds.SoundEvent event = PieceSounds.event(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_() + 0.5, player.m_20189_(), event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    // -------------------------------------------------------------------------------------------------- nothing reaches it

    /** Whether a scene holds {@code body}: its awakening, or the grief that ends in Rage (server/Rage). */
    static boolean held(Entity body) {
        return on(body) || Rage.grieving(body);
    }

    static boolean untouched(Entity body) {
        if (held(body)) {
            return true;
        }
        Long until = SAFE.isEmpty() || body == null ? null : SAFE.get(body.m_20148_());
        if (until == null) {
            return false;
        }
        long left = until - body.m_9236_().m_46467_();
        if (left > 0 && left <= NikaWake.SAFE) {
            return true;
        }
        SAFE.remove(body.m_20148_());
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attacked(LivingAttackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && untouched(player) && !fallen(player)
            || held(event.getSource().m_7639_())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void pushed(LivingKnockBackEvent event) {
        if (held(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void hunted(LivingChangeTargetEvent event) {
        if (event.getNewTarget() != null && held(event.getNewTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void mounted(EntityMountEvent event) {
        if (event.isMounting() && (held(event.getEntityMounting()) || held(event.getEntityBeingMounted()))) {
            event.setCanceled(true);
        }
    }

    /** Whether {@code pos} is beside a body that is awakening. */
    static boolean beside(net.minecraft.world.level.LevelAccessor level, BlockPos pos) {
        for (Run run : RUNS.values()) {
            if (run.level == level) {
                double dx = pos.m_123341_() + 0.5 - run.x;
                double dz = pos.m_123343_() + 0.5 - run.z;
                if (dx * dx + dz * dz < NEAR * NEAR) {
                    return true;
                }
            }
        }
        return false;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (!RUNS.isEmpty() && beside(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void dug(BlockEvent.BreakEvent event) {
        if (held(event.getPlayer()) || beside(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void touches(PlayerInteractEvent.RightClickBlock event) {
        if (held(event.getEntity()) || beside(event.getLevel(), event.getPos())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void uses(PlayerInteractEvent.RightClickItem event) {
        if (held(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void meets(PlayerInteractEvent.EntityInteract event) {
        if (held(event.getEntity()) || held(event.getTarget())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void strikes(AttackEntityEvent event) {
        if (held(event.getEntity()) || held(event.getTarget())) {
            event.setCanceled(true);
        }
    }

    /** Nothing is thrown out of the pack: it is back in it at once. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void tossed(ItemTossEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !held(player) || event.isCanceled()) {
            return;
        }
        ItemStack stack = event.getEntity().m_32055_().m_41777_();
        player.m_150109_().m_36054_(stack);
        if (stack.m_41619_()) {
            event.setCanceled(true);
        } else {
            event.getEntity().m_32045_(stack); // no room for all of it: what is left falls, nothing is lost
        }
        player.f_36095_.m_38946_();
    }

    // -------------------------------------------------------------------------------------------------- coming, going

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            if (on(player)) {
                player.m_21153_(player.m_21233_());
                over(player, false);
            }
            rests(player);
            GEARED.remove(player.m_20148_());
            RESTING.remove(player.m_20148_());
            SAFE.remove(player.m_20148_());
            TURNING.remove(player.m_20148_());
        }
    }

    /** Whoever starts seeing the body sees it as far in as it is. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            Run run = RUNS.get(target.m_20148_());
            if (run != null) {
                PieceNetwork.sendTo(viewer, message(target, run, 0));
            }
        }
    }
}
