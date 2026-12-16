# TODO

## Handlers
-[x] Figure out player creation flow

-[x] Make all other player handlers

-[x] Make all item handlers

-[x] Make all inventory handlers

-[x] Make sure every handler has a socket response

-[x] Make every protocol case use a handler

# CHANGELOG
## 22/11/26
- Fixed changeItemSize bug where available size was wrongfully calculated.
- Fixed dropItem bug where player could drop an item they didn't own.
- Added old session deletion when reconnecting to avoid duplicates.
- Fixed multiple handler bugs and changed functions so that they return DTOs.

## 07/12/26
- Fixed broadcasting error when sending player list to players and DM.
  - DM's payload had a mapping error due to lazy item load.
- Fixed session resuming.
  - There is now a second record that stores tokens in memory, used to rejoin when refreshing site or losing connection.

## 08/12/26
- Changed item model to correctly be linked to an inventory.
- Added function to create bags (creates item + inventory and links them).

## 09/12/26
- Merged create item and create bag functions.
- Changed "DroppedItems" to "FreeItems" to better reflect their use.

## 11/12/26
- Changed createItem's item assignment to target inventory instead of player.

## 12/12/26
- Added BagSummary to represent bag data for players.
- Changed PlayerSummary to include BagSummary.

## 13/12/26
- Added dmSecret to dm resume payload, added campaignCode to player resume payload.

## 15/12/26
- Changed broadcastCapacity to broadcastInventoryChange to send the player rather than their capacity.

## 16/12/26
- Added changeItemEquipStatus function to manage equipped and holstered items.
- Moved discardItem function into itemService to enable freeItem discarding.
- Fixed item name and description not changing (missing Transactional annotation).