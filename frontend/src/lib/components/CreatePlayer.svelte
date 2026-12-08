<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { field, input, primary } from "$lib/talwindstyles";
    import type { ModalProps } from "svelte-modals";

    interface Props extends ModalProps {
        title: string;
    }

    const {
        isOpen,
        close,
        title
    }: Props = $props();

    let playerName: string = $state('');
    let inventoryCapacity: number = $state(0);

    function handleCreatePlayer() {
        const campaignCode = game.dmData?.campaignSummary.code;
        
        send('CREATE_PLAYER', { 
            campaignCode,
            playerName,
            inventoryCapacity 
        });
        playerName = '';
        inventoryCapacity = 0;

        close();
    }

</script>

{#if isOpen}
    <div role="dialog" class="modal">
        <div class="contents">
            <h1 class="font-bold text-center text-2xl">Create Player</h1>
            <div class="my-4">
                <label for="name" class={field}>
                    Player Name
                    <input 
                        type="text" 
                        name="name" 
                        class={input}
                        bind:value={playerName}
                    />
                </label>
                <label for="capacity" class={field}>
                    Inventory Capacity
                    <input 
                        type="number" 
                        min={0} 
                        name="capacity" 
                        class={input}
                        bind:value={inventoryCapacity}
                    />
                </label>
            </div>
            <div class="actions">
                <button onclick={handleCreatePlayer} class={primary}>Create</button>
            </div>
        </div>
    </div>
{/if}
