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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.beast.BeastKind;
import com.hexhaki.piece.beast.BeastRules;
import com.hexhaki.piece.npc.SeaBeast;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.4.6: the giant sea beasts' place in the world (the Lord of the Coast's rules since 4.2.4, the owner: "only 1 spawns at a time"):
 * each kind at most {@link BeastKind#most} in the world at once (the Lord one), another joining past that (an old one in a chunk loaded
 * again) turned away; now and then near a player under sail one comes up, in deep water, {@link #NEAR} to {@link #FAR} blocks off, never
 * while another is already about that player. Also the Haki's hold on them: a strong Conqueror's Haki spooks one ({@link #awed}),
 * nothing stuns one (server/HakiFalls, ConquerorRelease, ConquerorGust ask {@link #immune}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SeaBeastServer {
    /**
     * How often a player sailing is a chance for one (ticks), and the chance. 6.0.7: only a player sailing (server/Activity.sailing:
     * aboard a ship under way and at the game), and half as often as before: about one in ten minutes under sail
     * in the East Blue, more often in the seas beyond (world/Seas.beasts).
     */
    static final int EVERY = 2400;
    static final float CHANCE = 0.2F;
    static final double NEAR = 96.0;
    static final double FAR = 160.0;
    /** No other beast within this far of the player: one at a time about each player. */
    static final double APART = 220.0;
    private static final List<SeaBeast> ABOUT = WorldMemory.of(new ArrayList<>());

    private SeaBeastServer() {
    }

    /** The beasts in the world now (alive, loaded). */
    public static List<SeaBeast> about() {
        ABOUT.removeIf(b -> !b.m_6084_() || b.m_213877_());
        return ABOUT;
    }

    static int count(BeastKind kind) {
        int n = 0;
        for (SeaBeast b : about()) {
            if (b.kind == kind) {
                n++;
            }
        }
        return n;
    }

    /** The entity type of a kind. */
    public static EntityType<SeaBeast> type(BeastKind kind) {
        return switch (kind) {
            case LORD -> PieceEntities.LORD.get();
            case SEA_COW -> PieceEntities.SEA_COW.get();
            case SEA_LION -> PieceEntities.SEA_LION.get();
            case SEA_ZEBRA -> PieceEntities.SEA_ZEBRA.get();
        };
    }

    /** 4.2.8: a sea beast about {@code body} (one the sea's people there can see): its talk is afraid. */
    public static boolean about(LivingEntity body) {
        for (SeaBeast b : about()) {
            if (b.m_9236_() == body.m_9236_() && b.about(body.m_20182_())) {
                return true;
            }
        }
        return false;
    }

    /** It is gone (spooked off, left alone): another may come. */
    public static void gone(SeaBeast beast) {
        ABOUT.remove(beast);
    }

    /** Never stunned: true for a sea beast (server/HakiFalls and the Conqueror's Haki leave it as it is). */
    public static boolean immune(Entity body) {
        return body instanceof SeaBeast;
    }

    /** A Conqueror's Haki from {@code source} reached it: a strong one spooks it (BeastKind.spooks); a weak one does nothing at all. */
    public static void awed(ServerPlayer source, LivingEntity body) {
        if (body instanceof SeaBeast beast && source != null) {
            int mastery;
            try {
                mastery = com.hexhaki.data.HakiData.mastery(source, com.hexhaki.data.HakiType.CONQUEROR);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "SeaBeastServer.awed");
                mastery = 0;
            }
            if (beast.kind.spooks(mastery)) {
                beast.spook(source.m_20182_());
            }
        }
    }

    @SubscribeEvent
    public static void beastJoins(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof SeaBeast beast) || event.getLevel().f_46443_) {
            return;
        }
        if (ABOUT.contains(beast)) {
            return;
        }
        if (count(beast.kind) >= beast.kind.most) {
            event.setCanceled(true); // as many as there may be: an old one loaded again is not let back in
            return;
        }
        beast.born();
        ABOUT.add(beast);
    }

    @SubscribeEvent
    public static void beastDies(LivingDeathEvent event) {
        if (event.getEntity() instanceof SeaBeast beast) {
            com.hexhaki.piece.PieceSounds.play(beast, BeastRules.sound(beast.kind, "death"), 4.0F, 1.0F);
            gone(beast);
        }
    }

    @SubscribeEvent
    public static void beastSpawns(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_() * 97L) % EVERY != 0) {
            return;
        }
        RandomSource random = level.m_213780_();
        if (random.m_188501_() > CHANCE * com.hexhaki.piece.world.Seas.beasts(SeasServer.far(level, player.m_20185_(), player.m_20189_()))
            || !Activity.sailing(player)) {
            return;
        }
        for (SeaBeast b : about()) {
            if (b.m_9236_() == level && b.m_20280_(player) < APART * APART) {
                return; // one about each player at a time
            }
        }
        BeastKind kind = pick(random.m_188500_());
        if (kind == null) {
            return;
        }
        double angle = random.m_188500_() * Math.PI * 2;
        double distance = NEAR + random.m_188500_() * (FAR - NEAR);
        place(level, kind, player.m_20185_() + Math.cos(angle) * distance, player.m_20189_() + Math.sin(angle) * distance, kind.deep);
    }

    /** Which kind comes ({@code roll} 0..1, by their weights), of those not already as many as may be; null if none may. */
    static BeastKind pick(double roll) {
        int total = 0;
        for (BeastKind kind : BeastKind.values()) {
            if (count(kind) < kind.most) {
                total += kind.weight;
            }
        }
        if (total <= 0) {
            return null;
        }
        double at = roll * total;
        for (BeastKind kind : BeastKind.values()) {
            if (count(kind) >= kind.most) {
                continue;
            }
            at -= kind.weight;
            if (at < 0) {
                return kind;
            }
        }
        return null;
    }

    /** A beast in the deep water at (x, z) ({@code deep} blocks of it at least; null if not so deep, or as many as may be are about). */
    public static SeaBeast place(ServerLevel level, BeastKind kind, double x, double z, int deep) {
        if (count(kind) >= kind.most) {
            return null;
        }
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int surface = Loaded.height(level, Heightmap.Types.WORLD_SURFACE, bx, bz);
        int floor = Loaded.height(level, Heightmap.Types.OCEAN_FLOOR, bx, bz);
        if (surface - floor < deep || level.m_6425_(BlockPos.m_274561_(bx + 0.5, surface - 1, bz + 0.5)).m_76178_()) {
            return null;
        }
        SeaBeast beast = type(kind).m_20615_(level);
        if (beast == null) {
            return null;
        }
        // deep, as it roams (its back under)
        double y = Math.max(floor + 1.0, surface - kind.under());
        beast.m_7678_(bx + 0.5, y, bz + 0.5, (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
        level.m_7967_(beast);
        return about().contains(beast) ? beast : null;
    }

    /** The server stopping: none kept (a world loaded again counts its own). */
    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        ABOUT.clear();
    }
}
