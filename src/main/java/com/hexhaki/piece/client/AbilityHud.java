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
package com.hexhaki.piece.client;

import com.hexhaki.binds.Binds;
import com.hexhaki.binds.client.BindsClient;
import com.hexhaki.client.HakiClientState;
import com.hexhaki.client.HakiKeys;
import com.hexhaki.client.devilfruit.GearClientState;
import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.fruit.client.ClientKits;
import com.hexhaki.fruit.client.FruitClient;
import com.hexhaki.piece.client.sword.SwordClient;
import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.sword.SwordAnims;
import com.hexhaki.piece.ui.AbilityHudView;
import com.hexhaki.piece.ui.AbilityPanel;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Every ability on one board, as HexGhoul's abilities panel (no mastery bars at the bottom), on the left above the chat
 * ({@link AbilityPanel}, drawn by {@link AbilityHudView}): 6.7.2, the fruit's moves first (a kit fruit's, or Gear 5's in Devil Fruit
 * mode), then every other ability gained (a carried blade's draw, string, charge and quick draw, WiFi Haki, Galaxy Impact), the Haki
 * powers with the quick slots the player bound, R held for the powers and the Captain's Log, with the keys bound in Controls. It
 * replaces the original's three HUDs (Haki with its mastery bars, the fruit's, Gear 5's: {@link #replaces}, which the patch asks first).
 * Cheap: the keys are read twice a second, the board is rebuilt only when what it shows changes, and a frame is a few fills and lines
 * of text. Hidden while any screen is open.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class AbilityHud {
    /** The panel's size on screen (GUI pixels per panel pixel): HexGhoul's (its owner found larger ones too big). */
    public static final float SCALE = AbilityHudView.SCALE;
    private static final long KEY_NANOS = 500_000_000L;
    private static Map<String, String> keys = Map.of();
    /** 2.7.5: the same keys without the mode switch, for a transformed dragon (R is locked: DragonClient's dragon locks). */
    private static Map<String, String> lockedKeys = Map.of();
    private static long keysAt = Long.MIN_VALUE;
    private static AbilityPanel.Input shown;
    private static AbilityHudView.Layout layout;
    /** The longest recharge seen for each fruit move (its gauge's whole length). */
    private static final Map<String, Long> LONGEST = new HashMap<>();

    private AbilityHud() {
    }

    /** True: the original's HUDs (Haki, fruit, Gear 5) draw nothing; this panel shows it all (asked by the patched originals). */
    public static boolean replaces() {
        return true;
    }

    static void draw(GuiGraphics graphics, int width, int height) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        if (player == null || minecraft.f_91080_ != null) {
            return;
        }
        if (CombatMode.powersOff()) {
            return; // 3.6.3: with the powers off the panel is hidden until they are back on
        }
        long now = System.nanoTime();
        if (now - keysAt > KEY_NANOS || keysAt == Long.MIN_VALUE) {
            keys = keys(minecraft);
            Map<String, String> locked = new HashMap<>(keys);
            locked.remove("toggle");
            lockedKeys = locked;
            keysAt = now;
        }
        AbilityPanel.Input input;
        try {
            input = input(player);
        } catch (RuntimeException unknown) {
            return; // the panel never stops the game
        }
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, null);
        if (!input.equals(shown) || layout == null) {
            layout = AbilityHudView.layout(canvas, AbilityPanel.of(input));
            shown = input;
        }
        // Just above where the chat's lines go (vanilla draws them up from 40 above the bottom of the screen).
        ChatComponent chat = minecraft.f_91065_.m_93076_();
        int chatTop = height - 40 - (int)Math.ceil(chat.m_93814_() * chat.m_93815_());
        int bottom = chatTop - 4;
        AbilityHudView.draw(canvas, layout, 2, bottom, SCALE);
        // 5.5.2: no near-empty gauge beside the panel: the kits' own gauges are no longer drawn
        // beside the panel. The only one was the original Light fruit's (LightClient.hud): the word YATA over three empty pips, its Yata
        // charges, which the rebuilt Light fruit (server/PikaKit: Yata no Kagami on a recharge, on the panel like every move) never
        // sets, so it stood there empty whenever the Light fruit's preset was on.
    }

    /** What the panel shows for {@code player} now. */
    static AbilityPanel.Input input(LocalPlayer player) {
        FightingStyle style = PieceClient.self().style();
        // 6.7.2: whether the keys reach the Abilities' second page now: with a kit fruit while the modifier is held
        // (client/SecondaryPreset), without one always, except while the Gomu fruit's Devil Fruit mode has the keys
        boolean combat = SecondaryPreset.styleNow() && !(GearClientState.hasFruit && GearClientState.devilFruitMode());
        // no fighting style for a player (6.7.1): the second page's ninth line is Galaxy Impact, once its quest is done
        // (client/ironfist/GalaxyFx.open)
        List<String> moves = new ArrayList<>();
        while (moves.size() < 8) {
            moves.add("");
        }
        moves.add(com.hexhaki.piece.client.ironfist.GalaxyFx.open() ? "Galaxy Impact" : "");
        String sword = null;
        com.hexhaki.piece.sword.Katana blade = SwordClient.katana(player.m_19879_());
        boolean iai = blade != null && (blade.category() == com.hexhaki.piece.sword.Katana.Category.KATANA
            || blade.category() == com.hexhaki.piece.sword.Katana.Category.SABER);
        // whoever carries a blade has its lines (6.7.1: no style needed); they come out with the blade in the main hand, so a blade
        // carried but not held reads "not selected" (its lines dim), whatever its sheath is doing
        if (GearClientState.hasFruit && GearClientState.gearFive) {
            blade = null; // Gear 5 fights with the fruit alone (server/NikaRules.alone)
        }
        if (blade != null) {
            int anim = SwordClient.anim(player.m_19879_());
            sword = anim == SwordAnims.NONE ? "sheathed" : anim == SwordAnims.DRAW ? "drawing" : anim == SwordAnims.SHEATHE ? "sheathing" : "drawn";
            if (com.hexhaki.piece.sword.KatanaItem.of(player.m_21205_()) == null) {
                sword = "not selected";
            }
        }
        // the fruit: a kit fruit (Pika, Magu, Gura) or the Gomu fruit (Gear 5)
        String fruit = null;
        int fruitColour = 0xFFE8C26A;
        boolean fruitMode = false;
        List<AbilityPanel.Move> fruitMoves = new ArrayList<>();
        if (GearClientState.hasFruit) {
            fruit = GearClientState.gearFive ? "Gear 5" : "Gomu Gomu";
            // 3.2.3: the Nika fruit's panel is white, transformed or not
            fruitColour = NIKA_WHITE;
            fruitMode = GearClientState.devilFruitMode();
            if (fruitMode) {
                gear(fruitMoves);
            }
        } else if (FruitClient.owned() && FruitClient.fruit() != null && FruitClient.fruit() != Fruit.NONE) {
            Fruit f = FruitClient.fruit();
            fruit = f.display;
            fruitColour = 0xFF000000 | f.colour;
            fruitMode = FruitClient.active(); // 6.7.2: the board always lists a kit fruit's moves first
            if (fruitMode) {
                kit(f, fruitMoves);
            }
        }
        boolean haki = HakiClientState.enabled || HakiClientState.armament > 0 || HakiClientState.observation > 0 || HakiClientState.conqueror > 0;
        List<AbilityPanel.Move> slots = new ArrayList<>();
        if (haki && HakiClientState.conqueror > 0 && !(fruitMode && GearClientState.hasFruit)) {
            int[] layout = BindsClient.layout();
            for (int slot = 0; layout != null && slot < layout.length; slot++) {
                int ability = layout[slot];
                if (Binds.isHaki(ability) && !com.hexhaki.piece.haki.QuickSlots.gone(ability)) {
                    slots.add(new AbilityPanel.Move(BindsClient.keyName(slot), hakiName(ability), "", 0, 0));
                }
            }
        }
        return new AbilityPanel.Input(com.hexhaki.piece.client.dragon.DragonClient.selfOut() ? lockedKeys : keys, style.display(), style.colour(), combat, moves, sword, fruit, fruitColour, fruitMode, fruitMoves, haki,
            HakiClientState.armamentOn, HakiClientState.observationOn || com.hexhaki.piece.client.haki.ObservationClient.held(), HakiClientState.acocOn, slots, HakiClientState.energy,
            HakiClientState.maxEnergy, iai, com.hexhaki.piece.client.haki.FutureSight.on(),
            fruit != null && !GearClientState.hasFruit, blade == null ? "" : blade.display(), blade == null ? -1
                : blade == com.hexhaki.piece.sword.Katana.NAPOLEON ? com.hexhaki.piece.sword.BladeMastery.MAX
                : com.hexhaki.piece.sword.BladeMastery.level(blade, com.hexhaki.piece.sword.BladeMastery.xp(blade)));
    }

    /** The Conqueror's quick-slot powers, as the Ability Book names them. */
    static String hakiName(int ability) {
        return switch (ability - Binds.HAKI_BASE) {
            case 0 -> "King's Awakening (tap / hold)";
            case 2 -> "WiFi Haki"; // 3.5.9: a Swordsman's alone (the Haki Grip and the Galaxy Fist, 1 and 3, are gone)
            default -> "Haki";
        };
    }

    /** A kit fruit's moves: the key each is bound to, the mastery it needs, its recharge. */
    static void kit(Fruit fruit, List<AbilityPanel.Move> out) {
        ClientKit kit = ClientKits.get(fruit);
        List<FruitMove> moves = kit.moves();
        int points = com.hexhaki.piece.progress.Mine.points(com.hexhaki.piece.progress.Attribute.FRUIT);
        for (int i = 0; i < moves.size(); i++) {
            FruitMove move = moves.get(i);
            int needs = com.hexhaki.piece.progress.FruitUnlocks.needs(fruit, move); // the Progression rules: by Fruit points
            // 2.7.5: no move shows "No slot" for want of a key: a move's ability is its default slot, not its place in the
            // list (BindsClient.keyFor(i) asked for ability i: the Uo moves, out of slot order, were all "no slot")
            String key = LogbookData.moveKey(move);
            if (move.key() != null && (move.key().startsWith("[N]") || move.key().startsWith("[M]"))) {
                // 3.1.7: the N key (client/FruitKeyN), as bound in Controls; 3.4.2: M too (the original's label read it as H)
                key = name(move.key().startsWith("[N]") ? PieceKeys.FRUIT_N : PieceKeys.FRUIT_M);
            } else if (move.slot() < 0 && key.indexOf(' ') > 0) {
                key = key.substring(0, key.indexOf(' ')); // "LMB hold": the cap names the key alone, as every other row's does
            }
            long wait = move.cooldown() == null || move.cooldown().isEmpty() ? 0 : Math.max(0, FruitClient.cooldown(move.cooldown()));
            long of = Math.max(wait, LONGEST.getOrDefault(move.name(), 0L));
            LONGEST.put(move.name(), wait > 0 ? of : 0L);
            out.add(new AbilityPanel.Move(key == null ? "-" : key, move.name(), needs > points ? "Fruit " + needs : "", wait, of));
        }
    }

    /** 3.2.3: the Nika fruit's colour on the panel (white, not yellow). */
    static final int NIKA_WHITE = 0xFFF2F0E6;

    /**
     * The Nika fruit's moves in Devil Fruit mode, on its keys (client/gear/NikaKeys): the base form's, or Gear 5's once transformed, with
     * what the base form's moves still need to recharge (client/gomu/GomuFx).
     */
    static void gear(List<AbilityPanel.Move> out) {
        for (Object[] row : gearKeys()) {
            GearAbility ability = (GearAbility) row[0];
            int move = (Integer) row[3];
            long wait = move < 0 ? 0L : com.hexhaki.piece.client.gomu.GomuFx.cooldown(move);
            long of = move < 0 ? 0L : com.hexhaki.piece.client.gomu.GomuFx.cooldownOf(move);
            out.add(new AbilityPanel.Move((String) row[1], (String) row[2], GearClientState.unlocked(ability) ? "" : "locked", wait, wait > 0 ? of : 0L));
        }
    }

    /** {ability it needs, key, name, the base form's move for its recharge or -1} for each of the Nika fruit's moves in the form it is in. */
    static Object[][] gearKeys() {
        if (!GearClientState.gearFive) {
            return new Object[][] {
                {GearAbility.PISTOL, name(HakiKeys.SLOT_6) + " hold", "Jet Pistol", com.hexhaki.piece.gomu.GomuClock.JET},
                {GearAbility.ROCKET, name(HakiKeys.MODE), "Rocket", com.hexhaki.piece.gomu.GomuClock.ROCKET},
                {GearAbility.GATLING, name(HakiKeys.SLOT_7) + " hold", "Gatling", com.hexhaki.piece.gomu.GomuClock.FLURRY},
                {GearAbility.PISTOL, name(HakiKeys.STAR_GUN) + " hold", "Swing", com.hexhaki.piece.gomu.GomuClock.ROPE}};
        }
        if (com.hexhaki.piece.client.gear.NikaKeys.giant()) {
            // a giant strikes and grabs with its hands alone; the same key it grew by shrinks it again
            return new Object[][] {
                {GearAbility.GIANT, name(HakiKeys.SLOT_8), GearAbility.GIANT.display + " (end)", -1},
                {GearAbility.GIANT, name(Minecraft.m_91087_().f_91066_.f_92095_), "Grab", -1},
                {GearAbility.GEAR_FIVE, name(HakiKeys.SLOT_6), "Gear 5 (end)", -1}};
        }
        return new Object[][] {
            {GearAbility.GEAR_FIVE, name(HakiKeys.SLOT_6), "Gear 5 (end)", -1},
            {GearAbility.WHIP, name(HakiKeys.MODE) + " hold", "Goof Ball", -1},
            {GearAbility.WHIP, name(HakiKeys.SLOT_7), "Dawn Whip", -1},
            {GearAbility.GIANT, name(HakiKeys.SLOT_8), GearAbility.GIANT.display, -1},
            {GearAbility.RUBBER_WORLD, name(HakiKeys.STAR_GUN) + " hold", GearAbility.RUBBER_WORLD.display, -1},
            {GearAbility.STAR_GUN, name(PieceKeys.FRUIT_N), GearAbility.STAR_GUN.display, -1},
            {GearAbility.GIANT, name(PieceKeys.FRUIT_M), "Bajrang Gun", -1}};
    }

    /** The player's name for each key the panel names, as bound in Controls (Forge's modifier included). */
    static Map<String, String> keys(Minecraft minecraft) {
        Map<String, String> out = new HashMap<>();
        out.put("attack", name(minecraft.f_91066_.f_92096_));
        out.put("use", name(minecraft.f_91066_.f_92095_));
        out.put("special_a", name(PieceKeys.SPECIAL_A));
        out.put("special_b", name(PieceKeys.SPECIAL_B));
        out.put("extra_c", name(PieceKeys.EXTRA_C));
        out.put("extra_v", name(PieceKeys.EXTRA_V));
        out.put("extra_b", name(PieceKeys.EXTRA_B));
        out.put("extra_n", name(PieceKeys.FRUIT_N));
        out.put("extra_m", name(PieceKeys.FRUIT_M));
        out.put("second", name(PieceKeys.SECONDARY));
        out.put("toggle", name(HakiKeys.ARMAMENT));
        // 5.5.2: G the Conqueror's Haki, H Observation, J Armament and Ryou
        out.put("armament", name(PieceKeys.ARMAMENT));
        out.put("observation", name(HakiKeys.OBSERVATION));
        out.put("conqueror", name(HakiKeys.CONQUEROR));
        out.put("menu", name(HakiKeys.MASTERY));
        return out;
    }

    /** A key as a short cap: "R", "LMB", "Ctrl+F". */
    public static String name(KeyMapping key) {
        if (key == null) {
            return "-";
        }
        Enum<?> modifier = key.getKeyModifier();
        return keyName(key.m_90865_(), modifier == null ? "NONE" : modifier.name());
    }

    /** {@code saved} ("key.keyboard.r", "key.mouse.left") with Forge's modifier, as a short cap. */
    public static String keyName(String saved, String modifier) {
        String name = saved == null ? "" : saved;
        if (name.equals("key.keyboard.unknown") || name.isEmpty()) {
            return "-";
        }
        String shown;
        if (name.startsWith("key.mouse.")) {
            String button = name.substring("key.mouse.".length());
            shown = switch (button) {
                case "left" -> "LMB";
                case "right" -> "RMB";
                case "middle" -> "MMB";
                default -> "M" + button;
            };
        } else {
            String k = name.startsWith("key.keyboard.") ? name.substring("key.keyboard.".length()) : name;
            shown = switch (k) {
                case "left.control", "right.control" -> "Ctrl";
                case "left.shift", "right.shift" -> "Shift";
                case "left.alt", "right.alt" -> "Alt";
                case "space" -> "Space";
                case "tab" -> "Tab";
                case "grave.accent" -> "`";
                default -> k.length() == 1 ? k.toUpperCase(java.util.Locale.ROOT) : k.replace('.', ' ').toUpperCase(java.util.Locale.ROOT);
            };
        }
        return switch (modifier) {
            case "CONTROL" -> "Ctrl+" + shown;
            case "SHIFT" -> "Shift+" + shown;
            case "ALT" -> "Alt+" + shown;
            default -> shown;
        };
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Overlay {
        private Overlay() {
        }

        @SubscribeEvent
        // 2.2.9: a name of its own: Forge's event bus names the handler it generates from the package, "Overlay", the method and the
        // event, so two Overlay.register in one package shared one, and the game crashed on boot ("Overlay already registered")
        public static void registerAbilityOverlay(RegisterGuiOverlaysEvent event) {
            event.registerBelowAll("hexpiece_abilities", (gui, graphics, partialTick, width, height) -> draw(graphics, width, height));
        }
    }

    @SubscribeEvent
    public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        shown = null;
        layout = null;
        keysAt = Long.MIN_VALUE;
        LONGEST.clear();
        com.hexhaki.piece.client.haki.FutureSight.reset();
    }
}
