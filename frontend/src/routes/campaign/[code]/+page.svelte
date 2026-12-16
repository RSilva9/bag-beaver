<script lang="ts">
	import { goto } from "$app/navigation";
	import Inventory from "$lib/components/Inventory.svelte";
	import { game, send } from "$lib/socket.svelte";
	import { actionDanger, actionDangerFront, actionGreen, actionGreenFront, actionNeutral, actionNeutralFront, actionsGroup, field, input, inventoryTable, itemNameCell, mainContainer, metaCell, primary, primaryFront, secondary, secondaryFront, sectionDivider, sectionTitle, tableBody, tableCell, tableHead, tableHeaderCell, tableRow } from "$lib/talwindstyles";
	import type { Item, Player, PlayerSummary, Inventory as TInventory } from "$lib/types";
	import { modals } from "svelte-modals";

    let inventory = $derived<TInventory | null>(game.player?.inventory ?? null)
    let items = $derived(inventory?.items.filter(i => !i.bag));
    let bags = $derived(inventory?.items.filter(i => i.bag));
    let itemToMove = $state<Item | null>(null);
    let destinationInventoryId = $state<number | null>(null);
    let destinationPlayer = $state<PlayerSummary | null>(null);
    let itemToTransfer = $state<Item | null>(null);
    let itemIdToDrop = $state<number | null>(null);
    let note = $state<string>("");

    function handleOpenInventory(inventoryId: number) {
        modals.open(Inventory, { ownerId: game.player?.id, inventoryId, isBag: true })
    }

    function handleDropItem(itemId: number) {
        itemIdToDrop = itemId;
    }

    function confirmDropItem() {
        if(itemIdToDrop === null) return;

        send('DROP_ITEM', {
            campaignCode: game.campaignCode,
            playerId: game.player?.id,
            itemId: itemIdToDrop,
            note
        })

        itemIdToDrop = null;
        note = "";
    }

    function handleMoveItem(item: Item) {
        itemToMove = item;
    }

    function confirmMoveItem() {
        if(itemToMove === null) return;

        send('TRANSFER_ITEM', {
            campaignCode: game.campaignCode,
            giverId: inventory?.id,
            getterId: destinationInventoryId,
            itemId: itemToMove?.id
        })

        itemToMove = null;
        destinationInventoryId = null;
    }

    function handleDiscardItem(itemId: number) {
        send('DISCARD_ITEM', {
            campaignCode: game.campaignCode,
            itemId
        });
    }

    function handleTransferItem(item: Item) {
        itemToTransfer = item;
    }

    function confirmTransferItem() {
        if(itemToTransfer === null) return;

        send('TRANSFER_ITEM', {
            campaignCode: game.campaignCode,
            giverId: inventory?.id,
            getterId: destinationInventoryId,
            itemId: itemToTransfer.id
        })

        itemToTransfer = null;
        destinationInventoryId = null;
        destinationPlayer = null;
    }

    function handleChangeItemEquipStatus(item: Item, status: string) {
        let isHolstered = item.realSize > item.size && item.size === 1.0;
        let isEquipped = item.realSize > item.size && item.size === 0.0;
    
        if(status === "EQUIP") {
            send("CHANGE_ITEM_EQUIP_STATUS", {
                campaignCode: game.campaignCode,
                itemId: item.id,
                status: isEquipped ? "UNEQUIPPED" : "EQUIPPED"
            })
        } else {
            send("CHANGE_ITEM_EQUIP_STATUS", {
                campaignCode: game.campaignCode,
                itemId: item.id,
                status: isHolstered ? "UNEQUIPPED" : "HOLSTERED"
            })
        }
    }

    function enoughSpace(available: number): boolean {
        const item = itemToMove ?? itemToTransfer;
        return available >= item!.size;
    }

    function playerHasEnoughSpace(player: PlayerSummary): boolean {
        return enoughSpace(player.availableCapacity) 
        || player.bags.some(b => enoughSpace(b.availableCapacity)); 
    }

</script>

