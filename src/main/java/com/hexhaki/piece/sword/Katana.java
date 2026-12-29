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
package com.hexhaki.piece.sword;

/**
 * Every blade of the mod (pure): the model key (the blade {@code <key>}, its saya {@code <key>_sheath} and one atlas {@code <key>.png}),
 * the name, the hamon (the temper line), how it cuts ({@link Grade}), a description, how it is worn and its rank ({@link #rank}). Sent and
 * saved by key and by place in this list: a new blade goes at the end, never between two.
 */
public enum Katana {
    CRIMSON_DAWN("crimson_dawn", "Crimson Dawn", "Choji", Grade.O_WAZAMONO,
        "Forged at first light and quenched in a red tide, its clove-bud temper blooms along the edge like the sun breaking the sea."),
    SILVER_CRANE("silver_crane", "Silver Crane", "Suguha", Grade.O_WAZAMONO,
        "A plain straight temper, white as a crane's wing over still water. Swordsmen call it honest: it shows every mistake and forgives none."),
    OBSIDIAN_ECLIPSE("obsidian_eclipse", "Obsidian Eclipse", "Hitatsura", Grade.SAIJO_O_WAZAMONO,
        "Tempered over its whole face until the steel went dark as a moonless sky, scattered with pale islands of hard steel. It seems to drink the light around it."),
    AZURE_TIDE("azure_tide", "Azure Tide", "Notare", Grade.O_WAZAMONO,
        "Its temper rolls in long, slow swells, as the open sea does far from any shore. The blue saya was lacquered nine times, once for each voyage of its first owner."),
    JADE_SERPENT("jade_serpent", "Jade Serpent", "Saka Choji", Grade.O_WAZAMONO,
        "Its clove-bud temper leans forward along the edge like a serpent rising to strike. The green saya stays cool to the touch in any weather."),
    SAKURA_VEIL("sakura_veil", "Sakura Veil", "Gunome", Grade.O_WAZAMONO,
        "Rows of rounded temper waves, soft as petals drifting on a river. A gentle-looking blade; those who judged it by its colour did not judge for long."),
    AMBER_WASP("amber_wasp", "Amber Wasp", "Togari", Grade.O_WAZAMONO,
        "A temper of sharp peaks like a swarm's stingers, honey-coloured fittings and a black-and-gold wrap: a bite out of all proportion to its size."),
    FROSTGLASS("frostglass", "Frostglass", "Icebreak", Grade.SAIJO_O_WAZAMONO,
        "Its pale temper cracks across the edge like the first ice on a winter harbour, and the steel stays cold in the hand under any sun."),
    ROYAL_AMETHYST("royal_amethyst", "Royal Amethyst", "Toran", Grade.O_WAZAMONO,
        "Its temper rises in tall breaking waves. Made for a court that no longer stands, it outlived every crown it served."),
    COPPER_RONIN("copper_ronin", "Copper Ronin", "Midare", Grade.O_WAZAMONO,
        "A wild, irregular temper, no hand's width of it like another. It changed masters many times and kept the copper fittings of the first."),
    COBALT_STORM("cobalt_storm", "Cobalt Storm", "Inazuma", Grade.O_WAZAMONO,
        "Bright threads of lightning run through its temper, born in the quench the night a storm struck the forge."),
    LOTUS_BLOOM("lotus_bloom", "Lotus Bloom", "Ko Gunome", Grade.O_WAZAMONO,
        "A fine row of small rounded waves, close as the petals of a lotus. Many a swordsman's first true blade: light, forgiving and straight."),
    BLOOD_MOON("blood_moon", "Blood Moon", "Choji Midare", Grade.SAIJO_O_WAZAMONO,
        "Crowded clove buds under a lacquer the colour of an eclipsed moon. It has a long entry in the Marines' records and a short name among pirates."),
    PEARL_HERON("pearl_heron", "Pearl Heron", "Hososuguha", Grade.O_WAZAMONO,
        "A narrow, straight temper, a thread of light along the edge. Its pearl-white saya is said to be carved from a single whale bone."),
    SUNFIRE("sunfire", "Sunfire", "Flame", Grade.O_WAZAMONO,
        "Its temper climbs the edge in tongues like a rising blaze, under warm fittings of red and gold. Never once drawn by a calm hand."),
    BLACKWATER("blackwater", "Blackwater", "Billow", Grade.O_WAZAMONO,
        "Its temper heaves in dark, heavy billows, the sea before a storm. A blade for night crossings: its dark fittings throw no gleam to a lookout."),
    EMERALD_THORN("emerald_thorn", "Emerald Thorn", "Thorn", Grade.O_WAZAMONO,
        "Thorny peaks crowd its temper and the green saya is ridged like a briar stem. What it catches, it does not let go."),
    ROSEGOLD_WHISPER("rosegold_whisper", "Rosegold Whisper", "Sugu Notare", Grade.O_WAZAMONO,
        "A straight temper that loosens into a gentle wave near the point, under rose-gold fittings. Its cut is felt before it is heard."),
    ASHEN_WOLF("ashen_wolf", "Ashen Wolf", "Sambon Sugi", Grade.O_WAZAMONO,
        "Its temper rises in threes like cedars on a ridge. Grey as ash, made for a wandering swordsman who hunted alone."),
    STARFALL("starfall", "Starfall", "Starlight", Grade.SAIJO_O_WAZAMONO,
        "Specks of bright steel scatter through its temper like stars over the night sea. Navigators swear it was forged from the iron of a fallen star."),
    DESERT_MIRAGE("desert_mirage", "Desert Mirage", "Sudare", Grade.O_WAZAMONO,
        "Fine vertical lines hang in its temper like a bamboo blind, shimmering in strong light, under sand-coloured fittings from a far desert kingdom."),
    VENOM_ORCHID("venom_orchid", "Venom Orchid", "Poison Bloom", Grade.O_WAZAMONO,
        "Its temper blooms in dark flowers along the edge. The violet saya was made for a duelist who never lost and never smiled."),
    DRAGONBONE("dragonbone", "Dragonbone", "Fossil", Grade.SAIJO_O_WAZAMONO,
        "A temper like layered fossil, ancient beds of stone in the steel. Its ivory saya is carved from the bone of something no one has seen alive in a thousand years."),
    IMPERIAL_PHOENIX("imperial_phoenix", "Imperial Phoenix", "Phoenix", Grade.SAIJO_O_WAZAMONO,
        "Its temper spreads like the wings of a rising phoenix. An emperor's blade, gold at every fitting, broken and reforged three times, each time stronger."),
    MIDNIGHT_LOTUS("midnight_lotus", "Midnight Lotus", "Moonwater", Grade.O_WAZAMONO,
        "A temper like moonlight on still water, pale ripples over dark steel. Drawn only at night, its owners say, and sheathed before dawn."),
    // Gryphon, a saber, and Yoru, the great sword worn on the back and longest in reach, never blackened by Haki.
    GRYPHON("gryphon", "Gryphon", "Saber", Grade.SAIJO_O_WAZAMONO,
        "A western saber under a gold bell guard and knucklebow, its scabbard lacquered blue. Its master is said to have split the sky over a "
            + "war with a single swing, and to have never needed a second.", Carry.HIP, 1.55F, 0.3),
    YORU("yoru", "Yoru", "Kokuto", Grade.SAIJO_O_WAZAMONO,
        "The black blade: a cross-hilted great sword as tall as a man, carried on the back. A sword the whole sea knows, gone black from a "
            + "lifetime of Haki: there is no blacker left to give it, and the lightning only runs round it.", Carry.BACK, 1.75F, 0.75),
    // The first of the heavy weapons, worn on the back and rested on the right shoulder: slow off the back and slow to raise, fast on the
    // swing, and what it hits is thrown. Its id and its clips are called "mace", its name and category Kanabo.
    IRON_MACE("iron_mace", "Kanabo", "Kanabo", Grade.SAIJO_O_WAZAMONO,
        "An oni's great club of blued black iron, as long as a man is tall, its head ringed with six rows of spikes and a ring at its pommel. It "
            + "comes off the back slowly and rests on the shoulder; drawn back, it falls like a landslide and throws whatever it meets.",
        Carry.BACK, 1.65F, 0.6),
    // The living hat Napoleon in his blade form (the Soru Soru no Mi's X): a Kanabo in everything (its clips, its timing, its charge), a
    // little harder than the iron club and never as hard as Yoru. He is the one sword/NapoleonItem, a hat until X draws his blade out, and
    // his steel takes the Armament coat as every blade's does.
    NAPOLEON("napoleon", "Napoleon", "Living blade", Grade.SAIJO_O_WAZAMONO,
        // A sentient hat, described as that alone: his abilities are told elsewhere.
        "A sentient bicorne with a soul of his own, a skull grinning on his crest. He watches the world from his master's head, growls at "
            + "whoever stands against them, and has never once been made to serve anyone he did not choose.", Carry.BACK, 1.70F, 0.0),
    // 6.8.5: the Supreme Blades (input/supreme_blades, tools/supreme_blades.py), as rare as Yoru (never a patrol's, a legendary's gold
    // line), after every other blade so the older ones keep their numbers. Murakumogiri, a naginata longer than a man is tall: worn on
    // the back as Yoru is (no rope), swung two-handed by its butt, its right click the Kanabo's slam; reaching a little short of Yoru,
    // which stays the strongest blade. Yakuza Kasen, a straight blade hidden in a walking cane: a katana in everything, its cane the
    // saya at the hip.
    MURAKUMOGIRI("murakumogiri", "Murakumogiri", "Naginata", Grade.SAIJO_O_WAZAMONO,
        "A great naginata on a gold shaft longer than a man is tall, a burgundy spiral wound up it and a black-waved hook at its head. One "
            + "sweep of it is said to have cleared a deck of a hundred men, and to have split the sea beneath them.", Carry.BACK, 1.60F, 0.2),
    YAKUZA_KASEN("yakuza_kasen", "Yakuza Kasen", "Shikomizue", Grade.SAIJO_O_WAZAMONO,
        "A plain wooden walking cane to every eye but its owner's: a seam no wider than a hair, and inside it a straight blade bright as a "
            + "river. It has opened only a few times, and each time the argument was over.", Carry.HIP, Grade.SAIJO_O_WAZAMONO.edge(), 0.0),

