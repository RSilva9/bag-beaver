<script lang="ts">
    import { game, send } from '$lib/socket.svelte';

    let role = $state(null);
    let campaignCode = $state('');
    let playerName = $state('');
    let dmSecret = $state('');
    let newCampaignName = $state('');
    let newCampaignSecret = $state('');

    const field = 'flex flex-col gap-1 text-sm font-medium text-stone-700';
    const input =
        'rounded-md border border-stone-300 bg-white px-3 py-2 text-base text-stone-900 ' +
        'focus:border-teal-700 focus:outline-none focus:ring-2 focus:ring-teal-600/40';
    const primary =
        'rounded-md bg-teal-700 px-4 py-2 font-medium text-white hover:bg-teal-800 ' +
        'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-teal-700 ' +
        'disabled:cursor-not-allowed disabled:bg-stone-300 disabled:text-stone-500';
    const secondary =
        'rounded-md border border-stone-300 bg-white px-4 py-2 font-medium hover:bg-stone-100 ' +
        'focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-teal-700';

    function chooseRole(r) {
        role = r;
        game.error = null;
    }

    function joinAsPlayer() {
        game.error = null;
        send('JOIN_CAMPAIGN', { campaignCode, playerName });
    }

    function joinAsDM() {
        game.error = null;
        send('JOIN_CAMPAIGN_AS_DM', { campaignCode, dmSecret });
    }

    function createCampaign() {
        game.error = null;
        send('CREATE_CAMPAIGN', {
            newCampaignName,
            newCampaignSecret
        })
        newCampaignName = '';
        newCampaignSecret = '';
    }
</script>

<main class="mx-auto flex max-w-md flex-col gap-4 p-4 pt-8">
    <h1 class="text-3xl font-bold tracking-tight">Bag Beaver</h1>

    {#if game.player}
        <p>Joined as <strong>{game.player.name}</strong></p>
        <p>Items in your inventory: {game.player.inventory.items.length}</p>
    {:else if game.dmData}
        <p>Joined as DM.</p>
        <p>Players in campaign: {game.dmData.players.length}</p>
    {:else if role === null}
        <p>How do you want to join?</p>
        <div class="flex gap-2">
            <button class="{primary} flex-1" onclick={() => chooseRole('player')}>I'm a Player</button>
            <button class="{primary} flex-1" onclick={() => chooseRole('dm')}>I'm a DM</button>
        </div>
    {:else}
        <button
        class="self-start text-sm text-stone-600 underline hover:text-stone-900"
        onclick={() => (role = null)}
        >
            Switch role
        </button>

        <label class={field}>
            Campaign
        <select class={input} bind:value={campaignCode}>
            <option value="" disabled>Select a campaign</option>
            {#each game.campaigns as c (c.code)}
                <option value={c.code}>{c.name}</option>
            {/each}
        </select>
        </label>
    
        {#if game.campaigns.length === 0}
        <p class="text-sm text-stone-600">
            {role === 'dm'
            ? 'No campaigns availiable. Reload or create a new campaign.'
            : 'No campaigns availiable. Reload or ask the DM to create one.'}
        </p>
    {/if}

    {#if role === 'player'}
        <label class={field}>
            Character name
            <input class={input} bind:value={playerName} placeholder="Same as in the campaign" />
        </label>
        <button class={primary} onclick={joinAsPlayer} disabled={!campaignCode || !playerName}>
            Join Campaign
        </button>
        {:else}
        <label class={field}>
            DM Super Secret Magic Password
            <input class={input} type="password" bind:value={dmSecret} />
        </label>
        <button class={primary} onclick={joinAsDM} disabled={!campaignCode || !dmSecret}>
            Join as DM
        </button>
    
        <h2 class="mt-4 border-t border-stone-200 pt-4 text-xl font-semibold">Create Campagin</h2>
        <label class={field}>
            Name
            <input class={input} bind:value={newCampaignName} />
        </label>
        <label class={field}>
            DM Super Secret Magic Password
            <input class={input} type="password" bind:value={newCampaignSecret} />
        </label>
        <button
            class={secondary}
            onclick={createCampaign}
            disabled={!newCampaignName || !newCampaignSecret}
        >
            Crear campaña
        </button>
        {/if}
    {/if}
    
    {#if game.error}
        <p class="rounded-md border border-red-200 bg-red-50 px-3 py-2 text-red-800" role="alert">
        {game.error}
        </p>
    {/if}
</main>