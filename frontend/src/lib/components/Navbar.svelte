<script>
	import { goto } from "$app/navigation";
	import { game } from "$lib/socket.svelte";
	import { campaignTitle, navbar, navbarMeta, playerLabel, primary, primaryFront, secondary, secondaryFront } from "$lib/talwindstyles";
	import { modals } from "svelte-modals";
	import CreatePlayer from "./CreatePlayer.svelte";
	import CreateItem from "./CreateItem.svelte";

	let currentCampaignName = $derived(game.campaigns.find(c => c.code === game.campaignCode)?.name);

	function handleOpenCreatePlayer() {
		modals.open(CreatePlayer);
	}

	function handleOpenCreateItem() {
		modals.open(CreateItem);
	}

	function returnToMenu() {
		localStorage.clear();
		game.campaignCode = null;
		game.dmData = null;
		game.player = null;
		game.party = []
		goto("/");
	}
</script>
<div class={navbar}>
    <button class={primary} onclick={returnToMenu}>
		<span class={primaryFront}>
			← Go Back
		</span>
	</button>

	{#if game.player}
		<div class={navbarMeta}>
			<span class={campaignTitle}>{currentCampaignName}</span>
			<span class={playerLabel}>{game.player?.name}</span>
		</div>
	{/if}

	{#if game.dmData}
		<div class="flex flex-wrap gap-3">
			<button class={primary} onclick={handleOpenCreatePlayer}>
				<span class={primaryFront}>Create Player</span>
			</button>
			<button class={primary} onclick={handleOpenCreateItem}>
				<span class={primaryFront}>Create Item</span>
			</button>
		</div>
	{/if}
</div>