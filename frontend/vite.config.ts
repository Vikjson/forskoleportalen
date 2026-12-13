import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Under utveckling skickas alla /api-anrop vidare till API Gateway på port 8080.
// Då slipper vi CORS-problem, och frontend pratar bara med EN adress.
export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