<main class={mainContainer}>
    {#if game.player}
        <table class={inventoryTable}>
        <colgroup>
            <col style="width: 20%" />
            <col style="width: 30%" />
            <col style="width: 5%" />
            <col style="width: 45%" />
        </colgroup>
        <thead class={tableHead}>
            <tr>
                <th class={tableHeaderCell}>Item</th>
                <th class={tableHeaderCell}>Description</th>
                <th class={tableHeaderCell}>Size</th>
                <th class="{tableHeaderCell} text-end">Actions</th>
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
                    <button class={actionDanger} onclick={() => handleDiscardItem(item.id)}>
                        <span class={actionDangerFront}>Discard</span>
                    </button>
                        <button class={actionNeutral} onclick={() => handleTransferItem(item)}>
                    <span class={actionNeutralFront}>Transfer</span>
                        </button>
                    <button class={actionNeutral} onclick={() => handleMoveItem(item)}>
                        <span class={actionNeutralFront}>Move</span>
                    </button>
                    <button class={actionDanger} onclick={() => handleDropItem(item.id)}>
                        <span class={actionDangerFront}>Drop</span>
                    </button>
                    <button class={actionNeutral} onclick={() => handleChangeItemEquipStatus(item, "EQUIP")}>
                        <span class={actionNeutralFront}>Equip/Unequip</span>
                    </button>
                    <button class={actionNeutral} onclick={() => handleChangeItemEquipStatus(item, "HOLSTER")}>
                        <span class={actionNeutralFront}>Holster/Unholster</span>
                    </button>
                </div>
                </td>
            </tr>
            {/each}
        </tbody>
        </table>

        <hr class={sectionDivider} />

        <h2 class={sectionTitle}>Bags</h2>

        <table class={inventoryTable}>
        <colgroup>
            <col style="width: 30%" />
            <col style="width: 30%" />
            <col style="width: 5%" />
            <col style="width: 5%" />
            <col style="width: 30%" />
        </colgroup>
        <thead class={tableHead}>
            <tr>
                <th class={tableHeaderCell}>Item</th>
                <th class={tableHeaderCell}>Description</th>
                <th class={tableHeaderCell}>Size</th>
                <th class={tableHeaderCell}>Capacity</th>
                <th class="{tableHeaderCell} text-end">Actions</th>
            </tr>
        </thead>
        <tbody class={tableBody}>
            {#each bags as bag}
            <tr class={tableRow}>
                <td class={itemNameCell}>{bag.name}</td>
                <td class={tableCell}>{bag.description}</td>
                <td class={metaCell}>{bag.size}</td>
                <td class={metaCell}>{bag.bag?.used}/{bag.bag?.capacity}</td>
                <td class={tableCell}>
                <div class={actionsGroup}>
                    <button class={actionDanger} onclick={() => handleDiscardItem(bag.id)}>
                    <span class={actionDangerFront}>Discard</span>
                    </button>
                    <button class={actionNeutral} onclick={() => handleTransferItem(bag)}>
                    <span class={actionNeutralFront}>Transfer</span>
                    </button>
                    <button class={actionGreen} onclick={() => handleOpenInventory(bag.id)}>
                    <span class={actionGreenFront}>Open</span>
                    </button>
                    <button class={actionDanger} onclick={() => handleDropItem(bag.id)}>
                    <span class={actionDangerFront}>Drop</span>
                    </button>
                </div>
                </td>
            </tr>
            {/each}
        </tbody>
        </table>
    {/if}
</main>

{#if itemToMove !== null}
    <div
		role="dialog"
		aria-modal="true"
		aria-label="Move item"
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
        <div class="fixed inset-0 bg-beaver-dark/60"></div>
        <form class="relative z-10 flex w-full max-w-md flex-col gap-4 
        rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow
        p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]" 
    
        onsubmit={(event) => {
            event.preventDefault();
            confirmMoveItem();
        }}>
            <label class={field}>
                Destination
                <select class={input} bind:value={destinationInventoryId}>
                    {#each bags?.filter(b => b.bag?.id !== inventory?.id && enoughSpace(b.bag?.capacity! - b.bag?.used!)) as bag}
                        <option value={bag?.bag?.id}>
                            {bag.name}
                        </option>
                    {/each}
                </select>
			</label>
            <div class="mt-2 flex justify-end gap-3">
                <button type="button" class={secondary} onclick={() => itemToMove = null}>
					<span class={secondaryFront}>Cancel</span>
				</button>
                <button type="submit" class={primary}>
					<span class={primaryFront}>Move</span>
				</button>
            </div>
        </form>
    </div>
{/if}


{#if itemToTransfer !== null}
    <div
		role="dialog"
		aria-modal="true"
		aria-label="Transfer item"
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
        <div class="fixed inset-0 bg-beaver-dark/60"></div>
        <form class="relative z-10 flex w-full max-w-md flex-col gap-4 
        rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow 
        p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
        
        onsubmit={(event) => {
            event.preventDefault();
            confirmTransferItem();
        }}>
            <label class={field}>
                Player
                <select class={input} bind:value={destinationPlayer}>
                    {#each game.party?.filter(p => p.id !== game.player?.id) as play}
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
                Inventory
                    <select class={input} bind:value={destinationInventoryId}>
                        {#if enoughSpace(destinationPlayer.availableCapacity)}
                            <option value={destinationPlayer.inventoryId}>
                                Main Inventory
                            </option>
                        {/if}
                        {#each destinationPlayer.bags.filter(b => enoughSpace(b.availableCapacity)) as bag}
                            {#if !itemToTransfer.bag}
                                <option value={bag.id}>
                                    {bag.name}
                                </option>
                            {/if}   
                        {/each}
                    </select>
                </label>
            {/if}
            <div class="mt-2 flex justify-end gap-3">
                <button type="button" class={secondary} onclick={() => (itemToTransfer = null)}>
					<span class={secondaryFront}>Cancel</span>
				</button>
                <button type="submit" class={primary}>
					<span class={primaryFront}>Transfer</span>
				</button>
            </div>
        </form>
    </div>
{/if}

{#if itemIdToDrop !== null}
    <div
		role="dialog"
		aria-modal="true"
		aria-label="Drop item note"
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
				Note
				<input
					id="drop-note"
					type="text"
					class={input}
					bind:value={note}
				/>
			</label>
			<div class="mt-2 flex justify-end gap-3">
				<button type="button" class={secondary} onclick={() => (itemIdToDrop = null)}>
					<span class={secondaryFront}>Cancel</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>Drop</span>
				</button>
			</div>
		</form>
	</div>
{/if}