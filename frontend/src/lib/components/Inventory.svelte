<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { field, input, primary, secondary } from "$lib/talwindstyles";
	import type { ModalProps } from "svelte-modals";

    interface InventoryProps extends ModalProps {
        inventoryId: number
    }

    const {
        isOpen,
        close,

        inventoryId
    }: InventoryProps = $props();

    let player = $derived(game.dmData?.players.find(p => p.inventory.id === inventoryId));
    let items = $derived(player?.inventory.items.filter(i => i.bag === null) ?? []);
    let bags = $derived(player?.inventory.items.filter(i => i.bag !== null) ?? []);
    let note = $state("");
    let itemIdToDrop = $state<number | null>(null);
    
    function handleDropItem(itemId: number) {
        note = "";
        itemIdToDrop = itemId;
    }

    function confirmDropItem() {
        if (itemIdToDrop === null) return;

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
            <h2 class="text-xl">{player?.inventory.name}</h2>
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
                                    <button class={primary}>Discard</button>
                                    <button class={primary}>Transfer</button>
                                    <button class={primary}>Move</button>
                                    <button class={primary}
                                        onclick={() => handleDropItem(item.id)}
                                    >Drop</button>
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
                                    <button class={primary}>Move</button>
                                    <button class={primary}
                                        onclick={() => handleDropItem(bag.id)}
                                    >Drop</button>
                                </div>
                            </td>
                        </tr>
                    {/each}
                </tbody>
            </table>
            <div class="actions">
                <button class={primary}>Create</button>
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
