package com.hexhaki.piece.client;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.QuestHudView;
import com.hexhaki.piece.ui.QuestsView;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** The owner's Progression list, phase 2: the tracked quests on the HUD (ui/QuestHudView), from the server's last word (QuestsView.latest). */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class QuestHud {
    private QuestHud() {
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hexpiece_quests", (gui, graphics, partialTick, width, height) -> {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91074_ == null || mc.f_91080_ != null) {
                return; // not over a menu
            }
            com.hexhaki.piece.ui.EventInfo.hereX = mc.f_91074_.m_20185_();
            com.hexhaki.piece.ui.EventInfo.hereZ = mc.f_91074_.m_20189_();
            QuestHudView.draw(new GuiCanvas(graphics, mc.f_91062_, null), width, height, QuestsView.latest,
                com.hexhaki.piece.ui.EventInfo.latest, System.currentTimeMillis(), com.hexhaki.piece.ui.EventInfo.hereX,
                com.hexhaki.piece.ui.EventInfo.hereZ);
        });
    }
}
