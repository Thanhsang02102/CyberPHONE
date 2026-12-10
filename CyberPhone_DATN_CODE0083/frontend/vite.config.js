// CyberPhone | Task: S2-09 | Owner theo roadmap: Sang | Chức năng: dev proxy to Spring Boot.
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
export default defineConfig(({ mode }) => {
  const isTest = mode === 'local-test'
  return {
    plugins: [vue()],
    server: {
      host: isTest ? '127.0.0.1' : 'localhost',
      port: isTest ? 5174 : 5173,
      strictPort: true,
      proxy: { '/api': isTest ? 'http://127.0.0.1:8081' : 'http://localhost:8080' }
    }
  }
})
