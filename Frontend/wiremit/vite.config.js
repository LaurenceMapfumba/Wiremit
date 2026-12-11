import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
      '/customers': 'http://localhost:8080',
      '/health': 'http://localhost:8080',
      '/transfers': 'http://localhost:8080',
    },
  },
})
