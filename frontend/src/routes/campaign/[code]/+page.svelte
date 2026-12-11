<script lang="ts">
	import { goto } from "$app/navigation";
	import Inventory from "$lib/components/Inventory.svelte";
	import { game, send } from "$lib/socket.svelte";
	import { primary, secondary } from "$lib/talwindstyles";
	import type { Item, Player, PlayerSummary, Inventory as TInventory } from "$lib/types";
	import { modals } from "svelte-modals";

    let inventory = $derived<TInventory | null>(game.player?.inventory ?? null)
    let items = $derived(inventory?.items.filter(i => !i.bag));
    let bags = $derived(inventory?.items.filter(i => i.bag));
    let itemToMove = $state<Item | null>(null);
    let destinationInventory = $state<TInventory | null>(null);
    let destinationPlayer = $state<Player | null>(null);
    let itemToTransfer = $state<Item | null>(null);

    function returnToMenu() {
        localStorage.clear();
        goto("/");
    }

    function handleOpenInventory(inventoryId: number) {
        modals.open(Inventory, { ownerId: game.player?.id, inventoryId, isBag: true })
    }

    function handleMoveItem(item: Item) {
        itemToMove = item;
    }

    function confirmMoveItem() {
        if(itemToMove === null) return;

        send('TRANSFER_ITEM', {
            campaignCode: game.campaignCode,
            giverId: inventory?.id,
            getterId: destinationInventory?.id,
            itemId: itemToMove?.id
        })

        itemToMove = null;
        destinationInventory = null;
    }

    function handleDiscardItem(itemId: number) {
        send('DISCARD_ITEM', {
            campaignCode: game.campaignCode,
            itemId
        });
    }

    function handleTransferItem(item: Item) {
        itemToTransfer = item;
    }

    function confirmTransferItem() {
        if(itemToTransfer === null) return;

        send('TRANSFER_ITEM', {
            campaignCode: game.campaignCode,
            giverId: inventory?.id,
            getterId: destinationInventory?.id,
            itemId: itemToTransfer.id
        })

        itemToTransfer = null;
        destinationInventory = null;
        destinationPlayer = null;
    }

    function enoughSpace(available: number, item: Item): boolean {
        return available >= item.size;
    }

    // TODO: ADD BAGS TO PLAYERSUMMARY
    function playerHasEnoughSpace(player: PlayerSummary): boolean {
        return enoughSpace(player.max - player.used, itemToTransfer!) 
        || player.inventory.items.filter(i => i.bag !== null).some(b => enoughSpace(b.bag!, itemToTransfer!)); 
    }

</script>

