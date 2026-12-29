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
package com.hexhaki.piece;

import com.hexhaki.HexHaki;
import com.hexhaki.piece.ito.StringKnight;
import com.hexhaki.piece.npc.SeaFighter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 2.1.1: HexPiece's entities: the pirate and the marine (one class, its side by its type), a player's size, monsters (so a patrol goes
 * when no one is near). They come in patrols ({@code SeaSpawner}) and by command, never from the world's own spawning.
 */
public final class PieceEntities {
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, HexPiece.MODID);
    public static final RegistryObject<EntityType<SeaFighter>> PIRATE = ENTITIES.register("pirate", () -> EntityType.Builder.<SeaFighter>m_20704_(
        SeaFighter::new, MobCategory.MONSTER).m_20699_(0.6F, 1.8F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("pirate").toString()));
    /** A warlord (npc/Warlord), a player's size grown by which of them he is; brought by server/WarlordServer, never by the world. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.Warlord>> WARLORD = ENTITIES.register("warlord", () -> EntityType.Builder
        .<com.hexhaki.piece.npc.Warlord>m_20704_(com.hexhaki.piece.npc.Warlord::new, MobCategory.MISC).m_20699_(0.6F, 1.8F).m_20702_(10)
        .m_20717_(1).m_20719_().m_20712_(HexHaki.id("warlord").toString()));
    public static final RegistryObject<EntityType<SeaFighter>> MARINE = ENTITIES.register("marine", () -> EntityType.Builder.<SeaFighter>m_20704_(
        SeaFighter::new, MobCategory.MONSTER).m_20699_(0.6F, 1.8F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("marine").toString()));
    /** 4.1.9 (the owner: "new civilian mob (like humans in hexghoul)"): a townsperson (npc/Civilian), a player's size. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.Civilian>> CIVILIAN = ENTITIES.register("civilian", () ->
        EntityType.Builder.<com.hexhaki.piece.npc.Civilian>m_20704_(com.hexhaki.piece.npc.Civilian::new, MobCategory.CREATURE)
            .m_20699_(0.6F, 1.8F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("civilian").toString()));
    /** 4.2.0 (the owner: "being able to teach your kid this and that"): a player's child (npc/Child), drawn as big as it has grown. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.Child>> CHILD = ENTITIES.register("child", () ->
        EntityType.Builder.<com.hexhaki.piece.npc.Child>m_20704_(com.hexhaki.piece.npc.Child::new, MobCategory.CREATURE)
            .m_20699_(0.6F, 1.5F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("child").toString()));
    /**
     * 5.4.6 (the owner: "Delete entirely the old Lord of the coast and add this one", then "heres a bunch of new sea beasts"): the giant
     * sea beasts (npc/SeaBeast, beast/BeastKind): the Lord of the Coast (keeping the owner's id hexhaki:lordofthecoast), the Sea Cow, the
     * Sea Lion and the Sea Zebra, the owner's GeckoLib models drawn round their chests' boxes (their bodies are their parts:
     * npc/SeaBeastPart); water creatures the world never spawns by itself (server/SeaBeastServer brings them).
     */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.SeaBeast>> LORD = beast(com.hexhaki.piece.beast.BeastKind.LORD);
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.SeaBeast>> SEA_COW = beast(com.hexhaki.piece.beast.BeastKind.SEA_COW);
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.SeaBeast>> SEA_LION = beast(com.hexhaki.piece.beast.BeastKind.SEA_LION);
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.SeaBeast>> SEA_ZEBRA = beast(com.hexhaki.piece.beast.BeastKind.SEA_ZEBRA);

    /**
     * The owner's legendary bosses (2026-12-10; server/BossServer brings them, never the world): the Kraken (its box its mantle's, its
     * body the owner's model round it), its eight tentacles (each a tall column of the sea), Pyrrhax the Red Dragon.
     */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.Kraken>> KRAKEN = ENTITIES.register("kraken",
        () -> EntityType.Builder.<com.hexhaki.piece.npc.Kraken>m_20704_(com.hexhaki.piece.npc.Kraken::new, MobCategory.MISC)
            .m_20699_(9.0F, 6.0F).m_20702_(16).m_20717_(1).m_20719_().m_20712_(HexHaki.id("kraken").toString()));
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.KrakenTentacle>> KRAKEN_TENTACLE = ENTITIES.register("kraken_tentacle",
        () -> EntityType.Builder.<com.hexhaki.piece.npc.KrakenTentacle>m_20704_(com.hexhaki.piece.npc.KrakenTentacle::new, MobCategory.MISC)
            .m_20699_(2.6F, 12.0F).m_20702_(16).m_20717_(1).m_20719_().m_20712_(HexHaki.id("kraken_tentacle").toString()));
    /** 5.6.7: the Kraken's bubbles (npc/KrakenBubble). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.KrakenBubble>> KRAKEN_BUBBLE = ENTITIES.register("kraken_bubble",
        () -> EntityType.Builder.<com.hexhaki.piece.npc.KrakenBubble>m_20704_(com.hexhaki.piece.npc.KrakenBubble::new, MobCategory.MISC)
            .m_20699_(2.0F, 2.0F).m_20702_(10).m_20717_(2).m_20719_().m_20712_(HexHaki.id("kraken_bubble").toString()));
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.RedDragon>> RED_DRAGON = ENTITIES.register("red_dragon",
        () -> EntityType.Builder.<com.hexhaki.piece.npc.RedDragon>m_20704_(com.hexhaki.piece.npc.RedDragon::new, MobCategory.MISC)
            .m_20699_(8.0F, 7.0F).m_20702_(16).m_20717_(1).m_20719_().m_20712_(HexHaki.id("red_dragon").toString()));
    /** 6.5.9: Pyrrhax's charged fireball as a body to strike (npc/ChargedFireball): as big as the fireball, never spawned by the world. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.ChargedFireball>> CHARGED_FIREBALL = ENTITIES.register(
        "charged_fireball", () -> EntityType.Builder.<com.hexhaki.piece.npc.ChargedFireball>m_20704_(com.hexhaki.piece.npc.ChargedFireball::new,
            MobCategory.MISC).m_20699_(1.2F, 1.2F).m_20702_(10).m_20717_(1).m_20719_().m_20712_(HexHaki.id("charged_fireball").toString()));

    static RegistryObject<EntityType<com.hexhaki.piece.npc.SeaBeast>> beast(com.hexhaki.piece.beast.BeastKind kind) {
        return ENTITIES.register(kind.id, () -> EntityType.Builder.<com.hexhaki.piece.npc.SeaBeast>m_20704_(
            (type, level) -> new com.hexhaki.piece.npc.SeaBeast(type, level, kind), MobCategory.WATER_CREATURE)
            .m_20699_(kind.boxWidth(), kind.boxHeight()).m_20702_(16).m_20717_(1).m_20712_(HexHaki.id(kind.id).toString()));
    }
    /** 3.4.2: the Ito fruit's Black Knight, a clone woven of string (ito/StringKnight): a player's size, never spawned by the world. */
    public static final RegistryObject<EntityType<StringKnight>> KNIGHT = ENTITIES.register("black_knight", () -> EntityType.Builder.<StringKnight>m_20704_(
        StringKnight::new, MobCategory.CREATURE).m_20699_(0.6F, 1.8F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("black_knight").toString()));
    /** 5.3.7: a Soul-Soul eater's Block Homie (soru/BlockHomie): a block given a soul, on legs; never spawned by the world. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.soru.BlockHomie>> BLOCK_HOMIE = ENTITIES.register("block_homie", () ->
        EntityType.Builder.<com.hexhaki.piece.soru.BlockHomie>m_20704_(com.hexhaki.piece.soru.BlockHomie::new, MobCategory.CREATURE)
            .m_20699_(0.9F, 1.3F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("block_homie").toString()));
    /** 3.4.2: the Horo fruit's body left behind during Astral Projection (horo/AstralBody): struck, its owner is. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.horo.AstralBody>> ASTRAL_BODY = ENTITIES.register("astral_body", () ->
        EntityType.Builder.<com.hexhaki.piece.horo.AstralBody>m_20704_(com.hexhaki.piece.horo.AstralBody::new, MobCategory.CREATURE)
            .m_20699_(0.6F, 1.8F).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id("astral_body").toString()));

    /**
     * 4.9.5 (the owner's fleet, section 30): the pirates' Vermilion Wyrm and the Marines' G-8 Breakwater (fleet/FleetShip, the pack's
     * GeckoLib models): a small box at her origin (her solids are her type's, fleet/Decks), seen from far, never summoned by the world.
     */
    public static final java.util.Map<String, RegistryObject<EntityType<com.hexhaki.piece.fleet.FleetShip>>> FLEET =
        new java.util.LinkedHashMap<>();

    static {
        // 5.0.1: every ship of the owner's pack (fleet/ShipTypes.IDS, from the jar's index): a new one is in the game with her files alone
        for (String ship : com.hexhaki.piece.fleet.ShipTypes.IDS) {
            FLEET.put(ship, ENTITIES.register(ship, () -> EntityType.Builder.<com.hexhaki.piece.fleet.FleetShip>m_20704_(
                (type, level) -> new com.hexhaki.piece.fleet.FleetShip(type, level, ship), MobCategory.MISC).m_20699_(1.0F, 1.0F)
                .m_20702_(20).m_20717_(20).m_20719_().m_20712_(HexHaki.id(ship).toString())));
        }
    }
    /** 4.9.5: a ship gun's shot (fleet/FleetShot). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.fleet.FleetShot>> FLEET_SHOT = ENTITIES.register("fleet_shot",
        () -> EntityType.Builder.<com.hexhaki.piece.fleet.FleetShot>m_20704_(com.hexhaki.piece.fleet.FleetShot::new, MobCategory.MISC)
            .m_20699_(0.4F, 0.4F).m_20702_(10).m_20717_(2).m_20719_().m_20712_(HexHaki.id("fleet_shot").toString()));
    /** 5.4.3: a sunk ship's chest of provisions afloat (fleet/FloatingCrate), and the crate spear on its line (fleet/CrateHook). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.fleet.FloatingCrate>> FLEET_CRATE = ENTITIES.register("fleet_crate",
        () -> EntityType.Builder.<com.hexhaki.piece.fleet.FloatingCrate>m_20704_(com.hexhaki.piece.fleet.FloatingCrate::new, MobCategory.MISC)
            .m_20699_(0.875F, 0.875F).m_20702_(8).m_20717_(2).m_20719_().m_20712_(HexHaki.id("fleet_crate").toString()));
    public static final RegistryObject<EntityType<com.hexhaki.piece.fleet.CrateHook>> FLEET_CRATE_HOOK = ENTITIES.register(
        "fleet_crate_hook", () -> EntityType.Builder.<com.hexhaki.piece.fleet.CrateHook>m_20704_(com.hexhaki.piece.fleet.CrateHook::new,
            MobCategory.MISC).m_20699_(0.25F, 0.25F).m_20702_(8).m_20717_(1).m_20719_().m_20712_(HexHaki.id("fleet_crate_hook").toString()));

    /** 6.0.8: a whirlpool on the open sea (fleet/Whirlpool); seen from far off, its age sent once a second. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.fleet.Whirlpool>> WHIRLPOOL = ENTITIES.register("whirlpool",
        () -> EntityType.Builder.<com.hexhaki.piece.fleet.Whirlpool>m_20704_(com.hexhaki.piece.fleet.Whirlpool::new, MobCategory.MISC)
            .m_20699_(1.0F, 0.5F).m_20702_(12).m_20717_(20).m_20719_().m_20712_(HexHaki.id("whirlpool").toString()));

    /** 5.4.9: the boarding hook on its rope (fleet/BoardingHook). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.fleet.BoardingHook>> FLEET_BOARDING_HOOK = ENTITIES.register(
        "fleet_boarding_hook", () -> EntityType.Builder.<com.hexhaki.piece.fleet.BoardingHook>m_20704_(com.hexhaki.piece.fleet.BoardingHook::new,
            MobCategory.MISC).m_20699_(0.25F, 0.25F).m_20702_(8).m_20717_(1).m_20719_().m_20712_(HexHaki.id("fleet_boarding_hook").toString()));

    /** 5.4.4: the chest under a treasure map's X, holding the world's one of a devil fruit (treasure/BuriedChest). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.treasure.BuriedChest>> BURIED_CHEST = ENTITIES.register("buried_chest",
        () -> EntityType.Builder.<com.hexhaki.piece.treasure.BuriedChest>m_20704_(com.hexhaki.piece.treasure.BuriedChest::new, MobCategory.MISC)
            .m_20699_(0.875F, 0.875F).m_20702_(6).m_20717_(20).m_20719_().m_20712_(HexHaki.id("buried_chest").toString()));

    /** The flag someone raised over an island (siege/IslandFlag). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.siege.IslandFlag>> ISLAND_FLAG = ENTITIES.register("island_flag",
        () -> EntityType.Builder.<com.hexhaki.piece.siege.IslandFlag>m_20704_(com.hexhaki.piece.siege.IslandFlag::new, MobCategory.MISC)
            .m_20699_(0.9F, 7.4F).m_20702_(12).m_20717_(10).m_20719_().m_20712_(HexHaki.id("island_flag").toString()));

    /** What moves in the vaults of the old world (vault/VaultPiece), and what waits at the bottom of them (npc/Guardian). */
    public static final RegistryObject<EntityType<com.hexhaki.piece.vault.VaultPiece>> VAULT_PIECE = ENTITIES.register("vault_piece",
        () -> EntityType.Builder.<com.hexhaki.piece.vault.VaultPiece>m_20704_(com.hexhaki.piece.vault.VaultPiece::new, MobCategory.MISC)
            .m_20699_(1.0F, 1.0F).m_20702_(6).m_20717_(20).m_20719_().m_20712_(HexHaki.id("vault_piece").toString()));
    /** The quest board of a town (town/QuestBoard): solid and never saved. */
    public static final RegistryObject<EntityType<com.hexhaki.piece.town.QuestBoard>> QUEST_BOARD = ENTITIES.register("quest_board",
        () -> EntityType.Builder.<com.hexhaki.piece.town.QuestBoard>m_20704_(com.hexhaki.piece.town.QuestBoard::new, MobCategory.MISC)
            .m_20699_(3.0F, 3.2F).m_20702_(6).m_20717_(20).m_20719_().m_20712_(HexHaki.id("quest_board").toString()));
    public static final RegistryObject<EntityType<com.hexhaki.piece.npc.Guardian>> VAULT_GUARDIAN = ENTITIES.register("vault_guardian",
        () -> EntityType.Builder.<com.hexhaki.piece.npc.Guardian>m_20704_(com.hexhaki.piece.npc.Guardian::new, MobCategory.MISC)
            .m_20699_(4.2F, 9.4F).m_20702_(8).m_20717_(1).m_20719_().m_20712_(HexHaki.id("vault_guardian").toString()));

    private PieceEntities() {
    }

    /**
     * 6.1.9: HexPiece's wildlife (wild/WildKind): the land's (wild/WildAnimal, creatures) and the sea's (wild/WildFish, water
     * creatures), each its own type and id; the sea's spawned by the world where their biomes are
     * (data/hexhaki/forge/biome_modifier/wild_*), the land's by server/WildServer (data/hexhaki/tags/worldgen/biome/home).
     */
    public static final java.util.Map<com.hexhaki.piece.wild.WildKind, RegistryObject<EntityType<com.hexhaki.piece.wild.WildAnimal>>> WILD =
        new java.util.EnumMap<>(com.hexhaki.piece.wild.WildKind.class);
    public static final java.util.Map<com.hexhaki.piece.wild.WildKind, RegistryObject<EntityType<com.hexhaki.piece.wild.WildFish>>> WILD_FISH =
        new java.util.EnumMap<>(com.hexhaki.piece.wild.WildKind.class);

    static {
        for (com.hexhaki.piece.wild.WildKind kind : com.hexhaki.piece.wild.WildKind.values()) {
            if (kind.sea) {
                WILD_FISH.put(kind, ENTITIES.register(kind.id, () -> EntityType.Builder.<com.hexhaki.piece.wild.WildFish>m_20704_(
                    (type, level) -> new com.hexhaki.piece.wild.WildFish(type, level, kind), MobCategory.WATER_CREATURE)
                    .m_20699_(kind.width, kind.height).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id(kind.id).toString())));
            } else {
                WILD.put(kind, ENTITIES.register(kind.id, () -> EntityType.Builder.<com.hexhaki.piece.wild.WildAnimal>m_20704_(
                    (type, level) -> new com.hexhaki.piece.wild.WildAnimal(type, level, kind), MobCategory.CREATURE)
                    .m_20699_(kind.width, kind.height).m_20702_(10).m_20717_(2).m_20712_(HexHaki.id(kind.id).toString())));
            }
        }
    }

    static void register(IEventBus modBus) {
        ENTITIES.register(modBus);
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Attributes {
        private Attributes() {
        }

        @SubscribeEvent
        public static void attributes(EntityAttributeCreationEvent event) {
            event.put(PIRATE.get(), SeaFighter.attributes().m_22265_());
            event.put(MARINE.get(), SeaFighter.attributes().m_22265_());
            event.put(WARLORD.get(), com.hexhaki.piece.npc.Warlord.attributes().m_22265_());
            event.put(VAULT_GUARDIAN.get(), com.hexhaki.piece.npc.Guardian.attributes().m_22265_());
            event.put(CIVILIAN.get(), com.hexhaki.piece.npc.Civilian.attributes().m_22265_());
            event.put(CHILD.get(), com.hexhaki.piece.npc.Child.attributes().m_22265_());
            event.put(KNIGHT.get(), StringKnight.attributes().m_22265_());
            event.put(BLOCK_HOMIE.get(), com.hexhaki.piece.soru.BlockHomie.attributes().m_22265_());
            event.put(ASTRAL_BODY.get(), com.hexhaki.piece.horo.AstralBody.attributes().m_22265_());
            event.put(LORD.get(), com.hexhaki.piece.npc.SeaBeast.attributes(com.hexhaki.piece.beast.BeastKind.LORD).m_22265_());
            event.put(SEA_COW.get(), com.hexhaki.piece.npc.SeaBeast.attributes(com.hexhaki.piece.beast.BeastKind.SEA_COW).m_22265_());
            event.put(SEA_LION.get(), com.hexhaki.piece.npc.SeaBeast.attributes(com.hexhaki.piece.beast.BeastKind.SEA_LION).m_22265_());
            event.put(SEA_ZEBRA.get(), com.hexhaki.piece.npc.SeaBeast.attributes(com.hexhaki.piece.beast.BeastKind.SEA_ZEBRA).m_22265_());
            event.put(KRAKEN.get(), com.hexhaki.piece.npc.Kraken.attributes().m_22265_());
            event.put(KRAKEN_TENTACLE.get(), com.hexhaki.piece.npc.KrakenTentacle.attributes().m_22265_());
            event.put(RED_DRAGON.get(), com.hexhaki.piece.npc.RedDragon.attributes().m_22265_());
            event.put(CHARGED_FIREBALL.get(), com.hexhaki.piece.npc.ChargedFireball.attributes().m_22265_());
            for (com.hexhaki.piece.wild.WildKind kind : com.hexhaki.piece.wild.WildKind.values()) {
                event.put(kind.sea ? WILD_FISH.get(kind).get() : WILD.get(kind).get(), com.hexhaki.piece.wild.WildAnimal.attributes(kind).m_22265_());
            }
        }
    }
}
