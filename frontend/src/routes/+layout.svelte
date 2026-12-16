<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';
	import { onMount } from 'svelte';
	import { connect, game } from '$lib/socket.svelte';
	import { Modals } from 'svelte-modals';
	import { locale, t } from '$lib/i18n';


	let { children } = $props();

	onMount(connect);

</script>

<Modals>
    {#snippet backdrop({ close })}
        <div class="backdrop" onclick={() => close()} />
    {/snippet}
</Modals>

{#if !game.connected}
	<p class="bg-amber-100 px-4 py-2 text-center text-sm text-amber-900" role="status">
		{t($locale, 'connectingToServer')}
	</p>
{/if}

<svelte:head><link rel="icon" href={favicon} /></svelte:head>
{@render children()}
