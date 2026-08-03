import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5173,
    // En developpement, les appels a /api sont relayes vers le backend Spring Boot :
    // le navigateur ne voit qu'une seule origine, aucun probleme de CORS a gerer
    // pendant le developpement local (npm run dev).
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
})
