import { createContext, useContext, useEffect, useState } from 'react';
const ThemeContext = createContext(null);
/**
 * Aplica un único tema a toda la aplicación y conserva la elección en el navegador.
 *
 * @param {Object} props Propiedades con los componentes hijos.
 * @returns {JSX.Element} Proveedor de tema de React.
 * @author Grupo 07
 */
export function ThemeProvider({ children }) {
  const [theme, setTheme] = useState(() => localStorage.getItem('nexaprint_theme') === 'light' ? 'light' : 'dark');
  useEffect(() => {
    document.documentElement.dataset.theme = theme;
    localStorage.setItem('nexaprint_theme', theme);
  }, [theme]);
  return <ThemeContext.Provider value={{ theme, toggleTheme: () => setTheme(value => value === 'dark' ? 'light' : 'dark') }}>{children}</ThemeContext.Provider>;
}
export const useTheme = () => useContext(ThemeContext);