    // The Crownforge's own eight, after every other blade: a blade is sent and saved by its place in this list. Mythical or legendary,
    // they cut as every blade of the supreme grade does: what sets the rarest apart is how they look, not how hard they hit.
    CROWN_OF_DAWN("crown_of_dawn", "Crown of Dawn", "Sun cascade", Grade.SAIJO_O_WAZAMONO,
        "A golden katana with diamonds, rubies and green stones set around its sunburst guard. A single ruby marks the dawn."),
    SOVEREIGNS_CUT("sovereigns_cut", "Sovereign's Cut", "Royal tide", Grade.SAIJO_O_WAZAMONO,
        "A golden saber from a sunken treasury. Court jewelers set rubies, diamonds and sea-green stones along its sweeping basket."),
    CINDER_DRAGON("cinder_dragon", "Cinder Dragon", "Dragon fire", Grade.SAIJO_O_WAZAMONO,
        "A pair of ruby eyes keeps watch from the guard. The black steel carries a trail of fire all the way to its point."),
    SCARLET_CORSAIR("scarlet_corsair", "Scarlet Corsair", "Crimson wake", Grade.SAIJO_O_WAZAMONO,
        "A pirate queen paid for this red saber with the last ruby of her crown. The skull still wears it."),
    JADE_SHOGUN("jade_shogun", "Jade Shogun", "Bamboo grove", Grade.SAIJO_O_WAZAMONO,
        "A ring of split bamboo surrounds an emerald carved for a lost lord of Wano. The scabbard bears his seal."),
    LEVIATHAN("leviathan", "Leviathan", "Undertow", Grade.SAIJO_O_WAZAMONO,
        "A sea king coils around the guard. Its jaws cradle an emerald taken from the reefs beneath Fish-Man Island."),
    THOUSAND_WISHES("thousand_wishes", "Thousand Wishes", "Petal fall", Grade.SAIJO_O_WAZAMONO,
        "Every spring the keeper of a Wano shrine tied a wish to this sword. The last became a spray of metal blossoms."),
    HEAVENS_COMPASS("heavens_compass", "Heaven's Compass", "Cloudbreak", Grade.SAIJO_O_WAZAMONO,
        "The wings of a sky island navigator close around a diamond compass. The needle once led a fleet through a storm."),

