<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { locale, t } from "$lib/i18n";
	import { type Inventory, type Player } from "$lib/types";
    import {field, input, primary, primaryFront, secondary, secondaryFront, 
        sectionTitle, checkboxClass, checkboxLabelClass} from "$lib/talwindstyles";
    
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
    let selectedPlayer = $state<Player | null>(null);
    let selectedInventory = $state<Inventory | null>(null);
    let bags = $derived(selectedPlayer?.inventory.items
		.filter(
			i => i.bag
			&&
			i.bag.capacity - i.bag.used >= itemSize
		));
    let filteredPlayers = $derived(
        (game.dmData?.players ?? []).filter(
            p => p.inventory.capacity - p.inventory.used >= itemSize
			||
			p.inventory.items.filter(i => i.bag).some(b => b.bag?.capacity! - b.bag?.used! >= itemSize)
        )
    );

    function handleCreateItem() {
        const campaignCode = game.dmData?.campaignSummary.code;
        
        send('CREATE_ITEM', {
            campaignCode,
            itemName,
            itemDescription,
            itemSize,
            ...(isBag ? { bagCapacity } : {}),
            ...(giveToPlayer && selectedInventory !== null ? { inventoryId: selectedInventory.id } : {})
        });


        itemName = '';
        itemDescription = '';
        itemSize = 0;
        selectedPlayer = null;
		selectedInventory = null;

        close();
    }

</script>

{#if isOpen}
	<div
		role="dialog"
		aria-modal="true"
		class="fixed inset-0 z-20 flex items-center justify-center p-4"
	>
		<div
			class="fixed inset-0 bg-beaver-dark/60"
			onclick={close}
		></div>

		<form
			class="relative z-10 flex max-h-[90vh] w-full max-w-lg flex-col gap-4 overflow-y-auto rounded-none border-4 border-beaver-darkYellow bg-beaver-lightYellow p-6 text-beaver-dark shadow-[0_8px_24px_rgba(38,38,38,0.4)]"
			onsubmit={(event) => {
				event.preventDefault();
				handleCreateItem();
			}}
		>
			<h1 class="text-center text-2xl font-extrabold tracking-wide text-beaver-dark">
				{t($locale, 'createItem')}
			</h1>

			<div class="flex flex-col gap-3">
				<label for="name" class={field}>
					{t($locale, 'itemName')}
					<input
						id="name"
						type="text"
						name="name"
						class={input}
						bind:value={itemName}
					/>
				</label>

				<label for="description" class={field}>
					{t($locale, 'itemDescription')}
					<input
						id="description"
						type="text"
						name="description"
						class={input}
						bind:value={itemDescription}
					/>
				</label>

				<label for="size" class={field}>
					{t($locale, 'itemSize')}
					<input
						id="size"
						type="number"
						min={0}
						name="size"
						class={input}
						bind:value={itemSize}
					/>
				</label>

				<div class="flex flex-wrap gap-6 pt-1">
					<label for="bag" class={checkboxLabelClass}>
						<input
							id="bag"
							type="checkbox"
							name="bag"
							class={checkboxClass}
							bind:checked={isBag}
							onchange={() => (bagCapacity = 0)}
						/>
						{t($locale, 'isBag')}
					</label>

					<label for="give" class={checkboxLabelClass}>
						<input
							id="give"
							type="checkbox"
							name="give"
							class={checkboxClass}
							bind:checked={giveToPlayer}
							onchange={() => (selectedPlayer = null)}
						/>
						{t($locale, 'giveToPlayer')}
					</label>
				</div>

				{#if isBag}
					<label for="bagCapacity" class={field}>
						{t($locale, 'bagCapacity')}
						<input
							id="bagCapacity"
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
					{t($locale, 'giveToPlayer')}
						<select id="player" bind:value={selectedPlayer} class={input}>
							{#each filteredPlayers as player}
								<option value={player}>
									{player.name}
								</option>
							{/each}
						</select>
					</label>

					{#if selectedPlayer}
						<label for="inventory" class={field}>
							<span class={sectionTitle}>{t($locale, 'destinationInventory')}</span>
							<select id="inventory" bind:value={selectedInventory} class={input}>
								<option value={selectedPlayer.inventory}>
									{t($locale, 'mainInventory')}
								</option>
								{#each bags as bag}
									<option value={bag.bag}>
										{bag.name}
									</option>
								{/each}
							</select>
						</label>
					{/if}
				{/if}
			</div>

			<div class="mt-2 flex justify-end gap-3">
				<button type="button" class={secondary} onclick={close}>
					<span class={secondaryFront}>{t($locale, 'cancel')}</span>
				</button>
				<button type="submit" class={primary}>
					<span class={primaryFront}>{t($locale, 'create')}</span>
				</button>
			</div>
		</form>
	</div>
{/if}