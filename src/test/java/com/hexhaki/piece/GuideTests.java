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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** The front page and the guide: every link and picture in them leads to a file of the repository, and to a heading that is there. */
public final class GuideTests {
    private static final Pattern LINK = Pattern.compile("\\]\\(([^)\\s]+)\\)|(?:src|href)=\"([^\"]+)\"");

    public static void main(String[] args) throws Exception {
        List<Path> pages = new java.util.ArrayList<>(List.of(Path.of("README.md")));
        try (Stream<Path> guide = Files.list(Path.of("docs/guide"))) {
            guide.filter(p -> p.toString().endsWith(".md")).sorted().forEach(pages::add);
        }
        Check.that(pages.size() > 12, "the guide has its pages: " + pages.size());
        String index = Files.readString(Path.of("docs/guide/README.md"));
        int links = 0;
        for (Path page : pages) {
            Path in = page.getParent() == null ? Path.of("") : page.getParent();
            Matcher m = LINK.matcher(Files.readString(page));
            while (m.find()) {
                String to = m.group(1) != null ? m.group(1) : m.group(2);
                if (to.contains("://") || to.startsWith("mailto:")) {
                    continue;
                }
                links++;
                String[] at = to.split("#", 2);
                Path file = at[0].isEmpty() ? page : in.resolve(at[0]).normalize();
                Check.that(file.toString().isEmpty() || Files.exists(file) || at[0].startsWith("../../") && in.toString().isEmpty(), page + " leads to " + to);
                if (at.length == 2 && file.toString().endsWith(".md")) {
                    Check.that(headings(file).contains(at[1]), page + " leads to a heading of " + to);
                }
            }
            if (page.startsWith("docs/guide") && !page.endsWith("README.md")) {
                Check.that(index.contains("(" + page.getFileName()), "the guide's index leads to " + page);
            }
        }
        Check.that(links > 200, "the links were read: " + links);
        Check.done("GuideTests");
    }

    /** The names GitHub gives a page's headings. */
    private static Set<String> headings(Path page) throws Exception {
        Set<String> out = new HashSet<>();
        for (String line : Files.readAllLines(page)) {
            if (line.startsWith("#")) {
                String name = line.replaceFirst("^#+\\s*", "").toLowerCase(java.util.Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-');
                String one = name;
                for (int n = 1; !out.add(one); n++) {
                    one = name + "-" + n;
                }
            }
            Matcher m = Pattern.compile("(?:id|name)=\"([^\"]+)\"").matcher(line);
            while (m.find()) {
                out.add(m.group(1));
            }
        }
        return out;
    }
}