    // The crews' fifteen (tools/deckhands.py), after every other blade: a blade is sent and saved by its place in this list. The common and
    // the uncommon blades of the sea: five katanas, five sabers and five maces with the clips, the timing and the right click of their
    // kind and nothing of their own: no character, no glint, no named power.
    DOCK_KATANA("dock_katana", "Dock Katana", "Round guard", Grade.WAZAMONO,
        "A dark cotton grip and a plain iron guard. The paint has worn through where the sheath rubs against a belt."),
    REED_KATANA("reed_katana", "Reed Katana", "Reed binding", Grade.WAZAMONO,
        "Sail twine binds a split in the pale scabbard. The flat brass pins came from a broken compass."),
    KILN_KATANA("kiln_katana", "Kiln Katana", "Blackened spine", Grade.RYO_WAZAMONO,
        "The smith left the scale on the spine. Only the cutting edge has seen a polishing stone."),
    WATCH_KATANA("watch_katana", "Watch Katana", "Iron cross guard", Grade.RYO_WAZAMONO,
        "Green deck paint keeps the rain off its sheath. Two pale bands mark it for the morning watch."),
    ASH_KATANA("ash_katana", "Ashwood Katana", "Ashwood mount", Grade.WAZAMONO,
        "The handle and sheath were cut from one piece of straight-grained ash. A leather tie keeps them together."),
    DECK_CUTLASS("deck_cutlass", "Deck Cutlass", "Iron knuckle bow", Grade.WAZAMONO,
        "An old shipboard cutlass with a broad belly and three copper pins in the grip."),
    PATROL_SABER("patrol_saber", "Patrol Saber", "Brass shell", Grade.RYO_WAZAMONO,
        "The crew polishes the shell guard before inspection. The brass on the scabbard gets less attention."),
    HOOK_SABER("hook_saber", "Hook Saber", "Hooked quillon", Grade.WAZAMONO,
        "A short saber with a crooked guard and a grip rewrapped in faded red sailcloth."),
    GALLEY_HANGER("galley_hanger", "Galley Hanger", "Short hanger", Grade.WAZAMONO,
        "The handle came from a barrel stave. Its stout little blade fits under a low deck."),
    BOSUN_SABER("bosun_saber", "Bosun's Saber", "Swept guard", Grade.RYO_WAZAMONO,
        "A bent double bow protects the hand. The worn grip still smells of tarred rope."),
    WHARF_CLUB("wharf_club", "Wharf Club", "Banded oak", Grade.WAZAMONO,
        "A length of old oak held together by three iron hoops. A deckhand has scratched tally marks into the wood.", Carry.BACK, 1.1F, 0.0),
    COOPER_MALLET("cooper_mallet", "Cooper's Mallet", "Cask mallet", Grade.WAZAMONO,
        "An oversized wooden mallet from the cooper's bench. Its two faces have been replaced more than once.", Carry.BACK, 1.1F, 0.0),
    FLANGED_MACE("flanged_mace", "Flanged Mace", "Six flanges", Grade.RYO_WAZAMONO,
        "Six blunt flanges surround an iron core. The blue cord below the head marks the ship it came from.", Carry.BACK, 1.2F, 0.0),
    BILGE_MAUL("bilge_maul", "Bilge Maul", "Square head", Grade.WAZAMONO,
        "A patched green grip and two iron cheeks. The square head bears a punch mark from a dockyard forge.", Carry.BACK, 1.1F, 0.0),
    STUD_MACE("stud_mace", "Studded Mace", "Round head", Grade.RYO_WAZAMONO,
        "A short hardwood haft supports a round iron head. Brass studs have gone dull in the salt air.", Carry.BACK, 1.2F, 0.0);

