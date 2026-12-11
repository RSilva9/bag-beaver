<script lang="ts">
	import { goto } from "$app/navigation";
	import CreateItem from "$lib/components/CreateItem.svelte";
	import CreatePlayer from "$lib/components/CreatePlayer.svelte";
	import Inventory from "$lib/components/Inventory.svelte";
	import { game, send } from "$lib/socket.svelte";
	import { field, input, primary, secondary } from "$lib/talwindstyles";
	import type { Player, Inventory as PlayerInventory } from "$lib/types";
	import { modals } from "svelte-modals";
    
    const players = $derived(game.dmData?.players ?? []);
    const freeItems = $derived(game.dmData?.freeItems ?? []);
    let freeItemReceiver: Player | null = $state(null);
    let receiverInventories: PlayerInventory[] | null = $state(null);
    let receiverInventoryId: number | null = $state(null);
    let itemToGive: number | null = $state(null);
    
    function handleOpenCreatePlayer() {
        modals.open(CreatePlayer)
    }

    function handleOpenCreateItem() {
        modals.open(CreateItem)
    }

    function handleOpenPlayerInventory(inventoryId: number) {
        modals.open(Inventory, { ownerId: null, inventoryId, isBag: false })
    }

    function handlePickUpItem(itemId: number) {
        itemToGive = itemId;
    }

    function confirmPickup() {
        if(itemToGive === null || freeItemReceiver === null) return;

        send('PICK_UP_ITEM', {
            campaignCode: game.dmData?.campaignSummary.code,
            playerId: freeItemReceiver.id,
            inventoryId: receiverInventoryId,
            itemId: itemToGive
        })

        itemToGive = null;
        freeItemReceiver = null;
    }

    function returnToMenu() {
        localStorage.clear();
        goto("/");
    }

    $effect(() => {
        if (!freeItemReceiver) {
            receiverInventories = null;
            return;
        }

        const bagInventories = freeItemReceiver.inventory.items
            .map((item) => item.bag)
            .filter((bag): bag is PlayerInventory => bag !== null && bag !== undefined);

        receiverInventories = [freeItemReceiver.inventory, ...bagInventories];
    })

</script>

<main class="mx-auto flex flex-col gap-4 p-4">

    <nav class="flex justify-between">
        <button class={primary} onclick={returnToMenu}>← Go Back</button>
        
        <div class="flex gap-2">
            <button class={primary} onclick={handleOpenCreatePlayer}>Create Player</button>
            <button class={primary} onclick={handleOpenCreateItem}>Create Item</button>
        </div>
    </nav>

    <div class="w-full border p-5">
        <h1 class="text-2xl font-bold text-center">{game.dmData?.campaignSummary.name}</h1>
    </div>

    <div class="w-full border p-5">
        <h1>Players</h1>
        <div class="flex flex-col gap-2">
            {#each players as player}
                <div class="flex justify-between w-full">
                    <div class="flex gap-5">
                        <p>{player.name}</p>
                        <p>Used Slots: {player.inventory.used ?? 0}/{player.inventory.capacity}</p>
                    </div>
                    <div class="flex gap-2">
                        <button class={primary} onclick={() => handleOpenPlayerInventory(player.inventory.id)}>View Inventory</button>
                        <button class={primary}>View Character Sheet</button>
                    </div>
                </div>
            {/each}
        </div>
    </div>

    <div class="w-full border p-5">
        <h1>Free Items</h1>
        <div class="flex flex-col gap-2">
            {#each freeItems as item}
                <div class="flex justify-between w-full">
                    <div class="flex gap-5">
                        <p>{item.item.name}</p>
                        <p>Size: {item.item.size}</p>
                        <p>{item.note}</p>
                    </div>
                    <button class={primary} onclick={() => handlePickUpItem(item.item.id)}>Give</button>
                </div>
            {/each}
        </div>
    </div>

</main>

{#if itemToGive !== null}
    <div role="dialog" aria-modal="true" aria-label="Drop item note" class="modal z-10">
        <div class="backdrop pointer-events-auto"></div>
        <form class="contents relative z-10" onsubmit={(event) => {
            event.preventDefault();
            confirmPickup();
        }}>
            <select bind:value={freeItemReceiver}>
                {#each players as player}
                    <option value={player}>
                        {player.name}
                    </option>
                {/each}
            </select>
            <select bind:value={receiverInventoryId}>
                {#each receiverInventories as inventory}
                    <option value={inventory.id}>
                        {inventory.name}
                    </option>
                {/each}
            </select>
            <div class="actions">
                <button type="button" class={secondary} onclick={() => {
                    itemToGive = null
                    freeItemReceiver = null
                }}>Cancel</button>
                <button type="submit" class={primary}>Give</button>
            </div>
        </form>
    </div>
{/if}
