import { useCallback, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Bell, RefreshCw } from 'lucide-react';
import { loadNotifications } from './notificationService';
import { useResource } from '../../shared/useResource';
import { ResourceState } from '../../shared/ui/Feedback';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { Button } from '../../shared/ui/Button';

const headings = {
  CLIENTE: 'Estado de tus trabajos',
  OPERADOR: 'Estado de las impresoras',
  ADMIN: 'Insumos por reponer',
};

export function NotificationsPanel({ user, enabled, onClose }) {
  return (
    <section id="notification-panel" className="navbar-popover notification-popover"
      aria-label="Notificaciones">
      {enabled ? <LiveNotifications user={user} onClose={onClose} /> : (
        <div className="notification-empty"><Bell size={26} /><h2>Notificaciones desactivadas</h2>
          <p>Puedes activarlas en Ajustes de cuenta → Notificaciones.</p></div>
      )}
    </section>
  );
}

function LiveNotifications({ user, onClose }) {
  const loader = useCallback(signal => loadNotifications(user, signal), [user.id, user.rol]);
  const resource = useResource(loader);

  useEffect(() => {
    function refresh() { if (!document.hidden) resource.reload(); }
    const interval = window.setInterval(refresh, 30000);
    window.addEventListener('focus', refresh);
    return () => { window.clearInterval(interval); window.removeEventListener('focus', refresh); };
  }, [resource.reload]);

  const items = resource.data || [];
  return (
    <>
      <div className="popover-heading"><div><h2>{headings[user.rol] || 'Notificaciones'}</h2>
        <p>Estados actuales · actualización cada 30 s</p></div>
        <Button variant="ghost" icon={RefreshCw} aria-label="Actualizar notificaciones"
          disabled={resource.loading} onClick={resource.reload} />
      </div>
      <ResourceState resource={resource}>
        {items.length ? <div className="notification-list">
          {items.map(item => <Link key={item.id} to={item.path} onClick={onClose}
            className="notification-item"><strong>{item.title}</strong>
            <p>{item.detail}</p><StatusBadge value={item.state} /></Link>)}
        </div> : <div className="notification-empty"><Bell size={26} />
          <p>{user.rol === 'ADMIN' ? 'No hay insumos que necesiten reposición.' : 'Todavía no hay datos para mostrar.'}</p></div>}
      </ResourceState>
    </>
  );
}
