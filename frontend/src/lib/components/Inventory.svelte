<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { field, input, primary, secondary } from "$lib/talwindstyles";
	import { modals, type ModalProps } from "svelte-modals";
    import Inventory from '$lib/components/Inventory.svelte';
	import type { Item } from "$lib/types";

    interface InventoryProps extends ModalProps {
        ownerId: number | null;
        inventoryId: number;
        isBag: boolean;
    }

    const {
        isOpen,
        close,

        ownerId,
        inventoryId,
        isBag
    }: InventoryProps = $props();

    let player = $derived(
        ownerId ?
        (game.dmData?.players.find(p => p.id === ownerId))
        :
        game.dmData?.players.find(p => p.inventory.id === inventoryId));
    let inventory = $derived(
        isBag ?
        (player?.inventory.items.find(i => i.id === inventoryId)?.bag)
        :
        player?.inventory);
    let items = $derived(inventory?.items.filter(i => i.bag === null));
    let bags = $derived(player?.inventory.items.filter(i => i.bag !== null));
    let note = $state<string>("");
    let itemIdToDrop = $state<number | null>(null);
    let itemIdToMove = $state<number | null>(null);
    let itemToTransfer = $state<Item | null>(null);
    let destinationPlayerId = $state<number | null>(null);
    let destinationBagId = $state<number | null>(null);

    function handleDiscardItem(itemId: number) {
        send('DISCARD_ITEM', {
            campaignCode: game.dmData?.campaignSummary.code,
            itemId
        });
    }

    function handleTransferItem(item: Item) {
        itemToTransfer = item;
    }

    function confirmTransferItem() {
        if(itemToTransfer === null) return;

        console.log(inventory?.id);
        console.log(destinationBagId);
        console.log(itemIdToMove);

        send('TRANSFER_ITEM', {
            campaignCode: game.dmData?.campaignSummary.code,
            giverId: inventory?.id,
            getterId: destinationBagId,
            itemId: itemToTransfer.id
        })

        itemToTransfer = null;
        destinationBagId = null;
        destinationPlayerId = null;
    }

    function handleMoveItem(itemId: number) {
        itemIdToMove = itemId;
    }

    function confirmMoveItem() {
        if(itemIdToMove === null) return;

        send('TRANSFER_ITEM', {
            campaignCode: game.dmData?.campaignSummary.code,
            giverId: inventory?.id,
            getterId: destinationBagId,
            itemId: itemIdToMove
        })

        itemIdToMove = null;
        destinationBagId = null;
    }
    
    function handleDropItem(itemId: number) {
        note = "";
        itemIdToDrop = itemId;
    }

    function confirmDropItem() {
        if(itemIdToDrop === null) return;

        send('DROP_ITEM', {
            campaignCode: game.dmData?.campaignSummary.code,
            playerId: player?.id,
            itemId: itemIdToDrop,
            note
        })

        itemIdToDrop = null;
        note = "";
    }
</script>

{#if isOpen}
    <div role="dialog" class="modal">
        <div class="contents">
            <h1 class="text-2xl">{player?.name}</h1>
            <hr class="my-5">
            <h2 class="text-xl">{inventory?.name}</h2>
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
                                    <button class={primary} onclick={() => handleTransferItem(item)}>Transfer</button>
                                    <button class={primary} onclick={() => handleMoveItem(item.id)}>Move</button>
                                    <button class={primary} onclick={() => handleDropItem(item.id)}>Drop</button>
                                </div>
                            </td>
                        </tr>
                    {/each}
                </tbody>
            </table>
            {#if !isBag}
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
                                        <button class={primary} onclick={() => handleDiscardItem(bag.id)}>Discard</button>
                                        <button class={primary} onclick={() => handleTransferItem(bag)}>Transfer</button>
                                        <button class={primary} onclick={() =>  {
                                            if(bag.bag) {
                                                modals.open(Inventory, { ownerId: player?.id, inventoryId: bag.id, isBag: true })
                                            }}}>Open</button>
                                        <button class={primary} onclick={() => handleDropItem(bag.id)}>Drop</button>
                                    </div>
                                </td>
                            </tr>
                        {/each}
                    </tbody>
                </table>
            {/if}
            <div class="actions">
                <button class={primary} onclick={close}>Close</button>
            </div>
        </div>
    </div>
{/if}

{#if itemIdToDrop !== null}
    <div role="dialog" aria-modal="true" aria-label="Drop item note" class="modal z-10">
        <div class="backdrop pointer-events-auto"></div>
        <form class="contents relative z-10" onsubmit={(event) => {
            event.preventDefault();
            confirmDropItem();
        }}>
            <label for="drop-note" class={field}>
                Note
                <input
                    id="drop-note"
                    type="text"
                    class={input}
                    bind:value={note}
                />
            </label>
            <div class="actions">
                <button type="button" class={secondary} onclick={() => itemIdToDrop = null}>Cancel</button>
                <button type="submit" class={primary}>Drop</button>
            </div>
        </form>
    </div>
{/if}

{#if itemIdToMove !== null}
    <div role="dialog" aria-modal="true" aria-label="Drop item note" class="modal z-10">
        <div class="backdrop pointer-events-auto"></div>
        <form class="contents relative z-10" onsubmit={(event) => {
            event.preventDefault();
            confirmMoveItem();
        }}>
            <select bind:value={destinationBagId}>
                {#if isBag}
                    <option value={player?.inventory.id}>
                        {player?.inventory.name}
                    </option>
                {/if}
                {#each bags?.filter(b => b.bag?.id !== inventory?.id) as bag}
                    <option value={bag?.bag?.id}>
                        {bag.name}
                    </option>
                {/each}
            </select>
            <div class="actions">
                <button type="button" class={secondary} onclick={() => itemIdToMove = null}>Cancel</button>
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
            <select bind:value={destinationPlayerId}>
                {#each game.dmData?.players as player}
                    <option value={player.id}>
                        {player.name}
                    </option>
                {/each}
            </select>
            {#if destinationPlayerId}
                <select bind:value={destinationBagId}>
                    <option value={game.dmData?.players.find(p => p.id === destinationPlayerId)?.inventory.id}>
                        {game.dmData?.players.find(p => p.id === destinationPlayerId)?.inventory.name}
                    </option>
                    {#each game.dmData?.players.find(p => p.id === destinationPlayerId)?.
                        inventory.items.filter(i => i.bag !== null && (i.bag.capacity - i.bag.used) >= itemToTransfer?.size!) as bag}
                        <option value={bag?.bag?.id}>
                            {bag.name}
                        </option>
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

