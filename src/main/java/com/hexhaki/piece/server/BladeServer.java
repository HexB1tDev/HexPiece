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

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CBlades;
import com.hexhaki.piece.sword.BladeMastery;
import com.hexhaki.piece.sword.BladeTrait;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.treasure.TreasureBlades;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Each blade's own mastery on the server (6.7.4; the rules in sword/BladeMastery, the characters in sword/BladeTrait). A player's
 * experience with every blade is kept apart, in their persisted profile ("Blades": a blade's key to its experience), so it survives death
 * and is never shared between blades. Every cut a player lands with a blade (SwordServer.strike) adds to that blade's experience, and a
 * foe it fells adds more; a new level is announced in the chat with what it opens. The levels gate the blade's powers ({@link #opens}),
 * sharpen its cuts ({@link #sharpen}), and from {@link BladeMastery#TRAIT} on its character shapes each cut ({@link #shape}) and
 * follows it ({@link #follow}). The player's client is told every blade's experience (network/S2CBlades) at login and on each change.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BladeServer {
    /** The profile's compound of blades' experience. */
    static final String TAG = "Blades";

    private BladeServer() {
    }

    static CompoundTag tag(ServerPlayer player) {
        CompoundTag root = ProfileServer.root(player);
        if (!root.m_128441_(TAG)) {
            root.m_128365_(TAG, new CompoundTag());
        }
        return root.m_128469_(TAG);
    }

    /** The player's experience with {@code katana} (in op mode: all it takes). */
    public static int xp(ServerPlayer player, Katana katana) {
        if (katana != null && OpMode.on(player)) {
            return BladeMastery.need(katana, BladeMastery.MAX);
        }
        return katana == null ? 0 : Math.max(0, tag(player).m_128451_(katana.key()));
    }

    /** The player's level with {@code katana}. */
    public static int level(ServerPlayer player, Katana katana) {
        return katana == null ? 0 : BladeMastery.level(katana, xp(player, katana));
    }

    /** Whether the player's {@code katana} has reached {@code gate} (always in op mode). */
    public static boolean opens(ServerPlayer player, Katana katana, int gate) {
        return katana != null && (OpMode.on(player) || BladeMastery.open(katana, level(player, katana), gate));
    }

    /** {@code gate}'s refusal, said in the chat: what the blade must reach first. */
    public static void refuse(ServerPlayer player, Katana katana, int gate) {
        Say.hint(player, Say.BLADE, katana.display() + " opens " + BladeMastery.opens(katana, gate) + " at mastery " + gate + " §7(now "
            + level(player, katana) + ")");
    }

    /** {@code xp} more with {@code katana}; a level that opens something is announced, with what it opens. */
    public static void gain(ServerPlayer player, Katana katana, int xp) {
        if (katana == null || xp <= 0 || OpMode.on(player)) {
            return;
        }
        int before = xp(player, katana);
        int after = (int) Math.min(Integer.MAX_VALUE, (long) before + xp);
        tag(player).m_128405_(katana.key(), after);
        int was = BladeMastery.level(katana, before);
        int now = BladeMastery.level(katana, after);
        for (int l = was + 1; l <= now; l++) {
            String opens = BladeMastery.opens(katana, l);
            if (!opens.isEmpty()) {
                Say.to(player, Say.BLADE, katana.display() + " " + l, "opens " + opens);
            }
        }
        if (now > was) {
            com.hexhaki.piece.PieceSounds.play(player, com.hexhaki.piece.progress.ProgressRules.SOUND, 0.8F, 1.25F);
        }
        sync(player);
    }

    /** Sets the player's {@code katana} to the start of {@code level} (an operator's command). */
    public static void set(ServerPlayer player, Katana katana, int level) {
        tag(player).m_128405_(katana.key(), BladeMastery.need(katana, level));
        sync(player);
    }

    /** A pirate swordsman beaten by a player: now and then the crew's blade they carried lies where they fell ({@link TreasureBlades#FALLEN}). */
    static void leaves(com.hexhaki.piece.npc.SeaFighter fallen, java.util.function.IntUnaryOperator rand) {
        Katana blade = fallen.katana();
        if (blade != null && blade.patrol() && rand.applyAsInt(100) < TreasureBlades.FALLEN) {
            fallen.m_19983_(com.hexhaki.piece.PieceItems.stack(blade));
        }
    }

    /** The player's client told every blade's experience. */
    public static void sync(ServerPlayer player) {
        Katana[] all = Katana.values();
        int[] xp = new int[all.length];
        for (Katana k : all) {
            xp[k.ordinal()] = xp(player, k);
        }
        PieceNetwork.sendTo(player, new S2CBlades(xp));
    }

    /** How much harder the player's {@code katana} cuts at its mastery. */
    public static float sharpen(ServerPlayer player, Katana katana) {
        return katana == null ? 1.0F : BladeMastery.damage(level(player, katana));
    }

    /** The share of a cooldown left with the player's {@code katana} (its character Swift Hand shortens them). */
    public static double cooldown(ServerPlayer player, Katana katana) {
        return katana != null && BladeTrait.of(katana) == BladeTrait.SWIFT && opens(player, katana, BladeMastery.TRAIT)
            ? BladeTrait.SWIFT_COOLDOWN : 1.0;
    }

    /** A cut as its blade's character shapes it before it lands: its damage, its throw and its stun. */
    public record Shaped(float damage, Vec3 launch, int stun, boolean critical) {
    }

    /**
     * The cut about to land on {@code target} with the player's {@code katana}: sharpened by the mastery, and from
     * {@link BladeMastery#TRAIT} on shaped by its character (a critical cut, a deeper cut on the wounded, a farther throw, a longer stun).
     */
    public static Shaped shape(ServerPlayer player, Katana katana, LivingEntity target, float damage, Vec3 launch, int stun) {
        float d = damage * sharpen(player, katana);
        if (katana == null || !opens(player, katana, BladeMastery.TRAIT)) {
            return new Shaped(d, launch, stun, false);
        }
        float strength = BladeTrait.strength(OpMode.on(player) ? BladeMastery.MAX : level(player, katana));
        boolean critical = false;
        switch (BladeTrait.of(katana)) {
            case KEEN -> {
                if (player.m_217043_().m_188500_() < BladeTrait.KEEN_CHANCE * strength) {
                    d *= BladeTrait.KEEN_DAMAGE;
                    critical = true;
                }
            }
            case HUNT -> {
                if (target.m_21223_() < target.m_21233_() * BladeTrait.HUNT_BELOW) {
                    d *= BladeTrait.HUNT_DAMAGE;
                    critical = true;
                }
            }
            case TIDE -> launch = launch.m_82490_(BladeTrait.TIDE_THROW);
            case HEAVY -> {
                launch = launch.m_82490_(BladeTrait.HEAVY_THROW);
                stun += BladeTrait.ticks(BladeTrait.HEAVY_STUN, strength);
            }
            case SHOCK -> stun += BladeTrait.ticks(BladeTrait.SHOCK_STUN, strength);
            default -> {
            }
        }
        return new Shaped(d, launch, stun, critical);
    }

    /**
     * The cut has landed on {@code target} for {@code damage}: the blade learns from it (more if it fell), and from
     * {@link BladeMastery#TRAIT} on its character follows the cut (bleeding, poison, fire, a chill, a hold, blindness, dread, the
     * wielder healed, armour cut through). Returns the trait's colour for the cut's sparks (0 for the plain ones).
     */
    public static int follow(ServerPlayer player, Katana katana, LivingEntity target, float damage) {
        if (katana == null) {
            return 0;
        }
        boolean fell = !target.m_6084_();
        int learnt = BladeMastery.hit(damage) + (fell ? BladeMastery.kill((float) Vigors.worth(target)) : 0);
        if (!OpMode.on(player)) {
            gain(player, katana, learnt);
        }
        BladeTrait trait = BladeTrait.of(katana);
        if (trait == BladeTrait.PLAIN || !opens(player, katana, BladeMastery.TRAIT)) {
            return 0;
        }
        float strength = BladeTrait.strength(OpMode.on(player) ? BladeMastery.MAX : level(player, katana));
        if (!fell) {
            switch (trait) {
                case BLEED -> com.hexhaki.gore.Gore.bleed(player, target, BladeTrait.BLEED_AMOUNT, BladeTrait.ticks(BladeTrait.BLEED_TICKS, strength));
                case VENOM -> effect(target, MobEffects.f_19614_, BladeTrait.ticks(BladeTrait.LONG, strength), 0);
                case BURN -> target.m_20254_(Math.round(BladeTrait.BURN_SECONDS * strength));
                case FROST -> effect(target, MobEffects.f_19597_, BladeTrait.ticks(BladeTrait.LONG, strength), 1);
                case TIDE -> effect(target, MobEffects.f_19597_, BladeTrait.ticks(BladeTrait.SHORT, strength), 0);
                case BIND -> effect(target, MobEffects.f_19597_, BladeTrait.ticks(BladeTrait.SHORT / 2, strength), 5);
                case BLIND -> effect(target, MobEffects.f_19610_, BladeTrait.ticks(BladeTrait.SHORT, strength), 0);
                case DREAD -> effect(target, MobEffects.f_19613_, BladeTrait.ticks(BladeTrait.LONG, strength), 0);
                case SUNDER -> {
                    target.f_19802_ = 0;
                    target.m_6469_(player.m_269291_().m_269425_(), damage * BladeTrait.SUNDER_SHARE * strength);
                }
                default -> {
                }
            }
        }
        if (trait == BladeTrait.DRAIN) {
            player.m_5634_(damage * BladeTrait.DRAIN_SHARE * strength);
        }
        return trait.colour & 0xFFFFFF;
    }

    /** {@code effect} on {@code target} for {@code ticks} at {@code amplifier}, its particles and icon shown. */
    static void effect(LivingEntity target, net.minecraft.world.effect.MobEffect effect, int ticks, int amplifier) {
        target.m_7292_(new MobEffectInstance(effect, ticks, amplifier, false, true, true));
    }

    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sync(player);
        }
    }
}
