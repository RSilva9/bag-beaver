<script lang="ts">
	import { game, send } from "$lib/socket.svelte";
	import { locale, t } from "$lib/i18n";
	import { field, input, primary, primaryFront, secondary, secondaryFront } from "$lib/talwindstyles";
    
    const {
        isOpen,
        close
    } = $props();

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
				handleCreatePlayer();
			}}
		>
			<h1 class="text-center text-2xl font-extrabold tracking-wide text-beaver-dark">
				{t($locale, 'createPlayer')}
			</h1>

			<div class="flex flex-col gap-3">
				<label for="name" class={field}>
					{t($locale, 'playerName')}
					<input
						id="name"
						type="text"
						name="name"
						class={input}
						bind:value={playerName}
					/>
				</label>

				<label for="capacity" class={field}>
					{t($locale, 'inventoryCapacity')}
					<input
						id="capacity"
						type="number"
						min={0}
						name="capacity"
						class={input}
						bind:value={inventoryCapacity}
					/>
				</label>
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