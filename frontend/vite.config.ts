import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'
import tailwindcss from '@tailwindcss/vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    react(),
    tailwindcss(),
  ],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/fhir': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/swagger-ui.html': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/swagger-ui': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/v3/api-docs': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      },
      '/h2-console': {
        target: 'http://localhost:8081',
        changeOrigin: true,
      }
    }
  }
})
