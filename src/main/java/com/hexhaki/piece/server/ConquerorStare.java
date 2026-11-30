package com.hexhaki.piece.server;

import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.haki.ConquerorMix;
import com.hexhaki.piece.haki.ConquerorStun;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.2.3 (the owner: "the tap G, I don't like the circle that it forms. So I want you to rework the G to be instead of putting your hand
 * forward and sending lightning. I want you to like the player to just like lean forward. So don't animate the legs, by the way. Just
 * like lean forward and like look like straight at the target, like a stare, pretty much like Shank[s] did against the Sea Beast. Um,
 * yeah, just make it look more threatening, more epic. Maybe an explosion sound when it hits. The lightning goes further. I don't know.
 * And also, don't want it to deal damage. I want it to be a pure stun and have a longer cooldown as well"): the tap of G is a stare. It
 * takes in the body nearest the crosshair ({@link #RANGE} blocks, {@link #CONE} degrees round the look, in clear sight: ItsuSaint's
 * own choice), the releaser leaning into it (the clip conqueror_tap_stare: no legs); {@link #AT} ticks later the will goes out: the
 * Conqueror's release's own lightning lashes from the releaser's eyes to it (or, with no one there, to the first block on the look's
 * line) and bursts there with the release's explosion (POINT ONE: the lightning out of the explosion), and everything in {@link #BURST}
 * blocks of it is felled for the tap's stun (ConquerorStun.TAP). No damage, no throw, nothing else: the original's tap (a 10-block cone
 * of damage, its ring, flash and smoke) is never let out (server/ConquerorRelease). Its cooldown is {@link #COOLDOWN} ticks.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ConquerorStare {
    /** How far the stare reaches (blocks; the original's tap reached 10), and how wide round the look it finds what it stares at. */
    public static final double RANGE = 32.0;
    public static final double CONE = 12.0;
    /** Ticks from G let go to the lightning (the clip's jolt: tools/conqueror_anims.py TAP_AT). */
    public static final int AT = 8;
    /** The explosion where it lands: everything this near is felled (blocks). */
    public static final double BURST = 3.0;
    /** The tap's cooldown (ticks): 30 seconds (the original's tap: 10 to 13). */
    public static final long COOLDOWN = 600L;
    /** Where the lightning leaves: this far ahead of the eyes along its way and this far under them (blocks); its size (the release's 1). */
    public static final double AHEAD = 1.5;
    public static final double DROP = 0.3;
    public static final double SIZE = 0.8;
    /** How loud the stare's explosion is (ConquerorMix: a tap's 0.4, a full release's 1) and its pitch. */
    static final float LOUD = 0.75F;
    static final float PITCH = 1.0F;
    private static final Map<UUID, Stare> STARES = new HashMap<>();

    private static final class Stare {
        final ServerPlayer player;
        final long started;
        final long seed;
        final int target;

        Stare(ServerPlayer player, long started, long seed, int target) {
            this.player = player;
            this.started = started;
            this.seed = seed;
            this.target = target;
        }
    }

    private ConquerorStare() {
    }

    /** G tapped (server/ConquerorRelease.visual): the stare begins; what it stares at is chosen now (or at the lightning, if no one). */
    public static void begin(ServerPlayer player, long seed) {
        LivingEntity target = null;
        try {
            target = ItsuSaint.sighted(player, RANGE, CONE, e -> takes(player, e));
        } catch (RuntimeException failure) {
            // the look's line then
        }
        STARES.put(player.m_20148_(), new Stare(player, player.m_9236_().m_46467_(), seed, target == null ? -1 : target.m_19879_()));
    }

    /**
     * Whom the stare can fell: as every release's tap felled (ConquerorRelease.felled: a mob or a player, not the releaser, nor what
     * they ride, nor what rides them), alive, not a spectator, not one of two locked in a clash.
     */
    static boolean takes(ServerPlayer player, LivingEntity body) {
        // 4.6.5: never Shanks (an Emperor's Haki: only a clash beats him)
        return body.m_6084_() && !body.m_5833_() && !ConquerorClash.busy(body) && !(body instanceof com.hexhaki.piece.npc.Shanks)
            && ConquerorRelease.felled(player, body);
    }

    @SubscribeEvent
    public static void stareTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STARES.isEmpty()) {
            return;
        }
        Iterator<Map.Entry<UUID, Stare>> it = STARES.entrySet().iterator();
        while (it.hasNext()) {
            Stare s = it.next().getValue();
            ServerPlayer player = s.player;
            if (player.m_213877_() || !player.m_6084_() || !(player.m_9236_() instanceof ServerLevel level)) {
                it.remove();
                continue;
            }
            long age = level.m_46467_() - s.started;
            if (age < AT) {
                if (age < 0) {
                    it.remove(); // another world's clock
                }
                continue;
            }
            it.remove();
            try {
                lash(player, level, s);
            } catch (RuntimeException failure) {
                // a stare never stops the game
            }
        }
    }

    /** The will let out: the lightning from the eyes to what is stared at, its explosion there, everything near it felled. */
    static void lash(ServerPlayer player, ServerLevel level, Stare s) {
        Vec3 eye = player.m_146892_();
        Entity was = s.target >= 0 ? level.m_6815_(s.target) : null;
        LivingEntity target = was instanceof LivingEntity body && takes(player, body) && body.m_20182_().m_82554_(eye) < RANGE * 1.25
            ? body : null;
        if (target == null) {
            target = ItsuSaint.sighted(player, RANGE, CONE, e -> takes(player, e));
        }
        Vec3 hit;
        if (target != null) {
            hit = StyleCombat.middle(target);
        } else {
            Vec3 end = eye.m_82549_(player.m_20154_().m_82490_(RANGE));
            BlockHitResult block = level.m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            hit = block.m_6662_() == HitResult.Type.MISS ? end : block.m_82450_();
        }
        // the lightning: out of the stare (from a little under the eyes, AHEAD of the face: the release's bolt is thick where it leaves,
        // and in first person it rises from under the crosshair to what is stared at instead of hiding it) to where it lands
        Vec3 low = eye.m_82520_(0.0, -DROP, 0.0);
        Vec3 way = hit.m_82546_(low);
        double length = way.m_82553_();
        Vec3 from = length > 1.0E-6 ? low.m_82549_(way.m_82490_(Math.min(AHEAD, length * 0.5) / length)) : low;
        PieceNetwork.around(player, new S2CUoFx(ConquerorAura.STARE, (int) (s.seed & 0x7FFFFFFF), player.m_19879_(), hit.f_82479_, hit.f_82480_,
            hit.f_82481_, (float) from.f_82479_, (float) from.f_82480_, (float) from.f_82481_, 0, 0, 0, (float) SIZE, (int) (s.seed >>> 33)));
        // the explosion where it lands: the release's boom and the release's bolts out of it
        PieceSounds.playAt(player, hit.f_82479_, hit.f_82480_, hit.f_82481_, ConquerorMix.explosion(ProfileServer.of(player).alignment()),
            LOUD * ConquerorMix.SCALE, PITCH);
        Vec3 under = MaguMoves.ground(level, hit, 0.5, 8.0);
        double floor = under != null ? Math.max(-8.0, Math.min(0.0, under.f_82480_ - hit.f_82480_)) : -0.5;
        ConquerorAura.bolts(player, hit, 4.0, 9, floor, 0.0);
        // a pure stun: felled for the tap's stun (each once), no hurt, no throw
        java.util.Set<LivingEntity> felled = new java.util.LinkedHashSet<>();
        if (target != null) {
            felled.add(target);
        }
        felled.addAll(level.m_6443_(LivingEntity.class, new net.minecraft.world.phys.AABB(hit.f_82479_ - BURST, hit.f_82480_ - BURST,
            hit.f_82481_ - BURST, hit.f_82479_ + BURST, hit.f_82480_ + BURST, hit.f_82481_ + BURST),
            e -> takes(player, e) && StyleCombat.middle(e).m_82554_(hit) <= BURST + e.m_20205_() * 0.5));
        for (LivingEntity body : felled) {
            if (body.m_6084_()) {
                LordServer.awed(player, body); // 4.2.4: a Lord of the Coast is spooked by a strong stare, never stunned (hold skips it)
                ConquerorRelease.hold(level, body, ConquerorStun.TAP);
            }
        }
    }

    /** Whether {@code player}'s stare is on its way (G tapped, the lightning not yet out). */
    public static boolean staring(ServerPlayer player) {
        return STARES.containsKey(player.m_20148_());
    }
}
