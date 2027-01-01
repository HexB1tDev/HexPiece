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

import com.hexhaki.piece.Faction;

/**
 * 2.3.3 (the owner: "the NPCS ... can have the same ambient animations as HexGhoul, Ken, touka, eto, Moro, etc etc etc"): what a pirate or
 * a marine does with its body while nothing is happening (pure; sent by ordinal, new ones at the end). The shapes are HexGhoul's
 * (control/npc/EtoGesture, its client EtoPose: the lookout's hand over the eyes, the folded arms, the stretch, the yawn, the knuckles
 * cracked, the shrug, the hand at the chin, the laugh, the foot tapping), with two of the Marines' own: the salute and standing at
 * ease. {@link GesturePose} poses them; the server picks one now and then for a fighter standing idle ({@link #pick}).
 * <p>2.4.3 (the handoff's open item, after HexGhoul's Ken, Touka and Eto, each with ways of its own): a persona to each rank. A captain
 * swaggers ({@link #SWAGGER}, {@link #BRUSH}), an officer gives orders ({@link #ORDER}), a recruit fidgets ({@link #FIDGET},
 * {@link #SCUFF}); each only by its own rank, over its side's own.
 */
public enum Gesture {
    NONE(0),
    /** A hand flat over the eyes against the glare, looking out to sea one way, then the other. */
    LOOKOUT(96),
    /** Arms folded, weight on one leg, chin turned a little away; a glance back now and then. */
    CROSS(120),
    /** Both arms up high, head back, up on the toes. */
    STRETCH(56),
    /** A hand to the mouth, head back; then the other arm stretched up. */
    YAWN(52),
    /** Both hands together in front, pushed out until the knuckles crack; a roll of the neck. */
    CRACK(60),
    /** Shoulders up, arms out, head rolled to one side: whatever. */
    SHRUG(40),
    /** A hand to the chin, the other arm across under it, head tipped: thinking. */
    CHIN(96),
    /** Head back, hands on the belly, shaking with it. */
    LAUGH(48),
    /** Arms folded, a foot tapping, head tipped: well? */
    TAP(80),
    /** A Marine's salute: the right hand snapped to the brow, held, brought down. */
    SALUTE(52),
    /** A Marine at ease: feet apart, hands behind the back, a slow sway. */
    EASE(140),
    /** 2.4.3, a captain's: dust brushed off the shoulder with the back of the hand, flicked away, the chin up after it. */
    BRUSH(64),
    /** 2.4.3, a captain's: chest out, chin up, elbows out, feet planted wide, a slow look over its crew from one side to the other. */
    SWAGGER(110),
    /** 2.4.3, an officer's: the arm thrown out to point the crew one way, a jab, swept to point another, a firm nod. */
    ORDER(72),
    /** 2.4.3, a recruit's: the weight from foot to foot, hands wrung in front, quick glances over each shoulder. */
    FIDGET(90),
    /** 2.4.3, a recruit's: head hung, a toe scuffed at the deck, then something kicked away, a sigh. */
    SCUFF(80),
    /**
     * 4.7.3 (the owner: "It's just copying the Romance tab from Hex Ghoul ... The animations are already built. You just have to copy
     * them"): HexGhoul's EtoPose kiss: hands behind the back, the top half leaning in, chin up, on the toes, swaying a little; held while
     * it waits for the kiss (server/RomanceActs ends it).
     */
    KISS(600),
    /** 4.7.3, HexGhoul's: the kiss held long: leaning in further, the head rocking, blushing. */
    BLUSH(600),
    /** 4.7.3, HexGhoul's: kissed: the hands clasped at the chest, a happy bounce, the head tipped. */
    KISSED(30),
    /** 4.7.3, HexGhoul's: the hug: both arms out and around, leaning in, the head on one side. */
    HUG(50),
    /** A power seen (server/PowerTalk): a start back, both hands up before the face, peering over them. */
    GASP(58),
    /** The arm flung out and up at it, a jab, a second one: look at that! */
    POINT(60),
    /** Both fists up, hopping for joy. */
    CHEER(66),
    /** To Gear 5's drums: bouncing from foot to foot, an arm up and then the other, the knees high (eight beats of {@link GesturePose#BEAT}). */
    DANCE(112),
    /** The partner's half of each scene of {@link Kiss}, against the player's own clip ({@link KissTable}): on the lips, held. */
    LIPS(600),
    /** The kiss ending: brow to brow, let go, glad. */
    PARTED(52),
    CHEEK(60), BROW(66), HAND(76), DIP(88), LIFT(92), EMBRACE(70),
    /** A bow to whoever owns the island (server/Realm): a hand to the heart, the other arm out behind, down from the hips, and up again. */
    BOW(58),
    /** Aboard a ship: her deck scrubbed on the spot, both hands to a long brush ({@link DeckBrush}), five strokes. */
    SWEEP(106),
    /** The brush in the right hand on the way to the next spot, the legs and the left arm walking; held until it is ended. */
    CARRY(1200),
    /** The brush taken up, and put away: from the body's own pose to the carrying of it, and back. */
    TAKE(12), STOW(12),
    /** In the sun (server/SunServer), one after the other: down onto a towel from standing ({@link #LOUNGE}'s pose at the end of it), */
    SETTLE(20),
    /** sitting up, the weight back on both hands, the legs out before, the face turned into the light and then about, */
    LOUNGE(700),
    /** flat on the back, an arm under the head, breathing slowly (from sitting up and back to it), */
    SUN(900),
    /** and up again. */
    RISE(16),
    /** Asking for something (family/Longing), held until it is answered: arms wide for a hug, on the toes; the hands clasped, swaying, the eyes big. */
    OPEN(600), PLEAD(600),
    /** In bed (server/Bedtime), one after the other: down onto the mattress ({@link #WAIT_UP}'s pose at the end of it), */
    BED_IN(18),
    /** sitting up against the pillow, the legs out, the hands in the lap: a look at the empty half, a yawn behind the hand, the toes, */
    WAIT_UP(640),
    /** the empty half patted: come here (from sitting up and back to it), */
    PAT(74),
    /** and up again. */
    BED_OUT(14),
    /** In the player's arms (server/CarryServer; how it looks is drawn by client/cosy/CarryFx): begun anew before it runs out. */
    CARRIED(1200),
    /** Hand in hand with the player ({@link NearGame}): taking their hands and swaying, and again after anything else; */
    HANDS(1200), HOLD(1200),
    /** what comes of it, each from hand in hand and back to it (npc/Kiss's scenes, as those above); */
    STROKE(98), BOOP(66), SQUISH(68), WHISPER(84), NOSES(78), BEHIND(118), TWIRL(94),
    /** and the hands let go. */
    LETGO(40),
    /**
     * At a ship's decoration by themselves (duo/Solo; client/cosy/SoloFx draws them whole, cosy/SoloScene poses them): a cup of tea, a slice
     * of bread, the fern watered, the bonsai trimmed, the hair put right at the mirror, a look out to sea through the spyglass, a book, a
     * flower, a love letter, the linen folded.
     */
    TEA(190), NIBBLE(164), WATER(124), TRIM(168), PREEN(200), SCAN(190), READ(250), SNIFF(126), WRITE(224), FOLD(150),
    /** ... ripe fruit picked off a tree into a basket, held out to the captain, and put away in a chest (fleet/Harvest). */
    PICK(136), OFFER(96), STORE(106),
    /**
     * Afraid (mind/Fright, server/Fear), held until the next: the arms thrown up as they run, stopped to look back with a hand at the chest,
     * down in hiding with the arms about themselves, leaning out at a door to look, on the knees with the arms over the head,
     */
    PANIC(1200), GLANCE(1200), HUDDLE(1200), PEEK(1200), COWER(1200),
    /** the head bowed over somebody who fell there, both hands up and shaking, a hand at the mouth and the other arm waving the others over. */
    MOURN(1200), HANDS_UP(1200), CALL(48),
    /** A stone thrown: the arm back behind the head, the whole body into it, and let go (server/HoldupServer). */
    THROW(32),
    /** A gun of two fingers pointed back at a real one: twice it kicks, and the smoke is blown off it. */
    FINGERS(64),
    /**
     * A player's Conqueror's Haki (mind/Awe): thrown off balance by it, two steps back and the arms out; leaned into with an arm before the
     * face; up again after it, a hand to the head; rooted to the spot, staring;
     */
    STAGGER(36), BRACE(62), DAZED(58), AWED(1200),
    /** down on the knees with the head bowed and a fist to the heart; backing off, both palms out before them (the legs walk); */
    HOMAGE(1200), WARD(1200),
    /** both hands pressed to the heart, swaying: that is theirs; and a child who does it too, the fists clenched, the head back: RRAAAH! */
    SWOON(86), MIMIC(72),
    /**
     * Danger, and the player beside them (mind/Bond): close behind the player's back, a hand on it, an eye past one side of them and then the
     * other; at their shoulder with the fists up, the weight from foot to foot; a wound of theirs seen to with both hands.
     */
    SHELTER(1200), FISTS(1200), TEND(72),
    /** A man before somebody weaker (mind/Shield): planted wide, an arm flung out to hold them back behind him, the other hand up against it. */
    SHIELD(1200),
    /**
     * Land in sight, called out from the open deck (family/Landfall, fleet/DeckHome): the arm out at it and a hand at the mouth, shouting;
     * then round to the captain, waving them over; and back to it, jabbing at it on their toes.
     */
    HAIL(172),
    /**
     * A jewel of the player's put on and shown (server/JewelGifts): a crown set down with both hands, the head turned to one side and the other under
     * it, and a curtsy; earrings hooked in and each ear shown, the head swinging a little; a chain laid about the neck, looked down at with both hands,
     * then the chest out and the chin up; a hand held out and turned in the light, up to the sky, and drawn in to the heart: the right one, the left one.
     */
    WEAR_CROWN(104), WEAR_EARRINGS(92), WEAR_NECKLACE(96), WEAR_RIGHT(96), WEAR_LEFT(96),
    /** At a chest of the family's (server/ChoreServer): the lid up, both hands in it, one thing held up and looked at, and laid where it belongs. */
    TIDY(98),
    /** A kiss nobody asked for (server/StolenKiss), turned down ({@link Kiss#SHOVED}, {@link Kiss#SLAPPED}): both palms to the chest and off with them; a slap. */
    SHOVE(74), SLAP(76);

