<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { field, input, primary } from "$lib/talwindstyles";
    
    const {
        isOpen,
        close
    } = $props();

    let itemName: string = $state('');
    let itemDescription: string = $state('');
    let itemSize: number = $state(0);
    let bagCapacity: number = $state(0);
    let giveToPlayer: boolean = $state(false);
    let isBag: boolean = $state(false);
    let selectedPlayer: number | null = $state(null)
    let filteredPlayers = $derived(
        (game.dmData?.players ?? []).filter(
            p => p.inventory.capacity - p.inventory.used >= itemSize
        )
    );

    function handleCreateItem() {
        const campaignCode = game.dmData?.campaignSummary.code;
        
        if(selectedPlayer){
            send('GRANT_ITEM_TO_PLAYER', { 
                campaignCode,
                itemName,
                itemDescription,
                itemSize,
                playerId: selectedPlayer,
                ...(isBag ? { bagCapacity } : {})
            });
        } else {
            if(isBag) {
                send('CREATE_BAG', { 
                    campaignCode,
                    itemName,
                    itemDescription,
                    itemSize,
                    bagCapacity
                });
            } else {
                send('CREATE_ITEM', { 
                    campaignCode,
                    itemName,
                    itemDescription,
                    itemSize
                });
            }
        }

        itemName = '';
        itemDescription = '';
        itemSize = 0;
        selectedPlayer = null;

        close();
    }

</script>

{#if isOpen}
    <div role="dialog" class="modal">
        <div class="contents">
            <h1 class="font-bold text-center text-2xl">Create Item</h1>
            <div class="my-4">
                <label for="name" class={field}>
                    Item Name
                    <input 
                        type="text" 
                        name="name" 
                        class={input}
                        bind:value={itemName}
                    />
                </label>
                <label for="description" class={field}>
                    Item Description
                    <input 
                        type="text" 
                        name="description" 
                        class={input}
                        bind:value={itemDescription}
                    />
                </label>
                <label for="size" class={field}>
                    Item Size
                    <input 
                        type="number" 
                        min={0} 
                        name="size" 
                        class={input}
                        bind:value={itemSize}
                    />
                </label>
                <label for="bag" class="flex gap-2">
                    Is bag
                    <input 
                        type="checkbox" 
                        name="bag" 
                        class={input}
                        bind:checked={isBag}
                        onchange={() => bagCapacity = 0}
                    />
                </label>
                <label for="give" class="flex gap-2">
                    Give to player
                    <input 
                        type="checkbox" 
                        name="give" 
                        class={input}
                        bind:checked={giveToPlayer}
                        onchange={() => selectedPlayer = null}
                    />
                </label>
                {#if isBag}
                    <label for="bagCapacity" class={field}>
                    Bag capacity
                    <input 
                        type="number" 
                        min={0} 
                        name="bagCapacity" 
                        class={input}
                        bind:value={bagCapacity}
                    />
                </label>
                {/if}
                {#if giveToPlayer}
                    <label for="player" class={field}>
                        Give to player
                        <select bind:value={selectedPlayer} class={input}>
                            {#each filteredPlayers as player}
                                <option value={player.id}>
                                    {player.name}
                                </option>
                            {/each}
                        </select>
                    </label>
                {/if}
            </div>
            <div class="actions">
                <button onclick={handleCreateItem} class={primary}>Create</button>
            </div>
        </div>
    </div>
{/if}
