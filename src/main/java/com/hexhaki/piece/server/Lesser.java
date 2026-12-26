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

import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.lesser.LesserBursts;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.0.7: the lesser fruits are kept simple, their abilities satisfying but well below the legendary fruits', on the existing clips and
 * Minecraft's own sounds. What the lesser fruits' kits share (server/KiroKit, SubeKit, BaneKit, BomuKit): each user's moves under way
 * (ticked by their kit), their passives (on Forge's hurt and knockback events), their bombs in flight, and the helpers (Minecraft's own
 * particles and sounds, the existing clips, hits through PikaMoves.hit so every blow lands as the others do). With the Conqueror's Haki
 * and Ryou on, every move sparks its lightning (HakiServerController.animate does it, ConquerorAura.moved) and every blast and blow
 * throws it out of where it lands (ConquerorAura.exploded / mixed).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Lesser {
    /** What one user has under way. */
    static final class State {
        long busyUntil;
        /** A key pressed just before the body was free, kept until it is ({@link #keep}). */
        int kept = -1;
        // Kiro Kiro
        long lightUntil = -1;
        long heavyUntil = -1;
        int press;
        long pressAt;
        // Sube Sube
        long slideUntil = -1;
        Vec3 slideWay = Vec3.f_82478_;
        long defenseUntil = -1;
        long kickUntil = -1;
        Vec3 kickWay = Vec3.f_82478_;
        // Bane Bane
        long springAt = -1;
        long hopUntil = -1;
        long nextHop;
        final Set<Integer> hopped = new HashSet<>();
        long cannonAt = -1;
        long cannonUntil = -1;
        Vec3 cannonWay = Vec3.f_82478_;
        // Bomu Bomu
        final List<Bomb> bombs = new ArrayList<>();
        // Kuku Kuku
        final KukuKit.Cooking cooking = new KukuKit.Cooking();
        // Shari Shari
        long driveUntil = -1;
        long chargeAt = -1;
        long chargeUntil = -1;
        Vec3 chargeWay = Vec3.f_82478_;
        // Beri Beri
        /** Where the user was a tick ago and how they have been going since (blocks a tick): their own steps, which no motion on the server shows. */
        Vec3 stood;
        Vec3 going = Vec3.f_82478_;
        long splitSince = -1;
        long splitUntil = -1;
        long clapAt = -1;
        long scatterAt = -1;
        Vec3 scatterTo;
        Vec3 scatterWay = Vec3.f_82478_;
        long bouncedAt;
        final List<BeriKit.Shot> shots = new ArrayList<>();
        // Fuku Fuku
        long disguiseUntil = -1;
        String form;
        long formSent;
        /** No fall damage until then (a move's own landing). */
        long safeUntil = -1;
    }

    /** A bomb in flight (Bomu Bomu's Bomb Shot): where, its speed, its age. */
    static final class Bomb {
        Vec3 at;
        Vec3 v;
        int age;

        Bomb(Vec3 at, Vec3 v) {
            this.at = at;
            this.v = v;
        }
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());

    private Lesser() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    /** Their state if they have one (never makes one). */
    static State peek(ServerPlayer player) {
        return STATES.get(player.m_20148_());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static boolean busy(ServerPlayer player) {
        return now(player) < state(player).busyUntil || player.m_20159_();
    }

    /** A key pressed this long (ticks) before a move is over is kept for its end, not lost. */
    public static final int EARLY = 6;

    /** {@code ability}'s key pressed while the body is not free: kept if it is about to be (the last one pressed counts). */
    static void keep(ServerPlayer player, int ability) {
        State s = state(player);
        if (s.busyUntil - now(player) <= EARLY) {
            s.kept = ability;
        }
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return MoveRests.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        MoveRests.start(player, move, ticks);
        FruitServer.sync(player);
    }

    /** One of the existing clips (and, with Ryou on, the Conqueror's spark: ConquerorAura.moved). */
    static void animate(ServerPlayer player, String clip) {
        HakiServerController.animate(player, clip, 1);
    }

    /** A longer clip borrowed for its pose, held only for its move's {@code ticks} (ClipHold). */
    static void animate(ServerPlayer player, String clip, int ticks) {
        ClipHold.play(player, clip, ticks);
    }

    /** One of the lesser fruits' sounds (LesserSounds: each one of Minecraft's own). */
    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        SoundEvent event = com.hexhaki.piece.PieceSounds.event(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    /**
     * 5.9.3: one of the lesser fruits' 3D bursts (lesser/LesserBursts) for everyone near: its style, place, way, size, tint (exact in
     * the message's float) and life.
     */
    static void burst(ServerPlayer player, int style, Vec3 at, Vec3 way, double size, int rgb, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(LesserBursts.KIND, style, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, (float) (rgb & 0xFFFFFF), 0.0F, 0.0F, (float) size, ticks));
    }

    /** A burst that lasts its own life. */
    static void burst(ServerPlayer player, int style, Vec3 at, Vec3 way, double size) {
        burst(player, style, at, way, size, 0, LesserBursts.life(style, size));
    }

    /** A blow landing on {@code body}, tinted {@code rgb}, along {@code way}. */
    static void impact(ServerPlayer player, LivingEntity body, Vec3 way, double size, int rgb) {
        burst(player, LesserBursts.IMPACT, StyleCombat.middle(body), way, size, rgb, LesserBursts.life(LesserBursts.IMPACT, size));
    }

    /** Minecraft's own particles, seen by everyone near. */
    static void puff(ServerPlayer player, ParticleOptions type, Vec3 at, int count, double spread, double speed) {
        ((ServerLevel) player.m_9236_()).m_8767_(type, at.f_82479_, at.f_82480_, at.f_82481_, count, spread, spread * 0.5, spread, speed);
    }

    /** A ring of dust and cloud on the ground round {@code at} (a landing, a slam). */
    static void ring(ServerPlayer player, Vec3 at, double radius, int count) {
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2.0 * i / count;
            Vec3 p = at.m_82520_(Math.cos(a) * radius, 0.1, Math.sin(a) * radius);
            puff(player, ParticleTypes.f_123759_, p, 2, 0.15, 0.04);
            puff(player, ParticleTypes.f_123796_, p, 1, 0.1, 0.02);
        }
    }

    /** The user's motion set (and sent to their client: hurtMarked). */
    static void push(ServerPlayer player, Vec3 v) {
        player.m_20256_(v);
        player.f_19864_ = true;
    }

    /** Where the user looks, flat (along the ground). */
    static Vec3 flat(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        Vec3 f = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        return f.m_82556_() < 1e-6 ? new Vec3(0, 0, 1) : f.m_82541_();
    }

    /** A blow on {@code body}: damage and a throw (PikaMoves.hit), and the Conqueror's lightning out of where it lands. */
    static boolean hit(ServerPlayer player, LivingEntity body, float damage, Vec3 thrown, boolean heavy) {
        boolean landed = PikaMoves.hit(player, body, damage, thrown, heavy);
        if (landed) {
            ConquerorAura.mixed(player, StyleCombat.middle(body), 1.4, 3, -0.8);
        }
        return landed;
    }

    /**
     * A blast of the Bomu Bomu no Mi's (Minecraft's own explosion and its sound; blocks untouched): {@code power} as a creeper's 3; its
     * user is never hurt by it (their passive) and the Conqueror's lightning blows out of it.
     */
    static void blast(ServerPlayer player, Vec3 at, Vec3 way, float power) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        burst(player, LesserBursts.BOMU_BLAST, at, way, power);
        level.m_254849_(player, at.f_82479_, at.f_82480_, at.f_82481_, power, Level.ExplosionInteraction.NONE);
        ConquerorAura.exploded(player, level, at, power * 2.0);
    }

    /** A slam's shake for everyone near (the original's camera shake). */
    static void shake(ServerPlayer player, Vec3 at, double radius, float strength, int ticks) {
        Impact.quake((ServerLevel) player.m_9236_(), at, radius, strength, ticks);
    }

    /** The first block between {@code from} and {@code to}, or null. */
    static Vec3 wall(ServerPlayer player, Vec3 from, Vec3 to) {
        BlockHitResult hit = Hulls.clip(player.m_9236_(), from, to, player);
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_() : null;
    }

    // ------------------------------------------------------------------------------------------------------------ every tick

    /** As {@link #tick(ServerPlayer)}, and a key kept for now pressed on {@code kit}. */
    static void tick(ServerPlayer player, com.hexhaki.fruit.FruitKit kit) {
        tick(player);
        State s = STATES.get(player.m_20148_());
        if (s != null && s.kept >= 0 && now(player) >= s.busyUntil) {
            int ability = s.kept;
            s.kept = -1;
            kit.action(player, 0, ability, 0);
        }
    }

    /** Each user's moves under way, every tick (their kit's tick). */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        KiroKit.tick(player, s, now);
        SubeKit.tick(player, s, now);
        BaneKit.tick(player, s, now);
        BomuKit.tick(player, s, now);
        ShariKit.tick(player, s, now);
        BeriKit.tick(player, s, now);
        KukuKit.tick(player, s, now);
        FukuKit.tick(player, s, now);
    }

    /** All of a user's moves dropped (fruit lost, logged out, cancelled). */
    static void forget(ServerPlayer player) {
        STATES.remove(player.m_20148_());
    }

    static void clear() {
        STATES.clear();
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }

    // ------------------------------------------------------------------------------------------------------------ passives

    /** Damage that is a body's or a thing's blow (a fist, a claw, an arrow, a thrown thing), not fire, falls, magic or blasts. */
    static boolean physical(DamageSource source) {
        String id = source.m_19385_();
        return id != null && (id.equals("player") || id.equals("mob") || id.equals("arrow") || id.equals("trident") || id.equals("thrown")
            || id.equals("sting") || id.equals("mobProjectile") || id.equals("fallingBlock") || id.equals("anvil"));
    }

    /** Whether the striker's blow is a blade's or a point's (a sword, an axe, a katana, an arrow or a trident): Beri Beri's spheres are cut. */
    static boolean sharp(DamageSource source) {
        String id = source.m_19385_();
        if (id != null && (id.equals("arrow") || id.equals("trident"))) {
            return true;
        }
        if (source.m_7639_() instanceof LivingEntity striker) {
            net.minecraft.world.item.Item held = striker.m_21205_().m_41720_();
            return held instanceof net.minecraft.world.item.SwordItem || held instanceof net.minecraft.world.item.AxeItem
                || held instanceof com.hexhaki.piece.sword.KatanaItem;
        }
        return false;
    }

    /** Whether the blow carries Armament Haki (its striker's own: Haki strikes through every smooth or slippery skin). */
    static boolean haki(DamageSource source) {
        Entity striker = source.m_7639_();
        try {
            return striker instanceof ServerPlayer p && com.hexhaki.data.HakiData.flag(p, "armamentOn");
        } catch (RuntimeException e) {
            com.hexhaki.piece.Guard.failed(e, "Lesser.haki");
            return false;
        }
    }

    /** What is left of a blow on a lesser fruit's user (1: all of it). Pure: its fruit, the blow, what they have on. */
    public static double kept(Fruit fruit, String id, boolean physical, boolean haki, boolean own, boolean safe, boolean defending) {
        return kept(fruit, id, physical, haki, own, safe, defending, false, false);
    }

    /**
     * As above, with {@code sharp} (the blow a blade's or a point's) and {@code split} (Beri Beri's body separated): Beri Beri's
     * Spherical Body takes blunt blows' force (Body Separation more), not a blade's, a point's or Haki's.
     */
    public static double kept(Fruit fruit, String id, boolean physical, boolean haki, boolean own, boolean safe, boolean defending,
        boolean sharp, boolean split) {
        if (fruit == Fruit.BERI && physical && !haki && !sharp) {
            return split ? BeriKit.SPLIT_KEPT : BeriKit.BLUNT_KEPT;
        }
        if (id != null && id.equals("fall")) {
            if (safe) {
                return 0.0;
            }
            if (fruit == Fruit.KIRO || fruit == Fruit.BANE) {
                return KiroKit.FALL_KEPT; // Weight Control, Spring Body
            }
        }
        if (fruit == Fruit.BOMU && id != null && id.startsWith("explosion")) {
            return own ? 0.0 : BomuKit.BLAST_KEPT; // Explosive Body
        }
        if (fruit == Fruit.SUBE && physical && !haki) {
            return defending ? SubeKit.DEFENSE_KEPT : SubeKit.SKIN_KEPT; // Slippery Defense, Smooth Skin
        }
        return 1.0;
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Fruit fruit = FruitData.fruit(player);
        if (fruit != Fruit.KIRO && fruit != Fruit.SUBE && fruit != Fruit.BANE && fruit != Fruit.BOMU && fruit != Fruit.BERI) {
            return;
        }
        DamageSource source = event.getSource();
        State s = STATES.get(player.m_20148_());
        long now = now(player);
        boolean defending = s != null && now < s.defenseUntil;
        boolean physical = physical(source);
        boolean haki = physical && haki(source);
        if (fruit == Fruit.BERI && BeriKit.scattered(s) && source.m_7639_() != null && !haki) {
            event.setCanceled(true); // it goes between the balls
            return;
        }
        double kept = kept(fruit, source.m_19385_(), physical, haki, source.m_7639_() == player, s != null && now < s.safeUntil, defending,
            physical && sharp(source), s != null && now < s.splitUntil);
        if (kept < 1.0) {
            event.setAmount((float) (event.getAmount() * kept));
            if (fruit == Fruit.SUBE && physical) {
                SubeKit.glanced(player, defending);
            } else if (fruit == Fruit.BERI && physical) {
                BeriKit.bounced(player, source.m_7639_());
            }
        }
    }

    /** Kiro Kiro's Heavy Body: ten thousand kilos are not knocked about. */
    @SubscribeEvent
    public static void knocked(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && FruitData.fruit(player) == Fruit.KIRO) {
            State s = STATES.get(player.m_20148_());
            if (s != null && now(player) < s.heavyUntil) {
                event.setCanceled(true);
            }
        }
    }

}
