<script>
	import { goto } from "$app/navigation";
	import { game } from "$lib/socket.svelte";
	import { campaignTitle, input, navbar, navbarMeta, playerLabel, primary, primaryFront, secondary, secondaryFront } from "$lib/talwindstyles";
	import { modals } from "svelte-modals";
	import CreatePlayer from "./CreatePlayer.svelte";
	import CreateItem from "./CreateItem.svelte";
	import { locale, t } from "$lib/i18n";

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
	<div class="flex gap-2">
		<button class={primary} onclick={returnToMenu}>
			<span class={primaryFront}>
				{t($locale, 'goBack')}
			</span>
		</button>
		<div class="flex justify-end px-4 py-2">
			<select
				id="language-select"
				class={input}
				bind:value={$locale}
			>
				<option value="en">{t($locale, 'english')}</option>
				<option value="es">{t($locale, 'spanish')}</option>
			</select>
		</div>
	</div>
	

	{#if game.player}
		<div class={navbarMeta}>
			<span class={campaignTitle}>{currentCampaignName}</span>
			<span class={playerLabel}>{game.player?.name}</span>
		</div>
	{/if}

	{#if game.dmData}
		<div class="flex flex-wrap gap-3">
			<button class={primary} onclick={handleOpenCreatePlayer}>
				<span class={primaryFront}>{t($locale, 'createPlayer')}</span>
			</button>
			<button class={primary} onclick={handleOpenCreateItem}>
				<span class={primaryFront}>{t($locale, 'createItem')}</span>
			</button>
		</div>
	{/if}
</div>