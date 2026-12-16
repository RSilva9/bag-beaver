# 07/12/26
- Made functioning connection to backend (can join campaigns as player and DM, create players and see the playerlist update in real time)
- Created simple prototype views for both DM and player (main menu, campaign view).

# 08/12/26
- Added feature: create items and assign them to players during creation(only if they have enough space available).
- Added feature: create bags (same as items but with a linked inventory).
    - TODO: Make feature to assign items to specific player bags instead of players themselves.
- Added a modal to view a player's inventory as DM.

# 09/12/26
- Merged create item and create bag functions.
- Changed "DroppedItems" to "FreeItems".
- Added feature to assign a free item to a player.

# 10/12/26
- Added a modal that pops up when sending an item to a player.
    - Allows the possibility to select a player's specific bag to send the item to.
- Added bag navigation in DM view.
- Added feature to discard items.
- Added feature to move items in between bags.
- Added feature to transfer items to other players (also lets you select their specific bag).

# 11/12/26
- Fixed bag selection bug when transfering items (now correctly checks available capacity).
- Fixed bag selection bug when moving items in beteween bags.
- Fixed bag selection bug when giving free items to players.
    - Added function to select a specific bag when giving free items to players.
- Added player view of inventory.
    - Player can now move items between bags and drop items.

# 12/12/26
- Added BagSummary and changed PlayerSummary to reflect backend changes.
- Modified Inventory component to work both in DM and Player view.
    - DM now maps game.dmData.players to PlayerSummary in order to use a single list for the whole component.
- Fixed multiple bugs related to item transfering.

# 13/12/26
- Fixed session bug: now properly displays campaign list when going back to menu after refreshing page.
- Fixed another session bug: data is now properly restored after refreshing page. 
- Added discard and drop features in player view.

# 15/12/26
- Changed "CAPACITY_UPDATED" to "PLAYER_UPDATED" to recieve the full PlayerSummary rather than the new capacity.
    - This fixed the bag desync when transfering items after a new bag was created.

# 16/12/26
- Added css classes for most things (looks almost as cool as intended).
- Changed "Go Back" button behaviour so it clears the game data.
- Added functions to equip/unequip and holster/unholster items.
- Added button to discard FreeItems.
- Added feature to edit an item's name and description (both for DM and player).
- Added equip/holster indicator.
- Added confirm button on discard.

## TODO
- Add tunnel thingy (ngrok?).
- Add spanish translation.