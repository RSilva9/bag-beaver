<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { field, input, primary } from "$lib/talwindstyles";
	import type { ModalProps } from "svelte-modals";

    interface InventoryProps extends ModalProps {
        inventoryId: number
    }

    const {
        isOpen,
        close,

        inventoryId
    }: InventoryProps = $props();

    let player = game.dmData?.players.find(p => p.inventory.id === inventoryId);
    let items = player?.inventory.items.filter(i => i.bag === null);
    let bags = player?.inventory.items.filter(i => i.bag !== null);
    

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
                                    <button class={primary}>Move</button>
                                    <button class={primary}>Drop</button>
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
