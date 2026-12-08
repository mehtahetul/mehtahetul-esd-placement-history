import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The backend allows CORS + Google redirect only for http://localhost:3000, so keep this port fixed.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    strictPort: true,
  },
});
