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

import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.KatanaItem;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * 2.1.4: HexPiece's items: the 25 katanas ({@code hexhaki:katana_<key>}, in the poster's order) and their own creative tab,
 * "HexPiece Katanas", the grades from the lowest to the Supreme. The clothing (HexB1tDev's Grand Fleet) in its own tab, "HexPiece
 * Armor".
 */
public final class PieceItems {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HexPiece.MODID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.f_279569_, HexPiece.MODID);
    public static final Map<Katana, RegistryObject<Item>> KATANAS = new EnumMap<>(Katana.class);
    /**
     * HexB1tDev's Grand Fleet: 30 outfits, each a chest, legs and feet piece ({@code hexhaki:sl_<outfit>_<slot>}, armor/GrandFleet), in the
     * pack's order, outfit by outfit.
     */
    public static final Map<String, RegistryObject<Item>> GRAND_FLEET = new java.util.LinkedHashMap<>();
    /** 4.2.6: the Love Kibble ({@code hexhaki:love_kibble}): admin only, in no creative tab (family/KibbleRules). */
    public static final RegistryObject<Item> LOVE_KIBBLE = ITEMS.register(com.hexhaki.piece.family.KibbleRules.ITEM,
        com.hexhaki.piece.family.KibbleItem::new);
    /** Hexes lying on the ground or in a chest ({@code hexhaki:hexes}, hexes/HexItem): a right click puts them into the purse. */
    public static final RegistryObject<Item> HEXES = ITEMS.register(com.hexhaki.piece.hexes.HexItem.ID, com.hexhaki.piece.hexes.HexItem::new);
    /** 4.5.2: a pirate's wanted poster, brought by a seagull (server/BountyPosters): in no creative tab. */
    public static final RegistryObject<Item> WANTED_POSTER = ITEMS.register(com.hexhaki.piece.wanted.WantedPosterItem.ITEM,
        com.hexhaki.piece.wanted.WantedPosterItem::new);
    /**
     * 6.4.3: HexB1tDev's Sea Living items ({@code hexhaki:sl_<id>}, cooking/SeafoodItem: the foods and the kitchen's and tailor's materials;
     * the Grand Fleet's pieces are clothing, armor/GrandFleet) in the cookbook's order, and the cookbook (cooking/CookbookItem).
     */
    public static final Map<String, RegistryObject<Item>> SEAFOOD = new java.util.LinkedHashMap<>();

    static {
        for (com.hexhaki.piece.cooking.Seafood.Food food : com.hexhaki.piece.cooking.Seafood.all()) {
            SEAFOOD.put(food.id(), ITEMS.register(food.id(), () -> new com.hexhaki.piece.cooking.SeafoodItem(food)));
        }
    }

    /** The fruit of a ship's trees ({@code hexhaki:orchard_<fruit>}; fleet/Orchard, its icons HexB1tDev's): a small meal each. */
    public static final Map<String, RegistryObject<Item>> ORCHARD = new java.util.LinkedHashMap<>();

    static {
        for (String fruit : com.hexhaki.piece.fleet.Orchard.fruits()) {
            ORCHARD.put(fruit, ITEMS.register(com.hexhaki.piece.fleet.Orchard.item(fruit), () -> new Item(new Item.Properties().m_41489_(
                new net.minecraft.world.food.FoodProperties.Builder().m_38760_(com.hexhaki.piece.fleet.Orchard.HUNGER)
                    .m_38758_(com.hexhaki.piece.fleet.Orchard.SATURATION).m_38767_()))));
        }
    }

    /** The item of a tree's {@code fruit}, or null if there is none of that name. */
    public static Item fruit(String fruit) {
        RegistryObject<Item> item = ORCHARD.get(fruit);
        return item == null ? null : item.get();
    }

    public static final RegistryObject<Item> COOKBOOK = ITEMS.register(com.hexhaki.piece.cooking.CookbookItem.ID,
        com.hexhaki.piece.cooking.CookbookItem::new);
    /** 4.9.5: the fleet: each ship as one carries her ({@code hexhaki:fleet_<ship>}, fleet/FleetItem), launched on open water. */
    public static final Map<String, RegistryObject<Item>> FLEET_DEEDS = new java.util.LinkedHashMap<>();

    static {
        // 5.0.1: one for every ship of the pack (fleet/ShipTypes.IDS)
        for (String ship : com.hexhaki.piece.fleet.ShipTypes.IDS) {
            FLEET_DEEDS.put(ship, ITEMS.register("fleet_" + ship,
                () -> new com.hexhaki.piece.fleet.FleetItem(ship, () -> PieceEntities.FLEET.get(ship).get())));
        }
    }
    /** 7.1.9: the parts a ship is built from (fleet/ShipParts; hexhaki:ship_&lt;part&gt;), in the list's order. */
    public static final Map<String, RegistryObject<Item>> SHIP_PARTS = new java.util.LinkedHashMap<>();

    static {
        for (com.hexhaki.piece.fleet.ShipParts.Made part : com.hexhaki.piece.fleet.ShipParts.parts()) {
            SHIP_PARTS.put(part.id(), ITEMS.register(part.id(), () -> new com.hexhaki.piece.fleet.ShipPartItem(part)));
        }
    }
    /** 5.0.4: the shipwright's hammer (fleet/ShipwrightHammerItem): her fittings, hull, rig and look, from a menu. */
    public static final RegistryObject<Item> SHIPWRIGHT_HAMMER = ITEMS.register("shipwright_hammer",
        com.hexhaki.piece.fleet.ShipwrightHammerItem::new);
    /** 5.1.8: a ship's gun's ammunition (fleet/CannonballItem): loaded by right-clicking the gun with it. */
    public static final RegistryObject<Item> CANNONBALL = ITEMS.register(com.hexhaki.piece.fleet.CannonballItem.ID,
        com.hexhaki.piece.fleet.CannonballItem::new);
    /** 5.4.3: a sunk ship's chest of provisions (fleet/ShipCrateItem) and the crate spear that brings it in (fleet/CrateSpearItem). */
    public static final RegistryObject<Item> SHIP_CRATE = ITEMS.register(com.hexhaki.piece.fleet.ShipCrateItem.ID,
        com.hexhaki.piece.fleet.ShipCrateItem::new);
    public static final RegistryObject<Item> CRATE_SPEAR = ITEMS.register(com.hexhaki.piece.fleet.CrateSpearItem.ID,
        com.hexhaki.piece.fleet.CrateSpearItem::new);
    /** 5.4.9: the boarding hook (fleet/BoardingHookItem): thrown at a ship, it draws one up over her rail onto her deck. */
    public static final RegistryObject<Item> BOARDING_HOOK = ITEMS.register(com.hexhaki.piece.fleet.BoardingHookItem.ID,
        com.hexhaki.piece.fleet.BoardingHookItem::new);
    /** 5.4.4: the treasure maps, one a rank (treasure/TreasureMapItem; hexhaki:treasure_map_&lt;rank&gt;, common to mythical). */
    public static final java.util.List<RegistryObject<Item>> TREASURE_MAPS = new java.util.ArrayList<>();

    static {
        for (int rank = 0; rank < com.hexhaki.piece.treasure.TreasureMapItem.IDS.length; rank++) {
            int r = rank;
            TREASURE_MAPS.add(ITEMS.register(com.hexhaki.piece.treasure.TreasureMapItem.IDS[r],
                () -> new com.hexhaki.piece.treasure.TreasureMapItem(r)));
        }
    }
    /** 6.9.0: the Magical Root (treasure/MagicalRootItem): eaten, it tears the Devil Fruit out of its eater. */
    public static final RegistryObject<Item> MAGICAL_ROOT = ITEMS.register(com.hexhaki.piece.treasure.MagicalRootItem.ID,
        com.hexhaki.piece.treasure.MagicalRootItem::new);
    /** The relics that open the vaults of the old world (vault/Relic). */
    public static final Map<com.hexhaki.piece.vault.Relic, RegistryObject<Item>> RELICS = new EnumMap<>(com.hexhaki.piece.vault.Relic.class);

    static {
        for (com.hexhaki.piece.vault.Relic relic : com.hexhaki.piece.vault.Relic.values()) {
            RELICS.put(relic, ITEMS.register("relic_" + relic.id, () -> new com.hexhaki.piece.vault.RelicItem(relic)));
        }
    }

    /** The sea's jewelry (jewel/Jewel; hexhaki:jewel_&lt;name&gt;). */
    public static final Map<com.hexhaki.piece.jewel.Jewel, RegistryObject<Item>> JEWELS = new EnumMap<>(com.hexhaki.piece.jewel.Jewel.class);

    static {
        for (com.hexhaki.piece.jewel.Jewel jewel : com.hexhaki.piece.jewel.Jewel.values()) {
            JEWELS.put(jewel, ITEMS.register(jewel.item, () -> new com.hexhaki.piece.jewel.JewelItem(jewel)));
        }
    }

    /** The ten named treasures (jewel/Trove; hexhaki:trove_&lt;key&gt;). */
    public static final Map<com.hexhaki.piece.jewel.Trove, RegistryObject<Item>> TROVES = new EnumMap<>(com.hexhaki.piece.jewel.Trove.class);

    static {
        for (com.hexhaki.piece.jewel.Trove trove : com.hexhaki.piece.jewel.Trove.values()) {
            TROVES.put(trove, ITEMS.register(trove.item, () -> new com.hexhaki.piece.jewel.TroveItem(trove)));
        }
    }

    /** 5.1.1: the fittings as kits one carries aboard and fits (fleet/FittingKitItem; hexhaki:&lt;kind&gt;). */
    public static final Map<String, RegistryObject<Item>> KIT_ITEMS = new java.util.LinkedHashMap<>();

    static {
        for (String kind : com.hexhaki.piece.fleet.Shipwright.KITS) {
            KIT_ITEMS.put(kind, ITEMS.register(kind, () -> new com.hexhaki.piece.fleet.FittingKitItem(kind)));
        }
    }
    /** 5.1.5: the cabin collection, a piece each (fleet/FurnitureItem; hexhaki:&lt;piece&gt;), in the catalogue's order. */
    public static final Map<String, RegistryObject<Item>> FURNITURE = new java.util.LinkedHashMap<>();

    static {
        for (String piece : com.hexhaki.piece.fleet.Dockyard.ids()) {
            FURNITURE.put(piece, ITEMS.register(piece, () -> new com.hexhaki.piece.fleet.FurnitureItem(piece)));
        }
    }

    /** 5.2.6: the figurehead carvings, one each (fleet/FigureheadItem; hexhaki:figurehead_&lt;carving&gt;), in the catalogue's order. */
    public static final Map<String, RegistryObject<Item>> FIGUREHEADS = new java.util.LinkedHashMap<>();

    static {
        for (String carving : com.hexhaki.piece.fleet.Figureheads.ids()) {
            FIGUREHEADS.put(carving, ITEMS.register(com.hexhaki.piece.fleet.Figureheads.ITEM_PREFIX + carving,
                () -> new com.hexhaki.piece.fleet.FigureheadItem(carving)));
        }
    }

    /** 5.2.6: a carving's item, or null. */
    public static Item figurehead(String carving) {
        RegistryObject<Item> item = FIGUREHEADS.get(carving);
        return item == null ? null : item.get();
    }

    /** 5.1.5: a piece's item, or null. */
    public static Item furniture(String piece) {
        RegistryObject<Item> item = FURNITURE.get(piece);
        return item == null ? null : item.get();
    }
    /** 3.8.8: the guns ({@code hexhaki:gun_<key>}). */
    public static final Map<com.hexhaki.piece.gun.Gun, RegistryObject<Item>> GUNS = new EnumMap<>(com.hexhaki.piece.gun.Gun.class);

    static {
        for (Katana katana : Katana.values()) {
            if (katana == Katana.NAPOLEON) {
                // 5.3.2: Napoleon is no blade of the poster's: the one living hat (sword/NapoleonItem), hexhaki:napoleon, never in the
                // creative tab (he is the Soru Soru no Mi's own: X calls him)
                KATANAS.put(katana, ITEMS.register("napoleon", com.hexhaki.piece.sword.NapoleonItem::new));
                continue;
            }
            KATANAS.put(katana, ITEMS.register("katana_" + katana.key(), () -> new KatanaItem(katana)));
        }
        for (com.hexhaki.piece.armor.GrandFleet.Piece piece : com.hexhaki.piece.armor.GrandFleet.pieces()) {
            GRAND_FLEET.put(piece.itemId(), ITEMS.register(piece.itemId(), () -> new com.hexhaki.piece.armor.GrandFleetItem(piece)));
        }
        for (com.hexhaki.piece.gun.Gun gun : com.hexhaki.piece.gun.Gun.values()) {
            GUNS.put(gun, ITEMS.register("gun_" + gun.key(), () -> new com.hexhaki.piece.gun.GunItem(gun)));
        }
    }

    /** What every gun fires ({@code hexhaki:bullet}, gun/BulletItem). */
    public static final RegistryObject<Item> BULLET = ITEMS.register(com.hexhaki.piece.gun.BulletItem.ID, com.hexhaki.piece.gun.BulletItem::new);

    /** What one fights with, then what one wears: the blades by rank, the guns and the cannons, then the Grand Fleet's clothing, outfit by outfit. */
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("katanas", () -> CreativeModeTab.builder()
        .withTabFactory(ArmsTab::new)
        .m_257941_(Component.m_237113_("HexPiece Weapons & Armor"))
        .m_257737_(() -> stack(Katana.OBSIDIAN_ECLIPSE))
        .m_257501_((parameters, output) -> {
            // the blades from the common ones to the mythical; Napoleon is the Soru Soru no Mi's own and in no tab
            for (int rank = 0; rank < 5; rank++) {
                for (Katana katana : Katana.values()) {
                    if (katana.rank() == rank && katana != Katana.NAPOLEON) {
                        output.m_246342_(stack(katana));
                    }
                }
            }
            for (com.hexhaki.piece.gun.Gun gun : com.hexhaki.piece.gun.Gun.values()) {
                output.m_246342_(new ItemStack(GUNS.get(gun).get(), 1)); // 3.8.8
            }
            output.m_246342_(new ItemStack(BULLET.get(), 1));
            output.m_246342_(new ItemStack(CRATE_SPEAR.get(), 1));
            for (RegistryObject<Item> cannon : PieceItems.ANCIENTS.values()) {
                output.m_246342_(new ItemStack(cannon.get(), 1));
            }
            for (RegistryObject<Item> piece : GRAND_FLEET.values()) {
                output.m_246342_(new ItemStack(piece.get(), 1));
            }
        })
        .m_257652_());

    /**
     * Every Devil Fruit and nothing else, by rank (FruitRanks: the Legendary ones, then the Mythical, the Nika fruit last), each named in
     * its rank's colour.
     */
    public static final RegistryObject<CreativeModeTab> FRUIT_TAB = TABS.register("fruits", () -> CreativeModeTab.builder()
        .m_257941_(Component.m_237113_("HexPiece Devil Fruits"))
        .m_257737_(() -> new ItemStack(com.hexhaki.fruit.Fruits.ITEM.get(com.hexhaki.fruit.Fruit.GURA).get(), 1))
        .m_257501_((parameters, output) -> {
            for (FruitRanks.Rank rank : FruitRanks.Rank.values()) {
                for (com.hexhaki.fruit.Fruit fruit : com.hexhaki.fruit.Fruit.values()) {
                    RegistryObject<Item> item = com.hexhaki.fruit.Fruits.ITEM.get(fruit);
                    if (item != null && FruitRanks.of(fruit) == rank) {
                        output.m_246342_(new ItemStack(item.get(), 1));
                    }
                }
            }
            output.m_246342_(new ItemStack(com.hexhaki.registry.ModItems.NIKA_FRUIT.get(), 1));
        })
        .m_257652_());

    /** 4.9.5: the fleet, the pirates' ship first. */
    public static final RegistryObject<CreativeModeTab> FLEET_TAB = TABS.register("fleet", () -> CreativeModeTab.builder()
        .m_257941_(Component.m_237113_("HexPiece Fleet"))
        .m_257737_(() -> new ItemStack(FLEET_DEEDS.values().iterator().next().get(), 1))
        .m_257501_((parameters, output) -> {
            for (RegistryObject<Item> deed : FLEET_DEEDS.values()) {
                output.m_246342_(new ItemStack(deed.get(), 1));
            }
            for (RegistryObject<Item> part : SHIP_PARTS.values()) {
                output.m_246342_(new ItemStack(part.get(), 1));
            }
            output.m_246342_(new ItemStack(SHIPWRIGHT_HAMMER.get(), 1));
            output.m_246342_(new ItemStack(CANNONBALL.get(), 1));
            output.m_246342_(new ItemStack(BOARDING_HOOK.get(), 1)); // 5.4.9
            for (Map.Entry<String, RegistryObject<Item>> kit : KIT_ITEMS.entrySet()) {
                if (!com.hexhaki.piece.fleet.Shipwright.OLD_KITS.containsKey(kit.getKey())) {
                    output.m_246342_(new ItemStack(kit.getValue().get(), 1));
                }
            }
            for (RegistryObject<Item> piece : FURNITURE.values()) {
                output.m_246342_(new ItemStack(piece.get(), 1));
            }
            for (RegistryObject<Item> carving : FIGUREHEADS.values()) {
                output.m_246342_(new ItemStack(carving.get(), 1)); // 5.2.6
            }
        })
        .m_257652_());

    /**
     * 6.1.9: a spawn egg for each of HexPiece's wildlife (Forge's own spawn egg, tinted by Forge from the two colours; its model the
     * game's egg template): in the food tab (HexPiece Sea Living), after the food.
     */
    public static final Map<com.hexhaki.piece.wild.WildKind, RegistryObject<Item>> WILD_EGGS =
        new java.util.EnumMap<>(com.hexhaki.piece.wild.WildKind.class);

    /** The ancient cannons (ancient/AncientGun; hexhaki:ancient_&lt;name&gt;): found, never made. */
    public static final Map<com.hexhaki.piece.ancient.AncientGun, RegistryObject<Item>> ANCIENTS = new EnumMap<>(com.hexhaki.piece.ancient.AncientGun.class);

    static {
        for (com.hexhaki.piece.ancient.AncientGun gun : com.hexhaki.piece.ancient.AncientGun.values()) {
            ANCIENTS.put(gun, ITEMS.register(gun.item(), () -> new com.hexhaki.piece.ancient.AncientCannonItem(gun)));
        }
    }

    /** Calls a Buster Call down on an island, once (buster/GoldenDenDenItem): found, never made. */
    public static final RegistryObject<Item> GOLDEN_DEN_DEN = ITEMS.register(com.hexhaki.piece.buster.BusterRules.ITEM, com.hexhaki.piece.buster.GoldenDenDenItem::new);

    /** The sea's four small finds (find/FindRules): found, never made. */
    public static final RegistryObject<Item> SEASTONE_CUFFS = ITEMS.register(com.hexhaki.piece.find.FindRules.CUFFS, com.hexhaki.piece.find.SeastoneCuffsItem::new);
    public static final RegistryObject<Item> IMPACT_DIAL = ITEMS.register(com.hexhaki.piece.find.FindRules.DIAL, com.hexhaki.piece.find.ImpactDialItem::new);
    public static final RegistryObject<Item> VIVRE_CARD = ITEMS.register(com.hexhaki.piece.find.FindRules.CARD, com.hexhaki.piece.find.VivreCardItem::new);
    public static final RegistryObject<Item> ETERNAL_POSE = ITEMS.register(com.hexhaki.piece.find.FindRules.POSE, com.hexhaki.piece.find.EternalPoseItem::new);

    static {
        for (com.hexhaki.piece.wild.WildKind kind : com.hexhaki.piece.wild.WildKind.values()) {
            WILD_EGGS.put(kind, ITEMS.register(kind.id + "_spawn_egg", () -> new net.minecraftforge.common.ForgeSpawnEggItem(
                () -> kind.sea ? PieceEntities.WILD_FISH.get(kind).get() : PieceEntities.WILD.get(kind).get(), kind.shell(), kind.spots(),
                new Item.Properties())));
        }
    }

    /** What is worth something: the jewellery, the money and valuables, the relics, the rare finds and the maps that lead to them. */
    public static final RegistryObject<CreativeModeTab> TREASURE_TAB = TABS.register("treasures", () -> CreativeModeTab.builder()
        .m_257941_(Component.m_237113_("HexPiece Jewels & Treasures"))
        .m_257737_(() -> new ItemStack(JEWELS.get(com.hexhaki.piece.jewel.Jewel.SUN_MEDALLION).get(), 1))
        .m_257501_((parameters, output) -> {
            for (RegistryObject<Item> jewel : JEWELS.values()) {
                output.m_246342_(new ItemStack(jewel.get(), 1));
            }
            for (RegistryObject<Item> trove : TROVES.values()) {
                output.m_246342_(new ItemStack(trove.get(), 1));
            }
            for (RegistryObject<Item> relic : RELICS.values()) {
                output.m_246342_(new ItemStack(relic.get(), 1));
            }
            output.m_246342_(new ItemStack(MAGICAL_ROOT.get(), 1));
            output.m_246342_(new ItemStack(GOLDEN_DEN_DEN.get(), 1));
            for (RegistryObject<Item> find : java.util.List.of(SEASTONE_CUFFS, IMPACT_DIAL, VIVRE_CARD, ETERNAL_POSE)) {
                output.m_246342_(new ItemStack(find.get(), 1));
            }
            for (RegistryObject<Item> map : TREASURE_MAPS) {
                output.m_246342_(new ItemStack(map.get(), 1)); // blank, inked when first read
            }
        })
        .m_257652_());

    public static final RegistryObject<CreativeModeTab> SEAFOOD_TAB = TABS.register("seafood", () -> CreativeModeTab.builder()
        .m_257941_(Component.m_237113_("HexPiece Sea Living"))
        .m_257737_(() -> new ItemStack(COOKBOOK.get(), 1))
        .m_257501_((parameters, output) -> {
            output.m_246342_(new ItemStack(COOKBOOK.get(), 1));
            for (RegistryObject<Item> food : SEAFOOD.values()) {
                output.m_246342_(new ItemStack(food.get(), 1));
            }
            for (RegistryObject<Item> fruit : ORCHARD.values()) {
                output.m_246342_(new ItemStack(fruit.get(), 1));
            }
            for (RegistryObject<Item> egg : WILD_EGGS.values()) {
                output.m_246342_(new ItemStack(egg.get(), 1));
            }
        })
        .m_257652_());

    private PieceItems() {
    }

    /** One Grand Fleet piece, as a stack. */
    public static ItemStack stack(com.hexhaki.piece.armor.GrandFleet.Piece piece) {
        return new ItemStack(GRAND_FLEET.get(piece.itemId()).get(), 1);
    }

    /** One katana, as a stack. */
    public static ItemStack stack(Katana katana) {
        return new ItemStack(KATANAS.get(katana).get(), 1);
    }

    static void register(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
