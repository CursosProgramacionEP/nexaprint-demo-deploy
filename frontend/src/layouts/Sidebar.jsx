import { NavLink } from 'react-router-dom';
import { ChevronRight, LogOut } from 'lucide-react';
import { useAuth } from '../modules/auth/AuthProvider';
import { navigation } from '../app/navigation';

export function Sidebar({ mobileOpen }) {
  const { user, logout } = useAuth();
  const items = navigation.filter(item => !item.roles || item.roles.includes(user.rol));
  const label = item => user.rol === 'CLIENTE' && item.clientLabel ? item.clientLabel : item.label;

  return (
    <aside id="app-navigation" className={`sidebar ${mobileOpen ? 'mobile-open' : ''}`}
      aria-label="Navegación principal">
      <nav>
        {items.map(item => (
          <NavLink key={item.path} to={item.path} aria-label={label(item)}
            title={label(item)}
            className={({ isActive }) => `nav-item ${isActive ? 'active' : ''}`}>
            <item.icon size={21} />
            <span>{label(item)}</span>
            <ChevronRight className="nav-chevron" size={15} />
          </NavLink>
        ))}
      </nav>
      <button className="sidebar-logout" onClick={logout} title="Cerrar sesión"
        aria-label="Cerrar sesión">
        <LogOut size={21} /><span>Cerrar sesión</span>
      </button>
    </aside>
  );
}
