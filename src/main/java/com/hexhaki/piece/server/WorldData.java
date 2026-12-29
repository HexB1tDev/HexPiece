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
package com.hexhaki.piece.server;

import com.hexhaki.piece.Guard;
import java.io.File;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * What the mod keeps of a world (its money, families, crews, berths, islands and the rest), written so that it is never lost. The game writes
 * such a file over the old one: a machine that stops in the middle leaves half a file, which is read as none at all, and a failure while it is
 * gathered stops the server. Here it is written beside the old one and put in its place when it is whole, the one before kept as
 * {@code .dat_old} (as the game does for its players); a failure is reported, the file left as it was and tried again at the next save. When
 * a server starts, a file that cannot be read is taken back from the one before, and all of them are laid by as they were found.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", bus = Mod.EventBusSubscriber.Bus.FORGE)
public abstract class WorldData extends SavedData {
    static final String END = ".dat";
    static final String BEFORE = "_old";
    /** Where the files are laid by as the last starts of the server found them (1 is the latest): a version that misreads one loses nothing. */
    static final String LAID = "hexpiece_start_";
    static final int STARTS = 3;
    /** The letters of a page of a long text: 65,535 bytes hold them whatever they are. */
    static final int PAGE = 16_000;
    /** Where the worlds beside the first keep theirs, from its folder. */
    private static final List<String> FOLDERS = List.of("data", "DIM-1/data", "DIM1/data");

    @Override
    public void m_77757_(File file) {
        if (!this.m_77764_()) {
            return;
        }
        try {
            CompoundTag all = new CompoundTag();
            all.m_128365_("data", this.m_7176_(new CompoundTag()));
            NbtUtils.m_264171_(all);
            written(file.toPath(), all);
            this.m_77760_(false);
        } catch (IOException | RuntimeException | LinkageError | StackOverflowError failure) {
            Guard.failed(failure, "the world's " + file.getName() + " (kept as it was, and tried again at the next save)");
        }
    }

    /** {@code all} as {@code file}, whole or not at all; what the file held before beside it. */
    static void written(Path file, CompoundTag all) throws IOException {
        Path fresh = file.resolveSibling(file.getFileName() + "_new");
        NbtIo.m_128944_(all, fresh.toFile());
        if (Files.exists(file)) {
            Files.move(file, before(file), StandardCopyOption.REPLACE_EXISTING);
        }
        Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
    }

    static Path before(Path file) {
        return file.resolveSibling(file.getFileName() + BEFORE);
    }

    @SubscribeEvent
    public static void worldOpens(ServerAboutToStartEvent event) {
        Path world = event.getServer().m_129843_(LevelResource.f_78182_);
        for (String folder : FOLDERS) {
            mended(world.resolve(folder));
            laid(world.resolve(folder));
        }
        com.hexhaki.piece.fleet.ShipTypes.ahead();
    }

    /**
     * {@code text} under {@code key}, however long: the game writes an empty text in the place of one past 65,535 bytes, so what grows with
     * the world is laid down in pages, the first under the key itself (as a short text always was).
     */
    static void paged(CompoundTag tag, String key, String text) {
        tag.m_128359_(key, text.substring(0, Math.min(PAGE, text.length())));
        for (int k = 1; k * PAGE < text.length(); k++) {
            tag.m_128359_(key + "~" + k, text.substring(k * PAGE, Math.min((k + 1) * PAGE, text.length())));
        }
    }

    /** What {@link #paged} laid down under {@code key}. */
    static String unpaged(CompoundTag tag, String key) {
        String first = tag.m_128461_(key);
        if (first.length() < PAGE || !tag.m_128441_(key + "~1")) {
            return first;
        }
        StringBuilder all = new StringBuilder(first);
        for (int k = 1; tag.m_128441_(key + "~" + k); k++) {
            all.append(tag.m_128461_(key + "~" + k));
        }
        return all.toString();
    }

    /** How many entries {@code tag} says it holds under {@code key}, never more than it has room for: a damaged count is no endless reading. */
    static int many(CompoundTag tag, String key) {
        return Math.max(0, Math.min(tag.m_128451_(key), tag.m_128431_().size()));
    }

    /** The number {@code text} is, or nothing: one damaged word never costs the file it stands in. */
    static Long number(String text) {
        try {
            return Long.valueOf(text);
        } catch (NumberFormatException damaged) {
            return null;
        }
    }

    /** The mod's files in {@code folder} as they were when this start of the server found them, laid by in {@link #LAID}; how many. */
    static int laid(Path folder) {
        int kept = 0;
        if (!Files.isDirectory(folder)) {
            return kept;
        }
        try {
            for (int k = STARTS; k > 1; k--) {
                moved(folder.resolve(LAID + (k - 1)), folder.resolve(LAID + k));
            }
            Path to = folder.resolve(LAID + 1);
            Files.createDirectories(to);
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "hex*" + END)) {
                for (Path file : files) {
                    Files.copy(file, to.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                    kept++;
                }
            }
        } catch (IOException failure) {
            Guard.failed(failure, "the world's files laid by");
        }
        return kept;
    }

    /** What one start laid by, now a start older. */
    private static void moved(Path from, Path to) throws IOException {
        if (!Files.isDirectory(from)) {
            return;
        }
        Files.createDirectories(to);
        try (DirectoryStream<Path> files = Files.newDirectoryStream(from, "hex*" + END)) {
            for (Path file : files) {
                Files.move(file, to.resolve(file.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    /** Every file of the mod in {@code folder} that is missing or cannot be read, taken back from the one before it; how many were. */
    static int mended(Path folder) {
        int back = 0;
        if (!Files.isDirectory(folder)) {
            return back;
        }
        try (DirectoryStream<Path> kept = Files.newDirectoryStream(folder, "hex*" + END + BEFORE)) {
            for (Path old : kept) {
                String name = old.getFileName().toString();
                Path file = old.resolveSibling(name.substring(0, name.length() - BEFORE.length()));
                if (!whole(file) && whole(old)) {
                    if (Files.exists(file)) {
                        Files.move(file, file.resolveSibling(file.getFileName() + "_broken"), StandardCopyOption.REPLACE_EXISTING);
                    }
                    Files.copy(old, file);
                    back++;
                    com.hexhaki.piece.HexPiece.LOGGER.info("HexPiece: " + file + " could not be read and was taken back from the save before it");
                }
            }
        } catch (IOException failure) {
            Guard.failed(failure, "the world's files looked through");
        }
        return back;
    }

    /** Whether {@code file} is there and can be read to its end. */
    static boolean whole(Path file) {
        if (!Files.isRegularFile(file)) {
            return false;
        }
        try {
            return NbtIo.m_128937_(file.toFile()) != null;
        } catch (IOException | RuntimeException broken) {
            return false;
        }
    }
}
