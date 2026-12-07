package com.hexhaki.piece.server;

import com.hexhaki.command.HakiCommands;
import com.hexhaki.data.ConquerorMode;
import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiType;
import com.hexhaki.gameplay.ConquerorLightningPath;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.network.HakiNetwork;
import com.hexhaki.network.msg.S2CHakiVisual;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ConquerorStun;
import com.hexhaki.registry.ModSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 2.2.5: where the original's Conqueror's release asks HexPiece (calls redirected by {@code patch/PiecePatch.java} in
 * {@code HakiServerController.releaseConqueror}).
 * <ul>
 *   <li>The owner: "the hexpiece joyboy on/off, is not a thing anymore, anyone by default at max charge shall be able to do that. (keep
 *       and override the default max conqueror with the joyboy one since it's better.)": the release's JoyBoy switch reads true
 *       ({@link #joyBoy}; its mastery 1000 is 0 by the patch), so every full-charge radial release is the supreme one, for everyone;
 *       {@code /hp joyboy} says so ({@link #joyBoyCommand}).</li>
 *   <li>The owner: "At full charge, it should cause severe tears on the floor like fissures where the lightnings hit, then repair
 *       themselves automaticly (same as HexGhoul)": the release's visual goes out with a seed chosen here ({@link #visual}, as the
 *       original chose it: the player's random), kept for the moment; the supreme release's permanent destruction (the original's
 *       {@code SupremeHakiDestruction}) is the self-repairing fissures under the storm that seed draws ({@link #fissures},
 *       {@link Fissures}).</li>
 *   <li>2.4.7, the owner: "the crackle lightning sound at the end is to be removed along with all the old sounds of the letting go of G
 *       button max charge, keep the explosion sound and the new one we just added": the full release keeps only the original's blast
 *       (the explosion) and the evil roar ({@link AlignmentSounds}); its snap ({@link #sound}) and its rumble ({@link #rumble}) are
 *       gone, and its lightning lands silently (client/haki/HakiStorm, HakiBolts). A partial release keeps its own sound.</li>
 *   <li>2.4.9, the owner: "every mob hit with the lightning from the Conqueror's release is to be fucking felled ... the longer you hold
 *       the G button, at max charge, I think the stun should go up to 10 seconds", then by alignment ({@link ConquerorStun}): the
 *       radial release's targets ({@link #target}), its damage ({@link #hurt}) and its full charge's stun ({@link #forceMax}) are
 *       HexPiece's, and what its lightning strikes is found here ({@link #struck}: the bolts the clients draw, rebuilt from the
 *       release's seed: its range lightning, and a full charge's storm). Each release is {@link #current} from its visual to its
 *       sounds, all within the original's {@code releaseConqueror}, in one server tick.</li>
 *   <li>2.6.0, the owner: "The Conqueror release stun increased tap G = 5 seconds stun, hold G (min) = 10 seconds, max hold G = 20
 *       seconds, Max hold G good alignment = 30 seconds" ({@link ConquerorStun#held}): a tap fells every body it hits for 5 seconds
 *       (the original's 1.5: {@link #apply}, the bodies found by its damage, {@link #hurt}); a held release fells what it takes in its
 *       radius and what its lightning strikes for its hold's stun (10 to 20 seconds, a good player's to 30), a full charge everything
 *       in its radius ({@link #forceMax}). And "after the key is let go, add a proper explosion sound": every release explodes the
 *       moment it is let out ({@link ConquerorSounds#explode}).</li>
 * </ul>
 */
public final class ConquerorRelease {
    /**
     * 3.6.0: how loud the full release's strike is asked (the most a partial release asks, 1.45 + 0.65: past 1 it only carries further;
     * ConquerorSounds plays it 35 % quieter and the strike's own sounds.json volume sets how loud it is heard).
     */
    public static final float FULL_STRIKE = 2.1F;
    /** The seed of each player's release just sent, by entity id (taken by the fissures in the same tick). */
    private static final Map<Integer, Long> SEEDS = new HashMap<>();
    /** 2.4.9: the game tick each charging player's charge filled (a full charge's stun grows with how long G is held after). */
    private static final Map<UUID, Long> FULL_SINCE = new HashMap<>();
    /** 2.4.9: the radial release being let out now (between its visual and its sounds, in one tick), or null. */
    static Release current;

    /** 2.4.9: a release being let out: who, when, its seed, charge, mastery, the releaser's alignment, and its stun (2.6.0: a tap's too). */
    static final class Release {
        final ServerPlayer player;
        final long tick;
        final long seed;
        final float power;
        final int mastery;
        final int alignment;
        final boolean full;
        /** 2.5.2: a tap (the cone): it fells every mob in its cone (the owner: "tap G isnt stunning entities (tested on wild horse)"). */
        final boolean tap;
        final int stun;
        /** The bodies its lightning strikes (found as the release's damage is dealt), and (2.4.9) the bodies it has hurt. */
        List<LivingEntity> struck = List.of();
        final Set<Integer> hurt = new HashSet<>();
        /** 2.6.0: a tap's bodies (the original's tap hurts each it hits, then stuns it: {@link #hurt} keeps them). */
        final List<LivingEntity> tapped = new ArrayList<>();

        Release(ServerPlayer player, long seed, float power, boolean tap) {
            this.tap = tap;
            this.player = player;
            this.tick = player.m_9236_().m_46467_();
            this.seed = seed;
            this.power = power;
            this.mastery = HakiData.mastery(player, HakiType.CONQUEROR);
            this.alignment = ProfileServer.of(player).alignment();
            this.full = !tap && power >= 0.999F;
            Long since = FULL_SINCE.get(player.m_20148_());
            long heldAtFull = since == null ? 0L : Math.max(0L, this.tick - since);
            this.stun = tap ? ConquerorStun.TAP : ConquerorStun.held(this.alignment, power, heldAtFull);
        }
    }

    private ConquerorRelease() {
    }

    /** The release's JoyBoy switch: always on. */
    public static boolean joyBoy(Player player) {
        return true;
    }

    /** 4.2.3: whether the release under way is a tap (for {@link #cooldown}, asked later in the same release). */
    static boolean tapping;

    /** The original's {@code HakiServerController.visual}, with the seed kept. */
    public static void visual(ServerPlayer player, S2CHakiVisual.Visual visual, float power, int variant) {
        long seed = player.m_217043_().m_188505_();
        current = null;
        tapping = visual == S2CHakiVisual.Visual.CONQUEROR_TAP_CONE;
        boolean conqueror = visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE || visual == S2CHakiVisual.Visual.CONQUEROR_TAP_CONE;
        if (conqueror && ConquerorClash.busy(player)) {
            return; // 3.8.2: in a clash: nothing else is let out
        }
        if (visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE) {
            // 3.8.2 (the owner's Conqueror's Haki clash): a release held 2 seconds or more meeting another's charge near collides with it
            // (server/ConquerorClash): it goes off as neither release, the clash plays instead
            try {
                if (ConquerorClash.begin(player, power, ConquerorClash.held(player))) {
                    return;
                }
            } catch (RuntimeException failure) {
                // the release goes on as a release
            }
        }
        HakiFalls.released(player); // 2.4.4: the bodies it knocks down fall away from it
        if (visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE) {
            SEEDS.put(player.m_19879_(), seed);
            AlignmentSounds.released(player, power); // 2.4.6: an evil player's full release roars
        }
        if (visual == S2CHakiVisual.Visual.CONQUEROR_TAP_CONE) {
            // 4.2.3 (the owner: "the tap G, I don't like the circle that it forms ... like a stare ... Maybe an explosion sound when
            // it hits. The lightning goes further ... a pure stun"): the stare (server/ConquerorStare). The original's tap is never let
            // out: not its look (the ring, the flash, the smoke, the cone's bolts), not its sound, not its cone's damage (apply)
            try {
                current = new Release(player, seed, power, true);
            } catch (RuntimeException failure) {
                current = null;
            }
            ConquerorStare.begin(player, seed);
            return;
        }
        if (visual == S2CHakiVisual.Visual.CONQUEROR_RELEASE) {
            hold(player, power);
            ConquerorSounds.explode(player, power, false); // 2.6.0: the moment G is let go
            try {
                current = new Release(player, seed, power, false);
            } catch (RuntimeException failure) {
                current = null; // the release goes on as the original's
            }
        }
        HakiNetwork.tracking(player, new S2CHakiVisual(player.m_19879_(), visual, power, variant, seed));
    }

    /**
     * 4.2.3: the original's {@code conquerorReleaseCooldownTicks(charge)} (200 ticks plus up to 1000 by the charge), asked at the end
     * of the release: a tap's (the stare's) is {@link ConquerorStare#COOLDOWN} (the owner: "have a longer cooldown as well").
     */
    public static long cooldown(int charge) {
        if (tapping) {
            tapping = false;
            return ConquerorStare.COOLDOWN;
        }
        double t = Math.max(0.0, Math.min(1.0, (charge - 4) / 96.0));
        return 200L + Math.round(1000.0 * t);
    }

    /** In place of the supreme release's permanent destruction: fissures under the storm, that heal. */
    public static void fissures(ServerPlayer player, double radius) {
        Long seed = SEEDS.remove(player.m_19879_());
        if (seed != null && !ConquerorClash.busy(player)) {
            Fissures.open(player, seed, HakiData.mastery(player, HakiType.CONQUEROR));
        }
    }

    /**
     * The release's sounds ({@code HakiServerController.sound}, which plays each a second later, as the original's {@code delayedSound}
     * does): all but the full release's snap.
     */
    public static void sound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        Release was = current;
        current = null; // the release is done (its sounds come last)
        if (was != null && was.tap && was.player == player) {
            return; // 4.2.3: the stare is heard where its lightning lands (server/ConquerorStare)
        }
        if (ConquerorClash.busy(player)) {
            return; // 3.8.2: swallowed by a clash, which is heard instead
        }
        if (sound == ModSounds.CONQUEROR_SUPREME_SNAP.get()) {
            // 3.6.0 (the owner: "Full COnqueror on releasing should not play all the lightning sounds at once, just one"): the full
            // release's one lightning sound is the release's strike (a bass-heavy web thunder, client/haki/LightningSounds lets no other
            // lightning sound play under it), where its old snap was
            HakiServerController.delayedSound(player, ModSounds.CONQUEROR_RELEASE.get(), FULL_STRIKE, pitch);
            return;
        }
        HakiServerController.delayedSound(player, sound, volume, pitch);
    }

    /** 3.8.2: the full release's camera cinematic ({@code HakiNetwork.to} in releaseConqueror), not for a release a clash swallowed. */
    public static void cinematic(ServerPlayer player, Object message) {
        if (!ConquerorClash.busy(player)) {
            com.hexhaki.network.HakiNetwork.to(player, message);
        }
    }

    /** 3.8.2: the full release's aftershocks ({@code scheduleAftershocks}), not for a release a clash swallowed. */
    public static void aftershocks(ServerPlayer player) {
        if (!ConquerorClash.busy(player)) {
            HakiServerController.scheduleAftershocks(player);
        }
    }

    /** The full release's rumble ({@code scheduleSupremeAudio}): left out. */
    public static void rumble(ServerPlayer player) {
    }

    /** The release being let out by {@code player} now, or null. */
    static Release active(ServerPlayer player) {
        Release r = current;
        return r != null && r.player == player && r.tick == player.m_9236_().m_46467_() ? r : null;
    }

    /**
     * 4.5.0 (the owner: "dont let the player be able to move while doing this move"): a radial release holds its releaser still while
     * it plays: a full one for its raging storm (haki/ConquerorStorm.HOLD_FULL ticks), a partial one shorter by its charge. Their client takes no
     * movement keys that long (network/S2CHold, client/haki/ReleaseHold) and the server keeps them on their spot ({@link #held}): they
     * may still fall, never walk, jump or be pushed off it.
     */
    record Held(double x, double y, double z, long until) {
    }

    private static final Map<UUID, Held> HELD = new HashMap<>();

    static void hold(ServerPlayer player, float power) {
        int ticks = ConquerorStorm.holdTicks(power);
        HELD.put(player.m_20148_(), new Held(player.m_20185_(), player.m_20186_(), player.m_20189_(), player.m_9236_().m_46467_() + ticks));
        com.hexhaki.piece.network.PieceNetwork.sendTo(player, new com.hexhaki.piece.network.S2CHold(ticks));
    }

    /** Each server tick: a held releaser kept on their spot (falling allowed, never rising off it). */
    static void held(ServerPlayer player) {
        Held h = HELD.get(player.m_20148_());
        if (h == null) {
            return;
        }
        if (player.m_9236_().m_46467_() >= h.until() || !player.m_6084_() || ConquerorClash.busy(player)) {
            HELD.remove(player.m_20148_());
            return;
        }
        double y = Math.min(h.y(), player.m_20186_());
        if (y < h.y()) {
            HELD.put(player.m_20148_(), new Held(h.x(), y, h.z(), h.until())); // falling: held where it has fallen to
        }
        double dx = player.m_20185_() - h.x();
        double dz = player.m_20189_() - h.z();
        if (dx * dx + dz * dz > 0.0025 || player.m_20186_() > y + 0.05) {
            player.m_6021_(h.x(), y, h.z());
        }
        Vec3 motion = player.m_20184_();
        player.m_20256_(new Vec3(0.0, Math.min(0.0, motion.f_82480_), 0.0));
        player.f_19864_ = true;
    }

    /** 2.4.9: called each server tick for a player (AlignmentSounds): the moment their Conqueror's charge fills is kept. */
    static void charging(ServerPlayer player, boolean charging, int charge) {
        held(player); // 4.5.0: the releaser held still while the release plays
        ConquerorClash.charging(player, charging); // 3.8.2: how long each has charged (a clash needs 2 seconds of it on both sides)
        UUID id = player.m_20148_();
        if (!charging) {
            FULL_SINCE.remove(id);
        } else if (charge >= 100 && !FULL_SINCE.containsKey(id)) {
            FULL_SINCE.put(id, player.m_9236_().m_46467_());
        }
    }

    static void loggedOut(UUID id) {
        FULL_SINCE.remove(id);
        HELD.remove(id);
    }

    /**
     * 2.4.9: the original's {@code applyConqueror} (the release's push, damage and effects on what is in its radius). A radial release:
     * what its lightning strikes is found first (so its damage can follow the releaser's alignment, {@link #hurt}); after it, a partial
     * charge fells what it takes in its radius and whatever its lightning struck (any alignment) for its stun, and an evil full
     * charge's lightning hurts and fells what it struck beyond the radius (its storm runs far past it). 2.6.0: a tap fells every body
     * it hit (the original stunned them 1.5 seconds) for {@link ConquerorStun#TAP}.
     */
    public static void apply(ServerPlayer player, double radius, float power, ConquerorMode mode, boolean joy, boolean maxHold, boolean tapped) {
        if (ConquerorClash.busy(player)) {
            return; // 3.8.2: swallowed by a clash
        }
        NpcBarks.haki(player, radius); // 4.7.6: the sea's people just past it felt it
        if (tapped) {
            return; // 4.2.3: a tap is the stare (server/ConquerorStare): no cone, no damage, its stun where its lightning lands
        }
        Release r = active(player);
        if (r != null && r.tap != tapped) {
            r = null; // not the release this is (never: one release a tick)
        }
        if (r != null && !r.tap) {
            try {
                r.struck = struck(r, radius);
            } catch (RuntimeException failure) {
                r.struck = List.of();
            }
        }
        HakiServerController.applyConqueror(player, radius, power, mode, joy, maxHold, tapped);
        if (r == null || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (r.tap) {
            for (LivingEntity body : r.tapped) {
                throwBack(player, level, body, THROW_TAP, r.stun);
                hold(level, body, r.stun);
            }
            return;
        }
        // 5.4.0 (the owner: "Conqueror's Haki should also deal some damage to the ship"): every ship in its radius but her own takes a
        // blow, harder the longer it was held (a full charge's as an ultimate's: fleet/ShipBlows)
        ShipStrikes.ring(player, radius, r.full ? RELEASE_FULL_BLOW : RELEASE_BLOW + RELEASE_BLOW_MORE * Math.max(0.0F, Math.min(1.0F, power)));
        // 4.2.4: a Lord of the Coast in the release's reach: spooked by a strong one, never stunned
        for (com.hexhaki.piece.npc.LordOfTheCoast lord : level.m_6443_(com.hexhaki.piece.npc.LordOfTheCoast.class,
            player.m_20191_().m_82400_(radius + 8.0), lord -> lord.m_6084_())) {
            LordServer.awed(player, lord);
        }
        boolean evil = com.hexhaki.piece.Alignment.evil(r.alignment);
        Vec3 at = player.m_20182_();
        if (!r.full) {
            // 2.6.0: a held release fells for its hold's stun what it takes in its radius (the original only what its push overwhelmed,
            // for 3 to 4 seconds); a full charge does it in forceMax
            for (LivingEntity body : taken(player, level, radius)) {
                hold(level, body, r.stun);
            }
        }
        for (LivingEntity body : r.struck) {
            if (!body.m_6084_()) {
                continue;
            }
            // an evil release's lightning takes half of what each body it strikes has left (once: not again for one hurt in the radius);
            // 3.9.7: an Itsumade's kills (hurt's own rule)
            if (RyouServer.itsumade(player) && r.hurt.add(body.m_19879_())) {
                body.m_6469_(player.m_269291_().m_269075_(player), (r.full ? 1.0F : ITSU_SHARE) * body.m_21223_() + ITSU_BLOW);
            } else if (evil && r.hurt.add(body.m_19879_())) {
                halve(body, player.m_269291_().m_269075_(player));
            }
            if (!r.full) {
                hold(level, body, r.stun);
            } else if (evil && body.m_20182_().m_82554_(at) > radius) {
                hold(level, body, r.stun);
            }
        }
        // 4.6.9: the throws after the lightning's hurt (a body flying through everything is spared every hurt: ConquerorClash.attacked)
        // 2.9.4 (the owner: "whenever an entity is in the radius, like close to the player, and gets like hit directly with Conqueror's
        // release, I think they should be ragdoll and push far, like the explosion in the dragon blast breath. But even further ... they
        // should be projected backwards and ragdolled instantly"): everything in the radius thrown straight back from the releaser and
        // felled at once, in the air; further the fuller the charge (a full one further than Blast Breath's biggest blast throws)
        for (LivingEntity body : taken(player, level, radius)) {
            throwBack(player, level, body, r.full ? THROW_FULL : THROW_LEAST + (THROW_FULL - THROW_LEAST) * 0.7 * Math.max(0.0F, power),
                r.stun);
        }
    }

    /**
     * 5.4.0: the release's blow on a ship in its radius (a body's damage: fleet/ShipBlows takes the ship's share of it), the least held to
     * the most, and a full charge's.
     */
    static final float RELEASE_BLOW = 16.0F;
    static final float RELEASE_BLOW_MORE = 30.0F;
    static final float RELEASE_FULL_BLOW = 60.0F;

    /** 2.9.4: how hard the release throws what is in its radius (Blast Breath's biggest blast: 7): a tap, the least held, a full charge. */
    static final double THROW_TAP = 2.0;
    static final double THROW_LEAST = 3.5;
    static final double THROW_FULL = 9.0;

    /** {@code body} thrown straight back from {@code player} ({@code speed}, a lift with it) and felled at once for {@code stun} ticks. */
    static void throwBack(ServerPlayer player, ServerLevel level, LivingEntity body, double speed, int stun) {
        try {
            if (!body.m_6084_() || body == player) {
                return;
            }
            Vec3 away = body.m_20182_().m_82546_(player.m_20182_());
            away = new Vec3(away.f_82479_, 0.0, away.f_82481_);
            away = away.m_82556_() < 1.0E-6 ? player.m_20154_() : away.m_82541_();
            HakiFalls.knockDown(level, body, Math.max(40, stun), false);
            if (body.m_20159_() || ConquerorClash.busy(body)) {
                // riding or in a clash: not flown (2.9.4's throw, with its lift, as before)
                Vec3 thrown = away.m_82490_(speed).m_82520_(0.0, 0.55 + 0.12 * speed, 0.0);
                com.hexhaki.fx.Impact.hit(player, body, StyleCombat.spec(com.hexhaki.piece.style.Hit.Weight.HEAVY, thrown));
                return;
            }
            // 4.6.9 (the owner: "while being projected, like people should go through blocks, at least quite a few. Like you're meant to be
            // thrown backwards quite a lot, bro, in addition to the stun"): flown level straight back through everything (as the clash's
            // loser is: ConquerorClash.launch), the further the stronger the throw, then let down where there is room, felled
            // 4.7.1 (the owner: "They shouldn't go up into the sky like a fucking rocket"): no more of the original's Impact launch here
            // (it held the body a few ticks, then threw it up 0.55 + 0.12 x speed blocks a tick: after the level flight, a rocket)
            // 4.8.1 (the owner, item 28): ploughing through the blocks in its way until its momentum is spent (the stronger the throw, the
            // faster it starts: as far as before in open air), down in its crater, a burst of dust
            int ticks = throughTicks(speed);
            double start = THROUGH_SPEED * Math.sqrt(ticks / 15.0);
            ConquerorClash.throwThrough(level, body, player, away.f_82479_ * start, away.f_82481_ * start, Math.max(40, stun));
        } catch (RuntimeException failure) {
            // a throw never stops the release
        }
    }

    /** 4.6.9: a thrown body's flight through everything: blocks a tick, and how long by the throw's strength (THROW_LEAST..THROW_FULL). */
    static final double THROUGH_SPEED = 2.4;
    static final int THROUGH_LEAST = 5;
    static final int THROUGH_FULL = 15;

    static int throughTicks(double speed) {
        double t = Math.max(0.0, Math.min(1.0, (speed - THROW_TAP) / (THROW_FULL - THROW_TAP)));
        return (int) Math.round(THROUGH_LEAST + (THROUGH_FULL - THROUGH_LEAST) * t);
    }

    /**
     * 2.4.9 (the owner: "half the current HP of the mob or person hit. Always half, but even if the player or entity has half a heart,
     * then it doesn't deal any damage. It's not meant to kill."): {@code body} hurt by {@code source} for half its health left, and
     * brought to exactly that half if its armour took some of the blow; nothing at half a heart or under; never killed. A body the game
     * keeps from harm (a creative player, one just hurt) is not hurt.
     */
    static boolean halve(LivingEntity body, DamageSource source) {
        float health = body.m_21223_();
        float amount = ConquerorStun.evilDamage(health);
        if (amount <= 0.0F) {
            return false;
        }
        float left = health - amount;
        boolean hit = body.m_6469_(source, amount);
        if (hit && body.m_6084_() && body.m_21223_() > left) {
            body.m_21153_(left);
        }
        return hit;
    }

    /**
     * 2.4.9: the original's {@code forceMaxConquerorStun} (a full charge's stun on what is in its radius) for the releaser's stun
     * ({@link ConquerorStun#held}: by alignment, longer the longer G was held); every body it fells is down (the ones already down too)
     * and slowed and weakened for exactly that long ({@link #hold}).
     */
    public static void forceMax(ServerPlayer player, double radius, int ticks) {
        if (ConquerorClash.busy(player)) {
            return; // 3.8.2: swallowed by a clash
        }
        Release r = active(player);
        int stun = r != null ? r.stun : ticks;
        HakiServerController.forceMaxConquerorStun(player, radius, stun);
        if (r == null || !(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        for (LivingEntity body : taken(player, level, radius)) {
            hold(level, body, stun);
        }
    }

    /** The bodies a release by {@code player} takes in its radius ({@link #target}), as the original's {@code forceMaxConquerorStun} finds them. */
    static List<LivingEntity> taken(ServerPlayer player, ServerLevel level, double radius) {
        return level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(radius),
            e -> e != player && e.m_6084_() && e.m_20280_(player) <= radius * radius && target(player, e));
    }

    /**
     * 2.6.0: {@code body} down for exactly {@code ticks} (a release's whole stun): slowed and weakened that long (the original's shorter
     * effects taken off first) and fallen (HakiFalls: kept in the original's forced stun while it lies there; again while it is down,
     * it only stays down longer).
     */
    static void hold(ServerLevel level, LivingEntity body, int ticks) {
        if (!body.m_6084_() || LordServer.immune(body)) {
            return; // 4.2.4: the Lord of the Coast is never stunned (a strong Haki spooks it instead: LordServer.awed)
        }
        body.m_21195_(MobEffects.f_19597_);
        body.m_21195_(MobEffects.f_19613_);
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, ticks, 10, false, false));
        body.m_7292_(new MobEffectInstance(MobEffects.f_19613_, ticks, 6, false, false));
        HakiFalls.knockDown(level, body, ticks, false);
    }

    /**
     * 2.4.9: whom the release takes ({@code isConquerorCombatTarget} in the original's {@code applyConqueror} and
     * {@code forceMaxConquerorStun}): an evil full charge, and (2.5.2) a tap of any alignment (its cone), every mob and player but the
     * releaser's own mount and riders; else the original's (players, hostile mobs, bosses, a mob that targets the releaser).
     */
    public static boolean target(ServerPlayer source, LivingEntity body) {
        if (ConquerorClash.busy(body)) {
            return false; // 3.8.2: two locked in a Conqueror's clash are beyond anyone else's release
        }
        if (body instanceof com.hexhaki.piece.npc.Shanks) {
            return false; // 4.6.5: an Emperor's Haki: a release never fells Shanks; only a clash beats him (server/ShanksHaki)
        }
        if (LordServer.immune(body)) {
            LordServer.awed(source, body); // 4.2.4: the original's release never stuns it; a strong one spooks it
            return false;
        }
        Release r = active(source);
        if (r != null && (r.tap || ConquerorStun.fellsAll(r.alignment, r.full))) {
            return felled(source, body);
        }
        return HakiServerController.isConquerorCombatTarget(source, body);
    }

    /** A body any release may fell: a mob or a player, not the releaser, nor what they ride, nor what rides them. */
    static boolean felled(ServerPlayer source, LivingEntity body) {
        return body != source && (body instanceof Mob || body instanceof Player) && body != source.m_20202_() && body.m_20202_() != source;
    }

    /**
     * 2.4.9: the release's damage ({@code LivingEntity.hurt} in the original's {@code applyConqueror}): a good player's hurts no one,
     * an evil player's takes half of what is left ({@link #halve}), a neutral one's as the original's.
     */
    /** 3.9.7: an Itsumade's release takes this share of what is left (a full one all of it), and this much on top. */
    static final float ITSU_SHARE = 0.6F;
    static final float ITSU_BLOW = 6.0F;

    public static boolean hurt(LivingEntity body, DamageSource source, float amount) {
        Release r = current;
        if (r != null && r.tick == body.m_9236_().m_46467_()) {
            if (r.tap && !r.tapped.contains(body)) {
                r.tapped.add(body); // 2.6.0: the tap stuns it after (apply)
            }
            if (RyouServer.itsumade(r.player)) {
                // 3.9.7 (the owner's Itsumade: "The user's conqueror's haki (G) can now kill"): never spared, whatever the alignment: more
                // than half of what is left and a blow on top (a full release kills, two of any kind do)
                if (!r.hurt.add(body.m_19879_())) {
                    return false;
                }
                float health = body.m_21223_();
                return body.m_6469_(source, Math.max(amount, (r.full ? 1.0F : ITSU_SHARE) * health + ITSU_BLOW));
            }
            if (!ConquerorStun.hurts(r.alignment)) {
                return false;
            }
            if (com.hexhaki.piece.Alignment.evil(r.alignment)) {
                return r.hurt.add(body.m_19879_()) && halve(body, source);
            }
        }
        return body.m_6469_(source, amount);
    }

    /**
     * 2.4.9: the bodies (mobs and players, not the releaser) the release's lightning strikes, as the clients draw it from its seed: its
     * range lightning (the bolts {@code ConquerorLightningPath.generate} lays out from the releaser's feet; struck as the original's
     * charge lightning strikes, through the body's box grown by a little), and a full charge's storm ({@link ConquerorStorm}, laid on
     * the ground: struck where a strand runs by the body at its height).
     */
    static List<LivingEntity> struck(Release r, double radius) {
        ServerPlayer player = r.player;
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return List.of();
        }
        Vec3 at = player.m_20182_();
        List<ConquerorLightningPath.Bolt> bolts = ConquerorLightningPath.generate(r.power, r.mastery, r.seed, true);
        List<ConquerorStorm.Strand> storm = r.full ? ConquerorStorm.release(r.mastery, r.seed, true) : List.of();
        double reach = (r.full ? Math.max(radius, ConquerorStorm.reach(r.mastery)) : radius) + 3.0;
        double grow = 0.52 + 0.24 * r.power;
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity body : level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(reach),
            e -> e.m_6084_() && felled(player, e))) {
            AABB box = body.m_20191_().m_82400_(grow);
            boolean hit = false;
            for (ConquerorLightningPath.Bolt bolt : bolts) {
                List<Vec3> points = bolt.points();
                for (int i = 1; i < points.size() && !hit; i++) {
                    hit = box.m_82371_(at.m_82549_(points.get(i - 1)), at.m_82549_(points.get(i))).isPresent();
                }
                if (hit) {
                    break;
                }
            }
            if (!hit && !storm.isEmpty()) {
                double bottom = body.m_20096_() ? 0.0 : Math.max(0.0, body.m_20186_() - at.f_82480_);
                hit = ConquerorStorm.strikes(storm, body.m_20185_() - at.f_82479_, body.m_20189_() - at.f_82481_, bottom,
                    bottom + body.m_20206_(), body.m_20205_() / 2.0 + 0.6);
            }
            if (hit) {
                out.add(body);
            }
        }
        return out;
    }

    /**
     * 2.5.1 (the owner: "evil gets one animation (EVIL/Disturbing) and good gets another (Peaceful/in pain) like a hand on the face and
     * then a stare"): the original's {@code animate} in the Conqueror's charge and release, the animation the releaser's alignment's
     * ({@link ConquerorStun#animation}).
     */
    public static void animate(ServerPlayer player, String name, int fade) {
        if (ConquerorClash.busy(player)) {
            return; // 4.4.6: in a clash their pose is the clash's (a charge begun or a release let go meanwhile never replaces it)
        }
        String chosen = name;
        try {
            chosen = ConquerorStun.animation(name, ProfileServer.of(player).alignment());
        } catch (RuntimeException failure) {
            // the original's
        }
        HakiServerController.animate(player, chosen, fade);
    }

    /** 4.4.6: a clip of the clash's own (server/ConquerorClash), played even while in it. */
    static void clashClip(ServerPlayer player, String name, int fade) {
        HakiServerController.animate(player, name, fade);
    }

    /** {@code /hp joyboy on|off}: there is no switch any more. */
    public static int joyBoyCommand(CommandSourceStack source, ServerPlayer player, boolean on) {
        HakiCommands.reply(source, "§eJoyBoy is not a switch any more: every full-charge Conqueror's release is the JoyBoy one, for everyone.");
        return 1;
    }
}
