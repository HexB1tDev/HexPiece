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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Which of the Nika fruit's moves the original's controller ({@code GearServerController.onAction}) still runs, and when. The base form's
 * are HexPiece's own (server/GomuMoves), so nothing of the original's goes ahead without Gear 5 but the transformation itself. In Gear 5:
 * Goof Ball (the original's whip key: server/NikaWhip), Gum-Gum Gigante, Rubber World and Star Gun; Dawn Whip and the Bajrang Gun have
 * their own keys (network/C2SGomu). The stretching punch, the Rocket, the Gatling and the Coil Spring of the original are gone from both
 * forms: the clicks are the game's own.
 */
public final class NikaRules {
    private NikaRules() {
    }

    /** The original's M1 lock: GearServerController.setM1Cooldown sets "cd_pistol" to the throw's tick + 20, the stretched arm's whole
     * life (StretchStyle.PISTOL: wind-up 6, out 4, held 3, back 7). */
    static final String PISTOL_LOCK = "cd_pistol";

    /**
     * 3.4.9 (the owner: the M1s "should have a cooldown, otherwise you can just spam it and cancel the animation, which isn't should
     * not be possible. You shouldn't be able to punch until the arm is fully returned to your body to avoid lag"): in place of the
     * Pistol's {@code onCooldown(player, "pistol")} in GearServerController.pistol: true while the last arm thrown is still out (until
     * the tick the original's own lock ends), in every mode; the original's no-cooldown mode (HakiServerController.noCooldowns) skipped
     * it, so every click restarted the punch and threw another arm.
     */
    public static boolean armOut(ServerPlayer player, String key) {
        return player.m_9236_().m_46467_() < GearData.longValue(player, PISTOL_LOCK);
    }

    /** Whether {@code action} goes ahead for {@code player}: Gear 5's own moves, none while another of its moves runs, nor for a giant. */
    public static boolean allowed(ServerPlayer player, GearAction action) {
        return GearData.flag(player, "gear5") && awake(action) && !NikaWhip.busy(player) && !BajrangGun.active(player)
            && !StarGun.busy(player) && !StormBolt.active(player) && (!GiantRules.giant(player) || GiantRules.alone(action));
    }

    /**
     * Whether {@code player} fights with the fruit alone: in Gear 5, and while it takes hold, no blade's cut, draw or charge, no fighting
     * style and no Galaxy Impact starts (server/CombatActions, server/SwordServer). A blade in the hand strikes as any item does.
     */
    public static boolean alone(Player player) {
        return GearData.hasFruit(player) && (GearData.flag(player, "gear5") || GearData.integer(player, "transformTick") > 0);
    }

    /** Gear 5's moves that the original's controller runs (their press and their let go). */
    public static boolean awake(GearAction action) {
        return switch (action.name()) {
            case "WHIP", "GIANT_START", "GIANT_RELEASE", "RUBBER_WORLD_START", "RUBBER_WORLD_RELEASE", "STAR_GUN" -> true;
            default -> false;
        };
    }

    /**
     * In the original's {@code beginGiant}, in place of {@code dawn(player)} (Gear 5 with Haki on, which made it the Bajrang Gun): never,
     * so its key is always Gum-Gum Gigante; the Bajrang Gun has its own.
     */
    public static boolean never(ServerPlayer player) {
        return false;
    }

    /**
     * 3.4.4: in Gear 5 the original's whip never gets this far (server/NikaWhip runs Goof Ball and Dawn Whip), so its clip is its own.
     * 3.2.7 (the owner: "Dawn Whip needs a complete rework. That move has to be entirely scrapped and redone ... he actually rotates
     * like a cartoon character. I think that the player's feet should also rotate like a cartoon character"): the whip's clip, in place of
     * the original's {@code animate(player, "gear5_whip", priority)} in {@code GearServerController.whip}: with Haki on in Gear 5 (the
     * original's {@code dawn}: Gear 5 with Armament or Ryou on) the cartoon spin {@code gear5_dawn_whip} (tools/nika_anims.py), else the
     * whip as it was.
     */
    public static void whipClip(ServerPlayer player, String name, int priority) {
        // 3.4.4: the original's whip only runs untransformed now (server/NikaWhip has Gear 5's C): its own clip
        com.hexhaki.gameplay.HakiServerController.animate(player, name, priority);
    }

    /**
     * 3.3.2 (the owner: "shift + space ability is removed"): in GearServerController's mechanicsAction (Shift + Space's press) and
     * skyBounce, in place of {@code GearData.unlocked(player, ability)}: Sky Bounce is never unlocked; anything else as it was.
     */
    public static boolean unlocked(Player player, com.hexhaki.devilfruit.data.GearAbility ability) {
        return ability != com.hexhaki.devilfruit.data.GearAbility.SKY_BOUNCE && GearData.unlocked(player, ability);
    }

    /** In Gatling's tick, Giant's and Coil Spring's start and Coil Spring's let go, in place of their "Gear 5 is up" check: the fruit's eater. */
    public static boolean stretched(Player player, String flag) {
        return GearData.hasFruit(player);
    }

    /**
     * Star Gun strikes one body only (server/StarGun): the bodies its fist reaches in a tick, nearest first from where the fist was the
     * tick before, so the one struck is the first the fist touches.
     */
    public static List<LivingEntity> nearestFirst(List<LivingEntity> found, Vec3 from) {
        if (found.size() < 2 || from == null) {
            return found;
        }
        List<LivingEntity> out = new ArrayList<>(found);
        out.sort(Comparator.comparingDouble(entity -> entity.m_20191_().m_82399_().m_82557_(from)));
        return out;
    }

    /**
     * The original's {@code punchDamage}: a blow of the Nika fruit that is worth {@code base}, stronger with the fruit's Impact upgrade and
     * in Gear 5. Strength and Haki count later and once, as in every fruit's (server/PvpDamage).
     */
    public static float punch(ServerPlayer player, float base) {
        float blow = base * (1.0F + 0.4F * GearData.rank01(player, com.hexhaki.devilfruit.data.GearUpgrade.IMPACT));
        return GearData.flag(player, "gear5") ? blow * GEAR_FIVE : blow;
    }

    /** How much harder Gear 5 strikes. */
    static final float GEAR_FIVE = 1.3F;

    /** The original's {@code dawnPower}, a second count of the Haki on Gear 5's blows: none, Haki is counted once for every hit. */
    public static float dawnPower(ServerPlayer player) {
        return 1.0F;
    }
}
