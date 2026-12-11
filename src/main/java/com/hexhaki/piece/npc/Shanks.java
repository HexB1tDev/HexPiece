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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.sword.Katana;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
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
 * Sea (client/npc/SeaFighterRenderer draws him: 4.6.5 a man of 2.0 blocks, the owner's choice, the wide arms, his own skin, no left arm). Calm:
 * he fights only whoever strikes him (never anyone on sight), and anyone fighting him meets his full strength. Spawned only by
 * /hp shanks. 4.6.5: his Conqueror's Haki answers a player's charge and lets go with theirs: the clash (server/ShanksHaki).
 */
public class Shanks extends SeaFighter {
    /** An Emperor of the Sea (PieceRules' rank 6: a special NPC's). */
    public static final int RANK = 6;
    /**
     * 4.6.5: his look in the sea's fighters' table: a man's of the captains' tier (SeaRules.LOOKS[6] = {2, 0}: a captain's sword mastery).
     * 4.6.4 gave 15 = LOOKS[3], a woman of the grunts' tier: the owner saw a pirate woman's bust on him ("shanks is a man btw!").
     */
    public static final int LOOK = 6;
    public static final double HEALTH = 600.0;
    public static final double SPEED = 0.32;

    /** 4.6.5: the Conqueror clip he plays (ShanksRules.CLIPS code, 0: none) and the game tick it began (client/npc/SeaFighterRenderer). */
    static final EntityDataAccessor<Integer> CLIP = SynchedEntityData.m_135353_(Shanks.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> CLIP_START = SynchedEntityData.m_135353_(Shanks.class, EntityDataSerializers.f_135028_);
    /** 4.6.9: the line in his speech bubble (ShanksRules code, 0: none) and the game tick it began. */
    static final EntityDataAccessor<Integer> BUBBLE = SynchedEntityData.m_135353_(Shanks.class, EntityDataSerializers.f_135028_);
    static final EntityDataAccessor<Integer> BUBBLE_START = SynchedEntityData.m_135353_(Shanks.class, EntityDataSerializers.f_135028_);

    public Shanks(EntityType<? extends SeaFighter> type, Level level) {
        super(type, level);
    }

    @Override
    protected void m_8097_() {
        super.m_8097_();
        this.f_19804_.m_135372_(CLIP, 0);
        this.f_19804_.m_135372_(CLIP_START, 0);
        this.f_19804_.m_135372_(BUBBLE, 0);
        this.f_19804_.m_135372_(BUBBLE_START, 0);
    }

    /** 4.6.9: says line {@code code} (ShanksRules.say) in his speech bubble, from now. */
    public void say(int code) {
        this.f_19804_.m_135381_(BUBBLE, code);
        this.f_19804_.m_135381_(BUBBLE_START, (int) (this.m_9236_().m_46467_() & 0x3FFFFFFF));
    }

    public int bubble() {
        return this.f_19804_.m_135370_(BUBBLE);
    }

    public int bubbleStart() {
        return this.f_19804_.m_135370_(BUBBLE_START);
    }

    /** 4.6.9: when he last said a struck line (game tick). */
    private long struckSaid = Long.MIN_VALUE / 2;

    /** 4.6.5: plays his Conqueror clip {@code code} (ShanksRules) from now; 0 stops it. */
    public void clip(int code) {
        if (code != this.conquerorClip() || code == 0) {
            this.f_19804_.m_135381_(CLIP, code);
            this.f_19804_.m_135381_(CLIP_START, (int) (this.m_9236_().m_46467_() & 0x3FFFFFFF));
        }
    }

    public int conquerorClip() {
        return this.f_19804_.m_135370_(CLIP);
    }

    public int clipStart() {
        return this.f_19804_.m_135370_(CLIP_START);
    }

    /** 4.6.5: his Conqueror's Haki (server/ShanksHaki): charging in answer to a player's, or in a clash, his brain rests. */
    @Override
    boolean paused(ServerLevel level, long now) {
        return com.hexhaki.piece.server.ShanksHaki.tick(this, level, now);
    }

    public static AttributeSupplier.Builder shanksAttributes() {
        return Mob.m_21552_()
            .m_22268_(Attributes.f_22276_, HEALTH)
            .m_22268_(Attributes.f_22279_, SPEED)
            .m_22268_(Attributes.f_22277_, 40.0)
            .m_22268_(Attributes.f_22278_, 0.8);
    }

    /** 4.6.9: his tag before his name: the pirate skull and his rank, Emperor Of The Sea (PieceRules' casing, the owner's). */
    public static String tag() {
        return com.hexhaki.piece.PieceRules.PIRATE_TAG + " " + com.hexhaki.piece.PieceRules.rankName(com.hexhaki.piece.Faction.PIRATE, RANK) + " ";
    }

    /** 4.6.5: a man, whatever look a save holds. */
    @Override
    public boolean female() {
        return false;
    }

    @Override
    public int seaRank() {
        return RANK;
    }

    @Override
    public String title() {
        return "Shanks";
    }

    /**
     * 4.6.5: always himself: his look, the Swordsman's style and Gryphon, whatever is asked (a save, a command); and his own health and
     * speed after SeaFighter's setup (which gives a fighter its rolled rank's: 4.6.4's Shanks had a grunt's 26 health).
     */
    @Override
    public void setup(int look, FightingStyle style, Katana katana, int seaRank) {
        super.setup(LOOK, FightingStyle.SWORDSMAN, Katana.GRYPHON, RANK);
        this.m_21051_(Attributes.f_22276_).m_22100_(HEALTH);
        this.m_21051_(Attributes.f_22279_).m_22100_(SPEED);
        this.m_21153_(this.m_21233_());
        // 4.6.9 (the owner: "Shanks should have the title of Emperor of the Sea, like in red, just like the pirates have the rank"): his
        // tag as a pirate player's title before the name (server/NameTitles): the skull and his rank in red, then "Shanks"
        this.m_6593_(net.minecraft.network.chat.Component.m_237113_(tag()).m_130940_(net.minecraft.ChatFormatting.RED)
            .m_7220_(net.minecraft.network.chat.Component.m_237113_("Shanks")));
    }

    /** 4.6.5: the one he beat in a clash and spared (server/ShanksHaki.won): not his foe again until they strike him again. */
    private java.util.UUID spared;

    /** 4.6.5: turns to face {@code other} (body and head). */
    public void faceTo(LivingEntity other) {
        this.face(other);
        this.f_20885_ = this.f_20883_;
    }

    /** 4.6.5: {@code beaten} spared: no longer his foe (the story's Shanks fights to stop a fight, never to kill). */
    public void spare(LivingEntity beaten) {
        if (beaten == null) {
            return;
        }
        this.spared = beaten.m_20148_();
        if (this.foe == beaten) {
            this.foe = null;
        }
    }

    @Override
    boolean foeOrRevenge(LivingEntity other) {
        if (other != null && other.m_20148_().equals(this.spared)) {
            return false;
        }
        return super.foeOrRevenge(other);
    }

    /** 4.6.8: when his Observation last let him side-step a blow (game tick). */
    private long sidestepped = Long.MIN_VALUE / 2;

    @Override
    public boolean m_6469_(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.spared != null && source.m_7639_() instanceof LivingEntity attacker && attacker.m_20148_().equals(this.spared)) {
            this.spared = null; // struck again: a foe again
        }
        // 4.6.8 (the owner: "He can use every move set, including Haki"): his Observation Haki: now and then he sees a blow coming and
        // side-steps it (never in a clash or while charging his Conqueror's Haki)
        if (this.m_9236_() instanceof ServerLevel level && source.m_7639_() instanceof LivingEntity attacker && attacker != this
            && !com.hexhaki.piece.server.ConquerorClash.busy(this) && !com.hexhaki.piece.server.ShanksHaki.charging(this)) {
            long now = level.m_46467_();
            if (ShanksRules.sidesteps(now - this.sidestepped, this.m_217043_().m_188500_())) {
                this.sidestepped = now;
                this.foe = attacker; // a foe all the same
                double dx = this.m_20185_() - attacker.m_20185_();
                double dz = this.m_20189_() - attacker.m_20189_();
                double l = Math.max(1.0E-6, Math.hypot(dx, dz));
                double side = this.m_217043_().m_188499_() ? 1.0 : -1.0;
                // aside (square to the blow) and a little back
                double vx = (-dz / l * side * 0.9 + dx / l * 0.35);
                double vz = (dx / l * side * 0.9 + dz / l * 0.35);
                this.m_20256_(new net.minecraft.world.phys.Vec3(vx, 0.18, vz));
                this.f_19864_ = true;
                com.hexhaki.piece.PieceSounds.playAt(this, this.m_20185_(), this.m_20186_() + 1.0, this.m_20189_(),
                    com.hexhaki.piece.sword.SwordSounds.SWING, 0.8F, 1.3F);
                return false;
            }
        }
        LivingEntity was = this.foe;
        boolean hurt = super.m_6469_(source, amount);
        // 4.6.9: struck by someone new: a line in his bubble (now and then)
        if (hurt && this.m_9236_() instanceof ServerLevel level && this.foe != null && this.foe != was
            && !com.hexhaki.piece.server.ConquerorClash.busy(this) && level.m_46467_() - this.struckSaid >= ShanksRules.STRUCK_EVERY) {
            this.struckSaid = level.m_46467_();
            this.say(ShanksRules.say(ShanksRules.SAY_STRUCK, this.m_217043_().m_188503_(ShanksRules.STRUCK.length)));
        }
        return hurt;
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
