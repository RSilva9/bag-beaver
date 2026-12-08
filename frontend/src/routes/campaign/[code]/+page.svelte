<script lang="ts">
	import { goto } from "$app/navigation";
	import { game } from "$lib/socket.svelte";
	import { primary } from "$lib/talwindstyles";

    function returnToMenu() {
        localStorage.clear();
        goto("/");
    }

</script>

<main class="mx-auto flex flex-col gap-4 p-4">
    <nav class="flex w-full">
        <button onclick={returnToMenu} class={primary}>← Go Back</button>
    </nav>
    
    {#if game.player}
        <p>Joined as <strong>{game.player.name}</strong></p>
        <p>Items in your inventory: {game.player.inventory.items.length}</p>
        {#each game.party as member}
            <p>{member.name}</p>
        {/each}
    {/if}
</main>