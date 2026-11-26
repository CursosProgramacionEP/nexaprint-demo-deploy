import { useEffect, useMemo, useState } from 'react';
import { AlertCircle, Clock3, Coins, Package, RefreshCw } from 'lucide-react';
import { Dialog } from '../../shared/ui/Dialog';
import { Button } from '../../shared/ui/Button';
import { Alert, EmptyState } from '../../shared/ui/Feedback';
import { date, jobCode, number } from '../../shared/format';
import { useAuth } from '../auth/AuthProvider';
import { JobConsumptions } from './JobConsumptions';
import { canViewConsumptions } from './consumptionService';
import { consumptionResponsible, traceabilityApi } from './traceabilityService.js';

const tabs = [
  ['consumos', 'Materiales consumidos', Package],
  ['historial', 'Historial de producción', Clock3],
  ['costos', 'Costos de materiales', Coins],
];

const asList = value => Array.isArray(value) ? value : value?.items || value?.materiales || [];
const first = (item, ...keys) => keys.map(key => item?.[key]).find(value => value !== undefined && value !== null && value !== '');
const display = (value, fallback = 'Sin registrar') => value ?? fallback;
const amount = value => value === null || value === undefined || value === '' ? 'Pendiente' : number(value);

function DemoNotice() {
  return <div className="traceability-demo" role="status">
    <AlertCircle size={16} />
    <span>Datos de demostración: los endpoints de trazabilidad aún no están disponibles.</span>
  </div>;
}

function TraceabilityState({ loading, error, empty, children, onRetry }) {
  if (loading) return <div className="traceability-state" role="status">Cargando trazabilidad…</div>;
  if (error) return <div className="traceability-state"><Alert>{error.message}</Alert><Button variant="secondary" icon={RefreshCw} onClick={onRetry}>Reintentar</Button></div>;
  if (empty) return <EmptyState title="Sin registros" description="Todavía no hay información para este trabajo." />;
  return children;
}

function Filters({ filters, setFilters, responsibleOptions, eventOptions, showEventType = false }) {
  return <div className="traceability-filters">
    <label className="field compact">Desde<input type="date" value={filters.from} onChange={event => setFilters({ ...filters, from: event.target.value })} /></label>
    <label className="field compact">Hasta<input type="date" value={filters.to} onChange={event => setFilters({ ...filters, to: event.target.value })} /></label>
    <label className="field compact">Responsable<select value={filters.responsible} onChange={event => setFilters({ ...filters, responsible: event.target.value })}>
      <option value="">Todos</option>{responsibleOptions.map(value => <option key={value} value={value}>{value}</option>)}
    </select></label>
    {showEventType && <label className="field compact">Tipo de evento<select value={filters.type} onChange={event => setFilters({ ...filters, type: event.target.value })}>
      <option value="">Todos</option>{eventOptions.map(value => <option key={value} value={value}>{value}</option>)}
    </select></label>}
  </div>;
}

function matchesFilters(item, filters, responsibleKeys, typeKeys = []) {
  const rawDate = first(item, 'fecha', 'fechaEvento', 'fechaConsumo', 'createdAt');
  const day = rawDate ? String(rawDate).slice(0, 10) : '';
  const responsible = first(item, ...responsibleKeys) || '';
  const type = first(item, ...typeKeys) || '';
  return (!filters.from || (day && day >= filters.from))
    && (!filters.to || (day && day <= filters.to))
    && (!filters.responsible || responsible === filters.responsible)
    && (!filters.type || type === filters.type);
}

function Materials({ data, filters, setFilters, job, user }) {
  const items = asList(data);
  const responsibleOptions = [...new Set(items.map(consumptionResponsible))];
  const filtered = items.filter(item => matchesFilters(item, filters, ['nombreUsuario', 'responsable', 'nombreResponsable', 'usuario']));
  return <><Filters filters={filters} setFilters={setFilters} responsibleOptions={responsibleOptions} eventOptions={[]} />
    <TraceabilityState empty={!filtered.length}><div className="table-wrap traceability-table"><table><thead><tr><th>Insumo</th><th>Cantidad</th><th>Unidad</th><th>Responsable</th><th>Fecha</th></tr></thead><tbody>
      {filtered.map((item, index) => <tr key={item.id || index}><td><strong>{display(first(item, 'insumo', 'nombreInsumo', 'nombre'))}</strong></td><td>{amount(first(item, 'cantidad', 'cantidadConsumida'))}</td><td>{display(first(item, 'unidad', 'unidadMedida'))}</td><td>{consumptionResponsible(item)}</td><td>{date(first(item, 'fecha', 'fechaConsumo', 'createdAt'))}</td></tr>)}
    </tbody></table></div></TraceabilityState>
    {canViewConsumptions(user, job) && <JobConsumptions job={job} user={user} />}
  </>;
}

