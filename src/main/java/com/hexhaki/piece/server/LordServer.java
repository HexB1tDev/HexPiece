package com.hexhaki.piece.server;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.lord.LordRules;
import com.hexhaki.piece.npc.LordOfTheCoast;
import java.lang.ref.WeakReference;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.2.4 (the owner: "Add this new mob into our oceans, only 1 spawns at a time"): the Lord of the Coast's one place in the world. The one
 * there is ({@link #current}) is kept; another that would join while it is there (an old one in a chunk loaded again) is turned away;
 * when it is gone (killed, spooked off, left alone) a new one may come: now and then near a player at sea, in deep water ({@link
 * #DEEP} or more under the surface), {@link #NEAR} to {@link #FAR} blocks off. Also the Haki's hold on it: a strong Conqueror's Haki
 * spooks it ({@link #awed}), nothing stuns it (server/HakiFalls, ConquerorRelease, ConquerorStare ask {@link #immune}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LordServer {
    /** How often a player at sea is a chance for one (ticks), and the chance. */
    static final int EVERY = 1200;
    static final float CHANCE = 0.3F;
    static final double NEAR = 96.0;
    static final double FAR = 160.0;
    /** The water it comes up in: this deep at least (blocks of water under the surface; 4.2.5: 20 for the far bigger Lords, 4.2.4 12). */
    static final int DEEP = 20;
    /** /hexpiece spawn lordofthecoast takes shallower water (blocks): an ordinary ocean will do for a test. */
    static final int DEEP_SUMMONED = 14;
    private static WeakReference<LordOfTheCoast> current = new WeakReference<>(null);

    private LordServer() {
    }

    /** The Lord there is now (alive, in a loaded world), or null. */
    public static LordOfTheCoast current() {
        LordOfTheCoast lord = current.get();
        return lord != null && lord.m_6084_() && !lord.m_213877_() ? lord : null;
    }

    /** 4.2.8: a Lord of the Coast about {@code body} (one the sea's people there can see): its talk is afraid. */
    public static boolean about(LivingEntity body) {
        LordOfTheCoast lord = current();
        return lord != null && lord.m_9236_() == body.m_9236_() && lord.about(body.m_20182_());
    }

    /** It is gone (spooked off, left alone): another may come. */
    public static void gone(LordOfTheCoast lord) {
        if (current.get() == lord) {
            current = new WeakReference<>(null);
        }
    }

    /** Never stunned: true for the Lord of the Coast (server/HakiFalls and the Conqueror's Haki leave it standing). */
    public static boolean immune(Entity body) {
        return body instanceof LordOfTheCoast;
    }

    /** A Conqueror's Haki from {@code source} reached it: a strong one spooks it (LordRules.spooks); a weak one does nothing at all. */
    public static void awed(ServerPlayer source, LivingEntity body) {
        if (body instanceof LordOfTheCoast lord && source != null) {
            int mastery;
            try {
                mastery = com.hexhaki.data.HakiData.mastery(source, com.hexhaki.data.HakiType.CONQUEROR);
            } catch (RuntimeException failure) {
                mastery = 0;
            }
            if (LordRules.spooks(mastery)) {
                lord.spook(source.m_20182_());
            }
        }
    }

    @SubscribeEvent
    public static void lordJoins(EntityJoinLevelEvent event) {
        if (!(event.getEntity() instanceof LordOfTheCoast lord) || event.getLevel().f_46443_) {
            return;
        }
        LordOfTheCoast there = current();
        if (there != null && there != lord) {
            event.setCanceled(true); // one at a time: an old one loaded again is not let back in
            return;
        }
        current = new WeakReference<>(lord);
    }

    @SubscribeEvent
    public static void lordDies(LivingDeathEvent event) {
        if (event.getEntity() instanceof LordOfTheCoast lord) {
            PieceSounds.play(lord, "piece.lord.death", 4.0F, 1.0F);
            gone(lord);
        }
    }

    @SubscribeEvent
    public static void lordSpawns(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || !(player.m_9236_() instanceof ServerLevel level)
            || level.m_46472_() != Level.f_46428_ || player.m_5833_()) {
            return;
        }
        long now = level.m_46467_();
        if ((now + player.m_19879_() * 97L) % EVERY != 0 || current() != null) {
            return;
        }
        RandomSource random = level.m_213780_();
        if (random.m_188501_() > CHANCE) {
            return;
        }
        double angle = random.m_188500_() * Math.PI * 2;
        double distance = NEAR + random.m_188500_() * (FAR - NEAR);
        place(level, player.m_20185_() + Math.cos(angle) * distance, player.m_20189_() + Math.sin(angle) * distance, (int) random.m_188505_(), DEEP);
    }

    /** A Lord in the deep water at (x, z) ({@code deep} blocks of it at least; null if not so deep, or one is about already). */
    public static LordOfTheCoast place(ServerLevel level, double x, double z, int seed, int deep) {
        if (current() != null) {
            return null;
        }
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        int surface = level.m_6924_(Heightmap.Types.WORLD_SURFACE, bx, bz);
        int floor = level.m_6924_(Heightmap.Types.OCEAN_FLOOR, bx, bz);
        if (surface - floor < deep || level.m_6425_(BlockPos.m_274561_(bx + 0.5, surface - 1, bz + 0.5)).m_76178_()) {
            return null;
        }
        LordOfTheCoast lord = PieceEntities.LORD.get().m_20615_(level);
        if (lord == null) {
            return null;
        }
        // 4.2.5: deep, as it roams (LordRules.under its size)
        double y = Math.max(floor + 1.0, surface - LordRules.under(LordRules.size(seed)) - LordRules.HEIGHT * 0.5);
        lord.m_7678_(bx + 0.5, y, bz + 0.5, (float) (level.m_213780_().m_188500_() * 360.0), 0.0F);
        lord.setup(seed);
        level.m_7967_(lord);
        return current() == lord ? lord : null;
    }

    /** {@code /hexpiece spawn lordofthecoast}: one in the water before the player, if there is none about (it takes the place). */
    public static LordOfTheCoast summon(ServerPlayer player) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return null;
        }
        LordOfTheCoast there = current();
        if (there != null) {
            gone(there);
            there.m_146870_();
        }
        double yaw = Math.toRadians(player.m_146908_());
        for (double d = 30.0; d <= 90.0; d += 5.0) {
            Vec3 at = player.m_20182_().m_82520_(-Math.sin(yaw) * d, 0.0, Math.cos(yaw) * d);
            LordOfTheCoast made = place(level, at.f_82479_, at.f_82481_, (int) level.m_213780_().m_188505_(), DEEP_SUMMONED);
            if (made != null) {
                return made;
            }
        }
        return null;
    }
}