    /** 2.2.7: where a blade is worn: in its saya at the left hip, or tied on the back with no saya (Yoru). */
    public enum Carry {
        HIP,
        BACK
    }

    private final String key;
    private final String display;
    private final String hamon;
    private final Grade grade;
    private final String description;
    private final Carry carry;
    private final float edge;
    private final double reach;

    Katana(String key, String display, String hamon, Grade grade, String description) {
        this(key, display, hamon, grade, description, Carry.HIP, grade.edge(), 0.0);
    }

    Katana(String key, String display, String hamon, Grade grade, String description, Carry carry, float edge, double reach) {
        this.key = key;
        this.display = display;
        this.hamon = hamon;
        this.grade = grade;
        this.description = description;
        this.carry = carry;
        this.edge = edge;
        this.reach = reach;
    }

    /** 2.2.7: where it is worn. */
    public Carry carry() {
        return this.carry;
    }

    /**
     * The weapon categories, each with animations of its own: the katanas, the sabers (the same timing in a fencer's hand), Yoru, the
     * maces and the naginatas. Every new weapon belongs to one.
     */
    public enum Category {
        KATANA("Katana"), SABER("Saber"), MACE("Kanabo"), YORU("Yoru"), GUN("Gun"),
        /** 6.8.5: Murakumogiri: its own cuts, guard, idle and right click ("_naginata" clips), worn on the back. */
        NAGINATA("Naginata");

