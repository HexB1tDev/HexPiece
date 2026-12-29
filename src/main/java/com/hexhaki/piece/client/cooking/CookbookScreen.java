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
package com.hexhaki.piece.client.cooking;

import com.hexhaki.piece.client.ui.GuiCanvas;
import com.hexhaki.piece.ui.SeaLivingView;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * Sea Living, open (cooking/CookbookItem right-clicked, or a cook's counter at a dish; ui/SeaLivingView draws it). The mouse opens pages
 * (a right click goes back), the wheel scrolls the list, letters go to the search (never to a move or the game's keys), the arrows,
 * Enter, Tab, Backspace and Escape move through the book. What the player holds is counted every half second, so a recipe's checklist
 * follows every pickup, craft and container, and what the recipe book holds with it. As it opens, the book's recipes are read against the
 * world's (client/cooking/LoadedRecipes), so a datapack's change is shown as loaded and flagged. The book reopens where it was left; its bookmarks and recent pages are the server's to keep
 * for the player in this world (server/SeaBookServer), handed back at login.
 */
public final class CookbookScreen extends Screen {
    /** Where the book was left, kept while the game runs. */
    private static final SeaLivingView.State LEFT = new SeaLivingView.State();
    private final long openedAt = System.currentTimeMillis();
    /** The item it is to open at (applied at its first frame), or null. */
    private String at;
    private long counted;

    CookbookScreen() {
        super(Component.m_237113_("Sea Living"));
    }

    /** Opens the book (at {@code id}'s page, if one is given), with the paper sound of its opening. */
    public static void open(String id) {
        CookbookScreen screen = new CookbookScreen();
        screen.at = id;
        settings();
        LEFT.turnedAt = -1.0;
        LEFT.chime = true;
        Minecraft minecraft = Minecraft.m_91087_();
        LoadedRecipes.read(minecraft); // the world's recipes against the book's, as a datapack may have changed them
        LEFT.known = LoadedRecipes.known(minecraft);
        minecraft.m_91152_(screen);
    }

    /** The book's settings (its page sound, its page turn, the pinned list shown and missing only), kept in the game folder. */
    static final String SETTINGS = "hexpiece-book.txt";
    private static boolean settingsRead;
    private static long chimed;

    static void settings() {
        if (settingsRead) {
            return;
        }
        settingsRead = true;
        try {
            java.io.File file = new java.io.File(Minecraft.m_91087_().f_91069_, SETTINGS);
            if (file.exists()) {
                for (String line : java.nio.file.Files.readAllLines(file.toPath(), java.nio.charset.StandardCharsets.UTF_8)) {
                    String[] kv = line.trim().split("=", 2);
                    if (kv.length == 2 && kv[0].equals("sound")) {
                        LEFT.sound = !kv[1].trim().equals("off");
                    } else if (kv.length == 2 && kv[0].equals("page_turn")) {
                        LEFT.motion = !kv[1].trim().equals("off");
                    } else if (kv.length == 2 && kv[0].equals("pinned_list")) {
                        LEFT.pinShown = !kv[1].trim().equals("off");
                    } else if (kv.length == 2 && kv[0].equals("pinned_missing_only")) {
                        LEFT.missingOnly = !kv[1].trim().equals("off");
                    }
                }
            }
        } catch (Exception e) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the Sea Living book's settings could not be read", e);
        }
    }

    static void saveSettings() {
        try {
            java.io.File file = new java.io.File(Minecraft.m_91087_().f_91069_, SETTINGS);
            java.nio.file.Files.writeString(file.toPath(), "# HexPiece: the Sea Living book's settings (on or off)\nsound=" + (LEFT.sound ? "on" : "off")
                + "\npage_turn=" + (LEFT.motion ? "on" : "off") + "\npinned_list=" + (LEFT.pinShown ? "on" : "off")
                + "\npinned_missing_only=" + (LEFT.missingOnly ? "on" : "off") + "\n", java.nio.charset.StandardCharsets.UTF_8);
        } catch (Exception e) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the Sea Living book's settings could not be saved", e);
        }
    }

    /** The quiet paper sound of a page turned (Minecraft's own book page), at most one at a time. */
    static void chime(Minecraft minecraft) {
        long now = System.currentTimeMillis();
        if (!LEFT.sound || minecraft.f_91074_ == null || now - chimed < 90) {
            return;
        }
        chimed = now;
        float pitch = 0.92F + (float) Math.random() * 0.16F;
        minecraft.f_91074_.m_5496_(net.minecraft.sounds.SoundEvent.m_262824_(new net.minecraft.resources.ResourceLocation("minecraft",
            "item.book.page_turn")), 0.45F, pitch);
    }

    /** The bookmarks, recent pages and pinned list the server keeps for this player in this world, at login (network/S2CSeaBook). */
    public static void accept(java.util.List<String> marks, java.util.List<String> recent, java.util.List<String> pin) {
        LEFT.marks.clear();
        LEFT.marks.addAll(marks);
        LEFT.recent.clear();
        LEFT.recent.addAll(recent);
        LEFT.pin = null;
        LEFT.pinCount = 1;
        if (!pin.isEmpty() && com.hexhaki.piece.server.SeaBookServer.pinned(pin.get(0))) {
            String value = pin.get(0);
            LEFT.pin = value.substring(0, value.indexOf('*'));
            LEFT.pinCount = Integer.parseInt(value.substring(value.indexOf('*') + 1));
        }
        settings();
    }

    /** The page pinned to the HUD and how many, as the plan sees it (client/cooking/PinnedList), or null. */
    static SeaLivingView.State pinned() {
        return LEFT.pin == null || !LEFT.pinShown ? null : LEFT;
    }

    /**
     * The bookmarks, recent pages and pinned list handed to the server to keep (network/C2SSeaBook): on a bookmark's or the pin's change
     * and as the book closes.
     */
    static void keep() {
        java.util.List<String> pin = LEFT.pin == null ? java.util.List.of() : java.util.List.of(LEFT.pin + "*" + LEFT.pinCount);
        com.hexhaki.piece.network.PieceNetwork.toServer(new com.hexhaki.piece.network.C2SSeaBook(new java.util.ArrayList<>(LEFT.marks),
            new java.util.ArrayList<>(LEFT.recent), new java.util.ArrayList<>(pin)));
    }

    static void close() {
        keep();
        Minecraft.m_91087_().m_91152_(null);
    }

    private SeaLivingView.Layout layout() {
        return SeaLivingView.Layout.of(this.f_96543_, this.f_96544_);
    }

    /** What the player holds, by item (ours bare, Minecraft's whole). */
    static Map<String, Integer> held(LocalPlayer player) {
        Map<String, Integer> out = new HashMap<>();
        net.minecraft.world.entity.player.Inventory inv = player.m_150109_();
        for (int i = 0; i < inv.m_6643_(); i++) {
            ItemStack stack = inv.m_8020_(i);
            if (stack.m_41619_()) {
                continue;
            }
            String id = String.valueOf(net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_()));
            out.merge(id.startsWith("hexhaki:") ? id.substring(8) : id, stack.m_41613_(), Integer::sum);
            // and as any of its kind, for a cell that takes any planks, any logs, any wool
            LoadedRecipes.TAGS.forEach((group, tag) -> {
                if (stack.m_204117_(tag)) {
                    out.merge(group, stack.m_41613_(), Integer::sum);
                }
            });
        }
        return out;
    }

    @Override
    public void m_88315_(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        Minecraft minecraft = Minecraft.m_91087_();
        LocalPlayer player = minecraft.f_91074_;
        GuiCanvas canvas = new GuiCanvas(graphics, minecraft.f_91062_, player == null ? null : player.m_108560_());
        if (this.at != null) {
            LEFT.at(this.at);
            this.at = null;
        }
        long now = System.currentTimeMillis();
        if (player != null && now - this.counted > 500) {
            this.counted = now;
            LEFT.inventory = held(player);
            LEFT.known = LoadedRecipes.known(minecraft);
        }
        graphics.m_280509_(0, 0, this.f_96543_, this.f_96544_, 0x90000000);
        LEFT.live = true;
        SeaLivingView.draw(canvas, this.layout(), LEFT, mouseX, mouseY, (now - this.openedAt) / 1000.0);
        animal(graphics, canvas, mouseX, mouseY);
        if (LEFT.chime) {
            LEFT.chime = false;
            chime(minecraft);
        }
    }

    /** The Field Guide's animal itself on its page's plate, fitted to it, turning after the mouse (its spawn egg if it cannot be drawn). */
    private void animal(GuiGraphics graphics, GuiCanvas canvas, int mouseX, int mouseY) {
        int[] p = LEFT.plate;
        if (p == null || LEFT.entry == null || !LEFT.entry.startsWith("animal:") || LEFT.planning) {
            return;
        }
        com.hexhaki.piece.cooking.SeaBook.Animal a = com.hexhaki.piece.cooking.SeaBook.animal(LEFT.entry.substring(7));
        if (a == null) {
            return;
        }
        int cx = (p[0] + p[2]) / 2;
        net.minecraft.world.entity.LivingEntity body = model(a.id());
        if (body == null) {
            canvas.item("hexhaki:" + a.id() + "_spawn_egg", cx - 12, (p[1] + p[3]) / 2 - 12, 24);
            return;
        }
        int scale = a.fit(p[2] - p[0], p[3] - p[1]);
        int feet = p[3] - 3;
        try {
            net.minecraft.client.gui.screens.inventory.InventoryScreen.m_274545_(graphics, cx, feet, scale,
                Math.max(-60.0F, Math.min(60.0F, cx - mouseX)), Math.max(-30.0F, Math.min(30.0F, (p[1] + p[3]) / 2.0F - mouseY)), body);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "CookbookScreen.animal");
            MODELS.put(a.id(), null); // drawn as its spawn egg from the next frame on
        }
    }

    /** One body of each animal, made once for the book in the world it was made in (never added to it). */
    private static final Map<String, net.minecraft.world.entity.LivingEntity> MODELS = new HashMap<>();
    private static Object modelsWorld;

    static {
        com.hexhaki.piece.client.ClientMemory.holds(() -> {
            MODELS.clear();
            modelsWorld = null;
        });
    }

    static net.minecraft.world.entity.LivingEntity model(String id) {
        Minecraft minecraft = Minecraft.m_91087_();
        if (modelsWorld != minecraft.f_91073_) {
            MODELS.clear(); // a new world: no body made for the last one is kept
            modelsWorld = minecraft.f_91073_;
        }
        if (MODELS.containsKey(id)) {
            return MODELS.get(id);
        }
        net.minecraft.world.entity.LivingEntity made = null;
        if (minecraft.f_91073_ != null) {
            for (com.hexhaki.piece.wild.WildKind kind : com.hexhaki.piece.wild.WildKind.values()) {
                if (kind.id.equals(id)) {
                    net.minecraft.world.entity.Entity e = kind.sea ? com.hexhaki.piece.PieceEntities.WILD_FISH.get(kind).get().m_20615_(minecraft.f_91073_)
                        : com.hexhaki.piece.PieceEntities.WILD.get(kind).get().m_20615_(minecraft.f_91073_);
                    made = e instanceof net.minecraft.world.entity.LivingEntity l ? l : null;
                }
            }
        }
        MODELS.put(id, made);
        return made;
    }

    @Override
    public boolean m_6375_(double mouseX, double mouseY, int button) {
        String at = SeaLivingView.at(LEFT, mouseX, mouseY);
        String did = SeaLivingView.click(this.layout(), LEFT, at, button);
        if ("close".equals(did)) {
            close();
        } else if ("mark".equals(at) && did != null) {
            keep();
        } else if (at != null && at.startsWith("toggle:") && did != null) {
            saveSettings();
        } else if (at != null && (at.equals("pin") || at.startsWith("pin:")) && did != null) {
            keep(); // the pin is the server's to keep with the player
            saveSettings();
        }
        return did != null || button == 1;
    }

    @Override
    public boolean m_6050_(double mouseX, double mouseY, double delta) {
        SeaLivingView.scroll(this.layout(), LEFT, delta < 0 ? 3 : -3);
        return true;
    }

    @Override
    public boolean m_5534_(char codePoint, int modifiers) {
        return SeaLivingView.typed(LEFT, codePoint) || true;
    }

    @Override
    public boolean m_7933_(int keyCode, int scanCode, int modifiers) {
        String did = SeaLivingView.key(this.layout(), LEFT, keyCode);
        if ("close".equals(did)) {
            close();
        }
        return true; // every key stays in the book while it is open: nothing typed fires a move or a key of the game
    }

    @Override
    public boolean m_7043_() {
        return false;
    }
}