    /** How long it lasts (ticks). */
    public final int ticks;

    Gesture(int ticks) {
        this.ticks = ticks;
    }

    public static Gesture byOrdinal(int ordinal) {
        Gesture[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NONE;
    }

    /** Each side's gestures, with how often each comes (weights, in the order of {@link #values()}). */
    private static final int[] PIRATE = {0, 3, 3, 2, 2, 3, 2, 2, 3, 2, 0, 0, 0, 0, 0, 0, 0};
    private static final int[] MARINE = {0, 3, 2, 1, 1, 1, 0, 1, 0, 1, 3, 4, 0, 0, 0, 0, 0};
    /**
     * 2.4.3: what each rank adds over its side's (recruit, officer, captain; the same order): a recruit fidgets and stretches and yawns
     * more, an officer points and thinks, a captain swaggers, brushes itself off and laughs (a Marine captain salutes less: it is the
     * one saluted).
     */
    private static final int[][] RANKS = {
        {0, 0, 0, 1, 1, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 4, 3},
        {0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 0, 0, 4, 0, 0},
        {0, 0, 0, 0, 0, 0, 0, 0, 2, 0, -2, 0, 3, 4, 0, 0, 0}};

    /** How often {@code gesture} comes for a fighter of {@code side} and {@code rank} (0 recruit, 1 officer, 2 captain): never below 0. */
    public static int weight(Faction side, int rank, Gesture gesture) {
        int[] base = side == Faction.MARINE ? MARINE : PIRATE;
        int[] extra = RANKS[Math.max(0, Math.min(RANKS.length - 1, rank))];
        int i = gesture.ordinal();
        if (i >= base.length || i >= extra.length) {
            return 0; // 4.7.3: the romance's gestures are never idle ones
        }
        return Math.max(0, base[i] + extra[i]);
    }

    /**
     * The gesture a fighter of {@code side} and {@code rank} starts for a random draw {@code roll} (0 inclusive to 1 exclusive); never
     * NONE.
     */
    public static Gesture pick(Faction side, int rank, double roll) {
        Gesture[] all = values();
        int total = 0;
        for (Gesture g : all) {
            total += weight(side, rank, g);
        }
        double at = Math.max(0.0, Math.min(0.999999, roll)) * total;
        for (Gesture g : all) {
            at -= weight(side, rank, g);
            if (at < 0.0) {
                return g;
            }
        }
        return LOOKOUT;
    }

    /** Ticks between one gesture's end and the next one's start, for a random draw {@code roll} (0 to 1): 6 to 18 seconds. */
    public static int pause(double roll) {
        return 120 + (int) Math.round(Math.max(0.0, Math.min(1.0, roll)) * 240.0);
    }

    /** 4.7.3: whether it is one of the idle ones ({@link #pick}); the romance's (a kiss, a hug: server/RomanceActs) are not. */
    public boolean idle() {
        return this != NONE && this.ordinal() <= SCUFF.ordinal();
    }

    /** 4.7.3: whether it follows another at once, from its pose, with no fade in (the blush and the kissed follow the kiss). */
    public boolean follows() {
        return this == BLUSH || this == KISSED || this == PARTED || this.near() && this != HANDS;
    }

    /** Whether it is a thing of their own at a ship's decoration (duo/Solo): client/cosy/SoloFx draws them at it, not the model. */
    public boolean solo() {
        return this.ordinal() >= TEA.ordinal() && this.ordinal() <= STORE.ordinal() || this == TIDY;
    }

    /** Whether it is one of those of the frightened: each gives way to the next from wherever it is (client/npc/GestureFade). */
    public boolean fright() {
        return this.ordinal() >= PANIC.ordinal() && this.ordinal() <= CALL.ordinal();
    }

    /** Whether it is one of those a Conqueror's Haki leaves people in. */
    public boolean awe() {
        return this.ordinal() >= STAGGER.ordinal() && this.ordinal() <= MIMIC.ordinal();
    }

    /** Whether it is one of those of a player's own beside them in danger. */
    public boolean bond() {
        return this.ordinal() >= SHELTER.ordinal() && this.ordinal() <= SHIELD.ordinal();
    }

    /** From when to when, into {@link #HAIL}, the one who does it is turned to the captain, and when they say what land it is, back at it (ticks). */
    public static final int CALLS = 46;
    public static final int CALLED = 100;
    public static final int NAMED = 118;

    /** Whether it gives way to the next, or to nothing, from wherever it is. */
    public boolean flows() {
        return this.fright() || this.awe() || this.bond();
    }

    /** Whether it is one of those hand in hand. */
    public boolean near() {
        return this.ordinal() >= HANDS.ordinal() && this.ordinal() <= LETGO.ordinal();
    }

    /** Whether another follows it from its last pose: nothing of it eases out, and it waits there for the next. */
    public boolean stays() {
        return this.near() && this != LETGO;
    }

    /** Whether it is one half of a scene for two ({@link Kiss}): the other one's body plays the other half. */
    public boolean together() {
        return this.ordinal() >= LIPS.ordinal() && this.ordinal() <= EMBRACE.ordinal() || this == CARRIED || this == SHOVE || this == SLAP || this.near();
    }

    /** Whether it is one of those in the sun: on a towel, or getting down to it or up from it. */
    public boolean sun() {
        return this.ordinal() >= SETTLE.ordinal() && this.ordinal() <= RISE.ordinal();
    }

    /** Whether it is one of those in bed, waiting up. */
    public boolean abed() {
        return this.ordinal() >= BED_IN.ordinal() && this.ordinal() <= BED_OUT.ordinal();
    }

    /** Whether it is one of those for a jewel just given, or looked at again. */
    public boolean jewel() {
        return this.ordinal() >= WEAR_CROWN.ordinal() && this.ordinal() <= WEAR_LEFT.ordinal();
    }

    /** Whether they are down on a towel or a bed: nothing of the idle kind takes them from it. */
    public boolean down() {
        return this.sun() || this.abed();
    }

    /** How long the end of one on a towel or a bed is held for the next to follow (ticks): the word of it takes a moment to arrive. */
    static final float LINGERS = 10.0F;
    /** ... and of one hand in hand, which only the next, or the server's word that they have let go, ends ({@link #stays}). */
    static final float WAITS = 200.0F;

    /** How far into it a body is drawn that has been at it for {@code age} ticks; -1 once it is over. */
    public float shown(float age) {
        if (this == NONE) {
            return -1.0F;
        }
        if (age > 0x20000000) {
            return 0.0F; // begun by a clock a moment ahead of this one (both run mod 2^30)
        }
        float waits = this.stays() ? WAITS : this.down() ? LINGERS : 0.0F;
        return age <= this.ticks ? age : age <= this.ticks + waits ? this.ticks : -1.0F;
    }

    /** True if it is over {@code age} ticks in. */
    public boolean over(double age) {
        return this == NONE || age >= this.ticks;
    }
}
