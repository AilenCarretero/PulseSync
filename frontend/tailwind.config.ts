/**
 * Configuración de Tailwind CSS.
 *
 * Mapea los tokens de diseño (variables CSS definidas en
 * `src/app/styles/index.css`) a utilidades de Tailwind. Por eso las
 * clases como `bg-primary`, `text-text-muted`, `rounded-sm`, etc. en
 * realidad apuntan a `var(--primary)`, `var(--text-muted)`, etc., y
 * cambiar el sistema de diseño se reduce a tocar los tokens del CSS.
 *
 * También extiende keyframes y animaciones propias (pop, slidein, spin)
 * usadas por modales, toasts y el spinner de carga.
 */
import type { Config } from "tailwindcss";

export default {
  content: ["./index.html", "./src/**/*.{ts,tsx}"],
  theme: {
    extend: {
      colors: {
        primary: {
          DEFAULT: "var(--primary)",
          dark: "var(--primary-dark)",
          darker: "var(--primary-darker)",
          light: "var(--primary-light)",
          100: "var(--primary-100)",
        },
        accent: "var(--accent)",
        navy: "var(--navy)",

        // Superficies y tipografía
        bg: "var(--bg)",
        surface: {
          DEFAULT: "var(--surface)",
          2: "var(--surface-2)",
        },
        text: {
          DEFAULT: "var(--text)",
          muted: "var(--text-muted)",
          faint: "var(--text-faint)",
        },

        // Bordes
        "border-soft": "var(--border)",
        "border-strong": "var(--border-strong)",

        // Estados
        success: {
          DEFAULT: "var(--success)",
          bg: "var(--success-bg)",
        },
        warning: {
          DEFAULT: "var(--warning)",
          bg: "var(--warning-bg)",
        },
        danger: {
          DEFAULT: "var(--danger)",
          bg: "var(--danger-bg)",
        },
        info: {
          DEFAULT: "var(--info)",
          bg: "var(--info-bg)",
        },
        muted: {
          bg: "var(--muted-bg)",
          fg: "var(--muted-fg)",
        },
      },
      borderRadius: {
        DEFAULT: "var(--radius)",
        sm: "var(--radius-sm)",
        lg: "var(--radius-lg)",
      },
      boxShadow: {
        sm: "var(--shadow-sm)",
        DEFAULT: "var(--shadow)",
        lg: "var(--shadow-lg)",
      },
      fontFamily: {
        sans: [
          "Segoe UI",
          "system-ui",
          "-apple-system",
          "Helvetica Neue",
          "Arial",
          "sans-serif",
        ],
      },
      spacing: {
        sidebar: "var(--sidebar-w)",
      },
      keyframes: {
        pop: {
          from: { opacity: "0", transform: "translateY(8px) scale(0.99)" },
          to: { opacity: "1", transform: "none" },
        },
        slidein: {
          from: { opacity: "0", transform: "translateX(20px)" },
          to: { opacity: "1", transform: "none" },
        },
        spin: {
          to: { transform: "rotate(360deg)" },
        },
      },
      animation: {
        pop: "pop 0.16s ease-out",
        slidein: "slidein 0.18s ease-out",
        spin: "spin 0.7s linear infinite",
      },
    },
  },
  plugins: [],
} satisfies Config;
