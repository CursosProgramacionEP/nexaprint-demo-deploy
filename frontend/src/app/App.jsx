import { lazy, Suspense } from 'react';
import { Link, Navigate, Outlet, Route, Routes, useLocation } from 'react-router-dom';
import { useAuth } from '../modules/auth/AuthProvider';
import { ResourceState } from '../shared/ui/Feedback';
import AppLayout from '../layouts/AppLayout';
import AuthPage from '../modules/auth/AuthPage';
import PasswordRecoveryPage from '../modules/auth/PasswordRecoveryPage';
import PasswordResetPage from '../modules/auth/PasswordResetPage';

const Dashboard = lazy(() => import('../modules/dashboard/DashboardPage'));
const Inventory = lazy(() => import('../modules/inventario/InventoryPage'));
const Movements = lazy(() => import('../modules/inventario/MovementsPage'));
const Files = lazy(() => import('../modules/archivos/FilesPage'));
const Printers = lazy(() => import('../modules/produccion/PrintersPage'));
const Production = lazy(() => import('../modules/produccion/ProductionPage'));
const Users = lazy(() => import('../modules/usuarios/UsersPage'));

/**
 * Restringe las rutas por sesión y rol mientras se comprueba el perfil en el servidor.
 *
 * @param {Object} props Lista opcional de roles autorizados.
 * @returns {JSX.Element} Ruta hija, carga, error o redirección al login.
 * @author Grupo 07
 */
function Protected({ roles }) {
  const { user, loading, error, refresh } = useAuth();
  const location = useLocation();
  if (loading || error) return <ResourceState resource={{ loading, error, reload: refresh }} />;
  if (!user) return <Navigate to="/login" state={{ from: location }} replace />;
  if (roles && !roles.includes(user.rol)) return <div className="state-block"><h1>Este espacio no está disponible para tu rol</h1><Link className="button primary" to="/dashboard">Volver al inicio</Link></div>;
  return <Outlet />;
}
export default function App() {
  return <Suspense fallback={<ResourceState resource={{ loading: true }} />}>
    <Routes>
      <Route path="/login" element={<AuthPage key="login" />} />
      <Route path="/register" element={<AuthPage key="register" register />} />
      <Route path="/recuperar-acceso" element={<PasswordRecoveryPage />} />
      <Route path="/restablecer-contrasena" element={<PasswordResetPage />} />
      <Route element={<Protected />}><Route element={<AppLayout />}>
        <Route path="/dashboard" element={<Dashboard />} />
        <Route path="/archivos" element={<Files />} />
        <Route path="/produccion" element={<Production />} />
        <Route element={<Protected roles={['ADMIN', 'OPERADOR']} />}>
          <Route path="/inventario" element={<Inventory />} />
          <Route path="/movimientos" element={<Movements />} />
          <Route path="/impresoras" element={<Printers />} />
        </Route>
        <Route element={<Protected roles={['ADMIN']} />}><Route path="/usuarios" element={<Users />} /></Route>
        <Route index element={<Navigate to="/dashboard" replace />} />
        <Route path="*" element={<div className="state-block"><h1>No encontramos esa página</h1><Link to="/dashboard" className="button primary">Ir al inicio</Link></div>} />
      </Route></Route>
    </Routes>
  </Suspense>;
}

