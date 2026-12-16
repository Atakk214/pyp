import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

/**
 * Configuración de Vite para el módulo front-end del Sistema PyP.
 * Se ejecuta en el puerto 5173 para coincidir con el origen CORS autorizado
 * en el backend Spring Boot (http://localhost:8080).
 */
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    strictPort: true,
  },
});
