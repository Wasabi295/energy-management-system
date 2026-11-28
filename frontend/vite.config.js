import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    // when running with `npm run dev`, API calls go through Traefik (docker compose must be running)
    proxy: {
      '/api': 'http://localhost',
    },
  },
});
