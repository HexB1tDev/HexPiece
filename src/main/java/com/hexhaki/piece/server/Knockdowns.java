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

import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CWater;
import com.hexhaki.piece.style.Tumble;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.3.9: bodies knocked off their feet (the owner's rag doll, HexGhoul 6.2.0's {@code PaleKnockdown}): every client draws them tumbling
 * ({@link Tumble}, {@code client/fx/Tumbles}, told by {@link S2CWater#KNOCKED}); here, from the tick one touches the ground it is held
 * down, slowed to nothing, for {@link Tumble#DOWN_TICKS} and while it gets up ({@link Tumble#GETUP_TICKS}), and throws nothing all the
 * while ({@code Clashes.staggered}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Knockdowns {
    /** A launched body: its world, when it was launched and when it came down (MIN_VALUE: still in the air). */
    private static final class Down {
        final ServerLevel level;
        final long at;
        final Vec3 launch;
        long landed = Long.MIN_VALUE;
        /** Every client told (a knock-down that waits out a blow's hit-stop is told when it begins). */
        boolean told;

        Down(ServerLevel level, long at, Vec3 launch) {
            this.level = level;
            this.at = at;
            this.launch = launch;
        }
    }

    private static final Map<Integer, Down> DOWN = WorldMemory.of(new HashMap<>());

    private Knockdowns() {
    }

    /** {@code body} knocked off its feet now, sent along {@code launch} (the throw itself is the caller's): every client near sees it. */
    public static void knocked(LivingEntity body, Vec3 launch) {
        knocked(body, launch, 0);
    }

    /**
     * 6.0.6: {@code body} knocked off its feet {@code delay} ticks from now (a fighting style's finisher: once the blow's hit-stop has
     * held it and it is thrown). It is staggered from now; the clients are told when it goes.
     */
    public static void knocked(LivingEntity body, Vec3 launch, int delay) {
        knocked(body, launch, delay, false);
    }

    /** The same; {@code counted}: the hold this throw ends has climbed the ladder of hard controls already, and the fall is a part of it. */
    static void knocked(LivingEntity body, Vec3 launch, int delay, boolean counted) {
        if (!(body.m_9236_() instanceof ServerLevel level) || com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // a boss is never knocked off its feet
        }
        if (!counted && !DOWN.containsKey(body.m_19879_())
            && !CrowdControl.allow(body, null, 20 + Tumble.DOWN_TICKS + Tumble.GETUP_TICKS)) {
            return; // a player rag-dolled again and again by players: past the ladder's middle (or immune) it is only thrown
        }
        long now = level.m_46467_();
        Down down = new Down(level, now + Math.max(0, delay), launch);
        DOWN.put(body.m_19879_(), down);
        Clashes.stagger(body, now, (int) Tumble.AIRBORNE_MAX + Math.max(0, delay));
        if (delay <= 0) {
            tell(body, down);
        }
    }

    static void tell(LivingEntity body, Down down) {
        down.told = true;
        Vec3 launch = down.launch;
        PieceNetwork.around(body, new S2CWater(S2CWater.KNOCKED, 0, body.m_19879_(), 0, body.m_19879_(), body.m_20185_(), body.m_20186_(),
            body.m_20189_(), (float) launch.f_82479_, (float) launch.f_82480_, (float) launch.f_82481_));
    }

    /** {@code body} is no longer knocked down: something else has it from here. */
    static void lift(LivingEntity body) {
        DOWN.remove(body.m_19879_());
    }

    /** True while {@code body} is knocked down (in the air off its feet, lying there or getting up). */
    public static boolean down(LivingEntity body) {
        return DOWN.containsKey(body.m_19879_());
    }

    @SubscribeEvent
    public static void knockdownTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || DOWN.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        for (Iterator<Map.Entry<Integer, Down>> it = DOWN.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Integer, Down> entry = it.next();
            Down down = entry.getValue();
            if (down.level != level) {
                continue;
            }
            Entity entity = level.m_6815_(entry.getKey());
            if (!(entity instanceof LivingEntity body) || !body.m_6084_() || now < down.at - 40) {
                it.remove();
                continue;
            }
            if (now < down.at) {
                continue; // still held by the blow's hit-stop
            }
            if (!down.told) {
                tell(body, down);
            }
            long since = now - down.at;
            if (down.landed == Long.MIN_VALUE) {
                if ((since >= 3 && body.m_20096_()) || since >= Tumble.AIRBORNE_MAX) {
                    down.landed = now;
                } else {
                    continue;
                }
            }
            long left = down.landed + Tumble.DOWN_TICKS + Tumble.GETUP_TICKS - now;
            if (left <= 0) {
                it.remove();
                continue;
            }
            // down: it skids to a stop and stays there until it is up, throwing nothing
            body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 3, 6, false, false, false));
            Clashes.stagger(body, now, (int) left);
        }
    }
}
