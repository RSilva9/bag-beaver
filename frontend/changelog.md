# 07/12/26
- Made functioning connection to backend (can join campaigns as player and DM, create players and see the playerlist update in real time)
- Created simple prototype views for both DM and player (main menu, campaign view).

# 08/12/26
- Made feature: create items and assign them to players during creation(only if they have enough space available).
- Made feature: create bags (same as items but with a linked inventory).
    - TODO: Make feature to assign items to specific player bags instead of players themselves.
- Made modal to view a player's inventory as DM.

# 09/12/26
- Merged create item and create bag functions.
- Changed "DroppedItems" to "FreeItems".
- Added function to assign a free item to a player.
    - TODO: All selects show the same name after selecting it, looks ugly (FIX!).
