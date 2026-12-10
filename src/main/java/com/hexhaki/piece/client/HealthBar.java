package com.hexhaki.piece.client;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.progress.Mine;
import com.hexhaki.piece.ui.HealthBarView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The owner's Progression list, phase 1 (Vitality: "Use a single numerical health bar instead of multiple heart rows"): the game's hearts
 * not drawn; ui/HealthBarView's one bar in their first row's place, with the player's level, however much health their Vitality gives.
 * The rows above it (armour, then the soul bar) sit on it as on one row of hearts (Forge's left height raised by a row, as the hearts
 * raise it). In creative and spectator, and with the GUI hidden, nothing is drawn, as the hearts are not.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class HealthBar {
    /** The health last drawn, and when a blow last showed (ms). */
    private static float last = -1.0F;
    private static long hitAt;
    /** How long a blow's flash lasts (ms). */
    static final long FLASH = 350L;

    private HealthBar() {
    }

    @SubscribeEvent
    public static void hearts(RenderGuiOverlayEvent.Pre event) {
        try {
            if (event.getOverlay() != VanillaGuiOverlay.PLAYER_HEALTH.type()) {
                return;
            }
            event.setCanceled(true);
            Minecraft mc = Minecraft.m_91087_();
            LocalPlayer player = mc.f_91074_;
            if (player == null || mc.f_91066_.f_92062_ || player.m_7500_() || player.m_5833_()) {
                return;
            }
            int width = event.getWindow().m_85445_();
            int height = event.getWindow().m_85446_();
            ForgeGui gui = mc.f_91065_ instanceof ForgeGui forge ? forge : null;
            int lift = gui == null ? 39 : gui.leftHeight;
            float health = player.m_21223_();
            long now = System.currentTimeMillis();
            if (last >= 0.0F && health < last - 0.01F) {
                hitAt = now;
            }
            last = health;
            int state = player.m_21023_(MobEffects.f_19615_) ? HealthBarView.WITHER : player.m_21023_(MobEffects.f_19614_) ? HealthBarView.POISON
                : HealthBarView.NORMAL;
            double hit = Math.max(0.0, 1.0 - (now - hitAt) / (double) FLASH);
            HealthBarView.draw(new GuiCanvas(event.getGuiGraphics(), mc.f_91062_, null), width / 2 - 91, height - lift, health,
                player.m_21233_(), player.m_6103_(), Mine.level, state, hit, now / 1000.0);
            if (gui != null) {
                gui.leftHeight += 10; // one row, as one row of hearts raises it
            }
        } catch (RuntimeException failure) {
            // the game's hearts are gone either way; never a crash for a bar
        }
    }
}