        public final String label;

        Category(String label) {
            this.label = label;
        }
    }

    /** This blade's category: the family of animations it is drawn, held and swung with. */
    public Category category() {
        return switch (this) {
            case GRYPHON, SOVEREIGNS_CUT, SCARLET_CORSAIR, LEVIATHAN, HEAVENS_COMPASS -> Category.SABER;
            case DECK_CUTLASS, PATROL_SABER, HOOK_SABER, GALLEY_HANGER, BOSUN_SABER -> Category.SABER;
            case WHARF_CLUB, COOPER_MALLET, FLANGED_MACE, BILGE_MAUL, STUD_MACE -> Category.MACE;
            case YORU -> Category.YORU;
            case IRON_MACE, NAPOLEON -> Category.MACE;
            case MURAKUMOGIRI -> Category.NAGINATA;
            default -> Category.KATANA;
        };
    }

    /** Whether it is no plain katana: every saber, what is worn on the back, and Napoleon. Not its rank ({@link #rank}). */
    public boolean legend() {
        return this.category() == Category.SABER || this.patrolMace() || this == YORU || this == IRON_MACE // 3.8.7: the mace too (worn on the back, drawn whenever you fight)
            || this == NAPOLEON // 5.3.2: and Napoleon (always out while his blade is)
            || this == MURAKUMOGIRI; // 6.8.5: worn on the back as Yoru is, so drawn in every fight as Yoru is
    }

    /**
     * Whether it stays in the hand for as long as the fight lasts (what is worn on the back, and Napoleon). A saber is drawn from its
     * scabbard by the first blow and goes home when it has rested, as a katana does.
     */
    public boolean stays() {
        return this.legend() && this.category() != Category.SABER;
    }

    /**
     * 6.8.5: one of the Supreme Blades, as rare as Yoru: never a patrol's, its kind line in a legendary's gold. Yakuza Kasen is no
     * {@link #legend()} for all that: it is drawn from its cane at the hip as a katana is.
     */
    public boolean supreme() {
        return this == MURAKUMOGIRI || this == YAKUZA_KASEN;
    }

