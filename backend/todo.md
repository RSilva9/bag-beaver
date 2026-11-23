# TODO

## Handlers
-[x] Figure out player creation flow

-[x] Make all other player handlers

-[x] Make all item handlers

-[x] Make all inventory handlers

-[x] Make sure every handler has a socket response

-[x] Make every protocol case use a handler

-[ ] asdasdasd

# CHANGELOG
## 22/11/26
- Fixed changeItemSize bug where available size was wrongfully calculated.
- Fixed dropItem bug where player could drop an item they didn't own.
- Added old session deletion when reconnecting to avoid duplicates.
- Fixed multiple handler bugs and changed functions so that they return DTOs.