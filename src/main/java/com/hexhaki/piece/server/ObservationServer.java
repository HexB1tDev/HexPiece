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

import com.hexhaki.binds.Binds;
import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiType;
import com.hexhaki.gameplay.HakiEvents;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CPerceive;
import com.hexhaki.registry.ModSounds;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Visual Haki (Observation): a switch (client/haki/ObservationClient asks, C2SObservation) that burns Energy while it is on
 * (server/EnergyServer), and then:
 * <ul>
 *   <li>a blow at the player may be left behind, a shot let by: the chance is Visual's points' ({@link #chance}; capped against another
 *       player, pvp/PvpRules.dodge), each costs a little Energy, and a dodge under way lets what else is thrown in the same moment by too
 *       (server/Dodges: a flip, a spin or a step away from a blow, the very part a shot would strike moved out of its line);</li>
 *   <li>a shot that comes as an entity (an arrow, a trident) is now and then caught in the air and thrown back instead, the original's own
 *       catch (HakiEvents.catchAndReturnProjectile);</li>
 *   <li>everyone near is felt as a small flame through the walls, red if hostile (S2CPerceive, client/haki/ObservationFlames), further
 *       with Visual's points; with Future Sight a flame about to strike leaps up.</li>
 * </ul>
 * The original's switch ({@code observationOn}, with its automatic dodges, its counter and its immunity to shots) is never turned on: its
 * action does nothing ({@link #legacyToggle}), and it is switched off for anyone who still has it on.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ObservationServer {
    /** The original's switch, kept off. */
    static final String OLD = "observationOn";
    /** Ticks between the feelings of who is round (S2CPerceive). */
    static final int SENSE_EVERY = 4;
    /** How far they are felt (blocks): from the first mastery to the full. */
    static final double RANGE_MIN = 16.0;
    /** The dodge chance Future Sight (Advanced Visual, its quest done) adds. */
    static final double FUTURE_SIGHT = 0.10;
    static final double RANGE_MAX = 64.0;
    /** At most this many felt at once (the nearest). */
    static final int MOST = 96;
    /** Of the shots let by that can be caught, how many are. */
    static final float CATCH = 0.35F;
    /** A shot wider than this is no arrow to tilt a head from: the whole body gets out of its way (blocks). */
    static final double WIDE = 0.9;
    /** How near a creature has to be for its blow to be felt coming, past both their bodies, and how far off an aim is (blocks). */
    static final double STRIKE = 1.2;
    static final double AIMED = 48.0;

    static final Set<UUID> HELD = WorldMemory.of(new HashSet<>());
    /** The shots let by, by the player's and the shot's entity ids, and when: one that still touches them flies on. */
    static final Map<Long, Long> LET_BY = WorldMemory.of(new HashMap<>());
    /** Whose dodge from a shot was rolled and missed this tick (its blow is not rolled again as it lands), and when. */
    private static UUID rolled;
    private static long rolledAt = Long.MIN_VALUE;

    private ObservationServer() {
    }

    /** Whether {@code player}'s Visual Haki is on now. */
    public static boolean on(Entity player) {
        return !HELD.isEmpty() && player != null && HELD.contains(player.m_20148_());
    }

    /** {@code player}'s chance (0 to 1) of getting out of a blow's way: Visual's points (progress/ProgressRules.dodge), and Future Sight. */
    public static float chance(ServerPlayer player) {
        double visual = com.hexhaki.piece.progress.ProgressRules.dodge(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.VISUAL));
        if (future(player)) {
            visual += FUTURE_SIGHT;
        }
        return (float) Math.max(0.0, Math.min(1.0, visual));
    }

    /** Whether {@code player} has Future Sight (Advanced Visual's quests done). */
    static boolean future(ServerPlayer player) {
        return HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT);
    }

    /** Whether {@code player} gets out of the way of what comes now ({@code pvp}: from another player), paying for it if so. */
    private static boolean slips(ServerPlayer player, boolean pvp) {
        double odds = com.hexhaki.piece.pvp.PvpRules.dodge(chance(player), future(player), pvp);
        return player.m_217043_().m_188501_() < odds && EnergyServer.pay(player,
            com.hexhaki.piece.haki.HakiEnergy.dodge(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.VISUAL)));
    }

    /** Whether {@code player} could get out of the way of anything: Visual Haki on, on their feet, in no clash. */
    private static boolean watchful(ServerPlayer player) {
        return on(player) && !ConquerorClash.busy(player) && !HakiFalls.down(player);
    }

    /** C2SObservation: Visual Haki's key pressed, to turn it {@code on} or off. */
    public static void turn(ServerPlayer player, boolean on) {
        if (!on) {
            release(player);
            return;
        }
        if (HakiGates.refuse(player, com.hexhaki.piece.quest.QuestBook.OBSERVATION)) {
            return; // it opens with its quests
        }
        if (HELD.contains(player.m_20148_()) || !can(player) || !EnergyServer.any(player)) {
            return;
        }
        HELD.add(player.m_20148_());
        sound(player, ModSounds.OBSERVATION_ON.get(), 0.45F, 1.2F);
        sense(player);
    }

    static void release(ServerPlayer player) {
        if (HELD.remove(player.m_20148_())) {
            sound(player, ModSounds.OBSERVATION_OFF.get(), 0.35F, 1.2F);
            PieceNetwork.sendTo(player, S2CPerceive.OFF);
        }
    }

    /** As the original's Haki actions: alive, not a spectator, Haki on, powers on. */
    static boolean can(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && HakiData.enabled(player) && !Binds.off(player);
    }

    /** The original's {@code toggleObservation} (its key's old action, and the Ability Book's): the old switch stays off. */
    public static void legacyToggle(ServerPlayer player) {
        if (HakiData.flag(player, OLD)) {
            HakiData.flag(player, OLD, false);
            HakiServerController.sync(player);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        if (player.f_19797_ % 20 == 0 && HakiData.flag(player, OLD)) {
            legacyToggle(player);
        }
        if (!on(player)) {
            return;
        }
        if (!can(player) || !EnergyServer.any(player)) { // (its burn: server/EnergyServer)
            release(player);
            return;
        }
        if (Dodges.travelling(player)) {
            player.f_19789_ = 0.0F; // a flip's own way down never hurts
        }
        if (player.f_19797_ % SENSE_EVERY == 0) {
            sense(player);
        }
    }

    /** Everyone living within reach, the nearest {@link #MOST}: where their middle is and whether they are hostile. */
    static void sense(ServerPlayer player) {
        double range = RANGE_MIN + (RANGE_MAX - RANGE_MIN) * Math.min(1.0F, HakiData.mastery(player, HakiType.OBSERVATION) / 1000.0F);
        double r2 = range * range;
        List<LivingEntity> near = player.m_9236_().m_6443_(LivingEntity.class, player.m_20191_().m_82400_(range),
            e -> e != player && e.m_6084_() && !(e instanceof ArmorStand) && e.m_20280_(player) <= r2);
        boolean future = future(player);
        near.sort((a, b) -> Double.compare(a.m_20280_(player), b.m_20280_(player)));
        int n = Math.min(MOST, near.size());
        int[] ids = new int[n];
        float[] xyz = new float[n * 3];
        byte[] marks = new byte[n];
        for (int i = 0; i < n; i++) {
            LivingEntity e = near.get(i);
            ids[i] = e.m_19879_();
            xyz[i * 3] = (float) e.m_20185_();
            xyz[i * 3 + 1] = (float) (e.m_20186_() + e.m_20206_() * 0.55);
            xyz[i * 3 + 2] = (float) e.m_20189_();
            marks[i] = (byte) ((hostile(player, e) ? S2CPerceive.HOSTILE : 0) | (future && striking(player, e) ? S2CPerceive.STRIKING : 0));
        }
        PieceNetwork.sendTo(player, new S2CPerceive(true, ids, xyz, marks));
    }

    /**
     * Future Sight: whether {@code body} is about to strike {@code player}: a creature after them within its reach, or drawing on them;
     * another player with their eyes on them, a move or a weapon ready.
     */
    static boolean striking(ServerPlayer player, LivingEntity body) {
        double distance = Math.sqrt(body.m_20280_(player));
        if (body instanceof Mob mob) {
            return mob.m_5448_() == player && (body.m_6117_() || distance <= (body.m_20205_() + player.m_20205_()) * 0.5 + STRIKE + 1.0);
        }
        if (!(body instanceof ServerPlayer other) || distance > AIMED || !other.m_6117_() && ClipHold.doing(other) == null) {
            return false;
        }
        Vec3 to = player.m_20182_().m_82520_(0.0, player.m_20206_() * 0.5, 0.0).m_82546_(other.m_146892_());
        // within a body's width of their aim
        double aim = to.m_82541_().m_82526_(other.m_20154_());
        return aim > Math.cos(Math.atan2(player.m_20205_() + 0.5, Math.max(1.0, distance)));
    }

    /** A monster, a creature after the player, or whoever last hurt them. */
    static boolean hostile(ServerPlayer player, LivingEntity body) {
        if (body.m_6095_().m_20674_() == MobCategory.MONSTER) {
            return true;
        }
        if (body instanceof Mob mob && mob.m_5448_() == player) {
            return true;
        }
        return player.m_21188_() == body;
    }

    /** A blow at a player with Visual Haki on: left behind (or, a shot that never came as one, let by) at their chance. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        if (HELD.isEmpty() || !(event.getEntity() instanceof ServerPlayer player) || !watchful(player)) {
            return;
        }
        DamageSource source = event.getSource();
        Entity by = source.m_7639_();
        Entity direct = source.m_7640_();
        if (by == null && direct == null || by == player || source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        if (rolledAt == now && player.m_20148_().equals(rolled)) {
            rolled = null; // a shot whose dodge was rolled as it reached them, and missed
            return;
        }
        boolean pvp = player(by) || player(direct);
        if (Dodges.out(player, pvp)) {
            event.setCanceled(true);
            return;
        }
        if (!slips(player, pvp)) {
            return;
        }
        event.setCanceled(true);
        Entity from = direct != null ? direct : by;
        if (from instanceof Projectile shot && shot.m_20205_() <= WIDE) {
            Dodges.shot(player, shot.m_20182_(), shot.m_20184_());
        } else {
            boolean struck = by instanceof LivingEntity && Math.sqrt(by.m_20280_(player)) <= com.hexhaki.piece.haki.DodgeRules.CLOSE + by.m_20205_() * 0.5;
            Dodges.blow(player, from.m_20182_(), struck && from == by ? by : null, event.getAmount());
        }
        Quests.post(player, com.hexhaki.piece.quest.Deed.DODGE, "", 1);
    }

    /**
     * A gun's ball (server/GunShots: no entity) from {@code a}, flying along {@code d}, reaching a player ({@code pvp}: another's): true if
     * they let it by, and it flies on. Missed, its blow is not rolled again as it lands.
     */
    public static boolean dodgesBall(ServerPlayer player, Vec3 a, Vec3 d, boolean pvp) {
        if (HELD.isEmpty() || !watchful(player)) {
            return false;
        }
        if (Dodges.out(player, pvp)) {
            return true;
        }
        if (!slips(player, pvp)) {
            missed(player);
            return false;
        }
        Dodges.shot(player, a, d);
        Quests.post(player, com.hexhaki.piece.quest.Deed.DODGE, "", 1);
        return true;
    }

    /** Whether {@code by} is another player, or a player's own (pvp/PvpDamage.owner). */
    static boolean player(Entity by) {
        return by instanceof Player || by != null && PvpDamage.owner(by) instanceof Player;
    }

    private static void missed(ServerPlayer player) {
        rolled = player.m_20148_();
        rolledAt = player.m_9236_().m_46467_();
    }

    /**
     * The original's {@code observationProjectileImpact}: a shot (an entity) reaching a player with Visual Haki on. Rolled once: caught and
     * thrown back ({@link #CATCH} of the time, when there is someone to throw it at), or let by, flying on past them.
     */
    public static void projectile(ProjectileImpactEvent event) {
        if (HELD.isEmpty() || !(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.m_82443_() instanceof ServerPlayer player)
            || !watchful(player)) {
            return;
        }
        Projectile shot = event.getProjectile();
        if (shot.m_9236_().f_46443_ || shot.m_19749_() == player) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        long key = (long) player.m_19879_() << 32 | shot.m_19879_() & 0xFFFFFFFFL;
        boolean pvp = player(shot.m_19749_());
        if (LET_BY.containsKey(key) || Dodges.out(player, pvp)) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            return;
        }
        if (!slips(player, pvp)) {
            missed(player);
            return;
        }
        event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
        LET_BY.values().removeIf(at -> now - at > 60 || at > now);
        LET_BY.put(key, now);
        Quests.post(player, com.hexhaki.piece.quest.Deed.DODGE, "", 1);
        boolean wide = shot.m_20205_() > WIDE;
        if (!wide && player.m_217043_().m_188501_() < CATCH
            && HakiEvents.catchAndReturnProjectile(player, shot, HakiData.mastery(player, HakiType.OBSERVATION))) {
            return;
        }
        if (wide) {
            Dodges.blow(player, shot.m_20182_(), null, player.m_21233_() * com.hexhaki.piece.haki.DodgeRules.MIDDLING);
        } else {
            Dodges.shot(player, shot.m_20182_(), shot.m_20184_());
        }
    }

    static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        if (sound == null) {
            return;
        }
        ((ServerLevel) player.m_9236_()).m_6263_(null, player.m_20185_(), player.m_20186_(), player.m_20189_(), sound, SoundSource.PLAYERS, volume,
            pitch);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        HELD.remove(event.getEntity().m_20148_());
        Dodges.forget(event.getEntity().m_20148_());
    }
}