<main class="mx-auto flex flex-col gap-4 p-4">
    <nav class="flex w-full">
        <button onclick={returnToMenu} class={primary}>← Go Back</button>
    </nav>
    
    {#if game.player}
        <p>Joined as <strong>{game.player.name}</strong></p>
        <table class="table-fixed text-left">
                <colgroup>
                    <col style="width: 25%">
                    <col style="width: 35%">
                    <col style="width: 25%">
                    <col style="width: 15%">
                </colgroup>
                <thead>
                    <tr>
                        <th class="py-2 pr-4">Item</th>
                        <th class="py-2 pr-4">Description</th>
                        <th class="py-2 pr-4">Size</th>
                        <th class="py-2">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {#each items as item}
                        <tr>
                            <td class="py-2 pr-4">{item.name}</td>
                            <td class="py-2 pr-4">{item.description}</td>
                            <td class="py-2 pr-4">{item.size}</td>
                            <td class="py-2">
                                <div class="flex gap-2">
                                    <button class={primary} onclick={() => handleDiscardItem(item.id)}>Discard</button>
                                    <button class={primary} >Transfer</button>
                                    <button class={primary} onclick={() => handleMoveItem(item)}>Move</button>
                                    <button class={primary}>Drop</button>
                                </div>
                            </td>
                        </tr>
                    {/each}
                </tbody>
            </table>
            <hr class="my-5">
            <h2 class="text-xl">Bags</h2>
            <table class="table-fixed text-left">
                <colgroup>
                    <col style="width: 25%">
                    <col style="width: 35%">
                    <col style="width: 10%">
                    <col style="width: 10%">
                    <col style="width: 15%">
                </colgroup>
                <thead>
                    <tr>
                        <th class="py-2 pr-4">Item</th>
                        <th class="py-2 pr-4">Description</th>
                        <th class="py-2 pr-4">Size</th>
                        <th class="py-2 pr-4">Capacity</th>
                        <th class="py-2">Actions</th>
                    </tr>
                </thead>
                <tbody>
                    {#each bags as bag}
                        <tr>
                            <td class="py-2 pr-4">{bag.name}</td>
                            <td class="py-2 pr-4">{bag.description}</td>
                            <td class="py-2 pr-4">{bag.size}</td>
                            <td class="py-2 pr-4">{bag.bag?.used}/{bag.bag?.capacity}</td>
                            <td class="py-2">
                                <div class="flex gap-2">
                                    <button class={primary}>Discard</button>
                                    <button class={primary}>Transfer</button>
                                    <button class={primary} onclick={() => handleOpenInventory(bag.id!)}>Open</button>
                                    <button class={primary}>Drop</button>
                                </div>
                            </td>
                        </tr>
                    {/each}
                </tbody>
            </table>
    {/if}
</main>

{#if itemToMove !== null}
    <div role="dialog" aria-modal="true" aria-label="Drop item note" class="modal z-10">
        <div class="backdrop pointer-events-auto"></div>
        <form class="contents relative z-10" onsubmit={(event) => {
            event.preventDefault();
            confirmMoveItem();
        }}>
            <select bind:value={destinationInventory}>
                {#each bags?.filter(b => b.bag?.id !== inventory?.id && enoughSpace(b.bag!, itemToMove!)) as bag}
                    <option value={bag?.bag}>
                        {bag.name}
                    </option>
                {/each}
            </select>
            <div class="actions">
                <button type="button" class={secondary} onclick={() => itemToMove = null}>Cancel</button>
                <button type="submit" class={primary}>Move</button>
            </div>
        </form>
    </div>
{/if}


{#if itemToTransfer !== null}
    <div role="dialog" aria-modal="true" aria-label="Drop item note" class="modal z-10">
        <div class="backdrop pointer-events-auto"></div>
        <form class="contents relative z-10" onsubmit={(event) => {
            event.preventDefault();
            confirmTransferItem();
        }}>
            <select bind:value={destinationPlayer}>
                {#each game.party?.filter(p => p.id !== game.player?.id) as play}
                    {#if playerHasEnoughSpace(play)}
                        <option value={play}>
                            {play.name}
                        </option>
                    {/if}
                {/each}
            </select>
            {#if destinationPlayer}
                <select bind:value={destinationInventory}>
                    {#if enoughSpace(destinationPlayer.inventory!)}
                        <option value={game.dmData?.players.find(p => p.id === destinationPlayer?.id)?.inventory}>
                            {game.dmData?.players.find(p => p.id === destinationPlayer?.id)?.inventory.name}
                        </option>
                    {/if}
                    {#each game.dmData?.players.find(p => p.id === destinationPlayer?.id)?.
                        inventory.items.filter(i => i.bag !== null && enoughSpace(i.bag!)) as bag}
                        {#if !itemToTransfer.bag}
                            <option value={bag?.bag}>
                                {bag.name}
                            </option>
                        {/if}
                    {/each}
                </select>
            {/if}
            <div class="actions">
                <button type="button" class={secondary} onclick={() => itemToTransfer = null}>Cancel</button>
                <button type="submit" class={primary}>Transfer</button>
            </div>
        </form>
    </div>
{/if}
