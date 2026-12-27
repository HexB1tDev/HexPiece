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
package com.hexhaki.piece.client.island;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.ui.GuideView;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;

/** The sign over what the player is led to (ui/GuideView), where the view of this very frame has it. */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class GuideHud {
    /** How high the world's view is this frame (degrees). */
    private static double fov = 70.0;

    private GuideHud() {
    }

    @SubscribeEvent
    public static void register(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hexpiece_guide", (gui, graphics, partialTick, width, height) -> {
            Minecraft mc = Minecraft.m_91087_();
            if (Chart.follow.isEmpty() || mc.f_91074_ == null || mc.f_91080_ != null || mc.f_91074_.m_9236_().m_46472_() != Level.f_46428_) {
                return;
            }
            Chart.Goal to = Chart.goal();
            if (to == null) {
                return;
            }
            Camera view = mc.f_91063_.m_109153_();
            Vec3 eye = view.m_90583_();
            double[] from = {to.x() - eye.f_82479_, Double.isNaN(to.y()) ? 0.0 : to.y() + 6.0 - eye.f_82480_, to.z() - eye.f_82481_};
            double[] at = GuideView.place(from, line(view.m_253058_()), line(view.m_253028_()), line(view.m_252775_()), fov, width / (double) Math.max(1, height));
            GuideView.draw(new GuiCanvas(graphics, mc.f_91062_, null), width, height, to, Math.hypot(to.x() - mc.f_91074_.m_20185_(), to.z() - mc.f_91074_.m_20189_()), at,
                System.nanoTime() / 1.0E9 % 1000.0);
        });
    }

    private static double[] line(Vector3f v) {
        return new double[] {v.x, v.y, v.z};
    }

    /** The view's height as it is at last, whatever has widened it. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
    public static final class View {
        private View() {
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void fov(ViewportEvent.ComputeFov event) {
            if (event.usedConfiguredFov()) {
                GuideHud.fov = event.getFOV();
            }
        }
    }
}
