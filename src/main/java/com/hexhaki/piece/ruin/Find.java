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
package com.hexhaki.piece.ruin;

import java.util.function.LongFunction;

/** Everything of the old world there is to find on an island (pure): its name, what is said of it, how much room and how level a ground it asks for. */
public enum Find {
    TEMPLE(Size.GREAT, "The Temple of the Laughing Sun", "Its roof fell in, and it laughs all the same", 6, 52, Halls::temple),
    STEPS(Size.GREAT, "The Altar in the Trees", "Two serpents guard the stair to the sun", 6, 52, Halls::steps),
    TOWER(Size.GREAT, "The Fallen Watchtower", "It watched for a fleet that came from behind", 6, 36, Halls::tower),
    GATE(Size.GREAT, "The Dragon's Gate", "The road behind it has been gone for centuries", 6, 56, Halls::gate),
    LIGHTHOUSE(Size.SHORE, "The Dark Lighthouse", "The keeper's hearth is cold", 6, 40, Halls::lighthouse),
    AVENUE(Size.GREAT, "The Kings' Way", "Lions where it begins, and nothing where it ends", 5, 56, Halls::avenue),
    WORDS(Size.GREAT, "The Black Stone", "Words no tool cut, in a tongue nobody reads", 5, 40, Halls::glyph),
    WRECK(Size.SHORE, "The Stranded Galleon", "The storm put her ashore and never came back for her", 5, 62, Halls::wreck),
    SUN(Size.GREAT, "The Dancing Sun", "The first people danced under it until morning", 7, 66, Idols::sun, "sun"),
    FALLEN_SUN(Size.GREAT, "The Fallen Sun", "It went on laughing where it lay", 7, 100, Ruin::fallenSun, "sun"),
    SUNKEN_SUN(Size.GREAT, "The Sunken Sun", "The ground took it slowly, and it did not mind", 7, 68, Ruin::sunkSun, "sun"),
    DRAGON(Size.GREAT, "The Dragon's Column", "It has been climbing for a thousand years", 6, 44, seed -> Idols.dragon(seed, scales(seed)), "dragon"),
    DRAGON_HEAD(Size.GREAT, "The Dragon's Head", "Nobody ever found the rest of it", 6, 50, seed -> Idols.dragonHead(seed, scales(seed)).sized(2.4), "dragon"),
    TORTOISE(Size.GREAT, "The Island Tortoise", "It carries a temple, and has not set it down", 6, 66, Idols::tortoise),
    PHOENIX(Size.GREAT, "The Stone Phoenix", "Its wings are still warm at noon", 7, 72, Idols::phoenix),
    SKULL(Size.GREAT, "Skull Mountain", "What lies behind the teeth was never carried off", 14, 90, Crags::skull, "mountain"),
    KING(Size.GREAT, "The Sleeping King", "A mountain that shut its eyes", 14, 90, Crags::king, "mountain"),
    LAUGH(Size.GREAT, "The Laughing Mountain", "Walk in over its tongue", 14, 90, Crags::laugh, "mountain"),
    LION(Size.GREAT, "The Guardian Lion", "It has not blinked at a ship yet", 6, 48, Beasts::lion),
    SERPENT(Size.SHORE, "The Serpent Ashore", "It dives into the hills as if they were waves", 8, 90, Beasts::serpent),
    GIANT(Size.GREAT, "The Kneeling Giant", "He leaned on his sword to rest", 7, 42, Beasts::giant),
    BONES(Size.GREAT, "The Leviathan's Bones", "The sea was higher then", 7, 102, Beasts::bones),
    HAND(Size.GREAT, "The Hand from Below", "It is still reaching", 7, 34, Beasts::hand),
    KIRIN(Size.GREAT, "The Kirin", "Where it steps, nothing has ever been harmed", 5, 36, Finds::kirin),
    FEET(Size.GREAT, "The Fallen King", "His feet stayed where his orders put them", 6, 66, Relics::feet),
    ANCHOR(Size.SHORE, "The Giants' Anchor", "The ship it held was never seen", 6, 70, Relics::anchor),
    WINDMILL(Size.SHORE, "The Old Windmill", "It turns for whoever lies awake", 4, 24, Finds::windmill),
    CHAPEL(Size.SHORE, "The Chapel by the Sea", "They prayed for those who had not come home", 4, 38, Finds::chapel),
    TREEHOUSE(Size.GREAT, "The House in the Tree", "The kettle is where they left it", 6, 38, Finds::treehouse),
    CIRCLE(Size.GREAT, "The Standing Stones", "Twelve of them, and one gate", 5, 48, Relics::circle),
    WATCHERS(Size.SHORE, "The Watchers", "They all look out to sea", 5, 44, Relics::watchers),
    BLADE(Size.GREAT, "The Giant's Blade", "Nobody has pulled it out. Many have tried", 6, 34, Relics::blade),
    GRAVES(Size.SMALL, "The Nameless Graves", "Somebody still brings flowers", 4, 30, Relics::graves),
    STONE(Size.SMALL, "The Inscribed Stone", "One word, and nobody left who can say it", 4, 12, Relics::stone),
    CAMP(Size.SMALL, "The Cold Camp", "They left in a hurry", 3, 14, Relics::camp),
    SUNSTONE(Size.SMALL, "The Sun's Stone", "It laughs at whoever comes tired", 4, 26, Finds::sunstone),
    LIONSTONE(Size.SMALL, "The Stone Lion", "Pat its paw for a fair wind", 3, 12, Finds::lionstone),
    TABLET(Size.SMALL, "The Tortoise Tablet", "A slow way to carry a message", 4, 26, Finds::tablet),
    SHRINE(Size.SMALL, "The Wayside Shrine", "Leave something, take something", 3, 20, Finds::shrine),
    OBELISK(Size.GREAT, "The Gilded Needle", "Its shadow told the hours", 4, 48, Finds::obelisk),
    WELL(Size.SMALL, "The Old Well", "Listen, before you climb down", 3, 22, Finds::well),
    CAGE(Size.SMALL, "The Hanging Cage", "The board beside it says why", 3, 10, Finds::cage),
    CAVE(Size.GREAT, "The Smugglers' Den", "Nobody was ever to find it", 6, 40, Finds::cave),
    VAULT_SUN(Size.VAULT, "The Vault of the Sun", "Two kings sit before it. One has lost his head", 10, 99, Vaults::sun),
    VAULT_DRAGON(Size.VAULT, "The Vault of the Dragon", "The way in is over its tongue", 10, 99, Vaults::dragon),
    VAULT_DEEP(Size.VAULT, "The Vault of the Deep", "It sat down on the door, and it has not moved since", 10, 99, Vaults::deep),
    BURNT_VILLAGE(Size.HAMLET, "The Burnt Village", "The bread was still in the oven", 7, 60, seed -> Hamlet.of(Hamlet.End.FIRE, seed)),
    SHELLED_VILLAGE(Size.HAMLET, "The Shelled Village", "Nine guns, and nobody left to ask why", 7, 60, seed -> Hamlet.of(Hamlet.End.GUNS, seed)),
    FOREST_VILLAGE(Size.HAMLET, "The Village the Forest Took", "The trees moved in when the people moved out", 7, 60, seed -> Hamlet.of(Hamlet.End.FOREST, seed)),
    EMPTY_VILLAGE(Size.HAMLET, "The Empty Village", "The tables are still laid", 7, 60, seed -> Hamlet.of(Hamlet.End.LEFT, seed));

