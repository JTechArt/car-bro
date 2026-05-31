import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: { '@': path.resolve(__dirname, './src') },
  },
  server: {
    port: 3000,        // always use 3000, no matter how you start it
    strictPort: true,  // fail clearly instead of silently picking another port
  },
});
