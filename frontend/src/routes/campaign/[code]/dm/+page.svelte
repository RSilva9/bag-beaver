<script lang="ts">
	import Inventory from "$lib/components/Inventory.svelte";
	import { game, send } from "$lib/socket.svelte";
	import { locale, t } from "$lib/i18n";
	import {actionDanger, actionDangerFront, actionGreen, actionGreenFront, actionNeutral, actionNeutralFront, 
		actionsGroup, field, input, mainContainer, navbar, primary, primaryFront,
		secondary, secondaryFront, sectionTitle } from "$lib/talwindstyles";
	import type { Item, Player, Inventory as TInventory } from "$lib/types";
	import { modals } from "svelte-modals";

	const players = $derived(game.dmData?.players ?? []);
	const freeItems = $derived(game.dmData?.freeItems ?? []);
	let freeItemReceiver = $state<Player | null>(null);
	let receiverInventories = $state<TInventory[] | null>(null);
	let receiverInventoryId = $state<number | null>(null);
	let itemToGive = $state<Item | null>(null);

	function handleDiscardItem(itemId: number) {
        send('DISCARD_ITEM', {
            campaignCode: game.campaignCode,
            itemId,
			ownerId: -1
        });
    }

	function handleOpenPlayerInventory(playerId: number, inventoryId: number) {
		modals.open(Inventory, { ownerId: playerId, inventoryId, isBag: false });
	}

	function handlePickUpItem(item: Item) {
		itemToGive = item;
	}

	function confirmPickup() {
		if (itemToGive === null || freeItemReceiver === null) return;

		send("PICK_UP_ITEM", {
			campaignCode: game.dmData?.campaignSummary.code,
			playerId: freeItemReceiver.id,
			inventoryId: receiverInventoryId,
			itemId: itemToGive.id
		});

		itemToGive = null;
		freeItemReceiver = null;
	}

	$effect(() => {
		if (!freeItemReceiver) {
			receiverInventories = null;
			return;
		}

		const bagInventories = freeItemReceiver.inventory.items
			.map((item) => item.bag)
			.filter(
				(bag): bag is TInventory =>
					bag !== null &&
					bag !== undefined &&
					enoughSpace(bag, itemToGive!)
			);

		if (enoughSpace(freeItemReceiver.inventory, itemToGive!)) {
			receiverInventories = [freeItemReceiver.inventory, ...bagInventories];
		} else {
			receiverInventories = bagInventories;
		}
	});

	function enoughSpace(inv: TInventory, item: Item): boolean {
		return inv.capacity - inv.used >= item.size;
	}

	function playerHasEnoughSpace(player: Player, item: Item): boolean {
		return (
			enoughSpace(player.inventory, item) ||
			player.inventory.items
				.filter((i) => i.bag !== null)
				.some((b) => enoughSpace(b.bag!, item))
		);
	}
</script>

<main class={mainContainer}>
	<div class="w-full rounded-none border-2 border-beaver-darkYellow bg-beaver-darkYellow/25 p-5">
		<h1 class="text-center text-2xl font-extrabold tracking-wider uppercase text-beaver-dark">
			{game.dmData?.campaignSummary.name}
		</h1>
	</div>

	<div class="flex w-full flex-col gap-3 rounded-none border-2 border-beaver-darkYellow bg-beaver-lightYellow p-5">
		<h2 class={sectionTitle}>{t($locale, 'players')}</h2>
		<div class="flex flex-col divide-y divide-beaver-darkYellow/40">
			{#each players as player}
				<div class="flex flex-wrap items-center justify-between gap-3 py-3 transition-colors hover:bg-beaver-darkYellow/15">
					<div class="flex flex-wrap items-center gap-5">
						<p class="font-bold text-beaver-dark">{player.name}</p>
						<p class="text-sm font-semibold text-beaver-darkGreen">
							{t($locale, 'usedSlots', { used: player.inventory.used ?? 0, capacity: player.inventory.capacity })}
						</p>
					</div>
					<div class={actionsGroup}>
						<button
							class={actionGreen}
							onclick={() => handleOpenPlayerInventory(player.id, player.inventory.id)}
						>
							<span class={actionGreenFront}>{t($locale, 'viewInventory')}</span>
						</button>
						<!-- <button class={actionNeutral}>
							<span class={actionNeutralFront}>{t($locale, 'viewCharacterSheet')}</span>
						</button> -->
					</div>
				</div>
			{/each}
		</div>
	</div>

	<div class="flex w-full flex-col gap-3 rounded-none border-2 border-beaver-darkYellow bg-beaver-lightYellow p-5">
		<h2 class={sectionTitle}>{t($locale, 'freeItems')}</h2>
		<div class="flex flex-col divide-y divide-beaver-darkYellow/40">
			{#each freeItems as item}
				<div class="flex flex-wrap items-center justify-between gap-3 py-3 transition-colors hover:bg-beaver-darkYellow/15">
					<div class="flex flex-wrap items-center gap-5 text-sm">
						<p class="font-bold text-beaver-dark">{item.item.name}</p>
						<p class="text-beaver-dark">{item.item.description}</p>
						<p class="font-semibold text-beaver-darkGreen">{t($locale, 'sizeWithValue', { size: item.item.size })}</p>
						{#if item.note}
							<p class="italic text-beaver-dark/80">{item.note}</p>
						{/if}
					</div>
					<div class="flex gap-2">
						<button class={actionGreen} onclick={() => handlePickUpItem(item.item)}>
							<span class={actionGreenFront}>{t($locale, 'give')}</span>
						</button>
						<button class={actionDanger} onclick={() => handleDiscardItem(item.item.id)}>
							<span class={actionDangerFront}>{t($locale, 'discard')}</span>
						</button>
					</div>
				</div>
			{/each}
		</div>
	</div>
</main>

{#if itemToGive !== null}
	<div
		role="dialog"
		aria-modal="true"
		aria-label={t($locale, 'dropItemNoteDialogLabel')}
		class="fixed inset-0 z-10 flex items-center justify-center p-4"
	>
		<div class="pointer-events-auto fixed inset-0 bg-beaver-dark/60"></div>
		<form
			class="relative z-10 flex w-full max-w-md flex-col gap-4 rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				confirmPickup();
			}}
		>
			<h3 class={sectionTitle}>{t($locale, 'giveItem', { itemName: itemToGive.name })}</h3>

			<label class={field}>
				{t($locale, 'player')}
				<select class={input} bind:value={freeItemReceiver}>
					{#each players as player}
						{#if playerHasEnoughSpace(player, itemToGive)}
							<option value={player}>
								{player.name}
							</option>
						{/if}
					{/each}
				</select>
			</label>

			<label class={field}>
				{t($locale, 'inventory')}
				<select class={input} bind:value={receiverInventoryId}>
					{#each receiverInventories ?? [] as inventory}
						<option value={inventory.id}>
							{inventory.name}
						</option>
					{/each}
				</select>
			</label>

			<div class="mt-2 flex justify-end gap-3">
				<button
					type="button"
					class={secondary}
					onclick={() => {
						itemToGive = null;
						freeItemReceiver = null;
					}}
				>
					<span class={secondaryFront}>{t($locale, 'cancel')}</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>{t($locale, 'give')}</span>
				</button>
			</div>
		</form>
	</div>
{/if}