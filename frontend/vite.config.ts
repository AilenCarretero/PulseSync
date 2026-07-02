/**
 * Configuración de Vite para el frontend de PulseSync.
 *
 * Define el plugin de React, el alias `@` → `src` (que es el que usan
 * todos los imports del código) y los puertos para `dev` (5173) y
 * `preview` (4173). El backend de Spring Boot ya tiene CORS habilitado
 * para esos puertos más el 3000 (alternativa común de desarrollo).
 */
import path from "node:path";
import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  server: {
    port: 5173,
    host: true,
  },
  preview: {
    port: 4173,
  },
});
