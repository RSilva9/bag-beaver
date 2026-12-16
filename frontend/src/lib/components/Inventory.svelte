<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { locale, t } from "$lib/i18n";
	import {actionDanger, actionDangerFront, actionGreen, actionGreenFront, actionNeutral,
		actionNeutralFront, actionsGroup, field, input, inventoryTable, itemNameCell,
		metaCell, primary, primaryFront, secondary, secondaryFront, sectionDivider,
		sectionTitle, tableBody, tableCell, tableHead, tableHeaderCell,tableRow} from "$lib/talwindstyles";
	import { modals, type ModalProps } from "svelte-modals";
	import Inventory from "$lib/components/Inventory.svelte";
	import type { Item, PlayerSummary } from "$lib/types";

	interface InventoryProps extends ModalProps {
		ownerId: number | null;
		inventoryId: number;
		isBag: boolean;
	}

	const {
		isOpen,
		close,

		ownerId,
		inventoryId,
		isBag
	}: InventoryProps = $props();

	let player = $derived(
		game.dmData
			? game.dmData.players.find((p) => p.id === ownerId)
			: game.player
	);

	const list = game.dmData
		? game.dmData.players
				.filter((p) => p.id !== ownerId)
				.map((p) => {
					return {
						id: p.id,
						name: p.name,
						inventoryId: p.inventory.id,
						availableCapacity: p.inventory.capacity - p.inventory.used,
						bags: p.inventory.items
							.filter((i) => i.bag)
							.map((b) => {
								return {
									id: b.bag?.id!,
									name: b.name,
									availableCapacity: b.bag?.capacity! - b.bag?.used!
								};
							})
					};
				})
		: game.party?.filter((p) => p.id !== ownerId);

	let playerList = $derived(list);
	let inventory = $derived(
		isBag
			? player?.inventory.items.find(i => i.id === inventoryId)?.bag
			: player?.inventory
	);
	let items = $derived(inventory?.items.filter(i => !i.bag));
	let bags = $derived(inventory?.items.filter(i => i.bag));
	let note = $state<string>("");
	let itemIdToDrop = $state<number | null>(null);
	let itemToMove = $state<Item | null>(null);
	let itemToTransfer = $state<Item | null>(null);
	let destinationPlayer = $state<PlayerSummary | null>(null);
	let destinationInventoryId = $state<number | null>(null);
	let newName = $state<string>("");
    let newDescription = $state<string>("");
    let editedItem = $state<Item | null>(null);
    let discardedItem = $state<Item | null>(null);

	function isEquipped(item: Item): boolean {
        return item.realSize > item.size && item.size === 0;
    }

    function isHolstered(item: Item): boolean {
        return item.realSize > item.size && item.size === 1;
    }

	function handleEditItem(item: Item) {
        editedItem = item;
    }

    function confirmEdit() {
        send("CHANGE_ITEM_INFO", {
            campaignCode: game.campaignCode,
            itemId: editedItem?.id,
            itemName: newName,
            itemDescription: newDescription
        });

        editedItem = null;
        newName = "";
        newDescription = "";
    }

    function cancelEdit() {
        editedItem = null;
        newName = "";
        newDescription = "";
    }

	function handleDiscardItem(item: Item) {
        discardedItem = item;
    }

    function confirmDiscard() {
        send('DISCARD_ITEM', {
            campaignCode: game.campaignCode,
            itemId: discardedItem?.id,
            ownerId: player?.id
        });

        discardedItem = null;
    }

	function handleTransferItem(item: Item) {
		itemToTransfer = item;
	}

	function confirmTransferItem() {
		if (itemToTransfer === null) return;

		send("TRANSFER_ITEM", {
			campaignCode: game.campaignCode,
			giverId: inventory?.id,
			getterId: destinationInventoryId,
			itemId: itemToTransfer.id
		});

		itemToTransfer = null;
		destinationInventoryId = null;
		destinationPlayer = null;
	}

	function handleMoveItem(item: Item) {
		itemToMove = item;
	}

	function confirmMoveItem() {
		if (itemToMove === null) return;

		send("TRANSFER_ITEM", {
			campaignCode: game.campaignCode,
			giverId: inventory?.id,
			getterId: destinationInventoryId,
			itemId: itemToMove?.id
		});

		itemToMove = null;
		destinationInventoryId = null;
	}

	function handleDropItem(itemId: number) {
		note = "";
		itemIdToDrop = itemId;
	}

	function confirmDropItem() {
		if (itemIdToDrop === null) return;

		send("DROP_ITEM", {
			campaignCode: game.campaignCode,
			playerId: player?.id,
			itemId: itemIdToDrop,
			note
		});

		itemIdToDrop = null;
		note = "";
	}

	function handleChangeItemEquipStatus(item: Item, status: string) {
        if(status === "EQUIP") {
            send("CHANGE_ITEM_EQUIP_STATUS", {
                campaignCode: game.campaignCode,
                itemId: item.id,
                status: isEquipped(item) ? "UNEQUIPPED" : "EQUIPPED"
            })
        } else {
            send("CHANGE_ITEM_EQUIP_STATUS", {
                campaignCode: game.campaignCode,
                itemId: item.id,
                status: isHolstered(item) ? "UNEQUIPPED" : "HOLSTERED"
            })
        }
    }

	function enoughSpace(available: number): boolean {
		const item = itemToMove ?? itemToTransfer;
		return available >= item!.size;
	}

	function playerHasEnoughSpace(player: PlayerSummary): boolean {
		return (
			enoughSpace(player.availableCapacity) ||
			player.bags.some((b) => enoughSpace(b.availableCapacity))
		);
	}
