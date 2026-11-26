import { useEffect, useState } from 'react';
import { Outlet, useLocation } from 'react-router-dom';
import { useAuth } from '../modules/auth/AuthProvider';
import { Navbar } from './Navbar';
import { Sidebar } from './Sidebar';
import { Footer } from './Footer';

export default function AppLayout() {
  const { user } = useAuth();
  const { pathname } = useLocation();
  const [mobileOpen, setMobileOpen] = useState(false);
  const [collapsed, setCollapsed] = useState(false);

  useEffect(() => {
    setMobileOpen(false);
    document.querySelector('#main-content')?.focus();
  }, [pathname]);

  useEffect(() => {
    function closeMenu(event) {
      if (event.key === 'Escape') setMobileOpen(false);
    }
    window.addEventListener('keydown', closeMenu);
    return () => window.removeEventListener('keydown', closeMenu);
  }, []);

  return (
    <div className={`app-shell ${collapsed ? 'sidebar-collapsed' : ''}`}>
      <a className="skip-link" href="#main-content">Ir al contenido</a>
      <Navbar
        key={user.id + '-' + user.rol}
        collapsed={collapsed}
        mobileOpen={mobileOpen}
        onToggleSidebar={() => setCollapsed(value => !value)}
        onToggleMobile={() => setMobileOpen(value => !value)}
      />
      {mobileOpen && <button className="sidebar-overlay" aria-label="Cerrar menú"
        onClick={() => setMobileOpen(false)} />}
      <Sidebar collapsed={collapsed} mobileOpen={mobileOpen}
        onClose={() => setMobileOpen(false)} />
      <div className="workspace">
        <main id="main-content" tabIndex={-1}>
          <Outlet key={user.id + '-' + user.rol} />
        </main>
        <Footer />
      </div>
    </div>
  );
}