    /**
     * GREAT and SHORE (the same, but looked for close to the sea) are seen from a ship and face it, one to an island; a SMALL one lies
     * somewhere else on it, on some islands. A VAULT is a great one with halls under it (ruin/VaultPlan), sealed, and only some islands have one. A HAMLET is a ruined village
         * (ruin/Hamlet): an island may have one beside its great and its small find.
     */
    public enum Size {
        GREAT, SHORE, SMALL, VAULT, HAMLET
    }

    public final Size size;
    /** Its name on the screen, and the line under it. */
    public final String label;
    public final String said;
    /** How much its ground may rise and fall (blocks). */
    public final int rise;
    /** How wide it is, about (blocks): the widest are placed first. */
    public final int wide;
    /** Of those of one kin an island has only one. */
    public final String kin;
    private final LongFunction<Sculpture> make;

    Find(Size size, String label, String said, int rise, int wide, LongFunction<Sculpture> make) {
        this(size, label, said, rise, wide, make, "");
    }

    Find(Size size, String label, String said, int rise, int wide, LongFunction<Sculpture> make, String kin) {
        this.size = size;
        this.label = label;
        this.said = said;
        this.rise = rise;
        this.wide = wide;
        this.make = make;
        this.kin = kin;
    }

    /** What its dragon's scales are cut from. */
    private static Stone scales(long seed) {
        double k = Grain.at(seed, 9, 9, 1);
        return k < 0.45 ? Stone.SEA : k < 0.75 ? Stone.DARK : Stone.PALE;
    }

    public Sculpture make(long seed) {
        return this.make.apply(seed);
    }

    /** How deep under its ground anything of it lies (blocks, the least level). */
    public static final int DEEP = -16;

    public int deep() {
        return this.vault() ? VaultPlan.BOTTOM : DEEP;
    }

    /** As it is set into the world: a vault, that no tool marks, in gold; any other in what only looks like it. */
    public Carving carve(long seed) {
        Carving c = Carving.of(this.make(seed), this.deep(), this.visited());
        return this.vault() ? c : c.plain();
    }

    /** A vault as it is set into the world once its trials have been dealt anew by {@code roll} (vault/VaultState). */
    public Carving carve(long seed, long roll) {
        return Carving.of(Vaults.whole(this.look(), seed, roll), this.deep(), this.visited());
    }

    /** Whether people went there often enough to leave a path. */
    public boolean visited() {
        return switch (this) {
            case TEMPLE, STEPS, TOWER, GATE, LIGHTHOUSE, AVENUE, WORDS, SUN, DRAGON, SKULL, LAUGH, LION, KIRIN, WINDMILL, CHAPEL, TREEHOUSE, CIRCLE, GRAVES, SHRINE, WELL -> true;
            default -> this.vault() || this.hamlet();
        };
    }

    /** Whether it is one of the vaults, and which look it has (0 the sun's, 1 the dragon's, 2 the deep's; -1 none). */
    public boolean vault() {
        return this.size == Size.VAULT;
    }

    public int look() {
        return this.vault() ? this.ordinal() - VAULT_SUN.ordinal() : -1;
    }

    public boolean great() {
        return this.size != Size.SMALL && this.size != Size.HAMLET;
    }

    /** Seen from afar, as the great ones are: all but the small ones. */
    public boolean large() {
        return this.size != Size.SMALL;
    }

    public boolean hamlet() {
        return this.size == Size.HAMLET;
    }

    /** Whether words of the old tongue are cut in it. */
    public boolean inscribed() {
        return this == WORDS || this == STONE || this == TABLET;
    }

    /** Its name in a command, and in what is saved. */
    public String key() {
        return this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The find of that key, or null. */
    public static Find of(String key) {
        for (Find f : values()) {
            if (f.key().equals(key)) {
                return f;
            }
        }
        return null;
    }
}
