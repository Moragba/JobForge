import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [react()],
  server: {
    port: 8091,
    strictPort: true,
    watch: {
      usePolling: true,
    },    
    proxy: {
      '/api': {
        target: 'http://backend:8090',
        changeOrigin: true,
        secure: false,
      },
    },
  }
})