    /** 6.8.5: as rare as the legendary blades: never carried by a sea patrol, set apart in the creative tab. */
    public boolean rare() {
        return !this.patrol() && (this.legend() || this.supreme() || this.jeweled());
    }

    /** One of the Crownforge's own eight, set with stones: treasure, never a patrol's. */
    public boolean jeweled() {
        return this.ordinal() >= CROWN_OF_DAWN.ordinal() && this.ordinal() <= HEAVENS_COMPASS.ordinal();
    }

    /** How rare it is (0 common to 4 mythical), its tag and the chests it lies in: its grade's, but for the blades above every grade. */
    public int rank() {
        return switch (this) {
            case GRYPHON, IRON_MACE, NAPOLEON, MURAKUMOGIRI, YAKUZA_KASEN, CROWN_OF_DAWN, SOVEREIGNS_CUT, CINDER_DRAGON, HEAVENS_COMPASS -> 4;
            default -> this.grade.rarity(); // (Yoru among the legendary ones)
        };
    }

    /**
     * The grade its mastery is reckoned by: that which it had before the ranks were set anew by how each blade looks, so that nobody's
     * mastery of a blade falls because the blade has risen.
     */
    public Grade learnt() {
        return switch (this) {
            case PEARL_HERON, AMBER_WASP, SAKURA_VEIL, SILVER_CRANE, COPPER_RONIN, LOTUS_BLOOM, ROSEGOLD_WHISPER, DESERT_MIRAGE -> Grade.WAZAMONO;
            case CRIMSON_DAWN, BLACKWATER, JADE_SERPENT, VENOM_ORCHID, FROSTGLASS, AZURE_TIDE, EMERALD_THORN, ASHEN_WOLF -> Grade.RYO_WAZAMONO;
            case BLOOD_MOON, STARFALL -> Grade.O_WAZAMONO;
            default -> this.grade;
        };
    }

    /** The curve of the blade (model px, the radius of its arc), along which it leaves its saya; 0: the blade's own table (sword/SayaSlide). */
    public double curveRadius() {
        return switch (this) {
            case CRIMSON_DAWN -> 171.0;
            case SILVER_CRANE -> 218.0;
            case OBSIDIAN_ECLIPSE -> 151.0;
            case AZURE_TIDE -> 153.0;
            case JADE_SERPENT -> 160.0;
            case SAKURA_VEIL -> 187.0;
            case AMBER_WASP -> 135.0;
            case FROSTGLASS -> 185.0;
            case ROYAL_AMETHYST -> 164.0;
            case COPPER_RONIN -> 130.0;
            case COBALT_STORM -> 149.0;
            case LOTUS_BLOOM -> 222.0;
            case BLOOD_MOON -> 124.0;
            case PEARL_HERON -> 209.0;
            case SUNFIRE -> 138.0;
            case BLACKWATER -> 150.0;
            case EMERALD_THORN -> 145.0;
            case ROSEGOLD_WHISPER -> 198.0;
            case ASHEN_WOLF -> 148.0;
            case STARFALL -> 177.0;
            case DESERT_MIRAGE -> 191.0;
            case VENOM_ORCHID -> 155.0;
            case DRAGONBONE -> 159.0;
            case IMPERIAL_PHOENIX -> 148.0;
            case MIDNIGHT_LOTUS -> 181.0;
            case CROWN_OF_DAWN -> 160.0;
            case SOVEREIGNS_CUT -> 63.0;
            case CINDER_DRAGON -> 126.0;
            case SCARLET_CORSAIR -> 56.0;
            case JADE_SHOGUN -> 151.0;
            case LEVIATHAN -> 70.0;
            case THOUSAND_WISHES -> 175.0;
            case HEAVENS_COMPASS -> 61.0;
            case DOCK_KATANA -> 174.0;
            case REED_KATANA -> 224.0;
            case KILN_KATANA -> 143.0;
            case WATCH_KATANA -> 187.0;
            case ASH_KATANA -> 259.0;
            case DECK_CUTLASS -> 52.0;
            case PATROL_SABER -> 77.0;
            case HOOK_SABER -> 49.0;
            case GALLEY_HANGER -> 66.0;
            case BOSUN_SABER -> 68.0;
            default -> 0.0;
        };
    }

