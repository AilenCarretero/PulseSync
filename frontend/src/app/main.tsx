/**
 * Punto de entrada del frontend de PulseSync.
 *
 * Vite carga este archivo desde `index.html` y se encarga de:
 *  - Montar la app React en el nodo `#root`.
 *  - Envolverla en `<StrictMode>` para detectar problemas en desarrollo.
 *  - Cargar los providers globales (router, auth, toasts, búsqueda) y el
 *    router de nivel app que decide qué portal mostrar según el rol.
 *  - Importar la hoja de estilos base (Tailwind + tokens del sistema).
 */
import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { AppProviders } from "./providers";
import { AppRouter } from "./router/AppRouter";
import "./styles/index.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <AppProviders>
      <AppRouter />
    </AppProviders>
  </StrictMode>,
);
