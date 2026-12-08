<script lang="ts">
	import CreatePlayer from "$lib/components/CreatePlayer.svelte";
	import { game } from "$lib/socket.svelte";
	import { primary } from "$lib/talwindstyles";
	import { modals } from "svelte-modals";
    
    const players = $derived(game.dmData?.players ?? []);
    const droppedItems = $derived(game.dmData?.droppedItems ?? []);
    let droppedItemReciever: number | null = $state(null);
    
    function handleOpenCreatePlayer() {
        modals.open(CreatePlayer, { title: "Create Player" })
    }
</script>

<main class="mx-auto flex flex-col gap-4 p-4">
    <div class="flex justify-between">
        <a class={primary} href="/">← Go Back</a>
        
        <div class="flex gap-2">
            <button class={primary} onclick={handleOpenCreatePlayer}>Create Player</button>
            <button class={primary}>Create Item</button>
        </div>
    </div>

    <div class="w-full border p-5">
        <h1 class="text-2xl font-bold text-center">{game.dmData?.campaignSummary.name}</h1>
    </div>

    <div class="w-full border p-5">
        <h1>Players</h1>
        {#each players as player}
            <div class="flex justify-between w-full">
                <p>{player.name}</p>
                <p>Used Slots: {player.inventory.usedSize ?? 0}/{player.inventory.capacity}</p>
            </div>
        {/each}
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