    /** The circle the middle of its blade runs round (model px), for what is laid along the steel: {@link #curveRadius}, or the blade's own where its saya has a table. */
    public double bow() {
        return this == GRYPHON ? 52.0 : this.curveRadius();
    }

    private static final Katana[] DECKHANDS = {
        DOCK_KATANA, REED_KATANA, KILN_KATANA, WATCH_KATANA, ASH_KATANA,
        DECK_CUTLASS, PATROL_SABER, HOOK_SABER, GALLEY_HANGER, BOSUN_SABER,
        WHARF_CLUB, COOPER_MALLET, FLANGED_MACE, BILGE_MAUL, STUD_MACE
    };

    /** One of the crews' fifteen, the {@code pick}-th (wrapping). */
    public static Katana patrol(int pick) {
        return DECKHANDS[Math.floorMod(pick, DECKHANDS.length)];
    }

    /** Whether it is one of the crews' fifteen: the common and the uncommon blades, with nothing of their own beyond how they look. */
    public boolean patrol() {
        return this.ordinal() >= DOCK_KATANA.ordinal() && this.ordinal() <= STUD_MACE.ordinal();
    }

    /** Whether it is one of the crews' five maces: a Kanabo in its clips and its timing, worn on the back. */
    public boolean patrolMace() {
        return this.patrol() && this.carry == Carry.BACK;
    }

    /** 2.2.7: what it multiplies a Swordsman cut by (its grade's, or a legendary blade's own). */
    public float edge() {
        return this.edge;
    }

    /**
     * Blocks its cuts reach past the blade every cut's path is written with (range is the blade's, not the animation's): its own length
     * past that blade's ({@link #tip()} against {@link SwordRules#PATH_TIP}, in the player's scale), its grade's reach ({@link
     * Grade#reach()}) and its own (Gryphon 0.3, Yoru 0.75). Yoru reaches furthest, then Gryphon, then the supreme, great and skillful
     * grades; a short plain blade a little less than the path's own.
     */
    public double reach() {
        return this.reach + this.grade.reach() + (this.tip() * this.size() - SwordRules.PATH_TIP * SIZE) * SwordRules.PX;
    }

    /**
     * Every blade but Yoru is drawn SIZE times its mesh, in the hand, at the hip and in first person (the animations and the cuts' paths
     * solved for it: tools/sword_rig.py SIZE); Yoru, 2.75 blocks already, as it is.
     */
    public static final float SIZE = 1.25F;

    /** 2.6.2: how many times its mesh this blade is drawn ({@link #SIZE}; Yoru 1). */
    public float size() {
        return this.carry == Carry.BACK ? 1.0F : SIZE;
    }

