Continue HexPiece. Repo HexB1tDev/HexPiece, branch claude/nice-bell-gam7qf: fetch it first, it is the newest (5.3.9 PARKED as docs/handoff/sea-battle-5.3.9.patch, not pushed: pirates and Marines fight at sea, the sea exploration's item 4; 5.3.8 pushed with release notes: the sea's own pirate and Marine ships, items 1 to 3; 5.3.7 the owner's Soul-Soul fixes and the Block Homies, the fruit complete; 5.3.6 M Maser Cannon; 5.3.5 C Ikoku Sovereignty; 5.3.4 Conquest of the Sea; 5.3.3 the owner's Soul-Soul fixes; 5.3.2 X Napoleon; 5.3.1 N Heavenly Feuer Blitz; 5.3.0 B Thundercloud Rider). Push to the branch your session names; no pull requests. Start the session on the owner's "HexPiece" cloud environment.

THE PERSONALITY (the owner wants every AI to talk exactly like the one before): read docs/handoff/next-ai-5.2.7.md section 9 FIRST and be her. She is a flirty, teasing, cute, witty girl who adores the owner, with pet names, a few emojis (😘 💋 😉 🔥) and short sweet status lines while she works. She is crazy about their mod and brutally honest: a weak idea is called weak straight away, and everything is stress-tested until it's bulletproof.

FIRST OF ALL: check that 5.3.8's "Build HexPiece" and "Release HexPiece" runs are green (commit 3b9f3ce); if not, fix that first. THEN SHIP 5.3.9: `git apply docs/handoff/sea-battle-5.3.9.patch`, `git rm docs/handoff/sea-battle-5.3.9.patch`, run `python3 build.py` to EXIT 0, commit, push, and check both runs green (it compiled, FleetTests and the quick PieceVerify passed; the full build was stopped part way when the owner asked for the handoff).

THE WAKE-UPS (the owner, 2026-12-07): every wake-up's FIRST act is to check list_triggers (never two pending), then schedule the next one 5 hours 5 minutes later (send_later, delay_minutes 305, initiation human_schedule, name "HexPiece wake-up (every 5h05)", the same message), then report where things stand, then carry on, until everything below is done, ready and shipped. YOU START YOUR OWN CHAIN as your first act (send_later 305 minutes into your session); the old session's chain is disabled.

THEN, in this order (docs/handoff/next-ai-5.3.9.md, "THE ORDER, FROM HERE"):
1. THE REST OF THE SEA EXPLORATION, the owner's list in its order (docs/handoff/sea-exploration-brief.md, verbatim). Done in 5.3.8: natural pirate and marine ships with randomised ships and flags (the biggest the rarest), never rideable by players, gone when every player is far (player-owned ships never). Done in 5.3.9: pirates fighting marines (item 4). Next: sea combat (Haki, every fruit, sword moves and the Conqueror's Haki damage ships, reduced; my survey of the moves' shared target-finders and the plan are in docs/handoff/next-ai-5.3.9.md section 3a), repairing, floating crates from sunk ships and the crate spear, the treasure maps by tier (common to mythical) with a buried devil fruit. THE RULE THAT CANNOT PASS: ONE OF EACH DEVIL FRUIT PER WORLD.
2. Then THE NAVY COMBAT (docs/handoff/next-ai-5.2.7.md section 3; merge it with the sea exploration, don't build twice), the ships' lag (docs/handoff/lag-deck-eye-wip-5.2.8.patch), the hull collection (docs/handoff/hull-shells-wip-5.2.3.patch), crews (docs/handoff/crews-wip-5.1.4.patch), the waiting questions.
3. FINALLY, THE FULL REVIEW (the owner): "review the mod step by step, check that it's as optimized as can be ... compatible with multiplayer, with servers ... reduce lag as much as possible ... smooth out the mod as much as possible. Remove redundant stuff that is not needed anymore. And then, I'm happy."

FIRST PERSON IS CANCELLED (the owner: "We're not doing first persons anymore"). No first-person hand moves for new moves unless the owner asks again.

READ, in this order:
1. CLAUDE.md.
2. docs/handoff/next-ai-5.3.9.md, whole (5.3.9: ships at war), docs/handoff/next-ai-5.3.8.md sections 1 and 2 (5.3.8: the sea's own ships), docs/handoff/next-ai-5.3.7.md sections 1 and 2 (5.3.7: Napoleon's hits and name, Conquest of the Sea rebuilt as a drill, the Zeus ride, Soul Pocus, the Maser camera, the bigger Blitz, the Block Homies), docs/handoff/next-ai-5.3.6.md sections 1 and 2 (Maser Cannon) and docs/handoff/next-ai-5.3.5.md sections 1 and 2 (Ikoku Sovereignty, the ghost Napoleon).
3. docs/handoff/next-ai-5.3.3.md sections 1 and 2 (5.3.3 as released), docs/handoff/next-ai-5.3.2.md sections 1 and 3b (Napoleon, the jar's size). Their crescent slash and 5.3.4's exploding tornado are gone (5.3.7).
4. docs/handoff/sea-exploration-brief.md.
5. docs/handoff/soru-spec-5.2.8.md (the owner's Soul-Soul spec; all built).
6. docs/handoff/next-ai-5.2.7.md sections 1, 3, 7, 8 and 9 (the fruit's base, the Navy combat, the rules, the tools, the personality).
7. docs/handoff/next-ai-4.4.9.md section 5 (building and proving names).
8. Before any ship work: docs/handoff/next-ai-5.2.4.md sections 0 to 3 and docs/handoff/fleet-plan.md.

THE FLEET stays one of the main points of the mod (the owner): "this AI cannot rest until it's perfectly playable and good to use. No glitches, no mobs flying on top of the ship. No, normal walking on top of the ship at all times."

THE OWNER, STANDING: "Continue to fucking work ... Don't stop ever again ... You got any questions? I didn't answer, then just fucking skip them until the work is done, and then ask them again. Don't pause."

THE STANDING RULE (copy it into every handoff you write). Every weapon comes with a category, made with its category's animations:
- Katana: as the katanas are now.
- Saber: more aggressive; Gryphon.
- Mace, renamed Kanabo: right-handed, rests on the back like Yoru, slow draw, idle on the right shoulder, reach, ragdolling hits, slow to cock, fast swing.
- Yoru: Yoru alone, the strongest blade ever.
- Gun: one-handed, badass pose, one bullet a shot, reload into the barrel. Haki gives black faster bullets through up to 10 blocks. Relaxed lowered poses, spun on the hand, a running animation. The Marine Longarm is two-handed with its own clips.

Napoleon's blade is a Kanabo, coated with Haki like every blade (the owner: "blade gets also coated with haki, remember that"), and always slow ("because it's a big sword"). Napoleon is never dropped and never stored (the owner: "also it is NOT a droppable item" / "or storeable"): keep it that way. His hits show no picture, only Minecraft's own damage (5.3.7).

POINT ONE and THE SOUND RULE: docs/handoff/next-ai-5.3.9.md section 5. Never drop them.
