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
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.Alignment;
import com.hexhaki.piece.PieceEffects;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.haki.RageScene;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.npc.Child;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Rage: what the death of one of a player's family (server/Kin) leaves in them. Their body is held through haki/RageScene, a scene filmed
 * from outside (client/haki/RageFx): nothing moves or harms them in it, and what stands against them near by is thrown off by its two
 * bursts. It ends in the effect itself, for {@link RageScene#LASTS}: their Strength (every blow that is not a fruit's), their Endurance and
 * their Conqueror's Haki count {@link RageScene#TWICE} times (server/ProgressServer, PvpDamage, ConquerorRelease and ConquerorGust ask {@link
 * #times}), the Conqueror's lightning leaps off them at random and their head twitches now and then. Milk does not cure it. A death while
 * it lasts, or one the scene cannot be played for (in the water, riding, in a form with another body), starts its ten minutes again with a
 * burst of the lightning and no scene.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Rage extends MobEffect {
    /** How far its two bursts throw what stands against the player (blocks). */
    static final double FIRST = 9.0;
    static final double SECOND = 18.0;
    /** The tick the lost one's body is taken off the ground at, before the game would let it go in a puff of smoke. */
    static final int TAKEN = 18;
    /** How near the command looks for one of the family to play the scene with (blocks). */
    static final double NEAR = 48.0;

    static final class Run {
        final ServerLevel level;
        final long start;
        final float yaw;
        final S2CUoFx seen;
        final UUID lost;
        double x;
        double z;

        Run(ServerLevel level, long start, float yaw, double x, double z, S2CUoFx seen, UUID lost) {
            this.level = level;
            this.start = start;
            this.yaw = yaw;
            this.x = x;
            this.z = z;
            this.seen = seen;
            this.lost = lost;
        }
    }

    private static final Map<UUID, Run> RUNS = WorldMemory.of(new ConcurrentHashMap<>());
    /** Those in Rage as of the last tick. */
    private static final Set<UUID> RAGING = WorldMemory.of(ConcurrentHashMap.newKeySet());

    public Rage() {
        super(MobEffectCategory.BENEFICIAL, 0xB0121C);
    }

    /** Nothing cures it (Forge asks every effect; milk by default). */
    public List<ItemStack> getCurativeItems() {
        return new java.util.ArrayList<>();
    }

    // -------------------------------------------------------------------------------------------------- what others ask

    /** Whether {@code body} is held by the scene: nothing moves, stuns or harms it. */
    public static boolean grieving(Entity body) {
        return !RUNS.isEmpty() && body != null && RUNS.containsKey(body.m_20148_());
    }

    /** How many times over {@code body}'s Strength, Endurance and Conqueror's Haki count now. */
    public static double times(LivingEntity body) {
        return body instanceof ServerPlayer player && raging(player) ? RageScene.TWICE : 1.0;
    }

    static boolean raging(ServerPlayer player) {
        return player.m_21023_(PieceEffects.RAGE.get());
    }

    // -------------------------------------------------------------------------------------------------- a death in the family

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof Mob body) || !(body.m_9236_() instanceof ServerLevel level) || !ShipFamily.kind(body)) {
            return;
        }
        for (ServerPlayer player : List.copyOf(level.m_6907_())) {
            if (Kin.of(player, body) && player.m_6084_() && !player.m_5833_() && !grieving(player)) {
                if (!raging(player) && whole(player)) {
                    begin(player, body);
                } else {
                    rage(player, true);
                }
            }
        }
    }

    /** Whether {@code player}'s own body can go through the scene now. */
    static boolean whole(ServerPlayer player) {
        boolean gear = GearData.hasFruit(player) && GearData.flag(player, "gear5");
        return !player.m_20159_() && !player.m_20069_() && !player.m_5803_() && !player.m_21255_() && !NikaAwakening.on(player) && !RomanceActs.busy(player)
            && (gear ? !GiantRules.giant(player) && DragonServer.phase(player) == DragonForm.HUMAN : !Transformed.zoan(player));
    }

    /** The command's: the scene now, with the nearest of the player's family (who loses nothing by it), or with no one. False: it cannot be played. */
    static boolean show(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level) || grieving(player) || !player.m_6084_() || player.m_5833_() || !whole(player)) {
            return false;
        }
        Mob nearest = null;
        for (Mob mob : level.m_45976_(Mob.class, player.m_20191_().m_82400_(NEAR))) {
            if (Kin.of(player, mob) && (nearest == null || mob.m_20280_(player) < nearest.m_20280_(player))) {
                nearest = mob;
            }
        }
        begin(player, nearest);
        return true;
    }

    /** The scene from its first beat, for {@code lost} (null: no one to be seen). */
    static void begin(ServerPlayer player, Mob lost) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        BajrangGun.forget(player);
        StormBolt.forget(player);
        HakiServerController.cancelAll(player);
        if (GearData.hasFruit(player)) {
            GomuMoves.end(player, true);
            if (!GearData.flag(player, "gear5")) {
                GearServerController.cancelAll(player);
            }
        }
        player.m_6915_();
        player.m_5810_();
        player.m_20095_();
        player.m_20334_(0.0, Math.min(0.0, player.m_20184_().f_82480_), 0.0);
        player.f_19864_ = true;
        player.f_19789_ = 0.0F;
        long now = level.m_46467_();
        float yaw = player.m_146908_();
        Vec3 at = player.m_20182_();
        if (lost != null) {
            at = lost.m_20182_();
            double dx = at.f_82479_ - player.m_20185_();
            double dz = at.f_82481_ - player.m_20189_();
            if (dx * dx + dz * dz > 0.04) {
                yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
            }
        }
        int who = lost instanceof Child ? 1 : lost != null && player.m_20148_().toString().equals(FamilyServer.partnerOf(lost)) ? 0 : 2;
        S2CUoFx seen = new S2CUoFx(RageScene.FX, lost == null ? -1 : lost.m_19879_(), player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, yaw,
            lost == null ? 0.0F : lost.f_20883_, 0.0F, who, 0.0F, 0.0F, 0.0F, player.m_217043_().m_188503_(1 << 20));
        Run run = new Run(level, now, yaw, player.m_20185_(), player.m_20189_(), seen, lost == null ? null : lost.m_20148_());
        RUNS.put(player.m_20148_(), run);
        Pins.pin(player, now + RageScene.OVER);
        HakiServerController.animate(player, "rage_grief", 2);
        PieceNetwork.around(player, seen);
        for (Mob mob : level.m_45976_(Mob.class, player.m_20191_().m_82400_(32.0))) {
            if (mob.m_5448_() == player) {
                mob.m_6710_(null);
            }
        }
    }

    static S2CUoFx message(Run run) {
        S2CUoFx s = run.seen;
        return new S2CUoFx(s.kind(), s.id(), s.user(), s.x(), s.y(), s.z(), s.ax(), s.ay(), s.az(), s.bx(), s.by(), s.bz(),
            Math.max(0L, run.level.m_46467_() - run.start), s.ticks());
    }

    /** The scene over: to its end, or cut short by leaving; the Rage it ends in comes either way, unless {@code dead}. */
    static void over(ServerPlayer player, boolean dead) {
        Run run = RUNS.remove(player.m_20148_());
        if (run == null) {
            return;
        }
        Pins.unpin(player);
        PieceNetwork.around(player, S2CUoFx.of(RageScene.OFF, 0, player.m_19879_()));
        if (run.level.m_46467_() - run.start < RageScene.OVER) {
            HakiServerController.animate(player, "__clear__", 2);
        }
        if (!dead) {
            rage(player, false);
        }
    }

    /** {@code player} in Rage for its whole length from now; {@code bursting}: the lightning breaks out of them with no scene before it. */
    static void rage(ServerPlayer player, boolean bursting) {
        player.m_7292_(new MobEffectInstance(PieceEffects.RAGE.get(), RageScene.LASTS, 0, false, false, true));
        player.m_5661_(Component.m_237113_("\u00a7cRage \u00b7 Strength, Endurance and Conqueror's Haki doubled for ten minutes."), true);
        if (bursting) {
            PieceNetwork.around(player, raging(player, RageScene.LASTS, 1));
            sound(player, "conqueror_release", 1.0F, 1.0F);
            PieceSounds.voice(player, Alignment.evilRelease(ProfileServer.of(player).gender()), 1.2F);
        }
    }

    static S2CUoFx raging(ServerPlayer player, int ticks, int bursting) {
        return new S2CUoFx(RageScene.RAGING, bursting, player.m_19879_(), player.m_20185_(), player.m_20186_(), player.m_20189_(), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
            0.0F, 0.0F, ticks);
    }

    // -------------------------------------------------------------------------------------------------- the clock

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        MobEffectInstance effect = player.m_21124_(PieceEffects.RAGE.get());
        if (effect != null ? RAGING.add(player.m_20148_()) : !RAGING.isEmpty() && RAGING.remove(player.m_20148_())) {
            ProgressServer.apply(player);
            PieceNetwork.around(player, raging(player, effect == null ? 0 : effect.m_19557_(), 0));
        }
        Run run = RUNS.isEmpty() ? null : RUNS.get(player.m_20148_());
        if (run == null) {
            return;
        }
        long t = run.level.m_46467_() - run.start;
        if (player.m_9236_() != run.level || !player.m_6084_() || t < 0 || t >= RageScene.OVER || NikaAwakening.fallen(player)) {
            over(player, !player.m_6084_());
            return;
        }
        try {
            step(player, run, (int) t);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a player's grief stopped", failure);
            over(player, false);
        }
    }

    static void step(ServerPlayer player, Run run, int t) {
        if (NikaAwakening.still(player, run.x, run.z, run.yaw)) {
            run.x = player.m_20185_();
            run.z = player.m_20189_();
        }
        if (t == TAKEN && run.lost != null && run.level.m_8791_(run.lost) instanceof LivingEntity lost && !lost.m_6084_()) {
            lost.m_146870_(); // the scene has its own of them, lying there and going over into light
        }
        if (t == RageScene.SNAP) {
            sound(player, "piece.hie.crack", 1.0F, 1.5F);
        }
        if (t == RageScene.SCREAM || t == RageScene.SURGE) {
            boolean surge = t == RageScene.SURGE;
            PieceSounds.voice(player, Alignment.evilRelease(ProfileServer.of(player).gender()), surge ? 2.0F : 1.5F);
            sound(player, surge ? "conqueror_supreme_blast" : "conqueror_release", surge ? 1.4F : 1.0F, surge ? 0.9F : 1.05F);
            sound(player, "piece.gura.rumble", surge ? 1.3F : 0.9F, 1.0F);
            sound(player, GearSounds.WIND, surge ? 1.5F : 1.1F, surge ? 0.7F : 0.85F);
            thrown(player, run.level, surge ? SECOND : FIRST);
        }
        if (t == RageScene.SCREAM + 18 || t == RageScene.SURGE + 20 || t == RageScene.CALM - 6) {
            sound(player, GearSounds.WIND, 0.9F, 0.65F);
        }
        if (t == RageScene.CALM + 12) {
            sound(player, "piece.gura.crumble", 0.8F, 1.0F);
        }
        if (t == RageScene.JERK) {
            SoundEvent bone = net.minecraftforge.registries.ForgeRegistries.SOUND_EVENTS.getValue(ResourceLocation.m_214293_("minecraft", "block.bone_block.break"));
            if (bone != null) {
                play(player, bone, 1.0F, 1.35F);
            }
        }
    }

    /** What stands against {@code player} within {@code reach} is thrown off, as by the Conqueror's gust; never their own. */
    static void thrown(ServerPlayer player, ServerLevel level, double reach) {
        int mastery = com.hexhaki.data.HakiData.mastery(player, com.hexhaki.data.HakiType.CONQUEROR);
        for (LivingEntity body : level.m_45976_(LivingEntity.class, player.m_20191_().m_82400_(reach))) {
            if (body != player && body.m_6084_() && body.m_20280_(player) <= reach * reach && com.hexhaki.fruit.FruitUtil.foe(player, body)) {
                ConquerorGust.push(player, level, body, Math.max(500, mastery));
            }
        }
    }

    static void sound(ServerPlayer player, String name, float volume, float pitch) {
        SoundEvent event = PieceSounds.event(name);
        if (event != null) {
            play(player, event, volume, pitch);
        }
    }

    private static void play(ServerPlayer player, SoundEvent event, float volume, float pitch) {
        player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_() + 1.0, player.m_20189_(), event, SoundSource.PLAYERS, volume, pitch);
    }

    // -------------------------------------------------------------------------------------------------- coming, going

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            over(player, !player.m_6084_());
            RAGING.remove(player.m_20148_());
        }
    }

    /** Whoever starts seeing the body sees it as far in as it is, or in its Rage. */
    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getTarget() instanceof ServerPlayer target && event.getEntity() instanceof ServerPlayer viewer) {
            Run run = RUNS.get(target.m_20148_());
            if (run != null) {
                PieceNetwork.sendTo(viewer, message(run));
            }
            MobEffectInstance effect = target.m_21124_(PieceEffects.RAGE.get());
            if (effect != null) {
                PieceNetwork.sendTo(viewer, raging(target, effect.m_19557_(), 0));
            }
        }
    }
}
