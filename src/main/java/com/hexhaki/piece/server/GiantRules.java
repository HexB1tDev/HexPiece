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
import com.hexhaki.network.GearAction;
import com.hexhaki.patch.FinalServerPatch;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.gear.NikaGiant;
import com.hexhaki.piece.gomu.GomuClock;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Gum-Gum Gigante, the giant's own rules (the original's {@code gigante} flag turns the body {@link NikaGiant#SIZE} times its size):
 * <ul>
 *   <li>it is heavy: it walks at {@link NikaGiant#SLOW} less than its user's pace and never bounds
 *       ({@code GearServerController.tickBouncyWalk} asks {@link #heavy} first);</li>
 *   <li>its fists are all it has: the left click is the game's own blow, thrown from the giant's eye with the giant's reach
 *       ({@link #punch}; the original's {@code giganteStrength} makes every blow of a giant 2.2 times as strong), the right click its
 *       grab ({@code GiantGrab}). No other move starts until its key is pressed again ({@link #alone}).</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class GiantRules {
    static final UUID SLOW = UUID.fromString("5a7f2e0c-6c1f-4d58-9f5e-2b7a6b1f9d31");
    /** When each giant last struck. */
    private static final Map<UUID, Long> STRUCK = WorldMemory.of(new HashMap<>());

    private GiantRules() {
    }

    public static boolean giant(Player player) {
        return GearData.flag(player, "gear5") && GearData.flag(player, "gigante");
    }

    /** Whether {@code action} is one a giant may still do: grow small again, or let go of what was held before. (Its grab and Gear 5's end never ask.) */
    static boolean alone(GearAction action) {
        return action == GearAction.GIANT_START || action == GearAction.GIANT_RELEASE || action == GearAction.RUBBER_WORLD_RELEASE;
    }

    /** In {@code tickBouncyWalk}, in place of its {@code mechanicsCharging}: no bounding step while a jump is held, nor for a giant. */
    public static boolean heavy(ServerPlayer player) {
        return GearData.flag(player, "jumpHeld") || GearData.flag(player, "lanceHolding") || giant(player);
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        AttributeInstance speed = player.m_21051_(Attributes.f_22279_);
        if (speed == null) {
            return;
        }
        boolean slow = speed.m_22111_(SLOW) != null;
        boolean giant = giant(player);
        if (giant && !slow) {
            speed.m_22118_(new AttributeModifier(SLOW, "Gigante weight", -NikaGiant.SLOW, AttributeModifier.Operation.MULTIPLY_TOTAL));
            if (GearData.flag(player, "bounding")) {
                GearData.flag(player, "bounding", false); // its step was a bound: it stands on its own weight from now on
            }
        } else if (!giant && slow) {
            speed.m_22120_(SLOW);
            STRUCK.remove(player.m_20148_());
        }
    }

    /** The left click of a giant (client/gear/NikaKeys): the game's own blow, from its own eye, as far as its arm reaches. */
    static void punch(ServerPlayer player) {
        if (!giant(player) || !player.m_6084_() || player.m_5833_() || GearData.integer(player, "grabHeld") != 0) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        long now = level.m_46467_();
        Long last = STRUCK.get(player.m_20148_());
        if (last != null && now - last < NikaGiant.EVERY && now >= last) {
            return;
        }
        STRUCK.put(player.m_20148_(), now);
        Vec3 eye = FinalServerPatch.attackEye(player);
        Vec3 look = player.m_20154_();
        LivingEntity struck = null;
        double nearest = Double.MAX_VALUE;
        java.util.List<LivingEntity> near = level.m_6443_(LivingEntity.class,
            UoMoves.box(eye, eye.m_82549_(look.m_82490_(NikaGiant.REACH))).m_82400_(NikaGiant.FIST + 1.0),
            e -> e != player && e.m_6084_() && !e.m_5833_() && com.hexhaki.fruit.FruitUtil.foe(player, e) && !BlockHomieServer.mine(player, e));
        for (LivingEntity body : near) {
            double along = NikaGiant.along(eye.f_82479_, eye.f_82480_, eye.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_,
                body.m_20185_(), body.m_20186_(), body.m_20189_(), body.m_20205_(), body.m_20206_());
            if (along >= 0.0 && along < nearest && PikaMoves.seen(player, eye, StyleCombat.middle(body))) {
                nearest = along;
                struck = body;
            }
        }
        if (struck == null) {
            return;
        }
        Vec3 at = StyleCombat.middle(struck);
        Vec3 thrown = new Vec3(look.f_82479_, 0.0, look.f_82481_).m_82541_().m_82490_(NikaGiant.THROW).m_82520_(0.0, 0.42, 0.0);
        player.m_5706_(struck); // the game's own blow: the hand's strength, its enchantments, its recharge
        for (LivingEntity body : near) {
            if (body != struck && StyleCombat.middle(body).m_82554_(at) <= NikaGiant.FIST + body.m_20205_() * 0.5) {
                body.m_6469_(StyleCombat.of(player), NikaGiant.BESIDE); // caught by the same fist
                push(body, thrown);
            }
        }
        push(struck, thrown);
        boolean haki = GomuMoves.haki(player);
        GomuMoves.fx(player, GomuClock.HIT, struck.m_19879_(), at, look, 0, haki ? 1 : 0, GomuClock.HIT_JET, NikaGiant.BANG, 0);
        ConquerorAura.mixed(player, at, 2.6, 4, 1.0);
        com.hexhaki.piece.PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, 0.9F, 0.8F);
        com.hexhaki.fx.Impact.quake(level, at, 14.0, 0.35F, 6);
    }

    static void push(LivingEntity body, Vec3 thrown) {
        if (!com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            body.m_20256_(thrown);
            body.f_19864_ = true;
        }
    }
}