</script>

{#if isOpen}
	<div
		role="dialog"
		aria-modal="true"
		class="fixed inset-0 z-10 flex items-center justify-center p-4"
	>

		<div class="relative z-10 flex max-h-[90vh] w-full max-w-5xl flex-col gap-4 overflow-y-auto 
			rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 
			text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]">
			
			<h1 class="text-2xl font-extrabold tracking-wide text-beaver-dark">
				{player?.name}
			</h1>

			<hr class={sectionDivider} />

			<h2 class={sectionTitle}>{inventory?.name} - {inventory?.used}/{inventory?.capacity}</h2>

			<table class={inventoryTable}>
				<colgroup>
					<col style="width: 20%" />
					<col style="width: 30%" />
					<col style="width: 5%" />
					<col style="width: 45%" />
				</colgroup>
				<thead class={tableHead}>
					<tr>
						<th class={tableHeaderCell}>{t($locale, 'item')}</th>
						<th class={tableHeaderCell}>{t($locale, 'description')}</th>
						<th class={tableHeaderCell}>{t($locale, 'size')}</th>
						<th class="{tableHeaderCell} text-end">{t($locale, 'actions')}</th>
					</tr>
				</thead>
				<tbody class={tableBody}>
					{#each items as item}
						<tr class={tableRow}>
							<td class={itemNameCell}>{item.name}</td>
							<td class={tableCell}>{item.description}</td>
							<td class={metaCell}>{item.size}</td>
							<td class={tableCell}>
								<div class={actionsGroup}>
									<button class={actionDanger} onclick={() => handleDiscardItem(item)}>
										<span class={actionDangerFront}>{t($locale, 'discard')}</span>
									</button>
									<button class={actionNeutral} onclick={() => handleTransferItem(item)}>
										<span class={actionNeutralFront}>{t($locale, 'transfer')}</span>
									</button>
									<button class={actionNeutral} onclick={() => handleMoveItem(item)}>
										<span class={actionNeutralFront}>{t($locale, 'move')}</span>
									</button>
									<button class={actionDanger} onclick={() => handleDropItem(item.id)}>
										<span class={actionDangerFront}>{t($locale, 'drop')}</span>
									</button>
									{#if !isBag}
										<button class={isEquipped(item) ? actionGreen : actionNeutral} 
											onclick={() => handleChangeItemEquipStatus(item, "EQUIP")}>
											<span class={isEquipped(item) ? actionGreenFront : actionNeutralFront}>
												{isEquipped(item) ? t($locale, 'unequip') : t($locale, 'equip')}
											</span>
										</button>
										<button class={isHolstered(item) ? actionGreen : actionNeutral} 
										onclick={() => handleChangeItemEquipStatus(item, "HOLSTER")}>
											<span class={isHolstered(item) ? actionGreenFront : actionNeutralFront}>
												{isHolstered(item) ? t($locale, 'unholster') : t($locale, 'holster')}
											</span>
										</button>
									{/if}
									<button class={actionNeutral} onclick={() => handleEditItem(item)}>
										<span class={actionNeutralFront}>{t($locale, 'edit')}</span>
									</button>
								</div>
							</td>
						</tr>
					{/each}
				</tbody>
			</table>

			{#if !isBag}
				<hr class={sectionDivider} />

				<h2 class={sectionTitle}>{t($locale, 'bags')}</h2>

				<table class={inventoryTable}>
					<colgroup>
						<col style="width: 30%" />
						<!-- <col style="width: 30%" /> -->
						<col style="width: 10%" />
						<col style="width: 10%" />
						<col style="width: 50%" />
					</colgroup>
					<thead class={tableHead}>
						<tr>
							<th class={tableHeaderCell}>{t($locale, 'item')}</th>
							<!-- <th class={tableHeaderCell}>Description</th> -->
							<th class={tableHeaderCell}>{t($locale, 'size')}</th>
							<th class={tableHeaderCell}>{t($locale, 'capacity')}</th>
							<th class="{tableHeaderCell} text-end">{t($locale, 'actions')}</th>
						</tr>
					</thead>
					<tbody class={tableBody}>
						{#each bags as bag}
							<tr class={tableRow}>
								<td class={itemNameCell}>{bag.name}</td>
								<!-- <td class={tableCell}>{bag.description}</td> -->
								<td class={metaCell}>{bag.size}</td>
								<td class={metaCell}>{bag.bag?.used}/{bag.bag?.capacity}</td>
								<td class={tableCell}>
									<div class={actionsGroup}>
										<button class={actionDanger} onclick={() => handleDiscardItem(bag)}>
											<span class={actionDangerFront}>{t($locale, 'discard')}</span>
										</button>
										<button class={actionNeutral} onclick={() => handleTransferItem(bag)}>
											<span class={actionNeutralFront}>{t($locale, 'transfer')}</span>
										</button>
										<button
											class={actionGreen}
											onclick={() => {
												if (bag.bag) {
													modals.open(Inventory, {
														ownerId: player?.id,
														inventoryId: bag.id,
														isBag: true
													});
												}
											}}
										>
											<span class={actionGreenFront}>{t($locale, 'open')}</span>
										</button>
										<button class={actionDanger} onclick={() => handleDropItem(bag.id)}>
											<span class={actionDangerFront}>{t($locale, 'drop')}</span>
										</button>
									</div>
								</td>
							</tr>
						{/each}
					</tbody>
				</table>
			{/if}

			<div class="mt-2 flex justify-end">
				<button class={secondary} onclick={close}>
					<span class={secondaryFront}>{t($locale, 'close')}</span>
				</button>
			</div>
		</div>
	</div>
{/if}

{#if itemIdToDrop !== null}
	<div
		role="dialog"
		aria-modal="true"
		aria-label={t($locale, 'dropItemNoteDialogLabel')}
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
		<div class="fixed inset-0 bg-beaver-dark/60"></div>
		<form
			class="relative z-10 flex w-full max-w-md flex-col gap-4 rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				confirmDropItem();
			}}
		>
			<label for="drop-note" class={field}>
				{t($locale, 'note')}
				<input
					id="drop-note"
					type="text"
					class={input}
					bind:value={note}
				/>
			</label>
			<div class="mt-2 flex justify-end gap-3">
				<button type="button" class={secondary} onclick={() => (itemIdToDrop = null)}>
					<span class={secondaryFront}>{t($locale, 'cancel')}</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>{t($locale, 'drop')}</span>
				</button>
			</div>
		</form>
	</div>
{/if}

{#if itemToMove !== null}
	<div
		role="dialog"
		aria-modal="true"
		aria-label={t($locale, 'moveItemDialogLabel')}
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
		<div class="fixed inset-0 bg-beaver-dark/60"></div>
		<form
			class="relative z-10 flex w-full max-w-md flex-col gap-4 rounded-none
			border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 
			text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				confirmMoveItem();
			}}
		>
			<label class={field}>
				{t($locale, 'destination')}
				<select class={input} bind:value={destinationInventoryId}>
					{#if isBag && enoughSpace(player?.inventory!.capacity! - player?.inventory.used!)}
						<option value={player?.inventory.id}>
							{player?.inventory.name}
						</option>
					{/if}
					{#each bags?.filter((b) => enoughSpace(b.bag?.capacity! - b.bag?.used!)) as bag}
						<option value={bag?.bag?.id}>
							{bag.name}
						</option>
					{/each}
				</select>
			</label>
			<div class="mt-2 flex justify-end gap-3">
				<button type="button" class={secondary} onclick={() => (itemToMove = null)}>
					<span class={secondaryFront}>{t($locale, 'cancel')}</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>{t($locale, 'move')}</span>
				</button>
			</div>
		</form>
	</div>
{/if}

{#if itemToTransfer !== null}
	<div
		role="dialog"
		aria-modal="true"
		aria-label={t($locale, 'transferItemDialogLabel')}
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
		<div class="fixed inset-0 bg-beaver-dark/60"></div>
		<form
			class="relative z-10 flex w-full max-w-md flex-col gap-4 
			rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow 
			p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				confirmTransferItem();
			}}
		>
			<label class={field}>
				{t($locale, 'player')}
				<select class={input} bind:value={destinationPlayer}>
					{#each playerList as play}
						{#if playerHasEnoughSpace(play)}
							<option value={play}>
								{play.name}
							</option>
						{/if}
					{/each}
				</select>
			</label>
			{#if destinationPlayer}
				<label class={field}>
					{t($locale, 'inventory')}
					<select class={input} bind:value={destinationInventoryId}>
						{#if enoughSpace(destinationPlayer.availableCapacity)}
							<option value={playerList?.find((p) => p.id === destinationPlayer?.id)?.inventoryId}>
								{t($locale, 'mainInventory')}
							</option>
						{/if}
						{#each playerList?.find((p) => p.id === destinationPlayer?.id)?.bags as bag}
							{#if !itemToTransfer.bag && enoughSpace(bag.availableCapacity)}
								<option value={bag?.id}>
									{bag.name}
								</option>
							{/if}
						{/each}
					</select>
				</label>
			{/if}
			<div class="mt-2 flex justify-end gap-3">
				<button type="button" class={secondary} onclick={() => (itemToTransfer = null)}>
					<span class={secondaryFront}>{t($locale, 'cancel')}</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>{t($locale, 'transfer')}</span>
				</button>
			</div>
		</form>
	</div>
{/if}

{#if editedItem}
    <div
		role="dialog"
		aria-modal="true"
		aria-label={t($locale, 'dropItemNoteDialogLabel')}
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
		<div class="fixed inset-0 bg-beaver-dark/60"></div>
        <form
			class="relative z-10 flex w-full max-w-md flex-col gap-4 rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				confirmEdit();
			}}
		>
			<label for="new-name" class={field}>
				{t($locale, 'name')}
				<input
					id="new-name"
					type="text"
					class={input}
					bind:value={newName}
                    placeholder={editedItem.name}
				/>
			</label>
			<label for="new-description" class={field}>
				{t($locale, 'description')}
				<input
					id="new-description"
					type="text"
					class={input}
					bind:value={newDescription}
                    placeholder={editedItem.description}
				/>
			</label>
			<div class="mt-2 flex justify-end gap-3">
				<button class={actionGreen} type="submit">
                    <span class={actionGreenFront}>{t($locale, 'save')}</span>
                </button>
                <button class={actionDanger} onclick={cancelEdit}>
                    <span class={actionDangerFront}>{t($locale, 'cancel')}</span>
                </button>
			</div>
		</form>
    </div>
{/if}


{#if discardedItem !== null}
    <div
		role="dialog"
		aria-modal="true"
		aria-label={t($locale, 'discardConfirmationDialogLabel')}
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
		<div class="fixed inset-0 bg-beaver-dark/60"></div>
		<form
			class="relative z-10 flex w-full max-w-md flex-col gap-4 rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				confirmDiscard();
			}}
		>
            <h2>{t($locale, 'discardConfirmation', { itemName: discardedItem.name })}</h2>
			<div class="mt-2 flex justify-end gap-3">
				<button type="button" class={secondary} onclick={() => (discardedItem = null)}>
					<span class={secondaryFront}>{t($locale, 'cancel')}</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>{t($locale, 'discard')}</span>
				</button>
			</div>
		</form>
	</div>
{/if}