package com.hexhaki.piece.client.haki;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The owner's daze (ui/DazeView): while one's own body lies stunned (every Conqueror's stun knocks it down: server/HakiFalls,
 * network/S2CFall, client/fx/Tumbles.fall tells this), the view is seen through heavy eyelids. Drawn under the HUD (the bars on top of it,
 * never moved).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class DazeBlink {
    private static double from = -1.0;
    private static double until = -1.0;

    private DazeBlink() {
    }

    /** One's own body was stunned for {@code down} ticks (a longer stun stretches the one there is). */
    public static void stunned(int down) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91073_ == null || down <= 0) {
            return;
        }
        double now = minecraft.f_91073_.m_46467_();
        if (until < now) {
            from = now;
        }
        until = Math.max(until, now + down);
    }

    static void draw(GuiGraphics graphics, int width, int height, float partial) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (until < 0.0 || minecraft.f_91073_ == null) {
            return;
        }
        double now = minecraft.f_91073_.m_46467_() + partial;
        if (now >= until) {
            until = -1.0;
            return;
        }
        com.hexhaki.piece.ui.DazeView.paint(new com.hexhaki.piece.client.ui.GuiCanvas(graphics, minecraft.f_91062_, null), width, height,
            com.hexhaki.piece.ui.DazeView.lids(now - from, until - from));
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        from = -1.0;
        until = -1.0;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        public static void registerDazeOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_daze", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height, partialTick));
        }
    }
}
