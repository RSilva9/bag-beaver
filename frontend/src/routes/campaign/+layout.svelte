<script>
	import Navbar from '$lib/components/Navbar.svelte';

	let { children } = $props();

</script>

<svelte:head><link rel="icon" /></svelte:head>
<Navbar />
{@render children()}
