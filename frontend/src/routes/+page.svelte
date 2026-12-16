<script lang="ts">
    import { game, send } from '$lib/socket.svelte';
    import { field, input, primary, primaryFront, secondary, secondaryFront } from '$lib/talwindstyles.js';

    let role: string | null = $state(null);
    let campaignCode = $state('');
    let playerName = $state('');
    let dmSecret = $state('');
    let newCampaignName = $state('');
    let newCampaignSecret = $state('');


    function chooseRole(r: string | null) {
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
            campaignName: newCampaignName,
            dmSecret: newCampaignSecret
        })
        newCampaignName = '';
        newCampaignSecret = '';
    }
</script>

<main class="mx-auto flex max-w-md flex-col gap-4 p-4 pt-8">
    <h1 class="text-3xl font-bold tracking-tight">Bag Beaver</h1>

    {#if role === null}
        <p>How do you want to join?</p>
        <div class="flex justify-center gap-2">
            <button class={primary} onclick={() => chooseRole('player')}>
                <span class={primaryFront}>
                    I'm a Player
                </span>
            </button>
            <button class={secondary} onclick={() => chooseRole('dm')}>
                <span class={secondaryFront}>
                    I'm a DM
                </span>
            </button>
        </div>
    {:else}
        <button class={secondary} onclick={() => (role = null)}>
            <span class={secondaryFront}>
                Switch role
            </span>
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
            <span class={primaryFront}>
                Join Campaign
            </span>
        </button>
    {:else}
        <label class={field}>
            DM Super Secret Magic Password
            <input class={input} type="password" bind:value={dmSecret} />
        </label>
        <button class={primary} onclick={joinAsDM} disabled={!campaignCode || !dmSecret}>
            <span class={primaryFront}>
                Join as DM
            </span>
        </button>
    
        <h2 class="pt-4 text-xl font-semibold">Create Campaign</h2>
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
            <span class={secondaryFront}>
                Create Campaign
            </span>

        </button>
    {/if}
    {/if}
    
    {#if game.error}
        <p class="rounded-md border border-red-200 bg-red-50 px-3 py-2 text-red-800" role="alert">
        {game.error}
        </p>
    {/if}
</main>