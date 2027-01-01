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

import com.hexhaki.fruit.FruitKit;
import com.hexhaki.piece.style.ActionGate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The shared combat-action state (style/ActionGate's rules): one body, two presets. Every Devil Fruit action the original's server
 * hands to a kit ({@code FruitServer.action}'s {@code FruitKit.action}, PiecePatch VIRTUAL_REDIRECTS) passes {@link #fruitAction}; every
 * fighting-style press asks {@link #styleMay}. A fruit move does not start while the style's move is short of its transition point or a
 * style key is held (a charge); a style move does not start during a fruit move's startup or while a fruit key is held. Releases always
 * pass, so no charge is ever left held. The state is the server's alone (the client only routes keys: client/SecondaryPreset), bounded
 * (one small entry per player online) and let go at death, logout and a change of world.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class CombatActions {
    /** A player's fruit side: the last press and the fruit keys held (slot or M2, each with its press tick). */
    static final class Fruit {
        long pressed = -1;
        final Map<Integer, Long> held = new HashMap<>();
        /** Keys whose press was not taken: their release is not handed to the kit either (it never saw the press). */
        final java.util.Set<Integer> refused = new java.util.HashSet<>();

        long oldestHold() {
            long oldest = -1;
            for (long at : this.held.values()) {
                oldest = oldest < 0 ? at : Math.min(oldest, at);
            }
            return oldest;
        }
    }

    /** The M2 button's slot among the held fruit keys (ability slots are 0 and up). */
    static final int USE = -1;
    private static final Map<UUID, Fruit> FRUIT = WorldMemory.of(new HashMap<>());

    private CombatActions() {
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /**
     * The original's {@code kit.action(player, kind, ability, flags)} in {@code FruitServer.action}: a press passes only when the style
     * has handed over (style/ActionGate.fruitMay), a release always.
     */
    public static void fruitAction(FruitKit kit, ServerPlayer player, int kind, int ability, int flags) {
        long now = now(player);
        Fruit f = FRUIT.computeIfAbsent(player.m_20148_(), id -> new Fruit());
        int key = kind == 3 || kind == 4 ? USE : ability;
        if (ActionGate.press(kind) && !OpMode.on(player) && !fruitMay(player, now)) {
            if (kind != 2) {
                f.refused.add(key);
            }
            return; // the style's move has not handed over yet (or a style key is held): the press is not taken
        }
        if (ActionGate.letGo(kind) && f.refused.remove(key)) {
            return; // the release of a press that was not taken: the kit never saw the press
        }
        if (ActionGate.press(kind)) {
            f.refused.remove(key);
            f.pressed = now;
            if (kind == 0) {
                f.held.put(ability, now);
            } else if (kind == 3) {
                f.held.put(USE, now);
            }
        } else if (kind == 1) {
            f.held.remove(ability);
        } else if (kind == 4) {
            f.held.remove(USE);
        }
        kit.action(player, kind, ability, flags);
    }

    /** Whether a fruit move may start now: the style's move past its transition point, no style key held. */
    public static boolean fruitMay(ServerPlayer player, long now) {
        if (Pins.pinned(player, now) || HakiFalls.down(player)) {
            return false; // held in another's cutscene (server/Pins), or down and stunned
        }
        if (GomuMoves.busy(player)) {
            return false; // a rubber arm is still out (server/GomuMoves)
        }
        long handover = StyleServer.handover(player);
        boolean charging = IronFist.committed(player, now) || Kingbreaker.committed(player, now) || SixPowers.busy(player) || SwordServer.committed(player);
        return ActionGate.fruitMay(now, handover < 0 ? -1 : handover, 0, charging);
    }

    /** Whether a fighting-style move may start now: the fruit's last press past its startup, no fruit key held. */
    public static boolean styleMay(ServerPlayer player) {
        if (NikaRules.alone(player)) {
            return false; // Gear 5 fights with the fruit alone
        }
        if (OpMode.on(player)) {
            return true;
        }
        if (Pins.pinned(player, now(player)) || HakiFalls.down(player)) {
            return false; // held in another's cutscene (server/Pins), or down and stunned
        }
        Fruit f = FRUIT.get(player.m_20148_());
        return f == null || ActionGate.styleMay(now(player), f.pressed, f.oldestHold());
    }

    /** How long after its press a fruit's move is still cut off with its user ({@link #cut}, ticks). */
    private static final long UNDER_WAY = 60L;

    /**
     * {@code player} goes down stunned: the fruit's move under way ends where it is, and a key still held lets nothing go when it comes up.
     * The form they have taken (the dragon, the bull, the phoenix, the leopard, the allosaurus) stays on them.
     */
    static void cut(ServerPlayer player) {
        Fruit f = FRUIT.get(player.m_20148_());
        long now = now(player);
        if (f == null || f.held.isEmpty() && (f.pressed < 0 || now - f.pressed > UNDER_WAY)) {
            return;
        }
        f.refused.addAll(f.held.keySet());
        f.held.clear();
        FruitKit kit = com.hexhaki.fruit.FruitData.owns(player) ? com.hexhaki.fruit.FruitServer.kit(player) : null;
        if (kit instanceof UoKit) {
            UoMoves.forget(player);
        } else if (kit instanceof UshiKit) {
            UshiMoves.forget(player);
        } else if (kit instanceof PhoenixKit) {
            PhoenixMoves.forget(player);
        } else if (kit instanceof LucciKit) {
            LucciMoves.forget(player);
        } else if (kit instanceof AlloKit) {
            AlloMoves.forget(player);
        } else if (kit != null) {
            kit.cancel(player);
        }
    }

    /** Every fruit hold let go (the kit cancelled, the powers off): nothing held back any more. */
    public static void forget(ServerPlayer player) {
        FRUIT.remove(player.m_20148_());
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        FRUIT.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        FRUIT.remove(event.getEntity().m_20148_());
    }
}
