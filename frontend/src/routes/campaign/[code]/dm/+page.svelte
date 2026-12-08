<script lang="ts">
	import { goto } from "$app/navigation";
	import CreateItem from "$lib/components/CreateItem.svelte";
	import CreatePlayer from "$lib/components/CreatePlayer.svelte";
	import Inventory from "$lib/components/Inventory.svelte";
	import { game } from "$lib/socket.svelte";
	import { primary } from "$lib/talwindstyles";
	import { modals } from "svelte-modals";
    
    const players = $derived(game.dmData?.players ?? []);
    const droppedItems = $derived(game.dmData?.droppedItems ?? []);
    let droppedItemReciever: number | null = $state(null);
    
    function handleOpenCreatePlayer() {
        modals.open(CreatePlayer)
    }

    function handleOpenCreateItem() {
        modals.open(CreateItem)
    }

    function handleOpenPlayerInventory(inventoryId: number) {
        modals.open(Inventory, { inventoryId })
    }

    function returnToMenu() {
        localStorage.clear();
        goto("/");
    }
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
        <h1>Dropped Items</h1>
        {#each droppedItems as item}
            <div class="flex justify-between">
                {item.item.name}
                Size: {item.item.size}
                <select bind:value={droppedItemReciever}>
                    {#each players as player}
                        <option value={player.id}>
                            {player.name}
                        </option>
                    {/each}
                </select>
                <button class={primary}>Give</button>
            </div>
        {/each}
    </div>

</main>
