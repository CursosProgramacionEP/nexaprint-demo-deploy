import { useCallback } from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Plus, Layers, Boxes, Printer, FolderOpen, Clock, CheckCircle2, AlertTriangle } from 'lucide-react';
import { useAuth } from '../auth/AuthProvider';
import { jobsApi, printersApi } from '../produccion/productionService';
import { inventoryApi } from '../inventario/inventoryService';
import { filesApi } from '../archivos/fileService';
import { isStaff, canRequestJob } from '../../shared/permissions';
import { useResource } from '../../shared/useResource';
import { PageHeader, StatCard } from '../../shared/ui/PageHeader';
import { StatusBadge } from '../../shared/ui/StatusBadge';
import { EmptyState, ResourceState } from '../../shared/ui/Feedback';
import { jobCode, date, number } from '../../shared/format';
import { units } from '../../shared/catalogs';
export default function DashboardPage() {
  const { user } = useAuth(), staff = isStaff(user);
  const loader = useCallback(async signal => {
    const [jobs, files, supplies, printers] = await Promise.all([jobsApi.list(signal), filesApi.list(signal),
      staff ? inventoryApi.list(signal) : Promise.resolve([]), staff ? printersApi.list(signal) : Promise.resolve([])]);
    return { jobs, files, supplies, printers };
  }, [staff]);
  const resource = useResource(loader);
  const { jobs = [], files = [], supplies = [], printers = [] } = resource.data || {};
  const low = supplies.filter(item => item.stockActual <= item.stockMinimo);
  const recent = [...jobs].sort((a, b) => b.id - a.id).slice(0, 5);
  return <div className="dashboard-page">
    <PageHeader title="Panel general" />
    <section className="welcome-banner"><div className="welcome-content"><span className="welcome-label"><i />TU ESPACIO DE TRABAJO</span>
      <h2>Hola, {user.nombreCompleto.split(' ')[0]}<span className="accent">.</span></h2>
      <p>{staff ? 'Todo listo para transformar ideas en piezas.' : 'Tus ideas tienen un lugar para tomar forma.'}</p>
      {canRequestJob(user) && <Link className="button primary hero-cta" to="/produccion?nuevo=1"><Plus size={17} />Nueva solicitud</Link>}
      </div>
      <div className="welcome-art" aria-hidden="true"><div /><div /><div /><span>N</span></div>
    </section>
    <ResourceState resource={resource}>
      <div className="stats-grid"><StatCard label="Trabajos activos" value={jobs.filter(job => job.estado !== 'TERMINADO').length} detail={jobs.filter(job => job.estado === 'EN_PROCESO').length + ' en producción'} icon={Layers} />
        <StatCard label={staff ? 'Alertas de inventario' : 'Trabajos terminados'} value={staff ? low.length : jobs.filter(job => job.estado === 'TERMINADO').length}
          detail={staff ? 'Materiales por reponer' : 'Producción completada'} icon={staff ? AlertTriangle : CheckCircle2} tone={staff ? 'amber' : 'green'} />
        <StatCard label={staff ? 'Impresoras disponibles' : 'Revisiones pendientes'} value={staff ? printers.filter(item => item.estado === 'DISPONIBLE').length : files.filter(item => item.estadoRevision === 'PENDIENTE').length}
          detail={staff ? 'De ' + printers.length + ' equipos registrados' : 'Archivos por evaluar'} icon={staff ? Printer : Clock} tone="purple" />
        <StatCard label="Archivos registrados" value={files.length} detail="Diseños y código" icon={FolderOpen} tone="blue" /></div>
      <div className="dashboard-columns"><section className="panel"><div className="panel-heading"><div><h2>Trabajos recientes</h2><p>El recorrido de tus proyectos</p></div><Link to="/produccion" className="text-link">Ver todos <ArrowRight size={15} /></Link></div>
        {recent.length ? <div className="recent-jobs">{recent.map(job => <Link to="/produccion" className="recent-job" key={job.id}>
          <span className="item-icon cyan"><Layers size={20} /></span><div><small>{jobCode(job.id)}</small><strong>{job.titulo}</strong><small>{date(job.fechaCreacion)}</small></div><StatusBadge value={job.estado} /><ArrowRight size={16} /></Link>)}</div>
          : <EmptyState title="Todavía no hay trabajos" description={user.rol === 'OPERADOR' ? 'Aquí verás los trabajos que te asignen.' : 'Tu próxima solicitud aparecerá aquí.'} />}
      </section>
      <section className="panel"><div className="panel-heading"><div><h2>{staff ? 'Atención al inventario' : 'Tus archivos'}</h2><p>{staff ? 'Anticípate a la próxima impresión' : 'Revisión técnica de tus diseños'}</p></div>
        <Link className="text-link" to={staff ? '/inventario' : '/archivos'}>{staff ? 'Ir al inventario' : 'Ver mis archivos'}<ArrowRight size={15} /></Link></div>
        {staff ? low.length ? <div className="stock-alert-list">{low.slice(0, 4).map(item => <Link key={item.id} to="/inventario?alertas=1" className="stock-alert-item"><span className="item-icon amber"><Boxes size={19} /></span>
          <div><strong>{item.nombre}</strong><small>Mínimo {number(item.stockMinimo)} {units[item.unidadMedida]}</small></div><span className="amount amber">{number(item.stockActual)} <small>{units[item.unidadMedida]}</small></span></Link>)}</div>
          : <div className="healthy-state"><CheckCircle2 size={35} /><h3>Todo en orden</h3><p>{supplies.length ? 'No hay materiales por debajo del mínimo.' : 'Las alertas aparecerán al registrar tus materiales.'}</p>
            {!supplies.length && <Link className="button secondary empty-state-action" to="/inventario">Ir al inventario</Link>}
          </div>
          : files.length ? <div className="stock-alert-list">{files.slice(-4).reverse().map(item => <Link key={item.id} to="/archivos" className="stock-alert-item"><FolderOpen size={20} /><div><strong>{item.nombreArchivo}</strong><StatusBadge value={item.estadoRevision} /></div></Link>)}</div>
          : <EmptyState title="Dale forma a tu idea" description="Sube tu primer archivo para solicitar una revisión." />}
      </section></div>
      <section className="quick-access"><div><p className="eyebrow">SIGUE AVANZANDO</p><h2>Tu próximo paso</h2></div><Link to="/archivos"><FolderOpen size={22} /><span>Preparar archivos<small>Diseños y revisión técnica</small></span><ArrowRight size={18} /></Link>
        <Link to="/produccion"><Layers size={22} /><span>Ver producción<small>Estados y seguimiento</small></span><ArrowRight size={18} /></Link></section>
    </ResourceState>
  </div>;
}
