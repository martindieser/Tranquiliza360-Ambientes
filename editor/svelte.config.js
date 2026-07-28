import adapter from '@sveltejs/adapter-static';
import { vitePreprocess } from '@sveltejs/vite-plugin-svelte';

/** @type {import('@sveltejs/kit').Config} */
const config = {
   preprocess: vitePreprocess(),
   kit: {
       // Configurar el adapter estático
       adapter: adapter({
           pages: 'build',
           assets: 'build',
           fallback: 'index.html', // <--- ESTO ES CLAVE PARA LA SPA
           precompress: false,
           strict: true
       })
   }
};

export default config;