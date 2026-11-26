import { useEffect, useRef, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { Bell, ChevronDown, LogOut, Menu, Moon, PanelLeftClose, PanelLeftOpen, Settings, Sun, UserRound } from 'lucide-react';
import { useAuth } from '../modules/auth/AuthProvider';
import { useTheme } from '../shared/ThemeProvider';
import { roles } from '../shared/catalogs';
import { Button } from '../shared/ui/Button';
import { Logo } from './Logo';
import { NotificationsPanel } from '../modules/cuenta/NotificationsPanel';
import { AccountSettings } from '../modules/cuenta/AccountSettings';
import { useNotificationPreference } from '../modules/cuenta/useNotificationPreference';

export function Navbar({ collapsed, mobileOpen, onToggleSidebar, onToggleMobile }) {
  const { user, logout } = useAuth();
  const { theme, toggleTheme } = useTheme();
  const { pathname } = useLocation();
  const [open, setOpen] = useState(null);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const preference = useNotificationPreference(user.id);
  const root = useRef(null);
  const notificationButton = useRef(null);
  const accountButton = useRef(null);
  const firstName = user.nombreCompleto.trim().split(/\s+/)[0];

  useEffect(() => { setOpen(null); }, [pathname]);
  useEffect(() => {
    function outside(event) {
      if (!root.current?.contains(event.target)) setOpen(null);
    }
    function escape(event) {
      if (event.key !== 'Escape' || !open) return;
      setOpen(null);
      (open === 'notifications' ? notificationButton : accountButton).current?.focus();
    }
    document.addEventListener('pointerdown', outside);
    document.addEventListener('keydown', escape);
    return () => {
      document.removeEventListener('pointerdown', outside);
      document.removeEventListener('keydown', escape);
    };
  }, [open]);

  function toggle(name) { setOpen(value => value === name ? null : name); }

  return (
    <>
      <header className="topbar" ref={root}>
        <div className="topbar-left">
          <Logo />
          <Button className="desktop-only" variant="ghost"
            icon={collapsed ? PanelLeftOpen : PanelLeftClose}
            aria-label={collapsed ? 'Expandir menú' : 'Contraer menú'}
            aria-controls="app-navigation" aria-expanded={!collapsed} onClick={onToggleSidebar} />
          <Button className="mobile-only" variant="ghost" icon={Menu}
            aria-label={mobileOpen ? 'Cerrar menú' : 'Abrir menú'}
            aria-controls="app-navigation" aria-expanded={mobileOpen} onClick={onToggleMobile} />
        </div>
        <p className="navbar-tagline">Trazabilidad, <span>IA y control</span> en un solo clic</p>
        <div className="topbar-right">
          <Button variant="ghost" icon={theme === 'dark' ? Sun : Moon}
            aria-label="Cambiar tema" title="Cambiar tema" onClick={toggleTheme} />
          <div className="nav-dropdown">
            <button className="navbar-icon-button" ref={notificationButton}
              aria-label="Notificaciones" title="Notificaciones"
              aria-expanded={open === 'notifications'} aria-controls="notification-panel"
              onClick={() => toggle('notifications')}><Bell size={21} /></button>
            {open === 'notifications' && <NotificationsPanel user={user}
              enabled={preference.enabled} onClose={() => setOpen(null)} />}
          </div>
          <div className="nav-dropdown">
            <button className="account-trigger" ref={accountButton}
              aria-label={'Menú de cuenta de ' + firstName}
              aria-expanded={open === 'account'} aria-controls="account-panel"
              onClick={() => toggle('account')}>
              <span className="avatar"><UserRound size={22} /></span>
              <span className="user-details"><strong>{firstName}</strong><small>{roles[user.rol]}</small></span>
              <ChevronDown size={16} className={open === 'account' ? 'chevron-open' : ''} />
            </button>
            {open === 'account' && <div id="account-panel" className="navbar-popover account-popover">
              <p className="account-email">{user.email}</p>
              <button onClick={() => { setOpen(null); setSettingsOpen(true); }}>
                <Settings size={18} />Ajustes de cuenta
              </button>
              <button className="danger-text" onClick={logout}><LogOut size={18} />Cerrar sesión</button>
            </div>}
          </div>
        </div>
      </header>
      {settingsOpen && <AccountSettings user={user} preference={preference}
        onClose={() => setSettingsOpen(false)} />}
    </>
  );
}
