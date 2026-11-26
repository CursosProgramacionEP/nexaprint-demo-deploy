import { useState } from 'react';
import { Bell, LogOut, Palette, ShieldCheck, UserRound } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { useTheme } from '../../shared/ThemeProvider';
import { roles } from '../../shared/catalogs';
import { Dialog } from '../../shared/ui/Dialog';
import { Button } from '../../shared/ui/Button';

const tabs = [
  ['profile', 'Mi cuenta', UserRound], ['appearance', 'Apariencia', Palette],
  ['notifications', 'Notificaciones', Bell], ['security', 'Sesión', ShieldCheck],
];

export function AccountSettings({ user, preference, onClose }) {
  const [tab, setTab] = useState('profile');
  const { theme, toggleTheme } = useTheme();
  const { logout } = useAuth();

  return (
    <Dialog title="Ajustes de cuenta" onClose={onClose}>
      <div className="settings-tabs" aria-label="Secciones de ajustes">
        {tabs.map(([value, label, Icon]) => <button key={value}
          aria-pressed={tab === value} className={tab === value ? 'selected' : ''}
          onClick={() => setTab(value)}><Icon size={17} />{label}</button>)}
      </div>
      <section className="settings-content">
        {tab === 'profile' && <>
          <h3>Información de tu cuenta</h3>
          <dl className="detail-list"><div><dt>Nombre completo</dt><dd>{user.nombreCompleto}</dd></div>
            <div><dt>Correo</dt><dd>{user.email}</dd></div>
            <div><dt>Rol</dt><dd>{roles[user.rol]}</dd></div></dl>
          <p className="form-note">Para modificar tu nombre, solicita el cambio al administrador en Usuarios.</p>
        </>}
        {tab === 'appearance' && <>
          <h3>Elige cómo se ve tu espacio</h3>
          <p>La preferencia se guarda en este navegador.</p>
          <div className="theme-options">{[['light', 'Claro'], ['dark', 'Oscuro']].map(([value, label]) =>
            <button key={value} className={theme === value ? 'selected' : ''}
              aria-pressed={theme === value} onClick={() => { if (theme !== value) toggleTheme(); }}>
              <span className={'theme-preview ' + value} /><strong>{label}</strong>
            </button>)}</div>
        </>}
        {tab === 'notifications' && <>
          <h3>Notificaciones de tu taller</h3>
          <label className="settings-switch"><span>Mostrar estados y alertas en la campana</span>
            <input type="checkbox" checked={preference.enabled}
              onChange={event => preference.update(event.target.checked)} /></label>
          <p className="form-note">Se guarda para tu cuenta en este navegador. La campana consulta los datos actuales del taller; no envía correos ni avisos al teléfono.</p>
        </>}
        {tab === 'security' && <>
          <h3>Tu sesión actual</h3><p>Has iniciado sesión con {user.email}.</p>
          <p className="form-note">Cerrar sesión elimina el acceso de esta pestaña. Tus archivos y trabajos se conservan.</p>
          <Button variant="danger" icon={LogOut} onClick={logout}>Cerrar sesión</Button>
        </>}
      </section>
    </Dialog>
  );
}
