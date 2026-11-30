package com.hexhaki.piece.npc;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * 4.6.4 (the owner: "I want this new character called Shanks into the game ... twice as big as a player ... skinny ... give him
 * Griffon ... he is not spawnable by any means unless it's a command with his ID, which is just hex piece shanks"; "Shanks does not
 * have his left arm"): a swordsman of the sea's fighters (their sword and style AI, their Gryphon: npc/SeaFighter), an Emperor of the
 * Sea, twice a player's height and slim (his type's box; client/npc/SeaFighterRenderer draws him so, his own skin, no left arm). Calm:
 * he fights only whoever strikes him (never anyone on sight), and anyone fighting him meets his full strength. Spawned only by
 * /hexpiece shanks. His Conqueror's Haki answering a player's charge and the clash with him come next (handoff section 7j).
 */
public class Shanks extends SeaFighter {
    /** An Emperor of the Sea (PieceRules' rank 6: a special NPC's). */
    public static final int RANK = 6;

    public Shanks(EntityType<? extends SeaFighter> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder shanksAttributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, 600.0)
            .m_22268_(Attributes.f_22279_, 0.32)
            .m_22268_(Attributes.f_22277_, 40.0)
            .m_22268_(Attributes.f_22278_, 0.8);
    }

    /** An Emperor dreads no one (the sea's pirates run from an Admiral; he does not). */
    @Override
    boolean dreads(LivingEntity other) {
        return false;
    }

    /** Calm: no one is his foe on sight; whoever strikes him is (SeaFighter.findFoe's revenge), and stays so while the fight lasts. */
    @Override
    boolean foe(LivingEntity other) {
        return other != null && other == this.foe && other.m_6084_();
    }
}