function ProductionHistory({ data, filters, setFilters }) {
  const items = asList(data);
  const responsibleOptions = [...new Set(items.map(item => first(item, 'responsable', 'nombreResponsable', 'usuario') || 'Sin registrar'))];
  const eventOptions = [...new Set(items.map(item => first(item, 'tipoEvento', 'tipo', 'evento', 'accion') || 'Sin tipo'))];
  const filtered = items.filter(item => matchesFilters(item, filters, ['responsable', 'nombreResponsable', 'usuario'], ['tipoEvento', 'tipo', 'evento', 'accion']));
  return <><Filters filters={filters} setFilters={setFilters} responsibleOptions={responsibleOptions} eventOptions={eventOptions} showEventType />
    <TraceabilityState empty={!filtered.length}><div className="traceability-timeline">
      {filtered.map((item, index) => <article className="traceability-event" key={item.id || index}><div className="traceability-event-dot" /><div><div className="traceability-event-heading"><strong>{display(first(item, 'tipoEvento', 'tipo', 'evento', 'accion'), 'Evento de producción')}</strong><time>{date(first(item, 'fecha', 'fechaEvento', 'createdAt'))}</time></div>
        <p>{display(first(item, 'descripcion', 'detalle', 'motivo'), 'Sin descripción')}</p><small>{display(first(item, 'responsable', 'nombreResponsable', 'usuario'))}
          {first(item, 'estadoAnterior', 'valorAnterior') || first(item, 'estadoNuevo', 'valorNuevo') ? ` · ${display(first(item, 'estadoAnterior', 'valorAnterior'), 'Inicio')} → ${display(first(item, 'estadoNuevo', 'valorNuevo'), 'Sin estado')}` : ''}</small></div></article>)}
    </div></TraceabilityState></>;
}

function MaterialCosts({ data }) {
  const items = asList(data);
  const total = data?.total ?? data?.totalMateriales;
  return <TraceabilityState empty={!items.length}><div className="table-wrap traceability-table"><table><thead><tr><th>Material</th><th>Cantidad</th><th>Unidad</th><th>Costo unitario histórico</th><th>Subtotal</th></tr></thead><tbody>
    {items.map((item, index) => <tr key={item.id || index}><td><strong>{display(first(item, 'insumo', 'nombreInsumo', 'nombre'))}</strong></td><td>{amount(first(item, 'cantidad', 'cantidadConsumida'))}</td><td>{display(first(item, 'unidad', 'unidadMedida'))}</td><td>{amount(first(item, 'costoUnitario', 'costoUnitarioHistorico'))}</td><td>{amount(first(item, 'subtotal', 'costoTotal'))}</td></tr>)}
  </tbody></table><div className="traceability-total"><span>Total de materiales</span><strong>{amount(total)}</strong></div></div></TraceabilityState>;
}

export function JobTraceability({ job, onClose }) {
  const { user } = useAuth();
  const [activeTab, setActiveTab] = useState('consumos');
  const [filters, setFilters] = useState({ from: '', to: '', responsible: '', type: '' });
  const [state, setState] = useState({ loading: true, error: null, data: {} });
  const [revision, setRevision] = useState(0);
  useEffect(() => {
    const controller = new AbortController();
    setState(current => ({ ...current, loading: true, error: null }));
    Promise.all([traceabilityApi.consumos(job.id), traceabilityApi.historial(job.id), traceabilityApi.costos(job.id)]).then(([consumos, historial, costos]) => {
      if (!controller.signal.aborted) setState({ loading: false, error: null, data: { consumos, historial, costos } });
    }).catch(error => { if (!controller.signal.aborted) setState(current => ({ ...current, loading: false, error })); });
    return () => controller.abort();
  }, [job.id, revision]);
  const current = state.data[activeTab];
  const simulated = current?.simulated;
  const content = useMemo(() => activeTab === 'consumos'
    ? <Materials data={current?.data} filters={filters} setFilters={setFilters} job={job} user={user} />
    : activeTab === 'historial'
      ? <ProductionHistory data={current?.data} filters={filters} setFilters={setFilters} />
      : <MaterialCosts data={current?.data} />, [activeTab, current, filters]);
  return <Dialog title="Trazabilidad del trabajo" description={jobCode(job.id)} className="traceability-dialog" onClose={onClose}>
    <section className="traceability-section" aria-label="Trazabilidad del trabajo">
      <div className="traceability-tabs" role="tablist">{tabs.map(([value, label, Icon]) => <button key={value} role="tab" aria-selected={activeTab === value} className={activeTab === value ? 'selected' : ''} onClick={() => { setActiveTab(value); setFilters({ from: '', to: '', responsible: '', type: '' }); }}><Icon size={16} />{label}</button>)}</div>
      {simulated && <DemoNotice />}
      <TraceabilityState loading={state.loading} error={state.error} onRetry={() => setRevision(value => value + 1)}>{content}</TraceabilityState>
    </section>
    <div className="dialog-actions"><Button onClick={onClose}>Cerrar detalle</Button></div>
  </Dialog>;
}
