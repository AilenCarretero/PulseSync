/**
 * Barrel raíz de `shared/lib`. Reexporta todos los helpers compartidos
 * (fechas, formatos, archivos, hooks, etiquetas) para que el resto del
 * código los consuma como `import { ... } from "@/shared/lib"`.
 */
export * from "./date";
export * from "./format";
export * from "./file";
export * from "./hooks";
export * from "./labels";
