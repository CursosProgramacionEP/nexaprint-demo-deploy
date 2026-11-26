import { AlertCircle, CheckCircle2, Inbox, LoaderCircle, RefreshCw } from 'lucide-react';
import { Button } from './Button';
export function Alert({ children, success = false }) {
  if (!children) return null;
  const Icon = success ? CheckCircle2 : AlertCircle;
  return <div className={`alert ${success ? 'success' : ''}`} role={success ? 'status' : 'alert'}><Icon size={18} /><span>{children}</span></div>;
}
/**
 * Muestra la carga inicial y mantiene el contenido durante las actualizaciones para evitar saltos de página.
 *
 * @param {Object} props Recurso con datos, carga, error y recarga, y contenido de la vista.
 * @returns {JSX.Element} Contenido persistente o estado inicial de carga/error.
 * @author Grupo 07
 */
export function ResourceState({ resource, children }) {
  const hasData = resource.data !== null && resource.data !== undefined;
  if (resource.loading && !hasData) return <div className="state-block" role="status"><LoaderCircle className="spin" /><p>Cargando información…</p></div>;
  if (resource.error && !hasData) return <div className="state-block"><Alert>{resource.error.message}</Alert><Button variant="secondary" icon={RefreshCw} onClick={resource.reload}>Reintentar</Button></div>;
  return <>
    {resource.loading && <span className="sr-only" role="status">Actualizando información…</span>}
    {resource.error && <div className="resource-refresh-error"><Alert>{resource.error.message} Se conserva la información anterior.</Alert>
      <Button variant="secondary" icon={RefreshCw} onClick={resource.reload}>Reintentar</Button></div>}
    {children}
  </>;
}
export function EmptyState({ title = 'Todavía no hay registros', description = 'Los elementos aparecerán aquí cuando los agregues.', children }) {
  return <div className="state-block empty"><div className="empty-icon"><Inbox size={30} /></div><h3>{title}</h3><p>{description}</p>{children}</div>;
}

