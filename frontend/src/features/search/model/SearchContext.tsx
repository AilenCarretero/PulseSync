import { createContext, useContext, useEffect, useState, type ReactNode } from "react";
import { useLocation } from "react-router-dom";

// =============================================================================
//  SearchContext — query global del topbar.
//  Las páginas que quieren ofrecer filtro lo leen con useSearch() y filtran
//  su listado contra `query`. Al cambiar de ruta se resetea para no arrastrar
//  el texto de una pantalla a otra.
// =============================================================================
interface SearchContextValue {
  query: string;
  setQuery: (q: string) => void;
}

const SearchContext = createContext<SearchContextValue | null>(null);

export function SearchProvider({ children }: { children: ReactNode }) {
  const [query, setQuery] = useState("");
  const location = useLocation();

  // Reset al navegar a una pantalla distinta.
  useEffect(() => {
    setQuery("");
  }, [location.pathname]);

  return (
    <SearchContext.Provider value={{ query, setQuery }}>{children}</SearchContext.Provider>
  );
}

export function useSearch(): SearchContextValue {
  const ctx = useContext(SearchContext);
  if (!ctx) throw new Error("useSearch debe usarse dentro de <SearchProvider>");
  return ctx;
}
