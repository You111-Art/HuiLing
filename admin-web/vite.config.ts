import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), 'VITE_')
  return {
    plugins: [vue()],
    resolve: {
      alias: {
        '@': fileURLToPath(new URL('./src', import.meta.url))
      }
    },
    server: {
      host: '0.0.0.0',
      port: 5173,
      proxy: env.VITE_PROXY_API === 'true'
        ? {
            '/api': {
              target: env.VITE_API_BASE?.replace(/\/api$/, '') || 'http://localhost:8094',
              changeOrigin: true
            }
          }
        : undefined
    },
    test: {
      globals: true,
      environment: 'jsdom',
      include: ['src/**/__tests__/**/*.test.ts'],
      coverage: {
        provider: 'v8',
        include: ['src/utils/format.ts', 'src/api/request.ts'],
        thresholds: {
          lines: 80
        }
      }
    }
  }
})
