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
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.piece.lesser.LesserBursts;
import com.hexhaki.piece.treasure.FruitLedger;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * The Magical Root's work (treasure/MagicalRootItem): the eater's Devil Fruit torn out as /hp fruit remove takes it (its moves ended, its
 * form left, its mastery gone), and its place in the world's ledger freed at once (treasure/FruitLedger.lost), so the next treasure map
 * may lead to it.
 */
public final class RootServer {
    /** The most fruits one body can hold (an enum's fruit and the Nika fruit). */
    static final int MOST = 2;
    /** Said to someone once until they have let go of the root this long (ticks). */
    static final int REFUSED = 30;
    private static final Map<UUID, Long> TOLD = WorldMemory.of(new HashMap<>());
    /** The Nika fruit's colour (the enum's fruits have their own). */
    static final int NIKA_COLOUR = 0xA45CFF;

    private RootServer() {
    }

    /** Whether {@code player} has a Devil Fruit's power to lose (either side). */
    public static boolean rooted(Player player) {
        return TreasureServer.held(player) != null;
    }

    /** Said to whoever bites it with no fruit in them. */
    public static void nothing(ServerPlayer player) {
        long now = player.m_9236_().m_46467_();
        Long told = TOLD.put(player.m_20148_(), now);
        if (told != null && now - told < REFUSED && now >= told) {
            return; // the key held down: said once
        }
        Say.to(player, Say.SEA, "Magical Root", "§7There is no Devil Fruit in this body to tear out.");
    }

    /** Every Devil Fruit in {@code player} torn out and free in the world again; how many there were. */
    public static int uproot(ServerPlayer player) {
        int torn = 0;
        for (String key = TreasureServer.held(player); key != null && torn < MOST; key = TreasureServer.held(player)) {
            Component name = TreasureServer.fruit(key, null).m_41786_();
            remove(player, key);
            if (TreasureServer.held(player) != null && key.equals(TreasureServer.held(player))) {
                return torn; // still theirs: nothing was torn out, nothing is said to be
            }
            boolean freed = TreasureServer.ledger(player.m_284548_()).lost(key, player.m_20148_());
            torn++;
            player.m_5661_(Component.m_237113_(Say.line(Say.SEA, "Magical Root", "")).m_7220_(name).m_7220_(Component.m_237113_(freed
                ? " §7is torn out and lost to the sea: a treasure map may lead to it again." : " §7is torn out and gone.")), false);
            if (torn == 1) {
                seen(player, FruitLedger.NIKA.equals(key) ? NIKA_COLOUR : Fruit.valueOf(key).colour & 0xFFFFFF);
            }
        }
        return torn;
    }

    static void remove(ServerPlayer player, String key) {
        if (!FruitLedger.NIKA.equals(key)) {
            FruitServer.removeFruit(player);
            return;
        }
        GearServerController.cancelAll(player);
        GearData.setMastery(player, 0);
        GearData.respec(player);
        GearData.hasFruit(player, false);
        NikaAwakening.sleep(player); // whoever eats the fruit next awakens it again
        GearServerController.broadcast(player);
        GearServerController.sync(player);
    }

    /** The roots climbing the body and the power drawn out of it before the eyes, away into the sky (lesser/LesserBursts.UPROOT), with its sounds. */
    static void seen(ServerPlayer player, int rgb) {
        double yaw = Math.toRadians(player.m_146908_());
        Lesser.burst(player, LesserBursts.UPROOT, player.m_20182_(), new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw)), 1.0, rgb, LesserBursts.life(LesserBursts.UPROOT, 1.0));
        sound(player, "block.roots.break", 1.2F, 0.6F);
        sound(player, "block.beacon.deactivate", 0.9F, 0.8F);
    }

    /** One of Minecraft's own sounds, by its name. */
    private static void sound(ServerPlayer player, String name, float volume, float pitch) {
        player.m_9236_().m_6263_(null, player.m_20185_(), player.m_20186_() + 1.0, player.m_20189_(),
            SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft", name)), SoundSource.PLAYERS, volume, pitch);
    }
}
