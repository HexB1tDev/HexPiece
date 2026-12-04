# HexPiece 4.9.5

**Not tested in game yet.** Minecraft can't be started in my sessions, so this is checked off-game only:
- the build passes, with every Minecraft, Forge and GeckoLib name proven, and every test suite passes;
- the decks were walked in simulation on both ships, sailing and turning (DeckTests);
- the guns, sails, anchor and helm were drawn from your models with the game's own code and checked against the definitions.

Only you can test it in game. The first test that matters: two players board one ship as it sails. One steers at the helm, the other
goes down through the hatch, comes back up and fires a gun.

**The old block-built ships are gone, all of them.** Their blocks, items, cannons, commands, NPC ships and wrecks are removed.
- In an existing world, any old ship blocks left behind disappear when the world loads (Minecraft removes blocks it doesn't know).

**Your fleet is in: the Vermilion Wyrm (pirates) and the G-8 Breakwater (Marines).** They are your GeckoLib models, clips and
textures, exactly as you made them.
- **Launching:** take a ship from the new **HexPiece Fleet** creative tab and use it looking at open water.
  - She's launched there, bow the way you look.
  - She won't launch where her hull would hit the ground, a dock or another ship.
  - To remove a ship, use `/kill` on her.
- **Walking on her decks:** her decks, stairs, cabins and hold are her own shapes, not one big invisible box.
  - You walk, run, jump and climb the stairs on her as on the ground, while she sails and turns. You're carried with her.
  - Sneaking keeps you from walking off her edges, as on blocks.
  - Mobs and other players on deck stand on her, are carried with her and bump into her walls the same way.
  - Her hold is dry: no water inside, no underwater fog or blue screen, no drowning, though she sits in the sea. No fish, squid or
    drowned spawn inside her.
  - You can walk off her edge into the sea, and climb back on.
  - Log out on board and you log back in on her deck, where you stood.
- **The helm:** right-click her wheel to take it.
  - **W / S** set more or less sail, one step a press: backed (astern), furled, then three steps of sail. She gathers way slowly and
    loses it a little faster.
  - **A / D** put the rudder over. She turns faster the faster she goes, a little at rest, not at all at anchor.
  - **Space** lets go or weighs the anchor. Setting sail weighs it by itself. At anchor she's brought up hard.
  - **Shift** leaves the helm. You stand on the deck where it was.
  - Her sails, the helm wheel, the rudder and the anchor move as your clips have them.
  - She stops if she runs aground, into a dock or into another ship.
- **The guns:** right-click a gun's station to man it.
  - Look where you want to fire: the gun trains and elevates toward your look, within its own limits.
  - **Left-click** fires. Each barrel fires its own shot, so the Breakwater's triple turrets fire three.
  - The barrel runs back and is reloaded as your clips have it, about 2.25 seconds a shot.
  - The shot is an iron ball that falls as it flies, trailing smoke. It bursts on the ground, a creature or another ship. The burst
    hurts and throws whoever is near, but breaks no blocks. It splashes into the sea if it falls short.
  - With the Conqueror's Haki and Ryou on, the Conqueror's lightning is thrown at the muzzle when you fire and out of the burst where
    it lands.
  - The boom is a real cannon recording (free to use) and is heard far away.

**What isn't in yet** (next, in this order unless you say otherwise):
- Damage and sinking: the ships can't be hurt yet.
- Mobs on deck stand, are carried and collide, but don't yet walk around her decks on their own (they don't find paths on her).
- Rain and snow still fall through her decks (Minecraft draws weather by blocks, and there are none under her deck).

**A question for you:** should the fleet later have NPC crews, with the Wyrm for pirates and the Breakwater for Marines, like the old
NPC ships?

**One small change to your clips:** on the Breakwater at full sail, her sway is drawn about a tenth smaller. Otherwise her deck, at
its widest, would rise and fall a little more than a pixel away from where people's feet stand on it. The Wyrm sways exactly as
you made her.
