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
package com.hexhaki.piece.client.fist;

import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.client.gura.GuraFx;
import com.hexhaki.piece.client.haki.GustFx;
import com.hexhaki.piece.client.haki.HakiBolts;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fist.KingArt;
import com.hexhaki.piece.fist.KingRules;
import com.hexhaki.piece.fist.KingRules.Coat;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.Kingbreaker;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Kingbreaker on the clients (server/Kingbreaker sends it), as fist/KingArt makes it: the force gathering on a held fist, the punch going on
 * through the air, and the burst of air past everybody it takes. In the colours of what is on the fist, Ryou's in its user's will's.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class KingFx {
    private static final double FAR = 96.0;
    private static final int BLACK = 0x0A0306;

    private record Hold(long since, Coat coat, int seed) {
    }

    private record Punch(Vec3 at, Vec3 way, double range, double half, double strength, int rgb, int core, int seed, long born) {
    }

    private record Struck(Vec3 at, Vec3 way, double tall, double after, int rgb, int core, int seed, long born) {
    }

    private static final Map<Integer, Hold> HOLDS = ClientMemory.of(new HashMap<>());
    private static final List<Punch> PUNCHES = ClientMemory.of(new ArrayList<>());
    private static final List<Struck> STRUCK = ClientMemory.of(new ArrayList<>());
    private static final GustFx.Writer SINK = new GustFx.Writer();
    private static long clock;

    private KingFx() {
    }

    /** Whether Kingbreaker is its user's to throw (M on the Abilities' second page): its quest chain done, as the server last said. */
    public static boolean open() {
        return com.hexhaki.piece.ui.QuestsView.earned(com.hexhaki.piece.quest.QuestBook.KINGBREAKER);
    }

    public static void accept(S2CUoFx m) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        if (m.kind() == Kingbreaker.HOLD) {
            if (m.by() > 0.0F) {
                HOLDS.put(m.user(), new Hold(clock, Coat.byCode(Math.round(m.bx())), m.id()));
            } else {
                HOLDS.remove(m.user());
            }
            return;
        }
        Coat coat = Coat.byCode(Math.round(m.bz()));
        int will = HakiBolts.colorOf(level.m_6815_(m.user()));
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 way = new Vec3(m.ax(), m.ay(), m.az());
        if (way.m_82556_() < 1.0E-6) {
            return;
        }
        if (m.kind() == Kingbreaker.PUNCH) {
            HOLDS.remove(m.user());
            PUNCHES.add(new Punch(at, way.m_82541_(), m.bx(), m.by(), m.size(), KingArt.rgb(coat, will), core(coat, will), m.id(), clock));
        } else if (m.kind() == Kingbreaker.STRUCK) {
            STRUCK.add(new Struck(at, way.m_82541_(), m.size(), m.bx(), KingArt.rgb(coat, will), core(coat, will), m.id(), clock));
        }
    }

    /** The dark of a coat's colours: a will's own for Ryou. */
    static int core(Coat coat, int will) {
        int core = KingArt.core(coat, HakiColour.bodyFor(will));
        return core == 0 ? BLACK : core;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        HOLDS.values().removeIf(h -> clock - h.since() > KingRules.MOST + 20);
        PUNCHES.removeIf(p -> clock - p.born() > KingRules.LIFE);
        STRUCK.removeIf(s -> clock - s.born() > s.after() + 12);
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || HOLDS.isEmpty() && PUNCHES.isEmpty() && STRUCK.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            for (Map.Entry<Integer, Hold> e : HOLDS.entrySet()) {
                if (level.m_6815_(e.getKey()) instanceof Player user && user.m_20182_().m_82557_(cam) < FAR * FAR) {
                    Hold h = e.getValue();
                    double held = clock - h.since() + partial;
                    int will = HakiBolts.colorOf(user);
                    Vec3 fist = GuraFx.fist(user, partial);
                    KingArt.hold(SINK, fist.f_82479_ - cam.f_82479_, fist.f_82480_ - cam.f_82480_, fist.f_82481_ - cam.f_82481_, KingRules.charge(held), held,
                        h.coat(), KingArt.rgb(h.coat(), will), core(h.coat(), will), h.seed());
                }
            }
            for (Punch p : PUNCHES) {
                if (p.at().m_82557_(cam) < FAR * FAR) {
                    KingArt.punch(SINK, p.at().f_82479_ - cam.f_82479_, p.at().f_82480_ - cam.f_82480_, p.at().f_82481_ - cam.f_82481_, p.way().f_82479_,
                        p.way().f_82480_, p.way().f_82481_, p.range(), p.half(), clock - p.born() + partial, p.strength(), p.rgb(), p.core(), p.seed());
                }
            }
            for (Struck s : STRUCK) {
                double age = clock - s.born() + partial - s.after();
                if (age >= 0.0 && s.at().m_82557_(cam) < FAR * FAR) {
                    KingArt.struck(SINK, s.at().f_82479_ - cam.f_82479_, s.at().f_82480_ - cam.f_82480_, s.at().f_82481_ - cam.f_82481_, s.way().f_82479_,
                        s.way().f_82480_, s.way().f_82481_, s.tall(), age, s.rgb(), s.core(), s.seed());
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "KingFx.stage");
            clear(); // a look never stops the game
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    private static void clear() {
        HOLDS.clear();
        PUNCHES.clear();
        STRUCK.clear();
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        clear();
    }
}
