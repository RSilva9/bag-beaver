import adapter from '@sveltejs/adapter-static';

/** @type {import('@sveltejs/kit').Config} */
const config = {
	kit: {
		adapter: adapter({ fallback: 'index.html' })
	},
	vitePlugin: {
		compilerOptions: {
			runes: ({ filename }) =>
				filename.split(/[/\\]/).includes('node_modules') ? undefined : true
		}
	}
};

export default config;