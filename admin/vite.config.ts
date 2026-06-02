import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import path from 'path';

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: { '@': path.resolve(__dirname, './src') },
  },
  server: {
    port: 4673,        // project-specific port — avoids conflicts with other local Docker stacks
    strictPort: true,  // fail clearly instead of silently picking another port
  },
});
