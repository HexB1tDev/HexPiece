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
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The version rule: every number after the first runs 0 to 9, then the one before it goes up. After x.y.9 comes x.(y+1).0, after x.9.9
 * comes (x+1).0.0. build.py's VERSION must obey it, and its STAGE names what a release is called after its number.
 */
public final class VersionTests {
    public static void main(String[] args) throws Exception {
        String build = Files.readString(Path.of("build.py"));
        Matcher matcher = Pattern.compile("VERSION = \"(\\d+)\\.(\\d+)\\.(\\d+)\"").matcher(build);
        Check.that(matcher.find(), "build.py names its VERSION");
        int minor = Integer.parseInt(matcher.group(2));
        int patch = Integer.parseInt(matcher.group(3));
        Check.that(minor <= 9, "the middle number runs 0..9");
        Check.that(patch <= 9, "the last number runs 0..9");
        Check.that(next("2.1.8").equals("2.1.9") && next("2.1.9").equals("2.2.0") && next("2.9.9").equals("3.0.0"), "the next version rolls over at 9");
        Matcher stage = Pattern.compile("(?m)^STAGE = \"([A-Za-z ]*)\"$").matcher(build);
        Check.that(stage.find() && stage.group(1).equals(stage.group(1).trim()), "build.py names its STAGE");
        String workflow = Files.readString(Path.of(".github/workflows/build.yml"));
        Check.that(workflow.contains("s/^STAGE = ") && workflow.contains("--title \"HexPiece ${called:-$version}\"") && workflow.contains("called=$(sed -n '1s/^# HexPiece "),
            "a release is called what its notes' heading says");
        Check.that(!workflow.contains("sort -V"), "the latest release is the newest commit's, not the highest number's");
        // the numbers of the first numbering have release notes and tags of their own
        String version = matcher.group(1) + "." + minor + "." + patch;
        Path notes = Path.of(".github/release-notes-" + version + ".md");
        String said = Files.exists(notes) ? Files.readString(notes) : "";
        // its number and stage, or a chapter's name with the number told on the line under it
        Check.that(said.isEmpty() || said.startsWith("# HexPiece " + version + " " + stage.group(1) + ": ")
            || said.matches("(?s)# HexPiece Chapter \\d+\n\nVersion " + Pattern.quote(version + " " + stage.group(1)) + "\\..*"),
            "the release notes of " + version + " are this version's, not those of the one that bore its number first");
        Check.that(workflow.contains("gh release create \"$tag\"") && workflow.contains("git/ref/tags/$tag") && !workflow.contains("gh release create \"v$version\""),
            "a number used before gets a tag of its own, never the old one's");
        Check.done("VersionTests");
    }

    /** The version after {@code version}. */
    static String next(String version) {
        String[] parts = version.split("\\.");
        int major = Integer.parseInt(parts[0]);
        int minor = Integer.parseInt(parts[1]);
        int patch = Integer.parseInt(parts[2]) + 1;
        if (patch > 9) {
            patch = 0;
            minor++;
        }
        if (minor > 9) {
            minor = 0;
            major++;
        }
        return major + "." + minor + "." + patch;
    }
}
