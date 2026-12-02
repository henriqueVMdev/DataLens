import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
    tailwindcss(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  // Em desenvolvimento, /api/... vai para a API Java, que já responde em /api.
  // O proxy repassa a origem do navegador: a API libera http://localhost:5173 por padrão (CORS_ORIGENS no .env).
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
