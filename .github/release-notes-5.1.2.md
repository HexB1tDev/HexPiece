# HexPiece 5.1.2

**Not tested in game yet.** The build and every test suite pass. Next part of your pack's prompt: **the shipwright**, "the
survival entry point to sailing": you visit the dock, look at a starter, buy it, take the helm, come back for a refit, then
trade up to a bigger hull.

## Where to find one

- **The harbour and fishing villages** now have a **shipwright's yard** at the end of the road: a slipway with a hull's
  skeleton on it (keel, ribs, stem and stern posts), stacked timber, a workbench and a lamp. The shipwright stands at the
  front of the yard and stays there.
- Shipwrights also turn up among the townsfolk who wander about, as before.
- Operators can place one with **/hexpiece spawn shipwright** (they stay where you put them).

## The counter

Talk to a shipwright and pick **"Let's talk ships."** (shipwrights only, at the top of the list). The counter opens in the
same parchment style as the hammer's menu. On the left, the hull itself slowly turns, drawn by her own model (her sails set,
her flags flying). Drag it to turn her by hand. It has three tabs:

- **Buy a starter**: the Cinderfin Sloop (pirate) or the Tern Patrol Cutter (Marine). For each one it lists faction, class,
  hull size, seats, gun mounts, berths and chests (all empty: kits fit them), sail plan, handling under full sail, price
  and berth. **Buy & launch** pays in materials (a sloop: 20 planks, 4 iron, 1 gold) and launches her **owned by you,
  anchored, at the yard's berth**. The berth is the nearest open water within 40 blocks where her whole hull fits and the air
  over her decks and masts is clear, with her bow pointing out to sea. The chat says where she is moored. If there is no
  such water, the button is greyed and says why, and nothing is paid.
- **Refit my ship**: your own ship lying within 48 blocks of the yard. **Open the refit** opens the hammer's whole menu
  (fittings, rig and topsail, look, paint, flag) without needing the hammer, while you stand by the shipwright. The
  Shipwright's Hammer itself is for sale here too (3 iron ingots, 2 planks), to work on her anywhere.
- **Commission**: her line's next hull (sloop → brig → flagship). It shows that hull's facts and its price **less a
  trade-in for your old one** (the pack's catalog: 55% of her price, less if she's damaged). It also says what the new hull
  asks of your renown, and what goes with her (name, flag, paint, chests, fittings).

Every greyed button says why beside it: not enough materials, no berth, no ship at the dock, not enough renown, someone at
the helm, or she's still moving.

## Renown for the bigger hulls

As the pack's catalog asks, a brig asks a **20,000,000 bounty or a Lieutenant's honor**, and a flagship a **100,000,000
bounty or a Captain's honor**. Creative skips this. Both numbers are server settings (`serverconfig/hexpiece-server.toml`,
section `shipyard`; 0 turns it off). This now applies to trading up with the hammer too, and so does the trade-in allowance.

## Next

1. Your test reports of 5.0.4 to 5.1.2 first, whenever you send them.
2. The rest of the pack's prompt, step by step: crew names on the ship panel, an aggregated cargo screen, component damage
   and repair with the hammer.
