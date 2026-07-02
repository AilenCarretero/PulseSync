/**
 * Configuración de PostCSS.
 *
 * Habilita Tailwind CSS (que transforma `@tailwind base/components/utilities`
 * en las clases utilitarias) y Autoprefixer (que agrega prefijos de browser
 * a las propiedades que lo necesitan). Vite lo carga automáticamente.
 */
export default {
  plugins: {
    tailwindcss: {},
    autoprefixer: {},
  },
};
