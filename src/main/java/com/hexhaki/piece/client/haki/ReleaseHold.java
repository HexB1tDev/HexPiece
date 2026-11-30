package com.hexhaki.piece.client.haki;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.5.0 (the owner: "dont let the player be able to move while doing this move"): while one's own Conqueror's release plays
 * (network/S2CHold), the movement keys do nothing: no walking, no jumping, no sneaking (the server holds the player on the spot too).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ReleaseHold {
    private static int left;

    private ReleaseHold() {
    }

    public static void hold(int ticks) {
        left = Math.max(left, Math.max(0, ticks));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && left > 0) {
            left--;
        }
    }

    @SubscribeEvent
    public static void steady(MovementInputUpdateEvent event) {
        if (left <= 0 || event.getEntity() != Minecraft.m_91087_().f_91074_) {
            return;
        }
        net.minecraft.client.player.Input input = event.getInput();
        input.f_108566_ = 0.0F;
        input.f_108567_ = 0.0F;
        input.f_108572_ = false;
        input.f_108573_ = false;
    }
}
