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
 * The owner's Observation rework ("J, which is the key for the [Observation] hotkey, becomes a held key as well. We're going to rework it
 * completely"): Observation is on only while J is held (client/haki/ObservationClient tells the server, C2SObservation), and then:
 * <ul>
 *   <li>every blow or shot at the holder may be dodged ("the higher mastery you got, the bigger chances you got to dodge while the key is
 *       held. Only while the key is held"): a chance of mastery / 1000 ("1,000 mastery equals 100%"), a dodge only ("There's no gonna be
 *       counter punch that it currently has. That is to be gone"): the blow misses, the holder sways, ducks, leans or flips out of its
 *       way (the owner's reference: Ultra Instinct's dodges; the clips observation_sway_left/right, observation_duck,
 *       observation_lean_back, observation_flip);</li>
 *   <li>an arrow (any shot, as the original's catch) may be caught in the air and thrown back, the original's own catch
 *       (HakiEvents.catchAndReturnProjectile: "The only thing we're gonna keep from the old ... is the grabbing arrows part. Also gonna
 *       work with chances"), at the same chance; one not caught can still be dodged;</li>
 *   <li>everyone near is felt as a tiny flame through the walls ("so you can see where everyone is"), red if hostile, green if not
 *       (S2CPerceive, client/haki/ObservationFlames), further with mastery.</li>
 * </ul>
 * Holding it drains Haki energy as the original's switch did (0.35 a tick); empty, it lets go. The original's switch ({@code
 * observationOn}, its perception, its projectile immunity, its automatic dodges, the counter flip, future sight) is never turned on again:
 * its J action does nothing ({@link #legacyToggle} is the original's {@code toggleObservation} now) and a player who had it on from
 * before has it switched off.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ObservationServer {
    /** The original's switch, kept off. */
    static final String OLD = "observationOn";
    /** Haki energy a tick while J is held (the original's switch's own drain). */
    static final float DRAIN = 0.35F;
    /** Ticks between the feelings of who is round (S2CPerceive). */
    static final int SENSE_EVERY = 4;
    /** How far they are felt (blocks): from the first mastery to the full. */
    static final double RANGE_MIN = 16.0;
    /** 5.5.9: the dodge chance Advanced Visual (Future Sight, its quest done) adds. */
    static final double FUTURE_SIGHT = 0.10;
    static final double RANGE_MAX = 64.0;
    /** At most this many felt at once (the nearest). */
    static final int MOST = 96;
    /** Ticks after a dodge in which the same blow's other hits miss too (a sweep, a move's several hits in one moment). */
    static final int SAME_BLOW = 2;

    static final Set<UUID> HELD = WorldMemory.of(new HashSet<>());
    static final Map<UUID, Long> DODGED = WorldMemory.of(new HashMap<>());
    /** 4.9.4: a gun's ball whose dodge was rolled and missed this tick (its blow is not rolled again when it lands): who, and when. */
    private static UUID rolled;
    private static long rolledAt = Long.MIN_VALUE;

    private ObservationServer() {
    }

    /** Whether {@code player} holds J now. */
    public static boolean held(Entity player) {
        return !HELD.isEmpty() && player != null && HELD.contains(player.m_20148_());
    }

    /**
     * The holder's chance (0 to 1) of dodging a blow: 5.7.0, the one power system (the owner: "100 points for visual being the maximum
     * ... each one equals like 1% ... 100% chance of it dodging when it's active"): Visual's points alone (progress/ProgressRules.dodge),
     * Future Sight's sharpening on top once its quest is done.
     */
    public static float chance(ServerPlayer player) {
        double visual = com.hexhaki.piece.progress.ProgressRules.dodge(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.VISUAL));
        if (HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT)) {
            visual += FUTURE_SIGHT; // 5.5.9: Advanced Visual's quest done: Future Sight sharpens every dodge
        }
        return (float) Math.max(0.0, Math.min(1.0, visual));
    }

    /** The owner's Progression list: the chance an arrow is caught (the dodge's, or Visual's own catch if it is better). */
    static float catching(ServerPlayer player) {
        double own = com.hexhaki.piece.progress.ProgressRules.catchArrow(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.VISUAL));
        return (float) Math.max(chance(player), Math.min(1.0, own));
    }

    /** C2SObservation: J pressed ({@code held}) or let go. */
    public static void hold(ServerPlayer player, boolean held) {
        if (!held) {
            release(player);
            return;
        }
        if (HakiGates.refuse(player, com.hexhaki.piece.quest.QuestBook.OBSERVATION)) {
            return; // 5.5.9: Visual Haki opens with its quest (the owner's Progression list)
        }
        if (HELD.contains(player.m_20148_()) || !can(player) || !HakiData.unlimitedEnergy(player) && HakiData.energy(player) <= 1.0F) {
            return;
        }
        HELD.add(player.m_20148_());
        sound(player, ModSounds.OBSERVATION_ON.get(), 0.45F, 1.2F);
        sense(player);
    }

    static void release(ServerPlayer player) {
        if (HELD.remove(player.m_20148_())) {
            sound(player, ModSounds.OBSERVATION_OFF.get(), 0.35F, 1.2F);
            PieceNetwork.sendTo(player, new S2CPerceive(new int[0], new float[0], new boolean[0]));
        }
    }

    /** As the original's Haki actions: alive, not a spectator, Haki on, powers on, not in a last stand. */
    static boolean can(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && HakiData.enabled(player) && !Binds.off(player)
            && HakiData.longValue(player, "lastStandUntil") <= player.m_9236_().m_46467_();
    }

    /** The original's {@code toggleObservation} (J's old action, and the Ability Book's): J is held now; the old switch stays off. */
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
        if (!held(player)) {
            return;
        }
        if (!can(player)) {
            release(player);
            return;
        }
        if (!HakiData.unlimitedEnergy(player)) {
            float left = HakiData.energy(player) - DRAIN;
            HakiData.energy(player, Math.max(0.0F, left));
            if (left <= 0.0F) {
                release(player);
                return;
            }
        }
        if (player.f_19797_ % SENSE_EVERY == 0) {
            sense(player);
        }
    }

    /** Everyone living within reach, the nearest {@link #MOST}: where their middle is and whether they are hostile. */
    static void sense(ServerPlayer player) {
        double range = RANGE_MIN + (RANGE_MAX - RANGE_MIN) * Math.min(1.0F, HakiData.mastery(player, HakiType.OBSERVATION) / 1000.0F)
            + com.hexhaki.piece.progress.ProgressRules.senseRange(ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.VISUAL));
        double r2 = range * range;
        List<LivingEntity> near = player.m_9236_().m_6443_(LivingEntity.class, player.m_20191_().m_82400_(range),
            e -> e != player && e.m_6084_() && !(e instanceof ArmorStand) && e.m_20280_(player) <= r2);
        near.sort((a, b) -> Double.compare(a.m_20280_(player), b.m_20280_(player)));
        int n = Math.min(MOST, near.size());
        int[] ids = new int[n];
        float[] xyz = new float[n * 3];
        boolean[] hostile = new boolean[n];
        for (int i = 0; i < n; i++) {
            LivingEntity e = near.get(i);
            ids[i] = e.m_19879_();
            xyz[i * 3] = (float) e.m_20185_();
            xyz[i * 3 + 1] = (float) (e.m_20186_() + e.m_20206_() * 0.55);
            xyz[i * 3 + 2] = (float) e.m_20189_();
            hostile[i] = hostile(player, e);
        }
        PieceNetwork.sendTo(player, new S2CPerceive(ids, xyz, hostile));
    }

    /** A monster, a mob after the holder, or whoever last hurt the holder. */
    static boolean hostile(ServerPlayer player, LivingEntity body) {
        if (body.m_6095_().m_20674_() == MobCategory.MONSTER) {
            return true;
        }
        if (body instanceof Mob mob && mob.m_5448_() == player) {
            return true;
        }
        return player.m_21188_() == body;
    }

    /** A blow or a shot at a holder: dodged at their chance (the same blow's other hits in the same moment with it). */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        if (HELD.isEmpty() || !(event.getEntity() instanceof ServerPlayer player) || !held(player)) {
            return;
        }
        DamageSource source = event.getSource();
        Entity by = source.m_7639_();
        Entity direct = source.m_7640_();
        if (by == null && direct == null || by == player || source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)
            || ConquerorClash.busy(player)) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        if (rolledAt == now && player.m_20148_().equals(rolled)) {
            rolled = null; // a gun's ball: its dodge was rolled as it reached them (dodgesBall), and missed
            return;
        }
        Long last = DODGED.get(player.m_20148_());
        if (last != null && now - last >= 0 && now - last <= SAME_BLOW) {
            event.setCanceled(true);
            return;
        }
        // against another player: the chance capped and every dodge paid for out of the Haki energy (pvp/PvpRules.dodge); one blow's
        // other hits in the same moment are dodged with it above at no further cost
        boolean pvp = CrowdControl.pvp(player, by != null ? by : direct);
        boolean unlimited = HakiData.unlimitedEnergy(player);
        if (pvp && !com.hexhaki.piece.pvp.PvpRules.dodgePaid(HakiData.energy(player), unlimited)) {
            return;
        }
        double odds = com.hexhaki.piece.pvp.PvpRules.dodge(chance(player), HakiGates.open(player, com.hexhaki.piece.quest.QuestBook.FUTURE_SIGHT),
            pvp);
        if (player.m_217043_().m_188501_() >= odds) {
            return;
        }
        if (pvp && !unlimited) {
            HakiData.energy(player, Math.max(0.0F, HakiData.energy(player) - com.hexhaki.piece.pvp.PvpRules.DODGE_COST));
        }
        event.setCanceled(true);
        DODGED.put(player.m_20148_(), now);
        Entity from = direct != null ? direct : by;
        dodge(player, from.m_20182_(), direct instanceof Projectile);
        Quests.post(player, com.hexhaki.piece.quest.Deed.DODGE, "", 1); // the owner's Progression list: a blow dodged
    }

    /**
     * 4.9.4 (the owner: "all the bullets can be dodged if Visual Haki in currently active"): a gun's ball (server/GunShots: no entity)
     * reaching a holder from {@code from}: dodged at their chance, as a shot is (swayed or leaned out of its line); true if it was, and
     * the ball flies on past. Missed, its blow is not rolled again when it lands.
     */
    public static boolean dodgesBall(ServerPlayer player, Vec3 from) {
        if (HELD.isEmpty() || !held(player) || ConquerorClash.busy(player)) {
            return false;
        }
        long now = player.m_9236_().m_46467_();
        Long last = DODGED.get(player.m_20148_());
        boolean dodged = last != null && now - last >= 0 && now - last <= SAME_BLOW || player.m_217043_().m_188501_() < chance(player);
        if (!dodged) {
            rolled = player.m_20148_();
            rolledAt = now;
            return false;
        }
        DODGED.put(player.m_20148_(), now);
        dodge(player, from, true);
        return true;
    }

    /**
     * Out of the way (the owner's reference: Ultra Instinct's dodges, calm and small): a blow from one side swayed away from to the other;
     * from ahead or behind ducked under, leaned back from, swayed either way, now and then a one-handed flip over it; a shot swayed or
     * leaned from. A small step goes with each, never a leap away.
     */
    static void dodge(ServerPlayer player, Vec3 from, boolean shot) {
        double yaw = Math.toRadians(player.m_146908_());
        // the player's facing and their right (the game's yaw 0 faces +Z, whose right is -X)
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        double rx = -Math.cos(yaw);
        double rz = -Math.sin(yaw);
        double tx = from.f_82479_ - player.m_20185_();
        double tz = from.f_82481_ - player.m_20189_();
        double tl = Math.sqrt(tx * tx + tz * tz);
        double side = tl < 1.0E-4 ? 0.0 : (tx * rx + tz * rz) / tl;
        float roll = player.m_217043_().m_188501_();
        String clip;
        if (side > 0.35) {
            clip = "observation_sway_left"; // from the right: away to the left
        } else if (side < -0.35) {
            clip = "observation_sway_right";
        } else if (shot) {
            clip = roll < 0.4F ? "observation_sway_left" : roll < 0.8F ? "observation_sway_right" : "observation_lean_back";
        } else if (roll < 0.15F && player.m_20096_()) {
            clip = "observation_flip";
        } else if (roll < 0.4F) {
            clip = "observation_duck";
        } else if (roll < 0.6F) {
            clip = "observation_lean_back";
        } else {
            clip = roll < 0.8F ? "observation_sway_left" : "observation_sway_right";
        }
        double push = 0.0;
        double back = 0.0;
        double up = 0.0;
        switch (clip) {
            case "observation_sway_left" -> push = -STEP;
            case "observation_sway_right" -> push = STEP;
            case "observation_lean_back" -> back = STEP * 0.8;
            case "observation_flip" -> {
                push = -STEP * 1.2; // the clip flips over the left hand: the step goes left with it
                up = 0.32;
            }
            default -> {
            }
        }
        if (push != 0.0 || back != 0.0 || up != 0.0) {
            player.m_20256_(player.m_20184_().m_82520_(rx * push - fx * back, up, rz * push - fz * back));
            player.f_19864_ = true;
        }
        HakiServerController.animate(player, clip, 1);
        sound(player, com.hexhaki.piece.PieceSounds.event(com.hexhaki.piece.PieceSounds.DODGE), 0.7F, 0.95F + player.m_217043_().m_188501_() * 0.15F);
    }

    /** How far a dodge's step carries (blocks a tick, to the side). */
    static final double STEP = 0.34;

    /**
     * The original's {@code observationProjectileImpact} (its catch kept, by chance now): a shot reaching a holder is caught in the air and
     * thrown back at the holder's chance (the original's own catch, which needs someone to throw it back at); a shot not caught flies on
     * and may still be dodged ({@link #attacked}).
     */
    public static void projectile(ProjectileImpactEvent event) {
        if (HELD.isEmpty() || !(event.getRayTraceResult() instanceof EntityHitResult hit) || !(hit.m_82443_() instanceof ServerPlayer player)
            || !held(player)) {
            return;
        }
        Projectile shot = event.getProjectile();
        if (shot.m_9236_().f_46443_ || shot.m_19749_() == player) {
            return;
        }
        int mastery = HakiData.mastery(player, HakiType.OBSERVATION);
        if (player.m_217043_().m_188501_() < catching(player) && HakiEvents.catchAndReturnProjectile(player, shot, mastery)) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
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
        DODGED.remove(event.getEntity().m_20148_());
    }
}
