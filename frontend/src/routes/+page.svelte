<script lang="ts">
    import { game, send } from '$lib/socket.svelte';
    import { locale, t } from '$lib/i18n';
    import { field, input, playerLabel, primary, primaryFront, secondary, secondaryFront } from '$lib/talwindstyles.js';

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

    $effect(() => {
		if (typeof document !== 'undefined') {
			document.documentElement.lang = $locale;
		}
	});
</script>

<main class="mx-auto flex max-w-md flex-col gap-4 p-4 pt-8">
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

    <h1 class="text-3xl font-bold tracking-tight">{t($locale, 'appName')}</h1>

    {#if role === null}
        <p>{t($locale, 'joinPrompt')}</p>
        <div class="flex justify-center gap-2">
            <button class={primary} onclick={() => chooseRole('player')}>
                <span class={primaryFront}>
                    {t($locale, 'playerRole')}
                </span>
            </button>
            <button class={secondary} onclick={() => chooseRole('dm')}>
                <span class={secondaryFront}>
                    {t($locale, 'dmRole')}
                </span>
            </button>
        </div>
    {:else}
        <button class={secondary} onclick={() => (role = null)}>
            <span class={secondaryFront}>
                {t($locale, 'switchRole')}
            </span>
        </button>

        <label class={field}>
            {t($locale, 'campaignLabel')}
            <select class={input} bind:value={campaignCode}>
                <option value="" disabled>{t($locale, 'selectCampaign')}</option>
                {#each game.campaigns as c (c.code)}
                    <option value={c.code}>{c.name}</option>
                {/each}
            </select>
        </label>
    
        {#if game.campaigns.length === 0}
        <p class="text-sm text-stone-600">
            {role === 'dm'
            ? t($locale, 'noCampaignsCreateOrReload')
            : t($locale, 'noCampaignsAskDm')}
        </p>
    {/if}

    {#if role === 'player'}
        <label class={field}>
            {t($locale, 'characterName')}
            <input class={input} bind:value={playerName} placeholder={t($locale, 'characterNamePlaceholder')} />
        </label>
        <button class={primary} onclick={joinAsPlayer} disabled={!campaignCode || !playerName}>
            <span class={primaryFront}>
                {t($locale, 'joinCampaign')}
            </span>
        </button>
    {:else}
        <label class={field}>
            {t($locale, 'dmPassword')}
            <input class={input} type="password" bind:value={dmSecret} />
        </label>
        <button class={primary} onclick={joinAsDM} disabled={!campaignCode || !dmSecret}>
            <span class={primaryFront}>
                {t($locale, 'joinAsDm')}
            </span>
        </button>
    
        <h2 class="pt-4 text-xl font-semibold">{t($locale, 'createCampaign')}</h2>
        <label class={field}>
            {t($locale, 'name')}
            <input class={input} bind:value={newCampaignName} />
        </label>
        <label class={field}>
            {t($locale, 'dmPassword')}
            <input class={input} type="password" bind:value={newCampaignSecret} />
        </label>
        <button
            class={secondary}
            onclick={createCampaign}
            disabled={!newCampaignName || !newCampaignSecret}
        >
            <span class={secondaryFront}>
                {t($locale, 'createCampaign')}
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