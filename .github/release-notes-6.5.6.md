# HexPiece 6.5.6: Sea Living's shopping list, pinned to the screen

## Plans for any number
- A plan in Sea Living can now be made for more than one: the plus and minus at the foot of the plan page set how many dishes or
  pieces (up to 64) or whole outfits (up to 16) it is for, and every step, batch and leftover follows.
- When a plan is longer than its page, the steps and the things still to find share the page (the things to find always keep at
  least two lines), and each list ends with how many more there are.

## The pinned list
- "Pin to screen" puts the plan on the HUD as a shopping list, in the screen's top left corner: the dish, piece or outfit and how
  many, each raw thing it takes with how many are held against how many are needed, and how many steps of making follow. The list
  follows every pickup, craft and container, and once everything is in hand it says so.
- Things already in hand are marked with a plus and turn green; "Missing only" (on by default) leaves them off the list so only what
  is still to be found remains. "Hide" takes the list off the screen without unpinning it, and "Unpin" clears it. Pinning the same
  page for a different number updates the list.
- The pinned list is kept with the player in each world, through death and logging out, as the bookmarks are; whether it is shown
  and whether it lists only what is missing are kept with the book's other settings. The book's opening page links to the page
  pinned.
- The list never takes more than half the screen's height: on a small window it lists fewer things and counts the rest.
- The list is not drawn over menus, and hides with the rest of the HUD.
