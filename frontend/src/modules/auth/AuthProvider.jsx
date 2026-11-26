import { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { authService } from './authService';
import { session, SESSION_EXPIRED } from '../../shared/api';

const AuthContext = createContext(null);
/**
 * Gestiona la sesión, carga el perfil desde la API y borra el acceso cuando el servidor rechaza el token.
 *
 * @param {Object} props Componentes hijos que necesitan la sesión.
 * @returns {JSX.Element} Proveedor de autenticación.
 * @author Grupo 07
 */
export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const logout = useCallback(() => { session.clear(); setUser(null); setError(null); setLoading(false); }, []);
  const refresh = useCallback(async () => {
    const token = session.get();
    if (!token) { setUser(null); setLoading(false); return; }
    try {
      const profile = await authService.me();
      if (session.get() === token) { setUser(profile); setError(null); }
    } catch (failure) {
      if (session.get() === token) setError(failure);
    } finally { setLoading(false); }
  }, []);
  useEffect(() => {
    refresh();
    window.addEventListener(SESSION_EXPIRED, logout);
    window.addEventListener('focus', refresh);
    return () => { window.removeEventListener(SESSION_EXPIRED, logout); window.removeEventListener('focus', refresh); };
  }, [logout, refresh]);
/**
 * Autentica o registra la cuenta y consulta el perfil real antes de habilitar las rutas privadas.
 *
 * @param {Object} values Correo, contraseña y nombre para el registro.
 * @param {boolean} [register=false] Indica si se creará una cuenta cliente.
 * @returns {Promise<void>} Finaliza cuando la sesión y el perfil están disponibles.
 * @throws {ApiError} Si la API rechaza las credenciales o no permite consultar el perfil.
 * @author Grupo 07
 */
  async function authenticate(values, register = false) {
    const result = await (register ? authService.register(values) : authService.login(values));
    session.set(result.token);
    try {
      const profile = await authService.me();
      setUser(profile); setError(null);
    } catch (failure) { logout(); throw failure; }
  }
  return <AuthContext.Provider value={{ user, loading, error, refresh, logout, authenticate }}>{children}</AuthContext.Provider>;
}
export const useAuth = () => useContext(AuthContext);