    /** Model px from the guard to the point, measured from the blade's own mesh (build.py checks them). */
    public float tip() {
        return switch (this) {
            case CRIMSON_DAWN -> 20.90F;
            case SILVER_CRANE -> 22.20F;
            case OBSIDIAN_ECLIPSE -> 20.30F;
            case AZURE_TIDE -> 22.50F;
            case JADE_SERPENT -> 23.30F;
            case SAKURA_VEIL -> 20.20F;
            case AMBER_WASP -> 19.10F;
            case FROSTGLASS -> 21.50F;
            case ROYAL_AMETHYST -> 23.60F;
            case COPPER_RONIN -> 20.60F;
            case COBALT_STORM -> 21.90F;
            case LOTUS_BLOOM -> 20.70F;
            case BLOOD_MOON -> 22.80F;
            case PEARL_HERON -> 23.10F;
            case SUNFIRE -> 21.30F;
            case BLACKWATER -> 24.00F;
            case EMERALD_THORN -> 20.50F;
            case ROSEGOLD_WHISPER -> 22.10F;
            case ASHEN_WOLF -> 20.10F;
            case STARFALL -> 22.90F;
            case DESERT_MIRAGE -> 22.60F;
            case VENOM_ORCHID -> 21.40F;
            case DRAGONBONE -> 23.50F;
            case IMPERIAL_PHOENIX -> 24.30F;
            case MIDNIGHT_LOTUS -> 22.40F;
            case GRYPHON -> 22.44F;
            case YORU -> 32.20F;
            case IRON_MACE -> 29.65F;
            case NAPOLEON -> com.hexhaki.piece.soru.NapoleonRules.TIP;
            case MURAKUMOGIRI -> 40.00F;
            case YAKUZA_KASEN -> 23.60F;
            case DOCK_KATANA -> 19.85F;
            case REED_KATANA -> 19.10F;
            case KILN_KATANA -> 20.15F;
            case WATCH_KATANA -> 20.55F;
            case ASH_KATANA -> 19.45F;
            case DECK_CUTLASS -> 17.55F;
            case PATROL_SABER -> 19.80F;
            case HOOK_SABER -> 18.40F;
            case GALLEY_HANGER -> 17.15F;
            case BOSUN_SABER -> 20.20F;
            case WHARF_CLUB -> 23.85F;
            case COOPER_MALLET -> 22.40F;
            case FLANGED_MACE -> 24.25F;
            case BILGE_MAUL -> 23.35F;
            case STUD_MACE -> 23.95F;
            case CROWN_OF_DAWN -> 23.80F;
            case SOVEREIGNS_CUT -> 23.20F;
            case CINDER_DRAGON -> 23.90F;
            case SCARLET_CORSAIR -> 22.70F;
            case JADE_SHOGUN -> 23.30F;
            case LEVIATHAN -> 23.55F;
            case THOUSAND_WISHES -> 22.90F;
            case HEAVENS_COMPASS -> 22.80F;
        };
    }

    /**
     * 6.8.5: model px from the guard to where the steel starts: 0 for every blade but the naginata, whose head sits at the top of its
     * shaft (the Armament coat spreads from here to {@link #tip()}).
     */
    public float heel() {
        return this == MURAKUMOGIRI ? 22.65F : 0.0F;
    }

    /** 2.2.7: whether Armament Haki blackens it (Yoru is black already: only its lightning shows). */
    public boolean blackens() {
        // The mace is black iron already; Napoleon's steel takes the coat.
        return this != YORU && this != IRON_MACE;
    }

    /** 2.2.7: the tooltip's second line ("Hamon: ..." for a katana). */
    public String kindLine() {
        if (this.patrol()) {
            return (this.patrolMace() ? "Mace" : this.category().label) + "  ·  " + this.hamon;
        }
        if (this.jeweled()) {
            return this.category().label + "  ·  Hamon: " + this.hamon;
        }
        return switch (this) {
            case GRYPHON -> "Saber  ·  a blade that split the sky";
            case YORU -> "Yoru  ·  Kokuto (black blade)  ·  the longest reach";
            case IRON_MACE -> "Kanabo  ·  spiked black iron  ·  throws what it hits";
            case NAPOLEON -> "Kanabo  ·  the sentient bicorne's own blade";
            case MURAKUMOGIRI -> "Naginata  ·  slow, heavy, its cuts bleed";
            case YAKUZA_KASEN -> "Katana  ·  Shikomizue (cane sword)";
            default -> "Katana  ·  Hamon: " + this.hamon;
        };
    }

    public String key() {
        return this.key;
    }

    public String display() {
        return this.display;
    }

    public String hamon() {
        return this.hamon;
    }

    public Grade grade() {
        return this.grade;
    }

    public String description() {
        return this.description;
    }

    /** The katana with this model key, or null. */
    public static Katana byKey(String key) {
        for (Katana katana : values()) {
            if (katana.key.equals(key)) {
                return katana;
            }
        }
        return null;
    }

    public static Katana byOrdinal(int ordinal) {
        Katana[] all = values();
        return ordinal >= 0 && ordinal < all.length ? all[ordinal] : null;
    }
}
