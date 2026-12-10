package com.hexhaki.piece.server;

import com.hexhaki.data.HakiType;
import com.hexhaki.gameplay.HakiProgression;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaFighter;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AdvancementEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.TradeWithVillagerEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.4.9: Conqueror's mastery by the deeds of each will (the owner's words below), given through the original's own
 * {@code HakiProgression.award} (it counts only once the Conqueror's Haki has awakened, keeps a cooldown per reason and announces each rank
 * reached; the original gives 1 a coated hit and 3 to 8 for its big moves, and those still count). The game has no quests and an
 * alignment that moves only by command, so the deeds are what the game sees:
 * <ul>
 *   <li>GOOD ("doing good deeds, protecting his friends, helping people"): felling a mob that was attacking someone else (a player, a
 *       villager, a townsperson, a child, the crew, an animal), trading with villagers.</li>
 *   <li>STRENGTH ("killing hostiles, killing strong foes, quests from npcs, killing players"): killing hostile monsters and fighters, more
 *       for strong foes (the stronger the more), killing players.</li>
 *   <li>KING ("finding meaning in the world, exploring, building, helping people, fighting other players (without killing)"): new
 *       biomes and new lands (each 512 blocks), advancements, building, trading with villagers, hurting players without killing them.</li>
 *   <li>ITSUMADE ("killing, subjugating people and towns, killing pirates and destroying ships"): any kill, more for townspeople and
 *       Marines struck down, more for pirates, breaking ships' blocks and hitting ships with cannonballs.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WillDeeds {
    /** A strong foe's least maximum health (an iron golem's 100, a ravager's 100, a warden's 500, the Lord's...). */
    static final float STRONG = 60.0F;
    /** How many 512-block lands a King's travels remember. */
    static final int LANDS = 2000;
    static final String BIOMES = "WillBiomes";
    static final String LAND = "WillLands";
    static final String LAND_COUNT = "WillLandCount";

    private WillDeeds() {
    }

    static void award(ServerPlayer player, int amount, String reason, int cooldown) {
        try {
            HakiProgression.award(player, HakiType.CONQUEROR, amount, reason, cooldown);
        } catch (RuntimeException failure) {
            // the mastery is the original's: never stop a kill or a trade for it
        }
    }

    /** What a kill of {@code dead} by {@code killer} is worth to their will: {points, cooldown}, or null. Pure enough to test by hand. */
    static int[] kill(ConquerorWill will, ServerPlayer killer, LivingEntity dead) {
        switch (will) {
            case GOOD -> {
                // "protecting his friends": what it was attacking was someone else, and no monster
                if (dead instanceof Mob mob) {
                    LivingEntity target = mob.m_5448_();
                    if (target != null && target != killer && target.m_6084_() && (target instanceof Player || !(target instanceof Enemy))) {
                        return new int[] {4, 10};
                    }
                }
                return null;
            }
            case STRENGTH -> {
                if (dead instanceof Player) {
                    return new int[] {8, 100};
                }
                if (dead.m_21233_() >= STRONG) {
                    return new int[] {Math.min(20, 6 + (int) (dead.m_21233_() / 50.0F)), 0};
                }
                if (dead instanceof Enemy || dead instanceof SeaFighter) {
                    return new int[] {2, 10};
                }
                return null;
            }
            case ITSUMADE -> {
                if (dead instanceof ServerPlayer victim) {
                    return new int[] {ProfileServer.of(victim).faction() == Faction.PIRATE ? 6 : 5, 0};
                }
                if (dead instanceof SeaFighter fighter) {
                    return new int[] {fighter.faction() == Faction.PIRATE ? 4 : 3, 0}; // a pirate; a Marine subjugated
                }
                if (dead instanceof Civilian) {
                    return new int[] {3, 0}; // a town subjugated
                }
                return dead instanceof Mob ? new int[] {1, 10} : null;
            }
            default -> {
                return null;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        Entity source = event.getSource().m_7639_();
        if (!(source instanceof ServerPlayer killer) || killer == dead) {
            return;
        }
        ConquerorWill will = WillServer.will(killer);
        int[] worth = kill(will, killer, dead);
        if (worth != null) {
            award(killer, worth[0], "will_" + will.name().toLowerCase(java.util.Locale.ROOT) + "_kill", worth[1]);
        }
    }

    /** A King's fights with players: a blow that does not kill (a kill gives nothing). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer victim) || !(event.getSource().m_7639_() instanceof ServerPlayer attacker)
            || attacker == victim || WillServer.will(attacker) != ConquerorWill.KING) {
            return;
        }
        if (event.getAmount() < victim.m_21223_()) {
            award(attacker, 1, "will_king_spar", 30);
        }
    }

    /** "helping people": a trade with a villager (a Protector's and a King's). */
    @SubscribeEvent
    public static void traded(TradeWithVillagerEvent event) {
        if (((PlayerEvent) event).getEntity() instanceof ServerPlayer player) {
            Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, "villager", 1); // the owner's Progression list: a trade
            ConquerorWill will = WillServer.will(player);
            if (will == ConquerorWill.GOOD || will == ConquerorWill.KING) {
                award(player, 2, "will_trade", 40);
            }
        }
    }

    /** "finding meaning in the world": an advancement earned (a shown one: not a recipe's). */
    @SubscribeEvent
    public static void earned(AdvancementEvent.AdvancementEarnEvent event) {
        if (((PlayerEvent) event).getEntity() instanceof ServerPlayer player && WillServer.will(player) == ConquerorWill.KING
            && ((AdvancementEvent) event).getAdvancement().m_138320_() != null) {
            award(player, 4, "will_king_meaning", 0);
        }
    }

    /** "building": a block placed. */
    @SubscribeEvent
    public static void placed(BlockEvent.EntityPlaceEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && WillServer.will(player) == ConquerorWill.KING) {
            award(player, 1, "will_king_build", 40);
        }
    }

    /** "exploring": every 40 ticks (server/RyouServer.playerTick), a King's first steps in a biome and in a 512-block land. */
    static void explore(ServerPlayer player) {
        if (WillServer.will(player) != ConquerorWill.KING || !WillServer.awakened(player)) {
            return;
        }
        CompoundTag root = ProfileServer.root(player);
        net.minecraft.world.level.Level level = player.m_9236_();
        net.minecraft.core.BlockPos at = net.minecraft.core.BlockPos.m_274561_(player.m_20185_(), player.m_20186_(), player.m_20189_());
        java.util.Optional<?> key = ((net.minecraft.world.level.LevelReader) level).m_204166_(at).m_203543_();
        if (key.isPresent()) {
            String biome = String.valueOf(key.get());
            if (!root.m_128441_(BIOMES)) {
                root.m_128365_(BIOMES, new CompoundTag());
            }
            CompoundTag biomes = root.m_128469_(BIOMES);
            if (!biomes.m_128471_(biome)) {
                biomes.m_128379_(biome, true);
                award(player, 5, "will_king_biome", 0);
            }
        }
        int count = root.m_128451_(LAND_COUNT);
        if (count >= LANDS) {
            return;
        }
        String land = String.valueOf(level.m_46472_()).hashCode() + ":" + (((int) Math.floor(player.m_20185_())) >> 9) + ":"
            + (((int) Math.floor(player.m_20189_())) >> 9);
        if (!root.m_128441_(LAND)) {
            root.m_128365_(LAND, new CompoundTag());
        }
        CompoundTag lands = root.m_128469_(LAND);
        if (!lands.m_128471_(land)) {
            lands.m_128379_(land, true);
            root.m_128405_(LAND_COUNT, count + 1);
            award(player, 3, "will_king_land", 0);
        }
    }

    /** "destroying ships" (the Itsumade's): a ship's block broken by hand (1) or by a cannonball of theirs (2). */
    public static void shipBroken(Entity by, int amount) {
        if (by instanceof ServerPlayer player && WillServer.will(player) == ConquerorWill.ITSUMADE) {
            award(player, amount, "will_itsumade_ship", 10);
        }
    }
}
