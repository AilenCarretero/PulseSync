/// <reference types="vite/client" />

/**
 * Tipado de las variables de entorno expuestas por Vite a través de
 * `import.meta.env`. Solo las variables prefijadas con `VITE_` están
 * disponibles en el bundle del cliente.
 *
 *  - VITE_API_URL: URL base del backend (ver `shared/config/env.ts`).
 */
interface ImportMetaEnv {
  readonly VITE_API_URL?: string;
}

interface ImportMeta {
  readonly env: ImportMetaEnv;
}
