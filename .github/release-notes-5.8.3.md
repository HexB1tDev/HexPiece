# HexPiece 5.8.3: a ship that sails into you pushes you out of her side

**Not tested in game yet.** The build and every test suite pass. Only you can launch it.

- **A ship that sails or turns into you pushes you out of her side.** Until now, when a ship's own movement swept her hull into someone who was not aboard her, nothing moved them out. That happened to:
  - a swimmer at her side as she turned;
  - someone on a dock as she came alongside;
  - someone pressed against her tall side after jumping from another ship.

  Her planks were left inside them, and anyone more than a hair inside a plank could walk straight through it into her. Now she pushes them out the shortest way that keeps them outside her, as a shulker box pushes:
  - players are pushed by their own game;
  - mobs are pushed by the server.
- **Squeezed between two ships, you go where there is room.** A push never shoves you into another ship. If the two hulls leave no room sideways, you slide up or down along them to where the gap is wider.
- **A swimmer at her stern is no longer dragged along.** A long ship's stern swings fast when she turns hard: over half a block a tick on the Breakwater. A swimmer there could end up counted as aboard and carried along with her. Now they are pushed clear of her.
- **Jumping from ship to ship, tested.** A new test has players sprint-jump between two ships sailing side by side while one turns, at three gaps and in both tick orders:
  - 73 of 90 jumps land on the other deck;
  - the other 17 hit the Wyrm's side, which is taller than a jump, and drop into the sea between the ships.

  Before this version, those 17 hung inside her planks.
- **Swimmers around every ship, tested.** Every ship sails at the fleet's top speed, straight and turning her hardest both ways, through swimmers all around her: 55,448 pushes, and no one ever ends up inside her or taken into her.
