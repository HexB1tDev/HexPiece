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
package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.network.S2CBossIntro;
import com.hexhaki.piece.network.S2CBossShake;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.KrakenTentacle;
import com.hexhaki.piece.npc.LegendBoss;
import com.hexhaki.piece.npc.RedDragon;
import com.hexhaki.piece.ui.BossBarView;
import com.hexhaki.piece.ui.SiegeHudView;
import com.hexhaki.piece.ui.VaultClockView;
import com.hexhaki.piece.ui.BossIntroView;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The legendary bosses on this client: their introduction (network/S2CBossIntro: the letterbox, "LEGENDARY" and the name, ui/BossIntroView;
 * the view turned toward the boss while it plays, eased in and out, the player's own aim untouched), the screen shaken at their roars and
 * slams (network/S2CBossShake: the view rolled and pitched a little, the HUD never), and their health bars at the top of the screen
 * (ui/BossBarView: the Kraken's eight tentacles, its own bar once it rises, Pyrrhax's), for the bosses within {@link #BARS_REACH}.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BossFx {
    static final double BARS_REACH = 96.0;
    /** The intro playing (null: none), when it began (ms), and the shakes running: {strength, start ms, length ms}. */
    static S2CBossIntro intro;
    static long introAt;
    static final List<double[]> SHAKES = new ArrayList<>();

    private BossFx() {
    }

    public static void intro(S2CBossIntro m) {
        intro = m;
        introAt = System.currentTimeMillis();
    }

    public static void shake(S2CBossShake m) {
        if (SHAKES.size() < 16) {
            SHAKES.add(new double[] {m.strength(), System.currentTimeMillis(), m.ticks() * 50.0});
        }
    }

    /** Seconds the intro has played (negative: none). */
    static double introAge(long now) {
        if (intro == null) {
            return -1.0;
        }
        double age = (now - introAt) / 1000.0;
        if (age > intro.ticks() / 20.0) {
            intro = null;
            return -1.0;
        }
        return age;
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles event) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91074_ == null || mc.f_91073_ == null) {
            return;
        }
        long now = System.currentTimeMillis();
        // the intro: the view eased round to the boss and back
        double age = introAge(now);
        if (age >= 0.0 && intro != null) {
            Entity boss = mc.f_91073_.m_6815_(intro.entity());
            if (boss != null) {
                Vec3 eye = mc.f_91074_.m_146892_();
                Vec3 at = new Vec3(boss.m_20185_(), boss.m_20186_() + boss.m_20206_() * 0.6, boss.m_20189_());
                if (boss instanceof RedDragon dragon && "spawn".equals(dragon.clip())) {
                    at = dragon.bonesWorldNow((float) event.getPartialTick(), "chest")[0]; // its flight in, followed as it comes
                }
                Vec3 d = at.m_82546_(eye);
                float yaw = (float) Math.toDegrees(Math.atan2(-d.f_82479_, d.f_82481_));
                float pitch = (float) -Math.toDegrees(Math.atan2(d.f_82480_, Math.hypot(d.f_82479_, d.f_82481_)));
                double w = BossIntroView.bars(age, intro.ticks() / 20.0);
                float turn = (float) com.hexhaki.piece.npc.RedDragon.wrap(yaw - event.getYaw());
                event.setYaw(event.getYaw() + (float) (turn * w));
                event.setPitch(event.getPitch() + (float) ((Math.max(-60.0F, Math.min(60.0F, pitch)) - event.getPitch()) * w));
            }
        }
        // the shakes: the strongest one running, dying away
        double amp = 0.0;
        for (Iterator<double[]> it = SHAKES.iterator(); it.hasNext(); ) {
            double[] s = it.next();
            double t = (now - s[1]) / Math.max(1.0, s[2]);
            if (t >= 1.0) {
                it.remove();
                continue;
            }
            amp = Math.max(amp, s[0] * (1.0 - t) * (1.0 - t));
        }
        if (amp > 0.01) {
            double t = now / 50.0;
            event.setRoll(event.getRoll() + (float) (amp * (Math.sin(t * 2.9) + 0.5 * Math.sin(t * 6.7 + 1.1))));
            event.setPitch(Math.max(-90.0F, Math.min(90.0F, event.getPitch() + (float) (amp * 0.6 * (Math.sin(t * 3.7 + 0.4) + 0.4 * Math.sin(t * 8.3))))));
        }
    }

    /** The bars of the bosses near this player (a tentacle's own place; the places of the beaten ones drawn dark by the view). */
    static List<BossBarView.Bar> bars(Minecraft mc) {
        List<BossBarView.Bar> out = new ArrayList<>();
        for (LegendBoss b : mc.f_91073_.m_6443_(LegendBoss.class, mc.f_91074_.m_20191_().m_82400_(BARS_REACH), e -> e.m_6084_())) {
            String depth = b.dread() > 0 ? com.hexhaki.piece.legend.Dread.label(b.dread()).toUpperCase(java.util.Locale.ROOT) + "  " : "";
            if (b instanceof KrakenTentacle t) {
                out.add(new BossBarView.Bar("Tentacle", b.healthShown(), b.healthMost(), t.index()));
            } else if (b instanceof Kraken k && k.risen()) {
                out.add(new BossBarView.Bar(depth + "KRAKEN", b.healthShown(), b.healthMost(), -1));
            } else if (b instanceof Kraken k) {
                out.add(new BossBarView.Bar(depth + "KRAKEN", k.tentaclesDown(), 8, BossBarView.HIDDEN)); // 5.6.7: its tentacles, one at a time
            } else if (b instanceof RedDragon) {
                out.add(new BossBarView.Bar(depth + "PYRRHAX, THE CRIMSON TYRANT", b.healthShown(), b.healthMost(), -1));
            }
        }
        for (com.hexhaki.piece.npc.Warlord w : mc.f_91073_.m_6443_(com.hexhaki.piece.npc.Warlord.class, mc.f_91074_.m_20191_().m_82400_(BARS_REACH),
            e -> e.m_6084_() && e.fighting())) {
            String depth = w.dread() > 0 ? com.hexhaki.piece.legend.Dread.label(w.dread()).toUpperCase(java.util.Locale.ROOT) + "  " : "";
            out.add(new BossBarView.Bar(depth + w.who().label.toUpperCase(java.util.Locale.ROOT) + ", " + w.who().title, w.healthShown(), w.healthMost(), -1));
        }
        for (com.hexhaki.piece.npc.Guardian g : mc.f_91073_.m_6443_(com.hexhaki.piece.npc.Guardian.class, mc.f_91074_.m_20191_().m_82400_(BARS_REACH),
            e -> e.m_6084_() && e.fighting())) {
            out.add(new BossBarView.Bar(com.hexhaki.piece.npc.Guardian.NAME[g.kind()], g.healthShown(), g.healthMost(), -1));
        }
        return out;
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlays {
        private Overlays() {
        }

        @SubscribeEvent
        public static void register(RegisterGuiOverlaysEvent event) {
            event.registerAboveAll("hexpiece_boss_bars", (gui, graphics, partialTick, width, height) -> {
                Minecraft mc = Minecraft.m_91087_();
                if (mc.f_91074_ == null || mc.f_91073_ == null || intro != null
                    || BossWatch.none() && !SiegeHudView.shown() && !VaultClockView.shown(System.currentTimeMillis())) {
                    return; // no search at all with no boss loaded
                }
                GuiCanvas canvas = new GuiCanvas(graphics, mc.f_91062_, null);
                int top = 22;
                List<BossBarView.Bar> bars = BossWatch.none() ? List.of() : bars(mc);
                if (!bars.isEmpty()) {
                    top += BossBarView.draw(canvas, width, top, bars);
                }
                top += VaultClockView.draw(canvas, width, top, System.currentTimeMillis());
                SiegeHudView.draw(canvas, width, top, mc.f_91074_.m_20185_(), mc.f_91074_.m_20189_(), System.currentTimeMillis());
            });
            event.registerAboveAll("hexpiece_boss_intro", (gui, graphics, partialTick, width, height) -> {
                Minecraft mc = Minecraft.m_91087_();
                double age = introAge(System.currentTimeMillis());
                if (age < 0.0 || intro == null) {
                    return;
                }
                BossIntroView.draw(new GuiCanvas(graphics, mc.f_91062_, null), width, height, intro.name(), intro.title(), age,
                    intro.ticks() / 20.0);
            });
        }
    }
}
